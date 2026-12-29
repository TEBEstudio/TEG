# Testy graniczne DEC-029
26 dodatkowych scenariuszy, wszystkie NOT RUN. Wektory liczbowe są oczekiwaniami, nie wykonaniem. Dla każdej grupy sprawdzić retry, współbieżność, odmowę nieuprawnionego klienta i stan przed/po. Szczegółowe przypadki rozwinąć w zależnych pakietach.
| ID | Grupa R | Scenariusz | Oczekiwanie |
|---|---|---|---|
| AC-R-01 | 01 | Próg 100, kwoty 100 i 100,01; dzienny 200, wcześniejsze 140 + 80; inne dziecko | Równość nie przekracza; 100,01 i suma 220 wymagają dwóch zgód; inny profil osobno |
| AC-R-02 | 01 | Zaostrzenie, złagodzenie, północ, anulowanie innego wniosku | Ponowna walidacja przy zaostrzeniu, raz wymagane dwie zgody pozostają |
| AC-R-03 | 01 | Potrącenie bez uprzedniej akceptacji; utrata potwierdzenia po wydaniu gotówki | Brak nieuzgodnionego potrącenia; nie wydawaj gotówki ponownie |
| AC-R-04 | 02 | SUBMITTED i start innego zadania, próba wznowienia poprawki przy zajętym slocie | Dozwolony start; wznowienie odrzucone; blokada wyłączna pozostaje |
| AC-R-05 | 02 | Limit 60 min, praca 35+25 min, oczekiwanie 2 h | Wygaśnięcie przy 60 min; oczekiwanie bez wpływu, brak przedłużenia |
| AC-R-06 | 02 | Anulowanie SUBMITTED bez powodu i z powodem, wycofanie dziecka przed/po decyzji | Wymagany powód; przed decyzją zwolnij zasoby, po decyzji nie cofaj; darmowa akceptacja 0 pkt i 1 XP gdy włączone |
| AC-R-07 | 03 | Granice wszystkich parametrów 37: min, max, max+1; mnożenie pakietów | Odrzuć przekroczenia bez obcięcia i overflow |
| AC-R-08 | 03 | NFC, znaki spoza BMP, spacje brzegowe; kapitalizacja ponad saldo maks. | Licz punkty kodowe po NFC; nazwa przycięta; kapitalizacja nierozliczona bez utraty |
| AC-R-09 | 04 | Zdjęcie zamknięte 90 dni temu i otwarte 100 dni; zmienione dane po 23:59 i 24 h | Retencja od decyzji; otwarte chronione; automat dopiero po 24 h, ręczny niezależnie |
| AC-R-10 | 04 | 8 kopii, limit 250 MB, nowa kopia uszkodzona lub brak miejsca; jedna poprawna | Nie usuwaj starych przed weryfikacją nowej, nie usuwaj jedynej; brak zakupu |
| AC-R-11 | 04 | Manifest bez zdjęć; cache 31 dni i niezapisany szkic; błędny klucz | Jawny brak zdjęć, usuń tymczasowe dane nie szkic, uwierzytelnione szyfrowanie odrzuca zły klucz |
| AC-R-12 | 05 | Sprzeciw w 71 h, próba finalizacji po 72 h; brak ponownej autoryzacji | Brak transferu przy sprzeciwie/braku autoryzacji; prawa sprawdzane ponownie |
| AC-R-13 | 05 | Dezaktywacja, nierozliczony dług, likwidacja bez nazwy lub autoryzacji; plik bez praw | Odwołanie sesji, blokada usunięcia przed rozliczeniem; raport nieusuniętych; brak zmian w obcej rodzinie |
| AC-R-14 | 05 | Podejrzenie przejęcia konta, próba użycia odwołanej sesji | Odłączenie, zmiana danych dostępowych, przegląd zdarzeń; odmowa dostępu |
| AC-R-15 | 06 | Saldo 250 + wpłata 150 + kantor 200 − wypłata 80 + odsetki 4,11 | 524,11; kategorie osobne; przelew wewnętrzny nie jest wpływem rodziny |
| AC-R-16 | 06 | Raport historyczny po korekcie, alokacja i dług na koniec okresu, wcześniejszy eksport | Nowa wersja z metadanymi, wartości historyczne, plik wcześniejszy bez nadpisania |
| AC-R-17 | 07 | Osiem kryteriów, zmiana definicji, powtórzenie zdarzenia | Jedna odznaka per definicja, tylko potwierdzone zdarzenia, bez duplikacji |
| AC-R-18 | 07 | XP 9→10, próg powtórzony, wyłączenie przed akceptacją i ponowne włączenie | Poziom 2 przy domyślnym progu 10; odrzuć powtórzone progi; bez XP w okresie wyłączenia i backfill; oczekująca nagroda zachowana |
| AC-R-19 | 08 | Strefa Europe/Warsaw, zmiana DST, zmiana strefy od kolejnego miesiąca | Jeden dzień odsetkowy per dzień kalendarza; bez powtórzeń rozliczonych dni |
| AC-R-20 | 08 | 1000 PLN 12%, styczeń/luty/marzec 365; późny zapis; ręczne datowanie wstecz | 10,19; 9,30; 10,39; saldo 1029,88; efektywna data 1 następnego miesiąca, odmowa dowolnego datowania |
| AC-R-21 | 09 | 100 PLN/3 raty; 1 grosz/2 raty; terminy 31 I, II, III | 33,33/33,33/33,34; drugi wariant odrzucony; 28/29 II i 31 III |
| AC-R-22 | 09 | 600 PLN 10% okresy 30 dni/365, 6 rat, carry zaokrągleń | Odsetki 4,93/4,11/3,29/2,46/1,65/0,82 PLN; suma 17,26 PLN; kapitał 600 |
| AC-R-23 | 09 | Wcześniejsza spłata, nadpłata 0,01 ponad dług, wiele zaległych rat | Odsetki do dnia przed spłatą, nadpłata odrzucona, odsetki przed kapitałem chronologicznie |
| AC-R-24 | 10 | D=200, B=500,A=200,R=100,L=75; zaksięguj lub anuluj | Po wypłacie B=425,A=125,R=100,L=0,D=200; po anulowaniu B=500,A=200,L=0,D=200 |
| AC-R-25 | 10 | Próba zwolnienia zablokowanych środków celu i zamknięcia z alokacją | Odmowa użycia L; zamknięcie po rozliczeniu lub zgodzie na zwolnienie |
| AC-R-26 | 10 | Korekta częściowa, próba sumy ponad oryginał, awaria jednego wpisu, raport | Odmowa nadmiernego odwrócenia; atomowość, oryginał zachowany, oczekująca nie zmienia salda; raport w okresie księgowania |
