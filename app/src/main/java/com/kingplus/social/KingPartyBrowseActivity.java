package com.kingplus.social;

import android.content.SharedPreferences;

/** Reuses Games and Me without addressing the single-task launcher under Party. */
public final class KingPartyBrowseActivity extends MainActivity {
    @Override public SharedPreferences getPreferences(int mode){
        return getSharedPreferences("MainActivity",mode);
    }
}
