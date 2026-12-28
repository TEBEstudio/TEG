# Użytkownicy, role i pierwsze uruchomienie

Status: specyfikacja robocza. U = uzgodnione; P = propozycja projektowa.

## FR-FAMILY-01 — jedna aplikacja (U)
Wszyscy instalują tę samą aplikację TEG. Przy pierwszym uruchomieniu wybierają ścieżkę rodzica lub dziecka. Interfejs i funkcje zależą od przyznanej roli; nie są to osobne pakiety instalacyjne. Rodziny mają odizolowane dane. Wybór ścieżki sam w sobie nie nadaje uprawnień (P).

## UC-FAMILY-001 — utworzenie rodziny
Aktor: pierwszy rodzic. Warunek: aplikacja zainstalowana, brak aktywnego członkostwa.
1. Rodzic wybiera „Jestem rodzicem”, a następnie „Utwórz rodzinę” (P).
2. Podaje nazwę rodziny oraz własną nazwę i ustanawia metodę uwierzytelniania (P).
3. System tworzy unikalny identyfikator rodziny, konto właściciela i przestrzeń danych (P).
4. Rodzic widzi panel administracyjny, w tym „Dodaj użytkownika” (U).
Warunek końcowy: rodzina istnieje, pierwszy rodzic ma zweryfikowaną rolę właściciela. Niepowodzenie inicjalizacji nie tworzy częściowo aktywnej rodziny (P).

## UC-FAMILY-002 — dodanie dziecka i parowanie (U)
1. Rodzic wybiera dodanie użytkownika, nadaje dziecku nazwę i tworzy kod autoryzacyjny.
2. Rodzic przekazuje nazwę i kod dziecku.
3. Dziecko instaluje TEG, wybiera „Jestem dzieckiem”, wpisuje nazwę nadaną przez rodzica oraz kod.
4. System sprawdza zaproszenie, wiąże urządzenie z istniejącym profilem dziecka i właściwą rodziną.
5. Aplikacja pokazuje widok dziecka z jego danymi i dostępnymi funkcjami.
Warunek końcowy: dziecko nie musi zakładać osobnego konta Google (P, zależne od architektury); widzi dane współdzielone za pośrednictwem autoryzowanej warstwy synchronizacji, nie uzyskuje dostępu administracyjnego.

## UC-FAMILY-003 — dodatkowy opiekun (P)
Właściciel tworzy zaproszenie z rolą opiekuna. Drugi rodzic wybiera „Jestem rodzicem”, następnie „Dołącz do rodziny”, podaje dane zaproszenia i ustanawia własną metodę uwierzytelniania. Nie tworzy nowej rodziny. Zakres zarządzania określa właściciel; operacje finansowe są audytowane z identyfikatorem wykonującego opiekuna.

## FR-FAMILY-02 — zabezpieczenia zaproszeń i urządzeń (P)
- Kod losowy, jednorazowy, wygasający, odwoływalny; przechowywany w postaci skrótu lub równoważnie chroniony. Długość i okres ważności zależą od modelu zagrożeń. Ograniczanie prób i bezpieczny komunikat błędu.
- Zaproszenie jednoznacznie wskazuje rodzinę, profil i rolę; nazwy mogą się powtarzać między rodzinami. Rola wynika z zaproszenia, nie z deklaracji klienta.
- Po wykorzystaniu zaproszenia urządzenie otrzymuje odwoływalną sesję/tożsamość; kod nie służy jako stałe hasło. Sekrety przechowywane w bezpiecznym magazynie systemowym.
- Rodzic widzi listę urządzeń, może cofnąć dostęp i wygenerować nowe zaproszenie dla istniejącego profilu, np. przy zmianie telefonu. Nie tworzyć ponownie rachunków ani historii.
- Opcjonalny QR z danymi zaproszenia jako alternatywa wpisywania ręcznego. Brak ujawniania sekretów w logach lub powiadomieniach.
- Błędny, wygasły, wykorzystany lub odwołany kod nie daje dostępu. Brak połączenia podczas parowania: komunikat i ponowienie bez tworzenia duplikatu. Wymagane atomowe zużycie kodu.
- Cofnięcie dostępu blokuje przyszłe operacje i synchronizację; polityka lokalnej pamięci podręcznej oraz odzyskiwania dostępu wymaga dopracowania.
- PIN/biometria do ochrony widoku rodzica na urządzeniu (P); autoryzacja operacji także poza interfejsem.

## Macierz uprawnień (P)
| Operacja | Właściciel | Opiekun | Dziecko |
|---|---|---|---|
| Zarządzanie członkostwem i rolami | Tak | Jeśli delegowano | Nie |
| Katalog i rozliczenia zadań | Tak | Jeśli delegowano | Zgłoszenia własne |
| Ustawienia finansowe i zatwierdzanie operacji | Tak | Jeśli delegowano | Własne wnioski |
| Historia i rachunki | Rodzina | Według uprawnień | Własne |
| Zarządzanie urządzeniami dziecka | Tak | Jeśli delegowano | Nie |

Co najmniej jeden aktywny właściciel. Dziecko nie może samodzielnie zmienić roli. Wszystkie operacje ograniczone do familyId i uprawnień aktora.

## Dane logiczne (P)
Family(id, name, ownerId); Member(id, familyId, displayName, role, permissions, status); Invitation(id, familyId, memberId, role, tokenDigest, expiresAt, redeemedAt, revokedAt); DeviceSession(id, memberId, deviceId, issuedAt, revokedAt). Model logiczny, nie wybór bazy danych.

## Kryteria akceptacji
- AC-FAMILY-01: ten sam pakiet wyświetla odpowiedni widok po zweryfikowaniu roli.
- AC-FAMILY-02: poprawna nazwa i kod łączą z właściwym istniejącym profilem.
- AC-FAMILY-03: błędny, obcy, wygasły, odwołany lub wykorzystany kod nie umożliwia parowania; dwa równoczesne użycia kodu dają najwyżej jeden sukces.
- AC-FAMILY-04: wybór rodzica na ekranie nie nadaje dostępu do istniejącej rodziny bez autoryzacji.
- AC-FAMILY-05: drugi opiekun dołącza do tej samej rodziny; dzieci i rachunki nie są duplikowane.
- AC-FAMILY-06: ponowne parowanie po wymianie telefonu zachowuje historię i salda.
- AC-FAMILY-07: odwołana sesja nie może zatwierdzać ani pobierać nowych danych.
- AC-FAMILY-08: użytkownik rodziny A nie odczytuje ani nie zmienia danych rodziny B.
- AC-FAMILY-09: awaria podczas parowania nie pozostawia częściowo aktywnego członkostwa.

## Otwarte decyzje architektoniczne
Dystrybucja aplikacji, platformy mobilne, mechanizm uwierzytelniania i odzyskiwania konta, sposób komunikacji i synchronizacji, dostęp offline, powiadomienia, kopie zapasowe. Google Drive jako kandydat wymaga weryfikacji kontroli dostępu i konfliktów zapisu; kod parowania sam nie zapewnia dostępu do danych ani synchronizacji. Nie zakładać udostępnienia dzieciom pełnego pliku danych z prawami edycji. Nie wybrano jeszcze technologii ani rozpoczęto implementacji.