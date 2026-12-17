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
 private static final int[] MULT={5,5,5,5,10,15,25,45};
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
 private TextView resultTitle286;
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
    badge.setBounds(0,0,dp(19),dp(19));
    int start=line.length();line.append(" ");
    line.setSpan(new android.text.style.ImageSpan(badge),start,start+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }
   line.append(factor(w)+"   ");
  }
  history.setText(line.length()==0?"History ›":line);
 }
 private boolean multi;

 private TextView league,level293,auto293,today293;
 private ProgressBar progress293;
 private long xp293;
 private boolean autoEnabled293,expanded293;
 private int gravity293=Gravity.CENTER;
 private final long[] repeat293=new long[8];
 private int levelNumber293(){return 4+(int)Math.min(26,xp293/1000);}
 private void updateLevel293(){if(level293!=null){level293.setText("Lv"+levelNumber293());progress293.setProgress(levelNumber293()==30?1000:(int)(xp293%1000));}}
 private void showLevel293(){
  LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
  box.addView(text("DEMO • 1,000 played points per level",12,0xffe8dcff));
  box.addView(text("Lv"+levelNumber293()+"  →  Lv"+Math.min(30,levelNumber293()+1),20,0xffffe99a));
  ProgressBar bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setProgress(levelNumber293()==30?1000:(int)(xp293%1000));box.addView(bar,-1,dp(16));
  box.addView(text("Reward previews • no real items granted",12,Color.WHITE));
  HorizontalScrollView sc=new HorizontalScrollView(a);LinearLayout row=new LinearLayout(a);sc.addView(row);
  String[] art={"💬","🌌","🎲","👑","✨","🎁"};String[] names={"Treasure Chat Bubble","Treasure Background","Lucky Dice","Royal Frame","Entry Effect","Treasure Chest"};
  for(int i=0;i<6;i++){int lv=5+i;LinearLayout card=new LinearLayout(a);card.setOrientation(LinearLayout.VERTICAL);card.setBackground(bg(0xff8760dc,0xff38216e,lv<=levelNumber293()?0xffffdc74:0xffc9b2ff,12));card.addView(text("Lv"+lv,16,0xffffe89c));card.addView(text(art[i],38,Color.WHITE),-1,dp(70));card.addView(text(i==2?"×5":"×1 Day",14,Color.WHITE));card.addView(text(names[i],13,Color.WHITE),-1,dp(52));card.addView(text(lv<=levelNumber293()?"Reached":"Locked",10,0xffffe4a0));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(112),-2);lp.setMargins(dp(3),dp(5),dp(3),dp(5));row.addView(card,lp);card.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Demo reward preview").setMessage("Preview only. No real inventory item is granted.").setPositiveButton("OK",null).show());}
  box.addView(sc);panel("Level Rewards",box);
 }
 private void showRules293(){new AlertDialog.Builder(a).setTitle("Live Hunt • Free points").setMessage("Choose test points and one or more animals. 20 seconds selection, 7 seconds spin. The server draws one result for all rooms, even when nobody is watching. Free game points only; awards are proportional to the shared pool, not fixed odds. No recharge, purchases, transfers or cash.").setPositiveButton("OK",null).show();}
 private void resize293(){if(dialog==null||dialog.getWindow()==null)return;android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();dialog.getWindow().setLayout(expanded293?dm.widthPixels:Math.min(dp(396),dm.widthPixels),-2);dialog.getWindow().setGravity(gravity293);}
 private void autoToggle293(){if(!practice)return;if(autoEnabled293){autoEnabled293=false;auto293.setText("Auto");return;}if(total==0){Toast.makeText(a,"Place a test pick first",Toast.LENGTH_SHORT).show();return;}new AlertDialog.Builder(a).setTitle("Repeat demo picks?").setMessage("Repeat the selected free test amounts next round while Hunt is open. Tap Auto again to stop. No real wallet is used.").setNegativeButton("Cancel",null).setPositiveButton("Start",(d,w)->{if(current()&&open&&total>0){System.arraycopy(bets,0,repeat293,0,8);autoEnabled293=true;auto293.setText("Auto ON");}}).show();}


 private java.util.List<?> leaders=java.util.Collections.emptyList();
 private java.util.List<?> latestPodium=java.util.Collections.emptyList();
 private long playerCount,todayWon,todayPlayed;
 private AlertDialog detail;
 private String shortName(Map<?,?> info){
  Object raw=info.get("name");String value=raw==null?"Player":String.valueOf(raw);
  int at=value.lastIndexOf(" · ");return at>0?value.substring(0,at):value;
 }
 private FrameLayout portrait(Map<?,?> info,int size,int rim){
  FrameLayout frame=new FrameLayout(a);
  frame.setBackground(bg(rim,0xff382160,rim,size));frame.setPadding(dp(2),dp(2),dp(2),dp(2));
  String who=shortName(info);
  TextView letter=text(who.isEmpty()?"★":who.substring(0,who.offsetByCodePoints(0,1)),size/3,Color.WHITE);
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
  if(detail!=null)detail.dismiss();
  LinearLayout shell=new LinearLayout(a);shell.setOrientation(LinearLayout.VERTICAL);
  shell.setBackground(bg(0xff4d3096,0xff181042,0xff9660fd,16));shell.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout heading=new LinearLayout(a);
  TextView back=text("‹ Back",14,0xff482049);
  back.setBackground(bg(0xffffea87,0xffffab2e,0xffffdf95,17));
  add(heading,back,36,1);add(heading,text(title,16,Color.WHITE),36,2.6f);
  shell.addView(heading);shell.addView(contents,new LinearLayout.LayoutParams(-1,-2,1));
  AlertDialog screen=new AlertDialog.Builder(a).setView(shell).create();
  detail=screen;back.setOnClickListener(v->screen.dismiss());screen.show();
  android.view.Window win=screen.getWindow();
  if(win!=null){
   android.util.DisplayMetrics dm=a.getResources().getDisplayMetrics();
   win.setBackgroundDrawableResource(android.R.color.transparent);
   win.setLayout(Math.min(dp(396),dm.widthPixels-dp(12)),Math.min(dp(408),(int)(dm.heightPixels*.68f)));
   win.setGravity(Gravity.CENTER);
  }
  return screen;
 }
 private void showLeague(){
  if(practice){
   LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
   box.addView(text("Ranking based on daily demo points played",14,Color.WHITE));
   box.addView(text("DEMO • Example rewards, no real payout",11,0xffffe49b));
   LinearLayout gifts=new LinearLayout(a);int[] prizes={20000,10000,5000,3000,1500};
   for(int i=0;i<5;i++){TextView card=text("No."+(i+1)+"\n💎\n"+prizes[i],12,0xffffe79f);card.setBackground(bg(0xff4d328d,0xff211344,0xffa581e9,12));add(gifts,card,78,1);}
   box.addView(gifts);
   java.util.ArrayList<Map<String,Object>> demo=new java.util.ArrayList<>();
   String[] names={"Demo Ruby","Demo Pearl","Demo Jade","Demo Amber","Demo Onyx"};
   for(int i=0;i<49;i++){Map<String,Object> m=new HashMap<>();m.put("name",i<5?names[i]:"Demo player "+(i+1));m.put("played",(long)(49-i)*200);demo.add(m);}
   Map<String,Object> own=new HashMap<>();own.put("name","You (test)");own.put("played",todayPlayed);demo.add(own);
   demo.sort((x,y)->Long.compare(num(y,"played",0),num(x,"played",0)));
   ScrollView scroll=new ScrollView(a);LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);
   for(int i=0;i<demo.size();i++){Map<String,Object> item=demo.get(i);LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);row.setBackground(bg(0xff674aaa,0xff48317f,0xff7658ae,8));row.addView(text(i==0?"🥇":i==1?"🥈":i==2?"🥉":String.valueOf(i+1),18,0xffffe6a0),dp(40),dp(50));row.addView(portrait(item,42,0xffcfb9ff),dp(42),dp(42));add(row,text(shortName(item),13,Color.WHITE),50,1.5f);add(row,text(String.valueOf(num(item,"played",0)),15,0xffffdf73),50,1);list.addView(row);}
   box.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));box.addView(text("Your net today: "+(todayWon-todayPlayed)+" test points",12,Color.WHITE));panel("Daily Top 50 • DEMO",box);return;
  }
  LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
  box.addView(text("Today • "+playerCount+" players • ranked by game diamonds played",12,Color.WHITE));
  LinearLayout gifts=new LinearLayout(a);
  for(int i=0;i<5;i++){
   String amount="—";
   if(i<leaders.size()&&leaders.get(i) instanceof Map)amount=String.valueOf(num((Map<?,?>)leaders.get(i),"bonus",0));
   TextView card=text("No."+(i+1)+"\n"+(i==0?"👑":i<3?"🎁":"💎")+"\n"+amount,12,0xffffe79f);
   card.setBackground(bg(0xff552586,0xff22134c,i==0?0xffffcf56:0xff965dce,12));
   add(gifts,card,68,1);
  }
  box.addView(gifts);box.addView(text("Estimated gifts • credited after midnight IST",11,0xffffde94));
  ScrollView scroll=new ScrollView(a);LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);
  int rank=0;
  for(Object obj:leaders){
   if(!(obj instanceof Map))continue;
   Map<?,?> item=(Map<?,?>)obj;rank++;
   LinearLayout row=new LinearLayout(a);row.setGravity(Gravity.CENTER_VERTICAL);
   row.setBackgroundColor(rank%2==0?0xff38256a:0xff513792);
   row.addView(text(rank==1?"🥇":rank==2?"🥈":rank==3?"🥉":String.valueOf(rank),14,Color.WHITE),dp(36),dp(52));
   row.addView(portrait(item,40,rank<=3?0xffffce61:0xffc1a5fa),dp(40),dp(40));
   TextView who=text(shortName(item),14,Color.WHITE);who.setSingleLine(true);who.setEllipsize(android.text.TextUtils.TruncateAt.END);
   add(row,who,50,1.7f);add(row,text(num(item,"wins",0)+" wins",12,0xffffdc77),50,1);
   list.addView(row);
  }
  if(rank==0)list.addView(text("Waiting for completed rounds",14,Color.WHITE));
  list.addView(text(leaderboard,12,0xffe0d8ff));
  box.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));panel("Daily Top 50 • "+rank,box);
 }
 private LinearLayout podiumView(boolean large){
  LinearLayout stage=new LinearLayout(a);stage.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
  stage.setBackground(bg(0xff211353,0xff623ba9,0xff9763dd,15));
  for(int place:new int[]{1,0,2}){
   Object raw=place<latestPodium.size()?latestPodium.get(place):null;
   boolean occupied=raw instanceof Map;
   Map<?,?> info=occupied?(Map<?,?>)raw:java.util.Collections.emptyMap();
   int rim=place==0?0xffffd354:place==1?0xffd9eaff:0xffffae83;
   int size=large||practice?(place==0?86:66):(place==0?43:35);
   LinearLayout slot=new LinearLayout(a);slot.setOrientation(LinearLayout.VERTICAL);slot.setGravity(Gravity.CENTER);
   slot.addView(text("Top "+(place+1),large?16:11,rim));
   if(practice)slot.addView(text("♛",place==0?30:23,rim),-1,dp(place==0?34:27));
   if(occupied)slot.addView(portrait(info,size,rim),dp(size),dp(size));
   else {TextView vacant=text("—",size/2,rim);vacant.setBackground(bg(0xff392365,0xff21144b,rim,size));slot.addView(vacant,dp(size),dp(size));}
   TextView who=text(occupied?shortName(info):"No winner",large?13:10,Color.WHITE);
   who.setSingleLine(true);who.setEllipsize(android.text.TextUtils.TruncateAt.END);slot.addView(who,-1,dp(large?23:17));
   TextView amount=text(occupied?(practice?"Points ":"💎 ")+num(info,"award",0):"—",large?15:11,0xffffed94);
   amount.setSingleLine(true);amount.setAutoSizeTextTypeUniformWithConfiguration(8,large?15:11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
   slot.addView(amount,-1,dp(large?30:21));
   stage.addView(slot,new LinearLayout.LayoutParams(0,-2,1));
  }
  return stage;
 }
 private void winnersSheet(){
  ScrollView sc=new ScrollView(a);LinearLayout content=new LinearLayout(a);content.setOrientation(LinearLayout.VERTICAL);
  content.addView(text(previous.getText().toString(),14,0xffffe390));
  content.addView(podiumView(true));sc.addView(content);panel("Round winners",sc);
 }
 private String leaderboard="Loading…";
 private String factor(int i){return practice?" ×"+MULT[i]:"";}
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
 private void showRounds(){

  ScrollView scroll=new ScrollView(a);
  LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);
  scroll.addView(list);
  if(receipts.isEmpty())list.addView(text("No completed picks yet",15,0xff493268));
  for(String row:receipts){
   android.text.SpannableStringBuilder visual=new android.text.SpannableStringBuilder(row);
   // Render both stored legacy receipts and new picks with the actual board artwork.
   for(int k=0;k<8;k++){
    if(icons[k]==null)continue;
    int from=0,at;
    while((at=visual.toString().indexOf(NAMES[k],from))>=0){
     int end=at+NAMES[k].length();
     visual.replace(at,end," ");
     android.graphics.drawable.BitmapDrawable image=new android.graphics.drawable.BitmapDrawable(a.getResources(),icons[k]);
     int size=dp(at<row.indexOf('\n')?34:25);
     image.setBounds(0,0,size,size);
     visual.setSpan(new android.text.style.ImageSpan(image),at,at+1,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
     from=at+1;
    }
   }
   TextView v=text("",14,0xffffffff);v.setText(visual);v.setLineSpacing(dp(5),1f);v.setGravity(Gravity.START);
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
  score.setText(practice?"💎 "+balance:huntBalanceKnown271?"Hunt points: "+balance+"  •  Today +"+todayWon:"Hunt points: —");
  if(today293!=null)today293.setText("Today\n+"+todayWon);updateLevel293();
  if(open&&huntBalanceKnown271)status.setText(stake>balance?"Choose a smaller amount":"Placed "+total+(practice?"  •  TEST ONLY":"  •  Live free-point pool"));
  if(practice){
   java.util.Arrays.fill(ranks,0);
   int[] frequency=new int[8];for(int outcome:results.values())if(outcome>=0&&outcome<8)frequency[outcome]++;
   for(int n=1;n<=4;n++){
    int best=-1;
    for(int k=0;k<8;k++)if(ranks[k]==0&&(bets[k]>0||frequency[k]>0)&&(best<0||bets[k]>bets[best]||(bets[k]==bets[best]&&frequency[k]>frequency[best])))best=k;
    if(best<0)break;
    ranks[best]=n;
   }
  }
  updateCards();
 }
 private final TextView[] chips=new TextView[5];
 private final int[] values={2,50,500,1,10};
 // Temporary QA switch; leave live backend disabled in this build.
 private static final boolean DUMMY_HUNT_ONLY292=false; // Shared free-point server round only.
 private boolean practice;
 private static final long TEST_START_BALANCE=200000L;
 private String practiceUid="";
 private TextView practiceButton276;
 private long localBalance=TEST_START_BALANCE,localRound=-1;
 private int localWin=-1;
 private final java.security.SecureRandom random=new java.security.SecureRandom();
 private void styleChips(){
  custom.setText("Custom Amount\n"+stake);
  for(int j=0;j<5;j++)chips[j].setBackground(bg(stake==values[j]?0xffffe575:0xffa2e7ff,stake==values[j]?0xffffa11b:0xff278ada,stake==values[j]?0xffffdc71:0xff9adfff,20));
 }
 private void settlePractice(long id,int win){
  // A local test round is settled once; this never credits the recharge wallet.
  if(id!=localRound||localWin>=0||win<0||win>=8)return;
  localWin=win;
  long paid=0;for(long n:bets)paid+=n;
  long credit=bets[win]*MULT[win];
  localBalance+=credit;localAward286=credit;
  refreshPracticeDay292();todayPlayed+=paid;todayWon+=credit;xp293=Math.min(26000,xp293+Math.min(26000,paid));updateLevel293();
  if(paid>0){
   receipts.add(0,receipt(id,win,paid,credit,bets));
   if(receipts.size()>12)receipts.remove(12);
  }
  remember(id,win);
  showPracticeResult286(id,win,credit);
 }
 private void showPracticeResult286(long id,int win,long credit){
  Map<String,Object> result=new HashMap<>();result.put("round",id);result.put("winner",win);
  result.put("winners",credit>0?1:0);result.put("myAward",credit);
  if(credit>0){Map<String,Object> own=new HashMap<>();
   com.google.firebase.auth.FirebaseUser account=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
   own.put("name",account!=null&&account.getDisplayName()!=null?account.getDisplayName():"You (test)");
   if(account!=null&&account.getPhotoUrl()!=null)own.put("photo",account.getPhotoUrl().toString());
   own.put("award",credit);result.put("podium",java.util.Collections.singletonList(own));
  }
  if(DUMMY_HUNT_ONLY292){
   java.util.ArrayList<Map<String,Object>> samples=new java.util.ArrayList<>();
   Object ownRows=result.get("podium");if(ownRows instanceof java.util.List)for(Object item:(java.util.List<?>)ownRows)if(item instanceof Map)samples.add((Map<String,Object>)item);
   for(int i=0;i<3;i++){Map<String,Object> bot=new HashMap<>();bot.put("name","Demo "+(char)('A'+i));bot.put("award",(1+Math.floorMod(id+7*i,10L))*MULT[win]);samples.add(bot);}
   samples.sort((x,y)->Long.compare(num(y,"award",0),num(x,"award",0)));result.put("podium",new java.util.ArrayList<>(samples.subList(0,Math.min(3,samples.size()))));result.put("winners",samples.size());
  }
  poster(result);
 }
 private String practiceDay292="";
 private void refreshPracticeDay292(){
  java.text.SimpleDateFormat day=new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.US);
  day.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
  String currentDay=day.format(new java.util.Date());
  if(!currentDay.equals(practiceDay292)){practiceDay292=currentDay;todayPlayed=0;todayWon=0;}
 }
 private android.content.SharedPreferences practiceStore(){
  com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
  return a.getSharedPreferences("huntSandbox276_"+practiceUid,0);
 }
 private void restorePractice(){
  android.content.SharedPreferences saved=practiceStore();
  xp293=saved.getLong("xp293",0);updateLevel293();
  practiceDay292=saved.getString("day292","");todayPlayed=saved.getLong("played292",0);todayWon=saved.getLong("won292",0);refreshPracticeDay292();
  localRound=saved.getLong("round",-1);localBalance=saved.getLong("balance",TEST_START_BALANCE);
  localWin=saved.getInt("winner",-1);destination=saved.getInt("destination",-1);localAward286=saved.getLong("award286",0);
  for(int i=0;i<8;i++)bets[i]=saved.getLong("bet"+i,0);
  for(int i=0;i<12;i++){
   String row=saved.getString("receipt"+i,null);
   if(row!=null)receipts.add(row);
   int win=saved.getInt("result"+i,-1);
   if(win>=0)remember(saved.getLong("id"+i,-1),win);
  }
  if(saved.getInt("period286",0)!=KingHuntSpin261.TEST_PERIOD){
   // Preserve pending virtual picks on upgrade without double settlement.
   if(localRound>=0&&localWin<0)settlePractice(localRound,destination>=0?destination:random.nextInt(8));
   localRound=-1;localWin=-1;destination=-1;localAward286=0;java.util.Arrays.fill(bets,0);savePractice();
  }
  // Restore the most recent test result when the panel is reopened.
  // Do not fabricate a personal award or a multiplayer winner count.
  if(!results.isEmpty()){
   long last=-1;for(long id:results.keySet())last=id;
   if(localRound==last&&localWin>=0)showPracticeResult286(last,localWin,localAward286);
   else if(last>=0){Map<String,Object> row=new HashMap<>();row.put("round",last);row.put("winner",results.get(last));poster(row);}
  }
 }
 private void savePractice(){
  android.content.SharedPreferences.Editor out=practiceStore().edit().clear()
   .putLong("xp293",xp293).putString("day292",practiceDay292).putLong("played292",todayPlayed).putLong("won292",todayWon)
   .putLong("round",localRound).putLong("balance",localBalance).putInt("winner",localWin).putInt("destination",destination).putInt("period286",KingHuntSpin261.TEST_PERIOD).putLong("award286",localAward286);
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
  long previousRound=localRound;int previousWinner=localWin;
  long now=System.currentTimeMillis(),r=Math.floorDiv(now,KingHuntSpin261.TEST_PERIOD);
  long phase=Math.floorMod(now,KingHuntSpin261.TEST_PERIOD);
  if(localRound!=r){spin=-1;
   if(r<localRound){autoEnabled293=false;if(auto293!=null)auto293.setText("Auto");}
   if(localRound>=0&&localWin<0){
    int win=destination>=0?destination:random.nextInt(8);settlePractice(localRound,win);
   }
   // Catch up only this device's empty TEST rounds; do not claim global server history.
   if(localRound>=0)for(long missing=Math.max(localRound+1,r-12);missing<r;missing++)remember(missing,random.nextInt(8));
   java.util.Arrays.fill(bets,0);localWin=-1;localAward286=0;localRound=r;destination=random.nextInt(8);
   if(autoEnabled293&&phase<KingHuntSpin261.TEST_PICK&&previousRound>=0&&r==previousRound+1){long sum=0;boolean valid=true;for(int i=0;i<8;i++){if(repeat293[i]<0||repeat293[i]>localBalance-sum){valid=false;break;}sum+=repeat293[i];}for(int i=0;i<8;i++)if(repeat293[i]>(9007199254740991L-(localBalance-sum))/MULT[i])valid=false;if(valid&&sum>0){System.arraycopy(repeat293,0,bets,0,8);localBalance-=sum;}else{autoEnabled293=false;auto293.setText("Auto");}}
  }
  if(destination<0){destination=random.nextInt(8);savePractice();}
  open=phase<KingHuntSpin261.TEST_PICK;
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
  round=r;anchorServer=now;anchorElapsed=SystemClock.elapsedRealtime();
  long start=r*KingHuntSpin261.TEST_PERIOD;
  revealAt=start+KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  boolean showingResult=phase>=KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  deadline=open?start+KingHuntSpin261.TEST_PICK:showingResult?start+KingHuntSpin261.TEST_PERIOD:revealAt;
  if(showingResult&&localWin<0)settlePractice(r,destination);
  winner=localWin;balance=localBalance;render();showTestPhase286(showingResult);
  if(previousRound!=localRound||previousWinner!=localWin||"pick".equals(action))savePractice();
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
 private void historySheet(){
  ScrollView sc=new ScrollView(a);LinearLayout list=new LinearLayout(a);list.setOrientation(LinearLayout.VERTICAL);sc.addView(list);
  if(practice){
   for(Map.Entry<Long,Integer> e:results.entrySet()){
    LinearLayout line=new LinearLayout(a);line.addView(animalImage(e.getValue()),dp(38),dp(38));
    add(line,text("#"+e.getKey()+"  •  Practice",13,0xff442166),40,1);list.addView(line,0);
   }
  }else for(Object obj:recentRows){
   if(!(obj instanceof Map))continue;
   Map<?,?> item=(Map<?,?>)obj;
   LinearLayout line=new LinearLayout(a);line.setGravity(Gravity.CENTER_VERTICAL);
   line.setBackgroundColor(list.getChildCount()%2==0?0xff332362:0xff48327e);
   line.addView(animalImage((int)num(item,"winner",-1)),dp(42),dp(42));
   String count=item.containsKey("winners")?num(item,"winners",0)+" winners":"Earlier draw";
   long end=num(item,"endedAt",0);
   java.text.SimpleDateFormat when=new java.text.SimpleDateFormat("MM-dd HH:mm",java.util.Locale.US);
   when.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Kolkata"));
   String stamp=end>0?when.format(new java.util.Date(end)):"";
   String mine=item.containsKey("myAward")?(Boolean.TRUE.equals(item.get("refund"))?"Returned ":"You won ")+num(item,"myAward",0)+" 💎":"—";
   add(line,text(mine,13,0xffffe297),52,1);
   TextView details=text(count+"\n"+stamp,12,Color.WHITE);details.setGravity(Gravity.END|Gravity.CENTER_VERTICAL);
   add(line,details,52,1);list.addView(line);
  }
  if(list.getChildCount()==0)list.addView(text("No completed rounds yet",15,0xff342255));
  panel(practice?"Demo round history":"Global winnings",sc);
 }
 private void poster(Map<?,?> row){
  long id=num(row,"round",-1);if(id==lastPoster)return;
  lastPoster=id;int w=(int)num(row,"winner",-1);
  if(w<0||w>=8)return;
  if(id==round-1||practice&&id==localRound){
   // Hold the completed result; the spin path itself has already reached it.
   flashed=w;flashEnd=SystemClock.elapsedRealtime()+1600;
  }
  if(icons[w]!=null){android.graphics.drawable.BitmapDrawable icon=new android.graphics.drawable.BitmapDrawable(a.getResources(),icons[w]);
   icon.setBounds(0,0,dp(19),dp(19));previous.setCompoundDrawables(icon,null,null,null);}else previous.setCompoundDrawables(null,null,null,null);
  String mine=row.containsKey("myAward")?(Boolean.TRUE.equals(row.get("refund"))?"  •  Returned ":"  •  You won ")+num(row,"myAward",0)+(practice?" test points":" points"):"";
  previous.setText(name(w)+" • "+(row.containsKey("winners")?num(row,"winners",0)+" winners":"Earlier draw")+mine);
  latestPodium=row.get("podium") instanceof java.util.List?(java.util.List<?>)row.get("podium"):java.util.Collections.emptyList();
  refreshPodium285();
 }
 private void refreshPodium285(){
  if(banner==null)return;
  banner.removeAllViews();banner.setVisibility(View.VISIBLE);
  banner.addView(podiumView(false),-1,-2);
  banner.setOnClickListener(v->winnersSheet());
 }
 void show(){
  LinearLayout body=new LinearLayout(a);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(5),dp(4),dp(5),dp(5));
  body.setBackground(bg(0xff7247cd,0xff190e44,0xffc898ff,18));
  LinearLayout head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);
  TextView move=text("✥",19,0xffe8ddff);move.setOnClickListener(v->{gravity293=gravity293==Gravity.CENTER?Gravity.TOP:gravity293==Gravity.TOP?Gravity.BOTTOM:Gravity.CENTER;resize293();});add(head,move,38,.6f);
  timer=text("HUNT",16,Color.WHITE);timer.setBackground(bg(0xff381776,0xff6137ac,0xffad7bf8,14));add(head,timer,42,2.6f);
  TextView help=text("?",20,Color.WHITE);help.setOnClickListener(v->showRules293());add(head,help,38,.65f);
  TextView expand=text("⤢",20,Color.WHITE);expand.setOnClickListener(v->{expanded293=!expanded293;resize293();});add(head,expand,38,.65f);
  TextView menu=text("☰",18,Color.WHITE);add(head,menu,34,.55f);
  TextView close=text("✕",17,Color.WHITE);close.setContentDescription("Close Hunt");close.setOnClickListener(v->dialog.dismiss());add(head,close,34,.55f);head.setBackground(bg(0xffb999ff,0xff6542c8,0xffc5a5ff,8));body.addView(head);
  LinearLayout strip=new LinearLayout(a);strip.setGravity(Gravity.CENTER_VERTICAL);
  league=text("🏆",17,0xffffe79a);league.setOnClickListener(v->showLeague());add(strip,league,34,.5f);
  score=text("Hunt points: —",12,Color.WHITE);score.setBackground(bg(0xff5d409d,0xff271955,0xff9274cf,8));score.setSingleLine(true);score.setAutoSizeTextTypeUniformWithConfiguration(8,12,1,android.util.TypedValue.COMPLEX_UNIT_SP);add(strip,score,34,1.3f);
  today293=text("Today\n+0",11,Color.WHITE);add(strip,today293,34,.85f);
  HorizontalScrollView recent=new HorizontalScrollView(a);recent.setHorizontalScrollBarEnabled(false);
  history=text("History ›",12,Color.WHITE);history.setSingleLine(true);history.setGravity(Gravity.CENTER_VERTICAL);history.setPadding(0,0,0,0);history.setMinimumHeight(dp(28));history.setOnClickListener(v->historySheet());recent.addView(history);add(strip,recent,32,1.2f);
  TextView more=text("☷",16,Color.WHITE);more.setOnClickListener(v->historySheet());add(strip,more,32,.24f);body.addView(strip);
  walletDisplay271=text("LIVE • free game points only",12,0xffffe79a);walletDisplay271.setContentDescription("Hunt points are separate from diamonds and cannot be bought or exchanged");body.addView(walletDisplay271,-1,dp(18));
  LinearLayout levels=new LinearLayout(a);levels.setGravity(Gravity.CENTER_VERTICAL);level293=text("Lv4",13,Color.WHITE);level293.setBackground(bg(0xffa67bf4,0xff6141ba,0xffc1a3ff,8));level293.setOnClickListener(v->showLevel293());add(levels,level293,28,.55f);progress293=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);progress293.setMax(1000);progress293.setProgressTintList(android.content.res.ColorStateList.valueOf(0xffffc955));progress293.setOnClickListener(v->showLevel293());add(levels,progress293,24,1.3f);
  previous=text("Last result",11,0xffffe99f);previous.setPadding(dp(4),0,dp(4),0);previous.setCompoundDrawablePadding(dp(3));previous.setOnClickListener(v->winnersSheet());previous.setBackground(bg(0xff765025,0xff33214d,0xffd7ad5a,9));add(levels,previous,30,2.2f);TextView chest=text("🎁",19,0xffffdd73);chest.setOnClickListener(v->showLevel293());add(levels,chest,30,.5f);body.addView(levels);
  body.addView(text("1. Select amount       2. Select animal",12,0xffcbb9ff),-1,dp(22));
  banner=new LinearLayout(a);
  board286=new LinearLayout(a);board286.setOrientation(LinearLayout.VERTICAL);body.addView(board286);
  result286=new LinearLayout(a);result286.setOrientation(LinearLayout.VERTICAL);result286.setGravity(Gravity.CENTER);result286.setBackground(bg(0xff21134f,0xff4a2687,0xffa47ae8,12));result286.setVisibility(View.GONE);body.addView(result286);
  resultTitle286=text("Round result",19,0xffffe79a);result286.addView(resultTitle286,-1,dp(54));
  result286.addView(text("Shared round winners",14,Color.WHITE),-1,dp(26));result286.addView(banner);refreshPodium285();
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
    TextView hot=text("",10,0xff592700);hot.setPadding(0,0,0,0);hot.setBackground(bg(0xffffdc65,0xffffa32e,0xffffedb4,5));hot.setVisibility(View.INVISIBLE);hotBadges286[i]=hot;card.addView(hot,-1,dp(15));
    card.addView(art,new LinearLayout.LayoutParams(-1,0,1));
    labels[i]=text("",12,0xffffea96);labels[i].setPadding(dp(2),0,dp(2),0);labels[i].setSingleLine(true);labels[i].setBackground(bg(0xdd75411d,0xdd422341,0xfff7c966,9));labels[i].setVisibility(View.GONE);
    art.addView(labels[i],new FrameLayout.LayoutParams(-2,dp(22),Gravity.CENTER));
    TextView multiplier=text(DUMMY_HUNT_ONLY292?"1:"+MULT[i]:NAMES[i],13,0xffffe6ff);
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
  status.setOnClickListener(v->{if(!practice&&!open&&!busy)call("view",-1);
   if(practice&&open&&balance==0&&total==0){localBalance=TEST_START_BALANCE;savePractice();practice253("view",-1);}});
  LinearLayout amounts=new LinearLayout(a);amounts.setBackground(bg(0xff9974ed,0xff5b3dbe,0xffc4a5ff,12));
  auto293=text("Auto",12,0xff183c65);auto293.setBackground(bg(0xffb6edff,0xff379ce3,0xffb7eaff,20));auto293.setOnClickListener(v->autoToggle293());add(amounts,auto293,44,.75f);
  for(int j=0;j<5;j++){int value=values[j];chips[j]=text("💎 "+value,13,0xff243469);chips[j].setOnClickListener(v->{if(open&&huntBalanceKnown271&&!busy){stake=value;styleChips();render();}});add(amounts,chips[j],44,1);if(j>=3)chips[j].setVisibility(View.GONE);}
  custom=text("",11,0xffffdc67);custom.setOnClickListener(v->choose());add(amounts,custom,44,1.45f);
  styleChips();body.addView(amounts);
  LinearLayout actions=new LinearLayout(a);batch=text("",11,0xffffe09d);splitButton=text("Split ›",12,Color.WHITE);
  batch.setOnClickListener(v->confirmBatch());splitButton.setOnClickListener(v->editAmounts());add(actions,batch,34,2);add(actions,splitButton,34,1);
  body.addView(actions);
  menu.setOnClickListener(v->{
   LinearLayout options=new LinearLayout(a);options.setOrientation(LinearLayout.VERTICAL);
   if(a instanceof PartyActivity)PartyActivity.addBoardMic255(a,options,room);
   options.addView(text(practice?"Offline test Hunt • no real wallet, gifts, prizes or multiplayer.":"Live multiplayer Hunt • free game points only. No recharge diamonds, cash, transfers or gift wallet. Solo or no match: refund.",13,0xff412563));
   AlertDialog settings=new AlertDialog.Builder(a).setTitle("Diamond Hunt").setView(options).setPositiveButton("Close",null).create();
   Button mine=new Button(a);mine.setText("My rounds");mine.setOnClickListener(x->{settings.dismiss();showRounds();});options.addView(mine);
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
  practiceButton276.setVisibility(View.GONE); auto293.setVisibility(View.GONE); levels.getChildAt(0).setVisibility(View.GONE); progress293.setVisibility(View.GONE); chest.setVisibility(View.GONE);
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
  leaderboard="Offline test only • no live rankings or prizes";
  league.setText("🏆");
  previous.setCompoundDrawables(null,null,null,null);previous.setText("Test result");
  walletDisplay271.setText("TEST ONLY • real wallet untouched");walletDisplay271.setOnClickListener(v->new AlertDialog.Builder(a).setTitle("Free demo balance").setMessage("Your Hunt points are separate from recharge diamonds. Reset test points to 200,000? Current picks must finish first.").setNegativeButton("Cancel",null).setPositiveButton("Reset",(d,w)->{if(current()&&open&&total==0){localBalance=TEST_START_BALANCE;savePractice();practice253("view",-1);}else Toast.makeText(a,"Wait for the next round",Toast.LENGTH_SHORT).show();}).show());walletDisplay271.setContentDescription("Local test points cannot be exchanged or gifted");
  practiceButton276.setText("DEMO HUNT • free test points only");practiceButton276.setEnabled(false);practiceButton276.setVisibility(View.GONE);
  restorePractice();styleChips();practice253("view",-1);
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
  if(result){long placed=0;for(long n:bets)placed+=n;resultTitle286.setText(placed==0?"You did not pick in this round!":localAward286>0?"You won "+localAward286+" test points":"No prize this round");}
 }
 private void tickPractice286(long now){
  long phase=Math.floorMod(now,KingHuntSpin261.TEST_PERIOD);
  long expected=Math.floorDiv(now,KingHuntSpin261.TEST_PERIOD);
  if(round!=expected||now>=deadline){practice253("view",-1);return;}
  boolean rolling=phase>=KingHuntSpin261.TEST_PICK&&phase<KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  boolean result=phase>=KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;
  long left=Math.max(0,(deadline-now+999)/1000);
  timer.setText((result?"Result":rolling?"Drawing":"Remaining")+"\n"+left+" s");
  timer.setTextColor(rolling?0xffffe371:0xffffe075);
  int lit=rolling?KingHuntSpin261.atDuration(round,phase-KingHuntSpin261.TEST_PICK,destination,KingHuntSpin261.TEST_SPIN):-1;
  if(lit!=spin){spin=lit;updateCards();}
  if(rolling)status.setText("Picks closed • drawing…");
  else if(result)status.setText("Round completed • next round shortly");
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
     status.setText(rolling?"Picks closed • drawing…":"Getting result…");
    }else if(SystemClock.elapsedRealtime()<flashEnd)lit=flashed;
    if(lit!=spin){spin=lit;updateCards();}
    if(rolling&&!practice&&destination<0&&!busy&&now>=retryStopAt){
     retryStopAt=now+700;call("view",-1);
    }
    if(now>=revealAt&&!busy){updateCards();call("view",-1);}
   }
   h.postDelayed(this,32);
  }
 };
 private void refresh(){
  h.removeCallbacks(poll);
  if(current())h.postDelayed(poll,round>=0&&deadline>0?Math.max(50,Math.min(open?1200:700,deadline-serverNow())):3000);
 }
 private final Runnable poll=()->call("view",-1);
 private void call(String action,int animal){if(!current()||busy)return;h.removeCallbacks(poll);if(practice){practice253(action,animal);return;}sending="pick".equals(action);busy=true;updateCards();Map<String,Object> data=new HashMap<>();data.put("roomId",room);data.put("history",round<0||historyRound!=round||serverNow()>=deadline);data.put("action",action);if("pick".equals(action)){data.put("round",round);if(animal==-2){
   java.util.ArrayList<Long> parts=new java.util.ArrayList<>();
   for(long value:allocation)parts.add(value);
   data.put("allocations",parts);
  }else{data.put("animal",animal);if(animal==-1)data.put("all",true);data.put("stake",stake);}data.put("expected",total);}final long sentAt=SystemClock.elapsedRealtime();FirebaseFunctions.getInstance().getHttpsCallable("diamondHunt258").call(data).addOnCompleteListener(task->{if(!current()||practice)return;busy=false;sending=false;if(!task.isSuccessful()){
  if(revealAt>0&&serverNow()>=revealAt-7000&&serverNow()<revealAt){
   open=false;deadline=revealAt;updateCards();refresh();return;
  }
  open=false;deadline=0;timer.setText("Syncing shared round…");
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
  updateCards();h.removeCallbacks(poll);h.postDelayed(poll,3000);return;}Object value=task.getResult().getData();if(!(value instanceof Map)){open=false;status.setText("Invalid server response");updateCards();refresh();return;}Map<?,?> m=(Map<?,?>)value;long next=num(m,"round",-1);revealAt=num(m,"revealAt",(next+1)*27000);if(next!=round){destination=-1;spin=-1;}round=next;int stop=(int)num(m,"stop",-1);if(stop>=0&&stop<8)destination=stop;deadline=num(m,"deadline",0);anchorElapsed=SystemClock.elapsedRealtime();anchorServer=num(m,"serverNow",0)+Math.min(500,Math.max(0,(anchorElapsed-sentAt)/2));open=Boolean.TRUE.equals(m.get("open"));winner=(int)num(m,"winner",-1);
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
   historyRound=round;results.clear();history.setText("No results yet");
   java.util.List<?> rows=(java.util.List<?>)m.get("history");
   recentRows=rows;
   if(!rows.isEmpty()&&rows.get(0) instanceof Map)poster((Map<?,?>)rows.get(0));
   for(int k=Math.min(11,rows.size()-1);k>=0;k--){
    if(!(rows.get(k) instanceof Map))continue;
    Map<?,?> row=(Map<?,?>)rows.get(k);remember(num(row,"round",-1),(int)num(row,"winner",-1));
   }
  }
  render();
  if(legacy)status.setText("Server update pending • one pick online");
  refresh();});}
 private static long num(Map<?,?> m,String k,long fallback){Object x=m.get(k);return x instanceof Number?((Number)x).longValue():fallback;}
 private String name(int i){return i>=0&&i<8?NAMES[i]:"—";}
 private void updateCards(){
  splitButton.setVisibility(split||practice?View.VISIBLE:View.GONE);
  splitButton.setEnabled(balance>0&&open&&!busy&&serverNow()<deadline);
  batch.setVisibility(multi||practice?View.VISIBLE:View.GONE);
  boolean enough=stake<=balance/8;
  batch.setText(enough?"All 8  •  💎 "+(stake*8):"All 8 • lower amount");
  batch.setEnabled(enough&&open&&!busy&&serverNow()<deadline);
  batch.setAlpha(batch.isEnabled()?1f:.55f);
  for(int i=0;i<8;i++){labels[i].setText(bets[i]>0?"💎 "+bets[i]:"");labels[i].setVisibility(bets[i]>0?View.VISIBLE:View.GONE);
  hotBadges286[i].setText(ranks[i]>0?"HOT "+ranks[i]:"");hotBadges286[i].setVisibility(ranks[i]>0?View.VISIBLE:View.INVISIBLE);
  cards[i].setContentDescription(name(i)+", placed "+bets[i]+" free points");
  boolean hot=spin>=0?spin==i:bets[i]>0;
  cards[i].setBackground(bg(spin==i?0xfff9ac40:hot?0xff9750e8:0xff7440bd,spin==i?0xff8a421e:0xff382173,hot?0xffffdf66:0xffbc9bff,12));
  // Preserve the exact board geometry: only the highlight drawable changes.
  cards[i].setScaleX(1f);cards[i].setScaleY(1f);
  cards[i].setEnabled(open&&(!legacy||total==0)&&stake<=balance&&!busy&&serverNow()<deadline);}}
}
