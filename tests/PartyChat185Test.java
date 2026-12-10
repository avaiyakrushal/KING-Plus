package com.kingplus.social;
public final class PartyChat185Test {
    private static int count;
    private static void check(boolean actual, boolean expected) {
        if(actual!=expected) throw new AssertionError("chat assertion "+(count+1));
        count++;
    }
    public static void main(String[] args) {
        for(int i=0;i<8;i++) check(KingPartyChat185.mayPost((i&1)!=0,(i&2)!=0,(i&4)!=0),i==7);
        for(int i=0;i<8;i++) check(KingPartyChat185.mayRestore(7,7,(i&1)!=0,(i&2)!=0,(i&4)!=0),i==7);
        check(KingPartyChat185.mayRestore(7,8,true,true,true),false);
        check(KingPartyChat185.mayRestore(8,7,true,true,true),false);
        check(KingPartyChat185.serverAllows(true,false,true,"u","s","u","s"),true);
        check(KingPartyChat185.serverAllows(false,false,true,"u","s","u","s"),false);
        check(KingPartyChat185.serverAllows(true,true,true,"u","s","u","s"),false);
        check(KingPartyChat185.serverAllows(true,false,false,"u","s","u","s"),false);
        check(KingPartyChat185.serverAllows(true,false,true,"u","s","u","new"),false);
        check(KingPartyChat185.serverAllows(true,false,true,"u","s","other","s"),false);
        check(KingPartyChat185.serverAllows(true,false,true,"u","s","u",null),false);
        check(KingPartyChat185.serverAllows(true,false,true,"u","","u",""),false);
        System.out.println("PASS Party chat safety: "+count+" assertions");
    }
}
