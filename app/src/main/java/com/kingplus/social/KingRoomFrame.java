package com.kingplus.social;

enum KingRoomFrame {
    NONE("none","Default",0xffe4bd75,0xffffdf92),
    ROYAL("royal","Royal Gold",0xffe7ab55,0xffffeac0),
    AURORA("aurora","Jade Aurora",0xff4bb18d,0xffc2fff2),
    CRYSTAL("crystal","Amethyst Crystal",0xffaf8de9,0xfff0d4ff),
    SVIP1("svip1","SVIP Room 1",0xff7b91eb,0xffffefb5),
    SVIP2("svip2","SVIP Room 2",0xff35c5bc,0xffffefb5),
    SVIP3("svip3","SVIP Room 3",0xffb36ee5,0xffffefb5),
    SVIP4("svip4","SVIP Room 4",0xffef8f69,0xffffefb5),
    SVIP5("svip5","SVIP Room 5",0xffd3ae52,0xffffefb5),
    SVIP6("svip6","SVIP Room 6",0xff5ed0ff,0xffffefb5),
    SVIP7("svip7","SVIP Room 7",0xffdf76af,0xffffefb5),
    SVIP8("svip8","SVIP Room 8",0xff9be58c,0xffffefb5),
    SVIP9("svip9","SVIP Room 9",0xffffaf48,0xffffefb5),
    SVIP10("svip10","SVIP Room 10",0xffffdb73,0xffffefb5);

    final String key;
    final String label;
    final int edge;
    final int highlight;

    KingRoomFrame(String key,String label,int edge,int highlight){
        this.key=key;this.label=label;this.edge=edge;this.highlight=highlight;
    }

    int svip(){return key.startsWith("svip")?Integer.parseInt(key.substring(4)):0;}
    static KingRoomFrame from(Object value){
        for(KingRoomFrame frame:values())if(frame.key.equals(value))return frame;
        return NONE;
    }
}
