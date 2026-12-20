const fs=require('node:fs'), path=require('node:path');
const req=require('node:module').createRequire(path.resolve('functions/package.json'));
req('firebase-admin/app').initializeApp({projectId:'king-plus-2f365'});
const service=req('firebase-admin/security-rules').getSecurityRules();
const beforePath=path.join(process.env.RUNNER_TEMP,'emoji336-before.rules');
const file='firestore.rules';
const oldGate="return (!(token in ['[live:202]','[live:203]','[live:204]']) || cpPeer236() != null) && standardEmoji236(token);";
const header='    function partyEmojiAllowed(token) {';
function patch(source){
 const trusted=fs.readFileSync('tools/emoji336-scope.txt','utf8');
 const gate=header+'\n      '+oldGate+'\n    }';
 if(source.includes(trusted))return source;
 if(source.split(gate).length!==2){
  console.log("Unmatched gate. Read-only emulator verification.");
  const mark=source.indexOf("function partyEmojiAllowed(");
  if(mark>=0)console.log("Public token check:",source.slice(mark,source.indexOf("\n    }",mark)+6).slice(0,1350));
  console.log("Base ID:",require("node:crypto").createHash("sha256").update(source).digest("hex"));
  return source;
 }
 if(!source.includes('match /king_vip_identity_grants/{uid} {\n      allow read: if signedIn();\n      allow write: if false;')||
    !source.includes('match /king_vip_number_registry/{number} {\n      allow get: if signedIn();\n      allow list, create, update, delete: if false;'))
     throw Error('Owner registry policy differs. Nothing changed.');
 return source.replace(gate,()=>trusted);
}
(async()=>{
 const active=await service.getFirestoreRuleset();
 if(active.source.length!==1)throw Error('Multiple sources');
 const before=active.source[0].content;
 const candidate=patch(before);
 if(process.argv[2]==='prepare'){
   fs.writeFileSync(beforePath,before);fs.writeFileSync(file,candidate);return;
 }
 if(process.argv[2]!=='apply'||before!==fs.readFileSync(beforePath,'utf8')||candidate!==fs.readFileSync(file,'utf8'))throw Error('Live rules or tested file changed');
 if(candidate!==before)throw Error('Read-only comparison expected');
 if((await service.getFirestoreRuleset()).source[0].content!==candidate)throw Error('Readback mismatch');
 console.log('Verified unchanged live rules');
})().catch(e=>{console.error(e.message);process.exitCode=1});
