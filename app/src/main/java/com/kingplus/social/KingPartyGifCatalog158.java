package com.kingplus.social;

/** The visible Party GIF catalog. Legacy reaction IDs are unchanged. */
final class KingPartyGifCatalog158 {
    static final int COUNT=80;
    static final String[] GROUPS={"Yellow Faces","Little Lion","Royal Love","Magic Faces","Mood Studio","Party Sparks"};
    static final String[] ICONS={"🙂 Yellow Faces","🦁 Little Lion","💝 Royal Love","✨ Magic Faces","🌙 Mood Studio","🎉 Party Sparks"};
    private static final int[][] RANGES={{0,12},{176,188},{200,214},{214,228},{228,242},{242,256}};
    private KingPartyGifCatalog158(){}
    static boolean contains(int id){
        for(int[] range:RANGES)if(id>=range[0]&&id<range[1])return true;
        return false;
    }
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
