package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;

/** Trusted grant rendering only. User-owned profile fields never award paid cosmetics. */
public final class KingVipIdentityStyle {
    private KingVipIdentityStyle(){}
    public static boolean validNumber(String v){return v!=null&&(v.equals("000001")||KingShop247.number(v)>0);}
    public static int color(String key){
        int i=java.util.Arrays.asList(KingShop247.names).indexOf(key);return i<0?0:KingShop247.ink[i];
    }
    public static String colorLabel(String key){
        int i=java.util.Arrays.asList(KingShop247.names).indexOf(key);return i<0?"None":KingShop247.labels[i];
    }
    static android.graphics.Typeface font(String f){
        return android.graphics.Typeface.create("Script".equals(f)?"cursive":"Serif".equals(f)?"serif":"Monospace".equals(f)?"monospace":"Condensed".equals(f)?"sans-serif-condensed":"sans-serif",1);
    }
    public static void applyGrant(DocumentSnapshot doc,TextView name,TextView number){
        if(doc==null||!doc.exists()||doc.getString("uid")==null||
            !doc.getId().equals(doc.getString("uid")))return;
        int c=color(doc.getString("nameColor"));
        if(name!=null&&"000001".equals(doc.getString("vipNumber")))KingShop247.paint(name,"mixed");
        else
        if(name!=null&&c!=0){KingShop247.paint(name,doc.getString("nameColor"));name.setTypeface(font(doc.getString("nameFont")));}
        String premium=doc.getString("vipNumber");
        if(number!=null&&validNumber(premium))number.setText("👑 VIP ID "+premium+"  ✓");
    }
    public static void load(Activity activity, String uid,TextView name,TextView number,android.view.View... frames){
        if(activity==null||uid==null||uid.isEmpty()||!KingDocumentId10036.valid(uid))return;
        FirebaseFirestore.getInstance().collection("king_vip_identity_grants").document(uid)
            .get(Source.SERVER).addOnSuccessListener(doc->{
                if(activity.isFinishing()||activity.isDestroyed())return;
                // Only apply if this view still belongs to the requested profile.
                if(name!=null&&(!name.isAttachedToWindow()))return;
                if(number!=null&&(!number.isAttachedToWindow()))return;
                applyGrant(doc,name,number);for(android.view.View v:frames)KingShop247.bind(v,doc);
            });
    }
}
