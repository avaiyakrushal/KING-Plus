package com.kingplus.social;
import java.io.Serializable;
import java.util.*;
/** Offline deterministic rules; no wallet or cloud writes. */
public final class KingLocalLudo159 implements Serializable {
    private static final long serialVersionUID=1L;
    final int capacity; final boolean bot; final int[] pieces=new int[16];
    int turn,dice,sixes,revision,winner=-1; boolean rolled;
    public KingLocalLudo159(int capacity,boolean bot){if(capacity!=2&&capacity!=4)throw new IllegalArgumentException();this.capacity=capacity;this.bot=bot;Arrays.fill(pieces,-1);}
    boolean active(int p){return p>=0&&p<4&&(capacity==4||p==0||p==2);}
    boolean botTurn(){return bot&&turn!=0&&winner<0;}
    static boolean safe(int g){return g%13==0||g%13==8;}
    boolean blocks;
    private boolean barred(int target){
        int global=(turn*13+target)%52;
        if(safe(global))return false;
        for(int seat=0;seat<4;seat++)if(active(seat)&&seat!=turn){
            int count=0;
            for(int j=0;j<4;j++){
                int x=pieces[seat*4+j];
                if(x>=0&&x<=50&&(seat*13+x)%52==global&&++count==2)return true;
            }
        }
        return false;
    }
    boolean legal(int k){if(k<0||k>3||winner>=0||!rolled)return false;int p=pieces[turn*4+k];if(p<0)return dice==6;
        if(p+dice>56)return false;
        if(blocks)for(int x=p+1;x<=Math.min(50,p+dice);x++)if(barred(x))return false;
        return true;}
    void next(){turn=(turn+(capacity==2?2:1))%4;dice=0;rolled=false;sixes=0;}
    String roll(int d){if(winner>=0||rolled||d<1||d>6)return "Roll not allowed";revision++;dice=d;sixes=d==6?sixes+1:0;if(sixes>=3){next();return "Three sixes • turn passed";}rolled=true;for(int k=0;k<4;k++)if(legal(k))return "Rolled "+d+" • choose a token";rolled=false;if(d!=6)next();return "No legal move • "+(d==6?"roll again":"turn passed");}
    String move(int k){if(!legal(k))return "Choose a legal token";revision++;int i=turn*4+k, t=pieces[i]<0?0:pieces[i]+dice;pieces[i]=t;boolean capture=false;if(t<=50){int g=(turn*13+t)%52;if(!safe(g))for(int p=0;p<4;p++)if(active(p)&&p!=turn)for(int j=0;j<4;j++){int a=p*4+j,x=pieces[a];if(x>=0&&x<=50&&(p*13+x)%52==g){pieces[a]=-1;capture=true;}}}boolean home=true;for(int j=0;j<4;j++)home&=pieces[turn*4+j]==56;rolled=false;if(home){winner=turn;return "Winner!";}boolean bonus=dice==6||capture||t==56;dice=0;if(!bonus)next();return capture?"Captured • bonus roll":t==56?"Home • bonus roll":bonus?"Six • bonus roll":"Next turn";}
    int botChoice(){int best=-1,score=-999;for(int k=0;k<4;k++)if(legal(k)){int p=pieces[turn*4+k],t=p<0?0:p+dice,s=t+(p<0?30:0)+(t==56?100:0);if(t<=50){int g=(turn*13+t)%52;if(safe(g))s+=8;else for(int i=0;i<16;i++)if(i/4!=turn&&active(i/4)&&pieces[i]>=0&&pieces[i]<=50&&(i/4*13+pieces[i])%52==g)s+=80;}if(s>score){best=k;score=s;}}return best;}
    Map<String,Object> board(){Map<String,Object> m=new HashMap<>();List<Integer> a=new ArrayList<>();for(int p:pieces)a.add(p);m.put("pieces",a);m.put("turn",turn);m.put("capacity",capacity);m.put("revision",revision);m.put("dice",dice);m.put("phase",winner>=0?"finished":rolled?"move":"roll");return m;}
}
