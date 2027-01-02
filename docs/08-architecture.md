# Architektura TEG — decyzja po ankiecie nr 5

## C16–C19 • wariant próbny współdzielonych danych

P. DEC-041 zezwala na jeden wcześniej przygotowany projekt Spark. Kreator zapisuje pojedynczy rekord family/current z mapami nazwanych pól wierszy i listą powiązań. Weryfikuje tożsamość rodzica, zapisuje przy warunku nieistnienia dokumentu i otwiera bazę po odczycie zwrotnym. Dotychczasowa rodzina lokalna 0.9 wymaga jawnego podłączenia. Nie zastępuje innej rodziny. Zasady dostępu uniemożliwiają podmianę rodziny, zmianę wcześniejszych zdarzeń i nadpisanie nowszej rewizji. Urządzenia dziecka pozostają przy ograniczonych widokach i kolejce. Potwierdzenie komendy zmieniającej dane, widok dziecka oraz zmianę danych rodziny można zapisać jednym zatwierdzeniem Firestore.

Na pierwszym planie klient sprawdza metadane. Nowszy stan pobiera wyłącznie przy niezmienionej lokalnej wersji, z kontrolą sumy, rodziny i transakcją SQLite. Przy równoczesnych zmianach lub lokalnych zdjęciach wymagających zachowania zatrzymuje zastępowanie danych. W teście używać jednego aktywnego rodzica. Ograniczenia próby obejmują jeden dokument, maksymalnie 750 000 bajtów reprezentacji zapisu, lokalną obsługę decyzji przed synchronizacją, brak automatycznego rozwiązywania konfliktów. Pełne AR-11 wymaga serwerowej walidacji operacji finansowych i potwierdzania krytycznych zmian online.

AR-09 pozostaje otwarte. [Publiczna metoda inicjalizacji Auth](https://docs.cloud.google.com/identity-platform/docs/reference/rest/v2/projects.identityPlatform/initializeAuth) wymaga rozliczeń. [Bezpłatna pula Firestore](https://firebase.google.com/docs/firestore/pricing) obejmuje jedną bazę na projekt. Wersja 0.10 nie uruchamia tej metody, nie włącza rozliczeń i nie tworzy kolejnych projektów.
Status: 54 decyzje U z 2026-12-28. P = szczegóły projektowe do zatwierdzenia/prototypu. Firestore warunkowy; brak implementacji. Niniejsza wersja zastępuje wcześniejsze rozważania P2P, wspólnego pliku i nieustalonego frameworka; historia w Git.
## Wymagania U
| ID | Decyzja |
|---|---|
| AR-01 | Kotlin |
| AR-02 | Jetpack Compose i Material 3 |
| AR-03 | minSdk 29 (Android 10) |
| AR-04 | MVVM, UI/Domain/Data |
| AR-05 | Jeden moduł app, pakiety funkcjonalne |
| AR-06 | Hilt DI |
| AR-07 | Firestore Spark warunkowo po prototypie |
| AR-08 | Oddzielne środowisko testowe i indywidualne projekty produkcyjne rodzin, bez billing |
| AR-09 | Osobny niezależny projekt/baza na rodzinę na koncie głównego rodzica; brak wspólnej bazy (korekta U) |
| AR-10 | Cache Firestore i Room/SQLite lokalnie |
| AR-11 | Firestore i niezmienna księga jako źródło prawdy |
| AR-12 | Wersjonowane testowane migracje |
| AR-13 | Blokada niedostępnych operacji przy limitach, bez opłat |
| AR-14 | Anonimowy UID dziecka przypisany do urządzenia i profilu |
| AR-15 | Nazwa i hasło, zweryfikowany e-mail odzyskiwania |
| AR-16 | Potwierdzone powiązanie Google i hasła z jednym profilem |
| AR-17 | Kod wysokiej entropii i QR |
| AR-18 | Niezależne odłączenie urządzenia egzekwowane w danych |
| AR-19 | Delegowany zastępca, silna autoryzacja, audyt, okres ochronny |
| AR-20 | Android Keystore i systemowe uwierzytelnianie |
| AR-21 | Własne konto Google każdego użytkownika plików, niezależne od TEG |
| AR-22 | Minimalne OAuth, preferowane drive.file |
| AR-23 | Folder TEG / rodzina / dziecko / zgłoszenie z ACL |
| AR-24 | Kompresja i usunięcie zbędnego EXIF |
| AR-25 | Konfigurowalny limit zdjęć, domyślnie 3 |
| AR-26 | Lokalny szkic i zdjęcie offline, upload po połączeniu |
| AR-27 | Szyfrowany wersjonowany ZIP/JSON, manifest i integralność |
| AR-28 | Konfigurowalna retencja kopii z limitem miejsca |
| AR-29 | Brak miejsca: komunikat i szkic, bez zakupu |
| AR-30 | Ograniczone nasłuchy aktywnych ekranów, ręczne odświeżanie |
| AR-31 | WorkManager z ograniczeniami |
| AR-32 | Atomowe transakcje, aktualna walidacja, brak nadpisania |
| AR-33 | Odsetki przy synchronizacji uprawnionego urządzenia; powrót do wyboru architektury jeśli nieweryfikowalne |
| AR-34 | Lokalne powiadomienia i WorkManager, bez gwarancji natychmiastowości |
| AR-35 | Retencja zdjęć przy synchronizacji uprawnionego urządzenia |
| AR-36 | Domyślna odmowa w Security Rules |
| AR-37 | Niezmienna księga, atomowość, idempotencja, walidacja danych, testy obejścia |
| AR-38 | Lokalne logi bez prywatnych danych |
| AR-39 | Brak zewnętrznego śledzenia |
| AR-40 | Sekrety poza repozytorium i kodem |
| AR-41 | Podpisane APK na GitHub Releases |
| AR-42 | Sprawdzenie wersji przy starcie, świadoma instalacja |
| AR-43 | SemVer i rosnący versionCode |
| AR-44 | Własny klucz wydania, bezpieczna kopia, stały podpis |
| AR-45 | Obowiązkowa aktualizacja tylko bezpieczeństwo/niezgodność schematu, ochrona danych |
| AR-46 | Android Studio + GitHub + Codex |
| AR-47 | Monorepo TEBEstudio/TEG |
| AR-48 | Małe zadania z wymaganiami, plikami, testami i odbiorem |
| AR-49 | Gałąź zadania, testy, PR przed main |
| AR-50 | Lokalne testy i Actions w darmowych limitach |
| AR-51 | AGENTS.md i obowiązkowe kryteria odbioru |
| AR-52 | Kod, testy, dokumentacja API, ADR i uruchomienie |
| AR-53 | Prototyp bezpieczeństwa i kosztów przed domeną |
| AR-54 | Wstrzymanie niewykonalnego modułu i akceptacja alternatywy |
## NFR-COST-01
0 zł infrastruktury, bez własnego stale działającego serwera, bez podłączania billing w test/prod, bez Blaze, Cloud Storage, płatnych funkcji i automatycznych zakupów. Bezpłatność dostawcy nie jest gwarantowana na przyszłość. Abonament narzędzi deweloperskich osobno. Przy limicie jawna niedostępność, nie pozorny sukces. Przed każdą zmianą zależności/warunków sprawdzić cenę i licencję. Dokumentowane limity Firestore: 50 tys. odczytów, 20 tys. zapisów, 20 tys. usunięć dziennie oraz 1 GiB danych dla bezpłatnej bazy projektu; ponownie potwierdzić w prototypie. Drive korzysta z miejsca właściciela plików i limitów API, nie kupować przestrzeni. Oddzielne projekty rodzin wynikają z własności danych, nie służą obchodzeniu limitów; każda rodzina korzysta z limitów swojego projektu. 
## Warstwy i granice (P)
UI Compose -> ViewModel (StateFlow, jednokierunkowy stan) -> use case Domain -> interfejs Repository -> Data (Firestore/Auth, Drive, Room, DataStore). Domain bez zależności Android/Firebase; kalkulacje całkowitoliczbowe/dokładne, wspólne z raportami i kalkulatorami. Hilt wiąże adaptery; coroutines, Flow, strukturalna współbieżność. Jeden app, pakiety core, domain, data, feature, navigation, designsystem. Android Keystore chroni klucze lokalne, nie jest backendem. Firestore i reguły po stronie usługi są granicą zaufania; APK, ViewModel, Room i zegar urządzenia są niezaufane.
## Środowiska (P)
Emulator Suite lokalnie (syntetyczne dane), osobny projekt testowy dewelopera i osobne projekty produkcyjne każdej rodziny na koncie rodzica, wszystkie Spark, osobne identyfikatory aplikacji/flavors i OAuth, jawny wybór środowiska; debug nie może pisać do prod. Region preferowany UE, wybór po analizie usług i nieodwracalności lokalizacji. Wersje JDK, AGP, Gradle, Kotlin, Compose BOM i Firebase BOM przypiąć po sprawdzeniu kompatybilności; minSdk 29, compile/targetSdk ustalić na etapie prototypu. Bez dynamicznych wersji zależności. Nie tworzyć projektów chmurowych w tym zadaniu.
## Przepływ i synchronizacja
Firestore autorytatywny dla danych strukturalnych; Room dla szkiców i lokalnej kolejki upload, cache Firestore do odczytu. Krytyczne zapisy wyłącznie online przez transakcje z operationId, oczekiwanym stanem/wersją, weryfikacją uprawnień, request.time i atomową aktualizacją wpisów. Brak automatycznego kolejkowania krytycznych zapisów offline. Nieznany wynik sprawdzić po operationId. Nasłuchy tylko aktywnych zapytań, stronicowanie, ograniczony fan-out. WorkManager okresowy z backoff, ograniczeniami sieci i baterii; P startowo 60 min, brak gwarancji czasu, nie działa niezawodnie po force-stop. Nie uruchamiać stałego serwisu ani płatnego push. Skrzynka zdarzeń zachowuje historię; lokalny alert ogólny. 
## Tożsamość
Dziecko: osobny anonimowy UID na urządzenie, jawne mapowanie UID->memberId, nie ufamy deviceId od klienta. Zaproszenie losowe wysokiej entropii, jednorazowe i wygasające, atomowe zużycie; nazwa/QR nie nadaje roli samodzielnie. P: 128 bitów losowości, nie krótki PIN; żadnych list publicznych zaproszeń. Rodzic: Google lub nazwa/hasło ze zweryfikowanym e-mailem, jawne linkowanie po ponownym uwierzytelnieniu. Firebase Auth nie ma natywnego logowania nazwą; mapowanie przed logowaniem może ujawniać e-mail/umożliwiać enumerację, wymaga bezpiecznego rozwiązania w prototypie. Sam UID dorosłego współdzielony na wielu urządzeniach nie pozwala regułom rozróżnić sesji; klientowski identyfikator nie stanowi dowodu. Niezależne odłączenie dorosłego jest osobną twardą bramką; nie zastępować globalnym logout bez zgody. PIN/biometria lokalnie, ponowne uwierzytelnienie przy operacjach wysokiego ryzyka. Zastępca: okres ochronny i kontrola przejęcia; szczegół P.
## Zdjęcia i backup
Google OAuth niezależne od Firebase, użytkownik plików używa własnego konta Google; to nie jest obowiązkowe konto TEG dla dziecka, lecz wymaganie dla upload/odczytu. Nie współdzielić tokenów rodzica. drive.file ogranicza dostęp aplikacji do wybranych/utworzonych plików, nie daje automatycznie dostępu do plików innej osoby; ACL i autoryzację pliku sprawdzić na dwóch kontach. Folder nie jest granicą bezpieczeństwa, dziedziczone prawa mogą ujawniać dane. P: osobne prywatne foldery per dziecko, minimalny ACL, bez publicznych linków; właścicielem uploadu może być dziecko, trzeba sprawdzić możliwość usuwania przez rodzica i cofnięcia dostępu. Nie obiecywać skasowania pliku z urządzenia odbiorcy. Drive nie uczestniczy w transakcji Firestore: upload -> potwierdzenie pliku i ACL -> zgłoszenie z fileId; awaria pozostawia szkic i potencjalny osierocony plik do kontrolowanego sprzątania. Backup i retencja: 23-drive-backup.md.
## Integralność finansowa
Ledger append-only, atomowe wpisy i cache salda, rezerwacje, odrębne jednostki. Reguły weryfikują dozwoloną zmianę pól, status, aktora, zakres, powiązania i bilans każdej operacji; getAfter w transakcjach tylko w udokumentowanych limitach. Reguły nie mają dowolnych pętli ani możliwości przeliczenia całej księgi; nie akceptować dowolnego wyliczenia odsetek, harmonogramu, XP czy premii z klienta. P: ograniczone operacje okresowe z dowodami stanów dziennych lub inny bezpłatny zaufany mechanizm; żadna z metod nie jest jeszcze dowiedziona. Jeśli nie da się zweryfikować pełnych niezmienników w Spark, stop i ADR alternatywny; zaufanie do rodzica/klienta nie jest zastępstwem automatycznej walidacji. 
## Referencje dostawców do ponownego potwierdzenia
https://firebase.google.com/docs/firestore/quotas
https://firebase.google.com/docs/firestore/manage-data/transactions
https://firebase.google.com/docs/firestore/security/rules-conditions
https://firebase.google.com/docs/auth/android/anonymous-auth
https://firebase.google.com/docs/auth/android/account-linking
https://firebase.google.com/docs/auth/admin/manage-sessions
https://developers.google.com/workspace/drive/api/guides/api-specific-auth
https://developers.google.com/workspace/drive/api/guides/manage-sharing
https://developer.android.com/develop/background-work/background-tasks/persistent
https://developer.android.com/studio/publish/app-signing
## Dokumenty wykonawcze
21-data-model.md, 22-feasibility-gate.md, 23-drive-backup.md, 24-development-release.md, 25-codex-backlog.md, ADR w 26-adr.md. Bramka niezaliczona; żaden test praktyczny nie wykonany.

## Korekta właściciela projektu — 2026-12-28 (U)
Każda rodzina instalująca TEG ma odrębną niezależną bazę na koncie głównego rodzica. Zastępuje AR-09 z ankiety nr 5: żadnego wspólnego projektu/bazy produkcyjnej dla wielu rodzin, centralnego katalogu rodzin ani centralnego rejestru użytkowników TEG. W przypadku Firebase oznacza to osobny projekt Spark będący własnością rodzica, z własnym Auth, Firestore, Rules i limitami; ten sam APK dla wszystkich. AR-07 pozostaje warunkowy. AR-08: środowisko deweloperskie/testowe oddzielone od indywidualnych projektów rodzin; bez billing. Zdjęcia i kopie nadal prywatnie na Drive. Dane rodzin nie trafiają do TEBEstudio.
P: konfiguracja projektu dynamicznie w APK (FirebaseOptions); przy pierwszym uruchomieniu rodzic tworzy lub wskazuje własny projekt, konfiguruje Auth, Firestore, reguły i indeksy, a urządzenia dołączają z konfiguracją identyfikującą projekt oraz jednorazowym zaproszeniem. Konfiguracja klienta nie jest dowodem autoryzacji; weryfikować wiarygodność projektu, nie przekazywać kluczy administracyjnych, tokenów właściciela ani haseł w QR/APK. Automatyzacja tworzenia projektu, zgoda na warunki Firebase, OAuth Google dla identycznego APK, wdrażanie i aktualizacja Rules, odzyskanie konfiguracji po utracie urządzenia oraz transfer własności Google Cloud niezależnie od roli w TEG wymagają prototypu. Ręczna konfiguracja przez konsolę jest kandydatem, nie zaakceptowanym wymogiem dla użytkownika. Nie gwarantować pełnej automatyzacji. Rodzic będący właścicielem projektu ma techniczną możliwość obejścia Rules; model chroni przed nieuprawnionymi członkami, nie przed administratorem infrastruktury. Wymaga jawnego uzgodnienia zaufania i modelu audytu. Nadal STOP dla domeny, zero kosztów i brak centralnej bazy także w przypadku alternatywy technologicznej.
Źródła: https://firebase.google.com/docs/projects/multiprojects ; https://firebase.google.com/docs/projects/api/workflow_set-up-and-manage-project ; https://firebase.google.com/docs/projects/learn-more ; https://firebase.google.com/support/faq ; https://firebase.google.com/docs/auth/android/google-signin .

## Aktualizacja U po ankiecie 6
BR6-78–90: projektowa skala 10 dzieci, 6 dorosłych, 5 aktywnych urządzeń/profil, 100 wykonań i 50 operacji finansowych/dzień, rezerwa limitów 50%. Maksymalna automatyzacja własnego projektu rodzica; jednorazowy przewodnik konsoli tylko po akceptacji po P0. Właściciel infrastruktury jest zaufanym administratorem; TEG nie gwarantuje ochrony przed jego pozaplikacyjnymi zmianami. Transfer infrastruktury odrębny od roli TEG. 72 h okres ochronny odzyskania. Kontrakty, schemat i ADR po P0, przed zależną implementacją. G01–14 wszystkie NOT RUN; koszt 0 zł i DEC-027 bez zmian. Patrz 30–33 i 29 dla pozostałych OD-R.

## Lokalizacja (DEC-031 / FR-UI-34)
Warstwa domeny zwraca stabilne kody statusów/błędów i parametry; UI mapuje je na zasoby językowe. Teksty systemowe aplikacji oddzielone od logiki. Proponowane P: natywne Android string resources i plurals, lokalizowane zasoby treści i formatowanie locale; zatwierdzić kontrakt przed M1-02. Nie zmieniać kwot, waluty rodziny ani reguł w zależności od języka. Brak płatnego runtime tłumaczeń.
