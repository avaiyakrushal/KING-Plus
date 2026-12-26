'use strict';
const games=new Set(['dice','wheel','slot','zoo','coin','number','highlow','rps','treasure']);
const LIMIT=5;
function initial(type,roundId,roster){if(!games.has(type)||roster.length<2||new Set(roster).size!==roster.length)throw Error('Invalid series');return {type,roundId,roster:[...roster],stage:1,entries:[],totals:roster.map(uid=>({uid,points:0})),history:[],finished:false};}
function winners(type,entries,rng){
 let target,win,detail,selected=[];
 if(type==='coin'||type==='highlow'||type==='treasure'){target=type==='coin'?rng(0,2):type==='highlow'?rng(1,101):rng(1,4);win=type==='coin'?(target?'Heads':'Tails'):type==='highlow'?(target>=51?'High':'Low'):'Chest '+target;detail=type==='highlow'?'Card '+target+' • '+win:win;selected=entries.filter(x=>x.move===win);}
 else if(type==='number'){target=rng(1,31);const best=Math.min(...entries.map(x=>Math.abs(x.score-target)));selected=entries.filter(x=>Math.abs(x.score-target)===best);detail='Target '+target;}
 else if(type==='rps'){const values=new Set(entries.map(x=>x.move));if(values.size===2){win=values.has('Rock')&&values.has('Scissors')?'Rock':values.has('Scissors')&&values.has('Paper')?'Scissors':'Paper';selected=entries.filter(x=>x.move===win);detail=win+' wins';}else detail='Draw';}
 else {const best=Math.max(...entries.map(x=>x.score));selected=entries.filter(x=>x.score===best);detail='Best score '+best;}
 return {uids:selected.map(x=>x.uid),detail};
}
function step(b,uid,stage,scored,rng){if(!b.roster.includes(uid))throw Error('Spectator');if(stage!==b.stage||b.finished||b.entries.some(x=>x.uid===uid))return b;const n=structuredClone(b);n.entries.push({uid,...scored});if(n.entries.length===n.roster.length){const result=winners(n.type,n.entries,rng);for(const t of n.totals)if(result.uids.includes(t.uid))t.points++;n.history.push({stage:n.stage,detail:result.detail,winners:result.uids,entries:n.entries.map(e=>({uid:e.uid,move:e.move,score:e.score}))});n.entries=[];if(n.stage===LIMIT)n.finished=true;else n.stage++;}return n;}
function leaders(b){const best=Math.max(...b.totals.map(t=>t.points));return b.totals.filter(t=>t.points===best).map(t=>t.uid);}
function publicState(b,names){const last=b.history.at(-1);const name=uid=>String(names.get(uid)||'Player').slice(0,40);const scores=b.totals.map(t=>name(t.uid)+': '+t.points).join(' • ');const previous=last?'\nLast round: '+last.detail+' — '+(last.winners.length?last.winners.map(name).join(', '):'No winner'):'';// Only completed rounds are revealed; never serialize the current pending choices.
 const results=b.history.map(h=>({stage:h.stage,detail:String(h.detail).slice(0,100),players:(h.entries||[]).map(e=>({name:name(e.uid),move:String(e.move).slice(0,80),score:e.score,point:h.winners.includes(e.uid)?1:0}))}));
 return {seriesStage174:b.stage,seriesLocked174:b.entries.map(x=>x.uid),seriesResults176:results,prompt:(`Round ${b.stage}/${LIMIT} • 1 point per round win${previous}\nScore: ${scores}`).slice(0,600),...(b.finished?{status:'closed',result:((Math.max(...b.totals.map(t=>t.points))===0?'🤝 Match: Draw • no points scored':leaders(b).length>1?'🤝 Match: Tie • '+leaders(b).map(name).join(', '):'🏆 Match: '+leaders(b).map(name).join(', '))+'\n'+scores).slice(0,300)}:{})};}
module.exports={games,LIMIT,initial,step,leaders,publicState};
