# Wyniki lokalne

## C20 • kandydat 0.10.0-dev (11)

Regresja 108/108 Android debug na API 36 PASS (151,845 s), 26 JVM debug i 3 JVM pairing PASS. Dwa nowe testy Android family z lokalnymi usługami opisano w C19. Testy reguł w pakiecie test-pairing.ps1 PASS. APK internetowa ma zgodny identyfikator i podpis 0.9. SHA-256 30259487CA93D738873B564C2619AD1A5517ACFBAE74651D4F8A7B6A6135EFC7. Aktualizacja z 0.9 na 0.10 na TEGDB16 PASS. Oba uruchomienia pokazały tę samą fikcyjną rodzinę i dziecko. Test lokalnej rodziny na AVD, bez publikowania jej w chmurze. Fizyczna próba przez Internet od formularza do dostępu na telefonie dziecka NOT RUN. Nie utworzono dodatkowego projektu ani danych rodziny na Spark.

C19. CloudFamilyTest rozszerzony o kolejne pobrania celu i zdarzenia z zachowaniem historii oraz konflikt dwóch zmian PASS (9,79 s). CloudWizardTest po zamknięciu komunikatu systemowego AVD o braku odpowiedzi interfejsu PASS (12,385 s). Pierwsza próba zatrzymała się na zasłoniętym ekranie. Android API 36 + emulatory Auth i Firestore. Test używa ekranu logowania, formularza i zatwierdzenia, potem wywołuje model rodzica i klienta dziecka. Dziecko rozpoczyna zadanie, dane rodziny i powiązanie zgodne z urządzeniem. Próby na Spark bez zapisu rodziny. Odczyt rodzica 404 (pusto), z maską pól 404, bez tożsamości 403. Weryfikacja braku rozliczeń i wdrożenie reguł PASS.

C18. assembleFamily i assembleFamilyAndroidTest w konfiguracji emulatora 0.10.0 (11) PASS. Weryfikacja Spark i wyłączonych rozliczeń PASS. Nie zajęto pustego miejsca na rodzinę testową.

C17. CloudFamilyTest na TEGDB16 z emulatorami Auth i Firestore PASS. Utworzenie z potwierdzeniem odczytu, ponowne otwarcie w pustej bazie, identyczność danych łącznie z komentarzem i 5 pkt, odmowa drugiego utworzenia i zapisu ze starej rewizji, izolacja od dziecka. W pierwszej próbie adapter ADB zatrzymał się na dodatkowym znaku CR, poprawiono odczyt nazwy AVD.

C16. test-pairing.ps1 PASS po poprawieniu błędu składni w pierwszej wersji reguł. Rodzina wyłącznie w family/current. Zakaz odczytu przez dziecko i innego właściciela, zmiany UUID, cofnięcia lub przeskoku wersji, usunięcia i zmiany istniejących wpisów księgi.

## C15 • koniec regresji

Debug Android 36 na izolowanym TEGQR9 108/108 PASS w 91,275 s po rozdzieleniu zasobów offline i family. W tym 17 NavigationTest i 10 ProfileRemovalTest. Łącznie 29 testów JVM, 108 Android debug i 4 Android family w dwóch seriach, bez doliczania powtórzeń. Dodatkowo pakiet lokalnych emulatorów Firebase PASS. Testy family użyły jednego testowego projektu Spark, czas całej serii testów nie jest pomiarem parowania telefonów.

## C15 • Android 36 i Spark

1. Czysty start APK na AVD TEGQR9 pokazuje wybór założenia rodziny oraz skanera.
2. DeviceRestartTest.connect i disconnect PASS. Między nimi restart całego AVD i weryfikacja drzewa dostępności w działającej aplikacji. Po starcie tylko profil RestartTest z zadaniami i środkami. Pierwsza asercja tekstowa mylnie dopasowała słowo parent w opisie synchronizacji. Sprawdzenie etykiet na tym samym zrzucie PASS. Po cofnięciu połączenia odmowa, skaner i ponowienie, bez sald, zadań i widoków rodzica.
3. Podpis APK v2 PASS. Identyczne kopie w android/physical i folderze TEG - testy 0.9.0 QR na pulpicie. SHA-256 8C8008735A994227554601BF22EA92FE67132191A40D34050AE123D942542602. 26 JVM debug i 3 JVM pairing PASS.
4. Próby fizyczne oraz pełna ścieżka z aparatem i panelem zaproszeń rodzica NOT RUN. Żadne dane rodzin z 0.8.0 nie trafiły do Spark.

C14. Pakiet test-pairing.ps1 PASS z dodatkową grupą ograniczeń finansowych. Android API 36 DeviceFlowTest 2/2 PASS na Spark. Odtworzenie zaszyfrowanej sesji w nowym obiekcie, przyznanie 10 pkt przez rodzica, wymiana 3 pakietów po 2 pkt na 300 gr po zmianie kursu, odmowa zbyt wysokiej wypłaty, wpłata oczekująca, rezerwacja wypłaty i odłączenie. Niezależny odczyt potwierdził 3 wnioski w wyłączonym profilu testowym oraz brak rozliczeń.

C13. Android API 36, TEGQR9, app-family 0.9.0-dev (10). DeviceFlowTest 2/2 PASS w tym Spark przez Internet, 9,388 s dla zestawu. Izolacja projekcji, QR w pamięci ZXing, anulowanie, zużycie, odmowa drugiemu UID, odnowienie tokenu, zadanie START i SUBMIT, brak wypłaty przed decyzją, ponowna synchronizacja i odłączenie. Nie jest to pomiar czasu parowania telefonów.

C12. Testy JVM i pełen zestaw test-pairing.ps1 PASS. Odczyt zaproszenia przez rodzica dozwolony, przez dziecko zabroniony. Reguły wdrożone do jednego projektu Spark. Kompilacja warstwy FamilySync PASS.

C11. Spark, billingEnabled=false, Firestore Standard freeTier=true, europe-central2. Wdrożenie reguł i logowanie fikcyjnego rodzica PASS. Kompilacja assembleFamily z testowym klientem i testPairingUnitTest po pełnym przebudowaniu PASS. Pierwsza kompilacja przyrostowa zgłosiła brak InvitationQr w prototypie.

C10. Kompilacja assembleDebug, assembleFamily i testPairingUnitTest PASS. Pakiet test-pairing.ps1 PASS, 26 testów JVM i 20 grup emulatorów. Nowy tryb zaproszenia QR nie wymaga wpisywania imienia. Brak odbioru na urządzeniach.

## C9 — dostęp do danych i kolejka urządzeń

`test-pairing.ps1` PASS. Dodatkowe 3 grupy emulatorów Auth/Firestore. Dostęp dwóch urządzeń tego samego dziecka, izolacja rodzeństwa, zakaz zapisu salda i nagrody przez dziecko, wyłącznie własne polecenie, odmowa drugiego oczekującego zapisu, ponowienia i nieaktualnego widoku. Odłączenie jednego urządzenia nie blokuje drugiego. Wyłączenie dziecka odbiera dostęp obu.

## C8 — czas usługi

`pwsh -NoProfile -File scripts/test-pairing.ps1 -Jdk <JBR>` PASS po pozostawieniu Java 25 dla CLI Firebase. 26 JVM, 15 dotychczasowych grup i nowa kontrola czasu. Wymagany znacznik REQUEST_TIME, odrzucenie daty z klienta i zmiany czasu po zapisie. Po 300 sekundach od wystawienia reguła odmawia, anulowanie, zużycie, dwie równoczesne próby i wyłączenie konta objęte zestawem.

2027-01-02 00:12 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL (debug): PASS
- Argumenty formatów EN/PL (debug): PASS
- Klucze EN/PL (pairing): PASS
- Argumenty formatów EN/PL (pairing): PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- JVM ChildInvitationTest 4/4
- JVM DailyBalancesTest 3/3
- JVM FamilySnapshotTest 2/2
- JVM LoansTest 4/4
- JVM PeriodMathTest 5/5
- JVM ProgressTest 2/2
- JVM RateTest 3/3
- JVM SavingsTest 3/3
- Testy Android API 36: PASS
- Android ApprovalTest 2/2
- Android BackupTest 3/3
- Android BadgeTest 3/3
- Android CashTest 4/4
- Android CorrectionTest 4/4
- Android ExchangeTest 3/3
- Android FamilyQueueTest 2/2
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android InboxTest 4/4
- Android LoanLedgerTest 12/12
- Android NavigationTest 17/17
- Android PracticeLedgerTest 2/2
- Android ProfileRemovalTest 10/10
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android ReportTest 5/5
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 10/10
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.8.0-dev SHA-256 A255599A792A73B0BACA508ECE3E6D0629C4997F9E80D1CACE421771A6FAD812
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## B-03 — kontrola wersji 0.8.0-dev (9)

TEG 0.8.0-dev (9), lokalna beta rodzica do odbioru. [Instrukcja](TESTY_TELEFON.md) i [lista 20 scenariuszy](BETA_PARENT.md). Regresja 134/134 PASS (26 JVM, 108 Android API 36, w tym 17 NavigationTest i 10 ProfileRemovalTest). SQLite v24. Aktualizacja z 0.7.0 z istniejącą rodziną lokalną i starszą bazą demo PASS. Brak wejścia do demo. Przełączanie profili w rodzinie lokalnej zachowane. Usuwanie wyłącznie nieaktywnych profili bez historii wymaga potwierdzenia blokadą telefonu. Fizyczna próba 0.8.0 i odbiór właściciela NOT RUN. Lokalny pakiet poza Git `android/physical/TEG-0.8.0-dev-9-A255599A.apk`.

- DEC-039. Usunięcie chroni blokada ekranu w lokalnej symulacji ról. Brak blokady uniemożliwia usunięcie. Próba odmowy, anulowania i reaktywacji na AVD PASS. Po dopasowaniu narzędzia testowego do systemowego okna Androida 16 potwierdzenie blokadą ekranu, usunięcie pustego profilu i brak jego przywrócenia po restarcie aplikacji PASS.
- ProfileRemovalTest obejmuje stare kopie i migrację v23, przywracanie danych drugiego dziecka, odmowę po zmianie stanu, brak autoryzacji lub inną rolę, saldo, transfer z saldem końcowym zero, odrzucony wniosek, zadanie ze zdjęciem i komentarzem, błąd kopii, kolejność i niepowtarzalność identyfikatorów. 10/10 PASS.
- Próba B-01 na emulatorze API 36. W 0.7.0 zbudowano obie rodziny w UI. Instalacja 0.8.0 przez adb install -r, zachowanie danych rodziny, dzieci, polityki kopii, zdarzeń i wniosków oraz PRAGMA integrity_check PASS. Stary plik demonstracyjny nie jest otwierany przez nową wersję.
- Pierwszy lintDebug wykrył brak polskiego zasobu nazwy aplikacji. Po przywróceniu etykiety z 0.7.0 pełny przebieg PASS, 0 błędów i 3 ostrzeżenia ikon. scripts/prepare-device.ps1 PASS, podpis v2, zipalign, API 29+, w manifeście bety brak CAMERA i INTERNET. Weryfikacja fizyczna, uwierzytelnienie tożsamości w usłudze i integracja QR przez Internet NOT RUN.

## Poprzednie próby

Próby B-02a i B-02b poniżej dotyczą starszej implementacji sprzed DEC-039. Nowe kryterium wyklucza usuwanie kont z jakąkolwiek historią.

## B-02b — potwierdzenie

`assembleDebug assembleDebugAndroidTest testDebugUnitTest` PASS. Android API 36 NavigationTest#cancelledRemovalPreservesProfile i ProfileRemovalTest 6/6 PASS. Potwierdzenie blokadą telefonu na fizycznym urządzeniu NOT RUN.

## B-02a — magazyn i kopie

Gradle offline assembleDebug assembleDebugAndroidTest testDebugUnitTest PASS. API 36 ProfileRemovalTest 5/5, BackupTest 3/3, InboxTest 4/4 i ReportTest 5/5 PASS. Sprawdzono odmowę dla innych ról i braku autoryzacji, zmianę stanu, niezerowe saldo i otwarte sprawy, rozliczony przelew, brak ponownego użycia ID, odtworzenie i rollback błędu kopii. Wynik dotyczy warstwy lokalnej, nie uwierzytelnienia zdalnego.

## B-01 — bez demonstracji

Po zmianie źródła danych poprawiono parametr testu oprocentowania. Gradle offline `assembleDebug assembleDebugAndroidTest testDebugUnitTest assemblePairing testPairingUnitTest` PASS, JVM 26/26 + 3/3 QR. Na izolowanym AVD API 36 FamilySetupTest, ProfileTest i NavigationTest#childCanReachGoalAndBankForms 4/4 PASS. Kreator i wybór profili korzystają wyłącznie z local-family.db. Przykładowy profil bazowy w androidTest.

## C7b — wstrzymany prototyp deweloperski

`assemblePairing testPairingUnitTest lintPairing` PASS przed ustaleniem stałych 5 minut, 0 błędów lint, 2 ostrzeżenia. Podgląd i skaner bez próby na telefonie. Brak trwałej sesji i parowania internetowego. Nie przekazywać jako wydania użytkowego.

## C7a — QR

`gradle --offline testPairingUnitTest` 3/3 PASS. Kodowanie i odczyt 5 miejsc × 4 obroty z różnym odstępem wierszy obrazu, odrzucenie obcych kodów i obsługa niepełnych klatek. Bez próby aparatu na telefonie.

## C6 — pakiet USB

- Gradle offline `assemblePairing lintPairing assembleDebug testDebugUnitTest compileReleaseKotlin` PASS. 26/26 JVM. Po rozdzieleniu zasobów lintPairing zgłasza 0 błędów i 2 ostrzeżenia ikon.
- `pl.tebestudio.teg.pairing` ma INTERNET, debug `pl.tebestudio.teg` bez INTERNET. Weryfikacja podpisu APK v2 dla API 29 i zipalign PASS. SHA-256 `D1F5E9E9283211BE21E0CED567ABE1A511C99726366B23863763EE62EE2EDE70`.
- `scripts/start-pairing.ps1 -EmulatorTest` powtórzył pełny przebieg C6c na dwóch AVD API 36 z gotowym APK, 4/4 PASS. Pakiet na pulpicie `-VerifyOnly` PASS. Dwa telefony fizyczne NOT RUN. Instrukcja w [TESTY_USB.md](TESTY_USB.md).

## C6c — dwa urządzenia wirtualne

`firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore "node android-pair.mjs"` z katalogu firebase/local, po instalacji wariantu pairing oraz przekierowaniu portów 18080 i 19099 na dwóch AVD API 36. 4/4 PASS. Rodzic zalogował się i wygenerował kod. Dziecko połączyło się, rodzic odczytał listę. Anulowanie odłączenia pozostawiło dostęp. Po potwierdzeniu odłączenia emulator dziecka otrzymał odmowę.

## C6b — testowy wariant Android

`gradle --offline assemblePairing lintPairing --max-workers=2` PASS. Pierwszy lint 0 błędów, 551 ostrzeżeń głównie o niewykorzystanych zasobach wspólnych. Instalacja na dwóch AVD API 36 PASS. W teście UI poprawiono obsługę końców linii ADB, a kolejna próba po zalogowaniu i wydaniu kodu zatrzymana przez brak odpowiedzi Android System UI na emulatorze dziecka.

## C6a — środowisko prób USB

Po przeniesieniu ChildInvitation pierwsza kompilacja nie widziała wspólnego katalogu. Po dodaniu go do źródeł debug test-pairing.ps1 PASS, JVM 26/26 i Auth/Firestore 15/15 grup. Weryfikacja obejmuje logowanie rodzica testowego, błędne hasło oraz odmowę dostępu przed sparowaniem.

## C5 — przywracanie profilu

`pwsh -NoProfile -File scripts/test-pairing.ps1 -Jdk 'C:\Program Files\Android\Android Studio\jbr'` PASS. JVM 26/26 z pamięci Gradle, Auth i Firestore 14/14 grup w świeżych emulatorach. Odrzucono przywrócenie z zajętym miejscem, złą generację, dawne zaproszenia i dostęp odłączonych urządzeń po dwóch kolejnych aktywacjach. Nowe zaproszenie działa.

## C4 — wspólna próba Kotlin, Auth i Firestore

Z katalogu głównego uruchomiono `pwsh -NoProfile -File scripts/test-pairing.ps1 -Jdk 'C:\Program Files\Android\Android Studio\jbr'`. Gradle użył aktualnych wyników 26/26 JVM. Świeże emulatory 12/12 grup PASS, w tym 11 z C2. Kod Kotlin generował i odczytywał treść zaproszenia na JVM, Node obsługiwał transport lokalny. Błędny projekt i nadmiarowe pole odrzucono przed żądaniem. Ponowna próba użycia tego samego kodu z innym UID nie przyznała dostępu.

Brak nowego APK, skanowania QR, testów dwóch telefonów i wdrożenia. Sprawdzenie znanego ID projektu nie zastępuje niezależnego potwierdzenia konfiguracji rodziny. Nie oceniano G02/G14 jako PASS.

## C3 — treść zaproszenia w Kotlinie

`gradle --console=plain --offline testDebugUnitTest lintDebug` PASS. JVM 26/26, w tym 4/4 ChildInvitationTest. Sprawdzono postać kanoniczną, pola graniczne, pięć miejsc, inny projekt i błędne dane. Jest to format tekstu, bez kamery i transportu w APK.

## C2 — współbieżność i wznowienie

W `firebase/local` uruchomiono `firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore "node suite.mjs"`. 11/11 grup PASS, w tym 6 z C1. Dwie równoległe próby na ten sam kod i dwa kody na jedno miejsce dały po jednym zwycięzcy. Potwierdzono limit pięciu urządzeń i utratę dostępu po odłączeniu. Brak sieci i zgubioną odpowiedź zasymulowano w transporcie testowym, ze sprawdzeniem stanu w emulatorze Firestore.

## C1 — testy reguł parowania

W `firebase/local` wykonano `firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore "node pairing.mjs"` lokalnie (Node 24.16.0, Firebase CLI 16.0.1). 6/6 grup PASS. Walidacja i brak listy zaproszeń, sześć niepełnych wariantów zapisu, obcy UID i błędne dane, użycie jednorazowe i prywatność, wygaśnięcie i anulowanie, odłączenie jednej sesji, dezaktywacja profilu. Dane syntetyczne. Rola właściciela przygotowana w emulatorze. Brak wdrożenia i prób na fizycznych urządzeniach. G02/G14 otwarte.

## Lokalna beta Android 0.7.0

2027-01-01 14:35 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Argumenty formatów EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- JVM DailyBalancesTest 3/3
- JVM FamilySnapshotTest 2/2
- JVM LoansTest 4/4
- JVM PeriodMathTest 5/5
- JVM ProgressTest 2/2
- JVM RateTest 3/3
- JVM SavingsTest 3/3
- Testy Android API 36: PASS
- Android ApprovalTest 2/2
- Android BackupTest 3/3
- Android BadgeTest 3/3
- Android CashTest 4/4
- Android CorrectionTest 4/4
- Android ExchangeTest 3/3
- Android FamilyQueueTest 2/2
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android InboxTest 4/4
- Android LoanLedgerTest 12/12
- Android NavigationTest 16/16
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android ReportTest 5/5
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 10/10
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.7.0-dev SHA-256 4EFB4F82BB13FA5E6E129915E4AB488435F50C4D8D5C363CC2C6A9CF9596F42F
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline -Jdk 'C:\Program Files\Android\Android Studio\jbr' (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## Etap B, 2027-01-01

0.7.0-dev (8), kod 25e520d. Regresja 119/119 PASS (22 JVM i 97 Android API 36, w tym 16 prób NavigationTest).

- Start, kolejka, salda oraz postęp celu. Dwa testy JVM obejmują obliczenia postępu. Oddzielny test UI obejmuje rezerwację 6 zł po odłożeniu 10 zł na cel 20 zł, powrót z potwierdzenia, wydanie i sprawdzenie historii.
- Podsumowania operacji, wymagane zaznaczenie przekazania gotówki i powrót bez księgowania. Sprawdzone również odrzucenie przyszłego roku urodzenia i wyjście z okna dezaktywacji.
- DailyBalancesTest sprawdza m.in. 5000 dni i kompensowanie przelewów. Wyświetlanie partii historii nie zawęża danych przekazywanych do eksportu. Duży eksport na telefonie pozostaje do sprawdzenia.
- Lint 0 błędów i 3 ostrzeżenia dotyczące zasobów ikony (ObsoleteSdkInt, UnusedResources, MonochromeLauncherIcon).
- Próby częściowe obejmowały początkowo nieudany zakup na cel. Pierwsza pełna seria dała 95/97 Android (brak przycisków odznaki i potwierdzenia wpłaty w teście), druga 96/97 (wspólne sprawdzenie dostępnych punktów i kursu rodziny). Wzmocniono synchronizację przewijania i sprawdzenia pośrednie. Osobne powtórki dały 2/2 i 1/1 PASS. Test wymiany sprawdza teraz również zapis obu kursów, podgląd i kwoty obu wniosków. Testy nie wyjaśniły jednoznacznie przyczyny wcześniejszych niepowodzeń. W trzeciej serii 96/97 Android przy szybkim przejściu do Banku pojawił się wybór dziecka. Nawigacja pobiera aktualny wybór przy kliknięciu karty. Testy czekają na przerysowanie ekranu i weryfikują nazwę profilu na rachunku. Po korekcie nawigacji 119/119 PASS. Po poprawie kontrastu ikon systemowych ponownie 119/119 PASS.
- prepare-device.ps1 PASS. Zweryfikowany podpis v2, zipalign, minSdk 29, brak INTERNET. Lokalny pakiet TEG-0.7.0-dev-8-4EFB4F82.apk.
- Aktualizacja z 0.6.0-dev (7) na API 36 przez adb install -r PASS. Profil Alfa, źródło wpłaty, saldo 60 zł, zgłoszone zadanie i komentarz pozostały w bazie. SQLite v23, 32 tabele łącznie z systemowymi, integrity_check ok, identyczny SHA-256 zrzutu SQL przed i po uruchomieniu.
- Podgląd PL na API 36 obejmował Start rodzica w jasnym motywie i Start dziecka przy szerokości 320 dp, tekście 200% i ciemnym motywie. Test automatyczny potwierdził zmianę kolorów ikon pasków systemu i ustawienia po restarcie. Dla ośmiu wybranych par kolorów jasnego i ciemnego motywu obliczono kontrast sRGB 5,38–12,95 do 1. Pełny audyt dostępności pozostaje otwarty.
- Telefon 0.7.0, TalkBack, pseudolokalizacja, API 29 i pełny odbiór właściciela NOT RUN. GO-RELEASE nieudzielony. Wyniki 0.6.0 w c116186.
