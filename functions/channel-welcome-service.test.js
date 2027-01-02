'use strict';

const {test} = require('node:test');
const assert = require('node:assert/strict');
const {createChannelWelcomeService} = require('./channel-welcome-service');

function fixture() {
  const root = 'live_rooms/room';
  const docs = new Map([
    [root, {ownerUid:'host', closed:false}],
    [root+'/members/guest', {uid:'guest', name:'Guest', sessionId:'first'}],
    [root+'/room_settings/channel_access', {welcomeBot:true}]
  ]);
  let clock = 1_000;
  const snapshot = path => ({exists:docs.has(path), get:key=>docs.get(path)?.[key]});
  const ref = path => ({path, get:async()=>snapshot(path), collection:name=>({doc:id=>ref(path+'/'+name+'/'+id)})});
  const db = {
    collection: name => ({doc: id => ref(name+'/'+id)}),
    runTransaction: async fn => fn({
      get: async doc => snapshot(doc.path),
      set: (doc, value) => docs.set(doc.path,value)
    })
  };
  const welcome = createChannelWelcomeService({db, timestamp:()=>clock, now:()=>clock});
  return {
    docs, root, advance: ms=>{clock+=ms;},
    welcome: change=>welcome({roomId:'room',uid:'guest',sessionId:'first',eventId:'event-1',...change})
  };
}

test('welcome is idempotent and repeated joins have a cooldown', async () => {
  const room = fixture();
  assert.equal(await room.welcome(),true);
  assert.equal(await room.welcome(),false);
  assert.equal(await room.welcome({eventId:'event-2'}),false);
  room.advance(60_000);
  assert.equal(await room.welcome({eventId:'event-3'}),true);
  const events=[...room.docs.entries()].filter(([path])=>path.includes('/events/'));
  assert.equal(events.length,2);
  assert.equal(events[0][1].actorName,'KING Robot');
  assert.equal(events[0][1].targetUid,'guest');
});

test('disabled, closed or stale member events create no welcome', async () => {
  const room = fixture();
  const settings=room.root+'/room_settings/channel_access';
  room.docs.set(settings,{welcomeBot:false});
  assert.equal(await room.welcome(),false);
  room.docs.set(settings,{welcomeBot:true});
  assert.equal(await room.welcome({sessionId:'old'}),false);
  room.docs.set(room.root,{ownerUid:'host',closed:true});
  assert.equal(await room.welcome(),false);
  assert.ok([...room.docs.keys()].every(path=>!path.includes('/events/')));
});
