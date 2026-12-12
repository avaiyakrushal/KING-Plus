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
    static final int N=144, FRAMES=18;
    static final int[] IDS={256,259,260,261,262,258,263,276,299,306,268,269,322,340,358,266,273,284,290,415,270,271,342,360,450};
    static BufferedImage pet;
    static void heart(Graphics2D g,double x,double y,double s,Color c){Path2D p=new Path2D.Double();p.moveTo(x,y+s*.6);p.curveTo(x-s*1.0,y-s*.05,x-s*.7,y-s*.85,x,y-s*.36);p.curveTo(x+s*.7,y-s*.85,x+s*1.0,y-s*.05,x,y+s*.6);g.setPaint(new GradientPaint((float)x,(float)(y-s),Color.WHITE,(float)x,(float)(y+s),c));g.fill(p);}
    static void star(Graphics2D g,double x,double y,double s,Color c){Path2D p=new Path2D.Double();for(int i=0;i<8;i++){double a=i*Math.PI/4-Math.PI/2,r=i%2==0?s:s*.25;double px=x+r*Math.cos(a),py=y+r*Math.sin(a);if(i==0)p.moveTo(px,py);else p.lineTo(px,py);}p.closePath();g.setColor(c);g.fill(p);}
    static BufferedImage frame(int id,int index,int f){
        IndexColorModel colors=(IndexColorModel)pet.getColorModel();
        if(colors.getTransparentPixel()!=0)throw new IllegalStateException("transparent palette entry must be zero");
        BufferedImage out=new BufferedImage(N,N,BufferedImage.TYPE_BYTE_INDEXED,colors);
        Graphics2D g=out.createGraphics();g.scale(N/192.0,N/192.0);
        double phase=2*Math.PI*f/FRAMES;
        double beat=Math.sin(phase*(1+index%3));
        int x=18+(int)(6*Math.sin(phase)), y=23-(int)(13*Math.abs(beat));
        g.drawImage(pet,x,y,156,156,null);
        for(int i=0;i<4;i++){
            double u=(f/(double)FRAMES+i*.25)%1;
            double px=(i%2==0?19:173)+10*Math.sin(phase+i),py=170-u*148;
            double r=11*Math.sin(Math.PI*u);
            if(index/5==2){
                g.setColor(new Color(0xffc529));
                g.fillOval((int)px-4,(int)py,9,7);g.fillRect((int)px+3,(int)py-12,2,15);
                g.fillRect((int)px+3,(int)py-12,8,3);
            }else if(index%3==2||index==5||index==9)heart(g,px,py,r,Color.RED);
            else star(g,px,py,r,new Color(0xffcf40));
        }
        star(g,x+72+27*Math.sin(phase),y+15,6+5*beat,Color.WHITE);
        g.dispose();return out;
    }
    static IIOMetadataNode node(IIOMetadataNode root,String name){for(int i=0;i<root.getLength();i++)if(root.item(i).getNodeName().equals(name))return (IIOMetadataNode)root.item(i);IIOMetadataNode n=new IIOMetadataNode(name);root.appendChild(n);return n;}
    static void write(Path target,int id,int index)throws Exception{
        ImageWriter writer=ImageIO.getImageWritersByFormatName("gif").next();
        try(ImageOutputStream out=ImageIO.createImageOutputStream(target.toFile())){
            writer.setOutput(out);writer.prepareWriteSequence(null);
            for(int f=0;f<FRAMES;f++){
                BufferedImage image=frame(id,index,f);ImageWriteParam param=writer.getDefaultWriteParam();
                IIOMetadata meta=writer.getDefaultImageMetadata(new ImageTypeSpecifier(image),param);String format=meta.getNativeMetadataFormatName();IIOMetadataNode root=(IIOMetadataNode)meta.getAsTree(format);
                IIOMetadataNode gce=node(root,"GraphicControlExtension");gce.setAttribute("disposalMethod","restoreToBackgroundColor");gce.setAttribute("userInputFlag","FALSE");gce.setAttribute("transparentColorFlag","TRUE");gce.setAttribute("delayTime","12");gce.setAttribute("transparentColorIndex","0");
                if(f==0){IIOMetadataNode app=node(root,"ApplicationExtensions"),loop=new IIOMetadataNode("ApplicationExtension");loop.setAttribute("applicationID","NETSCAPE");loop.setAttribute("authenticationCode","2.0");loop.setUserObject(new byte[]{1,0,0});app.appendChild(loop);}
                meta.setFromTree(format,root);writer.writeToSequence(new IIOImage(image,null,meta),param);
            }writer.endWriteSequence();
        }finally{writer.dispose();}
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("output assets directory required");Path out=Paths.get(args[0],"king_gif","emoji");Files.createDirectories(out);
        if(IDS.length!=25)throw new AssertionError("expected 25 original replacements");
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
        for(int i=0;i<IDS.length;i++){
            pet=ImageIO.read(Paths.get(args[1],String.format(Locale.ROOT,"%02d.png",i)).toFile());
            write(out.resolve(String.format(Locale.ROOT,"%03d.gif",IDS[i])),IDS[i],i);
        }
        System.out.println("Generated "+IDS.length+" original animated KING Plus stickers; IDs 200/201 unchanged.");
    }
}
