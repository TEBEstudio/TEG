# Audyt dokumentacji TEG — 2026-12-28
Badana rewizja: e2788b52c893cc0c71ddb8d745289dca225e3a8e, PR #1 (otwarty). Zakres: 28 plików Markdown (README, AGENTS, docs/01–26), pięć ankiet i wcześniejsze ustalenia w rozmowie. Audyt statyczny dokumentacji, nie audyt kodu, nie test usług. Brak implementacji, brak uruchomienia prototypu. Werdykt: dokumentacja pozwala zaplanować izolowane eksperymenty P0 po osobnym zleceniu i przeglądzie; STOP dla produkcyjnej domeny. Nie zatwierdza automatycznie żadnego P.

## Śledzenie 170 odpowiedzi
18 + 26 + 32 + 40 + 54 = 170 odpowiedzi, nie 170 niezależnych wymagań. Wstępne TASK i wcześniejsze ustalenia dodatkowe. Kontrola identyfikatorów: FR-FAM 26, FR-NOT 7, FR-REP 9, FR-GROW-02–17 16, FR-UI 40, AR 54, BANK 14 wierszy scalających 18 decyzji. Nie wykryto brakującego numeru w sekwencjach ani powtórzenia ID w sprawdzonych tabelach. Wszystkie odpowiedzi mają reprezentację tematyczną; nie oznacza to pełnej jednoznaczności ani pokrycia testami.
| Ankieta | Pytania | Odniesienie |
|---|---|---|
| BANK | 01 | 05-finances: FR-BANK-01 |
| BANK | 02 | 05-finances: FR-EX-01 |
| BANK | 03 | 05-finances: FR-EX-01 |
| BANK | 04 | 05-finances: FR-EX-02 (korekta użytkownika: pakiety, nie minimum) |
| BANK | 05 | 05-finances: FR-EX-03 |
| BANK | 06 | 05-finances: FR-BANK-02 |
| BANK | 07 | 05-finances: FR-BANK-03 |
| BANK | 08 | 05-finances: FR-BANK-04 |
| BANK | 09 | 05-finances: FR-BANK-04 |
| BANK | 10 | 05-finances: 05-finances, wstęp: brak kieszonkowego |
| BANK | 11 | 05-finances: FR-GROW-01 |
| BANK | 12 | 05-finances: FR-BANK-05 |
| BANK | 13 | 05-finances: FR-LOAN-01 |
| BANK | 14 | 05-finances: FR-LOAN-02 |
| BANK | 15 | 05-finances: FR-LOAN-03 |
| BANK | 16 | 05-finances: FR-LOAN-01 |
| BANK | 17 | 05-finances: FR-BANK-06 |
| BANK | 18 | 05-finances: FR-BANK-07 |
| FAMILY | 1 | 02-users: FR-FAM-01 |
| FAMILY | 2 | 02-users: FR-FAM-02 |
| FAMILY | 3 | 02-users: FR-FAM-03 |
| FAMILY | 4 | 02-users: FR-FAM-04 |
| FAMILY | 5 | 02-users: FR-FAM-05 |
| FAMILY | 6 | 02-users: FR-FAM-06 |
| FAMILY | 7 | 02-users: FR-FAM-07 |
| FAMILY | 8 | 02-users: FR-FAM-08 |
| FAMILY | 9 | 02-users: FR-FAM-09 |
| FAMILY | 10 | 02-users: FR-FAM-10 |
| FAMILY | 11 | 02-users: FR-FAM-11 |
| FAMILY | 12 | 02-users: FR-FAM-12 |
| FAMILY | 13 | 02-users: FR-FAM-13 |
| FAMILY | 14 | 02-users: FR-FAM-14 |
| FAMILY | 15 | 02-users: FR-FAM-15 |
| FAMILY | 16 | 02-users: FR-FAM-16 |
| FAMILY | 17 | 02-users: FR-FAM-17 |
| FAMILY | 18 | 02-users: FR-FAM-18 |
| FAMILY | 19 | 02-users: FR-FAM-19 |
| FAMILY | 20 | 02-users: FR-FAM-20 |
| FAMILY | 21 | 02-users: FR-FAM-21 |
| FAMILY | 22 | 02-users: FR-FAM-22 |
| FAMILY | 23 | 02-users: FR-FAM-23 |
| FAMILY | 24 | 02-users: FR-FAM-24 |
| FAMILY | 25 | 02-users: FR-FAM-25 |
| FAMILY | 26 | 02-users: FR-FAM-26 |
| NOT/REP/GROW | 1 | 14-notifications: FR-NOT-01 |
| NOT/REP/GROW | 2 | 14-notifications: FR-NOT-02 |
| NOT/REP/GROW | 3 | 14-notifications: FR-NOT-03 |
| NOT/REP/GROW | 4 | 14-notifications: FR-NOT-04 |
| NOT/REP/GROW | 5 | 14-notifications: FR-NOT-05 |
| NOT/REP/GROW | 6 | 14-notifications: FR-NOT-06 |
| NOT/REP/GROW | 7 | 14-notifications: FR-NOT-07 |
| NOT/REP/GROW | 8 | 15-reports: FR-REP-01 |
| NOT/REP/GROW | 9 | 15-reports: FR-REP-02 |
| NOT/REP/GROW | 10 | 15-reports: FR-REP-03 |
| NOT/REP/GROW | 11 | 15-reports: FR-REP-04 |
| NOT/REP/GROW | 12 | 15-reports: FR-REP-05 |
| NOT/REP/GROW | 13 | 15-reports: FR-REP-06 |
| NOT/REP/GROW | 14 | 15-reports: FR-REP-07 |
| NOT/REP/GROW | 15 | 15-reports: FR-REP-08 |
| NOT/REP/GROW | 16 | 15-reports: FR-REP-09 |
| NOT/REP/GROW | 17 | 16-grow: FR-GROW-02 |
| NOT/REP/GROW | 18 | 16-grow: FR-GROW-03 |
| NOT/REP/GROW | 19 | 16-grow: FR-GROW-04 |
| NOT/REP/GROW | 20 | 16-grow: FR-GROW-05 |
| NOT/REP/GROW | 21 | 16-grow: FR-GROW-06 |
| NOT/REP/GROW | 22 | 16-grow: FR-GROW-07 |
| NOT/REP/GROW | 23 | 16-grow: FR-GROW-08 |
| NOT/REP/GROW | 24 | 16-grow: FR-GROW-09 |
| NOT/REP/GROW | 25 | 16-grow: FR-GROW-10 |
| NOT/REP/GROW | 26 | 16-grow: FR-GROW-11 |
| NOT/REP/GROW | 27 | 16-grow: FR-GROW-12 |
| NOT/REP/GROW | 28 | 16-grow: FR-GROW-13 |
| NOT/REP/GROW | 29 | 16-grow: FR-GROW-14 |
| NOT/REP/GROW | 30 | 16-grow: FR-GROW-15 |
| NOT/REP/GROW | 31 | 16-grow: FR-GROW-16 |
| NOT/REP/GROW | 32 | 16-grow: FR-GROW-17 |
| UI | 1 | 07-ui-ux: FR-UI-01 |
| UI | 2 | 07-ui-ux: FR-UI-02 |
| UI | 3 | 07-ui-ux: FR-UI-03 |
| UI | 4 | 07-ui-ux: FR-UI-04 |
| UI | 5 | 07-ui-ux: FR-UI-05 |
| UI | 6 | 07-ui-ux: FR-UI-06 |
| UI | 7 | 07-ui-ux: FR-UI-07 |
| UI | 8 | 07-ui-ux: FR-UI-08 |
| UI | 9 | 07-ui-ux: FR-UI-09 |
| UI | 10 | 07-ui-ux: FR-UI-10 |
| UI | 11 | 07-ui-ux: FR-UI-11 |
| UI | 12 | 07-ui-ux: FR-UI-12 |
| UI | 13 | 07-ui-ux: FR-UI-13 |
| UI | 14 | 07-ui-ux: FR-UI-14 |
| UI | 15 | 07-ui-ux: FR-UI-15 |
| UI | 16 | 07-ui-ux: FR-UI-16 |
| UI | 17 | 07-ui-ux: FR-UI-17 |
| UI | 18 | 07-ui-ux: FR-UI-18 |
| UI | 19 | 07-ui-ux: FR-UI-19 |
| UI | 20 | 07-ui-ux: FR-UI-20 |
| UI | 21 | 07-ui-ux: FR-UI-21 |
| UI | 22 | 07-ui-ux: FR-UI-22 |
| UI | 23 | 07-ui-ux: FR-UI-23 |
| UI | 24 | 07-ui-ux: FR-UI-24 |
| UI | 25 | 07-ui-ux: FR-UI-25 |
| UI | 26 | 07-ui-ux: FR-UI-26 |
| UI | 27 | 07-ui-ux: FR-UI-27 |
| UI | 28 | 07-ui-ux: FR-UI-28 |
| UI | 29 | 07-ui-ux: FR-UI-29 |
| UI | 30 | 07-ui-ux: FR-UI-30 |
| UI | 31 | 07-ui-ux: FR-UI-31 |
| UI | 32 | 07-ui-ux: FR-UI-32 |
| UI | 33 | 07-ui-ux: FR-UI-33 |
| UI | 34 | 07-ui-ux: FR-UI-34 |
| UI | 35 | 07-ui-ux: FR-UI-35 |
| UI | 36 | 07-ui-ux: FR-UI-36 |
| UI | 37 | 07-ui-ux: FR-UI-37 |
| UI | 38 | 07-ui-ux: FR-UI-38 |
| UI | 39 | 07-ui-ux: FR-UI-39 |
| UI | 40 | 07-ui-ux: FR-UI-40 |
| ARCH | 1 | 08-architecture: AR-01 |
| ARCH | 2 | 08-architecture: AR-02 |
| ARCH | 3 | 08-architecture: AR-03 |
| ARCH | 4 | 08-architecture: AR-04 |
| ARCH | 5 | 08-architecture: AR-05 |
| ARCH | 6 | 08-architecture: AR-06 |
| ARCH | 7 | 08-architecture: AR-07 |
| ARCH | 8 | 08-architecture: AR-08 |
| ARCH | 9 | 08-architecture: AR-09 |
| ARCH | 10 | 08-architecture: AR-10 |
| ARCH | 11 | 08-architecture: AR-11 |
| ARCH | 12 | 08-architecture: AR-12 |
| ARCH | 13 | 08-architecture: AR-13 |
| ARCH | 14 | 08-architecture: AR-14 |
| ARCH | 15 | 08-architecture: AR-15 |
| ARCH | 16 | 08-architecture: AR-16 |
| ARCH | 17 | 08-architecture: AR-17 |
| ARCH | 18 | 08-architecture: AR-18 |
| ARCH | 19 | 08-architecture: AR-19 |
| ARCH | 20 | 08-architecture: AR-20 |
| ARCH | 21 | 08-architecture: AR-21 |
| ARCH | 22 | 08-architecture: AR-22 |
| ARCH | 23 | 08-architecture: AR-23 |
| ARCH | 24 | 08-architecture: AR-24 |
| ARCH | 25 | 08-architecture: AR-25 |
| ARCH | 26 | 08-architecture: AR-26 |
| ARCH | 27 | 08-architecture: AR-27 |
| ARCH | 28 | 08-architecture: AR-28 |
| ARCH | 29 | 08-architecture: AR-29 |
| ARCH | 30 | 08-architecture: AR-30 |
| ARCH | 31 | 08-architecture: AR-31 |
| ARCH | 32 | 08-architecture: AR-32 |
| ARCH | 33 | 08-architecture: AR-33 |
| ARCH | 34 | 08-architecture: AR-34 |
| ARCH | 35 | 08-architecture: AR-35 |
| ARCH | 36 | 08-architecture: AR-36 |
| ARCH | 37 | 08-architecture: AR-37 |
| ARCH | 38 | 08-architecture: AR-38 |
| ARCH | 39 | 08-architecture: AR-39 |
| ARCH | 40 | 08-architecture: AR-40 |
| ARCH | 41 | 08-architecture: AR-41 |
| ARCH | 42 | 08-architecture: AR-42 |
| ARCH | 43 | 08-architecture: AR-43 |
| ARCH | 44 | 08-architecture: AR-44 |
| ARCH | 45 | 08-architecture: AR-45 |
| ARCH | 46 | 08-architecture: AR-46 |
| ARCH | 47 | 08-architecture: AR-47 |
| ARCH | 48 | 08-architecture: AR-48 |
| ARCH | 49 | 08-architecture: AR-49 |
| ARCH | 50 | 08-architecture: AR-50 |
| ARCH | 51 | 08-architecture: AR-51 |
| ARCH | 52 | 08-architecture: AR-52 |
| ARCH | 53 | 08-architecture: AR-53 |
| ARCH | 54 | 08-architecture: AR-54 |

## Ustalenia audytu
K = krytyczne dla architektury/bezpieczeństwa; W = wysokie dla specyfikacji/odbioru; S = średnie dla dopracowania. Status wszystkich OPEN. Zalecenia nie są nowymi decyzjami U.
| ID | Waga | Lokalizacja i problem | Zalecenie / kryterium zamknięcia |
|---|---|---|---|
| AUD-01 | W | 01,04,13: wizja, reguły i słownik pozostają szablonami | Uzupełnić, zidentyfikować źródło nadrzędne dla każdej reguły, zdefiniować sukces produktu; nie duplikować sprzecznych reguł |
| AUD-02 | W | 03 wstęp: Drive nadal kandydatem; 05 §3/15: wiele pakietów P mimo FR-UI-18; §12 PDF później mimo §17 | Usunąć stare brzmienie i oznaczyć U po późniejszej ankiecie; test n=2; aktualizować rejestr decyzji |
| AUD-03 | W | 11: szyfrowanie kopii P mimo AR-27; 14: FCM kandydat mimo AR-34; 12: współdzielone konto Google vs AR-21 | Ujednolicić: szyfrowanie U, lokalne alerty wybrane, FCM tylko przyszła zmiana; wspólne konto jako negatywny scenariusz, nie ścieżka dostępu |
| AUD-04 | W | 02: flagi wnioski rozpatrywane lub anulowane; 05: przelewy oczekujące anulowane P; brak reguły ogólnej | Macierz per funkcja/status, rezerwacja, anulowanie, zobowiązania; zgoda użytkownika |
| AUD-05 | K | 08/21: Firestore Rules nie wykonują dowolnej logiki, 10/20 odczytów zależnych i ograniczenia języka; miesięczne odsetki, harmonogramy, XP, projekcje | G06/G07/G13: dowód odrzucenia fałszywych kwot i niekompletnych historii, pomiar budżetu Rules; w razie FAIL rozważyć alternatywę z zaufanym wykonaniem bez billing |
| AUD-06 | K | 02/08/21: UID dorosłego może być wspólny dla urządzeń; revokeRefreshTokens działa na użytkowniku, nie na wybranym telefonie | G04: niezależna weryfikowalna tożsamość sesji, test starego tokena i podrobionego deviceId; brak obejścia |
| AUD-07 | K | 08: Firebase hasło używa e-maila, nie nazwy; nazwa->e-mail przed loginem może ujawnić dane | G03: dowód bezpiecznego mapowania, normalizacji/unikalności, resetu i linkowania; nie publikować indeksu prywatnych e-maili |
| AUD-08 | K | 02/21: zaproszenia i bootstrap właściciela, nieokreślona kontrola odczytu sekretu i atomowego przypisania UID | G02/G05: testy bootstrap, zamiana rodziny/roli, replay, równoczesne zużycie, listowanie; wysoka entropia; ograniczenia prób i kosztów |
| AUD-09 | K | 23/08: OAuth drive.file nie automatyzuje dostępu drugiego konta; dziecko może być właścicielem zdjęcia i rodzic nie może go trwale skasować | G08: udokumentować właściciela, ACL, prawo do usunięcia i read po zmianie roli, konta nadzorowane, zgody OAuth i ich odnowienie; nie udostępniać publicznie |
| AUD-10 | K | 23/21: zaszyfrowany backup nie dowodzi autentyczności księgi ani członkostwa; spójność snapshotu przy wielu zapisach otwarta | G09: rozróżnić odzyskanie telefonu i utratę chmury, zaufany import, integralność i autoryzacja, klucz odzyskiwalny; bez uniwersalnego prawa restore klienta |
| AUD-11 | W | 02/05: podwójna zgoda, próg i uprawnienia; brak reguł zapobiegających rozbijaniu wniosków, zmianie progu, zmianie ról, odwołaniu zgody w momencie wydania gotówki | Ustalić zakres i model zagrożeń, politykę zmian, ponowne potwierdzenie oraz stan przekazania; G05/G06 |
| AUD-12 | W | 03: limit wynagrodzeń, blokady przy poprawce, wygaśnięcie bez harmonogramu, okres na granicy tygodnia, wykonanie bez nagrody, równoległe zadania jednego dziecka | Zamknąć macierz stanów TASK, moment rezerwacji i zwolnienia, rozliczenie po północy, leniwe wygaśnięcie i testy wyścigu; nie tworzyć samoczynnie płatnego harmonogramu |
| AUD-13 | W | 03/05/21: brak formalnego kontraktu komend i błędów; operationId sam nie zapewnia unikalności źródła | Deterministyczny klucz źródło+typ, walidacja kompletu wpisów, kontrakt pre/post i błędów, mapowanie do testów |
| AUD-14 | W | 05: zasady odsetek ACT/ACT, HALF_UP, data efektywna, zero, stopa i zaległe miesiące są P; brak przypadków księgowania spóźnionego, strefy i zmian strefy | Zatwierdzić dokładną konwencję, golden vectors, odsetki a zaległe okresy i korekty; G07 |
| AUD-15 | W | 05: pożyczki P — granica pierwszego/ostatniego dnia, raty, kolejność alokacji, wcześniejsza spłata, zaległości, aneks i anulowanie | Ustalić daty, zaokrąglenia, rozkład rat, spłatę częściową i limit długu, testy liczbowe; G07 |
| AUD-16 | W | 05: cele i przelewy — dostępność, zwalnianie alokacji przy wypłacie, zgody, odbiorca dezaktywowany, korekta bez środków | Zdefiniować atomowe przejścia i wyjątki, politykę nieodwracalnego rozliczenia bez debetu |
| AUD-17 | W | 05/21: brak górnych granic kwot, punktów, stawek, liczby pakietów, czasu, długości pól; Int64 nie rozwiązuje przepełnienia po mnożeniu | Ustalić zakresy, jednostki ISO i waluty bez 2 miejsc dziesiętnych, sprawdzoną arytmetykę, testy graniczne |
| AUD-18 | W | 02/11: dezaktywacja vs trwałe usunięcie, dług i historia, kopie, lokalne dane offline, odłączenie konta Drive | Macierz retencji, usuwania/pseudonimizacji, konsekwencje i odpowiedzialność, procedura wyjścia z rodziny i likwidacji rodziny; ocena prywatności przed wydaniem |
| AUD-19 | W | 14/21: brak autoryzowanego mechanizmu tworzenia skrzynek odbiorców, naprawy outbox i cofnięcia uprawnień; nieograniczony fan-out | G05/G06/G10/G13: wykazać spójność, limit odczytów/zapisów, brak wycieku i duplikacji; retencja skrzynki |
| AUD-20 | W | 15: raporty historyczne alokacji, zadłużenia i statusów wymagają historii, której 21 nie opisuje w pełni | Rozstrzygnąć metryki, daty efektywne/księgowania, historię alokacji i rat, odtworzenie raportu na datę; testy z korektami |
| AUD-21 | W | 16/21: XP, wersje osiągnięć, status nagrody, konfiguracja własnych kryteriów; brak dowodu zaufanego wyliczania | Ustalić zdarzenia i klucze źródłowe, politykę korekt i wyłączeń, G13; brak finansowej nagrody bez zgody |
| AUD-22 | W | 18/19: brak wyraźnego widoku akceptacji zmienionej propozycji, autoryzacji Drive, odzyskania klucza kopii i aktualizacji obowiązkowej; C-16 i P-24–27 wymagają jawnych tras i zakresu | Dodać widoki/stany lub wskazać komponenty, akcje i trasy; przejść po wszystkich 68 widokach, uzupełnić niedostępne ścieżki |
| AUD-23 | S | 17/20: finalne logo, kontrasty, duże fonty i układy są P, nie testowane | zatwierdzić tokeny, wykonać makiety kluczowych ścieżek, test TalkBack/kontrast/tablet; nie blokuje izolowanego spike |
| AUD-24 | W | 25: P0-01 ma G12 przed istnieniem spike operacji; P0-03 G04 dzieci zależy od P0-02; G09 zależy od modelu księgi | Rozdzielić wstępny kosztorys i pomiar po spike; jawne zależności; dodać testy AC-REP-01, AC-SEC-02 i FR-BANK-07 do odbioru; macierz wymaganie→UC→test→zadanie |
| AUD-25 | W | 08/22: brak uzgodnionego limitu rodzin, urządzeń, retencji, wzrostu danych i obciążenia złośliwego | Ustalić skalę pilotażu i progi, uwzględnić egress, indeksy, Rules, OAuth, backup i odnowienie limitu; G01/G12; nie utożsamiać budżetu z twardym limitem |
| AUD-26 | W | 24: publiczne APK, weryfikacja dewelopera, status OAuth, klucz wydania i obowiązkowa aktualizacja | G11: sprawdzić Polska/urządzenia, limity dystrybucji, procedurę utraty klucza, zaufany manifest wersji; brak wymuszania opłat |
| AUD-27 | W | 11/23/24: brak kompletnej procedury incydentu, odzyskania klucza, rotacji/odwołania, aktualizacji zależności i ochrony lokalnego cache | spisać zagrożenia, reakcję, klucze, backup Android, dane w logach, dane dzieci i kontrolę eksportów; testy z utraconym urządzeniem |
| AUD-28 | W | 21: model P bez formalnego typu/pola wymagane/nullable/indeksów, ustawień scope per child, revision dla backupu i podziału projekcji | Po P0 doprecyzować schemat, kontrakty i reguły; nie implementować na ślepo |
| AUD-29 | S | 10: przerwy w tabeli DEC, mylące liczniki wcześniejszych komunikatów | Ujednolicić tabelę, podawać 24 testy BANK (nie 25), 115 scenariuszy AC łącznie plus 13 G; 170 odpowiedzi ≠ 170 testów |
| AUD-30 | W | 22/AGENTS: wszystkie G NOT RUN; brak pisemnej decyzji GO | Wykonać wyłącznie P0 po zleceniu; dowody, FAIL/BLOCKED, ADR i decyzja właściciela; żadnej domeny przed GO |

## Weryfikacja dostawców (statyczna, nie test)
- Firestore: https://firebase.google.com/docs/firestore/security/rules-structure oraz https://firebase.google.com/docs/firestore/security/rules-conditions — limity odczytów pomocniczych 10 dla pojedynczej operacji/zapytania, 20 dla transakcji/batch (również 10 na operację); Rules nie są filtrami. https://firebase.google.com/docs/firestore/quotas i https://firebase.google.com/docs/firestore/pricing — darmowe limity oraz koszt odczytów reguł/indeksów. Spark bez billing; ponowna kontrola przed P0.
- Auth: https://firebase.google.com/docs/auth/admin/manage-sessions — odwołanie tokenów na poziomie UID; https://firebase.google.com/docs/auth/android/password-auth — e-mail/hasło. Wnioski AUD-06/07 nie są dowodem niewykonalności wszystkich alternatyw.
- Drive: https://developers.google.com/workspace/drive/api/guides/api-specific-auth ; https://developers.google.com/workspace/drive/api/guides/manage-sharing ; https://developers.google.com/workspace/drive/api/guides/delete — uprawnienia pliku i własność niezależne od TEG. https://developers.google.com/identity/protocols/oauth2 — w trybie Testing dla zewnętrznych aplikacji refresh token przy zakresach Drive może wygasać po 7 dniach; sprawdzić status produkcyjny, konta nadzorowane i ponowne zgody.
- Android: https://developer.android.com/developer-verification/guides/limited-distribution — ograniczona dystrybucja do 20 autoryzowanych urządzeń, sprawdzić aktualną dostępność i zasady w Polsce. APK na Releases nie jest dowodem możliwości darmowej masowej dystrybucji.

## Plan zamknięcia (P)
A: poprawki bez nowych decyzji (AUD-01/02/03/29 w części bezspornych treści); jedna dokumentacyjna zmiana, bez kodu. B: zatwierdzić zwarte decyzje biznesowe AUD-04/11–18/20/21/25 (nie przepytywać ponownie o 170 odpowiedzi). C: P0 z priorytetem G02–09 (największe ryzyko), po zgodzie na środowisko testowe, oraz pozostałe G; poprawić zależności AUD-24. D: kontrakty danych i ekranów AUD-13/19/22/23/26–28 po wynikach, macierz pokrycia i ADR. E: GO wyłącznie po zamknięciu blockerów i dowodach. Nie scalać PR bez przeglądu.
## Stan
115 scenariuszy AC (11 TASK, 24 BANK, 80 w 12-testing), 13 G, żaden wykonany. 68 widoków logicznych. Audyt nie stwierdza zgodności prawnej ani bezpieczeństwa aplikacji, bo nie istnieje kod. Nie zmieniono wymagań U/P. Lista 30 ustaleń to robocze grupy problemów, nie pomiar liczby wszystkich defektów. 

## Aneks po audycie — korekta AR-09 (U)
Pierwotna rewizja audytu i jej liczniki pozostają historyczne. Użytkownik odrzucił wspólną bazę dla wielu rodzin. Obowiązuje jedna niezależna baza na koncie rodzica per rodzina. AUD-25: skala dotyczy obciążenia jednej rodziny i limitów projektów na konto, nie sumowania wszystkich rodzin w jednej bazie. Nowe AUD-31 (K): inicjalizacja własnego projektu, dynamiczny APK, Auth/OAuth, aktualizacja Rules, odzyskanie i przekazanie własności, granica zaufania wobec administratora projektu. Zamknięcie: G14 PASS i akceptacja procesu. Obecnie 14 G NOT RUN; STOP bez zmian. Nie oznacza wykonania pozostałych poprawek audytu.

## Aneks — poprawki bezsporne
AUD-01: uzupełniono 01/04/13. AUD-02/03: ujednolicono pakiety, PDF, Drive, szyfrowanie i lokalne alerty; pozostałe mechanizmy nadal P. AUD-24: poprawiono zależności i dodano P0-10, G14 w GO, AC-REP-01 i AC-SEC-02; macierz 28 wskazuje luki zamiast pozornego pokrycia. AUD-29: ujednolicono tabelę decyzji i liczniki. AUD-25/31: budżet per rodzina, G14 otwarty. Pozostałe AUD nie są zamknięte; rejestr OD w 29. Bieżące liczniki: 115 AC + 14 G = 129, 29 pakietów, wszystkie NOT RUN/TODO. Raport pierwotny zachowany historycznie. Nie wykonano testów ani implementacji.

## Aneks — status po ankiecie nr 6
90 odpowiedzi U (DEC-028), reguły 30–32, 44 dodatkowe AC w 33. Aktualne 260 odpowiedzi, 266 wierszy śledzenia, 159 AC + 14 G = 173 pozycje planu, wszystkie NOT RUN. Wcześniejsze liczniki historyczne.
| AUD | Status po dokumentacji |
|---|---|
| 01–03,29 | poprawki dokumentacyjne wykonane w poprzednim etapie; starsze zapisy czytać z aktualizacjami normatywnymi |
| 04 | reguła U BR6-01/02; implementacja/test niewykonane |
| 11–12,14–18,20–21 | kierunki biznesowe zatwierdzone BR6-03–77; szczegóły OD-R01–10 nadal otwarte, dowody NOT RUN |
| 24 | backlog i macierz rozszerzone, 90 nowych mapowań; kompletność testów nadal do przeglądu |
| 25 | skala i rezerwa U BR6-78–82; G12 NOT RUN |
| 05–10,31 | model zaufania i kierunek instalacji U BR6-83–86; bezpieczne rozwiązania techniczne niezweryfikowane, G02–09/G14 NOT RUN |
| 13,19,28 | kontrakty i schemat po P0, ADR i akceptacja (BR6-87) |
| 22–23 | logo i widoki wyjątkowe przed UI (BR6-88), nie wykonano |
| 26–27 | kierunek procedur kopii/odzyskania i utraty podpisu U, szczegółowe procedury/zgodność/G11 otwarte |
| 30 | BR6-90: STOP, 0/14 bramek wykonanych |
Nie zamykać ustaleń technicznych na podstawie samych nowych decyzji. Dokument 29 jest aktualnym rejestrem pozostałych kwestii.

## Aneks SRS 1.0 RC
Aktualny raport: [36-srs-readiness.md](36-srs-readiness.md). Korekty 1070ebf i 8439459 usuwają wskazane sprzeczności i aktualizują 18 wierszy macierzy. Nie zamknięto pełnego odbioru wizualnego, OD-R i wykonalności. Wcześniejsze liczniki i statusy odnoszą się do dat ich zapisania. Nie wydano SRS 1.0; brak GO i brak prototypu.

## DEC-029
Akceptacja biznesowa wszystkich 10 grup OD-R (92 reguły) zakończona. 37/38, rozszerzenie 31/32/22/28/25. Techniczne i prawne dowody, odbiór wizualny, zasoby oraz PR nadal otwarte; aktualny raport 36. 199 pozycji NOT RUN. Nie wydano SRS 1.0, brak GO.
