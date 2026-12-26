package com.kingplus.social;

import android.app.Activity;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.SystemClock;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/** Each gift gets its own repeatable melody/timbre.
 * Original synthetic tones, not proprietary Bolo Hi audio or voice recordings.
 * One tiny short 16-bit PCM stream at a time; no sound library / bitmap cache.
 */
public final class KingGiftSound993 {
    private KingGiftSound993(){}
    private static final Object AUDIO_LOCK9948=new Object();
    private static final KingGiftAudioQueue9948 pending9948=new KingGiftAudioQueue9948();
    private static boolean workerRunning9948=false;
    private static volatile long audioGeneration9948=0L;
    private static volatile AudioTrack activeTrack9948;
    public static boolean enabled(Activity a){
        // All gift effects are silent by product design; room music and voice stay separate.
        return false;
    }
    public static void setEnabled(Activity a,boolean enabled){
        stopRoomAudio();
        if(a!=null)a.getSharedPreferences("MainActivity",Activity.MODE_PRIVATE)
          .edit().putBoolean("gift_audio_993",false).apply();
    }
    public static String style(String gift){
        return KingGiftAudioPolicy9948.style(gift);
    }
    /** Distinct pitches/patterns even for two gifts in the SAME category. */
    public static int signature(String gift){
        return KingGiftAudioPolicy9948.signature(gift);
    }
    /** One real Gift animation event = one queued sound, even for repeated Roses. */
    public static void preview(Activity host,String gift){
        if(host==null||!enabled(host))return;
        stopRoomAudio();play(host,gift);
    }
    public static void play(Activity host,String gift){
        if(host==null||host.isFinishing()||host.isDestroyed()||!enabled(host))return;
        final long generation9948;
        synchronized(AUDIO_LOCK9948){
            if(!pending9948.offer(gift))return; // bounded to protect voice CPU
            if(workerRunning9948)return;
            workerRunning9948=true;
            generation9948=audioGeneration9948;
        }
        new Thread(()->{
            // No finally racing a newly started sound worker. The worker
            // releases ownership in the SAME critical section as empty poll.
            while(true){
                final String next9948;
                synchronized(AUDIO_LOCK9948){
                    if(generation9948!=audioGeneration9948)return;
                    next9948=pending9948.poll();
                    if(next9948==null){
                        workerRunning9948=false;
                        return;
                    }
                }
                try{
                    if(host.isFinishing()||host.isDestroyed()||!enabled(host))continue;
                    playOne9948(next9948,generation9948);
                }catch(RuntimeException ignored){
                    // Failed individual sound must not strand subsequent gifts.
                }
            }
        },"KING-Gift-Sounds-FIFO").start();
    }
    /** Stops outgoing Gift audio when leaving a Party/call; never changes Gift receipts. */
    public static void stopRoomAudio(){
        final AudioTrack track9948;
        synchronized(AUDIO_LOCK9948){
            audioGeneration9948++;
            pending9948.clear();
            workerRunning9948=false;
            track9948=activeTrack9948;
            activeTrack9948=null;
        }
        if(track9948!=null)try{track9948.stop();}catch(Exception ignored){}
    }
    private static void playOne9948(String gift,long generation9948){
        final int sig=signature(gift);
        final String type=style(gift);
        AudioTrack track=null;
        try{
                final int rate=16000;
                byte[] audio=KingFoley227.render(gift);
                final double duration=audio.length/(2.0*rate);
                track=new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(audio.length).build();
                if(generation9948!=audioGeneration9948)return;
                if(track.write(audio,0,audio.length)>0){
                    synchronized(AUDIO_LOCK9948){
                        if(generation9948!=audioGeneration9948)return;
                        activeTrack9948=track;
                        track.play();
                    }
                    Thread.sleep((long)(duration*1000)+60L);
                }
        }catch(Exception ignored){
            // Audio failures must never affect voice, gifting, or Firestore writes.
        }finally{
            synchronized(AUDIO_LOCK9948){
                if(activeTrack9948==track)activeTrack9948=null;
            }
            if(track!=null){
                try{track.stop();}catch(Exception ignored){}
                try{track.release();}catch(Exception ignored){}
            }
        }
    }
}
