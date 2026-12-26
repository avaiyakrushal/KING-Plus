package com.kingplus.social;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.View;
import java.util.Random;

public class KingEntranceView extends android.widget.FrameLayout {
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd=new Random();
    private final float[] px=new float[24],py=new float[24],speed=new float[24];
    private final String name,effect,frame,ride;
    private float progress;
    private ValueAnimator running;
    private KingWelcomeGif294 welcomeGif;
    private android.graphics.Movie vipEntry299,ride330;
    static android.graphics.Movie loadRide330(Context context,String key){
        int rank=KingCosmetics.svipItem(key,"Ride");
        if(rank==0||KingWolf333.video(key))return null;
        String path=String.format(java.util.Locale.ROOT,"ride330/%02d.gif.b64",rank);
        try(java.io.InputStream in=context.getAssets().open(path);
            android.util.Base64InputStream bytes=new android.util.Base64InputStream(in,android.util.Base64.DEFAULT)){
            android.graphics.Movie m=KingWelcomeGif294.decodeBytes(bytes);
            if(m!=null&&m.duration()>0&&m.width()>0&&m.height()>0)return m;
        }catch(java.io.IOException|RuntimeException error){
            android.util.Log.w("KINGPlusRide","Could not load "+key,error);
        }
        return null;
    }
    private void drawRide330(Canvas c,int w,int h,float alpha,boolean solo){
        float width=Math.min(w*(solo?.98f:.82f),h*(solo?1.22f:.63f));
        float scale=width/ride330.width(),height=scale*ride330.height();
        float mid=solo?h*.47f:h*.78f;
        RideMotion332 path=new RideMotion332(KingCosmetics.svipItem(ride,"Ride"),progress);
        float cx=w*(.5f+path.x),cy=mid+h*path.y;
        ride330.setTime((int)(progress*4*ride330.duration())%ride330.duration());
        c.saveLayerAlpha(0,0,w,h,(int)(255*alpha));
        c.save();c.translate(cx,cy);c.rotate(path.tilt);
        c.scale(scale*path.size*(path.mirror?-1:1),scale*path.size);
        ride330.draw(c,-ride330.width()*.5f,-ride330.height()*.5f);c.restore();
        if(solo){
            android.text.TextPaint label=new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
            label.setTextAlign(Paint.Align.CENTER);label.setTypeface(Typeface.DEFAULT_BOLD);
            label.setTextSize(Math.min(w*.055f,h*.09f));
            String text=android.text.TextUtils.ellipsize(name,label,w*.76f,android.text.TextUtils.TruncateAt.END).toString();
            float baseline=cy+height*.5f*path.size+label.getTextSize();
            label.setStyle(Paint.Style.STROKE);label.setStrokeWidth(w*.007f);label.setColor(Color.BLACK);
            c.drawText(text,cx,baseline,label);
            label.setStyle(Paint.Style.FILL);label.setColor(0xffffedba);c.drawText(text,cx,baseline,label);
        }
        c.restore();
    }
    private static final String[] VIP_ENTRY_NAMES299={
        "Royal Purple Crown","Silver Ice Wings","Fire Wings","Pink Heart","Golden Lion","Blue Dolphin",
        "Angel Wings","Purple Crystal","Emerald Leaves","Golden Wings","Cosmic Stars","Cherry Blossom",
        "Crystal Phoenix","Sports Car","Royal Flying Horse","Golden Dragon","Blue Butterfly","Ice Crystal",
        "Moonlight","Luxury Yacht","Helicopter","Royal Love","Royal Palace","Crystal Lotus","Fireworks",
        "Diamond Rain","Golden Flame","Royal Phoenix","Galaxy Universe","Supreme Royal Emperor"};
    static int vipEntryRank299(String value){
        if(value==null||!value.startsWith("VIP Arrival "))return 0;
        try{int n=Integer.parseInt(value.substring(12));return n>=1&&n<=30&&value.equals("VIP Arrival "+n)?n:0;}
        catch(NumberFormatException e){return 0;}
    }
    private static final String[] SVIP_ENTRY_NAMES301={"Celestial Sapphire Wings","Imperial Emerald Dragons","Diamond Swan Empress","Golden Tiger Dynasty","Crimson Phoenix Ascension","Frozen Crystal Kingdom","Obsidian Hypercar Royalty","Cosmic Sovereign","Celestial Pegasus","Supreme Lion Emperor"};
    static int svipEntryRank301(String key){return KingCosmetics.svipItem(key,"Arrival");}
    static String entryLabel299(String key){int s=svipEntryRank301(key);if(s>0)return key+" • "+SVIP_ENTRY_NAMES301[s-1];int n=vipEntryRank299(key);return n==0?KingCosmetics.displayName(key):key+" • "+VIP_ENTRY_NAMES299[n-1];}
    static String previewName299(){
        try{com.google.firebase.auth.FirebaseUser user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            String name=user==null?null:user.getDisplayName();if(name!=null&&!name.trim().isEmpty())return name.trim();
        }catch(RuntimeException ignored){}return "KING Plus";
    }
    static android.graphics.Movie loadVipEntry299(Context c,String effect){
        int s=svipEntryRank301(effect), n=s>0?s:vipEntryRank299(effect);if(n==0)return null;
        String file=String.format(java.util.Locale.ROOT,s>0?"svipentry301/%02d.gif.b64":"vipentry299/%02d.gif.b64",n);
        try(java.io.InputStream in=c.getAssets().open(file);android.util.Base64InputStream raw=new android.util.Base64InputStream(in,android.util.Base64.DEFAULT)){
            android.graphics.Movie movie=KingWelcomeGif294.decodeBytes(raw);
            return movie!=null&&movie.width()>0&&movie.height()>0&&movie.duration()>0?movie:null;
        }catch(java.io.IOException|RuntimeException error){android.util.Log.w("KINGPlusEntry","Entry GIF unavailable: "+effect,error);return null;}
    }
    public KingEntranceView(Context c,String name,String effect,String frame){this(c,name,effect,frame,"None");}
    public KingEntranceView(Context c,String name,String effect,String frame,String ride){super(c);setWillNotDraw(false);
        if(KingWolf333.video(ride)){
            KingWolf333 wolf=new KingWolf333(c,ride);
            addView(wolf,new android.widget.FrameLayout.LayoutParams(1,1,android.view.Gravity.CENTER));
            if(KingEntryTile326.animated(effect)){
                KingEntranceView companion=new KingEntranceView(c,name,effect,frame,"None");
                addView(companion,new android.widget.FrameLayout.LayoutParams(-1,1,android.view.Gravity.TOP));
                companion.start(()->{});
            }
        }
        this.ride=ride;this.name=name==null?"Guest":name;this.effect=effect==null?"Welcome Sparkle":effect;this.frame=frame==null?"Minimal Frame":frame;if(KingWelcomeGif294.ENTRY.equals(this.effect))welcomeGif=new KingWelcomeGif294(c,"entry");vipEntry299=loadVipEntry299(c,this.effect);ride330=loadRide330(c,ride);if(!KingWolf333.video(ride)&&(ride330!=null||vipEntry299!=null||welcomeGif!=null))setLayerType(View.LAYER_TYPE_SOFTWARE,null);p.setTypeface(Typeface.DEFAULT_BOLD);for(int i=0;i<px.length;i++){px[i]=rnd.nextFloat();py[i]=rnd.nextFloat();speed[i]=.5f+rnd.nextFloat()*1.5f;}setClickable(false);}
    @Override protected void onMeasure(int widthSpec,int heightSpec){
        if(KingWolf333.video(ride)){
            int h=MeasureSpec.getSize(heightSpec),side=Math.min(MeasureSpec.getSize(widthSpec),Math.round(h*.72f));
            View video=getChildAt(0);
            video.getLayoutParams().width=video.getLayoutParams().height=side;
            video.setTranslationY(h*.07f);
            if(getChildCount()>1)getChildAt(1).getLayoutParams().height=Math.round(h*.26f);
        }
        super.onMeasure(widthSpec,heightSpec);
    }
    public void start(Runnable done){
        if(running!=null){running.removeAllListeners();running.cancel();running=null;}
        if(KingWolf333.video(ride))((KingWolf333)getChildAt(0)).repeatPreview(done==null);
        if(done==null&&!ValueAnimator.areAnimatorsEnabled()){progress=.5f;invalidate();return;}
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f);running=a;
        a.setDuration(KingWolf333.video(ride)?5400:ride330!=null?4000:vipEntry299!=null?Math.min(4800,Math.max(3200,vipEntry299.duration())):3400);
        a.setInterpolator(new android.view.animation.LinearInterpolator());
        // Dialog previews loop; real room entries play once and remove their overlay.
        if(done==null)a.setRepeatCount(ValueAnimator.INFINITE);
        a.addUpdateListener(v->{progress=(float)v.getAnimatedValue();invalidate();});
        a.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator animation){if(done!=null)done.run();}});
        a.start();
    }
    @Override protected void onDetachedFromWindow(){if(running!=null){running.removeAllListeners();running.cancel();running=null;}super.onDetachedFromWindow();}
    @Override protected void onDraw(Canvas c){super.onDraw(c);int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;float alpha=progress<.15f?progress/.15f:progress>.78f?(1f-progress)/.22f:1f;alpha=Math.max(0,Math.min(1,alpha));
        if(KingWolf333.video(ride)){
            android.text.TextPaint caption=new android.text.TextPaint(Paint.ANTI_ALIAS_FLAG);
            caption.setTextSize(Math.min(w*.053f,h*.06f));caption.setTypeface(Typeface.DEFAULT_BOLD);
            caption.setTextAlign(Paint.Align.CENTER);caption.setShadowLayer(5,0,2,Color.BLACK);
            caption.setColor(Color.argb((int)(255*alpha),255,231,164));
            String line=android.text.TextUtils.ellipsize(name,caption,w*.90f,android.text.TextUtils.TruncateAt.END).toString();
            if(getChildCount()==1||progress>.84f){
                float center=w*(.5f+(float)Math.pow(Math.max(0,1-progress/.22f),3));
                float base=h*.175f;
                float width=Math.min(w*.96f,caption.measureText(line)+w*.12f);
                float radius=caption.getTextSize();
                android.graphics.RectF band=new android.graphics.RectF(center-width/2,base-radius*1.35f,center+width/2,base+radius*.65f);
                p.setStyle(Paint.Style.FILL);p.setColor(Color.argb((int)(190*alpha),37,17,9));
                c.drawRoundRect(band,radius,radius,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,w*.003f));
                p.setColor(Color.argb((int)(245*alpha),248,194,91));c.drawRoundRect(band,radius,radius,p);
                c.drawText(line,center,base,caption);
            }
            return;
        }
        // Keep the name and artwork together, with a stationary reading interval.
        if(ride330==null&&(vipEntry299!=null||welcomeGif!=null)){
            float enter=Math.max(0f,1f-progress/.23f);
            float leave=Math.max(0f,(progress-.83f)/.17f);
            c.translate(w*(enter*enter*enter-leave*leave),0);
            alpha=Math.min(1f,Math.max(0f,Math.min(progress/.09f,(1f-progress)/.14f)));
        }
        if(ride330!=null){
            boolean solo=vipEntry299==null&&welcomeGif==null;
            drawRide330(c,w,h,alpha,solo);
            if(solo)return;
        }
        if(vipEntry299!=null){
            float drawW=w*.96f,scale=Math.min(drawW/vipEntry299.width(),h*.60f/vipEntry299.height());
            drawW=vipEntry299.width()*scale;float drawH=vipEntry299.height()*scale;
            float left=(w-drawW)/2f,mid=h*(ride330==null?.50f:.36f),top=mid-drawH/2f;
            int time=Math.min(vipEntry299.duration()-1,Math.max(0,(int)(progress*vipEntry299.duration())));
            vipEntry299.setTime(time);
            c.saveLayerAlpha(left,top,left+drawW,top+drawH,(int)(255*alpha));
            c.save();c.translate(left,top);c.scale(scale,scale);vipEntry299.draw(c,0,0);c.restore();
            // Name is never embedded in an asset; use the same live identity passed by PartyActivity.
            p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
            p.setTextSize(drawW*.045f);float max=drawW*.34f;
            if(p.measureText(name)>max)p.setTextSize(Math.max(drawW*.025f,p.getTextSize()*max/p.measureText(name)));
            android.text.TextPaint namePaint=new android.text.TextPaint(p);
            String display=android.text.TextUtils.ellipsize(name,namePaint,max,android.text.TextUtils.TruncateAt.END).toString();
            Paint.FontMetrics metrics=p.getFontMetrics();float baseline=mid+drawH*(svipEntryRank301(effect)>0?.20f:20f/144f)-(metrics.ascent+metrics.descent)/2f;
            p.setColor(Color.BLACK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1,drawW*.004f));c.drawText(display,w*.5f,baseline,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);c.drawText(display,w*.5f,baseline,p);
            c.restore();
            return;
        }
        if(svipEntryRank301(effect)>0){
            // Never substitute the old generic particle effect for a missing premium asset.
            p.setTextAlign(Paint.Align.CENTER);p.setColor(Color.argb((int)(255*alpha),255,255,255));p.setTextSize(Math.max(18,w/22f));c.drawText(name,w*.5f,h*.5f,p);return;
        }
        if(welcomeGif!=null){
            int left=(int)(w*.06f),right=w-left,mid=(int)(h*(ride330==null?.50f:.35f)),height=(int)Math.min((right-left)*.50f,h*.52f);
            c.saveLayerAlpha(0,0,w,h,(int)(255*alpha));
            welcomeGif.setBounds(left,mid-height/2,right,mid+height/2);welcomeGif.draw(c);
            p.setColor(Color.WHITE);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(14,w/24f));c.drawText(android.text.TextUtils.ellipsize(name,new android.text.TextPaint(p),w*.54f,android.text.TextUtils.TruncateAt.END).toString(),w*.5f,mid+height*.17f,p);c.restore();return;
        }
        p.setColor(((int)(90*alpha)<<24)|0x12091f);c.drawRect(0,0,w,h,p);
        int key=KingCosmetics.design(effect);
        String particle=KingCosmetics.effectEmoji(effect);if(particle.isEmpty())particle="✨";p.setTextSize(Math.max(24,w/18f));p.setTextAlign(Paint.Align.CENTER);
        for(int i=0;i<px.length;i++){float x=px[i]*w;float y=((py[i]-progress*speed[i])%1f+1f)%1f*h;if(key>=0){
            double angle=i*2*Math.PI/px.length+progress*Math.PI*(1+key%5);
            float r=w*(.18f+.32f*(key%2==0?progress:1-progress)+.07f*(float)Math.cos(angle*(3+key/10)));
            x=w*.5f+r*(float)Math.cos(angle);y=h*.48f+r*(float)Math.sin(angle);
            p.setColor((KingCosmetics.rewardColor(effect)&0xffffff)|((int)(220*alpha)<<24));
        }else p.setColor(Color.argb((int)(220*alpha),255,220-(i%3)*25,255));c.drawText(particle,x,y,p);}
        float cx=w/2f,cy=h*.48f;float ring=Math.min(w,h)*(.16f+.06f*(float)Math.sin(progress*Math.PI));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(5,w/90f));p.setColor(Color.argb((int)(240*alpha),255,207,71));c.drawCircle(cx,cy,ring,p);
        int tier=KingCosmetics.rewardTier(effect);if(tier>0){int tint=KingCosmetics.rewardColor(effect);p.setShader(new android.graphics.SweepGradient(cx,cy,new int[]{0x00ffffff,tint,0xffffe9ae,tint,0x00ffffff},null));c.save();c.rotate(progress*360f,cx,cy);c.drawArc(cx-ring*1.15f,cy-ring*1.15f,cx+ring*1.15f,cy+ring*1.15f,0,295,false,p);c.restore();p.setShader(null);p.setColor(tint);c.drawCircle(cx,cy,ring*.88f,p);}p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(30,w/12f));p.setColor(Color.argb((int)(255*alpha),255,255,255));c.drawText("✦",cx,cy-ring*.20f,p);
        p.setTextSize(Math.max(24,w/18f));c.drawText(name,cx,cy+ring*.35f,p);p.setTextSize(Math.max(15,w/30f));p.setColor(Color.argb((int)(240*alpha),255,224,125));c.drawText(effect,cx,cy+ring*.67f,p);
    }
}
