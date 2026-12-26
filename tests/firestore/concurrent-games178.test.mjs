// Real Firestore-emulator transactions (not mocked maps, not physical devices).
// Run from repository root using firebase emulators:exec --only firestore.
import assert from 'node:assert/strict';
import fs from 'node:fs';
import {createRequire} from 'node:module';
import {initializeTestEnvironment,assertFails,assertSucceeds} from '@firebase/rules-unit-testing';
import {doc,getDocFromServer,updateDoc} from 'firebase/firestore';
const require=createRequire(new URL('../../functions/package.json',import.meta.url));
const {initializeApp,deleteApp}=require('firebase-admin/app');
const {getFirestore,FieldValue}=require('firebase-admin/firestore');
const {createPartyRandom}=require('./party-random165');
const {createCarromParty}=require('./carrom-party-service162');
const {createBingo,wins}=require('./bingo171');
const {createSocial}=require('./party-social172');
if(process.env.FIRESTORE_EMULATOR_HOST!=='127.0.0.1:8080'&&process.env.FIRESTORE_EMULATOR_HOST!=='localhost:8080')throw Error('Local Firestore emulator required; refusing live database');
const projectId='demo-kingplus';
const env=await initializeTestEnvironment({projectId,firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const admin=initializeApp({projectId},'game-concurrency178'),db=getFirestore(admin);
const clients=Object.fromEntries(['alice','bob','cara','dan','eve'].map(uid=>[uid,env.authenticatedContext(uid).firestore()]));
class HttpsError extends Error{constructor(code,message){super(message);this.code=code;}}
let now=100000;
const opts={db,HttpsError,requireAuth:r=>{if(!r.auth)throw new HttpsError('unauthenticated','Sign in');return r.auth.uid;},stamp:()=>FieldValue.serverTimestamp(),rng:(a,b)=>a,clock:()=>now};
const random=createPartyRandom(opts),social=createSocial(opts),bingo=createBingo(opts),carrom=createCarromParty(opts);
const ids=['alice','bob'];
const roomPath=id=>'live_rooms/'+id;
const current=id=>db.doc(roomPath(id)+'/game_state/current');
const state=async id=>(await current(id).get()).data();
const invoke=(handler,id,uid,fields)=>handler({auth:{uid},data:{roomId:id,...fields}});
async function seed(id,roster=ids){const path=roomPath(id),batch=db.batch();batch.set(db.doc(path),{ownerUid:'alice',entranceMode:'free',isPrivate:false,closed:false});for(const uid of roster){batch.set(db.doc(path+'/members/'+uid),{uid,name:uid});batch.set(db.doc(path+'/game_ready/'+uid),{uid,ready:true});}await batch.commit();}
async function start(id,type,extra={}){await seed(id);await current(id).set({actorUid:'alice',actorName:'Alice',type,roundId:1,status:'active',participantUids:ids,trustedRandom165:true,prompt:'',result:'',...extra});}
const call=(id,uid,type,fields)=>invoke(random,id,uid,{type,roundId:1,...fields});
async function observed(id){const path=roomPath(id)+'/game_state/current';const [a,b]=await Promise.all(ids.map(uid=>getDocFromServer(doc(clients[uid],path))));assert.deepEqual(a.data(),b.data());return a.data();}
try{
 await env.clearFirestore();
 for(const [type,a,b] of [['dice','',''],['wheel','',''],['slot','',''],['zoo','🦁 Lion','🐼 Panda'],['coin','Heads','Tails'],['number','1','30'],['highlow','High','Low'],['rps','Rock','Scissors'],['treasure','Chest 1','Chest 2']]){
  const id='concurrent-'+type;await start(id,type,{series174:true,seriesStage174:1,seriesLocked174:[]});
  await assert.rejects(call(id,'eve',type,{stage:1,choice:a}));
  for(let stage=1;stage<=5;stage++){
   const args={stage,choice:a};
   if(stage<5){await call(id,'alice',type,args);await assert.rejects(call(id,'alice',type,{stage:stage+1,choice:a}),/future match round/);}
   if(type==='treasure'&&stage<5){
    const reconnect=env.authenticatedContext('alice').firestore();
    const snapshot=(await getDocFromServer(doc(reconnect,roomPath(id)+'/game_state/current'))).data();
    assert.deepEqual(snapshot.seriesLocked174,['alice']);
    assert.equal(snapshot.seriesStage174,stage);
    assert.equal((snapshot.seriesResults176||[]).length,stage-1);
    assert.equal((await call(id,'alice',type,{stage,choice:'Chest 3'})).duplicate,true);
    if(stage===1)assert.equal(JSON.stringify(snapshot).includes('Chest 1'),false);
    await assertFails(getDocFromServer(doc(reconnect,roomPath(id)+'/game_server_boards/series174')));
   }
   // Same account retry and other account race: exactly two committed moves per round.
   await Promise.all([call(id,'alice',type,args),call(id,'alice',type,args),call(id,'bob',type,{stage,choice:b})]);
   const s=await observed(id);assert.equal(s.seriesResults176.length,stage);assert.equal(s.seriesResults176.at(-1).players.length,2);assert.equal(s.status,stage===5?'closed':'active');
  }
  if(type==='treasure'){
   const finalState=await observed(id);
   for(const round of finalState.seriesResults176){
    assert.equal(round.detail,'Chest 1');
    assert.equal(round.players.find(p=>p.name==='alice').point,1);
    assert.equal(round.players.find(p=>p.name==='bob').point,0);
   }
   assert.match(finalState.result,/alice: 5/);
   assert.match(finalState.result,/bob: 0/);
   console.log('Hunt: independent rejoin, locked choices and 5 synchronized reveals PASS');
  }
  const board=(await db.doc(roomPath(id)+'/game_server_boards/series174').get()).data();assert.equal(board.history.length,5);assert.ok(board.totals.every(t=>t.points<=5));
  await assertFails(getDocFromServer(doc(clients.bob,roomPath(id)+'/game_server_boards/series174')));
  await assertFails(updateDoc(doc(clients.alice,roomPath(id)+'/game_state/current'),{result:'Forged'}));
 }
 await start('concurrent-ttt','ttt',{board:'.........',xUid:'alice',oUid:'bob',turnUid:'alice'});
 for(const [uid,index] of [['alice',0],['bob',3],['alice',1],['bob',4],['alice',2]]){const s=await state('concurrent-ttt'),choice=`cell:${index}:${s.board}`;await Promise.all([call('concurrent-ttt',uid,'ttt',{choice}),call('concurrent-ttt',uid,'ttt',{choice})]);}
 assert.match((await observed('concurrent-ttt')).result,/alice wins/);
 await start('concurrent-domino','domino');
 const [a,b]=await Promise.all(ids.map(uid=>call('concurrent-domino',uid,'domino',{choice:'view'})));assert.equal(a.hand.length,7);assert.equal(b.hand.length,7);assert.ok(!a.hand.some(t=>b.hand.includes(t)));
 let step=0;while((await state('concurrent-domino')).status==='active'&&step++<150){const board=(await db.doc(roomPath('concurrent-domino')+'/game_server_boards/domino').get()).data(),uid=board.roster[board.turn];const v=await call('concurrent-domino',uid,'domino',{choice:'view'});const l=v.hand.find(t=>v.left<0||t.includes(String(v.left))),r=v.hand.find(t=>v.right<0||t.includes(String(v.right)));const choice=l?'play:'+l+':L':r?'play:'+r+':R':v.canDraw?'draw':'pass';await Promise.all([call('concurrent-domino',uid,'domino',{choice,revision:v.revision}),call('concurrent-domino',uid,'domino',{choice,revision:v.revision})]);}
 assert.equal((await observed('concurrent-domino')).status,'closed');
 await start('concurrent-memory','memory');
 await Promise.all(ids.map(async uid=>{let v=await call('concurrent-memory',uid,'memory',{choice:'view'});const board=(await db.doc(roomPath('concurrent-memory')+'/game_private_choices/'+uid).get()).data();for(const letter of 'ABCD'){for(let i=0;i<8;i++)if(board.layout[i]===letter)v=await call('concurrent-memory',uid,'memory',{choice:'card:'+i,revision:v.revision});}assert.equal(v.complete,true);assert.equal(v.attempts,4);}));assert.equal((await observed('concurrent-memory')).status,'closed');
 for(const type of ['reaction','sheep']){const id='concurrent-'+type;await start(id,type);await Promise.all(ids.map(uid=>call(id,uid,type,{choice:'start'})));now+=type==='reaction'?1700:8100;await Promise.all(ids.map(uid=>call(id,uid,type,{choice:type==='reaction'?'tap':'finish',revision:0})));assert.equal((await observed(id)).status,'closed');}
 for(const type of ['spy','werewolf','draw']){const id='concurrent-'+type,roster=type==='werewolf'?['alice','bob','cara','dan']:type==='spy'?['alice','bob','cara']:ids;await seed(id,roster);const {roundId}=await invoke(social,id,'alice',{type,roundId:0,action:'start'});const request=(uid,fields)=>invoke(social,id,uid,{type,roundId,...fields});const views=await Promise.all(roster.map(uid=>request(uid,{action:'view'})));assert.ok(views.every(v=>v.role));await assertFails(getDocFromServer(doc(clients.bob,roomPath(id)+'/game_server_boards/social172')));if(type==='draw'){const drawer=views[0];assert.equal(views[1].secret,'');await Promise.all([request('bob',{action:'guess',choice:drawer.secret,revision:0}),request('bob',{action:'guess',choice:drawer.secret,revision:0})]);}else{await Promise.all(roster.map((uid,i)=>request(uid,{action:'vote',choice:roster[(i+1)%roster.length]})));}assert.equal((await observed(id)).status,'closed');}
 // Exercise the actual Android Night/Day variant as well as the legacy vote mode.
 const nightId='concurrent-wolf-night',nightRoster=['alice','bob','cara','dan'];await seed(nightId,nightRoster);
 const nightStart=await invoke(social,nightId,'alice',{type:'werewolf',roundId:0,action:'start',night174:true});
 const nightCall=(uid,fields)=>invoke(social,nightId,uid,{type:'werewolf',roundId:nightStart.roundId,...fields});
 const nightRoles=await Promise.all(nightRoster.map(uid=>nightCall(uid,{action:'view'})));
 assert.deepEqual(nightRoles.map(v=>v.role),['Werewolf','Seer','Doctor','Villager']);
 await assert.rejects(nightCall('alice',{action:'vote',choice:'dan',revision:1}),/Invalid phase revision/);
 await assert.rejects(nightCall('dan',{action:'vote',choice:'alice',revision:0}));
 await Promise.all([nightCall('alice',{action:'vote',choice:'dan',revision:0}),nightCall('alice',{action:'vote',choice:'dan',revision:0}),nightCall('bob',{action:'vote',choice:'alice',revision:0}),nightCall('cara',{action:'vote',choice:'dan',revision:0})]);
 const nightState=await observed(nightId);assert.equal(nightState.wolfRevision174,1);assert.equal(nightState.wolfAlive174.length,4);
 assert.match((await nightCall('bob',{action:'view'})).secret,/alice is Werewolf/);assert.equal((await nightCall('dan',{action:'view'})).secret,'');
 await Promise.all(nightRoster.map(uid=>nightCall(uid,{action:'vote',choice:uid==='alice'?'bob':'alice',revision:1})));
 assert.match((await observed(nightId)).result,/Village wins/);assert.equal((await nightCall('dan',{action:'vote',choice:'alice',revision:1})).finished,true);
 await assertFails(getDocFromServer(doc(clients.bob,roomPath(nightId)+'/game_server_boards/social172')));
 await seed('concurrent-bingo');const id='concurrent-bingo',br=(uid,fields)=>invoke(bingo,id,uid,fields);const {roundId}=await br('alice',{action:'new',roundId:0});await Promise.all(ids.map(uid=>br(uid,{action:'join',roundId})));await br('alice',{action:'start',roundId});await br('bob',{action:'join',roundId});await assert.rejects(br('alice',{action:'draw',roundId,callCount:2}),/Invalid call revision/);const bingoRef=db.doc(roomPath(id)+'/live_bingo171/current'),cardRef=bingoRef.collection('cards').doc('alice');const numbers=(await cardRef.get()).data().numbers;
 let s=(await bingoRef.get()).data();while(!wins(numbers,s.called)){const n=s.called.length;await Promise.all([br('alice',{action:'draw',roundId,callCount:n}),br('alice',{action:'draw',roundId,callCount:n})]);s=(await bingoRef.get()).data();assert.equal(s.called.length,n+1);assert.ok(s.called.length<=76);}await br('alice',{action:'claim',roundId});assert.equal((await bingoRef.get()).data().winner,'alice');
 await seed('concurrent-carrom');const c=(uid,fields)=>invoke(carrom,'concurrent-carrom',uid,fields);await c('alice',{action:'join',rules:'tournament175'});await c('bob',{action:'join'});const cr=db.doc(roomPath('concurrent-carrom')+'/carrom162/current'),before=(await cr.get()).data();const shot={action:'shoot',revision:before.revision,position:.5,x:.5,y:.5,power:.9};const attempts=await Promise.allSettled([c('alice',shot),c('alice',shot)]);assert.equal(attempts.filter(x=>x.status==='fulfilled').length,1);const after=(await cr.get()).data();assert.equal(after.revision,before.revision+1);assert.ok(after.lastShot.frames.length>2);await c('bob',{action:'join'});assert.deepEqual((await cr.get()).data(),after);
 // Seed a completed competitive board through admin only, then race both votes.
 await cr.update({'game.finished':true,'game.winner':0,'series175.history':[{board:1,winner:0,award:1,queen:0}],'series175.totals':[1,0]});
 const ended=(await cr.get()).data();await Promise.all(ids.map(uid=>c(uid,{action:'rematch',revision:ended.revision})));
 const rematched=(await cr.get()).data();assert.equal(rematched.revision,ended.revision+2);assert.equal(rematched.game.finished,false);assert.equal(rematched.series175.board,2);assert.deepEqual(rematched.votes,[]);
 console.log('PASS 19 Party game services: real Firestore transactions, duplicate calls and synchronized reads. Ludo uses its separate existing rules suite. Not Android/device certification.');
}finally{await deleteApp(admin);await env.cleanup();}
