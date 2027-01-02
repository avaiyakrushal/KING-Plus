'use strict';
// Each visit advertises a fresh public key. Only the selected peer can read the ICE/SDP.
function createKingDuo365(KingVoice,shared){
  let pc, pair, pub, remote, key, uid, peer, token, theirToken, audio, sender, track;
  let closed=false, wanted=false, generation=0, accepted=false, offered=false, audible=false;
  let queue=Promise.resolve(),meter,reading=false;
  async function levels(){
    if(closed||reading||!pc||typeof KingVoice.levels!=='function')return;
    reading=true;
    try{
      const report=await pc.getStats(), out=Object.create(null);
      if(closed)return;
      out[uid]=0;out[peer]=0;
      report.forEach(stat=>{
        if(stat.kind!=='audio'||!Number.isFinite(stat.audioLevel))return;
        const value=Math.min(1,Math.max(0,stat.audioLevel));
        if(stat.type==='inbound-rtp'&&audible)out[peer]=value;
        if(stat.type==='media-source'&&wanted&&track&&stat.trackIdentifier===track.id)out[uid]=value;
      });
      KingVoice.levels(JSON.stringify(out));
    }catch(_){/* Keep the call active if voice meters are unsupported. */}
    finally{reading=false;}
  }
  const encode=b=>btoa(String.fromCharCode(...new Uint8Array(b)));
  const decode=s=>Uint8Array.from(atob(s),c=>c.charCodeAt(0));
  function fail(){
    if(!closed){close();KingVoice.state(false,'Direct voice failed • retry or change network');}
  }
  function run(fn){queue=queue.then(()=>closed?undefined:fn()).catch(fail);return queue;}
  function start(me,other,id){
    uid=me;peer=other;token=id;
    return run(async()=>{
      pair=await crypto.subtle.generateKey({name:'ECDH',namedCurve:'P-256'},false,['deriveKey']);
      pub=encode(await crypto.subtle.exportKey('raw',pair.publicKey));
      if(!closed)KingVoice.signal(pub,'','');
    });
  }
  function mute(){if(track){track.enabled=false;track.stop();track=null;}}
  async function capture(ticket){
    if(!sender||!wanted||track||ticket!==generation||closed)return;
    if(shared){
      const copy=shared.source();
      if(!copy||closed||!wanted||ticket!==generation){if(copy)copy.stop();return;}
      track=copy;await sender.replaceTrack(copy);return;
    }
    let stream;try{stream=await navigator.mediaDevices.getUserMedia({video:false,audio:{
      echoCancellation:true,autoGainControl:true,noiseSuppression:true}});}catch(error){if(closed||!wanted||ticket!==generation)return;throw error;}
    const t=stream.getAudioTracks()[0];
    if(closed||!wanted||ticket!==generation){t.stop();return;}
    track=t;await sender.replaceTrack(t);
  }
  function microphone(on){
    if(wanted===on||closed)return;
    wanted=on;const ticket=++generation;
    if(!on)mute();else run(()=>capture(ticket));
  }
  function hear(on){audible=on;if(audio){audio.muted=!on;if(on&&audio.paused)audio.play().catch(fail);}}
  async function send(desc){
    await pc.setLocalDescription(desc);
    if(pc.iceGatheringState!=='complete')await new Promise(resolve=>{
      const timer=setTimeout(resolve,8000);
      pc.onicegatheringstatechange=()=>{
        if(pc.iceGatheringState==='complete'){clearTimeout(timer);resolve();}
      };
    });
    if(closed)return;
    const iv=crypto.getRandomValues(new Uint8Array(12));
    const data=new TextEncoder().encode(JSON.stringify(pc.localDescription.toJSON()));
    const cipher=await crypto.subtle.encrypt({name:'AES-GCM',iv},key,data);
    if(!closed)KingVoice.signal(pub,theirToken,encode(iv)+encode(cipher));
  }
  function receive(id,publicKey,target,payload){
    return run(async()=>{
      if(!remote){
        remote=publicKey;theirToken=id;
        const other=await crypto.subtle.importKey('raw',decode(remote),{name:'ECDH',namedCurve:'P-256'},false,[]);
        key=await crypto.subtle.deriveKey({name:'ECDH',public:other},pair.privateKey,{name:'AES-GCM',length:256},false,['encrypt','decrypt']);
        if(closed)return;
        pc=new RTCPeerConnection({iceServers:[{urls:['stun:stun.cloudflare.com:3478','stun:stun.l.google.com:19302']}]});
        pc.onconnectionstatechange=()=>{
          if(closed)return;
          if(pc.connectionState==='connected'){
            KingVoice.state(true,'Two-person voice connected');
            if(!meter)meter=setInterval(levels,180);
          }
          if(pc.connectionState==='failed')fail();
          if(pc.connectionState==='disconnected')setTimeout(()=>{if(!closed&&pc.connectionState==='disconnected')fail();},5000);
        };
        pc.ontrack=e=>{
          if(e.track.kind!=='audio'||audio)return;
          if(shared)shared.incoming(e.track);
          audio=document.createElement('audio');audio.autoplay=true;audio.muted=!audible;
          audio.srcObject=new MediaStream([e.track]);document.body.appendChild(audio);audio.play().catch(fail);
        };
      }
      if(theirToken!==id||remote!==publicKey)return fail();
      if(uid<peer&&!offered){
        offered=true;sender=pc.addTransceiver('audio',{direction:'sendrecv'}).sender;
        await send(await pc.createOffer());
      }
      if(accepted||target!==token||!payload||closed)return;
      const plain=await crypto.subtle.decrypt({name:'AES-GCM',iv:decode(payload.slice(0,16))},key,decode(payload.slice(16)));
      const desc=JSON.parse(new TextDecoder().decode(plain));
      if(desc.type!==(uid<peer?'answer':'offer')||!/^m=audio /m.test(desc.sdp)||/^m=(?!audio )/m.test(desc.sdp))return fail();
      accepted=true;await pc.setRemoteDescription(desc);
      if(uid>peer){
        const transceiver=pc.getTransceivers()[0];
        transceiver.direction='sendrecv';sender=transceiver.sender;
        await send(await pc.createAnswer());
      }
      await capture(generation);
    });
  }
  function close(){
    closed=true;clearInterval(meter);++generation;mute();
    if(pc)pc.close();
    if(audio){audio.pause();audio.srcObject=null;audio.remove();}
  }
  return {start,microphone,receive,hear,close};
}
const KingRtc=createKingDuo365(KingVoice);
