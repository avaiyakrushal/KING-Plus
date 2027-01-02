package com.kingplus.social;

/** Permanent medals earned from the account's server-owned Daily Check-in record. */
enum KingMedals {
    FIRST_CHECKIN("first_checkin", "First Check-in", "🏅", 1, false),
    SEVEN_CHECKINS("seven_checkins", "Seven Check-ins", "🎖", 7, false),
    SEVEN_DAY_STREAK("seven_day_streak", "Seven-day Streak", "🔥", 7, true),
    THIRTY_CHECKINS("thirty_checkins", "Thirty Check-ins", "🏆", 30, false);

    final String id;
    final String label;
    final String icon;
    final int threshold;
    final boolean streak;

    KingMedals(String id, String label, String icon, int threshold, boolean streak) {
        this.id = id;
        this.label = label;
        this.icon = icon;
        this.threshold = threshold;
        this.streak = streak;
    }

    boolean earned(long claims, long bestStreak) {
        return (streak ? bestStreak : claims) >= threshold;
    }

    static KingMedals find(String id) {
        for (KingMedals medal : values()) if (medal.id.equals(id)) return medal;
        return null;
    }
}
