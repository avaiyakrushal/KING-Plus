package com.kingplus.social;

import android.app.AlertDialog;
import android.widget.*;
import android.view.*;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import com.google.firebase.firestore.*;
import java.util.*;
import java.util.function.*;

final class KingRounds364 {
    private final PartyActivity a;
    private final FirebaseFirestore db;
    private final String uid;
    private final DocumentReference room;
    private final BooleanSupplier live,moderator,owner;

    private final Supplier<Map<String,String>> seats;
    private final List<ListenerRegistration> watches=new ArrayList<>();
    private final Handler main=new Handler(Looper.getMainLooper());
    private AlertDialog sheet;
    private LinearLayout box;
    private int epoch;
    private String round="";
    private int scoreGeneration366;
    private String mode364="pk";
    private long start,end;
    private Map<String,String> players=new LinkedHashMap<>();
    private List<DocumentSnapshot> events,away;
    private TextView clock,board;
    private LinearLayout buttons;
    private boolean busy;
    private Runnable pulse;
    KingRounds364(PartyActivity a,FirebaseFirestore db,String id,String uid,BooleanSupplier live,
            BooleanSupplier moderator,BooleanSupplier owner,Supplier<Map<String,String>> seats){
        this.a=a;this.db=db;this.uid=uid;this.live=live;this.moderator=moderator;this.owner=owner;
        this.seats=seats;room=db.collection("live_rooms").document(id);
    }
    private int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
    private void note(String s){if(live.getAsBoolean())Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
    private boolean ok(int e){return epoch==e&&live.getAsBoolean()&&sheet!=null&&sheet.isShowing();}
    private void stop(){
        epoch++;for(ListenerRegistration w:watches)w.remove();watches.clear();
        main.removeCallbacksAndMessages(null);pulse=null;busy=false;
    }
    void close(){stop();if(sheet!=null){sheet.setOnDismissListener(null);sheet.dismiss();sheet=null;}}
    private TextView label(String s,int size,int color){
        TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setTextColor(color);
        v.setPadding(dp(8),dp(6),dp(8),dp(6));v.setGravity(Gravity.CENTER);box.addView(v);return v;
    }
    private void open(String title){
        close();ScrollView sc=new ScrollView(a);box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(15),dp(16),dp(15),dp(16));box.setBackgroundColor(0xff151c2b);sc.addView(box);
        label(title,21,0xffffd489);clock=label("Connecting…",15,0xff80e5ca);board=label("",16,Color.WHITE);
        buttons=new LinearLayout(a);buttons.setOrientation(LinearLayout.VERTICAL);box.addView(buttons);
        sheet=new AlertDialog.Builder(a).setView(sc).setNegativeButton("Close",null).create();
        int e=epoch;sheet.setOnDismissListener(d->{if(epoch==e)stop();});sheet.show();
    }
    private void action(String text,Runnable run){
        Button b=new Button(a);b.setAllCaps(false);b.setText(text);b.setTextSize(15);b.setTextColor(Color.WHITE);
        android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();
        shape.setCornerRadius(dp(14));shape.setColor(0xff29536a);b.setBackground(shape);
        int e=epoch;b.setOnClickListener(v->{if(ok(e)&&!busy&&v.isAttachedToWindow())run.run();});
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(7);buttons.addView(b,lp);
    }
    private void failed(int e){if(ok(e)){busy=false;note("Room changed or unavailable. Reopen to check the latest status.");}}
    static long ms(Object t){return t instanceof com.google.firebase.Timestamp?((com.google.firebase.Timestamp)t).toDate().getTime():0;}
    static String s(Object v){return v instanceof String?(String)v:"";}
    static long num(Object v){return v instanceof Long?(Long)v:0;}
    static String left(long n){long t=Math.max(0,(n+999)/1000);return String.format(Locale.US,"%02d:%02d",t/60,t%60);}
    private void timer(Runnable r){
        int e=epoch;
        pulse=new Runnable(){public void run(){if(!ok(e)||pulse!=this)return;r.run();if(System.currentTimeMillis()<end)main.postDelayed(this,500);}};
        pulse.run();
    }
    private DocumentReference setting(String key){return room.collection("room_settings").document(key);}
    private void header(String title){buttons.removeAllViews();clock.setText(title);board.setText("");}
    void show(String mode){
        mode364=mode;open(mode.equals("bomb")?"Pass the Bomb":mode.equals("fruit")?"Crazy Fruits":mode.equals("tower")?"Divine Tower • Treasure Hunt":"Diamond & Gift Vote");
        int e=epoch;
        watches.add(setting(mode).addSnapshotListener(MetadataChanges.INCLUDE,(doc,err)->{
            if(!ok(e))return;
            if(err!=null||doc==null){header("Room access unavailable");return;}
            if(doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
            while(watches.size()>1)watches.remove(watches.size()-1).remove();
            scoreGeneration366++;pulse=null;busy=false;events=null;away=null;
            round=s(doc.get("round"));start=ms(doc.get("start"));end=start+num(doc.get("seconds"))*1000;
            long stopped=ms(doc.get("stop"));if(stopped>0)end=Math.min(end,stopped);
            players.clear();Object raw=doc.get("players");
            if(raw instanceof Map)for(Map.Entry<?,?> pair:((Map<?,?>)raw).entrySet())
                if(!s(pair.getKey()).isEmpty())players.put(s(pair.getKey()),s(pair.getValue()));
            if(round.isEmpty()||start==0){header("Waiting for the host");startButtons(mode);return;}
            String id=round;
            header("Loading live results…");
            watchEvents(room,false,id,()->render(mode,s(doc.get("metric"))));
            timer(()->{if(events==null)return;clock.setText(System.currentTimeMillis()<end?"Live  "+left(end-System.currentTimeMillis()):"Final result");
                if(System.currentTimeMillis()>=end&&events!=null)render(mode,s(doc.get("metric")));});
        }));
    }
    private void startButtons(String mode){
        if(!moderator.getAsBoolean())return;
        if(mode.equals("vote")){
            board.append("\nOnly confirmed paid gifts to candidates count. Diamond Vote counts their diamond value. Gift Vote counts units. No separate debit.");
            for(String metric:new String[]{"Diamond","Gift"})action("Start "+metric+" Vote",()->{
                int e=epoch;
                new AlertDialog.Builder(a).setTitle(metric+" Vote • seated candidates")
                    .setItems(new String[]{"1 minute","3 minutes","5 minutes"},(d,i)->{if(ok(e))begin(mode,metric,new int[]{60,180,300}[i]);}).show();
            });
        }else action("Start new round",()->begin(mode,"",mode.equals("bomb")?30:60));
    }
    private void begin(String mode,String metric,int seconds){
        Map<String,String> roster=seats.get();
        if((mode.equals("bomb")||mode.equals("vote"))&&roster.size()<2){note("At least two seated members are required");return;}
        Map<String,Object> m=new HashMap<>();m.put("round",UUID.randomUUID().toString());m.put("start",FieldValue.serverTimestamp());
        m.put("players",roster);m.put("metric",metric);m.put("seconds",seconds);
        updateRound(mode,m,false);
    }
    private void updateRound(String mode,Map<String,Object> data,boolean stop){
        final String expected=round;final int e=epoch;DocumentReference ref=setting(mode);busy=true;
        db.runTransaction(tx->{DocumentSnapshot doc=tx.get(ref);
            if((stop&&ms(doc.get("stop"))>0)||!expected.equals(s(doc.get("round")))||(!stop&&ms(doc.get("stop"))==0&&ms(doc.get("start"))+num(doc.get("seconds"))*1000>System.currentTimeMillis())||!live.getAsBoolean()||!moderator.getAsBoolean())throw new IllegalStateException();
            if(stop)tx.update(ref,"stop",FieldValue.serverTimestamp());else tx.set(ref,data);
            return null;
        }).addOnFailureListener(x->failed(e));
    }
    private void watchEvents(DocumentReference source,boolean rival,String id,Runnable redraw){
        int e=epoch;
        final int generation=scoreGeneration366;
        boolean scored="vote".equals(mode364)||"pk".equals(mode364);
        Query q=scored?source.collection("events").whereGreaterThanOrEqualTo("createdAt",new Date(start))
            .whereLessThan("createdAt",new Date(end)).orderBy("createdAt").limit(3001)
            :source.collection("events").whereEqualTo("round",id).limit(3001);
        watches.add(q.addSnapshotListener(MetadataChanges.INCLUDE,(snap,error)->{
            if(!ok(e)||generation!=scoreGeneration366||!id.equals(round))return;
            if(error!=null||snap==null||snap.getMetadata().isFromCache()||snap.size()>3000){
                header(error!=null?"Room scores unavailable":snap!=null&&snap.size()>3000?"Round exceeds 3,000 events":"Waiting for server");
                if(rival)away=null;else events=null;return;
            }
            List<DocumentSnapshot> rows=new ArrayList<>();
            for(DocumentSnapshot doc:snap){
                if(doc.getMetadata().hasPendingWrites())continue;
                long at=ms(doc.get("createdAt"));
                if(at<start||at>=end)continue;
                if(scored?paid(doc,true)>0:"party364".equals(doc.get("type")))rows.add(doc);
            }
            if(!scored)rows.sort((one,two)->{
                int cmp=Long.compare(ms(one.get("createdAt")),ms(two.get("createdAt")));
                return cmp==0?one.getId().compareTo(two.getId()):cmp;
            });
            if(rival)away=rows;else events=rows;
            if(!"pk".equals(mode364))clock.setText(System.currentTimeMillis()<end?"Live  "+left(end-System.currentTimeMillis()):"Final result");
            redraw.run();
        }));
    }
    static long points(boolean diamond,long value,long qty,boolean free){
        return free||value<=0||qty<=0?0:(diamond?value:qty);
    }
    private long paid(DocumentSnapshot d,boolean diamond){
        if(!"gift".equals(d.get("type"))||!d.getId().equals(d.get("giftId"))||!Boolean.FALSE.equals(d.get("freeGift")))return 0;
        return points(diamond,num(d.get("giftValue")),num(d.get("giftQty")),false);
    }
    private void choose365(String target,String metric){
        final int e=epoch;final String id=round;
        int[] indexes={9,1,4,0,6,5};
        String[] labels=new String[indexes.length];
        for(int i=0;i<indexes.length;i++){
            int index=indexes[i],cost=KingGiftCatalog10064.COSTS[index];
            labels[i]=KingGiftCatalog10064.NAMES[index]+"  ·  "+cost+" diamonds  ·  "+("Diamond".equals(metric)?cost:1)+" votes";
        }
        new AlertDialog.Builder(a).setTitle(metric+" Vote • "+players.get(target)).setItems(labels,(dlg,pos)->{
            if(!ok(e)||!id.equals(round)||busy)return;
            int index=indexes[pos],cost=KingGiftCatalog10064.COSTS[index];
            String item=KingGiftCatalog10064.NAMES[index];
            new AlertDialog.Builder(a).setTitle("Confirm "+cost+" diamonds")
                .setMessage("Send 1 "+item+" to "+players.get(target)+"?\n\n"+("Diamond".equals(metric)?cost:1)+" votes if received before the round ends. Late gifts still cost diamonds. No extra vote charge.")
                .setNegativeButton("Cancel",null).setPositiveButton("Send gift",(d,w)->{
                    if(!ok(e)||!id.equals(round)||busy||events==null||!seats.get().containsKey(target)||System.currentTimeMillis()+5000>=end){
                        note("Round closing or candidate unavailable");return;
                    }
                    busy=true;
                    setting("vote").get(Source.SERVER).addOnSuccessListener(current->{
                        if(!ok(e))return;
                        if(!id.equals(round)||!id.equals(current.get("round"))||current.get("stop")!=null||
                            !metric.equals(current.get("metric"))||!seats.get().containsKey(target)||System.currentTimeMillis()+5000>=end){
                            busy=false;note("Vote changed. No gift sent.");return;
                        }
                        KingGiftPurchase10064.send(a,room.getId(),target,item,1,cost,(accepted,message)->{
                            if(ok(e)){busy=false;note(message);}
                        });
                    }).addOnFailureListener(error->failed(e));
                }).show();
        }).setNegativeButton("Cancel",null).show();
    }
    static boolean validMove365(String expected,String actual,long turn,long expectedTurn,long at,long start,long end){
        return expected!=null&&expected.equals(actual)&&turn==expectedTurn&&at>=start&&at<end;
    }

    private void render(String mode,String metric){
        if(events==null)return;buttons.removeAllViews();
        boolean active=System.currentTimeMillis()<end;
        if(mode.equals("vote")){
            Map<String,Long> totals=new HashMap<>();
            for(DocumentSnapshot d:events){
                String dest=s(d.get("targetUid"));if(!players.containsKey(dest)||dest.equals(d.get("actorUid")))continue;
                totals.put(dest,totals.getOrDefault(dest,0L)+paid(d,"Diamond".equals(metric)));
            }
            List<String> ids=new ArrayList<>(players.keySet());Collections.sort(ids,(x,y)->Long.compare(totals.getOrDefault(y,0L),totals.getOrDefault(x,0L)));
            StringBuilder lines=new StringBuilder(metric+" Vote\n");
            if(!active&&!ids.isEmpty()){
                long top=totals.getOrDefault(ids.get(0),0L);
                lines.append(top==0?"No paid votes":ids.size()>1&&totals.getOrDefault(ids.get(1),0L)==top?"Tie":"Winner • "+players.get(ids.get(0)));
            }
            for(String id:ids){
                lines.append("\n").append(players.get(id)).append("   ·   ").append(totals.getOrDefault(id,0L));
                if(active&&!id.equals(uid))action("Vote for "+players.get(id),()->{
                    if(System.currentTimeMillis()>=end||!seats.get().containsKey(id)){note("Voting closed or member left");return;}
                    choose365(id,metric);
                });
            }
            board.setText(lines+"\n\nPaid gifts only. "+(metric.equals("Diamond")?"1 diamond":"1 gift")+" = 1 vote. All qualifying gifts during this round count. Late gifts still send but do not count.");
        }else if(mode.equals("bomb"))bomb(active);
        else challenge(mode,active);
        if(!active)startButtons(mode);
        else if(moderator.getAsBoolean())action("End round",()->updateRound(mode,null,true));
    }
    void seatsChanged366(){
        if(ok(epoch)&&events!=null&&"bomb".equals(mode364)&&System.currentTimeMillis()<end)render("bomb","");
    }
    private void send(String choice,int turn){
        if(System.currentTimeMillis()>=end||busy||events==null)return;
        int e=epoch;busy=true;
        Map<String,Object> m=new HashMap<>();m.put("actorUid",uid);m.put("type","party364");m.put("round",round);
        m.put("choice",choice);m.put("turn",turn);m.put("createdAt",FieldValue.serverTimestamp());m.put("text","Party round");
        final String expected=round;
        DocumentReference ref=setting(mode364),event=room.collection("events").document();
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(ref);
            if(!expected.equals(current.get("round"))||current.get("stop")!=null||!live.getAsBoolean()||
                System.currentTimeMillis()>=ms(current.get("start"))+num(current.get("seconds"))*1000)throw new IllegalStateException();
            tx.set(event,m);return null;
        }).addOnSuccessListener(v->{if(ok(e)&&round.equals(expected))busy=false;}).addOnFailureListener(x->failed(e));
    }
    private void bomb(boolean active){
        if(players.size()<2){board.setText("Not enough players");return;}
        List<String> ids=new ArrayList<>(players.keySet());Collections.sort(ids);
        String holder=ids.get(Math.floorMod(round.hashCode(),ids.size()));int turn=0;
        for(DocumentSnapshot d:events){
            String next=s(d.get("choice"));
            if(round.equals(d.get("round"))&&"party364".equals(d.get("type"))&&validMove365(holder,s(d.get("actorUid")),num(d.get("turn")),turn,ms(d.get("createdAt")),start,end)
                &&players.containsKey(next)&&!holder.equals(next)){holder=next;turn++;}
        }
        board.setText((active?"Holding the bomb\n":"Time up • bomb landed on\n")+players.get(holder)+"\n"+turn+" passes");
        if(!active||!uid.equals(holder))return;
        if(!seats.get().containsKey(uid)){board.append("\nTake your seat to pass");return;}
        final int step=turn;
        for(String id:ids)if(!id.equals(uid))action("Pass to "+players.get(id),()->{
            if(seats.get().containsKey(uid)&&seats.get().containsKey(id))send(id,step);else note("This player left their seat");
        });
    }
    static int target(String id,int turn,int count){return Math.floorMod((id+"-"+turn).hashCode()^Integer.rotateLeft(id.hashCode(),turn%31),count);}
    private void challenge(String mode,boolean active){
        boolean fruit=mode.equals("fruit");
        String[] options=fruit?new String[]{"🍇 Grape","🍒 Cherry","🍋 Lemon","🍉 Melon"}:new String[]{"Left chest","Centre chest","Right chest"};
        Map<String,Integer> scores=new HashMap<>(),turns=new HashMap<>();Map<String,Long> times=new HashMap<>();
        for(DocumentSnapshot d:events){
            if(!round.equals(d.get("round"))||!"party364".equals(d.get("type")))continue;
            String actor=s(d.get("actorUid"));if(actor.isEmpty())continue;int step=turns.getOrDefault(actor,0);
            long at=ms(d.get("createdAt"));if(num(d.get("turn"))!=step||at-times.getOrDefault(actor,0L)<350)continue;
            int pick=Arrays.asList(options).indexOf(s(d.get("choice")));if(pick<0)continue;
            boolean hit=pick==target(round,step,options.length);
            int score=scores.getOrDefault(actor,0);
            scores.put(actor,hit?score+1:Math.max(0,score-1));turns.put(actor,step+1);times.put(actor,at);
        }
        int step=turns.getOrDefault(uid,0);
        String title=fruit?"Match the fruit":"Find the treasure • climb one floor";
        if(step>0&&!fruit)title+="\nLast treasure: "+options[target(round,step-1,options.length)];
        if(!active&&!scores.isEmpty()){long top=Collections.max(scores.values());title+="\nBest score: "+top;}
        if(active&&fruit)title+="\n"+options[target(round,step,options.length)];
        StringBuilder b=new StringBuilder(title+"\nWrong choice loses one point\nYou  ·  "+scores.getOrDefault(uid,0)+"\n");
        List<String> ids=new ArrayList<>(scores.keySet());Collections.sort(ids);ids.sort((x,y)->Integer.compare(scores.get(y),scores.get(x)));
        for(int i=0;i<Math.min(ids.size(),5);i++){String id=ids.get(i);b.append("\n").append(i+1).append(". ").append(players.getOrDefault(id,"Player")).append("   ").append(scores.get(id));}
        board.setText(b);
        if(active)for(String option:options)action(option,()->{
            if(System.currentTimeMillis()-times.getOrDefault(uid,0L)>=350)send(option,step);
        });
    }
    static boolean available(DocumentSnapshot r){
        String mode=s(r.get("entranceMode"));
        return r.exists()&&!Boolean.TRUE.equals(r.get("closed"))&&!Boolean.TRUE.equals(r.get("isPrivate"))
            &&(mode.isEmpty()||"free".equals(mode)||"legacy".equals(mode));
    }
    private static boolean locked(DocumentSnapshot r){
        String state=s(r.get("pkAction364"));
        return ("ask".equals(state)||"accept".equals(state))&&ms(r.get("pkAt364"))+300000>System.currentTimeMillis();
    }
    private void change(String rival,String id,String command){
        if(!owner.getAsBoolean()||rival.equals(room.getId())||!KingDocumentId10036.valid(rival))return;
        int e=epoch;busy=true;DocumentReference peer=db.collection("live_rooms").document(rival);
        db.runTransaction(tx->{
            DocumentSnapshot me=tx.get(room),them=tx.get(peer);
            if(!live.getAsBoolean()||!available(me)||!available(them)||!uid.equals(me.get("ownerUid"))||uid.equals(them.get("ownerUid")))throw new IllegalStateException();
            boolean incoming=id.equals(them.get("pkId364"))&&room.getId().equals(them.get("pkTarget364"));
            boolean mine=id.equals(me.get("pkId364"))&&rival.equals(me.get("pkTarget364"));
            if("ask".equals(command)){
                if(locked(me)||locked(them))throw new IllegalStateException();
            }else if("accept".equals(command)||"reject".equals(command)){
                if(!incoming||!"ask".equals(them.get("pkAction364"))||!locked(them)||locked(me))throw new IllegalStateException();
            }else if("cancel".equals(command)){
                if(!mine||!"ask".equals(me.get("pkAction364"))||(incoming&&"accept".equals(them.get("pkAction364"))))throw new IllegalStateException();
            }else if(!mine||!incoming||!"surrender".equals(command)||
                !battleActive366(s(me.get("pkAction364")),s(them.get("pkAction364")),
                    Math.max(ms(me.get("pkStart364")),ms(them.get("pkStart364"))),System.currentTimeMillis()))throw new IllegalStateException();
            Map<String,Object> patch=new HashMap<>();
            patch.put("pkAction364",command);patch.put("pkTarget364",rival);patch.put("pkId364",id);
            patch.put("pkAt364",FieldValue.serverTimestamp());
            patch.put("pkStart364","accept".equals(command)?FieldValue.serverTimestamp():FieldValue.delete());
            tx.update(room,patch);return null;
        }).addOnSuccessListener(v->{if(ok(e)){busy=false;note("PK updated");pk();}}).addOnFailureListener(x->failed(e));
    }
    void challengeRoom(String rival){
        open("Audio PK");header("Sending challenge…");change(rival,UUID.randomUUID().toString(),"ask");
    }
    static boolean battleActive366(String mine,String peer,long start,long now){
        return start>0&&now>=start&&now-start<180000L&&
            (("accept".equals(mine)&&"ask".equals(peer))||("ask".equals(mine)&&"accept".equals(peer)));
    }
    void pk(){
        mode364="pk";
        open("Audio PK • Rival room");int e=epoch;
        watches.add(room.addSnapshotListener(MetadataChanges.INCLUDE,(me,err)->{
            if(!ok(e))return;
            if(err!=null||me==null){header("Room unavailable");return;}
            if(me.getMetadata().isFromCache()||me.getMetadata().hasPendingWrites())return;
            if(!available(me)){header("PK is available in public rooms");return;}
            while(watches.size()>1)watches.remove(watches.size()-1).remove();
            scoreGeneration366++;pulse=null;events=null;away=null;
            String rival=s(me.get("pkTarget364")),id=s(me.get("pkId364"));
            if(id.isEmpty()||!KingDocumentId10036.valid(rival)||"cancel".equals(me.get("pkAction364"))||"reject".equals(me.get("pkAction364"))){
                inbox(e,"reject".equals(me.get("pkAction364"))?id:"");return;
            }
            DocumentReference peer=db.collection("live_rooms").document(rival);
            watches.add(peer.addSnapshotListener(MetadataChanges.INCLUDE,(them,error)->{
                if(!ok(e))return;
                if(error!=null||them==null){
                    scoreGeneration366++;pulse=null;events=null;away=null;
                    while(watches.size()>2)watches.remove(watches.size()-1).remove();
                    header("Opponent unavailable");return;
                }
                if(them.getMetadata().isFromCache()||them.getMetadata().hasPendingWrites())return;
                while(watches.size()>2)watches.remove(watches.size()-1).remove();
                scoreGeneration366++;pulse=null;events=null;away=null;
                if(!available(them)){header("Opponent room closed");if(owner.getAsBoolean())action("Clear",()->clearPK(id));return;}
                boolean pair=id.equals(them.get("pkId364"))&&room.getId().equals(them.get("pkTarget364"));
                String status=s(me.get("pkAction364")),reply=pair?s(them.get("pkAction364")):"";
                if("surrender".equals(status)||"surrender".equals(reply)||"reject".equals(reply)||"cancel".equals(reply)){
                    header("surrender".equals(status)?"You surrendered":"surrender".equals(reply)?"Opponent surrendered • you win":"Challenge declined or cancelled");
                    if(owner.getAsBoolean())action("Done",()->clearPK(id));return;
                }
                if(!pair||!("accept".equals(status)||"accept".equals(reply))){
                    header(locked(me)&&"ask".equals(status)?"Waiting for "+s(them.get("name")):"Challenge expired or ended");
                    if(owner.getAsBoolean())action("Cancel / clear",()->clearPK(id));return;
                }
                round=id;start=ms(("accept".equals(status)?me:them).get("pkStart364"));end=start+180000;
                if(start==0){header("Waiting for server");return;}
                events=null;away=null;header("Loading both rooms…");
                Runnable refresh=()->{
                    if(events==null||away==null)return;
                    boolean active=System.currentTimeMillis()<end;
                    long home=0,visitor=0;
                    for(DocumentSnapshot d:events)home+=paid(d,true);
                    for(DocumentSnapshot d:away)visitor+=paid(d,true);
                    board.setText(s(me.get("name"))+"   "+home+"\n"+s(them.get("name"))+"   "+visitor+"\nPaid gift diamonds only");
                    clock.setText(active?left(end-System.currentTimeMillis()):home==visitor?"Draw":home>visitor?"You win":"Opponent wins");
                    buttons.removeAllViews();
                    if(active&&owner.getAsBoolean())action(a.sharing365()?"Stop PK voice":"Share host mic with both rooms",()->{
                        if(ok(e)&&System.currentTimeMillis()<end)a.sharePK365(rival,s(them.get("ownerUid")),id);
                    });
                    if(owner.getAsBoolean())action(active?"Surrender":"Done",()->{
                        if(System.currentTimeMillis()>=end){clearPK(id);return;}
                        new AlertDialog.Builder(a).setTitle("Surrender this battle?").setNegativeButton("Keep playing",null)
                            .setPositiveButton("Surrender",(d,w)->{if(ok(e)&&System.currentTimeMillis()<end)change(rival,id,"surrender");}).show();
                    });
                };
                watchEvents(room,false,id,refresh);watchEvents(peer,true,id,refresh);
                timer(()->{if(System.currentTimeMillis()>=end)refresh.run();else if(events!=null&&away!=null){
                    clock.setText(left(end-System.currentTimeMillis()));
                    if(owner.getAsBoolean()&&buttons.getChildCount()>0&&buttons.getChildAt(0) instanceof Button)
                        ((Button)buttons.getChildAt(0)).setText(a.sharing365()?"Stop PK voice":"Share host mic with both rooms");
                }});
            }));
        }));
    }
    private void clearPK(String id){
        int e=epoch;busy=true;
        db.runTransaction(tx->{
            DocumentSnapshot me=tx.get(room);
            if(!id.equals(me.get("pkId364"))||!uid.equals(me.get("ownerUid"))||!live.getAsBoolean())throw new IllegalStateException();
            String target=s(me.get("pkTarget364"));
            DocumentSnapshot peer=tx.get(db.collection("live_rooms").document(target));
            if(id.equals(peer.get("pkId364"))&&("accept".equals(me.get("pkAction364"))||"accept".equals(peer.get("pkAction364")))
                &&!"surrender".equals(me.get("pkAction364"))&&!"surrender".equals(peer.get("pkAction364"))
                &&Math.max(ms(peer.get("pkStart364")),ms(me.get("pkStart364")))+180000>System.currentTimeMillis()&&available(peer))throw new IllegalStateException();
            tx.update(room,"pkAction364","cancel","pkTarget364",FieldValue.delete(),"pkId364",FieldValue.delete(),"pkStart364",FieldValue.delete());return null;
        }).addOnSuccessListener(v->{if(ok(e))busy=false;}).addOnFailureListener(x->failed(e));
    }
    private void inbox(int e,String rejected){
        header("No active battle");
        if(!owner.getAsBoolean())return;
        watches.add(db.collection("live_rooms").whereEqualTo("pkTarget364",room.getId()).limit(60).addSnapshotListener((list,error)->{
            if(!ok(e))return;
            if(error!=null||list==null){header("Cannot load invitations");return;}
            header("Incoming challenges");
            for(DocumentSnapshot d:list){
                String id=s(d.get("pkId364"));
                if(id.isEmpty()||id.equals(rejected)||!available(d)||!"ask".equals(d.get("pkAction364"))||!locked(d))continue;
                action("Accept • "+s(d.get("name")),()->change(d.getId(),id,"accept"));
                action("Reject • "+s(d.get("name")),()->change(d.getId(),id,"reject"));
            }
            if(buttons.getChildCount()==0)board.setText("Waiting for a challenge • use Search to invite another public room.");
        }));
    }
}
