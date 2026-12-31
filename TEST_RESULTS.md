# Wyniki lokalne

Po 5568f25 Gradle offline `testDebugUnitTest` 17/17 oraz `connectedDebugAndroidTest` BadgeTest, GrowthTest, LoanLedgerTest, TransferTest i WorkTest 27/27 API 36. Odznaki, w tym zgoda po wyłączeniu, zmiana definicji, odrzucenie i równoczesna akceptacja.

Po 82e42eb Gradle offline `testDebugUnitTest` 17/17 oraz `connectedDebugAndroidTest` GrowthTest, SavingsLedgerTest i WorkTest 18/18 API 36. XP 9→10, wyłączenie przed decyzją, bezpłatne wykonanie, zmiana progów, wymiana, odmowa i ponowienie premii.

Po 0bb38d2 Gradle offline `testDebugUnitTest` 17/17 oraz `connectedDebugAndroidTest` z filtrem NavigationTest#familyTaskFromCatalogToReviewAndHistory 1/1 API 36.

Po 371dc8e Gradle offline `testDebugUnitTest` 17/17 oraz `connectedDebugAndroidTest` dla ExchangeTest, PracticeLedgerTest, ProfileTest, SavingsLedgerTest 19/19 i WorkTest 4/4 na API 36. Poniżej poprzedni pełny przebieg.

2026-12-31 21:57 +01:00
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
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.2.0-dev SHA-256 B6A3DC52CFA77CC2D0FE661013A7A96F4354D0BB92A2A297F6AC22118891A65D
- Razem 17/17 JVM i 54/54 Android API 36. Lint 0 błędów, 8 ostrzeżeń. Brak testu na telefonie i emulatorze API 29.
- `pwsh -NoProfile -File scripts/prepare-device.ps1` PASS. Podpis APK v2, zipalign, pakiet, wersja, minSdk 29 i brak uprawnienia INTERNET zweryfikowane.
- Aktualizacja na tymczasowym TEG36. Wersja 0.1-dev z 0c146c9 i jej NavigationTest przez `adb shell am instrument -w` 3/3. Następnie `adb install -r` APK 0.2.0-dev, dwa zimne starty MainActivity. SQLite 12 → 15, `PRAGMA integrity_check` zwróciło ok przed aktualizacją, po aktualizacji i po restarcie.
- Porównanie SQL EXCEPT w obie strony dla wcześniejszych kolumn events, payments, requests, children, family, transfer_scope, goals, savings_rates, periods. Bez różnic w obu odczytach. Zachowano 10 zdarzeń, 4 wnioski, 1 spłatę i salda 500, 10 oraz 50 PLN. Próba na danych fikcyjnych.
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
