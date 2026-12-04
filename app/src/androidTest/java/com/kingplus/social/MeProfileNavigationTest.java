package com.kingplus.social;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MeProfileNavigationTest {
    private static View row(View view,String label){
        CharSequence description=view.getContentDescription();
        if(description!=null&&description.toString().startsWith(label+", "))return view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                View result=row(group.getChildAt(i),label);
                if(result!=null)return result;
            }
        }
        return null;
    }

    private static SearchView search(View view){
        if(view instanceof SearchView)return (SearchView)view;
        if(view instanceof ViewGroup){
            ViewGroup group=(ViewGroup)view;
            for(int i=0;i<group.getChildCount();i++){
                SearchView result=search(group.getChildAt(i));
                if(result!=null)return result;
            }
        }
        return null;
    }

    @Test public void searchProfileCenterAndReturnToMenu(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(activity->{
                View root=activity.findViewById(android.R.id.content);
                SearchView filter=search(root);
                assertNotNull(filter);
                filter.setQuery("profile center",false);
                View profile=row(root,"Profile Center");
                assertNotNull(profile);
                assertTrue(profile.isShown());
                assertEquals(View.GONE,row(root,"Coin Mall").getVisibility());
                profile.performClick();
                SearchView inner=search(root);
                assertNotNull(inner);
                inner.setQuery("unmatched-query-145",false);
                assertTrue(root.findViewWithTag("empty-options").isShown());
                inner.setQuery("gift history",false);
                assertTrue(row(root,"Gift History").isShown());
                assertFalse(root.findViewWithTag("empty-options").isShown());
                activity.onBackPressed();
                assertTrue(row(root,"Coin Mall").isShown());
            });
        }
    }

    @Test public void avatarUsesCircularCropAndWholeInitial(){
        try(ActivityScenario<KingProfileVideos10087Activity> scenario=ActivityScenario.launch(KingProfileVideos10087Activity.class)){
            scenario.onActivity(activity->{
                KingProfileAvatar avatar=new KingProfileAvatar(activity,"👑 KING",24);
                assertEquals("👑",avatar.initial.getText().toString());
                assertEquals("👨‍👩‍👧",KingProfileAvatar.firstGrapheme("👨‍👩‍👧 Family"));
                assertTrue(avatar.getClipToOutline());
                assertEquals(android.widget.ImageView.ScaleType.CENTER_CROP,avatar.photo.getScaleType());
            });
        }
    }

    @Test public void signedOutVideoManagerShowsSignInState(){
        try(ActivityScenario<KingProfileVideos10087Activity> scenario=
                ActivityScenario.launch(KingProfileVideos10087Activity.class)){
            scenario.onActivity(activity->{
                ViewGroup root=activity.findViewById(android.R.id.content);
                java.util.ArrayList<View> matches=new java.util.ArrayList<>();
                root.findViewsWithText(matches,"Sign in to manage cloud profile videos",View.FIND_VIEWS_WITH_TEXT);
                assertEquals(1,matches.size());
                assertTrue(((TextView)matches.get(0)).isShown());
            });
        }
    }
}
