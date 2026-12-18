package com.kingplus.social;

import android.content.Context;
import android.view.*;
import android.widget.*;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import com.google.firebase.functions.*;
import com.google.android.gms.tasks.*;
import java.util.*;

final class KingWear316 {
    static boolean owner(DocumentSnapshot g,String uid){
        return uid!=null&&g!=null&&uid.equals(g.getId())&&uid.equals(g.get("uid"))
            &&"000001".equals(g.get("vipNumber"))&&!g.getMetadata().isFromCache()&&!g.getMetadata().hasPendingWrites();
    }
    static boolean transientFailure(Exception e){
        if(e instanceof com.google.firebase.FirebaseNetworkException)return true;
        if(!(e instanceof FirebaseFunctionsException))return false;
        switch(((FirebaseFunctionsException)e).getCode()){
            case UNAVAILABLE: case DEADLINE_EXCEEDED: case NOT_FOUND: case INTERNAL:return true;
            default:return false;
        }
    }
    static Task<Boolean> verify(FirebaseUser u){
        return u.getIdToken(true).continueWithTask(t->{
            if(!t.isSuccessful()||!Boolean.TRUE.equals(t.getResult().getClaims().get("admin")))return Tasks.forResult(false);
            return FirebaseFirestore.getInstance().collection("king_vip_identity_grants").document(u.getUid())
                .get(Source.SERVER).continueWith(g->g.isSuccessful()&&owner(g.getResult(),u.getUid()));
        });
    }
    static String selected(DocumentSnapshot doc){
        String value=doc==null?null:doc.getString("equippedFrame");
        return Arrays.asList(KingCosmetics.FRAMES).contains(value)?value:"Minimal Frame";
    }
    static void watch(FrameLayout box,String uid,ImageView photo){
        if(!KingDocumentId10036.valid(uid))return;
        KingCrop247.round(photo);
        KingLive247.watch(box,"public_profiles/"+uid,d->{
            if(d!=null){
                FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
                String name=selected(d);
                if(u!=null&&uid.equals(u.getUid())){
                    KingCosmetics.setFrame(box.getContext(),name);
                    name=KingCosmetics.frame(box.getContext());
                }
                apply(box,name);
            }
        });
    }
    static void apply(FrameLayout box,String frame){
        if(box instanceof KingProfileAvatar){((KingProfileAvatar)box).setCosmeticFrame(frame);return;}
        boolean gif=KingWelcomeGif294.isAvatarGif(frame);
        box.setClipToOutline(false);
        box.setLayerType(gif?View.LAYER_TYPE_SOFTWARE:View.LAYER_TYPE_NONE,null);
        box.setBackground(gif?null:KingCosmetics.avatarFrame(box.getContext(),frame,false));
        box.setForeground(gif?KingCosmetics.avatarFrame(box.getContext(),frame,false):null);
        box.setForegroundGravity(Gravity.FILL);
        int width=box.getWidth();
        if(width<=0&&box.getLayoutParams()!=null)width=box.getLayoutParams().width;
        int inset=Math.max(1,Math.round(width*(gif?.18f:.055f)));
        box.setPadding(inset,inset,inset,inset);
    }
}
