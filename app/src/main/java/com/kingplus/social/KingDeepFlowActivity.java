package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Deep, stateful navigation layer for KING Plus.
 * Keeps nested option -> sub-option -> detail flows inside one predictable stack,
 * while delegating live/social/game work to the real activities that own it.
 */
public class KingDeepFlowActivity extends Activity {
    private static final int YELLOW=0xffffdf19, INK=0xff211b29, MUTED=0xff81798b, WHITE=0xffffffff;
    private final ArrayDeque<String> stack=new ArrayDeque<>();
    private String route="profile_menu", roomId="", roomName="KING Room";
    private LinearLayout body;
    private final Bundle menuQueries=new Bundle();
    private String restoreSlot355,restoreCategory355,restoreItem355;
    private android.os.Bundle restorePicker355;
    private String requested348="";
    private int historyDirection350;
    private final java.util.Set<View> searchOnly350=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<View,Boolean>());
    private final Bundle menuOffsets=new Bundle();
    private ScrollView pageScroll;
    private void rememberPage(){
        if(pageScroll!=null)menuOffsets.putInt(route,pageScroll.getScrollY());
        if(body!=null && body.getTag() instanceof String)menuQueries.putString(route,(String)body.getTag());
    }
    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        rememberPage();
        KingStyleShelf351 open=body==null?null:body.findViewWithTag("inline351");
        if(open!=null){
            out.putString("slot355",(String)((View)open.getParent()).getTag());
            out.putString("category355",open.category());out.putString("item355",open.selected());
            out.putBundle("picker355",open.snapshot355());
        }
        out.putString("page",route);out.putInt("giftDirection",historyDirection350);
        out.putStringArrayList("parents",new ArrayList<>(stack));
        out.putBundle("queries",menuQueries);
        out.putBundle("offsets",menuOffsets);out.putString("panel348",requested348);
    }
    private boolean showLockedMedals;
    private SharedPreferences prefs, mainPrefs;
    private FirebaseFirestore db; private FirebaseUser me;

    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("king_deep_flow",MODE_PRIVATE);mainPrefs=getSharedPreferences("MainActivity",MODE_PRIVATE);try{db=FirebaseFirestore.getInstance();me=FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}String r=getIntent().getStringExtra("route");if(r!=null&&!r.isEmpty())route=r;roomId=safe(getIntent().getStringExtra("roomId"),"");roomName=safe(getIntent().getStringExtra("roomName"),"KING Room");
        if(b!=null && b.containsKey("page")){
            restoreSlot355=b.getString("slot355");restoreCategory355=b.getString("category355");
            restoreItem355=b.getString("item355");restorePicker355=b.getBundle("picker355");
            route=b.getString("page",route);historyDirection350=b.getInt("giftDirection",0);
            stack.addAll(b.getStringArrayList("parents"));
            requested348=b.getString("panel348","");menuQueries.putAll(b.getBundle("queries"));menuOffsets.putAll(b.getBundle("offsets"));
        }
        render();}
    private int dp(int n){return(int)(n*getResources().getDisplayMetrics().density+.5f);}
    private String safe(String s,String f){return s==null||s.trim().isEmpty()?f:s.trim();}
    private GradientDrawable bg(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private TextView tv(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(null,Typeface.BOLD);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(dp(12),dp(6),dp(12),dp(6));return t;}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    private boolean dark(){return route.startsWith("party_")||route.startsWith("gift_")||route.startsWith("game_")||route.startsWith("vip")||route.startsWith("noble")||route.startsWith("music_")||route.startsWith("video_");}
    private int fg(){return dark()?Color.WHITE:INK;} private int bgc(){return dark()?0xff171420:0xfff8f7fb;} private int card(){return dark()?0xff292535:WHITE;} private int sub(){return dark()?0xffaaa2b5:MUTED;}

    @Override protected void onResume(){
        super.onResume();
        if(db==null)return;
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        if(me!=null&&(current==null||!me.getUid().equals(current.getUid()))){finish();return;}
        if(current!=null&&me==null){me=current;render();}
    }
    private void render(){
        searchOnly350.clear();
        boolean d=dark();LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bgc());
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root,(view,insets)->{
            androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars()
                |androidx.core.view.WindowInsetsCompat.Type.displayCutout());
            view.setPadding(bars.left,bars.top,bars.right,bars.bottom);
            return insets;
        });
        LinearLayout head=(LinearLayout)getLayoutInflater().inflate(R.layout.king_deepflow_header,root,false);
        TextView back=head.findViewById(R.id.king_ui_back);
        back.setText("‹");back.setTextSize(38);back.setTextColor(fg());
        back.setOnClickListener(v->back());
        TextView title=head.findViewById(R.id.king_ui_title);
        title.setText(titleFor(route));
        title.setAutoSizeTextTypeUniformWithConfiguration(14,21,1,android.util.TypedValue.COMPLEX_UNIT_SP);
        title.setTypeface(null,Typeface.BOLD);title.setTextColor(fg());
        TextView close=head.findViewById(R.id.king_ui_close);
        close.setText("✕");close.setTextSize(22);close.setTextColor(fg());
        if(route.equals("profile_menu"))close.setOnClickListener(v->finish());
        else {
            close.setContentDescription("Return to Me");
            close.setOnClickListener(v->finish());
        }
        root.addView(head);
        boolean searchable=java.util.Arrays.asList("profile_menu","profile_center","settings","party_tools",
            "party_settings","party_management","party_admin","social_center","privilege_pack","help",
            "gift_center","game_center","music_center","rules","discover_center").contains(route);
        android.widget.SearchView search=searchable?new android.widget.SearchView(this):null;
        if(search!=null){
            search.setIconifiedByDefault(false);
            search.setSaveEnabled(false);
            search.setBackground(KingMeIcon349.card(dp(16),d));
            int fieldId=getResources().getIdentifier("search_src_text","id","android");
            TextView input=fieldId==0?null:search.findViewById(fieldId);
            if(input!=null){input.setTextColor(fg());input.setHintTextColor(sub());input.setTextSize(15);}
            search.setQueryHint("profile_menu".equals(route)?"Search all Me options":"Search these options");
            root.addView(search,new LinearLayout.LayoutParams(-1,dp(48)));
        }
        ScrollView sc=new ScrollView(this);pageScroll=sc;body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(12),dp(8),dp(12),dp(30));sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
        if(search!=null){
            final LinearLayout options=body;
            search.setOnQueryTextListener(new android.widget.SearchView.OnQueryTextListener(){
                public boolean onQueryTextSubmit(String value){search.clearFocus();return true;}
                public boolean onQueryTextChange(String value){
                    filterProfileOptions(options,value);sc.scrollTo(0,0);
                    return true;
                }
            });
        }
        String rendered=route;
        switch(route){
            case "room_picker":roomPicker348();break;
            case "detail_backpack348":openPartyPanel940("backpack348");break;
            case "agency": KingAgencyAccess9982.check(this,allowed->{
                if(isFinishing()||isDestroyed()||!"agency".equals(route))return;
                if(allowed){startActivity(new Intent(this,KingAgency9982Activity.class));back();}
                else {toast("Agency options are available only to approved accounts.");back();}
            });break;
            case "detail_browse349":openPartyPanel940("room348");break;
            case "style_center":styles349();break;
            case "profile_menu": profileMenu();break; case "data_center": dataCenter();break;
            case "coin_mall": case "web_diamond": startActivity(new Intent(this,KingRecharge974Activity.class));back();break;
            case "privilege_pack": privilegePack();break; case "privilege_shop": startActivity(new Intent(this,KingVipIdentityShopActivity.class));back();break;
            case "vip": startActivity(new Intent(this,KingVipVisualActivity.class));back();break; case "vip_rules": vipRules();break;
            case "noble": startActivity(new Intent(this,KingMeVerifiedPrestige9988Activity.class));back();break;
            case "wallet": wallet();break; case "wallet_history": walletHistory();break; case "settings": settings();break; case "settings_account":settingsAccount();break;case "settings_privacy":openMeCloud9984("privacy");break;case "settings_notifications":openMeCloud9984("notifications");break;case "settings_network":settingsNetwork();break;
            case "help":help();break;case "rules":rules();break;case "party_play":partyPlay();break;case "party_templates":partyTemplates();break;case "party_events":partyEvents();break;case "party_tools":partyTools();break;case "party_settings":partySettings();break;case "party_management":partyManagement();break;case "party_admin":partyAdmin();break;
            case "ui_design_library": designLibrary9934();break;case "drawable_library": drawableLibrary9935();break;
            case "gift_center":giftCenter();break;case "gift_wall":giftWall();break;case "gift_history":giftHistory();break;case "gift_wish":giftWish();break;case "gift_lucky":giftLucky();break;
            case "game_center":gameCenter();break;case "game_hot":gameHot();break;case "game_party":gameParty();break;case "game_team":gameTeam();break;
            case "music_center":musicCenter();break;case "video_center":videoCenter();break;case "task_center":taskCenter();break;case "event_center":eventCenter();break;case "profile_center":profileCenter();break;case "level_center":levelCenter();break;case "medal_center":medalCenter();break;case "social_center":socialCenter();break;case "discover_center":discoverCenter();break;case "report_history":reportHistory9981();break;
            case "detail_frames": body.addView(new KingStyleShelf351(this,"Frames",null),-1,dp(530));break;
            case "detail_entrance": body.addView(new KingStyleShelf351(this,"Entrances",null),-1,dp(530));break;
            case "detail_chat_bubble": body.addView(new KingStyleShelf351(this,"Bubbles",null),-1,dp(530));break;
            case "detail_name_badge": openWardrobe("Badges",true);break;
            case "detail_music_library": openPartyPanel940("music");break;
            case "detail_song_request": openPartyPanel940("song");break;
            case "detail_ktv_queue": openPartyPanel940("ktv");break;
            case "detail_radio_queue": openPartyPanel940("radio");break;
            case "detail_room_theme": openPartyPanel940("theme");break;
            case "detail_room_seats": case "detail_vip_seat": openPartyPanel940("seats");break;
            case "detail_billboard": openPartyPanel940("billboard");break;
            case "detail_cohosts": openPartyPanel940("admins");break;
            case "detail_banned": openPartyPanel940("banned");break;
            case "detail_room_name": openPartyPanel940("rename");break;
            case "detail_room_category": openPartyPanel940("category");break;
            case "detail_room_privacy": openPartyPanel940("entrance_settings");break;
            case "detail_room_password": openPartyPanel940("room_password");break;
            case "detail_mute": openPartyPanel940("moderation");break;
            case "detail_close_room": openPartyPanel940("close_room");break;
            case "detail_seat_requests": openPartyPanel940("seat_requests");break;
            case "detail_room_announcement": openPartyPanel940("announcement");break;
            case "detail_room_income": openPartyPanel940("data");break;
            case "detail_atmosphere": openPartyPanel940("atmosphere");break;
            case "detail_host_role": openPartyPanel940("host");break;
            case "detail_group": openPartyPanel940("channel");break;
            case "detail_gift_ranking": openPartyPanel940("ranking");break;
            case "detail_friend_broadcast": openPartyPanel940("broadcast");break;
            case "login_devices":loginDevices940();break;
            case "detail_bind_phone":startActivity(new Intent(this,KingBindPhoneActivity.class));break;
            case "detail_edit_profile":openMeAction9981("edit_profile");break;
            case "detail_profile_visitors":openMeAction9981("profile_visitors");break;
            case "detail_profile_about":openMeAction9981("profile_about");break;
            case "detail_profile_gallery":openMeAction9981("profile_gallery");break;
            case "detail_profile_videos":openMeAction9981("profile_videos");break;
            case "detail_profile_liked":openCommunity("Liked");break;
            case "detail_profile_share":openMeAction9981("share_profile");break;
            case "detail_profile_notifications":openMeAction9981("notifications");break;
            case "detail_profile_favorites":startActivity(new Intent(this,KingSavedRooms9990Activity.class).putExtra("tab","favorites"));break;
            case "detail_profile_recent":startActivity(new Intent(this,KingSavedRooms9990Activity.class).putExtra("tab","recent"));break;
            case "detail_delete_account":openMeAction9981("account_delete");break;
            case "detail_profile_safety":openMeCloud9984("privacy");break;
            case "detail_help_safety":safetyHelp9981();break;
            case "detail_blocked":openMeCloud9984("blocked");break;
            case "detail_reports":go("report_history");break;
            case "detail_language":language9981();break;
            case "detail_storage":storage9981();break;
            case "detail_about":about9981();break;
            case "detail_rules_community":communityGuidelines();break;
            case "detail_rules_privacy":policyPage9981("privacy");break;
            case "detail_rules_terms":policyPage9981("terms");break;
            case "detail_help_login":help9981("login");break;
            case "detail_help_party":help9981("party");break;
            case "detail_help_gift":help9981("gift");break;
            case "detail_help_games":help9981("games");break;
            case "detail_rules_games":fairPlay9981();break;
            case "detail_vip_identity": startActivity(new Intent(this,KingVipIdentityShopActivity.class));break;
            case "detail_vip_1_9": vipTier214(1);break;
            case "detail_vip_10_19": vipTier214(10);break;
            case "detail_vip_20_34": vipTier214(20);break;
            case "detail_vip_35_49": vipTier214(30);break;
            case "detail_vip_50": vipTier214(30);break;
            case "detail_audio_settings": audioControls214();break;
            case "detail_voice_filter": voiceFilter214();break;
            case "detail_beauty": cameraControls214();break;
            case "detail_media_recovery": mediaRecovery214();break;
            default:detail(route);break;
        }
        if(!rendered.equals(route)||isFinishing())return;
        if(body.getChildCount()==0 && !"agency".equals(route)){
            back();
            return;
        }
        if(searchable){
            TextView empty=tv("No matching options",14,sub(),false);
            empty.setTag("empty-options");empty.setText("No matching options  ·  Clear search");
            empty.setGravity(Gravity.CENTER);empty.setMinHeight(dp(56));
            empty.setOnClickListener(v->{search.setQuery("",false);search.clearFocus();});
            empty.setVisibility(View.GONE);
            body.addView(empty);
            search.setQuery(menuQueries.getString(route,""),false);
            search.clearFocus();
            if("profile_menu".equals(route)&&getIntent().getBooleanExtra("focusSearch350",false)){
                getIntent().removeExtra("focusSearch350");
                search.post(()->{
                    if(!search.isAttachedToWindow())return;
                    search.requestFocus();
                    android.view.inputmethod.InputMethodManager keyboard=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    if(keyboard!=null)keyboard.showSoftInput(search.findFocus()==null?search:search.findFocus(),0);
                });
            }
        }
        int offset=menuOffsets.getInt(route);
        if(offset>0)sc.post(()->sc.scrollTo(0,offset));
    }
    private void filterProfileOptions(LinearLayout options,String value){
        String query=value.trim().toLowerCase(java.util.Locale.ROOT);
        options.setTag(query);
        View sectionTitle=null;
        boolean hasMatch=false;
        int matches=0;
        for(int i=0;i<options.getChildCount();i++){
            View item=options.getChildAt(i);
            if(item instanceof TextView&&"options-heading".equals(item.getTag())){
                sectionTitle=item;
                sectionTitle.setVisibility(query.isEmpty()?View.VISIBLE:View.GONE);
                hasMatch=false;
            }else if(item.getContentDescription()!=null){
                String words=item.getContentDescription().toString().toLowerCase(java.util.Locale.ROOT);
                boolean visible=!query.isEmpty()||!searchOnly350.contains(item);
                for(String term:query.split("\\s+"))if(!words.contains(term)){visible=false;break;}
                item.setVisibility(visible?View.VISIBLE:View.GONE);
                if(visible){
                    matches++;
                    if(!hasMatch&&sectionTitle!=null)sectionTitle.setVisibility(View.VISIBLE);
                    hasMatch=true;
                }
            }else if(!"empty-options".equals(item.getTag()))item.setVisibility(query.isEmpty()?View.VISIBLE:View.GONE);
        }
        View empty=options.findViewWithTag("empty-options");
        if(empty!=null)empty.setVisibility(matches==0&&!query.isEmpty()?View.VISIBLE:View.GONE);
    }

    private String titleFor(String r){
        switch(r){
            case "profile_menu":return "All Me options";
            case "style_center":return "Style Center";
            case "detail_frames":return "Avatar Frames";
            case "detail_entrance":return "Entrance Effects";
            case "detail_chat_bubble":return "Chat Bubbles";
            case "game_center":return "Game Center";
            case "game_hot":return "Quick games";
            case "game_party":return "Party games";
            case "party_events":return "Room activities";
            case "party_templates":return "Room templates";
            case "party_tools":return "Party tools";
            case "party_play":return "Play Center";
            case "detail_help_login":return "Sign-in help";
            case "detail_help_party":return "Party help";
            case "detail_help_gift":return "Gift help";
            case "detail_help_games":return "Games help";
            case "detail_help_safety":return "Safety Center";
            case "detail_rules_community":return "Community rules";
            case "detail_rules_games":return "Fair play";
            case "detail_rules_privacy":return "Privacy";
            case "detail_rules_terms":return "Terms of service";
            case "detail_audio_settings":return "Voice diagnostics";
            case "detail_beauty":return "Video diagnostics";
            case "detail_media_recovery":return "Connection recovery";
            case "gift_wish":return "Gift Wish";
            case "task_center":return "Daily Check-in";
            case "wallet_history":return "Transaction History";
            case "social_center":return "Social Media";
            case "discover_center":return "Rankings";
            case "privilege_pack":return "Privilege Pack";
            case "party_settings":return "Room Settings";
            case "party_management":return "Room Management";
            case "party_admin":return "Administrators";
            case "game_team":return "Live Room Games";
            case "detail_language":return "Language";
            case "detail_storage":return "Storage";
            case "detail_about":return "About KING Plus";
            case "room_picker":return "Choose a Party room";
            case "login_devices":return "Login devices & history";
            case "settings_account":return "Account & Security";
            case "settings_network":return "Network & Media";
            case "profile_center":return "Profile Center";
            case "gift_wall":return "Gift Wall";
            case "gift_history":return "Gift History";
            case "help":return "Help Center";
            case "rules":return "Rules & Policies";
            case "report_history":return "My requests & reports";
        }
        if(r.equals("profile_menu"))return "KING Plus";if(r.equals("data_center"))return "Data Center";if(r.equals("coin_mall"))return "Coin Mall";if(r.equals("web_diamond"))return "Web Diamond";if(r.startsWith("vip"))return "VIP Center";if(r.startsWith("noble"))return "SVIP Level";if(r.startsWith("gift"))return "Gift Center";if(r.startsWith("game"))return "Game";if(r.startsWith("party"))return roomName; if(r.startsWith("music"))return "Music / KTV";if(r.startsWith("video"))return "Voice & Video";if(r.startsWith("settings"))return "Settings";if(r.startsWith("wallet"))return "Wallet";if(r.startsWith("profile"))return "Profile";if(r.startsWith("level"))return "Level & Achievements";if(r.startsWith("medal"))return "Medals & Influence";if(r.startsWith("task"))return "Tasks";if(r.startsWith("event"))return "Events";return "KING Plus";}
    private void go(String r){
        if(r.equals(route)){rememberPage();render();return;}
        if("privilege_shop".equals(r)){startActivity(new Intent(this,KingVipIdentityShopActivity.class));return;}if(!route.equals(r)){
            rememberPage();
            if(!route.equals("detail_reports"))stack.push(route);
            menuQueries.remove(r);menuOffsets.remove(r);
        }
        route=r;render();}
    private void back(){
        View inline=body==null?null:body.findViewWithTag("inline351");
        if(inline!=null){((LinearLayout)inline.getParent()).removeView(inline);return;}
        if(!stack.isEmpty()){route=stack.pop();render();}else finish();}
    @Override public void onBackPressed(){back();}

    private void section(String s){
        TextView v=(TextView)getLayoutInflater().inflate(R.layout.king_deepflow_section,body,false);
        v.setTag("options-heading");
        v.setText(s.toUpperCase(java.util.Locale.ROOT));
        v.setTextSize(12);v.setTextColor(sub());v.setTypeface(null,Typeface.BOLD);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(38));lp.setMargins(0,dp(8),0,0);body.addView(v,lp);
    }
    private void row(String icon,String name,String desc,String target){row(icon,name,desc,()->go(target));}
    private void row(String icon,String name,String desc,Runnable action){
        LinearLayout r=(LinearLayout)getLayoutInflater().inflate(R.layout.king_deepflow_row,body,false);
        r.setBackground(KingMeIcon349.card(dp(14),dark()));
        TextView ic=r.findViewById(R.id.king_row_icon);
        KingMeIcon349.set(ic,name,dark());
        TextView n=r.findViewById(R.id.king_row_title);
        n.setText(name);n.setTextSize(16);n.setIncludeFontPadding(false);n.setTextColor(fg());n.setTypeface(null,Typeface.BOLD);
        TextView ds=r.findViewById(R.id.king_row_desc);
        if(desc==null||desc.isEmpty())ds.setVisibility(View.GONE);
        else{ds.setText(desc);ds.setPadding(0,dp(3),dp(5),0);ds.setLineSpacing(0,1.1f);ds.setTextSize(13);ds.setTextColor(sub());}
        TextView ar=r.findViewById(R.id.king_row_arrow);
        ar.setText("");ar.setContentDescription(null);
        ar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        KingMeIcon349.set(ar,"next352",dark());
        r.setContentDescription(name+(desc==null?"":", "+desc));
        r.setOnClickListener(v->KingSafe.run(this,"ui-action",action));
        r.setMinimumHeight(dp(72));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(4),0,dp(4));body.addView(r,lp);
        if(body.getTag() instanceof String)filterProfileOptions(body,(String)body.getTag());
    }
    private void chip(String text,Runnable action){
        TextView t=(TextView)getLayoutInflater().inflate(R.layout.king_deepflow_chip,body,false);
        t.setText(text);t.setTextSize(13);t.setTextColor(dark()?Color.WHITE:INK);t.setTypeface(null,Typeface.BOLD);
        t.setBackground(bg(dark()?0xff383246:0xffeeeaf6,14));
        if(action!=null){
            t.setContentDescription(text);t.setMinHeight(dp(50));
            t.setBackground(KingMeIcon349.card(dp(14),dark()));
            t.setTextColor(dark()?0xffffdc97:0xff694615);
            t.setCompoundDrawablesRelative(null,null,new KingMeIcon349("next352",t.getCurrentTextColor(),dp(20)),null);
            t.setOnClickListener(v->KingSafe.run(this,"ui-action",action));
        }
        else {t.setClickable(false);t.setFocusable(false);t.setTypeface(null,Typeface.NORMAL);
            t.setBackground(null);t.setTextColor(sub());}
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);t.setMinHeight(dp(46));
        lp.setMargins(0,dp(4),0,dp(4));body.addView(t,lp);
    }
    private void hero(String title,String desc){
        LinearLayout h=(LinearLayout)getLayoutInflater().inflate(R.layout.king_deepflow_hero,body,false);
        h.setBackground(bg(0xff242132,18));
        String artFamily=prefs.getString("king_selected_art_family",null);
        boolean usingArt=artFamily!=null&&route.startsWith("design_");
        if(usingArt){
            int artNum=Math.min(280,Math.max(0,prefs.getInt("king_selected_art_variant",0)));
            String artName="king_art_"+artFamily+"_panel_"+String.format(java.util.Locale.ROOT,"%03d",artNum);
            int artId=getResources().getIdentifier(artName,"drawable",getPackageName());
            if(artId!=0)h.setBackgroundResource(artId);
            else usingArt=false;
        }
        TextView a=h.findViewById(R.id.king_hero_title),b=h.findViewById(R.id.king_hero_desc);
        a.setText(title.replaceFirst("^[^\\p{L}\\p{N}]+\\s+",""));a.setTextSize(18);a.setTextColor(0xffffdf9a);a.setTypeface(null,Typeface.BOLD);
        b.setText(desc);b.setTextSize(13);b.setTextColor(0xffece9f3);b.setMaxLines(Integer.MAX_VALUE);
        h.setMinimumHeight(dp(88));body.addView(h,new LinearLayout.LayoutParams(-1,-2));
    }
    private void nestedOptions350(){
        String[][] links={
            {"Edit Profile","Profile Center • name, birthday, bio and photo","detail_edit_profile"},
            {"About Me","Profile Center • personal details","detail_profile_about"},
            {"My Videos","Profile Center • upload and watch videos","detail_profile_videos"},
            {"Liked Moments","Profile Center • posts you liked","detail_profile_liked"},
            {"Share Profile","Profile Center • share KING ID","detail_profile_share"},
            {"Friends","Social Media • mutual friends","social_center"},
            {"Room name","Room management • rename a Party","detail_room_name"},
            {"Room privacy","Public and private Party access","detail_room_privacy"},
            {"Announcement","Room settings • room notice","detail_room_announcement"},
            {"Co-hosts","Room administrators","detail_cohosts"},
            {"Banned users","Party moderation and bans","detail_banned"},
            {"Mute controls","Party mic moderation","detail_mute"},
            {"Atmosphere","Party effects and display","detail_atmosphere"},
            {"Party income","Room gift contributions","detail_room_income"},
            {"Room category","Party category and format","detail_room_category"},
            {"Seat requests and settings","Party staff and microphone","party_settings"},
            {"Play Center","Templates, events and games","party_play"},
            {"Messages","Social Media • private chat inbox","messages350"},
            {"Gift History","Gift Center • sent and received gifts","gift_history"},
            {"Gift Wish","Gift Center • choose a wish","gift_wish"},
            {"Transaction History","Wallet • diamonds and recharge activity","wallet_history"},
            {"Medal Wall","Level Center • achievements","medal_center"},
            {"Daily Check-in","Tasks • activity XP","task_center"},
            {"Account & Security","Settings • sign in, log out and switch account","settings_account"},
            {"Login devices & history","Account • sign in history","login_devices"},
            {"Change / bind phone","Account • mobile number and OTP","detail_bind_phone"},
            {"Account deletion","Account & Security • review deletion options","settings_account"},
            {"Privacy","Settings • online status, messages and room invitations","settings_privacy"},
            {"Blocked accounts","Settings • block or unblock a KING ID","detail_blocked"},
            {"Notification preferences","Settings • alerts and push notifications","settings_notifications"},
            {"Network & Media","Settings • voice and video connection","settings_network"},
            {"Storage","Settings • cache and app data","detail_storage"},
            {"Language","Settings • Android language","detail_language"},
            {"About KING Plus","Settings • version and rules","detail_about"},
            {"My requests","Help • support and report history","report_history"},
            {"Contact support","Help • send feedback","support350"},
            {"Avatar Frames","Style Center • profile photo frames","detail_frames"},
            {"Entrance Effects","Style Center • Party room entry","detail_entrance"},
            {"Chat Bubbles","Style Center • message effects","detail_chat_bubble"},
            {"Rides","Style Center • riding effects","ride350"},
            {"Room settings","Party tools • room management","party_settings"},
            {"Seat Layout","Party tools • microphone seats","detail_room_seats"},
            {"Room Background","Party tools • theme","detail_room_theme"},
            {"Music & KTV","Party tools • playlist, song requests and radio","music_center"},
            {"Room Management","Party tools • name, privacy and announcement","party_management"},
            {"Invite to Party","Party tools • invite friends to a room","invite350"},
            {"Followers","Social Media • people who follow you","followers352"},
            {"Following","Social Media • accounts you follow","following352"},
            {"People Search","Social Media • find a KING ID","people352"},
            {"My Gallery","Profile Center • photos","detail_profile_gallery"},
            {"My posts","Published Moments and photos","posts353"},
            {"Collection","Backpack, styles, medals and daily gift","collection353"},
            {"Profile Card","Style Center • cards","extra352:Profile Card"},
            {"Badges","Style Center • name badges","extra352:Badges"},
            {"Mic Wave","Style Center • voice","extra352:Mic Wave"},
            {"Gift Banner","Style Center • gifts","extra352:Gift Banner"},
            {"Room Frame","Style Center • room","extra352:Room Frame"},
            {"Music Library","Music & KTV • room playlist","detail_music_library"},
            {"KTV Queue","Music & KTV • requested tracks","detail_ktv_queue"},
            {"Radio Mic Queue","Music & KTV • speakers","detail_radio_queue"},
            {"Billboard","Room settings • notice","detail_billboard"},
            {"Administrators","Room Management • owner and co-hosts","party_admin"},
            {"Room password","Room Management • owner access","detail_room_password"},
            {"Seat requests","Party tools • microphone requests","detail_seat_requests"},
            {"Voice diagnostics","Network & Media • microphone","detail_audio_settings"},
            {"Video diagnostics","Network & Media • camera","detail_beauty"},
            {"Community Rules","Rules and policies • safety","detail_rules_community"},
            {"Privacy Policy","Rules and policies • privacy","detail_rules_privacy"},
            {"Terms of Service","Rules and policies • terms","detail_rules_terms"},
            {"Game ranking","Rankings • scores","rank352:game"},
            {"Chat ranking","Rankings • scores","rank352:chat"},
            {"Event ranking","Rankings • scores","rank352:event"},
            {"Chess","Game Center • local board","game352:chess"},
            {"Ludo","Game Center • board","game352:ludo"},
            {"Carrom","Game Center • board","game352:carrom"}
        };
        for(String[] info:links){
            row("",info[0],info[1],()->{
                if(info[2].startsWith("extra352:")){openWardrobe(info[2].substring(9),true);return;}
                if(info[2].startsWith("rank352:")){ranking346(info[2].substring(8));return;}
                if(info[2].startsWith("game352:")){openGame(info[2].substring(8));return;}
                switch(info[2]){
                    case "posts353":KingNav.openMeAction(this,"profile_gallery");break;
                    case "collection353":openCommunity("Collection");break;
                    case "followers352":openSocialTab10083("followers");break;
                    case "following352":openSocialTab10083("following");break;
                    case "people352":openCommunity("Search");break;
                    case "messages350":startActivity(new Intent(this,InboxActivity.class));break;
                    case "support350":KingMe346.support(this);break;
                    case "ride350":openWardrobe("Ride",true);break;
                    case "invite350":openPartyPanel940("invite348");break;
                    case "social_center":openSocialTab10083("friends");break;
                    default:go(info[2]);break;
                }
            });
            View item=body.getChildAt(body.getChildCount()-1);
            searchOnly350.add(item);item.setVisibility(View.GONE);
        }
    }
    private void profileMenu(){
        final LinearLayout menu=body;
        hero("👤  "+safe(me==null?null:me.getDisplayName(),"KING User"),
    "Your account, profile and activity");
        section("Account & status");
        row("📊","Data Center","Profile activity, social counts, gifts and rooms","data_center");
        row("👑","Privilege Pack","Your backpack, medals, room tools and VIP progress","privilege_pack");
        KingAgencyAccess9982.check(this,allowed->{
            if(body==menu&&allowed&&!isFinishing()&&!isDestroyed())row("🏢","Agency & Agent Recharge","Approved Agency management and Agent requests","agency");
        });
        if(me!=null){
            final String ownerUid=me.getUid();
            me.getIdToken(true).addOnSuccessListener(token->{
                FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
                if(body==menu&&!isFinishing()&&!isDestroyed()&&current!=null&&ownerUid.equals(current.getUid())
                    &&Boolean.TRUE.equals(token.getClaims().get("admin")))
                    row("👑","Owner Console","App settings, operations and moderation",()->{
                        FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
                        if(now==null||!ownerUid.equals(now.getUid()))return;
                        startActivity(new Intent(this,AdminActivity.class));
                    });
            });
        }
        row("⭐","User Level Center","Account-synced Check-in level and verified XP","level_center");
        row("💎","VIP Level","VIP 0–30 progression and privileges","vip");
        row("♛","SVIP Level","Every 3 verified VIP levels grants 1 SVIP","noble");
        row("💳","Wallet","Verified Diamonds, recharge and transaction history","wallet");
        row("🪙","Coin Mall","Secure recharge packages","coin_mall");
        row("💎","Web Diamond","Open secure KING Plus recharge","web_diamond");
        section("Social & profile");
        row("▣","Square / Moments","Posts and activity",()->openCommunity("Moments"));
        row("👥","Social Media","People search, friends, followers and messages","social_center");
        row("👤","Profile Center","Edit profile, Gallery, Level, Visitors, Gift Wall and Safety","profile_center");
        row("🖼","My Gallery","Your published photos and Moments","detail_profile_gallery");
        row("👥","Followers & Friends","Open mutual friends",()->openSocialTab10083("friends"));
        row("♡","CP requests","Received, sent and active bonds",()->new KingCP236(this,null).show());
        row("🕘","Recent rooms","Rooms you visited","detail_profile_recent");
        row("⭐","Favorite rooms","Rooms you saved","detail_profile_favorites");
        row("👜","My Backpack","Equip earned and gifted frames, bubbles and entrances",()->openWardrobe("All",true));
        row("🛍","Style Center","Frames, entrances, bubbles and rides","style_center");
        row("🔔","Notifications","Open account notifications",this::openNotifications9981);
        row("👀","Visitors","Recent profile visitors",()->openMeAction9981("profile_visitors"));
        row("🏠","Family","Family square, members, tasks and party",()->openCommunity("Family"));
        row("💞","Relationship / CP","CP, gifts, greetings and relationship",()->openCommunity("Relationship"));
        row("📍","Room Match","Find people and active rooms",()->openCommunity("Search"));
        row("👥","Invite Friends","Share your issued KING ID",this::shareInvite);
        row("📣","Friend Broadcast","Party / game / KTV broadcast tools","detail_friend_broadcast");
        row("🎙","Party tools","Music, seats, privacy and invitations","party_tools");
        row("🎮","Game Center","Local games and live Party games","game_center");
        section("Gifts & rewards");
        row("🎁","Share Gift / Gift Center","Send gifts, view Gift Wall, wishes and history","gift_center");
        row("🧱","My Gift Wall","Received gift collection","gift_wall");
        row("🎨","My styles","Preview and equip your earned frames, chat bubbles and entrance effects",()->openWardrobe("All",true));
        row("🛍","Royal Store","Buy VIP numbers, paid frames and fancy names","privilege_shop");
        row("🏆","Rankings","Games, chat and event leaderboards","discover_center");
        row("✅","Tasks / Check-in","Daily level and activity tasks","task_center");
        row("🎪","Events","Party, PK, gift and relationship events","event_center");
        section("Help & settings");
        row("⚙","Settings","Account, privacy, notifications and network","settings");
        row("❓","Help & Customer Support","Login, room, gift and game help","help");
        row("📜","Rules and Policies","Safety, privacy and community rules","rules");
        nestedOptions350();
    }

    private void dataCenter(){
        hero("📊 Data Center","Select a count to open its account page. Refresh to check changes.");
        if(me!=null&&db!=null){
            KingMe346.dashboard(this,body,me.getUid(),db);
            chip("↻  Refresh account data",this::render);
        }else chip("Sign in to view account activity.",null);
        section("Profile & social data");
        row("👤","Profile Center","Edit profile, Gallery, Level, VIP, medals, visitors, Gift Wall and Safety","profile_center");
        row("👥","Followers & Friends","Open mutual friends",()->openSocialTab10083("friends"));
        row("▣","Moments & Gallery","Your Moments and saved media",()->KingNav.openMeAction(this,"profile_gallery"));
        section("Wallet & activity");
        row("🎁","Gift Records","Gift Wall, wish, lucky gift and gift history","gift_center");
        row("💳","Wallet & Recharge","Verified wallet and transaction history","wallet");
        row("🏠","Party Rooms","Review rooms you visited","detail_profile_recent");
        row("⭐","Favorite rooms","Saved Party rooms","detail_profile_favorites");
        row("💳","Transaction History","Review your wallet ledger","wallet_history");
        row("✅","Level & Achievements","Activity level, XP and medals","level_center");
        row("🏆","Rankings","Games, chat and event leaderboards","discover_center");
    }

    private void openWardrobe(String category,boolean obtained){
        Intent i=new Intent(this,KingWardrobeActivity.class);i.putExtra("category",category);i.putExtra("obtained",obtained);startActivity(i);
    }
    private void styleRow351(String name,String hint,String category){
        LinearLayout slot=new LinearLayout(this);slot.setTag(category);
        row("",name,hint,()->{
            View old=body.findViewWithTag("inline351");
            if(old!=null){
                LinearLayout previous=(LinearLayout)old.getParent();
                previous.removeView(old);
                if(previous==slot)return;
            }
            KingStyleShelf351 shelf=new KingStyleShelf351(this,category,null);
            shelf.setTag("inline351");
            slot.addView(shelf,-1,Math.max(dp(340),Math.min(dp(550),pageScroll.getHeight()-dp(12))));
            slot.post(()->{if(slot.getParent()==body)pageScroll.smoothScrollTo(0,slot.getTop());});
        });
        body.addView(slot,-1,-2);
        if(category.equals(restoreSlot355)){
            KingStyleShelf351 restored=new KingStyleShelf351(this,restoreCategory355,restoreItem355);
            restored.restore355(restorePicker355);restored.setTag("inline351");
            slot.addView(restored,-1,dp(470));restoreSlot355=null;restorePicker355=null;
            slot.post(()->{if(slot.getParent()==body)pageScroll.scrollTo(0,slot.getTop());});
        }
    }
    private void styles349(){
        section("Profile");
        styleRow351("Avatar Frames","Choose a frame for your photo","Frames");
        row("","Profile Card","Customize your public profile",()->openWardrobe("Profile Card",true));
        row("","Badges","Manage your name badge",()->openWardrobe("Badges",true));
        section("Rooms and messages");
        styleRow351("Entrance Effects","Choose your Party entrance","Entrances");
        styleRow351("Chat Bubbles","Set a message style","Bubbles");
        row("","Rides","Preview and equip eligible rides",()->openWardrobe("Ride",true));
        row("","Mic Wave","Voice activity effects",()->openWardrobe("Mic Wave",true));
        row("","Gift Banner","Your gift announcements",()->openWardrobe("Gift Banner",true));
        row("","Room Frame","Choose a room decoration",()->openWardrobe("Room Frame",true));
        row("","Royal Store","VIP numbers, premium frames and names","privilege_shop");
    }
    private void privilegePack(){
        hero("👑 My Privilege Pack","Account collection • preview, obtained items and equip");
        row("🎒","My Backpack","Choose earned and gifted cosmetics",()->openWardrobe("All",true));
        row("🛍","Royal Store","VIP numbers, paid frames and fancy names","privilege_shop");
        row("🏅","Medal Wall","Server-confirmed check-in achievements","medal_center");
        section("Room tools");
        row("🎵","Music & KTV","Music library, requests and queues","music_center");
        row("🎁","Use Backpack","Select a room and review gifts","detail_backpack348");
        row("📨","Invite to Party","Send a room card to a friend",()->openPartyPanel940("invite348"));
        row("📢","Friend Broadcast","Share a Party on Square or outside the app","detail_friend_broadcast");
        row("⚙","Room settings","Announcements, seats and management","party_settings");
        row("🎨","Room Background","Change a joined room's theme with permission","detail_room_theme");
        row("🪑","Seat Layout","Manage seats in a joined room","detail_vip_seat");
        row("💎","VIP Progress","Review VIP tiers and privileges","vip");
    }
    private void privilegeShop(){startActivity(new Intent(this,KingVipIdentityShopActivity.class));}
    private void vipCenter(){startActivity(new Intent(this,KingVipVisualActivity.class));back();}
    private void showVipRange(int a,int b,int current){LinearLayout r=new LinearLayout(this);r.setOrientation(LinearLayout.VERTICAL);r.setPadding(dp(12),dp(8),dp(12),dp(8));for(int v=a;v<=b;v++){long need=LevelSystem.vipThreshold(v);TextView x=tv((current>=v?"✓ ":"🔒 ")+"VIP "+v+" • "+LevelSystem.vipName(v)+"\nRequired points: "+need,14,INK,true);x.setBackground(bg(0xfff5f1fb,12));r.setMinimumHeight(dp(72));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(3),0,dp(3));r.addView(x,lp);}new AlertDialog.Builder(this).setTitle("VIP "+a+"–"+b).setView(r).setPositiveButton("OK",null).show();}
    private void vipRules(){hero("Verified VIP Rules","Paid VIP ONLY rises after validated Recharge in trusted Wallet Server. Local free gifts, XP or TEST coins grant no VIP.");section("Progression");chip("VIP 0–30 preview: account proof comes from authenticated Wallet",null);chip("VIP/SVIP entitlements cannot be bought or granted by this TEST app",null);chip("No production billing or unverified VIP benefits enabled",null);section("Unlock path");row("💎","VIP 1–9","Identity, starter frames, stickers","detail_vip_1_9");row("👑","VIP 10–19","Royal frames, entrance effects, seat styles","detail_vip_10_19");row("🏆","VIP 20–30","Premium cosmetics and gift classes","detail_vip_20_34");row("🔥","VIP 30 / SVIP 10","KING Supreme tier","detail_vip_50");}
    private void nobleCenter(){
        LevelSystem.Snapshot s=LevelSystem.read(this);int noble=Math.min(10,s.vipLevel/3);int nextNoble=Math.min(10,noble+1);int targetVip=Math.min(30,Math.max(3,nextNoble*3));
        hero("♛ SVIP "+noble,"VIP "+s.vipLevel+" • next SVIP tier at VIP "+targetVip);
        android.widget.ProgressBar bar953=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar953.setMax(30);bar953.setProgress(Math.min(30,s.vipLevel));LinearLayout.LayoutParams bp953=new LinearLayout.LayoutParams(-1,dp(16));bp953.setMargins(dp(4),dp(4),dp(4),dp(8));body.addView(bar953,bp953);
        TextView status953=tv(noble>=10?"MAX SVIP 10":"VIP "+s.vipLevel+" / "+targetVip+" for SVIP "+nextNoble,12,sub(),true);status953.setGravity(Gravity.CENTER);body.addView(status953,new LinearLayout.LayoutParams(-1,dp(34)));
        section("SVIP privileges");
        String[] perks953={"Profile crown & SVIP identity","Priority room entrance styling","SVIP seat / name presentation","Exclusive badge & collection status"};
        for(int i=0;i<perks953.length;i++)row(i<noble?"♛":"◇",perks953[i],noble>i?"Active":"Progress through VIP to unlock","detail_noble_"+Math.min(10,i+1));
        section("SVIP tiers");
        for(int i=1;i<=10;i++){final int n=i;row(i<=noble?"♛":"🔒","SVIP "+i,"Unlocks at VIP "+(i*3),()->{if(s.vipLevel<n*3)toast("Unlocks at VIP "+(n*3));else go("detail_noble_"+n);});}
    }

    /** Me > Wallet now opens the verified recharge shop rather than the old TEST wallet mockup. */
    private void wallet(){startActivity(new Intent(this,KingWalletVisualActivity.class));back();}

    private void walletHistory(){
        hero("🧾 Verified Wallet Ledger","Review confirmed transactions for your account.");
        fetchAccountLedger9983(false,false);
    }

    private final String[] libraryFamilies9934={"party","stage","mic","gift","vip","avatar","games","social","profile","level","family","wallet"};
    private final String[] libraryThemes9934={"royal","neon","gold","rose","sky","forest","indigo","ember","slate"};
    private final String[] libraryPatterns9934={"banner","two_column","badge","progress","roster","tile","rank","summary","action"};
    private final String[] librarySizes9934={"micro","compact","regular","large"};
    private int libraryFamilyIdx9934=0,libraryThemeIdx9934=0,libraryPatternIdx9934=0,librarySizeIdx9934=0;
    private void designLibrary9934(){
        hero("🎨 KING UI Library · 3,888 previews","Each design is a real compiled XML layout. Designs are not 3,888 live games or new payment features.");
        section("Feature family");
        for(int i=0;i<libraryFamilies9934.length;i++){
            final int idx=i;String family=libraryFamilies9934[i];
            chip((i==libraryFamilyIdx9934?"● ":"○ ")+family.toUpperCase(java.util.Locale.ROOT),()->{
                libraryFamilyIdx9934=idx;render();});
        }
        section("Visual theme");
        for(int i=0;i<libraryThemes9934.length;i++){
            final int idx=i;String theme=libraryThemes9934[i];
            row(i==libraryThemeIdx9934?"✓":"◇",theme.toUpperCase(java.util.Locale.ROOT),"Preview style",()->{
                libraryThemeIdx9934=idx;render();});
        }
        section("Card structure");
        for(int i=0;i<libraryPatterns9934.length;i++){
            final int idx=i;String pattern=libraryPatterns9934[i];
            row(i==libraryPatternIdx9934?"✓":"▣",pattern.replace('_',' ').toUpperCase(java.util.Locale.ROOT),"UI composition",()->{
                libraryPatternIdx9934=idx;render();});
        }
        section("Spacing / text size");
        for(int i=0;i<librarySizes9934.length;i++){
            final int idx=i;String size=librarySizes9934[i];
            chip((i==librarySizeIdx9934?"✓ ":"◇ ")+size.toUpperCase(java.util.Locale.ROOT),()->{
                librarySizeIdx9934=idx;render();});
        }
        String family=libraryFamilies9934[libraryFamilyIdx9934];
        String resource="king_library_"+family+"_"+libraryThemes9934[libraryThemeIdx9934]+"_"
                       +libraryPatterns9934[libraryPatternIdx9934]+"_"+librarySizes9934[librarySizeIdx9934];
        int rid=getResources().getIdentifier(resource,"layout",getPackageName());
        if(rid==0){toast("UI design resource missing");return;}
        View preview=getLayoutInflater().inflate(rid,body,false);
        body.addView(preview,new LinearLayout.LayoutParams(-1,-2));
        TextView action=preview.findViewById(R.id.king_catalog_action);
        action.setOnClickListener(v->go(libraryFeatureRoute9934(family)));
        chip("XML resource: "+resource,null);
        chip("Next preview ▶",()->{
            librarySizeIdx9934++;
            if(librarySizeIdx9934>=4){librarySizeIdx9934=0;libraryPatternIdx9934++;}
            if(libraryPatternIdx9934>=9){libraryPatternIdx9934=0;libraryThemeIdx9934++;}
            if(libraryThemeIdx9934>=9){libraryThemeIdx9934=0;libraryFamilyIdx9934=(libraryFamilyIdx9934+1)%12;}
            render();
        });
    }
    private String libraryFeatureRoute9934(String family){
        switch(family){
            case "party":case "stage":case "mic":return "party_tools";
            case "gift":return "gift_center";
            case "vip":return "vip";
            case "avatar":return "privilege_pack";
            case "games":return "game_center";
            case "social":case "family":return "social_center";
            case "profile":return "profile_center";
            case "level":return "level_center";
            case "wallet":return "wallet";
            default:return "profile_menu";
        }
    }

    private final String[] artFamilies9935={"party","mic","avatar","gift","vip","games","medal","profile","entrance"};
    private int artFamily9935=0,artVariant9935=0;
    private void drawableLibrary9935(){
        hero("KING Drawable Studio · 7,587 graphics","Original KING graphics. This design library does not add 7,587 new live game features.");
        section("Choose art family");
        for(int i=0;i<artFamilies9935.length;i++){
            final int selected=i;
            chip((artFamily9935==i?"● ":"○ ")+artFamilies9935[i].toUpperCase(java.util.Locale.ROOT),()->{
                artFamily9935=selected;render();
            });
        }
        section("Palette "+(artVariant9935+1)+" / 281");
        String family=artFamilies9935[artFamily9935];
        String index=String.format(java.util.Locale.ROOT,"%03d",artVariant9935);
        for(String kind:new String[]{"symbol","panel","halo"}){
            String key="king_art_"+family+"_"+kind+"_"+index;
            int id=getResources().getIdentifier(key,"drawable",getPackageName());
            if(id==0){toast("Drawable missing: "+key);continue;}
            if(kind.equals("symbol")){
                android.widget.ImageView img=new android.widget.ImageView(this);
                img.setImageResource(id);img.setContentDescription(family+" original vector icon variant "+(artVariant9935+1));
                img.setPadding(dp(12),dp(8),dp(12),dp(8));
                body.addView(img,new LinearLayout.LayoutParams(-1,dp(94)));
            }else{
                TextView tile=tv((kind.equals("panel")?"ROYAL PANEL  ·  ":"ROOM AURA  ·  ")+family.toUpperCase(java.util.Locale.ROOT),
                                16,Color.WHITE,true);
                tile.setBackgroundResource(id);tile.setGravity(Gravity.CENTER);
                tile.setContentDescription(key);
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(85));
                lp.setMargins(0,dp(5),0,dp(5));
                body.addView(tile,lp);
            }
        }
        chip("◀ Previous graphic",()->{artVariant9935=(artVariant9935+280)%281;render();});
        chip("Next graphic ▶",()->{artVariant9935=(artVariant9935+1)%281;render();});
        chip("Use this panel on KING menu headers",()->{
            prefs.edit().putString("king_selected_art_family",family)
                .putInt("king_selected_art_variant",artVariant9935).apply();
            toast("Original KING artwork applied to menu headers");render();
        });
        chip("Remove applied artwork",()->{
            prefs.edit().remove("king_selected_art_family").remove("king_selected_art_variant").apply();
            toast("Default menu artwork restored");render();
        });
        chip("Open related KING feature",()->go(libraryFeatureRoute9934(family.equals("medal")?"level":family.equals("entrance")?"party":family)));
    }

    private void settings(){
        hero("⚙ KING Plus Settings","Account, privacy, notifications and media controls");
        section("Account & Safety");
        row("🔐","Account & Security","Login devices, account identity and safety","settings_account");
        row("🛡","Privacy","Profile, room, block and discoverability","settings_privacy");
        section("App Experience");
        row("🔔","Notifications","Message, room, gifts and activity notifications","settings_notifications");
        row("🌐","Network & Media","Voice/video quality, data and reconnect","settings_network");
        row("","Style Center","Personalize your profile, room and chat","style_center");
        row("","Blocked accounts","Find a KING ID or review your block list","detail_blocked");
        row("🌍","Language","App language and content language","detail_language");
        row("🧹","Storage","Cache and downloaded media","detail_storage");
        section("About");
        row("ℹ","About KING Plus","Version, terms and policies","detail_about");
        row("❓","Help Center","Login, Party, gifts, games and safety","help");
        row("📜","Rules & Policies","Community, privacy, terms and fair play","rules");
        section("Sign in & out");
        accountExitRows189();
    }
    private void accountExitRows189(){
        row("🔄","Switch Account","Sign out and choose another Gmail or mobile account",()->KingAccountExit189.confirm(this,true));
        row("🚪","Log out","Sign out of this device without deleting your account",()->KingAccountExit189.confirm(this,false));
    }
    private void settingsAccount(){
        com.google.firebase.auth.FirebaseUser u955=null;try{u955=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}
        hero("🔐 Account & Security",u955==null?"Not signed in":"Signed in • "+(u955.getEmail()==null?"KING account":u955.getEmail()));
        chip("Your selected Google or phone session stays signed in until you sign out.",null);
        section("Identity");
        row("📱","Login devices & history","Current device • "+android.os.Build.MODEL,"login_devices");
        row("🔑","Change / bind phone","Mobile identity flow","detail_bind_phone");
        section("Account Controls");
        row("🔐","Check administrator access","Refresh server permissions and open Owner Console only if authorized",()->{
            FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
            if(current==null){toast("Sign in first");return;}
            startActivity(new Intent(this,AdminActivity.class));
        });
        row("🛡","Safety Center","Block, reports and account protection","detail_help_safety");
        accountExitRows189();
        row("🗑","Account deletion","Review consequences before deleting","detail_delete_account");
    }
    private void loginDevices940(){
        body.removeAllViews();hero("📱 Login Devices & History","Local security history on this phone. No advertiser or third-party access.");
        String provider=mainPrefs.getString("login_provider","Unknown");
        String device=(android.os.Build.MANUFACTURER+" "+android.os.Build.MODEL).trim();
        String account=me==null?"Signed out":me.isAnonymous()?"Guest session":"Signed in";
        String historyKey="login_history_"+(me==null?"":me.getUid());
        section("Current session");chip("Device: "+device,null);chip("Provider: "+provider,null);chip(account,null);
        section("Successful sign-ins on this device");
        SharedPreferences sec=getSharedPreferences("king_security",MODE_PRIVATE);String raw=sec.getString(historyKey,"");
        if(raw==null||raw.isEmpty())chip("No local login history yet.",null);
        else{
            int shown=0;for(String x:raw.split("[|][|][|]")){String[] p=x.split("::",3);if(p.length<3)continue;long at=0;try{at=Long.parseLong(p[0]);}catch(Exception ignored){}String when=at<=0?"Unknown time":new java.text.SimpleDateFormat("dd MMM yyyy • HH:mm",java.util.Locale.US).format(new java.util.Date(at));chip("✓ "+p[1]+" • "+p[2]+"\n"+when,null);if(++shown>=12)break;}
        }
        chip("Clear local login history",()->{sec.edit().remove(historyKey).apply();toast("Local login history cleared");render();});
    }

    private void openMeCloud9984(String page) {
        Intent activity=new Intent(this,KingMePrivacy9984Activity.class);
        activity.putExtra("page",page);
        startActivity(activity);
    }
    private void settingsPrivacy(){
        hero("🛡 Privacy","Control who can find, contact and invite you");
        section("Discoverability");
        toggle("Allow people to find me","find_me",true);toggle("Show online status","online_status",true);
        section("Messages & Rooms");
        toggle("Allow room invites","room_invites",true);toggle("Allow private messages","private_messages",true);toggle("Show entrance effects","entrance_fx",true);
        section("Safety");
        row("🚫","Blocked users","Review blocked accounts","detail_blocked");row("⚑","Reports & safety","Report history and safety center","detail_reports");
    }
    private void settingsNotifications(){
        hero("🔔 Notifications","Choose which KING activity can alert you");
        section("Social");toggle("Messages","notify_messages",true);toggle("Followers / Friends","notify_social",true);
        section("Party & Gifts");toggle("Room invitations","notify_room_invites",true);toggle("Gifts and VIP","notify_gifts",true);toggle("Game invitations","notify_games",true);
        section("System");
        row("⚙","Android notification settings","Open system notification permissions",()->{try{Intent i=new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);i.putExtra(Settings.EXTRA_APP_PACKAGE,getPackageName());startActivity(i);}catch(Exception e){toast("Open Android Settings → Notifications");}});
    }
    private void settingsNetwork(){
        boolean online955=KingNetwork.online(this);
        hero("🌐 Network & Media",(online955?"● Online":"○ Offline")+" • "+android.os.Build.MODEL);
        section("Connection");chip("Room connectivity and reconnect follow Android network status and the active voice/video session.",null);
        section("Diagnostics");row("🎙","Voice diagnostics","Microphone and room connection","detail_audio_settings");row("📹","Video diagnostics","Camera and room video","detail_beauty");
        row("","Connection status","Open network and account diagnostics",()->startActivity(new Intent(this,KingConnection983Activity.class)));
    }
    private void toggle(String label,String key,boolean def){boolean on=prefs.getBoolean(key,def);row(on?"🟢":"⚪",label,on?"ON":"OFF",()->{prefs.edit().putBoolean(key,!prefs.getBoolean(key,def)).apply();render();});}

    private void help(){
        hero("❓ Help Center","Send an issue to KING Plus admins or open a guide.");
        row("✉","Contact support","Submit a request to the admin team",()->KingMe346.support(this));
        row("📨","My requests","Support receipts and report history","report_history");
        row("💬","Messages","Open private replies",()->startActivity(new Intent(this,InboxActivity.class)));
        section("Account");row("🔑","Login / OTP","Google login, mobile OTP and account setup","detail_help_login");
        section("Live Party");row("🎤","Party Room","Seats, mic, host, co-host and room controls","detail_help_party");row("🎁","Gifts","Recipients, quantity, history, wall and VIP unlocks","detail_help_gift");
        section("Games & Progress");row("🎮","Games","Offline Ludo and realtime room multiplayer","detail_help_games");row("💎","VIP / Levels","VIP 0–30, User Level 1–60 and SVIP tiers","vip_rules");
        section("Safety");row("⚑","Block, report & moderation","Keep rooms and social activity safe","detail_help_safety");row("📜","Rules & Policies","Community, privacy, terms and fair play","rules");
    }
    private void communityGuidelines(){
        hero("Community Rules","Respect other people in profiles, messages and rooms.");
        section("People and privacy");
        body.addView(tv("Use your own identity. Keep private contact details and other people’s photos private unless they agree to share them.",15,fg(),false));
        section("Messages and rooms");
        body.addView(tv("Avoid harassment, spam and impersonation. Respect microphone controls and the host’s room rules.",15,fg(),false));
        row("🛡","Safety Center","Find blocking and reporting options","detail_help_safety");
        row("⚑","My Report History","Review reports submitted by this account","report_history");
    }
    private void rules(){
        hero("📜 Rules & Policies","KING Plus community safety, privacy and fair play");
        TextView note955=tv("Use KING Plus respectfully. Harassment, spam, impersonation, illegal content and abuse of rooms/games can lead to moderation.",12,sub(),false);note955.setPadding(dp(12),dp(8),dp(12),dp(8));note955.setBackground(bg(0xfffff2c8,14));body.addView(note955,new LinearLayout.LayoutParams(-1,dp(82)));
        section("Community");row("🛡","Community Rules","Respect, harassment, spam and safety","detail_rules_community");row("⚑","Moderation & Reporting","How block, kick, ban and reports work","detail_help_safety");
        section("Legal & Privacy");row("🔐","Privacy Policy","Profile, messages and account data","detail_rules_privacy");row("📄","Terms of Service","Account and service terms","detail_rules_terms");
        section("Games");row("🎮","Game Fair Play","Room game conduct and abuse prevention","detail_rules_games");
    }

    private void partyPlay(){hero("🎮 Play Center","Choose a room activity or manage your Party.");row("▦","Templates","Interaction, game and themed room templates","party_templates");row("🎪","Events","Relationship, game events and privileges","party_events");row("🛠","Tools","Room event, private chat, music, atmosphere and family","party_tools");row("🎮","Realtime Room Games","Ready / Start / result / rematch","game_team");}
    private void partyTemplates(){
        section("Interaction");
        String[] names={"Chat Room","Pick Me!","Coupling","Ceremony","Dominoes Chat Room","Ludo Chat Room","SHEEP & PUZZLES","Draw & Guess","Bingo"};
        String[] icons={"💬","💘","💞","🎊","🀄","🎲","🐑","🎨","🎯"};
        for(int x=0;x<names.length;x++){final String name=names[x];row(icons[x],name,"Choose a Party room for this template",()->openPartyPanel940("template:"+name));}
        section("KING Plus games");
        row("🎮","All supported room games","Browse playable KING Plus titles",()->openRoomGame());
        
    }
    private void partyEvents(){
        section("Live activities");
        row("","Audio PK","Select a room for a live battle",()->openPartyPanel940("pk348"));
        row("","Room templates","Chat, Pick Me, Coupling and games","party_templates");
        row("","Room games","Choose a game and a Party room","game_team");
        row("","Music & KTV","Song requests and the mic queue","music_center");
        section("Friends and rewards");
        row("","Relationship","Review requests and active bonds",()->new KingCP236(this,null).show());
        row("","Gift Wall","Received gifts","gift_wall");
        row("","Event ranking","View scores",()->ranking346("event"));
    }
    private void partyTools(){
        section("Invite and manage");
        row("","Invite to Party","Choose a room and send an invitation",()->openPartyPanel940("invite348"));
        row("","Friend Broadcast","Share a Party on Square or outside the app","detail_friend_broadcast");
        row("","Room settings","Password, moderators and seat requests","party_settings");
        row("","Use Backpack","Choose a room to review gifts","detail_backpack348");
        row("","Play Center","Games, activities and templates","party_play");
        section("In the room");
        row("📅","Events","Room events and activity","event_center");row("🪑","Room seat","Mic seat and ready status","detail_room_seats");row("👥","Enable group","Channel / group tools","detail_group");row("💬","Private chat","Open Messages",()->startActivity(new Intent(this,InboxActivity.class)));row("🎵","Music","KTV library, queue and audio settings","music_center");row("🎆","Atmosphere","Room effects and entrance display","detail_atmosphere");row("💰","Income","Gift contribution and room data","detail_room_income");row("🏠","Share Family","Family party and members",()->openCommunity("Family"));row("🎨","Theme Room","Theme and scene options","detail_room_theme");row("⚙","Room Management","Privacy, password, notice and admin","party_management");}
    private void partySettings(){row("▣","Billboard","Room notice and pinned message","detail_billboard");row("🎆","Atmosphere","Room visual effects","detail_atmosphere");row("🛡","Administrator","Host / co-host permissions","party_admin");row("🔑","Password settings","Private / password room","detail_room_password");row("📥","Mic seats & requests","Manage real seat requests","detail_seat_requests");row("✨","Entrance effects & sound","Open actual room playback preferences",()->openPartyPanel940("privacy"));row("⚙","Room Management","Name, category, seats and close room","party_management");}
    private void partyManagement(){row("✏","Room name","Rename and room identity","detail_room_name");row("🗂","Category","Chat, Games, KTV, Radio, Dating","detail_room_category");row("🎨","Theme","Default, Royal, Galaxy and event themes","detail_room_theme");row("🪑","Mic seats","8 / 10 / 12 seat layouts","detail_room_seats");row("🔐","Privacy","Public / private / password","detail_room_privacy");row("📢","Announcement","Room notice and welcome text","detail_room_announcement");row("⛔","Close room","Host-only close flow","detail_close_room");}
    private void partyAdmin(){row("👑","Host","Owner room permissions","detail_host_role");row("🛡","Co-hosts","Administrator permissions","detail_cohosts");row("📥","Seat requests","Approve / reject mic requests","detail_seat_requests");row("🚫","Banned users","Kick / ban management","detail_banned");row("🔇","Mute controls","Mute all / individual seat","detail_mute");}


    private void giftCenter(){hero("🎁 Gift Center","Send gifts and review your collection.");row("🎁","Gift catalog & prices","Browse every gift; choose a real recipient to send",this::openGiftCenter);row("🧱","Gift Wall","Received gift collection","gift_wall");row("💫","Gift Wish","Wish progress and thanks","gift_wish");row("👜","Gift Bag / Backpack","Review gifts in a Party room","detail_backpack348");row("🏆","Contribution Ranking","Room gift contribution","detail_gift_ranking");row("🕘","Gift History","Secure sent/received wallet ledger","gift_history");row("💎","VIP Gifts","Browse VIP Night availability",()->startActivity(new Intent(this,KingGiftCenterActivity.class).putExtra("vipCatalog348",true)));}

    private void giftWall(){
        if(!roomId.isEmpty()){
            hero("🧱 Room Gift Wall","Real free gift events from this Party Room only.");
            if(db==null){chip("Firebase unavailable",null);return;}
            db.collection("live_rooms").document(roomId).collection("events")
                .orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(100).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(q->{
                    if(isFinishing()||isDestroyed()||!"gift_wall".equals(route))return;
                    Map<String,Long> counts=new HashMap<>();
                    for(DocumentSnapshot d:q.getDocuments())if("gift".equals(d.getString("type"))){
                        String target=d.getString("targetUid"),gift=d.getString("giftName");
                        if(target==null||gift==null||gift.trim().isEmpty())continue;
                        counts.put(gift,counts.getOrDefault(gift,0L)+1);
                    }
                    if(counts.isEmpty())chip("No recorded room gifts yet",null);
                    else for(Map.Entry<String,Long> g:counts.entrySet())
                        chip("🎁 "+g.getKey()+" ×"+g.getValue(),null);
                }).addOnFailureListener(e->{
                    if(!isFinishing()&&"gift_wall".equals(route))
                        chip("Room gift events unavailable online",null);
                });
            return;
        }
        hero("🧱 My Gift Wall","Counts reflect the incoming records loaded below. Tap a gift to share its name and count. Free Party gifts stay in the room.");
        fetchAccountLedger9983(true,true);
    }

    private void giftHistory(){
        if(!roomId.isEmpty()){
            hero("🕘 Room Gift History","Real gifts in this live room, not the whole account.");
            if(db==null)return;
            db.collection("live_rooms").document(roomId).collection("events")
                .orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(80).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(q->{
                    if(isFinishing()||isDestroyed()||!"gift_history".equals(route))return;
                    int shown=0;
                    for(DocumentSnapshot d:q.getDocuments())if("gift".equals(d.getString("type"))){
                        chip("🎁 "+safe(d.getString("text"),"Recorded gift"),null);shown++;
                    }
                    if(shown==0)chip("No room gifts recorded",null);
                }).addOnFailureListener(e->{
                    if(!isFinishing()&&"gift_history".equals(route))
                        chip("Room gift history unavailable online",null);
                });
            return;
        }
        hero("🕘 My Gift History","Server-recorded paid gifts sent or received by your account only. Free Party gift receipts are in the original rooms.");
        LinearLayout filters350=new LinearLayout(this);
        for(int i=0;i<3;i++){
            final int selection=i;
            TextView filter=tv(new String[]{"All","Sent","Received"}[i],14,i==historyDirection350?INK:Color.WHITE,true);
            filter.setGravity(Gravity.CENTER);filter.setSelected(i==historyDirection350);
            filter.setBackground(bg(i==historyDirection350?0xffffdf9a:0xff363346,14));
            filter.setOnClickListener(v->{historyDirection350=selection;menuOffsets.remove(route);render();});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(50),1);
            lp.setMargins(dp(2),dp(3),dp(2),dp(6));filters350.addView(filter,lp);
        }
        body.addView(filters350);
        fetchAccountLedger9983(true,false);
    }

    /** Never display local pretend wallet transactions as verified payments. */
    private void fetchAccountLedger9983(boolean giftsOnly,boolean receivedOnly){
        if(db==null||me==null){chip("Log in to view your actual account ledger",null);return;}
        final String owner=me.getUid(),expectedRoute=route;
        final java.util.ArrayList<DocumentSnapshot> records=new java.util.ArrayList<>();
        final LinearLayout ledgerPage=body;
        final int start=ledgerPage.getChildCount();
        class Pages {
            final DocumentSnapshot[] cursor=new DocumentSnapshot[2];
            final boolean[] more={!giftsOnly||receivedOnly||historyDirection350!=1,!receivedOnly&&(!giftsOnly||historyDirection350!=2)};
            int pending;
            boolean failed;
            boolean valid(){
                FirebaseUser active=FirebaseAuth.getInstance().getCurrentUser();
                return body==ledgerPage&&expectedRoute.equals(route)&&!isFinishing()&&!isDestroyed()
                    &&active!=null&&owner.equals(active.getUid());
            }
            void next(){
                if(pending>0||!valid())return;
                failed=false;
                pending=(more[0]?1:0)+(more[1]?1:0);
                if(pending==0)return;
                TextView loading=tv("Loading transactions…",14,sub(),false);
                ledgerPage.addView(loading);
                for(int i=0;i<2;i++){
                    if(!more[i])continue;
                    int side=i;
                    com.google.firebase.firestore.Query q=db.collection("wallet_ledger")
                        .whereEqualTo(i==0?"targetUid":"senderUid",owner)
                        .orderBy("createdAt",com.google.firebase.firestore.Query.Direction.DESCENDING).limit(60);
                    if(cursor[i]!=null)q=q.startAfter(cursor[i]);
                    q.get(com.google.firebase.firestore.Source.SERVER).addOnCompleteListener(task->{
                        if(!valid())return;
                        if(task.isSuccessful()&&!task.getResult().getMetadata().hasPendingWrites()){
                            List<DocumentSnapshot> page=task.getResult().getDocuments();
                            records.addAll(page);
                            if(!page.isEmpty())cursor[side]=page.get(page.size()-1);
                            more[side]=page.size()==60;
                        }else failed=true;
                        if(--pending==0)draw();
                    });
                }
            }
            void draw(){
                ledgerPage.removeViews(start,ledgerPage.getChildCount()-start);
                if(failed)chip("Incomplete history. Tap to retry.",this::next);
                if(records.isEmpty()&&failed)return;
                if(more[0]||more[1])chip("Showing loaded records • Load older ↓",this::next);
                else chip("All records loaded • Refresh",KingDeepFlowActivity.this::render);
                java.util.HashMap<String,DocumentSnapshot> unique=new java.util.HashMap<>();
                for(DocumentSnapshot d:records) {
                    if(owner.equals(d.getString("senderUid"))||owner.equals(d.getString("targetUid")))
                        unique.put(d.getId(),d);
                }
                java.util.ArrayList<DocumentSnapshot> ordered=new java.util.ArrayList<>(unique.values());
                ordered.sort((a,b)->{
                    com.google.firebase.Timestamp at=a.getTimestamp("createdAt");
                    com.google.firebase.Timestamp bt=b.getTimestamp("createdAt");
                    long x=at==null?0:at.toDate().getTime(),y=bt==null?0:bt.toDate().getTime();
                    return Long.compare(y,x);
                });
                java.util.ArrayList<KingMeGiftSummary9983.Gift> gifts=new java.util.ArrayList<>();
                for(DocumentSnapshot d:ordered) {
                    if(!"gift".equals(d.get("type")))continue;
                    com.google.firebase.Timestamp at=d.getTimestamp("createdAt");
                    Long cost=d.getLong("cost");
                    String name=d.getString("giftName");
                    gifts.add(new KingMeGiftSummary9983.Gift(d.getId(),
                        d.getString("senderUid"),d.getString("targetUid"),
                        name,cost==null?0:cost,at==null?0:at.toDate().getTime(),d.get("quantity") instanceof Number?((Number)d.get("quantity")).longValue():1));
                }
                java.util.List<KingMeGiftSummary9983.Gift> verified=
                    KingMeGiftSummary9983.forAccount(gifts,owner,receivedOnly);
                if(receivedOnly){
                    Map<String,Integer> counts=KingMeGiftSummary9983.receivedWall(gifts,owner);
                    if(counts.isEmpty())chip("No received gifts in these records.",null);
                    else for(Map.Entry<String,Integer> d:counts.entrySet())
                        chip("🎁 "+d.getKey()+" ×"+d.getValue()+"    Share ↗",
                            ()->KingMe346.shareGift(KingDeepFlowActivity.this,owner,d.getKey(),d.getValue()));
                }else if(giftsOnly){
                    if(verified.isEmpty())chip("No paid gifts in these records.",null);
                    for(KingMeGiftSummary9983.Gift d:verified){
                        boolean sent=owner.equals(d.senderUid);
                        DocumentSnapshot source=unique.get(d.id);
                        String when=d.createdMs>0?java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT).format(new java.util.Date(d.createdMs)):"";
                        row("",(sent?"Sent · ":"Received · ")+d.name+" ×"+d.quantity,
                            (source.get("cost") instanceof Number?d.amount+" diamonds":"Amount unavailable")+"   "+when,
                            ()->KingGiftReceipt350.show(KingDeepFlowActivity.this,owner,source));
                    }
                }else{
                    int shown=0;
                    for(DocumentSnapshot d:ordered) {
                        shown++;
                        boolean sent=owner.equals(d.getString("senderUid"));
                        String name=safe(d.getString("giftName"),
                            safe(d.getString("type"),"Verified transaction"));
                        Long amount=d.getLong("cost");
                        if(amount==null)amount=d.getLong("amount");
                        if(amount==null)amount=d.getLong("coins");
                        if(amount==null&&sent)amount=d.getLong("delta");
                        final String summary=(sent?"↗ ":"↙ ")+name+" • "+(amount==null?"—":amount)+" 💎";
                        Long paise=d.getLong("amountPaise");
                        String price=paise==null?"":String.format(java.util.Locale.US,"\nPaid ₹%,.2f",paise/100.0);
                        String reference=safe(d.getString("orderId"),d.getId());
                        com.google.firebase.Timestamp date=d.getTimestamp("createdAt");
                        String time=date==null?"":"\n"+java.text.DateFormat.getDateTimeInstance().format(date.toDate());
                        chip(summary+"  ›",()->{
                            FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
                            if(current==null||!owner.equals(current.getUid()))return;
                            new AlertDialog.Builder(KingDeepFlowActivity.this).setTitle("Transaction details")
                                .setMessage(summary+price+time+"\nReference "+reference)
                                .setPositiveButton("Close",null).show();
                        });
                    }
                    if(shown==0)chip("No server-verified wallet transactions yet.",null);
                }

                if((more[0]||more[1])&&!records.isEmpty())chip("Load older transactions ↓",this::next);
            }
        }
        new Pages().next();
    }

    private boolean currentWishPage(String uid,TextView state){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return !isFinishing()&&!isDestroyed()&&"gift_wish".equals(route)
            &&state.getParent()==body&&current!=null&&uid.equals(current.getUid());
    }

    private void giftWish(){
        hero("💫 My Live Gift Wish","Save a public Gift Wish to your KING Plus Firebase account.");
        FirebaseUser currentUser=FirebaseAuth.getInstance().getCurrentUser();
        if(db==null||currentUser==null){chip("Sign in to choose a wish",null);return;}
        final String signedUid=currentUser.getUid();
        final TextView current=tv("Loading current Wish from Firebase…",13,sub(),true);
        body.addView(current,new LinearLayout.LayoutParams(-1,dp(50)));
        final boolean[] pending={true};
        final String[] saved={null};
        final java.util.function.Consumer<String> showSaved=note->current.setText(
            (saved[0]==null?"No saved Gift Wish yet":"🎁 Current wish: "+saved[0])+note);
        db.collection("king_me_wishes").document(signedUid)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(this,d->{
                if(!currentWishPage(signedUid,current))return;
                pending[0]=false;saved[0]=d.exists()?d.getString("wish"):null;showSaved.accept("");
            }).addOnFailureListener(this,e->{
                if(!currentWishPage(signedUid,current))return;
                pending[0]=false;current.setText("Gift Wish unavailable online. Choose a wish to retry.");
            });
        final String[] options={"Royal Castle","Galaxy Ship","King Dragon","VIP Crown","Diamond Rain"};
        for(String option:options)row("🎁",option,"Save as my public Gift Wish",()->{
            if(!KingMeGiftSummary9983.validWish(option)||!currentWishPage(signedUid,current)){toast("Sign in again");return;}
            if(pending[0]){toast("A Gift Wish request is already in progress");return;}
            pending[0]=true;current.setText("Saving Gift Wish… awaiting server confirmation");
            Map<String,Object> data=new HashMap<>();
            data.put("uid",signedUid);data.put("wish",option);
            data.put("updatedAt",FieldValue.serverTimestamp());
            com.google.firebase.firestore.DocumentReference wishRef=db.collection("king_me_wishes").document(signedUid);
            db.runTransaction(tx->{
                FirebaseUser active=FirebaseAuth.getInstance().getCurrentUser();
                if(active==null||!signedUid.equals(active.getUid()))throw new IllegalStateException("Account changed");
                tx.get(wishRef);tx.set(wishRef,data);return null;
            }).addOnSuccessListener(this,v->{
                    if(!currentWishPage(signedUid,current))return;
                    pending[0]=false;saved[0]=option;showSaved.accept("  ✓ Synced online");
                }).addOnFailureListener(this,e->{
                    if(!currentWishPage(signedUid,current))return;
                    pending[0]=false;current.setText("Gift Wish not confirmed online. Retry.");
                    toast("Gift Wish not saved online");
                });
        });
        chip("Wish is a profile preference only. It gives no free Diamonds or paid Gifts.",null);
    }

    private void giftLucky(){
        hero("🍀 Lucky Gift","Real random reward settlement is not enabled in this TEST build.");
        chip("No false Jackpot, Diamonds or VIP gifts are awarded locally.",null);
        row("🎁","Gift Center","Open available verified free gift catalog",this::openGiftCenter);
    }

    private void gameCenter(){
        section("Board games");
        row("","LUDO","Open the Ludo lobby",()->openGame("ludo"));
        row("","Carrom","Practice or play against a bot",()->openGame("carrom"));
        row("","Chess","Play on this device",()->openGame("chess"));
        section("More games");
        row("","Hot","Quick games on this device","game_hot");
        row("","Party","Group games and challenges","game_party");
        row("","Team / Live Room","Join a Party room to play together","game_team");
    }
    private void gameHot(){String[][] g={{"🎰","Slot","slot"},{"🪙","Coin Toss","coin"},{"✊","RPS","rps"},{"🎲","Dice","dice"},{"🔢","Guess","guess"},{"🧠","Memory","memory"},{"⚡","Reaction","reaction"},{"🃏","High / Low","highlow"},{"🎡","Lucky Wheel","wheel"},{"💎","Hunt","hunt"},{"⭕","Tic Tac Toe","tic_tac_toe"}};for(String[] x:g)row(x[0],x[1],"Play now",()->openGame(x[2]));}
    private void gameParty(){String[][] g={{"🐑","Sheep Fight","sheep"},{"🐺","Werewolf","werewolf"},{"🕵","Spy Game","spy"},{"🎨","Draw & Guess","draw"},{"🎯","Bingo","bingo"},{"🦁","Crazy Zoo","zoo"},{"🀄","Domino","domino"}};for(String[] x:g)row(x[0],x[1],"Play now",()->openGame(x[2]));}
    private void gameTeam(){
        hero("👥 Realtime Room Games","Choose a game for your current Party room.");
        String[][] games = {
            {"🎲","Ludo"}, {"🎯","Carrom"}, {"♟","Chess"}, {"💎","Diamond Hunt"}
        };
        for(String[] game : games){
            String title = game[1];
            row(game[0],title,"Play in this room",()->openRoomGame(title));
        }
        row("🎤","Return to Party","Invite more players",()->openPartyPanel940("room348"));
    }
    private void openGame(String code){
        if("chess".equals(code)){startActivity(new Intent(this,KingLiveChessActivity.class).putExtra("local253",true));return;}
        if("ludo".equals(code)){startActivity(new Intent(this,KingLudoLobbyActivity.class));return;}
        if("carrom".equals(code)){startActivity(new Intent(this,KingCarromActivity.class));return;}
        if("hunt".equals(code)){openRoomGame("Diamond Hunt");return;}
        String local=KingGameRoutes980.localGame(code);
        if(local==null){toast("Game unavailable");return;}
        Intent i=new Intent(this,GamePlayActivity.class);i.putExtra("game",local);i.putExtra("localMe352",true);startActivity(i);
    }
    private void openRoomGame(){openRoomGame("");}
    private void openRoomGame(String game){
        openPartyPanel940(game.isEmpty()?"games":"team348:"+game);
    }

    private void musicCenter(){row("🎵","Music Library","Browse room music and songs","detail_music_library");row("🎤","Song Request","KTV request queue","detail_song_request");row("📋","KTV Queue","Requested / playing / completed","detail_ktv_queue");row("📻","Radio Mic Queue","Loop mic and radio queue","detail_radio_queue");row("🎚","Audio Settings","Mic, music and room audio","detail_audio_settings");}
    private void videoCenter(){hero("🎙 Voice & Video","Native Jitsi/WebRTC engine with fallback");row("🎙","Voice Room","Open native voice session",()->openMeet(false));row("📹","Multi Video","Open native video session",()->openMeet(true));row("🎚","Voice Filter availability","Not implemented • normal voice available","detail_voice_filter");row("📹","Camera controls","Actual camera controls • beauty filters unavailable","detail_beauty");row("🎛","Audio Focus & Reconnect","Fallback reconnect and permission recovery","detail_media_recovery");}
    private void openMeet(boolean video){openPartyPanel940(video?"video_controls":"voice_connection");}
    private void vipTier214(int tier){
        Intent i=new Intent(this,KingVipVisualActivity.class);i.putExtra("previewTier214",tier);startActivity(i);
    }
    private void audioControls214(){
        hero("Room audio","Manage your actual room microphone, playback and connection.");
        row("🎙","Microphone & voice","Open room voice controls",()->openPartyPanel940("voice_connection"));
        row("🎵","Room music","Control or listen to the actual playlist",()->openPartyPanel940("music"));
        row("⚙","Entrance sound","Room entrance playback preferences",()->openPartyPanel940("privacy"));
        row("🔌","Connection help","Recover voice or Android permissions","detail_media_recovery");
    }
    private void voiceFilter214(){
        hero("Voice filters","Voice changing filters are not implemented in this build.");
        row("🎙","Normal live voice","Use the actual room voice provider",()->openPartyPanel940("voice_connection"));
        row("🔌","Connection & permissions","Check microphone access","detail_media_recovery");
    }
    private void cameraControls214(){
        hero("Camera controls","Live video controls are available inside a room. Beauty filters are not implemented.");
        row("📹","Open room video","Use actual camera and seat controls",()->openMeet(true));
        row("⚙","Camera permission","Open Android app settings",this::appMediaSettings214);
    }
    private void mediaRecovery214(){
        hero("Connection & permissions","Check the room voice connection and microphone permissions.");
        row("🔌","Voice connection","Open the room's connection and reconnect controls",()->openPartyPanel940("voice_connection"));
        row("⚙","Android app permissions","Microphone and camera access",this::appMediaSettings214);
        row("📶","Connection diagnostics","Check Firebase and network",()->startActivity(new Intent(this,KingConnection983Activity.class)));
    }
    private void appMediaSettings214(){
        try{Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+getPackageName()));startActivity(i);}
        catch(Exception e){toast("Open Android Settings, Apps, KING Plus, Permissions.");}
    }
    private void taskCenter(){
        hero("✅ Tasks & Check-in","Daily check-in syncs to your KING account. Activity XP is nonredeemable and never changes Diamonds, wallet balance or VIP.");
        section("Daily Check-in");
        TextView checkinState=tv("Checking your account check-in…",14,sub(),false);
        body.addView(checkinState,new LinearLayout.LayoutParams(-1,dp(52)));
        Button claim= new Button(this);claim.setAllCaps(false);claim.setText("Claim today's 10 Activity XP");claim.setTextColor(fg());claim.setBackground(bg(0xff6a55ce,14));
        body.addView(claim,new LinearLayout.LayoutParams(-1,dp(52)));
        claim.setOnClickListener(v->claimDailyCheckin9983(checkinState,claim));
        loadDailyCheckin9983(checkinState,claim);
        section("Open an activity");
        dailyTask("Join a Party room","task_party");dailyTask("Send a room message","task_chat");
        dailyTask("Play a game","task_game");dailyTask("Visit Gift Center","task_gift");dailyTask("Visit Community","task_social");
        section("Activity rewards");chip("Only the daily check-in awards 10 server-confirmed, nonredeemable Activity XP. Other activity shortcuts do not claim rewards yet.",null);
    }
    private boolean currentCheckinPage(TextView state){return !isFinishing()&&!isDestroyed()&&"task_center".equals(route)&&state.getParent()==body;}
    private void renderDailyCheckin9983(TextView state,Button claim,Object raw){
        if(!currentCheckinPage(state))return;
        if(!(raw instanceof Map)){state.setText("Server returned an unreadable check-in status.");claim.setEnabled(false);return;}
        Map<?,?> data=(Map<?,?>)raw;boolean claimed=Boolean.TRUE.equals(data.get("claimedToday"));
        int streak=data.get("streak") instanceof Number?((Number)data.get("streak")).intValue():0;
        int total=data.get("totalClaims") instanceof Number?((Number)data.get("totalClaims")).intValue():0;
        int xp=data.get("activityXp") instanceof Number?((Number)data.get("activityXp")).intValue():0;
        state.setText("🔥 "+streak+" day streak  •  "+total+" check-ins  •  "+xp+" Activity XP"+(claimed?"\nToday's check-in is already claimed.":"\nClaim once today to keep your streak."));
        claim.setText(claimed?"✓ Claimed today":"Claim today's 10 Activity XP");claim.setEnabled(!claimed);
    }
    private void loadDailyCheckin9983(TextView state,Button claim){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();
        if(user==null||user.isAnonymous()){state.setText("Sign in to a permanent KING account to sync your check-in.");claim.setEnabled(false);return;}
        claim.setEnabled(false);
        FirebaseFunctions.getInstance().getHttpsCallable("getDailyCheckinStatus").call()
            .addOnSuccessListener(result->renderDailyCheckin9983(state,claim,result.getData()))
            .addOnFailureListener(error->{if(currentCheckinPage(state)){state.setText("Check-in status unavailable. No Activity XP was added.");claim.setText("Try again");claim.setEnabled(true);}});
    }
    private void claimDailyCheckin9983(TextView state,Button claim){
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();if(user==null||user.isAnonymous()){state.setText("Sign in to a permanent KING account first.");claim.setEnabled(false);return;}
        claim.setEnabled(false);claim.setText("Verifying with KING server…");
        FirebaseFunctions.getInstance().getHttpsCallable("claimDailyCheckin").call()
            .addOnSuccessListener(result->{if(!currentCheckinPage(state))return;Object raw=result.getData();
                if(raw instanceof Map&&Boolean.TRUE.equals(((Map<?,?>)raw).get("claimed")))state.setText("Check-in confirmed • 10 nonredeemable Activity XP added to your account.");
                else state.setText("Today's check-in was already claimed. Your XP was not added twice.");
                loadDailyCheckin9983(state,claim);
            })
            .addOnFailureListener(error->{if(currentCheckinPage(state)){state.setText("Check-in was not confirmed. No Activity XP was added.");claim.setText("Try again");claim.setEnabled(true);}});
    }
    private void dailyTask(String name,String key){row("›",name,"Open activity • no task reward is claimed yet",()->{if("task_party".equals(key)){openPartyPanel940("room348");}else if("task_game".equals(key)){go("game_center");}else if("task_chat".equals(key)){openPartyPanel940("chat348");}else if("task_gift".equals(key)){openGiftCenter();}else if("task_social".equals(key)){openCommunity("Moments");}});}
    private void eventCenter(){row("🎪","Room Activity","Templates and live room events","party_events");row("⚔","Audio PK","Party PK / score flow",()->openPartyPanel940("pk348"));row("🏆","Ranking Events","Discover rankings","discover_center");row("🎁","Gift Events","Gifts, wishes and your collection","gift_center");row("💞","Relationship Events","CP and Family activities",()->openCommunity("Relationship"));}
    private void profileCenter(){
        hero("👤 My Profile","Manage your identity, media, connections and saved activity.");
        section("Profile & media");
        row("✏","Edit Profile","Photo, nickname, bio, birthday, hometown and tags","detail_edit_profile");
        row("","My posts","View and publish Moments",()->KingNav.openMeAction(this,"profile_gallery"));
        row("","Collection","Your medals, styles and daily Party gift",()->openCommunity("Collection"));
        row("ℹ","About Me","View your saved profile details and issued KING ID","detail_profile_about");
        row("🖼","My Gallery","Manage photos on your public profile","detail_profile_gallery");
        row("🎬","My Videos","Upload, sync and manage your profile videos","detail_profile_videos");
        row("↗","Share Profile","Share your verified KING ID invitation","detail_profile_share");
        row("♡","Liked Moments","Review posts you liked from your account","detail_profile_liked");
        section("Social & account");
        row("👥","Followers","Open your live account follower list",()->openSocialTab10083("followers"));
        row("➕","Following","Open accounts you follow",()->openSocialTab10083("following"));
        row("💜","Friends","Open mutual followers",()->openSocialTab10083("friends"));
        row("👀","Visitors","Review account visitor history",()->openMeAction9981("profile_visitors"));
        row("🎁","My Gift Wall","View gifts received by this signed-in account","gift_wall");
        row("🕘","Gift History","View server-recorded sent and received gifts","gift_history");
        row("🔔","Notifications","Open your account inbox","detail_profile_notifications");
        row("🛡","Safety Center","Cloud block list, report receipts and privacy","detail_profile_safety");
        section("Activity & saved rooms");
        row("⭐","Level & Achievements","Account-synced Check-in level and verified milestones","level_center");
        row("💎","VIP","Verified Wallet entitlement and tier previews","vip");
        row("🏅","Medals & Influence","Unverified milestones remain locked","medal_center");
        row("📌","Favorite Party Rooms","Open your saved account rooms","detail_profile_favorites");
        row("🕘","Recent Party Rooms","Open your recent room history","detail_profile_recent");
        row("🏠","Family Square","Open family, members and activities",()->openCommunity("Family"));
        row("💞","Relationship / CP","Active bonds and invitations",()->new KingCP236(this,null).show());
        row("🎒","Backpack / Collection","Open your collection and saved gifts",()->openCommunity("Collection"));
        section("Tasks & preferences");
        row("✅","Daily Check-in & Missions","Claim account-synced daily Activity XP; other task rewards stay disabled","task_center");
        row("⚙","Settings & Privacy","Account, privacy, notifications and network","settings");
        row("🔐","Account & Sign-in","Account recovery and sign-in options","settings_account");
    }
    private void reportHistory9981(){
        String owner=me==null?"":me.getUid();
        hero("My requests & reports",owner.isEmpty()?"Sign in to view report receipts":"Your own submitted-report receipts sync to this KING account across devices");
        if(owner.isEmpty()){chip("No signed-in account",null);return;}
        section("Account-synced submissions");
        LinearLayout cloudHost=new LinearLayout(this);cloudHost.setOrientation(LinearLayout.VERTICAL);
        TextView cloudState=tv("Loading report receipts from KING Plus…",13,sub(),false);
        cloudHost.addView(cloudState,new LinearLayout.LayoutParams(-1,dp(48)));
        body.addView(cloudHost,new LinearLayout.LayoutParams(-1,-2));

        String local=mainPrefs.getString("report_history_"+owner,"");
        LinearLayout localHost=new LinearLayout(this);localHost.setOrientation(LinearLayout.VERTICAL);
        TextView localHeading=tv("On this device",12,sub(),true);localHost.addView(localHeading);
        int localCount=0;
        for(String line:local.split("\\n")){
            if(line.trim().isEmpty()||localCount>=30)continue;
            TextView item=tv("⚑ "+line,13,fg(),false);item.setBackground(bg(card(),12));
            localHost.addView(item,new LinearLayout.LayoutParams(-1,dp(54)));localCount++;
        }
        final int savedLocalCount=localCount;
        localHost.setVisibility(View.GONE);body.addView(localHost,new LinearLayout.LayoutParams(-1,-2));
        if(db==null){
            cloudState.setText("Report history is unavailable from the server.");
            if(savedLocalCount>0)localHost.setVisibility(View.VISIBLE);
        }else{
            final String expectedOwner=owner;
            db.collection("user_report_history").document(owner).collection("items")
                .orderBy("submittedAt",com.google.firebase.firestore.Query.Direction.DESCENDING)
                .limit(30).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(result->{
                    FirebaseUser current=null;try{current=FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}
                    if(isFinishing()||isDestroyed()||!"report_history".equals(route)||current==null||!expectedOwner.equals(current.getUid()))return;
                    cloudHost.removeAllViews();
                    if(result.isEmpty()){
                        cloudState.setText("No account-synced reports found yet.");
                        cloudHost.addView(cloudState,new LinearLayout.LayoutParams(-1,dp(48)));
                        if(savedLocalCount>0)localHost.setVisibility(View.VISIBLE);
                    }else{
                        int shown=0;
                        for(DocumentSnapshot doc:result.getDocuments()){
                            if(shown++>=30)break;
                            String target=safe(doc.getString("target"),"KING user");
                            String reason=safe(doc.getString("reason"),"Other");
                            String when="Time unavailable";
                            com.google.firebase.Timestamp stamp=doc.getTimestamp("submittedAt");
                            if(stamp!=null)when=new java.text.SimpleDateFormat("dd MMM yyyy • HH:mm",java.util.Locale.US).format(stamp.toDate());
                            TextView item=tv(target+"\n"+reason+"\n"+when+"  •  "+doc.getId(),13,fg(),false);item.setBackground(bg(card(),12));
                            item.setTextIsSelectable(true);item.setMinHeight(dp(62));cloudHost.addView(item,new LinearLayout.LayoutParams(-1,-2));
                        }
                    }
                }).addOnFailureListener(error->{
                    FirebaseUser current=null;try{current=FirebaseAuth.getInstance().getCurrentUser();}catch(Exception ignored){}
                    if(isFinishing()||isDestroyed()||!"report_history".equals(route)||current==null||!expectedOwner.equals(current.getUid()))return;
                    cloudHost.removeAllViews();cloudState.setText("Could not load account-synced report history. Check your connection.");
                    cloudHost.addView(cloudState,new LinearLayout.LayoutParams(-1,dp(58)));
                    if(savedLocalCount>0)localHost.setVisibility(View.VISIBLE);
                });
        }
        chip("This page shows your own submission receipts only. Moderation decisions and other users’ reports are private.",null);
    }
    private void safetyHelp9981(){
        hero("🛡 Safety & Moderation","Review account privacy, your cloud block list, and account-scoped report receipts.");
        row("🚫","Blocked users","Review and unblock cloud-blocked KING accounts","detail_blocked");
        row("⚑","My report history","Account-scoped report receipts from the server","detail_reports");
        row("🔐","Privacy controls","Discoverability, room invites and private messages","settings_privacy");
        row("📜","Community rules","Safety and fair-play rules","rules");
    }
    private void levelCenter(){
        hero("🏆 Account Activity Level","Account-synced level from verified Daily Check-ins only. XP is nonredeemable and never changes Diamonds, Wallet or VIP.");
        TextView progress=tv("Loading verified account progress…",14,sub(),false);
        progress.setBackground(bg(card(),14));body.addView(progress,new LinearLayout.LayoutParams(-1,dp(96)));
        loadAccountProgress10095(progress,"level_center");
        row("✅","Daily Check-in","Claim once per Kolkata day and build account XP","task_center");
        row("🏅","Check-in Medals","Milestones earned only from server-confirmed check-ins","medal_center");
        row("🎮","Game Master","Game results do not grant verified Activity XP yet","game_center");
        row("🎤","Voice Explorer","Party and voice participation do not grant verified Activity XP yet",()->openPartyPanel940("voice_connection"));
    }
    private void medalCenter(){
        TextView title=tv("Medal Wall",23,INK,true);
        title.setBackground(bg(0xffffedb6,16));
        body.addView(title,new LinearLayout.LayoutParams(-1,dp(54)));
        LinearLayout filters=new LinearLayout(this);
        TextView earned=tv("Lighted Up",14,INK,true),locked=tv("Unlighted",14,INK,true);
        earned.setGravity(Gravity.CENTER);locked.setGravity(Gravity.CENTER);
        filters.addView(earned,new LinearLayout.LayoutParams(0,dp(48),1));
        filters.addView(locked,new LinearLayout.LayoutParams(0,dp(48),1));
        body.addView(filters);
        LinearLayout medals=new LinearLayout(this);
        medals.setOrientation(LinearLayout.VERTICAL);
        body.addView(medals);
        Runnable load=()->{
            earned.setBackground(bg(showLockedMedals?Color.TRANSPARENT:0xffffdf80,12));
            locked.setBackground(bg(showLockedMedals?0xffffdf80:Color.TRANSPARENT,12));
            loadMedals(medals);
        };
        earned.setOnClickListener(v->{showLockedMedals=false;load.run();});
        locked.setOnClickListener(v->{showLockedMedals=true;load.run();});
        load.run();
        row("✅","Daily Check-in","View your account's check-ins","task_center");
    }

    private int medalLoadGeneration;
    private void loadMedals(LinearLayout medals){
        medals.removeAllViews();
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        if(db==null||current==null||current.isAnonymous()){
            medals.addView(tv("Sign in to view medals.",14,MUTED,false));return;
        }
        final String uid=current.getUid();
        final int load=++medalLoadGeneration;
        com.google.firebase.firestore.Source server=com.google.firebase.firestore.Source.SERVER;
        com.google.android.gms.tasks.Task<DocumentSnapshot> progress=db.collection("king_daily_checkins").document(uid).get(server);
        com.google.android.gms.tasks.Task<DocumentSnapshot> worn=db.collection("king_worn_medals").document(uid).get(server);
        medals.addView(tv("Loading account medals…",14,MUTED,false));
        com.google.android.gms.tasks.Tasks.whenAll(progress,worn)
            .addOnSuccessListener(ready->{
                if(!medalViewCurrent(medals,uid,load))return;
                Long total=progress.getResult().getLong("totalClaims");
                Long currentStreak=progress.getResult().getLong("streak");
                Long bestStreak=progress.getResult().getLong("bestStreak");
                long claims=total==null?0:total;
                long streak=Math.max(currentStreak==null?0:currentStreak,bestStreak==null?0:bestStreak);
                String equipped=worn.getResult().getString("medal");
                medals.removeAllViews();
                medals.addView(tv("Achievement medals",16,INK,true));
                int visible=0;
                for(KingMedals medal:KingMedals.values()){
                    boolean unlocked=medal.earned(claims,streak);
                    if(unlocked==showLockedMedals)continue;
                    visible++;
                    long progressCount=medal.streak?streak:claims;
                    boolean wearing=unlocked&&medal.id.equals(equipped);
                    String action=unlocked?(wearing?"Wearing · tap to remove":"Tap to wear"):
                        "🔒 "+progressCount+" / "+medal.threshold;
                    TextView card=tv(medal.icon+"  "+medal.label+"\n"+action,15,unlocked?INK:MUTED,true);
                    card.setBackground(bg(unlocked?0xfffff0bc:0xffeeeeee,12));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(70));
                    lp.bottomMargin=dp(6);medals.addView(card,lp);
                    if(unlocked)card.setOnClickListener(v->wearMedal(medals,uid,load,card,wearing?"":medal.id));
                }
                if(visible==0)medals.addView(tv(showLockedMedals?"All achievement medals earned.":"No medals earned yet.",14,MUTED,false));
            }).addOnFailureListener(error->{
                if(!medalViewCurrent(medals,uid,load))return;
                medals.removeAllViews();
                TextView retry=tv("Medals unavailable. Tap to retry.",14,INK,true);
                retry.setOnClickListener(v->loadMedals(medals));
                medals.addView(retry);
            });
    }

    private boolean medalViewCurrent(LinearLayout medals,String uid,int generation){
        FirebaseUser active=FirebaseAuth.getInstance().getCurrentUser();
        return generation==medalLoadGeneration&&!isFinishing()&&!isDestroyed()
            &&"medal_center".equals(route)&&medals.getParent()==body&&active!=null&&uid.equals(active.getUid());
    }

    private boolean medalSavePending;
    private void wearMedal(LinearLayout medals,String uid,int generation,TextView card,String id){
        if(medalSavePending||!medalViewCurrent(medals,uid,generation))return;
        if(!KingNetwork.online(this)){toast("Connect to change the medal on your profile.");return;}
        medalSavePending=true;
        card.setEnabled(false);
        Map<String,Object> choice=new HashMap<>();
        choice.put("uid",uid);choice.put("medal",id);choice.put("updatedAt",FieldValue.serverTimestamp());
        db.collection("king_worn_medals").document(uid).set(choice).addOnCompleteListener(result->{
            medalSavePending=false;
            if(!medalViewCurrent(medals,uid,generation))return;
            if(result.isSuccessful())loadMedals(medals);
            else{card.setEnabled(true);toast("Medal could not be saved.");}
        });
    }

    private void loadAccountProgress10095(TextView view,String expectedRoute){
        FirebaseUser owner=FirebaseAuth.getInstance().getCurrentUser();
        if(owner==null||owner.isAnonymous()){view.setText("Sign in to a permanent KING account to load verified progress.");return;}
        final String uid=owner.getUid();
        final boolean[] owner248={false};
        KingLive247.watch(view,"king_vip_identity_grants/"+uid,g->{
            owner248[0]=g!=null&&uid.equals(g.get("uid"))&&"000001".equals(g.get("vipNumber"));
            if(owner248[0])view.setText("KING Account Level 60 / 60 • Owner");
        });
        FirebaseFunctions.getInstance().getHttpsCallable("getDailyCheckinStatus").call()
            .addOnSuccessListener(result->{
                if(owner248[0])return;
                FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
                if(isFinishing()||isDestroyed()||!expectedRoute.equals(route)||view.getParent()!=body
                    ||now==null||!uid.equals(now.getUid())||!(result.getData() instanceof Map))return;
                Map<?,?> data=(Map<?,?>)result.getData();
                int level=number10095(data.get("activityLevel"),1), streak=number10095(data.get("streak"),0);
                int claims=number10095(data.get("totalClaims"),0), xp=number10095(data.get("activityXp"),0);
        int next=number10095(data.get("nextLevelXp"),500), current=number10095(data.get("currentLevelXp"),0);
                String nextText=level>=LevelSystem.MAX_LEVEL?"Maximum level reached":"Next level at "+next+" XP  •  "+Math.max(0,next-xp)+" XP to go";
                view.setText("KING Account Level "+level+" / 60\n"+xp+" verified Activity XP  •  "+
                    (level>=LevelSystem.MAX_LEVEL?"":"Level progress "+Math.max(0,xp-current)+" / "+Math.max(1,next-current)+" XP\n")+nextText+
                    "\n🔥 "+streak+" day streak  •  "+claims+" total check-ins\nXP is nonredeemable; no local or game XP is counted.");
            }).addOnFailureListener(error->{
                if(owner248[0])return;
                FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
                if(!isFinishing()&&!isDestroyed()&&expectedRoute.equals(route)&&view.getParent()==body
                    &&now!=null&&uid.equals(now.getUid()))view.setText("Verified account progress is unavailable right now. No device-only level or medal is shown; retry from Daily Check-in when online.");
            });
    }
    private int number10095(Object value,int fallback){return value instanceof Number?Math.max(0,((Number)value).intValue()):fallback;}
    private void socialCenter(){
        row("💬","Messages","Open your inbox",()->startActivity(new Intent(this,InboxActivity.class)));
        row("♡","CP requests","Received, sent and active bonds",()->new KingCP236(this,null).show());
        row("👥","Followers","People following you",()->openSocialTab10083("followers"));
        row("➕","Following","People you follow",()->openSocialTab10083("following"));
        row("💜","Friends","Mutual connections",()->openSocialTab10083("friends"));
        row("📨","Invite Friends","Share your verified KING ID",this::shareInvite);
        row("👣","Visitors","Recent profile visits","detail_profile_visitors");
        row("▣","Square / Moments","Posts and activity",()->openCommunity("Moments"));row("👤","People Search","KING ID and profiles",()->openCommunity("Search"));row("🏠","Family","Family square and members",()->openCommunity("Family"));row("💞","Relationship / CP","Requests, check-ins and bonds",()->new KingCP236(this,null).show());}
    private void ranking346(String kind){
        startActivity(new Intent(this,DiscoverActivity.class).putExtra("rank346",kind));
    }
    private void discoverCenter(){
        row("🏆","Game ranking","Top 50 game scores",()->ranking346("game"));
        row("💬","Chat ranking","Top 50 chat scores",()->ranking346("chat"));
        row("🎪","Event ranking","Top 50 event scores",()->ranking346("event"));
        row("🎮","Game Master","Game discovery","game_center");
        row("📍","Nearby / Recommended","People and rooms",()->openCommunity("Search"));
    }

    private void openPartyPanel940(String panel){
        if(roomId==null||roomId.trim().isEmpty()){
            requested348=panel;
            if(route.startsWith("detail_")){route="room_picker";render();}
            else go("room_picker");
            return;
        }
        joinForAction348(roomId,roomName,panel);
    }
    private void roomPicker348(){
        hero("Choose a Party room","Join a room to continue. Owner and admin permissions still apply.");
        row("↗","Join by room ID or invite","Enter a room ID or paste an invitation",()->{
            EditText field=new EditText(this);field.setSingleLine(true);
            AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Room ID or invite").setView(field)
                .setNegativeButton("Cancel",null).setPositiveButton("Join",null).create();
            dialog.show();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                String id=KingRoomInvite959.parse(field.getText().toString().trim());
                if(id.isEmpty()){field.setError("Enter a valid room ID or invite");return;}
                dialog.dismiss();joinForAction348(id,"Party room",requested348);
            });
        });
        row("＋","Create a room","Start a new Party room",()->startActivity(new Intent(this,PartyActivity.class)
            .putExtra("openCreateRoom",true).putExtra("requestedPanel",requested348)));
        row("↻","Refresh rooms","Reload available rooms",this::render);
        if(me==null||db==null){section("Sign in to list rooms");return;}
        listRooms348(true,null,me.getUid());
    }
    private void listRooms348(boolean own,DocumentSnapshot cursor,String uid){
        LinearLayout page=body;
        if(cursor==null)section(own?"My open rooms":"Other public rooms");
        TextView state=tv("Loading rooms…",14,sub(),false);page.addView(state);
        com.google.firebase.firestore.Query query=db.collection("live_rooms");
        query=own?query.whereEqualTo("ownerUid",uid):query.whereEqualTo("closed",false);
        if(cursor!=null)query=query.startAfter(cursor);
        query.limit(40).get(com.google.firebase.firestore.Source.SERVER).addOnCompleteListener(task->{
            if(isFinishing()||isDestroyed()||page!=body||!"room_picker".equals(route))return;
            FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
            if(current==null||!uid.equals(current.getUid())){state.setText("Account changed. Reopen this page.");return;}
            if(!task.isSuccessful()){state.setText("Unable to load rooms. Tap Refresh rooms to retry.");return;}
            List<DocumentSnapshot> docs=task.getResult().getDocuments();
            int count=0;
            for(DocumentSnapshot doc:docs){
                if(Boolean.TRUE.equals(doc.get("closed"))||own!=uid.equals(doc.get("ownerUid")))continue;
                if(!own&&(Boolean.TRUE.equals(doc.get("isPrivate"))||Boolean.TRUE.equals(doc.get("hasPassword"))))continue;
                String id=doc.getId();
                if(!id.equals(KingRoomInvite959.parse(id)))continue;
                String name=doc.get("name") instanceof String?safe(doc.getString("name"),"Party room"):"Party room";
                row("🎤",name,"Room ID "+id,()->joinForAction348(id,name,requested348));count++;
            }
            if(count==0)state.setText("No available rooms on this page.");else page.removeView(state);
            if(docs.size()==40){
                row("↓","More rooms","Load the next page",()->listRooms348(own,docs.get(39),uid));
                View more=page.getChildAt(page.getChildCount()-1);
                more.setOnClickListener(v->{page.removeView(v);listRooms348(own,docs.get(39),uid);});
            }
            if(own&&cursor==null){
                row("🔎","Browse public rooms","Choose another open room",()->listRooms348(false,null,uid));
                View browse=page.getChildAt(page.getChildCount()-1);
                browse.setOnClickListener(v->{page.removeView(v);listRooms348(false,null,uid);});
            }
        });
    }
    private void joinForAction348(String roomId,String roomName,String panel){
        Intent i=new Intent(this,PartyActivity.class);i.putExtra("directRoomId",roomId);i.putExtra("directRoomName",roomName);i.putExtra("displayName",safe(mainPrefs.getString("name","KING User"),"KING User"));i.putExtra("requestedPanel",panel);i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);startActivity(i);
    }
    private void openGiftCenter(){Intent i=new Intent(this,KingGiftCenterActivity.class);startActivity(i);}
    private void openCommunity(String tab){Intent i=new Intent(this,CommunityHubActivity.class);i.putExtra("tab",tab);startActivity(i);}
    private void openSocialTab10083(String tab){Intent i=new Intent(this,SocialActivity.class);i.putExtra("initialSocialTab10018",tab);startActivity(i);}
    private void openNotifications9981(){Intent i=new Intent(this,InboxActivity.class);i.putExtra("openNotifications10010",true);startActivity(i);}
    private void shareInvite(){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        if(current==null||db==null){toast("Sign in to share your KING ID");return;}
        String account=current.getUid();
        db.collection("public_profiles").document(account).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(this,doc->{
                FirebaseUser now=FirebaseAuth.getInstance().getCurrentUser();
                if(now==null||!account.equals(now.getUid()))return;
                String id=KingPublicId9996.verified(doc.getString("publicId"));
                if(id==null){toast("Your KING ID is not issued yet");return;}
                Intent invite=new Intent(Intent.ACTION_SEND).setType("text/plain");
                invite.putExtra(Intent.EXTRA_TEXT,"Join me on KING Plus • KING ID: "+id+"\nhttps://kingplus.swiftnote9.chatgpt.site");
                startActivity(Intent.createChooser(invite,"Invite Friends"));
            }).addOnFailureListener(this,error->toast("Cannot verify your KING ID. Retry online."));
    }

    private void detail(String r){
        String name=r.replace("detail_","").replace('_',' ');
        hero("Me • "+titleCase(name),"This sub-option is not yet backed by a verified live service.");
        section("Real available actions");
        if(r.startsWith("detail_rules_")){
            chip("No published legal document link is configured for this option.",null);
            row("📜","Current community rules","Read current in-app rules","rules");
        }else if(r.startsWith("detail_vip_")||r.startsWith("detail_noble_")){
            row("👑","Verified level information","No unverified VIP or paid privileges","level_center");
            row("💎","VIP eligibility","See current TEST limitations","vip_rules");
        }else{
            chip("This is not a functioning payment, privacy or account setting yet.",null);
            row("❓","Open Help","Working diagnostics and contacts","help");
        }
    }
    private void openMeAction9981(String action){
        if("profile_visitors".equals(action)){openCommunity("Visitors");return;}
        if("notifications".equals(action)){openNotifications9981();return;}
        if("share_profile".equals(action)){shareInvite();return;}
        if("profile_gallery".equals(action)){startActivity(new Intent(this,KingProfileGalleryActivity.class));return;}
        if("profile_videos".equals(action)){startActivity(new Intent(this,KingProfileVideos10087Activity.class));return;}
        if(me==null){toast("Sign in for your Me account options");return;}
        KingNav.openMeAction(this,action);
    }
    private void language9981(){
        java.util.Locale locale=getResources().getConfiguration().getLocales().get(0);
        hero("Language & Region",locale.getDisplayName()+" • "+java.util.TimeZone.getDefault().getID());
        row("","Keyboard settings","Manage keyboards and typing languages",()->{
            try{startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));}
            catch(Exception e){toast("Open Settings and select Keyboard");}
        });
        row("🌐","Android language settings","Open real system settings",()->{
            try{startActivity(new Intent(Settings.ACTION_LOCALE_SETTINGS));}
            catch(Exception e){toast("Open Android Settings → Languages");}
        });
    }
    private void storage9981(){
        hero("Storage","Check space on this device. Clearing replays keeps your profile, messages and account settings.");
        TextView usage=tv("Calculating storage…",15,fg(),true);
        body.addView(usage,-1,-2);
        Runnable refresh=()->cache352(usage,false);
        refresh.run();
        row("","Refresh storage","Recalculate temporary files and free space",refresh);
        row("","Clear ride previews","Remove cached replay files from this device",()->new AlertDialog.Builder(this)
            .setTitle("Clear ride previews?").setMessage("Previews will be rebuilt when played again.")
            .setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->cache352(usage,true)).show());
        row("📦","Android app settings","Manage cache or app data",()->{
            try{Intent i=new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                i.setData(android.net.Uri.parse("package:"+getPackageName()));startActivity(i);}
            catch(Exception e){toast("Open Android Settings → Apps → KING Plus");}
        });
    }
    private int scan352;
    private void cache352(TextView target,boolean clear){
        int ticket=++scan352;
        java.io.File folder=getCacheDir();
        target.setText(clear?"Clearing ride previews…":"Calculating storage…");
        new Thread(()->{
            long size=0;int removed=0;
            try{
                for(int i=1;i<=KingWolf333.COUNT+1;i++){
                    java.io.File file=new java.io.File(folder,"entry342-"+i+".mp4");
                    if(!file.isFile()||!file.getCanonicalFile().equals(file.getAbsoluteFile()))continue;
                    if(clear&&file.delete())removed++;
                    size+=file.length();
                }
                String summary="Ride previews   "+android.text.format.Formatter.formatFileSize(this,size)
                    +"\nDevice space available   "+android.text.format.Formatter.formatFileSize(this,folder.getUsableSpace())
                    +(clear?"\nFiles removed   "+removed:"");
                runOnUiThread(()->{if(ticket==scan352&&target.getParent()==body)target.setText(summary);});
            }catch(Exception e){runOnUiThread(()->{if(ticket==scan352&&target.getParent()==body)target.setText("Could not read storage. Tap Refresh storage.");});}
        },"me-storage").start();
    }
    private void about9981(){
        String version="Unknown";
        try{android.content.pm.PackageInfo p=getPackageManager().getPackageInfo(getPackageName(),0);
            if(p.versionName!=null)version=p.versionName;}catch(Exception ignored){}
        hero("ℹ KING Plus","Installed version "+version+" • "+getPackageName());
        chip("Party/Games/Gifts TEST version; paid recharge/VIP production not enabled.",null);
        row("🛡","Community safety","Current in-app rules","rules");
        row("❓","Help Center","Real support and diagnostics","help");
    }
    private void policyPage9981(String kind){
        if("privacy".equals(kind)){
            hero("🔐 Privacy Policy","Control the privacy options that are available in this TEST build.");
            section("Available controls");
            row("🛡","Open live privacy controls","Find-me, online status, room invites and private messages","settings_privacy");
            row("🚫","Blocked accounts","Review or unblock cloud-saved accounts","detail_blocked");
            chip("Official privacy-policy web URL is not configured in this app build.",null);
            chip("Some cloud reports are write-only for normal accounts; this page does not claim server report access.",null);
        }else{
            hero("📄 Terms of Service","Read the current in-app service summary for this TEST build.");
            section("Service summary");
            chip("Use KING Plus lawfully and respectfully. Do not harass, spam, impersonate, or abuse rooms, messages, gifts, or games.",null);
            chip("Wallet, VIP, SVIP and task rewards are not granted from local TEST actions.",null);
            chip("Official Terms of Service URL is not configured in this app build.",null);
            row("📜","Community rules","Open detailed community and fair-play rules","rules");
        }
    }
    private void help9981(String topic){
        switch(topic){
            case "login":
                hero("🔐 Login Help","Google and phone OTP require correctly configured Firebase provider.");
                row("🔌","Connection Diagnostics","Test real Firebase connection",
                    ()->startActivity(new Intent(this,KingConnection983Activity.class)));
                row("🔐","Account Settings","Sign-in and device history","settings_account");break;
            case "party":
                hero("🎤 Party Help","Join a live room, sit on a Mic seat and approve microphone permission.");
                row("🎤","Open live Party","Real host, cohost and mic options",
                    ()->openPartyPanel940("room348"));break;
            case "gift":
                hero("🎁 Gift Help","Free Gift catalog and receiver ACK need connected accounts.");
                row("🎁","Gift Center","Open functional catalog",this::openGiftCenter);break;
            case "games":
                hero("🎮 Games Help","Ready, Start, Submit and Rematch with real Room members.");
                row("🎮","Game Center","Open actual playable options","game_center");break;
        }
        row("❓","All help","Other support","help");
    }
    private void fairPlay9981(){
        hero("🎮 Fair Play","FREE social multiplayer, not wagering.");
        chip("Only living Ready members should move; 4-of-5 Bingo cannot win.",null);
        chip("Random scores require trusted server authority for full anti-cheat.",null);
        row("🎮","Game Center","Play a real room game","game_center");
    }
    private String titleCase(String s){StringBuilder b=new StringBuilder();for(String x:s.split(" ")){if(x.isEmpty())continue;if(b.length()>0)b.append(' ');b.append(Character.toUpperCase(x.charAt(0))).append(x.substring(1));}return b.toString();}
}
