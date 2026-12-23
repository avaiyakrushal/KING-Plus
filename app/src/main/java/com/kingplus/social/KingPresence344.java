package com.kingplus.social;

import android.app.*;
import android.os.*;
import android.widget.TextView;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.UUID;

/** Only the foreground session renews its lease. A killed process expires without a final write. */
final class KingPresence344 implements Application.ActivityLifecycleCallbacks {
    private final Handler main=new Handler(Looper.getMainLooper());
    private int started;
    private volatile String session="";
    private String account="";
    private final Runnable beat=new Runnable(){
        public void run(){
            if(started==0||session.isEmpty())return;
            publish(account,session,true);
            main.postDelayed(this,45000);
        }
    };
    private final Runnable stop=()->{
        if(started!=0)return;
        main.removeCallbacks(beat);
        String old=session;session="";
        if(!old.isEmpty())publish(account,old,false);
    };
    static void install(Application app){
        KingPresence344 p=new KingPresence344();
        app.registerActivityLifecycleCallbacks(p);
        FirebaseAuth.getInstance().addAuthStateListener(auth->p.begin());
    }
    private void begin(){
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        String uid=u==null?"":u.getUid();
        if(!uid.equals(account)){main.removeCallbacks(beat);session="";account=uid;}
        if(started==0||uid.isEmpty()||!session.isEmpty())return;
        session=UUID.randomUUID().toString();
        main.post(beat);
    }
    private void publish(String uid,String token,boolean active){
        FirebaseFirestore db=FirebaseFirestore.getInstance();
        DocumentReference ref=db.collection("public_profiles").document(uid);
        db.runTransaction(tx->{
            DocumentSnapshot profile=tx.get(ref);
            FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
            if(now==null||!uid.equals(now.getUid())||!profile.exists()
                    ||!KingPublicMeVisibility9984.showOnlineStatus(profile))return null;
            if(active&&token.equals(session)){
                tx.update(ref,"onlineSession344",token,"onlineAt344",FieldValue.serverTimestamp());
            }else if(!active&&session.isEmpty()&&token.equals(profile.get("onlineSession344"))){
                tx.update(ref,"onlineSession344",FieldValue.delete(),"onlineAt344",FieldValue.delete(),"presenceKnown344",true);
            }
            return null;
        });
    }
    public void onActivityStarted(Activity a){main.removeCallbacks(stop);if(++started==1)begin();}
    public void onActivityStopped(Activity a){if(--started==0)main.postDelayed(stop,1800);}
    public void onActivityCreated(Activity a,Bundle b){}
    public void onActivityDestroyed(Activity a){}
    public void onActivityPaused(Activity a){}
    public void onActivityResumed(Activity a){}
    public void onActivitySaveInstanceState(Activity a,Bundle b){}

    static void bind(TextView label,String uid){
        if(!KingDocumentId10036.valid(uid))return;
        Runnable expire=()->paint(label,false);
        KingLive247.watch(label,"public_profiles/"+uid,d->{
            label.removeCallbacks(expire);
            label.setText("");
            if(d==null||!KingPublicMeVisibility9984.showOnlineStatus(d))return;
            Object stamp=d.get("onlineAt344");
            if(!(stamp instanceof com.google.firebase.Timestamp)){
                if(Boolean.TRUE.equals(d.get("presenceKnown344")))paint(label,false);
                return;
            }
            long age=System.currentTimeMillis()-((com.google.firebase.Timestamp)stamp).toDate().getTime();
            boolean live=age>=-30000&&age<105000;
            paint(label,live);
            if(live)label.postDelayed(expire,105000-age);
        });
        label.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(android.view.View v){}
            public void onViewDetachedFromWindow(android.view.View v){v.removeCallbacks(expire);label.setText("");}
        });
    }
    private static void paint(TextView label,boolean live){
        label.setText(live?"● Live":"○ Offline");
        label.setTextColor(live?0xff08774d:0xff756a80);
    }
}
