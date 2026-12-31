# Wyniki lokalne

Po 7a60e1e dodatkowo Gradle offline `testDebugUnitTest -Pandroid.testInstrumentationRunnerArguments.class=pl.tebestudio.teg.TransferTest connectedDebugAndroidTest` dał 17/17 JVM i 5/5 TransferTest na API 36. Poniższa pełna regresja dotyczy wersji z pożyczkami przed dodaniem przelewów.

2026-12-31 17:43 +01:00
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
- Android CashTest 4/4
- Android ExchangeTest 3/3
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android LoanLedgerTest 9/9
- Android NavigationTest 2/2
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android SavingsLedgerTest 9/9
- Instalacja i start MainActivity na emulatorze: PASS
- Debug APK 0.1-dev SHA-256 `8E4DCA9CEA31A7D9EF22E5F931EDF508E10749199278B953CB7F6DC72D318F3A`
- Razem 17/17 JVM i 37/37 Android. Lint 0 błędów, 8 ostrzeżeń.
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
