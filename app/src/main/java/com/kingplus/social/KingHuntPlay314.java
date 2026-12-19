package com.kingplus.social;

/** Rules for isolated, non-exchangeable demo points. Never use for real prizes. */
final class KingHuntPlay314 {
    static final long MAX=9007199254740991L;
    private static final int[] MUL={5,5,5,5,10,15,25,45};
    static int multiplier(int animal){return animal>=0&&animal<MUL.length?MUL[animal]:0;}
    static long total(long[] picks){
        if(picks==null||picks.length!=8)return -1;
        long sum=0;
        for(long p:picks){if(p<0||p>MAX-sum)return -1;sum+=p;}
        return sum;
    }
    // Add one complete selection atomically. No partial deduction on rejection.
    static long place(long balance,long[] picks,long[] extra){
        long before=total(picks),add=total(extra);
        if(balance<0||balance>MAX||before<0||add<=0||add>balance||before>MAX-balance)return -1;
        long left=balance-add;
        for(int i=0;i<8;i++){
            if(extra[i]>MAX-picks[i]||picks[i]+extra[i]>(MAX-left)/MUL[i])return -1;
        }
        for(int i=0;i<8;i++)picks[i]+=extra[i];
        return left;
    }
    // Only called during the selection phase: return exactly the pending points.
    static long undo(long balance,long[] picks,long[] last){
        long pending=total(picks),refund=total(last);
        if(balance<0||balance>MAX||pending<0||pending>MAX-balance||refund<=0||refund>pending)return -1;
        for(int i=0;i<8;i++)if(last[i]>picks[i])return -1;
        for(int i=0;i<8;i++)picks[i]-=last[i];
        return balance+refund;
    }
    static long clear(long balance,long[] picks){
        long paid=total(picks);
        if(balance<0||balance>MAX||paid<0||paid>MAX-balance)return -1;
        java.util.Arrays.fill(picks,0);
        return balance+paid;
    }
    static long award(long balance,long[] picks,int winner){
        if(balance<0||balance>MAX||total(picks)<0||multiplier(winner)==0)return 0;
        long room=MAX-balance;
        return picks[winner]>room/MUL[winner]?room:picks[winner]*MUL[winner];
    }
    static boolean receiptValid(long[] picks,long paid,long award,int winner){
        return total(picks)==paid&&paid>0&&award>=0&&award<=award(0,picks,winner)&&multiplier(winner)>0;
    }
    static int[] frequency(long utc){
        int[] count=new int[8];
        for(long round:KingHuntDemo313.page(utc,0,50))count[KingHuntDemo313.winner(round)]++;
        return count;
    }
    // Same ordering as hunt258.hot: positive totals, largest first, tile order on ties.
    static int[] hotRanks(long[] pool){
        int[] ranks=new int[8];
        for(int place=1;place<=4;place++){
            int best=-1;
            for(int i=0;i<8;i++){
                if(ranks[i]==0&&pool[i]>0&&(best<0||pool[i]>pool[best]))best=i;
            }
            if(best<0)break;
            ranks[best]=place;
        }
        return ranks;
    }
    static long publicRound(long round){return Math.max(1,round-KingHuntDemo313.FIRST_ROUND+1);}
    static int phase(long utc){
        long p=KingHuntDemo313.phaseAt(utc);
        return p<KingHuntSpin261.TEST_PICK?0:p<KingHuntSpin261.TEST_PICK+KingHuntSpin261.TEST_SPIN?1:2;
    }
    static boolean canEdit(long utc,long round){return KingHuntDemo313.roundAt(utc)==round&&phase(utc)==0;}
}
