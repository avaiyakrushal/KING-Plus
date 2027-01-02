package com.kingplus.social;
import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.*;

/** One live saved-room screen shared by Me and Home/Party. */
public final class KingSavedRooms9990Activity extends Activity {
    private FirebaseFirestore db;private String uid;private ListenerRegistration listener;
    private LinearLayout list;private TextView state,favTab,recentTab;private boolean favorites=true;
    private Object records;private int generation;private int roomOpenGeneration9994;private boolean cached;
    private TextView roomOpening;
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView text(String label,int size){TextView t=new TextView(this);t.setText(label);t.setTextSize(size);t.setTextColor(0xff352218);t.setPadding(dp(12),dp(10),dp(12),dp(10));return t;}
    @Override public void onCreate(Bundle b){
        super.onCreate(b);FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null){Toast.makeText(this,"Sign in to view saved rooms",Toast.LENGTH_LONG).show();finish();return;}
        uid=me.getUid();db=FirebaseFirestore.getInstance();favorites=!"recent".equals(getIntent().getStringExtra("tab"));
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackground(KingRoyalTheme10021.page());
        TextView title=text("‹  Saved Rooms",23);title.setContentDescription("Back to the previous page");title.setMinHeight(dp(48));title.setOnClickListener(v->finish());root.addView(title);
        LinearLayout tabs=new LinearLayout(this);favTab=text("★ Favorites",17);recentTab=text("◷ Recent",17);
        favTab.setOnClickListener(v->selectTab(true));recentTab.setOnClickListener(v->selectTab(false));
        tabs.addView(favTab,new LinearLayout.LayoutParams(0,dp(54),1));tabs.addView(recentTab,new LinearLayout.LayoutParams(0,dp(54),1));root.addView(tabs);
        state=text("Loading your saved rooms…",12);state.setOnClickListener(v->listen());root.addView(state);
        ScrollView scroll=new ScrollView(this);list=new LinearLayout(this);list.setOrientation(1);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView party=text("Browse live rooms  ›",17);party.setGravity(Gravity.CENTER);party.setMinHeight(dp(48));party.setOnClickListener(v->KingNav.openHome(this,true));root.addView(party);
        setContentView(root);ViewCompat.setOnApplyWindowInsetsListener(root,(v,i)->{Insets x=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(0,x.top,0,x.bottom);return i;});ViewCompat.requestApplyInsets(root);
    }
    private void stop(){++generation;if(listener!=null){listener.remove();listener=null;}}
    private void listen(){
        stop();if(uid==null||!KingSavedRoomsCloud9990.account(uid)){finish();return;}final int g=generation;
        records=KingSavedRoomsCloud9990.local(this,uid);
        cached=true;
        render();
        listener=db.collection("users").document(uid).addSnapshotListener(MetadataChanges.INCLUDE,(doc,error)->{
            if(g!=generation||isFinishing()||isDestroyed()||!KingSavedRoomsCloud9990.account(uid))return;
            if(error!=null||doc==null){state.setText("Saved rooms unavailable • tap to retry");return;}
            if(doc.getMetadata().hasPendingWrites()||doc.getMetadata().isFromCache())return;
            records=doc.get(KingSavedRoomsPolicy9990.FIELD);
            if(!doc.contains(KingSavedRoomsPolicy9990.FIELD)){
                records=KingSavedRoomsCloud9990.local(this,uid);
                KingSavedRoomsCloud9990.importLocal(this,db,uid);
            }
            cached=false;
            KingSavedRoomsCloud9990.cache(this,uid,records);render();
        });
    }
    private void render(){
        if(!KingSavedRoomsCloud9990.account(uid)){finish();return;}
        favTab.setSelected(favorites);
        recentTab.setSelected(!favorites);
        favTab.setBackgroundColor(favorites?0xffffcf62:Color.TRANSPARENT);
        recentTab.setBackgroundColor(favorites?Color.TRANSPARENT:0xffffcf62);
        list.removeAllViews();
        state.setText(cached?"Saved on this phone • checking account sync":"Synced to your account");
        List<KingSavedRoomsPolicy9990.Room> rooms=KingSavedRoomsPolicy9990.rows(records,favorites);
        if(rooms.isEmpty()){list.addView(text(favorites?"Tap ★ on a room cover to add a favorite.":"Join a Party to add it to Recent.",15));return;}
        for(KingSavedRoomsPolicy9990.Room room:rooms){
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
            String date=room.visited>0?"\n"+java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.SHORT,java.text.DateFormat.SHORT).format(new Date(room.visited)):"";
            TextView name=text(room.name+date,16);row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            name.setOnClickListener(v->openSavedRoom9992(room,name));
            if(room.visited>0){
                TextView chat=text("Chat",14);
                chat.setGravity(Gravity.CENTER);
                chat.setContentDescription("Open "+room.name+" channel chat");
                chat.setOnClickListener(v->{
                    if(!KingSavedRoomsCloud9990.account(uid)){finish();return;}
                    startActivity(new Intent(this,KingPartyChannelActivity.class)
                        .putExtra(KingPartyChannelActivity.EXTRA_ROOM,room.id)
                        .putExtra(KingPartyChannelActivity.EXTRA_NAME,room.name));
                });
                row.addView(chat,new LinearLayout.LayoutParams(dp(58),dp(64)));
            }
            TextView star=text(room.favorite?"★":"☆",27);star.setContentDescription(room.favorite?"Remove favorite":"Save favorite");
            star.setOnClickListener(v->{star.setEnabled(false);KingSavedRoomsCloud9990.change(this,db,uid,room.id,room.name,true,error->{star.setEnabled(true);if(error!=null)new AlertDialog.Builder(this).setTitle("Could not save favorite").setMessage("Check your connection and try again. You can save up to 60 favorites.").setPositiveButton("OK",null).show();});});
            row.addView(star,new LinearLayout.LayoutParams(dp(54),dp(64)));
            TextView remove=text("×",25);remove.setContentDescription("Remove saved room");
            remove.setOnClickListener(v->new AlertDialog.Builder(this)
                .setTitle("Remove saved room?")
                .setMessage("Remove " + room.name + " from Favorites and Recent on both phones?")
                .setNegativeButton("Cancel",null).setPositiveButton("Remove",(d,w)->removeSavedRoom9992(room))
                .show());
            row.addView(remove,new LinearLayout.LayoutParams(dp(48),dp(64)));
            list.addView(row);
        }
    }
    private void removeSavedRoom9992(KingSavedRoomsPolicy9990.Room room){
        if(!KingSavedRoomsCloud9990.account(uid)){finish();return;}
        state.setText("Removing saved room…");
        KingSavedRoomsCloud9990.remove(this,db,uid,room.id,error->{
            if(isFinishing()||isDestroyed()||!KingSavedRoomsCloud9990.account(uid))return;
            if(error!=null)new AlertDialog.Builder(this).setTitle("Could not remove room")
                .setMessage("Check the connection and try again.").setPositiveButton("OK",null).show();
        });
    }
    private void selectTab(boolean showFavorites){
        if(favorites==showFavorites)return;
        cancelRoomLookup();
        favorites=showFavorites;
        render();
    }

    private void cancelRoomLookup(){
        ++roomOpenGeneration9994;
        if(roomOpening!=null)roomOpening.setEnabled(true);
        roomOpening=null;
    }

    private boolean roomLookupReady(String account,int ticket){
        if(ticket!=roomOpenGeneration9994||isFinishing()||isDestroyed()
            ||!KingSavedRoomsCloud9990.account(account))return false;
        cancelRoomLookup();
        return hasWindowFocus();
    }

    private void openSavedRoom9992(KingSavedRoomsPolicy9990.Room room,TextView label){
        if(!KingSavedRoomsCloud9990.account(uid)){finish();return;}
        if(!label.isEnabled())return;
        cancelRoomLookup();
        roomOpening=label;
        label.setEnabled(false);
        final String account=uid;final int ticket=++roomOpenGeneration9994;
        db.collection("live_rooms").document(room.id)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(doc->{
                if(!roomLookupReady(account,ticket))return;
                if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("closed"))){
                    new AlertDialog.Builder(this).setTitle("Party room unavailable")
                        .setMessage("This room was removed or closed. Remove it from your saved rooms?")
                        .setNegativeButton("Keep",null)
                        .setPositiveButton("Remove",(d,w)->removeSavedRoom9992(room)).show();
                    return;
                }
                Intent i=new Intent(this,PartyActivity.class);
                i.putExtra("directRoomId",room.id);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
            })
            .addOnFailureListener(e->{
                if(!roomLookupReady(account,ticket))return;
                new AlertDialog.Builder(this).setTitle("Cannot verify Party room")
                    .setMessage("Connect to the internet and try again. Your saved room is kept.")
                    .setPositiveButton("OK",null).show();
            });
    }
    @Override protected void onStart(){super.onStart();if(uid!=null)listen();}
    @Override protected void onStop(){cancelRoomLookup();stop();super.onStop();}
}
