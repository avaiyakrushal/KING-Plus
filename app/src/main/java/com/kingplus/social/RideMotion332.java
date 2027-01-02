package com.kingplus.social;

/** Offsets in viewport fractions. Artwork faces left in its source; never flip the text. */
final class RideMotion332 {
    final float x,y,size,tilt;
    final boolean mirror;
    RideMotion332(int rank,float p) {
        double a=Math.max(0,1-p/.32), b=Math.max(0,(p-.72)/.28);
        double enter=a*a,exit=b*b,run=enter-exit,drift=.16*(.5-p);
        double dx=0,dy=0,z=1,r=0;
        boolean flip=false;
        switch(rank){
            case 1: dx=run+drift;dy=.12*enter;break;
            case 2: flip=true;dx=-run-drift;dy=.30*enter-.09*exit;r=-7*enter;break;
            case 3: dx=.96*run+drift;dy=-.19*enter+.17*exit;z=.98-.42*enter+.12*exit;break;
            case 4: flip=true;dx=-.64*run-drift;dy=-1.01*enter-.84*exit;r=19*enter-23*exit;break;
            case 5: flip=true;dx=-.92*run-drift;dy=-.36*enter-.25*exit-.054*Math.sin(p*4*Math.PI);break;
            case 6: dx=.48*run+drift;dy=.64*enter+.37*exit;z=1-.56*enter;break;
            case 7: dx=.77*run+drift;dy=-.87*enter-.55*exit;r=-27*enter+17*exit;break;
            case 8: flip=true;dx=-run-drift;dy=.09*Math.sin(4*Math.PI*p)*(.35+enter+exit);r=8*Math.cos(4*Math.PI*p);break;
            case 9: dx=.22*run+drift;dy=.78*enter-1.08*exit;r=31+12*(enter+exit);break;
            case 10: dx=.1*enter-.96*exit+drift;dy=-.95*enter+.08*exit;z=1-.66*enter;break;
        }
        x=(float)dx;y=(float)dy;size=(float)z;tilt=(float)r;mirror=flip;
    }
}
