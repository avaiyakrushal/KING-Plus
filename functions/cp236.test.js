const {test}=require('node:test'),assert=require('node:assert/strict');
const {createCP,progress}=require('./cp236');
class Database {
 doc(path){return this.ref(path);}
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
    create:(ref,value)=>{assert(!this.data.has(ref.path));writes.push([ref.path,value]);},
    delete:ref=>writes.push([ref.path,undefined]),
    update:(ref,value)=>writes.push([ref.path,value,{merge:true}]),
    set:(ref,value,opts)=>{wrote=true;writes.push([ref.path,value,opts]);}
   });return {result,writes};};
   if(this.retry)await run();const {result,writes}=await run();
   for(const [path,value,opts] of writes)this.data.set(path,opts?.merge?{...this.data.get(path),...value}:value);
   return result;
  }finally{release();}
 }
}
function setup(){
 const db=new Database();db.retry=true;
 for(const uid of ['alice','bobby','carol'])db.data.set('public_profiles/'+uid,{name:uid});
 db.data.set('wallets/alice',{coins:12000});
 const execute=createCP({db,HttpsError:Error,requireAuth:r=>r.auth.uid});
 const call=(uid,peer,action,params={})=>execute({auth:{uid},data:{action,peer,...params}});
 const find=uid=>[...db.data].find(([path,d])=>d&&path.startsWith('cp_private/'+uid+'/links/'))?.[1];
 return {db,call,find};
}
test('Paid CP requires a fresh offer, consent and one debit under retries',async()=>{
 const {db,call,find}=setup();
 await assert.rejects(call('alice','bobby','invite',{type:'Girlfriend',price:0}));
 await call('alice','bobby','invite',{type:'Girlfriend',price:5000});
 const {offer}=find('bobby');
 await assert.rejects(call('alice','bobby','accept',{offer}));
 await assert.rejects(call('bobby','alice','accept',{offer:'stale'}));
 assert.equal(db.data.get('wallets/alice').coins,12000);
 const results=await Promise.allSettled([1,2].map(()=>call('bobby','alice','accept',{offer})));
 assert.equal(results.filter(r=>r.status==='fulfilled').length,1);
 assert.equal(db.data.get('wallets/alice').coins,7000);
 assert.equal(db.data.get('cp_private/bobby').partner,'alice');
 await assert.rejects(call('alice','carol','invite',{type:'Girlfriend',price:5000}));
 await call('alice','bobby','daily',{offer});await call('bobby','alice','daily',{offer});
 assert.equal(find('alice').days,1);
 await call('bobby','alice','end',{offer});
 assert.equal(db.data.get('cp_private/alice').partner,null);
 assert.equal(progress(100).level,10);assert.equal(progress(100).stage,3);
});
test('Free CP types never require a wallet or grant partner benefits',async()=>{
 for(const type of ['Friend','Brother','Sister']){
  const {db,call,find}=setup();
  await call('carol','bobby','invite',{type,price:0});
  await call('bobby','carol','accept',{offer:find('carol').offer});
  assert.equal(find('bobby').status,'active');
  assert(!db.data.has('cp_private/carol'));
 }
});
test('Blocks, depleted balance and admin-only pause',async()=>{
 const {db,call,find}=setup();
 await assert.rejects(call('alice','carol','pause'));
 db.data.set('blocks/bobby_alice',{});
 await assert.rejects(call('alice','bobby','invite',{type:'Girlfriend',price:5000}));
 db.data.delete('blocks/bobby_alice');
 await call('alice','bobby','invite',{type:'Girlfriend',price:5000});
 db.data.set('wallets/alice',{coins:4999});
 await assert.rejects(call('bobby','alice','accept',{offer:find('alice').offer}));
 assert.equal(find('bobby').status,'pending');
});
test('room bio hides requests, other bonds, blocked and ended couples',async()=>{
 const {db,call,find}=setup(),card=()=>call('carol','alice','roomCouple',{room:'test'});
 await assert.rejects(card());
 db.data.set('live_rooms/test',{closed:false});
 for(const uid of ['alice','carol'])db.data.set('live_rooms/test/members/'+uid,{uid});
 await call('alice','bobby','invite',{type:'Girlfriend',price:5000});
 assert.deepEqual(await card(),{});
 const {offer}=find('bobby');
 await call('bobby','alice','accept',{offer});
 assert.deepEqual(await card(),{partner:'bobby'});
 db.data.set('blocks/bobby_carol',{});
 assert.deepEqual(await card(),{});
 db.data.delete('blocks/bobby_carol');
 const link=find('alice');
 for(const type of ['Friend','Sister','Brother']){link.type=type;assert.deepEqual(await card(),{});}
 link.type='Girlfriend';
 await call('alice','bobby','end',{offer});assert.deepEqual(await card(),{});
});
