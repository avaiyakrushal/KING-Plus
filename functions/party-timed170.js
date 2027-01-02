'use strict';
// Scores reflect server receipt times, not a claim of human-only play or latency parity.
const REACTION_LIMIT=30000,RACE_MS=8000,MIN_STRIDE_MS=80;
function initial(type,roundId,uid,now,rng){return {type,roundId,uid,revision:0,startedAt:now,goAt:now+(type==='reaction'?rng(1500,4001):0),lastTap:now-MIN_STRIDE_MS,taps:0,finished:false,score:0,move:''};}
function view(s,now){return {revision:s.revision,remainingMs:Math.max(0,(s.type==='reaction'?s.goAt:s.startedAt+RACE_MS)-now),expiresInMs:Math.max(0,(s.type==='reaction'?s.goAt+REACTION_LIMIT:s.startedAt+RACE_MS)-now),taps:s.taps,finished:s.finished,score:s.score,move:s.move};}
function advance(s,choice,revision,now){
 if(choice==='view'||choice==='start')return s;
 if(!Number.isSafeInteger(revision)||revision<0||revision>s.revision)throw Error('Invalid revision');
 if(s.finished||revision<s.revision)return s;
 if(s.type==='reaction'){
  if(choice!=='tap'&&choice!=='finish')throw Error('Invalid reaction action');
  const elapsed=now-s.goAt;
  if(choice==='finish'&&elapsed<REACTION_LIMIT)throw Error('Reaction still running');
  const valid=elapsed>=0&&elapsed<REACTION_LIMIT&&choice==='tap';
  return {...s,revision:s.revision+1,finished:true,score:valid?100000-Math.max(1,elapsed):0,move:valid?`Reaction ${Math.max(1,elapsed)} ms`:elapsed<0?'False start':'Reaction expired'};
 }
 if(choice!=='tap'&&choice!=='finish')throw Error('Invalid race action');
 if(now>=s.startedAt+RACE_MS)return {...s,revision:s.revision+1,finished:true,score:s.taps,move:`${s.taps} verified strides`};
 if(choice==='finish')throw Error('Race still running');
 if(now-s.lastTap<MIN_STRIDE_MS)return s;
 return {...s,revision:s.revision+1,taps:s.taps+1,lastTap:now};
}
function outcome(type,moves){const best=Math.max(...moves.map(m=>m.score));if(best===0)return type==='reaction'?'No valid reaction • no winner':'No verified strides • draw';return (`${type==='reaction'?'⚡ Fastest server reaction':'🐑 Most verified strides'}: ${type==='reaction'?100000-best+' ms':best}\n🏆 ${moves.filter(m=>m.score===best).map(m=>m.name).join(', ')}`).slice(0,300);}
module.exports={initial,view,advance,outcome};
