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

Szczegóły FAMILY: [02-users.md](02-users.md). Zadania, poprawki, rezerwacje: [03-requirements.md](03-requirements.md). Wpłaty, wypłaty, wymiana, oszczędzanie i pożyczki: [05-finances.md](05-finances.md). Nawigacja i makiety pozostają do opracowania.
