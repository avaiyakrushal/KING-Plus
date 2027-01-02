import base64, json, hashlib, pathlib
root=pathlib.Path(__file__).resolve().parents[1]
p=root/'app/src/main/assets/svipentry301'
c=json.loads((p/'catalog.json').read_text())
assert len(c['effects'])==10
for i,e in enumerate(c['effects'],1):
    assert e['rewardKey']==f'SVIP Arrival {i}'
    data=base64.b64decode((p/e['filename']).read_bytes(),validate=True)
    assert data[:6] in (b'GIF87a',b'GIF89a') and hashlib.sha256(data).hexdigest()==e['sha256']
    assert int.from_bytes(data[6:8],'little')==c['width'] and int.from_bytes(data[8:10],'little')==c['height']
j=(root/'app/src/main/java/com/kingplus/social/KingEntranceView.java').read_text()
assert 'svipentry301/%02d.gif.b64' in j and 'KingCosmetics.svipItem(key,"Arrival")' in j
assert 'vipentry299/%02d.gif.b64' in j
print('SVIP 1–10 source asset checks passed')
