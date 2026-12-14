package com.kingplus.social;

/** Clockwise path along the perimeter of a two-row board. */
final class KingHuntSpin261 {
    static final int PERIOD=27000, DURATION=7000;
    private static final int[] ORDER={0,1,2,3,7,6,5,4};
    static int at(long round,long elapsed,int target){
        int origin=(int)Math.floorMod(round,8L);
        if(elapsed<0)return -1;
        if(elapsed<4000)return ORDER[(origin+(int)(elapsed/125))%8];
        if(target<0||target>=8)return ORDER[(origin+32+(int)((elapsed-4000)/180))%8];
        if(elapsed>=DURATION)return target;
        int distance=0;
        while(ORDER[(origin+distance)%8]!=target)distance++;
        int steps=8+distance;
        double t=(elapsed-4000)/3000.0;
        int step=(int)(steps*(1.5*t-.5*t*t));
        return ORDER[(origin+Math.min(steps-1,step))%8];
    }
}
