import assert from 'node:assert/strict';
import fs from 'node:fs';
import {assertFails,assertSucceeds,initializeTestEnvironment} from '@firebase/rules-unit-testing';
import {collection,deleteDoc,doc,getDoc,getDocs,limitToLast,onSnapshot,orderBy,query,
  serverTimestamp,setDoc,Timestamp,updateDoc} from 'firebase/firestore';

const env=await initializeTestEnvironment({
  projectId:'demo-kingplus',
  firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}
});

try {
  await env.clearFirestore();
  const roomId='channel-chat';
  const alice=env.authenticatedContext('alice').firestore();
  const bob=env.authenticatedContext('bob').firestore();
  const otherPhone=env.authenticatedContext('bob').firestore();
  const visitor=env.authenticatedContext('visitor').firestore();
  const room=db=>doc(db,'live_rooms',roomId);
  const liveMember=(db,uid)=>doc(room(db),'members',uid);
  const channelMember=(db,uid)=>doc(room(db),'channel_members',uid);
  const message=(db,id)=>doc(room(db),'channel_messages',id);
  const channels=(db)=>collection(room(db),'channel_messages');
  const enrollment=(uid,name)=>({uid,name,joinedAt:serverTimestamp()});
  const content=(uid,name,text='Hello channel')=>({uid,name,text,createdAt:serverTimestamp()});

  await assertSucceeds(setDoc(room(alice),{
    name:'Persistent channel',ownerUid:'alice',isPrivate:false,closed:false,entranceMode:'free'
  }));
  for(const [client,uid,name] of [[alice,'alice','Alice'],[bob,'bob','Bob']]){
    await assertSucceeds(setDoc(liveMember(client,uid),{uid,name}));
    await assertSucceeds(setDoc(channelMember(client,uid),enrollment(uid,name)));
  }
  await assertFails(setDoc(channelMember(visitor,'visitor'),enrollment('visitor','Visitor')));
  await assertFails(setDoc(channelMember(alice,'visitor'),enrollment('visitor','Visitor')));
  await assertFails(setDoc(message(visitor,'unauthorized'),content('visitor','Visitor')));
  await assertFails(getDocs(query(channels(visitor),orderBy('createdAt'),limitToLast(80))));
  await assertFails(getDocs(collection(room(visitor),'channel_members')));
  await assertFails(setDoc(message(bob,'impersonation'),content('alice','Alice')));
  await assertFails(setDoc(message(bob,'false-name'),content('bob','Alice')));
  await assertFails(setDoc(message(bob,'backdated'),{...content('bob','Bob'),createdAt:Timestamp.fromMillis(1)}));
  await assertFails(setDoc(message(bob,'too-long'),content('bob','Bob','x'.repeat(501))));

  // A member can keep chatting after leaving the voice Party. Two phones using
  // that account read the same history and messages do not reach the Party feed.
  await assertSucceeds(deleteDoc(liveMember(bob,'bob')));
  let listening;
  const ready=new Promise(resolve=>{listening=resolve;});
  const observed=new Promise((resolve,reject)=>{
    let unsubscribe=()=>{};
    const timeout=setTimeout(()=>{unsubscribe();reject(new Error('Channel message did not reach Bob'));},10000);
    unsubscribe=onSnapshot(query(channels(otherPhone),orderBy('createdAt'),limitToLast(80)),
      {includeMetadataChanges:true},(snapshot)=>{
        if(!snapshot.metadata.fromCache)listening();
        if(snapshot.metadata.fromCache||!snapshot.docs.some(row=>row.id==='hello'&&!row.metadata.hasPendingWrites))return;
        clearTimeout(timeout);unsubscribe();resolve();
      },error=>{clearTimeout(timeout);unsubscribe();reject(error);});
  });
  await Promise.race([ready,observed]);
  await assertSucceeds(setDoc(message(alice,'hello'),content('alice','Alice')));
  await observed;
  await assertSucceeds(setDoc(message(bob,'after-party'),content('bob','Bob','Still in chat')));
  assert.equal((await assertSucceeds(getDoc(message(otherPhone,'after-party')))).get('text'),'Still in chat');
  assert.equal((await assertSucceeds(getDocs(collection(room(otherPhone),'channel_members')))).size,2);
  assert.equal((await assertSucceeds(getDoc(doc(room(alice),'messages','hello')))).exists(),false);
  await assertFails(updateDoc(message(bob,'after-party'),{text:'History rewritten'}));
  await assertFails(deleteDoc(message(bob,'after-party')));

  const settings=doc(room(alice),'room_settings','channel_access');
  await assertSucceeds(setDoc(settings,{
    postMode:'moderators',chatMode:'members',adminMusic:true,welcomeBot:false,updatedAt:serverTimestamp()
  }));
  await assertFails(setDoc(message(bob,'read-only'),content('bob','Bob')));
  assert.equal((await assertSucceeds(getDoc(message(bob,'hello')))).get('text'),'Hello channel');
  await assertSucceeds(setDoc(message(alice,'host-post'),content('alice','Alice')));

  // A persistent channel roster is never a room invitation or a ban bypass.
  await assertSucceeds(setDoc(room(alice),{
    isPrivate:true,entranceMode:'invite',entryEpoch:'new-entry'
  },{merge:true}));
  await assertFails(getDoc(message(bob,'hello')));
  await assertFails(getDoc(channelMember(bob,'bob')));
  await assertSucceeds(setDoc(room(alice),{isPrivate:false,entranceMode:'free'},{merge:true}));
  await env.withSecurityRulesDisabled(admin=>
    setDoc(doc(room(admin.firestore()),'room_bans','bob'),{active:true})
  );
  await assertFails(getDoc(message(otherPhone,'hello')));
  await assertFails(getDocs(collection(room(otherPhone),'channel_members')));
  await assertSucceeds(setDoc(doc(room(alice),'messages','before-close'),{senderUid:'alice',text:'Before close'}));
  await assertSucceeds(setDoc(room(alice),{closed:true},{merge:true}));
  await assertFails(setDoc(doc(room(alice),'messages','after-close'),{senderUid:'alice',text:'After close'}));
  await assertFails(getDoc(message(alice,'hello')));
  await assertFails(setDoc(message(alice,'closed'),content('alice','Alice')));
  console.log('PASS Party channel history, cross-account live delivery, durable membership and read/write permissions');
} finally {
  await env.cleanup();
}
