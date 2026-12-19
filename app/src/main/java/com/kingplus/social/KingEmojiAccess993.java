package com.kingplus.social;

/** Original KING Plus action/live emoji access map. No paid VIP entitlement spoofing.
 * 0..49 original, 50..99 action and celebration FREE, 100..109 level cosmetics,
 * 110..119 uses VIP from verified recharge; 120..199 live face, music, party and social reactions are free; 200..255 new free GIF reactions.
 */
public final class KingEmojiAccess993 {
    private KingEmojiAccess993(){}
    public static final int CATALOG_SIZE=454;
    public static int requiredLevel(int id){
        if(id<100||id>109)return 0;
        final int[] req={3,5,7,10,12,15,18,20,25,30};
        return req[id-100];
    }
    public static int requiredVip(int id){
        if(id<110||id>119)return 0;
        final int[] req={1,1,2,3,4,5,6,7,8,21};
        return req[id-110];
    }
    public static boolean canSend(int id,int ordinaryLevel,int verifiedVip){
        if(id<0||id>=CATALOG_SIZE)return false;
        int vip=requiredVip(id);
        return vip>0 ? verifiedVip>=vip : Math.max(0,ordinaryLevel)>=requiredLevel(id);
    }
    public static String lockMessage(int id){
        if(id<0||id>=CATALOG_SIZE)return "Emoji not available";
        if(requiredVip(id)>0)
            return "Verified VIP "+requiredVip(id)+" is required to send this emoji.";
        if(requiredLevel(id)>0)return "Reach verified check-in level "+requiredLevel(id)+" to send this emoji.";
        return "FREE";
    }
    /** Groups are capped to 20-30 preview views to avoid low-memory process exits. */
    public static int[] range(int start,int end){
        int lo=Math.max(0,start),hi=Math.min(CATALOG_SIZE,end);
        int[] arr=new int[Math.max(0,hi-lo)];
        for(int n=0;n<arr.length;n++)arr[n]=lo+n;
        return arr;
    }
}
