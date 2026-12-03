# TestLab Shop – Cvičenie 08: Appium a Android

Kompletný **Java 21 + Maven + JUnit 5 + Appium** projekt k prezentácii
`08_Appium_Android_I.pptx`. Test pracuje so skutočným natívnym Android klientom
TestLab Shop a jeho existujúcim PHP/MariaDB backendom.

## Čo je v balíku

| Časť | Úloha |
|---|---|
| `pom.xml`, `src/test/` | Maven projekt automatizovaných mobilných testov pre IntelliJ IDEA |
| `config/test.properties` | Predvolené adresy, UDID, APK, účet a očakávaný produkt |
| `config/test.local.properties.example` | Vzor osobnej konfigurácie |
| `apps/` | Miesto pre debug APK, ktoré si zostavíš |
| `inspector/capabilities.json` | Capabilities pre desktop Inspector a už nainštalovanú aplikáciu |

**Balík neobsahuje zdroje Android aplikácie, ani zostavené APK.** Android SDK,
emulátor, Node, Appium ani PHP/MariaDB nie sú pribalené. Použi svoj existujúci
funkčný backend z predchádzajúcich cvičení. Pri prvom spustení treba zostaviť
debug APK podľa návodu.

## Čo overuje hlavný test

Trieda `sk.testlab.cvicenie08.MobileLoginCatalogTest` vykoná jeden samostatný scenár:

1. Skontroluje existenciu APK a dostupnosť Appium `/status`.
2. Vytvorí reláciu pre explicitné `device.udid` a resetuje lokálne dáta aplikácie.
3. V aplikácii otvorí Server, nastaví `app.base.url` a otestuje spojenie zo zariadenia.
4. Prihlási testovací účet cez natívne polia.
5. Overí e-mail a neprázdny pracovný priestor na obrazovke Účet.
6. V katalógu vyhľadá SKU a overí názov produktu aj cenu v centoch.
7. Uloží screenshot, odhlási účet cez aplikáciu a ukončí Appium session.

Predvolené očakávanie je **KB-001 / Mechanická klávesnica / 3490 centov**.
Zdrojom očakávania sú pôvodné dáta TestLab Shop, nie hodnota načítaná z testovaného GUI.
Pri overovaní ceny sa nepoužíva `double` ani čakanie na „správnu cenu“.

Test nevytvára objednávku. Prezentácia 08 pokrýva prvé mobilné GUI overenie;
mobilná objednávka a nezávislé overovanie backendu patria do cvičenia 09.

## Najkratší postup po jednorazovej inštalácii

1. Spusti MariaDB a PHP TestLab Shop. Na PC má fungovať katalóg a prihlásenie.
2. V Android Studio spusti emulátor API 35 a zostav debug aplikáciu.
3. Skopíruj `android-app/TestLabShopAndroid/app/build/outputs/apk/debug/app-debug.apk`
   do `apps/testlab-shop-debug.apk`.
4. Skontroluj `adb devices -l`; príslušné UDID nastav v konfigurácii.
5. Spusti `start-appium.cmd` a nechaj jeho okno otvorené.
6. V IntelliJ otvor koreňový `pom.xml`, vyber JDK 21 a spusti `MobileLoginCatalogTest`.

Maven Wrapper pri prvom spustení stiahne pripnutý Maven. Stále potrebuje JDK 21
a internet na závislosti. Pri spustení priamo v IntelliJ nastav aj Working directory
na tento koreňový priečinok.

## Tri adresy, ktoré treba rozlíšiť

| Komunikácia | Lokálny príklad |
|---|---|
| PC prehliadač používa PHP | `http://127.0.0.1:8080/` |
| Android emulátor používa PHP na PC | `http://10.0.2.2:8080/` |
| Java test/Inspector používa Appium na PC | `http://127.0.0.1:4723/` |

`appium.url` a `app.base.url` predstavujú rôzne služby. Do `app.base.url` zadávaj
koreň webovej aplikácie, prípadne jej podpriečinok, nie `api/index.php?route=...`.
Alias `10.0.2.2` platí pre štandardný Android emulátor. [Oficiálne vysvetlenie adries](https://developer.android.com/studio/run/emulator-networking-address).

## Pripnuté verzie

| Komponent | Verzia |
|---|---:|
| JDK pre testy | 21 |
| Maven / Maven Wrapper | 3.9.9 / 3.3.4 |
| JUnit Jupiter / Platform | 5.12.2 / 1.12.2 |
| Appium Java Client | 10.1.1 |
| Selenium, všetky moduly cez BOM | 4.49.0 |
| Node.js odporúčaný návodom | 24.22.3 LTS |
| Appium server | 3.9.1 |
| UiAutomator2 driver | 8.7.3 |
| Android emulátor pre cvičenie | API 35 |

Kombinácia Java client/Selenium zodpovedá [oficiálnej kompatibilite](https://github.com/appium/java-client#compatibility-matrix).
Appium server a UiAutomator2 treba inštalovať s uvedenými verziami. Novšie hlavné
vetvy majú vlastné požiadavky; návod zámerne nepoužíva nefixované `latest`.

```powershell
npm.cmd install -g appium@3.9.1
appium.cmd driver install --source=npm appium-uiautomator2-driver@8.7.3
appium.cmd driver doctor uiautomator2
appium.cmd --address 127.0.0.1 --port 4723 --log-level info
```

Android aplikácia si zachováva svoj pôvodný Gradle projekt a jazykový cieľ Java 17.
Samostatný Maven projekt testov používa Javu 21. Detailné verzie a oficiálne odkazy
sú v [ZDROJE.md](docs/ZDROJE.md).

## Konfigurácia bez úprav zdrojového kódu

Skopíruj `config/test.local.properties.example` ako `config/test.local.properties`.
Odkomentuj iba položky, ktoré potrebuješ zmeniť. Súbor je v `.gitignore`.

Poradie výberu: systémové `-D` → premenné prostredia → lokálny súbor → predvolené hodnoty.

| Properties kľúč | Premenná prostredia |
|---|---|
| `appium.url` | `APPIUM_URL` |
| `device.udid` | `DEVICE_UDID` |
| `app.path` | `APK_PATH` |
| `app.base.url` | `APP_BASE_URL` |
| `test.email` | `TEST_EMAIL` |
| `test.password` | `TEST_PASSWORD` |
| `timeout.seconds` | `TIMEOUT_SECONDS` |
| `product.sku` | `PRODUCT_SKU` |
| `product.name` | `PRODUCT_NAME` |
| `product.price.cents` | `PRODUCT_PRICE_CENTS` |

V `.properties` používaj UTF-8 a pre Windows cesty lomky `/`. Heslo sa číta bez
odstránenia okrajových medzier. Účet si môžeš pripraviť v pôvodnom PHP projekte cez
`php bin/fixtures.php create` a použiť vrátené výučbové prihlasovacie údaje.

Používaj fiktívne účty. Vlastné heslo dávaj do lokálneho súboru alebo `TEST_PASSWORD`,
nie do argumentu `-Dtest.password`, ktorý môže zostať v procesoch a reportoch.
Naše textové artefakty redigujú heslo a tokeny; externé logy Appium, screenshoty
a reporty tretích strán nie sú všeobecným mechanizmom anonymizácie.

## Stav, čakanie a ukončenie

`noReset=false` spolu s `fullReset=false` požaduje vyčistenie lokálnych dát aplikácie
pri príprave relácie. Používaj výučbový emulátor: zanikne lokálne prihlásenie, košík
a uložené nastavenie servera. Test potom nastaví požadovaný backend z konfigurácie.
Tým sa nemení MariaDB a neodvolávajú sa staršie serverové tokeny.

Aktuálny token sa odvolá potvrdeným odhlásením cez aplikáciu. `driver.quit()`
uzatvára automatizačnú reláciu. Ak odhlásenie zlyhá po inak úspešnom teste,
celý beh skončí chybou upratania. Pri existujúcom zlyhaní sa zachová pôvodná príčina.

Používame explicitné čakania, nulový implicitný timeout, resource IDs a ohraničené
posúvanie natívneho obsahu. Zdroj `pages/` je spoločná obslužná vrstva; vlastný
scenár a jeho assertions zostávajú v `MobileLoginCatalogTest`.

## Výstupy a kontroly

`target/surefire-reports/` obsahuje JUnit reporty. Každý mobilný beh má samostatný
adresár `target/artifacts/run-<čas>-<uuid>/`:

- `run.json` so stavom a konfiguráciou bez hesla;
- `screenshot-success.png` po úspešných assertions;
- pri zlyhaní `diagnostics.txt` a podľa dostupnosti session screenshot a redigovaný `page-source.xml`;
- `cleanup.txt`, ak nastal problém pri odhlásení alebo ukončení.

Príkaz na kontrolu samotnej kompilácie:

```powershell
.\mvnw.cmd test-compile
```

Pomocné kontroly parsera cien, konfigurácie a redakcie artefaktov:

```powershell
.\mvnw.cmd -Poffline-checks test
```

Tento profil potrebuje pri prvom spustení stiahnuť Maven závislosti. Označenie
„offline“ znamená bez mobilného zariadenia a backendu, nie Maven režim `-o`.
Predvolený `mvnw.cmd test` spúšťa skutočný mobilný test a pri chýbajúcom APK zlyhá.

Presné výsledky overenia balíka aj neoverené časti sú v [OVERENIE.md](docs/OVERENIE.md).
Živý Android/Appium beh sa musí vykonať na pracovisku s pripraveným SDK a emulátorom.

## Výučbové podklady

- [Priebeh hodiny na 45/50 minút](docs/PRIEBEH_CVICENIA.md)
- [Zadanie pre študenta](exercises/ZADANIE_PRE_STUDENTA.md)
- [Riešenie pre vyučujúceho](docs/RIESENIE_PRE_VYUCUJUCEHO.md)
- [Riešenie problémov](docs/RIESENIE_PROBLEMOV.md)
- [Oficiálne zdroje](docs/ZDROJE.md)

Pôvodné podklady v `android-app/TestLabShopAndroid/docs/` opisujú Android klienta
a jeho pôvodné overenie. Aktuálny návod pre cvičenie 08 je v nadradenom `docs/`.
