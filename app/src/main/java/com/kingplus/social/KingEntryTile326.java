package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.os.SystemClock;
import android.view.View;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Decode only visible cards, without retaining the full collection in memory. */
final class KingEntryTile326 extends View {
    private static final ExecutorService DECODER=Executors.newFixedThreadPool(2);
    private Future<?> task;
    private Movie movie;
    private int revision;
    private String key;
    KingEntryTile326(Context context){
        super(context);
        setLayerType(LAYER_TYPE_SOFTWARE,null);
    }
    static boolean animated(String key){
        return KingWelcomeGif294.ENTRY.equals(key)||KingEntranceView.vipEntryRank299(key)>0
            ||KingEntranceView.svipEntryRank301(key)>0;
    }
    void bind(String next){
        if(next.equals(key))return;
        release();
        key=next;
        invalidate();
    }
    private void release(){
        revision++;
        if(task!=null)task.cancel(false);
        task=null;
        movie=null;
    }
    @Override protected void onDetachedFromWindow(){
        release();
        super.onDetachedFromWindow();
    }
    private static Movie decode(Context context,String key){
        if(KingCosmetics.svipItem(key,"Ride")>0)return KingEntranceView.loadRide330(context,key);
        if(!KingWelcomeGif294.ENTRY.equals(key))return KingEntranceView.loadVipEntry299(context,key);
        try(java.io.InputStream in=context.getAssets().open("welcome294/entry.gif.b64");
            android.util.Base64InputStream raw=new android.util.Base64InputStream(in,android.util.Base64.DEFAULT)){
            return KingWelcomeGif294.decodeBytes(raw);
        }catch(java.io.IOException|RuntimeException ex){
            android.util.Log.w("KINGPlusEntry","Welcome preview unavailable",ex);
            return null;
        }
    }
    @Override protected void onDraw(Canvas c){
        if(task==null){
            final int id=revision;
            final String name=key;
            final Context app=getContext().getApplicationContext();
            task=DECODER.submit(()->{
                Movie m=decode(app,name);
                post(()->{if(id==revision){movie=m;invalidate();}});
            });
        }
        if(movie==null||movie.width()<1||movie.height()<1)return;
        boolean play=android.animation.ValueAnimator.areAnimatorsEnabled()&&movie.duration()>0;
        movie.setTime(play?(int)(SystemClock.uptimeMillis()%movie.duration()):movie.duration()/2);
        float scale=.97f*Math.min(getWidth()/(float)movie.width(),getHeight()/(float)movie.height());
        c.save();
        c.translate((getWidth()-movie.width()*scale)/2,(getHeight()-movie.height()*scale)/2);
        c.scale(scale,scale);
        movie.draw(c,0,0);
        c.restore();
        if(play&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateDelayed(100);
    }
}
