# Rejestr nierozstrzygniętych kwestii po ankiecie 6
90 odpowiedzi zatwierdzono w 30-survey-6.md. OD-01–14 pozostają identyfikatorami historycznymi; nie powtarzać ankiety. Zatwierdzone reguły biznesowe są U, szczegółowe P i techniczne dowody pozostają otwarte. Nie nadawać statusu PASS na podstawie dokumentacji.
| OD | Rozstrzygnięcie BR6 | Status dalszy |
|---|---|---|
| OD-01 | 01–02 | reguła U; szczegóły w 31 |
| OD-02 | 03–07 | U; OD-R01 |
| OD-03 | 08–18,55 | U; OD-R02 |
| OD-04 | 19–27 | U; OD-R08, G07 |
| OD-05 | 28–40 | U; OD-R09, G07 |
| OD-06 | 41–48 | U; OD-R10 |
| OD-07 | 49–57 | U; OD-R03 |
| OD-08 | 58–65 | U; OD-R04/05, G08/09 |
| OD-09 | 66–70 | U; OD-R06 |
| OD-10 | 71–77 | U; OD-R07, G13 |
| OD-11 | 78–82 | U; G12 NOT RUN |
| OD-12 | 83–86 | kierunek U; G02–09/G14 NOT RUN; przewodnik konsoli po zatwierdzeniu |
| OD-13 | 87 | P0 potem kontrakty/ADR i akceptacja |
| OD-14 | 88–90 | harmonogram i procedura U; logo/ekrany/G11 nadal otwarte |
## Pozostałe szczegóły wykonawcze
| ID | Kwestia do uzgodnienia / dowodu | Zależność |
|---|---|---|
| OD-R01 | Zakres dziennej agregacji i próg, zmiana polityki przy wnioskach, potrącenia vs podwójna zgoda, odwołanie praw po rzeczywistym wydaniu gotówki | G06 |
| OD-R02 | Definicja aktywnego slotu przy oczekiwaniu/poprawce, łączny czy pojedynczy czas prób, granica wygaśnięcia, anulowanie SUBMITTED i przedłużenia | TASK/G06 |
| OD-R03 | Maks. saldo walutowe, maks. nagroda punktowa i liczba pakietów, granice kapitalizacji, definicja znaku i walidacja arytmetyczna | BANK/G06/G07 |
| OD-R04 | Konflikt miejsca z 7 kopiami, data startu retencji, cache, klucz/KDF i fizyczne usunięcie zdjęć/kopii | G08/G09 |
| OD-R05 | Procedury usuwania/pseudonimizacji, incydentów i sprzeciwu w 72 h; ocena prywatności i zgodności przed wydaniem | FAMILY/G05 |
| OD-R06 | Historia wersji raportów, rekonstrukcja alokacji i zadłużenia, daty dla zdarzeń | REPORTS |
| OD-R07 | Zamknięty katalog kryteriów, moment oceny flag i obsługa nagrody oczekującej po wyłączeniu | G13 |
| OD-R08 | Efektywna data kapitalizacji, granice stref i chronologia spóźnionych zapisów | G07 |
| OD-R09 | Konwencja/zaokrąglenie odsetek pożyczkowych, reszta rat, kotwica dnia i nadpłata, rozliczenie narosłych odsetek | G07 |
| OD-R10 | Korekty częściowe, suma korekt, rezerwacja wypłaty z celu, raportowanie korekt | G06 |
Wszystkie powyższe to otwarte doprecyzowania, nie nowe wymagania. Weryfikacja Firebase, Auth, Drive i zaufanych obliczeń pozostaje odrębna. Żadnego kodu/prototypu bez polecenia. 

## Aktualizacja DEC-029 — zamknięcie decyzji biznesowych
OD-R01–10: wszystkie grupy zaakceptowane, 92 reguły U w 37-execution-rules.md. Powyższe wpisy są historyczne w zakresie rozstrzygniętym przez DEC-029. Otwarte pozostają wyłącznie dowody wykonalności, techniczne kontrakty/ADR i szczegóły nieokreślone przez zatwierdzone reguły, przegląd prawny i odbiór wizualny. Nie ponawiać ankiety. G01–14 NOT RUN.

## Rozliczenie przed SRS 1.0
Decyzje biznesowe OD-R01–10 zamknięte przez DEC-029; statyczne makiety pl zaakceptowane (39), RC-06 zakończony scaleniem i porównaniem main. Pozostają do rozstrzygnięcia przed zależnym zakresem: techniczne kontrakty po dowodach P0, wariant obsługi różnicy kwoty wpłaty (05, P: jawne potwierdzenie skorygowanego wniosku albo odrzucenie i nowa wpłata), konkretne interwały i sposób agregacji przypomnień (14, P), wybór sposobu zmiany języka (07, P), pozostałe jawne P oraz przegląd prywatności/prawny przed wydaniem aplikacji. Nie uznawać tych propozycji za nowe decyzje U. Plan odbioru GAP w 28, wykonanie NOT RUN. 
