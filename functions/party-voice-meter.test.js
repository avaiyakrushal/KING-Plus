'use strict';
const assert = require('node:assert/strict');
const {readFileSync} = require('node:fs');
const {join} = require('node:path');
const {test} = require('node:test');
const {runInNewContext} = require('node:vm');

const source = readFileSync(join(__dirname, '../app/src/main/assets/king_cloudflare_voice_10066.js'), 'utf8');

async function meter({withBinding = true, joinFailures = [], pauseRetry = false} = {}) {
  let voice, connection, timerId = 0;
  let releaseRetry;
  const intervals = new Map(), levels = [], connectionStates = [], retryDelays = [], actions = [];
  const remote = {enabled: true, muted: false, readyState: 'live'};
  const mic = {id: 'local-track', enabled: true, muted: false, readyState: 'live',
    stop() { this.readyState = 'ended'; }};
  const inbound = {id: 'remote-audio', kind: 'audio', type: 'inbound-rtp', mid: '7'};
  const own = {id: 'local-audio', kind: 'audio', type: 'media-source', trackIdentifier: mic.id};
  class FakePeerConnection {
    constructor() {
      connection = this;
      this.iceGatheringState = 'complete';
      this.connectionState = 'new';
      this.stats = [];
    }
    async setRemoteDescription() {
      if (this.connectionState !== 'connected') {
        this.connectionState = 'connected';
        this.onconnectionstatechange();
      }
    }
    async createAnswer() { return {type: 'answer'}; }
    async createOffer() { return {type: 'offer'}; }
    async setLocalDescription(description) { this.localDescription = {toJSON: () => description}; }
    addTransceiver() { return {mid: '9', sender: {getParameters: () => ({})}}; }
    getTransceivers() { return [{mid: '7', receiver: {track: remote}}]; }
    async getStats() { return new Map(this.stats.map(stat => [stat.id, stat])); }
    close() { this.connectionState = 'closed'; }
  }
  const responses = {
    config: {enabled: true}, join: {handle: 'listener'}, tracks: {tracks: [{handle: 'speaker'}]},
    listen: {result: {sessionDescription: {type: 'offer'}},
      bindings: withBinding ? [{mid: '7', handle: 'speaker', uid: 'remote-uid'}] : []},
    answer: {}, publish: {result: {sessionDescription: {type: 'answer'}}}, leave: {}
  };
  const context = {
    RTCPeerConnection: FakePeerConnection,
    navigator: {mediaDevices: {getUserMedia: async () => ({getAudioTracks: () => [mic]})}},
    setInterval: (fn, ms) => { const id = ++timerId; intervals.set(id, {fn, ms}); return id; },
    clearInterval: id => intervals.delete(id),
    setTimeout(fn, ms) {
      if (ms === 18000) return 0;
      retryDelays.push(ms);
      if (pauseRetry) releaseRetry = fn;
      else queueMicrotask(fn);
      return 0;
    },
    clearTimeout: () => {},
    KingVoice: {
      call(id, raw) {
        const {action} = JSON.parse(raw);
        actions.push(action);
        const failure = action === 'join' ? joinFailures.shift() : null;
        if (failure) voice.reply(id, null, 'Voice session unavailable', failure);
        else voice.reply(id, responses[action]);
      },
      state(connected, message) { connectionStates.push({connected, message}); },
      levels(raw) { levels.push(JSON.parse(raw)); }
    }
  };
  voice = runInNewContext(source + '\nKingRtc', context);
  await voice.start('local-uid');
  await new Promise(setImmediate);
  return {voice, levels, remote, inbound, own, retryDelays, actions, connectionStates,
    runNextRetry: () => releaseRetry(),
    async sample(...stats) {
      connection.stats = stats;
      const sampler = [...intervals.values()].find(timer => timer.ms === 160);
      await sampler.fn();
    },
    samplerActive: () => [...intervals.values()].some(timer => timer.ms === 160)};
}

test('the subscribed seat reacts to increasing audio energy and clears on silence', async () => {
  const f = await meter();
  await f.sample({...f.inbound, audioLevel: 0, totalAudioEnergy: 0, totalSamplesDuration: 1});
  assert.equal(f.levels.length, 0);
  await f.sample({...f.inbound, audioLevel: 1, totalAudioEnergy: 0.04, totalSamplesDuration: 2});
  assert.deepEqual(f.levels.at(-1), {'remote-uid': 0.2});
  await f.sample({...f.inbound, audioLevel: 1, totalAudioEnergy: 0.04, totalSamplesDuration: 3});
  assert.deepEqual(f.levels.at(-1), {'remote-uid': 0});
  await f.sample({...f.inbound, audioLevel: 0.4});
  assert.deepEqual(f.levels.at(-1), {'remote-uid': 0.4});
  f.remote.muted = true;
  await f.sample({...f.inbound, audioLevel: 0.4});
  assert.deepEqual(f.levels.at(-1), {'remote-uid': 0});
  f.voice.close();
  assert.equal(f.samplerActive(), false);
});

test('no unbound remote wave, and local speech needs an active published microphone', async () => {
  const f = await meter({withBinding: false});
  await f.sample({...f.inbound, audioLevel: 0.5}, {...f.own, audioLevel: 0.5});
  assert.deepEqual(f.levels, []);
  f.voice.microphone(true, 1);
  await new Promise(setImmediate);
  await f.sample({...f.own, audioLevel: 0.5});
  assert.deepEqual(f.levels.at(-1), {'local-uid': 0.5});
  f.voice.microphone(false, 1);
  await f.sample({...f.own, audioLevel: 0.5});
  assert.deepEqual(f.levels.at(-1), {'local-uid': 0});
  f.voice.close();
});

test('a reconnect retries the previous session slot and starts listener media after it is released', async () => {
  const f = await meter({joinFailures: ['resource-exhausted', 'resource-exhausted']});
  assert.deepEqual(f.retryDelays, [250, 500]);
  assert.equal(f.actions.filter(action => action === 'join').length, 3);
  assert.equal(f.connectionStates.at(-1).connected, true);
  f.voice.close();
  assert.equal(f.actions.includes('leave'), false, 'the native bridge owns server cleanup');
});

test('close cancels a pending join retry and other credentials errors do not retry', async () => {
  const retrying = await meter({joinFailures: ['resource-exhausted'], pauseRetry: true});
  retrying.voice.close();
  retrying.runNextRetry();
  await new Promise(setImmediate);
  assert.equal(retrying.actions.filter(action => action === 'join').length, 1);
  const rejected = await meter({joinFailures: ['permission-denied']});
  assert.deepEqual(rejected.retryDelays, []);
  assert.equal(rejected.connectionStates.at(-1).connected, false);
});
