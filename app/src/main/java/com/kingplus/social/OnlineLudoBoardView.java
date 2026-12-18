package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import java.util.List;
import java.util.Map;

/** Shared board for local and server matches. Numbered controls also work without precise taps. */
public final class OnlineLudoBoardView extends View {
    private static final int[] COLORS={0xffff5b67,0xff4aa8ff,0xffffc646,0xff52cf76};
    // Clockwise path; offsets 0/13/26/39 match the server's capture calculation.
    private static final int[][] TRACK={
        {1,6},{2,6},{3,6},{4,6},{5,6},{6,5},{6,4},{6,3},{6,2},{6,1},{6,0},{7,0},{8,0},
        {8,1},{8,2},{8,3},{8,4},{8,5},{9,6},{10,6},{11,6},{12,6},{13,6},{14,6},{14,7},{14,8},
        {13,8},{12,8},{11,8},{10,8},{9,8},{8,9},{8,10},{8,11},{8,12},{8,13},{8,14},{7,14},{6,14},
        {6,13},{6,12},{6,11},{6,10},{6,9},{5,8},{4,8},{3,8},{2,8},{1,8},{0,8},{0,7},{0,6}};
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private Map<String,Object> state;
    private final float[] centersX=new float[16],centersY=new float[16];
    private int dieSeat=-1,pressed=-1,walk=-1,walkFrom,walkTo;
    private long walkedAt,rollingUntil;
    private int roller=-1,pressedRevision=-1;
    private final int[] occupancy=new int[72],slot=new int[72];
    private final String[] labels={"Red","Blue","Yellow","Green"};
    private int cell(int seat,int pos){
        if(pos<0||pos>=56)return -1;
        return pos<=50?(13*seat+pos)%52:52+seat*5+pos-51;
    }
    private void point(Canvas c,int seat,int pos,float u){
        if(pos<0||pos>56)return;
        float x,y;
        if(pos==56){x=7.5f+(seat==0?-1:seat==2?1:0);y=7.5f+(seat==1?-1:seat==3?1:0);}
        else{
            int i=cell(seat,pos);
            float[] lane=i>=52?home(seat,pos-51):null;
            x=.5f+(lane==null?TRACK[i][0]:lane[0]);
            y=.5f+(lane==null?TRACK[i][1]:lane[1]);
        }
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(.09f*u);paint.setColor(0xff32254a);
        c.drawCircle(x*u,y*u,.41f*u,paint);paint.setStrokeWidth(.06f*u);paint.setColor(0xffffdc43);
        c.drawCircle(x*u,y*u,.41f*u,paint);
    }
    void resetDice(){java.util.Arrays.fill(faces,1);walk=roller=pressed=-1;rollingUntil=0;invalidate();}
    void animateRoll(int seat){roller=seat;rollingUntil=android.os.SystemClock.uptimeMillis()+335;invalidate();}
    private Runnable roll253;
    private final int[] faces={1,1,1,1};
    void setRoll253(int seat,Runnable roll){dieSeat=seat;roll253=roll;invalidate();}
    void face253(int seat,int value){
        if(seat>=0&&seat<4&&value>=1&&value<=6){faces[seat]=value;invalidate();}
    }
    private int corner253(float x,float y){
        float u=getWidth()/15f;
        if(u<=0)return -1;
        for(int k=0;k<4;k++)if(Math.abs(x/u-(k==0||k==3?3:12))<.78f&&Math.abs(y/u-(k<2?3:12))<.78f)return k;
        return -1;
    }
    private void dice253(Canvas c,int seat,float x,float y,float u,boolean active){
        long now=android.os.SystemClock.uptimeMillis();
        boolean rolling=(seat==roller&&now<rollingUntil)||(active&&"resolve".equals(state.get("phase")));
        int face=rolling?1+(int)((now/65)%6):faces[seat];
        if(rolling)postInvalidateOnAnimation();
        paint.setStyle(Paint.Style.FILL);paint.setColor(active?0xffffcd43:0x88000000);
        c.drawRoundRect(x-.69f*u,y-.69f*u,x+.69f*u,y+.72f*u,u*.24f,u*.24f,paint);
        paint.setColor(active?0xffffffff:0xffeeeaf0);
        c.drawRoundRect(x-.58f*u,y-.60f*u,x+.58f*u,y+.56f*u,u*.18f,u*.18f,paint);
        paint.setColor(0xff20172a);
        for(int a=-1;a<=1;a++)for(int b=-1;b<=1;b++){
            if((a==0&&b==0&&face%2==1)||(a!=0&&((a==b&&face>=2)||(a==-b&&face>=4)||(b==0&&face==6))))
                c.drawCircle(x+a*u*.32f,y+b*u*.32f,u*.105f,paint);
        }
    }
    private int movableSeat=-1,movableMask=0,touchRevision=-1;
    private java.util.function.IntConsumer moveAction;
    public void setMoveActions(int seat,int mask,java.util.function.IntConsumer action){
        movableSeat=seat;movableMask=mask;moveAction=action;invalidate();
    }
    @Override public boolean onTouchEvent(android.view.MotionEvent event){
        int action=event.getActionMasked();
        if(action==android.view.MotionEvent.ACTION_DOWN){
            if(android.os.SystemClock.uptimeMillis()<rollingUntil){pressed=-1;touchRevision=Integer.MIN_VALUE;return true;}
            pressedRevision=state==null?-1:n(state.get("revision"),-1);pressed=corner253(event.getX(),event.getY());
            if(pressed>=0)return true;
        }
        if(pressed>=0){
            int k=pressed;
            if(action==android.view.MotionEvent.ACTION_CANCEL)pressed=-1;
            if(action==android.view.MotionEvent.ACTION_UP){
                pressed=-1;
                if(state!=null&&pressedRevision==n(state.get("revision"),-1)&&k==dieSeat&&roll253!=null&&corner253(event.getX(),event.getY())==k){
                    performClick();animateRoll(k);roll253.run();invalidate();
                }
            }
            return true;
        }
        if(movableMask==0||moveAction==null||state==null)return false;
        if(event.getActionMasked()==android.view.MotionEvent.ACTION_DOWN){
            touchRevision=n(state.get("revision"),-1);return true;
        }
        if(event.getActionMasked()==android.view.MotionEvent.ACTION_UP){
            if(touchRevision!=n(state.get("revision"),-1)||movableSeat<0||movableSeat>3)return true;
            float radius=getWidth()/15f*.48f;
            int selected=-1,count=0;float nearest=radius*radius;
            for(int k=0;k<4;k++){
                if((movableMask&(1<<k))==0)continue;
                int index=movableSeat*4+k;
                float dx=event.getX()-centersX[index],dy=event.getY()-centersY[index];
                float dist=dx*dx+dy*dy;if(dist<nearest){nearest=dist;selected=k;count=1;}else if(dist==nearest&&selected>=0)count++;
            }
            if(count==1&&selected>=0){performClick();moveAction.accept(selected);}
            else if(count>1)android.widget.Toast.makeText(getContext(),"Pieces overlap • choose the numbered piece below",android.widget.Toast.LENGTH_SHORT).show();
            return true;
        }
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    public OnlineLudoBoardView(Context context){super(context);setContentDescription("Ludo board. Tap a highlighted piece or use the numbered buttons below to move.");}
    public void setState(Map<String,Object> value){
        if(value==null||state!=null&&(!java.util.Objects.equals(state.get("code"),value.get("code"))||"lobby".equals(value.get("phase"))))resetDice();
        if(value!=null&&"move".equals(value.get("phase")))face253(n(value.get("turn"),0),n(value.get("dice"),0));
        if(state!=null&&value!=null){
            int last=n(state.get("turn"),0);
            if("resolve".equals(state.get("phase")))
                face253(last,n(value.get("dice"),0));
            Object a=state.get("pieces"),b=value.get("pieces");
            if(a instanceof List&&b instanceof List){
                for(int j=0;j<Math.min(16,Math.min(((List<?>)a).size(),((List<?>)b).size()));j++){
                    int from=n(((List<?>)a).get(j),-1),to=n(((List<?>)b).get(j),-1);
                    if((from>=0&&to>from&&to-from<=6)||(from==-1&&to==0)){walk=j;walkFrom=from;walkTo=to;walkedAt=android.os.SystemClock.uptimeMillis();break;}
                }
            }
        }
        state=value;invalidate();
    }
    @Override protected void onMeasure(int w,int h){int size=MeasureSpec.getSize(w);setMeasuredDimension(size,size);}
    private int n(Object v,int fallback){return v instanceof Number?((Number)v).intValue():fallback;}
    private void rect(Canvas c,float x,float y,float w,float h,int color){paint.setColor(color);paint.setStyle(Paint.Style.FILL);c.drawRect(x,y,x+w,y+h,paint);}
    private void text(Canvas c,String value,float x,float y,float size,int color){paint.setColor(color);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(size);paint.setStyle(Paint.Style.FILL);c.drawText(value,x,y-(paint.ascent()+paint.descent())/2,paint);}
    @Override protected void onDraw(Canvas c){super.onDraw(c);float u=getWidth()/15f;rect(c,0,0,getWidth(),getHeight(),0xffeee9f6);
        int[][] corners={{0,0},{9,0},{9,9},{0,9}};
        for(int seat=0;seat<4;seat++){int x=corners[seat][0],y=corners[seat][1];rect(c,x*u,y*u,6*u,6*u,COLORS[seat]);paint.setColor(0xfffbf8ff);c.drawRoundRect((x+.9f)*u,(y+.9f)*u,(x+5.1f)*u,(y+5.1f)*u,.6f*u,.6f*u,paint);}
        for(int square=0;square<52;square++){int[] p=TRACK[square];int color=square%13==0?COLORS[square/13]:Color.WHITE;rect(c,p[0]*u,p[1]*u,u,u,color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(u*.025f);paint.setColor(0xffb9adc8);c.drawRect(p[0]*u,p[1]*u,(p[0]+1)*u,(p[1]+1)*u,paint);if(square%13==8||square%13==0)text(c,"★",(p[0]+.5f)*u,(p[1]+.5f)*u,u*.76f,0xff39284d);}
        for(int seat=0;seat<4;seat++)for(int k=0;k<5;k++){float[] p=home(seat,k);rect(c,p[0]*u,p[1]*u,u,u,COLORS[seat]);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(u*.025f);paint.setColor(0xffeee9f6);c.drawRect(p[0]*u,p[1]*u,(p[0]+1)*u,(p[1]+1)*u,paint);}
        int[][] edges={{6,6,6,9},{6,6,9,6},{9,6,9,9},{6,9,9,9}};
        for(int seat=0;seat<4;seat++){Path p=new Path();p.moveTo(7.5f*u,7.5f*u);p.lineTo(edges[seat][0]*u,edges[seat][1]*u);p.lineTo(edges[seat][2]*u,edges[seat][3]*u);p.close();paint.setColor(COLORS[seat]);paint.setStyle(Paint.Style.FILL);c.drawPath(p,paint);}
        text(c,"♛",7.5f*u,7.5f*u,u*.7f,0xff4b304e);
        if(state==null||u<=0)return;Object raw=state.get("pieces");if(!(raw instanceof List))return;List<?> pieces=(List<?>)raw;int capacity=n(state.get("capacity"),4),turn=n(state.get("turn"),0);
        java.util.Arrays.fill(occupancy,0);java.util.Arrays.fill(slot,0);
        int die=n(state.get("dice"),0);
        for(int j=0;j<Math.min(16,pieces.size());j++){
            int pos=n(pieces.get(j),-1),id=cell(j/4,pos);
            if(id>=0)occupancy[id]++;
            if(j/4==movableSeat&&(movableMask&(1<<(j%4)))!=0&&die>0)point(c,j/4,pos<0?0:pos+die,u);
        }
        String[] arrows={"→","↓","←","↑"};
        for(int seat=0;seat<4;seat++){
            float[] lane=home(seat,2);
            text(c,arrows[seat],(lane[0]+.5f)*u,(lane[1]+.5f)*u,u*.86f,0xff22253d);
        }
        for(int seat=0;seat<4;seat++){if(capacity==2&&(seat==1||seat==3))continue;int cx=corners[seat][0],cy=corners[seat][1];
            int finished=0;
            for(int j=0;j<4;j++)if(seat*4+j<pieces.size()&&n(pieces.get(seat*4+j),-1)==56)finished++;
            String title=labels[seat];
            Object names=state.get("names");
            if(names instanceof List&&seat<((List<?>)names).size()){
                Object name=((List<?>)names).get(seat);
                if(name instanceof String&&!((String)name).trim().isEmpty())title=((String)name).trim();
            }
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);paint.setTextSize(.52f*u);
            title=android.text.TextUtils.ellipsize(title,new android.text.TextPaint(paint),4.95f*u,android.text.TextUtils.TruncateAt.END).toString();
            text(c,title,(cx+3)*u,(cy+.44f)*u,.52f*u,0xff101930);
            text(c,(seat==turn?"▶  ":"")+finished+" / 4  HOME",(cx+3)*u,(cy+5.55f)*u,.43f*u,0xff101930);
            if(seat==turn){paint.setStyle(Paint.Style.STROKE);paint.setColor(0xfffff6b2);paint.setStrokeWidth(u*.11f);c.drawRoundRect((cx+.1f)*u,(cy+.1f)*u,(cx+5.9f)*u,(cy+5.9f)*u,.25f*u,.25f*u,paint);}
            dice253(c,seat,(cx+3)*u,(cy+3)*u,u,turn==seat);
            for(int k=0;k<4;k++){
            paint.setStyle(Paint.Style.FILL);paint.setColor(COLORS[seat]);paint.setAlpha(68);
            c.drawCircle((cx+2+(k%2)*2)*u,(cy+2+(k/2)*2)*u,u*.57f,paint);paint.setAlpha(255);
            int index=seat*4+k,pos=index<pieces.size()?n(pieces.get(index),-1):-1;float x,y;
            if(index==walk&&pos==walkTo){int step=(int)((android.os.SystemClock.uptimeMillis()-walkedAt)/95);if(step<walkTo-walkFrom){pos=walkFrom+step;postInvalidateOnAnimation();}else walk=-1;}
            if(pos<0){x=corners[seat][0]+2f+(k%2)*2;y=corners[seat][1]+2f+(k/2)*2;}
            else if(pos>=56){x=7.5f+(seat==0?-1:seat==2?1:0);y=7.5f+(seat==1?-1:seat==3?1:0);}
            else {float[] p=pos<=50?new float[]{TRACK[(seat*13+pos)%52][0],TRACK[(seat*13+pos)%52][1]}:home(seat,pos-51);x=p[0]+.5f;y=p[1]+.5f;}
            int cell=cell(seat,pos),count=cell<0?1:occupancy[cell];
            float scale=1;
            if(pos>=56||count>1){
                int order=pos>=56?k:slot[cell]++;
                int grid=count>9?4:count>4?3:2;
                x+=((order%grid+.5f)/grid-.5f);y+=((order/grid+.5f)/grid-.5f);
                scale=1f/grid;
            }
            c.save();c.scale(scale,scale,x*u,y*u);
            centersX[index]=x*u;centersY[index]=y*u;
            boolean eligible=seat==movableSeat&&(movableMask&(1<<k))!=0;
            paint.setStyle(Paint.Style.FILL);paint.setColor(0x40000000);c.drawCircle(x*u,y*u+u*.09f,u*.35f,paint);
            if(eligible){paint.setColor(0xff39243b);c.drawCircle(x*u,y*u,u*.55f,paint);paint.setColor(0xffffe77c);c.drawCircle(x*u,y*u,u*.5f,paint);}
            paint.setColor(0xff39243b);c.drawOval((x-.39f)*u,(y+.06f)*u,(x+.39f)*u,(y+.4f)*u,paint);
            paint.setColor(COLORS[seat]);c.drawOval((x-.36f)*u,(y+.02f)*u,(x+.36f)*u,(y+.32f)*u,paint);
            y-=.12f;
            paint.setShader(new android.graphics.RadialGradient(x*u-u*.1f,y*u-u*.14f,u*.65f,new int[]{0xfffafafa,COLORS[seat],0xff39243b},new float[]{0f,.36f,1f},android.graphics.Shader.TileMode.CLAMP));
            c.drawCircle(x*u,y*u,u*.32f,paint);paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(u*.065f);paint.setColor(seat==turn?Color.WHITE:0xff463653);c.drawCircle(x*u,y*u,u*.32f,paint);text(c,String.valueOf(k+1),x*u,y*u,u*.39f,Color.BLACK);c.restore();
        }}
    }
    private float[] home(int seat,int k){switch(seat){case 0:return new float[]{1+k,7};case 1:return new float[]{7,1+k};case 2:return new float[]{13-k,7};default:return new float[]{7,13-k};}}
}
