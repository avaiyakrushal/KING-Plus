package com.kingplus.social;
import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TreasureHunt225Test {
    private View find(View v,String label){
        if(String.valueOf(v.getContentDescription()).startsWith(label)||
                (v instanceof TextView&&((TextView)v).getText().toString().startsWith(label)))return v;
        if(v instanceof ViewGroup){
            ViewGroup g=(ViewGroup)v;
            for(int i=0;i<g.getChildCount();i++){View child=find(g.getChildAt(i),label);if(child!=null)return child;}
        }
        return null;
    }
    private void tap(View root,String label){
        View v=find(root,label);
        assertNotNull(label,v);assertTrue(label,v.isEnabled());assertTrue(label,v.performClick());
    }
    @Test public void everyLevelHasDistinctMatchingRewards(){
        java.util.Set<Integer> colors=new java.util.HashSet<>(), designs=new java.util.HashSet<>();
        for(String name:KingCosmetics.FRAMES){
            if(KingCosmetics.rewardTier(name)==0)continue;
            int color=KingCosmetics.rewardColor(name);
            assertTrue(colors.add(color));
            assertTrue(designs.add(KingCosmetics.design(name)));
            for(String kind:new String[]{"Arrival","Bubble"}){
                String paired=name.replace("Royal",kind);
                assertEquals(color,KingCosmetics.rewardColor(paired));
                assertEquals(KingCosmetics.design(name),KingCosmetics.design(paired));
            }
        }
        assertEquals(100,colors.size());
        assertEquals(0xffc0c0c0,KingCosmetics.rewardColor("User Royal 1"));
    }

    @Test public void retiredHuntExitsNormalGameLauncher(){
        Context context=ApplicationProvider.getApplicationContext();
        Intent intent=new Intent(context,GamePlayActivity.class).putExtra("game","Treasure Hunt");
        try(ActivityScenario<GamePlayActivity> game=ActivityScenario.launch(intent)){
            assertEquals(androidx.lifecycle.Lifecycle.State.DESTROYED,game.getState());
        }
    }

    @Test public void finishFiveMapsResumeAndReplay(){
        org.junit.Assume.assumeTrue("profileQa".equals(BuildConfig.BUILD_TYPE));
        Context context=ApplicationProvider.getApplicationContext();
        assertEquals("treasure",KingGameRoutes980.roomRoundType("Hunt"));
        assertEquals("hunt",KingGameRoutes980.localGame("Treasure Hunt"));
        android.content.SharedPreferences prefs=context.getSharedPreferences("hunt225",0);
        prefs.edit().clear().commit();
        Intent intent=new Intent(context,GamePlayActivity.class).putExtra("game","Treasure Hunt")
                .putExtra("qaArchivedHunt",true);
        try(ActivityScenario<GamePlayActivity> game=ActivityScenario.launch(intent)){
            game.onActivity(a->tap(a.getWindow().getDecorView(),"Row 1, column 1,"));
            game.recreate();
            game.onActivity(a->{
                View root=a.getWindow().getDecorView();
                assertFalse(find(root,"Row 1, column 1,").isEnabled());
                for(int i=0;i<5;i++){
                    assertNotNull(find(root,(i+1)+" / 5"));
                    KingHunt225 h=KingHunt225.load(prefs.getString("run",""),new java.util.Random());
                    if(!h.done()){
                        if(h.last<0){int miss=(h.target+1)%h.cells();
                            tap(root,"Row "+(miss/h.width()+1)+", column "+(miss%h.width()+1)+",");}
                        tap(root,"Show possible chests");
                        tap(root,"Row "+(h.target/h.width()+1)+", column "+(h.target%h.width()+1)+",");
                    }
                    assertNotNull(find(root,"Treasure found!"));
                    tap(root,i==4?"Play again":"Next map");
                }
                assertTrue(prefs.getInt("best",0)>0);
                assertNotNull(find(root,"Score 0 "));
            });
        }finally{prefs.edit().clear().commit();}
    }
}
