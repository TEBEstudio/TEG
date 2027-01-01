# Wyniki lokalne

- 111/111 PASS (17 JVM, 94 Android). Na emulatorze API 36 przy 320 dp i powiększeniu pisma 200% poprawiono obcięcie licznika dzwonka i dzielenie nazw kart. Ponowna próba Start w PL PASS. TalkBack NOT RUN. Skrypt test-local uruchomiono z -Jdk wskazującym JBR 21.

2027-01-01 04:43 +01:00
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
- Android NavigationTest 13/13
- Android PracticeLedgerTest 2/2
- Android ProfileTest 2/2
- Android ProposalTest 2/2
- Android ReportTest 5/5
- Android SavingsLedgerTest 12/12
- Android TransferTest 5/5
- Android WorkTest 10/10
- Instalacja i start MainActivity na emulatorze: PASS
- APK debug 0.6.0-dev SHA-256 4CD81A85871564982D23650DA123236EF92D9C8A47A2E7E76FBF8087D97EC7DB
- G01–14: NOT RUN
- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN
- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1 -Offline (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)
