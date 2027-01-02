package com.kingplus.social;
import java.util.LinkedHashSet;
public final class PartyReaction183Test {
    static int assertions;
    static void eq(int expected,int actual){assertions++;if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    static void ok(boolean value){assertions++;if(!value)throw new AssertionError("policy failed");}
    public static void main(String[] args){
        eq(62,KingPartyReaction183.size(62,300,500,0,0));
        eq(35,KingPartyReaction183.size(62,300,500,35,45));
        eq(30,KingPartyReaction183.size(62,30,500,0,0));
        eq(0,KingPartyReaction183.size(62,0,500,0,0));
        eq(119,KingPartyReaction183.left(300,62,false,0,0));
        eq(62,KingPartyReaction183.top(500,62,false,0,0));
        eq(110,KingPartyReaction183.left(300,40,true,100,60));
        eq(85,KingPartyReaction183.top(500,40,true,80,50));
        eq(0,KingPartyReaction183.left(300,40,true,-100,60));
        eq(460,KingPartyReaction183.top(500,40,true,490,60));
        eq(260,KingPartyReaction183.left(300,40,true,290,60));
        eq(0,KingPartyReaction183.top(20,40,false,0,0));
        LinkedHashSet<String> ids=new LinkedHashSet<>();
        KingPartyReaction183.remember(ids,"same");KingPartyReaction183.remember(ids,"same");eq(1,ids.size());
        KingPartyReaction183.remember(ids,null);KingPartyReaction183.remember(ids,"");eq(1,ids.size());
        for(int i=0;i<160;i++)KingPartyReaction183.remember(ids,"e"+i);
        eq(160,ids.size());ok(!ids.contains("same"));ok(ids.contains("e159"));
        System.out.println("Party reaction policy: "+assertions+" assertions passed");
    }
}
