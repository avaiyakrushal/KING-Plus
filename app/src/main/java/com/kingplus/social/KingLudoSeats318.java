package com.kingplus.social;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
import java.util.Map;

/** Match players only. A profile listener belongs to the avatar view, not a roll. */
final class KingLudoSeats318 {
    private final Activity a;
    private final OnlineLudoBoardView board;
    private final LinearLayout[] tiles=new LinearLayout[4];
    private final String[] bound=new String[4];
    private final TextView[] names=new TextView[4],details=new TextView[4];
    private final String[] colors={"Red","Blue","Yellow","Green"};
    private final int[] accent={0xffff7186,0xff64caff,0xffffd164,0xff5aeab3};
    private final LinearLayout top,bottom;
    private int dp(int v){return Math.round(v*a.getResources().getDisplayMetrics().density);}
    KingLudoSeats318(Activity a,LinearLayout page,OnlineLudoBoardView board){
        this.a=a;this.board=board;
        top=row(page,0,1);
        page.addView(board,new LinearLayout.LayoutParams(-1,-2));
        bottom=row(page,3,2);
    }
    private LinearLayout row(LinearLayout page,int left,int right){
        LinearLayout row=new LinearLayout(a);
        for(int i:new int[]{left,right}){
            LinearLayout tile=tiles[i]=new LinearLayout(a);
            tile.setGravity(Gravity.CENTER_VERTICAL);tile.setPadding(dp(5),0,dp(5),0);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(56),1);
            lp.setMargins(dp(2),dp(4),dp(2),dp(4));row.addView(tile,lp);
            LinearLayout info=new LinearLayout(a);info.setOrientation(LinearLayout.VERTICAL);
            info.setPadding(dp(6),0,0,0);
            names[i]=label(14);details[i]=label(11);
            info.addView(names[i],-1,dp(22));info.addView(details[i],-1,dp(19));
            tile.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            tile.setOnClickListener(v->board.rollFromSeat318(i));
        }
        page.addView(row,-1,-2);return row;
    }
    private TextView label(int size){
        TextView t=new TextView(a);t.setSingleLine();t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setTextColor(Color.WHITE);t.setTextSize(size);t.setTypeface(null,Typeface.BOLD);return t;
    }
    private String item(Object raw,int i){
        if(!(raw instanceof List)||((List<?>)raw).size()<=i)return "";
        Object x=((List<?>)raw).get(i);return x instanceof String?((String)x).trim():"";
    }
    void bind(Map<String,Object> state,boolean offline,boolean bots){
        int vis=state==null?View.GONE:View.VISIBLE;
        top.setVisibility(vis);bottom.setVisibility(vis);
        com.google.firebase.auth.FirebaseUser me=null;
        try{me=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();}catch(IllegalStateException ignored){}
        String viewer=me==null?"":me.getUid();
        for(int i=0;i<4;i++){
            LinearLayout tile=tiles[i];
            if(state==null||!(state.get("turn") instanceof Number)||!(state.get("capacity") instanceof Number)||((Number)state.get("capacity")).intValue()==2&&(i==1||i==3)){
                if(tile.getChildCount()>1)tile.removeViewAt(0);
                tile.setVisibility(View.INVISIBLE);bound[i]=null;continue;
            }
            tile.setVisibility(View.VISIBLE);
            String uid=offline?(i==0?viewer:""):item(state.get("players"),i);
            boolean self=!uid.isEmpty()&&uid.equals(viewer);
            String name=offline?(self?"You":bots&&i!=0?"Bot "+i:colors[i]):item(state.get("names"),i);
            if(name.isEmpty())name=uid.isEmpty()?"Waiting…":colors[i];
            names[i].setText(name+(self&&!offline?" • You":""));
            String key=viewer+"|"+uid+"|"+name;
            if(!key.equals(bound[i])){
                bound[i]=key;
                if(tile.getChildCount()>1)tile.removeViewAt(0);
                KingProfileAvatar avatar=new KingProfileAvatar(a,name,17);
                tile.addView(avatar,0,new LinearLayout.LayoutParams(dp(44),dp(44)));
                if(offline&&bots&&i!=0)avatar.initial.setText("🤖");
                if(!offline&&uid.isEmpty())avatar.initial.setText("+");
                if(KingDocumentId10036.valid(uid)){
                    KingLive247.watch(avatar,"public_profiles/"+uid,d->{
                        if(d==null){
                            com.google.firebase.auth.FirebaseUser currentUser=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                            if(currentUser==null||!viewer.equals(currentUser.getUid())){
                                avatar.setCosmeticFrame("Minimal Frame");
                                avatar.photo.setTag(null);avatar.photo.setImageDrawable(null);avatar.initial.setVisibility(View.VISIBLE);
                            }
                            return;
                        }
                        String cosmetic=KingWear316.selected(d);
                        if(self&&KingCosmetics.pendingValue316(a,"equippedFrame")!=null)cosmetic=KingCosmetics.frame(a);
                        avatar.setCosmeticFrame(cosmetic);
                        KingProfileImages10068.load(a,avatar.photo,avatar.initial,d.getString("photoUrl"));
                    });
                    if(self&&me.getPhotoUrl()!=null)KingProfileImages10068.load(a,avatar.photo,avatar.initial,me.getPhotoUrl().toString());
                }
            }
            String phase=String.valueOf(state.get("phase"));
            boolean current=((Number)state.get("turn")).intValue()==i&&!phase.equals("lobby")&&!phase.equals("cancelled");
            boolean roll=current&&phase.equals("roll")&&(offline?(!bots||i==0):self)&&board.canRoll318(i);
            String action=phase.equals("finished")?"Winner":roll?"Tap to roll":phase.equals("move")?"Moving":phase.equals("resolve")?"Rolling…":"Turn";
            details[i].setTextColor(accent[i]);details[i].setText(colors[i]+(current?" • "+action:""));
            tile.setEnabled(roll);
            GradientDrawable glass=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{(accent[i]&0xffffff)|(current?0x66000000:0x29000000),0xff10192f});
            glass.setCornerRadius(dp(16));glass.setStroke(dp(current?2:1),current?0xffffdf89:0x55b5daf8);
            tile.setBackground(glass);
        }
    }
}
