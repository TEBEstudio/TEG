# Kontynuacja GO-DEV

Kapitalizacja ACT/ACT — silnik zintegrowany z księgą. Następny panel stóp i historia.

Kreator rodziny — ustawienia właściciela i osobna baza lokalna działają. Dalej daty i kapitalizacja.

Gałąź `dev/functional-mvp`. Bieżący checkpoint wskazuje `git rev-parse HEAD`. Nie scalać z main.

Po 0442fcc sprawdzono PeriodMath, poprawiono zgodność z minSdk 29 i założono [listę odbiorową rodzica](BETA_PARENT.md). Następny krok to daty księgi i historia stóp dla FR-BANK-04, a następnie atomowa kapitalizacja zaległych miesięcy i panel rodzica. Przy migracji zachować wcześniejsze wpisy, nie przypisywać im wymyślonych dat. Przed kolejnymi zmianami sprawdzić zdalny HEAD.

| Commit | Zakres |
|---|---|
| 710b9fc | Profile, izolacja i dezaktywacja |
| 19b9da2 | Kursy, pakiety, migawka i migracja |
| 0454ab9 | Wpłata, rezerwacja wypłaty i wydanie |
| 8103c8f | Cele informacyjne i wydzielone, zakup i zwolnienie |
| 71ee6b0 | Progi zgód i cofanie uprawnień przed wydaniem |

## Sprawdzenie lokalne

Wariant debug, jedna rodzina syntetyczna, PLN, SQLite v6. Wybierz rodzica, dziecko i Finanse, aby ustawić kurs rodzinny lub wyjątek. W profilu dziecka zdobądź punkty za zatwierdzone zadanie i złóż wniosek. Zmień kurs przed akceptacją i porównaj podgląd ze złożonym wnioskiem. Wnioski o zwolnienie środków i zakup z celu są rozpatrywane w Finansach. Włączenie drugiego rodzica udostępnia jego testowy profil na ekranie startowym.

```powershell
git status -sb
git log -1 --oneline
pwsh -NoProfile -File scripts/test-local.ps1 -Offline
```

Skrypt wymaga lokalnej pamięci zależności Gradle dla trybu offline. Do instrumentacji użyj jednego uruchomionego, pustego emulatora przeznaczonego do testów. Wyniki grup w TEST_RESULTS.md. Wykonanie na tymczasowym API 36 po braku miejsca na pierwszym AVD.

## Dalsze prace

Pozostają rozliczenia okresowe i odsetki (etap 24), w tym zaufany czas rodziny, oraz opcjonalny próg dzienny. Oddzielnie wymagane są integracja sesji, zdalna autoryzacja i weryfikacja operacji poza klientem. GO-DEV nie obejmuje danych rzeczywistych, wydania ani tworzenia zasobów. G01–14, pełny odbiór AC i GO-RELEASE pozostają otwarte.


## DEC-035 — Beta właściciela rodziny najpierw (U), 2026-12-31
Dyspozycja właściciela: dopracować do gotowości testowej wszystkie funkcje rodzica-założyciela na jednym urządzeniu, a dopiero po jego odbiorze rozpocząć połączenia innych urządzeń. Jest to zmiana kolejności realizacji, nie usunięcie funkcji dziecka, drugiego rodzica ani wymogu niezależnej infrastruktury rodziny. DEC-034 GO-DEV pozostaje w mocy; GO-RELEASE nieudzielony.
- Bieżący cel: instalowalny debug APK „Beta rodzica”, z kompletnym interfejsem i rzeczywiście działającymi lokalnie funkcjami właściciela według zatwierdzonych wymagań MVP, nie makietami i atrapami. Start od pustej lokalnej bazy z kreatorem założenia rodziny i ustawień, nie tylko od gotowej rodziny demonstracyjnej. Dane syntetyczne. Opcjonalny scenariusz demonstracyjny odseparowany od nowej rodziny.
- Wykorzystać obecny adapter SQLite i wydzielać kontrakty repozytoriów tak, by nie przepisywać UI/domeny przy późniejszej integracji Firebase. Testowe akcje dziecka i drugiego rodzica na tym samym urządzeniu mogą tworzyć realistyczne wnioski do oceny; wyraźnie oznaczyć symulację, nie uznawać jej za uwierzytelnienie lub drugi podpis produkcyjny. Nie wymuszać połączeń z drugim telefonem.
- Zakres odbioru rodzica: kreator rodziny, ustawienia właściciela, zarządzanie profilami i uprawnieniami, katalog i limity zadań, wszystkie decyzje oraz historia wykonań, indywidualne stawki, konta punktowe i pieniężne, kursy i wnioski, wpłaty, wypłaty, transfery i korekty, odsetki, pożyczki, cele, XP i odznaki, zdjęcia/komentarze, lokalny backup/restore, statystyki, raporty i eksport, ustawienia i lokalne powiadomienia. Stosować wymagania MVP i zatwierdzone reguły; elementy zależne wyłącznie od chmury (np. Drive, prawdziwa weryfikacja tożsamości, synchronizacja, parowanie i powiadomienia między urządzeniami) oznaczyć osobno jako odroczoną integrację, nie udawać PASS. Nie wdrażać funkcji etapu II bez decyzji.
- Dopracować pełną nawigację rodzica Start/Zadania/Bank/Rodzina/Więcej, ekrany zgodne z makietami, EN/PL, motywy, walidacje, stany puste/błędu, dostępność, trwałość po restarcie i migracje. Nie zostawiać martwych przycisków; zależne od integracji funkcje oznaczyć jawnie jako niedostępne w tej becie.
- Warunek przekazania Beta rodzica: APK z numerem wersji, instrukcja instalacji i krótki scenariusz odbioru, macierz funkcji właściciela z PASS/FAIL/NOT RUN i oddzielną listą odroczonych integracji. Testy JVM, lint, kompilacja, instrumentacja SQLite i realne przejścia po UI na emulatorze; regresja rozliczeń, restart i kopia/odtworzenie. Brak krytycznych błędów w lokalnych scenariuszach. Właściciel odbiera Beta rodzica osobno; dopiero jego jawna akceptacja uruchamia prace nad połączeniami innych urządzeń. Odbiór lokalny nie jest GO-RELEASE.
- Kontynuować autonomicznie małymi pakietami, commit/push często, bez force; przy nieznanym budżecie tokenów używać krótkich checkpointów, przed długim zadaniem zachować stan. Aktualizować NEXT_TASK.md, IMPLEMENTATION_STATUS.md, TEST_RESULTS.md. Nie angażować właściciela w rutynowe polecenia. Nie rozpoczynać nowych zasobów chmurowych, nie używać rzeczywistych danych rodzin, nie scalać main.

### Kolejny pakiet
Rozliczenia okresowe i odsetki, pożyczki, następnie pozostałe brakujące funkcje rodzica z zakresu powyżej. Równolegle zastąp wymóg gotowej rodziny syntetycznej kreatorem nowej lokalnej rodziny. Uzupełniaj listę odbiorową właściciela w każdym pakiecie. Zachowaj dotychczasowe dowody. Integracja wielourządzeniowa odroczona do akceptacji Beta rodzica.


Checkpoint: dodano PeriodMath i wektory JVM. Następne: chronologiczne daty księgi i stopy, atomowe zamykanie miesięcy oraz panel odsetek; potem pożyczki. Sam silnik obliczeń nie jest jeszcze funkcją UI.
