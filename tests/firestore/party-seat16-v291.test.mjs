import assert from 'node:assert/strict';
import fs from 'node:fs';
import {initializeTestEnvironment,assertSucceeds,assertFails} from '@firebase/rules-unit-testing';
import {doc,setDoc,getDoc,runTransaction,serverTimestamp,updateDoc} from 'firebase/firestore';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const host=env.authenticatedContext('host').firestore(),guest=env.authenticatedContext('guest').firestore(),outsider=env.authenticatedContext('outsider').firestore();
const base='live_rooms/seat16-v291',room=db=>doc(db,base),seat=(db,n)=>doc(db,base,'seats',String(n)),member=(db,uid)=>doc(db,base,'members',uid);
const record=uid=>({uid,name:uid,micOn:false,joinedAt:serverTimestamp()});
async function move(db,uid,target){
 await runTransaction(db,async tx=>{
  const r=await tx.get(room(db)),m=await tx.get(member(db,uid));
  assert.equal(m.get('uid'),uid);assert.equal(m.get('sessionId'),uid+'-session');
  const cap=r.get('maxSeats'),consoleSeat=cap===16?17:13;
  assert(target<=cap||(target===consoleSeat&&r.get('hostConsoleEnabled')&&r.get('ownerUid')===uid));
  const snapshots=[];for(let i=1;i<=17;i++)snapshots.push(await tx.get(seat(db,i)));
  const t=snapshots[target-1];if(t.exists()&&t.get('uid')!==uid)throw Error('occupied');
  for(let i=0;i<17;i++)if(i!==target-1&&snapshots[i].exists()&&snapshots[i].get('uid')===uid)tx.delete(seat(db,i+1));
  if(t.exists())tx.update(seat(db,target),{micOn:false});else tx.set(seat(db,target),record(uid));
 });
}
try{
 await env.clearFirestore();
 await env.withSecurityRulesDisabled(async ctx=>{
  const db=ctx.firestore();
  await setDoc(room(db),{ownerUid:'host',name:'Stage 16',maxSeats:16,hostConsoleEnabled:true,locked:false,muteAll:false,entranceMode:'free',isPrivate:false,closed:false,hasPassword:false});
  for(const uid of ['host','guest'])await setDoc(member(db,uid),{uid,name:uid,sessionId:uid+'-session'});
  await setDoc(seat(db,1),record('host'));await setDoc(seat(db,2),record('guest'));
 });
 await assertSucceeds(move(host,'host',16));
 assert.equal((await getDoc(seat(host,1))).exists(),false);
 assert.equal((await getDoc(seat(guest,16))).get('uid'),'host');
 await assertSucceeds(move(guest,'guest',13));
 await assert.rejects(move(guest,'guest',16),/occupied/);
 await assertFails(setDoc(seat(guest,17),record('guest')));
 await assertFails(setDoc(seat(outsider,14),record('outsider')));
 await assertFails(setDoc(seat(guest,14),{...record('guest'),micOn:true}));
 await assertFails(setDoc(seat(guest,99),record('guest')));
 await assertSucceeds(move(host,'host',17));
 await assertSucceeds(move(host,'host',1));
 await assertSucceeds(move(guest,'guest',2));
 await assertSucceeds(updateDoc(room(host),{maxSeats:12}));
 await assertFails(setDoc(seat(guest,16),record('guest')));
 await assertFails(setDoc(seat(guest,13),record('guest')));
 console.log('PASS 16-seat moves for host and guest, host-only console, single occupancy and capacity bounds');
}finally{await env.cleanup();}
