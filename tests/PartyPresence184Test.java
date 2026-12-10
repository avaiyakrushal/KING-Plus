package com.kingplus.social;
public final class PartyPresence184Test {
    static int count;
    static void check(boolean ok){count++;if(!ok)throw new AssertionError("presence assertion "+count);}
    public static void main(String[] args){
        check(KingRoomPresence967.matchesSession("uid","visit","uid","visit"));
        check(!KingRoomPresence967.matchesSession("uid","visit","uid","new"));
        check(!KingRoomPresence967.matchesSession("uid","visit","other","visit"));
        check(!KingRoomPresence967.matchesSession("uid","visit","uid",null));
        check(!KingRoomPresence967.matchesSession("uid","","uid",""));
        check(!KingRoomPresence967.matchesSession(null,"visit",null,"visit"));
        KingRoomPresence967.VisitFlight gate=new KingRoomPresence967.VisitFlight();
        check(gate.begin(0)==null);
        Object a=gate.begin(1);check(a!=null);
        check(gate.begin(1)==null);
        Object b=gate.begin(2);check(b!=null&&b!=a);
        check(!gate.finish(a));check(gate.begin(2)==null);
        check(gate.finish(b));check(!gate.finish(b));
        Object c=gate.begin(2);check(c!=null&&c!=b);
        check(!gate.finish(null));check(!gate.finish(b));check(gate.finish(c));
        System.out.println("PASS Party presence: "+count+" assertions");
    }
}
