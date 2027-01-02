# Wymagania funkcjonalne TEG

## DEC-041 • przygotowanie rodziny i test usługi

U. Podczas zakładania rodziny właściciel może raz wyrazić zgodę na oficjalnym ekranie Google. Nie wymagać od rodziny zakładania i konfigurowania projektu. Na telefonie dziecka wystarcza QR. Uzgodniony wyjątek dotyczy tylko jednego testowego projektu Spark z fikcyjnymi kontami, bez rozliczeń. Kryterium AR-09 pozostaje otwarte.

Status: robocza specyfikacja SRS, 2026-12-28. U = ustalone w rozmowie; P = propozycja projektowa do przeglądu. Nie rozpoczynać implementacji przed zatwierdzeniem specyfikacji i architektury.

## Zakres i role
- U: każda rodzina ma własną niezależną bazę na koncie głównego rodzica (DEC-027); aplikacja na urządzeniach rodziców i dzieci. Rodzice zarządzają, dzieci przeglądają własne dane i składają zgłoszenia.
- P: właściciel rodziny zaprasza opiekunów i dzieci, zarządza uprawnieniami oraz odwołuje dostęp; co najmniej jeden właściciel pozostaje aktywny. Kod zaproszenia jednorazowy i wygasający. Kontrola dostępu również w warstwie danych.
- U: konfiguracja domyślna rodziny z możliwością indywidualizacji parametrów. Google Drive jest zatwierdzony do prywatnych zdjęć i kopii, Firestore Spark warunkowo do danych strukturalnych w odrębnym projekcie rodziny.

## Task — MVP
| ID | Wymaganie | Status |
|---|---|---|
| FR-TASK-01 | Rodzic tworzy i edytuje katalog: nazwa, opis, wartość punktowa, indywidualna stawka, limit lub brak limitu, okres i zakres limitu, równoległość, opcjonalny czas wygaśnięcia, tryb zdjęć | U |
| FR-TASK-02 | Dziecko przegląda dostępne zadania, rozpoczyna i kończy wykonanie; system zapisuje czas obu zdarzeń | U |
| FR-TASK-03 | Limit rodzinny albo indywidualny; zadania wyłączne blokują równoległe rozpoczęcie | U |
| FR-TASK-04 | Rezygnacja dziecka, anulowanie przez rodzica, automatyczne zwolnienie po czasie | U |
| FR-TASK-05 | Zgłoszenie z komentarzem i zdjęciami; zdjęcie wymagane/opcjonalne/wyłączone według definicji | U |
| FR-TASK-06 | Rodzic akceptuje (może zmienić punkty), odrzuca lub zwraca do poprawy | U |
| FR-TASK-07 | P: szczegółowa historia prób; U: atomowe jednokrotne księgowanie po ostatecznej akceptacji (AR-32/37) | U/P |
| FR-TASK-08 | Dziecko proponuje własną pracę i stawkę, rodzic przyjmuje, zmienia stawkę lub odrzuca | U |
| FR-TASK-09 | P: archiwizacja zamiast usuwania historii; U: filtrowanie katalogu i kolejka rodzica (FR-UI-12/21); historia dziecka zgodnie z domeną | U/P |

### UC-TASK-001: realizacja zadania
Aktor: dziecko, rodzic, system. Warunki: aktywne członkostwo, dostępna definicja, dopuszczalny limit i równoległość.
1. Dziecko widzi efektywną stawkę i dostępność, wybiera Rozpocznij.
2. System atomowo sprawdza uprawnienia, limit i blokadę; tworzy wykonanie, zapisuje czas startu oraz migawkę reguł.
3. Dziecko kończy pracę, dodaje komentarz/zdjęcie zgodnie z konfiguracją.
4. System waliduje załączniki, zapisuje koniec, czas trwania i status oczekujący; powiadamia opiekunów.
5. Rodzic ocenia zgłoszenie, zatwierdza stawkę lub wpisuje inną nieujemną liczbę punktów.
6. System atomowo zmienia stan i księguje jedną transakcję; informuje dziecko.
Alternatywy: odrzucenie bez wypłaty; zwrot z uzasadnieniem i ponowne zgłoszenie tego samego wykonania; rezygnacja/anulowanie/wygaśnięcie bez wypłaty; brak wymaganej fotografii blokuje zgłoszenie; konflikt równoległy odrzuca drugie rozpoczęcie.
Warunek końcowy: stan terminalny i spójny rejestr punktowy albo oczekiwanie na poprawkę.

### UC-TASK-002: propozycja własnego zadania
Dziecko wpisuje nazwę, opis i proponowane punkty. Rodzic odrzuca z uzasadnieniem albo zatwierdza warunki (także zmienioną stawkę). P: dziecko potwierdza zmienione warunki przed rozpoczęciem; rodzic może zachować propozycję jako jednorazową lub dodać do katalogu. Dalej UC-TASK-001. Samo zatwierdzenie propozycji nie przyznaje punktów.

### Model stanów (P)
IN_PROGRESS -> SUBMITTED -> APPROVED / REJECTED / NEEDS_REVISION.
NEEDS_REVISION -> IN_PROGRESS -> SUBMITTED (historia prób).
IN_PROGRESS -> CANCELLED / EXPIRED. Rodzic może anulować także zgłoszenie przed akceptacją z uzasadnieniem. Stany końcowe nie są edytowane; błędy koryguje osobna operacja audytowa.
U (BR6-08–17): jedno aktywne zadanie dziecka; zadanie wyłączne zachowuje blokadę do ostatecznej decyzji, także przy zgłoszeniu i poprawce. Rezerwacja limitu przy starcie, rozliczenie po akceptacji; odrzucenie/anulowanie/wygaśnięcie zwalnia miejsce. Po limicie wykonanie bez nagrody możliwe po wyraźnym potwierdzeniu dziecka. Okresy kalendarzowe w strefie rodziny, przypisane według startu; zmiana reguł nie działa wstecz. Dokładne zasady wyjątków do zatwierdzenia.

### Dane logiczne (P)
TaskDefinition: id, familyId, name, description, active, defaultPoints, perChildOverrides, limitCount, limitPeriod, limitScope, allowParallel, expiryDuration, photoPolicy.
TaskExecution: id, familyId, taskId, childId, rulesSnapshot, state, startedAt, submittedAt, attempts, comments, attachments, reviewerId, decisionAt, awardedPoints, ledgerEntryId.
TaskProposal: id, childId, description, requestedPoints, offeredPoints, state, reviewerId.
Każda operacja zawiera identyfikator, aktora i czas; nie przechowywać rzeczywistych danych rodziny w repozytorium.

### Kryteria akceptacji i testy
- AC-TASK-01: stawka indywidualna wygrywa z domyślną; bez wyjątku działa domyślna.
- AC-TASK-02: przy dwóch jednoczesnych startach zadania wyłącznego tylko jeden odnosi sukces.
- AC-TASK-03: limit rodzinny współdzielony, indywidualny oddzielny, brak limitu nie blokuje kolejnych wykonań.
- AC-TASK-04: ponowna akceptacja/retry nie dopisuje punktów drugi raz; awaria nie pozostawia połowicznego księgowania.
- AC-TASK-05: odrzucenie, anulowanie i wygaśnięcie nie przyznają punktów.
- AC-TASK-06: brak obowiązkowego zdjęcia uniemożliwia zgłoszenie; niedozwolony załącznik jest odrzucany.
- AC-TASK-07: poprawki zachowują historię, wynagrodzenie dopiero po finalnej akceptacji.
- AC-TASK-08: dziecko nie może zatwierdzić własnej pracy ani odczytać cudzych danych bez uprawnień.
- AC-TASK-09: zmiana stawki katalogowej nie zmienia historii; propozycja bez akceptacji nie skutkuje wypłatą.
- AC-TASK-10: po wygaśnięciu lub anulowaniu zadanie można ponownie rozpocząć, jeśli limit pozwala.
- AC-TASK-11: synchronizacja dwóch urządzeń nie duplikuje zgłoszeń ani powiadomień o rozliczeniu.

## FAMILY — użytkownicy i urządzenia (U)
Pełne wymagania FR-FAM-01–26 i przypadki użycia w [02-users.md](02-users.md). Android/APK, Google lub nazwa i hasło, zaproszenie kodem/QR, delegacje, podwójna akceptacja finansowa, prywatność konfigurowalna, indywidualne flagi funkcji, wiele urządzeń, odzyskiwanie i transfer administracji, dezaktywacja, offline szkice, kopie Drive i retencja zdjęć. W razie rozbieżności specyfikacja FAMILY ma pierwszeństwo.

## Earn / Exchange / Bank / Grow (U)
Szczegółowe wymagania, algorytmy i testy w [05-finances.md](05-finances.md). Pełne pakiety wymiany, każdorazowa zgoda rodzica, migawka kursu, dzienne salda i miesięczne odsetki, jedna waluta, wpłaty/wypłaty, cele, przelewy, pożyczki i korekty. Brak kieszonkowego. Podwójna akceptacja zgodnie z FAMILY.

## NOTIFICATIONS / REPORTS / GROW — ankieta nr 3 (U)
Pełne wymagania FR-NOT-01–07, FR-REP-01–09, FR-GROW-02–17 odpowiednio w [14-notifications.md](14-notifications.md), [15-reports.md](15-reports.md), [16-grow.md](16-grow.md). Centrum powiadomień, preferencje, cisza, przypomnienia, Android bez kosztów jeśli wykonalne; raporty, porównania bez rankingów, CSV/PDF lokalnie; opcjonalne osiągnięcia i poziomy, premie z uzasadnieniem, edukacja, kalkulatory i informacja zwrotna. Brak kar punktowych niezwiązanych z wykonaniem zadania, brak rankingów. Szczegóły P nie są zatwierdzonymi regułami.

## UI/UX (U)
FR-UI-01–40 w [07-ui-ux.md](07-ui-ux.md): styl hybrydowy, zieleń/grafit, Material Design 3, pięć zakładek wg roli, indywidualne decyzje, wspólna kolejka, pełne pakiety, personalizacja i dostępność. Szczegóły wykonawcze P w 17–20. Interfejs nie zastępuje kontroli uprawnień ani księgowania.

## ARCHITECTURE / SECURITY / DEV (U)
54 decyzje AR-01–54 w [08-architecture.md](08-architecture.md), w tym NFR-COST-01. Model danych, bramka, Drive, wydania i backlog w 21–26. Firestore warunkowy, brak implementacji przed GO. Szczegóły P wymagają akceptacji.

## Etap II (U)
Przydzielanie zadań, terminy i monitorowanie terminowości (konsekwencje nie mogą naruszać decyzji o braku kar punktowych niezwiązanych z wykonaniem zadania); wyzwania, budżet planowanych wydatków, lekcje i quizy offline. P: harmonogramy cykliczne i dodatkowe raporty. Nie implementować w MVP bez zmiany zakresu.

## Otwarte decyzje
Implementacyjne szczegóły architektury bez opłat, parowanie i logowanie nazwą, odwoływanie sesji, powiadomienia w tle, prywatny Drive, odzyskanie administratora, automatyzacja odsetek i kopii, pozostałe szczegóły slotu aktywności, granic czasu i algorytmów pożyczkowych (OD-R02/09). Zatwierdzone decyzje w [10-decisions.md](10-decisions.md); propozycje P nie są zatwierdzonymi wymaganiami.

Rejestr reguł: [04-business-rules.md](04-business-rules.md). Macierz: [28-traceability.md](28-traceability.md). Otwarte decyzje: [29-open-decisions.md](29-open-decisions.md). 14 bramek NOT RUN; STOP dla domeny.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-08–18,55: jedno aktywne zadanie dziecka, rezerwacja limitu przy starcie i przypisanie do okresu startu (tydzień od poniedziałku), blokada wyłączna oraz rezerwacja zachowane podczas oceny/poprawki. Stan końcowy bez akceptacji zwalnia zasoby, bez nagrody. Bezpłatne wykonanie po wyczerpaniu limitu z wyraźną zgodą dziecka; czas pracy bez oczekiwania; wygaśnięcie online wg wiarygodnego czasu; zmieniona stawka propozycji wymaga akceptacji dziecka. Maks. aktywna praca 7 dni; krótszy limit rodzica. Tablica stanów 31.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.

## Obowiązkowa lokalizacja (DEC-031, FR-UI-34)
TEG musi umożliwiać łatwe dodawanie i utrzymywanie tłumaczeń innych języków przez edycję oddzielnych plików słownika, bez zmian logiki aplikacji i bez powielania ekranów. MVP po angielsku (domyślnie) i po polsku; kolejne języki mogą zostać dodane później. Teksty dostarczane przez aplikację nie są zapisywane na stałe w kodzie UI, danych biznesowych ani komunikatach generowanych przez logikę. Szczegóły kontraktu: 07-ui-ux.md; odbiór AC-UI-22.
