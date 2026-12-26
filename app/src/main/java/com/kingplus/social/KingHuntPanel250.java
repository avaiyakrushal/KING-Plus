package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/** Practice diamonds have no cash, recharge, transfer or gift value. */
final class KingHuntPanel250 {
 private static final String[] NAMES={"Rabbit","Cat","Dog","Sheep","Dolphin","Panda","Eagle","Lion"};
 private final Activity a;private final String room;private final BooleanSupplier active;
 private final Handler h=new Handler(Looper.getMainLooper());
 private final LinearLayout[] cards=new LinearLayout[8];
 private AlertDialog dialog;private TextView timer,score,status,walletDisplay271;private boolean busy,open,stopped;
 private com.google.firebase.firestore.ListenerRegistration walletListener271;
 private boolean huntBalanceKnown271;
 private long round=-1,deadline,anchorServer,anchorElapsed,lastWinnerRound=-1;private int winner=-1;private boolean legacy;
 KingHuntPanel250(Activity a,String room,BooleanSupplier active){this.a=a;this.room=room;this.active=active;}
 private long stake=10,balance,total,historyRound=-1;
 private int spin=-1;
 private long revealAt,flashEnd,retryStopAt;
 private int flashed=-1;
 private int destination=-1;

 private final long[] bets=new long[8];
 private final TextView[] labels=new TextView[8],hotBadges286=new TextView[8];
 private LinearLayout board286,result286;
 private TextView resultTitle286,resultBreakdown314,roundInfo314,clear314;
 private ImageView resultAnimal314;
 private ProgressBar phaseProgress314;
 private long localAward286;
 private TextView history,custom;
 private final android.graphics.Bitmap[] icons=new android.graphics.Bitmap[8];
 private final java.util.LinkedHashMap<Long,Integer> results=new java.util.LinkedHashMap<>();
 private void remember(long r,int win){
  if(r<0||win<0||win>=8)return;
  results.put(r,win);
  while(results.size()>12)results.remove(results.keySet().iterator().next());
  android.text.SpannableStringBuilder line=new android.text.SpannableStringBuilder();
  java.util.ArrayList<Long> ids=new java.util.ArrayList<>(results.keySet());
  java.util.Collections.reverse(ids);
  for(long id:ids){
   int w=results.get(id);
   if(icons[w]==null)line.append(name(w));else{
    android.graphics.drawable.BitmapDrawable badge=new android.graphics.drawable.BitmapDrawable(a.getResources(),icons[w]);
    badge.setBounds(0,0,dp(25),dp(25));
    int start=line.length();line.append(" ");
    line.setSpan(new android.text.style.ImageSpan(badge),start,start+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }
   line.append("   ");
  }
  history.setText(line.length()==0?"No results yet":line);history.setContentDescription("Latest "+ids.size()+" completed winning animals. Tap history for details.");
 }
 private boolean multi;

 private TextView league,level293,auto293,today293;
 private ProgressBar progress293;
 private long xp293;
 private boolean levelVerified311;
 private static final int HUNT_XP_STEP311=1000,HUNT_MAX_LEVEL311=50;
 private boolean autoEnabled293,expanded293;
 private int gravity293=Gravity.CENTER;
 private final long[] repeat293=new long[8];
 private int levelNumber293(){return 1+(int)Math.min(HUNT_MAX_LEVEL311-1,Math.max(0,xp293)/HUNT_XP_STEP311);}
 private int levelProgress311(){return levelNumber293()==HUNT_MAX_LEVEL311?HUNT_XP_STEP311:(int)(Math.max(0,xp293)%HUNT_XP_STEP311);}
 private boolean knownLevel311(){return practice||levelVerified311;}
 private void updateLevel293(){
  if(level293!=null){level293.setText(knownLevel311()?"Lv "+levelNumber293()+"/50":"Lv —/50");progress293.setProgress(knownLevel311()?levelProgress311():0);}
 }
 private String levelTier311(int lv){return lv<=10?"Bronze":lv<=20?"Silver":lv<=30?"Gold":lv<=40?"Platinum":"Crown";}
 private int levelColor311(int lv){return lv<=10?0xffd49b71:lv<=20?0xffc9e3f9:lv<=30?0xffffd45b:lv<=40?0xff8be9f0:0xffdca5ff;}
 private void showLevel293(){
  LinearLayout box=column311();ScrollView sc=new ScrollView(a);sc.setFillViewport(true);sc.addView(box);
  LinearLayout hero=card311();hero.setGravity(Gravity.CENTER);
  TextView current=text(knownLevel311()?"LEVEL "+levelNumber293()+" / 50":"LEVEL — / 50",26,0xffffdf82);current.setTypeface(null,android.graphics.Typeface.BOLD);hero.addView(current);
  hero.addView(text(knownLevel311()?levelTier311(levelNumber293()):"Waiting for verified server progression",14,Color.WHITE));
  ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(HUNT_XP_STEP311);bar.setProgress(knownLevel311()?levelProgress311():0);bar.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffd45b));hero.addView(bar,-1,dp(18));
  hero.addView(text(!knownLevel311()?"Progress appears after the Hunt server confirms it":levelNumber293()==50?"Maximum Hunt level reached":points311(levelProgress311())+" / 1,000 XP  •  Next level "+(levelNumber293()+1),12,0xffebdfff));
  hero.addView(text(practice?"Demo Hunt levels only • 1 XP per completed free test point":"Internal Hunt levels only • 1 XP per settled non-refunded free point played",11,0xffd9c7f9));box.addView(hero);
  if(practice)hero.addView(text("Your Hunt XP  "+points311(xp293)+" / 49,000",14,0xffffdf82));
  for(int start=1;start<=50;start+=10){
   box.addView(section311(levelTier311(start)+"  •  Levels "+start+"–"+(start+9),levelColor311(start)));
   for(int group=0;group<2;group++){
    LinearLayout row=new LinearLayout(a);
    for(int col=0;col<5;col++){
     final int lv=start+group*5+col;boolean reached=knownLevel311()&&levelNumber293()>=lv;boolean now=reached&&levelNumber293()==lv;
     LinearLayout badge=column311();badge.setGravity(Gravity.CENTER);badge.setPadding(dp(2),dp(5),dp(2),dp(5));badge.setBackground(bg(now?0xff6a497f:reached?0xff4e346c:0xff30224e,0xff1c1434,reached?levelColor311(lv):0xff675483,12));
     TextView n=text(String.valueOf(lv),19,reached?levelColor311(lv):0xffb8aacb);n.setTypeface(null,android.graphics.Typeface.BOLD);badge.addView(n,-1,dp(30));
     badge.addView(text(now?"Current":reached?"Reached":"Locked",10,reached?Color.WHITE:0xffb8aacb),-1,dp(24));badge.setContentDescription("Hunt level "+lv+", "+(now?"current":reached?"reached":"locked"));
     add(row,badge,70,1);badge.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Hunt Level "+lv).setMessage(levelTier311(lv)+" • "+points311((long)(lv-1)*HUNT_XP_STEP311)+" cumulative Hunt XP required. Internal progression; no external reward or cash value.").setPositiveButton("OK",null).show());
    }box.addView(row);
   }
  }
  panel("Hunt Levels",sc);
 }
 private void showRules293(){
  ScrollView scroll=new ScrollView(a);LinearLayout box=column311();scroll.addView(box);
  String[] title={"Select animals","Shared draw","Round result","Hunt levels"};
  String[] desc=practice?new String[]{"Select a point amount and tap one or more animals during the 25-second selection. Clear returns pending test points before the draw; 7 seconds for the draw, 5 seconds for the result. No recharge or cash.","All phones derive the same public demo result and seven-second draw from automatic UTC device time. The schedule continues when the app is closed.","An awarded amount is your selected points on the winning animal multiplied by its displayed multiplier. Net = award minus all placed points. HOT 1–4 ranks points placed this round by you and four practice bots. Ties follow board order. HOT does not predict the draw. Top 3 ranks round awards. Top 5 ranks total points won today (IST) against four practice bots on this phone. Any positive award counts as a win.","Levels 1–50 advance by completed local demo points. No real rewards, payments or global ranking."}:new String[]{"Use free Hunt points to select one or more animals during the 20-second selection period.","All Party rooms share the same seven-second draw and result. Entries close when the draw begins.","The shared pool determines awards. If the round is refunded, points are returned. Review past outcomes in Round History.","Levels 1–50 advance by cumulative completed, non-refunded free points. The server confirms progression."};
  for(int i=0;i<title.length;i++){LinearLayout card=card311();card.addView(section311(title[i],0xffffd680));TextView body=text(desc[i],13,0xffeaddff);body.setGravity(Gravity.START);card.addView(body);box.addView(card);}
  box.addView(text("Free game points only • no recharge, purchases, transfers or cash value",12,0xffffe2a3));panel("How to Play",scroll);
 }
 private void resize293(){if(dialog==null||dialog.getWindow()==null)return;android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();dialog.getWindow().setLayout(expanded293?dm.widthPixels:Math.min(dp(396),dm.widthPixels),-2);dialog.getWindow().setGravity(gravity293);}
 private TextView undo317,again317;
 private final java.util.ArrayDeque<long[]> steps317=new java.util.ArrayDeque<>();
 private void remember317(long[] extra){
  if(steps317.size()>=64)steps317.removeFirst();
  steps317.addLast(extra.clone());
 }
 private void repeatLast317(){
  if(!practice||!current()||!open||total!=0||demoReceipts313.isEmpty())return;
  final long id=round;
  Map<String,Object> last=demoReceipts313.get(0);
  if(!KingHuntReview315.isCompleted(num(last,"round",-1),demoClock313()))return;
  Object raw=last.get("amounts");
  if(!(raw instanceof java.util.List)||((java.util.List<?>)raw).size()!=8)return;
  long[] extra=new long[8];StringBuilder lines=new StringBuilder();
  for(int i=0;i<8;i++){
   Object value=((java.util.List<?>)raw).get(i);
   if(!(value instanceof Number))return;
   extra[i]=((Number)value).longValue();
   if(extra[i]>0)lines.append(name(i)).append("   ").append(points311(extra[i])).append("\n");
  }
  long cost=KingHuntPlay314.total(extra);
  if(cost<=0||cost>balance){Toast.makeText(a,"Not enough demo points",Toast.LENGTH_SHORT).show();return;}
  new AlertDialog.Builder(a).setTitle("Repeat last played round?")
   .setMessage(lines.toString()+"\nTotal "+points311(cost)+" demo points • this round only")
   .setNegativeButton("Cancel",null).setPositiveButton("Repeat",(d,w)->{
    if(!current()||!practice||round!=id||total!=0||!KingHuntReview315.canEdit(demoClock313(),id,localWin>=0,lockedRound315)){
     Toast.makeText(a,"Round or picks changed • nothing repeated",Toast.LENGTH_SHORT).show();return;
    }
    allocation=extra;try{call("pick",-2);}finally{allocation=null;}
   }).show();
 }
 private void autoToggle293(){if(!practice)return;if(autoEnabled293){autoEnabled293=false;auto293.setText("Auto");return;}if(total==0||!open){Toast.makeText(a,"Place a test pick first",Toast.LENGTH_SHORT).show();return;}final long autoRound317=round;new AlertDialog.Builder(a).setTitle("Repeat demo picks?").setMessage("Repeat the selected free test amounts next round while Hunt is open. Tap Auto again to stop. No real wallet is used.").setNegativeButton("Cancel",null).setPositiveButton("Start",(d,w)->{if(current()&&open&&total>0&&autoRound317==round&&KingHuntReview315.canEdit(demoClock313(),round,localWin>=0,lockedRound315)){System.arraycopy(bets,0,repeat293,0,8);autoEnabled293=true;auto293.setText("Auto ON");}}).show();}


 private java.util.List<?> leaders=java.util.Collections.emptyList();
 private java.util.List<?> latestPodium=java.util.Collections.emptyList();
 private Map<?,?> latestRound311=java.util.Collections.emptyMap(),previousDay311=java.util.Collections.emptyMap();
 private java.util.List<?> bonuses311=java.util.Collections.emptyList(),myRounds311=java.util.Collections.emptyList();
 private boolean liveData311;
 private long playerCount,todayWon,todayPlayed;
 private AlertDialog detail;
 private ScrollView detailScroll312;
 private String detailTitle312="",detailFingerprint312="";
 private TextView detailSync312;
 private long lastSync312,nextAttempt312,historyRequest312=-1,myRank312=-1;
 private boolean connected312,hasOlder312,archiveStarted312,olderSupported312;
 private int failureCount312,historyFilter312;
 private int historyAnimal315=-1,myFilter315;
 private long lockedRound315=-1;
 private final java.util.ArrayList<Map<?,?>> archive312=new java.util.ArrayList<>();
 private String syncText312(){
  return practice?"SYNCED DEMO • automatic phone time • no billing":connected312?"Live server • "+stamp311(lastSync312)+" IST":lastSync312>0?"Reconnecting • showing last verified data":"Connecting to shared Hunt server…";
 }
 private void requestHistory312(long before){
  if(practice){
   if(before>0){java.util.List<Map<?,?>> older=demoPage313(before);archiveStarted312=true;retainArchive312(older);hasOlder312=!older.isEmpty()&&num(older.get(older.size()-1),"round",0)>KingHuntDemo313.FIRST_ROUND;}
   else {rankRound319=Long.MIN_VALUE;demoRank313();demoHistory313(true);}
   if(detail!=null&&detail.isShowing()){String title=detailTitle312;if(title.equals("Round History"))historySheet();else if(title.equals("Daily Hunt Ranking"))showLeague();else if(title.equals("Yesterday’s ranking"))showLeague311(true);else if(title.startsWith("My Rounds"))showRounds();else if(title.equals("Hunt Levels"))showLevel293();}
   return;
  }
  if(!current())return;
  historyRequest312=before;nextAttempt312=0;
  if(detailSync312!=null)detailSync312.setText("Refreshing from shared server…");
  if(!busy)call("view",-1);
 }
 private java.util.List<Map<?,?>> combinedHistory312(){
  java.util.LinkedHashMap<String,Map<?,?>> all=new java.util.LinkedHashMap<>();
  for(Map<?,?> r:historyRows311(recentRows))all.put(historyKey312(r),r);
  for(Map<?,?> r:archive312)all.putIfAbsent(historyKey312(r),r);
  java.util.ArrayList<Map<?,?>> sorted=new java.util.ArrayList<>(all.values());
  sorted.sort((x,y)->Long.compare(num(y,"endedAt",0),num(x,"endedAt",0)));return sorted;
 }
 private void retainArchive312(java.util.List<Map<?,?>> rows){
  java.util.LinkedHashMap<String,Map<?,?>> unique=new java.util.LinkedHashMap<>();
  for(Map<?,?> r:archive312)unique.put(historyKey312(r),r);
  for(Map<?,?> r:rows)unique.put(historyKey312(r),r);
  archive312.clear();archive312.addAll(unique.values());
 }
 private String historyKey312(Map<?,?> row){return (Boolean.TRUE.equals(row.get("legacy"))?"old:":"live:")+num(row,"round",-1);}
 private boolean historyMatch312(Map<?,?> r){
  if(practice)return KingHuntReview315.matches((int)num(r,"winner",-1),historyAnimal315,historyFilter312,r.containsKey("myAward"),num(r,"myStake",0),num(r,"myAward",0));
  return historyFilter312==0||historyFilter312==1&&num(r,"winners",0)>0||historyFilter312==2&&Boolean.TRUE.equals(r.get("refund"))&&num(r,"participants",0)>0||historyFilter312==3&&r.containsKey("participants")&&num(r,"participants",0)==0||historyFilter312==4&&r.containsKey("myAward");
 }
 private String fingerprint312(String title){
  if(title.equals("Round History"))return recentRows.toString()+archive312+hasOlder312+historyFilter312+":"+historyAnimal315+connected312;
  if(title.equals("Daily Hunt Ranking"))return leaders.toString()+todayPlayed+":"+todayWon+":"+playerCount+":"+myRank312+connected312;
  if(title.equals("Yesterday’s ranking"))return previousDay311.toString()+connected312;
  if(title.equals("My Bonuses"))return bonuses311.toString()+connected312;
  if(title.equals("My picks"))return round+":"+java.util.Arrays.toString(bets)+":"+balance+":"+localWin;
  if(title.startsWith("My Rounds"))return myRounds311.toString()+round+":"+total+":"+myFilter315+connected312;
  if(title.equals("Hunt Levels"))return xp293+":"+levelVerified311+":"+connected312;
  return "";
 }
 private void refreshVisible312(){
  if(detail==null||!detail.isShowing())return;
  if(detailSync312!=null)detailSync312.setText(syncText312());
  String next=fingerprint312(detailTitle312);
  if(next.equals(detailFingerprint312)||next.isEmpty())return;
  switch(detailTitle312){
   case "Round History":historySheet();break;
   case "Daily Hunt Ranking":showLeague311(false);break;
   case "Yesterday’s ranking":showLeague311(true);break;
   case "My Bonuses":showBonuses311();break;
   case "My picks":if(localWin>=0)roundDetail311(demoRound313(localRound));else showPickSummary318();break;
   case "My Rounds • Latest 50":showRounds();break;
   case "Hunt Levels":showLevel293();break;
  }
 }
 private String shortName(Map<?,?> info){
  Object raw=info.get("name");String value=raw==null?"Player":String.valueOf(raw);
  int at=value.lastIndexOf(" · ");return Boolean.TRUE.equals(info.get("mine"))?value:at>0?value.substring(0,at):value;
 }
 private FrameLayout portrait(Map<?,?> info,int size,int rim){
  FrameLayout frame=new FrameLayout(a);
  frame.setBackground(bg(rim,0xff382160,rim,size));frame.setPadding(dp(2),dp(2),dp(2),dp(2));
  String who=shortName(info);
  String initial=practice&&who.startsWith("Bot ")&&who.length()>4?who.substring(4,5):who.isEmpty()?"★":who.substring(0,who.offsetByCodePoints(0,1));
  TextView letter=text(initial,size/3,Color.WHITE);
  letter.setBackground(bg(0xff6840ba,0xff21164a,rim,size));frame.addView(letter,-1,-1);
  ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.CENTER_CROP);
  image.setBackground(bg(0xff593581,0xff24144d,rim,size));
  image.setClipToOutline(true);image.setContentDescription(who);
  frame.addView(image,-1,-1);
  String url=info.get("photo") instanceof String?(String)info.get("photo"):"";
  if(url.isEmpty())image.setVisibility(View.GONE);
  else{
   image.setBackground(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
   image.setOutlineProvider(new android.view.ViewOutlineProvider(){
    @Override public void getOutline(View v,android.graphics.Outline outline){
     outline.setOval(0,0,v.getWidth(),v.getHeight());
    }
   });
   KingProfileImages10068.load(a,image,letter,url);
  }
  return frame;
 }
 private AlertDialog panel(String title,View contents){
  int scrollY=detail!=null&&detail.isShowing()&&title.equals(detailTitle312)&&detailScroll312!=null?detailScroll312.getScrollY():0;
  if(detail!=null)detail.dismiss();
  detailTitle312=title;detailFingerprint312=fingerprint312(title);
  detailScroll312=contents instanceof ScrollView?(ScrollView)contents:null;
  LinearLayout shell=new LinearLayout(a);shell.setOrientation(LinearLayout.VERTICAL);
  shell.setBackground(bg(0xff35234e,0xff18132e,0xffa47cca,18));shell.setPadding(dp(12),dp(10),dp(12),dp(12));
  LinearLayout heading=new LinearLayout(a);
  TextView back=text("‹ Back",14,0xff482049);
  back.setBackground(bg(0xffffea87,0xffffab2e,0xffffdf95,17));
  add(heading,back,36,1);add(heading,text(title,16,Color.WHITE),36,2.6f);
  shell.addView(heading);
  detailSync312=text(syncText312(),11,0xffd9c7ec);detailSync312.setSingleLine(true);detailSync312.setOnClickListener(v->requestHistory312(0));shell.addView(detailSync312);
  shell.addView(contents,new LinearLayout.LayoutParams(-1,0,1));
  AlertDialog screen=new AlertDialog.Builder(a).setView(shell).create();
  detail=screen;back.setOnClickListener(v->screen.dismiss());screen.show();
  android.view.Window win=screen.getWindow();
  if(win!=null){
   android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();
   win.setBackgroundDrawableResource(android.R.color.transparent);
   win.setLayout(Math.min(dp(396),dm.widthPixels-dp(12)),Math.min(dp(650),(int)(dm.heightPixels*.83f)));
   win.setGravity(Gravity.CENTER);
  }
  if(detailScroll312!=null&&scrollY>0){ScrollView saved=detailScroll312;saved.post(()->saved.scrollTo(0,scrollY));}
  return screen;
 }
 private LinearLayout column311(){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);return l;}
 private LinearLayout card311(){LinearLayout l=column311();l.setPadding(dp(10),dp(9),dp(10),dp(9));l.setBackground(bg(0xff493260,0xff251b41,0xff785492,13));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));l.setLayoutParams(lp);return l;}
 private TextView section311(String value,int color){TextView t=text(value,15,color);t.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);t.setTypeface(null,android.graphics.Typeface.BOLD);t.setPadding(dp(4),dp(9),dp(4),dp(4));return t;}
 private String points311(long value){return java.text.NumberFormat.getIntegerInstance(new java.util.Locale("en","IN")).format(value);}
 private String stamp311(long time){
  if(time<=0)return "Time unavailable";
  java.text.SimpleDateFormat sdf=new java.text.SimpleDateFormat("dd MMM • hh:mm:ss a",java.util.Locale.US);sdf.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Kolkata"));return sdf.format(new java.util.Date(time));
 }
 private TextView smallAction311(String label,Runnable action){TextView v=text(label,13,0xffffe5a1);v.setBackground(bg(0xff58367f,0xff2d204f,0xff9d78ba,10));v.setOnClickListener(x->action.run());return v;}
 private String signedPoints311(long value){return (value>0?"+":"")+points311(value);}
 private void stat311(LinearLayout row,String title,String value,int color){
  LinearLayout tile=card311();tile.setGravity(Gravity.CENTER);tile.addView(text(title,11,0xffd7c7ec));TextView n=text(value,16,color);n.setTypeface(null,android.graphics.Typeface.BOLD);n.setSingleLine(true);n.setAutoSizeTextTypeUniformWithConfiguration(10,16,1,android.util.TypedValue.COMPLEX_UNIT_SP);tile.addView(n);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);row.addView(tile,lp);
 }
 private LinearLayout rankingRow311(Map<?,?> item,int rank,boolean paid,boolean yesterday){
  int accent=rank==1?0xffffd56b:rank==2?0xffcce5ff:rank==3?0xffe3ab80:0xffc6acf2;
  LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(7),dp(8),dp(7),dp(8));row.setBackground(bg(rank<=5?0xff503465:0xff36254c,0xff211831,rank==1?accent:0xff72548b,12));
  TextView number=text(Boolean.TRUE.equals(item.get("mine"))?"#"+rank:String.valueOf(rank),18,accent);number.setTypeface(null,android.graphics.Typeface.BOLD);row.addView(number,dp(34),dp(48));
  if(Boolean.TRUE.equals(item.get("mine")))row.setBackground(bg(0xff245574,0xff211634,0xffffd96a,12));
  row.addView(portrait(item,42,accent),dp(42),dp(42));
  LinearLayout who=column311();TextView name=text(shortName(item),14,Color.WHITE);name.setSingleLine(true);name.setEllipsize(android.text.TextUtils.TruncateAt.END);name.setGravity(Gravity.START);name.setTypeface(null,android.graphics.Typeface.BOLD);who.addView(name);
  TextView wins=text(points311(num(item,"wins",0))+" wins",11,0xffd5c7e6);wins.setGravity(Gravity.START);who.addView(wins);
  LinearLayout.LayoutParams info=new LinearLayout.LayoutParams(0,-2,1);info.setMargins(dp(7),0,0,0);row.addView(who,info);
  if(rank<=5){LinearLayout bonus=column311();TextView amount=text(!practice&&yesterday&&!paid?"Pending":points311(num(item,"bonus",0)),15,accent);amount.setSingleLine(true);amount.setAutoSizeTextTypeUniformWithConfiguration(8,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);amount.setTypeface(null,android.graphics.Typeface.BOLD);bonus.addView(amount);bonus.addView(text(practice?"Points won":paid?"Credited":yesterday?"Not settled":"Est. bonus",10,0xffd8c5ec));row.addView(bonus,dp(88),-2);}
  LinearLayout.LayoutParams margins=new LinearLayout.LayoutParams(-1,-2);margins.setMargins(0,dp(3),0,dp(3));row.setLayoutParams(margins);return row;
 }
 private LinearLayout topStage312(java.util.List<Map<?,?>> verified,boolean paid,boolean yesterday){
  LinearLayout stage=new LinearLayout(a);stage.setGravity(Gravity.BOTTOM);stage.setPadding(dp(3),dp(7),dp(3),dp(7));stage.setBackground(bg(0xff334b61,0xff20283d,0xffd2ab6a,15));
  for(int rank:new int[]{2,1,3}){
   boolean filled=rank<=verified.size();Map<?,?> entry=filled?verified.get(rank-1):java.util.Collections.emptyMap();
   int rim=rank==1?0xffffd56b:rank==2?0xffd0eaff:0xffe8b091;
   int avatar=rank==1?62:48;LinearLayout tile=column311();tile.setGravity(Gravity.CENTER);tile.setPadding(dp(2),dp(4),dp(2),dp(6));tile.setBackground(bg(rank==1?0xff81582e:0xff4a3764,0xff302144,rim,11));
   TextView badge=text((rank==1?"♛  1":"#"+rank)+(Boolean.TRUE.equals(entry.get("mine"))?" • You":""),rank==1?17:14,rim);badge.setTypeface(null,android.graphics.Typeface.BOLD);tile.addView(badge);
   if(filled)tile.addView(portrait(entry,avatar,rim),dp(avatar),dp(avatar));else{TextView empty=text("—",25,rim);empty.setBackground(bg(0xff49325c,0xff2b2045,rim,avatar));tile.addView(empty,dp(avatar),dp(avatar));}
   TextView name=text(filled?shortName(entry):"Unoccupied",12,Color.WHITE);name.setSingleLine(true);name.setEllipsize(android.text.TextUtils.TruncateAt.END);tile.addView(name,-1,dp(24));
   tile.addView(text(filled?points311(num(entry,"wins",0))+" wins":"—",11,0xffe0d0f4),-1,dp(22));
   TextView bonus=text(!filled?"—":!practice&&yesterday&&!paid?"Pending":points311(num(entry,"bonus",0)),15,rim);bonus.setSingleLine(true);bonus.setAutoSizeTextTypeUniformWithConfiguration(9,15,1,android.util.TypedValue.COMPLEX_UNIT_SP);bonus.setTypeface(null,android.graphics.Typeface.BOLD);tile.addView(bonus,-1,dp(24));tile.addView(text(practice?"Points won":yesterday?(paid?"Credited":"Not settled"):"Est. bonus",10,0xffdfcee9),-1,dp(23));
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),rank==1?0:dp(14),dp(2),0);stage.addView(tile,lp);
  }
  return stage;
 }
 private void showLeague(){showLeague311(false);}
 private void showLeague311(boolean yesterday){
  LinearLayout box=column311();ScrollView scroll=new ScrollView(a);scroll.setFillViewport(true);scroll.addView(box);
  LinearLayout nav=new LinearLayout(a);add(nav,smallAction311("Today",()->showLeague311(false)),39,1);add(nav,smallAction311("Yesterday",()->showLeague311(true)),39,1);if(practice)add(nav,smallAction311("My rounds",()->showRounds()),39,1);else add(nav,smallAction311("My bonuses",()->showBonuses311()),39,1);box.addView(nav);
  java.util.List<?> ranking=yesterday&&previousDay311.get("top") instanceof java.util.List?(java.util.List<?>)previousDay311.get("top"):yesterday?java.util.Collections.emptyList():leaders;
  boolean paid=yesterday&&Boolean.TRUE.equals(previousDay311.get("paid"));
  if(practice){LinearLayout header=card311();header.addView(section311(yesterday?"Yesterday’s Top 5":"Today’s Top 5",0xffffd77c));header.addView(text("DEMO TOP 5 • You and four practice bots • This phone only",12,0xffd7c7ec));box.addView(header);}
  if(!yesterday){
   LinearLayout stats=new LinearLayout(a);stat311(stats,"Played",points311(todayPlayed),Color.WHITE);stat311(stats,"Won",points311(todayWon),0xffffda80);stat311(stats,"Net",signedPoints311(todayWon-todayPlayed),todayWon>=todayPlayed?0xff9be9ba:0xffffa7b0);box.addView(stats);
   box.addView(text(practice?"Ranked by points won • Resets at midnight IST":!liveData311?"Waiting for server ranking":points311(playerCount)+" ranked players • By settled points played",12,0xffdfd0f2));
   box.addView(text(practice?(myRank312>0?player319+"  •  Your rank #"+myRank312+"  •  "+wins319+" wins":"Win a round to enter today’s Top 5"):myRank312>0?"Your rank: "+myRank312:myRank312<0?"Your rank: Awaiting server update":"Your rank: Not in Top 50 yet",13,0xffffe0a1));
   box.addView(smallAction311("Refresh ranking",()->requestHistory312(0)), -1,dp(34));
  }else box.addView(text(practice?String.valueOf(previousDay311.get("day"))+" • IST":previousDay311.isEmpty()?"No previous-day ranking available":String.valueOf(previousDay311.get("day"))+" • "+(paid?"Bonuses credited":"Settlement pending"),12,0xffdfd0f2));
  box.addView(section311("Top 5",0xffffd577));
  java.util.ArrayList<Map<?,?>> verified=new java.util.ArrayList<>();for(Object obj:ranking)if(obj instanceof Map)verified.add((Map<?,?>)obj);
  if(!verified.isEmpty())box.addView(topStage312(verified,paid,yesterday));
  for(int rank=verified.isEmpty()?1:4;rank<=5;rank++){if(rank<=verified.size())box.addView(rankingRow311(verified.get(rank-1),rank,paid,yesterday));else{
   LinearLayout empty=card311();empty.setOrientation(LinearLayout.HORIZONTAL);empty.setGravity(Gravity.CENTER_VERTICAL);empty.addView(text(String.valueOf(rank),18,rank==1?0xffffd56b:0xffbca5db),dp(35),dp(46));TextView vacant=text(practice||liveData311?"Unoccupied":"Awaiting server",13,0xffcbbadd);vacant.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);empty.addView(vacant,new LinearLayout.LayoutParams(0,dp(46),1));empty.addView(text("—",14,0xffcbbadd),dp(60),dp(46));box.addView(empty);
  }}
  if(verified.size()>5){box.addView(section311("Ranks 6–50",0xffd7c3ff));for(int rank=6;rank<=Math.min(50,verified.size());rank++)box.addView(rankingRow311(verified.get(rank-1),rank,paid,yesterday));}
  if(verified.isEmpty())box.addView(text(practice||liveData311?"No completed ranked rounds yet":"Waiting for verified server data",14,0xffe6d8fa));
  box.addView(text(practice?"Demo points only • No real prizes or bonuses.":yesterday?"Free Hunt points only":"Top 5 bonuses are estimated until daily settlement (IST). Free Hunt points only.",11,0xffcfc0e2));
  panel(yesterday?"Yesterday’s ranking":"Daily Hunt Ranking",scroll);
 }
 private void showBonuses311(){
  ScrollView scroll=new ScrollView(a);LinearLayout list=column311();scroll.addView(list);
  list.addView(section311("Daily bonuses",0xffffdc7a));
  for(Object o:bonuses311)if(o instanceof Map){Map<?,?> b=(Map<?,?>)o;LinearLayout card=card311();card.addView(section311(String.valueOf(b.get("day"))+" • Rank "+num(b,"rank",0),0xffffd77c));card.addView(text("+"+points311(num(b,"amount",0))+" Hunt points • Credited",16,Color.WHITE));list.addView(card);}
  if(bonuses311.isEmpty())list.addView(text(practice?"Demo mode does not credit daily leaderboard bonuses":"No credited daily bonuses yet",14,0xffe7d9fa));
  list.addView(smallAction311("Back to daily ranking",()->showLeague()));panel("My Bonuses",scroll);
 }
 private LinearLayout podiumView(boolean large){return podiumView311(large,latestPodium);}
 private LinearLayout podiumView311(boolean large,java.util.List<?> podium){
  LinearLayout stage=new LinearLayout(a);stage.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  stage.setBackground(bg(0xff28384e,0xff19243b,0xffc2a16c,15));
  for(int place:new int[]{1,0,2}){
   Object raw=place<podium.size()?podium.get(place):null;
   boolean occupied=raw instanceof Map;
   Map<?,?> info=occupied?(Map<?,?>)raw:java.util.Collections.emptyMap();
   int rim=place==0?0xffffd354:place==1?0xffd9eaff:0xffffae83;
   int size=large?(place==0?76:60):practice?(place==0?52:42):(place==0?43:35);
   LinearLayout slot=new LinearLayout(a);slot.setOrientation(LinearLayout.VERTICAL);slot.setGravity(Gravity.CENTER);
   slot.addView(text("Top "+(place+1)+(Boolean.TRUE.equals(info.get("mine"))?" • You":""),large?15:11,rim));
   if(practice&&place==0)slot.addView(text("♛",22,rim),-1,dp(25));
   if(occupied)slot.addView(portrait(info,size,rim),dp(size),dp(size));
   else {TextView vacant=text("—",size/2,rim);vacant.setBackground(bg(0xff392365,0xff21144b,rim,size));slot.addView(vacant,dp(size),dp(size));}
   TextView who=text(occupied?shortName(info):"No winner",large?13:10,Color.WHITE);
   who.setSingleLine(true);who.setEllipsize(android.text.TextUtils.TruncateAt.END);slot.addView(who,-1,dp(large?23:17));
   TextView amount=text(occupied?points311(num(info,"award",0))+" pts":"—",large?15:11,0xffffed94);
   amount.setSingleLine(true);amount.setAutoSizeTextTypeUniformWithConfiguration(8,large?15:11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   slot.addView(amount,-1,dp(large?30:21));
   stage.addView(slot,new LinearLayout.LayoutParams(0,-2,1));
  }
  return stage;
 }
 private void winnersSheet(){
  if(!latestRound311.isEmpty()){roundDetail311(latestRound311);return;}
  ScrollView scroll=new ScrollView(a);LinearLayout empty=column311();scroll.addView(empty);empty.addView(text("Waiting for a verified completed round",16,0xffe4d7f7));empty.addView(smallAction311("Round history",()->historySheet()));panel("Round Winners",scroll);
 }
 private String leaderboard="Loading…";
 private String factor(int i){return practice&&KingHuntPlay314.multiplier(i)>0?" ×"+KingHuntPlay314.multiplier(i):"";}
 private String rows(Object input,boolean daily){
  StringBuilder out=new StringBuilder();int rank=0;
  if(input instanceof java.util.List)for(Object item:(java.util.List<?>)input){
   if(!(item instanceof Map))continue;
   Map<?,?> row=(Map<?,?>)item;
   out.append("#").append(++rank).append("  ").append(row.get("name"));
   if(row.containsKey("wins"))out.append("  •  ").append(num(row,"wins",0)).append(" wins");
   out.append("\n\n");
  }
  return out.toString();
 }
 private void readLeague(Map<?,?> m){
  java.util.Arrays.fill(ranks,0);
  if(m.get("hot") instanceof java.util.List){
   int rank=0;
   for(Object o:(java.util.List<?>)m.get("hot")){
    if(!(o instanceof Number)||rank>=4)break;
    int i=((Number)o).intValue();if(i>=0&&i<8&&ranks[i]==0)ranks[i]=++rank;
   }
  }
  leaders=m.get("top") instanceof java.util.List?(java.util.List<?>)m.get("top"):java.util.Collections.emptyList();
  todayWon=num(m,"todayWon",0);todayPlayed=num(m,"todayPlayed",0);playerCount=num(m,"playerCount",0);
  liveData311=true;myRank312=num(m,"myRank",-1);previousDay311=m.get("previous") instanceof Map?(Map<?,?>)m.get("previous"):java.util.Collections.emptyMap();bonuses311=m.get("gifts") instanceof java.util.List?(java.util.List<?>)m.get("gifts"):java.util.Collections.emptyList();
  Object xp=m.get("huntXp");levelVerified311=xp instanceof Number&&((Number)xp).longValue()>=0;if(levelVerified311)xp293=Math.min(49000,((Number)xp).longValue());updateLevel293();
  leaderboard="Today • Won "+todayWon+" • Played "+todayPlayed+" • Net "+(todayWon-todayPlayed)+"\n";
  if(m.containsKey("ownerToday"))leaderboard+="Owner share today: "+num(m,"ownerToday",0)+"  •  Volume: "+num(m,"volumeToday",0)+"\n\n";

  if(m.get("previous") instanceof Map){
   Map<?,?> past=(Map<?,?>)m.get("previous");
   leaderboard+="\nYesterday • "+(Boolean.TRUE.equals(past.get("paid"))?"credited":"processing")+"\n";
   if(past.containsKey("owner"))leaderboard+="Owner share: "+num(past,"owner",0)+"\n";
   leaderboard+=rows(past.get("top"),true);
  }
  leaderboard+="\nMy daily gifts\n";
  if(m.get("gifts") instanceof java.util.List)for(Object item:(java.util.List<?>)m.get("gifts")){
   Map<?,?> gift=(Map<?,?>)item;
   leaderboard+=gift.get("day")+"   #"+num(gift,"rank",0)+"   +"+num(gift,"amount",0)+" 💎\n";
  }
 }

 private TextView batch;
 private final java.util.ArrayList<String> receipts=new java.util.ArrayList<>();
 private String receipt(long id,int win,long paid,long credit,long[] amounts){
  StringBuilder row=new StringBuilder("#"+id+"   "+name(win)+factor(win)+"\n");
  for(int i=0;i<8;i++)if(amounts[i]>0)row.append(name(i)).append(" ").append(amounts[i]).append("   ");
  long net=credit-paid;
  return row+"\nPlaced "+paid+"   •   Won "+credit+"   •   Net "+(net>0?"+":"")+net;
 }
 private java.util.List<Map<?,?>> sortedReceipts312(){
  java.util.ArrayList<Map<?,?>> sorted=new java.util.ArrayList<>();java.util.HashSet<Long> seen=new java.util.HashSet<>();
  for(Object o:myRounds311)if(o instanceof Map){Map<?,?> r=(Map<?,?>)o;long id=num(r,"round",-1);if(id>=0&&seen.add(id))sorted.add(r);}
  sorted.sort((x,y)->Long.compare(num(y,"round",0),num(x,"round",0)));return sorted;
 }
 private void showPickSummary318(){
  if(!practice||!current())return;
  ScrollView scroll=new ScrollView(a);
  LinearLayout sheet=column311();scroll.addView(sheet);
  sheet.addView(section311("Round #"+points311(KingHuntPlay314.publicRound(round)),0xffffe694));
  sheet.addView(text("Placed "+points311(total)+"  •  Remaining "+points311(balance),14,Color.WHITE));
  if(total==0)sheet.addView(text("Tap an animal or use Split to choose different amounts.",13,0xffd7ebff));
  for(int i=0;i<8;i++)if(bets[i]>0){
   LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);
   row.addView(animalImage(i),dp(39),dp(39));
   long award=KingHuntPlay314.award(balance,bets,i);
   add(row,text(name(i)+" ×"+KingHuntPlay314.multiplier(i)+"\n"+points311(bets[i]),12,Color.WHITE),52,1);
   add(row,text("If drawn\n"+points311(award),12,0xffffd888),52,1);
   add(row,text("Net\n"+signedPoints311(award-total),12,award>=total?0xff95f4ce:0xffffafc7),52,1);
   sheet.addView(row);
  }
  sheet.addView(text("Demo points only. Net includes every pick in this round. An unselected animal returns zero.",12,0xffdec9ff));
  panel("My picks",scroll);
 }
 private void showRounds(){
  ScrollView scroll=new ScrollView(a);LinearLayout list=column311();scroll.addView(list);
  LinearLayout nav=new LinearLayout(a);add(nav,smallAction311("Round history",()->historySheet()),38,1);add(nav,smallAction311("Refresh",()->requestHistory312(0)),38,1);list.addView(nav);
  if(total>0&&(!practice||localWin<0)){
   LinearLayout pending=card311();pending.addView(section311("Current round • "+(open?"Picks accepted":"Awaiting settlement"),0xffffdc86));
   pending.addView(text(points311(total)+" points placed",15,Color.WHITE));
   LinearLayout picks=new LinearLayout(a);for(int i=0;i<8;i++)if(bets[i]>0){LinearLayout cell=column311();cell.setGravity(Gravity.CENTER);cell.addView(animalImage(i),dp(26),dp(26));cell.addView(text(points311(bets[i]),10,Color.WHITE));add(picks,cell,52,1);}pending.addView(picks);list.addView(pending);
  }
  java.util.List<Map<?,?>> records=sortedReceipts312();
   if(practice){
    long played=0,awarded=0;for(Map<?,?> entry:records){played+=num(entry,"stake",0);awarded+=num(entry,"award",0);}
    list.addView(section311("Your last "+records.size()+" completed picks",0xffffd57a));
    LinearLayout stats=new LinearLayout(a);stat311(stats,"Placed",points311(played),Color.WHITE);stat311(stats,"Award",points311(awarded),0xffffda80);stat311(stats,"Net",signedPoints311(awarded-played),awarded>=played?0xff9be9ba:0xffffa7b0);list.addView(stats);
    int up318=0,down318=0,even318=0;
    for(Map<?,?> record:records){
     long diff=num(record,"award",0)-num(record,"stake",0);
     if(diff>0)up318++;else if(diff<0)down318++;else even318++;
    }
    list.addView(text("Gain "+up318+"   •   Loss "+down318+"   •   Even "+even318,13,0xffcdefff));
    LinearLayout filters=new LinearLayout(a);String[] kinds={"All","Net gain","Net loss","Even"};
    for(int i=0;i<kinds.length;i++){final int choice=i;TextView tab=smallAction311(kinds[i],()->{myFilter315=choice;showRounds();});if(myFilter315==i)tab.setBackground(bg(0xff94612c,0xff523d56,0xffffdc89,9));add(filters,tab,38,1);}list.addView(filters);
   }
   int visible315=0;
   for(Object o:records)if(o instanceof Map){
   Map<?,?> entry=(Map<?,?>)o;int win=(int)num(entry,"winner",-1);if(win<0||win>=8)continue;
   long stake=num(entry,"stake",0),award=num(entry,"award",0);boolean refund=Boolean.TRUE.equals(entry.get("refund"));
    if(practice&&!KingHuntReview315.netMatches(myFilter315,stake,award))continue;visible315++;
   LinearLayout card=card311(),head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);
   head.addView(animalImage(win),dp(43),dp(43));LinearLayout title=column311();title.addView(section311(name(win)+factor(win)+(refund?" • Returned":practice?" • "+KingHuntReview315.netLabel(stake,award):award>0?" • Won":" • No win"),refund?0xffb4dbff:award>0?0xffffdf83:0xffe2d1f2));title.addView(text((practice?"#"+points311(KingHuntPlay314.publicRound(num(entry,"round",0)))+" • ":"")+stamp311(num(entry,"endedAt",0)),11,0xffcdbde4));head.addView(title,new LinearLayout.LayoutParams(0,-2,1));card.addView(head);
   LinearLayout stats=new LinearLayout(a);stat311(stats,"Placed",points311(stake),Color.WHITE);stat311(stats,refund?"Returned":"Award",points311(award),0xffffdb82);stat311(stats,"Net",signedPoints311(award-stake),award>=stake?0xffa5edc5:0xffffa7b0);card.addView(stats);
   Object amounts=entry.get("amounts");
   if(amounts instanceof java.util.List){java.util.List<?> ap=(java.util.List<?>)amounts;LinearLayout picks=null;int shown=0;for(int i=0;i<8&&i<ap.size();i++){
    Object v=ap.get(i);if(!(v instanceof Number)||((Number)v).longValue()<=0)continue;
    if(shown++%4==0){picks=new LinearLayout(a);card.addView(picks);}
    LinearLayout choice=column311();choice.setGravity(Gravity.CENTER);choice.addView(animalImage(i),dp(33),dp(33));choice.addView(text(points311(((Number)v).longValue()),12,0xfff5e1ba));add(picks,choice,56,1);
   }}
   if(practice)card.setOnClickListener(v->roundDetail311(demoRound313(num(entry,"round",0))));list.addView(card);
   }
   if(practice&&!records.isEmpty()&&visible315==0)list.addView(text("No personal rounds match this filter",14,0xffe6d7fa));
   if(myRounds311.isEmpty())list.addView(text(practice||liveData311?"No completed picks yet":"Waiting for your server records",15,0xffe2d5f8));
  if(practice&&!receipts.isEmpty()){list.addView(section311("Earlier local-only test receipts",0xffd4baf2));for(String row:receipts){LinearLayout item=card311();item.addView(text(row,13,Color.WHITE));list.addView(item);}}
  panel("My Rounds • Latest 50",scroll);
 }
 private boolean split,sending;
 private TextView splitButton;
 private AlertDialog editor;
 private long[] allocation;
 private void editAmounts(){
  if(!current()||busy||!open||serverNow()>=deadline)return;
  final long id=round,before=total;
  LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
  TextView summary=text("",15,Color.WHITE);summary.setBackgroundColor(0xff43226d);box.addView(summary);
  ScrollView sc=new ScrollView(a);
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(LinearLayout.VERTICAL);
  sc.addView(rows);box.addView(sc,new LinearLayout.LayoutParams(-1,-2,1));
  EditText[] inputs=new EditText[8];
  for(int i=0;i<8;i++){
   LinearLayout line=new LinearLayout(a);line.setGravity(Gravity.CENTER_VERTICAL);
   line.addView(text(name(i)+factor(i),15,0xff412563),new LinearLayout.LayoutParams(0,-2,1));
   EditText field=new EditText(a);inputs[i]=field;field.setHint("0");
   field.setContentDescription(name(i)+" additional free points");
   field.setSingleLine(true);field.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
   line.addView(field,new LinearLayout.LayoutParams(0,-2,1));rows.addView(line);
  }
  editor=new AlertDialog.Builder(a).setTitle("Add amounts • leave unused rows blank")
   .setView(box).setNegativeButton("Cancel",null).setNeutralButton("Clear",null)
   .setPositiveButton("Place",null).create();
  final AlertDialog sheet=editor;
  sheet.show();
  sheet.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  sheet.getWindow().setLayout(-1,(int)(a.getResources().getDisplayMetrics().heightPixels*.82));
  long[] entries=new long[8];
  Runnable check=new Runnable(){
   public void run(){
    h.removeCallbacks(this);
    if(!sheet.isShowing())return;
    if(!current()||round!=id||total!=before||!open||serverNow()>=deadline){
     sheet.dismiss();Toast.makeText(a,"Round changed • nothing added",Toast.LENGTH_SHORT).show();return;
    }
    long sum=0;boolean ok=true;
    for(int i=0;i<8;i++){
     String raw=inputs[i].getText().toString();
     try{entries[i]=raw.isEmpty()?0:Long.parseLong(raw);}
     catch(NumberFormatException ex){ok=false;break;}
     if(entries[i]<0||entries[i]>balance-sum){ok=false;break;}
     sum+=entries[i];
    }
    summary.setText(((deadline-serverNow()+999)/1000)+" s  •  "+(ok?"Place "+sum+"  •  Left "+(balance-sum):"Check amounts • balance "+balance));
    sheet.getButton(-1).setEnabled(ok&&sum>0&&!busy);
    h.postDelayed(this,250);
   }
  };
  sheet.setOnDismissListener(d->{h.removeCallbacks(check);if(editor==sheet)editor=null;});
  for(EditText field:inputs)field.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence x,int start,int count,int after){}
   public void onTextChanged(CharSequence x,int start,int beforeCount,int count){}
   public void afterTextChanged(android.text.Editable x){check.run();}
  });
  sheet.getButton(-3).setOnClickListener(v->{for(EditText field:inputs)field.setText("");});
  sheet.getButton(-1).setOnClickListener(v->{
   check.run();if(!sheet.isShowing()||!v.isEnabled())return;
   sheet.dismiss();allocation=entries.clone();
   try{call("pick",-2);}finally{allocation=null;}
  });
  check.run();
 }
 private void confirmBatch(){
  final long id=round,amount=stake,before=total;
  if(!open||busy||amount>balance/8)return;
  new AlertDialog.Builder(a).setTitle("All 8 animals")
   .setMessage(amount+" each × 8 = "+(amount*8)+" test points. Remaining: "+(balance-amount*8))
   .setNegativeButton("Cancel",null).setPositiveButton("Place", (d,w)->{
    if(current()&&open&&!busy&&round==id&&total==before&&stake==amount&&amount<=balance/8&&serverNow()<deadline)
     call("pick",-1);
    else Toast.makeText(a,"Round or balance changed. Check again.",Toast.LENGTH_SHORT).show();
   }).show();
 }
 private void choose(){
  EditText input=new EditText(a);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  input.setHint("1 – "+balance);
  new AlertDialog.Builder(a).setTitle("Free game points per tap").setView(input)
   .setPositiveButton("Select",(d,w)->{
    try{long n=Long.parseLong(input.getText().toString());
     if(n>0&&n<=balance){stake=n;styleChips();render();return;}
    }catch(NumberFormatException ignored){}
    Toast.makeText(a,"Enter an amount within your balance",Toast.LENGTH_SHORT).show();
   }).setNegativeButton("Cancel",null).show();
 }
 private void render(){
  total=0;for(long b:bets)total+=b;
  score.setText(practice?"Test pts "+points311(balance):huntBalanceKnown271?"Points: "+points311(balance):"Points: —");
  if(practice&&league!=null)league.setContentDescription(myRank312>0?"Daily Top 5 • You #"+myRank312:"Daily Top 5");
  if(today293!=null)today293.setText(practice?"Net today\n"+signedPoints311(todayWon-todayPlayed):"Won today\n"+points311(todayWon));updateLevel293();
  if(open&&huntBalanceKnown271)status.setText(stake>balance?"Choose a smaller amount":"Placed "+points311(total)+(practice?"  •  Remaining "+points311(balance):"  •  Live free-point pool"));
  if(practice){
   pool321=KingHuntDemo313.pool321(round,demoClock313(),bets);
   int[] hot=KingHuntPlay314.hotRanks(pool321);
   System.arraycopy(hot,0,ranks,0,8);
   if(roundInfo314!=null)roundInfo314.setText("Round #"+points311(KingHuntPlay314.publicRound(round))+"  •  HOT: you + 4 bots"+(myRank312>0?"  •  You #"+myRank312:""));
  }
  updateCards();
 }
 private final TextView[] chips=new TextView[5];
 private final int[] values={1,2,10,50,500};
 // Temporary QA switch; leave live backend disabled in this build.
 private static final boolean DUMMY_HUNT_ONLY292=true; // Public time-synced DEMO. No callable, scheduler or billing.
 private boolean practice;
 private static final long TEST_START_BALANCE=200000L;
 private String practiceUid="";
 private TextView practiceButton276;
 private long localBalance=TEST_START_BALANCE,localRound=-1;
 private int localWin=-1;
 private final java.util.ArrayList<Map<String,Object>> demoReceipts313=new java.util.ArrayList<>();
 private long demoHistoryRound313=-1;
 private static final long MAX_DEMO_POINTS313=KingHuntPlay314.MAX;
 private long demoClock313(){return System.currentTimeMillis();}
 private Map<String,Object> demoReceipt313(long id){
  for(Map<String,Object> item:demoReceipts313)if(num(item,"round",-1)==id)return item;
  return null;
 }
 private String player319="You",photo319="";
 private long rankRound319=Long.MIN_VALUE,wonBefore319,winsBefore319,wins319;
 private String beforeDay319="";
 private void loadPlayer319(com.google.firebase.auth.FirebaseUser user){
  if(user==null){player319="Guest";return;}
  if(user.getDisplayName()!=null&&!user.getDisplayName().trim().isEmpty())player319=user.getDisplayName().trim();
  if(user.getPhotoUrl()!=null)photo319=user.getPhotoUrl().toString();
  com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("public_profiles").document(practiceUid)
    .get().addOnSuccessListener(a,d->{
      if(!current()||!practice||!practiceUid.equals(d.getId())||!d.exists())return;
      Object name=d.get("displayName"),photo=d.get("photoUrl");
      if(name instanceof String&&!((String)name).trim().isEmpty())player319=((String)name).trim();
      if(photo instanceof String)photo319=(String)photo;
      rankRound319=Long.MIN_VALUE;lastPoster=-1;demoRank313();demoHistory313(true);refreshVisible312();
    });
 }
 private Map<String,Object> demoRound313(long id){
  Map<String,Object> row=new HashMap<>();row.put("round",id);row.put("endedAt",KingHuntDemo313.revealAt(id));row.put("winner",KingHuntDemo313.winner(id));row.put("demo",true);
  Map<String,Object> mine=demoReceipt313(id);
  long award319=mine==null?0:num(mine,"award",0);
  row.put("podium",KingHuntDemo313.ranking319(id,id,award319,award319>0?1:0,player319,photo319));
  if(mine!=null){row.put("myAward",num(mine,"award",0));row.put("myStake",num(mine,"stake",0));}return row;
 }
 private java.util.List<Map<?,?>> demoPage313(long before){
  java.util.ArrayList<Map<?,?>> list=new java.util.ArrayList<>();
  for(long id:KingHuntDemo313.page(demoClock313(),before,50))list.add(demoRound313(id));
  return list;
 }
 private void demoHistory313(boolean force){
  long last=KingHuntDemo313.latestCompleted(demoClock313());
  if(!force&&last==demoHistoryRound313)return;
  demoHistoryRound313=last;
  if(archiveStarted312)retainArchive312(historyRows311(recentRows));
  recentRows=demoPage313(0);olderSupported312=true;
  if(!archiveStarted312)hasOlder312=!recentRows.isEmpty()&&num((Map<?,?>)recentRows.get(recentRows.size()-1),"round",0)>KingHuntDemo313.FIRST_ROUND;
  results.clear();history.setText("Demo history");
  for(int i=Math.min(11,recentRows.size()-1);i>=0;i--){Map<?,?> row=(Map<?,?>)recentRows.get(i);remember(num(row,"round",-1),(int)num(row,"winner",-1));}
  if(!recentRows.isEmpty())poster((Map<?,?>)recentRows.get(0));
 }
 private long demoRankDay313=Long.MIN_VALUE;
 private void demoRank313(){
  long now=demoClock313(),day=KingHuntDemo313.day319(now),last=KingHuntDemo313.latestCompleted(now);
  if(day==demoRankDay313&&last==rankRound319)return;
  demoRankDay313=day;rankRound319=last;
  java.util.List<Map<String,Object>> today=KingHuntDemo313.daily319(day,last,todayWon,wins319,player319,photo319);
  myRank312=0;
  for(int i=0;i<today.size();i++)if(Boolean.TRUE.equals(today.get(i).get("mine")))myRank312=i+1;
  leaders=today;
  boolean prior=beforeDay319.equals(demoDay313(now-86400000L));
  Map<String,Object> previous=new HashMap<>();previous.put("day",demoDay313(now-86400000L));previous.put("paid",false);
  previous.put("top",KingHuntDemo313.daily319(day-1,last,prior?wonBefore319:0,prior?winsBefore319:0,player319,photo319));
  previousDay311=previous;
 }
 private void readDemoReceipts313(android.content.SharedPreferences saved){
  demoReceipts313.clear();
  try{org.json.JSONArray rows=new org.json.JSONArray(saved.getString("demoRecords313","[]"));
   for(int i=0;i<rows.length()&&i<50;i++){org.json.JSONObject raw=rows.getJSONObject(i);Map<String,Object> item=new HashMap<>();long id=raw.getLong("round");int win=raw.getInt("winner");if(id<0||win!=KingHuntDemo313.winner(id)||demoReceipt313(id)!=null)continue;
    long placed=raw.getLong("stake"),award=raw.getLong("award");if(placed<=0||award<0)continue;
    item.put("round",id);item.put("winner",win);item.put("stake",placed);item.put("award",award);item.put("endedAt",KingHuntDemo313.revealAt(id));item.put("demo",true);
    org.json.JSONArray arr=raw.getJSONArray("amounts");if(arr.length()!=8)continue;java.util.ArrayList<Long> amounts=new java.util.ArrayList<>();long[] validPicks=new long[8];for(int j=0;j<8;j++){validPicks[j]=arr.getLong(j);amounts.add(validPicks[j]);}if(!KingHuntPlay314.receiptValid(validPicks,placed,award,win))continue;item.put("amounts",amounts);demoReceipts313.add(item);
   }
  }catch(org.json.JSONException ignored){}
  myRounds311=demoReceipts313;
 }
 private String writeDemoReceipts313(){
  org.json.JSONArray rows=new org.json.JSONArray();for(Map<String,Object> row:demoReceipts313)rows.put(new org.json.JSONObject(row));return rows.toString();
 }
 private void styleChips(){
  custom.setText("Custom\n"+points311(stake));
  for(int j=0;j<5;j++)chips[j].setBackground(bg(stake==values[j]?0xffffe575:0xffa2e7ff,stake==values[j]?0xffffa11b:0xff278ada,stake==values[j]?0xffffdc71:0xff9adfff,20));
 }
 private void settlePractice(long id,int win){
  if(id!=localRound||localWin>=0||win<0||win>=8)return;
   Map<String,Object> already=demoReceipt313(id);if(already!=null){localWin=win;localAward286=num(already,"award",0);return;}
   localWin=win;long paid=Math.max(0,KingHuntPlay314.total(bets));long credit=KingHuntPlay314.award(localBalance,bets,win);
  localBalance+=credit;localAward286=credit;refreshPracticeDay292();
  rankRound319=Long.MIN_VALUE;
  String settledDay319=demoDay313(KingHuntDemo313.revealAt(id));
  if(credit>0&&settledDay319.equals(beforeDay319)){winsBefore319++;wonBefore319=Math.min(MAX_DEMO_POINTS313,wonBefore319+credit);}
  if(practiceDay292.equals(settledDay319)){if(credit>0)wins319++;todayPlayed=Math.min(MAX_DEMO_POINTS313,todayPlayed+paid);todayWon=Math.min(MAX_DEMO_POINTS313,todayWon+credit);}
  xp293=Math.min(49000,xp293+Math.min(49000,paid));updateLevel293();
  if(paid>0&&demoReceipt313(id)==null){
   Map<String,Object> row=new HashMap<>();row.put("round",id);row.put("winner",win);row.put("endedAt",KingHuntDemo313.revealAt(id));row.put("stake",paid);row.put("award",credit);row.put("demo",true);
   java.util.ArrayList<Long> amounts=new java.util.ArrayList<>();for(long n:bets)amounts.add(n);row.put("amounts",amounts);
   demoReceipts313.add(0,row);while(demoReceipts313.size()>50)demoReceipts313.remove(50);myRounds311=demoReceipts313;
  }
  showPracticeResult286(id,win,credit);
 }
 private void showPracticeResult286(long id,int win,long credit){poster(demoRound313(id));}
 private String practiceDay292="";
 private String demoDay313(long time){java.text.SimpleDateFormat day=new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US);day.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Kolkata"));return day.format(new java.util.Date(time));}
 private void refreshPracticeDay292(){
  String currentDay=demoDay313(demoClock313());
  if(!currentDay.equals(practiceDay292)){beforeDay319=practiceDay292;wonBefore319=todayWon;winsBefore319=wins319;
   practiceDay292=currentDay;todayPlayed=0;todayWon=0;wins319=0;rankRound319=Long.MIN_VALUE;}
 }
 private android.content.SharedPreferences practiceStore(){
  com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
  return a.getSharedPreferences("huntSandbox276_"+practiceUid,0);
 }
 private void restorePractice(){
  android.content.SharedPreferences saved=practiceStore();
  xp293=Math.min(49000,Math.max(0,saved.getLong("xp293",0)));updateLevel293();
  beforeDay319=saved.getString("beforeDay319","");wonBefore319=saved.getLong("beforeWon319",0);winsBefore319=saved.getLong("beforeWins319",0);
  wins319=saved.getLong("wins319",0);practiceDay292=saved.getString("day292","");todayPlayed=Math.max(0,saved.getLong("played292",0));todayWon=Math.max(0,saved.getLong("won292",0));refreshPracticeDay292();
  localRound=saved.getLong("round",-1);localBalance=Math.min(MAX_DEMO_POINTS313,Math.max(0,saved.getLong("balance",TEST_START_BALANCE)));
  localWin=saved.getInt("winner",-1);if(localWin< -1||localWin>7)localWin=-1;lockedRound315=saved.getLong("lockedRound315",localWin>=0?localRound:-1);localAward286=Math.max(0,Math.min(MAX_DEMO_POINTS313,saved.getLong("award286",0)));
  for(int i=0;i<8;i++)bets[i]=Math.max(0,Math.min(MAX_DEMO_POINTS313,saved.getLong("bet"+i,0)));
  if(KingHuntPlay314.total(bets)<0)java.util.Arrays.fill(bets,0);
  for(int i=0;i<12;i++){String row=saved.getString("receipt"+i,null);if(row!=null)receipts.add(row);}
  if(saved.getInt("demoSchedule313",0)!=1||saved.getInt("period286",0)!=KingHuntDemo313.PERIOD){
   if(localRound>=0&&localWin<0){for(long n:bets)localBalance+=Math.min(n,MAX_DEMO_POINTS313-localBalance);}
   localRound=-1;localWin=-1;lockedRound315=-1;destination=-1;localAward286=0;java.util.Arrays.fill(bets,0);savePractice();
  }else{
   readDemoReceipts313(saved);
   if(!saved.contains("wins319")){
    long priorTotal=0;String yesterday=demoDay313(demoClock313()-86400000L);
    for(Map<?,?> rec:demoReceipts313){
     long amount=num(rec,"award",0);if(amount<=0)continue;
     String day=demoDay313(num(rec,"endedAt",0));
     if(practiceDay292.equals(day))wins319++;
     if(yesterday.equals(day)){priorTotal+=amount;winsBefore319++;}
    }
    if(!yesterday.equals(beforeDay319)){beforeDay319=yesterday;wonBefore319=priorTotal;}
   }
   destination=localRound>=0?KingHuntDemo313.winner(localRound):-1;
  }
  demoRank313();demoHistory313(true);
 }
 private void savePractice(){
  android.content.SharedPreferences.Editor out=practiceStore().edit().clear()
   .putLong("wins319",wins319).putString("beforeDay319",beforeDay319).putLong("beforeWon319",wonBefore319).putLong("beforeWins319",winsBefore319)
   .putInt("demoSchedule313",1).putString("demoRecords313",writeDemoReceipts313()).putLong("xp293",xp293).putString("day292",practiceDay292).putLong("played292",todayPlayed).putLong("won292",todayWon)
   .putLong("round",localRound).putLong("lockedRound315",lockedRound315).putLong("balance",localBalance).putInt("winner",localWin).putInt("destination",destination).putInt("period286",KingHuntSpin261.TEST_PERIOD).putLong("award286",localAward286);
  for(int i=0;i<8;i++)out.putLong("bet"+i,bets[i]);
  for(int i=0;i<receipts.size();i++)out.putString("receipt"+i,receipts.get(i));
  int index=0;
  for(Map.Entry<Long,Integer> entry:results.entrySet()){
   out.putLong("id"+index,entry.getKey()).putInt("result"+index,entry.getValue());index++;
  }
  out.commit();
 }
 private void practice253(String action,int animal){
  refreshPracticeDay292();
  long previousRound=localRound,previousLock=lockedRound315;int previousWinner=localWin;
  long now=demoClock313(),r=KingHuntDemo313.roundAt(now);
  long phase=KingHuntDemo313.phaseAt(now);
  if(KingHuntReview315.clockBlocked(now,localRound,localWin>=0,lockedRound315)){open=false;autoEnabled293=false;auto293.setText("Auto");round=r;anchorServer=now;anchorElapsed=SystemClock.elapsedRealtime();deadline=0;timer.setText("Check phone time");status.setText("Enable automatic date and time to continue the shared demo.");updateCards();h.removeCallbacks(poll);h.postDelayed(poll,1000);return;}
  if(localRound!=r){spin=-1;steps317.clear();
      if(localRound>=0&&localWin<0){
    settlePractice(localRound,KingHuntDemo313.winner(localRound));
   }
   java.util.Arrays.fill(bets,0);localWin=-1;localAward286=0;localRound=r;destination=KingHuntDemo313.winner(r);
   if(autoEnabled293&&KingHuntPlay314.canEdit(now,r)&&previousRound>=0&&r==previousRound+1){
    long left=KingHuntPlay314.place(localBalance,bets,repeat293);
    if(left>=0){localBalance=left;remember317(repeat293);}else{autoEnabled293=false;auto293.setText("Auto");}
   }else if(autoEnabled293&&r!=previousRound+1){autoEnabled293=false;auto293.setText("Auto");}
  }
  if(destination<0){destination=KingHuntDemo313.winner(r);savePractice();}
  if(phase>=KingHuntSpin261.TEST_PICK)steps317.clear();
  if(phase>=KingHuntSpin261.TEST_PICK)lockedRound315=Math.max(lockedRound315,r);
   open=KingHuntReview315.canEdit(now,r,localWin>=0,lockedRound315);
  // Re-check actual UTC at the tap; the last rendered frame is not permission.
  if("pick".equals(action)&&round==r&&open){
   long[] extra=new long[8];
   for(int i=0;i<8;i++)extra[i]=animal==-2&&allocation!=null?allocation[i]:(animal==-1||animal==i?stake:0);
   long left=KingHuntPlay314.place(localBalance,bets,extra);
   if(left>=0){localBalance=left;remember317(extra);if(autoEnabled293)System.arraycopy(bets,0,repeat293,0,8);}
   else Toast.makeText(a,"Choose a smaller test amount",Toast.LENGTH_SHORT).show();
  }else if("undo".equals(action)&&round==r&&open&&!steps317.isEmpty()){
   long left=KingHuntPlay314.undo(localBalance,bets,steps317.peekLast());
   if(left>=0){
    steps317.removeLast();localBalance=left;
    System.arraycopy(bets,0,repeat293,0,8);
    if(KingHuntPlay314.total(bets)==0){autoEnabled293=false;auto293.setText("Auto");}
   }
  }else if("clear".equals(action)&&round==r&&open){
   long restored=KingHuntPlay314.clear(localBalance,bets);
   if(restored>=0){steps317.clear();localBalance=restored;autoEnabled293=false;auto293.setText("Auto");java.util.Arrays.fill(repeat293,0);}
  }else if("pick".equals(action)||"clear".equals(action))Toast.makeText(a,"Selection closed • wait for next round",Toast.LENGTH_SHORT).show();
  round=r;anchorServer=now;anchorElapsed=SystemClock.elapsedRealtime();
  long start=r*KingHuntSpin261.TEST_PERIOD;
  revealAt=start+KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  boolean showingResult=phase>=KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  deadline=open?start+KingHuntSpin261.TEST_PICK:showingResult?start+KingHuntSpin261.TEST_PERIOD:revealAt;
  if(showingResult&&localWin<0)settlePractice(r,destination);
  winner=localWin;balance=localBalance;demoHistory313(previousRound!=localRound||previousWinner!=localWin);demoRank313();render();showTestPhase286(showingResult);refreshVisible312();
  if(previousRound!=localRound||previousWinner!=localWin||previousLock!=lockedRound315||"undo".equals(action)||"pick".equals(action)||"clear".equals(action))savePractice();
  if(balance==0&&total==0&&open)status.setText("Tap test balance to reset points to 200,000");
  h.removeCallbacks(poll);h.postDelayed(poll,Math.max(1,Math.min(500,deadline-now)));
 }
 private int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int top,int bottom,int stroke,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
 private TextView text(String s,int size,int color){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(3),dp(3),dp(3),dp(3));return v;}
 private boolean current(){
  if(practice){com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
   if(!practiceUid.equals(user==null?"guest":user.getUid()))return false;}
  return !stopped&&!a.isFinishing()&&!a.isDestroyed()&&active.getAsBoolean()&&dialog!=null&&dialog.isShowing();
 }
 private long[] pool321=new long[8];
 private final int[] ranks=new int[8];
 private java.util.List<?> recentRows=java.util.Collections.emptyList();
 private LinearLayout banner;
 private TextView previous;
 private long lastPoster=-1;
 private void add(LinearLayout row,View child,int height,float weight){
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(height),weight);
  lp.setMargins(dp(1),dp(1),dp(1),dp(1));row.addView(child,lp);
 }
 private ImageView animalImage(int index){
  ImageView icon=new ImageView(a);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
  if(index>=0&&index<8){icon.setImageBitmap(icons[index]);icon.setContentDescription(name(index));}
  return icon;
 }
 private java.util.List<Map<?,?>> historyRows311(java.util.List<?> data){
  java.util.ArrayList<Map<?,?>> list=new java.util.ArrayList<>();java.util.HashSet<String> seen=new java.util.HashSet<>();
  for(Object o:data)if(o instanceof Map){Map<?,?> r=(Map<?,?>)o;long id=num(r,"round",-1);int w=(int)num(r,"winner",-1);if(id<0||w<0||w>=8||num(r,"endedAt",0)<=0)continue;
   String key=(Boolean.TRUE.equals(r.get("legacy"))?"old:":"live:")+id;if(seen.add(key))list.add(r);
  }
  list.sort((x,y)->Long.compare(num(y,"endedAt",0),num(x,"endedAt",0)));if(list.size()>50)return new java.util.ArrayList<>(list.subList(0,50));return list;
 }
 private String outcome311(Map<?,?> r){
  if(Boolean.TRUE.equals(r.get("demo")))return "Demo draw";
  if(Boolean.TRUE.equals(r.get("legacy")))return "Earlier draw";
  if(r.containsKey("participants")&&num(r,"participants",0)==0)return "No participants";
  if(Boolean.TRUE.equals(r.get("refund")))return "Points returned";
  if(r.containsKey("winners"))return points311(num(r,"winners",0))+" winners";
  return "Completed";
 }
 private void findRound315(){
   if(!practice||!current())return;
   EditText input=new EditText(a);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
   input.setHint("Round number");input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(18)});
   AlertDialog lookup=new AlertDialog.Builder(a).setTitle("Find completed round").setMessage("Enter a round number from the history. Future draws are not shown.").setView(input).setNegativeButton("Cancel",null).setPositiveButton("Find",null).create();lookup.show();
   lookup.getButton(-1).setOnClickListener(v->{long id=KingHuntReview315.findRound(input.getText().toString(),demoClock313());if(id<0){input.setError("Enter an existing completed round");return;}lookup.dismiss();roundDetail311(demoRound313(id));});
 }
 private void historySheet(){
  ScrollView sc=new ScrollView(a);LinearLayout list=column311();sc.setFillViewport(true);sc.addView(list);
  LinearLayout nav=new LinearLayout(a);add(nav,smallAction311("My rounds",()->showRounds()),38,1);add(nav,smallAction311(practice?"Top 5":"Top 50",()->showLeague()),38,1);add(nav,smallAction311("Refresh",()->requestHistory312(0)),38,1);list.addView(nav);
   if(practice){LinearLayout search=new LinearLayout(a);add(search,smallAction311("Find round #",()->findRound315()),40,1.4f);add(search,smallAction311(historyAnimal315<0?"All animals":"Clear "+name(historyAnimal315),()->{historyAnimal315=-1;historySheet();}),40,1);list.addView(search);}
   java.util.List<Map<?,?>> all=historyRows311(recentRows);
  
  list.addView(section311("Recent results • "+all.size()+" rounds",0xffffd57a));
  if(!all.isEmpty()){
   int[] counts=new int[8];for(Map<?,?> r:all)counts[(int)num(r,"winner",0)]++;
   for(int group=0;group<2;group++){LinearLayout stats=new LinearLayout(a);for(int col=0;col<4;col++){
    int i=group*4+col;LinearLayout badge=column311();badge.setGravity(Gravity.CENTER);badge.setBackground(bg(practice&&historyAnimal315==i?0xff8a602c:0xff4b316d,0xff251941,practice&&historyAnimal315==i?0xffffd77a:0xff8565a7,10));badge.addView(animalImage(i),dp(34),dp(34));TextView n=text(points311(counts[i]),15,0xffffdd81);n.setTypeface(null,android.graphics.Typeface.BOLD);badge.addView(n,-1,dp(23));badge.setContentDescription(name(i)+" appeared "+counts[i]+" times"+(practice?". Tap to filter":""));if(practice)badge.setOnClickListener(v->{historyAnimal315=historyAnimal315==i?-1:i;historySheet();});add(stats,badge,64,1);
   }list.addView(stats);}
   list.addView(text("Appearances in latest "+all.size()+" completed draws. "+(practice?"Tap an animal to filter. ":"")+"HOT ranks current picks, independently of this history.",11,0xffd7c7ea));
  }
  LinearLayout filters=new LinearLayout(a);
  String[] names=practice?new String[]{"All","My picks","Net gain","No gain"}:new String[]{"All","Winners","Refund","Empty","Mine"};
  for(int i=0;i<names.length;i++){final int choice=i;TextView button=smallAction311(names[i],()->{historyFilter312=choice;historySheet();});if(historyFilter312==i)button.setBackground(bg(0xff885728,0xff583162,0xffffdc89,9));add(filters,button,36,1);}
  list.addView(filters);
  java.util.List<Map<?,?>> shown=combinedHistory312();
  int visible=0;for(Map<?,?> r:shown)if(historyMatch312(r))visible++;
  list.addView(section311((practice&&historyAnimal315>=0?name(historyAnimal315)+" • ":"")+"Winner history • "+visible+" of "+shown.size()+" rounds (IST)",0xffe7d2ff));
  for(Map<?,?> item:shown){if(!historyMatch312(item))continue;
   int w=(int)num(item,"winner",-1);LinearLayout line=new LinearLayout(a);line.setGravity(Gravity.CENTER_VERTICAL);line.setPadding(dp(7),dp(6),dp(7),dp(6));line.setBackground(bg(0xff412b5d,0xff211632,0xff785a94,11));
   line.addView(animalImage(w),dp(45),dp(45));
   LinearLayout content=column311();TextView name=text(name(w)+factor(w),15,0xffffe39b);name.setTypeface(null,android.graphics.Typeface.BOLD);name.setGravity(Gravity.START);content.addView(name);
   TextView date=text((practice?"#"+points311(KingHuntPlay314.publicRound(num(item,"round",0)))+"  •  ":"")+stamp311(num(item,"endedAt",0)),11,0xffd8c7ee);date.setGravity(Gravity.START);content.addView(date);
   LinearLayout.LayoutParams info=new LinearLayout.LayoutParams(0,-2,1);info.setMargins(dp(6),0,0,0);line.addView(content,info);
   LinearLayout result=column311();result.addView(text(outcome311(item),12,0xfff2e9ff));
   if(item.containsKey("myAward")){long gain=num(item,"myAward",0)-num(item,"myStake",0);result.addView(text(practice?"Net "+signedPoints311(gain):(Boolean.TRUE.equals(item.get("refund"))?"Returned ":"Award ")+points311(num(item,"myAward",0))+" pts",11,gain>=0?0xffa5edc5:0xffffa7b0));}
   line.addView(result,dp(104),-2);line.addView(text("›",20,0xffd6b6ed),dp(18),-2);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(3),0,dp(3));list.addView(line,lp);line.setOnClickListener(v->roundDetail311(item));
  }
  if(visible==0)list.addView(text(!practice&&!liveData311?"Waiting for shared history":shown.isEmpty()?"No completed rounds yet":"No records match this filter",15,0xffe6d7fa));
  if(!shown.isEmpty()){
   if(hasOlder312){long before=num(shown.get(shown.size()-1),"endedAt",0);list.addView(smallAction311("Load older rounds",()->requestHistory312(before)),-1,dp(42));}
   else list.addView(text(olderSupported312?"End of available history":"Older history needs the Hunt server update",12,0xffd7c7e9));
  }
  panel("Round History",sc);
 }
 private void roundDetail311(Map<?,?> item){
   if(practice&&!KingHuntReview315.isCompleted(num(item,"round",-1),demoClock313())){Toast.makeText(a,"Round is not available yet • check automatic phone time",Toast.LENGTH_SHORT).show();return;}
  ScrollView scroll=new ScrollView(a);LinearLayout box=column311();scroll.addView(box);
  int w=(int)num(item,"winner",-1);
  LinearLayout hero=card311();hero.setGravity(Gravity.CENTER);hero.addView(text(practice?"Round #"+points311(KingHuntPlay314.publicRound(num(item,"round",0)))+" • Winning animal":"Winning animal",12,0xffe6d4fc));hero.addView(animalImage(w),dp(96),dp(96));TextView name=text(name(w)+factor(w),22,0xffffdb78);name.setTypeface(null,android.graphics.Typeface.BOLD);hero.addView(name);hero.addView(text(stamp311(num(item,"endedAt",0))+" IST",12,Color.WHITE));hero.addView(text(outcome311(item),14,0xffd5c7ed));box.addView(hero);
  if(practice)box.addView(text("Your local results and practice bots",13,0xffe5d8f5));else{LinearLayout stats=new LinearLayout(a);stat311(stats,"Participants",item.containsKey("participants")?points311(num(item,"participants",0)):"—",Color.WHITE);stat311(stats,"Winners",item.containsKey("winners")?points311(num(item,"winners",0)):"—",0xffffda84);box.addView(stats);}
  if(item.containsKey("myAward")){LinearLayout mine=new LinearLayout(a);if(item.containsKey("myStake"))stat311(mine,"Your picks",points311(num(item,"myStake",0)),Color.WHITE);stat311(mine,Boolean.TRUE.equals(item.get("refund"))?"Returned":"Your award",points311(num(item,"myAward",0))+" pts",0xffffd885);if(item.containsKey("myStake")){long net=num(item,"myAward",0)-num(item,"myStake",0);stat311(mine,"Net",signedPoints311(net),net>=0?0xffa5edc5:0xffffa7b0);}box.addView(mine);}
  java.util.List<?> podium=item.get("podium") instanceof java.util.List?(java.util.List<?>)item.get("podium"):java.util.Collections.emptyList();
  box.addView(section311(practice?"Top 3 • Round awards":"Top 3 winners",0xffffd57a));if(podium.isEmpty())box.addView(text(Boolean.TRUE.equals(item.get("legacy"))?"Winner details unavailable for this earlier draw":"No winning players in this round",13,0xffe1d4f3));else box.addView(podiumView311(true,podium));
  LinearLayout nav=new LinearLayout(a);add(nav,smallAction311("Round history",()->historySheet()),42,1);add(nav,smallAction311("My rounds",()->showRounds()),42,1);box.addView(nav);
   if(practice){long id=num(item,"round",-1),latest=KingHuntDemo313.latestCompleted(demoClock313());LinearLayout paging=new LinearLayout(a);TextView older=smallAction311("‹ Older round",()->roundDetail311(demoRound313(id-1)));older.setEnabled(id>KingHuntDemo313.FIRST_ROUND);older.setAlpha(older.isEnabled()?1f:.45f);TextView newer=smallAction311("Newer round ›",()->roundDetail311(demoRound313(id+1)));newer.setEnabled(id<latest);newer.setAlpha(newer.isEnabled()?1f:.45f);add(paging,older,40,1);add(paging,newer,40,1);box.addView(paging);}
   panel("Round Result",scroll);
 }
 private void poster(Map<?,?> row){
  long id=num(row,"round",-1);latestRound311=row;if(id==lastPoster)return;
  lastPoster=id;int w=(int)num(row,"winner",-1);
  if(w<0||w>=8)return;
  if(id==round-1||practice&&id==localRound){
   // Hold the completed result; the spin path itself has already reached it.
   flashed=w;flashEnd=SystemClock.elapsedRealtime()+1600;
  }
  if(icons[w]!=null){android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(a.getResources(),icons[w]);
   icon.setBounds(0,0,dp(19),dp(19));previous.setCompoundDrawables(icon,null,null,null);}else previous.setCompoundDrawables(null,null,null,null);
  String mine=row.containsKey("myAward")?(practice?" • Net "+signedPoints311(num(row,"myAward",0)-num(row,"myStake",0)):(Boolean.TRUE.equals(row.get("refund"))?" • Returned ":" • Award ")+num(row,"myAward",0)+" points"):"";
  previous.setText(practice?name(w)+factor(w)+mine:name(w)+" • "+outcome311(row));previous.setContentDescription("Last result "+name(w)+". "+outcome311(row)+mine+". Tap for details.");
  latestPodium=row.get("podium") instanceof java.util.List?(java.util.List<?>)row.get("podium"):java.util.Collections.emptyList();
  refreshPodium285();
  showLiveResult312();
 }
 private void showLiveResult312(){
  if(practice||result286==null||latestRound311.isEmpty())return;
  long participants=num(latestRound311,"participants",-1),award=num(latestRound311,"myAward",0);
  String own=Boolean.TRUE.equals(latestRound311.get("legacy"))?"Earlier draw":latestRound311.containsKey("myAward")?(Boolean.TRUE.equals(latestRound311.get("refund"))?"Returned "+points311(award)+" pts":award>0?"You won "+points311(award)+" pts":"No win this round"):"You did not play";
  resultTitle286.setText(name((int)num(latestRound311,"winner",-1))+" • "+own);
  resultTitle286.setOnClickListener(v->winnersSheet());result286.setVisibility(View.VISIBLE);
  if(participants==0){banner.setVisibility(View.GONE);resultTitle286.setText(name((int)num(latestRound311,"winner",-1))+" • No participants");}
  else banner.setVisibility(View.VISIBLE);
 }
 private void refreshPodium285(){
  if(banner==null)return;
  banner.removeAllViews();banner.setVisibility(View.VISIBLE);
  banner.addView(podiumView(false),-1,-2);
  banner.setOnClickListener(v->winnersSheet());
 }
 void show(){
  LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(5),dp(4),dp(5),dp(5));
  body.setBackground(bg(0xff30274b,0xff131a31,0xffd3b364,18));
  LinearLayout head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);
  TextView move=text("✥",19,0xffe8ddff);move.setOnClickListener(v->{gravity293=gravity293==Gravity.CENTER?Gravity.TOP:gravity293==Gravity.TOP?Gravity.BOTTOM:Gravity.CENTER;resize293();});add(head,move,38,.6f);
  timer=text("HUNT",16,Color.WHITE);timer.setBackground(bg(0xff273c53,0xff142438,0xffd8ad62,14));add(head,timer,42,2.6f);
  TextView help=text("?",20,Color.WHITE);help.setOnClickListener(v->showRules293());add(head,help,38,.65f);
  TextView expand=text("⤢",20,Color.WHITE);expand.setOnClickListener(v->{expanded293=!expanded293;resize293();});add(head,expand,38,.65f);
  TextView menu=text("☰",18,Color.WHITE);add(head,menu,34,.55f);
  TextView close=text("✕",17,Color.WHITE);close.setContentDescription("Close Hunt");close.setOnClickListener(v->dialog.dismiss());add(head,close,34,.55f);head.setBackground(bg(0xff4a3b62,0xff292545,0xffa88b58,12));body.addView(head);
  LinearLayout strip=new LinearLayout(a);strip.setGravity(Gravity.CENTER_VERTICAL);
  league=text("🏆",17,0xffffe79a);league.setOnClickListener(v->showLeague());add(strip,league,34,.5f);
  score=text("Hunt points: —",12,Color.WHITE);score.setBackground(bg(0xff5d409d,0xff271955,0xff9274cf,8));score.setSingleLine(true);score.setAutoSizeTextTypeUniformWithConfiguration(8,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(strip,score,34,1.3f);
  today293=text("Today\n+0",11,Color.WHITE);add(strip,today293,34,.85f);
  HorizontalScrollView recent=new HorizontalScrollView(a);recent.setHorizontalScrollBarEnabled(false);
  history=text("History ›",12,Color.WHITE);history.setSingleLine(true);history.setGravity(Gravity.CENTER_VERTICAL);history.setPadding(0,0,0,0);history.setMinimumHeight(dp(28));history.setOnClickListener(v->historySheet());recent.addView(history);body.addView(strip);
   LinearLayout trail=new LinearLayout(a);trail.setGravity(Gravity.CENTER_VERTICAL);TextView recentLabel=smallAction311("History ›",()->historySheet());trail.addView(recentLabel,dp(76),dp(34));trail.addView(recent,new LinearLayout.LayoutParams(0,dp(34),1));body.addView(trail);
  walletDisplay271=text("LIVE • free game points only",12,0xffffe79a);walletDisplay271.setContentDescription("Hunt points are separate from diamonds and cannot be bought or exchanged");walletDisplay271.setSingleLine(true);walletDisplay271.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);body.addView(walletDisplay271,-1,dp(18));
  LinearLayout levels=new LinearLayout(a);levels.setGravity(Gravity.CENTER_VERTICAL);level293=text("Lv —/50",12,Color.WHITE);level293.setBackground(bg(0xffa67bf4,0xff6141ba,0xffc1a3ff,8));level293.setOnClickListener(v->showLevel293());add(levels,level293,30,1.05f);progress293=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);progress293.setMax(1000);progress293.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffc955));progress293.setOnClickListener(v->showLevel293());add(levels,progress293,24,1.3f);
  previous=text("Last result",11,0xffffe99f);previous.setSingleLine(true);previous.setAutoSizeTextTypeUniformWithConfiguration(9,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);previous.setPadding(dp(4),0,dp(4),0);previous.setCompoundDrawablePadding(dp(3));previous.setOnClickListener(v->winnersSheet());previous.setBackground(bg(0xff765025,0xff33214d,0xffd7ad5a,9));add(levels,previous,30,2.2f);TextView chest=text("↗",19,0xffffdd73);chest.setOnClickListener(v->showLevel293());add(levels,chest,30,.45f);body.addView(levels);
  roundInfo314=text("Loading round…",12,0xffffdda0);roundInfo314.setVisibility(DUMMY_HUNT_ONLY292?View.VISIBLE:View.GONE);roundInfo314.setSingleLine(true);roundInfo314.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);body.addView(roundInfo314,-1,dp(24));
  phaseProgress314=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);phaseProgress314.setVisibility(DUMMY_HUNT_ONLY292?View.VISIBLE:View.GONE);phaseProgress314.setMax(1000);phaseProgress314.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffcf68));body.addView(phaseProgress314,-1,dp(5));
  if(DUMMY_HUNT_ONLY292){
   TextView preview318=smallAction311("My picks • View points by animal  ›",()->{
    if(localWin>=0)roundDetail311(demoRound313(localRound));else showPickSummary318();
   });
   body.addView(preview318,-1,dp(36));
  }else body.addView(text("Select points, then tap an animal",12,0xffcbb9ff),-1,dp(22));
  banner=new LinearLayout(a);
  board286=new LinearLayout(a);board286.setOrientation(LinearLayout.VERTICAL);body.addView(board286);
  result286=new LinearLayout(a);result286.setOrientation(LinearLayout.VERTICAL);result286.setGravity(Gravity.CENTER);result286.setBackground(bg(0xff21134f,0xff4a2687,0xffa47ae8,12));result286.setVisibility(View.GONE);body.addView(result286);
  resultTitle286=text("Round result",22,0xffffe79a);resultTitle286.setTypeface(null,android.graphics.Typeface.BOLD);result286.addView(resultTitle286,-1,dp(35));
  resultAnimal314=animalImage(-1);resultAnimal314.setVisibility(DUMMY_HUNT_ONLY292?View.VISIBLE:View.GONE);result286.addView(resultAnimal314,dp(72),dp(72));
  resultBreakdown314=text("",13,0xffe9dcff);resultBreakdown314.setPadding(dp(6),dp(2),dp(6),dp(7));result286.addView(resultBreakdown314,-1,-2);
  TextView winnerLink=text(DUMMY_HUNT_ONLY292?"Round winners • Details ›":"Last completed round • Details ›",13,Color.WHITE);winnerLink.setOnClickListener(v->winnersSheet());result286.addView(winnerLink,-1,dp(28));result286.addView(banner);refreshPodium285();
  for(int r=0;r<2;r++){
   LinearLayout row=new LinearLayout(a);
   for(int c=0;c<4;c++){
    int i=r*4+c;LinearLayout card=new LinearLayout(a);cards[i]=card;card.setOrientation(LinearLayout.VERTICAL);
    try(java.io.InputStream stream=a.getAssets().open("hunt250/"+NAMES[i].toLowerCase(java.util.Locale.ROOT)+".webp")){
     icons[i]=BitmapFactory.decodeStream(stream);
     // The original lion artwork contains a baked-in Hot1 banner (top 44/256).
     // Strip it from the shared bitmap used in the board, result and history.
     if(i==7&&icons[i]!=null){
      Bitmap original=icons[i];int top=Math.round(original.getHeight()*44f/256f);
      if(top>0&&top<original.getHeight())icons[i]=Bitmap.createBitmap(original,0,top,original.getWidth(),original.getHeight()-top);
     }
    }catch(java.io.IOException ignored){}
    FrameLayout art=new FrameLayout(a);art.addView(icons[i]==null?text(name(i),11,Color.WHITE):animalImage(i),-1,-1);
    TextView hot=text("",10,0xff592700);hot.setPadding(0,0,0,0);hot.setSingleLine(true);hot.setIncludeFontPadding(false);hot.setGravity(Gravity.CENTER);hot.setBackground(bg(0xffffdc65,0xffffa32e,0xffffedb4,5));hot.setVisibility(View.INVISIBLE);hotBadges286[i]=hot;card.addView(hot,-1,dp(15));
    card.addView(art,new LinearLayout.LayoutParams(-1,0,1));
    labels[i]=text("",13,0xffffea96);
    labels[i].setPadding(dp(4),0,dp(4),0);
    labels[i].setMinWidth(dp(30));
    labels[i].setMaxLines(1);
    labels[i].setIncludeFontPadding(false);
    labels[i].setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    labels[i].setAutoSizeTextTypeUniformWithConfiguration(6,13,1,android.util.TypedValue.COMPLEX_UNIT_SP);
    labels[i].setBackground(bg(0xee75411d,0xee422341,0xfff7c966,9));
    labels[i].setVisibility(View.GONE);
    art.addView(labels[i],new FrameLayout.LayoutParams(-2,dp(22),Gravity.CENTER));
    TextView multiplier=text(DUMMY_HUNT_ONLY292?name(i)+" ×"+KingHuntPlay314.multiplier(i):NAMES[i],13,0xffffe6ff);
    multiplier.setPadding(0,0,0,0);
    multiplier.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
    multiplier.setSingleLine(true);multiplier.setAutoSizeTextTypeUniformWithConfiguration(9,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);
    multiplier.setBackground(bg(0xff723ac4,0xff482185,0xffa46cea,7));
    card.addView(multiplier,-1,dp(19));

    card.setOnClickListener(v->{if(current()&&open&&stake<=balance&&!busy&&serverNow()<deadline)call("pick",i);});
    add(row,card,Math.min(95,Math.max(79,a.getResources().getConfiguration().screenWidthDp/4)),1);
   }
   board286.addView(row);
  }
  status=text("Connecting…",11,0xffffe2a0);body.addView(status);
  practiceButton276=text("Play Test Hunt • 200,000 free test points",12,0xffffe79a);practiceButton276.setOnClickListener(v->confirmPractice276());body.addView(practiceButton276,-1,dp(36));
  status.setOnClickListener(v->{if(!practice&&!open&&!busy){nextAttempt312=0;call("view",-1);}
   if(practice&&open&&balance==0&&total==0&&KingHuntReview315.canEdit(demoClock313(),round,localWin>=0,lockedRound315)){localBalance=TEST_START_BALANCE;savePractice();practice253("view",-1);}});
  LinearLayout amounts=new LinearLayout(a);amounts.setBackground(bg(0xff9974ed,0xff5b3dbe,0xffc4a5ff,12));
  auto293=text("Auto",12,0xff183c65);auto293.setBackground(bg(0xffb6edff,0xff379ce3,0xffb7eaff,20));auto293.setOnClickListener(v->autoToggle293());
  for(int j=0;j<5;j++){int value=values[j];chips[j]=text(points311(value),13,0xff243469);chips[j].setOnClickListener(v->{if(open&&huntBalanceKnown271&&!busy){stake=value;styleChips();render();}});add(amounts,chips[j],44,1);}
  custom=text("",11,0xffffdc67);custom.setOnClickListener(v->choose());add(amounts,custom,44,1.4f);
  styleChips();body.addView(amounts);
  LinearLayout actions=new LinearLayout(a);batch=text("",11,0xffffe09d);splitButton=text("Split ›",12,Color.WHITE);
  batch.setOnClickListener(v->confirmBatch());splitButton.setOnClickListener(v->editAmounts());
  clear314=smallAction311("Clear",()->{
   if(practice&&current()&&open&&total>0){final long id=round,before=total;new AlertDialog.Builder(a).setTitle("Clear this round’s picks?").setMessage("Return the unplayed test points and stop Auto. Only available before the draw starts.").setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{if(current()&&round==id&&total==before&&KingHuntPlay314.canEdit(demoClock313(),id))call("clear",-1);else Toast.makeText(a,"Round or picks changed • nothing cleared",Toast.LENGTH_SHORT).show();}).show();}
  });
  add(actions,auto293,40,1);add(actions,batch,40,1.8f);add(actions,splitButton,40,1);add(actions,clear314,40,1);
  body.addView(actions);
  if(DUMMY_HUNT_ONLY292){
   LinearLayout edit317=new LinearLayout(a);
   undo317=smallAction311("↶ Undo last",()->{if(practice&&open)call("undo",-1);});
   again317=smallAction311("Repeat last round",this::repeatLast317);
   add(edit317,undo317,40,1);add(edit317,again317,40,1.3f);body.addView(edit317);
  }
  menu.setOnClickListener(v->{
   LinearLayout options=new LinearLayout(a);options.setOrientation(LinearLayout.VERTICAL);
   if(a instanceof PartyActivity)PartyActivity.addBoardMic255(a,options,room);
   options.addView(text(practice?"Demo points • You and four bots • No billing":"Live multiplayer Hunt • free game points only. No recharge diamonds, cash, transfers or gift wallet. Solo or no match: refund.",13,0xff412563));
   AlertDialog settings=new AlertDialog.Builder(a).setTitle("Diamond Hunt").setView(options).setPositiveButton("Close",null).create();
   options.addView(smallAction311("My rounds",()->{settings.dismiss();showRounds();}));options.addView(smallAction311("Round history",()->{settings.dismiss();historySheet();}));options.addView(smallAction311(practice?"My Top 5":"Daily Top 50",()->{settings.dismiss();showLeague();}));options.addView(smallAction311("Hunt Levels 1–50",()->{settings.dismiss();showLevel293();}));options.addView(smallAction311("How to play",()->{settings.dismiss();showRules293();}));
   settings.show();
  });
  ScrollView scroll=new ScrollView(a);scroll.addView(body);
  dialog=new AlertDialog.Builder(a).setView(scroll).create();
  dialog.setOnDismissListener(d->{stopped=true;if(walletListener271!=null){walletListener271.remove();walletListener271=null;}if(detail!=null)detail.dismiss();if(editor!=null)editor.dismiss();h.removeCallbacksAndMessages(null);});dialog.show();
  android.view.Window w=dialog.getWindow();
  if(w!=null){
   android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();
   w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout(Math.min(dp(396),dm.widthPixels),-2);
   w.setGravity(Gravity.CENTER);w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
  }
  if(DUMMY_HUNT_ONLY292){startPractice276();h.post(tick);return;}
  practiceButton276.setVisibility(View.GONE); auto293.setVisibility(View.GONE); updateLevel293();
  updateCards();h.post(tick);call("view",-1);
 }
 private void confirmPractice276(){
  if(practice||!current())return;
  if(sending){Toast.makeText(a,"Finish the live pick check before entering test mode",Toast.LENGTH_SHORT).show();return;}
  new AlertDialog.Builder(a).setTitle("Test Hunt • offline simulation")
   .setMessage("Free virtual test points only. No recharge, purchases, gifting, transfers, withdrawals or rewards. Results are local to this device, not live multiplayer. This build is for testing only.")
   .setNegativeButton("Cancel",null).setPositiveButton("Start Test Hunt",(d,w)->startPractice276()).show();
 }
 private void startPractice276(){
  if(practice||sending||!current())return;
  com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
  practiceUid=user==null?"guest":user.getUid();
  h.removeCallbacks(poll);
  if(walletListener271!=null){walletListener271.remove();walletListener271=null;}
  if(detail!=null)detail.dismiss();if(editor!=null)editor.dismiss();
  practice=true;busy=false;sending=false;huntBalanceKnown271=true;legacy=false;split=true;multi=true;
  round=-1;localRound=-1;localWin=-1;lastPoster=-1;lastWinnerRound=-1;
  destination=-1;spin=-1;flashed=-1;flashEnd=0;todayWon=0;todayPlayed=0;playerCount=0;stake=2;
  results.clear();receipts.clear();recentRows=java.util.Collections.emptyList();
  leaders=java.util.Collections.emptyList();latestPodium=java.util.Collections.emptyList();
  java.util.Arrays.fill(bets,0);allocation=new long[8];
  refreshPodium285();history.setText("Test history");
  leaderboard="Daily demo • points won";
  league.setText("🏆");
  previous.setCompoundDrawables(null,null,null,null);previous.setText("Test result");
  walletDisplay271.setText("SYNCED DEMO • no billing • real wallet untouched");walletDisplay271.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Free demo balance").setMessage("Your Hunt points are separate from recharge diamonds. Reset test points to 200,000? Current picks must finish first.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{if(current()&&open&&total==0&&KingHuntReview315.canEdit(demoClock313(),round,localWin>=0,lockedRound315)){localBalance=TEST_START_BALANCE;savePractice();practice253("view",-1);}else Toast.makeText(a,"Wait for the next round",Toast.LENGTH_SHORT).show();}).show());walletDisplay271.setContentDescription("Local test points cannot be exchanged or gifted");
  practiceButton276.setText("DEMO HUNT • free test points only");practiceButton276.setEnabled(false);practiceButton276.setVisibility(View.GONE);
  loadPlayer319(user);restorePractice();styleChips();practice253("view",-1);
 }
 private void watchWallet271(){
  try{
   com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
   if(user==null){walletDisplay271.setText("Wallet diamonds: sign in");return;}
   final String uid=user.getUid();
   walletListener271=com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("wallets").document(uid)
    .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
     if(!current()||practice)return;
     com.google.firebase.auth.FirebaseUser now=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
     if(now==null||!uid.equals(now.getUid())){dialog.dismiss();return;}
     if(error!=null||doc==null){walletDisplay271.setText("Wallet diamonds: unavailable");return;}
     Object coins=doc.get("coins");
     if(!(coins instanceof Number)||((Number)coins).longValue()<0){walletDisplay271.setText("Wallet diamonds: "+(!doc.exists()&&!doc.getMetadata().isFromCache()?"0":"—"));return;}
     walletDisplay271.setText("💎 Wallet: "+java.text.NumberFormat.getIntegerInstance(new java.util.Locale("en","IN")).format(((Number)coins).longValue())+(doc.getMetadata().isFromCache()?" (cached)":""));
    });
  }catch(Exception error){walletDisplay271.setText("Wallet diamonds: unavailable");}
 }
 private void showTestPhase286(boolean result){
  if(!practice||board286==null||result286==null)return;
  board286.setVisibility(result?View.GONE:View.VISIBLE);
  result286.setVisibility(result?View.VISIBLE:View.GONE);
  if(result){long placed=0;for(long n:bets)placed+=n;resultTitle286.setText(name(localWin)+factor(localWin)+" • Demo result");
   if(resultAnimal314!=null&&localWin>=0&&localWin<8){resultAnimal314.setImageBitmap(icons[localWin]);resultAnimal314.setContentDescription(name(localWin));}
   if(resultBreakdown314!=null){resultBreakdown314.setTextColor(placed==0?0xffe9dcff:localAward286>=placed?0xffa5edc5:0xffffa7b0);resultBreakdown314.setText(placed==0?"No personal picks this round":"Placed "+points311(placed)+"  •  Award "+points311(localAward286)+"\n"+KingHuntReview315.netLabel(placed,localAward286)+" • Net "+signedPoints311(localAward286-placed)+" test points");}}
 }
 private void tickPractice286(long now){
  long phase=Math.floorMod(now,KingHuntSpin261.TEST_PERIOD);
  long expected=Math.floorDiv(now,KingHuntSpin261.TEST_PERIOD);
  if(round!=expected||now>=deadline){practice253("view",-1);return;}
  boolean rolling=phase>=KingHuntSpin261.TEST_PICK&&phase<KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  boolean result=phase>=KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  long left=Math.max(0,(deadline-now+999)/1000);
  timer.setText((result?"DEMO RESULT":rolling?"DEMO DRAW":"DEMO PICKS")+"\n"+left+" s");
  timer.setTextColor(rolling?0xffffe371:0xffffe075);
  if(phaseProgress314!=null){int len=rolling?KingHuntSpin261.TEST_SPIN:result?KingHuntSpin261.TEST_RESULT:KingHuntSpin261.TEST_PICK;long remaining=Math.max(0,deadline-now);phaseProgress314.setProgress((int)Math.min(1000,1000L*remaining/len));}
  int lit=rolling?KingHuntSpin261.atDuration(round,phase-KingHuntSpin261.TEST_PICK,destination,KingHuntSpin261.TEST_SPIN):-1;
  if(lit!=spin){spin=lit;updateCards();}
  if(rolling)status.setText("Picks closed • drawing…");
  else if(result)status.setText(name(localWin)+factor(localWin)+" • "+(total>0?"Net "+signedPoints311(localAward286-total):"No picks")+" • next round shortly");
 }
 private long serverNow(){return anchorServer+SystemClock.elapsedRealtime()-anchorElapsed;}
 private final Runnable tick=new Runnable(){
  public void run(){
   if(!current()){if(dialog!=null&&dialog.isShowing())dialog.dismiss();return;}
   if(round>=0&&deadline>0){
    long now=serverNow();
    if(practice){tickPractice286(now);h.postDelayed(this,32);return;}
    long elapsed=now-(revealAt-7000);
    boolean rolling=elapsed>=0&&elapsed<7000;
    if(rolling&&open){open=false;deadline=revealAt;updateCards();}
    long left=Math.max(0,(deadline-now+999)/1000);
    timer.setText((practice?"TEST ":"")+(rolling?"SPIN  "+left+" s":left>0?"HUNT  "+left+" s":"Result…"));
    timer.setTextColor(rolling?0xffffe371:left<=5?0xffff988e:0xffffe075);
    int lit=-1;
    if(rolling||now>=revealAt){
     // At the end of the reveal never keep circling without an authoritative result.
     lit=elapsed>=7000&&(destination<0||destination>=8)?-1:KingHuntSpin261.at(round,elapsed,destination);
     if(connected312)status.setText(rolling?"Picks closed • drawing…":"Getting result…");
    }else if(SystemClock.elapsedRealtime()<flashEnd)lit=flashed;
    if(lit!=spin){spin=lit;updateCards();}
    if(rolling&&!practice&&destination<0&&!busy&&now>=retryStopAt&&SystemClock.elapsedRealtime()>=nextAttempt312){
     retryStopAt=now+700;call("view",-1);
    }
    if(now>=revealAt&&!busy&&SystemClock.elapsedRealtime()>=nextAttempt312){updateCards();call("view",-1);}
   }
   h.postDelayed(this,32);
  }
 };
 private void refresh(){
  h.removeCallbacks(poll);
  if(current()){
   long delay=historyRequest312>=0?50:round>=0&&deadline>0?Math.max(100,Math.min(open?1200:700,deadline-serverNow())):3000;
   h.postDelayed(poll,Math.max(delay,nextAttempt312-SystemClock.elapsedRealtime()));
  }
 }
 private final Runnable poll=()->call("view",-1);
 private void call(String action,int animal){if(!current()||busy)return;if(!practice&&SystemClock.elapsedRealtime()<nextAttempt312)return;h.removeCallbacks(poll);if(practice){practice253(action,animal);return;}sending="pick".equals(action);busy=true;updateCards();Map<String,Object> data=new HashMap<>();data.put("roomId",room);
  final long requested=(!sending?historyRequest312:-1);
  if(requested>=0)historyRequest312=-1;
  data.put("history",requested>=0||round<0||historyRound!=round||serverNow()>=deadline);
  if(requested>0)data.put("historyBefore",requested);
  data.put("action",action);if("pick".equals(action)){data.put("round",round);if(animal==-2){
   java.util.ArrayList<Long> parts=new java.util.ArrayList<>();
   for(long value:allocation)parts.add(value);
   data.put("allocations",parts);
  }else{data.put("animal",animal);if(animal==-1)data.put("all",true);data.put("stake",stake);}data.put("expected",total);}final long sentAt=SystemClock.elapsedRealtime();FirebaseFunctions.getInstance().getHttpsCallable("diamondHunt258").call(data).addOnCompleteListener(task->{if(!current()||practice)return;busy=false;sending=false;if(!task.isSuccessful()){
  connected312=false;failureCount312=Math.min(4,failureCount312+1);nextAttempt312=SystemClock.elapsedRealtime()+Math.min(10000,1000L<<failureCount312);
  open=false;
  if(!(revealAt>0&&serverNow()>=revealAt-7000&&serverNow()<revealAt)){deadline=0;timer.setText("Syncing shared round…");}
  else deadline=revealAt;
  String reason="pick".equals(action)?"Checking your balance before another pick…":"Reconnecting • tap here to retry";
  if(task.getException() instanceof com.google.firebase.functions.FirebaseFunctionsException){
   com.google.firebase.functions.FirebaseFunctionsException failure=(com.google.firebase.functions.FirebaseFunctionsException)task.getException();
   switch(failure.getCode()){
    case NOT_FOUND:
     // Never show an independently generated result when the cloud is unavailable.
     reason="Live Hunt server unavailable • tap to retry";break;
    case UNAUTHENTICATED: reason="Sign in again to join Hunt";break;
    case PERMISSION_DENIED: reason="Rejoin this Party to play Hunt";break;
    case FAILED_PRECONDITION: reason="Round or balance changed • refreshing";break;
    case INVALID_ARGUMENT: case OUT_OF_RANGE: reason="Amount rejected • checking your balance";break;
    default: break;
   }
  }
  status.setText(reason);
  updateCards();refreshVisible312();refresh();return;}Object value=task.getResult().getData();if(!(value instanceof Map)){open=false;status.setText("Invalid server response");updateCards();refresh();return;}Map<?,?> m=(Map<?,?>)value;long next=num(m,"round",-1);
  if(next<0||num(m,"serverNow",0)<=0||num(m,"deadline",0)<=0||next<round){connected312=false;open=false;status.setText("Waiting for current shared round");nextAttempt312=SystemClock.elapsedRealtime()+1000;updateCards();refreshVisible312();refresh();return;}
  connected312=true;failureCount312=0;nextAttempt312=0;lastSync312=num(m,"serverNow",0);
  revealAt=num(m,"revealAt",(next+1)*27000);if(next!=round){destination=-1;spin=-1;}round=next;int stop=(int)num(m,"stop",-1);if(stop>=0&&stop<8)destination=stop;deadline=num(m,"deadline",0);anchorElapsed=SystemClock.elapsedRealtime();anchorServer=num(m,"serverNow",0)+Math.min(500,Math.max(0,(anchorElapsed-sentAt)/2));open=Boolean.TRUE.equals(m.get("open"))&&serverNow()<deadline;winner=(int)num(m,"winner",-1);
  readLeague(m);
  split=Boolean.TRUE.equals(m.get("split"));
  multi=Boolean.TRUE.equals(m.get("multi"));
  if(m.get("receipts") instanceof java.util.List){
   receipts.clear();myRounds311=(java.util.List<?>)m.get("receipts");
   for(Object item:(java.util.List<?>)m.get("receipts")){
    if(!(item instanceof Map))continue;
    Map<?,?> entry=(Map<?,?>)item;
    int win=(int)num(entry,"winner",-1);
    if(win<0||win>=8||!(entry.get("amounts") instanceof java.util.List))continue;
    java.util.List<?> raw=(java.util.List<?>)entry.get("amounts");
    long[] used=new long[8];
    for(int i=0;i<8&&i<raw.size();i++)if(raw.get(i) instanceof Number)used[i]=((Number)raw.get(i)).longValue();
    receipts.add((Boolean.TRUE.equals(entry.get("refund"))?"Refund • ":"")+receipt(num(entry,"round",0),win,num(entry,"stake",0),num(entry,"award",0),used));
   }
  }
  balance=num(m,"score",0);huntBalanceKnown271=m.get("score") instanceof Number;
  Object amounts=m.get("amounts");
  legacy=amounts==null;
  if(legacy){
   java.util.Arrays.fill(bets,0);
   int pick=(int)num(m,"pick",-1);
   if(pick>=0&&pick<8)bets[pick]=num(m,"stake",0);
   custom.setVisibility(View.GONE);
   if(stake!=1&&stake!=5&&stake!=10&&stake!=50&&stake!=100){stake=10;styleChips();}
  }else if(!(amounts instanceof java.util.List)||((java.util.List<?>)amounts).size()!=8){
   open=false;status.setText("Invalid server response");updateCards();refresh();return;
  }else {
   java.util.List<?> values=(java.util.List<?>)amounts;
   long[] verified=new long[8];
   for(int i=0;i<8;i++){
    Object amount=values.get(i);
    if(!(amount instanceof Number)||((Number)amount).longValue()<0){open=false;status.setText("Invalid server response");updateCards();refresh();return;}
    verified[i]=((Number)amount).longValue();
   }
   System.arraycopy(verified,0,bets,0,8);
  }
  if(!legacy)custom.setVisibility(View.VISIBLE);
  if(m.get("history") instanceof java.util.List){
   java.util.List<Map<?,?>> rows=historyRows311((java.util.List<?>)m.get("history"));
   olderSupported312=m.containsKey("historyHasMore")&&m.containsKey("historyBefore");
   long echoed=num(m,"historyBefore",0);
   if(requested>0){
    if(olderSupported312&&echoed==requested){archiveStarted312=true;retainArchive312(rows);hasOlder312=Boolean.TRUE.equals(m.get("historyHasMore"))&&!rows.isEmpty();}
    else {olderSupported312=false;hasOlder312=false;}
   }else{
    historyRound=round;results.clear();history.setText("No results yet");
    if(archiveStarted312)retainArchive312(historyRows311(recentRows));
    recentRows=rows;
    if(!archiveStarted312)hasOlder312=Boolean.TRUE.equals(m.get("historyHasMore"));
    if(!rows.isEmpty())poster(rows.get(0));
    for(int k=Math.min(11,rows.size()-1);k>=0;k--){Map<?,?> row=rows.get(k);remember(num(row,"round",-1),(int)num(row,"winner",-1));}
   }
  }
  render();refreshVisible312();
  if(legacy)status.setText("Server update pending • one pick online");
  refresh();});}
 private static long num(Map<?,?> m,String k,long fallback){Object x=m.get(k);return x instanceof Number?((Number)x).longValue():fallback;}
 private String name(int i){return i>=0&&i<8?NAMES[i]:"—";}
 private void updateCards(){
  splitButton.setVisibility(split||practice?View.VISIBLE:View.GONE);
  splitButton.setEnabled(balance>0&&open&&!busy&&serverNow()<deadline);
  batch.setVisibility(multi||practice?View.VISIBLE:View.GONE);
  boolean enough=stake<=balance/8;
  batch.setText(enough?"All 8\n"+points311(stake*8)+" pts":"All 8\nLower amount");
  batch.setEnabled(enough&&open&&!busy&&serverNow()<deadline);
  batch.setAlpha(batch.isEnabled()?1f:.55f);
  if(undo317!=null){
   boolean editing=practice&&open&&!busy&&serverNow()<deadline;
   undo317.setEnabled(editing&&!steps317.isEmpty());again317.setEnabled(editing&&total==0&&!demoReceipts313.isEmpty());
   undo317.setAlpha(undo317.isEnabled()?1f:.45f);again317.setAlpha(again317.isEnabled()?1f:.45f);
  }
  if(clear314!=null){clear314.setVisibility(practice?View.VISIBLE:View.GONE);clear314.setEnabled(practice&&open&&total>0&&serverNow()<deadline);clear314.setAlpha(clear314.isEnabled()?1f:.45f);}
  for(int j=0;j<chips.length;j++)if(chips[j]!=null){chips[j].setEnabled(open&&values[j]<=balance&&!busy&&serverNow()<deadline);chips[j].setAlpha(chips[j].isEnabled()?1f:.5f);}
  if(custom!=null){custom.setEnabled(open&&balance>0&&!busy&&serverNow()<deadline);custom.setAlpha(custom.isEnabled()?1f:.5f);}
  for(int i=0;i<8;i++){
  // The center shows only the viewer's own selection. Pool totals are used for ranking only.
  long mine=bets[i];
  if(!Long.valueOf(mine).equals(labels[i].getTag())){
   labels[i].setTag(mine);
   labels[i].setText(mine>0?points311(mine):"");
   labels[i].setVisibility(mine>0?View.VISIBLE:View.GONE);
  }
  TextView badge=hotBadges286[i];
  if(practice&&ranks[i]>0&&(!Integer.valueOf(ranks[i]).equals(badge.getTag()))){
   badge.animate().cancel();badge.setAlpha(.45f);badge.setTranslationY(-dp(4));
   badge.animate().alpha(1f).translationY(0f).setDuration(175).start();
  }
  badge.setTag(ranks[i]);
  badge.setText(ranks[i]>0?"HOT "+ranks[i]:"");
  badge.setVisibility(ranks[i]>0?View.VISIBLE:View.INVISIBLE);
  cards[i].setContentDescription(name(i)+", multiplier "+KingHuntPlay314.multiplier(i)+(mine>0?", your points "+labels[i].getText():"")+(ranks[i]>0?", Hot "+ranks[i]:""));
  boolean hot=spin>=0?spin==i:bets[i]>0;
  cards[i].setBackground(bg(spin==i?0xfff3b04e:hot?0xff426c75:0xff32425d,spin==i?0xff80501f:0xff1d2943,hot?0xffffdf66:0xff7791ac,12));
  // Preserve the exact board geometry: only the highlight drawable changes.
  cards[i].setScaleX(1f);cards[i].setScaleY(1f);
  cards[i].setEnabled(open&&(!legacy||total==0)&&stake<=balance&&!busy&&serverNow()<deadline);}}
}

