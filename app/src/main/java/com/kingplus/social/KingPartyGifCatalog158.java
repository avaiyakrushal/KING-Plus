package com.kingplus.social;

/** Thirty original non-animal reactions plus the two approved legacy GIFs. */
final class KingPartyGifCatalog158 {
    static final int COUNT=32;
    static final String[] GROUPS={"Royal Faces","Love & Romance","Music & Dance","Celebration","Magic & Wonders","Royal Originals"};
    static final String[] ICONS={"✨ Royal Faces","💗 Love & Romance","🎶 Music & Dance","🏆 Celebration","💎 Magic & Wonders","👑 Royal Originals"};
    private static final int[][] PACKS={{256,257,259,260,261,262},{258,263,276,299,306,313},{268,269,322,340,358,430},{266,273,284,290,415,417},{270,271,342,360,450,453},{200,201}};
    private KingPartyGifCatalog158(){}
    static boolean contains(int id){for(int[] pack:PACKS)for(int item:pack)if(item==id)return true;return false;}
    static int[] ids(int group){return group<0||group>=PACKS.length?new int[0]:PACKS[group].clone();}
    static String[] tokens(int group){
        int[] ids=ids(group);String[] result=new String[ids.length];
        for(int i=0;i<ids.length;i++)result[i]="[live:"+ids[i]+"]";
        return result;
    }
}
