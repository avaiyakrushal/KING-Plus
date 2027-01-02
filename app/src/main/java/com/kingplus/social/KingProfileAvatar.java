package com.kingplus.social;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.icu.text.BreakIterator;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.Locale;

final class KingProfileAvatar extends FrameLayout {
    final TextView initial;
    final ImageView photo;
    private String frameKey;

    KingProfileAvatar(Context context,String name,float textSize){
        super(context);
        setBackgroundColor(0xff7855ad);
        setOutlineProvider(new ViewOutlineProvider(){
            @Override public void getOutline(View view,Outline outline){
                outline.setOval(0,0,view.getWidth(),view.getHeight());
            }
        });
        setClipToOutline(true);
        initial=new TextView(context);
        initial.setText(firstGrapheme(name));
        initial.setGravity(Gravity.CENTER);
        initial.setTextColor(Color.WHITE);
        initial.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        initial.setTextSize(textSize);
        addView(initial,new LayoutParams(-1,-1));
        photo=new ImageView(context);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        addView(photo,new LayoutParams(-1,-1));
    }

    /** Keep the avatar clipped, not its decorative GIF ring. */
    void setCosmeticFrame(String name){
        if(name==null)name="Minimal Frame";
        if(name.equals(frameKey)&&(!KingWelcomeGif294.isAvatarGif(name)||getForeground()!=null))return;
        frameKey=name;
        setForeground(null);
        setClipToOutline(false);
        setBackground(null);
        setLayerType(KingWelcomeGif294.isAvatarGif(name)?View.LAYER_TYPE_SOFTWARE:View.LAYER_TYPE_NONE,null);
        final boolean gif=KingWelcomeGif294.isAvatarGif(name);
        if(gif)setForeground(KingCosmetics.avatarFrame(getContext(),name,false));
        else setBackground(KingCosmetics.avatarFrame(getContext(),name,false));
        setForegroundGravity(Gravity.FILL);
        int d=Math.round(getResources().getDisplayMetrics().density*2);
        int inset=gif?Math.max(d,Math.round(getWidth()*.18f)):d;
        setPadding(inset,inset,inset,inset);
        KingCrop247.round(photo);
        android.graphics.drawable.GradientDrawable oval=new android.graphics.drawable.GradientDrawable();oval.setColor(0xff7855ad);oval.setShape(android.graphics.drawable.GradientDrawable.OVAL);initial.setBackground(oval);
    }

    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        if(KingWelcomeGif294.isAvatarGif(frameKey)){
            int inset=Math.round(Math.min(w,h)*.18f);
            setPadding(inset,inset,inset,inset);
        }
    }

    static String firstGrapheme(String name){
        String text=name==null?"":name.trim();
        if(text.isEmpty())return "K";
        BreakIterator letters=BreakIterator.getCharacterInstance(Locale.ROOT);
        letters.setText(text);
        return text.substring(0,letters.next()).toUpperCase(Locale.ROOT);
    }
}
