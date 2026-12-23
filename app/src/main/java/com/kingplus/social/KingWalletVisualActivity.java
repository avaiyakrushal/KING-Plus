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
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);TextView back=tv("‹",34,0xff222222,false);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());head.addView(back,new LinearLayout.LayoutParams(dp(52),dp(56)));TextView title=tv("My Wallet",20,0xff181818,true);title.setGravity(Gravity.CENTER);head.addView(title,new LinearLayout.LayoutParams(0,dp(56),1));TextView openShop=tv("SHOP ›",13,0xff6f5400,true);
        openShop.setGravity(Gravity.CENTER);openShop.setBackground(bg(0xffffee84,12));
        openShop.setOnClickListener(v->openRecharge(false));
        head.addView(openShop,new LinearLayout.LayoutParams(dp(100),dp(48)));root.addView(head);
        ScrollView sc=new ScrollView(this);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(16),dp(4),dp(16),dp(26));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout user=new LinearLayout(this);user.setGravity(Gravity.CENTER_VERTICAL);TextView av=tv("👑",24,0xff6e5400,false);av.setGravity(Gravity.CENTER);av.setBackground(bg(0xfffff0bf,28));user.addView(av,new LinearLayout.LayoutParams(dp(52),dp(52)));TextView nm=tv(name,15,0xff202020,true);user.addView(nm,new LinearLayout.LayoutParams(0,dp(52),1));TextView tag=tv("KING",10,0xff8b6a00,true);tag.setGravity(Gravity.CENTER);tag.setBackground(bg(0xffffef9a,12));user.addView(tag,new LinearLayout.LayoutParams(dp(58),dp(30)));body.addView(user,new LinearLayout.LayoutParams(-1,dp(66)));
        LinearLayout tabs=new LinearLayout(this);TextView diamond=tv("Diamond",14,0xff181818,true);diamond.setGravity(Gravity.CENTER);diamond.setBackground(bg(0xffffe600,10));tabs.addView(diamond,new LinearLayout.LayoutParams(0,dp(44),1));TextView crystal=tv("Crystal",14,0xff777777,true);crystal.setGravity(Gravity.CENTER);crystal.setBackground(bg(0xfff0eff3,10));LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,dp(44),1);tp.setMargins(dp(8),0,0,0);tabs.addView(crystal,tp);body.addView(tabs,new LinearLayout.LayoutParams(-1,dp(48)));
        // These tabs must navigate to the actual recharge page, not remain inert TEST labels.
        diamond.setOnClickListener(v->openRecharge(false));
        crystal.setOnClickListener(v->openRecharge(true));
        TextView recharge=tv("💎  Recharge Diamonds / Crystal    ›",17,0xff382900,true);
        recharge.setGravity(Gravity.CENTER);
        recharge.setBackground(bg(0xffffe36a,13));
        recharge.setOnClickListener(v->openRecharge(false));
        LinearLayout.LayoutParams rechargeLp=new LinearLayout.LayoutParams(-1,dp(66));
        rechargeLp.setMargins(0,dp(14),0,dp(8));body.addView(recharge,rechargeLp);
        TextView methods=tv("UPI  •  Agent  •  Card  •  Google Pay     |     Server-verified pricing",12,0xff746247,false);
        methods.setGravity(Gravity.CENTER);body.addView(methods);
        LinearLayout bal=new LinearLayout(this);bal.setOrientation(LinearLayout.VERTICAL);bal.setGravity(Gravity.CENTER);bal.setBackground(bg(0xfffff4d2,16));amt=tv("💎  —",30,0xff342700,true);amt.setGravity(Gravity.CENTER);bal.addView(amt,new LinearLayout.LayoutParams(-1,dp(58)));desc=tv("Checking wallet…",12,0xff8a7040,false);desc.setGravity(Gravity.CENTER);bal.addView(desc,new LinearLayout.LayoutParams(-1,dp(32)));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(112));bp.setMargins(0,dp(10),0,dp(12));body.addView(bal,bp);
        LinearLayout notice=new LinearLayout(this);notice.setOrientation(LinearLayout.VERTICAL);notice.setPadding(dp(14),dp(12),dp(14),dp(12));notice.setBackground(bg(0xffefe5ff,14));notice.addView(tv("👑 KING Plus Wallet",15,0xff5d2f94,true));notice.addView(tv("Only verified recharge orders add purchased Diamonds. Open Transaction History to review activity.",12,0xff6c5c79,false));body.addView(notice,new LinearLayout.LayoutParams(-1,-2));
        section(body,"Wallet tools");
        row(body,"🎁","Gift Wall","Gifts received","gift_wall");
        row(body,"🧾","Transaction History","Verified wallet entries","wallet_history");
        row(body,"🏆","Gift History","Sent and received gifts","gift_history");
        row(body,"🔐","Safety Center","Account and safety help","detail_help_safety");
        section(body,"Recharge");
        row(body,"💎","Diamond packs","9 packs from ₹10","coin_mall");
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;
        });
        setContentView(root);
    }
    private TextView amt,desc;
    private int fetch;
    @Override protected void onResume(){
        super.onResume();
        int request=++fetch;
        amt.setText("💎  —");desc.setText("Checking wallet…");
        KingBackend976.fetchWallet(this,(wallet,error)->{
            if(request!=fetch||isFinishing()||isDestroyed())return;
            if(wallet==null){desc.setText(error);return;}
            amt.setText(String.format(java.util.Locale.US,"💎  %,d",wallet.diamonds));
            desc.setText("VIP "+wallet.vipLevel+" • Verified balance");
        });
    }
    private void openRecharge(boolean crystal){
        Intent intent=new Intent(this,KingRecharge974Activity.class);
        intent.putExtra("KING_RECHARGE_CRYSTAL",crystal);
        startActivity(intent);
    }
    private void section(LinearLayout b,String s){TextView t=tv(s,13,0xff5d5763,true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.setMargins(0,dp(10),0,0);b.addView(t,p);}
    private void row(LinearLayout b,String i,String a,String sub,String route){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setPadding(dp(10),dp(6),dp(10),dp(6));r.setBackground(bg(Color.WHITE,14));TextView ic=tv(i,23,0xff222222,false);ic.setGravity(Gravity.CENTER);r.addView(ic,new LinearLayout.LayoutParams(dp(48),dp(56)));LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);info.addView(tv(a,14,0xff222222,true),new LinearLayout.LayoutParams(-1,dp(30)));info.addView(tv(sub,11,0xff8b858e,false),new LinearLayout.LayoutParams(-1,dp(24)));r.addView(info,new LinearLayout.LayoutParams(0,dp(56),1));TextView ar=tv("›",24,0xffaaa5ad,false);ar.setGravity(Gravity.CENTER);r.addView(ar,new LinearLayout.LayoutParams(dp(32),dp(56)));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(68));p.setMargins(0,dp(4),0,dp(4));r.setOnClickListener(v->startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route",route)));b.addView(r,p);}
}
