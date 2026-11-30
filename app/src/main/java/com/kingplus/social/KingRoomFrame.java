package com.kingplus.social;

enum KingRoomFrame {
    NONE("none","Default",0xffe4bd75,0xffffdf92),
    ROYAL("royal","Royal Gold",0xffe7ab55,0xffffeac0),
    AURORA("aurora","Jade Aurora",0xff4bb18d,0xffc2fff2),
    CRYSTAL("crystal","Amethyst Crystal",0xffaf8de9,0xfff0d4ff);

    final String key;
    final String label;
    final int edge;
    final int highlight;

    KingRoomFrame(String key,String label,int edge,int highlight){
        this.key=key;this.label=label;this.edge=edge;this.highlight=highlight;
    }

    static KingRoomFrame from(Object value){
        for(KingRoomFrame frame:values())if(frame.key.equals(value))return frame;
        return NONE;
    }
}
