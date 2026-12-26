package com.kingplus.social;
import java.util.*;
/** Local, non-redeemable game rules. No wallet or network access. */
final class KingGameMatch161 {
    int wins, losses, draws; final int target;
    KingGameMatch161(int target){if(target<1)throw new IllegalArgumentException();this.target=target;}
    boolean finished(){return wins==target||losses==target;}
    boolean record(int result){if(finished()||result < -1||result > 1)return false;if(result>0)wins++;else if(result<0)losses++;else draws++;return true;}
    String score(){return "You "+wins+"  •  Bot "+losses+"  •  Draws "+draws+(finished()?(wins==target?"\nMATCH WON":"\nBOT WINS MATCH"):"\nFirst to "+target+" wins");}
    static int rps(int a,int b){if(a<0||a>2||b<0||b>2)throw new IllegalArgumentException();return a==b?0:(a-b+3)%3==1?1:-1;}
    static boolean guess(String entered,String target){return entered!=null&&target!=null&&entered.trim().equalsIgnoreCase(target.trim());}
}
