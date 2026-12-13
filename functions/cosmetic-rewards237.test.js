'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const {threshold,levelFromVerifiedSpend,svipFor}=require('./king-vip-level');
const {levelFor}=require('./daily-checkin-service');
const {eligible}=require('./cosmetic-rewards237');
test('VIP boundaries, cap and SVIP milestones',()=>{for(let n=1;n<=30;n++){assert.equal(levelFromVerifiedSpend(threshold(n)),n);assert.equal(levelFromVerifiedSpend(threshold(n)-1),n-1);assert.equal(svipFor(n),Math.floor(n/3));}assert.equal(levelFromVerifiedSpend(1000000000),30);assert.equal(levelFor(1000000000),60);assert.equal(threshold(30),2500000);});
test('server reward ownership and unknown fields',()=>{assert.equal(eligible('equippedFrame','VIP Royal 30',60,29),false);assert.equal(eligible('equippedFrame','SVIP Royal 10',60,30),true);assert.equal(eligible('equippedFrame','User Royal 60',59,30),false);assert.equal(eligible('equippedFrame','User Royal 61',60,30),false);assert.equal(eligible('vipLevel','30',60,30),false);assert.equal(eligible('chatBubble','Royal Gold',60,3),false);assert.equal(eligible('chatBubble','Royal Gold',1,4),true);});
