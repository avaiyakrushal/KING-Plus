package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.DateFormat;
import java.util.Date;

/** Receipt drill-down shared by both account ledger views. */
final class KingGiftReceipt350 {
    private static boolean current(Activity a,String uid){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        return !a.isFinishing()&&!a.isDestroyed()&&user!=null&&user.getUid().equals(uid);
    }
    static void show(Activity a,String owner,DocumentSnapshot doc){
        if(doc==null||!"gift".equals(doc.get("type"))||doc.getMetadata().hasPendingWrites()||!current(a,owner))return;
        boolean sent=owner.equals(doc.get("senderUid"));
        if(!sent&&!owner.equals(doc.get("targetUid")))return;
        String peer=doc.getString(sent?"targetUid":"senderUid");
        Object count=doc.get("quantity"),cost=doc.get("cost");
        String time=doc.get("createdAt") instanceof com.google.firebase.Timestamp?
            DateFormat.getDateTimeInstance().format(doc.getTimestamp("createdAt").toDate()):"Date unavailable";
        String receipt=doc.getId();
        String summary=doc.getString("giftName")+"  × "+(count instanceof Number?count:1)
            +"\n"+(cost instanceof Number?cost+" diamonds":"Amount unavailable")+"\n"+time+"\n\nReference\n"+receipt;
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle(sent?"Gift sent":"Gift received")
            .setMessage(summary).setPositiveButton("Done",null)
            .setNeutralButton("Copy reference",(d,w)->{
                if(!current(a,owner))return;
                ClipboardManager cb=(ClipboardManager)a.getSystemService(Activity.CLIPBOARD_SERVICE);
                if(cb!=null){cb.setPrimaryClip(ClipData.newPlainText("Gift reference",receipt));Toast.makeText(a,"Reference copied",Toast.LENGTH_SHORT).show();}
            }).create();
        if(!KingDocumentId10036.valid(peer)){dialog.show();return;}
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE,"View profile",(android.content.DialogInterface.OnClickListener)(d,w)->{
            if(current(a,owner))a.startActivity(new Intent(a,KingPublicProfileActivity.class).putExtra("uid",peer));
        });
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
        FirebaseFirestore.getInstance().collection("public_profiles").document(peer).get().addOnCompleteListener(task->{
            if(!current(a,owner)||!dialog.isShowing())return;
            if(!task.isSuccessful()||!task.getResult().exists()){
                dialog.setMessage(summary+"\n\nProfile unavailable");return;
            }
            DocumentSnapshot p=task.getResult();
            String name=p.get("displayName") instanceof String?p.getString("displayName").trim():"";
            String id=p.get("publicId") instanceof String?KingPublicId9996.verified(p.getString("publicId")):null;
            dialog.setMessage((sent?"To   ":"From   ")+(name.isEmpty()?"KING Plus member":name)
                +(id==null?"":"   ·   "+id)+"\n\n"+summary);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(true);
        });
    }
}
