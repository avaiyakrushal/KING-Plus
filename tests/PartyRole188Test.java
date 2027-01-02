package com.kingplus.social;
public final class PartyRole188Test {
    private static int n;
    private static void check(boolean b){if(!b)throw new AssertionError("party role "+(n+1));n++;}
    public static void main(String[] args){
        check(KingPartyRole188.canGrant("host","member",true,"member",false));
        check(!KingPartyRole188.canGrant("host","host",true,"host",false));
        check(!KingPartyRole188.canGrant("host","member",false,"member",false));
        check(!KingPartyRole188.canGrant("host","member",true,"other",false));
        check(!KingPartyRole188.canGrant("host","member",true,null,false));
        check(!KingPartyRole188.canGrant("host","member",true,"member",true));
        check(!KingPartyRole188.canGrant(null,"member",true,"member",false));
        check(!KingPartyRole188.canGrant("","member",true,"member",false));
        check(!KingPartyRole188.canGrant("host",null,true,null,false));
        check(!KingPartyRole188.canGrant("host","",true,"",false));
        check(KingPartyRole188.currentHostSession("host","visit",true,"host","visit"));
        check(!KingPartyRole188.currentHostSession("host","visit",true,"host","new-visit"));
        check(!KingPartyRole188.currentHostSession("host","visit",false,"host","visit"));
        check(!KingPartyRole188.currentHostSession("host","visit",true,"other","visit"));
        check(!KingPartyRole188.currentHostSession("host","",true,"host",""));
        check(!KingPartyRole188.currentHostSession("host","visit",true,"host",null));
        KingPartyActionVisit187 visit=new KingPartyActionVisit187("roomA","host",5,true);
        check(visit.matches("roomA","host",5,true,true,true));
        check(!visit.matches("roomB","host",5,true,true,true));
        check(!visit.matches("roomA","host",6,true,true,true));
        check(!visit.matches("roomA","other",5,true,true,true));
        check(!visit.matches("roomA","host",5,true,false,true));
        check(!visit.matches("roomA","host",5,true,true,false));
        System.out.println("PASS Party role eligibility and visit: "+n+" assertions");
    }
}
