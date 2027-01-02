# Beta rodzica na jednym urządzeniu

DEC-038/039, GO-DEV. DEC-040. Potwierdzono poprawne działanie sprawdzonych funkcji i wznowiono integrację. Zakres obejmuje testy lokalne na fikcyjnych danych. **DEC-037 dotyczy poprzedniej bety. Udokumentowane pełne próby ręczne 0/20**. Każdy wiersz wymaga sprawdzenia całego scenariusza w jednej wersji APK. PASS oznacza potwierdzony scenariusz, FAIL oznacza próbę z błędem, NOT RUN oznacza brak pełnego przebiegu. Testy częściowe w [TEST_RESULTS.md](TEST_RESULTS.md) dostarczają oddzielnych dowodów. Ten licznik jest niezależny od 35 etapów MVP, AC i G01–14.

| ID | Scenariusz do wykonania przez właściciela | Odbiór |
|---|---|---|
| 01 | Uruchom czystą instalację, załóż rodzinę i profil właściciela, wybierz walutę i potwierdź strefę. Po restarcie sprawdź ustawienia i brak danych demo. | NOT RUN |
| 02 | Przejdź przez Start, Zadania, Bank, Rodzinę i Więcej. Sprawdź powrót, stany puste i błędy w EN/PL, oba motywy, duży tekst i TalkBack. | NOT RUN |
| 03 | Dodaj i edytuj dwoje dzieci. Sprawdź izolację ich rachunków, wyłącz wybraną funkcję oraz dezaktywuj i przywróć profil z historią. Usuń po potwierdzeniu osobny pusty profil, sprawdź zachowanie drugiego dziecka oraz odmowę przy historii i saldzie 0. | NOT RUN |
| 04 | Nadaj i cofnij prawa drugiego opiekuna w symulacji. Sprawdź progi pojedyncze i dzienne, różne osoby oraz cofnięcie zgody przed wydaniem. | NOT RUN |
| 05 | Utwórz i zmień zadanie, stawkę i limity. Sprawdź rezerwację limitu i zachowanie warunków rozpoczętego zadania. | NOT RUN |
| 06 | Oceń wykonanie, zwróć do poprawy, odrzuć lub anuluj z uzasadnieniem. Sprawdź historię i pojedynczą nagrodę po ponowieniu. | NOT RUN |
| 07 | Sprawdź oba rachunki, dostępne środki, rezerwacje i historię po ponownym otwarciu aplikacji. | NOT RUN |
| 08 | Ustaw kurs rodzinny i wyjątek. Złóż wniosek na dwa pakiety, zmień kurs i zatwierdź po pierwotnym kursie. Wycofaj kolejny wniosek. | NOT RUN |
| 09 | Potwierdź wpłatę bezpośrednią i zgłoszoną. Zatwierdź wypłatę, sprawdź blokadę, wydaj raz i ponów zapis bez drugiego obciążenia. | NOT RUN |
| 10 | Sprawdź postęp obu typów celów, częściową blokadę, anulowanie, zakup i zwolnienie za zgodą. | NOT RUN |
| 11 | Wykonaj przelew między dziećmi. Powtórz próbę po dezaktywacji odbiorcy i sprawdź zwolnienie rezerwacji. | NOT RUN |
| 12 | Wprowadź korektę częściową i pełną z odniesieniem do oryginału. Sprawdź brak nadmiernej korekty i ujemnego salda. | NOT RUN |
| 13 | Zmień stopy rodziny i dziecka. Zamknij zaległe miesiące chronologicznie, także zerowe. Ponów po restarcie i sprawdź brak duplikatów. | NOT RUN |
| 14 | Ustal limit, przyjmij wniosek pożyczkowy, sprawdź harmonogram, wcześniejszą spłatę, zaległość i zamknięcie długu. | NOT RUN |
| 15 | Skonfiguruj XP, poziomy, odznaki i premię. Sprawdź przyznanie, odmowę i zachowanie historii po wyłączeniu. | NOT RUN |
| 16 | Sprawdź zdjęcie wykonania, komentarze i retencję przy nierozstrzygniętym zgłoszeniu. | NOT RUN |
| 17 | Utwórz lokalną kopię. Odtwórz na pustej bazie, porównaj salda i otwarte wnioski. Sprawdź odmowę przy uszkodzonej kopii. | NOT RUN |
| 18 | Porównaj statystyki i raport miesięczny z księgą. Otwórz eksport CSV i PDF i sprawdź korekty oraz przelewy wewnętrzne. | NOT RUN |
| 19 | Zmień ustawienia właściciela i powiadomień. Sprawdź zapis po restarcie, przypomnienie lokalne i odmowę uprawnień systemowych. | NOT RUN |
| 20 | Zainstaluj wersjonowane APK według instrukcji. Sprawdź aktualizację istniejącej bazy, restart i pełną regresję krytycznych operacji. | NOT RUN |

## Przegląd gotowości do prób 0.8.0-dev

TEG 0.8.0-dev (9), lokalna beta rodzica do odbioru. [Instrukcja](TESTY_TELEFON.md) i [lista 20 scenariuszy](BETA_PARENT.md). Regresja 134/134 PASS (26 JVM, 108 Android API 36, w tym 17 NavigationTest i 10 ProfileRemovalTest). SQLite v24. Aktualizacja z 0.7.0 z istniejącą rodziną lokalną i starszą bazą demo PASS. Brak wejścia do demo. Przełączanie profili w rodzinie lokalnej zachowane. Usuwanie wyłącznie nieaktywnych profili bez historii wymaga potwierdzenia blokadą telefonu. Fizyczna próba 0.8.0 i odbiór właściciela NOT RUN. Lokalny pakiet poza Git `android/physical/TEG-0.8.0-dev-9-A255599A.apk`.

Poniższe dowody są częściowe. Ostatnia kolumna wskazuje, na co zwrócić szczególną uwagę przy pełnym przebiegu z pierwszej tabeli. Nazwy odnoszą się do klas w androidTest. Dodatkowe przypadki JVM są w test. Wspólne wymagania dla każdej próby to fikcyjne dane, kontrola profilu przed decyzją i porównanie wyniku po restarcie.

| ID | Sprawdzany fragment | Priorytet próby ręcznej |
|---|---|---|
| 01 | FamilySetupTest, brak wejść do demo, migracja i trwałość konfiguracji | Klawiatura, wybór waluty, strefa i powrót z kreatora |
| 02 | NavigationTest, dwie role, rozmiar pięciu kart i ustawienia wyglądu | TalkBack, kolejność fokusu, komunikaty błędów i tekst 200% we wszystkich formularzach |
| 03 | ProfileRemovalTest, ProfileTest i NavigationTest, walidacja roku, izolacja, limity i cofnięcie dostępu | Edycja, zmiana profilu i powrót do archiwalnych danych |
| 04 | ApprovalTest, SavingsLedgerTest i FamilyQueueTest, próg dzienny oraz wydanie | Dwa profile symulowane, wycofanie zgody po zmianie uprawnień |
| 05 | WorkTest i ProposalTest, wyścig o zadanie i wersje ofert | Zmiana reguły w trakcie pracy i opis limitów |
| 06 | WorkTest i NavigationTest, nagroda po ocenie i historia | Zwrot, uzasadnienie, ponowna ocena z kolejki rodzinnej |
| 07 | PracticeLedgerTest, ponowienie i restart | Widok dostępnych środków i wyszukanie wpisu po dacie |
| 08 | ExchangeTest, RateTest i NavigationTest, dwa pakiety, migawka i konkurencyjne wnioski | Porównanie podsumowania starego i nowego kursu |
| 09 | CashTest i NavigationTest, potwierdzenie wpłaty z kolejki i osobne wydanie | Sprawdzenie salda pomiędzy zgodą a wydaniem |
| 10 | GoalsTest, ProgressTest i NavigationTest, oba typy celów, zakup i blokady | Anulowanie po częściowym odłożeniu i dostępność pieniędzy |
| 11 | TransferTest i NavigationTest, odbiorca i wycofanie blokady | Widoczność tego samego numeru u obu dzieci |
| 12 | CorrectionTest i NavigationTest, odniesienie do oryginału, pozostała kwota | Kolejne korekty do pełnej wartości, odmowa nadwyżki |
| 13 | SavingsLedgerTest, strefy, zmiany stóp i powtórzenie zamknięcia | Sprawdzenie miesięcy bez zmiany zegara telefonu |
| 14 | LoanLedgerTest i NavigationTest, limit, zgody, harmonogram, spłata i zaległość | Pełna spłata i stan zamkniętej umowy |
| 15 | GrowthTest i BadgeTest, XP, nagroda, odmowa i historia | Sprawdzenie obu widoków po wyłączeniu funkcji |
| 16 | WorkTest i BackupTest, zdjęcia oraz komentarze po roku i po odtworzeniu | Wybór obrazu z systemu, widoczność szkicu i autorzy wpisów |
| 17 | BackupTest i NavigationTest, weryfikacja integralności i próba odtworzenia | Zgodność sald i blokad z chwilą utworzenia kopii |
| 18 | ReportTest, DailyBalancesTest i NavigationTest, daty, korekty, przelewy i eksport | Czytelność długiego PDF i zgodność CSV na telefonie |
| 19 | InboxTest, cisza, ponowienie, cofnięcie i przypomnienia | Odmowa Androida, praca w tle, uśpienie oraz ponowna zgoda |
| 20 | Instalacja, start i regresja na emulatorze API 36 | Aktualizacja tej samej instalacji na urządzeniu, restart bez sieci |

## Integracje etapu C

Etap C wznowiony zgodnie z DEC-040. Odrębnych dowodów wymagają niezależna baza rodziny, uwierzytelnianie i parowanie, zdalne odwołanie sesji, zaufany czas i autoryzacja obliczeń, synchronizacja, prywatny Drive i powiadomienia między urządzeniami. Lokalna symulacja nie potwierdza tych właściwości ani GO-RELEASE.

## Dowody częściowe

- 01–20 — Etap B, 0.7.0-dev (8), kod 25e520d. Regresja 119/119 PASS (22 JVM i 97 Android API 36, w tym 16 prób NavigationTest). Pakiet lokalny `android/physical/TEG-0.7.0-dev-8-4EFB4F82.apk`. Aktualizacja z 0.6.0-dev (7) na API 36 przez adb install -r PASS. Profil Alfa, źródło wpłaty, saldo 60 zł, zgłoszone zadanie i komentarz pozostały w bazie. SQLite v23, 32 tabele łącznie z systemowymi, integrity_check ok, identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Podgląd PL na API 36 obejmował Start rodzica w jasnym motywie i Start dziecka przy szerokości 320 dp, tekście 200% i ciemnym motywie. Test automatyczny potwierdził zmianę kolorów ikon pasków systemu i ustawienia po restarcie. Właściciel zainstalował 0.6.0 i na razie nie zgłosił błędów. Próba fizyczna 0.7.0 NOT RUN. Odbiór właściciela 0/20.

- 01–20 — 0.6.0-dev (7), kod b8726f6. 112/112 testów automatycznych PASS. Aktualizacja 0.5.0-dev (6) → 0.6.0-dev (7) na API 36 przez `adb install -r` PASS. SQLite v23, 32 tabele łącznie z systemowymi, `integrity_check` ok i identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Po restarcie i przełączeniu na PL otwarto z kolejki zadanie z komentarzem dziecka. Odbiór właściciela nadal 0/20.

- 09–10, 18 — Wpłata zgłoszona przez dziecko i zakup z wydzielonego celu aż do wydania gotówki w NavigationTest. Przejście z kolejki do raportu rodziny pozostawia Bank bez wybranego dziecka. W serii z GoalsTest 5/5 PASS na API 36.

- 02, 20 — 0.6.0-dev, pierwszy pełny przebieg 111/111. Nagłówek i karty Start sprawdzone w PL, szerokość 320 dp, tekst 200%, motyw ciemny.

- 08 — Próba wymiany od ustawienia obu kursów po anulowanie drugiej rezerwacji oraz przegląd dowodów dla 20 scenariuszy.

- 02, 06–07, 09, 17–19 — Nawigacja według roli, Start z kolejką i raportem, wybór motywu oraz wyszukiwanie w zadaniach i historii banku. Kopie i strefa w Więcej.

- 02, 04, 06, 09 — FR-UI-20/21. Model wspólnej kolejki z filtrami, oddzielnym statusem wydania i weryfikacją roli właściciela.

- 16 — DEC-036. Komentarze i uzasadnienia są zachowane bez automatycznego usuwania. Historia rozróżnia autora.

- 18–20 — 0.5.0-dev (6). Raport rodziny, pliki CSV i PDF przez okno Android, skrzynka, zgoda systemowa i dostawa alertu PRIVATE sprawdzone na API 36. 105/105 testów. Migracja z 0.4.0-dev obejmuje 28 tabel i próbne odtworzenie poprzedniego archiwum. Telefon, długie uśpienie i odbiór właściciela NOT RUN.

- 19 — SQLite v23 i M2-04. Osobne ustawienia, historia 90 dni z dziennika, stan przeczytania, cisza i ponowne sprawdzenie decyzji. Zachowano odczyt archiwów v22.

- 18 — Raporty dziecka i rodziny z wyborem dat, porównaniem profili, wykresem i lokalnym eksportem CSV/PDF. Próbę wyboru folderu wykonać na telefonie.

- 18 — R06 i BR6-66–70. Obliczenia raportów z dat efektywnych i zdarzeń wykonania, bez zmiany księgi.

- 16, 17, 20 — 0.4.0-dev (5), 94/94 testów. NavigationTest potwierdza podgląd zdjęcia, zmianę retencji, zapis i odtworzenie próbne z użyciem Android Keystore. Po migracji v20 → v22 oryginalne kolumny 25 tabel bez zmian. Telefon i pełny odbiór NOT RUN.

- 17 — SQLite v22, lokalny ZIP/JSON bez obrazów. Zapis po weryfikacji, odtworzenie do oddzielnej pustej bazy. Klucz lokalny dla tej instalacji.

- 16 — Podgląd zdjęcia przy ocenie, wersje w historii, wybór trybu i limitu w katalogu, ustawienia retencji. Wybór pliku z systemowego okna pozostaje do próby ręcznej.

- 16 — SQLite v21, FR-TASK-05, AR-24/25 i R04-01/02. Szkic zdjęcia, walidacja zgłoszenia i retencja po decyzji. Bez Drive.

- 20 — APK 0.3.1-dev (4). Na API 36 przeszło 86/86 testów. W próbie aktualizacji z 0.2.0-dev przez 0.3.0-dev zachowano cztery profile i rozliczenia. Zadanie przekazane do oceny przed migracją dało po zatwierdzeniu jeden wpis +10. Odbiór właściciela i telefon fizyczny NOT RUN.

- 05–06 — sprawdzić w zakładce Propozycje wysłanie stawki 7 pkt, zmianę na 9 pkt przez rodzica i przyjęcie przez dziecko. Przed osobnym rozpoczęciem zadania i oceną saldo nie powinno się zmienić.

- 15 — GrowthTest, BadgeTest, WorkTest i NavigationTest.manualBadgeRequiresIndependentPointDecision. Zweryfikowano 1 XP także za bezpłatne wykonanie, zmianę poziomu, zachowanie XP po wymianie, premię, osiem kryteriów odznak, odmowę i niezależną zgodę na nagrodę. Ręcznie sprawdzić oznaczenie odznaki do przeglądu.

- 05–06 — WorkTest i NavigationTest.familyTaskFromCatalogToReviewAndHistory. Utworzenie rodzinnego zadania za 15 punktów z limitem jednego płatnego wykonania dziennie. Dziecko przesyła komentarz. Rodzic ustala 17 punktów przy ocenie. Sprawdzono historię i powiązanie wpisu punktowego z wykonaniem. Propozycje dzieci i załączniki pozostają osobno.

- 20 — wersjonowane APK 0.2.0-dev (2) i [instrukcja prób fizycznych](TESTY_TELEFON.md). Na API 36 sprawdzono instalację, aktualizację z 0.1-dev, zgodność danych w dziewięciu tabelach, restart i 71 testów automatycznych. Telefon właściciela NOT RUN.

- 04 — próg dzienny dziecka, suma wpłat i rezerwacji wypłat, ponowna walidacja przed wydaniem, zachowanie dwóch zgód po północy i po złagodzeniu ustawień. Drugi opiekun jest lokalną symulacją.

- 12 — CorrectionTest, LoanLedgerTest i NavigationTest.correctionFromHistoryRequiresSeparateReview. Pokryte kwoty częściowe, odwrócenie przelewu, odmowa przekroczenia wartości, brak środków, wymuszone wycofanie transakcji, podwójna zgoda i obsługa przez rodzica w historii. Ręcznie sprawdzić także komunikaty wstrzymania, korektę po zmianie miesiąca i wpływ na raport.

- 11 — NavigationTest.transferFromParentPermissionToReceiverHistory przechodzi od włączenia uprawnienia przez wybór odbiorcy, rezerwację 50 i akceptację rodzica do sald 10 i 50 oraz historii odbiorcy.

- 11 — TransferTest sprawdza izolację, ochronę celów, progi, wyłączenie, dezaktywację, limit salda, wycofanie obu wpisów przy błędzie i równoczesne ponowienie.

- 14 — NavigationTest.loanFromLimitToRepayment przechodzi w ekranach rodzica i dziecka od ustalenia limitu przez ofertę i zgody do pierwszej raty oraz wcześniejszej spłaty. Porównuje termin i kwotę pierwszej raty z harmonogramem i weryfikuje zapis w SQLite. Osobno sprawdzić ręcznie przypomnienie i częściowe potrącenie w terminie zaległości.

- 14 — sprawdzono brak potrącenia w terminie i bez zgody, częściowe potrącenie 30 ze 100 przy ograniczonym saldzie, wznowienie po zwolnieniu rezerwacji oraz cofnięcie uprawnień.

- 14 — LoanLedgerTest obejmuje wyścig o limit, wycofanie, odnowienie zgód po zmianie warunków, odebranie uprawnienia, odrzucenie spłaty, ochronę celu, nadpłatę i trwałość po restarcie.

- 14 — LoansTest sprawdza przeniesienie ułamków przez sześć spłat, zmianę długości harmonogramu, termin po krótkim miesiącu, wcześniejszą spłatę i zaległości.

- 01 i 13 — w ustawieniach właściciela zaplanuj zmianę strefy na następny miesiąc i anuluj ją przed terminem. Sprawdź odmowę dla nieprawidłowego identyfikatora oraz zachowanie wcześniejszych rozliczeń.

- 13 — NavigationTest otwiera szczegóły odsetek dziecka, przełącza na rodzica, zapisuje 5,25% i odczytuje 525 punktów bazowych na jutro. Testy SQLite dodatkowo sprawdzają migrację historii bez dat oraz wycofanie całej transakcji po błędzie księgowania.

- 13 — SavingsTest i SavingsLedgerTest pokrywają stopy, saldo z celami i rezerwacjami, zmianę czasu, trzy zaległe miesiące, zapis zerowy, ponowienie, współbieżność, cofnięcie dnia i limit salda.

- 01 — FamilySetupTest sprawdza start bez dzieci, ograniczenia właściciela, walutę, strefę, izolację i ponowne otwarcie SQLite. NavigationTest działa na rodzinie przygotowanej przez test bez wejścia do demo.
