package com.kingplus.social;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.LruCache;

/** Split the actual avatar art into two caps. The central text lane grows independently. */
final class KingFrameChat351 extends Drawable {
    private static final LruCache<Integer,Bitmap> CAPS=new LruCache<>(20);
    private static final Rect LEFT=new Rect(0,0,64,128), RIGHT=new Rect(64,0,128,128);
    final int index;
    private final Bitmap art;
    private final float d;
    private final int gem;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final RectF edge=new RectF(),cap=new RectF();
    private final Path path=new Path(),trail=new Path();
    private final PathMeasure measure=new PathMeasure();
    private final float[] xy=new float[2];
    private final Runnable tick=this::invalidateSelf;
    private Shader fill,rim;
    private int alpha=255;

    KingFrameChat351(Context c,int index){
        this.index=index;
        d=c.getResources().getDisplayMetrics().density;
        int tier=(index>30?index-30:index);
        int odd=(tier-1)/2*2+1;
        int rank=index>30?100+odd:odd;
        Bitmap b=CAPS.get(rank);
        if(b==null){
            b=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888);
            KingWelcomeGif294 frame=new KingWelcomeGif294(c,rank);
            frame.setBounds(0,0,128,128);
            frame.draw(new Canvas(b));
            CAPS.put(rank,b);
        }
        art=b;
        int color=KingCosmetics.rewardColor((index>30?"SVIP Royal ":"VIP Royal ")+odd);
        float[] hsv=new float[3];
        float best=0;
        for(int y=0;y<128;y+=4)for(int x=0;x<128;x+=4){
            int pixel=b.getPixel(x,y);
            if(Color.alpha(pixel)<170)continue;
            Color.colorToHSV(pixel,hsv);
            float score=hsv[1]*hsv[2];
            if(score>best){color=pixel;best=score;}
        }
        Color.colorToHSV(color,hsv);
        hsv[0]=(hsv[0]+(index%2==0?36:0)+index*.63f)%360;
        hsv[1]=index%2==0?.52f:.76f;
        hsv[2]=1;
        gem=Color.HSVToColor(hsv);
    }
    @Override protected void onBoundsChange(Rect r){
        edge.set(r);edge.inset(5*d,5*d);
        path.reset();
        float radius=Math.min(edge.height()/2,(index%2==0?11:22)*d);
        path.addRoundRect(edge,radius,radius,Path.Direction.CW);
        measure.setPath(path,false);
        int tint=0xff000000|((gem&0xfcfcfc)>>2);
        fill=new LinearGradient(0,edge.top,0,edge.bottom,new int[]{tint,0xf2141026,0xf51c152f,tint},null,Shader.TileMode.CLAMP);
        rim=new LinearGradient(edge.left,0,edge.right,0,new int[]{gem,0xfffff6d7,gem,0xffffffff,gem},null,Shader.TileMode.CLAMP);
    }
    @Override public void draw(Canvas c){
        drawAt(c,SystemClock.uptimeMillis());
        if(isVisible()&&getCallback()!=null&&android.animation.ValueAnimator.areAnimatorsEnabled()){
            unscheduleSelf(tick);scheduleSelf(tick,SystemClock.uptimeMillis()+50);
        }
    }
    void drawAt(Canvas c,long time){
        if(edge.isEmpty())return;
        p.setStyle(Paint.Style.FILL);p.setShader(fill);p.setAlpha(alpha);c.drawPath(path,p);
        p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setColor(gem);
        p.setStrokeWidth(6*d);p.setAlpha(alpha/5);c.drawPath(path,p);
        p.setShader(rim);p.setAlpha(alpha);p.setStrokeWidth(1.5f*d);c.drawPath(path,p);
        p.setShader(null);
        float h=Math.min(56*d,getBounds().height()),w=Math.min(h*.45f,getBounds().width()*.23f);
        cap.set(getBounds().left,edge.centerY()-h/2,getBounds().left+w,edge.centerY()+h/2);
        c.drawBitmap(art,LEFT,cap,p);
        cap.offset(getBounds().width()-w,0);c.drawBitmap(art,RIGHT,cap,p);
        float len=measure.getLength();
        int period=2600+index*22;
        float phase=(time%period)/(float)period;
        if(index%2==0)phase=1-phase;
        for(int i=0;i<2;i++){
            float end=(phase+i*.5f)%1*len;
            if(!measure.getPosTan(end,xy,null))continue;
            trail.rewind();
            float from=end-len*.09f;
            if(from<0)measure.getSegment(len+from,len,trail,true);
            measure.getSegment(Math.max(0,from),end,trail,true);
            p.setColor(Color.WHITE);p.setAlpha(alpha);p.setStrokeWidth(d);c.drawPath(trail,p);
            float x=xy[0],y=xy[1];
            p.setColor(gem);p.setAlpha(alpha/2);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,3*d,p);
            p.setColor(Color.WHITE);p.setAlpha(alpha);p.setStyle(Paint.Style.STROKE);
            c.drawLine(x-4*d,y,x+4*d,y,p);c.drawLine(x,y-4*d,x,y+4*d,p);
        }
    }
    @Override public boolean setVisible(boolean visible,boolean restart){
        if(!visible)unscheduleSelf(tick);
        return super.setVisible(visible,restart);
    }
    @Override public void setAlpha(int value){alpha=value;invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
