import assert from 'node:assert/strict';
import fs from 'node:fs';
import {initializeTestEnvironment} from '@firebase/rules-unit-testing';
import {doc,setDoc,getDoc,serverTimestamp,onSnapshot} from 'firebase/firestore';
import {ref,uploadBytes,getBytes,getDownloadURL,deleteObject} from 'firebase/storage';

const projectId='demo-kingplus';
const test=await initializeTestEnvironment({projectId,
  firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')},
  storage:{host:'127.0.0.1',port:9199,rules:fs.readFileSync('storage.rules','utf8')}});
try {
  const host=test.authenticatedContext('music-host'), guest=test.authenticatedContext('music-guest');
  const room=(db)=>doc(db,'live_rooms','music-room');
  await test.withSecurityRulesDisabled(async ctx=>{
    const r=room(ctx.firestore());
    await setDoc(r,{ownerUid:'music-host',isPrivate:false,closed:false,locked:false,entranceMode:'free'});
    for (const uid of ['music-host','music-guest']) await setDoc(doc(r,'members',uid),{uid,sessionId:uid+'-visit'});
  });
  const data=fs.readFileSync('tone.wav');
  const path='chat_media/music-host/room_music_music-room/playlist_fixture.wav';
  const asset=ref(host.storage(),path);
  await uploadBytes(asset,data,{contentType:'audio/wav'});
  const url=await getDownloadURL(asset);
  const db=host.firestore(), listener=guest.firestore();
  const entry=doc(room(db),'music_playlist','song');
  await setDoc(entry,{name:'tone.wav',url,ownerUid:'music-host',addedBy:'Host',addedAt:serverTimestamp()});
  assert.equal((await getDoc(doc(room(listener),'music_playlist','song'))).get('url'),url);
  assert.deepEqual(Buffer.from(await getBytes(ref(guest.storage(),path))),data);
  console.log('PASS uploaded WAV and guest playlist plus byte-exact download');
  for (const playing of [true,false]){
    let stop,timer;
    try {
      const observed=new Promise((resolve,reject)=>{
        timer=setTimeout(()=>reject(Error('listener timed out')),15000);
        stop=onSnapshot(doc(room(listener),'music_state','current'),{includeMetadataChanges:true},snap=>{
          if(snap.exists() && !snap.metadata.fromCache && snap.get('musicPlaying')===playing) resolve(snap.get('musicUrl'));
        },reject);
      });
      await setDoc(doc(room(db),'music_state','current'),{actorUid:'music-host',musicPlaying:playing,musicUrl:url,updatedAt:serverTimestamp()});
      assert.equal(await observed,url);
      console.log('PASS guest received server-confirmed musicPlaying='+playing);
    }finally{clearTimeout(timer);stop?.();}
  }
  await deleteObject(asset);
  console.log('PASS live play and pause observed on guest account; upload cleaned up');
}finally {await test.cleanup();}
