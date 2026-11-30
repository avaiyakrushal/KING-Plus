'use strict';

const INVITE_MS = 45_000;
const MAX_JOIN_AGE_MS = 90_000;
const validId = value => typeof value === 'string' && /^[A-Za-z0-9_-]{1,128}$/.test(value);

// The Host opts in per room. Only the backend allocates automatic invitations.
function createAutoSeatInvite({db, timestamp, clock = Date.now}) {
  return async ({roomId, uid, sessionId, joinedAtMs}) => {
    if (!validId(roomId) || !validId(uid) || !validId(sessionId) || !Number.isFinite(joinedAtMs)) return false;
    const room = db.collection('live_rooms').doc(roomId);
    return db.runTransaction(async tx => {
      const now = clock();
      if (now - joinedAtMs > MAX_JOIN_AGE_MS || joinedAtMs - now > 5_000) return false;
      const live = await tx.get(room);
      const owner = live.get('ownerUid');
      const capacity = live.get('maxSeats') ?? 8;
      if (!live.exists || live.get('autoSeatInviteEnabled') !== true || live.get('closed') === true ||
          live.get('locked') === true || live.get('muteAll') === true || ![8, 10, 12].includes(capacity) ||
          !validId(owner) || uid === owner) return false;

      const inviteRef = room.collection('seat_invites').doc(uid);
      const historyRef = room.collection('automatic_seat_invite_history').doc(uid);
      const memberRef = room.collection('members').doc(uid);
      const [member, existing, history, banned, roomBan, isBlocked, blockedHost] = await tx.getAll(
        memberRef, inviteRef, historyRef, db.collection('bans').doc(uid), room.collection('room_bans').doc(uid),
        db.collection('blocks').doc(`${owner}_${uid}`), db.collection('blocks').doc(`${uid}_${owner}`)
      );
      if (!member.exists || member.get('uid') !== uid || member.get('sessionId') !== sessionId ||
          history.get('sessionId') === sessionId || banned.get('active') === true || roomBan.get('active') === true ||
          isBlocked.exists || blockedHost.exists) return false;
      if (existing.exists) {
        const expires = existing.get('automatic') === true ? existing.get('expiresAtMs') :
          (existing.get('createdAt')?.toMillis?.() ?? now) + MAX_JOIN_AGE_MS;
        if (Number.isFinite(expires) && expires > now) return false;
      }

      const ids = Array.from({length: capacity}, (_, i) => String(i + 1));
      const seats = [...ids, '13'].map(id => room.collection('seats').doc(id));
      const locks = ids.map(id => room.collection('seat_locks').doc(id));
      const reservations = ids.map(id => room.collection('automatic_seat_reservations').doc(id));
      const snapshots = await tx.getAll(...seats, ...locks, ...reservations);
      if (snapshots.slice(0, seats.length).some(s => s.get('uid') === uid)) return false;
      const index = ids.findIndex((_, i) => !snapshots[i].exists &&
        snapshots[seats.length + i].get('locked') !== true &&
        !(snapshots[seats.length + capacity + i].get('expiresAtMs') > now));
      if (index < 0) return false;

      const expiresAtMs = now + INVITE_MS;
      const name = String(member.get('name') || 'Member').slice(0, 60);
      const ownerName = String(live.get('ownerName') || 'Host').slice(0, 60);
      tx.set(inviteRef, {targetUid: uid, targetName: name, seatId: ids[index], seatNo: index + 1,
        invitedByUid: owner, invitedByName: ownerName, targetSessionId: sessionId,
        automatic: true, expiresAtMs, createdAt: timestamp()});
      tx.set(historyRef, {sessionId, invitedAt: timestamp()});
      tx.set(reservations[index], {expiresAtMs});
      return true;
    });
  };
}

module.exports = {createAutoSeatInvite};
