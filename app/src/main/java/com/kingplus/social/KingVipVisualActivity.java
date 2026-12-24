package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public class KingVipVisualActivity extends Activity {
    private com.google.firebase.firestore.ListenerRegistration walletLive247;
    @Override protected void onStop(){
        if(walletLive247!=null)walletLive247.remove();
        walletLive247=null;
        super.onStop();
    }

    private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable grad(int a,int b,int r){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});g.setCornerRadius(dp(r));return g;}
    private TextView tv(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(dp(10),dp(6),dp(10),dp(6));return t;}
    private boolean svip249;
    private boolean verifiedWallet972,owner316;
    private boolean walletUnavailable972;
    private int verifiedLevel972;
    private int selectedTier9930=-1;
    private long verifiedPoints972;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        com.google.firebase.auth.FirebaseUser identity335=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if(identity335!=null)KingOwner335.watch(getWindow().getDecorView(),identity335.getUid(),verified->{
            if(owner316!=verified){owner316=verified;build();}
        });
        svip249=getIntent().getBooleanExtra("svip249",false);
        if(getIntent().hasExtra("previewTier214"))selectedTier9930=Math.max(0,Math.min(LevelSystem.MAX_VIP,getIntent().getIntExtra("previewTier214",0)));
        if(b!=null){selectedTier9930=b.getInt("vip",-1);svip249=b.getBoolean("svip");}
    }
    @Override protected void onSaveInstanceState(Bundle state){
        state.putInt("vip",selectedTier9930);state.putBoolean("svip",svip249);
        super.onSaveInstanceState(state);
    }
    @Override protected void onStart(){
        super.onStart();
        owner316=false;verifiedWallet972=false;verifiedLevel972=0;verifiedPoints972=0;
        com.google.firebase.auth.FirebaseUser signed976=
            com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if(signed976==null){
            verifiedWallet972=false;
            walletUnavailable972=false;
            build();
            return;
        }
        KingWear316.verify(signed976).addOnSuccessListener(this,ok->{
            com.google.firebase.auth.FirebaseUser live=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if(ok&&live!=null&&live.getUid().equals(signed976.getUid())){owner316=true;build();}
        });
        TextView waiting976=tv("Checking verified Diamond Recharge VIP…",17,Color.WHITE,true);
        waiting976.setBackgroundColor(0xff081d2d);
        waiting976.setGravity(Gravity.CENTER);
        build();
        if(walletLive247!=null)walletLive247.remove();
        walletLive247=KingBackend976.watchWallet(this,(wallet976,error976)->{
            if(isFinishing()||isDestroyed())return;
            if(wallet976!=null){
                verifiedWallet972=true;
                walletUnavailable972=false;
                verifiedPoints972=wallet976.rechargeTotal;
                verifiedLevel972=LevelSystem.vipFor(wallet976.rechargeTotal);
            }else{
                verifiedWallet972=false;
                walletUnavailable972=true;
            }
            build();
        });
    }
    private void build(){
        int vip=owner316?30:verifiedWallet972?verifiedLevel972:0;long shownVipPoints972=verifiedWallet972?verifiedPoints972:0L;int preview9930=selectedTier9930<0?vip:Math.max(0,Math.min(LevelSystem.MAX_VIP,selectedTier9930));
        final int target=svip249?Math.max(3,preview9930/3*3):preview9930;
        String tierName=svip249?"SVIP "+target/3:"VIP "+target;
        String frameKey=KingTier249.key(svip249,"Royal",target);
        int gem=target==0?0xff629ad1:KingCosmetics.rewardColor(frameKey);
        int top=shade249(gem,.32f),bottom=0xff0e0a1c;
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackground(grad(top,bottom,0));
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView back=tv("‹",34,Color.WHITE,false);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());head.addView(back,new LinearLayout.LayoutParams(dp(48),dp(54)));TextView title=tv(svip249?"SVIP":"VIP",20,Color.WHITE,true);title.setGravity(Gravity.CENTER);head.addView(title,new LinearLayout.LayoutParams(0,dp(54),1));TextView info=tv("ⓘ",20,Color.WHITE,false);info.setGravity(Gravity.CENTER);info.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("Verified VIP").setMessage("Your VIP level increases only after verified Diamond Recharge, never from sending FREE Gifts. If verification is unavailable, the screen does not display TEST points as a paid VIP level.").setPositiveButton("OK",null).show());head.addView(info,new LinearLayout.LayoutParams(dp(48),dp(54)));root.addView(head);
        ScrollView sc=new ScrollView(this);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(14),dp(4),dp(14),dp(28));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout modes=new LinearLayout(this);
        for(boolean mode:new boolean[]{false,true}){
            TextView tab=tv(mode?"SVIP  1–10":"VIP  0–30",15,mode==svip249?0xff241829:Color.WHITE,true);
            tab.setGravity(Gravity.CENTER);
            if(mode==svip249)tab.setBackground(grad(0xffffe9ab,0xfff4b750,16));
            tab.setOnClickListener(v->{if(mode!=svip249){svip249=mode;selectedTier9930=mode?Math.max(3,target/3*3):target;build();}});
            modes.addView(tab,new LinearLayout.LayoutParams(0,dp(44),1));
        }
        body.addView(modes);
        HorizontalScrollView tiers=new HorizontalScrollView(this);
        LinearLayout tierRow=new LinearLayout(this);
        for(int t=svip249?3:0;t<=30;t+=svip249?3:1){
            final int selected=t;
            boolean active=target==t;
            TextView chip=tv((t>vip?"🔒 ":"✓ ")+(svip249?"SVIP "+t/3:"VIP "+t),12,active?0xff17100a:Color.WHITE,true);
            chip.setGravity(Gravity.CENTER);chip.setBackground(grad(active?0xffffedb5:0x223b3650,active?0xffffbc56:0x221d1929,12));
            chip.setOnClickListener(v->{selectedTier9930=selected;build();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(94),dp(44));lp.setMargins(dp(3),dp(6),dp(3),dp(6));tierRow.addView(chip,lp);
        }
        tiers.addView(tierRow);body.addView(tiers);
        tiers.post(()->tiers.scrollTo(dp(Math.max(0,svip249?target/3-2:target-1)*100),0));
        TextView proof9930=tv(owner316?"Owner • VIP 30 • SVIP 10":verifiedWallet972?"Verified VIP "+vip+"  •  SVIP "+LevelSystem.svipFor(vip)+"  •  "+shownVipPoints972+" points":"Verified VIP data unavailable • Tier previews only",12,0xfff9e5ab,true);proof9930.setGravity(Gravity.CENTER);body.addView(proof9930,new LinearLayout.LayoutParams(-1,dp(40)));

        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);
        card.setPadding(dp(10),dp(14),dp(10),dp(14));
        GradientDrawable surface=grad(shade249(gem,.54f),0xff20132e,20);
        surface.setStroke(dp(1),gem);card.setBackground(surface);
        TextView emblem=tv(svip249&&target/3<=KingWolf333.COUNT?KingCosmetics.rideIcon("SVIP Ride "+target/3):"♛",31,0xffffe9ac,true);
        emblem.setGravity(Gravity.CENTER);
        if((svip249?target/3:target)%2==1)emblem.setBackground(KingCosmetics.avatarFrame(this,frameKey,false));
        card.addView(emblem,new LinearLayout.LayoutParams(dp(100),dp(100)));
        TextView level=tv(tierName+"  •  "+KingTier249.title(svip249,target),20,Color.WHITE,true);
        level.setGravity(Gravity.CENTER);card.addView(level);
        long required=LevelSystem.vipThreshold(target);
        TextView need=tv((svip249?"VIP "+target+"  •  ":"")+(owner316?"Included":!verifiedWallet972?"Preview • "+required+" total points":target>vip?(required-shownVipPoints972)+" more points":"✓ Unlocked"),13,0xffffefcc,true);
        need.setGravity(Gravity.CENTER);card.addView(need);
        body.addView(card);
        body.addView(tv("Included with "+tierName+"  •  Tap to preview",14,0xffffe07b,true));
        tierStyles(body,target);
                TextView identityShop=tv("🎭 Style Center   ›",16,0xffffdf75,true);
        identityShop.setBackground(grad(0xff61470c,0xff352644,12));
        identityShop.setGravity(Gravity.CENTER);
        identityShop.setOnClickListener(v->startActivity(new android.content.Intent(this,KingWardrobeActivity.class)));
        LinearLayout.LayoutParams shopLp=new LinearLayout.LayoutParams(-1,dp(60));shopLp.setMargins(0,dp(14),0,dp(10));
        body.addView(identityShop,shopLp);

        TextView unlock=tv(KingRecharge974Activity.LIVE_RECHARGE?"Recharge verified Diamonds to increase VIP":"VIP Recharge setup pending • payments disabled",13,0xffd6d6e5,true);unlock.setGravity(Gravity.CENTER);unlock.setContentDescription("Diamond recharge • view availability");unlock.setOnClickListener(view->startActivity(new android.content.Intent(this,KingRecharge974Activity.class)));body.addView(unlock,new LinearLayout.LayoutParams(-1,dp(52)));
        String[][] perks={{"💎","Avatar Frame"},{"🪽","Entrance effect"},{"💬","Chat bubble"},{"🎙","Mic Wave"},{"🎁","Gift Banner"},{"🛡","Name Badge"}};
        for(int row=0;row<2;row++){LinearLayout r=new LinearLayout(this);for(int col=0;col<3;col++){int i=row*3+col;LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);x.setGravity(Gravity.CENTER);x.setBackground(grad(0x221c2a40,0x11101822,12));x.addView(tv(perks[i][0],28,Color.WHITE,false),new LinearLayout.LayoutParams(-1,dp(48)));TextView n=tv(perks[i][1],10,0xffd7d8e6,true);n.setGravity(Gravity.CENTER);x.addView(n,new LinearLayout.LayoutParams(-1,dp(30)));final int benefit=i;x.setContentDescription(perks[i][1]+" • browse");x.setOnClickListener(view->openVipBenefit215(benefit));LinearLayout.LayoutParams xp=new LinearLayout.LayoutParams(0,dp(88),1);xp.setMargins(dp(4),dp(4),dp(4),dp(4));r.addView(x,xp);}body.addView(r,new LinearLayout.LayoutParams(-1,dp(92)));}
        TextView note=tv(verifiedWallet972?"VIP is based only on verified Diamond Recharge • Gifts do not add VIP":walletUnavailable972?"Wallet verification unavailable. Reconnect to retry.":"Recharge VIP preview; sign in to view real progress",11,0xff9da6b6,false);note.setGravity(Gravity.CENTER);body.addView(note,new LinearLayout.LayoutParams(-1,dp(46)));
        setContentView(root);
    }
    private int shade249(int color,float scale){
        return Color.rgb((int)(Color.red(color)*scale),(int)(Color.green(color)*scale),(int)(Color.blue(color)*scale));
    }
    private void tierStyles(LinearLayout body,int tier){
        int level=svip249?tier/3:tier;
        boolean offer=level%2==1;
        String frame=offer?KingTier249.key(svip249,"Royal",tier):"Minimal Frame";
        String entry=offer?KingTier249.key(svip249,"Arrival",tier):"None";
        if(offer){
            body.addView(tv("Frame  •  Entry effect  •  Two message styles",13,0xffffdf95,true));
            body.addView(new KingStyleShelf351(this,"Frames",frame,true),-1,dp(385));
        }else if(level>0){
            TextView previous=tv("View "+(svip249?"SVIP ":"VIP ")+(level-1)+" styles  ›",15,0xffffdf95,true);
            previous.setOnClickListener(v->{selectedTier9930=tier-(svip249?3:1);build();});
            body.addView(previous);
        }
        String[] additions={"","","","Crown Drop","Royal Frame • Royal Gold","Rose Shower","Royal Crown","Galaxy Frame • Galaxy Portal • Galaxy Bubble","","Galaxy Elite","Crown Frame • Royal Arrival"};
        if(!svip249&&tier<additions.length&&!additions[tier].isEmpty())
            body.addView(tv("Also new • "+additions[tier],14,0xffffdf75,true));
        int sv=LevelSystem.svipFor(tier);
        if(sv>0){
            if(!svip249){
                TextView milestone=tv((tier%3==0?"New • ":"Also included • ")+"SVIP "+sv+" • "+KingTier249.royal[sv]+"  ›",15,KingTier249.gems[sv],true);
                milestone.setOnClickListener(v->{svip249=true;selectedTier9930=sv*3;build();});body.addView(milestone);
            }
            TextView card=tv("SVIP Card "+sv+"  •  Profile Card  ›",15,0xff34203e,true);
            card.setBackground(KingCosmetics.profileCard(this,"SVIP Card "+sv));
            card.setOnClickListener(v->extra249("Card",sv,frame,entry));body.addView(card);
            for(String[] item:new String[][]{{"Ride","Ride"},{"Mic Wave","Wave"},{"Gift Banner","Banner"},{"Room Frame","Room"}}){
                if("Ride".equals(item[1])&&sv>KingWolf333.COUNT)continue;
                TextView line=tv(item[0]+"   •   "+KingCosmetics.displayName("SVIP "+item[1]+" "+sv)+"   ›",14,Color.WHITE,false);
                line.setOnClickListener(v->extra249(item[1],sv,frame,entry));body.addView(line);
            }
        }else body.addView(tv("Profile cards, rides, waves, banners and room frames start at VIP 3.",13,Color.WHITE,false));
        TextView details=tv("All styles through "+(svip249?"SVIP "+sv:"VIP "+tier)+"  ›",14,0xffffdf75,true);
        details.setOnClickListener(v->{
            StringBuilder list=new StringBuilder("Minimal Frame • Classic Purple • Welcome Sparkle");
            String[] extras=additions;
            for(int n=1;n<=tier;n++){
                if(n%2==1)list.append("\n\n").append(KingCosmetics.displayName("VIP Royal "+n)).append(" • Entry • Two message styles");
                if(n<extras.length&&!extras[n].isEmpty())list.append("\n").append(extras[n]);
                if(n%3==0)list.append("\nSVIP ").append(n/3).append(((n/3)%2==1?" • Frame, two message styles, entry":" • Extras")+(n/3<=KingWolf333.COUNT?", Ride":"")+", Card, Wave, Banner, Room Frame");
            }
            new android.app.AlertDialog.Builder(this).setTitle((svip249?"SVIP "+sv:"VIP "+tier)+" • Included styles").setMessage(list.toString()).setPositiveButton("Close",null).show();
        });body.addView(details);
    }
    private void extra249(String kind,int sv,String frame,String entry){
        String name="SVIP "+kind+" "+sv;
        FrameLayout stage=new FrameLayout(this);stage.setBackgroundColor(0xff151029);
        View sample;
        if(kind.equals("Ride")){
            KingEntranceView ride=new KingEntranceView(this,"KING Plus",entry,frame,name);
            sample=ride;ride.post(()->ride.start(null));
        }else if(kind.equals("Room")){
            KingRoomStageView room=new KingRoomStageView(this,"Royal");
            room.setFrame(KingRoomFrame.from("svip"+sv));sample=room;
        }else if(kind.equals("Card")){
            TextView card=tv("♛  KING Plus\n"+KingTier249.royal[sv]+" • SVIP "+sv,19,0xff301f42,true);
            card.setGravity(Gravity.CENTER);card.setBackground(KingCosmetics.profileCard(this,name));sample=card;
        }else sample=new KingRewardPreview239(this,kind.equals("Wave")?"micWave":"giftBanner",name);
        stage.addView(sample,new FrameLayout.LayoutParams(-1,dp(kind.equals("Card")?145:260)));
        String category="Ride".equals(kind)?"Ride":"Room".equals(kind)?"Room Frame":"Card".equals(kind)?"Profile Card":"Wave".equals(kind)?"Mic Wave":"Gift Banner";
        new android.app.AlertDialog.Builder(this).setTitle(name+" • "+KingTier249.royal[sv]).setView(stage)
            .setNegativeButton("Close",null).setPositiveButton("Open "+category,(d,w)->openStyle(category)).show();
    }
    private void openStyle(String category){
        startActivity(new android.content.Intent(this,KingWardrobeActivity.class).putExtra("category",category));
    }
    private void openVipBenefit215(int benefit){
        openStyle(new String[]{"Frames","Entrances","Bubbles","Mic Wave","Gift Banner","Badges"}[benefit]);
    }
}
