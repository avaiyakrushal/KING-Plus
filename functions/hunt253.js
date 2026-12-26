'use strict';
// Non-transferable practice counters only. No wallet or payment APIs.
const {randomInt}=require('node:crypto');
const mult=[5,5,5,5,10,15,25,45];
function amounts(p){
 const values=Array(8).fill(0);
 if(p?.amounts)return p.amounts.slice();
 if(p)values[p.animal]=p.stake;
 return values;
}
function settle(account,round,open,draw){
 const p=account.pending;
 if(p&&(p.round<round||!open)){
  const award=amounts(p)[draw]*mult[draw];
  if(!Number.isSafeInteger(account.balance+award))throw new RangeError('Score overflow');
  account.balance+=award;
  account.last={round:p.round,award,winner:draw,amounts:amounts(p),stake:p.stake};
  account.receipts=[account.last,...(account.receipts||[])].slice(0,12);
  account.pending=null;
 }
}
function create({db,HttpsError,requireAuth,documentId=()=>require('firebase-admin/firestore').FieldPath.documentId()}){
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
   // Draw IDs are epoch round numbers. Read only completed results before any writes.
   let history;
   if(data.history===true){
    const recent=await tx.get(draws.orderBy(documentId(),'desc').startAt(String(round-1)).limit(12));
    history=recent.docs.map(d=>({round:Number(d.id),winner:d.get('winner')}));
   }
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
    const previous=account.pending?.stake??0;
    // Compare the cumulative debit in the transaction. A retried tap cannot debit twice.
    if(!open||round!==data.round||(data.expected??0)!==previous)
     throw new HttpsError('failed-precondition','Closed round or stale amount');
    const values=amounts(account.pending);
    let additions;
    if(data.allocations!==undefined){
     if(!Array.isArray(data.allocations)||data.allocations.length!==8||
        data.all!==undefined||data.stake!==undefined||data.animal!==undefined)
      throw new HttpsError('invalid-argument','Expected eight amounts');
     additions=data.allocations;
    }else{
     const all=data.all===true;
     if((all?data.animal!==-1:(!Number.isInteger(data.animal)||data.animal<0||data.animal>=8))||
        !Number.isSafeInteger(data.stake)||data.stake<=0)
      throw new HttpsError('invalid-argument','Invalid pick');
     additions=values.map((_,i)=>all||i===data.animal?data.stake:0);
    }
    let debit=0;
    for(let i=0;i<8;i++){
     const n=additions[i];
     if(!Number.isSafeInteger(n)||n<0||n>account.balance-debit)
      throw new HttpsError('invalid-argument','Invalid amount or insufficient game diamonds');
     debit+=n;
     values[i]+=n;
    }
    if(!debit)throw new HttpsError('invalid-argument','Empty selection');
    if(values.some((v,i)=>!Number.isSafeInteger(account.balance-debit+v*mult[i])))
     throw new HttpsError('out-of-range','Score overflow');
    account.balance-=debit;
    account.pending={round,animal:additions.findIndex(n=>n>0),stake:previous+debit,amounts:values};changed=true;
   }
   if(history&&account.last&&account.last.round<round&&!history.some(h=>h.round===account.last.round)){
    history.push({round:account.last.round,winner:account.last.winner});
    history.sort((a,b)=>b.round-a.round);
   }
   if(history&&!open)history.unshift({round,winner});
   const slip=account.pending??(account.last?.round===round?account.last:null);
   if(changed)tx.set(player,account);
   return {split:true,multi:true,receipts:account.receipts||[],...(history?{history:history.slice(0,12)}:{}),amounts:amounts(slip),round,serverNow:now,deadline:round*30000+(open?20000:30000),open,winner,pick:account.pending?.animal??-1,score:account.balance,last:account.last,stake:account.pending?.stake??0};
  });
 };
}
module.exports={create,settle};
