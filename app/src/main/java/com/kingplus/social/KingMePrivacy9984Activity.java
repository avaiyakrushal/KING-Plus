package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;
import java.util.*;

/**
 * Me → real cloud privacy / notifications / blocked users.
 *
 * The 10 preferences are ACCOUNT-SYNCED, not a promise that every back-end
 * push producer respects them. Backend-enforced: new direct messages respect
 * recipient allowPrivateMessages, Party invites respect allowRoomInvites, and
 * both account block directions are checked. Find-me and online status are
 * mirrored into KING Plus discovery cards. Older app versions and direct
 * profile links may still show a public profile.
 */
public final class KingMePrivacy9984Activity extends Activity {
 private FirebaseFirestore db;
 private FirebaseUser account;
 private DocumentReference prefDoc;
 private String uid="",page="privacy";
 private LinearLayout root;
 private boolean busy=false;
 private int revision;
 private int scrollY;
 private ScrollView viewport;
 private String savedNotice="";
 @Override protected void onSaveInstanceState(Bundle out){
   super.onSaveInstanceState(out);out.putString("page",page);out.putInt("scroll",viewport==null?0:viewport.getScrollY());
 }
 @Override protected void onRestart(){
   super.onRestart();
   if(!correctAccount()){finish();return;}
   if(!busy){scrollY=viewport.getScrollY();refresh();}
 }
 private android.graphics.drawable.GradientDrawable surface(int color){
   android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();
   shape.setColor(color);shape.setCornerRadius(dp(14));return shape;
 }
 private Map<String,Object> values=new HashMap<>();
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView label(String value,int size){
  TextView v=new TextView(this);v.setText(value);v.setTextSize(size);
  v.setTextColor(Color.WHITE);v.setPadding(dp(12),dp(12),dp(12),dp(12));
  return v;
 }
 private void toast(String value){Toast.makeText(this,value,Toast.LENGTH_LONG).show();}
 private Button button(String title,Runnable clicked){
  Button b=new Button(this);b.setText(title);b.setAllCaps(false);
  b.setTextColor(0xffffe4a4);b.setBackground(surface(0xff312e42));b.setMinHeight(dp(50));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(6),0,dp(4));root.addView(b,lp);
  b.setOnClickListener(v->{if(!busy)clicked.run();});return b;
 }
 private boolean correctAccount(){
  FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
  return !isFinishing()&&!isDestroyed()&&!uid.isEmpty()&&current!=null&&uid.equals(current.getUid());
 }
 @Override public void onCreate(Bundle b){
  super.onCreate(b);db=FirebaseFirestore.getInstance();
  account=FirebaseAuth.getInstance().getCurrentUser();
  if(account!=null)uid=account.getUid();
  String requested=b==null?getIntent().getStringExtra("page"):b.getString("page");if(b!=null)scrollY=b.getInt("scroll");
  if("notifications".equals(requested)||"blocked".equals(requested))page=requested;
  if(!uid.isEmpty())prefDoc=db.collection("king_me_preferences").document(uid);
  showLoading();if(correctAccount())refresh();else button("Return to Me",this::finish);
 }
 private void reset(){
  ScrollView scroll=new ScrollView(this);viewport=scroll;scroll.setBackgroundColor(0xff171620);
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(scroll,(v,insets)->{
    androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()|androidx.core.view.WindowInsetsCompat.Type.displayCutout());
    v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
  });
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
  root.setPadding(dp(12),dp(16),dp(12),dp(40));scroll.addView(root);
  setContentView(scroll);
  TextView head=label("‹   Privacy & notifications",21);
  head.setTextColor(0xffffdf87);head.setOnClickListener(v->finish());
  root.addView(head);
 }
 private void showLoading(){
  reset();root.addView(label(correctAccount()?"Loading verified account settings…":
      "Sign in to manage cloud privacy and block settings.",15));
 }
 private void refresh(){
  if(!correctAccount()){showLoading();return;}
  final int request=++revision;
  prefDoc.get(Source.SERVER).addOnSuccessListener(d->{
   if(request!=revision)return;
   busy=false;
   if(!correctAccount()||isFinishing()||isDestroyed())return;
   values=new HashMap<>(KingMePrivacyPolicy9984.defaults(uid));
   if(d.exists())for(String key:values.keySet())
      if(KingMePrivacyPolicy9984.permitted(key)&&d.get(key) instanceof Boolean)
          values.put(key,d.getBoolean(key));
   getSharedPreferences("MainActivity",MODE_PRIVATE).edit()
       .putBoolean("me_show_entrance_effects",Boolean.TRUE.equals(values.get("showEntranceEffects")))
       .apply();
   render();
  }).addOnFailureListener(err->{
    if(!correctAccount()||request!=revision)return;
    busy=false;reset();root.addView(label("Could not load settings. Check your connection and retry.",15));
    button("Retry online",this::refresh);
  });
 }
 private void render(){
  if(!correctAccount())return;
  reset();
  LinearLayout tabs=new LinearLayout(this);tabs.setOrientation(LinearLayout.HORIZONTAL);
  root.addView(tabs,new LinearLayout.LayoutParams(-1,-2));
  for(String target:new String[]{"privacy","notifications","blocked"}){
   Button b=new Button(this);b.setAllCaps(false);b.setMinHeight(dp(54));b.setSelected(target.equals(page));b.setText(target.equals("privacy")?"Privacy":
           target.equals("notifications")?"Alerts":"Blocked");
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
   b.setTextColor(target.equals(page)?0xff221a14:Color.WHITE);b.setTextSize(14);
   b.setBackground(surface(target.equals(page)?0xffffd786:0xff312e42));lp.setMargins(dp(2),dp(3),dp(2),dp(3));
   tabs.addView(b,lp);b.setOnClickListener(v->{if(busy){toast("Saving changes…");return;}scrollY=0;page=target;render();});
  }
  if(!savedNotice.isEmpty()){toast(savedNotice);savedNotice="";}
  ScrollView visible=viewport;int offset=scrollY;scrollY=0;
  if(offset>0)visible.post(()->visible.scrollTo(0,offset));
  switch(page){
   case "notifications":renderNotifications();break;
   case "blocked":renderBlocked();break;
   default:renderPrivacy();break;
  }
 }
 private void renderPrivacy(){
   root.addView(label("Account privacy",18));
   root.addView(label("These choices follow your account across devices. Room members can still see you in a room you join.",14));
   for(int i=0;i<KingMePrivacyPolicy9984.PRIVACY.length;i++)
      toggle(KingMePrivacyPolicy9984.PRIVACY[i],KingMePrivacyPolicy9984.PRIVACY_LABELS[i]);
   button("Review blocked accounts",()->{page="blocked";render();});
 }
 private void renderNotifications(){
   root.addView(label("Notifications",18));
   root.addView(label("Choose which alerts you want. Delivery also depends on Android permissions and server support.",14));
   for(int i=0;i<KingMePrivacyPolicy9984.NOTIFY.length;i++)
      toggle(KingMePrivacyPolicy9984.NOTIFY[i],KingMePrivacyPolicy9984.NOTIFY_LABELS[i]);
   button("⚙ Android notification permission",()->{
    try{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
      i.putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());startActivity(i);}
    catch(Exception ignored){toast("Open Android Settings → Apps → KING Plus → Notifications");}
   });
 }
 private void toggle(String key,String title){
  boolean current=Boolean.TRUE.equals(values.get(key));
  android.widget.Switch control=new android.widget.Switch(this);
  control.setText(title);control.setTextColor(Color.WHITE);control.setTextSize(15);
  control.setChecked(current);control.setTag(key);control.setSwitchPadding(dp(12));
  control.setMinHeight(dp(60));control.setPadding(dp(16),dp(12),dp(16),dp(12));
  control.setBackground(surface(0xff262532));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(3),0,dp(3));
  root.addView(control,lp);
  control.setOnCheckedChangeListener((v,checked)->{
    if(checked==current)return;
    if(busy||!correctAccount()){control.setChecked(current);return;}
    scrollY=viewport.getScrollY();
    for(int i=0;i<root.getChildCount();i++)if(root.getChildAt(i) instanceof android.widget.Switch)root.getChildAt(i).setEnabled(false);
    control.setText(title+"   ·   Saving…");
    saveOption(key,checked);
  });
 }
 private void saveOption(String key,boolean next){
  if(!correctAccount()||busy||!KingMePrivacyPolicy9984.permitted(key))return;
  busy=true;++revision;
  final boolean mirror="findMe".equals(key)||"showOnlineStatus".equals(key)||"showEntranceEffects".equals(key);
  final DocumentReference profile=db.collection("public_profiles").document(uid);
  db.runTransaction(tx->{
    if(!correctAccount())throw new IllegalStateException("Account changed");
    DocumentSnapshot snapshot=tx.get(prefDoc);
    if(mirror)tx.get(profile);
    Map<String,Object> data=KingMePrivacyPolicy9984.defaults(uid);
    if(snapshot.exists())for(String field:data.keySet()){
       if(KingMePrivacyPolicy9984.permitted(field)&&snapshot.get(field) instanceof Boolean)data.put(field,snapshot.getBoolean(field));
    }
    data.put(key,next);data.put("updatedAt",FieldValue.serverTimestamp());
    tx.set(prefDoc,data);
    // Only change the selected visibility field; never reset VIP or Noble values.
    if(mirror){
      Map<String,Object> visible=new HashMap<>();visible.put(key,next);visible.put("uid",uid);
      if("showOnlineStatus".equals(key)&&!next){visible.put("onlineAt344",FieldValue.delete());visible.put("onlineSession344",FieldValue.delete());visible.put("presenceKnown344",FieldValue.delete());}
      tx.set(profile,visible,com.google.firebase.firestore.SetOptions.merge());
    }
    return null;
  }).addOnSuccessListener(v->{
    if(!correctAccount())return;
    savedNotice="Settings saved";
    if("showEntranceEffects".equals(key))getSharedPreferences("MainActivity",MODE_PRIVATE)
        .edit().putBoolean("me_show_entrance_effects",next).apply();
    refresh();
  }).addOnFailureListener(err->{
    busy=false;if(!correctAccount()||isFinishing()||isDestroyed())return;
    toast("Could not save this change. Check your connection.");render();
  });
 }
 private void renderBlocked(){
   root.addView(label("Blocked accounts",18));
   root.addView(label("Blocking stops new private messages. Existing conversations remain on your device.",14));
   EditText entry=new EditText(this);entry.setTextColor(Color.WHITE);entry.setSingleLine(true);
   entry.setHintTextColor(0xffbbb8cd);entry.setHint("Six-digit KING ID");
   entry.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
   entry.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});
   root.addView(entry,new LinearLayout.LayoutParams(-1,dp(56)));
   button("Find account",()->{
     String id=KingPublicId9996.verified(entry.getText().toString());
     if(id==null){entry.setError("Enter all six digits");return;}
     busy=true;entry.setEnabled(false);
     db.collection("public_profiles").whereEqualTo("publicId",id).limit(2).get(Source.SERVER).addOnCompleteListener(task->{
       busy=false;
       if(!correctAccount()||entry.getParent()!=root)return;
       entry.setEnabled(true);
       if(!task.isSuccessful()){entry.setError("Check your connection and retry");return;}
       if(task.getResult().size()!=1){entry.setError("No unique account found");return;}
       DocumentSnapshot targetDoc=task.getResult().getDocuments().get(0);
       String target=targetDoc.getId();
       if(!KingMePrivacyPolicy9984.validUid(target)||target.equals(uid)){entry.setError("Enter another person's KING ID");return;}
       new AlertDialog.Builder(this).setTitle("Block this account?")
          .setMessage(blockName349(targetDoc)+"\nNew private messages between you will stop.")
          .setNegativeButton("Cancel",null).setPositiveButton("Block",(d,w)->block(target)).show();
     });
   });
   button("↻ Refresh blocked users",this::render);
   final LinearLayout listing=new LinearLayout(this);listing.setOrientation(LinearLayout.VERTICAL);
   root.addView(listing);
   blockedPage349(listing,null);
 }
 private String blockName349(DocumentSnapshot doc){
   String name=doc.get("displayName") instanceof String?doc.getString("displayName").trim():"";
   if(name.isEmpty()&&doc.get("name") instanceof String)name=doc.getString("name").trim();
   String number=doc.get("publicId") instanceof String?KingPublicId9996.verified(doc.getString("publicId")):null;
   return (name.isEmpty()?"KING Plus member":name)+(number==null?"":"  ·  ID "+number);
 }
 private void blockedPage349(LinearLayout listing,DocumentSnapshot cursor){
   TextView loading=label("Loading accounts…",14);listing.addView(loading);
   final String owner=uid;
   Query query=db.collection("blocks").whereEqualTo("ownerUid",owner).limit(100);
   if(cursor!=null)query=query.startAfter(cursor);
   query.get(Source.SERVER).addOnSuccessListener(result->{
      if(!correctAccount()||!owner.equals(uid)||!"blocked".equals(page)||
          isFinishing()||isDestroyed()||listing.getParent()!=root)return;
      listing.removeView(loading);
      if(cursor==null&&result.isEmpty())listing.addView(label("No blocked users in your cloud account.",14));
      for(DocumentSnapshot item:result.getDocuments()){
        if(!owner.equals(item.getString("ownerUid")))continue;
        String target=item.getString("targetUid");
        if(!KingMePrivacyPolicy9984.validUid(target))continue;
        Button button=new Button(this);button.setText("Blocked account  ·  Unblock");
        db.collection("public_profiles").document(target).get().addOnSuccessListener(doc->{
          if(correctAccount()&&listing.getParent()==root&&doc.exists())button.setText(blockName349(doc)+"  ·  Unblock");
        });
        button.setAllCaps(false);listing.addView(button);
        button.setOnClickListener(v->{if(busy||!correctAccount()||listing.getParent()!=root)return;new AlertDialog.Builder(this).setTitle("Unblock user?")
            .setMessage(button.getText()).setNegativeButton("Cancel",null)
            .setPositiveButton("Unblock",(d,w)->unblock(item.getReference())).show();});
      }
      if(result.size()==100){
         Button more=new Button(this);more.setText("More accounts");listing.addView(more);
         more.setOnClickListener(v->{listing.removeView(more);blockedPage349(listing,result.getDocuments().get(99));});
      }
     }).addOnFailureListener(e->{
        if(!correctAccount()||!"blocked".equals(page)||listing.getParent()!=root)return;
        loading.setText("Unable to load accounts. Tap to retry.");loading.setOnClickListener(v->{listing.removeView(v);blockedPage349(listing,cursor);});
     });
 }
 private void block(String target){
   if(!correctAccount()||busy)return;
   busy=true;
   final String owner=uid;
   Map<String,Object> data=new HashMap<>();
   data.put("ownerUid",owner);data.put("targetUid",target);
   data.put("createdAt",FieldValue.serverTimestamp());
   // A missing block document is not readable under the owner-only rules.
   // Query the owner's records first; do not relax those rules for a missing read.
   db.collection("blocks").whereEqualTo("ownerUid",owner).whereEqualTo("targetUid",target)
     .limit(1).get(Source.SERVER).addOnSuccessListener(existing->{
       if(!correctAccount()){busy=false;return;}
       if(!existing.isEmpty()){busy=false;render();return;}
       db.collection("blocks").document(owner+"_"+target).set(data)
         .addOnSuccessListener(v->{busy=false;if(correctAccount())render();})
         .addOnFailureListener(e->{busy=false;if(correctAccount()){toast("Block not confirmed. Retry online.");render();}});
     }).addOnFailureListener(e->{busy=false;if(correctAccount())toast("Block list unavailable. Retry online.");});
 }
 private void unblock(DocumentReference ref){
  if(!correctAccount()||busy)return;
  busy=true;
  db.runTransaction(tx->{
    if(!correctAccount())throw new IllegalStateException("Account changed");
    DocumentSnapshot existing=tx.get(ref);
    if(existing.exists()){
      if(!uid.equals(existing.getString("ownerUid")))throw new IllegalStateException("Unexpected block owner");
      tx.delete(ref);
    }
    return null;
  }).addOnSuccessListener(v->{busy=false;if(correctAccount())render();})
    .addOnFailureListener(e->{busy=false;if(correctAccount())toast("Unblock not confirmed. Retry online.");});
 }
}
