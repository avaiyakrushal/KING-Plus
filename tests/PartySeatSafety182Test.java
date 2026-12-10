package com.kingplus.social;

public final class PartySeatSafety182Test {
    private static int count;
    private static void check(boolean condition){count++;if(!condition)throw new AssertionError("seat safety assertion "+count);}
    public static void main(String[] args){
        check(KingRoomPresence967.canUseSeatMenu(true,true,"a","a"));
        check(KingRoomPresence967.canUseSeatMenu(true,true,null,null));
        check(!KingRoomPresence967.canUseSeatMenu(true,true,null,"b"));
        check(!KingRoomPresence967.canUseSeatMenu(true,true,"a",null));
        check(!KingRoomPresence967.canUseSeatMenu(true,true,"a","b"));
        check(!KingRoomPresence967.canUseSeatMenu(false,true,"a","a"));
        check(!KingRoomPresence967.canUseSeatMenu(true,false,"a","a"));
        check(KingRoomPresence967.isActive("r","a",2,"r","a",2,true,true));
        check(!KingRoomPresence967.isActive("r","a",2,"r2","a",2,true,true));
        check(!KingRoomPresence967.isActive("r","a",2,"r","a",3,true,true));
        check(!KingRoomPresence967.isActive("r","a",2,"r","b",2,true,true));
        check(!KingRoomPresence967.isActive("r","a",2,"r","a",2,true,false));
        check(!KingRoomPresence967.canRemove("new","old","device","device"));
        check(KingRoomPresence967.canRemove("new","new","device","device"));
        check(!KingRoomPresence967.canRemove(null,"old","newDevice","oldDevice"));
        check(KingRoomPresence967.canRemove(null,"old","device","device"));
        System.out.println("PASS Party seat visit and ownership safety: "+count+" assertions");
    }
}
