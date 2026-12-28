# Rejestr decyzji
Status: aktualizacja 2026-12-28. U = zaakceptowane; P = do przeglądu.
| ID | Decyzja U | Źródło specyfikacji |
|---|---|---|
| DEC-001 | Rodziny izolowane, jedna aplikacja, odrębne role | 02-users.md |
| DEC-002 | Katalog zadań, indywidualne stawki i limity, start/koniec, poprawki, zdjęcia, propozycje dziecka; przydział i terminy etap II | 03-requirements.md |
| DEC-003 | Firebase Spark bez płatnych rozliczeń, tylko dane strukturalne; zdjęcia prywatne Drive | 08-architecture.md |
| DEC-004 | 0 zł kosztu infrastruktury, bez automatycznego przejścia na plan płatny | NFR-COST-01 |
| DEC-005 | Ankieta BANK: 18 odpowiedzi, pakiety wymiany zamiast minimum, brak kieszonkowego | 05-finances.md |
| DEC-006 | Ankieta FAMILY: wszystkie 26 odpowiedzi FR-FAM-01–26 | 02-users.md |
| DEC-007 | Android/APK, logowanie Google lub nazwa/hasło, QR/kod, 15 min domyślnie | FR-FAM-10–16 |
| DEC-008 | Delegacje, opcjonalna podwójna zgoda, konfigurowalna prywatność i flagi dzieci | FR-FAM-01–09 |
| DEC-009 | Wiele urządzeń, indywidualne odłączenie, odzyskanie i transfer właściciela, dezaktywacja | FR-FAM-17–22 |
| DEC-010 | Szkice offline, kopie Drive przy starcie i ręcznie, prywatne zdjęcia z retencją | FR-FAM-23–26 |

## Propozycje i pytania otwarte
P: szczegółowa macierz delegacji, zakres podwójnej akceptacji i ochrona przed obejściem, tryb odzyskania właściciela, reset logowania nazwą, model sesji, retencja i trwałe usuwanie, szyfrowanie/odtworzenie kopii, algorytmy finansowe, powiadomienia i techniczna wykonalność bez kosztów. Wszystkie wymagają przeglądu i/lub prototypu; brak zgody na płatny backend.

## Decyzje zastąpione
- P2P i wspólny plik bazy na Drive nie są kierunkiem MVP.
- Firebase Cloud Storage nie jest dopuszczony; zdjęcia poza Firebase.
- Minimalna liczba punktów wymiany zastąpiona pełnym pakietem.
- Logowanie wyłącznie Google zastąpione dwiema metodami.
