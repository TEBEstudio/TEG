# Wyniki lokalne

- Kreator, profile i walidacja. Wyszukiwanie stref, podpowiedzi, ostrzeżenie przed dezaktywacją, stronicowanie historii wykonań i zamkniętych wniosków. ProfileTest, FamilySetupTest i cztery przepływy UI 7/7 PASS.

- Raporty i historia. 22/22 JVM i 7/7 Android PASS. Wykres według dat efektywnych, tabela sald, grupowanie przelewów i korekt, test 5000 dni. Limit widocznych wierszy nie skraca eksportu.

- FR-UI-25. Podsumowania decyzji i potwierdzanie przekazania gotówki. Początkowo 5/6 UI, następnie 2/2 PASS na API 36 z kontrolą alokacji, postępu 50%, wycofania przed wydaniem i bezpośredniej wpłaty. Pełna regresja przed spakowaniem.

- 0.7.0-dev. Start rodzica i dziecka, salda oraz wskaźnik celu. 19/19 JVM i 6/6 testów Android (GoalsTest i trzy scenariusze NavigationTest) na API 36 PASS. Poniżej poprzedni pełny przebieg.

2027-01-01 13:16 +01:00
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
- Android FamilyQueueTest 2/2
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android InboxTest 4/4
- Android LoanLedgerTest 12/12
- Android NavigationTest 14/14
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android ReportTest 5/5
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 10/10
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.6.0-dev SHA-256 3FE06DBFBAD9B1BB60BF350B80FC38036677DECF49B04BB336E8E68970489ECA
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline -Jdk 'C:\Program Files\Android\Android Studio\jbr' (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## Weryfikacja 0.6.0-dev (7)

- Kod aplikacji b8726f6. Regresja 112/112 PASS, w tym 17 JVM, 95 Android i 14 przejść po UI w grupie Android. Lint debug bez błędów. Trzy ostrzeżenia dotyczą katalogu mipmap-anydpi-v26, nieużywanego launcher.png i braku monochromatycznego wariantu ikony.
- NavigationTest. Rozróżniono nową wpłatę od potwierdzenia zgłoszenia. Po zatwierdzeniu zakupu za 6 PLN z 10 PLN odłożonych na cel saldo księgowe nadal wynosi 30 PLN. Po wydaniu zostaje 24 PLN, w tym 4 PLN na celu. Po zmianie kursu rozliczono dwa pakiety według warunków z chwili złożenia wniosku, łącznie 6 pkt za 10 PLN. Wycofanie drugiej wymiany zwalnia 4 pkt.
- Pierwsza seria z 95 przypadkami Android wykryła utratę filtrów po decyzji. Poprawiono klucz stanu widoku. Powtórzenie z zadaniem oraz wpłatami dwojga dzieci potwierdza zachowanie filtrów i pozostawienie drugiego wniosku otwartego.
- DEC-036. NavigationTest sprawdza etykietę komentarza dziecka. WorkTest sprawdza dwa komentarze dziecka i dwa uzasadnienia rodzica po restarcie i odtworzeniu historii po symulowanym roku. Reguła retencji zdjęć i skrzynki nie usuwa komentarzy.
- Próby układu API 36 w trakcie prac. Polska wersja Start przy 320 dp, powiększeniu pisma 200% i ciemnym motywie po poprawce pokazuje pełny licznik i dwa rzędy kart. Poziomy układ 1920 × 1320 z jasnym motywem pokazuje dwie kolumny profili. Kontrola wybranych ekranów. Pełne AC-UI-22, pseudolokalizacja, TalkBack, API 29 i telefon NOT RUN.
- Aktualizacja 0.5.0-dev (6) → 0.6.0-dev (7) na API 36 przez `adb install -r` PASS. SQLite v23, 32 tabele łącznie z systemowymi, `integrity_check` ok i identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Po restarcie i przełączeniu na PL otwarto z kolejki zadanie z komentarzem dziecka.
- Polecenie `pwsh -NoProfile -File scripts/prepare-device.ps1` PASS. Podpis debug, zipalign, minSdk 29, brak INTERNET oraz zgodność kopii z SHA-256. Lokalnie `android/physical/TEG-0.6.0-dev-7-3FE06DBF.apk`. Poprzednie dowody dotyczące eksportu i migracji v22 → v23 są w TEST_RESULTS.md z 439e5ad.
