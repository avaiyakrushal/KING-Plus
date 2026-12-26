package com.kingplus.social;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/** Compatibility entry for older internal links. The only picker lives in Style Center. */
public class KingWardrobeActivity extends Activity {
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        startActivity(new Intent(this,KingDeepFlowActivity.class).putExtra("route","style_center")
            .addFlags(Intent.FLAG_ACTIVITY_FORWARD_RESULT));
        finish();
    }
}
