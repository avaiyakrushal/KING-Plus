package com.kingplus.social;
import java.util.Objects;
/** Immutable identity of the visit that opened a dialog or asynchronous action. */
public final class KingPartyActionVisit187 {
    private final String room, uid;
    private final int generation;
    private final boolean cloud;
    public KingPartyActionVisit187(String room,String uid,int generation,boolean cloud){
        this.room=room;this.uid=uid;this.generation=generation;this.cloud=cloud;
    }
    public boolean matchesIdentity(String room,String uid,int generation,boolean cloud,boolean visible){
        return visible && this.room!=null && !this.room.isEmpty() && this.room.equals(room)
            && Objects.equals(this.uid,uid) && this.generation==generation && this.cloud==cloud
            && (!cloud || (uid!=null&&!uid.isEmpty()));
    }
    public boolean matches(String room,String uid,int generation,boolean cloud,boolean visible,boolean member){
        return matchesIdentity(room,uid,generation,cloud,visible) && (!cloud||member);
    }
}
