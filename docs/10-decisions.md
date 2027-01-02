# Rejestr decyzji

### Doprecyzowanie DEC-041 (U, 2027-01-02)

Wyjątek dla jednego projektu testowego. Właściciel zatwierdził Get started w konsoli Authentication, logowanie anonimowe oraz e-mail i hasło, rejestrację klienta Android z publicznym kluczem klienta, Firestore Standard w Warszawie z regułami dostępu, fikcyjne konta, lokalny DPAPI dla hasła testowego rodzica i testy internetowe. Bez rozliczeń. Nie rozszerzać na inne rodziny.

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
Status: aktualizacja 2026-12-28. U = zaakceptowane; P = do przeglądu.
| ID | Decyzja U | Źródło specyfikacji |
|---|---|---|
| DEC-001 | Rodziny izolowane, jedna aplikacja, odrębne role | 02-users.md |
| DEC-002 | Katalog zadań, indywidualne stawki i limity, start/koniec, poprawki, zdjęcia, propozycje dziecka; przydział i terminy etap II | 03-requirements.md |
| DEC-003 | Firebase Spark warunkowo bez płatnych rozliczeń, tylko dane strukturalne; zdjęcia prywatne Drive | 08-architecture.md |
| DEC-004 | 0 zł kosztu infrastruktury, bez automatycznego przejścia na plan płatny | NFR-COST-01 |
| DEC-005 | Ankieta BANK: 18 odpowiedzi, pakiety wymiany zamiast minimum, brak kieszonkowego | 05-finances.md |
| DEC-006 | Ankieta FAMILY: wszystkie 26 odpowiedzi FR-FAM-01–26 | 02-users.md |
| DEC-007 | Android/APK, logowanie Google lub nazwa/hasło, QR/kod, 15 min domyślnie | FR-FAM-10–16 |
| DEC-008 | Delegacje, opcjonalna podwójna zgoda, konfigurowalna prywatność i flagi dzieci | FR-FAM-01–09 |
| DEC-009 | Wiele urządzeń, indywidualne odłączenie, odzyskanie i transfer właściciela, dezaktywacja | FR-FAM-17–22 |
| DEC-010 | Szkice offline, kopie Drive przy starcie i ręcznie, prywatne zdjęcia z retencją | FR-FAM-23–26 |
| DEC-011 | Ankieta nr 3: 32 odpowiedzi FR-NOT-01–07, FR-REP-01–09, FR-GROW-02–17 | 14-notifications.md, 15-reports.md, 16-grow.md |
| DEC-012 | Powiadomienia w aplikacji, Android tylko bez kosztów, konfiguracja i cisza, prywatny ekran blokady | 14-notifications.md |
| DEC-013 | Raporty indywidualne i zbiorcze, porównania bez rankingów, lokalny CSV/PDF, miesięczne podsumowania | 15-reports.md |
| DEC-014 | Opcjonalne odznaki i XP, punkty za zgodą, premie z uzasadnieniem, brak kar punktowych i rankingów | 16-grow.md |
| DEC-015 | Edukacja podstawowa/zaawansowana, kalkulatory, szacunek odsetek i informacja zwrotna | 16-grow.md |
| DEC-016 | Wyzwania, budżet oraz lekcje i quizy offline w etapie II | 09-roadmap.md |
| DEC-017 | Ankieta nr 4: 40 decyzji FR-UI-01–40 | 07-ui-ux.md |
| DEC-018 | Hybrydowy styl, zieleń/grafit, logo symbol + TEG, bez maskotki, Material 3 | 17-design-system.md |
| DEC-019 | Pięć zakładek wg roli, wspólna kolejka, indywidualne zatwierdzanie | 18-screen-catalog.md, 19-navigation.md |
| DEC-020 | Personalizacja, TalkBack, skalowanie, polski, telefon pionowy i tablet responsywny | 20-accessibility.md |
| DEC-021 | Ankieta nr 5: 54 decyzje AR-01–54 | 08-architecture.md |
| DEC-022 | Kotlin/Compose/Hilt, API29, MVVM i jeden app | 08-architecture.md |
| DEC-023 | Firestore Spark warunkowo, test deweloperski i osobne projekty rodzin (DEC-027), Room i niezmienna księga | 21-data-model.md |
| DEC-024 | Własny OAuth Drive, prywatne zdjęcia, szyfrowane kopie | 23-drive-backup.md |
| DEC-025 | WorkManager i odsetki przy synchronizacji, bez opłat | 22-feasibility-gate.md |
| DEC-026 | APK Releases, PR, darmowe CI, AGENTS.md i backlog | 24-development-release.md, 25-codex-backlog.md |

## Propozycje i pytania otwarte
P: szczegółowa macierz delegacji, zakres podwójnej akceptacji i ochrona przed obejściem, tryb odzyskania właściciela, reset logowania nazwą, model sesji, retencja i trwałe usuwanie, parametry szyfrowania/odtworzenia kopii (szyfrowanie obowiązkowe U), algorytmy finansowe, powiadomienia i techniczna wykonalność bez kosztów. Wszystkie wymagają przeglądu i/lub prototypu; brak zgody na płatny backend.

P po ankiecie nr 3: dokładne metryki i okresy, retencja skrzynki, domyślne interwały przypomnień, mechanizm Android, kryteria osiągnięć, XP, reguły symulacji i zakres delegacji premii. Do przeglądu; nie uznawać prototypu za wykonany.

P po ankiecie nr 4: dokładna paleta, typografia, komponenty, katalog i trasy ekranów, układ tabletów, stany, kryteria kontrastu i finalne logo. Nie uznawać makiet za gotową aplikację ani testów za wykonane.

P po ankiecie nr 5: model fizyczny, region, wersje zależności, namespace, kryptografia i odzyskanie klucza, mechanizmy loginu/sesji, okres ochronny, zaufane naliczanie i ACL Drive. Bramka NOT RUN. Nie wdrażać domeny bez dowodu i GO.

## Decyzje zastąpione
- P2P i wspólny plik bazy na Drive nie są kierunkiem MVP.
- Firebase Cloud Storage nie jest dopuszczony; zdjęcia poza Firebase.
- Minimalna liczba punktów wymiany zastąpiona wyborem całkowitej liczby pełnych pakietów (FR-UI-18).
- Logowanie wyłącznie Google zastąpione dwiema metodami.
- FCM jako kandydat MVP zastąpiony lokalnymi alertami i WorkManager (AR-34); zmiana wymaga nowej decyzji.
- Wspólny projekt produkcyjny zastąpiony osobną bazą rodziny (DEC-027).
- PDF raportów w MVP zamiast odłożenia; porównania opisowe dopuszczalne, rankingi niedopuszczalne.

## DEC-027 — korekta AR-09 (U, 2026-12-28)
Każda rodzina ma własną niezależną bazę na koncie głównego rodzica. Zastępuje wspólny projekt produkcyjny z ankiety nr 5. Firebase Spark warunkowo: projekt per rodzina, bez centralnego katalogu, jeden APK. Nie zatwierdza sposobu automatycznej inicjalizacji. Patrz 08 i G14 w 22.

## DEC-028 — ankieta nr 6 (U)
90 odpowiedzi BR6-01–90 w [30-survey-6.md](30-survey-6.md); łącznie 260 odpowiedzi. Starsze propozycje obowiązują tylko w części niesprzecznej z nowymi decyzjami. DEC-027 i NFR-COST-01 bez zmian. Szczegółowe P i kwestie techniczne pozostają w 29-open-decisions.md; brak GO. 

## DEC-029 (U) — OD-R01–10
Wszystkie 92 reguły zaakceptowane bez uwag: [37-execution-rules.md](37-execution-rules.md). 260 odpowiedzi ankiet pozostaje bez zmian. Techniczne kontrakty, dowody G01–14, odbiór wizualny i przegląd prywatności pozostają otwarte. Brak GO.

## DEC-030 (U) — ostateczny znak TEG bez liścia
Właściciel projektu zatwierdził swoją korektę: usunięcie liścia z komina domku. Wzorzec obowiązujący to pliki PNG przesłane przez właściciela do docs/brand/assets/ w rewizji 629bf3d86efad5e7e489017da2ca1310eb6aea61; nie odtwarzać starej wersji z liściem. Master rastrowy logo-master.png, warianty i ikony zgodnie z manifestem brand/SHA256SUMS.txt. 260 odpowiedzi i 92 reguły wykonawcze bez zmian. Akceptacja znaku nie oznacza odbioru renderów ani GO.

## DEC-031 (U) — łatwe tłumaczenie TEG
Właściciel wymaga łatwego tłumaczenia aplikacji na inne języki przez oddzielny plik lub zestaw plików słownika, bez ingerencji w logikę i układy. Uszczegółowienie FR-UI-34 (angielski domyślny i polski w MVP); szczegółowy kontrakt 07, proponowana technika Android 08, test AC-UI-22. Konkretne przyszłe języki, sposób ich wyboru oraz szczegółowy format zasobów nie są dodatkowo zatwierdzone. Bez płatnych usług. Liczniki 260 odpowiedzi, 92 reguły, 358 wierszy i 199 testów bez zmian; brak GO.

## DEC-032 (U) — angielski domyślny
Właściciel zmienił język domyślny TEG na angielski. Angielski stanowi kompletny słownik bazowy i fallback; polski pozostaje dodatkowym językiem MVP. DEC-032 zastępuje wcześniejszy wybór polskiego jako domyślnego, także w historycznych ankietach i decyzjach. FR-UI-34 i AC-UI-22 zachowują identyfikatory. Proponowane Android: values/strings.xml (en), values-pl/strings.xml (pl). Nie zmienia waluty rodziny ani dokumentacji polskojęzycznej; istniejące polskie makiety pozostają referencją wariantu pl. Brak GO.

## DEC-033 (U) — formalna akceptacja SRS 1.0
DEC-033 (U): 2026-12-29 właściciel projektu formalnie przyjął SRS 1.0 jako specyfikację warunkową i zatwierdził scalenie PR #3. Akceptacja dotyczy dokumentacji, nie wykonalności technicznej, wydania APK ani GO. Zachowano 10 GAP z kryteriami odbioru, 185 AC + 14 G = 199 NOT RUN, 29 pakietów TODO, otwarte kontrakty/ADR i przegląd prywatności. DEC-027, NFR-COST-01 i DEC-032 pozostają obowiązkowe. Prototyp i implementacja STOP do odrębnej jawnej dyspozycji; nie tworzyć infrastruktury ani billing. Żadna propozycja P nie staje się automatycznie U.


## DEC-034 — GO-DEV (U), 2026-12-31
Właściciel projektu jawnie zatwierdził „Zatwierdzam GO-DEV”. Zgoda obejmuje implementację funkcjonalnego MVP i testowanie deweloperskie na danych syntetycznych na gałęzi dev/functional-mvp, bez oczekiwania na zamknięcie wszystkich G01–14. Priorytet: działające zadania, panele rodzica/dziecka, punkty i ewidencja pieniędzy, następnie pozostałe funkcje. Zgoda obejmuje kolejne niezależne zadania bez osobnej dyspozycji i przygotowanie debug APK do testów. Nie obejmuje wydania produkcyjnego, rzeczywistych danych rodzin, nowych zasobów chmurowych bez zgody, billing, scalenia main ani zmiany zatwierdzonych reguł biznesowych. 
GO-DEV zastępuje wcześniejszy STOP przed implementacją i wymóg ukończenia P0 przed rozpoczęciem domeny/UI wyłącznie w tym zakresie. GO-RELEASE pozostaje osobną decyzją właściciela; kryteria G01–14 i AC nie zostają zaliczone ani usunięte. Odroczenie rozszerzonego audytu i zaawansowanego odzyskiwania dotyczy kolejności, nie wykreślenia wymagań. Podstawowe uprawnienia, izolacja danych, niezależna baza na koncie rodzica, zero kosztów, integralność księgi i brak sekretów pozostają obowiązkowe. Jeśli integracja nie jest jeszcze bezpieczna lub wykonalna, używaj lokalnego adaptera testowego lub emulatora, jawnie oznacz brak integracji; nie obchodź Rules. Kontrakty robocze zapisuj jako propozycje, nie zmieniaj decyzji U. Bloker konkretnej integracji nie zatrzymuje innych modułów. Częste commity i push bez force, pliki kontrolne i rzeczywiste wyniki testów; nie czekaj na runner, gdy dostępne testy lokalne.


## DEC-035 — Beta właściciela rodziny najpierw (U), 2026-12-31
Dyspozycja właściciela: dopracować do gotowości testowej wszystkie funkcje rodzica-założyciela na jednym urządzeniu, a dopiero po jego odbiorze rozpocząć połączenia innych urządzeń. Jest to zmiana kolejności realizacji, nie usunięcie funkcji dziecka, drugiego rodzica ani wymogu niezależnej infrastruktury rodziny. DEC-034 GO-DEV pozostaje w mocy; GO-RELEASE nieudzielony.
- Bieżący cel: instalowalny debug APK „Beta rodzica”, z kompletnym interfejsem i rzeczywiście działającymi lokalnie funkcjami właściciela według zatwierdzonych wymagań MVP, nie makietami i atrapami. Start od pustej lokalnej bazy z kreatorem założenia rodziny i ustawień, nie tylko od gotowej rodziny demonstracyjnej. Dane syntetyczne. Opcjonalny scenariusz demonstracyjny odseparowany od nowej rodziny.
- Wykorzystać obecny adapter SQLite i wydzielać kontrakty repozytoriów tak, by nie przepisywać UI/domeny przy późniejszej integracji Firebase. Testowe akcje dziecka i drugiego rodzica na tym samym urządzeniu mogą tworzyć realistyczne wnioski do oceny; wyraźnie oznaczyć symulację, nie uznawać jej za uwierzytelnienie lub drugi podpis produkcyjny. Nie wymuszać połączeń z drugim telefonem.
- Zakres odbioru rodzica: kreator rodziny, ustawienia właściciela, zarządzanie profilami i uprawnieniami, katalog i limity zadań, wszystkie decyzje oraz historia wykonań, indywidualne stawki, konta punktowe i pieniężne, kursy i wnioski, wpłaty, wypłaty, transfery i korekty, odsetki, pożyczki, cele, XP i odznaki, zdjęcia/komentarze, lokalny backup/restore, statystyki, raporty i eksport, ustawienia i lokalne powiadomienia. Stosować wymagania MVP i zatwierdzone reguły; elementy zależne wyłącznie od chmury (np. Drive, prawdziwa weryfikacja tożsamości, synchronizacja, parowanie i powiadomienia między urządzeniami) oznaczyć osobno jako odroczoną integrację, nie udawać PASS. Nie wdrażać funkcji etapu II bez decyzji.
- Dopracować pełną nawigację rodzica Start/Zadania/Bank/Rodzina/Więcej, ekrany zgodne z makietami, EN/PL, motywy, walidacje, stany puste/błędu, dostępność, trwałość po restarcie i migracje. Nie zostawiać martwych przycisków; zależne od integracji funkcje oznaczyć jawnie jako niedostępne w tej becie.
- Warunek przekazania Beta rodzica: APK z numerem wersji, instrukcja instalacji i krótki scenariusz odbioru, macierz funkcji właściciela z PASS/FAIL/NOT RUN i oddzielną listą odroczonych integracji. Testy JVM, lint, kompilacja, instrumentacja SQLite i realne przejścia po UI na emulatorze; regresja rozliczeń, restart i kopia/odtworzenie. Brak krytycznych błędów w lokalnych scenariuszach. Właściciel odbiera Beta rodzica osobno; dopiero jego jawna akceptacja uruchamia prace nad połączeniami innych urządzeń. Odbiór lokalny nie jest GO-RELEASE.
- Kontynuować autonomicznie małymi pakietami, commit/push często, bez force; przy nieznanym budżecie tokenów używać krótkich checkpointów, przed długim zadaniem zachować stan. Aktualizować NEXT_TASK.md, IMPLEMENTATION_STATUS.md, TEST_RESULTS.md. Nie angażować właściciela w rutynowe polecenia. Nie rozpoczynać nowych zasobów chmurowych, nie używać rzeczywistych danych rodzin, nie scalać main.
