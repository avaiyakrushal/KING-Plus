import fs from 'node:fs';
import assert from 'node:assert/strict';
import {initializeTestEnvironment,assertSucceeds,assertFails} from '@firebase/rules-unit-testing';
import {doc,setDoc,getDoc,runTransaction,collection,query,where,limit,getDocs,serverTimestamp,deleteField} from 'firebase/firestore';

const env=await initializeTestEnvironment({projectId:'demo-kingplus',
  firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const a=env.authenticatedContext('alice').firestore(), b=env.authenticatedContext('bob').firestore();
const room=db=>doc(db,'live_rooms','exit-test');
const mem=(db,uid)=>doc(db,'live_rooms','exit-test','members',uid);
const seat=(db,id)=>doc(db,'live_rooms','exit-test','seats',String(id));
const join=(db,uid,sessionId,deviceId)=>setDoc(mem(db,uid),{
  uid,sessionId,deviceId,name:uid,joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()
},{merge:true});
const heartbeat=(db,uid,sessionId,deviceId)=>setDoc(mem(db,uid),{
  uid,sessionId,deviceId,lastSeenAt:serverTimestamp()
},{merge:true});
const same=(joined,session,device)=>{
  if(!joined)return false;
  const data=joined.data();
  return data?.sessionId ? data.sessionId===session : data?.deviceId===device;
};
async function leave(db,uid,session,device){
  const refs=Array.from({length:13},(_,i)=>seat(db,i+1));
  return runTransaction(db,async tx=>{
    const joined=await tx.get(mem(db,uid));
    if(!joined.exists()||joined.data().uid!==uid||!same(joined,session,device))return 0;
    const held=[];for(const ref of refs)held.push(await tx.get(ref));
    let deleted=0;for(let i=0;i<held.length;i++){
      if(held[i].exists()&&held[i].data().uid===uid){tx.delete(refs[i]);deleted++;}
    }
    tx.delete(mem(db,uid));return deleted;
  });
}
try {
  await env.clearFirestore();
  await assertSucceeds(setDoc(room(a),{ownerUid:'alice',name:'KING Live Room',isPrivate:false,locked:false,closed:false}));
  await assertSucceeds(join(a,'alice','session-a','device-a'));
  await assertSucceeds(join(b,'bob','session-b','device-b'));
  await assertSucceeds(setDoc(seat(a,1),{uid:'alice',name:'Alice',micOn:false}));
  await assertSucceeds(setDoc(seat(b,2),{uid:'bob',name:'Bob',micOn:false}));
  const firstJoined=(await getDoc(mem(a,'alice'))).get('joinedAt');
  await assertSucceeds(heartbeat(a,'alice','session-a','device-a'));
  assert((await getDoc(mem(a,'alice'))).get('joinedAt').isEqual(firstJoined));
  await assertFails(heartbeat(a,'alice','session-a','different-device'));
  await assertSucceeds(setDoc(seat(a,4),{uid:'alice',name:'Alice',micOn:false}));
  assert.equal(await assertSucceeds(leave(a,'alice','session-a','device-a')),2);
  assert.equal((await assertSucceeds(getDoc(seat(a,4)))).exists(),false);
  assert.equal((await assertSucceeds(getDoc(seat(a,1)))).exists(),false);
  assert.equal((await assertSucceeds(getDoc(mem(a,'alice')))).exists(),false);
  assert.equal((await assertSucceeds(getDoc(seat(b,2)))).data().uid,'bob');
  console.log('PASS live Room exit releases own seat and membership, not other user');

  const secondPhone=env.authenticatedContext('alice').firestore();
  await assertSucceeds(join(a,'alice','session-a','device-a'));
  await assertSucceeds(join(secondPhone,'alice','session-new','device-new'));
  await assertSucceeds(setDoc(seat(secondPhone,3),{uid:'alice',name:'Alice',micOn:false}));
  await assertFails(heartbeat(a,'alice','session-a','device-a'));
  await assertFails(setDoc(mem(a,'alice'),{sessionId:deleteField()},{merge:true}));
  await assertSucceeds(heartbeat(secondPhone,'alice','session-new','device-new'));
  assert.equal(await assertSucceeds(leave(a,'alice','session-a','device-a')),0);
  assert.equal((await assertSucceeds(getDoc(seat(a,3)))).data().uid,'alice');
  assert.equal((await assertSucceeds(getDoc(mem(a,'alice')))).data().sessionId,'session-new');
  console.log('PASS stale older-phone heartbeat and exit cannot reclaim or clear newer same-account session');

  assert.equal(await assertSucceeds(leave(secondPhone,'alice','session-new','device-new')),1);
  assert.equal((await assertSucceeds(getDoc(seat(a,3)))).exists(),false);
  await assertFails(heartbeat(a,'alice','session-a','device-a'));
  assert.equal((await assertSucceeds(getDoc(mem(a,'alice')))).exists(),false);
  const legacy=env.authenticatedContext('legacy').firestore();
  await assertSucceeds(setDoc(mem(legacy,'legacy'),{uid:'legacy',name:'Legacy member'}));
  await assertSucceeds(setDoc(mem(legacy,'legacy'),{lastSeenAt:serverTimestamp()},{merge:true}));
  await assertSucceeds(join(legacy,'legacy','modern-visit','modern-device'));
  console.log('PASS current second session safely releases its seat');
} finally {await env.cleanup();}
