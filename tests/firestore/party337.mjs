import fs from 'node:fs';
import {initializeTestEnvironment,assertFails} from '@firebase/rules-unit-testing';
import {doc,setDoc,getDoc,deleteField,Bytes,serverTimestamp} from 'firebase/firestore';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const uid='audit-member',host='audit-host';
const me=env.authenticatedContext(uid).firestore(),other=env.authenticatedContext(host).firestore();
const room=db=>doc(db,'live_rooms','audit-party-room');
const profile=db=>doc(db,'public_profiles',uid);
const rank=db=>doc(db,'king_public_prestige',uid);
const fields={vipLevel:20,nobleLevel:6,rechargeTotal:790000};
try{
 await env.clearFirestore();
 await env.withSecurityRulesDisabled(async ctx=>{
  const db=ctx.firestore();
  await setDoc(room(db),{ownerUid:host,name:'Arrival test',closed:false,isPrivate:false,locked:false});
  await setDoc(doc(room(db),'members',uid),{uid,name:'Member',sessionId:'member-visit',joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()});
  await setDoc(rank(db),fields);
  await setDoc(profile(db),{uid,displayName:'Member',photoUrl:'',displayEntry323:'VIP Arrival 1',ride:'SVIP Ride 1'});
 });
 await assertFails(setDoc(rank(me),{vipLevel:30},{merge:true}));
 await assertFails(setDoc(doc(me,'wallets',uid),{rechargeDiamondsTotal:2500000},{merge:true}));
 if((await getDoc(rank(other))).get('vipLevel')!==20)throw Error('Missing public VIP');
 console.log('Protected VIP visible to viewer');
 await setDoc(doc(room(me),'events','visit'),{actorUid:uid,actorName:'Member',actorLevel:1,actorVip:0,actorFrame:'Minimal Frame',actorEffect:'VIP Arrival 1',type:'join',text:'Member entered',createdAt:serverTimestamp()});
 if(!(await getDoc(doc(room(other),'events','visit'))).exists())throw Error('Missing arrival');
 console.log('Member join visible to owner');
 const clip={uid,liveDp331:'',liveRevision333:'12345678-1234-1234-1234-123456789abc',liveFrames333:Bytes.fromUint8Array(new Uint8Array(279999))};
 await setDoc(profile(me),clip,{merge:true});
 const view=await getDoc(profile(other));
 if(view.get('liveFrames333').toUint8Array().length!==279999||!view.get('ride')||!view.get('displayEntry323'))throw Error('Missing public photo or style');
 console.log('VIP 20 motion photo, ride and entry visible to viewer');
 await setDoc(profile(me),{uid,liveDp331:'',liveRevision333:'',liveFrames333:deleteField()},{merge:true});
 if((await getDoc(profile(other))).get('liveFrames333'))throw Error('Failed to restore still photo');
 console.log('Static photo restored');
}finally{await env.cleanup()}
