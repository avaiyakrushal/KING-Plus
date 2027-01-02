package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;
import com.google.firebase.functions.FirebaseFunctions;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** VIP cosmetic SHOP: money is never charged here. Actual verified recharge
 * precedes Diamond spending; only server transactions award these items.
 */
public final class KingVipIdentityShopActivity extends Activity {
    private LinearLayout column;
    private EditText numberInput;
    private TextView status,owned,priceNum,balance,availability;
    private Button buyNumber,claimOwnerNumber,cpAdmin236;
    private String uid="";
    private boolean shopEnabled,requesting,ownsId,verified,checking;
    private int ticket;
    private long coins=-1;
    private final int dark=0xff141320,gold=0xffffda89;
    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable card(){GradientDrawable d=new GradientDrawable();d.setColor(0xff282141);d.setCornerRadius(dp(14));return d;}
    private TextView label(String s,int size,int color,boolean strong){
        TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        if(strong)v.setTypeface(null,Typeface.BOLD);
        v.setPadding(dp(12),dp(10),dp(12),dp(10));return v;
    }
    private void row(TextView v){column.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    private Button action(String s){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setTextColor(0xff231822);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gold));column.addView(b,new LinearLayout.LayoutParams(-1,dp(52)));return b;}
    private boolean accountOk(){FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();return u!=null&&uid.equals(u.getUid())&&!isFinishing()&&!isDestroyed();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private void manageCP236(String action){
        if(!accountOk())return;
        cpAdmin236.setEnabled(false);
        FirebaseFunctions.getInstance().getHttpsCallable("cp236").call(java.util.Collections.singletonMap("action",action))
            .addOnCompleteListener(task->{
                if(!accountOk()||isFinishing()||isDestroyed())return;
                cpAdmin236.setEnabled(true);
                if(!task.isSuccessful()){status.setText("CP • "+task.getException().getMessage());return;}
                boolean paused=Boolean.TRUE.equals(((java.util.Map<?,?>)task.getResult().getData()).get("paused"));
                status.setText(paused?"CP paused":"CP active");
                if(action.equals("settings"))new android.app.AlertDialog.Builder(this).setTitle(paused?"CP paused":"CP active")
                  .setMessage("Girlfriend 5,000 diamonds · other types free. Pausing stops new requests, acceptance and check-ins for everyone.")
                  .setNegativeButton("Close",null).setPositiveButton(paused?"Resume CP":"Pause CP",(d,i)->manageCP236(paused?"resume":"pause")).show();
            });
    }
    private void refreshOwnerAccess(FirebaseUser user){
        user.getIdToken(false).addOnSuccessListener(token->{
            if(!accountOk()||claimOwnerNumber==null)return;
            boolean admin=Boolean.TRUE.equals(token.getClaims().get("admin"));
            cpAdmin236.setVisibility(admin?android.view.View.VISIBLE:android.view.View.GONE);
            claimOwnerNumber.setVisibility(admin&&!ownsId?android.view.View.VISIBLE:android.view.View.GONE);
        });
    }
    private void claimOwnerVipNumber(){
        if(!accountOk()||requesting)return;
        requesting=true;updateButtons();claimOwnerNumber.setEnabled(false);
        status.setText("Verifying owner entitlement with KING server…");
        FirebaseFunctions.getInstance().getHttpsCallable("claimOwnerVipNumber").call(new HashMap<>())
            .addOnSuccessListener(result->{if(!accountOk())return;requesting=false;status.setText("Owner VIP ID 000001 confirmed by server");updateButtons();})
            .addOnFailureListener(error->{if(!accountOk())return;requesting=false;claimOwnerNumber.setEnabled(true);updateButtons();status.setText("Owner ID not granted: "+String.valueOf(error.getLocalizedMessage()));});
    }

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(dark);
        column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(18),dp(12),dp(18),dp(32));sc.addView(column);setContentView(sc);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(sc,(v,insets)->{
            androidx.core.graphics.Insets safe=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()
                |androidx.core.view.WindowInsetsCompat.Type.displayCutout()|androidx.core.view.WindowInsetsCompat.Type.ime());
            v.setPadding(safe.left,safe.top,safe.right,safe.bottom);return insets;
        });
        TextView title=label("‹   VIP numbers",22,Color.WHITE,true);title.setOnClickListener(v->finish());row(title);
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        if(user!=null)uid=user.getUid();
        boolean permanent=user!=null&&!user.isAnonymous();
        owned=label("Checking your VIP number…",18,gold,true);owned.setBackground(card());row(owned);
        balance=label("Checking wallet…",14,Color.WHITE,false);row(balance);
        status=label("Checking store…",13,0xffcecadf,false);row(status);
        numberInput=new EditText(this);numberInput.setTag("number356");numberInput.setHint("000000");
        numberInput.setTextColor(Color.WHITE);numberInput.setTextSize(28);numberInput.setLetterSpacing(.18f);
        numberInput.setGravity(Gravity.CENTER);numberInput.setBackground(card());numberInput.setMinHeight(dp(68));
        numberInput.setSingleLine(true);numberInput.setHintTextColor(0xffaaa5ba);
        numberInput.setInputType(InputType.TYPE_CLASS_NUMBER);numberInput.setContentDescription("Six-digit VIP number");
        numberInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});row(numberInput);
        priceNum=label("Enter six digits or choose a number below",14,gold,true);priceNum.setTag("quote356");row(priceNum);
        availability=label("",14,Color.WHITE,false);availability.setTag("availability356");row(availability);
        buyNumber=action("Check availability");buyNumber.setTag("check356");buyNumber.setOnClickListener(v->check356());
        numberInput.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        numberInput.setOnEditorActionListener((v,action,event)->{if(action!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;check356();return true;});
        numberInput.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(android.text.Editable s){
                ticket++;checking=false;numberInput.setError(null);availability.setText("");
                int n=KingShop247.number(s.toString());
                priceNum.setText(n>0?KingShop247.price(n):s.length()==6?"Reserved number":"Enter six digits");
                updateButtons();
            }
        });
        row(label("One permanent number per account. Availability is confirmed again at purchase.",13,0xffcac7db,false));
        row(label("Suggested numbers",17,Color.WHITE,true));
        LinearLayout line=null;int index=0;
        for(String code:"111111 222222 333333 444444 555555 666666 777777 888888 999999 000002 000003 000011 000012 123456 121212 123123 112233 192837".split(" ")){
            if(index++%2==0){line=new LinearLayout(this);column.addView(line);}
            TextView item=label(code+"\n"+String.format(java.util.Locale.US,"%,d diamonds",10*KingShop247.number(code)),14,gold,true);
            item.setTag("suggest356:"+code);item.setBackground(card());item.setGravity(Gravity.CENTER);
            item.setOnClickListener(v->{if(!requesting){numberInput.setText(code);numberInput.setSelection(6);sc.smoothScrollTo(0,0);}});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(4),dp(4),dp(4),dp(4));line.addView(item,lp);
        }
        claimOwnerNumber=action("Claim owner VIP ID 000001");claimOwnerNumber.setVisibility(android.view.View.GONE);
        claimOwnerNumber.setOnClickListener(v->claimOwnerVipNumber());
        cpAdmin236=action("Owner • Manage CP");cpAdmin236.setVisibility(android.view.View.GONE);
        cpAdmin236.setOnClickListener(v->manageCP236("settings"));
        if(state!=null)numberInput.setText(state.getString("number",""));
        updateButtons();
        if(!permanent){owned.setText("Sign in to buy a VIP number");balance.setText("");status.setText(accountOk()?"You can check availability.":"Sign in to check availability.");return;}
        refreshOwnerAccess(user);
        KingLive247.watch(status,"king_vip_style_catalog/current",d->{
            shopEnabled=d!=null&&Boolean.TRUE.equals(d.get("enabled"))&&"verified_diamonds".equals(d.get("paymentMode"));
            status.setText(shopEnabled?"Purchases use wallet diamonds":"Purchases unavailable · You can still check numbers");
        });
        KingLive247.watch(balance,"wallets/"+uid,d->{
            coins=d!=null&&d.get("coins") instanceof Number?((Number)d.get("coins")).longValue():-1;
            balance.setText(coins<0?"Wallet unavailable":String.format(java.util.Locale.US,"Wallet   %,d diamonds",coins));
        });
        KingLive247.watch(owned,"king_vip_identity_grants/"+uid,d->{
            verified=d!=null;String id=verified?d.getString("vipNumber"):null;
            ownsId=KingVipIdentityStyle.validNumber(id);
            owned.setText(!verified?"Verifying account…":ownsId?"Your VIP ID    "+id:"Choose your VIP number");
            if(ownsId)claimOwnerNumber.setVisibility(android.view.View.GONE);
        });
    }
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);state.putString("number",numberInput.getText().toString());
    }
    private void updateButtons(){
        boolean enabled=accountOk()&&!checking&&!requesting&&KingShop247.number(numberInput.getText().toString())>0;
        buyNumber.setText(requesting?"Confirming purchase…":checking?"Checking…":"Check availability");
        buyNumber.setEnabled(enabled);buyNumber.setAlpha(enabled?1f:.55f);numberInput.setEnabled(!requesting);
        claimOwnerNumber.setEnabled(!requesting);
    }
    private void check356(){
        String code=numberInput.getText().toString();int price=KingShop247.number(code);
        if(!accountOk()||price<=0||checking||requesting)return;
        int token=++ticket;checking=true;availability.setText("Checking "+code+"…");updateButtons();
        FirebaseFirestore.getInstance().collection("king_vip_number_registry").document(code).get(Source.SERVER)
            .addOnCompleteListener(task->{
                if(token!=ticket||!accountOk())return;
                checking=false;updateButtons();
                if(!task.isSuccessful()){availability.setText("Could not check · Retry online");return;}
                if(task.getResult().exists()){availability.setText(code+" · Already taken");return;}
                String reason=ownsId?"You already own a VIP ID.":!verified?"A verified account is required.":!shopEnabled?"Purchases are closed.":coins<0?"Check your wallet.":coins<price*10?"Insufficient diamonds.":"";
                availability.setText(code+" · Available  "+reason);
                if(!reason.isEmpty())return;
                new android.app.AlertDialog.Builder(this).setTitle("Buy VIP ID "+code+"?")
                    .setMessage("Permanent · One per account\n\nCost   "+price*10+" diamonds\nBalance after purchase   "+(coins-price*10))
                    .setNegativeButton("Cancel",null).setPositiveButton("Confirm purchase",(d,w)->{
                        if(token!=ticket||!accountOk()||ownsId||!verified||!shopEnabled||coins<price*10||requesting){
                            availability.setText("Account or price changed · Check again");return;
                        }
                        requesting=true;updateButtons();
                        Map<String,Object> payload=new HashMap<>();payload.put("product","vip_number");
                        payload.put("action","buy");payload.put("expectedCost",price*10);payload.put("number",code);
                        payload.put("requestId",UUID.randomUUID().toString().replace("-",""));
                        FirebaseFunctions.getInstance().getHttpsCallable("buyVipIdentity").call(payload).addOnCompleteListener(result->{
                            if(!accountOk())return;
                            requesting=false;updateButtons();
                            Object raw=result.isSuccessful()?result.getResult().getData():null;
                            boolean ok=raw instanceof Map&&Boolean.TRUE.equals(((Map<?,?>)raw).get("ok"))&&code.equals(((Map<?,?>)raw).get("selection"));
                            if(ok)ownsId=true;
                            availability.setText(ok?"VIP ID "+code+" confirmed":"Purchase not confirmed. Check your VIP ID and wallet before retrying.");
                        });
                    }).show();
            });
    }
}
