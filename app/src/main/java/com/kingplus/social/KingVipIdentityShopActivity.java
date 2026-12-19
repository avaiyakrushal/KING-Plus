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
    private final String[] colors={"gold","royal_blue","rose","emerald","violet","cyan"};
    private LinearLayout column;
    private EditText numberInput;
    private TextView status,previewName,owned,priceNum,priceColor,balance;
    private Button buyNumber,buyColor,claimOwnerNumber,cpAdmin236;
    private String chosenColor="gold",uid="";
    private boolean shopEnabled=false,requesting=false;
    private long numberPrice=-1,colorPrice=-1;
    private final int dark=0xff141126,gold=0xffffd54f;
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
    @Override public void onCreate(Bundle state){super.onCreate(state);
        ScrollView scroll=new ScrollView(this);column=new LinearLayout(this);column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(14),dp(10),dp(14),dp(28));column.setBackgroundColor(dark);scroll.addView(column);setContentView(scroll);
        TextView title=label("‹   👑 Royal Store",23,Color.WHITE,true);title.setOnClickListener(v->finish());row(title);
        row(label("Unique VIP numbers and colored names. Ownership is permanent and tied to your KING account. Each purchase spends verified server Diamonds only.",13,0xffded5ec,false));
        FirebaseUser signed=FirebaseAuth.getInstance().getCurrentUser();

        if(signed!=null&&!signed.isAnonymous())uid=signed.getUid();
        claimOwnerNumber=action("Claim owner VIP ID 000001");
        claimOwnerNumber.setVisibility(android.view.View.GONE);
        claimOwnerNumber.setOnClickListener(v->claimOwnerVipNumber());
        cpAdmin236=action("Owner • Manage CP");
        cpAdmin236.setVisibility(android.view.View.GONE);
        cpAdmin236.setOnClickListener(v->manageCP236("settings"));
        if(accountOk())refreshOwnerAccess(signed);
        owned=label("My VIP identity: verifying server…",14,gold,true);row(owned);
        balance=label("💎 Wallet: loading…",13,Color.WHITE,true);row(balance);
        status=label("Checking store…",14,gold,false);row(status);
        row(label("VIP ID • ₹2,500 onwards\nOne per account. 000001 reserved. ₹1 = 10 wallet Diamonds.",15,Color.WHITE,true));
        numberInput=new EditText(this);numberInput.setHint("6 digits");numberInput.setHintTextColor(0xffabaaba);
        numberInput.setTextColor(Color.WHITE);numberInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        numberInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(6)});row(numberInput);
        priceNum=label("Enter a number",15,gold,true);row(priceNum);
        buyNumber=action("Check availability");
        numberInput.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after){}
            public void onTextChanged(CharSequence s,int start,int before,int count){}
            public void afterTextChanged(android.text.Editable s){
                int n=KingShop247.number(s.toString());
                priceNum.setText(n>0?KingShop247.price(n):s.length()==6?"Reserved":"Enter a number");updateButtons();
            }
        });
        android.widget.HorizontalScrollView strip=new android.widget.HorizontalScrollView(this);
        LinearLayout samples=new LinearLayout(this);strip.addView(samples);column.addView(strip);
        for(String code:"111111 222222 333333 444444 555555 666666 777777 888888 999999 000002 000003 000011 000012 123456 121212 123123 112233 192837".split(" ")){
            TextView chip=label(code+"\n₹"+KingShop247.number(code),15,gold,true);
            chip.setBackground(card());chip.setOnClickListener(v->numberInput.setText(code));samples.addView(chip);
        }
        buyNumber.setOnClickListener(v->{
            String code=numberInput.getText().toString();
            if(!accountOk()||KingShop247.number(code)==0||requesting)return;
            FirebaseFirestore.getInstance().collection("king_vip_number_registry").document(code).get(Source.SERVER)
             .addOnSuccessListener(this,d->{
                 if(!accountOk()||!code.equals(numberInput.getText().toString()))return;
                 if(d.exists())numberInput.setError("Already taken");
                 else buy("vip_number",code,code,KingShop247.number(code));
             }).addOnFailureListener(this,e->numberInput.setError("Unable to check availability"));
        });
        row(label("Collectible frames",19,gold,true));
        LinearLayout pair=null;
        for(int i=0;i<KingShop247.frames.length;i++){
            if(i%2==0){pair=new LinearLayout(this);column.addView(pair,new LinearLayout.LayoutParams(-1,-2));}
            final int k=i;
            LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.CENTER);
            tile.setBackground(card());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);
            lp.setMargins(dp(3),dp(4),dp(3),dp(4));pair.addView(tile,lp);
            TextView face=label("♛",32,gold,true);face.setGravity(Gravity.CENTER);face.setForeground(new KingShop247.Ring(i));
            tile.addView(face,new LinearLayout.LayoutParams(dp(106),dp(106)));
            TextView caption=label("",13,Color.WHITE,true);caption.setGravity(Gravity.CENTER);tile.addView(caption);
            chips.put(KingShop247.frames[k],caption);
            tile.setOnClickListener(v->buy("paid_frame",KingShop247.frames[k],KingShop247.titles[k],KingShop247.amounts[k]));
        }
        row(label("Name colors & live effects",18,gold,true));
        previewName=label("KING Plus",23,gold,true);previewName.setGravity(Gravity.CENTER);previewName.setBackground(card());row(previewName);
        for(int i=0;i<KingShop247.names.length;i++){
            final int k=i;String key=KingShop247.names[i];
            TextView chip=label("",15,Color.WHITE,true);chip.setBackground(card());row(chip);chips.put(key,chip);
            KingShop247.paint(chip,key);
            chip.setOnClickListener(v->{KingShop247.paint(previewName,key);buy("name_color",key,KingShop247.labels[k],KingShop247.prices[k]);});
        }
        row(label("Fonts included with a name color",16,gold,true));
        for(String f:new String[]{"Default","Serif","Script","Monospace","Condensed"}){
            TextView sample=label("KING Plus   •   "+f,18,Color.WHITE,true);
            sample.setTypeface(KingVipIdentityStyle.font(f));row(sample);
            sample.setOnClickListener(v->{
                previewName.setTypeface(KingVipIdentityStyle.font(f));
                if(!accountOk()||!hasColor||requesting){toast("A verified name color is required");return;}
                new android.app.AlertDialog.Builder(this).setTitle("Use "+f+"?").setNegativeButton("Cancel",null)
                    .setPositiveButton("Save",(d,w)->{
                        if(!accountOk())return;
                        Map<String,Object> args=new HashMap<>();args.put("action","font");args.put("name",f);
                        FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call(args)
                          .addOnSuccessListener(this,r->toast("Font saved")).addOnFailureListener(this,e->toast("Font unavailable"));
                    }).show();
            });
        }
        updateButtons();
        if(!accountOk()){owned.setText("Sign in to buy");balance.setText("");status.setText("Preview only");return;}
        KingLive247.watch(status,"king_vip_style_catalog/current",d->{
            shopEnabled=d!=null&&Boolean.TRUE.equals(d.get("enabled"))&&"verified_diamonds".equals(d.get("paymentMode"));
            status.setText(shopEnabled?"Verified wallet • store open":"Preview only • payments unavailable");updateButtons();
        });
        KingLive247.watch(balance,"wallets/"+uid,d->balance.setText(d!=null&&d.get("coins") instanceof Long?"💎 "+d.getLong("coins"):"Wallet unavailable"));
        KingLive247.watch(owned,"king_vip_identity_grants/"+uid,d->{
            inventory.clear();hasColor=false;ownsId=false;
            if(d==null){owned.setText("Verifying inventory…");updateButtons();return;}
            for(String field:new String[]{"ownedColors","ownedFrames"})if(d.get(field) instanceof java.util.List)
                for(Object k:(java.util.List<?>)d.get(field))if(k instanceof String)inventory.add((String)k);
            String id=d.getString("vipNumber"),color=d.getString("nameColor");
            if("000001".equals(id)&&uid.equals(d.get("uid"))){
                java.util.Collections.addAll(inventory,KingShop247.frames);
                java.util.Collections.addAll(inventory,KingShop247.names);
                color="mixed";
            }
            ownsId=KingVipIdentityStyle.validNumber(id);hasColor=KingVipIdentityStyle.color(color)!=0;
            owned.setText((ownsId?"VIP "+id+"  •  ":"")+KingVipIdentityStyle.colorLabel(color)+"  •  "+inventory.size()+" styles owned");
            KingVipIdentityStyle.applyGrant(d,previewName,null);updateButtons();
        });
    }
    private final Map<String,TextView> chips=new HashMap<>();
    private final java.util.Set<String> inventory=new java.util.HashSet<>();
    private boolean hasColor,ownsId;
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
            claimOwnerNumber.setVisibility(admin?android.view.View.VISIBLE:android.view.View.GONE);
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
    private void updateButtons(){
        buyNumber.setEnabled(accountOk()&&shopEnabled&&!requesting&&!ownsId&&KingShop247.number(numberInput.getText().toString())>0);
        claimOwnerNumber.setEnabled(!requesting);
        for(int j=0;j<2;j++){
            String[] keys=j==0?KingShop247.names:KingShop247.frames;
            for(int k=0;k<keys.length;k++){
                TextView chip=chips.get(keys[k]);if(chip==null)continue;
                chip.setText((j==0?KingShop247.labels[k]+"   ":KingShop247.titles[k]+"\n")+
                    (inventory.contains(keys[k])?"Owned • Wear":KingShop247.price(j==0?KingShop247.prices[k]:KingShop247.amounts[k])));
            }
        }
    }
    private void buy(String product,String key,String title,int inr){
        if(requesting||inr<=0)return;
        boolean frame="paid_frame".equals(product),number="vip_number".equals(product),equip=inventory.contains(key);
        android.app.AlertDialog.Builder confirm=new android.app.AlertDialog.Builder(this).setTitle(title)
            .setMessage(equip?"Wear this owned style for free?":KingShop247.price(inr)+"\n\n"+(!accountOk()?"Sign in to purchase.":!shopEnabled?"Purchases unavailable.":"Pay "+(inr*10)+" verified wallet Diamonds?"))
            .setNegativeButton("Cancel",null);
        TextView sample=label(frame?"♛":"KING Plus",26,gold,true);sample.setGravity(Gravity.CENTER);
        sample.setBackgroundColor(dark);sample.setMinHeight(dp(128));
        if(frame)sample.setForeground(new KingShop247.Ring(java.util.Arrays.asList(KingShop247.frames).indexOf(key)));
        else if(!number)KingShop247.paint(sample,key);
        if(!number)confirm.setView(sample);
        if(accountOk()&&(equip||shopEnabled))confirm.setPositiveButton(equip?"Wear":"Confirm",(dialog,which)->{
            if(!accountOk()||requesting||(!shopEnabled&&!equip))return;
            requesting=true;updateButtons();
            Map<String,Object> payload=new HashMap<>();payload.put("product",product);
            payload.put("action",equip?"equip":"buy");payload.put("expectedCost",inr*10);
            payload.put(number?"number":frame?"frame":"color",key);
            payload.put("requestId",UUID.randomUUID().toString().replace("-",""));
            FirebaseFunctions.getInstance().getHttpsCallable("buyVipIdentity").call(payload)
                .addOnCompleteListener(result->{if(!accountOk())return;requesting=false;updateButtons();
                    toast(result.isSuccessful()?title+" • Applied":"Check wallet and inventory • "+result.getException().getLocalizedMessage());});
        });
        confirm.show();
    }
}
