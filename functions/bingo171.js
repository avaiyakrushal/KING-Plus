'use strict';
const {randomInt}=require('node:crypto');
const {hasMemberFollowGrant}=require('./room-follow-admission');
function card(rng=randomInt){const out=Array(25).fill(0);for(let col=0;col<5;col++){const pool=Array.from({length:15},(_,i)=>col*15+i+1);for(let row=0;row<5;row++){if(row===2&&col===2)continue;out[row*5+col]=pool.splice(rng(0,pool.length),1)[0];}}return out;}
const lines=[...Array.from({length:5},(_,r)=>Array.from({length:5},(_,c)=>5*r+c)),...Array.from({length:5},(_,c)=>Array.from({length:5},(_,r)=>5*r+c)),[0,6,12,18,24],[4,8,12,16,20]];
function wins(board,called){return Array.isArray(board)&&board.length===25&&lines.some(line=>line.every(i=>called.includes(board[i])));}
function createBingo({db,HttpsError,requireAuth,stamp,rng=randomInt,clock=Date.now}){return async request=>{
 const uid=requireAuth(request),d=request.data||{},id=d.roomId,action=d.action;
 if(typeof id!=='string'||!id||id.length>180||id.includes('/')||!['new','join','start','draw','claim','close'].includes(action)||!Number.isSafeInteger(d.roundId)||d.roundId<0)throw new HttpsError('invalid-argument','Invalid Bingo request');
 const room=db.collection('live_rooms').doc(id),ref=room.collection('live_bingo171').doc('current'),cards=ref.collection('cards');
 return db.runTransaction(async tx=>{
 const [r,snap]=await Promise.all([tx.get(room),tx.get(ref)]);if(!r.exists||r.get('closed')===true)throw new HttpsError('failed-precondition','Party closed');
 const state=snap.data(),host=r.get('ownerUid'),mode=r.get('entranceMode')||'legacy';
  async function allowed(p){const [m,ban,rb,role]=await Promise.all([tx.get(room.collection('members').doc(p)),tx.get(db.collection('bans').doc(p)),tx.get(room.collection('room_bans').doc(p)),tx.get(room.collection('roles').doc(p))]);if(m.get('uid')!==p||ban.get('active')===true||rb.get('active')===true)return false;if(p===host||role.get('role')==='cohost')return true;if(mode==='free')return r.get('isPrivate')!==true;if(mode==='legacy'&&r.get('isPrivate')!==true)return true;
   if(['legacy','password','invite'].includes(mode)){const a=await tx.get(room.collection('access').doc(p)),epoch=r.get('entryEpoch')||'';return a.exists&&(!epoch||a.get('entryEpoch')===epoch);}
   if(mode==='member_follow')return hasMemberFollowGrant(r,m,await tx.get(room.collection('follow_admissions').doc(p)),role,p);
   if(mode==='family'){const family=r.get('familyCode');return typeof family==='string'&&family.length>0&&!family.includes('/')&&(await tx.get(db.collection('families').doc(family).collection('members').doc(p))).exists;}
   if(mode==='follow'){const [a,b]=await Promise.all([tx.get(db.collection('follows').doc(p+'__'+host)),tx.get(db.collection('follows').doc(host+'__'+p))]);return (a.get('followerUid')===p&&a.get('targetUid')===host)||(b.get('followerUid')===host&&b.get('targetUid')===p);}return false;
  }

 const fail=message=>{throw new HttpsError('failed-precondition',message);};
 if(!await allowed(uid))throw new HttpsError('permission-denied','Join the Party first');
 if(['new','start','draw','close'].includes(action)&&uid!==host)throw new HttpsError('permission-denied','Host only');
 if(action==='new'){
  if((state?.roundId||0)!==d.roundId)fail('Round changed');if(state?.status==='active')fail('End active round first');
  if(state?.status==='waiting')return {ok:true,roundId:state.roundId};
  const next={roundId:Math.max(clock(),d.roundId+1),status:'waiting',called:[0],participants:[],winner:'',updatedAt:stamp()};tx.set(ref,next);return {ok:true,roundId:next.roundId};
 }
 if(!state||state.roundId!==d.roundId)fail('Round changed');
 const next={...state,updatedAt:stamp()};
 if(action==='join'){
  const mine=await tx.get(cards.doc(uid));
  if(state.participants.includes(uid)&&mine.get('roundId')===state.roundId)return {ok:true};
  if(state.status!=='waiting')fail('Round already started');
  if(state.participants.length>=12)fail('Room full');
  next.participants=[...new Set([...state.participants,uid])];tx.set(cards.doc(uid),{uid,roundId:state.roundId,numbers:card(rng),createdAt:stamp()});
 }else if(action==='start'){
  if(state.status==='active')return {ok:true};if(state.status!=='waiting')fail('Round not waiting');
  const ready=(await Promise.all(state.participants.map(async p=>(await allowed(p))&&(await tx.get(cards.doc(p))).get('roundId')===state.roundId?p:null))).filter(Boolean);
  if(ready.length<2||ready.length>12)fail('Need 2–12 eligible players');next.participants=ready;next.status='active';
 }else if(action==='draw'){
  if(state.status!=='active')fail('Round not active');if(!Number.isSafeInteger(d.callCount)||d.callCount<1||d.callCount>state.called.length)fail('Invalid call revision');
  if(d.callCount!==state.called.length)return {ok:true,duplicate:true};
  const pool=Array.from({length:75},(_,i)=>i+1).filter(n=>!state.called.includes(n));if(!pool.length)fail('All balls called');next.called=[...state.called,pool[rng(0,pool.length)]];
 }else if(action==='claim'){
  if(state.status==='closed'&&state.winner===uid)return {ok:true};
  if(state.status!=='active'||!state.participants.includes(uid))fail('Round not active for player');const mine=await tx.get(cards.doc(uid));
  if(mine.get('roundId')!==state.roundId||!wins(mine.get('numbers'),state.called))fail('No complete Bingo line');next.winner=uid;next.status='closed';
 }else if(action==='close'){
  if(state.status==='closed')return {ok:true};if(!['active','waiting'].includes(state.status))fail('No round');next.status='closed';
 }
 tx.set(ref,next);return {ok:true};
 });
};}
module.exports={createBingo,card,wins};
