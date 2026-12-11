package com.kingplus.social;

/** Current 200-item picker. Retired IDs remain parseable for historical chat. */
final class KingPartyGifCatalog158 {
    static final int COUNT=200;
    static final String[] GROUPS={"Yellow Faces","Little Lion","Kitten Club","Panda Party","Bunny Garden","Fox Magic","Bear Hugs","Koala Dreams","Tiger Power","Frog Beats","Fairy Stars","Royal Originals"};
    static final String[] ICONS={"🌞 Yellow Faces","🦁 Little Lion","🐱 Kitten Club","🐼 Panda Party","🐰 Bunny Garden","🦊 Fox Magic","🐻 Bear Hugs","🐨 Koala Dreams","🐯 Tiger Power","🐸 Frog Beats","🧚 Fairy Stars","👑 Royal Originals"};
    private static final int[][] RANGES={{256,274},{274,292},{292,310},{310,328},{328,346},{346,364},{364,382},{382,400},{400,418},{418,436},{436,454},{200,202}};
    private KingPartyGifCatalog158(){}
    static boolean contains(int id){return id==200||id==201||(id>=256&&id<454);}
    static int[] ids(int group){
        if(group<0||group>=RANGES.length)return new int[0];
        return KingEmojiAccess993.range(RANGES[group][0],RANGES[group][1]);
    }
    static String[] tokens(int group){
        int[] ids=ids(group);String[] result=new String[ids.length];
        for(int i=0;i<ids.length;i++)result[i]="[live:"+ids[i]+"]";
        return result;
    }
}
