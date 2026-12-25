package com.kingplus.social;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import com.google.firebase.auth.*;
import com.google.firebase.firestore.*;
import java.util.ArrayList;

/** One inline picker shared by Style Center, Backpack and level benefits. */
final class KingStyleShelf351 extends LinearLayout {
    static final String[] TYPES={"Frames","Entrances","Bubbles"};
    private static final String[] TITLES={"Frames","Entry effects","Messages"};
    private static final String[] RESET={"Minimal Frame","None","Classic Purple"};
    private static final String[][] KEYS={KingCosmetics.FRAMES,KingCosmetics.EFFECTS,KingCosmetics.BUBBLES};
    private static final int GOLD=0xffffda94,INK=0xff171524,SOFT=0xffc9c6db;
    private final Activity owner;
    private final LinearLayout tabs,filters;
    private final FrameLayout preview;
    private final TextView title,apply;
    private final GridView grid;
    private final ArrayList<String> items=new ArrayList<>();
    private final String[] worn=RESET.clone();
    private final int[] offsets=new int[3];
    private final String uid;
    private int type,filter;
    private String selection;
    private boolean ready,saving;
    private String failure;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private android.graphics.drawable.GradientDrawable panel(int color,boolean chosen){
        android.graphics.drawable.GradientDrawable g=new android.graphics.drawable.GradientDrawable();
        g.setColor(color);g.setCornerRadius(dp(13));if(chosen)g.setStroke(dp(1),GOLD);return g;
    }
    private TextView label(String text,int size,int color){
        TextView t=new TextView(owner);t.setText(text);t.setTextSize(size);t.setTextColor(color);
        t.setGravity(Gravity.CENTER);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(dp(3),0,dp(3),0);return t;
    }
    private final String level;
    KingStyleShelf351(Activity a,String category,String initial){this(a,category,initial,false);}
    KingStyleShelf351(Activity a,String category,String initial,boolean limited){
        super(a);owner=a;level=limited?KingCosmetics.styleLevel351(initial):null;
        FirebaseUser user=FirebaseAuth.getInstance().getCurrentUser();uid=user==null?null:user.getUid();
        setOrientation(VERTICAL);setBackground(panel(INK,false));setPadding(dp(8),dp(8),dp(8),dp(8));
        tabs=new LinearLayout(a);addView(tabs,-1,dp(44));
        filters=new LinearLayout(a);addView(filters,-1,dp(42));
        LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER);
        preview=new FrameLayout(a);bar.addView(preview,new LayoutParams(0,dp(98),1));
        LinearLayout controls=new LinearLayout(a);controls.setOrientation(VERTICAL);
        title=label("",12,SOFT);controls.addView(title,-1,dp(48));
        apply=label("",14,INK);apply.setBackground(panel(GOLD,false));apply.setTag("wear351");
        controls.addView(apply,-1,dp(44));bar.addView(controls,new LayoutParams(0,-2,1));
        addView(bar,-1,-2);
        grid=new GridView(a);grid.setTag("styles351");grid.setNumColumns(2);
        grid.setHorizontalSpacing(dp(7));grid.setVerticalSpacing(dp(7));grid.setPadding(0,dp(8),0,dp(8));
        grid.setOnTouchListener((v,e)->{v.getParent().requestDisallowInterceptTouchEvent(e.getActionMasked()!=MotionEvent.ACTION_UP&&e.getActionMasked()!=MotionEvent.ACTION_CANCEL);return false;});
        grid.setOnItemClickListener((parent,v,pos,id)->{
            selection=items.get(pos);stage();adapter.notifyDataSetChanged();
        });
        addView(grid,new LayoutParams(-1,0,1));
        apply.setOnClickListener(v->{if(failure!=null)load();else save();});
        selection=initial;
        switchTo(category);
        load();
    }
    android.os.Bundle snapshot355(){
        android.os.Bundle state=new android.os.Bundle();
        offsets[type]=Math.max(0,grid.getFirstVisiblePosition());
        state.putInt("filter",filter);state.putIntArray("positions",offsets.clone());return state;
    }
    void restore355(android.os.Bundle state){
        if(state==null)return;
        filter=Math.max(0,Math.min(type==0?3:2,state.getInt("filter")));
        int[] positions=state.getIntArray("positions");
        if(positions!=null&&positions.length==offsets.length)System.arraycopy(positions,0,offsets,0,offsets.length);
        rebuild();
    }
    String category(){return TYPES[type];}
    String selected(){return selection;}
    void switchTo(String category){
        offsets[type]=Math.max(0,grid.getFirstVisiblePosition());
        int next="Bubbles".equals(category)?2:"Entrances".equals(category)?1:0;
        if(type!=next&&grid.getAdapter()!=null)selection=null;
        type=next;
        if(type!=0&&filter==3)filter=0;
        rebuild();
    }
    private void rebuild(){
        tabs.removeAllViews();filters.removeAllViews();
        for(int i=0;i<3;i++){
            final int k=i;
            TextView t=label(TITLES[i],13,type==i?GOLD:SOFT);t.setTag(TYPES[i]);
            t.setSelected(type==i);if(type==i)t.setBackground(panel(0xff393045,false));
            t.setOnClickListener(v->switchTo(TYPES[k]));tabs.addView(t,new LayoutParams(0,-1,1));
        }
        filters.setVisibility(level==null?VISIBLE:GONE);
        String[] groups={"All","VIP","SVIP","User"};
        for(int i=0;i<(type==0?4:3);i++){
            final int k=i;TextView t=label(groups[i],13,filter==i?GOLD:SOFT);
            t.setTag("filter355:"+groups[i]);t.setSelected(filter==i);if(filter==i)t.setBackground(panel(0xff393045,false));t.setOnClickListener(v->{filter=k;selection=null;java.util.Arrays.fill(offsets,0);rebuild();});
            filters.addView(t,new LayoutParams(0,-1,1));
        }
        items.clear();
        for(String key:KEYS[type]){
            if(RESET[type].equals(key)||!KingCosmetics.inCurrentCatalog(key))continue;
            if(level!=null&&(KingCosmetics.rewardTier(key)==0||!level.equals(KingCosmetics.styleLevel351(key))))continue;
            if(filter!=0&&!key.startsWith(groups[filter]+" "))continue;
            items.add(key);
        }
        if(items.isEmpty()){
            selection=null;grid.setAdapter(adapter);stage();return;
        }
        if(!items.contains(selection))selection=items.contains(worn[type])?worn[type]:items.get(0);
        grid.setAdapter(adapter);grid.setSelection(offsets[type]);stage();
    }
    private boolean current(){
        FirebaseUser u=FirebaseAuth.getInstance().getCurrentUser();
        return u!=null&&u.getUid().equals(uid)&&!owner.isDestroyed()&&!owner.isFinishing();
    }
    private void load(){
        failure=null;ready=false;stage();
        if(!current())return;
        FirebaseFirestore.getInstance().collection("public_profiles").document(uid).get(Source.SERVER).addOnCompleteListener(task->{
            if(!current())return;
            if(!task.isSuccessful()){failure="Could not load profile";stage();return;}
            for(int i=0;i<3;i++)worn[i]=KingPublicStyle323.read(task.getResult(),KingPublicStyle323.FIELDS[i]);
            ready=true;stage();adapter.notifyDataSetChanged();
        });
    }
    private void save(){
        if(!current()||saving||!ready||selection==null)return;
        final int k=type;
        String field=KingPublicStyle323.FIELDS[k],key=selection.equals(worn[k])?RESET[k]:selection;
        saving=true;stage();
        KingPublicStyle323.save(FirebaseFirestore.getInstance(),uid,field,key).addOnCompleteListener(task->{
            if(!current())return;
            saving=false;
            if(task.isSuccessful()){
                KingPublicStyle323.cache(owner,field,key);worn[k]=key;owner.setResult(Activity.RESULT_OK);
            }
            Toast.makeText(owner,task.isSuccessful()?"Profile updated":"Could not save. Check your connection and retry.",Toast.LENGTH_SHORT).show();
            stage();adapter.notifyDataSetChanged();
        });
    }
    private String name(String key){
        return type==1?KingEntranceView.entryLabel299(key):KingCosmetics.displayName(key);
    }
    private void stage(){
        if(selection==null){
            preview.removeAllViews();title.setText("No styles for this selection");
            apply.setText("Choose another tab");apply.setEnabled(false);apply.setAlpha(.6f);return;
        }
        sample(preview,selection,true);
        title.setText(failure!=null?failure:name(selection));
        apply.setText(uid==null?"Sign in required":failure!=null?"Retry":!ready?"Loading…":saving?"Saving…":selection.equals(worn[type])?"Remove":"Use this item");
        apply.setEnabled(!saving&&(ready||failure!=null));apply.setAlpha(apply.isEnabled()?1:.6f);
    }
    private void sample(FrameLayout slot,String key,boolean large){
        slot.removeAllViews();
        View content;int width=-1,height=-1;
        if(type==2){
            LinearLayout box=new LinearLayout(owner);box.addView(label(large?"Hello":"Hi",14,0xffffffff));
            KingWelcomeGif294.applyChatStyle(box,key);content=box;width=-2;height=-2;
        }else if(type==0){
            content=new View(owner);content.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            content.setBackground(KingCosmetics.avatarFrame(owner,key,false));width=height=dp(large?96:86);
        }else if(KingWolf333.KEY.equals(key)){
            if(large)content=new KingWolf333(owner,key);
            else content=label("Wolf  ▷",15,GOLD);
        }else{
            KingEntryTile326 entry=new KingEntryTile326(owner);entry.bind(key);content=entry;
        }
        slot.addView(content,new FrameLayout.LayoutParams(width,height,Gravity.CENTER));
    }
    private final BaseAdapter adapter=new BaseAdapter(){
        public int getCount(){return items.size();}
        public String getItem(int i){return items.get(i);}
        public long getItemId(int i){return i;}
        public View getView(int i,View recycled,ViewGroup parent){
            String key=getItem(i);
            LinearLayout card=(LinearLayout)recycled;
            if(card==null){
                card=new LinearLayout(owner);card.setOrientation(VERTICAL);
                card.addView(new FrameLayout(owner),-1,dp(90));card.addView(label("",12,SOFT),-1,dp(50));
            }
            boolean active=key.equals(worn[type]);
            card.setBackground(panel(active?0xff383044:0xff242235,key.equals(selection)));
            card.setTag(key);card.setContentDescription(name(key)+(active?", wearing":""));
            sample((FrameLayout)card.getChildAt(0),key,false);
            TextView caption=(TextView)card.getChildAt(1);
            caption.setText((active?"✓ ":"")+name(key));caption.setTextColor(active?GOLD:SOFT);
            return card;
        }
    };
}
