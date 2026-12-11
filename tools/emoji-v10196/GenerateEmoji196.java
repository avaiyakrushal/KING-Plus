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
    static final int N=144, FRAMES=16;
    static final int[] IDS={256,257,258,259,260,263,279,280,284,286,287,291,296,299,301,304,305,308,311,313,317,319,322,323,328,332,334,338,342,344,350,351,354,358,360,361,366,367,373,377,380,381,382,385,389,391,393,395,405,406,410,412,415,417,419,424,426,430,431,432,438,443,446,450,452,453};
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
    static int action(int id,int index){return index%18;}
    static BufferedImage frame(int id,int idx,int f){
        double t=2*Math.PI*f/FRAMES, bounce=Math.sin(t), swing=Math.sin(t*2), wave=(1+Math.cos(t))/2;
        int[] speciesMap={0,1,2,3,4,5,6,7,8,9,13};
        int species=speciesMap[idx/18], a=action(id,idx);
        float hue=(HUES[idx/18]+a*3.7f)%360;
        // Distinct family silhouettes and individual action palettes. Scale the original 160-unit drawing space.

        Color base=tint(hue,.66f,.96f),accent=tint(hue+65,.57f,1),dark=col(0x33213d),pink=col(0xff649e);
        BufferedImage im=new BufferedImage(N,N,BufferedImage.TYPE_INT_ARGB);Graphics2D g=im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
        g.scale(N/160.0,N/160.0);
        for(int k=0;k<7;k++){double angle=t*(a==9?.5:1)+k*2*Math.PI/7+idx*.13,rx=55+5*Math.sin(t+k);double x=80+Math.cos(angle)*rx,y=80+Math.sin(angle)*rx;double s=3+3*(1+Math.sin(t+k));Color particle=k%2==0?accent:col(0xffd66d);if(a==2||a==7||a==11)heart(g,x,y,s, pink);else if(a==3)ellipse(g,x,y,s*.8,s*1.4,col(0x5fd8ff));else star(g,x,y,s,particle);}
        // Purpose-built choreography: no generic bouncing portrait for every reaction.
        double dx=0,dy=0,rotation=0,sx=1,sy=1;
        switch(a){
            case 0: dy=2*bounce; break;
            case 1: rotation=.12*swing; sy=1+.12*Math.abs(swing); break;
            case 2: sx=sy=1+.10*wave; break;
            case 3: dy=3*Math.abs(swing); rotation=-.08; break;
            case 4: rotation=.18*wave; dx=4*wave; break;
            case 5: dx=6*Math.sin(t*4); rotation=.10*swing; break;
            case 6: dy=-12*Math.max(0,bounce); sx=1-.09*wave;sy=1+.12*wave;break;
            case 7: dx=6*wave;rotation=-.15*wave;sx=1-.08*wave;break;
            case 8: rotation=.10*bounce;break;
            case 9: rotation=.13;dy=4*wave;sy=1-.08*wave;break;
            case 10: dy=-13*Math.abs(bounce);rotation=.12*swing;break;
            case 11: rotation=.11*bounce;sx=sy=.95+.05*wave;break;
            case 12: dx=16*bounce;dy=-8*Math.abs(swing);rotation=.27*swing;break;
            case 13: dy=2*swing;sx=1+.04*swing;break;
            case 14: rotation=.17*bounce;dy=-4*wave;break;
            case 15: dx=3*Math.sin(t*5);dy=-7*wave;break;
            case 16: dy=-3*wave;rotation=.08*bounce;break;
            case 17: dy=-10*Math.max(0,bounce);sx=sy=1+.07*wave;break;
        }
        g.translate(80+dx,83+dy);g.rotate(rotation);g.scale(sx,sy);
        if(species==1){for(int j=0;j<12;j++){double q=j*Math.PI/6; sphere(g,-13+Math.cos(q)*41,-13+Math.sin(q)*38,26,26,base.darker());}}
        if(species==2||species==5||species==8){shape(g,base.darker(),-44,-15,-49,-58,-13,-39);shape(g,base.darker(),44,-15,49,-58,13,-39);shape(g,accent,-40,-28,-43,-47,-23,-36);shape(g,accent,40,-28,43,-47,23,-36);}
        if(species==4||species==10){sphere(g,-35,-67,21,56,base);sphere(g,14,-67,21,56,base);ellipse(g,-30,-59,10,35,pink);ellipse(g,19,-59,10,35,pink);}
        if(species==3||species==6||species==7||species==12){sphere(g,-51,-43,29,35,species==3?dark:base.darker());sphere(g,22,-43,29,35,species==3?dark:base.darker());}
        if(species==9){sphere(g,-39,-45,36,34,base);sphere(g,3,-45,36,34,base);}
        if(species==13||species==11){for(int side:new int[]{-1,1}){Graphics2D wing=(Graphics2D)g.create();wing.scale(side,1);wing.rotate(.24*swing,35,10);sphere(wing,32,-12,31,48,accent);wing.dispose();}}
        sphere(g,-45,-42,90,84,species==3?col(0xdedcea):base);
        if(species==3){ellipse(g,-34,-17,30,31,dark);ellipse(g,4,-17,30,31,dark);}
        if(species==5||species==7||species==8||species==12){sphere(g,-27,0,54,34,tint(hue,.19f,1));}
        if(species==8){for(int side:new int[]{-1,1}){line(g,side*39,-19,side*25,-12,dark,4);line(g,side*41,-4,side*28,0,dark,4);}}
        if(species==11)ellipse(g,-32,-17,64,51,col(0xfff5e7));
        boolean blink=f==8||f==9,closed=a==9||a==1&&wave>.6;
        if(a==2){heart(g,-19,-5,14,pink);heart(g,19,-5,14,pink);}else if(a==8){ellipse(g,-34,-14,30,23,dark);ellipse(g,4,-14,30,23,dark);line(g,-4,-8,4,-8,dark,4);line(g,-28,-10,-16,-10,accent,2);line(g,10,-10,22,-10,accent,2);}else{eye(g,-18,-6,blink||closed||a==4&&wave>.25,a==5);eye(g,18,-6,blink||closed,a==5);}
        ellipse(g,-37,8,17,8,new Color(255,104,150,170));ellipse(g,20,8,17,8,new Color(255,104,150,170));
        if(a==6||a==9||a==3){ellipse(g,-9,12,18,12+6*wave,dark);}else if(a==7){heart(g,0,18,9,pink);}else if(a==5){line(g,-11,19,11,17,dark,4);}else{g.setColor(dark);g.fill(new Arc2D.Double(-17,4,34,25+5*wave,180,180,Arc2D.PIE));ellipse(g,-9,17+3*wave,18,6,pink);}
        if(species==11)shape(g,col(0xffb32e),-9,4,9,4,0,13);
        if(a==3){for(int side:new int[]{-1,1})sphere(g,side*21-3,8+19*wave,7,13,col(0x52ccff));}
        if(a==10||idx>=24&&idx%4==0)crown(g,0,-47,accent);
        else if(a==9){ellipse(g,-8,-54,16,13,accent);star(g,28,-47,7,col(0xffe778));}
        else if(idx>=24&&idx%4==1){heart(g,30,-35,11,pink);}
        else if(idx>=24&&idx%4==2){sphere(g,-8,-53,16,16,accent);star(g,0,-45,7,col(0xfff6c9));}
        else if(idx>=24&&idx%4==3){shape(g,accent,-17,-43,-6,-55,0,-42,6,-55,17,-43,6,-37,-6,-37);}
        // Animated arms have separate gestures rather than identical waving paws.
        for(int side:new int[]{-1,1}){
            double hx=side*37,hy=24;
            if(a==1){hx=side*27;hy=12+3*swing;}
            else if(a==2){hx=side*(30-15*wave);hy=28;}
            else if(a==3){hx=side*22;hy=5+3*wave;}
            else if(a==4&&side==1){hx=43;hy=-8-9*wave;}
            else if(a==5){hx=side*(40+5*swing);hy=21-7*wave;}
            else if(a==6){hx=side*44;hy=-17-5*wave;}
            else if(a==7&&side==1){hx=10+34*wave;hy=15-18*wave;}
            else if(a==8){hx=side*36;hy=29;}
            else if(a==9){hx=side*27;hy=29;}
            else if(a==10){hx=side*43;hy=-22-8*wave;}
            else if(a==11){hx=side*22;hy=10;}
            else if(a==12){hx=side*44;hy=11+side*20*swing;}
            else if(a==13){continue;} // separate clapping palms below
            else if(a==14){hx=side*35;hy=24-8*side*wave;}
            else if(a==15){hx=side*42;hy=10;}
            else if(a==16){hx=side*23;hy=31;}
            else if(a==17){hx=side*27;hy=29;}
            line(g,side*32,22,hx,hy,base.darker(),10);
            sphere(g,hx-9,hy-7,18,15,base);
        }
        if(a==7)for(int k=0;k<3;k++){double u=(f/(double)FRAMES+k/3.0)%1;heart(g,12+42*u,15-45*u,5+6*u,pink);}
        if(a==9){g.setFont(new Font("SansSerif",Font.BOLD,15));g.setColor(accent);g.drawString("Z",35,(int)(-25-15*wave));}
        if(a==5){for(int k=0;k<3;k++)line(g,-40+k*7,-43,-45+k*7,-50,col(0xff693e),3);}
        if(a==12){sphere(g,-30,35,19,12,base);sphere(g,11,35+7*swing,19,12,base);}
        if(a==6)for(int side:new int[]{-1,1})star(g,side*49,-22,5+5*wave,accent);
        if(a==2||a==7)heart(g,0,34+7*bounce,17,pink);else if(a==10)star(g,0,35,12+3*wave,col(0xffe15e));
        if(a==12){for(int k=0;k<3;k++){double x=-26+k*26,y=40+5*Math.sin(t+k);ellipse(g,x,y,9,7,accent);line(g,x+8,y+3,x+8,y-14,dark,3);line(g,x+8,y-14,x+17,y-10,accent,3);}}
        if(a==13){double gap=3+12*wave;sphere(g,-gap-15,21,16,20,accent);sphere(g,gap-1,21,16,20,accent);if(gap<9)star(g,0,19,12,col(0xffe994));}
        if(a==14){line(g,34,34,55,-19,dark,5);star(g,55,-19,10+4*wave,accent);for(int k=0;k<4;k++)star(g,30+k*7,-30-k*3,3+2*wave,col(0xfff0ab));}
        if(a==15){for(int k=0;k<5;k++){double x=-36+k*18,y=40-8*wave;shape(g,col(0xe74717),x-7,y+7,x-12,y-6,x,y-23-9*Math.sin(t+k),x+10,y-6,x+6,y+7);shape(g,col(0xffdc4a),x-4,y+7,x,y-9-3*bounce,x+5,y+7);}}
        if(a==16){g.setColor(accent);g.fill(new RoundRectangle2D.Double(-22,17,44,30,8,8));g.setColor(col(0xffce64));g.fillRect(-4,17,8,30);g.fillRect(-22,29,44,6);heart(g,-8,13,9,pink);heart(g,8,13,9,pink);}
        if(a==17){sphere(g,-14,16,28,27,col(0xe6ae29));star(g,0,30,9,col(0xfff1b4));for(int k=0;k<3;k++)star(g,-25+k*25,-48-5*wave,7,col(0xffdf71));}
        g.dispose();return im;
    }
    static IIOMetadataNode node(IIOMetadataNode root,String name){for(int i=0;i<root.getLength();i++)if(root.item(i).getNodeName().equals(name))return (IIOMetadataNode)root.item(i);IIOMetadataNode n=new IIOMetadataNode(name);root.appendChild(n);return n;}
    static void write(Path target,int id,int index)throws Exception{
        ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
        try(ImageOutputStream out=ImageIO.createImageOutputStream(target.toFile())){
            writer.setOutput(out);writer.prepareWriteSequence(null);
            for(int f=0;f<FRAMES;f++){
                BufferedImage image=frame(id,index,f);ImageWriteParam param=writer.getDefaultWriteParam();
                IIOMetadata meta=writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(image),param);String format=meta.getNativeMetadataFormatName();IIOMetadataNode root=(IIOMetadataNode)meta.getAsTree(format);
                IIOMetadataNode gce=node(root,"GraphicControlExtension");gce.setAttribute("disposalMethod","restoreToBackgroundColor");gce.setAttribute("userInputFlag","FALSE");gce.setAttribute("transparentColorFlag","TRUE");gce.setAttribute("delayTime","9");gce.setAttribute("transparentColorIndex","0");
                if(f==0){IIOMetadataNode app=node(root,"ApplicationExtensions"),loop=new IIOMetadataNode("ApplicationExtension");loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");loop.setUserObject(new byte[]{1,0,0});app.appendChild(loop);}
                meta.setFromTree(format,root);writer.writeToSequence(new IIOImage(image,null,meta),param);
            }writer.endWriteSequence();
        }finally{writer.dispose();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=1)throw new IllegalArgumentException("output assets directory required");Path out=Paths.get(args[0],"king_gif","emoji");Files.createDirectories(out);
        if(IDS.length!=66)throw new AssertionError("expected 66 curated replacements");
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
