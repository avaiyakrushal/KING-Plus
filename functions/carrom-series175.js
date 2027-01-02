'use strict';
// KING Plus tournament-style singles: classic 25-point/eight-board scoring,
// with an extra board when tied. This is not full ICF equipment/foul adjudication.
function newSeries(){return {board:1,totals:[0,0],history:[],finished:false,winner:-1};}
function recordBoard(series,game){
 if(series.finished||series.history.length!==series.board-1||!game.finished||![0,1].includes(game.winner))throw Error('Invalid board result');
 const w=game.winner,other=1-w;
 const coins=9-game.points[other];
 if(!Number.isInteger(coins)||coins<0||coins>9)throw Error('Invalid board score');
 const queen=game.queenCoveredBy===w&&series.totals[w]<22?3:0;
 const award=Math.min(25-series.totals[w],Math.max(1,coins+queen));
 if(award<=0)throw Error('Invalid series score');
 series.totals[w]+=award;
 series.history.push({board:series.board,winner:w,award,queen:Math.min(queen,award)});
 if(series.totals[w]>=25||(series.board>=8&&series.totals[0]!==series.totals[1])){series.finished=true;series.winner=series.totals[0]>series.totals[1]?0:1;}
 return series;
}
function nextBoard(series){if(series.finished||series.history.length!==series.board)throw Error('Complete current board first');series.board++;return (series.board-1)%2;}
module.exports={newSeries,recordBoard,nextBoard};
