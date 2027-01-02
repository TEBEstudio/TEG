# Stan MVP

## 0.10.0-dev (11) • wspólne dane jednej rodziny próbnej

[Instrukcja 0.10](TESTY_QR.md). APK TEG-0.10.0-dev-11-30259487.apk w folderze TEG - testy 0.10.0 na pulpicie oraz w android/physical poza Git. Zgodny pakiet i certyfikat 0.9. Używać wyłącznie fikcyjnych danych.

Po uwierzytelnieniu testowego założyciela kreator sprawdza istniejącą rodzinę, zakłada dane w pustym projekcie i otwiera je po zwrotnym odczycie. W przypadku aktualizacji rodzic jawnie podłącza istniejącą rodzinę lokalną. Działa pobranie danych na pustej instalacji założyciela. Przy braku lokalnych zmian aplikacja pobiera nowszy stan. Przy konflikcie pozostawia obie wersje i zatrzymuje synchronizację. Zachowane granice dostępu dziecka. Zdjęcia, sekrety i lokalne kopie nie są przesyłane.

Próba nie tworzy nowego projektu ani nowej fizycznej instancji Firestore. Używa przygotowanego zgodnie z DEC-041 jednego projektu Spark. Wersja testowa ma ograniczony rozmiar danych, obsługuje jednego aktywnego założyciela i wymaga otwartej aplikacji do obsługi zgłoszeń. AR-09 i docelowa walidacja operacji finansowych przez usługę pozostają otwarte. Brak GO-RELEASE.

## Historia poprzednich prób

Pakiet do prób fizycznych 0.9.0-dev (10) gotowy na pulpicie. Checkpoint aplikacji f618391. 29 JVM, 108 Android lokalnie i 4 Android family PASS. Odbiór fizyczny i GO-RELEASE pozostają otwarte.

## 0.9.0-dev (10) • próba Android i Spark

[Instrukcja rodzinna](TESTY_QR.md). Oddzielna instalacja `pl.tebestudio.teg.familydev`, bez importowania rodziny z 0.8.0. Wyłącznie dane syntetyczne. Uwierzytelnienie testowego rodzica hasłem przed pierwszym zaproszeniem. Dziecko dołącza przez QR, bez wpisywania danych. Zaproszenie wygasa po 300 sekundach według usługi. Kod nie niesie uprawnień rodzica. Do 5 urządzeń na profil. Po odłączeniu odczyt i zapis są zabronione.

Rodzic jest źródłem danych i wykonuje operacje domenowe w SQLite. Na pierwszym planie publikuje stan dziecka i obsługuje kolejkę. Dziecko widzi własne zadania, saldo, środki dostępne, cele i ostatnie 30 wniosków wymiany, wpłaty i wypłaty. Może rozpocząć, zgłosić z komentarzem i anulować zadanie oraz wysłać te trzy rodzaje wniosków. Jeden oczekujący komunikat na urządzenie. Nie ma możliwości zatwierdzenia ani bezpośredniej zmiany salda. Potwierdzenia urządzeń oraz sesje nie trafiają do kopii rodziny.

Pozostają fizyczne próby aparatu i czasu, dostęp drugiego rodzica, pozostałe funkcje dziecka, załączniki, synchronizacja poza pierwszym planem i pomiar wykorzystania limitów. AR-09 otwarte. Włączenie logowania w projekcie próbnym wymagało autoryzowanego kroku w konsoli. Brak automatycznej obsługi osobnych projektów nowych rodzin. Bez GO-RELEASE.

## Historia do 0.8.0

DEC-040. Testowane funkcje 0.8.0 działają według właściciela. Wznowiono etap wielu użytkowników. Brak pełnego protokołu 20 prób.

TEG 0.8.0-dev (9), lokalna beta rodzica do odbioru. [Instrukcja](TESTY_TELEFON.md) i [lista 20 scenariuszy](BETA_PARENT.md). Regresja 134/134 PASS (26 JVM, 108 Android API 36, w tym 17 NavigationTest i 10 ProfileRemovalTest). SQLite v24. Aktualizacja z 0.7.0 z istniejącą rodziną lokalną i starszą bazą demo PASS. Brak wejścia do demo. Przełączanie profili w rodzinie lokalnej zachowane. Usuwanie wyłącznie nieaktywnych profili bez historii wymaga potwierdzenia blokadą telefonu. Fizyczna próba 0.8.0 i odbiór właściciela NOT RUN. Lokalny pakiet poza Git `android/physical/TEG-0.8.0-dev-9-A255599A.apk`.

DEC-038. B-01 dostęp do demonstracji usunięty. B-02 według DEC-039 tylko bez historii. SQLite v24. B-03 regresja i odbiór rozszerzonej bety. C6/C7 wyłącznie deweloperskie. Kamień milowy QR-01–03 przez Internet NOT RUN.

C6. [TEG Połączenia przez USB](TESTY_USB.md) archiwalna próba deweloperska. Oddzielny wariant Android z tymczasowym profilem Alfa. 15/15 grup emulatorów usług i 4/4 prób UI na dwóch AVD PASS. Brak synchronizacji zadań i sald z bety. Próba fizyczna pozostaje otwarta.

C5. Próba przywracania profilu w emulatorach zakończona. Właściciel odłącza wszystkie urządzenia, a podczas reaktywacji zwiększa numer generacji o jeden. Stary kod i odłączone UID pozostają bez dostępu. Rozwiązanie robocze, bez zmiany lokalnej bazy Android.

DEC-037. Przyjęto lokalną betę rodzica. Etap C, C4. Kotlin i emulatory Auth/Firestore współpracują w teście lokalnym. 26/26 testów JVM i 12/12 grup w emulatorach. Wersja 0.7.0 na telefon nadal bez połączeń. Instrukcja i granice dowodu w [firebase/local](firebase/local/README.md).

Postęp = odebrane etapy / 35. Odebrano lokalny fundament 1/35 (2,9%). Oddzielne prototypy nie stanowią odbioru aplikacji.

| Etap | Zakres | Odbiór |
|---|---|---|
| 1 | Fundament Android | PASS: debug APK, lint i start na API 36 |
| 2 | Motyw Material 3 | Systemowy, jasny, ciemny oraz zwiększony kontrast w debug. Odbiór wizualny NOT RUN |
| 3 | Logo | Zintegrowano launcher; odbiór wizualny NOT RUN |
| 4 | Zasoby EN/PL | Częściowo w debug; pełny odbiór NOT RUN |
| 5 | Nawigacja | Pięć kart zależnych od roli, powrót i skrzynka w debug. TalkBack i pełny odbiór NOT RUN |
| 6 | Konfiguracja projektu rodziny | Lokalny kreator, waluta i strefa w debug. Integracja odroczona |
| 7 | Izolacja rodzin G14 | NOT RUN |
| 8 | Logowanie rodzica | NOT RUN |
| 9 | Parowanie dziecka | C1–C6, lokalna próba kodu Kotlin i emulatorów PASS. Telefony, skaner i G02 otwarte |
| 10 | Panel rodzica | Przegląd profili, wspólna kolejka z filtrami i pojedyncze decyzje w debug. Pełny odbiór NOT RUN |
| 11 | Panel dziecka | Własne salda, aktywne zadanie, cele i raport w debug. Pełny odbiór NOT RUN |
| 12 | Członkowie rodziny | Profile lokalne, edycja, dezaktywacja, usuwanie bez historii i aktualizacja kopii w debug. Pełny odbiór NOT RUN |
| 13 | Katalog zadań | Zadania rodzinne, stawki indywidualne, limity, wyłączność i osobne propozycje dziecka. Pełny odbiór NOT RUN |
| 14 | Start zadania | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 15 | Realizacja i zakończenie | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 16 | Zatwierdzanie | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 17 | Odrzucenie i poprawa | Regresja debug PASS. Pełny odbiór NOT RUN |
| 18 | Konto punktowe | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 19 | Konto pieniężne | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 20 | Wymiana punktów | Kurs rodzinny i wyjątek, pełne pakiety, rezerwacja, migawka i decyzje w debug. Pełny odbiór NOT RUN |
| 21 | Wpłaty | Gotówka w debug. Pełny odbiór NOT RUN |
| 22 | Wypłaty | Rezerwacja, zgoda, wydanie w debug. Pełny odbiór NOT RUN |
| 23 | Historia | Scenariusz syntetyczny PASS; pełny odbiór NOT RUN |
| 24 | Odsetki | Obliczenia JVM i kapitalizacja SQLite PASS. Odbiór właściciela NOT RUN |
| 25 | Pożyczki | Obliczenia JVM, ręczne spłaty i potrącenia SQLite PASS. Pełny odbiór NOT RUN |
| 26 | Cele oszczędnościowe | Dwa tryby, alokacje, zwolnienie, zakup i archiwizacja w debug. Pełny odbiór NOT RUN |
| 27 | XP i poziomy | Opcjonalne XP, progi i nazwy, informacja o zmianie. GrowthTest PASS na API 36, odbiór NOT RUN |
| 28 | Osiągnięcia | Osiem kryteriów R07, rozdzielenie punktów od zdobycia, flaga przeglądu. Testy SQLite PASS na API 36, odbiór NOT RUN |
| 29 | Zdjęcia | Lokalny szkic, kompresja, tryby, limit i retencja SQLite v21. WorkTest PASS, Drive i odbiór NOT RUN |
| 30 | Komentarze | DEC-036. Historia bez automatycznego usuwania. Odrębne wpisy dziecka i rodzica. Pełny odbiór NOT RUN |
| 31 | Kopie zapasowe | Zapis i odtworzenie do pustej bazy w debug, BackupTest PASS. Odzyskanie poza instalacją i odbiór NOT RUN |
| 32 | Statystyki i raporty | Widok osoby i rodziny, porównanie bez rankingu, wykres i podgląd eksportu. ReportTest i próba UI PASS. Odbiór NOT RUN |
| 33 | Powiadomienia | Skrzynka, ustawienia, retencja, WorkManager w debug. InboxTest i próba UI PASS. Odbiór NOT RUN |
| 34 | Integracja i regresja | Lokalnie 119/119 testów, zdalna integracja i pełny odbiór NOT RUN |
| 35 | APK i odbiór | Debug 0.7.0-dev (8), instalacja i aktualizacja na API 36 PASS. Telefon i pełny odbiór NOT RUN |
Etap 2/35 pozostaje otwarty w formalnej kolejności odbioru. Równolegle wdrożono część zakresu etapów 2–33 i wykonano próby z etapów 34–35. Warianty systemowe jasny/ciemny uruchomione. Ikona adaptacyjna i logo ekranowe pochodzą z pakietu DEC-030. Odbiór wizualny nadal otwarty.

## Pierwsze próby na telefonie

Etap B, 0.7.0-dev (8), kod 25e520d. Regresja 119/119 PASS (22 JVM i 97 Android API 36, w tym 16 prób NavigationTest). Pakiet lokalny `android/physical/TEG-0.7.0-dev-8-4EFB4F82.apk`. Aktualizacja z 0.6.0-dev (7) na API 36 przez adb install -r PASS. Profil Alfa, źródło wpłaty, saldo 60 zł, zgłoszone zadanie i komentarz pozostały w bazie. SQLite v23, 32 tabele łącznie z systemowymi, integrity_check ok, identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Podgląd PL na API 36 obejmował Start rodzica w jasnym motywie i Start dziecka przy szerokości 320 dp, tekście 200% i ciemnym motywie. Test automatyczny potwierdził zmianę kolorów ikon pasków systemu i ustawienia po restarcie. Właściciel zainstalował 0.6.0 i na razie nie zgłosił błędów. Próba fizyczna 0.7.0 NOT RUN. Odbiór właściciela 0/20.

Nowy Start i salda, potwierdzanie operacji, postęp celów, wykres salda dziennego z tabelą, walidacja profilu i krótsze listy historii. Reguły rozrachunków i schemat v23 bez zmian.

Aktualizacja 0.5.0-dev (6) → 0.6.0-dev (7) na API 36 przez `adb install -r` PASS. SQLite v23, 32 tabele łącznie z systemowymi, `integrity_check` ok i identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Po restarcie i przełączeniu na PL otwarto z kolejki zadanie z komentarzem dziecka.

Aktualizacja z 0.4.0-dev do 0.5.0-dev na API 36 zachowała dane wszystkich 28 wcześniejszych tabel SQLite v22 → v23. Próba zapisu CSV/PDF oraz dostawy jednego prywatnego powiadomienia na emulatorze PASS. Próby fizyczne nadal NOT RUN.

Aktualizacja z 0.3.1-dev do 0.4.0-dev na API 36 przeszła z zachowaniem danych wszystkich 25 wcześniejszych tabel SQLite v20 → v22. Próba odtworzenia lokalnego w oddzielnej bazie PASS. Wybór pliku przez system Android NOT RUN.

Lokalny APK 0.7.0-dev (8) jest przygotowany do prób na danych syntetycznych. [Instrukcja](TESTY_TELEFON.md) i [wyniki](TEST_RESULTS.md). Przeszło 22 testy JVM i 97 Android API 36. Sprawdzono aktualizacje z 0.1-dev do 0.2.0-dev (SQLite v12 → v15), a następnie z 0.2.0-dev przez 0.3.0-dev do 0.3.1-dev (v15 → v20). Telefon fizyczny 0.7.0 NOT RUN. Odbiór właściciela 0/20.


GO-DEV zatwierdzony (DEC-034). Etapy i wyniki odbiorów bez zmian; GO-RELEASE nadal otwarty. Brak zamkniętych G nie blokuje lokalnego MVP.
Etapy 13–18 częściowo: dwa syntetyczne zadania, jeden aktywny slot i jednokrotny zapis nagrody. Dwa testy JVM PASS. Odbiór etapów otwarty.
Etapy 10–11, 13–16, 18–20: zintegrowano lokalne panele debug, katalog, ocenę i jedną wymianę demonstracyjną. SQLite zapisuje zdarzenia transakcyjnie. Brak odbioru pełnego zakresu etapów.
API 36: instrumentacja rzeczywistej SQLite, retry startu, zatwierdzenia, wymiany i odtworzenie po zamknięciu PASS.
Etap 23: chronologiczna lista zaksięgowanych nagród i wymiany, najnowsza na górze. Kolejność oraz delty po ponownym otwarciu bazy sprawdzone na API 36.
Etap 17 częściowo: uzasadnienie, wielokrotny zwrot, wznowienie przy wolnym slocie, końcowe odrzucenie. Etap 13: edycja nazw i nagród przed startem. API 36 PASS.
FR-FAM-06, BR6-03–06, R01. Dwie syntetyczne tożsamości i próg pojedynczy per typ w debug. Opcjonalny próg dzienny i weryfikacja zdalna NOT RUN.
Etap 26, BR6-41–44 i R10-06–09. Przykłady izolacji alokacji, blokad i wypłat z celu PASS lokalnie.
Etapy 21–22 w debug. Wpłata po potwierdzeniu przyjęcia, wypłata po zatwierdzeniu i potwierdzeniu wydania. Brak automatycznej zmiany kwoty.

## Pakiet GO-DEV po c23aa7b
Wariant debug, SQLite v6. Profil dziecka (FR-FAM-04/21, BR6-78), progi indywidualnych operacji (FR-FAM-06), kursy i pełne pakiety z migawką (FR-EX-01–03, FR-UI-18, BR6-57), gotówka (FR-BANK-02/03) i cele (FR-GROW-01). Waluta rodziny testowej PLN. Uprawnienia i dane symulowane lokalnie. Brak trwałego usuwania profilu. Brak nowej infrastruktury i integracji z bankiem.
Regresja po dodaniu grup testowych PASS na API 36. 5 testów JVM i 17 Android, w tym przejście przez formularze dziecka. Pierwsze uruchomienie na dotychczasowym emulatorze nie zmieściło APK. Testy powtórzono na osobnym AVD z wolnym miejscem. Po błędzie wyszukiwania etykiety w teście nawigacji poprawiono przechodzenie po drzewie dostępności Compose i powtórzono zestaw. Lint bez błędów, 8 ostrzeżeń dotyczących wersji zależności i wtyczki, reguł kopii systemowych oraz zasobów ikony. Brak workflow CI Android dla tej gałęzi. Wyniki lokalne nie zmieniają formalnego licznika odbiorów.


## Zmiana kolejności DEC-035
Cel bieżący: Beta rodzica-założyciela na jednym urządzeniu. Wprowadzić osobny licznik odbioru funkcji właściciela na podstawie wymagań MVP; nie zmieniać licznika 35 etapów bez nowych dowodów. Połączenia innych urządzeń odroczone do jawnego odbioru bety. Wyniki dotychczasowe bez zmian.

Etapy 24–25 obejmują obliczenia ACT/ACT, miesięczne HALF_UP, harmonogram kapitału, rozliczenie reszty i podział spłaty. Po 0442fcc poprawiono zgodność z API 29 i sprawdzono pięć testów PeriodMath na JVM. SQLite v11 i ekrany debug obsługują limity, rezerwacje, warunki i zgody, harmonogram, spłaty częściowe i końcowe oraz zaległości. Korekty pozostają osobnym zakresem FR-BANK-06.

[Odbiór właściciela według DEC-035](BETA_PARENT.md) — 0/20 scenariuszy. Licznik 35 etapów bez zmian.

BR6-55/56. Lokalnie zweryfikowano granicę 604 800 sekund aktywnej pracy, odrzucenie dłuższego limitu, znaki spoza BMP w opisie i komentarzu oraz ponowienie po wygaśnięciu. Starszym wpisom bez czasu rozpoczęcia nie przypisujemy sztucznych dat.

Zakładka Rozwój obejmuje XP, premie, edycję i przyznawanie odznak oraz osobną decyzję o nagrodzie. W pierwszej regresji 0.3.0-dev przeszło 17 testów JVM i 66 Android API 36.

WorkPanel EN/PL udostępnia rodzicowi edytor katalogu i stawki dziecka, kolejkę oraz decyzje z powodem. Dziecko ma opcję pracy bez punktów po wyraźnej zgodzie, zgłoszenie z komentarzem, poprawki i wycofanie. Wspólna historia wybranego profilu przechowuje odcinki pracy i przyznane punkty.

FR-TASK-01–04/06–07, BR6-08–17, R02. SQLite v16 rozdziela definicję od przebiegu wykonania, obsługuje wspólne i indywidualne limity, rezerwacje, wyłączność i wiele odcinków pracy. WorkTest 4/4 na API 36 obejmuje też wyścig o zadanie i wycofanie księgowania po błędzie. Dowód częściowy.

SQLite v15 — próg dzienny dla dziecka w strefie rodziny, AC-R-01/02. Testy API 36 obejmują kwotę równą progowi, przekroczenie dla różnych typów, inny profil, zaostrzenie przed wydaniem, północ, złagodzenie i restart. Brak dowodu zaufanego czasu i tożsamości.

Ekrany korekt EN/PL. W historii rodzic widzi pozostałą kwotę, wpisuje powód i sprawdza skutki. Osobna decyzja we wnioskach. Regresja po dodaniu formularza 17/17 JVM, 52/52 Android API 36, w tym 4 przejścia po UI.

R10-04, SQLite v14. Testy spójności rat, podziału, ochrony rezerwacji i ponownego otwarcia spłaconego długu po restarcie przeszły na API 36.

FR-BANK-06, BR6-27/47/48, R10-01–03/05. Księga korekt gotówkowych, wymian i przelewów z ochroną celów. Pierwsze 4 przypadki CorrectionTest przeszły na emulatorze API 36. Jest to dowód częściowy.

FR-BANK-05, SQLite v12. Rezerwacja przelewu, zgody, pary zapisów i anulowanie po dezaktywacji przeszły 5 testów TransferTest na API 36. Raporty rodzinne i korekty wymagają osobnych dowodów.

Po 1f95309 ekrany EN/PL obsługują włączenie przelewów dla nadawcy, wybór odbiorcy, wniosek, decyzje i obie historie z numerem przelewu. Regresja 17/17 JVM, 44/44 Android API 36. Sprawdzono rzeczywiste przejście po UI oraz kapitalizację obu sald przed zaksięgowaniem przelewu na początku nowego miesiąca i odczyt po restarcie bazy. Nie sprawdzono aktualizacji z zainstalowanej wersji v11 na urządzeniu właściciela.

Regresja M3-05 na danych syntetycznych 2026-12-31. Po poprawie przewijania i odświeżania drzewa dostępności w testach przeszły oba scenariusze UI. Pełne wykonanie `pwsh -NoProfile -File scripts/test-local.ps1 -Offline` dało 17/17 JVM i 37/37 Android API 36, w tym 9 testów LoanLedgerTest. Instalacja i uruchomienie APK przeszły. Lint zgłosił 0 błędów i 8 ostrzeżeń. Przypomnienia widoczne w aplikacji, potrącenia rozliczane przy dostępie do konta. Brak testu urządzenia API 29 i zdalnej weryfikacji zgód.

### Kapitalizacja ACT/ACT
SQLite v9, BR6-26 i R08. Zmiana strefy od początku następnego miesiąca, anulowanie zmiany i zabezpieczenie przed powrotem do zamkniętego miesiąca. Regresja 13/13 JVM i 27/27 Android API 36. Nadal brak dowodu działania na urządzeniu API 29 i zaufanego zegara poza urządzeniem.

Panel Finanse pokazuje odsetki, daty wpisów, miesięczne salda i stopy. Rodzic ustawia zmianę od następnego dnia. Po poprawkach przewijania i lokalizowania pola w teście pełny zestaw przeszedł na API 36. Scenariusze automatyczne nie zmieniają licznika odbioru.

SQLite v8, historia stóp, daty i rozliczanie miesięcy. Zegar lokalny wyłącznie do symulacji. R08, BR6-19–25.

### Kreator rodziny
SQLite v7, nowa rodzina bez dzieci, osobna baza demo, cztery waluty i potwierdzenie strefy. Etap 6 częściowo sprawdzony.
