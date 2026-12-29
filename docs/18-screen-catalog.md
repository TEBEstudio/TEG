# Katalog ekranów MVP
Status: P — wykonawcza propozycja realizująca zatwierdzone FR-UI. 68 logicznych widoków; nie oznacza 68 odrębnych Activity. Wspólne formularze i szczegóły mogą używać jednego komponentu. Nazwy uprawnień są logiczne, nie gotowy schemat.
Każdy wiersz określa ID, rolę, elementy, dane, akcje/walidację i odniesienie domenowe. Wszystkie ekrany dziedziczą stany z 07-ui-ux.md, zasady offline i dostępność z 20-accessibility.md. Test akceptacyjny każdego widoku: dozwolona rola widzi wyłącznie określone dane, może wykonać wymienione akcje przy spełnionych warunkach, niedozwolona rola nie uzyskuje dostępu także przez bezpośrednią trasę; błędne dane i niepotwierdzone zapisy nie wywołują sukcesu. Operacje krytyczne online, lokalne kalkulatory i szkice offline. Szczegółowe reguły biznesowe w dokumentach domenowych mają pierwszeństwo.
| ID | Ekran | Dostęp | Elementy | Źródła logiczne | Akcje i walidacja | Wymaganie / UC |
|---|---|---|---|---|---|---|
| COM-01 | Wybór roli | publiczny | Dwie karty, pomoc | brak sesji | wybierz ścieżkę | FR-FAM-10, FR-UI-37 |
| COM-02 | Logowanie dorosłego | publiczny | Google, nazwa/hasło, reset | Auth | loguj, odzyskaj; wymagane dane | UC-FAMILY-001/006 |
| COM-03 | Utwórz/dołącz do rodziny | dorosły bez rodziny | nazwa, zaproszenie | Family, Invitation | utwórz/dołącz online | UC-FAMILY-001/002 |
| COM-04 | Parowanie dziecka | publiczny | nazwa, kod, QR | Invitation | walidacja ważności online | UC-FAMILY-002 |
| COM-05 | Blokada lokalna | sesja | PIN/biometria, odzyskanie | lokalny magazyn | odblokuj; limit prób | UC-FAMILY-003 |
| COM-06 | Przewodnik | sesja | kroki wg roli, pomiń | onboardingSeen | dalej/pomiń | FR-UI-37 |
| COM-07 | Powiadomienia | sesja | lista, filtry, odczyt | NotificationRecipient | otwórz, oznacz, wszystkie | UC-NOT-003 |
| COM-08 | Ustawienia powiadomień | sesja | kategorie, cisza, przypomnienia | NotificationPreferences | zapisz; poprawny interwał | UC-NOT-002/004 |
| COM-09 | Wygląd i personalizacja | sesja | motyw, kafelki, efekty | UiPreferences | zapisz/reset | FR-UI-04/29/31 |
| COM-10 | Pomoc i FAQ | sesja | lokalne artykuły | APK | szukaj/otwórz kontekst | FR-UI-39 |
| COM-11 | Raporty | własne/delegacja | zakres, metryki, tabela/wykres | Ledger, TaskExecution | filtruj, porównaj wg praw | UC-REP-001/002 |
| COM-12 | Eksport raportu | własne/delegacja | zakres, format, aktualność | ReportQuery | podgląd, CSV/PDF lokalnie | UC-REP-003 |
| COM-13 | Urządzenia własne | sesja | lista, status | DeviceSession | wyloguj, odłącz wg praw | UC-FAMILY-003 |
| COM-14 | Więcej | sesja | raporty, ustawienia, pomoc, bezpieczeństwo | permissions | otwórz dozwoloną sekcję | FR-UI-07/08/09 |
| COM-15 | Szczegóły transakcji | własne/delegacja | kwota, wpisy, data, wyjaśnienie | LedgerOperation | podgląd, korekta tylko uprawniony | UC-BANK-005/006 |
| COM-16 | Bezpieczeństwo | sesja | blokada, sesje, wylogowanie | DeviceSession, lokalne preferencje | zmień PIN, biometria, wyloguj | UC-FAMILY-003 |
| C-01 | Start dziecka | dziecko | salda, aktywne zadanie, cele, zdarzenia | Account, TaskExecution, Goal | przejdź do modułu | FR-UI-13 |
| C-02 | Katalog zadań | dziecko | kafelki, wyszukiwanie, filtry | TaskDefinition, dostępność | otwórz, proponuj | FR-UI-14 |
| C-03 | Szczegóły zadania | dziecko | opis, stawka, limity, zdjęcia wymagane | TaskDefinition | rozpocznij online; sprawdź dostępność | UC-TASK-001 |
| C-04 | Aktywne zadanie | dziecko | czas, instrukcja, status | TaskExecution | zakończ/anuluj; potwierdzony start | FR-UI-15 |
| C-05 | Zakończenie zadania | dziecko | komentarz, zdjęcia, podgląd | TaskExecution, Attachment | szkic/wyślij; wymagane zdjęcie wg polityki | FR-UI-16 |
| C-06 | Moje wykonania | dziecko | historia, status, filtry | TaskExecution | szczegół, poprawka | UC-TASK-001 |
| C-07 | Propozycja zadania | dziecko | nazwa, opis, punkty | TaskProposal | wyślij, zaakceptuj zmienione warunki wg reguł | UC-TASK-002 |
| C-08 | Bank dziecka | dziecko | dwa rachunki, dostępne, rezerwacje, dług | Account, Loan | otwórz dozwoloną usługę | FR-UI-17 |
| C-09 | Historia rachunku | dziecko | jednostka, lista, filtry | LedgerEntry | szczegół | UC-BANK-006 |
| C-10 | Kantor | dziecko z flagą | pakiet, liczba, kwota, reszta | ExchangePolicy, Account | wniosek online; całkowita liczba <= dostępne | UC-EX-001 |
| C-11 | Wpłata | dziecko | kwota, źródło, podgląd | FinancialRequest | wnioskuj; kwota dodatnia | UC-BANK-001 |
| C-12 | Wypłata | dziecko | kwota, cel, dostępne | Account, Reservation | wnioskuj; dostępne >= kwota | UC-BANK-002 |
| C-13 | Przelew | dziecko z flagą | odbiorca, kwota, opis | Member projection, Account | wniosek; tylko rodzina, bez salda odbiorcy | UC-BANK-004 |
| C-14 | Moje wnioski | dziecko | typ, status, zgody, historia | FinancialRequest | szczegół, wycofaj gdy dozwolone | UC-FAMILY-005 |
| C-15 | Cele | dziecko | lista, kwota, tryb, postęp | Goal | dodaj, otwórz | UC-GROW-001 |
| C-16 | Cel szczegóły/edycja | dziecko | nazwa, kwota, termin, alokacja | Goal, Account | alokuj samodzielnie z dostępnego salda; zwolnienie za zgodą; wypłata powiązana z celem (BR6-41–44) | UC-GROW-001 |
| C-17 | Pożyczki | dziecko | długi, raty, terminy | Loan, Installment | szczegół, nowy wniosek gdy włączony | UC-LOAN-001/002 |
| C-18 | Wniosek o pożyczkę | dziecko z flagą | kwota, cel, warunki, koszt | Loan policy | wniosek/akceptacja warunków | UC-LOAN-001 |
| C-19 | Pożyczka i spłata | dziecko | kapitał, odsetki, harmonogram, zaległość | Loan, Repayment | wniosek spłaty; bez nadpłaty | UC-LOAN-002 |
| C-20 | Rozwój | dziecko | XP, osiągnięcia, feedback, edukacja | XPEntry, Award, Feedback | otwórz włączone elementy | FR-GROW-02–05/07–13/16–17 (bez etapu II) |
| C-21 | Osiągnięcie | dziecko | warunek, odznaka, status punktów | AchievementAward | podgląd | UC-GROW-002 |
| C-22 | Kalkulator oszczędności | dziecko | parametry, prognoza, założenia | InterestPolicy, lokalne dane | symuluj bez zapisu | UC-GROW-006 |
| C-23 | Kalkulator pożyczki | dziecko | kwota, stopa, raty, koszt | Loan policy, lokalne dane | symuluj, przejdź do wniosku jeśli wolno | UC-GROW-007 |
| C-24 | Odsetki | dziecko | zaksięgowane, szacowane, wyjaśnienie | InterestPeriod, Ledger | podgląd; szacunek nie jest saldem | UC-GROW-008 |
| C-25 | Informacja zwrotna | dziecko | pochwały, uwagi, autor, czas | Feedback | podgląd własnych | UC-GROW-009 |
| P-01 | Start rodzica | dorosły delegowany | kolejka, rachunki, statystyki | projekcje wg delegacji | otwórz zgłoszenie/dziecko | FR-UI-20 |
| P-02 | Wspólna kolejka | uprawniony dorosły | filtry typu, dziecka, statusu | TaskExecution, FinancialRequest | otwórz pojedynczy wniosek | FR-UI-21/26 |
| P-03 | Ocena zadania | task.review | zdjęcia, czas, historia, punkty | TaskExecution, Attachment | akceptuj/odrzuć/popraw; całkowite punkty >=0 | UC-TASK-001 |
| P-04 | Katalog rodzica | task.manage | lista, aktywność, filtry | TaskDefinition | dodaj/edytuj/archiwizuj | FR-UI-24 |
| P-05 | Formularz zadania | task.manage | nazwa, opis, punkty, zaawansowane limity i zdjęcia | TaskDefinition | zapis; poprawne limity/stawki | UC-TASK-001 |
| P-06 | Ocena propozycji | task.review | propozycja, stawka, warunki | TaskProposal | akceptuj/zmień/odrzuć | UC-TASK-002 |
| P-07 | Bank rodzinny | finance.read | rachunki dzieci, kolejka, ustawienia | Account, FinancialRequest | wybierz dziecko, operację wg praw | UC-BANK-006 |
| P-08 | Ocena wniosku finansowego | finance.approve | kwota, migawka, skutki, zgody | FinancialRequest, Approval | potwierdź/odrzuć pojedynczo | UC-FAMILY-005 |
| P-09 | Potwierdzenie wydania gotówki | finance.approve | kwota, zgody, faktyczne wydanie | FinancialRequest | potwierdź po wydaniu; nie wcześniej | UC-BANK-002 |
| P-10 | Rejestracja wpłaty | finance.manage | dziecko, kwota, źródło | Account, FinancialRequest | potwierdź przyjęcie, respektuj zgody | UC-BANK-001 |
| P-11 | Polityki finansowe | finance.configure | waluta, pakiet, stopa, limity, próg | ExchangePolicy, InterestPolicy, ApprovalPolicy | zapis; walidacja i audyt | FR-BANK-01, UC-FAMILY-005 |
| P-12 | Korekta transakcji | finance.correct | oryginał, uzasadnienie, skutki | LedgerOperation | potwierdź; bez edycji historii | UC-BANK-005 |
| P-13 | Warunki pożyczki | finance.approve | kwota, stopa, termin, raty, zaległości | Loan policy | przedstaw/uruchom wg zgód i limitu | UC-LOAN-001 |
| P-14 | Obsługa pożyczki | finance.manage | harmonogram, saldo długu, spłaty | Loan, Repayment | spłata/rozpatrzenie wg reguł | UC-LOAN-002 |
| P-15 | Rodzina | family.read | dzieci, dorośli, opiekunowie | Member | wybierz profil, dodaj wg praw | FR-FAM-01–04 |
| P-16 | Profil dziecka | delegacja | Zadania, Finanse, Rozwój, Uprawnienia, Urządzenia | Member, policy projections | przełącz sekcję, edytuj wg praw | FR-UI-23 |
| P-17 | Dodaj profil / zaproszenie | family.manage | nazwa, awatar, rok, rola, kod/QR | Member, Invitation | utwórz/odwołaj; online | UC-FAMILY-002 |
| P-18 | Profil dorosłego i delegacje | family.manage | zakres dzieci, prawa | PermissionGrant | nadaj/cofnij dozwolone prawa | UC-FAMILY-004 |
| P-19 | Ustawienia dziecka | delegacja | flagi, widoczność, tryb edukacji, kolor | ChildPolicy | zapis; nie usuwać zobowiązań | UC-FAMILY-004 |
| P-20 | Urządzenia dziecka | family.manage w zakresie | lista, ostatnia aktywność, sesje | DeviceSession | dodaj/odłącz pojedynczo | UC-FAMILY-003 |
| P-21 | Transfer/odzyskanie właściciela | właściciel/zastępca | następca, skutki, potwierdzenia | Transfer | autoryzuj i potwierdź wg procedury | UC-FAMILY-006 |
| P-22 | Dezaktywacja/usunięcie | family.manage / właściciel | zobowiązania, historia, skutki | Member, Account, Loan | dezaktywuj/reaktywuj; usunięcie osobno | UC-FAMILY-007 |
| P-23 | Kopie i zdjęcia | backup.manage / właściciel | stan Drive, kopia, retencja | BackupManifest, Attachment | kopia/odtwórz/retencja wg praw | UC-FAMILY-008 |
| P-24 | Osiągnięcia i XP | grow.configure | definicje, kryteria, progi | AchievementDefinition, LevelPolicy | dodaj/edytuj; poprawne progi | UC-GROW-002/004 |
| P-25 | Premia i nagroda | points.grant | dziecko, punkty, uzasadnienie | Award, Ledger | indywidualnie potwierdź; dodatnie punkty | UC-GROW-002/003 |
| P-26 | Informacja zwrotna | grow.feedback | dziecko, typ, treść, powiązanie | Feedback | wyślij/wersjonuj wg praw | UC-GROW-009 |
| P-27 | Cele dziecka i alokacje | finance.manage | cel, alokacja, dostępne środki | Goal, Account | rozpatrz indywidualnie | UC-GROW-001 |
## Układy referencyjne (tekstowe, P)
Dziecko Start: AppBar / SyncBanner / BalanceCard x2 / ActiveTaskPanel jeśli aktywny / dostępne zadania / GoalProgress / najważniejsze zdarzenia / NavigationBar.
Rodzic Start: AppBar / SyncBanner / kolejka wymagająca decyzji / rachunki dzieci w zakresie uprawnień / statystyki / NavigationBar.
Zakończenie: nagłówek zadania / czas / komentarz / AttachmentPreview / podsumowanie / zapisz szkic / zgłoś.
Ocena zadania: dziecko i status / opis / zdjęcia / czas i historia / pole punktów / decyzje pojedyncze.
Kantor: saldo dostępne / pakiet i wartość / PacketStepper / koszt i wynik / potwierdzenie / status wniosku.
Ocena finansowa: typ i dziecko / kwota, kurs, skutek / liczba wymaganych zgód / ConfirmSheet / wynik etapu.
Nie ma widoków wyzwań, budżetu i quizów w MVP. Katalog nie jest gotowym projektem graficznym.
