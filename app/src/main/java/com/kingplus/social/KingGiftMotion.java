package com.kingplus.social;

import java.util.Locale;

enum KingGiftMotion {
    QUICK, FLIGHT, PETALS, CELEBRATION;

    static KingGiftMotion forGift(String name,long value) {
        if(value<2500L)return QUICK;
        String gift=name==null?"":name.toLowerCase(Locale.ROOT);
        if(gift.contains("flying")||gift.contains("jet")||gift.contains("rocket")
            ||gift.contains("ship")||gift.contains("car")||gift.contains("helicopter"))return FLIGHT;
        if(gift.contains("rose")||gift.contains("love")||gift.contains("heart")
            ||gift.contains("kiss")||gift.contains("ring"))return PETALS;
        return CELEBRATION;
    }
}
