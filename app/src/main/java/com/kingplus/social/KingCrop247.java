package com.kingplus.social;
import android.graphics.*;
import android.view.*;
import android.widget.ImageView;
import java.io.ByteArrayOutputStream;
final class KingCrop247 extends ImageView {
    private final Bitmap source;
    private final Matrix transform=new Matrix();
    private final ScaleGestureDetector pinch;
    private float zoom=1,x,y,lastX,lastY;
    static void round(ImageView image){
        image.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v, Outline o){
                int w=v.getWidth(),h=v.getHeight(),s=Math.min(w,h);
                o.setOval((w-s)/2,(h-s)/2,(w-s)/2+s,(h-s)/2+s);
            }
        });
        image.setClipToOutline(true);
    }
    KingCrop247(android.content.Context context,Bitmap bitmap){
        super(context);source=bitmap;
        setScaleType(ScaleType.MATRIX);setImageBitmap(bitmap);round(this);
        pinch=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
            public boolean onScale(ScaleGestureDetector d){
                float z=Math.max(1,Math.min(6,zoom*d.getScaleFactor()));
                float fx=d.getFocusX()-getWidth()/2f,fy=d.getFocusY()-getHeight()/2f;
                x=fx+(x-fx)*z/zoom;y=fy+(y-fy)*z/zoom;zoom=z;update();return true;
            }
        });
    }
    protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);update();
    }
    private void update(){
        float w=getWidth(),h=getHeight();
        float scale=zoom*Math.max(w/source.getWidth(),h/source.getHeight());
        float dx=Math.max(0,(source.getWidth()*scale-w)/2);
        float dy=Math.max(0,(source.getHeight()*scale-h)/2);
        x=Math.max(-dx,Math.min(dx,x));y=Math.max(-dy,Math.min(dy,y));
        transform.setScale(scale,scale);transform.postTranslate(x-dx,y-dy);setImageMatrix(transform);
    }
    public boolean onTouchEvent(MotionEvent e){
        pinch.onTouchEvent(e);
        int i=e.getActionMasked()==MotionEvent.ACTION_POINTER_UP&&e.getActionIndex()==0?1:0;
        if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&e.getPointerCount()==1){
            x+=e.getX()-lastX;y+=e.getY()-lastY;update();
        }
        lastX=e.getX(i);lastY=e.getY(i);return true;
    }
    java.util.concurrent.Callable<byte[]> snapshot(){
        Matrix m=new Matrix(transform);int w=getWidth(),h=getHeight();
        return ()->{
            Bitmap result=Bitmap.createBitmap(640,640,Bitmap.Config.ARGB_8888);
            try(ByteArrayOutputStream bytes=new ByteArrayOutputStream()){
                Canvas canvas=new Canvas(result);
                canvas.scale(640f/w,640f/h);canvas.drawBitmap(source,m,new Paint(Paint.FILTER_BITMAP_FLAG));
                result.compress(Bitmap.CompressFormat.JPEG,96,bytes);
                return KingProfilePhoto10067.prepareFreeThumbnail195(bytes.toByteArray());
            }finally{result.recycle();}
        };
    }
}
