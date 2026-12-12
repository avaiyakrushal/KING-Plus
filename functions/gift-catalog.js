'use strict';
// Server-owned KING Plus paid Gift prices. User-controlled cost is NEVER authoritative.
// Only the original noncash-out in-app cosmetic catalog is supported.
const names=[
 'Gold Rose','Love Heart','Diamond Ring','Sweet Kiss','Lucky Star','Birthday Cake','Magic Wand','Coffee Date',
 'Ice Cream','Candy Box','Teddy Bear','Perfume','Gold Teapot','Gold Mask','Luxury Bag','Jeweled Box',
 'Crystal Swan','Royal Throne','Moon Palace','Golden Horse','Golden Eagle','Royal Crown','Super Car','Sport Bike',
 'Yacht','Private Jet','Helicopter','Rocket','Galaxy Ship','Flying Carpet','Royal Castle','Dream Villa',
 'Firework','Party Bus','Music Stage','DJ Booth','Lucky Fish','Peacock','Butterfly','Unicorn',
 'Panda','Tiger','Lionheart Glory','King Lion','White Wolf','Phoenix','King Dragon','Ice Dragon',
 'Super Star','Diamond Rain','Heart Rain','Galaxy','Universe','Aurora','Meteor Shower','Moon Walk',
 'VIP Crown','Emperor Crown','Royal Scepter','Golden Wings','Angel Wings','Fame Trophy','Champion Cup','KING Throne'
];
const costs=[
 50,30,250,20,40,150,120,40,30,20,100,150,180,200,350,450,600,1200,1800,1500,2000,1800,3500,2200,5000,7500,4000,6000,10000,4500,12000,9000,500,2000,2500,3000,250,600,400,1500,500,900,2500,3500,1800,6000,10000,8500,2000,3500,2500,12000,30000,15000,18000,12000,20000,35000,15000,18000,20000,25000,30000,50000
];
if(names.length!==costs.length)throw Error('Server gift catalog is corrupt');
const prices=Object.freeze(Object.fromEntries(names.map((name,i)=>[name,costs[i]])));
const MAX_VALUE=1000000;
const PARTY_FILTER_DURATION_MS=30_000;
const partyFilters=Object.freeze({
 'Universe':'universe',
 'Aurora':'aurora',
 'Meteor Shower':'meteor-shower',
 'Moon Walk':'moon-walk',
 'VIP Crown':'vip-crown',
 'Emperor Crown':'emperor-crown',
});
function partyFilterForGift(giftName){
  return Object.hasOwn(partyFilters,giftName)?partyFilters[giftName]:null;
}
function priceFor(nameAndQuantity){
  if(typeof nameAndQuantity!=='string'||nameAndQuantity.length>100)return null;
  // Client must always specify quantity to prevent ambiguity.
  const match=/^(.+?) x([1-9]|49|99|499)$/.exec(nameAndQuantity);
  if(!match||!Object.hasOwn(prices,match[1]))return null;
  const qty=Number(match[2]), unit=prices[match[1]], total=qty*unit;
  if(!Number.isSafeInteger(total)||total<1||total>MAX_VALUE)return null;
  return Object.freeze({giftName:match[1],quantity:qty,unit,total});
}
module.exports={prices,priceFor,MAX_VALUE,partyFilterForGift,PARTY_FILTER_DURATION_MS};
