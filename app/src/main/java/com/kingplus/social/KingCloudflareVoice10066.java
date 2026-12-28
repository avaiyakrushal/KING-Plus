package com.kingplus.social;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.functions.FirebaseFunctions;
import com.google.firebase.functions.FirebaseFunctionsException;
import org.json.JSONObject;
import java.io.ByteArrayInputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Local-only audio WebRTC endpoint. Cloudflare secrets remain in the broker. */
final class KingCloudflareVoice10066 implements KingRoomVoice10066 {
    private static final String ORIGIN="https://king-voice.invalid/";
    private static final Pattern MEMBER_ID=Pattern.compile("[A-Za-z0-9_-]{1,128}");
    private static final int[] LEAVE_RETRY_DELAYS_MS={250,500,1000,2000,4000,5000};
    private final Activity activity;
    private final FrameLayout parent;
    private final String room, uid, visit;
    private final Listener listener;
    private final LevelListener levelListener;
    private final Set<String> speaking=new HashSet<>();
    private final Handler handler=new Handler(Looper.getMainLooper());
    // Cleanup must outlive removal of the WebView's callbacks.
    private final Handler leaveHandler=new Handler(Looper.getMainLooper());
    private WebView web;
    private KingDuoSignal duo;
    private boolean hearPeer;
    void selectPeer(String peer){
        duo=new KingDuoSignal(room,uid,visit,peer,()->{
            report(false,"Direct voice ended • check both seats and retry");close();
        },this::evaluate);
    }
    void hear(boolean enabled){
        hearPeer=enabled;
        if(duo!=null&&ready&&active())evaluate("KingRtc.hear("+enabled+")");
    }
    private boolean closed, ready, connected, micAllowed;
    private int seat=-1;
    private String handle;
    private final Runnable timeout=()->{report(false,"Voice connection timed out • tap to retry");close();};
    KingCloudflareVoice10066(Activity activity, FrameLayout parent, String room,
            String uid, String visit, Listener listener) {
        this(activity,parent,room,uid,visit,listener,(member,level)->{});
    }
    KingCloudflareVoice10066(Activity activity, FrameLayout parent, String room,
            String uid, String visit, Listener listener, LevelListener levelListener) {
        this.activity=activity;this.parent=parent;this.room=room;this.uid=uid;this.visit=visit;this.listener=listener;
        this.levelListener=levelListener;
    }
    private boolean active(){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !closed&&!activity.isFinishing()&&!activity.isDestroyed()&&current!=null&&uid.equals(current.getUid());
    }
    private void report(boolean connected,String message){
        if(!active())return;
        this.connected=connected;
        if(connected)handler.removeCallbacks(timeout);
        else clearLevels();
        listener.onState(connected,message);
    }
    private void clearLevels(){
        for(String member:speaking)levelListener.onVoiceLevel(member,0);
        speaking.clear();
    }
    @Override public void start(){
        if(!active()||web!=null)return;
        try {
            web=new WebView(activity);
            web.getSettings().setJavaScriptEnabled(true);
            web.getSettings().setAllowFileAccess(false);
            web.getSettings().setAllowContentAccess(false);
            web.getSettings().setMediaPlaybackRequiresUserGesture(false);
            web.getSettings().setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            web.addJavascriptInterface(new Bridge(),"KingVoice");
            web.setWebViewClient(new WebViewClient(){
                @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return true;}
                @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                    return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
                }
                @Override public void onPageFinished(WebView v,String url){
                    if(ready||!active()||!ORIGIN.equals(url))return;
                    ready=true;
                    String extra=duo==null?"":","+JSONObject.quote(duo.peer)+","+JSONObject.quote(duo.token);
                    evaluate("KingRtc.start("+JSONObject.quote(uid)+extra+")");
                    hear(hearPeer);microphone(micAllowed,seat);
                }
            });
            web.setWebChromeClient(new WebChromeClient(){
                @Override public void onPermissionRequest(PermissionRequest request){
                    handler.post(()->{
                        String[] resources=request.getResources();
                        if(active()&&micAllowed&&ORIGIN.equals(request.getOrigin().toString()+
                            (request.getOrigin().toString().endsWith("/")?"":"/"))&&resources.length==1&&
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resources[0])&&
                            activity.checkSelfPermission(Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_GRANTED)
                            request.grant(new String[]{PermissionRequest.RESOURCE_AUDIO_CAPTURE});
                        else request.deny();
                    });
                }
            });
            String script;
            try(java.io.InputStream input=activity.getAssets().open(duo==null?"king_cloudflare_voice_10066.js":"king_duo_voice.js")){
                java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
                byte[] bytes=new byte[4096];int n;
                while((n=input.read(bytes))!=-1)buffer.write(bytes,0,n);
                script=buffer.toString("UTF-8");
            }
            if(duo==null){
                try(java.io.InputStream input=activity.getAssets().open("king_duo_voice.js")){
                    java.io.ByteArrayOutputStream buffer=new java.io.ByteArrayOutputStream();
                    byte[] bytes=new byte[4096];int n;
                    while((n=input.read(bytes))!=-1)buffer.write(bytes,0,n);
                    script="(function(){"+buffer.toString("UTF-8")+"\nglobalThis.pkFactory365=createKingDuo365;})();\n"+script;
                }
            }
            parent.addView(web,new FrameLayout.LayoutParams(2,2));
            web.loadDataWithBaseURL(ORIGIN,"<!doctype html><meta name=viewport content='width=device-width'>"+
                "<meta http-equiv=Content-Security-Policy content=\"default-src 'none'; script-src 'unsafe-inline'; media-src blob:\">"+
                "<body><script>"+script+"</script>","text/html","UTF-8",null);
            handler.postDelayed(timeout,duo==null?45000:75000);
        }catch(Exception error){report(false,"Cloudflare voice unavailable • tap to retry");close();}
    }
    private void evaluate(String script){if(web!=null&&!closed)web.evaluateJavascript(script,null);}
    @Override public void microphone(boolean allowed,int seat){
        if(!allowed||this.seat!=seat)stopPK365();
        micAllowed=allowed;this.seat=seat;
        if(!allowed&&speaking.remove(uid))levelListener.onVoiceLevel(uid,0);
        if(ready&&active())evaluate("KingRtc.microphone("+allowed+","+seat+")");
    }
    @Override public void close(){
        if(closed)return;
        stopPK365();
        String leavingHandle=handle;
        handle=null;
        // JS closes media locally before the view is destroyed. The broker also validates every operation.
        if(web!=null)web.evaluateJavascript("KingRtc.close()",null);
        closed=true;connected=false;micAllowed=false;handler.removeCallbacksAndMessages(null);clearLevels();
        if(web!=null){web.removeJavascriptInterface("KingVoice");parent.removeView(web);web.destroy();web=null;}
        if(duo!=null)duo.close();else leaveWithRetry(leavingHandle,0);
    }
    private void leaveWithRetry(String leavingHandle,int attempt){
        if(leavingHandle==null)return;
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        if(current==null||!uid.equals(current.getUid()))return;
        Map<String,Object> data=new HashMap<>();data.put("action","leave");data.put("handle",leavingHandle);
        data.put("roomId",room);data.put("visit",visit);
        FirebaseFunctions.getInstance().getHttpsCallable("partyVoice").call(data)
            .addOnFailureListener(error->{
                if(attempt>=LEAVE_RETRY_DELAYS_MS.length||!(error instanceof FirebaseFunctionsException))return;
                FirebaseFunctionsException.Code code=((FirebaseFunctionsException)error).getCode();
                if(code==FirebaseFunctionsException.Code.ABORTED||code==FirebaseFunctionsException.Code.UNAVAILABLE)
                    leaveHandler.postDelayed(()->leaveWithRetry(leavingHandle,attempt+1),LEAVE_RETRY_DELAYS_MS[attempt]);
            });
    }
    private KingPK365 pk365;
    boolean sharing365(){return pk365!=null;}
    private void notice365(String text){if(active())android.widget.Toast.makeText(activity,text,android.widget.Toast.LENGTH_SHORT).show();}
    void stopPK365(){
        if(pk365==null)return;
        KingPK365 old=pk365;pk365=null;old.close();notice365("PK voice off");
    }
    void share365(String rival,String peer,String round){
        if(!active()||duo!=null||!ready||!connected||!micAllowed||peer.equals(uid)||!KingDocumentId10036.valid(peer)){
            notice365("Connect your Party microphone first");return;
        }
        if(pk365!=null)return;
        pk365=new KingPK365(room,uid,visit,rival,peer,round,this::evaluate,this::stopPK365);
        pk365.start();notice365("Waiting for both hosts to share voice");
    }
    private int effectTicket364;
    void effect364(int mode,int volume){
        if(!active()||!ready||!micAllowed||!connected||mode<0||mode>3||volume<0||volume>100)return;
        final int token=++effectTicket364;
        evaluate("KingRtc.setEffect("+token+","+mode+","+volume+"/100)");
        handler.postDelayed(()->{if(active()&&token==effectTicket364){effectTicket364++;android.widget.Toast.makeText(activity,"Voice effect not confirmed",android.widget.Toast.LENGTH_SHORT).show();}},8000);
    }
    private final class Bridge {
        @JavascriptInterface public void pkSignal(String token,String key,String target,String box){
            handler.post(()->{if(active()&&micAllowed&&pk365!=null&&pk365.token.equals(token))pk365.send(key,target,box);});
        }
        @JavascriptInterface public void pkState(String token,boolean on){
            handler.post(()->{
                if(pk365==null||!pk365.token.equals(token))return;
                if(!on||!micAllowed){stopPK365();return;}
                notice365("PK voice live • both rooms");
            });
        }
        @JavascriptInterface public void applied(int token,boolean ok){
            handler.post(()->{
                if(!active()||token!=effectTicket364)return;
                effectTicket364++;
                android.widget.Toast.makeText(activity,ok&&micAllowed?"Voice effect applied":"Voice effect unavailable",android.widget.Toast.LENGTH_SHORT).show();
            });
        }
        @JavascriptInterface public void signal(String key,String target,String box){
            handler.post(()->{if(active()&&duo!=null)duo.send(key,target,box);});
        }
        @JavascriptInterface public void state(boolean connected,String message){
            handler.post(()->{
                if(!active())return;
                report(connected,message==null?"Voice unavailable":message.substring(0,Math.min(160,message.length())));
                if(!connected)close();
            });
        }
        @JavascriptInterface public void levels(String raw){
            if(raw==null||raw.length()>8192)return;
            handler.post(()->{
                if(!active()||!connected)return;
                try {
                    JSONObject levels=new JSONObject(raw);
                    if(levels.length()>33)return;
                    java.util.Iterator<String> members=levels.keys();
                    while(members.hasNext()){
                        String member=members.next();
                        Object rawLevel=levels.opt(member);
                        if(!MEMBER_ID.matcher(member).matches()||!(rawLevel instanceof Number))continue;
                        double level=((Number)rawLevel).doubleValue();
                        if(!Double.isFinite(level)||level<0||level>1)continue;
                        if(uid.equals(member)&&!micAllowed)level=0;
                        if(level>0)speaking.add(member);
                        else if(!speaking.remove(member))continue;
                        levelListener.onVoiceLevel(member,(float)level);
                    }
                }catch(org.json.JSONException ignored){/* Media continues without malformed telemetry. */}
            });
        }
        @JavascriptInterface public void call(String id,String raw){handler.post(()->{
            if(!active()||duo!=null)return;
            try {
                JSONObject payload=new JSONObject(raw);
                Map<String,Object> data=new HashMap<>();
                java.util.Iterator<String> keys=payload.keys();
                while(keys.hasNext()){
                    String key=keys.next();Object value=payload.get(key);
                    if(value instanceof JSONObject){Map<String,Object> map=new HashMap<>();JSONObject object=(JSONObject)value;
                        java.util.Iterator<String> nested=object.keys();while(nested.hasNext()){String k=nested.next();map.put(k,object.get(k));}value=map;}
                    if(value instanceof org.json.JSONArray){java.util.List<Object> list=new java.util.ArrayList<>();org.json.JSONArray array=(org.json.JSONArray)value;
                        for(int i=0;i<array.length();i++)list.add(array.get(i));value=list;}
                    data.put(key,value);
                }
                data.put("roomId",room);data.put("visit",visit);
                if("publish".equals(data.get("action"))&&!micAllowed){reply(id,null,"Microphone consent was revoked.");return;}
                FirebaseFunctions.getInstance().getHttpsCallable("partyVoice").call(data)
                    .addOnSuccessListener(result->{
                        if("join".equals(data.get("action"))&&result.getData() instanceof Map){
                            Object value=((Map<?,?>)result.getData()).get("handle");
                            if(value instanceof String){
                                if(!active()){leaveWithRetry((String)value,0);return;}
                                handle=(String)value;
                            }
                            handler.removeCallbacks(timeout);
                        }
                        if(active())reply(id,result.getData(),null);
                    })
                    .addOnFailureListener(error->{
                        if(!active())return;
                        if("join".equals(data.get("action"))&&error instanceof FirebaseFunctionsException&&
                            ((FirebaseFunctionsException)error).getCode()==FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED){
                            reply(id,null,"Previous room voice connection is still closing • tap to retry","resource-exhausted");
                        }else reply(id,null,"Cloudflare voice setup or connection is unavailable.");
                    });
            }catch(Exception error){reply(id,null,"Voice request is invalid.");}
        });}
    }
    private void reply(String id,Object result,String error){
        reply(id,result,error,null);
    }
    private void reply(String id,Object result,String error,String code){
        if(!active())return;
        String json="null";
        if(result instanceof Map)json=new JSONObject((Map<?,?>)result).toString();
        evaluate("KingRtc.reply("+JSONObject.quote(id)+","+json+","+(error==null?"null":JSONObject.quote(error))+
            ","+(code==null?"null":JSONObject.quote(code))+")");
    }
}
