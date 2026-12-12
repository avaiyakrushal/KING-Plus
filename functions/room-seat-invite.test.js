'use strict';

const {test} = require('node:test');
const assert = require('node:assert/strict');
const {createAutoSeatInvite} = require('./room-seat-invite');

function fixture() {
  let now = 112_000;
  const rows = new Map();
  const base = 'live_rooms/party';
  const slot = (section, id) => `${base}/${section}/${id}`;
  const ref = path => ({path, collection: name => collection(`${path}/${name}`)});
  const collection = path => ({doc: id => ref(`${path}/${id}`)});
  let previous = Promise.resolve();
  const db = {collection, runTransaction: callback => {
    const operation = previous.then(async () => {
      const staged = new Map();
      const get = async doc => {
        assert.equal(staged.size, 0, 'all Firestore transaction reads must precede writes');
        return {exists: rows.has(doc.path), get: field => rows.get(doc.path)?.[field]};
      };
      const result = await callback({get, getAll: async (...refs) => Promise.all(refs.map(get)),
        set: (doc, value) => staged.set(doc.path, value)});
      for (const [path, value] of staged) rows.set(path, value);
      return result;
    });
    previous = operation.catch(() => {});
    return operation;
  }};
  const room = {ownerUid:'host', ownerName:'Host', maxSeats:8, autoSeatInviteEnabled:true};
  rows.set(base, room);
  const join = (uid, sessionId = `visit-${uid}`) => rows.set(slot('members', uid), {uid, name:uid, sessionId});
  const invite = createAutoSeatInvite({db, timestamp:()=>now, clock:()=>now});
  const request = (uid, sessionId = `visit-${uid}`, joinedAtMs = now) => invite({roomId:'party', uid, sessionId, joinedAtMs});
  const invitation = uid => rows.get(slot('seat_invites', uid));
  return {rows, room, slot, join, request, invitation, advance: ms=>{now+=ms;}};
}

test('skip occupied and locked guest seats and never create a mic seat', async () => {
  const f = fixture();
  f.join('guest');
  f.rows.set(f.slot('seats', '1'), {uid:'other', micOn:false});
  f.rows.set(f.slot('seat_locks', '2'), {locked:true});
  assert.equal(await f.request('guest'), true);
  const invite = f.invitation('guest');
  assert.equal(invite.seatNo, 3);
  assert.equal(invite.invitedByUid, 'host');
  assert.equal(invite.targetSessionId, 'visit-guest');
  assert.equal(invite.expiresAtMs - invite.createdAt, 45_000);
  assert.equal(f.rows.has(f.slot('seats', '3')), false);
});

test('reserve different seats for simultaneous joins and dedupe a retried join even after decline', async () => {
  const f = fixture();
  f.join('a'); f.join('b');
  assert.deepEqual(await Promise.all([f.request('a'), f.request('a'), f.request('b')]), [true, false, true]);
  assert.notEqual(f.invitation('a').seatNo, f.invitation('b').seatNo);
  f.rows.delete(f.slot('seat_invites', 'a'));
  assert.equal(await f.request('a'), false);
  f.advance(45_001);
  f.join('a', 'new-visit');
  assert.equal(await f.request('a', 'new-visit'), true);
  assert.equal(f.invitation('a').seatNo, 1);
});

test('honor a live manual invitation; skip an exhausted grid and never use Host Console', async () => {
  const f = fixture();
  f.join('a');
  const manual = {seatNo:5, createdAt:{toMillis:()=>112_000}};
  f.rows.set(f.slot('seat_invites', 'a'), manual);
  assert.equal(await f.request('a'), false);
  assert.equal(f.invitation('a'), manual);
  f.rows.delete(f.slot('seat_invites', 'a'));
  for (let i=1;i<=8;i++) f.rows.set(f.slot('seats', String(i)), {uid:`other-${i}`});
  assert.equal(await f.request('a'), false);
});

test('skip expired triggers, replaced sessions, ban, block and moderator room restrictions', async () => {
  const f = fixture();
  f.join('guest'); f.join('host');
  assert.equal(await f.request('host'), false);
  assert.equal(await f.request('guest', 'old-session'), false);
  assert.equal(await f.request('guest', 'visit-guest', 1), false);
  for (const path of ['bans/guest', f.slot('room_bans','guest'), 'blocks/host_guest', 'blocks/guest_host',f.slot('seats','5')]) {
    f.rows.set(path, {active:true, uid:'guest'});
    assert.equal(await f.request('guest'), false);
    f.rows.delete(path);
  }
  for (const [name, value] of [['autoSeatInviteEnabled',false],['closed',true],['locked',true],['muteAll',true]]) {
    const saved = f.room[name]; f.room[name] = value;
    assert.equal(await f.request('guest'), false);
    f.room[name] = saved;
  }
  assert.equal(f.invitation('guest'), undefined);
});
