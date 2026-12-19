package com.kingplus.social;

/** 16 faces, 25 Royal pet reactions plus the two approved legacy GIFs. */
final class KingPartyGifCatalog158 {
    static final int COUNT=43;
    static final String[] GROUPS={"Royal Expressions","Royal Puppies","Royal Friends","Royal Music","Royal Wishes","Royal Magic","Royal Originals"};
    static final String[] ICONS={"😊 Royal Expressions","✨ Royal Puppies","💗 Royal Friends","🎶 Royal Music","🏆 Royal Wishes","💎 Royal Magic","👑 Royal Originals"};
    private static final int[][] PACKS={{40,41,7,2,224,1,232,207,6,214,221,5,3,233,36,24},{256,259,260,261,262},{258,263,276,299,306},{268,269,322,340,358},{266,273,284,290,415},{270,271,342,360,450},{200,201}};
    static boolean isFace(int id){for(int x:PACKS[0])if(x==id)return true;return false;}
    private KingPartyGifCatalog158(){}
    static boolean contains(int id){for(int[] pack:PACKS)for(int item:pack)if(item==id)return true;return false;}
    static int[] ids(int group){return group<0||group>=PACKS.length?new int[0]:PACKS[group].clone();}
    static String[] tokens(int group){
        int[] ids=ids(group);String[] result=new String[ids.length];
        for(int i=0;i<ids.length;i++)result[i]="[live:"+ids[i]+"]";
        return result;
    }
}
