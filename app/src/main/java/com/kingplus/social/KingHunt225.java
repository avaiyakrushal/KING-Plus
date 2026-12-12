package com.kingplus.social;

import java.util.Random;

/** Five-map expedition. Distances count horizontal and vertical steps only. */
final class KingHunt225 {
    static final int MAPS=5;
    int map, target, opened, score, wins, last=-1, streak;
    boolean assisted;
    final int[] history={-1,-1,-1,-1,-1};
    int result(int i){
        if(i==map&&done())return award();
        return i>=0&&i<map?history[i]:-1;
    }
    KingHunt225(Random rng){target=rng.nextInt(9);}
    int width(){return 3+map/2;}
    int cells(){return width()*width();}
    int left(){return width()-Integer.bitCount(opened);}
    boolean seen(int i){return (opened&(1<<i))!=0;}
    boolean found(){return seen(target);}
    boolean done(){return found()||left()==0;}
    boolean complete(){return done()&&map==MAPS-1;}
    int distance(int a,int b){
        return Math.abs(a/width()-b/width())+Math.abs(a%width()-b%width());
    }
    boolean possible(int candidate){
        if(seen(candidate))return false;
        for(int i=0;i<cells();i++)if(seen(i)&&distance(i,candidate)!=distance(i,target))return false;
        return true;
    }
    boolean hint(){
        if(done()||opened==0||assisted)return false;
        assisted=true;return true;
    }
    int award(){return found()?100+left()*25+10*(streak-1)-(assisted?25:0):0;}
    boolean dig(int i){
        if(i<0||i>=cells()||done()||seen(i))return false;
        opened|=1<<i;last=i;
        if(found()){wins++;streak++;score+=award();}
        else if(done())streak=0;
        return true;
    }
    boolean next(Random rng){
        if(!done()||complete())return false;
        history[map]=award();
        map++;opened=0;last=-1;assisted=false;target=rng.nextInt(cells());return true;
    }
    String save(){return map+","+target+","+opened+","+score+","+wins+","+last+","+streak+","+(assisted?1:0)+","+history[0]+","+history[1]+","+history[2]+","+history[3];}
    static KingHunt225 load(String raw,Random rng){
        try{
            String[] parts=raw.split(",");
            if(parts.length!=8&&parts.length!=12)return new KingHunt225(rng);
            int[] v=new int[8];for(int i=0;i<8;i++)v[i]=Integer.parseInt(parts[i]);
            KingHunt225 h=new KingHunt225(rng);
            h.map=v[0];h.target=v[1];h.opened=v[2];h.score=v[3];h.wins=v[4];h.last=v[5];h.streak=v[6];h.assisted=v[7]==1;
            if(parts.length==12)for(int i=0;i<4;i++){
                int points=Integer.parseInt(parts[8+i]);
                if(points>=0&&points<=240&&i<h.map)h.history[i]=points;
            }
            if(h.map>=0&&h.map<MAPS&&h.target>=0&&h.target<h.cells()&&h.opened>=0&&h.opened<(1<<h.cells())&&
                (v[7]==0||v[7]==1)&&(!h.assisted||h.opened!=0)&&(!h.found()||h.target==h.last&&h.streak>0)&&h.left()>=0&&h.score>=0&&h.score<=1200&&h.wins>=0&&h.wins<=h.map+1&&h.streak>=0&&h.streak<=h.wins&&
                (h.opened==0?h.last==-1:h.last>=0&&h.last<h.cells()&&h.seen(h.last)))return h;
        }catch(RuntimeException invalid){/* old or missing progress */}
        return new KingHunt225(rng);
    }
}
