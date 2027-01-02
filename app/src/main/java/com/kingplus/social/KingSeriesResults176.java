package com.kingplus.social;
import java.util.List;
import java.util.Map;
/** Read-only display of completed server rounds; pending choices are never provided here. */
final class KingSeriesResults176 {
    private KingSeriesResults176() {}
    static String format(Object raw) {
        if (!(raw instanceof List<?>)) return "";
        StringBuilder out=new StringBuilder();
        int lastStage=0;
        for(Object item:(List<?>)raw){
            if(!(item instanceof Map<?,?>))continue;
            Map<?,?> round=(Map<?,?>)item;
            Object stage=round.get("stage"), players=round.get("players");
            if(!(stage instanceof Number)||!(players instanceof List<?>))continue;
            int n=((Number)stage).intValue();
            if(n<=lastStage||n>5)continue;
            lastStage=n;
            if(out.length()>0)out.append("\n\n");
            out.append("Round ").append(n).append("/5 — ").append(clean(round.get("detail"),100));
            int count=0;
            for(Object row:(List<?>)players){
                if(!(row instanceof Map<?,?>)||count++>=50)continue;
                Map<?,?> p=(Map<?,?>)row;Object point=p.get("point");
                out.append('\n').append(clean(p.get("name"),40)).append(": ").append(clean(p.get("move"),80));
                out.append(point instanceof Number&&((Number)point).intValue()==1?"  +1 point":"  +0 points");
            }
        }
        return out.toString();
    }
    private static String clean(Object value,int limit){
        String s=value instanceof String?(String)value:"";
        s=s.replace('\n',' ').replace('\r',' ');
        return s.substring(0,Math.min(limit,s.length()));
    }
}
