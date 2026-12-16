package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Base64InputStream;

/** Original animated welcome assets, bundled offline; no purchase or expiry. */
final class KingWelcomeGif294 extends GradientDrawable {
    static final String FRAME="Royal Welcome Wings GIF";
    static final String BUBBLE="Royal Welcome Chat GIF";
    static final String ENTRY="Royal Welcome Entry GIF";
    private final Movie movie;
    private final long started=SystemClock.uptimeMillis();
    private final String kind;
    private final Runnable next=()->invalidateSelf();
    KingWelcomeGif294(Context c,String kind){
        this.kind=kind;
        Movie decoded=null;
        try(java.io.InputStream in=c.getAssets().open("welcome294/"+kind+".gif.b64");
            Base64InputStream bytes=new Base64InputStream(in,Base64.DEFAULT)){
            decoded=Movie.decodeStream(bytes);
        }catch(java.io.IOException|RuntimeException ignored){}
        movie=decoded;
        setColor(0xff41216b);
        setCornerRadius(12*c.getResources().getDisplayMetrics().density);
        setStroke(2,0xffffd67a);
    }
    @Override public void draw(Canvas c){
        if(movie==null||movie.width()<=0||movie.height()<=0){super.draw(c);return;}
        Rect b=getBounds();if(b.isEmpty())return;
        long elapsed=SystemClock.uptimeMillis()-started;
        movie.setTime((int)(elapsed%Math.max(1,movie.duration())));
        float sx=b.width()/(float)movie.width(),sy=b.height()/(float)movie.height();
        if(!"bubble".equals(kind)){sx=sy=Math.min(sx,sy);}
        c.save();c.translate(b.exactCenterX()-movie.width()*sx/2,b.exactCenterY()-movie.height()*sy/2);
        c.scale(sx,sy);movie.draw(c,0,0);c.restore();
        if(isVisible()){unscheduleSelf(next);scheduleSelf(next,SystemClock.uptimeMillis()+40);}
    }
    @Override public boolean setVisible(boolean visible,boolean restart){
        if(!visible)unscheduleSelf(next);
        return super.setVisible(visible,restart);
    }
}
