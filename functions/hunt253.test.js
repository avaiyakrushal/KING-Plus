const test=require('node:test'),assert=require('node:assert/strict');
const {settle,create}=require('./hunt253');
test('all practice multipliers settle once, never before draw',()=>{
 [5,5,5,5,10,15,25,45].forEach((m,animal)=>{
  const a={balance:990,pending:{round:7,animal,stake:10}};
  settle(a,7,true,animal);assert.equal(a.balance,990);
  settle(a,7,false,animal);settle(a,8,true,animal);
  assert.equal(a.balance,990+10*m);assert.equal(a.pending,null);
 });
 const lost={balance:990,pending:{round:6,animal:2,stake:10}};
 settle(lost,7,true,1);assert.equal(lost.balance,990);assert.equal(lost.last.award,0);
});
test('invalid room denied before any database action',async()=>{
 const fn=create({db:{},HttpsError:Error,requireAuth:()=> 'u'});
 await assert.rejects(fn({data:{roomId:'bad/path',action:'pick'}}),/invalid-argument/);
});