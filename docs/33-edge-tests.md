# Testy graniczne ankiety 6
Status: wszystkie NOT RUN. Nie uruchomiono kodu ani prototypu. Każdy test: syntetyczne dane, sprawdzenie uprawnień, stan przed/po, wersja środowiska, dowód rzeczywistego wyniku po zleceniu; w G dodatkowo bezpośrednia próba obejścia z niezaufanego klienta. P i OD-R nie są zatwierdzonymi decyzjami. Wektory FV-01–18 w 32-financial-algorithms.md stanowią oczekiwania do testów, nie wyniki.
| ID | BR6 | Dane/scenariusz | Oczekiwanie | Bramka/odbiór |
|---|---|---|---|---|
| AC-BR6-01 | 01–02 | Wyłącz funkcję przy oczekującym wniosku i aktywnym długu | Nowe wnioski odrzucone; stare rozpatrywane indywidualnie, dług nadal obsługiwany | G06 |
| AC-BR6-02 | 03–04 | Dwa typy operacji, tylko jeden objęty podwójną zgodą; brak drugiego dorosłego | Właściwa polityka per typ; brak finalizacji bez drugiej zgody | G06 |
| AC-BR6-03 | 05–06 | Zmień kwotę po pierwszej zgodzie; następnie cofnij delegację akceptującego | Zmiana zeruje wszystkie zgody; cofnięcie prawa unieważnia zgodę przed finalizacją | G05/G06 |
| AC-BR6-04 | 07 | Dwa równoczesne wnioski poniżej progu pojedynczego, suma przekracza włączony dzienny | Drugi podlega właściwej podwójnej zgodzie według zatwierdzonej definicji agregacji; OD-R01 | G06 |
| AC-BR6-05 | 08 | Dwa urządzenia jednego dziecka startują różne zadania równocześnie | Najwyżej jeden aktywny start | G06 |
| AC-BR6-06 | 09–11 | Start niedziela 23:59, zgłoszenie poniedziałek; limit 1 | Rezerwacja przy starcie, rozliczenie poprzedniego tygodnia i dnia startu | G06 |
| AC-BR6-07 | 12–13 | Zadanie wyłączne zgłoszone, zwrócone, inny uczestnik próbuje startu | Blokada i rezerwacja utrzymane do końcowej decyzji | G06 |
| AC-BR6-08 | 14 | Odrzuć, anuluj lub rozpoznaj wygaśnięcie trzech osobnych wykonań | Zasoby zwolnione, zero punktów, historia pozostaje | G06 |
| AC-BR6-09 | 15 | Limit wyczerpany, dziecko odmawia, następnie potwierdza darmowe wykonanie | Bez potwierdzenia brak startu; po potwierdzeniu brak nagrody punktowej | G06 |
| AC-BR6-10 | 16 | 10 min pracy, 2 h oczekiwania, 15 min poprawki | 25 min pracy | G06 |
| AC-BR6-11 | 17,55 | Brak aktywnych urządzeń przez 8 dni, limit 7 dni | Przy operacji online rozpoznaj wygaśnięcie według wiarygodnego czasu, bez dodatkowych opłat; OD-R02 | G06 |
| AC-BR6-12 | 18 | Rodzic zmienia stawkę propozycji, dziecko próbuje startu bez akceptacji | Start odrzucony do akceptacji aktualnej wersji warunków | G06 |
| AC-BR6-13 | 19–21 | FV-01/02/03/08; luty przestępny i dokładna połowa grosza | Wyniki 32; HALF_UP raz na okres | G07 |
| AC-BR6-14 | 22–23 | FV-04/05, zmiana stopy i rezerwacje | Nowa stopa kolejnego dnia, pełne saldo jest podstawą | G07 |
| AC-BR6-15 | 24–25 | FV-06/07, dwa równoczesne rozliczenia zaległych miesięcy | Chronologicznie raz, zero bez wpisu, okres zamknięty | G07 |
| AC-BR6-16 | 26–27 | Zmiana strefy w połowie miesiąca i korekta zamkniętego miesiąca | Nowa strefa od kolejnego miesiąca, bez wstecznego przeliczania, korekta w bieżącym okresie; OD-R08 | G07 |
| AC-BR6-17 | 28–30 | FV-09/10/11, uruchomienie i spłata w tym samym dniu | Proste odsetki, brak odsetek za dzień spłaty danej części, 0 dni przy natychmiastowej spłacie; konwencja P | G07 |
| AC-BR6-18 | 31 | Termin 31 stycznia, następna rata luty zwykły i przestępny | 28 lub 29 lutego; marcowy dzień wg OD-R09 | G07 |
| AC-BR6-19 | 32–35 | FV-12, wcześniejsza spłata, zaległość | Odsetki przed kapitałem, krótszy okres, brak dodatkowej opłaty, ta sama stopa po terminie | G07 |
| AC-BR6-20 | 36–37 | FV-13, brak wcześniejszej zgody i wariant D=0 | Bez uzgodnienia nie potrącaj; przy uzgodnieniu tylko dostępne środki, reszta zaległa, bez ujemnego salda | G07 |
| AC-BR6-21 | 38–39 | Próba aneksu aktywnej pożyczki, wycofanie przed i po uruchomieniu | Aneks niedostępny; wycofanie przed uruchomieniem zwalnia rezerwację, po tylko spłata/korekta | G07 |
| AC-BR6-22 | 40 | FV-14 i dwa równoczesne wnioski na ostatnie 100 PLN limitu | Kapitał + rezerwacje nie przekraczają limitu | G07 |
| AC-BR6-23 | 41–44 | FV-16, brak zgody przy zwolnieniu, cel osiągnięty | Alokacja z D, zwolnienie za zgodą, osiągnięcie nie zwalnia A, wypłata z celu nie blokuje kwoty podwójnie | G06 |
| AC-BR6-24 | 45–46 | Przelew punktowy; odbiorca walutowy dezaktywowany przed akceptacją | Punkty odrzucone, walutowy anulowany i rezerwacja zwolniona | G06 |
| AC-BR6-25 | 47–48 | FV-17, korekta bez opisu lub z brakiem środków | Wstrzymana przy niedoborze, wymagany opis, oryginał zachowany, brak ujemnego salda | G06 |
| AC-BR6-26 | 49–50 | PLN/EUR/USD/GBP, JPY, zmiana waluty przed/po pierwszej transakcji | Tylko cztery waluty; po pierwszej transakcji odmowa zmiany | G06 |
| AC-BR6-27 | 51–53 | 0 i 10000 bp oraz 10001; 10 000 000 i 10 000 001 minor units; saldo 1 mld i +1 | Granice dopuszczalne przy pozostałych warunkach; przekroczenia odrzucone, brak overflow | G06/G07 |
| AC-BR6-28 | 54–56 | 36/37 mies., limit 7 dni/ponad, tekst 100/101, 2000/2001, 1000/1001 | Granice zgodne z U; definicja znaku i czasu OD-R02/03 | G06/G07 |
| AC-BR6-29 | 57 | Nowa rodzina bez konfiguracji BANK | Stopa 0%, brak aktywnego kantoru/pożyczek do konfiguracji | G06 |
| AC-BR6-30 | 58–59 | Zdjęcie zamknięte po upływie retencji i zdjęcie otwarte po 91 dniach | Domyślnie 90 dni, otwarte chronione; faktyczne usunięcie tylko przy prawach Drive | G08 |
| AC-BR6-31 | 60,64–65 | Osiem poprawnych kopii, limit miejsca, utrata telefonu/klucza | Retencja 7 i limit; odzyskanie właściwym sekretem poza urządzeniem, bez niego brak odszyfrowania; konflikt OD-R04 | G09 |
| AC-BR6-32 | 61 | Powiadomienie starsze niż 90 dni, synchronizacja | Retencja domyślna 90 dni; brak wycieku i pozornej skuteczności sprzątania | G10 |
| AC-BR6-33 | 62–63 | Profil z długiem, próba trwałego usunięcia; likwidacja rodziny bez potwierdzenia i po nim | Blokada profilu do rozliczenia; likwidacja po ponownej autoryzacji i potwierdzeniu, opcjonalny eksport, sesje odwołane; druga rodzina bez zmian | G05/G14 |
| AC-BR6-34 | 66–68 | Akceptacja w innym miesiącu niż zakończenie, 20/40 min zaakceptowane, 60 min odrzucone, 3 zwroty dwóch wykonań | Punkty wg daty efektywnej, średnia 30 min, 3 zdarzenia i 2 wykonania | regresja REPORTS |
| AC-BR6-35 | 69–70 | Przelew 50 A→B i późniejsza korekta | 0 zewnętrznego przepływu rodziny, nowa wersja raportu z informacją | regresja REPORTS |
| AC-BR6-36 | 71–73 | Mierzalne i ręczne kryterium, duplikat, odmowa nagrody | Jedna odznaka per definicja/dziecko, odmowa nie usuwa odznaki i nie daje punktów | G13 |
| AC-BR6-37 | 74–75 | Dwa zaakceptowane wykonania, retry, zmiana progów | 2 XP, brak duplikacji, przeliczony poziom i informacja bez zmiany XP | G13 |
| AC-BR6-38 | 76–77 | Wyłącz XP/osiągnięcia, akceptuj zadanie, włącz; błędna odznaka | Historia zachowana, brak backfill, oznaczenie do przeglądu bez automatycznego odebrania punktów | G13 |
| AC-BR6-39 | 78–82 | 10 dzieci, 6 dorosłych, do 5 urządzeń/profil, 100 wykonań i 50 operacji/dzień | Udokumentuj pomiary per rodzina, co najmniej 50% rezerwy, 0 zł; ponadprojektowe obciążenie do decyzji | G12 |
| AC-BR6-40 | 83–85 | Dwa niezależne projekty, ten sam APK, transfer roli bez przeniesienia zasobów | Brak centralnej bazy, ewentualny przewodnik po akceptacji, osobna procedura transferu, granica zaufania udokumentowana | G14 |
| AC-BR6-41 | 86 | Odzyskanie przez wcześniej delegowanego zastępcę przed 72 h i po upływie | Przed upływem nie finalizuj; po upływie tylko przy spełnieniu pozostałych warunków | G05 |
| AC-BR6-42 | 87–88 | Przegląd przed zależną implementacją | Kontrakty i schemat z ADR po P0 i akceptacji; logo i brakujące ekrany przed UI | przegląd dokumentacji |
| AC-BR6-43 | 89 | APK z nowym podpisem po utracie klucza | Brak automatycznego zaufania, kontrolowana ochrona/eksport i świadoma migracja | G11 |
| AC-BR6-44 | 90 | 13/14 PASS lub brak decyzji GO nawet przy 14 PASS | STOP; wymagane wszystkie dowody, rozwiązanie blockerów i jawna decyzja | P0-08 |
## Uwagi
Wszystkie 90 BR6 są przypisane do scenariuszy, ale nie jest to dowód kompletnego pokrycia ścieżek. Rozszerzyć o błędy współbieżności, retry i offline w każdym zależnym zadaniu. Nie obniżać poziomu bezpieczeństwa dla wyniku PASS. FV to wektory w ramach powyższych scenariuszy, nie dodatkowe wykonane testy.
