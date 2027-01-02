package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.functions.FirebaseFunctions;



import java.util.HashMap;
import java.util.Map;

/** Real preview & equip of KING Original frames and entrance effects.
 * Free entitlements are normal experience levels; paid VIP never comes
 * from fake local/test points. Cloud profile save is acknowledged first.
 */
public final class KingFrameGallery981Activity extends Activity {
    private boolean deviceOnly316;
    private boolean showingFrames=true,saving,ownerCatalog;
    private LinearLayout catalog;
    private TextView status;
    private int normalLevel,pageIndex;
    private static final int PAGE_SIZE=12;
    private LevelSystem.Snapshot verified;
    private Map<?,?> owned306=java.util.Collections.emptyMap();
    private String galleryUid;
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable panel(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);d.setCornerRadius(dp(radius));return d;
    }
    private TextView text(String value,int size,int color,boolean strong){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
        if(strong)t.setTypeface(null,Typeface.BOLD);
        t.setPadding(dp(12),dp(8),dp(12),dp(8));return t;
    }
    private String ownName(){
        FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null)return "KING";
        String n=me.getDisplayName();
        if(n!=null&&!n.trim().isEmpty())return n.trim();
        return "KING";
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        showingFrames=getIntent()==null||getIntent().getBooleanExtra("frames",true);
        FirebaseUser account=FirebaseAuth.getInstance().getCurrentUser();
        normalLevel=account==null?LevelSystem.read(this).level:1;
        render();
        if(account==null)return;
        galleryUid=account.getUid();
        account.getIdToken(true).continueWithTask(token->{if(!token.isSuccessful())throw token.getException();return FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call();})
            .addOnSuccessListener(result->{
                FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
                if(isFinishing()||isDestroyed()||current==null||!galleryUid.equals(current.getUid()))return;
                if(!(result.getData() instanceof Map))return;
                Map<?,?> data=(Map<?,?>)result.getData();
                if(!(data.get("activityLevel") instanceof Number)||!(data.get("vipLevel") instanceof Number))return;
                if(!Boolean.TRUE.equals(data.get("ok")))return;
                Object owned=data.get("ownedCosmetics");owned306=owned instanceof Map?(Map<?,?>)owned:java.util.Collections.emptyMap();
                ownerCatalog=Boolean.TRUE.equals(data.get("ownerCatalog"));
                normalLevel=ownerCatalog?60:Math.max(1,Math.min(60,((Number)data.get("activityLevel")).intValue()));
                int vip=ownerCatalog?30:Math.max(0,Math.min(30,((Number)data.get("vipLevel")).intValue()));
                final LevelSystem.Snapshot snapshot=new LevelSystem.Snapshot(normalLevel,0,vip,0L);
                // Read the current server selection before enabling changes.
                com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("public_profiles")
                    .document(galleryUid).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(this,profile->{
                        FirebaseUser live=FirebaseAuth.getInstance().getCurrentUser();
                        if(isFinishing()||isDestroyed()||live==null||!galleryUid.equals(live.getUid()))return;
                        String frame=profile.getString("equippedFrame"),effect=profile.getString("entranceEffect");
                        KingCosmetics.setFrame(this,java.util.Arrays.asList(KingCosmetics.FRAMES).contains(frame)?frame:"Minimal Frame");
                        KingCosmetics.setEffect(this,java.util.Arrays.asList(KingCosmetics.EFFECTS).contains(effect)?effect:"Welcome Sparkle");
                        if(!ownerCatalog)KingCosmetics.clear316(this);verified=snapshot;render();
                    }).addOnFailureListener(this,error->{status.setText("Profile unavailable • reopen to retry");});
            }).addOnFailureListener(this,e->{
                status.setText("Rewards unavailable • reopen to retry");
                if(!KingWear316.transientFailure(e))return;
                KingWear316.verify(account).addOnSuccessListener(this,ok->{
                    FirebaseUser live=FirebaseAuth.getInstance().getCurrentUser();
                    if(!ok||live==null||!galleryUid.equals(live.getUid()))return;
                    deviceOnly316=true;ownerCatalog=true;normalLevel=60;
                    verified=new LevelSystem.Snapshot(60,0,30,0);render();
                });
            });

    }
    private void rankPreview229(LinearLayout page){
        LinearLayout showcase=new LinearLayout(this);
        showcase.setOrientation(LinearLayout.VERTICAL);
        showcase.setBackground(panel(0xff231d3c,18));
        showcase.setPadding(dp(12),dp(10),dp(12),dp(10));
        LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,-2);
        layout.setMargins(0,dp(8),0,dp(14));page.addView(showcase,layout);
        TextView title=text("Party frame preview",17,0xffffda99,true);
        KingTrim228.gild(title);showcase.addView(title);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        showcase.addView(row);
        FrameLayout avatar=new FrameLayout(this);
        row.addView(avatar,new LinearLayout.LayoutParams(dp(78),dp(78)));
        LinearLayout samples=new LinearLayout(this);samples.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-2,1);
        right.leftMargin=dp(10);row.addView(samples,right);
        TextView entry=text("",13,Color.WHITE,true),message=text("Welcome to my Party!",13,Color.WHITE,false);
        samples.addView(entry,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout.LayoutParams gap=new LinearLayout.LayoutParams(-1,-2);gap.topMargin=dp(5);
        samples.addView(message,gap);
        LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER_VERTICAL);
        showcase.addView(controls);
        TextView prev=text("‹",26,Color.WHITE,true),next=text("›",26,Color.WHITE,true);
        prev.setContentDescription("Previous frame");next.setContentDescription("Next frame");
        android.widget.SeekBar seek=new android.widget.SeekBar(this);
        seek.setMax(99);seek.setContentDescription("60 User, 30 VIP and 10 SVIP frame previews");
        controls.addView(prev,new LinearLayout.LayoutParams(dp(48),dp(54)));
        controls.addView(seek,new LinearLayout.LayoutParams(0,dp(48),1));
        controls.addView(next,new LinearLayout.LayoutParams(dp(48),dp(54)));
        TextView note=text("",12,0xffddd5fa,false);showcase.addView(note);
        Runnable update=()->{
            int r=seek.getProgress()+1;
            String tier=r<=60?"User":r<=90?"VIP":"SVIP";
            int level=r<=60?r:r<=90?r-60:r-90;
            String frame=tier+" Royal "+level;
            String arrival=tier+" Arrival "+level;
            String bubble=tier+" Bubble "+level;
            int hue=KingCosmetics.rewardColor(frame);
            entry.setText("✦  "+KingEntranceView.entryLabel299(arrival));
            entry.setTextColor(hue);
            entry.setBackground(KingTrim228.panel(r,getResources().getDisplayMetrics().density,true));
            message.setBackground(KingCosmetics.bubble247(bubble,getResources().getDisplayMetrics().density));
            avatar.removeAllViews();
            TextView crest=text(tier+" "+level,13,hue,true);crest.setGravity(Gravity.CENTER);
            crest.setPadding(0,0,0,0);crest.setBackground(KingCosmetics.avatarFrame(this,frame,false));
            avatar.addView(crest,new FrameLayout.LayoutParams(-1,-1));
            boolean earned=verified!=null&&KingCosmetics.unlockedFrame(frame,verified);
            note.setText(earned?"Available in your verified collection":"Preview • Requires "+tier+" "+level);
            prev.setEnabled(r>1);next.setEnabled(r<100);
            prev.setAlpha(r>1?1f:.28f);next.setAlpha(r<100?1f:.28f);
        };
        seek.setProgress(Math.max(0,normalLevel-1));
        seek.setOnSeekBarChangeListener(new android.widget.SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(android.widget.SeekBar bar,int value,boolean fromUser){update.run();}
            public void onStartTrackingTouch(android.widget.SeekBar bar){}
            public void onStopTrackingTouch(android.widget.SeekBar bar){}
        });
        prev.setOnClickListener(v->seek.setProgress(seek.getProgress()-1));
        next.setOnClickListener(v->seek.setProgress(seek.getProgress()+1));
        update.run();
    }
    private void render(){
        ScrollView sc=new ScrollView(this);
        LinearLayout page=new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(15),dp(12),dp(15),dp(32));
        page.setBackgroundColor(0xff161129);sc.addView(page);
        TextView title=text("‹   🖼 KING Frames & Entrance Effects",21,Color.WHITE,true);
        title.setOnClickListener(v->finish());page.addView(title);
        TextView help=text("Original visual designs • save a frame to show it on your profile and Party seat",13,0xffc9c2db,false);
        page.addView(help);
        status=text((deviceOnly316?"Owner • Device only • ":ownerCatalog?"Owner 000001 • All styles free • ":"")+"Normal Level "+normalLevel+
            (verified==null?" • Preview":" • VIP "+verified.vipLevel+" • SVIP "+LevelSystem.svipFor(verified.vipLevel)),12,0xffffd479,true);
        page.addView(status);
        rankPreview229(page);
        LinearLayout tabs=new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER);
        TextView frames=text("🖼 Frames",15,Color.WHITE,true);
        TextView effects=text("✨ Entrance FX",15,Color.WHITE,true);
        frames.setGravity(Gravity.CENTER);
        effects.setGravity(Gravity.CENTER);
        frames.setBackground(panel(showingFrames?0xff8650dd:0xff302642,12));
        effects.setBackground(panel(showingFrames?0xff302642:0xff8650dd,12));
        tabs.addView(frames,new LinearLayout.LayoutParams(0,dp(54),1));
        LinearLayout.LayoutParams r=new LinearLayout.LayoutParams(0,dp(54),1);
        r.leftMargin=dp(8);tabs.addView(effects,r);page.addView(tabs);
        frames.setOnClickListener(v->{if(!showingFrames){showingFrames=true;pageIndex=0;render();}});
        effects.setOnClickListener(v->{if(showingFrames){showingFrames=false;pageIndex=0;render();}});
        catalog=new LinearLayout(this);catalog.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
        cp.topMargin=dp(12);page.addView(catalog,cp);

        final String[] items=showingFrames?KingCosmetics.FRAMES:KingCosmetics.EFFECTS;
        final String current=showingFrames?KingCosmetics.frame(this):KingCosmetics.effect(this);
        int count=0;for(String item:items)if(KingCosmetics.inCurrentCatalog(item)){if(count/PAGE_SIZE==pageIndex)createCard(item,current);count++;}
        final int pages=(count+PAGE_SIZE-1)/PAGE_SIZE;
        if(pages>1){LinearLayout nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);
            TextView before=text("‹ Previous",14,Color.WHITE,true),after=text("Next ›",14,Color.WHITE,true);
            before.setAlpha(pageIndex>0?1f:.35f);after.setAlpha(pageIndex+1<pages?1f:.35f);
            before.setOnClickListener(v->{if(pageIndex>0){pageIndex--;render();}});after.setOnClickListener(v->{if(pageIndex+1<pages){pageIndex++;render();}});
            nav.addView(before,new LinearLayout.LayoutParams(0,dp(48),1));nav.addView(text((pageIndex+1)+" / "+pages,13,Color.WHITE,false));nav.addView(after,new LinearLayout.LayoutParams(0,dp(48),1));catalog.addView(nav);
        }
        TextView notes=text(ownerCatalog?"Owner collection • all verified styles are free.": "Free Frames unlock by normal gameplay level. Recharge VIP rewards stay locked until a trusted payment backend has actually verified your purchase. No paid upgrade is charged here.",12,0xffbbb4cc,false);
        LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2);
        np.topMargin=dp(12);page.addView(notes,np);
        setContentView(sc);
    }
    private void createCard(String name,String equipped){
        Object granted=owned306.get(showingFrames?"equippedFrame":"entranceEffect");
        boolean gifted306=verified!=null&&granted instanceof java.util.List&&((java.util.List<?>)granted).contains(name);
        final boolean can=gifted306||(verified!=null?(showingFrames?
            KingCosmetics.unlockedFrame(name,verified):KingCosmetics.unlockedEffect(name,verified)):showingFrames?
            KingPremiumAccess981.allowedFrame(name,normalLevel,0):
            KingPremiumAccess981.allowedEffect(name,normalLevel,0));
        final String requirement=showingFrames?
            KingCosmetics.requirementFrame(name):KingCosmetics.requirementEffect(name);
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(9),dp(9),dp(9),dp(9));
        card.setBackground(panel(0xff2b2444,16));
        FrameLayout preview=new FrameLayout(this);
        if(showingFrames){
            if(KingWelcomeGif294.isAvatarGif(name)){preview.setLayerType(View.LAYER_TYPE_SOFTWARE,null);preview.setClipToOutline(false);preview.setForeground(KingCosmetics.avatarFrame(this,name,false));preview.setForegroundGravity(Gravity.FILL);}else preview.setBackground(KingCosmetics.avatarFrame(this,name,false));
            TextView inner=text("👑",26,0xff1b1530,true);
            inner.setGravity(Gravity.CENTER);
            inner.setBackground(panel(0xfff0ecff,60));
            FrameLayout.LayoutParams img=new FrameLayout.LayoutParams(dp(57),dp(57),Gravity.CENTER);
            preview.addView(inner,img);
        }else{
            TextView art=text(KingCosmetics.effectEmoji(name),35,Color.WHITE,true);
            art.setGravity(Gravity.CENTER);
            art.setBackground(KingCosmetics.idFrame(this,"Galaxy Frame"));
            preview.addView(art,new FrameLayout.LayoutParams(-1,-1));
        }
        card.addView(preview,new LinearLayout.LayoutParams(dp(77),dp(77)));
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);
        String display=showingFrames?KingCosmetics.displayName(name):KingEntranceView.entryLabel299(name);
        TextView header=text(display,16,Color.WHITE,true);
        header.setPadding(dp(10),dp(3),0,dp(2));content.addView(header);
        String suffix=name.equals(equipped)?"✓ EQUIPPED":
            can?"✓ TAP TO EQUIP":"🔒 LOCKED";
        TextView state=text(requirement+" • "+suffix,12,
            can?0xff80edbb:0xffffca88,false);
        state.setPadding(dp(10),dp(2),0,0);content.addView(state);
        card.addView(content,new LinearLayout.LayoutParams(0,-2,1));
        card.setOnClickListener(v->{
            if(saving){Toast.makeText(this,"Saving your frame…",Toast.LENGTH_SHORT).show();return;}
            if(!can){
                String msg=!("Free".equals(requirement)||requirement.startsWith("Lv."))?
                    KingPremiumAccess981.paidVipMessage(name):
                    "Reach "+requirement+" by playing and using KING Plus";
                new AlertDialog.Builder(this).setTitle(display+" locked")
                    .setMessage(msg).setPositiveButton("OK",null).show();return;
            }
            // Entry effects play a real preview before the user confirms the selection.
            if(!showingFrames&&!"None".equals(name)){
                FrameLayout stage=new FrameLayout(this);stage.setMinimumHeight(dp(260));
                KingEntranceView effect=new KingEntranceView(this,ownName(),name,KingCosmetics.frame(this),"None");
                stage.addView(effect,new FrameLayout.LayoutParams(-1,dp(260)));
                AlertDialog previewDialog=new AlertDialog.Builder(this).setTitle(display).setView(stage)
                    .setNegativeButton("Close",null).setPositiveButton("Use this item",(d,w)->equip(name)).create();
                previewDialog.show();stage.post(()->effect.start(null));
                return;
            }
            equip(name);
        });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(97));
        lp.bottomMargin=dp(9);catalog.addView(card,lp);
    }
    private void equip(String selected){
        final boolean frames=showingFrames;
        final FirebaseUser account=FirebaseAuth.getInstance().getCurrentUser();
        if(account==null){
            applyLocal(frames,selected);
            Toast.makeText(this,"Saved on this phone • sign in to sync with other phones",Toast.LENGTH_LONG).show();
            render();return;
        }
        if(verified==null||!account.getUid().equals(galleryUid)){
            status.setText("Reopen to verify this account before saving");return;
        }
        if(deviceOnly316){
            KingCosmetics.pending316(this,frames?"equippedFrame":"entranceEffect",selected);
            render();return;
        }
        saving=true;
        status.setText("Saving "+KingCosmetics.displayName(selected)+" to Firebase profile…");
        String uid=account.getUid();
        Map<String,Object> update=new HashMap<>();
        // Individual avatar selection clears the older paid overlay server-side.
        update.put("action","equipSingle");
        update.put("field",frames?"equippedFrame":"entranceEffect");
        update.put("name",selected);
        FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call(update)
            .addOnSuccessListener(ok->{
                saving=false;
                FirebaseUser live=FirebaseAuth.getInstance().getCurrentUser();
                if(isFinishing()||isDestroyed()||live==null||!uid.equals(live.getUid()))return;
                if(!(ok.getData() instanceof Map)||!Boolean.TRUE.equals(((Map<?,?>)ok.getData()).get("ok"))){
                    status.setText("Frame save not confirmed. Reopen and retry.");return;
                }
                KingCosmetics.pending316(this,frames?"equippedFrame":"entranceEffect",null);
                applyLocal(frames,selected);
                Toast.makeText(this,"✓ Saved to KING Plus profile",Toast.LENGTH_SHORT).show();
                render();
            })
            .addOnFailureListener(error->{
                saving=false;
                if(isFinishing()||isDestroyed())return;
                boolean denied=error instanceof com.google.firebase.functions.FirebaseFunctionsException
                    &&((com.google.firebase.functions.FirebaseFunctionsException)error).getCode()==com.google.firebase.functions.FirebaseFunctionsException.Code.PERMISSION_DENIED;
                status.setText(denied?"Reward permission denied by server. Verify your account and earned level.":"Firebase save failed. Previous frame is unchanged.");
                Toast.makeText(this,denied?"Reward permission denied":"Sync unavailable • try again when online",Toast.LENGTH_LONG).show();
            });
    }
    private void applyLocal(boolean isFrame,String name){
        if(isFrame)KingCosmetics.setFrame(this,name);
        else KingCosmetics.setEffect(this,name);
    }
}
