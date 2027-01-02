from pathlib import Path

root = Path(__file__).resolve().parents[2]
main = (root / 'app/src/main/java/com/kingplus/social/MainActivity.java').read_text()
gradle = (root / 'app/build.gradle').read_text()
workflow = (root / '.github/workflows/kingplus-android-verification.yml').read_text()

assert 'profileField10043("bio","")' in main
assert 'profileField10043("tags","")' in main
assert 'profileInputV600(body,"Bio",profileField10043("bio",""))' in main
assert 'profileInputV600(body,"Labels",profileField10043("tags",""))' in main
assert 'e.setHint("Bio".equals(label)?' in main
assert 'Add interests such as music or games' in main
assert 'e.setHintTextColor(0xff999999)' in main
assert 'update10036.put("bio",bioValue)' in main and 'update10036.put("tags",tagValue)' in main
assert 'tools/me-profile-parity-*/check_source.py' in workflow
sync = main.split('private void syncPublicProfile()', 1)[1].split('final String nameForRefresh', 1)[0]
assert 'String bio = profileField10043("bio","")' in sync and 'String tags = profileField10043("tags","")' in sync
restore = main.split('FirebaseUser signedInUser = firebaseAuth.getCurrentUser();', 1)[1]
assert restore.index('clearCrossAccountIdentity931(signedInUser.getUid())') < restore.index('putString("firebase_uid", signedInUser.getUid())')
print('PASS: Me profile editor starts blank instead of saving example bio/interests as account data')
