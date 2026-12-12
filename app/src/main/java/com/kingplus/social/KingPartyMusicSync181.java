package com.kingplus.social;

/** Latest playback intent, including updates received during async preparation. */
final class KingPartyMusicSync181 {
    private long position;
    private long observedAt;
    private boolean playing;
    void update(long position, boolean playing, long elapsedRealtime) {
        this.position=Math.max(0,Math.min(Integer.MAX_VALUE,position));
        this.playing=playing;
        this.observedAt=elapsedRealtime;
    }
    boolean playing(){return playing;}
    int position(long now, int duration) {
        long projected=project(position,playing,observedAt,now);
        return (int)Math.min(projected,duration>0?duration:Integer.MAX_VALUE);
    }
    static long project(long position, boolean playing, long observedAt, long now) {
        long base=Math.max(0,Math.min(Integer.MAX_VALUE,position));
        if(!playing||observedAt<=0||now<=observedAt)return base;
        long age=now-observedAt;
        return base+Math.min(age,Integer.MAX_VALUE-base);
    }
}
