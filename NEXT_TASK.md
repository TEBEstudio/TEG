# Kontynuacja GO-DEV

Obowiązuje DEC-035. Priorytetem jest lokalna beta rodzica na jednym urządzeniu. Gałąź `dev/functional-mvp`, bez scalania z main. Aktualny checkpoint wskazuje `git rev-parse HEAD`. Sprawdź zdalną gałąź przed wznowieniem.

## Stan

- M3-05 — po 27f1c63 dodano obliczanie salda długu na podstawie chronologicznych spłat. Dalej zapis wniosków i księgowanie.

- Kreator rodziny i oddzielna baza demo od 9f6f063. SQLite z datami i kapitalizacją od b1e2e1e, panel odsetek od 5a59a48. Starsze operacje bez dat tworzą saldo otwarcia.
- W widoku rodzica wybierz dziecko, Finanse, Stopy i kapitalizacja. Ustaw stopę rodzinną lub indywidualną. Zero wyłącza odsetki, przywrócenie dziedziczenia ponownie stosuje stopę rodzinną. Zmiany od jutra w potwierdzonej strefie.
- Wcześniejsze pakiety obejmują profile, zadania, zgody, wymianę, gotówkę i cele. Szczegóły w [stanie wdrożenia](IMPLEMENTATION_STATUS.md) i [wynikach](TEST_RESULTS.md).

## Kontrola

```powershell
git status -sb
git log -1 --oneline
pwsh -NoProfile -File scripts/test-local.ps1 -Offline
```

Wymagane są lokalne zależności i jeden pusty emulator do instrumentacji. Używać fikcyjnych danych. Czasy w testach finansowych pochodzą z wstrzykniętego zegara. Zegar systemowy wersji debug nie jest źródłem zaufanym.

## Dalsze prace

SQLite v9 zawiera harmonogram stref. W menu właściciela zmiana lub anulowanie planu jest dostępne przed wejściem na konto dziecka.

Kontynuować rozliczenia i pożyczki zgodnie z FR-LOAN-01–03 i R09, następnie pozostałe funkcje [listy odbiorowej](BETA_PARENT.md). Uzupełniać ją w każdym pakiecie. Nie rozpoczynać integracji wielourządzeniowej przed jawnym odbiorem bety przez właściciela. Zdalna autoryzacja, zaufany czas, G01–14, pełny odbiór AC i GO-RELEASE pozostają otwarte.
