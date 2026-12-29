# Specyfikacja wykonawcza reguł biznesowych — ankieta 6
U = BR6 (30-survey-6.md), P = doprecyzowanie do zatwierdzenia, nie nowa decyzja. Wymagania nadrzędne: DEC-027, NFR-COST-01, G01–14. Wszystkie komendy krytyczne online, wiarygodna autoryzacja i atomowe przejścia, stabilny klucz źródła, historia i wynik idempotentny; szczegóły schematu po P0. Stan i uprawnienia sprawdzane na moment zatwierdzenia, nie na podstawie cache.
## FAMILY / akceptacje (BR6-01–07)
| Zdarzenie | Warunek | Skutek |
|---|---|---|
| Wyłączenie funkcji | uprawniony rodzic | zablokuj tworzenie nowych wniosków; istniejące nadal widoczne i rozpatrywane indywidualnie; zachowaj zobowiązania i historię |
| Złożenie wniosku | funkcja aktywna, warunki poprawne | PENDING, migawka warunków, rezerwacja gdy wymagane |
| Pierwsza zgoda | uprawniony dorosły, wymagane dwie zgody | PARTIALLY_APPROVED; bez księgowania |
| Druga zgoda | inna osoba, obie nadal uprawnione, treść zgodna | APPROVED lub POSTED zgodnie z typem; wypłata gotówki czeka na potwierdzenie przekazania |
| Zmiana treści | przed finalizacją | nowa wersja, unieważnienie wszystkich zgód, ponowna walidacja/rezerwacja; PENDING |
| Cofnięcie delegacji | przed finalizacją | unieważnij zgodę tej osoby; przelicz stan; bez automatycznego obniżenia wymagań |
| Odrzucenie/anulowanie | dozwolony aktor, stan przed księgowaniem | stan końcowy, zwolnij rezerwacje; zachowaj audyt |
| Przekazanie gotówki | wszystkie wymagane zgody nadal ważne | jednokrotnie zaksięguj i zwolnij rezerwację; nigdy nie potwierdzaj wydania przed faktem |
P: próg pojedynczy ściśle większy niż ustawiony; dodatkowy próg dzienny uwzględnia zaksięgowane i zarezerwowane operacje z danego zakresu, nie liczy własnego wniosku dwukrotnie. Zakres agregacji (profil/rodzina, typy, dzień efektywny), zmiany polityki przy aktywnych wnioskach, automatyczne potrącenia względem podwójnej zgody oraz sytuacja cofnięcia uprawnień po fizycznym przekazaniu gotówki pozostają jawnie otwarte (OD-R01). Nie dopuszczać obchodzenia progu ani samodzielnego odstępstwa właściciela. P: polityka wymaga dwóch dostępnych uprawnionych osób przy włączaniu; późniejsza niedostępność nie zwalnia zgody.
## TASK (BR6-08–18,55)
| Stan źródłowy | Komenda | Warunek | Stan docelowy / skutek |
|---|---|---|---|
| brak wykonania | start | dziecko uprawnione; brak innego aktywnego zadania, blokady wyłącznej, dostępny limit albo jawna zgoda bez nagrody | IN_PROGRESS; zapisz migawkę stawki, okres startu i czas; atomowo rezerwuj limit jeżeli wynagradzane oraz blokadę wyłączną |
| IN_PROGRESS | zakończ | wymagane dowody; wiarygodny czas przed wygaśnięciem | SUBMITTED; zakończ odcinek pracy; utrzymaj blokadę wyłączną i rezerwację |
| SUBMITTED | zwróć | uprawniony rodzic | NEEDS_REVISION; zachowaj rezerwację i blokadę; czas oczekiwania nie jest pracą |
| NEEDS_REVISION | wznów | brak innego aktywnego zadania; aktualne uprawnienia | IN_PROGRESS; rozpocznij nowy odcinek, bez nowej rezerwacji |
| SUBMITTED | zatwierdź | uprawniony rodzic, zgodna wersja, walidacja punktów | APPROVED; rozlicz rezerwację; zwolnij blokadę; przyznaj punkty raz, przy bezpłatnym 0 punktów |
| SUBMITTED | odrzuć | uprawniony rodzic | REJECTED; zwolnij rezerwację i blokadę, historia, 0 punktów |
| IN_PROGRESS / NEEDS_REVISION | anuluj | uprawniony aktor wg FAMILY/TASK | CANCELLED; zwolnij zasoby, historia, 0 punktów |
| IN_PROGRESS | wygaśnięcie | przekroczony limit aktywnego czasu | EXPIRED; zwolnij zasoby przy najbliższej operacji online; historia, 0 punktów |
P: aktywne = IN_PROGRESS (także wznowiona próba); SUBMITTED/NEEDS_REVISION nie zużywa slotu aktywności, ale blokada definicji wyłącznej pozostaje. Maksymalny czas aktywnej pracy 7 dni = 168 godzin; krótszy limit rodzica. Czy limit dotyczy sumy prób czy osobnego odcinka, czy rodzic może anulować SUBMITTED oraz dokładna granica czasu i możliwość przedłużenia pozostają OD-R02. Serwerowy timestamp lub równoważny wiarygodny czas; brak płatnego harmonogramu. Rezerwacja kluczem definicja+zakres+okres startu (P); niedzielny start zostaje w poprzednim tygodniu nawet po akceptacji w poniedziałek. Brak podwójnego startu przy równoczesnych żądaniach z dwóch urządzeń. Bezpłatne wykonanie po wyczerpaniu limitu nie rezerwuje limitu wynagradzanych wykonań, nie generuje punktów; P: nadal podlega blokadzie, ocenie i 1 XP po akceptacji zgodnie z BR6-74. Historia odcinków i przyczyn końcowych nieusuwalna w zwykłych operacjach TEG.
Propozycje (P nazwy stanów): PROPOSED → ACCEPTED_TERMS gdy rodzic przyjmuje bez zmian, → COUNTEROFFER gdy zmienia stawkę, → REJECTED gdy odrzuca. COUNTEROFFER → ACCEPTED_TERMS tylko po akceptacji dziecka aktualnej wersji; alternatywnie odrzucenie/wycofanie. Wykonanie jest odrębnym rekordem i zaczyna się dopiero po uzgodnieniu warunków.
## PARAMETRY (BR6-49–57,78–82)
| Parametr | Granica U |
|---|---|
| Waluta | jedna z PLN/EUR/USD/GBP, 2 miejsca dziesiętne; niezmienna po pierwszej transakcji |
| Stopa | 0–100% rocznie; limit rodzica nie może przekraczać technicznego; początkowo 0% |
| Kwota operacji | maks. 100 000 jednostek = 10 000 000 jednostek najmniejszych |
| Saldo punktów | maks. 1 000 000 000 pkt |
| Pożyczka | maks. 36 miesięcy |
| Czas aktywny zadania | maks. 7 dni; krótszy opcjonalnie |
| Tekst | nazwa 100, opis 2000, komentarz 1000 znaków |
| Rodzina | 10 dzieci, 6 dorosłych łącznie z właścicielem, 5 aktywnych urządzeń na profil (limity projektowe) |
| Test G12 | 100 wykonań + 50 operacji finansowych dziennie na rodzinę; rezerwa 50% |
Kantor i pożyczki nieaktywne do świadomej konfiguracji. P: wartości pieniężne w najmniejszych jednostkach, punkty całkowite, stopa w bp, arytmetyka sprawdzona przed mnożeniem/dodaniem, odrzucenie przepełnienia. BR6-52 nie ustala maksymalnego salda pieniężnego ani pojedynczej stawki punktowej czy liczby pakietów; OD-R03. P: liczyć znaki Unicode jako punkty kodowe, nie bajty; ustalić przed kontraktem. Nie nadawać arbitralnie limitom projektowym charakteru twardej blokady bez potwierdzenia G12.
## Retencja i właściciel (BR6-58–65,83–86,89)
Zdjęcia domyślnie 90 dni, z ochroną nierozstrzygniętych zgłoszeń. P: początek od ostatecznej decyzji; konfigurowalne zgodnie z FR-FAM-25. Kopie 7 ostatnich poprawnych oraz limit miejsca, centrum powiadomień 90 dni. Nie kasuj jedynej poprawnej kopii bez świadomej decyzji; konflikt limitu miejsca z liczbą kopii do rozstrzygnięcia OD-R04. Sprzątanie przy synchronizacji uprawnionego urządzenia; odnotuj rezultat, nie deklaruj usunięcia przy braku uprawnień Drive. Uprawnienia i retencja kopii/zdjęć wymagają G08/G09.
| Operacja | Precondition | Rezultat |
|---|---|---|
| Dezaktywacja | uprawniony dorosły | blokada nowych działań i sesji; historia i zobowiązania zachowane |
| Trwałe usunięcie profilu | zobowiązania rozliczone, odrębna procedura i autoryzacja | kontrolowane usunięcie/pseudonimizacja wg zatwierdzonej polityki bez naruszania księgi |
| Likwidacja rodziny | właściciel ponownie uwierzytelniony, jawne potwierdzenie, opcjonalny eksport | odwołanie sesji i kontrolowana likwidacja danych, zdjęć, kopii, własnego projektu wg praw; raport nieusuniętych zasobów |
| Awaryjne odzyskanie właściciela | wcześniej delegowany zastępca, silna autoryzacja | 72 h okres ochronny, audyt, po spełnieniu warunków transfer roli; P: powiadomienia i procedura sprzeciwu |
| Transfer infrastruktury | zmiana właściciela zasobów | odrębne potwierdzenie Firebase/Drive; nie utożsamiać z rolą TEG |
Klucz kopii poza urządzeniem, opcjonalna bezpieczna delegacja, żadnej tylnej furtki. Utrata klucza = brak odszyfrowania; utrata klucza podpisu APK = eksport/ochrona danych, jawna migracja, nie automatyczne zaufanie. Procedury prawne, retencja cache, sprzeciw i pełny zakres danych wymagają dalszego ustalenia OD-R04/05, nie obietnicy natychmiastowego zdalnego usunięcia.
## REPORTS (BR6-66–70)
Punkty przypisuj według daty efektywnej zaakceptowanej operacji; średnia = suma długości odcinków pracy zaakceptowanych wykonań / liczba tych wykonań (brak danych ≠ 0). Liczba zwrotów = liczba zdarzeń, liczba poprawianych zadań = unikalne wykonania z przynajmniej jednym zwrotem; P: okres dla zdarzeń według daty zdarzenia. Wewnętrzny przelew ma dwa wpisy, w raporcie rodzinnym nie jest zewnętrznym wpływem ani wydatkiem. Raport po korekcie nowa wersja z informacją, bez zmiany zamkniętego okresu odsetkowego. P: zachować identyfikator wersji i datę wygenerowania; polityka historii raportów i rekonstrukcji alokacji/długów OD-R06.
Przykład: wykonania zaakceptowane 20 i 40 min → średnia 30 min; odrzucone 60 min nie wchodzi. Dwa zwroty pierwszego wykonania i jeden drugiego → 3 zdarzenia, 2 wykonania. Przelew 50 PLN A→B: A -50, B +50, rodzina 0 zewnętrznego przepływu.
## GROW (BR6-71–77)
Katalog mierzalnych kryteriów i ręczne przyznanie, bez dowolnych formuł rodzica. Jednorazowe osiągnięcie per dziecko/definicja; P: klucz deterministyczny, wersja definicji nie tworzy automatycznie nowego osiągnięcia. Odznaka i nagroda punktowa osobne stany: EARNED → REWARD_PENDING → REWARD_APPROVED/REWARD_REJECTED; odmowa nie usuwa odznaki; zatwierdzona nagroda księgowana raz. Korekta oznacza REVIEW_REQUIRED, brak automatycznego odebrania punktów; dalsza decyzja i ewentualna formalna korekta księgi wg BANK. XP +1 per zaakceptowane wykonanie, identyfikator źródłowy zapobiega duplikacji; oddzielne od punktów. Zmiana progów przelicza poziom i informuje dziecko bez zmiany XP. Wyłączenie zatrzymuje nowe naliczenia, pozostawia historię, ponowne włączenie bez backfill. P: rozstrzygnąć czy zdarzenia już oczekujące na nagrodę zachowują ścieżkę rozpatrzenia (BR6-01 sugeruje tak) i moment oceny flagi przy akceptacji, katalog kryteriów OD-R07. Brak rankingów i automatycznych kar.
## Architektura i GO (BR6-83–90)
Osobny projekt/baza rodziny na koncie rodzica, brak rejestru centralnego, jeden APK. Rodzic zaufanym administratorem infrastruktury; brak gwarancji ochrony przed nim poza aplikacją. Maksymalna automatyzacja, przewodnik ręczny dopiero po zatwierdzeniu wyniku G14. Niezależny transfer roli i zasobów. Kontrakty, indeksy, schemat i ADR po P0; finalne logo i widoki wyjątkowe przed UI. G01–14 NOT RUN, GO wymaga dowodów i jawnej decyzji. Żadnego prototypu/implementacji w tej zmianie.

## Normatywne rozstrzygnięcia DEC-029
37-execution-rules.md zastępuje wcześniejsze P w zakresie R01–R10. Zgody: próg ściśle >, agregacja per dziecko i dzień rodziny, wszystkie typy objęte polityką, zaksięgowane plus oczekujące rezerwacje bez podwójnego liczenia. Raz wymagane dwie zgody pozostają wymagane, także po północy; zaostrzenie ponownie waliduje, złagodzenie nie usuwa drugiej zgody. Potrącenia tylko na uprzednio zaakceptowanych warunkach; błąd po wydaniu gotówki rozlicz bez ponownego wydania. TASK: tylko IN_PROGRESS zajmuje slot, suma odcinków pracy, wygaśnięcie przy osiągnięciu limitu, rodzic anuluje SUBMITTED z uzasadnieniem, dziecko wycofuje przed decyzją, bez przedłużenia; bezpłatne zaakceptowane wykonanie 1 XP gdy włączone. Retencja od decyzji, automatyczna kopia po zmianie i min. 24 h, 250 MB domyślnie, zachowaj jedyną poprawną, manifest zdjęć, dane tymczasowe 30 dni z ochroną szkiców. Sprzeciw w ciągu 72 h blokuje odzyskanie, ponowna autoryzacja po terminie; usuwanie i raport nieusuniętych zasobów zgodnie z R05. Raporty według R06, katalog i progi XP według R07. Techniczne mechanizmy nadal wymagają G. Rozstrzygnięcia R01–R10 mają status U, nie status zaliczonego testu.
