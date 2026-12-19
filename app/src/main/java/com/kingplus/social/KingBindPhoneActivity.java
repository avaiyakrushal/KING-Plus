package com.kingplus.social;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import com.google.firebase.FirebaseException;
import com.google.firebase.auth.*;
import java.util.concurrent.TimeUnit;

public class KingBindPhoneActivity extends Activity {
    private FirebaseAuth auth;
    private String owner, verificationId, requestedNumber;
    private EditText number, code;
    private Button send, verify, change;
    private TextView status;
    private boolean verifying, awaitingSms;
    private int attempt;

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        auth=FirebaseAuth.getInstance();
        FirebaseUser user=auth.getCurrentUser();
        owner=state==null?(user==null?"":user.getUid()):state.getString("owner","");
        ScrollView scroll=new ScrollView(this);
        LinearLayout form=new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        int pad=Math.round(18*getResources().getDisplayMetrics().density);
        form.setPadding(pad,pad,pad,pad);
        scroll.addView(form);
        scroll.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(0,insets.getSystemWindowInsetTop(),0,insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(scroll);
        Button back=button(form,"Back");
        back.setOnClickListener(v->finish());
        TextView heading=new TextView(this);
        heading.setText("Account phone number");heading.setTextSize(23);form.addView(heading);
        status=new TextView(this);status.setTextSize(16);form.addView(status);
        if(!sameOwner()){status.setText("Sign in to manage your phone number.");return;}
        status.setText(user.getPhoneNumber()==null?"Verify a number to link it to your KING account.":"Linked number: "+user.getPhoneNumber());
        number=new EditText(this);number.setSingleLine();number.setInputType(InputType.TYPE_CLASS_PHONE);
        number.setHint("Phone number with country code");number.setContentDescription(number.getHint());form.addView(number);
        send=button(form,"Send verification code");
        code=new EditText(this);code.setSingleLine();code.setInputType(InputType.TYPE_CLASS_NUMBER);
        code.setHint("6-digit SMS code");code.setContentDescription(code.getHint());form.addView(code);
        verify=button(form,"Verify number");
        change=button(form,"Change number");
        send.setOnClickListener(v->requestCode());
        verify.setOnClickListener(v->{
            String digits=code.getText().toString().trim();
            if(!digits.matches("[0-9]{6}")){code.setError("Enter the six-digit code");return;}
            if(verificationId!=null)apply(PhoneAuthProvider.getCredential(verificationId,digits));
        });
        change.setOnClickListener(v->{attempt++;verificationId=null;code.setText("");status.setText("Enter your phone number.");showCode(false);});
        if(state!=null){awaitingSms=state.getBoolean("awaitingSms");verificationId=state.getString("verification");requestedNumber=state.getString("number");number.setText(requestedNumber);}
        showCode(verificationId!=null);
        if(verificationId!=null)status.setText("Enter the code sent to "+requestedNumber);
    }

    @Override protected void onStart(){
        super.onStart();
        if(awaitingSms && sameOwner() && verificationId==null && !verifying)requestCode();
    }
    private Button button(LinearLayout form,String label){
        Button button=new Button(this);button.setText(label);button.setAllCaps(false);form.addView(button);return button;
    }
    private boolean sameOwner(){
        FirebaseUser user=auth.getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&user!=null&&owner.equals(user.getUid());
    }
    private void showCode(boolean waiting){
        send.setVisibility(waiting?View.GONE:View.VISIBLE);
        number.setEnabled(!waiting);send.setEnabled(true);
        code.setVisibility(waiting?View.VISIBLE:View.GONE);
        verify.setVisibility(waiting?View.VISIBLE:View.GONE);
        change.setVisibility(waiting?View.VISIBLE:View.GONE);
    }
    private void requestCode(){
        if(!sameOwner()){finish();return;}
        requestedNumber=number.getText().toString().replaceAll("[ ()-]","");
        if(!requestedNumber.matches("[+][1-9][0-9]{6,14}")){number.setError("Include the country code, for example +91");return;}
        awaitingSms=true;
        int current=++attempt;
        number.setEnabled(false);send.setEnabled(false);status.setText("Requesting SMS…");
        PhoneAuthProvider.verifyPhoneNumber(PhoneAuthOptions.newBuilder(auth).setActivity(this)
            .setPhoneNumber(requestedNumber).setTimeout(60L,TimeUnit.SECONDS)
            .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                @Override public void onVerificationCompleted(PhoneAuthCredential credential){
                    if(current==attempt&&sameOwner())apply(credential);
                }
                @Override public void onVerificationFailed(FirebaseException error){
                    if(current!=attempt||!sameOwner())return;
                    awaitingSms=false;verificationId=null;showCode(false);status.setText(error.getLocalizedMessage());
                }
                @Override public void onCodeSent(String id,PhoneAuthProvider.ForceResendingToken token){
                    if(current!=attempt||!sameOwner()||verifying)return;
                    awaitingSms=false;verificationId=id;showCode(true);status.setText("Enter the code sent to "+requestedNumber);
                }
            }).build());
    }
    private void apply(PhoneAuthCredential credential){
        if(!sameOwner()||verifying)return;
        awaitingSms=false;verifying=true;
        verify.setEnabled(false);change.setEnabled(false);
        FirebaseUser user=auth.getCurrentUser();
        com.google.android.gms.tasks.Task<?> update=user.getPhoneNumber()==null
            ?user.linkWithCredential(credential):user.updatePhoneNumber(credential);
        update.addOnCompleteListener(result->{
            if(!sameOwner())return;
            verifying=false;verify.setEnabled(true);change.setEnabled(true);
            if(result.isSuccessful()){
                Toast.makeText(this,"Phone number verified and saved",Toast.LENGTH_LONG).show();finish();
            }else{
                showCode(verificationId!=null);
                Exception error=result.getException();
                status.setText(error instanceof FirebaseAuthRecentLoginRequiredException?
                    "Sign in again, then return here to change your phone number.":
                    error==null?"Verification failed. Try again.":error.getLocalizedMessage());
            }
        });
    }
    @Override protected void onSaveInstanceState(Bundle state){
        super.onSaveInstanceState(state);
        state.putBoolean("awaitingSms",awaitingSms);
        state.putString("owner",owner);state.putString("verification",verificationId);state.putString("number",requestedNumber);
    }
}
