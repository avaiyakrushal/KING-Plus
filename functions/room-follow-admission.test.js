'use strict';

const {test} = require('node:test');
const assert = require('node:assert/strict');
const {createRoomFollowAdmission} = require('./room-follow-admission');

const roomId = 'party-follow-live';
const base = 'live_rooms/' + roomId;
const visit = 'unique-party-visit';
const at = 1_800_000_000_000;
const epoch = 'member-follow-entry-epoch';

function fixture() {
  const docs = new Map([
    [base, {entranceMode:'member_follow', isPrivate:true, entryEpoch:epoch}],
    [base + '/members/stageGuest', {uid:'stageGuest', lastSeenAt:{toMillis:()=>at-1000}}],
  ]);
  function ref(path) {
    return {
      path,
      collection: name => ref(path + '/' + name),
      doc: id => ref(path + '/' + id),
      orderBy: () => ({limit:count=>({path,count})}),
    };
  }
  function snap(path) {
    return {id:path.split('/').at(-1), exists:docs.has(path), get:field=>docs.get(path)?.[field]};
  }
  const db = {
    collection:ref,
    runTransaction: fn => fn({
      getAll: async (...refs) => refs.map(r=>snap(r.path)),
      get: async ({path,count}) => ({
        docs:[...docs.keys()].filter(key=>key.startsWith(path+'/')).slice(0,count).map(snap),
      }),
      set: (r,data) => docs.set(r.path,data),
    }),
  };
  return {docs, prepare:createRoomFollowAdmission({db, timestamp:value=>value, now:()=>at})};
}

for (const edge of [['visitor','stageGuest'],['stageGuest','visitor']]) {
  test('room admission verifies follow direction ' + edge.join(' → '), async () => {
    const {docs,prepare} = fixture();
    const [from,to] = edge;
    docs.set('follows/'+from+'__'+to,{followerUid:from,targetUid:to});
    assert.deepEqual(await prepare({uid:'visitor',roomId,visit}), {ok:true});
    assert.deepEqual(docs.get(base + '/follow_admissions/visitor'),
      {uid:'visitor',entryEpoch:epoch,sessionId:visit,expiresAt:at+90_000});
  });
}

test('a stale, blocked, banned, or unrelated participant cannot grant entry', async () => {
  for (const variant of ['old','block','banned','visitor-banned','spoofed','other']) {
    const {docs,prepare} = fixture();
    docs.set('follows/visitor__stageGuest',
      {followerUid:'visitor',targetUid:variant==='spoofed'?'unrelated':'stageGuest'});
    if (variant === 'old') docs.set(base+'/members/stageGuest',{uid:'stageGuest',lastSeenAt:{toMillis:()=>at-301_000}});
    if (variant === 'block') docs.set('blocks/stageGuest_visitor',{});
    if (variant === 'banned') docs.set(base+'/room_bans/stageGuest',{active:true});
    if (variant === 'visitor-banned') docs.set('bans/visitor',{active:true});
    if (variant === 'other') docs.delete(base+'/members/stageGuest');
    await assert.rejects(prepare({uid:'visitor',roomId,visit}),{code:'permission-denied'});
    assert.equal(docs.has(base+'/follow_admissions/visitor'),false);
  }
});

test('existing co-host continues to use their room role', async () => {
  const {docs,prepare} = fixture();
  docs.set(base+'/roles/stageGuest',{role:'cohost'});
  assert.deepEqual(await prepare({uid:'stageGuest',roomId,visit}),{ok:true});
  assert.equal(docs.has(base+'/follow_admissions/stageGuest'),false);
});

test('a changed room policy or closed room does not grant access', async () => {
  const {docs,prepare} = fixture();
  for(const record of [
    {entranceMode:'invite',isPrivate:true,entryEpoch:epoch},
    {entranceMode:'member_follow',isPrivate:true,entryEpoch:epoch,closed:true},
  ]) {
    docs.set(base,record);
    await assert.rejects(prepare({uid:'visitor',roomId,visit}),{code:'failed-precondition'});
  }
});
