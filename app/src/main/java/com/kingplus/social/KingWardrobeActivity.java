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
    private boolean obtainedOnly=true,loading=true,saving=false,profileLoaded=false,ownerCatalog=false,verifiedCollection=false;
    private LinearLayout itemRow;
    private int itemCount,catalogSeen,pageIndex;
    private static final int PAGE_SIZE=12;
    private String pendingSection;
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
        String requested=b==null?getIntent().getStringExtra("category"):b.getString("currentCategory");
        if("All".equals(requested)||"Frames".equals(requested)||"Entrances".equals(requested)||"Bubbles".equals(requested)||"Badges".equals(requested)||"Ride".equals(requested)||"Mic Wave".equals(requested)||"Gift Banner".equals(requested)||"Profile Card".equals(requested)||"Room Frame".equals(requested))category=requested;
        // Backpack is private to the signed-in user; only verified owner can browse all.
        obtainedOnly=true;
        render();
    }

    @Override protected void onStart(){
        super.onStart();
        if(saving)return;
        loadCollection();
    }
    private boolean activeAccount(){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&me!=null&&current!=null&&me.getUid().equals(current.getUid());
    }

    private void loadCollection(){
        if(db==null||!activeAccount()){loading=false;status="Sign in to a KING account to manage cosmetics.";render();return;}
        final int loadedAt=++saveRevision323;
        loading=true;profileLoaded=false;ownerCatalog=false;verifiedCollection=false;gifts=java.util.Collections.emptyMap();progress=new LevelSystem.Snapshot(1,0,0,0);status="Loading verified account collection…";render();
        db.collection("public_profiles").document(me.getUid()).get(Source.SERVER).addOnSuccessListener(doc->{
            if(!activeAccount()||loadedAt!=saveRevision323)return;
            equippedFrame=known(KingPublicStyle323.read(doc,"equippedFrame"),KingCosmetics.FRAMES,"Minimal Frame");
            equippedEffect=known(KingPublicStyle323.read(doc,"entranceEffect"),KingCosmetics.EFFECTS,"None");
            equippedBubble=known(KingPublicStyle323.read(doc,"chatBubble"),KingCosmetics.BUBBLES,"Classic Purple");
            equippedBadge=known(doc.getString("nameBadge"),KingCosmetics.BADGES,"None");
            for(String field:new String[]{"ride","micWave","giftBanner","profileCard","roomFrameReward"}){String val=doc.getString(field);extraEquipped.put(field,val==null?"None":val);}
            profileLoaded=true;
            KingPublicStyle323.restore(this,doc);
            if(doc.exists()){
                equippedFrame=KingCosmetics.frame(this);
                equippedEffect=KingCosmetics.effect(this);
                equippedBubble=KingCosmetics.bubble(this);
            }
            loading=false;status="Frames, chat bubbles and entrances are free for everyone";render();
            if(me.isAnonymous())return;
            String uid=me.getUid();
            me.getIdToken(true).continueWithTask(token->{
                if(!token.isSuccessful())throw token.getException();
                return FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call();
            }).addOnSuccessListener(this,result->{
                if(!activeAccount()||!uid.equals(me.getUid())||loadedAt!=saveRevision323)return;
                if(!(result.getData() instanceof Map)){loadFailed();return;}
                Map<?,?> data=(Map<?,?>)result.getData();
                if(!Boolean.TRUE.equals(data.get("ok"))){loadFailed();return;}
                verifiedCollection=true;ownerCatalog=Boolean.TRUE.equals(data.get("ownerCatalog"));
                
                Object items=data.get("ownedCosmetics");
                gifts=items instanceof Map?(Map<?,?>)items:java.util.Collections.emptyMap();
                Object x=data.get("activityXp"),r=data.get("rechargeDiamondsTotal");
                long xp=x instanceof Number?Math.max(0L,((Number)x).longValue()):0L,points=r instanceof Number?Math.max(0L,((Number)r).longValue()):0L;
                progress=new LevelSystem.Snapshot(ownerCatalog?60:number(data.get("activityLevel"),1),xp,ownerCatalog?30:number(data.get("vipLevel"),0),points);

                loading=false;
                if(ownerCatalog){
                    for(String key:new String[]{"equippedFrame","entranceEffect","chatBubble"}){
                        String pending=KingCosmetics.pendingValue316(this,key);
                        if(pending!=null){
                            String current="equippedFrame".equals(key)?equippedFrame:"entranceEffect".equals(key)?equippedEffect:equippedBubble;
                            if(pending.equals(current))continue;
                            status="Device selection • tap Use this item to sync "+KingCosmetics.displayName(pending);
                            render();return;
                        }
                    }
                }
                status=ownerCatalog?KingOwner335.LABEL+" • Lv.60 • All styles free":"User "+progress.level+" • VIP "+progress.vipLevel+" • SVIP "+LevelSystem.svipFor(progress.vipLevel);
                render();
            }).addOnFailureListener(this,e->{if(loadedAt==saveRevision323)unavailable316(e);});
        }).addOnFailureListener(e->{if(loadedAt==saveRevision323)loadFailed();});
    }
    private void unavailable316(Exception error){
        if(!activeAccount())return;
        if(!profileLoaded||!KingWear316.transientFailure(error)){loadFailed();return;}
        final int checkAt=saveRevision323;
        KingWear316.verify(me).addOnCompleteListener(this,t->{
            if(!activeAccount()||checkAt!=saveRevision323)return;
            if(!t.isSuccessful()||!Boolean.TRUE.equals(t.getResult())){loadFailed();return;}
            ownerCatalog=true;loading=false;progress=new LevelSystem.Snapshot(60,0,30,0);

            equippedFrame=KingCosmetics.frame(this);equippedEffect=KingCosmetics.effect(this);equippedBubble=KingCosmetics.bubble(this);
            status=KingOwner335.LABEL;render();
        });
    }
    private void loadFailed(){if(!activeAccount())return;loading=false;verifiedCollection=false;ownerCatalog=false;gifts=java.util.Collections.emptyMap();progress=new LevelSystem.Snapshot(1,0,0,0);status="Reward service unavailable. Free items are visible. Frames, bubbles and entrances are free for everyone.";render();}
    private int number(Object value,int fallback){return value instanceof Number?Math.max(0,((Number)value).intValue()):fallback;}
    private String known(String value,String[] options,String fallback){for(String option:options)if(option.equals(value))return option;return fallback;}

    private int group326;
    private android.widget.GridView grid326;
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);out.putString("currentCategory",category);
    }
    private void exitGallery326(){
        if(category.equals(getIntent().getStringExtra("category"))){finish();return;}
        category="Frames";pageIndex=0;render();
    }
    @Override public void onBackPressed(){
        if("Entrances".equals(category)||"Bubbles".equals(category))exitGallery326();else super.onBackPressed();
    }
    private void gallery326(){
        final boolean chat="Bubbles".equals(category);
        final String currentKey=chat?equippedBubble:equippedEffect;
        int first=grid326==null?0:grid326.getFirstVisiblePosition();
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff14102a);
        TextView title=tv(chat?"‹   Chat Effects":"‹   Entrance Effects",21,Color.WHITE,true);
        title.setOnClickListener(v->exitGallery326());
        root.addView(title);
        TextView current=tv(loading||saving?status:"Wearing  •  "+(chat?KingCosmetics.displayName(currentKey):KingEntranceView.entryLabel299(currentKey)),13,0xffffd585,true);
        current.setOnClickListener(v->{if(!loading&&!saving&&activeAccount())showEntry326(currentKey);});
        root.addView(current);
        java.util.ArrayList<String> items=new java.util.ArrayList<>();
        int[] count=new int[4];
        for(String key:(chat?KingCosmetics.BUBBLES:KingCosmetics.EFFECTS)){
            int g=KingEntranceView.svipEntryRank301(key)>0?2:KingEntranceView.vipEntryRank299(key)>0?1:
                (KingWolf333.KEY.equals(key)||KingWelcomeGif294.ENTRY.equals(key))?0:3;
            if(chat){
                int index=KingWelcomeGif294.chatIndex(key);
                g=index>30?2:index>0?1:KingWelcomeGif294.BUBBLE.equals(key)?0:3;
            }
            if(g==3)continue;
            count[0]++;
            if(g!=0)count[g]++;
            if(group326==g||group326==0&&g!=3)items.add(key);
        }
        LinearLayout tabs=new LinearLayout(this);
        String[] names={"All","VIP","SVIP"};
        for(int i=0;i<names.length;i++){
            final int selected=i;
            TextView t=tv(names[i]+" "+count[i],13,group326==i?INK:Color.WHITE,true);
            t.setPadding(0,dp(10),0,dp(10));t.setGravity(Gravity.CENTER);
            if(group326==i)t.setBackground(bg(0xffffd585,18));
            t.setOnClickListener(v->{group326=selected;grid326=null;gallery326();});
            tabs.addView(t,new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(tabs);
        android.widget.GridView grid=new android.widget.GridView(this);
        grid326=grid;
        grid.setNumColumns(2);grid.setHorizontalSpacing(dp(8));grid.setVerticalSpacing(dp(8));
        grid.setPadding(dp(8),dp(10),dp(8),dp(14));
        grid.setAdapter(new android.widget.BaseAdapter(){
            public int getCount(){return items.size();}
            public String getItem(int p){return items.get(p);}
            public long getItemId(int p){return p;}
            public View getView(int p,View recycled,android.view.ViewGroup parent){
                String key=getItem(p);
                LinearLayout card=(LinearLayout)recycled;
                if(card==null){
                    card=new LinearLayout(KingWardrobeActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    if(chat){
                        LinearLayout sample=new LinearLayout(KingWardrobeActivity.this);
                        sample.addView(chatText327("Hi",13));
                        card.addView(sample,-1,dp(88));
                    }else card.addView(new KingEntryTile326(KingWardrobeActivity.this),-1,dp(88));
                    TextView icon=tv("",30,Color.WHITE,true);icon.setGravity(Gravity.CENTER);
                    card.addView(icon,-1,dp(88));
                    TextView label=tv("",12,Color.WHITE,true);label.setGravity(Gravity.CENTER);
                    label.setPadding(dp(3),0,dp(3),dp(4));
                    label.setMaxLines(3);label.setEllipsize(android.text.TextUtils.TruncateAt.END);
                    card.addView(label,-1,dp(68));
                }
                boolean worn=key.equals(currentKey);
                GradientDrawable bgCard=bg(0xff2b2148,14);
                bgCard.setStroke(dp(worn?2:1),worn?0xffffd585:0xff493967);card.setBackground(bgCard);
                if(chat){
                    LinearLayout sample=(LinearLayout)card.getChildAt(0);
                    bindChat327(sample,key);
                    card.getChildAt(1).setVisibility(View.GONE);
                }else{
                KingEntryTile326 tile=(KingEntryTile326)card.getChildAt(0);
                TextView icon=(TextView)card.getChildAt(1);
                boolean gif=KingEntryTile326.animated(key);
                tile.setVisibility(gif?View.VISIBLE:View.GONE);icon.setVisibility(gif?View.GONE:View.VISIBLE);
                if(gif)tile.bind(key);else icon.setText(KingCosmetics.effectEmoji(key));
                }
                TextView text=(TextView)card.getChildAt(2);
                text.setTextColor(worn?0xffffd585:Color.WHITE);
                text.setText((worn?"✓  ":"")+(chat?KingCosmetics.displayName(key):KingEntranceView.entryLabel299(key)).replace(" • ","\n"));
                return card;
            }
        });
        grid.setOnItemClickListener((adapter,v,p,id)->showEntry326(items.get(p)));
        root.addView(grid,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root,(v,insets)->{
            Insets a=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());
            v.setPadding(a.left,a.top,a.right,a.bottom);return insets;
        });ViewCompat.requestApplyInsets(root);
        grid.setSelection(Math.max(0,first));
    }
    private TextView chatText327(String message,int size){
        TextView t=tv(message,size,Color.WHITE,true);
        t.setGravity(Gravity.CENTER);t.setPadding(0,0,0,0);
        return t;
    }
    private void bindChat327(LinearLayout sample,String key){
        if(!KingWelcomeGif294.applyChatStyle(sample,key)){
            sample.setBackground(bg(KingCosmetics.bubbleColor(key),16));
            sample.setPadding(dp(10),dp(6),dp(10),dp(6));
        }
    }
    private void showEntry326(String key){
        if("Bubbles".equals(category)){
            showItem326("chatBubble",key,KingCosmetics.bubbleEmoji(key),"",activeAccount(),key.equals(equippedBubble),KingCosmetics.displayName(key));
            return;
        }
        if(KingWolf333.KEY.equals(key)){
            if(!activeAccount()||loading||saving)return;
            boolean wearing=key.equals(equippedEffect);
            android.widget.FrameLayout screen=new android.widget.FrameLayout(this);
            screen.setBackgroundColor(0xff14102a);
            KingEntranceView preview=new KingEntranceView(this,KingEntranceView.previewName299(),"None","Minimal Frame",key);
            screen.addView(preview,new android.widget.FrameLayout.LayoutParams(-1,dp(370)));
            new AlertDialog.Builder(this).setTitle("Desert Wolf • Room entry").setView(screen)
                .setNegativeButton("Close",null)
                .setPositiveButton(wearing?"Remove":"Use this item",(d,w)->saveItem("entranceEffect",wearing?"None":key)).show();
            screen.post(()->preview.start(()->{}));
            return;
        }
        showItem326("entranceEffect",key,KingCosmetics.effectEmoji(key),"",activeAccount(),key.equals(equippedEffect),KingEntranceView.entryLabel299(key));
    }

    private android.widget.ImageView ridePoster342(String clip){
        android.widget.ImageView poster=new android.widget.ImageView(this);
        poster.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        try(java.io.InputStream in=getAssets().open("ride342/"+KingWolf333.index(clip)+".webp")){
            poster.setImageBitmap(android.graphics.BitmapFactory.decodeStream(in));
        }catch(java.io.IOException e){android.util.Log.w("KingRide","Preview missing",e);}
        return poster;
    }
    private void render(){
        if("Entrances".equals(category)||"Bubbles".equals(category)){gallery326();return;}
        grid326=null;group326=0;
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);
        body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(12),dp(10),dp(12),dp(24));sc.addView(body);
        itemRow=null;itemCount=0;catalogSeen=0;pendingSection=null;
        TextView back=tv("‹  My Backpack",22,INK,true);back.setGravity(Gravity.CENTER_VERTICAL);back.setOnClickListener(v->finish());body.addView(back,new LinearLayout.LayoutParams(-1,dp(52)));
        TextView entry=tv("✨   Entrance Effects   •   42 animated   ›",15,0xffffd585,true);
        entry.setGravity(Gravity.CENTER);entry.setBackground(bg(0xff251945,14));
        entry.setOnClickListener(v->{category="Entrances";render();});
        body.addView(entry,new LinearLayout.LayoutParams(-1,dp(50)));
        TextView chat=tv("Chat Effects   •   40 animated   ›",15,0xffa6f5ff,true);
        chat.setGravity(Gravity.CENTER);chat.setBackground(bg(0xff30234c,14));
        chat.setOnClickListener(v->{category="Bubbles";render();});
        body.addView(chat,new LinearLayout.LayoutParams(-1,dp(50)));
        TextView rides=tv("Riding Effects   •   5 SVIP rides   ›",15,0xffffd68e,true);
        rides.setGravity(Gravity.CENTER);rides.setBackground(bg(0xff402447,14));
        rides.setOnClickListener(v->{category="Ride";pageIndex=0;render();});
        if(!"Ride".equals(category))body.addView(rides,new LinearLayout.LayoutParams(-1,dp(50)));
        if(!loading&&activeAccount()){
            if("Ride".equals(category)){
                LinearLayout pair=null;
                int pos=0;
                for(String clip:KingCosmetics.svipItems("Ride")){
                    if("None".equals(clip))continue;
                    boolean unlocked=KingCosmetics.extraUnlocked(clip,"Ride",progress)||gifted("ride",clip);
                    String title=KingCosmetics.displayName(clip);
                    if(pos++%2==0){
                        pair=new LinearLayout(this);pair.setGravity(Gravity.CENTER);
                        body.addView(pair,new LinearLayout.LayoutParams(-1,-2));
                    }
                    boolean wearing=clip.equals(extraEquipped.get("ride"));
                    LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.VERTICAL);
                    row.setGravity(Gravity.CENTER);row.setPadding(dp(5),dp(5),dp(5),dp(9));
                    row.setBackground(bg(wearing?0xff643413:0xff211734,14));
                    android.widget.ImageView poster=ridePoster342(clip);
                    row.addView(poster,new LinearLayout.LayoutParams(-1,dp(110)));
                    TextView label=tv(title,14,0xffffdc97,true);label.setGravity(Gravity.CENTER);
                    row.addView(label,new LinearLayout.LayoutParams(-1,-2));
                    TextView state=tv(wearing?"✓ Wearing":unlocked?"Preview":"Locked  •  Preview",12,wearing?0xffffdf96:0xffe1d5ff,false);
                    state.setGravity(Gravity.CENTER);row.addView(state,new LinearLayout.LayoutParams(-1,-2));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
                    lp.setMargins(dp(3),dp(3),dp(3),dp(3));pair.addView(row,lp);
                    row.setOnClickListener(v->{
                        if(loading||saving||!activeAccount())return;
                        android.widget.FrameLayout stage=new android.widget.FrameLayout(this);
                        stage.setBackgroundColor(0xff14102a);
                        KingEntranceView demo=new KingEntranceView(this,KingEntranceView.previewName299(),"None","Minimal Frame",clip);
                        stage.addView(demo,new android.widget.FrameLayout.LayoutParams(-1,dp(370)));
                        AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(title).setView(stage).setNegativeButton("Close",null);
                        if(wearing||unlocked)dialog.setPositiveButton(wearing?"Remove":"Use this item",(d,w)->saveItem("ride",wearing?"None":clip));
                        dialog.show();
                        stage.post(()->demo.start(null));
                    });
                }
            }else{
                TextView free=tv("Royal Welcome Wings   •   Free forever   ›",15,0xff664115,true);
                free.setGravity(Gravity.CENTER);free.setBackground(bg(0xffffedbf,14));
                body.addView(free,new LinearLayout.LayoutParams(-1,dp(54)));
                free.setOnClickListener(v->showItem326("equippedFrame",KingWelcomeGif294.FRAME,"","Free forever",true,
                    KingWelcomeGif294.FRAME.equals(equippedFrame),"Royal Welcome Wings"));
            }
        }
        TextView identity=tv("My Rewards & Gifts\nChoose each style independently • no purchase required",14,Color.WHITE,true);
        identity.setGravity(Gravity.CENTER);identity.setBackground(bg(0xff32244b,14));
        body.addView(identity,new LinearLayout.LayoutParams(-1,dp(62)));
        if(ownerCatalog&&profileLoaded&&!loading){
        if(getIntent().getBooleanExtra("manageRoom",false)){
            TextView room=tv("Apply room frame   ›",15,INK,true);
            room.setOnClickListener(v->{if(activeAccount()&&ownerCatalog){setResult(RESULT_OK);finish();}});
            body.addView(room,new LinearLayout.LayoutParams(-1,dp(48)));
        }
        LinearLayout modes=new LinearLayout(this);
        for(String mode:new String[]{"All items","Obtained"}){boolean obtained=mode.equals("Obtained");TextView tab=tv(mode,14,obtained==obtainedOnly?Color.WHITE:INK,true);tab.setGravity(Gravity.CENTER);tab.setBackground(bg(obtained==obtainedOnly?PURPLE:Color.WHITE,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(3),0,dp(3),0);modes.addView(tab,lp);tab.setOnClickListener(v->{obtainedOnly=obtained;pageIndex=0;render();});}
        body.addView(modes);
        } else {obtainedOnly=true;}
        TextView note=tv(status,12,MUTED,false);note.setOnClickListener(v->{if(!loading&&!saving)loadCollection();});body.addView(note);
        if(profileLoaded&&!loading&&activeAccount()&&!"Ride".equals(category))addPreview();
        HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);LinearLayout tabs=new LinearLayout(this);
        for(String c:new String[]{"Frames","Bubbles","Entrances","Ride","Profile Card","Mic Wave","Gift Banner","Room Frame","Badges","All"}){String tabName=c.equals("Frames")?"Avatar Frame":c.equals("Bubbles")?"Chat Bubble":c.equals("Entrances")?"Entrance Effects":c;TextView tab=tv(tabName,13,c.equals(category)?Color.WHITE:INK,true);tab.setGravity(Gravity.CENTER);tab.setBackground(bg(c.equals(category)?PURPLE:Color.WHITE,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(44));lp.setMargins(dp(3),0,dp(3),0);tabs.addView(tab,lp);tab.setOnClickListener(v->{category=c;pageIndex=0;render();});}
        scroll.addView(tabs);body.addView(scroll);
        if(!loading&&activeAccount()){
            if(("All".equals(category)||"Frames".equals(category))){section("Avatar Frames");for(String f:KingCosmetics.FRAMES)if(KingCosmetics.inCurrentCatalog(f))addFrame(f);}
            if("All".equals(category)||"Entrances".equals(category)){section("Entrance Effects");for(String e:KingCosmetics.EFFECTS)if(KingEntryTile326.animated(e))addEffect(e);}
            if("All".equals(category)||"Bubbles".equals(category)){section("Chat Bubbles");for(String x:KingCosmetics.BUBBLES)if(KingWelcomeGif294.chatIndex(x)>0)addBubble(x);}
            if("All".equals(category))addExtraSection("SVIP Rides","ride","Ride");
            if("All".equals(category)||"Mic Wave".equals(category))addExtraSection("Mic Wave","micWave","Wave");
            if("All".equals(category)||"Gift Banner".equals(category))addExtraSection("Gift Banner","giftBanner","Banner");
            if("All".equals(category)||"Profile Card".equals(category))addExtraSection("Profile Card","profileCard","Card");
            if(("All".equals(category)||"Room Frame".equals(category)))addExtraSection("Room Frame","roomFrameReward","Room");
            if("All".equals(category)||"Badges".equals(category)){section("Name Badges");for(String x:KingCosmetics.BADGES)addBadge(x);}
        }
        if(!loading&&activeAccount()&&catalogSeen==0&&!"Ride".equals(category)){
            body.addView(tv("No items available in this category yet.",14,INK,true));
            TextView refresh=tv("Refresh collection",15,PURPLE,true);
            refresh.setOnClickListener(v->{if(!saving&&!loading)loadCollection();});
            body.addView(refresh,new LinearLayout.LayoutParams(-1,dp(52)));
        }
        if(!loading&&activeAccount()&&catalogSeen>0){
            int pages=(catalogSeen+PAGE_SIZE-1)/PAGE_SIZE;
            if(pageIndex>=pages){pageIndex=pages-1;render();return;}
            if(pages>1){LinearLayout navigation=new LinearLayout(this);navigation.setGravity(Gravity.CENTER);
                TextView prev=tv("‹ Previous",14,INK,true),next=tv("Next ›",14,INK,true);
                prev.setEnabled(pageIndex>0);next.setEnabled(pageIndex+1<pages);
                prev.setAlpha(prev.isEnabled()?1f:.35f);next.setAlpha(next.isEnabled()?1f:.35f);
                prev.setOnClickListener(v->{if(pageIndex>0){pageIndex--;render();}});
                next.setOnClickListener(v->{if(pageIndex+1<pages){pageIndex++;render();}});
                navigation.addView(prev,new LinearLayout.LayoutParams(0,dp(48),1));
                TextView page=tv((pageIndex+1)+" / "+pages,13,MUTED,true);page.setGravity(Gravity.CENTER);navigation.addView(page);
                navigation.addView(next,new LinearLayout.LayoutParams(0,dp(48),1));body.addView(navigation);
            }
        }
        body.addView(tv(loading||!activeAccount()?"":ownerCatalog?"All styles included":obtainedOnly?"Free, earned and gifted styles":"Locked styles can be previewed; earn or receive them to use.",12,MUTED,false));
        setContentView(sc);
        ViewCompat.setOnApplyWindowInsetsListener(sc,(v,insets)->{Insets area=insets.getInsets(WindowInsetsCompat.Type.systemBars()|WindowInsetsCompat.Type.displayCutout());v.setPadding(area.left,area.top,area.right,area.bottom);return insets;});ViewCompat.requestApplyInsets(sc);
    }

    private void addPreview(){
        String frame=equippedFrame,effect=equippedEffect;
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(12),dp(12),dp(12),dp(12));
        card.setBackground(KingCosmetics.idFrame(this,frame));
        TextView avatar=tv(KingCosmetics.frameEmoji(frame)+"  KING  "+KingCosmetics.effectEmoji(effect),26,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);card.addView(avatar,new LinearLayout.LayoutParams(-1,dp(62)));
        TextView cur=tv("Frame: "+KingCosmetics.displayName(frame)+"\nBubble: "+KingCosmetics.displayName(equippedBubble)+"\nEntry: "+KingEntranceView.entryLabel299(effect),12,Color.WHITE,true);cur.setGravity(Gravity.CENTER);card.addView(cur,new LinearLayout.LayoutParams(-1,dp(78)));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(164));cp.setMargins(0,dp(6),0,dp(14));body.addView(card,cp);
    }

    private void section(String title){itemRow=null;itemCount=0;pendingSection=title;}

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
        if(me!=null&&me.isAnonymous()&&!"ride".equals(field)&&!KingPublicStyle323.allowed(field,name))return;
        final boolean unlocked=KingPublicStyle323.allowed(field,name)||earned||(verifiedCollection&&gifted(field,name));
        if(!activeAccount()||loading)return;
        boolean previewRide="Ride".equals(category)&&"ride".equals(field);
        if(!previewRide&&(!unlocked&&(!ownerCatalog||obtainedOnly)))return;
        int index=catalogSeen++;if(index/PAGE_SIZE!=pageIndex)return;
        if(pendingSection!=null){TextView heading=tv(pendingSection,18,INK,true);body.addView(heading,new LinearLayout.LayoutParams(-1,dp(48)));pendingSection=null;}
        if(itemRow==null||itemCount%2==0){
            itemRow=new LinearLayout(this);itemRow.setOrientation(LinearLayout.HORIZONTAL);
            body.addView(itemRow,new LinearLayout.LayoutParams(-1,-2));
        }
        LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.VERTICAL);row.setGravity(Gravity.CENTER);
        GradientDrawable surface=bg(equipped?0xffe8f8fa:0xfffafafa,16);surface.setStroke(dp(equipped?2:1),equipped?PURPLE:0xffe5e5e5);row.setBackground(surface);
        TextView art=tv(icon.isEmpty()?"◇":icon,30,INK,true);art.setGravity(Gravity.CENTER);
        if("equippedFrame".equals(field)){if(KingWelcomeGif294.isAvatarGif(name))art.setLayerType(View.LAYER_TYPE_SOFTWARE,null);art.setBackground(KingCosmetics.avatarFrame(this,name,false));if(KingCosmetics.rewardTier(name)>0||KingWelcomeGif294.FRAME.equals(name))art.setText("");}
        else if("chatBubble".equals(field)){if(KingWelcomeGif294.BUBBLE.equals(name))art.setLayerType(View.LAYER_TYPE_SOFTWARE,null);art.setBackground(KingWelcomeGif294.BUBBLE.equals(name)?new KingWelcomeGif294(this,"bubble"):KingCosmetics.rewardTier(name)>0?KingCosmetics.bubble247(name,getResources().getDisplayMetrics().density):bg(KingCosmetics.bubbleColor(name),16));art.setTextColor(Color.WHITE);}
        if(!extraKind(field).isEmpty()){art.setBackground(KingCosmetics.idFrame(this,name));art.setTextColor(Color.WHITE);}
        if("ride".equals(field)){
            row.addView(ridePoster342(name),new LinearLayout.LayoutParams(-1,dp(76)));
        }else row.addView(art,new LinearLayout.LayoutParams(dp(88),dp(76)));
        String shownName299="entranceEffect".equals(field)?KingEntranceView.entryLabel299(name):KingCosmetics.displayName(name);
        TextView label=tv(shownName299+"\n"+(equipped?"Wearing":KingPublicStyle323.allowed(field,name)?"Free for everyone":gifted(field,name)?"Gifted":unlocked?"Permanent":"Requires "+requirement),13,INK,true);label.setGravity(Gravity.CENTER);
        row.addView(label,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams((getResources().getDisplayMetrics().widthPixels-dp(44))/2,dp(164));p.setMargins(dp(4),dp(4),dp(4),dp(4));itemRow.addView(row,p);itemCount++;
        row.setOnClickListener(v->showItem326(field,name,icon,requirement,unlocked,equipped,shownName299));
    }
    private void showItem326(String field,String name,String icon,String requirement,boolean unlocked,boolean equipped,String shownName299){
            TextView preview=tv(icon+"  "+shownName299+"\n"+(unlocked?"Available":"Locked • "+requirement),18,INK,true);
            preview.setGravity(Gravity.CENTER);preview.setMinHeight(dp(112));
            if(KingWelcomeGif294.FRAME.equals(name)){
                preview.setText("");preview.setMinHeight(dp(192));preview.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
                preview.setBackground(KingCosmetics.avatarFrame(this,name,false));
            }else if("equippedFrame".equals(field))preview.setBackground(KingCosmetics.idFrame(this,name));
            AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("entranceEffect".equals(field)?KingEntranceView.entryLabel299(name):"Preview").setNegativeButton("Close",null);
            if("chatBubble".equals(field)){
                LinearLayout sample=new LinearLayout(this);
                sample.addView(chatText327("Welcome to KING Plus",16));
                bindChat327(sample,name);
                dialog.setTitle(shownName299);dialog.setView(sample);
            }
            else if(("entranceEffect".equals(field)||"ride".equals(field))&&!"None".equals(name)){android.widget.FrameLayout stage=new android.widget.FrameLayout(this);stage.setBackgroundColor(0xff14102a);stage.setMinimumHeight(dp(260));if("ride".equals(field))dialog.setTitle(shownName299+(unlocked?"":" • Locked"));KingEntranceView fx=new KingEntranceView(this,KingEntranceView.previewName299(),"ride".equals(field)?"None":name,equippedFrame,"ride".equals(field)?name:"None");stage.addView(fx,new android.widget.FrameLayout.LayoutParams(-1,dp(260)));dialog.setView(stage);stage.post(()->fx.start(null));}
            else if("equippedFrame".equals(field)){android.widget.FrameLayout holder=new android.widget.FrameLayout(this);holder.setMinimumHeight(dp(170));KingProfileAvatar avatar=new KingProfileAvatar(this,KingEntranceView.previewName299(),26);avatar.setCosmeticFrame(name);holder.addView(avatar,new android.widget.FrameLayout.LayoutParams(dp(144),dp(144),Gravity.CENTER));dialog.setView(holder);}
            else if("profileCard".equals(field)){preview.setBackground(KingCosmetics.profileCard(this,name));preview.setText("♛ KING Plus\n"+name);dialog.setView(preview);}
            else if("roomFrameReward".equals(field)){KingRoomStageView stage=new KingRoomStageView(this,"Royal");stage.setMinimumHeight(dp(240));stage.setFrame(KingRoomFrame.from("svip"+KingCosmetics.svipItem(name,"Room")));dialog.setView(stage);}
            else if("micWave".equals(field)||"giftBanner".equals(field)){KingRewardPreview239 demo=new KingRewardPreview239(this,field,name);dialog.setView(demo);}
            else dialog.setView(preview);
            if(unlocked&&!equipped&&!loading&&!saving)dialog.setPositiveButton("Use this item",(di,which)->saveItem(field,name));
            if(equipped&&unlocked&&profileLoaded&&!loading&&!saving){
                if(KingPublicStyle323.allowed(field,name)&&KingCosmetics.pendingValue316(this,field)!=null)
                    dialog.setPositiveButton("Sync this item",(di,which)->saveItem(field,name));
                String fallback="equippedFrame".equals(field)?"Minimal Frame":"entranceEffect".equals(field)?"None":"chatBubble".equals(field)?"Classic Purple":"None";
                if(!fallback.equals(name))dialog.setNeutralButton("Remove",(di,which)->saveItem(field,fallback));
            }
            dialog.show();
    }

    private int saveRevision323;
    private void saveDisplay323(String field,String name){
        final String uid=me.getUid();
        final int revision=++saveRevision323;
        saving=true;status="Saving to your public profile…";render();
        KingPublicStyle323.save(db,uid,field,name).addOnCompleteListener(task->{
            if(!activeAccount()||revision!=saveRevision323)return;
            saving=false;
            if(!task.isSuccessful()){
                status="Could not sync. Check your connection and tap Use this item again.";
                toast(status);render();return;
            }
            profileLoaded=true;
            KingPublicStyle323.cache(this,field,name);
            if("equippedFrame".equals(field))equippedFrame=name;
            else if("entranceEffect".equals(field))equippedEffect=name;
            else equippedBubble=name;
            status=KingCosmetics.displayName(name)+" • saved for everyone to see";
            setResult(RESULT_OK);toast(status);render();
        });
    }
    private void saveItem(String field,String name){
        if(!activeAccount()||loading||saving)return;

        if(KingPublicStyle323.allowed(field,name)){
            saveDisplay323(field,name);return;
        }
        if(me.isAnonymous()){toast("Sign in to equip account rewards.");return;}
        boolean allowed="nameBadge".equals(field)?KingCosmetics.unlockedBadge(name,progress):
            !extraKind(field).isEmpty()&&KingCosmetics.extraUnlocked(name,extraKind(field),progress);
        if(!allowed&&!gifted(field,name)){toast("Unlock this item before equipping it.");return;}
        saving=true;status="Saving "+KingCosmetics.displayName(name)+"…";render();
        Map<String,Object> m=new HashMap<>();m.put("action","equipSingle");m.put("field",field);m.put("name",name);
        FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call(m).addOnSuccessListener(v->{
            if(!activeAccount())return;
            if(!(v.getData() instanceof Map)||!Boolean.TRUE.equals(((Map<?,?>)v.getData()).get("ok"))||!Boolean.FALSE.equals(((Map<?,?>)v.getData()).get("matchingSets"))){saving=false;loadCollection();return;}
            if("nameBadge".equals(field)){equippedBadge=name;KingCosmetics.setBadge(this,name);}
            else if(!extraKind(field).isEmpty())extraEquipped.put(field,name);
            if("ride".equals(field))setResult(RESULT_OK);

            saving=false;status=KingCosmetics.displayName(name)+" • synced to your account"+("roomFrameReward".equals(field)?" • apply from your Party room controls":"");render();
        }).addOnFailureListener(e->{if(!activeAccount())return;saving=false;status=e instanceof com.google.firebase.functions.FirebaseFunctionsException&&((com.google.firebase.functions.FirebaseFunctionsException)e).getCode()==com.google.firebase.functions.FirebaseFunctionsException.Code.PERMISSION_DENIED?"Server denied this reward. Refresh account permissions.":"Cloud sync failed. Previous equipped item retained. Tap to retry.";render();});
    }
}
