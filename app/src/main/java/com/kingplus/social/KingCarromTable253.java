package com.kingplus.social;
import android.graphics.*;
final class KingCarromTable253 {
 static void table(Canvas c,Paint p,float s){
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(0,0,s,s,new int[]{0xff361612,0xff915338,0xff361612},null,Shader.TileMode.CLAMP));
  c.drawRoundRect(0,0,s,s,.055f*s,.055f*s,p);
  p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.012f*s);p.setColor(0xffc48a4c);c.drawRoundRect(.014f*s,.014f*s,.986f*s,.986f*s,.048f*s,.048f*s,p);
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(0,0,0,s,0xffffedc6,0xffe5ac6c,Shader.TileMode.CLAMP));
  c.drawRoundRect(.045f*s,.045f*s,.955f*s,.955f*s,.03f*s,.03f*s,p);p.setShader(null);
  // Subtle deterministic wood grain: artwork is shared by offline and online boards.
  p.setColor(0x15905229);p.setStrokeWidth(Math.max(1f,s*.001f));for(int i=0;i<27;i++){float y=s*(.075f+.032f*i);c.drawLine(.074f*s,y,.926f*s,y+(i%3-1)*s*.006f,p);}
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*.006f);p.setColor(0xff885337);c.drawRoundRect(.064f*s,.064f*s,.936f*s,.936f*s,.025f*s,.025f*s,p);p.setStyle(Paint.Style.FILL);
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
   float px=(float)x*s,py=(float)y*s,pr=(float)KingCarrom159.POCKET*s;
   p.setShader(new RadialGradient(px-pr*.15f,py-pr*.2f,pr,new int[]{0xff090b16,0xff1c1422,0xff6f3d25},new float[]{0,.72f,1},Shader.TileMode.CLAMP));c.drawCircle(px,py,pr,p);p.setShader(null);
  }
 }
 static void coin(Canvas c,Paint p,float x,float y,float r,int type){
  p.setStyle(Paint.Style.FILL);p.setColor(0x88000000);c.drawCircle(x,y+r*.17f,r*1.06f,p);
  int color=type==0?0xff35252b:type==1?0xfffff3cd:type==2?0xffd52040:0xff126f95;
  p.setShader(new RadialGradient(x-r*.3f,y-r*.35f,1.45f*r,new int[]{type==0?0xff78645a:0xffffffff,color,0xff452419},new float[]{0,.46f,1},Shader.TileMode.CLAMP));
  c.drawCircle(x,y,r,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setColor(type==1?0xffac7644:0xffffd989);p.setStrokeWidth(r*.07f);
  c.drawCircle(x,y,r*.74f,p);c.drawCircle(x,y,r*.48f,p);p.setStyle(Paint.Style.FILL);
  p.setColor(type==3?0xffe4f7ff:0x88ffffff);c.drawCircle(x-r*.28f,y-r*.32f,r*.11f,p);
 }
 static void motion(Canvas c,Paint p,float s,double x,double y,double vx,double vy,int type){
  double speed=Math.hypot(vx,vy);if(speed<.001||speed>.15)return;
  p.setStyle(Paint.Style.FILL);p.setShader(null);float radius=(float)(type==3?KingCarrom159.S:KingCarrom159.R)*s;
  int tint=type==3?0x6642b9ed:type==2?0x55db3457:0x55ffdb94;
  for(int i=3;i>=1;i--){float scale=i*.48f;p.setColor((tint&0xffffff)|((0x26-i*5)<<24));c.drawCircle((float)(x-vx*scale)*s,(float)(y-vy*scale)*s,radius*(1-i*.13f),p);}
 }
 static void guide(Canvas c,Paint p,float s,double x,double y,double ax,double ay,int power,java.util.List<?> discs){
  double length=Math.hypot(ax-x,ay-y);if(length<.001)return;
  double ux=(ax-x)/length,uy=(ay-y)/length;
  boolean forward=y>.5?ay<y-.005:ay>y+.005;
  double edge=KingCarrom159.WALL+KingCarrom159.S;
  double max=Math.min((ux>0?1-edge-x:x-edge)/Math.max(1e-9,Math.abs(ux)),
                      (uy>0?1-edge-y:y-edge)/Math.max(1e-9,Math.abs(uy)));
  double stop=Math.min(max,.028*Math.max(16,power)/100/.015),cx=0,cy=0;
  boolean hit=false;
  for(Object item:discs){
   double px,py;
   if(item instanceof KingCarrom159.Disc){
    KingCarrom159.Disc d=(KingCarrom159.Disc)item;
    if(d.out||d.type==3)continue;px=d.x;py=d.y;
   }else if(item instanceof java.util.Map){
    java.util.Map<?,?> d=(java.util.Map<?,?>)item;
    if(Boolean.TRUE.equals(d.get("out"))||!(d.get("type") instanceof Number)||((Number)d.get("type")).intValue()==3||
       !(d.get("x") instanceof Number)||!(d.get("y") instanceof Number))continue;
    px=((Number)d.get("x")).doubleValue();py=((Number)d.get("y")).doubleValue();
   }else continue;
   double t=KingCarrom159.contact(px-x,py-y,ux,uy,KingCarrom159.S+KingCarrom159.R);
   if(t<stop){hit=true;stop=t;cx=px;cy=py;}
  }
  p.setShader(null);p.setStyle(Paint.Style.FILL);
  for(double d=.051;d<stop;d+=.024){
   p.setColor(forward?0xff12695c:0xffb52d2d);
   c.drawCircle((float)(x+ux*d)*s,(float)(y+uy*d)*s,.005f*s,p);
  }
  if(!forward||!hit)return;
  double hx=x+ux*stop,hy=y+uy*stop;
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.004f*s);p.setColor(0xff087a6b);
  c.drawCircle((float)hx*s,(float)hy*s,(float)KingCarrom159.S*s,p);
  double nx=(cx-hx)/.055,ny=(cy-hy)/.055;
  p.setStyle(Paint.Style.FILL);p.setColor(0xffb43444);
  for(double t=.035;t<.24;t+=.018){
    double a=cx+t*nx,b=cy+t*ny;
    if(a<.06||b<.06||a>.94||b>.94)break;
    c.drawCircle((float)a*s,(float)b*s,.0045f*s,p);
  }
 }
}
