package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.IntConsumer;

/** Consistent root-tab navigation and exit behavior for KING Plus. */
public final class KingNav {
    private KingNav() {}

    public static void openRoot(Activity activity, int tab) {
        if (activity == null) return;
        boolean partyKept=PartyActivity.activeMinimizedParty(activity)!=null;
        Intent i;
        if (tab == 0 || tab == 1) {
            // A hub instance may currently show KTV, PK, Match or Stage rather than Home.
            i = new Intent(activity, KingParityHubActivity.class);
            i.putExtra("route", "home");
        } else if (tab == 2) {
            // Games is the second root tab; preserve a minimized Party when browsing.
            i = new Intent(activity, partyKept?KingPartyBrowseActivity.class:MainActivity.class);
            i.putExtra("openTab", 1);
        } else if (tab == 3) {
            if (activity instanceof DiscoverActivity) return;
            i = new Intent(activity, DiscoverActivity.class);
        } else if (tab == 4) {
            if (activity instanceof InboxActivity) return;
            i = new Intent(activity, InboxActivity.class);
        } else {
            i = new Intent(activity, partyKept?KingPartyBrowseActivity.class:MainActivity.class);
            i.putExtra("openTab", 4);
        }
        // CLEAR_TOP to an older root would finish every Activity above it, including the Party.
        i.addFlags((partyKept?Intent.FLAG_ACTIVITY_REORDER_TO_FRONT:Intent.FLAG_ACTIVITY_CLEAR_TOP)
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        final Intent target = i;
        KingSafe.run(activity,"root-nav-"+tab,()->activity.startActivity(target));
    }

    // Preserve historic route IDs: 1 is an alias for Home, not a sixth visible tab.
    public static final int NAV_HEIGHT_DP = 68;
    public static final int ACTION_HEIGHT_DP = 48;
    public static final int ACTION_TEXT_SP = 14;
    private static final int[] ROOT_IDS = {0, 2, 3, 4, 5};
    private static final String[] ROOT_NAMES = {"Home", "Games", "Discover", "Messages", "Me"};
    // Custom royal artwork follows the root tab order.

    private static int dp(Activity a, int n) {
        return Math.round(n * a.getResources().getDisplayMetrics().density);
    }

    public static LinearLayout bottomBar(Activity a, int selected, IntConsumer onSelect) {
        LinearLayout bar = new LinearLayout(a);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(a,4),dp(a,4),dp(a,4),dp(a,4));
        bar.setBackground(royalNavBackground(a,false));
        int activeId = selected == 1 ? 0 : selected;
        for (int i=0;i<ROOT_IDS.length;i++) {
            final int tab=ROOT_IDS[i];
            boolean active=tab==activeId;
            LinearLayout item=new LinearLayout(a);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            if(active)item.setBackground(royalNavBackground(a,true));
            RoyalNavIcon icon=new RoyalNavIcon(a,i);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            TextView label=new TextView(a);
            label.setText(ROOT_NAMES[i]);label.setTextSize(11);label.setGravity(Gravity.CENTER);
            label.setTypeface(null,Typeface.BOLD);
            label.setTextColor(active?0xffffe5a0:0xff382052);
            label.setSingleLine(true);
            item.addView(icon,new LinearLayout.LayoutParams(-1,dp(a,36)));
            item.addView(label,new LinearLayout.LayoutParams(-1,dp(a,19)));
            item.setContentDescription(ROOT_NAMES[i]+(active?" selected":""));
            item.setSelected(active);
            item.setOnClickListener(v->onSelect.accept(tab));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1);
            lp.setMargins(dp(a,2),0,dp(a,2),0);
            bar.addView(item,lp);
        }
        return bar;
    }

    private static android.graphics.drawable.GradientDrawable royalNavBackground(Activity a,boolean active){
        android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.TL_BR,active?
                new int[]{0xffa85dc8,0xff70309a,0xff43216f}:new int[]{0xfffffbef,0xfffff3df,0xfffaedf7});
        d.setCornerRadius(dp(a,active?15:17));
        d.setStroke(dp(a,1),active?0xffffd476:0xffead2a1);
        return d;
    }

    /** Resolution-independent royal emblems; no system emoji or external asset needed. */
    private static final class RoyalNavIcon extends View {
        private final int type;
        private final android.graphics.Paint p=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        private static final int GOLD=0xffe7a22e, LIGHT=0xffffe7a3, EDGE=0xffa96a25, PURPLE=0xff6935a2, DARK=0xff39165d;
        RoyalNavIcon(Activity a,int type){super(a);this.type=type;}
        private void fill(int color){p.setShader(null);p.setStyle(android.graphics.Paint.Style.FILL);p.setColor(color);}
        private void stroke(int color,float width){p.setShader(null);p.setStyle(android.graphics.Paint.Style.STROKE);p.setColor(color);p.setStrokeWidth(width);p.setStrokeJoin(android.graphics.Paint.Join.ROUND);p.setStrokeCap(android.graphics.Paint.Cap.ROUND);}
        private void gradient(float y1,float y2,int top,int bottom){
            fill(top);p.setShader(new android.graphics.LinearGradient(0,y1,0,y2,top,bottom,android.graphics.Shader.TileMode.CLAMP));
        }
        private android.graphics.Path path(float... xy){
            android.graphics.Path q=new android.graphics.Path();q.moveTo(xy[0],xy[1]);
            for(int i=2;i<xy.length;i+=2)q.lineTo(xy[i],xy[i+1]);q.close();return q;
        }
        private void shape(android.graphics.Canvas c,android.graphics.Path q,int top,int bottom){
            gradient(7,54,top,bottom);c.drawPath(q,p);stroke(EDGE,1.4f);c.drawPath(q,p);
        }
        private void round(android.graphics.Canvas c,float l,float t,float r,float b,float radius,int top,int bottom){
            gradient(t,b,top,bottom);c.drawRoundRect(l,t,r,b,radius,radius,p);
            stroke(EDGE,1.4f);c.drawRoundRect(l,t,r,b,radius,radius,p);
        }
        private void jewel(android.graphics.Canvas c,float x,float y,float r,int top,int bottom){
            gradient(y-r,y+r,top,bottom);c.drawCircle(x,y,r,p);stroke(EDGE,1.2f);c.drawCircle(x,y,r,p);
        }
        private void crown(android.graphics.Canvas c){
            shape(c,path(22,6,27,10,32,4,37,10,42,6,39,17,25,17),LIGHT,GOLD);
            fill(LIGHT);c.drawRoundRect(25,17,39,19,1,1,p);
            fill(0xfffff6d2);c.drawCircle(22,6,1.5f,p);c.drawCircle(32,4,1.5f,p);c.drawCircle(42,6,1.5f,p);
        }
        @Override protected void onDraw(android.graphics.Canvas c){
            super.onDraw(c);
            float s=Math.min(getWidth(),getHeight())/64f;
            c.save();c.translate((getWidth()-64*s)/2f,(getHeight()-64*s)/2f);c.scale(s,s);
            fill(0x287f4396);c.drawOval(10,54,54,61,p);
            switch(type){
                case 0:
                    round(c,17,32,47,55,4,LIGHT,GOLD);
                    shape(c,path(10,34,32,15,54,34,47,37,32,24,17,37),0xfffff0b6,GOLD);
                    round(c,27,39,37,55,3,PURPLE,DARK);
                    for(int side:new int[]{-1,1}){
                        stroke(GOLD,1.5f);c.drawLine(32+side*22,55,32+side*25,32,p);
                        fill(LIGHT);
                        for(int k=0;k<4;k++){float x=32+side*(22+k*.8f),y=52-k*5;c.drawOval(x-2.3f,y-3.4f,x+2.3f,y+2.6f,p);}
                    }
                    break;
                case 1:
                    android.graphics.Path pad=new android.graphics.Path();
                    pad.moveTo(17,22);pad.cubicTo(9,22,6,34,6,47);pad.cubicTo(6,56,15,57,22,47);
                    pad.lineTo(26,43);pad.lineTo(38,43);pad.lineTo(42,47);pad.cubicTo(49,57,58,56,58,47);
                    pad.cubicTo(58,34,55,22,47,22);pad.close();
                    shape(c,pad,0xffa764d2,DARK);
                    fill(LIGHT);c.drawRoundRect(14,30,26,34,1.5f,1.5f,p);c.drawRoundRect(18,26,22,38,1.5f,1.5f,p);
                    jewel(c,44,30,3,LIGHT,GOLD);jewel(c,50,36,3,LIGHT,GOLD);jewel(c,38,36,3,LIGHT,GOLD);jewel(c,44,42,3,LIGHT,GOLD);
                    break;
                case 2:
                    jewel(c,32,36,23,LIGHT,GOLD);jewel(c,32,36,19,0xffa566ce,DARK);
                    shape(c,path(32,17,37,31,51,36,37,41,32,55,27,41,13,36,27,31),LIGHT,GOLD);
                    fill(0xfffff0c0);c.drawPath(path(32,17,32,36,27,31),p);
                    jewel(c,32,36,3,0xfffff3cb,GOLD);
                    break;
                case 3:
                    round(c,8,24,56,54,7,LIGHT,GOLD);
                    shape(c,path(9,26,32,45,55,26,55,24,9,24),0xffae66d0,DARK);
                    stroke(0xffffe9a9,1.6f);c.drawLine(11,49,23,39,p);c.drawLine(53,49,41,39,p);
                    break;
                default:
                    jewel(c,32,36,23,LIGHT,GOLD);jewel(c,32,36,19,0xffa566ce,DARK);
                    jewel(c,32,29,7.5f,LIGHT,GOLD);
                    gradient(38,53,LIGHT,GOLD);c.drawOval(17,38,47,54,p);
                    stroke(EDGE,1.1f);c.drawArc(17,38,47,54,180,180,false,p);
                    break;
            }
            crown(c);
            c.restore();
        }
    }

    public static LinearLayout bottomArea(Activity activity,int selected,IntConsumer onSelect){
        LinearLayout area=new LinearLayout(activity);
        area.setOrientation(LinearLayout.VERTICAL);
        area.addView(new MinimizedPartyBar(activity),new LinearLayout.LayoutParams(-1,dp(activity,48)));
        area.addView(bottomBar(activity,selected,onSelect),new LinearLayout.LayoutParams(-1,dp(activity,NAV_HEIGHT_DP)));
        return area;
    }

    private static final java.util.Set<MinimizedPartyBar> roomBars=
        java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static void refreshMinimizedRoom(){
        for(MinimizedPartyBar bar:new java.util.ArrayList<>(roomBars))bar.refresh();
    }

    private static final class MinimizedPartyBar extends LinearLayout {
        private final Activity host;
        private final TextView resume;

        MinimizedPartyBar(Activity activity){
            super(activity);
            host=activity;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(dp(host,8),0,dp(host,4),0);
            setBackgroundColor(0xffffe8ad);
            resume=new TextView(host);
            resume.setTextColor(0xff342143);
            resume.setTextSize(14);
            resume.setTypeface(null,Typeface.BOLD);
            resume.setGravity(Gravity.CENTER_VERTICAL);
            resume.setSingleLine(true);
            resume.setEllipsize(TextUtils.TruncateAt.END);
            resume.setPadding(dp(host,10),0,dp(host,2),0);
            resume.setOnClickListener(v->PartyActivity.restoreMinimizedParty(host));
            addView(resume,new LinearLayout.LayoutParams(0,-1,1));
            TextView leave=new TextView(host);
            leave.setText("×");
            leave.setTextSize(24);
            leave.setTextColor(0xff342143);
            leave.setGravity(Gravity.CENTER);
            leave.setContentDescription("Leave minimized Party");
            leave.setOnClickListener(v->PartyActivity.confirmLeaveMinimizedParty(host));
            addView(leave,new LinearLayout.LayoutParams(dp(host,48),-1));
            refresh();
        }

        void refresh(){
            PartyActivity party=PartyActivity.activeMinimizedParty(host);
            setVisibility(party==null?View.GONE:View.VISIBLE);
            if(party!=null)resume.setText("↥  Return to Party  ·  "+party.minimizedRoomName());
        }

        @Override protected void onAttachedToWindow(){
            super.onAttachedToWindow();
            roomBars.add(this);
            refresh();
        }

        @Override protected void onDetachedFromWindow(){
            roomBars.remove(this);
            super.onDetachedFromWindow();
        }
    }

    public static void openParty(Activity activity,Intent intent){
        if(PartyActivity.activeMinimizedParty(activity)!=null)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    public static void openHome(Activity activity,boolean focusRooms){
        Intent intent=new Intent(activity,KingParityHubActivity.class);
        intent.putExtra("route","home");
        intent.putExtra("focusLiveRooms",focusRooms);
        startBrowseTarget(activity,intent);
    }

    static void startBrowseTarget(Activity activity,Intent intent){
        boolean partyKept=PartyActivity.activeMinimizedParty(activity)!=null;
        intent.addFlags((partyKept?Intent.FLAG_ACTIVITY_REORDER_TO_FRONT:Intent.FLAG_ACTIVITY_CLEAR_TOP)
            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    public static void openMeAction(Activity activity,String action){
        // A singleTask launcher would clear the originating account stack.
        if(activity instanceof KingDeepFlowActivity &&
                ("edit_profile".equals(action)||"profile_about".equals(action)||"profile_gallery".equals(action))){
            activity.startActivity(new Intent(activity,KingPartyBrowseActivity.class)
                .putExtra("meAction9981",action).putExtra("returnToOptions350",true).putExtra("openTab",4));
            return;
        }
        boolean partyKept=PartyActivity.activeMinimizedParty(activity)!=null;
        Intent intent=new Intent(activity,partyKept?KingPartyBrowseActivity.class:MainActivity.class);
        intent.putExtra("openTab",4);
        intent.putExtra("meAction9981",action);
        startBrowseTarget(activity,intent);
    }

    public static void openMainTab(Activity activity, int tab) {
        if(tab==1){Intent games=new Intent(activity,PartyActivity.activeMinimizedParty(activity)!=null?KingPartyBrowseActivity.class:MainActivity.class);games.putExtra("openTab",1);startBrowseTarget(activity,games);return;}
        if(PartyActivity.activeMinimizedParty(activity)!=null&&tab>=0&&tab<=4){
            openRoot(activity,tab==0?0:tab+1);return;
        }
        Intent i = new Intent(activity, MainActivity.class);
        i.putExtra("openTab", tab);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        final Intent target = i;
        KingSafe.run(activity,"main-tab-"+tab,()->activity.startActivity(target));
    }

    public static void confirmExit(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        new AlertDialog.Builder(activity)
            .setTitle("Exit KING Plus?")
            .setMessage("Do you want to close the app?")
            .setNegativeButton("Stay", null)
            .setPositiveButton("Exit", (d,w) -> activity.finishAffinity())
            .show();
    }
}
