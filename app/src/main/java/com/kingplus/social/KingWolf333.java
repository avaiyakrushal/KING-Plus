package com.kingplus.social;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.media.MediaPlayer;
import android.view.*;
import java.io.*;

final class KingWolf333 extends TextureView implements TextureView.SurfaceTextureListener {
    static final String KEY="Desert Wolf", FIELD="cinematicRide333";
    private MediaPlayer player;
    private Surface surface;
    private int generation;
    private static synchronized File extract(Context c)throws IOException{
        File target=new File(c.getCacheDir(),"wolf333.mp4");
        if(target.isFile()&&target.length()>0)return target;
        File tmp=File.createTempFile("wolf",".tmp",c.getCacheDir());
        try(InputStream input=new android.util.Base64InputStream(c.getAssets().open("ride333/wolf.mp4.b64"),android.util.Base64.DEFAULT);
            OutputStream output=new FileOutputStream(tmp)){
            byte[] buffer=new byte[32768];int n;
            while((n=input.read(buffer))!=-1)output.write(buffer,0,n);
        }
        if(!tmp.renameTo(target))throw new IOException();
        return target;
    }
    KingWolf333(Context c){super(c);setOpaque(false);setAlpha(0);setSurfaceTextureListener(this);}
    private void close(){
        generation++;animate().cancel();
        if(player!=null){player.release();player=null;}
        if(surface!=null){surface.release();surface=null;}
    }
    public void onSurfaceTextureAvailable(SurfaceTexture st,int w,int h){
        close();int run=generation;
        new Thread(()->{
            try{
                File f=extract(getContext().getApplicationContext());
                post(()->{
                    if(run!=generation||!isAvailable()||!isAttachedToWindow())return;
                    try{
                        surface=new Surface(st);player=new MediaPlayer();player.setSurface(surface);
                        player.setVolume(0,0);player.setDataSource(f.getPath());
                        player.setOnPreparedListener(mp->{if(run==generation){mp.start();animate().alpha(1).setDuration(220).start();}});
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
