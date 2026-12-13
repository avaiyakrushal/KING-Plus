package com.kingplus.social;
import android.graphics.*;
final class KingCarromTable253 {
 static void table(Canvas c,Paint p,float s){
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(0,0,s,s,new int[]{0xff361612,0xff915338,0xff361612},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(0,0,s,s,.055f*s,.055f*s,p);
  p.setShader(new LinearGradient(0,0,0,s,0xffffedc6,0xffe5ac6c,Shader.TileMode.CLAMP));
  c.drawRoundRect(.045f*s,.045f*s,.955f*s,.955f*s,.03f*s,.03f*s,p);p.setShader(null);
  for(int i=0;i<4;i++){
   c.save();c.rotate(90*i,s/2,s/2);
   p.setColor(0xff673623);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.004f*s);
   c.drawRoundRect(.14f*s,.15f*s,.86f*s,.21f*s,.03f*s,.03f*s,p);
   c.drawLine(.12f*s,.12f*s,.27f*s,.27f*s,p);
   c.drawCircle(.276f*s,.276f*s,.023f*s,p);
   p.setStyle(Paint.Style.FILL);p.setColor(0xffbf382c);
   for(float x:new float[]{.17f,.83f})c.drawCircle(x*s,.18f*s,.024f*s,p);
   c.restore();
  }
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*.004f);p.setColor(0xff803526);
  for(float r:new float[]{.04f,.14f,.153f})c.drawCircle(s/2,s/2,s*r,p);
  for(int i=0;i<12;i++){c.save();c.rotate(i*30,s/2,s/2);c.drawLine(.5f*s,.46f*s,.5f*s,.37f*s,p);c.restore();}
  p.setStyle(Paint.Style.FILL);
  for(double x:KingCarrom159.P)for(double y:KingCarrom159.P){
   p.setColor(0xff9f6933);c.drawCircle((float)x*s,(float)y*s,(float)KingCarrom159.POCKET*s+s*.006f,p);
   p.setColor(0xff221619);c.drawCircle((float)x*s,(float)y*s,(float)KingCarrom159.POCKET*s,p);
  }
 }
 static void coin(Canvas c,Paint p,float x,float y,float r,int type){
  p.setStyle(Paint.Style.FILL);p.setColor(0x88000000);c.drawCircle(x,y+r*.17f,r*1.06f,p);
  int color=type==0?0xff35252b:type==1?0xfffff3cd:type==2?0xffd52040:0xff126f95;
  p.setShader(new RadialGradient(x-r*.3f,y-r*.35f,1.45f*r,new int[]{type==0?0xff78645a:0xffffffff,color,0xff452419},new float[]{0,.46f,1},Shader.TileMode.CLAMP));
  c.drawCircle(x,y,r,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setColor(type==1?0xffac7644:0xffffd989);p.setStrokeWidth(r*.07f);
  c.drawCircle(x,y,r*.74f,p);c.drawCircle(x,y,r*.48f,p);p.setStyle(Paint.Style.FILL);
 }
 static void guide(Canvas c,Paint p,float s,double x,double y,double ax,double ay,int power){
  double length=Math.hypot(ax-x,ay-y);if(length<.001)return;
  p.setStyle(Paint.Style.FILL);p.setColor(0xff12695c);
  for(double d=.055;d<.14+.006*power;d+=.025){
   double a=x+(ax-x)*d/length,b=y+(ay-y)*d/length;
   if(Math.min(Math.min(a,b),Math.min(1-a,1-b))<.05)break;
   c.drawCircle((float)a*s,(float)b*s,.005f*s,p);
  }
 }
}