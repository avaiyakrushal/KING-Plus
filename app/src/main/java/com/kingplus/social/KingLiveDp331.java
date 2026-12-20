package com.kingplus.social;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.media.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import com.google.firebase.storage.*;
import com.google.android.gms.tasks.Tasks;
import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;

final class KingLiveDp331 extends ImageView {
    private static final int PICK=18331, MAX=8*1024*1024;
    private static final String FIELD="liveDp331";
    private static final ExecutorService worker=Executors.newFixedThreadPool(2);
    private static final android.util.LruCache<String,Bitmap[]> cache=new android.util.LruCache<>(6);
    private static String picking;
    private static String current(){
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();return u==null?"":u.getUid();
    }
    static int vip(DocumentSnapshot d){
        if(d==null||!d.exists()||d.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites())return -1;
        Object v=d.get("vipLevel"),n=d.get("nobleLevel"),r=d.get("rechargeTotal");
        if(!(v instanceof Long&&n instanceof Long&&r instanceof Long))return -1;
        long a=(Long)v,b=(Long)n;
        return a>=0&&a<=30&&b>=0&&b<=10&&KingPrestigeIdentity9988.allowedVerifiedPublic((int)a,(int)b,(Long)r)?(int)a:-1;
    }
    static DocumentReference profile(String uid){return FirebaseFirestore.getInstance().document("public_profiles/"+uid);}
    static DocumentReference tier(String uid){return FirebaseFirestore.getInstance().document("king_public_prestige/"+uid);}
    static StorageReference file(String uid,String key){
        return FirebaseStorage.getInstance().getReference().child("chat_media/"+uid+"/profile_videos/"+key);
    }
    static boolean valid(String key){return key!=null&&key.matches("dp_[a-f0-9-]{36}[.]mp4");}
    static void note(Activity a,String msg){a.runOnUiThread(()->Toast.makeText(a,msg,Toast.LENGTH_LONG).show());}
    static void manage(Activity a){
        String id=current();if(id.isEmpty()){note(a,"Sign in first");return;}
        new AlertDialog.Builder(a).setTitle("Live DP  •  VIP 20+")
            .setMessage("Choose a short video up to 5 seconds and 8 MB. Your silent loop is visible to other members. Your photo stays saved.")
            .setPositiveButton("Choose video",(d,w)->tier(id).get(Source.SERVER).addOnCompleteListener(a,t->{
                if(!id.equals(current()))return;
                if(!t.isSuccessful()){note(a,"Unable to check VIP. Try again online.");return;}
                if(vip(t.getResult())<20){note(a,"Live DP unlocks at VIP 20");return;}
                picking=id;
                try{a.startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("video/*"),PICK);}
                catch(Exception ex){picking=null;note(a,"Video picker unavailable");}
            })).setNeutralButton("Use photo",(d,w)->worker.execute(()->publish(a,id,null)))
            .setNegativeButton("Cancel",null).show();
    }
    static boolean result(Activity a,int req,int code,Intent data){
        if(req!=PICK)return false;
        String id=picking;picking=null;
        if(code==Activity.RESULT_OK&&data!=null&&data.getData()!=null){
            Uri u=data.getData();
            if(!current().equals(id)||!"content".equals(u.getScheme())){note(a,"Please select the video again.");return true;}
            note(a,"Preparing Live DP…");worker.execute(()->publish(a,id,u));
        }
        return true;
    }
    static void publish(Activity a,String id,Uri uri){
        File temp=null;StorageReference upload=null;boolean committing=false;
        try{
            if(!id.equals(current()))return;
            String key=uri==null?"":"dp_"+UUID.randomUUID()+".mp4";
            if(uri!=null){
                temp=File.createTempFile("live",".mp4",a.getCacheDir());
                silentCopy(a,uri,temp);
                if(!id.equals(current())||vip(Tasks.await(tier(id).get(Source.SERVER)))<20){note(a,"VIP 20 verification required");return;}
                upload=file(id,key);
                Tasks.await(upload.putFile(Uri.fromFile(temp),new StorageMetadata.Builder().setContentType("video/mp4").build()));
            }
            committing=true;
            String old=Tasks.await(FirebaseFirestore.getInstance().runTransaction(tx->{
                DocumentSnapshot p=tx.get(profile(id));
                if(!id.equals(current())||(!key.isEmpty()&&vip(tx.get(tier(id)))<20))throw new IllegalStateException();
                tx.update(profile(id),FIELD,key);
                return p.get(FIELD) instanceof String?p.getString(FIELD):"";
            }));
            note(a,key.isEmpty()?"Photo restored":"Live DP saved");
            if(valid(old)){cache.remove(id+"/"+old);file(id,old).delete();}
        }catch(Exception e){
            if(upload!=null&&!committing)upload.delete();
            note(a,e instanceof IOException?"Choose a supported clip up to 5 seconds and 8 MB":"Could not save Live DP. Check VIP and connection.");
        }finally{if(temp!=null)temp.delete();}
    }
    // Remux just the video track. Audio and location metadata never leave the device.
    static void silentCopy(Context c,Uri uri,File out)throws Exception{
        MediaExtractor ex=new MediaExtractor();MediaMuxer mux=null;
        try{
            ex.setDataSource(c,uri,null);
            int i=0;while(i<ex.getTrackCount()&&!ex.getTrackFormat(i).getString(MediaFormat.KEY_MIME).startsWith("video/"))i++;
            if(i==ex.getTrackCount())throw new IOException();
            MediaFormat f=ex.getTrackFormat(i);
            if(!f.containsKey(MediaFormat.KEY_DURATION)||f.getLong(MediaFormat.KEY_DURATION)>5000000L||
                (long)f.getInteger("width")*f.getInteger("height")>4096L*2160)throw new IOException();
            ex.selectTrack(i);mux=new MediaMuxer(out.getPath(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
            if(f.containsKey(MediaFormat.KEY_ROTATION))mux.setOrientationHint(f.getInteger(MediaFormat.KEY_ROTATION));
            int track=mux.addTrack(f);mux.start();ByteBuffer buf=ByteBuffer.allocateDirect(MAX);
            MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();int total=0,count=0;
            while(true){
                buf.clear();int bytes=ex.readSampleData(buf,0);if(bytes<0)break;
                if((total+=bytes)>MAX||++count>1200||ex.getSampleTime()>5000000L)throw new IOException();
                info.set(0,bytes,ex.getSampleTime(),ex.getSampleFlags()&MediaExtractor.SAMPLE_FLAG_SYNC);
                mux.writeSampleData(track,buf,info);if(!ex.advance())break;
            }
            mux.stop();if(count<2||out.length()>MAX)throw new IOException();
        }finally{ex.release();if(mux!=null)mux.release();}
    }
    private String key="",active="";
    private boolean allowed;
    private volatile int ticket;
    private Bitmap[] frames;
    private final String uid;
    static void bind(FrameLayout box,String uid){
        if(KingDocumentId10036.valid(uid))box.addView(new KingLiveDp331(box.getContext(),uid),new FrameLayout.LayoutParams(-1,-1));
    }
    private KingLiveDp331(Context c,String id){
        super(c);uid=id;setScaleType(ScaleType.CENTER_CROP);KingCrop247.round(this);
        KingLive247.watch(this,"public_profiles/"+uid,p->{key=p!=null&&p.get(FIELD) instanceof String?p.getString(FIELD):"";refresh();});
        KingLive247.watch(this,"king_public_prestige/"+uid,d->{allowed=vip(d)>=20;refresh();});
    }
    private void refresh(){
        String path=allowed&&valid(key)?uid+"/"+key:"";
        if(path.equals(active))return;
        active=path;int token=++ticket;frames=null;setImageDrawable(null);
        if(path.isEmpty())return;
        String clip=key;Context ctx=getContext().getApplicationContext();
        worker.execute(()->{
            if(ticket!=token)return;
            Bitmap[] hit=cache.get(path);
            if(hit==null){
                File tmp=null;MediaMetadataRetriever m=new MediaMetadataRetriever();
                try{
                    byte[] bytes=Tasks.await(file(uid,clip).getBytes(MAX));
                    if(ticket!=token)return;
                    tmp=File.createTempFile("loop",".mp4",ctx.getCacheDir());
                    try(FileOutputStream o=new FileOutputStream(tmp)){o.write(bytes);}
                    m.setDataSource(tmp.getPath());
                    int duration=Integer.parseInt(m.extractMetadata(9)),w=Integer.parseInt(m.extractMetadata(18)),h=Integer.parseInt(m.extractMetadata(19));
                    if(duration<=0||duration>5100||w<1||h<1||(long)w*h>4096L*2160)return;
                    int n=Math.min(50,Math.max(2,duration/100));hit=new Bitmap[n];
                    for(int i=0;i<n;i++){
                        if(token!=ticket)return;
                        long us=duration*1000L*i/n;
                        Bitmap b=android.os.Build.VERSION.SDK_INT>=27?m.getScaledFrameAtTime(us,MediaMetadataRetriever.OPTION_CLOSEST,320,320):m.getFrameAtTime(us,MediaMetadataRetriever.OPTION_CLOSEST);
                        if(b==null)return;
                        hit[i]=android.media.ThumbnailUtils.extractThumbnail(b,128,128,android.media.ThumbnailUtils.OPTIONS_RECYCLE_INPUT);
                    }
                    cache.put(path,hit);
                }catch(Exception e){return;}finally{try{m.release();}catch(Exception ignored){}if(tmp!=null)tmp.delete();}
            }
            Bitmap[] ready=hit;
            post(()->{if(token==ticket&&isAttachedToWindow()){frames=ready;invalidate();}});
        });
    }
    @Override protected void onDraw(Canvas c){
        if(frames==null)return;
        Bitmap b=frames[(int)((android.os.SystemClock.uptimeMillis()/100)%frames.length)];
        float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y);
        Path circle=new Path();circle.addCircle(x,y,r,Path.Direction.CW);c.save();c.clipPath(circle);
        c.drawBitmap(b,null,new RectF(x-r,y-r,x+r,y+r),new Paint(Paint.FILTER_BITMAP_FLAG));c.restore();
        postInvalidateDelayed(100);
    }
    @Override protected void onDetachedFromWindow(){++ticket;active=key="";allowed=false;frames=null;super.onDetachedFromWindow();}
}
