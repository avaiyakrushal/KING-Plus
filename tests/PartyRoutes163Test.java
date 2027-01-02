package com.kingplus.social;
public class PartyRoutes163Test {
 public static void main(String[] args){
 String[] keys={"ludo","carrom","rps","dice","guess","coin","memory","reaction","highlow","wheel","sheep","werewolf","spy","draw","bingo","zoo","domino","slot","tic_tac_toe","hunt"};
 String[] targets={"ludo","carrom","rps","dice","number","coin","memory","reaction","highlow","wheel","sheep","werewolf","spy","draw","bingo","zoo","domino","slot","ttt","treasure"};
 for(int i=0;i<keys.length;i++)check(targets[i].equals(KingGameRoutes980.partyDestination(keys[i])),keys[i]);
 String[][] aliases={{"carem","carrom"},{"Domino Match","domino"},{"Live Sheep Sprint","sheep"},{"Slot Clash","slot"},{"Crazy Zoo","zoo"},{"Draw & Guess","draw"},{"Treasure Hunt","treasure"},{"Tic Tac Toe","ttt"},{"Dice Duel","dice"},{"Ludo Master","ludo"},{"Pick Number","number"},{"Live Bingo 5×5","bingo"},{"High / Low","highlow"}};
 for(String[] a:aliases)check(a[1].equals(KingGameRoutes980.partyDestination(a[0])),a[0]);
 check(KingGameRoutes980.partyDestination("fake ludo") == null,"unknown");
 KingRoundFeedback163 f=new KingRoundFeedback163();check(!f.observe(1,"closed","old",false),"history");check(!f.observe(2,"active","",false),"open");check(f.observe(2,"closed","result",false),"finish");check(!f.observe(2,"closed","result",false),"duplicate");check(!f.observe(2,"active","",false),"stale active");check(!f.observe(2,"closed","result",false),"stale finish");f.observe(3,"active","",false);check(!f.observe(3,"closed","cancelled",true),"cancel");f.observe(4,"active","",false);check(f.observe(4,"closed","result",false),"next match");
 System.out.println("PASS 20 routes, 13 aliases, unknown and 8 feedback assertions");
 }
 static void check(boolean c,String msg){if(!c)throw new AssertionError(msg);}
}
