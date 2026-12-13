package com.kingplus.social;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import java.util.Random;

/** KING Plus original animated premium theme backgrounds.
 * Native Canvas, no server writes, no borrowed Bolo Hi artwork.
 */
public final class KingRoomStageView extends View {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] stars=new float[144];
    private final float[] velocity=new float[48];
    private String theme;
    private static Bitmap cityArt;
    private final KingCityPatterns patterns=new KingCityPatterns();
    private KingCityPatterns.Pattern fixedPattern;
    private boolean preview;
    private boolean royalStage;
    void setRoyalStage(boolean value){royalStage=value;invalidate();}
    void setStillPreview(){preview=true;}
    private final RectF cityBounds=new RectF();
    private final Paint cityPaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private void drawCity(Canvas canvas,float w,float h,float time){
        if(cityArt==null)cityArt=BitmapFactory.decodeResource(getResources(),R.drawable.king_midnight_city);
        if(cityArt==null||cityArt.isRecycled()){
            p.setStyle(Paint.Style.FILL);p.setColor(0xff15152e);cSafeFill(canvas,w,h);return;
        }
        float scale=Math.max(w/cityArt.getWidth(),h/cityArt.getHeight())*1.055f;
        float width=cityArt.getWidth()*scale,height=cityArt.getHeight()*scale;
        float left=(w-width)*(.5f+.35f*(float)Math.sin(time*.078f));
        float top=(h-height)*(.5f+.29f*(float)Math.cos(time*.054f));
        cityBounds.set(left,top,left+width,top+height);
        canvas.drawBitmap(cityArt,null,cityBounds,cityPaint);
        long clock=preview?0L:System.currentTimeMillis();
        KingCityPatterns.Pattern pattern=fixedPattern!=null?fixedPattern:KingCityPatterns.at(clock);
        long phase=Math.floorMod(clock,KingCityPatterns.PERIOD_MS);
        float opacity=preview||fixedPattern!=null?1f:Math.min(1f,Math.min(phase,KingCityPatterns.PERIOD_MS-phase)/550f);
        patterns.draw(canvas,w,h,time,pattern,opacity);
        p.setAlpha(255);
    }
    private void cSafeFill(Canvas c,float w,float h){p.setShader(null);p.setAlpha(255);c.drawRect(0,0,w,h,p);}
    private KingCityPatterns.Pattern atmospherePattern(){
        switch(theme){
            case "KTV":return KingCityPatterns.Pattern.MUSIC;
            case "PK":return KingCityPatterns.Pattern.COMETS;
            case "Love":return KingCityPatterns.Pattern.HEARTS;
            case "Game":return KingCityPatterns.Pattern.ORBITS;
            case "Neon":return KingCityPatterns.Pattern.RAIN;
            case "Galaxy":return KingCityPatterns.Pattern.CONSTELLATIONS;
            case "Festival":return KingCityPatterns.Pattern.CONFETTI;
            case "Ice":return KingCityPatterns.Pattern.SNOW;
            case "Diamond":return KingCityPatterns.Pattern.DIAMONDS;
            case "Sakura":return KingCityPatterns.Pattern.PETALS;
            case "Ocean":return KingCityPatterns.Pattern.BUBBLES;
            case "Sunset":return KingCityPatterns.Pattern.LANTERNS;
            case "Aurora":return KingCityPatterns.Pattern.AURORA;
            default:return KingCityPatterns.Pattern.STARS;
        }
    }
    private KingRoomFrame frame=KingRoomFrame.NONE;
    private final Path frameGem=new Path();
    private final long started=android.os.SystemClock.uptimeMillis();
    public KingRoomStageView(Context c,String theme){
        super(c);this.theme=(theme==null||theme.isEmpty())?"Classic":theme;
        fixedPattern=KingCityPatterns.selected(this.theme);
        setClickable(false);setFocusable(false);
        Random r=new Random(2026991L);
        for(int i=0;i<48;i++){
            stars[i*3]=r.nextFloat();stars[i*3+1]=r.nextFloat();
            stars[i*3+2]=.45f+r.nextFloat()*1.2f;
            velocity[i]=.02f+r.nextFloat()*.04f;
        }
    }
    public void setTheme(String theme){
        String value=theme==null||theme.isEmpty()?"Classic":theme;
        if(value.equals(this.theme))return;
        this.theme=value;
        fixedPattern=KingCityPatterns.selected(value);
        invalidate();
    }
    void setFrame(KingRoomFrame frame){
        if(this.frame==frame)return;
        this.frame=frame;
        invalidate();
    }
    private void drawFrame(Canvas canvas,float w,float h,float t){
        if(frame==KingRoomFrame.NONE)return;
        float density=getResources().getDisplayMetrics().density;
        float inset=4*density;
        float r=17*density;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f*density);
        p.setColor(frame.edge);
        p.setAlpha(174);
        canvas.drawRoundRect(inset,inset,w-inset,h-inset,r,r,p);
        p.setStrokeWidth(density);
        p.setAlpha(87);
        canvas.drawRoundRect(inset*2,inset*2,w-inset*2,h-inset*2,r,r,p);
        p.setStyle(Paint.Style.FILL);
        float radius=4*density;
        for(int corner=0;corner<4;corner++){
            float x=(corner%2==0?inset+r:w-inset-r),y=corner<2?inset:h-inset;
            frameGem.rewind();
            frameGem.moveTo(x,y-radius);
            frameGem.lineTo(x+radius,y);
            frameGem.lineTo(x,y+radius);
            frameGem.lineTo(x-radius,y);
            frameGem.close();
            p.setColor(frame.highlight);
            p.setAlpha((int)(205+40*Math.sin(t*2+corner*.85f)));
            canvas.drawPath(frameGem,p);
        }
    }
    private int[] colors(){
        switch(theme){
            case "KTV":return new int[]{0xff061a41,0xff146ca6,0xff060c30,0xff66e7ff};
            case "PK":return new int[]{0xff3b071d,0xff772b6c,0xff0a2159,0xffff617e};
            case "Love":return new int[]{0xff310e29,0xffac3f79,0xff210d3f,0xffffa9cc};
            case "Game":return new int[]{0xff042a24,0xff118d73,0xff001d42,0xff79ffd0};
            case "Royal":return new int[]{0xff1a0b3c,0xff6540a8,0xff110d2c,0xffffdc84};
            case "Neon":return new int[]{0xff04172e,0xff167c85,0xff100d30,0xff48eeff};
            case "Galaxy":return new int[]{0xff06071f,0xff40216c,0xff120e42,0xffa7a0ff};
            case "Festival":return new int[]{0xff4d102c,0xffbc4d3e,0xff280a33,0xffffd978};
            case "Ice":return new int[]{0xff083254,0xff4ba4be,0xff12324a,0xffc7f5ff};
            case "Diamond":return new int[]{0xff051934,0xff166b97,0xff110d30,0xff9cf7ff};
            case "Sakura":return new int[]{0xff37103d,0xff9c4587,0xff3d1747,0xffffb2da};
            case "Ocean":return new int[]{0xff042846,0xff076c85,0xff05132a,0xff82fbe9};
            case "Sunset":return new int[]{0xff3e1648,0xffd05c6c,0xff271344,0xffffd58c};
            case "Aurora":return new int[]{0xff051b2d,0xff0e6b66,0xff152458,0xffaaffc9};
            default:return new int[]{0xff063b3c,0xff0a927e,0xff052939,0xffb0ffdd};
        }
    }
    private void light(Canvas c,float x,float y,float radius,int color,float strength){
        p.setStyle(Paint.Style.FILL);
        int a=(int)(Math.min(1,Math.max(0,strength))*255);
        p.setShader(new RadialGradient(x,y,Math.max(2,radius),
                new int[]{(a<<24)|(color&0xffffff),0},null,Shader.TileMode.CLAMP));
        c.drawCircle(x,y,radius,p);p.setShader(null);
    }
    private void ray(Canvas c,float xTop,float xBottom,float spread,float h,int color){
        Path path=new Path();
        path.moveTo(xTop,-30);
        path.lineTo(xBottom-spread,h*.85f);
        path.lineTo(xBottom+spread,h*.85f);
        path.close();
        p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);
    }
    private void facet(Canvas c,float cx,float cy,float r,int stroke){
        Path path=new Path();
        path.moveTo(cx,cy-r);
        path.lineTo(cx+r*.77f,cy-r*.39f);
        path.lineTo(cx+r*.57f,cy+r*.64f);
        path.lineTo(cx-r*.57f,cy+r*.64f);
        path.lineTo(cx-r*.77f,cy-r*.39f);
        path.close();
        p.setColor(0x1136eeff);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);
        p.setColor(stroke);p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2,r*.035f));
        c.drawPath(path,p);
        c.drawLine(cx,cy-r,cx,cy+r*.64f,p);
        c.drawLine(cx-r*.77f,cy-r*.39f,cx+r*.77f,cy-r*.39f,p);
        c.drawLine(cx-r*.77f,cy-r*.39f,cx,cy+r*.64f,p);
        c.drawLine(cx+r*.77f,cy-r*.39f,cx,cy+r*.64f,p);
        p.setStyle(Paint.Style.FILL);
    }
    @Override protected void onWindowVisibilityChanged(int visibility){
        super.onWindowVisibilityChanged(visibility);
        if(visibility==View.VISIBLE)invalidate();
    }
    @Override protected void onAttachedToWindow(){
        super.onAttachedToWindow();
        invalidate();
    }
    private void drawRoyalStage(Canvas c,float w,float h,float t){
        // KING Celestial Lounge: a quieter midnight sapphire stage, brass details,
        // subtle aurora motion and a dark chat region. No moving UI hit targets.
        p.setStyle(Paint.Style.FILL);p.setAlpha(255);
        p.setShader(new LinearGradient(0,0,0,h,new int[]{0xff130f2c,0xff272454,0xff123451,0xff0a1024},null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p);p.setShader(null);
        light(c,w*.50f,h*.21f,w*.62f,0xffbea4ff,.21f);
        light(c,w*.17f,h*.34f,w*.46f,0xff657ce8,.22f);
        light(c,w*.83f,h*.34f,w*.46f,0xff32c4be,.18f);
        // Layered ridge lines and suspended gold lights frame the numbered seats.
        for(int band=0;band<3;band++){
            Path ridge=new Path();ridge.moveTo(0,h*.51f);
            for(int i=0;i<=48;i++){
                float f=i/48f;
                float y=.375f+band*.038f+.035f*(float)Math.sin(f*7+band)+.01f*(float)Math.cos(f*25+band);
                ridge.lineTo(w*f,h*y);
            }
            ridge.lineTo(w,h*.53f);ridge.close();
            p.setColor(band==0?0x382f94af:band==1?0x62365292:0x88132241);c.drawPath(ridge,p);
        }
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.0026f));
        for(int i=0;i<2;i++){
            p.setColor(i==0?0x99ffd692:0x444acfef);
            c.drawArc(-w*.07f,h*.035f,w*1.07f,h*(.36f+i*.032f),198,144,false,p);
        }
        p.setStyle(Paint.Style.FILL);
        for(int i=0;i<11;i++){
            float f=(i+.5f)/11f,y=h*(.145f+.022f*(float)Math.sin(8*f+t*.5));
            p.setColor(0x66f8d693);c.drawLine(w*f,h*.09f,w*f,y,p);
            p.setColor(0xefffde9f);c.drawCircle(w*f,y,w*.004f,p);
        }
        c.save();
        c.rotate((float)Math.sin(t*.55f)*6,w*.5f,h*.12f);
        ray(c,w*.14f,w*.46f,w*.14f,h*.48f,0x1134e8d3);
        ray(c,w*.86f,w*.54f,w*.14f,h*.48f,0x11d8b879);c.restore();
        float floor=h*.49f;
        p.setColor(0xbb07121e);c.drawOval(w*.04f,floor-h*.07f,w*.96f,floor+h*.025f,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,w*.005f));
        p.setColor(0x99d6b577);c.drawOval(w*.06f,floor-h*.065f,w*.94f,floor+h*.02f,p);
        p.setColor(0x6635c9bd);c.drawOval(w*.13f,floor-h*.052f,w*.87f,floor+h*.012f,p);
        p.setStyle(Paint.Style.FILL);
        for(int i=0;i<30;i++){
            float x=stars[i*3]*w,y=(stars[i*3+1]+t*velocity[i])%1f*h*.48f;
            p.setColor(((int)(65+45*Math.sin(t*1.5+i))<<24)|0x00e6d4a8);
            c.drawCircle(x,y,Math.max(1f,w*.0025f+stars[i*3+2]),p);
        }
    }
    // Preserve a readable chat region and give Royal a distinct warm-gold stage.
    private void royalReadability(Canvas c,float w,float h,float t){
        boolean gold="Royal".equals(theme);
        p.setAlpha(255);p.setStyle(Paint.Style.FILL);
        if(gold){
            light(c,w*.5f,h*.19f,w*.55f,0xffffd38a,.24f);
            p.setColor(0x99e6b95d);p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f,w*.003f));
            c.drawRoundRect(w*.055f,h*.07f,w*.945f,h*.51f,w*.12f,w*.12f,p);
            p.setStyle(Paint.Style.FILL);
            float y=h*.095f;
            for(int i=0;i<5;i++){
                float x=w*(.38f+i*.06f),r=w*(i==2?.015f:.009f);
                frameGem.rewind();frameGem.moveTo(x,y-r);frameGem.lineTo(x+r,y);
                frameGem.lineTo(x,y+r);frameGem.lineTo(x-r,y);frameGem.close();
                p.setColor((i==2?0xfff6d58b:0xffb89050));
                c.drawPath(frameGem,p);
            }
        }
        // The stage effects remain animated, while message text stays on a
        // quiet, dark surface with no moving hit targets or touch interception.
        p.setShader(new LinearGradient(0,h*.48f,0,h,new int[]{0x00080e1b,0xd9080e1b,0xff080e1b},null,Shader.TileMode.CLAMP));
        c.drawRect(0,h*.48f,w,h,p);p.setShader(null);p.setAlpha(255);
    }
    private Bitmap lake;
    private int backdrop;
    private final RectF destination=new RectF();
    private final Paint lakePaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private boolean drawLake(Canvas c,float w,float h,float t){
        int id="Classic".equals(theme)?R.drawable.emerald231:"Royal".equals(theme)?R.drawable.lounge228_0:"Sakura".equals(theme)?R.drawable.lounge228_1:
            "Aurora".equals(theme)?R.drawable.lounge228_2:0;
        if(id==0)return false;
        if(id!=backdrop){
            backdrop=id;
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inSampleSize=preview?2:1;
            try{lake=BitmapFactory.decodeResource(getResources(),id,options);}
            catch(OutOfMemoryError ignored){lake=null;}
        }
        if(lake==null)return false;
        float scale=Math.max(w/lake.getWidth(),h/lake.getHeight())*1.04f;
        float bw=scale*lake.getWidth(),bh=scale*lake.getHeight();
        float x=(w-bw)*(.5f+.23f*(float)Math.sin(.16*t)),y=(h-bh)*.38f;
        if(id==R.drawable.emerald231){
            y=h*.15f;
            c.drawColor(0xff041b1a);
        }
        destination.set(x,y,x+bw,y+bh);
        c.drawBitmap(lake,null,destination,lakePaint);
        if(!preview)c.drawColor(0x50110621);
        boolean petal="Sakura".equals(theme);
        p.setStyle(Paint.Style.FILL);p.setShader(null);
        for(int i=0;i<40;i++){
            float f=(stars[3*i+1]+t*velocity[i])%1;
            float px=w*(stars[i*3]+.035f*(float)Math.sin(t+i)),py=h*(petal?f:1-f);
            float r=w*.003f*stars[i*3+2];
            p.setColor(petal?0xffffbdde:"Aurora".equals(theme)?0xff88ffec:0xffffde80);
            p.setAlpha((int)(118+95*Math.sin(t*2+i)));
            c.drawOval(px-r,py-r,px+r*(petal?2.5f:1),py+r,p);
            if(i%3==0)c.drawOval(px-r*5,h*(.51f+f*.31f),px+5*r,h*(.51f+f*.31f)+r*.45f,p);
        }
        p.setAlpha(255);
        return true;
    }

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float w=getWidth(),h=getHeight();
        if(w<=0||h<=0)return;
        float t=preview?0f:(android.os.SystemClock.uptimeMillis()-started)/1000f;
        if(royalStage&&drawLake(c,w,h,t)){
            if(!preview)royalReadability(c,w,h,t);
            drawFrame(c,w,h,t);
            if(!preview&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==View.VISIBLE)postInvalidateDelayed(55);
            return;
        }
        if(royalStage&&("Classic".equals(theme)||"Royal".equals(theme))){
            drawRoyalStage(c,w,h,t);
            patterns.draw(c,w,h,t,"Royal".equals(theme)?KingCityPatterns.Pattern.DIAMONDS:KingCityPatterns.Pattern.STARS,.55f);
            royalReadability(c,w,h,t);
            drawFrame(c,w,h,t);
            if(!preview&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==View.VISIBLE)postInvalidateDelayed(100);
            return;
        }
        if("Classic".equals(theme)||"Midnight Auto".equals(theme)||fixedPattern!=null){
            drawCity(c,w,h,t);
            drawFrame(c,w,h,t);
            if(!preview&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==View.VISIBLE)postInvalidateDelayed(50);
            return;
        }
        int[] cl=colors();
        p.setStyle(Paint.Style.FILL);
        p.setAlpha(255);
        p.setShader(new LinearGradient(0,0,w*.7f,h,
          new int[]{cl[0],cl[1],cl[2]},null,Shader.TileMode.CLAMP));
        c.drawRect(0,0,w,h,p);p.setShader(null);
        // High ceilings with moving light beams and depth fog.
        light(c,w*.5f,h*.24f,w*.72f,cl[1],.62f);
        light(c,w*.23f,h*.5f,w*.5f,cl[3],.13f);
        light(c,w*.81f,h*.69f,w*.46f,cl[3],.10f);
        c.save();
        c.rotate((float)Math.sin(t*.33f)*4,w*.5f,0);
        ray(c,w*.13f,w*.55f,w*.13f,h,0x15ffffff);
        ray(c,w*.88f,w*.45f,w*.13f,h,0x10ffffff);
        ray(c,w*.52f,w*.72f,w*.19f,h,0x08ffe5a0);
        c.restore();

        // Elegant layered stage floor with luminous elliptical gold border.
        p.setColor(0x7e01051c);
        c.drawOval(w*-.1f,h*.78f,w*1.1f,h*1.10f,p);
        p.setShader(new LinearGradient(0,h*.80f,0,h*.99f,
             new int[]{0x5bc4ebec,0x06221246,0x58000000},null,Shader.TileMode.CLAMP));
        c.drawOval(w*.06f,h*.81f,w*.94f,h*.99f,p);
        p.setShader(null);
        p.setColor(0x77ffdf92);p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2,w*.005f));
        c.drawOval(w*.15f,h*.82f,w*.85f,h*.965f,p);
        p.setStyle(Paint.Style.FILL);

        // Constellations / glitter, moving but lightweight.
        for(int i=0;i<48;i++){
            float x=stars[i*3]*w;
            float y=(stars[i*3+1]+t*velocity[i])%1f*h;
            float radius=Math.max(1.2f,stars[i*3+2]*w*.005f);
            float shimmer=.46f+.34f*(float)Math.sin(t*2.3f+i*.63f);
            int a=(int)(shimmer*170);
            p.setColor((a<<24)|(i%4==0?(cl[3]&0xffffff):0xffffff));
            c.drawCircle(x,y,radius,p);
            if(i%9==0){
                p.setStrokeWidth(1.2f);c.drawLine(x-radius*3,y,x+radius*3,y,p);
                c.drawLine(x,y-radius*3,x,y+radius*3,p);
            }
        }
        if("Diamond".equals(theme)||"Royal".equals(theme)){
            facet(c,w*.50f,h*.50f,w*.17f,0x77ffffff);
        }else if("Sakura".equals(theme)){
            for(int i=0;i<12;i++){
                float x=((i*.119f+t*.013f)%1f)*w, y=((i*.171f+t*.028f)%1f)*h;
                p.setColor(0x88ffbfd6);
                c.save();c.rotate(i*21+t*13,x,y);
                c.drawOval(x-8,y-4,x+8,y+4,p);c.restore();
            }
        }else if("Aurora".equals(theme)){
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*.085f);
            for(int i=0;i<3;i++){
                p.setColor(i==0?0x2241ffad:i==1?0x219ab4ff:0x20ffffc4);
                Path path=new Path();path.moveTo(0,h*(.3f+i*.13f));
                path.cubicTo(w*.3f,h*(.14f+i*.13f),w*.7f,h*(.5f+i*.07f),w,h*(.16f+i*.11f));
                c.drawPath(path,p);
            }
            p.setStyle(Paint.Style.FILL);
        }
        patterns.draw(c,w,h,t,atmospherePattern(),.72f);
        drawFrame(c,w,h,t);
        if(!preview&&isAttachedToWindow()&&isShown()&&getWindowVisibility()==View.VISIBLE)postInvalidateDelayed(110);
    }
}
