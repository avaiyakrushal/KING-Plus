'use strict';

// Only a trusted moderator may confirm an incident. A report alone is not a strike.
const SIX_HOURS=6*60*60*1000;
function restricted(data,now=Date.now()){
  if(!data||data.active!==true)return false;
  if(data.permanent===true)return true;
  const until=data.suspendedUntil;
  const ms=until&&typeof until.toMillis==='function'?until.toMillis():NaN;
  return !Number.isFinite(ms)||ms>now;
}
function nextPenalty(data,now){
  if(restricted(data,now))return null;
  const prior=Number.isSafeInteger(data?.confirmedStrikes)&&data.confirmedStrikes>=0?data.confirmedStrikes:0;
  const count=Math.min(5,prior+1);
  return {confirmedStrikes:count,permanent:count>=5,until:count>=5?null:now+SIX_HOURS};
}
function createModeration({db,HttpsError,FieldValue,Timestamp}){
  return async request=>{
    if(!request.auth||request.auth.token?.admin!==true)
      throw new HttpsError('permission-denied','Moderator access required');
    const {targetUid,incidentId,category}=request.data||{};
    const valid=v=>typeof v==='string'&&v.length>0&&v.length<=128&&!v.includes('/');
    if(!valid(targetUid)||!valid(incidentId)||targetUid===request.auth.uid||
      !['abusive_chat','abusive_voice','harassment','threat'].includes(category))
      throw new HttpsError('invalid-argument','A verified incident and account are required');
    const account=db.collection('users').doc(targetUid);
    const ban=db.collection('bans').doc(targetUid);
    const incident=ban.collection('confirmed_incidents').doc(incidentId);
    return db.runTransaction(async tx=>{
      const [user,previous,seen]=await Promise.all([tx.get(account),tx.get(ban),tx.get(incident)]);
      if(!user.exists)throw new HttpsError('not-found','Account not found');
      if(seen.exists)return {ok:true,duplicate:true,...seen.get('decision')};
      const now=Date.now(),penalty=nextPenalty(previous.data(),now);
      if(!penalty)throw new HttpsError('failed-precondition','Account is already restricted; review existing case');
      const decision={confirmedStrikes:penalty.confirmedStrikes,permanent:penalty.permanent,suspendedUntilMs:penalty.until};
      tx.set(ban,{active:true,confirmedStrikes:penalty.confirmedStrikes,permanent:penalty.permanent,
        suspendedUntil:penalty.until===null?null:Timestamp.fromMillis(penalty.until),
        reason:category,updatedAt:FieldValue.serverTimestamp()},{merge:true});
      tx.set(incident,{moderatorUid:request.auth.uid,category,decision,confirmedAt:FieldValue.serverTimestamp()});
      return {ok:true,...decision};
    });
  };
}
module.exports={restricted,nextPenalty,createModeration,SIX_HOURS};
