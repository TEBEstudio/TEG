# Wyniki lokalne

Pierwsza pełna regresja 0.7.0-dev po 45fde94. JVM 22/22, Android 95/97. Testy odznaki i wpłaty na cel nie odnalazły przycisków po zmianie widoku. Dodano sprawdzenie widoczności, synchronizację przewijania i weryfikację stanu pośredniego w SQLite. Powtórzenie tych dwóch prób 2/2 PASS na API 36. Wymagana ponowna pełna regresja.

2027-01-01 14:17 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Argumenty formatów EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- JVM DailyBalancesTest 3/3
- JVM FamilySnapshotTest 2/2
- JVM LoansTest 4/4
- JVM PeriodMathTest 5/5
- JVM ProgressTest 2/2
- JVM RateTest 3/3
- JVM SavingsTest 3/3
- FAIL: connectedDebugAndroidTest
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
