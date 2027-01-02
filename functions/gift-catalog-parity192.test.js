'use strict';
const test=require('node:test');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const path=require('node:path');
const {prices,priceFor,MAX_VALUE}=require('./gift-catalog');
function java(file){return fs.readFileSync(path.join(__dirname,'../app/src/main/java/com/kingplus/social',file),'utf8');}
function strings(source,name){
 const m=source.match(new RegExp(name+'\\s*=\\s*\\{([^}]+)\\}'));
 assert.ok(m,name+' array missing');
 return [...m[1].matchAll(/"([^"]+)"/g)].map(x=>x[1]);
}
function numbers(source,name){
 const m=source.match(new RegExp(name+'\\s*=\\s*\\{([^}]+)\\}'));
 assert.ok(m,name+' array missing');
 return m[1].match(/\d+/g).map(Number);
}
test('paid gift prices and identifiers agree in Party, Me and authoritative backend',()=>{
 const catalog=java('KingGiftCatalog10064.java'),party=java('PartyActivity.java');
 const names=strings(catalog,'NAMES'),costs=numbers(catalog,'COSTS');
 assert.equal(names.length,64);
 assert.equal(costs.length,names.length);
 assert.deepEqual(Object.keys(prices),names);
 assert.deepEqual(strings(party,'giftNames').slice(0,64),names);
 assert.deepEqual(numbers(party,'giftCosts').slice(0,64),costs);
 for(let i=0;i<names.length;i++){
  assert.equal(prices[names[i]],costs[i]);
  for(const q of [1,3,9,49,99,499]){
   const total=costs[i]*q, result=priceFor(names[i]+' x'+q);
   if(total>MAX_VALUE)assert.equal(result,null);
   else assert.equal(result.total,total);
  }
 }
});
