const fs=require('node:fs');
const fromFunctions=require('node:module').createRequire(require('node:path').resolve('package.json'));
const {initializeApp}=fromFunctions('firebase-admin/app');
const {getSecurityRules}=fromFunctions('firebase-admin/security-rules');
initializeApp({projectId:'king-plus-2f365'});
const api=getSecurityRules();
const oldHelpers="    function validStageSeat9970(roomId, seatId) {\n      let cap = roomData(roomId).get('maxSeats',8);\n      return cap in [8,10,12] && (\n        seatId in ['1','2','3','4','5','6','7','8']\n        || (cap >= 10 && seatId in ['9','10'])\n        || (cap >= 12 && seatId in ['11','12'])\n      );\n    }\n    function hostConsoleSeat(roomId, seatId) {\n      return seatId == '13'\n        && roomData(roomId).get('hostConsoleEnabled',false) == true\n        && roomOwner(roomId) && roomMember(roomId);\n    }\n";
const newHelpers="    function validStageSeat9970(roomId, seatId) {\n      let cap = roomData(roomId).get('maxSeats',8);\n      return cap in [8,10,12,16] && (\n        seatId in ['1','2','3','4','5','6','7','8']\n        || (cap >= 10 && seatId in ['9','10'])\n        || (cap >= 12 && seatId in ['11','12'])\n        || (cap == 16 && seatId in ['13','14','15','16'])\n      );\n    }\n    function hostConsoleSeat(roomId, seatId) {\n      return seatId == (roomData(roomId).get('maxSeats',8) == 16 ? '17' : '13')\n        && roomData(roomId).get('hostConsoleEnabled',false) == true\n        && roomOwner(roomId) && roomMember(roomId);\n    }\n";
const oldQueue="next.seatNo <= roomData(roomId).get('maxSeats',8) && next.seatNo <= 12";
const newQueue="next.seatNo <= roomData(roomId).get('maxSeats',8) && next.seatNo <= 16";
async function read(){const files=(await api.getFirestoreRuleset()).source;if(files.length!==1)throw Error('Review multi-file live rules');return files[0].content;}
function replaceReviewed(s,old,newText){if(s.split(newText).length===2)return s;if(s.split(old).length!==2)throw Error('Production baseline differs: manual review required');return s.replace(old,newText);}
(async()=>{
 const live=await read(),dir=process.env.RUNNER_TEMP;
 if(process.argv[2]==='prepare'){
  const candidate=replaceReviewed(replaceReviewed(live,oldHelpers,newHelpers),oldQueue,newQueue);
  fs.writeFileSync(dir+'/king-seat-live.rules',live);fs.writeFileSync('../firestore.rules',candidate);
  console.log(candidate===live?'Live seat helper already supports 16':'Prepared scoped 16-seat changes; all other rules preserved');
 }else{
  const previous=fs.readFileSync(dir+'/king-seat-live.rules','utf8'),candidate=fs.readFileSync('../firestore.rules','utf8');
  if(live!==previous)throw Error('Live rules changed during test');
  if(candidate!==live)await api.releaseFirestoreRulesetFromSource(candidate);
  if(await read()!==candidate)throw Error('Live rules read-back mismatch');
  console.log('Verified scoped live seat rules');
 }
})().catch(e=>{console.error(e.message);process.exitCode=1;});
