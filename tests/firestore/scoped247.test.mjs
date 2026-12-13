import {initializeTestEnvironment,assertFails,assertSucceeds} from '@firebase/rules-unit-testing';
import {doc,getDoc,updateDoc,setDoc} from 'firebase/firestore';
import fs from 'node:fs';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('/tmp/candidate247.rules','utf8')}});
try{
 const a=env.authenticatedContext('alice').firestore(),b=env.authenticatedContext('bob').firestore();
 await env.withSecurityRulesDisabled(async ctx=>{
  for(const [path,data] of Object.entries({'cp_private/alice':{partner:'bob'},'live_rooms/room247':{ownerUid:'alice',closed:false},'public_profiles/alice':{uid:'alice'},'wallets/alice':{coins:80}}))await setDoc(doc(ctx.firestore(),path),data);
 });
 await assertSucceeds(getDoc(doc(a,'cp_private/alice')));
 await assertSucceeds(getDoc(doc(a,'king_daily_checkins/alice')));
 await assertFails(getDoc(doc(b,'king_daily_checkins/alice')));
 await assertFails(setDoc(doc(a,'king_daily_checkins/alice'),{xp:9999}));
 await assertSucceeds(getDoc(doc(a,'king_vip_identity_grants/alice')));
 await assertSucceeds(getDoc(doc(a,'king_vip_style_catalog/current')));
 await assertFails(getDoc(doc(b,'cp_private/alice')));
 await assertFails(setDoc(doc(a,'cp_card_changes/alice'),{changed:true}));
 await assertFails(updateDoc(doc(a,'live_rooms/room247'),{roomFrame:'royal'}));
 await assertSucceeds(updateDoc(doc(a,'public_profiles/alice'),{name:'Alice'}));
 await assertFails(updateDoc(doc(a,'public_profiles/alice'),{equippedFrame:'VIP Royal 30'}));
 await assertFails(updateDoc(doc(a,'wallets/alice'),{coins:5000}));
 await assertFails(setDoc(doc(a,'king_vip_identity_grants/alice'),{vipNumber:'000001'}));
}finally{await env.cleanup();}
