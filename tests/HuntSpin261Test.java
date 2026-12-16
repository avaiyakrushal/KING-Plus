package com.kingplus.social;
public class HuntSpin261Test{
 public static void main(String[] args){
  if(KingHuntSpin261.TEST_PERIOD!=KingHuntSpin261.TEST_PICK+7000+KingHuntSpin261.TEST_RESULT)
   throw new AssertionError("Demo round duration");
  for(int start=0;start<8;start++)for(int target=0;target<8;target++){
   int pos=start;
   for(int ms=0;ms<=9000;ms++){
    int card=KingHuntSpin261.atDuration(start,ms,target,KingHuntSpin261.TEST_SPIN);
    if(card!=pos)pos=(pos+1)%8;
    if(card!=pos||ms>=6800&&card!=target)
      throw new AssertionError(start+"/"+target+" at "+ms);
   }
  }
  System.out.println("PASS: all 64 demo start/finish pairs and final highlight");
 }
}
