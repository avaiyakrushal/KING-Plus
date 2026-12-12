'use strict';
const {transition}=require('./carrom-online162');
const {hasMemberFollowGrant}=require('./room-follow-admission');
function createCarromParty({db,HttpsError,requireAuth}){return async request=>{
 const uid=requireAuth(request),d=request.data||{},roomId=d.roomId,action=d.action;
 if(typeof roomId!=='string'||!roomId||roomId.length>180||roomId.includes('/')||!['join','shoot','rematch','leave'].includes(action))throw new HttpsError('invalid-argument','Invalid Carrom request');
 const room=db.collection('live_rooms').doc(roomId),ref=room.collection('carrom162').doc('current');
 return db.runTransaction(async tx=>{
  const [r,snap]=await Promise.all([tx.get(room),tx.get(ref)]);if(!r.exists||r.get('closed')===true)throw new HttpsError('failed-precondition','Party closed');
  const state=snap.exists?snap.data():null,host=r.get('ownerUid'),mode=r.get('entranceMode')||'legacy';
  async function allowed(p){const [m,ban,rb,role]=await Promise.all([tx.get(room.collection('members').doc(p)),tx.get(db.collection('bans').doc(p)),tx.get(room.collection('room_bans').doc(p)),tx.get(room.collection('roles').doc(p))]);if(m.get('uid')!==p||ban.get('active')===true||rb.get('active')===true)return false;if(p===host||role.get('role')==='cohost')return true;if(mode==='free')return r.get('isPrivate')!==true;if(mode==='legacy'&&r.get('isPrivate')!==true)return true;
   if(['legacy','password','invite'].includes(mode)){const a=await tx.get(room.collection('access').doc(p)),epoch=r.get('entryEpoch')||'';return a.exists&&(!epoch||a.get('entryEpoch')===epoch);}
   if(mode==='member_follow')return hasMemberFollowGrant(r,m,await tx.get(room.collection('follow_admissions').doc(p)),role,p);
   if(mode==='family'){const family=r.get('familyCode');return typeof family==='string'&&family.length>0&&!family.includes('/')&&(await tx.get(db.collection('families').doc(family).collection('members').doc(p))).exists;}
   if(mode==='follow'){const [a,b]=await Promise.all([tx.get(db.collection('follows').doc(p+'__'+host)),tx.get(db.collection('follows').doc(host+'__'+p))]);return (a.get('followerUid')===p&&a.get('targetUid')===host)||(b.get('followerUid')===host&&b.get('targetUid')===p);}return false;
  }
  const candidates=[...new Set([uid,...(state?.players||[])])],eligible=(await Promise.all(candidates.map(async p=>await allowed(p)?p:null))).filter(Boolean);if(!eligible.includes(uid))throw new HttpsError('permission-denied','Join the Party first');
  let next;try{next=transition(state,uid,action,d,eligible);}catch(e){throw new HttpsError('failed-precondition',e.message);}
  // No client-written result, score, wallet amount or game state is accepted.
  if(!state||next.revision!==state.revision)tx.set(ref,next);return {ok:true,revision:next.revision};
 });
};}
module.exports={createCarromParty};
