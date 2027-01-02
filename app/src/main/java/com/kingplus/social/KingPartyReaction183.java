package com.kingplus.social;

import java.util.Set;

/** Pure layout and event-history policy for server-confirmed Party reactions. */
final class KingPartyReaction183 {
    private KingPartyReaction183() {}
    static int size(int preferred,int width,int height,int avatarWidth,int avatarHeight){
        int limit=Math.min(preferred,Math.min(width,height));
        if(avatarWidth>0&&avatarHeight>0)limit=Math.min(limit,Math.min(avatarWidth,avatarHeight));
        return Math.max(0,limit);
    }
    static int clamp(int x,int dimension,int size){return Math.max(0,Math.min(Math.max(0,dimension-size),x));}
    static int left(int width,int size,boolean seated,int x,int avatarWidth){
        return clamp(seated?x+(avatarWidth-size)/2:(width-size)/2,width,size);
    }
    static int top(int height,int size,boolean seated,int y,int avatarHeight){
        return clamp(seated?y+(avatarHeight-size)/2:height/8,height,size);
    }
    /** The caller provides insertion order (LinkedHashSet), and records only actual display. */
    static void remember(Set<String> shown,String id){
        if(id==null||id.isEmpty())return;
        shown.add(id);
        while(shown.size()>160)shown.remove(shown.iterator().next());
    }
}
