const assert=require('node:assert/strict');
const source=require('fs').readFileSync(__dirname+'/v3.js','utf8');
const rows=new Map();
const db={collection:c=>({doc:id=>c+'/'+id}),runTransaction:async fn=>{
 const pending=[];
 const result=await fn({get:async k=>({exists:rows.has(k),get:f=>rows.get(k)?.[f]}),set:(k,x)=>pending.push([k,x])});
 for(const [k,x] of pending) rows.set(k,{...rows.get(k),...x});
 return result;
}};
class Err extends Error {constructor(code){super(code)}}
const claim=require('node:vm').runInNewContext(source.slice(source.indexOf('const claimOwnerVipNumber ='),source.indexOf('async function purchaseGift10064'))+'\nclaimOwnerVipNumber',{db,requireAuth:r=>r.auth.uid,onCall:f=>f,HttpsError:Err,FieldValue:{serverTimestamp:()=>1}});
(async()=>{
 const request=(uid,admin)=>({auth:{uid,token:{admin}}});
 await assert.rejects(claim(request('a',false)),/permission-denied/);
 rows.set('wallets/a',{coins:40});
 assert.equal((await claim(request('a',true))).balance,2000049);
 assert.equal((await claim(request('a',true))).promotionApplied,false);
 assert.equal(rows.get('wallets/a').coins,2000049);
 const g=rows.get('king_vip_identity_grants/a');
 assert.deepEqual([g.vipLevel,g.svipLevel,g.userLevel],[30,10,60]);
 await assert.rejects(claim(request('b',true)),/already-exists/);
 console.log('PASS owner eligibility, tiers, existing balance and replay');
})().catch(e=>{console.error(e);process.exitCode=1});
