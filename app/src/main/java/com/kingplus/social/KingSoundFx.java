package com.kingplus.social;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public final class KingSoundFx {
    private static SoundPool pool;
    private static int gift, join, level, win;
    private static final java.util.Set<Integer> loaded=new java.util.HashSet<>();
    private static final java.util.Map<Integer,Long> pending=new java.util.HashMap<>();
    private KingSoundFx() {}
    private static synchronized void ensure(Context c) {
        if (pool != null) return;
        AudioAttributes a = new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        pool = new SoundPool.Builder().setMaxStreams(4).setAudioAttributes(a).build();
        pool.setOnLoadCompleteListener((soundPool,id,status)->{
            synchronized(KingSoundFx.class){
                Long at=pending.remove(id);
                if(status!=0)return;
                loaded.add(id);
                if(at!=null&&android.os.SystemClock.elapsedRealtime()-at<=500)
                    soundPool.play(id,1f,1f,1,0,1f);
            }
        });
        gift = pool.load(c, R.raw.king_gift, 1);
        join = pool.load(c, R.raw.king_join, 1);
        level = pool.load(c, R.raw.king_level, 1);
        win = pool.load(c, R.raw.king_win, 1);
    }
    private static synchronized void play(Context c, int which) { try { ensure(c.getApplicationContext()); int id=which==1?gift:which==2?join:which==3?level:win; if(id!=0){if(loaded.contains(id))pool.play(id,1f,1f,1,0,1f);else pending.put(id,android.os.SystemClock.elapsedRealtime());} } catch (Throwable ignored) {} }
    static void prepare(Context c){ try { ensure(c.getApplicationContext()); } catch (RuntimeException ignored) {} }
    public static void gift(Context c){ play(c,1); }
    public static void join(Context c){ play(c,2); }
    public static void level(Context c){ play(c,3); }
    public static void win(Context c){ play(c,4); }
}
