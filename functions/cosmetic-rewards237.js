'use strict';
const {levelFromVerifiedSpend,svipFor}=require('./king-vip-level');
const {levelFor}=require('./daily-checkin-service');
const requirements=Object.freeze({
 equippedFrame:{'Minimal Frame':[0,0],'Royal Welcome Wings GIF':[0,0],'Music Frame':[5,0],'Heart Frame':[10,0],'Royal Frame':[0,4],'Galaxy Frame':[0,7],'Crown Frame':[0,10]},
 entranceEffect:{'None':[0,0],'Welcome Sparkle':[0,0],'Royal Welcome Entry GIF':[0,0],'Crown Drop':[0,3],'Rose Shower':[0,5],'Galaxy Portal':[0,7],'Royal Arrival':[0,10]},
 chatBubble:{'Classic Purple':[0,0],'Royal Welcome Chat GIF':[0,0],'Rose Bubble':[5,0],'Ocean Bubble':[10,0],'Royal Gold':[0,4],'Galaxy Bubble':[0,7]},
 nameBadge:{'None':[0,0],'Music Star':[10,0],'Social Heart':[20,0],'Royal Crown':[0,6],'Galaxy Elite':[0,9]},
 ride:{'None':[0,0]},micWave:{'None':[0,0]},giftBanner:{'None':[0,0]},profileCard:{'None':[0,0]},roomFrameReward:{'None':[0,0]}
});
function eligible(field,name,level,vip){
 if(typeof field!=='string'||!Object.hasOwn(requirements,field)||typeof name!=='string')return false;
 const extra={ride:'Ride',micWave:'Wave',giftBanner:'Banner',profileCard:'Card',roomFrameReward:'Room'}[field];
 if(extra){const match=/^SVIP (Ride|Wave|Banner|Card|Room) (10|[1-9])$/.exec(name);if(match)return match[1]===extra&&(extra!=='Ride'||Number(match[2])<=5)&&svipFor(vip)>=Number(match[2]);}
 if(['equippedFrame','entranceEffect','chatBubble'].includes(field)){
  const kind=field==='equippedFrame'?'Royal':field==='entranceEffect'?'Arrival':'Bubble';
  const match=/^(User|VIP|SVIP) (Royal|Arrival|Bubble) ([1-9][0-9]?)$/.exec(name);
  if(match&&match[2]!==kind)return false;
  if(match){const n=Number(match[3]);return match[1]==='User'?n<=60&&level>=n:match[1]==='VIP'?n<=30&&vip>=n:n<=10&&svipFor(vip)>=n;}
 }
 if(!Object.hasOwn(requirements[field],name))return false;
 const [minLevel,minVip]=requirements[field][name];return level>=minLevel&&vip>=minVip;
}
function createRewards({db,HttpsError,permanentUser,assertActiveUser,stamp}){
 return async request=>{
  const uid=permanentUser(request);await assertActiveUser(uid);
  const {action='status',field,name,roomId}=request.data||{};
  if(action!=='status'&&action!=='equip'&&action!=='equipSingle'&&action!=='roomFrame'&&action!=='font')throw new HttpsError('invalid-argument','Unknown reward action');
  const wallet=db.collection('wallets').doc(uid),activity=db.collection('king_daily_checkins').doc(uid),grant=db.collection('king_vip_identity_grants').doc(uid),profile=db.collection('public_profiles').doc(uid);
  return db.runTransaction(async tx=>{
   const [w,a,g]=await Promise.all([tx.get(wallet),tx.get(activity),tx.get(grant)]);
   const raw=w.get('rechargeDiamondsTotal')??0,xp=a.get('activityXp')??0;
   if(!Number.isSafeInteger(raw)||raw<0||!Number.isSafeInteger(xp)||xp<0)throw new HttpsError('failed-precondition','Invalid verified reward history');
   const ownerCatalog=request.auth.token?.admin===true&&g.get('uid')===uid&&g.get('vipNumber')==='000001';
   // Owner privilege is distinct from real paid recharge history.
   const vipLevel=ownerCatalog?30:levelFromVerifiedSpend(raw),activityLevel=levelFor(xp);
   const grants=g.get('uid')===uid?g.get('ownedCosmetics'):null;
   const ownedCosmetics={};
   for(const key of Object.keys(requirements)){
    if(Array.isArray(grants?.[key]))ownedCosmetics[key]=grants[key].filter(value=>eligible(key,value,60,30));
   }
   const allowed=(key,value)=>eligible(key,value,ownerCatalog?60:activityLevel,ownerCatalog?30:vipLevel)||
    (typeof key==='string'&&Object.hasOwn(ownedCosmetics,key)&&ownedCosmetics[key].includes(value));
   if(!ownerCatalog&&action==='roomFrame')
    throw new HttpsError('permission-denied','Owner frame required');
   if(action==='font'){
    if(!['Default','Serif','Script','Monospace','Condensed'].includes(name))throw new HttpsError('invalid-argument','Unknown font');
    if(g.get('uid')!==uid||!require('./vip-style-policy').validColor(g.get('nameColor')))throw new HttpsError('permission-denied','Name color required');
    tx.update(grant,{nameFont:name});
   }
   if(action==='roomFrame'){
    if(typeof roomId!=='string'||!roomId||roomId.length>128||roomId.includes('/')||!allowed('roomFrameReward',name)||name==='None')throw new HttpsError('permission-denied','Room frame is not earned');
    const room=db.collection('live_rooms').doc(roomId),doc=await tx.get(room);
    if(!doc.exists||doc.get('ownerUid')!==uid||doc.get('closed')===true)throw new HttpsError('permission-denied','Only the current room owner can apply a frame');
    tx.update(room,{roomFrame:'svip'+Number(name.split(' ').pop()),updatedAt:stamp()});
   }
   if(action==='equip'||action==='equipSingle'){
    if(!allowed(field,name))throw new HttpsError('permission-denied','Reward is not earned');
    const updates={uid,[field]:name,updatedAt:stamp()};
    const set=/^(User|VIP|SVIP) (Royal|Arrival|Bubble) ([1-9][0-9]?)$/.exec(name);
    if(action==='equip'&&set&&eligible(field,name,ownerCatalog?60:activityLevel,ownerCatalog?30:vipLevel)){
     updates.chatBubble=set[1]+' Bubble '+set[3];
     updates.entranceEffect=set[1]+' Arrival '+set[3];
     updates.equippedFrame=set[1]+' Royal '+set[3];
    }
    // Explicitly choosing a free/reward avatar frame removes the paid frame overlay only.
    // Ownership of purchased frames and all other selected styles is retained.
    if(action==='equipSingle'&&field==='equippedFrame'&&g.exists&&g.get('uid')===uid&&g.get('paidFrame'))
     tx.update(grant,{paidFrame:'',updatedAt:stamp()});
    tx.set(profile,updates,{merge:true});
   }
   return {ok:true,matchingSets:action!=='equipSingle',ownedCosmetics,activityXp:xp,activityLevel:ownerCatalog?60:activityLevel,vipLevel,svipLevel:svipFor(vipLevel),rechargeDiamondsTotal:raw,ownerCatalog};
  });
 };
}
module.exports={eligible,createRewards};
