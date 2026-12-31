# Wyniki lokalne

Po dc4af0c Gradle offline `testDebugUnitTest` 17/17 oraz `connectedDebugAndroidTest` WorkTest i SavingsLedgerTest 18/18 API 36. Poniżej poprzedni pełny przebieg.

2026-12-31 22:19 +01:00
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
- Android BadgeTest 3/3
- Android CashTest 4/4
- Android CorrectionTest 4/4
- Android ExchangeTest 3/3
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android LoanLedgerTest 12/12
- Android NavigationTest 6/6
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 5/5
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.3.0-dev SHA-256 71919D02592C4E8ADB43D03A4CA629F58191E27F9CD9E7247C5CC637A387B4F9
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
