package com.kingplus.social;
import android.app.Activity;import android.app.AlertDialog;import android.graphics.*;import android.os.*;import android.view.*;import android.widget.*;import androidx.core.view.ViewCompat;import androidx.core.view.WindowInsetsCompat;
public final class KingCarromActivity extends Activity {
    private KingCarrom159 game;private Board board;private TextView status,score;private SeekBar power,position;private Button shoot;private double aimX=.5,aimY=.5;private boolean resumed,syncing,modeDialog;private int soundedShots=-1,shotStarted163=0;private final Handler handler=new Handler(Looper.getMainLooper());private final java.util.Random random=new java.util.Random();
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}private TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(5),0,dp(5));return t;}private Button button(String s){Button b=new KingGameFeedback162(this);b.setAllCaps(false);b.setText(s);return b;}
    @Override public void onCreate(Bundle state){super.onCreate(state);KingSoundFx.prepare(this);Object saved=state==null?null:state.getSerializable("match");game=saved instanceof KingCarrom159?(KingCarrom159)saved:new KingCarrom159(false);shotStarted163=game.shots;if(saved!=null&&game.finished)soundedShots=game.shots;LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(0xff14232c);ScrollView scroll=new ScrollView(this);LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(dp(12),dp(6),dp(12),dp(12));scroll.addView(page);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));Button back=button("‹ KING Carrom • Back");back.setOnClickListener(v->finish());page.addView(back);Button mode=button("New match / Change mode");mode.setOnClickListener(v->choose());page.addView(mode);score=label("",20);score.setBackgroundColor(0xff25414c);page.addView(score);status=label("",14);status.setTextColor(0xffffdfad);page.addView(status);board=new Board();page.addView(board,new LinearLayout.LayoutParams(-1,-2));page.addView(label("Green dots • striker path   /   Red dots • coin direction",13));position=new SeekBar(this);position.setMax(100);position.setProgress(50);page.addView(position);position.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int value,boolean from){if(from&&!syncing&&!game.botTurn()&&!game.rolling){if(!game.place(.17+.66*value/100.0))status.setText("Position blocked • choose another");board.invalidate();}}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){refresh();}});page.addView(label("Pull striker back and release  •  or tap to aim and set power",13));power=new SeekBar(this);power.setMax(100);power.setProgress(65);
    power.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
      public void onProgressChanged(SeekBar b,int v,boolean from){board.invalidate();shoot.setText("SHOOT  "+Math.max(16,v)+"%");}
      public void onStartTrackingTouch(SeekBar b){}
      public void onStopTrackingTouch(SeekBar b){}
    });page.addView(power);shoot=button("SHOOT  65%");shoot.setOnClickListener(v->{if(!game.botTurn()){if(game.shoot(aimX,aimY,Math.max(.16,power.getProgress()/100.0)))refresh();else status.setText("Aim forward and choose an open striker position");}});page.addView(shoot);Button rules=button("Rules • free practice");rules.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("KING Carrom • free-style").setMessage("2 players on one phone or play a bot. Pocket either color for 1 point. Queen is 3 points when covered by a regular coin in the same or next shot; if only queen remains, pocketing it completes the board. Striker foul returns one scored coin and any uncovered queen. A pocket earns another shot. Highest score after clearing the board wins. No Diamonds or cash prizes.").setPositiveButton("OK",null).show());page.addView(rules);setContentView(root);ViewCompat.setOnApplyWindowInsetsListener(root,(v,i)->{androidx.core.graphics.Insets b=i.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(b.left,b.top,b.right,b.bottom);return i;});ViewCompat.requestApplyInsets(root);refresh();if(saved==null)choose();}
    private void choose(){modeDialog=true;handler.removeCallbacksAndMessages(null);new AlertDialog.Builder(this).setTitle("Carrom mode").setItems(new String[]{"2 players • same phone","You vs KING Bot"},(d,n)->{game=new KingCarrom159(n==1);soundedShots=-1;shotStarted163=0;aimX=aimY=.5;refresh();}).setOnDismissListener(d->{modeDialog=false;refresh();}).show();}
    private void refresh(){if(game.rolling&&game.shots>shotStarted163){shotStarted163=game.shots;if(resumed)KingSoundFx.level(this);}if(game.finished&&game.shots!=soundedShots){soundedShots=game.shots;KingSoundFx.win(this);}score.setText("P1  "+game.points[0]+"   •   "+(game.bot?"BOT":"P2")+"  "+game.points[1]);status.setText((game.finished?"Match finished":game.botTurn()?"Bot turn":"Player "+(game.turn+1)+" turn")+"\n"+game.message);boolean active=!game.finished&&!game.rolling&&!game.botTurn();shoot.setEnabled(active);power.setEnabled(active);position.setEnabled(active);syncing=true;position.setProgress((int)Math.round((game.striker().x-.17)/.66*100));syncing=false;board.invalidate();handler.removeCallbacksAndMessages(null);if(resumed&&!modeDialog&&game.rolling)handler.postDelayed(()->{for(int i=0;i<2&&game.rolling;i++)game.step();if(game.rolling){board.invalidate();tick();}else refresh();},16);else if(resumed&&!modeDialog&&game.botTurn())handler.postDelayed(()->{if(resumed&&!modeDialog&&game.botTurn()){game.botShot(random);refresh();}},700);}
    private void tick(){if(resumed&&!modeDialog&&game.rolling)handler.postDelayed(()->{for(int i=0;i<2&&game.rolling;i++)game.step();if(game.rolling){board.invalidate();tick();}else refresh();},16);}
    @Override protected void onResume(){super.onResume();resumed=true;refresh();}@Override protected void onPause(){resumed=false;handler.removeCallbacksAndMessages(null);super.onPause();}@Override protected void onSaveInstanceState(Bundle b){b.putSerializable("match",game);super.onSaveInstanceState(b);}
    private final class Board extends View {final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Board(){super(KingCarromActivity.this);setContentDescription("Carrom board; tap to aim, use striker and power sliders and Shoot button");}protected void onMeasure(int w,int h){int s=MeasureSpec.getSize(w);setMeasuredDimension(s,s);}void color(int c){p.setColor(c);p.setStyle(Paint.Style.FILL);}protected void onDraw(Canvas c){super.onDraw(c);float s=getWidth();KingCarromTable253.table(c,p,s);KingCarrom159.Disc striker=game.striker();if(!game.rolling&&!game.finished&&!game.botTurn()&&!striker.out){KingCarromTable253.guide(c,p,s,striker.x,striker.y,aimX,aimY,power.getProgress(),game.discs);}
for(KingCarrom159.Disc d:game.discs)if(!d.out){if(game.rolling)KingCarromTable253.motion(c,p,s,d.x,d.y,d.vx,d.vy,d.type);KingCarromTable253.coin(c,p,(float)d.x*s,(float)d.y*s,(float)d.radius()*s,d.type);}}
private boolean pull253,slide253;
private double startX253,startY253;
private long stamp253;
@Override public boolean onTouchEvent(MotionEvent e){
 int action=e.getActionMasked();
 if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN||game.rolling||game.finished||game.botTurn()){
  pull253=slide253=false;getParent().requestDisallowInterceptTouchEvent(false);return false;
 }
 double x=Math.max(0,Math.min(1,e.getX()/getWidth())),y=Math.max(0,Math.min(1,e.getY()/getHeight()));
 double sx=game.striker().x,sy=game.striker().y;
 if(action==MotionEvent.ACTION_DOWN){
  startX253=x;startY253=y;stamp253=game.shots;
  pull253=Math.hypot(x-sx,y-sy)<.071;
  slide253=!pull253&&Math.abs(y-sy)<.055;
  getParent().requestDisallowInterceptTouchEvent(true);
 }
 if(stamp253!=game.shots){pull253=slide253=false;getParent().requestDisallowInterceptTouchEvent(false);return false;}
 boolean fire=false;
 if(slide253){
  int at=Math.max(0,Math.min(100,(int)Math.round(100*(x-.17)/.66)));
  if(game.place(.17+.66*at/100.0))position.setProgress(at);
 }else if(pull253){
  double dx=startX253-x,dy=startY253-y,len=Math.hypot(dx,dy);
  if(len>.025){
   double scale=.16/len;
   aimX=sx+dx*scale;aimY=sy+dy*scale;
   power.setProgress(Math.min(100,(int)Math.round(len*520)));
   fire=action==MotionEvent.ACTION_UP&&len>.04&&(sy>.5?dy<-.012:dy>.012);
  }
 }else{aimX=x;aimY=y;}
 
 invalidate();
 if(action==MotionEvent.ACTION_UP){
  getParent().requestDisallowInterceptTouchEvent(false);pull253=slide253=false;performClick();
  if(fire&&shoot.isEnabled())shoot.performClick();
 }
 return true;
}
public boolean performClick(){return super.performClick();}}
}
