# Rejestr nierozstrzygniętych kwestii po audycie
Status: OPEN; pytania do kolejnej ankiety lub prototypu, nie nowe decyzje. Nie powtarzać 170 odpowiedzi. Każde rozstrzygnięcie ma być zapisane w 10-decisions i odpowiednim UC.
| ID | Audyt | Co wymaga decyzji | Zależność |
|---|---|---|---|
| OD-01 | AUD-04 | Co z oczekującymi wnioskami po wyłączeniu funkcji, osobno wymiana/przelew/pożyczka/osiągnięcie; rezerwacje i istniejące długi | FAMILY/BANK |
| OD-02 | AUD-11 | Zakres progu podwójnej zgody, zmiana polityki i roli, rozbijanie wniosków, cofnięcie zgody przy gotówce | G06 |
| OD-03 | AUD-12 | Blokada zadania przy poprawce, okres limitu i moment rezerwacji/zwolnienia, praca bez nagrody, równoległe zadania dziecka, wygaśnięcie przy braku urządzeń | TASK |
| OD-04 | AUD-14 | ACT/ACT, saldo dnia, HALF_UP, daty efektywne, zmiana stopy/strefy, zaległe miesiące i korekty | G07 |
| OD-05 | AUD-15 | Raty, odsetki pożyczki, częściowa/wcześniejsza spłata, zaległość, automatyczne potrącenia, aneks i anulowanie | G07 |
| OD-06 | AUD-16 | Alokacja i zwolnienie celu, wypłata celu, jednostki przelewów, dezaktywowany odbiorca, korekta bez środków | BANK |
| OD-07 | AUD-17 | Waluty, wartości graniczne punktów/kwot/stóp/pakietów/czasów i długości pól, wartości domyślne | BANK/TASK |
| OD-08 | AUD-18/27 | Retencja zdjęć, kopii, skrzynki i cache; likwidacja rodziny, usuwanie/pseudonimizacja, odzyskanie klucza, incydenty | FAMILY/Drive |
| OD-09 | AUD-20 | Dokładne metryki, daty efektywne, historyczne alokacje i długi | REPORTS |
| OD-10 | AUD-21 | Kryteria osiągnięć, XP, nagrody, zmiany definicji i wyłączenia | G13 |
| OD-11 | AUD-25 | Skala pojedynczej rodziny: liczba dzieci/opiekunów/urządzeń, wolumen dzienny, retencja, rezerwa limitów | G12/G14 |
| OD-12 | AUD-05–10/31 | Bezpieczny bootstrap własnego projektu rodzica, stopień automatyzacji i akceptowalne ręczne kroki, login, sesje, ACL, zaufane obliczenia, backup i transfer infrastruktury; model zaufania wobec właściciela | G02–09/G14 |
| OD-13 | AUD-13/19/28 | Kontrakty komend, kody błędów, kompletność księgi, outbox/projekcje, typy/indeksy i migracje po P0 | architektura |
| OD-14 | AUD-22/23/26 | Trasy wyjątkowe, finalny znak, kontrast, aktualizacja APK i procedura utraty podpisu | UI/G11 |
Nie rozstrzygać tych kwestii przez arbitralne wartości w kodzie. W pierwszej kolejności decyzje biznesowe OD-01–11, następnie proces i dowody P0. OD-12–14 częściowo zależą od wyników prototypu; nie żądać od użytkownika zatwierdzenia rozwiązania, którego wykonalności jeszcze nie wykazano.
