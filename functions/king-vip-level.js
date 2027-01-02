'use strict';
// Cumulative verified recharge Diamonds only; balances and historical totals are unchanged.
const MAX_VIP=30;
const VIP_THRESHOLDS=Object.freeze([0,500,1500,3500,7000,13000,22000,36000,56000,85000,125000,180000,250000,300000,350000,400000,460000,530000,600000,690000,790000,900000,1020000,1150000,1300000,1460000,1630000,1800000,2000000,2240000,2500000]);
function threshold(vip){return Number.isInteger(vip)&&vip>0?VIP_THRESHOLDS[Math.min(MAX_VIP,vip)]:0;}
function levelFromVerifiedSpend(raw){if(!Number.isSafeInteger(raw)||raw<0)return 0;let level=0;while(level<MAX_VIP&&raw>=threshold(level+1))level++;return level;}
function svipFor(vip){return Number.isInteger(vip)?Math.floor(Math.max(0,Math.min(MAX_VIP,vip))/3):0;}
module.exports={MAX_VIP,VIP_THRESHOLDS,threshold,levelFromVerifiedSpend,svipFor};
