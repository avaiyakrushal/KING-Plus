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
    void show(){show("all");}
    void show(String filter){
        if(!current()){toast("Sign in to open CP");return;}
        ScrollView scroll=new ScrollView(a);
        LinearLayout page=stack();page.setPadding(dp(14),dp(18),dp(14),dp(20));
        page.setBackground(tile(0xff451c40,0xff100f29,0xffbb838b,26));
        scroll.addView(page);
        page.addView(text(room==null?"♛   KING  •  CP":"✧   P I C K    M E   ✧",24,0xffffdc96));
        page.addView(text("Couple (Girlfriend)  ◆  5,000 diamonds\nFriend   ·   Sister   ·   Brother   —   Free",14,0xffffcde0));
        if(room==null)page.addView(button("＋  Find a partner",()->{
            if(!current())return;
            sheet.dismiss();
            a.startActivity(new android.content.Intent(a,CommunityHubActivity.class).putExtra("tab","Search"));
        }));
        lobby=stack();
        page.addView(text("active".equals(filter)?"Active bonds":"pending".equals(filter)?"Pending requests":"Requests & bonds",19,0xfffddf9e));
        if(!"all".equals(filter))page.addView(button("View all requests and bonds",()->{
            sheet.dismiss();new KingCP236(a,room).show();
        }));
        inbox=stack();page.addView(inbox);page.addView(lobby);
        page.addView(text("10 levels  ·  3 stages each\nEither partner can check in once per pair daily. Every 3 check-ins advance one stage.",13,0xffd5cce8));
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
            ArrayList<DocumentSnapshot> links=new ArrayList<>(snap.getDocuments());
            links.sort((x,y)->Long.compare(number(y,"expires"),number(x,"expires")));
            String[] sections={"Received","My bonds","Sent","Expired"};
            int visible350=0;
            for(int group=0;group<sections.length;group++){
                if("active".equals(filter)&&group!=1)continue;
                if("pending".equals(filter)&&group!=0&&group!=2)continue;
                int count=0;
                for(DocumentSnapshot link:links)if(section(link)==group)count++;
                if(count==0)continue;visible350+=count;
                inbox.addView(text(sections[group]+"  ·  "+count,15,0xffffdc96));
                for(DocumentSnapshot link:links)if(section(link)==group)renderLink(link,group);
            }
            if(visible350==0&&!"all".equals(filter))
                inbox.addView(text("active".equals(filter)?"No active bonds":"No pending requests",15,-1));
            else if(links.isEmpty())inbox.addView(text(room==null?"Find someone, then choose Relationship / CP":"Pick a room member below",14,-1));
        }));
    }
    long number(DocumentSnapshot d,String field){
        Object v=d.get(field);return v instanceof Number?((Number)v).longValue():0L;
    }
    int section(DocumentSnapshot d){
        if("active".equals(d.getString("status")))return 1;
        if(number(d,"expires")<=System.currentTimeMillis())return 3;
        return uid.equals(d.getString("sender"))?2:0;
    }
    void renderLink(DocumentSnapshot d,int group){
        String peer=d.getString("peer"),offer=d.getString("offer"),kind=d.getString("type");
        if(peer==null||peer.equals(uid)||offer==null||kind==null)return;
        String name=d.getString("name")==null?"KING member":d.getString("name");
        boolean paid="Girlfriend".equals(kind),sent=uid.equals(d.getString("sender"));
        LinearLayout card=stack();card.setPadding(dp(8),dp(6),dp(8),dp(8));
        card.setBackground(tile(0xff522143,0xff201834,0xff976179,18));
        TextView contact350=text((paid?"Couple":kind)+"  ·  "+name+"   ›",17,0xffffe6bb);
        contact350.setOnClickListener(v->{
            if(current()&&KingDocumentId10036.valid(peer))a.startActivity(new android.content.Intent(a,KingPublicProfileActivity.class)
                .putExtra("uid",peer).putExtra("name",name));
        });
        card.addView(contact350);
        LinearLayout row=new LinearLayout(a);
        if(group==1){
            long days=number(d,"days"),level=number(d,"level"),stage=number(d,"stage");
            boolean done=number(d,"day")==((System.currentTimeMillis()+19800000L)/86400000L);
            card.addView(text("Lv. "+level+"   ·   Stage "+stage+"/3   ·   "+days+" check-ins",14,-1));
            ProgressBar progress=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
            progress.setMax(87);progress.setProgress((int)Math.min(87,days));card.addView(progress);
            card.addView(text(days>=87?"Highest stage reached":(3-days%3)+" check-in(s) to next stage",13,0xffffcde0));
            TextView daily=button(done?"✓ Today":"Check in",()->confirm(peer,kind,offer,"daily","Check in for both of you today?"));
            daily.setEnabled(!done);row.addView(daily,new LinearLayout.LayoutParams(0,-2,1));
            action(row,"Chat",()->{
                if(current())a.startActivity(new android.content.Intent(a,ChatActivity.class).putExtra("peerUid",peer).putExtra("peerName",name));
            });
            action(row,"End CP",()->confirm(peer,kind,offer,"end","End your bond with "+name+"? Shared progress will be lost."+(paid?" No refund.":"")));
        }else if(group==3){
            action(row,"Clear expired request",()->confirm(peer,kind,offer,sent?"cancel":"decline","Remove this expired request?"));
        }else{
            String expiry=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT).format(new Date(number(d,"expires")));
            card.addView(text((paid?(sent?"You pay 5,000 only on acceptance":"Sender pays 5,000 · You pay 0"):"Free")+"\nExpires "+expiry,13,-1));
            if(sent)action(row,"Cancel request",()->confirm(peer,kind,offer,"cancel","Cancel request to "+name+"?"));
            else{
                action(row,"Accept",()->confirm(peer,kind,offer,"accept","Accept "+name+"? "+(paid?"The sender pays 5,000 diamonds. You pay 0.":"Free for both members.")));
                action(row,"Decline",()->confirm(peer,kind,offer,"decline","Decline request from "+name+"?"));
            }
        }
        card.addView(row);inbox.addView(card);
    }
    void action(LinearLayout row,String label,Runnable task){
        row.addView(button(label,task),new LinearLayout.LayoutParams(0,-2,1));
    }
    void invite(String peer,String name){
        if(!current()){toast("Sign in first");return;}
        if(peer==null||peer.isEmpty()||peer.equals(uid)){toast("Choose another member");return;}
        new AlertDialog.Builder(a).setTitle("Pick "+name).setItems(new String[]{"Couple (Girlfriend)  •  5,000 diamonds","Friend  •  Free","Sister  •  Free","Brother  •  Free"},(d,i)->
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
                if("accept".equals(action)&&"active".equals(result)){
                    new AlertDialog.Builder(a).setTitle("♡  You are connected").setMessage("Your new bond starts at Level 1. Check in daily to grow together.").setPositiveButton("Done",null).show();
                }else toast("already".equals(result)?"Already checked in today":"daily".equals(action)?"Checked in for both of you":"pending".equals(result)?"Request sent · no charge yet":"CP · "+result);
            });
          }).show();
    }
}
