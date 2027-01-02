package com.kingplus.social;
import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.os.Build;
/** Use Android gallery on modern phones; fall back to a readable document. */
final class KingGalleryPicker190 {
    private KingGalleryPicker190() {}
    static boolean open(Activity activity,int request){
        if(Build.VERSION.SDK_INT>=33&&launch(activity,new Intent(android.provider.MediaStore.ACTION_PICK_IMAGES),request,false))return true;
        if(launch(activity,new Intent(Intent.ACTION_OPEN_DOCUMENT),request,true))return true;
        return launch(activity,new Intent(Intent.ACTION_GET_CONTENT),request,true);
    }
    private static boolean launch(Activity activity,Intent intent,int request,boolean openable){
        intent.setType("image/*");if(openable)intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try{activity.startActivityForResult(intent,request);return true;}
        catch(ActivityNotFoundException|SecurityException ex){return false;}
    }
}
