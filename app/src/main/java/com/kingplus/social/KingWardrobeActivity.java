package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.firestore.Source;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/** KING Plus original wardrobe. No billing and no third-party/reference assets. */
public class KingWardrobeActivity extends Activity {
    private static final int BG=0xffffffff, INK=0xff292530, MUTED=0xff847d8c, PURPLE=0xff16b9ca;
    private LinearLayout body;
    private LevelSystem.Snapshot progress;
    private FirebaseFirestore db;
    private FirebaseUser me;
    private String category="Frames";
    private Map<?,?> gifts=java.util.Collections.emptyMap();
    private boolean obtainedOnly=true,loading=true,saving=false,profileLoaded=false,ownerCatalog=false;
    private LinearLayout itemRow;
    private int itemCount;
    private String equippedFrame="Minimal Frame",equippedEffect="None",equippedBubble="Classic Purple",equippedBadge="None";
    private String status="Loading verified account collection…";
    private final Map<String,String> extraEquipped=new HashMap<>();

    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView tv(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(10),dp(8),dp(10),dp(8));return t;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        progress=new LevelSystem.Snapshot(1,0,0,0);
        try{db=FirebaseFirestore.getInstance();me=FirebaseAuth.getInstance().getCurrentUser();}catch(Throwable ignored){}
        String requested=getIntent().getStringExtra("category");
        if("All".equals(requested)||"Frames".equals(requested)||"Entrances".equals(requested)||"Bubbles".equals(requested)||"Badges".equals(requested)||"Ride".equals(requested)||"Mic Wave".equals(requested)||"Gift Banner".equals(requested)||"Profile Card".equals(requested)||"Room Frame".equals(requested))category=requested;
        // Backpack is private to the signed-in user; only verified owner can browse all.
        obtainedOnly=true;
        render();
    }

    @Override protected void onStart(){
        super.onStart();
        if(saving)saving=false;
        loadCollection();
    }
    private boolean activeAccount(){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&me!=null&&current!=null&&!current.isAnonymous()&&me.getUid().equals(current.getUid());
    }

    private void loadCollection(){
        if(db==null||!activeAccount()){loading=false;status="Sign in to a permanent KING account to manage cosmetics.";render();return;}
        loading=true;profileLoaded=false;ownerCatalog=false;obtainedOnly=true;status="Loading verified account collection…";render();
        db.collection("public_profiles").document(me.getUid()).get(Source.SERVER).addOnSuccessListener(doc->{
            if(!activeAccount())return;
            equippedFrame=known(doc.getString("equippedFrame"),KingCosmetics.FRAMES,"Minimal Frame");
            equippedEffect=known(doc.getString("entranceEffect"),KingCosmetics.EFFECTS,"Welcome Sparkle");
            equippedBubble=known(doc.getString("chatBubble"),KingCosmetics.BUBBLES,"Classic Purple");
            equippedBadge=known(doc.getString("nameBadge"),KingCosmetics.BADGES,"None");
            for(String field:new String[]{"ride","micWave","giftBanner","profileCard","roomFrameReward"}){String val=doc.getString(field);extraEquipped.put(field,val==null?"None":val);}
            profileLoaded=true;
            String uid=me.getUid();
            com.google.android.gms.tasks.Task<com.google.firebase.firestore.DocumentSnapshot>
                wallet=db.collection("wallets").document(uid).get(Source.SERVER),
                activity=db.collection("king_daily_checkins").document(uid).get(Source.SERVER),
                grant=db.collection("king_vip_identity_grants").document(uid).get(Source.SERVER);
            com.google.android.gms.tasks.Task<com.google.firebase.auth.GetTokenResult> token=me.getIdToken(true);
            com.google.android.gms.tasks.Tasks.whenAllComplete(wallet,activity,grant,token).addOnSuccessListener(this,done->{
                if(!activeAccount())return;
                boolean verified=grant.isSuccessful()&&uid.equals(grant.getResult().get("uid"));
                ownerCatalog=verified&&"000001".equals(grant.getResult().get("vipNumber"))&&token.isSuccessful()
                    &&Boolean.TRUE.equals(token.getResult().getClaims().get("admin"));
                Object items=verified?grant.getResult().get("ownedCosmetics"):null;
                gifts=items instanceof Map?(Map<?,?>)items:java.util.Collections.emptyMap();
                if(!wallet.isSuccessful()&&!activity.isSuccessful()&&!verified){loadFailed();return;}
                Object x=activity.isSuccessful()?activity.getResult().get("activityXp"):null;
                Object r=wallet.isSuccessful()?wallet.getResult().get("rechargeDiamondsTotal"):null;
                long xp=x instanceof Long?Math.max(0L,(Long)x):0L,points=r instanceof Long?Math.max(0L,(Long)r):0L;
                progress=new LevelSystem.Snapshot(ownerCatalog?60:LevelSystem.levelFor(xp),xp,ownerCatalog?30:LevelSystem.vipFor(points),points);
                loading=false;
                status=ownerCatalog?"Owner 000001 • Lv.60 • All styles free":"User "+progress.level+" • VIP "+progress.vipLevel+" • SVIP "+LevelSystem.svipFor(progress.vipLevel);
                if(!wallet.isSuccessful()||!activity.isSuccessful()||!grant.isSuccessful()||!token.isSuccessful())status+=" • Partial collection. Tap to retry.";
                render();
            });
        }).addOnFailureListener(e->loadFailed());
    }
    private void loadFailed(){if(!activeAccount())return;loading=false;profileLoaded=false;ownerCatalog=false;obtainedOnly=true;progress=new LevelSystem.Snapshot(1,0,0,0);status="Collection could not be verified online. Tap Retry.";render();}
    private int number(Object value,int fallback){return value instanceof Number?Math.max(0,((Number)value).intValue()):fallback;}
    private String known(String value,String[] options,String fallback){for(String option:options)if(option.equals(value))return option;return fallback;}

    private void render(){
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(12),dp(10),dp(12),dp(24));sc.addView(body);
        itemRow=null;itemCount=0;
        TextView back=tv("‹  Style Center",22,INK,true);back.setGravity(Gravity.CENTER_VERTICAL);back.setOnClickListener(v->finish());body.addView(back,new LinearLayout.LayoutParams(-1,dp(52)));
        TextView identity=tv("VIP Number  •  Paid Frames  •  Fancy Names    ›",15,Color.WHITE,true);
        identity.setGravity(Gravity.CENTER);identity.setBackground(bg(0xff32244b,14));
        identity.setOnClickListener(v->startActivity(new android.content.Intent(this,KingVipIdentityShopActivity.class)));
        body.addView(identity,new LinearLayout.LayoutParams(-1,dp(56)));
        if(ownerCatalog&&profileLoaded){
        if(getIntent().getBooleanExtra("manageRoom",false)){
            TextView room=tv("Apply room frame   ›",15,INK,true);
            room.setOnClickListener(v->{if(activeAccount()&&ownerCatalog){setResult(RESULT_OK);finish();}});
            body.addView(room,new LinearLayout.LayoutParams(-1,dp(48)));
        }
        LinearLayout modes=new LinearLayout(this);
        for(String mode:new String[]{"All items","Obtained"}){boolean obtained=mode.equals("Obtained");TextView tab=tv(mode,14,obtained==obtainedOnly?Color.WHITE:INK,true);tab.setGravity(Gravity.CENTER);tab.setBackground(bg(obtained==obtainedOnly?PURPLE:Color.WHITE,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(3),0,dp(3),0);modes.addView(tab,lp);tab.setOnClickListener(v->{obtainedOnly=obtained;render();});}
        body.addView(modes);
        } else {obtainedOnly=true;}
        TextView note=tv(status,12,MUTED,false);note.setOnClickListener(v->{if(!loading&&!saving)loadCollection();});body.addView(note);
        if(ownerCatalog&&profileLoaded&&!loading&&activeAccount())addPreview();
        HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);LinearLayout tabs=new LinearLayout(this);
        for(String c:new String[]{"Frames","Ride","Profile Card","Bubbles","Mic Wave","Gift Banner","Entrances","Room Frame","Badges","All"}){String tabName=c.equals("Frames")?"Avatar Frame":c.equals("Bubbles")?"Chat Bubble":c.equals("Entrances")?"Entrance Effects":c;TextView tab=tv(tabName,13,c.equals(category)?Color.WHITE:INK,true);tab.setGravity(Gravity.CENTER);tab.setBackground(bg(c.equals(category)?PURPLE:Color.WHITE,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(44));lp.setMargins(dp(3),0,dp(3),0);tabs.addView(tab,lp);tab.setOnClickListener(v->{category=c;render();});}
        scroll.addView(tabs);body.addView(scroll);
        if(profileLoaded&&!loading&&activeAccount()){
            if(("All".equals(category)||"Frames".equals(category))){section("Avatar Frames");for(String f:KingCosmetics.FRAMES)addFrame(f);}
            if("All".equals(category)||"Entrances".equals(category)){section("Entrance Effects");for(String e:KingCosmetics.EFFECTS)addEffect(e);}
            if("All".equals(category)||"Bubbles".equals(category)){section("Chat Bubbles");for(String x:KingCosmetics.BUBBLES)addBubble(x);}
            if("All".equals(category)||"Ride".equals(category))addExtraSection("Ride","ride","Ride");
            if("All".equals(category)||"Mic Wave".equals(category))addExtraSection("Mic Wave","micWave","Wave");
            if("All".equals(category)||"Gift Banner".equals(category))addExtraSection("Gift Banner","giftBanner","Banner");
            if("All".equals(category)||"Profile Card".equals(category))addExtraSection("Profile Card","profileCard","Card");
            if(("All".equals(category)||"Room Frame".equals(category)))addExtraSection("Room Frame","roomFrameReward","Room");
            if("All".equals(category)||"Badges".equals(category)){section("Name Badges");for(String x:KingCosmetics.BADGES)addBadge(x);}
        }
        body.addView(tv(loading||!profileLoaded?"":ownerCatalog?"All styles included":itemCount==0?"No rewards in this category yet":"Your earned and gifted styles",12,MUTED,false));
        setContentView(sc);
        ViewCompat.setOnApplyWindowInsetsListener(sc,(v,insets)->{Insets area=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());v.setPadding(area.left,area.top,area.right,area.bottom);return insets;});ViewCompat.requestApplyInsets(sc);
    }

    private void addPreview(){
        String frame=equippedFrame,effect=equippedEffect;
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(12),dp(12),dp(12),dp(12));
        card.setBackground(KingCosmetics.idFrame(this,frame));
        TextView avatar=tv(KingCosmetics.frameEmoji(frame)+"  KING  "+KingCosmetics.effectEmoji(effect),26,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);card.addView(avatar,new LinearLayout.LayoutParams(-1,dp(62)));
        TextView cur=tv("Equipped: "+frame+"  •  "+effect,13,Color.WHITE,true);cur.setGravity(Gravity.CENTER);card.addView(cur,new LinearLayout.LayoutParams(-1,dp(42)));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(112));cp.setMargins(0,dp(6),0,dp(14));body.addView(card,cp);
    }

    private void section(String title){itemRow=null;itemCount=0;TextView h=tv(title,18,INK,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(48));p.setMargins(0,dp(6),0,dp(2));body.addView(h,p);}

    private void addFrame(String name){addItem("equippedFrame",name,KingCosmetics.frameEmoji(name),KingCosmetics.requirementFrame(name),KingCosmetics.unlockedFrame(name,progress),name.equals(equippedFrame));}
    private void addEffect(String name){addItem("entranceEffect",name,KingCosmetics.effectEmoji(name),KingCosmetics.requirementEffect(name),KingCosmetics.unlockedEffect(name,progress),name.equals(equippedEffect));}
    private void addBubble(String name){addItem("chatBubble",name,KingCosmetics.bubbleEmoji(name),KingCosmetics.requirementBubble(name),KingCosmetics.unlockedBubble(name,progress),name.equals(equippedBubble));}
    private void addBadge(String name){addItem("nameBadge",name,KingCosmetics.badgeEmoji(name),KingCosmetics.requirementBadge(name),KingCosmetics.unlockedBadge(name,progress),name.equals(equippedBadge));}

    private String extraKind(String field){return "ride".equals(field)?"Ride":"micWave".equals(field)?"Wave":"giftBanner".equals(field)?"Banner":"profileCard".equals(field)?"Card":"roomFrameReward".equals(field)?"Room":"";}
    private void addExtraSection(String title,String field,String kind){
        section(title);for(String name:KingCosmetics.svipItems(kind)){
            if("None".equals(name))continue;
            addItem(field,name,"Ride".equals(kind)?KingCosmetics.rideIcon(name):"Wave".equals(kind)?"∿":"✦",
                "SVIP "+KingCosmetics.svipItem(name,kind),KingCosmetics.extraUnlocked(name,kind,progress),name.equals(extraEquipped.get(field)));
        }
    }
    private boolean gifted(String field,String name){
        Object list=gifts.get(field);
        return list instanceof java.util.List&&((java.util.List<?>)list).contains(name);
    }
    private void addItem(String field,String name,String icon,String requirement,boolean earned,boolean equipped){
        final boolean unlocked=earned||gifted(field,name);
        if(!activeAccount()||!profileLoaded||loading||(!unlocked&&(!ownerCatalog||obtainedOnly)))return;
        if(itemRow==null||itemCount%2==0){
            itemRow=new LinearLayout(this);itemRow.setOrientation(LinearLayout.HORIZONTAL);
            body.addView(itemRow,new LinearLayout.LayoutParams(-1,-2));
        }
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.VERTICAL);row.setGravity(Gravity.CENTER);
        GradientDrawable surface=bg(equipped?0xffe8f8fa:0xfffafafa,16);surface.setStroke(dp(equipped?2:1),equipped?PURPLE:0xffe5e5e5);row.setBackground(surface);
        TextView art=tv(icon.isEmpty()?"◇":icon,30,INK,true);art.setGravity(Gravity.CENTER);
        if("equippedFrame".equals(field)){art.setBackground(KingCosmetics.avatarFrame(this,name,false));if(KingCosmetics.rewardTier(name)>0)art.setText("");}
        else if("chatBubble".equals(field)){art.setBackground(KingCosmetics.rewardTier(name)>0?KingCosmetics.bubble247(name,getResources().getDisplayMetrics().density):bg(KingCosmetics.bubbleColor(name),16));art.setTextColor(Color.WHITE);}
        if(!extraKind(field).isEmpty()){art.setBackground(KingCosmetics.idFrame(this,name));art.setTextColor(Color.WHITE);}
        row.addView(art,new LinearLayout.LayoutParams(dp(88),dp(76)));
        TextView label=tv(name+"\n"+(equipped?"Wearing":gifted(field,name)?"Gifted":unlocked?"Permanent":"Requires "+requirement),13,INK,true);label.setGravity(Gravity.CENTER);
        row.addView(label,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams((getResources().getDisplayMetrics().widthPixels-dp(44))/2,dp(164));p.setMargins(dp(4),dp(4),dp(4),dp(4));itemRow.addView(row,p);itemCount++;
        row.setOnClickListener(v->{
            TextView preview=tv(icon+"  "+name+"\n"+(unlocked?"Available":"Locked • "+requirement),18,INK,true);
            preview.setGravity(Gravity.CENTER);preview.setMinHeight(dp(112));
            if("equippedFrame".equals(field))preview.setBackground(KingCosmetics.idFrame(this,name));
            if("chatBubble".equals(field)){preview.setBackground(KingCosmetics.rewardTier(name)>0?KingCosmetics.bubble247(name,getResources().getDisplayMetrics().density):bg(KingCosmetics.bubbleColor(name),16));preview.setTextColor(Color.WHITE);}
            AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Preview").setNegativeButton("Close",null);
            if(("entranceEffect".equals(field)||"ride".equals(field))&&!"None".equals(name)){android.widget.FrameLayout stage=new android.widget.FrameLayout(this);stage.setMinimumHeight(dp(260));KingEntranceView fx=new KingEntranceView(this,"KING Plus","ride".equals(field)?"Welcome Sparkle":name,equippedFrame,"ride".equals(field)?name:"None");stage.addView(fx,new android.widget.FrameLayout.LayoutParams(-1,dp(260)));dialog.setView(stage);stage.post(()->fx.start(null));}
            else if("equippedFrame".equals(field)){preview.setBackground(KingCosmetics.avatarFrame(this,name,false));preview.setText(name);dialog.setView(preview);}
            else if("profileCard".equals(field)){preview.setBackground(KingCosmetics.profileCard(this,name));preview.setText("♛ KING Plus\n"+name);dialog.setView(preview);}
            else if("roomFrameReward".equals(field)){KingRoomStageView stage=new KingRoomStageView(this,"Royal");stage.setMinimumHeight(dp(240));stage.setFrame(KingRoomFrame.from("svip"+KingCosmetics.svipItem(name,"Room")));dialog.setView(stage);}
            else if("micWave".equals(field)||"giftBanner".equals(field)){KingRewardPreview239 demo=new KingRewardPreview239(this,field,name);dialog.setView(demo);}
            else dialog.setView(preview);
            if(unlocked&&!equipped&&profileLoaded&&!loading&&!saving)dialog.setPositiveButton(earned&&KingCosmetics.rewardTier(name)>0&&extraKind(field).isEmpty()?"Apply matching set":"Dress up",(di,which)->saveItem(field,name));
            if(equipped&&unlocked&&profileLoaded&&!loading&&!saving){
                String fallback="equippedFrame".equals(field)?"Minimal Frame":"entranceEffect".equals(field)?"None":"chatBubble".equals(field)?"Classic Purple":"None";
                if(!fallback.equals(name))dialog.setNeutralButton("Undress",(di,which)->saveItem(field,fallback));
            }
            dialog.show();
        });
    }

    private void saveItem(String field,String name){
        if(!activeAccount()||!profileLoaded||loading||saving)return;

        boolean allowed="equippedFrame".equals(field)?KingCosmetics.unlockedFrame(name,progress):
            "entranceEffect".equals(field)?KingCosmetics.unlockedEffect(name,progress):
            "chatBubble".equals(field)?KingCosmetics.unlockedBubble(name,progress):
            "nameBadge".equals(field)?KingCosmetics.unlockedBadge(name,progress):!extraKind(field).isEmpty()&&KingCosmetics.extraUnlocked(name,extraKind(field),progress);
        if(!allowed&&!gifted(field,name))return;
        saving=true;status="Saving "+name+"…";render();
        Map<String,Object> m=new HashMap<>();m.put("action","equip");m.put("field",field);m.put("name",name);
        FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call(m).addOnSuccessListener(this,v->{
            if(!activeAccount())return;
            if("equippedFrame".equals(field)){equippedFrame=name;KingCosmetics.setFrame(this,name);}
            else if("entranceEffect".equals(field)){equippedEffect=name;KingCosmetics.setEffect(this,name);}
            else if("chatBubble".equals(field)){equippedBubble=name;KingCosmetics.setBubble(this,name);}
            else if("nameBadge".equals(field)){equippedBadge=name;KingCosmetics.setBadge(this,name);}
            else if(!extraKind(field).isEmpty())extraEquipped.put(field,name);
            if(allowed&&KingCosmetics.rewardTier(name)>0&&extraKind(field).isEmpty()){
                if(!(v.getData() instanceof Map)||!Boolean.TRUE.equals(((Map<?,?>)v.getData()).get("matchingSets"))){saving=false;loadCollection();return;}
                String[] parts=name.split(" ");
                equippedBubble=parts[0]+" Bubble "+parts[2];KingCosmetics.setBubble(this,equippedBubble);
                equippedEffect=parts[0]+" Arrival "+parts[2];KingCosmetics.setEffect(this,equippedEffect);
                {equippedFrame=parts[0]+" Royal "+parts[2];KingCosmetics.setFrame(this,equippedFrame);}
            }
            saving=false;status=name+" • synced to your account"+("roomFrameReward".equals(field)?" • apply from your Party room controls":"");render();
        }).addOnFailureListener(this,e->{if(!activeAccount())return;saving=false;status="Cloud sync failed. Previous equipped item retained. Tap to retry.";render();});
    }
}
