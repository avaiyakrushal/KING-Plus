package com.kingplus.social;
import java.io.Serializable;
import java.util.*;
/** Two-player free-style carrom practice. Pocket either color: 1 point; queen
 * 3 points only if covered by a regular coin on the same or next shot.
 * Striker foul returns queen/one scored coin and passes. No paid stakes. */
public final class KingCarrom159 implements Serializable {
    private static final long serialVersionUID=1L;
    static final double R=0.024, S=0.031, POCKET=.058, WALL=.055;
    static final double[] P={.065,.935};
    static final class Disc implements Serializable {private static final long serialVersionUID=1L;double x,y,vx,vy; final int type; boolean out;Disc(int type,double x,double y){this.type=type;this.x=x;this.y=y;}double radius(){return type==3?S:R;}}
    final ArrayList<Disc> discs=new ArrayList<>();final int[] points={0,0};final ArrayList<Integer> scored0=new ArrayList<>(),scored1=new ArrayList<>();
    final boolean bot;int turn=0,queenOwner=-1,winner=-1,shots,steps,regular;boolean rolling,queen,foul,finished;String message="Aim and shoot";
    KingCarrom159(boolean bot){this.bot=bot;discs.add(new Disc(2,.5,.5));for(int ring=1;ring<=2;ring++){int count=ring*6;for(int k=0;k<count;k++){double a=2*Math.PI*k/count;discs.add(new Disc(k%2,.5+ring*.051*Math.cos(a),.5+ring*.051*Math.sin(a)));}}discs.add(new Disc(3,.5,.82));}
    Disc striker(){return discs.get(19);}boolean botTurn(){return bot&&turn==1&&!finished;}
    // Distance along a unit ray to the first contact between two disc edges.
    static double contact(double dx,double dy,double ux,double uy,double radius){
        double forward=dx*ux+dy*uy,side=dx*uy-dy*ux;
        if(forward<=0||Math.abs(side)>radius)return Double.POSITIVE_INFINITY;
        return Math.max(0,forward-Math.sqrt(Math.max(0,radius*radius-side*side)));
    }
    boolean place(double x){if(rolling||finished||!Double.isFinite(x))return false;x=Math.max(.17,Math.min(.83,x));double y=turn==0?.82:.18;for(Disc d:discs)if(d.type!=3&&!d.out&&Math.hypot(x-d.x,y-d.y)<S+R+.002)return false;Disc s=striker();s.x=x;s.y=y;s.vx=s.vy=0;s.out=false;return true;}
    boolean shoot(double x,double y,double power){if(rolling||finished||!Double.isFinite(x)||!Double.isFinite(y)||!Double.isFinite(power))return false;Disc s=striker();if(s.out)return false;double dx=x-s.x,dy=y-s.y,len=Math.hypot(dx,dy);if(len<.025||(turn==0?dy>=-.005:dy<=.005))return false;power=Math.max(.16,Math.min(1,power));s.vx=dx/len*power*.028;s.vy=dy/len*power*.028;regular=0;queen=foul=false;steps=0;rolling=true;shots++;message="Shot in progress";return true;}
    void step(){if(!rolling)return;steps++;for(Disc d:discs){if(d.out)continue;d.x+=d.vx;d.y+=d.vy;if(pocket(d)){d.out=true;d.vx=d.vy=0;if(d.type==3)foul=true;else if(d.type==2)queen=true;else{regular++;scored().add(discs.indexOf(d));points[turn]++;}continue;}double r=d.radius();if(d.x<WALL+r){d.x=WALL+r;d.vx=Math.abs(d.vx)*.82;}else if(d.x>1-WALL-r){d.x=1-WALL-r;d.vx=-Math.abs(d.vx)*.82;}if(d.y<WALL+r){d.y=WALL+r;d.vy=Math.abs(d.vy)*.82;}else if(d.y>1-WALL-r){d.y=1-WALL-r;d.vy=-Math.abs(d.vy)*.82;}d.vx*=.985;d.vy*=.985;if(Math.hypot(d.vx,d.vy)<.00012)d.vx=d.vy=0;}
        for(int iter=0;iter<2;iter++)for(int i=0;i<discs.size();i++)for(int j=i+1;j<discs.size();j++){Disc a=discs.get(i),b=discs.get(j);if(a.out||b.out)continue;double dx=b.x-a.x,dy=b.y-a.y,len=Math.hypot(dx,dy),min=a.radius()+b.radius();if(len>=min)continue;double nx=len<1e-8?1:dx/len,ny=len<1e-8?0:dy/len,over=(min-len)/2+.00001;a.x-=nx*over;a.y-=ny*over;b.x+=nx*over;b.y+=ny*over;double dot=(a.vx-b.vx)*nx+(a.vy-b.vy)*ny;if(dot>0){double k=.94*dot;a.vx-=k*nx;a.vy-=k*ny;b.vx+=k*nx;b.vy+=k*ny;}}
        boolean motion=false;for(Disc d:discs)if(!d.out&&Math.hypot(d.vx,d.vy)>.00012)motion=true;if(!motion||steps>=720)settle();}
    private boolean pocket(Disc d){for(double x:P)for(double y:P)if(Math.hypot(x-d.x,y-d.y)<POCKET)return true;return false;}
    private ArrayList<Integer> scored(){return turn==0?scored0:scored1;}
    private void returnDisc(int i){Disc d=discs.get(i);for(int ring=0;ring<12;ring++)for(int k=0;k<16;k++){double a=k*Math.PI/8,x=.5+ring*.052*Math.cos(a),y=.5+ring*.052*Math.sin(a);if(x<.12||x>.88||y<.12||y>.88)continue;boolean free=true;for(Disc b:discs)if(b!=d&&!b.out&&b.type!=3&&Math.hypot(x-b.x,y-b.y)<d.radius()+b.radius()+.001)free=false;if(free){d.x=x;d.y=y;d.vx=d.vy=0;d.out=false;return;}}throw new IllegalStateException("No free return position");}
    void settle(){rolling=false;for(Disc d:discs)d.vx=d.vy=0;boolean keep=regular>0||queen;boolean pending=queenOwner==turn;if(foul){if(queen||pending){returnDisc(0);queenOwner=-1;}ArrayList<Integer> s=scored();if(!s.isEmpty()){returnDisc(s.remove(s.size()-1));points[turn]--;}keep=false;message="Striker foul • turn passed";}else if(queen||pending){if(regular>0||noRegularLeft()){points[turn]+=3;queenOwner=-1;message="Queen covered • +3";}else if(pending){returnDisc(0);queenOwner=-1;keep=false;message="Queen not covered • returned";}else{queenOwner=turn;message="Cover the queen on next shot";}}else message=regular>0?"Coin pocketed • shoot again":"Turn passed";
        boolean all=true;for(int i=1;i<19;i++)all&=discs.get(i).out;if(all&&discs.get(0).out&&queenOwner<0){finished=true;winner=points[0]==points[1]?-1:points[0]>points[1]?0:1;message=winner<0?"Draw":"Player "+(winner+1)+" wins";return;}if(!keep)turn=1-turn;striker().out=true;for(int i=0;i<=330;i++){
            double dx=i*.001;
            if(place(.5+dx)||place(.5-dx))return;
        }message="Move striker to an open baseline";}
    private boolean noRegularLeft(){for(int i=1;i<19;i++)if(!discs.get(i).out)return false;return true;}
    void botShot(Random r){
        if(!botTurn()||rolling)return;
        // Search baseline positions and coin-to-pocket lines. Aim at the contact point
        // behind the coin, not at a fabricated random score. Fall back to a legal break.
        double best=Double.POSITIVE_INFINITY,bx=.5,ax=.5,ay=.5;boolean found=false;
        for(int k=0;k<=12;k++){double x=.17+.055*k;if(!place(x))continue;Disc s=striker();
            for(Disc d:discs){if(d.type==3||d.out||d.y<s.y+.025)continue;
                for(double px:P)for(double py:P){double dx=px-d.x,dy=py-d.y,dist=Math.hypot(dx,dy);if(dist<1e-7)continue;double nx=dx/dist,ny=dy/dist,cx=d.x-nx*(S+R),cy=d.y-ny*(S+R);if(cy<s.y+.015)continue;
                    double sx=cx-s.x,sy=cy-s.y,len=Math.hypot(sx,sy);if(len<.025)continue;double align=(sx*nx+sy*ny)/len;if(align<.55)continue;
                    boolean blocked=false;for(Disc other:discs)if(other!=d&&other.type!=3&&!other.out){double t=((other.x-s.x)*sx+(other.y-s.y)*sy)/(len*len);if(t>0&&t<.95&&Math.hypot(other.x-s.x-t*sx,other.y-s.y-t*sy)<S+R)blocked=true;}
                    for(Disc other:discs)if(other!=d&&other.type!=3&&!other.out&&contact(other.x-d.x,other.y-d.y,nx,ny,2*R)<dist)blocked=true;
                    double value=len+dist+(1-align)*.8+(blocked?2:0)+(d.type==2&&queenOwner<0?.08:0);if(value<best){best=value;bx=x;ax=cx;ay=cy;found=true;}
                }
            }
        }
        if(found&&place(bx)&&shoot(ax+(r.nextDouble()-.5)*.012,ay,.9))return;
        ArrayList<Disc> targets=new ArrayList<>();for(Disc d:discs)if(d.type!=3&&!d.out)targets.add(d);
        Collections.shuffle(targets,r);for(Disc d:targets)for(int k=0;k<=12;k++){double x=.17+.055*((k+shots)%13);if(place(x)&&shoot(d.x,d.y,.85))return;}
        for(int k=0;k<13;k++)if(place(.17+.055*k)&&shoot(.17+.66*r.nextDouble(),.82,.9))return;
        turn=0;striker().out=true;for(int k=0;k<13;k++)if(place(.17+.055*k))break;message="Bot passed";
    }
}
