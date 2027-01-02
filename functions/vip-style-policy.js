'use strict';
const names={white:1000,yellow:1100,red:1200,cyan:1250,royal_blue:1300,rose:1350,emerald:1400,violet:1450,silver:1500,gold:1800,shine:2200,pulse:2500,mixed:3000};
const frames={luna:100,lotus:150,aurora:200,phoenix:250,orbit:300,peacock:350,solstice:400,imperial:500};
const COLORS=Object.fromEntries(Object.keys(names).map((k,i)=>[k,'#'+'FFFFFF FFED36 FF4545 4DD0E1 448AFF F06292 40C987 B388FF D7DBE5 FFD54F FFF1AC FF5353 FF72CB'.split(' ')[i]]));
const validPremiumNumber=v=>typeof v==='string'&&/^\d{6}$/.test(v)&&Number(v)>1;
function numberINR(v){
 if(!validPremiumNumber(v))return null;
 const n=Number(v);
 if(n<10)return 27000-n*1000;
 if(n<100)return 10000;
 if(n<1000)return 8000;
 if(/^(\d)\1{5}$/.test(v))return [0,15000,14000,13500,12000,14500,15500,20000,18000,16000][v[0]];
 if('0123456789'.includes(v)||'9876543210'.includes(v))return 9000;
 if(/(\d)\1{4}/.test(v))return 7500;
 if(/^(\d\d)\1\1$/.test(v))return 6500;
 if(/^(\d{3})\1$/.test(v))return 6000;
 if(/(\d)\1{3}/.test(v))return 5500;
 if(v===v.split('').reverse().join(''))return 5000;
 if(/^(\d)\1(\d)\2(\d)\3$/.test(v))return 4500;
 return /(\d)\1{2}/.test(v)?3500:2500;
}
const validColor=v=>typeof v==='string'&&Object.hasOwn(names,v);
const validFrame=v=>typeof v==='string'&&Object.hasOwn(frames,v);
function priceFor(c,p,s){
 if(!c||c.enabled!==true||c.paymentMode!=='verified_diamonds')return null;
 const price=p==='vip_number'?numberINR(s):p==='paid_frame'&&validFrame(s)?frames[s]:p==='name_color'&&validColor(s)?names[s]:null;
 return price?price*10:null;
}
const validOperationId=id=>typeof id==='string'&&/^[a-zA-Z0-9_-]{8,80}$/.test(id);
module.exports={COLORS,validPremiumNumber,validColor,validFrame,priceFor,validOperationId,numberINR,names,frames};
