package com.kingplus.social;

import android.content.Context;
import android.os.SystemClock;
import android.graphics.*;
import android.view.View;



/** Original KING Plus visuals for a preview or a confirmed room gift. */
public final class GiftBurstView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String icon,title,subtitle;
    private final KingGiftPicture picture;
    private final KingGifArt gifArt;

    private final int accent;
    private String rewardBanner;
    public void setRewardBanner(String name){rewardBanner=KingCosmetics.svipItem(name,"Banner")>0?name:null;}
    private final KingGiftMotion motion;
    private final boolean proposal;
    private final int index235;
    private final String family;
    private static final java.util.concurrent.atomic.AtomicInteger sequence=new java.util.concurrent.atomic.AtomicInteger();
    private final int route=sequence.getAndIncrement()&0x7fffffff;
    private final String scene227;
    private final int romance231;
    private void drawRomance231(Canvas c,float w,float h,float alpha){
        int id=romance231;
        float t=progress,u=Math.min(w,h),x=w*.5f,y=h*.39f;
        float caption=h*.80f;
        int sceneClip=c.save();
        c.clipRect(0,0,w,caption-u*.025f);
        float a=(float)(t*Math.PI*2),wave=(float)Math.sin(a),rise=1-Math.min(1,t*3);
        float size=u*.57f,turn=0,dx=0,dy=0;
        switch(id){
            case 0: // Velvet ring box
                dy=u*.23f*rise;size*=1-.50f*rise+.05f*Math.sin(a*3);
                star(c,x,y-u*.18f,u*.06f,alpha);break;
            case 1: // Rose petals open from the centre
                size*=.32f+.78f*Math.min(1,t*2);turn=wave*9;
                for(int j=0;j<22;j++){
                    float f=(j*.17f+t)%1;
                    p.setColor(tinted(j%2==0?0xfffa4074:0xffff9aac,alpha*(1-f)));
                    c.save();c.translate(x+u*f*.55f*(float)Math.sin(j*4.1+a),y+u*(f-.5f));
                    c.rotate(720*f);c.drawOval(-u*.012f,-u*.033f,u*.012f,u*.033f,p);c.restore();
                }break;
            case 2: // Swan ripples
            case 14: // Gondola crossing
                dx=u*(id==2?.13f*wave:t*1.28f-.64f);dy=.023f*u*(float)Math.sin(a*3);
                turn=wave*4;
                for(int j=0;j<6;j++){
                    float f=(t*2+j/6f)%1;
                    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.005f);
                    p.setColor(tinted(0xff94eeff,alpha*(1-f)));
                    c.drawOval(x+dx-u*f*.45f,y+u*.2f-u*f*.09f,x+dx+u*f*.45f,y+u*.2f+u*f*.09f,p);
                }p.setStyle(Paint.Style.FILL);break;
            case 3: // Heart lock, key arrives from the right
                turn=6*(float)Math.sin(a*7)*rise;
                companion231(c,92,x+u*(.16f+.67f*rise),y+u*.12f,u*.26f,alpha);
                size*=1+.12f*Math.sin(Math.max(0,t-.35f)*18);break;
            case 4:
                companion231(c,91,x-u*.18f,y,u*.37f,alpha);
                dx=u*(.10f+rise*.5f);turn=180*Math.min(1,Math.max(0,t-.32f)*3);size*=.68f;break;
            case 5: // wedding arch and bouquet
                size*=1.22f-.55f*rise;
                companion231(c,94,x,y+u*(.24f+.4f*rise),u*.25f,alpha);break;
            case 6: // Bouquet tossed in an arc
                dx=u*(t-.5f)*.84f;dy=u*(.18f-.35f*(float)Math.sin(a*.5));turn=wave*33;break;
            case 7: // Tiara settles into a halo
                dy=-u*.66f*rise;turn=-18*rise;size*=1.07f;break;
            case 8: // Pendulum
                turn=(float)Math.sin(a*2)*32*(1-t);dx=u*.34f*(float)Math.sin(Math.toRadians(turn));
                dy=-u*.08f*Math.abs(turn)/32;break;
            case 9: // Converging wedding bands
                for(int side:new int[]{-1,1}){
                    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(u*.013f);
                    p.setColor(tinted(side<0?0xffffdd76:0xfffff3ee,alpha));
                    c.drawCircle(x+side*u*(.12f+.51f*rise),y,u*.23f,p);
                }p.setStyle(Paint.Style.FILL);size*=1-rise;break;
            case 10: // Letter sweeps in and releases hearts
                dx=-u*rise*.7f;turn=-23*rise;dy=u*.10f*wave;
                for(int j=0;j<9;j++){
                    float f=(j*.21f+t*1.5f)%1;
                    centerText(c,"♥",x+u*.25f*(float)Math.sin(j+a),y-u*.46f*f,u*.09f,tinted(0xffff7a9a,alpha*(1-f)),true,u*.14f);
                }break;
            case 11: // Candlelight
                for(int j=-1;j<=1;j++)drawLight(c,x+u*.15f*j,y-u*.14f,u*(.23f+.04f*(float)Math.sin(12*a+j)),0xffff931c,alpha);
                size*=.72f+.33f*t;break;
            case 12:dx=u*.15f*wave;dy=u*(.45f-t*.88f);turn=wave*11;break;
            case 13:dx=u*(float)Math.pow(2*t-1,3)*.76f;dy=u*.015f*(float)Math.sin(10*a);break;
            case 15:dx=u*.22f*wave;dy=u*.13f*(float)Math.sin(a*2);turn=wave*14;break;
            default:turn=360*(1-rise);size*=1-.6f*rise;break;
        }
        float extent=size*.50f;
        dy=Math.max(extent-y,Math.min(dy,caption-u*.04f-y-extent));
        c.save();c.rotate(turn,x+dx,y+dy);
        if(gifArt==null||!gifArt.draw(c,x+dx,y+dy,size,(long)(t*duration),alpha)){
            if(picture!=null)picture.draw(c,x+dx,y+dy,size,alpha);
        }
        c.restore();
        c.restoreToCount(sceneClip);
    }
    private KingGifArt extra231;
    private void companion231(Canvas c,int id,float x,float y,float size,float alpha){
        if(extra231==null)extra231=KingGifArt.gift(getContext(),id);
        if(extra231!=null)extra231.draw(c,x,y,size,(long)(progress*duration),alpha);
    }

    private boolean preview;
    void startPreview(){preview=true;start(null,3600L);}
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

        this.icon=icon==null||icon.isEmpty()?"🎁":icon;
        this.title=title==null?"KING Gift":title;
        this.subtitle=subtitle==null?"":subtitle;
        this.accent=accent;
        picture=KingGiftPicture.find(getResources(),gift);
        int index=java.util.Arrays.asList(PartyActivity.giftNames).indexOf(gift);
        romance231=index>=88&&index<=103?index-88:index==2?16:-1;
        scene227=romance231>=0?"":KingFoley227.scene(gift==null?"":gift);
        gifArt=KingGifArt.gift(c,index);

        String group=index<88?"":PartyActivity.giftCategories[index];
        proposal="Proposal".equals(group);
        KingGiftMotion selected=group.isEmpty()?KingGiftMotion.forGift(gift,value):
            proposal||"Garden".equals(group)?KingGiftMotion.PETALS:
            "Fantasy".equals(group)||"Animals".equals(group)?KingGiftMotion.FLIGHT:KingGiftMotion.CELEBRATION;
        // Catalog gifts get the full animated stage, including low-price gifts.
        motion=index>=0&&selected==KingGiftMotion.QUICK?
            (gift.toLowerCase(java.util.Locale.ROOT).matches(".*(rose|love|heart|kiss|ring).*")?KingGiftMotion.PETALS:KingGiftMotion.CELEBRATION):selected;
        index235=index;family=KingFoley227.family(gift==null?"":gift);
        setClickable(false);
        setFocusable(false);
        setContentDescription("Animated gift: "+this.title);
    }
    public void start(Runnable endAction,long durationMs){
        completed=endAction;
        duration=proposal?4500L:motion==KingGiftMotion.QUICK?2200L:Math.max(2600L,Math.min(5500L,durationMs));
        if(romance231>=0)duration=5000;
        if(!scene227.isEmpty())duration=KingFoley227.millis(scene227);

        started=-1L;
        drewVisibleFrame=false;
        playing=true;
        invalidate();
    }

    @Override protected void onDetachedFromWindow(){
        playing=false;
        completed=null;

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
        if(preview)progress=((now-started)%duration)/(float)duration;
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
        if(preview)postInvalidateDelayed(50);else postInvalidateOnAnimation();
        float min=Math.min(w,h),cx=w*.5f,cy=h*.43f;
        float fadeIn=preview?1f:Math.min(1f,progress/.12f);
        float fadeOut=preview?1f:progress>.82f?Math.max(0,(1f-progress)/.18f):1f;
        float alpha=fadeIn*fadeOut;
        if(alpha<=.001f)return;
        drewVisibleFrame=true;
        if(rewardBanner!=null){float x=w*.08f,y=h*.10f,ww=w*.84f,hh=Math.max(32,min*.16f);int tint=KingCosmetics.rewardColor(rewardBanner);p.setStyle(Paint.Style.FILL);p.setShader(new android.graphics.LinearGradient(x,y,x+ww,y+hh,new int[]{tinted(0xff271b23,alpha),tinted(tint,alpha),tinted(0xff342020,alpha)},null,android.graphics.Shader.TileMode.CLAMP));c.drawRoundRect(x,y,x+ww,y+hh,hh*.25f,hh*.25f,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,min*.006f));p.setColor(tinted(0xffffdb82,alpha));c.drawRoundRect(x,y,x+ww,y+hh,hh*.25f,hh*.25f,p);p.setStyle(Paint.Style.FILL);centerText(c,"♛ "+rewardBanner+" • "+title,w*.5f,y+hh*.41f,hh*.27f,tinted(Color.WHITE,alpha),true,ww*.94f);centerText(c,subtitle,w*.5f,y+hh*.78f,hh*.22f,tinted(Color.WHITE,alpha),false,ww*.94f);}
        float t=progress,u=min;
        float lane=.36f+.075f*(route%5);
        float side=(route&1)==0?1:-1;
        float approach=(float)Math.pow(Math.max(0,1-t*3),2);
        float beat=(float)Math.sin(t*Math.PI*(2+index235%5));
        float drift=(float)Math.sin(t*Math.PI*(1.3+index235*.031)+index235*2.4);
        float x=w*(.5f+side*.55f*approach),y=h*lane+u*.048f*drift;
        float size=u*(.40f+.022f*(index235%7))*(1-.46f*approach);
        if(!preview&&t<.82f){
            float wave=(float)Math.sin(Math.PI*t/.82f);
            drawLight(c,x,y,size*.72f,KingTrim228.jewel(index235+1),alpha*.52f*wave);
            for(int k=0;k<12;k++){
                double orbit=k*Math.PI/6+side*t*3.5;
                float radius=size*(.33f+.26f*wave+.05f*(k%3));
                star(c,x+radius*(float)Math.cos(orbit),y+radius*(float)Math.sin(orbit),
                    u*(.006f+.009f*(k%3)),alpha*wave);
            }
        }
        float angle=0;
        if(romance231>=0){
            c.save();c.translate(side*w*.28f*approach,(lane-.48f)*h*.55f);
            drawRomance231(c,w,h,alpha);c.restore();return;
        }
        boolean road=family.equals("drive")||family.equals("bike");
        if(road){
            y=h*lane;size=u*(.48f+.02f*(index235%5));
            float roadY=y+size*.28f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(tinted(0xff202639,.85f*alpha));
            c.drawRect(0,roadY,w,roadY+u*.088f,p);
            p.setColor(tinted(0xffffdda0,alpha));
            c.drawRect(0,roadY,w,roadY+u*.005f,p);
            for(int j=-1;j<10;j++){
                float start=u*(j*.13f+side*(t*1.8f%.13f));
                c.drawRect(start,roadY+u*.05f,start+u*.075f,roadY+u*.057f,p);
            }
            x=w*(.5f+side*(.5f-t)*1.42f);
            y+=u*.004f*(float)Math.sin(t*80);
        }else if(index235==164){
            float f=Math.min(1,t/.52f);
            x=w*(.5f+side*(1-f)*.52f);
            y-=u*.34f*(float)Math.sin(f*Math.PI);
            if(f<1){picture.draw(c,x,y,u*.25f,alpha);}
            else{
                float spread=u*.24f*Math.min(1,(t-.52f)*10);
                p.setColor(tinted(0xfffff5d8,alpha));
                for(int i=0;i<13;i++){
                    float dx=(float)Math.cos(i*2.4)*spread,dy=(float)Math.sin(i*2.4)*spread;
                    c.drawCircle(x+dx,y+dy,spread*(.18f+i%3*.09f),p);
                }
                c.drawCircle(x,y,spread*.89f,p);
                p.setColor(tinted(0xffffa300,alpha));c.drawCircle(x,y,spread*.51f,p);
            }
            return;
        }else if(index235==166){
            // Walk in, bend to one knee, then present the ring.
            float walk=Math.min(1,t*2.6f),kneel=Math.max(0,Math.min(1,(t-.4f)*6));
            float gap=u*(.59f-.42f*walk),base=y+u*.18f;
            c.save();c.translate(w*.5f,base);c.scale(u/1000,u/1000);
            float d=gap*1000/u,k=80*kneel,stride=28*(float)Math.sin(31*t)*(1-walk);
            p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(34);
            p.setColor(tinted(0xff39284c,alpha));
            c.drawLine(-d,-145+k,-d-42-stride,0,p);
            c.drawLine(-d,-145+k,-d+55+stride,-93,p);
            c.drawLine(-d+55+stride,-93,-d+63+stride,0,p);
            p.setColor(tinted(0xff7758ac,alpha));p.setStrokeWidth(81);
            c.drawLine(-d,-160+k,-d+13,-254+k,p);
            Path dress=new Path();dress.moveTo(d,-298);dress.quadTo(d+30,-173,d+160,0);
            dress.quadTo(d,24,d-98,0);dress.close();
            p.setColor(tinted(0xffed709d,alpha));c.drawPath(dress,p);
            p.setColor(tinted(0xff511d3c,alpha));c.drawOval(d-37,-392,d+88,-211,p);
            p.setColor(tinted(0xffffcd99,alpha));c.drawCircle(-d+15,-326+k,51,p);c.drawCircle(d-17,-328,50,p);
            p.setStrokeWidth(24);c.drawLine(-d+20,-235+k,-d+65+81*kneel,-161-30*kneel,p);
            c.drawLine(d,-240,d-50-86*kneel,-180,p);
            p.setColor(tinted(0xff302038,alpha));c.drawArc(-d-42,-390+k,-d+67,-283+k,155,189,true,p);
            c.drawCircle(-d+43,-326+k,5,p);c.drawCircle(d-48,-328,5,p);
            if(kneel>0){companion231(c,2,0,-242,127*kneel,alpha);centerText(c,"♥",0,-360-110*t,90*kneel,tinted(0xffff699c,alpha),true,110);}
            c.restore();p.setStrokeCap(Paint.Cap.BUTT);return;
        }else switch(family){
            case "flight":case "air":case "wing":
                x=w*(.5f+side*(.5f-t)*1.26f);
                y+=u*(.13f*beat-.31f*t);angle=beat*12;break;
            case "water":x+=side*w*.16f*beat;y+=u*.033f*beat;angle=beat*6;break;
            case "rustle":y+=u*.35f*approach;size*=.55f+.54f*Math.min(1,t*2);angle=beat*8;break;
            case "pulse":case "kiss":y-=u*.35f*t;size*=1+.14f*Math.sin(t*26);break;
            case "call":y-=u*.14f*Math.abs(beat);angle=side*beat*14;break;
            case "beat":case "chord":angle=beat*16;size*=1+.09f*Math.sin(t*38);break;
            case "brass":y-=h*.4f*approach;angle=beat*4;break;
            default:x+=side*u*.11f*beat;y+=u*.14f*(float)Math.cos(t*7+index235);angle=beat*10;
        }
        if(!road&&!Float.isNaN(seatX)&&!Float.isNaN(seatY)){
            float land=Math.max(0,(t-.73f)/.27f);
            x+=(seatX-x)*land;y+=(seatY-y)*land;size*=1-.76f*land;
        }
        c.save();c.rotate(angle,x,y);
        if(road&&side<0)c.scale(-1,1,x,y);
        if(road&&picture!=null)picture.draw(c,x,y,size,alpha);
        else if(gifArt==null||!gifArt.draw(c,x,y,size,(long)(progress*duration),alpha)){
            if(picture!=null)picture.draw(c,x,y,size,alpha);
            else centerText(c,icon,x,y,size*.6f,tinted(Color.WHITE,alpha),true,size);
        }
        c.restore();
    }
}
