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
  int[] counts=KingHuntPlay314.frequency(t),ranks=KingHuntPlay314.hotRanks(t);
  check(Arrays.stream(counts).sum()==50);check(Arrays.equals(ranks,KingHuntPlay314.hotRanks(t+1)));
  for(long id=round;id<round+1000;id++){
   long at=KingHuntDemo313.revealAt(id);
   int[] hot=KingHuntPlay314.hotRanks(at);
   check(hot[KingHuntDemo313.winner(id)]==1);
   check(KingHuntPlay314.hotRanks(at-1)[KingHuntDemo313.winner(id-1)]==1);
   int rank=0;boolean[] seen=new boolean[8];
   for(long prev=id;rank<4&&prev>id-50;prev--){
    int animal=KingHuntDemo313.winner(prev);
    if(!seen[animal]){seen[animal]=true;check(hot[animal]==++rank);}
   }
   check(rank==4);
  }
  System.out.println("Hunt314 all 8 multipliers, atomic points, clear, exact 25/7/5 boundaries and Hot 1–4 PASS");
 }
}
