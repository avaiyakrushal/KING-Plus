package com.kingplus.social;
public final class KingHuntReview315Test {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
   long first=KingHuntDemo313.FIRST_ROUND,id=first+1000,t=id*KingHuntDemo313.PERIOD;
   check(KingHuntReview315.findRound("1",t)==first);
   check(KingHuntReview315.findRound("1,001",t)==-1);
   check(KingHuntReview315.findRound("1001",t+32000)==id);
   check(KingHuntReview315.findRound("0",t)==-1);
   check(KingHuntReview315.findRound("9223372036854775807",t)==-1);
   check(KingHuntReview315.findRound("not a number",t)==-1);
   check(!KingHuntReview315.isCompleted(id,t+31999));check(KingHuntReview315.isCompleted(id,t+32000));
   for(int a=0;a<8;a++){
     check(KingHuntReview315.matches(a,a,0,false,0,0));
     check(!KingHuntReview315.matches(a,(a+1)%8,0,true,100,200));
     check(KingHuntReview315.matches(a,-1,2,true,100,200));
     check(!KingHuntReview315.matches(a,-1,2,true,100,50));
     check(KingHuntReview315.matches(a,-1,3,true,100,50));
     check(!KingHuntReview315.matches(a,-1,3,false,0,0));
   }
   check(KingHuntReview315.netMatches(1,50,51));check(!KingHuntReview315.netMatches(1,50,50));
   check(KingHuntReview315.netMatches(2,50,49));check(KingHuntReview315.netMatches(3,50,50));
   check(KingHuntReview315.canEdit(t+24999,id,false,id-1));
   check(!KingHuntReview315.canEdit(t+25000,id,false,id-1));
   check(KingHuntReview315.clockBlocked(t+1000,id,false,id));
   check(KingHuntReview315.clockBlocked(t+26000,id,true,id));
   check(!KingHuntReview315.clockBlocked(t+32000,id,true,id));
   check(!KingHuntReview315.canEdit(t+1000,id,true,id));
   check(KingHuntReview315.clockBlocked(t-1,id,false,id-1));
   check(KingHuntReview315.canEdit(t+37000,id+1,false,id));
   check(KingHuntReview315.clockBlocked(first*KingHuntDemo313.PERIOD-1,-1,false,-1));
   System.out.println("Hunt315 archive lookup, filters, net labels, draw locking and clock rollback PASS");
 }
}
