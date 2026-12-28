# REPORTS — specyfikacja SRS
Status: U = zatwierdzone 2026-12-28; P = propozycje wykonawcze. MVP.

## Wymagania U
| ID | Wymaganie |
|---|---|
| FR-REP-01 | Statystyki dziecka: zarobki, zadania, czas pracy, oszczędności, odsetki, wydatki, zadłużenie. |
| FR-REP-02 | Dzień, tydzień, miesiąc, rok i dowolny zakres. |
| FR-REP-03 | Raporty indywidualne oraz zbiorcze rodzinne dla rodzica. |
| FR-REP-04 | Porównanie rodzeństwa konfigurowalne, domyślnie tylko rodzice. Bez rankingów. |
| FR-REP-05 | Średni czas według rodzaju zadania i historia zmian. |
| FR-REP-06 | Liczby akceptacji, odrzuceń i zwrotów do poprawy. |
| FR-REP-07 | Tabele, wykresy i podsumowania. |
| FR-REP-08 | Eksport CSV i PDF generowane lokalnie. |
| FR-REP-09 | Miesięczne podsumowania przy synchronizacji po zakończeniu miesiąca i na żądanie. |

## Reguły metryk (P)
Przedziały dat w strefie rodziny, od początku dnia włącznie do początku dnia po końcu wyłącznie. Tydzień pon.–niedz. (P). Wszystkie kwoty z księgi, nie z sumy powiadomień. Punkty i walutę pokazywać oddzielnie. Wypłata = wydanie środków przez bank, nie dowód zakupu; przelew i wymiana nie są wydatkiem konsumpcyjnym. Nie liczyć pożyczki jako zarobku. 
| Metryka | Definicja |
|---|---|
| Punkty zarobione | Uznania TASK_REWARD, ACHIEVEMENT_REWARD, BONUS osobno; korekty osobno i netto |
| Zadania | Liczba unikalnych wykonań według końcowej decyzji w okresie, stan oczekujących osobno |
| Poprawki | Liczba zdarzeń zwrotu w okresie, także ponowne zwroty; odrębna liczba wykonań zwróconych |
| Czas pracy | Suma zapisanych odcinków start–koniec, włącznie z poprawkami, bez oczekiwania na rodzica; domyślnie zaakceptowane wykonania |
| Średni czas | Suma czasu zaakceptowanych wykonań typu / liczba tych wykonań; brak danych = brak średniej, nie 0 |
| Oszczędności | Saldo otwarcia i zamknięcia, wydzielone i dostępne środki na dzień końcowy, o ile historia pozwala |
| Odsetki | Zaksięgowane odsetki według okresu efektywnego; szacunki oddzielnie |
| Wypłaty/odpływy | Wypłaty gotówki, przelewy wychodzące, spłaty i korekty oddzielnie |
| Zadłużenie | Kapitał niespłacony, należne odsetki i zaległości na dzień końcowy, z rozróżnieniem szacunków |
Czas nie jest automatyczną oceną jakości, brak punktowych kar. Jeżeli dane czasu są niekompletne, pokazać liczebność próby i wyłączenia. Czas równoległych zadań może się nakładać; suma to czas zarejestrowanych wykonań, nie gwarantowany czas zegarowy pracy. Korekty ujawniać jawnie; zachować wersję metryk i datę wygenerowania. Miesięczne wyciągi BANK zachowują równanie sald. Zbiorcze raporty rodzinne eliminują transfery wewnętrzne z sum przepływów zewnętrznych. Porównanie to równorzędne zestawienia metryk, bez miejsc, podium ani sortowania na najlepsze/najgorsze dziecko. 

## UC-REP-001 — raport dziecka
Warunki: członkostwo i uprawnienia. Dziecko wybiera zakres, kategorię i widok. System pobiera dozwolone dane, liczy metryki lokalnie, pokazuje tabelę, wykres i podsumowanie, datę aktualności. P: oś czasu sald, słupki zarobków i zadań, struktura przepływów; dostępny opis tekstowy i tabele. Brak danych: czytelny stan pusty. Offline tylko z cache, oznaczenie niepełnych danych, brak pozornie pełnego wyciągu.
## UC-REP-002 — raport rodzica
Rodzic wybiera dziecko albo agregat dozwolonych dzieci. Widoczność sprawdzana przy pobraniu, nie wyłącznie w UI. Porównania rodzeństwa bez rankingu; dzieci tylko po jawnej delegacji widoczności FAMILY i wyłącznie dozwolone projekcje. Raport rodzinny z ograniczonym zakresem oznaczyć jako częściowy.
## UC-REP-003 — eksport
Użytkownik wybiera format CSV/PDF i zakres; podgląd, potwierdzenie i lokalne wygenerowanie. CSV UTF-8, jawne jednostki i daty ISO, ochrona przed formułami arkusza; PDF z nagłówkiem, zakresem, walutą, datą i aktualnością danych. P: Android systemowy wybór miejsca zapisu, bez publicznych linków; ostrzeżenie o prywatności. Nie wysyłać raportów do zewnętrznego generatora. Nie eksportować niedozwolonych danych.
## UC-REP-004 — miesięczne podsumowanie
Po pierwszej synchronizacji po końcu miesiąca wygenerować podsumowanie lokalnie po rozliczeniu dostępnych danych i odsetek. P: klucz (memberId, period, reportVersion, dataRevision), deduplikacja powiadomienia niezależnie od ponownego generowania. Późniejsze korekty tworzą zaktualizowany raport z oznaczeniem wersji, bez modyfikowania księgi. Na żądanie przeliczyć. Jeśli odsetki niezaksięgowane lub dane niepełne, raport oznaczyć jako niekompletny. Brak obietnicy wykonania w tle przy wyłączonej aplikacji.
## Dane logiczne (P)
ReportQuery(familyId,scope,from,to,timezone,metricVersion); ReportSummary(period,scope,dataRevision,computedAt,completeness,metrics); ReportExport(format,query,generatedAt); MonthlySummaryState(memberId,period,notifiedAt,revision). Raporty pochodne, preferowana lokalna pamięć podręczna, brak osobnej chmurowej kopii pełnych danych bez uzasadnienia. 
## Testy
AC-REP3-01–09 w 12-testing.md; powiązane z AC-REP-01 w 05-finances.md.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-66–70: punkty według daty efektywnej zaakceptowanej operacji, średni czas wyłącznie zaakceptowanych wykonań bez oczekiwania, osobno zdarzenia zwrotów i unikalne wykonania, eliminacja wewnętrznych przelewów z przepływów zewnętrznych, nowa wersja raportu z informacją o korektach. Patrz 31.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.
