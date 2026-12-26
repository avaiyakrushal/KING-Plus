package com.kingplus.social;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

/** Locally rendered layers over the shared Midnight City artwork. */
final class KingCityPatterns {
    enum Pattern {
        FIREFLIES("Fireflies",0xfffbe88d), RAIN("Neon rain",0xff80ecff),
        PETALS("Sakura petals",0xffff9ac8), ORBITS("Orbital rings",0xffb6a4ff),
        METEORS("Shooting stars",0xffb5eaff), SNOW("Snow crystals",0xffe7f9ff),
        BUBBLES("Sky bubbles",0xff84ffdc), HEARTS("Rising hearts",0xffff86b5),
        CONFETTI("Confetti",0xffffd78e), RIPPLE("Water ripples",0xff85cfff),
        DIAMONDS("Floating diamonds",0xff90ffe9), COMETS("Golden comets",0xffffc667),
        LANTERNS("Sky lanterns",0xffffa673), MUSIC("Music notes",0xffe4a6ff),
        STARS("Twinkling stars",0xffffefbc), LEAVES("Autumn leaves",0xffffb581),
        AURORA("Aurora ribbons",0xff86ffcf), CONSTELLATIONS("Constellations",0xffc6ccff);
        final String label;
        final int color;
        Pattern(String label,int color){this.label=label;this.color=color;}
        String theme(){return "Midnight · "+label;}
    }
    static final Pattern[] ALL=Pattern.values();
    static final long PERIOD_MS=10000;
    static Pattern at(long millis){return ALL[(int)Math.floorMod(millis/PERIOD_MS,(long)ALL.length)];}
    static Pattern selected(String theme){
        for(Pattern pattern:ALL)if(pattern.theme().equals(theme))return pattern;
        return null;
    }
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path=new Path();
    private void line(Canvas c,float x,float y,float x2,float y2){c.drawLine(x,y,x2,y2,paint);}
    private void polygon(Canvas c,float x,float y,int points,float inner){
        path.rewind();
        for(int i=0;i<points*2;i++){
            double a=Math.PI*i/points-Math.PI/2;
            float r=i%2==0?1:inner;
            float px=x+r*(float)Math.cos(a),py=y+r*(float)Math.sin(a);
            if(i==0)path.moveTo(px,py);else path.lineTo(px,py);
        }
        path.close();c.drawPath(path,paint);
    }
    void draw(Canvas c,float w,float h,float time,Pattern mode,float opacity){
        int count=mode==Pattern.AURORA?5:mode==Pattern.CONSTELLATIONS?10:28;
        for(int i=0;i<count;i++){
            float seed=(i*.618034f+.17f)%1, speed=.024f+.018f*seed;
            float phase=(i*.371f+time*speed)%1;
            float x=(seed+.055f*(float)Math.sin(time*.56f+i))*w;
            float y=(1-phase)*h;
            if(mode==Pattern.RAIN||mode==Pattern.SNOW||mode==Pattern.LEAVES||mode==Pattern.PETALS)y=phase*h;
            if(mode==Pattern.COMETS||mode==Pattern.METEORS)x=((phase*.84f+seed)%1)*w;
            float size=(.009f+.009f*seed)*w;
            c.save();c.translate(x,y);c.scale(size,size);
            paint.setColor(mode.color);paint.setAlpha((int)(opacity*(82+100*Math.sin(Math.PI*phase))));
            paint.setStrokeWidth(.17f);paint.setStyle(Paint.Style.FILL);
            switch(mode){
                case FIREFLIES:c.drawCircle(0,0,.38f,paint);paint.setAlpha(paint.getAlpha()/4);c.drawCircle(0,0,1,paint);break;
                case RAIN:line(c,0,0,-.65f,3.8f);break;
                case PETALS:c.rotate(160*phase+i);c.drawOval(-.65f,-1,.65f,1,paint);break;
                case ORBITS:paint.setStyle(Paint.Style.STROKE);c.rotate(time*15+i);c.drawOval(-2,-.7f,2,.7f,paint);c.drawCircle(1.9f,0,.27f,paint);break;
                case METEORS:line(c,-4,-2.8f,0,0);polygon(c,0,0,4,.34f);break;
                case SNOW:for(int j=0;j<3;j++){line(c,0,-1,0,1);line(c,0,-.55f,.32f,-.78f);c.rotate(60);}break;
                case BUBBLES:paint.setStyle(Paint.Style.STROKE);c.drawCircle(0,0,1.25f,paint);c.drawArc(-.9f,-.9f,.9f,.9f,205,58,false,paint);break;
                case HEARTS:path.rewind();path.moveTo(0,1);path.cubicTo(-2,-.4f,-.8f,-1.8f,0,-.65f);path.cubicTo(.8f,-1.8f,2,-.4f,0,1);c.drawPath(path,paint);break;
                case CONFETTI:c.rotate(i*67+time*83);if(i%2==0)paint.setColor(0x99f19ed7);c.drawRect(-.35f,-1,.35f,1,paint);break;
                case RIPPLE:paint.setStyle(Paint.Style.STROKE);c.drawOval(-phase*4,-phase,phase*4,phase,paint);break;
                case DIAMONDS:c.rotate(45);paint.setStyle(Paint.Style.STROKE);c.drawRect(-.85f,-.85f,.85f,.85f,paint);line(c,-.85f,-.85f,.85f,.85f);break;
                case COMETS:for(int j=0;j<5;j++)c.drawCircle(-j*.82f,j*.32f,1-j*.17f,paint);break;
                case LANTERNS:c.drawRoundRect(-.75f,-1.1f,.75f,.7f,.4f,.4f,paint);line(c,0,.7f,0,1.55f);break;
                case MUSIC:c.drawOval(-.7f,0,.2f,.65f,paint);line(c,.14f,.3f,.14f,-1.25f);line(c,.14f,-1.25f,.85f,-.83f);break;
                case STARS:c.rotate(phase*90);polygon(c,0,0,5,.42f);break;
                case LEAVES:c.rotate(i*39+time*30);path.rewind();path.moveTo(0,-1.3f);path.quadTo(1.5f,0,0,1.3f);path.quadTo(-1.3f,0,0,-1.3f);c.drawPath(path,paint);break;
                case AURORA:paint.setAlpha((int)(52*opacity));paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);path.rewind();path.moveTo(-90,0);path.cubicTo(-35,-15,5,20,90,-8);c.drawPath(path,paint);break;
                case CONSTELLATIONS:line(c,0,0,3,-2);line(c,3,-2,6,1);c.drawCircle(0,0,.45f,paint);c.drawCircle(3,-2,.4f,paint);c.drawCircle(6,1,.5f,paint);break;
            }
            c.restore();
        }
    }
}
