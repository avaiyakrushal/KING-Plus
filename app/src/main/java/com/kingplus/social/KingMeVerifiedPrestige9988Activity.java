package com.kingplus.social;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.content.Intent;
import android.view.Gravity;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Account Me Noble/VIP: self read from JWT-authenticated Wallet Worker only.
 * Separates mathematically previewed tiers from actual backend entitlements.
 * NO spend, no VIP/Noble grants, no paid entitlement from local activity.
 */
public final class KingMeVerifiedPrestige9988Activity extends Activity {
    private com.google.firebase.firestore.ListenerRegistration walletLive247;
    @Override protected void onStop(){
        if(walletLive247!=null)walletLive247.remove();
        walletLive247=null;
        super.onStop();
    }

 private LinearLayout body;
 private FirebaseUser me;
 private int verifiedVip=0;
 private long rechargePoints=0;
 private boolean walletReady=false,ownerBadge335=false;
 private String message="Checking verified Wallet…";
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int z,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextColor(color);
  v.setTextSize(z);v.setPadding(dp(10),dp(9),dp(10),dp(9));return v;
 }
 private void button(String name,Runnable action){
  Button btn=new Button(this);btn.setAllCaps(false);btn.setText(name);
  btn.setMinHeight(dp(60));btn.setBackground(KingMeIcon349.card(dp(14),true));btn.setTextColor(Color.WHITE);
  btn.setPadding(dp(12),dp(10),dp(12),dp(10));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,dp(4),0,dp(4));body.addView(btn,lp);
  btn.setOnClickListener(v->action.run());
 }
 @Override public void onCreate(Bundle b){
  super.onCreate(b);me=FirebaseAuth.getInstance().getCurrentUser();
  render();
  if(me!=null)KingOwner335.watch(getWindow().getDecorView(),me.getUid(),verified->{
    if(ownerBadge335!=verified){ownerBadge335=verified;render();}
  });
 }
 @Override protected void onStart(){super.onStart();refresh();}
 private void refresh(){
  final FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
  if(now==null){walletReady=false;message="Sign in to see actual verified VIP.";render();return;}
  final String owner=now.getUid();
  walletReady=false;message="Checking verified recharge…";render();
  if(walletLive247!=null)walletLive247.remove();
        walletLive247=KingBackend976.watchWallet(this,(wallet,error)->{
   FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
   if(current==null||!owner.equals(current.getUid())||isFinishing()||isDestroyed())return;
   if(wallet!=null&&KingPrestigeIdentity9988.validVip(wallet.vipLevel)
      &&KingPrestigeIdentity9988.validRecharge(wallet.rechargeTotal)){
     walletReady=true;verifiedVip=wallet.vipLevel;
     rechargePoints=wallet.rechargeTotal;message="Wallet verified by secure server";
   }else{
     walletReady=false;verifiedVip=0;rechargePoints=0;
     message=error==null?"Verified VIP is unavailable.":error;
   }
   render();
  });
 }
 private void render(){
  ScrollView sc=new ScrollView(this);sc.setBackgroundColor(0xff1d1731);
  body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
  body.setPadding(dp(14),dp(14),dp(14),dp(34));sc.addView(body);
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(sc,(view,insets)->{
    androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()|androidx.core.view.WindowInsetsCompat.Type.displayCutout());
    view.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
  });setContentView(sc);
  TextView title=text("‹   SVIP Center",23,0xffffdc80);
  title.setOnClickListener(v->finish());body.addView(title);
  body.addView(text(ownerBadge335?KingOwner335.LABEL:message,14,0xffe0d7eb));
  String vip=ownerBadge335?"VIP 30":KingPrestigeIdentity9988.vipLabel(walletReady,verifiedVip);
  body.addView(text("💎  "+vip,20,Color.WHITE));
  if(walletReady)body.addView(text("Verified recharge total: "+rechargePoints+" points",14,0xffe5d8f2));
  else if(!ownerBadge335)body.addView(text("Only verified recharges count toward VIP progress.",13,0xffffbb94));
  int preview=ownerBadge335?10:walletReady?KingPrestigeIdentity9988.noblePreviewForVip(verifiedVip):0;
  body.addView(text("♛  SVIP progression",19,0xffffdc80));
  body.addView(text(ownerBadge335?"✦ SVIP 10 / 10  •  Owner":"Verified recharge-based SVIP tier: "+preview+"/10"+
   "\nSVIP is calculated from verified VIP. Cosmetics are checked separately by the server.",
    14,Color.WHITE));
  for(int n=1;n<=10;n++){
   final int target=n*3;
   button("SVIP "+n+" • "+KingTier249.royal[n]+"  ›\nVIP "+target+
       (ownerBadge335?" • Included":walletReady&&verifiedVip>=target?" • Earned":" • Preview"),
       ()->startActivity(new Intent(this,KingVipVisualActivity.class)
           .putExtra("previewTier214",target).putExtra("svip249",true)));
  }
  body.addView(text("🎭 Cosmetics and room privileges",18,0xffffdc80));
  body.addView(text("Open Style Center to see the items available on your account.",
    13,Color.WHITE));
  button("↻ Refresh verified Wallet",this::refresh);
  button("View VIP levels",()->startActivity(new Intent(this,KingVipVisualActivity.class)));
  button("My Wallet",()->startActivity(new Intent(this,KingWalletVisualActivity.class)));
  button("⭐ Activity level & check-in",()->startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route","level_center")));
  button("Style Center",()->startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route","style_center")));
 }
}
