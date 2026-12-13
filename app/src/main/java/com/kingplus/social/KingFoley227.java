package com.kingplus.social;

import static java.lang.Math.*;
import java.util.Locale;

/** Original mono Foley. Pitch, envelope, noise and rhythm are generated per catalog entry. */
final class KingFoley227 {
    static String scene(String name){
        String s=name.toLowerCase(Locale.ROOT);
        if(s.equals("egg splash"))return "egg";
        if(s.equals("sport bike"))return "bike";
        if(s.equals("royal proposal"))return "proposal";
        if(s.equals("royal bomb"))return "bomb";
        if(s.equals("slipper surprise"))return "slipper";
        if(s.contains("kiss"))return "kiss";
        if(s.equals("super car")||s.equals("royal car show")||s.equals("dream car"))return "drive";
        if(s.equals("winged horse")||s.equals("golden horse")||s.equals("unicorn"))return "flight";
        if(s.matches("diamond ring|velvet ring box|ruby rose|twin swans|heart lock|golden key|wedding arch|floral bouquet|pearl tiara|heart necklace|engagement bands|love letter|candle dinner|heart balloon|wedding carriage|honeymoon gondola|forever knot"))return "proposal";
        return "";
    }
    static int millis(String scene){
        switch(scene){case "drive":return 3600;case "flight":return 4000;case "proposal":return 5000;case "bomb":case "egg":case "bike":case "slipper":return 2800;case "kiss":return 2400;default:return 1800;}
    }
    static String family(String name){
        String s=name.toLowerCase(Locale.ROOT),scene=scene(name);
        if(!scene.isEmpty())return scene;
        if(s.matches(".*(bike|bus).*"))return "drive";
        if(s.matches(".*(helicopter|rocket|jet|ship|carpet|meteor).*")&&!s.contains("pirate"))return "air";
        if(s.matches(".*(wings|phoenix|eagle|owl|fairy|butterfly|flamingo|peacock|dream catcher).*"))return "wing";
        if(s.matches(".*(puppy|kitten|fox|koala|panda|wolf|lion|tiger|dragon|elephant|deer|penguin|seal).*"))return "call";
        if(s.matches(".*(swan|yacht|dolphin|fish|mermaid|pirate|fountain|coffee|teapot).*"))return "water";
        if(s.matches(".*(heart|love|teddy).*"))return "pulse";
        if(s.matches(".*(horn|saxophone|violin|guitar|harp|piano|music|gramophone|headphones|stage).*"))return "chord";
        if(s.matches(".*(drum|disco|dj |dance|party|confetti|fiesta|firework|balloon).*"))return "beat";
        if(s.matches(".*(rose|tulip|flower|blossom|orchid|branch|jasmine|lily|poppy|lavender|peony|carnation|daisy|maple|bamboo|bonsai|book|fan|feather|perfume).*"))return "rustle";
        if(s.matches(".*(king|royal|crown|castle|palace|trophy|champion|throne|villa|scepter|vip).*"))return "brass";
        return "bell";
    }
    private static double env(double x,double decay){return x<0?0:min(1,x*250)*exp(-x*decay);}
    private static double sinHz(double x){return sin(6.283185307*x);}
    static byte[] render(String gift){
        String kind=family(gift);
        int seed=gift.hashCode()&0x7fffffff;
        double f=220*pow(2,(seed%23)/12.),variant=(seed%991)/991.; f*=1+.035*variant;
        int rate=16000,n=millis(scene(gift))*16;
        byte[] pcm=new byte[n*2];double low=0,slow=0,phase=0;
        java.util.Random rng=new java.util.Random(seed);
        // Pick pitches, rhythm and instrument from the gift, independently of playback order.
        int[] scale=kind.equals("rustle")?new int[]{0,4,7,9,14,16}:
            kind.equals("pulse")?new int[]{0,3,7,10,12,15}:new int[]{0,2,4,7,9,12,16,19};
        double[] chord=new double[8];
        for(int j=0;j<8;j++)chord[j]=pow(2,scale[rng.nextInt(scale.length)]/12.);
        double tempo=.16+(seed%17)*.009,root=196*pow(2,(seed%12)/12.);
        boolean score=kind.matches("bell|chord|rustle|brass|pulse|beat|water|wing");
        double harmonic=2+(seed%4);
        for(int i=0;i<n;i++){
            double t=i/(double)rate,u=i/(double)n,x=rng.nextDouble()*2-1;
            low+=.27*(x-low);slow+=.045*(x-slow);
            double a=0,q=t%(0.23+variant*.09),h=sin(PI*u),p=t*f;
            switch(kind){
                case "egg":
                    double e=t-1.456;
                    if(e<0)a=.18*sinHz(390*t+300*t*t);
                    else {a=env(e,39)*2.2*x+env(e-.035,9)*(1.7*low+.5*sinHz(170*e-90*e*e));
                        for(int j=0;j<10;j++){double b=e-.072*j;a+=.39*env(b,24)*sinHz((200+j*37)*b+1100*b*b);}}
                    break;
                case "bike":
                    phase+=(94+150*u+65*((u*4)%1))/rate;
                    a=h*(.42*sinHz(phase)+.32*sinHz(phase*3)+.18*sinHz(phase*7)+.5*low+.09*x);break;
                case "bomb":
                    if(t<1.1)a=(.28*x+.25*sinHz(320*t+300*t*t))*t;
                    else {double z=t-1.1;a=env(z,5)*(.8*sinHz(90*z+3*sin(z*14))+1.3*low+.6*x);
                        for(int j=0;j<9;j++)a+=.46*env(z-.14*j,14)*sinHz((430+j*86)*z);}
                    break;
                case "slipper":
                    if(t<.95)a=low*t*t+.18*sinHz(270*t+270*t*t);
                    else {double z=t-.95;a=env(z,31)*(2.4*x+.75*sinHz(175*z))+env(z-.03,19)*1.4*low+
                        .55*env(z-.14,2.4)*sinHz(340*z+6*sin(32*z));
                        for(int j=0;j<4;j++)a+=.26*env(z-.51-.23*j,7)*sinHz((1000+j*190)*z);}
                    break;
                case "kiss":
                    double k=t-.45-variant*.09;
                    if(k>0&&k<.32)a=(low*.8+.18*sinHz(410*k+360*k*k))*pow(k/.32,2);
                    k-=.32;
                    if(k>=0)a=env(k,34)*(1.15*sinHz(1250*k+4*(1-exp(-k*160)))+x*.6)
                        +env(k-.025,16)*.75*sinHz(360*k+1500*k*k)+env(k-.15,5)*.38*sinHz(740*k);
                    a+=env(t-1.42,6)*.25*sinHz(p*2);break;
                case "drive":
                    phase+=(56+variant*20+128*u+24*((u*3)%1)-95*max(0,u-.62)*2.5)/rate;
                    a=(.36*sinHz(phase)+.29*sinHz(phase*2)+.16*sinHz(phase*4)+.16*sinHz(phase*6)
                      +.8*low+.15*x+slow*1.4)*pow(h,.82);break;
                case "air":a=h*(1.2*low+.22*sinHz(80*t+52*t*t)+.12*sinHz(600*t+45*t*t))*(.85+.15*sinHz(17*t));break;
                case "flight":case "wing":
                    q=t%(.48+variant*.08);
                    a=(low*1.55+slow*1.7)*pow(sin(PI*q/(.48+variant*.08)),3)+.13*sinHz(p)*h;
                    if(kind.equals("flight"))a+=.75*(env(q,32)+env(q-.115,33))*(sinHz(138*t)+low)+.15*sinHz(680*t+42*sin(t*5))*env(t-1.17,1.6);
                    break;
                case "proposal":
                    for(int j=0;j<8;j++){
                        double z=t-j*(tempo+.17);
                        a+=.32*env(z,2.5)*sinHz(z*root*chord[j]*(1+.04*variant));
                    }
                    if(t<2)a+=.85*env(t%.34,24)*slow;
                    for(int j=0;j<3;j++)a+=.25*env(t-3.02-.18*j,2)*sinHz((880+variant*90)*t*chord[j]);
                    break;
                case "call":q=t%.62;a=env(q-.05,4)*(.51*sinHz((140+variant*420)*q+4*sin(q*17))+.45*low);break;
                case "water":q=t%.17;a=.5*low+.36*env(q,19)*sinHz(q*(410+variant*275+180*sin(t*11))+q*q*2100);break;
                case "pulse":q=t%.68;a=(env(q,14)+.76*env(q-.185,17))*(.62*sinHz((86+variant*28)*t)+.25*sinHz(184*t));break;
                case "beat":a=.74*env(q,13)*sinHz(69*q+1.4*(1-exp(-q*90)))+.42*env(q-.13,22)*x;break;
                case "rustle":a=(low-slow)*h*(.8+.48*sinHz((2+variant)*t))+.16*env(q,14)*sinHz(2*p);break;
                case "brass":a=h*(.34*sinHz(p)+.15*sinHz(2*p)+.24*sinHz(1.5*p)+.2*sinHz(2.5*p));break;
                default:
                    double note=chord[(int)(t/(.23+variant*.09))%6],r=q*f*note;
                    a=env(q,kind.equals("chord")?6:10)*(.45*sinHz(r)+.19*sinHz(r*(kind.equals("chord")?2:2.73))+.08*sinHz(r*3.7));
            }
            if(score){
                int step=(int)(t/tempo)%8;
                double offset=t%tempo,cycles=offset*root*chord[step];
                double voice=sinHz(cycles)+.32*sinHz(cycles*harmonic+.35*sinHz(offset*6));
                a=.71*a+(.26+.12*((seed>>step)&1))*env(offset,4+seed%10)*voice;
            }
            int v=(int)((13400+seed%1700)*tanh(a)*min(1,t*100)*min(1,(n-i)/1900.));
            pcm[i*2]=(byte)v;pcm[i*2+1]=(byte)(v>>8);
        }
        return pcm;
    }
}
