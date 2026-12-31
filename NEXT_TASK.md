# Kontynuacja GO-DEV

Gałąź `dev/functional-mvp`, pakiet od `c23aa7b`. Bieżący checkpoint wskazuje `git rev-parse HEAD`. Nie scalać z main.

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
