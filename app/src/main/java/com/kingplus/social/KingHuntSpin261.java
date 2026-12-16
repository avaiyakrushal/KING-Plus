package com.kingplus.social;

/** Row-major highlight as observed in the reference video. Board art stays still. */
final class KingHuntSpin261 {
    static final int PERIOD=27000, DURATION=7000;
    static final int TEST_PICK=25000, TEST_SPIN=5000, TEST_RESULT=5000, TEST_PERIOD=35000;
    private static final int[] ORDER={0,1,2,3,4,5,6,7};

    static int at(long round,long elapsed,int target){
        return atDuration(round,elapsed,target,DURATION);
    }

    static int atDuration(long round,long elapsed,int target,int duration){
        if(elapsed<0)return -1;
        int origin=(int)Math.floorMod(round,8L);
        long fast=duration==TEST_SPIN?1600L:3000L;
        long land=duration==TEST_SPIN?3500L:6800L;
        int fastSteps=(int)(fast/100L);
        if(elapsed<fast)return ORDER[(origin+(int)(elapsed/100L))%8];
        if(target<0||target>=8)
            return elapsed<duration?ORDER[(origin+fastSteps+(int)((elapsed-fast)/180L))%8]:-1;
        if(elapsed>=land)return target;
        int start=(origin+fastSteps)%8;
        int distance=0;
        while(ORDER[(start+distance)%8]!=target)distance++;
        int steps=8+distance;
        double t=(elapsed-fast)/(double)(land-fast);
        int step=(int)Math.floor(steps*(2*t-t*t));
        return ORDER[(start+Math.min(steps-1,step))%8];
    }
}
