package com.kingplus.social;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;

/** Foreground local sound check. Retain only a level, never save or transmit samples. */
final class KingSolo231 {
    interface Listener { void update(KingSolo231 source,float level); }
    private volatile boolean closed;
    private final Handler ui=new Handler(Looper.getMainLooper());
    void close(){closed=true;}
    @android.annotation.SuppressLint("MissingPermission")
    void start(Listener listener){
        new Thread(()->{
            AudioRecord recorder=null;
            try{
                int channel=AudioFormat.CHANNEL_IN_MONO,pcm=AudioFormat.ENCODING_PCM_16BIT;
                int minimum=AudioRecord.getMinBufferSize(16000,channel,pcm);
                if(minimum<=0||closed)return;
                recorder=new AudioRecord(MediaRecorder.AudioSource.MIC,16000,channel,pcm,Math.max(minimum*2,6400));
                if(closed||recorder.getState()!=AudioRecord.STATE_INITIALIZED)return;
                recorder.startRecording();
                if(recorder.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)return;
                short[] samples=new short[1600];
                while(!closed){
                    int n=recorder.read(samples,0,samples.length,AudioRecord.READ_NON_BLOCKING);
                    if(n<0)return;
                    if(n>0){
                        double sum=0;
                        for(int i=0;i<n;i++)sum+=(double)samples[i]*samples[i];
                        float rms=Math.min(1f,(float)Math.sqrt(sum/n)/3600f);
                        ui.post(()->{if(!closed)listener.update(this,rms);});
                    }
                    android.os.SystemClock.sleep(80);
                }
            }catch(RuntimeException ignored){
            }finally{
                if(recorder!=null){
                    try{recorder.stop();}catch(RuntimeException ignored){}
                    recorder.release();
                }
                if(!closed)ui.post(()->listener.update(this,-1));
            }
        },"KING-local-level").start();
    }
}
