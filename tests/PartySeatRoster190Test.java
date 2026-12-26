package com.kingplus.social;
import java.util.HashMap;
import java.util.Map;
public final class PartySeatRoster190Test {
    private static int checks;
    private static void check(boolean ok){checks++;if(!ok)throw new AssertionError("case "+checks);}
    public static void main(String[] args){
        Map<Integer,String> seats=new HashMap<>();
        check(KingPartySeatRoster190.canonical(seats,"a")==-1);
        check(!KingPartySeatRoster190.unique(seats,"a",1));
        seats.put(8,"a");seats.put(2,"b");
        check(KingPartySeatRoster190.canonical(seats,"a")==8);
        check(KingPartySeatRoster190.unique(seats,"a",8));
        check(!KingPartySeatRoster190.unique(seats,"a",2));
        check(!KingPartySeatRoster190.duplicate(seats,8));
        seats.put(1,"a");
        check(KingPartySeatRoster190.canonical(seats,"a")==1);
        check(!KingPartySeatRoster190.unique(seats,"a",1));
        check(!KingPartySeatRoster190.unique(seats,"a",8));
        check(KingPartySeatRoster190.duplicate(seats,8));
        check(!KingPartySeatRoster190.duplicate(seats,1));
        check(KingPartySeatRoster190.unique(seats,"b",2));
        seats.put(13,"a");
        check(KingPartySeatRoster190.canonical(seats,"a")==13);
        check(KingPartySeatRoster190.duplicate(seats,1));
        check(KingPartySeatRoster190.duplicate(seats,8));
        check(!KingPartySeatRoster190.duplicate(seats,13));
        check(!KingPartySeatRoster190.unique(seats,"a",13));
        seats.remove(1);seats.remove(8);
        check(KingPartySeatRoster190.unique(seats,"a",13));
        check(!KingPartySeatRoster190.duplicate(seats,1));
        check(KingPartySeatRoster190.canonical(seats,null)==-1);
        check(!KingPartySeatRoster190.unique(seats,"",13));
        System.out.println("Party seat roster: "+checks+" assertions passed");
    }
}
