'use strict';
const {levelFromVerifiedSpend,threshold,svipFor}=require('./king-vip-level');
// Never copy a private balance or exact paid amount into the public badge document.
// Read the latest wallet inside the transaction even for delayed or replayed events.
async function syncWalletVip(db,uid){
  const wallet=db.collection('wallets').doc(uid);
  const rank=db.collection('king_public_prestige').doc(uid);
  return db.runTransaction(async tx=>{
    const w=await tx.get(wallet);
    const total=w.get('rechargeDiamondsTotal');
    if(!Number.isSafeInteger(total)||total<0||total>1000000000)return {updated:false};
    const vipLevel=levelFromVerifiedSpend(total);
    const prior=await tx.get(rank);
    if(!prior.exists&&!vipLevel)return {updated:false};
    const badge={vipLevel,nobleLevel:svipFor(vipLevel),rechargeTotal:threshold(vipLevel)};
    if(Object.entries(badge).every(([key,val])=>prior.get(key)===val))return {updated:false};
    tx.set(rank,badge,{merge:true});
    return {updated:true};
  });
}
module.exports={syncWalletVip};
