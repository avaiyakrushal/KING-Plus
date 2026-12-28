package com.kingplus.social;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Renders the shared result. Never draws a different winner on a guest device. */
final class KingPartyWheel362 extends View {
    static final String[] TASKS={"Name a favourite song","Tell a joke","Send a smile in chat","Say hello on the mic",
            "Share a fun fact","Give someone a compliment","Describe your dream trip","Give a party shoutout"};
    private static final String[] LABELS={"SONG","JOKE","SMILE","MIC","FACT","PRAISE","TRIP","CHEER"};
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval=new RectF();
    private final Path pointer=new Path();
    private float rotationDegrees;
    private ValueAnimator animator;
    KingPartyWheel362(Context c){super(c);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);}
    static int index(String result){return java.util.Arrays.asList(TASKS).indexOf(result);}
    static float stop(int index){return (360-45*index)%360;}
    void showResult(int slot,boolean animate,Runnable finished){
        cancelSpin();
        float end=stop(slot);
        if(!animate||!ValueAnimator.areAnimatorsEnabled()){
            rotationDegrees=end;invalidate();finished.run();return;
        }
        float start=rotationDegrees%360;
        animator=ValueAnimator.ofFloat(start,1080+end);
        animator.setDuration(3200);
        animator.setInterpolator(new DecelerateInterpolator(2f));
        animator.addUpdateListener(a->{rotationDegrees=(Float)a.getAnimatedValue();invalidate();});
        animator.addListener(new android.animation.AnimatorListenerAdapter(){
            @Override public void onAnimationEnd(android.animation.Animator a){
                if(a==animator){animator=null;finished.run();}
            }
        });
        animator.start();
    }
    boolean spinning(){return animator!=null;}
    void cancelSpin(){ValueAnimator a=animator;animator=null;if(a!=null)a.cancel();}
    @Override protected void onDetachedFromWindow(){cancelSpin();super.onDetachedFromWindow();}
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        float r=Math.min(getWidth(),getHeight())*.45f;
        c.save();c.translate(getWidth()/2f,getHeight()/2f);
        p.setColor(0xffedbb68);c.drawCircle(0,0,r*1.035f,p);
        oval.set(-r,-r,r,r);c.save();c.rotate(rotationDegrees);
        p.setTextSize(.112f*r);
        for(int i=0;i<8;i++){
            p.setColor(i%2==0?0xff125559:0xff272349);
            c.drawArc(oval,-112.5f,45,true,p);
            p.setColor(0xffffe2a7);c.drawText(LABELS[i],0,-.67f*r,p);
            c.drawCircle(0,-.91f*r,.019f*r,p);c.rotate(45);
        }
        c.restore();
        p.setColor(0xffffd184);c.drawCircle(0,0,.24f*r,p);
        p.setColor(0xff201937);c.drawCircle(0,0,.21f*r,p);p.setColor(0xffffde97);
        p.setTextSize(.105f*r);c.drawText("KING",0,.04f*r,p);
        pointer.reset();pointer.moveTo(-.105f*r,-1.085f*r);pointer.lineTo(.105f*r,-1.085f*r);
        pointer.lineTo(0,-.82f*r);pointer.close();c.drawPath(pointer,p);c.restore();
    }
}
