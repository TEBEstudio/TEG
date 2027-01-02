# Etap C — lokalne testy parowania dziecka

Propozycja techniczna dla FR-FAM-13/14/17/19/21 i AR-14/17/18. Wykorzystuje wcześniejsze próby P0-02 i P0-03. Skrypty testowe łączą się z emulatorami. Reguły są także używane w jednym projekcie testowym DEC-041. Nie wdrażać tych reguł do działającej rodziny.

Osobny wariant Android C6 korzysta z tych usług przez adb reverse. Zobacz [próbę na dwóch telefonach](../../TESTY_USB.md). Wariant pairing ma uprawnienie INTERNET i łączy się z usługami lokalnymi. Do powtórzenia testu UI służy `scripts/start-pairing.ps1 -EmulatorTest` na uruchomionych AVD TEGC6Owner i TEGC6Child.

## Uruchomienie

Z katalogu głównego repozytorium wykonaj w PowerShell 7

```powershell
pwsh -NoProfile -File scripts/test-pairing.ps1 -Jdk 'C:\Program Files\Android\Android Studio\jbr'
```

Skrypt korzysta z lokalnego Gradle 8.10.2 (można podać ścieżkę przez `-Gradle`) i pamięci podręcznej Kotlin 1.9.25. Wykonuje testy JVM, a następnie 15 grup w emulatorach. Jeśli chcesz wykonać tylko 11 grup bez Kotlin, użyj poniższego polecenia.

Z tego katalogu przy zainstalowanych Firebase CLI 16.0.1, JDK 25, Node 24 i emulatorze Firestore 1.23.0 uruchom w PowerShell

```powershell
firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore "node suite.mjs"
```

Skrypt wymaga projektu demonstracyjnego i emulatorów pod konkretnymi adresami pętli zwrotnej. Dane są syntetyczne. Dostęp administracyjny emulatora występuje tylko przy tworzeniu właściciela testowego i nieaktualnego zaproszenia. Testy wykonują pozostałe operacje z tożsamościami wydanymi przez emulator Auth. Nie publikować lokalnych dzienników zawierających ścieżki zaproszeń.

## Model próbny

- Jedna baza dla jednej rodziny. Właściciel testowy zapisuje profil dziecka i jednorazowe zaproszenie z losowym kodem 128-bitowym, identyfikatorem profilu, miejscem 1–5 i terminem ważności (300 sekund od czasu nadanego przez usługę, DEC-038).
- Anonimowy UID z Auth zgłasza nazwę dziecka. Jeden zapis atomowy zmienia zaproszenie z OPEN na USED, tworzy powiązanie UID i zajmuje miejsce. Rola dziecka wynika ze ścieżki. Żadna z trzech zmian nie może dojść do skutku samodzielnie.
- Weryfikacja dostępu wymaga aktywnego profilu, aktywnego urządzenia i zgodnego UID w zajętym miejscu. Właściciel atomowo zwalnia miejsce i dezaktywuje powiązanie. Ponowne połączenie wymaga nowego UID i zaproszenia. Historia odłączonego urządzenia pozostaje. Odłączenie nie usuwa danych z pamięci telefonu.
- Po utracie odpowiedzi klient testowy zgłasza PENDING. Potwierdzenie wymaga odczytu własnej aktywnej sesji z tym samym profilem, miejscem, nazwą i kodem. Nie zapisywać kodów ani tokenów w raportach.

- Przed przywróceniem wyłączonego profilu właściciel odłącza urządzenia. Reaktywacja wymaga zwiększenia generacji o jeden. Zaproszenia są związane z generacją od chwili wystawienia. Niezużyte kody wcześniejszych generacji są odrzucane.

## Treść zaproszenia

Wariant roboczy `TEG1.<projekt>.<profil>.<miejsce>.<kod>` służy do wpisania lub przekazania jako treść QR. Nie zawiera nazwy dziecka, adresu serwera ani tokenu Auth. Projekt musi być znany niezależnie. Kod nie ustala samodzielnie zaufanego celu połączenia. W teście Kotlin działa na JVM, a Node komunikuje się z emulatorami. Przykład nie łączy APK z siecią.

## Granice dowodu

Właściciel testowy jest przygotowany z góry. Otwarte pozostają bezpieczne utworzenie projektu i właściciela, osobne sesje dorosłych, ograniczanie prób, ochrona lokalnego cache, faktyczny skaner QR i próba na dwóch fizycznych telefonach. Emulator nie potwierdza G02 ani G14. Brak kont chmurowych, wdrożenia i zmian uprawnień sieciowych lokalnej bety.

## Baza rodziny 0.10

Na pustym AVD TEGDB16 (emulator-5564) z zainstalowanymi APK family i familyAndroidTest skompilowanymi z -PtegDeviceTests, bez tegSparkClient, wykonaj w tym katalogu

```powershell
firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore 'node android-family.mjs'
firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore 'node android-family.mjs wizard'
```

Pierwszy scenariusz używa dwóch baz w pamięci, drugi zapisuje fikcyjną rodzinę w pustej instalacji. Każdy uruchamia nową parę emulatorów usług. Stałe identyfikatory AVD i projektu zabezpieczają przed wykonaniem na telefonie.
