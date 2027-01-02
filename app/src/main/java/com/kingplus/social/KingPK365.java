package com.kingplus.social;

import android.os.Handler;
import android.os.Looper;
import com.google.firebase.firestore.*;
import org.json.JSONObject;
import java.util.*;
import java.util.function.Consumer;

/** One opt-in call is bound to two owner visits and a single accepted public match. */
final class KingPK365 {
    final String token=UUID.randomUUID().toString();
    final String uid,visit,peer,round;
    private final DocumentReference mine,theirs,local,remote;
    private final FirebaseFirestore db=FirebaseFirestore.getInstance();
    private final List<ListenerRegistration> watchers=new ArrayList<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final Consumer<String> eval;
    private final Runnable finish;
    private DocumentSnapshot home,away;
    private volatile boolean closed;
    private boolean started,paired;
    private String last="";
    KingPK365(String room,String uid,String visit,String rival,String peer,String round,Consumer<String> eval,Runnable finish){
        this.uid=uid;this.visit=visit;this.peer=peer;this.round=round;this.eval=eval;this.finish=finish;
        mine=db.collection("live_rooms").document(room);theirs=db.collection("live_rooms").document(rival);
        local=mine.collection("members").document(uid);remote=theirs.collection("members").document(peer);
    }
    static long remaining(String a,String b,long accepted,long now){
        if(!("ask".equals(a)&&"accept".equals(b)||"accept".equals(a)&&"ask".equals(b)))return 0;
        if(accepted<=0||accepted>now+5000)return 0;
        return Math.max(0,Math.min(180000,accepted+180000-now));
    }
    private long remaining(DocumentSnapshot x,DocumentSnapshot y){
        if(!KingRounds364.available(x)||!KingRounds364.available(y)||!uid.equals(x.get("ownerUid"))||!peer.equals(y.get("ownerUid"))
            ||!round.equals(x.get("pkId364"))||!round.equals(y.get("pkId364"))
            ||!theirs.getId().equals(x.get("pkTarget364"))||!mine.getId().equals(y.get("pkTarget364")))return 0;
        String a=KingRounds364.s(x.get("pkAction364")),b=KingRounds364.s(y.get("pkAction364"));
        return remaining(a,b,KingRounds364.ms(("accept".equals(a)?x:y).get("pkStart364")),System.currentTimeMillis());
    }
    void start(){
        handler.postDelayed(()->{if(!closed&&!paired)finish.run();},45000);
        for(DocumentReference ref:Arrays.asList(mine,theirs)){
            watchers.add(ref.addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{
                if(closed)return;
                if(e!=null||d==null||!d.exists()){finish.run();return;}
                if(d.getMetadata().isFromCache()){if(started)finish.run();return;}
                if(d.getMetadata().hasPendingWrites())return;
                if(ref==mine)home=d;else away=d;
                if(home==null||away==null)return;
                long ms=remaining(home,away);
                if(ms<=0){finish.run();return;}
                if(started)return;
                started=true;handler.postDelayed(finish,ms);
                eval.accept("KingRtc.startPK365("+JSONObject.quote(token)+","+JSONObject.quote(peer)+","+ms+")");
            }));
        }
    }
    void send(String key,String target,String box){
        if(closed||key==null||target==null||box==null||box.length()>96000)return;
        Map<String,Object> packet=new HashMap<>();packet.put("id",token);packet.put("visit",visit);packet.put("to",peer);
        packet.put("round",round);packet.put("key",key);packet.put("target",target);packet.put("box",box);
        db.runTransaction(tx->{
            DocumentSnapshot member=tx.get(local),x=tx.get(mine),y=tx.get(theirs);
            if(closed||!visit.equals(member.get("sessionId"))||!uid.equals(member.get("uid"))||remaining(x,y)<=0)return false;
            tx.update(local,"pkVoice365",packet);return true;
        }).addOnSuccessListener(ok->{
            if(closed)return;
            if(!ok){finish.run();return;}
            if(watchers.size()==2)listen();
        }).addOnFailureListener(e->{if(!closed)finish.run();});
    }
    private void listen(){
        watchers.add(remote.addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{
            if(closed)return;
            if(e!=null||d==null||!d.exists()||!peer.equals(d.get("uid"))){finish.run();return;}
            if(d.getMetadata().isFromCache()){if(paired)finish.run();return;}
            if(d.getMetadata().hasPendingWrites())return;
            if(!uid.equals(d.get("pkVoice365.to"))||!round.equals(d.get("pkVoice365.round"))||
                !Objects.equals(d.get("sessionId"),d.get("pkVoice365.visit"))){if(paired)finish.run();return;}
            String id=KingRounds364.s(d.get("pkVoice365.id")),key=KingRounds364.s(d.get("pkVoice365.key"));
            String target=KingRounds364.s(d.get("pkVoice365.target")),box=KingRounds364.s(d.get("pkVoice365.box"));
            if(!id.matches("[a-f0-9-]{36}")||!key.matches("[A-Za-z0-9+/=]{88}")||
                (!target.isEmpty()&&!target.equals(token))||box.length()>96000||!box.matches("[A-Za-z0-9+/=]*")){if(paired)finish.run();return;}
            String js="KingRtc.receivePK365("+JSONObject.quote(token)+","+JSONObject.quote(id)+","+JSONObject.quote(key)+","+
                JSONObject.quote(target)+","+JSONObject.quote(box)+")";
            if(!js.equals(last)){last=js;paired=true;eval.accept(js);}
        }));
    }
    void close(){
        if(closed)return;closed=true;
        handler.removeCallbacksAndMessages(null);for(ListenerRegistration w:watchers)w.remove();watchers.clear();
        eval.accept("KingRtc.stopPK365("+JSONObject.quote(token)+")");
        db.runTransaction(tx->{
            DocumentSnapshot d=tx.get(local);
            if(d.exists()&&visit.equals(d.get("sessionId"))&&token.equals(d.get("pkVoice365.id")))
                tx.update(local,"pkVoice365",FieldValue.delete());
            return null;
        });
    }
}
