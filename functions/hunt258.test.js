'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const {create,settle,ranks,gifts,dayOf}=require('./hunt258');
const sum=a=>a.reduce((s,v)=>s+v,0);
test('conservation, refunds and exact proportions across 800 pools',()=>{
 for(let count=1;count<=100;count++)for(let win=0;win<8;win++){
  const players=Array.from({length:count},(_,i)=>({amounts:Array.from({length:8},(_,j)=>(i*j+3*j)%47)}));
  const r=settle(players,win);
  assert.equal(sum(r.awards)+r.owner+r.gift,r.pool);
  assert.equal(r.refund,win===0||count===1);
  assert.equal(r.owner+r.gift,r.refund?0:Math.floor(r.pool/10));
  if(!r.refund)players.forEach((p,i)=>{
   if(!p.amounts[win])assert.equal(r.awards[i],0);
  });
 }
 const r=settle([{amounts:[100,0]},{amounts:[300,0]},{amounts:[0,600]}],0);
 assert.deepEqual(r.awards,[225,675,0]);assert.equal(r.gift,50);assert.equal(r.owner,50);
});
test('fifty leaders, five descending gifts and IST rollover',()=>{
 const top=ranks(Array.from({length:70},(_,i)=>({uid:String(i),played:i,score:70-i,wins:1})));
 assert.equal(top.length,50);assert.equal(top[0].played,69);
 assert.deepEqual(gifts(top,150),[50,40,30,20,10]);
 assert.equal(dayOf(Date.parse('2026-12-14T18:30Z')),'2026-12-15');
});
function memory(){
 const store=new Map();
 function snapshot(ref){
  const data=structuredClone(store.get(ref.path));
  return {exists:!!data,id:ref.path.split('/').pop(),data:()=>data,get:k=>data?.[k]};
 }
 function collection(path){
  const q={doc:id=>({path:path+'/'+id,collection:k=>collection(path+'/'+id+'/'+k)}),
   orderBy:k=>{q.sort=k;return q;},limit:n=>{q.n=n;return q;},
   where:(k,op,v)=>{const previous=q.match;q.match=d=>{const x=k==='id'?d.id:d.get(k);return (!previous||previous(d))&&(op==='<'?x<v:op==='<='?x<=v:op==='>='?x>=v:x===v);};return q;},
   get:async()=>{
    let docs=[...store.keys()].filter(k=>k.startsWith(path+'/')&&!k.slice(path.length+1).includes('/')).map(k=>snapshot({path:k}));
    if(q.match)docs=docs.filter(d=>q.match(d));
    if(q.sort)docs.sort((a,b)=>q.sort==='id'?b.id.localeCompare(a.id):b.get(q.sort)-a.get(q.sort));
    return {docs:docs.slice(0,q.n),empty:!docs.length};
   }};
  return q;
 }
 return {store,collection,runTransaction:async fn=>{
  const writes=[];
  const result=await fn({
   get:async r=>{assert.equal(writes.length,0);return r.path?snapshot(r):r.get();},
   set:(r,x)=>writes.push(()=>store.set(r.path,structuredClone(x))),
   delete:r=>writes.push(()=>store.delete(r.path)),
   update:(r,x)=>writes.push(()=>store.set(r.path,{...store.get(r.path),...x}))
  });
  for(const write of writes)write();return result;
 }};
}
test('20 players, 15 winners, history, no duplicate settlement or midnight credits',async()=>{
 const db=memory();let t=Date.parse('2026-12-14T18:29:00Z');
 const round=Math.floor(t/27000);t=round*27000;
 db.store.set('live_rooms/a',{closed:false});
 const {call,sweep}=create({db,clock:()=>t,draw:()=>2,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 const run=(i,data={},admin=false)=>call({auth:{uid:'p'+i,token:{admin}},data:{roomId:'a',action:'view',...data}});
 await assert.rejects(run(55),/permission-denied/);
 for(let i=0;i<20;i++){
  db.store.set('live_rooms/a/members/p'+i,{uid:'p'+i,name:'Member '+i,photoUrl:'https://lh3.googleusercontent.com/'+i});
  const pick={action:'pick',round,expected:0,animal:i<15?2:3,stake:550};
  const accepted=await run(i,pick);assert.equal(accepted.score,450);assert.equal(accepted.stop,-1);
  await assert.rejects(run(i,pick),/failed-precondition/);
 }
 t+=20000;
 for(const elapsed of [0,1000,5000,6999]){
  t=round*27000+20000+elapsed;
  await sweep();
  const spin=await run(0,{history:true});
  assert.equal(spin.stop,2);assert.equal(spin.open,false);assert.equal(spin.winner,-1);
  assert.equal(spin.revealAt-t,7000-elapsed);
  assert.equal(spin.score,450);assert.ok(spin.history.every(h=>h.round<round));
  assert.equal(spin.top.length,0);assert.equal(spin.receipts.length,0);
  await assert.rejects(run(0,{action:'pick',round,expected:550,animal:1,stake:1}),/failed-precondition/);
 }
 t=(round+1)*27000;
 const first=await run(0,{history:true});
 assert.equal(first.history[0].winners,15);
 assert.equal(first.history[0].myAward,660);
 assert.equal(first.history[0].podium.length,3);
 assert.equal(first.round,round+1);assert.equal(first.deadline-t,20000);
 assert.equal(first.open,true);assert.equal(first.history[0].pool,undefined);
 assert.ok(first.top.every(p=>!('score' in p)&&!('played' in p)&&!('uid' in p)));
 const loser=await run(19,{history:true});
 assert.equal(loser.history[0].myAward,0);
 assert.deepEqual(loser.history[0].podium,first.history[0].podium);
 assert.ok(loser.history[0].podium.every(x=>x.photo.startsWith('https://lh3.googleusercontent.com/')&&x.award===660&&!x.uid));
 assert.equal(first.todayWon,660);assert.equal(loser.todayWon,0);
 assert.equal(first.todayPlayed,550);assert.equal(first.playerCount,20);
 assert.equal(first.history[0].endedAt,t);
 assert.equal(sum(first.top.map(x=>x.bonus)),550);
 assert.equal(first.top.filter(x=>x.bonus>0).length,5);
 assert.equal(first.top.length,20);assert.equal(first.ownerToday,undefined);
 assert.equal(first.score,1110);assert.equal((await run(19)).score,450);
 assert.equal((await run(0,{},true)).ownerToday,550);
 await sweep();t+=60000;await sweep();await sweep();
 let credits=0,total=0;
 for(let i=0;i<20;i++){
  const a=await run(i);
  total+=a.score;credits+=a.gifts.length;
  assert.equal(a.receipts.length,1);
  assert.equal(a.previous.paid,true);
 }
 assert.equal(total+550,20000);assert.equal(credits,5);
});

test('live ranks move with new amounts, ignoring animals without entries',()=>{
 const {hot}=require('./hunt258');
 const rows=[{amounts:[0,20,0,2,0,19,21,7]}];
 assert.deepEqual(hot(rows),[6,1,5,7]);
 rows.push({amounts:[0,0,0,50,0,4,0,0]});
 assert.deepEqual(hot(rows),[3,5,6,1]);
 assert.deepEqual(hot([]),[]);
});

test('continuous empty rounds survive no viewers, missed schedules and replay',async()=>{
 const db=memory();let t=27000*1000;let draws=0;
 const {sweep}=create({db,clock:()=>t,draw:()=>draws++%8,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 await sweep();
 t+=27000*7;await sweep();
 const histories=()=>[...db.store.entries()].filter(([k])=>k.startsWith('hunt258History/')).map(([,v])=>v).sort((a,b)=>a.round-b.round);
 const first=histories();
 assert.deepEqual(first.map(r=>r.round),[999,1000,1001,1002,1003,1004,1005,1006]);
 for(const r of first){assert.equal(r.participants,0);assert.equal(r.pool,0);assert.equal(r.winners,0);assert.equal(r.gift,0);assert.equal(r.owner,0);assert.ok(r.winner>=0&&r.winner<8);}
 await sweep();assert.deepEqual(histories(),first);assert.equal(draws,8);
 assert.equal(db.store.get('hunt258Control/continuous').nextRound,1007);
 assert.ok(![...db.store.keys()].some(k=>/hunt258Players|hunt258Days|wallets\//.test(k)));
 t+=27000*3;await sweep();
 assert.deepEqual(histories().map(r=>r.round),Array.from({length:11},(_,i)=>999+i));
});

test('different Party rooms share the exact same round, locked destination and history',async()=>{
 const db=memory(),round=2000;let t=round*27000;let draws=0;
 const {call,sweep}=create({db,clock:()=>t,draw:()=>{draws++;return 4;},documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 for(const uid of ['a','b']){db.store.set('live_rooms/'+uid,{closed:false});db.store.set('live_rooms/'+uid+'/members/'+uid,{uid,name:uid});}
 const run=(uid,more={})=>call({auth:{uid,token:{}},data:{roomId:uid,action:'view',history:true,...more}});
 const one=await run('a'),two=await run('b');
 assert.equal(one.round,two.round);assert.equal(one.deadline,two.deadline);
 await run('a',{action:'pick',round,animal:4,stake:5,expected:0});
 await run('b',{action:'pick',round,animal:4,stake:5,expected:0});
 t+=20000;
 const x=await run('a'),y=await run('b');
 assert.equal(x.stop,y.stop);assert.equal(x.stop,4);assert.equal(x.revealAt,y.revealAt);
 t+=7000;await sweep();
 const endA=await run('a'),endB=await run('b');
 assert.equal(endA.history[0].winner,endB.history[0].winner);
 assert.deepEqual(endA.history[0].podium,endB.history[0].podium);
 assert.deepEqual(endA.receipts[0].amounts,endB.receipts[0].amounts);
 assert.equal(endA.history[0].winner,4);assert.equal(draws,2);
 assert.ok(![...db.store.keys()].some(k=>k.startsWith('wallets/')));
});

test('Hunt levels 1–50, retained receipt migration, no duplicate or refunded XP',async()=>{
 const {huntXp,huntLevel}=require('./hunt258');
 assert.equal(huntLevel(0),1);assert.equal(huntLevel(999),1);assert.equal(huntLevel(1000),2);
 assert.equal(huntLevel(48000),49);assert.equal(huntLevel(49000),50);assert.equal(huntLevel(999999),50);
 const legacy={receipts:[{round:1,stake:800,refund:false},{round:1,stake:800,refund:false},{round:2,stake:500,refund:true},{round:3,stake:300,refund:false}]};
 assert.equal(huntXp(legacy),1100);assert.equal(huntXp({...legacy,huntXp:1250}),1250);
 const db=memory(),id=3000;let t=id*27000;
 const {call,sweep}=create({db,clock:()=>t,draw:()=>2,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 db.store.set('live_rooms/h',{closed:false});
 for(const uid of ['a','b'])db.store.set('live_rooms/h/members/'+uid,{uid,name:uid});
 db.store.set('hunt258Players/a',{balance:2000,receipts:legacy.receipts,gifts:[]});
 const run=(uid,more={})=>call({auth:{uid,token:{}},data:{roomId:'h',action:'view',history:true,...more}});
 assert.equal((await run('a')).huntXp,1100);
 assert.equal((await run('b')).huntLevel,1);
 await run('a',{action:'pick',round:id,animal:2,stake:900,expected:0});await run('b',{action:'pick',round:id,animal:2,stake:100,expected:0});
 t+=27000;await sweep();await sweep();
 let a=await run('a'),b=await run('b');
 assert.equal(a.huntXp,2000);assert.equal(a.huntLevel,3);assert.equal(b.huntXp,100);
 assert.equal(a.history[0].participants,2);assert.equal(a.history[0].myStake,900);
 assert.equal(a.history[0].winner,b.history[0].winner);
 await run('a',{action:'pick',round:id+1,animal:2,stake:100,expected:0});
 t+=27000;await sweep();
 a=await run('a');assert.equal(a.huntXp,2000);assert.equal(a.history[0].refund,true);
 assert.ok(![...db.store.keys()].some(k=>k.startsWith('wallets/')));
});
test('legacy round history compares actual ending time rather than incompatible ids',async()=>{
 const db=memory();let t=27000*10000;
 const {call}=create({db,clock:()=>t,draw:()=>1,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 db.store.set('live_rooms/h',{closed:false});db.store.set('live_rooms/h/members/a',{uid:'a',name:'A'});
 const recentEnd=t;
 db.store.set('huntDraws253/9001',{winner:3}); // later timestamp; must not appear behind current history
 db.store.set('huntDraws253/8997',{winner:4}); // older timestamp
 const data=await call({auth:{uid:'a',token:{}},data:{roomId:'h',action:'view',history:true}});
 assert.equal(data.history[0].endedAt,recentEnd);
 assert.ok(data.history.every((r,i,all)=>i===0||r.endedAt<=all[i-1].endedAt));
 assert.ok(data.history.some(x=>x.legacy&&x.winner===4));
 assert.ok(!data.history.some(x=>x.legacy&&x.winner===3));
});


test('history pages use exclusive timestamp cursors and preserve verified outcomes',async()=>{
 const db=memory(),round=10000,t=round*27000;
 const {call}=create({db,clock:()=>t,draw:()=>1,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 db.store.set('live_rooms/h',{closed:false});
 db.store.set('live_rooms/h/members/a',{uid:'a',name:'A'});
 for(let i=1;i<=75;i++){
  const id=round-i;
  db.store.set('hunt258History/'+String(id).padStart(12,'0'),{round:id,winner:i%8,winners:i%3,participants:3,refund:false,podium:[]});
 }
 const run=(extra={})=>call({auth:{uid:'a',token:{}},data:{roomId:'h',action:'view',history:true,...extra}});
 const a=await run();assert.equal(a.history.length,50);assert.equal(a.historyHasMore,true);
 assert.equal(a.historyBefore,0);
 const cursor=a.history.at(-1).endedAt;
 const b=await run({historyBefore:cursor});
 assert.equal(b.history.length,25);assert.equal(b.historyHasMore,false);assert.equal(b.historyBefore,cursor);
 assert.ok(b.history.every(r=>r.endedAt<cursor));assert.equal(new Set([...a.history,...b.history].map(r=>r.round)).size,75);
 await assert.rejects(run({historyBefore:t+1}),/invalid-argument/);
});
test('view crossing a phase or round returns current authoritative time and status',async()=>{
 const db=memory(),round=4000;let t=round*27000+19999,advance=true;
 const original=db.runTransaction;
 db.runTransaction=async fn=>{const result=await original(fn);if(advance){advance=false;t+=2;}return result;};
 const {call}=create({db,clock:()=>t,draw:()=>3,documentId:()=>'id',requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{},HttpsError:Error});
 db.store.set('live_rooms/h',{closed:false});db.store.set('live_rooms/h/members/a',{uid:'a',name:'A'});
 const run=()=>call({auth:{uid:'a',token:{}},data:{roomId:'h',action:'view',history:true}});
 let result=await run();assert.equal(result.round,round);assert.equal(result.open,false);assert.equal(result.stop,3);assert.equal(result.deadline,(round+1)*27000);
 t=(round+1)*27000-1;advance=true;
 result=await run();assert.equal(result.round,round+1);assert.equal(result.open,true);assert.equal(result.history[0].round,round);assert.equal(result.history[0].winner,3);
 assert.equal(result.pickDeadline,(round+1)*27000+20000);
});
