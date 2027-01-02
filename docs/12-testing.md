# Strategia testów

## Etap C • DEC-041

[Próby rodzinne](../TESTY_QR.md) obejmują test w różnych sieciach, ważność według czasu usługi, odwołanie, odtworzenie po restarcie i zakres ekranu dziecka. Przy odbiorze oddzielić od testów serwisowych, logowania fikcyjnego rodzica oraz odczytu QR w pamięci. Wyniki automatyczne w [TEST_RESULTS](../TEST_RESULTS.md). Nie zaliczać AR-09 na podstawie przygotowanego projektu.
Status: plan, testy jeszcze niewykonane. U = oczekiwane wymaganie, P = proponowana kontrola do zatwierdzenia.
## DEC-038 — dodatkowe próby, wszystkie NOT RUN do odbioru

- B-01. Czysta instalacja i aktualizacja z wcześniejszą bazą demo. Brak wejścia do demo także po restarcie. Lokalna rodzina, jej salda i przełączanie profili działają.
- B-02. AC-FAM-20 z dwojgiem dzieci. Puste konto można usunąć. Wykonanie, odrzucony wniosek lub rozliczony przelew przy saldzie 0 blokuje usunięcie. Sprawdź saldo, otwarte operacje, dane drugiego dziecka, historię transferów, kopie, zdjęcia, restart i brak ponownego użycia ID.
- QR-01. Dwa telefony z jednym wydaniem TEG w różnych sieciach. Użytkownik bez przygotowania technicznego łączy je od wybrania zaproszenia do widocznego panelu dziecka. Zmierz czas, cel <60 s. Bez ręcznej konfiguracji i narzędzi deweloperskich.
- QR-02. Po restarcie obu telefonów zweryfikuj sesję, automatyczną synchronizację w obie strony i wznowienie po utracie sieci bez duplikatów. Odłączenie odbiera dostęp tylko wskazanemu urządzeniu.
- QR-03. Dziecko nie otworzy panelu rodzica ani danych innego dziecka przez UI, powiadomienia, nawigację wstecz, restart, zapisany stan ani bezpośrednie żądanie. Odmowa również po odłączeniu. AC-FAM-03/04 sprawdzać w tej samej wersji.

## FAMILY — testy akceptacyjne
| ID | Wejście/scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-FAM-01 | Instalacja tego samego APK na trzech telefonach; wybór ról | właściwy panel po autoryzacji, deklaracja roli nie daje dostępu |
| AC-FAM-02 | Google i nazwa/hasło; błędne hasło | poprawne logowanie osobno, odmowa błędnego |
| AC-FAM-03 | QR przed i od 300 s według czasu usługi, po anulowaniu i po użyciu | właściwy profil tylko dla ważnego zaproszenia |
| AC-FAM-04 | Dwa urządzenia zużywają ten sam kod równocześnie | najwyżej jedno powodzenie, brak częściowego członkostwa |
| AC-FAM-05 | Delegowany opiekun zatwierdza zadanie w swoim zakresie i poza nim | sukces tylko w zakresie |
| AC-FAM-06 | Próg 100 PLN, wniosek 100 i 100,01 (P: >) | odpowiednio jedna i dwie akceptacje |
| AC-FAM-07 | Ten sam rodzic z dwóch telefonów zatwierdza dwukrotnie | jedna zgoda, brak księgowania ponad próg |
| AC-FAM-08 | Druga osoba zatwierdza, retry, zmiana treści lub cofnięcie uprawnień | jeden zapis dla ważnych zgód; nieważne nie księgują |
| AC-FAM-09 | Wypłata z dwiema zgodami, bez wydania gotówki | brak obciążenia do potwierdzenia wydania |
| AC-FAM-10 | Prywatne finanse rodzeństwa, zmiana widoczności | odczyt wyłącznie dopuszczonych informacji, także bez UI |
| AC-FAM-11 | Wyłączona funkcja pożyczki | brak nowego wniosku, istniejący dług i historia dostępne |
| AC-FAM-12 | Dwa telefony jednego dziecka, odłączenie jednego | drugi działa; odłączony nie synchronizuje ani nie zapisuje |
| AC-FAM-13 | Zmiana telefonu, ponowne parowanie | ten sam profil, saldo i historia |
| AC-FAM-14 | Rodzic otwiera aplikację, opcjonalna dodatkowa blokada finansowa | PIN/biometria; odmowa bez odblokowania |
| AC-FAM-15 | Dziecko ponownie otwiera aplikację | automatyczna sesja, opcjonalna blokada zgodna z ustawieniem |
| AC-FAM-16 | Próba drugiego aktywnego profilu na urządzeniu lub w drugiej rodzinie | blokada modelu MVP, brak mieszania cache |
| AC-FAM-17 | Transfer właściciela: akceptacja, odmowa i równoległa próba | dokładnie jeden właściciel, historia zachowana |
| AC-FAM-18 | Odzyskanie Google i delegowany zastępca; nieuprawniona próba | odzyskanie wyłącznie zgodnie z bezpieczną procedurą |
| AC-FAM-19 | Dezaktywacja z historią i otwartymi wnioskami | brak nowych działań, jawne rozliczenie wniosków, historia zachowana |
| AC-FAM-20 | Założyciel, nieaktywny profil bez historii, podgląd, potwierdzenie i ponowna autoryzacja. Próba z historią, anulowanie, inna rola, wyścig lub błąd kopii | tylko poprawna próba usuwa konto także z lokalnych kopii. Pozostałe dane nienaruszone, brak ponownego użycia ID. |
| AC-FAM-21 | Offline szkic, operacja krytyczna, konflikt po synchronizacji | szkic zachowany, brak pozornego sukcesu, ponowna walidacja |
| AC-FAM-22 | Start rodzica i kopia ręczna, awaria Drive | status zgodny z wynikiem, brak fałszywej kopii |
| AC-FAM-23 | Odtworzenie prawidłowej i uszkodzonej kopii | integralna kopia przywracalna, uszkodzona odrzucona |
| AC-FAM-24 | Zdjęcie z prywatnym ACL, obcy użytkownik, odebranie uprawnienia | brak dostępu nieuprawnionego, brak publicznego linku |
| AC-FAM-25 | Retencja zdjęcia minęła, otwarte zgłoszenie | zgodnie z polityką, historia zadania bez utraty |
| AC-FAM-26 | Bezpośrednie próby odczytu/zapisu obcej rodziny i eskalacji roli | odmowa w usłudze |
| AC-FAM-27 | Przekroczenie darmowego limitu, wyłączony telefon właściciela | brak opłat i pozornego sukcesu; pozostałe urządzenia działają gdy usługa dostępna |

## Pozostałe moduły
TASK: AC-TASK-01–11 w [03-requirements.md](03-requirements.md). BANK: AC-EX, AC-BANK, AC-INT, AC-GROW, AC-TR, AC-LOAN, AC-COR, AC-REP, AC-SEC w [05-finances.md](05-finances.md).
P: testy jednostkowe reguł i kalkulacji, integracyjne reguł dostępu w emulatorze i na darmowej konfiguracji, testy współbieżności i retry, E2E na co najmniej dwóch urządzeniach Android, offline i odtworzenie. Dane syntetyczne. Każdy test wiąże identyfikator wymagania, wynik, wersję i dowód; brak wykonanych testów nie oznacza zaliczenia.
## Bramka architektoniczna
Przed implementacją domeny udowodnić bez płatnego billing: bezpieczne parowanie, logowanie nazwą i reset, odwoływalne sesje, izolację rodzin, podwójną zgodę, prywatny Drive z własnymi kontami Google użytkowników plików; współdzielone konto wyłącznie negatywny przypadek bezpieczeństwa, kopię/odtworzenie, powiadomienia i naliczanie okresowe. Jeśli nie, zgłosić konflikt wymagań i alternatywę.

## Ankieta nr 3 — testy NOTIFICATIONS, REPORTS, GROW
| ID | Scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-NOT-01 | Potwierdzona operacja i ponowienie synchronizacji | jedno zdarzenie na odbiorcę, brak podwójnego alertu na urządzeniu |
| AC-NOT-02 | Rodzic bez delegacji, dziecko obcej rodziny, cofnięte prawa | brak dostępu do zdarzenia i szczegółu |
| AC-NOT-03 | Wyłączona kategoria | brak alertu tej kategorii, historia operacji zachowana |
| AC-NOT-04 | Cisza 22–07, zdarzenie o 23 | skrzynka aktualizowana, alert wyciszony |
| AC-NOT-05 | Przypomnienia włączone, wniosek już rozpatrzony | brak kolejnego przypomnienia po weryfikacji stanu |
| AC-NOT-06 | Przeczytanie na drugim telefonie | stan członka zsynchronizowany |
| AC-NOT-07 | Zablokowany ekran, operacja finansowa | ogólny komunikat bez prywatnej treści |
| AC-NOT-08 | Brak zgody Android, brak sieci lub limit | skrzynka odzyskuje historię po synchronizacji; brak płatnego fallbacku |
| AC-REP3-01 | Zakres dnia, tygodnia, miesiąca, roku, własny, granica północy | poprawne przedziały w strefie rodziny |
| AC-REP3-02 | Zadanie z dwiema poprawkami | jedno wykonanie, dwa zdarzenia zwrotu, czas bez oczekiwania |
| AC-REP3-03 | Brak zaakceptowanych wykonań | brak średniej zamiast zera |
| AC-REP3-04 | Wymiana, pożyczka, wypłata, przelew | prawidłowe kategorie, brak podwójnego liczenia i mieszania jednostek |
| AC-REP3-05 | Rodzinny przelew wewnętrzny | nie zwiększa zewnętrznych przepływów rodziny |
| AC-REP3-06 | Porównanie rodzeństwa i delegacja | brak rankingu, tylko uprawnione dane |
| AC-REP3-07 | CSV i PDF, tekst zaczynający się od znaku formuły | lokalny eksport, bezpieczny CSV, zgodne sumy |
| AC-REP3-08 | Dwa urządzenia po końcu miesiąca i późniejsza korekta | spójne podsumowanie, deduplikacja zdarzenia, jawna aktualizacja |
| AC-REP3-09 | Niekompletny cache i niezaksięgowane odsetki | oznaczenie niepełności, brak pozornie pełnego wyciągu |
| AC-GROW3-01 | Osiągnięcia wyłączone / własna definicja | brak nowych nagród przy wyłączeniu, poprawna konfiguracja |
| AC-GROW3-02 | Dwa urządzenia wykrywają to samo osiągnięcie | jedna odznaka, najwyżej jeden wniosek o punkty |
| AC-GROW3-03 | Odrzucenie nagrody / podwójna akceptacja punktów przez retry | brak wypłaty przy odmowie; jedna przy zgodzie |
| AC-GROW3-04 | Premia bez uzasadnienia lub ujemna / poprawna premia | odmowa błędnej, poprawna z audytem i jednym wpisem |
| AC-GROW3-05 | Wymiana punktów przy aktywnych poziomach | XP nie maleje, saldo oddzielne |
| AC-GROW3-06 | Zmiana progu XP, wyłączenie poziomów | jawna zmiana, historia zachowana, brak rankingu |
| AC-GROW3-07 | Zmiana trybu edukacji offline | właściwe wyjaśnienia bez zewnętrznej usługi |
| AC-GROW3-08 | Kalkulator: saldo 1000, 5%, 30 dni w roku 365-dniowym | prognoza 4,11 przy założeniu BANK; brak księgowania |
| AC-GROW3-09 | Cel nieosiągalny, brak przyszłych wpłat i stopa 0 | czytelny komunikat, brak błędów liczbowych |
| AC-GROW3-10 | Kalkulator pożyczki 0% i oprocentowanej | zgodność z BANK, suma rat = kapitał + odsetki, brak uruchomienia |
| AC-GROW3-11 | Szacowane odsetki przed i po kapitalizacji | oddzielne od salda dostępnego, zgodna aktualizacja okresu |
| AC-GROW3-12 | Informacja zwrotna i próba odczytu przez rodzeństwo | prywatność, brak automatycznych punktów |

Testy są planem, nie wynikami. Testować również brak opłat przy limitach, brak prywatnych danych w alertach i eksportach, brak sekretów FCM w APK. Wyzwania, budżet i quizy wykluczone z zakresu testów MVP poza sprawdzeniem ich braku w interfejsie.

## Ankieta nr 4 — testy UI/UX (plan)
| ID | Scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-UI-01 | Motyw jasny/ciemny/systemowy, obie role | Wspólna identyfikacja, ustawienia działają, brak maskotki |
| AC-UI-02 | Nawigacja obu ról | Pięć właściwych zakładek, dzwonek z licznikiem |
| AC-UI-03 | Wyłączona pożyczka i aktywny dług | Brak nowego wniosku, dostępna historia i spłata |
| AC-UI-04 | Filtry i wyszukiwanie zadań/operacji/wniosków | Poprawny zakres, reset i stan pusty |
| AC-UI-05 | Start dziecka, kafelki i aktywne zadanie | Dane właściwego dziecka, dostępne kluczowe informacje |
| AC-UI-06 | Start zadania, brak sieci, restart aplikacji | Czas z potwierdzonego startu; brak fałszywego zakończenia |
| AC-UI-07 | Zakończenie, wymagane zdjęcie, upload nieudany | Szkic zachowany, brak wysłania bez wymaganego zdjęcia |
| AC-UI-08 | Bank i kantor: saldo 1111, pakiet 1000 | Oddzielne rachunki, tylko całkowite pakiety, wynik i reszta |
| AC-UI-09 | Kolejka rodzica i filtry zakresu | Tylko delegowane dzieci i wnioski |
| AC-UI-10 | Ocena zadania z poprawką i zmianą punktów | Historia i szczegóły, pojedyncza decyzja wg reguł |
| AC-UI-11 | Profil dziecka, delegacje, urządzenia | Pięć sekcji, tylko dozwolone akcje |
| AC-UI-12 | Formularz zadania podstawowy/zaawansowany | Walidacja i zachowanie wszystkich ustawień |
| AC-UI-13 | Finansowe potwierdzenie, podwójna zgoda, wydanie | Podgląd, właściwy etap, żadnego przedwczesnego księgowania |
| AC-UI-14 | Próba zatwierdzenia zbiorczego lub ponownego tapnięcia | Brak zbiorczej akcji i duplikacji |
| AC-UI-15 | Awatar, kolor, kafelki, tryb edukacji | Preferencje działają bez zmiany praw i ukrywania zobowiązań |
| AC-UI-16 | Awaria, limit, konflikt, nieznany wynik, deep link po odwołaniu | Właściwy stan, retry istniejącej operacji, brak wycieku i opłat |
| AC-UI-17 | Skala tekstu 100/150/200%, mały telefon | Czytelne kwoty, akcje i przewijanie |
| AC-UI-18 | Kontrast obu motywów i kolory dzieci | Kryteria A11Y-01, statusy niezależne od koloru |
| AC-UI-19 | TalkBack, fokus, klawiatura i dialog | Czytelne etykiety, logiczny fokus, licznik bez ciągłych komunikatów |
| AC-UI-20 | Cele dotyku, wykresy i alternatywa tekstowa | 48 dp, tabela i opis |
| AC-UI-21 | Wyłączone animacje/dźwięki/wibracje | Brak efektów, sukces nadal czytelny |
| AC-UI-22 | Angielski domyślny, polski, dłuższe teksty, tablet | Lokalne formaty i responsywny układ bez ucięcia |
| AC-UI-23 | Przewodnik pominięty, lokalna pomoc offline | Dostęp do funkcji po autoryzacji, pomoc dostępna |
| AC-UI-24 | Offline, brak cache, niepełny raport | Widoczna aktualność, brak fałszywego zera i sukcesu |
Dodatkowo każdy ekran katalogu 18-screen-catalog.md przechodzi test dostępu, stanów, akcji i walidacji; nie uznawać testów za wykonane. Kryteria A11Y w 20-accessibility.md.

## Ankieta nr 5 i korekta DEC-027 — bramka architektoniczna
14 eksperymentów G01–G14, procedura i kryteria PASS w [22-feasibility-gate.md](22-feasibility-gate.md). Wszystkie NOT RUN. Testować bezpośrednie żądania z niezaufanego klienta, nie tylko UI. Emulator nie zastępuje testu Spark, Drive i fizycznych urządzeń. Wynik FAIL/BLOCKED wymaga alternatywy i decyzji; bez billing. Po GO realizować testy domenowe z backlogu 25. 

## Status
115 istniejących scenariuszy AC (11 TASK, 24 BANK, 80 w tym pliku) oraz 14 G = 129 planowanych pozycji. Wszystkie NOT RUN. AC-EX-01 rozszerzony o dwa pełne pakiety; nie zwiększa liczby ID. Testy per rodzina, G14 również dwa niezależne projekty.

## Ankieta nr 6
[33-edge-tests.md](33-edge-tests.md): 44 nowe scenariusze AC-BR6-01–44; 18 wektorów FV w 32 jako dane testowe. Wszystkie NOT RUN. Dotychczas 115 AC + 44 nowe AC + 14 G = 173 pozycje planu (nie doliczać FV osobno). Brak uruchomienia.

## Odbiór dokumentacyjny SRS
159 AC (11 TASK, 24 BANK, 80 wspólnych/domenowych, 44 BR6) i 14 G to 173 planowane pozycje, w tym przeglądy dokumentacyjne; nie 173 wykonane testy aplikacji. AC-BR6-42 jest przeglądem dokumentacji. Wszystkie NOT RUN. Wymagać dowodów osobno dla pełnych ścieżek i negatywnych żądań. Wypłata z celu nie zwalnia automatycznie pozostałej alokacji, a zadanie wyłączne utrzymuje blokadę po zgłoszeniu i podczas poprawki. Dla COM-14 sprawdzić osobne etykiety nawigacji obu ról, nigdy etykietę łączoną. Powiązania 28 nie oznaczają pełnego pokrycia.

## DEC-029
26 dodatkowych AC-R-01–26 w 38-execution-tests.md; 159+26=185 AC oraz 14 G = 199 planowanych pozycji. Wszystkie NOT RUN. Liczniki poprzednich etapów historyczne; nie doliczać wektorów obliczeniowych osobno.

## Rozszerzenie AC-UI-22 (DEC-031; NOT RUN)
W ramach istniejącego AC-UI-22: (a) przegląd braku hardkodowanych komunikatów i treści systemowych poza zasobami; (b) dodanie testowego języka przez zmianę wyłącznie zestawu zasobów, bez zmian logiki lub ekranów; (c) kompletność słowników angielskiego i polskiego, stabilność kluczy, zgodność argumentów formatowania i plurals, brak duplikatów; (d) angielski fallback przy brakującym tłumaczeniu; (e) pseudolokalizacja/dłuższy tekst, oba motywy, 200% skali, telefon i tablet; (f) lokalne daty/liczby, brak zmiany waluty, jednostek księgi i reguł; (g) lokalizowane powiadomienia, błędy, raporty i dostępność offline; (h) treści użytkownika zachowane bez tłumaczenia. Gdy dodawany RTL, test kierunkowości. Dodanie tłumaczenia do skompilowanych zasobów może wymagać przebudowania APK. To uszczegółowienie istniejącego AC, nie nowe ID ani zaliczony test.
