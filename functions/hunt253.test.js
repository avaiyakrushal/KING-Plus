const test=require('node:test'),assert=require('node:assert/strict');
const {settle,create}=require('./hunt253');
test('all practice multipliers settle once, never before draw',()=>{
 [5,5,5,5,10,15,25,45].forEach((m,animal)=>{
  const a={balance:990,pending:{round:7,animal,stake:10}};
  settle(a,7,true,animal);assert.equal(a.balance,990);
  settle(a,7,false,animal);settle(a,8,true,animal);
  assert.equal(a.balance,990+10*m);assert.equal(a.pending,null);
 });
 const lost={balance:990,pending:{round:6,animal:2,stake:10}};
 settle(lost,7,true,1);assert.equal(lost.balance,990);assert.equal(lost.last.award,0);
});
test('invalid room denied before any database action',async()=>{
 const fn=create({db:{},HttpsError:Error,requireAuth:()=> 'u'});
 await assert.rejects(fn({data:{roomId:'bad/path',action:'pick'}}),/invalid-argument/);
});
test('practice pool charges once, rejects a replay and pays after close',async()=>{
 const clock=Date.now;let time=300001;
 Date.now=()=>time;
 try{
  const store=new Map([['live_rooms/a',{closed:false}],['live_rooms/a/members/u',{uid:'u'}]]);
  function ref(key){return {key,orderBy:(field,direction)=>{
   assert.equal(direction,'desc');
   return {startAt:id=>({limit:n=>({docs:[...store].filter(([k])=>k.startsWith(key+'/')&&Number(k.split('/')[1])<=Number(id))
    .reverse().slice(0,n).map(([k,v])=>({id:k.split('/')[1],get:f=>v[f]}))})})};
  },collection:k=>ref(key+'/'+k),doc:k=>ref(key+'/'+k)};}
  const db={collection:ref,runTransaction:async fn=>{
   const writes=[];
   const value=await fn({
    get:async r=>r.docs?r:({exists:store.has(r.key),ref:r,get:k=>store.get(r.key)?.[k],data:()=>structuredClone(store.get(r.key))}),
    set:(r,v)=>writes.push([r.key,v]),create:(r,v)=>writes.push([r.key,v])
   });
   for(const pair of writes)store.set(...pair);
   return value;
  }};
  const call=create({db,documentId:()=>"id",HttpsError:Error,requireAuth:()=> 'u'});
  const pick={data:{roomId:'a',action:'pick',round:10,animal:7,stake:10}};
  const view={data:{roomId:'a',action:'view'}};
  assert.equal((await call(view)).winner,-1);
  await assert.rejects(call({data:{...pick.data,stake:-10}}),/invalid-argument/);
  assert.equal((await call(pick)).score,990);
  await assert.rejects(call(pick),/failed-precondition/);
  store.set('huntDraws253/10',{winner:7});time=320100;
  assert.equal((await call(view)).score,1440);
  assert.equal((await call(view)).score,1440);
  await assert.rejects(call(pick),/failed-precondition/);
  time=330001;
  let expected=0;
  const place=(animal,stake)=>call({data:{...pick.data,round:11,animal,stake,expected}});
  for(let i=0;i<8;i++){
   const response=await place(i,i+1);
   await assert.rejects(place(i,i+1),/failed-precondition/);
   expected+=i+1;
   assert.equal(response.score,1440-expected);
   assert.equal(response.amounts[i],i+1);
  }
  for(const invalid of [0,1.2,1405,-1,NaN,"10"])await assert.rejects(place(0,invalid),/invalid-argument/);
  const all=await place(7,1404);
  assert.equal(all.score,0);
  assert.deepEqual(all.amounts,[1,2,3,4,5,6,7,1412]);
  expected=1440;
  await assert.rejects(place(0,1),/invalid-argument/);
  store.set('huntDraws253/11',{winner:2});time=350100;
  const result=await call({data:{...view.data,history:true}});
  assert.deepEqual(result.history,[{round:11,winner:2},{round:10,winner:7}]);
  assert.equal(result.score,15);
  assert.equal((await call(view)).score,15);
  time=360001;
  assert.deepEqual((await call(view)).amounts,Array(8).fill(0));
  const batch={data:{...pick.data,round:12,animal:-1,all:true,stake:1,expected:0}};
  await assert.rejects(call({data:{...batch.data,stake:2}}),/invalid-argument/);
  const placed=await call(batch);
  assert.deepEqual(placed.amounts,Array(8).fill(1));
  assert.equal(placed.score,7);
  await assert.rejects(call(batch),/failed-precondition/);
  time=390001;
  const resumed=await call({data:{...view.data,history:true}});
  assert.equal(resumed.history[0].round,12);
  assert.equal(resumed.receipts[0].winner,resumed.history[0].winner);
  assert.equal(resumed.receipts[0].stake,8);
  assert.equal(resumed.score,7+resumed.receipts[0].award);
  assert.deepEqual((await call(view)).receipts,resumed.receipts);
  const split=allocations=>call({data:{roomId:'a',action:'pick',round:13,expected:0,allocations}});
  for(const bad of [[],Array(8).fill(0),Array(8).fill(-1),Array(8).fill(0.5),Array(8).fill('1'),
    Array(9).fill(1),[1,2,3,4,5,6,7,resumed.score],Array(8).fill(Number.MAX_SAFE_INTEGER)]){
   await assert.rejects(split(bad),/invalid-argument/);
  }
  assert.equal((await call(view)).score,resumed.score);
  const picks=[1,0,2,0,0,3,0,resumed.score-6];
  time=409999;
  const full=await split(picks);
  assert.equal(full.score,0);
  assert.deepEqual(full.amounts,picks);
  await assert.rejects(split(picks),/failed-precondition/);
  time=410000;
  store.set('huntDraws253/13',{winner:5});
  await assert.rejects(split(picks),/failed-precondition/);
  assert.equal((await call(view)).score,45);
  assert.equal((await call(view)).receipts[0].stake,resumed.score);
  store.delete('live_rooms/a/members/u');
  await assert.rejects(call(view),/permission-denied/);
 }finally{Date.now=clock;}
});

test('only the latest twelve player receipts are retained',()=>{
 const account={balance:0};
 for(let round=1;round<=30;round++){
  account.pending={round,stake:8,amounts:Array(8).fill(1)};
  settle(account,round,false,round%8);
 }
 assert.deepEqual(account.receipts.map(x=>x.round),Array.from({length:12},(_,i)=>30-i));
});
