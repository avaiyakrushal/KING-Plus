'use strict';
// Server-only card state; clients receive only matched/currently revealed cards.
function initial(roundId,uid,rng){const cards=[...'AABBCCDD'];for(let i=cards.length-1;i>0;i--){const j=rng(0,i+1);[cards[i],cards[j]]=[cards[j],cards[i]];}return {uid,roundId,layout:cards.join(''),matched:[],shown:[],first:-1,attempts:0,revision:0};}
function view(s){return {ok:true,revision:s.revision,attempts:s.attempts,matched:s.matched.join(','),visible:[...s.layout].map((c,i)=>s.matched.includes(i)||s.shown.includes(i)?c:'?').join(''),first:s.first,complete:s.matched.length===8};}
function tap(s,index,revision){if(!Number.isInteger(index)||index<0||index>7||!Number.isSafeInteger(revision)||revision<0||revision>s.revision)throw Error('Invalid card or revision');if(revision!==s.revision)return s;if(s.matched.includes(index)||index===s.first||s.matched.length===8)return s;const n={...s,matched:[...s.matched],shown:[index],revision:s.revision+1};if(s.first===-1){n.first=index;return n;}n.first=-1;n.attempts++;n.shown=[s.first,index];if(s.layout[s.first]===s.layout[index])n.matched.push(s.first,index);return n;}
module.exports={initial,view,tap};
