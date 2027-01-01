# Wyniki lokalne

- InboxTest 4/4 i BackupTest 3/3 PASS na API 36. Odmowa i równoległa dostawa, wyciszenie, retencja, rozpatrzone wnioski, archiwum v22.

- ReportTest 4/4 i próba ekranu raportu rodzica 1/1 PASS. Android PdfRenderer otworzył dokument wielostronicowy, sprawdzono ochronę komórek CSV.

- ReportTest 3/3 PASS na API 36, connectedDebugAndroidTest z filtrem klasy. Niżej poprzednia regresja.

2026-12-31 23:43 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Argumenty formatów EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- JVM FamilySnapshotTest 2/2
- JVM LoansTest 4/4
- JVM PeriodMathTest 5/5
- JVM RateTest 3/3
- JVM SavingsTest 3/3
- Testy Android API 36: PASS
- Android ApprovalTest 2/2
- Android BackupTest 3/3
- Android BadgeTest 3/3
- Android CashTest 4/4
- Android CorrectionTest 4/4
- Android ExchangeTest 3/3
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android LoanLedgerTest 12/12
- Android NavigationTest 8/8
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 9/9
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.4.0-dev SHA-256 F5197490DDBCDCE27D0403FD24ACACA425E5CC02CE428A762F245E599EE67849
- Łącznie 94/94 PASS, w tym 17 JVM, 77 na emulatorze API 36 i w ramach tych 77 osiem scenariuszy UI. Lint 0 błędów i 7 ostrzeżeń.
- `pwsh -NoProfile -File scripts/prepare-device.ps1` po pełnej regresji PASS. Zweryfikowano podpis APK v2, zipalign, wersję, minSdk 29 i brak uprawnienia INTERNET.
- Telefon fizyczny, API 29 i wybór pliku w systemowym oknie Androida NOT RUN. Zdjęcie w scenariuszu UI wprowadzono przez adapter testowy.
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## Migracja 0.3.1-dev → 0.4.0-dev na API 36

Na APK z ebc972e użyto danych syntetycznych z NavigationTest dla zadania i korekty. Po `adb install -r android/physical/TEG-0.4.0-dev-5-F5197490.apk` wykonano dwa zimne starty. SQLite v20 → v22, PRAGMA integrity_check przed i po zwróciło ok. Porównano wszystkie wiersze pierwotnych kolumn 25 tabel po pierwszym starcie. Bez różnic. Pozostało sześć profili, 40 PLN po korekcie i 17 punktów za zadanie. Stare wykonanie ma tryb OFF i limit 3.

Wyniki poprzedniej migracji v15 → v20 pozostają w TEST_RESULTS.md z ebc972e.
