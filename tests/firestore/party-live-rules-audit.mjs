import fs from 'node:fs';
import {initializeTestEnvironment} from '@firebase/rules-unit-testing';
import {doc,setDoc,updateDoc,getDoc,deleteDoc,writeBatch,serverTimestamp} from 'firebase/firestore';

// No production credentials or production data are used in these probes.
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const host=env.authenticatedContext('audit-host').firestore();
const member=env.authenticatedContext('audit-member').firestore();
const outsider=env.authenticatedContext('audit-outsider').firestore();
const room=db=>doc(db,'live_rooms','audit-party-room');
const child=(db,collection,id)=>doc(room(db),collection,id);
const event=(db,id,uid,token)=>({actorUid:uid,actorName:uid,type:'live_emoji',emoji:token,text:token,createdAt:serverTimestamp()});
const send=(db,uid,id,token)=>{
 const batch=writeBatch(db);
 batch.set(child(db,'events',id),event(db,id,uid,token));
 batch.set(child(db,'messages',id),{senderUid:uid,senderName:uid,text:token,createdAt:serverTimestamp()});
 return batch.commit();
};
let mismatches=0;
async function probe(label,expected,fn){
 try{await fn();const result=expected?'PASS':'UNEXPECTED ALLOW';if(!expected)mismatches++;console.log(label+': '+result);}
 catch(e){const denied=e.code==='permission-denied'||e.code==='firestore/permission-denied';const result=!expected&&denied?'PASS (denied)':'FAIL '+(e.code||e.message);if(expected||!denied)mismatches++;console.log(label+': '+result);}
}
try{
 await env.clearFirestore();
 await env.withSecurityRulesDisabled(async context=>{
  const db=context.firestore();
  await setDoc(room(db),{ownerUid:'audit-host',ownerName:'audit-host',name:'Audit Party',category:'Music',isPrivate:false,closed:false,locked:false,entranceMode:'free'});
  for(const uid of ['audit-host','audit-member']){
   await setDoc(child(db,'members',uid),{uid,name:uid,sessionId:uid+'-visit',joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()});
  }
 });
 for(const id of [200,201,...Array.from({length:198},(_,i)=>i+256)]){
  const token='[live:'+id+']';
  await probe('Member sends GIF '+id,true,()=>send(member,'audit-member','gif-'+id,token));
  await probe('Host reads GIF '+id,true,async()=>{const e=await getDoc(child(host,'events','gif-'+id));const m=await getDoc(child(host,'messages','gif-'+id));if(e.get('emoji')!==token||m.get('text')!==token)throw Error('missing confirmed event or chat');});
 }
 for(const token of ['[live:454]','[live:0256]','[live:-1]'])
  await probe('Malformed '+token,false,()=>send(member,'audit-member','invalid-'+token,token));
 await probe('Outsider reaction',false,()=>send(outsider,'audit-outsider','outsider','[live:256]'));
 const music={actorUid:'audit-host',actorName:'audit-host',musicUrl:'https://example.invalid/test.mp3',musicName:'Test',musicPlaying:true,musicPositionMs:0,updatedAt:serverTimestamp()};
 await probe('Host music control',true,()=>setDoc(child(host,'music_state','current'),music));
 await probe('Member reads music',true,()=>getDoc(child(member,'music_state','current')));
 await probe('Outsider music control',false,()=>setDoc(child(outsider,'music_state','current'),{...music,actorUid:'audit-outsider'}));
 // Separate host/member accounts exercise real Firestore authorization, not microphone hardware.
 const lock=()=>({locked:true,byUid:'audit-host',updatedAt:serverTimestamp()});
 await probe('Host locks seat 2',true,()=>setDoc(child(host,'seat_locks','2'),lock()));
 await probe('Member sees seat lock',true,async()=>{if((await getDoc(child(member,'seat_locks','2'))).get('locked')!==true)throw Error('Lock not visible');});
 await probe('Member cannot claim locked seat',false,()=>setDoc(child(member,'seats','2'),{uid:'audit-member',name:'Member',micOn:false}));
 await probe('Host unlocks seat 2',true,()=>deleteDoc(child(host,'seat_locks','2')));
 await probe('Member claims unlocked seat',true,()=>setDoc(child(member,'seats','2'),{uid:'audit-member',name:'Member',micOn:false}));
 await probe('Host cannot activate another member microphone',false,()=>updateDoc(child(host,'seats','2'),{micOn:true}));
 await probe('Member activates own mic state',true,()=>updateDoc(child(member,'seats','2'),{micOn:true}));
 await probe('Host mutes member',true,()=>updateDoc(child(host,'seats','2'),{micOn:false}));
 await probe('Member sees mute',true,async()=>{if((await getDoc(child(member,'seats','2'))).get('micOn')!==false)throw Error('Mute not visible');});
 await probe('Host removes member from seat',true,()=>deleteDoc(child(host,'seats','2')));
 await probe('Member sees seat removed',true,async()=>{if((await getDoc(child(member,'seats','2'))).exists())throw Error('Seat still exists');});
 await probe('Member shares song request',true,()=>setDoc(child(member,'events','song-request'),{actorUid:'audit-member',actorName:'Member',type:'song',text:'Member requested Test Song',createdAt:serverTimestamp()}));
 await probe('Host receives song request',true,async()=>{if((await getDoc(child(host,'events','song-request'))).get('type')!=='song')throw Error('Missing song request');});
 await env.withSecurityRulesDisabled(c=>updateDoc(room(c.firestore()),{closed:true}));
 await probe('Closed room reaction',false,()=>send(member,'audit-member','closed','[live:256]'));
 console.log('Audit mismatches: '+mismatches);
 if(mismatches)process.exitCode=1;
}finally{await env.cleanup();}

