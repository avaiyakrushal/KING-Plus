package com.kingplus.social;

import android.content.Context;
import android.graphics.*;
import android.util.Base64;
import android.util.Base64InputStream;
import android.util.SparseArray;
import java.io.InputStream;
import java.lang.ref.WeakReference;

/** Transparent 20 fps loops sampled from the supplied room video. UI thread only. */
final class KingRoyalFaces321 {
    private static final int[] FRAMES={26,32,14,20,11,24,28,25,25,28,31,37,32,17,32,61};
    private static final int TILE=128,COLS=6;
    private static final SparseArray<WeakReference<Bitmap>> cache=new SparseArray<>();
    private final Bitmap bitmap;
    private final int count;
    private final Rect src=new Rect();
    private final RectF dst=new RectF();
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);

    private KingRoyalFaces321(Bitmap bitmap,int count){this.bitmap=bitmap;this.count=count;}

    static KingRoyalFaces321 load(Context context,int id){
        int[] ids=KingPartyGifCatalog158.ids(0);
        for(int i=0;i<ids.length;i++)if(ids[i]==id){
            WeakReference<Bitmap> ref=cache.get(id);
            Bitmap b=ref==null?null:ref.get();
            if(b==null){
                try(InputStream stream=new Base64InputStream(context.getAssets().open("royal321/"+id+".webp.b64"),Base64.DEFAULT)){
                    b=BitmapFactory.decodeStream(stream);
                    if(b==null||b.getWidth()!=COLS*TILE||b.getHeight()!=((FRAMES[i]+COLS-1)/COLS)*TILE)return null;
                    cache.put(id,new WeakReference<>(b));
                }catch(java.io.IOException|RuntimeException|OutOfMemoryError ignored){return null;}
            }
            return new KingRoyalFaces321(b,FRAMES[i]);
        }
        return null;
    }
    void draw(Canvas c,int w,int h,float seconds){
        int index=Math.max(0,Math.round(seconds*1000f)/50)%count;
        int x=index%COLS*TILE,y=index/COLS*TILE;
        src.set(x,y,x+TILE,y+TILE);
        float r=Math.min(w,h)*.5f;
        dst.set(w*.5f-r,h*.5f-r,w*.5f+r,h*.5f+r);
        c.drawBitmap(bitmap,src,dst,paint);
    }
}
