package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Source;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Original free, live multiplayer 5x5 Bingo: not the old 1-9 number-pick.
 * Server generates unique balls 1..75 and immutable private cards for 2–12 players.
 * Both phones subscribe to the same room; bingo claims are verified by
 * the callable transaction against the immutable card and called balls.
 * NO purchases, money, diamonds, VIP, paid rewards or client-side credit.
 */
public final class KingLiveBingo9980Activity extends Activity {
    private static final int BACKGROUND=0xff1a1532, PANEL=0xff332653;
    
    private FirebaseFirestore db;
    private FirebaseUser me;
    private String roomId="",roomName="Party Room",uid="";
    private DocumentReference roomRef,gameRef,myCardRef;
    private ListenerRegistration gameListener,cardsListener;
    private boolean host=false, busy=false, hasClaim=false;
    private long roundId=0;
    private String status="none",winner="";
    private List<Integer> called=new ArrayList<>(Arrays.asList(0));
    private List<Integer> myCard=new ArrayList<>();
    private final boolean[] marked=new boolean[25];
    private List<String> participants=new ArrayList<>();
    private int readyCount=0;
    private TextView headline,roundLabel,callsLabel,playersLabel,winnerLabel,helpLabel;
    private GridLayout boardView;
    private Button newGame,joinGame,startGame,callBall,claim,closeGame;
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private TextView label(String value,int size,int color) {
        TextView t=new TextView(this);t.setText(value);t.setTextColor(color);
        t.setTextSize(size);t.setPadding(dp(8),dp(8),dp(8),dp(8));
        return t;
    }
    private Button action(String value){
        Button b=new Button(this);b.setText(value);b.setTextSize(14);
        b.setAllCaps(false);return b;
    }
    private void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}
    private boolean signed(){return me!=null && !uid.isEmpty() && !roomId.isEmpty();}
    private Map<String,Object> doc(Object...values){
        Map<String,Object> data=new HashMap<>();
        for(int i=0;i+1<values.length;i+=2)data.put((String)values[i],values[i+1]);
        return data;
    }
    private List<Integer> asInts(Object v){
        List<Integer> out=new ArrayList<>();
        if(v instanceof List<?>)for(Object o:(List<?>)v)
            if(o instanceof Number)out.add(((Number)o).intValue());
        return out;
    }
    private List<String> asStrings(Object v){
        List<String> out=new ArrayList<>();
        if(v instanceof List<?>)for(Object o:(List<?>)v)if(o instanceof String)out.add((String)o);
        return out;
    }
    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        roomId=getIntent().getStringExtra("roomId");
        String from=getIntent().getStringExtra("roomName");
        if(from!=null&&!from.isEmpty())roomName=from;
        if(roomId==null)roomId="";
        me=FirebaseAuth.getInstance().getCurrentUser();
        if(me!=null)uid=me.getUid();
        db=FirebaseFirestore.getInstance();
        setTitle("KING Plus • Live Bingo");
        createLayout();
        if(!signed()){
            headline.setText("Sign in, then enter a live Party Room to play Bingo.");
            return;
        }
        roomRef=db.collection("live_rooms").document(roomId);
        gameRef=roomRef.collection("live_bingo171").document("current");
        myCardRef=gameRef.collection("cards").document(uid);
        roomRef.get(Source.SERVER).addOnSuccessListener(s->{
            if(!s.exists()){headline.setText("This Party Room no longer exists");return;}
            host=uid.equals(s.getString("ownerUid"));
            render();
            watch();
        }).addOnFailureListener(e->toast("Room verification failed: "+e.getMessage()));
    }
    private void createLayout(){
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);scroll.setBackgroundColor(BACKGROUND);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12),dp(16),dp(12),dp(40));
        scroll.addView(root);
        headline=label("🎱 KING Plus Live Bingo • "+roomName,21,0xffffda7a);root.addView(headline);
        helpLabel=label("Real 5×5 BINGO: Join with your own B/I/N/G/O card. Server selects cards and 1–75 balls. Mark called numbers and claim a complete row, column or diagonal. FREE play.",13,Color.WHITE);
        root.addView(helpLabel);
        roundLabel=label("Waiting for real Party game…",15,Color.WHITE);root.addView(roundLabel);
        callsLabel=label("Called: none",14,0xffefd0fe);root.addView(callsLabel);
        playersLabel=label("Ready: 0",14,0xffe7defb);root.addView(playersLabel);
        winnerLabel=label("",17,0xffffd86a);root.addView(winnerLabel);
        TextView columns=label("     B           I           N          G           O",16,0xffffd86a);
        root.addView(columns);
        boardView=new GridLayout(this);boardView.setColumnCount(5);
        boardView.setBackgroundColor(PANEL);boardView.setPadding(dp(4),dp(4),dp(4),dp(4));
        root.addView(boardView,new LinearLayout.LayoutParams(-1,-2));
        newGame=action("Host: New Bingo match");
        joinGame=action("Join with my 5×5 card");
        startGame=action("Host: Start with Ready players");
        callBall=action("Host: Request next server ball");
        claim=action("🏆 Claim BINGO!");
        closeGame=action("Host: End this match");
        for(Button btn:new Button[]{newGame,joinGame,startGame,callBall,claim,closeGame})
            root.addView(btn,new LinearLayout.LayoutParams(-1,dp(52)));
        newGame.setOnClickListener(v->newMatch());
        joinGame.setOnClickListener(v->join());
        startGame.setOnClickListener(v->startMatch());
        callBall.setOnClickListener(v->draw());
        claim.setOnClickListener(v->claimWin());
        closeGame.setOnClickListener(v->closeMatch());
        render();
        setContentView(scroll);
    }
    private void watch(){
        gameListener=gameRef.addSnapshotListener((snapshot,error)->{
            if(error!=null){toast("Bingo state: "+error.getMessage());return;}
            if(snapshot==null || !snapshot.exists()){
                roundId=0;status="none";called=new ArrayList<>(Arrays.asList(0));
                participants.clear();myCard.clear();readyCount=0;winner="";hasClaim=false;
                render();return;
            }
            Long id=snapshot.getLong("roundId");
            long next=id==null?0:id;
            if(next!=roundId){
                roundId=next;myCard.clear();
                Arrays.fill(marked,false);hasClaim=false;winner="";
            }
            status=snapshot.getString("status");
            if(status==null)status="none";
            called=asInts(snapshot.get("called"));
            participants=asStrings(snapshot.get("participants"));
            if(called.isEmpty())called=new ArrayList<>(Arrays.asList(0));
            readyCount=participants.size();
            winner=snapshot.getString("winner");if(winner==null)winner="";hasClaim=uid.equals(winner);
            if(participants.contains(uid)&&myCard.isEmpty())loadMyCard();
            render();
        });
        cardsListener=myCardRef.addSnapshotListener((snap,error)->{
            if(snap==null||error!=null)return;
            Long rid=snap.getLong("roundId");List<Integer> found=asInts(snap.get("numbers"));
            if(rid!=null&&rid==roundId&&KingBingoRules9980.validCard(found)){myCard=found;render();}
        });
    }
    private void loadMyCard(){
        if(roundId<=0)return;
        final long requested=roundId;
        myCardRef.get(Source.SERVER).addOnSuccessListener(s->{
            if(roundId!=requested)return;
            Long rid=s.getLong("roundId");
            List<Integer> found=asInts(s.get("numbers"));
            if(rid!=null&&rid==roundId&&KingBingoRules9980.validCard(found)){
                myCard=found;render();
            }
        }).addOnFailureListener(e->toast("Bingo card read failed: "+e.getMessage()));
    }
    private void render(){
        if(roundLabel==null)return;
        roundLabel.setText("Room: "+roomName+" • "+status.toUpperCase()+" • Round "+roundId);
        List<Integer> actual=new ArrayList<>(called);
        actual.remove(Integer.valueOf(0));
        callsLabel.setText("🔔 Called "+actual.size()+"/75: "+actual.toString()+
                (actual.isEmpty()?"":"  • Last: "+actual.get(actual.size()-1)));
        playersLabel.setText("Ready cards: "+readyCount+" • Playing: "+participants.size()+
                (participants.contains(uid)?"  • You are playing":"  • You are watching"));
        winnerLabel.setText(winner.isEmpty()?"":("🏆 Bingo verified: "+(winner.equals(uid)?"YOU":winner)));
        boardView.removeAllViews();
        boolean cardReady=KingBingoRules9980.validCard(myCard);
        for(int i=0;i<25;i++){
            final int cell=i;
            int number=cardReady?myCard.get(i):0;
            boolean available=number==0||called.contains(number);
            boolean lit=cardReady&&(number==0||marked[i]);
            Button tile=action(!cardReady?"·":number==0?"★":String.valueOf(number));
            tile.setTextSize(15);
            tile.setTextColor(lit?Color.BLACK:Color.WHITE);
            tile.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                lit?0xffffda7a:(available?0xff7455c1:PANEL)));
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();
            lp.width=0;lp.height=dp(50);
            lp.columnSpec=GridLayout.spec(i%5,1f);
            lp.rowSpec=GridLayout.spec(i/5);
            lp.setMargins(dp(2),dp(2),dp(2),dp(2));
            boardView.addView(tile,lp);
            tile.setEnabled(cardReady&&number!=0&&available);
            tile.setOnClickListener(v->{marked[cell]=!marked[cell];render();});
        }
        boolean waiting="waiting".equals(status),active="active".equals(status);
        newGame.setVisibility(host?View.VISIBLE:View.GONE);
        newGame.setEnabled(host && !busy && !active && !waiting);
        joinGame.setVisibility(waiting&&!participants.contains(uid)?View.VISIBLE:View.GONE);
        joinGame.setEnabled(!busy);
        startGame.setVisibility(host&&waiting?View.VISIBLE:View.GONE);
        startGame.setEnabled(host&&!busy&&readyCount>=2&&readyCount<=12);
        callBall.setVisibility(host&&active?View.VISIBLE:View.GONE);
        callBall.setEnabled(host&&!busy&&winner.isEmpty()&&KingBingoRules9980.validCalls(called)
                            &&called.size()<=75);
        claim.setVisibility(active&&cardReady&&participants.contains(uid)?View.VISIBLE:View.GONE);
        claim.setEnabled(!busy&&!hasClaim&&winner.isEmpty()&&
                         KingBingoRules9980.isWinningLine(myCard,called));
        closeGame.setVisibility(host&&(active||waiting)?View.VISIBLE:View.GONE);
        closeGame.setEnabled(!busy);
    }
    private void request(String action){
        if(!signed()||busy)return;busy=true;render();final long expected=roundId;
        Map<String,Object> payload=doc("roomId",roomId,"roundId",expected,"action",action,"callCount",called.size());
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("partyBingo171").call(payload).addOnCompleteListener(t->{
            busy=false;if(isFinishing()||isDestroyed())return;render();
            if(!t.isSuccessful())toast("Bingo: "+(t.getException()==null?"Retry":t.getException().getMessage()));
            else if("join".equals(action))loadMyCard();
        });
    }
    private void newMatch(){if(host)request("new");}
    private void join(){request("join");}
    private void startMatch(){if(host)request("start");}
    private void draw(){if(host)request("draw");}
    private void claimWin(){request("claim");}
    private void closeMatch(){if(host)request("close");}
    @Override protected void onDestroy(){
        if(gameListener!=null)gameListener.remove();
        if(cardsListener!=null)cardsListener.remove();
        super.onDestroy();
    }
}
