# AGENTS.md — instrukcje dla Codexa i współpracowników

## DEC-041 — zgoda Google i test Spark (U, 2027-01-02)

Zgoda w oficjalnym interfejsie Google dopuszczona wyłącznie podczas zakładania rodziny, bez ręcznego konfigurowania projektu przez rodzinę. Parowanie dziecka wyłącznie QR. Właściciel zezwolił na jeden izolowany projekt testowy Firebase Spark na swoim koncie, tylko fikcyjne dane, bez rozliczeń. Brak zgody na kolejne projekty, Blaze lub rzeczywiste dane.

## DEC-040 — kontynuacja MVP wielu użytkowników (U, 2027-01-02)

Właściciel potwierdził poprawne działanie przetestowanych funkcji 0.8.0 i polecił kontynuację prac nad wieloma użytkownikami. Warunek wznowienia integracji z DEC-038 spełniony. Nie oznacza to udokumentowania 20/20 prób ani GO-RELEASE. Sugestie dotyczące nawigacji i czytelności rozpatrzyć po sprawdzeniu wszystkich funkcji, w tym parowania oraz dostępu na wszystkich urządzeniach rodziny. Zachować DEC-039, odrębną bazę rodziny, 0 zł i ograniczenia GO-DEV.

## DEC-039 — usuwanie tylko profili bez historii (U, 2027-01-02)

Właściciel ograniczył usuwanie do profili bez historii. DEC-039 uściśla DEC-038 i AC-FAM-20. Zerowy stan rachunków nie wystarcza. Nawet zamknięta lub odrzucona sprawa, rozliczony przelew, wykonanie bez nagrody czy komentarz chronią profil przed usunięciem. Dla profili z historią pozostają dezaktywacja i reaktywacja. DEC-036 bez zmian.

## DEC-038 — beta założyciela i parowanie QR (U, 2027-01-01)

Właściciel ustala kolejną bramkę po DEC-037. Najpierw odbiór uzupełnionej stabilnej bety rodzica założyciela, następnie integracja urządzeń. Bez demonstracji w aplikacji użytkowej. Dane demonstracyjne wyłącznie w testach. Zachować lokalne przełączanie profili. Założyciel może trwale usunąć rozliczone konto dziecka po ponownej autoryzacji, podglądzie skutków i odrębnym potwierdzeniu. Zachować integralność pozostałych danych.

Następny kamień milowy to jedno TEG dla wszystkich ról. Parowanie przez Internet między telefonami, bez komputera, USB, ADB, wspólnego Wi-Fi ani ręcznej konfiguracji infrastruktury. Jednorazowy QR ważny 5 minut, odwoływalny, cel poniżej 60 sekund. Trwałość po restarcie, automatyczna synchronizacja i niezależne odłączenie przez rodzica. Po dołączeniu dziecko ma tylko własne funkcje i dane, bez przełączania na rodzica. TEG Połączenia i USB są wyłącznie narzędziami deweloperskimi.

DEC-038 zastępuje wcześniejszy priorytet, dostępność demo i czas ważności QR. Pozostałe ustalenia pozostają w mocy, w tym AR-09, prywatność, koszt 0 zł, GO-DEV bez GO-RELEASE, bez nowych zasobów chmurowych i bez scalenia main. Jeśli automatyczne utworzenie niezależnego projektu rodziny na koncie właściciela nie spełnia tych wymagań, zgłosić konflikt do decyzji przed zmianą architektury.

## DEC-035 — Beta właściciela rodziny najpierw (U), 2026-12-31
Dyspozycja właściciela: dopracować do gotowości testowej wszystkie funkcje rodzica-założyciela na jednym urządzeniu, a dopiero po jego odbiorze rozpocząć połączenia innych urządzeń. Jest to zmiana kolejności realizacji, nie usunięcie funkcji dziecka, drugiego rodzica ani wymogu niezależnej infrastruktury rodziny. DEC-034 GO-DEV pozostaje w mocy; GO-RELEASE nieudzielony.
- Bieżący cel: instalowalny debug APK „Beta rodzica”, z kompletnym interfejsem i rzeczywiście działającymi lokalnie funkcjami właściciela według zatwierdzonych wymagań MVP, nie makietami i atrapami. Start od pustej lokalnej bazy z kreatorem założenia rodziny i ustawień, nie tylko od gotowej rodziny demonstracyjnej. Dane syntetyczne. Scenariusz demonstracyjny wyłącznie w testach według DEC-038.
- Wykorzystać obecny adapter SQLite i wydzielać kontrakty repozytoriów tak, by nie przepisywać UI/domeny przy późniejszej integracji Firebase. Testowe akcje dziecka i drugiego rodzica na tym samym urządzeniu mogą tworzyć realistyczne wnioski do oceny; wyraźnie oznaczyć symulację, nie uznawać jej za uwierzytelnienie lub drugi podpis produkcyjny. Nie wymuszać połączeń z drugim telefonem.
- Zakres odbioru rodzica: kreator rodziny, ustawienia właściciela, zarządzanie profilami i uprawnieniami, katalog i limity zadań, wszystkie decyzje oraz historia wykonań, indywidualne stawki, konta punktowe i pieniężne, kursy i wnioski, wpłaty, wypłaty, transfery i korekty, odsetki, pożyczki, cele, XP i odznaki, zdjęcia/komentarze, lokalny backup/restore, statystyki, raporty i eksport, ustawienia i lokalne powiadomienia. Stosować wymagania MVP i zatwierdzone reguły; elementy zależne wyłącznie od chmury (np. Drive, prawdziwa weryfikacja tożsamości, synchronizacja, parowanie i powiadomienia między urządzeniami) oznaczyć osobno jako odroczoną integrację, nie udawać PASS. Nie wdrażać funkcji etapu II bez decyzji.
- Dopracować pełną nawigację rodzica Start/Zadania/Bank/Rodzina/Więcej, ekrany zgodne z makietami, EN/PL, motywy, walidacje, stany puste/błędu, dostępność, trwałość po restarcie i migracje. Nie zostawiać martwych przycisków; zależne od integracji funkcje oznaczyć jawnie jako niedostępne w tej becie.
- Warunek przekazania Beta rodzica: APK z numerem wersji, instrukcja instalacji i krótki scenariusz odbioru, macierz funkcji właściciela z PASS/FAIL/NOT RUN i oddzielną listą odroczonych integracji. Testy JVM, lint, kompilacja, instrumentacja SQLite i realne przejścia po UI na emulatorze; regresja rozliczeń, restart i kopia/odtworzenie. Brak krytycznych błędów w lokalnych scenariuszach. Właściciel odbiera Beta rodzica osobno; dopiero jego jawna akceptacja uruchamia prace nad połączeniami innych urządzeń. Odbiór lokalny nie jest GO-RELEASE.
- Kontynuować autonomicznie małymi pakietami, commit/push często, bez force; przy nieznanym budżecie tokenów używać krótkich checkpointów, przed długim zadaniem zachować stan. Aktualizować NEXT_TASK.md, IMPLEMENTATION_STATUS.md, TEST_RESULTS.md. Nie angażować właściciela w rutynowe polecenia. Nie rozpoczynać nowych zasobów chmurowych, nie używać rzeczywistych danych rodzin, nie scalać main.

**Nadrzędność kolejności:** DEC-035 ma pierwszeństwo przed wcześniejszą kolejnością prac. DEC-034 nadal określa zakres GO-DEV. Nie rozpoczynaj integracji wielourządzeniowej przed odbiorem Beta rodzica.


## DEC-034 — GO-DEV (U), 2026-12-31
Właściciel projektu jawnie zatwierdził „Zatwierdzam GO-DEV”. Zgoda obejmuje implementację funkcjonalnego MVP i testowanie deweloperskie na danych syntetycznych na gałęzi dev/functional-mvp, bez oczekiwania na zamknięcie wszystkich G01–14. Priorytet: działające zadania, panele rodzica/dziecka, punkty i ewidencja pieniędzy, następnie pozostałe funkcje. Zgoda obejmuje kolejne niezależne zadania bez osobnej dyspozycji i przygotowanie debug APK do testów. Nie obejmuje wydania produkcyjnego, rzeczywistych danych rodzin, nowych zasobów chmurowych bez zgody, billing, scalenia main ani zmiany zatwierdzonych reguł biznesowych. 
GO-DEV zastępuje wcześniejszy STOP przed implementacją i wymóg ukończenia P0 przed rozpoczęciem domeny/UI wyłącznie w tym zakresie. GO-RELEASE pozostaje osobną decyzją właściciela; kryteria G01–14 i AC nie zostają zaliczone ani usunięte. Odroczenie rozszerzonego audytu i zaawansowanego odzyskiwania dotyczy kolejności, nie wykreślenia wymagań. Podstawowe uprawnienia, izolacja danych, niezależna baza na koncie rodzica, zero kosztów, integralność księgi i brak sekretów pozostają obowiązkowe. Jeśli integracja nie jest jeszcze bezpieczna lub wykonalna, używaj lokalnego adaptera testowego lub emulatora, jawnie oznacz brak integracji; nie obchodź Rules. Kontrakty robocze zapisuj jako propozycje, nie zmieniaj decyzji U. Bloker konkretnej integracji nie zatrzymuje innych modułów. Częste commity i push bez force, pliki kontrolne i rzeczywiste wyniki testów; nie czekaj na runner, gdy dostępne testy lokalne.

**Nadrzędność:** DEC-034 jest najnowszą decyzją U i rozstrzyga sprzeczne historyczne instrukcje STOP/GO poniżej oraz w docs. Nie zatrzymuj implementacji lokalnej tylko z powodu otwartej bramki wydania.

## Status i priorytety
SRS 1.0 TEG przyjęty warunkowo (DEC-033); etap przed P0. Nie twórz właściwego kodu domeny przed pisemną decyzją GO z 22-feasibility-gate.md. Prototyp tylko po osobnym poleceniu użytkownika. Źródła: docs/03-requirements.md, 02-users.md, 05-finances.md, 07-ui-ux.md, 14–20, 08-architecture.md, 21–26 oraz 10-decisions.md. U = zatwierdzone, P = propozycja; nie awansuj P samodzielnie. NFR-COST-01 ma pierwszeństwo. W razie sprzeczności zgłoś ją i wstrzymaj zależny zakres.
## Nienaruszalne zasady
- Zero kosztów infrastruktury, brak billing/Blaze, własnego serwera, płatnych bibliotek i zewnętrznego śledzenia. Nie twórz kont ani zasobów chmurowych bez zgody.
- Android/Kotlin/Compose/Material3, minSdk29, Hilt, MVVM UI/Domain/Data. Jeden app, podział pakietów, zależności przypięte.
- Nie ufaj APK, lokalnym rolom, deviceId, zegarowi i wyliczeniom klienta. Domyślna odmowa Rules, izolacja rodzin, weryfikacja członkostwa i sesji. Brak sekretów i rzeczywistych danych w Git/logach.
- Firestore tylko strukturalne dane, Drive prywatne pliki. Nigdy publiczne linki, token rodzica w aplikacji dziecka, klucze administracyjne w APK.
- Księga append-only, całkowite jednostki, atomowość, idempotencja, pełne pakiety, brak pozornego sukcesu offline. Dwie różne osoby gdy wymagana podwójna zgoda. Brak kar punktowych niezwiązanych z zadaniem, rankingów i kieszonkowego.
- Nie osłabiaj zabezpieczeń ani nie omijaj limitów, aby zaliczyć test. Jeśli wymaganie niewykonalne bez kosztów, STOP i alternatywy do zatwierdzenia.
## Procedura zadania
1. Odczytaj zakres i identyfikatory, sprawdź stan repo oraz zależności z docs/25-codex-backlog.md.
2. Pracuj na gałęzi zadania, nie bezpośrednio main. Mały zakres, bez przypadkowych refaktorów.
3. Przed zmianą wskaż pliki i kryteria. Testuj poprawne działanie, odmowy, współbieżność, retry, offline i brak opłat odpowiednio do zadania.
4. Uruchom dostępne testy lokalne i darmowe CI, podaj rzeczywiste polecenia i wyniki. Nie twierdź, że test przeprowadzono gdy nie było środowiska. Nie umieszczaj sekretów w dowodach.
5. Uzupełnij dokumentację/ADR, otwórz PR, nie scalaj bez przeglądu. Raport: zmienione pliki, wymagania, testy PASS/FAIL/NOT RUN, ryzyka, następny krok. Nie wykonuj kolejnego zadania bez zlecenia.
## Polecenia planowane
Po utworzeniu projektu: ./gradlew lint test assembleDebug, ./gradlew connectedAndroidTest, testy emulatora Firebase wg docs/24-development-release.md. Obecnie brak kodu i wrappera; nie przedstawiaj tych poleceń jako wykonanych.

## Korekta AR-09 (U)
Nie projektuj centralnej bazy ani rejestru rodzin. Każda rodzina ma własną bazę na koncie rodzica, w wariancie Firebase osobny projekt Spark i dynamiczną konfigurację tego samego APK. Sprawdź G14 przed GO. Nie umieszczaj uprawnień administracyjnych w APK ani QR. Model zagrożeń uwzględnia właściciela infrastruktury i jego możliwość obejścia Rules; zgłoś ograniczenie zamiast obiecywać niezmienność wobec właściciela projektu.

## Po audycie
Używaj docs/04-business-rules.md, docs/28-traceability.md i docs/29-open-decisions.md. Nie traktuj MAP jako dowodu pokrycia ani PASS. P0-10 mierzy G12 po spike, P0-08 kończy P0 po G01–14. Zależne OD muszą być rozstrzygnięte przed implementacją. Nie rozpoczynaj żadnego kodu bez polecenia.

## Priorytet ankiety nr 6
Obowiązujące BR6-01–90 w docs/30-survey-6.md; docs/31-business-spec.md i docs/32-financial-algorithms.md rozwijają reguły z oznaczeniem P dla niezatwierdzonych szczegółów. W razie sprzeczności z wcześniejszym zapisem stosuj najnowszą jawną decyzję U, nie arbitralne założenie. Zachowaj wszystkie niesprzeczne wymagania, DEC-027 i NFR-COST-01. Testy w docs/33-edge-tests.md, macierz docs/28-traceability.md, pozostałe OD-R w docs/29-open-decisions.md. Wstrzymaj zależne zadanie przy nierozstrzygniętym P lub braku dowodu. Nie rozpoczynaj P0 bez odrębnego polecenia. Po P0 dopracuj kontrakty i schemat z ADR oraz uzyskaj akceptację, przed UI finalne logo i brakujące widoki. GO nie jest skutkiem samej dokumentacji.

## Projekt wizualny
Przed M1-02/M5-01 przeczytaj docs/35-visual-handoff.md oraz docs/34-ux-mockups.md; aktualne plansze docs/mockups/hifi/. Nie używaj małego PNG podglądu jako mastera. Wymagania U nadrzędne wobec copy i danych przykładowych. Sprawdź dostarczenie pełnych zasobów, osobne warianty ról, rozmiary dotyku, kontrast i wszystkie stany przed odbiorem. Bez GO żadnego UI ani prototypu bez polecenia.

## Status SRS 1.0 RC
Przed pracą sprawdź docs/36-srs-readiness.md i aktualne OD-R. RC nie upoważnia do implementacji ani P0. Wymagania U nadrzędne, nie interpretuj MAP jako PASS; pełne zasoby dostarczono; statyczny odbiór renderów i ról COM-14 zakończony; dostępność i lokalizacja wymagają testów. PR #1 i #2 scalone za zgodą; kolejne PR wymagają odrębnej zgody. Zachowaj DEC-027, NFR-COST-01 i BR6-90.

## DEC-029
Stosuj zatwierdzone R01–R10 w docs/37-execution-rules.md wraz z wcześniejszymi U. Szczegóły algorytmów 31/32, testy 38, macierz 28. Nie traktuj historycznych OD-R jako braku zgody biznesowej; nierozstrzygnięte kontrakty i dowody nadal blokują zależne prace. Brak P0 bez odrębnego polecenia, brak domeny bez GO. NFR-COST-01 i DEC-027 bez zmian.

## Aktualizacja wizualna
Czytaj 39-visual-review.md. COM-14 ma osobne warianty w hifi. Przed M1-02 sprawdź obecność pełnych PNG w docs/brand/assets/ względem brand/SHA256SUMS.txt; nie używaj podglądu jako mastera. Nie oznaczaj statycznej kontroli jako zaliczonych AC.

## DEC-030
Używaj wyłącznie zatwierdzonego mastera docs/brand/assets/logo-master.png i jego wariantów. Bez liścia na kominie, bez odtwarzania poprzedniej wersji. Manifest docs/brand/SHA256SUMS.txt dotyczy aktualnych 19 plików; SHA256SUMS-original.txt jest historyczny. Podgląd w SVG nie jest masterem. RC-03 i RC-04 zamknięte dokumentacyjnie. Żadnej implementacji ani P0 bez odrębnego polecenia.

## Lokalizacja (DEC-031 / FR-UI-34)
Nie umieszczaj tekstów widocznych dla użytkownika bezpośrednio w kodzie. Używaj stabilnych kluczy zasobów językowych także w komunikatach błędów, powiadomieniach, raportach, pomocy i dostępności. Kody domeny oraz wartości finansowe niezależne od locale. Angielski słownik domyślny i fallback; polski słownik kompletny. Nie tłumacz treści użytkowników automatycznie. Przy rozbudowie sprawdzaj AC-UI-22, plurals, argumenty i pseudolokalizację. Natywne zasoby Android to proponowany kierunek techniczny, nie upoważnienie do rozpoczęcia implementacji. Zero kosztów i STOP bez GO.

DEC-032: angielski domyślny/fallback, polski dodatkowy w MVP. Makiety pl są referencją układu, nie dowodem kompletności en. RC-04 nie zwalnia z AC-UI-22 ani pozostałych wymagań UI/A11Y.

## Po RC-06
PR #1/#2 scalono za zgodą; main aa1343f zweryfikowany. Stosuj plan GAP w 28 i kolejność P0 w 22/25. Przed każdym pakietem wymagaj odrębnej dyspozycji; nie twórz infrastruktury bez zgody. Nie interpretuj zatwierdzenia dokumentacji jako GO. 

## DEC-033 — formalna akceptacja SRS 1.0
DEC-033 (U): 2026-12-29 właściciel projektu formalnie przyjął SRS 1.0 jako specyfikację warunkową i zatwierdził scalenie PR #3. Akceptacja dotyczy dokumentacji, nie wykonalności technicznej, wydania APK ani GO. Zachowano 10 GAP z kryteriami odbioru, 185 AC + 14 G = 199 NOT RUN, 29 pakietów TODO, otwarte kontrakty/ADR i przegląd prywatności. DEC-027, NFR-COST-01 i DEC-032 pozostają obowiązkowe. Prototyp i implementacja STOP do odrębnej jawnej dyspozycji; nie tworzyć infrastruktury ani billing. Żadna propozycja P nie staje się automatycznie U.
