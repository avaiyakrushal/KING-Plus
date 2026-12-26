'use strict';
const {randomInt}=require('node:crypto');
const wolf=require('./werewolf174');
const {hasMemberFollowGrant}=require('./room-follow-admission');
const minimum={werewolf:4,spy:3,draw:2};
const words={spy:['Airport','Beach','Hospital','School','Cinema','Hotel','Market','Train Station','Restaurant','Zoo','Office','Temple'],draw:['TIGER','CROWN','DIAMOND','ROCKET','HEART','CASTLE','FLOWER','MOON','PHONE','LUDO','LION','STAR']};
const own=(o,k)=>Object.prototype.hasOwnProperty.call(o,k);
function initialize(type,roster,drawer,roundId,rng=randomInt){if(!own(minimum,type)||roster.length<minimum[type]||roster.length>40||new Set(roster).size!==roster.length||!roster.includes(drawer))throw Error('Not enough eligible Ready players');return {type,roundId,roster:[...roster],target:type==='draw'?drawer:roster[rng(0,roster.length)],word:type==='werewolf'?'':words[type][rng(0,words[type].length)],votes:[],guesses:[],finished:false};}
function view(b,uid){if(b.night174)return wolf.view(b,uid);if(!b.roster.includes(uid))throw Error('Spectator');const special=b.target===uid;return {role:b.type==='draw'?(special?'Drawer':'Guesser'):b.type==='werewolf'?(special?'Werewolf':'Villager'):(special?'Spy':'Player'),secret:b.type==='draw'?(special?b.word:''):b.type==='spy'&&!special?b.word:'',voted:b.votes.some(v=>v.uid===uid),attempts:b.guesses.filter(g=>g.uid===uid).length,finished:b.finished};}
function step(b,uid,action,choice,revision){if(!b.roster.includes(uid)||b.finished)throw Error('Round closed or spectator');const n=structuredClone(b);if(b.type==='draw'){
 if(action!=='guess'||uid===b.target||typeof choice!=='string'||!choice.trim()||choice.length>80)throw Error('Invalid guess');const count=b.guesses.filter(g=>g.uid===uid).length;if(!Number.isSafeInteger(revision)||revision<0||revision>count)throw Error('Invalid guess revision');if(revision<count)return b;if(count>=3)throw Error('Three guesses used');const correct=choice.trim().toLocaleLowerCase('en-US')===b.word.toLocaleLowerCase('en-US');n.guesses.push({uid,correct});if(correct){n.finished=true;n.winner=uid;}else if(n.guesses.length===(n.roster.length-1)*3){n.finished=true;n.winner='';}
 }else{if(action!=='vote'||!b.roster.includes(choice)||choice===uid)throw Error('Invalid vote');if(b.votes.some(v=>v.uid===uid))return b;n.votes.push({uid,choice});if(n.votes.length===n.roster.length){const counts=new Map();for(const v of n.votes)counts.set(v.choice,(counts.get(v.choice)||0)+1);const best=Math.max(...counts.values()),top=[...counts].filter(([,v])=>v===best).map(([k])=>k);n.finished=true;n.picked=top.length===1?top[0]:'';}}
 return n;}
function outcome(b,names){const name=p=>String(names.get(p)||'Player').slice(0,80);if(b.type==='draw')return (`Word: ${b.word}\n${b.winner?'🏆 '+name(b.winner)+' guessed correctly':'No correct guesses'}`).slice(0,300);const role=b.type==='spy'?'Spy':'Werewolf';return (`${!b.picked?'Vote tied':b.picked===b.target?(b.type==='spy'?'🏆 Players found the Spy':'🏆 Village wins'):role+' escaped'}\n${role}: ${name(b.target)}`).slice(0,300);}
function createSocial({db,HttpsError,requireAuth,stamp,rng=randomInt,clock=Date.now}){return async request=>{
 const uid=requireAuth(request),d=request.data||{},id=d.roomId,action=d.action;
 if(typeof id!=='string'||!id||id.length>180||id.includes('/')||!own(minimum,d.type)||!['start','view','vote','guess'].includes(action)||!Number.isSafeInteger(d.roundId)||d.roundId<0)throw new HttpsError('invalid-argument','Invalid social game request');
 const room=db.collection('live_rooms').doc(id),ref=room.collection('game_state').doc('current'),privateRef=room.collection('game_server_boards').doc('social172');
 return db.runTransaction(async tx=>{const [r,ss,ps]=await Promise.all([tx.get(room),tx.get(ref),tx.get(privateRef)]),s=ss.data(),b=ps.data();const fail=msg=>{throw new HttpsError('failed-precondition',msg);};if(!r.exists||r.get('closed')===true)fail('Party closed');const host=r.get('ownerUid'),mode=r.get('entranceMode')||'legacy';
 async function allowed(p){const [m,ban,rb,role]=await Promise.all([tx.get(room.collection('members').doc(p)),tx.get(db.collection('bans').doc(p)),tx.get(room.collection('room_bans').doc(p)),tx.get(room.collection('roles').doc(p))]);if(m.get('uid')!==p||ban.get('active')===true||rb.get('active')===true)return false;if(p===host||role.get('role')==='cohost')return true;if(['free','legacy'].includes(mode)&&r.get('isPrivate')!==true)return true;if(['legacy','password','invite'].includes(mode)){const a=await tx.get(room.collection('access').doc(p)),epoch=r.get('entryEpoch')||'';return a.exists&&(!epoch||a.get('entryEpoch')===epoch);}if(mode==='member_follow')return hasMemberFollowGrant(r,m,await tx.get(room.collection('follow_admissions').doc(p)),role,p);if(mode==='family'){const f=r.get('familyCode');return typeof f==='string'&&f.length>0&&!f.includes('/')&&(await tx.get(db.collection('families').doc(f).collection('members').doc(p))).exists;}if(mode==='follow'){const [a,c]=await Promise.all([tx.get(db.collection('follows').doc(p+'__'+host)),tx.get(db.collection('follows').doc(host+'__'+p))]);return(a.get('followerUid')===p&&a.get('targetUid')===host)||(c.get('followerUid')===host&&c.get('targetUid')===p);}return false;}
 if(!await allowed(uid))throw new HttpsError('permission-denied','Join the Party first');
 if(action==='start'){
  const role=await tx.get(room.collection('roles').doc(uid));if(uid!==host&&role.get('role')!=='cohost')throw new HttpsError('permission-denied','Host or cohost only');
  if((s?.roundId||0)!==d.roundId||s&&s.status!=='closed')fail('Round changed or active');
  const ready=await tx.get(room.collection('game_ready').where('ready','==',true).limit(51));if(ready.docs.length>50)fail('Too many Ready players');
  const roster=(await Promise.all(ready.docs.map(async x=>x.id===x.get('uid')&&await allowed(x.id)?x.id:null))).filter(Boolean).sort();
  const roundId=Math.max(clock(),d.roundId+1);let next;try{next=initialize(d.type,roster,uid,roundId,rng);}catch(e){fail(e.message);}
  if(d.type==='werewolf'&&d.night174===true)next=wolf.initial(next,rng);
  const m=await tx.get(room.collection('members').doc(uid)),name=String(m.get('name')||'Player').slice(0,80);
  const state={actorUid:uid,actorName:name,type:d.type,status:'active',roundId,result:'',participantUids:roster,trustedSocial172:true,socialCount172:0,prompt:d.type==='draw'?'Draw & Guess • three guesses per player':d.type==='werewolf'?'Discuss and vote • one vote per player':'Secret location • discuss and vote',updatedAt:stamp()};if(d.type==='draw')Object.assign(state,{drawerUid:uid,drawerName:name,sketch:''});
  if(next.night174)Object.assign(state,wolf.publicState(next));
  tx.set(privateRef,next);tx.set(ref,state);return {ok:true,roundId};
 }
 if(!s||!b||s.trustedSocial172!==true||s.roundId!==d.roundId||b.roundId!==s.roundId||s.type!==d.type||b.type!==s.type||JSON.stringify(s.participantUids)!==JSON.stringify(b.roster))fail('Round changed');
 if(!b.roster.includes(uid))throw new HttpsError('permission-denied','Spectator');
 // A committed final move may lose its network response. Replay is read-only,
 // and may recover only the finished round's own private view, never a new move.
 if(s.status!=='active'){
  if(b.finished&&s.status==='closed'&&s.cancelled!==true){
   if(action==='view')return view(b,uid);
   if(action==='guess'&&b.type==='draw'&&uid!==b.target&&Number.isSafeInteger(d.revision)&&d.revision>=0&&d.revision<b.guesses.filter(g=>g.uid===uid).length)return view(b,uid);
   if(action==='vote'&&b.type!=='draw'&&b.roster.includes(d.choice)){
    if(b.night174&&Number.isSafeInteger(d.revision)&&d.revision>=0&&d.revision<b.revision)return view(b,uid);
    if(!b.night174&&b.votes.some(v=>v.uid===uid))return view(b,uid);
   }
  }
  fail('Round closed');
 }
 if(action==='view')return view(b,uid);
 if(!(await Promise.all(b.roster.map(allowed))).every(Boolean))fail('A player left; cancel the round');
 let next;try{if(b.night174){if(action!=='vote'||!Number.isSafeInteger(d.revision))throw Error('Invalid phase action');const names=new Map(await Promise.all(b.roster.map(async p=>[p,(await tx.get(room.collection('members').doc(p))).get('name')])));next=wolf.step(b,uid,d.choice,d.revision,names);}else next=step(b,uid,action,d.choice,d.revision);}catch(e){fail(e.message);}if(next===b)return view(b,uid);
 let result='';if(next.finished){const names=new Map(await Promise.all(b.roster.map(async p=>[p,(await tx.get(room.collection('members').doc(p))).get('name')])));result=next.night174?(next.winner==='Draw'?'Draw • cycle limit':'🏆 '+next.winner+' wins')+'\nWerewolf: '+String(names.get(next.target)||'Player').slice(0,80):outcome(next,names);}
 tx.set(privateRef,next);tx.set(ref,{...s,socialCount172:next.type==='draw'?next.guesses.length:next.votes.length,...(next.night174?wolf.publicState(next):{}),updatedAt:stamp(),...(next.finished?{status:'closed',result}:{})});return view(next,uid);
 });};}
module.exports={initialize,view,step,outcome,createSocial};
