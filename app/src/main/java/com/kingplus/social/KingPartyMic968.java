package com.kingplus.social;

/** Session-safe Party Mic and Seat validation. All trust-sensitive writes
 * still require authoritative Firebase Security Rules and transactions. */
public final class KingPartyMic968 {
    private KingPartyMic968() {}
    public static boolean canToggle(String room,String uid,String seatUid,int seat,
            int expectedSeat,boolean connected,boolean alive,boolean hostMuted,boolean moderator) {
        return connected && alive && room!=null && !room.trim().isEmpty()
            && uid!=null && !uid.isEmpty() && seat>0 && seat==expectedSeat
            && uid.equals(seatUid) && (!hostMuted || moderator);
    }
    public static boolean validRequest(String room,String uid,int seat,int maxSeats,
            boolean connected,boolean alive) {
        return connected && alive && room!=null && !room.trim().isEmpty()
            && uid!=null && !uid.isEmpty() && KingPartyLiveSeats9970.allowed(maxSeats,seat);
    }
    /** Legacy requests can only belong to a legacy visit; modern visits must match exactly. */
    public static boolean matchesRequestVisit(String request,String member) {
        return java.util.Objects.equals(request==null?"":request,member==null?"":member);
    }
    /** Prefer an unlocked vacant seat, but permit a request for a locked seat for host approval. */
    public static int firstRequestSeat(int max,java.util.Set<Integer> occupied,java.util.Set<Integer> locked) {
        if(max!=8&&max!=10&&max!=12&&max!=16)return -1;
        int fallback=-1;
        for(int n=1;n<=max;n++)if(!occupied.contains(n)){
            if(!locked.contains(n))return n;
            if(fallback<0)fallback=n;
        }
        return fallback;
    }
    public static String requestId(String uid){return uid==null?"":uid;}
}