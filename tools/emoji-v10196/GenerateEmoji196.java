import java.awt.*;
import java.awt.geom.*;
import java.awt.image.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.*;

/** Original KING Plus animated sticker artwork, rendered offline at build time. */
public class GenerateEmoji196 {
    static final int N=192, FRAMES=28;
    static final int[] IDS={256,257,259,260,261,262,258,263,276,299,306,313,268,269,322,340,358,430,266,273,284,290,415,417,270,271,342,360,450,453};
    static final int[] HUES={38,51,338,202,276,6,185,322,226,255,31,15,38,315,210,336,22,25,40,17,117,30,207,28};
    static Color col(int rgb){return new Color(rgb);}
    static Color tint(float hue,float saturation,float brightness){return Color.getHSBColor((hue%360+360)%360/360f,saturation,brightness);}
    static void ellipse(Graphics2D g,double x,double y,double w,double h,Color c){g.setColor(c);g.fill(new Ellipse2D.Double(x,y,w,h));}
    static void sphere(Graphics2D g,double x,double y,double w,double h,Color c){
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x+w*.34,y+h*.24),(float)(Math.max(w,h)*.83),new float[]{0,.36f,.76f,1},new Color[]{Color.WHITE,c.brighter(),c,c.darker().darker()}));
        g.fill(new Ellipse2D.Double(x,y,w,h));
    }
    static void line(Graphics2D g,double x,double y,double x2,double y2,Color c,float width){g.setColor(c);g.setStroke(new BasicStroke(width,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Line2D.Double(x,y,x2,y2));}
    static void shape(Graphics2D g,Color c,double... xy){Path2D p=new Path2D.Double();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.closePath();g.setColor(c);g.fill(p);}
    static void heart(Graphics2D g,double x,double y,double s,Color c){Path2D p=new Path2D.Double();p.moveTo(x,y+s*.6);p.curveTo(x-s*1.0,y-s*.05,x-s*.7,y-s*.85,x,y-s*.36);p.curveTo(x+s*.7,y-s*.85,x+s*1.0,y-s*.05,x,y+s*.6);g.setPaint(new GradientPaint((float)x,(float)(y-s),Color.WHITE,(float)x,(float)(y+s),c));g.fill(p);}
    static void star(Graphics2D g,double x,double y,double s,Color c){Path2D p=new Path2D.Double();for(int i=0;i<8;i++){double a=i*Math.PI/4-Math.PI/2,r=i%2==0?s:s*.25;double px=x+r*Math.cos(a),py=y+r*Math.sin(a);if(i==0)p.moveTo(px,py);else p.lineTo(px,py);}p.closePath();g.setColor(c);g.fill(p);}
    static void crown(Graphics2D g,double x,double y,Color jewel){shape(g,col(0xc88616),x-23,y-13,x-16,y+13,x+16,y+13,x+23,y-13,x+8,y-2,x,y-19,x-8,y-2);shape(g,col(0xffd86a),x-20,y-11,x-13,y+8,x+13,y+8,x+20,y-11,x+7,y-1,x,y-16,x-7,y-1);sphere(g,x-5,y-3,10,10,jewel);}
    static void eye(Graphics2D g,double x,double y,boolean closed,boolean angry){if(closed){g.setColor(col(0x34223d));g.setStroke(new BasicStroke(4,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new QuadCurve2D.Double(x-9,y+2,x,y-6,x+9,y+2));return;}ellipse(g,x-11,y-13,22,26,col(0xfff8ed));sphere(g,x-6,y-7,13,17,col(0x473253));ellipse(g,x-3,y-5,5,5,Color.WHITE);if(angry)line(g,x-10,y-14,x+8,y-8,col(0x54232f),4);}
    static final Color GOLD=col(0xffcf68), BRASS=col(0xb97428), RUBY=col(0xee386f), ICE=col(0x4cd8ff), PURPLE=col(0x9b67ff), INK=col(0x34203e);
    static void round(Graphics2D g,double x,double y,double w,double h,double r,Color c){
        g.setColor(c);g.fill(new RoundRectangle2D.Double(x,y,w,h,r,r));
    }
    static void arc(Graphics2D g,double x,double y,double w,double h,double start,double extent,Color c,float sw){
        g.setColor(c);g.setStroke(new BasicStroke(sw,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));g.draw(new Arc2D.Double(x,y,w,h,start,extent,Arc2D.OPEN));
    }
    static void jewel(Graphics2D g,double x,double y,double s,Color c){
        shape(g,c.darker(),x-s,y-s*.32,x-s*.6,y-s*.78,x+s*.6,y-s*.78,x+s,y-s*.32,x,y+s);
        shape(g,c.brighter(),x-s,y-s*.32,x-s*.6,y-s*.78,x,y-s*.32,x,y+s);
        shape(g,Color.WHITE,x-s*.6,y-s*.78,x+s*.6,y-s*.78,x,y-s*.32);
        shape(g,c,x,y-s*.32,x+s,y-s*.32,x,y+s);
        star(g,x+s*.5,y-s*.5,s*.28,Color.WHITE);
    }
    static void glow(Graphics2D g,double x,double y,double radius,Color c){
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x,y),(float)radius,new float[]{0,.4f,1},new Color[]{new Color(c.getRed(),c.getGreen(),c.getBlue(),110),new Color(c.getRed(),c.getGreen(),c.getBlue(),45),new Color(c.getRed(),c.getGreen(),c.getBlue(),0)}));
        g.fill(new Ellipse2D.Double(x-radius,y-radius,radius*2,radius*2));
    }
    static void sparks(Graphics2D g,double x,double y,double t,int n,double r,Color c){
        for(int k=0;k<n;k++){double u=(t/(2*Math.PI)+k/(double)n)%1,ang=k*2.399963;double d=r*u;star(g,x+d*Math.cos(ang),y+d*Math.sin(ang),2.5+4*(1-u),new Color(c.getRed(),c.getGreen(),c.getBlue(),(int)(230*(1-u))));}
    }
    static void petals(Graphics2D g,double x,double y,double radius,double t,Color c){
        for(int j=0;j<7;j++){Graphics2D p=(Graphics2D)g.create();p.translate(x,y);p.rotate(j*Math.PI*2/7+t*.08);sphere(p,-radius*.36,-radius*.85,radius*.72,radius*1.05,c);p.dispose();}
        sphere(g,x-radius*.27,y-radius*.27,radius*.54,radius*.54,c.darker());star(g,x-2,y-3,radius*.15,Color.WHITE);
    }
    static void note(Graphics2D g,double x,double y,Color c){
        sphere(g,x-7,y-5,14,10,c);line(g,x+6,y,x+6,y-25,c,4);line(g,x+6,y-25,x+17,y-18,c,4);
    }
    static void human(Graphics2D g,double x,double y,double tilt,Color c,boolean dance){
        Graphics2D q=(Graphics2D)g.create();q.translate(x,y);q.rotate(tilt);
        sphere(q,-13,-48,26,26,col(0xf5c59c));round(q,-19,-22,38,42,15,c);
        line(q,-12,13,-17,39,INK,9);line(q,11,13,dance?23:11,39,INK,9);
        line(q,-14,-14,-34,dance?-35:5,c,9);line(q,14,-14,34,dance?3:-28,c,9);
        sphere(q,-38,dance?-40:0,10,10,col(0xf5c59c));sphere(q,29,dance?-2:-33,10,10,col(0xf5c59c));
        q.dispose();
    }
    static void face(Graphics2D g,int a,double t){
        double w=(1+Math.cos(t))/2,b=Math.sin(t),s=Math.sin(t*2);
        Color c=a==2?col(0xf7c75a):a==4?col(0xffd6a4):GOLD;
        g.translate(80+(a==4?3*b:0),80+(a==1?5*s:0));
        g.rotate(a==3?.16*w:a==1?.11*s:0);
        sphere(g,-43,-44,86,88,c);
        if(a==0){crown(g,0,-46-5*w,ICE);star(g,-45,-25,5+5*w,GOLD);star(g,46,-15,4+5*(1-w),ICE);}
        if(a==1){arc(g,-30,-18,24,18,10,160,INK,5);arc(g,6,-18,24,18,10,160,INK,5);ellipse(g,-22,0,44,32,INK);ellipse(g,-14,17,28,10,RUBY);sparks(g,0,0,t,6,57,ICE);}
        else {
            eye(g,-17,-7,(a==3&&w>.35)||(a==0&&w<.08)||a==5&&w>.4,false);eye(g,17,-7,(a==0&&w<.08)||a==5&&w>.4,false);
            if(a==2||a==4){
                arc(g,-23,0,46,29,190,160,INK,4);
                Graphics2D hand=(Graphics2D)g.create();int side=a==2?1:-1;hand.translate(side*43,15);hand.rotate(side*(.5+.35*s));round(hand,-9,-15,18,29,10,col(0xffd0a0));for(int j=0;j<4;j++)round(hand,-10+j*5,-28,5,21,4,col(0xffd0a0));hand.dispose();
                g.setFont(new Font("SansSerif",Font.BOLD,a==2?19:16));g.setColor(a==2?INK:col(0x764363));g.drawString(a==2?"HI":"HELLO",a==2?-12f:-26f,(float)(-52-4*b));
            }
            else if(a==5){heart(g,0,19,13,RUBY);for(int j=0;j<3;j++){double q=(t/(2*Math.PI)+j/3.0)%1;heart(g,18+40*q,18-45*q,5+7*q,RUBY);}}
            else arc(g,-23,0,46,29,190,160,INK,4);
            if(a==3){heart(g,39,-22-9*w,12,RUBY);star(g,46,-40,6+5*w,GOLD);}
        }
    }
    static BufferedImage frame(int id,int idx,int f){
        int a=-1;for(int i=0;i<IDS.length;i++)if(IDS[i]==id){a=i;break;}
        if(a<0)throw new IllegalArgumentException("unlisted sticker "+id);
        double t=2*Math.PI*f/FRAMES,b=Math.sin(t),v=Math.sin(2*t),w=(1+Math.cos(t))/2,u=f/(double)FRAMES;
        BufferedImage im=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=im.createGraphics();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);g.scale(N/160.0,N/160.0);
        // Every case has its own silhouette, props and choreography. No animal portraits.
        switch(a){
        case 0: case 1: case 2: case 3: case 4: case 5: face(g,a,t); break;
        case 6: // faceted ruby heart, pulse and radiating heartbeat
            glow(g,80,80,67,RUBY);heart(g,80,77,49+7*Math.pow(Math.max(0,v),2),RUBY);
            line(g,26,104,57,104,Color.WHITE,3);line(g,57,104,66,88,Color.WHITE,3);line(g,66,88,77,116,Color.WHITE,3);line(g,77,116,87,97,Color.WHITE,3);line(g,87,97,131,97,Color.WHITE,3);sparks(g,80,80,t,8,65,GOLD);break;
        case 7: // glossy lips and three travelling kisses
            glow(g,70,78,55,RUBY);shape(g,col(0xb31043),25,76,47,59,61,65,75,54,108,77,78,98,53,99);
            shape(g,col(0xff638b),25,76,47,59,61,65,75,54,108,77,63,78);arc(g,38,69,59,16,185,170,Color.WHITE,2);
            for(int j=0;j<3;j++){double q=(u+j/3.0)%1;heart(g,84+49*q,61-42*q,6+11*q,RUBY);}break;
        case 8: // opening bouquet, not a character
            for(int j=0;j<5;j++){double x=40+j*20,y=52+11*Math.abs(j-2)-5*b;line(g,80,125,x,y,col(0x229578),5);petals(g,x,y,18+2*w,t,j%2==0?RUBY:col(0xb67cff));}
            shape(g,col(0x673b91),48,85,112,85,84,140,76,140);heart(g,80,112,15,GOLD);break;
        case 9: // letter opens, heart emerges
            round(g,22,66,116,69,10,col(0xe8d2a0));shape(g,col(0xfff0cf),22,68,80,109,138,68);
            round(g,43,32-17*w,74,62,8,col(0xfff7e7));heart(g,80,55-16*w,19,RUBY);
            shape(g,col(0xc6965d),22,134,80,87,138,134);heart(g,80,111,10,RUBY);sparks(g,80,42,t,5,40,GOLD);break;
        case 10: // ring in velvet box
            glow(g,80,62,62,ICE);round(g,24,73,112,66,16,col(0x38194f));round(g,27,67,106,25,11,col(0x70375d));
            g.setColor(GOLD);g.setStroke(new BasicStroke(8));g.draw(new Ellipse2D.Double(59,43-8*w,42,42));
            jewel(g,80,42-8*w,22,ICE);star(g,108,25,8+6*w,Color.WHITE);break;
        case 11: // two moving hands embrace a heart
            heart(g,80,76,39+3*b,RUBY);
            for(int d:new int[]{-1,1}){Graphics2D q=(Graphics2D)g.create();q.translate(80+d*(47-10*w),101);q.rotate(d*.65);round(q,-10,-17,20,43,11,col(0xf5be8d));for(int j=0;j<4;j++)round(q,-11+j*6,-29,6,23,5,col(0xf8d0a5));q.dispose();}
            sparks(g,80,60,t,7,60,GOLD);break;
        case 12: // full-body dancing figure
            glow(g,80,85,61,PURPLE);human(g,80+17*b,82-8*Math.abs(v),.22*v,col(0x3b9ad5),true);
            for(int j=0;j<4;j++)note(g,20+j*37,30+9*Math.sin(t+j),j%2==0?GOLD:ICE);break;
        case 13: // actual two clapping palms
            for(int d:new int[]{-1,1}){Graphics2D q=(Graphics2D)g.create();q.translate(80+d*(20+14*Math.abs(b)),90);q.rotate(d*.42);round(q,-14,-15,28,46,12,col(0xeebd8b));for(int j=0;j<4;j++)round(q,-14+j*8,-39,8,35,6,col(0xf8d0a5));q.dispose();}
            if(Math.abs(b)<.4)star(g,80,47,19,GOLD);break;
        case 14: // DJ deck with moving record and beat bars
            round(g,12,56,136,81,12,col(0x242341));for(int d:new int[]{-1,1}){double x=80+d*39;sphere(g,x-27,63,54,54,col(0x413b73));ellipse(g,x-20,70,40,40,INK);ellipse(g,x-6,84,12,12,RUBY);line(g,x,90,x+18*Math.cos(t),90+18*Math.sin(t),ICE,2);}
            for(int j=0;j<7;j++)round(g,25+j*17,25+11*Math.sin(t+j),9,24-11*Math.sin(t+j),4,j%2==0?ICE:RUBY);break;
        case 15: // guitar and plucked strings
            g.translate(79,88);g.rotate(-.55+.08*b);sphere(g,-31,-17,62,60,col(0xe58b3d));sphere(g,-23,-30,46,40,col(0xc96b35));round(g,-9,-65,18,65,5,BRASS);round(g,-13,-76,26,21,5,GOLD);ellipse(g,-10,-4,20,20,INK);for(int j=0;j<5;j++)line(g,-5+j*2,-70,-5+j*2+Math.sin(t+j),30,Color.WHITE,1);star(g,36,10,7+5*w,ICE);break;
        case 16: // pair of tabla, alternating striking hands
            for(int j=0;j<2;j++){double x=46+j*68;round(g,x-28,64,56,68,21,j==0?BRASS:col(0x929ac0));sphere(g,x-31,54,62,29,col(0xf5e0bc));ellipse(g,x-12,62,24,13,INK);for(int k=0;k<5;k++)line(g,x-21+k*10,84,x-21+k*10,123,GOLD,2);sphere(g,x-11,30+19*Math.max(0,j==0?v:-v),22,17,col(0xf3c398));}break;
        case 17: // manjira cymbals closing and ringing
            for(int d:new int[]{-1,1}){Graphics2D q=(Graphics2D)g.create();q.translate(80+d*(16+22*w),83);q.rotate(d*.62);sphere(q,-25,-36,50,72,GOLD);ellipse(q,-11,-17,22,34,BRASS);sphere(q,-7,-9,14,18,GOLD);q.dispose();}
            if(w<.4){arc(g,24,25,112,112,25,110,GOLD,3);arc(g,24,25,112,112,205,110,ICE,3);}break;
        case 18: // confetti party popper, no beverage depiction
            shape(g,BRASS,26,134,50,62,88,102);shape(g,GOLD,26,134,64,78,88,102);
            for(int j=0;j<18;j++){double q=(u+j*.11)%1,ang=-2.65+j*.14;double x=66+q*78*Math.cos(ang),y=85+q*78*Math.sin(ang)+15*q*q;g.setColor(new Color[]{RUBY,ICE,GOLD,PURPLE}[j%4]);g.fill(new RoundRectangle2D.Double(x,y,5,9,2,2));}break;
        case 19: // raised victory trophy
            g.translate(80,78-8*Math.abs(b));arc(g,-47,-35,43,47,90,180,GOLD,7);arc(g,4,-35,43,47,-90,180,GOLD,7);sphere(g,-29,-42,58,57,GOLD);round(g,-6,8,12,34,5,BRASS);round(g,-30,37,60,13,6,GOLD);star(g,0,-12,15,Color.WHITE);sparks(g,0,0,t,7,56,GOLD);break;
        case 20: // floating jeweled crown
            glow(g,80,70,66,GOLD);g.translate(80,77-9*b);g.scale(1.65,1.65);crown(g,0,0,RUBY);jewel(g,-12,6,6,ICE);jewel(g,12,6,6,ICE);sparks(g,0,0,t,6,38,Color.WHITE);break;
        case 21: // gift box opens and stars rise
            round(g,35,78,90,59,10,PURPLE);round(g,73,79,14,59,3,GOLD);round(g,27,56-18*w,106,24,8,col(0xc37cde));round(g,72,56-18*w,16,24,4,GOLD);heart(g,64,47-18*w,16,RUBY);heart(g,96,47-18*w,16,RUBY);sparks(g,80,58,t,9,60,GOLD);break;
        case 22: // expanding firework flower
            for(int j=0;j<3;j++){double q=(u+j/3.0)%1,x=38+j*42,y=43+(j%2)*41;for(int k=0;k<12;k++){double ang=k*Math.PI/6,rr=7+q*44;Color c=new Color[]{GOLD,ICE,RUBY}[j];line(g,x+(rr-6)*Math.cos(ang),y+(rr-6)*Math.sin(ang),x+rr*Math.cos(ang),y+rr*Math.sin(ang),new Color(c.getRed(),c.getGreen(),c.getBlue(),(int)(255*(1-q))),3);}}break;
        case 23: // ribbon medal swings
            g.translate(80,73);g.rotate(.18*b);shape(g,RUBY,-38,-53,-10,-53,12,-4,-11,7);shape(g,ICE,38,-53,10,-53,-12,-4,11,7);sphere(g,-35,-4,70,70,GOLD);sphere(g,-27,4,54,54,BRASS);star(g,0,31,24,GOLD);break;
        case 24: // crystal wand sweeps an arc
            g.translate(80,84);g.rotate(.55*b);line(g,-25,44,22,-30,BRASS,12);line(g,-25,44,22,-30,GOLD,7);jewel(g,22,-35,23,ICE);for(int j=0;j<7;j++)star(g,35+j*3-7*Math.sin(t+j),-40+j*8,6- j*.45,j%2==0?GOLD:PURPLE);break;
        case 25: // animated flame sculpture, no animal
            glow(g,80,85,67,col(0xff7727));for(int j=0;j<3;j++){double d=6*Math.sin(t+j);shape(g,new Color[]{col(0xbb2335),col(0xff782a),GOLD}[j],27+j*12,117,35+j*12,74,65+j*6+d,25+j*17,79+d,70,111-j*7,47+j*17,132-j*12,114,80,138-j*7);}sparks(g,80,77,t,7,59,GOLD);break;
        case 26: // stained crystal butterfly with articulated wings, abstract not an animal portrait
            glow(g,80,77,57,ICE);for(int d:new int[]{-1,1}){Graphics2D q=(Graphics2D)g.create();q.translate(80,79);q.scale(d*(.52+.48*w),1);sphere(q,5,-51,57,63,ICE);sphere(q,4,8,48,43,PURPLE);jewel(q,30,-20,15,ICE);q.dispose();}round(g,76,48,8,60,5,GOLD);break;
        case 27: // rotating cosmic portal
            glow(g,80,80,73,PURPLE);for(int j=0;j<4;j++){g.setStroke(new BasicStroke(4));g.setColor(new Color[]{ICE,PURPLE,GOLD,RUBY}[j]);g.draw(new Arc2D.Double(22+j*8,22+j*8,116-j*16,116-j*16,Math.toDegrees(t)*(j%2==0?1:-1)+j*50,230,Arc2D.OPEN));}jewel(g,80,80,19+4*w,ICE);break;
        case 28: // lantern sways beneath crescent
            g.translate(80,85);g.rotate(.17*b);line(g,0,-65,0,-35,GOLD,3);glow(g,0,7,58,GOLD);round(g,-28,-33,56,79,14,BRASS);round(g,-19,-25,38,62,9,col(0xffdf8a));for(int j=0;j<3;j++)line(g,-17+j*17,-25,-17+j*17,37,BRASS,3);star(g,0,5,15+5*w,Color.WHITE);break;
        case 29: // sparkling diamond comet, trailing crystals
            double x=40+78*w,y=38+61*(1-w);for(int j=1;j<9;j++){double q=j/9.0;star(g,x-46*q,y+35*q,10*(1-q),new Color(74,216,255,(int)(230*(1-q))));}glow(g,x,y,39,ICE);jewel(g,x,y,25,ICE);star(g,x+15,y-15,8+4*w,GOLD);break;
        default: throw new AssertionError(a);
        }
        g.dispose();return im;
    }
    static IIOMetadataNode node(IIOMetadataNode root,String name){for(int i=0;i<root.getLength();i++)if(root.item(i).getNodeName().equals(name))return (IIOMetadataNode)root.item(i);IIOMetadataNode n=new IIOMetadataNode(name);root.appendChild(n);return n;}
    // Reserve palette index zero exclusively for transparent pixels. The JDK's
    // adaptive GIF palette can otherwise assign an opaque colour to index zero
    // while the metadata declares it transparent (notably sparse fireworks).
    static BufferedImage indexedGifFrame(BufferedImage source){
        byte[] red=new byte[256],green=new byte[256],blue=new byte[256];
        for(int r=0;r<6;r++)for(int g=0;g<6;g++)for(int b=0;b<6;b++){
            int i=1+r*36+g*6+b;red[i]=(byte)(r*51);green[i]=(byte)(g*51);blue[i]=(byte)(b*51);
        }
        IndexColorModel palette=new IndexColorModel(8,256,red,green,blue,0);
        BufferedImage result=new BufferedImage(source.getWidth(),source.getHeight(),BufferedImage.TYPE_BYTE_INDEXED,palette);
        WritableRaster pixels=result.getRaster();
        int visible=0;
        for(int y=0;y<source.getHeight();y++)for(int x=0;x<source.getWidth();x++){
            int argb=source.getRGB(x,y),a=argb>>>24;
            if(a<32)continue;
            int r=(((argb>>>16)&255)+25)/51,g=(((argb>>>8)&255)+25)/51,b=((argb&255)+25)/51;
            pixels.setSample(x,y,0,1+r*36+g*6+b);visible++;
        }
        if(visible<100)throw new AssertionError("Blank GIF source frame: "+visible);
        return result;
    }
    static void write(Path target,int id,int index)throws Exception{
        ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
        try(ImageOutputStream out=ImageIO.createImageOutputStream(target.toFile())){
            writer.setOutput(out);writer.prepareWriteSequence(null);
            for(int f=0;f<FRAMES;f++){
                BufferedImage image=indexedGifFrame(frame(id,index,f));ImageWriteParam param=writer.getDefaultWriteParam();
                IIOMetadata meta=writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(image),param);String format=meta.getNativeMetadataFormatName();IIOMetadataNode root=(IIOMetadataNode)meta.getAsTree(format);
                IIOMetadataNode gce=node(root,"GraphicControlExtension");gce.setAttribute("disposalMethod","restoreToBackgroundColor");gce.setAttribute("userInputFlag","FALSE");gce.setAttribute("transparentColorFlag","TRUE");gce.setAttribute("delayTime","8");gce.setAttribute("transparentColorIndex","0");
                if(f==0){IIOMetadataNode app=node(root,"ApplicationExtensions"),loop=new IIOMetadataNode("ApplicationExtension");loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");loop.setUserObject(new byte[]{1,0,0});app.appendChild(loop);}
                meta.setFromTree(format,root);writer.writeToSequence(new IIOImage(image,null,meta),param);
            }writer.endWriteSequence();
        }finally{writer.dispose();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("output assets directory required");Path out=Paths.get(args[0],"king_gif","emoji");Files.createDirectories(out);
        if(IDS.length!=30)throw new AssertionError("expected 30 original replacements");
        // Clean retired generated GIFs from incremental build output, never source assets.
        try(java.util.stream.Stream<Path> files=Files.list(out)){
            for(Path old:(Iterable<Path>)files::iterator){
                String name=old.getFileName().toString();
                if(name.matches("[0-9]{3}\\.gif")){
                    int id=Integer.parseInt(name.substring(0,3));
                    if(id>=256&&id<454)Files.deleteIfExists(old);
                }
            }
        }
        for(int id:IDS)write(out.resolve(String.format(Locale.ROOT,"%03d.gif",id)),id,id-256);
        System.out.println("Generated "+IDS.length+" original animated KING Plus stickers; IDs 200/201 unchanged.");
    }
}
