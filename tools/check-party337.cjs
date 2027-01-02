const fs=require('node:fs'), path=require('node:path');
const req=require('node:module').createRequire(path.resolve('functions/package.json'));
req('firebase-admin/app').initializeApp({projectId:'king-plus-2f365'});
const service=req('firebase-admin/security-rules').getSecurityRules();
(async()=>{
 const active=await service.getFirestoreRuleset();
 if(active.source.length!==1)throw Error('Multiple sources');
 fs.writeFileSync('firestore.rules',active.source[0].content);
 console.log('Testing active rules in emulator only');
})().catch(e=>{console.error(e.message);process.exitCode=1});
