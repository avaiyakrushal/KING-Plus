package com.kingplus.social;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;

public final class KingCosmetics {
    private static final String PREFS="kingplus_cosmetics";
    public static final String[] FRAMES=buildFrames();
    private static String[] buildFrames(){
        java.util.ArrayList<String> items=new java.util.ArrayList<>(java.util.Arrays.asList("Minimal Frame",KingWelcomeGif294.FRAME,"Music Frame","Heart Frame","Royal Frame","Galaxy Frame","Crown Frame"));
        for(int i=1;i<=60;i++)items.add("User Royal "+i);
        for(int i=1;i<=30;i++)items.add("VIP Royal "+i);
        for(int i=1;i<=10;i++)items.add("SVIP Royal "+i);
        return items.toArray(new String[0]);
    }
    private static int tier(String name,String prefix){
        if(name==null||!name.startsWith(prefix))return 0;
        try{int n=Integer.parseInt(name.substring(prefix.length()));return n>0&&n<=(prefix.equals("User Royal ")?60:prefix.equals("VIP Royal ")?30:10)?n:0;}catch(NumberFormatException e){return 0;}
    }
    private static int royalTier(String name){return Math.max(tier(name,"User Royal "),Math.max(tier(name,"VIP Royal "),tier(name,"SVIP Royal ")));}
    public static final String[] EFFECTS=rewardItems("Arrival",new String[]{"None",KingWelcomeGif294.ENTRY});
    private static String[] rewardItems(String kind,String[] existing){
        java.util.ArrayList<String> items=new java.util.ArrayList<>(java.util.Arrays.asList(existing));

        for(int i=1;i<=30;i++)items.add("VIP "+kind+" "+i);
        for(int i=1;i<=10;i++)items.add("SVIP "+kind+" "+i);
        return items.toArray(new String[0]);
    }
    // Keep legacy IDs readable while presenting one coordinated set per odd tier.
    // Availability remains separately governed by verified reward entitlements.
    static boolean inCurrentCatalog(String name){
        if(name==null)return false;
        if(name.startsWith("VIP Royal ")||name.startsWith("VIP Arrival ")||name.startsWith("SVIP Royal ")||name.startsWith("SVIP Arrival "))return rewardTier(name)%2==1;
        return true;
    }
    private static final String[] VIP_FRAME_TITLES={"Silver Dynasty","Rose Heart","Ocean Sapphire","Amethyst Palace","Golden Majesty","Cherry Blossom","Crystal Racer","Dragon Emperor","Frozen Diamond","Moonlit Yacht","Royal Romance","Lotus Palace","Starlight Diamond","Phoenix Majesty","Imperial Galaxy"};
    private static final String[] CHAT_TITLES328={"Emerald Butterfly",
        "Sapphire Moon",
        "Ruby Heart",
        "Amethyst Bloom",
        "Ocean Pearl",
        "Amber Sun",
        "Jade Bamboo",
        "Velvet Bow",
        "Arctic Star",
        "Scarlet Flame",
        "Teal Feather",
        "Violet Lyre",
        "Garnet Wings",
        "Midnight Anchor",
        "Lotus Silk",
        "Crystal Snow",
        "Rose Key",
        "Ivory Swan",
        "Golden Maple",
        "Lagoon Shell",
        "Starlit Comet",
        "Jasmine Vine",
        "Royal Spade",
        "Silk Fan",
        "Peach Blossom",
        "Silver Orbit",
        "Bluebell Chime",
        "Fire Opal",
        "Mint Dragonfly",
        "Moonlit Lantern",
        "Imperial Peacock",
        "Celestial Rose",
        "Phoenix Dawn",
        "Diamond Cascade",
        "Mystic Serpent",
        "Azure Trident",
        "Orchid Lace",
        "Heartlock",
        "Sapphire Compass",
        "Infinite Aurora"};
    private static final String[] RIDES330={"Royal Stallion","Neon Thunder","Crimson GT","Sky Monarch","Jade Dragon"};
    static String displayName(String name){
        int rideRank=svipItem(name,"Ride");
        if(rideRank>0)return "SVIP "+rideRank+" • "+RIDES330[rideRank-1];
        if(name==null)return "";
        if(KingWelcomeGif294.FRAME.equals(name))return "Royal Welcome Wings";
        if(KingWelcomeGif294.BUBBLE.equals(name))return "Royal Welcome Chat";
        if(KingWelcomeGif294.ENTRY.equals(name))return "Royal Welcome Arrival";
        if(name.startsWith("VIP Bubble ")||name.startsWith("SVIP Bubble ")){
            int index=KingWelcomeGif294.chatIndex(name);
            if(index>0&&index<=CHAT_TITLES328.length)
                return styleLevel351(name)+" • "+CHAT_TITLES328[index-1];
        }
        if(name.startsWith("VIP Royal ")){int n=rewardTier(name);if(n%2==1)return "VIP "+n+" • "+VIP_FRAME_TITLES[n/2];}
        return name;
    }
    private static String royalKey(String name){return name==null?"":name.replace(" Arrival "," Royal ").replace(" Bubble "," Royal ").replace(" Ride "," Royal ").replace(" Wave "," Royal ").replace(" Banner "," Royal ").replace(" Card "," Royal ").replace(" Room "," Royal ");}
    public static String[] svipItems(String kind){
        String[] out=new String["Ride".equals(kind)?KingWolf333.COUNT+1:11];out[0]="None";for(int i=1;i<out.length;i++)out[i]="SVIP "+kind+" "+i;return out;
    }
    static int svipItem(String name,String kind){
        if(name==null||!name.startsWith("SVIP "+kind+" "))return 0;
        int n=rewardTier(name);return n>=1&&n<=("Ride".equals(kind)?KingWolf333.COUNT:10)&&name.equals("SVIP "+kind+" "+n)?n:0;
    }
    static boolean extraUnlocked(String name,String kind,LevelSystem.Snapshot s){return "None".equals(name)||(svipItem(name,kind)>0&&LevelSystem.svipFor(s.vipLevel)>=svipItem(name,kind));}
    static String rideIcon(String name){int n=svipItem(name,"Ride");return n==0?"":new String[]{"🐎","🏍","🏎","✈","🐉"}[n-1];}
    static int rewardTier(String name){return royalTier(royalKey(name));}
    static String styleLevel351(String name){
        int n=rewardTier(name);
        return (name.startsWith("SVIP ")?"SVIP ":"VIP ")+((n-1)/2*2+1);
    }
    static boolean rewardUnlocked(String name,LevelSystem.Snapshot s){if(name!=null&&name.contains(" Bubble ")&&rewardTier(name)>0)return unlockedFrame(styleLevel351(name).replace(" "," Royal "),s);return rewardTier(name)>0&&unlockedFrame(royalKey(name),s);}
    static int design(String name){
        int n=rewardTier(name);
        return n<=0?-1:((n-1+(name.startsWith("SVIP")?90:name.startsWith("VIP")?60:0))*37+13)%100;
    }
    static int rewardColor(String name){
        int key=design(name);
        if(key>=0&&name.startsWith("SVIP "))return KingTier249.gems[rewardTier(name)];
        if(key==13)return 0xffc0c0c0;
        return android.graphics.Color.HSVToColor(new float[]{Math.max(0,key)*3.6f,.54f+.08f*(key%4),.96f});
    }
    static GradientDrawable bubble247(String name,float density){
        int key=design(name),gem=rewardColor(name);
        float a=(4+key%10*2)*density,b=(4+key/10*2)*density,c=26*density-a,e=26*density-b;
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.values()[key%8],
            new int[]{(gem&0xffffff)|0xaa000000,0xee15142a,0xf528153b});
        d.setCornerRadii(new float[]{a,a,b,b,c,c,e,e});
        d.setStroke(Math.max(1,Math.round(density*1.5f)),gem);return d;
    }
    public static final String[] BUBBLES=rewardItems("Bubble",new String[]{"Classic Purple"});
    public static final String[] BADGES={"None","Music Star","Social Heart","Royal Crown","Galaxy Elite"};
    static GradientDrawable profileCard(Context context,String name){
        if(svipItem(name,"Card")==0)return null;
        int color=rewardColor(name),soft=android.graphics.Color.rgb(
            (android.graphics.Color.red(color)+765)/4,(android.graphics.Color.green(color)+765)/4,(android.graphics.Color.blue(color)+765)/4);
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xfffff9e6,soft,0xfffff1c7});
        d.setCornerRadius(dp(context,18));d.setStroke(dp(context,3),0xffc99a3e);return d;
    }
    private KingCosmetics(){}

    private static SharedPreferences p(Context c){com.google.firebase.auth.FirebaseUser account=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        return c.getSharedPreferences(account==null?PREFS:PREFS+"_"+account.getUid(),Context.MODE_PRIVATE);}
    // Device-only owner selections never grant an entitlement or write a public profile.
    static void pending316(Context c,String field,String value){
        p(c).edit().putString("pending316_"+field,value).apply();
    }
    static String pendingValue316(Context c,String field){return p(c).getString("pending316_"+field,null);}
    static void clear316(Context c){
        for(String field:new String[]{"equippedFrame","entranceEffect","chatBubble"})pending316(c,field,null);
    }
    public static String frame(Context c){
        String local=p(c).getString("pending316_equippedFrame",null);
        if(local!=null)return local;
        String v=p(c).getString("frame","");
        if(v==null||v.isEmpty()){
            if(v==null||v.isEmpty())v=KingWelcomeGif294.FRAME;
            p(c).edit().putString("frame",v).apply();
        }
        return v;
    }
    static String cleanEntry329(String value){
        if(KingWolf333.KEY.equals(value))return KingWelcomeGif294.ENTRY;
        return java.util.Arrays.asList(EFFECTS).contains(value)?value:"None";
    }
    public static String effect(Context c){
        return cleanEntry329(p(c).getString("pending316_entranceEffect",p(c).getString("effect",KingWelcomeGif294.ENTRY)));
    }
    public static void setFrame(Context c,String v){p(c).edit().putString("frame",v).apply();if(c instanceof Activity)((Activity)c).getPreferences(0).edit().putString("equipped_frame",v).apply();}
    public static void setEffect(Context c,String v){p(c).edit().putString("effect",v).apply();if(c instanceof Activity)((Activity)c).getPreferences(0).edit().putString("equipped_effect",v).apply();}
    public static String bubble(Context c){String v=p(c).getString("pending316_chatBubble",p(c).getString("bubble","Classic Purple"));return java.util.Arrays.asList(BUBBLES).contains(v)?v:"Classic Purple";}
    public static void setBubble(Context c,String v){p(c).edit().putString("bubble",v).apply();}
    public static boolean unlockedBubble(String name,LevelSystem.Snapshot s){if(KingWelcomeGif294.BUBBLE.equals(name))return true;if(rewardTier(name)>0)return rewardUnlocked(name,s);if("Classic Purple".equals(name))return true;if("Rose Bubble".equals(name))return s.level>=5;if("Ocean Bubble".equals(name))return s.level>=10;if("Royal Gold".equals(name))return s.vipLevel>=4;if("Galaxy Bubble".equals(name))return s.vipLevel>=7;return false;}
    public static String requirementBubble(String name){if(KingWelcomeGif294.BUBBLE.equals(name))return "Free Forever";if(rewardTier(name)>0)return styleLevel351(name);if("Classic Purple".equals(name))return "Free";if("Rose Bubble".equals(name))return "Lv.5";if("Ocean Bubble".equals(name))return "Lv.10";if("Royal Gold".equals(name))return "VIP 4";if("Galaxy Bubble".equals(name))return "VIP 7";return "Locked";}
    public static int bubbleColor(String name){if(rewardTier(name)>0)return rewardColor(name);if("Rose Bubble".equals(name))return 0xffe75891;if("Ocean Bubble".equals(name))return 0xff2788b8;if("Royal Gold".equals(name))return 0xffc28a19;if("Galaxy Bubble".equals(name))return 0xff593996;return 0xff7146ec;}
    public static int bubbleMetaColor(String name){if("Royal Gold".equals(name))return 0xfffff0c2;return 0xffeee7ff;}
    public static String bubbleEmoji(String name){if(rewardTier(name)>0)return "◆";if("Rose Bubble".equals(name))return "🌹";if("Ocean Bubble".equals(name))return "🌊";if("Royal Gold".equals(name))return "👑";if("Galaxy Bubble".equals(name))return "🌌";return "💬";}
    public static String badge(Context c){String v=p(c).getString("badge","None");return v==null||v.isEmpty()?"None":v;}
    public static void setBadge(Context c,String v){p(c).edit().putString("badge",v).apply();if(c instanceof Activity)((Activity)c).getPreferences(0).edit().putString("equipped_badge",v).apply();}
    public static boolean unlockedBadge(String name,LevelSystem.Snapshot s){if("None".equals(name))return true;if("Music Star".equals(name))return s.level>=10;if("Social Heart".equals(name))return s.level>=20;if("Royal Crown".equals(name))return s.vipLevel>=6;if("Galaxy Elite".equals(name))return s.vipLevel>=9;return false;}
    public static String requirementBadge(String name){if("None".equals(name))return "Free";if("Music Star".equals(name))return "Lv.10";if("Social Heart".equals(name))return "Lv.20";if("Royal Crown".equals(name))return "VIP 6";if("Galaxy Elite".equals(name))return "VIP 9";return "Locked";}
    public static String badgeEmoji(String name){if("Music Star".equals(name))return "🎵";if("Social Heart".equals(name))return "💗";if("Royal Crown".equals(name))return "👑";if("Galaxy Elite".equals(name))return "🌌";return "";}

    public static boolean unlockedFrame(String name,LevelSystem.Snapshot s){if(KingWelcomeGif294.FRAME.equals(name))return true;
        if(tier(name,"User Royal ")>0)return s.level>=tier(name,"User Royal ");
        if(tier(name,"VIP Royal ")>0)return s.vipLevel>=tier(name,"VIP Royal ");
        if(tier(name,"SVIP Royal ")>0)return LevelSystem.svipFor(s.vipLevel)>=tier(name,"SVIP Royal ");
        if("Minimal Frame".equals(name))return true;
        if("Music Frame".equals(name))return s.level>=5;
        if("Heart Frame".equals(name))return s.level>=10;
        if("Royal Frame".equals(name))return s.vipLevel>=4;
        if("Galaxy Frame".equals(name))return s.vipLevel>=7;
        if("Crown Frame".equals(name))return s.vipLevel>=10;
        return false;
    }
    public static boolean unlockedEffect(String name,LevelSystem.Snapshot s){if(KingWolf333.KEY.equals(name))return true;if(KingWelcomeGif294.ENTRY.equals(name))return true;
        if(rewardTier(name)>0)return rewardUnlocked(name,s);
        if("None".equals(name))return true;
        if("Welcome Sparkle".equals(name))return true;
        if("Crown Drop".equals(name))return s.vipLevel>=3;
        if("Rose Shower".equals(name))return s.vipLevel>=5;
        if("Galaxy Portal".equals(name))return s.vipLevel>=7;
        if("Royal Arrival".equals(name))return s.vipLevel>=10;
        return false;
    }
    public static String requirementFrame(String name){if(KingWelcomeGif294.FRAME.equals(name))return "Free Forever";
        if(royalTier(name)>0)return name.replace("Royal ","");
        if("Minimal Frame".equals(name))return "Free";
        if("Music Frame".equals(name))return "Lv.5";
        if("Heart Frame".equals(name))return "Lv.10";
        if("Royal Frame".equals(name))return "VIP 4";
        if("Galaxy Frame".equals(name))return "VIP 7";
        if("Crown Frame".equals(name))return "VIP 10";
        return "Locked";
    }
    public static String requirementEffect(String name){if(KingWolf333.KEY.equals(name))return "Free";if(KingWelcomeGif294.ENTRY.equals(name))return "Free Forever";
        if(rewardTier(name)>0)return royalKey(name).replace("Royal ","");
        if("None".equals(name))return "Free";
        if("Welcome Sparkle".equals(name))return "Free";
        if("Crown Drop".equals(name))return "VIP 3";
        if("Rose Shower".equals(name))return "VIP 5";
        if("Galaxy Portal".equals(name))return "VIP 7";
        if("Royal Arrival".equals(name))return "VIP 10";
        return "Locked";
    }
    public static String frameEmoji(String name){
        if(royalTier(name)>0)return (name.startsWith("SVIP")?"♛":name.startsWith("VIP")?"♚":"◆")+" "+royalTier(name);
        if("Music Frame".equals(name))return "🎵";
        if("Heart Frame".equals(name))return "💗";
        if("Royal Frame".equals(name))return "👑";
        if("Galaxy Frame".equals(name))return "🌌";
        if("Crown Frame".equals(name))return "♛";
        return "◇";
    }
    public static String effectEmoji(String name){
        if(KingWolf333.KEY.equals(name))return "🐺";
        if(rewardTier(name)>0)return name.startsWith("SVIP")?"♛":name.startsWith("VIP")?"✦":"◆";
        if("Crown Drop".equals(name))return "👑";
        if("Rose Shower".equals(name))return "🌹";
        if("Galaxy Portal".equals(name))return "🌌";
        if("Royal Arrival".equals(name))return "♛";
        if("Welcome Sparkle".equals(name))return "✨";
        return "";
    }
    public static GradientDrawable avatarFrame(Context c,String name,boolean host){
        if(KingWelcomeGif294.FRAME.equals(name))return new KingWelcomeGif294(c,"frame");
        int vipGif=KingWelcomeGif294.vipRank(name);
        if(vipGif>0)return new KingWelcomeGif294(c,vipGif);
        int userGif=KingWelcomeGif294.userRank(name);
        if(userGif>0)return new KingWelcomeGif294(c,-userGif);
        int svipGif=KingWelcomeGif294.svipRank(name);
        if(svipGif>0)return new KingWelcomeGif294(c,100+svipGif);
        if(royalTier(name)>0)return new KingRoyalFrame238(name,host);
        int[] colors=colors(name);GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,colors);d.setShape(GradientDrawable.OVAL);d.setStroke(dp(c,host?4:3),host?0xffffe27a:stroke(name));return d;
    }
    public static GradientDrawable idFrame(Context c,String name){
        if(KingWelcomeGif294.FRAME.equals(name))return new KingWelcomeGif294(c,"frame");
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,colors(name));d.setCornerRadius(dp(c,14));d.setStroke(dp(c,1),stroke(name));return d;
    }
    private static int[] colors(String name){
        if(royalTier(name)>0){float hue=(royalTier(name)*29+(name.startsWith("SVIP")?42:name.startsWith("VIP")?12:195))%360;return new int[]{android.graphics.Color.HSVToColor(new float[]{hue,.85f,.38f}),0xfffff3c4,android.graphics.Color.HSVToColor(new float[]{hue,.78f,.95f}),0xff23152c};}
        if("Music Frame".equals(name))return new int[]{0xff3a6ad8,0xff55c8ff};
        if("Heart Frame".equals(name))return new int[]{0xffff72a8,0xffffc1d8};
        if("Royal Frame".equals(name))return new int[]{0xffffc83d,0xffff8c2d};
        if("Galaxy Frame".equals(name))return new int[]{0xff4b2b83,0xff2864d7,0xffd14cff};
        if("Crown Frame".equals(name))return new int[]{0xffffd95a,0xffff4fc3,0xff8e4cff};
        return new int[]{0xff5ee5df,0xff8455cf,0xff392272};
    }
    private static int stroke(String name){
        if(royalTier(name)>0)return 0xffffd878;
        if("Music Frame".equals(name))return 0xff5ed7ff;
        if("Heart Frame".equals(name))return 0xffff4c91;
        if("Royal Frame".equals(name))return 0xffffc13a;
        if("Galaxy Frame".equals(name))return 0xffa363ff;
        if("Crown Frame".equals(name))return 0xffffd84f;
        return 0xffa0ffeb;
    }
    private static int dp(Context c,int n){return (int)(n*c.getResources().getDisplayMetrics().density+.5f);}
}
