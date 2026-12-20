package com.kingplus.social;

import android.annotation.TargetApi;
import android.content.res.AssetManager;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Native animated WebP playback. Decode only visible expressions, off the UI thread. */
@TargetApi(28)
final class KingExpression324 {
    private static final ExecutorService queue=Executors.newFixedThreadPool(2);
    private static final Handler main=new Handler(Looper.getMainLooper());
    static void load(LiveEmojiView view,int id,int ticket,int pixels){
        WeakReference<LiveEmojiView> owner=new WeakReference<>(view);
        AssetManager assets=view.getContext().getApplicationContext().getAssets();
        queue.execute(()->{
            if(owner.get()==null)return;
            Drawable loaded=null;
            try{
                ImageDecoder.Source source=ImageDecoder.createSource(assets,"royal324/"+id+".webp");
                Drawable d=ImageDecoder.decodeDrawable(source,(decoder,info,src)->{
                    int side=Math.min(384,Math.max(128,pixels));
                    decoder.setTargetSize(side,side);
                });
                if(d instanceof AnimatedImageDrawable){
                    ((AnimatedImageDrawable)d).setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                    loaded=d;
                }
            }catch(java.io.IOException|RuntimeException|OutOfMemoryError unavailable){
                // The original offline sprite loop is available on every supported device.
            }
            final Drawable ready=loaded;
            main.post(()->{
                LiveEmojiView target=owner.get();
                if(target!=null)target.install324(ticket,ready);
            });
        });
    }
}
