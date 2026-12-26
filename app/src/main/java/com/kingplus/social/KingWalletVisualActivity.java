package com.kingplus.social;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

public final class KingWalletVisualActivity extends Activity {
    private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable bg(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
    private TextView tv(String s,int z,int c,boolean b){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(b)t.setTypeface(null,Typeface.BOLD);t.setPadding(dp(12),dp(7),dp(12),dp(7));return t;}
    @Override public void onCreate(Bundle b){super.onCreate(b);build();}
    private void build(){
        com.google.firebase.auth.FirebaseUser owner=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        String name=owner==null||owner.getDisplayName()==null?"KING User":owner.getDisplayName();
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xfffbfafc);
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView back=tv("‹",34,0xff222222,false);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());head.addView(back,new LinearLayout.LayoutParams(dp(52),dp(56)));TextView title=tv("My Wallet",20,0xff181818,true);title.setGravity(Gravity.CENTER);head.addView(title,new LinearLayout.LayoutParams(0,dp(56),1));TextView openShop=tv("Packs ›",13,0xff6f5400,true);
        openShop.setGravity(Gravity.CENTER);openShop.setBackground(bg(0xffffe3a5,12));
        openShop.setOnClickListener(v->openRecharge(false));
        head.addView(openShop,new LinearLayout.LayoutParams(dp(100),dp(48)));root.addView(head);
        ScrollView sc=new ScrollView(this);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(16),dp(4),dp(16),dp(26));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout balance=new LinearLayout(this);balance.setOrientation(LinearLayout.VERTICAL);
        balance.setBackground(bg(0xff232130,20));balance.setPadding(dp(10),dp(14),dp(10),dp(12));
        TextView identity=tv(name+"    ›",16,0xfff4e5bf,true);
        identity.setMinHeight(dp(48));
        if(owner!=null)identity.setOnClickListener(v->{
            com.google.firebase.auth.FirebaseUser live=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
            if(live!=null&&owner.getUid().equals(live.getUid()))startActivity(new Intent(this,KingPublicProfileActivity.class).putExtra("uid",live.getUid()));
        });
        balance.addView(identity);
        balance.addView(tv("Diamond balance",13,0xffccc8d8,false));
        amt=tv("—",34,Color.WHITE,true);balance.addView(amt);
        amt.setContentDescription("Open Transaction History");amt.setOnClickListener(v->ledger350());
        desc=tv("Checking wallet…",14,0xffdedbe7,false);balance.addView(desc);
        TextView retry=tv("Refresh balance",14,0xffffda8c,true);
        retry.setMinHeight(dp(48));retry.setGravity(Gravity.CENTER_VERTICAL);
        retry.setOnClickListener(v->refresh350());balance.addView(retry);
        body.addView(balance,new LinearLayout.LayoutParams(-1,-2));
        row(body,"","VIP & SVIP","View levels and benefits","vip");
        section(body,"Wallet tools");
        row(body,"🎁","Gift Wall","Gifts received","gift_wall");
        row(body,"🧾","Transaction History","Verified wallet entries","wallet_history");
        row(body,"🏆","Gift History","Sent and received gifts","gift_history");
        row(body,"🔐","Safety Center","Account and safety help","detail_help_safety");
        section(body,"Diamond rates");
        row(body,"💎","Diamond packs","Compare 9 packs from ₹10","coin_mall");
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        setContentView(root);
    }
    private TextView amt,desc;
    private int fetch;
    @Override protected void onResume(){
        super.onResume();refresh350();
    }
    private void ledger350(){
        startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route","wallet_history"));
    }
    private void refresh350(){
        int request=++fetch;
        amt.setText("—");desc.setText("Checking wallet…");
        KingBackend976.fetchWallet(this,(wallet,error)->{
            if(request!=fetch||isFinishing()||isDestroyed())return;
            if(wallet==null){desc.setText(error);return;}
            amt.setText(String.format(java.util.Locale.US,"%,d",wallet.diamonds));
            desc.setText("VIP "+wallet.vipLevel+" • Verified balance");
        });
    }
    private void openRecharge(boolean crystal){
        Intent intent=new Intent(this,KingRecharge974Activity.class);
        intent.putExtra("KING_RECHARGE_CRYSTAL",crystal);
        startActivity(intent);
    }
    private void section(LinearLayout b,String s){TextView t=tv(s,13,0xff5d5763,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.setMargins(0,dp(10),0,0);b.addView(t,p);}
    private void row(LinearLayout b,String i,String a,String sub,String route){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(10),dp(6),dp(10),dp(6));r.setBackground(KingMeIcon349.card(dp(14),false));TextView ic=tv("",23,0xff222222,false);KingMeIcon349.set(ic,a,false);ic.setGravity(Gravity.CENTER);r.addView(ic,new LinearLayout.LayoutParams(dp(48),dp(56)));LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.addView(tv(a,14,0xff222222,true),new LinearLayout.LayoutParams(-1,-2));info.addView(tv(sub,11,0xff8b858e,false),new LinearLayout.LayoutParams(-1,-2));r.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView ar=tv("›",24,0xffaaa5ad,false);ar.setGravity(Gravity.CENTER);r.addView(ar,new LinearLayout.LayoutParams(dp(32),dp(56)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(4),0,dp(4));r.setContentDescription(a);r.setOnClickListener(v->startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route",route)));b.addView(r,p);}
}
