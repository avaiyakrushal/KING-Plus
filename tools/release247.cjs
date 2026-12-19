'use strict';
const fs=require('node:fs'), crypto=require('node:crypto');
const fromFunctions=require('node:module').createRequire(require('node:path').resolve('package.json'));
fromFunctions('firebase-admin/app').initializeApp({projectId:'king-plus-2f365'});
const service=fromFunctions('firebase-admin/security-rules').getSecurityRules();
const digest=s=>crypto.createHash('sha256').update(s).digest('hex');
const expected='78436fa0d7528c323eac3683b782f09582d8451089a4428bec8d6e662f2c20da';
const original=`    match /public_profiles/{uid} {
      allow read: if signedIn();
      allow create: if owner(uid)
        && request.resource.data.uid == uid
        && request.resource.data.get('vipLevel',0) == 0
        && request.resource.data.get('vipPoints',0) == 0
        && request.resource.data.get('nobleLevel',0) == 0;
      // A legitimate server-granted VIP must still be able to edit their photo/name.
      // Editing a profile cannot create, remove, increase or downgrade an entitlement.
      allow update: if owner(uid)
        && request.resource.data.uid == uid
        && request.resource.data.get('vipLevel',0) == resource.data.get('vipLevel',0)
        && request.resource.data.get('vipPoints',0) == resource.data.get('vipPoints',0)
        && request.resource.data.get('nobleLevel',0) == resource.data.get('nobleLevel',0);
      allow delete: if owner(uid);

`;
async function read(){
 const files=(await service.getFirestoreRuleset()).source;
 if(files.length!==1)throw Error('Multiple rule sources');
 return files[0].content;
}
(async()=>{
 const live=await read();
 if(digest(live)!==expected)throw Error('Review changed production rules');
 const tested=fs.readFileSync('../firestore.rules','utf8');
 const start=tested.indexOf('    match /public_profiles/{uid}');
 const end=tested.indexOf('      match /visitors/',start);
 if(start<0||end<start||live.split(original).length!==2)throw Error('Profile baseline mismatch');
 const profile=tested.slice(start,end);
 const changes=profile.split('\n').filter(l=>/get\('(equippedFrame|entranceEffect|chatBubble|nameBadge|ride|micWave|giftBanner|profileCard|roomFrameReward)'/.test(l));
 if(changes.length!==18||profile.split('\n').filter(l=>!changes.includes(l)).join('\n').replace(/(.*nobleLevel.*)$/gm,'$1;')!==original)throw Error('Unexpected profile edits');
 for(const collection of ['wallets']){
  const header='    match /'+collection+'/{uid} {';
  const prefix=tested.slice(tested.indexOf(header)).split('\n').slice(0,3).join('\n');
  if(!live.includes(prefix)){console.log('Review section',live.includes(header)?live.slice(live.indexOf(header),live.indexOf(header)+500):'absent');throw Error('Review '+collection+' permissions');}
 }
 const section=(start,end)=>{
   const a=tested.indexOf(start),b=tested.indexOf(end,a+start.length);
   if(a<0||b<a)throw Error('Missing scoped rule section '+start);
   return tested.slice(a,b);
 };
 const cp=section('    match /cp_card_changes','    function cpPeer236');
 const gallery=section('    match /king_profile_galleries','    match /public_profiles');
 const guard=section('      function validRoomFrame()', '      function passwordSecretPath()');
 const rooms='    match /live_rooms/{roomId} {';
 const a=live.indexOf(rooms),b=live.indexOf('      match /',a);
 if(a<0||b<a||live.includes('match /cp_private/')||live.includes('match /king_profile_galleries/'))throw Error('Review baseline');
 let room=live.slice(a,b);
 for(const [verb,condition] of [['create','validRoomFrame()'],['update',"(!request.resource.data.diff(resource.data).affectedKeys().hasAny(['roomFrame']) || (resource.data.ownerUid == request.auth.uid && validRoomFrame()))"]]){
   const pattern=new RegExp('allow '+verb+': if ([^;]+);','g');
   if([...room.matchAll(pattern)].length!==1)throw Error('Review room '+verb);
   room=room.replace(pattern,(_,prior)=>'allow '+verb+': if '+condition+' && ('+prior+');');
 }
 room=room.replace(rooms,()=>rooms+'\n'+guard);
 let additions='';
 for(const [name,end] of [['king_daily_checkins','    match /notifications/'],['king_vip_style_catalog','    match /king_vip_identity_grants/'],['king_vip_identity_grants','    match /king_vip_number_registry/'],['king_vip_number_registry','    match /king_public_prestige/'],['king_public_prestige','    // Cashfree pricing']]){
   if(!live.includes('match /'+name+'/'))additions+=section('    match /'+name+'/',end);
 }
 const next=(live.slice(0,a)+room+live.slice(b)).replace(original,()=>cp+gallery+additions+profile);
 const candidate='/tmp/candidate247.rules';
 if(process.argv[2]==='prepare'){
   fs.writeFileSync(candidate,next);
   console.log('Prepared scoped rules',digest(next));
 }else if(process.argv[2]==='apply'){
   if(fs.readFileSync(candidate,'utf8')!==next||digest(await read())!==expected)throw Error('Production changed since testing');
   await service.releaseFirestoreRulesetFromSource(next);
   if(await read()!==next)throw Error('Live rule verification failed');
   console.log('Verified scoped rules',digest(next));
 }
})().catch(e=>{console.error(e.message);process.exitCode=1});
