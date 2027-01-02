# Kontynuacja GO-DEV

C19. Przejście przez interfejs kreatora oraz pobranie danych, zmian i konfliktów na emulatorach PASS. Wdrożono reguły Spark dla family/current, nie wprowadzono przykładowej rodziny do projektu. Przygotować APK 0.10.

C18. Kreator internetowy i jawne podłączenie rodziny z 0.9 gotowe do prób integracyjnych. Zweryfikować nową wersję przed wydaniem APK.

C17. Dane family/current w jednym projekcie, próba Android z emulatorami PASS. Następny krok to podłączenie kreatora.

C16. Automatyczne utworzenie danych jednej rodziny w kreatorze w zatwierdzonym projekcie. Testy reguł PASS. AR-09, tworzenie nowych projektów i rozliczenia poza zakresem próby.

Aplikacja f618391. Końcowa regresja 29 JVM, 108 Android debug i 4 Android family PASS. Stan pracy na dev/functional-mvp wskazuje HEAD. Następna weryfikacja według TESTY_QR.md.

C14. Wersja rodzic i dziecko z finansami. Wymiana, wpłata, wypłata i historia ostatnich 30 wniosków tych typów w projekcji. Rozliczenia i kursy sprawdza istniejąca domena. Kolejne próby trwałości i izolacji ekranu.

## C15 • checkpoint testów fizycznych

DEC-034, 038–041. Wykonaj git fetch i sprawdź HEAD gałęzi dev/functional-mvp, bez scalania z main. [Stan](IMPLEMENTATION_STATUS.md), [próby](TESTY_QR.md), [wyniki](TEST_RESULTS.md). TEG-0.9.0-dev-10-8C800873.apk poza Git na pulpicie. Osobna instalacja. Hasło zaszyfrowane w Windows. Jeden projekt Spark zatwierdzony tylko dla fikcyjnych danych, żadnych nowych zasobów ani billing.

1. Zmierzyć rzeczywisty czas parowania na telefonach i sprawdzić różne sieci, odłączenie, ponowienie po przerwaniu i dostęp rodzeństwa. Sprawdzić przebieg w aplikacji rodzica od formularza hasła po zakończenie udostępniania.
2. Przed kolejnym wydaniem zmierzyć zużycie odczytów, ograniczyć odpytywanie i sprawdzić przerwanie synchronizacji przy niepewnym wyniku. Nie polegać na zegarze telefonu przy przyznawaniu dostępu.
3. Dokończyć zakres ról, pozostałe działania dziecka, załączniki oraz pracę poza pierwszym planem. AR-09 wymaga rozwiązania automatycznej konfiguracji Authentication na bezpłatnym planie. Zgoda Google wyłącznie w kreatorze rodziny. Zmiany nawigacji po testach rodziny.

Do odtworzenia kompilacji internetowej w Gradle 8.10.2 przekaż właściwość tegSparkClient ze ścieżką do pliku android-client.txt poza Git. Bez niej family używa emulatorów. Testy Android family wymagają -PtegDeviceTests, testy Spark wymagają osobnego odizolowanego AVD z fikcyjną tożsamością. Nie przekazuj hasła w argumentach ani logach.

## Ostatni pakiet lokalny

TEG 0.8.0-dev (9), lokalna beta rodzica do odbioru. [Instrukcja](TESTY_TELEFON.md) i [lista 20 scenariuszy](BETA_PARENT.md). Regresja 134/134 PASS (26 JVM, 108 Android API 36, w tym 17 NavigationTest i 10 ProfileRemovalTest). SQLite v24. Aktualizacja z 0.7.0 z istniejącą rodziną lokalną i starszą bazą demo PASS. Brak wejścia do demo. Przełączanie profili w rodzinie lokalnej zachowane. Usuwanie wyłącznie nieaktywnych profili bez historii wymaga potwierdzenia blokadą telefonu. Fizyczna próba 0.8.0 i odbiór właściciela NOT RUN. Lokalny pakiet poza Git `android/physical/TEG-0.8.0-dev-9-A255599A.apk`.

## Poprzednia beta

Etap B, 0.7.0-dev (8), kod 25e520d. Regresja 119/119 PASS (22 JVM i 97 Android API 36, w tym 16 prób NavigationTest). Pakiet lokalny `android/physical/TEG-0.7.0-dev-8-4EFB4F82.apk`. Aktualizacja z 0.6.0-dev (7) na API 36 przez adb install -r PASS. Profil Alfa, źródło wpłaty, saldo 60 zł, zgłoszone zadanie i komentarz pozostały w bazie. SQLite v23, 32 tabele łącznie z systemowymi, integrity_check ok, identyczny SHA-256 zrzutu SQL przed i po uruchomieniu. Podgląd PL na API 36 obejmował Start rodzica w jasnym motywie i Start dziecka przy szerokości 320 dp, tekście 200% i ciemnym motywie. Test automatyczny potwierdził zmianę kolorów ikon pasków systemu i ustawienia po restarcie. Właściciel zainstalował 0.6.0 i na razie nie zgłosił błędów. Próba fizyczna 0.7.0 NOT RUN. Przyjęcie bety potwierdza DEC-037. Udokumentowane pełne próby ręczne 0/20.

## Historia prób

- Po 74b5f6f test szybkiego przejścia do Banku zatrzymał się na wyborze profilu (Android 96/97). Karta odczytuje aktualny wybór przy kliknięciu. Testy czekają na przerysowanie i sprawdzają profil na ekranie rachunku.

- Druga pełna seria 96/97 Android. Scenariusz dwóch pakietów zweryfikowany oddzielnie 1/1 po dodaniu kontroli zapisanych kursów, podglądu i zapisanych kwot.

- Pierwsza pełna regresja 0.7.0-dev po 45fde94. JVM 22/22, Android 95/97. Testy odznaki i wpłaty na cel nie odnalazły przycisków po zmianie widoku. Dodano sprawdzenie widoczności, synchronizację przewijania i weryfikację stanu pośredniego w SQLite. Powtórzenie tych dwóch prób 2/2 PASS na API 36. Pełny wynik po powtórzeniu podano wyżej.

- Kreator, profile i walidacja. Wyszukiwanie stref, podpowiedzi, ostrzeżenie przed dezaktywacją, stronicowanie historii wykonań i zamkniętych wniosków. ProfileTest, FamilySetupTest i cztery przepływy UI 7/7 PASS.

- Raporty i historia. 22/22 JVM i 7/7 Android PASS. Wykres według dat efektywnych, tabela sald, grupowanie przelewów i korekt, test 5000 dni. Limit widocznych wierszy nie skraca eksportu.

- FR-UI-25. Podsumowania decyzji i potwierdzanie przekazania gotówki. Początkowo 5/6 UI, następnie 2/2 PASS na API 36 z kontrolą alokacji, postępu 50%, wycofania przed wydaniem i bezpośredniej wpłaty. Pełna regresja przed spakowaniem.

- 0.7.0-dev. Start rodzica i dziecka, salda oraz wskaźnik celu. 19/19 JVM i 6/6 testów Android (GoalsTest i trzy scenariusze NavigationTest) na API 36 PASS. Poniżej poprzedni pełny przebieg.

- Etap B, prace nad 0.7.0-dev (8) od c116186. Właściciel potwierdził instalację 0.6.0 na telefonie, na razie bez zgłoszonych błędów. Odbiór 20 scenariuszy pozostaje otwarty. Zakres obejmuje Start, Bank, postęp celów i raporty. Zachować schemat SQLite v23 i podpis debug.

- 0.6.0-dev (7) gotowa do prób na telefonie. Kod b8726f6, regresja offline 112/112 PASS. Lokalny pakiet `android/physical/TEG-0.6.0-dev-7-3FE06DBF.apk`. Odbiór właściciela 0/20 i telefon NOT RUN.

- Po próbie z wieloma sprawami usunięto identyfikator szczegółów z klucza stanu kolejki. NavigationTest z oczekującym zadaniem i wpłatami dwojga dzieci 2/2 PASS.

- 0.6.0-dev (7). Rozróżniono wpłatę bezpośrednią i potwierdzanie zgłoszenia dziecka. Przy powrocie do kolejki pozostają filtry. Raport rodzinny ze Startu nie wymusza wyboru pierwszego dziecka. GoalsTest i dwie próby UI 5/5 PASS.

- 0.6.0-dev, pierwszy pełny przebieg 111/111. Nagłówek i karty Start sprawdzone w PL, szerokość 320 dp, tekst 200%, motyw ciemny.

- Próba wymiany od ustawienia obu kursów po anulowanie drugiej rezerwacji oraz przegląd dowodów dla 20 scenariuszy.

- Nawigacja według roli, Start z kolejką i raportem, wybór motywu oraz wyszukiwanie w zadaniach i historii banku. Kopie i strefa w Więcej.

- FR-UI-20/21. Model wspólnej kolejki z filtrami, oddzielnym statusem wydania i weryfikacją roli właściciela.

- DEC-036. Komentarze i uzasadnienia są zachowane bez automatycznego usuwania. Historia rozróżnia autora.

- 0.5.0-dev (6), 105/105 PASS. Próby aktualizacji v22 → v23, odtworzenia archiwum, zapisu raportów i dostawy alertu na emulatorze API 36 PASS. Moduły 7a5932c, 30b1465 i 707389d. Szczegóły w TEST_RESULTS.md.

- SQLite v23 i M2-04. Osobne ustawienia, historia 90 dni z dziennika, stan przeczytania, cisza i ponowne sprawdzenie decyzji. Zachowano odczyt archiwów v22.

- Raporty dziecka i rodziny z wyborem dat, porównaniem profili, wykresem i lokalnym eksportem CSV/PDF. Próbę wyboru folderu wykonać na telefonie.

- R06 i BR6-66–70. Obliczenia raportów z dat efektywnych i zdarzeń wykonania, bez zmiany księgi.

- 0.4.0-dev (5) 94/94 PASS. Aktualizacja z 0.3.1-dev, SQLite v20 → v22 PASS. Na telefonie sprawdzić systemowy wybór zdjęcia i próbę odtworzenia według TESTY_TELEFON.md.

- SQLite v22 od 99eaba6. Kopie lokalne z panelu rodzica. ZIP/JSON bez obrazów, AES-256-GCM, próbne odtworzenie do pustej bazy bez nadpisania aktywnej księgi. Klucz tylko dla tej instalacji.

- Podgląd zdjęcia przy ocenie, wersje w historii, wybór trybu i limitu w katalogu, ustawienia retencji. Wybór pliku z systemowego okna pozostaje do próby ręcznej.

- SQLite v21 od a686cc4 i 6e9ff77, FR-TASK-05, AR-24/25 i R04-01/02. Szkic zdjęcia, walidacja zgłoszenia i retencja po decyzji. Bez Drive.

- APK 0.6.0-dev (7) do prób lokalnych. [Instrukcja](TESTY_TELEFON.md) i [wyniki](TEST_RESULTS.md). Sprawdzono aktualizacje 0.2.0-dev → 0.3.0-dev → 0.3.1-dev na API 36. Zachować APK i podpis. Telefon fizyczny NOT RUN.
- M2-01–03 od 0bb38d2 i 82e42eb. SQLite v16 obsługuje katalog, stawki, limity, wykonania, kolejkę, komentarz i historię. Od 08bc21d SQLite v19 stosuje BR6-55/56, maksymalnie 7 dni aktywnego czasu i limity 2000/1000 znaków po NFC.
- M4-02 od 5568f25, d2baca1 i dc4af0c. SQLite v17–18 dodaje XP, poziomy, premie i odznaki z osobnym zatwierdzaniem punktów.
- FR-TASK-08, BR6-18 od 9db519a. SQLite v20 zachowuje wersje propozycji i decyzji. Uzgodnione zadanie jest dostępne dla autora do pierwszego zatwierdzonego wykonania. Sprawdzić tę interpretację podczas odbioru.

- R01-01–08 — SQLite v15 dodaje opcjonalny próg dzienny dziecka dla wybranych typów, dostępny w ustawieniach zgód. Na testach sprawdź próg 200, wpłatę 140 i wypłatę 80, drugą zgodę oraz osobne środki rodzeństwa.

- FR-BANK-06 — SQLite v13 od c80cb44 obejmuje korekty wpłat, wypłat, wymiany i przelewów. SQLite v14 od a431573 dodaje korekty pożyczek i spłat. Formularz od 2fa65ca. W Finansach rodzica w Historii operacji wybierz Skoryguj, podaj kwotę i uzasadnienie, zatwierdź we Wnioskach. Próba 60 − 20 daje 40.

- FR-BANK-05 — księga przelewów od 1f95309 w SQLite v12, BR6-01/45/46. W Finansach nadawcy rodzic włącza przelewy. Na koncie z fikcyjnym saldem 60 dziecko wybiera drugie aktywne dziecko i wnioskuje o 50. Po zatwierdzeniu przez rodzica przy zerowym saldzie początkowym odbiorcy oczekiwane salda to 10 i 50. Obie historie mają ten sam numer przelewu i przeciwne znaki. Wyłączenie funkcji blokuje nowe wnioski. Dezaktywacja odbiorcy anuluje oczekujące przelewy do niego.

- M3-05 — pożyczki w SQLite v11, FR-LOAN-01–03 i R09. Obliczenia aceacdc, obsługa wniosków 0d7ac36 i potrącenia f0929c4. Panel rodzica i dziecka jest dostępny w Finansach.
- Próba na danych fikcyjnych. Włącz limit 600 dla dziecka i złóż wniosek o 600 z jego profilu. Jako rodzic zaproponuj 6 miesięcy przy 10% rocznie. Zaakceptuj warunki z profilu dziecka, zatwierdź jako rodzic, sprawdź harmonogram i zatwierdź spłatę 100 w dniu uruchomienia. Oczekiwany kapitał 500 i brak odsetek za ten dzień. Ewentualne progi zgód ustaw w Finansach.

- Kreator rodziny i oddzielna baza demo od 9f6f063. SQLite z datami i kapitalizacją od b1e2e1e, panel odsetek od 5a59a48. Starsze operacje bez dat tworzą saldo otwarcia.
- W widoku rodzica wybierz dziecko, Finanse, Stopy i kapitalizacja. Ustaw stopę rodzinną lub indywidualną. Zero wyłącza odsetki, przywrócenie dziedziczenia ponownie stosuje stopę rodzinną. Zmiany od jutra w potwierdzonej strefie.
- Wcześniejsze pakiety obejmują profile, zadania, zgody, wymianę, gotówkę i cele. Szczegóły w [stanie wdrożenia](IMPLEMENTATION_STATUS.md) i [wynikach](TEST_RESULTS.md).

## Kontrola

```powershell
git status -sb
git log -1 --oneline
pwsh -NoProfile -File scripts/test-local.ps1 -Offline
```

Wymagane są lokalne zależności i jeden pusty emulator do instrumentacji. Używać fikcyjnych danych. Czasy w testach finansowych pochodzą z wstrzykniętego zegara. Zegar systemowy wersji debug nie jest źródłem zaufanym.

## Dalsze prace

Dostępna aktualizacja z 0.7.0 do 0.8.0 i próba podstawowa według [TESTY_TELEFON.md](TESTY_TELEFON.md) na fizycznym telefonie z fikcyjną rodziną. Zarejestrować model, wersję systemu, język, wersję APK, kroki i wynik bez danych prywatnych. Sprawdzić TalkBack, duży tekst z klawiaturą ekranową, wybór zdjęć, WorkManager przy ograniczeniach baterii oraz długie raporty i systemowe okno eksportu. Pierwszą próbę rejestrować oddzielnie od odbioru 20 scenariuszy.

Od wersji v9 SQLite zawiera harmonogram stref. Na karcie Więcej właściciel może zmienić lub anulować plan.

W raportach rodzinnych eliminować przelewy wewnętrzne z sum zewnętrznych (BR6-69) i wyodrębnić korekty z odniesieniem do oryginału. Uzupełniać [listę odbiorową](BETA_PARENT.md) w każdym pakiecie. Integracja wznowiona według DEC-040. Zdalna autoryzacja, zaufany czas, G01–14, pełny odbiór AC i GO-RELEASE pozostają otwarte.
