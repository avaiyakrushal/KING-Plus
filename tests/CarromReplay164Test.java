package com.kingplus.social;
import java.nio.file.*;import java.util.*;
public final class CarromReplay164Test {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        String a=String.join(",",Collections.nCopies(20,"2000,4000,0")),b=String.join(",",Collections.nCopies(20,"6000,8000,1"));
        KingCarromReplay164 r=KingCarromReplay164.parse(Arrays.asList(a,b));check(r!=null);check(r.duration()==300);check(Math.abs(r.coordinate(19,0,150)-.4)<1e-9);check(Math.abs(r.coordinate(0,1,150)-.6)<1e-9);check(!r.out(0,150));check(r.out(0,300));check(r.coordinate(0,0,-100)==.2);check(r.coordinate(0,0,99999)==.6);
        check(KingCarromReplay164.parse(null)==null);check(KingCarromReplay164.parse(Arrays.asList(a))==null);check(KingCarromReplay164.parse(Arrays.asList(a,"bad"))==null);check(KingCarromReplay164.parse(Collections.nCopies(93,a))==null);check(KingCarromReplay164.parse(Arrays.asList(a,b.replace("8000","10001")))==null);
        if(args.length>0){List<String> frames=Files.readAllLines(Path.of(args[0]));r=KingCarromReplay164.parse(frames);check(r!=null);check(r.coordinate(19,0,0)==.5);check(r.coordinate(19,1,0)==.82);boolean moved=false;for(long ms=0;ms<=r.duration();ms+=20){if(Math.abs(r.coordinate(19,1,ms)-.82)>.01)moved=true;}check(moved);}
        System.out.println("PASS Carrom replay parser, interpolation, bounds and server-generated trajectory");
    }
}
