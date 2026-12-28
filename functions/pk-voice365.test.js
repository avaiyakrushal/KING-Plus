'use strict';
const test=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const {spawn}=require('node:child_process');
const chrome=['/usr/bin/google-chrome','/usr/lib/chromium/chromium'].find(p=>fs.existsSync(p));
test('PK host bridge mixes two live synthetic sources and restores the original senders',{skip:!chrome},async()=>{
  const source=fs.readFileSync(path.join(__dirname,'../app/src/main/assets/king_duo_voice.js'),'utf8');
  const cloud=fs.readFileSync(path.join(__dirname,'../app/src/main/assets/king_cloudflare_voice_10066.js'),'utf8')
    .replace('return {start,reply,microphone,close,setEffect,startPK365,receivePK365,stopPK365};',
      'return {setup(id,s){localUid=id;sender=s;microphoneTrack=s.track;wanted=true;published=true;},startPK365,receivePK365,stopPK365};');
  const profile=fs.mkdtempSync(path.join(require('node:os').tmpdir(),'king-duo-'));
  let finish;
  const result=new Promise(resolve=>{finish=resolve;});
  const server=require('node:http').createServer((req,res)=>{
    if(req.method==='POST'){
      let str='';req.on('data',s=>str+=s);req.on('end',()=>{res.end('ok');finish(str);});return;
    }
    res.setHeader('Content-Type','text/html');
    res.end(`<!doctype html><body><script>
    const peers=[],pcs=[],events=[],outputs=[],originals=[],devices=[];
    const delay=n=>new Promise(resolve=>setTimeout(resolve,n));
    async function verify(){
      for(let i=0;i<2;i++){
        const KingVoice={
          pkSignal:(token,k,t,b)=>setTimeout(()=>peers[1-i].receivePK365(String(1-i),token,k,t,b),0),
          pkState:(token,on)=>events.push([i,on])
        };
        const RTCPeerConnection=class extends window.RTCPeerConnection{
          constructor(){super({iceServers:[]});pcs.push(this);}
        };
        (function(){${source}
        globalThis.pkFactory365=createKingDuo365;})();
        ${cloud}
        const audio=new AudioContext(),tone=audio.createOscillator(),dest=audio.createMediaStreamDestination();
        await audio.resume();tone.frequency.value=i?660:330;tone.connect(dest);tone.start();
        devices.push(audio);
        const track=dest.stream.getAudioTracks()[0];originals[i]=track;
        outputs[i]={track,async replaceTrack(t){this.track=t}};
        KingRtc.setup(String(i),outputs[i]);peers.push(KingRtc);
      }
      for(let i=0;i<2;i++)peers[i].startPK365(String(i),String(1-i),30000);
      for(let j=0;j<60&&events.length<2;j++)await delay(250);
      await delay(1800);
      const energy=await Promise.all(pcs.map(async pc=>{
        const st=[...(await pc.getStats()).values()].find(x=>x.type==='inbound-rtp'&&x.kind==='audio');
        return st?.totalAudioEnergy||0;
      }));
      const mixed=outputs.every((v,i)=>v.track!==originals[i]&&v.track.readyState==='live');
      const live=events.filter(e=>e[1]).length;
      peers[0].stopPK365("0");peers[1].stopPK365("1");await delay(200);
      const restored=outputs.every((v,i)=>v.track===originals[i]&&v.track.readyState==='live');
      for(const device of devices)await device.close();
      return {mixed,restored,events,energy,live};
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
    const data=JSON.parse(await result);console.log('PK voice stats',JSON.stringify(data));
    assert.ifError(data.error);
    assert.equal(data.live,2);assert.ok(data.mixed);assert.ok(data.restored);
    assert.equal(data.energy.length,2);assert.ok(data.energy.every(x=>x>0));
  }finally{
    clearTimeout(timer);server.close();server.closeAllConnections();
    if(child.exitCode===null&&child.signalCode===null){
      const exit=require("node:events").once(child,"close");
      child.kill();await exit;
    }
    await fs.promises.rm(profile,{force:true,recursive:true,maxRetries:8});
  }
});
