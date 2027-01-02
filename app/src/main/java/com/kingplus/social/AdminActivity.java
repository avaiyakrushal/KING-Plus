package com.kingplus.social;

import android.app.Activity;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.AggregateQuerySnapshot;
import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.functions.FirebaseFunctionsException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Switch;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

public class AdminActivity extends Activity {
    private final int BG = 0xff111522;
    private final int CARD = 0xff242b47;
    private final int PURPLE = 0xff7146ec;
    private LinearLayout page;
    private ListenerRegistration reportsListener;
    private EditText announcementInput;
    private Switch announcementEnabled, maintenanceMode;
    private TextView overviewText, settingsStatus;
    private Button saveSettingsButton, loadSettingsButton, refreshOverviewButton;
    private boolean settingsLoaded, settingsBusy, overviewBusy;
    private String verifiedAdminUid;

    private boolean sessionActive() {
        FirebaseUser current = FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing() && !isDestroyed() && current != null && current.getUid().equals(verifiedAdminUid);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) { base("Admin Dashboard", "Firebase sign-in required"); text("Sign in with a real Firebase account first.", Color.WHITE); return; }
        base("Owner Console", "Checking trusted owner claim…");
        user.getIdToken(true).addOnSuccessListener(token -> {
            FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
            if(isFinishing()||isDestroyed())return;
            boolean admin = current!=null && user.getUid().equals(current.getUid()) && Boolean.TRUE.equals(token.getClaims().get("admin"));
            if (!admin) {
                base("Owner Console", "Access denied");
                text("This account does not have the Firebase custom claim admin=true. Normal users cannot read moderation reports or alter server wallets.", Color.WHITE);
                button("Close", CARD, v -> finish());
                return;
            }
            verifiedAdminUid = current.getUid();
            renderAdmin();
        }).addOnFailureListener(e -> {
            if(isFinishing()||isDestroyed())return;
            base("Owner Console","Permission verification failed");
            text("Could not refresh trusted Firebase permissions. Check your connection and retry.",Color.WHITE);
            button("Retry",PURPLE,v->recreate());
            button("Close",CARD,v->finish());
        });
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private void base(String title, String subtitle) {
        if (reportsListener != null) { reportsListener.remove(); reportsListener = null; }
        ScrollView scroll = new ScrollView(this); scroll.setBackgroundColor(BG); scroll.setFillViewport(true);
        page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(20),dp(26),dp(20),dp(36)); scroll.addView(page); setContentView(scroll);
        TextView h = text(title, Color.WHITE); h.setTextSize(27); h.setTypeface(null, android.graphics.Typeface.BOLD);
        TextView s = text(subtitle, 0xffc5bfd8); s.setTextSize(14);
    }
    private TextView text(String value, int color) { TextView t=new TextView(this); t.setText(value); t.setTextColor(color); t.setTextSize(15); t.setPadding(dp(4),dp(8),dp(4),dp(8)); page.addView(t,new LinearLayout.LayoutParams(-1,-2)); return t; }
    private Button button(String value, int color, View.OnClickListener action) { Button b=new Button(this); b.setText(value); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundColor(color); b.setOnClickListener(action); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.setMargins(0,dp(4),0,dp(4)); page.addView(b,p); return b; }
    private EditText input(String hint) { EditText e=new EditText(this); e.setHint(hint); e.setSingleLine(true); e.setTextColor(Color.WHITE); e.setHintTextColor(0xffaaa3bc); e.setBackgroundColor(CARD); e.setPadding(dp(12),0,dp(12),0); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52)); p.setMargins(0,dp(4),0,dp(4)); page.addView(e,p); return e; }

    private void renderAdmin() {
        base("Owner Console", "App-wide controls • operations • moderation");
        text("Only a Firebase account with the trusted admin=true claim can open this console. Settings are saved by Cloud Functions; private messages and credentials are never exposed here.", 0xffffd768);
        text("App settings", Color.WHITE).setTextSize(20);
        announcementEnabled = new Switch(this); announcementEnabled.setText("Show app-wide announcement"); announcementEnabled.setTextColor(Color.WHITE); page.addView(announcementEnabled);
        maintenanceMode = new Switch(this); maintenanceMode.setText("Show maintenance notice at app launch"); maintenanceMode.setTextColor(Color.WHITE); page.addView(maintenanceMode);
        announcementInput = input("Announcement shown to signed-in users (max 300 chars)");
        announcementInput.setSingleLine(false);
        announcementInput.setMinLines(2);
        announcementInput.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(300)});
        announcementInput.getLayoutParams().height = -2;
        settingsStatus = text("Checking saved settings…", 0xffc5bfd8);
        loadSettingsButton = button("Load saved app settings", CARD, v -> loadOwnerSettings());
        saveSettingsButton = button("Save app settings", PURPLE, v -> saveOwnerSettings());
        setSettingsEditable(false);
        text("Operations overview", Color.WHITE).setTextSize(20);
        overviewText=text("Loading operations overview…",0xffc5bfd8);
        refreshOverviewButton = button("Refresh owner overview", CARD, v -> loadOwnerOverview());
        text("Agency, Agent and recharge requests are available in Agency & Agent Recharge on Me/Profile.", 0xffc5bfd8);
        loadOwnerSettings(); loadOwnerOverview();
        text("Moderation and account controls", Color.WHITE).setTextSize(20);
        EditText banUid = input("User UID to ban");
        EditText banReason = input("Ban reason");
        button("Ban user", PURPLE, v -> {
            String uid=banUid.getText().toString().trim(); String reason=banReason.getText().toString().trim();
            if(uid.isEmpty()){banUid.setError("UID required");return;}
            CloudBackend.banUser(uid,reason,(ok,m)->runOnUiThread(()->toast(m)));
        });
        EditText walletUid = input("Wallet user UID");
        EditText delta = input("Coin adjustment, e.g. 100 or -50");
        EditText walletReason = input("Adjustment reason");
        button("Apply server wallet adjustment", CARD, v -> {
            try {
                long amount=Long.parseLong(delta.getText().toString().trim());
                if(walletUid.getText().toString().trim().isEmpty()){walletUid.setError("UID required");return;}
                CloudBackend.adjustWallet(walletUid.getText().toString().trim(),amount,walletReason.getText().toString().trim(),(ok,m)->runOnUiThread(()->toast(m)));
            } catch(Exception ex){delta.setError("Enter a whole number");}
        });
        text("Moderation reports", Color.WHITE).setTextSize(20);
        LinearLayout list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL); page.addView(list,new LinearLayout.LayoutParams(-1,-2));
        reportsListener = FirebaseFirestore.getInstance().collection("reports").orderBy("createdAt", Query.Direction.DESCENDING).limit(40)
            .addSnapshotListener((snap,error)->{
                if(error!=null){toast("Report load failed: "+safe(error.getLocalizedMessage()));return;}
                list.removeAllViews();
                if(snap==null||snap.isEmpty()){ TextView empty=new TextView(this); empty.setText("No moderation reports."); empty.setTextColor(0xffc5bfd8); empty.setPadding(dp(8),dp(10),dp(8),dp(10)); list.addView(empty); return; }
                for(DocumentSnapshot doc:snap.getDocuments()) addReportCard(list,doc);
            });
        button("Close dashboard", CARD, v -> finish());
    }

    private void setSettingsEditable(boolean enabled) {
        settingsLoaded = enabled;
        announcementEnabled.setEnabled(enabled);
        maintenanceMode.setEnabled(enabled);
        announcementInput.setEnabled(enabled);
        saveSettingsButton.setEnabled(enabled);
    }

    private String ownerError(Exception error) {
        if (error instanceof com.google.firebase.functions.FirebaseFunctionsException) {
            com.google.firebase.functions.FirebaseFunctionsException f =
                (com.google.firebase.functions.FirebaseFunctionsException) error;
            if (f.getCode() == com.google.firebase.functions.FirebaseFunctionsException.Code.NOT_FOUND)
                return "NOT_FOUND — Owner backend endpoint unavailable. Check Firebase project, region and deployment.";
            return f.getCode().name() + " — " + safe(f.getLocalizedMessage());
        }
        return safe(error.getLocalizedMessage());
    }

    private void finishSettingsLoad(String message, boolean valid) {
        settingsBusy = false;
        loadSettingsButton.setEnabled(true);
        setSettingsEditable(valid);
        settingsStatus.setText(message);
    }

    private void loadOwnerSettings() {
        if (!sessionActive() || settingsBusy) return;
        settingsBusy = true;
        setSettingsEditable(false);
        loadSettingsButton.setEnabled(false);
        settingsStatus.setText("Loading saved settings…");
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("getOwnerConsoleSnapshot").call()
            .addOnSuccessListener(result -> {
                if (!sessionActive()) return;
                Object settings = result.getData() instanceof java.util.Map
                    ? ((java.util.Map<?,?>)result.getData()).get("settings") : null;
                if (!(settings instanceof java.util.Map)) {
                    finishSettingsLoad("Invalid backend settings response. Retry.", false);
                    return;
                }
                java.util.Map<?,?> values = (java.util.Map<?,?>)settings;
                if (!(values.get("announcementEnabled") instanceof Boolean)
                    || !(values.get("maintenanceMode") instanceof Boolean)
                    || !(values.get("announcement") instanceof String)) {
                    finishSettingsLoad("Incomplete backend settings response. Retry.", false);
                    return;
                }
                announcementEnabled.setChecked(Boolean.TRUE.equals(values.get("announcementEnabled")));
                maintenanceMode.setChecked(Boolean.TRUE.equals(values.get("maintenanceMode")));
                announcementInput.setText((String)values.get("announcement"));
                finishSettingsLoad("Saved settings loaded.", true);
            }).addOnFailureListener(e -> {
                if (!sessionActive()) return;
                finishSettingsLoad(missingEndpoint(e)
                    ? "App settings require the owner settings service. It is currently unavailable."
                    : "Settings load failed: " + ownerError(e), false);
            });
    }

    private void saveOwnerSettings() {
        if (!sessionActive() || !settingsLoaded || settingsBusy) return;
        java.util.Map<String,Object> values = new java.util.HashMap<>();
        values.put("announcementEnabled", announcementEnabled.isChecked());
        values.put("maintenanceMode", maintenanceMode.isChecked());
        values.put("announcement", announcementInput.getText().toString().trim());
        settingsBusy = true;
        setSettingsEditable(false);
        loadSettingsButton.setEnabled(false);
        settingsStatus.setText("Saving settings…");
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("updateOwnerAppSettings").call(values)
            .addOnSuccessListener(result -> {
                if (!sessionActive()) return;
                settingsBusy = false;
                loadSettingsButton.setEnabled(true);
                loadOwnerSettings();
            }).addOnFailureListener(e -> {
                if (sessionActive()) finishSettingsLoad("Settings save failed: " + ownerError(e) + " Reload before retrying.", false);
            });
    }

    private void finishOverview(String value) {
        overviewBusy = false;
        refreshOverviewButton.setEnabled(true);
        overviewText.setText(value);
    }

    private void loadOwnerOverview() {
        if (!sessionActive() || overviewBusy) return;
        overviewBusy = true;
        refreshOverviewButton.setEnabled(false);
        overviewText.setText("Loading operations overview…");
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("getOwnerConsoleSnapshot").call()
            .addOnSuccessListener(result -> {
                if (!sessionActive()) return;
                Object metrics = result.getData() instanceof java.util.Map
                    ? ((java.util.Map<?,?>)result.getData()).get("metrics") : null;
                if (!(metrics instanceof java.util.Map)) {
                    finishOverview("Invalid backend overview response. Retry.");
                    return;
                }
                java.util.Map<?,?> m = (java.util.Map<?,?>)metrics;
                for (String key : new String[]{"accounts","profiles","rooms","openReports","agencies","agents"}) {
                    if (!(m.get(key) instanceof Number)) {
                        finishOverview("Incomplete backend overview response. Retry.");
                        return;
                    }
                }
                finishOverview("Accounts: "+m.get("accounts")+"  •  Public profiles: "+m.get("profiles")+
                    "\nRoom records (total): "+m.get("rooms")+"  •  Open reports: "+m.get("openReports")+
                    "\nAgencies: "+m.get("agencies")+"  •  Agents: "+m.get("agents"));
            }).addOnFailureListener(e -> {
                if (!sessionActive()) return;
                if (missingEndpoint(e)) loadFirestoreOverview();
                else finishOverview("Overview load failed: " + ownerError(e));
            });
    }

    private boolean missingEndpoint(Exception error) {
        return error instanceof FirebaseFunctionsException
            && ((FirebaseFunctionsException) error).getCode() == FirebaseFunctionsException.Code.NOT_FOUND;
    }

    private void loadFirestoreOverview() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String[] labels = {"Accounts", "Public profiles", "Room records (total)", "Open reports", "Agencies", "Agents"};
        Query[] queries = {
            db.collection("users"), db.collection("public_profiles"), db.collection("live_rooms"),
            db.collection("reports").whereIn("status", Arrays.asList("new", "reviewing")),
            db.collection("king_agencies"), db.collection("king_agents")
        };
        List<Task<AggregateQuerySnapshot>> counts = new ArrayList<>();
        for (Query query : queries) counts.add(query.count().get(AggregateSource.SERVER));
        Tasks.whenAllComplete(counts).addOnCompleteListener(done -> {
            if (!sessionActive()) return;
            StringBuilder summary = new StringBuilder();
            for (int i = 0; i < counts.size(); i++) {
                Task<AggregateQuerySnapshot> count = counts.get(i);
                if (i > 0) summary.append("\n");
                summary.append(labels[i]).append(": ");
                if (count.isSuccessful()) summary.append(count.getResult().getCount());
                else summary.append("Unavailable");
            }
            finishOverview(summary.toString());
        });
    }

    private void addReportCard(LinearLayout list, DocumentSnapshot doc) {
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL); card.setPadding(dp(12),dp(10),dp(12),dp(10)); card.setBackgroundColor(CARD);
        String target=doc.getString("target"); String reason=doc.getString("reason"); String status=doc.getString("status");
        TextView info=new TextView(this); info.setText("Target: "+(target==null?"?":target)+"\nReason: "+(reason==null?"?":reason)+"\nStatus: "+(status==null?"new":status)); info.setTextColor(Color.WHITE); info.setTextSize(14); card.addView(info);
        LinearLayout actions=new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
        String requester=doc.getString("reporterUid");
        if(target!=null&&target.startsWith("Support • ")&&KingDocumentId10036.valid(requester)){
            Button reply=new Button(this);reply.setText("Open support chat");reply.setAllCaps(false);
            reply.setOnClickListener(v->{
                if(!sessionActive())return;
                startActivity(new android.content.Intent(this,ChatActivity.class)
                    .putExtra("peerUid",requester).putExtra("peerName","KING member"));
            });
            card.addView(reply);
        }
        Button resolve=new Button(this); resolve.setText("Resolve"); resolve.setAllCaps(false); resolve.setOnClickListener(v->CloudBackend.moderateReport(doc.getId(),"resolved",(ok,m)->runOnUiThread(()->toast(m))));
        Button dismiss=new Button(this); dismiss.setText("Dismiss"); dismiss.setAllCaps(false); dismiss.setOnClickListener(v->CloudBackend.moderateReport(doc.getId(),"dismissed",(ok,m)->runOnUiThread(()->toast(m))));
        actions.addView(resolve,new LinearLayout.LayoutParams(0,dp(48),1)); actions.addView(dismiss,new LinearLayout.LayoutParams(0,dp(48),1)); card.addView(actions);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(5),0,dp(5)); list.addView(card,p);
    }

    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private String safe(String v){return v==null||v.trim().isEmpty()?"unknown error":v;}
    @Override protected void onDestroy(){if(reportsListener!=null)reportsListener.remove();super.onDestroy();}
}
