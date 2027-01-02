'use strict';

const MEMBER_FRESH_MS = 5 * 60 * 1000;
const GRANT_MS = 90 * 1000;
const ROOM_LIMIT = 200;
const LOOKUP_BATCH = 20;

class FollowAdmissionError extends Error {
  constructor(code, message) {
    super(message);
    this.code = code;
  }
}

function firestoreId(value, min = 1) {
  return typeof value === 'string' && value.length >= min && value.length <= 128
    && /^[a-zA-Z0-9_-]+$/.test(value);
}

function isConnection(document, requester, roomMember) {
  if (!document.exists) return false;
  const follower = document.get('followerUid');
  const target = document.get('targetUid');
  return (follower === requester && target === roomMember)
    || (follower === roomMember && target === requester);
}

function createRoomFollowAdmission({db, timestamp, now = Date.now}) {
  return ({uid, roomId, visit}) => {
    if (!firestoreId(uid) || !firestoreId(roomId, 12) || !firestoreId(visit, 12))
      throw new FollowAdmissionError('invalid-argument', 'A valid room and visit are required.');
    const room = db.collection('live_rooms').doc(roomId);
    const grant = room.collection('follow_admissions').doc(uid);
    const roomBan = member => room.collection('room_bans').doc(member);
    const accountBan = member => db.collection('bans').doc(member);
    const follows = (from, to) => db.collection('follows').doc(from + '__' + to);
    const block = (from, to) => db.collection('blocks').doc(from + '_' + to);

    return db.runTransaction(async tx => {
      const [record, banned, restricted] = await tx.getAll(room, roomBan(uid), accountBan(uid));
      const epoch = record.get('entryEpoch');
      if (!record.exists || record.get('closed') === true || record.get('entranceMode') !== 'member_follow'
          || record.get('isPrivate') !== true || !firestoreId(epoch, 12))
        throw new FollowAdmissionError('failed-precondition', 'Room access changed. Reopen the room.');
      if (banned.get('active') === true || restricted.get('active') === true)
        throw new FollowAdmissionError('permission-denied', 'This account cannot enter this room.');

      const [membership, role] = await tx.getAll(
        room.collection('members').doc(uid), room.collection('roles').doc(uid));
      const at = now();
      const seen = membership.get('lastSeenAt')?.toMillis?.();
      if (membership.get('uid') === uid && role.get('role') === 'cohost'
          && Number.isFinite(seen) && seen >= at - MEMBER_FRESH_MS && seen <= at)
        return {ok:true};
      const roster = await tx.get(room.collection('members').orderBy('lastSeenAt', 'desc').limit(ROOM_LIMIT));
      const candidates = roster.docs.filter(member => {
        const seen = member.get('lastSeenAt')?.toMillis?.();
        return firestoreId(member.id) && member.id !== uid && member.get('uid') === member.id
          && Number.isFinite(seen) && seen >= at - MEMBER_FRESH_MS && seen <= at;
      });
      for (let start = 0; start < candidates.length; start += LOOKUP_BATCH) {
        const batch = candidates.slice(start, start + LOOKUP_BATCH);
        const edges = await tx.getAll(...batch.flatMap(member => [follows(uid, member.id), follows(member.id, uid)]));
        for (const [i, member] of batch.entries()) {
          if (!isConnection(edges[2*i], uid, member.id) && !isConnection(edges[2*i+1], uid, member.id)) continue;
          const [roomRestriction, restriction, outgoingBlock, incomingBlock] = await tx.getAll(
            roomBan(member.id), accountBan(member.id), block(uid, member.id), block(member.id, uid)
          );
          if (roomRestriction.get('active') === true || restriction.get('active') === true
            || outgoingBlock.exists || incomingBlock.exists) continue;
          tx.set(grant, {uid, entryEpoch:epoch, sessionId:visit, expiresAt:timestamp(now() + GRANT_MS)});
          return {ok:true};
        }
      }
      throw new FollowAdmissionError('permission-denied',
        'You must follow an active room member or be followed by one.');
    });
  };
}

function hasMemberFollowGrant(room, member, proof, role, uid) {
  if (room.get('entranceMode') !== 'member_follow' || room.get('ownerUid') === uid
      || (member.get('uid') === uid && role.get('role') === 'cohost')) return true;
  const session = member.get('sessionId');
  return typeof session === 'string' && session.length > 0 && member.get('uid') === uid
    && proof.get('uid') === uid && proof.get('entryEpoch') === room.get('entryEpoch')
    && proof.get('sessionId') === session;
}

module.exports = {createRoomFollowAdmission, FollowAdmissionError, hasMemberFollowGrant};
