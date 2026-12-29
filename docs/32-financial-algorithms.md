# Algorytmy finansowe — specyfikacja i wektory referencyjne
Normatywne decyzje U: BR6-19–57, 30-survey-6.md; wcześniejsze niesprzeczne FR-BANK/EX/LOAN nadal obowiązują. Warianty wykonawcze P są oznaczone; nie są zatwierdzonym kodem. Wszystkie wartości przykładowe PLN, jednostka najmniejsza grosz.
## Inwarianty
B = saldo zaksięgowane, R = aktywne rezerwacje zwykłych wniosków, A = środki wydzielone; D = B − R − A. U: brak ujemnego salda przy korektach/spłatach, alokacja z dostępnego salda. P: B,R,A,D >=0, rozłączne R i A, księgowanie i zmiany blokad atomowe; rezerwacja nie jest wpisem księgi. Źródło finansowe nie może wygenerować dwóch operacji przez zmianę operationId. Pieniądze integer minor units, punkty integer, stopy bp (0..10000), operacja <=10 000 000 minor units, saldo punktowe <=1 000 000 000. Sprawdzać mnożenie, zakresy, jednostki i autoryzację po stronie zaufanej usługi, nie tylko UI. Rounding exact rational / decimal, nie float. Zmiana kursu nie zmienia zatwierdzonej migawki. Przykład: pakiet 1000 pkt = 200 PLN, n=2, saldo 2111 pkt: koszt 2000, 400 PLN, pozostaje 111 pkt. n musi być dodatnią liczbą całkowitą pełnych pakietów; maks. n zależy od salda i granic kwoty. Nie wymieniać w odwrotnym kierunku.
## Odsetki oszczędności (U)
Dla każdego dnia d w miesiącu m użyj pełnego zaksięgowanego salda końca dnia B_d (w groszach), stopy r_d w bp i liczby dni roku Y_d = 365/366. Suma dokładna S = suma(B_d * r_d / (10000 * Y_d)). Wynik grosze I = HALF_UP(S) raz na miesiąc. Dzień zmiany stopy zachowuje poprzednią; nowa od następnego dnia. Rezerwacje i cele nie pomniejszają B_d. Kapitalizacja wszystkich zaległych miesięcy po kolei; każda uwzględniana w saldzie kolejnych dni. P: data efektywna kapitalizacji pierwszy dzień następnego miesiąca przed obliczeniem salda zamknięcia tego dnia; fizyczny zapis może nastąpić później, ale musi zachować chronologię. Zero: zamknięty okres bez wpisu, nie przenosić ułamka. Klucz okresu accountId+YYYY-MM; atomowo okres i wpis (jeśli niezerowy). Nie naliczać punktów. Zmiana strefy od początku następnego miesiąca; P: wersjonować strefę i granicę UTC tak, by nie liczyć podwójnie/pomijać dni, szczegóły OD-R08. Korekty zamkniętych okresów bieżące, bez wstecznego przeliczenia.
### Wektory (matematyczne oczekiwania, NOT RUN)
| ID | Dane | Wynik |
|---|---|---|
| FV-01 | 1000 PLN, 5%, 30 dni 365 | 4,11 PLN |
| FV-02 | 1000 PLN, 5%, 29 dni 366 | 3,96 PLN |
| FV-03 | 1000 PLN 15 dni, 2000 PLN 15 dni, 5%, 365 | 6,16 PLN |
| FV-04 | 1000 PLN, 5% przez 10 dni i 10% przez 20 dni, 365 | 6,85 PLN |
| FV-05 | 1000 PLN, 200 rezerwacji + 300 celów, 5%, 30/365 | odsetki 4,11 PLN, dostępne 500 przed kapitalizacją |
| FV-06 | 0,01 PLN, 1%, 31/365 | 0,00 PLN, oznacz okres bez wpisu |
| FV-07 | 1000 PLN, 12%, styczeń 31 dni i luty 28 dni roku 365 | styczeń 10,19 PLN; luty od 1010,19 PLN 9,30 PLN; końcowe 1019,49 PLN |
| FV-08 | dokładna suma 0,5 grosza | 1 grosz HALF_UP |
G07 musi dowieść kompletności dziennych sald i stóp, kolejności, idempotencji oraz odrzucenia fałszywego wyniku klienta. P: przed nową operacją finansową uzupełnij wymagane zaległe kapitalizacje lub zablokuj zapis; nie dziel atomowej operacji na niechronione części. Maksymalna wartość kapitalizacji przy granicy BR6-52 pozostaje OD-R03; nie obchodzić limitu dzieleniem wpisów.
## Pożyczki
U: proste odsetki od niespłaconego kapitału, dzień uruchomienia włącznie, dzień spłaty danej części wyłączony, bez kapitalizacji. Raty równe w części kapitałowej, odsetki maleją z kapitałem; termin zachowuje pierwotny dzień miesiąca, w krótszym miesiącu ostatni dzień (P: 31 I → 28 II → 31 III, a nie 28 III). P: ACT/ACT dla pożyczek, suma dokładna do dnia spłaty, HALF_UP raz na okres rozliczenia z ewidencją reszty; konwencja odsetek pożyczkowych i moment zaokrąglenia OD-R09 (BR6-19–21 dotyczy oszczędności). P: dla P groszy i n rat, q=floor(P/n), pierwsze n−1 rat q, ostatnia P−q(n−1), dodatnia rata kapitałowa, n nie większe niż liczba groszy. Przy wcześniejszej spłacie skrócenie planu, nie zwiększać planowanej części kapitałowej; końcowa może być mniejsza. Nie naliczać odsetek od odsetek. Zaległość: prosta dotychczasowa stopa, brak kar. Spłata z kwoty X: najpierw należne odsetki, reszta na kapitał, nadpłata ponad pełne zobowiązanie P: odrzuć przed zapisem. Rozliczenie dostępnej części przy auto potrąceniu: X=min(D, kwota wymagalna), jeśli X=0 brak wpisu, reszta zaległa; nie naruszać celów/rezerwacji. Wcześniejsza zgoda na automatyczne potrącenia i G07 obowiązkowe; interakcja z podwójną zgodą OD-R01. Brak aneksów, wycofanie przed uruchomieniem, po uruchomieniu spłata/korekta.
| Stan | Zdarzenie | Następny stan/skutek |
|---|---|---|
| REQUESTED | rezerwacja limitu/zgody | PENDING_APPROVAL, zarezerwowany kapitał |
| PENDING_APPROVAL | akceptacje i uzgodnione warunki | APPROVED, jeszcze nie uruchomiono |
| REQUESTED/PENDING_APPROVAL/APPROVED | wycofanie/odrzucenie | CANCELLED/REJECTED, zwolnienie rezerwacji |
| APPROVED | uruchomienie | ACTIVE, jednokrotny wpis wypłaty/uznania wg istniejącej domeny, rezerwacja zastąpiona kapitałem długu |
| ACTIVE | termin niezapłacony | OVERDUE, odsetki od pozostałego kapitału nadal |
| ACTIVE/OVERDUE | spłata częściowa | ACTIVE/OVERDUE według wymagalności, zmniejsz odsetki potem kapitał |
| ACTIVE/OVERDUE | pełna spłata | CLOSED, zero kapitału i odsetek |
Nazwy stanów P; formalny kontrakt po P0. Limit zadłużenia: suma pozostałego kapitału + rezerwacje nowych pożyczek, bez naliczonych odsetek; transakcja rezerwacji i uruchomienia musi zapobiegać wyścigom. 
| ID | Dane | Wynik (P gdy konwencja pożyczki) |
|---|---|---|
| FV-09 | 600 PLN/6 rat | 100 PLN kapitału każda |
| FV-10 | 600 PLN, 10%, 30 dni/365 | odsetki 4,93 PLN, pierwsza rata 104,93 PLN |
| FV-11 | po pierwszej racie 500 PLN, kolejny okres 30 dni/365 | 4,11 PLN odsetek |
| FV-12 | należne 5 PLN odsetek, spłata 40 PLN | 5 PLN odsetek, 35 PLN kapitału |
| FV-13 | wymagalne 100 PLN, dostępne 30, cel 200 | auto spłata 30 PLN, pozostałe wymagalne 70 PLN w momencie operacji, cel niezmieniony |
| FV-14 | limit 1000, kapitał 700, rezerwacje 200, nowy wniosek 101 | odmowa; 100 dopuszczalne |
| FV-15 | 100 PLN/3 raty | 33,33; 33,33; 33,34 PLN kapitału (P) |
## Cele, przelewy i korekty
| Zdarzenie | Warunek | Skutek |
|---|---|---|
| Alokuj na cel | dziecko, kwota <=D | A rośnie, B nie zmienia się |
| Zwolnij cel | zgoda rodzica | A maleje, D rośnie; brak wpisu pieniężnego |
| Osiągnięty cel | alokacja/postęp osiąga próg | status osiągnięty, A pozostaje |
| Wypłata z celu | zgody i potwierdzenie fizyczne | atomowo B i A maleją o kwotę celu; P: rezerwacja celu nie jest liczona ponownie w R |
| Przelew | aktywny odbiorca, pieniądze, zgody | dwa wpisy w tej samej walucie, suma 0, zwolnienie rezerwacji |
| Odbiorca dezaktywowany | przed akceptacją | anulowanie, zwolnienie rezerwacji, brak wpisów |
| Korekta | powiązany oryginał, opis, autor, czas, środki i prawa | nowa operacja; nie edytuj oryginału; brak środków → wstrzymanie i widoczny problem |
FV-16: B=500, R=100, A=200, D=200. Alokacja 50 → A=250,D=150; zwolnienie 25 po zgodzie → A=225,D=175. Wypłata z celu 75 → B=425,A=150,R=100,D=175. FV-17: korekta -201 przy D=200 → brak księgowania, stan oczekujący; korekta -200 dopuszczalna po pozostałych walidacjach (P). FV-18: przelew 50 PLN → A-50/B+50, brak zewnętrznego przepływu. P: rozróżnić korektę całkowitą/częściową i kontrolę sumy korekt, zakres rezerwacji wypłaty z celu i moment przeliczenia raportu OD-R10.

## DEC-029 — normatywne uściślenia
R03: wszystkie granice z tabeli 37, dokładne jednostki i arytmetyka bez Float/Double, tekst NFC/punkty kodowe; nie obcinaj wyniku. Kapitalizacja przekraczająca limit salda pozostaje nierozliczona; nie gub odsetek. R08: strefa IANA potwierdzona przez właściciela, kapitalizacja efektywna pierwszego dnia kolejnego miesiąca, rzeczywisty timestamp osobno, wymagane zaległości rozliczone przed krytyczną operacją, zakaz dowolnego wstecznego datowania. Dni kalendarzowe, nie okresy 24 h. R09: ACT/ACT również dla pożyczek, dokładna suma odsetek dziennych; HALF_UP przy rozliczeniu, różnica dokładnej i zaokrąglonej wartości przenoszona do następnego rozliczenia, zamknięcie reszty przy pełnej spłacie. Kapitał P w groszach, n rat, q=floor(P/n), pierwsze n−1 rat q, ostatnia P−q(n−1), q>=1. Kotwica pierwotnego dnia miesiąca. Nadpłata ponad aktualne zobowiązanie odrzucona. Przy zaległościach należne odsetki przed kapitałem, chronologia w obrębie kategorii; szczegół kontraktu rozliczeń do G07. R10: częściowe/pełne korekty z kontrolą sumy odwróceń i atomowością powiązanych wpisów; oczekująca korekta nie zmniejsza salda. D=B−R−A; L oznacza część A zablokowaną na wypłatę z celu, 0<=L<=A, wolne środki celu A−L. L nie jest doliczane do R. Wypłata x zmniejsza B,A,L o x; anulowanie zmniejsza wyłącznie L. Zwolnienie celu wyłącznie z A−L za zgodą; zamknięcie wymaga rozliczenia alokacji. Korekta raportowana w okresie księgowania. Wcześniejsze oznaczenia P dotyczące tych reguł zastąpiono U; szczegóły mechanizmów i kontrakty pozostają do P0.
