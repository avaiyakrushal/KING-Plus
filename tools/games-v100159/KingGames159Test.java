package com.kingplus.social;
import java.util.Random;
public class KingGames159Test {
 static int count;static void ok(boolean x,String m){count++;if(!x)throw new AssertionError(m);}
 public static void main(String[] args){
 KingLocalLudo159 g=new KingLocalLudo159(2,false);g.roll(3);ok(g.turn==2&&!g.rolled,"pass without six");g.roll(6);ok(g.legal(0),"enter on six");g.move(0);ok(g.pieces[8]==0&&g.turn==2,"entry + bonus");g.roll(6);g.move(1);g.roll(6);ok(g.turn==0&&!g.rolled,"three sixes");
 g=new KingLocalLudo159(4,false);g.pieces[0]=2;g.pieces[4]=42;g.roll(1);g.move(0);ok(g.pieces[4]==-1&&g.turn==0,"capture");g.pieces[0]=7;g.pieces[4]=47;g.roll(1);g.move(0);ok(g.pieces[4]==47&&g.turn==1,"safe square");
 g=new KingLocalLudo159(2,false);g.pieces[0]=55;g.pieces[1]=g.pieces[2]=g.pieces[3]=56;g.roll(2);ok(!g.rolled&&g.turn==2,"exact finish required");g.next();g.roll(1);g.move(0);ok(g.winner==0,"win");
 Random r=new Random(17);for(int capacity:new int[]{2,4}){for(int n=0;n<20;n++){g=new KingLocalLudo159(capacity,true);int i=0;while(g.winner<0&&i++<30000){if(g.rolled){int k=g.botChoice();ok(k>=0,"bot legal");g.move(k);}else g.roll(1+r.nextInt(6));}ok(g.winner>=0,"simulated complete match");}}
 KingCarrom159 c=new KingCarrom159(false);ok(c.discs.size()==20,"19 coins and striker");ok(!c.shoot(.5,.95,1),"forward guard");ok(!c.shoot(Double.NaN,.5,1),"finite aim");ok(c.shoot(.5,.5,1),"valid shot");ok(!c.shoot(.5,.5,1),"no concurrent shot");int j=0;while(c.rolling&&j++<800)c.step();ok(!c.rolling,"bounded physics");for(KingCarrom159.Disc d:c.discs)ok(Double.isFinite(d.x)&&Double.isFinite(d.y),"finite disc coordinates");
 c=new KingCarrom159(false);c.discs.get(1).x=.11;c.discs.get(1).y=.11;c.discs.get(1).vx=-.02;c.discs.get(1).vy=-.02;c.rolling=true;c.step();ok(c.discs.get(1).out&&c.points[0]==1,"actual pocket physics and score");
 c=new KingCarrom159(true);c.turn=1;c.place(.5);c.botShot(new Random(12));ok(c.rolling,"bot starts real physics shot");j=0;while(c.rolling&&j++<800)c.step();ok(!c.rolling,"bot shot settles");
 c=new KingCarrom159(false);c.discs.get(0).out=true;c.queen=true;c.settle();ok(c.queenOwner==0&&c.turn==0,"queen pending");c.queen=false;c.regular=1;c.points[0]=1;c.settle();ok(c.points[0]==4&&c.queenOwner==-1,"queen covered");
 c=new KingCarrom159(false);c.discs.get(0).out=true;c.queen=true;c.settle();c.queen=false;c.regular=0;c.settle();ok(!c.discs.get(0).out&&c.turn==1,"uncovered queen returned");
 c=new KingCarrom159(false);c.discs.get(1).out=true;c.points[0]=1;c.scored0.add(1);c.foul=true;c.settle();ok(!c.discs.get(1).out&&c.points[0]==0&&c.turn==1,"striker foul");
 c=new KingCarrom159(false);for(int i=0;i<19;i++)c.discs.get(i).out=true;c.points[0]=12;c.points[1]=9;c.settle();ok(c.finished&&c.winner==0,"winner");
 ok("carrom".equals(KingGameRoutes980.localGame("CAREM")),"route alias");ok(!KingGameRoutes980.onlineRoomRound("carrom"),"no fake online mode");System.out.println("PASS: "+count+" rule assertions, including 40 full simulated Ludo matches");
 }
}
