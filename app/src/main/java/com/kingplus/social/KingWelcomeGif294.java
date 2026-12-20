package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Movie;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.Base64;
import android.util.Base64InputStream;

/** Original animated welcome assets, bundled offline; no purchase or expiry. */
final class KingWelcomeGif294 extends GradientDrawable {
    static final String FRAME="Royal Welcome Wings GIF";
    static final String BUBBLE="Royal Welcome Chat GIF";
    static final String ENTRY="Royal Welcome Entry GIF";
    private final Movie movie;
    private final float density;
    private boolean chat;
    private final float[] dx=new float[4],dy=new float[4];
    // Cuts through plain fill on the bundled 400:198 artwork, clear of crown and jewel.
    private static final float[] X={0,.345f,.79f,1}, Y={0,.45f,.75f,1};
    private static final float[] CHAT_X={0,.30f,.70f,1},CHAT_Y={0,.46f,.66f,1};
    private static final android.util.LruCache<String,Movie> CHAT_CACHE=new android.util.LruCache<>(8);
    static int chatIndex(String name){
        if(name==null)return 0;
        int tier=KingCosmetics.rewardTier(name);
        if(tier>0&&name.equals("VIP Bubble "+tier))return tier;
        if(tier>0&&name.equals("SVIP Bubble "+tier))return tier+30;
        return 0;
    }
    static boolean applyChatStyle(android.widget.LinearLayout box,String name){
        Context context=box.getContext();
        float d=context.getResources().getDisplayMetrics().density;
        box.setGravity(android.view.Gravity.CENTER);
        boolean royal=BUBBLE.equals(name);
        box.setLayerType(royal?android.view.View.LAYER_TYPE_SOFTWARE:android.view.View.LAYER_TYPE_NONE,null);
        box.setMinimumWidth(royal?Math.round(112*d):0);
        int index=chatIndex(name);
        if(index>0){
            String asset=String.format(java.util.Locale.ROOT,"chat327/%02d",index);
            box.setLayerType(android.view.View.LAYER_TYPE_SOFTWARE,null);
            if(!(box.getBackground() instanceof KingWelcomeGif294)
                ||!asset.equals(((KingWelcomeGif294)box.getBackground()).kind)){
                KingWelcomeGif294 art=new KingWelcomeGif294(context,asset);
                art.chat=true;
                box.setBackground(art);
            }
            box.setMinimumWidth(Math.round(112*d));
            int side=Math.round(40*d),top=Math.round(29*d);
            box.setPadding(side,top,side,Math.round(21*d));
            return true;
        }
        if(royal){
            if(box.getBackground() instanceof KingWelcomeGif294&&"bubble".equals(((KingWelcomeGif294)box.getBackground()).kind))return true;
            KingWelcomeGif294 art=new KingWelcomeGif294(context,"bubble");
            art.chat=true;
            box.setBackground(art);
            box.setPadding(Math.round(44*d),Math.round(30*d),Math.round(28*d),Math.round(18*d));
            return true;
        }
        if(KingCosmetics.design(name)>=0)box.setBackground(KingCosmetics.bubble247(name,d));
        else if(name!=null&&!"Classic Purple".equals(name)&&java.util.Arrays.asList(KingCosmetics.BUBBLES).contains(name)){
            GradientDrawable bg=new GradientDrawable();
            bg.setColor(KingCosmetics.bubbleColor(name));bg.setCornerRadius(16*d);box.setBackground(bg);
        }else return false;
        box.setPadding(Math.round(14*d),Math.round(8*d),Math.round(14*d),Math.round(8*d));
        return true;
    }
    // Keep ornament sizes constant for multiline text and stickers.
    private void drawChat(Canvas c,Rect b){
        dx[0]=b.left;dx[1]=b.left+Math.round(40*density);dx[2]=b.right-Math.round(24*density);dx[3]=b.right;
        dy[0]=b.top;dy[1]=b.top+Math.round(26*density);dy[2]=b.bottom-Math.round(14*density);dy[3]=b.bottom;
        boolean custom=kind.startsWith("chat327/");
        float[] cutX=custom?CHAT_X:X,cutY=custom?CHAT_Y:Y;
        if(custom){
            int w=Math.min(b.width()/2,Math.round(39*density)),h=Math.min(b.height()/2,Math.round(21*density));
            dx[1]=b.left+w;dx[2]=b.right-w;dy[1]=b.top+Math.min(Math.round(28*density),b.height()-h);dy[2]=b.bottom-h;
        }
        for(int i=0;i<3;i++)for(int j=0;j<3;j++){
            c.save();
            if(c.clipRect(dx[i],dy[j],dx[i+1],dy[j+1])){
                c.translate(dx[i],dy[j]);
                c.scale((dx[i+1]-dx[i])/(movie.width()*(cutX[i+1]-cutX[i])),
                        (dy[j+1]-dy[j])/(movie.height()*(cutY[j+1]-cutY[j])));
                movie.draw(c,-movie.width()*cutX[i],-movie.height()*cutY[j]);
            }
            c.restore();
        }
    }
    private static final android.util.LruCache<Integer,byte[]> VIP_BYTES=new android.util.LruCache<Integer,byte[]>(8*1024*1024){@Override protected int sizeOf(Integer k,byte[] b){return b.length;}};
    static int vipRank(String name){if(name==null||!name.startsWith("VIP Royal "))return 0;try{int n=Integer.parseInt(name.substring(10));return n>=1&&n<=30&&name.equals("VIP Royal "+n)?n:0;}catch(NumberFormatException e){return 0;}}
    static int userRank(String name){if(name==null||!name.startsWith("User Royal "))return 0;try{int n=Integer.parseInt(name.substring(11));return n>=1&&n<=60&&name.equals("User Royal "+n)?n:0;}catch(NumberFormatException e){return 0;}}
    static int svipRank(String name){if(name==null||!name.startsWith("SVIP Royal "))return 0;try{int n=Integer.parseInt(name.substring(11));return n>=1&&n<=10&&name.equals("SVIP Royal "+n)?n:0;}catch(NumberFormatException e){return 0;}}
    static boolean isAvatarGif(String name){return FRAME.equals(name)||vipRank(name)>0||userRank(name)>0||svipRank(name)>0;}
    private static Movie decodeVip(Context c,int rank)throws java.io.IOException{
        int key=rank; boolean user=rank<0, svip=rank>=101&&rank<=110; rank=svip?rank-100:Math.abs(rank);
        byte[] data=VIP_BYTES.get(key);
        if(data==null){
            int pack=(rank-1)/(svip?2:user?10:5)+1;
            try(java.io.InputStream in=c.getAssets().open((svip?"svip298/pack":user?"user297/pack":"vip296/pack")+pack+".zip.b64");Base64InputStream raw=new Base64InputStream(in,Base64.DEFAULT);java.util.zip.ZipInputStream zip=new java.util.zip.ZipInputStream(raw)){
                java.util.zip.ZipEntry entry;while((entry=zip.getNextEntry())!=null){if(!entry.isDirectory()&&entry.getName().equals(rank+".gif")){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];int n;while((n=zip.read(buf))!=-1){if(out.size()+n>2*1024*1024)throw new java.io.IOException("VIP GIF too large");out.write(buf,0,n);}data=out.toByteArray();VIP_BYTES.put(key,data);break;}}
            }
        }
        return data==null?null:Movie.decodeByteArray(data,0,data.length);
    }
    private final long started=SystemClock.uptimeMillis();
    private final String kind;
    private final Runnable next=()->invalidateSelf();
    KingWelcomeGif294(Context c,String kind){
        this(c,kind,0);
    }
    KingWelcomeGif294(Context c,int vipRank){this(c,"frame",vipRank);}
    private KingWelcomeGif294(Context c,String kind,int vipRank){
        this.kind=kind;density=c.getResources().getDisplayMetrics().density;
        Movie decoded=null;
        if(vipRank!=0){try{decoded=decodeVip(c,vipRank);}catch(java.io.IOException|RuntimeException ignored){}}
        else if(kind.startsWith("chat327/")){
            decoded=CHAT_CACHE.get(kind);
            if(decoded==null)try(java.io.InputStream in=c.getAssets().open(kind+".gif.b64");
                Base64InputStream bytes=new Base64InputStream(in,Base64.DEFAULT)){
                decoded=decodeBytes(bytes);
                if(decoded!=null)CHAT_CACHE.put(kind,decoded);
            }catch(java.io.IOException|RuntimeException e){android.util.Log.w("ChatEffects",kind,e);}
        }
        else try(java.io.InputStream in=c.getAssets().open("welcome294/"+kind+".gif.b64");
            Base64InputStream bytes=new Base64InputStream(in,Base64.DEFAULT)){
            decoded=decodeBytes(bytes);
        }catch(java.io.IOException|RuntimeException ignored){}
        movie=decoded;
        setColor(0xff41216b);
        setCornerRadius(12*c.getResources().getDisplayMetrics().density);
        setStroke(2,0xffffd67a);
    }
    static Movie decodeBytes(java.io.InputStream in)throws java.io.IOException{
        java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
        byte[] buffer=new byte[8192];int n;
        while((n=in.read(buffer))!=-1){if(out.size()+n>8*1024*1024)throw new java.io.IOException("GIF exceeds size limit");out.write(buffer,0,n);}
        byte[] data=out.toByteArray();
        return Movie.decodeByteArray(data,0,data.length);
    }
    @Override public void draw(Canvas c){
        if(movie==null||movie.width()<=0||movie.height()<=0){
            if(!"frame".equals(kind))super.draw(c);
            else {
                Rect b=getBounds();android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
                float r=Math.min(b.width(),b.height())*.40f;
                p.setStyle(android.graphics.Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,r*.12f));
                p.setColor(0xffffd67a);c.drawCircle(b.exactCenterX(),b.exactCenterY(),r,p);
            }
            return;
        }
        Rect b=getBounds();if(b.isEmpty())return;
        if(!chat&&"bubble".equals(kind))super.draw(c);
        long elapsed=SystemClock.uptimeMillis()-(kind.startsWith("chat327/")?0:started);
        movie.setTime((int)(elapsed%Math.max(1,movie.duration())));
        if(chat&&b.width()>65*density&&b.height()>41*density)drawChat(c,b);
        else {
        float sx=b.width()/(float)movie.width(),sy=b.height()/(float)movie.height();
        if(!"bubble".equals(kind)){sx=sy=Math.min(sx,sy);}
        c.save();c.translate(b.exactCenterX()-movie.width()*sx/2,b.exactCenterY()-movie.height()*sy/2);
        c.scale(sx,sy);movie.draw(c,0,0);c.restore();
        }
        if(isVisible()&&getCallback()!=null&&android.animation.ValueAnimator.areAnimatorsEnabled()){unscheduleSelf(next);scheduleSelf(next,SystemClock.uptimeMillis()+80);}
    }
    @Override public boolean setVisible(boolean visible,boolean restart){
        if(!visible)unscheduleSelf(next);
        return super.setVisible(visible,restart);
    }
}
