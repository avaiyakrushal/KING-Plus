'use strict';
const assert=require('node:assert/strict');
const test=require('node:test');
const {syncWalletVip}=require('./verified-vip337');
const {threshold}=require('./king-vip-level');
test('Verified wallet drives level boundaries without mirroring exact payments',async()=>{
 const wallet={coins:4500000,vipPoints:5000000};
 const docs={'wallets/alice':wallet};
 const db={collection:c=>({doc:id=>c+'/'+id}),runTransaction:f=>f({
  get:async key=>({exists:!!docs[key],get:k=>docs[key]?.[k]}),
  set:(key,row,opt)=>{assert.equal(key,'king_public_prestige/alice');assert.equal(opt.merge,true);docs[key]={...docs[key],...row}}
 })};
 const sync=()=>syncWalletVip(db,'alice');
 for(const invalid of [undefined,-1,1.2,'790000',1000000001,0,499]){
   wallet.rechargeDiamondsTotal=invalid;assert.equal((await sync()).updated,false);
 }
 for(let i=1;i<=30;i++){
   wallet.rechargeDiamondsTotal=threshold(i)-1;
   assert.equal((await sync()).updated,false);
   wallet.rechargeDiamondsTotal++;
   assert.equal((await sync()).updated,true);
   wallet.rechargeDiamondsTotal+=77;
   assert.equal((await sync()).updated,false);
   assert.deepEqual(docs['king_public_prestige/alice'],{vipLevel:i,nobleLevel:Math.floor(i/3),rechargeTotal:threshold(i)});
 }
 wallet.rechargeDiamondsTotal=0;
 await sync();assert.equal(docs['king_public_prestige/alice'].vipLevel,0);
});
