package com.kingplus.social;
import java.util.Random;
class HuntTest {
    static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        Random rng=new Random(225);
        int outcomes=0;
        for(int m=0;m<5;m++){
            int cells=(3+m/2)*(3+m/2);
            for(int target=0;target<cells;target++)for(int start=0;start<cells;start++){
                KingHunt225 h=new KingHunt225(rng);h.map=m;h.target=target;
                check(!h.dig(-1)&&!h.dig(cells)&&!h.hint()&&!h.next(rng));
                check(h.dig(start)&&!h.dig(start));
                if(start!=target){
                    check(h.possible(target)&&h.hint()&&!h.hint()&&h.dig(target));
                    check(h.score==75+(h.width()-2)*25);
                }
                check(h.found()&&!h.dig((target+1)%cells));
                check(KingHunt225.load(h.save(),rng).save().equals(h.save()));
                check(h.next(rng)==(m<4));outcomes++;
            }
        }
        KingHunt225 h=new KingHunt225(rng);
        for(int i=0;i<5;i++){check(h.dig(h.target));check(h.next(rng)==(i<4));}
        check(h.complete()&&h.wins==5&&h.score==950);
        KingHunt225 saved=KingHunt225.load(h.save(),rng);
        int total=0;
        for(int i=0;i<5;i++){check(saved.result(i)>0);total+=saved.result(i);}
        check(total==saved.score);
        KingHunt225 legacy=KingHunt225.load("1,2,0,100,1,-1,1,0",rng);
        check(legacy.map==1&&legacy.score==100&&legacy.result(0)==-1);
        h=new KingHunt225(rng);h.target=8;
        check(h.dig(0)&&h.dig(1)&&h.dig(2)&&h.done()&&!h.found()&&!h.dig(8)&&h.next(rng));
        check(h.result(0)==0&&h.result(1)==-1);
        System.out.println(outcomes+" map/first-pick combinations passed, plus win streak, loss and restore");
    }
}
