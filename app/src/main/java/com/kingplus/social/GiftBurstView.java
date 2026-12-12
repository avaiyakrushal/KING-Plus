package com.kingplus.social;

import android.content.Context;
import android.os.SystemClock;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import java.util.Random;

/** Original KING Plus visuals for a preview or a confirmed room gift. */
public final class GiftBurstView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String icon,title,subtitle;
    private final KingGiftPicture picture;
    private final KingGifArt gifArt;
    private final boolean glyphOverlay;
    private final int accent;
    private final KingGiftMotion motion;
    private final boolean proposal;
    private Bitmap film227;
    private final String scene227;
    private final Rect source230=new Rect();
    private final Paint filmPaint230=new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path clip230=new Path();
    private final RectF box230=new RectF();
    private int load230;
    private static final java.util.concurrent.ExecutorService loader230=
        java.util.concurrent.Executors.newSingleThreadExecutor();
    private void prepareFilm230(){
        if(scene227.isEmpty()||film227!=null)return;
        final int token=++load230;
        android.content.res.AssetManager assets=getContext().getApplicationContext().getAssets();
        String path="royal227/"+scene227+".webp";
        java.lang.ref.WeakReference<GiftBurstView> owner=new java.lang.ref.WeakReference<>(this);
        loader230.execute(()->{
            if(owner.get()==null)return;
            try(java.io.InputStream input=assets.open(path)){
                BitmapFactory.Options opts=new BitmapFactory.Options();
                opts.inPreferredConfig=Bitmap.Config.RGB_565;
                Bitmap sheet=BitmapFactory.decodeStream(input,null,opts);
                if(sheet==null||sheet.getWidth()!=3520||sheet.getHeight()!=1584)return;
                new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{
                    GiftBurstView view=owner.get();
                    if(view==null||view.load230!=token||!view.playing){sheet.recycle();return;}
                    view.film227=sheet;view.invalidate();
                });
            }catch(java.io.IOException|RuntimeException|OutOfMemoryError ignored){
                // The smaller per-gift GIF remains available on memory-constrained devices.
            }
        });
    }
    private boolean preview;
    void startPreview(){preview=true;start(null,3600L);}
    private final Camera camera=new Camera();
    private final Matrix transform=new Matrix();
    private final float[] confettiX=new float[68],confettiY=new float[68],
        confettiSpeed=new float[68],confettiSize=new float[68];
    private float seatX=Float.NaN,seatY=Float.NaN;

    void setSeatDestination(float x,float y){
        seatX=x;
        seatY=y;
    }

    private long duration;
    private long started=-1L;
    private float progress;
    private Runnable completed;
    private boolean playing;
    private boolean drewVisibleFrame;

    public GiftBurstView(Context c,String gift,String icon,String title,String subtitle,int accent,long value){
        super(c);
        scene227=KingFoley227.scene(gift==null?"":gift);
        this.icon=icon==null||icon.isEmpty()?"🎁":icon;
        this.title=title==null?"KING Gift":title;
        this.subtitle=subtitle==null?"":subtitle;
        this.accent=accent;
        picture=KingGiftPicture.find(getResources(),gift);
        int index=java.util.Arrays.asList(PartyActivity.giftNames).indexOf(gift);
        gifArt=KingGifArt.gift(c,index);
        glyphOverlay=index>=76 && index<88;
        String group=index<88?"":PartyActivity.giftCategories[index];
        proposal="Proposal".equals(group);
        KingGiftMotion selected=group.isEmpty()?KingGiftMotion.forGift(gift,value):
            proposal||"Garden".equals(group)?KingGiftMotion.PETALS:
            "Fantasy".equals(group)||"Animals".equals(group)?KingGiftMotion.FLIGHT:KingGiftMotion.CELEBRATION;
        // Catalog gifts get the full animated stage, including low-price gifts.
        motion=index>=0&&selected==KingGiftMotion.QUICK?
            (gift.toLowerCase(java.util.Locale.ROOT).matches(".*(rose|love|heart|kiss|ring).*")?KingGiftMotion.PETALS:KingGiftMotion.CELEBRATION):selected;
        Random r=new Random((this.title+this.icon).hashCode());
        for(int i=0;i<68;i++){
            confettiX[i]=r.nextFloat()*2-1;
            confettiY[i]=r.nextFloat()*2-1;
            confettiSpeed[i]=.55f+r.nextFloat()*1.15f;
            confettiSize[i]=.6f+r.nextFloat()*1.5f;
        }
        setClickable(false);
        setFocusable(false);
        setContentDescription("Animated gift: "+this.title);
    }
    public void start(Runnable endAction,long durationMs){
        completed=endAction;
        duration=proposal?4500L:motion==KingGiftMotion.QUICK?2200L:Math.max(2600L,Math.min(5500L,durationMs));
        if(!scene227.isEmpty())duration=KingFoley227.millis(scene227);
        prepareFilm230();
        started=-1L;
        drewVisibleFrame=false;
        playing=true;
        invalidate();
    }

    @Override protected void onDetachedFromWindow(){
        playing=false;
        completed=null;
        load230++;film227=null;
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility){
        super.onWindowVisibilityChanged(visibility);
        if(visibility==VISIBLE&&playing)invalidate();
    }

    private static int tinted(int color,float alpha){
        return (color&0x00ffffff)|((int)(255*Math.max(0,Math.min(1,alpha)))<<24);
    }
    private void drawLight(Canvas c,float x,float y,float radius,int color,float alpha){
        if(radius<=1)return;
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(x,y,radius,
            new int[]{tinted(Color.WHITE,alpha*.75f),tinted(color,alpha*.34f),0},
            new float[]{0f,.38f,1f},Shader.TileMode.CLAMP));
        c.drawCircle(x,y,radius,p);
        p.setShader(null);
    }
    private void star(Canvas c,float x,float y,float radius,float opacity){
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1.4f,radius*.13f));
        p.setColor(tinted(0xfffff6c7,opacity));
        c.drawLine(x-radius,y,x+radius,y,p);
        c.drawLine(x,y-radius,x,y+radius,p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(tinted(Color.WHITE,opacity));
        c.drawCircle(x,y,Math.max(1.2f,radius*.16f),p);
    }
    private void centerText(Canvas c,String text,float x,float y,float size,int col,boolean strong,float maxWidth){
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(strong?Typeface.create("sans-serif-black",Typeface.BOLD):Typeface.DEFAULT);
        p.setTextSize(size);
        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(col);
        p.setShadowLayer(2.5f,0,2f,0x88000000);
        String s=text;
        while(s.length()>8 && p.measureText(s)>maxWidth)s=s.substring(0,s.length()-2)+"…";
        c.drawText(s,x,y,p);
        p.clearShadowLayer();
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float w=getWidth(),h=getHeight();
        if(!playing||w<1||h<1||!isShown()||getWindowVisibility()!=VISIBLE)return;
        long now=SystemClock.uptimeMillis();
        if(started<0L)started=now;
        progress=Math.min(1f,(now-started)/(float)duration);
        if(preview)progress=Math.min(film227==null?.78f:.995f,progress);
        if(progress>=1f&&!drewVisibleFrame){
            // A missed frame must not acknowledge a Gift the member never saw.
            started=now;
            progress=0f;
        }
        if(progress>=1f){
            playing=false;
            final Runnable done=completed;
            completed=null;
            if(done!=null)post(()->{if(isAttachedToWindow())done.run();});
            return;
        }
        if(!preview||progress<(film227==null?.78f:.995f))postInvalidateOnAnimation();
        float min=Math.min(w,h),cx=w*.5f,cy=h*.43f;
        float fadeIn=Math.min(1f,progress/.12f);
        float fadeOut=preview?1f:progress>.82f?Math.max(0,(1f-progress)/.18f):1f;
        float alpha=fadeIn*fadeOut;
        if(alpha<=.001f)return;
        drewVisibleFrame=true;
        if(film227!=null&&c.getMaximumBitmapWidth()>=3520&&c.getMaximumBitmapHeight()>=1584){
            float fw=Math.min(w*.98f,h*1.22f),fh=fw*244/432,fy=(h-fh)*.42f;
            RectF box=box230;box.set(cx-fw/2,fy,cx+fw/2,fy+fh);
            Path frame=clip230;frame.rewind();
            frame.addRoundRect(box,min*.045f,min*.045f,android.graphics.Path.Direction.CW);
            int checkpoint=c.save();
            c.clipPath(frame);
            int count=(int)((duration*15+500)/1000);
            int index=Math.min(count-1,(int)(progress*count));
            int left=(index%10)*352,top=(index/10)*198;
            source230.set(left,top,left+352,top+198);
            filmPaint230.setAlpha((int)(255*alpha));
            c.drawBitmap(film227,source230,box,filmPaint230);
            if(gifArt!=null)gifArt.draw(c,box.left+fw*.09f,fy+fw*.09f,fw*.15f,(long)(progress*duration),alpha);
            c.restoreToCount(checkpoint);
            centerText(c,title,cx,box.bottom+min*.067f,min*.055f,tinted(0xffffdf90,alpha),true,w*.93f);
            centerText(c,subtitle,cx,box.bottom+min*.125f,min*.042f,tinted(Color.WHITE,alpha),false,w*.94f);
            return;
        }
        if(motion==KingGiftMotion.QUICK){
            drawQuickGift(c,w,h,alpha);
            return;
        }
        if(motion==KingGiftMotion.FLIGHT){
            cx=w*(.18f+.64f*Math.min(1f,progress/.72f));
            cy=h*(.57f-.23f*(float)Math.sin(Math.PI*Math.min(1f,progress/.72f)));
        }
        if(Float.isFinite(seatX)&&seatX>=0&&seatX<=w&&seatY>=0&&seatY<=h&&progress>.56f){
            float travel=Math.min(1f,(progress-.56f)/.24f);
            travel=travel*travel*(3f-2f*travel);
            cx+=(seatX-cx)*travel;
            cy+=(seatY-cy)*travel;
            min*=1f-.66f*travel;
        }
        p.setStyle(Paint.Style.FILL);
        // Dark cinema scrim: leaves the underlying Party visible.
        p.setColor(tinted(0xff08031a,alpha*.42f)); c.drawRect(0,0,w,h,p);
        drawLight(c,cx,cy,min*.66f,accent,alpha);
        drawLight(c,cx,cy-min*.11f,min*.4f,0xffffd67a,alpha*.8f);
        if(motion==KingGiftMotion.FLIGHT){
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            for(int i=0;i<3;i++){
                p.setColor(tinted(i==0?Color.WHITE:accent,alpha*(.65f-i*.2f)));
                p.setStrokeWidth(min*(.012f+i*.01f));
                Path trail=new Path();
                trail.moveTo(-min*.08f,h*.62f+i*min*.012f);
                trail.quadTo(cx*.54f,cy-h*.12f,cx,cy+i*min*.012f);
                c.drawPath(trail,p);
            }
            p.setStyle(Paint.Style.FILL);
        }

        // Rotating golden concentric halos and volumetric spotlight.
        float rr=min*.35f;
        for(int i=0;i<3;i++){
            p.setShader(null);
            p.setColor(tinted(i==0?accent:0xffffe69e,alpha*(.61f-i*.15f)));
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.5f,min*.008f*(3-i)));
            c.save();c.rotate((progress*230*(i%2==0?1:-1))+i*30,cx,cy);
            c.drawOval(cx-rr*(1f+i*.18f),cy-rr*.58f*(1f+i*.18f),
                       cx+rr*(1f+i*.18f),cy+rr*.58f*(1f+i*.18f),p);
            c.restore();
        }
        p.setStyle(Paint.Style.FILL);

        // Large jewel capsule shaded with radial gradients and a specular gloss.
        float pop=progress<.22f?(float)(.5+.65*progress/.22):1.15f-.15f*Math.min(1f,(progress-.22f)*4);
        float radius=min*.255f*pop;
        p.setShader(null);
        p.setColor(tinted(0xff050015,alpha*.62f));
        c.drawOval(cx-radius*.85f,cy+radius*.66f,cx+radius*.85f,cy+radius*.99f,p);
        p.setShader(new RadialGradient(cx-radius*.38f,cy-radius*.46f,
           radius*1.86f,
           new int[]{tinted(0xffffffff,alpha),tinted(0xffffe69e,alpha),
              tinted(accent,alpha),tinted(0xff170831,alpha)},
           new float[]{0f,.2f,.65f,1f},Shader.TileMode.CLAMP));
        c.drawCircle(cx,cy,radius,p);
        p.setShader(null);
        p.setColor(tinted(0xffffffff,alpha*.51f));
        c.drawOval(cx-radius*.58f,cy-radius*.79f,cx+radius*.08f,cy-radius*.43f,p);
        p.setColor(tinted(0xfff5d990,alpha*.95f));
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(min*.009f);
        c.drawCircle(cx,cy,radius,p);p.setStyle(Paint.Style.FILL);

        // Perspective rotation simulates depth without a heavy game engine.
        camera.save();camera.rotateY((float)Math.sin(progress*9)*17f);
        camera.rotateX((float)Math.sin(progress*6)*7f);
        camera.getMatrix(transform);camera.restore();
        transform.preTranslate(-cx,-cy);transform.postTranslate(cx,cy);
        c.save();c.concat(transform);
        p.setShader(null);p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT);
        p.setTextSize(radius*1.57f);
        p.setColor(tinted(Color.WHITE,alpha));
        p.setShadowLayer(radius*.13f,0,radius*.11f,0x99000000);
        if(gifArt==null || !gifArt.draw(c,cx,cy,radius*2.4f,(long)(progress*duration),alpha) || glyphOverlay){
            if(picture!=null)picture.draw(c,cx,cy,radius*2f,alpha);
            else c.drawText(icon,cx,cy+radius*.53f,p);
        }
        p.clearShadowLayer();c.restore();

        // Upward bursting glitter and moving confetti.
        for(int i=0;i<68;i++){
            float dist=min*(.12f+progress*.78f*confettiSpeed[i]);
            float x=cx+confettiX[i]*dist;
            float y=cy+confettiY[i]*dist-progress*h*.13f;
            float a=alpha*(1f-progress*.53f);
            float r=min*.0045f*confettiSize[i]*(1f-progress*.4f);
            p.setColor(tinted(i%4==0?Color.WHITE:i%4==1?accent:i%4==2?0xffffeb95:0xff82deff,a));
            if(motion==KingGiftMotion.PETALS){
                float drift=h*(progress*.75f+.1f);
                float px=w*.5f+confettiX[i]*w*.54f;
                float py=(confettiSize[i]*h*.58f+drift)%(h*1.1f)-h*.08f;
                p.setStyle(Paint.Style.FILL);
                p.setColor(tinted(i%2==0?0xffff83b7:0xffffd5e1,a));
                c.save();
                c.rotate(progress*160f+i*43,px,py);
                c.drawOval(px-r*2.7f,py-r*6f,px+r*2.7f,py+r*6f,p);
                c.restore();
            }else if(i%6==0)star(c,x,y,r*2.8f,a);
            else c.drawCircle(x,y,r,p);
        }

        if(proposal){
            float unit=Math.min(w,h);
            float reveal=Math.min(1f,progress*5);
            float gap=unit*(.48f-.15f*reveal);
            centerText(c,"🧎",w*.5f+gap,h*.62f,unit*.19f,tinted(Color.WHITE,alpha),false,unit*.24f);
            centerText(c,"🧍",w*.5f-gap,h*.62f,unit*.21f,tinted(Color.WHITE,alpha),false,unit*.24f);
            for(int side=-1;side<=1;side+=2){
                float rise=(progress*2)%1f;
                centerText(c,"♥",w*.5f+side*gap,h*.40f-rise*unit*.22f,unit*.08f,
                    tinted(0xffff96bf,alpha*(float)Math.sin(Math.PI*rise)),true,unit*.12f);
            }
            centerText(c,"Will you marry me?",w*.5f,h*.74f,unit*.084f,
                tinted(0xffffdc88,alpha*reveal),true,w*.91f);
        }
        float titleY=h*(proposal?.84f:.72f);
        centerText(c,title,w*.5f,titleY,
           Math.max(19f,w*.055f),tinted(Color.WHITE,alpha),true,w*.92f);
        centerText(c,subtitle,w*.5f,titleY+Math.min(w,h)*.071f,
           Math.max(13f,w*.038f),tinted(0xffffedb7,alpha),false,w*.91f);
    }

    private void drawQuickGift(Canvas canvas,float w,float h,float alpha){
        float density=getResources().getDisplayMetrics().density;
        float width=Math.min(w-24f*density,324f*density);
        if(width<=0f)return;
        float height=66f*density,left=(w-width)*.5f;
        float top=Math.min(h*.18f,110f*density);
        top-=28f*density*(1f-Math.min(1f,progress/.16f));
        p.setStyle(Paint.Style.FILL);
        p.setColor(tinted(0xff281a3b,alpha*.96f));
        canvas.drawRoundRect(left,top,left+width,top+height,16f*density,16f*density,p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(density);
        p.setColor(tinted(0xffffcb6b,alpha));
        canvas.drawRoundRect(left,top,left+width,top+height,16f*density,16f*density,p);
        float iconCenter=left+34f*density;
        drawLight(canvas,iconCenter,top+height*.5f,25f*density,accent,alpha);
        if(picture!=null)picture.draw(canvas,iconCenter,top+height*.5f,49*density,alpha);
        else centerText(canvas,icon,iconCenter,top+44f*density,31f*density,
            tinted(Color.WHITE,alpha),false,55f*density);
        if(Float.isFinite(seatX)&&seatX>=0&&seatX<=w&&seatY>=0&&seatY<=h){
            float travel=Math.min(1f,Math.max(0f,(progress-.12f)/.55f));
            float x=iconCenter+(seatX-iconCenter)*travel;
            float y=top+height/2+(seatY-top-height/2)*travel
                -48f*density*(float)Math.sin(Math.PI*travel);
            float glow=18f*density*(1f+travel);
            drawLight(canvas,x,y,glow,accent,alpha);
            if(picture!=null)picture.draw(canvas,x,y,52*density,alpha);
            else centerText(canvas,icon,x,y+10f*density,32f*density,tinted(Color.WHITE,alpha),false,60f*density);
        }
        float textLeft=left+69f*density;
        float textRight=left+width-14f*density;
        float textCenter=(textLeft+textRight)*.5f;
        centerText(canvas,title,textCenter,top+27f*density,15f*density,
            tinted(0xffffebc2,alpha),true,textRight-textLeft);
        centerText(canvas,subtitle,textCenter,top+48f*density,12f*density,
            tinted(0xfff6e8f3,alpha),false,textRight-textLeft);
    }
}
