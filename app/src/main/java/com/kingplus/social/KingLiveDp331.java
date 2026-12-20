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
    static DocumentReference registry(){return FirebaseFirestore.getInstance().document("king_vip_number_registry/000001");}
    static boolean owner(DocumentSnapshot d,String uid){
        return d!=null&&d.exists()&&!d.getMetadata().isFromCache()&&!d.getMetadata().hasPendingWrites()
            &&"000001".equals(d.get("number"))&&Boolean.TRUE.equals(d.get("reservedForOwner"))&&uid.equals(d.get("uid"));
    }
    static final String DATA="liveFrames333";
    static final String VERSION="liveRevision333";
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
    static DocumentReference grant(String uid){return FirebaseFirestore.getInstance().document("king_vip_identity_grants/"+uid);}
    private static String synced337="";
    private static long last337;
    static void sync337(String uid,long amount){
        if(uid==null||!uid.equals(current())||amount==0)return;
        String key=uid+"/"+amount;
        long now=android.os.SystemClock.elapsedRealtime();
        if(key.equals(synced337)&&now-last337<60000)return;
        synced337=key;last337=now;
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("syncMyVip337").call()
            .addOnFailureListener(e->{if(key.equals(synced337))synced337="";});
    }
    static void choose(Activity a,Runnable photo){
        String id=current();if(id.isEmpty()){note(a,"Sign in first");return;}
        com.google.android.gms.tasks.Task<DocumentSnapshot> rank=tier(id).get(Source.SERVER),reg=registry().get(Source.SERVER),g=grant(id).get(Source.SERVER);
        Tasks.whenAllComplete(rank,reg,g).addOnCompleteListener(a,t->{
            if(!id.equals(current())||a.isFinishing()||a.isDestroyed())return;
            if(!(rank.isSuccessful()&&vip(rank.getResult())>=20)&&!(reg.isSuccessful()&&owner(reg.getResult(),id))&&!(g.isSuccessful()&&KingWear316.owner(g.getResult(),id))){
                photo.run();return;
            }
            new AlertDialog.Builder(a).setTitle("Change profile photo")
                .setItems(new String[]{"Photo from gallery","GIF from gallery","Video from gallery · first 8 seconds, muted","Restore previous photo"},(dialog,which)->{
                    if(!id.equals(current()))return;
                    if(which==0){photo.run();return;}
                    if(which==3){worker.execute(()->publish(a,id,null));return;}
                    String type=which==1?"image/gif":"video/*";
                    picking=id;
                    for(String action:new String[]{android.os.Build.VERSION.SDK_INT>=33?android.provider.MediaStore.ACTION_PICK_IMAGES:Intent.ACTION_GET_CONTENT,Intent.ACTION_OPEN_DOCUMENT}){
                        try{
                            a.startActivityForResult(new Intent(action).setType(type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),PICK);return;
                        }catch(ActivityNotFoundException|SecurityException|IllegalArgumentException ignored){}
                    }
                    picking=null;note(a,"Gallery unavailable");
                }).setNegativeButton("Cancel",null).show();
        });
    }
    static boolean result(Activity a,int req,int code,Intent data){
        if(req!=PICK)return false;
        String id=picking;picking=null;
        if(code==Activity.RESULT_OK&&data!=null&&data.getData()!=null){
            Uri u=data.getData();
            if(!current().equals(id)||!"content".equals(u.getScheme())){note(a,"Please select the video again.");return true;}
            note(a,"Preparing profile photo…");worker.execute(()->publish(a,id,u));
        }
        return true;
    }
    static void publish(Activity a,String id,Uri uri){
        try{
            if(!id.equals(current()))return;
            Blob data=uri==null?null:encode(a,uri);
            String revision=data==null?"":UUID.randomUUID().toString();
            String old=Tasks.await(FirebaseFirestore.getInstance().runTransaction(tx->{
                DocumentSnapshot p=tx.get(profile(id));
                if(!id.equals(current()))throw new IllegalStateException();
                if(data!=null&&vip(tx.get(tier(id)))<20&&!owner(tx.get(registry()),id)&&!KingWear316.owner(tx.get(grant(id)),id))throw new IllegalStateException();
                Map<String,Object> fields=new HashMap<>();
                fields.put("uid",id);fields.put(FIELD,"");fields.put(VERSION,revision);
                fields.put(DATA,data==null?FieldValue.delete():data);
                tx.set(profile(id),fields,SetOptions.merge());
                return p.get(FIELD) instanceof String?p.getString(FIELD):"";
            }));
            note(a,data==null?"Photo restored":"Profile photo saved");
            if(valid(old)){cache.remove(id+"/"+old);file(id,old).delete();}
        }catch(Exception e){
            note(a,e instanceof java.util.concurrent.ExecutionException?"Profile could not sync. Check connection and VIP status.":"Cannot read this file. Try a smaller GIF or video.");
        }
    }
    // Compact silent loop, independent of Storage upload permissions or device MP4 codecs on playback.
    static Blob encode(Context c,Uri uri)throws Exception{
        List<Bitmap> images=new ArrayList<>();
        try(InputStream raw=c.getContentResolver().openInputStream(uri)){
            if(raw==null)throw new IOException();
            DataInputStream input=new DataInputStream(raw);
            byte[] header=new byte[10];input.readFully(header);
            if(header[0]=='G'&&header[1]=='I'&&header[2]=='F'){
                int w=(header[6]&255)+256*(header[7]&255),h=(header[8]&255)+256*(header[9]&255);
                if(w<1||h<1||w>2048||h>2048)throw new IOException();
                ByteArrayOutputStream buf=new ByteArrayOutputStream();buf.write(header);
                byte[] chunk=new byte[16384];
                for(int len;(len=input.read(chunk))!=-1;){
                    if(buf.size()+len>16*1024*1024)throw new IOException();
                    buf.write(chunk,0,len);
                }
                byte[] gif=buf.toByteArray();
                Movie movie=Movie.decodeByteArray(gif,0,gif.length);
                if(movie==null||movie.duration()<=0)throw new IOException();
                float scale=144f/Math.min(w,h);
                int count=Math.max(2,Math.min(64,Math.round(movie.duration()/125f)));
                for(int i=0;i<count;i++){
                    Bitmap b=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
                    Canvas canvas=new Canvas(b);canvas.drawColor(0xff231b36);
                    canvas.translate(72f,72f);canvas.scale(scale,scale);
                    movie.setTime(i*125%movie.duration());movie.draw(canvas,-w/2f,-h/2f);
                    images.add(b);
                }
            }
        }
        if(images.isEmpty()){
            MediaMetadataRetriever m=new MediaMetadataRetriever();
            try{
                m.setDataSource(c,uri);
                int duration=(int)Math.min(8000L,Long.parseLong(m.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)));
                if(duration<100)throw new IOException();
                int count=Math.max(2,Math.round(duration/125f));
                for(int i=0;i<count;i++){
                    long us=duration*1000L*i/count;
                    Bitmap b=android.os.Build.VERSION.SDK_INT>=27?m.getScaledFrameAtTime(us,MediaMetadataRetriever.OPTION_CLOSEST,384,384):m.getFrameAtTime(us,MediaMetadataRetriever.OPTION_CLOSEST);
                    if(b==null)throw new IOException();
                    images.add(android.media.ThumbnailUtils.extractThumbnail(b,144,144,android.media.ThumbnailUtils.OPTIONS_RECYCLE_INPUT));
                }
            }finally{m.release();}
        }
        int n=images.size();
        try{
            for(int quality:new int[]{78,58,38,20,10,4}){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                DataOutputStream out=new DataOutputStream(buf);out.writeInt(n);
                for(Bitmap b:images){
                    ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                    if(!b.compress(Bitmap.CompressFormat.JPEG,quality,bytes))throw new IOException();
                    out.writeInt(bytes.size());bytes.writeTo(out);
                }
                if(buf.size()<=280000)return Blob.fromBytes(buf.toByteArray());
            }
            throw new IOException();
        }finally{for(Bitmap b:images)b.recycle();}
    }
    static Bitmap[] decode(Blob data)throws IOException{
        byte[] bytes=data.toBytes();if(bytes.length>280000)throw new IOException();
        DataInputStream in=new DataInputStream(new ByteArrayInputStream(bytes));
        int n=in.readInt();if(n<2||n>64)throw new IOException();
        Bitmap[] result=new Bitmap[n];
        for(int i=0;i<n;i++){
            int len=in.readInt();if(len<1||len>in.available())throw new IOException();
            int off=bytes.length-in.available();
            BitmapFactory.Options o=new BitmapFactory.Options();o.inJustDecodeBounds=true;
            BitmapFactory.decodeByteArray(bytes,off,len,o);
            if(o.outWidth!=144||o.outHeight!=144)throw new IOException();
            result[i]=BitmapFactory.decodeByteArray(bytes,off,len);
            if(result[i]==null||in.skipBytes(len)!=len)throw new IOException();
        }
        return result;
    }
    private Blob packed;
    private boolean reserved;
    private int interval=125;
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
        KingLive247.watch(this,"public_profiles/"+uid,p->{
            packed=p!=null&&p.get(DATA) instanceof Blob?p.getBlob(DATA):null;
            String field=packed==null?FIELD:VERSION;
            key=p!=null&&p.get(field) instanceof String?p.getString(field):"";
            refresh();
        });
        KingOwner335.watch(this,uid,yes->{reserved=yes;refresh();});
        KingLive247.watch(this,"king_public_prestige/"+uid,d->{allowed=vip(d)>=20;refresh();});
    }
    private void refresh(){
        Blob local=packed;
        String path=(allowed||reserved)&&(local!=null?key.matches("[a-f0-9-]{36}"):valid(key))?uid+"/"+key:"";
        interval=local==null?100:125;
        if(path.equals(active))return;
        active=path;int token=++ticket;frames=null;setImageDrawable(null);invalidate();
        if(path.isEmpty())return;
        String clip=key;Context ctx=getContext().getApplicationContext();
        worker.execute(()->{
            if(ticket!=token)return;
            Bitmap[] hit=cache.get(path);
            if(hit==null&&local!=null){
                try{hit=decode(local);cache.put(path,hit);}catch(IOException e){return;}
            }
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
        Bitmap b=frames[(int)((android.os.SystemClock.uptimeMillis()/interval)%frames.length)];
        float x=getWidth()/2f,y=getHeight()/2f,r=Math.min(x,y);
        Path circle=new Path();circle.addCircle(x,y,r,Path.Direction.CW);c.save();c.clipPath(circle);
        c.drawBitmap(b,null,new RectF(x-r,y-r,x+r,y+r),new Paint(Paint.FILTER_BITMAP_FLAG));c.restore();
        postInvalidateDelayed(interval);
    }
    @Override protected void onDetachedFromWindow(){++ticket;active=key="";allowed=reserved=false;packed=null;frames=null;super.onDetachedFromWindow();}
}
