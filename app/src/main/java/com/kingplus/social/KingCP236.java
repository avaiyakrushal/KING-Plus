package com.kingplus.social;

import android.app.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.*;

/** Pick Me and profile requests share the same signed-in inbox and server consent protocol. */
final class KingCP236 {
    final Activity a;
    final String uid,room;
    final FirebaseFirestore db=FirebaseFirestore.getInstance();
    final ArrayList<ListenerRegistration> watches=new ArrayList<>();
    final String[] types={"Girlfriend","Friend","Sister","Brother"};
    AlertDialog sheet;
    LinearLayout lobby,inbox;
    boolean busy;
    KingCP236(Activity activity,String roomId){
        a=activity;room=roomId;uid=account();
    }
    static String account(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();return u==null?null:u.getUid();}
    boolean current(){return uid!=null&&uid.equals(account())&&!a.isDestroyed()&&!a.isFinishing();}
    void toast(String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    int dp(int n){return Math.round(a.getResources().getDisplayMetrics().density*n);}
    GradientDrawable tile(int left,int right,int border,int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{left,right});
        d.setCornerRadius(dp(radius));d.setStroke(dp(1),border);return d;
    }
    LinearLayout stack(){LinearLayout v=new LinearLayout(a);v.setOrientation(1);return v;}
    TextView text(String s,int size,int color){
        TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setGravity(Gravity.CENTER);v.setPadding(dp(8),dp(9),dp(8),dp(9));return v;
    }
    TextView button(String label,Runnable r){
        TextView b=text(label,15,0xffffedc5);b.setMinHeight(dp(48));
        b.setBackground(tile(0xff612650,0xff302052,0xffd49b93,18));b.setOnClickListener(v->r.run());return b;
    }
    void show(){
        if(!current()){toast("Sign in to open CP");return;}
        ScrollView scroll=new ScrollView(a);
        LinearLayout page=stack();page.setPadding(dp(14),dp(18),dp(14),dp(20));
        page.setBackground(tile(0xff451c40,0xff100f29,0xffbb838b,26));
        scroll.addView(page);
        page.addView(text(room==null?"♛   KING  •  CP":"✧   P I C K    M E   ✧",24,0xffffdc96));
        page.addView(text("Girlfriend  ◆  5,000 diamonds\nFriend   ·   Sister   ·   Brother   —   Free",14,0xffffcde0));
        lobby=stack();page.addView(lobby);
        page.addView(text("♡   Requests & bonds",19,0xfffddf9e));
        inbox=stack();page.addView(inbox);
        page.addView(text("10 levels  ·  3 stages each\nCheck in together once a day. Every 3 days advances one stage.",13,0xffd5cce8));
        page.addView(button("Close",()->sheet.dismiss()));
        sheet=new AlertDialog.Builder(a).setView(scroll).create();
        sheet.setOnDismissListener(d->{for(ListenerRegistration watch:watches)watch.remove();watches.clear();});
        sheet.show();
        Window window=sheet.getWindow();
        if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setLayout(-1,(int)(a.getResources().getDisplayMetrics().heightPixels*.87));}
        if(room!=null)watches.add(db.collection("live_rooms").document(room).collection("members").limit(100)
            .addSnapshotListener((snap,e)->{
                if(!current()||!sheet.isShowing())return;
                lobby.removeAllViews();
                if(e!=null||snap==null){lobby.addView(text("Unable to load seats",15,-1));return;}
                TextView stage=text("♛   YOU       ♥       ?   PICK",20,0xffffdfac);
                stage.setBackground(tile(0xff912958,0xff432568,0xffffcb8f,40));lobby.addView(stage);
                int n=0;LinearLayout row=null;
                for(DocumentSnapshot doc:snap){
                    String id=doc.getId();
                    if(uid.equals(id)||!id.equals(doc.getString("uid")))continue;
                    String name=doc.getString("name");final String label=name==null?"KING member":name;
                    if(n%3==0){row=new LinearLayout(a);lobby.addView(row);}
                    TextView chair=button("♛  "+(++n)+"\n"+label+"\nPick  ♡",()->invite(id,label));
                    chair.setMaxLines(3);chair.setBackground(tile(0xff502447,0xff282452,0xffffbd88,32));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(102),1);lp.setMargins(dp(3),dp(7),dp(3),dp(4));row.addView(chair,lp);
                }
                if(n==0)lobby.addView(text("Waiting for another room member…",15,-1));
            }));
        watches.add(db.collection("cp_private").document(uid).collection("links").addSnapshotListener((snap,e)->{
            if(!current()||!sheet.isShowing())return;
            inbox.removeAllViews();
            if(e!=null||snap==null){inbox.addView(text("CP service unavailable. No diamonds charged here.",14,-1));return;}
            if(snap.isEmpty())inbox.addView(text("No requests yet",14,-1));
            for(DocumentSnapshot d:snap){
                String peer=d.getString("peer"),offer=d.getString("offer"),kind=d.getString("type");
                boolean active="active".equals(d.getString("status")),sent=uid.equals(d.getString("sender"));
                String name=d.getString("name");
                String status=active?"Lv."+d.getLong("level")+"  •  "+d.getLong("stage")+"/3  ·  "+d.getLong("days")+" days":sent?"Sent · Cancel":"Pick back or decline";
                TextView card=button(kind+"   ♡   "+name+"\n"+status,()->{
                    String[] labels=active?new String[]{"Daily check-in","End CP"}:sent?new String[]{"Cancel request"}:new String[]{"Pick back · Accept","Decline"};
                    new AlertDialog.Builder(a).setTitle(kind+"  •  "+name).setItems(labels,(dialog,i)->{
                        String action=active?(i==0?"daily":"end"):sent?"cancel":i==0?"accept":"decline";
                        String message=action.equals("accept")&&"Girlfriend".equals(kind)?"The sender pays 5,000 diamonds when you accept. You pay 0.":
                            action.equals("end")?"End this CP? Shared benefits stop. No refund.":labels[i]+"?";
                        confirm(peer,kind,offer,action,message);
                    }).setNegativeButton("Back",null).show();
                });
                if(active)card.setBackground(tile(0xff442441,0xff141430,android.graphics.Color.HSVToColor(new float[]{d.getLong("level")*32f,.55f,1}),16));
                inbox.addView(card);
            }
        }));
    }
    void invite(String peer,String name){
        if(!current()){toast("Sign in first");return;}
        new AlertDialog.Builder(a).setTitle("Pick "+name).setItems(new String[]{"Girlfriend  •  5,000 diamonds","Friend  •  Free","Sister  •  Free","Brother  •  Free"},(d,i)->
            confirm(peer,types[i],"","invite",types[i]+" CP with "+name+"?\n"+(i==0?"You authorize one debit of 5,000 diamonds only if accepted.":"Free for both members.")+"\nExpires in 24 hours. Cancel in CP before acceptance.")).setNegativeButton("Back",null).show();
    }
    void confirm(String peer,String type,String offer,String action,String message){
        new AlertDialog.Builder(a).setTitle("KING CP").setMessage(message).setNegativeButton("Back",null)
          .setPositiveButton("Confirm",(d,i)->{
            if(busy||!current())return;
            busy=true;
            Map<String,Object> data=new HashMap<>();data.put("action",action);data.put("peer",peer);data.put("offer",offer);
            data.put("type",type);data.put("price","Girlfriend".equals(type)?5000:0);data.put("room",room);
            FirebaseFunctions.getInstance().getHttpsCallable("cp236").call(data).addOnCompleteListener(task->{
                busy=false;if(!current())return;
                if(!task.isSuccessful()){toast("CP · "+task.getException().getMessage());return;}
                Object value=task.getResult().getData();
                String result=value instanceof Map?String.valueOf(((Map<?,?>)value).get("status")):"updated";
                toast("already".equals(result)?"Already checked in today":"CP · "+result);
            });
          }).show();
    }
}
