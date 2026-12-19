from pathlib import Path
s=Path('app/src/main/java/com/kingplus/social/MainActivity.java').read_text()
p=Path('app/src/main/java/com/kingplus/social/KingProfilePhoto10067.java').read_text()
r=Path('storage.rules').read_text()
f=s.split('private void uploadProfilePhoto868(Uri uri){',1)[1].split('private void showPosts()',1)[0]
assert 'KingNetwork.online' not in f
assert 'prepareMePhoto10156' in f and 'owner10067.getIdToken(refreshed)' in f
assert '!refreshed&&code==com.google.firebase.storage.StorageException.ERROR_NOT_AUTHENTICATED' in f
assert 'pendingPhotoUrl10157!=null)commitPreparedPhoto10157' in f
assert 'batch.commit().addOnSuccessListener' in f
assert f.index('batch.commit().addOnSuccessListener')<f.index('.putString("profile_photo_cloud",url)')
assert 'photoAttemptActive10157' in f and 'Old photo kept' in f
assert 'request.auth.uid == ownerUid' in r
assert 'application/octet-stream' in p
assert 'setOnClickListener(v->retryProfilePhoto10157())' in s
print('ME photo retry source checks PASS')
