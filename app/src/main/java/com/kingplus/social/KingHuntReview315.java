package com.kingplus.social;

/** Read-only demo archive helpers and monotonic round locking. No real wallet or server writes. */
final class KingHuntReview315 {
    static boolean isCompleted(long round,long now){
        return round>=KingHuntDemo313.FIRST_ROUND&&round<=KingHuntDemo313.latestCompleted(now);
    }
    /** One-based round identifier, never disclose a future result through archive navigation. */
    static long findRound(String input,long now){
        if(input==null)return -1;
        try{
            long number=Long.parseLong(input.trim().replace(",",""));
            long latest=KingHuntDemo313.latestCompleted(now);
            if(number<=0||latest<KingHuntDemo313.FIRST_ROUND||number>latest-KingHuntDemo313.FIRST_ROUND+1)return -1;
            return KingHuntDemo313.FIRST_ROUND+number-1;
        }catch(NumberFormatException e){return -1;}
    }
    static boolean matches(int winner,int animal,int filter,boolean played,long stake,long award){
        if(winner<0||winner>7||animal>=0&&winner!=animal)return false;
        return filter==0||played&&(filter==1||filter==2&&award>stake||filter==3&&award<=stake);
    }
    static boolean netMatches(int filter,long stake,long award){
        return filter==0||filter==1&&award>stake||filter==2&&award<stake||filter==3&&award==stake;
    }
    static String netLabel(long stake,long award){return award>stake?"Net gain":award<stake?"Net loss":"Break even";}
    /** Do not reopen observed locked/settled local rounds if Android wall time moves backward. */
    static boolean clockBlocked(long now,long savedRound,boolean settled,long lockedRound){
        long round=KingHuntDemo313.roundAt(now);
        int phase=KingHuntPlay314.phase(now);
        return round<KingHuntDemo313.FIRST_ROUND||round<savedRound||round<lockedRound||
               round==lockedRound&&phase==0||round==savedRound&&settled&&phase!=2;
    }
    static boolean canEdit(long now,long round,boolean settled,long lockedRound){
        return !settled&&!clockBlocked(now,round,false,lockedRound)&&KingHuntPlay314.canEdit(now,round);
    }
}
