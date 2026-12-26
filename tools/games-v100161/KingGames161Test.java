package com.kingplus.social;
import java.util.*;
public class KingGames161Test {
 static int checks;static void ok(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  KingGameMatch161 m=new KingGameMatch161(3);ok(m.record(0));ok(m.record(1));ok(m.record(-1));ok(m.record(1));ok(m.record(1));ok(m.finished());ok(!m.record(1));ok(m.wins==3&&m.losses==1&&m.draws==1);
  for(int a=0;a<3;a++)for(int b=0;b<3;b++)ok(KingGameMatch161.rps(a,b)==-KingGameMatch161.rps(b,a));
  ok(KingGameMatch161.guess(" Crown ","crown"));ok(!KingGameMatch161.guess("Crowns","crown"));ok(!KingGameMatch161.guess(null,"crown"));
  for(int seed=0;seed<200;seed++){
   KingDomino161 g=new KingDomino161(new Random(seed));ok(g.human.size()==7&&g.bot.size()==7&&g.stock.size()==14);int turns=0;
   while(!g.finished()&&turns++<100){if(g.turn==1)g.botTurn();else{while(!g.hasMove()&&g.draw()){}boolean played=false;for(int i=0;i<g.human.size()&&!played;i++)played=g.play(i,true)||g.play(i,false);if(!played)ok(g.pass());}
    ok(g.human.size()+g.bot.size()+g.stock.size()+g.chain.size()==28);Set<String> tiles=new HashSet<>();for(List<KingDomino161.Tile> group:Arrays.asList(g.human,g.bot,g.stock,g.chain))for(KingDomino161.Tile tile:group)ok(tiles.add(Math.min(tile.a,tile.b)+":"+Math.max(tile.a,tile.b)));for(int i=1;i<g.chain.size();i++)ok(g.chain.get(i-1).b==g.chain.get(i).a);if(!g.chain.isEmpty()){ok(g.left==g.chain.get(0).a);ok(g.right==g.chain.get(g.chain.size()-1).b);}}
   ok(g.finished());ok(!g.play(0,true));ok(!g.pass());ok(!g.draw());
  }
  ok("hunt".equals(KingGameRoutes980.localGame("treasure hunt")));ok("tic_tac_toe".equals(KingGameRoutes980.localGame("ttt")));
  System.out.println("PASS: "+checks+" assertions, 200 complete Domino matches, match scoring and route aliases");
 }
}
