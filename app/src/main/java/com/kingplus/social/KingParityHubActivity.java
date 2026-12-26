package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.AggregateQuerySnapshot;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** KING Plus original parity center: KTV stage, PK arena, family/VIP entry and social matching. */
public class KingParityHubActivity extends Activity {
    private static final int CARD=0xffffffff, CARD2=0xfff1eafa, PURPLE=0xff7555b7,
        GOLD=0xffdcb65d, MUTED=0xff766a80, INK=0xff292044;
    private FirebaseFirestore db; private FirebaseUser me; private LinearLayout body; private TextView title;
    private View sectionTabs,backButton;
    private ScrollView homeScroll;
    private boolean homeUnorderedRooms;
    private static final int HOME_ROOM_PAGE_SIZE=20;
    private static final String HOME_GRID_ROW="king-home-grid-row";
    private String route="home", roomId="", roomName="KING Party";
    private SharedPreferences prefs;
    private String homeRoomCategory="Hot";
    private String homeRoomSearch="";
    private int homeRoomRequest;
    private int homeSnapshotGeneration;
    private final android.os.Handler homeRefreshHandler=new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable homeRefresh=this::refreshHomeIfVisible;
    private void refreshHomeIfVisible(){if(homeForeground&&"home".equals(route)&&activeHomeRoomRows!=null)loadHomeLiveRooms(activeHomeRoomRows);}
    private int routeGeneration;
    private ListenerRegistration homeRoomsListener,homeActivity345;
    private QuerySnapshot homePage345;
    private final Map<String,DocumentSnapshot> liveCandidates345=new LinkedHashMap<>();
    private ListenerRegistration homeFavoritesListener;
    private final java.util.Set<String> homeFavorites=new java.util.HashSet<>();
    private final java.util.Set<String> homeFavoriteChanges=new java.util.HashSet<>();
    private final Map<String,TextView> homeFavoriteButtons=new HashMap<>();
    private int homeFavoritesGeneration;
    private LinearLayout activeHomeRoomRows;
    private boolean homeForeground;
    private String homeRoomAccount = "";
    private DocumentSnapshot homeRoomCursor;
    private final ArrayList<DocumentSnapshot> homeRoomPrevious=new ArrayList<>();

    private boolean openingParty;
    private int homeJoinRequest;
    private String homePartyFeature="";

    private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView tv(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(12),dp(7),dp(12),dp(7));return t;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private String safe(String s,String f){return s==null||s.trim().isEmpty()?f:s.trim();}
    private String name(){if(me!=null&&me.getDisplayName()!=null&&!me.getDisplayName().trim().isEmpty())return me.getDisplayName().trim();return prefs.getString("name","KING User");}

    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("MainActivity",MODE_PRIVATE);route=safe(getIntent().getStringExtra("route"),"home");roomId=safe(getIntent().getStringExtra("roomId"),"");roomName=safe(getIntent().getStringExtra("roomName"),"KING Party");try{db=FirebaseFirestore.getInstance();me=FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}shell();showIntentRoute(getIntent());}

    private void shell(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackground(KingRoyalTheme10021.page());
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(dp(8),dp(6),dp(8),dp(4));head.setBackground(KingRoyalTheme10021.header(this));
        TextView back=tv("‹",30,INK,true);backButton=back;back.setGravity(Gravity.CENTER);back.setOnClickListener(v->{if(!"home".equals(route))show("home");else finish();});head.addView(back,new LinearLayout.LayoutParams(dp(52),dp(56)));
        title=tv("👑 KING Plus",25,0xff48216e,true);title.setTypeface(Typeface.create("serif",Typeface.BOLD_ITALIC));title.setSingleLine(true);title.setEllipsize(TextUtils.TruncateAt.END);
        head.addView(title,new LinearLayout.LayoutParams(0,dp(56),1));
        
        TextView find=tv("⌕",26,INK,true);find.setGravity(Gravity.CENTER);find.setContentDescription("Search live rooms");find.setOnClickListener(v->{if(!"home".equals(route))show("home");showHomeRoomSearch();});head.addView(find,new LinearLayout.LayoutParams(dp(48),dp(48)));
        TextView create=tv("⌂+",22,0xff46206e,true);create.setGravity(Gravity.CENTER);create.setPadding(0,0,0,0);create.setContentDescription("Create room");create.setOnClickListener(v->openPartyCreate());head.addView(create,new LinearLayout.LayoutParams(dp(48),dp(48)));
        root.addView(head,new LinearLayout.LayoutParams(-1,dp(60)));
        HorizontalScrollView hsv=new HorizontalScrollView(this);sectionTabs=hsv;hsv.setHorizontalScrollBarEnabled(false);LinearLayout tabs=new LinearLayout(this);tabs.setPadding(dp(8),0,dp(8),dp(8));
        String[][] all={{"✨","Home","home"},{"🎤","KTV","ktv"},{"⚔️","PK","pk"},{"🎲","Match","match"},{"🏰","Stage","stage"},{"👑","Family","family"},{"💎","VIP/Rank","vip"}};
        for(String[] x:all){TextView t=tv(x[0]+" "+x[1],12,INK,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(CARD2,16));String r=x[2];t.setOnClickListener(v->KingSafe.run(this,"parity-tab:"+r,()->show(r)));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(84),dp(38));lp.setMargins(dp(4),0,dp(4),0);tabs.addView(t,lp);}hsv.addView(tabs);root.addView(hsv,new LinearLayout.LayoutParams(-1,dp(46)));
        ScrollView sv=new ScrollView(this);homeScroll=sv;sv.setFillViewport(true);body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(7),dp(6),dp(7),dp(16));sv.addView(body);root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        root.addView(rootNav(),new LinearLayout.LayoutParams(-1,-2));setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            Insets safeArea=insets.getInsets(WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safeArea.left,safeArea.top,safeArea.right,safeArea.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    @Override protected void onStart(){
        super.onStart();
        homeForeground=true;
        boolean returnedFromParty=openingParty;
        openingParty=false;
        FirebaseUser current=db==null?null:FirebaseAuth.getInstance().getCurrentUser();
        me=current;
        String uid=current==null?"":current.getUid();
        if(!uid.equals(homeRoomAccount)){
            homeRoomAccount=uid;
            homeRoomSearch="";
            homePartyFeature="";
            homeUnorderedRooms=false;
            homeRoomCursor=null;
            homeRoomPrevious.clear();
        }
        listenHomeFavorites(uid);
        if(returnedFromParty&&"home".equals(route)){
            homePartyFeature="";
            show("home");
        }else if("home".equals(route)&&activeHomeRoomRows!=null)
            loadHomeLiveRooms(activeHomeRoomRows);
    }

    @Override protected void onStop(){
        homeForeground=false;
        ++homeRoomRequest;
        stopHomeRoomListener();
        stopHomeFavorites();
        super.onStop();
    }

    @Override protected void onDestroy(){
        homeForeground=false;
        ++homeRoomRequest;
        ++routeGeneration;
        stopHomeRoomListener();
        stopHomeFavorites();
        activeHomeRoomRows=null;
        super.onDestroy();
    }

    /** Shared five-tab navigation. Voice rooms belong to Home. */
    private LinearLayout rootNav(){
        return KingNav.bottomArea(this,0,destination->{
            if(destination==0){if(!"home".equals(route))show("home");}
            else KingNav.openRoot(this,destination);
        });
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        roomId=safe(intent.getStringExtra("roomId"),"");
        roomName=safe(intent.getStringExtra("roomName"),"KING Party");
        showIntentRoute(intent);
    }

    private void showIntentRoute(Intent intent){
        String page=safe(intent.getStringExtra("route"),"home");
        if("home".equals(page)&&intent.getBooleanExtra("focusLiveRooms",false))openPartyLobby();
        else show(page);
    }

    private void show(String r){++routeGeneration;++homeRoomRequest;stopHomeRoomListener();activeHomeRoomRows=null;route=r;body.removeAllViews();if(sectionTabs!=null)sectionTabs.setVisibility("home".equals(r)?View.GONE:View.VISIBLE);if(backButton!=null)backButton.setVisibility("home".equals(r)?View.GONE:View.VISIBLE);if(homeScroll!=null)homeScroll.scrollTo(0,0);if(title!=null)title.setText(titleFor(r));if("ktv".equals(r))ktv();else if("pk".equals(r))pk();else if("match".equals(r))match();else if("stage".equals(r))stage();else if("family".equals(r))openFamily();else if("vip".equals(r))vip();else home();}
    private String titleFor(String r){if("ktv".equals(r))return "KTV Stage";if("pk".equals(r))return "PK Arena";if("match".equals(r))return "Match";if("stage".equals(r))return "Party Stage";if("family".equals(r))return "Family";if("vip".equals(r))return "VIP & Rank";return "👑 KING Plus";}
    private void hero(String a,String b){TextView h=tv(a+"\n"+b,18,INK,true);h.setGravity(Gravity.CENTER_VERTICAL);h.setBackground(KingRoyalTheme10021.card(this,18));h.setPadding(dp(18),dp(16),dp(18),dp(16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,dp(8));body.addView(h,lp);KingPresentationView visual=new KingPresentationView(this,route);LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,dp(158));vp.setMargins(0,0,0,dp(12));body.addView(visual,vp);}
    private TextView action(String s,Runnable r){TextView t=tv(s,KingNav.ACTION_TEXT_SP,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(KingNav.ACTION_HEIGHT_DP));t.setBackground(KingRoyalTheme10021.violetCard(this,14));t.setOnClickListener(v->KingSafe.run(this,"parity-action:"+s,r));return t;}
    private void card(String icon,String a,String b,Runnable r){LinearLayout x=new LinearLayout(this);x.setGravity(Gravity.CENTER_VERTICAL);x.setPadding(dp(12),dp(8),dp(12),dp(8));x.setBackground(KingRoyalTheme10021.card(this,16));TextView i=tv(icon,28,INK,false);i.setGravity(Gravity.CENTER);x.addView(i,new LinearLayout.LayoutParams(dp(54),dp(62)));LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);TextView aa=tv(a,16,INK,true);aa.setPadding(0,0,0,0);TextView bb=tv(b,11,MUTED,false);bb.setPadding(0,dp(2),0,0);info.addView(aa);info.addView(bb);x.addView(info,new LinearLayout.LayoutParams(0,dp(62),1));TextView ar=tv("›",28,GOLD,true);ar.setGravity(Gravity.CENTER);x.addView(ar,new LinearLayout.LayoutParams(dp(36),dp(62)));x.setOnClickListener(v->KingSafe.run(this,"parity-card:"+a,r));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(78));lp.setMargins(0,dp(5),0,dp(5));body.addView(x,lp);}
    private boolean cloud(){if(me==null||db==null){toast("Google / Firebase sign-in required");return false;}return true;}
    private boolean room(){if(!cloud())return false;if(roomId.isEmpty()){toast("Open this from a live Party room");return false;}return true;}

    private void home(){
        // Approved KING Plus room-first feed: five filters, two columns, in-feed royal banner.
        LinearLayout roomRows=new LinearLayout(this);
        roomRows.setOrientation(LinearLayout.VERTICAL);
        LinearLayout filterRow=new LinearLayout(this);
        filterRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] categories={"Hot","Event","Date","Music","Game"};
        for(String category:categories){
            TextView chip=tv(category,13,INK,true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(2),0,dp(2),0);
            chip.setSingleLine(true);
            chip.setAutoSizeTextTypeUniformWithConfiguration(10,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            styleHomeFilter(chip,category.equals(homeRoomCategory));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(36),1);
            lp.setMargins(dp(3),0,dp(3),0);filterRow.addView(chip,lp);
            chip.setOnClickListener(v->{
                homeRoomSearch="";homeRoomCategory=category;homeUnorderedRooms=false;
                homeRoomCursor=null;homeRoomPrevious.clear();
                for(int i=0;i<filterRow.getChildCount();i++){
                    TextView option=(TextView)filterRow.getChildAt(i);
                    styleHomeFilter(option,category.contentEquals(option.getText()));
                }
                loadHomeLiveRooms(roomRows);
            });
        }
        LinearLayout.LayoutParams filters=new LinearLayout.LayoutParams(-1,dp(44));
        filters.setMargins(0,0,0,dp(5));body.addView(filterRow,filters);
        if(!homePartyFeature.isEmpty()){
            LinearLayout choice=new LinearLayout(this);choice.setGravity(Gravity.CENTER_VERTICAL);
            choice.setBackground(KingRoyalTheme10021.card(this,12));
            choice.addView(tv("Select a room for "+titleFor(homePartyFeature),14,INK,true),new LinearLayout.LayoutParams(0,-2,1));
            choice.addView(homeAction("Cancel",()->{homePartyFeature="";show("home");focusHomeRoomResults();}),new LinearLayout.LayoutParams(-2,dp(44)));
            body.addView(choice);
        }
        if(!homeRoomSearch.isEmpty())body.addView(homeAction("Clear search: "+homeRoomSearch,()->{homeRoomSearch="";homeRoomCursor=null;homeRoomPrevious.clear();show("home");}));
        body.addView(roomRows,new LinearLayout.LayoutParams(-1,-2));
        activeHomeRoomRows=roomRows;
        if(homeForeground)loadHomeLiveRooms(roomRows);

        // Existing destinations remain accessible without crowding the live-room feed.
        LinearLayout quick=new LinearLayout(this);quick.setGravity(Gravity.CENTER_VERTICAL);
        quick.addView(homeAction("Join room",this::showHomeJoin),new LinearLayout.LayoutParams(0,dp(44),1));
        quick.addView(homeAction("Favorites",this::openSavedHomeRooms),new LinearLayout.LayoutParams(0,dp(44),1));
        quick.addView(homeAction("Refresh",()->{homeRoomCursor=null;homeRoomPrevious.clear();homeUnorderedRooms=false;loadHomeLiveRooms(roomRows);}),new LinearLayout.LayoutParams(0,dp(44),1));
        body.addView(quick,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView more=action("More KING Plus services ›",this::showHomeServices);
        LinearLayout.LayoutParams moreLp=new LinearLayout.LayoutParams(-1,dp(44));moreLp.topMargin=dp(7);body.addView(more,moreLp);
    }

    private void styleHomeFilter(TextView chip,boolean selected){
        chip.setSelected(selected);
        chip.setTextColor(selected?Color.WHITE:0xff3b225d);
        if(selected){
            GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xffab4ed5,0xff7026a8});
            d.setCornerRadius(dp(19));chip.setBackground(d);
        }else chip.setBackground(bg(0xffefe8fa,19));
    }

    private void showHomeServices(){
        String[] choices={"All live rooms","Popular rooms","Search live rooms","Create room","Join room","Favorites","Games & Activities","Meet New People","KTV Stage","PK Arena","Party Stage","Family","VIP & Rank"};
        Runnable[] actions={this::openPartyLobby,()->{homeRoomCategory="Popular";homeRoomSearch="";homeRoomCursor=null;homeRoomPrevious.clear();homeUnorderedRooms=false;show("home");},this::showHomeRoomSearch,this::openPartyCreate,this::showHomeJoin,this::openSavedHomeRooms,
            ()->KingNav.openMainTab(this,1),()->KingNav.openRoot(this,3),()->chooseRoomForFeature("ktv"),()->chooseRoomForFeature("pk"),()->chooseRoomForFeature("stage"),()->show("family"),()->show("vip")};
        new AlertDialog.Builder(this).setTitle("KING Plus").setItems(choices,(d,which)->KingSafe.run(this,"home-service:"+choices[which],actions[which])).setNegativeButton("Close",null).show();
    }

    private void addHomeRoyalBanner(LinearLayout rows){
        for(int i=0;i<rows.getChildCount();i++)if("king-home-royal-banner".equals(rows.getChildAt(i).getTag()))return;
        FrameLayout banner=new FrameLayout(this);banner.setTag("king-home-royal-banner");
        GradientDrawable goldPurple=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff56277c,0xffa16dd6,0xff6940ad});
        goldPurple.setCornerRadius(dp(14));goldPurple.setStroke(dp(1),0xffe8c779);
        banner.setBackground(goldPurple);banner.setClipToOutline(true);banner.setVisibility(View.GONE);
        ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);banner.addView(art,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout copy=new LinearLayout(this);copy.setOrientation(LinearLayout.VERTICAL);copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setPadding(dp(12),dp(6),dp(12),dp(6));copy.setBackgroundColor(0x55351658);
        TextView headline=tv("",22,0xffffe7a4,true);
        headline.setTypeface(Typeface.create("serif",Typeface.BOLD_ITALIC));headline.setPadding(0,0,0,0);headline.setSingleLine(true);headline.setEllipsize(TextUtils.TruncateAt.END);
        TextView sub=tv("",12,Color.WHITE,true);sub.setPadding(0,dp(4),0,0);
        copy.addView(headline);copy.addView(sub);banner.addView(copy,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(90));bp.setMargins(dp(3),dp(6),dp(3),dp(6));rows.addView(banner,bp);
        FirebaseUser account=FirebaseAuth.getInstance().getCurrentUser();
        if(db==null||account==null)return;
        final int request=homeRoomRequest;final String uid=account.getUid();
        // Admin-published metadata only; never create example events or show expired events.
        db.collection("home_content").document("events").get(Source.SERVER).addOnSuccessListener(doc->{
            if(!canShowHomeRooms(rows,request,uid)||banner.getParent()!=rows)return;
            Object raw=doc.get("items");
            if(!(raw instanceof List))return;
            List<Map<?,?>> events=new ArrayList<>();
            for(Object item:(List<?>)raw){
                if(!(item instanceof Map)||events.size()>=12)continue;
                Map<?,?> event=(Map<?,?>)item;
                if(event.get("title") instanceof String&&event.get("startsAt") instanceof Timestamp&&event.get("endsAt") instanceof Timestamp)events.add(event);
            }
            Runnable rotate=new Runnable(){
                int index=0;
                public void run(){
                    if(!canShowHomeRooms(rows,request,uid)||banner.getParent()!=rows)return;
                    long now=System.currentTimeMillis();List<Map<?,?>> active=new ArrayList<>();
                    for(Map<?,?> e:events)if(Boolean.TRUE.equals(e.get("enabled"))&&
                        ((Timestamp)e.get("startsAt")).toDate().getTime()<=now&&now<((Timestamp)e.get("endsAt")).toDate().getTime())active.add(e);
                    active.sort((x,y)->((Timestamp)y.get("startsAt")).compareTo((Timestamp)x.get("startsAt")));
                    if(active.isEmpty()){banner.setVisibility(View.GONE);homeRefreshHandler.postDelayed(this,5000);return;}
                    Map<?,?> e=active.get(index++%active.size());
                    String name=(String)e.get("title");
                    headline.setText(name);sub.setText("Live event  •  "+active.size()+" available  ›");
                    String image=e.get("imageUrl") instanceof String?(String)e.get("imageUrl"):"";
                    KingProfileImages10068.load(KingParityHubActivity.this,art,null,image);
                    banner.setVisibility(View.VISIBLE);banner.setContentDescription("Live event: "+name);
                    banner.setOnClickListener(v->{
                        String[] titles=new String[active.size()];for(int i=0;i<titles.length;i++)titles[i]=(String)active.get(i).get("title");
                        new AlertDialog.Builder(KingParityHubActivity.this).setTitle("Current events").setItems(titles,(d,i)->{
                            Map<?,?> selected=active.get(i);long current=System.currentTimeMillis();
                            if(current>=((Timestamp)selected.get("endsAt")).toDate().getTime()){toast("Event ended");return;}
                            String detail=selected.get("description") instanceof String?(String)selected.get("description"):"";
                            new AlertDialog.Builder(KingParityHubActivity.this).setTitle(titles[i]).setMessage(detail.isEmpty()?"Event is currently active.":detail).setPositiveButton("Close",null).show();
                        }).setNegativeButton("Close",null).show();
                    });
                    homeRefreshHandler.postDelayed(this,5000);
                }
            };
            rotate.run();
        }).addOnFailureListener(error->{if(banner.getParent()==rows)banner.setVisibility(View.GONE);});
    }

    private GradientDrawable homeGoldCard(int radius){
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffff8dc,0xffffd77d});
        d.setCornerRadius(dp(radius));d.setStroke(dp(1),0xffe7b84e);return d;
    }

    private TextView homeAction(String label,Runnable callback){
        TextView t=tv(label,KingNav.ACTION_TEXT_SP,INK,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(6),dp(4),dp(6),dp(4));
        t.setMinHeight(dp(KingNav.ACTION_HEIGHT_DP));t.setBackground(homeGoldCard(12));
        t.setOnClickListener(v->KingSafe.run(this,"home-action:"+label,callback));return t;
    }

    private void openSavedHomeRooms(){
        if(!cloud())return;
        startActivity(new Intent(this,KingSavedRooms9990Activity.class));
    }

    private void listenHomeFavorites(String uid){
        stopHomeFavorites();
        if(db==null||uid.isEmpty())return;
        updateHomeFavorites(KingSavedRoomsCloud9990.local(this,uid));
        final int generation=homeFavoritesGeneration;
        homeFavoritesListener=db.collection("users").document(uid).addSnapshotListener(MetadataChanges.INCLUDE,(profile,error)->{
            if(generation!=homeFavoritesGeneration||!homeForeground||isFinishing()||isDestroyed()
                ||!KingSavedRoomsCloud9990.account(uid)||error!=null||profile==null
                ||profile.getMetadata().hasPendingWrites()||profile.getMetadata().isFromCache())return;
            if(profile.contains(KingSavedRoomsPolicy9990.FIELD)){
                Object raw=profile.get(KingSavedRoomsPolicy9990.FIELD);
                KingSavedRoomsCloud9990.cache(this,uid,raw);
                updateHomeFavorites(raw);
            }
        });
    }

    private void stopHomeFavorites(){
        ++homeFavoritesGeneration;
        if(homeFavoritesListener!=null){homeFavoritesListener.remove();homeFavoritesListener=null;}
        homeFavorites.clear();
        homeFavoriteChanges.clear();
        homeFavoriteButtons.clear();
    }

    private void updateHomeFavorites(Object raw){
        homeFavorites.clear();
        for(KingSavedRoomsPolicy9990.Room room:KingSavedRoomsPolicy9990.rows(raw,true))homeFavorites.add(room.id);
        homeFavoriteButtons.forEach(this::renderHomeFavoriteButton);
    }

    private void renderHomeFavoriteButton(String room,TextView star){
        boolean saved=homeFavorites.contains(room),pending=homeFavoriteChanges.contains(room);
        star.setText(saved?"★":"☆");
        star.setSelected(saved);
        star.setEnabled(!pending);
        star.setAlpha(pending?.55f:1f);
        star.setContentDescription(saved?"Remove from Favorites":"Save to Favorites");
    }

    private void setHomeFavorite(String room,String name){
        if(!cloud()||!homeForeground||!"home".equals(route)||!homeFavoriteChanges.add(room))return;
        final String uid=me.getUid();
        final int generation=homeFavoritesGeneration;
        final boolean save=!homeFavorites.contains(room);
        TextView current=homeFavoriteButtons.get(room);
        if(current!=null)renderHomeFavoriteButton(room,current);
        KingSavedRoomsCloud9990.setFavorite(this,db,uid,room,name,save,error->{
            if(generation!=homeFavoritesGeneration||!homeForeground||!KingSavedRoomsCloud9990.account(uid))return;
            homeFavoriteChanges.remove(room);
            TextView visible=homeFavoriteButtons.get(room);
            if(visible!=null)renderHomeFavoriteButton(room,visible);
            if(error!=null)toast("Could not update Favorites. Check connection and available favorite slots.");
        });
    }

    private void addHomeWelcomeBanner(){
        LinearLayout banner=new LinearLayout(this);banner.setGravity(Gravity.CENTER_VERTICAL);banner.setPadding(dp(14),dp(12),dp(14),dp(12));
        banner.setBackground(homeGoldCard(18));
        ImageView crown=new ImageView(this);
        crown.setImageResource(R.drawable.king_logo_royal10021);
        crown.setScaleType(ImageView.ScaleType.FIT_CENTER);
        banner.addView(crown,new LinearLayout.LayoutParams(dp(62),dp(58)));
        LinearLayout copy=new LinearLayout(this);copy.setOrientation(LinearLayout.VERTICAL);
        TextView headline=tv("Find a Party",19,INK,true);headline.setPadding(dp(12),0,0,0);
        TextView subtitle=tv("Browse Parties  ›",14,INK,false);subtitle.setPadding(dp(12),dp(4),0,0);
        copy.addView(headline);copy.addView(subtitle);banner.addView(copy,new LinearLayout.LayoutParams(0,-2,1));
        banner.setOnClickListener(v->openPartyLobby());
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(10));body.addView(banner,p);
    }

    private void openPartyLobby(){
        homeRoomSearch="";homeRoomCategory="Hot";homeUnorderedRooms=false;homeRoomCursor=null;homeRoomPrevious.clear();show("home");
        focusHomeRoomResults();
    }

    private void focusHomeRoomResults(){
        final LinearLayout results=activeHomeRoomRows;
        if(results==null)return;
        results.post(()->{
            if(results==activeHomeRoomRows&&"home".equals(route))
                results.requestRectangleOnScreen(new android.graphics.Rect(0,0,results.getWidth(),dp(100)));
        });
    }

    private void chooseRoomForFeature(String feature){
        if(!cloud())return;
        PartyActivity active=PartyActivity.activeMinimizedParty(this);
        if(active!=null){
            launchParty(new Intent(this,PartyActivity.class)
                .putExtra("directRoomId",active.minimizedRoomId())
                .putExtra("requestedPanel","parity-"+feature));
            return;
        }
        homePartyFeature=feature;
        openPartyLobby();
    }

    private void openPartyCreate(){
        if(!cloud())return;
        Intent room=new Intent(this,PartyActivity.class).putExtra("openCreateRoom",true);
        launchParty(room);
    }
    private void launchParty(Intent room){
        if(openingParty||!homeForeground||isFinishing()||isDestroyed())return;
        openingParty=true;
        ++homeJoinRequest;
        if(!homePartyFeature.isEmpty()&&!room.hasExtra("requestedPanel"))
            room.putExtra("requestedPanel","parity-"+homePartyFeature);
        KingNav.openParty(this,room);
    }

    private void showHomeRoomSearch(){
        EditText query=new EditText(this);query.setSingleLine(true);query.setText(homeRoomSearch);query.setHint("KING ID, room name, room ID or code");
        new AlertDialog.Builder(this).setTitle("Search KING Plus").setView(query)
            .setNegativeButton("Cancel",null)
            .setNeutralButton("People / ID",(d,w)->startActivity(new Intent(this,SocialActivity.class).putExtra("initialSearch283",query.getText().toString().trim())))
            .setPositiveButton("Rooms",(d,w)->{
                String q=query.getText().toString().trim();
                String invite=KingRoomInvite959.parse(q);
                if(!invite.isEmpty())q=invite;
                homeRoomSearch=q;homeRoomCategory="Hot";homeUnorderedRooms=false;homeRoomCursor=null;homeRoomPrevious.clear();show("home");
                if(!q.isEmpty())focusHomeRoomResults();
            }).show();
    }

    private void showHomeJoin(){
        EditText input=new EditText(this);input.setSingleLine(true);input.setHint("6-digit code, full Room ID or invitation");
        new AlertDialog.Builder(this).setTitle("Join live room").setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Join",(d,w)->{
                String q=input.getText().toString().trim();
                if(KingIdentity964.joinCode(q)){joinHomeCode(q);return;}
                String id=KingRoomInvite959.parse(q);
                if(id.isEmpty()){toast("Enter a valid Room ID or invite");return;}
                openHomeRoom(id);
            }).show();
    }

    private void openHomeRoom(String invite){
        if(!cloud()||!homeForeground||isFinishing()||isDestroyed())return;
        Intent i=new Intent(this,PartyActivity.class);i.putExtra("directRoomId",invite);launchParty(i);
    }

    private void joinHomeCode(String code){
        if(!cloud())return;
        final String uid=me.getUid();
        final int generation=routeGeneration,joinRequest=++homeJoinRequest;
        Query rooms=db.collection("live_rooms").whereEqualTo("joinCode",code);
        rooms.whereEqualTo("closed",false).limit(10).get(Source.SERVER).addOnCompleteListener(live->{
            if(!currentHomeJoin(uid,generation,joinRequest))return;
            if(live.isSuccessful()&&!live.getResult().isEmpty()){
                chooseHomeCodeRoom(code,uid,generation,joinRequest,live.getResult().getDocuments());
                return;
            }
            // Older rooms may lack the closed field or an existing project may need the newer query index.
            rooms.limit(30).get(Source.SERVER).addOnSuccessListener(result->
                chooseHomeCodeRoom(code,uid,generation,joinRequest,result.getDocuments()))
                .addOnFailureListener(error->{if(currentHomeJoin(uid,generation,joinRequest))toast("Room lookup failed. Check connection.");});
        });
    }

    private boolean currentHomeJoin(String uid,int generation,int joinRequest){
        if(!homeForeground||isFinishing()||isDestroyed()||generation!=routeGeneration
            ||joinRequest!=homeJoinRequest||!"home".equals(route))return false;
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return current!=null&&uid.equals(current.getUid());
    }

    private void chooseHomeCodeRoom(String code,String uid,int generation,int joinRequest,List<DocumentSnapshot> records){
        if(!currentHomeJoin(uid,generation,joinRequest))return;
        List<DocumentSnapshot> matches=new ArrayList<>();
        for(DocumentSnapshot room:records){
            if(code.equals(room.getString("joinCode"))&&!Boolean.TRUE.equals(room.get("closed")))matches.add(room);
        }
        if(matches.isEmpty()){toast("No active room matches this code. Try the Host's full invite link.");return;}
        if(matches.size()==1){openHomeRoom(matches.get(0).getId());return;}
        String[] labels=new String[matches.size()];
        for(int i=0;i<labels.length;i++){
            DocumentSnapshot room=matches.get(i);String id=room.getId();
            labels[i]=roomText(room,"name","Live room")+" • "+roomText(room,"ownerName","Host")
                +" • "+id.substring(0,Math.min(id.length(),8));
        }
        new AlertDialog.Builder(this).setTitle("Choose matching room").setItems(labels,(d,which)->{
            if(currentHomeJoin(uid,generation,joinRequest))openHomeRoom(matches.get(which).getId());
        }).setNegativeButton("Cancel",null).show();
    }

    private boolean matchesHomeRoom(DocumentSnapshot doc){
        if(!Boolean.FALSE.equals(doc.get("closed"))
            ||getSharedPreferences("king_party",MODE_PRIVATE)
                .getStringSet("blocked_rooms",java.util.Collections.emptySet()).contains(doc.getId()))return false;
        String q=homeRoomSearch.toLowerCase(Locale.US);
        if(KingIdentity964.joinCode(q))return q.equals(doc.get("joinCode"));
        return q.isEmpty()||(roomText(doc,"name","")+" "+roomText(doc,"ownerName","")+" "+roomText(doc,"category","")+" "+doc.getId()).toLowerCase(Locale.US).contains(q);
    }

    private boolean canShowHomeRooms(LinearLayout rows,int request,String uid){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return homeForeground&&!isFinishing()&&!isDestroyed()&&"home".equals(route)
            && rows==activeHomeRoomRows&&rows.getParent()==body&&request==homeRoomRequest
            && current!=null&&uid.equals(current.getUid());
    }

    private void loadHomeLiveRooms(LinearLayout roomRows){
        if(!homeForeground||roomRows!=activeHomeRoomRows||!"home".equals(route))return;
        stopHomeRoomListener();
        int request=++homeRoomRequest;
        // Recheck expiring presence even if no room document changes. Limit background reads.
        homeRefreshHandler.postDelayed(homeRefresh,45000L);
        homeFavoriteButtons.clear();
        roomRows.removeAllViews();
        FirebaseUser signedIn=db==null?null:FirebaseAuth.getInstance().getCurrentUser();
        if(signedIn==null){
            roomRows.addView(action("Sign in to discover live rooms",()->{
                Intent intent=new Intent(this,MainActivity.class);
                intent.putExtra("forceLogin",true);
                startActivity(intent);
            }),new LinearLayout.LayoutParams(-1,dp(56)));
            return;
        }
        String uid=signedIn.getUid();
        roomRows.addView(tv("Loading live rooms…",13,MUTED,false));
        if(homeRoomSearch.isEmpty()&&"Popular".equals(homeRoomCategory)){
            loadPopularHomeRooms(roomRows,request,uid);
            return;
        }
        if(!homeRoomSearch.isEmpty()){
            if(KingIdentity964.joinCode(homeRoomSearch)){
                searchHomeRoomCode(roomRows,request,uid,homeRoomSearch);
                return;
            }
            String directId=KingRoomInvite959.parse(homeRoomSearch);
            if(!directId.isEmpty()&&homeRoomCursor==null){
                db.collection("live_rooms").document(directId).get(Source.SERVER).addOnCompleteListener(task->{
                    if(!canShowHomeRooms(roomRows,request,uid))return;
                    DocumentSnapshot room=task.isSuccessful()?task.getResult():null;
                    if(room!=null&&room.exists()&&matchesHomeRoom(room)){
                        verifyHomeRooms(roomRows,java.util.Collections.singletonList(room),request,uid,()->addHomeRoyalBanner(roomRows));
                    }else searchHomeRooms(roomRows,request,uid,null,new ArrayList<>(),3);
                });
            }else searchHomeRooms(roomRows,request,uid,homeRoomCursor,new ArrayList<>(),3);
            return;
        }
        Query query=db.collection("live_rooms").whereEqualTo("closed",false);
        List<String> aliases=homeRoomSearch.isEmpty()?KingPagePolicy10067.categories(homeRoomCategory):new ArrayList<>();
        if(!aliases.isEmpty())query=query.whereIn("category",aliases);
        if(homeRoomSearch.isEmpty()&&!homeUnorderedRooms)query=query.orderBy("createdAt",Query.Direction.DESCENDING);
        if(homeRoomCursor!=null)query=query.startAfter(homeRoomCursor);
        // Creation time and live activity are independent. Merge recent hosting sessions
        // with legacy rooms, leaving the original cursor tied to its own query.
        if(homeRoomCursor==null&&homeRoomSearch.isEmpty()){
            Timestamp since345=new Timestamp(new Date(System.currentTimeMillis()-90_000L));
            homeActivity345=db.collection("live_rooms")
                .whereGreaterThan("hostActiveAt345",since345)
                .orderBy("hostActiveAt345",Query.Direction.DESCENDING).limit(60)
                .addSnapshotListener(MetadataChanges.INCLUDE,(recent,problem)->{
                    if(!canShowHomeRooms(roomRows,request,uid))return;
                    if(problem!=null||recent==null||recent.getMetadata().isFromCache()
                        ||recent.getMetadata().hasPendingWrites())return;
                    liveCandidates345.clear();
                    for(DocumentSnapshot d:recent.getDocuments()){
                        if(!aliases.isEmpty()&&!aliases.contains(roomText(d,"category","")))continue;
                        if(matchesHomeRoom(d))liveCandidates345.put(d.getId(),d);
                    }
                    if(homePage345!=null)renderActiveHomeRoomSnapshot(roomRows,homePage345,request,uid);
                });
        }
        homeRoomsListener=query.limit(HOME_ROOM_PAGE_SIZE).addSnapshotListener(MetadataChanges.INCLUDE,(snapshot,error)->{
            if(!canShowHomeRooms(roomRows,request,uid))return;
            if(error!=null){
                ++homeSnapshotGeneration;
                // Retry with a stable document-order query if a composite index is unavailable.
                // Reset the cursor because it belongs to the previous query order.
                if(error.getCode()==FirebaseFirestoreException.Code.FAILED_PRECONDITION&&!homeUnorderedRooms&&homeRoomSearch.isEmpty()){
                    homeUnorderedRooms=true;homeRoomCursor=null;homeRoomPrevious.clear();
                    loadHomeLiveRooms(roomRows);return;
                }
                roomRows.removeAllViews();
                roomRows.addView(tv("Live rooms unavailable. Check connection and retry.",14,MUTED,false));
                roomRows.addView(homeAction("Retry live rooms",()->loadHomeLiveRooms(roomRows)),new LinearLayout.LayoutParams(-1,dp(KingNav.ACTION_HEIGHT_DP)));
                return;
            }
            if(snapshot==null)return;
            boolean cached=snapshot.getMetadata().isFromCache();
            if(cached){
                homePage345=null;
                ++homeSnapshotGeneration;
                // Cache can contain rooms whose host has already gone offline. Never
                // present cached documents as live, even briefly before the server reply.
                homeFavoriteButtons.clear();roomRows.removeAllViews();
                roomRows.addView(tv(KingNetwork.online(this)
                    ?"Checking current room activity…":"Offline • connect to see live rooms",13,MUTED,false));
                return;
            }
            homePage345=snapshot;
            renderActiveHomeRoomSnapshot(roomRows,snapshot,request,uid);
        });
    }

    private void renderActiveHomeRoomSnapshot(LinearLayout roomRows,QuerySnapshot snapshot,int request,String uid){
        Map<String,DocumentSnapshot> merged=new LinkedHashMap<>(liveCandidates345);
        for(DocumentSnapshot d:snapshot.getDocuments())merged.put(d.getId(),d);
        verifyHomeRooms(roomRows,new ArrayList<>(merged.values()),request,uid,()->addHomeRoomPaging(roomRows,snapshot));
    }

    // All Home and search results must have a recent SERVER-confirmed member.
    private void verifyHomeRooms(LinearLayout rows,List<DocumentSnapshot> documents,int request,String uid,Runnable after){
        final int generation=++homeSnapshotGeneration;
        Map<DocumentSnapshot,Task<AggregateQuerySnapshot>> activeChecks=new LinkedHashMap<>();
        Timestamp cutoff=new Timestamp(new Date(System.currentTimeMillis()-90_000L));
        for(DocumentSnapshot room:documents)if(matchesHomeRoom(room)){
            activeChecks.put(room,room.getReference().collection("members")
                .whereGreaterThan("lastSeenAt",cutoff).count().get(AggregateSource.SERVER));
        }
        Tasks.whenAllComplete(activeChecks.values()).addOnCompleteListener(done->{
            if(generation!=homeSnapshotGeneration||!canShowHomeRooms(rows,request,uid))return;
            homeFavoriteButtons.clear();rows.removeAllViews();
            int shown=0,failed=0;
            for(Map.Entry<DocumentSnapshot,Task<AggregateQuerySnapshot>> entry:activeChecks.entrySet()){
                Task<AggregateQuerySnapshot> result=entry.getValue();
                if(!result.isSuccessful()){failed++;continue;}
                long active=result.getResult().getCount();
                if(active>0){addHomeRoomCard(rows,entry.getKey(),active+" active");shown++;}
            }
            if(shown==0)rows.addView(tv(failed>0?"Live activity unavailable. Retry to check.":"No live rooms match these results.",13,MUTED,false));
            if(failed>0)rows.addView(homeAction("Retry live rooms",()->loadHomeLiveRooms(rows)));
            after.run();
        });
    }

    private void addHomeRoomPaging(LinearLayout roomRows,QuerySnapshot snapshot){
        addHomeRoyalBanner(roomRows);
        LinearLayout pageControls=new LinearLayout(this);pageControls.setGravity(Gravity.CENTER);
        if(!homeRoomPrevious.isEmpty())pageControls.addView(action("‹ Previous",()->{
            homeRoomCursor=homeRoomPrevious.remove(homeRoomPrevious.size()-1);loadHomeLiveRooms(roomRows);
        }),new LinearLayout.LayoutParams(0,dp(44),1));
        if(snapshot.size()==HOME_ROOM_PAGE_SIZE){
            TextView next=action("More rooms ›",()->{
                if(snapshot.getDocuments().isEmpty())return;
                homeRoomPrevious.add(homeRoomCursor);homeRoomCursor=snapshot.getDocuments().get(snapshot.size()-1);
                loadHomeLiveRooms(roomRows);
            });
            LinearLayout.LayoutParams nextParams=new LinearLayout.LayoutParams(0,dp(44),1);
            nextParams.setMargins(dp(8),0,0,0);pageControls.addView(next,nextParams);
        }
        if(pageControls.getChildCount()>0)roomRows.addView(pageControls,new LinearLayout.LayoutParams(-1,dp(48)));
        roomRows.addView(action("All live rooms",this::openPartyLobby),new LinearLayout.LayoutParams(-1,dp(48)));
    }

    private void searchHomeRoomCode(LinearLayout rows,int request,String uid,String code){
        db.collection("live_rooms").whereEqualTo("joinCode",code).limit(30).get(Source.SERVER)
            .addOnSuccessListener(rooms->{
                if(!canShowHomeRooms(rows,request,uid))return;
                rows.removeAllViews();
                verifyHomeRooms(rows,rooms.getDocuments(),request,uid,()->addHomeRoyalBanner(rows));
            }).addOnFailureListener(error->{
                if(!canShowHomeRooms(rows,request,uid))return;
                rows.removeAllViews();
                rows.addView(homeAction("Search unavailable. Tap to retry.",()->loadHomeLiveRooms(rows)));
            });
    }

    private void searchHomeRooms(LinearLayout rows,int request,String uid,DocumentSnapshot cursor,
                                 List<DocumentSnapshot> found,int pagesRemaining){
        Query query=db.collection("live_rooms").whereEqualTo("closed",false);
        if(cursor!=null)query=query.startAfter(cursor);
        final int scanLimit=40;
        query.limit(scanLimit).get(Source.SERVER).addOnSuccessListener(result->{
            if(!canShowHomeRooms(rows,request,uid))return;
            List<DocumentSnapshot> scanned=result.getDocuments();
            DocumentSnapshot last=cursor;
            int examined=0;
            for(DocumentSnapshot room:scanned){
                last=room;
                examined++;
                if(matchesHomeRoom(room))found.add(room);
                if(found.size()==HOME_ROOM_PAGE_SIZE)break;
            }
            boolean more=examined<scanned.size()||scanned.size()==scanLimit;
            if(more&&pagesRemaining>1&&found.size()<HOME_ROOM_PAGE_SIZE){
                searchHomeRooms(rows,request,uid,last,found,pagesRemaining-1);
                return;
            }
            final DocumentSnapshot nextCursor=last;
            verifyHomeRooms(rows,found,request,uid,()->{
            LinearLayout buttons=new LinearLayout(this);
            if(!homeRoomPrevious.isEmpty()){
                buttons.addView(homeAction("‹ Previous",()->{
                    homeRoomCursor=homeRoomPrevious.remove(homeRoomPrevious.size()-1);
                    loadHomeLiveRooms(rows);
                }),new LinearLayout.LayoutParams(0,dp(48),1));
            }
            if(more&&nextCursor!=null){
                DocumentSnapshot next=nextCursor;
                buttons.addView(homeAction("Continue search ›",()->{
                    homeRoomPrevious.add(homeRoomCursor);homeRoomCursor=next;loadHomeLiveRooms(rows);
                }),new LinearLayout.LayoutParams(0,dp(48),1));
            }
            if(buttons.getChildCount()>0)rows.addView(buttons,new LinearLayout.LayoutParams(-1,dp(52)));
            addHomeRoyalBanner(rows);
            });
        }).addOnFailureListener(error->{
            if(!canShowHomeRooms(rows,request,uid))return;
            rows.removeAllViews();
            rows.addView(homeAction("Search unavailable. Tap to retry.",()->loadHomeLiveRooms(rows)));
        });
    }

    private void stopHomeRoomListener(){
        homeRefreshHandler.removeCallbacksAndMessages(null);
        if(homeActivity345!=null){homeActivity345.remove();homeActivity345=null;}
        liveCandidates345.clear();homePage345=null;
        ++homeSnapshotGeneration;
        if(homeRoomsListener!=null){
            homeRoomsListener.remove();
            homeRoomsListener=null;
        }
    }

    private Task<QuerySnapshot> readRecentRooms(Query filter,int limit,Source source){
        return filter.orderBy("createdAt",Query.Direction.DESCENDING).limit(limit).get(source)
            .continueWithTask(read->{
                Exception error=read.getException();
                if(error instanceof FirebaseFirestoreException
                    &&((FirebaseFirestoreException)error).getCode()==FirebaseFirestoreException.Code.FAILED_PRECONDITION)
                    return filter.limit(limit).get(source);
                return read;
            });
    }

    private void loadPopularHomeRooms(LinearLayout rows,int request,String uid){
        Query recentQuery=db.collection("live_rooms").whereEqualTo("closed",false);
        if(homeRoomCursor!=null)recentQuery=recentQuery.startAfter(homeRoomCursor);
        readRecentRooms(recentQuery,24,Source.SERVER)
            .addOnSuccessListener(snapshot->{
                if(!canShowHomeRooms(rows,request,uid))return;
                Map<DocumentSnapshot,Task<AggregateQuerySnapshot>> counts=new LinkedHashMap<>();
                Timestamp cutoff=new Timestamp(new Date(System.currentTimeMillis()-60_000L));
                for(DocumentSnapshot room:snapshot.getDocuments()){
                    String mode=roomText(room,"entranceMode","legacy");
                    if(!matchesHomeRoom(room)||Boolean.TRUE.equals(room.get("isPrivate"))||Boolean.TRUE.equals(room.get("hasPassword"))
                        ||(!"legacy".equals(mode)&&!"free".equals(mode)))continue;
                    counts.put(room,room.getReference().collection("members")
                        .whereGreaterThan("lastSeenAt",cutoff).count().get(AggregateSource.SERVER));
                }
                Tasks.whenAllComplete(counts.values()).addOnSuccessListener(ignored->{
                    if(!canShowHomeRooms(rows,request,uid))return;
                    List<DocumentSnapshot> ranked=new ArrayList<>();
                    Map<DocumentSnapshot,Long> recent=new HashMap<>();
                    for(Map.Entry<DocumentSnapshot,Task<AggregateQuerySnapshot>> entry:counts.entrySet()){
                        Task<AggregateQuerySnapshot> count=entry.getValue();
                        if(count.isSuccessful()){
                            long active=count.getResult().getCount();
                            if(active>0)ranked.add(entry.getKey());
                            recent.put(entry.getKey(),active);
                        }
                    }
                    if(!counts.isEmpty()&&recent.isEmpty()){
                        showPopularError(rows);return;
                    }
                    rows.removeAllViews();
                    rows.addView(tv("Activity in up to 24 open rooms · last 60 seconds",12,MUTED,false));
                    if(recent.size()<counts.size())rows.addView(tv("Some activity counts were unavailable.",12,MUTED,false));
                    ranked.sort((a,b)->Long.compare(recent.get(b),recent.get(a)));
                    for(DocumentSnapshot room:ranked.subList(0,Math.min(8,ranked.size())))
                        addHomeRoomCard(rows,room,recent.get(room)+" active");
                    if(ranked.isEmpty())rows.addView(tv("No active public rooms in these results.",13,MUTED,false));
                    LinearLayout pageControls=new LinearLayout(this);
                    pageControls.setGravity(Gravity.CENTER);
                    if(!homeRoomPrevious.isEmpty()){
                        pageControls.addView(action("‹ Previous",()->{
                            homeRoomCursor=homeRoomPrevious.remove(homeRoomPrevious.size()-1);
                            loadHomeLiveRooms(rows);
                        }),new LinearLayout.LayoutParams(0,dp(44),1));
                    }
                    if(snapshot.size()==24){
                        TextView next=action("More rooms ›",()->{
                            if(snapshot.isEmpty())return;
                            homeRoomPrevious.add(homeRoomCursor);
                            homeRoomCursor=snapshot.getDocuments().get(snapshot.size()-1);
                            loadHomeLiveRooms(rows);
                        });
                        LinearLayout.LayoutParams nextParams=new LinearLayout.LayoutParams(0,dp(44),1);
                        nextParams.setMargins(dp(8),0,0,0);
                        pageControls.addView(next,nextParams);
                    }
                    if(pageControls.getChildCount()>0)rows.addView(pageControls,
                        new LinearLayout.LayoutParams(-1,dp(48)));
                    addHomeRoyalBanner(rows);
                    rows.addView(action("All live rooms",this::openPartyLobby),
                        new LinearLayout.LayoutParams(-1,dp(48)));
                });
            })
            .addOnFailureListener(error->{
                if(canShowHomeRooms(rows,request,uid))showPopularError(rows);
            });
    }

    private void showPopularError(LinearLayout rows){
        rows.removeAllViews();
        rows.addView(action("Could not load Popular rooms. Tap to retry.",
            ()->loadHomeLiveRooms(rows)),new LinearLayout.LayoutParams(-1,-2));
    }

    private String roomText(DocumentSnapshot room,String field,String fallback){
        Object value=room.get(field);
        return value instanceof String?safe((String)value,fallback):fallback;
    }

    private void addHomeRoomCard(LinearLayout rows,DocumentSnapshot doc){
        addHomeRoomCard(rows,doc,"");
    }

    private void addHomeRoomCard(LinearLayout rows,DocumentSnapshot doc,String activity){
        if(!matchesHomeRoom(doc))return;
        String name=roomText(doc,"name","Live Party");
        String host=roomText(doc,"ownerName","KING Host");
        String category=roomText(doc,"category","Hot");
        String entrance=roomText(doc,"entranceMode","legacy");
        boolean locked=Boolean.TRUE.equals(doc.get("isPrivate"))||Boolean.TRUE.equals(doc.get("hasPassword"))
            ||(!"legacy".equals(entrance)&&!"free".equals(entrance));
        LinearLayout item=new LinearLayout(this);item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(2),dp(2),dp(2),dp(4));
        int[][] palettes={{0xffffead7,0xffffd17c},{0xffe7e0ff,0xffc5b2ff},{0xffd7f4e9,0xff9ce1cf},{0xffffdce9,0xffffb6cd}};
        int[] palette=palettes[KingPagePolicy10067.palette(doc.getId(),palettes.length)];
        GradientDrawable tile=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xffffffff,0xfffdfaff});
        KingRoomFrame border=KingRoomFrame.from(doc.get("roomFrame"));
        tile.setCornerRadius(dp(12));tile.setStroke(dp(border==KingRoomFrame.NONE?1:2),border.edge);item.setBackground(tile);item.setElevation(dp(2));

        FrameLayout thumbnail=new FrameLayout(this);
        thumbnail.setBackground(bg(palette[1],12));thumbnail.setClipToOutline(true);
        ImageView image=new ImageView(this);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.addView(image,new FrameLayout.LayoutParams(-1,-1));
        TextView fallback=tv("🎤",34,INK,true);fallback.setGravity(Gravity.CENTER);
        thumbnail.addView(fallback,new FrameLayout.LayoutParams(-1,-1));
        TextView type=tv(category,12,Color.WHITE,true);type.setPadding(dp(8),dp(4),dp(8),dp(4));
        type.setSingleLine(true);type.setEllipsize(TextUtils.TruncateAt.END);type.setBackground(bg("Music".equalsIgnoreCase(category)?0xffd93692:"Game".equalsIgnoreCase(category)?0xffae7915:0xff7734b5,10));
        FrameLayout.LayoutParams badge=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.START);badge.setMargins(dp(5),0,dp(5),dp(6));thumbnail.addView(type,badge);
        TextView favorite=tv("☆",23,0xff795015,true);
        favorite.setGravity(Gravity.CENTER);
        favorite.setBackground(bg(0xfffdf0c5,14));
        if(!activity.isEmpty()){
            TextView count=tv(activity,11,Color.WHITE,true);count.setPadding(dp(6),dp(3),dp(6),dp(3));count.setBackground(bg(0xbb251c38,12));
            FrameLayout.LayoutParams countLp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.END);countLp.setMargins(0,dp(5),dp(5),0);thumbnail.addView(count,countLp);
        }
        type.setMaxWidth(Math.max(dp(60),getResources().getDisplayMetrics().widthPixels/2-dp(28)));
        String roomKey=doc.getId();
        homeFavoriteButtons.put(roomKey,favorite);
        renderHomeFavoriteButton(roomKey,favorite);
        favorite.setOnClickListener(v->setHomeFavorite(roomKey,name));
        item.addView(thumbnail,new LinearLayout.LayoutParams(-1,dp(Math.max(110,Math.min(166,(getResources().getConfiguration().screenWidthDp-22)/3)))));

        TextView label=tv(name,15,INK,true);label.setPadding(dp(2),dp(6),dp(2),0);label.setSingleLine(true);label.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout titleRow=new LinearLayout(this);titleRow.setGravity(Gravity.CENTER_VERTICAL);
        String ownerPortrait=roomText(doc,"ownerPhoto","");
        if(!ownerPortrait.isEmpty()){
            FrameLayout avatar=new FrameLayout(this);avatar.setBackground(bg(0xffe6d6fa,20));avatar.setClipToOutline(true);
            ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            TextView initial=tv("♛",14,INK,true);initial.setGravity(Gravity.CENTER);initial.setPadding(0,0,0,0);
            avatar.addView(initial,new FrameLayout.LayoutParams(-1,-1));avatar.addView(photo,new FrameLayout.LayoutParams(-1,-1));
            LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(27),dp(27));ap.setMargins(dp(3),0,dp(3),0);titleRow.addView(avatar,ap);
            KingWear316.watch(avatar,roomText(doc,"ownerUid",""),photo);
            KingProfileImages10068.load(this,photo,initial,ownerPortrait);
        }
        titleRow.addView(label,new LinearLayout.LayoutParams(0,-2,1));favorite.setPadding(0,0,0,0);favorite.setTextSize(19);titleRow.addView(favorite,new LinearLayout.LayoutParams(dp(42),dp(44)));item.addView(titleRow);
        TextView meta=tv(host,13,INK,false);meta.setPadding(dp(2),dp(2),dp(2),dp(4));meta.setSingleLine(true);meta.setEllipsize(TextUtils.TruncateAt.END);
        item.addView(meta,new LinearLayout.LayoutParams(-1,-2));
        TextView entry=tv(locked?"🔒 Restricted":activity.isEmpty()?"Join room":activity+" · Join",13,INK,true);
        entry.setSingleLine(true);entry.setEllipsize(TextUtils.TruncateAt.END);entry.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);entry.setTextSize(11);entry.setTextColor(MUTED);entry.setPadding(dp(4),dp(2),dp(4),dp(3));
        item.addView(entry,new LinearLayout.LayoutParams(-1,-2));
        
        item.setContentDescription("Join "+name+", "+category+", hosted by "+host+(locked?", restricted room":""));
        item.setOnClickListener(v->openHomeRoom(doc.getId()));

        // Always reserve two equal columns, including when the last page has an odd number of rooms.
        LinearLayout row=null;
        View last=rows.getChildCount()==0?null:rows.getChildAt(rows.getChildCount()-1);
        if(last instanceof LinearLayout&&HOME_GRID_ROW.equals(last.getTag())){
            LinearLayout candidate=(LinearLayout)last;
            if(candidate.getChildCount()==2&&"empty".equals(candidate.getChildAt(1).getTag())){row=candidate;row.removeViewAt(1);}
        }
        boolean first=row==null;
        if(first){
            int completed=0;for(int j=0;j<rows.getChildCount();j++)if(HOME_GRID_ROW.equals(rows.getChildAt(j).getTag()))completed++;
            if(completed==2)addHomeRoyalBanner(rows);
            row=new LinearLayout(this);row.setTag(HOME_GRID_ROW);row.setGravity(Gravity.TOP);
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.setMargins(0,dp(4),0,dp(4));rows.addView(row,rp);
        }
        LinearLayout.LayoutParams cell=new LinearLayout.LayoutParams(0,-2,1);cell.setMargins(dp(3),0,dp(3),0);row.addView(item,cell);
        if(first){View empty=new View(this);empty.setTag("empty");LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(1),1);ep.setMargins(dp(3),0,dp(3),0);row.addView(empty,ep);}
        KingProfileImages10068.load(this,image,fallback,
            roomText(doc,"coverUrl",roomText(doc,"roomPhotoUrl",roomText(doc,"photoUrl",""))));
    }

    private boolean isCurrentRoute(int generation){
        return generation==routeGeneration&&!isFinishing()&&!isDestroyed();
    }

    private void ktv(){final int generation=routeGeneration;hero("🎤 KTV • "+roomName,roomId.isEmpty()?"Open from Party Room for synchronized queue":"Room-synchronized requests • host/co-host can put a song on stage");if(!roomId.isEmpty()){LinearLayout buttons=new LinearLayout(this);TextView add=action("＋ Request song",this::requestSong);buttons.addView(add,new LinearLayout.LayoutParams(0,dp(48),1));TextView refresh=action("↻ Refresh",()->show("ktv"));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(48),1);rp.setMargins(dp(8),0,0,0);buttons.addView(refresh,rp);body.addView(buttons);}
        if(!room())return;db.collection("live_rooms").document(roomId).get().addOnSuccessListener(d->{if(!isCurrentRoute(generation))return;String current=safe(d.getString("currentSong"),"No song on stage");TextView now=tv("🎙 NOW ON STAGE\n"+current,16,INK,true);now.setGravity(Gravity.CENTER);now.setBackground(KingRoyalTheme10021.card(this,16));body.addView(now,new LinearLayout.LayoutParams(-1,dp(78)));});
        body.addView(tv("Queue",16,INK,true));db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(100).get().addOnSuccessListener(q->{if(!isCurrentRoute(generation))return;int shown=0;for(DocumentSnapshot d:q.getDocuments()){if(!"ktv_request".equals(d.getString("type")))continue;String song=safe(d.getString("songName"),safe(d.getString("text"),"Song"));String who=safe(d.getString("actorName"),"User");TextView row=tv("🎵 "+song+"\n   requested by "+who,14,INK,true);row.setBackground(KingRoyalTheme10021.card(this,14));row.setOnClickListener(v->startSong(song));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(64));lp.setMargins(0,dp(4),0,dp(4));body.addView(row,lp);if(++shown>=25)break;}if(shown==0)body.addView(tv("No song requests yet.",13,MUTED,false));}).addOnFailureListener(e->{if(isCurrentRoute(generation))body.addView(tv("KTV queue unavailable",12,MUTED,false));});}
    private void requestSong(){if(!room())return;EditText e=new EditText(this);e.setHint("Song title");e.setSingleLine(true);new AlertDialog.Builder(this).setTitle("Request KTV song").setView(e).setPositiveButton("Request",(d,w)->{String s=e.getText().toString().trim();if(s.isEmpty())return;Map<String,Object>m=new HashMap<>();m.put("actorUid",me.getUid());m.put("actorName",name());m.put("type","ktv_request");m.put("songName",s);m.put("text",name()+" requested 🎵 "+s);m.put("createdAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).collection("events").add(m).addOnSuccessListener(v->{toast("Added to KTV queue");show("ktv");}).addOnFailureListener(x->toast("Request failed"));}).setNegativeButton("Cancel",null).show();}
    private void startSong(String song){if(!room())return;new AlertDialog.Builder(this).setTitle(song).setMessage("Host/co-host can put this song on the room stage.").setPositiveButton("Start on stage",(d,w)->{Map<String,Object>m=new HashMap<>();m.put("currentSong",song);m.put("updatedAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).update(m).addOnSuccessListener(v->{toast("KTV stage updated");show("ktv");}).addOnFailureListener(e->toast("Host/co-host permission required"));}).setNegativeButton("Close",null).show();}

    private void pk(){hero("⚔️ Audio PK • "+roomName,"Join Red or Blue. Gifts sent by team members increase the live PK score.");if(!room())return;LinearLayout join=new LinearLayout(this);TextView red=action("🔴 Join Red",()->joinPk("red"));red.setBackground(bg(0xffb93852,14));join.addView(red,new LinearLayout.LayoutParams(0,dp(50),1));TextView blue=action("🔵 Join Blue",()->joinPk("blue"));blue.setBackground(bg(0xff356ac3,14));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,dp(50),1);bp.setMargins(dp(8),0,0,0);join.addView(blue,bp);body.addView(join);TextView start=action("⚡ Start / reset PK round",this::startPk);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(48));sp.setMargins(0,dp(8),0,dp(10));body.addView(start,sp);loadPkScore();}
    private void joinPk(String team){if(!room())return;Map<String,Object>m=new HashMap<>();m.put("actorUid",me.getUid());m.put("actorName",name());m.put("type","pk_join");m.put("team",team);m.put("text",name()+" joined "+("red".equals(team)?"Red":"Blue")+" PK team");m.put("createdAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).collection("events").add(m).addOnSuccessListener(v->{toast("Joined "+team+" team");show("pk");}).addOnFailureListener(e->toast("Could not join PK"));}
    private void startPk(){if(!room())return;Map<String,Object>m=new HashMap<>();m.put("active",true);m.put("roundId",System.currentTimeMillis());m.put("actorUid",me.getUid());m.put("startedAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).collection("room_settings").document("pk").set(m).addOnSuccessListener(v->toast("PK round started")).addOnFailureListener(e->toast("Host/co-host permission required"));}
    private void loadPkScore(){
        final int generation=routeGeneration;
        com.google.firebase.firestore.DocumentReference room=db.collection("live_rooms").document(roomId);
        room.collection("room_settings").document("pk").get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(round->{
                if(!isCurrentRoute(generation))return;
                Object started=round.get("startedAt");
                if(!Boolean.TRUE.equals(round.get("active"))||!(started instanceof Timestamp)){
                    renderPkScore("No active PK round");
                    return;
                }
                room.collection("events").whereGreaterThanOrEqualTo("createdAt",started)
                    .orderBy("createdAt",Query.Direction.ASCENDING).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(events->{
                        if(!isCurrentRoute(generation))return;
                        Map<String,String> teams=new HashMap<>();
                        long red=0,blue=0;
                        for(DocumentSnapshot event:events.getDocuments()){
                            Object actor=event.get("actorUid");
                            if(!(actor instanceof String))continue;
                            if("pk_join".equals(event.get("type"))){
                                Object team=event.get("team");
                                if("red".equals(team)||"blue".equals(team))teams.put((String)actor,(String)team);
                            }else if("gift".equals(event.get("type"))&&event.get("giftValue") instanceof Number){
                                long value=Math.max(0,((Number)event.get("giftValue")).longValue());
                                if("red".equals(teams.get(actor)))red+=value;
                                else if("blue".equals(teams.get(actor)))blue+=value;
                            }
                        }
                        renderPkScore("Red "+red+" · Blue "+blue);
                    })
                    .addOnFailureListener(error->{if(isCurrentRoute(generation))renderPkScore("PK score unavailable");});
            })
            .addOnFailureListener(error->{if(isCurrentRoute(generation))renderPkScore("PK round unavailable");});
    }

    private void renderPkScore(String text){
        TextView score=tv(text,20,INK,true);
        score.setGravity(Gravity.CENTER);
        score.setBackground(bg(CARD2,18));
        body.addView(score,new LinearLayout.LayoutParams(-1,dp(84)));
        body.addView(action("Refresh score",()->show("pk")),new LinearLayout.LayoutParams(-1,dp(48)));
    }

    private void match(){final int generation=routeGeneration;hero("🎲 KING Match","Browse real public KING Plus profiles. Open a card to follow, message or send gifts.");card("🔎","Search KING profiles","Find by name or 6-digit KING ID",this::matchSearch910);if(!cloud())return;db.collection("public_profiles").limit(40).get().addOnSuccessListener(q->{if(!isCurrentRoute(generation))return;List<DocumentSnapshot>list=new ArrayList<>(q.getDocuments());Collections.shuffle(list);int n=0;for(DocumentSnapshot d:list){String uid=safe(d.getString("uid"),d.getId());if(me!=null&&uid.equals(me.getUid()))continue;String nm=safe(d.getString("displayName"),"KING User");Long lv=d.getLong("level"),vip=d.getLong("vipLevel");TextView row=tv("👤  "+nm+"   💎 VIP "+(vip==null?0:vip)+"\n     KING ID "+(KingPublicId9996.verified(d.getString("publicId"))==null?"Not issued":KingPublicId9996.verified(d.getString("publicId")))+" • Lv."+(lv==null?1:lv),14,INK,true);row.setBackground(KingRoyalTheme10021.card(this,16));row.setOnClickListener(v->openProfile(uid,nm));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(70));lp.setMargins(0,dp(5),0,dp(5));body.addView(row,lp);if(++n>=24)break;}if(n==0)body.addView(tv("No public profiles yet.",13,MUTED,false));}).addOnFailureListener(e->{if(isCurrentRoute(generation))body.addView(tv("Match list unavailable",13,MUTED,false));});}
    private void matchSearch910(){
        if(!cloud())return;final EditText e=new EditText(this);e.setHint("Name or KING ID");e.setSingleLine(true);new AlertDialog.Builder(this).setTitle("Find KING user").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Search",(d,w)->{String q=e.getText().toString().trim().toLowerCase(Locale.US);if(q.isEmpty())return;
        int generation=routeGeneration;
        Query profiles=db.collection("public_profiles");
        Query search=KingPublicId9996.verified(q)!=null
            ?profiles.whereEqualTo("publicId",q).limit(30):profiles.limit(100);
        search.get().addOnSuccessListener(snap->{if(!isCurrentRoute(generation))return;ArrayList<String>labels=new ArrayList<>();ArrayList<DocumentSnapshot>docs=new ArrayList<>();for(DocumentSnapshot p:snap.getDocuments()){String uid=safe(p.getString("uid"),p.getId()),nm=safe(p.getString("displayName"),"KING User"),id=(KingPublicId9996.verified(p.getString("publicId"))==null?"Not issued":KingPublicId9996.verified(p.getString("publicId")));if(nm.toLowerCase(Locale.US).contains(q)||id.equalsIgnoreCase(q)){docs.add(p);labels.add(nm+" • KING ID "+id);if(docs.size()>=30)break;}}if(docs.isEmpty()){toast("No matching KING profile");return;}new AlertDialog.Builder(this).setTitle("Matches").setItems(labels.toArray(new String[0]),(x,i)->openProfile(safe(docs.get(i).getString("uid"),docs.get(i).getId()),safe(docs.get(i).getString("displayName"),"KING User"))).setNegativeButton("Close",null).show();}).addOnFailureListener(err->toast("Profile search unavailable"));}).show();
    }

    private String publicId(String uid){long h=Math.abs((long)safe(uid,"").hashCode());return String.format(Locale.US,"%06d",h%1000000L);}
    private void openProfile(String uid,String nm){Intent i=new Intent(this,KingPublicProfileActivity.class);i.putExtra("uid",uid);i.putExtra("name",nm);startActivity(i);}

    private void stage(){hero("🏰 Party Stage","Original KING Plus room scenes. Host can apply a scene to the live room.");String[] themes={"Royal","KTV","PK","Galaxy","Festival","Ice","Neon","Love","Game"};String[] icons={"👑","🎤","⚔️","🌌","🎉","❄️","💜","💗","🎮"};for(int i=0;i<themes.length;i++){String th=themes[i],ic=icons[i];card(ic,th+" Stage",stageDescription(th),()->applyTheme(th));}}
    private String stageDescription(String t){if("KTV".equals(t))return "Blue music stage with singer focus";if("PK".equals(t))return "Red/blue battle presentation";if("Royal".equals(t))return "Gold VIP room presentation";if("Galaxy".equals(t))return "Purple cosmic party scene";return t+" room presentation";}
    private void applyTheme(String theme){if(!room())return;Map<String,Object>m=new HashMap<>();m.put("theme",theme);m.put("updatedAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).update(m).addOnSuccessListener(v->toast(theme+" stage applied")).addOnFailureListener(e->toast("Host permission required"));}

    private void openFamily(){hero("👑 Family Square","Family level • treasury • members • activity • family voice");card("👑","Open Family Pro","Family progress, treasury, member list and daily activity",()->openPro880("family"));card("💬","Family Chat","Open family community chat",()->{Intent i=new Intent(this,CommunityHubActivity.class);i.putExtra("tab","Family");startActivity(i);});card("🎙","Family Voice","Open Family Pro voice controls",()->openPro880("family"));}
    private void openPro880(String route){Intent i=new Intent(this,KingEcosystemProActivity.class);i.putExtra("route",route);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);startActivity(i);}
    private void vip(){startActivity(new Intent(this,KingVipVisualActivity.class));finish();if(true)return;/* legacy parity fallback */} private void vipLegacy940(){hero("💎 VIP & Rank","VIP remains progression-based in this no-billing build. Levels come from real KING Plus activity.");LevelSystem.Snapshot p=LevelSystem.read(this);TextView meCard=tv("👑 "+name()+"\nVIP "+p.vipLevel+" • "+LevelSystem.vipName(p.vipLevel)+"   |   Lv."+p.level+" • "+LevelSystem.levelTier(p.level)+"\n"+p.vipPoints+" VIP points • "+p.xp+" XP",17,INK,true);meCard.setBackground(bg(CARD2,18));body.addView(meCard,new LinearLayout.LayoutParams(-1,dp(106)));LinearLayout acts=new LinearLayout(this);TextView perks=action("VIP privileges",()->{Intent i=new Intent(this,KingDeepFlowActivity.class);i.putExtra("route","vip");startActivity(i);});acts.addView(perks,new LinearLayout.LayoutParams(0,dp(48),1));TextView collection=action("Collection",()->{Intent i=new Intent(this,CommunityHubActivity.class);i.putExtra("tab","Collection");startActivity(i);});LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(48),1);cp.setMargins(dp(8),0,0,0);acts.addView(collection,cp);body.addView(acts);body.addView(tv("Public level ranking",16,INK,true));if(!cloud())return;db.collection("public_profiles").orderBy("level",Query.Direction.DESCENDING).limit(30).get().addOnSuccessListener(q->{int rank=1;for(DocumentSnapshot d:q.getDocuments()){String uid=safe(d.getString("uid"),d.getId()),nm=safe(d.getString("displayName"),"KING User");Long lv=d.getLong("level"),vv=d.getLong("vipLevel");TextView row=tv((rank<=3?(rank==1?"🥇":rank==2?"🥈":"🥉"):"#"+rank)+"   "+nm+"   • Lv."+(lv==null?1:lv)+" • VIP "+(vv==null?0:vv),13,INK,true);row.setBackground(KingRoyalTheme10021.card(this,12));row.setOnClickListener(v->openProfile(uid,nm));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(0,dp(3),0,dp(3));body.addView(row,lp);rank++;}}).addOnFailureListener(e->body.addView(tv("Ranking unavailable",13,MUTED,false)));}
}
