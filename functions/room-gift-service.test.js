'use strict';
const {test}=require('node:test');
const assert=require('node:assert/strict');
const {createGiftService}=require('./room-gift-service');
const {priceFor}=require('./gift-catalog');
// Transaction harness: isolate writes until commit, serialize contenders and
// deliberately rerun the callback once to model Firestore optimistic retries.
class Database {
 constructor(){this.data=new Map();this.tail=Promise.resolve();this.retry=false;}
 collection(path){return {doc:name=>this.ref(path+'/'+name),where:(field,op,value)=>({path,filter:{field,op,value}})};}
 ref(path){return {path,collection:name=>this.collection(path+'/'+name)};}
 async runTransaction(callback){
  let release;const turn=new Promise(r=>release=r);const prev=this.tail;this.tail=turn;await prev;
  try{
   const run=async()=>{const writes=[];let wrote=false;const result=await callback({
    get:async ref=>{
     assert.equal(wrote,false,'transaction read after write');
     if(ref.filter){
      assert.equal(ref.filter.op,'==');
      const prefix=ref.path+'/';
      const docs=[...this.data].filter(([path,value])=>path.startsWith(prefix)&&!path.slice(prefix.length).includes('/')
        &&value[ref.filter.field]===ref.filter.value).map(([path])=>({id:path.slice(prefix.length)}));
      return {docs};
     }
     const value=this.data.get(ref.path);
     return {exists:value!==undefined,data:()=>value,get:key=>value?.[key]};
    },
    set:(ref,value,opts)=>{wrote=true;writes.push([ref.path,value,opts]);}
   });return {result,writes};};
   if(this.retry)await run();const {result,writes}=await run();
   for(const [path,value,opts] of writes)this.data.set(path,opts?.merge?{...this.data.get(path),...value}:value);
   return result;
  }finally{release();}
 }
}
function setup(){
 const db=new Database();
 for(const uid of ['sender','receiver']){
  db.data.set('public_profiles/'+uid,{displayName:uid});
  db.data.set('live_rooms/room/members/'+uid,{uid});
 }
 db.data.set('live_rooms/room',{closed:false});
 db.data.set('wallets/sender',{coins:1000,vipPoints:42,rechargeDiamondsTotal:42});
 db.data.set('wallets/receiver',{coins:9,giftScore:10});
 const send=createGiftService({db,timestamp:()=>12345});
 const request={senderUid:'sender',targetUid:'receiver',giftName:'Gold Rose x3',cost:150,requestId:'request-1',roomId:'room'};
 return {db,send,request};
}
test('one atomic commit debits, credits recognition, records history and publishes room gift/chat',async()=>{
 const {db,send,request}=setup();const result=await send(request);
 assert.equal(db.data.get('wallets/sender').coins,850);
 assert.equal(db.data.get('wallets/sender').vipPoints,42);
 assert.equal(db.data.get('wallets/receiver').coins,9);
 assert.equal(db.data.get('wallets/receiver').giftScore,160);
 assert.equal(db.data.get('wallet_ledger/'+result.giftId).quantity,3);
 assert.equal(db.data.get('live_rooms/room/events/'+result.giftId).giftValue,150);
 assert.equal(db.data.get('live_rooms/room/messages/'+result.giftId).senderUid,'sender');
});
test('concurrent retries after lost response charge once and return same event',async()=>{
 const {db,send,request}=setup();db.retry=true;
 const results=await Promise.all(Array.from({length:10},()=>send(request)));
 assert.equal(new Set(results.map(x=>x.giftId)).size,1);
 assert.equal(results.filter(x=>!x.idempotent).length,1);
 assert.equal(db.data.get('wallets/sender').coins,850);assert.equal(db.data.get('wallets/receiver').giftScore,160);
});
for(const change of [{targetUid:'other'},{cost:50,giftName:'Gold Rose x1'},{roomId:null}])
 test('request ID reuse with changed purchase rejected '+JSON.stringify(change),async()=>{
  const {db,send,request}=setup();await send(request);
  await assert.rejects(send({...request,...change}),{code:'already-exists'});assert.equal(db.data.get('wallets/sender').coins,850);
 });
for(const change of [{cost:1},{cost:'150'},{giftName:'Unknown x3'},{giftName:'Gold Rose x10',cost:500},{requestId:''},{roomId:""},{targetUid:'sender'}])
 test('invalid catalog, price or identity rejected '+JSON.stringify(change),async()=>{
  const {db,send,request}=setup();await assert.rejects(send({...request,...change}));assert.equal(db.data.get('wallets/sender').coins,1000);
 });
for(const scenario of ['closed','left','blocked','banned','insufficient','overflow'])
 test('no partial balance, history or event writes: '+scenario,async()=>{
  const {db,send,request}=setup();
  if(scenario==='closed')db.data.set('live_rooms/room',{closed:true});
  if(scenario==='left')db.data.delete('live_rooms/room/members/receiver');
  if(scenario==='blocked')db.data.set('blocks/receiver_sender',{});
  if(scenario==='banned')db.data.set('bans/sender',{active:true});
  if(scenario==='insufficient')db.data.set('wallets/sender',{coins:100});
  if(scenario==='overflow')db.data.set('wallets/receiver',{giftScore:1000000000});
  const before=JSON.stringify([...db.data]);await assert.rejects(send(request));assert.equal(JSON.stringify([...db.data]),before);
 });
for(const qty of [49,99,499]) test('bulk gift '+qty+' charges exact catalog price once',async()=>{
 const {db,send,request}=setup();db.data.set('wallets/sender',{coins:50000});
 const cost=50*qty;const bulk={...request,giftName:'Gold Rose x'+qty,cost};
 const a=await send(bulk),b=await send(bulk);
 assert.equal(a.giftId,b.giftId);assert.equal(b.idempotent,true);
 assert.equal(db.data.get('wallets/sender').coins,50000-cost);
 assert.equal(db.data.get('wallets/receiver').giftScore,10+cost);
 assert.equal(db.data.get('live_rooms/room/events/'+a.giftId).giftQty,qty);
});
test('bulk catalog keeps transaction ceiling and rejects arbitrary quantities',()=>{
 for(const qty of [0,10,48,100,498,500])assert.equal(priceFor('Gold Rose x'+qty),null);
 assert.equal(priceFor('KING Throne x499'),null);
 assert.equal(priceFor('Gold Rose x499').total,24950);
});
test('direct profile gift shares the same catalog and history without room event',async()=>{
 const {db,send,request}=setup();const result=await send({...request,roomId:null});
 assert.equal(result.ok,true);assert.equal(db.data.get('wallets/sender').coins,850);
 assert.equal(db.data.has('live_rooms/room/events/'+result.giftId),false);
});
test('trusted Super Admin unlimited gift does not debit the finite wallet balance',async()=>{
 const {db,send,request}=setup();
 const result=await send({...request,unlimitedSender:true});
 assert.equal(result.ok,true);assert.equal(result.unlimited,true);assert.equal(result.balance,null);
 assert.equal(db.data.get('wallets/sender').coins,1000);
 assert.equal(db.data.get('wallets/receiver').giftScore,160);
 assert.equal(db.data.get('wallet_ledger/'+result.giftId).cost,150);
 assert.equal(db.data.get('wallet_operations/'+result.giftId).unlimitedSender,true);
 const retry=await send({...request,unlimitedSender:false});
 assert.equal(retry.idempotent,true);assert.equal(retry.unlimited,true);assert.equal(retry.balance,null);
 assert.equal(db.data.get('wallets/receiver').giftScore,160);
});

const filterGift = (request, giftName = 'Aurora') => ({
 ...request,giftName:giftName+' x1',cost:priceFor(giftName+' x1').total,filterOnly:true
});

test('Party filter purchase atomically charges the catalog cost and binds a 30-second effect to the current recipient visit',async()=>{
 const {db,send,request}=setup();
 db.data.set('wallets/sender',{coins:1000000});
 db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'visit-7'});
 db.data.set('live_rooms/room/seats/2',{uid:'receiver',micOn:false});
 const input=filterGift(request);
 const result=await send({...input,giftFilterId:'forged',giftFilterDurationMs:999999,giftFilterSessionId:'other'});
 const event=db.data.get('live_rooms/room/events/'+result.giftId);
 assert.equal(event.targetUid,'receiver');
 assert.equal(event.giftFilterId,'aurora');
 assert.equal(event.giftFilterDurationMs,30000);
 assert.equal(event.giftFilterSessionId,'visit-7');
 assert.equal(event.createdAt,12345);
 assert.equal(db.data.get('wallets/sender').coins,1000000-input.cost);
 assert.equal(db.data.get('wallets/receiver').giftScore,10+input.cost);
 assert.equal(db.data.get('wallet_ledger/'+result.giftId).cost,input.cost);
 assert.equal(db.data.get('live_rooms/room/messages/'+result.giftId).giftFilterId,undefined);
 assert.equal(db.data.get('wallet_operations/'+result.giftId).giftFilterId,'aurora');
 db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'visit-new'});
 db.data.delete('live_rooms/room/seats/2');
 const before=JSON.stringify([...db.data]);
 const replay=await send(input);
 assert.equal(replay.giftId,result.giftId);assert.equal(replay.idempotent,true);
 assert.equal(JSON.stringify([...db.data]),before);
});

test('only the intended six catalog gifts publish effects in Party',async()=>{
 for(const [name,effect] of [
  ['Universe','universe'],['Aurora','aurora'],['Meteor Shower','meteor-shower'],
  ['Moon Walk','moon-walk'],['VIP Crown','vip-crown'],['Emperor Crown','emperor-crown'],
 ]){
  const {db,send,request}=setup();
  db.data.set('wallets/sender',{coins:1000000});
  db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'recipient-visit'});
  db.data.set('live_rooms/room/seats/2',{uid:'receiver',micOn:false});
  const result=await send(filterGift(request,name));
  assert.equal(db.data.get('live_rooms/room/events/'+result.giftId).giftFilterId,effect);
 }
});

test('specialized filter purchases reject a missing recipient visit, non-filter gift, direct route or forged price without changing data',async()=>{
 const {db,send,request}=setup();
 db.data.set('wallets/sender',{coins:1000000});
 const input=filterGift(request);
 const before=JSON.stringify([...db.data]);
 await assert.rejects(send(input),{code:'failed-precondition'});
 await assert.rejects(send({...request,filterOnly:true}),{code:'invalid-argument'});
 await assert.rejects(send({...input,roomId:null}),{code:'invalid-argument'});
 await assert.rejects(send({...input,cost:1}),{code:'invalid-argument'});
 assert.equal(JSON.stringify([...db.data]),before);
});

test('old generic gift routes retain legacy behavior and cannot replay a past generic purchase as a new filter',async()=>{
 const {db,send,request}=setup();
 db.data.set('wallets/sender',{coins:1000000});
 const input=filterGift(request);
 const generic=await send({...input,filterOnly:false});
 assert.equal(db.data.get('live_rooms/room/events/'+generic.giftId).giftFilterId,undefined);
 db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'updated-visit'});
 const before=JSON.stringify([...db.data]);
 await assert.rejects(send(input),{code:'failed-precondition'});
 assert.equal(JSON.stringify([...db.data]),before);
 const audience=await send({...input,filterOnly:false,requestId:'audience-generic'});
 assert.equal(db.data.get('live_rooms/room/events/'+audience.giftId).giftFilterId,undefined);
 db.data.set('live_rooms/room/seats/3',{uid:'receiver',micOn:false});
 const upgraded=await send({...input,filterOnly:false,requestId:'with-modern-session'});
 assert.equal(db.data.get('live_rooms/room/events/'+upgraded.giftId).giftFilterId,'aurora');
 const direct=await send({...input,filterOnly:false,requestId:'direct-gift',roomId:null});
 assert.equal(db.data.has('live_rooms/room/events/'+direct.giftId),false);
 assert.equal(db.data.get('wallet_operations/'+direct.giftId).giftFilterId,undefined);
});


test('a filter cannot charge while its recipient lacks an eligible seat',async()=>{
 const {db,send,request}=setup();
 db.data.set('wallets/sender',{coins:1000000});
 db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'active-visit'});
 db.data.set('live_rooms/room',{closed:false,maxSeats:8,ownerUid:'sender',hostConsoleEnabled:true});
 const input=filterGift(request);
 const denied=async()=>{
  const before=JSON.stringify([...db.data]);
  await assert.rejects(send(input),{code:'failed-precondition',message:'The recipient must occupy a mic seat to receive a filter.'});
  assert.equal(JSON.stringify([...db.data]),before);
 };
 await denied();
 db.data.set('live_rooms/room/seats/01',{uid:'receiver',micOn:true});
 db.data.set('live_rooms/room/seats/9',{uid:'receiver',micOn:true});
 db.data.set('live_rooms/room/seats/13',{uid:'receiver',micOn:true});
 db.data.set('live_rooms/room/seats/2',{uid:'someone-else',micOn:true});
 await denied();
 db.data.set('live_rooms/room',{closed:false,maxSeats:8,ownerUid:'receiver',hostConsoleEnabled:false});
 await denied();
 db.data.set('live_rooms/room',{closed:false,maxSeats:8,ownerUid:'receiver',hostConsoleEnabled:true});
 const consoleGift=await send(input);
 assert.equal(db.data.get('live_rooms/room/events/'+consoleGift.giftId).giftFilterId,'aurora');
});

test('larger room seat layouts are honored for filter delivery',async()=>{
 const {db,send,request}=setup();
 db.data.set('wallets/sender',{coins:1000000});
 db.data.set('live_rooms/room',{closed:false,maxSeats:12});
 db.data.set('live_rooms/room/members/receiver',{uid:'receiver',sessionId:'active-visit'});
 db.data.set('live_rooms/room/seats/12',{uid:'receiver',micOn:false});
 const result=await send(filterGift(request));
 assert.equal(db.data.get('live_rooms/room/events/'+result.giftId).giftFilterId,'aurora');
});

test('member-follow room rejects stale visit grants atomically before allowing a valid gift',async()=>{
 const {db,send,request}=setup();
 const path='live_rooms/room';
 db.data.set(path,{closed:false,entranceMode:'member_follow',ownerUid:'sender',entryEpoch:'new-entry'});
 db.data.set(path+'/members/receiver',{uid:'receiver',sessionId:'current-visit'});
 const proof=path+'/follow_admissions/receiver';
 for(const denied of [
  null,
  {uid:'receiver',entryEpoch:'old-entry',sessionId:'current-visit'},
  {uid:'receiver',entryEpoch:'new-entry',sessionId:'old-visit'},
 ]){
  if(denied)db.data.set(proof,denied);
  const before=JSON.stringify([...db.data]);
  await assert.rejects(send(request),{code:'failed-precondition'});
  assert.equal(JSON.stringify([...db.data]),before);
 }
 db.data.set(proof,{uid:'receiver',entryEpoch:'new-entry',sessionId:'current-visit'});
 assert.equal((await send(request)).ok,true);
 assert.equal(db.data.get('wallets/sender').coins,850);
});
