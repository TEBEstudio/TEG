# Wyniki lokalne

SQLite v11 — gradle --offline testDebugUnitTest z connectedDebugAndroidTest i filtrem pl.tebestudio.teg.LoanLedgerTest. 17/17 JVM i 7/7 testów pożyczek API 36 PASS.

SQLite v10 — gradle --offline testDebugUnitTest z connectedDebugAndroidTest i filtrem pl.tebestudio.teg.LoanLedgerTest. 17/17 JVM i 4/4 testy pożyczek API 36 PASS.

Po 27f1c63 — gradle --offline testDebugUnitTest PASS, 17/17 JVM, w tym 4 LoansTest. Poniżej poprzedni pełny przebieg.

2026-12-31 17:05 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Argumenty formatów EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- Lint 0 błędów, 8 ostrzeżeń. Uruchomienie na API 29 NOT RUN.
- SQLite v9, zmiany Europe/Warsaw → America/New_York oraz Asia/Tokyo, anulowanie i ponowne otwarcie PASS. Łącznie 13/13 JVM i 27/27 Android.
- SHA-256 lokalnego APK debug D1AF2E1F84C3E9FDDD01DED5FEA431E97DC72C71509069CF7CE1DA53CFE42597
- JVM FamilySnapshotTest 2/2
- JVM PeriodMathTest 5/5
- JVM RateTest 3/3
- JVM SavingsTest 3/3
- Testy Android API 36: PASS
- Android ApprovalTest 2/2
- Android CashTest 4/4
- Android ExchangeTest 3/3
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android NavigationTest 1/1
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android SavingsLedgerTest 9/9
- Instalacja i start MainActivity na emulatorze: PASS
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
