package com.kingplus.social;

import com.google.firebase.firestore.*;
import java.util.*;
import org.json.JSONObject;

/** Only exchange encrypted connection descriptions, never audio, through member documents. */
final class KingDuoSignal {
    final String peer, token = UUID.randomUUID().toString();
    private final String uid, visit;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final DocumentReference self, other;
    private ListenerRegistration watch;
    private boolean paired;
    private volatile boolean closed;
    private String last = "";
    private final Runnable failed;
    private final java.util.function.Consumer<String> evaluate;

    KingDuoSignal(String room,String uid,String visit,String peer,Runnable failed,
                  java.util.function.Consumer<String> evaluate){
        this.uid=uid; this.visit=visit; this.peer=peer; this.failed=failed; this.evaluate=evaluate;
        CollectionReference members=db.collection("live_rooms").document(room).collection("members");
        self=members.document(uid); other=members.document(peer);
    }
    void listen(){
        watch=other.addSnapshotListener(MetadataChanges.INCLUDE,(doc,error)->{
            if(closed)return;
            if(error!=null||doc==null){failed.run();return;}
            if(doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
            if(!paired&&token.equals(doc.get("decline227"))){failed.run();return;}
            Object raw=doc.get("duo223");
            if(!doc.exists()||!peer.equals(doc.get("uid"))){failed.run();return;}
            if(!(raw instanceof Map)){if(paired)failed.run();return;}
            Map<?,?> m=(Map<?,?>)raw;
            if(!uid.equals(m.get("to"))||!Objects.equals(doc.get("sessionId"),m.get("visit"))){
                if(paired)failed.run();return;
            }
            String id=String.valueOf(m.get("id")), key=String.valueOf(m.get("key"));
            String target=String.valueOf(m.get("target")), box=String.valueOf(m.get("box"));
            if(!id.matches("[a-f0-9-]{36}")||!key.matches("[A-Za-z0-9+/=]{88}")||
                    !target.matches("([a-f0-9-]{36})?")||box.length()>96000||!box.matches("[A-Za-z0-9+/=]*"))return;
            if(!target.isEmpty()&&!target.equals(token)){if(paired)failed.run();return;}
            String js="KingRtc.receive("+JSONObject.quote(id)+","+JSONObject.quote(key)+","+
                JSONObject.quote(target)+","+JSONObject.quote(box)+")";
            if(!js.equals(last)){last=js;paired=true;evaluate.accept(js);}
        });
    }
    void send(String key,String target,String box){
        if(closed||key==null||target==null||box==null||box.length()>96000)return;
        Map<String,Object> data=new HashMap<>();
        data.put("sentAt",FieldValue.serverTimestamp());
        data.put("id",token);data.put("visit",visit);data.put("to",peer);
        data.put("key",key);data.put("target",target);data.put("box",box);
        db.runTransaction(tx->{
            DocumentSnapshot d=tx.get(self);
            if(closed||!visit.equals(d.get("sessionId"))||!uid.equals(d.get("uid")))return false;
            tx.update(self,"duo223",data);return true;
        }).addOnSuccessListener(ok->{
            if(closed)return;
            if(!ok)failed.run();else if(watch==null)listen();
        }).addOnFailureListener(e->{if(!closed)failed.run();});
    }
    void close(){
        closed=true;if(watch!=null)watch.remove();
        db.runTransaction(tx->{
            DocumentSnapshot d=tx.get(self);
            if(d.exists()&&visit.equals(d.get("sessionId"))&&token.equals(d.get("duo223.id")))
                tx.update(self,"duo223",FieldValue.delete());
            return null;
        });
    }
}
