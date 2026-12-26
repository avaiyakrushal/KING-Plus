package com.kingplus.social;

import android.content.Context;
import android.graphics.*;
import java.io.InputStream;

/** Three pairs share one transparent sheet. Network reaction IDs stay 202–204. */
final class KingPair341 {
    private static Bitmap sheet;
    private static boolean tried;
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Rect src=new Rect();
    private final RectF dst=new RectF();
    private final Path heart=new Path();
    KingPair341(Context c){
        if(!tried){
            tried=true;
            try(InputStream stream=c.getAssets().open("pick341/duos.webp")){
                sheet=BitmapFactory.decodeStream(stream);
            }catch(java.io.IOException ex){android.util.Log.w("KingPair","Sticker sheet unavailable",ex);}
        }
        heart.moveTo(0,1);
        heart.cubicTo(-1.9f,-.22f,-.65f,-1.55f,0,-.67f);
        heart.cubicTo(.65f,-1.55f,1.9f,-.22f,0,1);
        heart.close();
    }
    boolean draw(Canvas c,int row,int w,int h,float t){
        if(sheet==null||row<0||row>2)return false;
        float side=Math.min(w,h),phase=t*(3.5f+row*.4f);
        float pulse=(1-(float)Math.cos(phase))*.5f;
        c.save();c.translate(w*.5f,h*.5f);c.scale(side,side);
        ink.setColor(Color.WHITE);
        int cell=sheet.getHeight()/3,half=sheet.getWidth()/2;
        for(int i=0;i<2;i++){
            int sign=i*2-1;
            float bob=.036f*(float)Math.sin(phase+sign*(row==1?1.5f:.4f));
            int x=half*i+Math.round(half*(i==0?.154f:.045f));
            int width=Math.round(half*.82f);
            src.set(x,cell*row,x+width,cell*(row+1)-(row==1?4:1));
            c.save();
            c.translate(sign*(.249f-.048f*pulse),.06f+bob);
            c.rotate(sign*(row==2?10:6)*(pulse-.6f));
            dst.set(-.28f,-.228f,.28f,.228f);
            c.drawBitmap(sheet,src,dst,ink);c.restore();
        }
        for(int k=0;k<3;k++){
            float f=(t*.78f+k*.33f)%1;
            float size=k==0?.096f+.024f*pulse:.052f*(1-f);
            c.save();c.translate(k==0?0:(k==1?-.15f:.15f),k==0?-.232f-.028f*pulse:-.20f-f*.22f);
            c.scale(size,size);
            ink.setColor(row==1?0xffed3cb5:row==2?0xffff5a33:0xfff12b56);
            c.drawPath(heart,ink);ink.setColor(0xffffebee);c.drawCircle(-.45f,-.51f,.17f,ink);c.restore();
        }
        c.restore();return true;
    }
}
