package com.kingplus.social;
import java.util.*;
public class KingSeriesResults176Test {
 public static void main(String[] args){
  assert KingSeriesResults176.format(null).isEmpty();
  assert KingSeriesResults176.format(List.of()).isEmpty();
  Map<String,Object> a=Map.of("name","Alice\nName","move","Rock","point",1L),b=Map.of("name","Bob","move","Scissors","point",0L);
  Map<String,Object> r=Map.of("stage",1L,"detail","Rock wins","players",List.of(a,b));
  String text=KingSeriesResults176.format(List.of(r,r,Map.of("stage",6L,"players",List.of(a))));
  assert text.equals("Round 1/5 — Rock wins\nAlice Name: Rock  +1 point\nBob: Scissors  +0 points"):text;
  System.out.println("Series result formatter PASS (4 assertions)");
 }
}
