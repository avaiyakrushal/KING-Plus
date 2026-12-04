'use strict';

const {createHash} = require('node:crypto');

function createChannelWelcomeService({db, timestamp, now = Date.now}) {
  return async function welcome({roomId, uid, sessionId, eventId}) {
    const room = db.collection('live_rooms').doc(roomId);
    const config = room.collection('room_settings').doc('channel_access');
    if ((await config.get()).get('welcomeBot') !== true) return false;

    const member = room.collection('members').doc(uid);
    const throttle = room.collection('channel_welcome_state').doc(uid);
    const eventKey = 'welcome_' + createHash('sha256').update(eventId).digest('hex');
    const greeting = room.collection('events').doc(eventKey);
    return db.runTransaction(async tx => {
      const [settings, liveRoom, participant, last, previousGreeting] = await Promise.all(
        [config, room, member, throttle, greeting].map(ref => tx.get(ref))
      );
      if (settings.get('welcomeBot') !== true || !liveRoom.exists || liveRoom.get('closed') === true ||
          !participant.exists || participant.get('uid') !== uid ||
          participant.get('sessionId') !== sessionId || previousGreeting.exists) return false;

      const currentTime = now();
      const previousTime = last.get('sentAtMillis');
      if (typeof previousTime === 'number' && currentTime - previousTime < 60_000) return false;
      const owner = liveRoom.get('ownerUid');
      if (typeof owner !== 'string' || owner.length === 0) return false;
      const name = String(participant.get('name') || 'KING member').trim().slice(0, 60) || 'KING member';
      tx.set(greeting, {
        actorUid: owner, actorName: 'KING Robot', targetUid: uid,
        type: 'robot', text: '🤖 Welcome, ' + name + '!', createdAt: timestamp()
      });
      tx.set(throttle, {sentAtMillis: currentTime});
      return true;
    });
  };
}

module.exports = {createChannelWelcomeService};
