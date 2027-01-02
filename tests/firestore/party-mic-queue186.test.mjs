import fs from 'node:fs';
import {initializeTestEnvironment,assertSucceeds,assertFails} from '@firebase/rules-unit-testing';
import {doc,setDoc,updateDoc,getDoc,deleteDoc,runTransaction,serverTimestamp} from 'firebase/firestore';
const env=await initializeTestEnvironment({projectId:'demo-kingplus',firestore:{host:'127.0.0.1',port:8080,rules:fs.readFileSync('firestore.rules','utf8')}});
const H=env.authenticatedContext('host').firestore(),A=env.authenticatedContext('alice').firestore(),B=env.authenticatedContext('bob').firestore();
const root='live_rooms/mic-queue-186';
const room=db=>doc(db,root),member=(db,uid)=>doc(db,root,'members',uid),req=(db,uid)=>doc(db,root,'seat_requests',uid),seat=(db,id)=>doc(db,root,'seats',String(id));
const request=(sessionId,seatNo=2)=>({uid:'alice',name:'Alice',sessionId,seatNo,createdAt:serverTimestamp()});
try{
 await env.clearFirestore();
 await assertSucceeds(setDoc(room(H),{ownerUid:'host',name:'Party',maxSeats:8,locked:false,muteAll:false,entranceMode:'free',isPrivate:false,closed:false}));
 await assertSucceeds(setDoc(member(H,'host'),{uid:'host',name:'Host'}));
 await assertSucceeds(setDoc(member(A,'alice'),{uid:'alice',name:'Alice',sessionId:'visit-one',joinedAt:serverTimestamp()}));
 await assertSucceeds(getDoc(req(A,'alice'))); // missing document is readable by requester
 await assertFails(getDoc(req(B,'alice')));
 await assertFails(setDoc(req(A,'alice'),request('wrong')));
 await assertFails(setDoc(req(A,'alice'),request('visit-one',9)));
 await assertSucceeds(runTransaction(A,async tx=>{const prior=await tx.get(req(A,'alice'));if(prior.exists())throw Error('unexpected request');tx.set(req(A,'alice'),request('visit-one'));}));
 await assertFails(setDoc(req(A,'alice'),request('visit-one',3)));
 await assertSucceeds(getDoc(req(H,'alice')));
 await assertSucceeds(updateDoc(member(A,'alice'),{sessionId:'visit-two',joinedAt:serverTimestamp()}));
 await assertFails(setDoc(req(A,'alice'),request('visit-one')));
 await assertSucceeds(setDoc(req(A,'alice'),request('visit-two',4)));
 if((await getDoc(req(H,'alice'))).get('seatNo')!==4)throw Error('new visit did not replace stale request');
 await assertSucceeds(setDoc(seat(A,2),{uid:'alice',name:'Alice',micOn:false}));
 await assertSucceeds(updateDoc(seat(A,2),{micOn:true}));
 await assertSucceeds(deleteDoc(member(A,'alice')));
 await assertSucceeds(updateDoc(seat(A,2),{micOn:false}));
 await assertFails(updateDoc(seat(A,2),{micOn:true}));
 await assertSucceeds(updateDoc(room(H),{closed:true}));
 await assertFails(setDoc(req(A,'alice'),request('visit-two')));
 console.log('PASS mic queue visit replacement, missing request reads, mic membership and closed rooms');
}finally{await env.cleanup()}
