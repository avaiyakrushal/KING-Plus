package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

/** Lightweight animated frame and an indicator for a server-confirmed open mic. */
final class KingSeatFrameView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final boolean micOn;
    private final boolean customFrame;
    private final int color;
    private final float dp;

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

    @Override protected void onDraw(Canvas canvas) {
        float x = getWidth() * .5f, y = getHeight() * .5f;
        float radius = Math.min(x, y) - 2f * dp;
        if (radius <= 0) return;
        float phase = (SystemClock.uptimeMillis() % 2_400L) / 2_400f;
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
            for (int i=0; i<3; i++) {
                float r= radius - i * (2.6f * dp);
                float wave=(float)Math.sin((phase*6.28f + i*.9f)*2f)*.5f+.5f;
                paint.setAlpha(75+(int)(130*wave));
                canvas.drawArc(x-r, y-r, x+r, y+r, 22, 48, false, paint);
                canvas.drawArc(x-r, y-r, x+r, y+r, 110, 48, false, paint);
            }
        }
        if (isShown() && getWindowVisibility()==VISIBLE) postInvalidateDelayed(80);
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility==VISIBLE) invalidate();
    }
}
