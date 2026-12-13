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
 private long round=-1,deadline,anchorServer,anchorElapsed,lastShown=-1,lastWinnerRound=-1;private int picked=-1,winner=-1;
 KingHuntPanel250(Activity a,String room,BooleanSupplier active){this.a=a;this.room=room;this.active=active;}
 private int stake=10,spin=-1;
 private final TextView[] chips=new TextView[5];
 private final int[] values={1,5,10,50,100};
 private boolean practice;
 private long localBalance=1000,localRound=-1;
 private int localPick=-1,localWin=-1,localStake;
 private final java.security.SecureRandom random=new java.security.SecureRandom();
 private void styleChips(){
  for(int j=0;j<5;j++)chips[j].setBackground(bg(stake==values[j]?0xffc47722:0xff582094,0xff270f51,stake==values[j]?0xffffdc71:0xff9668d8,16));
 }
 private void practice253(String action,int animal){
  long now=System.currentTimeMillis(),r=now/30000;
  if(localRound!=r){spin=-1;
   if(localPick>=0&&localWin<0&&random.nextInt(8)==localPick)localBalance+=localStake*MULT[localPick];
   localPick=localWin=-1;localRound=r;
  }
  open=now%30000<20000;
  if("pick".equals(action)&&round==r&&open&&localPick<0&&localBalance>=stake){
   localPick=animal;localStake=stake;localBalance-=stake;
  }
  if(!open&&localWin<0){
   localWin=random.nextInt(8);if(localPick==localWin)localBalance+=localStake*MULT[localWin];
   round=r;spin253(localWin);
  }
  round=r;anchorServer=now;anchorElapsed=SystemClock.elapsedRealtime();deadline=r*30000+(open?20000:30000);
  winner=localWin;picked=localPick;score.setText("Practice only  •  💎 "+localBalance);
  status.setText(open?(picked<0?(stake>localBalance?"Choose a smaller amount":"Pick an animal"):name(picked)+"  •  💎 "+localStake):"Winner: "+name(winner)+(winner==picked?"  +"+localStake*MULT[winner]:""));
  updateCards();h.removeCallbacks(poll);h.postDelayed(poll,500);
 }
 private void spin253(int target){
  final long id=round;int steps=16+target;
  for(int k=0;k<=steps;k++){
   final int step=k;
   h.postDelayed(()->{if(!current()||round!=id||open)return;spin=step==steps?-1:step%8;updateCards();},k*48L+k*k*2L);
  }
 }
 private int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int top,int bottom,int stroke,int radius){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{top,bottom});d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
 private TextView text(String s,int size,int color){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setTextColor(color);v.setGravity(Gravity.CENTER);v.setPadding(dp(3),dp(3),dp(3),dp(3));return v;}
 private boolean current(){return !stopped&&!a.isFinishing()&&!a.isDestroyed()&&active.getAsBoolean()&&dialog!=null&&dialog.isShowing();}
 void show(){
  LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(8),dp(8),dp(8),dp(8));body.setBackground(bg(0xff6425ac,0xff1c1044,0xffb88aff,20));
  LinearLayout head=new LinearLayout(a);TextView title=text("💎 DIAMOND HUNT",23,0xffffdc67);head.addView(title,new LinearLayout.LayoutParams(0,dp(46),1));TextView close=text("✕",22,Color.WHITE);close.setContentDescription("Close Hunt");head.addView(close,new LinearLayout.LayoutParams(dp(42),dp(46)));close.setOnClickListener(v->dialog.dismiss());body.addView(head);
  timer=text("Connecting…",22,0xffffe075);body.addView(timer);score=text("Game diamonds —",16,Color.WHITE);body.addView(score);
  body.addView(text("Select game diamonds, then one animal",13,0xffead8ff));
  for(int r=0;r<2;r++){LinearLayout row=new LinearLayout(a);for(int c=0;c<4;c++){final int i=r*4+c;LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(3),dp(3),dp(3),dp(3));cards[i]=card;card.setBackground(bg(0xff7440bd,0xff382173,0xffbc9bff,12));
   ImageView image=new ImageView(a);image.setScaleType(ImageView.ScaleType.FIT_CENTER);try(java.io.InputStream stream=a.getAssets().open("hunt250/"+NAMES[i].toLowerCase(java.util.Locale.ROOT)+".webp")){image.setImageBitmap(BitmapFactory.decodeStream(stream));}catch(java.io.IOException ex){TextView fallback=text(NAMES[i],12,Color.WHITE);card.addView(fallback);}
   card.addView(image,new LinearLayout.LayoutParams(-1,0,1));card.addView(text(NAMES[i]+"  ×"+MULT[i],12,Color.WHITE),new LinearLayout.LayoutParams(-1,dp(34)));card.setContentDescription(NAMES[i]+", "+MULT[i]+" times the selected game diamonds");card.setOnClickListener(v->{if(current()&&open&&picked<0&&!busy&&serverNow()<deadline)call("pick",i);});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(108),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,p);}body.addView(row);}
  LinearLayout amounts=new LinearLayout(a);
  for(int j=0;j<5;j++){final int value=values[j];chips[j]=text("💎"+value,13,Color.WHITE);chips[j].setOnClickListener(v->{if(picked<0&&!busy){stake=value;styleChips();}});amounts.addView(chips[j],new LinearLayout.LayoutParams(0,dp(42),1));}
  styleChips();body.addView(amounts);
  TextView demo=text("Practice on this phone  ›",14,0xffffdf77);
  demo.setOnClickListener(v->{if(picked<0&&!practice){practice=true;busy=false;h.removeCallbacks(poll);demo.setVisibility(View.GONE);round=-1;winner=-1;practice253("view",-1);}});
  body.addView(demo);body.addView(text("Game diamonds only • no recharge or cash value",12,Color.WHITE));
  status=text("Connecting…",14,0xffffe2a0);body.addView(status);
  ScrollView scroll=new ScrollView(a);scroll.addView(body);dialog=new AlertDialog.Builder(a).setView(scroll).create();dialog.setOnDismissListener(d->{stopped=true;h.removeCallbacksAndMessages(null);});dialog.show();android.view.Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-2);w.setGravity(Gravity.BOTTOM);w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setBackgroundDrawableResource(android.R.color.transparent);}
  h.post(tick);call("view",-1);
 }
 private long serverNow(){return anchorServer+SystemClock.elapsedRealtime()-anchorElapsed;}
 private final Runnable tick=new Runnable(){public void run(){if(!current()){if(dialog!=null&&dialog.isShowing())dialog.dismiss();return;}if(round>=0){long left=Math.max(0,(deadline-serverNow()+999)/1000);timer.setText(open&&left>0?"Remaining  "+left:"Round result  •  "+left);if(left==0)updateCards();}h.postDelayed(this,250);}};
 private void refresh(){h.removeCallbacks(poll);if(current())h.postDelayed(poll,round>=0&&open?Math.max(250,Math.min(3000,deadline-serverNow()+90)):3000);}
 private final Runnable poll=()->call("view",-1);
 private void call(String action,int animal){if(!current()||busy)return;if(practice){practice253(action,animal);return;}busy=true;Map<String,Object> data=new HashMap<>();data.put("roomId",room);data.put("action",action);if("pick".equals(action)){data.put("round",round);data.put("animal",animal);data.put("stake",stake);}FirebaseFunctions.getInstance().getHttpsCallable("diamondHunt253").call(data).addOnCompleteListener(task->{busy=false;if(!current()||practice)return;if(!task.isSuccessful()){open=false;status.setText("Hunt server unavailable • retrying");updateCards();refresh();return;}Object value=task.getResult().getData();if(!(value instanceof Map)){open=false;status.setText("Invalid server response");updateCards();refresh();return;}Map<?,?> m=(Map<?,?>)value;round=num(m,"round",-1);deadline=num(m,"deadline",0);anchorServer=num(m,"serverNow",0);anchorElapsed=SystemClock.elapsedRealtime();open=Boolean.TRUE.equals(m.get("open"));picked=(int)num(m,"pick",-1);winner=(int)num(m,"winner",-1);score.setText("Game diamonds  💎 "+num(m,"score",0)+(picked>=0?"  •  Pick "+num(m,"stake",0):""));status.setText(open?(picked<0?"Choose one animal":"Your choice is locked: "+name(picked)):("Winner: "+name(winner)));Object last=m.get("last");if(last instanceof Map){Map<?,?> result=(Map<?,?>)last;long resultRound=num(result,"round",-1);if(resultRound==round){long award=num(result,"award",0);status.setText("Winner: "+name(winner)+" • "+(award>0?"+"+award+" game diamonds":"Try next round"));}if(resultRound>lastShown){lastShown=resultRound;if(resultRound!=round)status.setText("Last round: +"+num(result,"award",0)+" game diamonds");}}updateCards();if(!open&&winner>=0&&winner<8&&lastWinnerRound!=round){lastWinnerRound=round;spin253(winner);View card=cards[winner];card.animate().cancel();card.setScaleX(.85f);card.setScaleY(.85f);card.animate().scaleX(1f).scaleY(1f).setDuration(450).start();}refresh();});}
 private static long num(Map<?,?> m,String k,long fallback){Object x=m.get(k);return x instanceof Number?((Number)x).longValue():fallback;}
 private String name(int i){return i>=0&&i<8?NAMES[i]:"—";}
 private void updateCards(){for(int i=0;i<8;i++){boolean hot=spin>=0?i==spin:i==winner||i==picked;cards[i].setBackground(bg(hot?0xff9750e8:0xff7440bd,0xff382173,hot?0xffffdf66:0xffbc9bff,12));cards[i].setEnabled(open&&picked<0&&!busy&&serverNow()<deadline);}}
}
