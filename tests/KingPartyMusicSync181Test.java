package com.kingplus.social;
public final class KingPartyMusicSync181Test {
    private static int assertions;
    private static void check(boolean result){assertions++;if(!result)throw new AssertionError("Assertion "+assertions);}
    public static void main(String[] args){
        KingPartyMusicSync181 sync=new KingPartyMusicSync181();
        sync.update(1000,true,100);
        check(sync.playing());check(sync.position(300,10000)==1200);
        // Pause during prepare wins over the original Play request.
        sync.update(1200,false,300);check(!sync.playing());check(sync.position(1000,10000)==1200);
        // Resume at the last paused position, not at the initial position.
        sync.update(1200,true,1000);check(sync.playing());check(sync.position(1800,10000)==2000);
        sync.update(9000,true,2000);check(sync.position(5000,10000)==10000);
        sync.update(-50,false,100);check(sync.position(200,0)==0);
        sync.update(Long.MAX_VALUE,true,100);check(sync.position(Long.MAX_VALUE,0)==Integer.MAX_VALUE);
        check(KingPartyMusicSync181.project(100,true,200,100)==100);
        check(KingPartyMusicSync181.project(100,true,0,100)==100);
        check(KingPartyMusicSync181.project(100,false,100,200)==100);
        check(KingPartyMusicSync181.project(100,true,100,200)==200);
        System.out.println("Party music sync: "+assertions+" assertions passed");
    }
}
