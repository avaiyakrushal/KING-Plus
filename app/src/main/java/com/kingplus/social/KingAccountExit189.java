package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;

/** Shared exit path for both Settings pages. Never delete the Firebase account. */
final class KingAccountExit189 {
    private KingAccountExit189() {}
    private static boolean exiting;

    private static String uid(FirebaseAuth auth) {
        FirebaseUser user=auth==null?null:auth.getCurrentUser();
        return user==null?null:user.getUid();
    }

    static void confirm(Activity activity, boolean switching) {
        if (exiting || activity.isFinishing() || activity.isDestroyed()) return;
        FirebaseAuth auth;
        try { auth=FirebaseAuth.getInstance(); }
        catch (IllegalStateException unavailable) { auth=null; }
        final FirebaseAuth session=auth;
        final String expected=uid(session);
        final String label=switching?"Switch Account":"Log out";
        new AlertDialog.Builder(activity).setTitle(label+"?")
            .setMessage(switching
                ? "Sign out of this device, then choose your other Gmail or mobile account on the login screen. Your saved cloud account is not deleted."
                : "Sign out of KING Plus on this device? Your saved cloud account is not deleted.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton(label,(dialog,which)->begin(activity,session,expected,switching)).show();
    }

    private static void begin(Activity activity,FirebaseAuth auth,String expected,boolean switching) {
        if(exiting || activity.isFinishing() || activity.isDestroyed()) return;
        if(!java.util.Objects.equals(expected,uid(auth))) {
            Toast.makeText(activity,"Account changed. Please open Settings again.",Toast.LENGTH_SHORT).show();
            return;
        }
        exiting=true;
        // Use application context so exit still completes if Settings is rotated.
        android.content.Context app=activity.getApplicationContext();
        Handler handler=new Handler(Looper.getMainLooper());
        final boolean[] done={false};
        Runnable finish=()->{
            if(done[0])return;
            done[0]=true;
            try {
                if(!java.util.Objects.equals(expected,uid(auth))) {
                    Toast.makeText(app,"Account changed. Please try again.",Toast.LENGTH_SHORT).show();
                    return;
                }
                if(auth!=null)auth.signOut();
                if(uid(auth)!=null)throw new IllegalStateException("Firebase sign out failed");
                // Keep the prior UID and saved profile cache: existing cross-account
                // guards clear it if another UID signs in. Do not wipe user files.
                app.getSharedPreferences("MainActivity",android.content.Context.MODE_PRIVATE).edit()
                    .remove("name").remove("login_provider").remove("pendingRoomInvite959").apply();
                NotificationManager notifications=app.getSystemService(NotificationManager.class);
                if(notifications!=null)notifications.cancelAll();
                try {
                    int id=app.getResources().getIdentifier("default_web_client_id","string",app.getPackageName());
                    GoogleSignInOptions.Builder options=new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestEmail().requestProfile();
                    if(id!=0&&!app.getString(id).trim().isEmpty())options.requestIdToken(app.getString(id));
                    GoogleSignIn.getClient(app,options.build()).signOut();
                } catch(Exception ignored) { /* Google login already signs out before opening its picker. */ }
                Intent login=new Intent(app,MainActivity.class).putExtra("forceLogin",true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK);
                app.startActivity(login);
                Toast.makeText(app,switching?"Choose your other account to sign in.":"Logged out",Toast.LENGTH_SHORT).show();
            } catch(Exception error) {
                Toast.makeText(app,"Could not finish sign out. Please reopen KING Plus.",Toast.LENGTH_LONG).show();
            } finally { exiting=false; }
        };
        // Best-effort unlink this phone's push registration while still authenticated.
        // Network failure must never trap the user in an account; timeout is local.
        handler.postDelayed(finish,1800);
        if(expected==null){finish.run();return;}
        try {
            FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task->{
                if(done[0])return;
                if(!task.isSuccessful()||task.getResult()==null||!expected.equals(uid(auth))){finish.run();return;}
                FirebaseFirestore.getInstance().collection("users").document(expected)
                    .collection("devices").document(task.getResult()).delete()
                    .addOnCompleteListener(unused->finish.run());
            });
        } catch(Exception ignored){finish.run();}
    }
}
