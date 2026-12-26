'use strict';
const {test}=require('node:test');const assert=require('node:assert/strict');const {transition,shoot,initial}=require('./carrom-online162');
const input={position:.5,x:.5,y:.5,power:1};
test('server replays actual trajectory, not client supplied frames; bounded Firestore size',()=>{
 let s=transition(null,'alice','join',{},['alice']);s=transition(s,'bob','join',{},['alice','bob']);
 const req={...input,revision:s.revision,frames:['fake']};const next=transition(s,'alice','shoot',req,['alice','bob']);
 const f=next.lastShot.frames;assert.ok(f.length>=2&&f.length<=92);assert.ok(Buffer.byteLength(JSON.stringify(f))<50000);
 assert.deepEqual(next.game,shoot(s.game,input));assert.notDeepEqual(f,['fake']);assert.equal(f[0].split(',')[57],'5000');
 assert.equal(f[0].split(',')[58],'8200');assert.ok(f.some(x=>x.split(',')[58]!=='8200'));
 for(const row of f){const v=row.split(',').map(Number);assert.equal(v.length,60);v.forEach((n,i)=>assert.ok(Number.isInteger(n)&&(i%3===2?[0,1].includes(n):n>=0&&n<=10000)));}
 assert.deepEqual(transition(s,'alice','shoot',req,['alice','bob']).lastShot.frames,f);
});
test('50 sequential server shots have valid replay and authoritative scoring',()=>{
 let g=initial();for(let i=0;i<50&&!g.finished;i++){
 let result,trace;for(let k=0;k<13;k++){trace=[];try{result=shoot(g,{position:Math.min(.83,.17+k*.055),x:.2+.06*(i%11),y:g.turn===0?.25:.75,power:.9},f=>trace.push(f));break;}catch(e){if(!/Illegal shot/.test(e.message))throw e;}}
 assert.ok(result);assert.ok(trace.length>=2&&trace.length<=92);assert.equal(result.shots,g.shots+1);for(const row of trace){let a=row.split(',').map(Number);assert.equal(a.length,60);assert.ok(a.every((n,j)=>Number.isInteger(n)&&(j%3===2?n===0||n===1:n>=0&&n<=10000)));}g=result;
 }
});
