package com.kingplus.social;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.*;
import java.io.*;

final class KingWolf333 extends TextureView implements TextureView.SurfaceTextureListener {
    static final String KEY="Desert Wolf";
    static final int COUNT=5;
    static int index(Object key){
        if(KEY.equals(key))return COUNT+1;
        return key instanceof String?KingCosmetics.svipItem((String)key,"Ride"):0;
    }
    static boolean video(Object key){return index(key)>0;}
    private final int clip;
    private boolean repeat;
    void repeatPreview(boolean enabled){repeat=enabled;if(player!=null&&player.isPlaying())player.setLooping(enabled);}
    private MediaPlayer player;
    private Surface surface;
    private int generation;
    private static synchronized File extract(Context c,int clip)throws IOException{
        if(clip<1||clip>(COUNT+1))throw new IOException("Unknown ride");
        String path=clip==1?"ride333/stallion.mp4":"ride342/"+clip+".mp4";
        File target=new File(c.getCacheDir(),"entry342-"+clip+".mp4");
        if(target.isFile()&&target.length()>0)return target;
        File tmp=File.createTempFile("wolf",".tmp",c.getCacheDir());
        try(InputStream input=clip!=(COUNT+1)?c.getAssets().open(path):new android.util.Base64InputStream(c.getAssets().open("ride333/wolf.mp4.b64"),android.util.Base64.DEFAULT);
            OutputStream output=new FileOutputStream(tmp)){
            byte[] buffer=new byte[32768];int n;
            while((n=input.read(buffer))!=-1)output.write(buffer,0,n);
        }
        if(!tmp.renameTo(target)){tmp.delete();throw new IOException("Ride cache unavailable");}
        return target;
    }
    KingWolf333(Context c,String key){super(c);clip=index(key);setOpaque(false);setAlpha(0);setSurfaceTextureListener(this);}
    private void close(){
        generation++;animate().cancel();
        if(player!=null){player.release();player=null;}
        if(surface!=null){surface.release();surface=null;}
    }
    public void onSurfaceTextureAvailable(SurfaceTexture st,int w,int h){
        close();setAlpha(0);int run=generation;
        new Thread(()->{
            try{
                File f=extract(getContext().getApplicationContext(),clip);
                post(()->{
                    if(run!=generation||!isAvailable()||!isAttachedToWindow())return;
                    try{
                        surface=new Surface(st);player=new MediaPlayer();player.setSurface(surface);
                        player.setVolume(0,0);player.setDataSource(f.getPath());
                        player.setOnPreparedListener(mp->{if(run==generation){mp.setLooping(repeat);mp.start();animate().alpha(1).setDuration(220).start();}});
                        player.setOnCompletionListener(mp->{if(run==generation)animate().alpha(0).setDuration(250).start();});
                        player.setOnErrorListener((mp,a,b)->{if(run==generation)close();return true;});
                        player.prepareAsync();
                    }catch(Exception e){close();}
                });
            }catch(IOException e){android.util.Log.w("KingWolf","Clip unavailable",e);}
        },"wolf-clip").start();
    }
    public boolean onSurfaceTextureDestroyed(SurfaceTexture st){close();return true;}
    public void onSurfaceTextureUpdated(SurfaceTexture st){}
    public void onSurfaceTextureSizeChanged(SurfaceTexture st,int w,int h){}
    @Override protected void onDetachedFromWindow(){close();super.onDetachedFromWindow();}
}
