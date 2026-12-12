package com.kingplus.social;
import java.util.Set;
public final class PartyMicQueue186Test {
    private static int n;
    private static void check(boolean condition){if(!condition)throw new AssertionError("mic queue assertion "+(n+1));n++;}
    public static void main(String[] args){
        check(KingPartyMic968.matchesRequestVisit("s1","s1"));
        check(!KingPartyMic968.matchesRequestVisit("s1","s2"));
        check(!KingPartyMic968.matchesRequestVisit(null,"s2"));
        check(!KingPartyMic968.matchesRequestVisit("s1",null));
        check(KingPartyMic968.matchesRequestVisit(null,""));
        check(KingPartyMic968.firstRequestSeat(8,Set.of(),Set.of())==1);
        check(KingPartyMic968.firstRequestSeat(8,Set.of(1),Set.of(2))==3);
        check(KingPartyMic968.firstRequestSeat(8,Set.of(),Set.of(1,2))==3);
        check(KingPartyMic968.firstRequestSeat(8,Set.of(1,2,3,4,5,6,7),Set.of(8))==8);
        check(KingPartyMic968.firstRequestSeat(8,Set.of(1,2,3,4,5,6,7,8),Set.of())==-1);
        check(KingPartyMic968.firstRequestSeat(10,Set.of(1,2,3,4,5,6,7,8),Set.of(9))==10);
        check(KingPartyMic968.firstRequestSeat(12,Set.of(1,2,3,4,5,6,7,8,9,10,11),Set.of())==12);
        check(KingPartyMic968.firstRequestSeat(13,Set.of(),Set.of())==-1);
        check(KingPartyMic968.firstRequestSeat(0,Set.of(),Set.of())==-1);
        check(!KingRoomPresence967.matchesSession("alice","old","alice","new"));
        check(KingRoomPresence967.matchesSession("alice","new","alice","new"));
        check(!KingRoomPresence967.matchesSession("alice","new","bob","new"));
        System.out.println("PASS Party Mic queue: "+n+" assertions");
    }
}
