'use strict';
const fs=require('node:fs'), crypto=require('node:crypto');
const fromFunctions=require('node:module').createRequire(require('node:path').resolve('package.json'));
fromFunctions('firebase-admin/app').initializeApp({projectId:'king-plus-2f365'});
const service=fromFunctions('firebase-admin/security-rules').getSecurityRules();
const desired=fs.readFileSync('../firestore.rules','utf8');
async function read(){
  const files=(await service.getFirestoreRuleset()).source;
  if(files.length!==1)throw Error('Review multiple rule files');
  return files[0].content;
}
(async()=>{
  const live=await read();
  if(live===desired)return;
  if(crypto.createHash('sha256').update(live).digest('hex')!=='df665bed6fff67dbc718f53d4cbfe2c4760a82808f9cd358756c6ba668d1f84c')
    throw Error('Review live rules that differ from v242 before updating');
  if(process.argv[2]==='apply'){
    await service.releaseFirestoreRulesetFromSource(desired);
    if(await read()!==desired)throw Error('Deployed rules not confirmed');
  }
})().catch(e=>{console.error(e.message);process.exitCode=1});
