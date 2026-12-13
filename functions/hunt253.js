'use strict';
// Non-transferable practice counters only. No wallet or payment APIs.
const {randomInt}=require('node:crypto');
const mult=[5,5,5,5,10,15,25,45];
function settle(account,round,open,draw){
 const p=account.pending;
 if(p&&(p.round<round||!open)){
  const award=p.animal===draw?p.stake*mult[draw]:0;
  account.balance+=award;
  account.last={round:p.round,award,winner:draw};
  account.pending=null;
 }
}
function create({db,HttpsError,requireAuth}){
 return async req=>{
  const uid=requireAuth(req),data=req.data||{},room=data.roomId;
  if(typeof room!=='string'||!/^[A-Za-z0-9_-]{1,128}$/.test(room)||!['view','pick'].includes(data.action))throw new HttpsError('invalid-argument','Invalid room or action');
  const ref=db.collection('live_rooms').doc(room),player=db.collection('huntPlayers253').doc(uid);
  return db.runTransaction(async tx=>{
   const r=await tx.get(ref),m=await tx.get(ref.collection('members').doc(uid));
   if(!r.exists||r.get('closed')===true||!m.exists||m.get('uid')!==uid)throw new HttpsError('permission-denied','Join this room');
   const snap=await tx.get(player),account=snap.exists?snap.data():{balance:1000,pending:null,last:null};
   const now=Date.now(),round=Math.floor(now/30000),open=now%30000<20000;
   const draws=db.collection('huntDraws253'),result=draws.doc(String(round));
   const pending=account.pending;
   let winner=-1,changed=!snap.exists;
   if(!open){
    const stored=await tx.get(result);
    winner=stored.exists?stored.get('winner'):randomInt(8);
    if(pending&&pending.round<round){
     const old=await tx.get(draws.doc(String(pending.round)));
     const pick=old.exists?old.get('winner'):randomInt(8);
     if(!old.exists)tx.create(old.ref,{winner:pick});
     settle(account,round,open,pick);changed=true;
    }
    if(!stored.exists)tx.create(result,{winner});
    if(account.pending){settle(account,round,open,winner);changed=true;}
   }else if(pending&&pending.round<round){
    const old=await tx.get(draws.doc(String(pending.round)));
    const pick=old.exists?old.get('winner'):randomInt(8);
    if(!old.exists)tx.create(old.ref,{winner:pick});
    settle(account,round,open,pick);changed=true;
   }
   if(data.action==='pick'){
    if(!open||round!==data.round||account.pending)throw new HttpsError('failed-precondition','Round closed or already picked');
    if(!Number.isInteger(data.animal)||data.animal<0||data.animal>=8||![1,5,10,50,100].includes(data.stake)||data.stake>account.balance)throw new HttpsError('invalid-argument','Invalid pick or insufficient game diamonds');
    account.balance-=data.stake;
    account.pending={round,animal:data.animal,stake:data.stake};changed=true;
   }
   if(changed)tx.set(player,account);
   return {round,serverNow:now,deadline:round*30000+(open?20000:30000),open,winner,pick:account.pending?.animal??-1,score:account.balance,last:account.last,stake:account.pending?.stake??0};
  });
 };
}
module.exports={create,settle};
