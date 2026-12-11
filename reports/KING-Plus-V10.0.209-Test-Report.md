# KING Plus V10.0.209 પરીક્ષણ રિપોર્ટ

11 ડિસેમ્બર 2026 · Android · Version Code 488 · Test APK

બ્રાન્ચ `work/king-bolohi-parity-start` પર આપેલો છેલ્લો સોર્સ `a44512b4bedd29de8120d2a2427d7512c22413d2` ચકાસ્યો. અંતિમ APK અને સંપૂર્ણ Source ZIP બંને commit `e5d7072001bb38f206a56d44e84b898bc01f31e8` પરથી બન્યાં. વર્ઝન નામ `10.0.209-party-music-session` છે.

## બિલ્ડ અને સહી

અગાઉ APK assembly વખતે Maven Centralએ HTTP 429 આપ્યું હતું. Googleનું Maven Central mirror ઉમેર્યા પછી બ્રાન્ચ બિલ્ડ અને PR બંને સફળ થયાં. Release signing માટે જરૂરી ચાર GitHub સેટિંગનો એકસાથે ચેક કર્યો. સંપૂર્ણ સેટ ઉપલબ્ધ ન હોવાથી CI test key વડે સહી કરેલી APK આપી છે. ડાઉનલોડ કરેલી APKની v2 સહી, signing certificate અને આખા પેકેજનો digest ચકાસ્યો. Source ZIPમાં Git commit ઓળખ અને ZIP integrity પણ ચકાસી.

| ફાઇલ | કદ | SHA-256 |
|---|---:|---|
| KING-Plus-V10.0.209-Test.apk | 137,796,685 bytes | `d2870cb5bb0cede36d564b4a07f1485418b0bedea04dabf3db4e6db53ce3d2c4` |
| KING-Plus-V10.0.209-Source.zip | 33,261,693 bytes | `012fee571fed2bd7e2cc59602dc17ccb445be041fb076b3057b2e0a834a11569` |

## તપાસનાં પરિણામ

| વિષય | ચકાસાયેલું પરિણામ |
|---|---|
| Android 16 | API 36 emulator પર QA buildનાં 16 instrumentation testsનું સ્યુટ સફળ. Profile navigation, edit, account controls, avatar crop, Party composer, seat reaction, gift picker અને backgrounds સામેલ હતાં. |
| Animated GIF emoji | આપેલી APKમાંથી 200 અલગ GIF ડિકોડ થઈ અને દરેકમાં ફ્રેમ બદલાતી મળી. Crown Chameleon અને Sapphire Rose Angel મૂળ ID 200 અને 201 પર 9 ફ્રેમ સાથે જાળવ્યાં. બાકીની 198 GIFમાં 16 ફ્રેમ છે. Android ટેસ્ટે seat પર reaction અને 200 emojiની preview sheets પણ ચકાસી. |
| Gifts અને diamonds | All કેટેગરીમાં 150 અલગ gift names અને તેમની artwork resources ચકાસાઈ. અલગ VIP Night કેટેગરીમાં 12 એન્ટ્રી છે. સમગ્ર કેટલોગમાં 64 paid અને 98 free એન્ટ્રી છે. તમામ 64 paid rates સર્વર સાથે સમાન છે. Gift સંબંધિત 32 unit tests પાસ. Production ખાતામાંથી ડાયમંડ ખર્ચ્યા નથી. |
| 16 live backgrounds | Android 16 પર Party Room વાપરે છે તે જ royal-stage renderingમાં દરેક પસંદ કરી શકાય તેવી themeની બે ફ્રેમ સરખાવી. તમામ 16માં ફ્રેમ બદલાઈ. ઉપરાંત 18 city patterns માટે distinct rendering અને cycling ટેસ્ટ સફળ. Royal poster pickerનાં 12 સ્થિર WebP અલગથી ડિકોડ કર્યાં. |
| Mic, seat, mute અને kick | Mic consent, queue, reconnect, seat occupancy, seat ownership અને moderator eligibilityના નિયમોના ટેસ્ટ સફળ. Firestoreએ host/co-host mute મંજૂર કર્યું અને બીજા સભ્યનું mic દૂરસ્થ ચાલુ કરવું અટકાવ્યું. બે ફોન પર mic capture, speaker output, seat lock, mute અને kickના સંપૂર્ણ UI પ્રવાહની ચકાસણી બાકી છે. |
| બે યુઝરની live connectivity | Firestore emulator પર અલગ host અને member ખાતાં વડે 200 reactionની send/read ચકાસણી સફળ. અલગ ખાતા પર profile photo URLનો ફેરફાર પણ દેખાયો. Actual internet RTC અને બે વાસ્તવિક ફોનનું પરિણામ બાકી છે. |
| Profile photo અને VIP | Android પર photo orientation અને circular crop ચકાસાયા. Firestore emulator પર photo URLનું private/public update અને બીજા ખાતામાં દેખાવ ચકાસાયા. VIP લેવલની પરવાનગી અને અયોગ્ય self-update અટકાવવાનું ચકાસાયું. Vivoની galleryમાંથી production ખાતા પર અંતિમ photo upload બાકી છે. |
| Chat box | Android પર composerથી emoji અને gift sheets ખૂલે છે અને પસંદ કરેલી reaction seat પર આવે છે. Chat safety અને session checks પસાર થયા. Vivoના keyboard ઉપર લખવાનું box યોગ્ય જગ્યાએ રહે છે તેની વાસ્તવિક ફોન પર ચકાસણી બાકી છે. |
| Backend | GitHub પર 266 backend unit tests પાસ, શૂન્ય નિષ્ફળ અને શૂન્ય skipped. Firestore emulator suites અને concurrent game transactions પણ પાસ. |
| Music player અને song upload | Firestore અને Storage emulator પર hostએ WAV ગીત અપલોડ કર્યું. બીજા ખાતાએ playlistમાં એ જ URL જોયું અને ડાઉનલોડ થયેલી ફાઇલના તમામ bytes મૂળ સાથે સરખા હતા. Android listenerની જેમ server confirmation મેળવીને play અને pause બંને બદલાવ બીજા ખાતા પર નોંધાયા. વાસ્તવિક ફોનના speaker પર ગીત સાંભળવાનો ટેસ્ટ બાકી છે. |

## Production Firebase

જૂના auditમાં ત્રણ અમાન્ય emoji ID અને બંધ રૂમની reaction મંજૂર થતી હતી. સક્રિય નિયમોની સમીક્ષા કરીને જરૂરી ફેરફારોનો અલગ patch બનાવ્યો. અપેક્ષિત મૂળ અને સુધારેલા નિયમો માટે digest ચકાસ્યો. અલગ emulator પર સુધારો ચલાવ્યા પછી જ productionમાં લાગુ કર્યો. પછી સક્રિય નિયમો ફરી વાંચીને અપેક્ષિત સામગ્રી સાથે સરખાવ્યા. 408 ચકાસણીઓ પાસ થઈ અને કોઈ પરિણામ અપેક્ષા બહાર આવ્યું નહીં. તેમાં 200 sends, 200 reads, ત્રણ અમાન્ય ID, બહારના યુઝરની પરવાનગી, સંગીતના નિયંત્રણો અને બંધ રૂમ આવરી લીધાં. આ audit Firestoreના Party reaction અને music access સુધી મર્યાદિત હતો.

## રિલીઝ પહેલાં બાકી રહેલું

બે વાસ્તવિક Android ફોન જોડાયેલા નહોતા. એક જ રૂમમાં બે લોકોનો બંને દિશામાં અવાજ, speaker routing, disconnect/rejoin, moderatorનાં બટનોનો સામેના ફોન પર અસર, ગીત ખરેખર સંભળાવું, ફોનની galleryમાંથી profile photo અપલોડ અને keyboard સાથે chat boxની સ્થિતિની પુષ્ટિ બાકી છે. Android 16નું automated suite આખી appના દરેક પેજ અને દરેક વાસ્તવિક સેવા માટેનું પરીક્ષણ આવરી લેતું નથી.

## પુરાવા

- [મુખ્ય સફળ બિલ્ડ](https://github.com/avaiyakrushal/KING-Plus/actions/runs/48794581064)
- [સફળ PR બિલ્ડ](https://github.com/avaiyakrushal/KING-Plus/actions/runs/48794588139)
- [સુધારેલો Firebase audit અને deployment](https://github.com/avaiyakrushal/KING-Plus/actions/runs/48794238736)
- [અગાઉનો Firebase audit](https://github.com/avaiyakrushal/KING-Plus/actions/runs/48744148369)
- [અંતિમ સોર્સ commit](https://github.com/avaiyakrushal/KING-Plus/commit/e5d7072001bb38f206a56d44e84b898bc01f31e8)
- [ગીત અપલોડ અને બે ખાતાનો play/pause ટેસ્ટ](https://github.com/avaiyakrushal/KING-Plus/actions/runs/48797859934)
