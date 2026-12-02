package com.kingplus.social;

public final class KingRoomGiftFilterTest {
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        KingRoomGiftFilter aurora = KingRoomGiftFilter.forGift("Aurora");
        long duration = KingRoomGiftFilter.DURATION_MS;
        long createdAt = 100_000L;
        check(aurora == KingRoomGiftFilter.AURORA, "Original catalog identity");
        check(KingRoomGiftFilter.forGift("Private Jet") == null, "Ordinary room gift");
        check(KingRoomGiftFilter.forGift("aurora") == null, "Exact name check");
        check(KingRoomGiftFilter.remaining(createdAt, createdAt, duration) == duration, "Fresh effect");
        check(KingRoomGiftFilter.remaining(createdAt + 28_000L, createdAt, duration) == 2_000L,
            "Restore only the remaining effect time");
        check(KingRoomGiftFilter.remaining(createdAt + duration, createdAt, duration) == 0L,
            "Expired effect stays expired");
        check(KingRoomGiftFilter.remaining(createdAt, createdAt, duration + 1) == 0L,
            "Invalid duration rejected");
        check(KingRoomGiftFilter.remaining(createdAt - 10_001L, createdAt, duration) == 0L,
            "Unreasonable future timestamp rejected");
        check(KingRoomGiftFilter.remaining(createdAt - 1_000L, createdAt, duration) == duration,
            "Clock skew cannot extend a full effect");

        KingRoomGiftFilter.VisitEffect first = new KingRoomGiftFilter.VisitEffect(aurora,
            "gift_1", "target", "visit", createdAt, 31_000L);
        KingRoomGiftFilter.VisitEffect newer = new KingRoomGiftFilter.VisitEffect(aurora,
            "gift_2", "target", "visit", createdAt + 1L, 31_001L);
        check(first.canRender("visit", 30_999L), "Exact verified visit may render while active");
        check(!first.canRender("visit", 31_000L), "Stop at monotonic deadline");
        check(!first.canRender("replacement", 30_500L), "Replacement visit cannot inherit effect");
        check(!first.canRender(null, 30_500L), "Unknown membership cannot render");
        check(newer.isNewerThan(first) && !first.isNewerThan(newer), "Latest confirmed filter wins");
        check(!first.isNewerThan(first), "Duplicate cannot restart an effect");

        check(!KingGiftReplayGuard9942.allow(createdAt, createdAt, "sender", "sender", false, false),
            "Normal sender still animates through its usual path");
        check(KingGiftReplayGuard9942.allow(createdAt, createdAt, "sender", "sender", false, false, true),
            "Sender may animate a live confirmed filter event");
        check(!KingGiftReplayGuard9942.allow(createdAt, createdAt, "sender", "sender", true, false, true),
            "Sender history cannot replay audio");
        System.out.println("PASS Party filter catalog, expiry, exact visit scope and playback policy");
    }
}
