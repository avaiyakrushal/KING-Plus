package com.kingplus.social;
/** Real Party Stage supports 8, 10 or 12 seats. A seat taken on one
 * Android must be reconciled against every other live seat on SERVER.
 */
public final class KingPartyLiveSeats9970 {
 public static final int CONSOLE_SEAT=13;
 private KingPartyLiveSeats9970(){}
 public static boolean allowed(int maxSeats,int seatNumber){
   return (maxSeats==8||maxSeats==10||maxSeats==12)
      &&seatNumber>=1&&seatNumber<=maxSeats;
 }
 public static boolean canOccupy(int maxSeats,int seatNumber,boolean enabledConsole,boolean host){
   return allowed(maxSeats,seatNumber)||(seatNumber==CONSOLE_SEAT&&enabledConsole&&host);
 }
 public static boolean owned(String account,String seatUid){
   return account!=null&&!account.isEmpty()&&account.equals(seatUid);
 }
}
