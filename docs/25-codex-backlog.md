# Backlog dla Codexa (P)

C19. Utworzenie wspólnego stanu i odczyt danych rodziny w przygotowanym środowisku testowym PASS na emulatorach. Do wykonania próba telefonów, scenariusz aktualizacji 0.9, bezpieczne rozstrzyganie konfliktów i walidacja operacji w usłudze. Automatyzacja własnego projektu rodziny AR-09 nadal otwarta. Bez wspólnego projektu produkcyjnego dla różnych rodzin.

C15. Weryfikacja restartu i odłączenia Android–Spark PASS. Pakiet [prób rodzinnych](../TESTY_QR.md) gotowy. Testy na fizycznych telefonach, pomiar czasu i AR-09 pozostają otwarte. Pozostałe moduły dziecka i drugi rodzic na kolejnym urządzeniu według NEXT_TASK.md.

C13, DEC-041. QR-01–03 częściowo wdrożone w family. Wspólny pakiet i pierwsza próba Android–Spark z fikcyjnym rodzicem i dzieckiem. Pozostają testy aparatów, czasu, restartów, limitów i pełnego zakresu ról. AR-09 otwarte. Jednorazowe uruchomienie Authentication w konsoli dotyczy tylko autoryzowanego projektu testowego.
## Kolejność DEC-038 w ramach GO-DEV

1. B-01. Wyłączyć demonstrację poza testami, zachować istniejącą rodzinę.
2. B-02. Usuwanie wyłącznie konta dziecka bez historii według DEC-039, AC-FAM-20 i testy integralności.
3. B-03. Regresja i stabilizacja wszystkich 20 scenariuszy BETA_PARENT.md. DEC-040 potwierdza przejście do prac wielourządzeniowych.
4. Po odbiorze zweryfikować automatyczne przygotowanie infrastruktury AR-09 bez billing, izolację i uprawnienia. Ewentualny konflikt do decyzji. Bez tworzenia zasobów chmurowych bez zgody.
5. Kamień milowy QR-01–03 w jednej aplikacji. Prosty skan przez Internet, ważność 300 s, cel <60 s, trwałe sesje, synchronizacja, odłączanie, ograniczenie funkcji dziecka. Próby USB i oddzielny prototyp nie spełniają odbioru.

6. Po pełnych testach rodzinnych wrócić do sugestii nawigacji i czytelności.

## Przygotowanie bazy rodziny — otwarte

[Firebase Management API](https://firebase.google.com/docs/projects/api/workflow_set-up-and-manage-project) i [Cloud Resource Manager](https://docs.cloud.google.com/resource-manager/reference/rest/v3/projects/create) obsługują tworzenie projektu z uprawnieniami właściciela. [Zgoda Firebase](https://firebase.google.com/docs/projects/use-firebase-with-existing-cloud-project) jest jednorazowa dla konta Google. Rodzic wyraża ją osobiście. Zgoda na konto, automatyzacja OAuth, zatwierdzenie zakresów, przygotowanie reguł i [weryfikacja Spark](https://firebase.google.com/docs/projects/billing/firebase-pricing-plans) wymagają odrębnej próby. Bez połączenia z kontem rozliczeniowym. Brak uprawnień lub niepotwierdzony plan zatrzymuje uruchomienie usług. Bez wspólnej bazy zastępczej.

## Plan bazowy i zależności
| ID | Zadanie | Wymagania | Obszar/pliki | Odbiór | Zależności |
|---|---|---|---|---|---|
| P0-01 | Bramka kosztów i narzędzia | AR-01–13,53 | 22,24; później spike/ | G01; wstępny kosztorys G12, nie PASS | brak |
| P0-02 | Parowanie i tożsamość dziecka | AR-14,17,36 | spike/auth, firebase/tests | G02 | P0-01 |
| P0-03 | Login dorosłego i sesje | AR-15–20 | spike/auth, firebase/tests | G03,G04,G05 | P0-01, P0-02 |
| P0-04 | Atomowe reguły TASK/BANK | AR-32,37 | spike/ledger, firebase/tests | G06 | P0-02,03 |
| P0-05 | Odsetki, pożyczki, XP | AR-33,37 | spike/periods, firebase/tests | G07,G13 | P0-04 |
| P0-06 | Drive i kopie | AR-21–29,35 | spike/drive | G08,G09 | P0-02, P0-03, P0-04 |
| P0-07 | Tło i wydania | AR-30,31,34,41–45 | spike/android | G10,G11 | P0-01, P0-04 |
| P0-09 | Niezależne projekty rodzin, bootstrap i aktualizacje reguł | AR-08/09 | spike/provisioning, docs/08/22 | G14 | P0-01–03 |
| P0-10 | Pomiar limitów na gotowych spike, jedna rodzina per projekt | NFR-COST-01, AR-13/30/31/53 | spike/metrics, docs/22 | G12 | P0-04–07, P0-09 |
| P0-08 | Decyzja GO/STOP | AR-53,54 | docs/22,26 | wszystkie G01–14 + akceptacja | P0-01–07, P0-09, P0-10 |
| M1-01 | Szkielet Gradle, Hilt, testy CI | AR-01–06,46–52 | app, gradle, .github | build/lint/unit | P0-08 |
| M1-02 | Design system i nawigacja | FR-UI-01–12,32–40 | designsystem, navigation | AC-UI-01/02/17–24 | M1-01 |
| M1-03 | Dane lokalne i stany sync | AR-10–13,30–32 | data/local, core | AC-UI-16/24, AC-FAM-21 | M1-01 |
| M1-04 | FAMILY onboarding i sesje | FR-FAM-03/04/10–22, AR-08/09 | feature/family, data/auth | AC-FAM-01–05,12–20, G14 regresja | M1-01–03 |
| M1-05 | Delegacje, flagi, kopie | FR-FAM-01/02/05–09/23–26 | feature/family, data/drive, firebase | AC-FAM-05–11,21–27 | M1-04 |
| M2-01 | Katalog i propozycje TASK | FR-TASK-01–09 | feature/tasks, domain | AC-TASK-01/03/09 | M1-05 |
| M2-02 | Start, limity, zdjęcia, poprawki | UC-TASK-001/002 | feature/tasks, data/drive | AC-TASK-02/05–08/10 | M2-01 |
| M2-03 | Księga i akceptacja zadania | FR-BANK-01, AR-37 | domain, data/firestore, firebase | AC-TASK-04/11, AC-SEC-01 | M2-02 |
| M2-04 | Skrzynka i preferencje | FR-NOT-01–07 | feature/notifications | AC-NOT-01–08 | M2-03 |
| M3-01 | Rachunki, wymiana pakietowa | FR-EX-01–03 | feature/bank, exchange | AC-EX-01–04 | M2-03 |
| M3-02 | Wpłaty/wypłaty, podwójna zgoda | FR-BANK-02/03, FR-FAM-06 | feature/bank, firebase | AC-BANK-01–04, AC-FAM-06–09 | M3-01 |
| M3-03 | Cele i przelewy | FR-GROW-01, FR-BANK-05 | feature/bank, grow | AC-GROW-01, AC-TR-01/02 | M3-02 |
| M3-04 | Odsetki i kalkulacje | FR-BANK-04 | domain, feature/bank | AC-INT-01–04 | M3-02 |
| M3-05 | Pożyczki i korekty | FR-LOAN-01–03, FR-BANK-06 | domain, feature/bank | AC-LOAN-01–05, AC-COR-01 | M3-04 |
| M4-01 | Raporty i eksport | FR-REP-01–09, FR-BANK-07 | feature/reports | AC-REP-01, AC-REP3-01–09 | M3-05 |
| M4-02 | Odznaki, premie, XP | FR-GROW-02–05,07–09 | feature/grow, domain | AC-GROW3-01–06 | M3-05 |
| M4-03 | Edukacja i kalkulatory, feedback | FR-GROW-10–13,16–17 | feature/grow | AC-GROW3-07–12 | M3-05 |
| M5-01 | Integracja UI i testy urządzeń | FR-UI-01–40 | app, androidTest | AC-UI-01–24, pełna regresja | M4-01–03 |
| M5-02 | Odbiór bezpieczeństwa i release | NFR-COST-01, AR-41–45 | docs, release | G01–14 ponownie, AC-SEC-02, podpis i restore | M5-01 |
## Szablon pojedynczego zadania
ID i cel; wymagania U i zaakceptowane P; zakres/poza zakresem; dokładne ścieżki po inspekcji repo; warunki wstępne; kroki; testy pozytywne/negatywne i komendy; kryterium odbioru; koszt i prywatność; ryzyka/ADR; raport faktycznych wyników. Jeden mały PR, bez zmian niezwiązanych. Zatrzymać się przy sprzeczności lub BLOCKED; nie oznaczać PASS bez wykonania. Nie przydzielać etapu II do MVP (wyzwania, budżet, quizy, przydzielanie zadań i terminy). 

## Zależności i pokrycie
29 pakietów. P0-08 jest bramką końcową pomimo numeru; P0-09 i P0-10 wykonuje się przed nią. G14 jest warunkiem GO, a nie funkcją opcjonalną. M1-05: kopie prototypować na danych syntetycznych, pełny restore i spójność księgi ponownie w M5-02 po BANK. Macierz 28-traceability.md uzupełnia odwołania w wierszach; przy podziale na małe PR przenieść powiązane testy i otwarte luki. Otwarte decyzje 29-open-decisions.md blokują zależne pakiety. Nie oznaczać P jako U i nie uruchamiać prototypu bez polecenia.

## Rozszerzenie odbioru po ankiecie nr 6
29 pakietów zachowanych. Wymagania BR6 i testy AC-BR6 obowiązkowo dodać do zadań zgodnie z 28 (90 wierszy). P0-04: AC-BR6-01–12,23–29 w zakresie G06; P0-05: 13–22,36–38, FV i G07/G13; P0-06: 30–31,33 w zakresie G08/G09; P0-07: 32,43 w G10/G11; P0-03: 41; P0-09: 40; P0-10: 39; P0-08: 42,44 w zakresie bramki i planu, nie gotowego UI. M4-01: 34–35. Wszystkie 44 AC w regresji M5, 42 obejmuje przegląd po P0 i przed UI. G12 skala 100 wykonań, 50 operacji dziennie, 10 dzieci/6 dorosłych/5 urządzeń per profil, rezerwa 50%, per projekt rodziny. G14: proces konfiguracji, przewodnik tylko po odrębnej akceptacji. Właściwa implementacja zależna od GO oraz uzgodnienia OD-R i kontraktów; wszystkie TODO/NOT RUN.

## Korekta audytu końcowego
M1-05 odpowiada za FR-FAM-01/02 (delegacje). M2-03: kontrakt księgi i rachunku punktowego, M3-01: pełny FR-BANK-01 (dwa rachunki, jedna waluta, bez odsetek punktowych i kieszonkowego). Przed P0-08 rozstrzygnąć kontrakty wymagane do wiarygodnych dowodów G; pozostałe kontrakty zależne zatwierdzić po P0 i przed właściwym pakietem M. Nie uznawać GO za odbiór wizualny; M1-02 wymaga pełnych zasobów i przeglądu zgodnie z 35. AC-BR6-42 jest przeglądem dokumentacji, nie testem runtime. Wszystkie 29 pakietów TODO.

## DEC-029 — rozszerzenie odbioru
29 pakietów bez zmian. Każdy pakiet dziedziczy reguły R i testy AC-R wg macierzy 28 i dokumentu 38. OD-R01: AC-R-01–03, P0-04; M1-05/M3-02 (G06). OD-R02: AC-R-04–06, P0-04; M2-01–03 (G06/G13). OD-R03: AC-R-07/08, P0-04/05; M1-04/M2-02/M3-01–05 (G06/G07). OD-R04: AC-R-09–11, P0-06; M1-05 (G08/G09). OD-R05: AC-R-12–14, P0-03/06/09; M1-04/05 (G05/G08/G09/G14). OD-R06: AC-R-15/16, M4-01 (regresja). OD-R07: AC-R-17/18, P0-05; M4-02 (G13). OD-R08: AC-R-19/20, P0-05; M3-04 (G07). OD-R09: AC-R-21–23, P0-05; M3-05 (G07). OD-R10: AC-R-24–26, P0-04/05; M3-03/05/M4-01 (G06/G07). P0 obejmuje wyłącznie dowody wykonalności, nie pełne wdrożenie domeny. Kontrakty techniczne po P0 i akceptacja przed zależnymi M. Wszystkie TODO; żaden test nie jest zaliczony. Regresja M5 obejmuje nowe scenariusze. Nie uruchamiać P0 bez odrębnego polecenia.

## DEC-031 — lokalizacja obowiązkowa
M1-02: od pierwszego komponentu wspólna strategia zasobów językowych, stabilne klucze, angielski słownik domyślny i fallback oraz kompletny polski słownik; nie hardkodować napisów. Wszystkie późniejsze pakiety z interfejsem, komunikatami, edukacją i raportami korzystają z tego kontraktu. M5-01: rozszerzony AC-UI-22, pseudolokalizacja, kontrola kompletności i argumentów, bez regresji kwot/formatów. Nie dodawać osobnego pakietu ani uruchamiać prac przed GO.

## Kolejność wykonania P0 — plan do akceptacji, bez uruchomienia
P0-01 → P0-02 → P0-03 → P0-09 → P0-04 → P0-05 → P0-06 → P0-07 → P0-10 → P0-08. Wczesne P0-09 ogranicza ryzyko fundamentalnego wymagania oddzielnej bazy per rodzina; zachowuje wszystkie zależności tabeli 25. Przed każdym pakietem osobna dyspozycja wykonania, potwierdzenie wymagań wejściowych i darmowych limitów. P0-01: najpierw sprawdzić dostępne lokalne narzędzia i oficjalne warunki bez opłat; bez tworzenia kont/projektów czy billing bez wyraźnej zgody na te działania. Używać wyłącznie danych syntetycznych. P0-02/03: dowody odmowy dostępu i izolacji tożsamości przed G14. P0-09: dwie niezależne infrastruktury i wspólny APK, bez centralnego rejestru. P0-04/05: dowody zaufanej atomowości i obliczeń, nie pełna domena. P0-06/07: prywatny Drive, backup, aktualizacja, opóźnienie tła. P0-10: realne pomiary per rodzina i >=50% rezerwy. P0-08: zebrać G01–14, wszystkie wyniki z dowodami, STOP przy FAIL/BLOCKED/braku akceptacji; dopiero oddzielne jawne GO umożliwia przejście do zatwierdzonych kontraktów i zależnych prac. Po każdym pakiecie raport wyników i decyzja o następnym. Żadnego P0 nie wykonano.
