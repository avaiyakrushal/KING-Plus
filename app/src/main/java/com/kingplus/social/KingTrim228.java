package com.kingplus.social;

import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.widget.TextView;

final class KingTrim228 {
    static int rank(int level,int verifiedVip){
        return verifiedVip>0?20+Math.min(50,verifiedVip):Math.max(0,Math.min(level,100))/5;
    }
    static int jewel(int rank){
        return Color.HSVToColor(new float[]{(196+rank*137)%360,.43f+.06f*(rank%4),1f});
    }
    static GradientDrawable panel(int rank,float density,boolean banner){
        int gem=jewel(rank);
        int shade=Color.rgb(Color.red(gem)/4,Color.green(gem)/4,Color.blue(gem)/4);
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{shade,0xf411122b,0xf425183d});
        float a=(banner?20:12)*density,b=(4+rank%7)*density;
        d.setCornerRadii(new float[]{a,a,b,b,a,a,b,b});
        d.setStroke(Math.max(1,Math.round(density*(rank>20?1.5f:1))),gem);
        return d;
    }
    static void gild(TextView v){
        v.setTypeface(Typeface.create("serif",Typeface.BOLD));
        v.setLetterSpacing(.035f);
        v.setShadowLayer(4,0,2,0xff160e32);
        v.getPaint().setShader(new LinearGradient(0,0,0,v.getTextSize()*1.25f,
            new int[]{0xffffedaa,0xfffffff2,0xffffb545},null,Shader.TileMode.CLAMP));
    }
    static void tile(TextView v,int i){
        v.setBackgroundTintList(null);
        v.setBackground(panel(i+1,v.getResources().getDisplayMetrics().density,false));
        v.setGravity(android.view.Gravity.CENTER);
        v.setSingleLine(false);v.setMaxLines(3);v.setTextSize(12);
        v.setPadding(4,0,4,0);
        int at=v.getText().toString().indexOf(' ');
        if(at>0&&at<=5)v.setText(v.getText().toString().replaceFirst(" ","\n"));
    }
}
