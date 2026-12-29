# BANK / EARN / EXCHANGE / GROW — specyfikacja finansowa SRS

Status: wymagania U zatwierdzone przez użytkownika 2026-12-28; P = szczegół projektowy do przeglądu, nie zatwierdzona reguła. Wszystkie funkcje poniżej planowane w MVP (P: kolejność wdrażania w podetapach). TEG ewidencjonuje środki przechowywane przez rodziców, nie wykonuje przelewów bankowych. Brak automatycznego kieszonkowego (U).

## 1. Wymagania i konfiguracja

| ID | Wymaganie (U) |
|---|---|
| FR-BANK-01 | Jedna waluta rodziny wybierana przez rodzica; każde dziecko ma rachunek punktowy i pieniężny. |
| FR-EX-01 | Wymiana wyłącznie punktów na pieniądze, zawsze zatwierdzana przez rodzica. |
| FR-EX-02 | Stały pakiet punktów o ustalonej wartości pieniężnej, edytowalny przez rodzica; konfiguracja domyślna i indywidualna. Dziecko wybiera dodatnią całkowitą liczbę pełnych pakietów (FR-UI-18); nie jest to minimum pozwalające na dowolną liczbę punktów. |
| FR-EX-03 | Kurs i wielkość pakietu obowiązujące w chwili złożenia wniosku pozostają niezmienne dla tego wniosku. |
| FR-BANK-02 | Wpłata z inicjatywy rodzica lub na wniosek dziecka. |
| FR-BANK-03 | Wypłata na wniosek dziecka, z potwierdzeniem faktycznego przekazania przez rodzica. |
| FR-BANK-04 | Oprocentowanie wyłącznie rachunku pieniężnego: domyślne rodzinne, indywidualny wyjątek lub wyłączenie. Saldo dzienne, kapitalizacja miesięczna. |
| FR-GROW-01 | Cele informacyjne oraz cele z wydzieleniem środków. |
| FR-BANK-05 | Przelewy między dziećmi za zgodą rodzica, funkcja możliwa do wyłączenia. |
| FR-LOAN-01 | Pożyczki oprocentowane i nieoprocentowane od rodziców, indywidualny limit zadłużenia. |
| FR-LOAN-02 | Spłata jednorazowa lub raty, także wcześniejsza spłata. |
| FR-LOAN-03 | Konfigurowalna reakcja na zaległość. |
| FR-BANK-06 | Korekta osobną operacją, pełna historia. |
| FR-BANK-07 | Historia, miesięczne zestawienia i eksport. |

P: konfiguracja dziedziczona per parametr (brak wyjątku = rodzinny; zero/wyłączone to jawne wartości). Walutę ISO 4217 wybiera się przy tworzeniu rodziny; po pierwszym zapisie pieniężnym zmiana wymaga odrębnej migracji, nie przelicza historii. Punkty całkowite, kwoty walutowe całkowite w najmniejszej jednostce waluty; stopy w punktach bazowych (500 = 5%). Bez float w księgowaniu. Przykładowe 1000 pkt / 200 PLN i 5% nie są ustalonymi wartościami domyślnymi.

## 2. Księga i niezmienniki (P)

Księga append-only, saldo wyliczalne z wpisów; cache salda aktualizowany atomowo z wpisami. Każda operacja ma operationId (idempotency key), familyId, aktora, rodzaj, czas zatwierdzenia po stronie zaufanej usługi, referencję źródła i wpisy na rachunkach. Osobne jednostki punktowe i pieniężne; nie sumować ich. Przelew ma obciążenie i uznanie tej samej waluty; wymiana dwa powiązane wpisy odrębnych jednostek. Wypłaty/uznania mają wskazane źródło lub cel (rodzic/domowy bank). Kwoty dodatnie na wejściu, znak wynika z typu wpisu. Saldo dostępne = saldo zaksięgowane minus aktywne rezerwacje i środki wydzielone; nigdy ujemne. Zadłużenie odrębne od salda oszczędności. Rezerwacje nie są transakcjami. Odsetki oszczędności obejmują całe zaksięgowane saldo, także środki zarezerwowane i wydzielone. Operacje krytyczne online, atomowe i odporne na ponowienia; brak potwierdzenia serwera oznacza brak sukcesu. Zakaz bezpośredniej edycji salda przez dziecko i modyfikacji historii przez dowolnego klienta.

## 3. UC-EX-001 — kantor
Aktorzy: dziecko, rodzic. Warunki: aktywny profil, kurs i pakiet > 0, wystarczające dostępne punkty.
1. U: dziecko wybiera całkowitą liczbę pełnych pakietów n >= 1 (FR-UI-18); nigdy część pakietu. Górna granica techniczna do zatwierdzenia.
2. System pokazuje n * packetPoints oraz n * packetMoneyMinor, zapisuje migawkę kursu i rezerwuje punkty atomowo.
3. Rodzic akceptuje albo odrzuca; dziecko może wycofać oczekujący wniosek (P).
4. Akceptacja obciąża punkty, uznaje rachunek pieniężny i usuwa rezerwację w jednym zatwierdzeniu. Odrzucenie/anulowanie zwalnia rezerwację bez księgowania.
Wyjątki: zmiana kursu nie zmienia wniosku; brak środków lub niepełny pakiet blokuje złożenie; ponowienie nie duplikuje transakcji. Przykład: pakiet 1000 pkt = 200 PLN, saldo 1111 pkt: wymiana 1000, pozostaje 111 pkt; nie wolno wymienić 1111. Dwa pakiety = 2000 pkt i 400 PLN, jeśli dostępne jest co najmniej 2000 pkt.
Stan końcowy: APPROVED/REJECTED/CANCELLED, historia i powiadomienie.

## 4. UC-BANK-001 — wpłata
Dziecko podaje kwotę i opis źródła, system tworzy PENDING; rodzic potwierdza faktyczne przyjęcie pieniędzy i księguje uznanie lub odrzuca. Rodzic może bezpośrednio zarejestrować już przyjętą wpłatę. P: różnica kwoty wymaga jawnego potwierdzenia skorygowanego wniosku lub jego odrzucenia i nowej wpłaty; bez cichej zmiany. Brak fizycznego przekazania = brak księgowania.
## 5. UC-BANK-002 — wypłata
Dziecko wybiera kwotę i opcjonalny cel; system rezerwuje dostępne środki. Rodzic może odmówić albo zatwierdzić i następnie potwierdzić fizyczne przekazanie. P: PENDING -> APPROVED_AWAITING_HANDOVER -> COMPLETED; tylko COMPLETED obciąża saldo. Odrzucenie lub anulowanie przed przekazaniem zwalnia rezerwację; po przekazaniu tylko korekta. P: rodzic może anulować zaakceptowany, ale niewydany wniosek z uzasadnieniem. Nie zezwalać na podwójną wypłatę. Historia odróżnia zatwierdzenie od wydania gotówki.

## 6. UC-BANK-003 — odsetki miesięczne
U: odsetki od dziennych sald i miesięczna kapitalizacja. P: konwencja ACT/ACT, saldo na koniec każdego dnia kalendarzowego w strefie rodziny (strefa ustalona przy konfiguracji); dla dnia d: balanceMinor(d) * rateBps(d) / (10000 * daysInYear(d)), 365 lub 366. Suma dokładnych wartości dziennych za miesiąc, zaokrąglenie HALF_UP do jednostki minimalnej dopiero raz na koniec. Stopa zmienia się od następnego dnia lokalnego (P), bez wstecznej zmiany. Odsetki księgowane z datą efektywną pierwszego dnia następnego miesiąca; wchodzą do salda do kolejnych odsetek. Wpis unikalny (accountId, YYYY-MM), także rejestr okresu zerowego. Przykład 1000 PLN przez 30 dni w roku 365-dniowym przy 5%: 4,11 PLN. Zmiany salda w miesiącu uwzględniać po dniach, nie przez ostatnie saldo. Gdy aplikacja nie była używana, P: przy pierwszej autoryzowanej synchronizacji rozliczyć zaległe miesiące chronologicznie przed kolejną operacją finansową; odróżnić datę efektywną i faktyczne zaksięgowanie. Nie obiecywać pracy harmonogramu w tle bez darmowego zaufanego mechanizmu. Korekta nie zmienia zamkniętej historii wstecz; ewentualne wyrównanie odsetek osobną operacją (P). Algorytm i egzekwowanie autoryzacji muszą przejść prototyp na bezpłatnej architekturze; nie ufać zegarowi dziecka.

## 7. UC-GROW-001 — cele
Dziecko lub rodzic tworzy cel z nazwą, kwotą, opcjonalnym terminem (P). Tryb informacyjny pokazuje postęp na podstawie salda, nie rezerwuje pieniędzy; nie sumować postępu kilku celów jako niezależnych środków. Tryb wydzielony: alokacja z dostępnego salda, nie zmienia całkowitego salda; środki nie są dostępne do zwykłej wypłaty. U (BR6-41–44): dziecko samodzielnie alokuje z dostępnego salda; zwolnienie wymaga zgody rodzica. Osiągnięcie celu nie zwalnia środków. Zakup z celu to jedna powiązana wypłata po zgodzie i potwierdzeniu fizycznego przekazania. Nie zwalniać alokacji automatycznie przy zamknięciu; szczegóły rezerwacji i zamknięcia w OD-R10. Cele mogą być archiwizowane.

## 8. UC-BANK-004 — przelew między dziećmi
P: w MVP tylko rachunki pieniężne tej samej rodziny. Dziecko wybiera odbiorcę, kwotę, opis; funkcja musi być włączona, środki dostępne. Wniosek rezerwuje kwotę; rodzic zatwierdza atomowe obciążenie i uznanie lub odrzuca i zwalnia rezerwację. Nie ujawniać nadawcy salda odbiorcy. Wyłączenie funkcji blokuje nowe wnioski; P: oczekujące anulowane i rezerwacje zwolnione. Brak przelewów między rodzinami.

## 9. UC-LOAN-001 — udzielenie pożyczki
Dziecko składa wniosek o kwotę i cel; rodzic ustala kwotę, stopę (0 dopuszczalne), termin, jednorazową spłatę lub harmonogram rat oraz politykę zaległości. P: dziecko akceptuje przedstawione warunki przed uruchomieniem; odrzucenie warunków bez wypłaty. Sprawdzenie indywidualnego limitu łącznego niespłaconego kapitału wraz z nową pożyczką atomowo przy uruchomieniu. P: limit 0 wyłącza nowe pożyczki; obniżenie poniżej istniejącego zadłużenia nie przyspiesza spłaty. Uruchomienie tworzy umowę, saldo kapitału, harmonogram i uznanie konta walutowego (rodzic potwierdza środki oddane do dyspozycji). Nie księgować gotówki drugi raz przy późniejszej wypłacie z tego konta.
P: oprocentowanie stałe w umowie; proste odsetki od niespłaconego kapitału za dni ACT/ACT, bez kapitalizowania długu, bez opłat karnych. Raty z równą częścią kapitału (reszta w ostatniej racie), odsetki za rzeczywisty okres; harmonogram pokazuje prognozę, nie gwarantuje identycznej kwoty rat. Termin w strefie rodziny; miesięczne daty przypadające poza miesiącem przesunięte na ostatni dzień miesiąca. Szczegóły metody wymagają przeglądu.

## 10. UC-LOAN-002 — spłata i zaległości
Dziecko wnioskuje o spłatę z dostępnego salda, rodzic zatwierdza; P: rodzic może też zainicjować potwierdzoną spłatę, a gotówkę wniesioną fizycznie najpierw rejestruje jako wpłatę. Atomowe obciążenie rachunku i zmniejszenie długu; P: najpierw należne naliczone odsetki, następnie kapitał, bez nadpłaty ponad dług; rozliczenie wcześniejsze bez opłat, przeliczenie przyszłych odsetek od mniejszego kapitału, zachowanie terminów pozostałych rat i skrócenie harmonogramu (P). Częściowa spłata dozwolona. Ostatnia spłata zamyka pożyczkę. Odsetki pożyczki zaokrąglać dopiero przy rozliczeniu, przechowywać dokładną pozostałość obliczeń do końcowego rozliczenia (P).
Polityki zaległości (P): przypomnienie; automatyczne potrącenie do wysokości dostępnego salda i należnej zaległości; wyłącznie ręczna decyzja rodzica. Bez salda ujemnego, bez potrącania wydzielonych celów i punktów, bez automatycznych kar. Każda próba identyfikowana, zaległość nadal widoczna po częściowej spłacie, ponowienie nie duplikuje potrącenia. Automatyczne potrącenie wymaga zaufanego mechanizmu na darmowym planie; wariant odroczony do synchronizacji jawnie oznaczony. U BR6-38: bez aneksów aktywnej pożyczki w MVP, poza wcześniej przewidzianą wcześniejszą spłatą.

## 11. UC-BANK-005 — korekta
Rodzic wybiera wpis, podaje uzasadnienie, system pokazuje skutki i tworzy powiązaną transakcję odwrotną lub wyrównawczą; brak edycji/usuwania oryginału. P: korekty wymiany/przelewu dotyczą wszystkich powiązanych wpisów atomowo; jeśli brak dostępnych środków, blokada i jawna procedura wyjaśnienia, bez ukrytego debetu. Korekta pożyczki tylko z zachowaniem spójności harmonogramu. Każda korekta audytowana; brak wielokrotnego odwrócenia tego samego wpisu bez kolejnej jawnej korekty.

## 12. UC-BANK-006 — historia i eksport
Dziecko widzi własne rachunki, salda, rezerwacje, cele, pożyczki, wnioski i operacje; rodzic według uprawnień rodziny. Filtry typu i daty, miesięczne zestawienie z saldem otwarcia, sumami uznań/obciążeń według typu, saldem zamknięcia i odsetkami. U: eksport CSV oraz lokalnie generowany PDF (FR-REP-08). P: CSV UTF-8 z ochroną przed formułami arkusza, oddzielne jednostki, daty ISO, identyfikatory transakcji. Eksport prywatny, bez danych innych rodzin.

## 13. Dane logiczne (P)
Account(id,familyId,childId,unit,currency,balance,version); LedgerOperation(id,type,actorId,sourceId,postedAt,effectiveAt,reversalOf); LedgerEntry(id,operationId,accountId,delta,unit); Reservation(id,accountId,requestId,amount,status); FinancialRequest(id,type,childId,amount,status,policySnapshot,reviewerId,decisionAt); ExchangePolicy(packetPoints,packetMoneyMinor,version); InterestPolicy(rateBps,effectiveDate); InterestPeriod(accountId,month,status,operationId); Goal(id,childId,mode,targetMinor,allocatedMinor,status); Loan(id,childId,principalMinor,outstandingMinor,rateBps,termsSnapshot,status); Installment(id,loanId,dueDate,principalDue,paidPrincipal,paidInterest); Repayment(id,loanId,operationId,principal,interest). Każdy rekord izolowany przez familyId; stany i uprawnienia egzekwowane poza UI. Typy i pola to model logiczny, nie gotowy schemat Firestore.

## 14. Testy akceptacyjne
| ID | Scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-EX-01 | 1111 pkt, pakiet 1000/200 PLN | tylko pełny pakiet; pozostaje 111 pkt; dodatkowo saldo 2111 pkt pozwala wybrać 2 pakiety = 400 PLN, pozostaje 111 pkt |
| AC-EX-02 | zmiana kursu po wniosku | zachowana migawka |
| AC-EX-03 | równoczesne wnioski ponad saldo | najwyżej dostępna liczba pakietów |
| AC-EX-04 | dwa zatwierdzenia/retry | jeden zapis wymiany |
| AC-BANK-01 | wpłata niepotwierdzona | saldo bez zmian |
| AC-BANK-02 | wypłata zaakceptowana, niewydana | saldo bez zmian, rezerwacja aktywna |
| AC-BANK-03 | wydanie gotówki lub retry | jedno obciążenie |
| AC-BANK-04 | odrzucenie/anulowanie | brak wpisu, zwolnione środki |
| AC-INT-01 | 1000 PLN, 30 dni, 5%, 365 dni | 4,11 PLN |
| AC-INT-02 | zmiana salda i stopy w miesiącu | suma dziennych wartości, jedno zaokrąglenie |
| AC-INT-03 | luty przestępny, stopa 0, saldo 0 | właściwy mianownik, zero gdy brak podstawy |
| AC-INT-04 | dwa urządzenia, trzy zaległe miesiące | każdy okres raz, chronologicznie z kapitalizacją |
| AC-GROW-01 | alokacja 80 z salda 100 | saldo 100, dostępne 20; wypłata 30 zablokowana |
| AC-TR-01 | przelew wyłączony, obca rodzina | odmowa |
| AC-TR-02 | zatwierdzony przelew | suma obu sald bez zmian, zapis atomowy |
| AC-LOAN-01 | limit 200, dług 150, wniosek 60 | odmowa uruchomienia |
| AC-LOAN-02 | pożyczka 0%, spłata w całości | brak odsetek, zamknięcie |
| AC-LOAN-03 | wcześniejsza spłata częściowa | kapitał maleje, przyszłe odsetki przeliczone |
| AC-LOAN-04 | zaległość 100, dostępne 30, potrącenie włączone | maks. 30, pozostała zaległość, brak debetu |
| AC-LOAN-05 | równoczesne spłaty | brak nadpłaty i duplikacji |
| AC-COR-01 | korekta wymiany | oba wpisy odwrócone albo żaden |
| AC-REP-01 | wyciąg miesięczny | otwarcie + uznania - obciążenia = zamknięcie |
| AC-SEC-01 | dziecko próbuje nadać sobie punkty lub zmienić dług | odmowa w warstwie danych |
| AC-SEC-02 | brak internetu lub przekroczony darmowy limit | brak pozornego sukcesu i płatnego przełączenia |

## 15. Zależności i decyzje do przeglądu
Moduł zadań księguje nagrodę dokładnie raz przez księgę danej rodziny (osobna baza na koncie rodzica). Powiadomienia na podstawie potwierdzonych zdarzeń. NFR-COST-01 obowiązuje: Firebase Spark bez rozliczeń, tylko dane strukturalne; zdjęcia w prywatnym Google Drive, w bazie identyfikator/odnośnik. Bezpieczne parowanie, autoryzacja obliczeń, wykonanie automatycznych odsetek i potrąceń oraz powiadomienia w tle wymagają prototypu bez płatnych usług. Otwarte P: szczegóły OD-R03/08/09/10, w tym górna granica pakietów, data efektywna kapitalizacji, konwencja i zaokrąglenie odsetek pożyczkowych, pozostałe kontrakty. BR6 rozstrzyga konwencję odsetek oszczędności, zasady alokacji, jednostkę przelewu i początkową stopę 0%; kantor wymaga konfiguracji. Nie rozpoczynać implementacji na podstawie samych propozycji.

## 16. Podwójna akceptacja i uprawnienia FAMILY (ankieta nr 2)
U: konfigurowalne uprawnienia finansowe i opcjonalna podwójna akceptacja powyżej progu. Szczegóły P i zakres operacji: [UC-FAMILY-005](02-users.md#uc-family-005--podwójna-akceptacja). Reguła rozszerza wszystkie ręczne przypadki finansowe: pierwsza akceptacja nie księguje, druga musi pochodzić od innego uprawnionego członka; zmiana treści zeruje akceptacje, finalizacja sprawdza uprawnienia i saldo atomowo. Wypłata nadal wymaga potwierdzenia faktycznego wydania. Brak drugiej osoby nie znosi polityki. Flagi funkcji dziecka blokują nowe wnioski, nie usuwają historii ani długu. Widoczność finansów rodzeństwa domyślnie prywatna, udostępniane wyłącznie dozwolone projekcje. Testy AC-FAM-06/07/08 w 12-testing.md.

## 17. Integracja GROW i REPORTS (ankieta nr 3)
U: premie uznaniowe dodatnie z uzasadnieniem, opcjonalne nagrody za osiągnięcia wyłącznie po akceptacji rodzica, brak kar punktowych niezwiązanych z wykonaniem zadania. P: typy księgi BONUS i ACHIEVEMENT_REWARD, idempotencja, uprawnienie do przyznania, korekta tylko zgodnie z UC-BANK-005. XP i odznaki nie są środkami. Kalkulatory i szacunki odsetek nie zmieniają księgi; korzystają ze wspólnych algorytmów BANK. Eksport CSV i lokalny PDF (U: zastępuje wcześniejszą propozycję odłożenia PDF). Szczegóły w 15-reports.md i 16-grow.md.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-19–57: ACT/ACT oszczędności, saldo końca dnia, HALF_UP raz na miesiąc, stopa od następnego dnia, pełne saldo, chronologiczna kapitalizacja, zero bez wpisu, strefa od kolejnego miesiąca, korekta w bieżącym okresie. Pożyczki proste, równy kapitał, od uruchomienia do dnia przed spłatą części, koniec miesiąca gdy brak dnia, odsetki przed kapitałem, wcześniejsza spłata skraca okres, bez opłat/kar/aneksów, auto potrącenie tylko uzgodnione i z dostępnego salda, limit kapitał+rezerwacje. Alokacja samodzielna, zwolnienie za zgodą, osiągnięty cel pozostaje wydzielony, wypłata z celu powiązana, przelewy tylko walutowe, dezaktywacja odbiorcy anuluje oczekujący przelew; korekta bez środków wstrzymana. Waluty PLN/EUR/USD/GBP, stopa 0–100%, maks. operacja 100 000 jednostek, saldo punktowe 1 mld, pożyczka 36 mies.; konfiguracja początkowa 0%, kantor/pożyczki wymagają konfiguracji. Algorytmy i wektory w 32; P wyraźnie oznaczone.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.
