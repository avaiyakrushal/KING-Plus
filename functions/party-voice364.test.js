'use strict';
const test=require('node:test'),assert=require('node:assert/strict'),vm=require('node:vm'),fs=require('node:fs');
const text=fs.readFileSync(__dirname+'/../app/src/main/assets/king_cloudflare_voice_10066.js','utf8');
function fixture(){
  let track,osc=0,closed=0,stops=0;
  const node=()=>({connect(){},gain:{},frequency:{},Q:{},delayTime:{}});
  const raw={id:'mic',stop(){stops++}};
  class AudioContext {
    state='running';async resume(){} async close(){closed++}
    createBiquadFilter(){return node()} createGain(){return node()} createDynamicsCompressor(){return node()}
    createDelay(){return node()} createMediaStreamSource(){return node()}
    createMediaStreamDestination(){return {stream:{getAudioTracks:()=>[{stop(){stops++}}]}}}
    createOscillator(){return {...node(),start(){osc++},stop(){osc--}}}
  }
  const api=vm.runInNewContext(text.replace('return {start,reply,microphone,close,setEffect,startPK365,receivePK365,stopPK365};',
    'return {effect,mute,connect(){wanted=true;microphoneTrack=raw;sender=mock;}};')+'\nKingRtc',
    {AudioContext,MediaStream:class {},raw,mock:{async replaceTrack(t){track=t}}});
  return {api,raw,read:()=>({track,osc,closed,stops})};
}
test('no effect can enable a mic, robot switches to dry and mute releases the input',async()=>{
  const {api,raw,read}=fixture();
  assert.equal(await api.effect(2,.5),false);
  api.connect();
  assert.equal(await api.effect(2,.5),true);
  assert.equal(read().osc,1);assert.notEqual(read().track,raw);
  assert.equal(await api.effect(0,1),true);
  assert.equal(read().track,raw);assert.equal(read().osc,0);
  api.mute();assert.equal(read().stops,2);
  assert.equal(await api.effect(1,1),false);
});
test('radio, echo and gain release each prior graph and reject invalid settings',async()=>{
  const {api,read}=fixture();api.connect();
  for(const m of [1,3,0])assert.equal(await api.effect(m,.7),true);
  assert.equal(await api.effect(4,.5),false);assert.equal(await api.effect(2,1.1),false);
  assert.equal(read().closed,2);api.mute();assert.equal(read().closed,3);assert.equal(read().stops,4);
});
