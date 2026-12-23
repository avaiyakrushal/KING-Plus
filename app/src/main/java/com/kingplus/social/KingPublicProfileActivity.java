package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.HashMap;
import java.util.Map;

public class KingPublicProfileActivity extends Activity {
    private static final int BG=0xfff7f5fa, INK=0xff211b29, MUTED=0xff827a8c, PURPLE=0xff6d48d7, GOLD=0xffffdf19;
    private FirebaseFirestore db; private FirebaseUser me; private String uid="", name="KING User"; private LinearLayout body; private TextView followBtn; private String activeRoomId997="";
    private TextView publicFollowers940,publicFollowing940,publicFriends940;
    private com.google.firebase.firestore.ListenerRegistration incoming965,outgoing965,followDoc965;
    private final java.util.Set<String> publicFollowerSet965=new java.util.HashSet<>();
    private final java.util.Set<String> publicFollowingSet965=new java.util.HashSet<>();
    private boolean publicIncomingLoaded965,publicOutgoingLoaded965;
    private com.google.firebase.firestore.ListenerRegistration profileLive10068;
    private int profileEpoch10068;
    private boolean profileVisible10068;
    private com.google.firebase.firestore.ListenerRegistration publicMedalListener;
    private TextView publicMedalLabel;
    private java.util.Map<String,Object> profileData10068;
    private TextView profileState10068;
    private ScrollView profileScroll10068;
    private boolean profileCurrent10068(int epoch){
        FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
        return profileVisible10068&&epoch==profileEpoch10068&&!isFinishing()&&!isDestroyed()
            &&me!=null&&now!=null&&me.getUid().equals(now.getUid());
    }

    private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}    
    private GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView tv(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(12),dp(5),dp(12),dp(5));t.setGravity(Gravity.CENTER_VERTICAL);return t;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override public void onCreate(Bundle b){super.onCreate(b);uid=getIntent().getStringExtra("uid");name=getIntent().getStringExtra("name");if(uid==null)uid="";if(name==null||name.trim().isEmpty())name="KING User";try{db=FirebaseFirestore.getInstance();me=FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}activeRoomId997=getIntent().getStringExtra("roomId");if(activeRoomId997==null)activeRoomId997="";render();}
    private void render(){LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView back=tv("‹",38,INK,false);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());head.addView(back,new LinearLayout.LayoutParams(dp(50),dp(56)));TextView title=tv("Profile",20,INK,true);head.addView(title,new LinearLayout.LayoutParams(0,dp(56),1));root.addView(head);profileState10068=tv("Loading online profile…",12,MUTED,false);root.addView(profileState10068);ScrollView sv=new ScrollView(this);profileScroll10068=sv;body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(14),dp(8),dp(14),dp(30));sv.addView(body);root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));if(activeRoomId997.isEmpty())root.addView(rootNav10068(),new LinearLayout.LayoutParams(-1,dp(KingNav.NAV_HEIGHT_DP)));setContentView(root);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            androidx.core.graphics.Insets safe=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()
                | androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left,safe.top,safe.right,safe.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(root);
    }
    private LinearLayout rootNav10068(){
        return KingNav.bottomBar(this,5,destination->KingNav.openRoot(this,destination));
    }

    private boolean profileVisitRecorded284;
    private void logProfileVisit940(){
        if(profileVisitRecorded284||db==null||me==null||!KingDocumentId10036.valid(uid)||uid.equals(me.getUid()))return;
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();if(current==null||!me.getUid().equals(current.getUid()))return;
        profileVisitRecorded284=true;
        Map<String,Object> visit=new HashMap<>();visit.put("uid",me.getUid());visit.put("name",displayName());visit.put("visitedAt",FieldValue.serverTimestamp());
        db.collection("public_profiles").document(uid).collection("visitors").document(me.getUid()).set(visit).addOnFailureListener(e->profileVisitRecorded284=false);
    }
    private void load(){
        if(profileLive10068!=null)profileLive10068.remove();
        final int epoch=++profileEpoch10068;
        if(db==null||me==null||!KingDocumentId10036.valid(uid)){
            body.removeAllViews();body.addView(tv("Sign in to open a valid KING profile",15,MUTED,false));return;
        }
        profileLive10068=db.collection("public_profiles").document(uid)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                if(!profileCurrent10068(epoch))return;
                if(error!=null||doc==null){profileState10068.setText("Profile unavailable online • tap to retry");
                    profileState10068.setOnClickListener(v->load());return;}
                profileState10068.setText(doc.getMetadata().isFromCache()?"Cached profile • waiting for server":"Live profile • profile owner can see your visit");
                if(!doc.exists()){
                    if(doc.getMetadata().isFromCache())return;
                    removePublicFollowListeners965();detachWornMedal();publicMedalLabel=null;
                    profileData10068=null;body.removeAllViews();
                    body.addView(tv("This profile is no longer available",16,MUTED,true));return;
                }
                if(doc.getMetadata().hasPendingWrites())return;
                if(!doc.getMetadata().isFromCache())logProfileVisit940();
                if(profileData10068!=null&&profileData10068.equals(doc.getData()))return;
                int position=profileScroll10068.getScrollY();profileData10068=new java.util.HashMap<>(doc.getData());
                removePublicFollowListeners965();showProfile(doc);
                profileScroll10068.post(()->{if(profileCurrent10068(epoch))profileScroll10068.scrollTo(0,position);});
            });
    }

    private void showProfile(DocumentSnapshot p){
        body.removeAllViews();String n=p.exists()?safe(p.getString("displayName"),name):name;name=n;Long lv=p.getLong("level"),vip=0L,xp=p.getLong("xp"),vipPoints=0L;String frame=safe(KingPublicStyle323.read(p,"equippedFrame"),"Minimal Frame"),effect=safe(KingPublicStyle323.read(p,"entranceEffect"),"Welcome Sparkle"),badge=safe(p.getString("nameBadge"),"None"),bubble=safe(KingPublicStyle323.read(p,"chatBubble"),"Default Bubble"),bio=safe(p.getString("bio"),"KING Plus member"),tags=safe(p.getString("tags"),"");String photo=safe(p.getString("photoUrl"),"");
        LinearLayout profileHead=new LinearLayout(this);profileHead.setGravity(Gravity.CENTER_VERTICAL);profileHead.setPadding(dp(12),dp(10),dp(12),dp(10));profileHead.setBackground(bg(Color.WHITE,18));
        android.graphics.drawable.GradientDrawable card=KingCosmetics.profileCard(this,p.getString("profileCard"));if(card!=null)profileHead.setBackground(card);
        KingProfileAvatar avatar=new KingProfileAvatar(this,n,28);
        FrameLayout frameHolder=new FrameLayout(this);frameHolder.setBackground(KingCosmetics.avatarFrame(this,frame,false));frameHolder.setPadding(dp(8),dp(8),dp(8),dp(8));frameHolder.addView(avatar,new FrameLayout.LayoutParams(-1,-1));if(KingWelcomeGif294.isAvatarGif(frame)){frameHolder.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE,null);frameHolder.setBackground(null);frameHolder.setForeground(KingCosmetics.avatarFrame(this,frame,false));frameHolder.setClipToOutline(false);frameHolder.setPadding(dp(16),dp(16),dp(16),dp(16));}profileHead.addView(frameHolder,new LinearLayout.LayoutParams(dp(86),dp(86)));
        KingWear316.watch(frameHolder,uid,avatar.photo);KingLiveDp331.bind(frameHolder,uid);
        if(!photo.isEmpty())loadProfilePhoto940(avatar.photo,avatar.initial,photo);
        LinearLayout idBlock=new LinearLayout(this);idBlock.setOrientation(LinearLayout.VERTICAL);idBlock.setPadding(dp(12),0,0,0);TextView nm=tv(n,20,INK,true);idBlock.addView(nm,new LinearLayout.LayoutParams(-1,dp(32)));String issued9998=KingPublicId9996.verified(p.getString("publicId"));
        TextView online344=tv("",12,MUTED,true);idBlock.addView(online344);KingPresence344.bind(online344,uid);
        TextView pid=tv("◇ KING ID  "+(issued9998==null?"Not issued":issued9998)+" ◇",12,MUTED,true);pid.setBackground(bg(0xfff2eff6,14));idBlock.addView(pid,new LinearLayout.LayoutParams(-1,dp(32)));TextView lvLine=tv("VIP not verified  ·  Activity Lv."+(lv==null?1:lv),12,PURPLE,true);idBlock.addView(lvLine,new LinearLayout.LayoutParams(-1,dp(28)));profileHead.addView(idBlock,new LinearLayout.LayoutParams(0,dp(90),1));body.addView(profileHead,new LinearLayout.LayoutParams(-1,dp(108)));
        final boolean[] owner248={false};
        final String[] ordinary248={lvLine.getText().toString()};
        TextView hero=tv("KING Plus • "+LevelSystem.levelTier((int)(long)(lv==null?1L:lv))+"  •  "+(xp==null?0:xp)+" XP",13,MUTED,true);hero.setGravity(Gravity.CENTER);hero.setBackground(bg(0xfffff0a5,14));body.addView(hero,new LinearLayout.LayoutParams(-1,dp(44)));
        final String regularHero=hero.getText().toString();
        KingLive247.watch(nm,"king_vip_identity_grants/"+uid,g->{
            KingVipIdentityStyle.applyGrant(g,nm,pid);KingShop247.bind(frameHolder,g);
        });
        // Public paid prestige requires a trusted backend grant, never self-authored profile fields.
        String nobleText=KingPrestigeIdentity9988.nobleLabel(false,0);
        TextView nobleBadge997=tv(nobleText,13,0xff684c91,true);
        nobleBadge997.setBackground(bg(0xfff4ecff,12));
        LinearLayout.LayoutParams nobleLp997=new LinearLayout.LayoutParams(-1,dp(44));
        nobleLp997.topMargin=dp(4);
        body.addView(nobleBadge997,nobleLp997);
        final String[] regularNoble335={nobleText};
        KingOwner335.watch(nm,uid,verified->{
            owner248[0]=verified;
            lvLine.setText(verified?"Owner • VIP 30 • Lv.60":ordinary248[0]);
            hero.setText(verified?"KING Plus • Owner • Level 60":regularHero);
            nobleBadge997.setText(verified?"✦ VIP 30  •  SVIP 10":regularNoble335[0]);
        });
        final String prestigeUid9988=uid;
        db.collection("king_public_prestige").document(prestigeUid9988)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(grant->{
                if(isFinishing()||isDestroyed()||!prestigeUid9988.equals(uid))return;
                if(!grant.exists())return;
                Long v=grant.getLong("vipLevel"),nobleTier9988=grant.getLong("nobleLevel");
                Long total=grant.getLong("rechargeTotal");
                if(v==null||nobleTier9988==null||total==null||
                    !KingPrestigeIdentity9988.allowedVerifiedPublic(
                        v.intValue(),nobleTier9988.intValue(),total.longValue()))return;
                ordinary248[0]="✓ Verified VIP "+v+" · Activity Lv."+(lv==null?1:lv);if(!owner248[0])lvLine.setText(ordinary248[0]);
                regularNoble335[0]="✓ Verified Noble "+nobleTier9988+" (server record)";
                if(!owner248[0])nobleBadge997.setText(regularNoble335[0]);
            }).addOnFailureListener(err->{
                // Never substitute unverified local state on network error.
            });
        if(db!=null&&KingDocumentId10036.valid(activeRoomId997))addRoomGiftCharisma();
        // Real public Gift Wish: resolves from the saved KING account, not
        // private phone preferences or invented demo gift achievements.
        final String wishUid9983=uid;
        TextView wishBadge9983=tv("🎁 Gift Wish • Loading…",13,PURPLE,true);
        wishBadge9983.setBackground(bg(0xfffff6d5,12));
        LinearLayout.LayoutParams wishLp9983=new LinearLayout.LayoutParams(-1,dp(42));
        wishLp9983.topMargin=dp(4);
        body.addView(wishBadge9983,wishLp9983);
        db.collection("king_me_wishes").document(wishUid9983)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(w->{
                if(isFinishing()||isDestroyed()||!wishUid9983.equals(uid))return;
                String chosen=w.exists()?w.getString("wish"):null;
                wishBadge9983.setText(KingMeGiftSummary9983.validWish(chosen)
                    ?"🎁 Gift Wish • "+chosen:"🎁 No Gift Wish selected");
            }).addOnFailureListener(err->{
                if(!isFinishing()&&!isDestroyed()&&wishUid9983.equals(uid))
                    wishBadge9983.setText("🎁 Gift Wish unavailable online");
            });
        TextView cosmetics=tv( "✨ "+effect+(badge.equals("None")?"":"\n"+KingCosmetics.badgeEmoji(badge)+" "+badge+"     💬 "+bubble),12,PURPLE,true);cosmetics.setGravity(Gravity.CENTER_VERTICAL);cosmetics.setBackground(bg(0xfff7f3fb,13));LinearLayout.LayoutParams c953=new LinearLayout.LayoutParams(-1,dp(badge.equals("None")?48:62));c953.setMargins(0,dp(5),0,0);body.addView(cosmetics,c953);
        section("About me");
        StringBuilder aboutText=new StringBuilder(bio);
        String hometown=profileText(p,"hometown");
        String birthday=profileText(p,"birthday");
        String gender=profileText(p,"gender");
        if(!hometown.isEmpty())aboutText.append("\nHometown · ").append(hometown);
        if(!birthday.isEmpty())aboutText.append("\nBirthday · ").append(birthday);
        if(!gender.isEmpty()&&!"Not specified".equals(gender))aboutText.append("\nGender · ").append(gender);
        if(!tags.isEmpty())aboutText.append("\nLabels · ").append(tags);
        TextView about=tv(aboutText.toString(),14,INK,false);
        about.setBackground(bg(Color.WHITE,14));about.setPadding(dp(12),dp(8),dp(12),dp(8));
        body.addView(about,new LinearLayout.LayoutParams(-1,-2));

        boolean ownProfile=me!=null&&uid.equals(me.getUid());
        if(ownProfile){
            row("Edit profile","Update your public information",()->KingNav.openMeAction(this,"edit_profile"));
        }else{
            LinearLayout actions=new LinearLayout(this);
            actions.setGravity(Gravity.CENTER);
            followBtn=action("＋ Follow");
            followBtn.setOnClickListener(v->KingSafe.run(this,"public-profile-follow",this::toggleFollow));
            actions.addView(followBtn);
            TextView msg=action("✉ Message");
            msg.setOnClickListener(v->KingSafe.run(this,"public-profile-chat",this::openChat));
            actions.addView(msg);
            TextView gift=action("🎁 Gift");
            gift.setOnClickListener(v->KingSafe.run(this,"public-profile-gift",this::openGift));
            actions.addView(gift);
            body.addView(actions);
        }
        addPublicCounts940();

        section("Profile & Collection");
        addWornMedal();
        row("📷 Profile photos","Open this account’s photo gallery",()->{
            Intent gallery=new Intent(this,KingProfileGalleryActivity.class);
            gallery.putExtra("uid",uid);
            startActivity(gallery);
        });
        row("⭐ Levels & VIP","Only server-confirmed prestige is verified",()->showPublicCollection953(p));
        row("🎭 Collection & cosmetics","Entrance and chat bubble",()->showPublicCollection953(p));
        if(!ownProfile)row("🎁 Send a gift","Open gifting for this profile",this::openGift);
        row("💞 Relationship","CP / relationship center",()->openCommunity("Relationship"));
        row("🏠 Family","Family square and party",()->openCommunity("Family"));
        section("Safety & Sharing");row("↗ Share KING ID","Share this profile",this::share);
        if(!ownProfile){
            row("⚑ Report","Report this user",this::report);
            row("🚫 Block / Unblock","Keep this user out of your social feed",this::toggleBlock);
            checkFollow();
        }
    }
    private void addRoomGiftCharisma(){
        final String viewingUid=uid,viewingRoom=activeRoomId997;
        final int historyLimit=150;
        TextView charisma=tv("🔥 Room Charisma • Loading gifts…",13,0xff6d4e1b,true);
        charisma.setBackground(bg(0xfffff5dc,12));
        charisma.setMinHeight(dp(62));
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
        params.topMargin=dp(4);
        body.addView(charisma,params);
        db.collection("live_rooms").document(viewingRoom).collection("events")
            .orderBy("createdAt",Query.Direction.DESCENDING).limit(historyLimit)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(events->{
                if(!roomGiftCharismaCurrent(charisma,viewingUid,viewingRoom))return;
                long paidQuantity=0,freeQuantity=0,paidScore=0;
                for(DocumentSnapshot event:events.getDocuments()){
                    if(event.getMetadata().hasPendingWrites()||!"gift".equals(event.get("type"))
                        ||!viewingUid.equals(event.get("targetUid")))continue;
                    Object quantity=event.get("giftQty");
                    if(quantity==null)quantity=event.get("quantity");
                    if(quantity==null)quantity=event.get("qty");
                    if(!(quantity instanceof Long))continue;
                    long count=(Long)quantity;
                    Object free=event.get("freeGift"),value=event.get("giftValue");
                    if(Boolean.TRUE.equals(free)&&Long.valueOf(0).equals(value)
                        &&count>=1&&count<=KingFreeGift973.MAX_QTY){
                        freeQuantity+=count;
                    }else if(Boolean.FALSE.equals(free)&&event.getId().startsWith("gift_")
                             &&value instanceof Long&&(Long)value>0L
                             &&(Long)value<=KingGiftCatalog10064.MAX_TOTAL
                             &&KingGiftCatalog10064.validQuantity(count)){
                        paidQuantity+=count;
                        paidScore+=(Long)value;
                    }
                }
                java.text.NumberFormat number=java.text.NumberFormat.getIntegerInstance();
                charisma.setText("🔥 Room Charisma • "+number.format(paidScore)+" paid gift score\n"
                    +number.format(paidQuantity)+" paid and "+number.format(freeQuantity)+" free gifts received\n"
                    +"Latest "+number.format(events.size())+" room events");
            })
            .addOnFailureListener(error->{
                if(roomGiftCharismaCurrent(charisma,viewingUid,viewingRoom))
                    charisma.setText("🔥 Room Charisma unavailable online");
            });
    }

    private boolean roomGiftCharismaCurrent(TextView label,String viewingUid,String viewingRoom){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&label.getParent()==body
            &&viewingUid.equals(uid)&&viewingRoom.equals(activeRoomId997)
            &&me!=null&&current!=null&&me.getUid().equals(current.getUid());
    }

    private String profileText(DocumentSnapshot document,String field){
        Object value=document.get(field);
        return value instanceof String?((String)value).trim():"";
    }

    private void addWornMedal(){
        publicMedalLabel=tv("",14,INK,true);
        publicMedalLabel.setVisibility(View.GONE);
        publicMedalLabel.setBackground(bg(0xffffedb6,12));
        body.addView(publicMedalLabel,new LinearLayout.LayoutParams(-1,dp(48)));
        attachWornMedal();
        if(me!=null&&uid.equals(me.getUid())){
            row("🏅 Medal Wall","View achievements and choose a medal",()->openDeep("medal_center"));
        }
    }

    private void detachWornMedal(){
        if(publicMedalListener!=null)publicMedalListener.remove();
        publicMedalListener=null;
    }

    private void attachWornMedal(){
        detachWornMedal();
        final TextView label=publicMedalLabel;
        if(label==null||label.getParent()!=body)return;
        final int generation=profileEpoch10068;
        publicMedalListener=db.collection("king_worn_medals").document(uid)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snapshot,error)->{
                if(!profileCurrent10068(generation)||label!=publicMedalLabel||label.getParent()!=body)return;
                if(snapshot!=null&&(snapshot.getMetadata().isFromCache()||snapshot.getMetadata().hasPendingWrites()))return;
                KingMedals medal=error==null&&snapshot!=null?KingMedals.find(snapshot.getString("medal")):null;
                label.setVisibility(medal==null?View.GONE:View.VISIBLE);
                if(medal!=null)label.setText(medal.icon+"  "+medal.label);
            });
    }

    private void showPublicCollection953(DocumentSnapshot p){
        String frame=safe(KingPublicStyle323.read(p,"equippedFrame"),"Minimal Frame"),effect=safe(KingPublicStyle323.read(p,"entranceEffect"),"None"),bubble=safe(KingPublicStyle323.read(p,"chatBubble"),"Classic Purple"),badge=safe(p.getString("nameBadge"),"None");
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(8),dp(14),dp(10));
        TextView title=tv("👑 "+name+" • Collection",17,INK,true);title.setGravity(Gravity.CENTER);root.addView(title);
        TextView progress=tv("Checking verified prestige…",13,INK,true);progress.setBackground(bg(0xfffff1bd,14));root.addView(progress,new LinearLayout.LayoutParams(-1,-2));
        TextView cosmetic=tv( "✨ "+effect+"\n💬 "+bubble+"\n🏷 "+badge,13,PURPLE,true);cosmetic.setBackground(bg(0xfff6f2fa,14));root.addView(cosmetic,new LinearLayout.LayoutParams(-1,-2));
        root.addView(tv("Frame, entrance, badge and chat bubble reflect this member’s profile selections.",12,MUTED,false));
        AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle("Collection").setView(root).setPositiveButton("Send Gift",(di,which)->openGift()).setNegativeButton("Close",null);
        FirebaseUser viewer=FirebaseAuth.getInstance().getCurrentUser();
        if(viewer!=null&&uid.equals(viewer.getUid()))builder.setNeutralButton("My Medals",(di,which)->openDeep("medal_center"));
        AlertDialog dialog=builder.show();
        final String target=uid;
        final boolean[] owner335={false};
        final String[] regular335={"Checking verified prestige…"};
        KingOwner335.watch(progress,target,verified->{
            owner335[0]=verified;
            progress.setText(verified?KingOwner335.LABEL:regular335[0]);
        });
        KingLive247.watch(progress,"king_public_prestige/"+target,grant->{
            int v=KingLiveDp331.vip(grant);
            regular335[0]=v>=0?"✓ Verified VIP "+v+" • Noble "+grant.getLong("nobleLevel"):"No verified public prestige record";
            if(!owner335[0])progress.setText(regular335[0]);
        });
    }

    private void loadProfilePhoto940(android.widget.ImageView image,TextView fallback,String url){
        KingProfileImages10068.load(this,image,fallback,url);
    }

    private void addPublicCounts940(){
        LinearLayout counts=new LinearLayout(this);counts.setGravity(Gravity.CENTER);counts.setPadding(0,dp(6),0,dp(6));
        publicFollowers940=publicStat940(counts,"…","Followers");publicFollowing940=publicStat940(counts,"…","Following");publicFriends940=publicStat940(counts,"…","Friends");
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(66));cp.setMargins(0,dp(5),0,dp(5));body.addView(counts,cp);loadPublicCounts940();
    }
    private TextView publicStat940(LinearLayout row,String value,String label){
        TextView t=tv(value+"\n"+label,13,INK,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(Color.WHITE,12));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(58),1);p.setMargins(dp(2),0,dp(2),0);row.addView(t,p);return t;
    }
    private void setPublicStat940(TextView v,long n,String label){if(v!=null)v.setText(n+"\n"+label);}
    private void failPublicCounts940(){if(publicFollowers940!=null)publicFollowers940.setText("—\nFollowers");if(publicFollowing940!=null)publicFollowing940.setText("—\nFollowing");if(publicFriends940!=null)publicFriends940.setText("—\nFriends");}
    private void removePublicFollowListeners965(){
        if(incoming965!=null){incoming965.remove();incoming965=null;}
        if(outgoing965!=null){outgoing965.remove();outgoing965=null;}
        if(followDoc965!=null){followDoc965.remove();followDoc965=null;}
        publicFollowerSet965.clear();publicFollowingSet965.clear();
        publicIncomingLoaded965=false;publicOutgoingLoaded965=false;
    }

    private void drawPublicFollowCounts965(){
        if(isFinishing()||isDestroyed())return;
        if(publicIncomingLoaded965)
            setPublicStat940(publicFollowers940,publicFollowerSet965.size(),"Followers");
        if(publicOutgoingLoaded965)
            setPublicStat940(publicFollowing940,publicFollowingSet965.size(),"Following");
        if(publicIncomingLoaded965&&publicOutgoingLoaded965){
            int mutual965=0;
            for(String u:publicFollowerSet965)if(publicFollowingSet965.contains(u))mutual965++;
            setPublicStat940(publicFriends940,mutual965,"Friends");
        }
    }

    private void loadPublicCounts940(){
        if(db==null||uid==null||uid.isEmpty()){failPublicCounts940();return;}
        if(incoming965!=null){incoming965.remove();incoming965=null;}
        if(outgoing965!=null){outgoing965.remove();outgoing965=null;}
        publicIncomingLoaded965=false;publicOutgoingLoaded965=false;
        outgoing965=db.collection("follows").whereEqualTo("followerUid",uid)
            .addSnapshotListener((snap,e)->{
                if(isFinishing()||isDestroyed())return;
                if(e!=null||snap==null){failPublicCounts940();return;}
                publicFollowingSet965.clear();
                for(DocumentSnapshot d:snap.getDocuments()){
                    String value=d.getString("targetUid");
                    if(value!=null&&!value.isEmpty())publicFollowingSet965.add(value);
                }
                publicOutgoingLoaded965=true;
                drawPublicFollowCounts965();
            });
        incoming965=db.collection("follows").whereEqualTo("targetUid",uid)
            .addSnapshotListener((snap,e)->{
                if(isFinishing()||isDestroyed())return;
                if(e!=null||snap==null){failPublicCounts940();return;}
                publicFollowerSet965.clear();
                for(DocumentSnapshot d:snap.getDocuments()){
                    String value=d.getString("followerUid");
                    if(value!=null&&!value.isEmpty())publicFollowerSet965.add(value);
                }
                publicIncomingLoaded965=true;
                drawPublicFollowCounts965();
            });
    }

    private TextView action(String s){TextView t=tv(s,12,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(PURPLE,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(50),1);lp.setMargins(dp(2),dp(6),dp(2),dp(6));t.setLayoutParams(lp);return t;}
    private void section(String s){TextView t=tv(s.toUpperCase(),12,MUTED,true);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(38));lp.setMargins(0,dp(8),0,0);body.addView(t,lp);}    
    private void row(String a,String b,Runnable r){LinearLayout x=new LinearLayout(this);x.setOrientation(LinearLayout.VERTICAL);x.setPadding(dp(14),dp(8),dp(14),dp(8));x.setBackground(bg(Color.WHITE,14));TextView t=tv(a,15,INK,true);TextView d=tv(b,11,MUTED,false);x.addView(t,new LinearLayout.LayoutParams(-1,dp(30)));x.addView(d,new LinearLayout.LayoutParams(-1,dp(25)));x.setOnClickListener(v->KingSafe.run(this,"public-profile-row:"+a,r));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(62));lp.setMargins(0,dp(4),0,dp(4));body.addView(x,lp);}    
    private String followId(){return me==null?"":KingSocialIdentity965.followId(me.getUid(),uid);}    
    private void checkFollow(){
        if(followDoc965!=null){followDoc965.remove();followDoc965=null;}
        if(me==null||db==null||me.getUid().equals(uid)){
            if(followBtn!=null)followBtn.setText(me!=null&&me.getUid().equals(uid)?"My Profile":"＋ Follow");
            return;
        }
        // A live listener reflects changes made from other devices immediately.
        followDoc965=db.collection("follows").document(followId()).addSnapshotListener((d,e)->{
            if(!isFinishing()&&!isDestroyed()&&followBtn!=null){
                if(e!=null){followBtn.setText("Follow unavailable");return;}
                followBtn.setText(d!=null&&d.exists()?"✓ Following":"＋ Follow");
            }
        });
        migrateLegacyFollow965();
    }
    private void migrateLegacyFollow965(){
        if(me==null||db==null||uid==null||uid.isEmpty()||uid.equals(me.getUid()))return;
        // v9.6.4 Public Profile used _ while every other Social/Party page used __.
        final com.google.firebase.firestore.DocumentReference oldRef=
            db.collection("follows").document(KingSocialIdentity965.legacyFollowId(me.getUid(),uid));
        oldRef.get().addOnSuccessListener(oldDoc->{
            if(!oldDoc.exists()||!me.getUid().equals(oldDoc.getString("followerUid"))
                ||!uid.equals(oldDoc.getString("targetUid")))return;
            final com.google.firebase.firestore.DocumentReference current=
                db.collection("follows").document(followId());
            current.get().addOnSuccessListener(nowDoc->{
                if(nowDoc.exists()){
                    oldRef.delete().addOnFailureListener(e->{});
                    return;
                }
                java.util.Map<String,Object> migrated=new java.util.HashMap<>();
                migrated.put("followerUid",me.getUid());
                migrated.put("targetUid",uid);
                migrated.put("createdAt",oldDoc.get("createdAt")==null
                    ?com.google.firebase.firestore.FieldValue.serverTimestamp():oldDoc.get("createdAt"));
                current.set(migrated).addOnSuccessListener(v->
                    oldRef.delete().addOnFailureListener(e->{}))
                    .addOnFailureListener(e->toast("Old Follow will sync when network returns"));
            });
        });
    }


    private void toggleFollow(){
        if(me==null||db==null){toast("Sign in first");return;}
        final String target=uid;
        KingFollowLive9997.toggle(db,me,target,displayName(),(following,error)->{
            if(isFinishing()||isDestroyed()||!target.equals(uid))return;
            if(error!=null){toast("Follow not changed • "+safe(error.getMessage()));return;}
            toast(Boolean.TRUE.equals(following)?"Following":"Unfollowed");
            checkFollow();
        });
    }
    private void openChat(){if(me==null){toast("Sign in first");return;}Intent i=new Intent(this,ChatActivity.class);i.putExtra("peerUid",uid);i.putExtra("peerName",name);startActivity(i);}    
    private void openGift(){
        if(me==null){toast("Sign in first");return;}
        if(uid.equals(me.getUid())){toast("Choose another member to send a gift.");return;}
        if(getIntent().getBooleanExtra("returnRoomGift",false)&&!activeRoomId997.isEmpty()){
            setResult(RESULT_OK,new Intent().putExtra("targetUid",uid));
            finish();
            return;
        }
        Intent gift=new Intent(this,KingGiftCenterActivity.class);
        gift.putExtra("targetUid",uid);
        gift.putExtra("targetName",name);
        startActivity(gift);
    }
    private void openCommunity(String tab){Intent i=new Intent(this,CommunityHubActivity.class);i.putExtra("tab",tab);if("Relationship".equals(tab)){i.putExtra("targetUid",uid);i.putExtra("targetName",name);}startActivity(i);}    
    private void openDeep(String route){Intent i=new Intent(this,KingDeepFlowActivity.class);i.putExtra("route",route);startActivity(i);}    
    private void share(){
        if(me==null||db==null||uid==null||uid.isEmpty()){toast("Sign in to share a KING profile");return;}
        final String target=uid;
        db.collection("public_profiles").document(target)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(p->{
                if(isFinishing()||isDestroyed()||!target.equals(uid))return;
                String id=KingPublicId9996.verified(p.getString("publicId"));
                if(id==null){toast("This profile has no issued KING ID");return;}
                Intent send=new Intent(Intent.ACTION_SEND);send.setType("text/plain");
                send.putExtra(Intent.EXTRA_TEXT,"KING Plus • "+name+" • KING ID "+id);
                startActivity(Intent.createChooser(send,"Share profile"));
            }).addOnFailureListener(error->{if(!isFinishing()&&!isDestroyed())toast("Could not verify KING ID • try again");});
    }
    private boolean profileSafetyBusy=false;
    private boolean safetyAccount(String owner,String target){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&current!=null&&owner.equals(current.getUid())&&target.equals(uid);
    }
    private void report(){
        if(me==null||db==null){toast("Sign in first");return;}
        final String owner=me.getUid(),target=uid;
        if(!safetyAccount(owner,target)||owner.equals(target)||profileSafetyBusy)return;
        String[] reasons={"Spam","Harassment","Inappropriate content","Impersonation","Other"};
        new AlertDialog.Builder(this).setTitle("Report "+name).setItems(reasons,(d,w)->{
            if(!safetyAccount(owner,target)||profileSafetyBusy)return;
            if(!KingNetwork.online(this)){toast("Connect to submit a report");return;}
            profileSafetyBusy=true;
            com.google.firebase.firestore.DocumentReference reportRef=db.collection("reports").document();
            com.google.firebase.firestore.DocumentReference receiptRef=db.collection("user_report_history").document(owner).collection("items").document(reportRef.getId());
            Map<String,Object>m=new HashMap<>();m.put("reporterUid",owner);m.put("targetUid",target);m.put("target",target);m.put("reason",reasons[w]);m.put("source","profile");m.put("createdAt",FieldValue.serverTimestamp());
            Map<String,Object>receipt=new HashMap<>();receipt.put("reporterUid",owner);receipt.put("reportId",reportRef.getId());receipt.put("target",target);receipt.put("reason",reasons[w]);receipt.put("submittedAt",FieldValue.serverTimestamp());
            com.google.firebase.firestore.WriteBatch batch=db.batch();
            batch.set(reportRef,m);batch.set(receiptRef,receipt);
            batch.commit().addOnSuccessListener(this,v->{profileSafetyBusy=false;if(safetyAccount(owner,target))toast("Report submitted • saved in Report History");})
                .addOnFailureListener(this,error->{profileSafetyBusy=false;if(safetyAccount(owner,target))toast("Report not confirmed. Retry online.");});
        }).setNegativeButton("Cancel",null).show();
    }
    private void toggleBlock(){
        if(me==null||db==null){toast("Sign in first");return;}
        final String owner=me.getUid(),target=uid;
        if(owner.equals(target)){toast("You cannot block yourself");return;}
        if(!safetyAccount(owner,target)||profileSafetyBusy)return;
        profileSafetyBusy=true;
        db.collection("blocks").whereEqualTo("ownerUid",owner).whereEqualTo("targetUid",target).limit(1)
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(this,existing->{
                if(!safetyAccount(owner,target)){profileSafetyBusy=false;return;}
                boolean blocked=!existing.isEmpty();
                new AlertDialog.Builder(this).setTitle(blocked?"Unblock user?":"Block user?")
                    .setMessage(name).setNegativeButton("Cancel",(d,w)->profileSafetyBusy=false)
                    .setOnCancelListener(d->profileSafetyBusy=false).setPositiveButton(blocked?"Unblock":"Block",(d,w)->{
                        if(!safetyAccount(owner,target)){profileSafetyBusy=false;return;}
                        com.google.firebase.firestore.DocumentReference ref=db.collection("blocks").document(owner+"_"+target);
                        com.google.android.gms.tasks.Task<Void> write;
                        if(blocked)write=ref.delete();
                        else{Map<String,Object>m=new HashMap<>();m.put("ownerUid",owner);m.put("targetUid",target);m.put("createdAt",FieldValue.serverTimestamp());write=ref.set(m);}
                        write.addOnSuccessListener(this,v->{profileSafetyBusy=false;if(safetyAccount(owner,target))toast(blocked?"Unblocked":"Blocked");})
                            .addOnFailureListener(this,error->{profileSafetyBusy=false;if(safetyAccount(owner,target))toast("Block change not confirmed. Retry online.");});
                    }).show();
            }).addOnFailureListener(this,error->{profileSafetyBusy=false;if(safetyAccount(owner,target))toast("Block status unavailable. Retry online.");});
    }
    private String displayName(){String n=getSharedPreferences("MainActivity",MODE_PRIVATE).getString("name","KING User");return safe(n,"KING User");}
    private String safe(String s,String f){return s==null||s.trim().isEmpty()?f:s.trim();} private String safe(String s){return safe(s,"Unknown error");}
    private String publicId(String uid){return KingSocialIdentity965.publicId(uid);}
    @Override protected void onStart(){
        super.onStart();
        FirebaseUser signed=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null||signed==null||!me.getUid().equals(signed.getUid())){finish();return;}
        profileVisible10068=true;load();
        attachWornMedal();
        if(publicFollowers940!=null && incoming965==null && outgoing965==null)loadPublicCounts940();
        if(followBtn!=null && followDoc965==null)checkFollow();
    }
    @Override protected void onStop(){
        profileVisible10068=false;++profileEpoch10068;
        detachWornMedal();
        if(profileLive10068!=null){profileLive10068.remove();profileLive10068=null;}
        removePublicFollowListeners965();
        super.onStop();
    }
    @Override protected void onDestroy(){
        detachWornMedal();
        if(profileLive10068!=null){profileLive10068.remove();profileLive10068=null;}
        removePublicFollowListeners965();
        super.onDestroy();
    }
    
}
