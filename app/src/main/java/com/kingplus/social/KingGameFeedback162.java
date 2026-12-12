package com.kingplus.social;
import android.content.Context;
import android.widget.Button;
/** Retains Android's native click audio preference; a short press animation for game controls. */
final class KingGameFeedback162 extends Button {
    KingGameFeedback162(Context context){super(context);}
    @Override public boolean performClick(){
        if(!isEnabled())return false;
        animate().cancel();setScaleX(.96f);setScaleY(.96f);
        animate().scaleX(1f).scaleY(1f).setDuration(130).start();
        return super.performClick();
    }
    @Override protected void onDetachedFromWindow(){animate().cancel();setScaleX(1f);setScaleY(1f);super.onDetachedFromWindow();}
}
