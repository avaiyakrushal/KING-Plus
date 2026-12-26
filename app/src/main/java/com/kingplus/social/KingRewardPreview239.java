package com.kingplus.social;
import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
final class KingRewardPreview239 extends View {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final String field,name;
 KingRewardPreview239(Context c,String field,String name){super(c);this.field=field;this.name=name;setMinimumHeight((int)(230*c.getResources().getDisplayMetrics().density));setContentDescription("Preview "+name);}
 @Override protected void onDraw(Canvas c){
  float w=getWidth(),h=getHeight(),r=Math.min(w,h);if(r<=0)return;
  float phase=(SystemClock.uptimeMillis()%1600L)/1600f;int color=KingCosmetics.rewardColor(name);
  if("micWave".equals(field)){
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.018f);p.setColor(color);
    for(int i=0;i<4;i++){float a=r*(.16f+i*.06f+.015f*(float)Math.sin(phase*6.28+i));c.drawCircle(w*.5f,h*.45f,a,p);}
    p.setStyle(Paint.Style.FILL);p.setColor(0xff263042);c.drawCircle(w*.5f,h*.45f,r*.12f,p);
  }else{
    float x=w*.1f,y=h*.26f,width=w*.8f,hh=h*.38f;
    p.setStyle(Paint.Style.FILL);p.setShader(new LinearGradient(x,y,x+width,y+hh,new int[]{0xff19132c,color,0xff342019},null,Shader.TileMode.CLAMP));
    c.drawRoundRect(x,y,x+width,y+hh,hh*.2f,hh*.2f,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.012f);p.setColor(0xffffdc80);c.drawRoundRect(x,y,x+width,y+hh,hh*.2f,hh*.2f,p);p.setStyle(Paint.Style.FILL);
    p.setColor(0xffffe9a6);c.drawCircle(x+width*phase,y+hh*.12f,r*.025f,p);
  }
  p.setColor(0xff212331);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(r*.067f);c.drawText(name,w*.5f,h*.87f,p);
  if(isAttachedToWindow()&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateDelayed(60);
 }
}
