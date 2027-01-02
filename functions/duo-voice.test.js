'use strict';
const test=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const {spawn}=require('node:child_process');
const chrome=['/usr/bin/google-chrome','/usr/lib/chromium/chromium'].find(p=>fs.existsSync(p));
test('two real WebRTC peers exchange synthetic mic audio, mute independently and resume',{skip:!chrome},async()=>{
  const source=fs.readFileSync(path.join(__dirname,'../app/src/main/assets/king_duo_voice.js'),'utf8');
  const profile=fs.mkdtempSync(path.join(require('node:os').tmpdir(),'king-duo-'));
  let finish;
  const result=new Promise(resolve=>{finish=resolve;});
  const server=require('node:http').createServer((req,res)=>{
    if(req.method==='POST'){
      let str='';req.on('data',s=>str+=s);req.on('end',()=>{res.end('ok');finish(str);});return;
    }
    res.setHeader('Content-Type','text/html');
    res.end(`<!doctype html><body><script>
    const peers=[],pcs=[],events=[];
    const delay=n=>new Promise(resolve=>setTimeout(resolve,n));
    const stats=()=>Promise.all(pcs.map(async pc=>{
      const inbound=[...(await pc.getStats()).values()].find(x=>x.type==='inbound-rtp'&&x.kind==='audio');
      return [pc.connectionState,inbound?.totalAudioEnergy||0,pc.getSenders()[0]?.track?.readyState];
    }));
    async function verify(){
      for(let i=0;i<2;i++){
        const KingVoice={signal:(key,target,box)=>setTimeout(()=>peers[1-i].receive(String(i),key,target,box),0),
          state:(ok,msg)=>events.push([i,ok,msg])};
        const RTCPeerConnection=class extends window.RTCPeerConnection{
          constructor(){super({iceServers:[]});pcs[i]=this;}
        };
        ${source}
        peers.push(KingRtc);
      }
      for(let i=0;i<2;i++){
        peers[i].start(String(i),String(1-i),String(i));
        peers[i].hear(true);peers[i].microphone(true);
      }
      for(let j=0;j<80&&events.length<2;j++)await delay(250);
      await delay(3000);
      const both=await stats();
      peers[0].microphone(false);await delay(2200);const muted=await stats();
      peers[0].microphone(true);await delay(3000);const resumed=await stats();
      peers.forEach(p=>p.close());
      return {both,muted,resumed,events};
    }
    verify().catch(e=>({error:String(e),events})).then(data=>fetch('/',{method:'POST',body:JSON.stringify(data)}));
    </script></body>`);
  });
  await new Promise(resolve=>server.listen(0,'127.0.0.1',resolve));
  const child=spawn(chrome,['--headless','--disable-gpu','--disable-dev-shm-usage','--no-first-run',
    '--use-fake-device-for-media-stream','--use-fake-ui-for-media-stream','--autoplay-policy=no-user-gesture-required',
    '--user-data-dir='+profile,'http://127.0.0.1:'+server.address().port],{stdio:'ignore'});
  const timer=setTimeout(()=>finish('{"error":"voice test timed out"}'),42000);
  child.on('exit',code=>finish(JSON.stringify({error:'Chrome exited '+code})));
  try{
    const data=JSON.parse(await result);console.log('Duo voice stats',JSON.stringify(data));
    assert.ifError(data.error);
    const {both,muted,resumed}=data;
    assert.equal(both.length,2);
    assert.ok(both.every(row=>row[0]==='connected'&&row[1]>0&&row[2]==='live'));
    assert.equal(muted[0][2],'ended');
    assert.ok(muted[0][1]>both[0][1]);
    assert.ok(resumed.every((row,i)=>row[1]>muted[i][1]&&row[2]==='live'));
  }finally{
    clearTimeout(timer);server.close();server.closeAllConnections();
    if(child.exitCode===null&&child.signalCode===null){
      const exit=require("node:events").once(child,"close");
      child.kill();await exit;
    }
    await fs.promises.rm(profile,{force:true,recursive:true,maxRetries:8});
  }
});
