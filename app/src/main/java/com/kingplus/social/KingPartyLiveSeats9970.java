package com.kingplus.social;
/** Real Party Stage supports 8, 10, 12 or 16 seats. A seat taken on one
 * Android must be reconciled against every other live seat on SERVER.
 */
public final class KingPartyLiveSeats9970 {
 public static final int CONSOLE_SEAT=13; // Legacy console
 public static final int MAX_SEAT_ID=17;
 public static int consoleSeat(int capacity){return capacity==16?17:13;}
 public static int capacity(int capacity){return capacity==8||capacity==10||capacity==12||capacity==16?capacity:8;}
 private KingPartyLiveSeats9970(){}
 public static boolean allowed(int maxSeats,int seatNumber){
   return (maxSeats==8||maxSeats==10||maxSeats==12||maxSeats==16)
      &&seatNumber>=1&&seatNumber<=maxSeats;
 }
 public static boolean canOccupy(int maxSeats,int seatNumber,boolean enabledConsole,boolean host){
   return allowed(maxSeats,seatNumber)||(seatNumber==consoleSeat(maxSeats)&&enabledConsole&&host);
 }
 public static boolean owned(String account,String seatUid){
   return account!=null&&!account.isEmpty()&&account.equals(seatUid);
 }
}
