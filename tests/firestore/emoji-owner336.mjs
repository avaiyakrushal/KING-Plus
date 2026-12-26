import fs from 'node:fs';
import {initializeTestEnvironment} from '@firebase/rules-unit-testing';
import {doc,setDoc,deleteDoc,writeBatch,serverTimestamp} from 'firebase/firestore';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const user=env.authenticatedContext('audit-member').firestore();
const room=db=>doc(db,'live_rooms','audit-party-room');
const child=(db,c,id)=>doc(room(db),c,id);
async function check(n,allow){
 const t='[live:'+n+']',id='probe-'+n+'-'+Math.random();
 const b=writeBatch(user);
 b.set(child(user,'messages',id),{senderUid:'audit-member',senderName:'Member',text:t,createdAt:serverTimestamp()});
 b.set(child(user,'events',id),{actorUid:'audit-member',actorName:'Member',type:'live_emoji',emoji:t,text:t,createdAt:serverTimestamp()});
 try{await b.commit()}catch(e){if(!allow&&e.code==='permission-denied')return;throw e}
 if(!allow)throw Error('Unexpected permission for '+n);
}
try{
 await env.clearFirestore();
 await env.withSecurityRulesDisabled(async ctx=>{
  const db=ctx.firestore();
  await setDoc(room(db),{ownerUid:'audit-host',name:'Emoji test',closed:false,isPrivate:false,locked:false});
  await setDoc(child(db,'members','audit-member'),{uid:'audit-member',name:'Member',sessionId:'member-visit',joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()});
 });
 await check(40,true);
 let ordinary=false;
 try{await check(202,true);ordinary=true;}catch(e){if(e.code!=='permission-denied')throw e}
 console.log('Live baseline permits standard CP reaction:',ordinary);
 await env.withSecurityRulesDisabled(ctx=>setDoc(doc(ctx.firestore(),'king_vip_number_registry','000001'),{uid:'audit-member',number:'000001',reservedForOwner:true}));
 for(const id of [202,203,204]){await check(id,true);console.log("Owner authorized",id);}
 await check(454,false);await check(119,false);
 await env.withSecurityRulesDisabled(ctx=>deleteDoc(doc(ctx.firestore(),'king_vip_number_registry','000001')));
 await check(203,ordinary);
 await env.withSecurityRulesDisabled(ctx=>setDoc(doc(ctx.firestore(),'king_vip_identity_grants','audit-member'),{uid:'audit-member',vipNumber:'000001'}));
 await check(204,true);
 await env.withSecurityRulesDisabled(ctx=>deleteDoc(child(ctx.firestore(),'members','audit-member')));
 await check(202,false);
 console.log('Owner CP reactions, revocation, VIP boundaries and room membership passed');
}finally{await env.cleanup()}
