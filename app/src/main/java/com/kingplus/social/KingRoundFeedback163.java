package com.kingplus.social;
/** A result animation is emitted only when an observed active round closes, never for
 * cached history, duplicate snapshots, cancellations or the first snapshot on reconnect. */
final class KingRoundFeedback163 {
    private long active=-1,played=-1;
    boolean observe(long round,String status,String result,boolean cancelled){
        if(round<=0){active=-1;return false;}
        if("active".equals(status)){if(round>played)active=round;return false;}
        if(!"closed".equals(status)||active!=round||played>=round)return false;
        active=-1;played=round;
        return !cancelled&&result!=null&&!result.trim().isEmpty();
    }
}
