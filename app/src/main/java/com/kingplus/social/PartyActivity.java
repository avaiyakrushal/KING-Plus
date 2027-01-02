package com.kingplus.social;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.BitmapFactory;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PartyActivity extends androidx.fragment.app.FragmentActivity implements org.jitsi.meet.sdk.JitsiMeetActivityInterface {
    private static final int MUSIC_PICK_REQUEST = 760;
    private static final int ROOM_COVER_PICK_REQUEST = 761;
    private static final int EDIT_ROOM_COVER_REQUEST = 762;
    private String editingCoverRoom,editingCoverUid,editingCoverOriginal;
    private int editingCoverVisit;
    private static final int BG = 0xff24133f;
    private static final int BG2 = 0xff160d2a;
    private static final int CARD = 0xff3a2856;
    private static final int PURPLE = 0xff8a49ed;
    private static final int PINK = 0xffe04f9d;
    private static final int MUTED = 0xffcfc4df;
    private static final int GOLD = 0xffffd768;

    private FirebaseFirestore db;
    private FirebaseStorage storage;
    private FirebaseUser user;
    private SharedPreferences prefs;
    private String displayName;
    private String roomId;
    private String roomName;
    private String ownerUid;
    private String ownerName;
    private boolean cloudRoom;
    private int mySeat = -1;
    private boolean micOn;
    private boolean micTogglePending968;
    private long micRequestGeneration;
    private boolean localMicConsent9956=false;
    private String consentRoom9956="";
    private int consentSeat9956=-1;
    private void revokeMicConsent9956(){
        localMicConsent9956=false;consentRoom9956="";consentSeat9956=-1;
        setInlineAudioMuted940(true);
    }
    private boolean canTransmitMic9956(){
        if(!partyVisualForeground995||partyMinimized)return false;
        if(user==null||!KingPartySeatRoster190.unique(seatUids,user.getUid(),mySeat))return false;
        FirebaseUser signed10065=FirebaseAuth.getInstance().getCurrentUser();
        if(user==null||signed10065==null||!user.getUid().equals(signed10065.getUid()))return false;
        return KingPartyMicConsent9956.canTransmit(localMicConsent9956,cloudRoom,
            roomId,consentRoom9956,mySeat,consentSeat9956,
            user==null?null:user.getUid(),seatUids.get(mySeat),
            micOn,muteAll,isModerator());
    }

    private boolean soundOn = true;
    private boolean roomLocked;
    private boolean muteAll;
    private String announcement = "Welcome to KING Plus • Be friendly and have fun";
    private int localCoins = 2500;
    private String roomCategory = "Hot";
    private String roomTheme = "Classic";
    private String currentSong = "";

    private int maxSeats = 8;
    private int maxMembers930 = 100;
    private String pendingCreateCategory = "Hot";
    private int pendingCreateSeats = 8;
    private String pendingCreateName953="";
    private boolean pendingCreatePrivate = false;
    private Uri pendingCreateCoverUri = null;
    private boolean hostConsoleEnabled;
    private String roomCoverUrl="";
    private TextView hostConsoleView;
    private FrameLayout hostConsoleContainer;
    private FrameLayout hostConsoleAvatar;
    private final Map<String,KingSeatFrameView> seatVoiceMeters=new HashMap<>();
    private int cloudflareMeterGeneration;
    private TextView roomHeaderTitle;
    private ImageView roomHeaderCover;
    private TextView roomCoverFallback;
    private KingRoomStageView roomStageArt;
    private KingRoomFrame roomFrame=KingRoomFrame.NONE;
    private TextView roomThemeIndicator;
    private TextView roomSendAction;
    
    private View roomQuickChat;
    private ListenerRegistration roomChannelAccessListener;
    private boolean moderatorsOnlyChat;
    private boolean administratorMusicAllowed=true;
    private final Map<String,View> liveChatRows=new HashMap<>();
    private final Map<String,String> chatRoles197=new HashMap<>(),chatMedals197=new HashMap<>();
    private final Map<String,ListenerRegistration> chatRoleWatches198=new HashMap<>(),chatMedalWatches198=new HashMap<>();
    private final Map<String,ListenerRegistration> chatProfileWatches199=new HashMap<>(),chatPrestigeWatches199=new HashMap<>();
    private final Map<String,String> chatProfilePhotos199=new HashMap<>();
    private final Map<String,Integer> chatVerifiedVip199=new HashMap<>(),chatVerifiedNoble199=new HashMap<>();
    private View partyPromo198;
    private TextView roomAudio198;
    private String displayedRoomCover="";
    private AlertDialog passwordJoinDialog;
    private boolean passwordGrantAccepted;
    private boolean partyMinimized;
    private static java.lang.ref.WeakReference<PartyActivity> minimizedParty=new java.lang.ref.WeakReference<>(null);
    private boolean skipEntranceVisuals = false;
    private boolean skipEntranceSound = false;
    private boolean skipEntranceVibration = false;
    private String activeRoomTemplate = "Chat room";
    private final List<String> memberNames = new ArrayList<>();
    private final Map<String,String> memberUids = new HashMap<>();
    private final Set<Integer> localRemovedSeats = new HashSet<>();
    private boolean coHost;
    private boolean roomPrivate;
    private boolean memberSeen;
    private ListenerRegistration roleListener;
    private ListenerRegistration selfMemberListener;
    private ListenerRegistration roomBanListener;
    private boolean roomHasPassword;
    private boolean memberRecoveryDialogOpen10077;
    private AlertDialog memberRecoveryDialog184;
    private String roomEntranceMode9931="legacy";
    private boolean roomVoicePolicyVerified;
    private String roomEntryEpoch9936="";
    private final Set<Integer> lockedSeats = new HashSet<>();
    private ListenerRegistration seatLocksListener;
    private ListenerRegistration seatRequestsListener;
    private int pendingSeatRequests;
    private int liveMemberCount;

    private LinearLayout page;
    private LinearLayout seatsBox;
    private ImageView royalPoster;
    private View royalGiftRibbon,royalFooter;
    private static final String[] ROYAL_POSTERS={"Royal Carriage","Twin Stallions","Crown Heart","Fire Stallion","Palace Carriage","Moon Pegasus","Golden Chariot","Crystal Pegasus","Heart Carriage","Sun Stallion","Royal Heart Horses","Moonlight Wings"};
    private LinearLayout feedBox;
    private LinearLayout chatBox;
    private ScrollView roomChatScroll;
    // Only live events created during this visit appear in the live feed.
    // Server history is preserved for the explicit History screen.
    private long roomVisitStarted10026;
    // Show a selected cover locally while its Firebase Storage upload completes.
    private String localCoverRoom10026="";
    private Uri localCoverUri10026;
    private final Map<Integer,View> seatViews560=new HashMap<>();
    private final Map<String,Long> expressionUntil337=new HashMap<>();
    private final Map<String,Integer> seatExpressions324=new HashMap<>();
    private final Map<String,View> activeReactions560=new HashMap<>();
    private final Map<String,String> verifiedMemberSessions = new HashMap<>();
    private final Map<String,KingRoomGiftFilter.VisitEffect> roomGiftFilters = new HashMap<>();
    private KingRoomGiftFilterView roomGiftFilterOverlay;
    private TextView viewerLabel;
    private TextView announcementLabel;
    private TextView micLabel;
    private TextView followLabel;
    private EditText composerBox;
    private TextView reactionBanner;
    // One token shared by games, gifts, entrances and reactions: older timers
    // can never hide a newer notification on the same room's overlay.
    private final KingRoomLifecycle10006 roomLifecycle10006=new KingRoomLifecycle10006();
    private int claimBanner10006(TextView banner){
        int token=roomLifecycle10006.nextBanner();
        banner.setTextColor(Color.WHITE);
        banner.animate().cancel();banner.clearAnimation();
        banner.setTranslationX(0f);banner.setTranslationY(0f);banner.setAlpha(1f);
        return token;
    }
    private boolean currentBanner10006(TextView banner,int token,int binding){
        return roomLifecycle10006.ownsBanner(token) && banner==reactionBanner
            && binding==roomListenerGeneration982 && !partyUiDead() && partyVisualForeground995;
    }
    private LinearLayout memberStripBox;
    private TextView musicStatusLabel;
    private TextView roomLiveBadge;
    private TextView roomStateLabel;
    private TextView seatRequestLabel;
    private TextView roomLevelLabel;
    private TextView heartLevelLabel;
    private MediaPlayer roomMusicPlayer;
    private boolean sharedMusicPreparing181;
    private final KingPartyMusicSync181 musicSync181=new KingPartyMusicSync181();
    private String musicController181="";
    private AlertDialog roomMusicPlaylistSheet;
    private Runnable musicPlaylistRefresh;
    private int pendingMusicUploads;
    private String musicPickerRoom;
    private String musicPickerUid;
    private int musicPickerVisit;
    private final ArrayList<String> musicUris = new ArrayList<>();
    private final ArrayList<String> musicNames = new ArrayList<>();
    private int currentSongIndex = -1;
    private float roomMusicVolume = 1.0f;
    private final ArrayList<String> musicRemoteUrls = new ArrayList<>();
    private ListenerRegistration musicStateListener;
    private ListenerRegistration musicPlaylistListener;
    private ListenerRegistration gameStateListener;
    private long activeGameRound = 0L;
    private String activeGameType = "";
    private String activeGamePrompt = "";
    private String activeGameResult = "";
    private boolean gameSnapshotReady;
    private final ArrayList<String> musicCloudIds = new ArrayList<>();
    private String sharedMusicUrl = "";
    private boolean applyingSharedMusic;

    // KING Plus room controls inspired by the reference screenshots.
    private AlertDialog giftShopDialog;
    private LinearLayout giftGridBox;
    private TextView giftSelectionLabel;
    private TextView giftBalanceLabel;
    private LinearLayout giftCategoryBar867;
    private TextView supporterLabel;
    private final Set<String> processedEventIds = new HashSet<>();
    private boolean eventSnapshotReady;
    private String giftTargetUid = "";
    private String giftTargetName = "";
    private TextView giftRecipientLabel;
    private TextView giftQuantityPicker;
    private static final int ROOM_PROFILE_GIFT_REQUEST=11029;
    private int roomProfileVisit;
    private String roomProfileTarget;
    private static final int ROOM_CHANNEL_REQUEST=11030;
    private int roomChannelVisit;
    private String roomChannelAccount;
    private String giftCategory = "All";
    private int giftQuantity = 1;
    private int giftSelectedIndex = 0;
    static final String[] giftNames = {"Gold Rose","Love Heart","Diamond Ring","Sweet Kiss","Lucky Star","Birthday Cake","Magic Wand","Coffee Date","Ice Cream","Candy Box","Teddy Bear","Perfume","Gold Teapot","Gold Mask","Luxury Bag","Jeweled Box","Crystal Swan","Royal Throne","Moon Palace","Golden Horse","Golden Eagle","Royal Crown","Super Car","Sport Bike","Yacht","Private Jet","Helicopter","Rocket","Galaxy Ship","Flying Carpet","Royal Castle","Dream Villa","Firework","Party Bus","Music Stage","DJ Booth","Lucky Fish","Peacock","Butterfly","Unicorn","Panda","Tiger","Lionheart Glory","King Lion","White Wolf","Phoenix","King Dragon","Ice Dragon","Super Star","Diamond Rain","Heart Rain","Galaxy","Universe","Aurora","Meteor Shower","Moon Walk","VIP Crown","Emperor Crown","Royal Scepter","Golden Wings","Angel Wings","Fame Trophy","Champion Cup","KING Throne",
        "Flying Kiss","Kiss Sound","Royal Horn","Heart Pulse","Rose Rain","Balloon Sky","Flying Hearts","Firework Music","Rocket Parade","Disco Dance","Panda Dance","Golden Confetti","VIP Night","Royal Kiss Show","Royal Car Show","Moon Palace Night","Royal Castle","Golden Dragon Sky","Galaxy Kingdom","Private Jet Parade","Crown Storm","Kiss Kingdom","Flying Throne","Universe Royal Entry",
        "Velvet ring box", "Ruby rose", "Twin swans", "Heart lock", "Golden key", "Wedding arch", "Floral bouquet", "Pearl tiara", "Heart necklace", "Engagement bands", "Love letter", "Candle dinner", "Heart balloon", "Wedding carriage", "Honeymoon gondola", "Forever knot",
        "Tulip basket", "Sunflower", "Lotus blossom", "Orchid", "Cherry branch", "Jasmine garland", "Blue lily", "Red poppy", "Lavender bouquet", "Peony", "Carnation", "Daisy", "Glowing mushroom", "Maple leaf", "Lucky bamboo", "Bonsai tree",
        "Golden violin", "Electric guitar", "Grand piano", "Saxophone", "Harp", "Drum kit", "Gramophone", "Music box", "Gold headphones", "Sparkle disco ball", "Fiesta pinata", "Lantern festival", "Chocolate fountain", "Celebration cupcakes", "Wrapped present", "Masquerade fan",
        "Butterfly fairy", "Mermaid", "Crystal owl", "Moon rabbit", "Winged horse", "Magic lamp", "Wizard hat", "Treasure map", "Pirate ship", "Rainbow bridge", "Crystal ball", "Magic mirror", "Fairy castle", "Dream catcher", "Golden compass", "Enchanted book",
        "Corgi puppy", "Golden kitten", "Baby elephant", "Dolphin", "Penguin", "Baby seal", "Koala", "Golden deer", "Flamingo", "Red fox", "Royal Bomb", "Slipper Surprise", "Egg Splash", "Teddy Kiss", "Royal Proposal"
    };
    private final String[] giftIcons = {"🌹","💗","💍","💋","🌟","🎂","🪄","☕","🍦","🍬","🧸","🌸","🫖","🎭","👜","🎁","🦢","🪑","🌙","🐎","🦅","👑","🏎️","🏍️","🛥️","✈️","🚁","🚀","🛸","🧞","🏰","🏡","🎆","🚌","🎤","🎧","🐠","🦚","🦋","🦄","🐼","🐯","🦁","🦁","🐺","🔥","🐉","🐲","⭐","💎","💖","🌌","🪐","🌈","☄️","🌙","♛","👑","⚜️","🪽","😇","🏆","🥇","👑",
        "💋","😘","📯","💓","🌹","🎈","💖","🎆","🚀","🪩","🐼","🎊","🌃","💋","🏎️","🌙","🏰","🐉","🌌","✈️","👑","💝","🪑","✨",
        "💍", "🌹", "🦢", "🔒", "🔑", "💒", "💐", "👑", "💖", "💍", "💌", "🕯", "🎈", "🐴", "🚣", "🎀",
        "🌷", "🌻", "🪷", "🌺", "🌸", "🌼", "💠", "🌹", "💐", "🌸", "🌺", "🌼", "🍄", "🍁", "🎋", "🌳",
        "🎻", "🎸", "🎹", "🎷", "🎶", "🥁", "📯", "🎼", "🎧", "🪩", "🪅", "🏮", "🍫", "🧁", "🎁", "🎭",
        "🧚", "🧜", "🦉", "🐇", "🦄", "🪔", "🧙", "🗺", "⛵", "🌈", "🔮", "🪞", "🏰", "🪶", "🧭", "📖",
        "🐶", "🐱", "🐘", "🐬", "🐧", "🦭", "🐨", "🦌", "🦩", "🦊", "💣", "🩴", "🥚", "🧸", "💍"
    };
    private final int[] giftCosts = {50,30,250,20,40,150,120,40,30,20,100,150,180,200,350,450,600,1200,1800,1500,2000,1800,3500,2200,5000,7500,4000,6000,10000,4500,12000,9000,500,2000,2500,3000,250,600,400,1500,500,900,2500,3500,1800,6000,10000,8500,2000,3500,2500,12000,30000,15000,18000,12000,20000,35000,15000,18000,20000,25000,30000,50000,
        0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
    };
    static final String[] giftCategories = {"Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Relationship","Activity","Activity","Activity","Activity","Activity","Activity","Activity","Activity","Classic","Classic","Classic","Classic","Classic","Classic","Classic","Classic","Flying","Flying","Flying","Flying","Flying","Flying","Flying","Flying","Fame","Fame","Fame","Fame","Fame","Fame","Fame","Fame","Privilege","Privilege","Privilege","Privilege","Privilege","Privilege","Privilege","Privilege","Filters","Filters","Filters","Filters","Filters","Filters","Parcel","Parcel","Parcel","Parcel","Parcel","Parcel",
        "Voice","Voice","Voice","Voice","Relationship","Flying","Flying","Voice","Flying","Voice","Voice","Flying","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night","VIP Night",
        "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal", "Proposal",
        "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden", "Garden",
        "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration", "Celebration",
        "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy", "Fantasy",
        "Animals", "Animals", "Animals", "Animals", "Animals", "Animals", "Animals", "Animals", "Animals", "Animals", "Fun", "Fun", "Fun", "Fun", "Proposal"
    };
    private final int[] giftVipRequired = {0,0,0,0,0,0,0,0,0,0,0,0,1,1,1,1,1,2,2,2,2,2,3,3,3,3,3,4,4,4,4,4,5,5,5,5,5,6,6,6,6,6,7,7,7,7,7,8,8,8,8,8,9,9,9,9,9,10,10,10,10,10,11,11,
        0,0,0,0,0,0,0,0,0,0,0,0,1,1,2,3,4,5,6,7,8,9,10,11,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
        0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0
    };
    private long chatDraftRevision185;
    private boolean chatSending265;
    private boolean chatKeyboard265;
    private final java.util.List<View> chatExtraControls265=new java.util.ArrayList<>();
    private String pendingReplyName620 = "";
    private String pendingReplyText620 = "";


    private ListenerRegistration roomListener;
    private ListenerRegistration seatsListener;
    private ListenerRegistration membersListener;
    private ListenerRegistration messagesListener,blocks366;
    private final Set<String> hiddenSenders366=new HashSet<>();
    private boolean blockListReady366;
    private int listenRetries366;
    private boolean hidden366(DocumentSnapshot row){
        return hiddenSenders366.contains(str(row,"senderUid",""))||hiddenSenders366.contains(str(row,"actorUid",""));
    }
    private ListenerRegistration eventsListener;

    private final Map<String,String> memberPhotos540 = new HashMap<>();
    private final Map<String,Integer> memberVip720 = new HashMap<>();
    private final Map<String,Integer> memberLevel720 = new HashMap<>();
    private final Map<String,String> memberFrame730 = new HashMap<>();
    private final Map<String,String> memberEffect730 = new HashMap<>();
    private String lastGiftActor720 = "";
    private String lastGiftName720 = "";
    private long lastGiftAt720 = 0L;
    private int giftCombo720 = 0;
    // Bitmap cache is measured in bytes, not image count. 24 large photos could exceed 100 MB.
    private final android.util.LruCache<String,Bitmap> photoCache540 =
        new android.util.LruCache<String,Bitmap>(6*1024*1024){
            @Override protected int sizeOf(String key,Bitmap value){
                return value==null?0:value.getByteCount();
            }
        };
    private final java.util.concurrent.ExecutorService roomImageExecutor964 =
        java.util.concurrent.Executors.newFixedThreadPool(2);
    private final Map<Integer,String> seatNames = new HashMap<>();
    private final Map<Integer,String> seatUids = new HashMap<>();
    private final Map<Integer,Boolean> seatMics = new HashMap<>();
    private final Set<Integer> lockedSeats940 = new HashSet<>();
    private ListenerRegistration seatLocksListener940;
    private FrameLayout liveEmojiStageV530;
    private ListenerRegistration liveEmojiListenerV530;
    private ListenerRegistration seatInviteListenerV530;
    private ListenerRegistration roleListenerV530;
    private boolean roomModeratorV530 = false;
    private AlertDialog seatInviteDialogV530;
    private DocumentSnapshot pendingSeatInvite;
    private String lastSeatInviteKeyV530 = "";
    private final Set<String> seenLiveEmojiEventsV530=new java.util.LinkedHashSet<>();
    private final Set<String> pendingReaction201=new java.util.HashSet<>();
    private final android.os.Handler reactionHandler201=new android.os.Handler(android.os.Looper.getMainLooper());
    private final KingRoomEffectClock roomEffectClock=new KingRoomEffectClock();
    private final android.os.Handler onlineHandler900 = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Runnable onlineTick900 = new Runnable(){@Override public void run(){heartbeat900();if(cloudRoom&&roomId!=null&&user!=null)onlineHandler900.postDelayed(this,20000);}};
    private TextView onlineStateLabel900;
    private boolean voiceLaunched900;
    private long voiceLaunchAt900;
    private long lastCleanup910;
    private final KingRoomPresence967.VisitFlight heartbeatFlight184=new KingRoomPresence967.VisitFlight();
    private boolean roomCreateInFlight921;
    private org.jitsi.meet.sdk.JitsiMeetView inRoomVoiceView940;
    private boolean inRoomVoiceJoined940;
    private boolean voiceConferenceConnected10065;
    private KingPartyVoiceMonitor10065 voiceMonitor10065;
    private KingRoomVoice10066 cloudflareVoice10066;
    private boolean cloudflareVoiceReady10066;
    private boolean cloudflareVoiceConfigVerified10066;
    private boolean cloudflareVoiceConfigLoading10066;
    private boolean listenAfterVoiceCheck200;
    private String cloudflareVoiceConfigMessage10066="";
    private String cloudflareVoiceConfigSession10066="";
    private long cloudflareVoiceConfigCheckedAt10066;
    private int cloudflareVoiceConfigGeneration10066;
    private FirebaseAuth.AuthStateListener partyAuth10065;
    private TextView voiceStatus10065;
    private AlertDialog voiceConnectionDialog10065;

    private String inRoomVoiceSlug940="";
    private String requestedGame940="";
    private String requestedPanel940="";
    private android.net.ConnectivityManager.NetworkCallback partyNetworkCallback940;
    private boolean partyLastOnline940;

    private FrameLayout partyShell940;
    private boolean roomVoiceOptedIn957=false;
    private boolean voiceReconnectPending9957=false;
    private boolean voiceRejoinChecking9957=false;
    private long lastVoiceRejoinAt9957=0L;
    private final android.os.Handler voiceRejoinHandler9957=
        new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable voiceRejoinRunnable9957;
    private int voiceRejoinToken9957=0;
    private void clearVoiceRejoin9957(){
        ++voiceRejoinToken9957;
        if(voiceRejoinRunnable9957!=null)
            voiceRejoinHandler9957.removeCallbacks(voiceRejoinRunnable9957);
        voiceRejoinRunnable9957=null;
        voiceReconnectPending9957=false;
        voiceRejoinChecking9957=false;
        lastVoiceRejoinAt9957=0L;
    }
    /** Safe on lifecycle stop: cancel pending work, retain intention for resume. */
    private void pauseVoiceRejoin9957(){
        ++voiceRejoinToken9957;
        if(voiceRejoinRunnable9957!=null)
            voiceRejoinHandler9957.removeCallbacks(voiceRejoinRunnable9957);
        voiceRejoinRunnable9957=null;
        voiceRejoinChecking9957=false;
    }
    private boolean voiceRejoinReady9957(String id,String uid,int generation){
        return KingPartyVoiceReconnect9957.eligible(
            voiceReconnectPending9957,roomVoiceOptedIn957,partyVisualForeground995,
            KingNetwork.online(this),cloudRoom,memberSeen,
            id,roomId,uid,user==null?null:user.getUid(),
            generation==presenceGeneration967,partyShell940!=null);
    }
    private void verifyAndRejoinVoice9957(){
        if(voiceRejoinChecking9957||!voiceReconnectPending9957||db==null||user==null)return;
        final String expectedRoom9957=roomId;
        final String expectedUid9957=user.getUid();
        final int presence9957=presenceGeneration967;
        final String session9957=presenceSession967;
        final int token9957=++voiceRejoinToken9957;
        if(!voiceRejoinReady9957(expectedRoom9957,expectedUid9957,presence9957))return;
        if(android.os.SystemClock.elapsedRealtime()-lastVoiceRejoinAt9957<8000L&&lastVoiceRejoinAt9957!=0L)return;
        voiceRejoinChecking9957=true;
        final DocumentReference roomRef9957=db.collection("live_rooms").document(expectedRoom9957);
        roomRef9957.get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(room9957->{
                if(token9957!=voiceRejoinToken9957)return;
                if(!voiceRejoinReady9957(expectedRoom9957,expectedUid9957,presence9957)){
                    voiceRejoinChecking9957=false;return;
                }
                if(room9957==null||!room9957.exists()||
                   Boolean.TRUE.equals(room9957.getBoolean("closed"))){
                    voiceRejoinChecking9957=false;
                    setOnlineState900(false,"Voice room unavailable");return;
                }
                roomRef9957.collection("members").document(expectedUid9957)
                    .get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(member9957->{
                        if(token9957!=voiceRejoinToken9957)return;
                        if(!voiceRejoinReady9957(expectedRoom9957,expectedUid9957,presence9957)){
                            voiceRejoinChecking9957=false;return;
                        }
                        if(member9957==null||!member9957.exists()||
                           !KingRoomPresence967.matchesSession(expectedUid9957,session9957,
                               member9957.getString("uid"),member9957.getString("sessionId"))){
                            voiceRejoinChecking9957=false;
                            setOnlineState900(false,"Voice membership not verified");return;
                        }
                        voiceRejoinRunnable9957=()->{
                            if(token9957!=voiceRejoinToken9957)return;
                            voiceRejoinRunnable9957=null;
                            voiceRejoinChecking9957=false;
                            if(token9957!=voiceRejoinToken9957||
                               !voiceRejoinReady9957(expectedRoom9957,expectedUid9957,presence9957))
                                return;
                            lastVoiceRejoinAt9957=android.os.SystemClock.elapsedRealtime();
                            voiceReconnectPending9957=false;
                            // Any prior native Jitsi conference may be stuck after
                            // connectivity changes. Replace it once after verified rejoin.
                            setInlineAudioMuted940(true);
                            stopInRoomVoice940(true);
                            attachInRoomVoice940(partyShell940);
                            // Never re-enable local microphone from a remote flag.
                            setInlineAudioMuted940(!canTransmitMic9956());
                            if(inRoomVoiceJoined940)voiceState10065("Voice connecting…");
                            else{
                                voiceReconnectPending9957=true;
                                setOnlineState900(false,"Voice reconnect failed • retry Voice");
                            }
                        };
                        voiceRejoinHandler9957.postDelayed(voiceRejoinRunnable9957,700L);
                    }).addOnFailureListener(err9957->{
                        if(token9957!=voiceRejoinToken9957)return;
                        voiceRejoinChecking9957=false;
                        KingStability.nonFatal(this,"voice-rejoin-member",err9957);
                    });
            }).addOnFailureListener(err9957->{
                if(token9957!=voiceRejoinToken9957)return;
                voiceRejoinChecking9957=false;
                KingStability.nonFatal(this,"voice-rejoin-room",err9957);
            });
    }


    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try { db = FirebaseFirestore.getInstance(); } catch (Exception ignored) { db = null; }
        try { storage = FirebaseStorage.getInstance(); } catch (Exception ignored) { storage = null; }
        try { user = FirebaseAuth.getInstance().getCurrentUser(); } catch (Exception ignored) { user = null; }
        prefs = getSharedPreferences("king_party", MODE_PRIVATE);
        partyAuth10065=auth->{
            FirebaseUser now=auth.getCurrentUser();String uid=now==null?"":now.getUid();
            if(user!=null&&!uid.equals(user.getUid())&&!isFinishing()&&!isDestroyed()){
                micOn=false;revokeMicConsent9956();leaveRoom();user=now;
            }
        };
        FirebaseAuth.getInstance().addAuthStateListener(partyAuth10065);
        loadMusicPlaylist();
        displayName = getIntent().getStringExtra("displayName");
        if (displayName == null || displayName.trim().isEmpty()) displayName = safeName();

        requestedGame940=safe(getIntent().getStringExtra("requestedGame"),"");
        requestedPanel940=safe(getIntent().getStringExtra("requestedPanel"),"");
        localCoins = prefs.getInt("coins", 2500);
        partyLastOnline940=KingNetwork.online(this);
        partyNetworkCallback940=KingNetwork.watch(this,online->runOnUiThread(()->{
            boolean recovered=online&&!partyLastOnline940;
            boolean disconnected9957=!online&&partyLastOnline940;
            partyLastOnline940=online;
            if(disconnected9957&&roomVoiceOptedIn957&&cloudRoom&&roomId!=null)
                voiceReconnectPending9957=true;
            if(!recovered||isFinishing()||isDestroyed())return;
            if(roomId==null)return;
            if(cloudRoom&&db!=null){
                db.enableNetwork().addOnSuccessListener(v->{
                    if(isFinishing()||isDestroyed())return;
                    if(cloudRoom&&roomId!=null&&memberSeen){
                        ensureRoomMembership900();
                        // Voice is rejoined ONLY for people who explicitly opted in,
                        // and only after fresh SERVER room/member checks.
                        verifyAndRejoinVoice9957();
                        // Resume truly displayed recipient ACK and recover
                        // recent missed server Gifts without reopening Party.
                        recoverGiftsAfterNetworkReturn9968();
                    }else if(cloudRoom&&roomId!=null&&!memberSeen&&
                        !partyReconnecting979&&!partyAutoRepairUsed979){
                        partyAutoRepairUsed979=true;
                        reconnectPartyFirestore979(false);
                    }
                });
            }
        }));
        if(getIntent().hasExtra(ROOM_SWITCH_TOKEN)){
            RoomSwitch pending=pendingRoomSwitch;
            if(pending==null||!pending.token.equals(getIntent().getStringExtra(ROOM_SWITCH_TOKEN))){
                finish();
                return;
            }
            pendingRoomSwitch=null;
            if(pending.sourceFor(this)==null){
                finish();
                return;
            }
            stagedRoomSwitch=pending;
            openRoomDoc891(pending.destination);
            return;
        }

        // Direct room links retain priority and must never trigger creation.
        if(getIntent().getBooleanExtra("openCreateRoom",false)
                && getIntent().getStringExtra("directRoomId")==null){
            getIntent().removeExtra("openCreateRoom");
            createRoomDialog();
            return;
        }
        Intent opening=getIntent();
        if(state!=null&&opening.getStringExtra("directRoomId")==null&&user!=null
                &&user.getUid().equals(state.getString("joinedAccount"))){
            String previous=state.getString("joinedRoom");
            if(previous!=null)opening.putExtra("directRoomId",previous);
        }
        if(opening.getStringExtra("directRoomId")==null&&KingRoomInvite959.parse(opening.getDataString()).isEmpty()){
            if("profileQa".equals(BuildConfig.BUILD_TYPE)&&opening.getBooleanExtra("rehearsal",false))return;
            returnToHome();
            return;
        }
        handlePartyIntent9989(opening);
    }

    @Override protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        if(cloudRoom&&memberSeen&&roomId!=null&&user!=null){
            out.putString("joinedRoom",roomId);
            out.putString("joinedAccount",user.getUid());
        }
    }

    /** Refresh real Gift delivery when Android network comes back while
     * Party remains on screen. Verify current signed-in member from SERVER
     * before attempting any recipient receipt or animation.
     */
    private void recoverGiftsAfterNetworkReturn9968(){
        if(!KingGiftReturnGate9968.shouldRecover(
            cloudRoom,memberSeen,partyVisualForeground995,db!=null,
            user!=null,roomId!=null&&!roomId.isEmpty()))return;
        final String expectedRoom=roomId,expectedUid=user.getUid();
        final int expectedGeneration=presenceGeneration967;
        final String expectedSession=presenceSession967;
        db.collection("live_rooms").document(expectedRoom)
          .collection("members").document(expectedUid)
          .get(com.google.firebase.firestore.Source.SERVER)
          .addOnSuccessListener(member->{
              if(!isActivePresence967(expectedRoom,expectedUid,expectedGeneration)
                ||!partyVisualForeground995||isFinishing()||isDestroyed()
                ||member==null||!member.exists()
                ||!KingRoomPresence967.matchesSession(expectedUid,expectedSession,
                    member.getString("uid"),member.getString("sessionId")))return;
              // Previously animated Gifts must only retry ACK; never
              // replay the same sound/burst for already acknowledged Gifts.
              retryDisplayedGiftReceipts9955();
              recoverRecentGifts9942();
              drainPendingGifts9944();
          }).addOnFailureListener(e->
                KingStability.nonFatal(this,"gift-reconnect-server",e));
    }
    @Override protected void onResume(){
        super.onResume();
        partyVisualForeground995=true;
        foreground255=new java.lang.ref.WeakReference<>(this);
        boolean restoredParty=partyMinimized;
        clearMinimizedParty();
        listenSavedRooms9990();
        FirebaseUser signed9989=FirebaseAuth.getInstance().getCurrentUser();
        String previous9989=user==null?"":user.getUid();
        String current9989=signed9989==null?"":signed9989.getUid();
        if(!previous9989.equals(current9989)){
            leaveRoom(); // Revoke the previous account's microphone and pending callbacks.
            user=signed9989;
            listenSavedRooms9990();

            return;
        }
        if(restoredParty&&cloudRoom&&memberSeen){clearListeners();attachCloudRoom();}
        showPendingSeatInvite();
        if(voiceReconnectPending9957)verifyAndRejoinVoice9957();
        drainPendingGifts9944();
        retryDisplayedGiftReceipts9955();
        recoverRecentGifts9942();
        if(inRoomVoiceJoined940&&inRoomVoiceView940!=null)try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onHostResume(this);}catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-resume",e);}
        if(cloudRoom&&roomId!=null&&partyShell940!=null&&roomVoiceOptedIn957&&!inRoomVoiceJoined940)attachInRoomVoice940(partyShell940);
        setInlineAudioMuted940(!(micOn&&mySeat>0));
        if(seatsBox!=null){rebuildSeats();refreshChatIdentities197();rebuildMemberStrip();}
        if(voiceLaunched900 && System.currentTimeMillis()-voiceLaunchAt900>500){
            voiceLaunched900=false;
            setVoicePresence900(false);
            if(mySeat>0&&cloudRoom&&db!=null&&user!=null){
                micOn=false;
                muteOwnedSeat9920("return-from-external-voice");
                refreshMicControl();
            }
        }
        if(cloudRoom&&roomId!=null&&user!=null&&memberSeen){
            ensureRoomMembership900();
            scheduleHeartbeat();
        }
    }

    private android.widget.ScrollView menuHeader354(String title,String description){
        android.widget.ScrollView header=new android.widget.ScrollView(this){
            @Override protected void onMeasure(int w,int h){
                super.onMeasure(w,MeasureSpec.makeMeasureSpec(Math.min(dp(136),MeasureSpec.getSize(h)),MeasureSpec.AT_MOST));
            }
        };
        TextView label=new TextView(this);label.setTextSize(16);label.setPadding(dp(22),dp(18),dp(22),dp(8));
        label.setText(title+"\\n"+description);header.addView(label);return header;
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + .5f); }
    private String safe(String s,String fallback){ return s==null||s.trim().isEmpty()?fallback:s.trim(); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    // Original KING Plus Royal Neon theme, kept programmatic for light APK weight.
    // All tap targets and cloud queries are existing handlers; styling adds none.
    private GradientDrawable royalNeon9924(int start,int end,int stroke,int radius) {
        GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{start,end});
        d.setCornerRadius(dp(radius));
        d.setStroke(dp(1),stroke);
        return d;
    }

    private TextView tv(String text, int size, int color, boolean bold) {
        TextView v = new TextView(this); v.setText(text); v.setTextSize(size); v.setTextColor(color);
        if (bold) v.setTypeface(null, Typeface.BOLD);
        v.setPadding(dp(5), dp(6), dp(5), dp(6)); return v;
    }
    private void safePartyAction940(String area,Runnable action){
        try{if(action!=null)action.run();}
        catch(Throwable e){KingStability.nonFatal(this,area,e);if(!isFinishing()&&!isDestroyed())Toast.makeText(this,"Party action could not open safely. Try again.",Toast.LENGTH_LONG).show();}
    }
    private TextView pill(String text, int color, Runnable action) {
        TextView v = tv(text, 13, Color.WHITE, true); v.setGravity(Gravity.CENTER); v.setBackground(bg(color, 18));
        if (action != null) v.setOnClickListener(x -> runPartyAction(text, action)); return v;
    }
    private GradientDrawable partySurface(){
        return royalNeon9924(0xff302145,0xff171123,0xff916e51,16);
    }

    private void stylePartyTab(TextView tab,boolean selected,boolean dark){
        tab.setSelected(selected);
        tab.setTextColor(selected?0xff332116:dark?0xfff3e9fa:KingRoyalTheme10021.INK);
        tab.setBackground(bg(selected?0xffffce66:dark?0xff392c51:0xfff3e7d6,12));
    }

    private TextView partyToolTile(String title){
        TextView button=tv(title,KingNav.ACTION_TEXT_SP,KingRoyalTheme10021.INK,true);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(65));
        button.setPadding(dp(6),dp(9),dp(6),dp(9));
        button.setBackground(KingRoyalTheme10021.card(this,14));
        return button;
    }

    private TextView partyIconAction(String glyph,String label,Runnable action){
        TextView button=pill(glyph,0x00ffffff,action);
        button.setPadding(0,0,0,0);
        button.setTextColor(0xffffdda0);
        button.setTextSize(23);
        button.setContentDescription(label);
        return button;
    }

    private void runPartyAction(String label, Runnable action){
        if(action==null || isFinishing() || isDestroyed()) return;
        try{ action.run(); }catch(Throwable e){
            KingStability.nonFatal(this,"party-action:"+label,e);
            android.util.Log.e("KINGPlusParty","Party action failed: "+label,e);
            if(!isFinishing()&&!isDestroyed()) toast("Could not complete that action • please try again");
        }
    }
    private boolean partyUiDead(){ return isFinishing() || isDestroyed(); }
    private void setSafeContentView(View root) {
        try{ getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE); }catch(Exception ignored){}
        setContentView(root);
        final int l=root.getPaddingLeft(), t=root.getPaddingTop(), r=root.getPaddingRight(), b=root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root,(v,insets)->{
            Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime=insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean keyboard=insets.isVisible(WindowInsetsCompat.Type.ime());
            // Android edge-to-edge may deliver IME insets without resizing the room.
            // Subtract space already removed by ADJUST_RESIZE to avoid double padding.
            int bottom=bars.bottom;
            if(keyboard&&v==partyShell940&&android.os.Build.VERSION.SDK_INT>=30){
                android.graphics.Rect bounds=getWindowManager().getCurrentWindowMetrics().getBounds();
                int[] xy=new int[2];v.getLocationOnScreen(xy);
                int consumed=v.getHeight()>0?Math.max(0,bounds.bottom-xy[1]-v.getHeight()):0;
                bottom=Math.max(0,Math.max(bars.bottom,ime.bottom)-consumed);
            }
            if(v==partyShell940&&roomId!=null){
                int visibility10067=keyboard?View.GONE:View.VISIBLE;
                for(View control265:chatExtraControls265)control265.setVisibility(visibility10067);
                if(chatKeyboard265!=keyboard){chatKeyboard265=keyboard;if(keyboard)scrollRoomChatToEnd();}
                if(seatsBox!=null)seatsBox.setVisibility(View.VISIBLE);
                if(roomActions10067!=null)roomActions10067.setVisibility(visibility10067);
                if(roomBadges10067!=null)roomBadges10067.setVisibility(visibility10067);
                if(roomStageControls!=null)roomStageControls.setVisibility(View.VISIBLE);
                if(roomStageArt!=null){
                    // Keep the wallpaper at its original crop when IME resizes the chat.
                    android.view.ViewGroup.LayoutParams art=roomStageArt.getLayoutParams();
                    int target=keyboard?Math.max(v.getHeight(),getResources().getDisplayMetrics().heightPixels-bars.top-bars.bottom):-1;
                    if(art.height!=target){art.height=target;roomStageArt.setLayoutParams(art);}
                }
                if(royalGiftRibbon!=null)royalGiftRibbon.setVisibility(visibility10067);
                if(royalFooter!=null)royalFooter.setVisibility(visibility10067);
                if(partyPromo198!=null)partyPromo198.setVisibility(visibility10067);
            }
            v.setPadding(l,t+bars.top,r,b+bottom);

            return insets;
        });
        root.addOnLayoutChangeListener((v,left,top,right,bottom,oldLeft,oldTop,oldRight,oldBottom)->{
            if(v==partyShell940&&(bottom-top!=oldBottom-oldTop))ViewCompat.requestApplyInsets(v);
        });
        ViewCompat.requestApplyInsets(root);
    }
    private int roomListenerGeneration982;
    private boolean activeRoomCallback982(String room982,String uid982,
                                          int visit982,int binding982){
        if(roomListenerGeneration982!=binding982)return false;
        com.google.firebase.auth.FirebaseUser signed982=null;
        try{signed982=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();}
        catch(Exception ignored){}
        return KingRoomCallback982.current(room982,uid982,visit982,roomId,
            signed982==null?null:signed982.getUid(),presenceGeneration967,
            cloudRoom,!isFinishing()&&!isDestroyed());
    }

    private boolean partyVisualForeground995=true;


    /** Clears transient presentation only — never removes membership or seats.
     * Detaching GiftBurstView stops its active ValueAnimator. An entire stage
     * can be removed when Room becomes invisible without affecting Firebase.
     */
    private void clearPartyVisuals995(){
        resetArrivals329();
        reactionHandler201.removeCallbacksAndMessages(null);pendingReaction201.clear();
        roomGiftFilters.clear();
        roomGiftFilterOverlay=null;
        for(View v995:new ArrayList<>(activeReactions560.values())){
            if(v995==null)continue;
            try{
                v995.animate().cancel();
                v995.clearAnimation();
                if(v995.getParent() instanceof android.view.ViewGroup)
                    ((android.view.ViewGroup)v995.getParent()).removeView(v995);
            }catch(Exception ignored){}
        }
        activeReactions560.clear();
        FrameLayout stage995=liveEmojiStageV530;
        if(stage995!=null){
            try{
                for(int idx995=stage995.getChildCount()-1;idx995>=0;idx995--){
                    View visual995=stage995.getChildAt(idx995);
                    if(visual995==null)continue;
                    visual995.animate().cancel();
                    visual995.clearAnimation();
                    stage995.removeViewAt(idx995);
                }
            }catch(Exception e){
                KingStability.nonFatal(this,"party-visual-trim",e);
            }
        }
        giftFxActive971=0;
        // Memory trimming can detach an unfinished animation without a completion
        // callback. Unmark those IDs so a later server recovery can display them.
        for(String id:inFlightGiftIds9944)shownGiftIds9942.remove(id);
        inFlightGiftIds9944.clear();
        pendingSentGiftEffects.clear();
        roomLifecycle10006.invalidateBanners();
        if(reactionBanner!=null){
            reactionBanner.animate().cancel();
            reactionBanner.clearAnimation();
            reactionBanner.setVisibility(View.GONE);
        }
    }

    private void clearListeners() {
        if(liveKtv367!=null)liveKtv367.close();
        if(previewSheet359!=null)previewSheet359.dismiss();
        if(inviteSheet359!=null)inviteSheet359.dismiss();
        sent359.clear();
        if(rounds364!=null){rounds364.close();rounds364=null;}
        if(invitations364!=null){invitations364.remove();invitations364=null;}
        if(wheelSheet362!=null)wheelSheet362.dismiss();
        if(statsSheet358!=null)statsSheet358.dismiss();
        stopSolo231();
        hideInvite224();
        clearPending219();
        // Invalidate in-flight configuration calls tied to the old listener binding.
        if(cloudflareVoiceConfigLoading10066){++cloudflareVoiceConfigGeneration10066;cloudflareVoiceConfigLoading10066=false;cloudflareVoiceConfigCheckedAt10066=0L;}
        listenAfterVoiceCheck200=false;
        for(ListenerRegistration watch:chatRoleWatches198.values())watch.remove();
        for(ListenerRegistration watch:chatMedalWatches198.values())watch.remove();
        chatRoleWatches198.clear();chatMedalWatches198.clear();chatRoles197.clear();chatMedals197.clear();
        for(ListenerRegistration watch:chatProfileWatches199.values())watch.remove();
        for(ListenerRegistration watch:chatPrestigeWatches199.values())watch.remove();
        if(cpWatch236!=null){cpWatch236.remove();cpWatch236=null;}
        if(linksWatch236!=null){linksWatch236.remove();linksWatch236=null;}
        partner236=null;cpRanks236.clear();
        if(ownerWatch235!=null){ownerWatch235.remove();ownerWatch235=null;}
        verifiedOwner235=null;grants247.clear();for(ListenerRegistration r:styles247.values())r.remove();styles247.clear();entries323.clear();bubbles235.clear();verifiedFrames241.clear();micWaves239.clear();
        chatProfileWatches199.clear();chatPrestigeWatches199.clear();chatProfilePhotos199.clear();chatVerifiedVip199.clear();chatVerifiedNoble199.clear();
        partyPromo198=null;roomAudio198=null;
        if(memberRecoveryDialog184!=null){memberRecoveryDialog184.dismiss();memberRecoveryDialog184=null;}
        memberRecoveryDialogOpen10077=false;
        memberRecoveryHandler10077.removeCallbacksAndMessages(null);
        verifiedMemberSessions.clear();
        if(giftReceiptListener9941!=null){giftReceiptListener9941.remove();giftReceiptListener9941=null;}
        giftReceiptInitial9941=false;
        seenGiftReceipts9941.clear();
        // Cancel pending/unfinished visual deliveries. Their gift IDs become
        // retryable when the Party comes back, rather than faking an ACK.
        pendingSentGiftEffects.clear();
        for(KingGiftDeliveryQueue9944.Entry<PendingGift9944> item9944:pendingGiftEvents9944.clear())
            shownGiftIds9942.remove(item9944.id);
        for(String id9944:inFlightGiftIds9944)shownGiftIds9942.remove(id9944);
        inFlightGiftIds9944.clear();
        // Preserve only successfully displayed per-room IDs across rerenders.
        ++roomListenerGeneration982; // Cancel queued callbacks from old subscriptions.
        eventSnapshotReady=false;
        processedEventIds.clear();
        try{if(seatLocksListener940!=null)seatLocksListener940.remove();}catch(Exception ignored){}
        seatLocksListener940=null;
        stopHeartbeat900();

        clearPartyVisuals995();
        pickWatch347=nullSafe347(pickWatch347);template347=nullSafe347(template347);activeRoomTemplate="Chat room";round347="";picks347.clear();seen347.clear();
        ListenerRegistration[] ls = {roomListener,seatsListener,membersListener,messagesListener,eventsListener,roleListener,selfMemberListener,roomBanListener,seatLocksListener,seatRequestsListener,musicStateListener,musicPlaylistListener,gameStateListener,roomChannelAccessListener};
        for (ListenerRegistration l : ls) if (l != null) l.remove();
        if (liveEmojiListenerV530 != null) liveEmojiListenerV530.remove();
        if (seatInviteListenerV530 != null) seatInviteListenerV530.remove();
        if (roleListenerV530 != null) roleListenerV530.remove();
        liveEmojiListenerV530 = seatInviteListenerV530 = roleListenerV530 = null;
        roomModeratorV530 = false;
        pendingSeatInvite=null;
        if(seatInviteDialogV530!=null)seatInviteDialogV530.dismiss();
        if(blocks366!=null){blocks366.remove();blocks366=null;}
        hiddenSenders366.clear();blockListReady366=false;
        roomListener = seatsListener = membersListener = messagesListener = eventsListener = null;
        roleListener = selfMemberListener = roomBanListener = null;
        seatLocksListener = seatRequestsListener = musicStateListener = musicPlaylistListener = gameStateListener = null;
        roomChannelAccessListener=null;
        gameSnapshotReady=false; activeGameRound=0L; activeGameType=""; activeGamePrompt=""; activeGameResult="";
    }

    private boolean partyNavigationPending10033;
    private View roomActions10067,roomBadges10067,roomStageControls;
    private boolean compactRoom;

    private int inviteGeneration9989;
    private static final String ROOM_SWITCH_TOKEN="kingPartyRoomSwitch";
    private static RoomSwitch pendingRoomSwitch;
    private RoomSwitch stagedRoomSwitch;

    private static final class RoomSwitch {
        final String token=java.util.UUID.randomUUID().toString();
        final java.lang.ref.WeakReference<PartyActivity> source;
        final String sourceRoom,uid,session;
        final int generation,task;
        final DocumentSnapshot destination;

        RoomSwitch(PartyActivity activity,DocumentSnapshot destination){
            source=new java.lang.ref.WeakReference<>(activity);
            sourceRoom=activity.roomId;
            uid=activity.user.getUid();
            session=activity.presenceSession967;
            generation=activity.presenceGeneration967;
            task=activity.getTaskId();
            this.destination=destination;
        }

        PartyActivity sourceFor(PartyActivity candidate){
            PartyActivity activity=source.get();
            FirebaseUser signed=FirebaseAuth.getInstance().getCurrentUser();
            if(activity==null||signed==null||!uid.equals(signed.getUid())
                ||candidate.getTaskId()!=task||!activity.memberSeen
                ||!activity.isActivePresence967(sourceRoom,uid,generation)
                ||!session.equals(activity.presenceSession967))return null;
            return activity;
        }
    }

    private void stageRoomSwitch(DocumentSnapshot destination){
        RoomSwitch pending=new RoomSwitch(this,destination);
        pendingRoomSwitch=pending;
        Intent next=new Intent(this,PartyActivity.class);
        next.putExtra(ROOM_SWITCH_TOKEN,pending.token);
        next.putExtra("requestedPanel",requestedPanel940);
        requestedPanel940="";
        startActivity(next);
    }

    private boolean hasSwitchSource(){
        if(stagedRoomSwitch==null||stagedRoomSwitch.sourceFor(this)!=null)return true;
        toast("The previous Party visit ended. Open the room from Home.");
        finish();
        return false;
    }

    private boolean completeRoomSwitch(String destination){
        if(stagedRoomSwitch==null)return true;
        PartyActivity source=stagedRoomSwitch.sourceFor(this);
        if(source==null||!partyVisualForeground995||!stagedRoomSwitch.destination.getId().equals(destination)){
            finish();
            return false;
        }
        stagedRoomSwitch=null;
        getIntent().removeExtra(ROOM_SWITCH_TOKEN);
        source.clearListeners();
        source.stopInRoomVoice940(true);
        source.unregisterMember();
        // finish() can be called after this Activity has already stopped.
        // Clear its visit after handing the exact room/session to cleanup.
        source.roomId=null;
        source.cloudRoom=false;
        source.memberSeen=false;
        source.finish();
        return true;
    }
    private void handlePartyIntent9989(Intent incoming){
        if(incoming==null)return;
        String requested=incoming.getStringExtra("directRoomId");
        if(requested==null)requested=KingRoomInvite959.parse(incoming.getDataString());
        incoming.removeExtra("directRoomId");
        if(requested==null||requested.isEmpty()){exitIfNoRoom();return;}
        if(!KingRoomInvite959.parse(incoming.getDataString()).isEmpty())incoming.setData(null);
        if(!KingMeRoomHistory9981.validId(requested)){
            ++inviteGeneration9989;
            requestedPanel940="";toast("Invalid Party invite");exitIfNoRoom();return;
        }
        // Each new invite invalidates older in-flight server checks and switch dialogs.
        final int intentGeneration9989=++inviteGeneration9989;
        final String target=requested;
        requestedPanel940=safe(incoming.getStringExtra("requestedPanel"),"");
        incoming.removeExtra("requestedPanel");
        if(target.equals(roomId)){
            if(!memberSeen)return;
            final String owner10040=user==null?"":user.getUid();
            if(db==null||!KingSixPages10040.sameAccount(owner10040,
                com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser()==null?null:
                com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid()))return;
            db.collection("live_rooms").document(target).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(live10040->{
                    if(intentGeneration9989!=inviteGeneration9989||partyUiDead()||user==null
                        ||!owner10040.equals(user.getUid())||!target.equals(roomId))return;
                    if(live10040==null||!live10040.exists()||Boolean.TRUE.equals(live10040.getBoolean("closed"))){
                        toast("This Party Room is closed");leaveRoom();return;
                    }
                    openRequestedPanel940();
                }).addOnFailureListener(e->roomJoinError891("Room verification failed",e));
            return;
        }
        if(db==null||user==null){toast("Sign in to open Party invites");exitIfNoRoom();return;}
        Runnable join=()->{
            // Verify the destination BEFORE leaving the currently joined room.
            // A stale/invalid favorite or invite must never throw users out.
            if(intentGeneration9989!=inviteGeneration9989)return;
            final int generation=intentGeneration9989;
            final String account=user.getUid();
            db.collection("live_rooms").document(target)
                .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
                    if(generation!=inviteGeneration9989||partyUiDead()||user==null
                        ||!account.equals(user.getUid()))return;
                    FirebaseUser signed=FirebaseAuth.getInstance().getCurrentUser();
                    if(signed==null||!account.equals(signed.getUid()))return;
                    if(!doc.exists()||Boolean.TRUE.equals(doc.getBoolean("closed"))){
                        requestedPanel940="";
                        toast(roomId==null?"This Party room is unavailable.":"This Party room is unavailable. You stayed in your current room.");exitIfNoRoom();return;
                    }
                    if(cloudRoom&&roomId!=null&&memberSeen){
                        stageRoomSwitch(doc);
                        return;
                    }
                    if(roomId!=null)clearRoomForTransition();
                    openRoomDoc891(doc);
                }).addOnFailureListener(e->{
                    if(generation==inviteGeneration9989&&!partyUiDead()){
                        requestedPanel940="";
                        toast("Cannot verify Party invite. Check connection and retry.");exitIfNoRoom();
                    }
                });
        };
        if(roomId==null){showJoiningRoom964();join.run();}
        else new AlertDialog.Builder(this).setTitle("Switch Party room?")
            .setMessage("Your current Party stays open until the other room admits you.")
            .setOnCancelListener(d->{if(intentGeneration9989==inviteGeneration9989){++inviteGeneration9989;requestedPanel940="";}})
            .setNegativeButton("Stay",(d,w)->{if(intentGeneration9989==inviteGeneration9989){++inviteGeneration9989;requestedPanel940="";}})
            .setPositiveButton("Switch",(d,w)->join.run()).show();
    }

    private void resetPartySession() {
        seatExpressions324.clear();expressionUntil337.clear();
        if(stagedRoomSwitch!=null){
            finish();
            return;
        }
        ++inviteGeneration9989;
        clearMinimizedParty();
        if(memberProfileSheet!=null)memberProfileSheet.dismiss();
        if(passwordJoinDialog!=null){passwordJoinDialog.dismiss();passwordJoinDialog=null;}
        roomHeaderTitle=null;roomHeaderCover=null;roomCoverFallback=null;hostConsoleView=null;
        hostConsoleContainer=null;hostConsoleAvatar=null;seatVoiceMeters.clear();
        roomStageControls=null;roomStageArt=null;roomThemeIndicator=null;roomSendAction=null;roomQuickChat=null;royalPoster=null;royalGiftRibbon=null;royalFooter=null;
        roomFrame=KingRoomFrame.NONE;
        moderatorsOnlyChat=false;administratorMusicAllowed=true;
        liveChatRows.clear();messages252.clear();arrivals252.clear();
        displayedRoomCover="";
        roomCoverUrl="";
        hostConsoleEnabled=false;

        stopPartyJoinTimeout977();
        ++partyReconnectGeneration979;clearPartyReconnect979();

        ++roomJoinGeneration966; // Invalidate all pending Firebase room-join callbacks.
        clearVoiceRejoin9957();
        stopInRoomVoice940(true);
        roomVoiceOptedIn957=false;
        revokeMicConsent9956();
        ++presenceGeneration967; micTogglePending968=false; giftSendPending971=false; giftFxActive971=0; // Clear previous room visuals.
        clearListeners(); clearDisplayedGiftReceipts9955();
        // Do not let a previous Party keep playing its shared soundtrack
        // after Leaving or switching into the Home/Party lobby.
        releaseMusicPlayer();sharedMusicUrl="";currentSong="";
        currentSongIndex=-1;applyingSharedMusic=false;musicStatusLabel=null;
        loadMusicPlaylist();
        if(roomMusicPlaylistSheet!=null)roomMusicPlaylistSheet.dismiss();
        unregisterMember(); // Capture old room + session for guarded server release first.
        if(chatBox!=null)chatBox.removeAllViews();
        if(feedBox!=null)feedBox.removeAllViews();
        roomChatScroll=null; chatBox=null; feedBox=null; composerBox=null;
        seatNames.clear();seatUids.clear();seatMics.clear();lockedSeats.clear();
        memberNames.clear();memberUids.clear();memberPhotos540.clear();
        memberVip720.clear();memberLevel720.clear();memberFrame730.clear();memberEffect730.clear();
        mySeat=-1;micOn=false;liveMemberCount=0;pendingSeatRequests=0;
        pendingReplyName620="";pendingReplyText620="";
        chatSending265=false;chatKeyboard265=false;chatExtraControls265.clear();chatDraftRevision185++;
        roomVisitStarted10026=0L;
        if(giftShopDialog!=null)giftShopDialog.dismiss();
        if(liveEmojiSheet!=null)liveEmojiSheet.dismiss();
        if(channelZoneSheet!=null)channelZoneSheet.dismiss();
        giftTargetUid="";
        giftTargetName="";
        roomId = null; cloudRoom = false; memberSeen=false;
    }

    private void returnToHome(){
        if(partyUiDead())return;
        boolean background=partyMinimized||stagedRoomSwitch!=null;
        resetPartySession();
        if(!background&&!partyUiDead())KingNav.openRoot(this,0);
        finish();
    }

    private void exitIfNoRoom(){
        if(roomId==null)returnToHome();
    }

    private void openMainTab(int tab){
        if(roomId!=null)clearRoomForTransition();
        KingNav.openRoot(this,tab);
        finish();
    }

    private void openRealLogin(){
        try {
            Intent back=new Intent(this,MainActivity.class);
            back.putExtra("forceLogin",true);
            startActivity(back);finish();
        } catch (Exception e) {
            toast("Could not open sign in: " + msg(e));
        }
    }
    private void requireSignInForCreate(){
        new AlertDialog.Builder(this)
            .setTitle("Sign in required")
            .setMessage("Sign in first to create a real KING Plus Party room.")
            .setOnDismissListener(d->exitIfNoRoom())
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Sign in",(d,w)->openRealLogin())
            .show();
    }

    private void createRoomDialog() {
        if(user==null||db==null){requireSignInForCreate();return;}
        pendingCreateSeats=8;pendingCreatePrivate=false;pendingCreateCoverUri=null;
        renderCreateRoomPage();
    }
    private void renderCreateRoomPage(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(6),dp(14),dp(10));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0xff120a2b,0xff382055,0xff160c2c}));

        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
        TextView back=tv("‹",32,Color.WHITE,false);back.setGravity(Gravity.CENTER);back.setOnClickListener(v->returnToHome());head.addView(back,new LinearLayout.LayoutParams(dp(44),dp(50)));
        TextView title953=tv("👑 Create Royal Party",18,0xffffdf9a,true);title953.setGravity(Gravity.CENTER);head.addView(title953,new LinearLayout.LayoutParams(0,dp(50),1));
        TextView help953=tv("ⓘ",19,0xffd0ebe2,true);help953.setGravity(Gravity.CENTER);help953.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Create Party").setMessage("Choose a cover, privacy, mic seats and room type. Up to 100 listeners can join while the selected seats are used for stage / mic users.").setPositiveButton("OK",null).show());head.addView(help953,new LinearLayout.LayoutParams(dp(44),dp(50)));root.addView(head);

        ScrollView sv=new ScrollView(this);sv.setFillViewport(false);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);body.setPadding(dp(4),0,dp(4),dp(8));sv.addView(body);root.addView(sv,new LinearLayout.LayoutParams(-1,0,1));

        FrameLayout cover=new FrameLayout(this);cover.setBackground(bg(0x33000000,18));
        KingRoomCoverView createCover940=new KingRoomCoverView(this,pendingCreateCategory,safeName()+"'s Party");cover.addView(createCover940,new FrameLayout.LayoutParams(-1,-1));
        ImageView preview=new ImageView(this);preview.setScaleType(ImageView.ScaleType.CENTER_CROP);cover.addView(preview,new FrameLayout.LayoutParams(-1,-1));
        LinearLayout overlay953=new LinearLayout(this);overlay953.setOrientation(LinearLayout.VERTICAL);overlay953.setGravity(Gravity.BOTTOM|Gravity.LEFT);overlay953.setPadding(dp(12),dp(10),dp(12),dp(10));overlay953.setBackground(bg(0x52000000,18));
        TextView coverTitle953=tv("▣  Change cover",13,Color.WHITE,true);TextView coverType953=tv(pendingCreateCategory+"  •  "+(pendingCreatePrivate?"Private":"Public"),11,0xffe6eee9,true);overlay953.addView(coverTitle953,new LinearLayout.LayoutParams(-1,dp(28)));overlay953.addView(coverType953,new LinearLayout.LayoutParams(-1,dp(23)));cover.addView(overlay953,new FrameLayout.LayoutParams(-1,-1));
        cover.setOnClickListener(v -> {
            if (!KingGalleryPicker190.open(this, ROOM_COVER_PICK_REQUEST)) toast("No photo picker available.");
        });
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,dp(178));cp.setMargins(0,dp(6),0,dp(7));body.addView(cover,cp);
        if(pendingCreateCoverUri!=null&&KingSafeImageUri10070.show(preview,pendingCreateCoverUri)){coverTitle953.setText("✎  Change cover");}
        TextView tip=tv("A clear cover helps your room stand out",11,0xffffe86c,true);tip.setGravity(Gravity.CENTER);body.addView(tip,new LinearLayout.LayoutParams(-1,dp(30)));

        LinearLayout flags=new LinearLayout(this);flags.setGravity(Gravity.CENTER);
        TextView pub=tv(pendingCreatePrivate?"🔒  Private":"🌐  Public",13,Color.WHITE,true);pub.setGravity(Gravity.CENTER);pub.setBackground(bg(0x2b4fd0aa,14));
        LinearLayout.LayoutParams f953=new LinearLayout.LayoutParams(0,dp(48),1);f953.setMargins(dp(2),0,dp(4),0);flags.addView(pub,f953);
        TextView seat=tv("🎙  "+pendingCreateSeats+" Seats",13,Color.WHITE,true);seat.setGravity(Gravity.CENTER);seat.setBackground(bg(0x2b4fd0aa,14));LinearLayout.LayoutParams s953=new LinearLayout.LayoutParams(0,dp(48),1);s953.setMargins(dp(4),0,dp(2),0);flags.addView(seat,s953);body.addView(flags,new LinearLayout.LayoutParams(-1,dp(54)));

        final LinearLayout seatPreview953=new LinearLayout(this);seatPreview953.setOrientation(LinearLayout.VERTICAL);
        TextView seatsTitle953=tv("Stage / Mic Preview",12,0xffbfe5d8,true);seatsTitle953.setPadding(dp(2),dp(4),0,0);body.addView(seatsTitle953,new LinearLayout.LayoutParams(-1,dp(30)));
        renderCreateSeatPreview953(seatPreview953,pendingCreateSeats);body.addView(seatPreview953,new LinearLayout.LayoutParams(-1,-2));

        pub.setOnClickListener(v->{if(roomCreateInFlight921)return;pendingCreatePrivate=!pendingCreatePrivate;pub.setText(pendingCreatePrivate?"🔒  Private":"🌐  Public");coverType953.setText(pendingCreateCategory+"  •  "+(pendingCreatePrivate?"Private":"Public"));});
        seat.setOnClickListener(v->{if(roomCreateInFlight921)return;String[] values={"8 seats","10 seats","12 seats","16 seats"};new AlertDialog.Builder(this).setTitle("Stage / mic seats").setItems(values,(d,w)->{pendingCreateSeats=new int[]{8,10,12,16}[w];seat.setText("🎙  "+pendingCreateSeats+" Seats");renderCreateSeatPreview953(seatPreview953,pendingCreateSeats);}).setNegativeButton("Cancel",null).show();});

        LinearLayout nameBox953=new LinearLayout(this);nameBox953.setOrientation(LinearLayout.VERTICAL);nameBox953.setPadding(dp(12),dp(5),dp(12),dp(4));nameBox953.setBackground(bg(0x22000000,12));
        TextView nameLabel953=tv("Room name",11,0xff93b8ac,true);nameBox953.addView(nameLabel953,new LinearLayout.LayoutParams(-1,dp(24)));
        final EditText name=new EditText(this);name.setHint("Room name");name.setHintTextColor(0xff9cb8ae);name.setTextColor(Color.WHITE);name.setTextSize(17);name.setSingleLine(true);name.setBackgroundColor(Color.TRANSPARENT);name.setPadding(0,0,0,0);
        String defaultName953=pendingCreateName953==null?"":pendingCreateName953.trim();if(defaultName953.isEmpty()){defaultName953=safeName().trim();if(defaultName953.isEmpty())defaultName953="KING";defaultName953=defaultName953+"'s Party";}name.setText(defaultName953);name.setSelection(name.getText().length());
        name.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){pendingCreateName953=s==null?"":s.toString();}public void afterTextChanged(android.text.Editable e){}});
        nameBox953.addView(name,new LinearLayout.LayoutParams(-1,dp(42)));LinearLayout.LayoutParams nlp953=new LinearLayout.LayoutParams(-1,dp(72));nlp953.setMargins(0,dp(8),0,dp(6));body.addView(nameBox953,nlp953);

        TextView type=tv("Room type:  "+pendingCreateCategory+"   ›",13,0xffe4f5ef,true);type.setGravity(Gravity.CENTER_VERTICAL);type.setPadding(dp(12),0,dp(10),0);type.setBackground(bg(0x22000000,12));
        type.setOnClickListener(v->{if(roomCreateInFlight921)return;String[] cats={"Hot","Chat","Event","Date","Music","Game","KTV","Radio","PK","Pick Me","Family","Multi Video"};new AlertDialog.Builder(this).setTitle("Choose room type").setItems(cats,(d,w)->{pendingCreateCategory=cats[w];type.setText("Room type:  "+pendingCreateCategory+"   ›");coverType953.setText(pendingCreateCategory+"  •  "+(pendingCreatePrivate?"Private":"Public"));}).show();});body.addView(type,new LinearLayout.LayoutParams(-1,dp(52)));
        TextView audience953=tv("👥 Up to 100 listeners  •  "+pendingCreateSeats+" stage seats",11,0xffbfe5d8,true);audience953.setGravity(Gravity.CENTER);body.addView(audience953,new LinearLayout.LayoutParams(-1,dp(34)));

        TextView start=tv(roomCreateInFlight921?"Creating Party…":"🎉  Start Room",16,0xff171717,true);start.setGravity(Gravity.CENTER);start.setBackground(bg(roomCreateInFlight921?0xffb9ad48:0xffffee00,14));start.setEnabled(!roomCreateInFlight921);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,dp(56));sp.setMargins(dp(4),dp(6),dp(4),dp(2));root.addView(start,sp);
        start.setOnClickListener(v->{if(roomCreateInFlight921)return;String n=name.getText().toString().trim();if(n.length()<2){String base=safeName().trim();if(base.isEmpty())base="KING";n=base+"'s Party";name.setText(n);}pendingCreateName953=n;if(user!=null&&db!=null){start.setEnabled(false);start.setText("Creating Party…");}createCloudRoom(n,pendingCreateCategory,pendingCreateSeats,pendingCreatePrivate);});
        setSafeContentView(root);
    }
    private void renderCreateSeatPreview953(LinearLayout host,int count){host.removeAllViews();int rows=(count+3)/4,no=1;for(int r=0;r<rows;r++){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);for(int c=0;c<4;c++){if(no<=count){TextView seat=tv(no==1?"👑\\nHOST":"＋\\n"+no,10,0xffd8eee7,true);seat.setGravity(Gravity.CENTER);seat.setBackground(bg(no==1?0x445fd7b2:0x2b4fd0aa,40));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(62),1);lp.setMargins(dp(5),dp(3),dp(5),dp(3));row.addView(seat,lp);no++;}else row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(62),1));}host.addView(row,new LinearLayout.LayoutParams(-1,dp(68)));}}

    // Set ONLY in successful new-room Firestore .set() callback, consumed once.
    // A normal room re-entry cannot use this newly-created-room shortcut.
    private String newlyCreatedServerRoom991;
    private void createCloudRoom(String name,String category,int seats,boolean priv){
        if(user==null||db==null){requireSignInForCreate();return;}
        if(roomCreateInFlight921)return;
        roomCreateInFlight921=true; toast("Creating Party…");
        DocumentReference ref=db.collection("live_rooms").document();
        String joinCode=shortId(ref.getId());
        String entranceMode=priv?"invite":"free";
        String entryEpoch=java.util.UUID.randomUUID().toString();
        Map<String,Object> full=new HashMap<>();full.put("name",name);full.put("ownerUid",user.getUid());full.put("hostConsoleEnabled",true);full.put("ownerName",safeName());String ownerPhoto931=cloudProfilePhoto868();if(ownerPhoto931.isEmpty()&&user.getPhotoUrl()!=null)ownerPhoto931=user.getPhotoUrl().toString();if(!ownerPhoto931.isEmpty())full.put("ownerPhoto",ownerPhoto931);full.put("category",category);full.put("theme","Classic");full.put("maxSeats",seats);full.put("maxMembers",100);full.put("audienceEnabled",true);full.put("isPrivate",priv);full.put("hasPassword",false);full.put("entranceMode",entranceMode);full.put("entryEpoch",entryEpoch);full.put("joinCode",joinCode);full.put("announcement",announcement);full.put("locked",false);full.put("muteAll",false);full.put("closed",false);full.put("createdAt",FieldValue.serverTimestamp());full.put("updatedAt",FieldValue.serverTimestamp());
        ref.set(full).addOnSuccessListener(v->finishRoomCreate921(ref,name,seats,priv))
            .addOnFailureListener(first->retryRoomCreateCompact921(ref,name,category,seats,priv,joinCode,entranceMode,entryEpoch,first));
    }
    private void retryRoomCreateCompact921(DocumentReference ref,String name,String category,int seats,boolean priv,String joinCode,String entranceMode,String entryEpoch,Exception first){
        Map<String,Object> compact=new HashMap<>();compact.put("name",name);compact.put("ownerUid",user.getUid());compact.put("ownerName",safeName());compact.put("category",category);compact.put("maxSeats",seats);compact.put("maxMembers",100);compact.put("audienceEnabled",true);compact.put("isPrivate",priv);compact.put("hasPassword",false);compact.put("entranceMode",entranceMode);compact.put("entryEpoch",entryEpoch);compact.put("joinCode",joinCode);compact.put("locked",false);compact.put("muteAll",false);compact.put("closed",false);compact.put("createdAt",FieldValue.serverTimestamp());compact.put("updatedAt",FieldValue.serverTimestamp());
        ref.set(compact).addOnSuccessListener(v->finishRoomCreate921(ref,name,seats,priv)).addOnFailureListener(second->retryRoomCreateLegacy921(ref,name,category,seats,priv,joinCode,entranceMode,entryEpoch,first,second));
    }
    private void retryRoomCreateLegacy921(DocumentReference ref,String name,String category,int seats,boolean priv,String joinCode,String entranceMode,String entryEpoch,Exception first,Exception second){
        Map<String,Object> legacy=new HashMap<>();legacy.put("name",name);legacy.put("ownerUid",user.getUid());legacy.put("ownerName",safeName());legacy.put("category",category);legacy.put("maxSeats",seats);legacy.put("isPrivate",priv);legacy.put("hasPassword",false);legacy.put("entranceMode",entranceMode);legacy.put("entryEpoch",entryEpoch);legacy.put("joinCode",joinCode);legacy.put("locked",false);legacy.put("muteAll",false);legacy.put("closed",false);legacy.put("createdAt",FieldValue.serverTimestamp());legacy.put("updatedAt",FieldValue.serverTimestamp());
        ref.set(legacy).addOnSuccessListener(v->finishRoomCreate921(ref,name,seats,priv)).addOnFailureListener(last->{roomCreateInFlight921=false;KingStability.nonFatal(this,"room-create-full",first);KingStability.nonFatal(this,"room-create-compact",second);KingStability.nonFatal(this,"room-create-legacy",last);roomJoinError891("Room create failed",last);renderCreateRoomPage();});
    }
    private void finishRoomCreate921(DocumentReference ref,String name,int seats,boolean priv){
        roomCreateInFlight921=false;if(partyUiDead())return;maxSeats=seats;
        if(pendingCreateCoverUri!=null){
            localCoverRoom10026=ref.getId();localCoverUri10026=pendingCreateCoverUri;
            if(storage!=null)uploadRoomCoverV600(ref,pendingCreateCoverUri);
            else toast("Room created, but photo upload needs Firebase Storage");
        }
        newlyCreatedServerRoom991=ref.getId();
        openCloudRoom(ref.getId(),name,user.getUid(),safeName(),priv,false,priv?"invite":"free","","","Classic");
    }
    private void uploadRoomCoverV600(DocumentReference room,Uri uri){
        if(room==null||uri==null||storage==null||user==null)return;String path="chat_media/"+user.getUid()+"/room_covers/"+room.getId()+"_"+System.currentTimeMillis()+".jpg";StorageReference ref=storage.getReference().child(path);ref.putFile(uri).continueWithTask(t->{if(!t.isSuccessful()){Exception e=t.getException();if(e!=null)throw e;}return ref.getDownloadUrl();}).addOnSuccessListener(u->room.update("coverUrl",u.toString(),"updatedAt",FieldValue.serverTimestamp())).addOnFailureListener(e->toast("Room cover upload failed: "+msg(e)));
    }
    private void chooseCreateCategory(String name){renderCreateRoomPage();}
    private void createCloudRoom(String name,String category) {
        createCloudRoom(name,category,8,false);
    }
    private void openCloudRoom(String id,String name,String hostUid,String hostName,boolean priv,boolean password,
                               String entranceMode,String entryEpoch,String cover,String theme) {
        ++inviteGeneration9989;
        if(!KingDocumentId10036.valid(id)){toast("Invalid Party Room ID");return;}
        if(cloudRoom&&roomId!=null&&!roomId.equals(id.trim()))unregisterMember();
        clearVoiceRejoin9957();
        revokeMicConsent9956();
        ++presenceGeneration967;
        // Do not leave a picker from the previous room attached to the new visit.
        if(giftShopDialog!=null)giftShopDialog.dismiss();
        if(liveEmojiSheet!=null)liveEmojiSheet.dismiss();
        partyAutoRepairUsed979=false;
        ++partyReconnectGeneration979;
        clearPartyReconnect979();
        duoPeer223=null;
        presenceSession967=java.util.UUID.randomUUID().toString();
        roomVisitStarted10026=System.currentTimeMillis();
        roomEffectClock.reset();
        seenLiveEmojiEventsV530.clear();
        roomVoicePolicyVerified=false;
        cloudflareVoiceReady10066=false;cloudflareVoiceConfigVerified10066=false;cloudflareVoiceConfigLoading10066=false;listenAfterVoiceCheck200=false;
        cloudflareVoiceConfigMessage10066="";cloudflareVoiceConfigSession10066="";
        cloudflareVoiceConfigCheckedAt10066=0L;++cloudflareVoiceConfigGeneration10066;
        roomId=id.trim(); micTogglePending968=false; giftSendPending971=false; roomName=name; ownerUid=hostUid; ownerName=hostName; cloudRoom=true; mySeat=-1; micOn=false; coHost=false; roomPrivate=priv; roomHasPassword=password;roomEntranceMode9931=entranceMode;roomEntryEpoch9936=entryEpoch; memberSeen=false; localRemovedSeats.clear(); lockedSeats.clear();
        passwordGrantAccepted=false;
        roomCoverUrl=cover;roomTheme=theme;
        roomFrame=KingRoomFrame.NONE;
        moderatorsOnlyChat=false;administratorMusicAllowed=true;
        musicUris.clear();musicNames.clear();musicRemoteUrls.clear();musicCloudIds.clear();retryMusic236.clear();
        processedEventIds.clear(); eventSnapshotReady=false;
        // Newly created host goes directly from Start Room to the verified Party.
        if(!roomId.equals(newlyCreatedServerRoom991))showJoiningRoom964();
        joinMemberThenOpen891();
    }
    private String deviceId891(){
        try{
            String id=android.provider.Settings.Secure.getString(getContentResolver(),android.provider.Settings.Secure.ANDROID_ID);
            return id==null?"unknown-device":id;
        }catch(Exception e){return "unknown-device";}
    }
    private Map<String,Object> memberPayload891(){
        LevelSystem.Snapshot p720=LevelSystem.read(this);String frame730=KingCosmetics.frame(this);
        Map<String,Object>d=new HashMap<>();d.put("uid",user.getUid());d.put("name",safeName());d.put("level",p720.level);
        // VIP is server-managed; rejoining a Party must not force it to zero.
        d.put("equippedFrame",frame730);d.put("entranceEffect",currentEntranceEffect());d.put("nameBadge","None");d.put("deviceId",deviceId891());d.put("sessionId",presenceSession967);d.put("online",true);try{d.put("appVersion",getPackageManager().getPackageInfo(getPackageName(),0).versionName);}
        catch(Exception ignored){d.put("appVersion","9.6.7");}
        d.put("voiceJoined",voiceConferenceConnected10065);
        String cloudPhoto868=cloudProfilePhoto868();if(!cloudPhoto868.isEmpty())d.put("photoUrl",cloudPhoto868);else if(user.getPhotoUrl()!=null)d.put("photoUrl",user.getPhotoUrl().toString());
        d.put("lastSeenAt",FieldValue.serverTimestamp());return d;
    }
    // Each join has its own Firestore room reference and generation. A listener
    // from a previous room must NEVER act on mutable roomId or user.
    private int presenceGeneration967;
    private String presenceSession967="";
    private boolean isActivePresence967(String expectedRoom,String expectedUid,int expectedGeneration){
        return db!=null && KingRoomPresence967.isActive(
            expectedRoom,expectedUid,expectedGeneration,roomId,
            user==null?null:user.getUid(),presenceGeneration967,
            cloudRoom,!isFinishing()&&!isDestroyed());
    }
    private int roomJoinGeneration966;
    private boolean isCurrentPartyJoin966(String requestedRoom966,String requestedUid966,int token966){
        return db!=null && KingPartyJoin966.current(
            requestedRoom966,requestedUid966,token966,
            roomId,user==null?null:user.getUid(),roomJoinGeneration966,
            cloudRoom,!isFinishing()&&!isDestroyed());
    }
    // A Firebase .get()/set() task can wait indefinitely on a slow/offline device.
    // Never leave a fullscreen spinner without Retry or an exit route.
    private final android.os.Handler partyJoinHandler977=
        new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable partyJoinTimeoutTask977;

    private void stopPartyJoinTimeout977(){
        if(partyJoinTimeoutTask977!=null){
            partyJoinHandler977.removeCallbacks(partyJoinTimeoutTask977);
            partyJoinTimeoutTask977=null;
        }
    }

    private void startPartyJoinTimeout977(String expectedRoom977,String expectedUid977,int token977){
        stopPartyJoinTimeout977();
        final long begin977=android.os.SystemClock.elapsedRealtime();
        partyJoinTimeoutTask977=()->{
            final String currentUid977=user==null?null:user.getUid();
            if(!KingPartyJoinTimeout977.waiting(expectedRoom977,roomId,
                    expectedUid977,currentUid977,token977,roomJoinGeneration966,
                    cloudRoom&&!isFinishing()&&!isDestroyed(),memberSeen))return;
            if(!KingPartyJoinTimeout977.expired(begin977,
                    android.os.SystemClock.elapsedRealtime()))return;
            KingCrashWatch958.mark(this,"party-member-join-timeout-977");
            showPartyJoinFailure977(
                "Firebase did not confirm room membership within 18 seconds.\n\n"+
                "Check internet, Google/Phone sign-in, and Firebase access rules. "+
                "You may retry or return to Home.");
        };
        partyJoinHandler977.postDelayed(partyJoinTimeoutTask977,
            KingPartyJoinTimeout977.JOIN_TIMEOUT_MS);
    }

    private void showPartyJoinFailure977(String reason977){
        if(isFinishing()||isDestroyed())return;
        stopPartyJoinTimeout977();
        ++roomJoinGeneration966; // Old Firebase read/write callbacks cannot reopen an abandoned room.
        ++partyReconnectGeneration979;
        clearPartyReconnect979();
        KingCrashWatch958.mark(this,"party-member-join-error-977");
        LinearLayout root977=new LinearLayout(this);
        root977.setOrientation(LinearLayout.VERTICAL);
        root977.setGravity(Gravity.CENTER);
        root977.setPadding(dp(22),dp(22),dp(22),dp(22));
        root977.setBackgroundColor(0xff172b36);
        TextView title977=tv("⚠  Party Room connection failed",20,Color.WHITE,true);
        title977.setGravity(Gravity.CENTER);
        root977.addView(title977,new LinearLayout.LayoutParams(-1,dp(90)));
        String actualUid979=user==null?"not signed in":user.getUid();
        String shownUid979=actualUid979.length()>8?actualUid979.substring(0,8)+"…":actualUid979;
        String hint979=KingPartyConnection979.status(KingNetwork.online(this),
            user!=null,true);
        String reasonUi979=(reason977==null?"Room verification unavailable":reason977);
        String version982="unknown";
        try{version982=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(Exception ignored){}
        final String support982=KingRoomCallback982.supportReport(
            version982,roomId==null?"none":shortId(roomId),shownUid979,
            reasonUi979,KingNetwork.online(this),user!=null);
        TextView detail977=tv(reasonUi979+"\n\n"+hint979+
            "\nRoom: "+(roomId==null?"none":shortId(roomId))+
            " • UID: "+shownUid979+
            "\nBoth phones: same KING Plus APK, two DIFFERENT Firebase accounts.",
            12,0xffd5e0e7,false);
        detail977.setGravity(Gravity.CENTER);
        root977.addView(detail977,new LinearLayout.LayoutParams(-1,dp(250)));
        TextView retry977=tv("↻  Retry secure connection",16,Color.WHITE,true);
        retry977.setGravity(Gravity.CENTER);
        retry977.setBackgroundColor(0xff12856d);
        LinearLayout.LayoutParams retryParams977=
            new LinearLayout.LayoutParams(-1,dp(52));
        retryParams977.setMargins(0,dp(14),0,0);
        root977.addView(retry977,retryParams977);
        TextView copy982=tv("📋  Copy connection report",15,Color.WHITE,true);
        copy982.setGravity(Gravity.CENTER);
        copy982.setBackgroundColor(0xff45587a);
        LinearLayout.LayoutParams copyParams982=
            new LinearLayout.LayoutParams(-1,dp(52));
        copyParams982.setMargins(0,dp(10),0,0);
        root977.addView(copy982,copyParams982);
        copy982.setOnClickListener(v->{
            try{
                android.content.ClipboardManager cb982=
                    (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                if(cb982==null){toast("Clipboard unavailable");return;}
                cb982.setPrimaryClip(android.content.ClipData.newPlainText(
                    "KING Plus Party connection report",support982));
                toast("Copied KING Plus connection report. Share it for troubleshooting.");
            }catch(Exception error){toast("Unable to copy Party report");}
        });
        TextView testConnection983=tv("🔌  Test Firebase / Party connection",15,Color.WHITE,true);
        testConnection983.setGravity(Gravity.CENTER);
        testConnection983.setBackgroundColor(0xff3c516b);
        LinearLayout.LayoutParams testParams983=new LinearLayout.LayoutParams(-1,dp(52));
        testParams983.setMargins(0,dp(10),0,0);
        root977.addView(testConnection983,testParams983);
        testConnection983.setOnClickListener(v->{
            if(isFinishing()||isDestroyed())return;
            Intent intent983=new Intent(this,KingConnection983Activity.class);
            if(roomId!=null&&!roomId.isEmpty())
                intent983.putExtra("roomInput983",roomId);
            startActivity(intent983);
        });
        retry977.setOnClickListener(v->{
            if(isFinishing()||isDestroyed())return;
            if(!KingNetwork.online(this)){
                toast("Internet is disconnected. Reconnect and retry.");return;
            }
            try{user=FirebaseAuth.getInstance().getCurrentUser();}
            catch(Exception ignored){}
            if(user==null||db==null||roomId==null||roomId.trim().isEmpty()){
                toast("Sign in and choose the Party again");
                returnToHome();return;
            }
            reconnectPartyFirestore979(true);
        });
        TextView back977=tv(stagedRoomSwitch==null?"←  Back to Party list":"←  Return to current Party",
            16,Color.WHITE,true);
        back977.setGravity(Gravity.CENTER);
        back977.setBackgroundColor(0xff324658);
        LinearLayout.LayoutParams backParams977=
            new LinearLayout.LayoutParams(-1,dp(52));
        backParams977.setMargins(0,dp(14),0,0);
        root977.addView(back977,backParams977);
        back977.setOnClickListener(v->returnToHome());
        setSafeContentView(root977);
    }

    private int partyReconnectGeneration979;
    private boolean partyReconnecting979;
    private boolean partyAutoRepairUsed979;
    private Runnable partyReconnectTimeout979;

    private void clearPartyReconnect979(){
        if(partyReconnectTimeout979!=null){
            partyJoinHandler977.removeCallbacks(partyReconnectTimeout979);
            partyReconnectTimeout979=null;
        }
        partyReconnecting979=false;
    }

    private boolean currentReconnect979(String expectedRoom979,String expectedUid979,int generation979){
        com.google.firebase.auth.FirebaseUser actual979=null;
        try{actual979=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();}
        catch(Exception ignored){}
        return KingPartyConnection979.canRejoin(expectedRoom979,roomId,
            expectedUid979,actual979==null?null:actual979.getUid(),
            generation979,partyReconnectGeneration979,
            !isFinishing()&&!isDestroyed(),cloudRoom&&!memberSeen);
    }

    private String firebaseProject986(){
        try{
            String id986=com.google.firebase.FirebaseApp.getInstance()
                .getOptions().getProjectId();
            return id986==null?"unknown":id986;
        }catch(Exception ignored){return "unknown";}
    }

    private void reconnectPartyFirestore979(boolean refreshToken979){
        if(isFinishing()||isDestroyed()||partyReconnecting979)return;
        if(db==null||!cloudRoom||roomId==null||roomId.trim().isEmpty()){
            showPartyJoinFailure977("Choose an active Party Room and sign in first.");return;
        }
        if(!KingNetwork.online(this)){
            showPartyJoinFailure977("Android reports no validated Internet connection. "+
                "Try mobile data instead of Wi-Fi, disable VPN/Private DNS, then tap Retry.");
            return;
        }
        try{user=com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();}
        catch(Exception ignored){user=null;}
        if(user==null){
            showPartyJoinFailure977("Firebase sign-in session is missing. "+
                "Go back and sign in using your Google/verified mobile account.");return;
        }
        final String expectedRoom979=roomId;
        final String expectedUid979=user.getUid();
        final int generation979=++partyReconnectGeneration979;
        partyReconnecting979=true;
        ++roomJoinGeneration966;  // Invalidate pending writes from previous offline attempt.
        stopPartyJoinTimeout977();
        showJoiningRoom964();
        KingCrashWatch958.mark(this,"party-firestore-network-recovery-979");
        partyReconnectTimeout979=()->{
            if(!currentReconnect979(expectedRoom979,expectedUid979,generation979))return;
            showPartyJoinFailure977("Firestore reconnect took more than 18 seconds. "+
                "Try switching Wi-Fi / mobile data or disabling VPN. "+
                "The Party Room was NOT joined without verification.");
        };
        partyJoinHandler977.postDelayed(partyReconnectTimeout979,18000L);
        db.enableNetwork()
            .addOnSuccessListener(v->{
                if(!currentReconnect979(expectedRoom979,expectedUid979,generation979))return;
                user.getIdToken(refreshToken979)
                    .addOnSuccessListener(token979->{
                        if(!currentReconnect979(expectedRoom979,expectedUid979,generation979))return;
                        db.collection("live_rooms").document(expectedRoom979)
                            .get(com.google.firebase.firestore.Source.SERVER)
                            .addOnSuccessListener(room979->{
                                if(!currentReconnect979(expectedRoom979,expectedUid979,generation979))return;
                                clearPartyReconnect979();
                                if(room979==null||!room979.exists()||
                                   Boolean.TRUE.equals(room979.getBoolean("closed"))){
                                    showPartyJoinFailure977("The exact Party Room was removed or closed. "+
                                        "Ask the host to share a new full Room invitation.");
                                    return;
                                }
                                if(room979.getString("ownerUid")==null){
                                    showPartyJoinFailure977("Room record has no valid Host UID. "+
                                        "Ask the Host to recreate the Room.");return;
                                }
                                // Never change the Room ID, signed-in account, room access
                                // or private/password checks while recovering transport.
                                joinMemberThenOpen891();
                            })
                            .addOnFailureListener(err979->{
                                if(currentReconnect979(expectedRoom979,expectedUid979,generation979))
                                    showPartyJoinFailure977(KingFirestoreRecovery986.guidance(
                                        err979 instanceof com.google.firebase.firestore.FirebaseFirestoreException
                                            ?((com.google.firebase.firestore.FirebaseFirestoreException)err979)
                                                .getCode().name():"UNKNOWN",
                                        err979==null?null:err979.getMessage(),
                                        firebaseProject986()));
                            });
                    })
                    .addOnFailureListener(err979->{
                        if(currentReconnect979(expectedRoom979,expectedUid979,generation979))
                            showPartyJoinFailure977("Your Firebase login token could not refresh: "+
                                msg(err979)+". Sign in again and retry.");
                    });
            })
            .addOnFailureListener(err979->{
                if(currentReconnect979(expectedRoom979,expectedUid979,generation979))
                    showPartyJoinFailure977("Could not enable Firebase network: "+msg(err979)+
                        ". Verify internet/VPN and try again.");
            });
    }

    private boolean firestoreTransportError979(Exception error979){
        String code979="";
        if(error979 instanceof com.google.firebase.firestore.FirebaseFirestoreException)
            code979=((com.google.firebase.firestore.FirebaseFirestoreException)error979)
                .getCode().name();
        return KingPartyConnection979.isRetryable(code979,error979==null?null:error979.getMessage());
    }

    private void joinMemberThenOpen891(){
        if(user==null||db==null||roomId==null||roomId.trim().isEmpty()||!cloudRoom){
            showPartyJoinFailure977("Sign in and choose an active Party Room to join.");
            return;
        }
        final String requestedRoom966=roomId;
        final String requestedUid966=user.getUid();
        final int requestToken966=++roomJoinGeneration966;
        final String joiningSession=presenceSession967,joiningDevice=deviceId891();
        // A success callback from creation is a SERVER write acknowledgement.
        // Reuse it only once, for the matching signed-in host and same room.
        final boolean newlyCreatedHost991=KingFreshHostRoom991.canWriteWithoutPreRead(
            newlyCreatedServerRoom991,requestedRoom966,
            ownerUid,requestedUid966,isOwner());
        newlyCreatedServerRoom991=null;
        startPartyJoinTimeout977(requestedRoom966,requestedUid966,requestToken966);
        final DocumentReference requestedRoomRef966=db.collection("live_rooms").document(requestedRoom966);
        final DocumentReference ref=requestedRoomRef966.collection("members").document(requestedUid966);
        final Runnable write=()->{
            if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966)||!hasSwitchSource())return;
            Map<String,Object> member=memberPayload891();
            member.put("joinedAt",FieldValue.serverTimestamp());
            ref.set(member,SetOptions.merge())
                .addOnSuccessListener(v->finishJoinWrite(requestedRoom966,requestedUid966,requestToken966,joiningSession,joiningDevice))
                .addOnFailureListener(error->{
                    if(isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))
                        retryMinimalMember921(ref,error,requestedRoom966,requestedUid966,requestToken966,joiningSession,joiningDevice);
                });
        };
        if(newlyCreatedHost991){
            // Skip only the pre-read after server-confirmed CREATE. Firestore still
            // validates member write, room access, bans and signed-in identity.
            write.run();
            return;
        }
        Runnable verifyMembership=()->{
            // Start the required room read in parallel with the membership read.
            final com.google.android.gms.tasks.Task<DocumentSnapshot> openingRoom219=
                requestedRoomRef966.get(com.google.firebase.firestore.Source.SERVER);
            // Only a new guest needs the result. Start it alongside the two mandatory reads.
            final com.google.android.gms.tasks.Task<com.google.firebase.firestore.AggregateQuerySnapshot> count228=
                isOwner()?null:requestedRoomRef966.collection("members").count().get(com.google.firebase.firestore.AggregateSource.SERVER);
            ref.get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(oldDoc->{
                    if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))return;
                    String oldDevice=oldDoc!=null&&oldDoc.exists()?oldDoc.getString("deviceId"):null;
                    String now=deviceId891();
                    if(oldDevice!=null&&!oldDevice.isEmpty()&&!oldDevice.equals(now)){
                        toast("Both phones use the same KING account: one member ID. Use separate Google accounts to appear as different people.");
                        verifyExistingRoomOpen10037(requestedRoomRef966,requestedRoom966,requestedUid966,requestToken966,write,openingRoom219);
                    }else if(oldDoc!=null&&oldDoc.exists())
                        verifyExistingRoomOpen10037(requestedRoomRef966,requestedRoom966,requestedUid966,requestToken966,write,openingRoom219);
                    else checkCrowdCapacity930(requestedRoomRef966,requestedRoom966,requestedUid966,requestToken966,write,openingRoom219,count228);
                })
                .addOnFailureListener(error->{
                    // The user may have returned to the lobby or switched rooms
                    // while Firebase was resolving this old query.
                    if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))return;
                    if(error instanceof com.google.firebase.firestore.FirebaseFirestoreException
                            &&((com.google.firebase.firestore.FirebaseFirestoreException)error).getCode()
                                ==com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED){
                        if(roomHasPassword&&!isOwner()&&!passwordGrantAccepted){
                            passwordRoomJoinDialog(requestedRoom966,requestedUid966,requestToken966);
                            return;
                        }
                        if(roomHasPassword&&!isOwner()){
                            showPartyJoinFailure977("The room server did not approve this account after password verification.");
                            return;
                        }
                        if(roomPrivate&&!isOwner()){
                            showPartyJoinFailure977("family".equals(roomEntranceMode9931)
                                ?"Verified KING Family membership required.":"follow".equals(roomEntranceMode9931)
                                ?"This room requires a connection with the Host.":"This private Party requires an invitation.");
                            return;
                        }
                    }
                    KingStability.nonFatal(this,"party-member-lookup-966",error);
                    if(firestoreTransportError979(error)&&!partyAutoRepairUsed979&&
                       KingNetwork.online(this)){
                        partyAutoRepairUsed979=true;
                        reconnectPartyFirestore979(false);
                        return;
                    }
                    roomJoinError891("Cannot verify signed-in Party membership",error);
                });
        };
        if("member_follow".equals(roomEntranceMode9931)&&!isOwner()){
            Map<String,Object> request=new HashMap<>();
            request.put("roomId",requestedRoom966);
            request.put("sessionId",joiningSession);
            com.google.firebase.functions.FirebaseFunctions.getInstance()
                .getHttpsCallable("preparePartyFollowAdmission").call(request)
                .addOnSuccessListener(result->{
                    if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))return;
                    Object reply=result.getData();
                    if(reply instanceof Map&&Boolean.TRUE.equals(((Map<?,?>)reply).get("ok")))verifyMembership.run();
                    else showPartyJoinFailure977("Room follow access could not be verified.");
                })
                .addOnFailureListener(error->{
                    if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))return;
                    com.google.firebase.functions.FirebaseFunctionsException.Code code=
                        error instanceof com.google.firebase.functions.FirebaseFunctionsException
                            ?((com.google.firebase.functions.FirebaseFunctionsException)error).getCode():null;
                    if(code==com.google.firebase.functions.FirebaseFunctionsException.Code.PERMISSION_DENIED)
                        showPartyJoinFailure977("Follow an active room member, or ask an active member to follow you.");
                    else if(code==com.google.firebase.functions.FirebaseFunctionsException.Code.NOT_FOUND)
                        showPartyJoinFailure977("Member follow entry is unavailable on this server.");
                    else showPartyJoinFailure977("Room follow access could not be verified. Retry when connected.");
                });
        }else verifyMembership.run();
    }
    private void verifyExistingRoomOpen10037(DocumentReference expectedRoom10037,String id10037,
                                            String uid10037,int token10037,Runnable proceed10037,com.google.android.gms.tasks.Task<DocumentSnapshot> openingRoom219){
        if(!isCurrentPartyJoin966(id10037,uid10037,token10037))return;
        openingRoom219
            .addOnSuccessListener(room10037->{
                if(!isCurrentPartyJoin966(id10037,uid10037,token10037))return;
                if(room10037==null||!room10037.exists()
                    ||Boolean.TRUE.equals(room10037.getBoolean("closed"))){
                    showPartyJoinFailure977("This Party Room is closed or no longer exists.");return;
                }
                if(!KingSixPages10038.roomOwnerMatches(ownerUid,room10037.getString("ownerUid"))){
                    showPartyJoinFailure977("Party host changed or account is invalid. Refresh the room list.");return;
                }
                proceed10037.run();
            })
            .addOnFailureListener(error10037->{
                if(isCurrentPartyJoin966(id10037,uid10037,token10037))
                    roomJoinError891("Could not verify Party Room status",error10037);
            });
    }
    private void checkCrowdCapacity930(DocumentReference expectedRoom966,
                                        String expectedId966,String expectedUid966,int token966,
                                        Runnable join,com.google.android.gms.tasks.Task<DocumentSnapshot> openingRoom219,
                                        com.google.android.gms.tasks.Task<com.google.firebase.firestore.AggregateQuerySnapshot> count228){
        if(!isCurrentPartyJoin966(expectedId966,expectedUid966,token966))return;
        // This reference was created from a nonempty room ID BEFORE scheduling
        // any callback. Never read mutable roomId from this async method.
        if(expectedRoom966==null){
            showPartyJoinFailure977("Invalid Party Room reference");return;
        }
        if(isOwner()){verifyExistingRoomOpen10037(expectedRoom966,expectedId966,expectedUid966,token966,join,openingRoom219);return;}
        // Fetch room state and member capacity together, not in two serial server
        // round-trips. Keep the existing signed-in room+generation guards.
        com.google.android.gms.tasks.Task<DocumentSnapshot> roomRead=
            openingRoom219;
        com.google.android.gms.tasks.Task<com.google.firebase.firestore.AggregateQuerySnapshot> memberRead=
            count228!=null?count228:expectedRoom966.collection("members").count().get(com.google.firebase.firestore.AggregateSource.SERVER);
        com.google.android.gms.tasks.Tasks.whenAll(roomRead,memberRead)
            .addOnSuccessListener(ignored->{
                if(!isCurrentPartyJoin966(expectedId966,expectedUid966,token966))return;
                DocumentSnapshot roomDoc10027=roomRead.getResult();
                com.google.firebase.firestore.AggregateQuerySnapshot members10027=memberRead.getResult();
                if(roomDoc10027==null||!roomDoc10027.exists()
                    ||Boolean.TRUE.equals(roomDoc10027.getBoolean("closed"))){
                    toast("This Party room is no longer available");returnToHome();return;
                }
                Object cap=roomDoc10027.get("maxMembers");
                Long cap10027=cap instanceof Number?((Number)cap).longValue():null;
                int limit10027=cap10027==null?100:(int)Math.max(10,Math.min(200,cap10027));
                maxMembers930=limit10027;
                if(members10027==null){showPartyJoinFailure977("Cannot verify Party Room members");return;}
                if(members10027.getCount()>=limit10027){
                    toast("This Party Room is full ("+limit10027+" users)");
                    returnToHome();return;
                }
                join.run();
            })
            .addOnFailureListener(error10027->{
                if(isCurrentPartyJoin966(expectedId966,expectedUid966,token966))
                    roomJoinError891("Could not verify Party room and member capacity",error10027);
            });
    }
    private Map<String,Object> minimalMember921(){
        Map<String,Object>m=new HashMap<>();m.put("uid",user.getUid());m.put("name",safeName());m.put("deviceId",deviceId891());m.put("sessionId",presenceSession967);m.put("joinedAt",FieldValue.serverTimestamp());m.put("lastSeenAt",FieldValue.serverTimestamp());return m;
    }
    private void retryMinimalMember921(DocumentReference ref,Exception fullError,
                                       String expectedRoom966,String expectedUid966,int token966,
                                       String session,String device){
        if(!isCurrentPartyJoin966(expectedRoom966,expectedUid966,token966)||!hasSwitchSource())return;
        ref.set(minimalMember921(),SetOptions.merge())
            .addOnSuccessListener(v->{
                if(isCurrentPartyJoin966(expectedRoom966,expectedUid966,token966))
                    KingStability.nonFatal(this,"member-full-fallback",fullError);
                finishJoinWrite(expectedRoom966,expectedUid966,token966,session,device);
            })
            .addOnFailureListener(last->{
                if(!isCurrentPartyJoin966(expectedRoom966,expectedUid966,token966))return;
                KingStability.nonFatal(this,"member-full",fullError);
                KingStability.nonFatal(this,"member-minimal",last);
                roomJoinError891("Could not join this Party Room",last);
            });
    }
    private void finishJoinWrite(String room,String uid,int join,String session,String device){
        if(isCurrentPartyJoin966(room,uid,join)){
            if(completeRoomSwitch(room))finishMemberJoin921();
            else unregisterPartySession(room,uid,session,device);
            return;
        }
        boolean sameVisit=cloudRoom&&!partyUiDead()&&room.equals(roomId)&&session.equals(presenceSession967)
            &&user!=null&&uid.equals(user.getUid());
        if(!sameVisit)unregisterPartySession(room,uid,session,device);
    }

    private void finishMemberJoin921(){
        if(isFinishing()||isDestroyed()||roomId==null||!cloudRoom||memberSeen)return;
        stopPartyJoinTimeout977();
        clearPartyReconnect979();
        memberSeen=true;
        final boolean listenWhenReady303=soundOn;
        roomVoiceOptedIn957=false;
        soundOn=false;
        // Membership is already acknowledged by Firestore. Render immediately;
        // owner seat confirmation remains server-authoritative and asynchronous.
        final String entryRoom287=roomId,entryUid287=user.getUid();
        final int entryVisit287=presenceGeneration967;
        finishPartyEntry287();
        // Mount room listeners before starting heartbeat or waiting for audio.
        listenRetries366=0;listenAfterVoiceCheck200=listenWhenReady303;
        refreshRoomAudio200();
        startHeartbeat900();
        partyJoinHandler977.post(()->{if(isActivePresence967(entryRoom287,entryUid287,entryVisit287))KingSoundFx.prepare(this);});
        if(isOwner()){
            changeCloudSeat190(1,false,true,confirmed287->{
                if(!isActivePresence967(entryRoom287,entryUid287,entryVisit287))return;
                if(confirmed287){
                    seatUids.put(1,entryUid287);seatNames.put(1,safeName());seatMics.put(1,false);
                    mySeat=1;micOn=false;refreshMicControl();
                }
            });
        }
    }
    private String royalArrival287(String name){return "✦ "+safe(name,"Guest")+" entered the Royal Party ✦";}
    private void finishPartyEntry287(){
        renderParty();
        addEvent("join",royalArrival287(safeName()));
        if(user!=null){
            final String room=roomId,uid=user.getUid();
            final int visit=presenceGeneration967;
            requestChatBadges197(uid);
            KingLiveDp331.sync337(uid,-1);
            partyJoinHandler977.postDelayed(()->{
                if(isActivePresence967(room,uid,visit))showEntranceEffect(safeName());
            },80);
            partyJoinHandler977.postDelayed(()->{
                if(isActivePresence967(room,uid,visit))openRequestedPanel940();
            },650);
        }
    }
    private void startHeartbeat900(){
        heartbeat900();
        scheduleHeartbeat();
    }
    private void scheduleHeartbeat(){
        stopHeartbeat900();
        onlineHandler900.postDelayed(onlineTick900,20000);
    }
    private void stopHeartbeat900(){onlineHandler900.removeCallbacks(onlineTick900);}
    private void heartbeat900(){
        if(!cloudRoom||db==null||user==null||roomId==null||roomId.trim().isEmpty()||!memberSeen)return;
        final String expectedRoom=roomId,uid=user.getUid(),session=presenceSession967;
        final int generation=presenceGeneration967;
        final DocumentReference room=db.collection("live_rooms").document(expectedRoom);
        final DocumentReference member=room.collection("members").document(uid);
        final Object flight=heartbeatFlight184.begin(generation);
        if(flight==null)return;
        final Map<String,Object> profile=memberPayload891();
        profile.remove("uid");
        profile.remove("sessionId");
        profile.remove("deviceId");
        db.runTransaction(tx->{
            DocumentSnapshot currentRoom=tx.get(room);
            if(!currentRoom.exists()||Boolean.TRUE.equals(currentRoom.getBoolean("closed")))return "closed";
            DocumentSnapshot current=tx.get(member);
            if(!current.exists()||!uid.equals(current.getString("uid")))return "missing";
            if(!session.equals(current.getString("sessionId")))return "replaced";
            tx.update(member,profile);
            // A room may be months old. Publish activity only with a verified owner visit.
            if(uid.equals(currentRoom.get("ownerUid"))){
                Object pulse=currentRoom.get("hostActiveAt345");
                Object previous=current.get("lastSeenAt");
                if(!(pulse instanceof com.google.firebase.Timestamp)||
                   !(previous instanceof com.google.firebase.Timestamp)||
                   ((com.google.firebase.Timestamp)previous).getSeconds()-
                       ((com.google.firebase.Timestamp)pulse).getSeconds()>=18L||
                   (current.get("joinedAt") instanceof com.google.firebase.Timestamp&&
                    ((com.google.firebase.Timestamp)current.get("joinedAt")).compareTo((com.google.firebase.Timestamp)pulse)>0)){
                    tx.update(room,"hostActiveAt345",FieldValue.serverTimestamp());
                }
            }
            return "synced";
        }).addOnSuccessListener(status->{
            if(!heartbeatFlight184.finish(flight)||!isActivePresence967(expectedRoom,uid,generation))return;
            if("closed".equals(status)){
                toast("This Party Room is closed");leaveRoom();
            }else if("replaced".equals(status)){
                leaveReplacedRoom();
            }else if("missing".equals(status)){
                setOnlineState900(false,"Membership needs confirmation");
                verifyMissingMemberAndOfferRejoin10077(expectedRoom,uid,generation,roomListenerGeneration982);
            }else{
                setOnlineState900(true,"Online • synced");
                cleanupStaleRoom910();
                if(voiceReconnectPending9957)verifyAndRejoinVoice9957();
            }
        }).addOnFailureListener(error->{
            if(!heartbeatFlight184.finish(flight)||!isActivePresence967(expectedRoom,uid,generation))return;
            setOnlineState900(false,"Waiting for room sync");
            KingStability.nonFatal(this,"party-heartbeat",error);
        });
    }

    private void leaveReplacedRoom(){
        toast("This KING account opened the room on another device.");
        leaveRoom();
    }

    private void cleanupStaleRoom910(){
        if(!isOwner()||db==null||roomId==null||user==null||roomId.isEmpty())return;
        long now967=System.currentTimeMillis();
        if(now967-lastCleanup910<60000L)return;
        lastCleanup910=now967;
        final String expectedRoom967=roomId,expectedUid967=user.getUid(),owner967=ownerUid;
        final int generation967=presenceGeneration967;
        final DocumentReference expectedRoomRef967=db.collection("live_rooms").document(expectedRoom967);
        // Server-only reads prevent cached stale snapshots from evicting valid remote members.
        expectedRoomRef967.collection("members").get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(members967->{
                if(!isActivePresence967(expectedRoom967,expectedUid967,generation967)||!isOwner())return;
                for(DocumentSnapshot m967:members967.getDocuments()){
                    String uid967=m967.getId();
                    com.google.firebase.Timestamp last967=m967.getTimestamp("lastSeenAt");
                    boolean stale967=last967!=null
                        // Keep transient mobile-network drops from removing a live
                        // member before Firestore can reconnect and refresh presence.
                        && KingRoomPresence967.isStale(last967.toDate().getTime(),now967,300000L);
                    if(stale967&&!uid967.equals(owner967)){
                        // Re-read the current member and its seats atomically before
                        // cleanup. A reconnect may refresh lastSeenAt after this
                        // server scan but before its cleanup callback runs.
                        cleanupStaleMember910(expectedRoomRef967,uid967,
                            expectedRoom967,expectedUid967,generation967,owner967);
                    }
                }
            })
            .addOnFailureListener(e->{
                if(isActivePresence967(expectedRoom967,expectedUid967,generation967))
                    KingStability.nonFatal(this,"stale-scan",e);
            });
    }
    private void cleanupStaleMember910(DocumentReference roomRef,String candidateUid,
            String expectedRoom,String expectedUid,int expectedGeneration,String expectedOwner){
        if(roomRef==null||candidateUid==null||candidateUid.isEmpty()
            ||candidateUid.equals(expectedOwner)
            ||!isActivePresence967(expectedRoom,expectedUid,expectedGeneration)||!isOwner())return;
        DocumentReference memberRef=roomRef.collection("members").document(candidateUid);
        java.util.ArrayList<DocumentReference> seatRefs=new java.util.ArrayList<>();
        for(int seatNo=1;seatNo<=KingPartyLiveSeats9970.MAX_SEAT_ID;seatNo++)
            seatRefs.add(roomRef.collection("seats").document(String.valueOf(seatNo)));
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(memberRef);
            if(!current.exists()||!candidateUid.equals(current.getString("uid")))return 0;
            com.google.firebase.Timestamp seen=current.getTimestamp("lastSeenAt");
            long checkedAt=System.currentTimeMillis();
            if(seen==null||!KingRoomPresence967.isStale(
                    seen.toDate().getTime(),checkedAt,300000L))return 0;
            java.util.ArrayList<DocumentSnapshot> currentSeats=new java.util.ArrayList<>();
            for(DocumentReference seatRef:seatRefs)currentSeats.add(tx.get(seatRef));
            int deletedSeats=0;
            for(int i=0;i<seatRefs.size();i++){
                DocumentSnapshot seat=currentSeats.get(i);
                if(seat.exists()&&candidateUid.equals(seat.getString("uid"))){
                    tx.delete(seatRefs.get(i));deletedSeats++;
                }
            }
            tx.delete(memberRef);
            return deletedSeats+1;
        }).addOnFailureListener(error->{
            if(isActivePresence967(expectedRoom,expectedUid,expectedGeneration))
                KingStability.nonFatal(this,"stale-member-transaction",error);
        });
    }
    private void setOnlineState900(boolean ok,String text){if(onlineStateLabel900!=null){onlineStateLabel900.setText((ok?"● ":"● ")+text);onlineStateLabel900.setTextColor(ok?0xff4ff0a3:0xffff9a9a);}}
    private void ensureRoomMembership900(){
        if(!cloudRoom||db==null||user==null||roomId==null||roomId.isEmpty()||!memberSeen)return;
        final String expectedRoom=roomId,uid=user.getUid();
        final int generation=presenceGeneration967;
        db.collection("live_rooms").document(expectedRoom).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(room->{
                if(!isActivePresence967(expectedRoom,uid,generation))return;
                if(!room.exists()||Boolean.TRUE.equals(room.getBoolean("closed"))){
                    toast("This Party Room is closed");
                    leaveRoom();
                    return;
                }
                heartbeat900();
            }).addOnFailureListener(error->{
                if(isActivePresence967(expectedRoom,uid,generation))setOnlineState900(false,"Waiting for room connection");
            });
    }
    private void setVoicePresence900(boolean joined){
        if(!cloudRoom||db==null||user==null||roomId==null)return;
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        if(current==null||!user.getUid().equals(current.getUid()))return;
        final String uid=user.getUid(),session=presenceSession967;
        final boolean connected=joined&&voiceConferenceConnected10065;
        final DocumentReference member=db.collection("live_rooms").document(roomId).collection("members").document(uid);
        db.runTransaction(tx->{
            DocumentSnapshot existing=tx.get(member);
            if(existing.exists()&&uid.equals(existing.getString("uid"))&&session.equals(existing.getString("sessionId"))){
                Map<String,Object> changes=new HashMap<>();changes.put("voiceJoined",connected);changes.put("lastSeenAt",FieldValue.serverTimestamp());tx.update(member,changes);
            }
            return null;
        }).addOnFailureListener(error->KingStability.nonFatal(this,"voice-presence",error));
    }
    private void onlineDiagnostics900(){
        if(user==null||db==null||roomId==null){toast("Open a signed-in live Party Room first");return;}
        final String project;try{project=String.valueOf(com.google.firebase.FirebaseApp.getInstance().getOptions().getProjectId());}catch(Exception e){toast("Firebase not ready");return;}
        DocumentReference room=db.collection("live_rooms").document(roomId),member=room.collection("members").document(user.getUid());
        room.get().addOnSuccessListener(rd->member.get().addOnSuccessListener(md->room.collection("messages").limit(1).get().addOnSuccessListener(q->{
            String text="Firebase project: "+project+"\nRoom ID: "+roomId+"\nRoom Code: "+shortId()+"\nSigned in: YES\nRoom readable: "+(rd!=null&&rd.exists()?"YES":"NO")+"\nMembership: "+(md!=null&&md.exists()?"YES":"NO")+"\nMessages readable: YES\nMembers seen: "+liveMemberCount+"/"+maxMembers930+"\nStage seats: "+seatNames.size()+"/"+maxSeats+"\nMy seat: "+(mySeat>0?mySeat:"audience")+"\n\nIf the second phone shows permission denied, Firestore Security Rules are still not deployed.";
            new AlertDialog.Builder(this).setTitle("🧪 Online diagnostics").setMessage(text).setPositiveButton("Refresh membership",(d,w)->ensureRoomMembership900()).setNeutralButton("Share Room",(d,w)->shareRoom()).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->roomJoinError891("Message sync test failed",e))).addOnFailureListener(e->roomJoinError891("Membership test failed",e))).addOnFailureListener(e->roomJoinError891("Room backend test failed",e));
    }

    private void roomJoinError891(String title,Exception e){
        if(cloudRoom&&roomId!=null&&!memberSeen){
            showPartyJoinFailure977(title+"\n"+msg(e));
            return;
        }

        String detail=msg(e);String lower=detail.toLowerCase(java.util.Locale.US);
        String hint=(lower.contains("permission")||lower.contains("denied"))
            ?"Firebase backend permission denied. The latest Firestore rules must be deployed to project king-plus-2f365."
            :"Check internet, sign-in and that both phones use the same KING Plus Firebase project.";
        KingStability.nonFatal(this,"party-join",e);
        new AlertDialog.Builder(this).setTitle(title).setMessage(detail+"\n\n"+hint)
            .setPositiveButton("OK",null).setNeutralButton("Try Room Code",(d,w)->joinRoomByCode891()).show();
    }
    private void joinRoomByCode891(){
        if(user==null||db==null){requireSignInForCreate();return;}
        final EditText input=new EditText(this);input.setHint("6-digit code or KINGROOM:full-id");input.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("Join KING Party").setMessage("Paste the Room Code or full Room ID shared by the host.").setView(input)
            .setNegativeButton("Cancel",null).setPositiveButton("Join",(d,w)->{
                String raw=input.getText().toString().trim();if(raw.isEmpty())return;
                if(raw.startsWith("KINGROOM:"))raw=raw.substring("KINGROOM:".length()).trim();
                final String token=raw;
                if(token.length()>10&&!token.contains(" ")){joinRoomDocument891(token);return;}
                db.collection("live_rooms").whereEqualTo("joinCode",token).limit(5).get().addOnSuccessListener(q->{
                    if(q!=null&&!q.isEmpty()){openRoomDoc891(q.getDocuments().get(0));return;}
                    fallbackFindRoom891(token);
                }).addOnFailureListener(e->fallbackFindRoom891(token));
            }).show();
    }
    private void fallbackFindRoom891(String token){
        db.collection("live_rooms").limit(100).get().addOnSuccessListener(q->{
            for(DocumentSnapshot d:q.getDocuments()){
                if(Boolean.TRUE.equals(d.getBoolean("closed")))continue;
                String code=str(d,"joinCode",shortId(d.getId()));
                if(token.equalsIgnoreCase(code)||token.equalsIgnoreCase(shortId(d.getId()))||token.equalsIgnoreCase(d.getId())||token.equalsIgnoreCase(str(d,"name",""))){openRoomDoc891(d);return;}
            }
            toast("Room not found. Ask host to share the full KINGROOM ID.");
        }).addOnFailureListener(e->roomJoinError891("Room lookup failed",e));
    }
    private void joinRoomDocument891(String id){
        db.collection("live_rooms").document(id).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(d->{if(d==null||!d.exists()||Boolean.TRUE.equals(d.getBoolean("closed"))){toast("Room not found or already closed");return;}openRoomDoc891(d);}).addOnFailureListener(e->roomJoinError891("Room lookup failed",e));
    }
    private void openRoomDoc891(DocumentSnapshot room){
        if(room==null||!room.exists()||Boolean.TRUE.equals(room.getBoolean("closed"))){
            toast("Room not found or already closed.");return;
        }
        String owner=room.getString("ownerUid");
        if(user!=null&&user.getUid().equals(owner)&&str(room,"joinCode","").isEmpty()){
            room.getReference().update("joinCode",shortId(room.getId()))
                .addOnFailureListener(e->KingStability.nonFatal(this,"room-code-backfill-970",e));
        }
        openCloudRoom(room.getId(),str(room,"name","Live Party"),owner,str(room,"ownerName","Host"),
            Boolean.TRUE.equals(room.getBoolean("isPrivate")),Boolean.TRUE.equals(room.getBoolean("hasPassword")),
            str(room,"entranceMode","legacy"),str(room,"entryEpoch",""),
            str(room,"coverUrl",str(room,"roomPhotoUrl","")),str(room,"theme","Classic"));
    }

    private void passwordRoomJoinDialog(String room,String uid,int generation){
        if(!isCurrentPartyJoin966(room,uid,generation))return;
        stopPartyJoinTimeout977();
        EditText field=new EditText(this);
        field.setHint("Room password");
        field.setSingleLine(true);
        field.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Private Party").setView(field)
            .setNegativeButton("Cancel",(d,w)->returnToHome()).setPositiveButton("Join",null).create();
        passwordJoinDialog=dialog;
        dialog.setOnCancelListener(d->{if(isCurrentPartyJoin966(room,uid,generation))returnToHome();});
        dialog.setOnDismissListener(d->{if(passwordJoinDialog==dialog)passwordJoinDialog=null;});
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(!isCurrentPartyJoin966(room,uid,generation)){dialog.dismiss();return;}
            String password=field.getText().toString();
            if(password.length()<4){field.setError("Enter the room password.");return;}
            String proof=passwordProof(room,password);
            if(proof.isEmpty()){field.setError("Password verification unavailable.");return;}
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            Map<String,Object> access=new HashMap<>();
            access.put("uid",uid);access.put("passwordHash",proof);
            access.put("entryEpoch",roomEntryEpoch9936);access.put("createdAt",FieldValue.serverTimestamp());
            db.collection("live_rooms").document(room).collection("access").document(uid).set(access)
                .addOnSuccessListener(vv->{
                    if(!isCurrentPartyJoin966(room,uid,generation))return;
                    passwordGrantAccepted=true;
                    dialog.dismiss();joinMemberThenOpen891();
                }).addOnFailureListener(error->{
                    if(!isCurrentPartyJoin966(room,uid,generation)||!dialog.isShowing())return;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    field.setError("Password or room access could not be verified.");
                });
        });
    }
    private String passwordProof(String id,String password){
        try{
            java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
            byte[] bytes=md.digest((id+"::"+password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format("%02x",b));return out.toString();
        }catch(Exception e){return "";}
    }
    void openLocalRoom(String name,String hostName) { openLocalRoom(name,hostName,"Chat"); }
    private void openLocalRoom(String name,String hostName,String category) {
        roomName=name; roomCategory=category; roomTheme=prefs.getString("theme_"+name,"Classic"); maxSeats=prefs.getInt("maxSeats_"+name,8); roomId="local_"+Math.abs(name.hashCode()); ownerName=hostName; ownerUid=null; cloudRoom=false; localRemovedSeats.clear();
        loadRoomPersonalSettings();
        processedEventIds.clear(); eventSnapshotReady=false;
        mySeat=isOwner()?1:prefs.getInt("seat_"+roomId,-1); micOn=!isOwner()&&prefs.getBoolean("mic_"+roomId,false); roomLocked=prefs.getBoolean("locked_"+roomId,false);
        muteAll=prefs.getBoolean("mute_"+roomId,false); announcement=prefs.getString("notice_"+roomId,"Welcome to KING Plus • Be friendly and have fun"); renderParty();
    }

    private void showJoiningRoom964(){
        KingCrashWatch958.mark(this,"party-member-sync-964");
        LinearLayout waiting964=new LinearLayout(this);
        waiting964.setOrientation(LinearLayout.VERTICAL);
        waiting964.setPadding(dp(20),dp(20),dp(20),dp(20));
        waiting964.setGravity(Gravity.CENTER);
        waiting964.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0xff110e25,0xff30204b,0xff111126}));
        TextView crown219=tv("♛   KING PLUS",22,0xffffd68a,true);
        crown219.setGravity(Gravity.CENTER);waiting964.addView(crown219);
        TextView label964=tv("Opening your Party…",
            17,Color.WHITE,true);
        label964.setGravity(Gravity.CENTER);
        waiting964.addView(label964,new LinearLayout.LayoutParams(-1,dp(110)));
        android.widget.ProgressBar progress977=new android.widget.ProgressBar(this);
        LinearLayout.LayoutParams progressParams977=new LinearLayout.LayoutParams(dp(40),dp(40));
        progressParams977.gravity=Gravity.CENTER_HORIZONTAL;
        waiting964.addView(progress977,progressParams977);
        TextView hint977=tv(stagedRoomSwitch==null
            ?"If verification takes too long, you can return to Home."
            :"Your current Party stays open while we verify access.",12,0xffbdd3dd,false);
        hint977.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintParams977=new LinearLayout.LayoutParams(-1,dp(75));
        waiting964.addView(hint977,hintParams977);
        TextView diagnose985=tv("🔌  Test Firebase / Room connection",15,Color.WHITE,true);
        diagnose985.setGravity(Gravity.CENTER);
        diagnose985.setBackground(royalNeon9924(0xff392a53,0xff241939,0xffb8935d,18));
        diagnose985.setVisibility(View.GONE);hint977.setVisibility(View.GONE);
        waiting964.postDelayed(()->{if(waiting964.isAttachedToWindow()){
            diagnose985.setVisibility(View.VISIBLE);hint977.setVisibility(View.VISIBLE);
        }},4000);
        LinearLayout.LayoutParams diagnoseParams985=
            new LinearLayout.LayoutParams(-1,dp(52));
        diagnoseParams985.setMargins(0,dp(14),0,0);
        waiting964.addView(diagnose985,diagnoseParams985);
        diagnose985.setOnClickListener(v->{
            if(isFinishing()||isDestroyed())return;
            final String inspectingRoom985=roomId;
            // Abandon the join before opening a new Activity: never accept a
            // late Firebase membership/seat callback from the old screen.
            ++roomJoinGeneration966;
            ++partyReconnectGeneration979;
            clearPartyReconnect979();
            stopPartyJoinTimeout977();
            resetPartySession();
            Intent connection985=new Intent(this,KingConnection983Activity.class);
            if(inspectingRoom985!=null&&!inspectingRoom985.trim().isEmpty())
                connection985.putExtra("roomInput983",inspectingRoom985);
            startActivity(connection985);finish();
        });
        TextView back977=tv("←  Cancel and return to Home",15,Color.WHITE,true);
        back977.setGravity(Gravity.CENTER);
        back977.setBackgroundColor(0xff314659);
        LinearLayout.LayoutParams backParams977=new LinearLayout.LayoutParams(-1,dp(52));
        backParams977.setMargins(0,dp(16),0,0);
        waiting964.addView(back977,backParams977);
        back977.setOnClickListener(v->returnToHome());
        FrameLayout gate228=new FrameLayout(this);
        KingRoomStageView view228=new KingRoomStageView(this,roomTheme);
        view228.setRoyalStage(true);
        gate228.addView(view228,new FrameLayout.LayoutParams(-1,-1));
        waiting964.setBackgroundColor(0x62070619);
        gate228.addView(waiting964,new FrameLayout.LayoutParams(-1,-1));
        KingTrim228.gild(crown219);
        diagnose985.setVisibility(View.GONE);hint977.setVisibility(View.GONE);
        waiting964.postDelayed(()->{
            if(waiting964.isAttachedToWindow()){
                diagnose985.setVisibility(View.VISIBLE);hint977.setVisibility(View.VISIBLE);
            }
        },2800);
        setSafeContentView(gate228);
    }

    private void shareRealRoom996(){
        if(!cloudRoom||!memberSeen||roomId==null||user==null
            ||KingRoomInvite959.parse(roomId).isEmpty()){
            toast("Join a real Firebase Room before sharing");return;
        }
        final String liveRoom=roomId;
        final String joinCode=shortId(liveRoom);
        final String invite="🎉 Join my KING Plus Party: "+
            (roomName==null?"KING Party":roomName)+
            "\nKINGROOM:"+liveRoom+
            "\n"+KingRoomInvite959.link(liveRoom)+
            "\n6-digit Join Code: "+joinCode;
        new AlertDialog.Builder(this)
            .setTitle("Share this Party with friends")
            .setMessage("Share the FULL Room ID; friends can open People → Join Party ID. "+
                "Private rooms still require access.")
            .setItems(new String[]{"↗ Share invitation",
                   "📋 Copy complete Room invite","📋 Copy six-digit Join Code"},(d,option)->{
                if(option==0){
                    Intent share=new Intent(Intent.ACTION_SEND);
                    share.setType("text/plain");
                    share.putExtra(Intent.EXTRA_TEXT,invite);
                    startActivity(Intent.createChooser(share,"Share KING Party"));
                }else{
                    android.content.ClipboardManager clipboard=
                        (android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
                    if(clipboard!=null)clipboard.setPrimaryClip(
                        android.content.ClipData.newPlainText("KING Party invite",
                            option==1?invite:joinCode));
                    toast("Party invitation copied");
                }
            }).setNegativeButton("Close",null).show();
    }

    private void renderParty() {
        KingCrashWatch958.mark(this,"party-render");
        // Store only a SERVER-verified joined Room for the current signed-in
        // account, never a local/fake/private bypass or unconfirmed lobby room.
        if(cloudRoom&&memberSeen&&roomId!=null&&user!=null
               &&!KingRoomInvite959.parse(roomId).isEmpty()){
            getSharedPreferences("MainActivity",MODE_PRIVATE).edit()
                .putString("last_live_room_id_992",roomId)
                .putString("last_live_room_name_992",roomName==null?"KING Party":roomName)
                .putString("last_live_room_account_992",user.getUid())
                .apply();
        }
        clearListeners();
        if(cloudRoom)recordRoomVisit940();

        FrameLayout shell = new FrameLayout(this);
        shell.setBackground(premiumRoomBackground());
        addRoomBackgroundGlow(shell);
        roomStageArt=new KingRoomStageView(this,roomTheme);
        roomStageArt.setFrame(user!=null&&user.getUid().equals(verifiedOwner235)?roomFrame:KingRoomFrame.NONE);
        shell.addView(roomStageArt,new FrameLayout.LayoutParams(-1,-1));
        roomStageArt.setRoyalStage(true);

        LinearLayout roomRoot = new LinearLayout(this){
            @Override protected void onMeasure(int width,int height){
                if(roomStageControls instanceof ScrollView && roomStageControls.getParent()==this && seatsBox!=null){
                    int available=View.MeasureSpec.getSize(height);
                    int fixed=0;
                    for(int i=0;i<getChildCount();i++){
                        View child=getChildAt(i);
                        if(child==roomStageControls||child.getVisibility()==View.GONE)continue;
                        LinearLayout.LayoutParams lp=(LinearLayout.LayoutParams)child.getLayoutParams();
                        if(lp.weight==0)fixed+=(lp.height>=0?lp.height:dp(50))+lp.topMargin+lp.bottomMargin;
                    }
                    int full=seatsBox.getLayoutParams().height;
                    if(full>0&&available>0){
                        int cap=Math.max(dp(48),available-fixed-dp(chatKeyboard265?64:90));
                        roomStageControls.getLayoutParams().height=Math.min(full,cap);
                        roomStageControls.setVerticalScrollBarEnabled(full>cap);
                    }
                }
                super.onMeasure(width,height);
            }
        };
        roomRoot.setOrientation(LinearLayout.VERTICAL);
        roomRoot.setPadding(0,0,0,0);
        FrameLayout.LayoutParams roomRootLp = new FrameLayout.LayoutParams(-1,-1);
        final int composerHeight=52;
        roomRootLp.bottomMargin=0;
        shell.addView(roomRoot, roomRootLp);

        // Top header: back, room title + online count, share, menu.
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(4),0,dp(4),0);
        TextView back=tv("‹",30,Color.WHITE,true);
        back.setGravity(Gravity.CENTER);back.setPadding(0,0,0,0);
        back.setContentDescription("Leave Party");
        back.setOnClickListener(v->confirmLeave940());
        back.setOnLongClickListener(v->{minimizeParty();return true;});
        
        head.addView(back,new LinearLayout.LayoutParams(dp(36),dp(36)));
        roomHeaderCover=new ImageView(this);
        roomHeaderCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        roomHeaderCover.setBackground(bg(0x01543c66,12));
        roomHeaderCover.setClipToOutline(true);
        roomHeaderCover.setContentDescription("Room cover");
        roomHeaderCover.setOnClickListener(v->roomInfoDialog());
        FrameLayout coverFrame=new FrameLayout(this);
        roomCoverFallback=tv("♛",22,0xffffdf8c,true);
        roomCoverFallback.setGravity(Gravity.CENTER);roomCoverFallback.setPadding(0,0,0,0);
        roomCoverFallback.setBackground(bg(0xff543c66,12));
        coverFrame.addView(roomCoverFallback,new FrameLayout.LayoutParams(-1,-1));
        coverFrame.addView(roomHeaderCover,new FrameLayout.LayoutParams(-1,-1));
        displayedRoomCover=null;
        int iconTarget=dp(KingNav.ACTION_HEIGHT_DP);
        int width251=getResources().getConfiguration().screenWidthDp;
        boolean small251=getResources().getConfiguration().screenHeightDp<690;
        back.setBackground(null);back.setText("←");back.setTextSize(23);
        LinearLayout title347=new LinearLayout(this);title347.setOrientation(LinearLayout.VERTICAL);
        roomHeaderTitle=tv(roomName,15,Color.WHITE,true);roomHeaderTitle.setSingleLine(true);
        roomHeaderTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
        roomHeaderTitle.setOnClickListener(v->roomInfoDialog());
        title347.addView(roomHeaderTitle,new LinearLayout.LayoutParams(-1,dp(25)));
        LinearLayout audience347=new LinearLayout(this);audience347.setGravity(Gravity.CENTER_VERTICAL);
        audience347.addView(coverFrame,new LinearLayout.LayoutParams(dp(19),dp(19)));
        viewerLabel=pill("…",0x30ffffff,this::membersDialog);
        viewerLabel.setPadding(dp(6),0,dp(6),0);viewerLabel.setTextSize(11);
        audience347.addView(viewerLabel,new LinearLayout.LayoutParams(-2,dp(20)));
        title347.addView(audience347,new LinearLayout.LayoutParams(-1,dp(21)));
        head.addView(title347,new LinearLayout.LayoutParams(0,-2,1));
        TextView share347=partyIconAction("➦","Invite to join the channel",this::invite347);
        share347.setBackground(bg(0x30ffffff,22));share347.setTextColor(Color.WHITE);
        head.addView(share347,new LinearLayout.LayoutParams(dp(40),dp(40)));
        TextView channel347=partyIconAction("☰","Room channel",this::channelPanel);
        channel347.setTextColor(Color.WHITE);
        head.addView(channel347,new LinearLayout.LayoutParams(dp(48),dp(44)));
        roomRoot.addView(head,new LinearLayout.LayoutParams(-1,dp(56)));refreshRoomHeader();
        // Rank / heart / edit bar.
        LinearLayout badges = new LinearLayout(this); badges.setGravity(Gravity.CENTER_VERTICAL); badges.setPadding(dp(14),dp(2),dp(14),dp(6));
        roomLevelLabel=pill("Room",0x44000000,this::roomRankingDialog);
        heartLevelLabel=pill("💖 Heart",0x44000000,this::pickMePanel940);
        onlineStateLabel900=pill("● Online",0xbf2a1d40,this::onlineDiagnostics900);
        onlineStateLabel900.setTextColor(0xff7ff4be);
        roomThemeIndicator=pill(themeIcon954()+" "+roomTheme,0xbf2a1d40,this::atmospherePanel);
        roomThemeIndicator.setTextColor(themeAccent954());
        TextView edit=pill(isOwner()?"▤ Edit":"Billboard",0x44000000,isOwner()?this::edit347:this::roomBillboardDialog);
        for(TextView badge:new TextView[]{roomLevelLabel,heartLevelLabel,edit}){
            badge.setPadding(dp(3),0,dp(3),0);badge.setTextSize(10);badge.setSingleLine(true);
            badge.setGravity(Gravity.CENTER);badge.setMinHeight(0);
            badge.setBackground(bg(0x40000000,12));
            badges.addView(badge,new LinearLayout.LayoutParams(0,dp(24),badge==edit?1f:1.6f));
        }
        roomBadges10067=badges;
        roomRoot.addView(badges,new LinearLayout.LayoutParams(-1,dp(32)));
        roomActions10067=null;
        invite224=pill("",0xff23564c,()->{});
        invite224.setSingleLine(true);invite224.setEllipsize(android.text.TextUtils.TruncateAt.END);
        invite224.setGravity(Gravity.CENTER);hideInvite224();
        roomRoot.addView(invite224,new LinearLayout.LayoutParams(-1,dp(44)));
        voiceStatus10065=(TextView)getLayoutInflater().inflate(R.layout.king_party_voice_status_10065,roomRoot,false);voiceStatus10065.setText(voiceConferenceConnected10065?"Voice connected":"Connect voice");
        voiceStatus10065.setBackground(royalNeon9924(0xe10c3941,0xe7081723,0x9890d9ce,18));voiceStatus10065.setMinHeight(dp(40));voiceStatus10065.setOnClickListener(v->{if(solo231!=null)endSolo231();else showVoiceConnection10065();});
        compactRoom=getResources().getConfiguration().screenHeightDp<680;
        LinearLayout stageControls=new LinearLayout(this);
        stageControls.setGravity(Gravity.CENTER_VERTICAL);
        stageControls.setPadding(dp(10),0,dp(10),0);
        roomStageControls=stageControls;
        stageControls.addView(voiceStatus10065,new LinearLayout.LayoutParams(0,dp(44),1));
        hostConsoleView=pill("Host Console",0x663f2857,this::openHostConsole);
        hostConsoleView.setTextSize(13);
        LinearLayout.LayoutParams consoleParams=new LinearLayout.LayoutParams(0,dp(48),1);
        consoleParams.setMarginStart(dp(6));
        hostConsoleContainer=new FrameLayout(this);
        hostConsoleContainer.addView(hostConsoleView,new FrameLayout.LayoutParams(-1,-1));
        stageControls.addView(hostConsoleContainer,new LinearLayout.LayoutParams(0,dp(34),1));
        // The existing real Host Console is attached in the center of the Royal stage by rebuildSeats().

        if(!requestedGame940.isEmpty()){
            TextView gamePrompt940=pill("🎮 "+requestedGame940+" • Open Room Games",0x553b1b6b,()->{
                openRoomGames740(requestedGame940);
            });
            gamePrompt940.setTextSize(11);
            roomRoot.addView(gamePrompt940,new LinearLayout.LayoutParams(-1,dp(34)));
        }

        // Hidden state labels retained for existing realtime/controller logic.
        roomLiveBadge=pill("👥 1 • 🎙 0",0x00302747,null); roomLiveBadge.setVisibility(View.GONE); roomRoot.addView(roomLiveBadge,new LinearLayout.LayoutParams(1,1));
        roomStateLabel=tv("",1,Color.TRANSPARENT,false); roomStateLabel.setVisibility(View.GONE); roomRoot.addView(roomStateLabel,new LinearLayout.LayoutParams(1,1)); refreshRoomState();
        supporterLabel=tv("",1,Color.TRANSPARENT,false); supporterLabel.setVisibility(View.GONE); roomRoot.addView(supporterLabel,new LinearLayout.LayoutParams(1,1));
        announcementLabel=tv("",1,Color.TRANSPARENT,false); announcementLabel.setVisibility(View.GONE); roomRoot.addView(announcementLabel,new LinearLayout.LayoutParams(1,1));
        seatRequestLabel=tv("",1,Color.TRANSPARENT,false); seatRequestLabel.setVisibility(View.GONE); roomRoot.addView(seatRequestLabel,new LinearLayout.LayoutParams(1,1));
        // Display over the seats rather than in a 1×1 invisible placeholder.
        // Attach after the FX layer so voice/game/gift notices are actually readable.
        reactionBanner=tv("",15,Color.WHITE,true);
        reactionBanner.setGravity(Gravity.CENTER);
        reactionBanner.setMaxLines(2);
        reactionBanner.setPadding(dp(16),dp(8),dp(16),dp(8));
        reactionBanner.setBackground(royalNeon9924(0xff9638d9,0xff4e147c,0xffffce66,18));
        reactionBanner.setVisibility(View.GONE);

        // The guest microphone grid adapts to the configured room capacity.
        seatsBox = new LinearLayout(this); seatsBox.setOrientation(LinearLayout.VERTICAL); seatsBox.setPadding(0,dp(4),0,dp(6));
        int displayDp9916=(int)(getResources().getDisplayMetrics().heightPixels/
            Math.max(1f,getResources().getDisplayMetrics().density));
        int seatsDp9916=displayDp9916<720?152:178;
        ScrollView stage251=new ScrollView(this);
        stage251.setVerticalScrollBarEnabled(true);stage251.setScrollbarFadingEnabled(false);
        stage251.addView(seatsBox,new ScrollView.LayoutParams(-1,-2));
        roomStageControls=stage251;
        roomRoot.addView(stage251,new LinearLayout.LayoutParams(-1,dp(small251||width251<370?152:184)));
        rebuildSeats(); // compute final row/avatar dimensions based on current screen

        // Chat + safety section takes the remaining height.
        LinearLayout chatSection = new LinearLayout(this); chatSection.setOrientation(LinearLayout.VERTICAL); chatSection.setPadding(dp(9),dp(4),dp(9),0);
        chatSection.setBackgroundColor(Color.TRANSPARENT);
        
        ScrollView chatScroll = new ScrollView(this); roomChatScroll=chatScroll; chatScroll.setFillViewport(true); chatScroll.setVerticalScrollBarEnabled(false); chatScroll.setBackgroundColor(Color.TRANSPARENT);
        LinearLayout chatContent = new LinearLayout(this); chatContent.setOrientation(LinearLayout.VERTICAL); chatContent.setPadding(0,dp(2),0,dp(2));
        feedBox = new LinearLayout(this); feedBox.setOrientation(LinearLayout.VERTICAL); chatContent.addView(feedBox); seedLocalFeed();
        liveChatRows.clear();messages252.clear();arrivals252.clear();
        chatBox = new LinearLayout(this); chatBox.setOrientation(LinearLayout.VERTICAL); chatContent.addView(chatBox); seedLocalChat();
        chatScroll.addView(chatContent,new ScrollView.LayoutParams(-1,-2));
        FrameLayout royalChatLayer=new FrameLayout(this);
        royalPoster=new ImageView(this);royalPoster.setScaleType(ImageView.ScaleType.FIT_CENTER);royalPoster.setAlpha(.09f);royalPoster.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams posterLp=new FrameLayout.LayoutParams((int)(getResources().getDisplayMetrics().widthPixels*.61f),-1,Gravity.END|Gravity.CENTER_VERTICAL);
        royalChatLayer.addView(royalPoster,posterLp);loadRoyalPoster();
        LinearLayout chatAndPromo198=new LinearLayout(this);chatAndPromo198.setGravity(Gravity.BOTTOM);
        chatAndPromo198.addView(chatScroll,new LinearLayout.LayoutParams(0,-1,1));
        partyPromo198=null;
        royalChatLayer.addView(chatAndPromo198,new FrameLayout.LayoutParams(-1,-1));
        chatSection.addView(royalChatLayer,new LinearLayout.LayoutParams(-1,0,1));

        HorizontalScrollView quickScroll = new HorizontalScrollView(this); quickScroll.setHorizontalScrollBarEnabled(false); quickScroll.setFillViewport(false);
        LinearLayout quick = new LinearLayout(this); quick.setOrientation(LinearLayout.HORIZONTAL); quick.setGravity(Gravity.CENTER_VERTICAL);
        addQuickChipV532(quick,"Nice to meet everyone!",composerBox);
        addQuickChipV532(quick,"Hi",composerBox);
        addQuickChipV532(quick,"Nice",composerBox);
        quickScroll.addView(quick,new HorizontalScrollView.LayoutParams(-2,dp(34)));
        roomQuickChat=quickScroll;
        // Quick replies remain available in the emoji panel.
        roomRoot.addView(chatSection,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout composer=new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(dp(4),0,dp(4),0);
        composer.setBackgroundColor(0x24110922);
        composerBox=new EditText(this);
        composerBox.setHint("Send a message...");
        composerBox.setContentDescription("Type a room message");
        composerBox.setTextColor(Color.WHITE);
        composerBox.setHintTextColor(0xffd4c8e5);
        composerBox.setSingleLine(true);
        composerBox.setTextSize(KingNav.ACTION_TEXT_SP);
        composerBox.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEND|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        composerBox.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        composerBox.setOnEditorActionListener((v,id,event)->{
            boolean enter265=event!=null&&event.getKeyCode()==android.view.KeyEvent.KEYCODE_ENTER;
            if(id!=android.view.inputmethod.EditorInfo.IME_ACTION_SEND&&!enter265)return false;
            if(enter265&&event.getAction()!=android.view.KeyEvent.ACTION_DOWN)return true;
            if(v==composerBox)sendMessage(composerBox);
            return true;
        });
        composerBox.setBackground(bg(0x59352945,24));
        composerBox.setPadding(dp(8),0,dp(8),0);
        composerBox.setOnFocusChangeListener((v,focused)->{
            if(!focused)return;
            ViewCompat.requestApplyInsets(shell);
            final ScrollView scroll=roomChatScroll;
            final int visit=presenceGeneration967;
            if(scroll!=null)scroll.postDelayed(()->{if(scroll==roomChatScroll&&visit==presenceGeneration967&&!partyUiDead())scroll.fullScroll(View.FOCUS_DOWN);},120);
        });
        composerBox.setMinWidth(0);
        final int bottomIcon197=dp(getResources().getConfiguration().screenWidthDp<360?36:40);
        roomAudio198=partyIconAction(soundOn?"🔊":"🔇","Room audio",this::toggleSound);
        chatExtraControls265.clear();chatKeyboard265=false;
        View more265=partyIconAction("＋","Play Center",()->tools251(stageControls,coverFrame));
        chatExtraControls265.add(more265);composer.addView(more265,new LinearLayout.LayoutParams(bottomIcon197,bottomIcon197));
        composer.addView(composerBox,new LinearLayout.LayoutParams(0,iconTarget,1));
        composer.addView(partyIconAction("😊","Emoji and reactions",this::showLiveEmojiPanelV530),
            new LinearLayout.LayoutParams(bottomIcon197,iconTarget));
        micLabel=partyIconAction("🎙","Microphone",this::chooseMic223);
        micLabel.setOnLongClickListener(v->{chooseDirectVoice278();return true;});
        LinearLayout.LayoutParams micSize=new LinearLayout.LayoutParams(iconTarget,iconTarget);
        micSize.gravity=Gravity.CENTER_VERTICAL;
        composer.addView(micLabel,new LinearLayout.LayoutParams(dp(48),Math.max(dp(48),iconTarget)));
        final EditText boundComposer185=composerBox;
        roomSendAction=partyIconAction("➤","Send message",()->sendMessage(boundComposer185));
        composer.addView(roomSendAction,new LinearLayout.LayoutParams(bottomIcon197,iconTarget));
        View games265=partyIconAction("","Templates, events and games",this::activityCenterPanel);
        games265.setBackground(new android.graphics.drawable.Drawable(){
            final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
            public void draw(android.graphics.Canvas canvas){
                ink.setColor(0xffffffff);android.graphics.Rect b=getBounds();float u=Math.min(b.width(),b.height())/10f;
                for(int i=-1;i<=1;i+=2)for(int j=-1;j<=1;j+=2){
                    float x=b.exactCenterX()+i*1.45f*u,y=b.exactCenterY()+j*1.45f*u;
                    canvas.drawRoundRect(x-u,y-u,x+u,y+u,.62f*u,.62f*u,ink);
                }
            }
            public void setAlpha(int a){ink.setAlpha(a);}
            public void setColorFilter(android.graphics.ColorFilter f){ink.setColorFilter(f);}
            public int getOpacity(){return android.graphics.PixelFormat.TRANSLUCENT;}
        });
        View gift265=art251(R.drawable.r251_gift,"Send a gift",this::giftShopPanel);
        chatExtraControls265.add(micLabel);chatExtraControls265.add(games265);chatExtraControls265.add(gift265);
        composer.addView(games265,new LinearLayout.LayoutParams(bottomIcon197,bottomIcon197));
        composer.addView(gift265,new LinearLayout.LayoutParams(bottomIcon197,bottomIcon197));
        TextView sendButton=roomSendAction;
        sendButton.setVisibility(View.VISIBLE);
        composerBox.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence value,int start,int count,int after){}
            public void afterTextChanged(android.text.Editable value){}
            public void onTextChanged(CharSequence value,int start,int before,int count){
                if(boundComposer185!=composerBox)return;
                chatDraftRevision185++;
                refreshChatSend265();
            }
        });
        refreshMicControl();
        refreshRoomChatAccess();
        LinearLayout bottom=new LinearLayout(this);bottom.setOrientation(LinearLayout.VERTICAL);
        royalGiftRibbon=makeRoyalGiftRibbon(); // Gift shop remains available through composer.
        bottom.addView(composer,new LinearLayout.LayoutParams(-1,dp(50)));
        roomRoot.addView(bottom,new LinearLayout.LayoutParams(-1,-2));

        partyShell940=shell;
        setSafeContentView(shell);
        // v9.5.7 diagnostic: native Jitsi must not start just because the room UI renders.
        if(roomVoiceOptedIn957)attachInRoomVoice940(shell);

        // Full-screen transparent live emoji overlay must remain above the room UI.
        liveEmojiStageV530 = new FrameLayout(this); liveEmojiStageV530.setElevation(dp(8)); liveEmojiStageV530.setClipChildren(false); liveEmojiStageV530.setClipToPadding(false); liveEmojiStageV530.setClickable(false); liveEmojiStageV530.setFocusable(false);
        FrameLayout.LayoutParams liveOverlayLpV531 = new FrameLayout.LayoutParams(-1,-1); liveOverlayLpV531.bottomMargin=dp(composerHeight); shell.addView(liveEmojiStageV530,liveOverlayLpV531);
        FrameLayout.LayoutParams bannerLp10006=new FrameLayout.LayoutParams(-1,-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);
        bannerLp10006.topMargin=dp(84);
        bannerLp10006.leftMargin=dp(18);bannerLp10006.rightMargin=dp(18);
        reactionBanner.setElevation(dp(9));
        shell.addView(reactionBanner,bannerLp10006);

        musicStatusLabel=tv(currentSong.isEmpty()?"":"🎵 "+currentSong,11,Color.WHITE,true); musicStatusLabel.setVisibility(View.GONE);
        musicStatusLabel.setSingleLine(true);
        musicStatusLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        musicStatusLabel.setGravity(Gravity.CENTER);
        musicStatusLabel.setBackground(bg(0xe02c193f,18));
        musicStatusLabel.setPadding(dp(12),0,dp(12),0);
        musicStatusLabel.setOnClickListener(v->{
            if(cloudRoom&&roomMusicPlayer==null&&!sharedMusicUrl.isEmpty())
                startSharedStream(sharedMusicUrl,currentSong,musicSync181.position(android.os.SystemClock.elapsedRealtime(),0),musicSync181.playing());
            showRoomMusicPlayer();
        });
        FrameLayout.LayoutParams songBadge343=new FrameLayout.LayoutParams(dp(186),dp(40),Gravity.BOTTOM|Gravity.START);
        songBadge343.bottomMargin=dp(composerHeight+5);songBadge343.leftMargin=dp(8);
        shell.addView(musicStatusLabel,songBadge343);
        updateMusicStatus();

        if(cloudRoom) attachCloudRoom();
        else { viewerLabel.setText("👥 —"); fillLocalSeats(); if(roomRoot!=null) roomRoot.postDelayed(()->showEntranceEffect(safeName()),250); }
    }

    private void quickReplyPanel(){
        if(!canSendRoomChat())return;
        final String openedRoom=roomId,openedUid=user==null?null:user.getUid();
        final int visit=presenceGeneration967;
        AlertDialog[] dialog={null};
        String[][] phrases={{"Nice to meet everyone!","😂😂😂","Hi","Nice"},
            {"Follow me","I like to meet new friends","Welcome!"},
            {"Love it ❤️","See you later","Tell me more"}};
        LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(10),dp(8),dp(10),dp(12));body.setBackground(bg(Color.WHITE,16));
        TextView title=tv("Quick Reply",16,0xff272437,true);title.setGravity(Gravity.CENTER);
        body.addView(title,new LinearLayout.LayoutParams(-1,dp(40)));
        for(String[] group:phrases){
            LinearLayout row=new LinearLayout(this);
            for(String phrase:group){
                TextView reply=tv(phrase,12,0xff302633,false);reply.setGravity(Gravity.CENTER);
                reply.setBackground(bg(0xfff8f6fa,10));row.addView(reply,new LinearLayout.LayoutParams(0,dp(48),1));
                reply.setOnClickListener(v->{
                    dialog[0].dismiss();
                    sendQuickChat185(phrase,openedRoom,openedUid,visit);
                });
            }
            body.addView(row);
        }
        dialog[0]=new AlertDialog.Builder(this).setView(body).create();dialog[0].show();
        android.view.Window window=dialog[0].getWindow();
        if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setGravity(Gravity.BOTTOM);window.setLayout(-1,-2);}
    }

    private void addQuickChipV532(LinearLayout row, String text, EditText ignored) {
        TextView chip = tv(text,11,0xffefdefd,false); chip.setGravity(Gravity.CENTER);
        chip.setBackground(royalNeon9924(0xff45265f,0xff281941,0x88c992e4,14)); chip.setPadding(dp(12),dp(4),dp(12),dp(4));
        final String room185=roomId,uid185=user==null?null:user.getUid();final int visit185=presenceGeneration967;
        chip.setOnClickListener(v->{ if(canUseChatVisit185(room185,uid185,visit185)&&composerBox!=null){ if(composerBox.length()!=0){toast("Send or clear your current message first.");return;}composerBox.setText(text); composerBox.setSelection(composerBox.getText().length()); } });
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(30)); lp.setMargins(0,dp(2),dp(6),dp(2)); row.addView(chip,lp);
    }

    private void applyRoomTheme(String theme){
        if(java.util.Objects.equals(roomTheme,theme))return;
        roomTheme=theme;
        if(roomStageArt!=null){roomStageArt.setTheme(theme);roomStageArt.setAlpha(1f);}
        if(partyShell940!=null)partyShell940.setBackground(premiumRoomBackground());
        if(roomThemeIndicator!=null){
            roomThemeIndicator.setText(themeIcon954()+" "+roomTheme);
            roomThemeIndicator.setTextColor(themeAccent954());
        }
        if(roomSendAction!=null)roomSendAction.setTextColor(0xffffdda0);
    }

    private void changeRoomTheme(String theme){
        if(!isOwner())return;
        if(!cloudRoom){
            prefs.edit().putString("theme_"+roomName,theme).apply();
            applyRoomTheme(theme);
            return;
        }
        updateRoomAppearance("theme",theme);
    }

    private void updateRoomAppearance(String field,Object value){
        if(!memberSeen||db==null||roomId==null||user==null||!isOwner())return;
        final String room=roomId,uid=user.getUid(),session=presenceSession967;
        final int visit=presenceGeneration967;
        final DocumentReference target=db.collection("live_rooms").document(room);
        if(!KingNetwork.online(this)){toast("Connect to change room atmosphere.");return;}
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(target),member=tx.get(target.collection("members").document(uid));
            if(!uid.equals(current.getString("ownerUid"))||!KingPartyChat185.serverAllows(current.exists(),
                Boolean.TRUE.equals(current.getBoolean("closed")),member.exists(),uid,session,member.getString("uid"),member.getString("sessionId")))
                throw new com.google.firebase.firestore.FirebaseFirestoreException("Room host session is no longer active",com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            tx.update(target,field,value,"updatedAt",FieldValue.serverTimestamp());return true;
        }).addOnSuccessListener(v->{if(isActivePresence967(room,uid,visit))toast("Room atmosphere updated");})
            .addOnFailureListener(error->{
                if(isActivePresence967(room,uid,visit))toast("Could not change room atmosphere.");
            });
    }

    private void refreshRoomHeader(){
        if(roomHeaderTitle!=null)roomHeaderTitle.setText(roomName);
        if(roomHeaderCover==null||java.util.Objects.equals(displayedRoomCover,roomCoverUrl))return;
        displayedRoomCover=roomCoverUrl;
        roomHeaderCover.setTag(null);
        roomHeaderCover.setImageDrawable(null);
        roomCoverFallback.setVisibility(View.VISIBLE);
        if(roomId!=null&&roomId.equals(localCoverRoom10026)&&localCoverUri10026!=null
            &&(roomCoverUrl==null||roomCoverUrl.isEmpty())){
            if(KingSafeImageUri10070.show(roomHeaderCover,localCoverUri10026))
                roomCoverFallback.setVisibility(View.GONE);
        }else if(roomCoverUrl!=null&&!roomCoverUrl.isEmpty()){
            KingProfileImages10068.load(this,roomHeaderCover,roomCoverFallback,roomCoverUrl);
        }
    }
    private void refreshHostConsole(){
        if(hostConsoleView==null||hostConsoleContainer==null)return;
        hostConsoleContainer.setVisibility(View.VISIBLE);
        int consoleSeat=KingPartyLiveSeats9970.consoleSeat(maxSeats);
        String consoleUid=seatUids.get(consoleSeat);
        boolean occupied=hostConsoleEnabled&&consoleUid!=null;
        if(hostConsoleAvatar!=null)hostConsoleContainer.removeView(hostConsoleAvatar);
        hostConsoleAvatar=null;
        boolean micOpen=occupied&&Boolean.TRUE.equals(seatMics.get(consoleSeat));
        {
            hostConsoleAvatar=new FrameLayout(this);
            hostConsoleAvatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            hostConsoleAvatar.setBackground(vipFrame720(10,true));
            hostConsoleAvatar.setPadding(dp(5),dp(5),dp(5),dp(5));
            hostConsoleAvatar.setClipToOutline(true);
            decorate241(hostConsoleAvatar,roomFrame241(occupied?consoleUid:ownerUid),true,32);
            ImageView photo=new ImageView(this);
            photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
            KingCrop247.round(photo);
            if(occupied){
                KingShop247.bind(hostConsoleAvatar,grants247.get(consoleUid));
                hostConsoleAvatar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
                hostConsoleAvatar.setContentDescription("View seated member profile");
                hostConsoleAvatar.setOnClickListener(v->{if(consoleUid.equals(seatUids.get(consoleSeat)))openSeatProfile(consoleSeat);});
            }
            hostConsoleAvatar.addView(photo,new FrameLayout.LayoutParams(-1,-1));
            TextView fallback=tv("♛",17,GOLD,true);
            fallback.setGravity(Gravity.CENTER);
            hostConsoleAvatar.addView(fallback,new FrameLayout.LayoutParams(-1,-1));
            String faceUid337=occupied?consoleUid:ownerUid;
            String url=chatProfilePhotos199.get(faceUid337);
            if(url==null||url.isEmpty())url=memberPhotos540.get(faceUid337);
            if(cloudRoom&&faceUid337!=null)KingLiveDp331.bind(hostConsoleAvatar,faceUid337);
            if(url!=null&&!url.isEmpty())applyProfilePhoto868(photo,fallback,url);
            if(micOpen){
                KingSeatFrameView meter=new KingSeatFrameView(this,true,false,0xffffdf85);
                hostConsoleAvatar.addView(meter,new FrameLayout.LayoutParams(-1,-1));
                meter.setWaveStyle(micWaves239.get(consoleUid));seatVoiceMeters.put(consoleUid,meter);
            }
            FrameLayout.LayoutParams avatar=new FrameLayout.LayoutParams(dp(32),dp(32),Gravity.START|Gravity.CENTER_VERTICAL);
            avatar.leftMargin=dp(4);
            if(occupied)mountExpression324(hostConsoleAvatar,consoleUid);
            hostConsoleContainer.addView(hostConsoleAvatar,avatar);
        }
        hostConsoleView.setPadding(dp(38),0,dp(3),0);
        hostConsoleView.setLayoutParams(new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        hostConsoleView.setBackground(royalNeon9924(0xff70236a,0xff240c36,0xffffc950,16));
        hostConsoleView.setTextSize(11);
        String label=hostConsoleEnabled?(occupied
            ?(soloLive231&&mySeat==KingPartyLiveSeats9970.consoleSeat(maxSeats)?"Solo mic":Boolean.TRUE.equals(seatMics.get(KingPartyLiveSeats9970.consoleSeat(maxSeats)))?"Mic on":"Mic off")
            :"Available to Host"):"Set up";
        hostConsoleView.setText("♛ HOST • "+shortSeatName(ownerName)+"\n"+label);
        if(hostConsoleAvatar!=null)hostConsoleAvatar.bringToFront();
        hostConsoleContainer.setOnClickListener(v->openHostConsole());
        hostConsoleView.setContentDescription("Host Console, "+label);
        if(hostConsoleEnabled)seatViews560.put(KingPartyLiveSeats9970.consoleSeat(maxSeats),hostConsoleView);
    }
    private void openHostConsole(){
        if(!cloudRoom||!memberSeen||user==null||db==null||roomId==null)return;
        if(!isOwner()){hostProfileDialog();return;}
        if(!hostConsoleEnabled){
            final String room=roomId,uid=user.getUid();
            final int visit=presenceGeneration967;
            new AlertDialog.Builder(this).setTitle("Enable Host Console?")
                .setMessage("Adds a microphone seat reserved for the Host alongside the guest seats.")
                .setPositiveButton("Enable",(d,w)->{
                    if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                    db.collection("live_rooms").document(room).update("hostConsoleEnabled",true)
                        .addOnFailureListener(e->{if(isActivePresence967(room,uid,visit))toast("Console could not be enabled.");});
                }).setNegativeButton("Cancel",null).show();
            return;
        }
        final String room=roomId,uid=user.getUid();
        final int visit=presenceGeneration967;
        boolean seated=mySeat==KingPartyLiveSeats9970.consoleSeat(maxSeats);
        String[] actions=seated?new String[]{"Toggle microphone","Leave Console seat","Host controls"}:
            new String[]{"Take Console seat","Host controls"};
        new AlertDialog.Builder(this).setTitle("Host Console").setItems(actions,(d,w)->{
            if(!isActivePresence967(room,uid,visit)||!isOwner())return;
            if(seated&&w==0){if(mySeat==KingPartyLiveSeats9970.consoleSeat(maxSeats))chooseMic223();}
            else if((seated&&w==1)||(!seated&&w==0))cloudSeatAction(KingPartyLiveSeats9970.consoleSeat(maxSeats));
            else roomControlCenter();
        }).setNegativeButton("Close",null).show();
    }

    private void addMemberStrip() {
        memberStripBox = new LinearLayout(this); memberStripBox.setGravity(Gravity.CENTER_VERTICAL); memberStripBox.setPadding(0,dp(5),0,dp(5));
        page.addView(memberStripBox,new LinearLayout.LayoutParams(-1,dp(46)));
        rebuildMemberStrip();
    }
    private void rebuildMemberStrip() {
        if(memberStripBox==null)return;
        memberStripBox.removeAllViews();
        List<String> names=new ArrayList<>();List<String> uids=new ArrayList<>();
        if(ownerName!=null&&!ownerName.trim().isEmpty()){names.add(ownerName);uids.add(ownerUid==null?"":ownerUid);}
        if(cloudRoom){for(String n:memberNames){if(n==null||n.trim().isEmpty()||names.contains(n))continue;names.add(n);String uid=memberUids.get(n);uids.add(uid==null?"":uid);}}
        if(names.isEmpty()){names.add("Host");uids.add("");}
        int shown=0;
        for(int i=0;i<names.size()&&shown<6;i++,shown++){
            String n=names.get(i),uid=i<uids.size()?uids.get(i):"";
            String initial=n.trim().isEmpty()?"?":n.trim().substring(0,1).toUpperCase();
            TextView fallback=tv(initial,12,Color.WHITE,true);fallback.setGravity(Gravity.CENTER);fallback.setBackground(bg(0xff5b3a78,40));
            FrameLayout frame=new FrameLayout(this);String equipped=roomFrame241(uid);if(equipped==null||equipped.trim().isEmpty())equipped="Minimal Frame";frame.setBackground(KingCosmetics.avatarFrame(this,equipped,uid!=null&&!uid.isEmpty()&&uid.equals(ownerUid)));frame.setPadding(dp(2),dp(2),dp(2),dp(2));
            decorate241(frame,equipped,uid.equals(ownerUid),36);frame.addView(fallback,new FrameLayout.LayoutParams(-1,-1));ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);KingCrop247.round(photo);frame.addView(photo,new FrameLayout.LayoutParams(-1,-1));
            String photoUrl=memberPhotos540.get(uid);if(user!=null&&uid!=null&&uid.equals(user.getUid())){String own=cloudProfilePhoto868();if(own.isEmpty()&&user.getPhotoUrl()!=null)own=user.getPhotoUrl().toString();photoUrl=own;}if(photoUrl!=null&&!photoUrl.isEmpty())applyProfilePhoto868(photo,fallback,photoUrl);
            final String tapUid=uid, tapName=n;frame.setOnClickListener(v->{if(tapUid!=null&&!tapUid.isEmpty())memberProfileDialog(tapUid,tapName);});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(36),dp(36));lp.setMargins(0,0,dp(5),0);memberStripBox.addView(frame,lp);
        }
        int extra=Math.max(0,names.size()-6);TextView label=tv(cloudRoom?("Members "+liveMemberCount+(extra>0?" • +"+extra:"")):"Host",11,MUTED,false);memberStripBox.addView(label,new LinearLayout.LayoutParams(0,dp(36),1));
    }

    private void addQuick(LinearLayout row,String text,Runnable action) {
        TextView v = pill(text,CARD,action); v.setTextSize(11); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(56),1);p.setMargins(dp(2),0,dp(2),0);row.addView(v,p);
    }
    private void rebuildSeats() {
        if (seatsBox == null) return;
        if(cloudRoom)seatExpressions324.keySet().retainAll(seatUids.values());
        else if(mySeat<=0)seatExpressions324.clear();
        seatsBox.removeAllViews();seatViews560.clear();seatVoiceMeters.clear();
        refreshHostConsole();
        final int displaySeatsV532 = KingPartyLiveSeats9970.capacity(maxSeats);
        final int columns=4;
        final boolean pickLayout=pickMode347();
        final boolean ceremony="Ceremony".equals(activeRoomTemplate),coupling="Coupling".equals(activeRoomTemplate);
        final int rows=pickLayout?1+(displaySeatsV532-2+columns-1)/columns:(displaySeatsV532+columns-1)/columns;
        final float density9920=Math.max(1f,getResources().getDisplayMetrics().density);
        final int heightDp9920=(int)(getResources().getDisplayMetrics().heightPixels/density9920);
        final int widthDp9920=(int)(getResources().getDisplayMetrics().widthPixels/density9920);
        final boolean compact9920=getResources().getConfiguration().screenHeightDp<690||getResources().getConfiguration().screenWidthDp<370;
        final int avatarDp9920=pickLayout?Math.min(56,widthDp9920/7):Math.max(46,Math.min(74,Math.round(widthDp9920*0.148f))); // Reference-style four-column circular seats.
        final int labelDp9920=22;
        final int rowDp9920=avatarDp9920+labelDp9920+8;
        final int rowGapDp9920=pickLayout?2:compact9920?8:14;
        final boolean royalEight=false; // Eight seats use the same balanced grid as other capacities.
        final int royalHeight=compact9920?220:260;
        FrameLayout royalStage=new FrameLayout(this);
        // Host console remains mounted in the stage controls.
        if(royalEight){seatsBox.addView(royalStage,new LinearLayout.LayoutParams(-1,dp(royalHeight)));
            if(hostConsoleContainer!=null){FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(dp(144),dp(royalHeight-83),Gravity.TOP|Gravity.CENTER_HORIZONTAL);royalStage.addView(hostConsoleContainer,hp);}}
        
        android.view.ViewGroup.LayoutParams layout=seatsBox.getLayoutParams();
        if(layout!=null){
            layout.height=dp(rows*rowDp9920+(rows-1)*rowGapDp9920+10+((pickLayout||ceremony||coupling)?46:0));
            seatsBox.setLayoutParams(layout);
            // The stage viewport must expand with the confirmed capacity, not remain at two rows.
            if(seatsBox.getParent() instanceof ScrollView){
                ScrollView stage=(ScrollView)seatsBox.getParent();
                android.view.ViewGroup.LayoutParams stageLayout=stage.getLayoutParams();
                if(stageLayout!=null){
                    stageLayout.height=Math.min(layout.height,dp(Math.max(148,heightDp9920-245)));
                    stage.setLayoutParams(stageLayout);
                    stage.setVerticalScrollBarEnabled(stageLayout.height<layout.height);
                }
            }
        }
        for (int r=0;r<rows;r++) {
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER); row.setWeightSum(columns);
            for (int c=0;c<columns;c++) {
                if(pickLayout&&r==0&&c>=2)break;
                int no=pickLayout&&r>0?(r-1)*columns+c+3:r*columns+c+1; if(no>displaySeatsV532) break;
                LinearLayout seat=(LinearLayout)getLayoutInflater().inflate(R.layout.king_party_mic_seat_10064,row,false);
                boolean duplicate=cloudRoom&&KingPartySeatRoster190.duplicate(seatUids,no);
                String n=duplicate?null:seatNames.get(no); boolean mine=!duplicate&&(cloudRoom?user!=null&&user.getUid().equals(seatUids.get(no)):no==mySeat); boolean seatLocked=cloudRoom&&lockedSeats.contains(no);
                boolean hostVisualV532 = n!=null && (cloudRoom ? ownerUid!=null && ownerUid.equals(seatUids.get(no)) : no==mySeat);
                String icon = duplicate?"🔒":hostVisualV532 ? "👑" : (n==null?(seatLocked?"🔒":"🎙"):(mine?"👑":avatarForSeat(no,n)));
                TextView av=seat.findViewById(R.id.party_seat_fallback_10064);av.setText(icon);av.setTextSize(hostVisualV532?25:(n==null?22:24));av.setTextColor(hostVisualV532?Color.WHITE:(n==null?0xbfffffff:Color.WHITE));
                av.setGravity(Gravity.CENTER); av.setBackground(bg(hostVisualV532?0xff52b69a:(n==null?Color.TRANSPARENT:(mine?0xff2e9d83:seatColor(no))),27));
                String seatUid720=duplicate?null:seatUids.get(no);int vip720=seatUid720==null?0:(memberVip720.containsKey(seatUid720)?memberVip720.get(seatUid720):0);int level720=seatUid720==null?0:(memberLevel720.containsKey(seatUid720)?memberLevel720.get(seatUid720):0);String frame730=seatUid720==null?"Minimal Frame":roomFrame241(seatUid720);
                if(frame730==null||frame730.trim().isEmpty())frame730=vip720>=10?"Crown Frame":vip720>=7?"Galaxy Frame":vip720>=4?"Royal Frame":"Minimal Frame";
                if(mine){LevelSystem.Snapshot me720=LevelSystem.read(this);vip720=KingPremiumAccess981.PAID_VIP_ACTIVE?me720.vipLevel:0;level720=me720.level;if(!cloudRoom)frame730=KingCosmetics.frame(this);}
                FrameLayout avatarFrame=seat.findViewById(R.id.party_seat_avatar_10064);avatarFrame.setBackground(n==null?vipFrame720(0,false):KingCosmetics.avatarFrame(this,frame730,hostVisualV532));avatarFrame.setLayoutParams(new LinearLayout.LayoutParams(dp(avatarDp9920),dp(avatarDp9920)));if(n!=null)decorate241(avatarFrame,frame730,hostVisualV532,avatarDp9920);ImageView photo=seat.findViewById(R.id.party_seat_photo_10064);KingCrop247.round(photo);
                String photoUrl=memberPhotos540.get(seatUids.get(no));if(seatUid720!=null&&chatProfilePhotos199.containsKey(seatUid720)&&!chatProfilePhotos199.get(seatUid720).isEmpty())photoUrl=chatProfilePhotos199.get(seatUid720);if(mine&&(photoUrl==null||photoUrl.isEmpty())){String localPhoto868=localProfilePhoto868();if(!localPhoto868.isEmpty())photoUrl=localPhoto868;else{String cloudPhoto868=cloudProfilePhoto868();if(!cloudPhoto868.isEmpty())photoUrl=cloudPhoto868;else if(user!=null&&user.getPhotoUrl()!=null)photoUrl=user.getPhotoUrl().toString();}}if(n!=null&&photoUrl!=null&&!photoUrl.isEmpty())applyProfilePhoto868(photo,av,photoUrl);
                if(n!=null&&!duplicate&&cloudRoom)KingLiveDp331.bind(avatarFrame,seatUid720);
                boolean seatMicOpen=!duplicate&&(mine&&soloLive231||Boolean.TRUE.equals(seatMics.get(no)));
                if(seatUid720!=null&&seatUid720.equals(verifiedOwner235)){level720=60;vip720=30;}else vip720=Math.min(30,vip720);
                int rank228=KingTrim228.rank(level720,roomTier235(seatUid720,chatVerifiedVip199.getOrDefault(seatUid720,0)));
                if(seatUid720!=null&&cpRanks236.containsKey(seatUid720)&&rank228<=20)rank228=cpRanks236.get(seatUid720);
                boolean animatedFrame=n!=null&&mine&&user!=null&&user.getUid().equals(verifiedOwner235);
                if(n!=null&&seatMicOpen){
                    KingSeatFrameView meter=new KingSeatFrameView(this,seatMicOpen,animatedFrame,
                        rank228>0?KingTrim228.jewel(rank228):hostVisualV532?0xffffdf85:0xffcdb0ff);
                    meter.setWaveStyle(micWaves239.get(seatUid720));
                    avatarFrame.addView(meter,new FrameLayout.LayoutParams(-1,-1));
                    if(seatMicOpen&&seatUid720!=null)seatVoiceMeters.put(seatUid720,meter);
                }
                String label;
                if(duplicate) label="Taken • sync";
                else if(n==null) label=String.valueOf(no);
                else label=seatDisplayName361(n);
                TextView lab=seat.findViewById(R.id.party_seat_label_10064);lab.setText(label);lab.setTextColor(n==null&&!hostVisualV532?0xd8ffffff:Color.WHITE);lab.setTypeface(null,n!=null||hostVisualV532?Typeface.BOLD:Typeface.NORMAL);lab.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(labelDp9920)));lab.setSingleLine(true);lab.setEllipsize(android.text.TextUtils.TruncateAt.END);seat.setContentDescription("Mic seat "+no+", "+(duplicate?"taken, duplicate seat needs repair":n==null?(seatLocked?"locked":"empty"):n+", "+(Boolean.TRUE.equals(seatMics.get(no))?"microphone on":"microphone muted")));
                lab.setBackground(n==null?bg(Color.TRANSPARENT,10):royalNeon9924(hostVisualV532?0xff735524:0xff19394a,0xff101a2a,hostVisualV532?0xffffd981:0xff4daba8,10));
                TextView micBadge=tv(duplicate?"🔒":n==null?(seatLocked?"🔒":"+"):(seatMicOpen?"🎙":"🔇"),10,seatMicOpen?0xff35e9a3:Color.WHITE,true);micBadge.setPadding(0,0,0,0);micBadge.setGravity(Gravity.CENTER);micBadge.setBackground(bg(0xff160d25,20));if(n!=null)avatarFrame.addView(micBadge,new FrameLayout.LayoutParams(dp(20),dp(20),Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL));
                if(n==null){
                    av.setText(seatLocked||duplicate?"🔒":"+");
                    av.setTextSize(seatLocked||duplicate?18:30);av.setTextColor(0xbaffffff);
                    av.setTypeface(Typeface.DEFAULT_BOLD);av.setBackground(null);
                    GradientDrawable emptySeat=new GradientDrawable();emptySeat.setShape(GradientDrawable.OVAL);
                    emptySeat.setColor(seatLocked||duplicate?0x20000000:0x50ffffff);
                    if(seatLocked||duplicate)emptySeat.setStroke(dp(2),0x88ffffff,dp(5),dp(5));
                    avatarFrame.setBackground(emptySeat);
                    avatarFrame.setPadding(0,0,0,0);
                    avatarFrame.setClipToOutline(false);
                }
                lab.setBackground(null); // Plain seat names/numbers; no gold capsule.
                lab.setText(n==null&&!duplicate?(no==1?"Console":"NO."+no):label);
                if(pickLayout&&n==null&&no>2)lab.setText("NO."+(no-1));
                if(pickLayout&&n==null&&no==2&&!seatLocked&&!duplicate){lab.setText("VIP");lab.setTextColor(0xffffd979);av.setText("♛");}
                if(pickLayout&&no<=2){GradientDrawable aura=new GradientDrawable();aura.setShape(GradientDrawable.OVAL);aura.setStroke(dp(2),no==1?0xffff709b:0xffffdf83);avatarFrame.setForeground(aura);}
                if(n==null)lab.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(labelDp9920)));
                lab.setTextColor(Color.WHITE);
                lab.setPadding(0,0,0,0);lab.setGravity(Gravity.CENTER);
                lab.setTextSize(11);
                if(n!=null)paintRoomName361(lab,grants247.get(seatUid720));
                if(n==null)lab.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                else{
                    micBadge.setText("");
                    android.graphics.drawable.Drawable micState=getDrawable(seatMicOpen?R.drawable.royal_mic_on:R.drawable.royal_mic_off).mutate();
                    micState.setTint(seatMicOpen?0xff71ffe0:0xffffa7ad);
                    micState.setBounds(0,0,dp(15),dp(15));micBadge.setCompoundDrawables(null,micState,null,null);
                    micBadge.setPadding(0,dp(2),0,0);
                    // Scale the entire badge around its centre so the small icon stays on the DP.
                    micBadge.setScaleX(1f/3f);
                    micBadge.setScaleY(1f/3f);
                    micBadge.setLayoutParams(new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.BOTTOM|Gravity.END));
                }
                if(n!=null&&KingDocumentId10036.valid(seatUid720)){
                    KingShop247.bind(avatarFrame,grants247.get(seatUid720));
                    final int tappedSeat=no;
                    final String tappedUid=seatUid720;
                    avatarFrame.setOnClickListener(v->{if(tappedUid.equals(seatUids.get(tappedSeat)))openSeatProfile(tappedSeat);});
                    avatarFrame.setOnLongClickListener(v->{if(tappedUid.equals(seatUids.get(tappedSeat)))seatAction(tappedSeat);return true;});
                }
                if(n!=null&&!duplicate)mountExpression324(avatarFrame,cloudRoom?seatUid720:"local");
                seatViews560.put(no,seat);final int seatNo=no; seat.setOnClickListener(v->seatAction(seatNo));
                seat.setOnLongClickListener(v->{
                    if(cloudRoom&&canModerateSeatsV530()){
                        if(seatUids.get(seatNo)==null)extendedSeatMenu251(seatNo);
                        else showOccupiedSeatMenuV530(seatNo);
                        return true;
                    }
                    return false;
                });
                if(royalEight){
                    final float[] xs={.14f,.86f,.14f,.86f,.14f,.38f,.62f,.86f};
                    final float[] ys={.02f,.02f,.34f,.34f,.69f,.69f,.69f,.69f};
                    int cell=Math.min(dp(84),(int)(getResources().getDisplayMetrics().widthPixels*.235f));
                    FrameLayout.LayoutParams pos=new FrameLayout.LayoutParams(cell,dp(rowDp9920));
                    pos.leftMargin=Math.max(0,(int)(getResources().getDisplayMetrics().widthPixels*xs[no-1]-cell/2f));pos.topMargin=dp((int)(royalHeight*ys[no-1]));royalStage.addView(seat,pos);
                }else row.addView(seat,new LinearLayout.LayoutParams(0,dp(rowDp9920),1));
            }
            if(pickLayout&&r==0){row.setWeightSum(4);row.addView(new View(this),0,new LinearLayout.LayoutParams(0,1,1));row.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));}
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(rowDp9920)); if(r>0) rp.setMargins(0,dp(rowGapDp9920),0,0); if(!royalEight)seatsBox.addView(row,rp);
        }
        queue347=null;if(pickLayout)pickBar347();
        else if(ceremony||coupling){
            final KingPartyActionVisit187 visit=captureActionVisit187();
            LinearLayout strip=new LinearLayout(this);strip.setGravity(Gravity.CENTER);
            strip.setBackground(bg(0xb3291738,20));
            TextView action=pill(ceremony?"Ceremony   ·   Write a wish":"Coupling   ·   View requests",0xff913053,()->{
                if(!activeActionVisit187(visit))return;
                if(!ceremony){relationshipEvent();return;}
                if(composerBox==null||!canSendRoomChat()){toast("Chat is restricted in this room");return;}
                if(composerBox.length()==0&&pendingReplyText620.isEmpty())composerBox.setText("Congratulations! ");
                composerBox.requestFocus();
                composerBox.setSelection(composerBox.length());
                ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                    .showSoftInput(composerBox,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
            });
            strip.addView(action,new LinearLayout.LayoutParams(0,dp(42),1));
            if(isModerator())strip.addView(pill("End",0x30ffffff,()->{
                if(activeActionVisit187(visit)&&isModerator())startRoomTemplate("Chat room");
            }),new LinearLayout.LayoutParams(dp(72),dp(42)));
            seatsBox.addView(strip,new LinearLayout.LayoutParams(-1,dp(46)));
        }
    }
    private int seatColor(int no){int[] colors={0xff5d315f,0xff1f6f8d,0xff67408a,0xff365a82,0xff6d4e3a,0xff27655f};return colors[Math.abs(no)%colors.length];}
    private GradientDrawable vipFrame720(int vip,boolean host){GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(host?0xffe9b949:0x38ffffff);int stroke=0xff8f7b99;if(vip>=10)stroke=0xffff4fc3;else if(vip>=7)stroke=0xffffcf47;else if(vip>=4)stroke=0xff70dcff;else if(vip>0)stroke=0xffc78cff;if(host)stroke=0xffffe27a;d.setStroke(dp(vip>0||host?3:1),stroke);return d;}
    private String avatarForSeat(int no,String name){String[] icons={"🙂","👩","👨","😎","🧑","👸","🤴","🧔","👩‍🎤","🧑‍🎤","🕺","💃"};return icons[(Math.max(1,no)-1)%icons.length];}
    static String seatDisplayName361(String name){
        // Let Android ellipsize to the actual seat width without slicing emoji.
        return name==null||name.trim().isEmpty()?"Guest":name.trim();
    }
    static void paintRoomName361(TextView name,DocumentSnapshot grant){
        String key=null;
        if(grant!=null&&grant.exists()&&grant.getId().equals(grant.get("uid"))){
            Object selected=grant.get("nameColor");
            if(selected instanceof String&&KingVipIdentityStyle.color((String)selected)!=0)
                key=(String)selected;
            else if("000001".equals(grant.get("vipNumber")))key="mixed";
        }
        paintRoomInk361(name,key,grant==null||!grant.exists()?null:grant.get("nameFont"));
    }
    static void paintRoomInk361(TextView name,String key,Object font){
        if(KingVipIdentityStyle.color(key)==0){
            KingShop247.paint(name,"");
            name.setShadowLayer(3,0,1,0xcc000000);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(Color.WHITE);
        }else{
            KingShop247.paint(name,key);
            name.setTypeface(KingVipIdentityStyle.font(font instanceof String?(String)font:null));
        }
    }
    private String shortSeatName(String name){if(name==null)return "Guest";String n=name.trim();return n.length()>10?n.substring(0,9)+"…":n;}
    private void fillLocalSeats() {
        seatNames.clear();seatUids.clear();seatMics.clear();
        if(mySeat>0){seatNames.put(mySeat,displayName);seatMics.put(mySeat,micOn);}rebuildSeats();
    }
    private void seatAction(int no) {
        if(cloudRoom&&user!=null&&user.getUid().equals(seatUids.get(no))){
            final String room=roomId,uid=user.getUid();final int visit=presenceGeneration967;
            final boolean duplicate=!KingPartySeatRoster190.unique(seatUids,uid,no);
            String[] actions=duplicate?new String[]{"Repair • keep this seat","Leave all my seats"}:
                new String[]{pendingSeat219>0||micTogglePending968?"Cancel mic request":micOn||solo231!=null?"Mic OFF":"Mic ON","Leave seat","View profile"};
            new AlertDialog.Builder(this).setTitle("Seat "+no+" • Taken by you").setItems(actions,(d,w)->{
                if(!isActivePresence967(room,uid,visit)||!uid.equals(seatUids.get(no)))return;
                if(duplicate){changeCloudSeat190(no,w==1);return;}
                if(w==0&&mySeat==no)chooseMic223();else if(w==1)changeCloudSeat190(no,true);else if(w==2)openSeatProfile(no);
            }).setNegativeButton("Cancel",null).show();return;
        }
        if(cloudRoom&&KingPartySeatRoster190.duplicate(seatUids,no)&&!canModerateSeatsV530()){
            toast("Seat taken. Ask the host to repair this seat.");return;
        }
        if(guestQueue359()&&seatUids.get(no)==null){myQueue359(no);return;}
        // Co-hosts also sit with a single tap. Long press retains moderation.
        if(cloudRoom && user!=null && !isOwner() && seatUids.get(no)==null
                && !roomLocked && !lockedSeats.contains(no)){
            changeCloudSeat190(no,false);
            return;
        }
        if (cloudRoom && canModerateSeatsV530() && user != null) {
            String targetUidV530 = seatUids.get(no);
            if (targetUidV530 != null && !user.getUid().equals(targetUidV530)) { showOccupiedSeatMenuV530(no); return; }
            if (targetUidV530 == null) { moderatorEmptySeatMenu(no); return; }
        }
        if(cloudRoom){
            String existing=seatUids.get(no);
            if(existing!=null){openSeatProfile(no);return;}
            if(isModerator()){moderatorEmptySeatMenu(no);return;}
            if(roomLocked||lockedSeats.contains(no)){requestSeat(no);return;}
            cloudSeatAction(no);return;
        }
        if (roomLocked && !isModerator() && mySeat<0) { toast("Room seats are locked by host"); return; }
        if (no==mySeat) { mySeat=-1;micOn=false;prefs.edit().remove("seat_"+roomId).putBoolean("mic_"+roomId,false).apply(); }
        else if (seatNames.get(no)!=null) { openSeatProfile(no); return; }
        else { mySeat=no;prefs.edit().putInt("seat_"+roomId,no).apply(); }
        fillLocalSeats(); refreshMicControl();
    }
    private ImageView art251(int id,String label,Runnable run){
        ImageView image=new ImageView(this);
        image.setImageResource(id);image.setScaleType(ImageView.ScaleType.FIT_XY);
        image.setContentDescription(label);image.setOnClickListener(v->run.run());
        return image;
    }

    private void calendar251(){
        if(!cloudRoom||!memberSeen||KingRoomInvite959.parse(roomId).isEmpty()){
            toast("Join a live room first");return;
        }
        Intent event=new Intent(Intent.ACTION_INSERT,android.provider.CalendarContract.Events.CONTENT_URI);
        event.putExtra(android.provider.CalendarContract.Events.TITLE,"KING Plus • "+roomName);
        event.putExtra(android.provider.CalendarContract.Events.DESCRIPTION,KingRoomInvite959.link(roomId));
        try{startActivity(event);}catch(android.content.ActivityNotFoundException unavailable){toast("No calendar installed");}
    }

    private void tools251(LinearLayout voice,FrameLayout cover){
        // Leave live room views attached; the sheet owns its own controls.
        toolsPanel();
    }

    private void moderatorEmptySeatMenu(int no){
        final String room=roomId,actor=user==null?null:user.getUid();
        final int visit=presenceGeneration967;
        final boolean locked=lockedSeats.contains(no);
        View anchor=seatViews560.get(no);
        if(anchor==null||!anchor.isAttachedToWindow()||!canModerateSeatsV530())return;
        LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(2),dp(3),dp(2),dp(3));
        list.setBackground(royalNeon9924(0xfa2b143c,0xfd110719,0xffffd071,12));
        android.widget.PopupWindow popup=new android.widget.PopupWindow(list,dp(120),-2,true);
        popup.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);popup.setElevation(dp(9));
        String[] options={"👥  Invite",locked?"🔓  Unlock":"🔒  Lock","🔄  Switch"};
        for(int i=0;i<options.length;i++){
            final int choice=i;
            TextView item=tv(options[i],14,Color.WHITE,true);
            item.setPadding(dp(10),0,0,0);item.setGravity(Gravity.CENTER_VERTICAL);
            item.setOnClickListener(v->{
                popup.dismiss();
                if(!seatMenuCurrent182(room,actor,visit,no,null)||!canModerateSeatsV530()||locked!=lockedSeats.contains(no)||no>maxSeats){
                    toast("Seat changed. Open it again.");return;
                }
                if(choice==1)setSeatLock10019(room,actor,visit,no,!locked);
                else if(locked)toast("Unlock this seat first");
                else if(choice==0)inviteMemberToSeatV530(no);
                else cloudSeatAction(no);
            });
            list.addView(item,new LinearLayout.LayoutParams(-1,dp(44)));
            if(i<2){View line=new View(this);line.setBackgroundColor(0x66edbbff);list.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));}
        }
        popup.showAsDropDown(anchor,(anchor.getWidth()-dp(120))/2,0);
    }
    private void extendedSeatMenu251(int no){
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        final String target=seatUids.get(no);
        final boolean wasLocked=lockedSeats.contains(no);
        String[] items={wasLocked?"🔓 Unlock this seat":"🔒 Lock this seat","🎙 Take this seat","👤 Assign member","📥 Seat requests"};
        new AlertDialog.Builder(this).setTitle("Seat "+no).setItems(items,(d,w)->{
            if(!seatMenuCurrent182(menuRoom,menuActor,menuVisit,no,target)||!isModerator()){
                toast("Room or seat changed. Reopen the menu.");return;
            }
            if(w==0)setSeatLock10019(menuRoom,menuActor,menuVisit,no,!wasLocked);
            else if(w==1)cloudSeatAction(no);else if(w==2)assignMemberToSeatDialog(no);else showSeatRequests(no);
        }).setNegativeButton("Close",null).show();
    }
    private void requestSeat(int no){
        final String requestedRoom968=roomId;
        final String requestedUid968=user==null?null:user.getUid();
        if(!KingPartyMic968.validRequest(requestedRoom968,requestedUid968,no,maxSeats,
                cloudRoom&&memberSeen&&!isFinishing()&&!isDestroyed(),true)||db==null){
            toast("Join an active Party before requesting a valid Mic seat");return;
        }
        final int generation968=presenceGeneration967;
        final String requestSession186=presenceSession967;
        final DocumentReference req968=db.collection("live_rooms").document(requestedRoom968)
            .collection("seat_requests").document(KingPartyMic968.requestId(requestedUid968));
        final DocumentReference room10024=db.collection("live_rooms").document(requestedRoom968);
        final DocumentReference member10024=room10024.collection("members").document(requestedUid968);
        db.runTransaction(tx10024->{
            DocumentSnapshot live10024=tx10024.get(room10024);
            DocumentSnapshot membership10024=tx10024.get(member10024);
            DocumentSnapshot old10024=tx10024.get(req968);
            if(!live10024.exists()||Boolean.TRUE.equals(live10024.getBoolean("closed"))
                ||!membership10024.exists()
                ||!KingRoomPresence967.matchesSession(requestedUid968,requestSession186,
                    membership10024.getString("uid"),membership10024.getString("sessionId")))
                throw new IllegalStateException("Room membership is no longer active");
            Long capacity10024=live10024.getLong("maxSeats");
            if(no<1||no>(capacity10024==null?8:capacity10024.intValue()))
                throw new IllegalStateException("Seat is not in the live room layout");
            if(old10024.exists()&&requestSession186.equals(old10024.getString("sessionId")))return false;
            Map<String,Object> request10024=new HashMap<>();
            request10024.put("uid",requestedUid968);
            request10024.put("sessionId",requestSession186);
            request10024.put("name",safeName());
            request10024.put("seatNo",no);
            request10024.put("createdAt",FieldValue.serverTimestamp());
            tx10024.set(req968,request10024);
            return true;
        }).addOnSuccessListener(created10024->{
            if(isActivePresence967(requestedRoom968,requestedUid968,generation968))
                toast(Boolean.TRUE.equals(created10024)?"Seat "+no+" request sent to host":"Mic request already pending");
        }).addOnFailureListener(error10024->{
            if(isActivePresence967(requestedRoom968,requestedUid968,generation968))
                toast("Seat request not saved: "+msg(error10024));
        });
    }
    private void showSeatRequests(int no){
        if(!canModerateSeatsV530()||db==null||user==null||roomId==null)return;
        final String room10016=roomId,actor10016=user.getUid();
        final int generation10016=presenceGeneration967;
        db.collection("live_rooms").document(room10016).collection("seat_requests")
            .whereEqualTo("seatNo",no).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(snap->{
                if(!seatRequestContext10016(room10016,actor10016,generation10016))return;
                if(snap==null||snap.isEmpty()){toast("No requests for seat "+no);return;}
                List<DocumentSnapshot> docs=snap.getDocuments();List<String> labels=new ArrayList<>();
                for(DocumentSnapshot d:docs)labels.add(str(d,"name","User"));
                new AlertDialog.Builder(this).setTitle("Seat "+no+" requests")
                    .setItems(labels.toArray(new String[0]),(x,w)->{
                        if(!seatRequestContext10016(room10016,actor10016,generation10016)){
                            toast("Party room changed. Reopen requests.");return;
                        }
                        seatRequestDecision(docs.get(w),no,room10016,actor10016,generation10016);
                    }).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{
                if(seatRequestContext10016(room10016,actor10016,generation10016))toast(msg(e));
            });
    }
    private boolean seatRequestContext10016(String room10016,String actor10016,int generation10016){
        return isActivePresence967(room10016,actor10016,generation10016)
            && canModerateSeatsV530();
    }
    private void seatRequestDecision(DocumentSnapshot req,int no){
        if(req==null||roomId==null||user==null)return;
        seatRequestDecision(req,no,roomId,user.getUid(),presenceGeneration967);
    }
    private void seatRequestDecision(DocumentSnapshot req,int no,String room10016,String actor10016,int generation10016){
        if(req==null||!seatRequestContext10016(room10016,actor10016,generation10016))return;
        String uid=req.getString("uid"),name=str(req,"name","User");
        if(uid==null||uid.isEmpty()||!req.getReference().getParent().getParent().getId().equals(room10016))return;
        String[] items={"✓ Approve","✕ Deny"};
        new AlertDialog.Builder(this).setTitle(name+" → Seat "+no).setItems(items,(d,w)->{
            if(!seatRequestContext10016(room10016,actor10016,generation10016)){
                toast("Party or moderator role changed. Reopen requests.");return;
            }
            if(w==0){approveOrMoveMemberSeat9913(uid,name,-1,no,req,"Mic approved");return;}
            // Deny only the exact still-pending request, never a new request by
            // another account reusing an old menu row on a different phone.
            db.runTransaction(tx10016->{
                DocumentSnapshot latest10016=tx10016.get(req.getReference());
                Long requestedSeat10016=latest10016.getLong("seatNo");
                if(!latest10016.exists()||!uid.equals(latest10016.getString("uid"))
                    ||requestedSeat10016==null||requestedSeat10016.intValue()!=no
                    ||!java.util.Objects.equals(req.getString("sessionId"),latest10016.getString("sessionId"))
                    ||!java.util.Objects.equals(req.getTimestamp("createdAt"),latest10016.getTimestamp("createdAt")))
                    throw new IllegalStateException("Seat request changed. Refresh requests.");
                tx10016.delete(req.getReference());return null;
            }).addOnSuccessListener(v->{
                if(seatRequestContext10016(room10016,actor10016,generation10016))toast("Seat request declined");
            }).addOnFailureListener(e->{
                if(seatRequestContext10016(room10016,actor10016,generation10016))toast("Deny failed: "+msg(e));
            });
        }).show();
    }
    // One transaction checks a member, target seat, previous seat and optional
    // pending request before writing. It never silently displaces other users.
    private void approveOrMoveMemberSeat9913(String uid9913,String name9913,int prior9913,
            int target9913,DocumentSnapshot request9913,String action9913){
        if(!cloudRoom||!memberSeen||!canModerateSeatsV530()||db==null||user==null||roomId==null){
            toast("Host/co-host must be in this live room");return;
        }
        if(uid9913==null||uid9913.isEmpty()||target9913<1||target9913>maxSeats){
            toast("Invalid member or mic seat");return;
        }
        final String roomId9913=roomId, actor9913=user.getUid();
        final int generation9913=presenceGeneration967;
        final String actorSession186=presenceSession967;
        DocumentReference room9913=db.collection("live_rooms").document(roomId9913);
        DocumentReference member9913=room9913.collection("members").document(uid9913);
        DocumentReference seat9913=room9913.collection("seats").document(String.valueOf(target9913));
        if(prior9913<1){
            for(Map.Entry<Integer,String> entry9913:new HashMap<>(seatUids).entrySet()){
                if(uid9913.equals(entry9913.getValue())){prior9913=entry9913.getKey();break;}
            }
        }
        db.runTransaction(tx9913->{
            // Room capacity, membership and every possible seat are read
            // BEFORE ANY write, so stale phones/Host approvals cannot race.
            DocumentSnapshot roomFresh9970=tx9913.get(room9913);
            DocumentSnapshot memberDoc9913=tx9913.get(member9913);
            DocumentSnapshot actor186=tx9913.get(room9913.collection("members").document(actor9913));
            DocumentSnapshot reqDoc9913=request9913==null?null:tx9913.get(request9913.getReference());
            if(!KingRoomPresence967.matchesSession(actor9913,actorSession186,actor186.getString("uid"),actor186.getString("sessionId")))
                throw new IllegalStateException("Your Party visit changed");
            if(!roomFresh9970.exists()||!memberDoc9913.exists()
                ||!uid9913.equals(memberDoc9913.getString("uid")))
                throw new IllegalStateException("Party member left; seat not assigned");
            Long capacity9970=roomFresh9970.getLong("maxSeats");
            int max9970=capacity9970==null?8:capacity9970.intValue();
            if(!KingPartyLiveSeats9970.allowed(max9970,target9913))
                throw new IllegalStateException("Mic seat no longer exists in room");
            java.util.ArrayList<DocumentReference> refs9970=new java.util.ArrayList<>();
            java.util.ArrayList<DocumentSnapshot> seats9970=new java.util.ArrayList<>();
            for(int number9970=1;number9970<=KingPartyLiveSeats9970.MAX_SEAT_ID;number9970++){
                DocumentReference ref9970=room9913.collection("seats")
                    .document(String.valueOf(number9970));
                refs9970.add(ref9970);seats9970.add(tx9913.get(ref9970));
            }
            DocumentSnapshot targetDoc9913=seats9970.get(target9913-1);
            if(targetDoc9913.exists()&&!uid9913.equals(targetDoc9913.getString("uid")))
                throw new IllegalStateException("Mic seat already belongs to another member");
            if(request9913!=null){
                Long requestedSeat10017=reqDoc9913.exists()?reqDoc9913.getLong("seatNo"):null;
                if(!reqDoc9913.exists()||!uid9913.equals(reqDoc9913.getString("uid"))
                    ||requestedSeat10017==null||requestedSeat10017.intValue()!=target9913
                    ||!KingPartyMic968.matchesRequestVisit(reqDoc9913.getString("sessionId"),memberDoc9913.getString("sessionId"))
                    ||!java.util.Objects.equals(request9913.getString("sessionId"),reqDoc9913.getString("sessionId"))
                    ||!java.util.Objects.equals(request9913.getTimestamp("createdAt"),reqDoc9913.getTimestamp("createdAt")))
                    throw new IllegalStateException("Mic seat request changed. Reopen queue.");
            }
            if(Boolean.TRUE.equals(roomFresh9970.getBoolean("closed")))
                throw new IllegalStateException("Party room is closed");
            // Atomic cleanup includes any stale seat(s) from another phone.
            for(int i9970=0;i9970<seats9970.size();i9970++)
                if(i9970!=target9913-1&&seats9970.get(i9970).exists()
                    &&uid9913.equals(seats9970.get(i9970).getString("uid")))
                    tx9913.delete(refs9970.get(i9970));
            if(!targetDoc9913.exists()){
                Map<String,Object> seat9970=new HashMap<>();
                seat9970.put("uid",uid9913);
                seat9970.put("name",name9913==null||name9913.trim().isEmpty()?"Member":name9913);
                seat9970.put("micOn",false);
                seat9970.put("joinedAt",FieldValue.serverTimestamp());
                tx9913.set(seat9913,seat9970);
            }
            if(request9913!=null)tx9913.delete(request9913.getReference());
            return null;
        }).addOnSuccessListener(v9913->{
            if(!isActivePresence967(roomId9913,actor9913,generation9913))return;
            addEvent("seat",(name9913==null?"Member":name9913)+" moved to Seat "+target9913);
            toast(action9913+" • Seat "+target9913);
        }).addOnFailureListener(err9913->{
            if(isActivePresence967(roomId9913,actor9913,generation9913))
                toast("Seat unchanged: "+msg(err9913));
        });
    }

    private void cloudSeatAction(int no) {
        changeCloudSeat190(no,user!=null&&user.getUid().equals(seatUids.get(no)));
    }
    private void changeCloudSeat190(int no,boolean leave) {
        changeCloudSeat190(no,leave,false);
    }
    private void changeCloudSeat190(int no,boolean leave,boolean ownerEntry252) {
        changeCloudSeat190(no,leave,ownerEntry252,null);
    }
    private void changeCloudSeat190(int no,boolean leave,boolean ownerEntry252,java.util.function.Consumer<Boolean> entryDone287) {
        if(!cloudRoom||!memberSeen||user==null||db==null||roomId==null){if(entryDone287!=null)entryDone287.accept(false);return;}
        if(!KingPartyLiveSeats9970.canOccupy(maxSeats,no,hostConsoleEnabled,isOwner())){
            toast("Mic seat unavailable.");if(entryDone287!=null)entryDone287.accept(false);return;
        }
        final boolean guest359=!isModerator();
        if(!leave&&!ownerEntry252&&guestQueue359()&&seatUids.get(no)==null){myQueue359(no);return;}
        // A move/leave invalidates an outstanding ON request before the transaction.
        if(mySeat>0){++micRequestGeneration;micOn=false;revokeMicConsent9956();refreshMicControl();}
        final String expectedRoom9912=roomId, expectedUid9912=user.getUid();
        final int expectedGeneration9912=presenceGeneration967, oldSeat9912=mySeat;
        final String seatSession186=presenceSession967;
        final int seatTicket219=pendingTicket219;
        final int change344=++seatChange344;
        autoSeat344=-1;
        final boolean auto344=!leave&&pendingSeat219<1&&(ownerEntry252||oldSeat9912!=no);
        final DocumentReference room9912=db.collection("live_rooms").document(expectedRoom9912);
        final DocumentReference target9912=room9912.collection("seats").document(String.valueOf(no));
        db.runTransaction(tx9912->{
            DocumentSnapshot roomFresh9970=tx9912.get(room9912);
            DocumentSnapshot memberFresh9970=tx9912.get(
                room9912.collection("members").document(expectedUid9912));
            if(!roomFresh9970.exists()||!memberFresh9970.exists()
                ||!KingRoomPresence967.matchesSession(expectedUid9912,seatSession186,memberFresh9970.getString("uid"),memberFresh9970.getString("sessionId")))
                throw new IllegalStateException("Party membership changed");
            Long capacity9970=roomFresh9970.getLong("maxSeats");
            int max9970=capacity9970==null?8:capacity9970.intValue();
            boolean console=Boolean.TRUE.equals(roomFresh9970.getBoolean("hostConsoleEnabled"));
            boolean host=expectedUid9912.equals(roomFresh9970.getString("ownerUid"));
            if(ownerEntry252 && (!host || no!=1 || leave))
                throw new IllegalStateException("Room owner changed");
            if(Boolean.TRUE.equals(roomFresh9970.getBoolean("closed"))
                ||!KingPartyLiveSeats9970.canOccupy(max9970,no,console,host))
                throw new IllegalStateException("Mic seat not available in current layout");
            java.util.ArrayList<DocumentReference> refs9970=new java.util.ArrayList<>();
            java.util.ArrayList<DocumentSnapshot> seats9970=new java.util.ArrayList<>();
            for(int number9970=1;number9970<=KingPartyLiveSeats9970.MAX_SEAT_ID;number9970++){
                DocumentReference ref9970=room9912.collection("seats")
                    .document(String.valueOf(number9970));
                refs9970.add(ref9970);seats9970.add(tx9912.get(ref9970));
            }
            DocumentSnapshot targetDoc9912=seats9970.get(no-1);
            String occupant9912=targetDoc9912.exists()?targetDoc9912.getString("uid"):null;
            if(occupant9912!=null&&!expectedUid9912.equals(occupant9912))
                throw new IllegalStateException("Seat already occupied by another member");
            if(!leave&&guest359&&!host&&occupant9912==null&&Boolean.TRUE.equals(roomFresh9970.get("queueEnabled")))
                throw new IllegalStateException("The mic queue is open. Request a seat.");
            // Remove every other seat owned by this user, even if the local
            // listener missed a change made by their other Android phone.
            for(int i9970=0;i9970<seats9970.size();i9970++)
                if(i9970!=no-1&&seats9970.get(i9970).exists()
                   &&expectedUid9912.equals(seats9970.get(i9970).getString("uid")))
                    tx9912.delete(refs9970.get(i9970));
            if(leave){
                if(!expectedUid9912.equals(occupant9912))throw new IllegalStateException("Seat ownership changed");
                tx9912.delete(target9912);
            }else if(targetDoc9912.exists()){
                if(!expectedUid9912.equals(occupant9912))throw new IllegalStateException("Seat already taken");
                // Explicit repair keeps the selected seat, but always starts muted.
                tx9912.update(target9912,"micOn",false);
            }else{
                Map<String,Object> seat9912=new HashMap<>();
                seat9912.put("uid",expectedUid9912);seat9912.put("name",safeName());
                seat9912.put("micOn",false);
                seat9912.put("joinedAt",FieldValue.serverTimestamp());
                tx9912.set(target9912,seat9912);
            }
            return leave?"leave":"take";
        }).addOnSuccessListener(action9912->{
            if(!isActivePresence967(expectedRoom9912,expectedUid9912,expectedGeneration9912))return;
            if(change344!=seatChange344)return;
            if(entryDone287!=null)entryDone287.accept(true);
            String seat=no==KingPartyLiveSeats9970.consoleSeat(maxSeats)?" the Host Console":" mic seat "+no;
            addEvent("seat",safeName()+("leave".equals(action9912)?" left":" took")+seat);
            if(!leave&&pendingSeat219==no&&seatTicket219==pendingTicket219){
                confirmedSeat219=true;continueMic219();return;
            }
            if(auto344&&seatTicket219==pendingTicket219){
                autoSeat344=no;autoVisit344=expectedGeneration9912;maybeOpenSeat344();
            }
            if(ownerEntry252)return;
            toast("leave".equals(action9912)?"Mic seat released":"Seat taken");
        }).addOnFailureListener(e->{
            if(isActivePresence967(expectedRoom9912,expectedUid9912,expectedGeneration9912)){
                if(ownerEntry252){if(entryDone287!=null)entryDone287.accept(false);toast("Seat 1 unavailable • "+msg(e));return;}
                if(mySeat>0)muteOwnedSeat9920("seat-change-failed");
                if(pendingSeat219==no&&seatTicket219==pendingTicket219){clearPending219();refreshMicControl();}
                toast("Seat was not changed: "+msg(e));
            }
        });
    }

        private boolean canModerateSeatsV530() {
        return isOwner() || roomModeratorV530;
    }

    private void searchPartyRoomsV530() {
        if (db == null || user == null) { toast("Sign in to search live Party rooms"); return; }
        final EditText inputV530 = new EditText(this); inputV530.setHint("Search room name"); inputV530.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("Search Party rooms").setView(inputV530).setNegativeButton("Cancel",null)
            .setPositiveButton("Search",(d,w) -> {
                final String qV530 = inputV530.getText().toString().trim().toLowerCase();
                if (qV530.isEmpty()) return;
                db.collection("live_rooms").limit(60).get().addOnSuccessListener(snap -> {
                    final List<DocumentSnapshot> hitsV530 = new ArrayList<>();
                    final List<String> labelsV530 = new ArrayList<>();
                    for (DocumentSnapshot docV530 : snap.getDocuments()) {
                        if (Boolean.TRUE.equals(docV530.getBoolean("closed"))) continue;
                        String nameV530 = str(docV530,"name","Live Party");
                        String codeV530=str(docV530,"joinCode",shortId(docV530.getId()));
                        if (nameV530.toLowerCase().contains(qV530) || codeV530.toLowerCase().contains(qV530) || shortId(docV530.getId()).toLowerCase().contains(qV530) || docV530.getId().toLowerCase().contains(qV530)) {
                            hitsV530.add(docV530);
                            labelsV530.add(nameV530 + "  •  " + str(docV530,"ownerName","Host") + "  •  " + codeV530);
                        }
                    }
                    if (hitsV530.isEmpty()) { toast("No matching live rooms"); return; }
                    new AlertDialog.Builder(this).setTitle("Live rooms").setItems(labelsV530.toArray(new String[0]),(x,which) -> {
                        DocumentSnapshot docV530 = hitsV530.get(which);
                        openRoomDoc891(docV530);
                    }).setNegativeButton("Close",null).show();
                }).addOnFailureListener(e -> toast("Search failed: " + msg(e)));
            }).show();
    }

    private String[] emojiSlice993(int from,int to){
        int[] ids=KingEmojiAccess993.range(from,to);
        String[] out=new String[ids.length];
        for(int i=0;i<ids.length;i++)out[i]=LiveEmojiView.token(ids[i]);
        return out;
    }
    private static final String[] EXTRA_FACES={"🥺","🥰","😇","😅","🤣","🤔","😋","😏","😜","🥹","🤩","🤭","🤗","😒","😳","🥱"};
    private static final String[] SYMBOLS={"💢","❗","❓","⭕","❌","🚫","🔥","🎊","🎉","🎶","🎮","⚓","💥","✨","🙏","👍","💔","🌹","🍀","🌵","💯"};
    private String[] withExtras(String[] first,String[] extra){
        String[] all=java.util.Arrays.copyOf(first,first.length+extra.length);
        System.arraycopy(extra,0,all,first.length,extra.length);
        return all;
    }
    private int customReactionIndex(String token){
        int face=java.util.Arrays.asList(EXTRA_FACES).indexOf(token);
        if(face>=0)return face;
        int symbol=java.util.Arrays.asList(SYMBOLS).indexOf(token);
        return symbol<0?-1:EXTRA_FACES.length+symbol;
    }

    private boolean emojiOwner336;
    private boolean ownerReactions336(){
        FirebaseUser current=FirebaseAuth.getInstance().getCurrentUser();
        return emojiOwner336&&current!=null&&user!=null&&current.getUid().equals(user.getUid());
    }
    private void selectEmojiTab336(LinearLayout tabs,HorizontalScrollView strip,int index){
        for(int j=0;j<tabs.getChildCount();j++){
            View item=tabs.getChildAt(j);
            item.setSelected(j==index);
            item.setBackground(j==index?bg(0xffffedbe,14):null);
        }
        View selected=tabs.getChildAt(index);
        strip.post(()->strip.smoothScrollTo(Math.max(0,selected.getLeft()-(strip.getWidth()-selected.getWidth())/2),0));
    }
    private void showLiveEmojiPanelV530() {
        if(liveEmojiSheet!=null&&liveEmojiSheet.isShowing())return;
        final LinearLayout sheet=new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setBackground(bg(Color.WHITE,16));
        sheet.setPadding(dp(6),dp(4),dp(6),dp(5));
        final int emojiSheetHeight=Math.min(dp(490),(int)(getResources().getDisplayMetrics().heightPixels*.55f));
        sheet.setMinimumHeight(emojiSheetHeight);
        final AlertDialog dialog=new AlertDialog.Builder(this).setView(sheet).create();
        liveEmojiSheet=dialog;
        emojiOwner336=false;
        final String chatRoom185=roomId,chatUid185=user==null?null:user.getUid();
        final int chatVisit185=presenceGeneration967;

        // Keep the room and seats visible; quick phrases and emoji share a compact bottom sheet.
        HorizontalScrollView quickScroll=new HorizontalScrollView(this);quickScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout quick=new LinearLayout(this);
        for(String phrase:new String[]{"Nice to meet everyone!","Hi","Nice"}){
            TextView chip=tv(phrase,13,KingRoyalTheme10021.INK,true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(12),0,dp(12),0);
            stylePartyTab(chip,false,false);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(KingNav.ACTION_HEIGHT_DP));
            p.setMarginEnd(dp(6));
            quick.addView(chip,p);
            chip.setOnClickListener(v->{dialog.dismiss();sendQuickChat185(phrase,chatRoom185,chatUid185,chatVisit185);});
        }
        TextView moreReplies=pill("Quick Reply",0xff4b3656,()->{dialog.dismiss();if(canUseChatVisit185(chatRoom185,chatUid185,chatVisit185))quickReplyPanel();});
        quick.addView(moreReplies);
        quickScroll.addView(quick);sheet.addView(quickScroll,new LinearLayout.LayoutParams(-1,-2));
        quickScroll.setVisibility(canSendRoomChat()?View.VISIBLE:View.GONE);

        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
        EditText input=new EditText(this);input.setSingleLine(true);input.setTextSize(KingNav.ACTION_TEXT_SP);
        input.setHint("Chat");input.setPadding(dp(12),0,dp(12),0);
        // Use the real room composer, not a second input inside a shrinking dialog.
        input.setFocusable(false);input.setCursorVisible(false);input.setOnClickListener(v->{
            if(!canUseChatVisit185(chatRoom185,chatUid185,chatVisit185))return;
            dialog.dismiss();final EditText bound=composerBox;if(bound!=null){bound.requestFocus();keepRoomKeyboard881(bound);}
        });
        input.setTextColor(KingRoyalTheme10021.INK);
        input.setHintTextColor(0xff65556a);
        input.setBackground(KingRoyalTheme10021.card(this,12));
        bar.addView(input,new LinearLayout.LayoutParams(0,dp(KingNav.ACTION_HEIGHT_DP),1));
        TextView send=tv("➤",22,0xff9c6b00,true);send.setGravity(Gravity.CENTER);
        bar.addView(send,new LinearLayout.LayoutParams(dp(48),dp(48)));send.setContentDescription("Send chat message");
        send.setOnClickListener(v->{String text=input.getText().toString().trim();if(text.isEmpty()||!canUseChatVisit185(chatRoom185,chatUid185,chatVisit185))return;dialog.dismiss();if(composerBox!=null&&composerBox.length()==0&&pendingReplyText620.isEmpty()){composerBox.setText(text);sendMessage(composerBox);}});
        TextView close=tv("×",24,0xff3b2b45,true);close.setGravity(Gravity.CENTER);close.setContentDescription("Close emoji");close.setOnClickListener(v->dialog.dismiss());
        bar.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));sheet.addView(bar,new LinearLayout.LayoutParams(-1,dp(48)));
        if(!canSendRoomChat()){
            input.setEnabled(false);send.setEnabled(false);input.setHint("Host and admins only");
        }

        ScrollView scroll=new ScrollView(this);
        LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(dp(6),dp(4),dp(6),dp(4));
        scroll.addView(grid);sheet.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        HorizontalScrollView strip=new HorizontalScrollView(this);strip.setHorizontalScrollBarEnabled(false);
        LinearLayout tabs=new LinearLayout(this);
        strip.setBackgroundColor(0xfff5f5f7);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setPadding(dp(4),dp(2),dp(4),dp(2));
        strip.addView(tabs);sheet.addView(strip,new LinearLayout.LayoutParams(-1,dp(52)));
        final String[] groups=KingPartyGifCatalog158.GROUPS;
        final int[] currentGroup={0};
        final int[] entitlement={1,0};
        final Set<String> favorites=new java.util.LinkedHashSet<>();
        final ListenerRegistration[] savedListener={null};
        final String account=user==null?"":user.getUid();
        final String visitRoom=roomId;
        final int visitGeneration=presenceGeneration967;
        final DocumentReference saved=db==null||account.isEmpty()?null:db.collection("users").document(account);

        Runnable renderGrid=()->{
            int group=currentGroup[0];
            String[] pack=KingPartyGifCatalog158.tokens(group);
            if(group==groups.length+1)pack=new String[]{"[live:202]","[live:203]","[live:204]"};
            if(group==groups.length)pack=favorites.toArray(new String[0]);
            final int previousY=scroll.getScrollY();
            fillEmojiGrid610(grid,pack,4,entitlement[0],entitlement[1],favorites,dialog,token->{
                FirebaseUser active=FirebaseAuth.getInstance().getCurrentUser();
                if(dialog!=liveEmojiSheet||!dialog.isShowing()||partyUiDead()
                    ||(cloudRoom&&!isActivePresence967(visitRoom,account,visitGeneration)))return;
                if(saved==null||active==null||!account.equals(active.getUid())){toast("Sign in to save favorites.");return;}
                if(!approvedSeatReaction(LiveEmojiView.parse(token)))return;
                Object change=favorites.contains(token)?FieldValue.arrayRemove(token):FieldValue.arrayUnion(token);
                saved.set(java.util.Collections.singletonMap("partyEmojiFavorites",change),SetOptions.merge())
                    .addOnFailureListener(error->{if(dialog==liveEmojiSheet&&dialog.isShowing())toast("Could not save favorite. Try again.");});
            });
            scroll.post(()->{if(dialog==liveEmojiSheet&&dialog.isShowing()&&currentGroup[0]==group)scroll.scrollTo(0,previousY);});
        };
        for(int i=0;i<groups.length;i++){
            final int group=i;
            FrameLayout tab=new FrameLayout(this);
            tab.setContentDescription(groups[i]);
            tab.setFocusable(true);
            int representative=KingPartyGifCatalog158.ids(group)[0];
            LiveEmojiView mini=new LiveEmojiView(this,representative,-1).iconOnly336();
            tab.addView(mini,new FrameLayout.LayoutParams(dp(34),dp(34),Gravity.CENTER));
            tabs.addView(tab,new LinearLayout.LayoutParams(dp(48),dp(48)));
            tab.setOnClickListener(v->{
                currentGroup[0]=group;
                scroll.scrollTo(0,0);
                renderGrid.run();
                selectEmojiTab336(tabs,strip,group);
            });
        }
        TextView favoriteTab=tv("⭐",22,0xffbd7c00,false);
        favoriteTab.setContentDescription("Favorite animated reactions");
        favoriteTab.setGravity(Gravity.CENTER);
        tabs.addView(favoriteTab,new LinearLayout.LayoutParams(dp(48),dp(48)));
        favoriteTab.setOnClickListener(v->{
            currentGroup[0]=groups.length;scroll.scrollTo(0,0);renderGrid.run();
            selectEmojiTab336(tabs,strip,groups.length);
        });
        TextView cpTab=tv("💕",23,KingRoyalTheme10021.INK,false);
        cpTab.setGravity(Gravity.CENTER);cpTab.setContentDescription("Couple CP");
        tabs.addView(cpTab,new LinearLayout.LayoutParams(dp(48),dp(48)));
        cpTab.setOnClickListener(v->{
            if(partner236==null&&!ownerReactions336()){toast("Girlfriend CP required");return;}
            currentGroup[0]=groups.length+1;scroll.scrollTo(0,0);renderGrid.run();
            selectEmojiTab336(tabs,strip,groups.length+1);
        });
        TextView giftsTab=tv("🎁",23,KingRoyalTheme10021.INK,false);
        giftsTab.setContentDescription("Gifts");giftsTab.setGravity(Gravity.CENTER);
        giftsTab.setOnClickListener(v->{
            if(dialog!=liveEmojiSheet||!dialog.isShowing()||partyUiDead()
                ||(cloudRoom&&!isActivePresence967(visitRoom,account,visitGeneration)))return;
            dialog.dismiss();giftShopPanel();
        });
        tabs.addView(giftsTab,new LinearLayout.LayoutParams(dp(48),dp(48)));
        if(saved!=null)KingOwner335.watch(sheet,account,verified->{
            if(liveEmojiSheet!=dialog||partyUiDead()||user==null||!account.equals(user.getUid())
                ||(cloudRoom&&!isActivePresence967(visitRoom,account,visitGeneration)))return;
            emojiOwner336=verified;
            cpTab.setAlpha(verified||partner236!=null?1f:.55f);
            renderGrid.run();
        });
        tabs.getChildAt(0).performClick();
        dialog.setOnDismissListener(d->{
            if(savedListener[0]!=null)savedListener[0].remove();
            if(liveEmojiSheet==dialog){liveEmojiSheet=null;emojiOwner336=false;}
        });
        if(saved!=null){
            savedListener[0]=saved.addSnapshotListener((data,error)->{
                FirebaseUser active=FirebaseAuth.getInstance().getCurrentUser();
                if(dialog!=liveEmojiSheet||!dialog.isShowing()||active==null||!account.equals(active.getUid())
                    ||(cloudRoom&&!isActivePresence967(visitRoom,account,visitGeneration))
                    ||error!=null||data==null)return;
                Object entries=data.get("partyEmojiFavorites");
                favorites.clear();
                if(entries instanceof List<?>)for(Object value:(List<?>)entries){
                    if(value instanceof String&&favorites.size()<200){
                        String token=(String)value;
                        if(approvedSeatReaction(LiveEmojiView.parse(token)))
                            favorites.add(token);
                    }
                }
                renderGrid.run();
            });
            if(cloudRoom){
                db.collection("king_daily_checkins").document(account).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(data->{
                        if(!dialog.isShowing()||!isActivePresence967(visitRoom,account,visitGeneration))return;
                        Long xp=data.getLong("activityXp");
                        entitlement[0]=LevelSystem.levelFor(xp==null?0L:xp);
                        renderGrid.run();
                    });
                db.collection("wallets").document(account).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(data->{
                        if(!dialog.isShowing()||!isActivePresence967(visitRoom,account,visitGeneration))return;
                        Long points=data.getLong("rechargeDiamondsTotal");
                        entitlement[1]=LevelSystem.vipFor(points==null?0L:points);
                        renderGrid.run();
                    });
            }
        }
        dialog.setOnShowListener(v->{
            android.view.Window w=dialog.getWindow();
            if(w!=null){
                w.setBackgroundDrawableResource(android.R.color.transparent);
                w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                w.setGravity(Gravity.BOTTOM);
                w.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE|android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
                w.setLayout(-1,emojiSheetHeight);
            }
        });
        dialog.show();
    }
    private void previewLockedAction993(int id){
        if(id<0||id>=LiveEmojiView.LABELS.length)return;
        KingEmojiAuraView992 preview=new KingEmojiAuraView992(this,id,3500);
        preview.setBackground(bg(0xff1a1431,16));
        new AlertDialog.Builder(this)
            .setTitle("🔒")
            .setMessage(KingEmojiAccess993.lockMessage(id))
            .setView(preview)
            .setPositiveButton("Close",null).show();
    }
    private void fillEmojiGrid610(LinearLayout grid,String[] emojis,int columns,int level,int vip,
            Set<String> favorites,AlertDialog origin,java.util.function.Consumer<String> onFavorite){
        grid.removeAllViews();
        // New picker accepts only live catalog IDs; legacy chat rendering remains unchanged.
        if(emojis!=null)emojis=java.util.Arrays.stream(emojis).filter(token->approvedSeatReaction(LiveEmojiView.parse(token))).toArray(String[]::new);
        if(emojis==null||emojis.length==0){TextView empty=tv("No favourites yet\nLong-press any Face or Expression to add it here.",14,0xff777777,false);empty.setGravity(Gravity.CENTER);grid.addView(empty,new LinearLayout.LayoutParams(-1,dp(150)));return;}
        final int rowHeight=Math.max(dp(52),Math.min(dp(80),Math.min(
                (getResources().getDisplayMetrics().widthPixels-dp(24))/columns,
                ((int)(getResources().getDisplayMetrics().heightPixels*.55f)-dp(172))/4)));
        final int artSize=Math.round(rowHeight*.76f);
        grid.setMinimumHeight(rowHeight*2);
        LinearLayout row=null;
        for(int i=0;i<emojis.length;i++){
            if(i%columns==0){row=new LinearLayout(this);row.setGravity(Gravity.CENTER);grid.addView(row,new LinearLayout.LayoutParams(-1,rowHeight));}
            final String token=emojis[i];int live=LiveEmojiView.parse(token);View art;
            if(PartyAffectionView.matches(token))art=new PartyAffectionView(this,token,false);
            else if(KingPartyStickerView.matches(token)){art=new KingPartyStickerView(this,token,false);}
            else if(stickerResource550(token)!=0){android.widget.ImageView im=new android.widget.ImageView(this);im.setImageResource(stickerResource550(token));im.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);im.setAdjustViewBounds(false);im.setContentDescription("Sticker "+token);art=im;}
            else if(live>=0){art=new LiveEmojiView(this,live,0).iconOnly336();art.setContentDescription("Preview "+LiveEmojiView.LABELS[live]+"; tap to animate in the room");}
            else{TextView text=tv(token,32,KingRoyalTheme10021.INK,false);text.setGravity(Gravity.CENTER);text.setPadding(0,0,0,0);text.setContentDescription("Send "+token);art=text;}
            FrameLayout cell=new FrameLayout(this);

            FrameLayout.LayoutParams ap=new FrameLayout.LayoutParams(artSize,artSize,Gravity.CENTER);
            cell.addView(art,ap);
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,rowHeight,1);
            cp.setMargins(dp(2),dp(2),dp(2),dp(2));
            cp.height=rowHeight-dp(4);
            row.addView(cell,cp);
            final int emojiId993=live;
            final boolean locked993=emojiId993>=0 && !ownerReactions336() &&
                (!KingEmojiAccess993.canSend(emojiId993,level,vip)||(couple236(emojiId993)&&partner236==null));
            if(locked993){
                String badge=couple236(emojiId993)?"CP":KingEmojiAccess993.requiredVip(emojiId993)>0
                    ?"VIP "+KingEmojiAccess993.requiredVip(emojiId993)
                    :"LV "+KingEmojiAccess993.requiredLevel(emojiId993);
                TextView lock=tv("🔒",11,0xff774800,true);
                lock.setGravity(Gravity.CENTER);
                cell.addView(lock,new FrameLayout.LayoutParams(dp(19),dp(19),Gravity.BOTTOM|Gravity.END));
                cell.setContentDescription(String.valueOf(art.getContentDescription())+" · Requires "+badge);
            }
            cell.setOnClickListener(v->{
                if(couple236(emojiId993)&&partner236==null&&!ownerReactions336()){toast("Girlfriend CP required");return;}
                if(locked993){previewLockedAction993(emojiId993);return;}
                sendLiveEmojiV530(KingPartyStickerView.roll(token),origin);
            });
            if(!locked993)cell.setContentDescription(art.getContentDescription());
            cell.setSelected(favorites.contains(token));
            if(cell.isSelected())cell.setBackground(bg(0xffffe9aa,10));
            cell.setOnLongClickListener(v->{onFavorite.accept(token);return true;});
        }
        if(row!=null){int rem=emojis.length%columns;if(rem>0)for(int i=rem;i<columns;i++){LinearLayout.LayoutParams blank=new LinearLayout.LayoutParams(0,rowHeight,1);blank.height=rowHeight-dp(4);blank.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(new View(this),blank);}}
    }

    private String[] stickerPack550(int start,int end){String[] out=new String[Math.max(0,end-start)];for(int i=0;i<out.length;i++)out[i]=String.format(java.util.Locale.US,"[sticker:%02d]",start+i);return out;}
    private int stickerResource550(String text){if(text==null||!text.matches("\\[sticker:[0-9]{2}\\]"))return 0;int index=Integer.parseInt(text.substring(9,11));if(index>66)return 0;return getResources().getIdentifier(String.format(java.util.Locale.US,"kp_emoji_%02d",index),"drawable",getPackageName());}
    private String stickerFallback610(String text){
        // Old reaction records keep rendering with original KING Plus artwork.
        if(text==null||!text.matches("\\[ref:[0-5]\\]"))return text;
        final int[] original={2,3,0,84,58,57};
        return LiveEmojiView.token(original[text.charAt(5)-'0']);
    }
    private android.widget.ImageView stickerImage852(int resource){android.widget.ImageView im=new android.widget.ImageView(this);im.setImageResource(resource);im.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);im.setContentDescription("Room sticker");return im;}

    private static boolean approvedSeatReaction(int id){return KingPartyGifCatalog158.contains(id)||couple236(id);}
    private void sendLiveEmojiV530(String emoji,AlertDialog origin){
        if(origin==null||origin!=liveEmojiSheet||!origin.isShowing()||partyUiDead()
            ||partyMinimized||!partyVisualForeground995||!approvedSeatReaction(LiveEmojiView.parse(emoji)))return;
        if(couple236(LiveEmojiView.parse(emoji))&&partner236==null&&!ownerReactions336()){toast("Girlfriend CP required");return;}
        String visual=stickerFallback610(emoji);
        if(!cloudRoom){
            origin.dismiss();
            showLiveEmojiEffect560(visual,displayName,user==null?null:user.getUid());
            appendLocalChat(displayName,visual); // clearly local/test effect.
            return;
        }
        if(!canSendRoomChat()){toast("Only the Host and administrators can send room reactions.");return;}
        if(!KingNetwork.online(this)){toast("Connect to send the reaction.");return;}
        if(user==null||db==null||roomId==null||!KingGiftSafety971.validLiveEmoji(
                visual,memberSeen)){
            toast("Join a live KING Plus Party to send animated emoji");return;
        }
        long now971=android.os.SystemClock.elapsedRealtime();
        if(now971-lastLiveEmojiSend971<350L){toast("Emoji is sending • try again shortly");return;}
        lastLiveEmojiSend971=now971;
        final String expectedRoom971=roomId,expectedUid971=user.getUid();
        final int expectedGeneration971=presenceGeneration967;
        final String expectedSession201=presenceSession967;
        Map<String,Object> ev971=new HashMap<>();
        ev971.put("actorUid",expectedUid971);
        ev971.put("actorName",safeName());
        ev971.put("type","live_emoji");
        ev971.put("text",visual);
        ev971.put("emoji",visual);
        ev971.put("createdAt",FieldValue.serverTimestamp());
        Map<String,Object> msg971=new HashMap<>();
        msg971.put("senderUid",expectedUid971);
        msg971.put("senderName",safeName());
        msg971.put("text",visual);
        msg971.put("createdAt",FieldValue.serverTimestamp());
        DocumentReference room971=db.collection("live_rooms").document(expectedRoom971);
        final DocumentReference message201=room971.collection("messages").document();
        final DocumentReference member201=room971.collection("members").document(expectedUid971);
        final DocumentReference reactionEvent183=room971.collection("events").document();
        // A transaction cannot queue the reaction for delivery after the member leaves offline.
        db.runTransaction(tx->{
            DocumentSnapshot r=tx.get(room971),m=tx.get(member201);
            if(!KingPartyChat185.serverAllows(r.exists(),Boolean.TRUE.equals(r.getBoolean("closed")),m.exists(),
                expectedUid971,expectedSession201,m.getString("uid"),m.getString("sessionId")))
                throw new com.google.firebase.firestore.FirebaseFirestoreException("Room session is no longer active",com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            tx.set(message201,msg971);tx.set(reactionEvent183,ev971);return true;
        }).addOnSuccessListener(v->{
            if(!isActivePresence967(expectedRoom971,expectedUid971,expectedGeneration971))return;
            // A late acknowledgement must leave any newer picker open.
            if(origin==liveEmojiSheet&&origin.isShowing())origin.dismiss();
            playConfirmedReaction183(reactionEvent183.getId(),visual,safeName(),expectedUid971);
        }).addOnFailureListener(error->{
            if(isActivePresence967(expectedRoom971,expectedUid971,expectedGeneration971))
                toast("Emoji was not sent to Party: "+msg(error));
        });
    }

    private void showLiveEmojiEffectV530(String emoji,String sender){showLiveEmojiEffect560(emoji,sender,null);}
    private void animateSeatSticker(View art,int index){
        android.view.animation.AnimationSet motion=new android.view.animation.AnimationSet(true);
        int self=android.view.animation.Animation.RELATIVE_TO_SELF;
        float direction=index%2==0?1f:-1f;
        android.view.animation.Animation movement;
        switch(index%4){
            case 0: movement=new android.view.animation.RotateAnimation(-14*direction,15*direction,self,.5f,self,.8f);break;
            case 1: movement=new android.view.animation.TranslateAnimation(self,0,self,.17f*direction,self,0,self,-.22f);break;
            case 2: movement=new android.view.animation.ScaleAnimation(.82f,1.10f,1.12f,.92f,self,.5f,self,.85f);break;
            default: movement=new android.view.animation.RotateAnimation(-23*direction,23*direction,self,.5f,self,.12f);break;
        }
        movement.setDuration(310+index*4L);
        movement.setRepeatMode(android.view.animation.Animation.REVERSE);
        movement.setRepeatCount(5);
        motion.addAnimation(movement);
        art.startAnimation(motion);
    }
    private void mountExpression324(FrameLayout avatar,String actor){
        if(avatar==null||actor==null)return;
        for(int i=avatar.getChildCount()-1;i>=0;i--){
            if(avatar.getChildAt(i) instanceof LiveEmojiView)avatar.removeViewAt(i);
        }
        Integer id=seatExpressions324.get(actor);
        long remaining=expressionUntil337.getOrDefault(actor,0L)-android.os.SystemClock.elapsedRealtime();
        if(id==null||remaining<=0){seatExpressions324.remove(actor);expressionUntil337.remove(actor);return;}
        LiveEmojiView loop=new LiveEmojiView(this,id,0);
        loop.setClickable(false);loop.setFocusable(false);
        loop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Keep the seat buttons, microphone and equipped frame above the face.
        int index=avatar.getChildCount();
        for(int i=0;i<avatar.getChildCount();i++){
            View child=avatar.getChildAt(i);
            if(child instanceof KingSeatFrameView||child instanceof TextView&&child.getId()==View.NO_ID&&((TextView)child).getCompoundDrawables()[1]!=null){index=i;break;}
        }
        avatar.addView(loop,index,new FrameLayout.LayoutParams(-1,-1,Gravity.CENTER));
        loop.setAlpha(Math.min(1f,remaining/450f));
        loop.animate().alpha(0f).setStartDelay(Math.max(0,remaining-450)).setDuration(Math.min(450,remaining)).start();
        partyJoinHandler977.postDelayed(()->{
            if(loop.getParent()==avatar)avatar.removeView(loop);
            if(expressionUntil337.getOrDefault(actor,0L)<=android.os.SystemClock.elapsedRealtime()){
                seatExpressions324.remove(actor);expressionUntil337.remove(actor);
            }
        },remaining);
    }
    private boolean showLiveEmojiEffect560(String emoji,String sender,String uid){
        if(!partyVisualForeground995||partyMinimized||emoji==null||emoji.trim().isEmpty()||isFinishing()||isDestroyed())return false;
        emoji=stickerFallback610(emoji);
        final FrameLayout stage=liveEmojiStageV530;if(stage==null||!stage.isAttachedToWindow())return false;
        final int approvedId=LiveEmojiView.parse(emoji);
        if(!approvedSeatReaction(approvedId))return true; // Consume old events without displaying them.
        if(!stage.isShown()||stage.getWidth()<1||stage.getHeight()<1)return false;
        if(!cloudRoom)addChatRow(sender==null?"User":sender,emoji);
        final View avatar=seatReactionAvatar(uid);
        final String key=uid!=null?uid:(sender==null?"local":sender);
        View previous=activeReactions560.remove(key);if(previous!=null){previous.animate().cancel();if(previous.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)previous.getParent()).removeView(previous);}
        String actor324=cloudRoom?uid:"local";
        if(actor324!=null){
            seatExpressions324.remove(actor324);
            if(avatar instanceof FrameLayout){
                boolean loop324=KingPartyGifCatalog158.isFace(approvedId);
                if(loop324){
                    seatExpressions324.put(actor324,approvedId);
                    expressionUntil337.put(actor324,android.os.SystemClock.elapsedRealtime()+4800L);
                }
                mountExpression324((FrameLayout)avatar,actor324);
                if(loop324)return true;
            }
        }
        final View reaction=new LiveEmojiView(this,approvedId,4200);
        reaction.setContentDescription("Seat reaction "+LiveEmojiView.LABELS[approvedId]);
        reaction.setOnClickListener(v->showLiveEmojiPanelV530());reaction.setFocusable(true);
        activeReactions560.put(key,reaction);
        // Cap simultaneous visual effects. A room of many members can otherwise
        // accumulate full-screen animated views, increasing CPU/GPU/native memory.
        if(KingPartyMemory969.overEffectLimit(activeReactions560.size())){
            for(Map.Entry<String,View> effect969:new HashMap<>(activeReactions560).entrySet()){
                if(!KingPartyMemory969.overEffectLimit(activeReactions560.size()))break;
                if(effect969.getValue()==reaction)continue;
                View old969=activeReactions560.remove(effect969.getKey());
                if(old969!=null){
                    old969.animate().cancel();
                    if(old969.getParent() instanceof android.view.ViewGroup)
                        ((android.view.ViewGroup)old969.getParent()).removeView(old969);
                }
            }
        }
        boolean anchored = usableReactionAvatar183(avatar);
        int size = KingPartyReaction183.size(dp(62), stage.getWidth(), stage.getHeight(),
                anchored ? avatar.getWidth() : 0, anchored ? avatar.getHeight() : 0);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(size,size,Gravity.TOP|Gravity.LEFT);
        positionReaction183(stage,avatar,lp,size);
        stage.addView(reaction,lp);
        reaction.setScaleX(.85f);reaction.setScaleY(.85f);
        reaction.animate().scaleX(1f).scaleY(1f).setDuration(350).start();
        final String actor=uid;
        final long expires=android.os.SystemClock.uptimeMillis()+4150;
        reaction.postDelayed(new Runnable(){public void run(){
            if(activeReactions560.get(key)!=reaction||reaction.getParent()!=stage)return;
            View current=seatReactionAvatar(actor);
            if(!stage.isShown()||android.os.SystemClock.uptimeMillis()>=expires){
                reaction.animate().cancel();stage.removeView(reaction);activeReactions560.remove(key);return;
            }
            int left=lp.leftMargin,top=lp.topMargin;
            positionReaction183(stage,current,lp,size);
            if(lp.leftMargin!=left||lp.topMargin!=top)reaction.setLayoutParams(lp);
            reaction.postDelayed(this,100);
        }},100);
        return true;
    }

    private boolean usableReactionAvatar183(View avatar){
        return avatar!=null&&avatar.isShown()&&avatar.getWidth()>0&&avatar.getHeight()>0;
    }
    private void positionReaction183(FrameLayout stage,View avatar,FrameLayout.LayoutParams lp,int size){
        boolean seated=usableReactionAvatar183(avatar);
        int[] a=new int[2],b=new int[2];
        if(seated){avatar.getLocationOnScreen(a);stage.getLocationOnScreen(b);}
        lp.leftMargin=KingPartyReaction183.left(stage.getWidth(),size,seated,a[0]-b[0],seated?avatar.getWidth():0);
        lp.topMargin=KingPartyReaction183.top(stage.getHeight(),size,seated,a[1]-b[1],seated?avatar.getHeight():0);
    }

    private boolean seatMenuCurrent182(String room,String actor,int visit,int seat,String target){
        return KingRoomPresence967.canUseSeatMenu(isActivePresence967(room,actor,visit),memberSeen,target,seatUids.get(seat));
    }
    private void showEmptySeatMenuV530(int seatNoV530) {
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        final String menuTarget=seatUids.get(seatNoV530);
        new AlertDialog.Builder(this).setTitle("Seat "+seatNoV530).setItems(new String[]{"👑 Take this seat","📨 Invite member to this seat"},(d,w) -> {
            if(!seatMenuCurrent182(menuRoom,menuActor,menuVisit,seatNoV530,menuTarget)){
                toast("Room or seat changed. Reopen the menu.");return;
            }
            if(w==0) cloudSeatAction(seatNoV530); else inviteMemberToSeatV530(seatNoV530);
        }).setNegativeButton("Cancel",null).show();
    }

    private void showOccupiedSeatMenuV530(int seatNoV530) {
        final String uidV530=seatUids.get(seatNoV530);
        if(uidV530==null||uidV530.trim().isEmpty()){showEmptySeatMenuV530(seatNoV530);return;}
        final String nameV530=seatNames.get(seatNoV530)==null?"Member":seatNames.get(seatNoV530);
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        final boolean micV530=Boolean.TRUE.equals(seatMics.get(seatNoV530));
        final boolean protectV9912=uidV530.equals(ownerUid)||(user!=null&&uidV530.equals(user.getUid()));
        final boolean canAct10012=canModerateSeatsV530();
        final String[] actionsV530=protectV9912||!canAct10012
            ?new String[]{"👤 View real profile",micV530?"🔇 Mute seat":"🎤 Only seat owner can enable Mic"}
            :new String[]{"👤 View real profile",micV530?"🔇 Mute seat":"🎤 Only seat owner can enable Mic","⤵ Remove from seat","🚪 Kick from room"};
        new AlertDialog.Builder(this).setTitle(nameV530+" • Seat "+seatNoV530).setItems(actionsV530,(d,w)->{
            if(!seatMenuCurrent182(menuRoom,menuActor,menuVisit,seatNoV530,uidV530)){
                toast("Room or seat changed. Reopen the menu.");return;
            }
            if(w==0){memberProfileDialog(uidV530,nameV530);return;}
            if(w==1){
                if(uidV530.equals(menuActor)){
                    if(mySeat==seatNoV530&&micOn==micV530)toggleMic();
                    else toast("Mic state changed. Reopen the menu.");
                }
                else if(micV530)setSeatMicV530(seatNoV530,false,uidV530);
                else toast("Only that member can turn ON their own Mic");
                return;
            }
            if(protectV9912||!canModerateSeatsV530()){toast("Host / co-host permission required");return;}
            if(w==2)kickSeatV530(seatNoV530,false,uidV530);
            else confirmKickRoomV530(seatNoV530,uidV530,nameV530);
        }).setNegativeButton("Cancel",null).show();
    }

    private void setSeatMicV530(int seatNoV530,boolean onV530,String expectedUid10014){
        if(!canModerateSeatsV530()||db==null||roomId==null){toast("Host / co-host only");return;}
        if(onV530){toast("Only member may enable own Mic");return;}
        if(expectedUid10014==null||!expectedUid10014.equals(seatUids.get(seatNoV530))){
            toast("Seat changed; reopen its menu");return;
        }
        final String boundRoom10014=roomId, actor10014=user==null?null:user.getUid();
        final int visit10014=presenceGeneration967;
        DocumentReference seatRef10014=db.collection("live_rooms").document(boundRoom10014)
            .collection("seats").document(String.valueOf(seatNoV530));
        db.runTransaction(tx10014->{
            DocumentSnapshot liveSeat10014=tx10014.get(seatRef10014);
            if(!liveSeat10014.exists()||!expectedUid10014.equals(liveSeat10014.getString("uid")))
                throw new IllegalStateException("Seat changed; reopen its menu");
            if(!Boolean.TRUE.equals(liveSeat10014.getBoolean("micOn")))return false;
            tx10014.update(seatRef10014,"micOn",false);
            return true;
        }).addOnSuccessListener(changed->{
            if(isActivePresence967(boundRoom10014,actor10014,visit10014)&&Boolean.TRUE.equals(changed))
                addEvent("seat_mic","Host muted seat "+seatNoV530);
        }).addOnFailureListener(error->{
            if(isActivePresence967(boundRoom10014,actor10014,visit10014))toast("Seat mute failed: "+msg(error));
        });
    }

    private void kickSeatV530(int seatNoV530,boolean silentV530){
        kickSeatV530(seatNoV530,silentV530,seatUids.get(seatNoV530));
    }
    private void kickSeatV530(int seatNoV530,boolean silentV530,String expectedUid10012){
        if(!canModerateSeatsV530()||db==null||roomId==null){toast("Host / co-host only");return;}
        if(expectedUid10012==null||!expectedUid10012.equals(seatUids.get(seatNoV530))){
            toast("Seat changed; reopen its menu");return;
        }
        if(expectedUid10012==null||expectedUid10012.isEmpty()){toast("Seat is already empty");return;}
        final String currentRoom10012=roomId, actor10012=user==null?null:user.getUid();
        final int visit10012=presenceGeneration967;
        final String name10012=seatNames.get(seatNoV530)==null?"Member":seatNames.get(seatNoV530);
        final DocumentReference seat10012=db.collection("live_rooms").document(currentRoom10012)
            .collection("seats").document(String.valueOf(seatNoV530));
        db.runTransaction(tx->{
            DocumentSnapshot current10012=tx.get(seat10012);
            if(!current10012.exists()||!expectedUid10012.equals(current10012.getString("uid")))
                throw new IllegalStateException("Seat changed; refresh room before removing");
            tx.delete(seat10012);return null;
        }).addOnSuccessListener(result->{
            if(!isActivePresence967(currentRoom10012,actor10012,visit10012))return;
            if(!silentV530)addEvent("seat_kick",name10012+" was removed from seat "+seatNoV530);
        }).addOnFailureListener(error->{
            if(isActivePresence967(currentRoom10012,actor10012,visit10012))toast("Seat removal failed: "+msg(error));
        });
    }

    private void confirmKickRoomV530(int seatNoV530, String uidV530, String nameV530) {
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        new AlertDialog.Builder(this).setTitle("Kick "+nameV530+" from room?")
            .setMessage("This removes the member from all seats and the room. It does not ban them.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Kick",(d,w)->{
                if(!seatMenuCurrent182(menuRoom,menuActor,menuVisit,seatNoV530,uidV530)){
                    toast("Room or seat changed. Reopen the menu.");return;
                }
                kickFromRoomV530(seatNoV530,uidV530,nameV530);
            }).show();
    }

    private void kickFromRoomV530(int seatNoV530, String uidV530, String nameV530) {
        // The old direct batch cleared only one seat and could leave a co-host role.
        // All Party kick entry points now use the same atomic moderator transaction.
        moderateMember10011(uidV530,nameV530,"Kick from mic seat "+seatNoV530,false);
    }

    private void inviteMemberToSeatV530(int seatNoV530) {
        if(!canModerateSeatsV530() || db==null || user==null || roomId==null || !cloudRoom){
            toast("Host / co-host only");return;
        }
        final String inviteRoom10015=roomId,inviter10015=user.getUid();
        final DocumentReference roomRef10015=db.collection("live_rooms").document(inviteRoom10015);
        roomRef10015.collection("members").get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(snapV530 -> {
                if(!inviteContextCurrent10015(inviteRoom10015,inviter10015))return;
                final List<String> uidsV530=new ArrayList<>();final List<String> namesV530=new ArrayList<>();
                for(DocumentSnapshot docV530:snapV530.getDocuments()){
                    String uidV530=docV530.getString("uid");if(uidV530==null)uidV530=docV530.getId();
                    if(uidV530.equals(inviter10015)||seatUids.containsValue(uidV530))continue;
                    uidsV530.add(uidV530);namesV530.add(str(docV530,"name","Member"));
                }
                if(uidsV530.isEmpty()){toast("No available room members to invite");return;}
                String[] labelsV530=new String[namesV530.size()];
                for(int i=0;i<labelsV530.length;i++)labelsV530[i]="👤 "+namesV530.get(i);
                new AlertDialog.Builder(this).setTitle("Invite to Seat "+seatNoV530)
                    .setItems(labelsV530,(dialog,w)->{
                        if(!inviteContextCurrent10015(inviteRoom10015,inviter10015)){
                            toast("Room or host role changed. Reopen seat menu.");return;
                        }
                        final String uidV530=uidsV530.get(w),nameV530=namesV530.get(w);
                        if(seatUids.containsValue(uidV530)){
                            toast("Member already joined a seat. Refresh room.");return;
                        }
                        // A member might leave between listing and tap; only send to
                        // a person still in this same room on the server.
                        roomRef10015.collection("members").document(uidV530)
                            .get(com.google.firebase.firestore.Source.SERVER)
                            .addOnSuccessListener(liveMember10015->{
                                if(!inviteContextCurrent10015(inviteRoom10015,inviter10015))return;
                                if(!liveMember10015.exists()||seatUids.containsValue(uidV530)){
                                    toast("Member left or took a seat. Refresh room.");return;
                                }
                                Map<String,Object> inviteV530=new HashMap<>();
                                inviteV530.put("targetUid",uidV530);inviteV530.put("targetName",nameV530);
                                inviteV530.put("seatId",String.valueOf(seatNoV530));inviteV530.put("seatNo",seatNoV530);
                                inviteV530.put("invitedByUid",inviter10015);inviteV530.put("invitedByName",safeName());
                                inviteV530.put("createdAt",FieldValue.serverTimestamp());
                                roomRef10015.collection("seat_invites").document(uidV530).set(inviteV530)
                                    .addOnSuccessListener(v->{
                                        if(inviteContextCurrent10015(inviteRoom10015,inviter10015)){
                                            toast("Invite sent to "+nameV530);
                                            addEvent("seat_invite",safeName()+" invited "+nameV530+" to seat "+seatNoV530);
                                        }
                                    }).addOnFailureListener(e->{
                                        if(inviteContextCurrent10015(inviteRoom10015,inviter10015))toast("Invite failed: "+msg(e));
                                    });
                            }).addOnFailureListener(e->{
                                if(inviteContextCurrent10015(inviteRoom10015,inviter10015))toast("Member unavailable: "+msg(e));
                            });
                    }).setNegativeButton("Cancel",null).show();
            }).addOnFailureListener(e->{
                if(inviteContextCurrent10015(inviteRoom10015,inviter10015))toast("Members unavailable: "+msg(e));
            });
    }
    private boolean inviteContextCurrent10015(String boundRoom,String inviterUid){
        return !isFinishing()&&!isDestroyed()&&cloudRoom&&db!=null
            &&user!=null&&boundRoom!=null&&boundRoom.equals(roomId)
            &&inviterUid.equals(user.getUid())&&canModerateSeatsV530();
    }

    private void attachV530RealtimeHelpers() {
        if(db==null || user==null || roomId==null) return;
        final String boundRoom9912=roomId, boundUid9912=user.getUid();
        final int boundGeneration9912=presenceGeneration967;
        DocumentReference roomV530=db.collection("live_rooms").document(boundRoom9912);
        roleListenerV530=roomV530.collection("roles").document(boundUid9912).addSnapshotListener((docV530,eV530) -> {
            if(!isActivePresence967(boundRoom9912,boundUid9912,boundGeneration9912))return;
            roomModeratorV530 = isOwner() || (eV530==null && docV530!=null && docV530.exists() && "cohost".equals(docV530.getString("role")));
        });
        final int binding=roomListenerGeneration982;
        seatInviteListenerV530=roomV530.collection("seat_invites").document(boundUid9912)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(invite,error)->{
                if(!activeRoomCallback982(boundRoom9912,boundUid9912,boundGeneration9912,binding)
                    ||error!=null||invite==null||invite.getMetadata().isFromCache()
                    ||invite.getMetadata().hasPendingWrites())return;
                pendingSeatInvite=invite.exists()?invite:null;
                showPendingSeatInvite();
            });
        liveEmojiListenerV530=roomV530.collection("events")
            .orderBy("createdAt",Query.Direction.ASCENDING).limitToLast(40)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snapshot,error)->{
                if(!activeRoomCallback982(boundRoom9912,boundUid9912,boundGeneration9912,binding))return;
                if(error!=null){
                    KingStability.nonFatal(this,"room-reaction-listener",error);
                    return;
                }
                if(snapshot==null||snapshot.getMetadata().isFromCache())return;
                for(DocumentSnapshot event:snapshot.getDocuments())playRoomReaction(event,boundUid9912);
            });
    }

    private void playRoomReaction(DocumentSnapshot event,String viewer){
        if(!partyVisualForeground995||partyMinimized||!memberSeen
            ||event.getMetadata().isFromCache()||event.getMetadata().hasPendingWrites()
            ||!"live_emoji".equals(event.getString("type"))||seenLiveEmojiEventsV530.contains(event.getId()))return;
        String actor=event.getString("actorUid");
        com.google.firebase.Timestamp created=event.getTimestamp("createdAt");
        if(actor==null||actor.isEmpty()||created==null
            ||!roomEffectClock.recentReaction(created.toDate().getTime(),roomVisitStarted10026,
                System.currentTimeMillis(),android.os.SystemClock.elapsedRealtime()))return;
        String emoji=event.getString("emoji");
        if(!KingGiftSafety971.validLiveEmoji(emoji,true))return;
        playConfirmedReaction183(event.getId(),emoji,str(event,"actorName","Member"),actor);
    }
    private void playConfirmedReaction183(String id,String emoji,String sender,String actor){
        if(!memberSeen||partyMinimized||!partyVisualForeground995||seenLiveEmojiEventsV530.contains(id)||user==null||roomId==null)return;
        if(showLiveEmojiEffect560(emoji,sender,actor)){
            KingPartyReaction183.remember(seenLiveEmojiEventsV530,id);return;
        }
        // Firestore may deliver an event before the new room overlay has its first layout.
        // Coalesce listener/ack retries, bound memory and never replay into another visit.
        if(pendingReaction201.size()>=40||!pendingReaction201.add(id))return;
        final String room=roomId,viewer=user.getUid();
        final int visit=presenceGeneration967,binding=roomListenerGeneration982;
        reactionHandler201.postDelayed(new Runnable(){
            private int attempts=0;
            @Override public void run(){
                if(!pendingReaction201.contains(id))return;
                if(!activeRoomCallback982(room,viewer,visit,binding)||!memberSeen||partyMinimized||!partyVisualForeground995||seenLiveEmojiEventsV530.contains(id)){
                    pendingReaction201.remove(id);return;
                }
                if(showLiveEmojiEffect560(emoji,sender,actor)){
                    KingPartyReaction183.remember(seenLiveEmojiEventsV530,id);pendingReaction201.remove(id);return;
                }
                if(++attempts<12)reactionHandler201.postDelayed(this,125);
                else pendingReaction201.remove(id);
            }
        },125);
    }

    private long roomEffectNow(){
        return roomEffectClock.now(System.currentTimeMillis(),android.os.SystemClock.elapsedRealtime());
    }

    private String seatInviteKey(DocumentSnapshot invite){
        return invite.getReference().getPath()+"|"+invite.getString("seatId")+"|"+invite.get("createdAt")
            +"|"+invite.getString("targetSessionId");
    }

    private boolean currentAutomaticSeatInvite(DocumentSnapshot invite,String session){
        if(!Boolean.TRUE.equals(invite.getBoolean("automatic")))return true;
        Long expires=invite.getLong("expiresAtMs");
        return session.equals(invite.getString("targetSessionId"))&&expires!=null&&expires>System.currentTimeMillis();
    }

    private void showPendingSeatInvite(){
        DocumentSnapshot invite=pendingSeatInvite;
        if(!partyVisualForeground995||!cloudRoom||!memberSeen||user==null||roomId==null
            ||seatInviteDialogV530!=null||invite==null||isFinishing()||isDestroyed())return;
        String uid=user.getUid(),room=roomId,session=presenceSession967;
        int visit=presenceGeneration967;
        DocumentReference parent=invite.getReference().getParent().getParent();
        if(parent==null||!room.equals(parent.getId())||!uid.equals(invite.getString("targetUid"))
            ||!currentAutomaticSeatInvite(invite,session))return;
        String key=seatInviteKey(invite);
        if(key.equals(lastSeatInviteKeyV530))return;
        String seat=invite.getString("seatId");
        if(seat==null||!seat.matches("[1-9]|1[0-2]"))return;
        int number=Integer.parseInt(seat);
        boolean automatic=Boolean.TRUE.equals(invite.getBoolean("automatic"));
        String by=str(invite,"invitedByName","Host");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Mic seat invitation")
            .setMessage((automatic?"An open mic seat is available. ":by+" invited you. ")
                +"Take Seat "+number+"? Your microphone stays off.")
            .setNegativeButton("Decline",(d,w)->{
                lastSeatInviteKeyV530=key;
                if(!isActivePresence967(room,uid,visit))return;
                db.runTransaction(transaction->{
                    DocumentSnapshot current=transaction.get(invite.getReference());
                    if(current.exists()&&key.equals(seatInviteKey(current)))transaction.delete(invite.getReference());
                    return null;
                });
            }).setPositiveButton("Accept",(d,w)->{
                lastSeatInviteKeyV530=key;
                if(isActivePresence967(room,uid,visit))acceptSeatInviteV530(invite,number);
            }).setOnCancelListener(d->lastSeatInviteKeyV530=key).create();
        seatInviteDialogV530=dialog;
        dialog.setOnDismissListener(d->{
            if(seatInviteDialogV530==dialog)seatInviteDialogV530=null;
            if(pendingSeatInvite!=null&&!key.equals(seatInviteKey(pendingSeatInvite)))showPendingSeatInvite();
        });
        dialog.show();
        if(automatic){
            Long expires=invite.getLong("expiresAtMs");
            if(expires!=null&&dialog.getWindow()!=null)dialog.getWindow().getDecorView().postDelayed(()->{
                if(seatInviteDialogV530==dialog)dialog.dismiss();
            },Math.max(0,Math.min(45_000,expires-System.currentTimeMillis())));
        }
    }

    private void acceptSeatInviteV530(DocumentSnapshot inviteV530, int seatNoV530) {
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null)return;
        if(seatNoV530<1||seatNoV530>16){toast("Invalid invite seat");return;}
        final String expectedRoom9912=roomId, expectedUid9912=user.getUid(),expectedSession=presenceSession967;
        final String invitationKey=seatInviteKey(inviteV530);
        final int generation9912=presenceGeneration967;
        final DocumentReference room9912=db.collection("live_rooms").document(expectedRoom9912);
        final DocumentReference seat9912=room9912.collection("seats").document(String.valueOf(seatNoV530));
        final DocumentReference invitation9912=inviteV530.getReference();
        db.runTransaction(tx9912->{
            DocumentSnapshot freshRoom9970=tx9912.get(room9912);
            DocumentSnapshot ownMember9970=tx9912.get(
                room9912.collection("members").document(expectedUid9912));
            DocumentSnapshot currentInvite9912=tx9912.get(invitation9912);
            DocumentSnapshot lock=tx9912.get(room9912.collection("seat_locks").document(String.valueOf(seatNoV530)));
            if(!freshRoom9970.exists()||Boolean.TRUE.equals(freshRoom9970.getBoolean("closed"))
                ||!ownMember9970.exists()||!expectedUid9912.equals(ownMember9970.getString("uid"))
                ||!expectedSession.equals(ownMember9970.getString("sessionId")))
                throw new IllegalStateException("Party member must rejoin");
            Long capacity9970=freshRoom9970.getLong("maxSeats");
            if(!KingPartyLiveSeats9970.allowed(
                 capacity9970==null?8:capacity9970.intValue(),seatNoV530))
                throw new IllegalStateException("Invited seat was removed by Host");
            boolean automatic=Boolean.TRUE.equals(currentInvite9912.getBoolean("automatic"));
            if(!currentInvite9912.exists()||!invitationKey.equals(seatInviteKey(currentInvite9912))
               ||!expectedUid9912.equals(currentInvite9912.getString("targetUid"))
               ||!currentAutomaticSeatInvite(currentInvite9912,expectedSession)
               ||(automatic&&!Boolean.TRUE.equals(freshRoom9970.getBoolean("autoSeatInviteEnabled"))))
                throw new IllegalStateException("Seat invite expired");
            if(Boolean.TRUE.equals(lock.getBoolean("locked"))||Boolean.TRUE.equals(freshRoom9970.getBoolean("locked")))
                throw new IllegalStateException("Invited mic seat is locked");
            java.util.ArrayList<DocumentReference> refs9970=new java.util.ArrayList<>();
            java.util.ArrayList<DocumentSnapshot> seats9970=new java.util.ArrayList<>();
            for(int number9970=1;number9970<=KingPartyLiveSeats9970.MAX_SEAT_ID;number9970++){
                DocumentReference ref9970=room9912.collection("seats")
                    .document(String.valueOf(number9970));
                refs9970.add(ref9970);seats9970.add(tx9912.get(ref9970));
            }
            if(automatic&&seats9970.stream().anyMatch(seat->expectedUid9912.equals(seat.getString("uid"))))
                throw new IllegalStateException("You already have a mic seat");
            DocumentSnapshot occupied9912=seats9970.get(seatNoV530-1);
            if(occupied9912.exists()
               &&!expectedUid9912.equals(occupied9912.getString("uid")))
                throw new IllegalStateException("Invited mic seat is occupied");
            for(int i9970=0;i9970<seats9970.size();i9970++)
                if(i9970!=seatNoV530-1&&seats9970.get(i9970).exists()
                  &&expectedUid9912.equals(seats9970.get(i9970).getString("uid")))
                    tx9912.delete(refs9970.get(i9970));
            if(!occupied9912.exists()){
                Map<String,Object> seatData9912=new HashMap<>();
                seatData9912.put("uid",expectedUid9912);
                seatData9912.put("name",safeName());seatData9912.put("micOn",false);
                seatData9912.put("joinedAt",FieldValue.serverTimestamp());
                tx9912.set(seat9912,seatData9912);
            }
            tx9912.delete(invitation9912);
            return null;
        }).addOnSuccessListener(v->{
            if(!isActivePresence967(expectedRoom9912,expectedUid9912,generation9912))return;
            addEvent("seat",safeName()+" accepted a seat invite for seat "+seatNoV530);
        }).addOnFailureListener(e->{
            if(isActivePresence967(expectedRoom9912,expectedUid9912,generation9912))
                toast("Could not accept seat invite: "+msg(e));
        });
    }

    // One foreground tap can span a permission prompt, voice config and a seat claim.
    // Never resume an old request after navigating away or changing accounts.
    private int pendingSeat219=-1, pendingVisit219, pendingTicket219;
    private String pendingUid219="", pendingRoom219="";
    private boolean permission219, confirmedSeat219;
    private int voiceRetry277;
    private void clearPending219(){
        autoSeat344=-1;
        pendingSeat219=-1;permission219=false;confirmedSeat219=false;voiceRetry277=0;++pendingTicket219;
    }
    private void continueMic219(){
        if(pendingSeat219<1)return;
        if(!partyVisualForeground995||partyMinimized||!memberSeen||user==null||
            !isActivePresence967(pendingRoom219,pendingUid219,pendingVisit219)||
            (muteAll&&!isModerator())||micOn||micTogglePending968){
            clearPending219();refreshMicControl();return;
        }
        if(permission219||!confirmedSeat219||mySeat!=pendingSeat219)return;
        if(!canConnectPartyVoice())return;
        if(!KingPartySeatRoster190.unique(seatUids,pendingUid219,mySeat))return;
        clearPending219();toggleMic();
    }
    private void startMic219(){
        if(!memberSeen||user==null||db==null){toast("Joining the room…");return;}
        if(muteAll&&!isModerator()){toast("Host muted all seats");return;}
        int seat=mySeat>0?mySeat:isOwner()&&hostConsoleEnabled?KingPartyLiveSeats9970.consoleSeat(maxSeats):firstFreeMicSeat940();
        if(mySeat<1&&(seat<1||(seat!=KingPartyLiveSeats9970.consoleSeat(maxSeats)&&(roomLocked||lockedSeats.contains(seat))))){
            toast("Choose an available unlocked mic seat.");return;
        }
        if(mySeat<1&&guestQueue359()){myQueue359(seat);return;}
        pendingSeat219=seat;pendingVisit219=presenceGeneration967;pendingUid219=user.getUid();pendingRoom219=roomId;
        int ticket=++pendingTicket219;
        voiceRetry277=0;
        confirmedSeat219=mySeat==seat;
        permission219=checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED;
        refreshMicControl();
        partyJoinHandler977.postDelayed(()->{
            if(ticket!=pendingTicket219)return;
            if(!inRoomVoiceJoined940)duoPeer223=null;
            clearPending219();refreshMicControl();
            if(partyVisualForeground995&&!partyMinimized)toast("Mic still off • tap to retry");
        },20000);
        if(permission219){requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},2190);return;}
        prepareMic219();
    }
    private void prepareMic219(){
        if(pendingSeat219<1||!partyVisualForeground995||partyMinimized||
            !isActivePresence967(pendingRoom219,pendingUid219,pendingVisit219)){clearPending219();return;}
        if(!roomVoicePolicyVerified)retryPolicy219();
        else if(!canConnectPartyVoice())checkCloudflareVoiceConfig10066(roomId,user.getUid(),presenceGeneration967,roomListenerGeneration982,true);
        if(!confirmedSeat219)changeCloudSeat190(pendingSeat219,false);
        continueMic219();
    }
    private void retryPolicy219(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null)return;
        final int visit=presenceGeneration967,binding=roomListenerGeneration982;
        final String room=roomId,uid=user.getUid();
        db.collection("live_rooms").document(room).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(doc->{
                if(!activeRoomCallback982(room,uid,visit,binding)||roomVoicePolicyVerified||
                    !doc.exists()||doc.getMetadata().hasPendingWrites()||Boolean.TRUE.equals(doc.getBoolean("closed")))return;
                roomPrivate=Boolean.TRUE.equals(doc.getBoolean("isPrivate"));
                roomHasPassword=Boolean.TRUE.equals(doc.getBoolean("hasPassword"));
                roomEntranceMode9931=str(doc,"entranceMode","legacy");
                muteAll=Boolean.TRUE.equals(doc.getBoolean("muteAll"));
                roomVoicePolicyVerified=true;
                checkCloudflareVoiceConfig10066(room,uid,visit,binding,true);
                continueMic219();
            }).addOnFailureListener(e->{if(activeRoomCallback982(room,uid,visit,binding)&&!roomVoicePolicyVerified){
                clearPending219();refreshMicControl();voiceState10065("Room offline • retry");
            }});
    }
    private String duoPeer223;
    private TextView invite224;
    private String visibleInvite224="", dismissedInvite224="";
    private void hideInvite224(){
        visibleInvite224="";
        if(invite224!=null){invite224.setVisibility(View.GONE);invite224.setOnClickListener(null);}
    }
    private void showMicInvite224(List<DocumentSnapshot> docs){
        if(!publicDuo223()||user==null||partyMinimized||!partyVisualForeground995||
                invite224==null||duoPeer223!=null||pendingSeat219>0||
                (muteAll&&!isModerator())){hideInvite224();return;}
        final String uid=user.getUid(),room=roomId;
        final int visit=presenceGeneration967;
        for(DocumentSnapshot doc:docs){
            String peer=doc.getId();
            if(peer.equals(uid)||!peer.equals(doc.get("uid"))||!(doc.get("duo223") instanceof Map))continue;
            Map<?,?> m=(Map<?,?>)doc.get("duo223");
            if(!uid.equals(m.get("to"))||!"".equals(m.get("target"))||
              !(m.get("sentAt") instanceof com.google.firebase.Timestamp)||
              !(m.get("visit") instanceof String)||!m.get("visit").equals(doc.get("sessionId"))||
              !(m.get("id") instanceof String)||!m.get("id").toString().matches("[a-f0-9-]{36}"))continue;
            long age=roomEffectNow()-((com.google.firebase.Timestamp)m.get("sentAt")).toDate().getTime();
            String key=peer+"/"+m.get("id");
            if(age< -3000||age>=42000||key.equals(dismissedInvite224))continue;
            if(key.equals(visibleInvite224))return;
            visibleInvite224=key;
            String name=str(doc,"name","Member");
            invite224.setText("🎙  "+name+" • 2-person Mic   ›");
            invite224.setVisibility(View.VISIBLE);
            invite224.setOnClickListener(v->{
                if(!key.equals(visibleInvite224))return;
                if(!isActivePresence967(room,uid,visit)||!publicDuo223()||partyMinimized||!partyVisualForeground995)return;
                if(micTogglePending968){toast("Wait for the mic change, then tap the invitation");return;}
                if(micOn){
                    new AlertDialog.Builder(this).setTitle("Switch to 2-person Mic?")
                        .setMessage("Mute your room mic first. Tap the invitation again to review and accept the private call.")
                        .setNegativeButton("Cancel",null).setPositiveButton("Mute room mic",(dlg,which)->{
                            if(key.equals(visibleInvite224)&&isActivePresence967(room,uid,visit)&&micOn&&
                               !micTogglePending968&&duoPeer223==null)toggleMic();
                        }).show();
                    return;
                }
                new AlertDialog.Builder(this).setTitle("Mic invite • "+name)
                    .setMessage("Only you two hear the call. A direct connection can reveal your IP to each other. Tap Mic to mute. Tap the voice status to end.")
                    .setNegativeButton("Decline",(d,w)->{dismissedInvite224=key;
                        if(key.equals(visibleInvite224)&&isActivePresence967(room,uid,visit)){
                            hideInvite224();
                            final String ownVisit=presenceSession967;
                            DocumentReference self=db.collection("live_rooms").document(room).collection("members").document(uid);
                            db.runTransaction(tx->{
                                DocumentSnapshot d227=tx.get(self);
                                if(ownVisit.equals(d227.get("sessionId")))tx.update(self,"decline227",m.get("id"));
                                return null;
                            }).addOnFailureListener(e->toast("Could not notify caller"));
                        }})
                    .setPositiveButton("Accept",(d,w)->{
                        if(!key.equals(visibleInvite224)||!isActivePresence967(room,uid,visit)||
                          !publicDuo223()||partyMinimized||!partyVisualForeground995||micOn||micTogglePending968||
                          pendingSeat219>0||duoPeer223!=null||!seatUids.containsValue(peer)||
                          !m.get("visit").equals(verifiedMemberSessions.get(peer))||(muteAll&&!isModerator())){
                            toast("Invite unavailable • check seats");return;
                        }
                        hideInvite224();stopInRoomVoice940(true);roomVoiceOptedIn957=false;soundOn=false;
                        duoPeer223=peer;toggleMic();
                    }).show();
            });
            partyJoinHandler977.postDelayed(()->{if(key.equals(visibleInvite224))hideInvite224();},42000-age);
            return;
        }
        hideInvite224();
    }
    private boolean publicDuo223(){
        return cloudRoom&&memberSeen&&roomVoicePolicyVerified&&!roomPrivate&&!roomHasPassword&&
            ("free".equals(roomEntranceMode9931)||"legacy".equals(roomEntranceMode9931));
    }
    private KingSolo231 solo231;
    private boolean soloLive231;
    private int soloSeat231,soloVisit231;
    private String soloRoom231,soloUid231;
    private boolean alone231(){
        return cloudRoom&&memberSeen&&user!=null&&mySeat>0&&liveMemberCount<=1&&
            !partyMinimized&&partyVisualForeground995&&!micOn&&!micTogglePending968&&duoPeer223==null&&
            (!muteAll||isModerator())&&KingPartySeatRoster190.unique(seatUids,user.getUid(),mySeat)
            &&giftRecipients().isEmpty();
    }
    private void stopSolo231(){
        if(solo231!=null){
            solo231.close();
            if(voiceStatus10065!=null){
                voiceStatus10065.setText("Mic off · Tap to connect");
                voiceStatus10065.setContentDescription("Microphone off. Tap for voice options");
            }
        }
        solo231=null;soloLive231=false;soloSeat231=0;
    }
    private void endSolo231(){
        stopSolo231();refreshMicControl();rebuildSeats();
        voiceState10065("Mic off · Tap to connect");
    }
    private int lastSoloBars232=-1;
    private void startSolo231(){
        if(!alone231()||soloSeat231!=mySeat||!isActivePresence967(soloRoom231,soloUid231,soloVisit231)){
            stopSolo231();return;
        }
        if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},2310);return;
        }
        if(solo231!=null)return;
        lastSoloBars232=-1;solo231=new KingSolo231();refreshMicControl();
        solo231.start((source,level)->{
            if(source!=solo231)return;
            if(level<0||!alone231()||soloSeat231!=mySeat||!isActivePresence967(soloRoom231,soloUid231,soloVisit231)){
                endSolo231();
                if(level<0)toast("Mic unavailable · Check microphone access or close other calls");
                else if(liveMemberCount>1)toast("Someone joined · Tap Mic to speak in the room");
                return;
            }
            if(!soloLive231){soloLive231=true;refreshMicControl();rebuildSeats();toast("Solo mic on · Only your level is shown");}
            KingSeatFrameView meter=seatVoiceMeters.get(soloUid231);
            if(meter!=null)meter.setVoiceLevel(level);
            if(voiceStatus10065!=null){
                int bars=Math.min(8,Math.round(level*8));
                if(bars==lastSoloBars232&&voiceStatus10065.getText().toString().startsWith("Solo"))return;
                lastSoloBars232=bars;
                voiceStatus10065.setText("Solo  "+"▮▮▮▮▮▮▮▮".substring(0,bars)+"········".substring(bars));
                voiceStatus10065.setContentDescription("Local microphone level "+bars+" of 8. Tap to stop");
            }
        });
        KingSolo231 active=solo231;
        partyJoinHandler977.postDelayed(()->{if(active==solo231&&!soloLive231){endSolo231();toast("No mic input · retry");}},4000);
    }
    private int autoSeat344=-1,autoVisit344,seatChange344;
    private String mutedKey344(){return "seatMuted344_"+user.getUid()+"_"+roomId;}
    private String autoKey344(){return "seatAuto344_"+user.getUid();}
    private void maybeOpenSeat344(){
        if(autoSeat344<1||autoVisit344!=presenceGeneration967||mySeat!=autoSeat344||
           !memberSeen||user==null||!partyVisualForeground995||partyMinimized||
           !KingPartySeatRoster190.unique(seatUids,user.getUid(),mySeat))return;
        final int seat=mySeat,visit=autoVisit344,change=seatChange344;
        final String uid=user.getUid(),room=roomId;
        autoSeat344=-1;
        if(micOn||micTogglePending968||pendingSeat219>0||solo231!=null||duoPeer223!=null||
           (muteAll&&!isModerator())||prefs.getBoolean(mutedKey344(),false))return;
        Runnable start=()->{
            if(change!=seatChange344||!isActivePresence967(room,uid,visit)||mySeat!=seat||
               !partyVisualForeground995||partyMinimized||micOn||micTogglePending968||pendingSeat219>0||
               !KingPartySeatRoster190.unique(seatUids,uid,seat)||prefs.getBoolean(mutedKey344(),false))return;
            prefs.edit().putBoolean(autoKey344(),true).apply();
            startMic219();
        };
        if(prefs.getBoolean(autoKey344(),false)){start.run();return;}
        new AlertDialog.Builder(this).setTitle("Join seats with mic on?")
            .setMessage("Your voice will be heard in the room when you take a seat, including your host seat. Tap the microphone to mute. This room remembers your mute.")
            .setPositiveButton("Allow on seats",(d,w)->start.run())
            .setNegativeButton("Stay muted",(d,w)->{
                if(change==seatChange344&&isActivePresence967(room,uid,visit))
                    prefs.edit().putBoolean(mutedKey344(),true).apply();
            }).show();
    }
    private void chooseMic223(){toggleMic();}
    private void chooseDirectVoice278(){
        if(micOn||micTogglePending968||pendingSeat219>0||duoPeer223!=null||!publicDuo223()||user==null){
            toggleMic();return;
        }
        final String room=roomId, uid=user.getUid();
        final int visit=presenceGeneration967;
        List<String> labels=new ArrayList<>(), peers=new ArrayList<>();
        for(int i=1;i<=KingPartyLiveSeats9970.MAX_SEAT_ID;i++){
            String other=seatUids.get(i);
            if(other==null||other.equals(uid)||!KingPartySeatRoster190.unique(seatUids,other,i))continue;
            labels.add("2-person Mic • Seat "+i+" • "+seatNames.get(i));peers.add(other);
        }
        if(peers.isEmpty()){toast("Ask the other user to sit on an unlocked mic seat first.");return;}
        
        new AlertDialog.Builder(this).setTitle("Microphone")
            .setItems(labels.toArray(new String[0]),(dialog,which)->{
                if(!isActivePresence967(room,uid,visit)||micOn||micTogglePending968)return;
                String peer=peers.get(which);
                new AlertDialog.Builder(this).setTitle(labels.get(which))
                    .setMessage("Your partner can accept the invitation in this room. Only you two hear this call. A direct connection can reveal your network IP to each other. Tap Mic to mute, or turn sound off to end.")
                    .setNegativeButton("Cancel",null).setPositiveButton("Connect",(d,w)->{
                        if(!isActivePresence967(room,uid,visit)||!publicDuo223()||!partyVisualForeground995||
                            partyMinimized||micOn||micTogglePending968||!seatUids.containsValue(peer))return;
                        if(muteAll&&!isModerator()){toast("Host muted all seats");return;}
                        stopInRoomVoice940(true);roomVoiceOptedIn957=false;soundOn=false;
                        duoPeer223=peer;toggleMic();
                    }).show();
            }).setNegativeButton("Cancel",null).show();
    }

    private void toggleMic() {
        if(solo231!=null){endSolo231();return;}
        if(!partyVisualForeground995||partyMinimized)return;
        if(cloudRoom&&user!=null&&roomId!=null){
            boolean turnOff344=micOn||micTogglePending968||pendingSeat219>0;
            prefs.edit().putBoolean(mutedKey344(),turnOff344).apply();
            autoSeat344=-1;
        }
        if(pendingSeat219>0){clearPending219();if(!inRoomVoiceJoined940)duoPeer223=null;refreshMicControl();toast("Mic OFF");return;}
        if(cloudRoom&&!micOn&&!micTogglePending968&&(mySeat<1||!canConnectPartyVoice()||
            checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED)){
            startMic219();return;
        }
        if(mySeat<1){toast("Take a Mic seat first");return;}
        if(muteAll&&!isModerator()&&!micOn&&!localMicConsent9956){toast("Host muted all seats");return;}
        if(!cloudRoom){
            micOn=!micOn;
            prefs.edit().putBoolean("mic_"+roomId,micOn).apply();
            seatMics.put(mySeat,micOn);rebuildSeats();refreshMicControl();
            return;
        }
        if(micTogglePending968){
            // Cancel a pending ON without granting capture on its delayed response.
            suspendPartyMicrophone();toast("Mic request cancelled");return;
        }
        if(user!=null&&!KingPartySeatRoster190.unique(seatUids,user.getUid(),mySeat)){
            suspendPartyMicrophone();toast("Duplicate mic seats. Tap your seat and choose Repair.");return;
        }
        final String expectedRoom968=roomId;
        final String expectedUid968=user==null?null:user.getUid();
        final int expectedSeat968=mySeat;
        final int expectedGeneration968=presenceGeneration967;
        final boolean desiredMic968=!micOn;
        if(desiredMic968&&!canConnectPartyVoice()){
            if(roomVoicePolicyVerified&&user!=null)
                checkCloudflareVoiceConfig10066(roomId,user.getUid(),presenceGeneration967,
                    roomListenerGeneration982,true);
            showPartyVoiceUnavailable();
            return;
        }
        if(!desiredMic968&&duoPeer223!=null&&!voiceConferenceConnected10065){
            roomVoiceOptedIn957=false;soundOn=false;stopInRoomVoice940(true);
        }
        if(!desiredMic968)revokeMicConsent9956();
        if(!desiredMic968){micOn=false;refreshMicControl();}
        if(desiredMic968 && android.os.Build.VERSION.SDK_INT>=23 &&
                checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                  !=android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},992);
            toast("Allow microphone access, then tap Mic again to speak.");
            return;
        }
        if(db==null||!memberSeen||!isActivePresence967(expectedRoom968,expectedUid968,expectedGeneration968)
           ||!KingPartyMic968.canToggle(expectedRoom968,expectedUid968,
               seatUids.get(expectedSeat968),expectedSeat968,mySeat,
               cloudRoom,!isFinishing()&&!isDestroyed(),muteAll,isModerator())){
            toast("Your Mic seat is not ready. Wait for the room to sync.");return;
        }
        micTogglePending968=true;
        refreshMicControl();
        final long request=++micRequestGeneration;
        final String session=presenceSession967;
        // An OFF request mutes native audio immediately, even if offline.
        if(!desiredMic968)setInlineAudioMuted940(true);
        final DocumentReference liveRoom=db.collection("live_rooms").document(expectedRoom968);
        final DocumentReference seatRef968=liveRoom.collection("seats").document(String.valueOf(expectedSeat968));
        db.runTransaction(transaction968->{
            DocumentSnapshot member=transaction968.get(liveRoom.collection("members").document(expectedUid968));
            DocumentSnapshot occupied968=transaction968.get(seatRef968);
            if(!session.equals(member.getString("sessionId"))
                ||!occupied968.exists()||!expectedUid968.equals(occupied968.getString("uid")))
                throw new IllegalStateException("Mic seat is no longer assigned to this account");
            if(desiredMic968){
                int owned=0;
                for(int n=1;n<=KingPartyLiveSeats9970.MAX_SEAT_ID;n++){
                    DocumentSnapshot other=n==expectedSeat968?occupied968:transaction968.get(liveRoom.collection("seats").document(String.valueOf(n)));
                    if(expectedUid968.equals(other.getString("uid")))owned++;
                }
                if(owned!=1)throw new IllegalStateException("Repair duplicate mic seats first");
            }
            transaction968.update(seatRef968,"micOn",desiredMic968);
            return null;
        }).addOnSuccessListener(v->{
            if(!isActivePresence967(expectedRoom968,expectedUid968,expectedGeneration968))return;
            if(desiredMic968&&(mySeat!=expectedSeat968
                ||!KingPartyMicConsent9956.canActivate(request,micRequestGeneration,partyVisualForeground995,partyMinimized))){
                rollbackMicRequest(expectedRoom968,expectedUid968,session,expectedGeneration968,expectedSeat968);
                return;
            }
            if(mySeat!=expectedSeat968){micTogglePending968=false;refreshMicControl();return;}
            if(desiredMic968){
                localMicConsent9956=true;
                consentRoom9956=expectedRoom968;
                consentSeat9956=expectedSeat968;
            }else revokeMicConsent9956();
            micOn=desiredMic968;
            seatMics.put(expectedSeat968,desiredMic968);
            if(desiredMic968){
                roomVoiceOptedIn957=true;soundOn=true;
                if(partyShell940!=null&&!inRoomVoiceJoined940)
                    attachInRoomVoice940(partyShell940);
                if(!inRoomVoiceJoined940){
                    // A Firestore mic flag is NOT itself an audio connection.
                    micOn=false;
                    revokeMicConsent9956();
                    seatMics.put(expectedSeat968,false);
                    setVoicePresence900(false);
                    refreshMicControl();
                    rollbackMicRequest(expectedRoom968,expectedUid968,session,expectedGeneration968,expectedSeat968);
                    toast("Voice unavailable • Mic OFF (retry in room)");
                    return;
                }
            }
            micTogglePending968=false;
            setInlineAudioMuted940(!desiredMic968);
            setVoicePresence900(voiceConferenceConnected10065);
            refreshMicControl();
            if(desiredMic968&&!voiceConferenceConnected10065)voiceState10065("Connecting room microphone…");
            // Jitsi native view created. Conference connection still needs a
            // real two-phone network test before it is called LIVE.
            if(partyVisualForeground995)toast(desiredMic968?"Mic ON requested • connecting voice":"Mic OFF");
        }).addOnFailureListener(e->{
            if(!isActivePresence967(expectedRoom968,expectedUid968,expectedGeneration968))return;
            micTogglePending968=false;
            if(!desiredMic968){
                revokeMicConsent9956();
                if(!partyVisualForeground995||partyMinimized){
                    micTogglePending968=true;
                    rollbackMicRequest(expectedRoom968,expectedUid968,session,expectedGeneration968,expectedSeat968);
                    return;
                }
            }
            refreshMicControl();
            if(partyVisualForeground995)toast("Mic sync failed: "+msg(e));
        });
    }
    private com.google.android.gms.tasks.Task<Void> muteSeatForVisit(String room,String uid,String session,int seat){
        final DocumentReference liveRoom=db.collection("live_rooms").document(room);
        final DocumentReference member=liveRoom.collection("members").document(uid);
        final DocumentReference occupied=liveRoom.collection("seats").document(String.valueOf(seat));
        return db.runTransaction(transaction->{
            DocumentSnapshot currentMember=transaction.get(member);
            DocumentSnapshot currentSeat=transaction.get(occupied);
            if(session.equals(currentMember.getString("sessionId"))&&uid.equals(currentSeat.getString("uid"))
                &&Boolean.TRUE.equals(currentSeat.getBoolean("micOn")))transaction.update(occupied,"micOn",false);
            return null;
        });
    }

    private void rollbackMicRequest(String room,String uid,String session,int visit,int seat){
        muteSeatForVisit(room,uid,session,seat).addOnCompleteListener(result->{
            if(!isActivePresence967(room,uid,visit))return;
            micTogglePending968=false;
            if(!result.isSuccessful())KingStability.nonFatal(this,"mic-rollback",result.getException());
            refreshMicControl();
        });
    }

    private void muteOwnedSeat9920(String cause9920){
        if(db==null||user==null||!cloudRoom||roomId==null||mySeat<1)return;
        muteSeatForVisit(roomId,user.getUid(),presenceSession967,mySeat).addOnFailureListener(error->
            KingStability.nonFatal(this,"mic-owner-guard-9920:"+cause9920,error));
    }

    private static java.lang.ref.WeakReference<PartyActivity> foreground255=
        new java.lang.ref.WeakReference<>(null);

    static void addBoardMic255(android.app.Activity board, LinearLayout page, String room){
        PartyActivity owner=foreground255.get();
        if(owner==null||room==null||!room.equals(owner.roomId)||!owner.cloudRoom||!owner.memberSeen
                ||owner.getTaskId()!=board.getTaskId())return;
        KingPartyActionVisit187 visit=owner.captureActionVisit187();
        android.widget.Button mic=new android.widget.Button(board);
        mic.setAllCaps(false);
        mic.setTextColor(android.graphics.Color.WHITE);
        mic.setBackgroundColor(0xff503080);
        page.addView(mic,0,new LinearLayout.LayoutParams(-1,-2));
        Runnable sync=new Runnable(){
            public void run(){
                if(!mic.isAttachedToWindow())return;
                PartyActivity p=foreground255.get();
                boolean live=p!=null&&p.activeActionVisit187(visit)&&p.partyVisualForeground995;
                mic.setEnabled(live);
                mic.setText(!live?"Party voice unavailable":p.micTogglePending968?"Mic pending • cancel":
                    p.micOn?(p.voiceConferenceConnected10065?"Mic ON • mute":"Mic connecting • mute"):
                    p.mySeat<1?"Mic OFF • take a Party seat":"Mic OFF • talk in Party");
                mic.postDelayed(this,400);
            }
        };
        mic.addOnAttachStateChangeListener(new android.view.View.OnAttachStateChangeListener(){
            public void onViewAttachedToWindow(android.view.View v){sync.run();}
            public void onViewDetachedFromWindow(android.view.View v){v.removeCallbacks(sync);}
        });
        mic.setOnClickListener(v->{
            PartyActivity p=foreground255.get();
            if(p==null||!p.activeActionVisit187(visit)||!p.partyVisualForeground995||!v.hasWindowFocus())return;
            if(p.micOn||p.micTogglePending968){p.suspendPartyMicrophone();return;}
            if(board==p){p.toggleMic();return;}
            if(p.mySeat<1||!p.canConnectPartyVoice()||p.alone231()){
                p.toast("Join a mic seat and connect voice in Party first");return;
            }
            if(board.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){
                board.requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},2550);
                p.toast("Allow microphone, then tap Talk again");return;
            }
            p.toggleMic();
        });
    }

    private void suspendPartyMicrophone(){
        autoSeat344=-1;
        stopSolo231();
        clearPending219();
        if(duoPeer223!=null){roomVoiceOptedIn957=false;soundOn=false;stopInRoomVoice940(true);}
        ++micRequestGeneration;
        boolean wasOpen=micOn||localMicConsent9956;
        micOn=false;
        revokeMicConsent9956();
        if(wasOpen&&!micTogglePending968&&cloudRoom&&db!=null&&user!=null&&roomId!=null&&mySeat>0){
            micTogglePending968=true;
            rollbackMicRequest(roomId,user.getUid(),presenceSession967,presenceGeneration967,mySeat);
        }
        refreshMicControl();
    }

    private void refreshMicControl(){
        refreshRoomAudio200();
        if(micLabel==null)return;
        boolean live10065=soloLive231||micOn&&voiceConferenceConnected10065;
        boolean waiting219=solo231!=null&&!soloLive231||pendingSeat219>0||micTogglePending968||micOn&&!voiceConferenceConnected10065;
        micLabel.setText("");
        android.graphics.drawable.Drawable micArt=getDrawable(waiting219?R.drawable.royal_mic_waiting:live10065?R.drawable.royal_mic_on:R.drawable.royal_mic_off).mutate();
        micArt.setTint(Color.WHITE);
        micArt.setBounds(0,0,dp(24),dp(24));micLabel.setCompoundDrawables(null,null,null,null);
        micLabel.setCompoundDrawablePadding(dp(0));micLabel.setIncludeFontPadding(false);
        micLabel.setSingleLine(true);
        micLabel.setTextSize(10);
        micLabel.setPadding(0,0,0,0);
        micLabel.setGravity(Gravity.CENTER);
        micLabel.setTextColor(live10065?0xff6ff2bc:0xfff0e9fb);
        GradientDrawable disc344=new GradientDrawable();disc344.setShape(GradientDrawable.OVAL);
        disc344.setColor(waiting219?0x886b512b:live10065?0x66407266:0x55474b55);
        android.graphics.drawable.LayerDrawable button344=new android.graphics.drawable.LayerDrawable(
            new android.graphics.drawable.Drawable[]{disc344,micArt});
        button344.setLayerSize(0,dp(36),dp(36));button344.setLayerGravity(0,Gravity.CENTER);
        button344.setLayerSize(1,dp(24),dp(24));button344.setLayerGravity(1,Gravity.CENTER);
        micLabel.setBackground(button344);
        micLabel.setContentDescription(soloLive231?"Solo mic on. Audio stays on this phone. Tap to stop":waiting219?"Microphone waiting for voice connection":live10065?"Mic is on in Party room. Tap to turn off":"Mic is off. Tap to turn on without leaving Party room");
    }
    private void toggleSound(){
        if(listenAfterVoiceCheck200){listenAfterVoiceCheck200=false;soundOn=false;roomVoiceOptedIn957=false;refreshRoomAudio200();return;}
        soundOn=!soundOn;roomVoiceOptedIn957=soundOn;
        refreshRoomAudio200();
        if(!soundOn){micOn=false;revokeMicConsent9956();if(mySeat>0)muteOwnedSeat9920("sound-off");stopInRoomVoice940(true);refreshMicControl();voiceState10065("Voice off • tap to connect");toast("Voice and microphone off");}
        else if(cloudRoom&&memberSeen&&partyShell940!=null){
            if(!canConnectPartyVoice()&&roomVoicePolicyVerified&&user!=null){
                // Explicit speaker tap can request listen-only audio after configuration.
                // Never set mic consent here, even if the user occupies a mic seat.
                listenRetries366=0;listenAfterVoiceCheck200=true;soundOn=false;roomVoiceOptedIn957=false;refreshRoomAudio200();
                checkCloudflareVoiceConfig10066(roomId,user.getUid(),presenceGeneration967,roomListenerGeneration982,true);
                voiceState10065("Checking room audio…");return;
            }
            attachInRoomVoice940(partyShell940);refreshRoomAudio200();
        }
    }
    private void refreshRoomAudio200(){
        if(roomAudio198!=null){
            roomAudio198.setText(listenAfterVoiceCheck200?"…":soundOn?"🔊":"🔇");
            roomAudio198.setContentDescription(listenAfterVoiceCheck200?"Checking room audio; tap to cancel":soundOn?"Room audio on":"Room audio off");
        }
    }
    private String musicPrefsKey(){return "music_playlist_"+(user==null?"local":user.getUid());}
    private void loadMusicPlaylist(){
        musicUris.clear();musicNames.clear();musicRemoteUrls.clear();musicCloudIds.clear();
        if(prefs!=null)roomMusicVolume=prefs.getInt(musicPrefsKey()+"_volume",100)/100f;
        String raw=prefs==null?"":prefs.getString(musicPrefsKey(),"");
        if(raw==null||raw.isEmpty())return;
        for(String row:raw.split("\\n")){
            if(row==null||row.isEmpty())continue;String[] parts=row.split("\\t",-1);if(parts.length<2)continue;
            try{
                String u=Uri.decode(parts[0]);String n=Uri.decode(parts[1]);String remote=parts.length>2?Uri.decode(parts[2]):"";
                if(!u.isEmpty()){musicUris.add(u);musicNames.add(n.isEmpty()?"Unknown song":n);musicRemoteUrls.add(remote==null?"":remote);musicCloudIds.add("");}
            }catch(Exception ignored){}
        }
    }
    private void saveMusicPlaylist(){
        if(prefs==null)return;StringBuilder out=new StringBuilder();
        while(musicRemoteUrls.size()<musicUris.size())musicRemoteUrls.add("");
        for(int i=0;i<musicUris.size();i++){
            if(i>0)out.append('\n');
            out.append(Uri.encode(musicUris.get(i))).append('\t').append(Uri.encode(musicNames.get(i))).append('\t').append(Uri.encode(musicRemoteUrls.get(i)==null?"":musicRemoteUrls.get(i)));
        }
        prefs.edit().putString(musicPrefsKey(),out.toString()).apply();
    }

    private void openRequestedPanel940(){
        if(!memberSeen||!cloudRoom||roomId==null||requestedPanel940==null||requestedPanel940.trim().isEmpty()||isFinishing()||isDestroyed())return;
        String panel=requestedPanel940;requestedPanel940="";
        if("room348".equals(panel))return;
        if("chat348".equals(panel)){
            EditText input=composerBox;
            if(input!=null){input.requestFocus();keepRoomKeyboard881(input);}
        }
        else if("pk348".equals(panel))pkBattle();
        else if("backpack348".equals(panel))backpackGiftDialog700();
        else if(panel.startsWith("team348:"))openRoomGames740(panel.substring(8));
        else if("music".equals(panel))musicPanel();
        else if("song".equals(panel))karaokeDialog();
        else if("ktv".equals(panel))ktvQueuePanel();
        else if("parity-ktv".equals(panel))openParity870("ktv");
        else if("parity-pk".equals(panel))openParity870("pk");
        else if("parity-stage".equals(panel))openParity870("stage");
        else if("radio".equals(panel))radioMicPanel();
        else if("theme".equals(panel))themeRoomPanel();
        else if("seats".equals(panel))roomSeatPanel();
        else if("games".equals(panel))openRoomGames740();
        else if("billboard".equals(panel))roomBillboardDialog();
        else if("admins".equals(panel))administratorDialog();
        else if("banned".equals(panel))banListDialog();
        else if("invite348".equals(panel))inviteDialog();
        else if("rename".equals(panel)){if(isOwner())renameRoomDialog();else toast("Only the room owner can rename this room");}
        else if("category".equals(panel)){if(isOwner())changeCategoryDialog();else toast("Only the room owner can change the category");}
        else if("privacy".equals(panel))roomSettingsPanel();
        else if("entrance_settings".equals(panel)){if(isOwner())channelEntranceSettings9931();else toast("Only the room owner changes entrance privacy");}
        else if("room_password".equals(panel)){if(isOwner())setRoomPasswordDialog();else toast("Only the room owner changes passwords");}
        else if("moderation".equals(panel)){if(isModerator())moderationPanel();else toast("Host or administrator permission required");}
        else if("close_room".equals(panel)){
            if(!isOwner()){toast("Only the room owner can close the room");return;}
            final KingPartyActionVisit187 visit348=captureActionVisit187();
            new AlertDialog.Builder(this).setTitle("Close this Party room?")
                .setMessage(roomName+" will close for everyone.")
                .setNegativeButton("Cancel",null).setPositiveButton("Close room",(dialog,button)->{
                    if(activeActionVisit187(visit348)&&isOwner())closeRoom();
                    else toast("Room changed. Please try again.");
                }).show();
        }
        else if("seat_requests".equals(panel)){if(isModerator())allSeatRequestsDialog();else requestMicSeat940();}
        else if("announcement".equals(panel)){if(isModerator())editAnnouncement();else roomBillboardDialog();}
        else if("voice_connection".equals(panel))showVoiceConnection10065();
        else if("video_controls".equals(panel))openVideoRoom();
        else if(panel.startsWith("template:")){
            String name=panel.substring("template:".length());
            if(java.util.Arrays.asList("Chat Room","Pick Me!","Coupling","Ceremony","Dominoes Chat Room","Ludo Chat Room","SHEEP & PUZZLES","Draw & Guess","Bingo").contains(name))startRoomTemplate(name);
            else toast("Unsupported room template");
        }
        else if("data".equals(panel))partyDataPanel();
        else if("atmosphere".equals(panel))atmospherePanel();
        else if("host".equals(panel))hostProfileDialog();
        else if("channel".equals(panel))channelPanel();
        else if("channel_tools".equals(panel))channelTools();
        else if("channel_zone".equals(panel))openChannelZone();
        else if("ranking".equals(panel))roomRankingDialog();
        else if("broadcast".equals(panel))friendBroadcast610();
        else toast("Room action unavailable. Open All Party tools.");
    }

    private boolean canControlRoomMusic(){
        return !cloudRoom||isOwner()||(coHost&&administratorMusicAllowed);
    }

    private boolean requireRoomMusicControl(){
        if(canControlRoomMusic())return true;
        toast(administratorMusicAllowed?"The Host or an administrator controls room music.":"Only the Host controls room music.");
        return false;
    }

    private void musicPanel(){
        final AlertDialog[] holder=new AlertDialog[1];
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(0,dp(8),0,dp(10));root.setBackgroundColor(0xff21162f);
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(dp(12),0,dp(10),0);
        TextView back=tv("‹",28,0xffffdda0,true);back.setGravity(Gravity.CENTER);head.addView(back,new LinearLayout.LayoutParams(dp(KingNav.ACTION_HEIGHT_DP),dp(KingNav.ACTION_HEIGHT_DP)));
        back.setContentDescription("Close playlist");
        TextView title=tv("Playlist ("+musicNames.size()+")",18,Color.WHITE,true);title.setGravity(Gravity.CENTER_VERTICAL);head.addView(title,new LinearLayout.LayoutParams(0,dp(58),1));
        final boolean[] editMode={false};
        TextView edit=tv("Edit",KingNav.ACTION_TEXT_SP,0xffffdda0,true);edit.setGravity(Gravity.CENTER);head.addView(edit,new LinearLayout.LayoutParams(dp(64),dp(58)));root.addView(head,new LinearLayout.LayoutParams(-1,dp(62)));

        LinearLayout searchBar=new LinearLayout(this);searchBar.setGravity(Gravity.CENTER_VERTICAL);searchBar.setPadding(dp(14),dp(4),dp(14),dp(8));searchBar.setBackground(bg(0xff221733,12));
        EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Search for songs");search.setHintTextColor(0xffd4c8e5);search.setTextColor(Color.WHITE);search.setBackgroundColor(Color.TRANSPARENT);searchBar.addView(search,new LinearLayout.LayoutParams(0,dp(54),1));
        TextView go=pill("⌕",0x22000000,null);go.setTextSize(24);searchBar.addView(go,new LinearLayout.LayoutParams(dp(56),dp(46)));root.addView(searchBar,new LinearLayout.LayoutParams(-1,dp(66)));

        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);scroll.addView(list);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView add=pill("Add music",Color.WHITE,this::openMusicPicker);add.setTextColor(0xff332116);add.setTextSize(KingNav.ACTION_TEXT_SP);LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(-1,dp(58));alp.setMargins(dp(42),dp(10),dp(42),0);root.addView(add,alp);
        edit.setVisibility(canControlRoomMusic()?View.VISIBLE:View.GONE);
        add.setVisibility(canControlRoomMusic()?View.VISIBLE:View.GONE);

        TextView now343=pill("♫   Now playing",0xff603867,()->{
            if(holder[0]!=null)holder[0].dismiss();
            showRoomMusicPlayer();
        });
        root.addView(now343,1,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView bulk360=pill("Select all",0xff774059,()->selectTracks360(holder[0],search.getText().toString()));
        root.addView(bulk360,2,new LinearLayout.LayoutParams(-1,dp(46)));
        Runnable refresh=()->{now343.setVisibility(currentSong.isEmpty()?View.GONE:View.VISIBLE);boolean control=canControlRoomMusic();edit.setVisibility(control?View.VISIBLE:View.GONE);add.setVisibility(control?View.VISIBLE:View.GONE);if(!control)editMode[0]=false;
            if(musicNames.isEmpty())editMode[0]=false;
            bulk360.setVisibility(editMode[0]&&control?View.VISIBLE:View.GONE);
            edit.setText(editMode[0]?"Done":"Edit");
            edit.setVisibility(control&&!musicNames.isEmpty()?View.VISIBLE:View.GONE);
            now343.setText("♫   "+currentSong+"   ›");now343.setSingleLine(true);
            now343.setEllipsize(android.text.TextUtils.TruncateAt.END);
            title.setText("Playlist ("+musicNames.size()+")"+(pendingMusicUploads>0?" · ↑"+pendingMusicUploads:""));renderMusicPlaylistRows(list,search.getText().toString(),editMode[0],holder[0]);};
        go.setContentDescription("Search songs");
        search.setContentDescription("Playlist search");
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        Runnable submit359=()->{
            refresh.run();
            ((android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(search.getWindowToken(),0);
            scroll.scrollTo(0,0);
        };
        go.setOnClickListener(v->submit359.run());
        search.setOnEditorActionListener((v,id,event)->{
            if(id!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;
            submit359.run();return true;
        });
        edit.setOnClickListener(v->{if(!requireRoomMusicControl())return;editMode[0]=!editMode[0];edit.setText(editMode[0]?"Done":"Edit");refresh.run();});
        AlertDialog dialog=new AlertDialog.Builder(this).setView(root).create();holder[0]=dialog;back.setOnClickListener(v->dialog.dismiss());
        if(roomMusicPlaylistSheet!=null)roomMusicPlaylistSheet.dismiss();
        roomMusicPlaylistSheet=dialog;musicPlaylistRefresh=refresh;
        dialog.setOnDismissListener(v->{if(roomMusicPlaylistSheet==dialog){roomMusicPlaylistSheet=null;musicPlaylistRefresh=null;}});
        search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int n,int a){}public void onTextChanged(CharSequence s,int st,int b,int n){refresh.run();}public void afterTextChanged(android.text.Editable e){}});
        dialog.setOnShowListener(v->{android.view.Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-1);w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawableResource(android.R.color.transparent);}});
        refresh.run();dialog.show();
    }
    private void renderMusicPlaylistRows(LinearLayout list,String query,boolean editMode,AlertDialog dialog){
        list.removeAllViews();String q=query==null?"":query.trim().toLowerCase(java.util.Locale.ROOT);int shown=0;
        for(int i=0;i<musicNames.size();i++){
            String name=musicNames.get(i);if(!q.isEmpty()&&!name.toLowerCase(java.util.Locale.ROOT).contains(q))continue;shown++;final String songUri=musicUris.get(i);
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(28),dp(10),dp(18),dp(10));row.setBackground(bg(0xff392c51,12));
            LinearLayout text=new LinearLayout(this);text.setOrientation(LinearLayout.VERTICAL);text.setGravity(Gravity.CENTER_VERTICAL);TextView n=tv(name,17,Color.WHITE,true);n.setSingleLine(true);text.addView(n,new LinearLayout.LayoutParams(-1,dp(34)));row.addView(text,new LinearLayout.LayoutParams(0,dp(68),1));
            final String record=i<musicCloudIds.size()?musicCloudIds.get(i):"";
            final boolean current=i==currentSongIndex;
            final KingPartyActionVisit187 visit=captureActionVisit187();
            String detail=current?(sharedMusicPreparing181?"Connecting…":isRoomMusicPlaying181()?"Playing":"Paused"):
                editMode?"Tap to remove":canControlRoomMusic()?"Tap to play":"Room playlist";
            TextView info=tv(detail,12,current?0xffffd276:0xffd3c5e5,false);text.addView(info);
            n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            row.setContentDescription((editMode?"Remove ":current?"Now playing: ":canControlRoomMusic()?"Play ":"Track: ")+name);
            TextView icon=tv(editMode?"−":current?"♫":canControlRoomMusic()?"▶":"",19,0xffffd690,true);
            icon.setGravity(Gravity.CENTER);row.addView(icon,new LinearLayout.LayoutParams(dp(44),dp(44)));
            row.setOnClickListener(v->{
                if(!activeActionVisit187(visit)||dialog==null||!dialog.isShowing())return;
                int index=trackIndex359(record,songUri);
                if(index<0){toast("Playlist changed. Select a song again.");return;}
                if(editMode){
                    if(!requireRoomMusicControl())return;
                    new AlertDialog.Builder(this).setTitle("Remove song?").setMessage(name+(index==currentSongIndex?"\nPlayback will stop.":""))
                        .setNegativeButton("Keep",null).setPositiveButton("Remove",(d,w)->{
                            if(!activeActionVisit187(visit)||!dialog.isShowing()||!requireRoomMusicControl())return;
                            int selected=trackIndex359(record,songUri);
                            if(selected<0){toast("Song no longer available");return;}
                            removeMusicAt(selected);refreshOpenPlaylist();
                        }).show();
                    return;
                }
                if(index!=currentSongIndex||roomMusicPlayer==null){
                    if(!requireRoomMusicControl())return;
                    playSong(index);
                }
                dialog.dismiss();showRoomMusicPlayer();
            });
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(86));rp.setMargins(dp(10),dp(3),dp(10),dp(3));list.addView(row,rp);
        }
        if(cloudRoom&&canControlRoomMusic())for(Map.Entry<String,String> failed:retryMusic236.entrySet()){
            final Uri uri=Uri.parse(failed.getKey());final String name=failed.getValue();
            final String room=roomId,account=user.getUid();final int generation=presenceGeneration967;
            TextView item=pill("Not shared  ·  "+name+"  ·  Retry",0xff57395e,()->{
                if(!isActivePresence967(room,account,generation)||!requireRoomMusicControl())return;
                new AlertDialog.Builder(this).setTitle(name).setItems(new String[]{"Retry upload","Listen here only","Remove"},(d,which)->{
                    if(!isActivePresence967(room,account,generation)||!requireRoomMusicControl())return;
                    if(which==0)uploadRoomPlaylistSong(uri,name);
                    else if(which==1){
                        previewTrack359(uri,name);
                    }else{retryMusic236.remove(uri.toString());refreshOpenPlaylist();}
                }).show();
            });
            list.addView(item,new LinearLayout.LayoutParams(-1,dp(60)));shown++;
        }
        if(shown==0){TextView empty=tv(musicNames.isEmpty()?"No songs added yet":"No matching songs",16,0xddffffff,true);empty.setGravity(Gravity.CENTER);list.addView(empty,new LinearLayout.LayoutParams(-1,dp(150)));}
    }
    private int trackIndex359(String record,String uri){
        int i=record==null||record.isEmpty()?musicUris.indexOf(uri):musicCloudIds.indexOf(record);
        return i>=0&&i<musicUris.size()&&uri.equals(musicUris.get(i))?i:-1;
    }
    private AlertDialog previewSheet359;
    private void previewTrack359(Uri uri,String name){
        if(previewSheet359!=null)previewSheet359.dismiss();
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final MediaPlayer preview=new MediaPlayer();
        final AlertDialog sheet=new AlertDialog.Builder(this).setTitle("Only this phone").setMessage("Loading…")
            .setPositiveButton("Stop",null).create();
        previewSheet359=sheet;
        sheet.setOnDismissListener(d->{
            if(previewSheet359==sheet)previewSheet359=null;
            preview.release();
            if(activeActionVisit187(visit)&&previewSheet359==null&&roomMusicPlayer!=null)
                try{roomMusicPlayer.setVolume(roomMusicVolume,roomMusicVolume);}catch(IllegalStateException ignored){}
        });
        sheet.show();
        preview.setOnPreparedListener(mp->{
            if(!sheet.isShowing()||!activeActionVisit187(visit)){sheet.dismiss();return;}
            try{
                if(roomMusicPlayer!=null)roomMusicPlayer.setVolume(0,0);
                preview.setVolume(roomMusicVolume,roomMusicVolume);preview.start();sheet.setMessage(name);
            }catch(IllegalStateException ex){sheet.dismiss();toast("Preview unavailable");}
        });
        preview.setOnCompletionListener(mp->sheet.dismiss());
        preview.setOnErrorListener((mp,what,extra)->{sheet.dismiss();toast("Choose the audio file again");return true;});
        try{preview.setDataSource(this,uri);preview.prepareAsync();}
        catch(Exception e){sheet.dismiss();toast("Choose the audio file again");}
    }
    private void selectTracks360(AlertDialog sheet,String filter){
        if(!requireRoomMusicControl())return;
        final KingPartyActionVisit187 visit=captureActionVisit187();
        List<String> names=new ArrayList<>(),urls=new ArrayList<>(),keys=new ArrayList<>();
        for(int i=0;i<musicNames.size();i++){
            String track=musicNames.get(i);
            if(!track.toLowerCase(java.util.Locale.ROOT).contains(filter.trim().toLowerCase(java.util.Locale.ROOT)))continue;
            if(cloudRoom&&(i>=musicCloudIds.size()||musicCloudIds.get(i).isEmpty()))continue;
            names.add(track);urls.add(musicUris.get(i));keys.add(cloudRoom?musicCloudIds.get(i):"");
        }
        if(names.isEmpty()){toast("No matching songs");return;}
        boolean[] choose=new boolean[names.size()];java.util.Arrays.fill(choose,true);
        new AlertDialog.Builder(this).setTitle("Remove selected songs?")
            .setMultiChoiceItems(names.toArray(new String[0]),choose,(d,i,b)->choose[i]=b)
            .setNegativeButton("Keep",null).setPositiveButton("Remove",(d,w)->{
                if(!sheet.isShowing()||!activeActionVisit187(visit)||!requireRoomMusicControl())return;
                java.util.TreeSet<Integer> indices=new java.util.TreeSet<>(java.util.Collections.reverseOrder());
                for(int i=0;i<choose.length;i++)if(choose[i]){
                    int idx=trackIndex359(keys.get(i),urls.get(i));
                    if(idx<0){toast("Playlist changed. Select the songs again.");return;}
                    indices.add(idx);
                }
                if(indices.isEmpty()){toast("No songs selected");return;}
                if(!cloudRoom){for(int i:indices)removeMusicAt(i);refreshOpenPlaylist();return;}
                final String playing=sharedMusicUrl;
                boolean removingPlaying=indices.contains(currentSongIndex);
                com.google.firebase.firestore.WriteBatch batch=db.batch();
                for(int i:indices)batch.delete(db.collection("live_rooms").document(roomId).collection("music_playlist").document(musicCloudIds.get(i)));
                batch.commit().addOnSuccessListener(ok->{
                    if(!activeActionVisit187(visit))return;
                    if(removingPlaying&&java.util.Objects.equals(playing,sharedMusicUrl)&&canControlRoomMusic())stopRoomMusic();
                    toast("Songs removed: "+indices.size());
                }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Could not remove songs. Check your connection.");});
            }).show();
    }
    private void removeMusicAt(int index){
        if(index<0||index>=musicUris.size())return;
        if(cloudRoom){
            if(!requireRoomMusicControl())return;
            String cloudId=index<musicCloudIds.size()?musicCloudIds.get(index):"";
            if(cloudId!=null&&!cloudId.isEmpty()&&db!=null&&roomId!=null){
                String removedUrl=musicUris.get(index);
                String room=roomId,uid=user.getUid();int visit=presenceGeneration967;
                db.collection("live_rooms").document(room).collection("music_playlist").document(cloudId).delete()
                    .addOnSuccessListener(v->{
                        if(!isActivePresence967(room,uid,visit))return;
                        if(removedUrl.equals(sharedMusicUrl)&&canControlRoomMusic())stopRoomMusic();
                        toast("Song removed from room playlist");
                    }).addOnFailureListener(e->{
                        if(isActivePresence967(room,uid,visit))toast("Could not remove song: "+msg(e));
                    });
                return;
            }
        }
        boolean playing=index==currentSongIndex;musicUris.remove(index);musicNames.remove(index);if(index<musicRemoteUrls.size())musicRemoteUrls.remove(index);if(index<musicCloudIds.size())musicCloudIds.remove(index);
        if(playing)stopRoomMusic();else if(currentSongIndex>index)currentSongIndex--;
        saveMusicPlaylist();toast("Song removed");
    }
    private void openMusicPicker(){
        if(!requireRoomMusicControl()||(!cloudRoom&&!isOwner()))return;
        if(cloudRoom&&(roomId==null||user==null||!memberSeen)){toast("Wait until room access is verified, then tap Add music");return;}
        musicPickerRoom=roomId;
        musicPickerUid=cloudRoom?user.getUid():null;
        musicPickerVisit=presenceGeneration967;
        Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("audio/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try{startActivityForResult(i,MUSIC_PICK_REQUEST);}catch(android.content.ActivityNotFoundException|SecurityException e){
            try{startActivityForResult(new Intent(Intent.ACTION_GET_CONTENT).setType("audio/*")
                    .addCategory(Intent.CATEGORY_OPENABLE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),MUSIC_PICK_REQUEST);}
            catch(RuntimeException missing){musicPickerRoom=null;musicPickerUid=null;toast("No audio file picker available on this phone.");}
        }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(KingLiveDp331.result(this,requestCode,resultCode,data))return;
        if(requestCode==1244){if(resultCode==RESULT_OK)chooseRoomFrame();return;}
        if(requestCode==ROOM_CHANNEL_REQUEST){
            String account=roomChannelAccount;
            roomChannelAccount=null;
            if(resultCode==RESULT_OK&&data!=null&&account!=null&&memberSeen
                &&isActivePresence967(data.getStringExtra(KingPartyChannelActivity.EXTRA_ROOM),account,roomChannelVisit)){
                String action=data.getStringExtra(KingPartyChannelActivity.EXTRA_ACTION);
                if("channel_tools".equals(action))channelTools();
                else if("channel_zone".equals(action))openChannelZone();
            }
            return;
        }
        if(requestCode==ROOM_PROFILE_GIFT_REQUEST){
            String target=roomProfileTarget;
            roomProfileTarget=null;
            if(resultCode==RESULT_OK&&data!=null&&target!=null&&target.equals(data.getStringExtra("targetUid"))
                &&roomProfileVisit==presenceGeneration967&&cloudRoom&&memberSeen){
                openGiftShop(target);
                if(giftTargetUid.isEmpty())toast("Choose a member who is still in this Party.");
            }
            return;
        }
        try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onActivityResult(this,requestCode,resultCode,data);}catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-result",e);}
        if(requestCode==EDIT_ROOM_COVER_REQUEST){
            String room=editingCoverRoom,uid=editingCoverUid,previous=editingCoverOriginal;
            int visit=editingCoverVisit;
            editingCoverRoom=null;editingCoverUid=null;editingCoverOriginal=null;
            if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null&&room!=null
                &&isActivePresence967(room,uid,visit)&&isOwner())saveLiveRoomCover(data.getData(),room,uid,visit,previous);
            return;
        }
        if(requestCode==ROOM_COVER_PICK_REQUEST){if(resultCode==RESULT_OK&&data!=null&&data.getData()!=null){pendingCreateCoverUri=data.getData();try{getContentResolver().takePersistableUriPermission(pendingCreateCoverUri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}renderCreateRoomPage();}return;}
        if(requestCode!=MUSIC_PICK_REQUEST)return;
        String pickedRoom=musicPickerRoom,pickedUid=musicPickerUid;int pickedVisit=musicPickerVisit;
        musicPickerRoom=null;musicPickerUid=null;
        if(resultCode!=RESULT_OK||data==null)return;
        boolean originalRoom=cloudRoom?isActivePresence967(pickedRoom,pickedUid,pickedVisit):
            pickedUid==null&&pickedRoom!=null&&pickedRoom.equals(roomId)&&pickedVisit==presenceGeneration967;
        if(!originalRoom){toast("Room changed. Open the music picker again.");return;}
        ArrayList<Uri> picked=new ArrayList<>();
        if(data.getClipData()!=null){for(int i=0;i<data.getClipData().getItemCount();i++){Uri u=data.getClipData().getItemAt(i).getUri();if(u!=null)picked.add(u);}}
        if(data.getData()!=null&&!picked.contains(data.getData()))picked.add(data.getData());
        int added=0;
        if(cloudRoom){
            if(!requireRoomMusicControl())return;
            for(Uri uri:picked){try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}uploadRoomPlaylistSong(uri,songName(uri));added++;}
            if(added>0)toast("Uploading "+added+" song"+(added==1?"":"s")+" to the room playlist…");else toast("No new songs added");
        }else{
            for(Uri uri:picked){String us=uri.toString();if(musicUris.contains(us))continue;try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}musicUris.add(us);musicNames.add(songName(uri));musicRemoteUrls.add("");musicCloudIds.add("");added++;}
            if(added>0){saveMusicPlaylist();toast(added+" song"+(added==1?"":"s")+" added and saved");musicPanel();}else toast("No new songs added");
        }
    }
    private String songName(Uri uri){
        String name=null;Cursor c=null;try{c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null);if(c!=null&&c.moveToFirst()){int col=c.getColumnIndex(OpenableColumns.DISPLAY_NAME);if(col>=0)name=c.getString(col);}}catch(Exception ignored){}finally{if(c!=null)c.close();}
        if(name==null||name.trim().isEmpty())name=uri.getLastPathSegment();if(name==null||name.trim().isEmpty())name="Unknown song";return name;
    }
    // Keep failed imports separate from the server playlist. A local track
    // must never publish a private content URI as a shared stream.
    private final Map<String,String> retryMusic236=new java.util.LinkedHashMap<>();
    private void retrySong236(Uri uri,String name,String why){
        retryMusic236.put(uri.toString(),name);refreshOpenPlaylist();toast(why+" · Tap Retry or Listen here");
    }
    private void uploadRoomPlaylistSong(Uri local,String name){
        if(local==null||db==null||user==null||roomId==null){toast("Room playlist upload unavailable");return;}
        if(storage==null||!KingNetwork.online(this)){retrySong236(local,name,"Shared upload unavailable");return;}
        if(!memberSeen||!canControlRoomMusic()||!KingNetwork.online(this)){toast("Join an online room with music permission to upload.");return;}
        if(!"content".equals(local.getScheme())){toast("Choose an audio file from your phone.");return;}
        long bytes=audioSize(local);if(bytes==0){toast("Empty audio file");return;}
        if(bytes>=12L*1024L*1024L){retrySong236(local,name,"Shared songs must be under 12 MB");return;}
        String room=roomId,uid=user.getUid(),addedBy=safeName();int visit=presenceGeneration967;
        final String uploadSession=presenceSession967;
        String path="chat_media/"+uid+"/room_music_"+room+"/playlist_"+java.util.UUID.randomUUID()+"_"+safeStorageName(name);
        StorageReference ref=storage.getReference().child(path);
        retryMusic236.remove(local.toString());pendingMusicUploads++;refreshOpenPlaylist();
        String mime;
        try{mime=getContentResolver().getType(local);}
        catch(RuntimeException error){finishMusicUpload();toast("Could not read the selected audio file.");return;}
        if(mime!=null&&!mime.startsWith("audio/")&&!mime.equals("application/octet-stream")&&!name.toLowerCase(java.util.Locale.ROOT).matches(".*[.](mp3|aac|m4a|wav|ogg|flac|opus)")){finishMusicUpload();toast("Choose a supported audio file.");return;}
        com.google.firebase.storage.StorageMetadata metadata=new com.google.firebase.storage.StorageMetadata.Builder().setContentType(mime!=null&&mime.startsWith("audio/")?mime:"application/octet-stream").build();
        ref.putFile(local,metadata).continueWithTask(task->{if(!task.isSuccessful()){Exception ex=task.getException();if(ex!=null)throw ex;throw new RuntimeException("upload failed");}return ref.getDownloadUrl();})
            .addOnSuccessListener(uri->{
                if(!isActivePresence967(room,uid,visit)||!canControlRoomMusic()){finishMusicUpload();ref.delete();return;}
                Map<String,Object> song=new HashMap<>();
                song.put("name",name);song.put("url",uri.toString());song.put("ownerUid",uid);
                song.put("addedBy",addedBy);song.put("addedAt",FieldValue.serverTimestamp());
                DocumentReference live=db.collection("live_rooms").document(room);
                DocumentReference entry=live.collection("music_playlist").document();
                db.runTransaction(tx->{
                    DocumentSnapshot current=tx.get(live);
                    DocumentSnapshot member=tx.get(live.collection("members").document(uid));
                    if(!KingPartyChat185.serverAllows(current.exists(),Boolean.TRUE.equals(current.getBoolean("closed")),
                        member.exists(),uid,uploadSession,member.getString("uid"),member.getString("sessionId")))
                        throw new IllegalStateException("Room session changed during song upload");
                    tx.set(entry,song);
                    return null;
                })
                    .addOnSuccessListener(done->{finishMusicUpload();if(isActivePresence967(room,uid,visit))toast("Song added to room playlist: "+name);})
                    .addOnFailureListener(error->{finishMusicUpload();ref.delete();
                        if(isActivePresence967(room,uid,visit))retrySong236(local,name,"Playlist save failed: "+msg(error));
                    });
            }).addOnFailureListener(error->{finishMusicUpload();ref.delete();
                if(isActivePresence967(room,uid,visit))retrySong236(local,name,"Music upload failed: "+msg(error));
            });
    }
    private void refreshOpenPlaylist(){if(roomMusicPlaylistSheet!=null&&roomMusicPlaylistSheet.isShowing()&&musicPlaylistRefresh!=null)musicPlaylistRefresh.run();}
    private void finishMusicUpload(){pendingMusicUploads=Math.max(0,pendingMusicUploads-1);refreshOpenPlaylist();}
    private void attachCloudMusicPlaylist(DocumentReference room){
        String roomKey=room.getId(),uid=user.getUid();
        int visit=presenceGeneration967,binding=roomListenerGeneration982;
        musicPlaylistListener=room.collection("music_playlist").orderBy("addedAt",Query.Direction.ASCENDING).limitToLast(100).addSnapshotListener((snap,e)->{
            if(!activeRoomCallback982(roomKey,uid,visit,binding))return;
            if(e!=null||snap==null){toast("Cannot load shared music. Rejoin to retry.");return;}
            musicUris.clear();musicNames.clear();musicRemoteUrls.clear();musicCloudIds.clear();
            for(DocumentSnapshot d:snap.getDocuments()){String url=str(d,"url","");if(url.isEmpty())continue;musicUris.add(url);musicRemoteUrls.add(url);musicNames.add(str(d,"name","Unknown song"));musicCloudIds.add(d.getId());}
            currentSongIndex=sharedMusicUrl.isEmpty()?-1:musicRemoteUrls.indexOf(sharedMusicUrl);updateMusicStatus();refreshOpenPlaylist();
        });
    }

    private void playSong(int index){
        if(index<0||index>=musicUris.size())return;
        if(!requireRoomMusicControl())return;
        if(cloudRoom)shareSongAndPlay(index);
        else playLocalSong(index);
    }
    private void playLocalSong(int index){
        if(index<0||index>=musicUris.size())return;releaseMusicPlayer();applyingSharedMusic=false;
        try{
            Uri uri=Uri.parse(musicUris.get(index));roomMusicPlayer=MediaPlayer.create(this,uri);
            if(roomMusicPlayer==null){toast("Could not open this audio file");return;}
            currentSongIndex=index;currentSong=musicNames.get(index);roomMusicPlayer.setLooping(false);roomMusicPlayer.setVolume(roomMusicVolume,roomMusicVolume);
            roomMusicPlayer.setOnCompletionListener(mp->{if(activeMusicPlayer181(mp)&&canControlRoomMusic())playNextSong();});
            roomMusicPlayer.start();updateMusicStatus();addEvent("music",safeName()+" played 🎵 "+currentSong);
        }catch(Exception e){releaseMusicPlayer();toast("Music failed: "+msg(e));}
    }
    private String safeStorageName(String name){
        String x=name==null?"song":name.replaceAll("[^A-Za-z0-9._-]","_");if(x.length()>80)x=x.substring(x.length()-80);return x.isEmpty()?"song":x;
    }
    private long audioSize(Uri uri){
        Cursor c=null;try{c=getContentResolver().query(uri,new String[]{OpenableColumns.SIZE},null,null,null);if(c!=null&&c.moveToFirst()){int col=c.getColumnIndex(OpenableColumns.SIZE);if(col>=0&&!c.isNull(col))return c.getLong(col);}}catch(Exception ignored){}finally{if(c!=null)c.close();}return -1;
    }
    private void shareSongAndPlay(int index){
        if(index<0||index>=musicUris.size()||!requireRoomMusicControl())return;
        while(musicRemoteUrls.size()<musicUris.size())musicRemoteUrls.add("");
        String known=musicRemoteUrls.get(index);
        if(known!=null&&!known.isEmpty()){
            String name=musicNames.get(index);
            musicController181=user==null?"":user.getUid();
            startSharedStream(known,name,0,true);
            currentSongIndex=musicRemoteUrls.indexOf(known);
            if(roomMusicPlayer!=null)publishMusicSync(known,name,0,true);
            return;
        }
        if(storage==null||user==null||roomId==null){toast("Shared upload unavailable • playing on this phone only");playLocalSong(index);return;}
        playLocalSong(index);
        String source=musicUris.get(index),name=musicNames.get(index);
        String room=roomId,uid=user.getUid();int visit=presenceGeneration967;
        Uri local=Uri.parse(source);long bytes=audioSize(local);if(bytes>=12L*1024L*1024L){toast("Song is over the 12 MB shared-music limit • local playback continues");return;}
        toast("Uploading room music…");
        String path="chat_media/"+uid+"/room_music_"+room+"/"+java.util.UUID.randomUUID()+"_"+safeStorageName(name);
        StorageReference ref=storage.getReference().child(path);
        ref.putFile(local).continueWithTask(task->{if(!task.isSuccessful()){Exception ex=task.getException();if(ex!=null)throw ex;throw new RuntimeException("upload failed");}return ref.getDownloadUrl();})
            .addOnSuccessListener(uri->{
                if(!isActivePresence967(room,uid,visit)||!canControlRoomMusic()
                    ||index>=musicUris.size()||!source.equals(musicUris.get(index))){ref.delete();return;}
                String url=uri.toString();musicRemoteUrls.set(index,url);
                if(currentSongIndex==index){
                    sharedMusicUrl=url;
                    boolean playing=false;
                    try{playing=roomMusicPlayer!=null&&roomMusicPlayer.isPlaying();}catch(IllegalStateException ignored){}
                    publishMusicSync(url,name,safePlayerPosition(),playing);toast("Room music shared");
                }
            }).addOnFailureListener(error->{
                if(isActivePresence967(room,uid,visit))toast("Shared upload failed • local playback continues: "+msg(error));
            });
    }
    private int safePlayerPosition(){try{return roomMusicPlayer==null?0:Math.max(0,roomMusicPlayer.getCurrentPosition());}catch(Exception ignored){return 0;}}
    private void publishMusicSync(String url,String name,long positionMs,boolean playing){
        if(!cloudRoom||!canControlRoomMusic()||db==null||user==null||roomId==null)return;
        Map<String,Object>d=new HashMap<>();d.put("actorUid",user.getUid());d.put("actorName",safeName());d.put("musicUrl",url==null?"":url);d.put("musicName",name==null?"":name);d.put("musicPlaying",playing);d.put("musicPositionMs",Math.max(0,positionMs));d.put("updatedAt",FieldValue.serverTimestamp());
        final String room=roomId,uid=user.getUid(),session=presenceSession967;
        final int visit=presenceGeneration967;
        if(!memberSeen||!KingNetwork.online(this)){toast("Connect to synchronize room music.");return;}
        final DocumentReference live=db.collection("live_rooms").document(room);
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(live),member=tx.get(live.collection("members").document(uid));
            if(!KingPartyChat185.serverAllows(current.exists(),Boolean.TRUE.equals(current.getBoolean("closed")),
                member.exists(),uid,session,member.getString("uid"),member.getString("sessionId")))
                throw new IllegalStateException("Room session changed during music control");
            tx.set(live.collection("music_state").document("current"),d);
            return true;
        }).addOnFailureListener(e->{if(isActivePresence967(room,uid,visit))toast("Music sync failed: "+msg(e));});
    }
    private void attachMusicSync(DocumentReference room){
        final String expectedRoom9996=room.getId();
        final String expectedAccount9996=user==null?null:user.getUid();
        final int generation9996=roomListenerGeneration982,visit209=presenceGeneration967;
        musicStateListener=room.collection("music_state").document("current").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(d,e)->{
            // A late Firebase callback for an old room must not resume its
            // audio in the new room, even if the observer was just removed.
            if(!cloudRoom||roomId==null||!expectedRoom9996.equals(roomId)
                ||generation9996!=roomListenerGeneration982||user==null
                ||expectedAccount9996==null||!expectedAccount9996.equals(user.getUid()))return;
            if(!activeRoomCallback982(expectedRoom9996,expectedAccount9996,visit209,generation9996)
                ||partyMinimized||partyUiDead()||e!=null||d==null)return;
            if(d.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites())return;
            if(!d.exists()){
                if(!d.getMetadata().isFromCache()&&!sharedMusicUrl.isEmpty()){
                    releaseMusicPlayer();sharedMusicUrl="";currentSong="";currentSongIndex=-1;updateMusicStatus();
                }
                return;
            }
            // Ignore our optimistic echo only when the current player already
            // handles it. A restored/minimized visit must load its own song too.
            String actor=d.getString("actorUid");
            if(user.getUid().equals(actor)&&roomMusicPlayer!=null&&d.getMetadata().hasPendingWrites())return;
            musicController181=actor==null?"":actor;
            applyMusicSync(d);
        });
    }
    private void applyMusicSync(DocumentSnapshot d){
        String url=str(d,"musicUrl","");String name=str(d,"musicName","");boolean playing=Boolean.TRUE.equals(d.getBoolean("musicPlaying"));Long posObj=d.getLong("musicPositionMs");long pos=posObj==null?0:Math.max(0,posObj);
        com.google.firebase.Timestamp ts=d.getTimestamp("updatedAt");
        pos=KingPartyMusicSync181.project(pos,playing,ts==null?0:ts.toDate().getTime(),System.currentTimeMillis());
        if(url.isEmpty()){releaseMusicPlayer();sharedMusicUrl="";currentSong="";currentSongIndex=-1;updateMusicStatus();return;}
        if(!url.equals(sharedMusicUrl)||roomMusicPlayer==null){startSharedStream(url,name,pos,playing);return;}
        currentSong=name;musicSync181.update(pos,playing,android.os.SystemClock.elapsedRealtime());
        if(!sharedMusicPreparing181)applyPreparedMusic181(roomMusicPlayer);
        updateMusicStatus();
    }
    private boolean activeMusicPlayer181(MediaPlayer player){
        return player!=null&&player==roomMusicPlayer&&roomId!=null&&!partyMinimized&&!partyUiDead();
    }
    private void applyPreparedMusic181(MediaPlayer player){
        if(!activeMusicPlayer181(player)||sharedMusicPreparing181)return;
        try{
            int target=musicSync181.position(android.os.SystemClock.elapsedRealtime(),player.getDuration());
            if(Math.abs((long)player.getCurrentPosition()-target)>(musicSync181.playing()?650L:60L))player.seekTo(target);
            if(musicSync181.playing()&&!player.isPlaying())player.start();
            else if(!musicSync181.playing()&&player.isPlaying())player.pause();
        }catch(IllegalStateException e){KingStability.nonFatal(this,"party-music-state",e);}
    }
    private void startSharedStream(String url,String name,long positionMs,boolean playing){
        releaseMusicPlayer();sharedMusicUrl=url;currentSong=name;currentSongIndex=musicRemoteUrls.indexOf(url);applyingSharedMusic=true;
        musicSync181.update(positionMs,playing,android.os.SystemClock.elapsedRealtime());sharedMusicPreparing181=true;
        try{
            MediaPlayer p=new MediaPlayer();roomMusicPlayer=p;p.setDataSource(url);p.setVolume(roomMusicVolume,roomMusicVolume);p.setLooping(false);
            p.setOnPreparedListener(mp->{
                if(!activeMusicPlayer181(mp))return;
                sharedMusicPreparing181=false;applyPreparedMusic181(mp);updateMusicStatus();
            });
            p.setOnCompletionListener(mp->{
                if(!activeMusicPlayer181(mp))return;
                boolean advance=canControlRoomMusic()&&user!=null&&user.getUid().equals(musicController181);
                releaseMusicPlayer();currentSong="";sharedMusicUrl="";updateMusicStatus();
                if(advance)playNextSong();
            });
            p.setOnErrorListener((mp,what,extra)->{
                if(activeMusicPlayer181(mp)){releaseMusicPlayer();updateMusicStatus();toast("Shared music could not play. Tap the song to retry.");}
                return true;
            });p.prepareAsync();updateMusicStatus();
        }catch(Exception e){releaseMusicPlayer();updateMusicStatus();toast("Shared music failed: "+msg(e));}
    }
    private boolean isRoomMusicPlaying181(){
        try{return roomMusicPlayer!=null&&!sharedMusicPreparing181&&roomMusicPlayer.isPlaying();}catch(IllegalStateException ignored){return false;}
    }
    private void releaseMusicPlayer(){
        MediaPlayer old=roomMusicPlayer;roomMusicPlayer=null;sharedMusicPreparing181=false;
        // release() is valid even while preparing; stop() is not.
        if(old!=null)try{old.release();}catch(Exception ignored){}
    }
    private void playNextSong(){if(!requireRoomMusicControl())return;if(musicUris.isEmpty()){stopRoomMusic();return;}int n=currentSongIndex<0?0:(currentSongIndex+1)%musicUris.size();playSong(n);}
    private void playPreviousSong(){if(!requireRoomMusicControl())return;if(musicUris.isEmpty()){toast("Playlist is empty");return;}int n=currentSongIndex<0?0:(currentSongIndex-1+musicUris.size())%musicUris.size();playSong(n);}
    private void toggleRoomMusic(){
        if(!requireRoomMusicControl())return;
        if(roomMusicPlayer==null){if(musicUris.isEmpty()){toast("Add music first");return;}playSong(currentSongIndex>=0?currentSongIndex:0);return;}
        if(sharedMusicPreparing181){
            boolean playing=!musicSync181.playing();
            int position=musicSync181.position(android.os.SystemClock.elapsedRealtime(),0);
            musicSync181.update(position,playing,android.os.SystemClock.elapsedRealtime());
            if(cloudRoom)publishMusicSync(sharedMusicUrl,currentSong,position,playing);
            updateMusicStatus();return;
        }
        try{if(roomMusicPlayer.isPlaying()){int p=safePlayerPosition();roomMusicPlayer.pause();if(cloudRoom)publishMusicSync(sharedMusicUrl,currentSong,p,false);}else{int p=safePlayerPosition();roomMusicPlayer.start();if(cloudRoom)publishMusicSync(sharedMusicUrl,currentSong,p,true);}}catch(Exception e){toast("Music control failed");}
        updateMusicStatus();
    }

    private String songTime343(int ms){
        int seconds=Math.max(0,ms/1000);
        return String.format(java.util.Locale.ROOT,"%d:%02d",seconds/60,seconds%60);
    }
    private void showRoomMusicPlayer(){
        if(currentSongIndex<0&&musicUris.isEmpty()&&currentSong.isEmpty()){musicPanel();return;}
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(18),dp(14),dp(18),dp(18));root.setBackgroundColor(0xee202734);
        TextView title=tv(currentSongIndex>=0&&currentSongIndex<musicNames.size()?musicNames.get(currentSongIndex):(currentSong.isEmpty()?"Room Music":currentSong),19,Color.WHITE,true);title.setSingleLine(true);root.addView(title,new LinearLayout.LayoutParams(-1,dp(48)));
        TextView clock=tv("",13,0xffffdc96,true);clock.setGravity(Gravity.CENTER);root.addView(clock);
        SeekBar timeline=new SeekBar(this);timeline.setContentDescription("Song position");
        root.addView(timeline,new LinearLayout.LayoutParams(-1,dp(46)));
        timeline.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            MediaPlayer dragging;
            public void onStartTrackingTouch(SeekBar bar){dragging=roomMusicPlayer;}
            public void onProgressChanged(SeekBar bar,int pos,boolean from){
                if(from)clock.setText(songTime343(pos)+" / "+songTime343(bar.getMax()));
            }
            public void onStopTrackingTouch(SeekBar bar){
                MediaPlayer player=dragging;dragging=null;
                if(!activeMusicPlayer181(player)||sharedMusicPreparing181||!requireRoomMusicControl())return;
                try{
                    int pos=Math.min(bar.getProgress(),Math.max(0,player.getDuration()-1));
                    boolean playing=player.isPlaying();
                    player.seekTo(pos);
                    if(cloudRoom){
                        musicSync181.update(pos,playing,android.os.SystemClock.elapsedRealtime());
                        publishMusicSync(sharedMusicUrl,currentSong,pos,playing);
                    }
                }catch(IllegalStateException ignored){toast("Song changed. Try again.");}
            }
        });
        LinearLayout vol=new LinearLayout(this);vol.setGravity(Gravity.CENTER_VERTICAL);TextView speaker=tv("🔊",24,Color.WHITE,true);vol.addView(speaker,new LinearLayout.LayoutParams(dp(48),dp(48)));SeekBar seek=new SeekBar(this);seek.setMax(100);seek.setProgress(Math.round(roomMusicVolume*100));vol.addView(seek,new LinearLayout.LayoutParams(0,dp(48),1));TextView pct=tv(Math.round(roomMusicVolume*100)+"%",13,Color.WHITE,true);pct.setGravity(Gravity.CENTER);vol.addView(pct,new LinearLayout.LayoutParams(dp(58),dp(48)));root.addView(vol,new LinearLayout.LayoutParams(-1,dp(56)));
        LinearLayout controls=new LinearLayout(this);controls.setGravity(Gravity.CENTER);TextView prev=pill("|◀",0x00302a3a,this::playPreviousSong);controls.addView(prev,new LinearLayout.LayoutParams(0,dp(62),1));TextView play=pill((sharedMusicPreparing181?musicSync181.playing():isRoomMusicPlaying181())?"Ⅱ":"▶",0xfff7f7f7,null);play.setTextColor(0xff202734);play.setTextSize(26);controls.addView(play,new LinearLayout.LayoutParams(dp(74),dp(66)));TextView next=pill("▶|",0x00302a3a,this::playNextSong);controls.addView(next,new LinearLayout.LayoutParams(0,dp(62),1));TextView list=pill("☷",0x00302a3a,this::musicPanel);list.setTextSize(26);controls.addView(list,new LinearLayout.LayoutParams(0,dp(62),1));root.addView(controls,new LinearLayout.LayoutParams(-1,dp(78)));
        AlertDialog dialog=new AlertDialog.Builder(this).setView(root).create();
        TextView stop=pill("Stop music",0xff633149,()->{if(requireRoomMusicControl()){stopRoomMusic();dialog.dismiss();}});
        root.addView(stop,new LinearLayout.LayoutParams(-1,dp(46)));
        play.setOnClickListener(v->toggleRoomMusic());
        list.setOnClickListener(v->{dialog.dismiss();musicPanel();});
        prev.setContentDescription("Previous song");next.setContentDescription("Next song");
        list.setContentDescription("Playlist");seek.setContentDescription("My volume");
        final int playerVisit343=presenceGeneration967;
        Runnable tick=new Runnable(){
            public void run(){
                if(!dialog.isShowing())return;
                if(partyUiDead()||partyMinimized||playerVisit343!=presenceGeneration967){dialog.dismiss();return;}
                boolean control=canControlRoomMusic();
                int visible=control?View.VISIBLE:View.GONE;
                prev.setVisibility(visible);next.setVisibility(visible);play.setVisibility(visible);stop.setVisibility(visible);
                title.setText(currentSong.isEmpty()?"Room Music":currentSong);
                boolean playing=sharedMusicPreparing181?musicSync181.playing():isRoomMusicPlaying181();
                play.setText(playing?"Ⅱ":"▶");play.setContentDescription(playing?"Pause":"Play");
                int duration=0,position=0;
                MediaPlayer mp=roomMusicPlayer;
                if(mp!=null&&!sharedMusicPreparing181)try{
                    duration=Math.max(0,mp.getDuration());position=Math.max(0,mp.getCurrentPosition());
                }catch(IllegalStateException ignored){}
                timeline.setEnabled(control&&duration>0);
                if(!timeline.isPressed()){
                    timeline.setMax(Math.max(1,duration));timeline.setProgress(position);
                    clock.setText(sharedMusicPreparing181?"Connecting…":mp==null?"No playback":songTime343(position)+" / "+songTime343(duration)+(control?"":"   ·   Listening"));
                }
                root.postDelayed(this,450);
            }
        };
        dialog.setOnDismissListener(v->root.removeCallbacks(tick));
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int p,boolean from){roomMusicVolume=p/100f;pct.setText(p+"%");if(roomMusicPlayer!=null)try{roomMusicPlayer.setVolume(roomMusicVolume,roomMusicVolume);}catch(IllegalStateException ignored){}}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){prefs.edit().putInt(musicPrefsKey()+"_volume",b.getProgress()).apply();}});
        dialog.setOnShowListener(v->{android.view.Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,-2);w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawable(bg(0xee202734,22));}});dialog.show();tick.run();
    }
    private void stopRoomMusic(){
        if(cloudRoom&&!canControlRoomMusic()){releaseMusicPlayer();sharedMusicUrl="";currentSongIndex=-1;currentSong="";updateMusicStatus();return;}
        releaseMusicPlayer();currentSongIndex=-1;currentSong="";sharedMusicUrl="";updateMusicStatus();if(cloudRoom&&canControlRoomMusic())publishMusicSync("","",0,false);
    }
    private void updateMusicStatus(){
        refreshOpenPlaylist();
        if(musicStatusLabel==null)return;String state=currentSong.isEmpty()?"":"🎵 "+currentSong+(roomMusicPlayer==null?" • Retry":sharedMusicPreparing181?" • Loading…":isRoomMusicPlaying181()?" • Playing":" • Paused")+(cloudRoom&&!canControlRoomMusic()?" • Room sync":"");
        runOnUiThread(()->{musicStatusLabel.setText(state);musicStatusLabel.setVisibility(state.isEmpty()?View.GONE:View.VISIBLE);});
    }

    private void openVoice(){
        if(!cloudRoom||user==null||db==null||roomId==null){toast("Join a live Firebase Party room first");return;}
        if(mySeat<1){toast("Take a mic seat first");return;}
        if(!micOn)toggleMic();else toast("Mic is already ON in this Party room");
    }
    private void openVideoRoom(){
        if(!cloudRoom||roomId==null||roomId.trim().isEmpty()){toast("Join a live Party room first");return;}
        stopInRoomVoice940(true);
        Intent i=new Intent(this,KingMultiVideoActivity.class);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);i.putExtra("displayName",safeName());startActivity(i);
    }

    private boolean canSendRoomChat(){
        return !cloudRoom||!moderatorsOnlyChat||isModerator();
    }

    private void refreshRoomChatAccess(){
        boolean allowed=canSendRoomChat();
        if(composerBox!=null){
            if(!allowed&&composerBox.hasFocus())hideRoomKeyboard(composerBox);
            composerBox.setEnabled(allowed);
            composerBox.setHint(!allowed?"Host and admins only":pendingReplyText620.isEmpty()?"Send a message...":"Reply to "+pendingReplyName620+" • "+shortChatPreview620(pendingReplyText620));
        }
        refreshChatSend265();
        if(roomQuickChat!=null)roomQuickChat.setVisibility(allowed?View.VISIBLE:View.GONE);
    }

    private void refreshChatSend265(){
        if(roomSendAction==null)return;
        boolean ready=canSendRoomChat()&&!chatSending265&&composerBox!=null
            &&composerBox.getText()!=null&&!composerBox.getText().toString().trim().isEmpty();
        roomSendAction.setEnabled(ready);
        roomSendAction.setAlpha(ready?1f:.4f);
        roomSendAction.setText(chatSending265?"…":"➤");
        roomSendAction.setContentDescription(chatSending265?"Sending message":"Send message");
    }
    private boolean canUseChatVisit185(String room,String uid,int visit){
        return KingPartyChat185.mayPost(isActivePresence967(room,uid,visit),memberSeen,canSendRoomChat())
            &&!partyMinimized&&!partyUiDead();
    }
    private void sendQuickChat185(String phrase,String room,String uid,int visit){
        if(!canUseChatVisit185(room,uid,visit)||composerBox==null)return;
        // A quick reply must never silently erase an unsent draft or its reply context.
        if(composerBox.length()!=0||!pendingReplyText620.isEmpty()){
            toast("Send or clear your current message first.");return;
        }
        composerBox.setText(phrase);sendMessage(composerBox);
    }

    private void sendMessage(EditText box) {
        if(box==null||box!=composerBox||!box.isAttachedToWindow()||partyMinimized||partyUiDead())return;
        if(!cloudRoom||!memberSeen||user==null||db==null||roomId==null||
            roomId.trim().isEmpty()){
            toast("Join a live KING Party before sending messages");return;
        }
        if(!canSendRoomChat()){toast("Only the Host and administrators can send room chat.");return;}
        if(chatSending265)return;
        final String chatRoom9918=roomId, chatUid9918=user.getUid(),chatSession185=presenceSession967;
        final int chatGeneration9918=presenceGeneration967;
        String text=box.getText()==null?"":box.getText().toString().trim();
        if(text.isEmpty())return;
        if(text.length()>500){box.setError("Maximum 500 characters");return;}
        String outgoing=text;
        if(!pendingReplyText620.isEmpty())outgoing="↪ "+pendingReplyName620+": "+shortChatPreview620(pendingReplyText620)+"\n"+text;
        if(outgoing.length()>500){box.setError("Message and reply together must be 500 characters or less");return;}
        final String finalOutgoing=outgoing;
        final boolean keepKeyboard=box.hasFocus();
        // Retain the draft until the exact session receives a server ACK.
        final long sentRevision185=chatDraftRevision185;
        chatSending265=true;box.setError(null);refreshChatSend265();
        if(cloudRoom&&user!=null&&db!=null){
            Map<String,Object>d=new HashMap<>();d.put("senderUid",user.getUid());d.put("senderName",safeName());d.put("text",finalOutgoing);d.put("type","text");d.put("createdAt",FieldValue.serverTimestamp());
            final DocumentReference targetRoom185=db.collection("live_rooms").document(chatRoom9918);
            final DocumentReference targetMember185=targetRoom185.collection("members").document(chatUid9918);
            final DocumentReference targetMessage185=targetRoom185.collection("messages").document();
            // The write is retried by Firestore only against the exact member session.
            // Do not queue an offline write that could arrive after leaving/replacement.
            db.runTransaction(tx->{
                DocumentSnapshot r=tx.get(targetRoom185),m=tx.get(targetMember185);
                if(!KingPartyChat185.serverAllows(r.exists(),Boolean.TRUE.equals(r.getBoolean("closed")),m.exists(),
                    chatUid9918,chatSession185,m.getString("uid"),m.getString("sessionId")))
                    throw new com.google.firebase.firestore.FirebaseFirestoreException("Room session is no longer active",com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION);
                tx.set(targetMessage185,d);return true;
            }).addOnSuccessListener(v->{
                    if(partyUiDead()||!isActivePresence967(chatRoom9918,chatUid9918,chatGeneration9918))return;
                    chatSending265=false;
                    if(box==composerBox&&box.isAttachedToWindow()&&sentRevision185==chatDraftRevision185){
                        box.setText("");clearRoomReply620();
                    }
                    refreshChatSend265();scrollRoomChatToEnd();
                })
                .addOnFailureListener(e->{
                    if(partyUiDead()||!isActivePresence967(chatRoom9918,chatUid9918,chatGeneration9918))return;
                    chatSending265=false;refreshChatSend265();
                    if(box!=composerBox||!box.isAttachedToWindow())return;
                    if(canSendRoomChat())toast("Message not confirmed • tap Send to retry: "+msg(e));
                    else toast("Only the Host and administrators can send room chat.");
                });
        }else{
            chatSending265=false;box.setText("");clearRoomReply620();refreshChatSend265();
            appendLocalChat(displayName,finalOutgoing);
            try{ addChatRow(displayName,finalOutgoing); }catch(Exception e){ android.util.Log.e("KINGPlusParty","Local chat row render failed",e); }
            if(keepKeyboard){box.requestFocus();keepRoomKeyboard881(box);}else hideRoomKeyboard(box);
            if(roomChatScroll!=null)roomChatScroll.post(()->roomChatScroll.fullScroll(View.FOCUS_DOWN));
        }
    }
    private void keepRoomKeyboard881(EditText box){
        if(box==null)return;
        final int visit=presenceGeneration967;
        try{
            box.postDelayed(()->{
                if(visit!=presenceGeneration967||box!=composerBox||!box.isAttachedToWindow()
                    ||partyUiDead()||!partyVisualForeground995||partyMinimized||!canSendRoomChat())return;
                try{
                    box.requestFocus();
                    android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
                    if(imm!=null)imm.showSoftInput(box,android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                    ViewCompat.requestApplyInsets(box);
                }catch(Exception ignored){}
            },80);
        }catch(Exception ignored){}
    }
    private void hideRoomKeyboard(EditText box){
        if(box==null)return;
        try{
            box.clearFocus();
            android.view.inputmethod.InputMethodManager imm=(android.view.inputmethod.InputMethodManager)getSystemService(INPUT_METHOD_SERVICE);
            if(imm!=null)imm.hideSoftInputFromWindow(box.getWindowToken(),0);
        }catch(Exception ignored){}
    }
    private void seedLocalChat(){if(cloudRoom)return;String saved=prefs.getString("chat_"+roomId,"");if(!saved.isEmpty())for(String row:saved.split("\\n")){String[]p=row.split("\\|",2);if(p.length==2)addChatRow(p[0],p[1]);}}
    private void appendLocalChat(String who,String text){String old=prefs.getString("chat_"+roomId,"");prefs.edit().putString("chat_"+roomId,old+who.replace("|","")+"|"+text.replace("\n"," ")+"\n").apply();}
    private int safeRoomMessageTextSize861(String text){
        if(text==null||text.isEmpty())return 14;
        try{
            int count=0;boolean hasSymbol=false;
            for(int i=0;i<text.length()&&count<=6;){
                int cp=text.codePointAt(i);
                if(cp>0x2000)hasSymbol=true;
                i+=Math.max(1,Character.charCount(cp));count++;
            }
            return count<=6&&hasSymbol?34:14;
        }catch(Exception ignored){return 14;}
    }

    private void addChatRow(String who,String text){
        if(chatBox==null)return;
        boolean follow=roomChatScroll!=null && !roomChatScroll.canScrollVertically(1);
        chatBox.addView(buildChatRow(who,text,null));
        if(follow)scrollRoomChatToEnd();
    }

    private final Map<String,String> verifiedFrames241=new HashMap<>();
    private String roomFrame241(String uid){
        if(user==null||uid==null||(!cloudRoom&&!user.getUid().equals(uid)))return "Minimal Frame";
        if(!cloudRoom||user.getUid().equals(uid))return KingCosmetics.frame(this);
        String verified=verifiedFrames241.get(uid);
        if(verified!=null)return verified;
        return "Minimal Frame";
    }
    private void decorate241(FrameLayout box,String frame,boolean host,int size){
        if(KingCosmetics.rewardTier(frame)<=0&&!KingWelcomeGif294.FRAME.equals(frame))return;
        android.graphics.drawable.GradientDrawable ring=KingCosmetics.avatarFrame(this,frame,host);
        if(!(ring instanceof KingRoyalFrame238)&&!(ring instanceof KingWelcomeGif294))return;
        box.setBackground(null);
        box.setClipToOutline(false);
        int inset=dp(Math.round(size*.135f));
        box.setPadding(inset,inset,inset,inset);
        box.setForegroundGravity(Gravity.FILL);
        if(ring instanceof KingWelcomeGif294)box.setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        box.setForeground(ring);
    }
    private final Map<String,String> entries323=new HashMap<>(),bubbles235=new HashMap<>(),micWaves239=new HashMap<>();
    private final Map<String,DocumentSnapshot> grants247=new HashMap<>();
    private final Map<String,ListenerRegistration> styles247=new HashMap<>();
    private String verifiedOwner235;
    private com.google.firebase.firestore.ListenerRegistration ownerWatch235;
    private int roomTier235(String uid,int base){
        return uid!=null&&uid.equals(verifiedOwner235)?30:Math.min(30,base);
    }
    private void watchOwner235(String room,String viewer,int visit,int binding){
        if(ownerWatch235!=null)return;
        ownerWatch235=db.collection("king_vip_number_registry").document("000001")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                if(!activeRoomCallback982(room,viewer,visit,binding))return;
                String next=null;
                if(error==null&&doc!=null&&doc.exists()&&!doc.getMetadata().isFromCache()
                    &&!doc.getMetadata().hasPendingWrites()&&Boolean.TRUE.equals(doc.get("reservedForOwner"))
                    &&"000001".equals(doc.get("number"))&&doc.get("uid") instanceof String)
                    next=doc.getString("uid");
                if(!java.util.Objects.equals(verifiedOwner235,next)){
                    verifiedOwner235=next;if(roomStageArt!=null)roomStageArt.setFrame(viewer.equals(next)?roomFrame:KingRoomFrame.NONE);refreshChatIdentities197();rebuildSeats();
                }
            });
    }
    private static final class ChatRow197 {
        String messageId366;
        String uid; TextView senderName; LinearLayout message235; LinearLayout card228; KingProfileAvatar avatar; TextView role,vip,level,medal,noble;
    }
    private TextView chatBadge197(String label,int fg,int a,int b,int stroke){
        TextView v=tv(label,11,fg,true);v.setPadding(dp(7),0,dp(7),0);v.setGravity(Gravity.CENTER);
        v.setSingleLine(true);v.setBackground(royalNeon9924(a,b,stroke,10));return v;
    }
    private void updateChatIdentity197(ChatRow197 row){
        String uid=row.uid; boolean self=user!=null&&user.getUid().equals(uid);
        row.avatar.setCosmeticFrame(roomFrame241(uid));
        KingShop247.bind(row.avatar,grants247.get(uid));
        // Restore the selected frame if a former paid overlay has just been cleared.
        row.avatar.setCosmeticFrame(roomFrame241(uid));
        if(row.senderName!=null)paintRoomName361(row.senderName,grants247.get(uid));
        String source=chatProfilePhotos199.containsKey(uid)?chatProfilePhotos199.get(uid):memberPhotos540.get(uid);
        if(!cloudRoom&&self&&!cloudProfilePhoto868().isEmpty())source=cloudProfilePhoto868();
        if(source!=null&&!source.isEmpty()&&!source.equals(row.avatar.getTag())){
            row.avatar.setTag(source);applyProfilePhoto868(row.avatar.photo,row.avatar.initial,source);
        }else if((source==null||source.isEmpty())&&row.avatar.getTag()!=null){
            row.avatar.setTag(null);row.avatar.photo.setTag(null);row.avatar.photo.setImageDrawable(null);row.avatar.initial.setVisibility(View.VISIBLE);
        }
        String role=uid!=null&&!uid.isEmpty()&&uid.equals(ownerUid)?"Owner":
            self&&isOwner()?"Owner":(self&&coHost||"cohost".equals(chatRoles197.get(uid)))?"Admin":"";
        row.role.setText(role);row.role.setVisibility(role.isEmpty()?View.GONE:View.VISIBLE);
        row.role.setBackground(royalNeon9924(role.equals("Owner")?0xffdd9b20:0xff159e9a,role.equals("Owner")?0xff93510c:0xff096766,0xfff6dc8c,10));
        Integer lv=memberLevel720.get(uid),vip=chatVerifiedVip199.get(uid);
        if(uid!=null&&uid.equals(verifiedOwner235)){vip=30;lv=60;}else if(vip!=null)vip=Math.min(30,vip);
        if(self&&lv==null&&!cloudRoom){LevelSystem.Snapshot me=LevelSystem.read(this);lv=me.level;}
        int rank228=KingTrim228.rank(lv==null?1:lv,vip==null?0:vip);
        if(row.message235!=null){
            boolean localSender=!cloudRoom&&row.senderName!=null&&android.text.TextUtils.equals(displayName,row.senderName.getText());
            String equippedBubble=(self||localSender)?KingCosmetics.bubble(this):bubbles235.get(uid);
            int color=KingCosmetics.bubbleColor(equippedBubble);
            if(!KingWelcomeGif294.applyChatStyle(row.message235,equippedBubble)){
                row.message235.setBackground(royalNeon9924((color&0xffffff)|0x64000000,0x45140d29,
                    rank228==0?(color&0xffffff)|0xb0000000:KingTrim228.jewel(rank228),13));
                row.message235.setPadding(dp(10),dp(6),dp(10),dp(6));
            }
        }
        row.level.setTextColor(rank228==0?Color.WHITE:KingTrim228.jewel(rank228));
        row.level.setShadowLayer(rank228>0?5f:0f,0,0,KingTrim228.jewel(rank228));
        int bond=cpRanks236.getOrDefault(uid,0);
        row.level.setText(lv==null?"":"Lv."+Math.max(1,lv)+(bond==0?"":" · ♡ CP "+(1+(bond-1)/3)+"."+(1+(bond-1)%3)));row.level.setVisibility(lv==null?View.GONE:View.VISIBLE);
        row.vip.setText(uid!=null&&uid.equals(verifiedOwner235)?"VIP 30 • SVIP 10":vip!=null&&vip>0?"VIP "+vip:"");row.vip.setVisibility(vip!=null&&vip>0?View.VISIBLE:View.GONE);
        Integer noble=chatVerifiedNoble199.get(uid);row.noble.setText(noble!=null&&noble>0?"♛ "+noble:"");row.noble.setContentDescription(noble!=null&&noble>0?"Verified Noble "+noble:"");row.noble.setVisibility(noble!=null&&noble>0?View.VISIBLE:View.GONE);
        KingMedals medal=KingMedals.find(chatMedals197.get(uid));
        row.medal.setText(medal==null?"":medal.icon);row.medal.setContentDescription(medal==null?"":medal.label);row.medal.setVisibility(medal==null?View.GONE:View.VISIBLE);
    }
    private void refreshChatIdentities197(){
        if(chatBox==null)return;
        for(int i=0;i<chatBox.getChildCount();i++){Object tag=chatBox.getChildAt(i).getTag();if(tag instanceof ChatRow197)updateChatIdentity197((ChatRow197)tag);}
    }
    private void requestChatBadges197(String uid){
        if(!cloudRoom||db==null||user==null||!KingDocumentId10036.valid(uid))return;
        final String room=roomId,viewer=user.getUid();final int visit=presenceGeneration967,binding=roomListenerGeneration982;
        watchOwner235(room,viewer,visit,binding);
        if(styles247.size()<60&&!styles247.containsKey(uid)){
            styles247.put(uid,db.collection("king_vip_identity_grants").document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(grant,error)->{
                    if(!activeRoomCallback982(room,viewer,visit,binding)||!styles247.containsKey(uid)
                        ||error!=null||grant==null||grant.getMetadata().hasPendingWrites()||grant.getMetadata().isFromCache())return;
                    grants247.put(uid,grant);refreshChatIdentities197();KingShop247.bind(roomGiftFilterAvatar(uid),grant);
                    if(seatUids.containsValue(uid)||uid.equals(ownerUid))rebuildSeats();
                }));
        }
        if(chatProfileWatches199.size()<60&&!chatProfileWatches199.containsKey(uid))
            chatProfileWatches199.put(uid,db.collection("public_profiles").document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                    if(!activeRoomCallback982(room,viewer,visit,binding)||error!=null||doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
                    if(!chatProfileWatches199.containsKey(uid))return;
                    String frame=KingWear316.selected(doc);
                    String oldFrame=verifiedFrames241.put(uid,frame);
                    if(viewer.equals(uid))KingPublicStyle323.restore(this,doc);
                    String photo=doc.getString("photoUrl");
                    bubbles235.put(uid,KingPublicStyle323.read(doc,KingPublicStyle323.BUBBLE));
                    entries323.put(uid,KingPublicStyle323.read(doc,KingPublicStyle323.ENTRY));
                    String wave=null;micWaves239.remove(uid);
                    KingSeatFrameView meter=seatVoiceMeters.get(uid);if(meter!=null)meter.setWaveStyle(wave);
                    String previousPhoto316=chatProfilePhotos199.put(uid,photo==null?"":photo);refreshChatIdentities197();
                    if(!java.util.Objects.equals(previousPhoto316,photo==null?"":photo)||!frame.equals(oldFrame==null?"Minimal Frame":oldFrame)){
                        if(seatUids.containsValue(uid)||uid.equals(ownerUid))rebuildSeats();
                        rebuildMemberStrip();
                    }
                }));
        if(chatPrestigeWatches199.size()<60&&!chatPrestigeWatches199.containsKey(uid))
            chatPrestigeWatches199.put(uid,db.collection("king_public_prestige").document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                    if(!activeRoomCallback982(room,viewer,visit,binding))return;
                    if(error==null&&(doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites()))return;
                    Integer oldTier228=chatVerifiedVip199.remove(uid);chatVerifiedNoble199.remove(uid);
                    if(error==null&&doc.exists()){
                        Long v=doc.getLong("vipLevel"),n=doc.getLong("nobleLevel"),total=doc.getLong("rechargeTotal");
                        if(v!=null&&n!=null&&total!=null&&KingPrestigeIdentity9988.allowedVerifiedPublic(v.intValue(),n.intValue(),total.longValue())){
                            chatVerifiedVip199.put(uid,v.intValue());chatVerifiedNoble199.put(uid,n.intValue());
                        }
                    }
                    refreshChatIdentities197();
                    if(!java.util.Objects.equals(oldTier228,chatVerifiedVip199.get(uid))&&seatUids.containsValue(uid))rebuildSeats();
                }));
        if(chatMedalWatches198.size()<60&&!chatMedalWatches198.containsKey(uid))
            chatMedalWatches198.put(uid,db.collection("king_worn_medals").document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                    if(!activeRoomCallback982(room,viewer,visit,binding))return;
                    if(error!=null){chatMedals197.remove(uid);refreshChatIdentities197();return;}
                    if(doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
                    String medal=doc.getString("medal");if(medal==null)chatMedals197.remove(uid);else chatMedals197.put(uid,medal);
                    refreshChatIdentities197();
                }));
        if(chatRoleWatches198.size()<60&&!chatRoleWatches198.containsKey(uid))
            chatRoleWatches198.put(uid,db.collection("live_rooms").document(room).collection("roles").document(uid)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                    if(!activeRoomCallback982(room,viewer,visit,binding))return;
                    if(error!=null){chatRoles197.remove(uid);refreshChatIdentities197();return;}
                    if(doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
                    if("cohost".equals(doc.getString("role")))chatRoles197.put(uid,"cohost");else chatRoles197.remove(uid);
                    refreshChatIdentities197();
                }));
    }

    private View buildChatRow(String who,String text,String senderUid){
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.HORIZONTAL);card.setGravity(Gravity.TOP);card.setPadding(dp(3),dp(6),dp(3),dp(6));
        ChatRow197 identity=new ChatRow197();identity.card228=card;identity.uid=senderUid==null?memberUids.get(who):senderUid;card.setTag(identity);
        identity.avatar=new KingProfileAvatar(this,who,18);identity.avatar.setBackground(vipFrame720(0,identity.uid!=null&&identity.uid.equals(ownerUid)));
        LinearLayout.LayoutParams avp=new LinearLayout.LayoutParams(dp(44),dp(44));avp.setMarginEnd(dp(8));card.addView(identity.avatar,avp);
        LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);card.addView(content,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);header.setMinimumHeight(dp(24));content.addView(header,new LinearLayout.LayoutParams(-1,-2));
        identity.role=chatBadge197("",Color.WHITE,0xffd69d26,0xff995c09,0xfffce6a5);header.addView(identity.role,new LinearLayout.LayoutParams(-2,dp(21)));
        TextView n=tv(who==null?"User":who,14,0xffffe6ae,true);
        identity.senderName=n;
        n.setSingleLine(true);n.setEllipsize(android.text.TextUtils.TruncateAt.END);n.setShadowLayer(5,0,1,Color.BLACK);n.setPadding(dp(6),0,0,0);header.addView(n,new LinearLayout.LayoutParams(0,-2,1));
        LinearLayout badges=new LinearLayout(this);badges.setGravity(Gravity.CENTER_VERTICAL);badges.setMinimumHeight(dp(27));content.addView(badges,new LinearLayout.LayoutParams(-1,-2));
        identity.vip=chatBadge197("",0xffffe391,0xff402170,0xff1b1038,0xffdca94c);
        identity.level=chatBadge197("",Color.WHITE,0xff245eba,0xff142e70,0xff75cfff);
        identity.medal=chatBadge197("",Color.WHITE,0xff78422e,0xff332039,0xffffce6c);
        identity.noble=chatBadge197("",0xffffe5a6,0xff6b321e,0xff372045,0xffffcc5f);
        for(TextView badge:new TextView[]{identity.vip,identity.level,identity.noble,identity.medal}){LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(22));bp.setMarginEnd(dp(4));badges.addView(badge,bp);}
        LinearLayout payload=new LinearLayout(this);
        payload.setGravity(Gravity.CENTER);
        identity.message235=payload;
        content.addView(payload,new LinearLayout.LayoutParams(-2,-2));
        updateChatIdentity197(identity);requestChatBadges197(identity.uid);
        text=stickerFallback610(text);int live=LiveEmojiView.parse(text);
        if(live>=0&&approvedSeatReaction(live)){
            LiveEmojiView art=new LiveEmojiView(this,live,4200);art.setContentDescription("Chat reaction "+LiveEmojiView.LABELS[live]);payload.addView(art,new LinearLayout.LayoutParams(dp(76),dp(76)));
        }else if(KingPartyStickerView.matches(text)){payload.addView(new KingPartyStickerView(this,text,false),new LinearLayout.LayoutParams(dp(64),dp(64)));}
        else if(stickerResource550(text)!=0){payload.addView(stickerImage852(stickerResource550(text)),new LinearLayout.LayoutParams(dp(64),dp(64)));}
        else {TextView msg=tv(live>=0?"Reaction · "+LiveEmojiView.LABELS[live]:text,14,Color.WHITE,false);msg.setPadding(0,0,0,0);msg.setGravity(Gravity.CENTER);msg.setShadowLayer(5,0,2,Color.BLACK);payload.addView(msg,new LinearLayout.LayoutParams(-2,-2));}
        if(live>=0 || KingPartyStickerView.matches(text) || stickerResource550(text)!=0){
            View emoji252=content.getChildAt(content.getChildCount()-1);
            emoji252.setOnClickListener(v->showLiveEmojiPanelV530());
        }
        final String actionText620=text,actionRoom185=roomId,actionUid185=user==null?null:user.getUid();final int actionVisit185=presenceGeneration967;
        card.setOnLongClickListener(v->{if(isActivePresence967(actionRoom185,actionUid185,actionVisit185)&&memberSeen)roomChatMessageActions620(who,actionText620,senderUid,identity.messageId366);return true;});
        n.setOnClickListener(v->{if(isActivePresence967(actionRoom185,actionUid185,actionVisit185)&&memberSeen)roomChatMessageActions620(who,actionText620,senderUid,identity.messageId366);});
        identity.avatar.setOnClickListener(v->{if(isActivePresence967(actionRoom185,actionUid185,actionVisit185)&&memberSeen)roomChatMessageActions620(who,actionText620,senderUid,identity.messageId366);});
        card.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));return card;
    }
    private void scrollRoomChatToEnd(){
        ScrollView scroll=roomChatScroll;
        if(scroll!=null)scroll.post(()->{if(scroll==roomChatScroll)scroll.fullScroll(View.FOCUS_DOWN);});
    }
    private final List<DocumentSnapshot> messages252=new ArrayList<>();
    private final List<DocumentSnapshot> arrivals252=new ArrayList<>();
    private void syncRoomChat(List<DocumentSnapshot> documents){
        messages252.clear();messages252.addAll(documents);
        timeline252();
    }
    private void timeline252(){
        if(chatBox==null)return;
        List<DocumentSnapshot> documents=new ArrayList<>(messages252);
        documents.addAll(arrivals252);
        boolean follow=roomChatScroll!=null&&!roomChatScroll.canScrollVertically(1);
        List<DocumentSnapshot> visible=new ArrayList<>();
        Set<String> ids=new HashSet<>();
        for(DocumentSnapshot message:documents){
            if(message.getMetadata().hasPendingWrites()||!currentVisitDocument10026(message))continue;
            if(!blockListReady366||hidden366(message))continue;
            visible.add(message);
            ids.add(message.getReference().getPath());
        }
        visible.sort((a,b)->a.getTimestamp("createdAt").compareTo(b.getTimestamp("createdAt")));
        java.util.Iterator<Map.Entry<String,View>> previous=liveChatRows.entrySet().iterator();
        while(previous.hasNext()){
            Map.Entry<String,View> existing=previous.next();
            if(ids.contains(existing.getKey()))continue;
            chatBox.removeView(existing.getValue());
            previous.remove();
        }
        for(int index=0;index<visible.size();index++){
            DocumentSnapshot message=visible.get(index);
            String rowId252=message.getReference().getPath();
            View row=liveChatRows.get(rowId252);
            if(row==null && "events".equals(message.getReference().getParent().getId())){
                TextView arrival=tv(royalArrival287(str(message,"actorName","Guest")),13,0xffffdc88,true);
                arrival.setPadding(dp(8),dp(5),dp(8),dp(5));
                row=arrival;liveChatRows.put(rowId252,row);
            }
            if(row==null){
                String who=str(message,"senderName","User");
                String text=str(message,"text","");
                if(text.isEmpty()&&"gift".equals(message.getString("type"))){
                    Long quantity=message.getLong("giftQty"),value=message.getLong("giftValue");
                    text=who+" sent "+str(message,"giftIcon","🎁")+" "+str(message,"giftName","Gift")
                        +" to "+str(message,"targetName","User")+" 🎁 x"+(quantity==null?1:quantity)
                        +" • 💎"+(value==null?0:value);
                }
                row=buildChatRow(who,text,message.getString("senderUid"));
                ((ChatRow197)row.getTag()).messageId366=message.getId();
                liveChatRows.put(rowId252,row);
            }
            if(chatBox.indexOfChild(row)==index)continue;
            if(row.getParent()==chatBox)chatBox.removeView(row);
            chatBox.addView(row,index);
        }
        pruneChatWatches199();
        if(follow)scrollRoomChatToEnd();
    }

    private void pruneChatWatches199(){
        if(chatBox==null)return;
        Set<String> active=new java.util.LinkedHashSet<>();
        if(user!=null&&cloudRoom)active.add(user.getUid());
        for(String seated:seatUids.values())if(KingDocumentId10036.valid(seated))active.add(seated);
        if(KingDocumentId10036.valid(ownerUid))active.add(ownerUid);
        int visible241=0;
        for(String member:memberNames){
            String id=memberUids.get(member);
            if(KingDocumentId10036.valid(id))active.add(id);
            if(++visible241>=6)break;
        }
        for(int i=chatBox.getChildCount()-1;i>=0&&active.size()<60;i--){Object tag=chatBox.getChildAt(i).getTag();if(tag instanceof ChatRow197){String uid=((ChatRow197)tag).uid;if(uid!=null&&!uid.isEmpty())active.add(uid);}}
        for(Map<String,ListenerRegistration> map:java.util.Arrays.asList(chatRoleWatches198,chatMedalWatches198,chatProfileWatches199,chatPrestigeWatches199,styles247)){
            java.util.Iterator<Map.Entry<String,ListenerRegistration>> it=map.entrySet().iterator();while(it.hasNext()){Map.Entry<String,ListenerRegistration> watch=it.next();if(!active.contains(watch.getKey())){watch.getValue().remove();it.remove();}}
        }
        grants247.keySet().retainAll(active);chatRoles197.keySet().retainAll(active);chatMedals197.keySet().retainAll(active);entries323.keySet().retainAll(active);bubbles235.keySet().retainAll(active);verifiedFrames241.keySet().retainAll(active);micWaves239.keySet().retainAll(active);chatProfilePhotos199.keySet().retainAll(active);chatVerifiedVip199.keySet().retainAll(active);chatVerifiedNoble199.keySet().retainAll(active);
        for(String uid:active)requestChatBadges197(uid);
    }

    private String chatIdentity750(String who,String senderUid){String uid=senderUid==null?memberUids.get(who):senderUid;int lv=1,vip=0;if(user!=null&&(uid==null?who.equals(safeName()):user.getUid().equals(uid))){LevelSystem.Snapshot me=LevelSystem.read(this);lv=me.level;vip=me.vipLevel;}else if(uid!=null){Integer l=memberLevel720.get(uid),v=memberVip720.get(uid);if(l!=null)lv=l;if(v!=null)vip=v;}return (vip>0?"💎VIP"+vip+"  ":"")+"Lv."+lv+"  "+who;}
    private void roomChatMessageActions620(String who,String text,String senderUid,String messageId){
        final String room185=roomId,actor185=user==null?null:user.getUid();final int visit185=presenceGeneration967;
        String uid=senderUid==null?memberUids.get(who):senderUid;if((uid==null||uid.isEmpty())&&who!=null&&who.equals(ownerName))uid=ownerUid;final String targetUid=uid==null?"":uid;
        List<String> items=new ArrayList<>();items.add("↩ Reply");items.add("@ Mention");if(!targetUid.isEmpty()&&(user==null||!targetUid.equals(user.getUid()))){items.add("💬 Private chat");items.add("🎁 Send gift");items.add("👤 Profile");
            if(cloudRoom&&KingDocumentId10036.valid(senderUid)&&messageId!=null){
                items.add("Report message");items.add("Block member");
            }
        }
        new AlertDialog.Builder(this).setTitle(who).setItems(items.toArray(new String[0]),(d,w)->{if(!isActivePresence967(room185,actor185,visit185)||!memberSeen||partyMinimized)return;String x=items.get(w);if(x.contains("Reply")){if(!canSendRoomChat())return;chatDraftRevision185++;pendingReplyName620=who;pendingReplyText620=text;if(composerBox!=null){composerBox.setHint("Reply to "+who+" • "+shortChatPreview620(text));composerBox.requestFocus();keepRoomKeyboard881(composerBox);}}else if(x.contains("Mention")){if(!canSendRoomChat())return;if(composerBox!=null){String now=composerBox.getText().toString();composerBox.setText(now+(now.isEmpty()?"":" ")+"@"+who+" ");composerBox.setSelection(composerBox.length());composerBox.requestFocus();keepRoomKeyboard881(composerBox);}}else if(x.contains("Private"))openPrivateChat(targetUid,who);else if(x.contains("gift"))giftDialogFor(targetUid,who);else if(x.equals("Report message"))report366(senderUid,messageId);
            else if(x.equals("Block member"))blockPartyAccount(senderUid,who);
            else showRichProfile(targetUid,who,targetUid.equals(ownerUid));}).show();
    }
    private void clearRoomReply620(){chatDraftRevision185++;pendingReplyName620="";pendingReplyText620="";if(composerBox!=null)composerBox.setHint(canSendRoomChat()?"Send a message...":"Host and admins only");}
    private String shortChatPreview620(String s){if(s==null)return "";String x=s.replace('\n',' ').trim();return x.length()>38?x.substring(0,38)+"…":x;}

    private void roomChatHistory620(){
        if(!cloudRoom||db==null){new AlertDialog.Builder(this).setTitle("🗨 Chat history").setMessage("Local room chat is already shown on this device.").setPositiveButton("OK",null).show();return;}
        final String room185=roomId,uid185=user==null?null:user.getUid();final int visit185=presenceGeneration967;
        db.collection("live_rooms").document(room185).collection("messages").orderBy("createdAt",Query.Direction.DESCENDING).limit(80).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{if(!isActivePresence967(room185,uid185,visit185)||!memberSeen||partyMinimized)return;List<String> rows=new ArrayList<>();if(!blockListReady366){toast("Waiting for your block list");return;}for(DocumentSnapshot d:snap.getDocuments()){if(hidden366(d))continue;String t=str(d,"text","");if(!t.isEmpty())rows.add(str(d,"senderName","User")+": "+shortChatPreview620(t));}showRows("🗨 Recent room chat",rows,"No messages yet");}).addOnFailureListener(e->{if(isActivePresence967(room185,uid185,visit185))toast("Chat history unavailable: "+msg(e));});
    }

    private void giftWall620(){
        if(!cloudRoom||db==null){new AlertDialog.Builder(this).setTitle("🎁 Gift Wall").setMessage("Gift Wall becomes live inside a Firebase room.").setPositiveButton("Gift Shop",(d,w)->giftShopPanel()).setNegativeButton("Close",null).show();return;}
        final String room185=roomId,uid185=user==null?null:user.getUid();final int visit185=presenceGeneration967;
        db.collection("live_rooms").document(room185).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(250).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
            if(!isActivePresence967(room185,uid185,visit185)||!memberSeen||partyMinimized)return;
            Map<String,Long> giftValue=new HashMap<>();Map<String,Integer> giftCount=new HashMap<>();long total=0;int events=0;
            for(DocumentSnapshot d:snap.getDocuments())if("gift".equals(d.getString("type"))){String g=str(d,"giftIcon","🎁")+" "+str(d,"giftName","Gift");Long v=d.getLong("giftValue");long value=v==null?0:Math.max(0,v);giftValue.put(g,(giftValue.containsKey(g)?giftValue.get(g):0L)+value);giftCount.put(g,(giftCount.containsKey(g)?giftCount.get(g):0)+1);total+=value;events++;}
            List<Map.Entry<String,Long>> list=new ArrayList<>(giftValue.entrySet());java.util.Collections.sort(list,(a,b)->Long.compare(b.getValue(),a.getValue()));
            LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(10),dp(14),dp(14));root.setBackgroundColor(0xff171320);
            LinearLayout summary=new LinearLayout(this);summary.setGravity(Gravity.CENTER);summary.setBackground(bg(0xff261c36,16));
            TextView totalGifts=tv("🎁 "+events,17,Color.WHITE,true);totalGifts.setGravity(Gravity.CENTER);summary.addView(totalGifts,new LinearLayout.LayoutParams(0,dp(58),1));
            TextView totalValue=tv("💎 "+compactNumber(total),17,0xffffd35a,true);totalValue.setGravity(Gravity.CENTER);summary.addView(totalValue,new LinearLayout.LayoutParams(0,dp(58),1));root.addView(summary,new LinearLayout.LayoutParams(-1,dp(62)));
            ScrollView scroll=new ScrollView(this);LinearLayout grid=new LinearLayout(this);grid.setOrientation(LinearLayout.VERTICAL);grid.setPadding(0,dp(8),0,dp(6));scroll.addView(grid);
            if(list.isEmpty()){TextView empty=tv("No gifts in this room yet",14,MUTED,true);empty.setGravity(Gravity.CENTER);grid.addView(empty,new LinearLayout.LayoutParams(-1,dp(100)));}
            LinearLayout row=null;int col=0,shown=0;
            for(Map.Entry<String,Long> e:list){if(shown++>=12)break;if(row==null||col==3){row=new LinearLayout(this);row.setGravity(Gravity.TOP);grid.addView(row,new LinearLayout.LayoutParams(-1,dp(116)));col=0;}
                String gift=e.getKey();Integer cnt=giftCount.get(gift);LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setPadding(dp(3),dp(4),dp(3),dp(4));card.setBackground(bg(0xff282235,14));
                String icon="🎁",name=gift;int sp=gift.indexOf(' ');if(sp>0){icon=gift.substring(0,sp);name=gift.substring(sp+1);}
                TextView iv=tv(icon,31,Color.WHITE,false);iv.setGravity(Gravity.CENTER);card.addView(iv,new LinearLayout.LayoutParams(-1,dp(43)));
                TextView nm=tv(name,10,Color.WHITE,true);nm.setGravity(Gravity.CENTER);nm.setSingleLine(true);card.addView(nm,new LinearLayout.LayoutParams(-1,dp(22)));
                TextView meta=tv("×"+(cnt==null?0:cnt)+"   💎"+compactNumber(e.getValue()),9,0xffffd35a,true);meta.setGravity(Gravity.CENTER);card.addView(meta,new LinearLayout.LayoutParams(-1,dp(24)));
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(108),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,cp);col++;
            }
            if(row!=null&&col>0&&col<3)for(int i=col;i<3;i++){View spacer=new View(this);LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,dp(108),1);ep.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(spacer,ep);}
            root.addView(scroll,new LinearLayout.LayoutParams(-1,Math.min(dp(420),Math.max(dp(120),((list.size()+2)/3)*dp(116)+dp(14)))));
            new AlertDialog.Builder(this).setTitle("🎁 Gift Wall").setView(root).setPositiveButton("Gift Shop",(d,w)->{if(isActivePresence967(room185,uid185,visit185)&&memberSeen&&!partyMinimized)giftShopPanel();}).setNeutralButton("Ranking",(d,w)->{if(isActivePresence967(room185,uid185,visit185)&&memberSeen&&!partyMinimized)roomRankingDialog();}).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->{if(isActivePresence967(room185,uid185,visit185))toast("Gift Wall unavailable: "+msg(e));});
    }

    private void seedLocalFeed(){if(cloudRoom)return;}
    private void addFeed(String text){if(feedBox==null)return;TextView t=tv("✨  "+text,12,0xffffd46b,true);t.setBackground(bg(0x18000000,9));t.setPadding(dp(8),dp(4),dp(8),dp(4));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(2),0,dp(2));feedBox.addView(t,p);}

    private void giftRecipientDialog(){ giftShopPanel(); }
    private void giftDialog(){ giftShopPanel(); }
    private void giftDialogFor(String targetUid,String targetLabel){
        openGiftShop(targetUid==null?"":targetUid);
    }
    private String giftSelectionText867(){
        int i=giftSelectedIndex;
        long total=(long)giftCosts[i]*giftQuantity;
        String price=i<64?"💎 "+total:giftVipRequired[i]>0?"VIP "+giftVipRequired[i]+" preview":"Free";
        return giftNames[i]+"  ×"+giftQuantity+"  ·  "+price;
    }
    private FrameLayout giftRecipientPhoto;
    private void refreshRecipientPhoto(){
        if(giftRecipientPhoto==null)return;
        String photo=memberPhotos540.get(giftTargetUid);
        String tag=giftTargetUid+"|"+giftTargetName+"|"+photo;
        if(tag.equals(giftRecipientPhoto.getTag()))return;
        giftRecipientPhoto.setTag(tag);
        giftRecipientPhoto.removeAllViews();
        KingProfileAvatar avatar=new KingProfileAvatar(this,giftTargetUid.isEmpty()?"＋":giftTargetName,16);
        giftRecipientPhoto.addView(avatar,new FrameLayout.LayoutParams(-1,-1));
        KingWear316.watch(avatar,giftTargetUid,avatar.photo);
        if(photo!=null&&!photo.isEmpty())applyProfilePhoto868(avatar.photo,avatar.initial,photo);
    }
    private ListenerRegistration cpWatch236,linksWatch236;
    private String partner236;
    private final Map<String,Integer> cpRanks236=new HashMap<>();
    private static boolean couple236(int id){return id>=202&&id<=204;}
    static boolean proposal236(int index){return index==2||index==166||(index>=88&&index<=103);}
    private boolean cpGift236(int index,String recipient){
        return !proposal236(index)||(cloudRoom&&partner236!=null&&partner236.equals(recipient));
    }
    private TextView send231;
    private void refreshGiftSelection867(){
        boolean local232=giftRecipients().isEmpty();
        if(giftRecipientPhoto!=null){
            giftRecipientPhoto.setVisibility(local232?View.GONE:View.VISIBLE);
            if(giftRecipientLabel!=null)giftRecipientLabel.setEnabled(true);
        }
        if(send231!=null){
            send231.setText("Send Gift");
            send231.setContentDescription("Send selected gift");
        }
        refreshRecipientPhoto();
        if(giftSelectionLabel!=null)giftSelectionLabel.setText(local232?giftNames[giftSelectedIndex]+"  ·  Choose a recipient to send":giftSelectionText867());
        if(giftRecipientLabel!=null)giftRecipientLabel.setText(
            local232?"Choose recipient":giftTargetUid.isEmpty()?"Choose":"To "+giftTargetName+"  ▾");
        if(giftQuantityPicker!=null){
            giftQuantityPicker.setVisibility(local232?View.GONE:View.VISIBLE);
            giftQuantityPicker.setText("×"+giftQuantity+"  ▾");
        }
    }

    private Map<String,String> giftRecipients(){
        Map<String,String> recipients=new java.util.LinkedHashMap<>();
        if(!cloudRoom||user==null)return recipients;
        for(String name:memberNames){
            String uid=memberUids.get(name);
            if(uid!=null&&!uid.isEmpty()&&!uid.equals(user.getUid()))recipients.put(uid,name);
        }
        return recipients;
    }

    private void pickGiftRecipient(){
        Map<String,String> recipients=giftRecipients();
        if(recipients.isEmpty()){toast("No other members in this room. Choose a member from Gifts & History.");startActivity(new Intent(this,KingGiftCenterActivity.class));return;}
        List<String> uids=new ArrayList<>(recipients.keySet());
        String[] names=recipients.values().toArray(new String[0]);
        final AlertDialog origin=giftShopDialog;
        final String selectionRoom=roomId,selectionUid=user==null?null:user.getUid();
        final int selectionVisit=presenceGeneration967;
        new AlertDialog.Builder(this).setTitle("Send a gift to")
            .setSingleChoiceItems(names,uids.indexOf(giftTargetUid),(dialog,which)->{
                if(origin==null||origin!=giftShopDialog||!origin.isShowing()
                    ||!isActivePresence967(selectionRoom,selectionUid,selectionVisit)||!memberSeen){dialog.dismiss();return;}
                String selectedUid=uids.get(which);
                String currentName=giftRecipients().get(selectedUid);
                if(currentName==null){dialog.dismiss();toast("Member left the Party. Choose another recipient.");return;}
                giftTargetUid=selectedUid;
                giftTargetName=currentName;
                rebuildGiftGrid();
                dialog.dismiss();
            }).setNegativeButton("Cancel",null).show();
    }

    private void giftShopPanel(){openGiftShop(null);}
    private void openGiftShop(String preferredUid){openGiftShop(preferredUid,-1);}
    private void openGiftShop(String preferredUid,int initialGift){
        if(giftShopDialog!=null&&giftShopDialog.isShowing())giftShopDialog.dismiss();
        Map<String,String> recipients=giftRecipients();
        String defaultUid=ownerUid!=null&&recipients.containsKey(ownerUid)?ownerUid:
            recipients.size()==1?recipients.keySet().iterator().next():"";
        giftTargetUid=preferredUid==null?defaultUid:preferredUid;
        giftTargetName=recipients.get(giftTargetUid);
        if(giftTargetName==null){giftTargetUid="";giftTargetName="";}
        giftQuantity=1;giftCategory="All";giftSelectedIndex=partner236!=null&&partner236.equals(giftTargetUid)?166:164;
        if(initialGift>=0&&initialGift<giftNames.length&&!retiredGift234(initialGift)){
            giftCategory=giftCategories[initialGift];
            giftSelectedIndex=initialGift;
        }
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10),dp(8),dp(10),dp(10));
        root.setBackground(royalNeon9924(0xff102b35,0xff090d1d,0x9985baa9,22));
        LinearLayout top=(LinearLayout)getLayoutInflater().inflate(R.layout.king_party_gift_header_10064,root,false);
        TextView title=top.findViewById(R.id.party_gift_title_10064);title.setText("Gifts");
        giftBalanceLabel=top.findViewById(R.id.party_gift_balance_10064);giftBalanceLabel.setText("💎 checking…");
        TextView more=tv("⋯",24,Color.WHITE,true);more.setGravity(Gravity.CENTER);more.setContentDescription("Gift tools");
        more.setOnClickListener(v->showCompactGiftTools());top.addView(more,new LinearLayout.LayoutParams(dp(48),dp(48)));
        refreshPartyGiftBalance10064();
        LinearLayout recipientBar=new LinearLayout(this);
        recipientBar.setGravity(Gravity.CENTER_VERTICAL);
        giftRecipientPhoto=new FrameLayout(this);
        giftRecipientPhoto.setContentDescription("Choose gift recipient");
        giftRecipientPhoto.setOnClickListener(v->pickGiftRecipient());
        recipientBar.addView(giftRecipientPhoto,new LinearLayout.LayoutParams(dp(36),dp(36)));
        giftRecipientLabel=pill("",0xff392c51,this::pickGiftRecipient);
        giftRecipientLabel.setTextSize(KingNav.ACTION_TEXT_SP);
        giftRecipientLabel.setSingleLine(true);
        giftRecipientLabel.setEllipsize(android.text.TextUtils.TruncateAt.END);
        recipientBar.addView(giftRecipientLabel,new LinearLayout.LayoutParams(0,dp(KingNav.ACTION_HEIGHT_DP),1));
        TextView preview=pill("Preview",0xff392c51,()->previewGift(giftSelectedIndex));
        preview.setTextSize(KingNav.ACTION_TEXT_SP);
        LinearLayout.LayoutParams previewParams=new LinearLayout.LayoutParams(-2,dp(KingNav.ACTION_HEIGHT_DP));
        previewParams.setMarginStart(dp(6));
        recipientBar.addView(preview,previewParams);
        top.removeView(title);
        top.removeView(giftBalanceLabel);
        top.addView(recipientBar,0,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(top);
        giftSelectionLabel=tv("",13,0xffffe38a,true);
        giftSelectionLabel.setMaxLines(2);
        HorizontalScrollView catScroll=new HorizontalScrollView(this);catScroll.setHorizontalScrollBarEnabled(false);giftCategoryBar867=new LinearLayout(this);giftCategoryBar867.setGravity(Gravity.CENTER_VERTICAL);catScroll.addView(giftCategoryBar867);root.addView(catScroll,new LinearLayout.LayoutParams(-1,-2));rebuildGiftCategories867();
        ScrollView giftsScroll=new ScrollView(this);giftGridBox=new LinearLayout(this);giftGridBox.setOrientation(LinearLayout.VERTICAL);giftsScroll.addView(giftGridBox);root.addView(giftsScroll,new LinearLayout.LayoutParams(-1,0,1));rebuildGiftGrid();
        root.addView(giftSelectionLabel,new LinearLayout.LayoutParams(-1,-2));
        LinearLayout qty=new LinearLayout(this);qty.setGravity(Gravity.CENTER);
        qty.addView(giftBalanceLabel,new LinearLayout.LayoutParams(0,dp(44),1));
        giftQuantityPicker=pill("",0xff393947,this::pickGiftQuantity);
        giftQuantityPicker.setTextSize(KingNav.ACTION_TEXT_SP);
        LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(0,dp(48),1);
        qp.setMargins(dp(3),0,dp(3),0);qty.addView(giftQuantityPicker,qp);
        TextView send=pill("Send Gift",0xffffda79,()->KingSafe.run(this,"gift-send",this::sendSelectedGift));
        send231=send;send.setTextColor(Color.BLACK);send.setTextSize(14);send.setPadding(dp(4),0,dp(4),0);send.setSingleLine(true);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(110),dp(48));
        sp.setMarginStart(dp(5));qty.addView(send,sp);root.addView(qty);
        refreshGiftSelection867();

        AlertDialog sheet=new AlertDialog.Builder(this).create();
        giftShopDialog=sheet;
        sheet.setOnDismissListener(d->{
            if(giftShopDialog!=sheet)return;
            giftShopDialog=null;
            giftRecipientPhoto=null;giftRecipientLabel=null;send231=null;
            giftQuantityPicker=null;
            giftSelectionLabel=null;
            giftGridBox=null;
            giftCategoryBar867=null;
            giftBalanceLabel=null;
        });
        sheet.setOnShowListener(v->{
            android.view.Window window=sheet.getWindow();
            if(window==null)return;
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setGravity(Gravity.BOTTOM);
            int height232=dp(getResources().getConfiguration().screenHeightDp);
            window.setLayout(-1,Math.min(dp(530),Math.min(height232-dp(12),Math.max(dp(384),(int)(height232*.66f)))));
            root.setOnApplyWindowInsetsListener((v232,insets232)->{
                int bottom232=insets232.getSystemWindowInsetBottom();
                v232.setPadding(dp(10),dp(8),dp(10),dp(10)+bottom232);
                return insets232;
            });
            sheet.setContentView(root,new android.view.ViewGroup.LayoutParams(-1,-1));
            root.requestApplyInsets();
        });
        sheet.show();
    }

    private void pickGiftQuantity(){
        final int index=giftSelectedIndex;
        final AlertDialog origin=giftShopDialog;
        final String room=roomId,uid=user==null?null:user.getUid();
        final int visit=presenceGeneration967;
        if(origin==null||!origin.isShowing()||index<0||index>=giftNames.length)return;
        List<String> labels=new ArrayList<>();
        List<Integer> quantities=new ArrayList<>();
        for(int quantity:KingGiftCatalog10064.QUANTITIES){
            long total=(long)giftCosts[index]*quantity;
            if(index>=64&&quantity>KingFreeGift973.MAX_QTY)continue;
            if(index<64&&total>KingGiftCatalog10064.MAX_TOTAL)continue;
            quantities.add(quantity);
            labels.add("×"+quantity+(index<64?"  ·  💎 "+total:""));
        }
        new AlertDialog.Builder(this).setTitle("Gift quantity")
            .setSingleChoiceItems(labels.toArray(new String[0]),quantities.indexOf(giftQuantity),(dialog,which)->{
                if(origin!=giftShopDialog||!origin.isShowing()||giftSelectedIndex!=index
                    ||(cloudRoom&&!isActivePresence967(room,uid,visit))||partyUiDead()){
                    dialog.dismiss();return;
                }
                giftQuantity=quantities.get(which);
                refreshGiftSelection867();
                dialog.dismiss();
            }).setNegativeButton("Cancel",null).show();
    }

    private void previewGift(int index){
        if(retiredGift234(index))return;
        if(!cpGift236(index,giftTargetUid)){toast("Proposal gifts unlock with your Girlfriend CP partner");return;}
        FrameLayout stage=new FrameLayout(this);
        stage.setBackground(bg(0xff211633,14));
        stage.setMinimumHeight(dp(270));
        KingRoomGiftFilter filter=KingRoomGiftFilter.forGift(giftNames[index]);
        if(filter!=null){
            stage.addView(new KingRoomGiftFilterView(this,filter),new FrameLayout.LayoutParams(-1,dp(230)));
            TextView scope=tv("30-second effect on the recipient’s mic avatar",12,Color.WHITE,true);
            scope.setGravity(Gravity.CENTER);
            stage.addView(scope,new FrameLayout.LayoutParams(-1,dp(38),Gravity.BOTTOM));
        }
        AlertDialog.Builder builder=new AlertDialog.Builder(this)
            .setTitle("Preview · "+giftNames[index]).setView(stage)
            .setPositiveButton("Close",null);
        if(filter==null)builder.setNegativeButton("Replay",null);
        AlertDialog preview=builder.show();
        if(filter==null){
            final long value=index<64?(long)giftCosts[index]*(index==giftSelectedIndex?giftQuantity:1):0L;
            Runnable play=()->{
                stage.removeAllViews();
                GiftBurstView effect=new GiftBurstView(this,giftNames[index],giftIcons[index],
                    giftNames[index],"Preview",0xffd6a24d,value);
                stage.addView(effect,new FrameLayout.LayoutParams(-1,dp(270)));
                effect.setContentDescription("Gift animation preview: "+giftNames[index]);
                effect.startPreview();
                KingGiftSound993.preview(this,giftNames[index]);
            };
            preview.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener(v->play.run());
            play.run();
        }
    }

    private void sendSelectedGift(){
        if(retiredGift234(giftSelectedIndex))return;
        if(giftShopDialog==null||!giftShopDialog.isShowing()||partyUiDead())return;
        int index=giftSelectedIndex;
        if(index<0||index>=giftNames.length)return;
        if(index>=64&&giftVipRequired[index]>0){toast("This gift is locked • Preview available");return;}
        if(giftRecipients().isEmpty()){pickGiftRecipient();return;}
        if(!cloudRoom){toast("Connect to send a gift");return;}
        if(!giftRecipients().containsKey(giftTargetUid)){pickGiftRecipient();return;}
        if(!cpGift236(giftSelectedIndex,giftTargetUid)){toast("Choose your Girlfriend CP partner");return;}
        if(index<64&&!verifiedMemberSessions.containsKey(giftTargetUid)){
            toast("Recipient membership is being verified. Try again shortly.");return;
        }
        if(!KingNetwork.online(this)){toast("Connect to send a gift.");return;}
        if(index<64){sendPaidPartyGift10064();return;}
        AlertDialog sheet=giftShopDialog;
        sendGiftQuantityVerified9950(giftTargetUid,giftTargetName,giftNames[index],giftIcons[index],0,giftQuantity,0,
            ()->{if(sheet!=null&&sheet==giftShopDialog)sheet.dismiss();});
    }

    private void showCompactGiftTools(){
        new AlertDialog.Builder(this).setTitle("Gift tools")
            .setItems(new String[]{"Gift Wall","Gift Ranking","Backpack","Weekly Gift Card"},(d,w)->{
                if(giftShopDialog!=null)giftShopDialog.dismiss();
                if(w==0)giftWall620();else if(w==1)roomRankingDialog();else if(w==2)backpackGiftDialog700();else weeklyGiftCardDialog();
            }).setNegativeButton("Close",null).show();
    }
    private void rebuildGiftCategories867(){
        if(giftCategoryBar867==null)return;giftCategoryBar867.removeAllViews();String[] cs={"All","Proposal","Fun","Activity","Free","Garden","Celebration","Fantasy","Animals","Classic","Flying","Relationship","Fame","Privilege","Filters","Parcel","Voice","VIP Night"};
        for(String category:cs){
            TextView tab=tv(category,KingNav.ACTION_TEXT_SP,Color.WHITE,true);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(12),0,dp(12),0);
            stylePartyTab(tab,category.equals(giftCategory),true);
            tab.setTextSize(12);tab.setPadding(dp(9),0,dp(9),0);
            tab.setBackground(tab.isSelected()?royalNeon9924(0xff524124,0xff2c241d,0xffffd77c,18):bg(0xff1a3140,18));
            tab.setTextColor(tab.isSelected()?0xffffdc87:0xffdaedf4);
            tab.setContentDescription("Gift tab "+category);
            tab.setOnClickListener(v->{giftCategory=category;rebuildGiftCategories867();rebuildGiftGrid();((ScrollView)giftGridBox.getParent()).scrollTo(0,0);});
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-2,dp(KingNav.ACTION_HEIGHT_DP));
            params.setMargins(dp(2),dp(4),dp(2),dp(4));
            giftCategoryBar867.addView(tab,params);
        }
    }
    // Preserve historical gift indices in receipts and artwork.
    static boolean retiredGift234(int index){return index==162||index==163||index==165;}

    private boolean matchesGiftCategory(int index){
        if(retiredGift234(index))return false;
        if("Activity".equals(giftCategory)&&(index==0||index==42||index==48))return true;
        if("Free".equals(giftCategory))return index>=64&&giftVipRequired[index]==0;
        return ("All".equals(giftCategory)&&!"VIP Night".equals(giftCategories[index]))||giftCategory.equals(giftCategories[index]);
    }

    private void rebuildGiftGrid(){
        if(giftGridBox==null)return;giftGridBox.removeAllViews();
        int first=-1;boolean selectedVisible=false;for(int i=0;i<giftNames.length;i++){if(matchesGiftCategory(i)){if(first<0)first=i;if(i==giftSelectedIndex)selectedVisible=true;}}
        if(first<0){giftGridBox.addView(tv("No gifts in this category yet",13,MUTED,false));return;}if(!selectedVisible){giftSelectedIndex=first;giftQuantity=1;}refreshGiftSelection867();
        LinearLayout row=null;int col=0;

        for(int i=0;i<giftNames.length;i++){
            if(!matchesGiftCategory(i))continue;
            if(row==null||col==4){row=new LinearLayout(this);row.setGravity(Gravity.CENTER);giftGridBox.addView(row,new LinearLayout.LayoutParams(-1,-2));col=0;}
            final int idx=i;final int vipNeed=giftVipRequired[i];
            final boolean cpLocked=!cpGift236(idx,giftTargetUid);
            final boolean unlocked=!cpLocked&&(idx<64||vipNeed==0);
            final boolean selected=idx==giftSelectedIndex;
            LinearLayout card=new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setSelected(selected);
            card.setMinimumHeight(dp(124));
            card.setPadding(dp(2),dp(5),dp(2),dp(5));
            card.setBackground(selected?royalNeon9924(0xff4d3657,0xff2b203e,0xffffce66,12):royalNeon9924(0xff31253f,0xff211b30,0x665e4b78,12));
            FrameLayout artStage994=new FrameLayout(this);
            KingGiftArtView art994=new KingGiftArtView(this,idx,
                giftNames[i],giftIcons[i]);
            artStage994.addView(art994,new FrameLayout.LayoutParams(-1,-1));
            if(!unlocked){
                TextView badge994=tv("🔒",13,0xffffd58b,true);
                badge994.setGravity(Gravity.RIGHT|Gravity.TOP);
                artStage994.addView(badge994,
                    new FrameLayout.LayoutParams(-1,dp(22),Gravity.TOP));
            }
            card.addView(artStage994,new LinearLayout.LayoutParams(-1,dp(58)));
            TextView name=tv(giftNames[i],11,0xfffff5e7,true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setPadding(dp(3),dp(3),dp(3),0);
            name.setMinLines(2);name.setTextSize(10);name.setGravity(Gravity.CENTER);
            card.addView(name,new LinearLayout.LayoutParams(-1,dp(32)));
            TextView cost=tv(cpLocked?"CP only":unlocked?(idx<64?"💎 "+String.format(java.util.Locale.US,"%,d",giftCosts[idx]):idx>=88?("Proposal".equals(giftCategories[idx])?"Propose · Free":"Live · Free"):"Free"):"VIP "+vipNeed,12,
                selected?0xffffce66:0xffead9ee,true);
            cost.setGravity(Gravity.CENTER);
            cost.setPadding(0,dp(2),0,0);
            cost.setMaxLines(1);cost.setEllipsize(android.text.TextUtils.TruncateAt.END);cost.setTextSize(11);cost.setIncludeFontPadding(false);cost.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            card.addView(cost,new LinearLayout.LayoutParams(-1,dp(22)));
            card.setContentDescription(giftNames[i]+" · "+cost.getText());
            card.setOnLongClickListener(v->{previewGift(idx);return true;});
            card.setOnClickListener(v->{
                if(!unlocked){
                    previewGift(idx);
                    return;
                }
                if(idx!=giftSelectedIndex){
                    final LinearLayout grid=giftGridBox;
                    final AlertDialog sheet=giftShopDialog;
                    final ScrollView scroll=grid!=null&&grid.getParent() instanceof ScrollView?(ScrollView)grid.getParent():null;
                    final int oldY=scroll==null?0:scroll.getScrollY();
                    giftSelectedIndex=idx;giftQuantity=1;rebuildGiftGrid();
                    if(scroll!=null)scroll.post(()->{
                        if(grid==giftGridBox&&sheet==giftShopDialog&&sheet!=null&&sheet.isShowing())scroll.scrollTo(0,oldY);
                    });
                }
            });LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(124),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(card,cp);col++;
        }
        // Keep incomplete rows at four equal columns so cards never stretch larger than the others.
        if(row!=null&&col>0&&col<4){
            for(int i=col;i<4;i++){View spacer=new View(this);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,dp(124),1);sp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(spacer,sp);}
        }
    }
    private boolean paidGiftEvent10064(DocumentSnapshot event){
        if(event==null||!event.exists()||!event.getId().startsWith("gift_"))return false;
        Long quantity=event.getLong("giftQty"),value=event.getLong("giftValue");
        if(quantity==null||!KingGiftCatalog10064.validQuantity(quantity)||value==null||value<=0||value>KingGiftCatalog10064.MAX_TOTAL)return false;
        String name=event.getString("giftName");
        for(int i=0;i<KingGiftCatalog10064.NAMES.length;i++)
            if(KingGiftCatalog10064.NAMES[i].equals(name))return value==quantity*KingGiftCatalog10064.COSTS[i];
        return false;
    }
    private void refreshPartyGiftBalance10064(){
        if(giftBalanceLabel==null)return;
        if(db==null||user==null||!cloudRoom){giftBalanceLabel.setText("Preview only");return;}
        final TextView label=giftBalanceLabel;final String uid=user.getUid();
        db.collection("wallets").document(uid).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(d->{
                if(isFinishing()||isDestroyed()||user==null||!uid.equals(user.getUid())||label!=giftBalanceLabel)return;
                Object coins=d.get("coins");label.setText("💎 "+(coins instanceof Long?coins:"—"));
            }).addOnFailureListener(e->{if(label==giftBalanceLabel)label.setText("💎 unavailable");});
    }
    private void sendPaidPartyGift10064(){
        if(!cloudRoom||roomId==null||user==null||!memberSeen){toast("Join a live Party to send Diamond gifts.");return;}
        if(giftSendPending971){toast("Your gift is still being confirmed.");return;}
        final int index=giftSelectedIndex,quantity=giftQuantity;
        if(index<0||index>=64)return;
        final String filterTarget=giftTargetUid;
        final boolean filter=KingRoomGiftFilter.forGift(giftNames[index])!=null;
        if(filter&&roomGiftFilterAvatar(filterTarget)==null){
            toast("Choose a member on a mic seat to send this filter.");
            return;
        }
        long total=(long)giftCosts[index]*quantity;
        if(!KingGiftCatalog10064.validQuantity(quantity)||total<1||total>KingGiftCatalog10064.MAX_TOTAL){toast("Choose a smaller gift quantity.");return;}
        final AlertDialog sheet=giftShopDialog;
        final String sendingRoom=roomId,uid=user.getUid(),targetName10064=giftTargetName;final int visit=presenceGeneration967;
        giftSendPending971=true;
        KingGiftPurchase10064.send(this,sendingRoom,giftTargetUid,giftNames[index],quantity,(int)total,(ok,message)->{
            if(!isActivePresence967(sendingRoom,uid,visit))return;
            giftSendPending971=false;
            if(ok){
                if(sheet!=null&&sheet==giftShopDialog)sheet.dismiss();
                if(!filter)showGiftEffect(safeName(),targetName10064,giftNames[index],giftIcons[index],quantity,total,filterTarget);
            }
            toast(message);refreshPartyGiftBalance10064();
        });
    }
    private void sendGift(String gift,int cost) { sendGiftTo(ownerUid==null?"":ownerUid,ownerName,gift,cost); }
    private void sendGiftTo(String targetUid,String targetName,String gift,int cost) {
        sendGiftQuantity(targetUid,targetName,gift,"🎁",cost,1,cost);
    }
    private boolean giftSendPending971;
    private ListenerRegistration giftReceiptListener9941;
    private boolean giftReceiptInitial9941=false;
    private final java.util.HashSet<String> seenGiftReceipts9941=new java.util.HashSet<>();
    private final java.util.LinkedHashMap<String,PendingGiftReceipt9955> receiptBacklog9955=
        new java.util.LinkedHashMap<>();
    private final android.os.Handler receiptHandler9955=
        new android.os.Handler(android.os.Looper.getMainLooper());
    private static final class PendingGiftReceipt9955 {
        final String key,uid; final DocumentReference room;
        final DocumentSnapshot event; final int generation;
        int failures; boolean inFlight; Runnable retryTask;
        PendingGiftReceipt9955(String k,DocumentReference r,DocumentSnapshot e,
                                String u,int gen){key=k;room=r;event=e;uid=u;generation=gen;}
    }
    private final java.util.HashSet<String> shownGiftIds9942=new java.util.HashSet<>();
    private final java.util.HashSet<String> inFlightGiftIds9944=new java.util.HashSet<>();
    private final KingGiftDeliveryQueue9944<PendingGift9944> pendingGiftEvents9944=
        new KingGiftDeliveryQueue9944<>();
    private static final class PendingGift9944 {
        final DocumentReference room;
        final DocumentSnapshot event;
        final boolean recipient;
        final boolean ownConfirmedFilter;
        PendingGift9944(DocumentReference r,DocumentSnapshot d,boolean target,boolean ownConfirmedFilter){
            room=r;event=d;recipient=target;this.ownConfirmedFilter=ownConfirmedFilter;
        }
    }

    private String shownGiftRoom9942="";


    private int giftFxActive971;
    private long lastLiveEmojiSend971;
    private AlertDialog liveEmojiSheet;
    private AlertDialog channelZoneSheet;
    private AlertDialog memberProfileSheet;

    private long lastFreeGift973;
    private void sendGiftQuantity(String targetUid,String targetName,String gift,
            String icon,int unitCost,int quantity,int totalCost){
        sendGiftQuantityVerified9950(targetUid,targetName,gift,icon,unitCost,quantity,totalCost,null);
    }
    private void sendGiftQuantityVerified9950(String targetUid,String targetName,String gift,
            String icon,int unitCost,int quantity,int totalCost,Runnable onCommitted9950){
        if(!cpGift236(java.util.Arrays.asList(giftNames).indexOf(gift),targetUid)){toast("CP partner required");return;}
        if(retiredGift234(java.util.Arrays.asList(giftNames).indexOf(gift))){toast("Gift unavailable");return;}
        final String sender973=user==null?null:user.getUid();
        final long now973=System.currentTimeMillis();
        if(!cloudRoom){
            if(quantity<1||quantity>KingFreeGift973.MAX_QTY){toast("FREE gift quantity: 1 to 9");return;}
            // This is explicitly an offline preview, never a charged gift.
            showGiftEffect(safeName(),targetName,gift,icon,quantity,0,targetUid);
            toast("FREE Gift preview • no coins or VIP points");
            return;
        }
        if(!KingNetwork.online(this)){toast("Connect to send a gift.");return;}
        if(!KingFreeGift973.allowed(sender973,targetUid,quantity,lastFreeGift973,
                now973,memberSeen&&db!=null&&!isFinishing()&&!isDestroyed())){
            toast("Choose another Party member; max 9 FREE gifts, 1.5 seconds between sends");
            return;
        }
        // Verify the intended recipient exists in this room on SERVER, not in
        // possibly-stale local cached member lists. No fictitious "delivered" gift.
        if(giftSendPending971){toast("Previous gift is still synchronizing");return;}
        giftSendPending971=true;
        final String giftRoom9937=roomId,giftUid9937=sender973;
        final int giftVisit9937=presenceGeneration967;
        db.collection("live_rooms").document(giftRoom9937)
          .collection("members").document(targetUid)
          .get(com.google.firebase.firestore.Source.SERVER)
          .addOnSuccessListener(member->{
            if(!isActivePresence967(giftRoom9937,giftUid9937,giftVisit9937))return;
            if(!memberSeen){giftSendPending971=false;return;}
            if(member==null||!member.exists()
                    ||!targetUid.equals(member.getString("uid"))||member.getString("sessionId")==null||member.getString("sessionId").isEmpty()){
                giftSendPending971=false;
                toast("Gift not sent: recipient must join this live Party first");
                return;
            }
            lastFreeGift973=System.currentTimeMillis();
            addGiftEvent(targetUid,targetName,gift,icon,0,quantity,0,onCommitted9950,member.getString("sessionId"));
          })
          .addOnFailureListener(e->{
            if(isActivePresence967(giftRoom9937,giftUid9937,giftVisit9937)){
                giftSendPending971=false;
                toast("Could not verify gift recipient: "+msg(e));
            }
          });
    }
    private void addGiftEvent(String targetUid,String targetName,String gift,String icon,
                              int unitCost,int quantity,int totalCost,Runnable onCommitted9950,String targetSession205){
        if(!cloudRoom||user==null||db==null||roomId==null||!memberSeen){giftSendPending971=false;return;}
        final String requestedRoom971=roomId,expectedUid971=user.getUid(),senderSession205=presenceSession967;
        final int generation971=presenceGeneration967;
        String actor971=safeName();
        String recipient971=targetName==null||targetName.trim().isEmpty()?"Member":targetName;
        String text971=actor971+" sent FREE "+KingGiftSafety971.giftMessage(gift,icon,quantity)+" to "+recipient971;
        if(text971.length()>300)text971=text971.substring(0,300);
        LevelSystem.Snapshot progress971=LevelSystem.read(this);
        Map<String,Object> event971=new HashMap<>();
        event971.put("actorUid",expectedUid971);
        event971.put("actorName",actor971);
        event971.put("actorLevel",progress971.level);
        event971.put("actorVip",0);
        event971.put("type","gift");
        event971.put("text",text971);
        final String giftDeliveryId9937=java.util.UUID.randomUUID().toString();
        event971.put("giftId",giftDeliveryId9937);
        event971.put("giftName",gift);
        event971.put("giftIcon",icon);
        event971.put("freeGift",true);
        event971.put("giftValue",0);
        event971.put("giftQty",quantity);
        event971.put("giftUnitCost",0);
        event971.put("targetUid",targetUid);
        event971.put("targetName",recipient971);
        event971.put("createdAt",FieldValue.serverTimestamp());
        Map<String,Object> message971=new HashMap<>();
        message971.put("senderUid",expectedUid971);
        message971.put("senderName",actor971);
        message971.put("senderLevel",progress971.level);
        message971.put("senderVip",0);
        message971.put("text",text971);
        message971.put("type","gift");
        message971.put("giftId",giftDeliveryId9937);
        message971.put("giftName",gift);
        message971.put("giftIcon",icon);
        message971.put("giftValue",0);
        message971.put("giftQty",quantity);
        message971.put("targetUid",targetUid);
        message971.put("targetName",recipient971);
        message971.put("createdAt",FieldValue.serverTimestamp());
        DocumentReference room971=db.collection("live_rooms").document(requestedRoom971);
        final DocumentReference senderRef205=room971.collection("members").document(expectedUid971);
        final DocumentReference recipientRef205=room971.collection("members").document(targetUid);
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(room971),sender=tx.get(senderRef205),recipient=tx.get(recipientRef205);
            if(!KingPartyChat185.serverAllows(current.exists(),Boolean.TRUE.equals(current.getBoolean("closed")),sender.exists(),
                    expectedUid971,senderSession205,sender.getString("uid"),sender.getString("sessionId"))
                ||!recipient.exists()||!targetUid.equals(recipient.getString("uid"))||!targetSession205.equals(recipient.getString("sessionId")))
                throw new com.google.firebase.firestore.FirebaseFirestoreException("Gift room membership changed",com.google.firebase.firestore.FirebaseFirestoreException.Code.FAILED_PRECONDITION);
            tx.set(room971.collection("events").document(giftDeliveryId9937),event971);
            tx.set(room971.collection("messages").document(giftDeliveryId9937),message971);
            return true;
        }).addOnSuccessListener(v->{
            // Only the SERVER-accepted atomic event+chat spends free Backpack stock.
            if(onCommitted9950!=null)onCommitted9950.run();
            if(isActivePresence967(requestedRoom971,expectedUid971,generation971)){
                giftSendPending971=false;
                showGiftEffect(actor971,recipient971,gift,icon,quantity,0,targetUid);
                toast("FREE Gift sent to Party • awaiting recipient phone acknowledgement");
            }
        }).addOnFailureListener(e->{
            if(isActivePresence967(requestedRoom971,expectedUid971,generation971)){
                giftSendPending971=false;
                toast("FREE gift was not sent: "+msg(e));
            }
        });
    }
    /** Only the exact receiving member can write this Firestore receipt.
     *  Firestore rules cross-check the immutable matching Gift event.
     */
    // As a user returns from a game, call, or screen lock, reload recent Gift
    // events from SERVER. Old static initial-snapshot dedupe must not eat Gifts.
    private void recoverRecentGifts9942(){
        if(!cloudRoom||roomId==null||user==null||db==null||!memberSeen
           ||!partyVisualForeground995||partyShell940==null)return;
        final String recoveringRoom9942=roomId, recoveringUid9942=user.getUid();
        final int gen9942=presenceGeneration967;
        final DocumentReference room9942=db.collection("live_rooms").document(recoveringRoom9942);
        room9942.collection("events")
          .orderBy("createdAt",Query.Direction.ASCENDING).limitToLast(60)
          .get(com.google.firebase.firestore.Source.SERVER)
          .addOnSuccessListener(events->{
             if(!isActivePresence967(recoveringRoom9942,recoveringUid9942,gen9942)
                 ||!partyVisualForeground995||events==null)return;
             for(DocumentSnapshot event:events.getDocuments()){
                 if("gift".equals(event.getString("type")))
                     displayConfirmedGift9942(room9942,event,true);
                 else playRoomReaction(event,recoveringUid9942);
             }
          }).addOnFailureListener(error->KingStability.nonFatal(this,"gift-reconnect",error));
    }

    private View seatReactionAvatar(String uid){
        if(!cloudRoom){View cell=seatViews560.get(mySeat);return cell==null?null:cell.findViewById(R.id.party_seat_avatar_10064);}
        return roomGiftFilterAvatar(uid);
    }

    private View roomGiftFilterAvatar(String uid){
        if(uid==null||uid.isEmpty())return null;
        for(Map.Entry<Integer,String> seat:seatUids.entrySet()){
            if(!uid.equals(seat.getValue()))continue;
            if(seat.getKey()==KingPartyLiveSeats9970.consoleSeat(maxSeats))return hostConsoleAvatar;
            View cell=seatViews560.get(seat.getKey());
            if(cell!=null)return cell.findViewById(R.id.party_seat_avatar_10064);
        }
        return null;
    }

    private View verifiedRoomGiftFilterAvatar(KingRoomGiftFilter.VisitEffect effect,long elapsed){
        if(!partyVisualForeground995||partyMinimized||!memberSeen||partyUiDead())return null;
        String session=verifiedMemberSessions.get(effect.recipientUid);
        if(!effect.canRender(session,elapsed))return null;
        if(user!=null&&user.getUid().equals(effect.recipientUid)&&!presenceSession967.equals(session))return null;
        return roomGiftFilterAvatar(effect.recipientUid);
    }

    /** Track a short-lived, server-confirmed effect separately from the Gift receipt. */
    private boolean observeRoomGiftFilter(DocumentSnapshot event){
        if(event.getMetadata().isFromCache()||event.getMetadata().hasPendingWrites()
           ||!Boolean.FALSE.equals(event.get("freeGift"))
           ||!(event.get("giftFilterId") instanceof String))return false;
        String eventId=event.getId();
        KingRoomGiftFilter filter=KingRoomGiftFilter.forGift(event.getString("giftName"));
        if(filter==null||!filter.id.equals(event.getString("giftFilterId"))
           ||!eventId.equals(event.getString("giftId"))||!paidGiftEvent10064(event))return false;
        String session=event.getString("giftFilterSessionId");
        String recipient=event.getString("targetUid");
        com.google.firebase.Timestamp created=event.getTimestamp("createdAt");
        if(session==null||session.isEmpty()||recipient==null||recipient.isEmpty()||created==null)return false;
        long createdAt=created.toDate().getTime();
        long remaining=KingRoomGiftFilter.remaining(roomEffectNow(),createdAt,
            event.getLong("giftFilterDurationMs"));
        if(remaining==0L)return false;
        long elapsed=android.os.SystemClock.elapsedRealtime();
        roomGiftFilters.values().removeIf(effect->effect.expiresElapsed<=elapsed);
        KingRoomGiftFilter.VisitEffect effect=new KingRoomGiftFilter.VisitEffect(filter,eventId,
            recipient,session,createdAt,elapsed+remaining);
        if(!effect.isNewerThan(roomGiftFilters.get(recipient)))return true;
        roomGiftFilters.put(recipient,effect);
        if(roomGiftFilterOverlay==null||roomGiftFilterOverlay.getParent()!=liveEmojiStageV530){
            roomGiftFilterOverlay=new KingRoomGiftFilterView(this,roomGiftFilters.values(),
                this::verifiedRoomGiftFilterAvatar);
            liveEmojiStageV530.addView(roomGiftFilterOverlay,new FrameLayout.LayoutParams(-1,-1));
        }
        roomGiftFilterOverlay.invalidate();
        return true;
    }

    // ACK only a real, fresh, server-confirmed event while Party UI is
    // actually foregrounded. Suppress duplicate sounds/effects per event ID.
    private void displayConfirmedGift9942(DocumentReference room,DocumentSnapshot event,boolean replay){
        if(room==null||!room.getId().equals(roomId)||event==null||user==null||!cloudRoom||!memberSeen
           ||!partyVisualForeground995||partyShell940==null||liveEmojiStageV530==null
           ||liveEmojiStageV530.getParent()==null||event.getMetadata().isFromCache()
           ||event.getMetadata().hasPendingWrites()||!"gift".equals(event.getString("type")))return;
        String ownUid9942=user.getUid();
        String sender9942=event.getString("actorUid");
        String recipient9942=event.getString("targetUid");
        boolean isRecipient9942=ownUid9942.equals(recipient9942);
        boolean filterConfirmed=observeRoomGiftFilter(event);
        boolean ownLiveFilter=filterConfirmed&&!replay&&ownUid9942.equals(sender9942);
        if(replay&&!isRecipient9942)return;
        // A freshly restored Activity can receive the same SERVER Gift again.
        // Suppress duplicate receiver sound/effect ONLY after actual playback.
        if(isRecipient9942&&alreadyPlayedRecipientGift9969(
              room.getId(),event.getId(),ownUid9942))return;
        com.google.firebase.Timestamp created9942=event.getTimestamp("createdAt");
        if(created9942==null||
           !KingGiftReplayGuard9942.allow(roomEffectNow(),
               created9942.toDate().getTime(),sender9942,ownUid9942,replay,isRecipient9942,ownLiveFilter))return;
        if(!room.getId().equals(shownGiftRoom9942)){
            shownGiftRoom9942=room.getId();shownGiftIds9942.clear();
        }
        if(!shownGiftIds9942.add(event.getId()))return;
        if(shownGiftIds9942.size()>220){
            shownGiftIds9942.clear();shownGiftIds9942.add(event.getId());
        }
        enqueueConfirmedGift9944(room,event,isRecipient9942,ownLiveFilter);
    }

    /** A server-confirmed Gift waits for a real foreground animation slot. */
    private void enqueueConfirmedGift9944(DocumentReference room,DocumentSnapshot event,boolean recipient,
                                          boolean ownLiveFilter){
        if(room==null||event==null||roomId==null||!room.getId().equals(roomId)){
            if(event!=null)shownGiftIds9942.remove(event.getId());return;
        }
        if(!pendingGiftEvents9944.offer(event.getId(),new PendingGift9944(room,event,recipient,ownLiveFilter))){
            // No fictitious delivery receipt when animation playback is saturated.
            shownGiftIds9942.remove(event.getId());
            return;
        }
        drainPendingGifts9944();
    }

    /** Bounded playback queue, one animation+sound per actual visible Gift. */
    private void drainPendingGifts9944(){
        if(!cloudRoom||!memberSeen||!partyVisualForeground995||partyUiDead()
           ||user==null||roomId==null||liveEmojiStageV530==null
           ||liveEmojiStageV530.getParent()==null)return;
        while(giftFxActive971<3&&!pendingGiftEvents9944.isEmpty()){
            final KingGiftDeliveryQueue9944.Entry<PendingGift9944> entry=pendingGiftEvents9944.poll();
            if(entry==null)break;
            final PendingGift9944 next=entry.payload;
            if(next==null||next.room==null||next.event==null
                ||!roomId.equals(next.room.getId())){
                shownGiftIds9942.remove(entry.id);continue;
            }
            final com.google.firebase.Timestamp created=next.event.getTimestamp("createdAt");
            if(created==null||!KingGiftReplayGuard9942.allow(
                 roomEffectNow(),created.toDate().getTime(),
                 next.event.getString("actorUid"),user.getUid(),false,next.recipient,next.ownConfirmedFilter)){
                shownGiftIds9942.remove(entry.id);continue;
            }
            final String expectedRoom=roomId,expectedUid=user.getUid();
            final int expectedGen=presenceGeneration967;
            final String name=str(next.event,"giftName","Gift");
            Long qty=next.event.getLong("giftQty"),value=next.event.getLong("giftValue");
            inFlightGiftIds9944.add(entry.id);
            boolean actuallyStarted=showGiftEffectConfirmed9944(
                str(next.event,"actorName","User"),str(next.event,"targetName","Member"),
                name,str(next.event,"giftIcon",giftIconFor(name)),
                qty==null?1:qty,value==null?0:value,next.event.getString("targetUid"),"None",()->{
                    inFlightGiftIds9944.remove(entry.id);
                    // Receipt is written AFTER GiftBurstView completes successfully.
                    if(next.recipient&&isActivePresence967(expectedRoom,expectedUid,expectedGen)
                       &&partyVisualForeground995&&!partyUiDead()&&memberSeen)
                        confirmGiftReceived9941(next.room,next.event,expectedUid);
                    else if(!partyVisualForeground995||!memberSeen||partyUiDead())
                        shownGiftIds9942.remove(entry.id);
                    if(isActivePresence967(expectedRoom,expectedUid,expectedGen))
                        drainPendingGifts9944();
                });
            if(!actuallyStarted){
                inFlightGiftIds9944.remove(entry.id);
                shownGiftIds9942.remove(entry.id);
                // Playback stage may not be ready; caller will retry via
                // recoverRecentGifts9942(), without acknowledging an unseen Gift.
                break;
            }
        }
    }

    /** A gift is put in this backlog ONLY after its on-screen burst completes.
     * Failures of the Firestore receipt write must not be lost to gift-ID
     * visual deduplication, nor may retries replay a sound/animation.
     */
    /** Durable local record written ONLY after real recipient burst playback.
     * The Firestore event and current room membership are re-read from SERVER.
     * Local preferences are not trusted payment proof or a wallet balance.
     */
    private static final String GIFT_JOURNAL9962="king_gift_receipt_journal_v9962";
    private static final String GIFT_PENDING9962="pending";
    private final java.util.HashSet<String> restoringGiftIds9962=new java.util.HashSet<>();
    private android.content.SharedPreferences giftPrefs9962(){
        return getSharedPreferences(GIFT_JOURNAL9962,MODE_PRIVATE);
    }
    private org.json.JSONObject giftRecord9962(String room,String id,String uid){
        org.json.JSONObject o=new org.json.JSONObject();
        try{
            o.put("room",room);o.put("gift",id);o.put("uid",uid);
            o.put("at",System.currentTimeMillis());
        }catch(org.json.JSONException ignored){}
        return o;
    }
    private java.util.HashSet<String> storedGiftRecords9962(){
        java.util.Set<String> stored=giftPrefs9962().getStringSet(
            GIFT_PENDING9962,java.util.Collections.<String>emptySet());
        return new java.util.HashSet<>(stored);
    }
    private boolean storeGiftReceipt9962(String room,String gift,String uid){
        if(!KingGiftReceiptDurable9962.valid(room,gift,uid))return false;
        java.util.HashSet<String> all=storedGiftRecords9962();
        for(String entry:all){
            try{
                org.json.JSONObject obj=new org.json.JSONObject(entry);
                if(KingGiftReceiptDurable9962.same(room,gift,uid,
                    obj.optString("room"),obj.optString("gift"),obj.optString("uid")))
                    return true; // same physical on-screen Gift ACK, never duplicate
            }catch(org.json.JSONException ignored){}
        }
        if(!KingGiftReceiptDurable9962.canAdd(all.size()))return false;
        all.add(giftRecord9962(room,gift,uid).toString());
        // Synchronous commit: survive process death immediately after playback.
        return giftPrefs9962().edit().putStringSet(GIFT_PENDING9962,all).commit();
    }
    private void removeGiftReceipt9962(String room,String gift,String uid){
        java.util.HashSet<String> all=storedGiftRecords9962();
        boolean changed=false;
        for(String entry:new java.util.HashSet<>(all)){
            try{
                org.json.JSONObject obj=new org.json.JSONObject(entry);
                if(KingGiftReceiptDurable9962.same(room,gift,uid,
                    obj.optString("room"),obj.optString("gift"),obj.optString("uid"))){
                    all.remove(entry);changed=true;
                }
            }catch(org.json.JSONException ignored){}
        }
        if(changed)giftPrefs9962().edit().putStringSet(GIFT_PENDING9962,all).commit();
    }
    private boolean recoverReceiptContext9962(String id,String uid){
        return cloudRoom&&memberSeen&&partyVisualForeground995&&db!=null&&user!=null
            &&roomId!=null&&roomId.equals(id)&&uid.equals(user.getUid())
            &&!isFinishing()&&!isDestroyed();
    }
    /** After reopen, replay ACK not animation. Always verify original gift and
     * receiver membership online. Failed reads leave the durable record intact.
     */
    private void recoverDurableGiftReceipts9962(){
        if(!cloudRoom||!memberSeen||!partyVisualForeground995||user==null||db==null
             ||roomId==null||roomId.isEmpty())return;
        final String current9962=roomId,uid9962=user.getUid();
        final DocumentReference room9962=db.collection("live_rooms").document(current9962);
        for(String record:storedGiftRecords9962()){
            final org.json.JSONObject obj;
            try{obj=new org.json.JSONObject(record);}
            catch(org.json.JSONException ignored){continue;}
            final String storedRoom=obj.optString("room");
            final String giftId=obj.optString("gift");
            final String recipient=obj.optString("uid");
            if(!KingGiftReceiptDurable9962.valid(storedRoom,giftId,recipient)
                ||!current9962.equals(storedRoom)||!uid9962.equals(recipient))continue;
            final String key=current9962+"/"+giftId;
            if(receiptBacklog9955.containsKey(key)||!restoringGiftIds9962.add(key))continue;
            room9962.collection("members").document(uid9962)
                .get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(member->{
                    if(!recoverReceiptContext9962(current9962,uid9962)
                       ||member==null||!member.exists()
                       ||!uid9962.equals(member.getString("uid"))){
                        restoringGiftIds9962.remove(key);return;
                    }
                    room9962.collection("events").document(giftId)
                      .get(com.google.firebase.firestore.Source.SERVER)
                      .addOnSuccessListener(event->{
                          restoringGiftIds9962.remove(key);
                          if(!recoverReceiptContext9962(current9962,uid9962))return;
                          // A device journal is untrusted. Never acknowledge a
                          // different recipient, nonexistent gift or own gift.
                          if(event==null||!event.exists())return;
                          Long count9968=event.getLong("giftQty");
                          if(!KingGiftReturnGate9968.validServerGift(
                                giftId,event.getString("giftId"),
                                event.getString("type"),
                                (Boolean.TRUE.equals(event.getBoolean("freeGift"))||paidGiftEvent10064(event)),
                                count9968==null?0:count9968.longValue(),
                                event.getString("actorUid"),
                                event.getString("targetUid"),uid9962))return;
                          confirmGiftReceived9941(room9962,event,uid9962);
                      }).addOnFailureListener(e->{
                          restoringGiftIds9962.remove(key);
                          KingStability.nonFatal(this,"gift-journal-event",e);
                      });
                }).addOnFailureListener(e->{
                    restoringGiftIds9962.remove(key);
                    KingStability.nonFatal(this,"gift-journal-member",e);
                });
        }
    }
    /** An on-screen finished Gift stays remembered on this account/room,
     * even after the Party Activity is destroyed. Local records do not
     * authorize any payment or new receipt; SERVER still verifies the gift.
     */
    private static final String GIFT_PLAYED_PREF9969="king_gift_recipient_seen_v9969";
    private static final String GIFT_PLAYED_KEY9969="seen";
    private java.util.HashSet<String> playedGiftRecords9969(){
        return new java.util.HashSet<>(getSharedPreferences(
            GIFT_PLAYED_PREF9969,MODE_PRIVATE).getStringSet(GIFT_PLAYED_KEY9969,
            java.util.Collections.<String>emptySet()));
    }
    private boolean alreadyPlayedRecipientGift9969(String room,String gift,String uid){
        if(!KingGiftPlayedHistory9969.valid(room,gift,uid))return false;
        // Pending durable journal contains only completed receiver playback,
        // not an event merely sent to Firestore.
        for(String entry:storedGiftRecords9962()){
            try{
                org.json.JSONObject d=new org.json.JSONObject(entry);
                if(KingGiftPlayedHistory9969.same(room,gift,uid,
                     d.optString("room"),d.optString("gift"),d.optString("uid")))
                    return true;
            }catch(org.json.JSONException ignored){}
        }
        long now=System.currentTimeMillis();
        for(String entry:playedGiftRecords9969()){
            try{
                org.json.JSONObject d=new org.json.JSONObject(entry);
                if(KingGiftPlayedHistory9969.withinHistory(now,d.optLong("at"))
                  &&KingGiftPlayedHistory9969.same(room,gift,uid,
                     d.optString("room"),d.optString("gift"),d.optString("uid")))
                    return true;
            }catch(org.json.JSONException ignored){}
        }
        return false;
    }
    /** Called ONLY on successful real recipient SERVER receipt. Commit
     * before removing the pending ACK, avoiding a replay on process death.
     */
    private boolean rememberReceivedGift9969(String room,String gift,String uid){
        if(!KingGiftPlayedHistory9969.valid(room,gift,uid))return false;
        long now=System.currentTimeMillis();
        java.util.HashSet<String> seen=playedGiftRecords9969();
        String oldest=null;long oldestTime=Long.MAX_VALUE;
        for(String entry:new java.util.HashSet<>(seen)){
            try{
                org.json.JSONObject d=new org.json.JSONObject(entry);
                long at=d.optLong("at");
                if(!KingGiftPlayedHistory9969.withinHistory(now,at)
                  ||KingGiftPlayedHistory9969.same(room,gift,uid,
                     d.optString("room"),d.optString("gift"),d.optString("uid"))){
                    seen.remove(entry);continue;
                }
                if(at<oldestTime){oldestTime=at;oldest=entry;}
            }catch(org.json.JSONException ignored){seen.remove(entry);}
        }
        if(seen.size()>=KingGiftPlayedHistory9969.MAX_EVENTS&&oldest!=null)
            seen.remove(oldest);
        org.json.JSONObject item=new org.json.JSONObject();
        try{
            item.put("room",room);item.put("gift",gift);item.put("uid",uid);
            item.put("at",now);
        }catch(org.json.JSONException ignored){return false;}
        seen.add(item.toString());
        return getSharedPreferences(GIFT_PLAYED_PREF9969,MODE_PRIVATE).edit()
            .putStringSet(GIFT_PLAYED_KEY9969,seen).commit();
    }
    private void confirmGiftReceived9941(DocumentReference room,DocumentSnapshot event,String uid){
        if(room==null||event==null||!event.exists()||uid==null||uid.isEmpty()||db==null)return;
        String id=event.getId(),sender=event.getString("actorUid");
        if(sender==null||sender.isEmpty()||uid.equals(sender)
            ||!uid.equals(event.getString("targetUid")))return;
        String key9955=room.getId()+"/"+id;
        if(receiptBacklog9955.containsKey(key9955))return;
        // v9.9.62 wrongly returned at the 64-job in-memory limit BEFORE
        // journaling the actual completed GiftBurst. Preserve that display
        // first so reconnect/process-kill can safely finish the ACK later.
        boolean journaled9962=storeGiftReceipt9962(room.getId(),id,uid);
        if(!journaled9962)KingStability.nonFatal(this,"gift-journal-save",
            new IllegalStateException("Playback confirmation not durable"));
        if(!KingGiftBurstBackpressure9963.canSendNow(receiptBacklog9955.size())){
            KingStability.nonFatal(this,"gift-receipt-inmemory-full",
                new IllegalStateException("Gift receipt saved, will drain when in-memory slot opens"));
            return;
        }
        PendingGiftReceipt9955 job9955=new PendingGiftReceipt9955(
            key9955,room,event,uid,presenceGeneration967);
        // Real on-screen GiftBurst was recorded before the capacity gate.
        receiptBacklog9955.put(key9955,job9955);
        attemptDisplayedGiftReceipt9955(job9955);
    }
    private boolean receiptContext9955(PendingGiftReceipt9955 job){
        return job!=null&&receiptBacklog9955.get(job.key)==job
            &&cloudRoom&&memberSeen&&db!=null&&user!=null
            &&roomId!=null&&roomId.equals(job.room.getId())
            &&job.uid.equals(user.getUid())&&job.generation==presenceGeneration967
            &&!isFinishing()&&!isDestroyed();
    }
    private void pauseDisplayedGiftReceipts9955(){
        for(PendingGiftReceipt9955 job:new java.util.ArrayList<>(receiptBacklog9955.values())){
            if(job.retryTask!=null){receiptHandler9955.removeCallbacks(job.retryTask);
                job.retryTask=null;}
        }
    }
    private void clearDisplayedGiftReceipts9955(){
        pauseDisplayedGiftReceipts9955();
        receiptBacklog9955.clear();
        // In-flight async tasks belong to the prior room generation.
        restoringGiftIds9962.clear();
        // Persisted items are deliberately NOT discarded on exit/destroy.
        // They may be retried after same account rejoins that Party.
    }
    private void retryDisplayedGiftReceipts9955(){
        if(!partyVisualForeground995||!memberSeen)return;
        // Recover displayed-but-not-yet-ACKed gifts even after process death.
        // Never replay visuals or grant diamonds from journal entries.
        recoverDurableGiftReceipts9962();
        for(PendingGiftReceipt9955 job:new java.util.ArrayList<>(receiptBacklog9955.values())){
            if(!receiptContext9955(job))continue;
            if(job.failures>=KingGiftReceiptRetry9955.MAX_RETRIES)job.failures=0;
            if(!job.inFlight&&job.retryTask==null)
                attemptDisplayedGiftReceipt9955(job);
        }
    }
    private void finishedDisplayedGiftReceipt9955(PendingGiftReceipt9955 job){
        if(receiptBacklog9955.get(job.key)!=job)return;
        if(job.retryTask!=null)receiptHandler9955.removeCallbacks(job.retryTask);
        receiptBacklog9955.remove(job.key);
        // A completed Gift ACK is the only event that can enter the bounded
        // replay history. If the disk write fails, keep the durable pending
        // journal; an ACK retry will still be possible after process restart.
        if(rememberReceivedGift9969(job.room.getId(),job.event.getId(),job.uid))
            removeGiftReceipt9962(job.room.getId(),job.event.getId(),job.uid);
        else KingStability.nonFatal(this,"gift-visual-history-save",
            new IllegalStateException("Keeping durable Gift ACK pending"));
        // A slot opened: drain genuinely displayed overflow Gift ACKs.
        // Server still verifies membership, gift event and recipient.
        if(partyVisualForeground995&&memberSeen)
            recoverDurableGiftReceipts9962();
    }
    private void retryFailureDisplayedGiftReceipt9955(PendingGiftReceipt9955 job,Exception failure){
        job.inFlight=false;
        if(!receiptContext9955(job))return;
        KingStability.nonFatal(this,"gift-receipt-retry",failure);
        if(!partyVisualForeground995||job.retryTask!=null)return;
        if(!KingGiftReceiptRetry9955.shouldRetry(job.failures,true,true)){
            toast("Gift animation shown • receipt not synced. Reopen Party to retry.");
            return;
        }
        job.failures++;
        final long wait9955=KingGiftReceiptRetry9955.delayMs(job.failures);
        job.retryTask=()->{
            job.retryTask=null;
            if(receiptContext9955(job)&&partyVisualForeground995)
                attemptDisplayedGiftReceipt9955(job);
        };
        receiptHandler9955.postDelayed(job.retryTask,wait9955);
    }
    private void attemptDisplayedGiftReceipt9955(PendingGiftReceipt9955 job){
        if(job.inFlight||!receiptContext9955(job)||!partyVisualForeground995)return;
        job.inFlight=true;
        final String id=job.event.getId(),sender=job.event.getString("actorUid");
        if(sender==null||sender.isEmpty()||!job.uid.equals(job.event.getString("targetUid"))){
            job.inFlight=false;finishedDisplayedGiftReceipt9955(job);return;
        }
        final DocumentReference receipt=job.room.collection("gift_receipts").document(id);
        receipt.get(com.google.firebase.firestore.Source.SERVER)
          .addOnSuccessListener(existing->{
              if(!receiptContext9955(job)){job.inFlight=false;return;}
              if(existing!=null&&existing.exists()){
                  job.inFlight=false;
                  if(id.equals(existing.getString("giftId"))&&
                      job.uid.equals(existing.getString("recipientUid"))&&
                      sender.equals(existing.getString("senderUid")))
                      finishedDisplayedGiftReceipt9955(job);
                  else KingStability.nonFatal(this,"gift-receipt-conflict",
                      new IllegalStateException("Existing receipt mismatched"));
                  return;
              }
              java.util.Map<String,Object> data=new HashMap<>();
              data.put("giftId",id);data.put("senderUid",sender);
              data.put("recipientUid",job.uid);
              data.put("giftName",str(job.event,"giftName","Gift"));
              data.put("createdAt",FieldValue.serverTimestamp());
              receipt.set(data).addOnSuccessListener(v->{
                  job.inFlight=false;
                  finishedDisplayedGiftReceipt9955(job);
              }).addOnFailureListener(e->retryFailureDisplayedGiftReceipt9955(job,e));
          }).addOnFailureListener(e->retryFailureDisplayedGiftReceipt9955(job,e));
    }
    private void awardGiftProgress700(long value){LevelSystem.Snapshot before=LevelSystem.read(this),after=LevelSystem.gift(this,value);if(after.level>before.level)toast("⭐ TEST activity level • Lv."+after.level);/* Local TEST preview only; no cloud profile, XP, VIP, Noble, or reward credit. */}

    private void shareRoom(){
        if(!cloudRoom || roomId==null || roomId.trim().isEmpty()){
            toast("Open a live Party room before sharing.");
            return;
        }
        String link959=KingRoomInvite959.link(roomId);
        if(link959.isEmpty()){toast("Room ID is invalid for sharing");return;}
        String message959="Join my KING Plus Party: "+(roomName==null?"Live Party":roomName)
            +"\nOpen room: "+link959
            +"\nRoom Code: "+shortId()
            +"\nKINGROOM:"+roomId
            +"\n\nInstall/open KING Plus, sign in, and tap the link. If the link is not clickable, Home → Join room and paste this message."
            +"\nPrivate/password rooms still require host approval or their existing access checks.";
        Intent share959=new Intent(Intent.ACTION_SEND);
        share959.setType("text/plain");
        share959.putExtra(Intent.EXTRA_TEXT,message959);
        try{startActivity(Intent.createChooser(share959,"Share Party Room"));}
        catch(Exception e){KingStability.nonFatal(this,"share-party-invite-959",e);toast("No app available to share Party");}
    }

    private void joinRoomByCode964(String code964){
        if(db==null||user==null){toast("Sign in before joining Party");return;}
        if(!KingIdentity964.joinCode(code964)){toast("Enter a valid 6-digit Room Code");return;}
        KingCrashWatch958.mark(this,"party-room-code-lookup-964");
        db.collection("live_rooms").whereEqualTo("joinCode",code964).limit(10).get()
            .addOnSuccessListener(result964->{
                if(isFinishing()||isDestroyed())return;
                java.util.ArrayList<DocumentSnapshot> live964=new java.util.ArrayList<>();
                if(result964!=null)for(DocumentSnapshot d964:result964.getDocuments()){
                    if(d964.exists()&&code964.equals(d964.getString("joinCode"))
                       &&!Boolean.TRUE.equals(d964.getBoolean("closed")))live964.add(d964);
                }
                if(live964.isEmpty()){toast("No active Party matches that code. Ask the host to share the full invite link.");return;}
                if(live964.size()==1){openRoomDoc891(live964.get(0));return;}
                String[] choices964=new String[live964.size()];
                for(int k964=0;k964<live964.size();k964++){
                    DocumentSnapshot d964=live964.get(k964);
                    choices964[k964]=str(d964,"name","Live Party")+" • "+str(d964,"ownerName","Host")
                        +" • "+d964.getId().substring(0,Math.min(8,d964.getId().length()));
                }
                new AlertDialog.Builder(this).setCustomTitle(menuHeader354("Multiple Party rooms use this short code","Choose the host and Party name, or ask for the exact invitation link.")).setItems(choices964,(dialog,index)->openRoomDoc891(live964.get(index)))
                    .setNegativeButton("Cancel",null).show();
            })
            .addOnFailureListener(e->{if(!isFinishing()&&!isDestroyed())toast("Room lookup failed: "+msg(e));});
    }

    private boolean tryJoinRoomInput959(String input959){
        final String candidate964=input959==null?"":input959.trim();
        if(KingIdentity964.joinCode(candidate964)){joinRoomByCode964(candidate964);return true;}
        final String id959=KingRoomInvite959.parse(input959);
        if(id959.isEmpty())return false;
        if(user==null||db==null){toast("Sign in first to join Party rooms");return true;}
        KingCrashWatch958.mark(this,"party-join-invite-959");
        db.collection("live_rooms").document(id959).get()
            .addOnSuccessListener(doc959->{
                if(isFinishing()||isDestroyed())return;
                if(doc959==null||!doc959.exists()||Boolean.TRUE.equals(doc959.getBoolean("closed"))){
                    toast("Party room not found or already closed");return;
                }
                openRoomDoc891(doc959); // existing private/ban/password enforcement
            }).addOnFailureListener(e->{
                if(!isFinishing()&&!isDestroyed())toast("Could not look up Party room: "+msg(e));
            });
        return true;
    }

    private void joinRoomLinkDialog959(){
        EditText box959=new EditText(this);
        box959.setSingleLine(true);
        box959.setHint("6-digit code, full ID, or kingplus://party/...");
        box959.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle("🔗 Join Party by link / ID")
            .setMessage("Enter the 6-digit room code, full Room ID, or shared invitation.")
            .setView(box959)
            .setPositiveButton("Join",(d,w)->{
                if(!tryJoinRoomInput959(box959.getText().toString().trim()))
                    toast("Paste a valid full Room ID or KING Plus invite");
            }).setNegativeButton("Cancel",null).show();
    }
    private void pkBattle(){
        if(db==null||!cloudRoom||!memberSeen||user==null||roomId==null){toast("Room Battle needs a joined live Firebase Party");return;}
        if(!isModerator()){if("battle".equals(activeGameType))new AlertDialog.Builder(this).setTitle("⚔ Room Battle").setMessage(activeGameResult.isEmpty()?activeGamePrompt:activeGameResult).setPositiveButton("OK",null).show();else toast("Host/co-host starts Room Battle");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String host=ownerUid;
        if(host==null||host.isEmpty()){toast("Waiting for host details");return;}
        db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING)
            .limit(100).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(q->{
                if(!activeActionVisit187(visit)||!isModerator()||!host.equals(ownerUid))return;
                long hostScore=0,guestScore=0;
                for(DocumentSnapshot e:q.getDocuments()){
                    if(e.getMetadata().hasPendingWrites()||!"gift".equals(e.get("type")))continue;
                    String sender=str(e,"actorUid","");
                    if(sender.isEmpty())continue;
                    long units=giftUnits358(e.get("giftQty"));
                    if(host.equals(sender))hostScore+=units;else guestScore+=units;
                }
                startChallenge358("battle","Room Battle",battleResult358(hostScore,guestScore),"Refresh",this::pkBattle);
            }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Could not refresh scores. Check your connection.");});
    }
    static long giftUnits358(Object quantity){
        return quantity==null?1L:quantity instanceof Long?Math.max(0L,(Long)quantity):0L;
    }
    static String battleResult358(long host,long room){
        return "Host  "+host+"   ·   Room  "+room+"\n"+(host==room?"Tie":host>room?"Host leads":"Room leads")
            +"\nGifts sent in the last 100 room events";
    }

    private boolean queueEnabled290;
    private int queueVisit290=-1;
    private String queueRoom290="";
    private void toolsPanel(){
        if(partyUiDead())return;
        final String openedRoom290=roomId;
        final int openedVisit290=presenceGeneration967;
        ScrollView sv=new ScrollView(this);sv.setFillViewport(true);sv.setVerticalScrollBarEnabled(false);
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10),dp(8),dp(10),dp(16));root.setBackgroundColor(0xff242530);sv.addView(root);
        final AlertDialog dialog=new AlertDialog.Builder(this).setView(sv).create();
        TextView handle=tv("━━━━",16,0xff777885,false);handle.setGravity(Gravity.CENTER);root.addView(handle,new LinearLayout.LayoutParams(-1,dp(20)));
        handle.setOnClickListener(v->dialog.dismiss());
        LinearLayout bar360=new LinearLayout(this);bar360.setGravity(Gravity.CENTER_VERTICAL);
        TextView heading360=tv("Play Center",19,Color.WHITE,true);
        bar360.addView(heading360,new LinearLayout.LayoutParams(0,-2,1));
        TextView controls360=pill("Room controls",0xff413b52,()->{
            dialog.dismiss();
            if(!partyUiDead()&&java.util.Objects.equals(openedRoom290,roomId)&&openedVisit290==presenceGeneration967)roomMenu();
        });
        controls360.setTextSize(14);controls360.setTextColor(0xffffdf98);controls360.setContentDescription("Room controls");
        bar360.addView(controls360,new LinearLayout.LayoutParams(-2,dp(44)));
        root.addView(bar360,new LinearLayout.LayoutParams(-1,dp(50)));
        addToolGrid290(root,new String[]{"⭐","🎯","💣","📦","🎡","⚔️","📊"},
            new String[]{"Counter","Truth or Dare","Pass the Bomb","Fan Box","Wheel Challenge","Room Battle","Vote"},
            label->runPlayCenter(label),dialog,openedRoom290,openedVisit290,false);
        addToolHeading290(root,"Tools");
        boolean queueKnown=!cloudRoom||(queueVisit290==presenceGeneration967&&java.util.Objects.equals(queueRoom290,roomId));
        String queueBadge=queueKnown?((cloudRoom?queueEnabled290:prefs.getBoolean("queue_"+roomId,false))?"ON":"OFF"):"";
        addToolGrid290(root,new String[]{"▣","▱","✋","▰","♫","◉","▤","♛","⌂"},
            new String[]{"Events","Room seat","Enable queue","Private chat","Music","Atmosphere","Income","Share Family","Theme Room"},
            label->runRoomTool(label),dialog,openedRoom290,openedVisit290,true,queueBadge);
        dialog.setOnShowListener(v->{android.view.Window w=dialog.getWindow();if(w!=null){
            w.setBackgroundDrawable(bg(0xff242530,20));
            w.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.54f));
            w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            w.setGravity(Gravity.BOTTOM);
        }});
        dialog.show();
    }
    private void addToolHeading290(LinearLayout host,String title){
        TextView heading=tv(title,19,Color.WHITE,true);
        heading.setGravity(Gravity.CENTER_VERTICAL);heading.setPadding(dp(6),0,0,0);
        host.addView(heading,new LinearLayout.LayoutParams(-1,dp(40)));
    }
    private void addToolGrid290(LinearLayout host,String[] icons,String[] labels,java.util.function.Consumer<String> action,
        AlertDialog dialog,String room,int visit,boolean mono,String... queueBadge){
        int index=0;
        while(index<labels.length){
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.TOP);
            for(int col=0;col<5;col++){
                if(index>=labels.length){row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(90),1));continue;}
                final String label=labels[index],glyph=icons[index++];
                LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.CENTER_HORIZONTAL);
                tile.setPadding(0,dp(3),0,0);
                FrameLayout circle=new FrameLayout(this);
                circle.setBackground(bg(0xff343540,40));
                View symbol=toolIcon358(label,glyph,mono);
                circle.addView(symbol,new FrameLayout.LayoutParams(-1,-1));
                if("Enable queue".equals(label)&&queueBadge.length>0&&!queueBadge[0].isEmpty()){
                    TextView flag=tv(queueBadge[0],9,0xff242530,true);flag.setPadding(dp(4),0,dp(4),0);flag.setGravity(Gravity.CENTER);
                    flag.setBackground(bg("ON".equals(queueBadge[0])?0xff9be2bd:0xffdddde3,10));
                    FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(-2,dp(16),Gravity.TOP|Gravity.RIGHT);circle.addView(flag,fp);
                }
                tile.addView(circle,new LinearLayout.LayoutParams(dp(48),dp(48)));
                String caption359="Enable queue".equals(label)&&cloudRoom&&!isModerator()?"Mic queue":label;
                TextView caption=tv(caption359,10,0xffe7e5ed,false);caption.setGravity(Gravity.CENTER);caption.setPadding(dp(1),0,dp(1),0);caption.setMaxLines(2);
                tile.addView(caption,new LinearLayout.LayoutParams(-1,dp(32)));
                tile.setContentDescription(caption359);tile.setOnClickListener(v->{
                    dialog.dismiss();
                    if(partyUiDead()||!java.util.Objects.equals(room,roomId)||visit!=presenceGeneration967)return;
                    KingSafe.run(this,"party-plus-290",()->action.accept(label));
                });
                row.addView(tile,new LinearLayout.LayoutParams(0,dp(90),1));
            }
            host.addView(row,new LinearLayout.LayoutParams(-1,dp(94)));
        }
    }

    private View toolIcon358(String label,String glyph,boolean mono){
        String shape;
        switch(label){
            case "Events":shape="M4 5H20V21H4Z M8 3V7 M16 3V7 M4 10H20 M9 15L11 17L15 13";break;
            case "Room seat":shape="M5 11V7Q5 4 8 4H16Q19 4 19 7V11 M3 11H7V15H17V11H21V19H3Z M6 19V21 M18 19V21";break;
            case "Enable queue":shape="M3 6H15 M3 12H12 M3 18H10 M17 13V21 M13 17H21";break;
            case "Private chat":shape="M7 4H17Q21 4 21 8V14Q21 18 17 18H11L5 21V18Q3 17 3 14V8Q3 4 7 4Z M8 9H16 M8 13H13";break;
            case "Music":shape="M9 17V6L20 3V14 M9 9L20 6 M9 17C9 21 3 22 3 19C3 16 9 15 9 17 M20 14C20 18 14 19 14 16C14 13 20 12 20 14";break;
            case "Atmosphere":shape="M10 3L12 10L19 12L12 14L10 21L8 14L2 12L8 10Z M19 2V7 M16.5 4.5H21.5 M18 17V21 M16 19H20";break;
            case "Income":shape="M3 7L17 3V7 M3 7H21V20H3Z M21 11H15Q12 13.5 15 16H21 M16 13.5H17";break;
            case "Share Family":shape="M4 12L16 5 M4 12L16 19 M7 12A3 3 0 1 1 1 12A3 3 0 1 1 7 12 M22 5A3 3 0 1 1 16 5A3 3 0 1 1 22 5 M22 19A3 3 0 1 1 16 19A3 3 0 1 1 22 19";break;
            case "Theme Room":shape="M3 4H21V20H3Z M3 16L9 10L15 16 M13 14L16 11L21 16 M16 8H16.5";break;
            case "Counter":shape="M4 20V13H7V20Z M11 20V8H14V20Z M18 20V4H21V20Z";break;
            case "Vote":shape="M5 3H19V21H5Z M9 10L11 12L16 7 M9 16H15";break;
            case "Truth or Dare":shape="M7 8C7 1 18 2 17 8C17 11 12 11 12 15 M12 19V20";break;
            case "Pass the Bomb":shape="M17 15A7 7 0 1 1 3 15A7 7 0 1 1 17 15 M13 8Q14 3 18 5 M21 2L20 3 M21 8L20 7 M7 14L9 12";break;
            case "Fan Box":shape="M3 8H21V12H3Z M5 12V21H19V12 M12 8V21 M12 8C1 8 5 -2 12 8C19 -2 23 8 12 8";break;
            case "Wheel Challenge":shape="M21 13A9 9 0 1 1 3 13A9 9 0 1 1 21 13 M12 2V22 M3 13H21 M6 7L18 19 M6 19L18 7";break;
            case "Room Battle":shape="M4 3L8 4L20 20 M20 3L16 4L4 20 M3 14L9 20 M15 20L21 14";break;
            default:return tv(glyph,24,Color.WHITE,true);
        }
        android.graphics.Path path=androidx.core.graphics.PathParser.createPathFromPathData(shape);
        android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
        ink.setColor(mono?0xfff2f1ff:0xffffd584);ink.setStyle(android.graphics.Paint.Style.STROKE);
        ink.setStrokeCap(android.graphics.Paint.Cap.ROUND);ink.setStrokeJoin(android.graphics.Paint.Join.ROUND);ink.setStrokeWidth(1.8f);
        return new View(this){
            @Override protected void onDraw(android.graphics.Canvas canvas){
                float size=Math.min(getWidth(),getHeight())*.55f;
                canvas.save();canvas.translate((getWidth()-size)/2,(getHeight()-size)/2);
                canvas.scale(size/24f,size/24f);canvas.drawPath(path,ink);canvas.restore();
            }
        };
    }

    private void runRoomTool(String label){
        if("Events".equals(label))activityCenterPanel("Events");
        else if("Room seat".equals(label))roomSeatPanel();
        else if("Enable queue".equals(label)||"Queue ON".equals(label)||"Queue OFF".equals(label))toggleSeatQueue();
        else if("Private chat".equals(label))privateChatDialog();
        else if("Music".equals(label))musicPanel();
        else if("Atmosphere".equals(label))atmospherePanel();
        else if("Income".equals(label))giftStats358(true);
        else if("Share Family".equals(label))shareFamilyRoom();
        else if("Theme Room".equals(label))themeRoomPanel();
        else if("Party Master".equals(label))partyMasterPanel();
        else if("Party Data".equals(label))partyDataPanel();
        else if("KTV Queue".equals(label))ktvQueuePanel();
        else if("Radio Mic".equals(label))radioMicPanel();
        else if("Lucky Gift".equals(label))luckyGiftPanel();
        else if("Gift Wish".equals(label))giftWishPanel();
        else if("Find User".equals(label))findRoomUserPanel();
        else if("Notice".equals(label))roomNoticePanel();
        else if("Mic ON".equals(label)||"Mic OFF".equals(label))toggleMic();
        else if("Multi Video".equals(label))openVideoRoom();
        else if("Gift Wall".equals(label))giftWall620();
        else if("Gift Rank".equals(label))roomRankingDialog();
        else if("Chat History".equals(label))roomChatHistory620();
        else if("Backpack".equals(label))backpackGiftDialog700();
        else if("Community".equals(label))openCommunityHub700("Search");
        else if("Relationship".equals(label))openCommunityHub700("Relationship");
        else if("Audio PK".equals(label))battle364();
        else if("Loop Mic".equals(label))loopMicPanel700();
        else if("Room Games".equals(label))openRoomGames740();
        else if("Asset Pack".equals(label))startActivity(new Intent(this,AssetPackActivity.class));
        else if("Parity Center".equals(label))openParity870("home");
        else if("KTV Stage".equals(label))ktvQueuePanel();
        else if("PK Arena".equals(label))audioPkPanel700();
        else if("Match".equals(label))openRoomGames740();
        else if("Party Stage".equals(label))roomSeatPanel();
        else if("VIP Rank".equals(label))roomRankingDialog();
        else if("Ecosystem Pro".equals(label))openEcosystem880("home");
        else if("Production Test".equals(label))openProductionTest920();
    }

    private void runPlayCenter(String label){
        if("Chess".equals(label)||"Ludo".equals(label)||"Carrom".equals(label)||"Diamond Hunt".equals(label)){openRoomGames740(label);return;}
        if("Room Battle".equals(label)){battle364();return;}
        if("Vote".equals(label)){votePanel();return;}
        if("Truth or Dare".equals(label)){truthOrDare();return;}
        if("Guess It".equals(label)){guessItPanel();return;}
        if("Counter".equals(label)){counterPanel();return;}
        if("Pass the Bomb".equals(label)){passBombPanel();return;}
        if("Fan Box".equals(label)){fanBoxPanel();return;}
        if("Wheel Challenge".equals(label)||"Party Wheel".equals(label)){wheelPanel(label);return;}
        toast(label);
    }

    private boolean canStartRoomGame(String label){
        if(cloudRoom&&!isModerator()){toast("Host/co-host starts "+label+" for the whole room");return false;}
        return true;
    }

    private void attachGameState(DocumentReference room){
        final String listenerRoom10005=room.getId();
        final String listenerUid10005=user==null?"":user.getUid();
        final int listenerBinding10005=roomListenerGeneration982;
        gameStateListener=room.collection("game_state").document("current").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,e)->{
            if(!cloudRoom||roomId==null||!listenerRoom10005.equals(roomId)
                ||user==null||!listenerUid10005.equals(user.getUid())
                ||listenerBinding10005!=roomListenerGeneration982
                ||isFinishing()||isDestroyed())return;
            if(e!=null||doc==null||doc.getMetadata().hasPendingWrites())return;
            if(!doc.exists()){activeGameRound=0L;activeGameType="";activeGamePrompt="";activeGameResult="";gameSnapshotReady=true;if(refreshWheel362!=null)refreshWheel362.run();return;}
            Long rawRound=doc.getLong("roundId");long round=rawRound==null?0L:rawRound;
            String type=str(doc,"type","game"),prompt=str(doc,"prompt",""),result=str(doc,"result",""),status=str(doc,"status","active");
            if(!KingMeHomePartyGuard10007.gameIsActive(status,round)){
                activeGameRound=0L;activeGameType="";activeGamePrompt="";activeGameResult="";
                gameSnapshotReady=true;if(refreshWheel362!=null)refreshWheel362.run();return;
            }
            boolean changed=round>0&&round!=activeGameRound;
            activeGameRound=round;activeGameType=type;activeGamePrompt=prompt;activeGameResult=result;
            if(!("wheel".equals(type)&&wheelSheet362!=null)&&"active".equals(status)&&(changed||!gameSnapshotReady))showGameStateBanner(type,prompt,result);
            gameSnapshotReady=true;if(refreshWheel362!=null)refreshWheel362.run();
        });
    }

    private void showGameStateBanner(String type,String prompt,String result){
        if(reactionBanner==null||!eventEnabled363("vote".equals(type)?"votes":"games"))return;
        String icon="🎮";
        if("vote".equals(type))icon="💌";else if("bomb".equals(type))icon="💣";else if("wheel".equals(type))icon="🎡";else if("truth_dare".equals(type))icon="🥊";else if("guess".equals(type))icon="🌷";else if("battle".equals(type))icon="⚔️";
        String text=icon+"  "+(prompt==null?"Room game":prompt)+(result==null||result.isEmpty()?"":"  •  "+result);
        final TextView gameBanner10005=reactionBanner;
        final int bannerSerial=claimBanner10006(gameBanner10005);
        reactionBanner.setText(text);reactionBanner.setTextSize(15);reactionBanner.setVisibility(View.VISIBLE);reactionBanner.setBackground(royalNeon9924(0xffa136d5,0xff541276,0xffffcb62,18));
        final int bannerGeneration10005=roomListenerGeneration982;
        final String bannerRoom10005=roomId;
        gameBanner10005.postDelayed(()->{
            if(!currentBanner10006(gameBanner10005,bannerSerial,bannerGeneration10005)
                ||(bannerRoom10005!=null&&!bannerRoom10005.equals(roomId)))return;
            gameBanner10005.animate().alpha(0f).setDuration(600).withEndAction(()->{
                if(!currentBanner10006(gameBanner10005,bannerSerial,bannerGeneration10005))return;
                gameBanner10005.setVisibility(View.GONE);gameBanner10005.setAlpha(1f);
                gameBanner10005.setTextSize(42);gameBanner10005.setBackground(bg(0x663c1f58,30));
            }).start();
        },2600);
    }

    private void publishGameState(String type,String prompt,String result){publishGameState(type,prompt,result,null);}
    private void publishGameState(String type,String prompt,String result,Map<String,Object> extras){
        publishGameState(type,prompt,result,extras,null);
    }
    private void publishGameState(String type,String prompt,String result,Map<String,Object> extras,Runnable confirmed){
        long round=System.currentTimeMillis();
        if(!cloudRoom||db==null||user==null){activeGameRound=round;activeGameType=type;activeGamePrompt=prompt;activeGameResult=result;showGameStateBanner(type,prompt,result);addEvent("game",safeName()+" started "+prompt);if(confirmed!=null)confirmed.run();return;}
        if(!isModerator()||!memberSeen){toast("Host/co-host membership required to start games");return;}
        if(!gameSnapshotReady){toast("Loading room game state • try again");return;}
        final long observedRound10009=activeGameRound;
        final String originRoom10006=roomId,originUser10006=user.getUid();
        final int originBinding10006=roomListenerGeneration982;
        if(!currentGameWrite10006(originRoom10006,originUser10006,originBinding10006))return;
        Map<String,Object> d=new HashMap<>();
        // Extras are limited to game-specific fields; never let a game overwrite
        // the authoritative round/status/actor fields.
        if("vote".equals(type))d.put("opened360",FieldValue.serverTimestamp());
        if(extras!=null){for(String key:extras.keySet())
            if("options".equals(key)||"participantUids".equals(key)||"answer".equals(key)||"multiple360".equals(key)||"minutes360".equals(key))
                d.put(key,extras.get(key));}
        d.put("actorUid",originUser10006);d.put("actorName",safeName());
        d.put("type",type);d.put("prompt",prompt==null?"":prompt);
        d.put("result",result==null?"":result);d.put("status","active");
        d.put("updatedAt",FieldValue.serverTimestamp());
        final DocumentReference currentGame10009=db.collection("live_rooms")
            .document(originRoom10006).collection("game_state").document("current");
        db.runTransaction(tx->{
            DocumentSnapshot latest10009=tx.get(currentGame10009);
            Long stored10009=latest10009.getLong("roundId");
            long serverRound10009=stored10009==null?0L:stored10009;
            String status10009=latest10009.getString("status");
            if(!KingMeHomePartyGuard10009.canPublishGame(
                latest10009.exists(),status10009,serverRound10009,observedRound10009))
                throw new IllegalStateException("KING_ROOM_GAME_CHANGED_10009");
            d.put("roundId",KingMeHomePartyGuard10009.nextGameRound(round,serverRound10009));
            tx.set(currentGame10009,d);
            return null;
        }).addOnSuccessListener(v->{
            if(!currentGameWrite10006(originRoom10006,originUser10006,originBinding10006))return;
            // The live snapshot remains the source of truth for what is visible.
            addEvent("game",safeName()+" started "+(prompt==null?type:prompt));
            if(confirmed!=null&&!partyMinimized&&memberSeen&&isModerator())confirmed.run();
        }).addOnFailureListener(e->{
            if(currentGameWrite10006(originRoom10006,originUser10006,originBinding10006))
                toast("Game changed or start denied • reopen the game");
            if("wheel".equals(type)&&currentGameWrite10006(originRoom10006,originUser10006,originBinding10006)&&refreshWheel362!=null)refreshWheel362.run();
        });
    }

    private boolean currentGameWrite10006(String originRoom,String originUid,int binding){
        return KingRoomLifecycle10006.acceptsRoomWrite(originRoom,roomId,originUid,
            user==null?null:user.getUid(),binding,roomListenerGeneration982,
            cloudRoom&&!isFinishing()&&!isDestroyed());
    }
    private void closeActiveGame(){
        if(!cloudRoom||db==null||user==null||!isModerator()||!memberSeen){
            toast("Host/co-host room membership required");return;
        }
        final long expectedRound10008=activeGameRound;
        if(!gameSnapshotReady||expectedRound10008<=0L){toast("No active game to close");return;}
        final String originRoom10008=roomId,originUser10008=user.getUid();
        final int originBinding10008=roomListenerGeneration982;
        if(!currentGameWrite10006(originRoom10008,originUser10008,originBinding10008))return;
        final DocumentReference gameRef10008=db.collection("live_rooms")
            .document(originRoom10008).collection("game_state").document("current");
        db.runTransaction(tx->{
            DocumentSnapshot latest10008=tx.get(gameRef10008);
            Long serverRound10008=latest10008.getLong("roundId");
            if(!latest10008.exists() || !KingMeHomePartyGuard10008.mayCloseCurrentGame(
                    latest10008.getString("status"),serverRound10008,expectedRound10008))
                throw new IllegalStateException("Room game changed or already closed");
            Map<String,Object> update10008=new HashMap<>();
            update10008.put("status","closed");
            update10008.put("actorUid",originUser10008);
            update10008.put("updatedAt",FieldValue.serverTimestamp());
            tx.update(gameRef10008,update10008);
            return null;
        }).addOnSuccessListener(v->{
            if(currentGameWrite10006(originRoom10008,originUser10008,originBinding10008)){
                addEvent("game",safeName()+" closed the room game");toast("Game closed");
            }
        }).addOnFailureListener(e->{
            if(currentGameWrite10006(originRoom10008,originUser10008,originBinding10008))
                toast("Game not closed • newer round or permission changed");
        });
    }

    private void startNewVoteDialog(){
        if(!canStartRoomGame("Vote"))return;
        final String startedInRoom10002=roomId;
        final int startedBinding10002=roomListenerGeneration982;
        final String startedUid10002=user==null?"":user.getUid();
        LinearLayout form=column347();form.setPadding(dp(18),dp(10),dp(18),dp(8));
        EditText input=new EditText(this);input.setHint("Vote topic");input.setSingleLine(true);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(100)});form.addView(input);
        android.widget.RadioGroup mode=new android.widget.RadioGroup(this);mode.setOrientation(LinearLayout.HORIZONTAL);
        android.widget.RadioButton options=new android.widget.RadioButton(this),people=new android.widget.RadioButton(this);
        options.setText("By option");people.setText("By person");options.setId(View.generateViewId());people.setId(View.generateViewId());
        mode.addView(options);mode.addView(people);mode.check(options.getId());form.addView(mode);
        EditText lines=new EditText(this);lines.setMinLines(3);lines.setMaxLines(8);
        lines.setHint("Enter 2–16 options, one per line");form.addView(lines);
        LinearLayout list=column347();list.setVisibility(View.GONE);form.addView(list);
        Map<Integer,android.widget.CheckBox> boxes=new java.util.LinkedHashMap<>();
        Map<Integer,String> ids=new HashMap<>();
        android.widget.CheckBox all=new android.widget.CheckBox(this);all.setText("Select all seated users");list.addView(all);
        for(int seat=1;seat<=maxSeats;seat++){
            String id=seatUids.get(seat);
            if(id==null||id.isEmpty()||ids.containsValue(id))continue;
            ids.put(seat,id);
            android.widget.CheckBox box=new android.widget.CheckBox(this);
            box.setText("Seat "+seat+"  ·  "+shortSeatName(seatNames.get(seat)));boxes.put(seat,box);list.addView(box);
        }
        all.setOnCheckedChangeListener((v,checked)->{for(android.widget.CheckBox box:boxes.values())box.setChecked(checked);});
        if(boxes.size()<2){all.setVisibility(View.GONE);list.addView(tv("Two seated members are needed.",14,0xff594b69,false));}
        mode.setOnCheckedChangeListener((g,id)->{lines.setVisibility(id==options.getId()?View.VISIBLE:View.GONE);list.setVisibility(id==people.getId()?View.VISIBLE:View.GONE);});
        android.widget.CheckBox multi=new android.widget.CheckBox(this);multi.setText("Allow multiple choices");form.addView(multi);
        android.widget.Spinner time=new android.widget.Spinner(this);
        time.setAdapter(new android.widget.ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Close manually","1 minute","3 minutes","5 minutes","10 minutes"}));
        form.addView(time,new LinearLayout.LayoutParams(-1,dp(48)));
        form.addView(tv("Free vote  ·  One ballot per member. A new vote replaces the previous ballot.",13,0xff604e6c,false));
        ScrollView scroll=new ScrollView(this);scroll.addView(form);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Voting settings").setView(scroll)
            .setPositiveButton("Start vote",null).setNegativeButton("Cancel",null).create();dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button->{
            if(startedInRoom10002==null||!startedInRoom10002.equals(roomId)||!isModerator()
                ||(cloudRoom&&!currentVoteRoom10001(startedInRoom10002,startedUid10002,startedBinding10002))){
                dialog.dismiss();toast("Room changed. Open a new vote in the current room.");return;
            }
            String q=input.getText().toString().trim();
            if(q.isEmpty()){input.setError("Enter a question");return;}
            ArrayList<String> opts=new ArrayList<>();
            if(people.isChecked()){
                for(Integer seat:boxes.keySet())if(boxes.get(seat).isChecked()){
                    if(!ids.get(seat).equals(seatUids.get(seat))){toast("Seats changed. Reopen voting settings.");return;}
                    opts.add(boxes.get(seat).getText().toString());
                }
            }else for(String raw:lines.getText().toString().split("\n"))if(!raw.trim().isEmpty())opts.add(raw.trim());
            if(!validChoices360(opts)){toast("Choose 2–16 different options, up to 60 characters each");return;}
            Map<String,Object> x=new HashMap<>();x.put("options",opts);x.put("participantUids",new ArrayList<String>());
            x.put("multiple360",multi.isChecked());x.put("minutes360",new int[]{0,1,3,5,10}[time.getSelectedItemPosition()]);
            dialog.dismiss();
            publishGameState("vote",q,"",x,()->toast("Vote opened"));
        });
    }
    static boolean validChoices360(List<String> choices){
        if(choices.size()<2||choices.size()>16)return false;
        Set<String> seen=new HashSet<>();
        for(String s:choices)if(s==null||s.trim().isEmpty()||s.length()>60||!seen.add(s.trim().toLowerCase(java.util.Locale.ROOT)))return false;
        return true;
    }
    static boolean ballotInTime360(long start,long minutes,long sent){
        return minutes==0||(start>0&&minutes>0&&minutes<=10&&sent>=start&&sent-start<minutes*60000);
    }
    private boolean voteOpen360(DocumentSnapshot doc,long now){
        Object stamp=doc.get("opened360"),length=doc.get("minutes360");
        if(!(length instanceof Long)||((Long)length)==0)return true;
        return stamp instanceof com.google.firebase.Timestamp&&ballotInTime360(((com.google.firebase.Timestamp)stamp).toDate().getTime(),(Long)length,now);
    }

    private boolean currentVoteRoom10001(String expectedRoom,String expectedUid,int binding){
        return cloudRoom&&memberSeen&&db!=null&&user!=null&&roomId!=null
            &&roomId.equals(expectedRoom)&&expectedUid.equals(user.getUid())
            &&binding==roomListenerGeneration982&&!isFinishing()&&!isDestroyed();
    }

    private void submitCurrentVote(){
        if(!cloudRoom||db==null||user==null||roomId==null){toast("Join a live Party Room to vote");return;}
        final String expectedRoom10001=roomId,expectedUid10001=user.getUid();
        final int binding10001=roomListenerGeneration982;
        if(!currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001)){
            toast("Room membership required to vote");return;
        }
        final DocumentReference liveRoom10001=db.collection("live_rooms").document(expectedRoom10001);
        liveRoom10001.collection("game_state").document("current").get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
            if(!currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001))return;
            if(!doc.exists()||!"vote".equals(doc.getString("type"))||!"active".equals(doc.getString("status"))){toast("No active room vote");return;}
            Long r=doc.getLong("roundId");long round=r==null?0:r;
            String question=str(doc,"prompt","Room vote");ArrayList<String> options=new ArrayList<>();
            Object raw=doc.get("options");if(raw instanceof List)for(Object o:(List<?>)raw)if(o!=null)options.add(String.valueOf(o));
            if(options.isEmpty()){options.add("👍 Yes");options.add("👎 No");options.add("❤️ Love it");options.add("😂 Funny");}
            String[] a=options.toArray(new String[0]);
            if(!voteOpen360(doc,System.currentTimeMillis())){toast("Voting has ended");return;}
            final boolean many=Boolean.TRUE.equals(doc.get("multiple360"));
            final boolean[] checked=new boolean[a.length];
            java.util.function.Consumer<Integer> cast360=w->{
                ArrayList<String> selected=new ArrayList<>();
                if(many){for(int i=0;i<a.length;i++)if(checked[i])selected.add(a[i]);}
                else selected.add(a[w]);
                if(selected.isEmpty()){toast("Select at least one option");return;}
                // Never submit a delayed dialog's vote into a different room.
                if(!currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001)){
                    toast("Room changed. Open voting again.");return;
                }
                Map<String,Object>vote=new HashMap<>();vote.put("uid",expectedUid10001);
                vote.put("name",safeName());vote.put("roundId",round);
                vote.put("choice",a[w]);vote.put("choiceIndex",w);vote.put("choices360",selected);
                vote.put("updatedAt",FieldValue.serverTimestamp());
                // Atomic read+write: never commit an old ballot to a replaced round.
                // Room rules also require current membership and a published option.
                final DocumentReference stateRef10004=liveRoom10001.collection("game_state").document("current");
                final DocumentReference ballotRef10004=liveRoom10001.collection("game_votes").document(expectedUid10001);
                db.runTransaction(tx->{
                    DocumentSnapshot latest=tx.get(stateRef10004);
                    Long latestRound10004=latest.getLong("roundId");
                    if(!latest.exists()||!"vote".equals(latest.getString("type"))
                        ||!"active".equals(latest.getString("status"))
                        ||!voteOpen360(latest,System.currentTimeMillis())||latestRound10004==null||latestRound10004.longValue()!=round)
                        throw new IllegalStateException("Vote round changed");
                    tx.set(ballotRef10004,vote);
                    return null;
                }).addOnSuccessListener(done->{
                    if(currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001)){
                        addEvent("vote",safeName()+" voted");toast("Vote saved");
                    }
                }).addOnFailureListener(e->{
                    if(currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001))
                        toast("Vote changed or permission denied • try again");
                });
            };
            AlertDialog.Builder choices360=new AlertDialog.Builder(this).setTitle(question).setNegativeButton("Close",null);
            if(isModerator())choices360.setNeutralButton("Results",(d,w)->{
                if(currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001)&&isModerator())showVoteResults();
            });
            if(!many){choices360.setItems(a,(d,w)->cast360.accept(w)).show();return;}
            AlertDialog ballot=choices360.setMultiChoiceItems(a,checked,(d,i,b)->checked[i]=b).setPositiveButton("Vote",null).show();
            ballot.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
                for(int i=0;i<checked.length;i++)if(checked[i]){ballot.dismiss();cast360.accept(i);return;}
                toast("Select at least one option");
            });
        }).addOnFailureListener(e->{if(currentVoteRoom10001(expectedRoom10001,expectedUid10001,binding10001))
            toast("Vote unavailable: "+msg(e));});
    }

    /** End only the vote round the host actually reviewed, never another game. */
    private void closeVoteRound10003(String expectedRoom,String expectedUid,int binding,long round){
        if(!currentVoteRoom10001(expectedRoom,expectedUid,binding)||!isModerator()){
            toast("Room changed or host access lost. Vote was not closed.");return;
        }
        final DocumentReference ref10003=db.collection("live_rooms").document(expectedRoom)
            .collection("game_state").document("current");
        db.runTransaction(transaction->{
            DocumentSnapshot latest=transaction.get(ref10003);
            Long current=latest.getLong("roundId");
            if(!latest.exists()||!"vote".equals(latest.getString("type"))
                ||!"active".equals(latest.getString("status"))
                ||current==null||current!=round)
                throw new IllegalStateException("Vote round changed or closed");
            Map<String,Object> updates=new HashMap<>();
            updates.put("status","closed");updates.put("actorUid",expectedUid);
            updates.put("updatedAt",FieldValue.serverTimestamp());
            transaction.update(ref10003,updates);
            return null;
        }).addOnSuccessListener(done->{
            if(currentVoteRoom10001(expectedRoom,expectedUid,binding)){
                addEvent("game",safeName()+" closed the room vote");toast("Vote closed");
            }
        }).addOnFailureListener(e->{
            if(currentVoteRoom10001(expectedRoom,expectedUid,binding))
                toast("Vote was not closed • round changed or permission denied");
        });
    }

    private void showVoteResults(){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){toast("Join a live room to see votes");return;}
        final String resultsRoom10002=roomId,resultsUid10002=user.getUid();
        final int resultsBinding10002=roomListenerGeneration982;
        final DocumentReference resultsRef10002=db.collection("live_rooms").document(resultsRoom10002);
        resultsRef10002.collection("game_state").document("current")
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(state->{
            if(!currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))return;
            if(!state.exists()||!"vote".equals(state.getString("type"))){toast("No room vote");return;}
            Long rr=state.getLong("roundId");long round=rr==null?0:rr;
            String question=str(state,"prompt","Room vote");
            resultsRef10002.collection("game_votes").whereEqualTo("roundId",round).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
                if(!currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))return;
                // A second fetch prevents delayed vote results from showing an old
                // round after a moderator has published a newer question.
                resultsRef10002.collection("game_state").document("current")
                    .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(latest10003->{
                    if(!currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))return;
                    Long latestRound10003=latest10003.getLong("roundId");
                    if(!latest10003.exists()||!"vote".equals(latest10003.getString("type"))
                        ||latestRound10003==null||latestRound10003!=round){
                        toast("Vote changed. Open results again.");return;
                    }
                Map<String,Integer>counts=new HashMap<>();int total=0;
                for(DocumentSnapshot v:snap.getDocuments()){
                    Long r=v.getLong("roundId");if(r==null||r!=round)continue;
                    Object when=v.get("updatedAt");
                    if(!voteOpen360(state,when instanceof com.google.firebase.Timestamp?((com.google.firebase.Timestamp)when).toDate().getTime():0L))continue;
                    Set<String> marks=new HashSet<>();
                    marks.add(str(v,"choice","Vote"));
                    if(Boolean.TRUE.equals(state.get("multiple360"))&&v.get("choices360") instanceof List)
                        for(Object extra:(List<?>)v.get("choices360"))if(extra instanceof String)marks.add((String)extra);
                    if(state.get("options") instanceof List)marks.retainAll((List<?>)state.get("options"));
                    if(marks.isEmpty())continue;
                    for(String c:marks)counts.put(c,counts.getOrDefault(c,0)+1);
                    total++;
                }
                StringBuilder out=new StringBuilder(question).append("\n\n");
                ArrayList<String> known=new ArrayList<>();Object rawOptions=state.get("options");
                if(rawOptions instanceof List)for(Object o:(List<?>)rawOptions)
                    if(o instanceof String&&!known.contains(o))known.add((String)o);
                if(known.isEmpty()){
                    known.add("👍 Yes");known.add("👎 No");known.add("❤️ Love it");known.add("😂 Funny");
                }
                for(String k:known)out.append(k).append("  •  ").append(counts.containsKey(k)?counts.get(k):0).append('\n');
                out.append("\nBallots: ").append(total);
                String resultTitle=question.startsWith("❓ Room Quiz:")?"❓ Room Quiz Results":"💌 Vote Results";
                new AlertDialog.Builder(this).setTitle(resultTitle).setMessage(out.toString())
                    .setPositiveButton("Vote",(d,w)->{
                        if(currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))submitCurrentVote();
                    }).setNeutralButton(isModerator()?"Close vote":null,(d,w)->{
                        closeVoteRound10003(resultsRoom10002,resultsUid10002,resultsBinding10002,round);
                    }).setNegativeButton("Close",null).show();
                }).addOnFailureListener(e->{
                    if(currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))
                        toast("Unable to verify the current vote round");
                });
            }).addOnFailureListener(e->{if(currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))toast("Results unavailable: "+msg(e));});
        }).addOnFailureListener(e->{if(currentVoteRoom10001(resultsRoom10002,resultsUid10002,resultsBinding10002))toast("Vote unavailable: "+msg(e));});
    }

    private void localVotePanel(){
        String[] options={"👍 Yes","👎 No","❤️ Love it","😂 Funny"};new AlertDialog.Builder(this).setTitle("💌 Local vote preview (not shared)").setItems(options,(d,w)->{addFeed("Local preview: "+options[w]);toast("Local selection only. Join a live room to vote.");}).setNegativeButton("Close",null).show();
    }

    private void roomSeatPanel(){
        if(isOwner()){seatLayoutPanel();return;}
        List<String> rows=new ArrayList<>();
        for(int i=1;i<=maxSeats;i++){String n=seatNames.get(i);boolean locked=lockedSeats.contains(i);rows.add("NO."+i+"  "+(n==null?(locked?"🔒 Locked":"＋ Empty"):"👤 "+n));}
        new AlertDialog.Builder(this).setTitle("🪑 Room seat • "+maxSeats+" seats").setItems(rows.toArray(new String[0]),(d,w)->seatAction(w+1)).setNegativeButton("Close",null).show();
    }

    private boolean guestQueue359(){
        return cloudRoom&&!isModerator()&&queueVisit290==presenceGeneration967&&queueEnabled290
            &&java.util.Objects.equals(roomId,queueRoom290);
    }
    private void myQueue359(int preferred){
        if(!cloudRoom||!memberSeen||user==null||db==null||roomId==null){toast("Join a live room first");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String account=user.getUid(),session=presenceSession967;
        DocumentReference mine=db.collection("live_rooms").document(roomId).collection("seat_requests").document(account);
        mine.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
            if(!activeActionVisit187(visit)||!java.util.Objects.equals(session,presenceSession967))return;
            AlertDialog.Builder panel=new AlertDialog.Builder(this).setTitle("Mic queue").setNegativeButton("Close",null);
            if(doc.exists()&&account.equals(doc.get("uid"))&&java.util.Objects.equals(session,doc.get("sessionId"))){
                panel.setMessage("Seat "+doc.get("seatNo")+"  ·  Waiting for host approval")
                    .setPositiveButton("Cancel request",(d,w)->{
                        if(!activeActionVisit187(visit)||!java.util.Objects.equals(session,presenceSession967))return;
                        db.runTransaction(tx->{
                            DocumentSnapshot fresh=tx.get(mine);
                            if(!fresh.exists()||!account.equals(fresh.get("uid"))||!java.util.Objects.equals(session,fresh.get("sessionId"))
                                ||!java.util.Objects.equals(doc.get("createdAt"),fresh.get("createdAt"))
                                ||!java.util.Objects.equals(doc.get("seatNo"),fresh.get("seatNo")))return false;
                            tx.delete(mine);return true;
                        }).addOnSuccessListener(ok->{if(activeActionVisit187(visit))toast(ok?"Request cancelled":"Request already changed");})
                          .addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Unable to cancel. Check your connection.");});
                    });
            }else if(!guestQueue359())panel.setMessage("The queue is closed. Tap an open seat to join.");
            else{
                int seat=preferred>0?preferred:firstFreeMicSeat940();
                if(seat<1||seat>maxSeats||seatUids.get(seat)!=null)panel.setMessage("No free seat available. Check again shortly.");
                else panel.setMessage("Ask the host for seat "+seat+"? Your mic stays off while you wait.")
                    .setPositiveButton("Request seat",(d,w)->{
                        if(!activeActionVisit187(visit)||!guestQueue359()||seatUids.get(seat)!=null){toast("Seats changed. Reopen the queue.");return;}
                        requestSeat(seat);
                    });
            }
            panel.show();
        }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Could not check your request. Try again.");});
    }
    private void toggleSeatQueue(){
        if(!isModerator()){myQueue359(-1);return;}
        if(cloudRoom&&db!=null){
            if(user==null||roomId==null||!memberSeen){toast("Live room connection required");return;}
            final KingPartyActionVisit187 visit=captureActionVisit187();
            final DocumentReference ref=db.collection("live_rooms").document(roomId);
            db.runTransaction(tx->{
                DocumentSnapshot room=tx.get(ref);
                if(!room.exists()||Boolean.TRUE.equals(room.getBoolean("closed")))throw new IllegalStateException("Room closed");
                boolean next=!Boolean.TRUE.equals(room.getBoolean("queueEnabled"));
                tx.update(ref,"queueEnabled",next,"updatedAt",FieldValue.serverTimestamp());
                return next;
            }).addOnSuccessListener(next->{if(activeActionVisit187(visit)&&isModerator()){addEvent("queue",safeName()+" turned seat queue "+(next?"ON":"OFF"));toast("Seat queue "+(next?"enabled":"disabled"));}})
                .addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Seat queue update failed: "+msg(e));});
        }else{boolean next=!prefs.getBoolean("queue_"+roomId,false);prefs.edit().putBoolean("queue_"+roomId,next).apply();toast("Seat queue "+(next?"enabled":"disabled"));}
    }

    private void royalLockSeatPicker(){
        if(!canModerateSeatsV530()){toast("Host/admin only");return;}
        String[] names=new String[maxSeats];for(int i=0;i<maxSeats;i++)names[i]="Seat "+(i+1)+(lockedSeats.contains(i+1)?" • Locked":" • Open");
        new AlertDialog.Builder(this).setTitle("Lock / unlock seat").setItems(names,(d,i)->showSeatLockMenu940(i+1)).setNegativeButton("Close",null).show();
    }
    private void royalKickSeatPicker(){
        if(!canModerateSeatsV530()){toast("Host/admin only");return;}
        java.util.ArrayList<Integer> ids=new java.util.ArrayList<>();java.util.ArrayList<String> names=new java.util.ArrayList<>();java.util.ArrayList<String> targets=new java.util.ArrayList<>();
        for(int i=1;i<=maxSeats;i++){String uid=seatUids.get(i);if(uid!=null&&user!=null&&!uid.equals(user.getUid())&&!uid.equals(ownerUid)){ids.add(i);targets.add(uid);names.add("Seat "+i+" • "+shortSeatName(seatNames.get(i)));}}
        if(ids.isEmpty()){toast("No eligible occupied seats");return;}
        new AlertDialog.Builder(this).setTitle("Choose member").setItems(names.toArray(new String[0]),(d,i)->{int seat=ids.get(i);String uid=seatUids.get(seat);if(java.util.Objects.equals(uid,targets.get(i)))confirmKickRoomV530(seat,uid,seatNames.get(seat));}).setNegativeButton("Close",null).show();
    }
    private String posterSnapshotRoom;
    private int sharedPoster=-1;
    private int selectedPoster(){
        if(cloudRoom&&java.util.Objects.equals(roomId,posterSnapshotRoom)&&sharedPoster>=0)return sharedPoster;
        return Math.max(0,Math.min(ROYAL_POSTERS.length-1,prefs.getInt(royalPosterKey(),0)));
    }
    private void applyRoomPoster(DocumentSnapshot room){
        Object value=room.get("royalPoster");
        long index=value instanceof Long?(Long)value:-1;
        sharedPoster=index>=0&&index<ROYAL_POSTERS.length?(int)index:-1;
        posterSnapshotRoom=room.getId();
        loadRoyalPoster();
    }
    private String royalPosterKey(){return "royal_poster_"+(user==null?"local":user.getUid())+"_"+roomId;}
    private void loadRoyalPoster(){
        if(royalPoster==null||prefs==null)return;
        int selected=selectedPoster();
        if(Integer.valueOf(selected).equals(royalPoster.getTag()))return;
        try(java.io.InputStream in=getAssets().open(String.format(java.util.Locale.US,"royal_posters/poster_%02d.webp",selected))){
            android.graphics.Bitmap image=android.graphics.BitmapFactory.decodeStream(in);
            royalPoster.setImageBitmap(image);
            royalPoster.setTag(image==null?null:selected);
        }catch(java.io.IOException error){royalPoster.setImageDrawable(null);}
    }
    private void showRoyalPosterPicker(){
        final String room=roomId; final int visit=presenceGeneration967;
        int current=selectedPoster();
        new AlertDialog.Builder(this).setTitle(cloudRoom?"Royal room poster":"Royal background poster")
            .setSingleChoiceItems(ROYAL_POSTERS,current,(dialog,which)->{
                dialog.dismiss();
                if(!java.util.Objects.equals(room,roomId)||visit!=presenceGeneration967)return;
                if(cloudRoom){
                    if(isOwner())updateRoomAppearance("royalPoster",(long)which);
                    else toast("The host selects the room poster.");
                }else{
                    prefs.edit().putInt(royalPosterKey(),which).apply();
                    loadRoyalPoster();
                }
            }).setNegativeButton("Close",null).show();
    }
    private View makeRoyalGiftRibbon(){
        HorizontalScrollView sc=new HorizontalScrollView(this);sc.setHorizontalScrollBarEnabled(false);
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(3),0,dp(3),0);
        int[] popular={0,1,10,59,21,24,46,30};
        for(int idx:popular){LinearLayout cell=new LinearLayout(this);cell.setOrientation(LinearLayout.VERTICAL);cell.setGravity(Gravity.CENTER);cell.setBackground(royalNeon9924(0xff3e1754,0xff12091c,0xffc67f46,12));
            KingGiftArtView art=new KingGiftArtView(this,idx,giftNames[idx],giftIcons[idx]);cell.addView(art,new LinearLayout.LayoutParams(-1,dp(42)));
            TextView price=tv("💎 "+giftCosts[idx],9,Color.WHITE,true);price.setGravity(Gravity.CENTER);price.setPadding(0,0,0,0);cell.addView(price,new LinearLayout.LayoutParams(-1,dp(18)));
            cell.setContentDescription(giftNames[idx]+", "+giftCosts[idx]+" diamonds, open gift shop");cell.setOnClickListener(v->openGiftShop(null,idx));cell.setOnLongClickListener(v->{previewGift(idx);return true;});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(65),dp(63));lp.setMargins(dp(2),0,dp(2),0);row.addView(cell,lp);
        }sc.addView(row);return sc;
    }
    private void atmospherePanel(){
        final String expectedRoom=roomId;
        final int expectedVisit=presenceGeneration967;
        String[] names954={"Classic","Midnight Auto","KTV","PK","Love","Game","Royal","Neon","Galaxy","Festival","Ice","Diamond","Sakura","Ocean","Sunset","Aurora"};
        String[] desc954={"Royal stage with floating stars","Midnight city • 18 moving patterns","Blue KTV music notes","Battle comets","Rose pink rising hearts","Orbital game arena","Golden royal diamond stage","Electric cyan rain","Space constellations","Celebration confetti","Frozen snow lounge","Sparkling crystal palace","Pink sakura petals","Underwater bubbles","Warm sunset lanterns","Northern sky lights"};
        LinearLayout root954=new LinearLayout(this);root954.setOrientation(LinearLayout.VERTICAL);root954.setPadding(dp(12),dp(8),dp(12),dp(10));root954.setBackgroundColor(0xfff8f6fa);
        TextView current954=tv("Current  •  "+themeIcon954()+"  "+roomTheme,13,0xff38313f,true);current954.setGravity(Gravity.CENTER);current954.setBackground(bg(0xfffff0bd,14));root954.addView(current954,new LinearLayout.LayoutParams(-1,dp(42)));
        ScrollView scroll954=new ScrollView(this);LinearLayout list954=new LinearLayout(this);list954.setOrientation(LinearLayout.VERTICAL);scroll954.addView(list954);
        AlertDialog[] themeDialog={null};
        LinearLayout pair=null;
        for(int i=0;i<names954.length;i++){
            final String chosen954=names954[i];
            if(i%2==0){pair=new LinearLayout(this);pair.setWeightSum(2);list954.addView(pair);}
            LinearLayout row954=new LinearLayout(this);row954.setOrientation(LinearLayout.VERTICAL);
            row954.setBackground(bg(Color.WHITE,12));row954.setPadding(dp(3),dp(3),dp(3),dp(4));
            KingRoomStageView sample=new KingRoomStageView(this,chosen954);sample.setRoyalStage(true);sample.setStillPreview();
            row954.addView(sample,new LinearLayout.LayoutParams(-1,dp(90)));
            String title="Classic".equals(chosen954)?"Emerald Crown · Live":"Royal".equals(chosen954)?"Moon Palace · Live":"Aurora".equals(chosen954)?"Ice Palace · Live":"Sakura".equals(chosen954)?"Rose Garden · Live":"Midnight Auto".equals(chosen954)?"Midnight city":chosen954;
            TextView name=tv(title,14,0xff30263a,true);name.setGravity(Gravity.CENTER);
            row954.addView(name,new LinearLayout.LayoutParams(-1,dp(30)));
            boolean current=chosen954.equals(roomTheme)||("Midnight Auto".equals(chosen954)&&KingCityPatterns.selected(roomTheme)!=null);
            TextView state=tv(current?"✓ In use":isOwner()?"Use now":"Host only",13,0xff322741,true);
            state.setGravity(Gravity.CENTER);state.setBackground(bg(current?0xffeee7f7:0xffffdb40,8));
            row954.addView(state,new LinearLayout.LayoutParams(-1,dp(32)));
            row954.setContentDescription(title+", "+(current?"current atmosphere":desc954[i]));
            row954.setOnClickListener(v->{
                if(!isOwner()){toast("Host controls the room atmosphere");return;}
                if(!java.util.Objects.equals(expectedRoom,roomId)||expectedVisit!=presenceGeneration967)return;
                if(themeDialog[0]!=null)themeDialog[0].dismiss();
                if("Midnight Auto".equals(chosen954)){
                    String[] options=new String[KingCityPatterns.ALL.length+1];
                    options[0]="Auto • all 18 patterns";
                    int selected=0;
                    for(int n=0;n<KingCityPatterns.ALL.length;n++){
                        options[n+1]=KingCityPatterns.ALL[n].label;
                        if(KingCityPatterns.ALL[n].theme().equals(roomTheme))selected=n+1;
                    }
                    new AlertDialog.Builder(this).setTitle("Midnight city patterns")
                        .setSingleChoiceItems(options,selected,(picker,which)->{
                            picker.dismiss();
                            if(expectedVisit==presenceGeneration967&&java.util.Objects.equals(expectedRoom,roomId))
                                changeRoomTheme(which==0?"Midnight Auto":KingCityPatterns.ALL[which-1].theme());
                        }).setNegativeButton("Cancel",null).show();
                }else changeRoomTheme(chosen954);
            });
            LinearLayout.LayoutParams rp954=new LinearLayout.LayoutParams(0,-2,1);rp954.setMargins(dp(3),dp(3),dp(3),dp(3));pair.addView(row954,rp954);
        }
        root954.addView(scroll954,new LinearLayout.LayoutParams(-1,Math.min(dp(520),(int)(getResources().getDisplayMetrics().heightPixels*.60f))));
        themeDialog[0]=new AlertDialog.Builder(this).setTitle("🎨 Room Atmosphere")
            .setView(root954).setNegativeButton("Close",null).show();
    }

    private void themeRoomPanel(){showRoyalPosterPicker();}

    private void shareFamilyRoom(){
        if(!cloudRoom||!memberSeen||user==null){toast("Join a live room first");return;}
        if(roomPrivate&&!isModerator()){toast("Only hosts can invite to a private room");return;}
        String link=KingRoomInvite959.link(roomId);
        if(link.isEmpty()){toast("Room link unavailable");return;}
        Intent share=new Intent(Intent.ACTION_SEND).setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT,roomName+" • KING Plus\n"+link+"\nRoom ID: "+roomId);
        try{startActivity(Intent.createChooser(share,"Share Family"));}
        catch(android.content.ActivityNotFoundException e){toast("No sharing app available");}
    }

    private void counterPanel(){
        if(!cloudRoom||!memberSeen||user==null||db==null){giftSendingCounterDialog();return;}
        KingPartyActionVisit187 visit=captureActionVisit187();
        DocumentReference room=db.collection("live_rooms").document(roomId);
        DocumentReference settings=room.collection("room_settings").document("gift_counter");
        if(statsSheet358!=null)statsSheet358.dismiss();
        LinearLayout panel=column347();panel.setPadding(dp(16),dp(10),dp(16),dp(16));
        panel.setBackgroundColor(0xfff8f7fc);
        TextView state=tv("Checking counter…",14,0xff5b506e,true),total=tv("—",22,0xffffe2a5,true);
        total.setBackground(bg(0xff2a203e,15));total.setPadding(dp(16),dp(16),dp(16),dp(16));
        panel.addView(state);panel.addView(total);
        TextView help=tv("Count gifts or their recorded diamond value from the start of this round. Free gifts have no diamond value.",13,0xff625b74,false);
        panel.addView(help);
        LinearLayout controls=new LinearLayout(this);
        panel.addView(controls);
        TextView ranking=tv("",15,0xff292138,false);ranking.setLineSpacing(dp(6),1);panel.addView(ranking);
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);
        AlertDialog sheet=new AlertDialog.Builder(this).setTitle("Gift counter").setView(scroll)
            .setNegativeButton("Close",null).setNeutralButton("Recent gifts",(d,w)->{if(activeActionVisit187(visit))giftSendingCounterDialog();})
            .setPositiveButton("Gift shop",(d,w)->{if(activeActionVisit187(visit))giftShopPanel();}).create();
        statsSheet358=sheet;
        ListenerRegistration[] watches={null,null};
        int[] revision={0};
        sheet.setOnDismissListener(d->{++revision[0];for(ListenerRegistration r:watches)if(r!=null)r.remove();if(statsSheet358==sheet)statsSheet358=null;});
        sheet.show();
        watches[0]=settings.addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
            if(!sheet.isShowing()||!activeActionVisit187(visit)){sheet.dismiss();return;}
            if(doc!=null&&doc.getMetadata().hasPendingWrites())return;
            int serial=++revision[0];
            if(watches[1]!=null)watches[1].remove();
            controls.removeAllViews();total.setText("—");ranking.setText("");
            if(error!=null||doc==null||doc.getMetadata().isFromCache()){state.setText("Waiting for live counter data");return;}
            com.google.firebase.Timestamp start=doc.getTimestamp("started"),end=doc.getTimestamp("ended");
            boolean value="value".equals(doc.get("metric"));
            boolean running=start!=null&&end==null;
            state.setText(start==null?"No round yet":running?"Live round":"Final result");
            if(isModerator()){
                TextView button=pill(running?"Stop counting":"Start counting",0xff493667,()->{
                    if(serial!=revision[0]||!activeActionVisit187(visit))return;
                    if(running){writeCounter360(doc,visit,"stop");return;}
                    new AlertDialog.Builder(this).setTitle("Count by").setItems(new String[]{"Number of gifts","Diamond value"},(d,i)->{
                        if(serial==revision[0]&&sheet.isShowing())writeCounter360(doc,visit,i==0?"units":"value");
                    }).setNegativeButton("Cancel",null).show();
                });
                controls.addView(button,new LinearLayout.LayoutParams(0,dp(48),1));
                if(start!=null)controls.addView(pill("Reset",0xff764154,()->new AlertDialog.Builder(this).setTitle("Reset counter?")
                    .setMessage("Clear the current count for everyone. Gift history will stay available.")
                    .setPositiveButton("Reset",(d,i)->{if(serial==revision[0]&&sheet.isShowing())writeCounter360(doc,visit,"reset");})
                    .setNegativeButton("Keep",null).show()),new LinearLayout.LayoutParams(dp(98),dp(48)));
            }
            if(start==null){total.setText("Waiting for the host");return;}
            Query query=room.collection("events").whereGreaterThanOrEqualTo("createdAt",start);
            if(end!=null)query=query.whereLessThanOrEqualTo("createdAt",end);
            watches[1]=query.orderBy("createdAt").limit(2001).addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(events,failure)->{
                if(serial!=revision[0]||!sheet.isShowing()||!activeActionVisit187(visit))return;
                ranking.setText("");
                if(events==null||failure!=null||events.getMetadata().isFromCache()){total.setText("Waiting for connection…");return;}
                if(events.size()>2000){total.setText("Round too long. Start a new count.");return;}
                Map<String,Long> scores=new HashMap<>();Map<String,String> names=new HashMap<>();long sum=0;
                for(DocumentSnapshot e:events){
                    if(e.getMetadata().hasPendingWrites()||!"gift".equals(e.get("type")))continue;
                    String id=str(e,"actorUid","");
                    long amount=counterAmount360(value,e.get("giftQty"),e.get("giftValue"),Boolean.TRUE.equals(e.get("freeGift")));
                    if(id.isEmpty()||amount==0)continue;
                    sum+=amount;scores.put(id,scores.getOrDefault(id,0L)+amount);names.put(id,str(e,"actorName","Member"));
                }
                total.setText(sum+(value?" diamonds":" gifts"));
                List<String> ids=new ArrayList<>(scores.keySet());
                java.util.Collections.sort(ids,(a,b)->{int diff=Long.compare(scores.get(b),scores.get(a));return diff==0?a.compareTo(b):diff;});
                StringBuilder lines=new StringBuilder();int n=0;
                for(String id:ids)lines.append(++n).append(".  ").append(names.get(id)).append("   ·   ").append(scores.get(id)).append("\n");
                ranking.setText(ids.isEmpty()?"No qualifying gifts yet":lines.toString());
            });
        });
    }
    static long counterAmount360(boolean value,Object qty,Object amount,boolean free){
        return value?(free||!(amount instanceof Long)?0:Math.max(0L,(Long)amount)):giftUnits358(qty);
    }
    private void writeCounter360(DocumentSnapshot previous,KingPartyActionVisit187 visit,String command){
        if(!isModerator()||!activeActionVisit187(visit)||user==null)return;
        final String uid=user.getUid(),key=java.util.UUID.randomUUID().toString();
        DocumentReference ref=previous.getReference();
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(ref);
            if(!java.util.Objects.equals(previous.get("revision"),current.get("revision")))throw new IllegalStateException("Changed");
            Map<String,Object> next=new HashMap<>();next.put("actorUid",uid);next.put("revision",key);
            if("stop".equals(command)){
                next.put("ended",FieldValue.serverTimestamp());tx.set(ref,next,SetOptions.merge());
            }else{
                if(!"reset".equals(command)){next.put("started",FieldValue.serverTimestamp());next.put("metric",command);}
                tx.set(ref,next);
            }
            return null;
        }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Counter changed or access denied. Check the current round.");});
    }

    private void guessItPanel(){
        if(!cloudRoom||db==null||user==null){final int answer=1+new java.util.Random().nextInt(9);final EditText input=new EditText(this);input.setHint("Guess 1 to 9");input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);new AlertDialog.Builder(this).setTitle("🌷 Guess It").setView(input).setPositiveButton("Guess",(d,w)->{int g=-1;try{g=Integer.parseInt(input.getText().toString().trim());}catch(Exception ignored){}String r=g==answer?"🎉 Correct!":"Answer was "+answer;addEvent("play",safeName()+" played Guess It • "+r);toast(r);}).setNegativeButton("Close",null).show();return;}
        if(isModerator()){
            if(!gameSnapshotReady){toast("Loading the active game");return;}
            if(activeGameRound>0){
                if(!"guess".equals(activeGameType)){toast("Finish the current game first");return;}
                final long round=activeGameRound;
                KingPartyActionVisit187 visit=captureActionVisit187();
                new AlertDialog.Builder(this).setTitle("Guess It").setMessage("Members can guess a number from 1 to 9.")
                    .setPositiveButton("End round",(dialog,which)->{
                        if(activeActionVisit187(visit)&&round==activeGameRound&&"guess".equals(activeGameType))closeActiveGame();
                    }).setNegativeButton("Keep playing",null).show();return;
            }
            Map<String,Object> extras=new HashMap<>();extras.put("answer",1+new java.util.Random().nextInt(9));
            publishGameState("guess","Guess a number from 1 to 9","",extras,()->toast("Guess It started • members can now play"));
            return;
        }
        if(!memberSeen||!currentVoteRoom10001(roomId,user.getUid(),roomListenerGeneration982)){
            toast("Join the Party Room before guessing");return;
        }
        final String guessRoom10010=roomId,guessUid10010=user.getUid();
        final int guessBinding10010=roomListenerGeneration982;
        final DocumentReference guessRef10010=db.collection("live_rooms").document(guessRoom10010)
            .collection("game_state").document("current");
        guessRef10010.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
            if(!currentVoteRoom10001(guessRoom10010,guessUid10010,guessBinding10010))return;
            Long rr=doc.getLong("roundId");
            if(!KingMeHomePartyPolicy10010.activeGuess(doc.exists(),doc.getString("type"),
                doc.getString("status"),rr==null?0L:rr)){
                toast("Host/co-host has not started Guess It");return;
            }
            final long guessRound10010=rr;
            final EditText input=new EditText(this);input.setHint("Guess 1 to 9");
            input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            new AlertDialog.Builder(this).setTitle("🌷 "+str(doc,"prompt","Guess It"))
                .setView(input).setPositiveButton("Guess",(d,w)->{
                    if(!currentVoteRoom10001(guessRoom10010,guessUid10010,guessBinding10010))return;
                    int guess10010=-1;
                    try{guess10010=Integer.parseInt(input.getText().toString().trim());}catch(Exception ignored){}
                    if(guess10010<1||guess10010>9){toast("Guess must be from 1 to 9");return;}
                    final int submittedGuess10010=guess10010;
                    guessRef10010.get(com.google.firebase.firestore.Source.SERVER)
                        .addOnSuccessListener(current->{
                            if(!currentVoteRoom10001(guessRoom10010,guessUid10010,guessBinding10010))return;
                            Long liveRound=current.getLong("roundId");
                            if(!KingMeHomePartyPolicy10010.sameGuessRound(current.exists(),
                                current.getString("type"),current.getString("status"),
                                liveRound==null?0L:liveRound,guessRound10010)){
                                toast("Game ended or changed • reopen Guess It");return;
                            }
                            Long ans=current.getLong("answer");
                            if(ans==null||ans<1||ans>9){toast("Game answer unavailable");return;}
                            String result10010=submittedGuess10010==ans.intValue()
                                ?"🎉 Correct!":"❌ Try again";
                            addEvent("guess",safeName()+" guessed "+submittedGuess10010
                                +" • "+result10010);toast(result10010);
                        }).addOnFailureListener(error->{
                            if(currentVoteRoom10001(guessRoom10010,guessUid10010,guessBinding10010))
                                toast("Cannot verify live game • try again");
                        });
                }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(error->{
            if(currentVoteRoom10001(guessRoom10010,guessUid10010,guessBinding10010))
                toast("Cannot load Guess It • check connection");
        });
    }

    private void truthOrDare(){
        String[] truth={"What made you smile today?","Who is your best friend here?","What is your favourite song?","What is your dream trip?"};String[] dare={"Send 😂 in chat","Say hello to everyone","Send a rose gift","Take an empty mic seat"};
        if(cloudRoom&&!isModerator()){if("truth_dare".equals(activeGameType)&&activeGamePrompt!=null&&!activeGamePrompt.isEmpty())new AlertDialog.Builder(this).setTitle("🥊 Truth or Dare").setMessage(activeGamePrompt).setPositiveButton("Done",(d,w)->addEvent("play",safeName()+" completed Truth or Dare")).setNegativeButton("Close",null).show();else toast("Host/co-host has not started Truth or Dare");return;}
        KingPartyActionVisit187 origin=captureActionVisit187();
        new AlertDialog.Builder(this).setTitle("Truth or Dare").setItems(new String[]{"Truth","Dare"},(d,w)->{
            if(!activeActionVisit187(origin))return;
            String[] prompts=w==0?truth:dare;
            String prompt=prompts[new java.util.Random().nextInt(prompts.length)];
            String mode=w==0?"Truth":"Dare";
            publishGameState("truth_dare",mode+": "+prompt,"",null,()->{
                if(activeActionVisit187(origin))new AlertDialog.Builder(this).setTitle(mode).setMessage(prompt).setPositiveButton("Done",null).show();
            });
        }).setNegativeButton("Close",null).show();
    }

    private void startChallenge358(String type,String title,String result,String again,Runnable next){
        KingPartyActionVisit187 visit=captureActionVisit187();
        publishGameState(type,title,result,null,()->{
            if(!activeActionVisit187(visit))return;
            new AlertDialog.Builder(this).setTitle(title).setMessage(result)
                .setPositiveButton(again,(d,w)->{
                    if(activeActionVisit187(visit)&&type.equals(activeGameType)&&result.equals(activeGameResult))next.run();
                    else toast("The round changed. Reopen the game.");
                }).setNegativeButton("Close",null).show();
        });
    }

    private void fanBoxPanel(){
        new AlertDialog.Builder(this).setTitle("📦 Fan Box").setItems(new String[]{"Top gift senders","Gift history","Room ranking"},(d,w)->{if(w==0)giftSendingCounterDialog();else if(w==1)giftHistoryDialog();else roomRankingDialog();}).setNegativeButton("Close",null).show();
    }



    private ListenerRegistration invitations364;
    private KingRounds364 rounds364;
    private void round364(String mode){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){toast("Join a live Party first");return;}
        if(rounds364!=null)rounds364.close();
        KingPartyActionVisit187 visit=captureActionVisit187();
        rounds364=new KingRounds364(this,db,roomId,user.getUid(),()->activeActionVisit187(visit),
            this::isModerator,this::isOwner,()->{
                Map<String,String> roster=new java.util.LinkedHashMap<>();
                for(int seat=1;seat<=maxSeats;seat++){
                    String id=seatUids.get(seat);
                    if(KingDocumentId10036.valid(id))roster.put(id,seatNames.getOrDefault(seat,"Member"));
                }
                return roster;
            });
        if(mode.equals("pk"))rounds364.pk();
        else if(mode.startsWith("invite/"))rounds364.challengeRoom(mode.substring(7));
        else rounds364.show(mode);
    }
    private void battle364(){
        if(!cloudRoom||!memberSeen){toast("Join a live Party first");return;}
        KingPartyActionVisit187 visit=captureActionVisit187();
        if(sharing365()){new AlertDialog.Builder(this).setTitle("PK voice • both rooms").setItems(new String[]{"Stop sharing","View score"},(d,w)->{if(!activeActionVisit187(visit))return;if(w==0)stopPK365();else round364("pk");}).show();return;}
        String[] labels={"Rival room • Invitations & live score","Audio PK • Team battle","Room Battle • Host vs guests","Search public rooms"};
        new AlertDialog.Builder(this).setTitle("Audio PK & Room Battle").setItems(isOwner()?labels:java.util.Arrays.copyOf(labels,3),(dialog,which)->{
            if(!activeActionVisit187(visit))return;
            if(which==0)round364("pk");
            else if(which==1)audioPkPanel700();
            else if(which==2)pkBattle();
            else pkChallengeSearch940();
        }).setNegativeButton("Close",null).show();
    }
    boolean sharing365(){
        return cloudflareVoice10066 instanceof KingCloudflareVoice10066&&((KingCloudflareVoice10066)cloudflareVoice10066).sharing365();
    }
    void stopPK365(){
        if(cloudflareVoice10066 instanceof KingCloudflareVoice10066)((KingCloudflareVoice10066)cloudflareVoice10066).stopPK365();
    }
    void sharePK365(String rival,String peer,String round){
        if(sharing365()){stopPK365();return;}
        if(!isOwner()||!canTransmitMic9956()||!voiceConferenceConnected10065||!(cloudflareVoice10066 instanceof KingCloudflareVoice10066)){
            toast("Take a seat and connect the Party mic first");return;
        }
        KingPartyActionVisit187 visit=captureActionVisit187();
        KingCloudflareVoice10066 engine=(KingCloudflareVoice10066)cloudflareVoice10066;
        new AlertDialog.Builder(this).setTitle("Share your mic with both rooms?")
            .setMessage("Both hosts must agree. Everyone in both rooms can hear your voice. Other members’ microphones stay local. Hosts connect directly and may see each other’s network address. Use headphones. Mute to stop.")
            .setPositiveButton("Share my mic",(dialog,which)->{
                if(activeActionVisit187(visit)&&isOwner()&&engine==cloudflareVoice10066&&canTransmitMic9956())engine.share365(rival,peer,round);
            }).setNegativeButton("Cancel",null).show();
    }
    private void voice364(){
        if(sharing365()){toast("Stop PK voice before changing effects");return;}
        if(!(cloudflareVoice10066 instanceof KingCloudflareVoice10066)||!canTransmitMic9956()||!voiceConferenceConnected10065){
            toast("Connect the Party microphone on a Cloudflare voice seat first");return;
        }
        final KingCloudflareVoice10066 engine=(KingCloudflareVoice10066)cloudflareVoice10066;
        KingPartyActionVisit187 visit=captureActionVisit187();
        LinearLayout panel=column347();panel.setPadding(dp(18),dp(10),dp(18),dp(12));
        android.widget.RadioGroup list=new android.widget.RadioGroup(this);
        for(String option:new String[]{"Natural","Radio","Robot","Echo"}){
            android.widget.RadioButton item=new android.widget.RadioButton(this);item.setId(View.generateViewId());item.setText(option);list.addView(item);
        }
        list.check(list.getChildAt(0).getId());panel.addView(list);
        TextView value=tv("Vocal volume 100%",15,0xff544574,true);panel.addView(value);
        SeekBar gain=new SeekBar(this);gain.setMax(100);gain.setProgress(100);
        gain.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int n,boolean byUser){value.setText("Vocal volume "+n+"%");}
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        });panel.addView(gain);
        panel.addView(tv("Everyone hearing your mic will hear the effect. Muting resets it.",13,0xff655570,false));
        new AlertDialog.Builder(this).setTitle("KTV • Voice changer").setView(panel).setNegativeButton("Cancel",null)
            .setPositiveButton("Apply",(dialog,which)->{
                if(activeActionVisit187(visit)&&engine==cloudflareVoice10066&&canTransmitMic9956())
                    engine.effect364(list.indexOfChild(list.findViewById(list.getCheckedRadioButtonId())),gain.getProgress());
            }).show();
    }
    private void passBombPanel(){round364("bomb");}
    private void votePanel(){
        if(!cloudRoom){localVotePanel();return;}
        KingPartyActionVisit187 visit=captureActionVisit187();
        new AlertDialog.Builder(this).setTitle("Vote").setItems(new String[]{"Free vote","Diamond & Gift Vote"},(d,i)->{
            if(!activeActionVisit187(visit))return;
            if(i==0)freeVote364();else round364("vote");
        }).setNegativeButton("Close",null).show();
    }

    private AlertDialog wheelSheet362;
    private Runnable refreshWheel362;
    private void wheelPanel(String title){
        if(!cloudRoom||!memberSeen||db==null||user==null){toast("Join a live room first");return;}
        if(wheelSheet362!=null)wheelSheet362.dismiss();
        KingPartyActionVisit187 visit=captureActionVisit187();
        LinearLayout panel=column347();panel.setPadding(dp(16),dp(14),dp(16),dp(18));
        panel.setBackgroundColor(0xff15132b);
        TextView heading=tv(title,19,0xffffd28a,true);heading.setGravity(Gravity.CENTER);panel.addView(heading);
        KingPartyWheel362 wheel=new KingPartyWheel362(this);
        panel.addView(wheel,new LinearLayout.LayoutParams(-1,dp(258)));
        TextView result=tv("",17,Color.WHITE,true);result.setGravity(Gravity.CENTER);result.setMinHeight(dp(54));
        result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);panel.addView(result);
        TextView spin=tv("Spin",16,0xff221830,true);spin.setBackground(bg(0xffffd585,24));spin.setGravity(Gravity.CENTER);
        panel.addView(spin,new LinearLayout.LayoutParams(-1,dp(48)));
        ScrollView scroll=new ScrollView(this);scroll.addView(panel);
        AlertDialog sheet=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
        wheelSheet362=sheet;
        long[] shown={-1L};
        Runnable refresh=()->{
            if(!sheet.isShowing())return;
            if(!activeActionVisit187(visit)){sheet.dismiss();return;}
            boolean host=isModerator();
            spin.setVisibility(host?View.VISIBLE:View.GONE);
            boolean other=activeGameRound>0&&(!"wheel".equals(activeGameType)||KingPartyWheel362.index(activeGameResult)<0);
            boolean ready=gameSnapshotReady&&!other;
            spin.setEnabled(ready);spin.setAlpha(ready?1f:.45f);
            if(!ready||activeGameRound<=0){
                wheel.cancelSpin();shown[0]=0;
                result.setText(!gameSnapshotReady?"Connecting…":other?"Another room game is active":host?"Spin to choose a challenge":"Waiting for the host");
                return;
            }
            if(shown[0]==activeGameRound){if(wheel.spinning()){spin.setEnabled(false);spin.setAlpha(.45f);}return;}
            boolean animate=shown[0]>=0;shown[0]=activeGameRound;
            String task=activeGameResult;
            result.setText("Spinning…");spin.setEnabled(false);spin.setAlpha(.45f);
            wheel.showResult(KingPartyWheel362.index(task),animate,()->{
                if(!sheet.isShowing()||!activeActionVisit187(visit))return;
                result.setText(task);spin.setText("Spin again");spin.setEnabled(true);spin.setAlpha(1f);
            });
        };
        refreshWheel362=refresh;
        spin.setOnClickListener(v->{
            if(!activeActionVisit187(visit)||!isModerator()||!gameSnapshotReady||shown[0]!=activeGameRound)return;
            int slot=new java.util.Random().nextInt(KingPartyWheel362.TASKS.length);
            spin.setEnabled(false);spin.setAlpha(.45f);
            publishGameState("wheel",title,KingPartyWheel362.TASKS[slot]);
        });
        sheet.setOnDismissListener(d->{wheel.cancelSpin();if(wheelSheet362==sheet){wheelSheet362=null;refreshWheel362=null;}});
        sheet.show();refresh.run();
    }

    private void closeVoteFromPanel10004(String expectedRoom,String expectedUid,int binding){
        if(!currentVoteRoom10001(expectedRoom,expectedUid,binding)||!isModerator()){
            toast("Room changed or host access lost");return;
        }
        db.collection("live_rooms").document(expectedRoom).collection("game_state").document("current")
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(state->{
                if(!currentVoteRoom10001(expectedRoom,expectedUid,binding)||!isModerator())return;
                Long round=state.getLong("roundId");
                if(!state.exists()||!"vote".equals(state.getString("type"))
                    ||!"active".equals(state.getString("status"))||round==null){
                    toast("No active vote to close");return;
                }
                closeVoteRound10003(expectedRoom,expectedUid,binding,round.longValue());
            }).addOnFailureListener(e->{
                if(currentVoteRoom10001(expectedRoom,expectedUid,binding))toast("Cannot verify vote • try again");
            });
    }

    private void freeVote364(){
        if(!cloudRoom||db==null||user==null){localVotePanel();return;}
        if(!isModerator()){submitCurrentVote();return;}
        final String panelRoom10004=roomId,panelUid10004=user.getUid();
        final int panelBinding10004=roomListenerGeneration982;
        String current="vote".equals(activeGameType)&&activeGameRound>0?"Current: "+activeGamePrompt:"No active vote";
        new AlertDialog.Builder(this).setTitle("💌 Room Vote • "+current)
            .setItems(new String[]{"Start new vote","Vote now","View results","Close active vote"},(d,w)->{
                if(!currentVoteRoom10001(panelRoom10004,panelUid10004,panelBinding10004)){
                    toast("Room changed • open the vote menu again");return;
                }
                if(w==0)startNewVoteDialog();
                else if(w==1)submitCurrentVote();
                else if(w==2)showVoteResults();
                else closeVoteFromPanel10004(panelRoom10004,panelUid10004,panelBinding10004);
            }).setNegativeButton("Close",null).show();
    }

    private TextView toolTile(String icon,String label,Runnable action){
        android.text.SpannableString title=new android.text.SpannableString(icon+"\n\n"+label);
        title.setSpan(new android.text.style.AbsoluteSizeSpan(24,true),0,icon.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView t=tv("",10,Color.WHITE,false);t.setText(title);t.setGravity(Gravity.CENTER);t.setBackground(bg(0x123f3d53,16));t.setOnClickListener(v->KingSafe.run(this,"ui-action",action));t.setPadding(dp(2),dp(6),dp(2),dp(6));t.setContentDescription(label);return t;
    }
    private void privateChatDialog(){
        if(!cloudRoom||!memberSeen||user==null){toast("Join a live room to message members");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        String self=user.getUid();
        List<String> ids=new ArrayList<>(),names=new ArrayList<>(),labels=new ArrayList<>();
        for(String name:memberNames){
            String uid=memberUids.get(name);
            if(uid==null||uid.isEmpty()||self.equals(uid)||ids.contains(uid))continue;
            String role=uid.equals(ownerUid)?"Host":seatUids.containsValue(uid)?"Speaker":"Listener";
            ids.add(uid);names.add(name);labels.add(name+"   ·   "+role);
        }
        AlertDialog.Builder picker=new AlertDialog.Builder(this).setTitle("Private chat");
        if(ids.isEmpty())picker.setMessage("When another member joins, you can message them here.");
        else picker.setItems(labels.toArray(new String[0]),(dialog,which)->{
            String id=ids.get(which);
            if(!activeActionVisit187(visit)||!memberUids.containsValue(id)){toast("This member has left the room");return;}
            openPrivateChat(id,names.get(which));
        });
        picker.setNegativeButton("Close",null).show();
    }
    private void openPrivateChat(String uid,String name){
        if(uid==null||uid.trim().isEmpty()||user==null||uid.equals(user.getUid())){toast("Choose another member to chat");return;}
        if(name==null||name.trim().isEmpty())name="KING User";
        Intent i=new Intent(this,ChatActivity.class);i.putExtra("peerName",name);i.putExtra("peerUid",uid==null?"":uid);startActivity(i);
    }
    private void showReactionEffect(String emoji){
        final TextView banner=reactionBanner;if(banner==null||partyUiDead())return;
        try{
            final int serial10006=claimBanner10006(banner);
            final int binding10006=roomListenerGeneration982;
            banner.setVisibility(View.VISIBLE);
            banner.setText((emoji==null?"✨":emoji)+"   "+safeName());
            banner.postDelayed(()->{
                if(!currentBanner10006(banner,serial10006,binding10006))return;
                try{banner.animate().alpha(0f).setDuration(500).withEndAction(()->{
                    if(currentBanner10006(banner,serial10006,binding10006)){
                        banner.setVisibility(View.GONE);banner.setAlpha(1f);banner.setTranslationX(0f);
                    }}).start();}
                catch(Exception e){android.util.Log.e("KINGPlusParty","Reaction animation failed",e);}
            },1400);
        }catch(Exception e){android.util.Log.e("KINGPlusParty","Reaction effect failed",e);}
    }
    private String currentEntranceEffect(){
        return getSharedPreferences("MainActivity",MODE_PRIVATE).getBoolean("me_show_entrance_effects",true)
            ?KingCosmetics.effect(this):"None";
    }

    private void showEntranceEffect(String name){
        LevelSystem.Snapshot level=LevelSystem.read(this);
        if(!getSharedPreferences("MainActivity",MODE_PRIVATE).getBoolean("me_show_entrance_effects",true))return;
        showRankEntry229(user==null?null:user.getUid(),name,level.level,currentEntranceEffect(),KingCosmetics.frame(this));
    }

    private void showRankEntry229(String actor,String name,int level,String effect,String frame){
        if("Entry disabled".equals(effect))return;
        // Resolve the same public choice for the entrant and all current viewers.
        // A missing banner does not imply the guest also removed their ride.
        if(!cloudRoom||user==null||db==null||!KingDocumentId10036.valid(actor)){showRankEntryWithRide239(actor,name,level,effect,frame,"None");return;}
        final String room=roomId,viewer=user.getUid();final int visit=presenceGeneration967;final boolean[] done={false};
        Runnable fallback=()->{
            if(done[0]||!isActivePresence967(room,viewer,visit))return;
            done[0]=true;
            String selectedEffect=KingPublicStyle323.allowed(KingPublicStyle323.ENTRY,effect)?effect:"Welcome Sparkle";
            String selectedFrame=KingPublicStyle323.allowed(KingPublicStyle323.FRAME,frame)?frame:"Minimal Frame";
            showRankEntryWithRide239(actor,name,level,KingCosmetics.cleanEntry329(KingPublicStyle323.allowed(KingPublicStyle323.ENTRY,effect)?effect:entries323.getOrDefault(actor,selectedEffect)),
                    verifiedFrames241.getOrDefault(actor,selectedFrame),"None");
        };
        partyJoinHandler977.postDelayed(fallback,4200);
        db.collection("public_profiles").document(actor).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
            if(done[0]||!isActivePresence967(room,viewer,visit))return;
            if(!doc.exists()||doc.getMetadata().hasPendingWrites()||doc.getMetadata().isFromCache()){fallback.run();return;}
            done[0]=true;String fx=KingPublicStyle323.read(doc,KingPublicStyle323.ENTRY),fr=KingWear316.selected(doc);
            if(viewer.equals(actor)){
                KingPublicStyle323.restore(this,doc);
                if(!doc.contains("displayEntry323")&&!doc.contains("entranceEffect"))fx=currentEntranceEffect();fr=KingCosmetics.frame(this);
            }
            // A stale local None must not mask a saved video on another device.
            if(!viewer.equals(actor))fx=KingPublicStyle323.read(doc,KingPublicStyle323.ENTRY);
            showRankEntryWithRide239(actor,name,level,KingCosmetics.cleanEntry329(fx),fr==null?"Minimal Frame":fr,"None");
        }).addOnFailureListener(err->fallback.run());
    }
    private void showRankEntryWithRide239(String actor,String name,int level,String effect,String frame,String ride){
        if(KingWolf333.KEY.equals(effect)){
            showEntranceEffect730(name,level,0,effect,frame,ride);
            return;
        }
        if(KingWolf333.video(ride)||KingEntryTile326.animated(effect)||KingCosmetics.svipItem(ride,"Ride")>0||!cloudRoom||user==null||db==null||!KingDocumentId10036.valid(actor)||chatVerifiedVip199.containsKey(actor)){
            showEntranceEffect730(name,level,cloudRoom?roomTier235(actor,chatVerifiedVip199.getOrDefault(actor,0)):0,effect,frame,ride);
            return;
        }
        final String room=roomId,viewer=user.getUid();
        final int visit=presenceGeneration967;
        // Do not delay room access for a badge. Ignore late answers after fallback or a room switch.
        final boolean[] played={false};
        java.util.function.IntConsumer play=tier->{
            if(played[0]||!isActivePresence967(room,viewer,visit))return;
            played[0]=true;
            showEntranceEffect730(name,level,roomTier235(actor,tier),effect,frame,ride);
        };
        partyJoinHandler977.postDelayed(()->play.accept(chatVerifiedVip199.getOrDefault(actor,0)),950);
        db.collection("king_public_prestige").document(actor).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(doc->{
                if(played[0]||doc.getMetadata().hasPendingWrites()||doc.getMetadata().isFromCache())return;
                Object v=doc.get("vipLevel"),n=doc.get("nobleLevel"),total=doc.get("rechargeTotal");
                if(v instanceof Long&&n instanceof Long&&total instanceof Long&&(long)v>=0&&(long)v<=50&&
                   (long)n>=0&&(long)n<=10&&KingPrestigeIdentity9988.allowedVerifiedPublic(((Long)v).intValue(),((Long)n).intValue(),(Long)total))
                    play.accept(((Long)v).intValue());
                else play.accept(0);
            }).addOnFailureListener(error->play.accept(0));
    }

    private final java.util.ArrayDeque<Runnable> arrivals329=new java.util.ArrayDeque<>();
    private KingEntranceView playing329;
    private FrameLayout stage329;
    private void resetArrivals329(){
        arrivals329.clear();
        KingEntranceView old=playing329;
        playing329=null;
        if(old!=null&&old.getParent() instanceof FrameLayout)((FrameLayout)old.getParent()).removeView(old);
        stage329=null;
    }
    private void playNext329(){
        if(playing329!=null||arrivals329.isEmpty())return;
        if(partyUiDead()||!partyVisualForeground995||stage329==null||stage329!=liveEmojiStageV530){
            resetArrivals329();return;
        }
        if(!stage329.isAttachedToWindow()||stage329.getWidth()<1||stage329.getHeight()<1){
            if(android.os.SystemClock.uptimeMillis()<waitUntil337)partyJoinHandler977.postDelayed(this::playNext329,60);
            else resetArrivals329();
            return;
        }
        arrivals329.removeFirst().run();
    }
    private long waitUntil337;
    private void queueArrival329(String name,String effect,String frame,String ride){
        final FrameLayout stage=liveEmojiStageV530;
        if(stage329!=stage)resetArrivals329();
        stage329=stage;waitUntil337=android.os.SystemClock.uptimeMillis()+5000;
        final int visit=presenceGeneration967;
        arrivals329.addLast(()->{
            if(visit!=presenceGeneration967){resetArrivals329();return;}
            try{
                KingEntranceView fx=new KingEntranceView(this,name,effect,frame,ride);
                playing329=fx;
                stage.addView(fx,new FrameLayout.LayoutParams(-1,-1));
                Runnable finish=()->{
                    if(playing329!=fx)return;
                    playing329=null;
                    if(fx.getParent()==stage)stage.removeView(fx);
                    stage.post(this::playNext329);
                };
                fx.start(finish);
                stage.postDelayed(finish,6500);
            }catch(RuntimeException failed){
                if(playing329!=null&&playing329.getParent()==stage)stage.removeView(playing329);
                playing329=null;
                android.util.Log.w("KINGPlusParty","Arrival unavailable",failed);
                stage.post(this::playNext329);
            }
        });
        playNext329();
    }

    private void showEntranceEffect730(String name,int level,int vip,String effect,String frame,String ignoredRide){
        final String ride="None";
        if(KingWolf333.KEY.equals(effect))effect=KingWelcomeGif294.ENTRY;
        if(partyUiDead()||!partyVisualForeground995||("None".equals(effect)&&!KingWolf333.video(ride)&&KingCosmetics.svipItem(ride,"Ride")==0)||liveEmojiStageV530==null)return;
        loadRoomPersonalSettings();
        if(!skipEntranceSound)KingSoundFx.join(this);
        if(!skipEntranceVibration)
            liveEmojiStageV530.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK);
        if(skipEntranceVisuals)return;
        if(KingWolf333.video(ride)||KingEntryTile326.animated(effect)||KingCosmetics.svipItem(ride,"Ride")>0){
            queueArrival329(name,effect,frame,ride);return;
        }
        try{KingEntranceView fx=new KingEntranceView(this,name,effect,frame,ride);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-1);liveEmojiStageV530.addView(fx,lp);fx.start(()->{try{if(liveEmojiStageV530!=null&&fx.getParent()==liveEmojiStageV530)liveEmojiStageV530.removeView(fx);}catch(Exception ignored){}});}catch(Exception e){android.util.Log.e("KINGPlusParty","Entrance overlay failed",e);}
        if(reactionBanner==null||partyUiDead())return;try{final TextView entranceBanner10006=reactionBanner;
        final int entranceSerial10006=claimBanner10006(entranceBanner10006);
        final int entranceBinding10006=roomListenerGeneration982;
        int rank228=KingTrim228.rank(level,vip);
        String badge=(vip>0?"  ·  VIP "+vip:"")+(level>0?"  ·  Lv."+level:"");
        String guest=name==null||name.trim().isEmpty()?"Guest":name.trim();
        if(guest.codePointCount(0,guest.length())>20)guest=guest.substring(0,guest.offsetByCodePoints(0,19))+"…";
        reactionBanner.setText(royalArrival287(guest));
        reactionBanner.setTextSize(14);
        reactionBanner.setTextColor(0xffffefc9);
        reactionBanner.setAlpha(1f);
        reactionBanner.setVisibility(View.VISIBLE);
        reactionBanner.setBackground(rank228==0?
            royalNeon9924(0xff0c4042,0xff091825,0xffe1b764,18):
            KingTrim228.panel(rank228,getResources().getDisplayMetrics().density,true));
        reactionBanner.setTranslationY(-dp(60));
        reactionBanner.animate().translationY(0).setDuration(360).start();
        reactionBanner.postDelayed(()->{
            if(!currentBanner10006(entranceBanner10006,entranceSerial10006,entranceBinding10006))return;
            entranceBanner10006.animate().translationY(-dp(40)).alpha(0f).setDuration(480).withEndAction(()->{
                if(currentBanner10006(entranceBanner10006,entranceSerial10006,entranceBinding10006)){
                    entranceBanner10006.setTranslationY(0);entranceBanner10006.setVisibility(View.GONE);
                    entranceBanner10006.setAlpha(1f);entranceBanner10006.setTextSize(42);
                    entranceBanner10006.setBackground(bg(0x663c1f58,30));
                }}).start();
        },2100);}catch(Exception e){android.util.Log.e("KINGPlusParty","Entrance banner failed",e);}
    }
    private final java.util.ArrayDeque<Runnable> pendingSentGiftEffects=new java.util.ArrayDeque<>();

    private void showGiftEffect(String actor,String target,String gift,String icon,long qty,long value,String recipientUid){
        if(partyUiDead()||!partyVisualForeground995||liveEmojiStageV530==null)return;
        if(giftFxActive971>=3){
            if(pendingSentGiftEffects.size()<KingGiftDeliveryQueue9944.LIMIT)
                pendingSentGiftEffects.addLast(()->showGiftEffectConfirmed9944(actor,target,gift,icon,qty,value,recipientUid,null));
            return;
        }
        showGiftEffectConfirmed9944(actor,target,gift,icon,qty,value,recipientUid,null);
    }
    /** true only when a visible GiftBurstView has actually been started. */
    private boolean showGiftEffectConfirmed9944(String actor,String target,String gift,
                              String icon,long qty,long value,String recipientUid,Runnable afterVisualComplete9944){
        return showGiftEffectConfirmed9944(actor,target,gift,icon,qty,value,recipientUid,null,afterVisualComplete9944);
    }
    private boolean showGiftEffectConfirmed9944(String actor,String target,String gift,String icon,long qty,long value,String recipientUid,String rewardBanner,Runnable afterVisualComplete9944){
        if(partyUiDead()||!partyVisualForeground995||liveEmojiStageV530==null
           ||giftFxActive971>=3)return false;
        boolean started9944=false;
        String a=(actor==null||actor.isEmpty())?"User":actor;String t=(target==null||target.isEmpty())?"Host":target;String g=(gift==null||gift.isEmpty())?"Gift":gift;String ic=(icon==null||icon.isEmpty())?"🎁":icon;
        long now=System.currentTimeMillis();if(a.equals(lastGiftActor720)&&g.equals(lastGiftName720)&&now-lastGiftAt720<7000)giftCombo720++;else giftCombo720=1;lastGiftActor720=a;lastGiftName720=g;lastGiftAt720=now;
        long total=Math.max(0,value);int accent=total>=50000?0xffff2fa6:total>=10000?0xffffc13a:total>=2500?0xff38c8ff:0xff9a67ff;
        String sub=a+" → "+t+" • x"+Math.max(1,qty)+(total<=0?" • FREE":" • 💎"+compactNumber(total));
        if(!partyUiDead()&&liveEmojiStageV530.getParent()!=null&&giftFxActive971<3){
            GiftBurstView fx=null;
            boolean acquiredSlot183=false;
            final FrameLayout effectStage183=liveEmojiStageV530;
            try{
                fx=new GiftBurstView(this,g,ic,g+(giftCombo720>1?" ×"+giftCombo720:""),sub,accent,total);
                fx.setRewardBanner(rewardBanner);
                FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-1);
                View recipientAvatar=roomGiftFilterAvatar(recipientUid);
                if(recipientAvatar!=null&&recipientAvatar.isShown()&&recipientAvatar.getWidth()>0){
                    int[] seat=new int[2],stage=new int[2];
                    recipientAvatar.getLocationOnScreen(seat);
                    liveEmojiStageV530.getLocationOnScreen(stage);
                    fx.setSeatDestination(seat[0]-stage[0]+recipientAvatar.getWidth()/2f,
                        seat[1]-stage[1]+recipientAvatar.getHeight()/2f);
                }
                liveEmojiStageV530.addView(fx,lp);
                giftFxActive971++;acquiredSlot183=true;
                final GiftBurstView startedView9944=fx;
                long duration=total>=50000?4300:total>=10000?3600:2900;
                fx.start(()->{
                    if(liveEmojiStageV530!=effectStage183||startedView9944.getParent()!=effectStage183)return;
                    giftFxActive971=Math.max(0,giftFxActive971-1);
                    try{if(liveEmojiStageV530!=null
                       &&startedView9944.getParent()==liveEmojiStageV530)
                       liveEmojiStageV530.removeView(startedView9944);}
                    catch(Exception ignored){}
                    if(afterVisualComplete9944!=null)afterVisualComplete9944.run();
                    else drainPendingGifts9944();
                    while(!partyUiDead()&&partyVisualForeground995&&giftFxActive971<3&&!pendingSentGiftEffects.isEmpty())
                        pendingSentGiftEffects.removeFirst().run();
                },duration);
                KingGiftSound993.play(this,gift);
                started9944=true;
            }catch(Exception e){
                if(fx!=null&&fx.getParent()==liveEmojiStageV530)
                    liveEmojiStageV530.removeView(fx);
                if(acquiredSlot183)giftFxActive971=Math.max(0,giftFxActive971-1);
                android.util.Log.e("KINGPlusParty","Gift burst failed",e);
            }
        }
        return started9944;
    }
    private void refreshSupporters(com.google.firebase.firestore.QuerySnapshot snap){
        if(snap==null)return;Map<String,Long> score=new HashMap<>();long totalGift=0;long activity=Math.max(1,snap.size());
        for(DocumentSnapshot d:snap.getDocuments())if("gift".equals(d.getString("type"))){String n=str(d,"actorName","User");Long raw=d.getLong("giftValue");long v=raw==null?0L:Math.max(0L,raw);totalGift+=v;
            if(v>0)score.put(n,score.containsKey(n)?score.get(n)+v:v);}
        int roomLv=(int)Math.min(99,1+(activity/12)+(totalGift/25000));int heartLv=(int)Math.min(99,1+(totalGift/10000));String compact=shortId();if(compact.length()>2)compact=compact.substring(compact.length()-2);
        if(roomLevelLabel!=null)roomLevelLabel.setText("🔷 Lv."+roomLv+" • No."+compact);if(heartLevelLabel!=null)heartLevelLabel.setText("💗 Heart Lv."+heartLv);
        if(supporterLabel==null)return;List<Map.Entry<String,Long>> list=new ArrayList<>(score.entrySet());java.util.Collections.sort(list,(a,b)->Long.compare(b.getValue(),a.getValue()));
        if(list.isEmpty()){supporterLabel.setText("🏆 Paid supporters • no verified diamond gifts (FREE gifts cost 0)");return;}
        StringBuilder out=new StringBuilder("🏆 Top supporters  ");int max=Math.min(3,list.size());for(int i=0;i<max;i++){if(i>0)out.append("   ");out.append(i==0?"🥇":i==1?"🥈":"🥉").append(' ').append(list.get(i).getKey()).append(" • ").append(list.get(i).getValue());}supporterLabel.setText(out.toString());
    }
    private String giftIconFor(String gift){
        if(gift==null)return "🎁";for(int i=0;i<giftNames.length;i++)if(gift.equals(giftNames[i]))return giftIcons[i];return "🎁";
    }
    private void activityCenterPanel(){activityCenterPanel("Templates");}

    private void activityCenterPanel(String selected){
        final KingPartyActionVisit187 origin358=captureActionVisit187();
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(10),dp(12),dp(14));root.setBackgroundColor(0xff242333);
        final AlertDialog[] sheet={null};
        LinearLayout tabs=new LinearLayout(this);
        String[] tabNames={"Templates","Events","Games","Privileges"};
        for(String tab:tabNames){TextView t=tv(tab,13,tab.equals(selected)?0xffffd21c:0xff9f9aa8,true);t.setSelected(tab.equals(selected));t.setGravity(Gravity.CENTER);t.setOnClickListener(v->{if(tab.equals(selected)||!activeActionVisit187(origin358))return;if(sheet[0]!=null)sheet[0].dismiss();activityCenterPanel(tab);});tabs.addView(t,new LinearLayout.LayoutParams(0,dp(48),1));}
        root.addView(tabs,new LinearLayout.LayoutParams(-1,dp(50)));
        ScrollView sc=new ScrollView(this);LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        if("Templates".equals(selected)){
            body.addView(tv("Interaction",15,Color.WHITE,true),new LinearLayout.LayoutParams(-1,dp(40)));
            addActivityTiles(body,new String[]{"💬","💘","💞","🎊"},new String[]{"Chat room","Pick Me!","Coupling","Ceremony"},true,sheet);
        }else if("Games".equals(selected)){
            addActivityTiles(body,new String[]{"🎲","◉","♟","💎"},new String[]{"Ludo","Carrom","Chess","Diamond Hunt"},false,sheet);
        }else if("Events".equals(selected)){
            addActivityTiles(body,new String[]{"💞","🍒","🏆"},new String[]{"Relationship","Crazy Fruits","Divine Tower Treasure Hunt"},false,sheet);
            addActivityTiles(body,new String[]{"📅","🔔"},new String[]{"Calendar Settings","Event Notifications"},false,sheet);
        }else{
            addActivityTiles(body,new String[]{"💗","🎁"},new String[]{"Couple","Gift Wall"},false,sheet);
        }
        AlertDialog dialog=new AlertDialog.Builder(this).setView(root).create();sheet[0]=dialog;
        dialog.setOnShowListener(v->{android.view.Window w=dialog.getWindow();if(w!=null){w.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.52f));w.clearFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setGravity(Gravity.BOTTOM);w.setBackgroundDrawable(bg(0xff242333,24));}});
        dialog.show();
    }

    private void addActivityTiles(LinearLayout body,String[] icons,String[] labels,boolean template,AlertDialog[] sheet){
        final KingPartyActionVisit187 tileVisit358=captureActionVisit187();
        int index=0;
        while(index<labels.length){
            LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);
            for(int c=0;c<Math.min(4,labels.length);c++){
                if(index>=labels.length){row.addView(new View(this),new LinearLayout.LayoutParams(0,dp(108),1));continue;}
                final String name=labels[index];final String icon=icons[index];
                TextView tile=toolTile(icon,name,()->{if(sheet[0]!=null)sheet[0].dismiss();if(!activeActionVisit187(tileVisit358))return;if(template)startRoomTemplate(name);else runRoomEvent(name);});
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(108),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,lp);index++;
            }
            body.addView(row,new LinearLayout.LayoutParams(-1,dp(114)));
        }
    }

    private void startRoomTemplate(String name){
        if("Pick Me!".equals(name)&&pickMode347()){pick347();return;}
        if(name.contains("(external)")){
            new AlertDialog.Builder(this).setTitle("External game")
                .setMessage("This game is not embedded in KING Plus. Open the playable KING room games instead.")
                .setPositiveButton("KING Games",(d,w)->openRoomGames740()).setNegativeButton("Close",null).show();return;
        }
        if(cloudRoom&&!isModerator()){toast("Host/co-host selects the room template");return;}
        if(cloudRoom){
            if(db==null||user==null||roomId==null||!memberSeen){toast("Join a live room first");return;}
            final KingPartyActionVisit187 visit=captureActionVisit187();
            final String room=roomId,uid=user.getUid();
            Map<String,Object> t=new HashMap<>();t.put("name",name);t.put("round347",java.util.UUID.randomUUID().toString());t.put("active",true);t.put("actorUid",uid);t.put("actorName",safeName());t.put("updatedAt",FieldValue.serverTimestamp());
            saveTemplate347(room,uid,name,t)
                .addOnSuccessListener(done->{if(activeActionVisit187(visit)&&isModerator()){finishRoomTemplate215(name);}})
                .addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Template save failed: "+msg(e));});
            return;
        }
        finishRoomTemplate215(name);
    }
    // The two featured seats and two rows of four use the existing 10-seat layout.
    // Never shrink a room over an occupied seat when the round ends.
    private com.google.android.gms.tasks.Task<Void> saveTemplate347(String id,String actor,String name,Map<String,Object> values){
        DocumentReference room=db.collection("live_rooms").document(id);
        DocumentReference template=room.collection("room_templates").document("current");
        return db.runTransaction(tx->{
            DocumentSnapshot live=tx.get(room),previous=tx.get(template);
            if(!live.exists()||Boolean.TRUE.equals(live.get("closed")))throw new IllegalStateException("Room ended");
            Map<String,Object> data=new HashMap<>(values);
            boolean host=actor.equals(live.get("ownerUid"));
            Long capacity=live.getLong("maxSeats");
            if(Boolean.TRUE.equals(previous.get("restoreEight"))&&Long.valueOf(10).equals(capacity))
                data.put("restoreEight",true);
            if("Pick Me!".equals(name)&&host&&(capacity==null||capacity==8L)){
                data.put("restoreEight",true);
                tx.update(room,"maxSeats",10,"updatedAt",FieldValue.serverTimestamp());
            }else if(host&&Boolean.TRUE.equals(previous.get("restoreEight"))&&Long.valueOf(10).equals(capacity)
                &&!"Pick Me!".equals(name)&&!tx.get(room.collection("seats").document("9")).exists()
                &&!tx.get(room.collection("seats").document("10")).exists()){
                data.remove("restoreEight");
                tx.update(room,"maxSeats",8,"updatedAt",FieldValue.serverTimestamp());
            }
            tx.set(template,data);
            return null;
        });
    }
    private void finishRoomTemplate215(String name){
        activeRoomTemplate=name;
        addEvent("template",safeName()+" started "+name+" 🎉");
        if("Pick Me!".equals(name)||"Chat room".equals(name)){rebuildSeats();return;}
        if("Ceremony".equals(name)){rebuildSeats();return;}
        if("Coupling".equals(name)){rebuildSeats();relationshipEvent();return;}
        if("Draw & Guess".equals(name)){openRoomGames740("Draw & Guess");return;}
        if("Bingo".equals(name)){openRoomGames740("Bingo");return;}
        if(name.contains("Ludo")){openRoomGames740("Ludo");return;}
        if(name.contains("Dominoes")){openRoomGames740("Domino Match");return;}
        if(name.contains("SHEEP")){openRoomGames740("Live Sheep Sprint");return;}
        if(name.contains("Mobile Legends")||name.contains("PUBG")||name.contains("Free Fire")){
            new AlertDialog.Builder(this).setTitle("Game not embedded")
                .setMessage("This third-party title is not inside KING Plus. Choose one of the KING games that is actually playable in this Party Room.")
                .setPositiveButton("Open KING Room Games",(d,w)->openRoomGames740())
                .setNegativeButton("Close",null).show();return;}
        new AlertDialog.Builder(this).setTitle(name).setMessage("Template is active in this room. Members can chat, take seats, send gifts and join room activities.").setPositiveButton("OK",null).show();
    }

    private void watchCP236(String room,String uid,int visit,int binding){
        DocumentReference cp=db.collection("cp_private").document(uid);
        cpWatch236=cp.addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(d,e)->{
            if(!activeRoomCallback982(room,uid,visit,binding))return;
            partner236=e==null&&d!=null&&!d.getMetadata().isFromCache()&&!d.getMetadata().hasPendingWrites()?d.getString("partner"):null;
            if(giftShopDialog!=null&&giftShopDialog.isShowing())rebuildGiftGrid();
        });
        linksWatch236=cp.collection("links").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,e)->{
            if(!activeRoomCallback982(room,uid,visit,binding))return;
            cpRanks236.clear();
            if(e==null&&snap!=null&&!snap.getMetadata().isFromCache()){
                int requests=0;
                for(DocumentSnapshot d:snap){
                    if("active".equals(d.getString("status"))){
                        int r=(d.getLong("level").intValue()-1)*3+d.getLong("stage").intValue();
                        cpRanks236.put(d.getString("peer"),r);
                        cpRanks236.put(uid,Math.max(r,cpRanks236.getOrDefault(uid,0)));
                    }else if(!uid.equals(d.getString("sender"))&&d.getLong("expires")>System.currentTimeMillis())requests++;
                }
                if(requests>0)toast("Pick Me · "+requests+" CP request(s)");
            }
            rebuildSeats();refreshChatIdentities197();
        });
    }
    private void pickMePanel940(){
        if(!cloudRoom||user==null||!memberSeen||roomId==null){toast("Join a live room to pick a partner");return;}
        new KingCP236(this,roomId).show();
    }

    private void eventsPanel(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(8),dp(12),dp(10));root.setBackgroundColor(0xff242333);
        TextView title=tv("Events • Activities",21,Color.WHITE,true);root.addView(title);
        String[] names={"Ludo","Carrom","Chess","Diamond Hunt"};
        String[] icons={"🎲","◉","♟","💎"};
        LinearLayout row=null;int col=0;
        for(int i=0;i<names.length;i++){if(row==null||col==4){row=new LinearLayout(this);row.setGravity(Gravity.CENTER);root.addView(row,new LinearLayout.LayoutParams(-1,dp(112)));col=0;}final String name=names[i];TextView tile=toolTile(icons[i],name,()->runRoomEvent(name));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(104),1);p.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(tile,p);col++;}
        new AlertDialog.Builder(this).setView(root).setNegativeButton("Close",null).show();
    }
    private String eventKey363(String type){
        return "event363."+android.net.Uri.encode(user==null?"":user.getUid())+"/"+android.net.Uri.encode(roomId==null?"":roomId)+"/"+type;
    }
    private boolean eventEnabled363(String type){return prefs==null||prefs.getBoolean(eventKey363(type),true);}
    private void eventSettings363(){
        final KingPartyActionVisit187 visit=captureActionVisit187();
        String[] keys={"games","votes","entries","reactions"};
        boolean[] enabled=new boolean[keys.length];
        for(int i=0;i<keys.length;i++)enabled[i]=eventEnabled363(keys[i]);
        new AlertDialog.Builder(this).setTitle("In-room notifications")
            .setMultiChoiceItems(new String[]{"Game banners","Vote banners","Member entry effects","Reaction effects"},enabled,(dialog,i,b)->enabled[i]=b)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",(dialog,i)->{
                if(!activeActionVisit187(visit))return;
                SharedPreferences.Editor edit=prefs.edit();
                for(int n=0;n<keys.length;n++)edit.putBoolean(eventKey363(keys[n]),enabled[n]);
                edit.apply();toast("Saved for this room on this device");
            }).show();
    }
    private void runRoomEvent(String name){
        if("Calendar Settings".equals(name)){calendar251();return;}
        if("Event Notifications".equals(name)){eventSettings363();return;}
        if("Divine Tower Treasure Hunt".equals(name)){round364("tower");return;}
        if("Ludo".equals(name)||"Chess".equals(name)||"Carrom".equals(name)){openRoomGames740(name);return;}
        if("KING Hunt".equals(name)||"Diamond Hunt".equals(name)){
            if(!cloudRoom||user==null||!memberSeen||roomId==null){toast("Join a live Party first");return;}
            final String huntRoom=roomId;
            final KingPartyActionVisit187 huntVisit=captureActionVisit187();
            new KingHuntPanel250(this,huntRoom,()->activeActionVisit187(huntVisit)).show();return;
        }
        if("PK Battle".equals(name)){pkBattle();return;}
        if("Relationship".equals(name)){relationshipEvent();return;}
        if("Crazy Fruits".equals(name)){round364("fruit");return;}
        if("Lucky Slot".equals(name)){openRoomGames740("Slot Clash");return;}
        if("Chicken Run".equals(name)){openRoomGames740("Live Sheep Sprint");return;}
        if("Animal PK".equals(name)){openRoomGames740("Crazy Zoo");return;}

        if("Treasure Hunt".equals(name)){openRoomGames740("Treasure Hunt");return;}
        if("Room Quiz".equals(name)){roomQuizEvent();return;}
        if("Magic Lamp".equals(name)){simplePrizeEvent("🪄 Magic Lamp",new String[]{"✨ Wish granted","💎 Treasure sparkle","👑 Royal challenge","🌹 Send a rose"});return;}
        if("KING Tap Sprint".equals(name)||"Forza Motorsport".equals(name)){simpleRaceEvent();return;}
        if("Candy Legend".equals(name)){simplePrizeEvent("🍬 Candy Legend",new String[]{"🍬 Sweet win","🍭 Bonus round","⭐ Star candy","🎁 Candy gift challenge"});return;}
        if("Couple".equals(name)){openCommunityHub700("Relationship");return;}
        if("Gift Wall".equals(name)){giftWall620();return;}
        if("My Privilege Pack".equals(name)){openDeepFlow810("privilege_pack");return;}
        toast(name);
    }
    private void relationshipEvent(){pickMePanel940();}
    private void roomQuizEvent(){
        if(!cloudRoom||db==null||user==null||!memberSeen){toast("Room Quiz needs a joined live Firebase Party");return;}
        if(isModerator()){
            if("vote".equals(activeGameType)&&activeGameRound>0){votePanel();return;}
            startRoomQuizDialog10101();
        }else submitCurrentVote();
    }
    private void startRoomQuizDialog10101(){
        if(!canStartRoomGame("Room Quiz"))return;
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(8),0,dp(8),0);
        EditText question=new EditText(this);question.setSingleLine(true);question.setText("Which control opens the room tools?");question.setHint("Quiz question");form.addView(question);
        EditText[] answers=new EditText[4];String[] defaults={"＋ Tools button","Back button","Room title","Heart badge"};
        for(int i=0;i<answers.length;i++){answers[i]=new EditText(this);answers[i].setSingleLine(true);answers[i].setHint("Answer "+(i+1));answers[i].setText(defaults[i]);form.addView(answers[i]);}
        new AlertDialog.Builder(this).setTitle("❓ Start live Room Quiz").setMessage("Room members answer the same question. Results show a shared tally; no coins, XP or VIP are awarded.").setView(form).setPositiveButton("Start Quiz",(d,w)->{
            if(!cloudRoom||!memberSeen||!isModerator()||db==null||user==null){toast("Host/co-host access changed; reopen Room Quiz");return;}
            String q=question.getText().toString().trim();if(q.isEmpty()||q.length()>120){toast("Enter a question of 1–120 characters");return;}
            ArrayList<String> options=new ArrayList<>();for(EditText answer:answers){String a=answer.getText().toString().trim();if(a.isEmpty()||a.length()>60||options.contains(a)){toast("Enter four different answers, up to 60 characters each");return;}options.add(a);}
            Map<String,Object> extras=new HashMap<>();extras.put("options",options);extras.put("participantUids",new ArrayList<String>());
            publishGameState("vote","❓ Room Quiz: "+q,"",extras);
        }).setNegativeButton("Cancel",null).show();
    }

    private void simplePrizeEvent(String title,String[] prizes){
        String result=prizes[new java.util.Random().nextInt(prizes.length)];addEvent("play",safeName()+" played "+title+" • "+result);
        new AlertDialog.Builder(this).setTitle(title).setMessage(result).setPositiveButton("Play again",(d,w)->simplePrizeEvent(title,prizes)).setNegativeButton("Close",null).show();
    }

    private void simpleRaceEvent(){
        // An actual timed touch game, not the old random winner message.
        // This is a FREE local skill challenge whose result is visible in room events.
        final long[] started={0L};
        final int[] taps={0};
        final boolean[] finished={false};
        final android.os.Handler clock=new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable[] finish={null};
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18),dp(16),dp(18),dp(20));
        panel.setBackgroundColor(0xff1d1835);
        TextView status=tv("Tap START, then race for 8 seconds!",18,Color.WHITE,true);
        status.setGravity(Gravity.CENTER);
        panel.addView(status,new LinearLayout.LayoutParams(-1,dp(84)));
        TextView tap=tv("🏎️ START RACE",24,0xffffdd60,true);
        tap.setGravity(Gravity.CENTER);
        tap.setBackground(bg(0xff423078,20));
        panel.addView(tap,new LinearLayout.LayoutParams(-1,dp(130)));
        final AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle("🏎️ KING Tap Sprint • FREE")
            .setView(panel).setNegativeButton("Close",null).create();
        finish[0]=()->{
            if(finished[0]||!dialog.isShowing())return;
            finished[0]=true;
            long elapsed=android.os.SystemClock.elapsedRealtime()-started[0];
            int score=KingTapRace9932.score(taps[0],elapsed);
            tap.setText("🏁 "+score+" points");
            status.setText("Finished • "+taps[0]+" taps in 8 seconds\nNo Coins or Diamonds awarded");
            addEvent("play",safeName()+" finished KING Tap Sprint • "+score+" skill points (FREE)");
        };
        tap.setOnClickListener(v->{
            if(finished[0])return;
            if(started[0]==0){
                started[0]=android.os.SystemClock.elapsedRealtime();
                clock.postDelayed(finish[0],KingTapRace9932.DURATION_MS);
            }
            long elapsed=android.os.SystemClock.elapsedRealtime()-started[0];
            if(elapsed>=KingTapRace9932.DURATION_MS){finish[0].run();return;}
            taps[0]++;
            tap.setText("🏎️ TAP FASTER! • "+taps[0]);
            status.setText("⏱ "+Math.max(1,(KingTapRace9932.DURATION_MS-elapsed+999)/1000)+"s remaining");
        });
        dialog.setOnDismissListener(d->clock.removeCallbacks(finish[0]));
        dialog.show();
    }

    private void addQuickMessageStrip(LinearLayout host){
        HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        final String room185=roomId,uid185=user==null?null:user.getUid();final int visit185=presenceGeneration967;
        String[] q={"Nice to meet everyone!","😂😂😂😂😂","Hi","Nice","Welcome","Good morning"};
        for(String text:q){TextView chip=tv(text,11,0xff403a46,true);chip.setGravity(Gravity.CENTER);chip.setBackground(bg(0xfff7f7fb,18));chip.setOnClickListener(v->sendQuickChat185(text,room185,uid185,visit185));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(34));lp.setMargins(dp(3),dp(2),dp(3),dp(2));row.addView(chip,lp);}
        hsv.addView(row);host.addView(hsv,new LinearLayout.LayoutParams(-1,dp(40)));
    }

    private void seatLayoutPanel(){
        if(!isOwner()){roomSeatPanel();return;}
        final String expectedRoom=roomId;
        final String expectedUid=user==null?null:user.getUid();
        final int visit=presenceGeneration967;
        final boolean live=cloudRoom;
        int[] capacities={8,10,12,16};
        int[] selected={maxSeats==16?3:maxSeats==12?2:maxSeats==10?1:0};
        android.widget.Switch console=new android.widget.Switch(this);
        console.setText("Host Console");console.setTextColor(Color.WHITE);
        console.setChecked(hostConsoleEnabled);console.setVisibility(live?View.VISIBLE:View.GONE);
        LinearLayout sheet=new LinearLayout(this);
        sheet.setOrientation(LinearLayout.VERTICAL);sheet.setPadding(dp(14),dp(12),dp(14),dp(12));
        sheet.setBackground(bg(0xff20202c,16));
        sheet.addView(console,new LinearLayout.LayoutParams(-1,dp(48)));
        LinearLayout choices=new LinearLayout(this);
        choices.setGravity(Gravity.CENTER);
        for(int i=0;i<capacities.length;i++){
            final int index=i;
            TextView choice=tv("",14,Color.WHITE,true);
            String dots=i==1?"● ● ● ● ●":"● ● ● ●";
            choice.setText(dots+"\n"+dots+(i>=2?"\n"+dots:"")+(i==3?"\n"+dots:"")+"\n"+capacities[i]+" seats");
            choice.setGravity(Gravity.CENTER);choice.setContentDescription(capacities[i]+" mic seats");
            LinearLayout.LayoutParams size=new LinearLayout.LayoutParams(0,dp(118),1);
            size.setMargins(dp(3),0,dp(3),0);choices.addView(choice,size);
            choice.setOnClickListener(view->{
                selected[0]=index;
                for(int j=0;j<choices.getChildCount();j++){
                    View item=choices.getChildAt(j);item.setSelected(j==index);
                    item.setBackground(bg(j==index?0xff66532b:0xff353542,12));
                }
            });
        }
        choices.getChildAt(selected[0]).performClick();
        sheet.addView(choices);
        TextView confirm=pill("Confirm",0xffffd736,null);confirm.setTextColor(Color.BLACK);
        sheet.addView(confirm,new LinearLayout.LayoutParams(-1,dp(48)));
        AlertDialog layoutDialog=new AlertDialog.Builder(this).setView(sheet).create();
        confirm.setOnClickListener(view->{
                layoutDialog.dismiss();
                if(live){
                    if(!isActivePresence967(expectedRoom,expectedUid,visit)||!isOwner()){
                        toast("Room changed. Open seat layout again.");
                        return;
                    }
                    saveLiveSeatLayout(expectedRoom,expectedUid,visit,capacities[selected[0]],console.isChecked());
                    return;
                }
                if(cloudRoom||!java.util.Objects.equals(expectedRoom,roomId)||!isOwner())return;
                int capacity=capacities[selected[0]];
                if(seatNames.keySet().stream().anyMatch(seat->seat>capacity)){
                    toast("Move members out of the seats above "+capacity+" first.");
                    return;
                }
                maxSeats=capacity;
                prefs.edit().putInt("maxSeats_"+roomName,capacity).apply();
                rebuildSeats();
            });
        layoutDialog.show();
        android.view.Window window=layoutDialog.getWindow();
        if(window!=null){window.setBackgroundDrawableResource(android.R.color.transparent);window.setGravity(Gravity.BOTTOM);window.setLayout(-1,-2);}
    }

    private void saveLiveSeatLayout(String room,String uid,int visit,int capacity,boolean consoleEnabled){
        DocumentReference ref=db.collection("live_rooms").document(room);
        db.runTransaction(transaction->{
            DocumentSnapshot latest=transaction.get(ref);
            if(!latest.exists()||Boolean.TRUE.equals(latest.getBoolean("closed"))
                ||!uid.equals(latest.getString("ownerUid")))
                throw new IllegalStateException("Room or Host access changed.");
            int oldCapacity=KingPartyLiveSeats9970.capacity(latest.getLong("maxSeats")==null?8:latest.getLong("maxSeats").intValue());
            int oldConsole=KingPartyLiveSeats9970.consoleSeat(oldCapacity);
            int nextConsole=KingPartyLiveSeats9970.consoleSeat(capacity);
            for(int seat=1;seat<=KingPartyLiveSeats9970.MAX_SEAT_ID;seat++){
                boolean oldConsoleOccupied=seat==oldConsole&&(!consoleEnabled||oldConsole!=nextConsole);
                boolean removed=seat>capacity&&(seat!=nextConsole||seat!=oldConsole||!consoleEnabled);
                if(!oldConsoleOccupied&&!removed)continue;
                DocumentSnapshot occupant=transaction.get(ref.collection("seats").document(String.valueOf(seat)));
                if(occupant.exists())throw new IllegalStateException("Move the member out of mic seat "+seat+" first.");
            }
            transaction.update(ref,"maxSeats",capacity,"hostConsoleEnabled",consoleEnabled,"updatedAt",FieldValue.serverTimestamp());
            return null;
        }).addOnSuccessListener(saved->{
            if(isActivePresence967(room,uid,visit)){
                maxSeats=capacity;hostConsoleEnabled=consoleEnabled;rebuildSeats();refreshRoomState();
                toast(capacity+" mic seats enabled.");
            }
        }).addOnFailureListener(error->{
            if(isActivePresence967(room,uid,visit))toast("Could not change seat layout. "+msg(error));
        });
    }

    private AlertDialog statsSheet358;
    private void giftSendingCounterDialog(){giftStats358(false);}
    private void giftStats358(boolean mine){
        String title=mine?"Income":"Gift sending counter";
        if(!cloudRoom||db==null||user==null||!memberSeen){
            new AlertDialog.Builder(this).setTitle(title).setMessage("Join a live room to see gift activity.").setPositiveButton("Close",null).show();return;
        }
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String self=user.getUid();
        if(statsSheet358!=null)statsSheet358.dismiss();
        LinearLayout body=column347();body.setPadding(dp(18),dp(12),dp(18),dp(12));
        TextView total=tv("Connecting…",18,0xffffdb86,true);
        total.setPadding(dp(16),dp(16),dp(16),dp(16));total.setBackground(bg(0xff262039,16));body.addView(total);
        TextView scope=tv("Latest 150 room events",12,0xff625b74,false);
        scope.setPadding(0,dp(12),0,dp(8));body.addView(scope);
        TextView ranking=tv("",15,0xff282436,false);ranking.setLineSpacing(dp(7),1);body.addView(ranking);
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(Color.WHITE);scroll.addView(body);
        final AlertDialog sheet=new AlertDialog.Builder(this).setTitle(title).setView(scroll)
            .setNegativeButton("Close",null).setPositiveButton("Gift history",(d,w)->{if(activeActionVisit187(visit))giftHistoryDialog();})
            .setNeutralButton("Gift shop",(d,w)->{if(activeActionVisit187(visit))giftShopPanel();}).create();
        statsSheet358=sheet;
        ListenerRegistration[] watch={null};
        sheet.setOnDismissListener(d->{if(watch[0]!=null)watch[0].remove();if(statsSheet358==sheet)statsSheet358=null;});
        sheet.show();
        watch[0]=db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING)
            .limit(150).addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,error)->{
                if(!sheet.isShowing()||!activeActionVisit187(visit)){sheet.dismiss();return;}
                if(error!=null||snap==null){total.setText("Unable to load gifts");ranking.setText("Close and reopen to retry.");return;}
                if(snap.getMetadata().isFromCache()){total.setText("Waiting for connection…");ranking.setText("");return;}
                Map<String,Long> counts=new HashMap<>();Map<String,String> names=new HashMap<>();
                long quantity=0,value=0;
                for(DocumentSnapshot e:snap.getDocuments()){
                    if(e.getMetadata().hasPendingWrites()||!"gift".equals(e.get("type"))||(mine&&!self.equals(e.get("targetUid"))))continue;
                    String id=str(e,"actorUid",e.getId());
                    long qty=giftUnits358(e.get("giftQty"));if(qty==0L)continue;
                    quantity+=qty;
                    if(!Boolean.TRUE.equals(e.get("freeGift"))&&e.get("giftValue") instanceof Long)value+=Math.max(0L,e.getLong("giftValue"));
                    counts.put(id,counts.getOrDefault(id,0L)+qty);
                    if(!names.containsKey(id))names.put(id,str(e,"actorName","Member"));
                }
                total.setText((mine?"Gifts received by you":"Gifts sent in this room")+"   "+quantity+"\nGift value   "+value+" diamonds");
                List<String> sorted=new ArrayList<>(counts.keySet());
                java.util.Collections.sort(sorted,(a,b)->{int n=Long.compare(counts.get(b),counts.get(a));return n!=0?n:a.compareTo(b);});
                StringBuilder rows=new StringBuilder();
                int i=0;
                for(String id:sorted)rows.append(++i).append(".   ").append(names.get(id)).append("   × ").append(counts.get(id)).append("\n");
                ranking.setText(sorted.isEmpty()?"No matching gifts in recent activity.":rows.toString());
            });
    }

    private void roomBillboardDialog(){
        String msg=(announcement==null||announcement.trim().isEmpty())?"Welcome to the room":announcement;
        new AlertDialog.Builder(this).setTitle("▣ Billboard").setMessage(msg).setPositiveButton(isModerator()?"Edit":"OK",(d,w)->{if(isModerator())editAnnouncement();}).setNeutralButton("Room info",(d,w)->roomInfoDialog()).setNegativeButton("Close",null).show();
    }

    private void pickLiveRoomCover(){
        if(!cloudRoom||!memberSeen||!isOwner()||db==null||storage==null||roomId==null||user==null){
            toast("Join as Host to change the cover.");
            return;
        }
        editingCoverRoom=roomId;editingCoverUid=user.getUid();
        editingCoverVisit=presenceGeneration967;editingCoverOriginal=roomCoverUrl;
        if(!KingGalleryPicker190.open(this,EDIT_ROOM_COVER_REQUEST)){
            editingCoverRoom=null;editingCoverUid=null;editingCoverOriginal=null;toast("Photo picker unavailable");
        }
    }

    private void saveLiveRoomCover(Uri photo,String room,String uid,int visit,String previous){
        toast("Preparing room cover…");
        new Thread(()->{
            try{
                byte[] image=KingProfilePhoto10067.prepare(this,photo);
                runOnUiThread(()->{
                    if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                    StorageReference file=storage.getReference()
                        .child("chat_media/"+uid+"/room_covers/"+room+"_"+java.util.UUID.randomUUID()+".jpg");
                    com.google.firebase.storage.StorageMetadata metadata=
                        new com.google.firebase.storage.StorageMetadata.Builder().setContentType("image/jpeg").build();
                    file.putBytes(image,metadata).continueWithTask(task->{
                        if(!task.isSuccessful())throw new IllegalStateException("Cover upload failed.");
                        return file.getDownloadUrl();
                    }).addOnSuccessListener(url->{
                        if(!isActivePresence967(room,uid,visit)||!isOwner()){file.delete();return;}
                        DocumentReference ref=db.collection("live_rooms").document(room);
                        db.runTransaction(transaction->{
                            DocumentSnapshot fresh=transaction.get(ref);
                            if(!fresh.exists()||Boolean.TRUE.equals(fresh.getBoolean("closed"))
                                ||!uid.equals(fresh.getString("ownerUid"))
                                ||!java.util.Objects.equals(previous,str(fresh,"coverUrl",str(fresh,"roomPhotoUrl",""))))
                                throw new IllegalStateException("Room cover changed.");
                            transaction.update(ref,"coverUrl",url.toString(),"updatedAt",FieldValue.serverTimestamp());
                            return null;
                        }).addOnCompleteListener(saved->{
                            if(isActivePresence967(room,uid,visit))
                                toast(saved.isSuccessful()?"Room cover updated.":"Could not update cover. The room or cover may have changed.");
                        });
                    }).addOnFailureListener(error->{
                        if(isActivePresence967(room,uid,visit))toast("Room cover upload failed.");
                    });
                });
            }catch(Exception|OutOfMemoryError error){
                runOnUiThread(()->{if(isActivePresence967(room,uid,visit))toast("Choose a readable image under 8 MB.");});
            }
        },"king-party-cover").start();
    }

    private void automaticSeatInvitations(){
        if(!cloudRoom||!memberSeen||!isOwner()||user==null||db==null||roomId==null)return;
        String room=roomId,uid=user.getUid();int visit=presenceGeneration967;
        DocumentReference ref=db.collection("live_rooms").document(room);
        ref.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(current->{
            if(!isActivePresence967(room,uid,visit)||!isOwner()||!uid.equals(current.getString("ownerUid")))return;
            boolean enabled=Boolean.TRUE.equals(current.getBoolean("autoSeatInviteEnabled"));
            new AlertDialog.Builder(this).setTitle("Automatic seat invitations")
                .setMessage((enabled?"On. ":"Off. ")+"When a guest joins, offer an open mic seat if one is available. Guests choose whether to accept.")
                .setNegativeButton("Close",null).setPositiveButton(enabled?"Turn off":"Turn on",(d,w)->{
                    if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                    db.runTransaction(transaction->{
                        DocumentSnapshot live=transaction.get(ref);
                        if(!live.exists()||!uid.equals(live.getString("ownerUid"))||Boolean.TRUE.equals(live.getBoolean("closed")))
                            throw new IllegalStateException("Room or Host changed.");
                        transaction.update(ref,"autoSeatInviteEnabled",!enabled,"updatedAt",FieldValue.serverTimestamp());
                        return null;
                    }).addOnSuccessListener(saved->{
                        if(isActivePresence967(room,uid,visit))toast(enabled?"Automatic seat invitations off.":"Automatic seat invitations on.");
                    }).addOnFailureListener(error->{
                        if(isActivePresence967(room,uid,visit))toast("Could not save seat invitation setting.");
                    });
                }).show();
        }).addOnFailureListener(error->{
            if(isActivePresence967(room,uid,visit))toast("Could not read seat invitation setting.");
        });
    }

    private void chooseRoomFrame(){
        if(!cloudRoom||!memberSeen||!isOwner()||db==null||user==null||roomId==null)return;
        String room=roomId,uid=user.getUid();int visit=presenceGeneration967;
        com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call().addOnSuccessListener(result->{
            if(!isActivePresence967(room,uid,visit)||!isOwner())return;
            Object raw=result.getData();if(!(raw instanceof Map)||!Boolean.TRUE.equals(((Map<?,?>)raw).get("ownerCatalog")))return;Object tier=raw instanceof Map?((Map<?,?>)raw).get("svipLevel"):null;
            chooseRoomFrame240(tier instanceof Number?Math.max(0,Math.min(10,((Number)tier).intValue())):0);
        }).addOnFailureListener(error->{if(isActivePresence967(room,uid,visit)&&isOwner())toast("Owner verification unavailable");});
    }
    private void chooseRoomFrame240(int earned){
        if(!cloudRoom||!memberSeen||!isOwner()||db==null||user==null||roomId==null)return;
        String room=roomId,uid=user.getUid();int visit=presenceGeneration967;
        KingRoomFrame[] styles=KingRoomFrame.values();
        KingRoomFrame[] selected={roomFrame};
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16),dp(8),dp(16),0);
        FrameLayout preview=new FrameLayout(this);
        KingRoomStageView stage=new KingRoomStageView(this,roomTheme);
        stage.setFrame(selected[0]);
        preview.addView(stage,new FrameLayout.LayoutParams(-1,-1));
        TextView sample=tv("KING Plus",21,Color.WHITE,true);
        sample.setGravity(Gravity.CENTER);
        preview.addView(sample,new FrameLayout.LayoutParams(-1,-1));
        content.addView(preview,new LinearLayout.LayoutParams(-1,dp(140)));
        RadioGroup options=new RadioGroup(this);
        options.setOrientation(LinearLayout.VERTICAL);
        for(KingRoomFrame style:styles){
            if(style.svip()>earned)continue;
            RadioButton option=new RadioButton(this);
            option.setId(View.generateViewId());option.setText(style.label);
            option.setMinHeight(dp(48));
            options.addView(option,new RadioGroup.LayoutParams(-1,-2));
            if(style==selected[0])options.check(option.getId());
            option.setOnClickListener(v->{selected[0]=style;stage.setFrame(style);});
        }
        content.addView(options);
        ScrollView scroll=new ScrollView(this);scroll.addView(content);
        new AlertDialog.Builder(this).setTitle("Room frame").setView(scroll)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Apply",(d,w)->{
                if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                DocumentReference ref=db.collection("live_rooms").document(room);
                KingRoomFrame choice=selected[0];
                if(choice.svip()>0){Map<String,Object> args=new HashMap<>();args.put("action","roomFrame");args.put("roomId",room);args.put("name",choice.label);com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("cosmeticRewards237").call(args).addOnSuccessListener(saved->{if(isActivePresence967(room,uid,visit))toast("Room frame saved.");}).addOnFailureListener(error->{if(isActivePresence967(room,uid,visit))toast("Room frame is not available.");});return;}
                db.runTransaction(transaction->{
                    DocumentSnapshot latest=transaction.get(ref);
                    if(!latest.exists()||!uid.equals(latest.getString("ownerUid"))
                        ||Boolean.TRUE.equals(latest.getBoolean("closed")))throw new IllegalStateException("Room or Host changed.");
                    transaction.update(ref,"roomFrame",choice.key,"updatedAt",FieldValue.serverTimestamp());
                    return null;
                }).addOnSuccessListener(saved->{if(isActivePresence967(room,uid,visit))toast("Room frame saved.");})
                  .addOnFailureListener(error->{if(isActivePresence967(room,uid,visit))toast("Could not save room frame.");});
            }).show();
    }

    private void roomControlCenter(){
        if(roomId==null)return;
        if(!isModerator()){roomBillboardDialog();return;}
        List<String> labels=new ArrayList<>();List<Runnable> actions=new ArrayList<>();
        labels.add("▣ Billboard");actions.add(this::roomBillboardDialog);
        labels.add("🪑 Mic seat layout");actions.add(this::seatLayoutPanel);
        labels.add("🛡 Administrator");actions.add(this::administratorDialog);
        labels.add("🎨 Room background / Atmosphere");actions.add(this::themeRoomPanel);
        labels.add("📢 Announcement");actions.add(this::editAnnouncement);
        labels.add("👥 Channel / Group");actions.add(this::channelPanel);
        labels.add("📊 Party Data");actions.add(this::partyDataPanel);
        labels.add("🎯 Templates & Events");actions.add(this::activityCenterPanel);
        labels.add("⚙ Room management");actions.add(this::moderationPanel);
        if(isOwner()){
            labels.add("▣ Change room cover");actions.add(this::pickLiveRoomCover);
            labels.add("Automatic seat invitations");actions.add(this::automaticSeatInvitations);
            labels.add("✎ Change room name");actions.add(this::renameRoomDialog);
            labels.add("🏷 Change room category");actions.add(this::changeCategoryDialog);
            labels.add("🚪 Entrance settings");actions.add(this::channelEntranceSettings9931);
            labels.add("🔑 Room password");actions.add(this::setRoomPasswordDialog);
        }
        labels.add("⚙ Personal room settings");actions.add(this::roomSettingsPanel);
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        new AlertDialog.Builder(this).setTitle("Edit room").setItems(labels.toArray(new String[0]),(d,w)->{
            if(!activeActionVisit187(visit188)||!isModerator())return;actions.get(w).run();
        }).setNegativeButton("Close",null).show();
    }

    private void administratorDialog(){
        if(!cloudRoom||db==null||roomId==null||!memberSeen){
            toast("Join an active Firebase Party first");return;
        }
        if(!isModerator()){
            new AlertDialog.Builder(this).setTitle("Administrator")
                .setMessage("Only Room Host and authorized administrators can manage roles.")
                .setPositiveButton("OK",null).show();return;
        }
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        final String room188=roomId;
        db.collection("live_rooms").document(room188).collection("roles")
          .get(com.google.firebase.firestore.Source.SERVER)
          .addOnSuccessListener(snapshot->{
              if(!activeActionVisit187(visit188)||!isModerator())return;
              List<String> labels=new ArrayList<>();
              List<String> uids=new ArrayList<>();
              labels.add("👑 Host • "+(ownerName==null?"KING Host":ownerName));uids.add("");
              for(DocumentSnapshot entry:snapshot.getDocuments()){
                  if(!"cohost".equals(entry.getString("role")))continue;
                  labels.add("🛡 Administrator • "+memberNameForUid(entry.getId()));
                  uids.add(entry.getId());
              }
              int count=uids.size()-1;
              labels.add("ℹ Administrator permissions ("+count+"/5)");uids.add("");
              if(isOwner()&&count<5){labels.add("＋ Add administrator");uids.add("");}
              new AlertDialog.Builder(this).setTitle("🛡 Room Administrators")
                .setItems(labels.toArray(new String[0]),(d,w)->{
                    if(!activeActionVisit187(visit188)||!isModerator())return;
                    String label=labels.get(w);
                    if(label.startsWith("＋")){chooseAdministrator(count,new java.util.HashSet<>(uids));return;}
                    if(label.startsWith("ℹ")){
                        new AlertDialog.Builder(this).setTitle("Admin permissions")
                          .setMessage("Admins can moderate mic seats, members and announcements. "+
                                      "Only the Host can add/remove administrators.")
                          .setPositiveButton("OK",null).show();return;
                    }
                    String selectedUid=uids.get(w);
                    if(selectedUid.isEmpty()||!isOwner())return;
                    new AlertDialog.Builder(this).setTitle("Remove Administrator?")
                      .setMessage("Remove the Administrator role from "+label+
                                  "? The user remains in the Party.")
                      .setNegativeButton("Cancel",null)
                      .setPositiveButton("Remove",(x,y)->{
                          if(!activeActionVisit187(visit188)||!isOwner())return;
                          changeRoomRole188(visit188,room188,selectedUid,label,false);
                      }).show();
                }).setNegativeButton("Close",null).show();
          }).addOnFailureListener(e->{if(activeActionVisit187(visit188))toast("Admin list unavailable: "+msg(e));});
    }

    private void chooseAdministrator(int current,java.util.Set<String> existing){
        if(!isOwner()||!cloudRoom||!memberSeen||db==null||user==null||roomId==null){toast("Host only");return;}
        if(current>=5){toast("Maximum 5 administrators");return;}
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        final String room188=roomId;
        List<String> names=new ArrayList<>();List<String> ids=new ArrayList<>();
        for(String n:memberNames){String uid=memberUids.get(n);if(uid!=null&&!uid.isEmpty()&&!uid.equals(ownerUid)&&!ids.contains(uid)&&!existing.contains(uid)&&verifiedMemberSessions.containsKey(uid)){names.add(n);ids.add(uid);}}
        if(names.isEmpty()){toast("No eligible online members");return;}
        LinearLayout picker=new LinearLayout(this);picker.setOrientation(LinearLayout.VERTICAL);
        EditText query=new EditText(this);query.setSingleLine(true);query.setHint("Search online member");picker.addView(query);
        android.widget.ListView list=new android.widget.ListView(this);
        picker.addView(list,new LinearLayout.LayoutParams(-1,dp(300)));
        java.util.ArrayList<String> filtered=new java.util.ArrayList<>();
        android.widget.ArrayAdapter<String> adapter=new android.widget.ArrayAdapter<>(this,android.R.layout.simple_list_item_1,filtered);
        list.setAdapter(adapter);
        Runnable filter=()->{String q=query.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);filtered.clear();for(String n:names)if(n.toLowerCase(java.util.Locale.ROOT).contains(q))filtered.add(n);adapter.notifyDataSetChanged();};
        AlertDialog choose=new AlertDialog.Builder(this).setTitle("Add room administrator").setView(picker).setNegativeButton("Close",null).create();
        list.setOnItemClickListener((parent,view,pos,id)->{if(!activeActionVisit187(visit188)||!isOwner()||pos>=filtered.size())return;String n=filtered.get(pos);int index=names.indexOf(n);if(index>=0){choose.dismiss();changeRoomRole188(visit188,room188,ids.get(index),n,true);}});
        query.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int n){filter.run();}public void afterTextChanged(android.text.Editable e){}});
        filter.run();choose.show();
    }

    /** Capture the room and actor before any role write. Recheck server state in the transaction. */
    private void changeRoomRole188(KingPartyActionVisit187 visit,String room,String target,String name,boolean grant){
        if(!activeActionVisit187(visit)||!cloudRoom||!isOwner()||db==null||user==null||!KingDocumentId10036.valid(target))return;
        final String actor=user.getUid(),session188=presenceSession967;
        final String targetSession188=verifiedMemberSessions.get(target);
        if(actor.equals(target)||session188.isEmpty())return;
        if(grant&&(targetSession188==null||targetSession188.isEmpty())){toast("Member is not currently verified online");return;}
        final DocumentReference live=db.collection("live_rooms").document(room);
        final DocumentReference role=live.collection("roles").document(target);
        db.runTransaction(tx->{
            DocumentSnapshot current=tx.get(live);
            if(!current.exists()||!actor.equals(current.getString("ownerUid"))||Boolean.TRUE.equals(current.getBoolean("closed")))
                throw new IllegalStateException("Room closed or host changed");
            DocumentSnapshot hostMember=tx.get(live.collection("members").document(actor));
            if(!KingPartyRole188.currentHostSession(actor,session188,hostMember.exists(),hostMember.getString("uid"),hostMember.getString("sessionId")))
                throw new IllegalStateException("Host session changed. Rejoin the room.");
            DocumentSnapshot old=tx.get(role);
            if(grant){
                DocumentSnapshot member=tx.get(live.collection("members").document(target));
                DocumentSnapshot ban=tx.get(live.collection("room_bans").document(target));
                if(!KingPartyRole188.canGrant(actor,target,member.exists(),member.getString("uid"),ban.exists())
                    ||!targetSession188.equals(member.getString("sessionId")))
                    throw new IllegalStateException("Member is no longer eligible");
                if(old.exists()&&"cohost".equals(old.getString("role")))return false;
                Map<String,Object> data=new HashMap<>();data.put("uid",target);data.put("role","cohost");data.put("grantedBy",actor);data.put("updatedAt",FieldValue.serverTimestamp());
                tx.set(role,data);
            }else{
                if(!old.exists()||!"cohost".equals(old.getString("role")))return false;
                tx.delete(role);
            }
            // The receipt is committed in the same transaction as the role change.
            Map<String,Object> receipt284=new HashMap<>();
            receipt284.put("uid",target);
            receipt284.put("actorUid",actor);
            String noticeRoom284=current.getString("name");
            receipt284.put("roomName",noticeRoom284==null?"Party room":noticeRoom284);
            receipt284.put("granted",grant);
            receipt284.put("createdAt",FieldValue.serverTimestamp());
            tx.set(db.collection("room_admin_notices").document(target).collection("rooms").document(room),receipt284);
            return true;
        }).addOnSuccessListener(changed->{
            if(!activeActionVisit187(visit)||!isOwner())return;
            toast(changed?(grant?name+" is now room administrator":"Administrator removed: "+name):(grant?"Already an administrator":"Role already removed"));
            administratorDialog();
        }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Admin update failed: "+msg(e));});
    }

    private void roomSettingsPanel(){
        if(roomId==null)return;
        final String settingsRoom=roomId;final KingPartyActionVisit187 settings360=captureActionVisit187();
        loadRoomPersonalSettings();
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12),dp(8),dp(12),dp(10));
        panel.setBackground(KingRoyalTheme10021.card(this,18));
        String[] labels={"Entrance animation","Entrance sound","Entrance vibration"};
        boolean[] choices={!skipEntranceVisuals,!skipEntranceSound,!skipEntranceVibration};
        for(int i=0;i<labels.length;i++){
            final int choice=i;
            android.widget.Switch toggle=new android.widget.Switch(this);
            toggle.setText(labels[i]);
            toggle.setTextColor(KingRoyalTheme10021.INK);
            toggle.setTextSize(KingNav.ACTION_TEXT_SP);
            toggle.setMinHeight(dp(KingNav.ACTION_HEIGHT_DP));
            toggle.setPadding(dp(10),dp(4),dp(10),dp(4));
            toggle.setChecked(choices[i]);
            toggle.setOnCheckedChangeListener((button,checked)->{
                if(!settingsRoom.equals(roomId)||!activeActionVisit187(settings360))return;
                if(choice==0)skipEntranceVisuals=!checked;
                else if(choice==1)skipEntranceSound=!checked;
                else skipEntranceVibration=!checked;
                saveRoomPersonalSettings();
            });
            panel.addView(toggle,new LinearLayout.LayoutParams(-1,-2));
        }
        ScrollView scroll=new ScrollView(this);
        scroll.addView(panel);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Room settings").setView(scroll)
            .setNegativeButton("Done",null).create();
        String[] more={"Channel / Group","Hide room from Home","Report the group"};
        Runnable[] open={this::channelPanel,this::hideRoomFromHome,this::reportHost};
        boolean hidden=prefs.getStringSet("blocked_rooms",java.util.Collections.emptySet()).contains(roomId);
        if(hidden)more[1]="Show room in Home";
        for(int i=0;i<more.length;i++){
            if(!cloudRoom||i==2&&isOwner())continue;
            final Runnable action=open[i];
            TextView row=partyToolTile(more[i]);
            row.setMinHeight(dp(KingNav.ACTION_HEIGHT_DP));
            row.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            row.setOnClickListener(v->{
                dialog.dismiss();
                if(settingsRoom.equals(roomId)&&activeActionVisit187(settings360))action.run();
            });
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);
            params.topMargin=dp(5);
            panel.addView(row,params);
        }
        dialog.show();
    }

    private void hideRoomFromHome(){
        if(roomId==null)return;
        Set<String> hidden=new HashSet<>(prefs.getStringSet("blocked_rooms",java.util.Collections.emptySet()));
        boolean restored=hidden.remove(roomId);
        if(!restored)hidden.add(roomId);
        prefs.edit().putStringSet("blocked_rooms",hidden).apply();
        toast(restored?"Room is visible in Home.":"Room hidden from Home on this phone.");
    }

    private void loadRoomPersonalSettings(){if(prefs==null||roomId==null)return;skipEntranceVisuals=prefs.getBoolean("skip_fx_"+roomId,false);skipEntranceSound=prefs.getBoolean("skip_sound_"+roomId,false);skipEntranceVibration=prefs.getBoolean("skip_vibe_"+roomId,false);}
    private void saveRoomPersonalSettings(){prefs.edit().putBoolean("skip_fx_"+roomId,skipEntranceVisuals).putBoolean("skip_sound_"+roomId,skipEntranceSound).putBoolean("skip_vibe_"+roomId,skipEntranceVibration).apply();toast("Room preference saved");}

    private void channelPanel(){
        if(!cloudRoom||!memberSeen||roomId==null||user==null){toast("Join a live Party to open its channel.");return;}
        roomChannelVisit=presenceGeneration967;
        roomChannelAccount=user.getUid();
        Intent channel=new Intent(this,KingPartyChannelActivity.class)
            .putExtra(KingPartyChannelActivity.EXTRA_ROOM,roomId)
            .putExtra(KingPartyChannelActivity.EXTRA_NAME,roomName)
            .putExtra(KingPartyChannelActivity.EXTRA_FROM_PARTY,true);
        startActivityForResult(channel,ROOM_CHANNEL_REQUEST);
    }

    private void channelTools(){
        if(roomId==null){toast("Join a room first");return;}
        final KingPartyActionVisit187 visit360=captureActionVisit187();
        String[] items={"Live Party members ("+liveMemberCount+")","Invite members","Channel Zone","Post permission",
            "Room entry","Room poster","Channel profile","Channel management","Welcome messages","Administrator",
            "Billboard","Party data","Report the channel"};
        Runnable[] actions={this::membersDialog,this::inviteDialog,this::openChannelZone,
            ()->channelPermission("postMode","Channel post permission"),this::channelEntranceSettings9931,
            this::themeRoomPanel,this::channelProfile940,this::channelManagement,this::roomRobotDialog,
            this::administratorDialog,this::roomBillboardDialog,this::partyDataPanel,
            this::reportHost};
        List<String> visible=new ArrayList<>();List<Runnable> handlers=new ArrayList<>();
        for(int i=0;i<items.length;i++){
            if((i==4||i==5||i==7)&&!isOwner()||i==9&&!isModerator()||i==12&&isOwner())continue;
            visible.add(items[i]);handlers.add(actions[i]);
        }
        visible.add("Room controls");handlers.add(this::roomMenu);
        new AlertDialog.Builder(this).setTitle(roomName).setItems(visible.toArray(new String[0]),(d,w)->{
            if(activeActionVisit187(visit360))handlers.get(w).run();
        })
            .setNegativeButton("Close",null).show();
    }

    private void channelManagement(){
        String[] labels={"Post permission","Text restrictions","Administrator background music",
            "Room entrance","Room settings","Administrators"};
        Runnable[] actions={()->channelPermission("postMode","Channel post permission"),
            ()->channelPermission("chatMode","Party chat permission"),
            ()->channelPermission("adminMusic","Administrator background music"),
            this::channelEntranceSettings9931,this::roomSettingsPanel,this::administratorDialog};
        final KingPartyActionVisit187 management360=captureActionVisit187();
        new AlertDialog.Builder(this).setTitle("Channel management").setItems(labels,(d,w)->{
            if(activeActionVisit187(management360)&&isOwner())actions[w].run();
        })
            .setNegativeButton("Close",null).show();
    }

    private void channelPermission(String key,String title){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){toast("Join a live room first.");return;}
        final String room=roomId,uid=user.getUid();
        final int visit=presenceGeneration967;
        DocumentReference settings=db.collection("live_rooms").document(room).collection("room_settings").document("channel_access");
        settings.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(current->{
            if(!isActivePresence967(room,uid,visit)||!partyVisualForeground995)return;
            boolean isMusic="adminMusic".equals(key);
            boolean isWelcome="welcomeBot".equals(key);
            String[] choices=isMusic?new String[]{"Allow host and administrators","Host only"}:
                isWelcome?new String[]{"On","Off"}:new String[]{"All room members","Host and administrators"};
            boolean first=isMusic?!Boolean.FALSE.equals(current.getBoolean(key)):
                isWelcome?Boolean.TRUE.equals(current.getBoolean(key)):!"moderators".equals(current.getString(key));
            AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle(title).setNegativeButton("Close",null);
            if(!isOwner()){dialog.setMessage(choices[first?0:1]).show();return;}
            dialog.setSingleChoiceItems(choices,first?0:1,(menu,which)->{
                menu.dismiss();
                if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                Object value=(isMusic||isWelcome)?(which==0):(which==0?"members":"moderators");
                db.runTransaction(transaction->{
                    DocumentSnapshot snapshot=transaction.get(settings);
                    Map<String,Object> change=new HashMap<>();
                    change.put("postMode",str(snapshot,"postMode","members"));
                    change.put("chatMode",str(snapshot,"chatMode","members"));
                    change.put("adminMusic",!Boolean.FALSE.equals(snapshot.getBoolean("adminMusic")));
                    change.put("welcomeBot",Boolean.TRUE.equals(snapshot.getBoolean("welcomeBot")));
                    change.put(key,value);
                    change.put("updatedAt",FieldValue.serverTimestamp());
                    transaction.set(settings,change);
                    return null;
                }).addOnCompleteListener(result->{
                    if(isActivePresence967(room,uid,visit))toast(result.isSuccessful()?"Channel setting updated.":"Could not update channel setting.");
                });
            }).show();
        }).addOnFailureListener(error->{
            if(isActivePresence967(room,uid,visit))toast("Channel settings unavailable.");
        });
    }

    private void openChannelZone(){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){toast("Join a live room first.");return;}
        if(channelZoneSheet!=null&&channelZoneSheet.isShowing())return;
        final String room=roomId,uid=user.getUid();
        final int visit=presenceGeneration967;
        DocumentReference channel=db.collection("live_rooms").document(room);
        com.google.firebase.firestore.CollectionReference posts=channel.collection("channel_posts");
        LinearLayout content=new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(12),dp(8),dp(12),dp(10));
        TextView state=tv("Loading channel posts…",14,0xff655a66,false);content.addView(state);
        ScrollView scroll=new ScrollView(this);
        LinearLayout feed=new LinearLayout(this);feed.setOrientation(LinearLayout.VERTICAL);scroll.addView(feed);
        content.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        EditText input=new EditText(this);input.setHint("Write a channel post");input.setMaxLines(3);
        input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(500)});
        content.addView(input,new LinearLayout.LayoutParams(-1,-2));
        AlertDialog zone=new AlertDialog.Builder(this).setTitle("Channel Zone").setView(content)
            .setPositiveButton("Post",null).setNegativeButton("Close",null).create();
        channelZoneSheet=zone;
        zone.show();
        android.view.Window window=zone.getWindow();
        if(window!=null)window.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.8f));
        android.widget.Button publish=zone.getButton(AlertDialog.BUTTON_POSITIVE);
        publish.setEnabled(false);
        final boolean[] canPost={false},sending={false};
        ListenerRegistration access=channel.collection("room_settings").document("channel_access")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(settings,error)->{
                if(!zone.isShowing()||!isActivePresence967(room,uid,visit))return;
                canPost[0]=error==null&&settings!=null&&!settings.getMetadata().isFromCache()
                    &&(!"moderators".equals(settings.getString("postMode"))||isModerator());
                input.setVisibility(canPost[0]?View.VISIBLE:View.GONE);
                publish.setEnabled(canPost[0]&&!sending[0]);
            });
        ListenerRegistration feedListener=posts.orderBy("createdAt",Query.Direction.DESCENDING).limit(60)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snapshot,error)->{
                if(!zone.isShowing()||!isActivePresence967(room,uid,visit))return;
                if(error!=null||snapshot==null){state.setText("Channel posts unavailable.");return;}
                if(snapshot.getMetadata().isFromCache()){state.setText("Waiting for channel connection…");return;}
                feed.removeAllViews();
                int count=0;
                for(DocumentSnapshot post:snapshot.getDocuments()){
                    if(post.getMetadata().hasPendingWrites())continue;
                    count++;
                    TextView line=tv(str(post,"name","Member")+"\n"+str(post,"text",""),15,0xff332638,false);
                    line.setPadding(dp(10),dp(9),dp(10),dp(9));line.setBackground(bg(0xfffff3cf,10));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(6);
                    feed.addView(line,lp);
                    if(uid.equals(post.getString("uid"))||isModerator())line.setOnLongClickListener(v->{
                        new AlertDialog.Builder(this).setTitle("Remove channel post?")
                            .setPositiveButton("Remove",(d,w)->post.getReference().delete().addOnFailureListener(
                                failure->{if(zone.isShowing())toast("Post could not be removed.");}))
                            .setNegativeButton("Cancel",null).show();
                        return true;
                    });
                }
                state.setText(count==0?"No posts in this channel yet.":count+" recent posts");
            });
        publish.setOnClickListener(v->{
            if(!isActivePresence967(room,uid,visit)||!canPost[0]||sending[0])return;
            String text=input.getText().toString().trim();
            if(text.isEmpty()){input.setError("Write a post first.");return;}
            if(!KingNetwork.online(this)){toast("Connect to publish your post.");return;}
            sending[0]=true;publish.setEnabled(false);
            String name=safeName();
            Map<String,Object> data=new HashMap<>();
            data.put("uid",uid);data.put("name",name.substring(0,Math.min(name.length(),60)));
            data.put("text",text);data.put("createdAt",FieldValue.serverTimestamp());
            posts.add(data).addOnCompleteListener(result->{
                if(!zone.isShowing()||!isActivePresence967(room,uid,visit))return;
                sending[0]=false;publish.setEnabled(canPost[0]);
                if(result.isSuccessful()&&text.equals(input.getText().toString().trim()))input.setText("");
                if(!result.isSuccessful())toast("Post could not be saved. Check channel permission.");
            });
        });
        zone.setOnDismissListener(d->{
            feedListener.remove();access.remove();
            if(channelZoneSheet==zone)channelZoneSheet=null;
        });
    }

    private void channelProfile940(){
        if(!cloudRoom||db==null||roomId==null||user==null||!memberSeen){toast("Join the party first");return;}
        KingPartyActionVisit187 visit=captureActionVisit187();
        DocumentReference ref=db.collection("live_rooms").document(roomId).collection("room_settings").document("group_profile");
        ref.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(doc->{
            if(!activeActionVisit187(visit))return;
            String groupName=str(doc,"name",roomName),description=str(doc,"description","");
            AlertDialog.Builder card=new AlertDialog.Builder(this).setTitle(groupName)
                .setMessage((description.isEmpty()?"":description+"\n\n")+"Party room  ·  "+roomName+"\nRoom ID  ·  "+roomId+"\nOnline  ·  "+liveMemberCount)
                .setPositiveButton("Invite",(d,w)->{if(activeActionVisit187(visit))invite347();})
                .setNegativeButton("Copy ID",(d,w)->{if(activeActionVisit187(visit)){
                    ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Room ID",roomId));toast("Room ID copied");}});
            if(isModerator())card.setNeutralButton("Edit",(d,w)->{if(activeActionVisit187(visit))editChannelProfile940(doc,groupName,description);});
            card.show();
        }).addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Unable to load channel profile");});
    }
    private void editChannelProfile940(DocumentSnapshot original,String initialName,String initialDescription){
        if(!isModerator()||user==null)return;
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String self=user.getUid();
        LinearLayout box=column347();box.setPadding(dp(20),dp(6),dp(20),dp(10));
        EditText name=new EditText(this),desc=new EditText(this);
        name.setHint("Channel name");name.setSingleLine(true);name.setText(initialName);
        desc.setHint("Description");desc.setMinLines(2);desc.setMaxLines(5);desc.setText(initialDescription);
        box.addView(name);box.addView(desc);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Channel profile").setView(box)
            .setNegativeButton("Cancel",null).setPositiveButton("Save",null).create();
        dialog.show();
        android.widget.Button save=dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(v->{
            if(!activeActionVisit187(visit)||!isModerator()){dialog.dismiss();return;}
            String n=name.getText().toString().trim(),description=desc.getText().toString().trim();
            if(n.length()<2||n.length()>40){name.setError("Use 2 to 40 characters");return;}
            if(description.length()>180){desc.setError("Use up to 180 characters");return;}
            save.setEnabled(false);name.setEnabled(false);desc.setEnabled(false);dialog.setCancelable(false);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
            db.runTransaction(tx->{
                DocumentSnapshot latest=tx.get(original.getReference());
                if(!java.util.Objects.equals(latest.get("name"),original.get("name"))
                    ||!java.util.Objects.equals(latest.get("description"),original.get("description")))return false;
                Map<String,Object> data=new HashMap<>();
                data.put("name",n);data.put("description",description);data.put("actorUid",self);
                data.put("updatedAt",FieldValue.serverTimestamp());tx.set(original.getReference(),data,SetOptions.merge());return true;
            }).addOnCompleteListener(done->{
                if(!activeActionVisit187(visit)||!dialog.isShowing()){dialog.dismiss();return;}
                if(!done.isSuccessful()){
                    save.setEnabled(true);name.setEnabled(true);desc.setEnabled(true);dialog.setCancelable(true);
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(true);desc.setError("Save failed. Check access and try again.");return;
                }
                dialog.dismiss();
                if(!Boolean.TRUE.equals(done.getResult())){toast("Another edit was saved. Review the current profile.");channelProfile940();return;}
                toast("Channel profile saved");channelProfile940();
            });
        });
    }

    private void roomRobotDialog(){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){toast("Join a live room first.");return;}
        if(!isModerator()){channelPermission("welcomeBot","Automatic welcome");return;}
        String[] commands={"Automatic welcome","Post welcome now","Post safety reminder","Start a room vote"};
        new AlertDialog.Builder(this).setTitle("KING Room Robot").setItems(commands,(d,w)->{
            if(w==0)channelPermission("welcomeBot","Automatic welcome");
            else if(w==1)postRobotMessage("Welcome to "+roomName+"!");
            else if(w==2)postRobotMessage("Keep the room respectful and report prohibited content.");
            else votePanel();
        }).setNegativeButton("Close",null).show();
    }

    private void postRobotMessage(String message){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen||!isModerator())return;
        String room=roomId,uid=user.getUid();
        int visit=presenceGeneration967;
        Map<String,Object> event=new HashMap<>();
        event.put("actorUid",uid);event.put("actorName","KING Robot");event.put("type","robot");
        event.put("text","🤖 "+message);event.put("createdAt",FieldValue.serverTimestamp());
        db.collection("live_rooms").document(room).collection("events").add(event).addOnCompleteListener(result->{
            if(isActivePresence967(room,uid,visit))toast(result.isSuccessful()?"Robot message posted.":"Robot message could not be posted.");
        });
    }

    private GradientDrawable premiumRoomBackground(){
        int a=0xff100b22,b=0xff33204e,c=0xff100c1b;
        if("KTV".equals(roomTheme)){a=0xff15245e;b=0xff1b5c88;c=0xff07182f;}
        else if("PK".equals(roomTheme)){a=0xff7a193a;b=0xff392a75;c=0xff153c82;}
        else if("Love".equals(roomTheme)){a=0xff6b1739;b=0xffa3315c;c=0xff2b1021;}
        else if("Game".equals(roomTheme)){a=0xff078d70;b=0xff0aaf93;c=0xff073a37;}
        else if("Royal".equals(roomTheme)){a=0xff110b29;b=0xff3e236e;c=0xff120c24;}
        else if("Neon".equals(roomTheme)){a=0xff071b2e;b=0xff0b8f8a;c=0xff260a49;}
        else if("Galaxy".equals(roomTheme)){a=0xff080d2a;b=0xff40206f;c=0xff140c38;}
        else if("Festival".equals(roomTheme)){a=0xff6d1f31;b=0xffd46b1d;c=0xff2c1234;}
        else if("Ice".equals(roomTheme)){a=0xff0c3651;b=0xff49a7c7;c=0xffd2f5ff;}
        GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b,c});g.setGradientType(GradientDrawable.LINEAR_GRADIENT);return g;
    }

    private void addRoomBackgroundGlow(FrameLayout shell){
        View glow=new View(this);GradientDrawable gd=new GradientDrawable();gd.setShape(GradientDrawable.OVAL);gd.setColors(new int[]{0x33ffffff,0x00ffffff});glow.setBackground(gd);glow.setAlpha(.45f);FrameLayout.LayoutParams gp=new FrameLayout.LayoutParams(dp(290),dp(290));gp.gravity=Gravity.TOP|Gravity.RIGHT;gp.topMargin=dp(90);gp.rightMargin=-dp(130);shell.addView(glow,gp);
        View glow2=new View(this);GradientDrawable gd2=new GradientDrawable();gd2.setShape(GradientDrawable.OVAL);gd2.setColors(new int[]{0x22ffe179,0x00ffffff});glow2.setBackground(gd2);FrameLayout.LayoutParams g2=new FrameLayout.LayoutParams(dp(250),dp(250));g2.gravity=Gravity.BOTTOM|Gravity.LEFT;g2.bottomMargin=dp(120);g2.leftMargin=-dp(130);shell.addView(glow2,g2);
    }

    private void weeklyGiftCardDialog(){ weeklyGiftCardDialog(prefs.getString("weekly_preview_tier","Silver")); }
    private void weeklyGiftCardDialog(String tier){
        boolean gold="Gold".equals(tier);prefs.edit().putString("weekly_preview_tier",tier).apply();
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(10),dp(12),dp(10));root.setBackgroundColor(0xff8858dc);
        TextView title=tv("WEEKLY GIFT\nCARD",29,Color.WHITE,true);title.setGravity(Gravity.CENTER);root.addView(title,new LinearLayout.LayoutParams(-1,dp(86)));
        TextView sub=tv("Grants TEST rewards for 7 days after activation",12,0xfffff3d2,true);sub.setGravity(Gravity.CENTER);root.addView(sub);
        LinearLayout tabs=new LinearLayout(this);tabs.setGravity(Gravity.CENTER);AlertDialog[] holder=new AlertDialog[1];TextView silver=pill("Silver Card",gold?0xff7148b9:0xffffde73,()->{if(holder[0]!=null)holder[0].dismiss();weeklyGiftCardDialog("Silver");});silver.setTextColor(gold?Color.WHITE:0xff5a3a08);tabs.addView(silver,new LinearLayout.LayoutParams(0,dp(46),1));TextView goldTab=pill("Gold Card",gold?0xffffde73:0xff7148b9,()->{if(holder[0]!=null)holder[0].dismiss();weeklyGiftCardDialog("Gold");});goldTab.setTextColor(gold?0xff5a3a08:Color.WHITE);LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(0,dp(46),1);gp.setMargins(dp(5),0,0,0);tabs.addView(goldTab,gp);root.addView(tabs);
        ScrollView sc=new ScrollView(this);LinearLayout days=new LinearLayout(this);days.setOrientation(LinearLayout.VERTICAL);days.setPadding(0,dp(6),0,dp(6));long activated=prefs.getLong("weekly_"+tier+"_activated",0L);String claimed=prefs.getString("weekly_"+tier+"_claimed","");int unlocked=activated==0?0:(int)Math.min(7,1+((System.currentTimeMillis()-activated)/(24L*60*60*1000)));
        for(int rowNo=0;rowNo<4;rowNo++){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER);for(int col=0;col<2;col++){int day=rowNo*2+col+1;if(day>7){TextView blank=tv("",12,Color.WHITE,false);row.addView(blank,new LinearLayout.LayoutParams(0,dp(130),1));continue;}final int d=day;boolean done=claimed.contains(","+day+",");boolean open=day<=unlocked;int reward=(gold?150:50)*day;TextView card=tv("Day "+day+"\n\n"+(gold?"🏝️   👑":"🎁   👑")+"\n\n"+(done?"✓ Claimed":open?"CLAIM":"🔒 Locked"),13,gold?0xff6c4210:0xff5c30a0,true);card.setGravity(Gravity.CENTER);card.setBackground(bg(gold?0xffffefc7:0xffeee2ff,16));card.setOnClickListener(v->claimWeeklyReward(tier,d,reward));LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(130),1);cp.setMargins(dp(4),dp(4),dp(4),dp(4));row.addView(card,cp);}days.addView(row,new LinearLayout.LayoutParams(-1,dp(138)));}
        sc.addView(days);root.addView(sc,new LinearLayout.LayoutParams(-1,dp(410)));int price=gold?756:75;TextView activate=pill((activated==0?"₹ ":"Active • ")+price+"  •  "+tier,0xffffd95a,()->{if(prefs.getLong("weekly_"+tier+"_activated",0L)==0)activateWeeklyCard(tier,price);else toast(tier+" card is active");});activate.setTextSize(21);activate.setTextColor(0xff5a3500);root.addView(activate,new LinearLayout.LayoutParams(-1,dp(58)));holder[0]=new AlertDialog.Builder(this).setView(root).setNegativeButton("Close",null).create();holder[0].show();
    }
    private void activateWeeklyCard(String tier,int price){
        if(localCoins<price){toast("Need "+price+" TEST coins");return;}localCoins-=price;prefs.edit().putInt("coins",localCoins).putLong("weekly_"+tier+"_activated",System.currentTimeMillis()).putString("weekly_"+tier+"_claimed","").apply();toast(tier+" Weekly Gift Card activated in TEST mode");weeklyGiftCardDialog(tier);
    }
    private void claimWeeklyReward(String tier,int day,int reward){
        long activated=prefs.getLong("weekly_"+tier+"_activated",0L);if(activated==0){toast("Activate the "+tier+" card first");return;}
        int unlocked=(int)Math.min(7,1+((System.currentTimeMillis()-activated)/(24L*60*60*1000)));if(day>unlocked){toast("Day "+day+" unlocks later");return;}
        String key="weekly_"+tier+"_claimed";String claimed=prefs.getString(key,"");String token=","+day+",";if(claimed.contains(token)){toast("Day "+day+" already claimed");return;}
        localCoins+=reward;prefs.edit().putInt("coins",localCoins).putString(key,claimed+token).apply();addEvent("weekly",safeName()+" claimed "+tier+" Weekly Card Day "+day+" reward 🎁");toast("Claimed "+reward+" TEST coins • balance "+localCoins);weeklyGiftCardDialog(tier);
    }

    private void refreshPeopleCounts(){
        int members=cloudRoom?liveMemberCount:Math.max(1,seatNames.size()+1);
        int onMic=seatUids.isEmpty()?seatNames.size():seatUids.size();
        if(viewerLabel!=null)viewerLabel.setText("👥 "+members);
        if(roomLiveBadge!=null)roomLiveBadge.setText("👥 "+members+" • 🎙 "+onMic);
        refreshRoomState();
    }

    private void refreshRoomState(){
        if(roomStateLabel==null)return;
        String access="family".equals(roomEntranceMode9931)?"👪 Family members":"member_follow".equals(roomEntranceMode9931)?"💜 Room member follows":
            "follow".equals(roomEntranceMode9931)?"💜 Host follows":roomPrivate?(roomHasPassword?"🔑 Password":"🔐 Invite only"):"🌐 Free";
        String role=isOwner()?"👑 Host":(coHost?"🛡 Co-host":"👤 Member");
        String lock=roomLocked?"🔒 Seats locked":"🔓 Seats open";
        String mute=muteAll?"🔇 Mute all":"🎤 Voice open";
        String req=isModerator()?" • 📥 "+pendingSeatRequests:"";
        int occupied=seatUids.isEmpty()?seatNames.size():seatUids.size();
        roomStateLabel.setText(access+"  •  "+role+"  •  "+lock+"  •  "+mute+"  •  👥 "+(cloudRoom?liveMemberCount:Math.max(1,memberNames.size()))+"/"+maxMembers930+"  •  🎙 "+occupied+"/"+maxSeats+req);
    }

    private void addModeratorControls(){
        LinearLayout admin=new LinearLayout(this);admin.setGravity(Gravity.CENTER);admin.setPadding(0,0,0,dp(6));
        addQuick(admin,"🛡\nAdmin",this::moderationPanel);
        seatRequestLabel=pill("📥\nRequests "+pendingSeatRequests,CARD,this::allSeatRequestsDialog);seatRequestLabel.setTextSize(11);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(56),1);rp.setMargins(dp(2),0,dp(2),0);admin.addView(seatRequestLabel,rp);
        addQuick(admin,roomLocked?"🔓\nUnlock":"🔒\nLock",()->setRoomFlag("locked",!roomLocked));
        addQuick(admin,muteAll?"🎤\nUnmute":"🔇\nMute all",()->setRoomFlag("muteAll",!muteAll));
        page.addView(admin,new LinearLayout.LayoutParams(-1,dp(62)));
    }

    private void moderationPanel(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!isModerator()){toast("Host/co-host only");return;}
        List<String> items=new ArrayList<>();
        items.add("👥 Manage members");
        items.add("📥 Seat request center ("+pendingSeatRequests+")");
        items.add(roomLocked?"🔓 Unlock all seat joining":"🔒 Lock all seat joining");
        items.add(muteAll?"🎤 Unmute all seats":"🔇 Mute all seats");
        items.add("🔓 Unlock individual seat locks");
        items.add("⬇ Clear all mic seats");
        items.add("🚫 Banned users");
        items.add("📢 Edit announcement");
        if(isOwner()){
            items.add("👑 Co-host list");
            items.add("🚪 Channel Entrance Settings");
            items.add("🎙 Mic seat count");
            items.add(roomPrivate?"🌐 Make room public":"🔐 Make room private");
            items.add(roomHasPassword?"🔑 Change room password":"🔑 Set room password");
            if(roomHasPassword)items.add("🗑 Remove room password");
            items.add("⛔ Close room");
        }
        String[] a=items.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("🛡 Host controls").setItems(a,(d,w)->{
            if(!activeActionVisit187(visit187)||!isModerator())return;
            String x=a[w];
            if(x.contains("Manage members"))membersDialog();
            else if(x.contains("Seat request center"))allSeatRequestsDialog();
            else if(x.contains("Lock all")||x.contains("Unlock all seat"))setRoomFlag("locked",!roomLocked);
            else if(x.contains("Mute all")||x.contains("Unmute all"))setRoomFlag("muteAll",!muteAll);
            else if(x.contains("individual seat locks"))unlockAllIndividualSeats();
            else if(x.contains("Clear all mic"))clearAllSeats();
            else if(x.contains("Banned users"))banListDialog();
            else if(x.contains("announcement"))editAnnouncement();
            else if(x.contains("Co-host list"))coHostListDialog();
            else if(x.contains("Channel Entrance Settings"))channelEntranceSettings9931();
            else if(x.contains("Mic seat count"))changeSeatCount();
            else if(x.contains("private")||x.contains("public"))setPrivateRoom(!roomPrivate);
            else if(x.contains("Set room password")||x.contains("Change room password"))setRoomPasswordDialog();
            else if(x.contains("Remove room password"))removeRoomPassword();
            else if(x.contains("Close room")){
            KingPartyActionVisit187 visit=captureActionVisit187();
            new AlertDialog.Builder(this).setTitle("End this party?").setMessage("Everyone will leave "+roomName+".")
                .setPositiveButton("End party",(confirmation,actionId)->{if(activeActionVisit187(visit)&&isOwner())closeRoom();})
                .setNegativeButton("Keep open",null).show();
        }
        }).setNegativeButton("Close",null).show();
    }

    private void unlockAllIndividualSeats(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!isModerator()){toast("Host/co-host only");return;}
        if(!cloudRoom||db==null){lockedSeats.clear();rebuildSeats();toast("Seat locks cleared");return;}
        if(lockedSeats.isEmpty()){toast("No individual seat locks");return;}
        WriteBatch batch=db.batch();
        for(Integer no:new HashSet<>(lockedSeats))batch.delete(db.collection("live_rooms").document(roomId).collection("seat_locks").document(String.valueOf(no)));
        batch.commit().addOnSuccessListener(v->{if(!activeActionVisit187(visit187))return;lockedSeats.clear();rebuildSeats();addEvent("seat_lock",safeName()+" unlocked all mic seats");toast("All individual seat locks cleared");})
            .addOnFailureListener(e->{if(activeActionVisit187(visit187))toast("Unlock failed: "+msg(e));});
    }

    private void clearAllSeats(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!isModerator()){toast("Host/co-host only");return;}
        new AlertDialog.Builder(this).setTitle("Clear all mic seats").setMessage("Remove everyone from mic seats? Members will stay in the room.")
            .setNegativeButton("Cancel",null).setPositiveButton("Clear",(d,w)->{
                if(!activeActionVisit187(visit187)||!isModerator())return;
                if(!cloudRoom||db==null){seatNames.clear();seatUids.clear();seatMics.clear();mySeat=-1;micOn=false;rebuildSeats();toast("Mic seats cleared");return;}
                WriteBatch batch=db.batch();
                for(Integer no:new HashSet<>(seatUids.keySet()))batch.delete(db.collection("live_rooms").document(roomId).collection("seats").document(String.valueOf(no)));
                batch.commit().addOnSuccessListener(v->{if(!activeActionVisit187(visit187))return;addEvent("seat",safeName()+" cleared all mic seats");toast("All mic seats cleared");})
                    .addOnFailureListener(e->{if(activeActionVisit187(visit187))toast("Clear seats failed: "+msg(e));});
            }).show();
    }

    private void assignMemberToSeatDialog(int no){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!isModerator()||!cloudRoom||db==null){toast("Live host/co-host only");return;}
        List<String> labels=new ArrayList<>();List<String> ids=new ArrayList<>();
        for(String n:memberNames){
            String uid=memberUids.get(n);if(uid==null||uid.isEmpty())continue;
            labels.add(n);ids.add(uid);
        }
        if(labels.isEmpty()){toast("No members available");return;}
        new AlertDialog.Builder(this).setTitle("Assign Seat "+no).setItems(labels.toArray(new String[0]),(d,w)->{if(activeActionVisit187(visit187)&&isModerator())moveUserToSeat(ids.get(w),labels.get(w),-1,no);})
            .setNegativeButton("Close",null).show();
    }

    private void moveUserToSeatDialog(String uid,String name,int currentSeat){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!isModerator()||uid==null||uid.isEmpty()){toast("Host/co-host only");return;}
        List<Integer> seats=new ArrayList<>();List<String> labels=new ArrayList<>();
        for(int no=1;no<=maxSeats;no++){
            if(no==currentSeat||seatUids.get(no)!=null)continue;
            seats.add(no);labels.add("Seat "+no+(lockedSeats.contains(no)?" • locked":""));
        }
        if(seats.isEmpty()){toast("No empty mic seat");return;}
        new AlertDialog.Builder(this).setTitle("Move "+name).setItems(labels.toArray(new String[0]),(d,w)->{if(activeActionVisit187(visit187)&&isModerator())moveUserToSeat(uid,name,currentSeat,seats.get(w));})
            .setNegativeButton("Cancel",null).show();
    }

    private void moveUserToSeat(String uid,String name,int currentSeat,int targetSeat){
        approveOrMoveMemberSeat9913(uid,name,currentSeat,targetSeat,null,"Member moved");
    }

    private void grantCurrentMembersAccessThen(Runnable done){
        if(!cloudRoom||db==null||user==null){done.run();return;}
        WriteBatch batch=db.batch();Set<String> ids=new HashSet<>(memberUids.values());ids.add(user.getUid());
        for(String uid:ids){
            if(uid==null||uid.isEmpty())continue;
            Map<String,Object> grant=new HashMap<>();grant.put("uid",uid);grant.put("grantedBy",user.getUid());grant.put("entryEpoch",roomEntryEpoch9936);grant.put("createdAt",FieldValue.serverTimestamp());
            batch.set(db.collection("live_rooms").document(roomId).collection("access").document(uid),grant);
        }
        batch.commit().addOnSuccessListener(v->done.run()).addOnFailureListener(e->toast("Could not preserve current member access: "+msg(e)));
    }

    private String roomFavKey940(String id,String name){
        return (id==null?"":id.replace("\u0001"," "))+"\u0001"+(name==null?"Live Party":name.replace("\u0001"," "));
    }
    private boolean isFavoriteRoom940(){
        if(!cloudRoom||roomId==null)return false;
        Set<String> fav=new HashSet<>(prefs.getStringSet(KingAccountRoomHistory9989.key("favorite_rooms_940",user==null?null:user.getUid()),new HashSet<>()));
        for(String x:fav){int p=x.indexOf('\u0001');String id=p<0?x:x.substring(0,p);if(roomId.equals(id))return true;}
        return false;
    }
    private boolean savingFavorite9990;
    private void toggleFavoriteRoom940(){
        if(!cloudRoom||roomId==null||user==null||savingFavorite9990)return;
        savingFavorite9990=true;
        KingSavedRoomsCloud9990.change(this,db,user.getUid(),roomId,roomName,true,error->{
            savingFavorite9990=false;if(partyUiDead())return;
            toast(error==null?"Favorite updated on your account":"Could not save favorite. Check connection; maximum 60 favorites.");
        });
    }
    private void recordRoomVisit940(){
        if(!cloudRoom||roomId==null||user==null)return;
        KingSavedRoomsCloud9990.change(this,db,user.getUid(),roomId,roomName,false,error->{
            if(error!=null)KingStability.nonFatal(this,"saved-room-visit",error);
        });
    }
    private void roomHistoryPanel940(){
        Intent intent=new Intent(this,KingSavedRooms9990Activity.class);intent.putExtra("tab","recent");startActivity(intent);
    }
    private com.google.firebase.firestore.ListenerRegistration savedRooms9990;
    private int savedRoomsGeneration9990;
    private void stopSavedRooms9990(){
        ++savedRoomsGeneration9990;
        if(savedRooms9990!=null){savedRooms9990.remove();savedRooms9990=null;}
        savingFavorite9990=false;
    }
    private void listenSavedRooms9990(){
        stopSavedRooms9990();if(user==null||db==null)return;
        final String uid=user.getUid();final int generation=savedRoomsGeneration9990;
        savedRooms9990=db.collection("users").document(uid).addSnapshotListener((doc,error)->{
            if(generation!=savedRoomsGeneration9990||partyUiDead()||!KingSavedRoomsCloud9990.account(uid)||doc==null||error!=null)return;
            if(!doc.contains(KingSavedRoomsPolicy9990.FIELD)){
                if(!doc.getMetadata().isFromCache())KingSavedRoomsCloud9990.importLocal(this,db,uid);
                return;
            }
            KingSavedRoomsCloud9990.cache(this,uid,doc.get(KingSavedRoomsPolicy9990.FIELD));
        });
    }

    private void teamUpPanel940(){
        if(!cloudRoom||db==null||user==null||roomId==null){toast("Open a live Party room first");return;}
        db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(180).get().addOnSuccessListener(snap->{
            Set<String> closed=new HashSet<>();Map<String,Set<String>> joined=new HashMap<>();
            for(DocumentSnapshot d:snap.getDocuments()){
                String type=d.getString("type"),card=d.getString("teamCardId");
                if("team_up_close".equals(type)&&card!=null)closed.add(card);
                else if("team_up_join".equals(type)&&card!=null){Set<String> s=joined.get(card);if(s==null){s=new HashSet<>();joined.put(card,s);}String uid=d.getString("actorUid");if(uid!=null)s.add(uid);}
            }
            List<DocumentSnapshot> cards=new ArrayList<>();List<String> rows=new ArrayList<>();rows.add("＋ Create Team Up card");rows.add("⚡ Quick Match");long now=System.currentTimeMillis();
            for(DocumentSnapshot d:snap.getDocuments()){
                if(!"team_up_create".equals(d.getString("type"))||closed.contains(d.getId()))continue;
                com.google.firebase.Timestamp ts=d.getTimestamp("createdAt");if(ts!=null&&now-ts.toDate().getTime()>3600000L)continue;
                String game=str(d,"teamGame","Game"),host=str(d,"actorName","KING User");Long cap=d.getLong("teamCapacity");int capacity=cap==null?4:Math.max(2,Math.min(6,cap.intValue()));
                Set<String> members=joined.get(d.getId());int count=1+(members==null?0:members.size());if(count>=capacity)continue;
                cards.add(d);rows.add("🤝 "+game+"  •  "+host+"  •  "+count+"/"+capacity);if(cards.size()>=15)break;
            }
            new AlertDialog.Builder(this).setTitle("🤝 Team Up").setItems(rows.toArray(new String[0]),(dlg,w)->{
                if(w==0){createTeamUpCard940();return;}if(w==1){quickTeamUp940(cards);return;}DocumentSnapshot card=cards.get(w-2);String hostUid=card.getString("actorUid"),hostName=str(card,"actorName","KING User"),game=str(card,"teamGame","Game");
                if(user.getUid().equals(hostUid))teamUpOwnerMenu940(card,game);else joinTeamUpCard940(card,game,hostName);
            }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast("Team Up unavailable: "+msg(e)));
    }
    private void quickTeamUp940(List<DocumentSnapshot> cards){
        if(cards!=null&&!cards.isEmpty()){
            for(DocumentSnapshot card:cards){String host=card.getString("actorUid");if(host!=null&&user!=null&&!user.getUid().equals(host)){joinTeamUpCard940(card,str(card,"teamGame","Game"),str(card,"actorName","KING User"));return;}}
        }
        publishTeamUpCard940("Ludo",4);toast("No open team found • created a 4-player Ludo team");
    }
    private void createTeamUpCard940(){
        String[] games={"Ludo","Carrom","Chess"};
        new AlertDialog.Builder(this).setTitle("Choose Team Up game").setItems(games,(d,w)->{final String game=games[w];String[] sizes="Ludo".equals(game)?new String[]{"2 players","4 players"}:new String[]{"2 players"};new AlertDialog.Builder(this).setTitle(game+" team size").setItems(sizes,(x,k)->publishTeamUpCard940(game,new int[]{2,4,6}[k])).setNegativeButton("Cancel",null).show();}).setNegativeButton("Cancel",null).show();
    }
    private void publishTeamUpCard940(String game,int capacity){
        Map<String,Object> e=new HashMap<>();e.put("actorUid",user.getUid());e.put("actorName",safeName());e.put("type","team_up_create");e.put("text",safeName()+" created a "+game+" Team Up card");e.put("teamGame",game);e.put("teamCapacity",capacity);e.put("createdAt",FieldValue.serverTimestamp());
        db.collection("live_rooms").document(roomId).collection("events").add(e).addOnSuccessListener(v->{toast("Team Up card published");teamUpPanel940();}).addOnFailureListener(x->toast("Could not create Team Up card: "+msg(x)));
    }
    private void joinTeamUpCard940(DocumentSnapshot card,String game,String hostName){
        Map<String,Object> e=new HashMap<>();e.put("actorUid",user.getUid());e.put("actorName",safeName());e.put("type","team_up_join");e.put("text",safeName()+" joined "+hostName+"'s "+game+" team");e.put("teamCardId",card.getId());e.put("teamGame",game);e.put("createdAt",FieldValue.serverTimestamp());
        db.collection("live_rooms").document(roomId).collection("events").add(e).addOnSuccessListener(v->{toast("Joined Team Up • "+game);openTeamGame940(game);}).addOnFailureListener(x->toast("Could not join team: "+msg(x)));
    }
    private void teamUpOwnerMenu940(DocumentSnapshot card,String game){
        new AlertDialog.Builder(this).setTitle("Your Team Up • "+game).setItems(new String[]{"🎮 Start / open game","✖ Close Team Up card"},(d,w)->{
            if(w==0)openTeamGame940(game);else{Map<String,Object> e=new HashMap<>();e.put("actorUid",user.getUid());e.put("actorName",safeName());e.put("type","team_up_close");e.put("text",safeName()+" closed a Team Up card");e.put("teamCardId",card.getId());e.put("createdAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).collection("events").add(e).addOnSuccessListener(v->toast("Team Up card closed"));}
        }).setNegativeButton("Cancel",null).show();
    }
    private void openTeamGame940(String game){
        openRoomGames740(game);
    }

    /** First true GLES20 3D Party view, using existing Firebase seat permissions.
     * Keep the original Party Activity/voice visible behind the dialog.
     * The 📹 button routes to the already available Jitsi Multi Video room.
     */
    private void openNativeWorld998(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            toast("Join a real online KING Party first");return;
        }
        KingNative3DRoom.open(this,db,user,roomId,this::openVideoRoom);
    }

    /** Primary Party controls must be reachable without the 50+ item toolbox.
     * In-room voice/seat/game state remains in the SAME PartyActivity.
     * The long tool panel is still available as "All Tools".
     */
    // Dialog callbacks are tied to the visit that opened them, including a rejoin of the same room.
    private KingPartyActionVisit187 captureActionVisit187(){
        return new KingPartyActionVisit187(roomId,user==null?null:user.getUid(),presenceGeneration967,cloudRoom);
    }
    private boolean activeActionVisit187(KingPartyActionVisit187 visit){
        return visit.matches(roomId,user==null?null:user.getUid(),presenceGeneration967,cloudRoom,
            !partyUiDead()&&!partyMinimized,memberSeen);
    }
    private void roomMenu(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        final java.util.List<String> quick=new java.util.ArrayList<>();
        quick.add("Room info");quick.add("Seats");quick.add("Room settings");
        if(cloudRoom){
            java.util.Collections.addAll(quick,"Members","Private chat","Invite members","Channel / Group","Party Data","Gift history");
            if(isModerator())java.util.Collections.addAll(quick,"Seat request center","Lock Seat","Administrator");
            else quick.add("Mic queue");
        }
        quick.add("Guess It");quick.add("Audio PK");quick.add("Voice changer");
        quick.add("All Tools");
        android.widget.ScrollView scroll=new android.widget.ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setVerticalScrollBarEnabled(false);
        android.widget.LinearLayout panel=new android.widget.LinearLayout(this);
        panel.setOrientation(android.widget.LinearLayout.VERTICAL);
        panel.setPadding(dp(16),dp(14),dp(16),dp(20));
        panel.setBackground(KingRoyalTheme10021.page());
        scroll.addView(panel);
        TextView heading=tv("Party controls",20,KingRoyalTheme10021.INK,true);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setMinHeight(dp(48));
        panel.addView(heading,new LinearLayout.LayoutParams(-1,-2));
        final android.app.AlertDialog[] dialog={null};
        addPartyMenuTiles(panel,quick,item->{
            if(dialog[0]!=null)dialog[0].dismiss();
            if(!activeActionVisit187(visit187))return;
            if("Audio PK".equals(item))battle364();
            else if("Voice changer".equals(item))voice364();
            else if("Guess It".equals(item))guessItPanel();
            else if(item.contains("All Tools"))roomMenuAll();
            else runPartyAction("quick-tool:"+item,()->handleRoomMenuItem810(item));
        });
        final android.app.AlertDialog sheet=new android.app.AlertDialog.Builder(this)
            .setView(scroll)
            .setNegativeButton("Close",null)
            .create();
        dialog[0]=sheet;
        sheet.setOnShowListener(v->{
            android.view.Window win=sheet.getWindow();
            if(win!=null){
                win.setBackgroundDrawableResource(android.R.color.transparent);
                win.setGravity(android.view.Gravity.BOTTOM);
                win.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.64f));
            }
        });
        sheet.show();
    }

    // Advanced tools preserved for all previously built features.
    private void roomMenuAll() {
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        List<String> items=new ArrayList<>();
        java.util.Collections.addAll(items,"Room info","Room settings","Seats","Templates & Events","Music","Interactive Emoji","Games");
        if(cloudRoom){
            java.util.Collections.addAll(items,"Host profile","Channel / Group","Find room user","Notice center","Gift Wall","Gift history",
                "Room ranking","Billboard","Recent activity","Room history",isFavoriteRoom940()?"Unfavorite room":"Favorite room",
                "Invite members","Mic queue","KTV Queue","Song request","Multi Video","3D World","Room Battle","PK History",
                "Family Party","Fan Club","Team Up","Gift Wish","Party Data");
            if(!isOwner())java.util.Collections.addAll(items,"Report host","Block host");
        }
        if(isModerator()&&cloudRoom){
            java.util.Collections.addAll(items,"Host controls","Seat request center","Administrator","Banned users","PK Challenge",
                "Lock Seat","Kick Seat User",roomLocked?"Unlock room":"Lock room",muteAll?"Unmute all seats":"Mute all seats","Edit announcement");
        }
        if(isOwner()&&cloudRoom){
            java.util.Collections.addAll(items,"Channel Entrance Settings","Co-host list","Rename room","Change category","Room theme",
                "Change mic seats",roomPrivate?"Make room public":"Make room private",roomHasPassword?"Change room password":"Set room password");
            if(roomHasPassword)items.add("Remove room password");
            items.add("Close room");
        }
        ScrollView scroll=new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(14),dp(12),dp(14),dp(16));
        panel.setBackground(KingRoyalTheme10021.page());
        scroll.addView(panel);
        TextView heading=tv("All Party tools",20,KingRoyalTheme10021.INK,true);
        heading.setMinHeight(dp(48));
        heading.setGravity(Gravity.CENTER_VERTICAL);
        panel.addView(heading);
        AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
        addPartyMenuTiles(panel,items,item->{
            dialog.dismiss();
            if(!activeActionVisit187(visit187))return;
            runPartyAction("party-tool:"+item,()->handleRoomMenuItem810(item));
        });
        dialog.setOnShowListener(v->{
            android.view.Window window=dialog.getWindow();
            if(window==null)return;
            window.setBackgroundDrawableResource(android.R.color.transparent);
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.72f));
        });
        dialog.show();
    }

    private void addPartyMenuTiles(LinearLayout panel,List<String> items,java.util.function.Consumer<String> action){
        int columns=getResources().getConfiguration().fontScale>1.25f?2:3;
        LinearLayout row=null;
        for(int i=0;i<items.size();i++){
            if(i%columns==0){
                row=new LinearLayout(this);
                row.setWeightSum(columns);
                panel.addView(row,new LinearLayout.LayoutParams(-1,-2));
            }
            final String item=items.get(i);
            TextView button=partyToolTile(item);
            button.setContentDescription(item);
            if("Close room".equals(item)||"Block host".equals(item))button.setTextColor(0xffa92743);
            button.setOnClickListener(v->action.accept(item));
            LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,-1,1);
            params.setMargins(dp(3),dp(3),dp(3),dp(3));
            row.addView(button,params);
        }
    }

    private void handleRoomMenuItem810(String x){
        if("Seats".equals(x)||"🎙 Seats".equals(x))roomSeatPanel();
        else if("Mic queue".equals(x)){if(isModerator())radioMicPanel();else myQueue359(-1);}
        else if("Music".equals(x))musicPanel();
        else if("Room Battle".equals(x))pkBattle();
        else if(x.contains("Room info"))roomInfoDialog();
        else if(x.contains("Host profile"))hostProfileDialog();
        else if(x.contains("Private chat"))privateChatDialog();
        else if(x.contains("Weekly Gift Card"))weeklyGiftCardDialog();
        else if(x.contains("Templates & Events"))activityCenterPanel();
        else if(x.contains("Billboard"))roomBillboardDialog();
        else if(x.contains("Channel / Group"))channelPanel();
        else if(x.contains("Administrator"))administratorDialog();
        else if(x.contains("Channel Entrance Settings"))channelEntranceSettings9931();
        else if(x.contains("Room settings"))roomSettingsPanel();
        else if(x.contains("Mic ON")||x.contains("Mic OFF"))toggleMic();
        else if(x.contains("Mic requests"))openMicRequests940();
        else if(x.contains("Multi Video"))openVideoRoom();
        else if(x.contains("3D World"))openNativeWorld998();
        else if(x.contains("Song request"))karaokeDialog();
        else if(x.contains("Reaction"))showLiveEmojiPanelV530();
        else if(x.contains("Members"))membersDialog();
        else if(x.contains("Room ranking"))roomRankingDialog();
        else if(x.contains("Gift history"))giftHistoryDialog();
        else if(x.contains("Recent activity"))recentActivityDialog();
        else if(x.contains("Host controls"))moderationPanel();
        else if(x.contains("Seat request center"))allSeatRequestsDialog();
        else if(x.contains("Banned users"))banListDialog();
        else if(x.contains("Co-host list"))coHostListDialog();
        else if(x.contains("Full feature center"))openDeepFlow810("party_play");
        else if(x.contains("Team Up"))teamUpPanel940();
        else if(x.contains("Room history"))roomHistoryPanel940();
        else if(x.contains("Favorite room")||x.contains("Unfavorite room"))toggleFavoriteRoom940();
        else if(x.contains("Lock Seat"))royalLockSeatPicker();
        else if(x.contains("Kick Seat User"))royalKickSeatPicker();
        else if(x.contains("Games"))openRoomGames740();
        else if(x.contains("PK battle"))pkBattle();
        // Specific Help must come before generic Party Master to avoid shadowing.
        else if(x.contains("Party Master Help"))partyMasterHelp610();
        else if(x.contains("Party Master"))partyMasterPanel();
        else if(x.contains("Party Data"))partyDataPanel();
        else if(x.contains("KTV Queue"))ktvQueuePanel();
        else if(x.contains("Radio Mic"))radioMicPanel();
        else if(x.contains("Red Packet"))redPacketPanel940();
        else if(x.contains("Lucky Gift"))luckyGiftPanel();
        else if(x.contains("Gift Wish"))giftWishPanel();
        else if(x.contains("Find room user"))findRoomUserPanel();
        else if(x.contains("Notice center"))roomNoticePanel();
        else if(x.contains("Interactive Emoji"))showLiveEmojiPanelV530();
        else if(x.contains("Audio PK"))battle364();
        else if(x.contains("PK Challenge"))pkChallengeSearch940();
        else if(x.contains("PK History"))pkHistory940();
        else if(x.contains("Gift Wall"))giftWall620();
        else if(x.contains("Online User Search"))findRoomUserPanel();
        else if(x.contains("Family Party"))familyPartyPanel610();
        else if(x.contains("Fan Club"))fanClubPanel940();
        else if(x.contains("Friend Broadcast"))friendBroadcast610();
        else if(x.contains("Ecosystem Pro"))openEcosystem880("home");
        else if(x.contains("Parity Center"))openParity870("home");
        else if(x.contains("KTV Stage"))openParity870("ktv");
        else if(x.contains("PK Arena"))openParity870("pk");
        else if(x.contains("Match Center"))openParity870("match");
        else if(x.contains("Party Stage"))openParity870("stage");
        else if(x.contains("VIP & Rank"))openParity870("vip");
        else if(x.contains("Final production test"))openProductionTest920();
        else if(x.contains("Online diagnostics"))onlineDiagnostics900();
        else if(x.contains("Share"))shareRoom();
        else if(x.contains("Invite"))inviteDialog();
        else if(x.contains("Report"))reportHost();
        else if(x.contains("Block"))blockHost();
        else if(x.contains("Rename room"))renameRoomDialog();
        else if(x.contains("Change category"))changeCategoryDialog();
        else if(x.contains("Room theme"))changeThemeDialog();
        else if(x.contains("mic seats"))changeSeatCount();
        else if(x.contains("Lock")||x.contains("Unlock"))setRoomFlag("locked",!roomLocked);
        else if(x.contains("Mute all")||x.contains("Unmute"))setRoomFlag("muteAll",!muteAll);
        else if(x.contains("announcement"))editAnnouncement();
        else if(x.contains("private")||x.contains("public"))setPrivateRoom(!roomPrivate);
        else if(x.contains("Set room password")||x.contains("Change room password"))setRoomPasswordDialog();
        else if(x.contains("Remove room password"))removeRoomPassword();
        else if(x.contains("Close room")){
            KingPartyActionVisit187 visit=captureActionVisit187();
            new AlertDialog.Builder(this).setTitle("End this party?").setMessage("Everyone will leave "+roomName+".")
                .setPositiveButton("End party",(confirmation,actionId)->{if(activeActionVisit187(visit)&&isOwner())closeRoom();})
                .setNegativeButton("Keep open",null).show();
        }
    }

    private void openDeepFlow810(String route){Intent i=new Intent(this,KingDeepFlowActivity.class);i.putExtra("route",route);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);startActivity(i);}
    private void openParity870(String route){if("ktv".equals(route)){ktvQueuePanel();return;}if("pk".equals(route)){battle364();return;}Intent i=new Intent(this,KingParityHubActivity.class);i.putExtra("route",route);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);startActivity(i);}
    private void openEcosystem880(String route){Intent i=new Intent(this,KingEcosystemProActivity.class);i.putExtra("route",route);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);startActivity(i);}
    private void openProductionTest920(){if(roomId==null||!cloudRoom){toast("Open a live Firebase Party Room first");return;}Intent i=new Intent(this,KingProductionTestActivity.class);i.putExtra("roomId",roomId);i.putExtra("roomName",roomName);startActivity(i);}

    private void partyMasterPanel(){
        String role=isOwner()?"Channel Host":(coHost?"Administrator / Co-host":"Member");
        StringBuilder summary=new StringBuilder();
        summary.append("Role: ").append(role).append("\n")
            .append("Members online: ").append(cloudRoom?liveMemberCount:Math.max(1,memberNames.size())).append("\n")
            .append("Occupied mic seats: ").append(seatNames.size()).append("/").append(maxSeats).append("\n")
            .append("Pending seat requests: ").append(pendingSeatRequests).append("\n")
            .append("Room privacy: ").append(roomPrivate?(roomHasPassword?"Private • password":"Private • invite only"):"Public").append("\n")
            .append("Seat lock: ").append(roomLocked?"ON":"OFF").append("  •  Mute all: ").append(muteAll?"ON":"OFF");
        List<String> actions=new ArrayList<>();
        actions.add("👥 Members"); actions.add("🪑 Room seat"); actions.add("📥 Seat request center"); actions.add("🏆 Room ranking");
        if(isModerator()){actions.add("🛡 Moderation controls"); actions.add("📢 Announcement"); actions.add("🚫 Banned users");}
        if(isOwner()){actions.add("👑 Administrator / Co-host"); actions.add("⚙ Room settings");}
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(12),dp(16),dp(12));
        TextView info=tv(summary.toString(),14,0xff222222,false);root.addView(info);
        new AlertDialog.Builder(this).setTitle("🛡 Party Master").setView(root).setItems(actions.toArray(new String[0]),(d,w)->{
            String x=actions.get(w);if(x.contains("Members"))membersDialog();else if(x.contains("Room seat"))roomSeatPanel();else if(x.contains("Seat request"))allSeatRequestsDialog();else if(x.contains("ranking"))roomRankingDialog();else if(x.contains("Moderation"))moderationPanel();else if(x.contains("Announcement"))editAnnouncement();else if(x.contains("Banned"))banListDialog();else if(x.contains("Administrator"))administratorDialog();else roomSettingsPanel();
        }).setNegativeButton("Close",null).show();
    }

    private void partyDataPanel(){
        if(!cloudRoom||db==null||roomId==null||user==null||!memberSeen){
            toast("Join a live Firebase room to view Party Data");return;
        }
        final String room=roomId,uid=user.getUid();
        final int visit=presenceGeneration967;
        final DocumentReference ref=db.collection("live_rooms").document(room);
        final AlertDialog loading=new AlertDialog.Builder(this).setTitle("Party Data").setMessage("Loading current room activity…").setNegativeButton("Cancel",null).create();
        loading.show();
        java.util.Calendar midnight=java.util.Calendar.getInstance();midnight.set(java.util.Calendar.HOUR_OF_DAY,0);midnight.set(java.util.Calendar.MINUTE,0);midnight.set(java.util.Calendar.SECOND,0);midnight.set(java.util.Calendar.MILLISECOND,0);
        com.google.firebase.Timestamp since=new com.google.firebase.Timestamp(midnight.getTime());
        KingPartyGiftData.load(ref,uid,since,()->loading.isShowing()&&isActivePresence967(room,uid,visit))
            .addOnSuccessListener(report->{
                if(!loading.isShowing()||!isActivePresence967(room,uid,visit)){loading.dismiss();return;}
                loading.dismiss();
                LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
                root.setPadding(dp(14),dp(8),dp(14),dp(14));
                int occupied=seatNames.size()-(seatNames.containsKey(KingPartyLiveSeats9970.consoleSeat(maxSeats))?1:0);
                addPartyStat954(root,"👥","Online members",String.valueOf(liveMemberCount));
                addPartyStat954(root,"🎙","Occupied guest seats",occupied+" / "+maxSeats);
                addPartyGiftPeriod(root,"Today • "+java.text.DateFormat.getDateInstance().format(midnight.getTime()),
                    report.today,report.todayComplete,report.todaySendersComplete);
                addPartyGiftPeriod(root,"Room lifetime",report.lifetime,report.lifetimeComplete,report.lifetimeSendersComplete);
                if(!report.todayComplete||!report.lifetimeComplete){
                    root.addView(tv("Totals marked partial cover only the "+report.recordsScanned+" records checked.",12,0xff77707f,false));
                }
                if(!report.todaySendersComplete||!report.lifetimeSendersComplete){
                    root.addView(tv("Sampled sender counts and rankings use only the records checked.",12,0xff77707f,false));
                }
                root.addView(tv("Gift score measures recognition from paid gifts. Free gifts are excluded. Day boundaries use your device time zone.",12,0xff77707f,false));
                ScrollView scroll=new ScrollView(this);scroll.addView(root);
                new AlertDialog.Builder(this).setTitle("Party Data").setView(scroll)
                    .setPositiveButton("Ranking",(d,w)->{if(isActivePresence967(room,uid,visit))roomRankingDialog();})
                    .setNeutralButton("Gift history",(d,w)->{if(isActivePresence967(room,uid,visit))giftHistoryDialog();})
                    .setNegativeButton("Close",null).show();
            }).addOnFailureListener(error->{
                if(loading.isShowing()&&isActivePresence967(room,uid,visit))
                    showPartyDataFallback(ref,room,uid,visit,since,midnight,loading);
            });
    }

    private void addPartyGiftPeriod(LinearLayout root,String title,KingPartyGiftData.Period period,
            boolean totalsComplete,boolean sendersComplete){
        TextView label=tv(title+(totalsComplete?"":"  •  Partial totals"),15,0xff332344,true);
        label.setPadding(0,dp(10),0,dp(5));root.addView(label);
        java.text.NumberFormat number=java.text.NumberFormat.getIntegerInstance();
        addPartyStat954(root,"🎁","Paid gifts sent",number.format(period.giftEvents));
        addPartyStat954(root,"👤",sendersComplete?"Unique gift senders":"Unique gift senders • sampled",number.format(period.uniqueSenders));
        addPartyStat954(root,"💎","Recorded paid gift value",number.format(period.giftValue));
        addPartyStat954(root,"↑","Your gifts sent • value",number.format(period.sentValue));
        addPartyStat954(root,"♥","Your received gift score",number.format(period.receivedValue));
        if(!period.topSenders.isEmpty()){
            TextView heading=tv(sendersComplete?"Top gift senders":"Top senders • sampled",13,0xff655a66,true);
            root.addView(heading);
            for(KingPartyGiftData.Sender sender:period.topSenders)
                addPartyStat954(root,"✦",sender.name,number.format(sender.value));
        }
    }

    private void showPartyDataFallback(DocumentReference ref,String room,String uid,int visit,
        com.google.firebase.Timestamp since,java.util.Calendar midnight,AlertDialog loading){
        // Only the server's current-day event records; bounded reads are explicitly labelled.
        ref.collection("events").whereGreaterThanOrEqualTo("createdAt",since).orderBy("createdAt",Query.Direction.DESCENDING).limit(200)
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(es->{
                if(!loading.isShowing()||!isActivePresence967(room,uid,visit)){if(loading.isShowing())loading.dismiss();return;}
                long value=0;int gifts=0;Set<String> senders=new HashSet<>();
                for(DocumentSnapshot e:es.getDocuments()){
                    if(!"gift".equals(e.getString("type"))||!Boolean.FALSE.equals(e.getBoolean("freeGift")))continue;
                    Long cost=e.getLong("giftValue");String sender=e.getString("actorUid");
                    if(cost==null||cost<=0||sender==null||sender.isEmpty())continue;
                    value+=cost;gifts++;senders.add(sender);
                }
                loading.dismiss();
                LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(8),dp(12),dp(12));
                TextView heading=tv("Today • "+java.text.DateFormat.getDateInstance().format(midnight.getTime()),14,0xff332344,true);root.addView(heading);
                addPartyStat954(root,"👥","Online members",String.valueOf(liveMemberCount));
                addPartyStat954(root,"🎙","Occupied seats",seatNames.size()+" / "+maxSeats);
                addPartyStat954(root,"🎁","Paid gift events",String.valueOf(gifts));
                addPartyStat954(root,"👤","Unique gift senders",String.valueOf(senders.size()));
                addPartyStat954(root,"💎","Recorded paid gift value",compactNumber(value));
                root.addView(tv(es.size()==200?"Latest 200 events only • today may be incomplete. Lifetime is unavailable.":"Current-day room events • device time zone. Lifetime is unavailable.",12,0xff77707f,false));
                ScrollView sc=new ScrollView(this);sc.addView(root);
                new AlertDialog.Builder(this).setTitle("Party Data").setView(sc)
                    .setPositiveButton("Ranking",(d,w)->{if(isActivePresence967(room,uid,visit))roomRankingDialog();})
                    .setNeutralButton("Gift history",(d,w)->{if(isActivePresence967(room,uid,visit))giftHistoryDialog();})
                    .setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{
                if(!loading.isShowing())return;loading.dismiss();if(!isActivePresence967(room,uid,visit))return;
                new AlertDialog.Builder(this).setTitle("Party data unavailable").setMessage("Unable to read today's server events. Check connection.").setPositiveButton("Retry",(d,w)->partyDataPanel()).setNegativeButton("Close",null).show();
            });
    }

    private Ktv367 liveKtv367;
    static String songTitle367(String explicit,String message){
        String title=explicit==null?"":explicit.trim();
        if(title.isEmpty()&&message!=null){
            String separator=" requested 🎵 ";
            int pos=message.indexOf(separator);
            title=(pos<0?message:message.substring(pos+separator.length())).trim();
        }
        return title.codePointCount(0,title.length())>100?title.substring(0,title.offsetByCodePoints(0,100)):title;
    }
    static boolean validStageChange367(boolean ending,boolean active,String current,String id,boolean completed){
        return id!=null&&!id.isEmpty()&&(ending?active&&id.equals(current):!active&&!completed);
    }
    private void ktvQueuePanel(){
        if(!cloudRoom||db==null||user==null||!memberSeen){toast("Join a live Party first");return;}
        if(liveKtv367!=null)liveKtv367.close();
        liveKtv367=new Ktv367();liveKtv367.open();
    }
    private final class Ktv367 {
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String uid=user.getUid(),session=presenceSession967;
        final DocumentReference room=db.collection("live_rooms").document(roomId);
        final DocumentReference stage=room.collection("room_settings").document("ktv");
        final LinearLayout panel=column347(),list=column347();
        final TextView summary=tv("Connecting to the stage…",16,0xffffda88,true);
        final List<ListenerRegistration> listeners=new ArrayList<>();
        DocumentSnapshot state;
        List<DocumentSnapshot> songs;
        int showCount=30;
        AlertDialog dialog;
        boolean busy,closed;
        boolean visible(){return !closed&&liveKtv367==this&&activeActionVisit187(visit)&&dialog!=null&&dialog.isShowing();}
        void close(){
            if(closed)return;
            closed=true;
            for(ListenerRegistration l:listeners)l.remove();
            listeners.clear();
            if(dialog!=null)dialog.dismiss();
            if(liveKtv367==this)liveKtv367=null;
        }
        TextView control(String label,Runnable action){
            TextView b=tv(label,14,Color.WHITE,true);b.setGravity(Gravity.CENTER);
            b.setBackground(bg(0xff403463,14));b.setMinHeight(dp(48));b.setPadding(dp(6),dp(7),dp(6),dp(7));
            b.setOnClickListener(v->{if(visible()&&!busy&&v.isAttachedToWindow())action.run();});return b;
        }
        void row(String label,Runnable action){
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(7);
            list.addView(control(label,action),lp);
        }
        void open(){
            panel.setBackgroundColor(0xff161327);panel.setPadding(dp(13),dp(12),dp(13),dp(14));
            summary.setGravity(Gravity.CENTER);summary.setPadding(0,dp(6),0,dp(14));panel.addView(summary);
            LinearLayout bar=new LinearLayout(PartyActivity.this);
            bar.addView(control("Request song",()->karaokeDialog()),new LinearLayout.LayoutParams(0,-2,1));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.leftMargin=dp(6);
            bar.addView(control("Voice effects",()->voice364()),lp);
            panel.addView(bar);panel.addView(list);
            ScrollView sc=new ScrollView(PartyActivity.this);sc.addView(panel);
            dialog=new AlertDialog.Builder(PartyActivity.this).setTitle("KTV Stage").setView(sc)
                .setNegativeButton("Close",null).setNeutralButton("History",null).create();
            dialog.setOnDismissListener(d->close());dialog.show();
            dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v->{if(visible())ktvHistory940();});
            listeners.add(stage.addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                if(!visible())return;
                state=error==null&&doc!=null&&!doc.getMetadata().isFromCache()&&!doc.getMetadata().hasPendingWrites()?doc:null;
                render();
            }));
            listeners.add(room.collection("events").whereIn("type",java.util.Arrays.asList("song","ktv_request"))
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(q,error)->{
                    if(!visible())return;
                    songs=error==null&&q!=null&&!q.getMetadata().isFromCache()?q.getDocuments():null;
                    render();
                }));
        }
        boolean completed(DocumentSnapshot doc,String id){
            Object ids=doc.get("completedRequestIds");return ids instanceof List&&((List<?>)ids).contains(id);
        }
        void render(){
            list.removeAllViews();
            if(!blockListReady366||state==null||songs==null){summary.setText("Waiting for a live connection…");row("Reconnect",()->ktvQueuePanel());return;}
            boolean active=Boolean.TRUE.equals(state.get("active"));
            String current=str(state,"requestEventId","");
            String singer=str(state,"singerUid","");
            String title=str(state,"song","Live performance");
            summary.setText(active?str(state,"singerName","Singer")+"\n"+title:"Ready for the next singer");
            if(active&&uid.equals(singer)){
                if(mySeat>0)row(micOn?"Mute my mic":"Turn on my mic",()->toggleMic());
                else list.addView(tv("Take a seat to sing. Your mic stays off until you enable it.",13,Color.WHITE,false));
            }
            if(isModerator()){
                if(active)row("End performance",()->confirm(current,true,title));
                else row("Music player",()->musicPanel());
            }
            List<DocumentSnapshot> queue=new ArrayList<>();
            for(DocumentSnapshot d:songs){
                if(d.getMetadata().hasPendingWrites()||!(d.get("createdAt") instanceof com.google.firebase.Timestamp)
                    ||current.equals(d.getId())||completed(state,d.getId())||hidden366(d))continue;
                queue.add(d);
            }
            queue.sort((a,b)->{
                int order=a.getTimestamp("createdAt").compareTo(b.getTimestamp("createdAt"));
                return order!=0?order:a.getId().compareTo(b.getId());
            });

            TextView count=tv(queue.isEmpty()?"No requests yet":queue.size()+" waiting",14,0xffdccafa,true);
            count.setPadding(0,dp(15),0,dp(5));list.addView(count);
            int position=0;
            for(DocumentSnapshot d:queue){
                if(position>=showCount){row("More requests",()->{showCount+=30;render();});break;}
                String name=str(d,"actorName","Guest"),song=songTitle367(str(d,"songName",""),str(d,"text",""));
                String label=(++position)+".  "+song+"\n"+name;
                row(label,()->{
                    if(!isModerator()){toast("The host or co-host selects the singer");return;}
                    if(active){toast("End the current performance first");return;}
                    confirm(d.getId(),false,label);
                });
            }
        }
        void confirm(String id,boolean end,String label){
            new AlertDialog.Builder(PartyActivity.this).setTitle(end?"End performance?":"Start performance?")
                .setMessage(label).setNegativeButton("Cancel",null)
                .setPositiveButton(end?"End":"Start",(d,w)->{if(visible()&&isModerator()&&!busy)change(id,end);}).show();
        }
        void change(String id,boolean end){
            if(!KingDocumentId10036.valid(id))return;
            busy=true;
            String host=safeName();
            DocumentReference event=room.collection("events").document();
            db.runTransaction(tx->{
                DocumentSnapshot member=tx.get(room.collection("members").document(uid));
                DocumentSnapshot current=tx.get(stage);
                if(!member.exists()||session==null||!session.equals(member.get("sessionId"))||
                    !validStageChange367(end,Boolean.TRUE.equals(current.get("active")),str(current,"requestEventId",""),id,completed(current,id)))
                    throw new IllegalStateException("Stage changed");
                Map<String,Object> update=new HashMap<>(),history=new HashMap<>();
                String song,singer;
                if(end){
                    song=str(current,"song","");singer=str(current,"singerName","Singer");
                    update.put("completedRequestIds",FieldValue.arrayUnion(id));
                    update.put("endedAt",FieldValue.serverTimestamp());update.put("endedBy",uid);
                }else{
                    DocumentSnapshot request=tx.get(room.collection("events").document(id));
                    if(!"song".equals(request.get("type"))&&!"ktv_request".equals(request.get("type")))throw new IllegalStateException();
                    String actor=str(request,"actorUid","");
                    if(!KingDocumentId10036.valid(actor)||!tx.get(room.collection("members").document(actor)).exists())
                        throw new IllegalStateException("Singer left");
                    singer=str(request,"actorName","Guest");song=songTitle367(str(request,"songName",""),str(request,"text",""));
                    update.put("song",song);update.put("singerName",singer);update.put("singerUid",actor);
                    update.put("startedAt",FieldValue.serverTimestamp());update.put("startedBy",uid);
                }
                update.put("requestEventId",end?"":id);update.put("active",!end);
                history.put("type",end?"ktv_end":"ktv_start");history.put("actorUid",uid);history.put("actorName",host);
                history.put("text",singer+(end?" finished ":" started ")+song);history.put("createdAt",FieldValue.serverTimestamp());
                tx.set(stage,update,SetOptions.merge());tx.set(event,history);return true;
            }).addOnCompleteListener(task->{
                busy=false;if(visible()&&!task.isSuccessful())toast("Stage unchanged. Check the singer is still here and retry.");
            });
        }
    }
    private void ktvHistory940(){
        if(!cloudRoom||db==null||roomId==null){toast("Open a live Party room first");return;}
        final KingPartyActionVisit187 historyVisit=captureActionVisit187();
        db.collection("live_rooms").document(roomId).collection("events").whereIn("type",java.util.Arrays.asList("ktv_start","ktv_end")).get().addOnSuccessListener(snap->{
            if(!activeActionVisit187(historyVisit))return;
            List<String> rows=new ArrayList<>();
            List<DocumentSnapshot> history=new ArrayList<>();
            for(DocumentSnapshot entry:snap.getDocuments())if(entry.get("createdAt") instanceof com.google.firebase.Timestamp&&!hidden366(entry))history.add(entry);
            history.sort((a,b)->b.getTimestamp("createdAt").compareTo(a.getTimestamp("createdAt")));
            for(DocumentSnapshot d:history){
                String type=str(d,"type","");if(!"ktv_start".equals(type)&&!"ktv_end".equals(type))continue;
                String text=str(d,"text","");if(text.trim().isEmpty())continue;
                com.google.firebase.Timestamp at=d.getTimestamp("createdAt");String when=at==null?"":new java.text.SimpleDateFormat("dd MMM • HH:mm",java.util.Locale.US).format(at.toDate());
                rows.add(("ktv_start".equals(type)?"🎤 START  ":"🏁 END  ")+(when.isEmpty()?"":when+"  •  ")+text);if(rows.size()>=40)break;
            }
            if(rows.isEmpty()){new AlertDialog.Builder(this).setTitle("🎤 KTV History").setMessage("No completed KTV activity in this room yet.").setPositiveButton("OK",null).show();return;}
            new AlertDialog.Builder(this).setTitle("🎤 KTV History").setItems(rows.toArray(new String[0]),null).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast("KTV history unavailable: "+msg(e)));
    }

    private void radioMicPanel(){
        if(!cloudRoom||db==null||user==null){
            boolean queueOn=prefs.getBoolean("queue_"+roomId,false);
            String msg="Mic queue: "+(queueOn?"ON":"OFF")+"\n\n"+(mySeat>0?"You are on mic seat "+mySeat:"You are in the audience");
            new AlertDialog.Builder(this).setTitle("📻 Radio Mic").setMessage(msg)
                .setPositiveButton(isModerator()?(queueOn?"Disable queue":"Enable queue"):"View seats",(d,w)->{if(isModerator())toggleSeatQueue();else roomSeatPanel();})
                .setNeutralButton(isModerator()?"Seat requests":"Request mic",(d,w)->{if(isModerator())allSeatRequestsDialog();else{for(int i=1;i<=maxSeats;i++)if(seatNames.get(i)==null&&!lockedSeats.contains(i)){requestSeat(i);return;}toast("No empty mic seat");}})
                .setNegativeButton("Close",null).show();return;
        }
        if(!isModerator()){myQueue359(-1);return;}
        final KingPartyActionVisit187 queueVisit359=captureActionVisit187();
        DocumentReference room=db.collection("live_rooms").document(roomId);
        room.get().addOnSuccessListener(doc->{
            if(!activeActionVisit187(queueVisit359)||!isModerator())return;
            boolean queueOn=Boolean.TRUE.equals(doc.getBoolean("queueEnabled"));
            room.collection("seat_requests").limit(50).get().addOnSuccessListener(reqs->{
                if(!activeActionVisit187(queueVisit359)||!isModerator())return;
                int waiting=reqs==null?0:reqs.size();
                LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(10),dp(14),dp(14));root.setBackgroundColor(0xff151722);
                LinearLayout hero=new LinearLayout(this);hero.setOrientation(LinearLayout.VERTICAL);hero.setGravity(Gravity.CENTER);hero.setBackground(bg(queueOn?0xff263c55:0xff342d3d,18));
                TextView icon=tv("📻",34,Color.WHITE,false);icon.setGravity(Gravity.CENTER);hero.addView(icon,new LinearLayout.LayoutParams(-1,dp(50)));
                TextView title=tv(queueOn?"Radio Mic Queue is OPEN":"Radio Mic Queue is CLOSED",17,queueOn?0xff8fe6ff:0xffffcfdb,true);title.setGravity(Gravity.CENTER);hero.addView(title,new LinearLayout.LayoutParams(-1,dp(32)));
                TextView status=tv("Waiting "+waiting+"   •   Seats "+seatNames.size()+"/"+maxSeats,12,MUTED,true);status.setGravity(Gravity.CENTER);hero.addView(status,new LinearLayout.LayoutParams(-1,dp(30)));root.addView(hero,new LinearLayout.LayoutParams(-1,dp(118)));

                LinearLayout meRow=new LinearLayout(this);meRow.setGravity(Gravity.CENTER_VERTICAL);meRow.setPadding(dp(12),dp(6),dp(10),dp(6));meRow.setBackground(bg(0xff252737,14));
                TextView myIcon=tv(mySeat>0?"🎙":"👤",24,Color.WHITE,false);myIcon.setGravity(Gravity.CENTER);meRow.addView(myIcon,new LinearLayout.LayoutParams(dp(48),dp(52)));
                LinearLayout info=new LinearLayout(this);info.setOrientation(LinearLayout.VERTICAL);TextView myName=tv(safeName(),13,Color.WHITE,true);TextView myState=tv(mySeat>0?("On mic seat "+mySeat+(micOn?" • Mic ON":" • Mic OFF")):(queueOn?"Audience • request a mic seat":"Audience • queue closed"),11,MUTED,false);info.addView(myName,new LinearLayout.LayoutParams(-1,dp(26)));info.addView(myState,new LinearLayout.LayoutParams(-1,dp(22)));meRow.addView(info,new LinearLayout.LayoutParams(0,dp(52),1));root.addView(meRow,new LinearLayout.LayoutParams(-1,dp(64)));

                TextView hint=tv(isModerator()?"Host/co-host can open requests, assign seats and toggle the queue.":"Request an empty mic seat. Host/co-host approves before you go on stage.",11,MUTED,false);hint.setPadding(dp(4),dp(8),dp(4),dp(8));root.addView(hint,new LinearLayout.LayoutParams(-1,dp(58)));

                LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER);
                if(isModerator()){
                    TextView requests=tv("📥 Requests "+waiting,11,Color.WHITE,true);requests.setGravity(Gravity.CENTER);requests.setBackground(bg(0xff4b3b6a,12));requests.setOnClickListener(v->allSeatRequestsDialog());LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.setMargins(dp(3),0,dp(3),0);actions.addView(requests,p);
                    TextView toggle=tv(queueOn?"✋ Close Queue":"✋ Open Queue",11,Color.WHITE,true);toggle.setGravity(Gravity.CENTER);toggle.setBackground(bg(queueOn?0xff744353:0xff315f57,12));toggle.setOnClickListener(v->toggleSeatQueue());actions.addView(toggle,new LinearLayout.LayoutParams(p));
                    TextView seats=tv("🪑 Seats",11,Color.WHITE,true);seats.setGravity(Gravity.CENTER);seats.setBackground(bg(0xff3c4b65,12));seats.setOnClickListener(v->roomSeatPanel());actions.addView(seats,new LinearLayout.LayoutParams(p));
                }else{
                    TextView request=tv(queueOn?"✋ Request Mic":"🔒 Queue Closed",11,Color.WHITE,true);request.setGravity(Gravity.CENTER);request.setBackground(bg(queueOn?0xff315f57:0xff4a414a,12));request.setEnabled(queueOn);request.setOnClickListener(v->{for(int i=1;i<=maxSeats;i++)if(seatNames.get(i)==null&&!lockedSeats.contains(i)){requestSeat(i);return;}toast("No empty mic seat");});LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(46),1);p.setMargins(dp(3),0,dp(3),0);actions.addView(request,p);
                    TextView seats=tv("🪑 View Seats",11,Color.WHITE,true);seats.setGravity(Gravity.CENTER);seats.setBackground(bg(0xff3c4b65,12));seats.setOnClickListener(v->roomSeatPanel());actions.addView(seats,new LinearLayout.LayoutParams(p));
                }
                root.addView(actions,new LinearLayout.LayoutParams(-1,dp(52)));
                new AlertDialog.Builder(this).setTitle("📻 Radio Mic").setView(root).setPositiveButton("Refresh",(d,w)->radioMicPanel()).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->toast("Mic queue unavailable: "+msg(e)));
        }).addOnFailureListener(e->toast("Radio room state unavailable: "+msg(e)));
    }


    private void redPacketPanel940(){
        if(!cloudRoom||db==null||user==null||roomId==null){toast("Join a live Party room first");return;}
        final DocumentReference state=db.collection("live_rooms").document(roomId).collection("game_state").document("lucky_packet");
        state.get().addOnSuccessListener(doc->{
            boolean active=doc!=null&&doc.exists()&&Boolean.TRUE.equals(doc.getBoolean("active"));
            String packetId=active?str(doc,"packetId",""):"";
            Long expRaw=active?doc.getLong("expiresAtMs"):null;long expiresAt=expRaw==null?0L:expRaw;
            Long totalRaw=active?doc.getLong("totalCoins"):null;long total=totalRaw==null?0L:totalRaw;
            Long slotsRaw=active?doc.getLong("slots"):null;int slots=slotsRaw==null?0:slotsRaw.intValue();
            String sender=active?str(doc,"senderName","Host"):"";
            if(active&&(packetId.isEmpty()||expiresAt<=System.currentTimeMillis()))active=false;
            final boolean packetActive=active;final String pid=packetId;final long packetTotal=total;final int packetSlots=slots;final String packetSender=sender;
            if(packetActive){
                db.collection("live_rooms").document(roomId).collection("events").whereEqualTo("packetId",pid).limit(100).get().addOnSuccessListener(claims->{
                    int claimed=0;for(DocumentSnapshot d:claims.getDocuments())if("packet_claim".equals(d.getString("type")))claimed++;
                    int left=Math.max(0,packetSlots-claimed);
                    String msg="From: "+packetSender+"\nTEST coins: "+packetTotal+"\nClaims left: "+left+"/"+packetSlots+"\n\nNo real money or billing is used.";
                    AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("🧧 KING Red Packet").setMessage(msg).setNegativeButton("Close",null);
                    if(left>0)b.setPositiveButton("Open",(d,w)->claimRedPacket940(pid,packetTotal,packetSlots));
                    if(isModerator())b.setNeutralButton("New packet",(d,w)->createRedPacket940());
                    b.show();
                }).addOnFailureListener(e->toast("Packet status unavailable: "+msg(e)));
            }else{
                AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("🧧 KING Red Packet").setMessage("No active Red Packet in this room.\n\nPackets use TEST coins only.");
                if(isModerator())b.setPositiveButton("Create packet",(d,w)->createRedPacket940());
                else b.setPositiveButton("OK",null);
                b.setNegativeButton("Close",null).show();
            }
        }).addOnFailureListener(e->toast("Red Packet unavailable: "+msg(e)));
    }
    private void createRedPacket940(){
        if(!isModerator()||db==null||user==null){toast("Host/co-host only");return;}
        final EditText amount=new EditText(this);amount.setHint("Total TEST coins (10–1000)");amount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        final EditText slots=new EditText(this);slots.setHint("Number of claims (1–20)");slots.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(22),0,dp(22),0);box.addView(amount,new LinearLayout.LayoutParams(-1,dp(54)));box.addView(slots,new LinearLayout.LayoutParams(-1,dp(54)));
        new AlertDialog.Builder(this).setTitle("🧧 Create Red Packet").setView(box).setNegativeButton("Cancel",null).setPositiveButton("Create",(d,w)->{
            int total,claimSlots;try{total=Integer.parseInt(amount.getText().toString().trim());claimSlots=Integer.parseInt(slots.getText().toString().trim());}catch(Exception e){toast("Enter valid numbers");return;}
            if(total<10||total>1000||claimSlots<1||claimSlots>20||total<claimSlots){toast("Use 10–1000 coins and 1–20 claims");return;}
            String pid=String.valueOf(System.currentTimeMillis())+"_"+user.getUid().substring(0,Math.min(6,user.getUid().length()));
            Map<String,Object>x=new HashMap<>();x.put("active",true);x.put("packetId",pid);x.put("totalCoins",total);x.put("slots",claimSlots);x.put("senderUid",user.getUid());x.put("senderName",safeName());x.put("createdAt",FieldValue.serverTimestamp());x.put("expiresAtMs",System.currentTimeMillis()+300000L);
            db.collection("live_rooms").document(roomId).collection("game_state").document("lucky_packet").set(x)
                .addOnSuccessListener(v->{addEvent("red_packet",safeName()+" dropped a KING Red Packet 🧧");toast("Red Packet created");redPacketPanel940();})
                .addOnFailureListener(e->toast("Could not create packet: "+msg(e)));
        }).show();
    }
    private int redPacketReward940(String packetId,long total,int slots){
        String key=packetId+":"+user.getUid();int h=key.hashCode()&0x7fffffff;
        int average=(int)Math.max(1L,total/Math.max(1,slots));
        int low=Math.max(1,average/2),high=Math.max(low,Math.min((int)Math.max(1,total),average+Math.max(1,average/2)));
        return low+(h%Math.max(1,high-low+1));
    }
    private void claimRedPacket940(String packetId,long total,int slots){
        if(user==null||db==null||packetId==null||packetId.isEmpty())return;
        final String claimId=("packet_"+packetId+"_"+user.getUid()).replace("/","_");
        final DocumentReference claim=db.collection("live_rooms").document(roomId).collection("events").document(claimId);
        claim.get().addOnSuccessListener(existing->{
            if(existing.exists()){toast("You already opened this Red Packet");return;}
            db.collection("live_rooms").document(roomId).collection("events").whereEqualTo("packetId",packetId).limit(100).get().addOnSuccessListener(all->{
                int count=0;for(DocumentSnapshot d:all.getDocuments())if("packet_claim".equals(d.getString("type")))count++;
                if(count>=slots){toast("Red Packet is finished");return;}
                int reward=redPacketReward940(packetId,total,slots);
                Map<String,Object>e=new HashMap<>();e.put("actorUid",user.getUid());e.put("actorName",safeName());e.put("type","packet_claim");e.put("text",safeName()+" opened Red Packet • +"+reward+" TEST coins 🧧");e.put("packetId",packetId);e.put("reward",reward);e.put("createdAt",FieldValue.serverTimestamp());
                claim.set(e).addOnSuccessListener(v->{localCoins+=reward;prefs.edit().putInt("coins",localCoins).apply();showReactionEffect("🧧");toast("Red Packet +"+reward+" TEST coins");})
                    .addOnFailureListener(err->toast("Packet already claimed or unavailable"));
            }).addOnFailureListener(e->toast("Could not open packet: "+msg(e)));
        }).addOnFailureListener(e->toast("Could not check packet: "+msg(e)));
    }

    private void luckyGiftPanel(){
        String[] rewards={"🌹 Gold Rose","⭐ Super Star","💗 Love Heart","🎆 Firework","🐠 Lucky Fish","🌟 Magic Star"};
        String picked=rewards[new java.util.Random().nextInt(rewards.length)];
        String text=safeName()+" opened Lucky Gift • "+picked;
        addEvent("lucky_gift",text);showReactionEffect(picked.substring(0,picked.indexOf(' ')));
        new AlertDialog.Builder(this).setTitle("🎁 Lucky Gift").setMessage("You opened: "+picked+"\n\nThis room event does not charge or credit real money/diamonds.").setPositiveButton("Send a gift",(d,w)->giftShopPanel()).setNeutralButton("Open again",(d,w)->luckyGiftPanel()).setNegativeButton("Close",null).show();
    }

    private void giftWishPanel(){
        String[] wishes={"🌹 Gold Rose","💗 Love Heart","👑 Flying Crown","🎆 Firework","🐠 Lucky Fish","🏰 Royal Castle"};
        new AlertDialog.Builder(this).setCustomTitle(menuHeader354("💫 Gift Wish","Choose a gift you wish to receive in this room")).setItems(wishes,(d,w)->{String wish=wishes[w];addEvent("gift_wish",safeName()+" wishes for "+wish);toast("Gift wish posted: "+wish);}).setNeutralButton("Gift Shop",(d,w)->giftShopPanel()).setNegativeButton("Close",null).show();
    }

    private void findRoomUserPanel(){
        if(!cloudRoom){toast("Open a live Party room first");return;}
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        final EditText search=new EditText(this);search.setHint("Name or user ID");search.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("🔎 Online User Search").setView(search).setNegativeButton("Cancel",null)
            .setNeutralButton("Show all",(d,w)->{if(activeActionVisit187(visit188))showRoomUserResults940("");})
            .setPositiveButton("Search",(d,w)->{if(activeActionVisit187(visit188))showRoomUserResults940(search.getText().toString().trim());}).show();
    }
    private void showRoomUserResults940(String query){
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        String q=query==null?"":query.trim().toLowerCase(java.util.Locale.US);
        List<String> names=new ArrayList<>();List<String> uids=new ArrayList<>();
        if(ownerName!=null&&ownerUid!=null&&memberUids.containsValue(ownerUid)){
            String label="👑 "+ownerName;String hay=(ownerName+" "+ownerUid).toLowerCase(java.util.Locale.US);
            if(q.isEmpty()||hay.contains(q)){names.add(label);uids.add(ownerUid);}
        }
        for(String n:memberNames){
            String uid=memberUids.get(n);if(uid==null||uid.isEmpty()||uids.contains(uid))continue;
            String hay=((n==null?"":n)+" "+uid).toLowerCase(java.util.Locale.US);if(!q.isEmpty()&&!hay.contains(q))continue;
            names.add("👤 "+(n==null?"KING User":n));uids.add(uid);
        }
        if(names.isEmpty()){new AlertDialog.Builder(this).setTitle("Online User Search").setMessage(q.isEmpty()?"No room members loaded.":"No room user matched “"+query+"”.").setPositiveButton("Search again",(d,w)->{if(activeActionVisit187(visit188))findRoomUserPanel();}).setNegativeButton("Close",null).show();return;}
        new AlertDialog.Builder(this).setTitle("Online Users • "+names.size()).setItems(names.toArray(new String[0]),(d,w)->{
            if(!activeActionVisit187(visit188))return;
            String uid=uids.get(w),name=names.get(w).replace("👑 ","").replace("👤 ","");
            if(!memberUids.containsValue(uid)){toast("Member left the Party");return;}
            if(uid.isEmpty()){toast("Profile unavailable");return;}
            if(isModerator()&&user!=null&&!uid.equals(user.getUid()))showProfileMore(uid,name);else memberProfileDialog(uid,name);
        }).setNeutralButton("Search again",(d,w)->{if(activeActionVisit187(visit188))findRoomUserPanel();}).setNegativeButton("Close",null).show();
    }

    private void roomNoticePanel(){
        String msg=(announcement==null||announcement.trim().isEmpty())?"No room notice":announcement;
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("📢 Room Notice").setMessage(msg)
            .setPositiveButton(isModerator()?"Edit":"OK",(d,w)->{if(isModerator())editAnnouncement();})
            .setNeutralButton("History",(d,w)->roomNoticeHistory940())
            .setNegativeButton("Close",null);
        b.show();
    }
    private void roomNoticeHistory940(){
        if(!cloudRoom||db==null||roomId==null){new AlertDialog.Builder(this).setTitle("📢 Notice History").setMessage(announcement==null?"No room notice":announcement).setPositiveButton("OK",null).show();return;}
        db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(120).get().addOnSuccessListener(snap->{
            List<String> rows=new ArrayList<>();
            for(DocumentSnapshot d:snap.getDocuments()){
                if(!"notice".equals(d.getString("type")))continue;
                String text=str(d,"text","");if(text.trim().isEmpty())continue;
                com.google.firebase.Timestamp at=d.getTimestamp("createdAt");String when=at==null?"":new java.text.SimpleDateFormat("dd MMM • HH:mm",java.util.Locale.US).format(at.toDate());
                rows.add((when.isEmpty()?"":when+"  •  ")+text);if(rows.size()>=30)break;
            }
            if(rows.isEmpty())rows.add("Current notice: "+((announcement==null||announcement.trim().isEmpty())?"No room notice":announcement));
            new AlertDialog.Builder(this).setTitle("📢 Notice History").setItems(rows.toArray(new String[0]),null).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast("Notice history unavailable: "+msg(e)));
    }

    private void familyPartyPanel610(){
        LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(10),dp(14),dp(12));root.setBackgroundColor(0xfffaf7fc);
        TextView hero951=tv("👑  FAMILY PARTY",18,0xff302839,true);hero951.setGravity(Gravity.CENTER);hero951.setBackground(bg(0xffffe9b8,16));root.addView(hero951,new LinearLayout.LayoutParams(-1,dp(52)));
        TextView room951=tv(roomName+"\\n"+(cloudRoom?liveMemberCount:Math.max(1,memberNames.size()))+" online  •  "+seatNames.size()+"/"+maxSeats+" seats",13,0xff625b69,true);room951.setGravity(Gravity.CENTER);root.addView(room951,new LinearLayout.LayoutParams(-1,dp(62)));
        LinearLayout grid951=new LinearLayout(this);grid951.setOrientation(LinearLayout.VERTICAL);
        String[] labels951={"👑 Family Center","👥 Invite Family / Friends","🎉 Family Activity","📢 Family Announcement","🏠 Room Info","🎁 Family Gifts"};
        for(int i=0;i<labels951.length;i+=2){LinearLayout row=new LinearLayout(this);for(int j=i;j<Math.min(i+2,labels951.length);j++){final int k=j;TextView v=tv(labels951[j],12,0xff382f43,true);v.setGravity(Gravity.CENTER);v.setBackground(bg(Color.WHITE,13));v.setOnClickListener(x->{if(k==0)openCommunityHub700("Family");else if(k==1)shareRoom();else if(k==2){addEvent("family_activity",safeName()+" started a Family Party activity");toast("Family activity posted to room");}else if(k==3)roomNoticePanel();else if(k==4)new AlertDialog.Builder(this).setTitle("Family Party Room").setMessage("Room: "+roomName+"\\nOnline: "+(cloudRoom?liveMemberCount:Math.max(1,memberNames.size()))+"\\nSeats: "+seatNames.size()+"/"+maxSeats).setPositiveButton("Family Center",(d,w)->openCommunityHub700("Family")).setNegativeButton("Close",null).show();else giftShopPanel();});LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(58),1);cp.setMargins(dp(3),dp(3),dp(3),dp(3));row.addView(v,cp);}grid951.addView(row,new LinearLayout.LayoutParams(-1,dp(64)));}
        root.addView(grid951,new LinearLayout.LayoutParams(-1,-2));
        TextView note951=tv("Family activities, gifts and chat stay inside KING Plus. Open Family Center for members, Lucky Bag and Family Chat.",11,0xff81798b,false);note951.setPadding(dp(8),dp(8),dp(8),dp(8));root.addView(note951,new LinearLayout.LayoutParams(-1,dp(58)));
        new AlertDialog.Builder(this).setTitle("💞 Family Party").setView(root).setNegativeButton("Close",null).show();
    }
    private int fanClubRequestGeneration9998;
    private void fanClubPanel940(){
        if(!cloudRoom||db==null||user==null||ownerUid==null||ownerUid.isEmpty()){toast("Open a live Party room first");return;}
        final String hostUid=ownerUid, account=user.getUid(), openRoom=roomId;
        final int ticket=++fanClubRequestGeneration9998;
        final String relation=KingFollowPolicy9997.key(account,hostUid);
        if(relation==null){toast("Host cannot join their own Fan Club");return;}
        // Exact Follow doc, not a 100-person preview, determines Fan Club membership.
        db.collection("follows").document(relation)
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(member->{
                if(partyUiDead()||ticket!=fanClubRequestGeneration9998||user==null
                    ||!account.equals(user.getUid())||!hostUid.equals(ownerUid)
                    ||!java.util.Objects.equals(openRoom,roomId))return;
                final boolean joined=member.exists()
                    && account.equals(member.getString("followerUid"))
                    && hostUid.equals(member.getString("targetUid"));
                com.google.firebase.firestore.Query fans=db.collection("follows").whereEqualTo("targetUid",hostUid);
                fans.count().get(com.google.firebase.firestore.AggregateSource.SERVER)
                    .addOnSuccessListener(count->{
                        if(partyUiDead()||ticket!=fanClubRequestGeneration9998||!hostUid.equals(ownerUid)
                            ||!java.util.Objects.equals(openRoom,roomId))return;
                        final long total=count.getCount();
                        fans.limit(100).get(com.google.firebase.firestore.Source.SERVER)
                            .addOnSuccessListener(preview->{
                                if(partyUiDead()||ticket!=fanClubRequestGeneration9998||!hostUid.equals(ownerUid)
                                    ||!java.util.Objects.equals(openRoom,roomId))return;
                                List<String> names=new ArrayList<>();
                                for(DocumentSnapshot fan:preview.getDocuments()){
                                    String uid=fan.getString("followerUid"),name=fan.getString("followerName");
                                    if(name==null||name.trim().isEmpty())name=uid==null?"KING Fan":"KING "+uid.substring(0,Math.min(6,uid.length()));
                                    names.add(name);
                                }
                                String[] actions={(joined?"💔 Leave Fan Club":"💜 Join Fan Club"),
                                    "👥 View fans ("+total+")", "🎁 Open Gift Center"};
                                new AlertDialog.Builder(this).setCustomTitle(menuHeader354("💜 "+(ownerName==null?"KING Host":ownerName)+" Fan Club","Fans: "+total+"\n"+(joined?"You follow this host.":"Follow the host to join.")
                                        +(total>100?"\nShowing first 100 members in the preview.":""))).setItems(actions,(dialog,which)->{
                                        if(which==0)toggleFanClub940(joined);
                                        else if(which==1){
                                            if(names.isEmpty())new AlertDialog.Builder(this).setTitle("Fan members").setMessage("No fans yet.").setPositiveButton("OK",null).show();
                                            else new AlertDialog.Builder(this).setTitle("Fan members • "+names.size()+" of "+total)
                                                .setItems(names.toArray(new String[0]),null).setNegativeButton("Close",null).show();
                                        }else giftDialogFor(hostUid,ownerName==null?"Host":ownerName);
                                    }).setNegativeButton("Close",null).show();
                            }).addOnFailureListener(e->{if(!partyUiDead())toast("Fan preview unavailable: "+msg(e));});
                    }).addOnFailureListener(e->{if(!partyUiDead())toast("Fan count unavailable: "+msg(e));});
            }).addOnFailureListener(e->{if(!partyUiDead())toast("Fan membership unavailable: "+msg(e));});
    }
    private void toggleFanClub940(boolean joined){
        if(user==null||db==null||ownerUid==null){toast("Sign in to join Fan Club");return;}
        KingFollowLive9997.toggle(db,user,ownerUid,safeName(),(following,error)->{
            if(isFinishing()||isDestroyed())return;
            if(error!=null){toast("Fan Club could not update: "+msg(error));return;}
            toast(Boolean.TRUE.equals(following)?"Joined Fan Club 💜":"Left Fan Club");
            if(cloudRoom&&roomId!=null)fanClubPanel940();
        });
    }

    private void friendBroadcast610(){
        final String text="Join my KING Plus Party: "+roomName+(roomId==null?"":" • Room "+roomId);
        String[] actions={"📣 Post to KING Square","🔗 Share outside KING Plus","📋 Copy Room ID"};
        new AlertDialog.Builder(this).setTitle("📣 Friend Broadcast").setItems(actions,(d,w)->{
            if(w==0){
                if(!cloudRoom||db==null||user==null){toast("Join a live signed-in Party room first");return;}
                Map<String,Object>m=new HashMap<>();m.put("uid",user.getUid());m.put("name",safeName());m.put("text",text);m.put("topic","Friends");m.put("type","room_broadcast");m.put("roomId",roomId);m.put("roomName",roomName);m.put("createdAt",FieldValue.serverTimestamp());
                db.collection("moments").add(m).addOnSuccessListener(v->{addEvent("friend_broadcast",safeName()+" broadcast this Party to KING Square 📣");toast("Party broadcast posted");}).addOnFailureListener(e->toast("Broadcast failed: "+msg(e)));
            }else if(w==1){
                Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,text);startActivity(Intent.createChooser(i,"Broadcast Party to friends"));
            }else{
                try{android.content.ClipboardManager cm=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(android.content.ClipData.newPlainText("KING Plus room",roomId==null?"":roomId));toast("Room ID copied");}catch(Exception e){toast("Could not copy Room ID");}
            }
        }).setNegativeButton("Close",null).show();
    }
    private void partyMasterHelp610(){
        new AlertDialog.Builder(this).setTitle("📚 Party Master Help").setMessage("Host / Co-host controls\n\n• Lock or unlock seats\n• Approve seat requests\n• Mute or unmute members\n• Kick / ban users\n• Manage room privacy and password\n• Edit room notice\n• View Party Data, ranking and gift history\n• Use KTV, Radio Mic, PK, Games and Interactive Emoji\n\nAll moderation actions use the current KING Plus room/Firebase flow.").setPositiveButton("Open Party Master",(d,w)->partyMasterPanel()).setNegativeButton("Close",null).show();
    }

    private void inviteDialog(){invite347();}
    private void legacyInvite347(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(!cloudRoom||user==null){shareRoom();return;}
        String[] choices={"👥 Invite from Following","🔎 Enter Firebase UID","🔗 Share room link"};
        new AlertDialog.Builder(this).setTitle("Invite to Party").setItems(choices,(d,w)->{
            if(!activeActionVisit187(visit187))return;
            if(w==0)inviteFollowing940();
            else if(w==1)inviteByUid940();
            else shareRoom();
        }).setNegativeButton("Cancel",null).show();
    }
    private void inviteByUid940(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        final EditText e=new EditText(this);e.setHint("Friend Firebase UID");e.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("Invite by UID").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Invite",(d,w)->{
            String uid=e.getText().toString().trim();if(uid.isEmpty()||!activeActionVisit187(visit187))return;sendRoomInvite940(uid,"Friend");
        }).show();
    }
    private void inviteFollowing940(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(db==null||user==null){toast("Firebase sign-in required");return;}
        db.collection("follows").whereEqualTo("followerUid",user.getUid()).limit(80).get().addOnSuccessListener(follows->{
            if(!activeActionVisit187(visit187))return;
            Set<String> ids=new HashSet<>();for(DocumentSnapshot d:follows.getDocuments()){String uid=d.getString("targetUid");if(uid!=null&&!uid.isEmpty()&&!uid.equals(user.getUid())&&!memberUids.containsValue(uid))ids.add(uid);}
            if(ids.isEmpty()){new AlertDialog.Builder(this).setTitle("Invite from Following").setMessage("No followed users are available to invite right now.").setPositiveButton("Invite by UID",(d,w)->{if(activeActionVisit187(visit187))inviteByUid940();}).setNegativeButton("Close",null).show();return;}
            db.collection("public_profiles").limit(100).get().addOnSuccessListener(profiles->{
                if(!activeActionVisit187(visit187))return;
                List<String> labels=new ArrayList<>();List<String> uids=new ArrayList<>();
                for(DocumentSnapshot p:profiles.getDocuments()){String uid=p.getString("uid");if(uid==null||uid.isEmpty())uid=p.getId();if(!ids.contains(uid))continue;labels.add("👤 "+str(p,"displayName","KING User"));uids.add(uid);}
                for(String uid:ids)if(!uids.contains(uid)){labels.add("👤 KING User • Firebase member");uids.add(uid);}
                if(labels.isEmpty()){toast("No followed users available");return;}
                new AlertDialog.Builder(this).setTitle("👥 Invite Following • "+labels.size()).setItems(labels.toArray(new String[0]),(d,w)->{if(activeActionVisit187(visit187))sendRoomInvite940(uids.get(w),labels.get(w).replace("👤 ",""));}).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->toast("Profiles unavailable: "+msg(e)));
        }).addOnFailureListener(e->toast("Following list unavailable: "+msg(e)));
    }
    private void sendRoomInvite940(String uid,String name){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(uid==null||uid.trim().isEmpty()||!activeActionVisit187(visit187)||!cloudRoom||user==null)return;
        final String target=uid.trim(),inviteRoom187=roomId,inviteName187=roomName;
        if(target.equals(user.getUid())||!KingDocumentId10036.valid(target)){toast("Choose another member");return;}
        if(roomPrivate&&!isModerator()){toast("Only hosts can invite to this private room");return;}
        final String key=inviteKey359(target);
        if(sent359.containsKey(key)){toast("Invitation already sent");return;}
        if(!sending347.add(key)){toast("Sending invitation…");return;}
        redrawInvite359();
        Runnable send=()->{if(!activeActionVisit187(visit187)){finishInvite359(key,false);return;}
            CloudBackend.sendRoomInvite(target,inviteRoom187,inviteName187,(allowed,reason)->{
                if(!allowed||!activeActionVisit187(visit187)){
                    finishInvite359(key,false);
                    if(activeActionVisit187(visit187))toast(reason);
                    return;
                }
                sendCard347(target,name,inviteRoom187,inviteName187,visit187,key);
            });
        };
        if(roomPrivate&&isModerator()&&db!=null){
            Map<String,Object> grant=new HashMap<>();grant.put("uid",target);grant.put("grantedBy",user.getUid());grant.put("entryEpoch",roomEntryEpoch9936);grant.put("createdAt",FieldValue.serverTimestamp());
            db.collection("live_rooms").document(roomId).collection("access").document(target).set(grant)
                .addOnSuccessListener(v->send.run()).addOnFailureListener(x->{finishInvite359(key,false);if(activeActionVisit187(visit187))toast("Private invite failed: "+msg(x));});
        }else send.run();
    }
    static String reason366(String category,String room,String message,String details){
        String text=category+" | room "+room+(message==null?"":" | message "+message);
        if(!details.trim().isEmpty())text+=" | "+details.trim();
        if(text.length()<=240)return text;
        return text.substring(0,Character.isHighSurrogate(text.charAt(239))?239:240);
    }
    private void report366(String target,String message){
        if(user==null||!cloudRoom||!KingDocumentId10036.valid(target)||target.equals(user.getUid())){
            toast("Select another signed-in member to report");return;
        }
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String room=roomId;
        String[] reasons={"Child safety","Harassment or threats","Sexual content","Hate or discrimination","Scam or spam","Other"};
        new AlertDialog.Builder(this).setTitle(message==null?"Report member":"Report message")
            .setItems(reasons,(d,i)->{
                if(!activeActionVisit187(visit))return;
                EditText details=new EditText(this);details.setHint("Optional details");details.setMaxLines(4);
                details.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(140)});
                new AlertDialog.Builder(this).setTitle(reasons[i]).setView(details)
                    .setMessage("Send this report to KING Plus moderation? Your account will retain a receipt.")
                    .setNegativeButton("Cancel",null).setPositiveButton("Submit report",(dialog,w)->{
                        if(!activeActionVisit187(visit))return;
                        if(!KingNetwork.online(this)){toast("Connect to submit a report");return;}
                        CloudSync.submitReport(this,target,reason366(reasons[i],room,message,details.getText().toString()),
                            (ok,result)->runOnUiThread(()->{if(activeActionVisit187(visit))toast(result);}));
                    }).show();
            }).setNegativeButton("Cancel",null).show();
    }
    private void reportHost(){report366(ownerUid,null);}
    /**
     * Cross-device Block Host uses the SAME document ID/schema as
     * KingPublicProfileActivity.blockId(). Requires Firebase auth and server.
     * A successful write syncs the block list; it does NOT by itself enforce
     * blocking in every chat/room screen. Never report offline fake success.
     */
    private boolean blockPartyPending=false;
    private void blockHost(){
        if(!cloudRoom||db==null||user==null||ownerUid==null||ownerUid.trim().isEmpty()){
            toast("Sign in to a real Party Room to block its host");return;
        }
        blockPartyAccount(ownerUid.trim(),ownerName);
    }
    private void blockPartyAccount(String target,String name){
        if(!cloudRoom||db==null||user==null||target==null||target.trim().isEmpty()){
            toast("Join a live Party to block an account");return;
        }
        final String accountUid=user.getUid();
        if(accountUid.equals(target)){toast("You cannot block yourself");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        if(!activeActionVisit187(visit)||blockPartyPending)return;
        new AlertDialog.Builder(this).setTitle("Block "+(name==null?"member":name)+"?")
            .setMessage("Hide their Party messages and prevent new private messages. This does not kick the member or mute their Party audio.")
            .setNegativeButton("Cancel",null).setPositiveButton("Block",(dialog,which)->{
                if(!activeActionVisit187(visit)||blockPartyPending)return;
                if(!KingNetwork.online(this)){toast("Connect to save the block");return;}
                blockPartyPending=true;
                db.collection("blocks").whereEqualTo("ownerUid",accountUid).whereEqualTo("targetUid",target)
                    .limit(1).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(existing->{
                        if(!activeActionVisit187(visit)){blockPartyPending=false;return;}
                        if(!existing.isEmpty()){blockPartyPending=false;toast("Already on your account's blocked list");return;}
                        Map<String,Object> values=new HashMap<>();values.put("ownerUid",accountUid);
                        values.put("targetUid",target);values.put("createdAt",FieldValue.serverTimestamp());
                        db.collection("blocks").document(accountUid+"_"+target).set(values)
                            .addOnSuccessListener(saved->{blockPartyPending=false;if(activeActionVisit187(visit))toast("Account Block List updated");})
                            .addOnFailureListener(error->{blockPartyPending=false;if(activeActionVisit187(visit))toast("Block not confirmed. Retry online.");});
                    }).addOnFailureListener(error->{blockPartyPending=false;if(activeActionVisit187(visit))toast("Block list unavailable. Retry online.");});
            }).show();
    }
    private void editAnnouncement(){final KingPartyActionVisit187 visit187=captureActionVisit187();final EditText e=new EditText(this);e.setText(announcement);new AlertDialog.Builder(this).setTitle("Room announcement").setView(e).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{if(!activeActionVisit187(visit187)||!isModerator())return;String s=e.getText().toString().trim();if(s.isEmpty())return;if(s.length()>220)s=s.substring(0,220);final String notice940=s;if(cloudRoom){saveRoomValue215("announcement",notice940,()->addEvent("notice",safeName()+" • "+notice940));}else{announcement=notice940;prefs.edit().putString("notice_"+roomId,notice940).apply();if(announcementLabel!=null)announcementLabel.setText("📢  "+notice940);}}).show();}
    private void setRoomFlag(String key,boolean value){
        if(!isModerator()){toast("Host/co-host only");return;}
        if(!cloudRoom){
            if("locked".equals(key))roomLocked=value;else muteAll=value;
            prefs.edit().putBoolean(("locked".equals(key)?"locked_":"mute_")+roomId,value).apply();
            toast("Room updated");return;
        }
        if(db==null||user==null||roomId==null){toast("Live Party connection required");return;}
        final String room10020=roomId,actor10020=user.getUid();
        final int visit10020=presenceGeneration967;
        if(!isActivePresence967(room10020,actor10020,visit10020)){toast("Room changed");return;}
        final DocumentReference roomRef10020=db.collection("live_rooms").document(room10020);
        roomRef10020.update(key,value,"updatedAt",FieldValue.serverTimestamp())
            .addOnSuccessListener(done->{
                if(!isActivePresence967(room10020,actor10020,visit10020)||!isModerator())return;
                toast(value?("muteAll".equals(key)?"Room microphones muted":"Room updated"):"Room updated");
                if("muteAll".equals(key)&&value)muteExistingRoomSeats10020(room10020,actor10020,visit10020);
            }).addOnFailureListener(e->{
                if(isActivePresence967(room10020,actor10020,visit10020))
                    toast("Could not update room: "+msg(e));
            });
    }
    // Each live occupant is checked at write time. A seat reassigned on a
    // second phone cannot be muted using a stale server snapshot.
    private void muteExistingRoomSeats10020(String room10020,String actor10020,int visit10020){
        if(!isActivePresence967(room10020,actor10020,visit10020)||!isModerator()||db==null)return;
        final DocumentReference roomRef10020=db.collection("live_rooms").document(room10020);
        roomRef10020.collection("seats").get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(seats10020->{
                if(!isActivePresence967(room10020,actor10020,visit10020)||!isModerator())return;
                for(DocumentSnapshot previous10020:seats10020.getDocuments()){
                    final String uid10020=previous10020.getString("uid");
                    if(uid10020==null||uid10020.isEmpty()
                        ||!Boolean.TRUE.equals(previous10020.getBoolean("micOn")))continue;
                    db.runTransaction(tx10020->{
                        DocumentSnapshot liveRoom10020=tx10020.get(roomRef10020);
                        DocumentSnapshot liveSeat10020=tx10020.get(previous10020.getReference());
                        if(!liveRoom10020.exists()||Boolean.TRUE.equals(liveRoom10020.getBoolean("closed"))
                            ||!Boolean.TRUE.equals(liveRoom10020.getBoolean("muteAll")))
                            return false;
                        if(!liveSeat10020.exists()||!uid10020.equals(liveSeat10020.getString("uid"))
                            ||!Boolean.TRUE.equals(liveSeat10020.getBoolean("micOn")))return false;
                        tx10020.update(previous10020.getReference(),"micOn",false);
                        return true;
                    }).addOnFailureListener(err->{
                        if(isActivePresence967(room10020,actor10020,visit10020))
                            toast("Some microphones could not be muted. Reopen the room controls.");
                    });
                }
            }).addOnFailureListener(err->{
                if(isActivePresence967(room10020,actor10020,visit10020))
                    toast("Could not read live mic seats. Please retry.");
            });
    }
    private void setRoomValue(String key,Object value){saveRoomValue215(key,value,null);}
    private void saveRoomValue215(String key,Object value,Runnable confirmed){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen||!isModerator()){toast("Live room moderator connection required");return;}
        if(("name".equals(key)||"category".equals(key))&&!isOwner()){toast("Room owner permission required");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final DocumentReference ref=db.collection("live_rooms").document(roomId);
        ref.update(key,value,"updatedAt",FieldValue.serverTimestamp())
            .addOnSuccessListener(done->{if(activeActionVisit187(visit)&&isModerator()){toast("Room setting saved");if(confirmed!=null)confirmed.run();}})
            .addOnFailureListener(e->{if(activeActionVisit187(visit))toast("Room setting not saved: "+msg(e));});
    }
    private void closeRoom(){
        if(!isOwner()){toast("Host only");return;}
        if(!cloudRoom){leaveRoom();return;}
        if(db==null||user==null||roomId==null){toast("Room connection required");return;}
        final String closedRoom10020=roomId,owner10020=user.getUid();
        final int visit10020=presenceGeneration967;
        DocumentReference ref10020=db.collection("live_rooms").document(closedRoom10020);
        db.runTransaction(tx10020->{
            DocumentSnapshot live10020=tx10020.get(ref10020);
            if(!live10020.exists()||!owner10020.equals(live10020.getString("ownerUid")))
                throw new IllegalStateException("You are no longer this room's host");
            if(Boolean.TRUE.equals(live10020.getBoolean("closed")))return false;
            tx10020.update(ref10020,"closed",true,"updatedAt",FieldValue.serverTimestamp());
            return true;
        }).addOnSuccessListener(done->{
            if(isActivePresence967(closedRoom10020,owner10020,visit10020)){
                toast("Party room closed");leaveRoom();
            }
        }).addOnFailureListener(err->{
            if(isActivePresence967(closedRoom10020,owner10020,visit10020))
                toast("Room was NOT closed: "+msg(err));
        });
    }

    private boolean categoryMatches(String selected,String category){
        if(selected==null||"All".equalsIgnoreCase(selected)||"Hot".equalsIgnoreCase(selected))return true;
        if("Music".equalsIgnoreCase(selected))return "Music".equalsIgnoreCase(category)||"Sing".equalsIgnoreCase(category)||"KTV".equalsIgnoreCase(category)||"Radio".equalsIgnoreCase(category);
        if("KTV".equalsIgnoreCase(selected)||"Radio".equalsIgnoreCase(selected)||"PK".equalsIgnoreCase(selected)||"Pick Me".equalsIgnoreCase(selected)||"Family".equalsIgnoreCase(selected))return selected.equalsIgnoreCase(category);
        if("Game".equalsIgnoreCase(selected))return "Game".equalsIgnoreCase(category)||"PK".equalsIgnoreCase(category)||"Pick Me".equalsIgnoreCase(category);
        if("Video".equalsIgnoreCase(selected))return "Multi Video".equalsIgnoreCase(category)||"Video".equalsIgnoreCase(category);
        if("Event".equalsIgnoreCase(selected))return "Event".equalsIgnoreCase(category)||"Birthday".equalsIgnoreCase(category)||"Wedding".equalsIgnoreCase(category)||"Family".equalsIgnoreCase(category);
        if("Team Up".equalsIgnoreCase(selected))return "Team Up".equalsIgnoreCase(category)||"TeamUp".equalsIgnoreCase(category)||"Gang Up".equalsIgnoreCase(category);
        return selected.equalsIgnoreCase(category);
    }
    private int themeAccentFor954(String theme){if("KTV".equals(theme))return 0xff5ca7ff;if("PK".equals(theme))return 0xffff6c83;if("Love".equals(theme))return 0xffff70b2;if("Game".equals(theme))return 0xff55dda4;if("Royal".equals(theme))return 0xffffd76a;if("Neon".equals(theme))return 0xff35e8ff;if("Galaxy".equals(theme))return 0xffa887ff;if("Festival".equals(theme))return 0xffff946e;if("Ice".equals(theme))return 0xff7de8ff;return 0xff35e6b3;}
    private int themeAccent954(){return themeAccentFor954(roomTheme);}
    private String themeIcon954(){if("KTV".equals(roomTheme))return "🎤";if("PK".equals(roomTheme))return "⚔️";if("Love".equals(roomTheme))return "💗";if("Game".equals(roomTheme))return "🎮";if("Royal".equals(roomTheme))return "👑";if("Neon".equals(roomTheme))return "💡";if("Galaxy".equals(roomTheme))return "🌌";if("Festival".equals(roomTheme))return "🎉";if("Ice".equals(roomTheme))return "❄️";return "✨";}
    private TextView partyStatCard954(String icon,String value,String label){TextView t=tv(icon+"\\n"+value+"\\n"+label,11,0xff302b35,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(Color.WHITE,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(80),1);lp.setMargins(dp(3),dp(3),dp(3),dp(3));return t;}
    private void addPartyStat954(LinearLayout root,String icon,String label,String value){LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(12),dp(4),dp(12),dp(4));row.setBackground(bg(0xfff6f3f8,13));TextView a=tv(icon+"  "+label,13,0xff39323f,true);row.addView(a,new LinearLayout.LayoutParams(0,dp(46),1));TextView b=tv(value,13,0xff6d527f,true);b.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);row.addView(b,new LinearLayout.LayoutParams(dp(150),dp(46)));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(52));rp.setMargins(0,dp(3),0,dp(3));root.addView(row,rp);}

    private int themeBackground(){
        if("KTV".equals(roomTheme))return 0xff101d46;
        if("PK".equals(roomTheme))return 0xff321b50;
        if("Love".equals(roomTheme))return 0xff3d1830;
        if("Game".equals(roomTheme))return 0xff16382f;
        if("Royal".equals(roomTheme))return 0xff28194d;
        if("Neon".equals(roomTheme))return 0xff081d29;
        if("Galaxy".equals(roomTheme))return 0xff100d2f;
        if("Festival".equals(roomTheme))return 0xff401529;
        if("Ice".equals(roomTheme))return 0xff17485d;
        return BG2;
    }
    private void membersDialog(){
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        List<String> labels=new ArrayList<>(); List<String> ids=new ArrayList<>();
        if(cloudRoom){
            if(memberNames.isEmpty()){labels.add("No members loaded");ids.add("");}
            else for(String n:memberNames){labels.add(n);String uid=memberUids.get(n);ids.add(uid==null?"":uid);}
        } else {
            labels.add(ownerName+" • Host"); ids.add("");
            for(int i=1;i<=maxSeats;i++){String n=seatNames.get(i);if(n!=null&&!labels.contains(n)){labels.add(n);ids.add("");}}
        }
        new AlertDialog.Builder(this).setTitle(isModerator()?"👥 Members • tap a member to manage":"👥 Room members").setItems(labels.toArray(new String[0]),(d,w)->{
            if(!activeActionVisit187(visit188))return;
            String uid=ids.get(w); if(!cloudRoom||uid.isEmpty()){toast(labels.get(w));return;}
            if(!memberUids.containsValue(uid)){toast("Member left the Party");return;}
            if(isModerator()&&user!=null&&!uid.equals(user.getUid())&&!uid.equals(ownerUid))showProfileMore(uid,labels.get(w));
            else memberProfileDialog(uid,labels.get(w));
        }).setNegativeButton("Close",null).show();
    }
    private void openSeatProfile(int no){
        String name=seatNames.get(no);if(name==null)return;String uid=seatUids.get(no);
        if(uid!=null&&!uid.isEmpty()){showRichProfile(uid,name,uid.equals(ownerUid));return;}
        seatUserMenu(no);
    }

    private void seatUserMenu(int no){
        String name=seatNames.get(no); if(name==null)return; String uid=seatUids.get(no);
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;final boolean menuCloud=cloudRoom;
        List<String> items=new ArrayList<>(); items.add("💬 Private chat"); items.add("🎁 Send gift"); items.add("＋ Follow"); items.add("⚑ Report");
        if(isModerator()){
            items.add(Boolean.FALSE.equals(seatMics.get(no))?"🎤 Unmute seat":"🔇 Mute seat");
            items.add("↔ Move to another seat"); items.add("⬇ Remove from seat"); items.add("🚪 Kick from room"); items.add("🚫 Ban from room");
        }
        if(isOwner()&&uid!=null&&!uid.isEmpty()&&!uid.equals(ownerUid))items.add("👑 Co-host role");
        String[] a=items.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle(name+" • Seat "+no).setItems(a,(d,w)->{
            if(menuCloud?!seatMenuCurrent182(menuRoom,menuActor,menuVisit,no,uid):cloudRoom||!java.util.Objects.equals(menuRoom,roomId)){
                toast("Room or seat changed. Reopen the menu.");return;
            }
            String x=a[w];
            if(x.contains("Private chat"))openPrivateChat(uid,name);
            else if(x.contains("Send gift"))giftDialogFor(uid==null?"":uid,name);
            else if(x.contains("Follow"))followUser(uid,name);
            else if(x.contains("Report"))reportUser(uid,name);
            else if(x.contains("Mute seat")||x.contains("Unmute seat"))hostToggleSeat(no);
            else if(x.contains("Move to another seat"))moveUserToSeatDialog(uid,name,no);
            else if(x.contains("Remove"))hostRemoveSeat(no);
            else if(x.contains("Kick"))kickUser(uid,name);
            else if(x.contains("Ban"))banUser(uid,name);
            else if(x.contains("Co-host"))coHostDialog(uid,name);
        }).setNegativeButton("Close",null).show();
    }
    private void memberUserMenu(String uid,String name){ memberProfileDialog(uid,name); }
    private void memberProfileDialog(String uid,String name){
        if(uid==null||uid.trim().isEmpty())return;
        showRichProfile(uid,name,false);
    }
    private void showRichProfile(String uid,String name,boolean host){
        if(!KingDocumentId10036.valid(uid))return;
        final String display=safe(name,"KING User");
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            openFullRoomProfile(uid,display,host);
            return;
        }
        final String activeRoom=roomId,viewer=user.getUid();
        final int visit=presenceGeneration967;
        final boolean self=viewer.equals(uid);
        final boolean targetHost=uid.equals(ownerUid);
        final boolean canReadRole=self||isModerator();

        if(memberProfileSheet!=null)memberProfileSheet.dismiss();
        ScrollView scroll=new ScrollView(this);
        LinearLayout card=new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14),dp(16),dp(14),dp(12));
        card.setBackground(royalNeon9924(0xfffff3dd,Color.WHITE,0xffedc479,24));
        scroll.addView(card);
        FrameLayout header=new FrameLayout(this);
        card.addView(header,new LinearLayout.LayoutParams(-1,dp(126)));
        FrameLayout portrait=new FrameLayout(this);
        portrait.setBackground(royalNeon9924(0xfffff4bc,0xffb36b13,0xfffffbdb,50));
        portrait.setPadding(dp(3),dp(3),dp(3),dp(3));
        header.addView(portrait,new FrameLayout.LayoutParams(dp(122),dp(122),Gravity.CENTER));
        ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.CENTER_CROP);KingCrop247.round(photo);
        portrait.addView(photo,new FrameLayout.LayoutParams(-1,-1));
        TextView initial=tv(display.substring(0,display.offsetByCodePoints(0,1)),26,Color.WHITE,true);
        initial.setGravity(Gravity.CENTER);initial.setBackground(bg(0xff603525,46));
        portrait.addView(initial,new FrameLayout.LayoutParams(-1,-1));
        loadProfilePhoto(photo,initial,chatProfilePhotos199.getOrDefault(uid,memberPhotos540.get(uid)));
        KingWear316.apply(portrait,roomFrame241(uid));
        KingWear316.watch(portrait,uid,photo);
        KingLiveDp331.bind(portrait,uid);
        LinearLayout couple=new LinearLayout(this);couple.setGravity(Gravity.CENTER);
        couple.setVisibility(View.GONE);
        FrameLayout.LayoutParams params247=new FrameLayout.LayoutParams(-2,dp(56),Gravity.CENTER);
        params247.leftMargin=dp(80);header.addView(couple,params247);
        TextView nickname=bioLine247(card,display,21);
        String role=targetHost?"Host":self?"You":"Room member";
        TextView roleLabel=bioLine247(card,role,13);
        LinearLayout badges=new LinearLayout(this);badges.setGravity(Gravity.CENTER);
        card.addView(badges,new LinearLayout.LayoutParams(-1,-2));
        TextView levelLabel=tv("VIP —",13,Color.WHITE,true),userLevel=tv("Lv. —",13,Color.WHITE,true);
        TextView shine=new TextView(this){
            private final android.graphics.Paint light=new android.graphics.Paint();
            @Override protected void onDraw(android.graphics.Canvas c){
                super.onDraw(c);
                float x=((android.os.SystemClock.uptimeMillis()%2200)/2200f*2f-.4f)*getWidth();
                light.setShader(new android.graphics.LinearGradient(x-dp(17),0,x+dp(17),dp(10),
                    new int[]{0x00ffffff,0xaaffffff,0x00ffffff},null,android.graphics.Shader.TileMode.CLAMP));
                c.drawRoundRect(0,0,getWidth(),getHeight(),dp(12),dp(12),light);
                if(isShown())postInvalidateDelayed(35);
            }
        };
        shine.setTextColor(0xffffe69b);shine.setTextSize(14);shine.setTypeface(Typeface.DEFAULT_BOLD);
        shine.setBackground(royalNeon9924(0xff912864,0xff361648,0xffd9a64b,12));shine.setVisibility(View.GONE);
        levelLabel.setBackground(bg(0xff146eae,10));userLevel.setBackground(bg(0xffc53c5d,10));
        for(TextView badge:new TextView[]{shine,levelLabel,userLevel}){
            badge.setGravity(Gravity.CENTER);badge.setPadding(dp(9),dp(6),dp(9),dp(6));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.setMargins(dp(3),dp(3),dp(3),dp(3));badges.addView(badge,lp);
        }
        TextView idLabel=bioLine247(card,"",14),fans=bioLine247(card,"",14);
        LinearLayout stats=new LinearLayout(this);card.addView(stats,new LinearLayout.LayoutParams(-1,-2));
        TextView vipStat=tv("VIP level\n—",13,0xff922740,true),sent=tv("Contribution\n—",13,0xff00665c,true),received=tv("Charisma\n—",13,0xff954700,true);
        for(TextView cell:new TextView[]{vipStat,sent,received}){
            cell.setGravity(Gravity.CENTER);cell.setBackground(bg(cell==vipStat?0xffffeaea:cell==sent?0xffdcfff4:0xfffff3cd,12));
            cell.setPadding(dp(2),dp(10),dp(2),dp(10));cell.setLineSpacing(dp(4),1);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(6),dp(2),dp(3));stats.addView(cell,lp);
        }
        bioLine247(card,"Gifts in the latest 150 room events",11);
        TextView medalLabel=bioLine247(card,"",16),about=bioLine247(card,"",15);
        about.setTypeface(Typeface.DEFAULT);about.setLineSpacing(dp(3),1);
        KingLive247.watch(nickname,"king_vip_identity_grants/"+uid,g->{
            KingVipIdentityStyle.applyGrant(g,nickname,idLabel);KingShop247.bind(portrait,g);
            if(idLabel.length()>0)idLabel.setVisibility(View.VISIBLE);
        });
        final boolean[] owner335={uid.equals(verifiedOwner235)};
        final String[] normalLevel335={"Lv. —"};
        KingLive247.watch(about,"public_profiles/"+uid,p->{
            if(p==null||!p.exists())return;
            KingCrop247.round(photo);KingWear316.apply(portrait,KingWear316.selected(p));
            nickname.setText(safe(p.getString("displayName"),display));
            String url=p.getString("photoUrl");
            if(url!=null&&!url.isEmpty())loadProfilePhoto(photo,initial,url);
            String id=KingPublicId9996.verified(p.getString("publicId"));
            if(id!=null&&!idLabel.getText().toString().contains("VIP")){idLabel.setText("ID  "+id);idLabel.setVisibility(View.VISIBLE);}
            List<String> values=new ArrayList<>();
            long shownLevel=p.get("level") instanceof Long?p.getLong("level"):memberLevel720.getOrDefault(uid,1);
            normalLevel335[0]="Lv. "+Math.max(1,Math.min(60,shownLevel));
            userLevel.setText(owner335[0]?"Lv. 60":normalLevel335[0]);
            String birthday=p.getString("birthday");
            if(birthday!=null)for(String pattern:new String[]{"uuuu-MM-dd","dd/MM/uuuu","dd-MM-uuuu"}){
                try{
                    java.time.LocalDate date=java.time.LocalDate.parse(birthday.trim(),java.time.format.DateTimeFormatter.ofPattern(pattern,java.util.Locale.ROOT).withResolverStyle(java.time.format.ResolverStyle.STRICT));
                    int age=java.time.Period.between(date,java.time.LocalDate.now()).getYears();
                    if(age>0&&age<121)values.add(Integer.toString(age));break;
                }catch(java.time.format.DateTimeParseException ignored){}
            }
            for(String field:new String[]{"gender","country","hometown","tags"}){
                Object value=p.get(field);
                if(value instanceof String&&!((String)value).trim().isEmpty()&&!"Not specified".equals(value))values.add(((String)value).trim());
            }
            String text=(android.text.TextUtils.join("  ·  ",values)+"\n"+safe(p.getString("bio"),"")).trim();
            about.setText(text);about.setVisibility(text.isEmpty()?View.GONE:View.VISIBLE);
        });
        final DocumentSnapshot[] prestige335={null};
        Runnable drawRanks335=()->{
            DocumentSnapshot g=prestige335[0];
            int verified=owner335[0]?30:KingLiveDp331.vip(g);
            userLevel.setText(owner335[0]?"Lv. 60":normalLevel335[0]);
            String tierText=verified>=0?"VIP "+verified:g!=null&&!g.exists()?"VIP 0":"VIP —";
            levelLabel.setText(tierText);vipStat.setText("VIP level\n"+tierText);
            int svip=verified>=0?Math.max(g!=null&&g.get("nobleLevel") instanceof Long?g.getLong("nobleLevel").intValue():0,LevelSystem.svipFor(verified)):0;
            shine.setVisibility(svip>0?View.VISIBLE:View.GONE);
            shine.setText("✦ SVIP "+svip);
        };
        KingOwner335.watch(levelLabel,uid,isVerified->{
            owner335[0]=isVerified;
            drawRanks335.run();
        });
        KingLive247.watch(levelLabel,"king_public_prestige/"+uid,g->{
            prestige335[0]=g;
            drawRanks335.run();
        });
        AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).create();
        com.google.firebase.firestore.ListenerRegistration giftStats=db.collection("live_rooms").document(activeRoom).collection("events")
            .orderBy("createdAt",Query.Direction.DESCENDING).limit(150).addSnapshotListener((batch,error)->{
                if(!dialog.isShowing()||!isActivePresence967(activeRoom,viewer,visit))return;
                if(batch==null||batch.getMetadata().isFromCache())return;
                long contribution=0,charisma=0;
                for(DocumentSnapshot event:batch.getDocuments()){
                    if(event.getMetadata().hasPendingWrites()||!"gift".equals(event.get("type"))||!(event.get("giftValue") instanceof Long))continue;
                    long value=event.getLong("giftValue");if(value<=0)continue;
                    if(uid.equals(event.get("actorUid")))contribution+=value;
                    if(uid.equals(event.get("targetUid")))charisma+=Math.max(1,value/10);
                }
                sent.setText("Contribution\n"+compactNumber(contribution));
                received.setText("Charisma\n"+compactNumber(charisma));
            });
        final int[] ticket={0};
        KingLive247.watch(header,"cp_card_changes/"+uid,snapshot->{
            final int request=++ticket[0];couple.setVisibility(View.GONE);couple.removeAllViews();
            if(snapshot==null||!dialog.isShowing())return;
            java.util.function.BooleanSupplier current=()->request==ticket[0]&&memberProfileSheet==dialog&&dialog.isShowing()&&isActivePresence967(activeRoom,viewer,visit);
            Map<String,Object> args=new HashMap<>();args.put("action","roomCouple");args.put("peer",uid);args.put("room",activeRoom);
            com.google.firebase.functions.FirebaseFunctions.getInstance().getHttpsCallable("cp236").call(args)
                .addOnSuccessListener(response->{
                    if(!current.getAsBoolean()||!(response.getData() instanceof Map))return;
                    Object raw=((Map<?,?>)response.getData()).get("partner");
                    if(!(raw instanceof String)||!KingDocumentId10036.valid((String)raw)||uid.equals(raw))return;
                    String partner=(String)raw;
                    db.collection("public_profiles").document(partner).get(com.google.firebase.firestore.Source.SERVER)
                        .addOnSuccessListener(peer->{
                            if(!current.getAsBoolean()||!peer.exists()||peer.getMetadata().hasPendingWrites())return;
                            String title=safe(peer.getString("displayName"),"Partner");
                            TextView heart=tv("♥",22,0xffc3164c,true);heart.setGravity(Gravity.CENTER);heart.setPadding(0,0,0,0);
                            couple.addView(heart,new LinearLayout.LayoutParams(dp(24),-1));
                            KingProfileAvatar other=new KingProfileAvatar(this,title,16);
                            KingWear316.watch(other,partner,other.photo);
                            loadProfilePhoto(other.photo,other.initial,peer.getString("photoUrl"));
                            couple.addView(other,new LinearLayout.LayoutParams(dp(50),dp(50)));
                            couple.setContentDescription("Couple CP • "+title);
                            couple.setOnClickListener(v->runMemberProfileAction(dialog,activeRoom,viewer,visit,
                                ()->openFullRoomProfile(partner,title,partner.equals(ownerUid))));
                            couple.setVisibility(View.VISIBLE);
                        });
                });
        });
        db.collection("follows").whereEqualTo("targetUid",uid).count().get(com.google.firebase.firestore.AggregateSource.SERVER)
            .addOnSuccessListener(count->{if(dialog.isShowing()&&isActivePresence967(activeRoom,viewer,visit)){
                fans.setText(count.getCount()+" Fans");fans.setVisibility(View.VISIBLE);
            }});
        memberProfileSheet=dialog;
        Runnable profile=()->openFullRoomProfile(uid,display,targetHost);
        Runnable guardedProfile=()->runMemberProfileAction(dialog,activeRoom,viewer,visit,profile);
        header.setOnClickListener(v->guardedProfile.run());
        LinearLayout actions=new LinearLayout(this);
        card.addView(actions,new LinearLayout.LayoutParams(-1,-2));
        if(self&&mySeat>0&&viewer.equals(seatUids.get(mySeat))){
            final int myProfileSeat=mySeat;
            TextView leave=addMemberProfileAction(actions,"Leave The Mic",()->runMemberProfileAction(dialog,activeRoom,viewer,visit,()->{
                if(mySeat==myProfileSeat&&viewer.equals(seatUids.get(myProfileSeat)))changeCloudSeat190(myProfileSeat,true);
            }));
            leave.setBackground(royalNeon9924(0xff00999d,0xff038a91,0xff00a9ba,25));
            leave.setTextColor(Color.WHITE);leave.setTextSize(17);
        }else addMemberProfileAction(actions,"Open profile",guardedProfile);
        if(!self){
            addMemberProfileAction(actions,"Message",()->runMemberProfileAction(dialog,activeRoom,viewer,visit,
                ()->openPrivateChat(uid,display)));
            addMemberProfileAction(actions,"Send gift",()->runMemberProfileAction(dialog,activeRoom,viewer,visit,
                ()->giftDialogFor(uid,display)));
            LinearLayout options=new LinearLayout(this);
            card.addView(options,new LinearLayout.LayoutParams(-1,-2));
            TextView follow=addMemberProfileAction(options,"Follow",()->{});
            follow.setEnabled(false);
            follow.setOnClickListener(v->{
                if(dialog.isShowing()&&isActivePresence967(activeRoom,viewer,visit))
                    toggleProfileFollow(uid,display,follow);
            });
            addMemberProfileAction(options,isModerator()&&!targetHost?"Room controls":"More",
                ()->runMemberProfileAction(dialog,activeRoom,viewer,visit,()->showProfileMore(uid,display)));
            db.collection("follows").document(viewer+"__"+uid).get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(record->{
                    if(!dialog.isShowing()||!isActivePresence967(activeRoom,viewer,visit))return;
                    follow.setText(record.exists()?"Following":"Follow");
                    follow.setEnabled(true);
                })
                .addOnFailureListener(error->{
                    if(dialog.isShowing()&&isActivePresence967(activeRoom,viewer,visit))
                        follow.setText("Follow unavailable");
                });
        }
        db.collection("king_worn_medals").document(uid).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(record->{
                if(!dialog.isShowing()||!isActivePresence967(activeRoom,viewer,visit))return;
                KingMedals medal=KingMedals.find(record.getString("medal"));
                if(medal!=null){
                    medalLabel.setText(medal.icon+"  "+medal.label);
                    medalLabel.setVisibility(View.VISIBLE);
                }
            });
        if(!targetHost&&canReadRole){
            db.collection("live_rooms").document(activeRoom).collection("roles").document(uid)
                .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(record->{
                    if(!dialog.isShowing()||!isActivePresence967(activeRoom,viewer,visit))return;
                    if("cohost".equals(record.getString("role")))roleLabel.setText(self?"You · Co-host":"Co-host");
                });
        }
        dialog.setOnDismissListener(d->{giftStats.remove();if(memberProfileSheet==dialog)memberProfileSheet=null;});
        dialog.show();
        android.view.Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
            window.setLayout(-1,-2);
            window.setGravity(Gravity.BOTTOM);
        }
    }

    private TextView bioLine247(LinearLayout card,String value,int size){
        TextView view=tv(value,size,0xff572d1d,true);
        view.setGravity(Gravity.CENTER);view.setPadding(dp(4),dp(3),dp(4),dp(3));
        view.setVisibility(value.isEmpty()?View.GONE:View.VISIBLE);
        card.addView(view,new LinearLayout.LayoutParams(-1,-2));return view;
    }
    private TextView addMemberProfileAction(LinearLayout row,String label,Runnable action){
        TextView button=tv(label,13,0xff3f2016,true);
        button.setGravity(Gravity.CENTER);
        button.setBackground(bg(0xffffe5a8,12));
        button.setOnClickListener(v->action.run());
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(0,dp(48),1);
        params.setMargins(dp(3),dp(6),dp(3),0);
        row.addView(button,params);
        return button;
    }

    private void runMemberProfileAction(AlertDialog dialog,String room,String viewer,int visit,Runnable action){
        if(!dialog.isShowing()||!isActivePresence967(room,viewer,visit))return;
        dialog.dismiss();
        action.run();
    }

    private void openFullRoomProfile(String uid,String display,boolean host){
        logProfileVisit750(uid);
        Intent page=new Intent(this,KingPublicProfileActivity.class);
        page.putExtra("uid",uid);
        page.putExtra("name",display);
        page.putExtra("roomId",roomId);
        page.putExtra("roomRole",host?"HOST":"MEMBER");
        if(cloudRoom&&memberSeen){
            roomProfileVisit=presenceGeneration967;
            roomProfileTarget=uid;
            page.putExtra("returnRoomGift",true);
            startActivityForResult(page,ROOM_PROFILE_GIFT_REQUEST);
        }else startActivity(page);
    }

    private String compactNumber(long value){if(value>=1000000L)return String.format(java.util.Locale.US,"%.1fM",value/1000000.0);if(value>=1000L)return String.format(java.util.Locale.US,"%.1fK",value/1000.0);return String.valueOf(Math.max(0L,value));}
    private void logProfileVisit750(String targetUid){if(user==null||db==null||targetUid==null||targetUid.isEmpty()||targetUid.equals(user.getUid()))return;Map<String,Object>v=new HashMap<>();v.put("uid",user.getUid());v.put("name",safeName());v.put("visitedAt",FieldValue.serverTimestamp());v.put("updatedAt",FieldValue.serverTimestamp());db.collection("public_profiles").document(targetUid).collection("visitors").document(user.getUid()).set(v,SetOptions.merge());}
    private void openCommunityHub700(String tab){Intent i=new Intent(this,CommunityHubActivity.class);i.putExtra("tab",tab);startActivity(i);}
    private void backpackGiftDialog700(){
        SharedPreferences bp=getSharedPreferences("king_backpack",MODE_PRIVATE);
        String[] keys={"rose","heart","star","firework"};
        String[] names={"Rose","Heart","Star","Firework"};
        String[] icons={"🌹","💗","⭐","🎆"};
        List<String> rows=new ArrayList<>();List<Integer> idx=new ArrayList<>();
        for(int i=0;i<keys.length;i++){
            int count=bp.getInt(keys[i],0);
            if(count>0){rows.add(icons[i]+" "+names[i]+" ×"+count);idx.add(i);}
        }
        if(rows.isEmpty()){
            new AlertDialog.Builder(this).setTitle("🎒 Backpack")
                .setMessage("No free gifts yet. Claim one in Collection Center.")
                .setPositiveButton("Collection",(d,w)->openCommunityHub700("Collection"))
                .setNegativeButton("Close",null).show();return;
        }
        if(giftTargetName==null||giftTargetName.isEmpty()){
            giftTargetName=ownerName;giftTargetUid=ownerUid;
        }
        new AlertDialog.Builder(this).setTitle("🎒 Backpack • To "+giftTargetName)
            .setItems(rows.toArray(new String[0]),(dialog,which)->{
                final int i=idx.get(which);
                final String key=keys[i],name=names[i],icon=icons[i];
                final String targetUid=giftTargetUid,targetName=giftTargetName;
                int available=bp.getInt(key,0);
                if(!cloudRoom||db==null||user==null||!memberSeen){
                    toast("Join a live Party to send a real Backpack Gift");return;
                }
                if(!KingBackpackGift9950.canBegin(available,giftSendPending971)){
                    toast("No available Gift or previous Gift is still synchronizing");return;
                }
                sendGiftQuantityVerified9950(targetUid,targetName,name,icon,0,1,0,()->{
                    int remaining=KingBackpackGift9950.afterCommitted(bp.getInt(key,0));
                    bp.edit().putInt(key,remaining).apply();
                });
                // No speculative 'sent' message or local animation. The
                // existing Gift listener will render recipient-confirmed events.
            })
            .setNeutralButton("Collection",(d,w)->openCommunityHub700("Collection"))
            .setNegativeButton("Close",null).show();
    }
    private void pkHistory940(){
        if(!cloudRoom||db==null||roomId==null){toast("Open a live Party room first");return;}
        db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(180).get().addOnSuccessListener(snap->{
            List<String> rows=new ArrayList<>();
            for(DocumentSnapshot d:snap.getDocuments()){
                String type=d.getString("type");if(!"audio_pk".equals(type)&&!"audio_pk_end".equals(type))continue;
                String text=d.getString("text");if(text==null||text.trim().isEmpty())text="audio_pk".equals(type)?"Audio PK started":"Audio PK ended";
                com.google.firebase.Timestamp at=d.getTimestamp("createdAt");String when=at==null?"":new java.text.SimpleDateFormat("dd MMM • HH:mm",java.util.Locale.US).format(at.toDate());
                rows.add(("audio_pk".equals(type)?"⚔ START  ":"🏁 END  ")+(when.isEmpty()?"":when+"  •  ")+text);if(rows.size()>=40)break;
            }
            if(rows.isEmpty()){new AlertDialog.Builder(this).setTitle("📜 PK History").setMessage("No Audio PK history in this room yet.").setPositiveButton("OK",null).show();return;}
            new AlertDialog.Builder(this).setTitle("📜 PK History").setItems(rows.toArray(new String[0]),null).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast("PK history unavailable: "+msg(e)));
    }

    private void pkTeamSetup940(){
        if(!cloudRoom||db==null||roomId==null){toast("Live room required");return;}
        if(!isModerator()){toast("Host/co-host only");return;}
        List<Integer> occupied=new ArrayList<>();for(int no=1;no<=maxSeats;no++)if(seatUids.get(no)!=null)occupied.add(no);
        if(occupied.isEmpty()){new AlertDialog.Builder(this).setTitle("⚔ PK Team Setup").setMessage("No occupied mic seats yet.").setPositiveButton("OK",null).show();return;}
        DocumentReference state=db.collection("live_rooms").document(roomId).collection("room_settings").document("audio_pk");
        state.get().addOnSuccessListener(doc->{
            Map<String,Object> teams=new HashMap<>();Object raw=doc.get("seatTeams");if(raw instanceof Map)teams.putAll((Map<String,Object>)raw);
            String[] rows=new String[occupied.size()];for(int i=0;i<occupied.size();i++){int no=occupied.get(i);String team=String.valueOf(teams.get(String.valueOf(no)));String badge="red".equalsIgnoreCase(team)?"🔴 RED":"blue".equalsIgnoreCase(team)?"🔵 BLUE":(no%2==0?"🔴 AUTO":"🔵 AUTO");rows[i]="Seat "+no+" • "+seatNames.get(no)+" • "+badge;}
            new AlertDialog.Builder(this).setTitle("⚔ PK Team Setup").setItems(rows,(d,w)->{
                int no=occupied.get(w);String[] choose={"🔴 RED team","🔵 BLUE team","↺ Auto by seat"};
                new AlertDialog.Builder(this).setTitle("Seat "+no+" • "+seatNames.get(no)).setItems(choose,(a,b)->{
                    if(b==0)teams.put(String.valueOf(no),"red");else if(b==1)teams.put(String.valueOf(no),"blue");else teams.remove(String.valueOf(no));
                    Map<String,Object> patch=new HashMap<>();patch.put("seatTeams",teams);patch.put("teamUpdatedAt",FieldValue.serverTimestamp());patch.put("teamUpdatedBy",user==null?"":user.getUid());
                    state.set(patch,SetOptions.merge()).addOnSuccessListener(v->{addEvent("audio_pk_team",safeName()+" updated PK teams");pkTeamSetup940();}).addOnFailureListener(e->toast("PK team update failed: "+msg(e)));
                }).setNegativeButton("Cancel",null).show();
            }).setNeutralButton("Reset Auto",(d,w)->{Map<String,Object> patch=new HashMap<>();patch.put("seatTeams",new HashMap<String,Object>());patch.put("teamUpdatedAt",FieldValue.serverTimestamp());state.set(patch,SetOptions.merge()).addOnSuccessListener(v->toast("PK teams reset to auto"));}).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast("PK team setup unavailable: "+msg(e)));
    }

    private void pkChallengeSearch940(){
        if(!cloudRoom||db==null||user==null||roomId==null){toast("Live Party room required");return;}
        if(!isOwner()){toast("The host can challenge another room");return;}
        KingPartyActionVisit187 pkVisit364=captureActionVisit187();
        db.collection("live_rooms").limit(60).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
            if(!activeActionVisit187(pkVisit364))return;
            List<DocumentSnapshot> rooms940=new ArrayList<>();List<String> labels940=new ArrayList<>();
            for(DocumentSnapshot d:snap.getDocuments()){
                if(d==null||!d.exists()||d.getId().equals(roomId)||Boolean.TRUE.equals(d.getBoolean("closed")))continue;
                if(!KingRounds364.available(d))continue;
                String targetOwner=d.getString("ownerUid");if(targetOwner==null||targetOwner.isEmpty()||targetOwner.equals(user.getUid()))continue;
                String targetRoom=str(d,"name","KING Party"),targetHost=str(d,"ownerName","KING Host");
                rooms940.add(d);labels940.add("⚔ "+targetRoom+"  •  "+targetHost);
            }
            if(labels940.isEmpty()){new AlertDialog.Builder(this).setTitle("⚔ PK Challenge").setMessage("No other live Party rooms are available right now.").setPositiveButton("OK",null).show();return;}
            final EditText search940=new EditText(this);search940.setHint("Search room or host");search940.setSingleLine(true);
            new AlertDialog.Builder(this).setTitle("⚔ PK Challenge • "+labels940.size()+" rooms").setView(search940)
                .setPositiveButton("Search",(d,w)->{if(activeActionVisit187(pkVisit364))showPkChallengeResults940(rooms940,search940.getText().toString().trim());})
                .setNeutralButton("Show all",(d,w)->{if(activeActionVisit187(pkVisit364))showPkChallengeResults940(rooms940,"");})
                .setNegativeButton("Cancel",null).show();
        }).addOnFailureListener(e->toast("PK room search unavailable: "+msg(e)));
    }
    private void showPkChallengeResults940(List<DocumentSnapshot> rooms940,String query){
        KingPartyActionVisit187 chosen364=captureActionVisit187();
        String needle=query==null?"":query.trim().toLowerCase(java.util.Locale.US);
        List<DocumentSnapshot> filtered940=new ArrayList<>();List<String> labels940=new ArrayList<>();
        for(DocumentSnapshot d:rooms940){
            String rn=str(d,"name","KING Party"),host=str(d,"ownerName","KING Host");
            String hay=(rn+" "+host+" "+d.getId()).toLowerCase(java.util.Locale.US);
            if(!needle.isEmpty()&&!hay.contains(needle))continue;
            filtered940.add(d);labels940.add("⚔ "+rn+"  •  "+host);
        }
        if(labels940.isEmpty()){new AlertDialog.Builder(this).setTitle("PK room search").setMessage("No matching live room.").setPositiveButton("Search again",(d,w)->pkChallengeSearch940()).setNegativeButton("Close",null).show();return;}
        new AlertDialog.Builder(this).setTitle("Choose PK opponent").setItems(labels940.toArray(new String[0]),(d,w)->{if(activeActionVisit187(chosen364))confirmPkChallenge940(filtered940.get(w));}).setNegativeButton("Close",null).show();
    }
    private void confirmPkChallenge940(DocumentSnapshot target){
        if(!isOwner()||target==null)return;
        KingPartyActionVisit187 visit=captureActionVisit187();
        new AlertDialog.Builder(this).setTitle("Challenge "+str(target,"name","Party")+"?")
            .setMessage("The other host can accept in Audio PK. Paid gifts in each public room count for three minutes. Both hosts can opt in to share their microphones.")
            .setPositiveButton("Challenge",(d,w)->{if(activeActionVisit187(visit)&&isOwner())round364("invite/"+target.getId());})
            .setNegativeButton("Cancel",null).show();
    }

    private void audioPkPanel700(){
        if(!cloudRoom||db==null||roomId==null){toast("Live room required");return;}
        DocumentReference state=db.collection("live_rooms").document(roomId).collection("room_settings").document("audio_pk");
        state.get().addOnSuccessListener(pk->{
            boolean active=Boolean.TRUE.equals(pk.getBoolean("active"));
            com.google.firebase.Timestamp started=pk.getTimestamp("startedAt");
            Long durationRaw=pk.getLong("durationSec");long duration=durationRaw==null?180L:Math.max(30L,durationRaw);
            long elapsed=started==null?0L:Math.max(0L,(System.currentTimeMillis()-started.toDate().getTime())/1000L);
            long remain=Math.max(0L,duration-elapsed);
            if(active&&remain<=0){active=false;if(isModerator())state.update("active",false,"endedAt",FieldValue.serverTimestamp()).addOnFailureListener(x->{});}
            final boolean pkActive=active;final long pkRemain=remain;final long pkDuration=duration;final com.google.firebase.Timestamp pkStarted=started;
            db.collection("live_rooms").document(roomId).collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(250).get().addOnSuccessListener(ev->{
                long red=0,blue=0;int gifts=0;
                for(DocumentSnapshot e:ev.getDocuments()){
                    if(!"gift".equals(e.getString("type")))continue;
                    com.google.firebase.Timestamp at=e.getTimestamp("createdAt");if(pkStarted!=null&&at!=null&&at.compareTo(pkStarted)<0)continue;
                    Long raw=e.getLong("giftValue");long score=raw==null?0:Math.max(0,raw);String actor=e.getString("actorUid");Integer seat=null;
                    if(actor!=null)for(Map.Entry<Integer,String>x:seatUids.entrySet())if(actor.equals(x.getValue())){seat=x.getKey();break;}
                    Object customRaw951=pk.get("seatTeams");Map<String,Object> customTeams951=customRaw951 instanceof Map?(Map<String,Object>)customRaw951:null;String customTeam951=seat==null||customTeams951==null?null:String.valueOf(customTeams951.get(String.valueOf(seat)));
                    if("red".equalsIgnoreCase(customTeam951))red+=score;else if("blue".equalsIgnoreCase(customTeam951))blue+=score;else if(seat!=null&&seat%2==0)red+=score;else if(seat!=null)blue+=score;else if((gifts%2)==0)red+=score;else blue+=score;gifts++;
                }
                final long redScore=red,blueScore=blue;
                LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(14),dp(10),dp(14),dp(14));root.setBackgroundColor(0xff15121e);
                TextView stateChip951=tv(pkActive?"● LIVE AUDIO PK":"○ PK RESULT / READY",11,pkActive?0xff65e6a6:0xffc7bdd5,true);stateChip951.setGravity(Gravity.CENTER);stateChip951.setBackground(bg(pkActive?0xff183c31:0xff292432,14));root.addView(stateChip951,new LinearLayout.LayoutParams(-1,dp(36)));
                TextView timer=tv(pkActive?String.format(java.util.Locale.US,"⏱  %02d:%02d",pkRemain/60,pkRemain%60):"🏁  PK RESULT",19,pkActive?0xffffd84d:Color.WHITE,true);timer.setGravity(Gravity.CENTER);root.addView(timer,new LinearLayout.LayoutParams(-1,dp(46)));
                android.widget.ProgressBar progress951=new android.widget.ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress951.setMax((int)Math.min(Integer.MAX_VALUE,Math.max(1L,pkDuration)));progress951.setProgress((int)Math.min(pkDuration,Math.max(0L,pkDuration-pkRemain)));LinearLayout.LayoutParams pp951=new LinearLayout.LayoutParams(-1,dp(10));pp951.setMargins(dp(8),0,dp(8),dp(8));root.addView(progress951,pp951);

                LinearLayout teams=new LinearLayout(this);teams.setGravity(Gravity.CENTER);
                LinearLayout redCard=new LinearLayout(this);redCard.setOrientation(LinearLayout.VERTICAL);redCard.setGravity(Gravity.CENTER);redCard.setBackground(bg(0xff5c2230,16));
                TextView redTitle=tv("🔴 RED",15,Color.WHITE,true);redTitle.setGravity(Gravity.CENTER);redCard.addView(redTitle,new LinearLayout.LayoutParams(-1,dp(30)));
                TextView redVal=tv(compactNumber(redScore),27,0xffffc5cd,true);redVal.setGravity(Gravity.CENTER);redCard.addView(redVal,new LinearLayout.LayoutParams(-1,dp(48)));
                TextView vs=tv("VS",18,0xffffd84d,true);vs.setGravity(Gravity.CENTER);
                LinearLayout blueCard=new LinearLayout(this);blueCard.setOrientation(LinearLayout.VERTICAL);blueCard.setGravity(Gravity.CENTER);blueCard.setBackground(bg(0xff203b66,16));
                TextView blueTitle=tv("🔵 BLUE",15,Color.WHITE,true);blueTitle.setGravity(Gravity.CENTER);blueCard.addView(blueTitle,new LinearLayout.LayoutParams(-1,dp(30)));
                TextView blueVal=tv(compactNumber(blueScore),27,0xffc5dcff,true);blueVal.setGravity(Gravity.CENTER);blueCard.addView(blueVal,new LinearLayout.LayoutParams(-1,dp(48)));
                teams.addView(redCard,new LinearLayout.LayoutParams(0,dp(86),1));teams.addView(vs,new LinearLayout.LayoutParams(dp(52),dp(86)));teams.addView(blueCard,new LinearLayout.LayoutParams(0,dp(86),1));root.addView(teams,new LinearLayout.LayoutParams(-1,dp(92)));

                LinearLayout bar=new LinearLayout(this);TextView rb=new TextView(this);rb.setBackgroundColor(0xffe34d66);TextView bb=new TextView(this);bb.setBackgroundColor(0xff4b85e5);bar.addView(rb,new LinearLayout.LayoutParams(0,dp(10),(float)Math.max(1L,redScore)));bar.addView(bb,new LinearLayout.LayoutParams(0,dp(10),(float)Math.max(1L,blueScore)));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(10));bp.setMargins(0,dp(10),0,dp(8));root.addView(bar,bp);
                String result=redScore==blueScore?"🤝 Draw":redScore>blueScore?"🏆 Red team leads":"🏆 Blue team leads";if(!pkActive)result=redScore==blueScore?"🤝 PK ended in a draw":redScore>blueScore?"🏆 Red team wins":"🏆 Blue team wins";
                TextView resultView=tv(result,15,Color.WHITE,true);resultView.setGravity(Gravity.CENTER);root.addView(resultView,new LinearLayout.LayoutParams(-1,dp(42)));
                TextView giftCount=tv(gifts==0?(pkActive?"No PK gifts yet • send a gift to score":"No gift score recorded in the last PK"):"🎁 PK gifts  "+gifts,11,MUTED,true);giftCount.setGravity(Gravity.CENTER);root.addView(giftCount,new LinearLayout.LayoutParams(-1,dp(30)));

                LinearLayout quick951=new LinearLayout(this);quick951.setGravity(Gravity.CENTER);TextView hist951=tv("🕘 History",11,Color.WHITE,true);hist951.setGravity(Gravity.CENTER);hist951.setBackground(bg(0xff322b42,12));hist951.setOnClickListener(v->pkHistory940());TextView gift951=tv("🎁 Send Gift",11,Color.WHITE,true);gift951.setGravity(Gravity.CENTER);gift951.setBackground(bg(0xff523152,12));gift951.setOnClickListener(v->giftShopPanel());LinearLayout.LayoutParams qp951=new LinearLayout.LayoutParams(0,dp(42),1);qp951.setMargins(dp(3),dp(4),dp(3),0);quick951.addView(hist951,qp951);quick951.addView(gift951,new LinearLayout.LayoutParams(qp951));root.addView(quick951,new LinearLayout.LayoutParams(-1,dp(50)));

                AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("⚔️ Audio PK").setView(root).setPositiveButton(pkActive?"Refresh":"Close",(d,w)->{if(pkActive)audioPkPanel700();}).setNegativeButton(pkActive?"Close":null,null);
                if(isModerator()){
                    if(pkActive)b.setNeutralButton("End PK",(d,w)->{Map<String,Object>end=new HashMap<>();end.put("active",false);end.put("endedAt",FieldValue.serverTimestamp());end.put("endedBy",user==null?"":user.getUid());state.set(end,SetOptions.merge()).addOnSuccessListener(v->{addEvent("audio_pk_end",safeName()+" ended Audio PK");audioPkPanel700();});});
                    else b.setNeutralButton("Start 3 min PK",(d,w)->{Map<String,Object>start=new HashMap<>();start.put("active",true);start.put("durationSec",180);start.put("startedAt",FieldValue.serverTimestamp());start.put("startedBy",user==null?"":user.getUid());start.put("startedByName",safeName());state.set(start,SetOptions.merge()).addOnSuccessListener(v->{addEvent("audio_pk",safeName()+" started 3-minute Audio PK ⚔️");audioPkPanel700();}).addOnFailureListener(e->toast("PK start failed: "+msg(e)));});
                }
                b.show();
            }).addOnFailureListener(e->new AlertDialog.Builder(this).setTitle("PK score unavailable").setMessage(msg(e)).setPositiveButton("Retry",(d,w)->audioPkPanel700()).setNegativeButton("Close",null).show());
        }).addOnFailureListener(e->new AlertDialog.Builder(this).setTitle("PK state unavailable").setMessage(msg(e)).setPositiveButton("Retry",(d,w)->audioPkPanel700()).setNegativeButton("Close",null).show());
    }

    private int firstOpenSeat700(){for(int i=1;i<=maxSeats;i++)if(!seatUids.containsKey(i)&&!lockedSeats.contains(i))return i;return -1;}
    // Loop Mic shares the same room-bound, server-read seat-request approval flow.
    // It no longer silently redirects a user's requested mic to some other seat.
    private void loopMicPanel700(){
        if(!cloudRoom||db==null||roomId==null||user==null||!memberSeen){
            toast("Join a real live Party to use Loop Mic");return;
        }
        if(!canModerateSeatsV530()){
            int seat=firstOpenSeat700();
            if(seat<1){toast("No open mic seat");return;}
            requestSeat(seat);return;
        }
        final String room10017=roomId,actor10017=user.getUid();
        final int generation10017=presenceGeneration967;
        db.collection("live_rooms").document(room10017).collection("seat_requests")
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(q->{
                if(!seatRequestContext10016(room10017,actor10017,generation10017))return;
                if(q.isEmpty()){toast("Loop Mic queue is empty");return;}
                List<DocumentSnapshot> docs=q.getDocuments();List<String> rows=new ArrayList<>();
                for(DocumentSnapshot d:docs){
                    Long seat=d.getLong("seatNo");
                    rows.add(str(d,"name","User")+" • Requested Seat "+(seat==null?"?":seat));
                }
                new AlertDialog.Builder(this).setTitle("🔁 Loop Mic requests")
                    .setItems(rows.toArray(new String[0]),(x,w)->{
                        if(!seatRequestContext10016(room10017,actor10017,generation10017)){
                            toast("Party changed; reopen Loop Mic");return;
                        }
                        DocumentSnapshot request=docs.get(w);
                        Long seat=request.getLong("seatNo");
                        if(seat==null||seat<1||seat>maxSeats){toast("Invalid requested seat");return;}
                        seatRequestDecision(request,seat.intValue(),room10017,actor10017,generation10017);
                    }).setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{
                if(seatRequestContext10016(room10017,actor10017,generation10017))
                    toast("Loop Mic queue unavailable: "+msg(e));
            });
    }

    private String publicId(String uid){if(uid==null||uid.isEmpty())return "000000";long value=Integer.toUnsignedLong(uid.hashCode());return String.valueOf((value%900000L)+100000L);}

    private SharedPreferences mainProfilePrefs868(){return getSharedPreferences("MainActivity",MODE_PRIVATE);}
    private String localProfilePhoto868(){String s=mainProfilePrefs868().getString("profile_photo","");return s==null?"":s.trim();}
    private String cloudProfilePhoto868(){String s=mainProfilePrefs868().getString("profile_photo_cloud","");return s==null?"":s.trim();}
    private void applyProfilePhoto868(ImageView image,TextView fallback,String source){
        if(source==null||source.trim().isEmpty())return;String s=source.trim();
        if(s.startsWith("content://")||s.startsWith("file://")||s.startsWith("android.resource://")){
            if(KingSafeImageUri10070.show(image,Uri.parse(s))&&image.getDrawable()!=null)fallback.setVisibility(View.GONE);
            return;
        }
        loadProfilePhoto(image,fallback,s);
    }
    private void loadProfilePhoto(ImageView image,TextView fallback,String url){
        if(image==null||url==null||url.isEmpty())return;
        if(KingProfileImages10068.isCloudPhoto195(url)){KingProfileImages10068.load(this,image,fallback,url);return;}
        image.setTag(url);
        Bitmap cached=photoCache540.get(url);
        if(cached!=null&&!cached.isRecycled()){
            image.setImageBitmap(cached);
            if(fallback!=null)fallback.setVisibility(View.GONE);
            return;
        }
        try{
            roomImageExecutor964.execute(()->{
                Bitmap bitmap=null;
                try{
                    URL source=new URL(url);
                    if(!"https".equalsIgnoreCase(source.getProtocol()))return;
                    // Decode only the bounds on the first stream. Never allocate a full photo.
                    BitmapFactory.Options bounds=new BitmapFactory.Options();
                    bounds.inJustDecodeBounds=true;
                    java.net.URLConnection c=source.openConnection();
                    c.setConnectTimeout(7000);c.setReadTimeout(7000);
                    try(java.io.InputStream in=c.getInputStream()){
                        BitmapFactory.decodeStream(in,null,bounds);
                    }
                    if(bounds.outWidth<=0||bounds.outHeight<=0)return;
                    int sample=1;
                    while(bounds.outWidth/sample>256||bounds.outHeight/sample>256)sample*=2;
                    BitmapFactory.Options options=new BitmapFactory.Options();
                    options.inSampleSize=sample;
                    options.inPreferredConfig=Bitmap.Config.RGB_565;
                    java.net.URLConnection small=source.openConnection();
                    small.setConnectTimeout(7000);small.setReadTimeout(7000);
                    try(java.io.InputStream in=small.getInputStream()){
                        bitmap=BitmapFactory.decodeStream(in,null,options);
                    }
                    if(bitmap==null)return;
                    if(roomImageExecutor964.isShutdown())return;
                    photoCache540.put(url,bitmap);
                    final Bitmap photo964=bitmap;
                    runOnUiThread(()->{
                        if(!isFinishing()&&!isDestroyed()&&url.equals(image.getTag())){
                            image.setImageBitmap(photo964);
                            if(fallback!=null)fallback.setVisibility(View.GONE);
                        }
                    });
                }catch(Exception ignored){}
                catch(OutOfMemoryError ignored){
                    // The operating system can be under native-memory pressure even if Java heap is small.
                }
            });
        }catch(java.util.concurrent.RejectedExecutionException ignored){}
    }

    private void toggleProfileFollow(String uid,String name,TextView button){
        if(user==null||db==null){toast("Google / Firebase sign-in required");return;}
        if(uid==null||uid.equals(user.getUid())){toast("This is you");return;}
        button.setEnabled(false);
        KingFollowLive9997.toggle(db,user,uid,safeName(),(following,error)->{
            if(isFinishing()||isDestroyed())return;
            button.setEnabled(true);
            if(error!=null){toast("Follow not changed: "+msg(error));return;}
            button.setText(Boolean.TRUE.equals(following)?"✓  Following":"👤  Follow");
            toast(Boolean.TRUE.equals(following)?"Following "+name:"Unfollowed "+name);
        });
    }

    private void showProfileMore(String uid,String name){
        if(!cloudRoom||!memberSeen||roomId==null||user==null||!KingDocumentId10036.valid(uid))return;
        final String room=roomId,viewer=user.getUid();
        final int visit=presenceGeneration967;
        List<String> items=new ArrayList<>();items.add("👤 View profile");items.add("💬 Private chat");items.add("🎁 Send gift");items.add("⚑ Report");
        int seatNo=-1;for(Map.Entry<Integer,String> e:seatUids.entrySet())if(uid!=null&&uid.equals(e.getValue())){seatNo=e.getKey();break;}
        final int occupiedSeat=seatNo;
        if(isModerator()&&uid!=null&&!uid.equals(ownerUid)){
            if(occupiedSeat>0){items.add(Boolean.FALSE.equals(seatMics.get(occupiedSeat))?"🎤 Unmute seat":"🔇 Mute seat");items.add("↔ Move seat");items.add("⬇ Remove from seat");}
            else items.add("🎙 Assign mic seat");
            items.add("🚪 Kick");items.add("🚫 Ban");
            if(isOwner())items.add("👑 Co-host role");
        }else if(uid!=null&&(user==null||!uid.equals(user.getUid())))items.add("🚫 Block");
        new AlertDialog.Builder(this).setTitle(name).setItems(items.toArray(new String[0]),(d,w)->{
            if(!isActivePresence967(room,viewer,visit))return;
            String x=items.get(w);
            if(occupiedSeat>0&&(x.contains("Mute seat")||x.contains("Unmute seat")
                ||x.contains("Move seat")||x.contains("Remove from seat"))&&!uid.equals(seatUids.get(occupiedSeat))){
                toast("This member changed seats. Open the room controls again.");
                return;
            }
            if(x.contains("View profile"))showRichProfile(uid,name,uid.equals(ownerUid));
            else if(x.contains("Private"))openPrivateChat(uid,name);else if(x.contains("Send gift"))giftDialogFor(uid,name);else if(x.contains("Report"))reportUser(uid,name);
            else if(x.contains("Mute seat")||x.contains("Unmute seat"))hostToggleSeat(occupiedSeat);else if(x.contains("Move seat"))moveUserToSeatDialog(uid,name,occupiedSeat);else if(x.contains("Assign mic seat"))moveUserToSeatDialog(uid,name,-1);else if(x.contains("Remove from seat"))hostRemoveSeat(occupiedSeat);
            else if(x.contains("Kick"))kickUser(uid,name);else if(x.contains("Ban"))banUser(uid,name);else if(x.contains("Co-host"))coHostDialog(uid,name);else if(x.contains("Block"))blockUserLocally(uid,name);
        }).setNegativeButton("Close",null).show();
    }

    private void kickUser(String uid,String name){
        if(!isModerator()||uid==null||uid.isEmpty()||uid.equals(ownerUid)){toast("Cannot kick this member");return;}
        String[] reasons={"Room rule violation","Spam / flooding","Abusive behavior","Mic disruption","Other"};
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        new AlertDialog.Builder(this).setCustomTitle(menuHeader354("🚪 Kick • "+name,"Choose a reason")).setItems(reasons,(d,w)->{
                if(isActivePresence967(menuRoom,menuActor,menuVisit)&&memberSeen)
                    performKick940(uid,name,reasons[w]);
                else toast("Room changed. Reopen the menu.");
            }).setNegativeButton("Cancel",null).show();
    }
    // Atomic moderation: when the member leaves, every occupied mic seat and
    // their co-host role must be cleared in the same Firestore transaction.
    // A failed write must not announce a successful kick/ban.
    private void performKick940(String uid,String name,String reason){
        moderateMember10011(uid,name,reason,false);
    }
    private void moderateMember10011(String uid,String name,String reason,boolean ban10011){
        if(!isModerator()||user==null||!cloudRoom||db==null||roomId==null
            ||uid==null||uid.isEmpty()||uid.equals(ownerUid)||uid.equals(user.getUid())){
            toast("Host/co-host and an eligible member required");return;
        }
        final String target10011=uid, room10011=roomId, actor10011=user.getUid();
        final int binding10011=roomListenerGeneration982, visit10011=presenceGeneration967;
        final String why10011=(reason==null||reason.trim().isEmpty())?"Moderator action":reason.trim();
        final DocumentReference ref10011=db.collection("live_rooms").document(room10011);
        db.runTransaction(tx->{
            DocumentSnapshot live10011=tx.get(ref10011);
            if(!live10011.exists()||Boolean.TRUE.equals(live10011.getBoolean("closed")))
                throw new IllegalStateException("Room closed or no longer available");
            boolean owner10011=actor10011.equals(live10011.getString("ownerUid"));
            DocumentReference member10011=ref10011.collection("members").document(target10011);
            DocumentReference role10011=ref10011.collection("roles").document(target10011);
            DocumentSnapshot existing10011=tx.get(member10011);
            DocumentSnapshot targetRole10011=tx.get(role10011);
            if(!existing10011.exists())throw new IllegalStateException("Member already left");
            boolean targetCoHost10011=targetRole10011.exists()
                &&"cohost".equals(targetRole10011.getString("role"));
            if(targetCoHost10011&&!owner10011)
                throw new IllegalStateException("Only the host can moderate a co-host");
            // Read all twelve possible stage seats before applying any writes.
            // Firestore retries when a seat changed during this transaction.
            java.util.List<DocumentReference> occupied10011=new java.util.ArrayList<>();
            for(int seat10011=1;seat10011<=KingPartyLiveSeats9970.MAX_SEAT_ID;seat10011++){
                DocumentReference seatRef10011=ref10011.collection("seats").document(String.valueOf(seat10011));
                DocumentSnapshot seatDoc10011=tx.get(seatRef10011);
                if(seatDoc10011.exists()&&target10011.equals(seatDoc10011.getString("uid")))
                    occupied10011.add(seatRef10011);
            }
            tx.delete(member10011);
            for(DocumentReference seatRef10011:occupied10011)tx.delete(seatRef10011);
            if(targetCoHost10011)tx.delete(role10011);
            if(ban10011){
                java.util.Map<String,Object> banData10011=new java.util.HashMap<>();
                banData10011.put("uid",target10011);banData10011.put("name",name);
                banData10011.put("reason",why10011);banData10011.put("active",true);
                banData10011.put("byUid",actor10011);banData10011.put("byName",safeName());
                banData10011.put("createdAt",FieldValue.serverTimestamp());
                tx.set(ref10011.collection("room_bans").document(target10011),banData10011);
            }
            return occupied10011.size();
        }).addOnSuccessListener(cleared10011->{
            if(!activeRoomCallback982(room10011,actor10011,visit10011,binding10011))return;
            addEvent(ban10011?"ban":"kick",name+(ban10011?" banned":" removed")+" • "+why10011);
            toast(name+(ban10011?" banned":" kicked")+" • "+cleared10011+" seats freed");
        }).addOnFailureListener(error10011->{
            if(activeRoomCallback982(room10011,actor10011,visit10011,binding10011))
                toast((ban10011?"Ban":"Kick")+" failed: "+msg(error10011));
        });
    }
    private void banUser(String uid,String name){
        if(!isModerator()||uid==null||uid.isEmpty()||uid.equals(ownerUid)){
            toast("Cannot ban this member");return;
        }
        if(!cloudRoom||db==null){toast("Live room required");return;}
        String[] reasons={"Repeated rule violation","Spam / scam","Abusive behavior","Harassment","Other"};
        final String menuRoom=roomId,menuActor=user==null?null:user.getUid();
        final int menuVisit=presenceGeneration967;
        new AlertDialog.Builder(this).setCustomTitle(menuHeader354("🚫 Ban • "+name,"Remove from the live room and prevent re-entry until unbanned.")).setItems(reasons,(d,w)->{
                if(isActivePresence967(menuRoom,menuActor,menuVisit)&&memberSeen)
                    moderateMember10011(uid,name,reasons[w],true);
                else toast("Room changed. Reopen the menu.");
            })
            .setNegativeButton("Cancel",null).show();
    }
    private void coHostDialog(String uid,String name){
        if(!isOwner()||!cloudRoom||!memberSeen||db==null||user==null||roomId==null||!KingDocumentId10036.valid(uid)||uid.equals(ownerUid)){toast("Host only");return;}
        final KingPartyActionVisit187 visit188=captureActionVisit187();
        final String room188=roomId;
        String[] actions={"Make co-host","Remove co-host"};
        new AlertDialog.Builder(this).setTitle("Co-host • "+name).setItems(actions,(d,w)->{
            if(!activeActionVisit187(visit188)||!isOwner())return;
            changeRoomRole188(visit188,room188,uid,name,w==0);
        }).show();
    }

    private void channelEntranceSettings9931(){
        if(!isOwner()||!cloudRoom||db==null||user==null||roomId==null){toast("Live room Host only");return;}
        String room=roomId,uid=user.getUid(),epoch=roomEntryEpoch9936;int visit=presenceGeneration967;
        String[] items={"🌐 Free entry","👪 KING Family members","🔑 Password required","💜 Room member follow connections","🔐 Invite by UID","Host follow connections"};
        int checked="family".equals(roomEntranceMode9931)?1:"password".equals(roomEntranceMode9931)?2:"member_follow".equals(roomEntranceMode9931)?3:"follow".equals(roomEntranceMode9931)?5:roomPrivate?4:0;
        new AlertDialog.Builder(this).setTitle("Room entrance")
            .setSingleChoiceItems(items,checked,(dialog,choice)->{
                dialog.dismiss();
                if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                if(choice==1){familyEntrance9931(room,uid,visit,epoch);return;}
                if(choice==2){setRoomPasswordDialog();return;}
                if(choice==3||choice==5){
                    boolean members=choice==3;
                    new AlertDialog.Builder(this).setTitle(members?"Room member follow connections":"Host follow connections")
                        .setMessage(members?"Anyone who follows or is followed by a member currently in the room can enter."
                            :"Anyone who follows or is followed by the Host can enter.")
                        .setNegativeButton("Cancel",null).setPositiveButton("Enable",(d,w)->
                            saveRoomEntrance(room,uid,visit,epoch,members?"member_follow":"follow",
                                "","","Room entrance updated.")).show();
                    return;
                }
                saveRoomEntrance(room,uid,visit,epoch,choice==0?"free":"invite","","","Room entrance updated.");
            }).setNegativeButton("Cancel",null).show();
    }
    private void familyEntrance9931(String room,String uid,int visit,String epoch){
        db.collection("users").document(uid).get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(profile->{
                if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                String code=str(profile,"familyCode","");
                if(code.isEmpty()){toast("Create or join a KING Family first");return;}
                db.collection("families").document(code).collection("members").document(uid)
                    .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(member->{
                        if(!isActivePresence967(room,uid,visit)||!isOwner())return;
                        if(!member.exists()){toast("Family membership could not be verified");return;}
                        new AlertDialog.Builder(this).setTitle("Family entry")
                            .setMessage("Only members of Family "+code+" may join this Party.")
                            .setNegativeButton("Cancel",null).setPositiveButton("Enable",(d,w)->
                                saveRoomEntrance(room,uid,visit,epoch,"family",code,"","Room entrance updated.")).show();
                    }).addOnFailureListener(error->{if(isActivePresence967(room,uid,visit))toast("Family membership check failed");});
            }).addOnFailureListener(error->{if(isActivePresence967(room,uid,visit))toast("Family lookup failed");});
    }
    private void updateEntrance9931(String mode,String code){
        if(!isOwner()||!cloudRoom||db==null||roomId==null||user==null)return;
        saveRoomEntrance(roomId,user.getUid(),presenceGeneration967,roomEntryEpoch9936,mode,code,"", "Room entrance updated.");
    }

    private void saveRoomEntrance(String room,String uid,int visit,String expectedEpoch,
            String mode,String familyCode,String passwordHash,String success){
        if(!isActivePresence967(room,uid,visit)||!isOwner())return;
        DocumentReference roomRef=db.collection("live_rooms").document(room);
        DocumentReference passwordRef=roomRef.collection("secrets").document("password");
        String epoch=java.util.UUID.randomUUID().toString();
        boolean hasPassword="password".equals(mode);
        Map<String,Object> change=new HashMap<>();
        change.put("entryPolicyVersion",1);
        change.put("isPrivate",!"free".equals(mode));
        change.put("hasPassword",hasPassword);
        change.put("entranceMode",mode);
        change.put("entryEpoch",epoch);
        change.put("familyCode","family".equals(mode)?familyCode:"");
        change.put("updatedAt",FieldValue.serverTimestamp());
        db.runTransaction(transaction->{
            DocumentSnapshot current=transaction.get(roomRef);
            if(!current.exists()||Boolean.TRUE.equals(current.getBoolean("closed"))
                ||!uid.equals(current.getString("ownerUid")))throw new IllegalStateException("Host access changed.");
            if(!java.util.Objects.equals(expectedEpoch,str(current,"entryEpoch","")))
                throw new IllegalStateException("Entrance settings changed. Reopen settings and try again.");
            transaction.update(roomRef,change);
            if(hasPassword){
                Map<String,Object> secret=new HashMap<>();
                secret.put("ownerUid",uid);
                secret.put("passwordHash",passwordHash);
                secret.put("entryEpoch",epoch);
                secret.put("updatedAt",FieldValue.serverTimestamp());
                transaction.set(passwordRef,secret);
            }else transaction.delete(passwordRef);
            return null;
        }).addOnSuccessListener(saved->{
            if(!isActivePresence967(room,uid,visit))return;
            roomPrivate=!"free".equals(mode);roomHasPassword=hasPassword;
            roomEntranceMode9931=mode;roomEntryEpoch9936=epoch;refreshRoomState();
            toast(success);
        }).addOnFailureListener(error->{
            if(isActivePresence967(room,uid,visit))toast("Entrance settings could not be saved. "+msg(error));
        });
    }

    private void setPrivateRoom(boolean value){
        if(!isOwner()){toast("Host only");return;}
        if(!cloudRoom){roomPrivate=value;toast(value?"Private room enabled":"Room is public");refreshRoomState();return;}
        updateEntrance9931(value?"invite":"free","");
    }

    private void setRoomPasswordDialog(){
        if(!isOwner()||!cloudRoom||db==null||roomId==null||user==null){toast("Live Host room required");return;}
        String room=roomId,uid=user.getUid(),epoch=roomEntryEpoch9936;int visit=presenceGeneration967;
        EditText input=new EditText(this);input.setHint("At least 4 characters");input.setSingleLine(true);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle(roomHasPassword?"Change room password":"Set room password")
            .setView(input).setNegativeButton("Cancel",null).setPositiveButton("Save",null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            if(!isActivePresence967(room,uid,visit)||!isOwner()){dialog.dismiss();return;}
            String password=input.getText().toString();
            if(password.length()<4){input.setError("Enter at least 4 characters");return;}
            String hash=passwordProof(room,password);
            if(hash.isEmpty()){toast("Could not secure password");return;}
            dialog.dismiss();
            saveRoomEntrance(room,uid,visit,epoch,"password","",hash,"Password updated. Guests need the new password.");
        });
    }

    private void removeRoomPassword(){
        if(!isOwner()||!cloudRoom||db==null||user==null||roomId==null)return;
        saveRoomEntrance(roomId,user.getUid(),presenceGeneration967,roomEntryEpoch9936,
            "invite","","","Password removed. Invite-only entry is active.");
    }

    private void blockUserLocally(String uid,String name){
        blockPartyAccount(uid,name);
    }
    private String memberNameForUid(String uid){
        if(uid==null)return "User"; if(uid.equals(ownerUid))return ownerName==null?"Host":ownerName;
        for(Map.Entry<String,String> e:memberUids.entrySet())if(uid.equals(e.getValue()))return e.getKey();
        return uid.length()>8?"User "+uid.substring(0,8):uid;
    }
    private void hostProfileDialog(){
        if(ownerName==null)ownerName="Host";
        if(ownerUid!=null&&!ownerUid.isEmpty()&&!isOwner()){showRichProfile(ownerUid,ownerName,true);return;}
        String details="Host: "+ownerName+"\nRoom: "+roomName+"\nRoom ID: "+shortId();
        List<String> items=new ArrayList<>();items.add("🔗 Share room");items.add("🏆 Room ranking");items.add("🎁 Gift history");String[] a=items.toArray(new String[0]);
        new AlertDialog.Builder(this).setCustomTitle(menuHeader354("👑 Host profile",details)).setItems(a,(d,w)->{String x=a[w];if(x.contains("Share"))shareRoom();else if(x.contains("ranking"))roomRankingDialog();else giftHistoryDialog();}).setNegativeButton("Close",null).show();
    }
    private void roomInfoDialog(){
        String privacy=roomPrivate?(roomHasPassword?"Private • password":"Private • invite only"):"Public";
        String role=isOwner()?"Host":(coHost?"Co-host":"Member");
        String info="Room: "+roomName+"\nID: "+shortId()+"\nCategory: "+roomCategory+"\nTheme: "+roomTheme+
            "\nMic seats: "+maxSeats+"\nAccess: "+privacy+"\nRole: "+role+"\nSeat lock: "+(roomLocked?"ON":"OFF")+
            "\nMute all: "+(muteAll?"ON":"OFF")+(currentSong==null||currentSong.isEmpty()?"":"\nSong: "+currentSong);
        new AlertDialog.Builder(this).setTitle("ℹ Party room info").setMessage(info).setPositiveButton("OK",null).show();
    }
    private void recentActivityDialog(){
        if(!cloudRoom||db==null||roomId==null||user==null){
            new AlertDialog.Builder(this).setTitle("🕘 Recent activity")
                .setMessage("Join a live Party to see saved activity.")
                .setPositiveButton("OK",null).show();return;
        }
        loadRoomActivityPage10019(roomId,user.getUid(),null,1);
    }
    // Firestore cursor paging, never mixes events after joining a different room.
    private void loadRoomActivityPage10019(String room10019,String actor10019,
                 DocumentSnapshot cursor10019,int page10019){
        if(!partyActivityCurrent10019(room10019,actor10019))return;
        Query q10019=db.collection("live_rooms").document(room10019).collection("events")
            .orderBy("createdAt",Query.Direction.DESCENDING).limit(80);
        if(cursor10019!=null)q10019=q10019.startAfter(cursor10019);
        q10019.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
            if(!partyActivityCurrent10019(room10019,actor10019))return;
            List<String> rows10019=new ArrayList<>();
            for(DocumentSnapshot event10019:snap.getDocuments())
                rows10019.add(str(event10019,"text","Room activity"));
            if(rows10019.isEmpty())rows10019.add("No activity in this page");
            final boolean more10019=snap.size()==80;
            final DocumentSnapshot next10019=more10019?snap.getDocuments().get(snap.size()-1):null;
            final int moreIndex10019=rows10019.size();
            rows10019.add(more10019?"↓ Load older room activity":"✓ End of activity history");
            new AlertDialog.Builder(this).setTitle("🕘 Room activity • Page "+page10019)
                .setItems(rows10019.toArray(new String[0]),(d,w)->{
                    if(!partyActivityCurrent10019(room10019,actor10019))return;
                    if(more10019&&w==moreIndex10019)
                        loadRoomActivityPage10019(room10019,actor10019,next10019,page10019+1);
                }).setPositiveButton("Refresh",(d,w)->{
                    if(partyActivityCurrent10019(room10019,actor10019))
                        loadRoomActivityPage10019(room10019,actor10019,null,1);
                }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->{
            if(partyActivityCurrent10019(room10019,actor10019))
                new AlertDialog.Builder(this).setTitle("Activity unavailable")
                    .setMessage(msg(e)).setPositiveButton("Retry",(d,w)->
                        loadRoomActivityPage10019(room10019,actor10019,cursor10019,page10019))
                    .setNegativeButton("Close",null).show();
        });
    }
    private boolean partyActivityCurrent10019(String room10019,String actor10019){
        return !isFinishing()&&!isDestroyed()&&cloudRoom&&memberSeen&&db!=null&&user!=null
            &&room10019!=null&&room10019.equals(roomId)
            &&actor10019!=null&&actor10019.equals(user.getUid());
    }
    private void giftHistoryDialog(){
        if(!cloudRoom||db==null||roomId==null||user==null){
            new AlertDialog.Builder(this).setTitle("🎁 Gift history")
                .setMessage("Join a live Firebase Party to see its gift history.")
                .setPositiveButton("OK",null).show();return;
        }
        loadGiftHistoryPage10018(roomId,user.getUid(),null,1);
    }
    // Real per-room cursor pagination. Gift events older than the first 100
    // must remain accessible without ever showing another room's history.
    private void loadGiftHistoryPage10018(String room10018,String actor10018,
                                         DocumentSnapshot cursor10018,int page10018){
        if(isFinishing()||isDestroyed()||!cloudRoom||db==null||user==null
            ||!room10018.equals(roomId)||!actor10018.equals(user.getUid())||!memberSeen)return;
        Query query10018=db.collection("live_rooms").document(room10018)
            .collection("events").orderBy("createdAt",Query.Direction.DESCENDING).limit(100);
        if(cursor10018!=null)query10018=query10018.startAfter(cursor10018);
        query10018.get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
            if(isFinishing()||isDestroyed()||user==null
                ||!room10018.equals(roomId)||!actor10018.equals(user.getUid())||!memberSeen)return;
            List<String> rows10018=new ArrayList<>();
            for(DocumentSnapshot event10018:snap.getDocuments())
                if("gift".equals(event10018.getString("type")))
                    rows10018.add(str(event10018,"text","Gift sent"));
            if(rows10018.isEmpty())rows10018.add("No gifts in this page of room events");
            final boolean more10018=snap.size()==100;
            final DocumentSnapshot next10018=more10018?snap.getDocuments().get(snap.size()-1):null;
            final int olderIndex10018=rows10018.size();
            if(more10018)rows10018.add("↓ Load earlier room gift events");
            if(!more10018)rows10018.add("✓ End of available room gift history");
            new AlertDialog.Builder(this).setTitle("🎁 Room Gift History • Page "+page10018)
                .setItems(rows10018.toArray(new String[0]),(dialog,choice)->{
                    if(!memberSeen||user==null||!room10018.equals(roomId)
                        ||!actor10018.equals(user.getUid()))return;
                    if(more10018&&choice==olderIndex10018)
                        loadGiftHistoryPage10018(room10018,actor10018,next10018,page10018+1);
                }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(error10018->{
            if(!isFinishing()&&!isDestroyed()&&user!=null
                &&room10018.equals(roomId)&&actor10018.equals(user.getUid()))
                new AlertDialog.Builder(this).setTitle("Gift history unavailable")
                    .setMessage(msg(error10018))
                    .setPositiveButton("Retry",(d,w)->
                        loadGiftHistoryPage10018(room10018,actor10018,cursor10018,page10018))
                    .setNegativeButton("Close",null).show();
        });
    }
    private void roomRankingDialog(){ranking347(true);}
    private void ranking347(boolean hourly){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){
            new AlertDialog.Builder(this).setTitle("🏆 Room ranking")
                .setMessage("Join this live Party to view its verified paid-gift ranking.")
                .setPositiveButton("OK",null).show();return;
        }
        final String rankRoom10018=roomId,rankUid10025=user.getUid();
        final int rankGeneration10025=presenceGeneration967;
        db.collection("live_rooms").document(rankRoom10018).collection("events")
            .orderBy("createdAt",Query.Direction.DESCENDING).limit(250)
            .get(com.google.firebase.firestore.Source.SERVER)
            .addOnSuccessListener(snap->{
                if(!isActivePresence967(rankRoom10018,rankUid10025,rankGeneration10025)
                    ||!memberSeen)return;
                Map<String,Long>score=new HashMap<>();Map<String,Integer>count=new HashMap<>();
                Map<String,String>displayNames10018=new HashMap<>();
                for(DocumentSnapshot d:snap.getDocuments())if("gift".equals(d.getString("type"))){
                    if(hourly){
                        com.google.firebase.Timestamp at=d.getTimestamp("createdAt");
                        java.util.Calendar hour=java.util.Calendar.getInstance();
                        hour.set(java.util.Calendar.MINUTE,0);hour.set(java.util.Calendar.SECOND,0);hour.set(java.util.Calendar.MILLISECOND,0);
                        if(at==null||at.toDate().getTime()<hour.getTimeInMillis())continue;
                    }
                    String uid10018=d.getString("actorUid");Long v=d.getLong("giftValue");
                    // Score only paid gifts attached to a real sender UID.
                    // A FREE gift costs 0 diamonds, and two users may have the same name.
                    if(uid10018==null||uid10018.trim().isEmpty()||v==null||v<=0)continue;
                    String n=str(d,"actorName","User");
                    displayNames10018.put(uid10018,n);
                    score.put(uid10018,score.containsKey(uid10018)?score.get(uid10018)+v:v);
                    count.put(uid10018,count.containsKey(uid10018)?count.get(uid10018)+1:1);
                }
                List<Map.Entry<String,Long>>list=new ArrayList<>(score.entrySet());java.util.Collections.sort(list,(a,b)->Long.compare(b.getValue(),a.getValue()));
                LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(12),dp(8),dp(12),dp(12));root.setBackgroundColor(0xfff7f5fa);
                TextView sub951=tv("Verified paid-gift supporters • latest 250 room events",11,0xff77717f,true);sub951.setGravity(Gravity.CENTER);root.addView(sub951,new LinearLayout.LayoutParams(-1,dp(34)));
                if(list.isEmpty()){TextView empty=tv("🏆\\nNo gift ranking yet\\nSend the first gift to enter the board.",14,0xff81798b,true);empty.setGravity(Gravity.CENTER);root.addView(empty,new LinearLayout.LayoutParams(-1,dp(150)));}
                else{
                    LinearLayout podium=new LinearLayout(this);podium.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
                    int[] order={1,0,2};String[] medals={"🥇","🥈","🥉"};
                    for(int pos:order){if(pos>=list.size())continue;Map.Entry<String,Long> e=list.get(pos);LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setGravity(Gravity.CENTER);card.setBackground(bg(pos==0?0xffffefad:pos==1?0xffe9edf4:0xffffe1c4,16));TextView med=tv(medals[pos],25,0xff333333,false);med.setGravity(Gravity.CENTER);card.addView(med,new LinearLayout.LayoutParams(-1,dp(34)));card.addView(face347(displayNames10018.get(e.getKey()),memberPhotos540.get(e.getKey()),46),new LinearLayout.LayoutParams(dp(46),dp(46)));TextView nm=tv(displayNames10018.get(e.getKey()),12,0xff2c2930,true);nm.setGravity(Gravity.CENTER);nm.setSingleLine(true);card.addView(nm,new LinearLayout.LayoutParams(-1,dp(26)));TextView val=tv("💎 "+compactNumber(e.getValue()),11,0xff725b00,true);val.setGravity(Gravity.CENTER);card.addView(val,new LinearLayout.LayoutParams(-1,dp(24)));int h=pos==0?dp(158):dp(140);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,h,1);cp.setMargins(dp(3),0,dp(3),0);podium.addView(card,cp);}
                    root.addView(podium,new LinearLayout.LayoutParams(-1,dp(164)));
                    ScrollView sc=new ScrollView(this);LinearLayout rows=new LinearLayout(this);rows.setOrientation(LinearLayout.VERTICAL);sc.addView(rows);
                    for(int i=3;i<list.size()&&i<20;i++){Map.Entry<String,Long>e=list.get(i);LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(10),0,dp(10),0);row.setBackground(bg(Color.WHITE,12));TextView rank=tv(String.valueOf(i+1),13,0xff81798b,true);rank.setGravity(Gravity.CENTER);row.addView(rank,new LinearLayout.LayoutParams(dp(38),dp(48)));TextView name=tv(displayNames10018.get(e.getKey()),13,0xff2c2930,true);name.setSingleLine(true);row.addView(name,new LinearLayout.LayoutParams(0,dp(48),1));TextView val=tv("💎"+compactNumber(e.getValue())+"  • "+count.get(e.getKey())+" gifts",11,0xff756d7c,true);val.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);row.addView(val,new LinearLayout.LayoutParams(dp(145),dp(48)));LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(50));rp.setMargins(0,dp(2),0,dp(2));rows.addView(row,rp);}
                    root.addView(sc,new LinearLayout.LayoutParams(-1,Math.min(dp(360),Math.max(dp(80),(Math.max(0,Math.min(20,list.size())-3))*dp(52)))));
                }
                AlertDialog dlg951=new AlertDialog.Builder(this).setTitle(hourly?"Hourly Party List":"Contribution Ranking").setView(root).setNeutralButton(hourly?"Contributions":"Hourly",(d,w)->ranking347(!hourly)).setPositiveButton("Refresh",(d,w)->ranking347(hourly)).setNegativeButton("Close",null).create();dlg951.show();
            })
            .addOnFailureListener(e->{
                if(isActivePresence967(rankRoom10018,rankUid10025,rankGeneration10025)
                    &&memberSeen)
                    new AlertDialog.Builder(this).setTitle("Ranking unavailable")
                        .setMessage(msg(e)).setPositiveButton("Retry",(d,w)->roomRankingDialog())
                        .setNegativeButton("Close",null).show();
            });
    }
    private void allSeatRequestsDialog(){
        if(!canModerateSeatsV530()||!cloudRoom||db==null||roomId==null||user==null){toast("Host/co-host only");return;}
        final String room10016=roomId,actor10016=user.getUid();
        final int generation10016=presenceGeneration967;
        db.collection("live_rooms").document(room10016).collection("seat_requests")
            .orderBy("createdAt",Query.Direction.ASCENDING).get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
                if(!seatRequestContext10016(room10016,actor10016,generation10016))return;
                if(snap.isEmpty()){toast("No pending seat requests");return;}
                List<DocumentSnapshot> docs=new ArrayList<>();List<String> rows=new ArrayList<>();
                for(DocumentSnapshot d:snap.getDocuments()){
                    Long n=d.getLong("seatNo");String requestedUid10024=d.getString("uid");
                    if(n==null||n<1||n>maxSeats||requestedUid10024==null
                       ||!requestedUid10024.equals(d.getId()))continue;
                    if(verifiedMemberSessions.containsKey(requestedUid10024)&&!java.util.Objects.equals(verifiedMemberSessions.get(requestedUid10024),d.get("sessionId")))continue;
                    docs.add(d);rows.add(str(d,"name","User")+" • Seat "+n+(seatUids.containsKey(n.intValue())?"  ·  Occupied":""));
                }
                if(rows.isEmpty()){toast("No valid pending seat requests");return;}
                new AlertDialog.Builder(this).setTitle("📥 Seat requests")
                    .setItems(rows.toArray(new String[0]),(x,w)->{
                        if(!seatRequestContext10016(room10016,actor10016,generation10016)){
                            toast("Room changed; reopen requests");return;
                        }
                        DocumentSnapshot req=docs.get(w);Long n=req.getLong("seatNo");
                        if(n!=null)seatRequestDecision(req,n.intValue(),room10016,actor10016,generation10016);
                    }).setNeutralButton("Refresh",(d,w)->{if(seatRequestContext10016(room10016,actor10016,generation10016))allSeatRequestsDialog();})
                    .setNegativeButton("Close",null).show();
            }).addOnFailureListener(e->{
                if(seatRequestContext10016(room10016,actor10016,generation10016))toast(msg(e));
            });
    }
    private void coHostListDialog(){
        if(!isOwner()||!cloudRoom||db==null||roomId==null||user==null){toast("Host only");return;}
        final String room10018=roomId,owner10018=user.getUid();
        final int generation10018=presenceGeneration967;
        db.collection("live_rooms").document(room10018).collection("roles")
            .get(com.google.firebase.firestore.Source.SERVER).addOnSuccessListener(snap->{
            if(!isActivePresence967(room10018,owner10018,generation10018)||!isOwner())return;
            List<DocumentSnapshot> docs=new ArrayList<>();List<String> rows=new ArrayList<>();
            for(DocumentSnapshot d:snap.getDocuments())if("cohost".equals(d.getString("role"))){
                docs.add(d);rows.add("👑 "+memberNameForUid(d.getId()));
            }
            if(rows.isEmpty()){toast("No co-hosts assigned");return;}
            new AlertDialog.Builder(this).setTitle("👑 Co-host list")
                .setItems(rows.toArray(new String[0]),(x,w)->{
                    if(!isActivePresence967(room10018,owner10018,generation10018)||!isOwner())return;
                    DocumentSnapshot role10018=docs.get(w);
                    final String target10018=role10018.getId();
                    final String name10018=memberNameForUid(target10018);
                    new AlertDialog.Builder(this).setTitle(name10018)
                        .setMessage("Remove co-host role from this member?")
                        .setPositiveButton("Remove",(a,b)->{
                            if(!isActivePresence967(room10018,owner10018,generation10018)||!isOwner()){
                                toast("Room or host permission changed. Reopen co-host list.");return;
                            }
                            final DocumentReference roleRef10018=role10018.getReference();
                            db.runTransaction(tx10018->{
                                DocumentSnapshot current10018=tx10018.get(roleRef10018);
                                if(!current10018.exists()||!"cohost".equals(current10018.getString("role")))
                                    throw new IllegalStateException("Co-host role changed. Refresh the list.");
                                tx10018.delete(roleRef10018);return true;
                            }).addOnSuccessListener(ok->{
                                if(isActivePresence967(room10018,owner10018,generation10018)&&isOwner())
                                    toast("Co-host removed: "+name10018);
                            }).addOnFailureListener(error->{
                                if(isActivePresence967(room10018,owner10018,generation10018))
                                    toast("Cannot remove co-host: "+msg(error));
                            });
                        }).setNegativeButton("Cancel",null).show();
                }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->{
            if(isActivePresence967(room10018,owner10018,generation10018))toast(msg(e));
        });
    }
    private void banListDialog(){
        if(!isModerator()||!cloudRoom||db==null||roomId==null||user==null){toast("Host/co-host only");return;}
        final String banRoom10014=roomId,banActor10014=user.getUid();
        db.collection("live_rooms").document(banRoom10014).collection("room_bans").get().addOnSuccessListener(snap->{
            if(isFinishing()||isDestroyed()||!banRoom10014.equals(roomId)
                ||user==null||!banActor10014.equals(user.getUid())||!isModerator())return;
            List<DocumentSnapshot>docs=new ArrayList<>();List<String>rows=new ArrayList<>();
            for(DocumentSnapshot d:snap.getDocuments())if(Boolean.TRUE.equals(d.getBoolean("active"))){
                docs.add(d);String name=str(d,"name",memberNameForUid(d.getId()));String reason=str(d,"reason","No reason saved");com.google.firebase.Timestamp at=d.getTimestamp("createdAt");String when=at==null?"":new java.text.SimpleDateFormat("dd MMM • HH:mm",java.util.Locale.US).format(at.toDate());
                rows.add("🚫 "+name+"\n"+reason+(when.isEmpty()?"":" • "+when));
            }
            if(rows.isEmpty()){new AlertDialog.Builder(this).setTitle("🚫 Banned users").setMessage("No banned users in this room.").setPositiveButton("OK",null).show();return;}
            new AlertDialog.Builder(this).setTitle("🚫 Banned users • "+rows.size()).setItems(rows.toArray(new String[0]),(x,w)->{
                DocumentSnapshot d=docs.get(w);String name=str(d,"name",memberNameForUid(d.getId()));String reason=str(d,"reason","No reason saved");
                new AlertDialog.Builder(this).setTitle(name).setMessage("Reason: "+reason+"\n\nAllow this user to join again?").setPositiveButton("Unban",(a,b)->{
                    if(isFinishing()||isDestroyed()||!banRoom10014.equals(roomId)
                        ||user==null||!banActor10014.equals(user.getUid())||!isModerator()){
                        toast("Room or moderation role changed. Reopen ban list.");return;
                    }
                    final DocumentReference banRef10019=d.getReference();
                    db.runTransaction(tx10019->{
                        DocumentSnapshot current10019=tx10019.get(banRef10019);
                        if(!current10019.exists()||!Boolean.TRUE.equals(current10019.getBoolean("active"))
                            ||!java.util.Objects.equals(d.getTimestamp("createdAt"),current10019.getTimestamp("createdAt"))
                            ||!java.util.Objects.equals(d.getString("reason"),current10019.getString("reason")))
                            throw new IllegalStateException("Ban changed. Refresh banned users first.");
                        tx10019.delete(banRef10019);return true;
                    }).addOnSuccessListener(v->{
                        if(partyActivityCurrent10019(banRoom10014,banActor10014)&&isModerator()){
                            addEvent("unban",safeName()+" unbanned "+name);toast(name+" unbanned");
                        }
                    }).addOnFailureListener(e->{
                        if(partyActivityCurrent10019(banRoom10014,banActor10014))toast("Unban failed: "+msg(e));
                    });
                }).setNegativeButton("Cancel",null).show();
            }).setNegativeButton("Close",null).show();
        }).addOnFailureListener(e->toast(msg(e)));
    }
    private void showRows(String title,List<String> rows,String empty){
        if(rows==null||rows.isEmpty()){new AlertDialog.Builder(this).setTitle(title).setMessage(empty).setPositiveButton("OK",null).show();return;}
        new AlertDialog.Builder(this).setTitle(title).setItems(rows.toArray(new String[0]),null).setNegativeButton("Close",null).show();
    }

    private void followUser(String uid,String name){
        if(user==null||db==null){toast("Sign in to follow");return;}
        KingFollowLive9997.ensureFollowing(db,user,uid,safeName(),(following,error)->{
            if(isFinishing()||isDestroyed())return;
            if(error!=null)toast("Follow not saved: "+msg(error));
            else toast("Following "+name);
        });
    }
    private void reportUser(String uid,String name){report366(uid,null);}
    private void hostToggleSeat(int no){
        if(!isModerator()||user==null||!cloudRoom||db==null||roomId==null){
            toast("Host/co-host in a live room only");return;
        }
        final String expectedUid10013=seatUids.get(no);
        if(expectedUid10013==null||expectedUid10013.isEmpty()){
            toast("The selected seat is empty");return;
        }
        if(expectedUid10013.equals(user.getUid())){
            // Only the microphone owner can activate their own actual RTC audio.
            toggleMic();return;
        }
        if(!Boolean.TRUE.equals(seatMics.get(no))){
            toast("Only the seated member can switch their mic on");return;
        }
        final String moderationRoom10013=roomId, actor10013=user==null?null:user.getUid();
        final int visit10013=presenceGeneration967;
        DocumentReference seat10013=db.collection("live_rooms").document(moderationRoom10013)
            .collection("seats").document(String.valueOf(no));
        db.runTransaction(tx->{
            DocumentSnapshot current10013=tx.get(seat10013);
            if(!current10013.exists()||!expectedUid10013.equals(current10013.getString("uid")))
                throw new IllegalStateException("Seat changed; reopen member menu");
            if(!Boolean.TRUE.equals(current10013.getBoolean("micOn")))return false;
            tx.update(seat10013,"micOn",false);
            return true;
        }).addOnSuccessListener(changed10013->{
            if(isActivePresence967(moderationRoom10013,actor10013,visit10013)&&Boolean.TRUE.equals(changed10013))
                addEvent("seat_mic", "Host muted seat "+no);
        }).addOnFailureListener(error10013->{
            if(isActivePresence967(moderationRoom10013,actor10013,visit10013))toast("Mute failed: "+msg(error10013));
        });
    }
    private void hostRemoveSeat(int no){
        if(!isModerator()){toast("Host/co-host only");return;}
        if(cloudRoom&&db!=null){
            // All in-room seat menus must use the same occupant-checked transaction.
            // Never delete a seat blindly after an old menu has been left open.
            kickSeatV530(no,false);
        }else{
            localRemovedSeats.add(no);seatNames.remove(no);seatMics.remove(no);rebuildSeats();
        }
    }
    private void karaokeDialog(){
        String[] songs={"🔎 Search room song library","🎵 Romantic Hits","🎤 Bollywood Mix","🎶 Party Beats","💜 Love Songs","🔥 Trending Music","＋ Custom song title"};
        new AlertDialog.Builder(this).setCustomTitle(menuHeader354("Sing / Song request",musicNames.isEmpty()?"Room playlist is empty • presets and custom requests are available.":"Room playlist: "+musicNames.size()+" song"+(musicNames.size()==1?"":"s"))).setItems(songs,(d,w)->{
                if(w==0){searchKtvSongs940();return;}
                if(w==songs.length-1){final EditText e=new EditText(this);e.setHint("Song title");new AlertDialog.Builder(this).setTitle("Request a song").setView(e).setPositiveButton("Request",(x,y)->requestSong(e.getText().toString().trim())).setNegativeButton("Cancel",null).show();}
                else requestSong(songs[w].substring(songs[w].indexOf(' ')+1));
            }).setNegativeButton("Close",null).show();
    }
    private void searchKtvSongs940(){
        final EditText e=new EditText(this);e.setHint("Search room playlist");e.setSingleLine(true);
        new AlertDialog.Builder(this).setTitle("🔎 KTV Song Search").setView(e).setNegativeButton("Cancel",null).setNeutralButton("Show all",(d,w)->showKtvSongResults940(""))
            .setPositiveButton("Search",(d,w)->showKtvSongResults940(e.getText().toString().trim())).show();
    }
    private void showKtvSongResults940(String query){
        String q=query==null?"":query.trim().toLowerCase(java.util.Locale.US);List<String> rows=new ArrayList<>();
        for(String song:musicNames){if(song==null||song.trim().isEmpty())continue;if(q.isEmpty()||song.toLowerCase(java.util.Locale.US).contains(q))rows.add(song);if(rows.size()>=50)break;}
        if(rows.isEmpty()){new AlertDialog.Builder(this).setTitle("KTV Song Search").setMessage(musicNames.isEmpty()?"No songs are in the room playlist yet.":"No song matched “"+query+"”.").setPositiveButton("Custom request",(d,w)->{final EditText x=new EditText(this);x.setHint("Song title");new AlertDialog.Builder(this).setTitle("Request a song").setView(x).setPositiveButton("Request",(a,b)->requestSong(x.getText().toString().trim())).setNegativeButton("Cancel",null).show();}).setNegativeButton("Close",null).show();return;}
        new AlertDialog.Builder(this).setTitle("🎤 Songs • "+rows.size()).setItems(rows.toArray(new String[0]),(d,w)->requestSong(rows.get(w))).setNeutralButton("Search again",(d,w)->searchKtvSongs940()).setNegativeButton("Close",null).show();
    }
    private boolean songRequestPending216;
    private void requestSong(String song){
        if(song==null||song.trim().isEmpty()){toast("Enter a song title");return;}
        final String title=songTitle367(song,"");
        if(!cloudRoom||db==null||user==null||!memberSeen||!KingNetwork.online(this)){
            toast("Join a live Party online to request a song");return;
        }
        if(songRequestPending216){toast("A song request is awaiting confirmation");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        if(!activeActionVisit187(visit))return;
        final String actor=user.getUid(),session=presenceSession967;
        final DocumentReference room=db.collection("live_rooms").document(roomId);
        final DocumentReference member=room.collection("members").document(actor),event=room.collection("events").document();
        final Map<String,Object> data=new HashMap<>();
        String message=safeName()+" requested 🎵 "+title;
        data.put("actorUid",actor);data.put("actorName",safeName());
        data.put("type","song");data.put("songName",title);data.put("text",message.substring(0,Math.min(300,message.length())));
        data.put("createdAt",FieldValue.serverTimestamp());
        songRequestPending216=true;
        db.runTransaction(tx->{
            DocumentSnapshot r=tx.get(room),m=tx.get(member);
            if(!KingPartyChat185.serverAllows(r.exists(),Boolean.TRUE.equals(r.getBoolean("closed")),m.exists(),
                    actor,session,m.getString("uid"),m.getString("sessionId")))
                throw new IllegalStateException("Room visit ended");
            tx.set(event,data);return true;
        }).addOnSuccessListener(done->{songRequestPending216=false;
            if(activeActionVisit187(visit))toast("Song request shared with room: "+title);
        }).addOnFailureListener(error->{songRequestPending216=false;
            if(activeActionVisit187(visit))toast("Song request not confirmed. Retry online.");
        });
    }
    // Distinguish a real Firestore room dice session from the separate game
    // catalog. Do not treat a decorative room button as an active multiplayer game.
    private void openPartyGameChooser9915(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            toast("Join a live Firebase Party to start room games");return;
        }
        String room228=roomId,uid228=user.getUid();int visit228=presenceGeneration967;
        LinearLayout menu228=new LinearLayout(this);menu228.setOrientation(LinearLayout.VERTICAL);
        menu228.setPadding(dp(14),dp(16),dp(14),dp(16));menu228.setBackgroundColor(0xff130f28);
        TextView heading228=tv("KING Party Games",21,0xffffdc8b,true);
        KingTrim228.gild(heading228);heading228.setGravity(Gravity.CENTER);
        menu228.addView(heading228,new LinearLayout.LayoutParams(-1,dp(48)));
        android.widget.ScrollView scroll228=new android.widget.ScrollView(this);scroll228.addView(menu228);
        AlertDialog dialog228=new AlertDialog.Builder(this).setView(scroll228).setNegativeButton("Close",null).create();
        String[] names228={"Ludo  •  Free","Carrom  •  Free","Chess  •  Free","Diamond Hunt"};
        String[] art264={"ludo","carrom","chess","diamond hunt"};
        Runnable[] actions228={()->openRoomGames740("Ludo"),()->openRoomGames740("Carrom"),this::openLiveChess9917,()->runRoomEvent("Diamond Hunt")};
        for(int n=0;n<names228.length;n++){
            final int pick=n;
            LinearLayout tile228=new LinearLayout(this);tile228.setGravity(Gravity.CENTER_VERTICAL);
            tile228.setPadding(dp(8),dp(5),dp(12),dp(5));
            tile228.setBackground(KingTrim228.panel(n+3,getResources().getDisplayMetrics().density,true));
            KingGameArtView preview264=new KingGameArtView(this,art264[n],"");
            preview264.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tile228.addView(preview264,new LinearLayout.LayoutParams(dp(88),dp(64)));
            TextView name264=tv(names228[n],15,Color.WHITE,true);
            name264.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams nameSlot264=new LinearLayout.LayoutParams(0,-1,1);nameSlot264.leftMargin=dp(12);
            tile228.addView(name264,nameSlot264);
            TextView arrow264=tv("›",22,0xffffdc8b,true);tile228.addView(arrow264,new LinearLayout.LayoutParams(dp(20),-2));
            tile228.setContentDescription(names228[n]);tile228.setFocusable(true);
            tile228.setOnClickListener(v->{dialog228.dismiss();
                if(isActivePresence967(room228,uid228,visit228)&&memberSeen)actions228[pick].run();});
            LinearLayout.LayoutParams slot228=new LinearLayout.LayoutParams(-1,dp(76));slot228.topMargin=dp(7);
            menu228.addView(tile228,slot228);
        }
        dialog228.show();
    }

    private void openLiveKnife9923(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            toast("Join a live Party to play Flying Knife");return;
        }
        Intent knife9923=new Intent(this,KingKnifeArena9923Activity.class);
        knife9923.putExtra("roomId",roomId);
        startActivity(knife9923);
    }

    private void openLiveChess9917(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            toast("Join a live Firebase Party before Chess");return;
        }
        Intent chess9917=new Intent(this,KingLiveChessActivity.class);
        chess9917.putExtra("roomId",roomId);
        startActivity(chess9917);
    }

    private void openInRoomDice997(){
        if(!cloudRoom||!memberSeen||db==null||user==null||roomId==null){
            toast("Join a live Firebase Party before playing");return;
        }
        KingRoomDice997.open(this,db,user,roomId,safeName(),this::openRoomGames740);
    }

    private void openRoomGames740(){openRoomGames740("");}
    private void openRoomGames740(String requestedGame10100){
        if(!cloudRoom||db==null||user==null||roomId==null||roomId.trim().isEmpty()){toast("Join a live Firebase Party room for multiplayer games");return;}
        if(!memberSeen){toast("Join a live Party first");return;}
        if("chess".equalsIgnoreCase(requestedGame10100)){openLiveChess9917();return;}
        if("carrom".equalsIgnoreCase(requestedGame10100)){startActivity(new Intent(this,KingOnlineCarrom162Activity.class).putExtra("roomId",roomId));return;}
        if("ludo".equalsIgnoreCase(requestedGame10100)){
            startActivity(new Intent(this,OnlineLudoActivity.class).putExtra("ludoCode",partyLudoCode862(roomId)).putExtra("partyRoomMode",true).putExtra("partyRoomHost",isModerator()).putExtra("partyRoomId",roomId).putExtra("partyRoomName",roomName));return;
        }
        if("Diamond Hunt".equalsIgnoreCase(requestedGame10100)){runRoomEvent("Diamond Hunt");return;}
        if(isPartyEvent363(requestedGame10100)){
            startActivity(new Intent(this,RoomGameActivity.class)
                .putExtra("roomId",roomId).putExtra("roomName",roomName)
                .putExtra("displayName",safeName()).putExtra("requestedGame",requestedGame10100));
            return;
        }
        openPartyGameChooser9915();
    }
    static boolean isPartyEvent363(String title){
        return "Slot Clash".equals(title)||"Crazy Zoo".equals(title)
            ||"Live Sheep Sprint".equals(title)||"Treasure Hunt".equals(title);
    }
    private String partyLudoCode862(String seed){
        final String chars="ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";
        try{
            byte[] d=java.security.MessageDigest.getInstance("SHA-256").digest(seed.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder b=new StringBuilder(6);
            for(int i=0;i<6;i++)b.append(chars.charAt((d[i]&0xff)%chars.length()));
            return b.toString();
        }catch(Exception ignored){
            long h=seed.hashCode()&0xffffffffL;StringBuilder b=new StringBuilder(6);
            for(int i=0;i<6;i++){b.append(chars.charAt((int)(h%chars.length())));h=(h*1103515245L+12345L)&0xffffffffL;}
            return b.toString();
        }
    }

    private void openGames(){openMainTab(2);}
    private void renameRoomDialog(){
        if(!isOwner()||roomId==null)return;
        final String room=roomId,uid=user==null?"":user.getUid();
        final int visit=presenceGeneration967;
        EditText name=new EditText(this);name.setSingleLine(true);name.setText(roomName);
        name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Rename room").setView(name)
            .setPositiveButton("Save",null).setNegativeButton("Cancel",null).show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            String value=name.getText().toString().trim();
            if(value.length()<2){name.setError("Enter at least two characters.");return;}
            if(!room.equals(roomId)||!isOwner()||(cloudRoom&&!isActivePresence967(room,uid,visit))){dialog.dismiss();return;}
            if(cloudRoom)setRoomValue("name",value);
            else{roomName=value;refreshRoomHeader();}
            dialog.dismiss();
        });
    }
    private void changeCategoryDialog(){if(!isOwner())return;final KingPartyActionVisit187 visit187=captureActionVisit187();String[] cats={"Chat","Date","Music","KTV","Radio","Sing","Game","PK","Pick Me","Family","Multi Video","Event","Birthday","Wedding"};new AlertDialog.Builder(this).setTitle("Room category").setItems(cats,(d,w)->{if(!activeActionVisit187(visit187)||!isOwner())return;if(cloudRoom)setRoomValue("category",cats[w]);else roomCategory=cats[w];}).show();}
    private void changeThemeDialog(){atmospherePanel();}
    private void changeSeatCount(){if(!isOwner())return;seatLayoutPanel();}

    private void toggleFollow(){
        if(user==null||ownerUid==null||db==null){toast("Firebase sign-in required to follow");return;}
        KingFollowLive9997.toggle(db,user,ownerUid,safeName(),(following,error)->{
            if(isFinishing()||isDestroyed())return;
            if(error!=null){toast("Follow not changed: "+msg(error));return;}
            if(followLabel!=null)followLabel.setText(Boolean.TRUE.equals(following)?"✓ Following":"＋ Follow");
        });
    }

    private boolean currentVisitDocument10026(DocumentSnapshot item){
        if(item==null||roomId==null||roomVisitStarted10026<=0)return false;
        com.google.firebase.Timestamp stamp=item.getTimestamp("createdAt");
        // Firestore SERVER timestamps are authoritative, not local cached rows.
        return stamp!=null&&roomEffectClock.withinVisit(stamp.toDate().getTime(),roomVisitStarted10026);
    }

    // A server snapshot can report absence while a fast network reconnect is
    // restoring this session. Recheck after a short grace period and let the
    // member choose whether to rejoin; never eject on the first snapshot.
    private final android.os.Handler memberRecoveryHandler10077=
        new android.os.Handler(android.os.Looper.getMainLooper());
    private void verifyMissingMemberAndOfferRejoin10077(String expectedRoom,String expectedUid,
            int expectedVisit,int expectedBinding){
        if(memberRecoveryDialogOpen10077||db==null||expectedRoom==null||expectedUid==null)return;
        final String expectedSession=presenceSession967;
        memberRecoveryHandler10077.postDelayed(()->{
            if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                ||!expectedSession.equals(presenceSession967)||memberRecoveryDialogOpen10077)return;
            DocumentReference roomRef=db.collection("live_rooms").document(expectedRoom);
            roomRef.collection("members").document(expectedUid)
                .get(com.google.firebase.firestore.Source.SERVER)
                .addOnSuccessListener(freshMember->{
                    if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                        ||!expectedSession.equals(presenceSession967))return;
                    if(freshMember!=null&&freshMember.exists()
                        &&expectedUid.equals(freshMember.getString("uid"))){
                        if(!KingRoomPresence967.matchesSession(expectedUid,expectedSession,
                            freshMember.getString("uid"),freshMember.getString("sessionId")))leaveReplacedRoom();
                        return;
                    }
                    roomRef.collection("room_bans").document(expectedUid)
                        .get(com.google.firebase.firestore.Source.SERVER)
                        .addOnSuccessListener(ban->{
                            if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                                ||!expectedSession.equals(presenceSession967))return;
                            if(ban!=null&&ban.exists()&&Boolean.TRUE.equals(ban.getBoolean("active"))){
                                toast("You are banned from this room");leaveRoom();return;
                            }
                            roomRef.get(com.google.firebase.firestore.Source.SERVER)
                                .addOnSuccessListener(liveRoom->{
                                    if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                                        ||!expectedSession.equals(presenceSession967))return;
                                    if(liveRoom==null||!liveRoom.exists()
                                        ||Boolean.TRUE.equals(liveRoom.getBoolean("closed"))){
                                        toast("This Party Room is closed");leaveRoom();return;
                                    }
                                    if(memberRecoveryDialogOpen10077)return;
                                    memberRecoveryDialogOpen10077=true;
                                    AlertDialog dialog=new AlertDialog.Builder(this)
                                        .setTitle("Party connection interrupted")
                                        .setMessage("Your room membership could not be confirmed. Rejoin the room or leave for the Party list.")
                                        .setPositiveButton("Rejoin",(d,w)->{
                                            if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                                                ||!expectedSession.equals(presenceSession967))return;
                                            roomRef.get(com.google.firebase.firestore.Source.SERVER)
                                                .addOnSuccessListener(latest->{
                                                    if(!activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                                                        ||!expectedSession.equals(presenceSession967))return;
                                                    if(latest==null||!latest.exists()
                                                        ||Boolean.TRUE.equals(latest.getBoolean("closed"))){
                                                        toast("This Party Room is no longer available");leaveRoom();return;
                                                    }
                                                    openRoomDoc891(latest);
                                                }).addOnFailureListener(error->toast("Could not verify the room. Check internet and retry."));
                                        })
                                        .setNegativeButton("Leave",(d,w)->{
                                            if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding)
                                                &&expectedSession.equals(presenceSession967))leaveRoom();
                                        }).create();
                                    memberRecoveryDialog184=dialog;
                                    dialog.setOnDismissListener(d->{
                                        if(memberRecoveryDialog184==dialog){
                                            memberRecoveryDialog184=null;memberRecoveryDialogOpen10077=false;
                                        }
                                    });
                                    dialog.show();
                                })
                                .addOnFailureListener(error->{
                                    if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))
                                        setOnlineState900(false,"Room check failed • reconnecting");
                                });
                        })
                        .addOnFailureListener(error->{
                            if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))
                                setOnlineState900(false,"Membership check failed • reconnecting");
                        });
                })
                .addOnFailureListener(error->{
                    if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))
                        setOnlineState900(false,"Membership check failed • reconnecting");
                });
        },1200L);
    }

    private void applyMemberRoster(List<DocumentSnapshot> documents){
        List<String> names=new ArrayList<>();
        Map<String,String> uids=new HashMap<>(),photos=new HashMap<>(),frames=new HashMap<>(),effects=new HashMap<>();
        Map<String,Integer> levels=new HashMap<>(),vip=new HashMap<>();
        verifiedMemberSessions.clear();
        for(DocumentSnapshot person:documents){
            String uid=person.getId(),name=str(person,"name","User");
            Object session=person.get("sessionId");
            if(uid.equals(person.get("uid"))&&session instanceof String&&!((String)session).isEmpty())
                verifiedMemberSessions.put(uid,(String)session);
            if(uids.containsKey(name)){
                String unique=name+" · "+uid;
                name=unique.substring(0,Math.min(unique.length(),name.length()+9));
                if(uids.containsKey(name))name=unique;
            }
            names.add(name);uids.put(name,uid);
            String photo=person.getString("photoUrl"),frame=person.getString("equippedFrame"),effect=person.getString("entranceEffect");
            if(photo!=null)photos.put(uid,photo);
            if(frame!=null)frames.put(uid,frame);
            if(effect!=null)effects.put(uid,effect);
            Long level=person.getLong("level"),tier=person.getLong("vipLevel");
            levels.put(uid,level==null?1:level.intValue());vip.put(uid,tier==null?0:tier.intValue());
        }
        boolean visualsChanged=!names.equals(memberNames)||!uids.equals(memberUids)||!photos.equals(memberPhotos540)
            ||!frames.equals(memberFrame730)||!levels.equals(memberLevel720)||!vip.equals(memberVip720);
        if(visualsChanged){
            memberNames.clear();memberNames.addAll(names);
            memberUids.clear();memberUids.putAll(uids);
            memberPhotos540.clear();memberPhotos540.putAll(photos);
            if(giftShopDialog!=null&&giftShopDialog.isShowing()){
                String current=giftRecipients().get(giftTargetUid);
                if(current==null){giftTargetUid="";giftTargetName="";}
                else giftTargetName=current;
                refreshGiftSelection867();
            }
            memberFrame730.clear();memberFrame730.putAll(frames);
            memberLevel720.clear();memberLevel720.putAll(levels);
            memberVip720.clear();memberVip720.putAll(vip);
            pruneChatWatches199();rebuildSeats();rebuildMemberStrip();refreshChatIdentities197();
        }
        memberEffect730.clear();memberEffect730.putAll(effects);
        liveMemberCount=documents.size();
        if(solo231!=null&&liveMemberCount>1){
            endSolo231();
            voiceState10065("Tap Mic to talk");
            toast("Solo check stopped · Tap Mic to talk to the room");
        }
        refreshPeopleCounts();
    }

    private void attachCloudRoom() {
        attachV530RealtimeHelpers();
        if(db==null||user==null||roomId==null||roomId.trim().isEmpty())return;
        final DocumentReference room=db.collection("live_rooms").document(roomId);
        final String expectedRoom982=room.getId(),expectedUid982=user.getUid();
        final int visit982=presenceGeneration967,binding982=roomListenerGeneration982;
        template347=nullSafe347(template347);
        template347=room.collection("room_templates").document("current").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(d,error)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||error!=null||d==null||d.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites())return;
            String next=str(d,"round347","");
            if(!next.equals(round347)){picks347.clear();seen347.clear();}
            round347=next;
            activeRoomTemplate=d.exists()&&Boolean.TRUE.equals(d.get("active"))?str(d,"name","Chat room"):"Chat room";
            rebuildSeats();
            pickWatch347=nullSafe347(pickWatch347);
            if(pickMode347()){
                pickWatch347=room.collection("events").whereEqualTo("round347",next).limit(40)
                    .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(rows,err)->{
                        if(activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)&&next.equals(round347)
                            &&err==null&&rows!=null&&!rows.getMetadata().isFromCache())readPicks347(rows);
                    });
            }
        });
        roomListener=room.addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,e)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))return;
            if(e!=null||doc==null)return;
            if(doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites()){
                // Cached room settings cannot grant a locked-room, moderation, or mic policy transition.
                return;
            }
            if(!doc.exists()){toast("Room removed from server");leaveRoom();return;}
            if(Boolean.TRUE.equals(doc.getBoolean("closed"))){
                toast("Room closed • leaving");leaveRoom();return;
            }
            if(!isModerator()&&"member_follow".equals(doc.getString("entranceMode"))
                &&!roomEntryEpoch9936.equals(str(doc,"entryEpoch",""))){
                toast("Room access changed. Join again to verify your connection.");
                leaveRoom();
                return;
            }
            String latestRoomName=str(doc,"name",roomName);
            if(!latestRoomName.equals(roomName)){
                roomName=latestRoomName;
                if(partyMinimized)KingNav.refreshMinimizedRoom();
            }
            queueEnabled290=Boolean.TRUE.equals(doc.getBoolean("queueEnabled"));
            queueRoom290=expectedRoom982;queueVisit290=visit982;
            hostConsoleEnabled=Boolean.TRUE.equals(doc.getBoolean("hostConsoleEnabled"));
            roomFrame=KingRoomFrame.from(doc.get("roomFrame"));
            if(roomStageArt!=null)roomStageArt.setFrame(user!=null&&user.getUid().equals(verifiedOwner235)?roomFrame:KingRoomFrame.NONE);
            roomCoverUrl=str(doc,"coverUrl",str(doc,"roomPhotoUrl",""));
            refreshRoomHeader();
            applyRoomPoster(doc);
            announcement=str(doc,"announcement",announcement);roomCategory=str(doc,"category",roomCategory);applyRoomTheme(str(doc,"theme",roomTheme));Long ms=doc.getLong("maxSeats");if(ms!=null){maxSeats=KingPartyLiveSeats9970.capacity(ms.intValue());}Long mm=doc.getLong("maxMembers");if(mm!=null)maxMembers930=(int)Math.max(10,Math.min(200,mm));loadRoomPersonalSettings();rebuildSeats();roomLocked=Boolean.TRUE.equals(doc.getBoolean("locked"));muteAll=Boolean.TRUE.equals(doc.getBoolean("muteAll"));if(muteAll&&!isModerator()&&micOn){micOn=false;revokeMicConsent9956();if(mySeat>0)muteOwnedSeat9920("moderator-mute-all");refreshMicControl();}roomPrivate=Boolean.TRUE.equals(doc.getBoolean("isPrivate"));roomHasPassword=Boolean.TRUE.equals(doc.getBoolean("hasPassword"));roomEntranceMode9931=str(doc,"entranceMode","legacy");roomEntryEpoch9936=str(doc,"entryEpoch","");
            if(mySeat>0&&!KingPartyLiveSeats9970.canOccupy(maxSeats,mySeat,hostConsoleEnabled,isOwner())){
                micOn=false;revokeMicConsent9956();muteOwnedSeat9920("seat-layout-changed");refreshMicControl();
            }
            roomVoicePolicyVerified=true;
            checkCloudflareVoiceConfig10066(expectedRoom982,expectedUid982,visit982,binding982,false);
            if(!canConnectPartyVoice()&&(inRoomVoiceJoined940||micOn||roomVoiceOptedIn957)){
                micOn=false;
                roomVoiceOptedIn957=false;
                soundOn=false;
                revokeMicConsent9956();
                clearVoiceRejoin9957();
                if(mySeat>0)muteOwnedSeat9920("restricted-voice");
                stopInRoomVoice940(true);
                refreshMicControl();
                showPartyVoiceUnavailable();
            }
            if(announcementLabel!=null)announcementLabel.setText((roomLocked?"🔒  ":"📢  ")+announcement);refreshRoomState();});
        roleListener=room.collection("roles").document(expectedUid982)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,e)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))return;
            if(e!=null||doc==null||doc.getMetadata().isFromCache()||doc.getMetadata().hasPendingWrites())return;
            boolean old=coHost;coHost=doc.exists()&&"cohost".equals(doc.getString("role"));refreshRoomState();refreshChatIdentities197();
            refreshRoomChatAccess();
            if(old!=coHost&&!isOwner()){
                if(liveEmojiSheet!=null)liveEmojiSheet.dismiss();
                if(roomMusicPlaylistSheet!=null)roomMusicPlaylistSheet.dismiss();
                if(page!=null)page.post(()->{
                    if(activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))renderParty();
                });
            }
        });
        roomChannelAccessListener=room.collection("room_settings").document("channel_access")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(settings,error)->{
                if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)
                    ||error!=null||settings==null||settings.getMetadata().isFromCache()
                    ||settings.getMetadata().hasPendingWrites())return;
                boolean previousChatAccess=canSendRoomChat(),previousMusicAccess=canControlRoomMusic();
                moderatorsOnlyChat="moderators".equals(settings.getString("chatMode"));
                administratorMusicAllowed=!Boolean.FALSE.equals(settings.getBoolean("adminMusic"));
                refreshRoomChatAccess();
                if(previousChatAccess!=canSendRoomChat()&&liveEmojiSheet!=null)liveEmojiSheet.dismiss();
                if(previousMusicAccess!=canControlRoomMusic())refreshOpenPlaylist();
            });
        selfMemberListener=room.collection("members").document(expectedUid982)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(doc,error)->{
                if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)
                    ||error!=null||doc==null||doc.getMetadata().isFromCache()
                    ||doc.getMetadata().hasPendingWrites())return;
                if(doc.exists()){
                    if(!presenceSession967.equals(doc.getString("sessionId"))){
                        leaveReplacedRoom();
                        return;
                    }
                    com.google.firebase.Timestamp joined=doc.getTimestamp("joinedAt");
                    com.google.firebase.Timestamp sampled=doc.getTimestamp("lastSeenAt");
                    if(joined!=null&&sampled!=null&&roomEffectClock.observe(
                        joined.toDate().getTime(),sampled.toDate().getTime(),android.os.SystemClock.elapsedRealtime()))
                        recoverRecentGifts9942();
                }else if(memberSeen){
                    verifyMissingMemberAndOfferRejoin10077(expectedRoom982,expectedUid982,visit982,binding982);
                }
            });
        roomBanListener=room.collection("room_bans").document(expectedUid982).addSnapshotListener((doc,e)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))return;
            if(e==null&&doc!=null&&doc.exists()&&!doc.getMetadata().isFromCache()
                &&Boolean.TRUE.equals(doc.getBoolean("active"))&&!isOwner()){toast("You are banned from this room");leaveRoom();}
        });
        seatLocksListener=room.collection("seat_locks").addSnapshotListener((snap,e)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||e!=null||snap==null)return;
            lockedSeats.clear();lockedSeats940.clear();
            for(DocumentSnapshot d:snap.getDocuments()){
                if(Boolean.TRUE.equals(d.getBoolean("locked"))){
                    try{int seat968=Integer.parseInt(d.getId());lockedSeats.add(seat968);lockedSeats940.add(seat968);}
                    catch(Exception ignored){}
                }
            }
            rebuildSeats();
        });
        seatsListener=room.collection("seats").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,e)->{if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||e!=null||snap==null)return;
            // A cached seat cannot grant microphone transmission rights.
            if(snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites()){
                micOn=false;setInlineAudioMuted940(true);refreshMicControl();return;
            }
            seatNames.clear();seatUids.clear();seatMics.clear();mySeat=-1;
            for(DocumentSnapshot d:snap.getDocuments()){
                int no;try{no=Integer.parseInt(d.getId());}catch(Exception ex){continue;}
                String uid=d.getString("uid");
                if(uid==null||uid.trim().isEmpty()||no<1||no>KingPartyLiveSeats9970.MAX_SEAT_ID)continue;
                seatNames.put(no,str(d,"name","Guest"));seatUids.put(no,uid);seatMics.put(no,Boolean.TRUE.equals(d.getBoolean("micOn")));
            }
            if(rounds364!=null)rounds364.seatsChanged366();
            mySeat=KingPartySeatRoster190.canonical(seatUids,expectedUid982);
            if(!KingPartyLiveSeats9970.canOccupy(maxSeats,mySeat,hostConsoleEnabled,isOwner()))mySeat=-1;
            boolean unique=KingPartySeatRoster190.unique(seatUids,expectedUid982,mySeat);
            if(duoPeer223!=null&&(!seatUids.containsValue(duoPeer223)||(!unique&&inRoomVoiceJoined940))){
                micOn=false;revokeMicConsent9956();roomVoiceOptedIn957=false;soundOn=false;
                stopInRoomVoice940(true);if(mySeat>0)muteOwnedSeat9920("duo-seat-left");
            }
            boolean serverMic9956=Boolean.TRUE.equals(seatMics.get(mySeat));
            if(!unique||!serverMic9956||mySeat!=consentSeat9956)revokeMicConsent9956();
            micOn=unique&&KingPartyMicConsent9956.canTransmit(localMicConsent9956,cloudRoom,
                roomId,consentRoom9956,mySeat,consentSeat9956,expectedUid982,seatUids.get(mySeat),serverMic9956,muteAll,isModerator());
            if(liveKtv367!=null&&liveKtv367.visible())liveKtv367.render();
            setInlineAudioMuted940(!canTransmitMic9956());pruneChatWatches199();rebuildSeats();refreshPeopleCounts();if(micLabel!=null){refreshMicControl();}continueMic219();maybeOpenSeat344();});
        // Reuses seatLocksListener for both views; no duplicate Firestore subscription.
        membersListener=room.collection("members").addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,e)->{if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||snap==null||e!=null)return;
            // Report verified live population, not an offline cached headcount.
            if(snap.getMetadata().isFromCache()||snap.getMetadata().hasPendingWrites())return;
            applyMemberRoster(snap.getDocuments());
            showMicInvite224(snap.getDocuments());
        });
        attachCloudMusicPlaylist(room);
        watchCP236(room.getId(),user.getUid(),presenceGeneration967,roomListenerGeneration982);
        attachMusicSync(room);
        attachGameState(room);
        if(isOwner()){
            if(invitations364!=null)invitations364.remove();
            invitations364=db.collection("live_rooms").whereEqualTo("pkTarget364",expectedRoom982).limit(60)
                .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(invites364,err364)->{
                    if(err364!=null||invites364==null||invites364.getMetadata().isFromCache()
                        ||!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||!isOwner())return;
                    for(com.google.firebase.firestore.DocumentChange change364:invites364.getDocumentChanges()){
                        DocumentSnapshot challenge364=change364.getDocument();
                        if(change364.getType()==com.google.firebase.firestore.DocumentChange.Type.ADDED&&"ask".equals(challenge364.get("pkAction364"))
                            &&KingRounds364.available(challenge364)&&KingRounds364.ms(challenge364.get("pkAt364"))+300000>System.currentTimeMillis()){
                            toast("PK invitation from "+str(challenge364,"name","Party")+" • Open Audio PK → Invitations");
                            break;
                        }
                    }
                });
        }
        if(isModerator()){
            seatRequestsListener=room.collection("seat_requests").addSnapshotListener((snap,e)->{
                if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))return;
                pendingSeatRequests=(e==null&&snap!=null)?snap.size():0;
                if(queue347!=null)queue347.setText("Queue "+pendingSeatRequests);
                if(seatRequestLabel!=null)seatRequestLabel.setText("📥 Requests "+pendingSeatRequests);
                refreshRoomState();
            });
        }
        blockListReady366=false;
        blocks366=db.collection("blocks").whereEqualTo("ownerUid",expectedUid982)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(list,error)->{
                if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982))return;
                if(error!=null||list==null){
                    blockListReady366=false;timeline252();toast("Chat paused. Rejoin to refresh your block list.");return;
                }
                if(list.getMetadata().isFromCache()||list.getMetadata().hasPendingWrites())return;
                hiddenSenders366.clear();
                for(DocumentSnapshot block:list){
                    String target=str(block,"targetUid","");
                    if(!target.isEmpty())hiddenSenders366.add(target);
                }
                blockListReady366=true;timeline252();if(liveKtv367!=null&&liveKtv367.visible())liveKtv367.render();
            });
        messagesListener=room.collection("messages").orderBy("createdAt",Query.Direction.ASCENDING).limitToLast(120)
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,error)->{
                if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)
                    ||error!=null||snap==null||chatBox==null||snap.getMetadata().isFromCache())return;
                syncRoomChat(snap.getDocuments());
            });
        // Watch recipient-confirmed deliveries, not just Firestore write ACK.
        // A sender only sees receipts for Gifts their own account sent.
        if(giftReceiptListener9941!=null)giftReceiptListener9941.remove();
        giftReceiptInitial9941=false;seenGiftReceipts9941.clear();
        giftReceiptListener9941=room.collection("gift_receipts")
            .whereEqualTo("senderUid",expectedUid982).limit(60)
            .addSnapshotListener((receipts,err)->{
              if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)
                 ||err!=null||receipts==null)return;
              if(receipts.getMetadata().isFromCache())return;
              if(!giftReceiptInitial9941){
                  for(DocumentSnapshot row:receipts.getDocuments())seenGiftReceipts9941.add(row.getId());
                  giftReceiptInitial9941=true;return;
              }
              for(DocumentSnapshot row:receipts.getDocuments()){
                  if(!seenGiftReceipts9941.add(row.getId()))continue;
                  if(expectedUid982.equals(row.getString("senderUid"))){
                      String name=str(row,"giftName","Gift");
                      toast("✅ Your "+name+" was received on the other Party phone");
                  }
              }
              if(seenGiftReceipts9941.size()>180){
                  seenGiftReceipts9941.clear();
                  for(DocumentSnapshot row:receipts.getDocuments())seenGiftReceipts9941.add(row.getId());
              }
            });
        eventsListener=room.collection("events").orderBy("createdAt",Query.Direction.ASCENDING).limitToLast(80)
          .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE,(snap,e)->{
            if(!activeRoomCallback982(expectedRoom982,expectedUid982,visit982,binding982)||e!=null||snap==null||feedBox==null)return;
            if(snap.getMetadata().isFromCache())return; // server must verify before Gift ID dedupe

            feedBox.removeAllViews();refreshSupporters(snap);arrivals252.clear();
            for(DocumentSnapshot d:snap.getDocuments()){
                if(d.getMetadata().hasPendingWrites())continue;
                if("pick347".equals(d.get("type")))continue;
                if("join".equals(d.getString("type"))&&currentVisitDocument10026(d))arrivals252.add(d);
                String id=d.getId();
                if(!eventSnapshotReady&&!("join".equals(d.getString("type"))&&currentVisitDocument10026(d))){
                    processedEventIds.add(id);
                    // Previous versions permanently skipped initial snapshots, so
                    // a gift sent while the phone was offline could never be received.
                    if("gift".equals(d.getString("type")))
                        displayConfirmedGift9942(room,d,!currentVisitDocument10026(d));
                    continue;
                }
                if(processedEventIds.contains(id))continue;
                processedEventIds.add(id);
                String type=d.getString("type");
                if("sync_test".equals(type)&&user!=null&&!user.getUid().equals(d.getString("actorUid"))){ackSyncTest920(room,d);}
                if("gift".equals(type)){
                    if(!snap.getMetadata().isFromCache())
                        displayConfirmedGift9942(room,d,false);
                }
                else if(blockListReady366&&!hidden366(d)&&"join".equals(type)&&eventEnabled363("entries")&&currentVisitDocument10026(d)&&!expectedUid982.equals(d.getString("actorUid"))){
                    Long level=d.getLong("actorLevel"),vip=chatVerifiedVip199.getOrDefault(d.getString("actorUid"),0).longValue();
                    boolean premium=vip!=null&&vip>=7;
                    showRankEntry229(d.getString("actorUid"),str(d,"actorName","Guest"),level==null?1:level.intValue(),
                        str(d,"actorEffect",premium?"Galaxy Portal":"Welcome Sparkle"),
                        str(d,"actorFrame",premium?"Galaxy Frame":"Minimal Frame"));
                }
                else if(blockListReady366&&!hidden366(d)&&"reaction".equals(type)&&eventEnabled363("reactions")){String text=str(d,"text","");String emoji=text.isEmpty()?"✨":text.substring(text.length()-Math.min(2,text.length()));showReactionEffect(emoji);}
            }
            timeline252();
            eventSnapshotReady=true;
        });
    }
    private void ackSyncTest920(DocumentReference room,DocumentSnapshot ping){
        String testId=ping.getString("testId");if(testId==null||testId.trim().isEmpty()||user==null)return;
        String safeId=testId.replaceAll("[^A-Za-z0-9_-]","");if(safeId.length()>32)safeId=safeId.substring(0,32);
        DocumentReference ack=room.collection("events").document("ack_"+safeId+"_"+user.getUid());
        final String finalId=testId;
        ack.get().addOnSuccessListener(existing->{if(existing.exists())return;Map<String,Object>m=new HashMap<>();m.put("actorUid",user.getUid());m.put("actorName",safeName());m.put("type","sync_ack");m.put("testId",finalId);m.put("text",safeName()+" acknowledged production sync "+finalId);m.put("createdAt",FieldValue.serverTimestamp());ack.set(m).addOnFailureListener(e->KingStability.nonFatal(this,"sync-ack",e));}).addOnFailureListener(e->KingStability.nonFatal(this,"sync-ack-read",e));
    }

    private void registerMember(){joinMemberThenOpen891();}
    // Leaving or switching a Firebase Room must also release its live mic seat.
    // Formerly only the member record was deleted, leaving a ghost occupied seat.
    // The session guard prevents an older phone from removing the newer session.
    private void unregisterMember(){
        stopHeartbeat900();
        if(user==null||db==null||!cloudRoom||roomId==null||roomId.trim().isEmpty())return;
        final String leavingRoom9919=roomId;
        final String leavingUid9919=user.getUid();
        final String leavingSession9919=presenceSession967;
        final String leavingDevice9919=deviceId891();
        unregisterPartySession(leavingRoom9919,leavingUid9919,leavingSession9919,leavingDevice9919);
    }
    private void unregisterPartySession(String leavingRoom9919,String leavingUid9919,
                                        String leavingSession9919,String leavingDevice9919){
        if(db==null)return;
        final DocumentReference room9919=db.collection("live_rooms").document(leavingRoom9919);
        final DocumentReference member9919=room9919.collection("members").document(leavingUid9919);
        final java.util.ArrayList<DocumentReference> refs=new java.util.ArrayList<>();
        for(int seatNo=1;seatNo<=KingPartyLiveSeats9970.MAX_SEAT_ID;seatNo++)
            refs.add(room9919.collection("seats").document(String.valueOf(seatNo)));
        // Read the whole bounded seat roster inside the transaction. A seat move
        // after an earlier query cannot escape cleanup or delete a newer visit.
        releasePartySessionSeats182(member9919,refs,leavingUid9919,leavingSession9919,leavingDevice9919)
            .addOnSuccessListener(n->android.util.Log.i("KINGPlusParty","Room exit; seats released="+n))
            .addOnFailureListener(error->{
                // Some private entrance policies restrict reads after access is
                // revoked. Retain the previous best-effort own-seat fallback.
                room9919.collection("seats").whereEqualTo("uid",leavingUid9919)
                    .limit(16).get(com.google.firebase.firestore.Source.SERVER)
                    .addOnSuccessListener(query->{
                        java.util.ArrayList<DocumentReference> owned=new java.util.ArrayList<>();
                        for(DocumentSnapshot seat:query.getDocuments())owned.add(seat.getReference());
                        releasePartySessionSeats182(member9919,owned,leavingUid9919,leavingSession9919,leavingDevice9919)
                            .addOnFailureListener(e->KingStability.nonFatal(this,"room-exit-own-seat-182",e));
                    }).addOnFailureListener(e->KingStability.nonFatal(this,"room-exit-seat-read-182",e));
            });
    }
    private com.google.android.gms.tasks.Task<Integer> releasePartySessionSeats182(
            DocumentReference member,java.util.List<DocumentReference> refs,String uid,String session,String device){
        return db.runTransaction(tx->{
            DocumentSnapshot joined=tx.get(member);
            if(!joined.exists()||!uid.equals(joined.getString("uid"))
                ||!KingRoomPresence967.canRemove(joined.getString("sessionId"),session,
                    joined.getString("deviceId"),device))return 0;
            java.util.ArrayList<DocumentSnapshot> held=new java.util.ArrayList<>();
            for(DocumentReference ref:refs)held.add(tx.get(ref));
            int released=0;
            for(int i=0;i<refs.size();i++){
                DocumentSnapshot seat=held.get(i);
                if(seat.exists()&&uid.equals(seat.getString("uid"))){tx.delete(refs.get(i));released++;}
            }
            tx.delete(member);return released;
        });
    }

    private void addEvent(String type,String text){if(cloudRoom&&user!=null&&db!=null&&roomId!=null){LevelSystem.Snapshot p720=LevelSystem.read(this);Map<String,Object>d=new HashMap<>();d.put("actorUid",user.getUid());d.put("actorName",safeName());d.put("actorLevel",p720.level);d.put("actorVip",0);d.put("actorFrame",KingCosmetics.frame(this));d.put("actorEffect",getSharedPreferences("MainActivity",MODE_PRIVATE).getBoolean("me_show_entrance_effects",true)?currentEntranceEffect():"Entry disabled");d.put("type",type);d.put("text",text);d.put("createdAt",FieldValue.serverTimestamp());db.collection("live_rooms").document(roomId).collection("events").add(d);}else addFeed(text);}

    private void voiceState10065(String message){if(soloLive231)return;if(voiceStatus10065!=null){voiceStatus10065.setContentDescription(message);voiceStatus10065.setText(voiceConferenceConnected10065?(duoPeer223!=null?"● 2-person Mic":"● Voice connected"):message);voiceStatus10065.setTextColor(voiceConferenceConnected10065?0xffa3ffdd:0xfff1dfce);voiceStatus10065.setBackground(royalNeon9924(0xff123b43,0xff142337,voiceConferenceConnected10065?0xff55dfb6:0xffa99873,12));}}
    private void checkCloudflareVoiceConfig10066(String expectedRoom,String expectedUid,
            int expectedVisit,int expectedBinding,boolean force){
        String sessionKey=expectedRoom+"/"+presenceSession967;
        long now=System.currentTimeMillis();
        if(cloudflareVoiceConfigLoading10066)return;
        long cacheMillis=force?5_000L:30_000L;
        if(!force&&!listenAfterVoiceCheck200&&sessionKey.equals(cloudflareVoiceConfigSession10066)
                &&now-cloudflareVoiceConfigCheckedAt10066<cacheMillis)return;
        cloudflareVoiceConfigSession10066=sessionKey;
        cloudflareVoiceConfigLoading10066=true;
        int request=++cloudflareVoiceConfigGeneration10066;
        if(!inRoomVoiceJoined940)voiceState10065("Checking voice…");
        if((roomPrivate||roomHasPassword)&&!cloudflareVoiceReady10066)
            voiceState10065("Checking private room voice service…");
        Map<String,Object> data=new HashMap<>();data.put("action","config");
        com.google.firebase.functions.FirebaseFunctions.getInstance()
            .getHttpsCallable("partyVoice").call(data)
            .addOnSuccessListener(result->{
                if(request!=cloudflareVoiceConfigGeneration10066||
                    !activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))return;
                cloudflareVoiceConfigLoading10066=false;
                cloudflareVoiceConfigCheckedAt10066=System.currentTimeMillis();
                Object raw=result.getData();
                Map<?,?> response=raw instanceof Map?(Map<?,?>)raw:java.util.Collections.emptyMap();
                cloudflareVoiceConfigVerified10066=response.get("enabled") instanceof Boolean;
                cloudflareVoiceReady10066=Boolean.TRUE.equals(response.get("enabled"));
                // Do not leave different members on different RTC providers after a config change.
                if(cloudflareVoiceReady10066&&inRoomVoiceView940!=null){
                    micOn=false;revokeMicConsent9956();clearVoiceRejoin9957();
                    if(mySeat>0)muteOwnedSeat9920("voice-provider-changed");
                    stopInRoomVoice940(true);
                    roomVoiceOptedIn957=false;soundOn=false;
                }
                Object message=response.get("message");
                cloudflareVoiceConfigMessage10066=message instanceof String
                    ?safe((String)message,"Voice service is not ready"):"Voice service is not ready";
                if(duoPeer223==null&&!cloudflareVoiceReady10066&&cloudflareVoice10066!=null){
                    micOn=false;revokeMicConsent9956();clearVoiceRejoin9957();
                    if(mySeat>0)muteOwnedSeat9920("voice-config-disabled");
                    stopInRoomVoice940(true);
                }
                refreshMicControl();
                if(roomPrivate||roomHasPassword)
                    voiceState10065(cloudflareVoiceReady10066
                        ?"Private room voice ready • tap to connect":cloudflareVoiceConfigMessage10066);
                if(listenAfterVoiceCheck200){
                    listenAfterVoiceCheck200=false;
                    if(canConnectPartyVoice()&&partyVisualForeground995&&!partyMinimized&&memberSeen&&partyShell940!=null){
                        micOn=false;revokeMicConsent9956();roomVoiceOptedIn957=true;soundOn=true;attachInRoomVoice940(partyShell940);
                    }else {soundOn=false;roomVoiceOptedIn957=false;showPartyVoiceUnavailable();}
                }
                if(!inRoomVoiceJoined940)voiceState10065(canConnectPartyVoice()?"Voice ready • tap to listen":"Voice unavailable • retry");
                if(!canConnectPartyVoice()){clearPending219();refreshMicControl();}
                else continueMic219();
                refreshRoomAudio200();
            })
            .addOnFailureListener(error->{
                if(request!=cloudflareVoiceConfigGeneration10066||
                    !activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))return;
                cloudflareVoiceConfigLoading10066=false;
                cloudflareVoiceConfigCheckedAt10066=System.currentTimeMillis();
                if(duoPeer223!=null&&canConnectPartyVoice()){continueMic219();return;}
                cloudflareVoiceReady10066=false;
                cloudflareVoiceConfigVerified10066=false;
                cloudflareVoiceConfigMessage10066="Could not check voice server setup. Tap retry after reconnecting.";
                
                refreshRoomAudio200();refreshMicControl();
                // Keep explicit foreground mic request alive across brief transient failures.
                // Never treat a failed config call as permission to publish microphone audio.
                final boolean retryable=!(error instanceof com.google.firebase.functions.FirebaseFunctionsException)
                    ||((com.google.firebase.functions.FirebaseFunctionsException)error).getCode()==com.google.firebase.functions.FirebaseFunctionsException.Code.UNAVAILABLE
                    ||((com.google.firebase.functions.FirebaseFunctionsException)error).getCode()==com.google.firebase.functions.FirebaseFunctionsException.Code.DEADLINE_EXCEEDED;
                if(retryable&&listenAfterVoiceCheck200&&pendingSeat219<=0&&listenRetries366<2&&partyVisualForeground995&&!partyMinimized){
                    long delay=1000L<<listenRetries366++;
                    voiceState10065("Reconnecting room audio…");
                    partyJoinHandler977.postDelayed(()->{
                        if(request!=cloudflareVoiceConfigGeneration10066||!listenAfterVoiceCheck200||
                           !activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))return;
                        if(!partyVisualForeground995||partyMinimized){listenAfterVoiceCheck200=false;refreshRoomAudio200();return;}
                        checkCloudflareVoiceConfig10066(expectedRoom,expectedUid,expectedVisit,expectedBinding,true);
                    },delay);
                    return;
                }
                if(listenAfterVoiceCheck200){listenAfterVoiceCheck200=false;soundOn=false;roomVoiceOptedIn957=false;showPartyVoiceUnavailable();}
                if(retryable&&pendingSeat219>0&&voiceRetry277<2){
                    final int ticket=pendingTicket219;
                    long delay=++voiceRetry277*1000L;
                    voiceState10065("Retrying room voice…");
                    partyJoinHandler977.postDelayed(()->{
                        if(ticket==pendingTicket219&&pendingSeat219>0&&partyVisualForeground995&&!partyMinimized
                           &&activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))
                            checkCloudflareVoiceConfig10066(expectedRoom,expectedUid,expectedVisit,expectedBinding,true);
                    },delay);
                    return;
                }
                boolean requested=pendingSeat219>0;
                clearPending219();refreshMicControl();
                com.google.firebase.functions.FirebaseFunctionsException.Code failure287=error instanceof com.google.firebase.functions.FirebaseFunctionsException
                    ?((com.google.firebase.functions.FirebaseFunctionsException)error).getCode():null;
                String explanation287=failure287==com.google.firebase.functions.FirebaseFunctionsException.Code.NOT_FOUND
                    ?"Room voice service is not deployed on this Firebase project."
                    :failure287==com.google.firebase.functions.FirebaseFunctionsException.Code.PERMISSION_DENIED
                    ?"Room voice service denied access.": "Room voice service could not be reached. Retry when connected.";
                cloudflareVoiceConfigMessage10066=explanation287;
                voiceState10065("Voice unavailable • tap for options");
                if(requested&&partyVisualForeground995&&!partyMinimized){
                    AlertDialog.Builder options287=new AlertDialog.Builder(this).setTitle("Room voice unavailable")
                        .setMessage(explanation287+" Your microphone remains off.")
                        .setNegativeButton("Close",null)
                        .setNeutralButton("Retry",(d,w)->{if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))toggleMic();});
                    if(publicDuo223())options287.setPositiveButton("2-person Mic",(d,w)->{if(activeRoomCallback982(expectedRoom,expectedUid,expectedVisit,expectedBinding))chooseDirectVoice278();});
                    options287.show();
                }
            });
    }
    private boolean canConnectPartyVoice(){
        if(duoPeer223!=null)return publicDuo223()&&seatUids.containsValue(duoPeer223);
        return roomVoicePolicyVerified&&cloudflareVoiceConfigVerified10066&&(cloudflareVoiceReady10066
            ||(!roomPrivate&&!roomHasPassword
                &&("free".equals(roomEntranceMode9931)||"legacy".equals(roomEntranceMode9931))));
    }

    private void showPartyVoiceUnavailable(){
        String message=!roomVoicePolicyVerified?"Waiting for room settings • tap to retry"
            :cloudflareVoiceConfigLoading10066?"Checking room voice service…"
            :!cloudflareVoiceConfigMessage10066.isEmpty()?cloudflareVoiceConfigMessage10066
            :"Private voice requires the configured voice service";
        voiceState10065(message);
        toast(message);
    }

    private void showVoiceConnection10065(){
        if(duoPeer223!=null){
            String peer=duoPeer223;
            int no=KingPartySeatRoster190.canonical(seatUids,peer);
            String visit=presenceSession967;
            new AlertDialog.Builder(this).setTitle("2-person Mic • "+seatNames.get(no))
                .setMessage(voiceConferenceConnected10065?(micOn?"Your microphone is on":"Your microphone is muted"):"Waiting for your partner")
                .setNegativeButton("Back",null)
                .setNeutralButton(micOn?"Mute":"Unmute",(d,w)->{
                    if(visit.equals(presenceSession967)&&peer.equals(duoPeer223))toggleMic();
                }).setPositiveButton("End call",(d,w)->{
                    if(!visit.equals(presenceSession967)||!peer.equals(duoPeer223))return;
                    suspendPartyMicrophone();refreshRoomAudio200();voiceState10065("Call ended • tap to connect");
                }).show();return;
        }
        if(solo231!=null){endSolo231();return;}
        if(!roomVoicePolicyVerified){retryPolicy219();voiceState10065("Checking room…");return;}
        if(!cloudRoom||!memberSeen||partyShell940==null)return;
        if(!canConnectPartyVoice()&&publicDuo223()){
            new AlertDialog.Builder(this).setTitle("Voice connection unavailable")
                .setMessage("Try the separate 2-person voice call. Both seated members must accept. Direct calls can expose your network IP to each other and may fail on some mobile networks.")
                .setNegativeButton("Close",null)
                .setNeutralButton("Retry room voice",(d,w)->{if(user!=null)checkCloudflareVoiceConfig10066(roomId,user.getUid(),presenceGeneration967,roomListenerGeneration982,true);})
                .setPositiveButton("2-person Mic",(d,w)->chooseDirectVoice278()).show();return;
        }
        if(!canConnectPartyVoice()){
            if(roomVoicePolicyVerified&&user!=null)
                checkCloudflareVoiceConfig10066(roomId,user.getUid(),presenceGeneration967,
                    roomListenerGeneration982,true);
            showPartyVoiceUnavailable();
            return;
        }
        if(cloudflareVoiceReady10066){
            new AlertDialog.Builder(this).setTitle("Room voice")
                .setMessage(voiceConferenceConnected10065?"Room voice connected":"Voice is waiting for a room microphone or server connection.")
                .setPositiveButton(voiceConferenceConnected10065?"Back to room":"Connect",(d,w)->{if(!voiceConferenceConnected10065)restartRoomVoiceSafely();})
                .setNeutralButton("Reconnect",(d,w)->restartRoomVoiceSafely())
                .setNegativeButton("Voice off",(d,w)->{if(soundOn)toggleSound();}).show();return;
        }
        if(voiceConnectionDialog10065!=null)return;
        roomVoiceOptedIn957=true;soundOn=true;
        if(inRoomVoiceView940==null)attachInRoomVoice940(partyShell940);
        final org.jitsi.meet.sdk.JitsiMeetView voice=inRoomVoiceView940;
        if(voice==null){toast("Voice service is unavailable. Try again.");return;}
        if(voice.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)voice.getParent()).removeView(voice);
        voice.setAlpha(1f);voice.setClickable(true);voice.setFocusable(true);
        FrameLayout box=new FrameLayout(this);box.addView(voice,new FrameLayout.LayoutParams(-1,dp(380)));
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Voice connection")
            .setView(box).setPositiveButton("Back to room",null)
            .setNeutralButton("Reconnect",(d,w)->restartRoomVoiceSafely())
            .setNegativeButton("Voice off",(d,w)->{if(soundOn)toggleSound();}).create();
        voiceConnectionDialog10065=dialog;
        dialog.setOnDismissListener(d->{
            if(voiceConnectionDialog10065==dialog)voiceConnectionDialog10065=null;
            if(inRoomVoiceView940!=voice)return;
            if(voice.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)voice.getParent()).removeView(voice);
            voice.setAlpha(.01f);voice.setClickable(false);voice.setFocusable(false);
            if(partyShell940!=null&&cloudRoom&&!isFinishing()&&!isDestroyed())partyShell940.addView(voice,new FrameLayout.LayoutParams(dp(2),dp(2)));
        });dialog.show();
    }
    private void restartRoomVoiceSafely(){
        if(!cloudRoom||!memberSeen||!partyVisualForeground995||partyMinimized||!canConnectPartyVoice())return;
        micOn=false;revokeMicConsent9956();setInlineAudioMuted940(true);
        if(mySeat>0)muteOwnedSeat9920("voice-reconnect");
        stopInRoomVoice940(true);roomVoiceOptedIn957=true;soundOn=true;
        attachInRoomVoice940(partyShell940);
        refreshMicControl();
    }
    private void attachInRoomVoice940(FrameLayout shell){
        if(!cloudRoom||!memberSeen||!roomVoiceOptedIn957||!soundOn||roomId==null||roomId.trim().isEmpty()||user==null||shell==null)return;
        if(!canConnectPartyVoice()){
            roomVoiceOptedIn957=false;
            soundOn=false;
            refreshRoomAudio200();
            showPartyVoiceUnavailable();
            return;
        }
        if(duoPeer223!=null||cloudflareVoiceReady10066){
            if(cloudflareVoice10066!=null)return;
            String peer=duoPeer223;
            stopInRoomVoice940(true);
            duoPeer223=peer;
            final String expectedRoom10066=roomId,expectedUid10066=user.getUid();
            final int expectedVisit10066=presenceGeneration967,meterGeneration=cloudflareMeterGeneration;
            cloudflareVoice10066=new KingCloudflareVoice10066(this,shell,roomId,user.getUid(),presenceSession967,(connected,message)->{
                if(meterGeneration!=cloudflareMeterGeneration||!isActivePresence967(expectedRoom10066,expectedUid10066,expectedVisit10066))return;
                voiceConferenceConnected10065=connected;
                if(!connected){
                    if(duoPeer223!=null){soundOn=false;roomVoiceOptedIn957=false;toast(message);}
                    clearSeatVoiceMeters();micOn=false;revokeMicConsent9956();
                    if(mySeat>0)muteOwnedSeat9920("cloudflare-disconnected");
                    // Drop the dead provider reference so a later explicit tap really reconnects.
                    stopInRoomVoice940(false);
                }
                setVoicePresence900(connected);
                if(connected)setInlineAudioMuted940(!canTransmitMic9956());
                refreshMicControl();voiceState10065(message);
            },(speaker,level)->{
                if(meterGeneration!=cloudflareMeterGeneration||!partyVisualForeground995||!voiceConferenceConnected10065
                    ||!isActivePresence967(expectedRoom10066,expectedUid10066,expectedVisit10066))return;
                KingSeatFrameView meter=seatVoiceMeters.get(speaker);
                if(meter!=null)meter.setVoiceLevel(expectedUid10066.equals(speaker)&&!canTransmitMic9956()?0f:level);
            });
            if(peer!=null)((KingCloudflareVoice10066)cloudflareVoice10066).selectPeer(peer);
            inRoomVoiceJoined940=true;voiceState10065(peer==null?"Cloudflare voice connecting…":"Connecting • tap for call controls");
            cloudflareVoice10066.start();
            setInlineAudioMuted940(!canTransmitMic9956());return;
        }
        try{
            String slug=("KINGPlus-"+roomId).replaceAll("[^A-Za-z0-9_-]","");
            if(inRoomVoiceJoined940&&inRoomVoiceView940!=null&&slug.equals(inRoomVoiceSlug940)){
                try{if(inRoomVoiceView940.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)inRoomVoiceView940.getParent()).removeView(inRoomVoiceView940);}catch(Throwable ignored){}
                FrameLayout.LayoutParams reusedVoiceLp940=new FrameLayout.LayoutParams(dp(2),dp(2));reusedVoiceLp940.gravity=Gravity.TOP|Gravity.LEFT;
                shell.addView(inRoomVoiceView940,reusedVoiceLp940);
                setInlineAudioMuted940(!(micOn&&mySeat>0));
                return;
            }
            stopInRoomVoice940(false);
            KingCrashWatch958.mark(this,"party-jitsi-init");
            org.jitsi.meet.sdk.JitsiMeet.instantiateReactNative(this);
            inRoomVoiceView940=new org.jitsi.meet.sdk.JitsiMeetView(this);
            inRoomVoiceView940.setAlpha(0.01f);
            inRoomVoiceView940.setClickable(false);
            inRoomVoiceView940.setFocusable(false);
            org.jitsi.meet.sdk.JitsiMeetUserInfo info940=new org.jitsi.meet.sdk.JitsiMeetUserInfo();
            info940.setDisplayName(safeName());
            org.jitsi.meet.sdk.JitsiMeetConferenceOptions options940=new org.jitsi.meet.sdk.JitsiMeetConferenceOptions.Builder()
                .setServerURL(new java.net.URL("https://meet.jit.si"))
                .setRoom(slug)
                .setSubject(roomName==null||roomName.trim().isEmpty()?"KING Plus Party":roomName)
                .setAudioMuted(true)
                .setVideoMuted(true)
                .setConfigOverride("startLowBandwidthMode",true)
                .setUserInfo(info940)
                .setFeatureFlag("welcomepage.enabled",false)
                .setFeatureFlag("prejoinpage.enabled",false)
                .setFeatureFlag("toolbox.enabled",false)
                .setFeatureFlag("filmstrip.enabled",false)
                .setFeatureFlag("invite.enabled",false)
                .setFeatureFlag("chat.enabled",false)
                .setFeatureFlag("pip.enabled",false)
                .setFeatureFlag("call-integration.enabled",false)
                .setConfigOverride("disableSelfView",true)
                .setConfigOverride("disableReactions",true)
                .build();
            FrameLayout.LayoutParams voiceLp940=new FrameLayout.LayoutParams(dp(2),dp(2));
            voiceLp940.gravity=Gravity.TOP|Gravity.LEFT;
            shell.addView(inRoomVoiceView940,voiceLp940);
            final String voiceRoom10065=roomId,voiceUid10065=user.getUid();
            final int voiceVisit10065=presenceGeneration967,voiceInstance184=cloudflareMeterGeneration;
            inRoomVoiceSlug940=slug;inRoomVoiceJoined940=true;voiceConferenceConnected10065=false;
            voiceMonitor10065=new KingPartyVoiceMonitor10065(this,"https://meet.jit.si/"+slug,(connected,message)->{
                if(voiceInstance184!=cloudflareMeterGeneration
                    ||!isActivePresence967(voiceRoom10065,voiceUid10065,voiceVisit10065))return;
                voiceConferenceConnected10065=connected;
                if(!connected){micOn=false;revokeMicConsent9956();if(mySeat>0)muteOwnedSeat9920("voice-disconnected");stopInRoomVoice940(false);}
                setVoicePresence900(connected);setInlineAudioMuted940(!canTransmitMic9956());
                refreshMicControl();voiceState10065(message);
            });
            voiceState10065("Voice connecting…");
            inRoomVoiceView940.join(options940);
            setInlineAudioMuted940(!micOn);
        }catch(Throwable voiceError940){
            if(voiceMonitor10065!=null){voiceMonitor10065.close();voiceMonitor10065=null;}
            voiceConferenceConnected10065=false;voiceState10065("Voice unavailable • tap to retry");
            inRoomVoiceJoined940=false;
            try{if(inRoomVoiceView940!=null)inRoomVoiceView940.dispose();}catch(Throwable ignored){}
            inRoomVoiceView940=null;
            android.util.Log.e("KINGPlusParty","Inline room voice failed",voiceError940);
        }
    }
    private void setInlineAudioMuted940(boolean muted){
        if(!inRoomVoiceJoined940)return;
        if(cloudflareVoice10066!=null){
            // An empty SFU has no ICE connection until the first approved speaker publishes.
            if(duoPeer223!=null){
                int seat=KingPartySeatRoster190.canonical(seatUids,duoPeer223);
                ((KingCloudflareVoice10066)cloudflareVoice10066).hear(publicDuo223()&&seat>0&&
                    KingPartySeatRoster190.unique(seatUids,duoPeer223,seat)&&Boolean.TRUE.equals(seatMics.get(seat)));
            }
            cloudflareVoice10066.microphone(!muted&&canConnectPartyVoice()&&canTransmitMic9956(),mySeat);
            return;
        }
        // Server micOn alone is NEVER microphone consent.
        boolean actualMuted9956=muted||!voiceConferenceConnected10065||!canTransmitMic9956();
        try{
            Intent voiceIntent940=org.jitsi.meet.sdk.BroadcastIntentHelper.buildSetAudioMutedIntent(actualMuted9956);
            androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(voiceIntent940);
        }catch(Throwable ignored){}
    }
    private void clearSeatVoiceMeters(){
        for(KingSeatFrameView meter:seatVoiceMeters.values())meter.setVoiceLevel(0f);
    }
    private void stopInRoomVoice940(boolean hangup){
        duoPeer223=null;
        ++cloudflareMeterGeneration;
        clearSeatVoiceMeters();
        if(cloudflareVoice10066!=null){cloudflareVoice10066.close();cloudflareVoice10066=null;}
        if(voiceMonitor10065!=null){voiceMonitor10065.close();voiceMonitor10065=null;}
        voiceConferenceConnected10065=false;setVoicePresence900(false);voiceState10065("Voice off • tap to connect");
        if(voiceConnectionDialog10065!=null){voiceConnectionDialog10065.setOnDismissListener(null);voiceConnectionDialog10065.dismiss();voiceConnectionDialog10065=null;}

        if(hangup&&inRoomVoiceJoined940&&inRoomVoiceView940!=null){
            try{
                Intent hangup940=org.jitsi.meet.sdk.BroadcastIntentHelper.buildHangUpIntent();
                androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(getApplicationContext()).sendBroadcast(hangup940);
            }catch(Throwable ignored){}
        }
        try{if(inRoomVoiceView940!=null)inRoomVoiceView940.dispose();}catch(Throwable ignored){}
        try{if(inRoomVoiceView940!=null&&inRoomVoiceView940.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)inRoomVoiceView940.getParent()).removeView(inRoomVoiceView940);}catch(Throwable ignored){}
        inRoomVoiceView940=null;
        inRoomVoiceJoined940=false;
        inRoomVoiceSlug940="";
    }

    private int firstFreeMicSeat940(){
        return KingPartyMic968.firstRequestSeat(maxSeats,seatUids.keySet(),lockedSeats);
    }
    private void requestMicSeat940(){
        if(!cloudRoom||db==null||user==null||roomId==null||!memberSeen){
            toast("Join a live Party room first");return;
        }
        if(muteAll&&!isModerator()){toast("Host muted room microphones");return;}
        final int seatNo=firstFreeMicSeat940();
        if(seatNo<1){toast("All Mic seats are occupied");return;}
        requestSeat(seatNo);
    }
    // All mic-request entry points share one safety-checked room-bound queue.
    // The legacy menu used blind document.delete() and could silently assign
    // an entirely different seat from the one the member requested.
    private void openMicRequests940(){
        if(!cloudRoom||db==null||user==null||!memberSeen||!canModerateSeatsV530()){
            toast("Join this Party as Host/co-host to review Mic requests");return;
        }
        allSeatRequestsDialog();
    }
    private void showSeatLockMenu940(int seatNo){
        if(!isModerator()||!cloudRoom||db==null||roomId==null||user==null)return;
        final String room10019=roomId,actor10019=user.getUid();
        final int generation10019=presenceGeneration967;
        boolean locked=lockedSeats940.contains(seatNo);
        new AlertDialog.Builder(this).setTitle("Mic seat "+seatNo)
            .setItems(new String[]{locked?"🔓 Unlock seat":"🔒 Lock seat","🎙 Take seat"},(d,w)->{
                if(!isActivePresence967(room10019,actor10019,generation10019)||!isModerator()){
                    toast("Room changed. Reopen Seat Lock menu.");return;
                }
                if(w==0)setSeatLock10019(room10019,actor10019,generation10019,seatNo,!locked);
                else takeModeratorSeat940(seatNo);
            }).setNegativeButton("Cancel",null).show();
    }
    private void setSeatLock940(int seatNo,boolean locked){
        if(!isModerator()||!cloudRoom||db==null||roomId==null||user==null)return;
        setSeatLock10019(roomId,user.getUid(),presenceGeneration967,seatNo,locked);
    }
    private void setSeatLock10019(String room10019,String actor10019,int generation10019,
                                 int seatNo,boolean locked){
        if(!isActivePresence967(room10019,actor10019,generation10019)||!isModerator()
            ||seatNo<1||seatNo>maxSeats){toast("Room or moderation permissions changed");return;}
        final DocumentReference ref10019=db.collection("live_rooms").document(room10019)
            .collection("seat_locks").document(String.valueOf(seatNo));
        db.runTransaction(tx10019->{
            DocumentSnapshot live10019=tx10019.get(ref10019);
            boolean isLocked10019=live10019.exists()&&Boolean.TRUE.equals(live10019.getBoolean("locked"));
            if(isLocked10019==locked)
                throw new IllegalStateException("Seat lock already changed. Reopen the menu.");
            if(locked){
                Map<String,Object> value10019=new HashMap<>();
                value10019.put("locked",true);value10019.put("byUid",actor10019);
                value10019.put("updatedAt",FieldValue.serverTimestamp());
                tx10019.set(ref10019,value10019);
            }else tx10019.delete(ref10019);
            return true;
        }).addOnSuccessListener(done->{
            if(isActivePresence967(room10019,actor10019,generation10019)&&isModerator()){
                addEvent(locked?"seat_lock":"seat_unlock",safeName()+
                    (locked?" locked mic seat ":" unlocked mic seat ")+seatNo);
                toast("Seat "+seatNo+(locked?" locked":" unlocked"));
            }
        }).addOnFailureListener(error->{
            if(partyActivityCurrent10019(room10019,actor10019))
                toast("Seat lock was not changed: "+msg(error));
        });
    }
    private void takeModeratorSeat940(int seatNo){
        if(!canModerateSeatsV530()||db==null||roomId==null||user==null)return;
        cloudSeatAction(seatNo);
    }

    private boolean isOwner(){return cloudRoom?user!=null&&ownerUid!=null&&ownerUid.equals(user.getUid()):displayName.equals(ownerName);}
    private boolean isModerator(){return isOwner() || (cloudRoom && coHost);}
    private String safeName(){if(user!=null){String n=user.getDisplayName();if(n!=null&&!n.trim().isEmpty())return n.trim();String p=user.getPhoneNumber();if(p!=null&&p.length()>=4)return "KING "+p.substring(p.length()-4);}return displayName==null||displayName.trim().isEmpty()?"KING User":displayName;}
    private String shortId(){return shortId(roomId);}
    private String shortId(String id){if(id==null)return "000000";return String.valueOf(Math.abs(id.hashCode()%900000)+100000);}
    private String str(DocumentSnapshot d,String key,String fallback){Object raw=d.get(key);String v=raw instanceof String?(String)raw:null;return v==null||v.trim().isEmpty()?fallback:v;}
    private String msg(Exception e){return e==null||e.getLocalizedMessage()==null?"unknown error":e.getLocalizedMessage();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    static PartyActivity activeMinimizedParty(Activity viewer){
        PartyActivity room=minimizedParty.get();
        if(room==null||room==viewer||viewer.isFinishing()||viewer.isDestroyed()
            ||room.getTaskId()!=viewer.getTaskId()||!room.partyMinimized
            ||room.partyUiDead()||!room.cloudRoom||!room.memberSeen||room.user==null)return null;
        FirebaseUser signed=FirebaseAuth.getInstance().getCurrentUser();
        return signed!=null&&signed.getUid().equals(room.user.getUid())?room:null;
    }
    String minimizedRoomName(){return roomName;}
    String minimizedRoomId(){return roomId;}

    static void restoreMinimizedParty(Activity viewer){
        if(activeMinimizedParty(viewer)==null){KingNav.refreshMinimizedRoom();return;}
        Intent restore=new Intent(viewer,PartyActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
        viewer.startActivity(restore);
    }

    static void confirmLeaveMinimizedParty(Activity viewer){
        PartyActivity room=activeMinimizedParty(viewer);
        if(room==null)return;
        new AlertDialog.Builder(viewer).setTitle("Leave Party?")
            .setMessage("Leave "+room.minimizedRoomName()+" and release your mic seat?")
            .setNegativeButton("Stay",null).setPositiveButton("Leave",(dialog,which)->{
                if(activeMinimizedParty(viewer)!=room)return;
                room.clearRoomForTransition();
                room.finish();
            }).show();
    }

    private void clearMinimizedParty(){
        partyMinimized=false;
        if(minimizedParty.get()==this){minimizedParty.clear();KingNav.refreshMinimizedRoom();}
    }

    private void minimizeParty(){
        if(!cloudRoom||!memberSeen||roomId==null||user==null||partyMinimized)return;
        // Preserve the verified room visit and its seat, with all audio stopped.
        // Voice reconnect remains an explicit action after restoration.
        clearVoiceRejoin9957();
        roomVoiceOptedIn957=false;
        suspendPartyMicrophone();
        stopInRoomVoice940(true);
        releaseMusicPlayer();
        refreshMicControl();
        partyMinimized=true;
        stopSolo231();
        minimizedParty=new java.lang.ref.WeakReference<>(this);
        KingNav.refreshMinimizedRoom();
        Intent home=new Intent(this,KingParityHubActivity.class);
        home.putExtra("route","home");
        startActivity(home);
    }

    private void confirmLeave940(){
        final KingPartyActionVisit187 visit187=captureActionVisit187();
        if(roomId==null){returnToHome();return;}
        new AlertDialog.Builder(this).setTitle("Leave Party?")
            .setMessage("Leave this room and return to Home?")
            .setPositiveButton("Leave",(d,w)->{if(!visit187.matchesIdentity(roomId,user==null?null:user.getUid(),presenceGeneration967,cloudRoom,!partyUiDead()&&!partyMinimized))return;leaveRoom();})
            .setNeutralButton("Minimize",(d,w)->{if(activeActionVisit187(visit187))minimizeParty();})
            .setNegativeButton("Stay",null).show();
    }
    private void leaveRoom(){
        boolean leavingInBackground=partyMinimized||stagedRoomSwitch!=null;
        clearRoomForTransition();
        if(!partyUiDead()&&!leavingInBackground)KingNav.openRoot(this,0);
        finish();
    }
    private void clearRoomForTransition(){
        clearVoiceRejoin9957();roomVoiceOptedIn957=false;
        clearPartyVisuals995(); // Cancel floating emojis and stale gift banners immediately.
        clearRoomReply620();
        if(composerBox!=null)composerBox.setText("");
        if(chatBox!=null)chatBox.removeAllViews();
        if(feedBox!=null)feedBox.removeAllViews();
        partyShell940=null;stopInRoomVoice940(true);resetPartySession();
    }


    private void reducePartyMemory969(int level969){
        if(!KingPartyMemory969.trimVisuals(level969))return;
        photoCache540.evictAll();
        // Visual effects are expendable; Mic/Seat and Firebase membership remain intact.
        clearPartyVisuals995();
        if(KingPartyMemory969.mayPauseIdleVoice(level969,micOn,inRoomVoiceJoined940)){
            // Native Jitsi can retain substantially more memory than Java heap.
            // Do not interrupt actively transmitting microphones.
            roomVoiceOptedIn957=false;
            stopInRoomVoice940(true);
            KingCrashWatch958.mark(this,"party-memory-idle-voice-paused");
        }
    }
    @Override public void onTrimMemory(int level){
        super.onTrimMemory(level);
        reducePartyMemory969(level);
    }
    @Override public void onLowMemory(){
        super.onLowMemory();
        reducePartyMemory969(KingPartyMemory969.RUNNING_CRITICAL);
    }

    @Override protected void onStop(){
        stopPK365();
        if(previewSheet359!=null)previewSheet359.dismiss();
        stopSolo231();
        // Explicitly finishing a Party Activity must free its membership before
        // Android eventually invokes onDestroy (which can be delayed or skipped).
        if(isFinishing()){
            if(giftShopDialog!=null)giftShopDialog.dismiss();
            if(liveEmojiSheet!=null)liveEmojiSheet.dismiss();
            if(channelZoneSheet!=null)channelZoneSheet.dismiss();
            if(memberProfileSheet!=null)memberProfileSheet.dismiss();
            // A finishing Activity must not retain microphone consent or a pending
            // reconnect, even when the room was already cleared by a callback.
            clearVoiceRejoin9957();
            revokeMicConsent9956();
            stopPartyJoinTimeout977();
            ++partyReconnectGeneration979;
            clearPartyReconnect979();
            ++roomJoinGeneration966;++presenceGeneration967;
            stopInRoomVoice940(true);
            if(roomId!=null){clearListeners();unregisterMember();}
            releaseMusicPlayer();
            roomId=null;cloudRoom=false;memberSeen=false;
        }
        stopSavedRooms9990();
        if(foreground255.get()==this)foreground255.clear();
        partyVisualForeground995=false;
        if(!isFinishing())suspendPartyMicrophone();
        pauseVoiceRejoin9957();
        pauseDisplayedGiftReceipts9955();
        KingGiftSound993.stopRoomAudio();
        clearPartyVisuals995();
        // On background, unfinished Gift bursts were not fully seen.
        // Unmark their IDs so onResume SERVER replay can show/ACK them.
        pendingSentGiftEffects.clear();
        for(KingGiftDeliveryQueue9944.Entry<PendingGift9944> item9955:pendingGiftEvents9944.clear())
            shownGiftIds9942.remove(item9955.id);
        for(String id9955:inFlightGiftIds9944)shownGiftIds9942.remove(id9955);
        inFlightGiftIds9944.clear();
        if(inRoomVoiceJoined940&&inRoomVoiceView940!=null)try{
            org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onHostPause(this);
        }catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-pause",e);}
        super.onStop();
    }
    @Override public void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        if(stagedRoomSwitch!=null){
            toast("Finish or cancel the current room switch first.");
            return;
        }
        setIntent(intent);
        if(intent.getBooleanExtra("openCreateRoom",false)&&intent.getStringExtra("directRoomId")==null){
            intent.removeExtra("openCreateRoom");
            final String afterCreation348=safe(intent.getStringExtra("requestedPanel"),"");
            intent.removeExtra("requestedPanel");
            if(roomId==null){requestedPanel940=afterCreation348;createRoomDialog();}
            else new AlertDialog.Builder(this).setTitle("Leave this Party and create a room?")
                .setPositiveButton("Create room",(d,w)->{clearRoomForTransition();requestedPanel940=afterCreation348;createRoomDialog();})
                .setNegativeButton("Stay in Party",null).show();
            return;
        }
        String game=safe(intent.getStringExtra("requestedGame"),"");
        if(!game.isEmpty()&&intent.getStringExtra("directRoomId")==null&&!KingMeRoomHistory9981.validId(KingRoomInvite959.parse(intent.getDataString()))){
            intent.removeExtra("requestedGame");
            if(cloudRoom&&memberSeen){openRoomGames740(game);return;}
        }
        handlePartyIntent9989(intent);
        try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onNewIntent(intent);}
        catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-intent",e);}
    }
    @Override public void requestPermissions(String[] permissions,int requestCode,com.facebook.react.modules.core.PermissionListener listener){try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.requestPermissions(this,permissions,requestCode,listener);}catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-permission-request",e);}}
    @android.annotation.SuppressLint("MissingSuperCall")
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==2310){
            if(grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)
                partyJoinHandler977.post(this::startSolo231);
            else{stopSolo231();toast("Allow microphone access to use Solo mic");}
            return;
        }
        if(requestCode==2190){
            if(!permission219||pendingSeat219<1)return;
            permission219=false;
            if(grantResults.length>0&&grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED)prepareMic219();
            else {clearPending219();if(!inRoomVoiceJoined940)duoPeer223=null;refreshMicControl();toast("Allow microphone access in Settings to speak");}
            return;
        }
        try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onRequestPermissionsResult(requestCode,permissions,grantResults);}catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-permission-result",e);}}
    @android.annotation.SuppressLint("MissingSuperCall")
    @Override public void onBackPressed(){if(stagedRoomSwitch!=null){finish();return;}if(roomId!=null){confirmLeave940();return;}returnToHome();}
    @Override protected void onDestroy(){if(memberProfileSheet!=null)memberProfileSheet.dismiss();clearMinimizedParty();if(partyAuth10065!=null){FirebaseAuth.getInstance().removeAuthStateListener(partyAuth10065);partyAuth10065=null;}clearVoiceRejoin9957();revokeMicConsent9956();stopPartyJoinTimeout977();++partyReconnectGeneration979;clearPartyReconnect979();++roomJoinGeneration966;++presenceGeneration967;roomImageExecutor964.shutdownNow();photoCache540.evictAll();KingNetwork.unwatch(this,partyNetworkCallback940);partyNetworkCallback940=null;stopInRoomVoice940(true);unregisterMember();clearListeners();clearDisplayedGiftReceipts9955();releaseMusicPlayer();try{org.jitsi.meet.sdk.JitsiMeetActivityDelegate.onHostDestroy(this);}catch(Throwable e){KingStability.nonFatal(this,"party-jitsi-destroy",e);}super.onDestroy();}

    private void edit347(){
        new AlertDialog.Builder(this).setTitle("Edit channel").setItems(new String[]{"Room name","Announcement","Room settings"},(d,i)->{
            if(!isOwner())return;
            if(i==0)renameRoomDialog();else if(i==1)editAnnouncement();else roomControlCenter();
        }).show();
    }
    private LinearLayout column347(){
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;
    }
    private FrameLayout face347(String name,String url,int size){
        FrameLayout f=new FrameLayout(this);
        TextView fallback=tv(name.isEmpty()?"?":name.substring(0,name.offsetByCodePoints(0,1)),16,Color.WHITE,true);
        fallback.setGravity(Gravity.CENTER);fallback.setBackground(bg(0xff8154ad,size));
        f.addView(fallback,new FrameLayout.LayoutParams(-1,-1));
        ImageView im=new ImageView(this);im.setScaleType(ImageView.ScaleType.CENTER_CROP);KingCrop247.round(im);
        f.addView(im,new FrameLayout.LayoutParams(-1,-1));
        if(url!=null&&!url.isEmpty())KingProfileImages10068.load(this,im,fallback,url);
        return f;
    }
    private void invite347(){
        if(!cloudRoom||user==null||!memberSeen||db==null){toast("Join a live room first");return;}
        if(roomPrivate&&!isModerator()){toast("Only hosts can invite to a private room");return;}
        final KingPartyActionVisit187 visit=captureActionVisit187();
        final String self=user.getUid();
        if(inviteSheet359!=null)inviteSheet359.dismiss();
        LinearLayout body=column347();body.setBackgroundColor(Color.WHITE);body.setPadding(dp(16),dp(12),dp(16),0);
        body.addView(tv("Invite to join the channel",18,0xff986100,true));
        LinearLayout actions=new LinearLayout(this);
        String[] share={"Link","Friends","WhatsApp","Facebook","LINE"};
        for(int k=0;k<share.length;k++){
            final int choice=k;
            TextView a=pill(share[k],0xfff5f2ff,()->{
                if(!activeActionVisit187(visit))return;
                String link=KingRoomInvite959.link(roomId);
                if(choice==0){((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Room",link));toast("Link copied");return;}
                if(choice==1){inviteFollowing940();return;}
                Intent out=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,roomName+"\n"+link);
                out.setPackage(new String[]{"com.whatsapp","com.facebook.katana","jp.naver.line.android"}[choice-2]);
                try{startActivity(out);}catch(android.content.ActivityNotFoundException e){out.setPackage(null);startActivity(Intent.createChooser(out,"Share room"));}
            });a.setTextColor(0xff533580);a.setTextSize(11);a.setPadding(0,0,0,0);
            actions.addView(a,new LinearLayout.LayoutParams(0,dp(42),1));
        }
        body.addView(actions);
        EditText search=new EditText(this);search.setHint("Search by name or ID");search.setHintTextColor(0xff888888);
        search.setTextColor(0xff252031);search.setSingleLine();body.addView(search);
        ScrollView scroll=new ScrollView(this);LinearLayout rows=column347();scroll.addView(rows);
        body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        AlertDialog sheet=new AlertDialog.Builder(this).setView(body).create();sheet.show();
        android.view.Window window=sheet.getWindow();
        if(window!=null){window.setGravity(Gravity.BOTTOM);window.setLayout(-1,(int)(getResources().getDisplayMetrics().heightPixels*.64));window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);}
        List<DocumentSnapshot> profiles=new ArrayList<>();
        final DocumentSnapshot[] after={null};final boolean[] more={true},busy={false};
        final Runnable[] next={null};
        Runnable draw=()->{
            if(!sheet.isShowing()||!activeActionVisit187(visit))return;
            rows.removeAllViews();String term=search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
            for(DocumentSnapshot p:profiles){
                String id=p.getId(),name=str(p,"displayName","Member");
                if(self.equals(id)||!KingPublicMeVisibility9984.discoverable(p)||Boolean.FALSE.equals(p.get("allowRoomInvites")))continue;
                if(!(name+" "+id+" "+str(p,"userId","")).toLowerCase(java.util.Locale.ROOT).contains(term))continue;
                LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
                FrameLayout face=face347(name,str(p,"photoUrl",""),48);
                line.addView(face,new LinearLayout.LayoutParams(dp(48),dp(48)));
                TextView dot=tv("",13,0xff37c650,true);dot.setPadding(0,0,0,0);dot.setGravity(Gravity.CENTER);
                face.addView(dot,new FrameLayout.LayoutParams(dp(15),dp(15),Gravity.BOTTOM|Gravity.END));
                TextView label=tv(name,14,0xff2a2337,true);label.setMaxLines(2);label.setPadding(dp(10),0,dp(4),0);
                line.addView(label,new LinearLayout.LayoutParams(0,-2,1));
                final String key=inviteKey359(id);
                TextView invite=pill("Notify",0xfffff4d7,()->{if(activeActionVisit187(visit))sendRoomInvite940(id,name);});
                invite.setTextColor(0xff633f0b);invite.setTextSize(13);invite.setPadding(0,0,0,0);
                line.addView(invite,new LinearLayout.LayoutParams(dp(86),dp(40)));
                java.util.function.Consumer<Boolean> status=online->{
                    boolean busyNow=sending347.contains(key),sent=sent359.containsKey(key);
                    dot.setText(online?"●":"");
                    invite.setEnabled(!sent&&!busyNow);
                    invite.setText(inviteLabel359(sent,busyNow,online));
                    invite.setBackground(bg(sent?0xffe1f5ed:busyNow?0xffeeeaf4:online?0xffffc328:0xfffff4d7,20));
                };
                status.accept(false);
                KingLive247.watch(dot,"public_profiles/"+id,d->{
                    Object marker=new Object();invite.setTag(marker);
                    if(d==null){status.accept(false);return;}
                    boolean visible=KingPublicMeVisibility9984.discoverable(d)&&!Boolean.FALSE.equals(d.get("allowRoomInvites"));
                    if(!visible){line.setVisibility(View.GONE);return;}
                    line.setVisibility(View.VISIBLE);
                    long age=KingPublicMeVisibility9984.showOnlineStatus(d)&&d.get("onlineAt344") instanceof com.google.firebase.Timestamp?
                        System.currentTimeMillis()-d.getTimestamp("onlineAt344").toDate().getTime():105000L;
                    boolean online=age>=-30000&&age<105000;
                    status.accept(online);
                    if(online)dot.postDelayed(()->{if(invite.getTag()==marker)status.accept(false);},105000-age);
                });
                rows.addView(line,new LinearLayout.LayoutParams(-1,dp(70)));
            }
            if(rows.getChildCount()==0&&!busy[0])rows.addView(tv("No matching members on this page",14,0xff605a6b,false));
            if(more[0]){TextView load=pill(busy[0]?"Loading…":"Show more",0xff5d408a,()->next[0].run());rows.addView(load);}
        };
        next[0]=()->{
            if(busy[0]||!more[0]||!activeActionVisit187(visit))return;
            busy[0]=true;draw.run();
            Query q=db.collection("public_profiles").orderBy(com.google.firebase.firestore.FieldPath.documentId()).limit(40);
            if(after[0]!=null)q=q.startAfter(after[0]);
            q.get().addOnCompleteListener(result->{
                if(!sheet.isShowing()||!activeActionVisit187(visit))return;
                busy[0]=false;
                if(result.isSuccessful()){
                    List<DocumentSnapshot> page=result.getResult().getDocuments();
                    more[0]=page.size()==40;
                    if(!page.isEmpty())after[0]=page.get(page.size()-1);
                    profiles.addAll(page);
                }else toast("Could not load members");
                draw.run();
            });
        };
        search.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int i,int j,int k){}
            public void onTextChanged(CharSequence s,int i,int j,int k){draw.run();}
            public void afterTextChanged(android.text.Editable s){}
        });
        Runnable refresh359=()->{if(sheet.isShowing()&&activeActionVisit187(visit))draw.run();};
        inviteSheet359=sheet;inviteRefresh359=refresh359;
        sheet.setOnDismissListener(d->{if(inviteRefresh359==refresh359){inviteRefresh359=null;inviteSheet359=null;}});
        next[0].run();
    }
    private final Set<String> sending347=new HashSet<>();
    private final Map<String,Long> sent359=new HashMap<>();
    private AlertDialog inviteSheet359;
    private Runnable inviteRefresh359;
    private String inviteKey359(String target){return presenceGeneration967+"/"+roomId+"/"+user.getUid()+"/"+target;}
    private void redrawInvite359(){if(inviteRefresh359!=null)inviteRefresh359.run();}
    private void finishInvite359(String key,boolean delivered){
        sending347.remove(key);
        if(delivered){
            sent359.put(key,android.os.SystemClock.elapsedRealtime());
            partyJoinHandler977.postDelayed(()->{sent359.remove(key);redrawInvite359();},60000);
        }
        redrawInvite359();
    }
    static String inviteLabel359(boolean sent,boolean sending,boolean online){
        return sent?"Sent":sending?"Sending…":online?"Invite":"Notify";
    }
    private void sendCard347(String peer,String name,String room,String title,KingPartyActionVisit187 visit,String key){
        String self=user.getUid(),who=safeName();
        if(self.equals(peer)||!KingDocumentId10036.valid(peer)){finishInvite359(key,false);return;}
        String tid=self.compareTo(peer)<0?self+"_"+peer:peer+"_"+self;
        DocumentReference ref=db.collection("direct_threads").document(tid);
        String id=java.util.UUID.randomUUID().toString().replace("-","");
        Map<String,Object> msg=new HashMap<>(),base=new HashMap<>(),names=new HashMap<>();
        names.put(self,who);names.put(peer,name);base.put("memberNames",names);
        base.put("members",java.util.Arrays.asList(self,peer));
        msg.put("senderUid",self);msg.put("senderName",who);msg.put("recipientUid",peer);
        msg.put("text","🎙 "+title);msg.put("type","room_invite");msg.put("roomId",room);
        msg.put("createdAt",FieldValue.serverTimestamp());msg.put("clientId",id);
        Map<String,Object> summary=new HashMap<>(base);
        summary.put("lastMessage","Party invitation · "+title);summary.put("lastSenderUid",self);summary.put("updatedAt",FieldValue.serverTimestamp());
        ref.set(base,SetOptions.merge()).addOnCompleteListener(created->{
            if(!activeActionVisit187(visit)||!created.isSuccessful()){finishInvite359(key,false);if(activeActionVisit187(visit))toast("Could not open conversation");return;}
            db.batch().set(ref.collection("messages").document("m_"+id),msg).set(ref,summary,SetOptions.merge()).commit().addOnCompleteListener(done->{
                finishInvite359(key,done.isSuccessful());if(!activeActionVisit187(visit))return;
                if(!done.isSuccessful()){toast("Invitation not sent. Check chat permissions.");return;}
                toast("Invitation sent to "+name);
            });
        });
    }
    private ListenerRegistration template347;
    private String round347="";
    private final Map<String,String> picks347=new HashMap<>();
    private final Set<String> seen347=new HashSet<>();
    private ListenerRegistration pickWatch347;
    private TextView queue347;
    private ListenerRegistration nullSafe347(ListenerRegistration r){if(r!=null)r.remove();return null;}
    private boolean pickMode347(){return "Pick Me!".equals(activeRoomTemplate)&&!round347.isEmpty();}
    private void pickBar347(){
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER);bar.setBackground(bg(0x80231948,20));
        if(isModerator()){
            queue347=pill("Queue "+pendingSeatRequests,0x30ffffff,this::allSeatRequestsDialog);
            bar.addView(queue347,new LinearLayout.LayoutParams(0,dp(40),1));
        }
        TextView pick=pill("♡  PICK ME!",0xffb82a71,this::pick347);
        pick.setTextSize(14);bar.addView(pick,new LinearLayout.LayoutParams(0,dp(42),1.5f));
        if(isModerator())bar.addView(pill("End",0x33ffffff,()->startRoomTemplate("Chat room")),new LinearLayout.LayoutParams(0,dp(40),.75f));
        seatsBox.addView(bar,new LinearLayout.LayoutParams(-1,dp(46)));
    }
    private int seat347(String uid){
        if(uid==null)return -1;
        for(Map.Entry<Integer,String> s:seatUids.entrySet())if(uid.equals(s.getValue()))return s.getKey();
        return -1;
    }
    private boolean opposite347(DocumentSnapshot a,DocumentSnapshot b){
        return ("Male".equalsIgnoreCase(str(a,"gender",""))&&"Female".equalsIgnoreCase(str(b,"gender","")))
            ||("Female".equalsIgnoreCase(str(a,"gender",""))&&"Male".equalsIgnoreCase(str(b,"gender","")));
    }
    private void pick347(){
        if(!pickMode347()||user==null||!memberSeen)return;
        String self=user.getUid(),round=round347;
        if(seat347(self)<1){toast("Take a seat to join Pick Me");return;}
        String chosen=picks347.get(self);
        if(chosen!=null){
            if(self.equals(picks347.get(chosen)))match347(self,chosen);
            else toast("Waiting for a mutual pick");return;
        }
        KingPartyActionVisit187 visit=captureActionVisit187();
        List<com.google.android.gms.tasks.Task<DocumentSnapshot>> tasks=new ArrayList<>();
        com.google.firebase.firestore.CollectionReference profiles=db.collection("public_profiles");
        tasks.add(profiles.document(self).get());
        for(String id:new HashSet<>(seatUids.values()))if(KingDocumentId10036.valid(id)&&!self.equals(id))tasks.add(profiles.document(id).get());
        com.google.android.gms.tasks.Tasks.whenAllComplete(tasks).addOnCompleteListener(done->{
            if(!activeActionVisit187(visit)||!round.equals(round347))return;
            if(!tasks.get(0).isSuccessful()){toast("Profile unavailable");return;}
            DocumentSnapshot me=tasks.get(0).getResult();
            String gender=str(me,"gender","");
            if(!"Male".equalsIgnoreCase(gender)&&!"Female".equalsIgnoreCase(gender)){toast("Set your gender in Edit Profile to play");return;}
            LinearLayout box=column347();box.setPadding(dp(16),dp(18),dp(16),dp(14));box.setBackgroundColor(0xff24193b);
            box.addView(tv("♡  Pick Me  ·  "+("Male".equalsIgnoreCase(gender)?"Female":"Male"),19,0xffffbfdf,true));
            box.addView(tv("One pick per round. A match does not create a CP.",13,Color.WHITE,false));
            ScrollView scroll=new ScrollView(this);scroll.addView(box);
            AlertDialog dialog=new AlertDialog.Builder(this).setView(scroll).setNegativeButton("Close",null).create();
            for(int i=1;i<tasks.size();i++){
                if(!tasks.get(i).isSuccessful())continue;
                DocumentSnapshot other=tasks.get(i).getResult();
                String peer=other.getId(),name=str(other,"displayName","Member");
                if(!opposite347(me,other)||seat347(peer)<1)continue;
                LinearLayout line=new LinearLayout(this);line.setGravity(Gravity.CENTER_VERTICAL);
                line.addView(face347(name,str(other,"photoUrl",""),44),new LinearLayout.LayoutParams(dp(44),dp(44)));
                TextView title=tv("  "+name,15,Color.WHITE,true);title.setSingleLine(true);
                line.addView(title,new LinearLayout.LayoutParams(0,-2,1));
                line.addView(pill("Pick ♡",0xffbe326f,()->{
                    if(!activeActionVisit187(visit)||!round.equals(round347))return;
                    dialog.dismiss();
                    TextView spinner=tv("♡",58,0xffed3977,true);spinner.setGravity(Gravity.CENTER);
                    AlertDialog spinning=new AlertDialog.Builder(this).setTitle("Picking "+name).setView(spinner).setCancelable(false).show();
                    spinner.animate().rotation(720f).setDuration(1150).withEndAction(()->{
                        if(isDestroyed()||isFinishing())return;
                        spinning.dismiss();
                        if(activeActionVisit187(visit)&&round.equals(round347))commitPick347(self,peer,round,visit);
                    }).start();
                }),new LinearLayout.LayoutParams(dp(86),dp(40)));
                box.addView(line,new LinearLayout.LayoutParams(-1,dp(60)));
            }
            if(box.getChildCount()==2)box.addView(tv("Waiting for eligible players to take a seat",14,Color.WHITE,false));
            dialog.show();
        });
    }
    private void commitPick347(String self,String peer,String round,KingPartyActionVisit187 visit){
        int mine=seat347(self),other=seat347(peer);
        if(mine<1||other<1||self.equals(peer)){toast("Seat changed. Pick again.");return;}
        DocumentReference room=db.collection("live_rooms").document(roomId);
        DocumentReference event=room.collection("events").document("pick347_"+round+"_"+self);
        db.runTransaction(tx->{
            DocumentSnapshot template=tx.get(room.collection("room_templates").document("current"));
            if(!round.equals(template.get("round347"))||!"Pick Me!".equals(template.get("name"))
                ||!self.equals(tx.get(room.collection("seats").document(""+mine)).get("uid"))
                ||!peer.equals(tx.get(room.collection("seats").document(""+other)).get("uid"))
                ||!opposite347(tx.get(db.collection("public_profiles").document(self)),tx.get(db.collection("public_profiles").document(peer)))
                ||tx.get(event).exists())throw new IllegalStateException("Round or seats changed");
            Map<String,Object> data=new HashMap<>();
            data.put("actorUid",self);data.put("targetUid",peer);data.put("type","pick347");data.put("text","♡ Pick Me");
            data.put("round347",round);data.put("createdAt",FieldValue.serverTimestamp());tx.set(event,data);return true;
        }).addOnCompleteListener(t->{
            if(!activeActionVisit187(visit)||!round.equals(round347))return;
            if(!t.isSuccessful()){toast("Pick unavailable. Check the round and seats.");return;}
            if(!self.equals(picks347.get(peer)))toast("Pick saved · Waiting for a mutual pick");
        });
    }
    private void readPicks347(com.google.firebase.firestore.QuerySnapshot events){
        if(user==null||!pickMode347())return;
        for(DocumentSnapshot d:events){
            if(d.getMetadata().hasPendingWrites()||!"pick347".equals(d.get("type"))||!round347.equals(d.get("round347")))continue;
            String actor=str(d,"actorUid",""),peer=str(d,"targetUid","");
            if(!actor.equals(peer)&&KingDocumentId10036.valid(peer)&&d.getId().equals("pick347_"+round347+"_"+actor))picks347.put(actor,peer);
        }
        String self=user.getUid(),peer=picks347.get(self);
        if(peer!=null&&self.equals(picks347.get(peer))&&seat347(self)>0&&seat347(peer)>0&&seen347.add(peer))match347(self,peer);
    }
    private void match347(String self,String peer){
        if(!pickMode347()||seat347(self)<1||seat347(peer)<1||isFinishing()||isDestroyed())return;
        KingPartyActionVisit187 visit=captureActionVisit187();String round=round347;
        LinearLayout box=column347();box.setGravity(Gravity.CENTER);box.setPadding(dp(14),dp(20),dp(14),dp(22));
        box.setBackground(royalNeon9924(0xff782562,0xff281538,0xffffa1d4,24));
        box.addView(tv("Mutual pick",22,0xffffe4b2,true));
        LinearLayout pair=new LinearLayout(this);pair.setGravity(Gravity.CENTER);
        String name=seatNames.get(seat347(peer));
        for(String id:new String[]{self,peer}){
            if(id.equals(peer)){
                TextView heart=tv("♥",38,0xffff6a9f,true);pair.addView(heart);
                heart.setRotation(-360);heart.animate().rotation(0).setDuration(950).start();
            }
            String label=seatNames.get(seat347(id));if(label==null)label="Member";
            LinearLayout person=column347();person.setGravity(Gravity.CENTER);
            person.addView(face347(label,memberPhotos540.get(id),70),new LinearLayout.LayoutParams(dp(70),dp(70)));
            person.addView(tv(label,14,Color.WHITE,true));pair.addView(person,new LinearLayout.LayoutParams(0,-2,1));
        }
        box.addView(pair,new LinearLayout.LayoutParams(-1,dp(115)));
        box.addView(tv("Friendship is free. Couple costs 5,000 diamonds only after acceptance.",14,Color.WHITE,false));
        new AlertDialog.Builder(this).setView(box).setNegativeButton("Close",null).setPositiveButton("Invite to CP",(d,i)->{
            if(activeActionVisit187(visit)&&round.equals(round347)&&seat347(peer)>0&&seat347(self)>0)new KingCP236(this,roomId).invite(peer,name==null?"Member":name);
        }).show();
    }

}
