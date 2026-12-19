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
 for(const collection of ['wallets','king_daily_checkins']){
  const header='    match /'+collection+'/{uid} {';
  const prefix=tested.slice(tested.indexOf(header)).split('\n').slice(0,3).join('\n');
  if(!live.includes(prefix))throw Error('Review '+collection+' permissions');
 }
 const next=live.replace(original,()=>profile);
 console.log('RELEASE reviewed scoped rules',digest(next));
 if(process.argv[2]!=='apply')return;
 if(digest(await read())!==expected)throw Error('Concurrent rules update');
 await service.releaseFirestoreRulesetFromSource(next);
 if((await read())!==next)throw Error('Verify deployed rule source');
 console.log('RELEASE verified live profile protections');
})().catch(e=>{console.error(e.message);process.exit(1)});
