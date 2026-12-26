import {initializeTestEnvironment,assertSucceeds,assertFails} from '@firebase/rules-unit-testing';
import {doc,setDoc,getDoc,getDocs,getDocsFromServer,getAggregateFromServer,count,sum,writeBatch,runTransaction,collection,query,where,limit,startAfter,orderBy,onSnapshot,Timestamp,serverTimestamp,deleteDoc,updateDoc,Bytes} from 'firebase/firestore';
import fs from 'node:fs';
import assert from 'node:assert/strict';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const A=env.authenticatedContext('alice').firestore(),B=env.authenticatedContext('bob').firestore();
try{
 await env.clearFirestore();
 await env.withSecurityRulesDisabled(async context=>{
  const db=context.firestore();
  for(let offset=0;offset<650;offset+=400){
   const batch=writeBatch(db);
   for(let i=offset;i<Math.min(650,offset+400);i++)batch.set(doc(db,'live_rooms','r'+String(i).padStart(4,'0')),
    {ownerUid:'alice',ownerName:'Alice',name:'Room '+i,category:i<350?'Game':i%2?'Music':'KTV',closed:i%13===0});
   await batch.commit();
  }
  await setDoc(doc(db,'public_profiles','alice'),{uid:'alice',displayName:'Alice',searchName:'alice',bio:'Existing bio',vipLevel:3});
  await setDoc(doc(db,'users','alice'),{uid:'alice'});
  await setDoc(doc(db,'wallets','alice'),{coins:73,giftScore:91,rechargeDiamondsTotal:0});
 });

 // Private profile visitors and atomic room administrator notifications.
 await env.withSecurityRulesDisabled(async context=>{
  const db=context.firestore();
  await setDoc(doc(db,'public_profiles','bob'),{uid:'bob',displayName:'Bob'});
  await setDoc(doc(db,'live_rooms','role_notice_284'),{ownerUid:'alice',name:'Royal room',closed:false});
  await setDoc(doc(db,'live_rooms','role_notice_284','members','bob'),{uid:'bob'});
 });
 const visitor=(db)=>doc(db,'public_profiles','alice','visitors','bob');
 await assertSucceeds(setDoc(visitor(B),{uid:'bob',name:'Bob',visitedAt:serverTimestamp()}));
 await assertSucceeds(getDoc(visitor(A)));
 await assertFails(getDoc(visitor(B)));
 await assertFails(setDoc(visitor(B),{uid:'bob',name:'Bob',visitedAt:Timestamp.fromMillis(100)}));
 const role=(db)=>doc(db,'live_rooms','role_notice_284','roles','bob');
 const notice=(db)=>doc(db,'room_admin_notices','bob','rooms','role_notice_284');
 const receipt=(granted)=>({uid:'bob',actorUid:'alice',roomName:'Royal room',granted,createdAt:serverTimestamp()});
 await assertFails(setDoc(notice(A),receipt(true)));
 await assertFails(setDoc(notice(B),receipt(true)));
 const grant=writeBatch(A);
 grant.set(role(A),{uid:'bob',role:'cohost',grantedBy:'alice',updatedAt:serverTimestamp()});
 grant.set(notice(A),receipt(true));
 await assertSucceeds(grant.commit());
 assert.equal((await assertSucceeds(getDoc(notice(B)))).get('granted'),true);
 await assertFails(getDoc(notice(A)));
 const remove=writeBatch(A);
 remove.delete(role(A));remove.set(notice(A),receipt(false));
 await assertSucceeds(remove.commit());
 assert.equal((await assertSucceeds(getDoc(notice(B)))).get('granted'),false);
 await env.withSecurityRulesDisabled(async context=>deleteDoc(doc(context.firestore(),'live_rooms','role_notice_284')));
 console.log('PASS private verified profile visitors and atomic room admin notices');
 // A category must find rooms beyond the first 300 records without loading them all first.
 let cursor=null, pages=0;const seen=new Set();
 do{
  const filters=[where('category','in',['Music','music','Sing','sing','KTV','ktv','Radio','radio']),limit(50)];
  if(cursor)filters.push(startAfter(cursor));
  const snapshot=await assertSucceeds(getDocs(query(collection(A,'live_rooms'),...filters)));
  for(const room of snapshot.docs){assert(!seen.has(room.id));seen.add(room.id);assert(['Music','KTV'].includes(room.data().category));}
  cursor=snapshot.docs.at(-1);pages++;
  if(snapshot.size<50)break;
 }while(pages<20);
 assert.equal(seen.size,300);assert(seen.has('r0649'));assert(pages>1);
 const first=await getDocs(query(collection(A,'live_rooms'),where('closed','==',false),limit(50)));
 const second=await getDocs(query(collection(A,'live_rooms'),where('closed','==',false),startAfter(first.docs.at(-1)),limit(50)));
 assert.equal(first.size,50);assert.equal(second.size,50);
 assert(!second.docs.some(d=>first.docs.some(a=>a.id===d.id)));
 // Mirror the Home's exact createdAt ordering and page sizes; Popular scans its 24-room window.
 await env.withSecurityRulesDisabled(async context=>{
  const db=context.firestore();
  for(let i=0;i<32;i++)await setDoc(doc(db,'live_rooms','home_rt_'+String(i).padStart(2,'0')),
   {ownerUid:'alice',ownerName:'Alice',name:'Home Room '+i,category:'Music',closed:false,createdAt:Timestamp.fromMillis(1700000000000+i)});
 });
 let homeCursor=null,homePages=0;const homeSeen=[];
 do{
  const constraints=[where('closed','==',false),where('category','in',['Music','music','Sing','sing','KTV','ktv','Radio','radio']),orderBy('createdAt','desc')];
  if(homeCursor)constraints.push(startAfter(homeCursor));
  constraints.push(limit(8));
  const page=await assertSucceeds(getDocs(query(collection(A,'live_rooms'),...constraints)));
  assert(page.size<=8);for(let i=1;i<page.size;i++)assert(page.docs[i-1].get('createdAt').toMillis()>page.docs[i].get('createdAt').toMillis());
  homeSeen.push(...page.docs.map(d=>d.id));homeCursor=page.docs.at(-1);homePages++;
  if(page.size<8)break;
 }while(homePages<8);
 assert.equal(homeSeen.length,32);assert.equal(new Set(homeSeen).size,32);assert(homePages>1);
 const popularFirst=await assertSucceeds(getDocs(query(collection(A,'live_rooms'),where('closed','==',false),orderBy('createdAt','desc'),limit(24))));
 const popularSecond=await assertSucceeds(getDocs(query(collection(A,'live_rooms'),where('closed','==',false),orderBy('createdAt','desc'),startAfter(popularFirst.docs.at(-1)),limit(24))));
 assert.equal(popularFirst.size,24);assert.equal(popularSecond.size,8);
 assert(!popularSecond.docs.some(d=>popularFirst.docs.some(a=>a.id===d.id)));
 const observedNewest=new Promise((resolve,reject)=>{
  let stop=()=>{};const timer=setTimeout(()=>{stop();reject(Error('Home listener did not receive the new room'));},10000);
  stop=onSnapshot(query(collection(A,'live_rooms'),where('closed','==',false),where('category','in',['Music','music','Sing','sing','KTV','ktv','Radio','radio']),orderBy('createdAt','desc'),limit(8)),snap=>{
   if(snap.docs.some(d=>d.id==='home_rt_latest')){clearTimeout(timer);stop();resolve();}
  },error=>{clearTimeout(timer);stop();reject(error);});
 });
 await env.withSecurityRulesDisabled(async context=>setDoc(doc(context.firestore(),'live_rooms','home_rt_latest'),
  {ownerUid:'alice',ownerName:'Alice',name:'Newest Home Room',category:'Music',closed:false,createdAt:Timestamp.fromMillis(1700000010000)}));
 await observedNewest;
 // V345: the oldest room is absent from the 20 newest but becomes discoverable
 // after a host joins. A second signed-in account verifies actual membership.
 {
  const old='home_rt_00',hostRoom=doc(A,'live_rooms',old);
  const hostMember=doc(A,'live_rooms',old,'members','alice');
  await assertSucceeds(updateDoc(hostRoom,{isPrivate:false,entranceMode:'free'}));
  const newest=await assertSucceeds(getDocsFromServer(query(collection(B,'live_rooms'),
    where('closed','==',false),orderBy('createdAt','desc'),limit(20))));
  assert.equal(newest.size,20);assert(!newest.docs.some(d=>d.id===old));
  await assertSucceeds(setDoc(hostMember,{uid:'alice',sessionId:'visit345',deviceId:'phone1',
    joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()}));
  await assertSucceeds(runTransaction(A,async tx=>{
    const room=await tx.get(hostRoom),member=await tx.get(hostMember);
    assert.equal(room.get('ownerUid'),'alice');assert.equal(member.get('sessionId'),'visit345');
    tx.update(hostMember,{lastSeenAt:serverTimestamp()});
    tx.update(hostRoom,{hostActiveAt345:serverTimestamp()});
  }));
  const cutoff=Timestamp.fromMillis(Date.now()-90000);
  const recent=await assertSucceeds(getDocsFromServer(query(collection(B,'live_rooms'),
    where('hostActiveAt345','>',cutoff),orderBy('hostActiveAt345','desc'),limit(60))));
  assert(recent.docs.some(d=>d.id===old&&d.get('closed')===false));
  const active=async()=> (await assertSucceeds(getAggregateFromServer(query(
    collection(B,'live_rooms',old,'members'),where('lastSeenAt','>',cutoff)),{active:count()}))).data().active;
  assert.equal(await active(),1);
  await assertSucceeds(deleteDoc(hostMember));assert.equal(await active(),0);
  console.log('PASS V345 old live room outside first 20, verified second viewer, empty after exit');
 }

 const wallet=(await assertSucceeds(getDoc(doc(A,'wallets','alice')))).data();
 assert.equal(wallet.coins,73);assert.equal(wallet.giftScore,91);
 await assertFails(setDoc(doc(A,'wallets','alice'),{coins:91,giftScore:73}));
 const livePhoto=new Promise((resolve,reject)=>{
  const timer=setTimeout(()=>{off();reject(Error('Photo update did not reach another account'));},10000);
  const off=onSnapshot(doc(B,'public_profiles','alice'),d=>{if(d.data()?.photoUrl==='https://example.com/avatar.jpg'){clearTimeout(timer);off();resolve();}},reject);
 });
 const photo=writeBatch(A);photo.update(doc(A,'public_profiles','alice'),{photoUrl:'https://example.com/avatar.jpg'});
 photo.update(doc(A,'users','alice'),{photoUrl:'https://example.com/avatar.jpg'});await assertSucceeds(photo.commit());await livePhoto;
 assert.equal((await getDoc(doc(A,'public_profiles','alice'))).data().bio,'Existing bio');
 // A denied public identity edit must not partially update the private photo record.
 const denied=writeBatch(A);denied.update(doc(A,'public_profiles','alice'),{vipLevel:99});
 denied.update(doc(A,'users','alice'),{photoUrl:'https://example.com/forged.jpg'});
 await assertFails(denied.commit());
 assert.equal((await getDoc(doc(A,'users','alice'))).data().photoUrl,'https://example.com/avatar.jpg');
 await assertFails(setDoc(doc(A,'public_profiles','alice'),{uid:'alice',vipLevel:0}));
 assert.equal((await getDoc(doc(A,'public_profiles','alice'))).data().vipLevel,3);
 const reactionRoom='emoji-party';
 await assertSucceeds(setDoc(doc(A,'live_rooms',reactionRoom),{
  ownerUid:'alice',name:'Emojis',isPrivate:false,closed:false,entranceMode:'free'
 }));
 for(const [client,uid] of [[A,'alice'],[B,'bob']]){
  await assertSucceeds(setDoc(doc(client,'live_rooms',reactionRoom,'members',uid),{uid,name:uid}));
 }
 const posterRef=db=>doc(db,'live_rooms',reactionRoom);
 await assertSucceeds(updateDoc(posterRef(A),{royalPoster:7,updatedAt:serverTimestamp()}));
 assert.equal((await assertSucceeds(getDoc(posterRef(B)))).get('royalPoster'),7);
 await assertFails(updateDoc(posterRef(B),{royalPoster:3}));
 const event=(client,id)=>doc(client,'live_rooms',reactionRoom,'events',id);
 const chat=(client,id)=>doc(client,'live_rooms',reactionRoom,'messages',id);
 const reaction=(id,token)=>{
  const batch=writeBatch(A);
  batch.set(event(A,id),{actorUid:'alice',actorName:'Alice',type:'live_emoji',emoji:token,text:token,createdAt:serverTimestamp()});
  batch.set(chat(A,id),{senderUid:'alice',senderName:'Alice',text:token,createdAt:serverTimestamp()});
  return batch.commit();
 };
 await assertSucceeds(reaction('dice','[king:dice:6]'));
 assert.equal((await assertSucceeds(getDoc(event(B,'dice')))).get('emoji'),'[king:dice:6]');
 assert.equal((await assertSucceeds(getDoc(chat(B,'dice')))).get('text'),'[king:dice:6]');
 await assertFails(reaction('bad-dice','[king:dice:9]'));
 for (const id of [176,187,200,214,228,242,255]) {
  await assertSucceeds(reaction('gif-'+id,'[live:'+id+']'));
  assert.equal((await assertSucceeds(getDoc(event(B,'gif-'+id)))).get('emoji'),'[live:'+id+']');
 }
 // Exercise the exact V205 Android transaction with two authenticated accounts.
 await assertSucceeds(updateDoc(doc(A,'live_rooms',reactionRoom,'members','alice'),{sessionId:'alice-gif-visit',joinedAt:serverTimestamp()}));
 await assertSucceeds(updateDoc(doc(B,'live_rooms',reactionRoom,'members','bob'),{sessionId:'bob-gif-visit',joinedAt:serverTimestamp()}));
 const liveRoom=doc(A,'live_rooms',reactionRoom),aliceMember=doc(A,'live_rooms',reactionRoom,'members','alice');
 const sendNewReaction=(id,token,expectedSession='alice-gif-visit')=>runTransaction(A,async tx=>{
  const room=await tx.get(liveRoom),member=await tx.get(aliceMember);
  if(!room.exists()||room.get('closed')===true||!member.exists()||member.get('uid')!=='alice'||member.get('sessionId')!==expectedSession)
   throw new Error('Inactive Party session');
  tx.set(event(A,id),{actorUid:'alice',actorName:'Alice',type:'live_emoji',emoji:token,text:token,createdAt:serverTimestamp()});
  tx.set(chat(A,id),{senderUid:'alice',senderName:'Alice',text:token,createdAt:serverTimestamp()});
 });
 const pickerIds=[200,201,...Array.from({length:198},(_,i)=>256+i)];
 assert.equal(new Set(pickerIds).size,200);
 for(let start=0;start<pickerIds.length;start+=8){
  const block=pickerIds.slice(start,start+8);
  await Promise.all(block.map(async id=>{
   const token='[live:'+id+']',key='v205-gif-'+id;
   await assertSucceeds(sendNewReaction(key,token));
   const [received,receivedChat]=await Promise.all([getDoc(event(B,key)),getDoc(chat(B,key))]);
   assert.equal(received.get('emoji'),token);assert.equal(receivedChat.get('text'),token);
  }));
 }
 for(const id of [454,455,499,500,999])await assertFails(sendNewReaction('out-of-range-'+id,'[live:'+id+']'));
 await assertFails(reaction('invalid-gif-zero','[live:0200]'));
 await assertFails(sendNewReaction('invalid-new-zero','[live:0256]'));
 await assertFails(sendNewReaction('invalid-new-negative','[live:-1]'));
 await assertSucceeds(updateDoc(aliceMember,{sessionId:'alice-new-visit',joinedAt:serverTimestamp()}));
 await assert.rejects(sendNewReaction('stale-new-gif','[live:256]'),/Inactive Party session/);
 assert.equal((await getDoc(event(B,'stale-new-gif'))).exists(),false);
 assert.equal((await getDoc(chat(B,'stale-new-gif'))).exists(),false);
 console.log('PASS all 200 current Party GIFs: session-bound event and chat delivery to second authenticated client; invalid IDs and stale visit rejected');
 // Check-in XP and settled recharge totals are authoritative. Public VIP is not.
 await assertFails(reaction('locked-level','[live:100]'));
 await assertFails(reaction('unverified-vip','[live:110]'));
 await assertFails(setDoc(chat(A,'chat-only'),{senderUid:'alice',text:'[live:119]'}));
 await assertFails(reaction('ambiguous','[live:011]'));
 const setEntitlements=(xp,recharged)=>env.withSecurityRulesDisabled(async context=>{
  const backend=context.firestore();
  await setDoc(doc(backend,'king_daily_checkins','alice'),{uid:'alice',activityXp:xp});
  await setDoc(doc(backend,'wallets','alice'),{rechargeDiamondsTotal:recharged},{merge:true});
 });
 await setEntitlements(1299,499);
 await assertFails(reaction('below-level','[live:100]'));
 await assertFails(reaction('below-vip','[live:110]'));
 await setEntitlements(1300,500);
 await assertSucceeds(reaction('level-three','[live:100]'));
 await assertSucceeds(reaction('vip-one','[live:110]'));
 await assertFails(reaction('still-locked','[live:119]'));
 await setEntitlements(1300,10690000);
 await assertSucceeds(reaction('vip-twenty-one','[live:119]'));
 await assertSucceeds(setDoc(doc(A,'users','alice'),{partyEmojiFavorites:['[king:666]']},{merge:true}));
 const secondPhone=env.authenticatedContext('alice').firestore();
 assert.deepEqual((await assertSucceeds(getDoc(doc(secondPhone,'users','alice')))).get('partyEmojiFavorites'),['[king:666]']);
 await assertFails(getDoc(doc(B,'users','alice')));
 await assertSucceeds(setDoc(doc(A,'live_rooms',reactionRoom),{closed:true},{merge:true}));
 await assertFails(reaction('closed','[king:666]'));
 console.log('PASS Party reactions: cross-account delivery, verified Level/VIP 1/VIP 21, malformed token rejection and same-account favorites');
 const worn=(db,uid='alice')=>doc(db,'king_worn_medals',uid);
 const equip=medal=>({uid:'alice',medal,updatedAt:serverTimestamp()});
 await assertFails(setDoc(worn(A),equip('first_checkin')));
 await env.withSecurityRulesDisabled(async context=>{
  await setDoc(doc(context.firestore(),'king_daily_checkins','alice'),{
   totalClaims:7,streak:1,bestStreak:7
  },{merge:true});
 });
 await assertFails(setDoc(worn(A),equip('custom_vip')));
 await assertFails(setDoc(worn(A),equip('thirty_checkins')));
 await assertSucceeds(setDoc(worn(A),equip('seven_day_streak')));
 assert.equal((await assertSucceeds(getDoc(worn(secondPhone)))).get('medal'),'seven_day_streak');
 assert.equal((await assertSucceeds(getDoc(worn(B)))).get('medal'),'seven_day_streak');
 await assertFails(setDoc(worn(B),equip('seven_checkins')));
 await assertFails(getDoc(doc(B,'king_daily_checkins','alice')));
 await assertSucceeds(setDoc(worn(A),equip('')));
 assert.equal((await assertSucceeds(getDoc(worn(secondPhone)))).get('medal'),'');
 console.log('PASS verified medals: same-account wear and remove, public display, unearned and cross-user writes denied');
 const channel='channel-zone';
 await assertSucceeds(setDoc(doc(A,'live_rooms',channel),{
  ownerUid:'alice',name:'Channel Zone',isPrivate:false,closed:false,entranceMode:'free'
 }));
 const outsider=env.authenticatedContext('guest').firestore();
 const admin=env.authenticatedContext('helper').firestore();
 for(const [client,uid] of [[A,'alice'],[B,'bob'],[admin,'helper']]){
  await assertSucceeds(setDoc(doc(client,'live_rooms',channel,'members',uid),{uid,name:uid}));
 }
 await assertSucceeds(setDoc(doc(A,'live_rooms',channel,'roles','helper'),{uid:'helper',role:'cohost'}));
 const channelDoc=(db,path,id)=>doc(db,'live_rooms',channel,path,id);
 const note=uid=>({uid,name:uid,text:'Welcome to the channel',createdAt:serverTimestamp()});
 await assertSucceeds(setDoc(channelDoc(B,'channel_posts','bob-1'),note('bob')));
 await assertSucceeds(getDoc(channelDoc(A,'channel_posts','bob-1')));
 await assertFails(getDoc(channelDoc(outsider,'channel_posts','bob-1')));
 await assertFails(setDoc(channelDoc(B,'channel_posts','spoof-host'),note('alice')));
 const access=db=>channelDoc(db,'room_settings','channel_access');
 const restricted={postMode:'moderators',chatMode:'moderators',adminMusic:false,welcomeBot:true,updatedAt:serverTimestamp()};
 await assertFails(setDoc(access(admin),restricted));
 await assertSucceeds(setDoc(access(A),restricted));
 const guestSettings=await assertSucceeds(getDoc(access(B)));
 if(guestSettings.get('chatMode')!=='moderators'||guestSettings.get('adminMusic')!==false)
   throw Error('Members could not read the changed Party permissions');
 await assertFails(setDoc(channelDoc(B,'channel_posts','bob-2'),note('bob')));
 await assertSucceeds(setDoc(channelDoc(admin,'channel_posts','helper-1'),note('helper')));
 await assertFails(setDoc(channelDoc(B,'messages','member-chat'),{senderUid:'bob',text:'Hello'}));
 await assertSucceeds(setDoc(channelDoc(admin,'messages','admin-chat'),{senderUid:'helper',text:'Hello'}));
 await assertFails(setDoc(channelDoc(B,'events','member-emoji'),{
  actorUid:'bob',type:'live_emoji',text:'[king:666]',emoji:'[king:666]',createdAt:serverTimestamp()
 }));
 await assertFails(setDoc(channelDoc(B,'events','fake-robot'),{actorUid:'bob',type:'robot',text:'Welcome!'}));
 await assertSucceeds(setDoc(channelDoc(admin,'events','admin-robot'),{actorUid:'helper',type:'robot',text:'Welcome!'}));
 const music=(client,uid)=>setDoc(channelDoc(client,'music_state','playing'),{actorUid:uid});
 await assertFails(music(admin,'helper'));
 await assertFails(updateDoc(doc(admin,'live_rooms',channel),{currentSong:'Unauthorised'}));
 await assertSucceeds(music(A,'alice'));
 await assertSucceeds(updateDoc(access(A),{adminMusic:true,updatedAt:serverTimestamp()}));
 await assertSucceeds(music(admin,'helper'));
 await assertSucceeds(updateDoc(access(A),{chatMode:'members',adminMusic:false,updatedAt:serverTimestamp()}));
 await assertFails(music(admin,'helper'));
 await assertSucceeds(setDoc(channelDoc(B,'messages','after-unmute'),{senderUid:'bob',text:'Chat enabled again'}));
 await assertFails(deleteDoc(channelDoc(B,'channel_posts','helper-1')));
 await assertSucceeds(deleteDoc(channelDoc(admin,'channel_posts','bob-1')));
 console.log('PASS Channel Zone: member access, post/chat restriction, administrator music and robot permissions');
 // An opted-in Host commits credentials and admission policy together. The
 // guest contract stays the same, including clients from before adoption.
 const admissionRoomId='atomic-admission';
 const admissionRoom=db=>doc(db,'live_rooms',admissionRoomId);
 const admissionSecret=db=>doc(db,'live_rooms',admissionRoomId,'secrets','password');
 const admissionMember=(db,uid)=>doc(db,'live_rooms',admissionRoomId,'members',uid);
 const admissionGrant=(db,uid)=>doc(db,'live_rooms',admissionRoomId,'access',uid);
 const admissionPolicy=(mode,entryEpoch)=>({
  entryPolicyVersion:1, entranceMode:mode,isPrivate:mode!=='free',hasPassword:mode==='password',
  familyCode:'',entryEpoch,updatedAt:serverTimestamp()
 });
 const admissionPassword=(passwordHash,entryEpoch)=>({passwordHash,entryEpoch,ownerUid:'alice',updatedAt:serverTimestamp()});
 const passwordProof=(db,uid,passwordHash,entryEpoch)=>setDoc(admissionGrant(db,uid),
  {uid,passwordHash,entryEpoch,createdAt:serverTimestamp()});
 const epoch=n=>'00000000-0000-4000-8000-'+String(n).padStart(12,'0');
 const oldPassword='a'.repeat(64), freshPassword='b'.repeat(64);
 const publishAdmission=(db,expected,shown,nextEpoch,passwordHash,secretEpoch=nextEpoch)=>runTransaction(db,async tx=>{
  const current=await tx.get(admissionRoom(db));
  if((current.get('entryEpoch')||'')!==expected)throw new Error('Admission settings changed');
  tx.update(admissionRoom(db),admissionPolicy(shown,nextEpoch));
  if(shown==='password')tx.set(admissionSecret(db),admissionPassword(passwordHash,secretEpoch));
  else tx.delete(admissionSecret(db));
 });
 await assertSucceeds(setDoc(admissionRoom(A),{ownerUid:'alice',name:'Atomic admission',isPrivate:true,
  hasPassword:true,entranceMode:'password',entryEpoch:epoch(1),closed:false,locked:false}));
 await assertSucceeds(setDoc(admissionSecret(A),{ownerUid:'alice',passwordHash:oldPassword}));
 await assertFails(getDoc(admissionSecret(A)));
 await assertSucceeds(passwordProof(B,'bob',oldPassword,epoch(1)));
 await assertSucceeds(setDoc(admissionMember(B,'bob'),{uid:'bob',name:'Bob'}));
 await assertFails(updateDoc(admissionRoom(A),admissionPolicy('password',epoch(2))));
 await assertFails(publishAdmission(A,epoch(1),'password',epoch(2),freshPassword,epoch(3)));
 assert.equal((await getDoc(admissionRoom(B))).get('entryEpoch'),epoch(1));
 await assertSucceeds(publishAdmission(A,epoch(1),'password',epoch(2),freshPassword));
 await assertFails(updateDoc(admissionRoom(A),admissionPolicy('password',epoch(3))));
 await assertFails(setDoc(admissionSecret(A),admissionPassword(oldPassword,epoch(2))));
 await assertFails(deleteDoc(admissionSecret(A)));
 await assertFails(publishAdmission(B,epoch(2),'password',epoch(3),oldPassword));
 await assertFails(getDoc(admissionMember(B,'bob')));
 await assertFails(passwordProof(B,'bob',oldPassword,epoch(2)));
 await assertSucceeds(passwordProof(B,'bob',freshPassword,epoch(2)));
 await assertSucceeds(getDoc(admissionMember(B,'bob')));
 await assertFails(updateDoc(admissionRoom(A),admissionPolicy('invite',epoch(3))));
 await assertFails(updateDoc(admissionRoom(A),{entryPolicyVersion:0}));
 await assertSucceeds(updateDoc(admissionRoom(A),{name:'Room renamed'}));
 await assertSucceeds(setDoc(doc(A,'live_rooms',admissionRoomId,'secrets','other'),{ownerUid:'alice'}));
 const concurrent=await Promise.allSettled([
  publishAdmission(A,epoch(2),'invite',epoch(3)),
  publishAdmission(secondPhone,epoch(2),'invite',epoch(4))
 ]);
 assert.equal(concurrent.filter(result=>result.status==='fulfilled').length,1);
 assert.equal(concurrent.find(result=>result.status==='rejected').reason.message,'Admission settings changed');
 const inviteEpoch=(await getDoc(admissionRoom(B))).get('entryEpoch');
 assert([epoch(3),epoch(4)].includes(inviteEpoch));
 await assertFails(passwordProof(B,'bob',freshPassword,inviteEpoch));
 await assertFails(getDoc(admissionMember(B,'bob')));
 await assertSucceeds(setDoc(admissionGrant(A,'bob'),{uid:'bob',grantedBy:'alice',entryEpoch:inviteEpoch,createdAt:serverTimestamp()}));
 await assertSucceeds(getDoc(admissionMember(B,'bob')));
 await assertSucceeds(publishAdmission(A,inviteEpoch,'free',epoch(5)));
 await assertSucceeds(setDoc(admissionMember(outsider,'guest'),{uid:'guest',name:'Guest'}));
 console.log('PASS Party admission: atomic Host password rotation/removal, concurrent updates, and legacy guest proof');

 // Member-based admission is server-issued, expires before join, and belongs only to the exact visit.
 await assertSucceeds(deleteDoc(admissionMember(B,'bob')));
 await assertSucceeds(publishAdmission(A,epoch(5),'member_follow',epoch(6)));
 const followProof=db=>doc(db,'live_rooms',admissionRoomId,'follow_admissions','bob');
 const sessionJoin=(sessionId)=>({uid:'bob',name:'Bob',sessionId,joinedAt:serverTimestamp(),lastSeenAt:serverTimestamp()});
 const setFollowProof=(entryEpoch,sessionId,duration)=>env.withSecurityRulesDisabled(context=>
  setDoc(followProof(context.firestore()),{uid:'bob',entryEpoch,sessionId,expiresAt:Timestamp.fromMillis(Date.now()+duration)}));
 await assertFails(setDoc(followProof(B),{uid:'bob',entryEpoch:epoch(6),sessionId:'visit-one',
  expiresAt:Timestamp.fromMillis(Date.now()+90_000)}));
 await assertFails(getDoc(admissionMember(B,'bob')));
 await setFollowProof(epoch(6),'visit-one',-1000);
 await assertFails(setDoc(admissionMember(B,'bob'),sessionJoin('visit-one')));
 await setFollowProof(epoch(5),'visit-one',90_000);
 await assertFails(setDoc(admissionMember(B,'bob'),sessionJoin('visit-one')));
 await setFollowProof(epoch(6),'visit-one',90_000);
 await assertFails(setDoc(admissionMember(B,'bob'),sessionJoin('wrong-visit')));
 await assertSucceeds(setDoc(admissionMember(B,'bob'),sessionJoin('visit-one')));
 await assertSucceeds(setDoc(doc(B,'live_rooms',admissionRoomId,'messages','before-proof-expiry'),
  {senderUid:'bob',senderName:'Bob',text:'Party joined',createdAt:serverTimestamp()}));
 await setFollowProof(epoch(6),'visit-one',-1000);
 await assertSucceeds(setDoc(doc(B,'live_rooms',admissionRoomId,'messages','after-proof-expiry'),
  {senderUid:'bob',senderName:'Bob',text:'Party still joined',createdAt:serverTimestamp()}));
 await assertFails(setDoc(admissionMember(B,'bob'),sessionJoin('wrong-visit')));
 await assertSucceeds(deleteDoc(admissionMember(B,'bob')));
 await assertFails(setDoc(admissionMember(B,'bob'),sessionJoin('visit-one')));
 await setFollowProof(epoch(6),'visit-two',90_000);
 await assertSucceeds(setDoc(admissionMember(B,'bob'),sessionJoin('visit-two')));
 await assertSucceeds(setDoc(doc(A,'live_rooms',admissionRoomId,'members','alice'),{uid:'alice',name:'Alice'}));
 const followReaction=writeBatch(B);
 const reactionToken='[king:dice:4]';
 followReaction.set(doc(B,'live_rooms',admissionRoomId,'events','follow-reaction'),{
  type:'live_emoji',actorUid:'bob',actorName:'Bob',text:reactionToken,emoji:reactionToken,createdAt:serverTimestamp()});
 followReaction.set(doc(B,'live_rooms',admissionRoomId,'messages','follow-reaction'),{
  senderUid:'bob',senderName:'Bob',text:reactionToken,createdAt:serverTimestamp()});
 await assertSucceeds(followReaction.commit());
 const followGift=writeBatch(B);
 const freeGiftFields={type:'gift',giftId:'follow-gift',giftName:'Rose Rain',giftIcon:'🌹',giftQty:1,
  giftValue:0,text:'Bob sent a free gift',targetUid:'alice',targetName:'Alice',createdAt:serverTimestamp()};
 followGift.set(doc(B,'live_rooms',admissionRoomId,'events','follow-gift'),
  {...freeGiftFields,actorUid:'bob',actorName:'Bob',giftUnitCost:0,freeGift:true});
 followGift.set(doc(B,'live_rooms',admissionRoomId,'messages','follow-gift'),
  {...freeGiftFields,senderUid:'bob',senderName:'Bob'});
 await assertSucceeds(followGift.commit());
 const ownFollowSeat=doc(B,'live_rooms',admissionRoomId,'seats','1');
 await assertSucceeds(setDoc(ownFollowSeat,{uid:'bob',name:'Bob',micOn:false}));
 await assertSucceeds(publishAdmission(A,epoch(6),'member_follow',epoch(7)));
 await assertFails(getDoc(doc(B,'live_rooms',admissionRoomId,'messages','after-proof-expiry')));
 await assertSucceeds(getDoc(admissionMember(B,'bob')));
 await assertSucceeds(getDocs(query(collection(B,'live_rooms',admissionRoomId,'seats'),where('uid','==','bob'))));
 await assertFails(getDocs(collection(B,'live_rooms',admissionRoomId,'seats')));
 await assertSucceeds(deleteDoc(ownFollowSeat));
 await assertSucceeds(deleteDoc(admissionMember(B,'bob')));
 console.log('PASS Party member follow proof: server mint, expiry, exact visit and epoch rotation');


 // A destination document is discoverable even when membership is denied.
 // Stage admission independently so failure/cancellation cannot release the source seat.
 const sourceRoom='switch-source', destinationRoom='switch-destination';
 const roomDoc=(room,db=B)=>doc(db,'live_rooms',room);
 const memberDoc=(room,db=B)=>doc(db,'live_rooms',room,'members','bob');
 const sourceSeat=doc(B,'live_rooms',sourceRoom,'seats','2');
 const destinationProof=doc(B,'live_rooms',destinationRoom,'access','bob');
 const oldVisit='source-visit', canceledVisit='canceled-destination', acceptedVisit='accepted-destination';
 const memberFor=sessionId=>({uid:'bob',name:'Bob',sessionId,voiceJoined:false,joinedAt:serverTimestamp()});
 await assertSucceeds(setDoc(roomDoc(sourceRoom,A),{ownerUid:'alice',name:'Original Party',closed:false,
  isPrivate:false,entranceMode:'free',locked:false}));
 await assertSucceeds(setDoc(roomDoc(destinationRoom,A),{ownerUid:'alice',name:'Protected Party',closed:false,
  isPrivate:true,hasPassword:true,entranceMode:'password',entryEpoch:epoch(6),locked:false}));
 await assertSucceeds(setDoc(doc(A,'live_rooms',destinationRoom,'secrets','password'),{passwordHash:freshPassword}));
 await assertSucceeds(setDoc(memberDoc(sourceRoom),memberFor(oldVisit)));
 await assertSucceeds(setDoc(sourceSeat,{uid:'bob',name:'Bob',micOn:false}));
 const sourceHeld=async()=>{
  assert.equal((await assertSucceeds(getDoc(memberDoc(sourceRoom)))).get('sessionId'),oldVisit);
  assert.equal((await assertSucceeds(getDoc(sourceSeat))).get('uid'),'bob');
 };
 assert((await assertSucceeds(getDoc(roomDoc(destinationRoom)))).exists());
 await assertFails(getDoc(memberDoc(destinationRoom)));
 await assertFails(setDoc(memberDoc(destinationRoom),memberFor(canceledVisit)));
 await assertFails(setDoc(destinationProof,{uid:'bob',passwordHash:oldPassword,entryEpoch:epoch(6)}));
 await sourceHeld();
 await assertSucceeds(setDoc(destinationProof,{uid:'bob',passwordHash:freshPassword,entryEpoch:epoch(6)}));
 await assertSucceeds(updateDoc(roomDoc(destinationRoom,A),{closed:true}));
 await assertFails(setDoc(memberDoc(destinationRoom),memberFor(canceledVisit)));
 await sourceHeld();
 await assertSucceeds(updateDoc(roomDoc(destinationRoom,A),{closed:false}));
 const discardDestination=sessionId=>runTransaction(B,async tx=>{
  const current=await tx.get(memberDoc(destinationRoom));
  if(current.get('sessionId')===sessionId)tx.delete(memberDoc(destinationRoom));
 });
 await assertSucceeds(setDoc(memberDoc(destinationRoom),memberFor(canceledVisit)));
 await assertSucceeds(discardDestination(canceledVisit));
 assert(!(await assertSucceeds(getDoc(memberDoc(destinationRoom)))).exists());
 await sourceHeld();
 await assertSucceeds(setDoc(memberDoc(destinationRoom),memberFor(acceptedVisit)));
 await assertSucceeds(discardDestination(canceledVisit));
 assert.equal((await assertSucceeds(getDoc(memberDoc(destinationRoom)))).get('sessionId'),acceptedVisit);
 await sourceHeld();
 const releaseSource=writeBatch(B);
 releaseSource.delete(sourceSeat);releaseSource.delete(memberDoc(sourceRoom));
 await assertSucceeds(releaseSource.commit());
 assert(!(await assertSucceeds(getDoc(sourceSeat))).exists());
 assert(!(await assertSucceeds(getDoc(memberDoc(sourceRoom)))).exists());
 assert.equal((await assertSucceeds(getDoc(memberDoc(destinationRoom)))).get('sessionId'),acceptedVisit);
 console.log('PASS Party switch: denied, closed and canceled targets preserve the original seat; accepted candidate survives stale cleanup');

 // Paid Party Data reads use the same immutable server events and cursor on each page.
 const paidPartyId=i=>'backend-gift-'+String(i).padStart(3,'0');
 const giftDay=Timestamp.fromMillis(1700000000000);
 const dayBefore=Timestamp.fromMillis(giftDay.toMillis()-1000);
 const paidGift=(i,actorUid='alice')=>({ giftId:paidPartyId(i),type:'gift',freeGift:false,
  giftValue:50,actorUid,targetUid:actorUid==='alice'?'bob':'alice',text:'Paid test gift',
  createdAt:i<205?giftDay:dayBefore });
 await assertFails(setDoc(channelDoc(A,'events',paidPartyId(0)),paidGift(0)));
 await env.withSecurityRulesDisabled(async context=>{
  const server=context.firestore(), batch=writeBatch(server);
  for(let i=0;i<207;i++)batch.set(channelDoc(server,'events',paidPartyId(i)),paidGift(i,i%2?'alice':'bob'));
  batch.set(channelDoc(server,'events','free-gift'),{...paidGift(300),freeGift:true,giftValue:0});
  batch.set(channelDoc(server,'events','other'),{...paidGift(301),type:'join'});
  await batch.commit();
 });
 const paidEvents=collection(B,'live_rooms',channel,'events');
 const paidFilter=[where('freeGift','==',false),where('type','==','gift'),orderBy('createdAt','desc')];
 const giftPage=await assertSucceeds(getDocsFromServer(query(paidEvents,...paidFilter,limit(200))));
 const giftNext=await assertSucceeds(getDocsFromServer(query(paidEvents,...paidFilter,startAfter(giftPage.docs.at(-1)),limit(200))));
 const giftRows=[...giftPage.docs,...giftNext.docs];
 assert.equal(giftPage.size,200);
 assert.equal(giftNext.size,7);
 assert.equal(new Set(giftRows.map(gift=>gift.id)).size,207);
 assert.equal(giftRows.filter(gift=>gift.get('createdAt').isEqual(giftDay)).length,205);
 assert.equal(new Set(giftRows.map(gift=>gift.get('actorUid'))).size,2);
 assert.equal(giftRows.filter(gift=>gift.get('targetUid')==='bob').reduce((sum,gift)=>sum+gift.get('giftValue'),0),5150);
 const giftFallback=await assertSucceeds(getDocsFromServer(query(paidEvents,where('freeGift','==',false),limit(500))));
 assert.deepEqual(new Set(giftFallback.docs.filter(gift=>gift.get('type')==='gift').map(gift=>gift.id)),
  new Set(giftRows.map(gift=>gift.id)));
 console.log('PASS Party Data: paid events are backend-only, date and fallback queries agree across cursor pages');
 // The busy room's numeric totals exceed the Android 5,000-document sender scan.
 const busyGiftCount=5003;
 await env.withSecurityRulesDisabled(async context=>{
  const server=context.firestore();
  for(let start=giftRows.length;start<busyGiftCount;start+=400){
   const batch=writeBatch(server);
   for(let i=start;i<Math.min(start+400,busyGiftCount);i++){
    batch.set(channelDoc(server,'events',paidPartyId(i)),paidGift(i,i%2?'alice':'bob'));
   }
   await batch.commit();
  }
  const extra=writeBatch(server);
  extra.set(channelDoc(server,'events','zero-value'),{...paidGift(7000),giftValue:0});
  extra.set(channelDoc(server,'events','excess-value'),{...paidGift(7001),giftValue:1000001});
  extra.set(channelDoc(server,'events','missing-date'),{...paidGift(7002),createdAt:null});
  await extra.commit();
 });
 const allDates=where('createdAt','>=',new Timestamp(-62135596800,0));
 const allDateEnd=where('createdAt','<=',new Timestamp(253402300799,999999999));
 const periodFilter=(dates,memberField)=>query(paidEvents,
  where('type','==','gift'),where('freeGift','==',false),
  ...dates,where('giftValue','>',0),where('giftValue','<=',1000000),
  ...(memberField?[where(memberField,'==','bob')]:[]),
  orderBy('createdAt','asc'),orderBy('giftValue','asc')
 );
 const verifyPeriod=async (dates,gifts,expectSent,expectReceived)=>{
  const roomTotals=getAggregateFromServer(periodFilter(dates),{gifts:count(),value:sum('giftValue')});
  const sentTotals=getAggregateFromServer(periodFilter(dates,'actorUid'),{value:sum('giftValue')});
  const receiveTotals=getAggregateFromServer(periodFilter(dates,'targetUid'),{value:sum('giftValue')});
  const [roomAggregate,sentAggregate,receiveAggregate]=await Promise.all([roomTotals,sentTotals,receiveTotals]);
  assert.deepEqual(roomAggregate.data(),{gifts,value:gifts*50});
  assert.equal(sentAggregate.data().value,expectSent);
  assert.equal(receiveAggregate.data().value,expectReceived);
 };
 await verifyPeriod([allDates,allDateEnd],busyGiftCount,125100,125050);
 await verifyPeriod([where('createdAt','>=',giftDay),where('createdAt','<',Timestamp.fromMillis(giftDay.toMillis()+86400000))],
  205,5150,5100);
 console.log('PASS Party Data: >5,000 paid events retain exact server lifetime/daily and member aggregate totals');


 const album=db=>collection(db,'king_profile_galleries','alice','profile_slots');
 const galleryPhoto=(slot,visibility,tag)=>({
  ref:doc(album(A),String(slot)),data:{
   photoId:tag+'51db28c-5c4e-49d4-89fb-c466133ea989',visibility,
   jpeg:Bytes.fromUint8Array(new Uint8Array([0xff,0xd8,0xff,0xd9])),updatedAt:serverTimestamp()
  }
 });
 const firstPhoto=galleryPhoto(0,'private','e');
 const secondPhoto=galleryPhoto(1,'public','a');
 const thirdPhoto=galleryPhoto(9,'private','b');
 await assertSucceeds(setDoc(firstPhoto.ref,firstPhoto.data));
 await assertSucceeds(setDoc(secondPhoto.ref,secondPhoto.data));
 await assertFails(setDoc(thirdPhoto.ref,thirdPhoto.data));
 await assertFails(setDoc(doc(album(B),'2'),secondPhoto.data));
 await assertFails(setDoc(doc(album(A),'2'),{...secondPhoto.data,jpeg:Bytes.fromUint8Array(new Uint8Array(200001))}));
 await assertFails(getDoc(doc(album(B),'0')));
 await assertFails(getDocs(album(B)));
 const publicGallery=query(album(B),where('visibility','==','public'));
 assert.deepEqual((await assertSucceeds(getDocs(publicGallery))).docs.map(d=>d.id),['1']);
 assert.equal((await assertSucceeds(getDocs(album(secondPhone)))).size,2);
 const reorder=writeBatch(A);
 reorder.set(firstPhoto.ref,secondPhoto.data);
 reorder.set(secondPhoto.ref,firstPhoto.data);
 await assertSucceeds(reorder.commit());
 assert.deepEqual((await assertSucceeds(getDocs(publicGallery))).docs.map(d=>d.id),['0']);
 await assertSucceeds(updateDoc(firstPhoto.ref,{visibility:'private',updatedAt:serverTimestamp()}));
 assert.equal((await assertSucceeds(getDocs(publicGallery))).size,0);
 await assertFails(getDoc(doc(album(B),'0')));
 console.log('PASS profile gallery: 9 bounded slots, account sync, atomic reorder and private image visibility');
 console.log('PASS Home realtime room listener, 8-room category paging, 24-room Popular paging, legacy pagination, distinct wallet fields, cross-account live photo and atomic profile-write rejection');
}finally{await env.cleanup();}
