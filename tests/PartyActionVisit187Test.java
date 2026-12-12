package com.kingplus.social;
public final class PartyActionVisit187Test {
    private static int n;
    private static void check(boolean b){if(!b)throw new AssertionError("action visit "+(n+1));n++;}
    public static void main(String[] args){
        KingPartyActionVisit187 a=new KingPartyActionVisit187("roomA","alice",7,true);
        check(a.matches("roomA","alice",7,true,true,true));
        check(!a.matches("roomB","alice",7,true,true,true));
        check(!a.matches("roomA","bob",7,true,true,true));
        check(!a.matches("roomA","alice",8,true,true,true));
        check(!a.matches("roomA","alice",7,false,true,true));
        check(!a.matches("roomA","alice",7,true,false,true));
        check(!a.matches("roomA","alice",7,true,true,false));
        check(!a.matches(null,"alice",7,true,true,true));
        check(!a.matches("roomA",null,7,true,true,true));
        check(a.matchesIdentity("roomA","alice",7,true,true)); // Leave still works while joining.
        check(!a.matchesIdentity("roomA","alice",8,true,true));
        KingPartyActionVisit187 local=new KingPartyActionVisit187("local",null,3,false);
        check(local.matches("local",null,3,false,true,false));
        check(!local.matches("local",null,4,false,true,false));
        check(!local.matches("local","alice",3,false,true,false));
        check(!new KingPartyActionVisit187(null,"alice",7,true).matches(null,"alice",7,true,true,true));
        check(!new KingPartyActionVisit187("roomA",null,7,true).matches("roomA",null,7,true,true,true));
        System.out.println("PASS Party action visit: "+n+" assertions");
    }
}
