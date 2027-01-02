'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const {threshold,levelFromVerifiedSpend,svipFor}=require('./king-vip-level');
const {levelFor}=require('./daily-checkin-service');
const {eligible}=require('./cosmetic-rewards237');
test('VIP boundaries, cap and SVIP milestones',()=>{for(let n=1;n<=30;n++){assert.equal(levelFromVerifiedSpend(threshold(n)),n);assert.equal(levelFromVerifiedSpend(threshold(n)-1),n-1);assert.equal(svipFor(n),Math.floor(n/3));}assert.equal(levelFromVerifiedSpend(1000000000),30);assert.equal(levelFor(1000000000),60);assert.equal(threshold(30),2500000);});
test('server reward ownership and unknown fields',()=>{assert.equal(eligible('equippedFrame','VIP Royal 30',60,29),false);assert.equal(eligible('equippedFrame','SVIP Royal 10',60,30),true);assert.equal(eligible('equippedFrame','User Royal 60',59,30),false);assert.equal(eligible('equippedFrame','User Royal 61',60,30),false);assert.equal(eligible('vipLevel','30',60,30),false);assert.equal(eligible('chatBubble','Royal Gold',60,3),false);assert.equal(eligible('chatBubble','Royal Gold',1,4),true);});

test('all earned frame, bubble and arrival rewards match levels',()=>{for(const [field,kind] of [['equippedFrame','Royal'],['chatBubble','Bubble'],['entranceEffect','Arrival']]){for(let i=1;i<=60;i++){assert.equal(eligible(field,`User ${kind} ${i}`,i,0),true);assert.equal(eligible(field,`User ${kind} ${i}`,i-1,0),false);}for(let i=1;i<=30;i++){assert.equal(eligible(field,`VIP ${kind} ${i}`,1,i),true);assert.equal(eligible(field,`VIP ${kind} ${i}`,1,i-1),false);}for(let i=1;i<=10;i++){assert.equal(eligible(field,`SVIP ${kind} ${i}`,1,i*3),true);assert.equal(eligible(field,`SVIP ${kind} ${i}`,1,i*3-1),false);}}assert.equal(eligible('chatBubble','VIP Royal 1',60,30),false);});

test('SVIP extra rewards are independent and cannot be equipped early',()=>{for(const [field,kind] of [['ride','Ride'],['micWave','Wave'],['giftBanner','Banner']]){assert.equal(eligible(field,'None',1,0),true);for(let i=1;i<=10;i++){assert.equal(eligible(field,`SVIP ${kind} ${i}`,1,i*3),field!=='ride'||i<=5);assert.equal(eligible(field,`SVIP ${kind} ${i}`,60,i*3-1),false);}assert.equal(eligible(field,`SVIP ${kind} 11`,60,30),false);}assert.equal(eligible('giftBanner','SVIP Ride 1',60,30),false);});

test('profile and room frames are SVIP-verified and separate',()=>{for(let i=1;i<=10;i++){for(const [field,kind] of [['profileCard','Card'],['roomFrameReward','Room']]){assert.equal(eligible(field,`SVIP ${kind} ${i}`,1,i*3),true);assert.equal(eligible(field,`SVIP ${kind} ${i}`,60,i*3-1),false);}}assert.equal(eligible('profileCard','SVIP Room 1',60,30),false);});


test('reward callable enforces verified ownership, account status and room ownership before writes',async()=>{
 const {createRewards}=require('./cosmetic-rewards237');
 class TestHttpsError extends Error {constructor(code,message){super(message);this.code=code;}}
 const records=new Map([
  ['wallets/alice',{rechargeDiamondsTotal:threshold(3)}],
  ['king_daily_checkins/alice',{activityXp:0}],
  ['king_vip_identity_grants/alice',{uid:'alice',vipNumber:'000001'}],
  ['live_rooms/owned',{ownerUid:'alice',closed:false}],
  ['live_rooms/other',{ownerUid:'bob',closed:false}],
  ['live_rooms/closed',{ownerUid:'alice',closed:true}]
 ]);
 const writes=[];
 const db={collection:collection=>({doc:id=>collection+'/'+id}),
  runTransaction:async fn=>{const pending=[];const result=await fn({
   get:async ref=>({exists:records.has(ref),get:key=>records.get(ref)?.[key]}),
   set:(ref,data,options)=>pending.push({ref,data,options}),
   update:(ref,data)=>pending.push({ref,data})
  });writes.push(...pending);return result;}
 };
 let active=true;
 const handler=createRewards({db,HttpsError:TestHttpsError,stamp:()=>123,
  permanentUser:r=>{if(!r.auth)throw new TestHttpsError('unauthenticated','Sign in');return r.auth.uid;},
  assertActiveUser:async()=>{if(!active)throw new TestHttpsError('permission-denied','Inactive');}});
 const invoke=(data,admin=false)=>handler({auth:{uid:'alice',token:{admin}},data});
 const denied=promise=>assert.rejects(promise,{code:'permission-denied'});
 await assert.rejects(handler({data:{action:'status'}}),{code:'unauthenticated'});
 await denied(invoke({action:'equip',field:['equippedFrame'],name:'Minimal Frame'}));
 await denied(invoke({action:'equip',field:{toString:null},name:'Minimal Frame'}));
 await denied(invoke({action:'equip',field:'entranceEffect',name:'VIP Arrival 4'}));
 await denied(invoke({action:'equip',field:'chatBubble',name:'SVIP Bubble 2'}));
 const status=await invoke({action:'status'},true);
 assert.equal(status.vipLevel,30);assert.equal(status.svipLevel,10);assert.equal(status.ownerCatalog,true);assert.equal(status.rechargeDiamondsTotal,threshold(3));
 const memberStatus=await invoke({action:'status'},false);
 assert.equal(memberStatus.vipLevel,3);assert.equal(memberStatus.svipLevel,1);assert.equal(memberStatus.ownerCatalog,false);
 assert.equal(writes.length,0);
 assert.equal(status.activityLevel,60);
 await denied(invoke({action:'equip',field:'equippedFrame',name:'User Royal 60',activityLevel:60,vipLevel:30}));
 await denied(invoke({action:'equip',field:'vipLevel',name:'30'}));
 await denied(invoke({action:'roomFrame',roomId:'other',name:'SVIP Room 1'}));
 await denied(invoke({action:'roomFrame',roomId:'closed',name:'SVIP Room 1'}));
 await denied(invoke({action:'roomFrame',roomId:'owned',name:'SVIP Room 2'}));
 assert.equal(writes.length,0);
 await denied(invoke({action:'equip',field:'equippedFrame',name:'SVIP Royal 2'}));
 await denied(invoke({action:'roomFrame',roomId:'owned',name:'SVIP Room 1'}));
 await denied(invoke({action:'font',name:'Script'}));
 await invoke({action:'equip',field:'equippedFrame',name:'SVIP Royal 1'},true);
 assert.deepEqual(writes[0],{ref:'public_profiles/alice',data:{uid:'alice',equippedFrame:'SVIP Royal 1',entranceEffect:'SVIP Arrival 1',chatBubble:'SVIP Bubble 1',updatedAt:123},options:{merge:true}});
 await invoke({action:'roomFrame',roomId:'owned',name:'SVIP Room 1'},true);
 assert.deepEqual(writes[1],{ref:'live_rooms/owned',data:{roomFrame:'svip1',updatedAt:123}});
 await invoke({action:'equip',field:'equippedFrame',name:'VIP Royal 30'},true);
 await invoke({action:'equip',field:'profileCard',name:'SVIP Card 10'},true);
 await invoke({action:'equip',field:'equippedFrame',name:'VIP Royal 3'});
 records.get('king_vip_identity_grants/alice').ownedCosmetics={equippedFrame:['VIP Royal 26']};
 await invoke({action:'equip',field:'equippedFrame',name:'VIP Royal 26'});
 assert.equal(writes[5].data.chatBubble,undefined);
 await denied(invoke({action:'equip',field:'chatBubble',name:'VIP Bubble 26'}));
 active=false;
 await denied(invoke({action:'equip',field:'equippedFrame',name:'Minimal Frame'}));
 assert.equal(writes.length,6);
});

test('All 40 tier previews use unique names and valid reward sets at the exact threshold',()=>{
 const source=require('node:fs').readFileSync(require('node:path').join(__dirname,'../app/src/main/java/com/kingplus/social/KingTier249.java'),'utf8');
 const names=new Set();
 for(const [prefix,count,group] of [['VIP',30,'titles'],['SVIP',10,'royal']]){
  const labels=JSON.parse('['+source.split(group+'={')[1].split('};')[0]+']');
  assert.equal(labels.length,count+1);
  for(let n=1;n<=count;n++){
   assert.ok(labels[n].length>0);names.add(labels[n]);
   const vip=prefix==='VIP'?n:3*n;
   const kinds={equippedFrame:'Royal',entranceEffect:'Arrival',chatBubble:'Bubble'};
   if(prefix==='SVIP')Object.assign(kinds,{ride:'Ride',profileCard:'Card',micWave:'Wave',giftBanner:'Banner',roomFrameReward:'Room'});
   for(const [field,kind] of Object.entries(kinds)){
    const name=prefix+' '+kind+' '+n;
    assert.equal(eligible(field,name,1,vip),field!=='ride'||n<=5);
    assert.equal(eligible(field,name,60,vip-1),false);
   }
  }
 }
 assert.equal(names.size,40);
});


test('welcome GIFs are permanently free and cannot cross cosmetic fields',()=>{
 const items={equippedFrame:'Royal Welcome Wings GIF',chatBubble:'Royal Welcome Chat GIF',entranceEffect:'Royal Welcome Entry GIF'};
 for(const [field,name] of Object.entries(items)){
  assert.equal(eligible(field,name,0,0),true);
  assert.equal(eligible(field,name,60,30),true);
  for(const other of Object.keys(items))if(other!==field)assert.equal(eligible(other,name,60,30),false);
 }
});
