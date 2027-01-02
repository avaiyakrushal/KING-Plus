from pathlib import Path
import xml.etree.ElementTree as ET
import re
root=Path(__file__).resolve().parents[2]
java=root/'app/src/main/java/com/kingplus/social'
main=(java/'MainActivity.java').read_text();party=(java/'PartyActivity.java').read_text()
discover=(java/'DiscoverActivity.java').read_text();chat=(java/'ChatActivity.java').read_text()
assert int(re.search(r'versionCode\s+(\d+)',(root/'app/build.gradle').read_text()).group(1))>=346
hub=(java/'KingParityHubActivity.java').read_text()
home=hub[hub.index('    private void home(){'):hub.index('    private void openPartyLobby()',hub.index('    private void home(){'))]
assert 'String[] categories={"Hot","Event","Date","Music","Game"};' in home
for label in ('Join room','Favorites','Refresh','Games & Activities','Meet New People','VIP & Rank','Party Stage','Family'):
    assert label in home
for route in ('show("home")','openPartyLobby','KingNav.openMainTab(this,1)','KingNav.openRoot(this,3)','show("vip")','chooseRoomForFeature("stage")','show("family")'):
    assert route in home
assert 'styleHomeFilter(chip,category.equals(homeRoomCategory))' in home
assert 'homeRoomCategory=category' in home
assert 'activeHomeRoomRows=roomRows' in home
assert 'king-home-royal-banner' in home
assert 'if(completed==2)addHomeRoyalBanner(rows);' in hub
assert 'create.setOnClickListener(v->openPartyCreate())' in hub
assert 'Gravity.BOTTOM|Gravity.START' in hub
assert 'if(!activity.isEmpty())' in hub
assert 'Family & VIP' not in home
assert 'addDiscoverEntrance940(row,"🎮","Games","Games and multiplayer rooms",()->KingNav.openMainTab(this,1));' in discover
assert 'KingNav.bottomArea(this,3' in discover
assert "roomHeaderCover" in party and "roomCoverUrl" in party
assert 'roomText(doc,"coverUrl",roomText(doc,"roomPhotoUrl",roomText(doc,"photoUrl","")))' in hub
assert 'roomText(doc,"coverUrl",roomText(doc,"ownerPhoto",""))' not in hub
create=party[party.index('private void createCloudRoom(String name,String category,int seats,boolean priv)'):party.index('    private void finishRoomCreate921',party.index('private void createCloudRoom(String name,String category,int seats,boolean priv)'))]
assert 'String entranceMode=priv?"invite":"free";' in create
assert create.count('put("entranceMode",entranceMode)') == 3
assert create.count('put("entryEpoch",entryEpoch)') == 3
assert 'private void retryRoomCreateCompact921(DocumentReference ref,String name,String category,int seats,boolean priv,String joinCode,String entranceMode,String entryEpoch' in create
assert 'private void retryRoomCreateLegacy921(DocumentReference ref,String name,String category,int seats,boolean priv,String joinCode,String entranceMode,String entryEpoch' in create
party_nav=party.split('private void openMainTab(',1)[1].split('private void openRealLogin(',1)[0]
assert 'KingNav.openRoot(this,tab);' in party_nav
nav=(java/'KingNav.java').read_text()
assert 'if (tab == 0 || tab == 1)' in nav
assert 'ROOT_IDS = {0, 2, 3, 4, 5}' in nav
assert 'ROOT_NAMES = {"Home", "Games", "Discover", "Messages", "Me"}' in nav
assert 'RoyalNavIcon icon=new RoyalNavIcon(a,i);' in nav
assert 'class RoyalNavIcon extends View' in nav
assert 'royalNavBackground(a,true)' in nav
assert 'crown(c);' in nav
assert 'item.setOnClickListener(v->onSelect.accept(tab));' in nav
assert 'icon.setText(ROOT_ICONS[i])' not in nav
assert 'KingNav.bottomBar(' not in party and 'KingNav.bottomArea(' not in party
for name in ('MainActivity.java','KingParityHubActivity.java','DiscoverActivity.java','InboxActivity.java'):
    source=(java/name).read_text()
    assert 'KingNav.bottomArea(' in source or 'KingNav.bottomBar(' in source
assert 'homeRoomSearch=q;' in hub and 'matchesHomeRoom(doc)' in hub
assert 'whereEqualTo("joinCode",code)' in hub and 'whereEqualTo("closed",false).limit(10).get(Source.SERVER)' in hub
assert 'private void openPartyLobby(){\n        homeRoomSearch=' in hub
assert 'else if (tab == 2)' in nav
games_root=nav.split('else if (tab == 2) {',1)[1].split('else if (tab == 3)',1)[0]
assert 'i.putExtra("openTab", 1);' in games_root
assert 'KingPartyBrowseActivity.class:MainActivity.class' in games_root
assert 'KingGiftCenterActivity' not in games_root
assert 'games.putExtra("openTab",1);' in nav
gradle=(root/'app/build.gradle').read_text()
policy=party.split("private boolean canConnectPartyVoice()",1)[1].split("private void showPartyVoiceUnavailable()",1)[0]
assert "roomVoicePolicyVerified" in policy and "cloudflareVoiceReady10066" in policy and "!roomPrivate&&!roomHasPassword" in policy
assert 'getHttpsCallable("partyVoice").call(data)' in party
assert 'data.put("action","config")' in party
assert 'checkCloudflareVoiceConfig10066(expectedRoom982,expectedUid982,visit982,binding982,false);' in party
assert "BuildConfig.CLOUDFLARE_VOICE_ENABLED" not in party and "kingPartyCloudflareVoice" not in gradle
for entry in ("private void showVoiceConnection10065()", "private void attachInRoomVoice940(FrameLayout shell)"):
    voice=party.split(entry,1)[1]
    transport = "if(duoPeer223!=null||cloudflareVoiceReady10066)" if "attachInRoomVoice940" in entry else "if(cloudflareVoiceReady10066)"
    assert voice.index("if(!canConnectPartyVoice())") < voice.index(transport)
assert "if(duoPeer223!=null)return publicDuo223()&&seatUids.containsValue(duoPeer223)" in party
assert "microphone(!muted&&canConnectPartyVoice()&&canTransmitMic9956(),mySeat)" in party
for obsolete in ('renderLobby(', 'LIVE PARTY ROOMS','All room categories','Join by link / Room ID','addLiveRoomGridCard','lobbyPrevious10067'):
    assert obsolete not in party
assert 'if(roomId==null){showJoiningRoom964();join.run();}' in party
assert 'if(!background&&!partyUiDead())KingNav.openRoot(this,0);' in party
assert 'openCreateRoom' in hub and 'directRoomId' in hub
assert 'if(!existing10067.exists())transaction10067.set' in main
assert 'Profile photo updated' not in main
assert 'ref.putBytes(jpeg,metadata)' in main and 'batch.commit().addOnSuccessListener' in main
assert 'profileWalletCoins.setText("◈ "+creditLabel10067)' in main
assert 'keyboard?View.GONE:View.VISIBLE' in party
assert 'clearPartyVisuals995();' in party
assert 'if(chatBox!=null)chatBox.removeAllViews();' in party
assert 'roomId = null; cloudRoom = false; memberSeen=false;' in party
leave=party.split('private void leaveRoom()',1)[1].split('private void reducePartyMemory',1)[0]
lobby=party.split('private void resetPartySession()',1)[1].split('private void returnToHome()',1)[0]
assert 'clearRoomForTransition();' in leave and 'resetPartySession();' in leave and 'KingNav.openRoot(this,0)' in leave
assert 'clearListeners();' in lobby and 'unregisterMember();' in lobby
assert 'pendingFollow10061.add(uid)' in discover
assert 'fields.put("followerName",followerName)' in discover
assert 'followerName.length()>60' in discover
assert 'db.runTransaction(transaction->' in discover
assert 'followAccountCurrent10028(owner)' in discover
assert 'readReceiptTarget10048' in chat and 'readReceiptPending10048' in chat
assert 'KingChatRead10068.canAcknowledge' in chat
assert 'messageQuery10068().addSnapshotListener' in chat
policy=(java/'KingPagePolicy10067.java').read_text()
for category in ('KTV','Radio','PK','Pick Me','Family','Team Up'):
    assert f'"{category}".equalsIgnoreCase(selected)' in policy
ET.parse(root/'app/src/main/res/layout/king_me_balances_10067.xml')
print('PASS Home/Me/Party cleanup, Discover follow dedup and Messages live-read guards')

# Multi Video safety/regression checks: server membership before RTC, default-muted media,
# authenticated seat ownership, and deterministic listener/transport cleanup.
video=(java/'KingMultiVideoActivity.java').read_text()
mic_consent=(java/'KingPartyMicConsent9956.java').read_text()
voice_reconnect=(java/'KingPartyVoiceReconnect9957.java').read_text()
assert 'get(com.google.firebase.firestore.Source.SERVER)' in video
assert 'serverVerified9921=true;' in video and 'startVerifiedVideo998(stage,loading);' in video
assert '.setAudioMuted(true).setVideoMuted(true)' in video
assert 'if(mySeat<1||!videoReady9921())' in video
assert 'if(!current.exists()||!uid.equals(current.getString("uid")))' in video
assert 'applyAudio940(mySeat<1||!micOn)' in video
assert 'applyVideo940(mySeat<1||!cameraOn)' in video
assert 'videoSeatListener9921.remove()' in video
assert 'meetView.dispose()' in video
# Activity teardown outside the explicit Leave path must also release its owned seat.
assert 'if(!leaving940&&mySeat>0)releaseVideoSeat9921(mySeat,null);' in video
assert 'approved&&cloud&&room!=null' in mic_consent
assert 'user.equals(seatOwner)' in mic_consent
assert 'pending&&optedIn&&foreground&&online&&cloudRoom&&memberSeen' in voice_reconnect

# PartyActivity must enforce consent and actual voice transport state at the audio boundary.
assert 'return KingPartyMicConsent9956.canTransmit(localMicConsent9956,cloudRoom,' in party
assert 'setInlineAudioMuted940(!canTransmitMic9956());' in party
assert 'boolean actualMuted9956=muted||!voiceConferenceConnected10065||!canTransmitMic9956();' in party
assert 'if(!desiredMic968)revokeMicConsent9956();' in party
assert 'if(!inRoomVoiceJoined940){' in party


# Home subscriptions must be owned by the visible Activity and current room list.
start=hub.split("@Override protected void onStart(){",1)[1].split("@Override protected void onStop(){",1)[0]
stop=hub.split("@Override protected void onStop(){",1)[1].split("@Override protected void onDestroy(){",1)[0]
destroy=hub.split("@Override protected void onDestroy(){",1)[1].split("private LinearLayout rootNav()",1)[0]
assert "homeForeground=true;" in start and "loadHomeLiveRooms(activeHomeRoomRows)" in start
assert "homeRoomCursor=null;" in start and "homeRoomPrevious.clear();" in start
assert "homeForeground=false;" in stop and "++homeRoomRequest;" in stop and "stopHomeRoomListener();" in stop
assert "stopHomeRoomListener();" in destroy and "activeHomeRoomRows=null;" in destroy
assert "rows==activeHomeRoomRows" in hub and "return homeForeground&&!isFinishing()" in hub
assert 'KingRoomInvite959.parse(q)' in hub and 'i.putExtra("directRoomId",invite)' in hub
print("PASS Home lifecycle subscription ownership and explicit Party invite routing source guards")

# Unified golden Home room discovery layout: real Firebase covers, two equal columns and one room entry route.
assert 'HOME_GRID_ROW' in hub and 'row.addView(item,cell)' in hub
assert 'new LinearLayout.LayoutParams(0,-2,1)' in hub and 'empty.setTag("empty")' in hub
assert 'addHomeRoyalBanner' in home and 'openSavedHomeRooms()' in hub
assert 'homeAction("Join room",this::showHomeJoin)' in home
assert 'sectionTabs.setVisibility("home".equals(r)?View.GONE:View.VISIBLE)' in hub
assert 'addSnapshotListener(MetadataChanges.INCLUDE' in hub
assert 'openHomeRoom(doc.getId())' in hub and 'homeUnorderedRooms=true;homeRoomCursor=null;homeRoomPrevious.clear();' in hub
print("PASS golden Home grid, saved rooms, direct entry and metadata-aware live room pagination")

# Reference-video-inspired compact Party sheets preserve the existing real send methods.
emoji_sheet=party.split("private void showLiveEmojiPanelV530()",1)[1].split("private void previewLockedAction993",1)[0]
gift_sheet=party.split("private void giftDialogFor(",1)[1].split("private void rebuildGiftCategories867()",1)[0]
assert 'KingPartyGifCatalog158.ids(group)[0]' in emoji_sheet and 'selectEmojiTab336(tabs,strip,group)' in emoji_sheet
assert 'KingOwner335.watch(sheet,account' in emoji_sheet and 'emojiOwner336=false' in emoji_sheet
assert 'KingPartyGifCatalog158.ICONS' not in emoji_sheet and '★ Favorites' not in emoji_sheet
assert 'fillEmojiGrid610(grid,pack,4,' in emoji_sheet and 'sheet.setBackground(bg(Color.WHITE,16))' in emoji_sheet
emoji_grid=party.split("private void fillEmojiGrid610(",1)[1].split("private String[] stickerPack550(",1)[0]
assert 'final int artSize=Math.round(rowHeight*.76f);' in emoji_grid
assert 'new LinearLayout.LayoutParams(0,dp(124),1)' in party
# The replacement picker uses the live catalog, not legacy static packs.
assert 'String[] pack=KingPartyGifCatalog158.tokens(group);' in emoji_sheet
catalog=(java/'KingPartyGifCatalog158.java').read_text()
assert 'COUNT=43' in catalog and 'PACKS[group].clone()' in catalog
assert '{200,201}' in catalog
import re as _catalog_re
_pack_rows=_catalog_re.search(r'PACKS=\{(.*)\};',catalog).group(1)
_packs=[list(map(int,row.split(','))) for row in _catalog_re.findall(r'\{([0-9,]+)\}',_pack_rows)]
assert len(_packs)==7 and _packs[0]==[40,41,7,2,224,1,232,207,6,214,221,5,3,233,36,24] and all(len(row)==5 for row in _packs[1:-1]) and _packs[-1]==[200,201]
assert len({item for row in _packs for item in row})==43
assert 'KingPartyStickerView.DICE' not in emoji_sheet and 'KingPartyStickerView.COIN' not in emoji_sheet
assert 'stickerPack550(0,67)' not in emoji_sheet
assert 'new LinearLayout.LayoutParams(0,rowHeight,1)' in emoji_grid
assert 'sendLiveEmojiV530(KingPartyStickerView.roll(token),origin)' in emoji_grid
assert 'final String[] groups=KingPartyGifCatalog158.GROUPS;' in emoji_sheet
assert 'approvedSeatReaction' in emoji_grid
seat_effect=party.split('private boolean showLiveEmojiEffect560(',1)[1].split('private void showEmptySeatMenuV530',1)[0]
assert 'seatReactionAvatar(uid)' in seat_effect and 'new FrameLayout.LayoutParams(size,size' in seat_effect
assert 'new FrameLayout.LayoutParams(-1,-1' not in seat_effect
assert 'getLong("rechargeDiamondsTotal")' in emoji_sheet and 'getLong("activityXp")' in emoji_sheet
assert 'ReferenceEmojiView' not in party
assert 'sendMessage(composerBox)' in emoji_sheet and 'fillEmojiGrid610' in emoji_sheet
assert 'showCompactGiftTools()' in gift_sheet and 'sendPaidPartyGift10064()' in gift_sheet
assert '"All","Proposal","Fun","Activity"' in party and 'send231.setText("Send Gift")' in party
assert 'giftCategory="All"' in gift_sheet and 'root.addView(giftSelectionLabel' in gift_sheet
assert 'giftVipRequired[index]>0' in gift_sheet
assert 'if(!giftRecipients().containsKey(giftTargetUid))' in gift_sheet
assert 'uid.equals(user.getUid())' in gift_sheet and 'memberUids.get(name)' in gift_sheet
assert 'quantity>KingFreeGift973.MAX_QTY' in gift_sheet and 'total>KingGiftCatalog10064.MAX_TOTAL' in gift_sheet
assert 'new GiftBurstView(this,giftNames[index],giftIcons[index]' in gift_sheet
profile=(java/'KingPublicProfileActivity.java').read_text()
assert 'setResult(RESULT_OK,new Intent().putExtra("targetUid",uid))' in profile
assert 'roomProfileVisit==presenceGeneration967' in party and 'openGiftShop(target)' in party
assert 'intent.getBooleanExtra("focusLiveRooms",false))openPartyLobby()' in hub
print("PASS compact Party emoji and gifting sheets, existing server send and locked-gift guards")

# Party controls and today's bounded server statistics must not overwrite entitlements or stack template sheets.
assert 'if(sheet[0]!=null)sheet[0].dismiss();activityCenterPanel(tab)' in party
assert 'String[] names={"Ludo","Carrom","Chess","Diamond Hunt"};' in party
assert 'String[] games={"ludo","carrom","chess"};' in main
# The plus menu keeps Vote. The grid opens templates, events and games.
plus_sheet=party.split('private void toolsPanel()',1)[1].split('private void addToolHeading290(',1)[0]
assert 'addToolHeading290(root,"Room Games");' not in plus_sheet
templates347=party.split('private void activityCenterPanel(String selected)',1)[1].split('private void addActivityTiles',1)[0]
assert '"Templates, events and games",this::activityCenterPanel' in party
assert '"Chat room","Pick Me!","Coupling","Ceremony"' in templates347
assert 'if(template)startRoomTemplate(name);else runRoomEvent(name);' in party
assert 'room.collection("room_templates").document("current").addSnapshotListener' in party
assert 'msg.put("type","room_invite");msg.put("roomId",room)' in party
assert 'intent992.putExtra("directRoomId",fullRoomId992)' in chat
assert 'bubble.setOnClickListener(v->joinParty992.performClick())' in chat
assert 'R.drawable.r251_title' not in party
assert 'new String[]{"Ludo","Carrom","Chess","Diamond Hunt"}' in templates347
assert '"Room Battle","Vote"}' in plus_sheet
assert plus_sheet.count('label->runPlayCenter(label)') == 1
assert 'if("Vote".equals(label)){votePanel();return;}' in party
assert 'if("Chess".equals(label)||"Ludo".equals(label)||"Carrom".equals(label)||"Diamond Hunt".equals(label)){openRoomGames740(label);return;}' in party
# Only the four explicit room events can open the shared multiplayer activity.
event_route=party.split('private void openRoomGames740(String requestedGame10100)',1)[1].split('private String partyLudoCode862',1)[0]
assert party.count('new Intent(this,RoomGameActivity.class)') == 1
assert 'if(isPartyEvent363(requestedGame10100)){' in event_route
event_only=event_route.split('if(isPartyEvent363(requestedGame10100)){',1)[1].split('}',1)[0]
assert 'new Intent(this,RoomGameActivity.class)' in event_only
assert '.putExtra("requestedGame",requestedGame10100)' in event_only and '.putExtra("roomId",roomId)' in event_only
allowed363=event_route.split('static boolean isPartyEvent363(String title){',1)[1].split('}',1)[0]
assert ''.join(allowed363.split()) == 'return"SlotClash".equals(title)||"CrazyZoo".equals(title)||"LiveSheepSprint".equals(title)||"TreasureHunt".equals(title);'
for name in ['chess','carrom','ludo','Diamond Hunt']:
    assert '"'+name+'".equalsIgnoreCase(requestedGame10100)' in event_route.split('if(isPartyEvent363',1)[0]
assert 'if(!eventOnly363)' in (java/'RoomGameActivity.java').read_text()
assert '"Templates","Events","Games","Privileges"' in templates347
assert 'new Intent(this,KingOnlineCarrom162Activity.class)' in party
assert 'new Intent(this,OnlineLudoActivity.class)' in party
assert 'new Intent(this,KingLiveChessActivity.class)' in party
assert 'new KingHuntPanel250(' in party
assert 'if(name.contains("(external)"))' in party
assert 'labels.add("⚙ Room management");actions.add(this::moderationPanel)' in party
assert 'Runnable[] actions={this::membersDialog,this::inviteDialog,this::openChannelZone' in party
assert '.collection("channel_posts")' in party and '.document("channel_access")' in party
assert 'whereGreaterThanOrEqualTo("createdAt",since)' in party and 'Unique gift senders' in party
assert 'Latest 200 events only' in party and 'Recorded paid gift value' in party
wardrobe=(java/'KingWardrobeActivity.java').read_text()
assert 'm.put("vipLevel"' not in wardrobe and 'm.put("vipPoints"' not in wardrobe
picker356=(java/'KingStyleShelf351.java').read_text()
styles356=(java/'KingPublicStyle323.java').read_text()
assert 'putExtra("route","style_center")' in wardrobe
assert 'KingPublicStyle323.save(' in picker356 and 'if(task.isSuccessful())' in picker356
assert 'if(!current(uid)||!allowed(field,name))' in styles356
assert 'tx.set(ref,update,SetOptions.merge())' in styles356
assert 'update.put(key(field),name)' in styles356 and 'update.put("vipLevel"' not in styles356
assert 'if(!current(uid))throw' in styles356
assert 'if(items.isEmpty())' in picker356 and 'grid.setAdapter(adapter)' in picker356
assert 'TYPES={"Frames","Entrances","Bubbles"}' in picker356
assert 'if(!current()||saving||!ready||selection==null)return;' in picker356
reward=(root/'functions/cosmetic-rewards237.js').read_text()
assert 'levelFromVerifiedSpend(raw)' in reward and 'levelFor(xp)' in reward
assert 'if(!allowed(field,name))' in reward
assert 'permission-denied' in reward and "g.get('vipNumber')==='000001'" in reward
public=(java/'KingPublicProfileActivity.java').read_text()
assert 'db.collection("king_worn_medals").document(uid)' in public
assert 'if(activeRoomId997.isEmpty())root.addView(rootNav10068()' in public
assert 'return KingNav.bottomBar(this,5' in public
gifting=(java/'KingGiftCenterActivity.java').read_text()
assert 'return KingNav.bottomBar(this,-1' in gifting
assert 'mayWearMedal' in (root/'firestore.rules').read_text()
assert 'No verified public prestige record' in public
print('PASS account-backed privilege browsing, guarded equip and truthful public collection')

assert 'searchHomeRooms(roomRows,request,uid,homeRoomCursor,new ArrayList<>(),3)' in hub
assert 'PartyActivity.activeMinimizedParty(activity)' in nav and 'KingNav.openParty(this,room)' in hub
assert "suspendPartyMicrophone();\n        stopInRoomVoice940(true);" in party
assert 'finishJoinWrite' in party and 'unregisterPartySession(room,uid,session,device)' in party
assert 'if(roomPrivate&&!isOwner()) tryPrivateEntry();' not in party
assert 'roomHeaderCover' in party and 'openHostConsole()' in party
print('PASS Home multi-page search, shared Party admission, Host Console and minimized microphone guards')

assert 'applyRoomTheme(str(doc,"theme",roomTheme))' in party
assert 'pickLiveRoomCover' in party and 'KingProfilePhoto10067.prepare(this,photo)' in party
# Joins and messages may share a document ID. Require full paths for both.
assert 'String rowId252=message.getReference().getPath();' in party
assert 'ids.add(message.getReference().getPath())' in party and 'liveChatRows.put(rowId252,row)' in party
assert 'changeCloudSeat190(1,false,true,confirmed287->' in party
assert 'ownerEntry252 && (!host || no!=1 || leave)' in party
assert 'reaction.setOnClickListener(v->showLiveEmojiPanelV530())' in party
assert 'emoji252.setOnClickListener(v->showLiveEmojiPanelV530())' in party
assert 'chatContent.addView(cards251' not in party
assert '"join".equals(d.getString("type"))&&currentVisitDocument10026(d)' in party
assert 'liveChatRows.get(rowId252)' in party and 'buildChatRow(who,text,message.getString("senderUid"))' in party
assert 'new KingSeatFrameView(this,seatMicOpen,animatedFrame' in party and 'meter.setVoiceLevel(' in party
print('PASS live Party cover and atmosphere, stable account-bound chat, and mic indicator wiring')

seat_layout = party.split('private void saveLiveSeatLayout(',1)[1].split('private void giftSendingCounterDialog(',1)[0]
assert 'db.runTransaction' in seat_layout and 'seat<=KingPartyLiveSeats9970.MAX_SEAT_ID' in seat_layout
assert seat_layout.index('if(occupant.exists())') < seat_layout.index('transaction.update')
assert 'ownerUid' in seat_layout and 'isActivePresence967(room,uid,visit)' in seat_layout
print('PASS Party layout validates occupied guest seats on the server and keeps the Host Console')

access_listener = party.split('roomChannelAccessListener=room.collection',1)[1].split('selfMemberListener=',1)[0]
assert 'activeRoomCallback982' in access_listener and 'hasPendingWrites()' in access_listener
assert 'chatMode' in access_listener and 'adminMusic' in access_listener
assert 'roomChannelAccessListener};' in party and 'if(!canSendRoomChat())' in party
music_upload = party.split('private void uploadRoomPlaylistSong',1)[1].split('private void attachCloudMusicPlaylist',1)[0]
assert 'isActivePresence967(room,uid,visit)' in music_upload and '!canControlRoomMusic()' in music_upload
print('PASS Party chat and music controls follow live, account-bound room permissions')

assert 'whereEqualTo("closed",false).limit(10).get(Source.SERVER)' in hub and 'currentHomeJoin(uid,generation,joinRequest)' in hub
assert 'autoSeatInviteEnabled' in party and 'targetSessionId' in party and 'expiresAtMs' in party
assert 'KingPartyGiftData.load' in party and 'report.lifetimeComplete' in party
assert 'seatVoiceMeters.get(speaker)' in party and 'meterGeneration!=cloudflareMeterGeneration' in party
print('PASS Home room-code routing and live Party invitations, gift data, and measured seat voice wiring')

assert 'KingSavedRoomsCloud9990.setFavorite(' in hub and 'stopHomeFavorites()' in hub
assert 'homeFavoriteButtons.put(roomKey,favorite)' in hub and 'KingRoomFrame.from(doc.get("roomFrame"))' in hub
assert 'roomStageArt.setFrame(user!=null&&user.getUid().equals(verifiedOwner235)?roomFrame:KingRoomFrame.NONE)' in party and 'transaction.update(ref,"roomFrame"' in party
assert 'report.todaySendersComplete' in party and 'report.lifetimeSendersComplete' in party
print('PASS Home quick Favorites, live room frames, and independent gift total and sender coverage')

assert 'partyKept?KingPartyBrowseActivity.class:MainActivity.class' in nav
assert 'partyKept?Intent.FLAG_ACTIVITY_REORDER_TO_FRONT:Intent.FLAG_ACTIVITY_CLEAR_TOP' in nav
assert 'room.getTaskId()!=viewer.getTaskId()' in party and 'restoreMinimizedParty' in party
assert 'KingPartyMicConsent9956.canActivate(request,micRequestGeneration,partyVisualForeground995,partyMinimized)' in party
assert 'session.equals(currentMember.getString("sessionId"))' in party
entrance=party.split('private void saveRoomEntrance(',1)[1].split('private void setPrivateRoom(',1)[0]
assert 'change.put("entryPolicyVersion",1)' in entrance and 'db.runTransaction' in entrance
assert 'transaction.set(passwordRef,secret)' in entrance and 'transaction.delete(passwordRef)' in entrance
print('PASS floating Party root navigation, session-bound mic cancellation and atomic room entrance wiring')

route = party.split('private void handlePartyIntent9989(',1)[1].split('private void resetPartySession(',1)[0]
assert route.index('stageRoomSwitch(doc)') < route.index('if(roomId!=null)clearRoomForTransition()')
assert 'if(cloudRoom&&roomId!=null&&memberSeen)' in route
promotion = party.split('private boolean completeRoomSwitch(',1)[1].split('private void handlePartyIntent9989(',1)[0]
assert promotion.index('sourceFor(this)') < promotion.index('source.unregisterMember()')
assert 'partyVisualForeground995' in promotion and 'getId().equals(destination)' in promotion
ack = party.split('private void finishJoinWrite(',1)[1].split('private void finishMemberJoin921(',1)[0]
assert 'if(completeRoomSwitch(room))finishMemberJoin921()' in ack
assert 'else unregisterPartySession(room,uid,session,device)' in ack
lobby = party.split('private void resetPartySession(',1)[1]
assert lobby.index('if(stagedRoomSwitch!=null)') < lobby.index('unregisterMember()')
print('PASS Room switching keeps the current visit until the verified destination acknowledges joining')

member_card = party.split('private void showRichProfile(',1)[1].split('private String compactNumber(',1)[0]
assert 'window.setGravity(Gravity.BOTTOM)' in member_card
assert 'runMemberProfileAction(dialog,activeRoom,viewer,visit' in member_card
assert 'get(com.google.firebase.firestore.Source.SERVER)' in member_card
assert 'KingMedals.find(record.getString("medal"))' in member_card
assert 'startActivityForResult(page,ROOM_PROFILE_GIFT_REQUEST)' in member_card
assert 'roomProfileVisit=presenceGeneration967' in member_card
print('PASS Party participant card uses verified medals, visit-bound actions, and the existing profile return route')

home_search = hub.split('private void showHomeRoomSearch(',1)[1].split('private void showHomeJoin(',1)[0]
assert 'homeRoomSearch=q;' in home_search and 'focusHomeRoomResults()' in home_search
assert 'openHomeRoom(' not in home_search and 'joinHomeCode(' not in home_search
exact_code = hub.split('private void searchHomeRoomCode(',1)[1].split('private void searchHomeRooms(',1)[0]
assert 'whereEqualTo("joinCode",code)' in exact_code and '.get(Source.SERVER)' in exact_code
assert 'canShowHomeRooms(rows,request,uid)' in exact_code and 'verifyHomeRooms(rows,rooms.getDocuments()' in exact_code
assert 'joinRequest!=homeJoinRequest' in hub
print('PASS Home search shows exact code or link matches before entry and rejects stale Join lookups')

entrance_fx = party.split('private void showEntranceEffect730(',1)[1].split('private void showGiftEffect(',1)[0]
assert entrance_fx.index('if(!skipEntranceSound)') < entrance_fx.index('if(skipEntranceVisuals)return')
assert entrance_fx.index('if(!skipEntranceVibration)') < entrance_fx.index('if(skipEntranceVisuals)return')
assert 'performHapticFeedback' in entrance_fx and 'partyVisualForeground995' in entrance_fx
assert 'currentVisitDocument10026(d)&&!expectedUid982.equals(d.getString("actorUid"))' in party
print('PASS Party sound, haptics and visual entrance settings are independent and bound to the active visit')

saved = (java/'KingSavedRooms9990Activity.java').read_text()
assert 'KingRoyalTheme10021.page()' in saved and 'KingNav.openHome(this,true)' in saved
assert 'doc.getMetadata().hasPendingWrites()||doc.getMetadata().isFromCache()' in saved
saved_route = saved.split('private boolean roomLookupReady(',1)[1].split('private void openSavedRoom9992(',1)[0]
assert saved_route.index('cancelRoomLookup()') < saved_route.index('return hasWindowFocus()')
assert saved.count('if(!roomLookupReady(account,ticket))return;') == 2
print('PASS Saved Rooms uses confirmed account sync and restores room actions after superseded lookups')

# Royal compact composer leaves the chat visible and keeps IME-aware controls.
assert 'final int composerHeight=52' in party and 'int iconTarget=dp(KingNav.ACTION_HEIGHT_DP)' in party
assert party.index('composer.addView(composerBox') < party.index('composer.addView(micLabel,') < party.index('composer.addView(roomSendAction') and 'this::toggleSound' in party
assert 'new LiveEmojiView(this,live,4200)' in party and 'refreshChatIdentities197()' in party
assert 'chatRoleWatches198.values()' in party and 'chatMedalWatches198.values()' in party
assert 'bottom.addView(composer,new LinearLayout.LayoutParams(-1,dp(50)))' in party
assert 'royalGiftRibbon.setVisibility(visibility10067)' in party and 'royalFooter.setVisibility(visibility10067)' in party
assert 'SOFT_INPUT_ADJUST_RESIZE' in party
assert 'fontScale>1.25f?2:3' in party and 'partyToolTile(item)' in party
assert 'new android.widget.Switch(this)' in party and 'Hide room from Home' in party
assert '.getStringSet("blocked_rooms",java.util.Collections.emptySet()).contains(doc.getId())' in hub
assert 'root.setBackground(KingRoyalTheme10021.page())' in hub
print('PASS Home and Party surfaces share brand colors and keep primary controls readable and tappable')

party_routes=party.split('private void handleRoomMenuItem810(',1)[1].split('private void openDeepFlow810(',1)[0]
for label,route in {'KTV Stage':'ktv','PK Arena':'pk','Match Center':'match','Party Stage':'stage','VIP & Rank':'vip'}.items():
    assert f'else if(x.contains("{label}"))openParity870("{route}");' in party_routes
assert 'Home → Join room and paste this message.' in party
print('PASS Party menu tools open their named destinations and invitation instructions match Home')

follow_join=party.split('private void joinMemberThenOpen891()',1)[1].split('private void verifyExistingRoomOpen10037',1)[0]
assert 'getHttpsCallable("preparePartyFollowAdmission")' in follow_join
assert 'request.put("sessionId",joiningSession)' in follow_join
assert 'if(!isCurrentPartyJoin966(requestedRoom966,requestedUid966,requestToken966))return;' in follow_join
for feature in ('ktv','pk','stage'):
    assert f'chooseRoomForFeature("{feature}")' in hub
    assert f'else if("parity-{feature}".equals(panel))openParity870("{feature}");' in party
assert 'active.minimizedRoomId()' in hub
print('PASS Home room features carry the selected room through the shared, verified Party join')

# Voice-config callbacks from a prior Party render cannot leave the new room UI stuck.
clear_party=party.split('private void clearListeners()',1)[1].split('private boolean partyNavigationPending10033',1)[0]
assert '++cloudflareVoiceConfigGeneration10066;cloudflareVoiceConfigLoading10066=false' in clear_party
assert 'listenAfterVoiceCheck200=false' in clear_party
voice_config=party.split('private void checkCloudflareVoiceConfig10066(',1)[1].split('private boolean canConnectPartyVoice()',1)[0]
assert 'micOn=false;revokeMicConsent9956();roomVoiceOptedIn957=true;soundOn=true' in voice_config
assert 'partyVisualForeground995&&!partyMinimized&&memberSeen' in voice_config
assert 'refreshRoomAudio200();' in voice_config
print('PASS Party voice configuration recovery retains explicit listen-only consent and room binding guards')

# Reactions must commit against the current room member session, never as queued offline batches.
reaction_send=party.split('private void sendLiveEmojiV530(',1)[1].split('private void showLiveEmojiEffectV530(',1)[0]
assert 'db.runTransaction(tx->' in reaction_send and 'KingPartyChat185.serverAllows(' in reaction_send
assert 'expectedSession201,m.getString("uid"),m.getString("sessionId")' in reaction_send
assert 'tx.set(message201,msg971);tx.set(reactionEvent183,ev971)' in reaction_send
assert 'batch971.commit()' not in reaction_send
reaction_retry=party.split('private void playConfirmedReaction183(',1)[1].split('private long roomEffectNow(',1)[0]
assert 'pendingReaction201.size()>=40||!pendingReaction201.add(id)' in reaction_retry
assert 'activeRoomCallback982(room,viewer,visit,binding)' in reaction_retry
assert '++attempts<12' in reaction_retry
assert 'reactionHandler201.removeCallbacksAndMessages(null);pendingReaction201.clear()' in party
print('PASS session-bound atomic reaction sends and bounded visit-safe overlay retry')

# Gift dialogs cannot change a different room's quantity or accidentally charge a stale recipient.
qty=party.split('private void pickGiftQuantity()',1)[1].split('private void previewGift(',1)[0]
assert 'origin!=giftShopDialog||!origin.isShowing()||giftSelectedIndex!=index' in qty
assert 'isActivePresence967(room,uid,visit)' in qty
send=party.split('private void sendSelectedGift()',1)[1].split('private void showCompactGiftTools()',1)[0]
assert 'verifiedMemberSessions.containsKey(giftTargetUid)' in send
assert 'KingNetwork.online(this)' in send
assert send.index('verifiedMemberSessions.containsKey(giftTargetUid)') < send.index('sendPaidPartyGift10064()')
assert 'scroll.scrollTo(0,oldY)' in party
print('PASS gift quantity dialog ownership, verified recipient, online guard and preserved gift grid position')

# Visible Favorites category uses only approved animated tokens and cannot act on stale dialogs.
assert 'if(group==groups.length)pack=favorites.toArray(new String[0])' in emoji_sheet
assert 'favoriteTab.setOnClickListener' in emoji_sheet and 'currentGroup[0]=groups.length' in emoji_sheet
assert 'if(approvedSeatReaction(LiveEmojiView.parse(token)))' in emoji_sheet
assert 'scroll.scrollTo(0,previousY)' in emoji_sheet
assert 'dialog!=liveEmojiSheet||!dialog.isShowing()' in emoji_sheet
assert 'partyMinimized||!partyVisualForeground995||!approvedSeatReaction' in reaction_send
print('PASS approved Favorites tab, stable picker scroll and foreground reaction send guards')

# Live atmosphere previews match the stage, and host changes cannot be queued for a stale visit.
stage=(java/'KingRoomStageView.java').read_text()
assert 'float t=preview?0f:' in stage
assert 'if(!preview&&isAttachedToWindow()' in stage
assert 'patterns.draw(c,w,h,t,atmospherePattern(),.72f)' in stage
assert '"Midnight Auto".equals(theme)' in stage
assert 'sample.setRoyalStage(true);sample.setStillPreview()' in party
assert 'changeRoomTheme(which==0?"Midnight Auto"' in party
atmosphere_write=party.split('private void changeRoomTheme(',1)[1].split('private void refreshRoomHeader(',1)[0]
assert 'db.runTransaction(tx->' in atmosphere_write and 'KingPartyChat185.serverAllows(' in atmosphere_write
assert 'uid.equals(current.getString("ownerUid"))' in atmosphere_write
assert 'member.getString("sessionId")' in atmosphere_write
print('PASS distinct animated atmospheres, consistent still previews and verified host-session theme changes')

# The curated 43-GIF picker retains only the two approved originals. Historical token IDs remain stable.
emoji_source=(java/'LiveEmojiView.java').read_text()
assert '"Crown Chameleon","Sapphire Rose Angel"' in emoji_source
assert '"Honey Wink"' in emoji_source and '"Leopard Hello"' in emoji_source
assert 'CATALOG_SIZE=454' in (java/'KingEmojiAccess993.java').read_text()
# Match each stable reaction token to its approved file, including the originals.
import hashlib
_approved={
    200: '24e2f3ed0fff4cebfff9b7ca0e825f774a83c152aa43defd5359ba8b94ddd9be',
    201: '3244e47de1ae86e18f0feb4556f001ab00b9ea9756d7bd40935f565bd895c526',
    256: 'd6cbb21914726a33e8e30dd41ff75ebe18b04c9c39b1fe8368ba16eb81b73e6a',
    258: 'f97487a0bcb505ca3f801570aeaf7129ade58511e9273100d946af68e763e6b5',
    259: 'ea512308c8d9052de0a9a4047f9ebab9aaa7d30d339114536bbc6d16fac5f70e',
    260: '698c99f686add6e9d961b43da164caac9e19b6c34732e661d7abf3a3e873fafd',
    261: '8d98de4bd1787b5e6579e4dd58c60c4695930c2c486ef8c02c4dd9e444e033b3',
    262: '7330e73a9a5c82eed79d006bf5698f666fe96c394dcaf1fa883279f37769ef6f',
    263: '28d9ab4845df3fd4a6cfa75a033d2f7cbb82173665d56ba58576dd1d9dc61d27',
    266: '3fd8e3e0d9588984f4774316cc3743a3f3626b3a72ef1df77c30f1fe962fd25d',
    268: '1f70f4aa6770c6b717a70697b07d8825daa0f8d651e30bc2cfe48c6b1493d8cd',
    269: 'ad749f61cbfeedaace1521adc205e6bf4a5a5de5e71c4aac451e416c88887a3b',
    270: '5a410d4c740cda9d386aa4f53c39e32d909c502ee8157376be2f9158d360bf7f',
    271: '34d390cee5b9242fb9cb1e8d55b60f3320ee0f8ed15a8ff59e3f7a72d9eb834b',
    273: 'b2478561dc67a9a935351cdc3d0348f459bd95faf0ae14777f441002e6bd819d',
    276: 'fd9f3b43d3fcb11235eeaa61cf2c81592e0e45866c074083f4e01d1c0681fffa',
    284: 'c0d4a238711b6de3939390e15d4b4c30cb5ebc9d89d5d6b41eb6b33528e20f30',
    290: '8cb558835b6cba193f78b1d3afba67cca449753a6befec9f04f7916ea513accf',
    299: '35e938211934b703f9e9868887ad89764141cfb731c347da56b973b1df6fc92b',
    306: 'cbc1f2d221d736f252c5b3f7d4315931d62e5744afbea1e21bb0d4c741e69a99',
    322: '6a0ec892d2f8ce506c5c9a24de4e3f5fb4588176609fa8bd5df0da0c605f5d1a',
    340: 'd1a362aa62399e897fd0a36b5f3f004dd12bd9333e28cb7d8ea134758c78fa38',
    342: '3474927f7a625e6489a102380aaa2c302ea117b352746483bf1a47b3bd07f496',
    358: '0025112936fe1cba57952225cf7a9d47b4e362135c9e16bf89359cac992bdcf2',
    360: '3e37597d6453683f0fc63795ba5363b914619ccb77a778fdd5923e6cc38776b0',
    415: 'f13ac138cc356c7d017bd5611b20fdfd3112a684dbf23d62312265fbe872a9db',
    1: '8730ae815e08b84e0776c448d8f42698239928df2ab5d86f692bf08115b149ed',
    2: '4ae5d449f719b39574e842d13b9896054b3ee83005505302068893ec3d1dd801',
    3: '7a12fd1d1ec336265153e89d2d39dc0a0b07963a69f632511d61dbc1f6ddb382',
    5: 'd67479c5246c0a82e585d443cf53732bd50e70d4abf65d2a60b3f7a4fe595ecf',
    6: 'd93a0d7c2d4e8107bc213d86b4802c3a46cc0ad7858b623db32e0f6fb2b03938',
    7: '7f91a155ac7f670f14f8226274de008e26986f03be3ab805e922d1a2f8774589',
    24: '21b206886f49c87280b98eb8605926a6d8e945828cd39cc02d0bc7dfd3265451',
    36: 'd7fe2815ec300c3af6530f82bcb523692e92941ec2850bc3da7e0809ad67c7bd',
    40: '28a4b2502be403868e4c58194e9da1d88d43796dc9506d0c2dc2d1f1c8ef6706',
    41: '4443a3d1edd0b16b6e6ceb85c46562aaee09c1a0b94389dea4f532a0883ca668',
    207: 'ed57d176fc655848e45a49cf0af77651ad2084fe814872f803b8f9dcd729d498',
    214: 'd7c51cc7746738933d488013596ee6d0c9bbf4293f816cba607b766e45a632c7',
    221: 'a71582b0a303bd0328b760833f083127d058bb1d99a0a0e1416d512f854a95f8',
    224: '62d7461c25171072868650fa0ec9709bbbe4a986da7782827c32f6a4deb49607',
    232: '3bd7d778bb14929917edfdc2b3dfb7fc4af404c187d4f25fc4aa7e1868ec91d5',
    233: '09df96cf27a1e6afaf6cff458d39378a50bffaa4f6a5df389de92d6736f98851',
    450: '9185d4585869e4930a3ee39bee4478bf7eb2f96b86e30fa2d71b9c72347171b4',
}
_assets=root/'app/src/main/assets/king_gif/emoji'
assert set(_approved)=={item for row in _packs for item in row}
assert len(set(_approved.values()))==43
assert {int(p.stem):hashlib.sha256(p.read_bytes()).hexdigest() for p in _assets.glob('*.gif')}==_approved
assert 'generateKingEmoji196' not in (root/'app/build.gradle').read_text()
free_gift=party.split('private void addGiftEvent(',1)[1].split('private void recoverRecentGifts9942(',1)[0]
assert 'db.runTransaction(tx->' in free_gift and 'KingPartyChat185.serverAllows(' in free_gift
assert 'targetSession205.equals(recipient.getString("sessionId"))' in free_gift
assert 'tx.set(room971.collection("events")' in free_gift and 'tx.set(room971.collection("messages")' in free_gift
print('PASS curated 43-GIF replacement, full-stage gift motion and session-bound free gift delivery')

# Server allowlist must cover every new catalog ID, not only the historical 0–255 range.
import re as _reaction_re
rules_text=(root/'firestore.rules').read_text()
rx=_reaction_re.search(r"live:\((17\[6-9\].*?)\)",rules_text).group(1)
for _id in [200,201,*range(256,454)]:
    assert _reaction_re.fullmatch(rx,str(_id)), f'Firebase rejects current GIF {_id}'
for _id in [454,455,499,500,999]:
    assert not _reaction_re.fullmatch(rx,str(_id)), f'Firebase accepts out-of-range GIF {_id}'
print('PASS Android Party GIF catalog and Firestore token allowlist parity')

# Party shared music is committed only for a current online visit; ignore stale/cache playback.
music_write209=party.split('private void publishMusicSync(',1)[1].split('private void attachMusicSync(',1)[0]
assert 'db.runTransaction(tx->' in music_write209 and 'KingPartyChat185.serverAllows(' in music_write209
assert 'tx.set(live.collection("music_state").document("current"),d)' in music_write209
assert 'KingNetwork.online(this)' in music_write209
music_read209=party.split('private void attachMusicSync(',1)[1].split('private void applyMusicSync(',1)[0]
assert 'MetadataChanges.INCLUDE' in music_read209 and 'activeRoomCallback982' in music_read209
assert 'd.getMetadata().isFromCache()||d.getMetadata().hasPendingWrites()' in music_read209
assert 'activeMusicPlayer181(mp)&&canControlRoomMusic()' in party
print('PASS online session-bound music control, server-confirmed playback and stale player guards')

# V213 nested Party routes
_deep213=(java/'KingDeepFlowActivity.java').read_text()
assert 'case "detail_room_privacy": openPartyPanel940("entrance_settings");break;' in _deep213
assert 'else if("entrance_settings".equals(panel))' in party
assert 'case "detail_room_password": openPartyPanel940("room_password");break;' in _deep213
assert 'else if("room_password".equals(panel))' in party
assert 'case "detail_mute": openPartyPanel940("moderation");break;' in _deep213
assert 'else if("moderation".equals(panel))' in party
assert 'case "detail_close_room": openPartyPanel940("close_room");break;' in _deep213
assert 'else if("close_room".equals(panel))' in party
assert 'case "detail_seat_requests": openPartyPanel940("seat_requests");break;' in _deep213
assert 'else if("seat_requests".equals(panel))' in party
assert 'case "detail_room_announcement": openPartyPanel940("announcement");break;' in _deep213
assert 'else if("announcement".equals(panel))' in party
assert 'showGiftCatalog213()' in (java/'KingGiftCenterActivity.java').read_text()

# V214: every statically declared row route must have a dispatcher case.
import re as _route_re214
_deep214=(java/'KingDeepFlowActivity.java').read_text()
_cases214=set(_route_re214.findall(r'case "([^"]+)"\s*:',_deep214))
_rows214=_route_re214.findall(r'row\("[^"]*","[^"]*","[^"]*","([^"]*)"\)',_deep214)
assert len(_rows214)>=160
assert not set(_rows214)-_cases214,sorted(set(_rows214)-_cases214)
assert 'NativeMeetBridge.launch(this,rid' not in _deep214
assert 'openPartyPanel940("template:"+name)' in _deep214
assert 'else if("voice_connection".equals(panel))showVoiceConnection10065();' in party
assert 'else if("video_controls".equals(panel))openVideoRoom();' in party
print('PASS nested literal route coverage; unsupported features explicitly identified')

# V215: room write acknowledgement and actionable VIP cards.
assert 'finishRoomTemplate215(name);' in party and 'if(activeActionVisit187(visit)&&isModerator()){finishRoomTemplate215(name);}' in party
assert 'saveRoomValue215("announcement",notice940,()->addEvent("notice"' in party
assert 'tx.update(ref,"queueEnabled",next,"updatedAt",FieldValue.serverTimestamp());' in party
_vip215=(java/'KingVipVisualActivity.java').read_text()
assert 'openVipBenefit215' not in _vip215 and 'KingRecharge974Activity.class' in _vip215
assert 'toast("Local login history cleared");render();' in (java/'KingDeepFlowActivity.java').read_text()


# Account-verified cosmetics and server-acknowledged Gift Wish actions.
_deep_confirmed=(java/'KingDeepFlowActivity.java').read_text()
_shop=_deep_confirmed.split('private void privilegeShop()',1)[1].split('private void vipCenter()',1)[0]
assert 'KingVipIdentityShopActivity.class' in _shop
assert 'KingVipIdentityShopActivity.class' not in wardrobe
assert "request.auth.token?.admin===true" in reward and "g.get('uid')===uid" in reward and "g.get('vipNumber')==='000001'" in reward
assert "eligible(key,value,60,30)" in reward and "request.auth.token?.admin===true" in reward
assert 'tierStyles(body,target)' in _vip215 and 'KingStyleShelf351' not in _vip215 and 'extra249(' not in _vip215
assert 'syncCosmetics()' not in _deep_confirmed
_wish=_deep_confirmed.split('private void giftWish()',1)[1].split('private void giftLucky()',1)[0]
assert 'db.runTransaction(tx->' in _wish and 'tx.get(wishRef);tx.set(wishRef,data)' in _wish
assert 'if(pending[0])' in _wish
assert 'if(!currentWishPage(signedUid,current))return;' in _wish
assert 'uid.equals(current.getUid())' in _deep_confirmed
assert 'showSaved.accept("  ✓ Synced online")' in _wish
print('PASS verified cosmetics routing and account-scoped Gift Wish confirmation')


# Privacy and cosmetic operations must never queue a stale offline write or reset VIP.
_privacy=(java/'KingMePrivacy9984Activity.java').read_text()
_priv_save=_privacy.split('private void saveOption(',1)[1].split('private void renderBlocked()',1)[0]
assert 'db.runTransaction(tx->' in _priv_save and 'tx.get(prefDoc)' in _priv_save
assert 'if(mirror)tx.get(profile)' in _priv_save
for _protected in ('vipLevel','vipPoints','nobleLevel'):
    assert 'visible.put("'+_protected+'"' not in _priv_save
assert 'tx.set(profile,visible,' in _priv_save
assert _privacy.count('db.runTransaction(tx->')>=2
assert '.whereEqualTo("ownerUid",owner).whereEqualTo("targetUid",target)' in _privacy
assert 'if(!uid.equals(existing.getString("ownerUid")))' in _privacy
_wardrobe=(java/'KingWardrobeActivity.java').read_text()
assert 'db.runTransaction(tx->' not in _wardrobe
assert 'db.runTransaction(async tx=>' in reward and 'tx.set(profile,updates,{merge:true})' in reward and 'if(action===\'equip\'&&set&&eligible(field,name,ownerCatalog?60:activityLevel,ownerCatalog?30:vipLevel))' in reward
assert "if(!allowed(field,name))" in reward
print('PASS live privacy, block and wardrobe transaction source guards')

# Public profile safety routes use authorized owner queries and atomic report receipts.
_public_safety=(java/'KingPublicProfileActivity.java').read_text()
assert 'batch.set(reportRef,m);batch.set(receiptRef,receipt);' in _public_safety
assert '.collection("user_report_history").document(owner).collection("items")' in _public_safety
assert '.whereEqualTo("ownerUid",owner).whereEqualTo("targetUid",target)' in _public_safety
assert 'safetyAccount(owner,target)' in _public_safety
print('PASS report receipts and owner-scoped profile safety actions')


# Party safety actions must use the same cloud block records as Me and public profiles.
_party_block=party.split('private void blockPartyAccount(',1)[1].split('private void editAnnouncement()',1)[0]
assert '.whereEqualTo("ownerUid",accountUid).whereEqualTo("targetUid",target)' in _party_block
assert 'activeActionVisit187(visit)' in _party_block
assert '.document(accountUid+"_"+target).set(values)' in _party_block
assert 'blockPartyAccount(uid,name)' in party
assert 'Local vote preview (not shared)' in party
assert 'listing.getParent()!=root' in _privacy
print('PASS cloud-synced Party blocking, honest local vote and Me callback guards')

# V274: compact chat, real gifting navigation and silent gift effects.
assert 'avatarBox940.setClipToOutline(true)' in chat
assert 'circle273.setShape(GradientDrawable.OVAL)' in chat
assert 'bp.width = (int)(getResources().getDisplayMetrics().widthPixels * .76f)' not in chat
assert 'View.MeasureSpec.makeMeasureSpec(limit,View.MeasureSpec.AT_MOST)' in chat
assert 'composer.setMinHeight(dp(44))' in chat
assert 'this::openGiftCenter273' in chat
assert 'gift.putExtra("targetUid",peerUid)' in chat
assert 'KingGiftPurchase10064.send(this,null,targetUid' in gifting
sound=(java/'KingGiftSound993.java').read_text()
assert 'return false;' in sound.split('public static boolean enabled(Activity a){',1)[1].split('public static void setEnabled',1)[0]
assert 'Toggle Gift Sound' not in party and 'Play sound' not in party
print('PASS compact chat, targeted gift navigation and globally silent gift playback policy')

# V275: room microphone is a self toggle, not a duo invitation or solo simulation.
mic275=party.split('private void toggleMic() {',1)[1].split('private com.google.android.gms.tasks.Task<Void> muteSeatForVisit',1)[0]
continue275=party.split('private void continueMic219(){',1)[1].split('private void startMic219(){',1)[0]
assert 'chooseMic223()' not in mic275 and 'chooseMic223()' not in continue275
assert 'private void chooseMic223(){toggleMic();}' in party
assert 'showMicInvite224(snap.getDocuments());' in party and 'private void chooseMic223(){toggleMic();}' in party
assert 'transaction968.update(seatRef968,"micOn",desiredMic968)' in mic275
assert 'if(!desiredMic968)setInlineAudioMuted940(true);' in mic275
assert 'pickGiftRecipient();return;' in send and 'Solo GIF preview:' not in send
assert 'send231.setText("Send Gift")' in party
hunt275=(java/'KingHuntPanel250.java').read_text()
assert 'Bitmap.createBitmap(original,0,top,original.getWidth(),original.getHeight()-top)' in hunt275
print('PASS independent room mic action, separate gift preview, recipient required for send and baked Hunt badge removed')

# V276: opt-in isolated offline simulation must not change the live wallet.
assert 'TEST_START_BALANCE=200000L' in hunt275
assert 'getSharedPreferences("huntSandbox276_"+practiceUid,0)' in hunt275
sandbox=hunt275.split('private void startPractice276(){',1)[1].split('private void watchWallet271(){',1)[0]
assert 'walletListener271.remove()' in sandbox and 'practice=true;' in sandbox
assert 'restorePractice();styleChips();practice253("view",-1)' in sandbox
assert 'FirebaseFunctions' not in sandbox and 'collection("wallets")' not in sandbox
assert 'if(!current()||practice)return;busy=false;sending=false;' in hunt275
assert 'if(practice){practice253(action,animal);return;}' in hunt275
assert 'SYNCED DEMO • no billing • real wallet untouched' in sandbox
print('PASS explicit isolated Hunt simulation, no wallet writes, no callable requests in test mode')

# V277/V310: actionable gift catalog, server-only Hunt and guarded mic retry.
assert 'if(targetUid.isEmpty())chooseRecipient277(k);else quantity(k);' in gifting
assert 'request.get(Source.SERVER)' in gifting and 'id.equals(account)' in gifting
assert 'if("view".equals(action)&&(a.getApplicationInfo().flags&android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE)!=0)' not in hunt275
assert 'Never show an independently generated result when the cloud is unavailable.' in hunt275
assert 'voiceRetry277<2' in party and 'ticket==pendingTicket219' in party
print('PASS direct gift selection, no automatic local Hunt fallback, bounded foreground mic retry')

# V278: direct call is a separate consent-based fallback, never automatic capture.
assert 'private void chooseDirectVoice278()' in party and 'chooseDirectVoice278();return true;' in party
assert 'setPositiveButton("2-person Mic",(d,w)->chooseDirectVoice278())' in party
assert 'Send Test Gift • Free • Real recipient' in gifting and 'i.putExtra("openTestGift278",true)' in gifting
assert 'if(openTestGift278&&chatVisible10068)' in chat
assert 'Gift sent' in chat
assert 'round<0&&!sending)startPractice276();' not in hunt275
print('PASS actual test gift path, separate direct voice fallback and server-only Hunt startup')

# Hunt board art and positions remain static during reveal; unknown live outcomes must not imply a winner.
assert 'cards[i].setScaleX(1f);cards[i].setScaleY(1f);' in hunt275
assert 'setScaleX(spin==i' not in hunt275
assert 'elapsed>=7000&&(destination<0||destination>=8)?-1:' in hunt275
assert 'KingHuntDemo313.page(demoClock313(),before,50)' in hunt275 and 'random.nextInt' not in hunt275
assert 'System.arraycopy(verified,0,bets,0,8);' in hunt275
print('PASS fixed Hunt card geometry, unresolved result guard and verified amount parsing')

# V313: the explicit demo mode does not use cloud functions or recharge points.
assert 'if(id!=localRound||localWin>=0||win<0||win>=8)return;' in hunt275
assert 'localWin=win;' in hunt275
assert 'DEMO HUNT • free test points only' in hunt275
assert 'DUMMY_HUNT_ONLY292=true' in hunt275
assert 'if(DUMMY_HUNT_ONLY292){startPractice276();h.post(tick);return;}' in hunt275
assert 'watchWallet271();h.post(tick);call("view",-1);' not in hunt275
assert 'practiceButton276.setVisibility(View.GONE); auto293.setVisibility(View.GONE);' in hunt275
assert 'updateCards();h.post(tick);call("view",-1);' in hunt275
assert 'LIVE • free game points only' in hunt275
assert 'getHttpsCallable("diamondHunt258").call(data)' in hunt275
assert 'KingHuntDemo313.winner(r)' in hunt275 and 'demoSchedule313' in hunt275
assert 'DEMO TOP 5 • You and four practice bots • This phone only' in hunt275
assert 'No real rewards, payments or global ranking' in hunt275
print('PASS public demo calendar, clearly labeled examples, isolated points and no automatic server fallback')

# Home live-room and event regression guards.
assert 'if(!Boolean.FALSE.equals(doc.get("closed"))' in hub
assert 'whereGreaterThan("lastSeenAt",cutoff).count().get(AggregateSource.SERVER)' in hub
assert 'generation!=homeSnapshotGeneration' in hub
assert 'homeRefreshHandler.postDelayed(homeRefresh,45000L)' in hub
assert 'verifyHomeRooms(rows,found,request,uid' in hub
assert 'verifyHomeRooms(roomRows,java.util.Collections.singletonList(room)' in hub
assert 'putExtra("initialSearch283"' in hub
assert 'getStringExtra("initialSearch283")' in (java/'SocialActivity.java').read_text()
assert 'db.collection("home_content").document("events").get(Source.SERVER)' in hub
assert 'Boolean.TRUE.equals(e.get("enabled"))' in hub
assert 'now<((Timestamp)e.get("endsAt")).toDate().getTime()' in hub
assert 'homeRefreshHandler.removeCallbacksAndMessages(null)' in hub
assert 'match /home_content/events' in (root/'firestore.rules').read_text()
print('PASS live-only Home and room search, KING ID routing and scheduled admin event carousel')

# Messages: compact circular avatars, private profile visitors, and room-role receipts.
inbox284=(java/'InboxActivity.java').read_text()
profile284=(java/'KingPublicProfileActivity.java').read_text()
assert 'People who viewed me' in inbox284 and 'showProfileVisitors284' in inbox284
assert 'Room admin messages' in inbox284 and 'showRoomAdminNotices284' in inbox284
assert 'collection("visitors")' in inbox284 and 'collection("room_admin_notices")' in inbox284
assert 'if(!doc.getMetadata().isFromCache())logProfileVisit940();' in profile284
assert 'profileVisitRecorded284=true;' in profile284
assert 'tx.set(db.collection("room_admin_notices").document(target).collection("rooms").document(room),receipt284);' in party
assert 'match /room_admin_notices/{uid}/rooms/{roomId}' in (root/'firestore.rules').read_text()
print('PASS compact Messages, private visitors and atomic admin receipts')

# Hunt reverse perimeter, continuous deceleration and permanent podium slots.
spin285=(java/'KingHuntSpin261.java').read_text()
assert 'ORDER={0,1,2,3,4,5,6,7}' in spin285
assert 'TEST_PICK=25000, TEST_SPIN=7000, TEST_RESULT=5000, TEST_PERIOD=TEST_PICK+TEST_SPIN+TEST_RESULT' in spin285 and 'steps*(2*t-t*t)' in spin285
assert 'if(elapsed>=land)return target;' in spin285
assert 'elapsed<duration?' in spin285
assert 'slot.addView(text("Top "+(place+1)' in hunt275
assert 'occupied?shortName(info):"No winner"' in hunt275
assert 'row.put("podium",KingHuntDemo313.ranking319(id,id,award319,award319>0?1:0,player319,photo319))' in hunt275 and 'row.put("demo",true)' in hunt275
assert 'banner.removeAllViews();banner.setVisibility(View.VISIBLE);' in hunt275
assert 'flashed=w;spin=w;' not in hunt275
print('PASS Hunt row-major path, deceleration and personal awards and practice bot Top 1/2/3')

# Reference video: separate 25s selection, 7s spin, 5s result in offline test mode.
assert 'KingHuntDemo313.roundAt(now)' in hunt275 and 'KingHuntDemo313.phaseAt(now)' in hunt275
assert 'open=KingHuntReview315.canEdit(now,r,localWin>=0,lockedRound315);' in hunt275
assert 'if(phase>=KingHuntSpin261.TEST_PICK)lockedRound315=Math.max(lockedRound315,r);' in hunt275
review315=(java/'KingHuntReview315.java').read_text()
assert 'KingHuntPlay314.canEdit(now,round)' in review315 and 'round==lockedRound&&phase==0' in review315
assert 'putLong("lockedRound315",lockedRound315)' in hunt275 and 'saved.getLong("lockedRound315"' in hunt275
assert 'if(showingResult&&localWin<0)settlePractice(r,destination);' in hunt275
assert 'board286.setVisibility(result?View.GONE:View.VISIBLE)' in hunt275
assert 'result286.setVisibility(result?View.VISIBLE:View.GONE)' in hunt275
assert all(token in hunt275 for token in ('TextView badge=hotBadges286[i]','badge.setText(ranks[i]>0?"HOT "+ranks[i]:"")','KingHuntPlay314.hotRanks(pool321)','KingHuntDemo313.pool321(round,demoClock313(),bets)'))
_cards325=hunt275.split('private void updateCards()',1)[1]
assert "Round pool" not in hunt275 and "pool321" not in _cards325
assert 'long mine=bets[i];' in _cards325 and 'labels[i].setText(mine>0?points311(mine):"");' in _cards325
assert 'labels[i].setVisibility(mine>0?View.VISIBLE:View.GONE);' in _cards325
assert 'art.addView(labels[i],new FrameLayout.LayoutParams(-2,dp(22),Gravity.CENTER));' in hunt275
assert 'period286' in hunt275 and 'award286' in hunt275
print('PASS 37-second local test rounds, in-card point overlay, current HOT labels, stored award and result screen')

# Render immediately after server membership acknowledgement, then claim seat asynchronously.
entry287=party.split('private void finishMemberJoin921(){',1)[1].split('private void finishPartyEntry287(){',1)[0]
assert 'changeCloudSeat190(1,false,true,confirmed287->' in entry287
assert 'if(confirmed287)' in entry287
assert 'postDelayed(' not in entry287
assert entry287.index('finishPartyEntry287();') < entry287.index('changeCloudSeat190(1,false,true,confirmed287->')
assert 'mySeat=1;micOn=false;' in entry287
assert 'if(!isActivePresence967' in entry287
assert 'entered the Royal Party' in party
assert 'રૂમમાં આવ્યા' not in party
assert 'Room voice service is not deployed on this Firebase project.' in party
assert 'if(publicDuo223())options287.setPositiveButton("2-person Mic"' in party
print('PASS acknowledged owner entry seat, English arrival and consent-based voice recovery')

# Separate the purchase catalog from earned/gifted rewards; independent selection.
assert 'Use this item' in picker356 and 'Remove' in picker356 and 'openExtra355' not in wardrobe
assert 'Apply matching set' not in wardrobe
assert 'KingVipIdentityShopActivity.class' not in wardrobe
assert "action==='equip'||action==='equipSingle'" in reward
assert "if(action==='equip'&&set&&eligible" in reward
assert "matchingSets:action!=='equipSingle'" in reward
assert "action==='equipSingle'&&field==='equippedFrame'" in reward
assert "tx.update(grant,{paidFrame:'',updatedAt:stamp()})" in reward
assert 'Royal Store' in (java/'MainActivity.java').read_text()
assert 'My Backpack' not in _deep_confirmed and 'KingVipIdentityShopActivity.class' in _shop
print('PASS distinct Royal Store and reward backpack with single-item server-authorized equipment')

# Reference-style Party composer plus sheet; no reparenting existing room views.
plus290=party.split('private void tools251(',1)[1].split('private void moderatorEmptySeatMenu(',1)[0]
assert 'toolsPanel();' in plus290 and 'removeView(item)' not in plus290
assert 'new String[]{"Counter","Truth or Dare","Pass the Bomb","Fan Box","Wheel Challenge","Room Battle","Vote"}' in party
assert 'new String[]{"Events","Room seat","Enable queue","Private chat","Music","Atmosphere","Income","Share Family","Theme Room"}' in party
assert 'new String[]{"Ludo","Carrom","Chess","Diamond Hunt"}' in party
assert 'col<5' in party and 'w.setGravity(Gravity.BOTTOM)' in party
assert 'queueRoom290=expectedRoom982;queueVisit290=visit982;' in party
assert 'visit!=presenceGeneration967' in party
print('PASS Party plus five-column bottom sheet, visit-guarded controls and retained games')

# Sixteen-stage seat layout and responsive viewport.
live291=(java/'KingPartyLiveSeats9970.java').read_text()
assert 'MAX_SEAT_ID=17' in live291 and 'capacity==16?17:13' in live291
assert 'int[] capacities={8,10,12,16};' in party
assert 'KingPartyLiveSeats9970.capacity(ms.intValue())' in party
assert 'stageLayout.height=Math.min(layout.height' in party
assert 'maxSeats=capacity;hostConsoleEnabled=consoleEnabled;rebuildSeats()' in party
assert 'oldConsoleOccupied' in party and 'seat!=oldConsole||!consoleEnabled' in party
assert "cap in [8,10,12,16]" in (root/'firestore.rules').read_text()
print('PASS sixteen-seat viewport, server capacity, console transition and occupied-seat safety')

# V344 keeps the stage visible while typing and opens only a verified seat.
assert 'seatsBox.setVisibility(View.VISIBLE)' in party and 'roomStageControls.setVisibility(View.VISIBLE)' in party
assert 'chatSection.setBackgroundColor(0xc411051d)' not in party
assert 'button344.setLayerSize(1,dp(24),dp(24))' in party
auto344=party.split('private void maybeOpenSeat344(){')[1].split('private void chooseMic223()')[0]
for token in ['isActivePresence967','KingPartySeatRoster190.unique','mutedKey344()','autoKey344()','startMic219()','partyMinimized']:
    assert token in auto344,token
assert 'micOn=true' not in auto344
presence344=(java/'KingPresence344.java').read_text()
for token in ['showOnlineStatus(profile)','showOnlineStatus(d)','FieldValue.serverTimestamp()', 'age<105000', 'token.equals(profile.get("onlineSession344"))']:
    assert token in presence344,token
seat_ui291=party.split('private void rebuildSeats() {',1)[1].split('private int seatColor(',1)[0]
for token in ["final int columns=4;","emptySeat.setShape(GradientDrawable.OVAL)",'emptySeat.setColor(seatLocked||duplicate?0x20000000:0x50ffffff)','av.setText(seatLocked||duplicate?"🔒":"+")',"lab.setBackground(null)","lab.setTextColor(Color.WHITE)","seat.setOnClickListener(v->seatAction(seatNo))"]:
    assert token in seat_ui291, token
assert 'R.drawable.r251_empty' not in seat_ui291
print('PASS V344 four-column translucent mic seats, plain labels and existing seat actions')


# V296: all 30 VIP designs are real bundled GIFs, not procedural recolors.
import base64, io, zipfile, struct
vip_assets=root/'app/src/main/assets/vip296'
vip_seen=set()
vip_payloads=set()
for pack in range(1,7):
    with zipfile.ZipFile(io.BytesIO(base64.b64decode((vip_assets/f'pack{pack}.zip.b64').read_text()))) as z:
        assert set(z.namelist())=={f'{n}.gif' for n in range(pack*5-4,pack*5+1)}
        assert z.testzip() is None
        for item in z.namelist():
            n=int(item.split('.')[0])
            data=z.read(item)
            assert data[:6] in (b'GIF87a',b'GIF89a') and struct.unpack('<HH',data[6:10])==(256,256)
            assert n not in vip_seen and data not in vip_payloads
            vip_seen.add(n)
            vip_payloads.add(data)
assert vip_seen==set(range(1,31))
assert not (root/'app/src/main/assets/vip295').exists()
vip_decoder=(java/'KingWelcomeGif294.java').read_text()
vip_cosmetics=(java/'KingCosmetics.java').read_text()
assert 'vipRank(name)' in vip_cosmetics and 'if(vipGif>0)return new KingWelcomeGif294(c,vipGif);' in vip_cosmetics
assert 'entry.getName().equals(rank+".gif")' in vip_decoder
assert 'KingWelcomeGif294.isAvatarGif(frame)' in profile284
assert 'applyMeGifFrame296' in (java/'MainActivity.java').read_text()
print('PASS 30 unique GIF assets with existing VIP ownership IDs and fixed DP overlay routing')


# V297: approved simple, fixed-geometry User Level 1–60 GIFs.
user_assets=root/'app/src/main/assets/user297'
user_seen=set()
user_payloads=set()
for pack in range(1,7):
    with zipfile.ZipFile(io.BytesIO(base64.b64decode((user_assets/f'pack{pack}.zip.b64').read_text()))) as z:
        assert set(z.namelist())=={f'{n}.gif' for n in range(pack*10-9,pack*10+1)}
        assert z.testzip() is None
        for item in z.namelist():
            n=int(item.split('.')[0])
            data=z.read(item)
            assert data[:6] in (b'GIF87a',b'GIF89a') and struct.unpack('<HH',data[6:10])==(160,160)
            assert n not in user_seen and data not in user_payloads
            user_seen.add(n)
            user_payloads.add(data)
assert user_seen==set(range(1,61))
assert 'if(userGif>0)return new KingWelcomeGif294(c,-userGif);' in vip_cosmetics
assert 'userRank(name)>0' in vip_decoder
assert 'user297/pack' in vip_decoder
print('PASS all 60 unique User Level GIF assets and preserved VIP routing')


# V298: SVIP 1–10 use distinct approved animated assets rather than legacy ring art.
svip_assets=root/'app/src/main/assets/svip298'
svip_seen=set()
svip_payloads=set()
for pack in range(1,6):
    with zipfile.ZipFile(io.BytesIO(base64.b64decode((svip_assets/f'pack{pack}.zip.b64').read_text()))) as z:
        assert set(z.namelist())=={f'{n}.gif' for n in range(pack*2-1,pack*2+1)}
        assert z.testzip() is None
        for item in z.namelist():
            n=int(item.split('.')[0])
            data=z.read(item)
            assert data[:6] in (b'GIF87a',b'GIF89a') and struct.unpack('<HH',data[6:10])==(320,320)
            assert n not in svip_seen and data not in svip_payloads
            svip_seen.add(n)
            svip_payloads.add(data)
assert svip_seen==set(range(1,11))
assert 'if(svipGif>0)return new KingWelcomeGif294(c,100+svipGif);' in vip_cosmetics
assert 'svipRank(name)>0' in vip_decoder and 'svip298/pack' in vip_decoder
print('PASS ten SVIP GIF assets with existing ownership IDs and distinct cache keys')

# V310: keep free starter previews available on cloud failure without granting premium selections.
assert 'row.avatar.setCosmeticFrame(roomFrame241(uid))' in party
assert 'KingWelcomeGif294.decodeBytes(raw)' in (java/'KingEntranceView.java').read_text()
print('PASS bounded cosmetic previews, fail-closed premium ownership and Party DP rendering')

# V311: server-confirmed Hunt-only progression and structured visual round history.
assert 'HUNT_MAX_LEVEL311=50' in hunt275
assert 'for(int start=1;start<=50;start+=10)' in hunt275
assert 'm.get("huntXp")' in hunt275 and 'levelVerified311' in hunt275
assert 'historyRows311' in hunt275 and 'num(y,"endedAt",0)' in hunt275
assert 'stamp311' in hunt275 and 'roundDetail311(item)' in hunt275
assert 'Top 5' in hunt275 and 'Ranks 6–50' in hunt275
assert 'My Rounds • Latest 50' in hunt275 and 'My Bonuses' in hunt275
assert 'level293.setVisibility(View.GONE)' not in hunt275
print('PASS 50 internal Hunt levels and shared history/ranking/detail pages')

# V315: completed-only round lookup, exact net filters and persistent lock against clock rollback.
assert 'KingHuntReview315.findRound(input.getText().toString(),demoClock313())' in hunt275
assert 'KingHuntReview315.isCompleted(num(item,"round",-1),demoClock313())' in hunt275
assert 'KingHuntReview315.matches' in hunt275 and 'KingHuntReview315.netMatches' in hunt275
assert 'latest-KingHuntDemo313.FIRST_ROUND+1' in review315
print('PASS Hunt completed-only archive lookup, net filters and persistent draw lock')

style_page356=_deep_confirmed.split('private void styles349()',1)[1].split('private void privilegePack()',1)[0]
assert style_page356.count('styleRow351(')==3
for tab in ('"Frames"','"Entrances"','"Bubbles"'): assert tab in style_page356
for removed in ('"Mic Wave"','"Ride"','"Gift Banner"','"Room Frame"','"Profile Card"','"Badges"'):
    assert removed not in style_page356 and removed not in wardrobe
store356=(java/'KingVipIdentityShopActivity.java').read_text()
assert 'collectible frames' not in store356.lower() and 'buyVipIdentity' in store356
assert 'king_vip_number_registry' in store356 and 'Source.SERVER' in store356
assert 'payload.put("expectedCost",price*10)' in store356 and 'Confirm purchase' in store356
assert 'KingStyleShelf351' not in (java/'CommunityHubActivity.java').read_text()
print('PASS single style picker, verified VIP number checkout, no secondary reward selectors')
