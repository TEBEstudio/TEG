# Scenariusze użytkowania
Status: FAMILY opracowany; TASK/BANK szczegółowo w dokumentach domenowych.

| ID | Ścieżka podstawowa | Ścieżka wyjątkowa | Specyfikacja |
|---|---|---|---|
| FLOW-01 | APK → rodzic → logowanie → utwórz rodzinę → PIN/biometria → panel | brak sieci: ponowienie bez duplikacji | UC-FAMILY-001 |
| FLOW-02 | panel → dodaj dziecko → nazwa → kod/QR → urządzenie dziecka → panel | kod błędny, wygasły, wykorzystany: odmowa | UC-FAMILY-002 |
| FLOW-03 | zaproszenie dorosłego → jego logowanie → dołącz → delegowane funkcje | brak delegacji: odmowa | UC-FAMILY-002/004 |
| FLOW-04 | uruchomienie → odblokuj → lista urządzeń → dodaj/odłącz | utracony telefon: nowy kod, odwołanie starej sesji | UC-FAMILY-003 |
| FLOW-05 | ustawienia → uprawnienia i widoczność → zapisz → synchronizacja | próba niedozwolonego odczytu: odmowa | UC-FAMILY-004 |
| FLOW-06 | wniosek finansowy → pierwsza zgoda → druga zgoda → księgowanie | ta sama osoba, cofnięte prawa, zmieniona treść: brak księgowania | UC-FAMILY-005 |
| FLOW-07 | autoryzacja właściciela → wskazanie następcy → akceptacja → transfer | odmowa lub konflikt: dotychczasowy właściciel pozostaje | UC-FAMILY-006 |
| FLOW-08 | odzyskanie Google lub wcześniej delegowany zastępca → weryfikacja | brak dowodu: nie nadawać roli | UC-FAMILY-006 |
| FLOW-09 | dezaktywacja → podgląd zobowiązań → potwierdzenie → odwołanie dostępu | nierozliczone operacje: jawne rozwiązanie; trwałe usunięcie osobno | UC-FAMILY-007 |
| FLOW-10 | offline → szkic → połączenie → walidacja → zgłoszenie | konflikt lub odwołana sesja: odmowa i komunikat | UC-FAMILY-008 |
| FLOW-11 | start rodzica/ręcznie → kopia Drive → status | brak uprawnień, miejsca, sieci: brak fałszywego sukcesu | UC-FAMILY-008 |
| FLOW-12 | zdjęcie → prywatny Drive → identyfikator w zgłoszeniu → odczyt przez rodzica | brak dostępu lub usunięcie: oznaczenie niedostępności | UC-FAMILY-008 |

Szczegóły FAMILY: [02-users.md](02-users.md). Zadania, poprawki, rezerwacje: [03-requirements.md](03-requirements.md). Wpłaty, wypłaty, wymiana, oszczędzanie i pożyczki: [05-finances.md](05-finances.md). Nawigacja i katalog ekranów w 18-screen-catalog.md i 19-navigation.md; makiety tekstowe koncepcyjne.

## Scenariusze ankiety nr 3
| ID | Ścieżka podstawowa | Wyjątek | Specyfikacja |
|---|---|---|---|
| FLOW-13 | Zdarzenie → skrzynka → szczegół → przeczytane | brak dostępu: komunikat | UC-NOT-001/003 |
| FLOW-14 | Preferencje → kategorie i cisza → przypomnienia | brak systemowych alertów: skrzynka działa | UC-NOT-002/004 |
| FLOW-15 | Raport → zakres i metryki → tabela/wykres → eksport | niepełny cache oznaczony | UC-REP-001/002/003 |
| FLOW-16 | Synchronizacja po miesiącu → podsumowanie | niekompletne dane oznaczone | UC-REP-004 |
| FLOW-17 | Osiągnięcie → odznaka → opcjonalna zgoda na punkty | odmowa bez księgowania | UC-GROW-002 |
| FLOW-18 | Rodzic → premia → uzasadnienie → potwierdzenie | błędne dane: odmowa | UC-GROW-003 |
| FLOW-19 | Dziecko → postęp XP / wyjaśnienie | funkcja wyłączona: ukryta | UC-GROW-004/005 |
| FLOW-20 | Kalkulator oszczędności/pożyczki → symulacja → opcjonalny wniosek | brak sieci: tylko symulacja | UC-GROW-006/007 |
| FLOW-21 | Saldo → zaksięgowane i szacowane odsetki | nieaktualne dane oznaczone | UC-GROW-008 |
| FLOW-22 | Rodzic → pochwała/uwaga → dziecko | brak delegacji: odmowa | UC-GROW-009 |

## Powiązanie z UI/UX
FLOW-01–04: COM-01–06, COM-13, P-17/P-20. FLOW-05–09: P-16/P-18/P-19/P-08/P-09/P-21/P-22. FLOW-10–12: C-05/P-23. FLOW-13–16: COM-07/08/11/12. FLOW-17–22: C-20–25, P-24–26. Szczegółowe trasy i stany w 07, 18, 19. Zadania C-02–07/P-02–06; bank C-08–19/P-07–14/P-27.
