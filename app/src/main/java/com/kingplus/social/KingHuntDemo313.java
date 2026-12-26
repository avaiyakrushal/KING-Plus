package com.kingplus.social;
import java.util.*;

/**
 * A public, reproducible DEMO calendar. No server or wallet interaction.
 * Results can be calculated in advance, so never use this class for real rewards.
 */
final class KingHuntDemo313 {
    static final int PERIOD=KingHuntSpin261.TEST_PERIOD;
    static final long FIRST_ROUND=Math.floorDiv(1797532200000L,PERIOD);
    static long roundAt(long utc){return Math.floorDiv(utc,PERIOD);}
    static long phaseAt(long utc){return Math.floorMod(utc,PERIOD);}
    static long revealAt(long round){return round*PERIOD+KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN;}
    static long latestCompleted(long utc){
        long round=roundAt(utc);
        return utc>=revealAt(round)?round:round-1;
    }
    // Fixed public mixer: the same round produces the same sample animal on every phone.
    private static long mix(long z){
        z=(z^(z>>>30))*0xbf58476d1ce4e5b9L;
        z=(z^(z>>>27))*0x94d049bb133111ebL;
        return z^(z>>>31);
    }
    static int winner(long round){return (int)(mix(round+0x9e3779b97f4a7c15L)&7);}
    static long day319(long utc){return Math.floorDiv(utc+19800000L,86400000L);}
    // Four labelled practice opponents each cover four icons. Their picks depend
    // only on round and seat. Two cover each icon. No bot changes the user balance.
    static long bot319(long round,int seat){
        int animal=winner(round);
        return pick321(round,seat,animal)*KingHuntPlay314.multiplier(animal);
    }
    private static long pick321(long round,int seat,int animal){
        int rotation=(int)Math.floorMod(mix(round+7),4L);
        if(Math.floorMod(animal+rotation-seat,4)>=2)return 0;
        long points=1+Math.floorMod(mix(round*4+seat+83),20L);
        return points;
    }
    // Replay each practice seat's four picks before lock. No draw information is used.
    static long[] pool321(long round,long utc,long[] own){
        long[] pool=own.clone();
        long elapsed=utc-round*PERIOD;
        for(int seat=0;seat<4;seat++)for(int animal=0;animal<8;animal++){
            long at=Math.floorMod(mix(round*32+seat*8+animal+501),KingHuntSpin261.TEST_PICK-500L);
            if(elapsed>=at)pool[animal]+=pick321(round,seat,animal);
        }
        return pool;
    }
    static List<Map<String,Object>> ranking319(long first,long last,long own,long wins,String name,String photo){
        List<Map<String,Object>> rows=new ArrayList<>();
        String[] names={"Bot Rio","Bot Luna","Bot Kai","Bot Ace",name};
        for(int i=0;i<5;i++){
            long amount=0,count=0;
            if(i==4){amount=own;count=wins;}
            else for(long r=Math.max(first,FIRST_ROUND);r<=last;r++){
                long award=bot319(r,i);
                if(award>0){amount+=award;count++;}
            }
            if(amount<=0)continue;
            Map<String,Object> row=new HashMap<>();
            row.put("name",names[i]);row.put("mine",i==4);row.put("photo",i==4?photo:"");
            row.put("award",amount);row.put("bonus",amount);row.put("wins",count);rows.add(row);
        }
        rows.sort((a,b)->{
            int cmp=Long.compare((Long)b.get("award"),(Long)a.get("award"));
            if(cmp==0)cmp=Long.compare((Long)b.get("wins"),(Long)a.get("wins"));
            return cmp==0?Boolean.compare((Boolean)b.get("mine"),(Boolean)a.get("mine")):cmp;
        });
        return rows;
    }
    static List<Map<String,Object>> daily319(long day,long latest,long own,long wins,String name,String photo){
        long start=day*86400000L-19800000L;
        long first=latestCompleted(start-1)+1,last=Math.min(latest,latestCompleted(start+86400000L-1));
        return ranking319(first,last,own,wins,name,photo);
    }
    static long[] page(long utc,long before,int count){
        long latest=latestCompleted(utc);
        if(before>0)latest=Math.min(latest,Math.floorDiv(before-1-KingHuntSpin261.TEST_PICK-KingHuntSpin261.TEST_SPIN,PERIOD));
        int n=(int)Math.max(0,Math.min(Math.min(count,50),latest-FIRST_ROUND+1));
        long[] ids=new long[n];for(int i=0;i<n;i++)ids[i]=latest-i;return ids;
    }
}
