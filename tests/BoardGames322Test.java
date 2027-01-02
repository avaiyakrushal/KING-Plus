package com.kingplus.social;
import java.util.*;
public class BoardGames322Test {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  KingLocalLudo159 l=new KingLocalLudo159(2,false);
  l.blocks=true;l.pieces[0]=2;l.pieces[8]=l.pieces[9]=30;l.roll(3);
  check(!l.rolled&&l.turn==2);l.next();l.pieces[9]=-1;l.roll(2);l.move(0);
  check(l.pieces[8]==-1&&l.turn==0);
  l.pieces[0]=7;l.pieces[8]=l.pieces[9]=34;l.roll(1);l.move(0);check(l.pieces[8]==34);
  Random rng=new Random(322);
  for(int g=0;g<400;g++){
   l=new KingLocalLudo159(g%2==0?2:4,true);l.blocks=(g%4<2);
   for(int i=0;i<8000&&l.winner<0;i++){l.roll(1+rng.nextInt(6));if(l.rolled){int k=l.botChoice();check(l.legal(k));l.move(k);}}
   check(l.winner>=0);
  }
  System.out.println("400 Ludo games passed");
  char[] b=new char[64];Arrays.fill(b,'.');b[4]='k';b[60]='K';b[8]='P';
  for(char c:"QRBN".toCharArray()){
   KingChessRules.Result m=KingChessRules.play(new String(b),'w',"",-1,8,0,c);
   check(m.board.charAt(0)==c);check(m.status.equals("dead position")==(c=='B'||c=='N'));
  }
  b[8]='.';b[48]='p';check(KingChessRules.play(new String(b),'b',"",-1,48,56,'N').board.charAt(56)=='n');
  check(!KingChessRules.dead(KingChessRules.START));
  check(KingChessRules.key(KingChessRules.START,'w',"KQkq",-1).equals(KingChessRules.key(KingChessRules.START,'w',"KQkq",21)));
  System.out.println("Chess promotions, position keys, dead positions passed");
  check(Math.abs(KingCarrom159.contact(.1,0,1,0,.055)-.045)<1e-8);
  check(Double.isInfinite(KingCarrom159.contact(-.2,0,1,0,.055)));
  KingCarrom159 c=new KingCarrom159(false);
  c.queen=true;c.discs.get(0).out=true;c.settle();check(c.queenOwner==0);
  c.queen=false;c.settle();check(!c.discs.get(0).out&&c.turn==1);
  c.queen=true;c.discs.get(0).out=true;c.regular=1;c.settle();check(c.points[1]==3);
  for(int g=0;g<100;g++){
   c=new KingCarrom159(false);check(c.shoot(.35+rng.nextDouble()*.3,.5,.95));
   while(c.rolling)c.step();
   check(c.steps<=720&&!c.striker().out);
   for(KingCarrom159.Disc d:c.discs)check(Double.isFinite(d.x)&&Double.isFinite(d.y));
  }
  System.out.println("100 Carrom breaks, collision geometry, queen cover & return passed");
 }
}
