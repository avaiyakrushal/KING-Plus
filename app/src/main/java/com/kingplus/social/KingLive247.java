package com.kingplus.social;
import android.view.View;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.function.Consumer;

/** One listener per visible view. Invalidate callbacks before releasing either subscription. */
final class KingLive247 implements View.OnAttachStateChangeListener {
    private final String account;
    private final View anchor;
    private final DocumentReference ref;
    private final Consumer<DocumentSnapshot> render;
    private ListenerRegistration registration;
    private FirebaseAuth.AuthStateListener authWatch;
    private int ticket;
    static void watch(View v,String path,Consumer<DocumentSnapshot> callback){
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        if(u==null||v==null)return;
        new KingLive247(v,path,u.getUid(),callback);
    }
    private KingLive247(View v,String path,String uid,Consumer<DocumentSnapshot> callback){
        account=uid;anchor=v;render=callback;ref=FirebaseFirestore.getInstance().document(path);
        v.addOnAttachStateChangeListener(this);
        if(v.isAttachedToWindow())onViewAttachedToWindow(v);
    }
    private boolean active(){
        FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
        return now!=null&&account.equals(now.getUid())&&anchor.isAttachedToWindow();
    }
    public void onViewAttachedToWindow(View v){
        if(registration!=null||!active())return;
        int request=++ticket;
        authWatch=a->{if(request==ticket&&!active()){onViewDetachedFromWindow(v);render.accept(null);}};
        FirebaseAuth.getInstance().addAuthStateListener(authWatch);
        registration=ref.addSnapshotListener(MetadataChanges.INCLUDE,(d,e)->{
            if(request!=ticket||!active())return;
            render.accept(e!=null||d==null||d.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites()?null:d);
        });
    }
    public void onViewDetachedFromWindow(View v){
        ticket++;
        if(registration!=null)registration.remove();
        if(authWatch!=null)FirebaseAuth.getInstance().removeAuthStateListener(authWatch);
        registration=null;authWatch=null;
    }
}
