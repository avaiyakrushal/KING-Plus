package com.kingplus.social;
/** Pure member eligibility gate for the transaction that grants room roles. */
public final class KingPartyRole188 {
    private KingPartyRole188() {}
    public static boolean currentHostSession(String actor,String session,boolean memberExists,String memberUid,String memberSession){
        return actor!=null&&!actor.isEmpty()&&session!=null&&!session.isEmpty()&&memberExists
            &&actor.equals(memberUid)&&session.equals(memberSession);
    }
    public static boolean canGrant(String actor,String target,boolean memberExists,String memberUid,boolean banExists){
        return actor!=null&&!actor.isEmpty()&&target!=null&&!target.isEmpty()&&!actor.equals(target)
            &&memberExists&&target.equals(memberUid)&&!banExists;
    }
}
