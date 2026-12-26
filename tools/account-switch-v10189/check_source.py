from pathlib import Path
root=Path(__file__).resolve().parents[2]
java=root/'app/src/main/java/com/kingplus/social'
flow=(java/'KingDeepFlowActivity.java').read_text()
main=(java/'MainActivity.java').read_text()
exit=(java/'KingAccountExit189.java').read_text()
assert 'accountExitRows189();' in flow.split('private void settings(){',1)[1].split('private void accountExitRows189(){',1)[0]
assert 'accountExitRows189();' in flow.split('private void settingsAccount(){',1)[1].split('private void loginDevices940()',1)[0]
assert '"Switch Account"' in flow and '"Log out"' in flow
assert 'KingAccountExit189.confirm(this,true)' in flow and 'KingAccountExit189.confirm(this,false)' in flow
assert 'KingAccountExit189.confirm(this,true)' in main and 'KingAccountExit189.confirm(this,false)' in main
assert '.setNegativeButton("Cancel",null)' in exit
assert 'java.util.Objects.equals(expected,uid(auth))' in exit
assert 'auth.signOut()' in exit and '.signOut();' in exit
assert 'FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK' in exit
assert '.putExtra("forceLogin",true)' in exit
assert '.remove("name").remove("login_provider").remove("pendingRoomInvite959")' in exit
assert '.clear()' not in exit and 'auth.getCurrentUser().delete' not in exit and 'revokeAccess(' not in exit
assert '.collection("devices").document(task.getResult()).delete()' in exit
assert 'handler.postDelayed(finish,1800)' in exit
assert 'googleSignInClient.signOut().addOnCompleteListener' in main
print('Account switch and logout: 14 source checks passed')
