'use strict';
const crypto = require('node:crypto');
const {hasMemberFollowGrant} = require('./room-follow-admission');
const {priceFor,partyFilterForGift,PARTY_FILTER_DURATION_MS} = require('./gift-catalog');
const {applyGiftDebit, applyGiftReception} = require('./recharge-policy');
class GiftError extends Error { constructor(code,message){ super(message); this.code=code; } }
const id = value => typeof value==='string' && /^[A-Za-z0-9_-]{1,128}$/.test(value);
async function holdsPartySeat(tx,room,roomDoc,targetUid){
  const storedCapacity=roomDoc.get('maxSeats');
  const capacity=storedCapacity===undefined ? 8 : storedCapacity;
  const regular=[8,10,12].includes(capacity);
  const console=roomDoc.get('hostConsoleEnabled')===true&&roomDoc.get('ownerUid')===targetUid;
  const seats=await tx.get(room.collection('seats').where('uid','==',targetUid));
  return seats.docs.some(seat=>{
    const number=Number(seat.id);
    return String(number)===seat.id&&Number.isInteger(number)&&number>=1
      &&((regular&&number<=capacity)||(console&&number===13));
  });
}
function createGiftService({db,timestamp}) {
  return async ({senderUid,targetUid,giftName,cost,requestId,roomId=null,unlimitedSender=false,
    filterOnly=false}) => {
    const gift = priceFor(giftName);
    if(!id(senderUid)||!id(targetUid)||senderUid===targetUid||!id(requestId)||
       (roomId!==null&&!id(roomId))||!gift||cost!==gift.total)
      throw new GiftError('invalid-argument','Choose a valid recipient, gift and quantity.');
    const filterId = roomId===null ? null : partyFilterForGift(gift.giftName);
    if(filterOnly&&!filterId)
      throw new GiftError('invalid-argument','Choose a filter from the Party gift catalog.');
    const digest=crypto.createHash('sha256').update(senderUid+'\0'+requestId).digest('hex');
    const giftId='gift_'+digest;
    const operation=db.collection('wallet_operations').doc(giftId);
    const sender=db.collection('wallets').doc(senderUid), recipient=db.collection('wallets').doc(targetUid);
    const ledger=db.collection('wallet_ledger').doc(giftId);
    const room=roomId===null?null:db.collection('live_rooms').doc(roomId);
    return db.runTransaction(async tx => {
      const previous=await tx.get(operation);
      if(previous.exists){
        const p=previous.data();
        if(p.targetUid!==targetUid||p.giftName!==gift.giftName||p.quantity!==gift.quantity||
           p.cost!==gift.total||p.roomId!==roomId)
          throw new GiftError('already-exists','This gift request belongs to another purchase.');
        if(filterOnly&&p.giftFilterId!==filterId)
          throw new GiftError('failed-precondition','This earlier gift was already confirmed without a room filter.');
        return {ok:true,idempotent:true,balance:p.balance,unlimited:p.unlimitedSender===true,giftId,message:'Gift already sent.'};
      }
      // All authority reads precede all writes, including on Firestore retries.
      const refs=[sender,recipient,db.collection('public_profiles').doc(senderUid),
        db.collection('public_profiles').doc(targetUid),db.collection('bans').doc(senderUid),
        db.collection('bans').doc(targetUid),db.collection('blocks').doc(senderUid+'_'+targetUid),
        db.collection('blocks').doc(targetUid+'_'+senderUid)];
      if(room)refs.push(room,room.collection('members').doc(senderUid),room.collection('members').doc(targetUid));
      const docs=[];for(const ref of refs)docs.push(await tx.get(ref));
      const [a,b,profile,target,banA,banB,blockA,blockB,roomDoc,memberA,memberB]=docs;
      if(gift.giftName==="Diamond Ring"&&(await tx.get(db.collection("cp_private").doc(senderUid))).get("partner")!==targetUid)
        throw new GiftError("permission-denied","This proposal requires your Girlfriend CP partner.");
      if(!profile.exists||!target.exists||banA.get('active')===true||banB.get('active')===true||blockA.exists||blockB.exists)
        throw new GiftError('permission-denied','Gift unavailable for these accounts.');
      if(room&&(!roomDoc.exists||roomDoc.get('closed')===true||!memberA.exists||!memberB.exists||
          memberA.get('uid')!==senderUid||memberB.get('uid')!==targetUid))
        throw new GiftError('failed-precondition','Both members must be in the open Party room.');
      if(room&&roomDoc.get('entranceMode')==='member_follow'){
        const required=[];
        for(const member of [[senderUid,memberA],[targetUid,memberB]]){
          const [uid,record]=member;
          required.push((async()=>{
            const [proof,role,ban]=await Promise.all([
              tx.get(room.collection('follow_admissions').doc(uid)),tx.get(room.collection('roles').doc(uid)),
              tx.get(room.collection('room_bans').doc(uid))
            ]);
            return ban.get('active')!==true&&hasMemberFollowGrant(roomDoc,record,proof,role,uid);
          })());
        }
        if(!(await Promise.all(required)).every(Boolean))
          throw new GiftError('failed-precondition','Both members must be admitted to the current Party.');
      }
      const filterSession = filterId ? memberB.get('sessionId') : null;
      if(filterOnly&&!id(filterSession))
        throw new GiftError('failed-precondition','The recipient must rejoin the room to receive filters.');
      // Verify occupancy with the same transaction that records the purchase.
      const filterSeat = filterId&&id(filterSession)&&await holdsPartySeat(tx,room,roomDoc,targetUid);
      if(filterOnly&&!filterSeat)
        throw new GiftError('failed-precondition','The recipient must occupy a mic seat to receive a filter.');
      const filter = filterSeat ? {
        giftFilterId:filterId,giftFilterDurationMs:PARTY_FILTER_DURATION_MS,giftFilterSessionId:filterSession
      } : null;
      let debit,credit;
      try {
        debit=unlimitedSender
          ?{coins:a.exists?Number(a.get('coins')||0):0}
          :applyGiftDebit(a.exists?a.data():{},gift.total);
        credit=applyGiftReception(b.exists?b.data():{},gift.total);
      }
      catch(error){throw new GiftError('failed-precondition',error.message);}
      const at=timestamp();
      if(!unlimitedSender)tx.set(sender,{coins:debit.coins,updatedAt:at},{merge:true});
      tx.set(recipient,{giftScore:credit.giftScore,updatedAt:at},{merge:true});
      const record={type:'gift',senderUid,targetUid,giftName:gift.giftName,quantity:gift.quantity,
        cost:gift.total,roomId,giftId,nonRedeemable:true,createdAt:at};
      tx.set(ledger,record);
      tx.set(operation,{...record,balance:unlimitedSender?null:debit.coins,unlimitedSender,
        ...(filter?{giftFilterId:filter.giftFilterId}:{})});
      if(room){
        const actorName=String(profile.get('displayName')||'KING member').slice(0,60);
        const targetName=String(target.get('displayName')||'KING member').slice(0,60);
        const text=actorName+' sent '+gift.giftName+' x'+gift.quantity+' to '+targetName;
        const banner=profile.get('giftBanner');
        const total=a.get('rechargeDiamondsTotal');
        const {levelFromVerifiedSpend}=require('./king-vip-level');
        const {eligible}=require('./cosmetic-rewards237');
        const verifiedBanner=typeof banner==='string'&&banner!=='None'&&eligible('giftBanner',banner,1,levelFromVerifiedSpend(total))?banner:null;
        const event={type:'gift',actorUid:senderUid,actorName,targetUid,targetName,text,giftId,
          ...(verifiedBanner?{giftBanner:verifiedBanner}:{}),
          giftName:gift.giftName,giftQty:gift.quantity,giftUnitCost:gift.unit,
          giftValue:gift.total,freeGift:false,createdAt:at};
        tx.set(room.collection('events').doc(giftId),filter?{...event,...filter}:event);
        tx.set(room.collection('messages').doc(giftId),{...event,senderUid,senderName:actorName});
      }
      return {ok:true,idempotent:false,balance:unlimitedSender?null:debit.coins,
        unlimited:unlimitedSender,giftId,message:unlimitedSender
          ?'Gift sent • Owner unlimited Diamonds'
          :'Gift sent • '+gift.total+' Diamonds'};
    });
  };
}
module.exports={createGiftService,GiftError};
