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
  java.util.Set<String> top=new java.util.HashSet<>();
  for(long id=r;id<r+500;id++){
   var podium=KingHuntDemo313.ranking319(id,id,1,1,"AK KING","dp");
   check(podium.size()==3&&podium.get(2).get("name").equals("AK KING"));
   check(podium.get(2).get("photo").equals("dp"));
   top.add((String)podium.get(0).get("name"));
   check(KingHuntDemo313.ranking319(id,id,0,0,"AK KING","").size()==2);
   check(KingHuntDemo313.ranking319(id,id,50000,1,"AK KING","dp").get(0).get("mine").equals(true));
  }
  check(top.size()==4);
  long day=KingHuntDemo313.day319(now),midnight=day*86400000L-19800000L;
  check(KingHuntDemo313.day319(midnight-1)==day-1);
  check(KingHuntDemo313.daily319(day,KingHuntDemo313.latestCompleted(midnight-1),0,0,"Me","").isEmpty());
  var ranks=KingHuntDemo313.daily319(day,r,4157150L,20,"AK KING","dp");
  check(ranks.size()==5&&ranks.get(0).get("mine").equals(true));
  check(ranks.get(0).get("bonus").equals(4157150L));
  var small=KingHuntDemo313.daily319(day,r,1,1,"Me","");
  check(small.size()==5&&small.get(4).get("mine").equals(true));
  check(!small.equals(KingHuntDemo313.daily319(day,r+1,1,1,"Me","")));
  System.out.println("PASS 500 round podiums, profile, daily totals, midnight, low and high awards");
 }
}
