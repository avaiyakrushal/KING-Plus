package com.kingplus.social;

import android.view.View;
import java.util.function.Consumer;

/** Public display only. Never use badges to authorize purchases or room actions. */
final class KingOwner335 {
    static final String LABEL="Owner 000001  •  VIP 30  •  SVIP 10";
    static void watch(View anchor,String uid,Consumer<Boolean> show){
        if(!KingDocumentId10036.valid(uid))return;
        boolean[] verified={false,false};
        KingLive247.watch(anchor,"king_vip_identity_grants/"+uid,g->{
            verified[0]=KingWear316.owner(g,uid);
            show.accept(verified[0]||verified[1]);
        });
        KingLive247.watch(anchor,"king_vip_number_registry/000001",r->{
            verified[1]=KingLiveDp331.owner(r,uid);
            show.accept(verified[0]||verified[1]);
        });
    }
}
