package com.kingplus.social;

/** Durable identity and session guards for multi-phone Party presence. */
public final class KingRoomPresence967 {
    private KingRoomPresence967() {}

    public static boolean isActive(String requestedRoom, String requestedUid,
                                   int requestedGeneration, String actualRoom,
                                   String actualUid, int actualGeneration,
                                   boolean cloudRoom, boolean alive) {
        return alive && cloudRoom && requestedRoom != null
            && !requestedRoom.trim().isEmpty()
            && requestedUid != null && !requestedUid.isEmpty()
            && requestedGeneration > 0
            && requestedGeneration == actualGeneration
            && requestedRoom.equals(actualRoom)
            && requestedUid.equals(actualUid);
    }

    /** Never delete another phone's member record when both share a Firebase UID.
     * On legacy members without a session id, fall back to matching the exact device.
     */
    public static boolean canRemove(String storedSession, String leavingSession,
                                    String storedDevice, String leavingDevice) {
        if (storedSession != null && !storedSession.isEmpty()) {
            return leavingSession != null && !leavingSession.isEmpty()
                && storedSession.equals(leavingSession);
        }
        return storedDevice != null && !storedDevice.isEmpty()
            && leavingDevice != null && !leavingDevice.isEmpty()
            && storedDevice.equals(leavingDevice);
    }

    /** A delayed menu may act only during the same confirmed room visit and on the same occupant. */
    public static boolean canUseSeatMenu(boolean activeVisit, boolean membershipSeen,
                                          String capturedOccupant, String currentOccupant) {
        return activeVisit && membershipSeen && java.util.Objects.equals(capturedOccupant,currentOccupant);
    }

    public static boolean isStale(long lastSeenMs, long nowMs, long ttlMs) {
        return lastSeenMs > 0 && nowMs >= lastSeenMs
            && ttlMs > 0 && (nowMs - lastSeenMs) > ttlMs;
    }
    /** Server membership must belong to this exact visit, not merely this account. */
    public static boolean matchesSession(String uid,String session,String storedUid,String storedSession) {
        return uid!=null&&!uid.isEmpty()&&session!=null&&!session.isEmpty()
            &&uid.equals(storedUid)&&session.equals(storedSession);
    }

    /** Main-thread single-flight gate; a completion from a prior visit cannot clear its successor. */
    public static final class VisitFlight {
        private int generation;
        private Object active;
        public Object begin(int visit) {
            if(visit<=0||(active!=null&&generation==visit))return null;
            generation=visit;
            active=new Object();
            return active;
        }
        public boolean finish(Object token) {
            if(token==null||active!=token)return false;
            active=null;
            return true;
        }
    }
}
