package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.Arrays;
import java.util.List;

/** Unicode payloads also render as readable reactions on earlier KING Plus builds. */
final class PartyAffectionView extends View {
    private static final List<String> SYMBOLS=Arrays.asList("💐","🫶","💌","🥰","💝","😘");
    private static final String[] NAMES={"Bouquet","Heart hands","Love letter","Adoration","Heart box","Blown kiss"};
    private static final String[] SPARKS={"🌸","💗","💕","✨","💖","💋"};
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean animated;
    private final int index;
    private long started;

    static String[] tokens(){return SYMBOLS.toArray(new String[0]);}
    static boolean matches(String token){return SYMBOLS.contains(token);}

    PartyAffectionView(Context context,String token,boolean animated){
        super(context);
        this.animated=animated;
        index=SYMBOLS.indexOf(token);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setColor(android.graphics.Color.WHITE);
        setContentDescription(NAMES[index]);
    }

    @Override protected void onAttachedToWindow(){
        super.onAttachedToWindow();
        started=SystemClock.uptimeMillis();
    }

    @Override protected void onDraw(Canvas canvas){
        float side=Math.min(getWidth(),getHeight());
        float phase=animated?(SystemClock.uptimeMillis()-started)%1450/1450f:.42f;
        canvas.save();
        canvas.translate(getWidth()/2f,getHeight()/2f);
        float beat=(float)Math.sin(Math.PI*phase);
        paint.setAlpha(255);
        paint.setTextSize(side*(.46f+.11f*beat));
        canvas.drawText(SYMBOLS.get(index),0,-(paint.ascent()+paint.descent())/2,paint);
        paint.setTextSize(side*.17f);
        paint.setAlpha((int)(255*beat));
        for(int i=0;i<5;i++){
            double angle=i*2*Math.PI/5-Math.PI/2+phase*.35f;
            float radius=side*(.21f+.23f*phase);
            canvas.drawText(SPARKS[index],radius*(float)Math.cos(angle),
                radius*(float)Math.sin(angle),paint);
        }
        canvas.restore();
        if(animated&&isShown())postInvalidateDelayed(33);
    }
}
