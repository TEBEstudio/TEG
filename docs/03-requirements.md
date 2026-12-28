# Wymagania funkcjonalne TEG

Status: robocza specyfikacja SRS, 2026-12-28. U = ustalone w rozmowie; P = propozycja projektowa do przeglądu. Nie rozpoczynać implementacji przed zatwierdzeniem specyfikacji i architektury.

## Zakres i role
- U: każda rodzina ma odizolowane dane; aplikacja na urządzeniach rodziców i dzieci. Rodzice zarządzają, dzieci przeglądają własne dane i składają zgłoszenia.
- P: właściciel rodziny zaprasza opiekunów i dzieci, zarządza uprawnieniami oraz odwołuje dostęp; co najmniej jeden właściciel pozostaje aktywny. Kod zaproszenia jednorazowy i wygasający. Kontrola dostępu również w warstwie danych.
- U: konfiguracja domyślna rodziny z możliwością indywidualizacji parametrów. Google Drive jest kandydatem, nie decyzją techniczną.

## Task — MVP
| ID | Wymaganie | Status |
|---|---|---|
| FR-TASK-01 | Rodzic tworzy i edytuje katalog: nazwa, opis, wartość punktowa, indywidualna stawka, limit lub brak limitu, okres i zakres limitu, równoległość, opcjonalny czas wygaśnięcia, tryb zdjęć | U |
| FR-TASK-02 | Dziecko przegląda dostępne zadania, rozpoczyna i kończy wykonanie; system zapisuje czas obu zdarzeń | U |
| FR-TASK-03 | Limit rodzinny albo indywidualny; zadania wyłączne blokują równoległe rozpoczęcie | U |
| FR-TASK-04 | Rezygnacja dziecka, anulowanie przez rodzica, automatyczne zwolnienie po czasie | U |
| FR-TASK-05 | Zgłoszenie z komentarzem i zdjęciami; zdjęcie wymagane/opcjonalne/wyłączone według definicji | U |
| FR-TASK-06 | Rodzic akceptuje (może zmienić punkty), odrzuca lub zwraca do poprawy | U |
| FR-TASK-07 | Historia zgłoszeń i poprawek, jednokrotne księgowanie po ostatecznej akceptacji | P |
| FR-TASK-08 | Dziecko proponuje własną pracę i stawkę, rodzic przyjmuje, zmienia stawkę lub odrzuca | U |
| FR-TASK-09 | Archiwizacja zamiast usuwania historii; filtrowanie katalogu, historia dziecka i kolejka rodzica | P |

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
P: zadanie wyłączne zachowuje blokadę do zgłoszenia; przy poprawce rezerwacja ponownie sprawdzana. Limity obejmują zatwierdzone i aktywnie zarezerwowane wynagradzane wykonania; odrzucenie/anulowanie zwalnia miejsce. Po limicie dziecko widzi informację o braku dostępnej nagrody; opcjonalne wykonanie bez nagrody wymaga doprecyzowania. Okresy kalendarzowe w strefie rodziny, przypisane według startu; zmiana reguł nie działa wstecz. Dokładne zasady wyjątków do zatwierdzenia.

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

## Powiadomienia i raporty (P)
Skrzynka zdarzeń w aplikacji; powiadomienia o zgłoszeniu, decyzji, poprawce, wygaśnięciu i transakcjach. Powiadomienie nie jest źródłem prawdy; stan pobierany z danych. Historia audytowa, filtrowanie według dat i dziecka; ograniczony podgląd na ekranie blokady.

## Etap II (U)
Przydzielanie zadań do dzieci, terminy, monitorowanie terminowości i ewentualne konsekwencje. P: harmonogramy cykliczne, przypomnienia, dodatkowe raporty. Nie implementować w MVP bez zmiany zakresu.

## Otwarte decyzje
Implementacyjne szczegóły architektury bez opłat, parowanie i logowanie nazwą, odwoływanie sesji, powiadomienia w tle, prywatny Drive, odzyskanie administratora, automatyzacja odsetek i kopii, moment zwalniania blokad i rozliczania limitów oraz propozycje algorytmów pożyczkowych. Zatwierdzone decyzje w [10-decisions.md](10-decisions.md); propozycje P nie są zatwierdzonymi wymaganiami.
