package com.kingplus.social;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Canonical navigation: visible mini-game tiles always open a real, interactive game.
 * Ludo has its own complete online/offline lobby. Other local titles use GamePlayActivity.
 */
public final class KingGameRoutes980 {
    private KingGameRoutes980() {}
    private static final Map<String,String> MAP;
    static {
        HashMap<String,String> m=new HashMap<>();
        for(String g:new String[]{"ludo","carrom","rps","dice","guess","coin","memory",
                "reaction","highlow","wheel","sheep","werewolf","spy","draw",
                "bingo","zoo","domino","slot","tic_tac_toe","hunt"})m.put(g,g);
        m.put("draw & guess","draw");
        m.put("sheep fight","sheep");
        m.put("ludo master","ludo");
        m.put("carom","carrom");m.put("carem","carrom");m.put("carrom board","carrom");
        m.put("rock paper scissors","rps");
        m.put("dice duel","dice");
        m.put("crazy zoo","zoo");
        m.put("number","guess");m.put("treasure","hunt");m.put("treasure hunt","hunt");m.put("ttt","tic_tac_toe");
        m.put("tic tac toe","tic_tac_toe");
        m.put("guess number","guess");m.put("number guess","guess");m.put("pick number","guess");
        m.put("live sheep sprint","sheep");m.put("domino match","domino");m.put("dominoes","domino");
        m.put("slot clash","slot");m.put("lucky slot","slot");m.put("lucky wheel","wheel");
        m.put("high / low","highlow");m.put("high/low","highlow");m.put("reaction tap","reaction");
        m.put("memory duel","memory");m.put("spy game","spy");m.put("live bingo 5×5","bingo");
        m.put("online ludo","ludo");m.put("coin toss","coin");m.put("coin pick","coin");
        MAP=Collections.unmodifiableMap(m);
    }
    public static String localGame(String name) {
        if(name==null)return null;
        return MAP.get(name.toLowerCase(Locale.US).trim());
    }
    public static boolean playableLocal(String name) {return localGame(name)!=null;}
    /** Dedicated boards are not the legacy synchronized mini-rounds. */
    public static boolean dedicatedPartyBoard(String name){
        String code=localGame(name);
        return "ludo".equals(code)||"carrom".equals(code)||"bingo".equals(code);
    }
    public static boolean onlineRoomRound(String name) {
        String code=localGame(name);
        return code!=null&&!"ludo".equals(code)&&!"carrom".equals(code);
    }
    public static String roomRoundType(String name){
        String code=localGame(name);
        if("guess".equals(code))return "number";
        if("tic_tac_toe".equals(code))return "ttt";
        if("hunt".equals(code))return "treasure";
        return onlineRoomRound(code)?code:null;
    }
    public static String partyDestination(String name){
        String code=localGame(name);
        return dedicatedPartyBoard(code)?code:roomRoundType(code);
    }
}
