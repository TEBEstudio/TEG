# FAMILY — specyfikacja użytkowników, uprawnień i urządzeń

Status: 26 decyzji ankiety zatwierdzonych 2026-12-28 (U). Szczegóły projektowe oznaczone P wymagają przeglądu. MVP Android, jeden APK, jedna rodzina na profil i jedno aktywne konto na urządzeniu.

## Wymagania zatwierdzone
| ID | Wymaganie |
|---|---|
| FR-FAM-01 | Główny administrator deleguje uprawnienia rodzicom. |
| FR-FAM-02 | Dodatkowi opiekunowie, np. dziadkowie, mają indywidualne uprawnienia. |
| FR-FAM-03 | Jeden profil należy do jednej rodziny w MVP. |
| FR-FAM-04 | Nazwa dziecka, opcjonalny awatar i rok urodzenia. |
| FR-FAM-05 | Dowolny uprawniony rodzic zatwierdza zadania. |
| FR-FAM-06 | Uprawnienia finansowe konfigurowalne, opcjonalna podwójna akceptacja powyżej ustalonej kwoty. |
| FR-FAM-07 | Widoczność finansów rodzeństwa konfigurowalna, domyślnie prywatna. |
| FR-FAM-08 | Widoczność wykonawcy zadania konfigurowalna. |
| FR-FAM-09 | Indywidualne włączanie/wyłączanie funkcji dla dzieci. |
| FR-FAM-10 | Android w MVP. |
| FR-FAM-11 | Dystrybucja deweloperska przez APK. |
| FR-FAM-12 | Logowanie rodzica kontem Google lub nazwą i hasłem. |
| FR-FAM-13 | Jedno TEG. Parowanie QR między telefonami przez Internet bez wspólnej sieci, komputera, USB, ADB i konfiguracji technicznej. Cel poniżej 60 s. |
| FR-FAM-14 | Jednorazowy QR, ważność 5 minut, możliwość anulowania (DEC-038). |
| FR-FAM-15 | Automatyczne logowanie dziecka, opcjonalny PIN lub biometria. |
| FR-FAM-16 | PIN lub biometria przy otwieraniu aplikacji rodzica, opcjonalnie przy operacjach finansowych. |
| FR-FAM-17 | Wiele urządzeń użytkownika. |
| FR-FAM-18 | Jedno aktywne konto TEG na urządzeniu w MVP. |
| FR-FAM-19 | Ponowne parowanie i indywidualne odłączanie urządzeń. |
| FR-FAM-20 | Odzyskanie przez Google lub wcześniej uprawnionego drugiego rodzica. |
| FR-FAM-21 | Dezaktywacja z historią oraz osobna procedura trwałego usunięcia wyłącznie przez założyciela po rozliczeniu, ponownej autoryzacji i potwierdzeniu. |
| FR-FAM-22 | Przekazanie administracji po autoryzacji i akceptacji następcy. |
| FR-FAM-23 | Odczyt i szkice offline; operacje krytyczne online. |
| FR-FAM-24 | Automatyczna kopia na Drive przy uruchomieniu aplikacji rodzica oraz ręczna. |
| FR-FAM-25 | Konfigurowalny okres przechowywania zdjęć. |
| FR-FAM-26 | Zdjęcia prywatne, wyłącznie uprawnieni odbiorcy. |

## Model ról i uprawnień
U: właściciel, rodzic, dodatkowy opiekun, dziecko. P: dokładnie jeden aktywny właściciel; role dorosłych nie dają automatycznie dostępu do wszystkich danych. Właściciel ma administrację rodziny, ale także podlega regule podwójnej akceptacji. Opiekun zatwierdza zadania tylko po jawnej delegacji (P). Uprawnienia rozdzielone na zakres dzieci, operacje i odczyt. Domyślna odmowa; uprawnienia sprawdzane w warstwie danych, nie tylko UI.

| Operacja | Właściciel | Rodzic / opiekun | Dziecko |
|---|---|---|---|
| Role, transfer własności, polityki bezpieczeństwa | Tak | Tylko jawnie delegowane zarządzanie; transfer zastrzeżony | Nie |
| Profile, zaproszenia, urządzenia | Tak | Delegacja w zakresie dzieci | Własna sesja |
| Katalog i stawki | Tak | Delegacja | Odczyt dostępnych |
| Zatwierdzanie zadań | Tak | Delegacja | Nie |
| Finanse: podgląd, konfiguracja, decyzje, korekty | Tak | Osobne delegacje | Własne dane i wnioski |
| Kopie i trwałe usunięcie | Tak | Osobne uprawnienie do kopii | Nie |
| Zdjęcia | Według zakresu | Według zakresu | Własne zgłoszenia |

P: nie można nadać uprawnień wykraczających poza delegującego; przywileje właściciela zastrzeżone. Widoczność rodzeństwa: brak / wybrane agregaty (np. saldo i zarobki) / szczegółowa historia tylko po jawnej konfiguracji; nie ujawniać opisów prywatnych, zdjęć ani danych pożyczkowych automatycznie. Zadania: niedostępne bez nazwiska albo nazwa wykonawcy według polityki. Odrębne projekcje danych, bo reguły Firestore nie ukrywają pojedynczych pól dokumentu. Funkcje dziecka: flagi rodzinne i wyjątki indywidualne; wyłączenie nie usuwa historii ani obowiązku spłaty istniejącej pożyczki. P: nowe wnioski blokowane, oczekujące rozpatrywane albo jawnie anulowane zgodnie z polityką; brak cichej utraty rezerwacji.

## UC-FAMILY-001 — instalacja i utworzenie rodziny
Aktor: pierwszy rodzic. Warunek: podpisany APK, dostęp do internetu. Instalacja ze świadomie wybranego zaufanego źródła; aktualizacja tym samym identyfikatorem i kluczem podpisu (P). Pierwszy ekran: rodzic / dziecko. Rodzic wybiera utwórz rodzinę albo dołącz. Loguje się Google lub nazwą i hasłem. P: nazwa logowania odrębna od nazwy ekranowej; bezpieczne mapowanie nazwy na tożsamość techniczną oraz reset hasła wymagają prototypu; nie przechowywać haseł w Firestore. System tworzy rodzinę, właściciela i ustawienia atomowo. Rodzic ustawia PIN lub biometrię. Nieudana inicjalizacja pozostawia możliwość bezpiecznego ponowienia.

## UC-FAMILY-002 — zaproszenie i parowanie
Aktor: uprawniony dorosły, dziecko lub zaproszony dorosły. Rodzic tworzy profil (nazwa, opcjonalny awatar i rok urodzenia), określa rolę i uprawnienia. QR jest ważny 5 minut i można go anulować. System generuje losowy jednorazowy sekret, ręczny kod i równoważny QR (P: wystarczająca entropia, nie krótki przewidywalny PIN). Zaproszenie wskazuje rodzinę, profil i rolę. Dziecko wybiera ścieżkę dziecka, wpisuje nazwę i kod albo skanuje QR; dorosły dodatkowo uwierzytelnia własne konto. System sprawdza ważność, zgodność, odwołanie, status profilu oraz atomowo zużywa zaproszenie i wiąże urządzenie. Po restarcie przywraca powiązanie i automatycznie synchronizuje zmiany. Urządzenie dziecka nie udostępnia wyboru innej roli, ekranów ani operacji rodzica, także po restarcie i wejściu przez powiadomienie. Kod nie jest stałym hasłem. Błąd bez ujawniania istnienia profilu, bez częściowego członkostwa. P: unikalny identyfikator zaproszenia i chroniony sekret; prototyp ochrony przed zgadywaniem bez płatnej funkcji obowiązkowy.

## UC-FAMILY-003 — sesje i urządzenia
Dziecko po ponownym otwarciu zachowuje sesję; opcjonalny PIN/biometria. Rodzic odblokowuje aplikację PIN-em lub biometrią; opcjonalne ponowne potwierdzenie finansowe. P: klucze w Android Keystore, lokalny PIN chroniony i limit prób, biometria przez system, brak przechowywania hasła. Lokalna blokada nie zastępuje uwierzytelnienia i autoryzacji operacji w usłudze. Rodzic może dodać kolejne urządzenie dla istniejącego profilu, widzi listę urządzeń i odłącza wybrane. Identyfikator sesji musi być związany z rzeczywistą tożsamością techniczną; samo deviceId podane przez klienta nie wystarcza. Odłączenie blokuje przyszłe synchronizacje i zapisy, również wcześniej przygotowane offline. Nie obiecywać zdalnego skasowania danych urządzenia pozbawionego internetu. Wylogowanie usuwa lokalny cache i szkice (P: ostrzeżenie przed utratą szkiców). Drugie konto wymaga wylogowania; brak mieszania cache.

## UC-FAMILY-004 — delegowanie i konfiguracja
Właściciel wybiera dorosłego, zakres dzieci i uprawnienia. Zmiany wersjonowane i audytowane, obowiązują przy kolejnej operacji online. P: cofnięcie uprawnienia unieważnia oczekujące akceptacje tego aktora przed księgowaniem. Konfiguracja widoczności i flag dziecka działa po stronie danych. Dziecko widzi wyłącznie dozwolone funkcje i informacje. Nie nadaje sobie roli ani uprawnień przez zmianę klienta.

## UC-FAMILY-005 — podwójna akceptacja
U: opcjonalny próg finansowy, konfigurowalne uprawnienia. P: próg w najmniejszej jednostce waluty; kwota ściśle większa od progu wymaga dwóch różnych uprawnionych osób (nie urządzeń). Zakres: wymiana według kwoty walutowej, wpłata, wypłata, przelew, uruchomienie/spłata pożyczki, korekta według bezwzględnej wartości pieniężnej. Zwykła nagroda punktowa pozostaje w gestii jednego uprawnionego rodzica; automatyczne odsetki nie są ręcznym wnioskiem. Automatyczne potrącenia pożyczkowe wymagają uprzednio zatwierdzonej polityki/umowy; jej relacja z progiem do przeglądu.
1. System wyznacza wymaganą liczbę akceptacji oraz zapisuje wersję polityki i niezmienną treść wniosku.
2. Pierwsza akceptacja nie księguje operacji, rezerwacja trwa.
3. Druga osoba zatwierdza identyczną treść; system ponownie sprawdza uprawnienia obu osób, saldo i aktualne ograniczenia (P: zaostrzenie polityki nie może ominąć kontroli).
4. Atomowe księgowanie dokładnie raz; dla wypłaty dopiero po osobnym potwierdzeniu wydania gotówki.
Odrzucenie kończy wniosek i zwalnia rezerwację; zmiana kwoty/odbiorcy/warunków wymaga nowych akceptacji. Brak drugiej osoby = oczekiwanie, nie automatyczne obejście. P: nie zezwalać włączyć polityki bez dwóch uprawnionych dorosłych dla danego zakresu; utrata drugiego zatwierdzającego nie zwalnia z reguły. Zmiana progu i wyłączenie polityki audytowane; mechanizm zapobiegania obejściu przez właściciela do przeglądu.

## UC-FAMILY-006 — odzyskanie i przekazanie administracji
Odzyskanie konta Google przez dostawcę; dla nazwy/hasła odrębny bezpieczny reset (P, metoda otwarta). Właściciel wcześniej wskazuje uprawnionego zastępcę. P: zastępca może rozpocząć procedurę odzyskania, wymagającą silnego uwierzytelnienia, audytu, powiadomienia i ochrony przed przejęciem; dokładny dowód utraty dostępu i okres karencji niezatwierdzone. Normalny transfer: właściciel ponownie autoryzuje, wskazuje aktywnego rodzica, następca akceptuje; atomowa zamiana ownerId, bez okresu bez właściciela i bez utraty historii. P: dotychczasowy właściciel staje się rodzicem z jawnie ustalonymi uprawnieniami. Nie stosować transferu jako obejścia podwójnej akceptacji.

## UC-FAMILY-007 — dezaktywacja i usunięcie
Uprawniony rodzic dezaktywuje profil: blokada sesji, nowe działania niedostępne, historia i rachunki zachowane. P: przed dezaktywacją pokazać aktywne zadania, rezerwacje, wnioski i długi; rozwiązać je jawnie, nie usuwać salda. Reaktywacja tego samego profilu bez duplikacji rachunków. Trwałe usunięcie odrębną procedurą właściciela, ponowna autoryzacja, podgląd skutków, rozliczenie salda i pożyczek, usunięcie zdjęć, danych identyfikacyjnych, sesji i kopii zgodnie z polityką. P: minimalna pseudonimizowana historia integralności tylko gdy uzasadniona, nie obiecywać pełnego usunięcia przy pozostających kopiach; zasady retencji i prawa do danych do przeglądu.

## UC-FAMILY-008 — offline, kopie i zdjęcia
Offline: ostatnie dane z datą synchronizacji, lokalne szkice zgłoszeń; żadnego potwierdzonego startu wyłącznego, akceptacji, wymiany, parowania lub zmiany roli bez odpowiedzi usługi. Po połączeniu walidacja aktualnych uprawnień i konfliktów. Kopie automatyczne przy otwarciu przez uprawnionego rodzica i ręczne; U: szyfrowany wersjonowany ZIP/JSON i kontrola integralności (AR-27); P: deduplikacja według wersji danych, mechanizm spójnego eksportu, data i suma kontrolna. Błąd nie blokuje aplikacji, pokazuje status. Odtworzenie po autoryzacji, weryfikacji rodziny, wersji i integralności; nie nadpisywać nowszej księgi bez procedury odzyskania. Zdjęcia w prywatnym Drive, Firestore tylko identyfikator i metadane. Retencja konfigurowalna; P: od zatwierdzenia/odrzucenia końcowego, wstrzymanie usuwania dla otwartych zgłoszeń, usuwanie przy synchronizacji uprawnionego rodzica i oznaczenie niedostępności zdjęcia bez kasowania historii. Dokładna automatyzacja i uprawnienia Drive wymagają prototypu.

## Dane logiczne (P)
Family(id,ownerId,policyVersion,timezone,currency); Member(id,familyId,role,displayName,birthYear?,avatarRef?,status); PermissionGrant(memberId,scope,capability,version); ChildPolicy(memberId,visibility,featureFlags); Invitation(id,familyId,memberId,role,secretProof,expiresAt,status); DeviceSession(id,memberId,authBinding,issuedAt,revokedAt); ApprovalPolicy(version,thresholdMinor,scope); Approval(requestId,actorId,requestVersion,policyVersion,at); Transfer(ownerId,successorId,status); BackupManifest(familyId,schemaVersion,revision,checksum,createdAt); Attachment(fileId,ownerId,accessScope,retentionUntil,status). Wszystkie powiązania ograniczone do familyId. Model logiczny, nie gotowy schemat Firebase.

## Kryteria akceptacji
Szczegółowe testy w [12-testing.md](12-testing.md). Blokery: logowanie nazwą na bezpłatnej usłudze, odzyskanie bez przejęcia, niezależne sesje i odwołanie, prywatny Drive i kopie, podwójna akceptacja oraz egzekwowanie reguł bez płatnego backendu. Nie implementować pozornego zabezpieczenia wyłącznie w UI.

## Własność infrastruktury (U)
DEC-027: osobna baza na koncie głównego rodzica; brak centralnego rejestru. Utworzenie rodziny i parowanie wymagają identyfikacji własnego projektu, G14. Transfer właściciela TEG i transfer infrastruktury to odrębne operacje; procedura P. Nie zakładać że rola TEG nadaje prawa Google Cloud/Drive. Własny OAuth użytkownika plików (AR-21).

## Aktualizacja normatywna — ankieta nr 6 (U)
BR6-01–07,58–65,78–80,83–86: istniejące wnioski rozpatrywane indywidualnie po wyłączeniu funkcji; zobowiązania nadal obsługiwane. Zgody konfigurowalne per typ operacji, brak drugiej osoby nie znosi wymogu; zmiana treści zeruje zgody, cofnięcie praw unieważnia zgodę przed finalizacją. Opcjonalny próg dzienny. Projektowe limity 10 dzieci, 6 dorosłych, 5 aktywnych urządzeń/profil. Awaryjne odzyskanie 72 h; transfer infrastruktury osobno. Szczegóły w 31.
W razie rozbieżności z wcześniejszym zapisem P lub starszym U obowiązuje dokładny zapis [30-survey-6.md](30-survey-6.md), rozwinięcie [31-business-spec.md](31-business-spec.md) i [32-financial-algorithms.md](32-financial-algorithms.md). Nierozstrzygnięte szczegóły pozostają P według 29. Nie oznacza wdrożenia ani wyniku testu.
