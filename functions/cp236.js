'use strict';
const {createHash,randomUUID}=require('node:crypto');
const types=['Girlfriend','Friend','Sister','Brother'];
const valid=x=>typeof x==='string'&&/^[a-zA-Z0-9_-]{4,128}$/.test(x);
const key=(a,b)=>createHash('sha256').update(JSON.stringify([a,b].sort())).digest('hex');
function progress(days){
 const step=Math.min(29,Math.floor(days/3));
 return {days,level:1+Math.floor(step/3),stage:1+step%3};
}
function createCP({db,HttpsError,requireAuth,now=Date.now}){
 return async request=>{
  const uid=requireAuth(request),{action,peer,type,offer,price,room}=request.data||{};
  function check(ok,message,code='failed-precondition'){if(!ok)throw new HttpsError(code,message);}
  const settings=db.doc('cp_settings/current');
  if(action==='settings'||action==='pause'||action==='resume'){
   check(request.auth.token?.admin===true,'Owner access required','permission-denied');
   if(action!=='settings')await settings.set({paused:action==='pause',actor:uid,at:now()});
   return {paused:(await settings.get()).get('paused')===true,price:5000};
  }
  if(action==='roomCouple'){
   check(valid(uid)&&valid(peer)&&typeof room==='string'&&room.length>0&&room.length<=128&&!room.includes('/'),'Invalid room card','invalid-argument');
   return db.runTransaction(async tx=>{
    const read=path=>tx.get(db.doc(path));
    const base='live_rooms/'+room;
    const [r,viewer,member]=await Promise.all([base,base+'/members/'+uid,base+'/members/'+peer].map(read));
    check(r.exists&&!r.get('closed')&&viewer.get('uid')===uid&&member.get('uid')===peer,'Room membership required','permission-denied');
    const partner=(await read('cp_private/'+peer)).get('partner');
    if(!valid(partner)||partner===peer)return {};
    const pair=key(peer,partner);
    const [other,left,right]=await Promise.all(['cp_private/'+partner,'cp_private/'+peer+'/links/'+pair,'cp_private/'+partner+'/links/'+pair].map(read));
    if(other.get('partner')!==peer||left.get('peer')!==partner||right.get('peer')!==peer||
       !left.get('offer')||left.get('offer')!==right.get('offer')||
       ![left,right].every(d=>d.get('status')==='active'&&d.get('type')==='Girlfriend'))return {};
    const banned=await Promise.all([...new Set([uid,peer,partner])].map(id=>read('bans/'+id)));
    if(banned.some(d=>d.get('active')))return {};
    const blocks=await Promise.all([...new Set([peer,partner])].filter(id=>id!==uid).flatMap(id=>[read('blocks/'+uid+'_'+id),read('blocks/'+id+'_'+uid)]));
    if(blocks.some(d=>d.exists))return {};
    return {partner};
   });
  }
  check(valid(uid)&&valid(peer)&&peer!==uid&&['invite','accept','decline','cancel','end','daily'].includes(action),'Choose another member','invalid-argument');
  const id=key(uid,peer),root=u=>db.doc('cp_private/'+u),link=u=>root(u).collection('links').doc(id);
  const time=now(),nonce=randomUUID(),day=Math.floor((time+19800000)/86400000);
  return db.runTransaction(async tx=>{
   const read=path=>tx.get(db.doc(path));
   const [mine,theirs,me,other]=await Promise.all([link(uid),link(peer),root(uid),root(peer)].map(r=>tx.get(r)));
   const current=mine.data();
   if(action!=='invite'){
    check(current&&current.peer===peer&&current.offer===offer&&theirs.get('offer')===offer&&theirs.get('peer')===uid,'Request changed. Refresh CP.');
    if(['decline','cancel','end'].includes(action)){
     check(action==='end'?current.status==='active':current.status==='pending'&&(action==='cancel')===(uid===current.sender),'Action unavailable');
     if(action==='end'&&current.type==='Girlfriend'){
      check(me.get('partner')===peer&&other.get('partner')===uid,'Partner changed');
      for(const u of [uid,peer]){
       tx.set(root(u),{partner:null},{merge:true});
       tx.set(db.doc('cp_card_changes/'+u),{revision:nonce});
      }
     }
     tx.delete(link(uid));tx.delete(link(peer));return {status:'removed'};
    }
   }
   const [a,b,banA,banB,blockA,blockB,config]=await Promise.all(['public_profiles/'+uid,'public_profiles/'+peer,'bans/'+uid,'bans/'+peer,'blocks/'+uid+'_'+peer,'blocks/'+peer+'_'+uid,'cp_settings/current'].map(read));
   check(a.exists&&b.exists&&!banA.get('active')&&!banB.get('active')&&!blockA.exists&&!blockB.exists,'Connection unavailable','permission-denied');
   check(!config.get('paused'),'CP is paused by the owner');
   const name=d=>String(d.get('displayName')||d.get('name')||'KING member').slice(0,60);
   const save=data=>{
    tx.set(link(uid),{...data,peer,name:name(b)});
    tx.set(link(peer),{...data,peer:uid,name:name(a)});
    return {status:data.status,level:data.level||0,stage:data.stage||0};
   };
   if(action==='daily'){
    check(current.status==='active','Active CP required');
    if(current.day===day)return {status:'already'};
    return save({...current,day,...progress(current.days+1)});
   }
   const kind=action==='invite'?type:current.type;
   check(types.includes(kind),'Invalid CP type');
   const cost=kind==='Girlfriend'?5000:0;
   if(cost)check(!me.get('partner')&&!other.get('partner'),'A partner is already linked');
   if(action==='invite'){
    check(price===cost,'Confirm the correct price first');
    check(!current||(current.status==='pending'&&current.expires<=time),'A request or CP already exists');
    if(room){
     check(valid(room),'Invalid room');
     const path='live_rooms/'+room;
     const [r,m,n]=await Promise.all([path,path+'/members/'+uid,path+'/members/'+peer].map(read));
     check(r.exists&&!r.get('closed')&&m.get('uid')===uid&&n.get('uid')===peer,'Both members need to be in this Party');
    }
    if(cost)check((await read('wallets/'+uid)).get('coins')>=cost,'You need 5,000 diamonds');
    return save({type,price:cost,status:'pending',sender:uid,offer:nonce,expires:time+86400000});
   }
   check(current.status==='pending'&&current.sender===peer&&current.expires>time&&current.price===cost,'Only the invited member can accept a current request');
   if(cost){
    const wallet=db.doc('wallets/'+peer),balance=(await tx.get(wallet)).get('coins');
    check(Number.isSafeInteger(balance)&&balance>=cost,'Sender needs 5,000 diamonds');
    for(const u of [uid,peer])tx.set(db.doc('cp_card_changes/'+u),{revision:nonce});
    tx.update(wallet,{coins:balance-cost});
    tx.create(db.doc('wallet_ledger/cp_'+offer),{uid:peer,senderUid:peer,targetUid:uid,delta:-cost,type:'cp_activation',createdAt:new Date(time),balance:balance-cost});
    tx.set(root(uid),{partner:peer},{merge:true});tx.set(root(peer),{partner:uid},{merge:true});
   }
   return save({...current,status:'active',since:time,day:-1,...progress(0)});
  });
 };
}
module.exports={createCP,progress};
