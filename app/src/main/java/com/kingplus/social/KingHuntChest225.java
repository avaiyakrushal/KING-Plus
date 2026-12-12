package com.kingplus.social;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** A gold-bound chest drawn at the tile's actual density. */
final class KingHuntChest225 extends Drawable {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int tint;
    KingHuntChest225(int size,int tint){this.tint=tint;setBounds(0,0,size,size);}
    private void box(Canvas c,float x,float y,float w,float h,float r,int color){
        p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,r,r,p);
    }
    public void draw(Canvas c){
        c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/64f,getBounds().height()/64f);
        box(c,5,48,54,10,5,0x60040718);
        box(c,6,11,52,44,8,0xff8b4321);
        box(c,8,12,48,39,6,tint);
        box(c,6,10,52,22,7,0xffffbd43);
        box(c,9,13,46,16,5,tint);
        box(c,12,14,40,4,2,0x60ffffff);
        for(int x:new int[]{13,45}){box(c,x,10,6,42,2,0xffffc451);box(c,x,11,2,38,1,0xfffff3b7);}
        box(c,5,29,54,6,2,0xff9c5121);box(c,5,28,54,4,2,0xffffdc7a);
        box(c,25,26,14,15,4,0xff934725);box(c,26,25,12,13,3,0xffffdc72);
        box(c,30,28,4,7,2,0xff321b3f);
        box(c,20,49,24,3,1,0xffffc451);c.restore();
    }
    public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    public void setAlpha(int alpha){p.setAlpha(alpha);}
    public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);}
}
