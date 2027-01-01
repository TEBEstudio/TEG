# Rejestr reguł biznesowych
Status: konsolidacja poaudytowa; U = zatwierdzone, P = proponowane. Nie ustanawia nowych reguł ani nie zastępuje szczegółowych UC. Przy rozbieżności najnowsza jawna decyzja U ma pierwszeństwo, następnie wymaganie domenowe; sprzeczność U/U zgłosić, nie rozstrzygać samodzielnie. P nie stanowi podstawy produkcyjnej implementacji bez akceptacji. Współdzielona księga oznacza księgę wewnątrz jednej rodziny, nigdy wspólną bazę wielu rodzin.
| ID | Status | Reguła | Źródło nadrzędne | Testy |
|---|---|---|---|---|
| BR-FAM-01 | U | Jedna niezależna baza na koncie głównego rodzica per rodzina, jeden APK; bez centralnego rejestru. | AR-08/09, DEC-027 | G14, AC-FAM-26 |
| BR-FAM-02 | U | Delegacje opiekunów, domyślna prywatność finansów rodzeństwa, indywidualne flagi funkcji. | FR-FAM-01–09 | AC-FAM-05/10/11/26 |
| BR-FAM-03 | U | Jednorazowy i odwoływalny QR, 5 min (DEC-038), wiele urządzeń, niezależne odłączenie; jedno aktywne konto na urządzeniu. | FR-FAM-13–19, AR-14–18 | AC-FAM-03/04/12–16, G02/G04 |
| BR-FAM-04 | U | Odzyskanie przez Google lub delegowanego zastępcę, transfer po autoryzacji i akceptacji, dezaktywacja zachowuje historię; trwałe usunięcie osobno i tylko bez historii (DEC-039). | FR-FAM-20–22, AR-19 | AC-FAM-17–20, G05 |
| BR-FAM-05 | U | Konfigurowalna podwójna zgoda ponad próg; pojedyncze rozpatrywanie zgłoszeń. | FR-FAM-06, FR-UI-25/26 | AC-FAM-06–09, AC-UI-13/14 |
| BR-FAM-06 | P | Dwie różne osoby, nie urządzenia; zmiana treści zeruje zgody, aktualna autoryzacja przed zapisem. Szczegóły progu, zmian polityki i rozbijania wniosków otwarte. | UC-FAMILY-005, AUD-11 | AC-FAM-07/08, G06 |
| BR-TASK-01 | U | Stawka domyślna lub indywidualna; limit indywidualny/rodzinny per dzień/tydzień/miesiąc albo bez limitu. | FR-TASK-01/03 | AC-TASK-01/03 |
| BR-TASK-02 | U | Zadanie wyłączne blokuje równoległy start; start/koniec zapisują czas; rezygnacja, anulowanie, opcjonalne wygaśnięcie. | FR-TASK-02–04 | AC-TASK-02/05/10 |
| BR-TASK-03 | U | Zdjęcie obowiązkowe/opcjonalne/wyłączone, komentarz i ocena przez uprawnionego rodzica; zmiana punktów, akceptacja, odmowa, poprawka. | FR-TASK-05/06 | AC-TASK-06/07/08 |
| BR-TASK-04 | U | Propozycja własnego zadania i stawki przez dziecko, rodzic przyjmuje/zmienia/odrzuca; propozycja nie jest wykonaniem. | FR-TASK-08, UC-TASK-002 | AC-TASK-09 |
| BR-TASK-05 | U/P | Historia prób i archiwizacja P; atomowość i idempotencja U. Dokładny cykl rezerwacji i blokad P. | FR-TASK-07/09, AR-32/37, AUD-12 | AC-TASK-04/07/11, G06 |
| BR-BANK-01 | U | Dwa rachunki dziecka: punkty bez odsetek, pieniądze w jednej walucie rodziny; brak kieszonkowego. | FR-BANK-01/04, DEC-005 | AC-UI-08, AC-INT-03 |
| BR-BANK-02 | U | Kantor tylko punkty → pieniądze; dodatnia całkowita liczba pełnych pakietów, migawka kursu, zgoda rodzica. | FR-EX-01–03, FR-UI-18 | AC-EX-01–04, AC-UI-08 |
| BR-BANK-03 | U | Wpłata rejestrowana przez rodzica lub na wniosek dziecka; wypłata na wniosek z potwierdzeniem fizycznego przekazania. | FR-BANK-02/03 | AC-BANK-01–04 |
| BR-BANK-04 | U | Odsetki od dziennych sald walutowych, miesięczna kapitalizacja, stopa rodzinna/indywidualna lub wyłączona; zaległe okresy przy synchronizacji pod warunkiem bezpiecznej weryfikacji. | FR-BANK-04, AR-33 | AC-INT-01–04, G07 |
| BR-BANK-05 | P | ACT/ACT, HALF_UP raz na miesiąc, daty efektywne, dokładne reguły zaległości i korekt — do zatwierdzenia. | AUD-14, 05-finances.md | AC-INT-01–04, G07 |
| BR-BANK-06 | U | Cele informacyjne i z wydzieleniem środków; przelewy między dziećmi za zgodą, funkcja opcjonalna. | FR-GROW-01, FR-BANK-05 | AC-GROW-01, AC-TR-01/02 |
| BR-BANK-07 | U | Pożyczka z/bez odsetek, limit indywidualny, spłata jednorazowa/ratalna i wcześniejsza; konfigurowalna reakcja na zaległość. | FR-LOAN-01–03 | AC-LOAN-01–05, G07 |
| BR-BANK-08 | P | Harmonogram rat, kolejność zaliczania spłat, naliczanie odsetek pożyczkowych, alokacje, waluta przelewów i wyjątki rezerwacji do zatwierdzenia. | AUD-15/16, 05-finances.md | AC-LOAN-01–05, AC-GROW-01, AC-TR-02 |
| BR-BANK-09 | U | Księga niezmienna w normalnych operacjach TEG, korekta odrębna, atomowość, idempotencja, walidacja w danych. Właściciel infrastruktury posiada techniczne uprawnienia administracyjne. | FR-BANK-06, AR-11/32/37, DEC-027 | AC-COR-01, AC-SEC-01/02, G06/G14 |
| BR-BANK-10 | P | Rezerwacje i saldo dostępne, brak ujemnego dostępnego salda, dokładne jednostki i granice arytmetyczne — parametry i wyjątki do przeglądu. | AUD-13/16/17, 05-finances.md | AC-EX-03, AC-BANK-04, AC-GROW-01 |
| BR-REP-01 | U | Historia, raporty indywidualne/zbiorcze wg uprawnień, porównania bez rankingów, CSV/PDF lokalnie, miesięczne podsumowania po synchronizacji. | FR-BANK-07, FR-REP-01–09 | AC-REP-01, AC-REP3-01–09 |
| BR-NOT-01 | U | Centrum z historią i odczytem, kategorie, cisza, przypomnienia, ogólne alerty Android warunkowo; WorkManager bez gwarancji natychmiastowości. | FR-NOT-01–07, AR-34 | AC-NOT-01–08, G10 |
| BR-GROW-01 | U | Osiągnięcia i XP opcjonalne, odznaki/własne definicje, punkty za zgodą, dodatnie premie z uzasadnieniem; brak rankingów i kar niezwiązanych z zadaniem. | FR-GROW-02–09 | AC-GROW3-01–06, G13 |
| BR-GROW-02 | U | Edukacja w dwóch trybach, kalkulatory, odsetki szacowane oddzielnie od księgowanych, prywatny feedback; wyzwania, budżet, quizy etap II. | FR-GROW-10–17 | AC-GROW3-07–12 |
| BR-DATA-01 | U | Firestore warunkowo tylko dane strukturalne, prywatny Drive, własne konta OAuth, preferowany drive.file, kompresja/EXIF, domyślnie 3 zdjęcia. | AR-07/21–26, FR-FAM-25/26 | AC-FAM-24/25, G08 |
| BR-DATA-02 | U | Szyfrowany wersjonowany ZIP/JSON, integralność, kopia przy starcie rodzica i ręczna, konfigurowalna retencja bez zakupu miejsca. | FR-FAM-24, AR-27–29 | AC-FAM-22/23, G09 |
| BR-DATA-03 | U | Offline odczyt i szkice, krytyczne operacje online, limit bez opłat, lokalne logi bez danych prywatnych i brak telemetrii. | FR-FAM-23, AR-13/26/30–40 | AC-FAM-21/27, AC-SEC-02, G01/G12 |
| BR-DEV-01 | U | Kotlin/Compose, Android 10+, jeden app, PR, podpisane APK, zero kosztów i GO przed domeną. | AR-01–06/41–54, NFR-COST-01 | G01/G11/G14 |
## Otwarte rozstrzygnięcia
AUD-04/11–18/20/21/25 oraz AUD-31: patrz 29-open-decisions.md. Status P utrzymany; nie wyznaczono domyślnych wartości kursów, stóp, kwot, harmonogramów, okresu ochronnego, algorytmu kluczy i retencji. Kontrakty operacji i fizyczne typy zostaną zatwierdzone po P0.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-01–90 stanowią normatywne rozszerzenie rejestru; wszystkie wcześniejsze propozycje rozstrzygnięte przez te decyzje są U w zakresie dokładnie zatwierdzonego znaczenia. Szczegółowe przejścia i obliczenia 31–32; pozostałe P i OD-R w 29.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.

## DEC-029
92 reguły wykonawcze w 37-execution-rules.md są normatywne wraz z BR6. W zakresie wcześniejszych P stosować zatwierdzone R01–R10, bez zmiany wcześniejszych niesprzecznych U. Techniczne rozwiązania i dowody nadal warunkowe.
