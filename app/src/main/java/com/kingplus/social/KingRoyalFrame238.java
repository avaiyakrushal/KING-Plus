package com.kingplus.social;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
/** Original metallic ring with transparent center, bevels, cut gemstones and crown. */
final class KingRoyalFrame238 extends GradientDrawable {
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final String name;private final boolean host;
 KingRoyalFrame238(String name,boolean host){this.name=name;this.host=host;}
 @Override public void draw(Canvas canvas){
  Rect b=getBounds();float cx=b.exactCenterX(),cy=b.exactCenterY(),r=Math.min(b.width(),b.height())*.35f;
  if(r<=0)return;
  int jewel=KingCosmetics.rewardColor(name),n=KingCosmetics.rewardTier(name);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.23f);
  p.setShader(new SweepGradient(cx,cy,new int[]{0xff372233,jewel,0xfffff5c1,0xff9b6321,jewel,0xff372233},null));
  canvas.drawCircle(cx,cy,r,p);p.setShader(null);
  p.setStrokeWidth(r*.035f);p.setColor(0xfffce5a0);canvas.drawCircle(cx,cy,r*1.105f,p);
  p.setColor(0xff583520);canvas.drawCircle(cx,cy,r*.88f,p);
  p.setStyle(Paint.Style.FILL);
  int count=name.startsWith("SVIP")?10:name.startsWith("VIP")?8:6;
  for(int i=0;i<count;i++){
    double a=2*Math.PI*i/count+Math.PI/2;float x=cx+(float)Math.cos(a)*r,y=cy+(float)Math.sin(a)*r;
    gem(canvas,x,y,r*(.13f+(n%4)*.016f),jewel);
  }
  if(name.startsWith("VIP")||name.startsWith("SVIP")||host){
    float x=cx,y=cy-r*1.03f,k=r*.25f;Path crown=new Path();crown.moveTo(x-k,y);crown.lineTo(x-k*1.05f,y-k*.8f);crown.lineTo(x-k*.45f,y-k*.35f);crown.lineTo(x,y-k*1.14f);crown.lineTo(x+k*.45f,y-k*.35f);crown.lineTo(x+k*1.05f,y-k*.8f);crown.lineTo(x+k,y);crown.close();
    p.setColor(0xffffd468);canvas.drawPath(crown,p);
  }
 }
 private void gem(Canvas c,float x,float y,float r,int color){
  Path d=new Path();d.moveTo(x,y-r);d.lineTo(x+r*.72f,y);d.lineTo(x,y+r);d.lineTo(x-r*.72f,y);d.close();
  p.setColor(0xffffe9a1);c.drawPath(d,p);
  p.setShader(new LinearGradient(x-r,y-r,x+r,y+r,new int[]{Color.WHITE,color,0xff2a1734},null,Shader.TileMode.CLAMP));
  c.save();c.scale(.76f,.76f,x,y);c.drawPath(d,p);c.restore();p.setShader(null);
 }
}
