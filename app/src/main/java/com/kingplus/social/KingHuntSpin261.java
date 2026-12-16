package com.kingplus.social;

/** Continuous reverse-perimeter highlight; artwork never moves. */
final class KingHuntSpin261 {
    static final int PERIOD=27000, DURATION=7000;
    private static final int[] ORDER={0,4,5,6,7,3,2,1};
    private static final long FAST=3000L, LAND=6800L;
    private static final int FAST_STEPS=24;
    static int at(long round,long elapsed,int target){
        if(elapsed<0)return -1;
        int origin=(int)Math.floorMod(round,8L);
        if(elapsed<FAST)return ORDER[(origin+(int)(elapsed/125L))%8];
        if(target<0||target>=8){
            // No authoritative result: don't fabricate a stopping position.
            return elapsed<DURATION?ORDER[(origin+FAST_STEPS+(int)((elapsed-FAST)/180L))%8]:-1;
        }
        if(elapsed>=LAND)return target;
        int distance=0;
        while(ORDER[(origin+distance)%8]!=target)distance++;
        int steps=8+distance;
        double t=(elapsed-FAST)/(double)(LAND-FAST);
        int step=(int)Math.floor(steps*(2*t-t*t));
        // The last visible transition is one neighboring tile, not a jump.
        return ORDER[(origin+FAST_STEPS+Math.min(steps-1,step))%8];
    }
}
