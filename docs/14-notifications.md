# NOTIFICATIONS — specyfikacja SRS
Status: U = decyzje zatwierdzone w ankiecie nr 3 (2026-12-28), P = proponowane szczegóły. MVP; NFR-COST-01 bez zmian.

## Wymagania U
| ID | Wymaganie |
|---|---|
| FR-NOT-01 | Centrum w aplikacji oraz systemowe powiadomienia Android, jeśli wykonalne bez kosztów. |
| FR-NOT-02 | Konfigurowalne kategorie dla rodziców. |
| FR-NOT-03 | Konfigurowalne kategorie dla dzieci. |
| FR-NOT-04 | Indywidualne godziny ciszy. |
| FR-NOT-05 | Opcjonalne przypomnienia rodzicom o oczekujących wnioskach, częstotliwość konfigurowalna. |
| FR-NOT-06 | Historia powiadomień i oznaczanie przeczytanych. |
| FR-NOT-07 | Ogólny komunikat na ekranie blokady, bez sald, zdjęć i szczegółów finansowych. |

## Zdarzenia i odbiorcy (P)
| Typ | Odbiorcy |
|---|---|
| TASK_SUBMITTED, TASK_PROPOSED, TASK_RESUBMITTED | Dorośli z aktualnym prawem rozpatrzenia danego dziecka |
| TASK_APPROVED, TASK_REJECTED, TASK_REVISION, TASK_EXPIRED, TASK_CANCELLED_BY_ADULT | Dziecko, którego dotyczy wykonanie |
| FIN_REQUESTED, FIN_APPROVAL_REQUIRED | Uprawnieni dorośli, którzy mogą jeszcze podjąć decyzję |
| FIN_DECIDED, FIN_POSTED, CASH_HANDOVER_PENDING | Właściwe dziecko i uprawnieni dorośli według kategorii |
| INTEREST_POSTED, LOAN_DUE, LOAN_OVERDUE, GOAL_REACHED | Właściwe dziecko; dorośli według delegacji |
| ACHIEVEMENT_EARNED, BONUS_POSTED, FEEDBACK_RECEIVED | Właściwe dziecko |
| MONTHLY_SUMMARY_READY | Odbiorca własnego lub dozwolonego raportu |
| DEVICE_REVOKED, SECURITY_CHANGED, BACKUP_FAILED | Właściwy członek lub uprawniony administrator |
Nie ujawniać danych w powiadomieniu, jeśli odbiorca utracił dostęp. Zdarzenie o decyzji różne od księgowania; nie informować o otrzymaniu pieniędzy przed faktyczną finalizacją. Treść lokalizowana z typu i identyfikatora, bez dowolnego HTML.

## UC-NOT-001 — dostarczenie zdarzenia
Aktor: system, odbiorca. Warunek: operacja źródłowa potwierdzona, odbiorca uprawniony.
1. Operacja źródłowa zapisuje zdarzenie o deterministycznym ID w tym samym zatwierdzeniu lub za pomocą odtwarzalnego outboxa (P).
2. Aplikacja synchronizuje dozwolone zdarzenia i tworzy widok skrzynki. Unikalność (eventId, recipientId); ponowienie nie tworzy duplikatu.
3. Systemowy komunikat, jeśli dostępny, ma ogólną treść „Masz nowe powiadomienie w TEG”; kliknięcie prowadzi po odblokowaniu do właściwego szczegółu i ponownie sprawdza uprawnienia.
4. Brak uprawnień systemowych, sieci, wyczerpanie limitu lub zamknięta aplikacja nie powodują utraty zapisanego zdarzenia. Przy najbliższej dostępnej synchronizacji skrzynka odzyskuje historię; nie gwarantować natychmiastowego dostarczenia.
Warunek końcowy: zdarzenie widoczne zgodnie z polityką, operacja źródłowa nie zależy od sukcesu komunikatu.

## UC-NOT-002 — ustawienia
Użytkownik ustala kategorie, godziny ciszy, przypomnienia. P: ustawienia per członek, wspólne dla jego urządzeń; rodzic może ustawiać preferencje dziecka w ramach uprawnień. Kategorie sterują alertami, nie usuwają historii decyzji i wniosków. Cisza wycisza alerty systemowe, nie blokuje skrzynki. Strefa urządzenia dla ciszy, lokalne przedziały półotwarte, np. 22:00–07:00 przez północ; równe godziny = wyłączona cisza (P). Po ciszy najwyżej zbiorczy alert o nieprzeczytanych, nie lawina komunikatów (P). Krytyczne bezpieczeństwo widoczne w aplikacji niezależnie od filtrów; żadnego nieuzgodnionego obejścia ciszy.

## UC-NOT-003 — centrum
Lista od najnowszych, filtr typu i przeczytania, otwarcie szczegółu, oznacz jako przeczytane/nieprzeczytane oraz wszystkie przeczytane (P). Stan przeczytania synchronizowany per członek, nie per urządzenie. Zdarzenie nie znika po oznaczeniu. Jeżeli źródło usunięto albo dostęp cofnięto, nie pokazywać jego danych; bezpieczny komunikat o niedostępności. P: stronicowanie i ograniczenie aktywnych nasłuchów, bez pełnego skanowania historii. Retencja skrzynki do zatwierdzenia, nie usuwa księgi ani audytu.

## UC-NOT-004 — przypomnienia
Rodzic włącza przypomnienia i wybiera interwał (P: np. 12/24/48 h, domyślnie wyłączone). Dotyczą tylko oczekujących wniosków, które może rozpatrzyć; przypomnienie zbiorcze zamiast jednego alertu na wniosek (P). Przy synchronizacji ponownie sprawdzić aktualny stan, ostatni alert, ciszę i uprawnienia. Identyfikator okresu przypomnienia zapobiega duplikatom; lokalne alerty mogą różnić się między urządzeniami, nie gwarantować dokładnej godziny. Po rozpatrzeniu nie planować nowych przypomnień. Nie uruchamiać płatnego harmonogramu.

## Mechanizm Android i ograniczenia (P)
Najpierw skrzynka Firestore i powiadomienia lokalne po synchronizacji. Sprawdzić możliwość WorkManager z ograniczeniami systemu, baterii, dostępu i uprawnień; nie traktować go jako gwarantowanej usługi push ani dokładnego harmonogramu. U: AR-34 wybiera lokalne powiadomienia i WorkManager; FCM poza przyjętym rozwiązaniem MVP, ewentualna zmiana tylko przez nową decyzję. Nigdy klucz serwera w APK. Brak płatnych funkcji i usług. Wymaga prototypu, w razie braku dostarczenia w tle opisać ograniczenie — wymóg systemowy jest warunkowy. Ograniczać odczyty, nie odpytywać ciągle bazy. 
## Dane logiczne (P)
NotificationEvent(id,familyId,type,sourceId,sourceVersion,occurredAt); NotificationRecipient(eventId,memberId,readAt,visibilityScope); NotificationPreferences(memberId,categoryFlags,quietStart,quietEnd,reminderEnabled,reminderInterval); ReminderState(memberId,periodKey,lastAlertAt); LocalDelivery(deviceId,eventId,deliveredAt). Dostęp i retencja według FAMILY. 
## Testy
AC-NOT-01–08 w 12-testing.md.

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-61: domyślna retencja centrum 90 dni; lokalny WorkManager bez płatnego harmonogramu; mechanizm usuwania i ochrony historii do potwierdzenia po P0.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.
