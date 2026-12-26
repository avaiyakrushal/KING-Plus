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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class InboxActivity extends Activity {
    private static final int BG = 0xfffff8ed;
    private static final int PURPLE = 0xff8a49ed;
    private static final int DARK = 0xff17131f;
    private static final int MUTED = 0xff817b86;

    private LinearLayout list;
    private ListenerRegistration threadListener;
    private int inboxListenerGeneration10030;
    private int inboxRetry299;
    private final android.os.Handler inboxHandler299=new android.os.Handler(android.os.Looper.getMainLooper());
    private final FirebaseAuth.AuthStateListener inboxAuth299=auth->{
        if(!this.inboxVisible268||isFinishing()||isDestroyed())return;
        FirebaseUser current=auth.getCurrentUser();
        if(this.me==null?current!=null:current==null||!this.me.getUid().equals(current.getUid()))loadInbox();
    };
    private FirebaseUser me;
    private FirebaseFirestore db;
    private final ArrayList<ThreadModel> models = new ArrayList<>();
    private String inboxState940="";
    private String activeSearch10029="";
    private final java.util.HashMap<String,com.google.android.gms.tasks.Task<DocumentSnapshot>> profileLoads268=new java.util.HashMap<>();
    private String profileAccount268="";
    private boolean inboxVisible268;
    private android.net.ConnectivityManager.NetworkCallback inboxNetworkCallback940;
    private boolean inboxLastOnline940;

    private static class ThreadModel {
        String icon, name, preview, peerUid, time;
        boolean unread;
        ThreadModel(String icon,String name,String preview,String peerUid,String time,boolean unread){
            this.icon=icon;this.name=name;this.preview=preview;this.peerUid=peerUid;this.time=time;this.unread=unread;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try { me = FirebaseAuth.getInstance().getCurrentUser(); } catch (Exception ignored) { me = null; }
        try { db = FirebaseFirestore.getInstance(); } catch (Exception ignored) { db = null; }
        renderShell();
        // Attach after onStart, when the active account and lifecycle are established.
        if(getIntent()!=null&&getIntent().getBooleanExtra("openNotifications10010",false))
            showCloudNotifications940("");
        inboxLastOnline940=KingNetwork.online(this);
        inboxNetworkCallback940=KingNetwork.watch(this,online->runOnUiThread(()->{
            boolean recovered=online&&!inboxLastOnline940;inboxLastOnline940=online;
            if(recovered&&inboxVisible268&&!isFinishing()&&!isDestroyed())loadInbox();
            else if(!online&&inboxVisible268&&!isFinishing()&&!isDestroyed()){inboxState940="Offline • cached thread summaries only";renderCurrentInbox10029();}
        }));
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD); return t;
    }

    private boolean unreadOnly265;
    private TextView all265, unread265, query265;
    private EditText liveSearch267;
    private LinearLayout messageFilters284;
    private void filtersForSearch284(){if(messageFilters284!=null)messageFilters284.setVisibility(View.VISIBLE);}
    private void renderShell() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(Color.WHITE);

        LinearLayout head = new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL); head.setPadding(dp(18),dp(10),dp(8),dp(4));head.setBackgroundColor(Color.WHITE);
        TextView title = label("Messages",27,DARK,true); title.setGravity(Gravity.CENTER_VERTICAL);head.addView(title,new LinearLayout.LayoutParams(0,dp(58),1));
        TextView search = label("⌕",29,DARK,false); search.setContentDescription("Search conversations"); search.setGravity(Gravity.CENTER); search.setOnClickListener(v->{filtersForSearch284();liveSearch267.setVisibility(View.VISIBLE);liveSearch267.requestFocus();android.view.inputmethod.InputMethodManager keyboard=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);if(keyboard!=null)keyboard.showSoftInput(liveSearch267,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);}); head.addView(search,new LinearLayout.LayoutParams(dp(50),dp(54)));
        TextView plus = label("＋",29,DARK,false); plus.setContentDescription("Start a conversation"); plus.setGravity(Gravity.CENTER); plus.setOnClickListener(v->newChatDialog()); head.addView(plus,new LinearLayout.LayoutParams(dp(50),dp(54)));
        root.addView(head);

        liveSearch267=new EditText(this);
        liveSearch267.setSingleLine(true);liveSearch267.setTextSize(14);liveSearch267.setTextColor(DARK);liveSearch267.setHintTextColor(MUTED);
        liveSearch267.setHint("Search name, message or UID");liveSearch267.setContentDescription("Search conversations");
        liveSearch267.setPadding(dp(14),0,dp(14),0);liveSearch267.setBackground(bg(Color.WHITE,16));
        LinearLayout.LayoutParams searchLp267=new LinearLayout.LayoutParams(-1,dp(46));searchLp267.setMargins(dp(12),dp(4),dp(12),dp(8));root.addView(liveSearch267,searchLp267);liveSearch267.setVisibility(View.GONE);
        liveSearch267.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){activeSearch10029=s.toString().trim().toLowerCase(Locale.ROOT);renderCurrentInbox10029();}
            public void afterTextChanged(android.text.Editable e){}
        });
        root.setFocusableInTouchMode(true);root.requestFocus();

        TextView recentTitle=label("Recent conversations",13,0xff5f5964,true);recentTitle.setPadding(dp(18),0,0,0);root.addView(recentTitle,new LinearLayout.LayoutParams(-1,dp(34)));
        root.addView(recentFriends940(),new LinearLayout.LayoutParams(-1,dp(78)));
        View dividerTop = new View(this); dividerTop.setBackgroundColor(0xffeeecef); root.addView(dividerTop,new LinearLayout.LayoutParams(-1,dp(1)));

        LinearLayout filters=new LinearLayout(this);messageFilters284=filters;
        filters.setPadding(dp(14),dp(4),dp(14),dp(4));
        all265=label("All",14,DARK,true);unread265=label("Unread",14,DARK,true);
        query265=label("",13,PURPLE,true);query265.setSingleLine(true);
        query265.setEllipsize(android.text.TextUtils.TruncateAt.END);
        for(TextView option:new TextView[]{all265,unread265,query265}){
            option.setGravity(Gravity.CENTER);
            filters.addView(option,new LinearLayout.LayoutParams(0,dp(44),option==query265?1.3f:1f));
        }
        all265.setOnClickListener(v->{unreadOnly265=false;renderCurrentInbox10029();});
        unread265.setOnClickListener(v->{unreadOnly265=true;renderCurrentInbox10029();});
        query265.setOnClickListener(v->{if(liveSearch267!=null)liveSearch267.setText("");else{activeSearch10029="";renderCurrentInbox10029();}});
        root.addView(filters);filters.setVisibility(View.VISIBLE);
        ScrollView sv = new ScrollView(this); list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); list.setPadding(0,0,0,dp(16)); sv.addView(list);
        root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));
        addBottomNav(root,4);
        setSafeContentView10021(root);
    }

    private void setSafeContentView10021(View root){
        setContentView(root);
        final int l=root.getPaddingLeft(),t=root.getPaddingTop(),rr=root.getPaddingRight(),b=root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root,(v,insets)->{
            Insets safe=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets keyboard=insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(l+safe.left,t+safe.top,rr+safe.right,b+Math.max(safe.bottom,keyboard.bottom));
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }

    private LinearLayout recentPeopleRow10022;
    private View recentFriends940(){
        android.widget.HorizontalScrollView sc=new android.widget.HorizontalScrollView(this);
        sc.setHorizontalScrollBarEnabled(false);
        recentPeopleRow10022=new LinearLayout(this);recentPeopleRow10022.setPadding(dp(12),0,dp(12),dp(6));
        sc.addView(recentPeopleRow10022);return sc;
    }
    private void refreshRecentFriends10022(){
        if(recentPeopleRow10022==null)return;
        recentPeopleRow10022.removeAllViews();int shown10022=0;
        for(ThreadModel m10022:models){
            if(m10022.peerUid==null||m10022.peerUid.trim().isEmpty())continue;
            addRecentFriend940(recentPeopleRow10022,m10022.name,m10022.peerUid);
            if(++shown10022==8)break;
        }
        if(shown10022==0){TextView hint10022=label("Your real conversations will appear here",12,MUTED,false);
            hint10022.setGravity(Gravity.CENTER_VERTICAL);
            recentPeopleRow10022.addView(hint10022,new LinearLayout.LayoutParams(-1,dp(64)));}
    }
    private void addRecentFriend940(LinearLayout row,String name,String uid){LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER);TextView av=label(initial(name),17,Color.WHITE,true);av.setGravity(Gravity.CENTER);av.setBackground(bg(0xff9a75e8,25));box.addView(profileAvatar268(av,uid,48),new LinearLayout.LayoutParams(dp(48),dp(48)));TextView nm=label(name,9,0xff6b6570,false);nm.setGravity(Gravity.CENTER);nm.setSingleLine(true);box.addView(nm,new LinearLayout.LayoutParams(dp(68),dp(20)));box.setOnClickListener(v->openChat(name,uid));row.addView(box,new LinearLayout.LayoutParams(dp(74),dp(72)));}
    private View profileAvatar268(TextView fallback,String uid,int size){
        android.widget.FrameLayout frame=new android.widget.FrameLayout(this);frame.setBackground(bg(0xff9a75e8,size/2));frame.setClipToOutline(true);
        frame.addView(fallback,new android.widget.FrameLayout.LayoutParams(-1,-1));
        android.widget.ImageView image=new android.widget.ImageView(this);image.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);frame.addView(image,new android.widget.FrameLayout.LayoutParams(-1,-1));
        if(db==null||me==null||!KingDocumentId10036.valid(uid))return frame;
        KingWear316.watch(frame,uid,image);
        final String owner=me.getUid();
        if(!owner.equals(profileAccount268)){profileLoads268.clear();profileAccount268=owner;}
        com.google.android.gms.tasks.Task<DocumentSnapshot> task=profileLoads268.get(uid);
        if(task==null){task=db.collection("public_profiles").document(uid).get();if(profileLoads268.size()<250)profileLoads268.put(uid,task);}
        final com.google.android.gms.tasks.Task<DocumentSnapshot> request=task;
        request.addOnSuccessListener(profile->{if(inboxCurrent10023(owner)&&profile.exists())KingProfileImages10068.load(this,image,fallback,profile.getString("photoUrl"));})
            .addOnFailureListener(error->{if(profileLoads268.get(uid)==request)profileLoads268.remove(uid);});
        return frame;
    }
    private void addInboxState940(){
        if(inboxState940==null||inboxState940.trim().isEmpty())return;
        TextView state=label(inboxState940,12,inboxState940.startsWith("Syncing")?0xff675d76:0xff8b5b12,true);
        state.setGravity(Gravity.CENTER_VERTICAL);state.setPadding(dp(16),0,dp(16),0);
        state.setBackground(bg(inboxState940.startsWith("Syncing")?0xfff3eefb:0xfffff4d6,10));
        if(inboxState940.contains("retry"))state.setOnClickListener(v->{
            FirebaseUser actual=FirebaseAuth.getInstance().getCurrentUser();
            if(actual!=null&&me!=null&&actual.getUid().equals(me.getUid()))loadInbox();});
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.setMargins(dp(12),dp(7),dp(12),dp(7));list.addView(state,p);
    }
    private void addSystemRows940(){
        addSystemRow940("🔔","Interactive notifications","Follows, gifts and room activity",()->showCloudNotifications940(""));
        addSystemRow940("◉","People who viewed me","See who opened your KING profile",this::showProfileVisitors284);
        addSystemRow940("♛","Room admin messages","Room administrator assignments and removals",this::showRoomAdminNotices284);
        addSystemRow940("🎤","Room invitations","Party and game invitations",()->showCloudNotifications940("room_invite"));
    }
    private void addSystemRow940(String icon,String title,String sub,Runnable action){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(14),dp(6),dp(12),dp(6));row.setBackgroundColor(Color.WHITE);TextView av=label(icon,23,DARK,false);av.setGravity(Gravity.CENTER);av.setBackground(bg(0xfffff1d6,27));row.addView(av,new LinearLayout.LayoutParams(dp(52),dp(52)));LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.setPadding(dp(12),0,0,0);info.addView(label(title,15,DARK,true),new LinearLayout.LayoutParams(-1,dp(28)));TextView sb=label(sub,12,MUTED,false);sb.setSingleLine(true);info.addView(sb,new LinearLayout.LayoutParams(-1,dp(24)));row.addView(info,new LinearLayout.LayoutParams(0,dp(52),1));TextView ar=label("›",24,0xffaaa4ad,false);ar.setGravity(Gravity.CENTER);row.addView(ar,new LinearLayout.LayoutParams(dp(34),dp(52)));row.setOnClickListener(v->KingSafe.run(this,"ui-action",action));LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,dp(68));rowLp.setMargins(dp(4),0,dp(4),0);list.addView(row,rowLp);}
    private void addQuick(LinearLayout host,String icon,String text,Runnable action){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setGravity(Gravity.CENTER);
        TextView av=label(icon,25,DARK,false);av.setGravity(Gravity.CENTER);av.setBackground(bg(0xffffedf4,28));box.addView(av,new LinearLayout.LayoutParams(dp(52),dp(52)));
        TextView name=label(text,12,0xff514b55,true);name.setGravity(Gravity.CENTER);box.addView(name,new LinearLayout.LayoutParams(-1,dp(28)));
        box.setOnClickListener(v->KingSafe.run(this,"ui-action",action));host.addView(box,new LinearLayout.LayoutParams(0,dp(84),1));
    }

    private void loadInbox() {
        inboxRetry299=0;
        attachInbox299();
    }
    private void attachInbox299() {
        final int callbackGeneration10030=++inboxListenerGeneration10030;
        if(threadListener!=null){threadListener.remove();threadListener=null;}
        me=FirebaseAuth.getInstance().getCurrentUser();
        String owner268=me==null?"":me.getUid();
        if(!owner268.equals(profileAccount268)){profileLoads268.clear();profileAccount268=owner268;models.clear();activeSearch10029="";unreadOnly265=false;if(liveSearch267!=null)liveSearch267.setText("");}
        models.clear();
        // v10.0.23: Names alone are not verified Firebase identities. Never show ghost threads.
        // Real conversations populate from the authenticated user's direct_threads listener.
        if(me==null)inboxState940="Sign in to sync real conversations";
        else if(db==null)inboxState940="Cloud unavailable • tap to retry";
        else inboxState940="Syncing conversations…";
        renderCurrentInbox10029();

        if (me == null || db == null) return;
        final String sessionUid10023=me.getUid();
        threadListener = db.collection("direct_threads").whereArrayContains("members", sessionUid10023)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,error)->{
                if(callbackGeneration10030!=inboxListenerGeneration10030
                    ||!inboxCurrent10023(sessionUid10023))return;
                if(error!=null){
                    inboxState940="Cloud sync unavailable • tap to retry";
                    renderCurrentInbox10029();
                    // A newly switched Firebase account may temporarily have a stale token.
                    // Retry only for the same visible session, with a bounded backoff.
                    if(inboxRetry299<3){
                        long delay=500L<<inboxRetry299++;
                        inboxHandler299.postDelayed(()->{
                            if(inboxVisible268&&callbackGeneration10030==inboxListenerGeneration10030
                                &&inboxCurrent10023(sessionUid10023))attachInbox299();
                        },delay);
                    }
                    return;
                }
                // Cached snapshots can be useful offline, but must not be labelled live.
                inboxState940=!KingNetwork.online(this)||(snap!=null&&snap.getMetadata().isFromCache())
                    ?"Offline • cached thread summaries only":"";
                if(snap!=null&&!snap.getMetadata().isFromCache())inboxRetry299=0;
                renderCloudThreads(snap);
            });
    }

    private boolean inboxCurrent10023(String session10023){
        FirebaseUser current10023=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&current10023!=null
            &&me!=null&&session10023.equals(current10023.getUid())&&session10023.equals(me.getUid());
    }
    @Override protected void onResume(){
        super.onResume();
        FirebaseUser current10023=FirebaseAuth.getInstance().getCurrentUser();
        String uid10023=current10023==null?null:current10023.getUid();
        if(me==null?uid10023!=null:!me.getUid().equals(uid10023)){
            if(threadListener!=null){threadListener.remove();threadListener=null;}
            me=current10023;models.clear();activeSearch10029="";unreadOnly265=false;if(liveSearch267!=null)liveSearch267.setText("");loadInbox();
        }
    }
    private void renderCloudThreads(QuerySnapshot snap) {
        models.clear();
        if (snap != null) {
            List<DocumentSnapshot> docs = new ArrayList<>(snap.getDocuments());
            Collections.sort(docs,(a,b)->Long.compare(timeOf(b),timeOf(a)));
            Set<String> seen = new HashSet<>();
            for (DocumentSnapshot doc : docs) {
                // Direct chat must contain exactly two unique real user IDs.
                // A group or malformed document cannot masquerade as a private thread.
                Object membersValue10033=doc.get("members");
                if(!(membersValue10033 instanceof List))continue;
                List<?> members10033=(List<?>)membersValue10033;
                if(members10033.size()!=2||!(members10033.get(0) instanceof String)
                    ||!(members10033.get(1) instanceof String))continue;
                if((doc.get("updatedAt")!=null&&!(doc.get("updatedAt") instanceof Timestamp))
                    ||(doc.get("lastMessage")!=null&&!(doc.get("lastMessage") instanceof String))
                    ||(doc.get("lastSenderUid")!=null&&!(doc.get("lastSenderUid") instanceof String)))continue;
                String first10033=(String)members10033.get(0);
                String second10033=(String)members10033.get(1);
                if(!KingSixPages10038.exactPrivateThreadMembers(first10033,second10033,me.getUid()))continue;
                String peerUid=first10033.equals(me.getUid())?second10033:first10033;
                String peerName=peerUid; Object namesObj=doc.get("memberNames");
                if(namesObj instanceof Map){Object n=((Map<?,?>)namesObj).get(peerUid);if(n!=null)peerName=String.valueOf(n);}
                if(doc.getString("lastMessage")==null&&doc.getTimestamp("updatedAt")==null)continue;
                // Only claim a peer after validating a usable thread, otherwise a
                // stale skeleton can mask a real conversation below it.
                if(!seen.add(peerUid))continue;
                String last=KingSixPages10040.safePreview(doc.getString("lastMessage"),180);if(last.isEmpty())last="Open conversation";
                Timestamp updated=doc.getTimestamp("updatedAt");
                models.add(new ThreadModel(initial(peerName),peerName,last,peerUid,formatTime(updated),isUnread(doc)));
            }
        }
        // Do not merge unverified name-only local threads into a real Firestore inbox.
        renderCurrentInbox10029();
    }

    private List<ThreadModel> searchResults10029(){
        if(activeSearch10029==null||activeSearch10029.isEmpty())return models;
        ArrayList<ThreadModel> filtered10029=new ArrayList<>();
        for(ThreadModel thread10029:models){
            if((thread10029.name!=null&&thread10029.name.toLowerCase(Locale.ROOT).contains(activeSearch10029))
                ||(thread10029.peerUid!=null&&thread10029.peerUid.toLowerCase(Locale.ROOT).contains(activeSearch10029))
                ||(thread10029.preview!=null&&thread10029.preview.toLowerCase(Locale.ROOT).contains(activeSearch10029)))
                filtered10029.add(thread10029);
        }
        return filtered10029;
    }
    private void renderCurrentInbox10029(){
        List<ThreadModel> results=searchResults10029();
        ArrayList<ThreadModel> unread=new ArrayList<>();
        for(ThreadModel m:results)if(m.unread)unread.add(m);
        if(all265!=null){
            all265.setText("All ("+results.size()+")");
            unread265.setText("Unread ("+unread.size()+")");
            all265.setBackground(bg(unreadOnly265?Color.TRANSPARENT:0xffffdf72,22));
            unread265.setBackground(bg(unreadOnly265?0xffffdf72:Color.TRANSPARENT,22));
            query265.setVisibility(activeSearch10029.isEmpty()?View.GONE:View.VISIBLE);
            query265.setText("✕  "+activeSearch10029);
            query265.setContentDescription("Clear search "+activeSearch10029);
        }
        renderModels(unreadOnly265?unread:results);
    }

    private long timeOf(DocumentSnapshot d){Timestamp t=d.get("updatedAt") instanceof Timestamp?d.getTimestamp("updatedAt"):null;return t==null?0:t.toDate().getTime();}
    private String formatTime(Timestamp t){
        if(t==null)return ""; Date d=t.toDate(); long diff=System.currentTimeMillis()-d.getTime();
        java.util.Calendar today=java.util.Calendar.getInstance(),message=java.util.Calendar.getInstance();message.setTime(d);
        if(today.get(java.util.Calendar.YEAR)==message.get(java.util.Calendar.YEAR)&&today.get(java.util.Calendar.DAY_OF_YEAR)==message.get(java.util.Calendar.DAY_OF_YEAR))return new SimpleDateFormat("HH:mm",Locale.getDefault()).format(d);
        today.add(java.util.Calendar.DAY_OF_YEAR,-1);
        if(today.get(java.util.Calendar.YEAR)==message.get(java.util.Calendar.YEAR)&&today.get(java.util.Calendar.DAY_OF_YEAR)==message.get(java.util.Calendar.DAY_OF_YEAR))return "Yesterday";
        return new SimpleDateFormat("dd/MM",Locale.getDefault()).format(d);
    }
    private String initial(String name){if(name==null||name.trim().isEmpty())return "●";return name.trim().substring(0,1).toUpperCase(Locale.getDefault());}

    private void renderModels(List<ThreadModel> source){
        if(list==null)return; refreshRecentFriends10022();list.removeAllViews();addInboxState940();if(!unreadOnly265&&activeSearch10029.isEmpty())addSystemRows940();
        if(source==null||source.isEmpty()){
            LinearLayout empty=new LinearLayout(this);empty.setOrientation(LinearLayout.VERTICAL);empty.setGravity(Gravity.CENTER);empty.setPadding(dp(24),dp(20),dp(24),dp(16));
            TextView icon=label("💬",52,0xffbbb4c1,false);icon.setGravity(Gravity.CENTER);empty.addView(icon,new LinearLayout.LayoutParams(-1,dp(72)));
            TextView t=label(unreadOnly265?"No unread conversations":activeSearch10029.isEmpty()?"No messages yet":"No matching messages",18,DARK,true);
            t.setGravity(Gravity.CENTER);empty.addView(t);
            TextView s=label(unreadOnly265?"Tap All to view conversations":me==null?"Sign in to sync real conversations":!activeSearch10029.isEmpty()?"Try another name, message or ID":"Start a chat from Discover or Friends",13,MUTED,false);s.setGravity(Gravity.CENTER);empty.addView(s);
            list.addView(empty,new LinearLayout.LayoutParams(-1,dp(170)));return;
        }
        for(ThreadModel m:source)addThreadRow(m);
    }

    private void addThreadRow(ThreadModel m){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(14),dp(6),dp(12),dp(6));row.setBackgroundColor(Color.WHITE);
        TextView avatar=label(m.icon,20,Color.WHITE,true);avatar.setGravity(Gravity.CENTER);avatar.setBackground(bg(0xffa86af1,28));row.addView(profileAvatar268(avatar,m.peerUid,52),new LinearLayout.LayoutParams(dp(52),dp(52)));
        LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.setPadding(dp(12),0,dp(6),0);
        TextView n=label(m.name,16,DARK,true);n.setSingleLine(true);n.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(n,new LinearLayout.LayoutParams(-1,dp(27)));
        TextView p=label(m.preview,13,m.unread?0xff3a3540:MUTED,m.unread);p.setSingleLine(true);p.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(p,new LinearLayout.LayoutParams(-1,dp(25)));
        row.addView(info,new LinearLayout.LayoutParams(0,dp(54),1));
        LinearLayout meta=new LinearLayout(this);meta.setOrientation(LinearLayout.VERTICAL);meta.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        TextView tm=label(m.time,11,0xffa09aa5,false);tm.setGravity(Gravity.RIGHT);meta.addView(tm,new LinearLayout.LayoutParams(dp(72),dp(23)));
        TextView online344=label("",11,MUTED,true);online344.setGravity(Gravity.END);meta.addView(online344);KingPresence344.bind(online344,m.peerUid);
        TextView dot=label(m.unread?"●":"",14,PURPLE,true);dot.setGravity(Gravity.RIGHT);meta.addView(dot,new LinearLayout.LayoutParams(dp(72),dp(25)));
        row.addView(meta,new LinearLayout.LayoutParams(dp(78),dp(52)));
        row.setOnClickListener(v->openChat(m.name,m.peerUid)); LinearLayout.LayoutParams rowLp=new LinearLayout.LayoutParams(-1,dp(68));rowLp.setMargins(dp(4),0,dp(4),0);list.addView(row,rowLp);
        View line=new View(this);line.setBackgroundColor(0xffefedf1);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.leftMargin=dp(80);list.addView(line,lp);
    }

    private boolean isUnread(DocumentSnapshot doc) {
        if (me == null) return false; String lastSender=doc.getString("lastSenderUid"); if(me.getUid().equals(lastSender))return false;
        Timestamp updated=doc.getTimestamp("updatedAt");if(updated==null)return false;Object readObj=doc.get("readAt");if(!(readObj instanceof Map))return true;
        Object own=((Map<?,?>)readObj).get(me.getUid());return !(own instanceof Timestamp)||((Timestamp)own).compareTo(updated)<0;
    }

    private void showSearch(){
        final EditText q=new EditText(this);q.setHint("Search name, message or verified UID");q.setSingleLine(true);
        q.setText(activeSearch10029);q.setSelection(q.length());
        new AlertDialog.Builder(this).setTitle("Search").setView(q).setNegativeButton("Cancel",null).setPositiveButton("Search",(d,w)->{
            activeSearch10029=q.getText().toString().trim().toLowerCase(Locale.ROOT);
            renderCurrentInbox10029();
        }).setNeutralButton("Show all",(d,w)->{activeSearch10029="";renderCurrentInbox10029();}).show();
    }

    private void showProfileVisitors284(){
        FirebaseUser account=FirebaseAuth.getInstance().getCurrentUser();
        if(account==null||db==null)return;
        final String owner=account.getUid();
        db.collection("public_profiles").document(owner).collection("visitors")
            .orderBy("visitedAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(100)
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
                if(!noticeAccountCurrent10010(owner))return;
                LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);
                ScrollView scroll=new ScrollView(this);scroll.addView(rows);
                AlertDialog dialog=new AlertDialog.Builder(this).setTitle("People who viewed me").setView(scroll).setPositiveButton("Close",null).create();
                for(DocumentSnapshot visit:snap.getDocuments()){
                    final String visitor=visit.getId();
                    if(!KingDocumentId10036.valid(visitor)||owner.equals(visitor)||!visitor.equals(visit.getString("uid")))continue;
                    LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(6),dp(12),dp(6));
                    TextView fallback=label("♙",20,Color.WHITE,true);fallback.setGravity(Gravity.CENTER);fallback.setBackground(bg(PURPLE,24));
                    row.addView(profileAvatar268(fallback,visitor,46),new LinearLayout.LayoutParams(dp(46),dp(46)));
                    LinearLayout detail=new LinearLayout(this);detail.setOrientation(LinearLayout.VERTICAL);detail.setPadding(dp(10),0,0,0);
                    TextView name=label("KING member",15,DARK,true);detail.addView(name);
                    detail.addView(label("Viewed "+formatTime(visit.getTimestamp("visitedAt")),12,MUTED,false));
                    row.addView(detail,new LinearLayout.LayoutParams(0,-2,1));
                    rows.addView(row,new LinearLayout.LayoutParams(-1,dp(66)));
                    db.collection("public_profiles").document(visitor).get(com.google.firebase.firestore.Source.SERVER)
                        .addOnSuccessListener(p->{if(noticeAccountCurrent10010(owner)&&dialog.isShowing()&&p.exists()){String verified=p.getString("displayName");if(verified!=null&&!verified.trim().isEmpty())name.setText(verified);}});
                    row.setOnClickListener(v->{if(!noticeAccountCurrent10010(owner))return;dialog.dismiss();startActivity(new Intent(this,KingPublicProfileActivity.class).putExtra("uid",visitor));});
                }
                if(rows.getChildCount()==0){TextView empty=label("No profile visitors yet.",14,MUTED,false);empty.setPadding(dp(16),dp(16),dp(16),dp(16));rows.addView(empty);}
                dialog.show();
            }).addOnFailureListener(e->{if(noticeAccountCurrent10010(owner))new AlertDialog.Builder(this).setTitle("Profile visitors").setMessage("Could not load visitors online.").setPositiveButton("Retry",(d,w)->showProfileVisitors284()).setNegativeButton("Close",null).show();});
    }

    private void showRoomAdminNotices284(){
        FirebaseUser account=FirebaseAuth.getInstance().getCurrentUser();
        if(account==null||db==null)return;
        final String owner=account.getUid();
        db.collection("room_admin_notices").document(owner).collection("rooms")
            .orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(100)
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
                if(!noticeAccountCurrent10010(owner))return;
                List<DocumentSnapshot> docs=new ArrayList<>();List<String> items=new ArrayList<>();
                for(DocumentSnapshot n:snap.getDocuments()){
                    if(!owner.equals(n.getString("uid")))continue;
                    String room=n.getString("roomName");if(room==null||room.isEmpty())room="Party room";
                    boolean granted=Boolean.TRUE.equals(n.getBoolean("granted"));
                    docs.add(n);items.add((granted?"Room admin assigned":"Room admin removed")+"  •  "+formatTime(n.getTimestamp("createdAt"))+"\n"+room);
                }
                if(items.isEmpty()){new AlertDialog.Builder(this).setTitle("Room admin messages").setMessage("No room admin messages yet.").setPositiveButton("Close",null).show();return;}
                new AlertDialog.Builder(this).setTitle("Room admin messages").setItems(items.toArray(new String[0]),(d,w)->{
                    if(!noticeAccountCurrent10010(owner))return;
                    DocumentSnapshot n=docs.get(w);String rid=n.getId();
                    if(!KingDocumentId10036.valid(rid))return;
                    new AlertDialog.Builder(this).setTitle(n.getString("roomName")==null?"Party room":n.getString("roomName"))
                        .setMessage((Boolean.TRUE.equals(n.getBoolean("granted"))?"The host assigned you as room admin.":"The host removed your room admin role.")+"\nRoom ID: "+rid)
                        .setPositiveButton("Close",null).show();
                }).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{if(noticeAccountCurrent10010(owner))new AlertDialog.Builder(this).setTitle("Room admin messages").setMessage("Could not load room admin messages online.").setPositiveButton("Retry",(d,w)->showRoomAdminNotices284()).setNegativeButton("Close",null).show();});
    }

    private void showNotifications(){showCloudNotifications940("");}
    private void showCloudNotifications940(String filter){
        FirebaseUser actual10024=FirebaseAuth.getInstance().getCurrentUser();
        if(actual10024==null||db==null){new AlertDialog.Builder(this).setTitle("Notifications").setMessage("Sign in to load your real KING Plus notifications.").setPositiveButton("OK",null).show();return;}
        final String noticeAccount10010=actual10024.getUid();
        db.collection("notifications").document(noticeAccount10010).collection("items")
            .orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(200).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(snap->{
                if(!noticeAccountCurrent10010(noticeAccount10010))return;
                List<DocumentSnapshot> docs=new ArrayList<>();List<String> rows=new ArrayList<>();
                for(DocumentSnapshot n:snap.getDocuments()){
                    Object dataObj=n.get("data");String type="";if(dataObj instanceof Map){Object t=((Map<?,?>)dataObj).get("type");if(t!=null)type=String.valueOf(t);}
                    if(filter!=null&&!filter.isEmpty()&&!filter.equals(type))continue;
                    docs.add(n);String title=n.getString("title"),body=n.getString("body");Timestamp at=n.getTimestamp("createdAt");
                    String when=formatTime(at);boolean unread=!Boolean.TRUE.equals(n.getBoolean("read"));rows.add((unread?"● ":"")+(title==null?"KING Plus":title)+(when.isEmpty()?"":"  •  "+when)+"\n"+(body==null?"":body));
                }
                if(rows.isEmpty()){new AlertDialog.Builder(this).setTitle(filter!=null&&!filter.isEmpty()?"Room invitations":"Notifications").setMessage(filter!=null&&!filter.isEmpty()?"No room invitations yet.":"No notifications yet.").setPositiveButton("OK",null).show();return;}
                new AlertDialog.Builder(this).setTitle(filter!=null&&!filter.isEmpty()?"Room invitations":"Notifications")
                    .setItems(rows.toArray(new String[0]),(d,w)->{
                        if(noticeAccountCurrent10010(noticeAccount10010))openNotification940(docs.get(w));
                    }).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{if(!noticeAccountCurrent10010(noticeAccount10010))return;
                new AlertDialog.Builder(this).setTitle("Notifications")
                    .setMessage("Notification feed is unavailable right now.")
                    .setPositiveButton("Retry",(d,w)->showCloudNotifications940(filter))
                    .setNegativeButton("Close",null).show();});
    }
    private boolean noticeAccountCurrent10010(String account){
        com.google.firebase.auth.FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&current!=null&&account.equals(current.getUid());
    }
    private void openNotification940(DocumentSnapshot n){
        if(n==null||me==null||!noticeAccountCurrent10010(me.getUid()))return;
        final String noticeOwner10033=me.getUid();
        Object dataObj=n.get("data");
        if(!(dataObj instanceof Map)){
            Toast.makeText(this,"Notification details are unavailable",Toast.LENGTH_SHORT).show();return;
        }
        Map<?,?> data=(Map<?,?>)dataObj;
        String type=data.get("type")==null?"":String.valueOf(data.get("type"));
        // Invalid invitations and messages remain unread for a retry.
        if("room_invite".equals(type) && (data.get("roomId")==null||String.valueOf(data.get("roomId")).trim().isEmpty())){
            Toast.makeText(this,"Invitation is missing its room ID",Toast.LENGTH_SHORT).show();return;
        }
        if("direct_message".equals(type)&& (data.get("senderUid")==null
            ||String.valueOf(data.get("senderUid")).trim().isEmpty()
            ||noticeOwner10033.equals(String.valueOf(data.get("senderUid"))))) {
            Toast.makeText(this,"Notification has no valid sender",Toast.LENGTH_SHORT).show();return;
        }
        if("room_invite".equals(type)){
            String rid=data.get("roomId")==null?"":String.valueOf(data.get("roomId"));if(!KingDocumentId10036.valid(rid)){Toast.makeText(this,"Room invite is missing its room ID",Toast.LENGTH_SHORT).show();return;}
            final String invitingAccount10024=FirebaseAuth.getInstance().getCurrentUser()==null?"":FirebaseAuth.getInstance().getCurrentUser().getUid();
            db.collection("live_rooms").document(rid).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(room->{if(!noticeAccountCurrent10010(invitingAccount10024))return;if(room==null||!room.exists()||Boolean.TRUE.equals(room.getBoolean("closed"))){Toast.makeText(this,"This Party room is no longer available",Toast.LENGTH_SHORT).show();return;}Intent i=new Intent(this,PartyActivity.class);i.putExtra("directRoomId",rid);i.putExtra("directRoomName",room.getString("name"));i.putExtra("directOwnerUid",room.getString("ownerUid"));i.putExtra("directOwnerName",room.getString("ownerName"));i.putExtra("directPrivate",Boolean.TRUE.equals(room.getBoolean("isPrivate")));i.putExtra("directPassword",Boolean.TRUE.equals(room.getBoolean("hasPassword")));KingNav.openParty(this,i);markNotificationRead10036(n,noticeOwner10033);})
                .addOnFailureListener(error->{if(!noticeAccountCurrent10010(invitingAccount10024))return;
                    new AlertDialog.Builder(this).setTitle("Room unavailable")
                        .setMessage("Could not check this invitation. It remains unread; try again online.")
                        .setPositiveButton("Retry",(dialog,which)->{if(noticeAccountCurrent10010(invitingAccount10024))openNotification940(n);})
                        .setNegativeButton("Close",null).show();});
        }else if("direct_message".equals(type)){
            String uid=data.get("senderUid")==null?"":String.valueOf(data.get("senderUid"));
            if(!KingDocumentId10036.valid(uid)||uid.equals(noticeOwner10033)){
                Toast.makeText(this,"This message does not contain a valid sender",Toast.LENGTH_SHORT).show();return;
            }
            String name=n.getString("title");openChat(name==null?"KING Friend":name,uid);markNotificationRead10036(n,noticeOwner10033);
        }else if("follow".equals(type)){
            String uid=data.get("followerUid")==null?"":String.valueOf(data.get("followerUid"));if(!KingDocumentId10036.valid(uid))return;Intent i=new Intent(this,KingPublicProfileActivity.class);i.putExtra("uid",uid);startActivity(i);markNotificationRead10036(n,noticeOwner10033);
        }else {Toast.makeText(this,n.getString("body")==null?"KING Plus notification":n.getString("body"),Toast.LENGTH_SHORT).show();markNotificationRead10036(n,noticeOwner10033);}
    }
    private void markNotificationRead10036(DocumentSnapshot notice,String owner){
        if(!noticeAccountCurrent10010(owner)||Boolean.TRUE.equals(notice.getBoolean("read")))return;
        notice.getReference().update("read",true).addOnFailureListener(error->{
            if(noticeAccountCurrent10010(owner))Toast.makeText(this,"Could not mark notification read",Toast.LENGTH_SHORT).show();
        });
    }
    private void openSocial(){startActivity(new Intent(this,SocialActivity.class));}

    private void lookupError265(String uid){
        if(inboxCurrent10023(uid))Toast.makeText(this,"Unable to verify VIP profile. Try again.",Toast.LENGTH_LONG).show();
    }
    private void newChatDialog() {
        final EditText name=new EditText(this);name.setHint("Friend name (optional)");final EditText uid=new EditText(this);uid.setHint("KING ID, VIP888888 or Firebase UID");
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(18),0,dp(18),0);box.addView(name);box.addView(uid);
        new AlertDialog.Builder(this).setTitle("New message").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Open",(d,w)->{
            String n=name.getText().toString().trim(),id10022=uid.getText().toString().trim();
            if(!KingIdentity964.sixDigits(id10022)&&!KingIdentity964.firebaseUid(id10022)&&!id10022.matches("(?i)VIP[0-9]{6}")){Toast.makeText(this,"Enter a six-digit KING ID or real Firebase UID",Toast.LENGTH_LONG).show();return;}
            if(me!=null&&id10022.equals(me.getUid())){Toast.makeText(this,"You cannot message yourself",Toast.LENGTH_SHORT).show();return;}
            if(n.isEmpty())n="KING Friend";
            final String requestedName10025=n,requestedUid10025=id10022;
            FirebaseUser requestOwner10025=FirebaseAuth.getInstance().getCurrentUser();
            if(requestOwner10025==null||db==null){Toast.makeText(this,"Sign in to start a real chat",Toast.LENGTH_SHORT).show();return;}
            final String requester10025=requestOwner10025.getUid();
            if(requestedUid10025.matches("(?i)VIP[0-9]{6}")){
                final String premium=requestedUid10025.substring(3);
                db.collection("king_vip_number_registry").document(premium).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(reserved->{
                        if(!inboxCurrent10023(requester10025))return;
                        String peerUid=reserved.getString("uid");
                        if(!KingDocumentId10036.valid(peerUid)||peerUid.equals(requester10025)){
                            Toast.makeText(this,"VIP ID not found",Toast.LENGTH_LONG).show();return;}
                        db.collection("king_vip_identity_grants").document(peerUid).get(com.google.firebase.firestore.Source.SERVER)
                            .addOnSuccessListener(grant->{
                                if(!inboxCurrent10023(requester10025))return;
                                if(!peerUid.equals(grant.getString("uid"))||!premium.equals(grant.getString("vipNumber"))){
                                    Toast.makeText(this,"VIP ID not verified",Toast.LENGTH_LONG).show();return;}
                                db.collection("public_profiles").document(peerUid).get(com.google.firebase.firestore.Source.SERVER)
                                    .addOnSuccessListener(profile->{if(!inboxCurrent10023(requester10025))return;
                                        if(!profile.exists()){Toast.makeText(this,"Profile unavailable",Toast.LENGTH_SHORT).show();return;}
                                        {
                                        String verified=profile.getString("displayName");
                                        openChat(verified==null||verified.trim().isEmpty()?requestedName10025:verified,peerUid);
                                    }}).addOnFailureListener(err->lookupError265(requester10025));
                            }).addOnFailureListener(err->lookupError265(requester10025));
                    }).addOnFailureListener(err->{if(inboxCurrent10023(requester10025))Toast.makeText(this,"VIP lookup unavailable",Toast.LENGTH_LONG).show();});
                return;
            }
            if(KingIdentity964.sixDigits(requestedUid10025)){
                db.collection("public_profiles").whereEqualTo("publicId",requestedUid10025)
                  .limit(2).get(com.google.firebase.firestore.Source.SERVER)
                  .addOnSuccessListener(found->{
                    if(!inboxCurrent10023(requester10025))return;
                    if(found.size()!=1){Toast.makeText(this,"KING ID not found or duplicated",Toast.LENGTH_LONG).show();return;}
                    DocumentSnapshot peer=found.getDocuments().get(0);
                    if(!requestedUid10025.equals(KingPublicId9996.verified(peer.getString("publicId")))
                      ||!KingDocumentId10036.valid(peer.getId()))return;
                    String verified=peer.getString("displayName");
                    openChat(verified==null||verified.trim().isEmpty()?requestedName10025:verified,peer.getId());
                  }).addOnFailureListener(e->{if(inboxCurrent10023(requester10025))
                    Toast.makeText(this,"KING ID lookup unavailable • retry online",Toast.LENGTH_LONG).show();});
                return;
            }
            db.collection("public_profiles").document(requestedUid10025)
                .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(peer10025->{
                    if(!inboxCurrent10023(requester10025))return;
                    if(!peer10025.exists()){
                        Toast.makeText(this,"No KING profile found for this UID",Toast.LENGTH_LONG).show();return;
                    }
                    String verifiedName10025=peer10025.getString("displayName");
                    openChat(verifiedName10025==null||verifiedName10025.trim().isEmpty()
                        ?requestedName10025:verifiedName10025,requestedUid10025);
                }).addOnFailureListener(e->{
                    if(inboxCurrent10023(requester10025))
                        Toast.makeText(this,"Cannot verify this KING UID right now. Retry online.",Toast.LENGTH_LONG).show();
                });}).show();
    }
    private void openChat(String name,String peerUid){
        FirebaseUser current10025=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null||current10025==null||!me.getUid().equals(current10025.getUid())
            ||!KingDocumentId10036.valid(peerUid)||peerUid.equals(me.getUid())){
            Toast.makeText(this,"Reopen Messages with your current KING account",Toast.LENGTH_LONG).show();return;
        }
        Intent i=new Intent(this,ChatActivity.class);i.putExtra("peerName",name);i.putExtra("peerUid",peerUid);startActivity(i);}

    private void addBottomNav(LinearLayout root,int selected){
        root.addView(KingNav.bottomArea(this,selected,tab->{if(tab!=4)KingNav.openRoot(this,tab);}),new LinearLayout.LayoutParams(-1,-2));
    }

    @Override public void onBackPressed(){if(isTaskRoot())KingNav.confirmExit(this);else finish();}

    @Override protected void onStop(){
        // Release hidden page listeners; resume will subscribe with a fresh generation.
        ++inboxListenerGeneration10030;
        if(threadListener!=null){threadListener.remove();threadListener=null;}
        inboxVisible268=false;inboxHandler299.removeCallbacksAndMessages(null);
        FirebaseAuth.getInstance().removeAuthStateListener(inboxAuth299);
        profileLoads268.clear();super.onStop();
    }
    @Override protected void onStart(){
        super.onStart();inboxVisible268=true;
        FirebaseUser current10031=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null?(current10031!=null)
            :current10031==null||!me.getUid().equals(current10031.getUid()))
            {activeSearch10029="";unreadOnly265=false;models.clear();if(liveSearch267!=null)liveSearch267.setText("");}
        loadInbox();
        FirebaseAuth.getInstance().addAuthStateListener(inboxAuth299);
    }
    @Override protected void onDestroy(){
        ++inboxListenerGeneration10030;
        inboxHandler299.removeCallbacksAndMessages(null);
        FirebaseAuth.getInstance().removeAuthStateListener(inboxAuth299);
        KingNetwork.unwatch(this,inboxNetworkCallback940);inboxNetworkCallback940=null;
        if(threadListener!=null){threadListener.remove();threadListener=null;}
        super.onDestroy();
    }
}
