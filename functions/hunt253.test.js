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
test('practice pool charges once, rejects a second pick and pays after close',async()=>{
 const clock=Date.now;let time=300001;
 Date.now=()=>time;
 try{
  const store=new Map([['live_rooms/a',{closed:false}],['live_rooms/a/members/u',{uid:'u'}]]);
  function ref(key){return {key,collection:k=>ref(key+'/'+k),doc:k=>ref(key+'/'+k)};}
  const db={collection:ref,runTransaction:async fn=>{
   const writes=[];
   const value=await fn({
    get:async r=>({exists:store.has(r.key),ref:r,get:k=>store.get(r.key)?.[k],data:()=>structuredClone(store.get(r.key))}),
    set:(r,v)=>writes.push([r.key,v]),create:(r,v)=>writes.push([r.key,v])
   });
   for(const pair of writes)store.set(...pair);
   return value;
  }};
  const call=create({db,HttpsError:Error,requireAuth:()=> 'u'});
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
  store.delete('live_rooms/a/members/u');
  await assert.rejects(call(view),/permission-denied/);
 }finally{Date.now=clock;}
});
