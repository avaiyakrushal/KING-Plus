package com.kingplus.social;
import java.util.Arrays;
public final class KingHuntPlay314Test {
 private static void check(boolean v){if(!v)throw new AssertionError();}
 public static void main(String[] args){
  long[] board317=new long[8],batch317={1,2,3,4,5,6,7,8},single317={3,0,0,0,0,0,0,0};
  check(KingHuntPlay314.place(100,board317,batch317)==64);
  check(KingHuntPlay314.place(64,board317,single317)==61);
  check(KingHuntPlay314.undo(61,board317,single317)==64&&Arrays.equals(board317,batch317));
  check(KingHuntPlay314.undo(64,board317,single317)==-1&&Arrays.equals(board317,batch317));
  check(KingHuntPlay314.undo(64,board317,batch317)==100&&KingHuntPlay314.total(board317)==0);
  check(KingHuntPlay314.undo(100,board317,batch317)==-1);
  int[] mul={5,5,5,5,10,15,25,45};
  for(int i=0;i<8;i++){
   long[] picks=new long[8],extra=new long[8];extra[i]=100;
   check(KingHuntPlay314.multiplier(i)==mul[i]);check(KingHuntPlay314.place(1000,picks,extra)==900);check(picks[i]==100);
   check(KingHuntPlay314.award(900,picks,i)==100L*mul[i]);check(KingHuntPlay314.receiptValid(picks,100,100L*mul[i],i));
   check(KingHuntPlay314.award(900,picks,(i+1)%8)==0);
   check(KingHuntPlay314.clear(900,picks)==1000);check(KingHuntPlay314.total(picks)==0);
  }
  long[] picks=new long[8],all={10,10,10,10,10,10,10,10};
  check(KingHuntPlay314.place(100,picks,all)==20);check(KingHuntPlay314.total(picks)==80);
  long[] snapshot=picks.clone();check(KingHuntPlay314.place(20,picks,all)==-1);check(Arrays.equals(picks,snapshot));
  check(KingHuntPlay314.clear(20,picks)==100);check(KingHuntPlay314.clear(100,picks)==100);
  long[] huge=new long[8];huge[7]=KingHuntPlay314.MAX;
  check(KingHuntPlay314.place(KingHuntPlay314.MAX,picks,huge)==-1);check(KingHuntPlay314.total(picks)==0);
  check(!KingHuntPlay314.receiptValid(new long[8],1,1,0));
  long round=KingHuntDemo313.FIRST_ROUND+100,t=round*KingHuntDemo313.PERIOD;
  check(KingHuntPlay314.canEdit(t+24999,round));check(!KingHuntPlay314.canEdit(t+25000,round));check(KingHuntPlay314.phase(t+25000)==1);
  check(KingHuntPlay314.phase(t+31999)==1);check(KingHuntPlay314.phase(t+32000)==2);check(!KingHuntPlay314.canEdit(t+37000,round));
  check(Arrays.stream(KingHuntPlay314.frequency(t)).sum()==50);
  check(Arrays.equals(KingHuntPlay314.hotRanks(new long[8]),new int[8]));
  long[] own={0,1,20,20,5,0,7,0};
  check(Arrays.equals(KingHuntPlay314.hotRanks(own),new int[]{0,0,1,2,4,0,3,0}));
  for(long id=round;id<round+1000;id++){
   long start=id*KingHuntDemo313.PERIOD;
   long[] empty=new long[8],locked=KingHuntDemo313.pool321(id,start+25000,empty);
   check(Arrays.equals(locked,KingHuntDemo313.pool321(id,start+36999,empty)));
   long awards=0;for(int j=0;j<4;j++)awards+=KingHuntDemo313.bot319(id,j);
   int winner=KingHuntDemo313.winner(id);
   check(awards==locked[winner]*KingHuntPlay314.multiplier(winner));
   for(int j=0;j<8;j++){
    check(locked[j]>0&&locked[j]<=40);
    own[j]+=500;
    check(KingHuntPlay314.hotRanks(KingHuntDemo313.pool321(id,start+15000,own))[j]==1);
    own[j]-=500;
   }
   int[] hot=KingHuntPlay314.hotRanks(locked);
   for(int i=0;i<8;i++){
    int place=1;
    for(int j=0;j<8;j++)if(locked[j]>locked[i]||(locked[j]==locked[i]&&j<i))place++;
    check(hot[i]==(place>4?0:place));
   }
  }
  System.out.println("Hunt314 all 8 multipliers, atomic points, clear, exact 25/7/5 boundaries and Hot 1–4 PASS");
 }
}
