# Nawigacja TEG
U: pięć dolnych zakładek, dzwonek w nagłówku, wspólna kolejka rodzica, ukrywanie wyłączonych funkcji. P: mapowanie tras.
## Wejście
COM-01 → COM-02 → COM-03 → COM-05 → COM-06 → P-01 dla dorosłego.
COM-01 → COM-04 → COM-05 (jeśli włączone) → COM-06 → C-01 dla dziecka.
Istniejąca sesja: walidacja i blokada lokalna wg roli, potem ostatnia dozwolona zakładka (P); cofnięta sesja → bezpieczne ponowne logowanie/parowanie. Przewodnik nie zastępuje obowiązkowych zabezpieczeń.
## Zakładki
| Rola | Start | Zadania | Bank | Rozwój/Rodzina | Więcej |
|---|---|---|---|---|---|
| Dziecko | C-01 | C-02 | C-08 | C-20 | COM-14 |
| Dorosły | P-01 | P-02 | P-07 | P-15 | COM-14 |
## Trasy (P)
| Wejście | Dozwolone widoki podrzędne |
|---|---|
| C-01 | C-03/C-04/C-08/C-15/C-20, COM-07 |
| C-02 | C-03 → C-04 → C-05; C-06, C-07 |
| C-06 | C-03/C-05 dla poprawki, szczegóły wykonania z historią |
| C-08 | C-09 → COM-15; C-10–C-15; C-17; C-24 |
| C-14 | szczegół wniosku w typie C-10/11/12/13/18/19, tryb odczytu |
| C-15 | C-16 |
| C-17 | C-18/C-19 |
| C-20 | C-21–C-25, COM-11 |
| P-01 | P-02/P-07/P-16, COM-11 |
| P-02 | P-03/P-06/P-08/P-25; P-04 → P-05 |
| P-07 | P-08 → P-09 jeśli wypłata; P-10–P-14, P-27, COM-15 |
| P-15 | P-16–P-23 |
| P-16 | zakładki Zadania → P-03/04; Finanse → P-07/11/14/27; Rozwój → P-24/25/26; Uprawnienia → P-19; Urządzenia → P-20, wszystkie w kontekście dziecka |
| COM-14 | COM-08–13, COM-16; COM-11 → COM-12; P-23 jeśli uprawniony |
| dowolny nagłówek | COM-07 → dozwolony szczegół źródła |
Trasy z identyfikatorem obiektu nie dają dostępu same w sobie. Weryfikować sesję, familyId, zakres dziecka, flagi i stan operacji przy wejściu oraz przed akcją. Powiadomienia nie omijają blokady; nieprawidłowy link → bezpieczny komunikat i powrót do skrzynki. Wyłączony Rozwój może pozostawić zakładkę z dozwoloną edukacją/historią, bez ukrytych dostępów; jeśli brak jakiejkolwiek treści, P: neutralna informacja bez akcji zamiast zmiany układu pięciu zakładek. Dostęp do istniejących pożyczek, historii i spłat niezależnie od flagi nowych pożyczek.
## Zachowanie (P)
Oddzielny stos dla zakładki, powrót Android cofa szczegół, ponowny wybór aktywnej zakładki wraca do jej korzenia po ochronie szkicu. Na tabletach lista–szczegół z zachowaniem kontekstu. Zmiana roli tylko przez autoryzację, nigdy przez przełącznik makiety. Filtry i przewijanie zachowane w sesji; usunąć niedozwolone dane po cofnięciu uprawnień. Gdy stan zapisu nieznany, ekran sprawdza istniejący operationId. Brak zbiorczych akceptacji.

## Odbiór COM-14 (obie role)
Jeden logiczny ID i dwa konteksty autoryzacji: dziecko ma Start/Zadania/Bank/Rozwój/Więcej, dorosły Start/Zadania/Bank/Rodzina/Więcej. Nie stosować łącznej etykiety z planszy referencyjnej. P-23 dostępne wyłącznie w dozwolonym zakresie dorosłego. Powrót zachowuje właściwą rolę i dozwoloną trasę. Weryfikacja AC-UI-02 i AC-BR6-42 pozostaje NOT RUN.

## Aktualizacja plansz
COM-14: osobne makiety dziecka w com-light/dark oraz rodzica w com-14-parent-light/dark (mockups/hifi/). Łączna etykieta usunięta z aktualnych plansz. Starsze plansze są historyczne.
