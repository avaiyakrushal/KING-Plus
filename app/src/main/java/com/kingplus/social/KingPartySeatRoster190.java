package com.kingplus.social;
import java.util.Map;
/** Canonical presentation of a server roster; duplicate documents stay occupied. */
public final class KingPartySeatRoster190 {
    private KingPartySeatRoster190() {}
    public static int canonical(Map<Integer,String> roster,String uid){
        if(uid==null||uid.trim().isEmpty())return -1;
        int first=-1;
        for(Map.Entry<Integer,String> entry:roster.entrySet()){
            int n=entry.getKey();
            if(n<1||n>17||!uid.equals(entry.getValue()))continue;
            if(n==17)return 17;
            if(n==13){first=13;continue;}
            if(first==13)continue;
            if(first<0||n<first)first=n;
        }
        return first;
    }
    public static boolean duplicate(Map<Integer,String> roster,int seat){
        String uid=roster.get(seat);return uid!=null&&canonical(roster,uid)!=seat;
    }
    public static boolean unique(Map<Integer,String> roster,String uid,int seat){
        if(seat<1||seat>17||uid==null||uid.trim().isEmpty()||!uid.equals(roster.get(seat)))return false;
        int count=0;for(String value:roster.values())if(uid.equals(value))count++;
        return count==1;
    }
}
