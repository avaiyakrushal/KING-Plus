package com.kingplus.social;

final class KingTier249 {
    static final String[] titles={
        "Welcome","Pearl Dawn","Rose Garden","Jade Canopy","Honey Gold","Blue Lagoon",
        "Coral Reef","Moonstone","Velvet Plum","Solar Flare","Crystal Lake",
        "Forest Mist","Cherry Sky","Polar Star","Tiger Eye","Amethyst",
        "Midnight Tide","Ember Wing","Orchid Bloom","Silver Rain","Golden Gate",
        "Ruby Heart","Northern Lights","Ocean Crown","Desert Sun","Lotus Palace",
        "Sapphire Throne","Phoenix Rise","Eclipse","Imperial Jade","Diamond Sovereign"
    };
    static final String[] royal={"","Dawn Rider","Neon Circuit","Scarlet Racer","Sky Guardian",
        "Opal Dream","Azure Voyage","Star Captain","Jade Dragon","Nova Flight","Crown of Kings"};
    static final int[] gems={0,0xffffac61,0xff36f5da,0xffff445f,0xff83beff,0xffebadff,
        0xff38c2ff,0xffc0caff,0xff44e98d,0xffff66cf,0xffffcf43};
    static String title(boolean sv,int vip){return sv?royal[vip/3]:titles[vip];}
    static String key(boolean sv,String kind,int vip){
        return (sv?"SVIP ":"VIP ")+kind+" "+(sv?vip/3:vip);
    }
}
