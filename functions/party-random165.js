'use strict';
const {randomInt}=require('node:crypto');
const {hasMemberFollowGrant}=require('./room-follow-admission');
const memory=require('./party-memory168');
const domino=require('./party-domino169');
const timed=require('./party-timed170');
const series=require('./party-series174');
const games=new Set(['dice','wheel','slot','zoo','coin','number','highlow','rps','treasure','memory','domino','ttt','reaction','sheep']);
function roll(type,choice,rng=randomInt){
 if(type==='dice'){const n=rng(1,7);return {move:`Rolled ${n}`,score:n};}
 if(type==='wheel'){const n=rng(1,101);return {move:`Spin ${n}`,score:n};}
 if(type==='slot'){const a=rng(0,10),b=rng(0,10),c=rng(0,10);return {move:`Spin ${a}-${b}-${c}`,score:a+b+c+(a===b&&b===c?50:a===b||b===c||a===c?20:0)};}
 if(type==='zoo'&&['🦁 Lion','🐯 Tiger','🐼 Panda'].includes(choice)){const n=rng(25,101);return {move:`${choice} power ${n}`,score:n};}
 if(type==='coin'&&['Heads','Tails'].includes(choice))return {move:choice,score:choice==='Heads'?1:0};
 if(type==='highlow'&&['High','Low'].includes(choice))return {move:choice,score:choice==='High'?1:0};
 if(type==='number'&&typeof choice==='string'&&/^(?:[1-9]|[12][0-9]|30)$/.test(choice))return {move:choice,score:Number(choice)};
 if(type==='rps'&&['Rock','Paper','Scissors'].includes(choice))return {move:choice,score:0};
 if(type==='treasure'&&['Chest 1','Chest 2','Chest 3'].includes(choice))return {move:choice,score:0};
 throw Error('Invalid game or choice');
}
function outcome(type,moves,rng=randomInt){
 if(type==='memory'){const best=Math.min(...moves.map(m=>m.score));return (`🧠 Fewest attempts: ${best}\n🏆 ${moves.filter(m=>m.score===best).map(m=>m.name).join(', ')}`).slice(0,300);}
 if(type==='rps'){const values=new Set(moves.map(m=>m.move));if(values.size!==2)return '🤝 Rock–Paper–Scissors draw';const win=values.has('Rock')&&values.has('Scissors')?'Rock':values.has('Scissors')&&values.has('Paper')?'Scissors':'Paper';const lose=[...values].find(v=>v!==win);return (`🏆 ${win} beats ${lose}\n${moves.filter(m=>m.move===win).map(m=>m.name).join(', ')}`).slice(0,300);}
 if(type==='treasure'){const chest=rng(1,4),names=moves.filter(m=>m.move==='Chest '+chest).map(m=>m.name);return (`💎 Treasure Hunt • Chest ${chest}\n${names.length?'🎉 Found by: '+names.join(', '):'No one found the treasure this round.'}\nNo diamonds or VIP rewards were granted.`).slice(0,300);}

 if(type==='coin'||type==='highlow'){const draw=type==='coin'?rng(0,2):rng(1,101);const win=type==='coin'?(draw===1?'Heads':'Tails'):(draw>=51?'High':'Low');const names=moves.filter(x=>x.move===win).map(x=>x.name);return (`${type==='coin'?'Coin: '+win:'Card: '+draw+' • '+win}\n${names.length?'🏆 '+names.join(', '):'No correct picks'}`).slice(0,300);}
 if(type==='number'){const target=rng(1,31),best=Math.min(...moves.map(x=>Math.abs(x.score-target)));return (`Winning number: ${target}\n🏆 ${moves.filter(x=>Math.abs(x.score-target)===best).map(x=>x.name+' ('+x.score+')').join(', ')}`).slice(0,300);}
 const best=Math.max(...moves.map(x=>x.score));const names=moves.filter(x=>x.score===best).map(x=>x.name);return (`${{dice:'🎲 Highest roll',wheel:'🎡 Highest spin',slot:'🎰 Best reel score',zoo:'🦁 Highest zoo power'}[type]}: ${best}\n🏆 ${names.join(', ')}`).slice(0,300);}
function createPartyRandom({db,HttpsError,requireAuth,stamp,rng=randomInt,clock=Date.now}){return async request=>{
 const uid=requireAuth(request),d=request.data||{},id=d.roomId;
 if(typeof id!=='string'||!id||id.length>180||id.includes('/')||!Number.isSafeInteger(d.roundId)||!games.has(d.type))throw new HttpsError('invalid-argument','Invalid round');
 const room=db.collection('live_rooms').doc(id),stateRef=room.collection('game_state').doc('current'),moves=room.collection('game_moves');
 return db.runTransaction(async tx=>{
  const [r,ss]=await Promise.all([tx.get(room),tx.get(stateRef)]),s=ss.data();
  if(!r.exists||r.get('closed')===true||!s||s.roundId!==d.roundId||s.type!==d.type||s.trustedRandom165!==true)throw new HttpsError('failed-precondition','Verified round changed');
  const roster=s.participantUids;if(!Array.isArray(roster)||roster.length<2||roster.length>50||new Set(roster).size!==roster.length||!roster.every(p=>typeof p==='string'&&p.length>0&&p.length<=128&&!p.includes('/'))||!roster.includes(uid))throw new HttpsError('permission-denied','Ready participants only');
  async function allowed(p){const [m,ban,rb,role]=await Promise.all([tx.get(room.collection('members').doc(p)),tx.get(db.collection('bans').doc(p)),tx.get(room.collection('room_bans').doc(p)),tx.get(room.collection('roles').doc(p))]);if(m.get('uid')!==p||ban.get('active')===true||rb.get('active')===true)return false;const host=r.get('ownerUid'),mode=r.get('entranceMode')||'legacy';if(p===host||role.get('role')==='cohost')return true;if(['free','legacy'].includes(mode)&&r.get('isPrivate')!==true)return true;if(['legacy','password','invite'].includes(mode)){const a=await tx.get(room.collection('access').doc(p)),epoch=r.get('entryEpoch')||'';return a.exists&&(!epoch||a.get('entryEpoch')===epoch);}if(mode==='member_follow')return hasMemberFollowGrant(r,m,await tx.get(room.collection('follow_admissions').doc(p)),role,p);if(mode==='family'){const f=r.get('familyCode');return typeof f==='string'&&f.length>0&&!f.includes('/')&&(await tx.get(db.collection('families').doc(f).collection('members').doc(p))).exists;}if(mode==='follow'){const [a,b]=await Promise.all([tx.get(db.collection('follows').doc(p+'__'+host)),tx.get(db.collection('follows').doc(host+'__'+p))]);return(a.get('followerUid')===p&&a.get('targetUid')===host)||(b.get('followerUid')===host&&b.get('targetUid')===p);}return false;}
  if(!await allowed(uid))throw new HttpsError('permission-denied','Join the Party first');
  if(s.cancelled===true)throw new HttpsError('failed-precondition','Round cancelled');
  const all=await Promise.all(roster.map(p=>tx.get(moves.doc(p))));const own=all[roster.indexOf(uid)];
  if(s.series174===true){
   if(!series.games.has(s.type)||!Number.isSafeInteger(d.stage)||d.stage<1||d.stage>series.LIMIT)throw new HttpsError('invalid-argument','Update app or invalid match round');
   const ref=room.collection('game_server_boards').doc('series174'),saved=await tx.get(ref),old=saved.data();
   const b=old&&old.roundId===s.roundId?old:series.initial(s.type,s.roundId,roster);
   if(b.type!==s.type||JSON.stringify(b.roster)!==JSON.stringify(roster))throw new HttpsError('failed-precondition','Match roster changed');
   if(d.stage>b.stage)throw new HttpsError('invalid-argument','Match round changed or closed: invalid future match round');
   if(b.finished||d.stage<b.stage||b.entries.some(x=>x.uid===uid))return {ok:true,duplicate:true,complete:b.finished};
   if(s.status!=='active'||d.stage!==b.stage||s.seriesStage174!==b.stage||all.some(x=>x.exists))throw new HttpsError('failed-precondition','Match round changed or closed');
   if(!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
   let scored;try{scored=roll(s.type,d.choice,rng);}catch(e){throw new HttpsError('invalid-argument',e.message);}
   const next=series.step(b,uid,d.stage,scored,rng);
   const names=new Map(await Promise.all(roster.map(async p=>[p,String((await tx.get(room.collection('members').doc(p))).get('name')||'Player').slice(0,80)])));
   tx.set(ref,next);tx.set(stateRef,{...s,...series.publicState(next,names),updatedAt:stamp()});
   if(next.finished)for(const t of next.totals)tx.set(moves.doc(t.uid),{uid:t.uid,name:names.get(t.uid),type:s.type,roundId:s.roundId,move:'Series points: '+t.points,score:t.points,trustedRandom165:true,updatedAt:stamp()});
   return {ok:true,complete:next.finished};
  }
  if(s.type==='reaction'||s.type==='sheep'){
   if(!['view','start','tap','finish'].includes(d.choice))throw new HttpsError('invalid-argument','Invalid timed action');
   const ref=room.collection('game_private_choices').doc(uid),saved=await tx.get(ref),old=saved.data();
   const now=clock();let b=old&&old.roundId===s.roundId&&old.uid===uid&&old.type===s.type?old:null;
   if(b&&d.choice!=='start'&&d.choice!=='view'&&(!Number.isSafeInteger(d.revision)||d.revision<0||d.revision>b.revision))throw new HttpsError('invalid-argument','Invalid revision');
   if(b&&b.finished)return timed.view(b,now);
   if(s.status!=='active'||own.exists)throw new HttpsError('failed-precondition','Round closed or already scored');
   if(!b){if(d.choice!=='start'&&d.choice!=='view')throw new HttpsError('failed-precondition','Start timed round first');if(d.choice==='view')return {notStarted:true};b=timed.initial(s.type,s.roundId,uid,now,rng);tx.set(ref,b);return timed.view(b,now);}
   if(d.choice==='start'||d.choice==='view')return timed.view(b,now);
   if(!Number.isSafeInteger(d.revision)||d.revision<0)throw new HttpsError('invalid-argument','Invalid revision');
   let next;try{next=timed.advance(b,d.choice,d.revision,now);}catch(e){throw new HttpsError('failed-precondition',e.message);}
   if(next===b)return timed.view(b,now);
   const previous=all.filter(x=>x.exists).map(x=>x.data());
   if(previous.some(x=>x.roundId!==s.roundId||x.type!==s.type||x.trustedRandom165!==true))throw new HttpsError('failed-precondition','Invalid prior move');
   const complete=next.finished&&previous.length+1===roster.length;
   if(complete&&!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
   let move;if(next.finished){const member=await tx.get(room.collection('members').doc(uid));move={uid,name:String(member.get('name')||'Player').slice(0,80),type:s.type,roundId:s.roundId,move:next.move,score:next.score,trustedRandom165:true,updatedAt:stamp()};}
   tx.set(ref,next);if(next.finished)tx.set(moves.doc(uid),move);
   if(complete)tx.set(stateRef,{...s,status:'closed',result:timed.outcome(s.type,[...previous,move]),updatedAt:stamp()});
   return timed.view(next,now);
  }
  if(s.type==='ttt'){
   if(roster.length!==2||s.xUid===s.oUid||!roster.includes(s.xUid)||!roster.includes(s.oUid)||typeof s.board!=='string'||!/^[XO.]{9}$/.test(s.board))throw new HttpsError('failed-precondition','Invalid Tic Tac Toe board');
   const m=typeof d.choice==='string'&&/^cell:([0-8]):([XO.]{9})$/.exec(d.choice);if(!m)throw new HttpsError('invalid-argument','Invalid cell');
   if(m[2]!==s.board)return {ok:true,duplicate:true};
   if(s.status!=='active'||s.turnUid!==uid||s.board[Number(m[1])]!=='.')throw new HttpsError('failed-precondition','Turn or cell unavailable');
   if(!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
   const mark=uid===s.xUid?'X':'O',cells=[...s.board];cells[Number(m[1])]=mark;const board=cells.join('');const win=[[0,1,2],[3,4,5],[6,7,8],[0,3,6],[1,4,7],[2,5,8],[0,4,8],[2,4,6]].some(a=>a.every(i=>cells[i]===mark));const draw=!win&&!board.includes('.');
   const member=await tx.get(room.collection('members').doc(uid));const name=String(member.get('name')||'Player').slice(0,80);
   tx.set(stateRef,{...s,board,turnUid:win||draw?'':mark==='X'?s.oUid:s.xUid,status:win||draw?'closed':'active',result:win?'🏆 '+name+' wins Tic Tac Toe':draw?'🤝 Tic Tac Toe draw':'',updatedAt:stamp()});return {ok:true,complete:win||draw};
  }
  if(s.type==='domino'){
   if(roster.length>4)throw new HttpsError('failed-precondition','Domino needs 2–4 Ready players');
   const ref=room.collection('game_server_boards').doc('domino'),saved=await tx.get(ref),old=saved.data();
   let board=old&&old.roundId===s.roundId?old:null;
   if(board&&JSON.stringify(board.roster)!==JSON.stringify(roster))throw new HttpsError('failed-precondition','Domino roster changed');
   if(s.status!=='active'){if(board&&board.finished&&(d.choice==='view'||(Number.isSafeInteger(d.revision)&&d.revision>=0&&d.revision<board.revision&&/^(?:draw|pass|play:[0-6][0-6]:[LR])$/.test(d.choice))))return domino.view(board,uid);throw new HttpsError('failed-precondition','Round closed');}
   if(!board){if(d.choice!=='view')throw new HttpsError('failed-precondition','Load your board first');if(!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party');board=domino.initial(s.roundId,roster,rng);tx.set(ref,board);return domino.view(board,uid);}
   if(d.choice==='view')return domino.view(board,uid);
   if(!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
   let next;try{next=domino.move(board,uid,d.choice,d.revision);}catch(e){throw new HttpsError('invalid-argument',e.message);}
   if(next===board)return domino.view(board,uid);
   let names=[];if(next.finished){const members=await Promise.all(next.winners.map(p=>tx.get(room.collection('members').doc(p))));names=members.map(m=>String(m.get('name')||'Player').slice(0,80));}
   tx.set(ref,next);
   tx.set(stateRef,{...s,dominoRevision169:next.revision,updatedAt:stamp(),...(next.finished?{status:'closed',result:('🏆 Domino • '+names.join(', ')).slice(0,300)}:{})});
   return domino.view(next,uid);
  }
  if(s.type==='memory'){
   const ref=room.collection('game_private_choices').doc(uid), saved=await tx.get(ref), old=saved.data();
   let board=old&&old.roundId===s.roundId&&old.uid===uid&&typeof old.layout==='string'&&/^[A-D]{8}$/.test(old.layout)&&Array.isArray(old.matched)&&Array.isArray(old.shown)?old:null;
   if(s.status!=='active'&&(!board||!own.exists))throw new HttpsError('failed-precondition','Round closed');
   if(!board){if(d.choice!=='view')throw new HttpsError('failed-precondition','Load your board first');board=memory.initial(s.roundId,uid,rng);tx.set(ref,board);return memory.view(board);}
   if(d.choice==='view')return memory.view(board);
   if(typeof d.choice!=='string'||!/^card:[0-7]$/.test(d.choice))throw new HttpsError('invalid-argument','Invalid card');
   if(!Number.isSafeInteger(d.revision)||d.revision<0||d.revision>board.revision)throw new HttpsError('invalid-argument','Invalid revision');
   if(own.exists){if(own.get('roundId')!==s.roundId||own.get('type')!==s.type||own.get('trustedRandom165')!==true||board.matched.length!==8)throw new HttpsError('failed-precondition','Invalid prior move');return memory.view(board);}
   let next;try{next=memory.tap(board,Number(d.choice.slice(5)),d.revision);}catch(e){throw new HttpsError('invalid-argument',e.message);}
   if(next===board)return memory.view(board);
   const finished=next.matched.length===8;
   const previous=all.filter(x=>x.exists).map(x=>x.data());
   if(previous.some(x=>x.roundId!==s.roundId||x.type!==s.type||x.trustedRandom165!==true))throw new HttpsError('failed-precondition','Invalid prior move');
   const complete=finished&&previous.length+1===roster.length;
   if(complete&&!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
   let move;if(finished){const member=await tx.get(room.collection('members').doc(uid));move={uid,name:String(member.get('name')||'Player').slice(0,80),type:s.type,roundId:s.roundId,move:`Cleared in ${next.attempts} attempts`,score:next.attempts,trustedRandom165:true,updatedAt:stamp()};}
   tx.set(ref,next);if(finished)tx.set(moves.doc(uid),move);
   if(complete)tx.set(stateRef,{...s,status:'closed',result:outcome('memory',[...previous,move]),updatedAt:stamp()});
   return memory.view(next);
  }
  if(own.exists&&own.get('roundId')===s.roundId&&own.get('type')===s.type&&own.get('trustedRandom165')===true)return {ok:true,duplicate:true};
  if(s.status!=='active'||own.exists)throw new HttpsError('failed-precondition','Round closed or move already locked');
  const previous=all.filter(x=>x.exists).map(x=>x.data());if(previous.some(x=>x.roundId!==s.roundId||x.type!==s.type||x.trustedRandom165!==true))throw new HttpsError('failed-precondition','Invalid prior move');
  let scored;try{scored=roll(s.type,d.choice,rng);}catch(e){throw new HttpsError('invalid-argument',e.message);}
  const member=await tx.get(room.collection('members').doc(uid));const name=String(member.get('name')||'Player').slice(0,80);
  const move={uid,name,type:s.type,roundId:s.roundId,...scored,trustedRandom165:true,updatedAt:stamp()};
  const complete=previous.length+1===roster.length;
  if(complete&&!(await Promise.all(roster.map(allowed))).every(Boolean))throw new HttpsError('failed-precondition','A Ready player left Party; cancel without winner');
  // RPS choices stay server-only until everyone commits. The public marker
  // still lets Android reconnect and show that the player's move is locked.
  if(s.type==='rps'){
   const hidden=room.collection('game_private_choices');
   let revealed=[];
   if(complete){
    const saved=await Promise.all(previous.map(m=>tx.get(hidden.doc(m.uid))));
    revealed=saved.map((x,i)=>{const v=x.data();const m=previous[i];if(!v||v.uid!==m.uid||v.roundId!==s.roundId||!['Rock','Paper','Scissors'].includes(v.move))throw new HttpsError('failed-precondition','Missing committed choice');return {...m,move:v.move};});
   }
   tx.set(hidden.doc(uid),{uid,roundId:s.roundId,move:move.move});
   if(complete){for(const m of revealed)tx.set(moves.doc(m.uid),m);tx.set(moves.doc(uid),move);tx.set(stateRef,{...s,status:'closed',result:outcome(s.type,[...revealed,move],rng),updatedAt:stamp()});}
   else tx.set(moves.doc(uid),{...move,move:'Choice locked'});
  }else{
   tx.set(moves.doc(uid),move);
   if(complete)tx.set(stateRef,{...s,status:'closed',result:outcome(s.type,[...previous,move],rng),updatedAt:stamp()});
  }
  return {ok:true,complete};
 });
};}
module.exports={roll,outcome,createPartyRandom};
