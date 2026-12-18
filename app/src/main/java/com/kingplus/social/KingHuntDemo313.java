package com.kingplus.social;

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
    static long sampleScore(long seed,int rank){return (6-rank)*1000L+Math.floorMod(mix(seed+31L*rank),700);}
    static long[] page(long utc,long before,int count){
        long latest=latestCompleted(utc);
        if(before>0)latest=Math.min(latest,Math.floorDiv(before-1-KingHuntSpin261.TEST_PICK-KingHuntSpin261.TEST_SPIN,PERIOD));
        int n=(int)Math.max(0,Math.min(Math.min(count,50),latest-FIRST_ROUND+1));
        long[] ids=new long[n];for(int i=0;i<n;i++)ids[i]=latest-i;return ids;
    }
}
