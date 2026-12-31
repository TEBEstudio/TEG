# Kontynuacja GO-DEV
Bieżący pakiet: weryfikacja lokalnego przepływu od zadania do wymiany. Poprzedni zapis baf0f25. Bieżący identyfikator: git rev-parse HEAD.
Ukończono połączenie ekranów debug z lokalnym dziennikiem SQLite. Pliki: android/app/src/debug/java/pl/tebestudio/teg/{DemoStore,FamilyEntry,FamilySnapshot}.kt i zasoby values/values-pl.
Następne trzy zadania: obsługa poprawki zadania, rozbudowa wniosków wymiany o liczbę pakietów, edycja katalogu przez rodzica.
G01–14, zdalne uwierzytelnianie i pełny odbiór AC pozostają otwarte. Zakres i wyniki ostatniego uruchomienia w TEST_RESULTS.md.
```powershell
git status -sb
git log -1 --oneline
pwsh -NoProfile -File scripts/test-local.ps1
```
Pakiet po 5a56ac6: poprawka, odrzucenie i edycja obu pozycji katalogu działają lokalnie. Następne: kurs, operacje gotówkowe, profile.
