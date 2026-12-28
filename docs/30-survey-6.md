# Ankieta nr 6 — rejestr zatwierdzonych decyzji
Status U: wszystkie 90 odpowiedzi zatwierdzone przez użytkownika. Razem 260 odpowiedzi sześciu ankiet; korekta DEC-027 nadal obowiązuje. To rejestr normatywny, nie implementacja. W zakresie sprzeczności z wcześniejszym P lub starszym U obowiązuje nowsza decyzja BR6; wcześniejsze niesprzeczne wymagania zachowane. Rozwinięcia w 31-business-spec.md, 32-financial-algorithms.md i 33-edge-tests.md; P nie oznacza U. Własna baza na koncie głównego rodzica, zero kosztów, brak centralnego rejestru. Żadnego GO ani prototypu.
| ID | Źródło OD | Domena | Decyzja | Status |
|---|---|---|---|---|
| BR6-01 | OD-01/02 | FAMILY | Wyłączenie funkcji: blokuj nowe wnioski, istniejące rozpatruj indywidualnie. | U |
| BR6-02 | OD-01/02 | FAMILY | Wyłączenie pożyczek: blokuj nowe, zachowaj obsługę istniejących zobowiązań. | U |
| BR6-03 | OD-01/02 | FAMILY | Podwójna akceptacja konfigurowalna według rodzaju operacji pieniężnej. | U |
| BR6-04 | OD-01/02 | FAMILY | Brak drugiego dostępnego rodzica: operacja oczekuje na drugą zgodę. | U |
| BR6-05 | OD-01/02 | FAMILY | Zmiana kwoty/warunków częściowo zaakceptowanego wniosku unieważnia zgody i rozpoczyna akceptację ponownie. | U |
| BR6-06 | OD-01/02 | FAMILY | Cofnięcie uprawnień akceptującego unieważnia jego zgodę przed finalizacją. | U |
| BR6-07 | OD-01/02 | FAMILY | Opcjonalny dodatkowy próg łącznej wartości operacji w ciągu dnia przeciw dzieleniu wypłat. | U |
| BR6-08 | OD-03 | TASK | Tylko jedno aktywne zadanie na dziecko. | U |
| BR6-09 | OD-03 | TASK | Rezerwacja limitu przy rozpoczęciu, rozliczenie po akceptacji. | U |
| BR6-10 | OD-03 | TASK | Limit przypisany do dnia rozpoczęcia także przy przekroczeniu północy. | U |
| BR6-11 | OD-03 | TASK | Tydzień zaczyna się w poniedziałek. | U |
| BR6-12 | OD-03 | TASK | Blokada zadania wyłącznego trwa po zgłoszeniu do ostatecznej decyzji rodzica. | U |
| BR6-13 | OD-03 | TASK | Poprawka zachowuje rezerwację limitu i blokadę zadania wyłącznego. | U |
| BR6-14 | OD-03 | TASK | Anulowanie, odrzucenie lub wygaśnięcie zwalnia rezerwację, nie daje punktów, zachowuje historię. | U |
| BR6-15 | OD-03 | TASK | Po wyczerpaniu limitu można wykonać bez wynagrodzenia po wyraźnym potwierdzeniu dziecka. | U |
| BR6-16 | OD-03 | TASK | Czas pracy to oddzielne odcinki pracy bez oczekiwania na rodzica. | U |
| BR6-17 | OD-03 | TASK | Wygaśnięcie rozpoznawane przy najbliższej operacji online według wiarygodnego czasu, bez płatnego harmonogramu. | U |
| BR6-18 | OD-03 | TASK | Zmiana stawki proponowanej przez dziecko wymaga jego akceptacji przed wykonaniem. | U |
| BR6-19 | OD-04 | BANK | Odsetki oszczędności ACT/ACT: 365 lub 366 dni zależnie od roku. | U |
| BR6-20 | OD-04 | BANK | Podstawą jest saldo na koniec dnia kalendarzowego. | U |
| BR6-21 | OD-04 | BANK | Zaokrąglenie HALF_UP dopiero przy miesięcznej kapitalizacji. | U |
| BR6-22 | OD-04 | BANK | Nowa stopa obowiązuje od następnego dnia, wcześniejsze dni zachowują starą. | U |
| BR6-23 | OD-04 | BANK | Odsetki od całego zaksięgowanego salda, także środków wydzielonych i zarezerwowanych. | U |
| BR6-24 | OD-04 | BANK | Zaległe miesiące rozliczane chronologicznie jednokrotnie, z uwzględnieniem wcześniejszych kapitalizacji. | U |
| BR6-25 | OD-04 | BANK | Kwota zerowa po zaokrągleniu: bez wpisu księgi, okres oznaczony jako rozliczony. | U |
| BR6-26 | OD-04 | BANK | Zmiana strefy czasowej od początku następnego miesiąca, bez zmiany rozliczonych dni. | U |
| BR6-27 | OD-04 | BANK | Korekta zamkniętego miesiąca jest nową operacją w bieżącym okresie, zachowuje historyczne rozliczenia. | U |
| BR6-28 | OD-05 | LOANS | Pożyczki: proste odsetki od pozostałego kapitału, bez kapitalizacji długu. | U |
| BR6-29 | OD-05 | LOANS | Równe części kapitału plus odsetki od pozostałego długu. | U |
| BR6-30 | OD-05 | LOANS | Naliczanie od dnia uruchomienia do dnia poprzedzającego spłatę danej części kapitału. | U |
| BR6-31 | OD-05 | LOANS | Brak wybranego dnia w miesiącu: termin w ostatnim dniu miesiąca. | U |
| BR6-32 | OD-05 | LOANS | Spłata: najpierw należne odsetki, następnie kapitał. | U |
| BR6-33 | OD-05 | LOANS | Częściowa wcześniejsza spłata skraca okres przy zachowaniu planowanych części kapitałowych. | U |
| BR6-34 | OD-05 | LOANS | Brak dodatkowych opłat za wcześniejszą spłatę. | U |
| BR6-35 | OD-05 | LOANS | Po terminie dotychczasowe proste odsetki od niespłaconego kapitału, bez kar i podwyższonej stopy. | U |
| BR6-36 | OD-05 | LOANS | Reakcje na zaległość: przypomnienia, ręczne rozliczenie lub wcześniej uzgodnione automatyczne potrącenie dostępnych pieniędzy. | U |
| BR6-37 | OD-05 | LOANS | Przy niedoborze środków potrąć dostępną część, reszta zaległa; bez ujemnego salda. | U |
| BR6-38 | OD-05 | LOANS | Bez aneksów aktywnej pożyczki w MVP poza przewidzianą wcześniejszą spłatą. | U |
| BR6-39 | OD-05 | LOANS | Wniosek wycofywalny przed uruchomieniem; później tylko spłata lub formalna korekta. | U |
| BR6-40 | OD-05 | LOANS | Limit zadłużenia: niespłacony kapitał plus rezerwowane kwoty nowych pożyczek. | U |
| BR6-41 | OD-06 | BANK | Dziecko samodzielnie wydziela środki na cel wyłącznie z dostępnego salda. | U |
| BR6-42 | OD-06 | BANK | Zwolnienie środków z celu po akceptacji rodzica. | U |
| BR6-43 | OD-06 | BANK | Cel osiągnięty pozostaje z wydzielonymi środkami do decyzji o wykorzystaniu. | U |
| BR6-44 | OD-06 | BANK | Zakup z celu: jedna powiązana wypłata po zgodzie rodzica. | U |
| BR6-45 | OD-06 | BANK | Przelewy między dziećmi wyłącznie pieniężne. | U |
| BR6-46 | OD-06 | BANK | Dezaktywacja odbiorcy przed akceptacją: anulowanie przelewu i zwolnienie rezerwacji. | U |
| BR6-47 | OD-06 | BANK | Korekta przy braku środków: wstrzymaj, pokaż problem rodzicowi, bez ujemnego salda. | U |
| BR6-48 | OD-06 | BANK | Korekta wymaga opisu, powiązania z oryginałem, autora i czasu. | U |
| BR6-49 | OD-07 | PARAMETERS | Waluty MVP: PLN, EUR, USD, GBP, dwie cyfry dziesiętne. | U |
| BR6-50 | OD-07 | PARAMETERS | Zmiana waluty po pierwszej transakcji niedostępna w MVP. | U |
| BR6-51 | OD-07 | PARAMETERS | Maksymalna stopa roczna 100% jako granica techniczna; niższe limity konfigurowalne przez rodzica. | U |
| BR6-52 | OD-07 | PARAMETERS | Maksymalna pojedyncza operacja pieniężna 100 000 jednostek waluty. | U |
| BR6-53 | OD-07 | PARAMETERS | Maksymalne saldo punktowe 1 000 000 000 pkt. | U |
| BR6-54 | OD-07 | PARAMETERS | Maksymalny okres pożyczki 36 miesięcy. | U |
| BR6-55 | OD-07 | PARAMETERS | Maksymalny czas aktywnego wykonania zadania 7 dni; rodzic może ustalić krótszy. | U |
| BR6-56 | OD-07 | PARAMETERS | Limity tekstu: nazwa 100 znaków, opis zadania 2000, komentarz 1000. | U |
| BR6-57 | OD-07 | PARAMETERS | Stopa początkowa 0%; kantor i pożyczki wymagają świadomej konfiguracji rodzica. | U |
| BR6-58 | OD-08 | PRIVACY | Domyślna retencja zdjęć wykonanych zadań 90 dni. | U |
| BR6-59 | OD-08 | PRIVACY | Zdjęcia nierozstrzygniętego zgłoszenia chronione do ostatecznej decyzji. | U |
| BR6-60 | OD-08 | PRIVACY | Domyślnie 7 ostatnich poprawnych kopii i konfigurowalny limit miejsca. | U |
| BR6-61 | OD-08 | PRIVACY | Domyślna retencja centrum powiadomień 90 dni. | U |
| BR6-62 | OD-08 | PRIVACY | Trwałe usunięcie profilu z zobowiązaniami: najpierw rozliczenie, potem osobna procedura bez naruszenia księgi. | U |
| BR6-63 | OD-08 | PRIVACY | Likwidacja rodziny: opcjonalny eksport, ponowna autoryzacja właściciela, jawne potwierdzenie, kontrolowane usunięcie danych i sesji. | U |
| BR6-64 | OD-08 | PRIVACY | Sekret odzyskiwania kopii przechowywany przez rodzica poza urządzeniem, z opcjonalną bezpieczną delegacją. | U |
| BR6-65 | OD-08 | PRIVACY | Brak klucza kopii: brak tylnej furtki i możliwości odszyfrowania bez właściwego klucza. | U |
| BR6-66 | OD-09 | REPORTS | Zarobione punkty przypisane do daty efektywnej zaakceptowanej operacji księgowej. | U |
| BR6-67 | OD-09 | REPORTS | Średni czas: wyłącznie zaakceptowane wykonania, wszystkie odcinki pracy bez oczekiwania. | U |
| BR6-68 | OD-09 | REPORTS | Każdy zwrot do poprawy oraz odrębna liczba zadań wymagających poprawek. | U |
| BR6-69 | OD-09 | REPORTS | Raport rodziny eliminuje wewnętrzne przelewy z sum zewnętrznych wpływów i wydatków. | U |
| BR6-70 | OD-09 | REPORTS | Po korektach powstaje aktualna wersja raportu z informacją o korektach. | U |
| BR6-71 | OD-10 | GROW | Własne osiągnięcia: konfigurowalne progi katalogu mierzalnych warunków oraz przyznawane ręcznie. | U |
| BR6-72 | OD-10 | GROW | Jedno zdobycie osiągnięcia; powtarzalne wyzwania dopiero etap II. | U |
| BR6-73 | OD-10 | GROW | Odmowa nagrody punktowej zachowuje odznakę, bez punktów. | U |
| BR6-74 | OD-10 | GROW | 1 XP za każde zaakceptowane wykonanie zadania. | U |
| BR6-75 | OD-10 | GROW | Zmiana progów XP przelicza wyświetlany poziom bez zmiany XP i informuje dziecko. | U |
| BR6-76 | OD-10 | GROW | Wyłączenie osiągnięć/XP zachowuje historię, zatrzymuje nowe naliczenia, bez naliczania wstecz. | U |
| BR6-77 | OD-10 | GROW | Błędne osiągnięcie oznacz do przeglądu rodzica, bez automatycznego odbierania punktów. | U |
| BR6-78 | OD-11 | SCALE | Projektowy limit dzieci w rodzinie 10. | U |
| BR6-79 | OD-11 | SCALE | Projektowy limit dorosłych opiekunów łącznie z właścicielem 6. | U |
| BR6-80 | OD-11 | SCALE | Projektowy limit aktywnych urządzeń jednego profilu 5. | U |
| BR6-81 | OD-11 | SCALE | Test obciążenia jednej rodziny: 100 wykonań zadań i 50 operacji finansowych dziennie. | U |
| BR6-82 | OD-11 | SCALE | Docelowa rezerwa darmowych limitów podczas testu 50%. | U |
| BR6-83 | OD-12–14 | ARCH | Maksymalna automatyzacja tworzenia niezależnej bazy; jednorazowy przewodnik konsoli Firebase dopuszczalny tylko po zatwierdzeniu po prototypie. | U |
| BR6-84 | OD-12–14 | ARCH | Rodzic zaufanym administratorem własnej bazy; brak gwarancji ochrony przed właścicielem projektu, ochrona przed nieuprawnionymi użytkownikami. | U |
| BR6-85 | OD-12–14 | ARCH | Transfer roli TEG i odrębna potwierdzona procedura transferu infrastruktury, jeśli zmienia się właściciel. | U |
| BR6-86 | OD-12–14 | ARCH | Okres ochronny awaryjnego odzyskania administracji 72 godziny. | U |
| BR6-87 | OD-12–14 | ARCH | Kontrakty techniczne i schemat dopracować po prototypie, ADR i zatwierdzenie przed zależną implementacją. | U |
| BR6-88 | OD-12–14 | ARCH | Finalne logo i brakujące widoki wyjątkowe po zamknięciu reguł biznesowych, przed implementacją UI. | U |
| BR6-89 | OD-12–14 | ARCH | Utrata klucza APK: odrębna procedura, ochrona i eksport danych, brak automatycznego zaufania nowemu podpisowi, świadome przejście. | U |
| BR6-90 | OD-12–14 | ARCH | GO tylko po dowodach wszystkich G01–14, rozwiązaniu blockerów i jawnej decyzji właściciela projektu. | U |
