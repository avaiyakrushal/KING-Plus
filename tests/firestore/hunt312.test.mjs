// Shared Hunt integration using a real Firestore emulator, never the live project.
import assert from 'node:assert/strict';
import {createRequire} from 'node:module';
const require=createRequire(new URL('../../functions/package.json',import.meta.url));
const {initializeApp,deleteApp}=require('firebase-admin/app');
const {getFirestore}=require('firebase-admin/firestore');
const {create}=require('./hunt258');
if(!/^(localhost|127\.0\.0\.1):8080$/.test(process.env.FIRESTORE_EMULATOR_HOST||''))throw new Error('Local emulator required');
const app=initializeApp({projectId:'demo-kingplus'},'hunt312');
const db=getFirestore(app);
class HttpsError extends Error{constructor(code,message){super(message);this.code=code;}}
const round=70000000,period=27000;
let now=round*period;
const {call,sweep}=create({db,HttpsError,clock:()=>now,draw:()=>4,requireAuth:r=>r.auth.uid,assertActiveUser:async()=>{}});
const invoke=(uid,extra={})=>call({auth:{uid,token:{}},data:{roomId:'hunt312-'+uid,action:'view',history:true,...extra}});
try {
 const batch=db.batch();
 for(const uid of ['alice','bob']){
  batch.set(db.doc('live_rooms/hunt312-'+uid),{closed:false});
  batch.set(db.doc('live_rooms/hunt312-'+uid+'/members/'+uid),{uid,name:uid});
 }
 for(let i=1;i<=75;i++){
  const id=round-i;
  batch.set(db.doc('hunt258History/'+String(id).padStart(12,'0')),{round:id,winner:i%8,winners:0,participants:0,refund:true,podium:[]});
 }
 const older=Math.floor((round-80)*period/30000)-1;
 batch.set(db.doc('huntDraws253/'+older),{winner:2});
 await batch.commit();
 const initial=await Promise.all([invoke('alice'),invoke('bob')]);
 assert.equal(initial[0].round,initial[1].round);
 assert.equal(initial[0].deadline,initial[1].deadline);
 const picks=await Promise.all(['alice','bob'].map(uid=>invoke(uid,{action:'pick',history:false,round,animal:4,stake:10,expected:0})));
 assert.ok(picks.every(r=>r.score===990));
 now=round*period+20000;
 const spin=await Promise.all([invoke('alice'),invoke('bob')]);
 assert.ok(spin.every(r=>r.stop===4&&!r.open));
 now=(round+1)*period;
 await Promise.all([sweep(),invoke('alice'),invoke('bob')]);
 const [a,b]=await Promise.all([invoke('alice'),invoke('bob')]);
 assert.equal(a.history[0].winner,4);
 assert.equal(a.history[0].winners,2);
 assert.equal(a.history[0].myAward,9);
 assert.deepEqual(a.history[0].podium,b.history[0].podium);
 assert.equal(a.myRank,1);assert.equal(b.myRank,2);
 assert.equal(a.history.length,50);assert.equal(a.historyHasMore,true);
 const cursor=a.history.at(-1).endedAt;
 const olderPage=await invoke('alice',{historyBefore:cursor});
 assert.equal(olderPage.historyBefore,cursor);
 assert.equal(olderPage.history.length,27);
 assert.equal(olderPage.historyHasMore,false);
 assert.ok(olderPage.history.every(r=>r.endedAt<cursor));
 assert.equal(new Set([...a.history,...olderPage.history].map(r=>String(r.legacy)+r.round)).size,77);
 assert.ok(olderPage.history.at(-1).legacy);
 assert.equal((await db.collection('wallets').get()).size,0);
 console.log('Hunt312 Firestore: concurrent shared picks, exact reveal, settled rank, 77 paged rounds and no wallet writes PASS');
}finally{await deleteApp(app);}
