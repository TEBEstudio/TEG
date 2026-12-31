# Wyniki lokalne

Po 2fa65ca selektywnie Gradle offline `testDebugUnitTest` i `connectedDebugAndroidTest` dla ApprovalTest, LoanLedgerTest, SavingsLedgerTest. 17/17 JVM i 26/26 Android API 36. Poniżej poprzedni pełny przebieg.

2026-12-31 18:03 +01:00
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
- Android CorrectionTest 4/4
- Android ExchangeTest 3/3
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android LoanLedgerTest 12/12
- Android NavigationTest 4/4
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android SavingsLedgerTest 10/10
- Android TransferTest 5/5
- Instalacja i start MainActivity na emulatorze: PASS
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
