package com.kingplus.social;

/** Uses timestamps from the current membership to compare room events on either phone. */
final class KingRoomEffectClock {
    private long joinedAt;
    private long sampledServerTime;
    private long sampledElapsed;

    void reset() {
        joinedAt=0L;
        sampledServerTime=0L;
        sampledElapsed=0L;
    }

    boolean observe(long serverJoin,long serverSample,long elapsed) {
        if(serverJoin<=0L||serverSample<serverJoin||elapsed<0L||serverSample<=sampledServerTime)return false;
        boolean first=joinedAt==0L;
        joinedAt=serverJoin;
        sampledServerTime=serverSample;
        sampledElapsed=elapsed;
        return first;
    }

    long now(long wallTime,long elapsed) {
        return sampledServerTime==0L?wallTime:sampledServerTime+Math.max(0L,elapsed-sampledElapsed);
    }

    boolean withinVisit(long created,long wallJoin) {
        long start=joinedAt==0L?wallJoin:joinedAt;
        return start>0L&&created>=start-1500L;
    }

    boolean recentReaction(long created,long wallJoin,long wallTime,long elapsed) {
        long age=now(wallTime,elapsed)-created;
        return created>0L&&withinVisit(created,wallJoin)&&age>=-10000L&&age<=12000L;
    }
}
