package com.kingplus.social;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
/** Original metallic ring with transparent center, bevels, cut gemstones and crown. */
final class KingRoyalFrame238 extends GradientDrawable {
 private final Runnable shimmer=this::invalidateSelf;
 private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final String name;private final boolean host;
 KingRoyalFrame238(String name,boolean host){this.name=name;this.host=host;}
 @Override public void draw(Canvas canvas){
  Rect b=getBounds();float cx=b.exactCenterX(),cy=b.exactCenterY(),r=Math.min(b.width(),b.height())*.35f;
  if(r<=0)return;
  int jewel=KingCosmetics.rewardColor(name),n=KingCosmetics.rewardTier(name);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*.23f);
  p.setShader(new SweepGradient(cx,cy,new int[]{0xff372233,jewel,0xfffff5c1,jewel,jewel,0xff372233},null));
  canvas.drawCircle(cx,cy,r,p);p.setShader(null);
  p.setStrokeWidth(r*.035f);p.setColor(0xfffce5a0);canvas.drawCircle(cx,cy,r*1.105f,p);
  p.setColor(0xff583520);canvas.drawCircle(cx,cy,r*.88f,p);
  p.setStyle(Paint.Style.FILL);
  int style=KingCosmetics.design(name),count=4+style/10;
  for(int j=0;j<count;j++){
    canvas.save();canvas.translate(cx,cy);canvas.rotate((j+.5f)*360f/count);
    p.setColor(jewel);canvas.translate(0,-r*1.11f);
    canvas.rotate((style%10)*18f);
    canvas.drawOval(-r*.06f,-r*.20f,r*.06f,r*.20f,p);
    p.setColor(Color.WHITE);canvas.drawCircle(0,0,r*.032f,p);canvas.restore();
  }
  for(int i=0;i<count;i++){
    double a=2*Math.PI*i/count+Math.PI/2;float x=cx+(float)Math.cos(a)*r,y=cy+(float)Math.sin(a)*r;
    gem(canvas,x,y,r*(.13f+(n%4)*.016f),jewel);
  }
  if(name.startsWith("SVIP "))royalTrim(canvas,cx,cy,r,n,jewel);
  if(isVisible() && getCallback()!=null && android.animation.ValueAnimator.areAnimatorsEnabled()){
    long now=android.os.SystemClock.uptimeMillis();
    double phase=2*Math.PI*(now%3600L)/3600;
    float x=cx+r*(float)Math.cos(phase), y=cy+r*(float)Math.sin(phase);
    p.setColor(0x66fff1a0);canvas.drawCircle(x,y,r*.14f,p);
    p.setColor(0xffffffff);canvas.drawCircle(x,y,r*.063f,p);
    p.setStrokeWidth(r*.024f);canvas.drawLine(x-r*.17f,y,x+r*.17f,y,p);
    canvas.drawLine(x,y-r*.17f,x,y+r*.17f,p);
    unscheduleSelf(shimmer);scheduleSelf(shimmer,now+50);
  }
  if(name.startsWith("VIP")||name.startsWith("SVIP")||host){
    float x=cx,y=cy-r*1.03f,k=r*.25f;Path crown=new Path();crown.moveTo(x-k,y);crown.lineTo(x-k*1.05f,y-k*.8f);crown.lineTo(x-k*.45f,y-k*.35f);crown.lineTo(x,y-k*1.14f);crown.lineTo(x+k*.45f,y-k*.35f);crown.lineTo(x+k*1.05f,y-k*.8f);crown.lineTo(x+k,y);crown.close();
    p.setColor(jewel);canvas.drawPath(crown,p);
  }
 }
 private final Path crest=new Path();
 private void royalTrim(Canvas c,float x,float y,float r,int tier,int tint){
  c.save();c.translate(x,y);
  int repeats=3+tier;
  for(int i=0;i<repeats;i++){
   c.rotate(360f/repeats);
   crest.rewind();
   crest.moveTo(-.18f*r,1.08f*r);
   switch(tier){
    case 1:crest.quadTo(0,1.55f*r,.18f*r,1.08f*r);break;
    case 2:crest.lineTo(-.13f*r,1.22f*r);crest.lineTo(.13f*r,1.22f*r);break;
    case 3:crest.lineTo(.13f*r,1.36f*r);crest.lineTo(.06f*r,1.15f*r);break;
    case 4:crest.cubicTo(-.39f*r,1.36f*r,0,1.16f*r,.1f*r,1.32f*r);break;
    case 5:crest.cubicTo(-.31f*r,1.4f*r,.31f*r,1.4f*r,.18f*r,1.08f*r);break;
    case 6:crest.quadTo(-.08f*r,1.37f*r,.16f*r,1.29f*r);crest.quadTo(0,1.21f*r,.18f*r,1.08f*r);break;
    case 7:crest.lineTo(-.05f*r,1.15f*r);crest.lineTo(0,1.39f*r);crest.lineTo(.05f*r,1.15f*r);break;
    case 8:crest.lineTo(-.15f*r,1.3f*r);crest.lineTo(0,1.16f*r);crest.lineTo(.15f*r,1.3f*r);break;
    case 9:crest.lineTo(-.06f*r,1.25f*r);crest.lineTo(0,1.37f*r);crest.lineTo(.06f*r,1.25f*r);break;
    default:crest.lineTo(-.16f*r,1.26f*r);crest.lineTo(-.07f*r,1.19f*r);crest.lineTo(0,1.36f*r);crest.lineTo(.07f*r,1.19f*r);crest.lineTo(.16f*r,1.26f*r);
   }
   crest.lineTo(.18f*r,1.08f*r);crest.close();
   p.setStyle(Paint.Style.FILL);p.setColor(tint);c.drawPath(crest,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.022f*r);p.setColor(0xffffe5a0);c.drawPath(crest,p);
  }
  p.setStyle(Paint.Style.FILL);c.restore();
 }
 private void gem(Canvas c,float x,float y,float r,int color){
  Path d=new Path();d.moveTo(x,y-r);d.lineTo(x+r*.72f,y);d.lineTo(x,y+r);d.lineTo(x-r*.72f,y);d.close();
  p.setColor(0xffffe9a1);c.drawPath(d,p);
  p.setShader(new LinearGradient(x-r,y-r,x+r,y+r,new int[]{Color.WHITE,color,0xff2a1734},null,Shader.TileMode.CLAMP));
  c.save();c.scale(.76f,.76f,x,y);c.drawPath(d,p);c.restore();p.setShader(null);
 }
}
