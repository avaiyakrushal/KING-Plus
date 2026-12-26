package com.kingplus.social;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;

/** Original KING Plus animated live reactions. All effects render offline. */
public final class LiveEmojiView extends View {
    public static final String[] LABELS={
        "Smile","Laugh","Love","Cry","Wink","Angry","Surprise","Kiss","Cool","Sleep","Celebrate","Blush",
        "Tiger","Lion","Dragon","Crown","Diamond","Rose","Fireworks","Rocket","Unicorn","Panda","Wolf","Cat",
        "Heart Rain","Star Rain","Party Popper","Butterfly","Flame","Lightning","Rainbow","Moon","Sun","Gift","Cake","Music",
        "Clap","Thumbs Up","Victory","Hug","Angel","Devil","Ghost","Skull","Monkey","Bear","Rabbit","Peacock","Swan","Galaxy"
    ,
        "Flying Kiss","Hug Attack","Heart Cannon","Love Shower","Rose Tornado","Wink Blast","Dance Party","Laugh Explosion","Cry Flood","Facepalm","High Five","Air Punch","Clap Storm","Thumb Fire","Rainbow Bridge","Bubble Rain","Selfie Flash","Cute Blush","Sleep Cloud","Flying Panda","Cat Dance","Puppy Jump","Tiger Roar","Dragon Flight","Rocket Ride","Firework Fountain","Meteor Rain","Star Shower","Diamond Fall","Crown Drop","Golden Confetti","Rose Parade","Party Trumpet","Drum Roll","Heartbeat","Magic Spell","Angel Wings","Butterfly Swarm","Disco Ball","Music Jam","Lion Dance","Rainbow Unicorn","Pirate Surprise","Snow Flurry","Lightning Flash","Storm Cloud","Water Splash","Beach Wave","Golden Trophy","Heart Proposal","Level Sparkle","Level Groove","Level Rose Fall","Level Fire Burst","Level Royal Clap","Level Rocket Lift","Level Golden Rain","Level Moonwalk","Level Star Gate","Level Diamond Flight","VIP Night","VIP Dream Car","VIP Kiss Storm","VIP Royal Entry","VIP Golden Dragon","VIP Ocean Palace","VIP Galaxy Portal","VIP Moon Parade","VIP Flying Throne","VIP King Universe",
        "Wink Live","Tongue Out Live","Flying Kiss Live","Guitar Solo","Tabla Beat","Manjira Rhythm","Banjo Jam","DJ Hands Up",
        "Laugh Hard","Joy Tears","Sad Face","Angry Face","Blushing","Sleepy","Cool Shades","Confused","Big Shock","Relief","Mischief","Tongue Tease","Heart Eyes","Kiss","Warm Hug","Finger Heart","Beating Heart","Mended Heart","Love Letter","Soulmates","Proposal Ring","Couple Kiss","Couple Love","Love Shower","Applause","Hello Wave","Peace Sign","High Five","Praying Hands","Thumbs Up","Thumbs Down","OK Sign","Point Up","Point Here","Hand Heart","Fist Bump","Royal Crown","Golden Trophy","Victory Medal","Confetti Pop","Fireworks","Royal Star","Diamond Glow","Party Hat","Birthday Cake","Coin Shower","Fanfare","Royal Lion","Cheering Lion","Laughing Cat","Surprised Panda","Bashful Rabbit","Cool Fox","Sleepy Bear","Playful Puppy","Proud Tiger","Excited Frog","Shy Deer","Dancing Penguin","Happy Monkey","Singing Mic","Dance King","DJ Beat","Guitar Strum","Tabla Taal","Manjira Taal","Banjo Tune","Drum Roll Live","Disco Spin","Music Notes","Dance Step","Crowd Cheer",
        "Crown Chameleon","Sapphire Rose Angel","Royal Heart Hug","Royal Flying Kiss","Royal Hand Heart","Royal Sweet Gaze","Royal Giggle","Royal Thumbs Up","Royal Selfie","Royal Namaste","Royal Celebration","Golden Shy Glow","Wink Comet","Surprise Lightning","Nervous Orbit","Blush Meteor","Silent Seal","Dream Bubble","Purr Bounce","Ruby Rage","Flame Cheer","Tongue Twister","Golden Grin","Rolling Laugh","Blue Sigh","Neon Shades","Tear Comet","Victory Giggle","Sea Breeze","Think Galaxy","Zen Halo","Tiny Whistle","Skeptic Spark","Sleepy Droplet","Midnight Snooze","Thermometer Panic","Crystal Tear","Royal Grin","Sunshine Laugh","Warrior Cheer","Laugh Splash","Confused Burst","Secret Whisper","Hypno Orbit","Storm Cry","Midnight Pearl","Ghost Gem","Impact Stars","Grumpy Thunder","Whoa Portal","Tired Yawn","Pink Surprise","Brilliant Smile","Side Eye Spark","Tiny Kiss","Cozy Pout",
        "Honey Wink","Crystal Laugh","Rose Kitten","Spotty Prince","Corgi Crush","Beagle Boo","Snow Puff","Lion Laugh","Sun Cool","Sun Sleep","Gift Fox","Sun Blush","DJ Penguin","Guitar Teddy","Violet Dragon","Starlight Unicorn","Sun Gift","Pink Trumpet","Lion Smile","Lion Laugh","Snow Tiger","Lion Tears","Lion Wink","Lion Angry","Lion Surprise","Lion Kiss","Lion Cool","Lion Sleep","Frog Kiss","Lion Blush","Lion Dance","Lion Applause","Lion Magic","Lion Fire","Rainbow Wings","Lion Victory","Kitten Smile","Kitten Laugh","Kitten Love","Kitten Tears","Kitten Wink","Kitten Angry","Kitten Surprise","Panda Wave","Kitten Cool","Kitten Sleep","Kitten Cheer","Kitten Blush","Kitten Dance","Kitten Applause","Lilac Hug","Kitten Fire","Kitten Gift","Kitten Victory","Panda Smile","Panda Laugh","Panda Love","Heart Embrace","Panda Wink","Panda Angry","Panda Surprise","Panda Kiss","Panda Cool","Panda Sleep","Panda Cheer","Panda Blush","Drum Monkey","Panda Applause","Panda Magic","Panda Fire","Panda Gift","Panda Victory","Bunny Smile","Bunny Laugh","Bunny Love","Bunny Tears","Bunny Wink","Bunny Angry","Bunny Surprise","Bunny Kiss","Bunny Cool","Bunny Sleep","Bunny Cheer","Bunny Blush","Ballet Bunny","Bunny Applause","Crystal Butterfly","Bunny Fire","Bunny Gift","Bunny Victory","Fox Smile","Fox Laugh","Fox Love","Fox Tears","Fox Wink","Fox Angry","Fox Surprise","Fox Kiss","Fox Cool","Fox Sleep","Fox Cheer","Fox Blush","Golden Singer","Fox Applause","Acorn King","Fox Fire","Fox Gift","Fox Victory","Bear Smile","Bear Laugh","Bear Love","Bear Tears","Bear Wink","Bear Angry","Bear Surprise","Bear Kiss","Bear Cool","Bear Sleep","Bear Cheer","Bear Blush","Bear Dance","Bear Applause","Bear Magic","Bear Fire","Bear Gift","Bear Victory","Koala Smile","Koala Laugh","Koala Love","Koala Tears","Koala Wink","Koala Angry","Koala Surprise","Koala Kiss","Koala Cool","Koala Sleep","Koala Cheer","Koala Blush","Koala Dance","Koala Applause","Koala Magic","Koala Fire","Koala Gift","Koala Victory","Tiger Smile","Tiger Laugh","Tiger Love","Tiger Tears","Tiger Wink","Tiger Angry","Tiger Surprise","Tiger Kiss","Tiger Cool","Tiger Sleep","Tiger Cheer","Tiger Blush","Tiger Dance","Tiger Applause","Tiger Magic","Ocean Owl","Tiger Gift","Golden Medal","Frog Smile","Frog Laugh","Frog Love","Frog Tears","Frog Wink","Frog Angry","Frog Surprise","Frog Kiss","Frog Cool","Frog Sleep","Frog Cheer","Frog Blush","Manjira Chime","Frog Applause","Frog Magic","Frog Fire","Frog Gift","Frog Victory","Fairy Smile","Fairy Laugh","Fairy Love","Fairy Tears","Fairy Wink","Fairy Angry","Fairy Surprise","Fairy Kiss","Fairy Cool","Fairy Sleep","Fairy Cheer","Fairy Blush","Fairy Dance","Fairy Applause","Leopard Hello","Fairy Fire","Fairy Gift","Diamond Comet"
    };
    private static final String[] ICONS={
        "😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️",
        "🐯","🦁","🐉","👑","💎","🌹","🎆","🚀","🦄","🐼","🐺","🐱",
        "💖","⭐","🎉","🦋","🔥","⚡","🌈","🌙","☀️","🎁","🎂","🎵",
        "👏","👍","✌️","🤗","😇","😈","👻","💀","🐵","🐻","🐰","🦚","🦢","🌌"
    ,
        "💋","🤗","💖","💞","🌹","😉","💃","🤣","😭","🤦","🙌","👊","👏","👍","🌈","🫧","📸","🥰","💤","🐼","🐱","🐶","🐯","🐉","🚀","🎆","☄️","🌠","💎","👑","🎊","🌹","🎺","🥁","💓","🪄","🪽","🦋","🪩","🎵","🦁","🦄","🏴‍☠️","❄️","⚡","🌩️","💦","🌊","🏆","💍","✨","🕺","🌹","🔥","👏","🚀","🪙","🌙","🌌","💎","🌃","🏎️","💋","👑","🐲","🏰","🌌","🌙","🪑","✨",
        "😜","😛","😘","🎸","🪘","🪇","🪕","🎧",
        "😂","😹","😢","😠","🥰","😴","😎","😕","😱","😌","😏","😜","😍","😘","🤗","🫰","💓","❤️‍🩹","💌","💞","💍","💏","💑","💕","👏","👋","✌️","🙌","🙏","👍","👎","👌","☝️","👆","🫶","👊","👑","🏆","🥇","🎊","🎆","⭐","💎","🥳","🎂","🪙","🎺","🦁","🦁","😹","🐼","🐰","🦊","🐻","🐶","🐯","🐸","🦌","🐧","🐵","🎤","🕺","🎧","🎸","🪘","🔔","🪕","🥁","🪩","🎶","👟","🙌",
        "🦎","💙","💗","😘","🫶","🥰","🤭","👍","📸","🙏","🎉","☺️","😉","😲","😬","😳","🤐","😪","😸","😡","🔥","😛","😁","🤣","😔","😎","😢","😆","🤢","🤔","😌","😗","🤨","🥱","😴","🤒","😢","😀","😄","💪","😂","😵","🤫","😵‍💫","😭","⚫","💀","💫","😒","😮","🥱","😯","😁","🙄","😙","🥺",
        "😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️","😊","😂","😍","😭","😉","😡","😲","😘","😎","😴","🥳","☺️","💃","👏","✨","🔥","🎁","✌️"
    };
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int expression;
    private boolean picker336;
    LiveEmojiView iconOnly336(){
        picker336=true;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        return this;
    }
    private final long duration;
    private long started;
    private boolean attached;
    private KingGifArt gifArt;
    private boolean gifChecked;
    private KingRoyalFaces321 face321;
    private boolean checked321;
    private int ticket324;
    private boolean visible324,requested324;
    private android.graphics.drawable.Drawable hd324;
    private final android.graphics.Rect bounds324=new android.graphics.Rect();
    private final android.view.ViewTreeObserver.OnScrollChangedListener scroll324=this::visibility324;
    private boolean royal324(){return duration>=0&&KingPartyGifCatalog158.isFace(expression);}
    private void visibility324(){
        if(!attached||!royal324())return;
        boolean now=getWindowVisibility()==VISIBLE&&isShown()&&getLocalVisibleRect(bounds324);
        if(now==visible324)return;
        visible324=now;
        if(hd324!=null){
            android.graphics.drawable.Animatable loop=(android.graphics.drawable.Animatable)hd324;
            if(now)loop.start();else loop.stop();
        }
        if(now)invalidate();
    }
    void install324(int ticket,android.graphics.drawable.Drawable d){
        if(!attached||ticket!=ticket324||d==null)return;
        hd324=d;d.setCallback(this);face321=null;
        if(visible324)((android.graphics.drawable.Animatable)d).start();
        invalidate();
    }
    @Override protected boolean verifyDrawable(android.graphics.drawable.Drawable d){
        return d==hd324||super.verifyDrawable(d);
    }
    @Override public void onVisibilityAggregated(boolean visible){
        super.onVisibilityAggregated(visible);
        if(attached)visibility324();
    }

    public LiveEmojiView(Context context,int expression,long duration){
        super(context);
        this.expression=Math.max(0,Math.min(LABELS.length-1,expression));
        this.duration=duration>0&&KingPartyGifCatalog158.isFace(this.expression)?0:duration;
        setContentDescription("Animated "+LABELS[this.expression]);
        // No per-view software bitmap layer: native memory protection.
    }
    public static int parse(String token){
        if(token==null||!token.startsWith("[live:")||!token.endsWith("]")||token.length()>11)return -1;
        try{int n=Integer.parseInt(token.substring(6,token.length()-1));return n>=0&&n<LABELS.length&&token.equals(token(n))?n:-1;}catch(NumberFormatException e){return -1;}
    }
    public static String token(int id){return "[live:"+Math.max(0,Math.min(LABELS.length-1,id))+"]";}
    @Override protected void onAttachedToWindow(){super.onAttachedToWindow();attached=true;started=SystemClock.uptimeMillis();
        if(royal324())getViewTreeObserver().addOnScrollChangedListener(scroll324);
        invalidate();}
    @Override protected void onDetachedFromWindow(){attached=false;
        if(royal324()&&getViewTreeObserver().isAlive())getViewTreeObserver().removeOnScrollChangedListener(scroll324);
        ticket324++;requested324=false;visible324=false;
        if(hd324!=null){
            ((android.graphics.drawable.Animatable)hd324).stop();
            hd324.setCallback(null);hd324=null;
        }
        face321=null;checked321=false;super.onDetachedFromWindow();}
    private void color(int c){paint.setShader(null);paint.setStyle(Paint.Style.FILL);paint.setColor(c);}
    private void oval(Canvas c,float l,float t,float r,float b,int color){color(color);c.drawOval(l,t,r,b,paint);}
    private void arc(Canvas c,float l,float t,float r,float b,float start,float sweep,int color,float stroke){color(color);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(stroke);paint.setStrokeCap(Paint.Cap.ROUND);c.drawArc(l,t,r,b,start,sweep,false,paint);paint.setStyle(Paint.Style.FILL);}
    private void heart(Canvas c,float x,float y,float size){color(0xfff34570);Path p=new Path();p.moveTo(x,y+size*.8f);p.cubicTo(x-size*1.3f,y,x-size*.65f,y-size,x,y-size*.35f);p.cubicTo(x+size*.65f,y-size,x+size*1.3f,y,x,y+size*.8f);c.drawPath(p,paint);}

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        if(royal324()&&attached){
            visibility324();
            if(!visible324)return;
            if(!requested324&&android.os.Build.VERSION.SDK_INT>=28){
                requested324=true;
                KingExpression324.load(this,expression,++ticket324,Math.max(getWidth(),getHeight()));
            }
            if(hd324!=null){
                int side=Math.min(getWidth(),getHeight()),left=(getWidth()-side)/2,top=(getHeight()-side)/2;
                hd324.setBounds(left,top,left+side,top+side);hd324.draw(c);return;
            }
        }
        long elapsed=SystemClock.uptimeMillis()-started;
        boolean staticPreview=duration<0;
        boolean running=!staticPreview&&(duration==0||elapsed<duration);
        float t=staticPreview?0f:(running?elapsed/1000f:0f);
        drawFrame(c,t);
        if(running&&attached&&getWindowVisibility()==VISIBLE&&isShown())
            postInvalidateDelayed(royal324()?50:33);
    }

    // Deterministic frame rendering is also used by the real Android preview test.
    private KingGifArt left236,right236;
    private KingPair341 pair341;
    void drawFrame(Canvas c,float t){
        if(!checked321){
            checked321=true;
            if(KingPartyGifCatalog158.isFace(expression))face321=KingRoyalFaces321.load(getContext(),expression);
        }
        if(face321!=null){face321.draw(c,getWidth(),getHeight(),t);return;}
        if(KingPartyGifCatalog158.isFace(expression)&&expression!=36&&expression!=24){
            int kind=expression;
            switch(expression){
                case 40:kind=0;break;case 41:kind=5;break;case 224:kind=3;break;
                case 232:kind=11;break;case 207:kind=0;break;case 214:kind=6;break;
                case 221:kind=4;break;case 233:kind=9;break;
            }
            drawFace(c,t,kind);return;
        }
        if(expression>=202&&expression<=204){
            if(pair341==null)pair341=new KingPair341(getContext());
            if(pair341.draw(c,expression-202,getWidth(),getHeight(),t))return;
            if(left236==null)left236=KingGifArt.emoji(getContext(),expression==202?200:expression==203?7:40);
            if(right236==null)right236=KingGifArt.emoji(getContext(),expression==202?201:expression==203?2:41);
            float side=Math.min(getWidth(),getHeight()),x=getWidth()/2f,y=getHeight()/2f;
            float beat=(float)Math.sin(t*(expression-198)),gap=side*(.21f+.045f*beat);
            if(left236!=null)left236.draw(c,x-gap,y+side*.08f,side*.58f,(long)(t*1000),1f);
            if(right236!=null)right236.draw(c,x+gap,y+side*.08f,side*.58f,(long)(t*1000),1f);
            paint.setStyle(Paint.Style.FILL);paint.setTextAlign(Paint.Align.CENTER);
            paint.setColor(0xffff3979);paint.setTextSize(side*(.23f+beat*.045f));
            c.drawText("♥",x,y-side*.18f,paint);return;
        }
        if(!gifChecked){gifChecked=true;gifArt=KingGifArt.emoji(getContext(),expression);}
        if(gifArt!=null){
            float size=Math.min(getWidth(),getHeight()),cx=getWidth()/2f,cy=getHeight()/2f;
            if(duration>=0&&size>0&&!KingPartyGifCatalog158.isFace(expression)){
                float cycle=(t%1.25f)/1.25f;
                paint.setShader(new RadialGradient(cx,cy,size*.48f,new int[]{0x55ffd76a,0x22ff9cce,0x00000000},null,Shader.TileMode.CLAMP));
                paint.setStyle(Paint.Style.FILL);c.drawCircle(cx,cy,size*.48f,paint);paint.setShader(null);
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,size*.018f));
                paint.setColor(Color.argb((int)(110*(1-cycle)),255,218,120));
                c.drawCircle(cx,cy,size*(.32f+.15f*cycle),paint);paint.setStyle(Paint.Style.FILL);
            }
            if(gifArt.draw(c,cx,cy,size*.94f,(long)(t*1000f),1f))return;
        }
        int face=faceKind();
        if(expression>=175&&expression<=187)drawAnimalPortrait(c,t,expression-175);
        else if(face>=0)drawFace(c,t,face);
        else if(expression>=120&&expression<=122)drawSpecialFace(c,t);
        else if(expression>=123&&expression<=127)drawMusicAction(c,t);
        else if(expression<50)drawLiveIcon(c,t);
        else drawAction993(c,t);
    }

    // Keep existing reaction IDs stable for messages and remote room events.
    private int faceKind(){
        if(expression<12)return expression;
        String icon=ICONS[expression];
        switch(icon){
            case "😂": case "🤣": case "😹": return 1;
            case "😭": case "😢": return 3;
            case "😍": return 2;
            case "😉": return 4;
            case "😡": case "😠": return 5;
            case "😱": case "😲": return 6;
            case "😘": return 7;
            case "😎": return 8;
            case "😴": case "💤": return 9;
            case "🥳": return 10;
            case "🥰": case "☺️": return 11;
            default:return -1;
        }
    }

    private void drawFace(Canvas c,float t,int expression){
        float wave=(float)Math.sin(t*6.2);float blink=1f-.92f*Math.max(0f,1f-Math.abs(t%3.2f-2.95f)/.16f);
        c.save();float scale=Math.min(getWidth(),getHeight())/100f;c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);c.translate(0,wave*(expression==1?4.5f:1.8f));if(expression==1||expression==5)c.rotate(wave*5);c.translate(-50,-50);
        paint.setStyle(Paint.Style.FILL);paint.setShader(new RadialGradient(35,25,70,this.expression==224?new int[]{0xffefffff,0xff78ddff,0xff4383dc,0xff29479c}:expression==5?new int[]{0xffffdc82,0xffff7940,0xffc62d12}:new int[]{0xfffffff0,0xffffdf35,0xffffa000,0xffd86b00},null,Shader.TileMode.CLAMP));c.drawCircle(50,49,37,paint);paint.setShader(null);
        oval(c,27,17,53,25,0x80ffffff);
        int dark=0xff48200b;float eyeH=6*blink;
        if(this.expression==224){
            arc(c,26,33,45,45,8,164,dark,3);
            arc(c,55,33,74,45,8,164,dark,3);
            arc(c,26,20,43,30,15,120,dark,2);
            arc(c,57,20,74,30,45,120,dark,2);
        }else if(expression==2){heart(c,36,40,10);heart(c,64,40,10);}
        else if(expression==8){oval(c,23,32,47,48,0xff252635);oval(c,53,32,77,48,0xff252635);color(dark);paint.setStrokeWidth(4);c.drawLine(44,37,56,37,paint);}
        else if(expression==9||(expression==1&&t%1.8f>.25f)){arc(c,26,33,44,44,190,160,dark,3);arc(c,56,33,74,44,190,160,dark,3);}
        else{
            glossyEye(c,36,40,blink,wave);
            if(expression==4)arc(c,56,33,73,44,10,160,dark,3);
            else glossyEye(c,64,40,blink,-wave);
        }
        if(expression==5){color(dark);paint.setStrokeWidth(4);c.drawLine(27,25,43,30,paint);c.drawLine(57,30,73,25,paint);arc(c,36,56,64,72,195,150,dark,3);}
        else if(expression==6||expression==9)oval(c,43,56,57,73+wave*2,dark);
        else if(expression==7){heart(c,51,63,7);float f=(t%1.5f)/1.5f;heart(c,69+f*13,51-f*20,4+f*4);}
        else if(this.expression==224){
            float breath=(t%1.6f)/1.6f;
            oval(c,47,55,58,62+wave*2,dark);
            int mist=Color.argb((int)(230*(1-breath)),245,254,255);
            for(int i=0;i<3;i++){
                float x=61+25*breath+i*5,y=60+9*breath-(i%2)*4,r=3+6*breath;
                oval(c,x-r,y-r,x+r,y+r,mist);
            }
        }else if(expression==3){arc(c,34,60,66,76,195,150,dark,3);float drop=(t%0.8f)/.8f;oval(c,27,45+drop*22,34,55+drop*22,0xff54cafa);oval(c,66,45+((drop+.5f)%1)*22,73,55+((drop+.5f)%1)*22,0xff54cafa);}
        else if(expression==1){float bottom=76+wave*3;Path mouth=new Path();mouth.moveTo(25,50);mouth.quadTo(50,57,75,50);mouth.cubicTo(72,bottom,28,bottom,25,50);mouth.close();color(0xff4b1007);c.drawPath(mouth,paint);c.save();c.clipPath(mouth);oval(c,34,64,66,82,0xfff54d49);oval(c,41,65,57,72,0x66ffaaaa);c.restore();}
        else arc(c,32,47,68,71,8,165,dark,3.5f);
        if(this.expression!=224&&expression!=2&&expression!=8&&expression!=9&&expression!=1){if(blink>.4f){oval(c,33,35,36,38,Color.WHITE);if(expression!=4)oval(c,61,35,64,38,Color.WHITE);}}
        if(expression==11||expression==0){oval(c,22,49,36,55,0x80fa6c65);oval(c,64,49,78,55,0x80fa6c65);}
        if(expression==10){for(int i=0;i<9;i++){float f=(t*.6f+i*.12f)%1;color(i%2==0?0xfffa61a7:0xff57caff);c.drawRect(7+i*10,5+f*85,10+i*10,10+f*85,paint);}}
        if(expression==9){color(0xff727ad5);paint.setTextSize(14);paint.setFakeBoldText(true);c.drawText("Z",75,25-wave*4,paint);paint.setFakeBoldText(false);}
        if(expression==2){float f=(t%1.7f)/1.7f;heart(c,14,45-f*28,3+f*3);heart(c,86,51-f*32,4+f*2);}
        // Royal face artwork, with individually moving hands and polished highlights.
        if(this.expression==40){paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);paint.setColor(0xffffb600);
            c.drawOval(27,6+wave,73,14+wave,paint);paint.setStyle(Paint.Style.FILL);}
        else if(this.expression==41){for(int x:new int[]{25,75})oval(c,x-4,8,x+4,25,0xff822089);}
        else drawFaceCrown(c,50,16,wave);
        if(this.expression==232){
            arc(c,24,21-wave,45,32-wave,195,135,dark,3);
            arc(c,56,20,76,30,20,133,dark,3);
        }
        if(this.expression==221)oval(c,49,63,61,78+4*wave,0xffff417a);
        if(this.expression==233)oval(c,72,20+wave,80,34+wave,0xff47bbff);
        if(this.expression==214)for(int j=-2;j<=2;j++)oval(c,48+j*5,25,51+j*5,29,0xff632021);
        if(this.expression==207)oval(c,18,46+wave,29,65+wave,0xffffd357);
        if(expression==0||expression==1||expression==2||expression==3||expression==5||expression==6||expression==7||expression==11){
            float y=expression==3||expression==6||expression==11?64:77;
            drawFaceHand(c,17,y-wave*4, -1,expression);
            drawFaceHand(c,83,y+wave*4,1,expression);
        }
        c.restore();
    }

    private void glossyEye(Canvas c,float x,float y,float blink,float glance){
        float h=10*blink;
        if(h<2){arc(c,x-8,y-2,x+8,y+3,8,164,0xff512607,2.5f);return;}
        oval(c,x-8,y-h,x+8,y+h,0xff6d360c);
        oval(c,x-7,y-h+1,x+7,y+h-1,0xfffff6df);
        float pupil=x+glance*1.2f;
        paint.setShader(new RadialGradient(pupil-2,y-3,7,
            new int[]{0xffa2652c,0xff47240e,0xff100b0c},null,Shader.TileMode.CLAMP));
        c.drawOval(pupil-5.6f,y-h*.79f,pupil+5.6f,y+h*.79f,paint);paint.setShader(null);
        oval(c,pupil-4,y-h*.57f,pupil-.5f,y-h*.14f,Color.WHITE);
        oval(c,pupil+1,y+h*.20f,pupil+3,y+h*.42f,0x99ffffff);
    }

    private void drawFaceCrown(Canvas c,float x,float y,float wave){
        c.save();c.rotate(wave*4,x,y);c.translate(x,y);
        Path crown=new Path();crown.moveTo(-19,7);crown.lineTo(-22,-8);crown.lineTo(-10,-2);
        crown.lineTo(0,-15);crown.lineTo(10,-2);crown.lineTo(22,-8);crown.lineTo(19,7);crown.close();
        color(0xff774009);c.drawPath(crown,paint);
        paint.setShader(new android.graphics.LinearGradient(0,-15,0,8,
            new int[]{0xfffff4b4,0xffefb322,0xffa96205},null,Shader.TileMode.CLAMP));
        c.drawPath(crown,paint);paint.setShader(null);
        for(int i=-1;i<=1;i++){color(0xffffe7a1);c.drawCircle(i*21,i==0?-15:-8,2.6f,paint);}
        Path jewel=new Path();jewel.moveTo(0,-6);jewel.lineTo(5,0);jewel.lineTo(0,6);jewel.lineTo(-5,0);jewel.close();
        color(0xff6e269e);c.drawPath(jewel,paint);color(0xffe8c2ff);c.drawCircle(-1,-2,1.6f,paint);
        c.restore();
    }

    private void drawFaceHand(Canvas c,float x,float y,int side,int mood){
        c.save();c.translate(x,y);c.rotate(side*(mood==0?12:24));c.scale(side,1);
        paint.setShader(new RadialGradient(-3,-5,15,new int[]{0xfffff0b1,0xffffc24a,0xffce790f},null,Shader.TileMode.CLAMP));
        c.drawRoundRect(-9,-7,9,10,7,7,paint);paint.setShader(null);
        if(mood==0||mood==7||mood==6){
            paint.setShader(new RadialGradient(-5,-11,12,new int[]{0xffffefb5,0xffffc44c,0xffd48214},null,Shader.TileMode.CLAMP));
            c.drawRoundRect(-11,-17,-3,4,4,4,paint);paint.setShader(null);
        }else{
            for(int i=0;i<3;i++)oval(c,-8+i*5,-10,-2+i*5,-1,0xffffd76a);
        }
        arc(c,-6,-1,8,7,8,110,0x88b67016,1.3f);c.restore();
    }

    // Original vector portraits: no platform emoji glyphs for the animal pack.
    // Keep the existing wire IDs 175..187 and animate independent facial parts.
    private void drawAnimalPortrait(Canvas c,float t,int kind){
        float s=Math.min(getWidth(),getHeight())/100f;
        if(s<=0)return;
        c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(s,s);
        float bounce=(float)Math.sin(t*5.5f+kind*.19f);
        c.translate(0,bounce*2.4f);
        int[] fur={0xffe5a04d,0xfff4b944,0xffe28d61,0xfff4f3eb,0xfff1d9dc,
            0xffe67d38,0xff9e6948,0xffc9905e,0xffffad38,0xff75ce75,0xffb78054,0xff49546c,0xffa9683e};
        int[] shade={0xff90451c,0xffb5681b,0xffa54e31,0xff9c9faa,0xffbe849c,
            0xffae421c,0xff613e2b,0xff815133,0xffbf5918,0xff2c8d55,0xff805032,0xff25293c,0xff663822};
        int coat=fur[kind],deep=shade[kind],ink=0xff392421;
        float earTilt=(float)Math.sin(t*4.1f)*8;
        if(kind==0||kind==1){
            for(int i=0;i<12;i++){double a=i*Math.PI/6;float x=(float)Math.cos(a)*32,y=(float)Math.sin(a)*31;
                paint.setShader(new RadialGradient(x-3,y-5,17,new int[]{0xffffc36b,deep},null,Shader.TileMode.CLAMP));c.drawCircle(x,y,15,paint);paint.setShader(null);}
        }
        for(int side=-1;side<=1;side+=2){
            c.save();c.rotate(side*earTilt,side*24,-25);
            if(kind==4){oval(c,side*24-8,-48,side*24+8,-12,coat);oval(c,side*24-4,-43,side*24+4,-17,0xffec97af);}
            else if(kind==2||kind==5||kind==8){
                Path ear=new Path();ear.moveTo(side*10,-20);ear.lineTo(side*29,-44);ear.lineTo(side*39,-15);ear.close();color(deep);c.drawPath(ear,paint);
                Path inside=new Path();inside.moveTo(side*18,-20);inside.lineTo(side*28,-35);inside.lineTo(side*32,-19);inside.close();color(0xfff3b2a2);c.drawPath(inside,paint);
            }else if(kind==9){oval(c,side*21-12,-37,side*21+12,-12,coat);}
            else if(kind==7){oval(c,side*34-10,-24,side*34+10,14,deep);}
            else if(kind==11){/* penguin has no external ears */}
            else{oval(c,side*27-11,-35,side*27+11,-12,deep);oval(c,side*27-6,-30,side*27+6,-17,coat);}
            c.restore();
        }
        if(kind==10){color(0xff83583a);paint.setStrokeWidth(4);paint.setStrokeCap(Paint.Cap.ROUND);for(int side=-1;side<=1;side+=2){c.drawLine(side*14,-24,side*20,-46,paint);c.drawLine(side*18,-36,side*29,-42,paint);c.drawLine(side*19,-39,side*14,-47,paint);}}
        paint.setShader(new RadialGradient(-12,-18,56,new int[]{0xfffff8df,coat,deep},new float[]{0,.57f,1},Shader.TileMode.CLAMP));
        c.drawOval(-35,-31,35,34,paint);paint.setShader(null);
        if(kind==3||kind==11){oval(c,-27,-23,27,27,0xfff6f4e9);if(kind==3){oval(c,-24,-14,-7,9,0xff34343d);oval(c,7,-14,24,9,0xff34343d);}}
        if(kind==8){color(deep);paint.setStrokeWidth(4);for(int i=0;i<3;i++){float y=-20+i*7;c.drawLine(-29,y,-21,y+3,paint);c.drawLine(29,y,21,y+3,paint);}c.drawLine(0,-27,0,-17,paint);}
        if(kind==5||kind==12){oval(c,-26,-10,26,29,kind==5?0xffffe5c7:0xffefb77c);}
        if(kind==9){oval(c,-31,-24,-9,0,0xffa6e99e);oval(c,9,-24,31,0,0xffa6e99e);}
        float blink=1f-.92f*Math.max(0f,1f-Math.abs((t+kind*.12f)%2.8f-2.55f)/.17f);
        if(kind==6)blink*=.44f;
        for(int side=-1;side<=1;side+=2){
            float x=side*13,y=-4,h=7*blink;
            if(kind==1&&side==1){arc(c,x-8,y-4,x+8,y+6,8,165,ink,2.5f);}
            else if(kind==4){oval(c,x-5,y-h,x+5,y+h,ink);}
            else if(kind==2){arc(c,x-8,y-6,x+8,y+5,190,160,ink,3);}
            else{oval(c,x-7,y-h-1,x+7,y+h+1,Color.WHITE);oval(c,x-4,y-h,x+4,y+h,ink);}
            if(blink>.5f&&kind!=1&&kind!=2)oval(c,x-2,y-3,x,y-1,Color.WHITE);
        }
        if(kind==11){
            Path beak=new Path();beak.moveTo(-9,7);beak.lineTo(9,7);beak.lineTo(0,18+bounce*2);beak.close();color(0xffffbc40);c.drawPath(beak,paint);
        }else{
            oval(c,-15,4,15,22,kind==9?0xffb8ef9d:0xffffe5c4);oval(c,-5,5,5,12,ink);
            if(kind==1||kind==2||kind==7||kind==9||kind==12){oval(c,-10,13,10,20+Math.max(0,bounce)*5,ink);oval(c,-6,17,6,20+Math.max(0,bounce)*4,0xffef7793);}
            else if(kind==3)oval(c,-4,16,4,22+Math.max(0,bounce)*2,ink);
            else arc(c,-11,11,11,24,10,160,ink,2.4f);
        }
        if(kind==4||kind==10){oval(c,-27,5,-18,11,0x99f988a0);oval(c,18,5,27,11,0x99f988a0);}
        if(kind==2||kind==5||kind==8){color(ink);paint.setStrokeWidth(1.3f);for(int j=0;j<2;j++){c.drawLine(-16,12+j*4,-31,10+j*6,paint);c.drawLine(16,12+j*4,31,10+j*6,paint);}}
        if(kind==1||kind==7||kind==11||kind==12){for(int side=-1;side<=1;side+=2){float y=27+side*bounce*7;oval(c,side*29-8,y-8,side*29+8,y+8,coat);}}
        c.restore();
    }

    private void drawSpecialFace(Canvas c,float t){
        int kind=expression-120;
        float scale=Math.min(getWidth(),getHeight())/100f;
        c.save();c.translate(getWidth()/2f,getHeight()/2f);c.scale(scale,scale);c.translate(-50,-50);
        paint.setShader(new RadialGradient(35,28,66,new int[]{0xfffff3a0,0xffffce3c,0xffe89408},null,Shader.TileMode.CLAMP));
        c.drawCircle(50,50,38,paint);paint.setShader(null);paint.setStyle(Paint.Style.FILL);
        int dark=0xff65400c;
        if(kind==0){
            arc(c,29,34,44,45,190,155,dark,3);oval(c,58,35,72,47,dark);
            arc(c,34,51,67,74,10,155,dark,4);
            if((t%3.0f)>2.7f)oval(c,58,35,72,36,dark);
        }else if(kind==1){
            float tongue=(float)Math.sin(t*8f);
            oval(c,30,34,43,46,dark);oval(c,57,34,70,46,dark);
            oval(c,39,53,63,73,dark);oval(c,45,63,58,78+Math.max(0,tongue)*5,0xfff36a8f);
            arc(c,45,66,58,82,5,165,0xffa9325b,2);
        }else{
            arc(c,28,35,45,47,190,155,dark,3);arc(c,56,35,73,47,190,155,dark,3);
            oval(c,43,55,57,63,0xff8e451a);
            float f=(t%1.4f)/1.4f;heart(c,72-f*22,48-f*18,5+f*4);
            heart(c,24+f*15,55-f*22,3+f*3);
        }
        c.restore();
    }

    private void drawMusicAction(Canvas c,float t){
        int kind=expression-123;float w=getWidth(),h=getHeight();
        if(w<=0||h<=0)return;
        float scale=Math.min(w,h)/100f,beat=(float)Math.sin(t*9.0f);
        c.save();c.translate(w/2f,h/2f);c.scale(scale,scale);c.translate(-50,-50);
        // A small crowned performer with independently moving arms and hands.
        paint.setStyle(Paint.Style.FILL);paint.setColor(0xff7a36b2);c.drawRoundRect(31,43,69,91,12,12,paint);
        paint.setColor(0xffffca40);c.drawCircle(50,28,19,paint);
        paint.setColor(0xff4d2b68);c.drawCircle(43,27,2.3f,paint);c.drawCircle(57,27,2.3f,paint);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(3);paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xff4d2b68);
        c.drawArc(43,31,57,40,15,150,false,paint);paint.setStyle(Paint.Style.FILL);
        Path crown=new Path();crown.moveTo(37,14);crown.lineTo(39,5);crown.lineTo(46,11);crown.lineTo(51,3);crown.lineTo(56,11);crown.lineTo(63,5);crown.lineTo(64,15);crown.close();paint.setColor(0xffffd253);c.drawPath(crown,paint);
        float leftX=kind==4?27+beat*9:39+beat*7, leftY=kind==4?48:57-beat*5;
        float rightX=kind==4?73-beat*9:61-beat*7, rightY=kind==4?48:57+beat*5;
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(7);paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xffffc94b);
        c.drawLine(34,52,leftX,leftY,paint);c.drawLine(66,52,rightX,rightY,paint);paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xffffe2a1);c.drawCircle(leftX,leftY,5,paint);c.drawCircle(rightX,rightY,5,paint);
        if(kind==1){
            paint.setColor(0xff8d4f30);c.drawOval(39,65,49,76,paint);c.drawOval(52,65,63,76,paint);
            paint.setColor(0xffffd176);c.drawCircle(44,69,2,paint);c.drawCircle(57,69,2,paint);
            c.drawCircle(leftX,65+Math.max(0,beat)*5,3,paint);c.drawCircle(rightX,65-Math.min(0,beat)*5,3,paint);
        }else if(kind==2){
            c.save();c.rotate(beat*24,45,70);paint.setColor(0xffffd85b);c.drawOval(39,65,50,71,paint);c.restore();
            c.save();c.rotate(-beat*24,57,70);c.drawOval(51,65,62,71,paint);c.restore();
            paint.setColor(0xff9e67d9);c.drawCircle(44,68,2,paint);c.drawCircle(57,68,2,paint);
        }else{
            paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(kind==4?23:29);paint.setColor(Color.WHITE);
            paint.setShadowLayer(3,0,1,0xff8c4bd3);
            String instrument=kind==0?"🎸":kind==3?"🪕":"🎧";c.drawText(instrument,50,78,paint);paint.clearShadowLayer();
            if(kind==0||kind==3){
                paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(2);paint.setColor(0xfffff0c2);
                c.drawLine(43,69,57,69,paint);c.drawLine(43,72,57,72,paint);paint.setStyle(Paint.Style.FILL);
            }
        }
        paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(8);paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));paint.setColor(Color.WHITE);
        if(!picker336)c.drawText(LABELS[expression],50,98,paint);paint.setTypeface(Typeface.DEFAULT);
        c.restore();
    }

    private void drawLiveIcon(Canvas c,float t){
        int w=getWidth(),h=getHeight();if(w<=0||h<=0)return;
        float cx=w*.5f,cy=h*.50f;float min=Math.min(w,h);
        int[] accents={0xffffb300,0xffff5a72,0xff67d6ff,0xffbd73ff,0xffffd84d,0xff70e5a5};
        int accent=accents[(expression-12)%accents.length];
        float pulse=1f+.10f*(float)Math.sin(t*5.2f);
        paint.setShader(new RadialGradient(cx,cy,min*.52f,new int[]{withAlpha(accent,115),Color.TRANSPARENT},null,Shader.TileMode.CLAMP));c.drawCircle(cx,cy,min*.52f,paint);paint.setShader(null);
        paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(2f,min*.025f));paint.setColor(withAlpha(accent,185));
        for(int ring=0;ring<3;ring++){float rr=min*(.24f+.10f*ring)+min*.025f*(float)Math.sin(t*4+ring);c.drawCircle(cx,cy,rr,paint);}paint.setStyle(Paint.Style.FILL);
        c.save();c.translate(cx,cy);c.rotate((float)Math.sin(t*2.8f)*4f);c.scale(pulse,pulse);paint.setTextAlign(Paint.Align.CENTER);paint.setTextSize(min*.50f);paint.setColor(Color.WHITE);String icon=expression>=0&&expression<ICONS.length?ICONS[expression]:"✨";c.drawText(icon,0,-(paint.ascent()+paint.descent())/2f,paint);c.restore();
        paint.setTextSize(min*.105f);paint.setTextAlign(Paint.Align.CENTER);paint.setColor(Color.WHITE);paint.setFakeBoldText(true);if(!picker336)c.drawText(LABELS[expression],cx,Math.min(h-min*.05f,cy+min*.40f),paint);paint.setFakeBoldText(false);
        String particle=expression==12?"🐾":expression==18?"✨":expression==24?"💖":expression==25?"⭐":expression==28?"🔥":expression==29?"⚡":expression==49?"✦":"•";
        paint.setTextSize(min*.12f);
        for(int i=0;i<10;i++){
            float phase=(t*.22f+i*.103f)%1f;float a=(float)(Math.PI*2*(i/10f)+t*.30f);float rr=min*(.22f+.36f*phase);float x=cx+(float)Math.cos(a)*rr;float y=cy+(float)Math.sin(a)*rr-phase*min*.16f;paint.setAlpha((int)(230*(1f-phase)));paint.setColor(i%2==0?Color.WHITE:accent);c.drawText(particle,x,y,paint);
        }
        paint.setAlpha(255);
    }
    private void drawAction993(Canvas c,float time){
        float w=getWidth(),h=getHeight();
        if(w<1||h<1)return;
        float cx=w*.5f,cy=h*.5f,size=Math.min(w,h);
        int type=(expression-50)%8;
        int[] hues={0xfff861bf,0xffffc45e,0xff5deafa,0xffb58bff,
            0xff77eab4,0xffff7777,0xff8eb9ff,0xffffe199};
        int hue=hues[(expression-50)%hues.length];
        float beat=(float)Math.sin(time*5.3f),slide=(float)Math.sin(time*3.0f);
        float radius=size*(.18f+.022f*beat);
        color(withAlpha(hue,65));c.drawCircle(cx,cy,radius*2.4f,paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(2f,size*.016f));
        paint.setColor(withAlpha(hue,205));
        for(int i=0;i<2;i++)c.drawCircle(cx,cy,radius*(1.5f+i*.5f+.11f*slide),paint);
        paint.setStyle(Paint.Style.FILL);
        c.save();
        c.translate(cx+(type==0||type==4?slide*size*.23f:0),
                    cy+(type==1||type==2||type==6?beat*size*.10f:0));
        if(type==3||type==7)c.rotate(slide*14);
        if(type==5)c.rotate(time*25);
        float zoom=1f+.14f*(float)Math.sin(time*4.1);
        c.scale(zoom,zoom);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(size*.43f);
        paint.setTypeface(Typeface.DEFAULT);
        paint.setColor(Color.WHITE);
        paint.setShadowLayer(Math.max(1,size*.035f),0,size*.02f,hue);
        c.drawText(ICONS[expression],0,-(paint.ascent()+paint.descent())/2,paint);
        paint.clearShadowLayer();c.restore();
        String trail=type==0?"💋":type==1?"💞":type==2?"✨":type==3?"🌹":
                     type==4?"⚡":type==5?"⭐":type==6?"💎":"🎊";
        paint.setTextSize(size*.10f);
        for(int i=0;i<13;i++){
            float phase=(time*.37f+i*.079f)%1f;
            double angle=i*2.39996+time*.48;
            float r=size*(.14f+.4f*phase);
            float x=cx+(float)Math.cos(angle)*r;
            float y=cy+(float)Math.sin(angle)*r-phase*size*.21f;
            paint.setColor(withAlpha(i%2==0?hue:0xffffffff,(int)(235*(1f-phase))));
            c.drawText(i%3==0?trail:"✦",x,y,paint);
        }
        paint.setColor(Color.WHITE);paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(Math.max(11,size*.064f));
        paint.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        if(!picker336)c.drawText(LABELS[expression],cx,h*.88f,paint);
        if(expression>=110&&expression<120){
            paint.setColor(0xffffd58c);
            if(!picker336)c.drawText("VIP PREVIEW",cx,h*.13f,paint);
        }
    }

    private static int withAlpha(int color,int alpha){return (color&0x00ffffff)|(Math.max(0,Math.min(255,alpha))<<24);}
}
