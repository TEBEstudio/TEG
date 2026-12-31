# Wyniki lokalne

- BackupTest na API 36 PASS 3/3, Gradle offline connectedDebugAndroidTest. Rezerwacja po odtworzeniu, odmowy, integralność, 24 h i rotacja.

- WorkTest i NavigationTest na API 36 PASS 16/16, w tym podgląd zdjęcia zgłoszenia i zmiana retencji. Gradle offline connectedDebugAndroidTest z filtrem obu klas.

- WorkTest na API 36 PASS 9/9. Gradle offline connectedDebugAndroidTest z filtrem klasy WorkTest. Pełny wynik poniżej dotyczy poprzedniej wersji.

2026-12-31 22:32 +01:00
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
- Android ProposalTest 2/2
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 6/6
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.3.1-dev SHA-256 C6EC54D260BEF2336E8F0779ABA4FDC1E49CA8F148E8ADF6614447F21151D99F
- Razem 17/17 JVM i 69/69 Android API 36, w tym 6 przejść po UI. Lint 0 błędów i 7 ostrzeżeń. Telefon i API 29 NOT RUN.
- Pierwsza próba po migracji dała 6 błędów NavigationTest. Na emulatorze była rodzina z poprzedniej wersji, a testy wymagają pustej instalacji. Pełne powtórzenie na czystym emulatorze PASS bez zmian w asercjach.
- `pwsh -NoProfile -File scripts/prepare-device.ps1` PASS. Podpis APK v2, zipalign, pakiet, wersja, minSdk 29 i brak uprawnienia INTERNET zweryfikowane.
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## Aktualizacja na danych syntetycznych · API 36

- 0.2.0-dev (2) z poprzedniego pakietu. Cztery scenariusze NavigationTest PASS. Dodatkowo przekazano PLANTS do oceny za 10 pkt. Księga zawierała 15 zdarzeń, 6 wniosków i jedną płatność.
- `adb install -r` do 0.3.0-dev (3), SQLite v15 → v20, ponowny start. `PRAGMA integrity_check` zwróciło ok. Porównanie poprzednich kolumn przez EXCEPT w obie strony dla 16 tabel po aktualizacji i restarcie nie wykazało różnic. Salda pozostały równe 500, 10, 50 i 40 PLN.
- Po decyzji rodzica kolejka zmalała z 1 do 0. Dokładnie jeden wpis +10 pkt, bez zmiany gotówki. Historia przy czasie 2812 ms pokazywała tylko 0 minut.
- `adb install -r` do 0.3.1-dev (4). W polskim widoku dziecka przy ciemnym motywie i czcionce 130% sprawdzono 10 pkt, 500 PLN, start, zgłoszenie, zatwierdzenie i czas „0 min 2 s”. To próba wybranego widoku, pełna dostępność pozostaje do sprawdzenia.
