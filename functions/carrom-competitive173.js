'use strict';
// KING Plus free competitive single-board variant. Not an ICF-certified rulebook.
// Black (type 0) = player 1, white (type 1) = player 2.
const colorCount=(g,p)=>g.discs.slice(1,19).filter(d=>d.type===p&&d.out).length;
function settleCompetitive(g,pocketed,foul,returnDisc){
 const p=g.turn,op=1-p,own=pocketed.filter(i=>g.discs[i].type===p),other=pocketed.filter(i=>g.discs[i].type===op),queen=pocketed.includes(0),pending=g.queenOwner===p;
 const returned=[];let keep=own.length>0;
 const restore=i=>{if(g.discs[i].out){returnDisc(g,i);returned.push(i);}};
 const restoreOwn=()=>{const i=own.find(i=>g.discs[i].out)??g.discs.findIndex(d=>d.type===p&&d.out);if(i>0){restore(i);return true;}return false;};
 if(foul){if(queen||pending){restore(0);g.queenOwner=-1;}for(const i of own)restore(i);if(!restoreOwn())g.dues[p]++;keep=false;g.message='Striker foul • coins returned, one penalty due';}
 else {
   // Outstanding penalties consume newly pocketed own coins first.
   for(const i of own)if(g.dues[p]>0&&g.discs[i].out){restore(i);g.dues[p]--;}
   const legalOwn=own.some(i=>g.discs[i].out);
   keep=legalOwn;
   if(queen){if(colorCount(g,p)===0){restore(0);g.queenOwner=-1;g.message='Pocket an own coin before covering Queen';}
     else if(legalOwn){g.queenOwner=-1;g.queenCoveredBy=p;g.message='Queen covered';}
     else {g.queenOwner=p;keep=true;g.message='Cover Queen on next shot';}}
   else if(pending){if(legalOwn){g.queenOwner=-1;g.queenCoveredBy=p;g.message='Queen covered';}else{restore(0);g.queenOwner=-1;keep=false;g.message='Queen returned • cover missed';}}
   else g.message=legalOwn?'Own coin pocketed • shoot again':other.length?'Opponent coin pocketed • turn passed':'Turn passed';
 }
 // Do not permit either color to finish until Queen has been covered.
 if(g.queenCoveredBy<0){for(const c of [p,op])if(colorCount(g,c)===9){const pool=c===p?own:other;const i=pool.find(i=>g.discs[i].out)??g.discs.findIndex(d=>d.type===c&&d.out);restore(i);if(c===p){keep=false;if(g.queenOwner===p){restore(0);g.queenOwner=-1;}}g.message='Last coin returned • cover Queen first';}}
 g.scored0=g.discs.map((d,i)=>d.type===0&&d.out?i:-1).filter(i=>i>=0);g.scored1=g.discs.map((d,i)=>d.type===1&&d.out?i:-1).filter(i=>i>=0);
 g.points=[colorCount(g,0),colorCount(g,1)];
 if(g.queenCoveredBy>=0&&(g.points[0]===9||g.points[1]===9)){
   // If both final coins fall in one shot, the shooter wins if their own last coin was legal.
   g.winner=g.points[p]===9?p:op;g.finished=true;
   g.boardScore=g.points.map((_,i)=>i===g.winner?9-g.points[1-i]+(g.queenCoveredBy===i?3:0):0);
   g.message=`Player ${g.winner+1} wins • board score ${g.boardScore[g.winner]}`;
 }else if(!keep)g.turn=op;
 return returned;
}
module.exports={settleCompetitive};
