# Model danych Firestore i Room (P)
Projekt fizyczny wstępny, do weryfikacji bramką. Każdy dokument ma schemaVersion; identyfikatory losowe lub deterministyczne dla idempotencji. Wszystkie kwoty Int64 w najmniejszej jednostce, punkty Int64, stopa basis points, sprawdzenie przepełnienia. Czas zdarzenia zatwierdzony serwerowo, daty efektywne w strefie rodziny. Nie przechowywać binariów, Base64 zdjęć, tokenów OAuth ani haseł.
## Kolekcje
| Ścieżka logiczna | Pola kluczowe | Dostęp/zapis |
|---|---|---|
| identities/{uid} | familyId, memberId, sessionStatus, bindingVersion | własny minimalny odczyt; tworzenie tylko zweryfikowanym procesem parowania/linkowania; brak samodzielnej zmiany roli |
| invitations/{opaqueId} | familyId, memberId, role, expiresAt, status, verifier | bez listowania; wąski odczyt/zużycie wg prototypu; dorosły tworzy/odwołuje w zakresie |
| families/{fid} | ownerId, currency, timezone, schemaVersion, policyVersion | aktywni członkowie, konfiguracja wg praw |
| families/{fid}/members/{mid} | role, displayName, birthYear?, avatarKey, status | właściciel/delegacja; własny odczyt; publiczna projekcja oddzielnie |
| .../grants/{mid} | scopes, capabilities, version | właściciel i delegacje ograniczone |
| .../sessions/{sid} | authBinding, memberId, revokedAt | odwołanie uprawnione; binding musi być zweryfikowany |
| .../childPolicies/{mid} | flags, visibility, educationMode | dorosły wg zakresu, dziecko dozwolona projekcja |
| .../taskDefinitions/{tid} | name, description, points, policyVersion, limits, photoPolicy | katalog dostępny, zapis task.manage |
| .../taskOverrides/{tid_mid} | points, policyVersion | właściwe dziecko i dorosły wg praw |
| .../taskExecutions/{eid} | childId, taskId, state, snapshot, startedAt, submittedAt, version, operationId | dozwolone przejścia stanów; decyzja tylko dorosły |
| .../taskExecutions/{eid}/attempts/{aid} | start, end, comments, attachmentIds | historia prób, bez nadpisywania zatwierdzonych |
| .../taskProposals/{pid} | childId, terms, state, version | własny wniosek, decyzja uprawniona |
| .../taskLocks/{key} | executionId, expiresAt, version | transakcja start/zwolnienie, deterministyczny klucz zakresu |
| .../taskCounters/{key} | period, scope, reserved, approved | atomowa rezerwacja/rozliczenie limitu |
| .../attachments/{id} | executionId, fileId, owner, mime, size, state, retentionUntil | tylko uprawnieni do zgłoszenia; brak URL publicznego |
| .../accounts/{aid} | childId, unit, currency?, balance, reserved, allocated, version | odczyt wg praw; zapis tylko powiązany z operacją |
| .../operations/{oid} | type, actorId, sourceId, postedAt, effectiveAt, reversalOf, version | create only, unikalny operationId, audyt |
| .../ledgerEntries/{id} | operationId, accountId, delta, unit | create only; atomowo z operacją i saldem |
| .../financialRequests/{rid} | childId, type, amount, snapshot, state, version, operationId | wniosek własny; decyzja wg delegacji |
| .../financialRequests/{rid}/approvals/{mid} | requestVersion, policyVersion, at | jedna zgoda na osobę, nie urządzenie |
| .../reservations/{rid} | accountId, amount, status | atomowo z wnioskiem |
| .../exchangePolicies/{key} | packetPoints, packetMoneyMinor, version | delegacja konfiguracji |
| .../interestPolicies/{key} | rateBps, effectiveDate | wersjonowane, bez wstecznej zmiany |
| .../interestPeriods/{aid_month} | status, operationId, calculationVersion | unikalny okres; tylko zweryfikowane naliczenie |
| .../dailyBalances/{aid_date} | closingBalance, rateBps, revision | kandydat P, tylko gdy można zweryfikować ciągłość i kompletność |
| .../goals/{gid} | childId, mode, target, allocated, status | własny odczyt, alokacja wg BANK |
| .../loans/{lid} | childId, principal, outstanding, rate, terms, status | decyzja wg BANK |
| .../loans/{lid}/installments/{id} | dueDate, principalDue, paidPrincipal, paidInterest | aktualizacja powiązana ze spłatą |
| .../repayments/{oid} | loanId, principal, interest | create only, atomowo z księgą |
| .../achievementDefinitions/{id} | criterion, threshold, rewardPoints, version | grow.configure |
| .../achievementAwards/{mid_definition} | status, earnedAt, ruleSnapshot | unikalność i weryfikacja warunku |
| .../xpEntries/{id} | childId, sourceExecutionId, delta | create only po zweryfikowanym zdarzeniu |
| .../feedback/{id} | childId, authorId, type, text, version | prywatne, delegacja |
| .../events/{id} | type, sourceId, sourceVersion, occurredAt | deterministyczne zdarzenie po operacji |
| .../inboxes/{mid}/items/{eid} | eventId, readAt, safeProjection | własne, ograniczona zmiana readAt |
| .../preferences/{mid} | notifications, UI, levelPolicy | uprawniony właściciel preferencji |
| .../projections/{id} | scope, dozwolone agregaty, revision | tylko dozwolony odbiorca; weryfikowalne tworzenie |
| .../backupManifests/{id} | revision, schema, fileId, checksum, createdAt | backup.manage |
| .../ownerTransfers/{id} | successor, status, notBefore, approvals | procedura odzyskania/transferu |
Dodatkowe pola zgodnie z dokumentami domenowymi. Nie przechowywać nieograniczonych tablic historii. Usuwanie dokumentu nadrzędnego nie usuwa automatycznie podkolekcji.
## Transakcje (P)
Start zadania: aktualny katalog/polityka + blokada/licznik -> wykonanie i rezerwacja limitu. Akceptacja: wykonanie w dozwolonym stanie, aktor, stawka -> operation/entries/account/counter/event. Wymiana: niezmienny snapshot pełnego pakietu, rezerwacja, zgody -> dwa wpisy różnych jednostek + aktualizacja rachunków i wniosku. Przelew: suma delta tej samej waluty = 0. Wypłata: zgody i potwierdzenie wydania. Każdy batch musi być weryfikowalny w limitach Rules (w tym odczyty pomocnicze); jeśli przekracza, nie dzielić atomowego księgowania na niespójne zapisy. Projekt indeksów po prototypie: childId+state+time dla wniosków/wykonań, accountId+effectiveAt dla księgi; filtry zapytań zgodne z Rules, które nie są filtrami. 
## Room i migracje
Draft(id,memberId,kind,payload,updatedAt), DraftAttachment(id,draftId,privatePath,uploadState,fileId?), PendingUpload(id,attempt,operationId), LocalDelivery(eventId,deviceId,at), SyncMetadata(scope,lastSuccess,revision). Prywatny katalog aplikacji, szyfrowanie danych wrażliwych wg prototypu, usuwanie przy wylogowaniu po ostrzeżeniu. DataStore dla ustawień, nie sekretów. Migracje Room testować z poprzednich wersji, bez destructive fallback dla szkiców. Firestore: schemaVersion, kompatybilny odczyt, etapowe rozszerzenie -> migracja autoryzowana -> wycofanie starego formatu; nie migrować księgi przez dowolnego klienta. Kopia i rollback przed migracją, blokada niezgodnych zapisów.

## Izolacja fizyczna (korekta U)
Wszystkie powyższe kolekcje istnieją w projekcie należącym do jednej rodziny. familyId pozostaje kluczem obrony i integralności, nie oznacza wspólnego projektu dla wielu rodzin. identities i invitations są lokalne dla projektu rodziny, nie globalne. P: jeden rekord rodziny, konfiguracja projektu w prywatnym stanie urządzenia; test izolacji również między projektami i przy podmienionej konfiguracji.
