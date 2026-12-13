package com.kingplus.social;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.content.res.ColorStateList;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;

/** The same secure Diamond balance that a future verified Razorpay
 * captured-payment webhook credits to Cloudflare D1. No fake TEST coins,
 * client-side wallet writes, Google billing or purchase checkout are used.
 */
public final class KingWallet976Activity extends Activity {
    private com.google.firebase.firestore.ListenerRegistration walletLive247;
    @Override protected void onStop(){
        if(walletLive247!=null)walletLive247.remove();
        walletLive247=null;
        super.onStop();
    }

    private TextView diamonds,vip,status,account;
    private int seq976;
    private boolean ownerUnlimited=false;
    private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable rounded(int color){
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);d.setCornerRadius(dp(14));return d;
    }
    private TextView text(String label,int size,int color,boolean strong){
        TextView t=new TextView(this);
        t.setText(label);t.setTextSize(size);t.setTextColor(color);
        t.setPadding(dp(14),dp(12),dp(14),dp(12));
        if(strong)t.setTypeface(null,Typeface.BOLD);
        return t;
    }
    @Override public void onCreate(Bundle saved){
        super.onCreate(saved);
        ScrollView scroll=new ScrollView(this);
        LinearLayout layout=new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xff121329);
        layout.setPadding(dp(14),dp(16),dp(14),dp(32));
        scroll.addView(layout);
        setContentView(scroll);
        TextView title=text("‹     💎 KING Plus Diamond Wallet",23,Color.WHITE,true);
        title.setOnClickListener(v->finish());
        layout.addView(title);
        layout.addView(text("Only verified Diamond Recharge counts toward VIP. Sending Gifts spends Diamonds; Gifts never increase VIP.",
            13,0xffc4c5d7,false));

        diamonds=text("💎 Diamonds: not verified yet",22,0xffffe097,true);
        diamonds.setBackground(rounded(0xff2b2550));
        layout.addView(diamonds);
        vip=text("👑 Recharge VIP: not verified yet",17,0xffffe097,true);
        layout.addView(vip);
        account=text("",11,0xffbcbdd0,false);layout.addView(account);
        status=text("Preparing verified wallet…",13,0xffc7c7d6,false);
        layout.addView(status);

        Button refresh=new Button(this);
        refresh.setAllCaps(false);
        refresh.setText("Refresh verified Diamond balance");
        refresh.setTextColor(Color.WHITE);
        refresh.setBackgroundTintList(ColorStateList.valueOf(0xff624bd7));
        LinearLayout.LayoutParams buttonParams=new LinearLayout.LayoutParams(-1,dp(54));
        buttonParams.setMargins(0,dp(8),0,dp(12));
        layout.addView(refresh,buttonParams);
        refresh.setOnClickListener(v->loadWallet());

        TextView packages=text("Diamond Recharge Packs",19,Color.WHITE,true);
        layout.addView(packages);
        TextView packs=text("💎  View all 9 packs from ₹10   ›",17,0xffffdb83,true);
        packs.setBackground(rounded(0xff302c45));
        layout.addView(packs,new LinearLayout.LayoutParams(-1,dp(70)));
        packs.setOnClickListener(v->startActivity(new android.content.Intent(this,KingRecharge974Activity.class)));
        TextView history=text("Transaction History   ›",16,0xffe0d6fa,true);
        layout.addView(history,new LinearLayout.LayoutParams(-1,dp(64)));
        history.setOnClickListener(v->startActivity(new android.content.Intent(this,KingDeepFlowActivity.class).putExtra("route","wallet_history")));
        layout.addView(text("FREE Party Gifts, Emojis and Chat are separate from paid Diamonds. No Diamonds are created by this screen.",
            12,0xffadb1c6,false));
    }
    @Override protected void onResume(){super.onResume();loadWallet();}
    private void loadWallet(){
        final int requestId=++seq976;
        FirebaseUser me=FirebaseAuth.getInstance().getCurrentUser();
        if(me==null){
            account.setText("Not signed in");
            diamonds.setText("💎 Diamonds: sign in first");
            vip.setText("👑 Recharge VIP: sign in first");
            status.setText("Please sign in to read your verified Wallet.");
            return;
        }
        String uid=me.getUid();
        ownerUnlimited=false;
        final String walletUid=uid;
        me.getIdToken(false).addOnSuccessListener(token->{
            FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
            if(requestId!=seq976||current==null||!walletUid.equals(current.getUid()))return;
            ownerUnlimited=Boolean.TRUE.equals(token.getClaims().get("admin"));
            if(ownerUnlimited){
                diamonds.setText("💎 Gift sending: ∞ • Owner entitlement");
                status.setText("Unlimited gift sending is enabled by a verified Super Admin claim; the finite wallet balance remains unchanged.");
            }
        });
        account.setText("Verified Firebase account: "+(uid.length()>12?uid.substring(0,12)+"…":uid));
        diamonds.setText("💎 Diamonds: checking server…");
        vip.setText("👑 Recharge VIP: checking server…");
        status.setText("Checking verified Diamond Wallet…");
        if(walletLive247!=null)walletLive247.remove();
        walletLive247=KingBackend976.watchWallet(this,(verified,error)->{
            if(requestId!=seq976)return;
            if(verified==null){
                if(!ownerUnlimited)diamonds.setText("💎 Diamonds: unavailable (not zero)");
                vip.setText("👑 Recharge VIP: unavailable");
                status.setText(error==null?"Cannot verify the Wallet right now.":error);
                return;
            }
            if(!ownerUnlimited)diamonds.setText("💎 Verified Diamonds: "+verified.diamonds);
            vip.setText("👑 VIP "+verified.vipLevel+
                "   •   Recharge total: "+verified.rechargeTotal+" Diamonds");
            status.setText("Verified using your Firebase ID token and the server Wallet.");
        });
    }
}
