package com.kingplus.social;
import java.util.Arrays;
public final class KingHuntDemo313Test {
 private static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  long r=KingHuntDemo313.FIRST_ROUND+400,t=r*KingHuntDemo313.PERIOD;
  check(KingHuntDemo313.roundAt(t)==r);
  check(KingHuntDemo313.latestCompleted(t)==r-1);
  check(KingHuntDemo313.latestCompleted(KingHuntDemo313.revealAt(r)-1)==r-1);
  check(KingHuntDemo313.latestCompleted(KingHuntDemo313.revealAt(r))==r);
  long now=KingHuntDemo313.revealAt(r)+20;
  long[] first=KingHuntDemo313.page(now,0,50),second=KingHuntDemo313.page(now,KingHuntDemo313.revealAt(first[49]),50);
  check(first.length==50&&second.length==50&&first[49]-1==second[0]);
  check(Arrays.equals(first,KingHuntDemo313.page(now,0,50)));
  for(long id:first){int w=KingHuntDemo313.winner(id);check(w>=0&&w<8);check(w==KingHuntDemo313.winner(id));check(KingHuntSpin261.atDuration(id,KingHuntSpin261.TEST_SPIN-1,w,KingHuntSpin261.TEST_SPIN)==w);}
  check(KingHuntDemo313.page(KingHuntDemo313.revealAt(KingHuntDemo313.FIRST_ROUND)-1,0,50).length==0);
  for(int i=1;i<5;i++)check(KingHuntDemo313.sampleScore(r,i)>KingHuntDemo313.sampleScore(r,i+1));
  System.out.println("Hunt public demo schedule, result boundary, 100 distinct history rows, identical landing and sample ranking PASS");
 }
}
