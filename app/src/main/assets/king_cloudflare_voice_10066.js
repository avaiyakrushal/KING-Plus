'use strict';
// One serialized media connection per room visit. No API secrets or Firebase tokens in JS.
const KingRtc = (() => {
  let pc, handle, stopped=false, timer, levelTimer, microphoneTrack, sender, wanted=false, seat=-1;
  let queue=Promise.resolve(), serial=0, subscriptionCount=0;
  let micGeneration=0, sampling=false, published=false, localUid;
  const pending=new Map(), sources=new Set(), audio=new Map();
  const remoteBindings=new Map();
  const JOIN_RETRY_DELAYS_MS=[250,500,1000,2000,3000,4000,5000];
  let availableSources=new Set(), lastLevels=new Map(), lastSamples=new Map();

  function sendLevels(levels) {
    const changes=Object.create(null);
    for(const [uid,level] of levels) if(level>0) changes[uid]=level;
    for(const uid of lastLevels.keys()) if(!changes[uid]) changes[uid]=0;
    if(Object.keys(changes).length) KingVoice.levels(JSON.stringify(changes));
    lastLevels=new Map([...levels].filter(([,level])=>level>0));
  }
  function audioLevel(stat, samples) {
    if(Number.isFinite(stat.totalAudioEnergy)&&Number.isFinite(stat.totalSamplesDuration)) {
      samples.set(stat.id,stat);
      const previous=lastSamples.get(stat.id);
      if(previous) {
        const elapsed=stat.totalSamplesDuration-previous.totalSamplesDuration;
        const energy=stat.totalAudioEnergy-previous.totalAudioEnergy;
        return elapsed>0&&energy>0?Math.min(1,Math.sqrt(energy/elapsed)):0;
      }
    }
    if(stat.type==='inbound-rtp'&&stat.packetsReceived===0) return 0;
    return Number.isFinite(stat.audioLevel)?Math.max(0,Math.min(1,stat.audioLevel)):0;
  }
  async function sampleVoiceLevels() {
    if(stopped||sampling||pc?.connectionState!=='connected')return;
    sampling=true;
    const generation=micGeneration;
    try {
      const stats=await pc.getStats();
      if(stopped||pc.connectionState!=='connected')return;
      const receivers=new Map(pc.getTransceivers().map(t=>[t.mid,t.receiver.track]));
      const levels=new Map(),samples=new Map();
      for(const stat of stats.values()) {
        if(stat.kind!=='audio')continue;
        let uid;
        if(stat.type==='media-source'&&published&&wanted&&generation===micGeneration&&
            microphoneTrack?.readyState==='live'&&microphoneTrack.enabled&&
            !microphoneTrack.muted&&(stat.trackIdentifier===microphoneTrack.id||stat.trackIdentifier===mixer?.out.id)) uid=localUid;
        if(stat.type==='inbound-rtp') {
          const binding=remoteBindings.get(stat.mid),track=receivers.get(stat.mid);
          if(binding&&availableSources.has(binding.handle)&&track?.readyState==='live'&&
              track.enabled&&!track.muted) uid=binding.uid;
        }
        if(!uid)continue;
        const level=audioLevel(stat,samples);
        if(level>0)levels.set(uid,Math.max(level,levels.get(uid)||0));
      }
      sendLevels(levels);
      lastSamples=samples;
    } catch(error) {
      // Metering is optional on providers or WebViews without these statistics.
      if(!stopped)sendLevels(new Map());
    } finally {sampling=false;}
  }
  function call(action, data={}) {
    if(stopped) return Promise.reject(Error('Voice closed'));
    return new Promise((resolve,reject)=>{
      const id=String(++serial);
      const timeout=setTimeout(()=>{pending.delete(id);reject(Error('Voice server timed out'));},18000);
      pending.set(id,{resolve,reject,timeout});
      KingVoice.call(id,JSON.stringify({action,handle,...data}));
    });
  }
  function reply(id,result,error,code) {
    const item=pending.get(id);if(!item)return;pending.delete(id);clearTimeout(item.timeout);
    if(error)item.reject(Object.assign(Error(error),{code}));else item.resolve(result);
  }
  function enqueue(fn) {
    queue=queue.then(()=>stopped?undefined:fn()).catch(error=>{
      if(!stopped){mute();KingVoice.state(false,error.message||'Voice connection failed');close();}
    });return queue;
  }
  async function gathered() {
    if(pc.iceGatheringState==='complete')return;
    await new Promise((resolve,reject)=>{
      const timeout=setTimeout(()=>{pc.removeEventListener('icegatheringstatechange',changed);reject(Error('Voice network timed out'));},10000);
      function changed(){if(pc.iceGatheringState==='complete'){
        clearTimeout(timeout);pc.removeEventListener('icegatheringstatechange',changed);resolve();}}
      pc.addEventListener('icegatheringstatechange',changed);changed();
    });
  }
  async function joinVisit(){
    for(let attempt=0;;attempt++){
      try{return await call('join');}
      catch(error){
        if(stopped||error.code!=='resource-exhausted'||attempt>=JOIN_RETRY_DELAYS_MS.length)throw error;
        await new Promise(resolve=>setTimeout(resolve,JOIN_RETRY_DELAYS_MS[attempt]));
      }
    }
  }
  async function start(uid) {
    localUid=uid;
    enqueue(async()=>{
      const config=await call('config');
      if(!config.enabled)throw Error(config.message||'Cloudflare setup is pending');
      handle=(await joinVisit()).handle;
      if(stopped)return;
      pc=new RTCPeerConnection({iceServers:[{urls:'stun:stun.cloudflare.com:3478'}]});
      pc.onconnectionstatechange=()=>{
        if(stopped)return;
        if(pc.connectionState==='connected') {
          KingVoice.state(true,'Cloudflare voice connected');
          if(!levelTimer)levelTimer=setInterval(sampleVoiceLevels,160);
        }
        if(['failed','disconnected','closed'].includes(pc.connectionState)){
          mute();KingVoice.state(false,'Voice disconnected • tap to reconnect');close();
        }
      };
      pc.ontrack=event=>{
        const element=document.createElement('audio');element.autoplay=true;
        element.srcObject=new MediaStream([event.track]);document.body.appendChild(element);
        audio.set(event.transceiver.mid,element);
        element.play().catch(()=>{KingVoice.state(false,'Audio playback blocked • reconnect voice');close();});
      };
      await sync();
      timer=setInterval(()=>enqueue(sync),3000);
    });
  }
  // Only the two consenting hosts exchange their unmixed local track. Room listeners
  // receive a mix from their own host, never an incoming room feed sent back out.
  let link365=null;
  function stopPK365(token) {
    const link=link365;
    if(!link||token!==link.token)return;
    link365=null;
    clearTimeout(link.timeout);
    link.duo.close();
    if(link.out){link.out.enabled=false;link.out.stop();}
    if(link.ctx)link.ctx.close().catch(()=>{});
    if(!stopped&&wanted&&sender&&microphoneTrack&&sender.track===link.out)
      sender.replaceTrack(link.local).catch(()=>{if(!stopped)mute();});
    KingVoice.pkState(token,false);
  }
  async function mix365(link,remote){
    if(link365!==link||!wanted||stopped)return;
    const ctx=link.ctx=new AudioContext();
    try {
      await ctx.resume();
      if(link365!==link||!wanted||ctx.state!=='running')throw Error('Stopped');
      const dest=ctx.createMediaStreamDestination(),limiter=ctx.createDynamicsCompressor();
      for(const track of [link.local,remote]){
        const input=ctx.createMediaStreamSource(new MediaStream([track]));
        input.connect(limiter);
      }
      limiter.connect(dest);
      link.out=dest.stream.getAudioTracks()[0];
      await sender.replaceTrack(link.out);
      if(link365!==link||!wanted||stopped){link.out.stop();return;}
      remote.onended=()=>stopPK365(link.token);
      link.mixed=true;
      if(link.connected)KingVoice.pkState(link.token,true);
    } catch(e){stopPK365(link.token);}
  }
  function startPK365(token,peer,ms){
    if(stopped||link365||!wanted||!published||!sender?.track||sender.track.readyState!=='live'||ms<=0){
      KingVoice.pkState(token,false);return;
    }
    const link=link365={token,local:sender.track};
    const bridge={
      signal:(key,target,box)=>{if(link365===link)KingVoice.pkSignal(token,key,target,box);},
      state:on=>{
        if(link365!==link)return;
        if(!on){stopPK365(token);return;}
        link.connected=true;
        if(link.mixed)KingVoice.pkState(token,true);
      }
    };
    link.duo=globalThis.pkFactory365(bridge,{
      source:()=>link365===link&&wanted&&!stopped?link.local.clone():null,
      incoming:track=>mix365(link,track)
    });
    link.timeout=setTimeout(()=>stopPK365(token),Math.min(180000,ms));
    link.duo.hear(true);
    link.duo.start(localUid,peer,token);
    link.duo.microphone(true);
  }
  function receivePK365(token,...args){
    if(link365&&link365.token===token)link365.duo.receive(...args);
  }

  let mixer=null;
  function releaseMixer(){
    const m=mixer;mixer=null;
    if(!m)return;
    m.out.enabled=false;m.out.stop();
    if(m.osc)m.osc.stop();
    m.ctx.close().catch(()=>{});
  }
  async function effect(mode,volume){
    if(link365||!wanted||stopped||!sender||!microphoneTrack||!Number.isInteger(mode)||mode<0||mode>3||
        !Number.isFinite(volume)||volume<0||volume>1)return false;
    const raw=microphoneTrack;
    if(mode===0&&volume===1){
      await sender.replaceTrack(raw);
      if(raw!==microphoneTrack||!wanted||stopped)return false;
      releaseMixer();return true;
    }
    const ctx=new AudioContext();
    let out,osc;
    try{
      await ctx.resume();
      if(ctx.state!=='running'||raw!==microphoneTrack||!wanted||stopped)throw Error('Inactive');
      const input=ctx.createMediaStreamSource(new MediaStream([raw]));
      const destination=ctx.createMediaStreamDestination(),level=ctx.createGain();
      level.gain.value=volume;
      if(mode===1){
        const radio=ctx.createBiquadFilter();radio.type='bandpass';
        radio.frequency.value=1350;radio.Q.value=.75;input.connect(radio);radio.connect(level);
      }else if(mode===2){
        const mod=ctx.createGain();mod.gain.value=0;osc=ctx.createOscillator();
        osc.frequency.value=64;osc.connect(mod.gain);osc.start();
        input.connect(mod);mod.connect(level);
      }else if(mode===3){
        const echo=ctx.createDelay(),wet=ctx.createGain();echo.delayTime.value=.18;wet.gain.value=.28;
        input.connect(level);input.connect(echo);echo.connect(wet);wet.connect(level);
      }else input.connect(level);
      const limiter=ctx.createDynamicsCompressor();
      level.connect(limiter);limiter.connect(destination);
      out=destination.stream.getAudioTracks()[0];
      await sender.replaceTrack(out);
      if(!wanted||stopped||raw!==microphoneTrack)throw Error('Muted');
      releaseMixer();mixer={ctx,out,osc};return true;
    }catch(e){
      if(out)out.stop();if(osc)osc.stop();await ctx.close();return false;
    }
  }
  function setEffect(token,mode,volume){
    enqueue(async()=>{
      let ok=false;try{ok=await effect(mode,volume);}catch(e){}
      if(!stopped)KingVoice.applied(token,ok);
    });
  }
  function mute(){if(link365)stopPK365(link365.token);releaseMixer();if(microphoneTrack){microphoneTrack.enabled=false;microphoneTrack.stop();microphoneTrack=null;}}
  function microphone(allowed,nextSeat){
    if(wanted===!!allowed&&seat===nextSeat)return;
    if(link365)stopPK365(link365.token);
    wanted=!!allowed;seat=nextSeat;
    const generation=++micGeneration;
    if(!wanted)mute();
    enqueue(async()=>{
      if(!wanted||!pc)return;
      const stream=await navigator.mediaDevices.getUserMedia({audio:{echoCancellation:true,
        noiseSuppression:true,autoGainControl:true},video:false});
      const track=stream.getAudioTracks()[0];
      if(stopped||!wanted||generation!==micGeneration){track.stop();return;}
      releaseMixer();if(microphoneTrack)microphoneTrack.stop();microphoneTrack=track;
      if(sender){await sender.replaceTrack(track);return;}
      const transceiver=pc.addTransceiver(track,{direction:'sendonly'});sender=transceiver.sender;
      const parameters=sender.getParameters();
      if(parameters.encodings&&parameters.encodings.length){parameters.encodings[0].maxBitrate=32000;
        await sender.setParameters(parameters);}
      await pc.setLocalDescription(await pc.createOffer());await gathered();
      const response=await call('publish',{seat,mid:transceiver.mid,description:pc.localDescription.toJSON()});
      if(stopped)return;
      await pc.setRemoteDescription(response.result.sessionDescription);
      published=true;
      if(!wanted)mute();
    });
  }
  async function sync(){
    if(!pc||stopped)return;
    const result=await call('tracks');
    availableSources=new Set(result.tracks.map(t=>t.handle));
    const fresh=result.tracks.map(t=>t.handle).filter(h=>!sources.has(h));
    if(!fresh.length)return;
    // Bounded track accumulation: require a fresh session rather than leaking transceivers indefinitely.
    if(subscriptionCount+fresh.length>32)throw Error('Voice connection needs refresh • tap to reconnect');
    for(let offset=0;offset<fresh.length;offset+=12) {
      const batch=fresh.slice(offset,offset+12);
      const response=await call('listen',{sources:batch});
      for(const binding of response.bindings||[]) {
        if(batch.includes(binding.handle)&&typeof binding.uid==='string')remoteBindings.set(binding.mid,binding);
      }
      await pc.setRemoteDescription(response.result.sessionDescription);
      await pc.setLocalDescription(await pc.createAnswer());await gathered();
      await call('answer',{description:pc.localDescription.toJSON()});
    }
    fresh.forEach(h=>sources.add(h));subscriptionCount+=fresh.length;
  }
  function close(){
    if(stopped)return;stopped=true;clearInterval(timer);clearInterval(levelTimer);mute();
    sendLevels(new Map());lastSamples.clear();remoteBindings.clear();availableSources.clear();
    if(pc){pc.ontrack=null;pc.onconnectionstatechange=null;pc.close();}
    audio.forEach(element=>{element.pause();element.srcObject=null;element.remove();});audio.clear();
    pending.forEach(item=>{clearTimeout(item.timeout);item.reject(Error('Voice closed'));});pending.clear();
    // The Android bridge owns the server leave request and can retry after this WebView is destroyed.
  }
  return {start,reply,microphone,close,setEffect,startPK365,receivePK365,stopPK365};
})();
