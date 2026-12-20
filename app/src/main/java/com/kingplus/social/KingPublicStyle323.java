package com.kingplus.social;

import android.content.Context;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/** Public display choices only. They convey no level, ownership or paid privileges. */
final class KingPublicStyle323 {
    static final String FRAME="equippedFrame", ENTRY="entranceEffect", BUBBLE="chatBubble";
    static final String[] FIELDS={FRAME,ENTRY,BUBBLE};

    static String key(String field){
        if(FRAME.equals(field))return "displayFrame323";
        if(ENTRY.equals(field))return "displayEntry323";
        if(BUBBLE.equals(field))return "displayBubble323";
        throw new IllegalArgumentException("Unknown display field");
    }
    static boolean allowed(String field,Object name){
        if(!(name instanceof String))return false;
        if(FRAME.equals(field))return Arrays.asList(KingCosmetics.FRAMES).contains(name);
        if(ENTRY.equals(field))return Arrays.asList(KingCosmetics.EFFECTS).contains(name);
        return BUBBLE.equals(field)&&Arrays.asList(KingCosmetics.BUBBLES).contains(name);
    }
    static String read(DocumentSnapshot doc,String field){
        if(doc!=null&&doc.exists()){
            Object value=doc.get(key(field));
            if(allowed(field,value))return (String)value;
            Object legacy=doc.get(field);
            if(ENTRY.equals(field)&&(legacy==null||"Welcome Sparkle".equals(legacy))){
                // Do not add a second default animation to a configured ride.
                if(doc.contains(KingWolf333.FIELD)||KingCosmetics.svipItem(doc.getString("ride"),"Ride")>0)return "None";
                return KingWolf333.KEY;
            }
            // An explicit Minimal Frame selection above always wins, including Remove.
            if(FRAME.equals(field)&&(legacy==null||"Minimal Frame".equals(legacy))&&
                (!(doc.get("level") instanceof Long)||doc.getLong("level")<=1))return KingWelcomeGif294.FRAME;
            if(allowed(field,legacy))return (String)legacy;
        }
        return FRAME.equals(field)?"Minimal Frame":ENTRY.equals(field)?KingWolf333.KEY:"Classic Purple";
    }
    private static boolean current(String uid){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        return user!=null&&user.getUid().equals(uid);
    }
    static void cache(Context context,String field,String value){
        if(!allowed(field,value))return;
        KingCosmetics.pending316(context,field,null);
        if(FRAME.equals(field))KingCosmetics.setFrame(context,value);
        if(ENTRY.equals(field))KingCosmetics.setEffect(context,value);
        if(BUBBLE.equals(field))KingCosmetics.setBubble(context,value);
    }
    static Task<Void> save(FirebaseFirestore db,String uid,String field,String name){
        if(!current(uid)||!allowed(field,name))throw new IllegalArgumentException("Invalid display selection");
        DocumentReference ref=db.collection("public_profiles").document(uid);
        Map<String,Object> update=new HashMap<>();
        update.put("uid",uid);
        update.put(key(field),name);
        return db.<Void>runTransaction(tx->{
            if(!current(uid))throw new IllegalStateException("Account changed");
            tx.set(ref,update,SetOptions.merge());
            return null;
        });
    }
    static void restore(Context context,DocumentSnapshot doc){
        if(doc==null||!doc.exists()||!current(doc.getId())||doc.getMetadata().hasPendingWrites())return;
        String uid=doc.getId();
        Map<String,String> pending=new HashMap<>();
        for(String field:FIELDS){
            String old=KingCosmetics.pendingValue316(context,field);
            if(allowed(field,old)&&!allowed(field,doc.get(key(field)))){
                pending.put(field,old);
            }else if(!doc.getMetadata().isFromCache()||old==null){
                cache(context,field,read(doc,field));
            }
        }
        if(pending.isEmpty()||doc.getMetadata().isFromCache())return;
        // Migrate old device-only choices without replacing newer choices from another phone.
        DocumentReference ref=doc.getReference();
        Context app=context.getApplicationContext();
        ref.getFirestore().<Map<String,String>>runTransaction(tx->{
            DocumentSnapshot latest=tx.get(ref);
            Map<String,String> confirmed=new HashMap<>();
            Map<String,Object> changes=new HashMap<>();
            if(!current(uid)||!latest.exists())return confirmed;
            for(String field:pending.keySet()){
                String value=pending.get(field);
                if(allowed(field,latest.get(key(field))))value=read(latest,field);
                else changes.put(key(field),value);
                confirmed.put(field,value);
            }
            if(!changes.isEmpty())tx.set(ref,changes,SetOptions.merge());
            return confirmed;
        }).addOnSuccessListener(result->{
            if(!current(uid))return;
            for(String field:result.keySet())if(pending.get(field).equals(KingCosmetics.pendingValue316(app,field)))
                cache(app,field,result.get(field));
        });
    }
}
