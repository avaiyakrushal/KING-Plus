package com.kingplus.social;

/** Party controls talk to this boundary so a later RTC provider can be substituted. */
interface KingRoomVoice10066 {
    interface Listener { void onState(boolean connected, String message); }
    interface LevelListener { void onVoiceLevel(String uid, float level); }
    void start();
    void microphone(boolean allowed, int seat);
    void close();
}
