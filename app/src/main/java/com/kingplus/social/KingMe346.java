package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.view.Gravity;
import android.widget.*;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.*;

/** Account-owned Me actions. No assumed balances or counts from another session. */
final class KingMe346 {
    private static String uid(){
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        return u==null?"":u.getUid();
    }
    private static boolean valid(Activity a,String owner){
        return !owner.isEmpty()&&owner.equals(uid())&&!a.isFinishing()&&!a.isDestroyed();
    }
    private static void toast(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    private static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    static void support(Activity a){
        String owner=uid();
        if(!valid(a,owner)){toast(a,"Sign in to contact support");return;}
        LinearLayout form=new LinearLayout(a);form.setOrientation(LinearLayout.VERTICAL);
        int x=dp(a,18);form.setPadding(x,0,x,0);
        Spinner category=new Spinner(a);
        String[] topics={"Account","Party & voice","Messages","Gifts","Wallet","VIP & levels","Family & CP","Other"};
        ArrayAdapter<String> options=new ArrayAdapter<>(a,android.R.layout.simple_spinner_item,topics);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(options);form.addView(category,-1,dp(a,48));
        EditText input=new EditText(a);input.setMinLines(3);input.setMaxLines(6);
        input.setHint("Describe what happened (240 characters)");
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(240)});
        form.addView(input);
        TextView notice=new TextView(a);
        notice.setText("Your request goes to KING Plus admins with your account ID. Never include passwords, payment details or OTPs.");
        form.addView(notice);
        AlertDialog dialog=new AlertDialog.Builder(a).setTitle("Contact support").setView(form)
            .setNegativeButton("Cancel",null).setPositiveButton("Send",null).create();
        dialog.show();
        Button send=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        send.setOnClickListener(v->{
            String detail=input.getText().toString().trim();
            if(detail.isEmpty()){input.setError("Describe the issue");return;}
            if(!valid(a,owner)){dialog.dismiss();return;}
            if(!KingNetwork.online(a)){toast(a,"Reconnect to send your request");return;}
            send.setEnabled(false);send.setText("Sending…");input.setEnabled(false);category.setEnabled(false);
            String topic="Support • "+category.getSelectedItem();
            CloudSync.submitReport(a,topic,detail,(ok,message)->{
                if(!valid(a,owner)||!dialog.isShowing())return;
                if(ok){
                    dialog.dismiss();
                    new AlertDialog.Builder(a).setTitle("Request received")
                        .setMessage("Your receipt is in My requests. Check Messages for an admin reply.")
                        .setPositiveButton("My requests",(d,w)->a.startActivity(new Intent(a,KingDeepFlowActivity.class).putExtra("route","report_history")))
                        .setNegativeButton("Done",null).show();
                }else{
                    send.setEnabled(true);send.setText("Retry");input.setEnabled(true);category.setEnabled(true);
                    notice.setText(message);
                }
            });
        });
    }

    static void shareGift(Activity a,String owner,String name,int qty){
        if(!valid(a,owner)||name==null||name.trim().isEmpty()||qty<1)return;
        Intent share=new Intent(Intent.ACTION_SEND).setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT,"My KING Plus Gift Wall 🎁\n"+name+" × "+qty);
        a.startActivity(Intent.createChooser(share,"Share gift"));
    }

    static void dashboard(Activity a,LinearLayout host,String owner,FirebaseFirestore db){
        if(db==null||!valid(a,owner))return;
        LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);
        host.addView(panel);
        Query[] sources={
            db.collection("follows").whereEqualTo("targetUid",owner),
            db.collection("follows").whereEqualTo("followerUid",owner),
            db.collection("moments").whereEqualTo("uid",owner),
            db.collection("public_profiles").document(owner).collection("visitors"),
            db.collection("cp_private").document(owner).collection("links").whereEqualTo("status","active"),
            db.collection("cp_private").document(owner).collection("links").whereEqualTo("status","pending")
        };
        String[] labels={"Followers","Following","Moments","Visitors","Active bonds","Pending requests"};
        Runnable[] actions={
            ()->social(a,"followers"),()->social(a,"following"),
            ()->KingNav.openMeAction(a,"profile_gallery"),
            ()->a.startActivity(new Intent(a,CommunityHubActivity.class).putExtra("tab","Visitors")),
            ()->new KingCP236(a,null).show("active"),()->new KingCP236(a,null).show("pending")
        };
        LinearLayout line=null;
        for(int i=0;i<labels.length;i++){
            if(i%2==0){line=new LinearLayout(a);panel.addView(line);}
            final int k=i;
            TextView tile=new TextView(a);tile.setGravity(Gravity.CENTER);
            tile.setTextColor(0xff30283a);tile.setTextSize(15);tile.setTypeface(null,Typeface.BOLD);
            GradientDrawable box=new GradientDrawable();box.setCornerRadius(dp(a,14));box.setColor(0xffffffff);box.setStroke(dp(a,1),0xffe8e5e0);
            tile.setBackground(box);tile.setMinHeight(dp(a,78));tile.setPadding(4,10,4,10);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            int m=dp(a,3);lp.setMargins(m,m,m,m);line.addView(tile,lp);
            tile.setText("…\n"+labels[k]);tile.setContentDescription(labels[k]);
            tile.setOnClickListener(v->{if(valid(a,owner))actions[k].run();});
            sources[k].count().get(AggregateSource.SERVER).addOnCompleteListener(task->{
                if(!valid(a,owner)||panel.getParent()!=host)return;
                String count=task.isSuccessful()?String.valueOf(task.getResult().getCount()):"Unavailable";
                tile.setText(count+"\n"+labels[k]);
            });
        }
        TextView progress=new TextView(a);progress.setGravity(Gravity.CENTER);
        progress.setTextColor(0xff49325e);progress.setPadding(8,dp(a,12),8,dp(a,12));
        progress.setText("Checking daily activity…");panel.addView(progress);
        progress.setOnClickListener(v->{if(valid(a,owner))a.startActivity(new Intent(a,KingDeepFlowActivity.class).putExtra("route","task_center"));});
        db.collection("king_daily_checkins").document(owner).get(Source.SERVER).addOnCompleteListener(t->{
            if(!valid(a,owner)||panel.getParent()!=host)return;
            if(!t.isSuccessful()||t.getResult().getMetadata().hasPendingWrites()){
                progress.setText("Daily activity unavailable • Tap for check-in");return;
            }
            DocumentSnapshot d=t.getResult();
            progress.setText(value(d,"totalClaims")+" check-ins   •   "+value(d,"activityXp")+" XP   •   Best streak "+value(d,"bestStreak")+" days");
        });
    }
    private static long value(DocumentSnapshot d,String key){
        Object v=d.get(key);return v instanceof Number?((Number)v).longValue():0;
    }
    private static void social(Activity a,String tab){
        a.startActivity(new Intent(a,SocialActivity.class).putExtra("initialSocialTab10018",tab));
    }
}
