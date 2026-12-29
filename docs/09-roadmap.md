# Plan realizacji
Status: wstępna kolejność P, zakres U według ankiet. Brak implementacji.
## MVP
FAMILY (Android, APK, role, parowanie, urządzenia), TASK (katalog, wykonanie, akceptacja), BANK/EARN/EXCHANGE (księga, wymiana, rachunki, odsetki, pożyczki, cele), NOTIFICATIONS (skrzynka, warunkowo Android), REPORTS (raporty, CSV/PDF), GROW (osiągnięcia, premie, poziomy, edukacja kontekstowa, kalkulatory, informacja zwrotna), bezpieczeństwo i kopie.
## Kolejność P
0. Przejrzeć specyfikację UI (07, 17–20), uzgodnić szczegóły P, finalny znak/logo, otwarte reguły i ADR.
1. Prototyp osobnych baz rodzin na kontach rodziców, darmowej infrastruktury, parowania, Drive, sesji i autoryzacji; brak płatnego billing.
2. Fundament aplikacji i testy FAMILY, synchronizacja, ustawienia, tokeny Material 3, komponenty, nawigacja, stany i dostępność.
3. TASK i wspólna księga, skrzynka zdarzeń.
4. BANK, EXCHANGE, odsetki, pożyczki, cele, podwójna zgoda.
5. REPORTS, GROW i lokalne eksporty; Android powiadomienia tylko zgodnie z wynikiem prototypu.
6. Testy integracyjne, E2E, prywatność, odtworzenie, TalkBack, duży tekst, oba motywy, tablet i odbiór.
## Etap II (U)
Przydzielanie zadań, terminy, monitorowanie terminowości, wyzwania, budżet, lekcje i quizy offline. Brak kar punktowych niezwiązanych z wykonaniem zadania. Szczegółowa specyfikacja później.
## Bramki
Nie rozpoczynać implementacji domeny bez uzgodnienia specyfikacji i dowodu wykonalności bez opłat. Wymagania U, propozycje P, identyfikatory testów i decyzje śledzić w repozytorium. Kryteria odbioru: wykonane testy, dowody izolacji i poprawnej księgi, brak płatnych zależności, brak niezatwierdzonych zmian zakresu. Szczegółowy backlog: [25-codex-backlog.md](25-codex-backlog.md). Prototyp: [22-feasibility-gate.md](22-feasibility-gate.md), 14 bramek NOT RUN; wykonanie dopiero na osobne zlecenie. Właściwa implementacja po GO. Praca na gałęziach i PR zgodnie z AGENTS.md.

## Stan po ankiecie 6
260 odpowiedzi, nowe dokumenty 30–33, rozszerzony backlog 25 i macierz 28. Najbliższe prace dokumentacyjne: przegląd OD-R, finalne logo i brakujące widoki przed UI. P0 wyłącznie po odrębnym poleceniu, 14 G z dowodami, następnie kontrakty/ADR i akceptacja przed zależnymi M. Brak GO i brak prototypu. Nie utożsamiać scalenia dokumentacji z GO.

## Stan RC
36-srs-readiness.md: najbliższy etap odbiór dokumentacyjny i wizualny, pełne zasoby, rozstrzygnięcia OD-R wymagane przed zależnymi pracami oraz przegląd PR. Następnie osobna decyzja o wydaniu SRS i uruchomieniu P0. Nie utożsamiać zatwierdzenia dokumentów z GO.

## Aktualizacja DEC-029
OD-R01–10 zaakceptowane. Następne: pełne zasoby graficzne i odbiór wizualny, przegląd PR i decyzja o wydaniu SRS RC; potem osobne polecenie P0. G01–14 NOT RUN, nie rozpoczynać implementacji.
