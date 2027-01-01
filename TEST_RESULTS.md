# Wyniki lokalne

- ExchangeTest i NavigationTest#twoPackagesKeepSubmittedRateAndCancellationReleasesPoints 4/4 PASS. Dwa pakiety po 3 pkt za 5 PLN rozliczone po 10 PLN mimo zmiany na 2 pkt za 1,25 PLN. Wycofanie kolejnych dwóch zwalnia 4 pkt.

- NavigationTest na API 36. Pierwsza seria 10/11, w tym potwierdzenie wpłaty z kolejki PASS. Po poprawce semantyki powrotu z celów do Banku 3/3 PASS z wyszukiwaniem komentarza, rozmiarem kart obu ról i ponownym otwarciem aplikacji w wybranym motywie.

- FamilyQueueTest 2/2, ApprovalTest 2/2 i CashTest 4/4 PASS na API 36. Wejście do kolejki nie zatwierdza wniosków.

- WorkTest 10/10 i BackupTest 3/3 PASS na API 36. Po symulowanym roku i restarcie odtworzono wszystkie wpisy z kopii. Poniżej poprzedni pełny przebieg.

2027-01-01 03:49 +01:00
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
- Android FamilySetupTest 1/1
- Android GoalsTest 3/3
- Android GrowthTest 2/2
- Android InboxTest 4/4
- Android LoanLedgerTest 12/12
- Android NavigationTest 10/10
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android ReportTest 5/5
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 9/9
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.5.0-dev SHA-256 B1A765966CBBC83B0295663F31315318DF5632A64DC7498F1B1E72B2A15149EE
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)

## Pakiet 0.5.0-dev (6) · API 36

- Regresja 105/105 PASS. JVM 17/17 oraz Android 88/88, w tym 10 scenariuszy UI, 5 ReportTest i 4 InboxTest. Lint offline 0 błędów i 3 ostrzeżenia dotyczące zasobów ikony. G01–14, CI aplikacji, telefon i API 29 NOT RUN.
- AC-R-15 PASS. Otwarcie 250,00 + wpłata 150,00 + wymiana 200,00 − wypłata 80,00 + odsetki 4,11 = 524,11 PLN. Zgoda bez wydania gotówki nie zmniejszyła salda. Osobno sprawdzono eliminację transferu rodzinnego, dwa zwroty, czas aktywny, późniejszą korektę, historię alokacji i zadłużenia.
- `pwsh -NoProfile -File scripts/prepare-device.ps1` PASS. Podpis APK v2, zipalign, wersja, minSdk 29, brak INTERNET, suma zgodna z raportem.
- APK z af5500e, trzy poprzednie testy UI PASS. Na danych syntetycznych `adb install -r android/physical/TEG-0.5.0-dev-6-B1A76596.apk` i dwa zimne starty PASS. SQLite v22 → v23, integrity_check ok, pierwotne kolumny 28 tabel identyczne po pierwszym uruchomieniu, 7 profili, 40 PLN i 17 pkt. W panelu rodzica odtworzono kopię z v22 do pustej bazy w pamięci. Wyniki wcześniejszej migracji w TEST_RESULTS.md z af5500e.
- Próba systemowa na emulatorze TEGReport. Rodzic udzielił zgody Android w symulacji i zapisał ustawienia. `adb shell dumpsys notification` potwierdził lokalne powiadomienie 701 na kanale teg.activity z widocznością PRIVATE. Odmowa i ponowienie sprawdzone w logice dostawy z testowym odbiornikiem. Pełny cykl Doze, rzeczywiste wielogodzinne przypomnienia i blokada fizycznego urządzenia NOT RUN.
- Eksport rodzinny z jednego podglądu przez systemowe okno Android do Downloads na emulatorze PASS. CSV UTF-8 1073 bajty, saldo 40,00 PLN, korekta −20,00 powiązana z wnioskiem 1 i 17 pkt. PDF 56145 bajtów, nagłówek PDF-1.4 i znacznik końca. Osobny test Android PdfRenderer odczytał wielostronicowy dokument testowy. Pełny odbiór wizualny PDF NOT RUN.
