package com.kingplus.social;

import java.util.List;
/** Bounded, read-only playback of server-calculated Carrom trajectories. */
final class KingCarromReplay164 {
    static final int DISCS=20, MAX_FRAMES=92;
    private final int[][] frames;
    private KingCarromReplay164(int[][] frames){this.frames=frames;}
    static KingCarromReplay164 parse(Object data){
        if(!(data instanceof List<?>))return null;
        List<?> list=(List<?>)data;
        if(list.size()<2||list.size()>MAX_FRAMES)return null;
        int[][] frames=new int[list.size()][DISCS*3];
        for(int i=0;i<list.size();i++){
            Object row=list.get(i);if(!(row instanceof String)||((String)row).length()>400)return null;
            String[] values=((String)row).split(",",-1);if(values.length!=DISCS*3)return null;
            for(int j=0;j<values.length;j++)try{
                int v=Integer.parseInt(values[j]);
                // Collision correction can briefly place a disc just outside a wall.
                if(j%3==2?(v!=0&&v!=1):(v<0||v>10000))return null;
                frames[i][j]=v;
            }catch(NumberFormatException e){return null;}
        }
        return new KingCarromReplay164(frames);
    }
    long duration(){return Math.max(300,Math.min(2600,(frames.length-1)*55L));}
    private double progress(long elapsed){return Math.min(1,Math.max(0,elapsed/(double)duration()))*(frames.length-1);}
    double coordinate(int disc,int axis,long elapsed){double p=progress(elapsed);int a=(int)p,b=Math.min(a+1,frames.length-1),i=disc*3+axis;return (frames[a][i]+(frames[b][i]-frames[a][i])*(p-a))/10000.0;}
    boolean out(int disc,long elapsed){return frames[(int)progress(elapsed)][disc*3+2]==1;}
}
