# TEG

Task. Earn. Grow. – Rodzinny system zarządzania zadaniami, zarobkami i edukacją finansową dzieci.

## Lokalna beta rodzica

Na gałęzi `dev/functional-mvp` działa wariant debug na jednym urządzeniu z Androidem 10 lub nowszym. Używaj fikcyjnych danych. Role są symulowane, bez połączenia urządzeń i bez synchronizacji z chmurą. Instrukcja [pierwszej próby na telefonie](TESTY_TELEFON.md) prowadzi od instalacji do kontroli sald. [Macierz odbioru](BETA_PARENT.md) oddziela 20 scenariuszy właściciela od [wyników automatycznych](TEST_RESULTS.md).

Pełne testy lokalne wymagają Android SDK, Gradle 8.10.2 z zależnościami w pamięci podręcznej i jednego pustego emulatora, bez innych urządzeń ADB. Po udanej regresji drugie polecenie sprawdza pakiet i zapisuje APK z sumą SHA-256 w `android/physical` poza Git.

```powershell
pwsh -NoProfile -File scripts/test-local.ps1 -Offline
pwsh -NoProfile -File scripts/prepare-device.ps1
```

## Status projektu

**Aktualizacja 2026-12-31: GO-DEV zatwierdzony (DEC-034).** Implementacja funkcjonalna i syntetyczne testy dozwolone na gałęzi deweloperskiej. Wydanie produkcyjne nadal STOP. Poniższe wcześniejsze statusy są historyczne.


SRS 1.0 zatwierdzony warunkowo (DEC-033); etap przed P0. Kotlin/Compose/Android 10+, Firebase Spark warunkowo, Google Drive do plików. Bramka prototypu NOT RUN. Implementacja nie rozpoczęta.

## Założenie

Rodzina ustala wynagrodzenia za prace domowe. Aplikacja rejestruje rozliczenia zadań, oszczędności dziecka, wpłaty, wypłaty, oprocentowanie i pożyczki. Rodzice fizycznie przechowują środki; aplikacja prowadzi ich ewidencję.

## Dokumentacja

- [Wizja i cele](docs/01-vision.md)
- [Użytkownicy i role](docs/02-users.md)
- [Wymagania funkcjonalne](docs/03-requirements.md)
- [Reguły biznesowe](docs/04-business-rules.md)
- [System finansowy](docs/05-finances.md)
- [Scenariusze użytkowania](docs/06-user-flows.md)
- [Interfejs użytkownika](docs/07-ui-ux.md)
- [Architektura](docs/08-architecture.md)
- [Plan realizacji](docs/09-roadmap.md)
- [Rejestr decyzji](docs/10-decisions.md)
- [Bezpieczeństwo i prywatność](docs/11-security-privacy.md)
- [Strategia testów](docs/12-testing.md)
- [Słownik pojęć](docs/13-glossary.md)

- [Powiadomienia](docs/14-notifications.md)
- [Raporty i statystyki](docs/15-reports.md)
- [Motywacja i edukacja finansowa](docs/16-grow.md)

- [System projektowy](docs/17-design-system.md)
- [Katalog ekranów](docs/18-screen-catalog.md)
- [Nawigacja](docs/19-navigation.md)
- [Dostępność](docs/20-accessibility.md)

- [Model danych](docs/21-data-model.md)
- [Bramka wykonalności](docs/22-feasibility-gate.md)
- [Drive i kopie](docs/23-drive-backup.md)
- [Środowisko i wydania](docs/24-development-release.md)
- [Backlog Codexa](docs/25-codex-backlog.md)
- [ADR](docs/26-adr.md)
- [Instrukcje AGENTS.md](AGENTS.md)

## Organizacja pracy

Dokumenty uzupełniamy etapami. Zatwierdzone ustalenia zapisujemy w dokumentacji i rejestrze decyzji. Nie zapisujemy rzeczywistych danych dzieci, danych finansowych rodziny ani sekretów w repozytorium.

## Własność danych (U)
Jedna rodzina = jedna niezależna baza na koncie głównego rodzica. Firebase warunkowo: osobny projekt Spark na rodzinę. Brak wspólnej bazy produkcyjnej, centralnego katalogu rodzin i dostępu administracyjnego TEBEstudio. Ten sam APK; sposób inicjalizacji wymaga prototypu.

## Dokumentacja po audycie
- [Wizja](docs/01-vision.md), [reguły biznesowe](docs/04-business-rules.md), [słownik](docs/13-glossary.md)
- [Audyt](docs/27-final-audit.md), [macierz śledzenia](docs/28-traceability.md), [otwarte decyzje](docs/29-open-decisions.md)
- 14 bramek NOT RUN, 29 pakietów backlogu; brak GO i brak implementacji.

## Ankieta nr 6 — aktualny stan specyfikacji
- [90 zatwierdzonych decyzji](docs/30-survey-6.md), [reguły wykonawcze](docs/31-business-spec.md), [algorytmy finansowe](docs/32-financial-algorithms.md), [testy graniczne](docs/33-edge-tests.md).
- 260 odpowiedzi ankiet; 266 wierszy macierzy, 159 AC + 14 G = 173 planowane pozycje, 29 pakietów roboczych. Wszystkie testy NOT RUN. Liczniki wcześniejszych etapów mają charakter historyczny.
- Niezależna baza na koncie głównego rodzica, zero kosztów, brak centralnego rejestru. Żadnej implementacji ani prototypu bez polecenia. Przed GO wymagane dowody G01–14, rozstrzygnięcie blockerów i jawna zgoda właściciela projektu.

## Projekt wizualny
[35-visual-handoff.md](docs/35-visual-handoff.md): 110 widoków, 222 reprezentacje, 10 szczegółowych plansz SVG, podgląd logo w repozytorium. Pełny pakiet zatwierdzony i zapisany w docs/brand/assets/ (DEC-030). Projekt statyczny do przeglądu, nie test aplikacji.

## Status SRS 1.0
[Raport gotowości](docs/36-srs-readiness.md) jest aktualnym punktem odniesienia: SRS 1.0 zatwierdzony warunkowo, STOP. 260 odpowiedzi, 92 reguły, 358 wierszy macierzy, 110 widoków/222 reprezentacje, 29 pakietów TODO, 199 planowanych pozycji NOT RUN. PR #1 i #2 scalone; OD-R zatwierdzone w DEC-029. P0 wymaga odrębnego polecenia; wydanie dokumentacji nie jest GO.

## DEC-029 — reguły wykonawcze
[37-execution-rules.md](docs/37-execution-rules.md) i [38-execution-tests.md](docs/38-execution-tests.md): 92 reguły U, 10/10 grup zaakceptowanych. 260 odpowiedzi, 358 wierszy, 185 AC + 14 G = 199 NOT RUN, 29 pakietów TODO. Aktualny raport 36. Nadal RC/STOP.

## Kontrola wizualna
[39-visual-review.md](docs/39-visual-review.md): rozdzielone role COM-14, manifest zasobów, 222 reprezentacje 110 ID. Pełne PNG dostarczone; 222 rendery PASS i akceptacja właściciela. RC/STOP.

## DEC-030 — ostateczne logo
[Zasoby marki](docs/brand/assets/) — znak bez liścia zatwierdzony przez właściciela. [Manifest SHA-256](docs/brand/SHA256SUMS.txt). 10 aktualnych SVG zsynchronizowano z nowym podglądem. RC-03 i RC-04 zamknięte dokumentacyjnie. Status RC/STOP.

## Wielojęzyczność (DEC-031)
TEG od początku musi być łatwo tłumaczony przez oddzielne słowniki językowe, bez zmian logiki i układu ekranów. Angielski domyślny i polski w MVP. Szczegóły [FR-UI-34](docs/07-ui-ux.md), test AC-UI-22. Bez płatnych usług tłumaczeniowych.

## Aktualny stan PR (RC-06)
PR #1 i #2 scalone za zgodą, gałęzie źródłowe zachowane. Raport 36: 358 pozycji wymagań/reguł + 10 GAP, 185 AC + 14 G NOT RUN. Brak kodu aplikacji, P0 i GO. DEC-032: angielski bazowy/fallback, polski dodatkowy w MVP.

## Odbiór SRS i plan P0
RC-06 zakończony: PR #1/#2 scalone za zgodą; main aa1343f zweryfikowany. Kryteria 10 GAP w 28, kolejność P0 w 22/25. Wszystkie AC/G NOT RUN; formalna akceptacja SRS zapisana w DEC-033; odrębne polecenie P0 nadal wymagane. SRS 1.0/STOP.

## Formalna akceptacja SRS 1.0
DEC-033 (U): 2026-12-29 właściciel projektu formalnie przyjął SRS 1.0 jako specyfikację warunkową i zatwierdził scalenie PR #3. Akceptacja dotyczy dokumentacji, nie wykonalności technicznej, wydania APK ani GO. Zachowano 10 GAP z kryteriami odbioru, 185 AC + 14 G = 199 NOT RUN, 29 pakietów TODO, otwarte kontrakty/ADR i przegląd prywatności. DEC-027, NFR-COST-01 i DEC-032 pozostają obowiązkowe. Prototyp i implementacja STOP do odrębnej jawnej dyspozycji; nie tworzyć infrastruktury ani billing. Żadna propozycja P nie staje się automatycznie U.
