# Wyniki lokalne

Kapitalizacja ACT/ACT — gradle --offline testDebugUnitTest connectedDebugAndroidTest PASS. JVM 13/13, API 36 23/23, w tym 5 SavingsLedgerTest.

Kreator rodziny — gradle --offline testDebugUnitTest assembleDebugAndroidTest oraz connectedDebugAndroidTest. JVM 10/10 i API 36 18/18 PASS po poprawieniu synchronizacji wejścia do demo.

2026-12-31 13:32 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Argumenty formatów EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- JVM FamilySnapshotTest 2/2
- JVM PeriodMathTest 5/5
- Checkpoint 0442fcc przed poprawką — lint FAIL, 5 błędów NewApi w PeriodMath. Po poprawce 0 błędów, 8 ostrzeżeń. Uruchomienie na API 29 NOT RUN (dostępny obraz API 36).
- Dodatkowe przypadki JVM obejmują granice HALF_UP, przeniesienie reszty, przepełnienie Long oraz przejście z roku przestępnego do zwykłego.
- JVM RateTest 3/3
- Testy Android API 36: PASS
- Android ApprovalTest 2/2
- Android CashTest 4/4
- Android ExchangeTest 3/3
- Android GoalsTest 3/3
- Android NavigationTest 1/1
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Instalacja i start MainActivity na emulatorze: PASS
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
