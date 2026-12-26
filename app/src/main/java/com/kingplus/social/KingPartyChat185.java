package com.kingplus.social;

/** UI-independent guards for chat actions and asynchronous draft recovery. */
public final class KingPartyChat185 {
    private KingPartyChat185() {}
    public static boolean mayPost(boolean activeVisit, boolean memberSeen, boolean chatAllowed) {
        return activeVisit && memberSeen && chatAllowed;
    }
    public static boolean mayRestore(long sentRevision, long currentRevision,
                                     boolean sameComposer, boolean emptyDraft, boolean emptyReply) {
        return sentRevision == currentRevision && sameComposer && emptyDraft && emptyReply;
    }
    public static boolean serverAllows(boolean roomExists, boolean closed, boolean memberExists,
                                       String uid, String session, String storedUid, String storedSession) {
        return roomExists && !closed && memberExists &&
            KingRoomPresence967.matchesSession(uid,session,storedUid,storedSession);
    }
}
