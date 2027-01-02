'use strict';
// Closed-loop play points only. No access to payment, gift or cash wallets.
const PERIOD=27000, PICKS=20000;
const HUNT_XP_STEP=1000,HUNT_MAX_LEVEL=50,HUNT_XP_CAP=(HUNT_MAX_LEVEL-1)*HUNT_XP_STEP;
const {randomInt,createHash}=require('node:crypto');
const sum=xs=>xs.reduce((s,n)=>s+n,0);
const dayOf=t=>new Date(t+19800000).toISOString().slice(0,10);
function validXp(value){return Number.isSafeInteger(value)&&value>=0?Math.min(HUNT_XP_CAP,value):0;}
function huntXp(account){
 if(Number.isSafeInteger(account.huntXp)&&account.huntXp>=0)return validXp(account.huntXp);
 // Legacy account: only settled, non-refunded retained receipts can be verified.
 let xp=0;const rounds=new Set();
 for(const receipt of Array.isArray(account.receipts)?account.receipts:[]){
  if(!receipt||receipt.refund!==false||!Number.isSafeInteger(receipt.round)||rounds.has(receipt.round))continue;
  rounds.add(receipt.round);xp=Math.min(HUNT_XP_CAP,xp+validXp(receipt.stake));
 }
 return xp;
}
function huntLevel(xp){return 1+Math.floor(validXp(xp)/HUNT_XP_STEP);}
function share(pool,weights){
 const denominator=BigInt(sum(weights));
 if(!denominator)return weights.map(()=>0);
 const numerators=weights.map(w=>BigInt(pool)*BigInt(w));
 const out=numerators.map(n=>Number(n/denominator));
 const ordered=weights.map((_,i)=>i).sort((a,b)=>Number(numerators[b]%denominator-numerators[a]%denominator));
 for(let i=0,left=pool-sum(out);i<left;i++)out[ordered[i]]++;
 return out;
}
function hot(rows){
 const totals=Array.from({length:8},(_,animal)=>({animal,total:sum(rows.map(p=>p.amounts[animal]))}));
 return totals.filter(x=>x.total>0).sort((a,b)=>b.total-a.total||a.animal-b.animal).slice(0,4).map(x=>x.animal);
}
function settle(players,winner){
 const stakes=players.map(p=>sum(p.amounts)),pool=sum(stakes);
 const weights=players.map(p=>p.amounts[winner]);
 const refund=players.length<2||!sum(weights);
 const fee=refund?0:Math.floor(pool/10),gift=Math.floor(fee/2);
 const awards=refund?stakes:share(pool-fee,weights);
 return {pool,winner,refund,fee,gift,owner:fee-gift,awards,
  winners:refund?0:awards.filter(n=>n>0).length,participants:players.length};
}
function ranks(rows){
 return [...rows].filter(r=>r.played>0).sort((a,b)=>b.played-a.played||b.wins-a.wins||a.uid.localeCompare(b.uid)).slice(0,50);
}
function gifts(top,pool){return share(pool,top.slice(0,5).map((_,i)=>5-i));}
function photo(value){
 if(typeof value!=='string'||value.length>1024)return '';
 if(/^kingphoto:\/\/[A-Za-z0-9_.:/-]+$/.test(value))return value;
 try{
  const u=new URL(value);
  if(u.protocol==='https:'&&!u.username&&!u.password&&/^(?:[a-z0-9-]+\.)*(?:googleusercontent\.com|firebasestorage\.googleapis\.com|storage\.googleapis\.com)$/.test(u.hostname))return value;
 }catch{}
 return '';
}
function create({db,HttpsError,requireAuth,assertActiveUser,documentId=()=>require('firebase-admin/firestore').FieldPath.documentId(),clock=Date.now,draw=()=>randomInt(8)}){
 const col=n=>db.collection('hunt258'+n);
 const player=id=>col('Players').doc(id);
 const key=id=>String(id).padStart(12,'0');
 const blank=()=>({balance:1000,receipts:[],gifts:[],huntXp:0});
 const safe=(condition,code='invalid-argument')=>{if(!condition)throw new HttpsError(code,'Check Hunt round, amounts or membership');};
 const read=async(tx,refs)=>Promise.all(refs.map(ref=>tx.get(ref)));
 async function close(id,allowEmpty=false){
  if(!Number.isSafeInteger(id)||id<0)return;
  const ref=col('Open').doc(key(id)),historyRef=col('History').doc(key(id)),day=dayOf(id*PERIOD),daily=col('Days').doc(day);
  await db.runTransaction(async tx=>{
   const [snap,finished]=await read(tx,[ref,historyRef]);
   if(finished.exists||clock()<(id+1)*PERIOD||(!snap.exists&&!allowEmpty))return;
   const rows=snap.exists?snap.data().rows:[];
   // Empty rounds produce a real draw, but never create a player, wallet, fee or prize.
   if(!rows.length){
    const {awards,...result}=settle([],snap.get("stop")??draw());
    tx.set(historyRef,{round:id,podium:[],...result});
    if(snap.exists)tx.delete(ref);
    return;
   }
   const stats=rows.map(p=>daily.collection('scores').doc(p.uid));
   const [book,accounts,scores]=await Promise.all([tx.get(daily),read(tx,rows.map(p=>player(p.uid))),read(tx,stats)]);
   const ledger=book.exists?book.data():{day,top:[],pool:0,owner:0,gift:0,paid:false};
   safe(!ledger.paid,'failed-precondition');
   const {awards,...result}=settle(rows,snap.get("stop")??draw());
   const podium=result.refund?[]:rows.map((p,i)=>({name:p.name,photo:photo(p.photo),award:awards[i]}))
    .filter(p=>p.award>0).sort((a,b)=>b.award-a.award||a.name.localeCompare(b.name))
    .slice(0,3);
   const changed=new Map(ledger.top.map(r=>[r.uid,r]));
   rows.forEach((p,i)=>{
    const a=accounts[i].data(),award=awards[i],stake=sum(p.amounts);
    a.balance+=award;
    a.huntXp=Math.min(HUNT_XP_CAP,huntXp(a)+(result.refund?0:validXp(stake)));
    a.receipts=[{round:id,amounts:p.amounts,award,stake,...result},...a.receipts].sort((x,y)=>y.round-x.round).slice(0,50);
    tx.set(player(p.uid),a);
    if(!result.refund){
     const entry=scores[i].exists?scores[i].data():{uid:p.uid,wins:0,score:0,name:p.name};
     if(!scores[i].exists)ledger.count=(ledger.count||0)+1;
     if(award>0)entry.wins++;
     entry.played=(entry.played||0)+stake;entry.score+=award;entry.name=p.name;entry.photo=photo(p.photo);
     tx.set(stats[i],entry);changed.set(p.uid,entry);
    }
   });
   ledger.top=ranks(changed.values());ledger.pool+=result.pool;ledger.owner+=result.owner;ledger.gift+=result.gift;
   tx.set(daily,ledger);
   tx.set(historyRef,{round:id,podium,...result});
   tx.delete(ref);
  });
 }
 async function pay(day){
  const ref=col('Days').doc(day);
  await db.runTransaction(async tx=>{
   const d=await tx.get(ref);
   if(!d.exists||d.get('paid')||day>=dayOf(clock()))return;
   const end=Date.parse(day+'T00:00:00+05:30')+86400000;
   const pending=await tx.get(col('Open').where('round','<',end/PERIOD).limit(1));
   if(!pending.empty)return;
   const {gift}=d.data(),top=d.get("top").slice(0,5),awards=gifts(top,gift);
   const accounts=await read(tx,top.map(r=>player(r.uid)));
   safe(sum(awards)===gift,'failed-precondition');
   top.forEach((r,i)=>{
    if(!awards[i])return;
    const a=accounts[i].data();a.balance+=awards[i];
    a.gifts=[{day,rank:i+1,amount:awards[i]},...a.gifts].slice(0,30);
    tx.set(player(r.uid),a);
   });
   tx.update(ref,{paid:true,awards});
  });
 }
 async function sweep(){
  const last=Math.floor(clock()/PERIOD)-1;
  const ready=await col('Open').where('round','<=',last).limit(30).get();
  for(const d of ready.docs)await close(d.get('round'));
  // Persist a shared cursor so scheduler retries and temporary outages cannot skip rounds.
  const cursor=col('Control').doc('continuous');
  let next=await db.runTransaction(async tx=>{
   const state=await tx.get(cursor);
   if(state.exists)return state.get('nextRound');
   tx.set(cursor,{nextRound:Math.max(0,last)});
   return Math.max(0,last);
  });
  safe(Number.isSafeInteger(next)&&next>=0,'failed-precondition');
  // Bounded catch-up; overlapping invocations safely reuse each history document.
  for(let n=0;n<120&&next<=last;n++,next++){
   await close(next,true);
   const done=next;
   await db.runTransaction(async tx=>{
    const state=await tx.get(cursor);
    if(state.get('nextRound')===done)tx.update(cursor,{nextRound:done+1});
   });
  }
  const days=await col('Days').where('paid','==',false).limit(30).get();
  for(const d of days.docs)await pay(d.id);
 }
 async function callOnce(req){
  const uid=requireAuth(req),data=req.data||{};
  safe(typeof data.roomId==='string'&&/^[A-Za-z0-9_-]{1,128}$/.test(data.roomId)&&['view','pick'].includes(data.action));
  await assertActiveUser(uid);
  const room=db.collection('live_rooms').doc(data.roomId),member=room.collection('members').doc(uid);
  // The view request may have crossed a boundary while settling older rounds.
  const now=clock(),id=Math.floor(now/PERIOD),open=now%PERIOD<PICKS;
  const before=data.historyBefore;
  safe(before===undefined||(data.action==='view'&&data.history===true&&Number.isSafeInteger(before)&&before>0&&before<=now));
  const ref=col('Open').doc(key(id)),daily=col('Days').doc(dayOf(now));
  const admin=req.auth.token?.admin===true;
  if(data.action==='view'){
   const ready=await col('Open').where('round','<=',Math.floor((now-PERIOD)/PERIOD)).limit(2).get();
   for(const d of ready.docs)await close(d.get('round'));
   // An active viewer gets the previous round immediately, even before the minute scheduler.
   await close(id-1,true);
  }
  return db.runTransaction(async tx=>{
   const [r,m,account,board,book,result]=await read(tx,[room,member,player(uid),ref,daily,col('History').doc(key(id))]);
   safe(r.exists&&r.get('closed')!==true&&m.exists&&m.get('uid')===uid,'permission-denied');
   const a=account.exists?account.data():blank(),rows=board.exists?board.data().rows:[];
   const xp=huntXp(a);
   const mine=rows.find(p=>p.uid===uid);
   const amounts=mine?mine.amounts:Array(8).fill(0);
   const ledger=book.exists?book.data():{top:[],gift:0,owner:0,pool:0};
   const mineToday=await tx.get(daily.collection('scores').doc(uid));
   const projected=gifts(ledger.top,ledger.gift);
   let history,previous,historyHasMore=false;
   const past=await tx.get(col('Days').doc(dayOf(now-86400000)));
   if(past.exists){
    previous={day:past.id,paid:past.get('paid'),top:past.get('top').map(({name,photo:dp,wins},i)=>({name,photo:photo(dp),wins,bonus:past.get('awards')?.[i]||0})),
     ...(admin?{owner:past.get('owner')}:{})};
   }
   if(data.history===true){
    // Pagination uses a timestamp cursor, not the legacy engine's round ID.
    const cutoff=before??id*PERIOD+1;
    const upper=Math.ceil(cutoff/PERIOD)-1;
    const recent=await tx.get(col('History').where('round','<',upper).orderBy('round','desc').limit(51));
    historyHasMore=recent.docs.length>=50;
    history=recent.docs.slice(0,50).map(d=>{
     const {round,winner,winners,refund,participants,podium=[]}=d.data();
     const mine=a.receipts.find(x=>x.round===round);
     return {round,endedAt:(round+1)*PERIOD,winner,winners,refund,podium,...(Number.isSafeInteger(participants)?{participants}:{}),...(mine?{myAward:mine.award,myStake:mine.stake}:{})};
    });
    if(history.length<50){
     // Old rounds used a different interval; IDs cannot be compared across engines.
     const earliest=history.at(-1)?.endedAt??cutoff;
     const oldUpper=Math.ceil(earliest/30000)-1;
     // Legacy documents have only a winner and their string ID. A bounded
     // ascending key scan is supported by the Firestore emulator and avoids
     // an unbounded read of the entire old collection.
     const lower=Math.max(0,oldUpper-1000);
     const old=oldUpper>0?await tx.get(db.collection('huntDraws253').where(documentId(),'>=',String(lower)).where(documentId(),'<',String(oldUpper)).orderBy(documentId(),'asc').limit(1000)):{docs:[]};
     const legacy=old.docs.map(d=>({round:Number(d.id),endedAt:(Number(d.id)+1)*30000,winner:d.get('winner'),legacy:true}))
      .filter(r=>Number.isSafeInteger(r.round)&&r.round>=0&&Number.isSafeInteger(r.endedAt)&&r.endedAt<earliest&&Number.isInteger(r.winner)&&r.winner>=0&&r.winner<8)
      .sort((a,b)=>b.endedAt-a.endedAt);
     historyHasMore=historyHasMore||legacy.length>50-history.length;
     history.push(...legacy.slice(0,50-history.length));
    }
   }
   if(data.action==='pick'){
    const t=clock();
    safe(open&&!result.exists&&data.round===id&&Math.floor(t/PERIOD)===id&&t%PERIOD<PICKS&&data.expected===sum(amounts),'failed-precondition');
    safe(mine||rows.length<100,'resource-exhausted');
    let extra=data.allocations;
    if(extra===undefined){
     safe(Number.isSafeInteger(data.stake)&&data.stake>0);
     safe(data.all===true?data.animal===-1:Number.isInteger(data.animal)&&data.animal>=0&&data.animal<8);
     extra=amounts.map((_,i)=>data.all===true||data.animal===i?data.stake:0);
    }else safe(data.stake===undefined&&data.all===undefined&&data.animal===undefined);
    safe(Array.isArray(extra)&&extra.length===8);
    let debit=0;
    for(let i=0;i<8;i++){
     safe(Number.isSafeInteger(extra[i])&&extra[i]>=0&&extra[i]<=a.balance-debit);
     debit+=extra[i];amounts[i]+=extra[i];
    }
    safe(debit>0);a.balance-=debit;a.huntXp=xp;
    const name=String(m.get('name')||'Player').replace(/[\r\n]/g,' ').slice(0,24)+' · '+createHash('sha256').update(uid).digest('hex').slice(0,6);
    if(!mine)rows.push({uid,name,amounts,photo:photo(m.get('photoUrl'))});
    // Keep the draw private until all entries are locked. Concurrent writers
    // retry against the same Firestore document and retain the first draw.
    tx.set(ref,{round:id,rows,stop:board.get("stop")??draw()});tx.set(player(uid),a);
   }
   let stop=-1;
   if(!open&&!result.exists&&clock()<(id+1)*PERIOD){
    stop=board.get("stop")??draw();
    if(board.get("stop")==null)tx.set(ref,{round:id,rows,stop});
   }
   const last=a.receipts.find(x=>x.round===id);

   const myRank=ledger.top.findIndex(r=>r.uid===uid)+1;
   return {...(previous?{previous}:{}),multi:true,split:true,round:id,serverNow:clock(),roundStart:id*PERIOD,pickDeadline:id*PERIOD+PICKS,deadline:id*PERIOD+(open?PICKS:PERIOD),revealAt:(id+1)*PERIOD,open,
    score:a.balance,huntXp:xp,huntLevel:huntLevel(xp),amounts:last?.amounts||amounts,winner:result.exists?result.get('winner'):-1,
    award:last?.award||0,refund:result.exists&&result.get('refund'),winners:result.exists?result.get('winners'):0,
    hot:hot(rows),stop,
    participants:result.exists?result.get('participants'):rows.length,
    todayWon:mineToday.get('score')||0,todayPlayed:mineToday.get('played')||0,playerCount:ledger.count||0,myRank,
    top:ledger.top.map(({name,wins,photo:dp},i)=>({name,wins,photo:photo(dp),bonus:projected[i]||0})),
    gifts:a.gifts,receipts:a.receipts.map(({round,amounts,award,stake,winner,refund,winners})=>({round,amounts,award,stake,winner,refund,winners})),...(history?{history,historyHasMore,historyBefore:before??0}:{}),
    ...(admin?{ownerToday:ledger.owner,volumeToday:ledger.pool}:{})};
  });
 }
 async function call(req){
  if(req.data?.action!=='view')return callOnce(req);
  for(let attempt=0;attempt<3;attempt++){
   const result=await callOnce(req);
   const now=clock();
   if(result.round===Math.floor(now/PERIOD)&&result.open===(now%PERIOD<PICKS)&&result.deadline>now)return result;
  }
  throw new HttpsError('failed-precondition','Shared Hunt round changed; refresh');
 }
 return {call,sweep};
}
module.exports={hot,create,settle,ranks,gifts,share,dayOf,huntXp,huntLevel};

