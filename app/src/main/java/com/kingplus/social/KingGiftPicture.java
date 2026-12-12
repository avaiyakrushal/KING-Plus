package com.kingplus.social;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

/** The shop and receipt look up the same original gift artwork by catalog name. */
final class KingGiftPicture {
    private static final int[] PAGES={R.drawable.king_gifts_0,R.drawable.king_gifts_1,
        R.drawable.king_gifts_2,R.drawable.king_gifts_3,
        R.drawable.king_gifts_4,R.drawable.king_gifts_5,R.drawable.king_gifts_6,R.drawable.king_gifts_7,R.drawable.king_gifts_8,R.drawable.king_gifts_9};
    private static final Bitmap[] sheets=new Bitmap[PAGES.length];
    private final Rect tile=new Rect();
    private final RectF bounds=new RectF();
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Bitmap bitmap;

    private static final int[] LEGACY={50,32,27,105,40,4};
    static KingGiftPicture find(Resources res,String gift){
        String[] names=PartyActivity.giftNames;
        for(int i=0;i<names.length;i++){
            if(!names[i].equals(gift))continue;
            if(i>=76&&i<88)return null;
            int tile=i>=162?i-18:i>=88?i-24:i>=70?LEGACY[i-70]:i>=64?i+74:i;
            int page=tile/16;
            if(sheets[page]==null)sheets[page]=BitmapFactory.decodeResource(res,PAGES[page]);
            return new KingGiftPicture(sheets[page],tile%16);
        }
        return null;
    }

    private KingGiftPicture(Bitmap sheet,int index){
        bitmap=sheet;
        int size=bitmap.getWidth()/4;
        int x=index%4*size,y=index/4*size;
        tile.set(x,y,x+size,y+size);
    }

    void draw(Canvas canvas,float x,float y,float diameter,float opacity){
        float r=diameter/2;
        bounds.set(x-r,y-r,x+r,y+r);
        paint.setAlpha(Math.round(opacity*255));
        canvas.drawBitmap(bitmap,tile,bounds,paint);
    }
}
