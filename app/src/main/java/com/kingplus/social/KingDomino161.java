package com.kingplus.social;
import java.util.*;
/** Double-six draw dominoes, two players, no stakes. */
final class KingDomino161 {
    static final class Tile {final int a,b;Tile(int a,int b){this.a=a;this.b=b;}int pips(){return a+b;}public String toString(){return a+" | "+b;}}
    final List<Tile> human=new ArrayList<>(),bot=new ArrayList<>(),stock=new ArrayList<>(),chain=new ArrayList<>();
    int left=-1,right=-1,turn=0,passes,winner=-2;String message="Your turn";
    KingDomino161(Random r){for(int i=0;i<=6;i++)for(int j=i;j<=6;j++)stock.add(new Tile(i,j));Collections.shuffle(stock,r);for(int i=0;i<7;i++){human.add(take());bot.add(take());}}
    Tile take(){return stock.remove(stock.size()-1);} boolean finished(){return winner!=-2;}
    List<Tile> hand(){return turn==0?human:bot;}
    boolean matches(Tile t,boolean l){int e=l?left:right;return e<0||t.a==e||t.b==e;}
    boolean hasMove(){for(Tile t:hand())if(matches(t,true)||matches(t,false))return true;return false;}
    boolean play(int index,boolean l){if(finished()||index<0||index>=hand().size())return false;Tile t=hand().get(index);if(!matches(t,l))return false;hand().remove(index);if(chain.isEmpty()){left=t.a;right=t.b;chain.add(t);}else if(l){int e=t.a==left?t.b:t.a;chain.add(0,new Tile(e,left));left=e;}else{int e=t.a==right?t.b:t.a;chain.add(new Tile(right,e));right=e;}passes=0;message=(turn==0?"You":"Bot")+" played "+t;if(hand().isEmpty()){winner=turn;return true;}turn=1-turn;return true;}
    boolean draw(){if(finished()||hasMove()||stock.isEmpty())return false;hand().add(take());message="Tile drawn";return true;}
    boolean pass(){if(finished()||hasMove()||!stock.isEmpty())return false;passes++;turn=1-turn;if(passes==2){int a=pips(human),b=pips(bot);winner=a==b?-1:a<b?0:1;}message="Turn passed";return true;}
    static int pips(List<Tile> hand){int n=0;for(Tile t:hand)n+=t.pips();return n;}
    void botTurn(){if(turn!=1||finished())return;while(!hasMove()&&draw()){}for(int i=0;i<bot.size();i++){if(play(i,true)||play(i,false))return;}pass();}
}
