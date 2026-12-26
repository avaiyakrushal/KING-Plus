package com.kingplus.social;

/** Catalog identity and lifetime shared by room gift sending and rendering. */
enum KingRoomGiftFilter {
    UNIVERSE("Universe", "universe", 0xffd0a4ff, 0xff7a61ff),
    AURORA("Aurora", "aurora", 0xffa2ffe4, 0xff8fa9ff),
    METEOR_SHOWER("Meteor Shower", "meteor-shower", 0xffffd080, 0xffff737c),
    MOON_WALK("Moon Walk", "moon-walk", 0xffe8f0ff, 0xff8cadea),
    VIP_CROWN("VIP Crown", "vip-crown", 0xffffe598, 0xffffad48),
    EMPEROR_CROWN("Emperor Crown", "emperor-crown", 0xffffedb6, 0xfffa80d4);

    static final long DURATION_MS = 30_000L;
    final String giftName;
    final String id;
    final int light;
    final int accent;

    KingRoomGiftFilter(String giftName, String id, int light, int accent) {
        this.giftName = giftName;
        this.id = id;
        this.light = light;
        this.accent = accent;
    }

    static KingRoomGiftFilter forGift(String name) {
        for (KingRoomGiftFilter filter : values()) {
            if (filter.giftName.equals(name)) return filter;
        }
        return null;
    }

    static long remaining(long now, long createdAt, Long duration) {
        if (duration == null || duration != DURATION_MS || now <= 0 || createdAt <= 0) return 0;
        long age = now - createdAt;
        return age < -10_000L ? 0 : Math.max(0L, DURATION_MS - Math.max(0L, age));
    }

    static final class VisitEffect {
        final KingRoomGiftFilter filter;
        final String eventId;
        final String recipientUid;
        final String recipientSession;
        final long createdAt;
        final long expiresElapsed;

        VisitEffect(KingRoomGiftFilter filter, String eventId, String recipientUid,
                    String recipientSession, long createdAt, long expiresElapsed) {
            this.filter = filter;
            this.eventId = eventId;
            this.recipientUid = recipientUid;
            this.recipientSession = recipientSession;
            this.createdAt = createdAt;
            this.expiresElapsed = expiresElapsed;
        }

        boolean isNewerThan(VisitEffect current) {
            return current == null || createdAt > current.createdAt
                || (createdAt == current.createdAt && eventId.compareTo(current.eventId) > 0);
        }

        boolean canRender(String verifiedSession, long elapsed) {
            return recipientSession.equals(verifiedSession) && elapsed < expiresElapsed;
        }
    }
}
