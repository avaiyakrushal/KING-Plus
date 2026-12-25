package com.kingplus.social;

import android.app.*;
import android.content.*;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** A share card contains only a verified public ID and the stable install URL. */
final class KingShare357 {
    static String message(String value){
        String id=KingPublicId9996.verified(value);
        return id==null?"":"KING ID: "+id+"\nOpen KING Plus and search for this ID in People.\n"+KingSocialShare992.APP_APK_URL;
    }
    private static boolean valid(Activity a,String account){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        return !a.isFinishing()&&!a.isDestroyed()&&user!=null&&account.equals(user.getUid());
    }
    static void show(Activity a,String account,String value){
        String message=message(value);
        if(message.isEmpty()||account==null||!valid(a,account))return;
        int gap=Math.round(16*a.getResources().getDisplayMetrics().density);
        LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(gap,gap,gap,gap);box.setBackgroundColor(0xfff8f7fb);
        TextView id=new TextView(a);id.setText("KING ID\n"+value);id.setGravity(Gravity.CENTER);
        id.setTextColor(0xffffdc92);id.setTextSize(22);id.setTypeface(Typeface.DEFAULT_BOLD);
        id.setLetterSpacing(.08f);id.setPadding(gap,gap,gap,gap);
        id.setBackground(KingMeIcon349.card(gap,true));box.addView(id,-1,-2);
        TextView note=new TextView(a);note.setText("Friends can search for this number in People.");
        note.setTextColor(0xff555164);note.setTextSize(14);note.setPadding(gap,gap,gap,gap);box.addView(note);
        ScrollView viewport=new ScrollView(a);viewport.addView(box);
        AlertDialog dialog=new AlertDialog.Builder(a).setView(viewport).setNegativeButton("Close",null).create();
        for(String option:new String[]{"Share invitation","Copy KING ID","Copy invitation"}){
            TextView row=new TextView(a);row.setText(option);row.setTag("share357:"+option);
            row.setTextSize(16);row.setTextColor(0xff282333);row.setTypeface(Typeface.DEFAULT_BOLD);
            row.setPadding(gap,gap,gap,gap);row.setBackground(KingMeIcon349.card(gap,false));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=gap/3;box.addView(row,lp);
            row.setOnClickListener(v->{
                if(!valid(a,account)){dialog.dismiss();return;}
                if(option.equals("Share invitation")){
                    Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,message);
                    try{a.startActivity(Intent.createChooser(send,"Share KING ID"));}
                    catch(ActivityNotFoundException e){Toast.makeText(a,"No sharing app available. Copy the invitation instead.",Toast.LENGTH_LONG).show();return;}
                }else{
                    ClipboardManager clipboard=(ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);
                    clipboard.setPrimaryClip(ClipData.newPlainText("KING Plus",option.equals("Copy KING ID")?value:message));
                    if(android.os.Build.VERSION.SDK_INT<33)Toast.makeText(a,"Copied",Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            });
        }
        dialog.show();
    }
}
