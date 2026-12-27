package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;
import com.google.firebase.firestore.Source;
import java.text.DateFormat;
import java.util.HashMap;
import java.util.Map;

/** Persistent text channel. A Party admission is required on the first visit. */
public final class KingPartyChannelActivity extends Activity {
    static final String EXTRA_ROOM="roomId";
    static final String EXTRA_NAME="roomName";
    static final String EXTRA_FROM_PARTY="fromParty";
    static final String EXTRA_ACTION="channelAction";
    private String roomId,uid,roomName,roomPolicy;
    private boolean fromParty,started,enrolled,sending,threadLoaded;
    private int generation,membershipGeneration;
    private DocumentReference room;
    private ListenerRegistration membershipListener,chatListener,roomListener;
    private FirebaseAuth.AuthStateListener authListener;
    private TextView title,state,join,send,roster;
    private EditText composer;
    private LinearLayout feed,composerRow;
    private ScrollView scroll;
    private AlertDialog membersSheet,memberActions;
    private ListenerRegistration details;
    private TextView about;
    private String groupName;
    private int pageToken;
    private void clearDetails(){
        if(details!=null)details.remove();
        details=null;groupName=null;
        if(title!=null)title.setText(roomName);
        if(about!=null){about.setText("");about.setVisibility(View.GONE);}
    }
    private void loadDetails(int visit){
        if(details!=null)return;
        details=room.collection("room_settings").document("group_profile").addSnapshotListener(MetadataChanges.INCLUDE,(doc,error)->{
            if(!current(visit))return;
            if(error!=null||!fresh(doc)){groupName=null;title.setText(roomName);about.setVisibility(View.GONE);return;}
            groupName=doc.exists()?doc.getString("name"):null;
            title.setText(display(groupName,roomName));
            String bio=doc.exists()?display(doc.getString("description"),""):"";
            about.setText(bio);about.setVisibility(bio.isEmpty()?View.GONE:View.VISIBLE);
        });
    }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        roomId=getIntent().getStringExtra(EXTRA_ROOM);
        if(user==null||!KingDocumentId10036.valid(roomId)){finish();return;}
        uid=user.getUid();
        roomName=display(getIntent().getStringExtra(EXTRA_NAME),"KING Channel");
        fromParty=getIntent().getBooleanExtra(EXTRA_FROM_PARTY,false);
        room=FirebaseFirestore.getInstance().collection("live_rooms").document(roomId);
        render();
        if(saved!=null&&uid.equals(saved.getString("draftAccount")))
            composer.setText(saved.getString("draft",""));
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if(composer!=null&&sameAccount()){
            out.putString("draftAccount",uid);
            out.putString("draft",composer.getText().toString());
        }
    }

    @Override protected void onStart() {
        super.onStart();
        if(room==null)return;
        started=true;
        final int visit=++generation;
        state.setText("Checking channel access…");
        authListener=auth->{
            if(sameAccount())return;
            clearPrivateView();
            composer.getText().clear();
            finish();
        };
        FirebaseAuth.getInstance().addAuthStateListener(authListener);
        roomListener=room.addSnapshotListener(MetadataChanges.INCLUDE,(data,error)->{
            if(!current(visit))return;
            if(error!=null){
                removeMembershipListener();clearDetails();
                clearPrivateView();
                state.setText("Channel access could not be verified.");
                return;
            }
            if(!fresh(data))return;
            if(!data.exists()||Boolean.TRUE.equals(data.get("closed"))){
                removeMembershipListener();clearDetails();
                clearPrivateView();
                state.setText("This channel is closed.");
                return;
            }
            roomName=display(data.getString("name"),roomName);
            title.setText(display(groupName,roomName));loadDetails(visit);
            String policy=String.valueOf(data.get("entranceMode"))+'\n'+data.get("entryEpoch")+'\n'
                +data.get("isPrivate")+'\n'+data.get("familyCode");
            if(membershipListener==null||!policy.equals(roomPolicy)){
                roomPolicy=policy;
                clearPrivateView();
                listenForMembership(visit);
            }
        });
    }

    @Override protected void onStop() {
        started=false;
        ++generation;
        removeChatListener();
        removeMembershipListener();
        if(roomListener!=null)roomListener.remove();
        roomListener=null;clearDetails();
        if(authListener!=null)FirebaseAuth.getInstance().removeAuthStateListener(authListener);
        authListener=null;
        sending=false;
        if(feed!=null)clearPrivateView();
        super.onStop();
    }

    private void listenForMembership(int visit) {
        removeMembershipListener();
        final int watch=membershipGeneration;
        state.setText("Checking channel membership…");
        membershipListener=membership().addSnapshotListener(MetadataChanges.INCLUDE,(member,error)->{
            if(!current(visit)||watch!=membershipGeneration)return;
            if(error!=null){
                clearPrivateView();
                state.setText("Channel access could not be verified.");
                return;
            }
            if(!fresh(member))return;
            if(!member.exists()){
                clearPrivateView();
                state.setText("Join this channel from its live Party room.");
                join.setEnabled(true);join.setText(fromParty?"Join channel":"Open Party");
                join.setVisibility(View.VISIBLE);
                return;
            }
            if(!uid.equals(member.get("uid")))return;
            enrolled=true;
            join.setVisibility(View.GONE);
            composerRow.setVisibility(View.VISIBLE);
            roster.setEnabled(true);
            send.setEnabled(!sending);
            if(chatListener==null)listenForMessages(visit,watch);
        });
    }

    private void listenForMessages(int visit,int watch) {
        state.setText("Loading channel chat…");
        chatListener=room.collection("channel_messages").orderBy("createdAt").limitToLast(80)
            .addSnapshotListener(MetadataChanges.INCLUDE,(snapshot,error)->{
                if(!current(visit)||watch!=membershipGeneration||!enrolled)return;
                if(error!=null){
                    clearPrivateView();
                    state.setText("Channel chat is unavailable.");
                    return;
                }
                if(snapshot==null||snapshot.getMetadata().isFromCache())return;
                boolean shouldScroll=!threadLoaded||feed.getHeight()-scroll.getHeight()-scroll.getScrollY()<dp(64);
                feed.removeAllViews();
                DateFormat format=DateFormat.getTimeInstance(DateFormat.SHORT);
                for(DocumentSnapshot message:snapshot.getDocuments()){
                    if(!fresh(message))continue;
                    String name=display(message.getString("name"),"Member");
                    com.google.firebase.Timestamp created=message.getTimestamp("createdAt");
                    LinearLayout card=new LinearLayout(this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(dp(12),dp(8),dp(12),dp(9));
                    card.setBackground(KingRoyalTheme10021.card(this,14));
                    TextView author=text(name+(created==null?"":"  ·  "+format.format(created.toDate())),12);
                    author.setTextColor(KingRoyalTheme10021.SUBTITLE);
                    String sender=message.getString("uid");
                    if(KingDocumentId10036.valid(sender)){
                        author.setPadding(0,dp(6),0,dp(8));
                        author.setOnClickListener(v->openMember360(sender,name,visit,watch));
                    }
                    card.addView(author);
                    TextView body=text(message.getString("text"),16);
                    body.setTextIsSelectable(true);
                    card.addView(body);
                    LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
                    params.bottomMargin=dp(7);
                    feed.addView(card,params);
                }
                threadLoaded=true;
                state.setText(feed.getChildCount()==0?"No channel messages yet.":"");
                if(shouldScroll)scroll.post(()->{if(current(visit)&&enrolled)scroll.fullScroll(View.FOCUS_DOWN);});
            });
    }

    private void enroll() {
        if(!fromParty){openParty("channel");return;}
        if(!sameAccount()||!started)return;
        final int visit=generation;
        join.setEnabled(false);
        DocumentReference member=membership();
        FirebaseFirestore.getInstance().runTransaction(tx->{
            if(tx.get(member).exists())return null;
            DocumentSnapshot partyMember=tx.get(room.collection("members").document(uid));
            if(!partyMember.exists()||!uid.equals(partyMember.get("uid")))
                throw new FirebaseFirestoreException("Join the Party first.",FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            Map<String,Object> data=new HashMap<>();
            data.put("uid",uid);
            String name=display(partyMember.getString("name"),"KING member");
            data.put("name",name.length()<=60?name:"KING member");
            data.put("joinedAt",FieldValue.serverTimestamp());
            tx.set(member,data);
            return null;
        }).addOnCompleteListener(result->{
            if(!current(visit))return;
            join.setEnabled(true);
            if(!result.isSuccessful())state.setText("Could not join this channel. Check your Party access.");
        });
    }

    private void sendMessage() {
        if(!enrolled||!sameAccount()||!started||sending)return;
        String message=composer.getText().toString().trim();
        if(message.isEmpty()){composer.setError("Write a message first.");return;}
        final int visit=generation;
        final DocumentReference messageRef=room.collection("channel_messages").document();
        sending=true;
        send.setEnabled(false);
        FirebaseFirestore.getInstance().runTransaction(tx->{
            DocumentSnapshot member=tx.get(membership());
            if(!member.exists()||!uid.equals(member.get("uid")))
                throw new FirebaseFirestoreException("Channel membership is required.",FirebaseFirestoreException.Code.PERMISSION_DENIED);
            Map<String,Object> data=new HashMap<>();
            data.put("uid",uid);
            data.put("name",member.getString("name"));
            data.put("text",message);
            data.put("createdAt",FieldValue.serverTimestamp());
            tx.set(messageRef,data);
            return null;
        }).addOnCompleteListener(result->{
            if(!current(visit))return;
            sending=false;
            send.setEnabled(enrolled);
            if(result.isSuccessful()){
                if(message.equals(composer.getText().toString().trim()))composer.getText().clear();
                scroll.post(()->{if(current(visit)&&enrolled)scroll.fullScroll(View.FOCUS_DOWN);});
            }else{
                Exception error=result.getException();
                boolean denied=error instanceof FirebaseFirestoreException
                    &&((FirebaseFirestoreException)error).getCode()==FirebaseFirestoreException.Code.PERMISSION_DENIED;
                composer.setError(denied?"Check the channel’s post permission.":"Message could not be sent. Try again.");
            }
        });
    }

    private void showMembers(){members360(new java.util.ArrayList<>());}
    private void members360(java.util.ArrayList<DocumentSnapshot> pages){
        if(!enrolled||!sameAccount())return;
        final int visit=generation,watch=membershipGeneration,ticket=++pageToken;
        roster.setEnabled(false);roster.setText("Loading…");
        com.google.firebase.firestore.Query q=room.collection("channel_members").orderBy("joinedAt");
        if(!pages.isEmpty())q=q.startAfter(pages.get(pages.size()-1));
        q.limit(31).get(Source.SERVER).addOnCompleteListener(task->{
            if(ticket!=pageToken||!current(visit)||watch!=membershipGeneration||!enrolled)return;
            roster.setEnabled(true);roster.setText("Members");
            if(!task.isSuccessful()){state.setText("Could not load members. Tap Members to retry.");return;}
            java.util.List<DocumentSnapshot> records=task.getResult().getDocuments();
            int count=Math.min(30,records.size());
            String[] names=new String[count];
            for(int i=0;i<count;i++){
                DocumentSnapshot m=records.get(i);
                names[i]=display(m.getString("name"),"Member")+(uid.equals(m.getId())?"  ·  You":"");
            }
            if(membersSheet!=null)membersSheet.dismiss();
            AlertDialog.Builder sheet=new AlertDialog.Builder(this)
                .setTitle("Channel members  ·  "+(pages.size()+1)).setNegativeButton("Close",null);
            if(count==0)sheet.setMessage("No more members.");
            else sheet.setItems(names,(d,i)->{
                DocumentSnapshot m=records.get(i);
                openMember360(m.getId(),display(m.getString("name"),"Member"),visit,watch);
            });
            if(records.size()>count)sheet.setPositiveButton("Next",(d,w)->{
                if(!current(visit)||watch!=membershipGeneration||!enrolled)return;
                pages.add(records.get(count-1));members360(pages);
            });
            if(!pages.isEmpty())sheet.setNeutralButton("Previous",(d,w)->{
                if(!current(visit)||watch!=membershipGeneration||!enrolled)return;
                pages.remove(pages.size()-1);members360(pages);
            });
            membersSheet=sheet.show();
        });
    }
    static String[] memberOptions360(boolean me){
        return me?new String[]{"View profile"}:new String[]{"View profile","Private chat"};
    }
    private void openMember360(String id,String name,int visit,int watch){
        if(!current(visit)||watch!=membershipGeneration||!enrolled||!KingDocumentId10036.valid(id))return;
        memberActions=new AlertDialog.Builder(this).setTitle(name).setNegativeButton("Close",null)
            .setItems(memberOptions360(uid.equals(id)),(d,i)->{
                if(!current(visit)||watch!=membershipGeneration||!enrolled)return;
                if(i==0)startActivity(new Intent(this,KingPublicProfileActivity.class).putExtra("uid",id)
                    .putExtra("name",name).putExtra("roomId",roomId));
                else if(!uid.equals(id))startActivity(new Intent(this,ChatActivity.class)
                    .putExtra("peerUid",id).putExtra("peerName",name));
            }).show();
    }

    private void openParty(String panel) {
        if(!sameAccount())return;
        if(fromParty){
            if(!panel.isEmpty())setResult(RESULT_OK,new Intent()
                .putExtra(EXTRA_ROOM,roomId).putExtra(EXTRA_ACTION,panel));
            finish();
            return;
        }
        Intent target=new Intent(this,PartyActivity.class).putExtra("directRoomId",roomId);
        if(!panel.isEmpty())target.putExtra("requestedPanel",panel);
        KingNav.openParty(this,target);
    }

    private void removeChatListener() {
        if(chatListener!=null)chatListener.remove();
        chatListener=null;
    }

    private void removeMembershipListener() {
        ++membershipGeneration;
        if(membershipListener!=null)membershipListener.remove();
        membershipListener=null;
    }

    private void clearPrivateView() {
        removeChatListener();
        if(membersSheet!=null)membersSheet.dismiss();
        membersSheet=null;++pageToken;
        if(memberActions!=null)memberActions.dismiss();memberActions=null;
        roster.setText("Members");
        enrolled=false;
        threadLoaded=false;
        feed.removeAllViews();
        composerRow.setVisibility(View.GONE);
        join.setVisibility(View.GONE);
        roster.setEnabled(false);
    }

    private DocumentReference membership(){return room.collection("channel_members").document(uid);}

    private boolean sameAccount(){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        return uid!=null&&user!=null&&uid.equals(user.getUid());
    }

    private boolean current(int visit){
        return started&&visit==generation&&sameAccount()&&!isFinishing()&&!isDestroyed();
    }

    private static boolean fresh(DocumentSnapshot snapshot){
        return snapshot!=null&&!snapshot.getMetadata().isFromCache()&&!snapshot.getMetadata().hasPendingWrites();
    }

    private static String display(String name,String fallback){
        return name==null||name.trim().isEmpty()?fallback:name.trim();
    }

    private int dp(int value){return Math.round(getResources().getDisplayMetrics().density*value);}

    private TextView text(CharSequence label,int size){
        TextView view=new TextView(this);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(KingRoyalTheme10021.INK);
        return view;
    }

    private TextView action(String label,Runnable run){
        TextView view=text(label,KingNav.ACTION_TEXT_SP);
        view.setGravity(Gravity.CENTER);
        view.setMinHeight(dp(KingNav.ACTION_HEIGHT_DP));
        view.setPadding(dp(6),0,dp(6),0);
        view.setBackground(KingRoyalTheme10021.card(this,12));
        view.setOnClickListener(v->run.run());
        return view;
    }

    private void render(){
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(KingRoyalTheme10021.page());
        LinearLayout header=new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(6),dp(4),dp(6),dp(4));
        header.setBackground(KingRoyalTheme10021.header(this));
        TextView back=action("‹",this::finish);
        back.setTextSize(23);
        back.setContentDescription("Back");
        header.addView(back,new LinearLayout.LayoutParams(dp(48),-2));
        title=text(roomName,20);
        title.setPadding(dp(12),0,dp(8),0);
        title.setMaxLines(2);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        header.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        TextView tools=action("Channel settings",()->openParty("channel_tools"));
        tools.setMaxLines(2);
        header.addView(tools,new LinearLayout.LayoutParams(dp(110),-2));
        root.addView(header,new LinearLayout.LayoutParams(-1,-2));
        about=text("",14);about.setVisibility(View.GONE);about.setPadding(dp(16),dp(8),dp(16),0);
        about.setMaxLines(2);about.setEllipsize(android.text.TextUtils.TruncateAt.END);
        about.setOnClickListener(v->about.setMaxLines(about.getMaxLines()==2?12:2));
        root.addView(about,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout tabs=new LinearLayout(this);
        tabs.setPadding(dp(8),dp(8),dp(8),0);
        tabs.addView(action("Party",()->openParty("")),new LinearLayout.LayoutParams(0,-2,1));
        tabs.addView(action("Channel Zone",()->openParty("channel_zone")),new LinearLayout.LayoutParams(0,-2,1));
        roster=action("Members",this::showMembers);
        roster.setEnabled(false);
        tabs.addView(roster,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(tabs,new LinearLayout.LayoutParams(-1,-2));
        state=text("",14);
        state.setPadding(dp(12),dp(5),dp(12),dp(5));
        root.addView(state,new LinearLayout.LayoutParams(-1,-2));
        join=action("Join channel",this::enroll);
        join.setVisibility(View.GONE);
        root.addView(join,new LinearLayout.LayoutParams(-1,-2));
        scroll=new ScrollView(this);
        feed=new LinearLayout(this);
        feed.setOrientation(LinearLayout.VERTICAL);
        feed.setPadding(dp(8),0,dp(8),dp(7));
        scroll.addView(feed,new ScrollView.LayoutParams(-1,-2));
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        composerRow=new LinearLayout(this);
        composerRow.setGravity(Gravity.CENTER_VERTICAL);
        composerRow.setPadding(dp(8),dp(4),dp(8),dp(8));
        composer=new EditText(this);
        composer.setSingleLine(true);
        composer.setImeOptions(EditorInfo.IME_ACTION_SEND);
        composer.setHint("Message channel");
        composer.setTextSize(15);
        composer.setFilters(new InputFilter[]{new InputFilter.LengthFilter(500)});
        composer.setOnEditorActionListener((view,action,event)->{
            if(action!=EditorInfo.IME_ACTION_SEND)return false;
            sendMessage();
            return true;
        });
        composerRow.addView(composer,new LinearLayout.LayoutParams(0,dp(48),1));
        send=action("Send",this::sendMessage);
        composerRow.addView(send,new LinearLayout.LayoutParams(dp(68),-2));
        composerRow.setVisibility(View.GONE);
        root.addView(composerRow,new LinearLayout.LayoutParams(-1,-2));
        setContentView(root);
        ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            androidx.core.graphics.Insets system=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(system.left,system.top,system.right,system.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
