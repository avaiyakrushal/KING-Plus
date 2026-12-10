'use strict';
// Server-owned, free freestyle Carrom. No wallet integration.
const {settleCompetitive}=require('./carrom-competitive173');
const {newSeries,recordBoard,nextBoard}=require('./carrom-series175');
const R=.024,S=.031,POCKET=.058,WALL=.055,P=[.065,.935];
const radius=d=>d.type===3?S:R;
const disc=(type,x,y)=>({type,x,y,vx:0,vy:0,out:false});
function initial(rules){const discs=[disc(2,.5,.5)];for(let ring=1;ring<=2;ring++)for(let k=0;k<ring*6;k++){const a=2*Math.PI*k/(ring*6);discs.push(disc(k%2,.5+ring*.051*Math.cos(a),.5+ring*.051*Math.sin(a)));}discs.push(disc(3,.5,.82));return {...(rules==='competitive173'?{rules,dues:[0,0],queenCoveredBy:-1,boardScore:[0,0]}:{}),discs,points:[0,0],scored0:[],scored1:[],turn:0,queenOwner:-1,winner:-1,shots:0,finished:false,message:'Aim and shoot'};}
function place(g,x){const y=g.turn===0?.82:.18;if(g.discs.some(d=>d.type!==3&&!d.out&&Math.hypot(x-d.x,y-d.y)<S+R+.002))return false;Object.assign(g.discs[19],{x,y,vx:0,vy:0,out:false});return true;}
function returnDisc(g,i){const d=g.discs[i];for(let ring=0;ring<12;ring++)for(let k=0;k<16;k++){const a=k*Math.PI/8,x=.5+ring*.052*Math.cos(a),y=.5+ring*.052*Math.sin(a);if(x<.12||x>.88||y<.12||y>.88)continue;if(g.discs.some(b=>b!==d&&!b.out&&b.type!==3&&Math.hypot(x-b.x,y-b.y)<radius(d)+radius(b)+.001))continue;Object.assign(d,{x,y,vx:0,vy:0,out:false});return;}throw Error('No return position');}
function shoot(before,input,record){const g=JSON.parse(JSON.stringify(before));const {position,x,y,power}=input;const legal=(v,min,max)=>typeof v==='number'&&Number.isFinite(v)&&v>=min&&v<=max;if(g.finished||!legal(position,.17,.83)||!legal(x,0,1)||!legal(y,0,1)||!legal(power,.16,1)||!place(g,position))throw Error('Illegal shot or striker position');const s=g.discs[19],dx=x-s.x,dy=y-s.y,len=Math.hypot(dx,dy);if(len<.025||(g.turn===0?dy>=-.005:dy<=.005))throw Error('Aim forward');s.vx=dx/len*power*.028;s.vy=dy/len*power*.028;g.shots++;let regular=0,queen=false,foul=false;const pocketed=[];const scored=g.turn===0?g.scored0:g.scored1;
// Each frame is a flat string (Firestore supports strings, not nested arrays).
const frame=()=>{if(record)record(g.discs.map(d=>`${Math.round(d.x*10000)},${Math.round(d.y*10000)},${d.out?1:0}`).join(','));};
frame();
for(let steps=0;steps<720;steps++){
 for(let i=0;i<g.discs.length;i++){const d=g.discs[i];if(d.out)continue;d.x+=d.vx;d.y+=d.vy;if(P.some(px=>P.some(py=>Math.hypot(px-d.x,py-d.y)<POCKET))){d.out=true;d.vx=d.vy=0;if(d.type===3)foul=true;else if(g.rules==='competitive173')pocketed.push(i);else if(d.type===2)queen=true;else{regular++;scored.push(i);g.points[g.turn]++;}continue;}const r=radius(d);if(d.x<WALL+r){d.x=WALL+r;d.vx=Math.abs(d.vx)*.82;}else if(d.x>1-WALL-r){d.x=1-WALL-r;d.vx=-Math.abs(d.vx)*.82;}if(d.y<WALL+r){d.y=WALL+r;d.vy=Math.abs(d.vy)*.82;}else if(d.y>1-WALL-r){d.y=1-WALL-r;d.vy=-Math.abs(d.vy)*.82;}d.vx*=.985;d.vy*=.985;if(Math.hypot(d.vx,d.vy)<.00012)d.vx=d.vy=0;}
 for(let iter=0;iter<2;iter++)for(let i=0;i<g.discs.length;i++)for(let j=i+1;j<g.discs.length;j++){const a=g.discs[i],b=g.discs[j];if(a.out||b.out)continue;const dx=b.x-a.x,dy=b.y-a.y,len=Math.hypot(dx,dy),min=radius(a)+radius(b);if(len>=min)continue;const nx=len<1e-8?1:dx/len,ny=len<1e-8?0:dy/len,over=(min-len)/2+.00001;a.x-=nx*over;a.y-=ny*over;b.x+=nx*over;b.y+=ny*over;const dot=(a.vx-b.vx)*nx+(a.vy-b.vy)*ny;if(dot>0){const k=.94*dot;a.vx-=k*nx;a.vy-=k*ny;b.vx+=k*nx;b.vy+=k*ny;}}
 if((steps+1)%8===0)frame();
 if(!g.discs.some(d=>!d.out&&Math.hypot(d.vx,d.vy)>.00012))break;
}
frame();
for(const d of g.discs)d.vx=d.vy=0;if(g.rules==='competitive173'){settleCompetitive(g,pocketed,foul,returnDisc);if(g.finished)return g;g.discs[19].out=true;for(let i=0;i<=12;i++)if(place(g,Math.min(.83,.17+i*.055)))return g;return g;}let keep=regular>0||queen;const pending=g.queenOwner===g.turn,all=g.discs.slice(1,19).every(d=>d.out);if(foul){if(queen||pending){returnDisc(g,0);g.queenOwner=-1;}if(scored.length){returnDisc(g,scored.pop());g.points[g.turn]--;}keep=false;g.message='Striker foul • turn passed';}else if(queen||pending){if(regular>0||all){g.points[g.turn]+=3;g.queenOwner=-1;g.message='Queen covered • +3';}else if(pending){returnDisc(g,0);g.queenOwner=-1;keep=false;g.message='Queen not covered • returned';}else{g.queenOwner=g.turn;g.message='Cover the queen on next shot';}}else g.message=regular>0?'Coin pocketed • shoot again':'Turn passed';
if(g.discs.slice(1,19).every(d=>d.out)&&g.discs[0].out&&g.queenOwner<0){g.finished=true;g.winner=g.points[0]===g.points[1]?-1:g.points[0]>g.points[1]?0:1;g.message=g.winner<0?'Draw':'Player '+(g.winner+1)+' wins';return g;}if(!keep)g.turn=1-g.turn;g.discs[19].out=true;for(let i=0;i<=12;i++)if(place(g,Math.min(.83,.17+i*.055)))return g;g.message='Move striker to an open baseline';return g;}
// Pure session transition: revision prevents double moves/retry replay, and two rematch votes are required.
function transition(old,uid,action,data,eligible){let s=old?JSON.parse(JSON.stringify(old)):null;
 if(action==='join'){if(!s||!s.players.length||s.players.some(p=>!eligible.includes(p))){s={players:[uid],revision:(s?.revision??-1)+1,match:(s?.match??0)+1,game:initial(data.rules==='tournament175'?'competitive173':data.rules),votes:[],lastShot:null};if(data.rules==='tournament175')s.series175=newSeries();}else if(!s.players.includes(uid)){if(s.players.length>=2)throw Error('Match full');s.players.push(uid);s.revision++;}return s;}
 if(!s||!s.players.includes(uid)||s.players.some(p=>!eligible.includes(p)))throw Error('Join a live match again');
 // A vote advances revision once without changing the finished board. Permit the
 // other player (or first player's retry) to use that exact pre-vote revision.
 // Once the next board starts, no stale vote or shot can act on it.
 const sameFinishedBoardVote=action==='rematch'&&s.players.length===2&&s.game.finished&&s.votes.length===1&&data.revision===s.revision-1;
 if(!Number.isSafeInteger(data.revision)||data.revision<0||(data.revision!==s.revision&&!sameFinishedBoardVote))throw Error('Board changed; try again');
 if(action==='leave'){return {players:[],revision:s.revision+1,match:s.match+1,game:initial(),votes:[],lastShot:null};}
 if(s.players.length!==2)throw Error('Wait for second player');
 if(action==='shoot'){if(s.players[s.game.turn]!==uid)throw Error('Not your turn');const frames=[];s.game=shoot(s.game,data,f=>frames.push(f));if(s.series175&&s.game.finished)recordBoard(s.series175,s.game);s.lastShot={position:data.position,x:data.x,y:data.y,power:data.power,frames};s.revision++;return s;}
 if(action==='rematch'){if(!s.game.finished)throw Error('Finish current match first');if(s.votes.includes(uid))return s;s.votes.push(uid);s.revision++;if(s.votes.length===2){if(s.series175&&!s.series175.finished){const turn=nextBoard(s.series175);s.game=initial(s.game.rules);s.game.turn=turn;s.game.discs[19].y=turn===0?.82:.18;}else{s.match++;s.game=initial(s.game.rules);s.players.reverse();if(s.series175)s.series175=newSeries();}s.votes=[];s.lastShot=null;}return s;}
 throw Error('Unknown action');}
module.exports={initial,shoot,transition};
