package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Random;

public class GamePlayActivity extends Activity {
    private static final int PURPLE=0xff8a49ed, BG=0xff130a25, CARD=0xff33204f, MUTED=0xffcfc4df;
    private final Random random=new Random();
    private LinearLayout page;
    private final Button[] cells=new Button[9];
    private final char[] board=new char[9];
    private boolean finished;
    private int memoryRound10028;
    private TextView status;
    private int ludoYou=0,ludoBot=0;
    private Runnable cancelReaction10036;
    private Runnable cancelMemory10043;
    @Override protected void onPause(){
        if(cancelMemory10043!=null)cancelMemory10043.run();
        if(cancelReaction10036!=null){cancelReaction10036.run();cancelReaction10036=null;}
        super.onPause();
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);KingSoundFx.prepare(this);
        String game=getIntent().getStringExtra("game");
        // Exercise the archived five-map UI only in the isolated instrumentation build.
        if ("profileQa".equals(BuildConfig.BUILD_TYPE) && "Treasure Hunt".equals(game)
                && getIntent().getBooleanExtra("qaArchivedHunt", false)) {
            showHunt();
            return;
        }
        if("chess".equalsIgnoreCase(game)){startActivity(new android.content.Intent(this,KingLiveChessActivity.class).putExtra("local253",true));finish();return;}
        boolean localMe=getIntent().getBooleanExtra("localMe352",false)
            &&KingGameRoutes980.playableLocal(game)&&!"hunt".equals(KingGameRoutes980.localGame(game));
        if(!localMe&&!"ludo".equals(KingGameRoutes980.localGame(game))&&!"carrom".equals(KingGameRoutes980.localGame(game))){KingNav.openMainTab(this,1);finish();return;}
        String canonical=KingGameRoutes980.localGame(game);if(canonical!=null)game=canonical;
        if("rps".equals(game))showRps();
        else if("dice".equals(game))showDice();
        else if("guess".equals(game))showGuess();
        else if("ludo".equals(game)){startActivity(new android.content.Intent(this,KingLudoLobbyActivity.class));finish();}
        else if("carrom".equals(game)){startActivity(new android.content.Intent(this,KingCarromActivity.class));finish();}
        else if("slot".equals(game))showSlot();
        else if("coin".equals(game))showCoin();
        else if("memory".equals(game))showMemory();
        else if("reaction".equals(game))showReactionTap();
        else if("highlow".equals(game))showHighLow();
        else if("wheel".equals(game))showWheel();
        else if("sheep".equals(game))showSheepFight();
        else if("werewolf".equals(game))showWerewolf();
        else if("spy".equals(game))showSpy();
        else if("draw".equals(game))showDrawGuess();
        else if("bingo".equals(game))showBingo();
        else if("zoo".equals(game))showZoo();
        else if("hunt".equals(game))showHunt();
        else if("domino".equals(game))showDomino();
        else if("tic_tac_toe".equals(game))showTicTacToe();
        else {base("Game unavailable","Return to Games and choose a supported title.");}
    }

    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String text,int size,int color,boolean bold){TextView v=new TextView(this);v.setText(text);v.setTextSize(size);v.setTextColor(color);if(bold)v.setTypeface(null,Typeface.BOLD);v.setPadding(dp(8),dp(8),dp(8),dp(8));return v;}
    private Button action(String text){Button b=new KingGameFeedback162(this);b.setText(text);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setAllCaps(false);b.setBackground(bg(PURPLE,16));return b;}
    private void base(String title,String sub){
        if(cancelMemory10043!=null){cancelMemory10043.run();cancelMemory10043=null;}
        if(cancelReaction10036!=null){cancelReaction10036.run();cancelReaction10036=null;}
        ++memoryRound10028; // invalidate delayed flips from a discarded game screen
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(dp(18),dp(18),dp(18),dp(24));android.widget.ScrollView scroll=new android.widget.ScrollView(this);scroll.setFillViewport(true);scroll.addView(page);root.addView(scroll,new LinearLayout.LayoutParams(-1,-1));
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back=label("‹",34,Color.WHITE,true);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());head.addView(back,new LinearLayout.LayoutParams(dp(52),dp(52)));
        LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.addView(label(title,24,Color.WHITE,true));info.addView(label(sub,12,MUTED,false));head.addView(info,new LinearLayout.LayoutParams(0,-2,1));page.addView(head);
        setSafe(root);
    }
    private void setSafe(View root){setContentView(root);final int l=root.getPaddingLeft(),t=root.getPaddingTop(),r=root.getPaddingRight(),b=root.getPaddingBottom();ViewCompat.setOnApplyWindowInsetsListener(root,(v,in)->{Insets bars=in.getInsets(WindowInsetsCompat.Type.systemBars());v.setPadding(l,t+bars.top,r,b+bars.bottom);return in;});ViewCompat.requestApplyInsets(root);}

    private void showTicTacToe(){
        finished=false;
        base("Tic Tac Toe","You play X");
        for(int i=0;i<9;i++)board[i]=' ';
        status=label("Your turn",17,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(48)));
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(dp(8),dp(8),dp(8),dp(8));grid.setBackground(bg(CARD,18));
        for(int r=0;r<3;r++){LinearLayout row=new LinearLayout(this);for(int c=0;c<3;c++){int idx=r*3+c;Button b=action("");b.setTextSize(30);b.setBackground(bg(0xff4a3268,12));b.setOnClickListener(v->playCell(idx));cells[idx]=b;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(86),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(b,lp);}grid.addView(row);}page.addView(grid,new LinearLayout.LayoutParams(-1,-2));
        Button again=action("New Game");again.setOnClickListener(v->showTicTacToe());LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(52));ap.setMargins(0,dp(14),0,0);page.addView(again,ap);
    }
    private void playCell(int idx){if(finished||board[idx]!=' ')return;board[idx]='X';cells[idx].setText("X");if(check('X')){finishTtt("You win 👑");return;}if(full()){finishTtt("Draw");return;}int bot=kingBotCell10023();board[bot]='O';cells[bot].setText("O");if(check('O'))finishTtt("KING Bot wins");else if(full())finishTtt("Draw");else status.setText("Your turn");}
    private int kingBotCell10023(){
        int[][] lines10023={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
        for(char player10023:new char[]{'O','X'})for(int[] line10023:lines10023){
            int occupied10023=0,empty10023=-1;
            for(int pos10023:line10023){
                if(board[pos10023]==player10023)occupied10023++;
                if(board[pos10023]==' ')empty10023=pos10023;
            }
            if(occupied10023==2&&empty10023>=0)return empty10023;
        }
        if(board[4]==' ')return 4;
        int count10023=0;for(char ch10023:board)if(ch10023==' ')count10023++;
        int pick10023=random.nextInt(count10023);
        for(int i10023=0;i10023<board.length;i10023++)if(board[i10023]==' '&&pick10023--==0)return i10023;
        return 0;
    }
    private boolean full(){for(char c:board)if(c==' ')return false;return true;}
    private boolean check(char p){int[][] w={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};for(int[] a:w)if(board[a[0]]==p&&board[a[1]]==p&&board[a[2]]==p)return true;return false;}
    private void finishTtt(String msg){finished=true;status.setText(msg);if(msg.startsWith("You win"))KingSoundFx.win(this);}

    private void showLudo(){
        base("Ludo Race","Local KING Bot practice • first to 30 (not online multiplayer)");
        ludoYou=0;ludoBot=0;
        status=label(ludoBoard(),18,0xffffd768,true);status.setGravity(Gravity.CENTER);
        page.addView(status,new LinearLayout.LayoutParams(-1,dp(150)));
        Button roll=action("🎲 Roll & Move");
        roll.setOnClickListener(v->{ludoRoll();if(ludoYou>=30||ludoBot>=30)roll.setEnabled(false);});
        page.addView(roll,new LinearLayout.LayoutParams(-1,dp(60)));
        Button again10030=action("🔄 New Ludo Bot Race");
        again10030.setOnClickListener(v->showLudo());
        LinearLayout.LayoutParams againLp10030=new LinearLayout.LayoutParams(-1,dp(54));
        againLp10030.topMargin=dp(10);page.addView(again10030,againLp10030);
    }
    private String raceBar(int n){int filled=Math.min(10,n/3);StringBuilder b=new StringBuilder();for(int i=0;i<10;i++)b.append(i<filled?"■":"□");return b.toString();}
    private String ludoBoard(){return "YOU  "+raceBar(ludoYou)+"  "+ludoYou+"/30\n\nBOT  "+raceBar(ludoBot)+"  "+ludoBot+"/30";}
    private void ludoRoll(){if(ludoYou>=30||ludoBot>=30)return;int you=1+random.nextInt(6),bot=1+random.nextInt(6);ludoYou=Math.min(30,ludoYou+you);ludoBot=Math.min(30,ludoBot+bot);status.setText(ludoBoard()+"\n\nYou rolled "+you+" • Bot "+bot+(ludoYou>=30?"\n🏆 YOU WIN":ludoBot>=30?"\nKING Bot wins":""));}

    private KingGameMatch161 series;
    private void seriesStart(){series=new KingGameMatch161(3);}
    private void seriesResult(int result,String message){if(series.record(result)){status.setText(message+"\n"+series.score());if(result>0)KingSoundFx.win(this);}}
    private void replay(String label,Runnable restart){Button again=action(label);again.setOnClickListener(v->restart.run());page.addView(again,new LinearLayout.LayoutParams(-1,dp(54)));}
    private void showSlot(){
        base("Lucky Slot","Free 5-spin practice • no money or Diamonds");final int[] rounds={0},points={0};
        status=label("🍒  ⭐  💎",26,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(145)));
        Button spin=action("Spin FREE");spin.setOnClickListener(v->{if(rounds[0]>=5)return;String[] a={"🍒","⭐","💎","👑","🍋"};String x=a[random.nextInt(a.length)],y=a[random.nextInt(a.length)],z=a[random.nextInt(a.length)];int gain=x.equals(y)&&y.equals(z)?10:x.equals(y)||y.equals(z)||x.equals(z)?2:0;points[0]+=gain;rounds[0]++;status.setText(x+"  "+y+"  "+z+"\nPoints "+points[0]+" • Spins "+rounds[0]+"/5"+(rounds[0]==5?"\nMatch over":""));if(rounds[0]==5)spin.setEnabled(false);});page.addView(spin,new LinearLayout.LayoutParams(-1,dp(60)));replay("New free round",()->showSlot());
    }

    private void showCoin(){
        base("Coin Toss","Free • first to 3 wins");seriesStart();status=label("Choose Heads or Tails",22,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(140)));LinearLayout row=new LinearLayout(this);Button h=action("👑 Heads"),t=action("⭐ Tails");h.setOnClickListener(v->coinPick(true));t.setOnClickListener(v->coinPick(false));row.addView(h,new LinearLayout.LayoutParams(0,dp(58),1));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(58),1);p.setMargins(dp(8),0,0,0);row.addView(t,p);page.addView(row);replay("New match",()->showCoin());
    }
    private void coinPick(boolean heads){if(series.finished())return;boolean result=random.nextBoolean();seriesResult(result==heads?1:-1,result?"HEADS":"TAILS");}

    private void showRps(){
        base("Rock Paper Scissors","First to 3 wins");seriesStart();
        status=label("Choose your move",19,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(132)));
        String[] names={"✊ Rock","✋ Paper","✌ Scissors"};for(int i=0;i<3;i++){final int pick=i;Button b=action(names[i]);b.setOnClickListener(v->playRps(pick));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(58));lp.setMargins(0,dp(7),0,0);page.addView(b,lp);}replay("New match",()->showRps());}
    private void playRps(int you){if(series.finished())return;int bot=random.nextInt(3);String[] n={"Rock","Paper","Scissors"};seriesResult(KingGameMatch161.rps(you,bot),"You: "+n[you]+" • Bot: "+n[bot]);}

    private void showDice(){
        base("Dice Duel","First to 3 wins");seriesStart();
        status=label("Tap Roll Dice",20,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(132)));
        Button roll=action("🎲 Roll Dice");roll.setOnClickListener(v->{if(series.finished())return;int you=1+random.nextInt(6),bot=1+random.nextInt(6);seriesResult(Integer.compare(you,bot),"You rolled "+you+" • Bot "+bot);});page.addView(roll,new LinearLayout.LayoutParams(-1,dp(60)));replay("New match",()->showDice());
    }

    private void showGuess(){
        base("Guess the Number","Real playable puzzle • 1 to 20");
        final int[] target={1+random.nextInt(20)};final boolean[] solved={false};
        final int[] attempts10029={0};
        status=label("Guess 1 to 20 • 6 attempts",18,0xffffd768,true);
        page.addView(status,new LinearLayout.LayoutParams(-1,dp(70)));
        EditText input=new EditText(this);input.setHint("Enter guess");input.setTextColor(Color.WHITE);input.setHintTextColor(0xff998eaa);input.setSingleLine(true);input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);input.setBackground(bg(CARD,16));input.setPadding(dp(14),0,dp(14),0);page.addView(input,new LinearLayout.LayoutParams(-1,dp(54)));
        Button guess=action("Guess");guess.setOnClickListener(v->{try{
            if(solved[0])return;
            int g=Integer.parseInt(input.getText().toString().trim());
            if(g<1||g>20){Toast.makeText(this,"Enter a number 1–20",Toast.LENGTH_SHORT).show();return;}
            attempts10029[0]++;
            if(g==target[0]){
                solved[0]=true;guess.setEnabled(false);
                status.setText("Correct! 👑 Number was "+target[0]+" • "+attempts10029[0]+" attempts");
                KingSoundFx.win(this);
            }else if(attempts10029[0]>=6){solved[0]=true;guess.setEnabled(false);status.setText("Round lost • number was "+target[0]);}else status.setText((g<target[0]?"Too low • try higher":"Too high • try lower")
                +" • "+attempts10029[0]+" guesses");
        }catch(Exception e){Toast.makeText(this,"Enter a number 1–20",Toast.LENGTH_SHORT).show();}});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(56));lp.setMargins(0,dp(10),0,0);page.addView(guess,lp);
        Button again10029=action("🔄 New Number");
        again10029.setOnClickListener(v->showGuess());
        LinearLayout.LayoutParams next10029=new LinearLayout.LayoutParams(-1,dp(54));
        next10029.topMargin=dp(10);page.addView(again10029,next10029);
    }
    private void showMemory(){
        base("Memory Match","Find all four pairs");
        final TextView scoreView=label("Pairs 0/4 • Attempts 0",16,0xffffd768,true);page.addView(scoreView);final int[] memoryAttempts={0};
        final int memoryTicket10028=memoryRound10028;
        String[] vals={"👑","💎","🦁","🌹","👑","💎","🦁","🌹"};
        for(int i=vals.length-1;i>0;i--){int j=random.nextInt(i+1);String q=vals[i];vals[i]=vals[j];vals[j]=q;}
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);final int[] first={-1};final boolean[] done=new boolean[8];final Button[] bs=new Button[8];final int[] pairs={0};final boolean[] comparing={false};
        final Runnable[] delayedMemory10043={null};final View[] flipView10043={null};
        cancelMemory10043=()->{
            if(delayedMemory10043[0]!=null&&flipView10043[0]!=null)
                flipView10043[0].removeCallbacks(delayedMemory10043[0]);
            delayedMemory10043[0]=null;flipView10043[0]=null;
            for(int i=0;i<bs.length;i++)if(bs[i]!=null&&!done[i])bs[i].setText("?");
            first[0]=-1;comparing[0]=false;
        };
        for(int r=0;r<2;r++){LinearLayout row=new LinearLayout(this);for(int c=0;c<4;c++){int k=r*4+c;Button b=action("?");b.setTextSize(26);bs[k]=b;b.setOnClickListener(v->{if(done[k]||comparing[0])return;b.setText(vals[k]);if(first[0]<0){first[0]=k;return;}int f=first[0];if(f==k)return;memoryAttempts[0]++;if(vals[f].equals(vals[k])){done[f]=done[k]=true;pairs[0]++;scoreView.setText("Pairs "+pairs[0]+"/4 • Attempts "+memoryAttempts[0]);first[0]=-1;if(pairs[0]==4){Toast.makeText(this,"Memory cleared 👑",Toast.LENGTH_SHORT).show();KingSoundFx.win(this);}}else{scoreView.setText("Pairs "+pairs[0]+"/4 • Attempts "+memoryAttempts[0]);comparing[0]=true;Runnable flip10043=()->{if(!KingSixPages10040.currentGameRound(memoryTicket10028,memoryRound10028)||isFinishing()||isDestroyed())return;bs[f].setText("?");bs[k].setText("?");first[0]=-1;comparing[0]=false;delayedMemory10043[0]=null;flipView10043[0]=null;};delayedMemory10043[0]=flip10043;flipView10043[0]=b;b.postDelayed(flip10043,650);}});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(74),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(b,lp);}grid.addView(row);}page.addView(grid);
        Button restart10024=action("🔄 New Memory Game");
        restart10024.setOnClickListener(v->showMemory());
        LinearLayout.LayoutParams lp10024=new LinearLayout.LayoutParams(-1,dp(54));
        lp10024.topMargin=dp(12);page.addView(restart10024,lp10024);
    }


    private void showReactionTap(){
        base("Reaction Tap","Tap only when GO appears");
        final TextView roundStatus=label("Wait…",28,0xffffd768,true);
        roundStatus.setGravity(Gravity.CENTER);page.addView(roundStatus,new LinearLayout.LayoutParams(-1,dp(120)));
        Button tap=action("TAP");final long[] go={0};final boolean[] ended={false};
        final Runnable signal=()->{if(!ended[0]&&!isFinishing()&&!isDestroyed()){roundStatus.setText("GO! ⚡");go[0]=android.os.SystemClock.elapsedRealtime();}};
        tap.setOnClickListener(v->{if(ended[0])return;ended[0]=true;roundStatus.removeCallbacks(signal);tap.setEnabled(false);if(go[0]==0){roundStatus.setText("Too early • try again");return;}long ms=android.os.SystemClock.elapsedRealtime()-go[0];roundStatus.setText(ms+" ms"+(ms<350?" • FAST 👑":" • Keep trying"));});
        page.addView(tap,new LinearLayout.LayoutParams(-1,dp(70)));
        Button retry=action("Try again");retry.setOnClickListener(v->{ended[0]=true;roundStatus.removeCallbacks(signal);showReactionTap();});page.addView(retry,new LinearLayout.LayoutParams(-1,dp(54)));
        cancelReaction10036=()->{
            roundStatus.removeCallbacks(signal);
            if(!ended[0]){ended[0]=true;tap.setEnabled(false);
                roundStatus.setText("Round paused • tap Try again");}
        };
        roundStatus.postDelayed(signal,1200+random.nextInt(2200));
    }

    private void showHighLow(){
        base("High / Low","Guess the next card • first to 3 wins");seriesStart();final int[] cur={1+random.nextInt(13)};status=label("Card: "+cur[0],28,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(140)));LinearLayout row=new LinearLayout(this);Button high=action("⬆ Higher"),low=action("⬇ Lower");high.setOnClickListener(v->highLow(cur,true));low.setOnClickListener(v->highLow(cur,false));row.addView(high,new LinearLayout.LayoutParams(0,dp(60),1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(60),1);lp.setMargins(dp(8),0,0,0);row.addView(low,lp);page.addView(row);replay("New match",()->showHighLow());
    }
    private void highLow(int[] cur,boolean higher){if(series.finished())return;int next=1+random.nextInt(13);int result=next==cur[0]?0:(higher?next>cur[0]:next<cur[0])?1:-1;seriesResult(result,"Previous "+cur[0]+" • Next "+next);cur[0]=next;}

    private void showWheel(){
        base("Lucky Wheel","Free 5-spin challenge • points only");final int[] rounds={0},score={0};status=label("🎡 Ready",25,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(145)));Button spin=action("SPIN");spin.setOnClickListener(v->{if(rounds[0]>=5)return;String[] r={"Rose","Star","Crown","Party","Diamond","Lion"};int n=random.nextInt(r.length);score[0]+=n+1;rounds[0]++;status.setText("🎡 "+r[n]+" +"+(n+1)+"\nPoints "+score[0]+" • Spins "+rounds[0]+"/5"+(rounds[0]==5?"\nMatch over":""));if(rounds[0]==5)spin.setEnabled(false);});page.addView(spin,new LinearLayout.LayoutParams(-1,dp(64)));replay("New free round",()->showWheel());
    }

    private void showSheepFight(){
        base("Sheep Fight","Train your sheep, then battle KING Bot");
        final int[] power={45},training={3};status=label("🐑 Power: "+power[0]+"\nTrain before battle",22,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(120)));
        Button train=action("🏋 Train +5 to +15");train.setOnClickListener(v->{if(training[0]<=0)return;training[0]--;int gain=5+random.nextInt(11);power[0]=Math.min(100,power[0]+gain);status.setText("🐑 Power: "+power[0]+"\n+"+gain+" • "+training[0]+" training moves left");});page.addView(train,new LinearLayout.LayoutParams(-1,dp(58)));
        Button fight=action("⚔ Battle");LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,dp(60));fp.setMargins(0,dp(8),0,0);fight.setOnClickListener(v->{int bot=45+random.nextInt(56);boolean win=power[0]>bot;
            status.setText("YOU "+power[0]+"  vs  BOT "+bot+"\n"+(power[0]==bot?"Draw":win?"🏆 YOU WIN":"Bot wins")
                +"\nNext match power resets to 45 • train again");
            if(win)KingSoundFx.win(this);power[0]=45;training[0]=3;});page.addView(fight,fp);
        Button newFight10033=action("🔄 New Sheep Battle");
        newFight10033.setOnClickListener(v->showSheepFight());
        LinearLayout.LayoutParams fresh10033=new LinearLayout.LayoutParams(-1,dp(54));
        fresh10033.topMargin=dp(10);page.addView(newFight10033,fresh10033);
    }

    private void showWerewolf(){
        base("Werewolf","Single-player deduction round");
        final String[] names={"Asha","Ravi","Mira","Kabir"};final int wolf=random.nextInt(names.length);final int[] turns={2};final boolean[] voted10025={false};final boolean[] investigated=new boolean[4];final int decoy=(wolf+1+random.nextInt(3))%4;
        status=label("A werewolf is hiding. You have 2 investigations.",18,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(90)));
        for(int i=0;i<names.length;i++){final int k=i;Button b=action("🔍 Investigate "+names[i]);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(54));lp.setMargins(0,dp(5),0,0);b.setOnClickListener(v->{if(turns[0]<=0||voted10025[0]||investigated[k])return;investigated[k]=true;b.setEnabled(false);turns[0]--;boolean suspicious=k==wolf||k==decoy;status.setText(names[k]+(suspicious?" looks suspicious 🐺":" seems calm 🙂")+"\nInvestigations left: "+turns[0]);});page.addView(b,lp);}
        Button vote=action("🗳 Vote for Werewolf");LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,dp(58));vp.setMargins(0,dp(10),0,0);vote.setOnClickListener(v->{if(voted10025[0])return;
            new android.app.AlertDialog.Builder(this).setTitle("Final Vote")
                .setItems(names,(d,w)->{if(voted10025[0])return;voted10025[0]=true;vote.setEnabled(false);
                    boolean win=w==wolf;status.setText((win?"🏆 Correct! ":"Wrong vote • ")+names[wolf]+" was the Werewolf");
                    if(win)KingSoundFx.win(this);}).show();});page.addView(vote,vp);
        Button newRound10025=action("🔄 New Werewolf Round");newRound10025.setOnClickListener(v->showWerewolf());
        page.addView(newRound10025,new LinearLayout.LayoutParams(-1,dp(54)));
    }

    private void showSpy(){
        base("Spy Game","Find the spy from secret clues");
        final String[] people={"Player 1","Player 2","Player 3","Player 4"};final int spy=random.nextInt(4);final boolean[] voted10025={false};final String[] locations={"Airport","Beach","School","Cinema","Market"};final String loc=locations[random.nextInt(locations.length)];final String spyAnswer=new String[]{"Maybe crowded?","I saw people","Hard to say"}[random.nextInt(3)];
        status=label("Location: "+loc+"\nOne player has no location clue.",18,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(100)));
        for(int i=0;i<4;i++){final int k=i;Button b=action("💬 Ask "+people[i]);b.setOnClickListener(v->{if(voted10025[0])return;String clue=k==spy?spyAnswer:spyClue(loc);status.setText(people[k]+": \""+clue+"\"\nWho is the spy?");});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.setMargins(0,dp(5),0,0);page.addView(b,lp);}
        Button vote=action("🕵 Identify Spy");LinearLayout.LayoutParams vp=new LinearLayout.LayoutParams(-1,dp(58));vp.setMargins(0,dp(9),0,0);vote.setOnClickListener(v->{if(voted10025[0])return;
            new android.app.AlertDialog.Builder(this).setTitle("Choose Spy")
                .setItems(people,(d,w)->{if(voted10025[0])return;voted10025[0]=true;vote.setEnabled(false);
                    boolean win=w==spy;status.setText(win?"🏆 Spy found!":"Spy escaped • it was "+people[spy]);
                    if(win)KingSoundFx.win(this);}).show();});page.addView(vote,vp);
        Button newRound10025=action("🔄 New Spy Round");newRound10025.setOnClickListener(v->showSpy());
        page.addView(newRound10025,new LinearLayout.LayoutParams(-1,dp(54)));
    }
    private String spyClue(String loc){if("Airport".equals(loc))return "Flights and luggage";if("Beach".equals(loc))return "Sand and waves";if("School".equals(loc))return "Books and classes";if("Cinema".equals(loc))return "Big screen and popcorn";return "Shops and bargaining";}

    private void showDrawGuess(){
        base("Draw & Guess","Two local players • draw, hide word, guess");
        String[] words={"Crown","Tiger","Diamond","Guitar","Rocket","Mango","Flower","House"};
        final String target=words[random.nextInt(words.length)];final boolean[] ended={false};final int[] attempts={0};
        status=label("DRAW: "+target,19,0xffffd768,true);page.addView(status);
        KingDrawPadView pad=new KingDrawPadView(this);page.addView(pad,new LinearLayout.LayoutParams(-1,dp(260)));
        Button clear=action("Clear drawing");clear.setOnClickListener(v->pad.clear());page.addView(clear);
        EditText answer=new EditText(this);answer.setHint("Enter your guess");answer.setTextColor(Color.WHITE);answer.setSingleLine(true);answer.setVisibility(View.GONE);page.addView(answer);
        Button submit=action("Check guess");submit.setVisibility(View.GONE);page.addView(submit);
        Button handoff=action("Hide word • pass to guesser");page.addView(handoff);
        handoff.setOnClickListener(v->{status.setText("Guess the drawing • 3 attempts");pad.setEnabled(false);clear.setEnabled(false);handoff.setEnabled(false);answer.setVisibility(View.VISIBLE);submit.setVisibility(View.VISIBLE);});
        submit.setOnClickListener(v->{if(ended[0]||answer.getText().toString().trim().isEmpty())return;attempts[0]++;boolean correct=KingGameMatch161.guess(answer.getText().toString(),target);if(correct||attempts[0]>=3){ended[0]=true;submit.setEnabled(false);answer.setEnabled(false);status.setText((correct?"Correct! ":"Round lost • ")+target);if(correct)KingSoundFx.win(this);}else{status.setText("Try again • "+(3-attempts[0])+" guesses left");answer.setText("");}});
        replay("New drawing",()->showDrawGuess());
    }

    private void showBingo(){
        base("Bingo","Solo practice • call numbers, mark your card, finish a line");
        // Standard B-I-N-G-O columns: 1-15, 16-30, 31-45, 46-60, 61-75.
        final int[] nums=new int[25];
        for(int col10033=0;col10033<5;col10033++){
            java.util.ArrayList<Integer> band10033=new java.util.ArrayList<>();
            for(int value10033=col10033*15+1;value10033<=(col10033+1)*15;value10033++)band10033.add(value10033);
            java.util.Collections.shuffle(band10033);
            for(int row10033=0;row10033<5;row10033++)nums[row10033*5+col10033]=band10033.get(row10033);
        }
        nums[12]=0; // Center is the FREE spot; it must never require a called number.
        final java.util.HashSet<Integer> called=new java.util.HashSet<>();final boolean[] won={false};
        final java.util.ArrayList<Integer> history10035=new java.util.ArrayList<>();
        final boolean[] marked=new boolean[25];marked[12]=true;
        final Button[] bs=new Button[25];final Button[] bingoCall10038={null};status=label("B I N G O • center FREE • press CALL",17,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(55)));
        final TextView historyLabel10035=label("Called numbers: none",12,MUTED,false);
        historyLabel10035.setGravity(Gravity.CENTER);page.addView(historyLabel10035,new LinearLayout.LayoutParams(-1,dp(38)));
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);for(int r=0;r<5;r++){LinearLayout row=new LinearLayout(this);for(int c=0;c<5;c++){int k=r*5+c;Button b=action(k==12?"FREE":String.valueOf(nums[k]));b.setTextSize(12);bs[k]=b;
                if(k==12){b.setEnabled(false);b.setBackground(bg(0xff5f8d44,12));}
                b.setOnClickListener(v->{if(k==12||won[0]||!called.contains(nums[k]))return;marked[k]=!marked[k];b.setText(marked[k]?"✓"+nums[k]:String.valueOf(nums[k]));if(bingoWin(marked)){won[0]=true;if(bingoCall10038[0]!=null)bingoCall10038[0].setEnabled(false);status.setText("BINGO! 🏆 • Start a new card for another round");KingSoundFx.win(this);}});LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);lp.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(b,lp);}grid.addView(row);}page.addView(grid);
        final java.util.ArrayList<Integer> draws=new java.util.ArrayList<>();for(int n=1;n<=75;n++)draws.add(n);java.util.Collections.shuffle(draws);Button call=action("🎱 CALL NUMBER");bingoCall10038[0]=call;LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(58));cp.setMargins(0,dp(8),0,0);call.setOnClickListener(v->{if(won[0]||draws.isEmpty()){call.setEnabled(false);return;}int n=draws.remove(draws.size()-1);called.add(n);history10035.add(n);
            for(int k=0;k<25;k++)if(nums[k]==n)bs[k].setBackground(bg(0xff775626,12));
            StringBuilder recent10035=new StringBuilder("Last calls: ");
            for(int k=Math.max(0,history10035.size()-7);k<history10035.size();k++){
                if(k>Math.max(0,history10035.size()-7))recent10035.append(" · ");recent10035.append(history10035.get(k));
            }
            historyLabel10035.setText(recent10035.toString());
            status.setText("CALLED: "+n+" • "+called.size()+"/75 • mark highlighted numbers");
            if(draws.isEmpty()){
                call.setEnabled(false);
                if(!won[0])status.setText("All 75 numbers called • complete a line or start a new card");
            }});page.addView(call,cp);
        Button nextBingo10031=action("🔄 New Bingo Card");
        nextBingo10031.setOnClickListener(v->showBingo());
        LinearLayout.LayoutParams nextBingoLp10031=new LinearLayout.LayoutParams(-1,dp(54));
        nextBingoLp10031.setMargins(0,dp(10),0,0);page.addView(nextBingo10031,nextBingoLp10031);
    }
    private boolean bingoWin(boolean[] m){for(int r=0;r<5;r++){boolean ok=true;for(int c=0;c<5;c++)ok&=m[r*5+c];if(ok)return true;}for(int c=0;c<5;c++){boolean ok=true;for(int r=0;r<5;r++)ok&=m[r*5+c];if(ok)return true;}boolean a=true,b=true;for(int i=0;i<5;i++){a&=m[i*5+i];b&=m[i*5+4-i];}return a||b;}


    private KingHunt225 hunt225;
    private static final String[] islands225={"Jade Bay","Coral Reef","Moon Temple","Amber Ridge","Crown Vault"};
    private static final int[] jewels225={0xff108c79,0xffce485d,0xff6050ca,0xffbf6025,0xff2167bc};
    private void showHunt(){
        android.content.SharedPreferences prefs=getSharedPreferences("hunt225",MODE_PRIVATE);
        if(hunt225==null)hunt225=KingHunt225.load(prefs.getString("run",""),random);
        final KingHunt225 h=hunt225;
        base("Treasure Hunt","5 maps • Free practice • no wallet Diamonds");
        int gold=0xffffda82,mint=0xff79f5ce;
        TextView title=label((h.map+1)+" / 5   ·   "+islands225[h.map],21,gold,true);
        title.setGravity(Gravity.CENTER);KingTrim228.gild(title);page.addView(title);
        LinearLayout journey229=new LinearLayout(this);journey229.setGravity(Gravity.CENTER);
        TextView[] markers229=new TextView[KingHunt225.MAPS];
        for(int m=0;m<markers229.length;m++){
            TextView node=label("",13,Color.WHITE,true);markers229[m]=node;
            node.setGravity(Gravity.CENTER);node.setPadding(0,0,0,0);
            LinearLayout.LayoutParams segment=new LinearLayout.LayoutParams(0,dp(44),1);
            segment.setMargins(dp(2),dp(3),dp(2),dp(3));journey229.addView(node,segment);
        }
        page.addView(journey229);
        TextView scores=label("",14,Color.WHITE,true);scores.setGravity(Gravity.CENTER);
        scores.setPadding(0,dp(8),0,dp(6));page.addView(scores);
        status=label("",15,mint,true);status.setGravity(Gravity.CENTER);status.setMinHeight(dp(58));page.addView(status);
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);
        grid.setBackground(bg(0xff241c3d,20));grid.setPadding(dp(5),dp(5),dp(5),dp(5));
        int n=h.width(),height=Math.max(49,Math.min(92,(getResources().getConfiguration().screenWidthDp-48)/n));
        Button[] tiles=new Button[h.cells()];
        for(int r=0;r<n;r++){
            LinearLayout row=new LinearLayout(this);grid.addView(row);
            for(int col=0;col<n;col++){
                Button b=action("");tiles[r*n+col]=b;b.setPadding(0,0,0,0);b.setMinWidth(0);
                b.setMinimumWidth(0);b.setMinimumHeight(0);b.setTextSize(21);b.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(height),1);
                lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(b,lp);
            }
        }
        page.addView(grid);
        Button next=action(""),help=action("How to play"),restart=action("Restart");
        LinearLayout.LayoutParams main=new LinearLayout.LayoutParams(-1,dp(52));main.setMargins(0,dp(10),0,dp(6));page.addView(next,main);
        LinearLayout bar=new LinearLayout(this);page.addView(bar);
        for(Button b:new Button[]{help,restart}){
            b.setBackground(bg(CARD,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);
            lp.setMargins(dp(3),0,dp(3),0);bar.addView(b,lp);
        }
        Button party=action("Play Treasure Hunt in Party  ›");
        party.setBackground(bg(0xff116a63,16));
        party.setOnClickListener(v->{
            android.content.Intent intent=new android.content.Intent(this,PartyActivity.class);
            intent.putExtra("requestedGame","Treasure Hunt");
            KingNav.openParty(this,intent);
        });
        LinearLayout.LayoutParams pl=new LinearLayout.LayoutParams(-1,dp(52));
        pl.setMargins(0,dp(8),0,0);page.addView(party,pl);
        page.addView(label("Progress saves on this device. Hunt never spends or awards Diamonds.",12,MUTED,false));
        Runnable paint=()->{
            for(int m=0;m<markers229.length;m++){
                int pts=h.result(m);
                TextView node=markers229[m];
                String mark=pts>0?"◆ "+pts:pts==0?"× 0":m<h.map?"✓":m==h.map?"✦ "+(m+1):""+(m+1);
                node.setText(mark);
                node.setBackground(bg(pts>0?0xff0d705d:pts==0?0xff85314d:m==h.map?jewels225[m]:0xff312949,12));
                node.setContentDescription(islands225[m]+(pts>=0?", "+pts+" points":m<h.map?", completed":m==h.map?", current map":", upcoming"));
            }
            int best=Math.max(h.score,prefs.getInt("best",0));
            prefs.edit().putInt("best",best).putString("run",h.save()).apply();
            scores.setText("Score "+h.score+"    •    Best "+best+"    •    Found "+h.wins+"/5");
            String clue=h.found()?"Treasure found!  +"+h.award()+"   •   Streak "+h.streak:
                h.done()?"Out of digs • the gem shows the hiding place":
                h.last<0?"Choose a chest • "+h.left()+" digs left":
                h.distance(h.target,h.last)+" steps from your last dig • "+h.left()+" left";
            status.setText(clue+"\n"+(h.complete()?(h.wins==5?"Perfect expedition!":"Expedition complete"):
                h.done()?"Map "+(h.map+1)+" complete":h.assisted?"Gold tiles match every clue":"Count across and down, never diagonally"));
            for(int i=0;i<tiles.length;i++){
                Button b=tiles[i];boolean gem=h.done()&&i==h.target,open=h.seen(i),possible=h.assisted&&!h.done()&&h.possible(i);
                int distance=h.distance(i,h.target);
                b.setEnabled(!h.done()&&!open);b.setTextColor(Color.WHITE);
                b.setText(gem?"💎":open?String.valueOf(distance):"");
                b.setContentDescription("Row "+(i/n+1)+", column "+(i%n+1)+(gem?", treasure":open?", "+distance+" steps away":possible?", possible treasure":", chest"));
                b.setBackground(bg(gem?0xff087c69:open?0xff162a43:possible?0xff996320:h.done()?0xff2f2946:0xff41305d,12));
                android.graphics.drawable.Drawable art=open||gem||h.done()?null:new KingHuntChest225(dp(Math.min(54,height-9)),jewels225[h.map]);
                b.setCompoundDrawables(null,null,null,null);
                if(art!=null){
                    android.graphics.drawable.LayerDrawable layers=new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{b.getBackground(),art});
                    layers.setLayerSize(1,art.getBounds().width(),art.getBounds().height());layers.setLayerGravity(1,Gravity.CENTER);
                    b.setBackground(layers);
                }
            }
            next.setText(h.complete()?"Play again":h.done()?"Next map  ›":h.assisted?"Hint active":h.last<0?"Dig to unlock hint":"Show possible chests  •  −25 bonus");
            next.setEnabled(h.done()||(!h.assisted&&h.last>=0));next.setAlpha(next.isEnabled()?1f:.65f);
        };
        for(int i=0;i<tiles.length;i++){
            final int cell=i;
            tiles[i].setOnClickListener(v->{
                if(!h.dig(cell))return;
                paint.run();v.setRotationY(-85f);v.animate().rotationY(0).setDuration(240).start();
                if(h.found())KingSoundFx.win(this);
                else if(h.done())KingSoundFx.level(this);
                status.announceForAccessibility(status.getText());
            });
        }
        next.setOnClickListener(v->{
            if(h.complete()){hunt225=new KingHunt225(random);showHunt();}
            else if(h.next(random))showHunt();
            else if(h.hint())paint.run();
        });
        help.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("Find the crown jewels")
            .setMessage("Each map hides one gem. A number tells you its distance from that chest. For example, 2 means two squares across, two vertically, or one of each.\n\nUse a hint to highlight all possible locations. It reduces a successful find by 25 points.\n\nFind a gem for 100 points, plus 25 per unused dig and 10 per previous consecutive win. Finish all five maps to see your total.")
            .setPositiveButton("Play",null).show());
        restart.setOnClickListener(v->new android.app.AlertDialog.Builder(this).setTitle("Restart from map 1?")
            .setMessage("Your best score stays saved.").setNegativeButton("Keep playing",null)
            .setPositiveButton("Restart",(d,w)->{hunt225=new KingHunt225(random);showHunt();}).show());
        paint.run();
    }

    private void showZoo(){
        base("Crazy Zoo","Explore until you collect all animals");
        final String[] animals={"🦁 Lion","🐼 Panda","🐘 Elephant","🐯 Tiger","🦊 Fox","🦚 Peacock"};final java.util.HashSet<String> found=new java.util.HashSet<>();status=label("Collection 0/6",21,0xffffd768,true);status.setGravity(Gravity.CENTER);page.addView(status,new LinearLayout.LayoutParams(-1,dp(100)));Button explore=action("🌿 Explore Zoo");explore.setOnClickListener(v->{String a=animals[random.nextInt(animals.length)];boolean fresh=found.add(a);status.setText(a+(fresh?" collected!":" already found")+"\nCollection "+found.size()+"/6");if(found.size()==animals.length){status.setText("🏆 ZOO COMPLETE!\nAll 6 animals collected");explore.setEnabled(false);KingSoundFx.win(this);}});page.addView(explore,new LinearLayout.LayoutParams(-1,dp(64)));
        Button newZoo10031=action("🔄 New Zoo Safari");newZoo10031.setOnClickListener(v->showZoo());
        page.addView(newZoo10031,new LinearLayout.LayoutParams(-1,dp(54)));
    }

    private void showDomino(){base("Domino","Double-six draw dominoes • versus Bot");KingDomino161 game=new KingDomino161(random);renderDomino(game);}
    private void renderDomino(KingDomino161 game){
        base("Domino","Match either end • draw only if blocked");
        StringBuilder chain=new StringBuilder();for(KingDomino161.Tile tile:game.chain){if(chain.length()>0)chain.append(" — ");chain.append(tile);}
        page.addView(label(game.chain.isEmpty()?"Empty chain":chain.toString(),16,Color.WHITE,true));
        String result=game.finished()?(game.winner==0?"You win":game.winner==1?"Bot wins":"Draw"):game.message;
        page.addView(label(result+"\nYour tiles "+game.human.size()+" • Bot tiles "+game.bot.size()+" • Stock "+game.stock.size(),18,0xffffd768,true));
        if(!game.finished()){
            for(int i=0;i<game.human.size();i++){final int index=i;KingDomino161.Tile tile=game.human.get(i);LinearLayout row=new LinearLayout(this);Button left=action("Left: "+tile),right=action("Right: "+tile);left.setEnabled(game.matches(tile,true));right.setEnabled(game.matches(tile,false));left.setOnClickListener(v->{if(game.play(index,true)){game.botTurn();renderDomino(game);}});right.setOnClickListener(v->{if(game.play(index,false)){game.botTurn();renderDomino(game);}});row.addView(left,new LinearLayout.LayoutParams(0,dp(52),1));row.addView(right,new LinearLayout.LayoutParams(0,dp(52),1));page.addView(row);}
            Button draw=action("Draw from stock");draw.setEnabled(!game.hasMove()&&!game.stock.isEmpty());draw.setOnClickListener(v->{if(game.draw())renderDomino(game);});page.addView(draw);
            Button pass=action("Pass (stock empty)");pass.setEnabled(!game.hasMove()&&game.stock.isEmpty());pass.setOnClickListener(v->{if(game.pass()){game.botTurn();renderDomino(game);}});page.addView(pass);
        }
        replay("New Domino match",()->showDomino());
    }
}
