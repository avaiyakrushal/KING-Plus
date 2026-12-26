package com.kingplus.social;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.widget.TextView;
import android.view.View;
import android.animation.ValueAnimator;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.*;

final class KingShop247 {
    static final String[] names="white yellow red cyan royal_blue rose emerald violet silver gold shine pulse mixed".split(" ");
    static final String[] labels={"White","Yellow","Red","Cyan","Royal Blue","Rose","Emerald","Violet","Silver","Gold","Golden shimmer","Red ↔ Yellow","Rainbow mix"};
    static final int[] ink={0xffffffff,0xffffed36,0xffff4545,0xff4dd0e1,0xff448aff,0xfff06292,0xff40c987,0xffb388ff,0xffd7dbe5,0xffffd54f,0xfffff1ac,0xffff5353,0xffff72cb};
    static final int[] prices={1000,1100,1200,1250,1300,1350,1400,1450,1500,1800,2200,2500,3000};
    static final String[] frames="luna lotus aurora phoenix orbit peacock solstice imperial".split(" ");
    static final String[] titles={"Luna Pearl","Rose Lotus","Ice Aurora","Phoenix Wings","Cosmic Orbit","Peacock Palace","Sun King","Imperial Ruby"};
    static final int[] amounts={100,150,200,250,300,350,400,500};
    static int number(String v){
        if(v==null||!v.matches("[0-9]{6}"))return 0;
        int n=Integer.parseInt(v);
        if(n<2)return 0;
        if(n<10)return 27000-n*1000;
        if(n<100)return 10000;
        if(n<1000)return 8000;
        if(v.matches("([0-9])\\1{5}"))return new int[]{0,15000,14000,13500,12000,14500,15500,20000,18000,16000}[n/100000];
        if("0123456789".contains(v)||"9876543210".contains(v))return 9000;
        if(v.matches(".*([0-9])\\1{4}.*"))return 7500;
        if(v.matches("([0-9]{2})\\1\\1"))return 6500;
        if(v.matches("([0-9]{3})\\1"))return 6000;
        if(v.matches(".*([0-9])\\1{3}.*"))return 5500;
        if(v.equals(new StringBuilder(v).reverse().toString()))return 5000;
        if(v.matches("([0-9])\\1([0-9])\\2([0-9])\\3"))return 4500;
        return v.matches(".*([0-9])\\1{2}.*")?3500:2500;
    }
    static String price(int n){return String.format(Locale.US,"₹%,d  ·  %,d 💎",n,n*10);}
    static void paint(TextView view,String key){
        int index=Arrays.asList(names).indexOf(key);
        Object old=view.getTag(R.id.king_anim247);
        if(old instanceof Motion){
            Motion m=(Motion)old;if(m.index==index)return;
            m.anim.cancel();view.removeOnAttachStateChangeListener(m);view.setTag(R.id.king_anim247,null);
        }
        view.getPaint().setShader(null);
        if(index<0)return;
        view.setShadowLayer(3,0,1,0xdd301933);view.setTextColor(ink[index]);
        if(index>=10)new Motion(view,index);
    }
    static final class Motion implements View.OnAttachStateChangeListener {
        final ValueAnimator anim=ValueAnimator.ofFloat(0,1);
        final int index;
        Motion(TextView v,int i){
            index=i;
            float w=Math.max(60,v.getTextSize()*5);
            int[] colors=i==12?new int[]{0xffff4566,0xffffd546,0xff4efccc,0xff42adff,0xffc884ff,0xffff4566}:
                new int[]{0xffd98b0e,0xffffdc62,Color.WHITE,0xffffdc62,0xffd98b0e};
            LinearGradient shader=new LinearGradient(0,0,w,0,colors,null,Shader.TileMode.REPEAT);
            Matrix matrix=new Matrix();
            if(i!=11)v.getPaint().setShader(shader);
            anim.setDuration(3200);anim.setRepeatCount(ValueAnimator.INFINITE);
            anim.setInterpolator(new android.view.animation.LinearInterpolator());
            anim.addUpdateListener(a->{
                if(!v.isShown())return;
                float f=a.getAnimatedFraction();
                if(i==11)v.setTextColor(Color.rgb(255,48+(int)(184*(1-Math.abs(f*2-1))),42));
                else{matrix.setTranslate(w*f,0);shader.setLocalMatrix(matrix);v.invalidate();}
            });
            v.setTag(R.id.king_anim247,this);v.addOnAttachStateChangeListener(this);
            if(v.isAttachedToWindow())onViewAttachedToWindow(v);
        }
        public void onViewAttachedToWindow(View v){if(ValueAnimator.areAnimatorsEnabled())anim.start();}
        public void onViewDetachedFromWindow(View v){anim.cancel();}
    }
    static void bind(View v,DocumentSnapshot g){
        if(v==null)return;
        if(v.getForeground() instanceof KingWelcomeGif294)return;
        if(g==null||!g.getId().equals(g.get("uid"))){if(v.getForeground() instanceof Ring)v.setForeground(null);return;}
        Object key=g.get("paidFrame"),owned=g.get("ownedFrames");
        int i=Arrays.asList(frames).indexOf(key);
        if(i<0||!(owned instanceof List)||!((List<?>)owned).contains(key)){if(v.getForeground() instanceof Ring)v.setForeground(null);return;}
        if(v.getForeground() instanceof Ring&&((Ring)v.getForeground()).i==i)return;
        v.setForeground(new Ring(i));
    }
    static final class Ring extends Drawable {
        final int i,tint,count;
        final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path leaf=new Path();
        final Runnable next=this::invalidateSelf;
        final Shader band;
        Ring(int k){
            i=k;tint=new int[]{0xff9fb8ff,0xffef468a,0xff43edff,0xffff542a,0xffa370ff,0xff00c6a5,0xffffb600,0xffcc123d}[i];
            count=new int[]{12,10,8,2,3,9,24,6}[i];
            band=new SweepGradient(0,0,new int[]{tint,Color.WHITE,tint,0xff381b4f,tint,0xffffeeb2,tint},null);
            leaf.moveTo(0,0);leaf.cubicTo(-10,-7,-4,-15,0,-20);leaf.cubicTo(4,-15,10,-7,0,0);
        }
        public void draw(Canvas c){
            Rect b=getBounds();float s=Math.min(b.width(),b.height())/200f;if(s<=0)return;
            c.save();c.translate(b.exactCenterX(),b.exactCenterY());c.scale(s,s);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(10);p.setShader(band);c.drawCircle(0,0,82,p);
            p.setShader(null);p.setColor(0xffffe497);p.setStrokeWidth(1.7f);c.drawCircle(0,0,76,p);
            float phase=android.os.SystemClock.uptimeMillis()%4800L/4800f*360;
            for(int j=0;j<count;j++){
                c.save();c.rotate(j*360f/count);p.setColor(tint);p.setStyle(Paint.Style.FILL);
                if(i==0){c.drawCircle(0,-86,7,p);p.setColor(Color.WHITE);c.drawCircle(-2,-88,3,p);}
                if(i==1||i==5||i==6){
                    c.translate(0,-77);c.scale(i==6?.5f:1.4f,i==6&&j%2==1?.6f:1);c.drawPath(leaf,p);
                    if(i!=6){p.setColor(i==1?0xffffd4e3:0xffffca49);c.drawCircle(0,-10,4,p);}
                    if(i==5){p.setColor(0xff133c90);c.drawCircle(0,-10,2.5f,p);}
                }
                if(i==2||i==7){
                    c.translate(0,-85);c.rotate(45);p.setColor(0xffffe794);c.drawRect(-9,-9,9,9,p);
                    p.setColor(tint);c.drawRect(-7,-7,7,7,p);p.setColor(Color.WHITE);c.drawRect(-5,-5,0,-3,p);
                }
                if(i==3){
                    c.rotate(90);
                    for(int a=0;a<6;a++){c.rotate(8);c.save();c.translate(0,-75);c.rotate(-35);
                        p.setColor(a%2==0?0xffffc626:tint);c.drawPath(leaf,p);c.restore();}
                }
                if(i==4){p.setStyle(Paint.Style.STROKE);c.rotate(phase*.25f);c.drawOval(-98,-79,98,79,p);
                    p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);c.drawCircle(93,20,4,p);}
                c.restore();
            }
            if(i==7){p.setColor(0xffffc74c);
                for(int j=-2;j<=2;j++){c.save();c.rotate(j*9);c.translate(0,-77);c.scale(1,1-.13f*Math.abs(j));c.drawPath(leaf,p);c.restore();}}
            c.rotate(phase);p.setColor(Color.WHITE);c.drawOval(-2,-93,2,-71,p);c.drawOval(-9,-84,9,-80,p);c.restore();
            if(isVisible()&&getCallback()!=null&&ValueAnimator.areAnimatorsEnabled()){unscheduleSelf(next);scheduleSelf(next,android.os.SystemClock.uptimeMillis()+50);}
        }
        public void setAlpha(int a){p.setAlpha(a);}
        public void setColorFilter(ColorFilter f){p.setColorFilter(f);}
        public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    }
}
