package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.*;

/** Server-scored Party Carrom. No stakes; no optimistic score or move writes. */
public final class KingOnlineCarrom162Activity extends Activity {
    private String room,uid; private ListenerRegistration listener; private boolean busy,live,started; private long revision=-1,match=-1,awaitRevision163=-1; private int player=-1,turn,shots=-1; private boolean finished,series175,seriesFinished175; private String joinRules175="competitive173"; private List<?> players=Collections.emptyList(); private List<?> votes=Collections.emptyList(); private List<Map<String,Object>> discs=Collections.emptyList(),previous=Collections.emptyList();
    private TextView status,score,error,rulesLabel173; private Button join,shoot,rematch,leave; private SeekBar pos,power; private Board board; private double aimX=.5,aimY=.5; private long animationStart; private KingCarromReplay164 replay164; private String summary="Connecting…";
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);} private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(6),0,dp(6));return t;} private Button button(String s){Button b=new KingGameFeedback162(this);b.setText(s);b.setAllCaps(false);return b;}
    @Override public void onCreate(Bundle saved){super.onCreate(saved);room=getIntent().getStringExtra("roomId");com.google.firebase.auth.FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();if(room==null||room.isEmpty()||u==null){finish();return;}uid=u.getUid();KingSoundFx.prepare(this);
        ScrollView root=new ScrollView(this);root.setBackgroundColor(0xff14232c);LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(12),dp(8),dp(12),dp(12));root.addView(p);Button back=button("‹ Back to Party • Online Carrom");back.setOnClickListener(v->finish());p.addView(back);p.addView(label("KING Carrom • free Party match",20));score=label("",18);p.addView(score);status=label(summary,15);p.addView(status);error=label("",13);p.addView(error);board=new Board();p.addView(board,new LinearLayout.LayoutParams(-1,-2));join=button("Join / Reconnect");join.setOnClickListener(v->{if(players.isEmpty())new AlertDialog.Builder(this).setTitle("Carrom match type").setItems(new String[]{"Competitive single board","Tournament • 25 points / 8 boards","Freestyle"},(d,w)->{joinRules175=w==1?"tournament175":w==0?"competitive173":"freestyle";call("join");}).show();else call("join");});p.addView(join);p.addView(label("Slide on the line to place • pull striker back and release, or tap to aim and press Shoot",13));pos=new SeekBar(this);pos.setMax(100);pos.setProgress(50);p.addView(pos);pos.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int n,boolean f){if(shoot!=null)shoot.setEnabled(canShoot()&&legalAim164());board.invalidate();}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});p.addView(label("Power",13));power=new SeekBar(this);power.setMax(100);power.setProgress(65);p.addView(power);shoot=button("Shoot");shoot.setOnClickListener(v->call("shoot"));p.addView(shoot);rematch=button("Vote for rematch");rematch.setOnClickListener(v->call("rematch"));p.addView(rematch);leave=button("Leave / cancel match");leave.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("Cancel this free match for both players? No winner.").setNegativeButton("Keep playing",null).setPositiveButton("Cancel match",(d,w)->call("leave")).show());p.addView(leave);rulesLabel173=label("New match: competitive own-color rules. Existing freestyle matches retain their rules. No Diamonds or cash.",13);p.addView(rulesLabel173);PartyActivity.addBoardMic255(this,p,room);setContentView(root);ViewCompat.setOnApplyWindowInsetsListener(root,(v,i)->{androidx.core.graphics.Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});ViewCompat.requestApplyInsets(root);render();}
    @Override protected void onStart(){super.onStart();if(uid==null)return;started=true;live=false;render();listener=FirebaseFirestore.getInstance().collection("live_rooms").document(room).collection("carrom162").document("current").addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{if(!started)return;if(e!=null){live=false;error.setText("Room access or connection unavailable. Reopen Party to retry.");render();return;}if(d==null||d.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites()){live=false;render();return;}live=true;error.setText("");if(d.exists())read(d);else{players=Collections.emptyList();votes=Collections.emptyList();discs=Collections.emptyList();player=-1;revision=-1;awaitRevision163=-1;shots=-1;match=-1;replay164=null;previous=Collections.emptyList();animationStart=0;finished=false;series175=false;seriesFinished175=false;summary="Join to start a match";}render();});}
    @Override protected void onStop(){started=false;live=false;replay164=null;animationStart=0;if(listener!=null){listener.remove();listener=null;}super.onStop();}
    private static int n(Object x){return x instanceof Number?((Number)x).intValue():0;}private static double f(Object x){return x instanceof Number?((Number)x).doubleValue():0;}private static List<?> list(Object x){return x instanceof List?(List<?>)x:Collections.emptyList();}
    @SuppressWarnings("unchecked") private void read(DocumentSnapshot d){Map<String,Object> g=(Map<String,Object>)d.get("game");if(g==null)return;long nextMatch=d.getLong("match"),nextRev=d.getLong("revision");int nextShots=n(g.get("shots"));boolean newShot=match==nextMatch&&shots>=0&&nextShots==shots+1;players=list(d.get("players"));votes=list(d.get("votes"));player=players.indexOf(uid);turn=n(g.get("turn"));List<?> pts=list(g.get("points"));boolean competitive="competitive173".equals(g.get("rules"));score.setText(pts.size()==2?(competitive?"Black ":"P1  ")+pts.get(0)+(competitive?" / 9   •   White ":"   •   P2  ")+pts.get(1)+(competitive?" / 9":""):"");rulesLabel173.setText(competitive?"P1 Black • P2 White. Pocket your own 9 coins after Queen is covered. Striker foul returns coins; outstanding penalty uses your next coin. Penalties: "+list(g.get("dues"))+". Queen cover: "+(n(g.get("queenCoveredBy"))<0?"pending":"P"+(n(g.get("queenCoveredBy"))+1))+". Free KING rules, not official tournament rules.":"Freestyle: either color 1 point; Queen 3 after cover; striker foul returns a coin and passes.");Object seriesObj=d.get("series175");series175=seriesObj instanceof Map;seriesFinished175=false;String seriesSummary="";if(series175){Map<?,?> series=(Map<?,?>)seriesObj;seriesFinished175=Boolean.TRUE.equals(series.get("finished"));seriesSummary="\nTournament • Board "+n(series.get("board"))+" • Total "+list(series.get("totals"))+ (seriesFinished175?" • Match winner P"+(n(series.get("winner"))+1):"");score.append(seriesSummary);}boolean nextFinished=Boolean.TRUE.equals(g.get("finished"));if(newShot){previous=discs;animationStart=android.os.SystemClock.uptimeMillis();
        Object shot=d.get("lastShot");replay164=shot instanceof Map?KingCarromReplay164.parse(((Map<?,?>)shot).get("frames")):null;
        KingSoundFx.level(this);final long playedRevision=nextRev;final long playedStart=animationStart;final long duration=replay164==null?300:replay164.duration();
        board.postDelayed(()->{if(!started||revision!=playedRevision||animationStart!=playedStart)return;replay164=null;previous=Collections.emptyList();animationStart=0;if(nextFinished&&n(g.get("winner"))==player)KingSoundFx.win(this);render();},duration+25);
    }else if(nextMatch!=match||nextRev!=revision){previous=Collections.emptyList();replay164=null;animationStart=0;}discs=(List<Map<String,Object>>)g.get("discs");if(discs==null)discs=Collections.emptyList();revision=nextRev;match=nextMatch;shots=nextShots;finished=nextFinished;summary=players.size()<2?"Waiting for two players":finished?String.valueOf(g.get("message")):(turn==player?"Your turn":"Player "+(turn+1)+" turn")+"\n"+g.get("message");}
    private boolean replaying164(){return animationStart>0&&android.os.SystemClock.uptimeMillis()-animationStart<(replay164==null?300:replay164.duration());}
    private boolean waiting163(){return busy||revision<awaitRevision163||replaying164();}
    private boolean canShoot(){return live&&!waiting163()&&players.size()==2&&player==turn&&!finished;}
    private boolean legalAim164(){
        if(pos==null||discs.size()!=20)return false;
        double x=.17+.66*pos.getProgress()/100.0,y=turn==0?.82:.18;
        if(!Double.isFinite(aimX)||!Double.isFinite(aimY)||Math.hypot(aimX-x,aimY-y)<.025||(turn==0?aimY-y>=-.005:aimY-y<=.005))return false;
        for(Map<String,Object> d:discs)if(n(d.get("type"))!=3&&!Boolean.TRUE.equals(d.get("out"))&&Math.hypot(x-f(d.get("x")),y-f(d.get("y")))<KingCarrom159.S+KingCarrom159.R+.002)return false;
        return true;
    }
    private void render(){if(status==null)return;status.setText(live?(revision<awaitRevision163?"Waiting for confirmed board…":replaying164()?"Replaying confirmed shot…":summary):"Waiting for server…");join.setEnabled(live&&!waiting163());shoot.setEnabled(canShoot()&&legalAim164());pos.setEnabled(canShoot());power.setEnabled(canShoot());rematch.setEnabled(live&&!waiting163()&&player>=0&&players.size()==2&&finished&&!votes.contains(uid));rematch.setText((series175&&!seriesFinished175?"Next board votes ":"Rematch votes ")+votes.size()+"/2");leave.setEnabled(live&&!waiting163()&&player>=0);board.invalidate();}
    private void call(String action){if(!live||waiting163())return;if("shoot".equals(action)&&(!canShoot()||!legalAim164()))return;Map<String,Object> d=new HashMap<>();d.put("roomId",room);d.put("action",action);d.put("revision",revision);if("join".equals(action))d.put("rules",joinRules175);if("shoot".equals(action)){d.put("position",Math.min(.83,.17+.66*pos.getProgress()/100.0));d.put("x",aimX);d.put("y",aimY);d.put("power",Math.max(.16,power.getProgress()/100.0));}busy=true;error.setText("");render();FirebaseFunctions.getInstance().getHttpsCallable("partyCarrom162").call(d).addOnCompleteListener(t->{busy=false;if(isFinishing()||isDestroyed())return;if(!t.isSuccessful())error.setText(t.getException()==null?"Action failed":t.getException().getMessage());else{Object payload=t.getResult().getData();if(payload instanceof Map){Object confirmed=((Map<?,?>)payload).get("revision");if(confirmed instanceof Number)awaitRevision163=Math.max(awaitRevision163,((Number)confirmed).longValue());}}render();});}
    private final class Board extends View {private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Board(){super(KingOnlineCarrom162Activity.this);setContentDescription("Online Carrom board. Tap to aim, slide striker, set power and Shoot.");}protected void onMeasure(int w,int h){int s=MeasureSpec.getSize(w);setMeasuredDimension(s,s);}protected void onDraw(Canvas c){float s=getWidth();KingCarromTable253.table(c,p,s);long elapsed=android.os.SystemClock.uptimeMillis()-animationStart;boolean replaying=replay164!=null&&replaying164()&&discs.size()==20; if(replaying)postInvalidateOnAnimation();double fraction=Math.min(1,elapsed/300.0);if(fraction<1&&previous.size()==discs.size())postInvalidateOnAnimation();for(int i=0;i<discs.size();i++){Map<String,Object> d=discs.get(i);int type=n(d.get("type"));if(replaying?replay164.out(i,elapsed):Boolean.TRUE.equals(d.get("out"))&&!(type==3&&canShoot()))continue;double x=f(d.get("x")),y=f(d.get("y"));if(replaying){x=replay164.coordinate(i,0,elapsed);y=replay164.coordinate(i,1,elapsed);}else if(fraction<1&&previous.size()==discs.size()&&!Boolean.TRUE.equals(previous.get(i).get("out"))){Map<String,Object> a=previous.get(i);x=f(a.get("x"))+(x-f(a.get("x")))*fraction;y=f(a.get("y"))+(y-f(a.get("y")))*fraction;}if(type==3&&canShoot()){x=.17+.66*pos.getProgress()/100.0;y=turn==0?.82:.18;KingCarromTable253.guide(c,p,s,x,y,aimX,aimY,power.getProgress(),discs);}
if(replaying&&elapsed>32){double oldX=replay164.coordinate(i,0,elapsed-32),oldY=replay164.coordinate(i,1,elapsed-32);KingCarromTable253.motion(c,p,s,x,y,x-oldX,y-oldY,type);}KingCarromTable253.coin(c,p,(float)x*s,(float)y*s,(float)(type==3?KingCarrom159.S:KingCarrom159.R)*s,type);}}
private boolean pull253,slide253;
private double startX253,startY253;
private long stamp253;
@Override public boolean onTouchEvent(MotionEvent e){
 int action=e.getActionMasked();
 if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN||!canShoot()){
  pull253=slide253=false;getParent().requestDisallowInterceptTouchEvent(false);return false;
 }
 double x=Math.max(0,Math.min(1,e.getX()/getWidth())),y=Math.max(0,Math.min(1,e.getY()/getHeight()));
 double sx=.17+.66*pos.getProgress()/100.0,sy=turn==0?.82:.18;
 if(action==MotionEvent.ACTION_DOWN){
  startX253=x;startY253=y;stamp253=revision;
  pull253=Math.hypot(x-sx,y-sy)<.071;
  slide253=!pull253&&Math.abs(y-sy)<.055;
  getParent().requestDisallowInterceptTouchEvent(true);
 }
 if(stamp253!=revision){pull253=slide253=false;getParent().requestDisallowInterceptTouchEvent(false);return false;}
 boolean fire=false;
 if(slide253){
  int at=Math.max(0,Math.min(100,(int)Math.round(100*(x-.17)/.66)));
  pos.setProgress(at);
 }else if(pull253){
  double dx=startX253-x,dy=startY253-y,len=Math.hypot(dx,dy);
  if(len>.025){
   double scale=.16/len;
   aimX=sx+dx*scale;aimY=sy+dy*scale;
   power.setProgress(Math.min(100,(int)Math.round(len*520)));
   fire=action==MotionEvent.ACTION_UP&&len>.04&&(sy>.5?dy<-.012:dy>.012);
  }
 }else{aimX=x;aimY=y;}
 shoot.setEnabled(canShoot()&&legalAim164());
 invalidate();
 if(action==MotionEvent.ACTION_UP){
  getParent().requestDisallowInterceptTouchEvent(false);pull253=slide253=false;performClick();
  if(fire&&shoot.isEnabled())shoot.performClick();
 }
 return true;
}
public boolean performClick(){return super.performClick();}}
}
