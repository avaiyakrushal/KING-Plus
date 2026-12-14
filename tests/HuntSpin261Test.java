package com.kingplus.social;
public class HuntSpin261Test{
 public static void main(String[] args){
  int[] path={0,1,2,3,7,6,5,4};
  for(int start=0;start<8;start++)for(int target=0;target<8;target++){
   int pos=start;
   for(int ms=0;ms<=9000;ms++){
    int card=KingHuntSpin261.at(start,ms,target);
    if(card!=path[pos])pos=(pos+1)%8;
    if(card!=path[pos]||ms>=7000&&card!=target||ms==6999&&card==target)
      throw new AssertionError(start+"/"+target+" at "+ms);
   }
  }
  System.out.println("PASS: all 64 start/finish pairs, every millisecond for 9 seconds");
 }
}
