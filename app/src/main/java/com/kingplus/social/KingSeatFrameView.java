package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

/** Animated avatar border, open microphone marker and measured voice level. */
final class KingSeatFrameView extends View {
    private static final long VOICE_LEVEL_TIMEOUT_MS=480;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean micOn;
    private final boolean customFrame;
    private final int color;
    private int rank228;
    void setRank228(int rank){rank228=rank;}
    private final float dp;
    private float voiceLevel;
    private int waveColor;
    private int waveTier;
    void setWaveStyle(String name){waveTier=KingCosmetics.svipItem(name,"Wave");waveColor=waveTier>0?KingCosmetics.rewardColor(name):0;invalidate();}
    private long voiceLevelAt;

    KingSeatFrameView(Context context, boolean micOn, boolean customFrame, int color) {
        super(context);
        this.micOn = micOn;
        this.customFrame = customFrame;
        this.color = color;
        dp = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setClickable(false);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    void setVoiceLevel(float level) {
        if (!micOn) return;
        voiceLevel=Float.isFinite(level)&&level>=0.008f?Math.min(1f,level):0f;
        voiceLevelAt=SystemClock.uptimeMillis();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        float x = getWidth() * .5f, y = getHeight() * .5f;
        float radius = Math.min(x, y) - 2f * dp;
        if (radius <= 0) return;
        long now=SystemClock.uptimeMillis();
        float phase=(now%2_400L)/2_400f;
        if(rank228>0){
            paint.setStyle(Paint.Style.FILL);
            int facets=4+rank228%9;
            canvas.save();canvas.rotate(phase*360,x,y);
            for(int j=0;j<facets;j++){
                canvas.rotate(360f/facets,x,y);
                paint.setColor(j%2==0?color:0xffffebad);
                canvas.drawCircle(x,y-radius,dp*(1.2f+rank228%3*.38f),paint);
            }
            canvas.restore();paint.setStyle(Paint.Style.STROKE);
        }
        paint.setColor(color);
        paint.setStrokeWidth(1.6f * dp);
        if (customFrame) {
            paint.setAlpha(175);
            canvas.drawArc(x-radius, y-radius, x+radius, y+radius, 360*phase, 62, false, paint);
            paint.setAlpha(100);
            canvas.drawArc(x-radius, y-radius, x+radius, y+radius, 360*phase+145, 32, false, paint);
        }
        if (micOn) {
            paint.setColor(0xff8bffcb);
            paint.setStyle(Paint.Style.FILL);
            paint.setAlpha(255);
            canvas.drawCircle(x+radius*.70f,y+radius*.70f,2f*dp,paint);
            paint.setStyle(Paint.Style.STROKE);
        }
        long voiceRemaining=VOICE_LEVEL_TIMEOUT_MS-(now-voiceLevelAt);
        if (micOn && voiceLevel>0 && voiceRemaining>0) {
            float strength=(float)Math.sqrt(voiceLevel);
            if(waveTier>0){paint.setColor(waveColor);paint.setStrokeWidth(dp*(1.3f+waveTier*.11f));}
            for (int i=0; i<(waveTier>0?4:3); i++) {
                float r=radius-i*2.6f*dp;
                if(r<=0)break;
                paint.setAlpha((int)(82+173*strength));
                float arc=30+80*strength;
                canvas.drawArc(x-r,y-r,x+r,y+r,-arc*.5f,arc,false,paint);
                canvas.drawArc(x-r,y-r,x+r,y+r,180-arc*.5f,arc,false,paint);
            }
        }
        if (isShown() && getWindowVisibility()==VISIBLE) {
            if(customFrame)postInvalidateDelayed(80);
            else if(micOn&&voiceLevel>0&&voiceRemaining>0)postInvalidateDelayed(voiceRemaining);
        }
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility==VISIBLE) invalidate();
    }
}
