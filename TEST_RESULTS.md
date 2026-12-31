# Wyniki lokalne

Po c80cb44 Gradle offline `testDebugUnitTest -Pandroid.testInstrumentationRunnerArguments.class=pl.tebestudio.teg.LoanLedgerTest connectedDebugAndroidTest`. JVM 17/17, Android API 36 LoanLedgerTest 12/12, w tym 3 korekty.

Po 0c146c9 testy selektywne Gradle offline `testDebugUnitTest -Pandroid.testInstrumentationRunnerArguments.class=pl.tebestudio.teg.CorrectionTest connectedDebugAndroidTest`. JVM 17/17, Android API 36 CorrectionTest 4/4. Poniżej poprzednia pełna regresja.

2026-12-31 17:50 +01:00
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
- Android NavigationTest 3/3
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android SavingsLedgerTest 10/10
- Android TransferTest 5/5
- Instalacja i start MainActivity na emulatorze: PASS
- Debug APK 0.1-dev SHA-256 `C622ECC787E1642AEC08F0D51E477A77DCC3AAA88D0091742CA446D8A31BA9FA`
- Razem 17/17 JVM i 44/44 Android. Lint 0 błędów, 8 ostrzeżeń.
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
