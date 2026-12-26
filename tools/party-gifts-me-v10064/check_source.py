from pathlib import Path
import re,json,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[2]
java=root/'app/src/main/java/com/kingplus/social'
p=(java/'PartyActivity.java').read_text();me=(java/'MainActivity.java').read_text()
assert int(re.search(r'versionCode\s+(\d+)',(root/'app/build.gradle').read_text()).group(1)) >= 343
assert 'KingGiftPurchase10064.send(this,sendingRoom' in p
assert 'if(isFinishing()){\n' in p and 'clearVoiceRejoin9957();' in p
assert 'R.layout.king_me_identity_10064' in me and 'meIdentityListener10064.remove()' in me
assert 'R.layout.king_party_gift_header_10064' in p
assert 'R.layout.king_party_mic_seat_10064' in p
# V290 replaced the old method-reference array with a bottom-sheet router.
assert 'tools251(stageControls,coverFrame)' in p
entry=p.split('private void tools251(',1)[1].split('private void moderatorEmptySeatMenu(',1)[0]
assert 'toolsPanel();' in entry
sheet=p.split('private void toolsPanel()',1)[1].split('private void runPlayCenter(',1)[0]
assert 'label->runRoomTool(label)' in sheet
assert 'if("Events".equals(label))activityCenterPanel("Events");' in sheet
assert 'else if("Music".equals(label))musicPanel();' in sheet
assert 'if("Pick Me!".equals(name)&&pickMode347()){pick347();return;}' in p
assert 'roomLevelLabel=pill("Room",0x44000000,this::roomRankingDialog)' in p
assert p.index('roomRoot.addView(badges') < p.index('stage251.addView(seatsBox') < p.index('roomRoot.addView(stage251')
assert 'stageControls.addView(voiceStatus10065' in p and 'stageControls.addView(hostConsoleContainer' in p
assert 'popup.showAsDropDown(anchor' in p and 'seatMenuCurrent182(room,actor,visit,no,null)' in p
assert 'Room shortcuts' not in p
assert 'paidGiftEvent10064(event)' in p
assert 'profileWalletCoins.setText("◈ "+creditLabel10067)' in me
for name in ['king_me_identity_10064.xml','king_party_gift_header_10064.xml','king_gift_history.xml','king_party_mic_seat_10064.xml','king_party_host_action_10064.xml']:
 ET.parse(root/'app/src/main/res/layout'/name)
catalog=(java/'KingGiftCatalog10064.java').read_text()
server=(root/'functions/gift-catalog.js').read_text()
names=json.loads('['+re.search(r'NAMES = \{(.*?)\};',catalog).group(1)+']')
costs=json.loads('['+re.search(r'COSTS = \{(.*?)\};',catalog).group(1)+']')
assert len(names)==len(costs)==64
for name in names:assert "'"+name+"'" in server
assert (root/'functions/room-gift-service.js').exists()
assert 'No pending gift.' in (java/'KingGiftPurchase10064.java').read_text()
grid=p.split('private void fillEmojiGrid610(',1)[1].split('private String[] stickerPack550(',1)[0]
assert grid.index('if(locked993){previewLockedAction993(emojiId993);return;}')<grid.index('sendLiveEmojiV530(')
assert 'cell.setOnLongClickListener(v->{onFavorite.accept(token);return true;});' in grid
emoji_send=p.split('private void sendLiveEmojiV530(',1)[1].split('private void showLiveEmojiEffectV530(',1)[0]
assert 'db.runTransaction(tx->' in emoji_send and 'KingPartyChat185.serverAllows(' in emoji_send
assert 'tx.set(message201,msg971);tx.set(reactionEvent183,ev971)' in emoji_send
confirmed,failed=emoji_send.split('}).addOnSuccessListener(v->{',1)[1].split('.addOnFailureListener',1)
assert 'if(!isActivePresence967(' in confirmed
assert 'if(origin==liveEmojiSheet&&origin.isShowing())origin.dismiss();' in confirmed
assert 'dismiss()' not in failed
filter_code=(java/'KingRoomGiftFilter.java').read_text()
android_filters=dict(re.findall(r'\("([^"]+)", "([a-z-]+)", 0x',filter_code))
server_filters=dict(re.findall(r"'([^']+)':'([a-z-]+)'",server.split('const partyFilters=',1)[1].split('});',1)[0]))
categories=json.loads('['+re.search(r'giftCategories = \{(.*?)\};',p,re.DOTALL).group(1)+']')
assert set(android_filters)=={name for name,category in zip(names,categories) if category=='Filters'}
assert android_filters==server_filters and len(android_filters)==6
assert 'DURATION_MS = 30_000L' in filter_code and 'PARTY_FILTER_DURATION_MS=30_000' in server
purchase=(java/'KingGiftPurchase10064.java').read_text()
assert 'roomFilter?"sendRoomFilterGift":"sendRoomGift"' in purchase
assert 'if(!filter)showGiftEffect' in p
observer=p.split('private boolean observeRoomGiftFilter(',1)[1].split('private void displayConfirmedGift9942(',1)[0]
assert 'isFromCache()' in observer and 'hasPendingWrites()' in observer and 'paidGiftEvent10064(event)' in observer
assert 'effect.canRender(session,elapsed)' in p and 'effect.recipientUid' in p
print('PASS v10.0.64 source, XML integration, shared catalog, durable retry and lifecycle wiring')
print('PASS live Emoji selects only close their own palette after confirmation; locked, failed and favorite paths remain open')
print('PASS Party Filters share the server catalog and render only after a verified paid event for the target visit')

emoji_receiver=p.split('private void playRoomReaction(',1)[1].split('private long roomEffectNow()',1)[0]
assert 'event.getMetadata().isFromCache()||event.getMetadata().hasPendingWrites()' in emoji_receiver
assert emoji_receiver.index('if(showLiveEmojiEffect560(') < emoji_receiver.index('KingPartyReaction183.remember(')
assert 'seenLiveEmojiEventsV530.contains(id)' in emoji_receiver
assert 'playConfirmedReaction183(event.getId()' in emoji_receiver
assert 'playConfirmedReaction183(reactionEvent183.getId()' in p
assert 'actor.equals(viewer)' not in emoji_receiver
assert 'roomEffectClock.recentReaction(' in emoji_receiver
assert 'roomEffectClock.observe(' in p and 'recoverRecentGifts9942();' in p
assert 'private boolean matchesGiftCategory(int index)' in p
assert 'index>=64&&giftVipRequired[index]==0' in p
assert 'new GiftBurstView(this,giftNames[index],giftIcons[index]' in p
print('PASS foreground Emoji confirmations and Gift previews use the same visit-safe room effects')

burst=(root/'app/src/main/java/com/kingplus/social/GiftBurstView.java').read_text()
assert 'progress>=1f&&!drewVisibleFrame' in burst
assert burst.index('progress>=1f&&!drewVisibleFrame') < burst.index('if(done!=null)')
assert 'SystemClock.uptimeMillis()' in burst and 'postInvalidateOnAnimation()' in burst
print('PASS Room gift receipt waits for the animation to draw a visible frame')
