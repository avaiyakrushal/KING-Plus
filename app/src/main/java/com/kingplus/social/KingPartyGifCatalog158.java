package com.kingplus.social;

/** Curated Party picker: six distinct actions per family; two approved originals. Retired IDs remain parseable for historical chat. */
final class KingPartyGifCatalog158 {
    static final int COUNT=68;
    static final String[] GROUPS={"Yellow Faces","Little Lion","Kitten Club","Panda Party","Bunny Garden","Fox Magic","Bear Hugs","Koala Dreams","Tiger Power","Frog Beats","Fairy Stars","Royal Originals"};
    static final String[] ICONS={"🌞 Yellow Faces","🦁 Little Lion","🐱 Kitten Club","🐼 Panda Party","🐰 Bunny Garden","🦊 Fox Magic","🐻 Bear Hugs","🐨 Koala Dreams","🐯 Tiger Power","🐸 Frog Beats","🧚 Fairy Stars","👑 Royal Originals"};
    private static final int[][] PACKS={{256,257,258,259,260,263},{279,280,284,286,287,291},{296,299,301,304,305,308},{311,313,317,319,322,323},{328,332,334,338,342,344},{350,351,354,358,360,361},{366,367,373,377,380,381},{382,385,389,391,393,395},{405,406,410,412,415,417},{419,424,426,430,431,432},{438,443,446,450,452,453},{200,201}};
    private KingPartyGifCatalog158(){}
    static boolean contains(int id){for(int[] pack:PACKS)for(int item:pack)if(item==id)return true;return false;}
    static int[] ids(int group){
        if(group<0||group>=PACKS.length)return new int[0];
        return PACKS[group].clone();
    }
    static String[] tokens(int group){
        int[] ids=ids(group);String[] result=new String[ids.length];
        for(int i=0;i<ids.length;i++)result[i]="[live:"+ids[i]+"]";
        return result;
    }
}
