package com.kingplus.social;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.widget.TextView;
import java.util.Locale;

/** Monochrome, density-independent artwork for account actions. */
final class KingMeIcon349 extends Drawable {
    private final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path;
    private final int size;
    private static String art(String label){
        String n=label.toLowerCase(Locale.ROOT);
        if(n.equals("next352"))return "M9 6L15 12L9 18";
        if(n.contains("storage")||n.contains("cache"))return "M4 4H20V11H4ZM4 13H20V20H4ZM7 8H9M7 17H9";
        if(n.contains("language")||n.contains("region"))return "M3 12A9 9 0 1 0 21 12A9 9 0 1 0 3 12M3 12H21M12 3Q4 12 12 21Q20 12 12 3";
        if(n.contains("gallery")||n.contains("photo"))return "M3 4H21V20H3ZM3 17L10 10L15 15L18 12L21 15M16 8H17";
        if(n.contains("network")||n.contains("connection"))return "M3 9Q12 1 21 9M6 13Q12 7 18 13M9 16Q12 13 15 16M12 19V20";
        if(n.contains("keyboard"))return "M2 6H22V18H2ZM6 10H7M11 10H12M16 10H17M8 14H16";
        if(n.contains("chess")||n.contains("ludo")||n.contains("carrom"))return "M4 4H20V20H4ZM4 12H20M12 4V20M8 8H8.5M16 16H16.5";
        if(n.contains("search"))return "M3 10A7 7 0 1 1 17 10A7 7 0 1 1 3 10M15 15L21 21";
        if(n.contains("frame")||n.contains("style"))return "M4 8V4H8M16 4H20V8M20 16V20H16M8 20H4V16M7 12A5 5 0 1 0 17 12A5 5 0 1 0 7 12";
        if(n.contains("video"))return "M3 6H15V18H3ZM15 10L21 7V17L15 14Z";
        if(n.contains("microphone")||n.contains("voice")||n.contains("mic "))return "M9 5A3 3 0 0 1 15 5V11A3 3 0 0 1 9 11ZM5 11A7 7 0 0 0 19 11M12 18V22M9 22H15";
        if(n.contains("game"))return "M3 10Q4 5 8 6L12 7L16 6Q20 5 21 10L22 17Q21 21 17 17L15 15H9L7 17Q3 21 2 17ZM6 11H10M8 9V13M16 10H16.5M18 12H18.5";
        if(n.contains("account")||n.contains("sign"))return "M5 10H19V21H5ZM8 10V7A4 4 0 0 1 16 7V10M12 14V17";
        if(n.contains("wallet")||n.contains("coin")||n.contains("income"))return "M20 8V6H5C2 6 2 3 5 3H17V6M3 5V18Q3 21 6 21H20V16M21 10H16Q12 13 16 16H21Z";
        if(n.contains("diamond")||n.contains("recharge"))return "M2 9L7 4H17L22 9L12 21ZM2 9H22M8 9L12 4L16 9L12 21Z";
        if(n.contains("history")||n.contains("recent"))return "M3 10A9 9 0 1 1 4 17M3 5V10H8M12 7V13L16 15";
        if(n.contains("gift")||n.contains("reward"))return "M3 8H21V12H3ZM5 12V21H19V12M12 8V21M12 8C1 8 8 -4 12 8C16 -4 23 8 12 8";
        if(n.contains("vip")||n.contains("royal")||n.contains("owner"))return "M4 17L2 6L8 11L12 4L16 11L22 6L20 17ZM5 21H19";
        if(n.contains("level")||n.contains("data")||n.contains("ranking"))return "M3 20H21M5 16V12H8V16M11 16V4H14V16M17 16V8H20V16";
        if(n.contains("privacy")||n.contains("safety")||n.contains("security")||n.contains("block"))return "M12 2L21 6V11Q21 18 12 22Q3 18 3 11V6ZM8 12L11 15L16 9";
        if(n.contains("settings")||n.contains("control"))return "M3 6H8M12 6H21M3 12H14M18 12H21M3 18H6M10 18H21M8 4H12V8H8ZM14 10H18V14H14ZM6 16H10V20H6Z";
        if(n.contains("message")||n.contains("chat")||n.contains("feedback"))return "M6 4H18Q21 4 21 7V15Q21 18 18 18H10L4 22V18Q2 18 2 15V8Q2 4 6 4ZM7 9H16M7 13H13";
        if(n.contains("backpack")||n.contains("collection")||n.contains("store"))return "M5 7H19L21 21H3ZM9 10V6Q9 0 15 4V10";
        if(n.contains("help")||n.contains("support"))return "M3 14V11A9 9 0 0 1 21 11V16Q21 21 14 21H12M3 11H7V17H3ZM17 11H21V17H17Z";
        if(n.contains("check")||n.contains("event")||n.contains("task"))return "M3 5H21V21H3ZM3 10H21M7 3V7M17 3V7M9 15L11 17L15 13";
        if(n.contains("medal")||n.contains("award"))return "M6 9A6 6 0 1 1 18 9A6 6 0 1 1 6 9M8 14L6 22L12 19L18 22L16 14";
        if(n.contains("cp")||n.contains("liked")||n.contains("relationship"))return "M12 21L4 13C-3 5 7 0 12 7C17 0 27 5 20 13Z";
        if(n.contains("visitor"))return "M2 12Q12 -3 22 12Q12 27 2 12ZM9 12A3 3 0 1 0 15 12A3 3 0 1 0 9 12";
        if(n.contains("photo")||n.contains("gallery")||n.contains("moment")||n.contains("background"))return "M3 4H21V20H3ZM3 17L9 11L15 17M13 15L17 11L21 15M14 8H15";
        if(n.contains("music")||n.contains("song")||n.contains("ktv"))return "M8 18V6L20 3V15M8 18A3 3 0 1 1 2 18A3 3 0 1 1 8 18M20 15A3 3 0 1 1 14 15A3 3 0 1 1 20 15";
        if(n.contains("room")||n.contains("party"))return "M3 10L12 3L21 10V21H15V14H9V21H3Z";
        if(n.contains("invite")||n.contains("share"))return "M3 10L21 3L14 21L11 13ZM11 13L21 3";
        if(n.contains("alert")||n.contains("notification"))return "M4 17H20Q18 15 18 9A6 6 0 0 0 6 9Q6 15 4 17M10 20Q12 23 14 20";
        if(n.contains("profile")||n.contains("friend")||n.contains("follow")||n.contains("family")||n.contains("social"))return "M5 8A4 4 0 1 1 13 8A4 4 0 1 1 5 8M2 20Q2 14 9 14Q16 14 16 20M17 5Q22 8 17 11M18 15Q22 16 22 20";
        return "M4 4H10V10H4ZM14 4H20V10H14ZM4 14H10V20H4ZM14 14H20V20H14Z";
    }
    KingMeIcon349(String label,int color,int pixels){
        path=androidx.core.graphics.PathParser.createPathFromPathData(art(label));
        size=pixels;pen.setColor(color);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.7f);
        pen.setStrokeCap(Paint.Cap.ROUND);pen.setStrokeJoin(Paint.Join.ROUND);
        setBounds(0,0,size,size);
    }
    static void set(TextView view,String label,boolean dark){
        int size=Math.round(view.getResources().getDisplayMetrics().density*23);
        view.setText("");view.setGravity(android.view.Gravity.CENTER);
        view.setBackground(new KingMeIcon349(label,dark?0xffffd98c:0xff835318,size));
        view.setImportantForAccessibility(android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    static RippleDrawable card(int radius,boolean dark){
        GradientDrawable panel=new GradientDrawable();
        panel.setColor(dark?0xff282634:0xffffffff);panel.setCornerRadius(radius);
        panel.setStroke(1,dark?0xff423e50:0xffe8e5e0);
        return new RippleDrawable(ColorStateList.valueOf(0x38c69b53),panel,null);
    }
    @Override public void draw(Canvas c){
        Rect b=getBounds();float scale=Math.min(size,Math.min(b.width(),b.height()))/24f;
        int saved=c.save();c.translate(b.exactCenterX()-12*scale,b.exactCenterY()-12*scale);
        c.scale(scale,scale);c.drawPath(path,pen);c.restoreToCount(saved);
    }
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    @Override public void setAlpha(int alpha){pen.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter f){pen.setColorFilter(f);invalidateSelf();}
}
