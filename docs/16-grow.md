# GROW — motywacja i edukacja finansowa SRS
Status: U = zatwierdzone 2026-12-28; P = szczegóły do przeglądu. Cele oszczędnościowe finansowe w 05-finances.md.

## Wymagania U
| ID | Wymaganie | Etap |
|---|---|---|
| FR-GROW-02 | Osiągnięcia opcjonalne, włączane przez rodzica | MVP |
| FR-GROW-03 | Wbudowane i własne osiągnięcia | MVP |
| FR-GROW-04 | Odznaki i opcjonalne punkty za zgodą rodzica | MVP |
| FR-GROW-05 | Premie uznaniowe rodzica z uzasadnieniem i historią | MVP |
| FR-GROW-06 | Wyzwania | II |
| FR-GROW-07 | Opcjonalne poziomy doświadczenia konfigurowalne przez rodzica | MVP |
| FR-GROW-08 | Brak rankingów dzieci, indywidualny rozwój | MVP |
| FR-GROW-09 | Brak kar punktowych niezwiązanych z zadaniami | MVP |
| FR-GROW-10 | Krótkie wyjaśnienia operacji finansowych | MVP |
| FR-GROW-11 | Tryb podstawowy i zaawansowany wybierany przez rodzica | MVP |
| FR-GROW-12 | Kalkulator oszczędności, oprocentowania i czasu do celu | MVP |
| FR-GROW-13 | Kalkulator pożyczkowy przed wnioskiem | MVP |
| FR-GROW-14 | Budżet planowanych wydatków | II |
| FR-GROW-15 | Lekcje i quizy offline | II |
| FR-GROW-16 | Odsetki zaksięgowane i szacowane | MVP |
| FR-GROW-17 | Pochwały, uwagi i indywidualna informacja zwrotna | MVP |

## UC-GROW-002 — osiągnięcia
Aktorzy: rodzic, dziecko, system. Rodzic aktywuje funkcję dla dziecka, wybiera wbudowaną definicję lub tworzy własną. P: nazwa, opis, ikona z lokalnego katalogu, kryterium z bezpiecznego zamkniętego zestawu, próg, opcjonalna nagroda punktowa, aktywność. Kryteria przykładowe: pierwsze zatwierdzone zadanie, N zaakceptowanych wykonań, osiągnięcie celu, zgromadzenie określonej kwoty, pierwsza spłata. Bez własnych skryptów i bez rankingu. P: kryteria na potwierdzonych danych, jednorazowe osiągnięcie na dziecko i wersję logiczną definicji (edycja nazwy nie resetuje nagrody); powtarzalne wyzwania dopiero II. 
1. Po synchronizacji system wylicza spełnienie warunku lub przedstawia propozycję do oceny (P: automatyczna odznaka po zweryfikowanym spełnieniu; własne kryterium manualne wymaga decyzji dorosłego).
2. Osiągnięcie ma unikalny klucz childId/achievementId. Ponowienia nie tworzą drugiej odznaki.
3. Opcjonalne punkty tworzą wniosek do rodzica, nie zmieniają salda automatycznie.
4. Uprawniony rodzic akceptuje albo odrzuca nagrodę; przy akceptacji atomowo księguje pojedynczy wpis ACHIEVEMENT_REWARD, powiadamia dziecko. Odrzucenie punktów nie odbiera odznaki (P).
Wyłączenie funkcji wstrzymuje nowe osiągnięcia, nie usuwa historii. P: korekta błędnych danych oznacza osiągnięcie do przeglądu, nie konfiskuje automatycznie przyznanych punktów. 
## UC-GROW-003 — premia uznaniowa
Rodzic z uprawnieniem do przyznania punktów wybiera dziecko, dodatnią całkowitą liczbę punktów i obowiązkowe uzasadnienie. Podgląd, potwierdzenie, zapis BONUS z aktorem, czasem i operationId, jedno uznanie księgi. Brak ujemnych premii lub kar; korekta błędnego wpisu tylko procedurą BANK, nie jako sankcja. Nie wprowadzać cyklicznego kieszonkowego. P: punktowe premie nie podlegają progowi walutowemu, zgodnie z zasadą nagród punktowych FAMILY; osobne uprawnienie i ewentualny limit do przeglądu.
## UC-GROW-004 — poziomy doświadczenia
Rodzic włącza funkcję i konfiguruje rosnące progi oraz nazwy poziomów (P: progi całkowite, nieujemne, niepowtarzalne). XP niezależne od pieniędzy i punktów wymienialnych. P: XP naliczane raz za zaakceptowane wykonanie według prostej reguły (np. 1 XP za zadanie, wartości przykładowe), bez zakupu XP i bez automatycznych nagród finansowych. Widok indywidualnego postępu, brak porównywania poziomów. Wymiana punktów nie obniża XP. Zmiana progów może zmienić wyświetlany poziom, nie historię XP; wersjonować i wyjaśnić zmianę (P). Wyłączenie ukrywa bieżący mechanizm, zachowuje historię; bez naliczania w okresie wyłączenia (P).
## UC-GROW-005 — wyjaśnienia finansowe
Tryb podstawowy: krótkie zdania, przykład, kwota i skutek dla salda. Zaawansowany: również formuła, stopa, jednostki, daty, harmonogram, rozróżnienie kapitału/odsetek. Rodzic wybiera tryb indywidualnie, bez profilowania wieku. Wyjaśnienia wbudowane w APK, offline, bez AI i zewnętrznych usług. Ekrany transakcji zawierają kontekst, nie obowiązkowe quizy.
## UC-GROW-006 — kalkulator oszczędności
Dziecko podaje saldo początkowe, cel, horyzont i hipotetyczne przyszłe wpłaty; system stosuje aktualną efektywną stopę albo jawną hipotetyczną stopę (P). Prognoza dzienna według zatwierdzanego algorytmu BANK, miesięczna kapitalizacja, jawne założenia dat przyszłych wpłat; nie księguje niczego. P: przy braku dodatnich wpłat/odsetek i nieosiągalnym celu pokazać „nie osiągniesz celu przy tych założeniach”, nie nieskończoność; limit symulacji np. 30 lat do przeglądu. Nie utożsamiać przyszłych punktów z gwarantowanymi pieniędzmi; ewentualne hipotetyczne wymiany tylko pełnymi pakietami. Wyniki szacunkowe.
## UC-GROW-007 — kalkulator pożyczki
Przed wnioskiem dziecko wpisuje kwotę, stopę, termin i wariant spłaty zgodnie z konfiguracją. Wyświetlić harmonogram prognozowany, raty, kapitał, odsetki, sumę spłat, koszt ponad kapitał. Ta sama biblioteka obliczeń co BANK, żadnych odmiennych formuł UI. Wcześniejsza spłata jako opcjonalna symulacja (P). Porównać z indywidualnym limitem zadłużenia; kalkulacja nie jest przyznaniem pożyczki ani obietnicą akceptacji. Wniosek tworzy się wyłącznie przez istniejący UC-LOAN-001 online.
## UC-GROW-008 — szacowane odsetki
Pokazać zaksięgowane odsetki i oddzielnie szacunek narosły od początku miesiąca na podstawie znanych sald dziennych; P: opcjonalna prognoza do końca miesiąca przy niezmienionym saldzie i stopie, jawnie oznaczona. Korzystać z BANK; nie dodawać szacunku do dostępnego salda. Po kapitalizacji pokazać rzeczywisty wpis i nowy okres. Offline oznaczyć datę danych.
## UC-GROW-009 — informacja zwrotna
Uprawniony rodzic wybiera dziecko, typ pochwała/uwaga, treść, opcjonalne powiązanie z zadaniem lub celem. Zapis z autorem i czasem, powiadomienie dziecka. P: prywatne dla odbiorcy i uprawnionych dorosłych, bez automatycznego naliczania lub odbierania punktów; edycja przez wersję lub wycofanie z audytem. Dziecko widzi własną historię. Brak publicznego porównywania.
## Dane logiczne (P)
AchievementDefinition(id,familyId,criterionType,threshold,version,active,rewardPoints); AchievementAward(id,childId,definitionId,earnedAt,ruleSnapshot,status); AchievementRewardRequest(awardId,points,status,ledgerOperationId); XPEntry(id,childId,sourceExecutionId,delta,policyVersion); LevelPolicy(childId,enabled,thresholds); EducationPreferences(childId,mode); Feedback(id,childId,authorId,type,text,sourceId,createdAt,version). Symulacje domyślnie lokalne i nietrwałe. Uprawnienia i izolacja FAMILY, księga BANK. 
## Etap II
Wyzwania czasowe, budżety wydatków, offline lekcje i quizy: decyzja zakresowa, nie pełna specyfikacja. Nie implementować ich w MVP ani nie wprowadzać mechanizmu kar. 
## Testy
AC-GROW3-01–12 w 12-testing.md.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-71–77: mierzalne katalogowe progi lub ręczne przyznanie, jednorazowe osiągnięcia, odrzucenie nagrody zachowuje odznakę, 1 XP za zaakceptowane wykonanie, zmiana progów przelicza poziom i informuje bez zmiany XP, wyłączenie zachowuje historię i nie nadrabia wstecz, błąd oznacz do przeglądu bez automatycznego odebrania punktów. Patrz 31.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.
