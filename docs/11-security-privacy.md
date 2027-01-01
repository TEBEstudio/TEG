# Bezpieczeństwo i prywatność
Status: wymagania U i projekt kontroli P; nie jest to potwierdzenie zgodności ani audyt działającej aplikacji.

## Minimalizacja i prywatność (U)
Nazwa dziecka, opcjonalny awatar i rok urodzenia; bez obowiązkowych pełnych danych osobowych. Finanse rodzeństwa domyślnie prywatne, ustawienia jawne. Zdjęcia prywatne Drive z konfigurowalną retencją. Nie przechowywać realnych danych, zdjęć ani sekretów w publicznym repozytorium.

## Kontrole (P)
- Domyślna odmowa w warstwie danych; role przypisuje uprawniony dorosły, nie klient. Sprawdzać członkostwo, familyId, zakres dziecka, status sesji i uprawnienie przy każdym krytycznym zapisie i odczycie.
- Google lub nazwa/hasło: hasła wyłącznie w sprawdzonym mechanizmie uwierzytelnienia; nie własne skróty haseł w Firestore. Bezpieczny reset i brak enumeracji kont do prototypu.
- Jednorazowe losowe zaproszenie, atomowe zużycie, ważność QR 5 min (DEC-038), cofnięcie, ochrona przed próbami; QR traktować jak sekret. Nie logować kodów.
- PIN/biometria lokalnie, Android Keystore, ograniczanie prób. Blokada UI nie zastępuje autoryzacji usługi. Odłączenie urządzenia nie gwarantuje usunięcia cache offline; ograniczać przechowywanie i czyścić po wylogowaniu.
- Odrębne dokumenty/projekcje dla widoczności rodzeństwa; nie polegać na ukrywaniu pól UI. Nie ujawniać sald, zdjęć ani opisów w powiadomieniach na ekranie blokady.
- Zdjęcia Drive: kontrola OAuth i ACL, brak publicznych linków i współdzielenia sekretów rodzica; weryfikacja dostępu po zmianie roli. Firebase tylko identyfikator/metadane. U: własne konto Google użytkownika plików (AR-21). Współdzielone konto to negatywny scenariusz bezpieczeństwa, nie obsługiwana ścieżka dostępu.
- Księga niezmienna, operacje atomowe i idempotentne, audyt aktora, wersji i czasu; podwójna zgoda od dwóch różnych osób, bez obejścia przez inne urządzenie lub zmianę wniosku.
- Kopie prywatne, szyfrowane (U, AR-27), integralność, wersjonowanie, kontrola dostępu i test odtworzenia. Nie przechowywać klucza obok kopii. Procedura odzyskiwania kluczy otwarta.
- DEC-039. Profil z historią można dezaktywować. Przed trwałym usunięciem pustego profilu wymagane są sprawdzenie uprawnień, ponowna autoryzacja, potwierdzenie i powtórzenie kontroli w transakcji. W becie lokalnej blokada telefonu chroni operację, ale nie potwierdza tożsamości założyciela w usłudze. Kopie lokalne po usunięciu nie mogą odtworzyć konta.
- Podpisany APK i aktualizacje tym samym kluczem; brak kluczy podpisu, tokenów i kont administracyjnych w repozytorium.
- Zero kosztów: nie aktywować billing; niedostępność limitów obsłużyć jawnie i bez pozornego zatwierdzenia.

## Zagrożenia do prototypu
Zgadywanie kodów, przejęcie konta właściciela przez zastępcę, podrobione deviceId, odczyt cudzej rodziny, podwójne księgowanie, obejście progu, dostęp przez odziedziczone ACL Drive, wyciek cache lub kopii, nieautoryzowana aplikacja i odmowa usługi przez wyczerpanie limitów. Szczegóły: [02-users.md](02-users.md), [08-architecture.md](08-architecture.md), [12-testing.md](12-testing.md).

## Ankieta nr 3 — dodatkowe kontrole
Zdarzenia i raporty wyłącznie w uprawnionych projekcjach danych; po cofnięciu uprawnienia nie pobierać szczegółów. Powiadomienia systemowe ogólne, bez sald, zdjęć, danych finansowych, także w payloadzie na urządzeniu. Brak kluczy wysyłki push w APK. Eksporty CSV/PDF lokalne, świadomy wybór miejsca, ochrona CSV przed formułami, ostrzeżenie o prywatności; nie można zagwarantować cofnięcia dostępu do już wyeksportowanej kopii. Pochwały i uwagi prywatne; odznaki i XP bez rankingów. Premie wyłącznie dodatnie, uzasadnione i audytowane; korekta nie służy karaniu. Kalkulatory tylko lokalne, bez prawa księgowania. Testować wszystkie kontrole w warstwie danych, nie jedynie UI.

## UI/UX — ankieta nr 4
Ukrycie funkcji nie zastępuje autoryzacji. Każda trasa, link z powiadomienia, raport, zdjęcie i akcja finansowa sprawdza aktualny zakres uprawnień. Nie wyświetlać cudzych danych w stanach ładowania, błędu ani nieaktualnego cache po wykryciu cofnięcia uprawnień. PIN/biometria i potwierdzenia zgodnie z FAMILY, bez pozornej zgody przy błędzie sieci. Wbudowane awatary/inicjały zamiast zdjęć profilowych. Nie przechowywać kodów zaproszeń w historii nawigacji ani logach. Testy AC-UI w 12-testing.md.

## Ankieta nr 5 — granice zaufania
U: anonimowy UID dziecka per urządzenie, nazwa/hasło dorosłego z e-mailem, linkowanie potwierdzone, własny OAuth Drive, Keystore, lokalne logi bez danych prywatnych, brak telemetrii. Reguły Firestore nie rozróżniają urządzeń współdzielących UID bez dodatkowej zaufanej tożsamości; nie uznawać deviceId za dowód. Login nazwą wymaga bezpiecznej mapy bez enumeracji; odsetki i odtworzenie muszą być zweryfikowane poza klientem. Drive ACL i OAuth osobno. Wszystkie zagrożenia G02–09, G13–14 w 22-feasibility-gate.md są otwarte do testów. NFR-COST-01 bez zmian.

DEC-027: osobna baza rodziny na koncie rodzica; izolacja również fizyczna. Administrator infrastruktury może ominąć Rules; nie obiecywać ochrony księgi przed nim. Model zaufania zatwierdzony BR6-84; techniczne dowody G14 i szczegóły audytu nadal otwarte. Żadnego centralnego rejestru ani kluczy administracyjnych w APK.
