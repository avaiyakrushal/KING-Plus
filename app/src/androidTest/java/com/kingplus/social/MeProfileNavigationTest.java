package com.kingplus.social;

import android.content.Intent;
import android.view.View;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Build;
import android.view.inspector.WindowInspector;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import android.app.Activity;
import android.os.SystemClock;
import android.widget.EditText;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Source;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import org.junit.Assume;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class MeProfileNavigationTest {
    private static boolean localProject(){
        return "demo-kingplus".equals(FirebaseApp.getInstance().getOptions().getProjectId());
    }

    @BeforeClass public static void connectTestServices(){
        if(localProject()){
            com.google.firebase.storage.FirebaseStorage.getInstance().useEmulator("127.0.0.1",9199);
            FirebaseAuth.getInstance().useEmulator("127.0.0.1",9099);
            FirebaseFirestore.getInstance().useEmulator("127.0.0.1",8080);
            com.google.firebase.functions.FirebaseFunctions.getInstance().useEmulator("127.0.0.1",5001);
        }
    }

    private static View match(Activity activity,String text,int flag){
        ArrayList<View> found=new ArrayList<>();
        activity.findViewById(android.R.id.content).findViewsWithText(found,text,flag);
        return found.isEmpty()?null:found.get(0);
    }

    private static <A extends Activity> void until(ActivityScenario<A> scenario,String message,Predicate<A> condition){
        long deadline=SystemClock.elapsedRealtime()+30000;
        while(SystemClock.elapsedRealtime()<deadline){
            boolean[] ready={false};
            scenario.onActivity(activity->ready[0]=condition.test(activity));
            if(ready[0])return;
            SystemClock.sleep(120);
        }
        fail(message);
    }

    @Test public void editProfilePreservesConcurrentFieldsAndAnotherAccountSeesSave() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            DocumentReference profile=FirebaseFirestore.getInstance().collection("public_profiles").document(uid);
            HashMap<String,Object> initial=new HashMap<>();
            initial.put("uid",uid);
            initial.put("displayName","Profile Owner");
            initial.put("bio","Before");
            initial.put("hometown","Old Town");
            createFixtureProfile367(profile,initial);
            Intent me=new Intent(ApplicationProvider.getApplicationContext(),MainActivity.class).putExtra("openTab",4);
            try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(me)){
                scenario.onActivity(activity->assertTrue(match(activity,"Edit profile",View.FIND_VIEWS_WITH_TEXT).performClick()));
                until(scenario,"Profile editor did not load the saved bio",activity->{
                    View field=match(activity,"Bio",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                    if(!(field instanceof EditText)||!field.isEnabled()||!"Before".contentEquals(((EditText)field).getText()))return false;
                    ((EditText)field).setText("Changed online");
                    return true;
                });
                Tasks.await(profile.update("hometown","Other device town"),30,TimeUnit.SECONDS);
                scenario.onActivity(activity->assertTrue(match(activity,"Save Profile",View.FIND_VIEWS_WITH_TEXT).performClick()));
                until(scenario,"Save did not return to Me",activity->activity.findViewById(R.id.me_avatar_10064)!=null);
            }
            assertEquals("Changed online",Tasks.await(profile.get(Source.SERVER),30,TimeUnit.SECONDS).getString("bio"));
            auth.signOut();
            String second=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            assertNotEquals(uid,second);
            Intent publicPage=new Intent(ApplicationProvider.getApplicationContext(),KingPublicProfileActivity.class).putExtra("uid",uid);
            try(ActivityScenario<KingPublicProfileActivity> scenario=ActivityScenario.launch(publicPage)){
                until(scenario,"Viewer could not see both saved fields",activity->{
                    View about=match(activity,"Changed online",View.FIND_VIEWS_WITH_TEXT);
                    return about instanceof TextView && ((TextView)about).getText().toString().contains("Other device town");
                });
            }
        }finally{auth.signOut();}
    }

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
                assertEquals("profile center",search(root).getQuery().toString());
                assertTrue(row(root,"Profile Center").isShown());
                search(root).setQuery("",false);
                assertTrue(row(root,"Coin Mall").isShown());
            });
        }
    }

    @Test public void accountHistoryRestoresNestedParentsAfterRecreation(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(activity->{
                View root=activity.findViewById(android.R.id.content);
                assertTrue(row(root,"Settings").performClick());
                assertTrue(row(root,"Account & Security").performClick());
                assertTrue(row(root,"Login devices & history").performClick());
            });
            scenario.recreate();
            scenario.onActivity(activity->{
                View root=activity.findViewById(android.R.id.content);
                assertEquals("Login devices & history",((TextView)activity.findViewById(R.id.king_ui_title)).getText());
                activity.onBackPressed();
                assertTrue(row(root,"Change / bind phone").isShown());
                activity.onBackPressed();
                assertTrue(row(root,"Privacy").isShown());
                activity.onBackPressed();
                assertTrue(row(root,"Coin Mall").isShown());
            });
        }
    }

    private static void clickAccountDialog189(String text){
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
            for(View window:WindowInspector.getGlobalWindowViews()){
                ArrayList<View> matches=new ArrayList<>();
                window.findViewsWithText(matches,text,View.FIND_VIEWS_WITH_TEXT);
                for(View view:matches)if(view instanceof android.widget.Button && view.isShown()
                        &&text.equals(((android.widget.Button)view).getText().toString())){
                    assertTrue(view.performClick());return;
                }
            }
            fail("Missing account confirmation button: "+text);
        });
    }

    @Test public void settingsExposesBothExitActionsAndCancelDoesNotSignOut() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","settings");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(activity->{
                View root=activity.findViewById(android.R.id.content);
                assertNotNull(row(root,"Log out"));
                assertNotNull(row(root,"Switch Account"));
                assertTrue(row(root,"Account & Security").performClick());
                assertNotNull(row(root,"Log out"));
                assertTrue(row(root,"Switch Account").performClick());
            });
            clickAccountDialog189("Cancel");
            assertEquals(uid,auth.getCurrentUser().getUid());
        } finally { auth.signOut(); }
    }

    @Test public void logoutClearsFirebaseSessionWithoutDeletingAccount() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        String email="logout-"+System.nanoTime()+"@example.test", password="test-password-189";
        String uid=Tasks.await(auth.createUserWithEmailAndPassword(email,password),30,TimeUnit.SECONDS).getUser().getUid();
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","settings_account");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(activity->assertTrue(row(activity.findViewById(android.R.id.content),"Log out").performClick()));
            clickAccountDialog189("Log out");
            long deadline=SystemClock.elapsedRealtime()+10000;
            while(auth.getCurrentUser()!=null&&SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(100);
            assertNull(auth.getCurrentUser());
            assertEquals(uid,Tasks.await(auth.signInWithEmailAndPassword(email,password),30,TimeUnit.SECONDS).getUser().getUid());
        } finally { auth.signOut(); }
    }

    @Test public void mobileAndStageValidation367(){
        assertEquals("+919876543210",MainActivity.normalizePhone("98765 43210"));
        assertEquals("+16505550111",MainActivity.normalizePhone("+1 (650) 555-0111"));
        assertNull(MainActivity.normalizePhone("+91123"));
        assertNull(MainActivity.normalizePhone("0987654321"));
        assertEquals("Song",PartyActivity.songTitle367("","Host requested 🎵 Song"));
        assertEquals("Title",PartyActivity.songTitle367(" Title ","Ignored"));
        assertTrue(PartyActivity.validStageChange367(false,false,"","id",false));
        assertFalse(PartyActivity.validStageChange367(false,true,"id","other",false));
        assertFalse(PartyActivity.validStageChange367(false,false,"","id",true));
        assertFalse(PartyActivity.validStageChange367(true,true,"id","old",false));
        assertTrue(PartyActivity.validStageChange367(true,true,"id","id",false));
    }
    @Test public void phoneSignInFromWelcome367() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        auth.signOut();
        String phone="+16505550146";
        auth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(true);
        try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(MainActivity.class)){
            scenario.onActivity(a->{
                assertTrue(match(a,"Continue with Mobile Number",View.FIND_VIEWS_WITH_TEXT).performClick());
                View fields=a.phoneSheet367.findViewById(android.R.id.content);
                ((EditText)fields.findViewWithTag("phone367")).setText(phone);
                a.phoneSheet367.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            });
            until(scenario,"SMS not sent",a->a.phoneSheet367!=null&&a.phoneSheet367.findViewById(android.R.id.content).findViewWithTag("code367").isShown());
            String digits=null;
            java.net.URL url=new java.net.URL("http://127.0.0.1:9099/emulator/v1/projects/demo-kingplus/verificationCodes");
            try(java.util.Scanner input=new java.util.Scanner(url.openStream(),"UTF-8")){
                org.json.JSONArray codes=new org.json.JSONObject(input.useDelimiter("\\A").next()).getJSONArray("verificationCodes");
                for(int n=0;n<codes.length();n++){
                    org.json.JSONObject entry=codes.getJSONObject(n);
                    if(phone.equals(entry.optString("phoneNumber")))digits=entry.getString("code");
                }
            }
            assertNotNull(digits);
            final String code=digits;
            scenario.onActivity(a->{
                ((EditText)a.phoneSheet367.findViewById(android.R.id.content).findViewWithTag("code367")).setText(code);
                a.phoneSheet367.getButton(android.app.AlertDialog.BUTTON_POSITIVE).performClick();
            });
            until(scenario,"Phone account not restored",a->auth.getCurrentUser()!=null&&phone.equals(auth.getCurrentUser().getPhoneNumber())&&a.phoneSheet367==null);
        }finally{auth.signOut();auth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(false);}
    }

    @Test public void phoneVerificationLinksToExistingAccount() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        String phone="+16505550142";
        String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
        auth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(true);
        try(ActivityScenario<KingBindPhoneActivity> scenario=ActivityScenario.launch(KingBindPhoneActivity.class)){
            scenario.onActivity(activity->{
                ((EditText)match(activity,"Phone number with country code",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION)).setText(phone);
                assertTrue(match(activity,"Send verification code",View.FIND_VIEWS_WITH_TEXT).performClick());
            });
            until(scenario,"Phone verification did not send a code",activity->{
                View verify=match(activity,"Verify number",View.FIND_VIEWS_WITH_TEXT);
                return verify!=null && verify.isShown();
            });
            java.net.URL endpoint=new java.net.URL("http://127.0.0.1:9099/emulator/v1/projects/demo-kingplus/verificationCodes");
            String otp=null;
            try(java.util.Scanner response=new java.util.Scanner(endpoint.openStream(),"UTF-8")){
                org.json.JSONArray codes=new org.json.JSONObject(response.useDelimiter("\\A").next()).getJSONArray("verificationCodes");
                for(int i=0;i<codes.length();i++){
                    org.json.JSONObject entry=codes.getJSONObject(i);
                    if(phone.equals(entry.optString("phoneNumber")))otp=entry.getString("code");
                }
            }
            assertNotNull(otp);
            final String digits=otp;
            scenario.onActivity(activity->{
                ((EditText)match(activity,"6-digit SMS code",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION)).setText(digits);
                assertTrue(match(activity,"Verify number",View.FIND_VIEWS_WITH_TEXT).performClick());
            });
            long deadline=SystemClock.elapsedRealtime()+20000;
            while(!phone.equals(auth.getCurrentUser().getPhoneNumber()) && SystemClock.elapsedRealtime()<deadline)SystemClock.sleep(100);
            assertEquals(phone,auth.getCurrentUser().getPhoneNumber());
            assertEquals(uid,auth.getCurrentUser().getUid());
        }finally{
            auth.getFirebaseAuthSettings().setAppVerificationDisabledForTesting(false);
            auth.signOut();
        }
    }

    @Test public void giftWallCountsQuantityAndDeduplicatesPages346(){
        KingMeGiftSummary9983.Gift roses=new KingMeGiftSummary9983.Gift("r","alice","me","Rose",50,1,5);
        java.util.List<KingMeGiftSummary9983.Gift> gifts=java.util.Arrays.asList(roses,roses,
            new KingMeGiftSummary9983.Gift("legacy","alice","me","Rose",10,2),
            new KingMeGiftSummary9983.Gift("out","me","alice","Rose",10,3,8),
            new KingMeGiftSummary9983.Gift("unrelated","bob","eve","Rose",10,4,7));
        assertEquals(Integer.valueOf(6),KingMeGiftSummary9983.receivedWall(gifts,"me").get("Rose"));
        assertTrue(KingMeGiftSummary9983.receivedWall(gifts,"other").isEmpty());
    }

    @Test public void meDestinations346(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                for(String label:new String[]{"Coin Mall","Help & Customer Support","Data Center","Family","Social Media",
                        "Invite Friends","Privilege Pack","Style Center","Share Gift / Gift Center","User Level Center",
                        "VIP Level","Wallet","Web Diamond","CP requests","Recent rooms","Favorite rooms"}){
                    assertNotNull(label,row(root,label));
                }
                String[][] paths={
                    {"Privilege Pack","Room settings","Royal Store","Medal Wall","VIP Progress"},
                    {"Data Center","Profile Center","Transaction History","Favorite rooms"},
                    {"Help & Customer Support","Contact support","My requests","Messages"},
                    {"Social Media","Friends","Following","Followers","Visitors","Invite Friends"},
                    {"Rankings","Game ranking","Chat ranking","Event ranking"},
                    {"Share Gift / Gift Center","Gift Wall","Gift History","Gift Wish"}
                };
                for(String[] path:paths){
                    assertTrue(path[0],row(root,path[0]).performClick());
                    for(int i=1;i<path.length;i++)assertNotNull(path[i],row(root,path[i]));
                    a.onBackPressed();
                    assertNotNull(row(root,"Settings"));
                }
            });
        }
    }

    @Test public void drawerSectionsOpenTheirNestedOptions(){
        String[][] paths={
            {"Data Center","Profile Center","Edit Profile"},
            {"User Level Center","Daily Check-in"},
            {"Social Media","People Search"},
            {"Style Center"},
            {"Events","Gift Events","Gift History"},
            {"Help & Customer Support","Login / OTP"},
            {"Rules and Policies","Community Rules","Safety Center"}
        };
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(activity->{
                View root=activity.findViewById(android.R.id.content);
                for(String[] path:paths){
                    for(int i=0;i<path.length;i++){
                        View item=row(root,path[i]);
                        assertNotNull(path[i],item);
                        assertTrue(path[i],item.isShown());
                        if(i+1<path.length)assertTrue(item.performClick());
                    }
                    for(int i=1;i<path.length;i++)activity.onBackPressed();
                    assertTrue(row(root,"Settings").isShown());
                }
            });
        }
    }

    @Test public void cameraOrientationIsAppliedBeforeCropping() throws Exception {
        android.content.Context context=ApplicationProvider.getApplicationContext();
        java.io.File jpeg=java.io.File.createTempFile("avatar",".jpg",context.getCacheDir());
        try{
            android.graphics.Bitmap landscape=android.graphics.Bitmap.createBitmap(80,40,android.graphics.Bitmap.Config.ARGB_8888);
            try(java.io.FileOutputStream output=new java.io.FileOutputStream(jpeg)){
                assertTrue(landscape.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,output));
            }finally{landscape.recycle();}
            android.media.ExifInterface exif=new android.media.ExifInterface(jpeg.getPath());
            exif.setAttribute(android.media.ExifInterface.TAG_ORIENTATION,"6");
            exif.saveAttributes();
            byte[] bytes=java.nio.file.Files.readAllBytes(jpeg.toPath());
            android.graphics.Bitmap upright=KingProfilePhoto10067.orient(
                android.graphics.BitmapFactory.decodeByteArray(bytes,0,bytes.length),bytes);
            try{
                assertEquals(40,upright.getWidth());
                assertEquals(80,upright.getHeight());
            }finally{upright.recycle();}
        }finally{jpeg.delete();}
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

    @Test public void diamondRateCardAndWalletRoutes220(){
        try(ActivityScenario<KingRecharge974Activity> shop=ActivityScenario.launch(KingRecharge974Activity.class)){
            shop.onActivity(activity->{
                for(String price:new String[]{"₹10","₹59","₹119","₹799","₹1,599","₹3,999","₹7,999","₹14,999","₹34,999"}){
                    ArrayList<View> found=new ArrayList<>();
                    activity.getWindow().getDecorView().findViewsWithText(found,price,View.FIND_VIEWS_WITH_TEXT);
                    boolean exact=false;
                    for(View v:found)if(v instanceof TextView&&price.contentEquals(((TextView)v).getText())&&v.isShown())exact=true;
                    assertTrue("Missing price "+price,exact);
                }
            });
        }
        try(ActivityScenario<KingWalletVisualActivity> wallet=ActivityScenario.launch(KingWalletVisualActivity.class)){
            wallet.onActivity(activity->{
                for(String route:new String[]{"Gift Wall","Transaction History","Gift History","Safety Center","Diamond packs"}){
                    ArrayList<View> rows=new ArrayList<>();
                    activity.getWindow().getDecorView().findViewsWithText(rows,route,View.FIND_VIEWS_WITH_TEXT);
                    boolean clickable=false;
                    for(View label:rows){
                        if(!(label instanceof TextView)||!route.contentEquals(((TextView)label).getText()))continue;
                        View v=label;
                        while(!v.isClickable()&&v.getParent() instanceof View)v=(View)v.getParent();
                        clickable|=v.isClickable();
                    }
                    assertTrue("Unwired wallet row "+route,clickable);
                }
            });
        }
    }

    private static View find(String label,int flags){
        for(View window:WindowInspector.getGlobalWindowViews()){
            ArrayList<View> matches=new ArrayList<>();
            window.findViewsWithText(matches,label,flags);
            for(View match:matches)if(match.isShown())return match;
        }
        throw new AssertionError("Missing visible control: "+label);
    }

    private static void capturePanel(String panel) throws Exception {capturePanel(panel,null);}
    private static void capturePanel(String panel,View decor) throws Exception {
        if(!localProject())return;
        android.app.Instrumentation runner=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
        String label=panel.equals("proposal")?"Velvet ring box · CP only":
            panel.equals("emoji")?"Royal Expressions":"Gift tools";
        android.graphics.Bitmap[] frame={null};
        for(int attempt=0;attempt<25&&frame[0]==null;attempt++){
            SystemClock.sleep(400);
            // Sample the composited emulator screen. Do not draw an active animated
            // WebP into a second software canvas while RenderThread owns its decoder.
            android.graphics.Rect visible=new android.graphics.Rect();
            runner.runOnMainSync(()->{
                View target=decor!=null?decor:find(label,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                if(!target.isShown())return;
                int[] loc=new int[2];
                target.getLocationOnScreen(loc);
                visible.set(loc[0],loc[1],loc[0]+target.getWidth(),loc[1]+target.getHeight());
            });
            if(visible.isEmpty())continue;
            Bitmap display=runner.getUiAutomation().takeScreenshot();
            if(display==null)continue;
            Bitmap shot=display.copy(Bitmap.Config.ARGB_8888,false);
            if(shot!=display)display.recycle();
            if(shot==null)continue;
            if(!visible.intersect(0,0,shot.getWidth(),shot.getHeight())){shot.recycle();continue;}
            // Locked proposal is now a catalogue card, never a playing preview.
            frame[0]=shot;
        }
        assertNotNull(frame[0]);
        try(java.io.FileOutputStream out=runner.getTargetContext().openFileOutput("king-"+panel+".png",0)){
            assertTrue(frame[0].compress(android.graphics.Bitmap.CompressFormat.PNG,100,out));
        }
        frame[0].recycle();
        String file="king-"+panel+".png";
        android.content.ContentResolver resolver=runner.getTargetContext().getContentResolver();
        android.content.ContentValues values=new android.content.ContentValues();
        values.put("_display_name",file);
        values.put("mime_type","image/png");
        android.net.Uri uri=resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
        try(java.io.InputStream in=runner.getTargetContext().openFileInput(file);
            java.io.OutputStream out=resolver.openOutputStream(uri)){
            byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
        }
    }

    @Test(timeout=120000L) public void roomOpensEmojiAndGiftSheetsFromComposer() throws Exception {
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT>=29);
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new android.content.Intent(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext(),PartyActivity.class).putExtra("rehearsal",true))){
            View[] decor={null};
            if(localProject()){
                scenario.onActivity(a->{
                    decor[0]=a.getWindow().getDecorView();
                    try{
                        java.lang.reflect.Method show=PartyActivity.class.getDeclaredMethod("showJoiningRoom964");
                        show.setAccessible(true);show.invoke(a);
                    }catch(Exception error){throw new AssertionError(error);}
                });
                capturePanel("opening",decor[0]);
            }
            scenario.onActivity(a->a.openLocalRoom("Test stage","Host"));
            if(localProject())capturePanel("room",decor[0]);
            scenario.onActivity(a->{
                find("Mic seat 8",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                View seat=find("Mic seat 4",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                if(seat.getContentDescription()!=null&&seat.getContentDescription().toString().contains("empty"))assertTrue(seat.performClick());
                else if(seat.isClickable())seat.performClick();
                assertTrue(find("Emoji and reactions",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            capturePanel("emoji");
            scenario.onActivity(a->{
                find("Preview Angel",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(find("Royal Puppies",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
                // The picker now sends stable [live:id] tokens rather than legacy
                // Unicode Adoration and [king:lion:*] stickers. Verify the actual
                // replacement controls and send a new reaction, not a legacy alias.
                find("Preview Honey Wink",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                find("Preview Corgi Crush",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(find("Royal Friends",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
                View lion=find("Preview Rose Kitten",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                while(!lion.isClickable() && lion.getParent() instanceof View) lion=(View)lion.getParent();
                assertTrue("New royal reaction must be clickable",lion.isClickable());
                assertTrue(lion.performClick());
                View effect=find("Seat reaction Rose Kitten",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue("New reaction must render on seat",effect instanceof LiveEmojiView);
                assertTrue("Reaction must not cover room",effect.getLayoutParams().width>0&&effect.getLayoutParams().width<=Math.round(62*a.getResources().getDisplayMetrics().density));
                assertEquals(effect.getLayoutParams().width,effect.getLayoutParams().height);
            });
            scenario.onActivity(a->{
                assertTrue(find("Emoji and reactions",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            scenario.onActivity(a->assertTrue(find("Gifts",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick()));
            capturePanel("gifts");
            scenario.onActivity(a->{
                java.util.Set<String> gifts=new java.util.HashSet<>();
                for(int i=0;i<PartyActivity.giftNames.length;i++){
                    if(PartyActivity.retiredGift234(i))continue;
                    if("VIP Night".equals(PartyActivity.giftCategories[i]))continue;
                    String name=PartyActivity.giftNames[i];
                    assertTrue(gifts.add(name));
                    assertNotNull(KingGiftPicture.find(a.getResources(),name));
                }
                assertEquals(152,gifts.size());
                for(String retired:new String[]{"Royal Bomb","Slipper Surprise","Teddy Kiss"})assertFalse(gifts.contains(retired));
                assertTrue(gifts.contains("Egg Splash")&&gifts.contains("Royal Proposal"));
                find("Gift tools",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                View play=find("Send selected gift",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                android.graphics.Rect visible=new android.graphics.Rect();
                assertTrue("Send Gift must be on screen",play.getGlobalVisibleRect(visible));
                assertTrue("Send Gift must not be clipped",visible.height()>=play.getHeight()-1);
                find("Gift tab All",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(find("Gift tab Classic",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
                assertTrue(find("Gift tab Proposal",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
                find("Velvet ring box · CP only",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(PartyActivity.proposal236(166));assertTrue(PartyActivity.proposal236(2));
                assertFalse(PartyActivity.proposal236(164));
            });
            android.os.SystemClock.sleep(1050);
            capturePanel("proposal");
        }
    }

    @Test public void allLiveReactionIdsRoundTripWithoutChangingLegacyIds(){
        assertEquals(454,LiveEmojiView.LABELS.length);
        assertEquals(454,KingEmojiAccess993.CATALOG_SIZE);
        java.util.Set<String> tokens=new java.util.HashSet<>();
        for(int id=0;id<454;id++){
            String token=LiveEmojiView.token(id);
            assertEquals("[live:"+id+"]",token);
            assertTrue("Duplicate reaction token "+id,tokens.add(token));
            assertEquals(id,LiveEmojiView.parse(token));
            assertFalse(LiveEmojiView.LABELS[id].trim().isEmpty());
        }
        assertEquals("Smile",LiveEmojiView.LABELS[0]);
        assertEquals("Cry Flood",LiveEmojiView.LABELS[58]);
        assertEquals(256,LiveEmojiView.parse("[live:256]"));
        assertEquals(-1,LiveEmojiView.parse("[live:454]"));
        assertEquals(-1,LiveEmojiView.parse("[live:00]"));
    }

    @Test public void allCuratedPartyGifsDecodeAndAnimate() throws Exception {
        android.app.Instrumentation runner=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
        runner.runOnMainSync(()->{
            java.util.Set<Integer> ids=new java.util.HashSet<>();
            for(int group=0;group<KingPartyGifCatalog158.GROUPS.length;group++){
                int[] pack=KingPartyGifCatalog158.ids(group);
                assertEquals(group==0?16:group==KingPartyGifCatalog158.GROUPS.length-1?2:5,pack.length);
                for(int id:pack){
                    assertTrue(ids.add(id));
                    assertTrue(KingEmojiAccess993.canSend(id,1,0));
                    KingGifArt gif=KingGifArt.emoji(runner.getTargetContext(),id);
                    assertNotNull("Missing or undecodable GIF "+id,gif);
                    Bitmap bitmap=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
                    try{
                        Canvas canvas=new Canvas(bitmap);int[] pixels=new int[96*96];
                        assertTrue(gif.draw(canvas,48,48,96,0,1));
                        bitmap.getPixels(pixels,0,96,0,0,96,96);
                        int first=java.util.Arrays.hashCode(pixels),visible=0;
                        for(int pixel:pixels)if(android.graphics.Color.alpha(pixel)>0)visible++;
                        assertTrue("Blank GIF "+id,visible>20);
                        boolean moves=false;
                        for(int time=130;time<=1300;time+=130){
                            bitmap.eraseColor(android.graphics.Color.TRANSPARENT);
                            assertTrue(gif.draw(canvas,48,48,96,time,1));
                            bitmap.getPixels(pixels,0,96,0,0,96,96);
                            if(first!=java.util.Arrays.hashCode(pixels)){moves=true;break;}
                        }
                        assertTrue("Static GIF "+id,moves);
                    }finally{bitmap.recycle();}
                }
            }
            assertEquals(43,ids.size());assertTrue(ids.contains(40));
            assertFalse(KingPartyGifCatalog158.contains(311));
            assertFalse(KingPartyGifCatalog158.contains(274));
            assertTrue(ids.contains(200));assertTrue(ids.contains(201));assertFalse(ids.contains(0));
        });
    }

    @Test public void approvedRoyalPosesAnimateInPickerChatAndSeat() {
        android.content.Context context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        Bitmap frame=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
        try{
            Canvas canvas=new Canvas(frame);
            for(int group=0;group<KingPartyGifCatalog158.GROUPS.length;group++){
                for(int id:KingPartyGifCatalog158.ids(group)){
                    for(long duration:new long[]{0L,4200L}){
                        LiveEmojiView view=new LiveEmojiView(context,id,duration);
                        view.layout(0,0,96,96);
                        java.util.Set<Integer> poses=new java.util.HashSet<>();
                        int[] pixels=new int[96*96];
                        for(int step=0;step<=9;step++){
                            frame.eraseColor(android.graphics.Color.TRANSPARENT);
                            view.drawFrame(canvas,step*.15f+.04f);
                            frame.getPixels(pixels,0,96,0,0,96,96);
                            int hash=java.util.Arrays.hashCode(pixels);
                            if(step<9)poses.add(hash);
                        }
                        assertTrue("Animated Royal view "+id,poses.size()>=5);
                    }
                    KingGifArt art=KingGifArt.emoji(context,id);
                    assertNotNull("Missing GIF "+id,art);
                    java.util.Set<Integer> poses=new java.util.HashSet<>();
                    int[] pixels=new int[96*96];
                    int first=0;
                    for(int i=0;i<=9;i++){
                        frame.eraseColor(android.graphics.Color.TRANSPARENT);
                        assertTrue("Invisible frame "+id,art.draw(canvas,48,48,90,i*150L+40,1f));
                        frame.getPixels(pixels,0,96,0,0,96,96);
                        int hash=java.util.Arrays.hashCode(pixels);
                        if(i==0)first=hash;
                        if(i==9)assertEquals("Loop failed "+id,first,hash);
                        else poses.add(hash);
                    }
                    assertTrue("Expected distinct Royal poses "+id,poses.size()>=5);
                }
            }
        }finally{frame.recycle();}
    }

    @Test public void renderCuratedEmojiPreviewSheets() throws Exception {
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT>=29);
        android.app.Instrumentation runner=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
        java.util.Set<Integer> artworkSignatures=new java.util.HashSet<>();
        java.util.List<Integer> catalogIds=new java.util.ArrayList<>();
        for(int group=0;group<KingPartyGifCatalog158.GROUPS.length;group++)for(int id:KingPartyGifCatalog158.ids(group))catalogIds.add(id);
        assertEquals(KingPartyGifCatalog158.COUNT,catalogIds.size());
        android.graphics.Paint label=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        label.setTextAlign(android.graphics.Paint.Align.CENTER);label.setTextSize(13);
        for(int sheet=0;sheet<(catalogIds.size()+49)/50;sheet++){
            final int start=sheet*50;
            Bitmap grid=Bitmap.createBitmap(900,1220,Bitmap.Config.ARGB_8888);
            try{
                Canvas board=new Canvas(grid);board.drawColor(0xff241a35);
                runner.runOnMainSync(()->{
                    int[] pixels=new int[96*96];
                    for(int n=0;n<Math.min(50,catalogIds.size()-start);n++){
                        int id=catalogIds.get(start+n),x=(n%5)*180,y=(n/5)*122;
                        LiveEmojiView view=new LiveEmojiView(runner.getTargetContext(),id,-1);
                        view.layout(0,0,96,96);
                        Bitmap frame=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
                        try{
                            view.drawFrame(new Canvas(frame),.32f);
                            frame.getPixels(pixels,0,96,0,0,96,96);
                            int first=java.util.Arrays.hashCode(pixels),visible=0;
                            for(int pixel:pixels)if(android.graphics.Color.alpha(pixel)>0)visible++;
                            assertTrue("Blank emoji "+id,visible>20);
                            board.drawBitmap(frame,x+42,y+2,null);
                            assertTrue("Duplicate reaction portrait "+id,artworkSignatures.add(first));
                            label.setColor(android.graphics.Color.WHITE);
                            board.drawText(id+" "+LiveEmojiView.LABELS[id],x+90,y+115,label);
                        }finally{frame.recycle();}
                    }
                });
                android.content.ContentResolver resolver=runner.getTargetContext().getContentResolver();
                android.content.ContentValues values=new android.content.ContentValues();
                values.put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME,"king-emoji-catalog-"+(sheet+1)+".png");
                values.put(android.provider.MediaStore.MediaColumns.MIME_TYPE,"image/png");
                values.put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH,android.os.Environment.DIRECTORY_DOWNLOADS);
                android.net.Uri uri=resolver.insert(android.provider.MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
                assertNotNull(uri);
                try(java.io.OutputStream out=resolver.openOutputStream(uri)){
                    assertNotNull(out);assertTrue(grid.compress(Bitmap.CompressFormat.PNG,100,out));
                }
            }finally{grid.recycle();}
        }
        assertEquals(KingPartyGifCatalog158.COUNT,artworkSignatures.size());
    }

    @Test public void allCityPatternsRenderDistinctMovingLayersAndCycle(){
        java.util.Set<Integer> signatures=new java.util.HashSet<>();
        KingCityPatterns layers=new KingCityPatterns();
        int[] pixels=new int[180*320];
        for(int i=0;i<KingCityPatterns.ALL.length;i++){
            KingCityPatterns.Pattern pattern=KingCityPatterns.ALL[i];
            assertSame(pattern,KingCityPatterns.selected(pattern.theme()));
            assertSame(pattern,KingCityPatterns.at(i*KingCityPatterns.PERIOD_MS));
            Bitmap frame=Bitmap.createBitmap(180,320,Bitmap.Config.ARGB_8888);
            try{
                Canvas c=new Canvas(frame);
                layers.draw(c,180,320,1f,pattern,1f);
                frame.getPixels(pixels,0,180,0,0,180,320);
                int first=java.util.Arrays.hashCode(pixels);
                assertTrue(pattern.label,signatures.add(first));
                frame.eraseColor(android.graphics.Color.TRANSPARENT);
                layers.draw(c,180,320,3f,pattern,1f);
                frame.getPixels(pixels,0,180,0,0,180,320);
                assertNotEquals(pattern.label,first,java.util.Arrays.hashCode(pixels));
            }finally{frame.recycle();}
        }
        assertEquals(18,signatures.size());
        assertSame(KingCityPatterns.ALL[0],KingCityPatterns.at(18*KingCityPatterns.PERIOD_MS));
    }

    @Test(timeout=60000L) public void soloPreviewPlaysAndClosesWithoutLeavingParty() throws Exception {
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new android.content.Intent(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext(),PartyActivity.class).putExtra("rehearsal",true))){
            scenario.onActivity(a->a.openLocalRoom("Solo rehearsal","Host"));
            scenario.onActivity(a->{
                assertTrue(find("Invite to join the channel",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(find("Room channel",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(find("Templates, events and games",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(find("Play Center",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            scenario.onActivity(a->{
                assertTrue(find("Music",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(find("Room seat",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(find("Send a gift",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            scenario.onActivity(a->{
                View send=find("Send selected gift",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(send.isShown());
                assertEquals("Send Gift",((TextView)send).getText().toString());
                assertTrue(find("Preview",View.FIND_VIEWS_WITH_TEXT).performClick());
                View film=find("Gift animation preview: Egg Splash",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                assertTrue(film instanceof GiftBurstView);
                assertFalse(KingGiftSound993.enabled(a));
                assertTrue(find("Close",View.FIND_VIEWS_WITH_TEXT).performClick());
                find("Send selected gift",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
            });
        }
    }

    @Test public void eachProposalHasItsOwnMovingGif(){
        android.content.Context ctx=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.util.Set<Integer> unique=new java.util.HashSet<>();
        Bitmap frame=Bitmap.createBitmap(144,144,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(frame);int[] pixels=new int[144*144];
        for(int id=88;id<=103;id++){
            assertEquals("Proposal",PartyActivity.giftCategories[id]);
            KingGifArt art=KingGifArt.gift(ctx,id);assertNotNull(art);
            java.util.Set<Integer> times=new java.util.HashSet<>();
            for(int t:new int[]{0,350,710,990}){
                frame.eraseColor(0);assertTrue(art.draw(c,72,72,140,t,1f));
                frame.getPixels(pixels,0,144,0,0,144,144);
                int signature=java.util.Arrays.hashCode(pixels);
                if(t==0)assertTrue("Repeated proposal GIF "+id,unique.add(signature));
                times.add(signature);
            }
            assertTrue("Still proposal "+id,times.size()>1);
        }
        frame.recycle();
    }
    @Test public void starterSetAndDistinctGiftAudio235(){
        LevelSystem.Snapshot first=new LevelSystem.Snapshot(1,0,0,0);
        assertTrue(KingCosmetics.unlockedFrame("Minimal Frame",first));
        assertTrue(KingCosmetics.unlockedEffect("Welcome Sparkle",first));
        assertTrue(KingCosmetics.unlockedBubble("Classic Purple",first));
        java.util.HashSet<Integer> audio=new java.util.HashSet<>();
        for(int i=0;i<PartyActivity.giftNames.length;i++){
            if(PartyActivity.retiredGift234(i)||"VIP Night".equals(PartyActivity.giftCategories[i]))continue;
            String gift=PartyActivity.giftNames[i];
            assertTrue(gift,audio.add(java.util.Arrays.hashCode(KingFoley227.render(gift))));
        }
        assertEquals(152,audio.size());
    }
    @Test public void allAnimatedGiftAssetsDecodeAndChangeFrames(){
        android.content.Context ctx=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
        Bitmap frame=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888);
        int[] pixels=new int[96*96];
        try{
            Canvas canvas=new Canvas(frame);
            for(int id=0;id<PartyActivity.giftNames.length;id++){
                KingGifArt art=KingGifArt.gift(ctx,id);
                assertNotNull("Missing animated gift "+id,art);
                java.util.Set<Integer> signatures=new java.util.HashSet<>();
                for(long time:new long[]{0,160,320,640,960,1440,2080}){
                    frame.eraseColor(android.graphics.Color.TRANSPARENT);
                    if(art.draw(canvas,48,48,90,time,1f)){
                        frame.getPixels(pixels,0,96,0,0,96,96);
                        signatures.add(java.util.Arrays.hashCode(pixels));
                    }
                }
                assertTrue("Gift animation has fewer than two visible frames: "+id,signatures.size()>=2);
            }
        }finally{frame.recycle();}
    }

    @Test public void royalAndClassicStillPreviewsAreDifferent(){
        android.app.Instrumentation runner=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
        Bitmap classic=Bitmap.createBitmap(180,320,Bitmap.Config.ARGB_8888);
        Bitmap royal=Bitmap.createBitmap(180,320,Bitmap.Config.ARGB_8888);
        try{
            runner.runOnMainSync(()->{
                KingRoomStageView a=new KingRoomStageView(runner.getTargetContext(),"Classic");
                KingRoomStageView b=new KingRoomStageView(runner.getTargetContext(),"Royal");
                a.setRoyalStage(true);b.setRoyalStage(true);a.setStillPreview();b.setStillPreview();
                a.layout(0,0,180,320);b.layout(0,0,180,320);
                a.draw(new Canvas(classic));b.draw(new Canvas(royal));
            });
            assertFalse("Royal must have a distinct stage",classic.sameAs(royal));
        }finally{classic.recycle();royal.recycle();}
    }

    @Test public void eachPartyAtmosphereMovesBetweenFrames(){
        String[] themes = {"Classic","Midnight Auto","KTV","PK","Love","Game","Royal","Neon",
                "Galaxy","Festival","Ice","Diamond","Sakura","Ocean","Sunset","Aurora"};
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new android.content.Intent(androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext(),PartyActivity.class).putExtra("rehearsal",true))){
            for(String theme : themes){
                KingRoomStageView[] stage = new KingRoomStageView[1];
                Bitmap first = Bitmap.createBitmap(160, 320, Bitmap.Config.ARGB_8888);
                Bitmap second = Bitmap.createBitmap(160, 320, Bitmap.Config.ARGB_8888);
                try{
                    scenario.onActivity(activity -> {
                        stage[0] = new KingRoomStageView(activity, theme);
                        stage[0].setRoyalStage(true);
                        stage[0].layout(0, 0, 160, 320);
                        stage[0].draw(new Canvas(first));
                    });
                    SystemClock.sleep(500);
                    scenario.onActivity(activity -> stage[0].draw(new Canvas(second)));
                    assertFalse(theme, first.sameAs(second));
                }finally{
                    first.recycle();
                    second.recycle();
                }
            }
        }
    }

    @Test public void directMessage265TwoAccounts() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        auth.signOut();
        String address="chat"+java.util.UUID.randomUUID()+"@example.test";
        String pass=java.util.UUID.randomUUID().toString();
        try{
            String receiver=Tasks.await(auth.createUserWithEmailAndPassword(address,pass),30,TimeUnit.SECONDS).getUser().getUid();
            auth.signOut();
            String senderAddress="sender"+address;
            String sender=Tasks.await(auth.createUserWithEmailAndPassword(senderAddress,pass),30,TimeUnit.SECONDS).getUser().getUid();
            String id=sender.compareTo(receiver)<0?sender+"_"+receiver:receiver+"_"+sender;
            DocumentReference thread=FirebaseFirestore.getInstance().collection("direct_threads").document(id);
            Intent intent=new Intent(ApplicationProvider.getApplicationContext(),ChatActivity.class)
                .putExtra("peerUid",receiver).putExtra("peerName","Test Receiver");
            String body="Hello KING 265 👋";
            try(ActivityScenario<ChatActivity> chat=ActivityScenario.launch(intent)){
                chat.onActivity(a->{
                    EditText input=(EditText)match(a,"Write message",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                    input.setText(body);
                    match(a,"Send message",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick();
                    input.setText("next draft");
                });
                until(chat,"Message acknowledgement missing",a->match(a,body,View.FIND_VIEWS_WITH_TEXT)!=null
                    &&match(a,"Realtime chat",View.FIND_VIEWS_WITH_TEXT)!=null);
                until(chat,"Compact message layout not measured",a->{
                    View message=match(a,body,View.FIND_VIEWS_WITH_TEXT);
                    return message!=null&&message.getWidth()>0;
                });
                chat.onActivity(a->{
                    View message=match(a,body,View.FIND_VIEWS_WITH_TEXT);
                    View bubble=(View)message.getParent();
                    assertTrue("Bubble must be narrower than the conversation",bubble.getWidth()<a.getResources().getDisplayMetrics().widthPixels*.73f);
                    View avatar=match(a,"Chat profile photo",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                    assertTrue("Missing chat photo",avatar instanceof android.widget.ImageView);
                    assertTrue("Photo must be cropped independently of the frame",avatar.getClipToOutline());
                    assertEquals(android.widget.ImageView.ScaleType.CENTER_CROP,((android.widget.ImageView)avatar).getScaleType());
                    assertEquals(avatar.getWidth(),avatar.getHeight());
                    assertNotNull(match(a,"Send Gift",View.FIND_VIEWS_WITH_TEXT));
                    assertFalse(KingGiftSound993.enabled(a));
                });
                Tasks.await(FirebaseFirestore.getInstance().waitForPendingWrites(),30,TimeUnit.SECONDS);
                assertEquals(body,Tasks.await(thread.get(Source.SERVER),30,TimeUnit.SECONDS).getString("lastMessage"));
                chat.onActivity(a->assertEquals("next draft",((EditText)match(a,"Write message",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION)).getText().toString()));
            }
            auth.signOut();
            Tasks.await(auth.signInWithEmailAndPassword(address,pass),30,TimeUnit.SECONDS);
            try(ActivityScenario<InboxActivity> inbox=ActivityScenario.launch(InboxActivity.class)){
                until(inbox,"Missing unread message",a->match(a,"Unread (1)",View.FIND_VIEWS_WITH_TEXT)!=null
                    &&match(a,body,View.FIND_VIEWS_WITH_TEXT)!=null);
                inbox.onActivity(a->match(a,"Unread (1)",View.FIND_VIEWS_WITH_TEXT).performClick());
            }
            intent.putExtra("peerUid",sender).putExtra("peerName","Test Sender");
            try(ActivityScenario<ChatActivity> chat=ActivityScenario.launch(intent)){
                until(chat,"Missing delivered text",a->match(a,body,View.FIND_VIEWS_WITH_TEXT)!=null
                    &&match(a,"Realtime chat",View.FIND_VIEWS_WITH_TEXT)!=null);
                Tasks.await(FirebaseFirestore.getInstance().waitForPendingWrites(),30,TimeUnit.SECONDS);
                assertNotNull(Tasks.await(thread.get(Source.SERVER),30,TimeUnit.SECONDS).get("readAt."+receiver));
            }
            try(ActivityScenario<InboxActivity> inbox=ActivityScenario.launch(InboxActivity.class)){
                until(inbox,"Unread did not clear",a->match(a,"Unread (0)",View.FIND_VIEWS_WITH_TEXT)!=null
                    &&match(a,body,View.FIND_VIEWS_WITH_TEXT)!=null);
            }
            String[] urls=new String[2];
            try(ActivityScenario<ChatActivity> chat=ActivityScenario.launch(intent)){
                until(chat,"Receiver connection",a->match(a,"Realtime chat",View.FIND_VIEWS_WITH_TEXT)!=null);
                java.io.File dir=ApplicationProvider.getApplicationContext().getCacheDir();
                java.io.File photo=new java.io.File(dir,"sample.png"), voice=new java.io.File(dir,"sample.m4a");
                try(java.io.FileOutputStream out=new java.io.FileOutputStream(photo)){
                    Bitmap sample=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888);
                    sample.eraseColor(android.graphics.Color.BLUE);sample.compress(Bitmap.CompressFormat.PNG,100,out);
                }
                try(java.io.FileOutputStream out=new java.io.FileOutputStream(voice)){
                    out.write(android.util.Base64.decode("AAAAHGZ0eXBNNEEgAAACAE00QSBpc29taXNvMgAAAAhmcmVlAAALnm1kYXTeAgBMYXZjNjEuMTkuMTAxAAJgnlHSOjsOiXnr1Ouc+rvJIkuLPKT/5sNu4H4L1XsXfaK0wV4/x6Xg6v/br/Bvq31b6toYGNgwMDIkSI2bNm0VChKbNmzaJEillxNm5UUssuONAg/DSqH7VLovtUyh9m9B8u9JloPxMvA4ATiQ2sjdVFOLKcWS4c/z7a4bPH/1r9+uNca/+nj+fPGuNf+nv/PnjXWg3+to6PZGIXQJlhCz9TrN5TG3OAznAYGdwmYGBncJCQYGdwkJhNhLv8IVYbqfOXK9KVvShN7M3KElSWYNKEhJK8DShISxy8Q1FFFBqKKKOAFA7wsaZ3zv9n7+3m504arV1dw4JJIEuu503Zsxnfchk+AM/uBkzAZ/eEZMwGf3A4fAGf3AyZgOAQQvCeKdMyvz//Z/j/1/97vVzVTPb7fD3/HLvolDXRQjAiooooooooYZdBrRsPXmJTH5rlM23/jt1OABBC8KIn0zK+f/79//r+uprWse287+M59uXgK0PlPOc6innnnnnPOoTnOqKGpelx586fleAc8WRimcAQgvCgKNMZ9v/7n5/9f/e7vUluvXf1nr77d1XksfL5RLOY0UUUUUUUVUSCREVqr1iU01UqmKUO2Y4AECLwmCzTMfb/++/9f/LV3prOp338c55PCpQEvPOpbM9pe0sS8mzzbu1cplzCOcs2EYod9P3ll4AQgvEaLdCIdCISvn/+r3/6/+93q4XjOp8/eqp3brgBISEx2qUEhISEhISEhMz1RZenCKy5KybkuEYa47qSWa70DSKhUDgAD+LwoCjTMz9P/6nf/r/6zWpd8Odfn8d7808qEC+mhByL9dHR0UUGCum+z9TLjS1kSX0J2VOqU18CXAAQgvEYLNMV8//8n/z/3uatdWv39r+fvt25rmaAMDA0FjawYkSJEgbPe92mikIOc5QKMRVMELrnABBC8KAo0ys/P/9v9P/X/3u9auRW84maO/LpBxiiXIY0UUUUUQQIlERIqKXFS9mwokd8FJcAEELwnCrTMr5//v3//583q9S6knv7T18U8KvdwfR55KWXPPPPPJeeeS7aUj1z19IkgmuJStPrU4AQYvCaK9Mqvz//a/b/1/95q+Jak76VrHdV4g+lFCHSKiiiiiiihuLDayZGWYkFnnOi3R3JcBAC8Jor0zdfP/9+f+v/e7vo4rMz2evMeNTc0J553zwlPPPPP1TzqvRei+9WlylvbC/kYwR5950nwBBi8R4p0yq+3/9Px/6/+81q5ZV+PN+vMd1SkAMDA2Fi1gxs2DGzYMbBpVA2NaVorKJQe2yZRRXpN+fAD8LxFi3TMr9v/6vf/z/73q71UvL+fh35p5ZMaFosDhtWsDAwMDo5qyxwlVKsatMoDHVjxPYRUbL7EuAQgvEgKNMp7//36/+f/K9TWiHPU9/jbuqJQCQkJjtYUEhISEiQkqEpSqzjSW6+BtuSnLZb+S5JSaMUuAAQAvCxpm6/T/+79v/X/1mr6u6Zfv9Zz8U79zGhrooQciooooooooWvqoXXQZIX5GAWpAUgRAEb20aWoxZwEILwninTKfP//Kf/n/i9Xxd0PXxf2/HLuSkHynnOdRp5555555z8yCfpf3KXQKXvfVrTKQvgPicAEELwoifTMr8//2f4/9f/e71ritbjx8Zz0d27yWPlFEtBjRRRRRcYovl8osswIpqqXMUap4mwc0L76u/AEELwsaZlfP//Kf/f/m5rU0uZ6+K9/wd9TFjneeSlszzzzzHmMYwJY8xoJ+kjYCQ0BiFAJNYUn2N5enAQgvCeKdCIdIp9v/6Xv/8/+8u71d5rfj6njjHbuiD6fT6ISRfTXr10Ua4G4KN2u0cq1ssD+XVG+JqIpTUmkDhwD6Lwli3RiHROX7f/1t/+v/vq7u5VzOfbfr749JXeWJ5/V85F+v1+v1Hc3r0I/17p0uUZCSYxdzmoFRwAEILxICjQiHSKe///Lf/z/7XqcSXUnv8ZnXLsyslgGBgaCxawYGBgYGBrxJFXN5kgahetYXib/j5yj1Gc7KAGTgAPwvCxoxDonNfp//Y9//f/5mtau6rVfP434++PTNbqDjFEtJjRRRRRRRRBFxRAvrCEJIBKFBVgUAJ+iOmb3W6MqTgAEGLwsaEQ6QfP//Kf/b/a9XqJUm+HftTv3MsPp9PolNxPPc/P9PP6c7vOxjHoIFm56+tgStK0nFQGDMOtnjordlE2aeAQIvJOSBToxDomV+f/jn+f+t6vVy6lc+29+1O/HNWMsZiYS0P4GzYoooooooo1tm+kCPASwjLaM5PAMv7RvbBXKPKk4BAi8UxIFWhEOkU+f/72f/P+lur1SVr39nftjxqZIMZurpT9PeKeeeeeeeeedW9QpDTeBRe790zPWnNP0JJlsfAQgvEeKdCIdCIdEuvz//e+f/X/3u9ai2TfWZ1Ts3WVADAwNhYtZs2DAxuUGlNxMym4Q5wXpoNWOi8q+wSoS1UnIMYqOAAP4vCJQkOK9CIdIV+f/w9/+//M1eqsVXWePrbzqVAee73Xf49aP9YGBgYGRui7Rc62cmuSEsKEs+Q8q5S1NbX+SSZ8/VwAEILxCQJFCjQiHQiHRD3//tb/0/9rvWrq5l+vjN+23ZtW7ASEhMa7HMMoJCQkJCQkJCUpXLAqlacPXbZAtfanrajDJuZZgOAsOAAPwvCxoxDojP0//p+P/X/1mtLlXV89V6+selXtQo6aHzkX6/X6/XRRRQqhcAoZzjD7njAOtpi+kMASvFpmPgeQVNfAEELxByQo6EQ6Qd//3H/f+b01q2RnDnzt3brJYBgYGalenfl+fNfL5fLm2fL5fL5Rcz/F+ec+USNkH6JynkFAQo2OWN4IFIDJwBAi8LGhEOhEOiZX5//s/x/6/+eprWokn5/XPf6p4cmQfKKJchjRRRRRRRRKiiiynq74e5mogMSWIvAKAOPRCvRUqEBcZSPAEALxTFLQiHSKfP/9jP/3edX5supfPTnrHjuc3YzjOKtb8OJt55557ne83vMJ8+d5tK/PxjMbd+1y+feOIY8xP02+caxQNPAQYvEJYyjoxDolV9v+nf/P83euFr3O/Z6+sdxzlgJCZsRZt3wuvwUUUUUbtdGvd9KBz3pAeS2AY25RrwwBJrGzJggCChHgD+LxGCzQiHSOb9f/1n/z/nU11UlW+frN+aeXLNUCV6933s/u+oMDBl68WGXv+7Rz8t4ErQN+i69b+otR20T5RvAK8BBi8R5J0Ih0inv//V7/9f/e5q7i8m+nj2O7tuWAYGBoLFrBgYGBgYGNg0oNESBss/HKEZYwFEvj7EGgJ356/9bwmhoGPgAPwvHMhhdpDP0//tv8f+93ekXTftzz7U5eWXQThnhmxcf9qVgYGBgcoGxmnB4FfrClKy+yOv73Tq0krUvP64b2jXfbmiJ8ABCC8YqLFGjEOiJ7//2PX/r/5XdzUky/n6vvinZu+8sM7OzhAcmFBISEhISEiQm2paVKhOXSctE4Bwn5rPAKUd/tFYWHAA/i8LGhEOhEOic1+n/9z8/+v/vd640riuefx34++PPuAfSihByKiiihdFFAWYw8+iiAA8YHSYxhaGAYPU3A+5iwWFRwEALxByMpaEQ6RVfP/9j6/8/q+JwSVfPFb6x45OZYBgYcpzvodxzzzzzz83NPPNsqff3g8/c2AWRYY0OgAYf0mZFIEA9nABOk8QsER+hEOiESb6/6c/9+nj6rTitLkSOK7cAHh4efsvu3dX7e7x55+kAABhw8PbcAAGHDw9twAAYcPD23AABTxh7uIAFOPbZ/iUOP9CWgtmL8ABLJGmyV0obI8WS4Dl+38+eLc/x/T/X683fU//L/oFh0TdQXDakPpa0wggqJk8XPPF9JxEX0ZevAwMEhPGeBYAiN1ACjFF/VvN9zz6jVD8F9V53nnnnv3yii4BGIG0cAAAA65tb292AAAAbG12aGQAAAAAAAAAAAAAAAAAAAPoAAAD6AABAAABAAAAAAAAAAAAAAAAAQAAAAAAAAAAAAAAAAAAAAEAAAAAAAAAAAAAAAAAAEAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAACAAAC2XRyYWsAAABcdGtoZAAAAAMAAAAAAAAAAAAAAAEAAAAAAAAD6AAAAAAAAAAAAAAAAQEAAAAAAQAAAAAAAAAAAAAAAAAAAAEAAAAAAAAAAAAAAAAAAEAAAAAAAAAAAAAAAAAAACRlZHRzAAAAHGVsc3QAAAAAAAAAAQAAA+gAAAQAAAEAAAAAAlFtZGlhAAAAIG1kaGQAAAAAAAAAAAAAAAAAAKxEAACwRFXEAAAAAAAtaGRscgAAAAAAAAAAc291bgAAAAAAAAAAAAAAAFNvdW5kSGFuZGxlcgAAAAH8bWluZgAAABBzbWhkAAAAAAAAAAAAAAAkZGluZgAAABxkcmVmAAAAAAAAAAEAAAAMdXJsIAAAAAEAAAHAc3RibAAAAGpzdHNkAAAAAAAAAAEAAABabXA0YQAAAAAAAAABAAAAAAAAAAAAAQAQAAAAAKxEAAAAAAA2ZXNkcwAAAAADgICAJQABAASAgIAXQBUAAAAAAF3AAABalQWAgIAFEghW5QAGgICAAQIAAAAgc3R0cwAAAAAAAAACAAAALAAABAAAAAABAAAARAAAABxzdHNjAAAAAAAAAAEAAAABAAAALQAAAAEAAADIc3RzegAAAAAAAAAAAAAALQAAAHwAAAB5AAAAOAAAADsAAAA6AAAAOgAAADgAAABGAAAAOwAAADgAAAA1AAAAOAAAADUAAAA5AAAAOwAAADsAAAA8AAAAPQAAADkAAAA8AAAAOwAAAEAAAAA8AAAAQQAAAEMAAABEAAAARAAAAEAAAABFAAAARgAAAEoAAABDAAAASQAAAEcAAABHAAAARgAAAEMAAABGAAAARwAAAEUAAABEAAAARgAAAFQAAABaAAAABQAAABRzdGNvAAAAAAAAAAEAAAAsAAAAGnNncGQBAAAAcm9sbAAAAAIAAAAB//8AAAAcc2JncAAAAAByb2xsAAAAAQAAAC0AAAABAAAAYXVkdGEAAABZbWV0YQAAAAAAAAAhaGRscgAAAAAAAAAAbWRpcmFwcGwAAAAAAAAAAAAAAAAsaWxzdAAAACSpdG9vAAAAHGRhdGEAAAABAAAAAExhdmY2MS43LjEwMw==",0));
                }
                for(int k=0;k<2;k++){
                    final boolean pic=k==0;
                    chat.onActivity(a->a.sendMedia(android.net.Uri.fromFile(pic?photo:voice),pic?"photo":"voice",pic?"image/png":"audio/mp4"));
                    until(chat,"Media missing",a->match(a,pic?"Tap to view photo":"Tap to play voice",View.FIND_VIEWS_WITH_TEXT)!=null);
                    Tasks.await(FirebaseFirestore.getInstance().waitForPendingWrites(),30,TimeUnit.SECONDS);
                }
                chat.onActivity(a->assertTrue("Free gift was not accepted",a.sendDirectGift620("Rose","🌹",0,2,0)));
                until(chat,"Gift missing",a->match(a,"Rose ×2",View.FIND_VIEWS_WITH_TEXT)!=null);
                Tasks.await(FirebaseFirestore.getInstance().waitForPendingWrites(),30,TimeUnit.SECONDS);
            }
            auth.signOut();
            // Receiver sent fixtures to original sender. Verify with that account.
            Tasks.await(auth.signInWithEmailAndPassword(senderAddress,pass),30,TimeUnit.SECONDS);
            for(com.google.firebase.firestore.DocumentSnapshot m:Tasks.await(thread.collection("messages").get(Source.SERVER),30,TimeUnit.SECONDS)){
                if("photo".equals(m.getString("type")))urls[0]=m.getString("mediaUrl");
                if("voice".equals(m.getString("type")))urls[1]=m.getString("mediaUrl");
            }
            assertNotNull(urls[0]);assertNotNull(urls[1]);
            intent.putExtra("peerUid",receiver);
            try(ActivityScenario<ChatActivity> chat=ActivityScenario.launch(intent)){
                until(chat,"Gift not delivered",a->match(a,"Rose ×2",View.FIND_VIEWS_WITH_TEXT)!=null);
                chat.onActivity(a->a.openMedia(urls[1],"voice"));
                try{
                    until(chat,"Audio playback failed",a->a.voiceStarts302>0);
                }catch(AssertionError failure){
                    String[] stage={""};
                    chat.onActivity(a->stage[0]=a.mediaStage308);
                    throw new AssertionError("Audio playback failed at "+stage[0],failure);
                }
                chat.onActivity(a->a.openMedia(urls[0],"photo"));
                until(chat,"Missing image",a->a.preview266!=null&&a.preview266.getDrawable()!=null);
            }
        } finally {auth.signOut();}
    }

    @Test public void roomToolsKeepTheRequestedActionAndBackStack348(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","privilege_pack");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                for(String label:new String[]{"Room Background","Seat Layout","Friend Broadcast","Use Backpack","Invite to Party"}){
                    assertNotNull(label,row(root,label));
                    assertTrue(row(root,label).performClick());
                    assertNotNull(row(root,"Join by room ID or invite"));
                    a.onBackPressed();
                    assertNotNull(row(root,label));
                }
                row(root,"Room settings").performClick();
                row(root,"Room Management").performClick();
                for(String label:new String[]{"Room name","Category","Theme","Mic seats","Privacy","Announcement","Close room"}){
                    assertTrue(label,row(root,label).performClick());
                    assertNotNull(row(root,"Refresh rooms"));
                    a.onBackPressed();
                }
                a.onBackPressed();
                a.onBackPressed();
                row(root,"Music & KTV").performClick();
                row(root,"Song Request").performClick();
                assertNotNull(row(root,"Refresh rooms"));
            });
            scenario.recreate();
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                assertNotNull(row(root,"Join by room ID or invite"));
                a.onBackPressed();
                assertNotNull(row(root,"Song Request"));
                a.onBackPressed();
                assertNotNull(row(root,"Music & KTV"));
            });
        }
    }

    @Test public void roomTasksStayInThePartyFlow348(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class)
            .putExtra("route","task_center");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                for(String label:new String[]{"Join a Party room","Send a room message"}){
                    row(root,label).performClick();
                    assertNotNull(row(root,"Join by room ID or invite"));
                    a.onBackPressed();
                    assertNotNull(row(root,label));
                }
            });
        }
    }

    private static boolean setting349(Activity a,String key,boolean expected){
        View v=a.findViewById(android.R.id.content).findViewWithTag(key);
        return v instanceof android.widget.Switch && v.isEnabled()
            && ((android.widget.Switch)v).isChecked()==expected;
    }

    // Test data setup must commit under the intended identity before switching users.
    // Use a server transaction rather than enqueueing an offline-capable write.
    private static String freshProfileFixture367(FirebaseAuth auth) throws Exception {
        if(!localProject())throw new IllegalStateException("Use only with emulators");
        com.google.firebase.auth.FirebaseUser account=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser();
        assertNotNull(account);
        assertNotNull(Tasks.await(account.getIdToken(false),30,TimeUnit.SECONDS).getToken());
        return account.getUid();
    }
    private static void createFixtureProfile367(DocumentReference ref,java.util.Map<String,Object> fields) throws Exception {
        if(!localProject())throw new IllegalStateException("Use only with emulators");
        assertEquals(FirebaseAuth.getInstance().getCurrentUser().getUid(),ref.getId());
        HashMap<String,Object> copy=new HashMap<>(fields);
        Tasks.await(FirebaseFirestore.getInstance().runTransaction(tx->{
            tx.set(ref,copy);
            return true;
        }),30,TimeUnit.SECONDS);
        com.google.firebase.firestore.DocumentSnapshot saved=Tasks.await(ref.get(Source.SERVER),30,TimeUnit.SECONDS);
        for(String field:copy.keySet())assertEquals(copy.get(field),saved.get(field));
    }

    @Test public void mePreferencesSurviveReopenAndKeepOtherFields349() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        auth.signOut();
        try{
            String uid=freshProfileFixture367(auth);
            FirebaseFirestore db=FirebaseFirestore.getInstance();
            DocumentReference prefs=db.collection("king_me_preferences").document(uid);
            DocumentReference profile=db.collection("public_profiles").document(uid);
            HashMap<String,Object> base=new HashMap<>();
            base.put("uid",uid);base.put("displayName","Settings test");
            createFixtureProfile367(profile,base);
            for(String page:new String[]{"privacy","notifications"}){
                String[] keys=page.equals("privacy")?KingMePrivacyPolicy9984.PRIVACY:KingMePrivacyPolicy9984.NOTIFY;
                Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingMePrivacy9984Activity.class).putExtra("page",page);
                try(ActivityScenario<KingMePrivacy9984Activity> scenario=ActivityScenario.launch(open)){
                    for(String key:keys){
                        until(scenario,"Missing "+key,a->setting349(a,key,true));
                        scenario.onActivity(a->{
                            android.widget.Switch toggle=a.findViewById(android.R.id.content).findViewWithTag(key);
                            if(key.equals(keys[0]))toggle.setChecked(false);
                            else toggle.performClick();
                            // A Switch toggles through its checked listener even when no separate click listener consumes the event.
                            assertFalse("No state change for "+key,toggle.isChecked());
                            assertFalse("Input should be locked until save completes",toggle.isEnabled());
                        });
                        until(scenario,"Save failed for "+key,a->setting349(a,key,false));
                    }
                    scenario.recreate();
                    until(scenario,"Page did not restore",a->setting349(a,keys[0],false));
                    scenario.onActivity(a->{for(String key:keys)assertTrue(key,setting349(a,key,false));});
                }
            }
            com.google.firebase.firestore.DocumentSnapshot saved=Tasks.await(prefs.get(Source.SERVER),30,TimeUnit.SECONDS);
            for(String key:KingMePrivacyPolicy9984.PRIVACY)assertEquals(key,Boolean.FALSE,saved.getBoolean(key));
            for(String key:KingMePrivacyPolicy9984.NOTIFY)assertEquals(key,Boolean.FALSE,saved.getBoolean(key));
            com.google.firebase.firestore.DocumentSnapshot publicData=Tasks.await(profile.get(Source.SERVER),30,TimeUnit.SECONDS);
            assertEquals("Settings test",publicData.getString("displayName"));
            for(String key:new String[]{"findMe","showOnlineStatus","showEntranceEffects"})assertEquals(key,Boolean.FALSE,publicData.getBoolean(key));
        }finally{auth.signOut();}
    }

    @Test public void meStyleCategoriesAndSettings349(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                assertTrue(row(root,"Settings").performClick());
                assertNull(row(root,"KING Drawable Studio"));
                assertNotNull(row(root,"Blocked accounts"));
                assertNull(row(root,"Style Center"));a.onBackPressed();
                assertTrue(row(root,"Style Center").performClick());
                for(String removed:new String[]{"Profile Card","Badges","Rides","Mic Wave","Gift Banner","Room Frame","Royal Store"})assertNull(row(root,removed));
                for(String label:new String[]{"Avatar Frames","Entrance Effects","Chat Bubbles"}){
                    View item=row(root,label);
                    assertNotNull(label,item);assertTrue(label,item.hasOnClickListeners());
                }
                a.onBackPressed();
                row(root,"Settings").performClick();assertTrue(row(root,"Network & Media").performClick());
                assertTrue(row(root,"Voice diagnostics").performClick());
                assertNotNull(row(root,"Microphone & voice"));
                a.onBackPressed();
                assertTrue(row(root,"Video diagnostics").performClick());
                assertNull(row(root,"Microphone & voice"));
            });
        }
    }

    private static View exact350(Activity a,String label){
        ArrayList<View> matches=new ArrayList<>();
        a.findViewById(android.R.id.content).findViewsWithText(matches,label,View.FIND_VIEWS_WITH_TEXT);
        for(View v:matches)if(v instanceof TextView&&label.contentEquals(((TextView)v).getText())&&v.isClickable())return v;
        return null;
    }

    @Test public void nestedSearchOpensChildAndRestoresFilters350(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                assertEquals(View.GONE,row(root,"Gift History").getVisibility());
                search(root).setQuery("history gift",false);
                View result=row(root,"Gift History");
                assertTrue(result.isShown());
                assertTrue(result.performClick());
                assertNotNull(exact350(a,"All"));
                assertTrue(exact350(a,"Sent").performClick());
                assertTrue(exact350(a,"Sent").isSelected());
                assertTrue(exact350(a,"Received").performClick());
                assertTrue(exact350(a,"Received").isSelected());
            });
            scenario.recreate();
            scenario.onActivity(a->{
                assertTrue(exact350(a,"Received").isSelected());
                a.onBackPressed();
                View root=a.findViewById(android.R.id.content);
                assertEquals("history gift",search(root).getQuery().toString());
                assertTrue(row(root,"Gift History").isShown());
                search(root).setQuery("song requests",false);
                assertTrue(row(root,"Music & KTV").isShown());
                row(root,"Music & KTV").performClick();
                assertTrue(row(root,"Song Request").performClick());
                assertNotNull(row(root,"Join by room ID or invite"));
            });
        }
    }

    @Test public void profileEditorReturnsToOriginalSearch350() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        auth.signOut();
        android.app.Instrumentation runner=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();
        android.app.Instrumentation.ActivityMonitor monitor=runner.addMonitor(KingPartyBrowseActivity.class.getName(),null,false);
        try{
            String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            HashMap<String,Object> data=new HashMap<>();
            data.put("uid",uid);data.put("displayName","Me Navigation");data.put("bio","Before");
            DocumentReference ref=FirebaseFirestore.getInstance().collection("public_profiles").document(uid);
            createFixtureProfile367(ref,data);
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
            try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    search(root).setQuery("edit profile",false);
                    assertTrue(row(root,"Edit Profile").performClick());
                });
                Activity editor=runner.waitForMonitorWithTimeout(monitor,15000);
                assertNotNull(editor);
                boolean[] submitted={false};
                long until350=SystemClock.elapsedRealtime()+25000;
                while(!submitted[0]&&SystemClock.elapsedRealtime()<until350){
                    runner.runOnMainSync(()->{
                        View bio=match(editor,"Bio",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                        if(!(bio instanceof EditText)||!bio.isEnabled()||!"Before".contentEquals(((EditText)bio).getText()))return;
                        ((EditText)bio).setText("Saved from menu");
                        submitted[0]=match(editor,"Save Profile",View.FIND_VIEWS_WITH_TEXT).performClick();
                    });
                    SystemClock.sleep(120);
                }
                assertTrue(submitted[0]);
                until(scenario,"Did not restore the account menu",a->{
                    View root=a.findViewById(android.R.id.content);
                    return a.hasWindowFocus()&&search(root)!=null&&"edit profile".contentEquals(search(root).getQuery());
                });
                assertEquals("Saved from menu",Tasks.await(ref.get(Source.SERVER),30,TimeUnit.SECONDS).getString("bio"));
            }
        }finally{runner.removeMonitor(monitor);auth.signOut();}
    }

    @Test public void frameLightingAndOddLevels351(){
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
            android.content.Context context=ApplicationProvider.getApplicationContext();
            android.widget.LinearLayout sample=new android.widget.LinearLayout(context);
            Bitmap a=Bitmap.createBitmap(700,220,Bitmap.Config.ARGB_8888);
            Bitmap b=Bitmap.createBitmap(700,220,Bitmap.Config.ARGB_8888);
            java.util.HashSet<Integer> signatures=new java.util.HashSet<>();
            for(int n=1;n<=40;n++){
                String prefix=n>30?"SVIP ":"VIP ";
                int tier=n>30?n-30:n;
                String key=prefix+"Bubble "+tier;
                assertEquals(tier%2==1,KingCosmetics.inCurrentCatalog(prefix+"Royal "+tier));
                assertEquals(tier%2==1,KingCosmetics.inCurrentCatalog(prefix+"Arrival "+tier));
                assertEquals(prefix+(tier%2==1?tier:tier-1),KingCosmetics.requirementBubble(key));
                assertTrue(KingWelcomeGif294.applyChatStyle(sample,key));
                KingFrameChat351 art=(KingFrameChat351)sample.getBackground();
                assertEquals(n,art.index);art.setBounds(0,0,700,220);
                a.eraseColor(0);b.eraseColor(0);
                art.drawAt(new Canvas(a),0);art.drawAt(new Canvas(b),790);
                assertFalse(key,a.sameAs(b));
                int hash=1;
                for(int y=0;y<220;y+=3)for(int x=0;x<700;x+=3)hash=31*hash+a.getPixel(x,y);
                assertTrue(key,signatures.add(hash));
            }
            assertEquals(40,signatures.size());
        });
    }
    @Test public void inlineStyleSaveAndRemove351() throws Exception {
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            DocumentReference ref=FirebaseFirestore.getInstance().collection("public_profiles").document(uid);
            createFixtureProfile367(ref,java.util.Collections.singletonMap("uid",uid));
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
            try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    assertTrue(row(root,"Style Center").performClick());
                    assertTrue(row(root,"Entrance Effects").performClick());
                    KingStyleShelf351 shelf=root.findViewWithTag("inline351");
                    assertEquals("Entrances",shelf.category());
                    assertTrue(shelf.findViewWithTag("Bubbles").performClick());
                    assertSame(shelf,root.findViewWithTag("inline351"));
                    android.widget.GridView grid=shelf.findViewWithTag("styles351");
                    assertEquals(40,grid.getCount());
                    assertTrue(grid.performItemClick(null,39,39));
                    assertEquals("SVIP Bubble 10",shelf.selected());
                });
                for(String expected:new String[]{"SVIP Bubble 10","Classic Purple"}){
                    String action=expected.startsWith("SVIP")?"Use this item":"Remove";
                    until(scenario,action,a->{
                        TextView button=a.findViewById(android.R.id.content).findViewWithTag("wear351");
                        return button.isEnabled()&&action.contentEquals(button.getText());
                    });
                    scenario.onActivity(a->assertTrue(a.findViewById(android.R.id.content).findViewWithTag("wear351").performClick()));
                    until(scenario,"Sync style",a->a.findViewById(android.R.id.content).findViewWithTag("wear351").isEnabled());
                    assertEquals(expected,Tasks.await(ref.get(Source.SERVER),30,TimeUnit.SECONDS).getString("displayBubble323"));
                }
            }
        }finally{auth.signOut();}
    }

    @Test public void meGamesOpenNamedScreen352(){
        String[][] games={
            {"rps","Rock Paper Scissors"},{"dice","Dice Duel"},{"guess","Guess the Number"},
            {"coin","Coin Toss"},{"memory","Memory Match"},{"reaction","Reaction Tap"},
            {"highlow","High / Low"},{"wheel","Lucky Wheel"},{"sheep","Sheep Fight"},
            {"werewolf","Werewolf"},{"spy","Spy Game"},{"draw","Draw & Guess"},
            {"bingo","Bingo"},{"zoo","Crazy Zoo"},{"domino","Domino"},{"slot","Lucky Slot"},{"tic_tac_toe","Tic Tac Toe"}};
        for(String[] game:games){
            Intent intent=new Intent(ApplicationProvider.getApplicationContext(),GamePlayActivity.class)
                .putExtra("game",game[0]).putExtra("localMe352",true);
            try(ActivityScenario<GamePlayActivity> scenario=ActivityScenario.launch(intent)){
                scenario.onActivity(a->{
                    assertFalse(game[0],a.isFinishing());
                    assertNotNull(game[0],match(a,game[1],View.FIND_VIEWS_WITH_TEXT));
                    if("dice".equals(game[0]))assertTrue(exact350(a,"🎲 Roll Dice").performClick());
                });
            }
        }
    }

    @Test public void nestedMeActionsAndReturn352(){
        Intent intent=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(intent)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                search(root).setQuery("ktv queue",false);
                assertTrue(row(root,"KTV Queue").isShown());
                row(root,"KTV Queue").performClick();
                assertNotNull(row(root,"Refresh rooms"));
                a.onBackPressed();
                assertEquals("ktv queue",search(root).getQuery().toString());
                search(root).setQuery("",false);
                row(root,"Events").performClick();
                row(root,"Room Activity").performClick();
                row(root,"Room templates").performClick();
                row(root,"Pick Me!").performClick();
                assertNotNull(row(root,"Refresh rooms"));
                for(int i=0;i<4;i++)a.onBackPressed();
                row(root,"Settings").performClick();
                row(root,"Storage").performClick();
                row(root,"Refresh storage").performClick();
            });
            until(scenario,"Storage did not load",a->match(a,"Device space available",View.FIND_VIEWS_WITH_TEXT)!=null);
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                a.onBackPressed();
                row(root,"Language").performClick();
                assertNotNull(row(root,"Keyboard settings"));
                a.onBackPressed();
                a.onBackPressed();row(root,"Style Center").performClick();
                row(root,"Chat Bubbles").performClick();
                assertNotNull(root.findViewWithTag("inline351"));
                a.onBackPressed();
                assertNull(root.findViewWithTag("inline351"));
                assertNotNull(row(root,"Chat Bubbles"));
            });
        }
    }

    @Test public void composeFromMeSurvivesRecreationAndPublishes353() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            String uid=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            FirebaseFirestore db=FirebaseFirestore.getInstance();
            HashMap<String,Object> profile=new HashMap<>();
            profile.put("uid",uid);profile.put("displayName","Test writer");
            createFixtureProfile367(db.collection("public_profiles").document(uid),profile);
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),MainActivity.class).putExtra("openTab",4);
            String text="A saved Moment "+uid;
            try(ActivityScenario<MainActivity> scenario=ActivityScenario.launch(open)){
                scenario.onActivity(a->{
                    assertTrue(exact350(a,"New post").performClick());
                    EditText input=a.findViewById(android.R.id.content).findViewWithTag("caption353");
                    input.setText(text);
                });
                scenario.recreate();
                scenario.onActivity(a->{
                    EditText input=a.findViewById(android.R.id.content).findViewWithTag("caption353");
                    assertEquals(text,input.getText().toString());
                    assertTrue(exact350(a,"Publish post").performClick());
                });
                until(scenario,"Published posts page did not open",a->exact350(a,"Profile photos")!=null);
                com.google.firebase.firestore.QuerySnapshot docs=Tasks.await(db.collection("moments")
                    .whereEqualTo("uid",uid).get(Source.SERVER),30,TimeUnit.SECONDS);
                assertEquals(1,docs.size());
                assertEquals(text,docs.getDocuments().get(0).getString("text"));
                scenario.onActivity(a->{
                    exact350(a,"New post").performClick();
                    exact350(a,"Back").performClick();
                    assertNotNull(exact350(a,"Profile photos"));
                });
            }
        }finally{auth.signOut();}
    }

    @Test public void collectionControlsAndVisitorReturn353() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS);
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),CommunityHubActivity.class).putExtra("tab","Collection");
            try(ActivityScenario<CommunityHubActivity> scenario=ActivityScenario.launch(open)){
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    for(String name:new String[]{"Avatar Frames","Entrance Effects","Chat Bubbles","Style Center"})
                        assertNull(root.findViewWithTag("collection353:"+name));
                    assertNotNull(root.findViewWithTag("collection353:Medal Wall"));
                    assertTrue(root.findViewWithTag("tab353:Visitors").performClick());
                    assertNotNull(match(a,"Profile Visitors",View.FIND_VIEWS_WITH_TEXT));
                });
                scenario.recreate();
                scenario.onActivity(a->{
                    assertNotNull(match(a,"Profile Visitors",View.FIND_VIEWS_WITH_TEXT));
                    a.onBackPressed();
                    assertNotNull(a.findViewById(android.R.id.content).findViewWithTag("collection353:Medal Wall"));
                });
            }
        }finally{auth.signOut();}
    }
    @Test public void peopleActionsAndIssuedId354() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        FirebaseFirestore db=FirebaseFirestore.getInstance();
        try{
            auth.signOut();
            String peer=freshProfileFixture367(auth);
            HashMap<String,Object> data=new HashMap<>();
            data.put("uid",peer);data.put("displayName","Peer");data.put("publicId","483258");
            createFixtureProfile367(db.collection("public_profiles").document(peer),data);
            auth.signOut();
            String own=freshProfileFixture367(auth);
            data.put("uid",own);data.put("displayName","Sender");data.put("publicId","874529");
            DocumentReference profile=db.collection("public_profiles").document(own);
            createFixtureProfile367(profile,data);
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),SocialActivity.class)
                .putExtra("initialSearch283","Find Peer on KING Plus • KING ID: 483258");
            DocumentReference edge=db.collection("follows").document(own+"__"+peer);
            try(ActivityScenario<SocialActivity> scenario=ActivityScenario.launch(open)){
                for(boolean add:new boolean[]{true,false}){
                    until(scenario,"Profile card missing",a->a.findViewById(android.R.id.content).findViewWithTag("person354:"+peer)!=null);
                    scenario.onActivity(a->assertTrue(a.findViewById(android.R.id.content).findViewWithTag("person354:"+peer).performClick()));
                    until(scenario,"Follow action not ready",a->{
                        if(a.person354==null)return false;
                        TextView button=a.person354.findViewById(android.R.id.content).findViewWithTag("follow354");
                        return button!=null&&button.isEnabled()&&(add?"Follow":"Unfollow").contentEquals(button.getText());
                    });
                    scenario.onActivity(a->{
                        View content=a.person354.findViewById(android.R.id.content);
                        for(String title:new String[]{"View profile","Message","Send gift","Invite to CP","Share KING ID","Report"}){
                            java.util.ArrayList<View> rows=new java.util.ArrayList<>();
                            content.findViewsWithText(rows,title,View.FIND_VIEWS_WITH_TEXT);
                            assertTrue(title,!rows.isEmpty()&&rows.get(0).isClickable());
                        }
                        assertTrue(content.findViewWithTag("follow354").performClick());
                    });
                    long deadline=SystemClock.elapsedRealtime()+20000;
                    while(Tasks.await(edge.get(Source.SERVER),15,TimeUnit.SECONDS).exists()!=add&&SystemClock.elapsedRealtime()<deadline)
                        SystemClock.sleep(100);
                    assertEquals(add,Tasks.await(edge.get(Source.SERVER),15,TimeUnit.SECONDS).exists());
                    scenario.recreate();
                }
                assertEquals("874529",Tasks.await(profile.get(Source.SERVER),15,TimeUnit.SECONDS).getString("publicId"));
            }
        }finally{auth.signOut();}
    }
    @Test public void partyToolSearchAndReturn355(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","profile_menu");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                assertTrue(row(root,"Party tools").performClick());
                assertNotNull(row(root,"Invite to Party"));
                assertNotNull(row(root,"Income"));
                search(root).setQuery("room settings",false);
                assertTrue(row(root,"Room settings").isShown());
                assertFalse(row(root,"Private chat").isShown());
                row(root,"Room settings").performClick();
                row(root,"Administrator").performClick();
                row(root,"Banned users").performClick();
                assertNotNull(row(root,"Join by room ID or invite"));
            });
            scenario.recreate();
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                for(int i=0;i<3;i++)a.onBackPressed();
                assertEquals("room settings",search(root).getQuery().toString());
                search(root).setQuery("zzz-no-option",false);
                assertTrue(root.findViewWithTag("empty-options").performClick());
                assertTrue(row(root,"Income").isShown());
                a.onBackPressed();
                search(root).setQuery("room name",false);
                assertTrue(row(root,"Room name").performClick());
                assertNotNull(row(root,"Refresh rooms"));
            });
        }
    }

    @Test public void restoreInlineStyleFilter355(){
        Intent open=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","style_center");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(open)){
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                row(root,"Entrance Effects").performClick();
                KingStyleShelf351 shelf=root.findViewWithTag("inline351");
                shelf.findViewWithTag("Bubbles").performClick();
                shelf.findViewWithTag("filter355:SVIP").performClick();
                android.widget.GridView grid=shelf.findViewWithTag("styles351");
                assertEquals(10,grid.getCount());grid.performItemClick(null,9,9);
            });
            scenario.recreate();
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                KingStyleShelf351 shelf=root.findViewWithTag("inline351");
                assertNotNull(shelf);assertEquals("Bubbles",shelf.category());
                assertTrue(shelf.findViewWithTag("filter355:SVIP").isSelected());
                assertEquals("SVIP Bubble 10",shelf.selected());
                a.onBackPressed();assertNull(root.findViewWithTag("inline351"));
            });
        }
    }
    @Test public void vipNumberCheck356() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            auth.signOut();Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS);
            try(ActivityScenario<KingVipIdentityShopActivity> scenario=ActivityScenario.launch(KingVipIdentityShopActivity.class)){
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    EditText input=root.findViewWithTag("number356");
                    input.setText("000001");assertFalse(root.findViewWithTag("check356").isEnabled());
                    assertTrue(root.findViewWithTag("suggest356:192837").performClick());
                    assertEquals("192837",input.getText().toString());
                    assertTrue(root.findViewWithTag("check356").performClick());
                });
                until(scenario,"Server availability missing",a->{
                    TextView result=a.findViewById(android.R.id.content).findViewWithTag("availability356");
                    return result.getText().toString().startsWith("192837 · ");
                });
                scenario.recreate();
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    EditText input=root.findViewWithTag("number356");
                    assertEquals("192837",input.getText().toString());
                    assertNull(match(a,"Collectible frames",View.FIND_VIEWS_WITH_TEXT));
                });
            }
        }finally{auth.signOut();}
    }
    @Test public void visitorListLoadsServerProfile356() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();FirebaseFirestore db=FirebaseFirestore.getInstance();
        String login="owner"+java.util.UUID.randomUUID()+"@example.com",secret=java.util.UUID.randomUUID().toString();
        try{
            auth.signOut();
            String owner=Tasks.await(auth.createUserWithEmailAndPassword(login,secret),30,TimeUnit.SECONDS).getUser().getUid();
            HashMap<String,Object> profile=new HashMap<>();profile.put("uid",owner);profile.put("displayName","Host");
            createFixtureProfile367(db.collection("public_profiles").document(owner),profile);
            auth.signOut();
            String peer=Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS).getUser().getUid();
            profile.put("uid",peer);profile.put("displayName","Visitor 356");
            createFixtureProfile367(db.collection("public_profiles").document(peer),profile);
            HashMap<String,Object> visit=new HashMap<>();visit.put("uid",peer);visit.put("name","Earlier name");
            visit.put("visitedAt",com.google.firebase.firestore.FieldValue.serverTimestamp());
            DocumentReference visitor=db.collection("public_profiles").document(owner).collection("visitors").document(peer);
            Tasks.await(db.runTransaction(tx->{tx.set(visitor,visit);return true;}),45,TimeUnit.SECONDS);
            auth.signOut();Tasks.await(auth.signInWithEmailAndPassword(login,secret),30,TimeUnit.SECONDS);
            Intent page=new Intent(ApplicationProvider.getApplicationContext(),CommunityHubActivity.class).putExtra("tab","Visitors");
            try(ActivityScenario<CommunityHubActivity> scenario=ActivityScenario.launch(page)){
                until(scenario,"Current visitor name missing",a->match(a,"Visitor 356",View.FIND_VIEWS_WITH_TEXT)!=null);
                scenario.onActivity(a->assertTrue(a.findViewById(android.R.id.content).findViewWithTag("refreshVisits356").performClick()));
                until(scenario,"Refresh failed",a->a.findViewById(android.R.id.content).findViewWithTag("visit356:"+peer)!=null);
                scenario.onActivity(a->assertTrue(a.findViewById(android.R.id.content).findViewWithTag("visit356:"+peer).isClickable()));
            }
        }finally{auth.signOut();}
    }
    @Test public void medalsReturn356(){
        Intent page=new Intent(ApplicationProvider.getApplicationContext(),KingDeepFlowActivity.class).putExtra("route","medal_center");
        try(ActivityScenario<KingDeepFlowActivity> scenario=ActivityScenario.launch(page)){
            scenario.onActivity(a->assertTrue(a.findViewById(android.R.id.content).findViewWithTag("locked356").performClick()));
            scenario.recreate();
            scenario.onActivity(a->{
                View root=a.findViewById(android.R.id.content);
                assertTrue(root.findViewWithTag("locked356").isSelected());
                assertTrue(root.findViewWithTag("earned356").performClick());
                assertTrue(root.findViewWithTag("earned356").isSelected());
                assertTrue(row(root,"Daily Check-in").performClick());
                a.onBackPressed();assertNotNull(root.findViewWithTag("earned356"));
            });
        }
    }

    @Test public void oldAndNewInviteText355(){
        for(String sep:new String[]{" ",": ","："}){
            String message="Join me on KING Plus • KING ID"+sep+"123456\n"+KingSocialShare992.APP_APK_URL;
            assertEquals("123456",KingSocialShare992.extractAccount(message));
        }
        assertEquals("KING ID 1234567",KingSocialShare992.extractAccount("KING ID 1234567"));
    }
    @Test public void shareAndCatalog357(){
        assertEquals("",KingShare357.message("not-an-id"));
        String card=KingShare357.message("012345");
        assertTrue(card.contains(KingSocialShare992.APP_APK_URL));
        assertEquals("012345",KingSocialShare992.extractAccount(card));
        assertFalse(card.contains("Firebase"));
        assertFalse(java.util.Arrays.asList(KingCosmetics.EFFECTS).contains(KingWolf333.KEY));
        assertEquals(KingWelcomeGif294.ENTRY,KingCosmetics.cleanEntry329(KingWolf333.KEY));
        assertEquals(KingWelcomeGif294.ENTRY,KingPublicStyle323.read(null,KingPublicStyle323.ENTRY));
    }
    @Test public void allVisitorTabsAndSearch357() throws Exception{
        Assume.assumeTrue(localProject());
        FirebaseAuth auth=FirebaseAuth.getInstance();
        try{
            Tasks.await(auth.signInAnonymously(),30,TimeUnit.SECONDS);
            Intent open=new Intent(ApplicationProvider.getApplicationContext(),CommunityHubActivity.class).putExtra("tab","Visitors");
            try(ActivityScenario<CommunityHubActivity> scenario=ActivityScenario.launch(open)){
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    for(String tab:new String[]{"Moments","Liked","Topics","Family","Relationship","Collection","Visitors","Search"}){
                        String key="tab353:"+tab;
                        assertTrue(tab,root.findViewWithTag(key).performClick());
                        assertTrue(tab,root.findViewWithTag(key).isSelected());
                    }
                    EditText field=root.findViewWithTag("lookup357");
                    field.setText("481297");
                    assertTrue(root.findViewWithTag("people357").performClick());
                    assertNotNull(match(a,"People results",View.FIND_VIEWS_WITH_TEXT));
                    assertTrue(root.findViewWithTag("rooms357").performClick());
                });
                scenario.recreate();
                scenario.onActivity(a->{
                    View root=a.findViewById(android.R.id.content);
                    EditText field=root.findViewWithTag("lookup357");
                    assertEquals("481297",field.getText().toString());
                    assertNotNull(match(a,"Live room results",View.FIND_VIEWS_WITH_TEXT));
                    a.onBackPressed();
                    assertTrue(root.findViewWithTag("tab353:Visitors").isSelected());
                });
            }
        }finally{auth.signOut();}
    }
    // Android findViewsWithText also returns partial matches from the Activity behind a dialog.
    private static View exactControl358(String label,int flags){
        for(View window:WindowInspector.getGlobalWindowViews()){
            ArrayList<View> matches=new ArrayList<>();
            window.findViewsWithText(matches,label,flags);
            for(View match:matches){
                CharSequence value=flags==View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION?match.getContentDescription():
                    match instanceof TextView?((TextView)match).getText():null;
                if(match.isShown()&&value!=null&&label.contentEquals(value)&&match.isClickable())return match;
            }
        }
        throw new AssertionError("Missing exact button: "+label);
    }
    @Test(timeout=60000L) public void partyToolsOpenTheirOwnPanels358(){
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT>=29);
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new Intent(ApplicationProvider.getApplicationContext(),PartyActivity.class).putExtra("rehearsal",true))){
            scenario.onActivity(a->a.openLocalRoom("Party tools","Host"));
            scenario.onActivity(a->assertTrue(exactControl358("Play Center",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick()));
            scenario.onActivity(a->{
                for(String label:new String[]{"Counter","Truth or Dare","Pass the Bomb","Fan Box","Wheel Challenge","Room Battle","Vote","Room seat","Enable queue","Private chat","Music","Atmosphere","Income","Share Family","Theme Room"})
                    assertTrue(label,exactControl358(label,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(exactControl358("Events",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            scenario.onActivity(a->{
                assertTrue(exactControl358("Events",View.FIND_VIEWS_WITH_TEXT).isSelected());
                for(String event:new String[]{"Relationship","Crazy Fruits","Divine Tower Treasure Hunt","Calendar Settings","Event Notifications"})
                    assertTrue(exactControl358(event,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(exactControl358("Templates",View.FIND_VIEWS_WITH_TEXT).performClick());
            });
            scenario.onActivity(a->{
                assertTrue(exactControl358("Templates",View.FIND_VIEWS_WITH_TEXT).isSelected());
                assertTrue(exactControl358("Pick Me!",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
                assertTrue(exactControl358("Games",View.FIND_VIEWS_WITH_TEXT).performClick());
            });
            scenario.onActivity(a->{
                assertTrue(exactControl358("Carrom",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isClickable());
            });
        }
    }
    @Test public void roomBattleCountsUnitsAndReportsTies358(){
        assertEquals(0L,PartyActivity.giftUnits358(-1L));
        assertEquals(1L,PartyActivity.giftUnits358(null));
        assertEquals(25L,PartyActivity.giftUnits358(25L));
        assertTrue(PartyActivity.battleResult358(4,4).contains("Tie"));
        assertTrue(PartyActivity.battleResult358(0,5).contains("Room leads"));
        assertTrue(PartyActivity.battleResult358(7,2).contains("Host leads"));
    }
    @Test public void invitationDeliveryOverridesOnlineStatus359(){
        assertEquals("Notify",PartyActivity.inviteLabel359(false,false,false));
        assertEquals("Invite",PartyActivity.inviteLabel359(false,false,true));
        assertEquals("Sending…",PartyActivity.inviteLabel359(false,true,true));
        assertEquals("Sent",PartyActivity.inviteLabel359(true,false,false));
        assertEquals("Sent",PartyActivity.inviteLabel359(true,false,true));
    }
    @Test(timeout=60000L) public void partyMusicSearchAndReturn359(){
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT>=29);
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new Intent(ApplicationProvider.getApplicationContext(),PartyActivity.class).putExtra("rehearsal",true))){
            scenario.onActivity(a->a.openLocalRoom("Playlist test","Host"));
            scenario.onActivity(a->assertTrue(exactControl358("Play Center",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick()));
            scenario.onActivity(a->assertTrue(exactControl358("Music",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick()));
            scenario.onActivity(a->{
                EditText input=(EditText)find("Playlist search",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
                input.setText("no-such-track-359");
                assertTrue(exactControl358("Search songs",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
                assertEquals("no-such-track-359",input.getText().toString());
                assertTrue(exactControl358("Add music",View.FIND_VIEWS_WITH_TEXT).isEnabled());
                assertTrue(exactControl358("Close playlist",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick());
            });
            scenario.onActivity(a->assertTrue(exactControl358("Play Center",View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).isEnabled()));
        }
    }
    @Test public void validatePartyVotes360(){
        assertFalse(PartyActivity.validChoices360(java.util.Arrays.asList("Yes","yes ")));
        assertFalse(PartyActivity.validChoices360(java.util.Arrays.asList("Yes"," ")));
        assertTrue(PartyActivity.validChoices360(java.util.Arrays.asList("Dance","Sing","Talk")));
        assertTrue(PartyActivity.ballotInTime360(1000,1,60999));
        assertFalse(PartyActivity.ballotInTime360(1000,1,61000));
        assertFalse(PartyActivity.ballotInTime360(1000,5,980));
        assertTrue(PartyActivity.ballotInTime360(1000,0,9999999));
    }
    @Test public void counterAndMemberActions360(){
        assertEquals(0L,PartyActivity.counterAmount360(true,2L,400L,true));
        assertEquals(2L,PartyActivity.counterAmount360(false,2L,400L,true));
        assertEquals(400L,PartyActivity.counterAmount360(true,2L,400L,false));
        assertEquals(0L,PartyActivity.counterAmount360(true,2L,-2L,false));
        assertArrayEquals(new String[]{"View profile"},KingPartyChannelActivity.memberOptions360(true));
        assertArrayEquals(new String[]{"View profile","Private chat"},KingPartyChannelActivity.memberOptions360(false));
    }
    @Test(timeout=60000L) public void roomControlsThroughPlus360(){
        org.junit.Assume.assumeTrue(Build.VERSION.SDK_INT>=29);
        try(ActivityScenario<PartyActivity> scenario=ActivityScenario.launch(new Intent(ApplicationProvider.getApplicationContext(),PartyActivity.class).putExtra("rehearsal",true))){
            scenario.onActivity(a->a.openLocalRoom("Room controls test","Host"));
            for(String label:new String[]{"Play Center","Room controls","All Tools","Room settings"}){
                scenario.onActivity(a->assertTrue(label,exactControl358(label,View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION).performClick()));
            }
            scenario.onActivity(a->{
                android.widget.Switch toggle=(android.widget.Switch)find("Entrance animation",View.FIND_VIEWS_WITH_TEXT);
                boolean initial=toggle.isChecked();
                toggle.performClick();assertTrue(initial!=toggle.isChecked());
                toggle.performClick();assertEquals(initial,toggle.isChecked());
            });
        }
    }
    @Test public void partySeatIdentity361(){
        assertEquals("AK KING 👑",PartyActivity.seatDisplayName361(" AK KING 👑 "));
        assertEquals("Guest",PartyActivity.seatDisplayName361(" "));
        androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().runOnMainSync(()->{
            TextView label=new TextView(ApplicationProvider.getApplicationContext());
            PartyActivity.paintRoomInk361(label,"rose","Serif");
            assertEquals(KingVipIdentityStyle.color("rose"),label.getCurrentTextColor());
            PartyActivity.paintRoomInk361(label,"mixed",null);
            assertTrue(label.getPaint().getShader()!=null);
            PartyActivity.paintRoomName361(label,null);
            assertTrue(label.getPaint().getShader()==null);
            assertEquals(android.graphics.Color.WHITE,label.getCurrentTextColor());
        });
    }
    @Test public void sharedWheel362(){
        assertEquals(-1,KingPartyWheel362.index("unknown"));
        for(int i=0;i<8;i++){
            assertEquals(i,KingPartyWheel362.index(KingPartyWheel362.TASKS[i]));
            assertEquals(0f,(45f*i+KingPartyWheel362.stop(i))%360f,0.001f);
        }
    }
    @Test public void partyEventDestinations363(){
        String[] names={"Slot Clash","Treasure Hunt","Crazy Zoo","Live Sheep Sprint"};
        String[] codes={"slot","treasure","zoo","sheep"};
        for(int i=0;i<names.length;i++){
            assertTrue(PartyActivity.isPartyEvent363(names[i]));
            assertEquals(codes[i],KingGameRoutes980.partyDestination(names[i]));
        }
        assertFalse(PartyActivity.isPartyEvent363(null));
    }
    @Test public void partyModerationAndBattle366(){
        String reason=PartyActivity.reason366("Spam","room1","msg1","  details  ");
        assertEquals("Spam | room room1 | message msg1 | details",reason);
        String longReason=PartyActivity.reason366("Spam","room1",null,new String(new char[300]).replace((char)0,'a'));
        assertEquals(240,longReason.length());
        assertTrue(KingRounds364.battleActive366("ask","accept",300000,479999));
        assertTrue(KingRounds364.battleActive366("accept","ask",300000,300000));
        assertFalse(KingRounds364.battleActive366("accept","ask",300000,480000));
        assertFalse(KingRounds364.battleActive366("ask","ask",300000,310000));
        assertFalse(KingRounds364.battleActive366("surrender","accept",300000,310000));
    }
    @Test public void paidVoteAndPartyCounters364(){
        assertEquals(0L,KingRounds364.points(true,25,1,true));
        assertEquals(0L,KingRounds364.points(false,0,2,false));
        assertEquals(0L,KingRounds364.points(false,5,-1,false));
        assertEquals(200L,KingRounds364.points(true,200,4,false));
        assertEquals(4L,KingRounds364.points(false,200,4,false));
        assertEquals("00:00",KingRounds364.left(-1));
        assertEquals("00:01",KingRounds364.left(1));
        assertEquals("03:00",KingRounds364.left(180000));
        for(int n=0;n<100;n++)for(int size:new int[]{3,4}){
            int result=KingRounds364.target("shared",n,size);
            assertTrue(result>=0&&result<size);
            assertEquals(result,KingRounds364.target("shared",n,size));
        }
    }
    @Test public void pkConsentWindow365(){
        assertEquals(180000L,KingPK365.remaining("ask","accept",1000L,1000L));
        assertEquals(1L,KingPK365.remaining("accept","ask",1000L,180999L));
        for(String action:new String[]{"cancel","surrender","reject","ask",""})
            assertEquals(0L,KingPK365.remaining("ask",action,1000,1100));
        assertEquals(0L,KingPK365.remaining("ask","accept",1000,181000));
    }
    @Test public void passTiming365(){
        assertTrue(KingRounds364.validMove365("a","a",0,0,1000,1000,2000));
        assertFalse(KingRounds364.validMove365("a","b",0,0,1100,1000,2000));
        assertFalse(KingRounds364.validMove365("a","a",0,1,1100,1000,2000));
        assertFalse(KingRounds364.validMove365("a","a",0,0,2000,1000,2000));
    }
}
