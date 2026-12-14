package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.BitmapFactory;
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
 private static final int[] MULT={5,5,5,5,10,15,25,45};
 private final Activity a;private final String room;private final BooleanSupplier active;
 private final Handler h=new Handler(Looper.getMainLooper());
 private final LinearLayout[] cards=new LinearLayout[8];
 private AlertDialog dialog;private TextView timer,score,status;private boolean busy,open,stopped;
 private long round=-1,deadline,anchorServer,anchorElapsed,lastWinnerRound=-1;private int winner=-1;private boolean legacy;
 KingHuntPanel250(Activity a,String room,BooleanSupplier active){this.a=a;this.room=room;this.active=active;}
 private long stake=10,balance,total,historyRound=-1;
 private int spin=-1;
 private final long[] bets=new long[8];
 private final TextView[] labels=new TextView[8];
 private TextView history,custom;
 private final android.graphics.Bitmap[] icons=new android.graphics.Bitmap[8];
 private final java.util.LinkedHashMap<Long,Integer> results=new java.util.LinkedHashMap<>();
 private void remember(long r,int win){
  if(win<0||win>=8)return;
  results.put(r,win);
  while(results.size()>12)results.remove(results.keySet().iterator().next());
  android.text.SpannableStringBuilder line=new android.text.SpannableStringBuilder();
  java.util.ArrayList<Long> ids=new java.util.ArrayList<>(results.keySet());
  java.util.Collections.reverse(ids);
  for(long id:ids){
   int w=results.get(id);
   if(icons[w]==null)line.append(name(w));else{
    android.graphics.drawable.BitmapDrawable badge=new android.graphics.drawable.BitmapDrawable(a.getResources(),icons[w]);
    badge.setBounds(0,0,dp(30),dp(30));
    int start=line.length();line.append(" ");
    line.setSpan(new android.text.style.ImageSpan(badge),start,start+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }
   line.append(factor(w)+"   ");
  }
  history.setText(line);
 }
 private boolean multi,refunded;
 private long roundAward,winnerCount;
 private TextView league;
 private final TextView[] titles=new TextView[8];
 private String leaderboard="",longHistory="";
 private String factor(int i){return practice?" ×"+MULT[i]:"";}
 private String rows(Object input,boolean daily){
  StringBuilder out=new StringBuilder();int rank=0;
  if(input instanceof java.util.List)for(Object item:(java.util.List<?>)input){
   if(!(item instanceof Map))continue;
   Map<?,?> row=(Map<?,?>)item;
   if(daily){
    out.append("#").append(++rank).append("  ").append(row.get("name")).append("  •  ").append(num(row,"score",0)).append(" won");
    if(row.containsKey("wins"))out.append(" in ").append(num(row,"wins",0)).append(" rounds");
    out.append("  •  🎁 ").append(num(row,"bonus",0));
   }else{
    out.append("#").append(num(row,"round",0)).append("  ").append(name((int)num(row,"winner",-1)));
    if(Boolean.TRUE.equals(row.get("legacy")))out.append("  •  earlier game");
    else if(Boolean.TRUE.equals(row.get("refund")))out.append("  •  refunded");
    else out.append("  •  ").append(num(row,"winners",0)).append(" winners / ").append(num(row,"participants",0)).append(" players  •  💎 ").append(num(row,"pool",0));
   }
   out.append("\n\n");
  }
  return out.toString();
 }
 private void readLeague(Map<?,?> m){
  roundAward=num(m,"award",0);winnerCount=num(m,"winners",0);
  refunded=Boolean.TRUE.equals(m.get("refund"));
  if(m.containsKey("history"))longHistory=rows(m.get("history"),false);
  league.setText("💎 "+num(m,"pool",0)+"  •  "+num(m,"participants",0)+" players  •  "+winnerCount+" winners     🏆 Top 10 ›");
  leaderboard="Today • IST  |  Bonus pool 💎 "+num(m,"dailyGift",0)+"\nRanked by diamonds won. Gifts are estimates until midnight.\n\n";
  if(m.containsKey("ownerToday"))leaderboard+="Owner share today: "+num(m,"ownerToday",0)+"  •  Volume: "+num(m,"volumeToday",0)+"\n\n";
  String top=rows(m.get("top"),true);
  leaderboard+=top.isEmpty()?"No winners yet\n":top;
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
 private void showRounds(){
  ScrollView scroll=new ScrollView(a);
  LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);
  scroll.addView(list);
  if(receipts.isEmpty())list.addView(text("No completed picks yet",15,0xff493268));
  for(String row:receipts){
   TextView v=text(row,14,0xffffffff);v.setGravity(Gravity.START);
   v.setPadding(dp(14),dp(12),dp(14),dp(12));
   v.setBackground(bg(0xff522382,0xff25134c,0xffb596f5,12));
   list.addView(v);
  }
  new AlertDialog.Builder(a).setTitle(practice?"Practice • My rounds":"My last 50 rounds")
   .setView(scroll).setPositiveButton("Close",null).show();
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
   field.setContentDescription(name(i)+" additional game diamonds");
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
   .setMessage(amount+" each × 8 = "+(amount*8)+" game diamonds. Remaining: "+(balance-amount*8))
   .setNegativeButton("Cancel",null).setPositiveButton("Place", (d,w)->{
    if(current()&&open&&!busy&&round==id&&total==before&&stake==amount&&amount<=balance/8&&serverNow()<deadline)
     call("pick",-1);
    else Toast.makeText(a,"Round or balance changed. Check again.",Toast.LENGTH_SHORT).show();
   }).show();
 }
 private void choose(){
  EditText input=new EditText(a);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
  input.setHint("1 – "+balance);
  new AlertDialog.Builder(a).setTitle("Game diamonds per tap").setView(input)
   .setPositiveButton("Select",(d,w)->{
    try{long n=Long.parseLong(input.getText().toString());
     if(n>0&&n<=balance){stake=n;styleChips();render();return;}
    }catch(NumberFormatException ignored){}
    Toast.makeText(a,"Enter an amount within your balance",Toast.LENGTH_SHORT).show();
   }).setNegativeButton("Cancel",null).show();
 }
 private void render(){
  total=0;for(long b:bets)total+=b;
  score.setText((practice?"Practice":"Game diamonds")+"  💎 "+balance+"    •    Placed "+total);
  status.setText(open?(stake>balance?"Choose a smaller amount":"Tap any animals • each tap adds "+stake):
    "Waiting for result…");
  if(!open&&winner>=0&&winner<8){
   remember(round,winner);
   long won=practice?bets[winner]*MULT[winner]:roundAward,net=won-total;
   status.setText(!practice&&refunded?"Round refunded • "+total+" returned":"Winner: "+name(winner)+factor(winner)+(total>0?"  •  Won "+won+"  •  Net "+(net>0?"+":"")+net:""));
  }
  updateCards();
 }
 private final TextView[] chips=new TextView[5];
 private final int[] values={1,5,10,50,100};
 private boolean practice;
 private long localBalance=1000,localRound=-1;
 private int localWin=-1;
 private final java.security.SecureRandom random=new java.security.SecureRandom();
 private void styleChips(){
  custom.setText("Custom amount  •  💎 "+stake+" per tap  ›");
  for(int j=0;j<5;j++)chips[j].setBackground(bg(stake==values[j]?0xffc47722:0xff582094,0xff270f51,stake==values[j]?0xffffdc71:0xff9668d8,16));
 }
 private void settlePractice(long id,int win){
  long paid=0;for(long n:bets)paid+=n;
  long credit=bets[win]*MULT[win];
  localBalance+=credit;
  if(paid>0){
   receipts.add(0,receipt(id,win,paid,credit,bets));
   if(receipts.size()>12)receipts.remove(12);
  }
  remember(id,win);
 }
 private android.content.SharedPreferences practiceStore(){
  com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
  return a.getSharedPreferences("huntPractice256_"+(user==null?"guest":user.getUid()),0);
 }
 private void restorePractice(){
  android.content.SharedPreferences saved=practiceStore();
  localRound=saved.getLong("round",-1);localBalance=saved.getLong("balance",1000);
  localWin=saved.getInt("winner",-1);
  for(int i=0;i<8;i++)bets[i]=saved.getLong("bet"+i,0);
  for(int i=0;i<12;i++){
   String row=saved.getString("receipt"+i,null);
   if(row!=null)receipts.add(row);
   int win=saved.getInt("result"+i,-1);
   if(win>=0)remember(saved.getLong("id"+i,-1),win);
  }
 }
 private void savePractice(){
  android.content.SharedPreferences.Editor out=practiceStore().edit().clear()
   .putLong("round",localRound).putLong("balance",localBalance).putInt("winner",localWin);
  for(int i=0;i<8;i++)out.putLong("bet"+i,bets[i]);
  for(int i=0;i<receipts.size();i++)out.putString("receipt"+i,receipts.get(i));
  int index=0;
  for(Map.Entry<Long,Integer> entry:results.entrySet()){
   out.putLong("id"+index,entry.getKey()).putInt("result"+index,entry.getValue());index++;
  }
  out.apply();
 }
 private void practice253(String action,int animal){
  long previousRound=localRound;int previousWinner=localWin;
  long now=System.currentTimeMillis(),r=now/30000;
  if(localRound!=r){spin=-1;
   if(localRound>=0&&localWin<0){
    int win=random.nextInt(8);settlePractice(localRound,win);
   }
   java.util.Arrays.fill(bets,0);localWin=-1;localRound=r;
  }
  open=now%30000<20000;
  if("pick".equals(action)&&round==r&&open){
   long[] extra=new long[8];
   long remaining=localBalance;boolean valid=true;
   for(int i=0;i<8;i++){
    extra[i]=animal==-2?allocation[i]:(animal==-1||animal==i?stake:0);
    if(extra[i]<0||extra[i]>remaining){valid=false;break;}
    remaining-=extra[i];
   }
   for(int i=0;i<8;i++)if(bets[i]+extra[i]>(9007199254740991L-remaining)/MULT[i])valid=false;
   if(valid){
    for(int i=0;i<8;i++)bets[i]+=extra[i];
    localBalance=remaining;
   }else Toast.makeText(a,"Choose a smaller amount",Toast.LENGTH_SHORT).show();
  }
  if(!open&&localWin<0){
   localWin=random.nextInt(8);settlePractice(r,localWin);
   round=r;spin253(localWin);
  }
  round=r;anchorServer=now;anchorElapsed=SystemClock.elapsedRealtime();deadline=r*30000+(open?20000:30000);
  winner=localWin;balance=localBalance;render();
  if(previousRound!=localRound||previousWinner!=localWin||"pick".equals(action))savePractice();
  if(balance==0&&total==0&&open)status.setText("Tap here to reset practice to 1,000");
  h.removeCallbacks(poll);h.postDelayed(poll,500);
 }
 private void spin253(int target){
  final long id=round;int steps=16+target;
  spin=0;updateCards();
  for(int k=0;k<=steps;k++){
   final int step=k;
   h.postDelayed(()->{if(!current()||round!=id||open)return;spin=step==steps?-1:step%8;updateCards();
    if(step==steps){
     View card=cards[target];card.animate().cancel();
     card.setScaleX(.82f);card.setScaleY(.82f);
     card.animate().scaleX(1f).scaleY(1f).setDuration(480)
       .setInterpolator(new android.view.animation.OvershootInterpolator()).start();
     card.announceForAccessibility("Winner "+name(target)+factor(target));
    }},k*48L+k*k*2L);
  }
 }
 private int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int top,int bottom,int stroke,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
 private TextView text(String s,int size,int color){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(3),dp(3),dp(3),dp(3));return v;}
 private boolean current(){return !stopped&&!a.isFinishing()&&!a.isDestroyed()&&active.getAsBoolean()&&dialog!=null&&dialog.isShowing();}
 void show(){
  LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(8),dp(8),dp(8),dp(8));body.setBackground(bg(0xff6425ac,0xff1c1044,0xffb88aff,20));
  LinearLayout head=new LinearLayout(a);TextView title=text("💎 DIAMOND HUNT",23,0xffffdc67);head.addView(title,new LinearLayout.LayoutParams(0,dp(46),1));TextView close=text("✕",22,Color.WHITE);close.setContentDescription("Close Hunt");head.addView(close,new LinearLayout.LayoutParams(dp(42),dp(46)));close.setOnClickListener(v->dialog.dismiss());body.addView(head);
  LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER_VERTICAL);
  bar.addView(text("History",13,0xffffdc67));
  HorizontalScrollView recent=new HorizontalScrollView(a);
  history=text("No results yet",14,Color.WHITE);history.setSingleLine(true);
  history.setOnClickListener(v->{
   String line="";
   for(Map.Entry<Long,Integer> e:results.entrySet()){
    int n=e.getValue();line="#"+e.getKey()+"   "+name(n)+factor(n)+"\n"+line;
   }
   if(!practice&&!longHistory.isEmpty())line=longHistory;
   new AlertDialog.Builder(a).setTitle("Recent winners").setMessage(line.isEmpty()?"No completed rounds":line)
    .setPositiveButton("Close",null).show();
  });recent.addView(history);
  bar.addView(recent,new LinearLayout.LayoutParams(0,-2,1));TextView mine=text("My rounds  ›",14,0xffffdc67);
  mine.setOnClickListener(v->showRounds());bar.addView(mine);body.addView(bar);
  league=text("🏆 Daily Top 10  ›",14,0xffffdc67);
  league.setBackground(bg(0xff502579,0xff281349,0xffcf94ff,12));
  league.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Daily Top 10")
   .setMessage(leaderboard).setPositiveButton("Close",null).show());
  body.addView(league,new LinearLayout.LayoutParams(-1,dp(46)));
  if(a instanceof PartyActivity)PartyActivity.addBoardMic255(a,body,room);
  timer=text("Connecting…",22,0xffffe075);body.addView(timer);score=text("Game diamonds —",16,Color.WHITE);body.addView(score);
  TextView terms=text("Online: 90% shared by winning amounts • 10% fee includes daily gifts. Solo or no match: refund.",13,0xffead8ff);body.addView(terms);
  for(int r=0;r<2;r++){LinearLayout row=new LinearLayout(a);for(int c=0;c<4;c++){final int i=r*4+c;LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(3),dp(3),dp(3),dp(3));cards[i]=card;card.setBackground(bg(0xff7440bd,0xff382173,0xffbc9bff,12));
   ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);try(java.io.InputStream stream=a.getAssets().open("hunt250/"+NAMES[i].toLowerCase(java.util.Locale.ROOT)+".webp")){icons[i]=BitmapFactory.decodeStream(stream);image.setImageBitmap(icons[i]);}catch(java.io.IOException ex){TextView fallback=text(NAMES[i],12,Color.WHITE);card.addView(fallback);}
   card.addView(image,new LinearLayout.LayoutParams(-1,0,1));titles[i]=text(NAMES[i],12,Color.WHITE);card.addView(titles[i],new LinearLayout.LayoutParams(-1,dp(34)));labels[i]=text("—",12,0xffffdc67);card.addView(labels[i]);card.setContentDescription(NAMES[i]+", "+MULT[i]+" times the selected game diamonds");card.setOnClickListener(v->{if(current()&&open&&(!legacy||total==0)&&stake<=balance&&!busy&&serverNow()<deadline)call("pick",i);});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(126),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,p);}body.addView(row);}
  LinearLayout amounts=new LinearLayout(a);
  for(int j=0;j<5;j++){final int value=values[j];chips[j]=text("💎"+value,13,Color.WHITE);chips[j].setOnClickListener(v->{if(!busy){stake=value;styleChips();render();}});amounts.addView(chips[j],new LinearLayout.LayoutParams(0,dp(42),1));}
  custom=text("",14,0xffffdc67);custom.setOnClickListener(v->choose());
  styleChips();body.addView(amounts);body.addView(custom);
  batch=text("",15,0xffffe09d);batch.setBackground(bg(0xff713285,0xff31165d,0xffedb54c,14));
  batch.setOnClickListener(v->confirmBatch());body.addView(batch,new LinearLayout.LayoutParams(-1,dp(46)));
  splitButton=text("Different amounts  ›",15,0xffffeaa6);
  splitButton.setOnClickListener(v->editAmounts());
  body.addView(splitButton,new LinearLayout.LayoutParams(-1,dp(44)));
  TextView demo=text("Practice on this phone  ›",14,0xffffdf77);
  demo.setOnClickListener(v->{if(sending||total>0&&open){
   Toast.makeText(a,"Wait for the current pick to settle",Toast.LENGTH_SHORT).show();return;
  }
  if(!practice){results.clear();receipts.clear();history.setText("No results yet");practice=true;terms.setText("Practice only • no daily rewards");league.setVisibility(View.GONE);for(int k=0;k<8;k++)titles[k].setText(name(k)+factor(k));legacy=false;custom.setVisibility(View.VISIBLE);busy=false;h.removeCallbacks(poll);demo.setVisibility(View.GONE);round=-1;winner=-1;restorePractice();practice253("view",-1);}});
  body.addView(demo);body.addView(text("Game diamonds only • no recharge or cash value",12,Color.WHITE));
  status=text("Connecting…",14,0xffffe2a0);body.addView(status);status.setOnClickListener(v->{if(!practice&&!open&&!busy)call("view",-1);
   if(practice&&open&&balance==0&&total==0){localBalance=1000;savePractice();practice253("view",-1);}});
  body.removeView(status);body.addView(status,body.indexOfChild(score)+1);
  LinearLayout panel=new LinearLayout(a);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackgroundColor(0xff281349);
  body.removeView(head);panel.addView(head);
  body.removeView(timer);panel.addView(timer);
  body.removeView(score);panel.addView(score);
  ScrollView scroll=new ScrollView(a);scroll.addView(body);panel.addView(scroll,new LinearLayout.LayoutParams(-1,-2,1));dialog=new AlertDialog.Builder(a).setView(panel).create();dialog.setOnDismissListener(d->{stopped=true;if(editor!=null)editor.dismiss();h.removeCallbacksAndMessages(null);});dialog.show();android.view.Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-2);w.setGravity(Gravity.BOTTOM);w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setBackgroundDrawableResource(android.R.color.transparent);}
  h.post(tick);call("view",-1);
 }
 private long serverNow(){return anchorServer+SystemClock.elapsedRealtime()-anchorElapsed;}
 private final Runnable tick=new Runnable(){public void run(){if(!current()){if(dialog!=null&&dialog.isShowing())dialog.dismiss();return;}if(round>=0&&deadline>0){long left=Math.max(0,(deadline-serverNow()+999)/1000);timer.setText(open&&left>0?"#"+round+"   •   "+left+" s":"Next round  •  "+left+" s");timer.setTextColor(open&&left<=5?0xffff988e:0xffffe075);if(left==0)updateCards();}h.postDelayed(this,250);}};
 private void refresh(){h.removeCallbacks(poll);if(current())h.postDelayed(poll,round>=0?Math.max(250,Math.min(3000,deadline-serverNow()+90)):3000);}
 private final Runnable poll=()->call("view",-1);
 private void call(String action,int animal){if(!current()||busy)return;h.removeCallbacks(poll);if(practice){practice253(action,animal);return;}sending="pick".equals(action);busy=true;updateCards();Map<String,Object> data=new HashMap<>();data.put("roomId",room);data.put("history",round<0||historyRound!=round||serverNow()>=deadline);data.put("action",action);if("pick".equals(action)){data.put("round",round);if(animal==-2){
   java.util.ArrayList<Long> parts=new java.util.ArrayList<>();
   for(long value:allocation)parts.add(value);
   data.put("allocations",parts);
  }else{data.put("animal",animal);if(animal==-1)data.put("all",true);data.put("stake",stake);}data.put("expected",total);}FirebaseFunctions.getInstance().getHttpsCallable("diamondHunt258").call(data).addOnCompleteListener(task->{busy=false;sending=false;if(!current()||practice)return;if(!task.isSuccessful()){open=false;deadline=0;timer.setText("Checking round…");
  String reason="pick".equals(action)?"Checking your balance before another pick…":"Reconnecting • tap here to retry";
  if(task.getException() instanceof com.google.firebase.functions.FirebaseFunctionsException){
   com.google.firebase.functions.FirebaseFunctionsException failure=(com.google.firebase.functions.FirebaseFunctionsException)task.getException();
   switch(failure.getCode()){
    case NOT_FOUND: reason="Hunt is not deployed • choose Practice below";break;
    case UNAUTHENTICATED: reason="Sign in again to join Hunt";break;
    case PERMISSION_DENIED: reason="Rejoin this Party to play Hunt";break;
    case FAILED_PRECONDITION: reason="Round or balance changed • refreshing";break;
    case INVALID_ARGUMENT: case OUT_OF_RANGE: reason="Amount rejected • checking your balance";break;
    default: break;
   }
  }
  status.setText(reason);
  updateCards();h.removeCallbacks(poll);h.postDelayed(poll,3000);return;}Object value=task.getResult().getData();if(!(value instanceof Map)){open=false;status.setText("Invalid server response");updateCards();refresh();return;}Map<?,?> m=(Map<?,?>)value;long next=num(m,"round",-1);if(next!=round)spin=-1;round=next;deadline=num(m,"deadline",0);anchorServer=num(m,"serverNow",0);anchorElapsed=SystemClock.elapsedRealtime();open=Boolean.TRUE.equals(m.get("open"));winner=(int)num(m,"winner",-1);
  readLeague(m);
  split=Boolean.TRUE.equals(m.get("split"));
  multi=Boolean.TRUE.equals(m.get("multi"));
  if(m.get("receipts") instanceof java.util.List){
   receipts.clear();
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
  balance=num(m,"score",0);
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
  }else for(int i=0;i<8;i++)bets[i]=((Number)((java.util.List<?>)amounts).get(i)).longValue();
  if(!legacy)custom.setVisibility(View.VISIBLE);
  if(m.get("history") instanceof java.util.List){
   historyRound=round;results.clear();history.setText("No results yet");
   java.util.List<?> rows=(java.util.List<?>)m.get("history");
   for(int k=rows.size()-1;k>=0;k--){
    Map<?,?> row=(Map<?,?>)rows.get(k);remember(num(row,"round",-1),(int)num(row,"winner",-1));
   }
  }
  render();
  if(legacy)status.setText("Server update pending • one pick online • try Practice for all 8");
  if(!open&&winner>=0&&winner<8&&lastWinnerRound!=round){lastWinnerRound=round;spin253(winner);}refresh();});}
 private static long num(Map<?,?> m,String k,long fallback){Object x=m.get(k);return x instanceof Number?((Number)x).longValue():fallback;}
 private String name(int i){return i>=0&&i<8?NAMES[i]:"—";}
 private void updateCards(){
  splitButton.setVisibility(split||practice?View.VISIBLE:View.GONE);
  splitButton.setEnabled(balance>0&&open&&!busy&&serverNow()<deadline);
  batch.setVisibility(multi||practice?View.VISIBLE:View.GONE);
  boolean enough=stake<=balance/8;
  batch.setText(enough?"All 8  •  "+stake+" each  •  💎 "+(stake*8):"All 8  •  choose a smaller amount");
  batch.setEnabled(enough&&open&&!busy&&serverNow()<deadline);
  batch.setAlpha(batch.isEnabled()?1f:.55f);
  for(int i=0;i<8;i++){labels[i].setText(bets[i]>0?"💎 "+bets[i]:"—");
  cards[i].setContentDescription(name(i)+factor(i)+", placed "+bets[i]);
  boolean hot=spin>=0?i==spin:i==winner||open&&bets[i]>0;cards[i].setBackground(bg(hot?0xff9750e8:0xff7440bd,0xff382173,hot?0xffffdf66:0xffbc9bff,12));cards[i].setEnabled(open&&(!legacy||total==0)&&stake<=balance&&!busy&&serverNow()<deadline);}}
}
