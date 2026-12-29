# TEG — przekazanie projektu wizualnego
Status: szczegółowy projekt statyczny P, do przeglądu właściciela; nie implementacja, nie prototyp techniczny, nie dowód zaliczenia AC. Bazowe decyzje U: 260 odpowiedzi, DEC-027, BR6-88. Zachować niezależną bazę na koncie głównego rodzica, 0 zł infrastruktury. W razie konfliktu copy i reguły U obowiązuje reguła U.
## Zasoby marki
DEC-030 (U): ostateczne logo bez liścia na kominie, poprawione przez właściciela. Wszystkie 19 plików w [brand/assets/](brand/assets/), master rastrowy logo-master.png. Manifest SHA-256 aktualny po zmianie; 16 zmienionych plików, 3 niezmienione względem pierwotnego ZIP. Wzorzec rewizji 629bf3d. Poprzedni manifest zachowany w brand/SHA256SUMS-original.txt. Podgląd indeksowany jest wyłącznie referencją makiet; nie używać jako produkcyjnego mastera. Nie deklarować wektorowego mastera.
| Plik w brand/assets/ | Zastosowanie |
|---|---|
| logo-master.png | oryginalny PNG z alfa |
| logo-horizontal.png / symbol.png | kadrowanie logo / sygnetu |
| logo-on-light.png / logo-on-dark.png | prezentacja na jasnej płytce w obu motywach; zachowuje grafitowy napis |
| adaptive-foreground-432.png | przezroczysta warstwa pierwszoplanowa 432×432 px |
| adaptive-background-light-432.png / adaptive-background-dark-432.png | jednolite warstwy tła 432×432 |
| adaptive-preview-light-432.png / adaptive-preview-dark-432.png | złożone podglądy |
| launcher-48/72/96/144/192/512.png | rozmiary ikon statycznych |
| splash-light.png / splash-dark.png | plansze 1080×1920, nie implementacja systemowego splash |
| README.txt | instrukcja wykorzystania |
Warstwy adaptacyjne 108×108 dp, bez wypalonych masek; centralna bezpieczna strefa 66 dp. 432 px odpowiada 4×. Należy sprawdzić maski launcherów, czytelność w małej skali i kontrast. Monochromatyczna warstwa tematyczna nie została przygotowana; opcjonalny zakres do przeglądu. Android 12+ używa systemowego splash z ikoną; plansza pełnoekranowa to referencja marki, nie wymuszać opóźnienia uruchomienia. Źródła: https://developer.android.com/develop/ui/compose/system/icon_design_adaptive ; https://developer.android.com/develop/ui/views/launch/splash-screen .
## Makiety
110 widoków logicznych = 68 podstawowych + 42 stanów X. 220 wariantów. 8 plansz SVG w mockups/hifi/; wcześniejsze mockups/*.svg pozostają historią układów strukturalnych. Przykładowe dane są fikcyjne i niezależne, nie stanowią jednego przebiegu księgi ani testu.
| Kategoria | Widoki | Jasny | Ciemny |
|---|---:|---|---|
| COM | 16 | [SVG](mockups/hifi/com-light.svg) | [SVG](mockups/hifi/com-dark.svg) |
| C | 25 | [SVG](mockups/hifi/c-light.svg) | [SVG](mockups/hifi/c-dark.svg) |
| P | 27 | [SVG](mockups/hifi/p-light.svg) | [SVG](mockups/hifi/p-dark.svg) |
| X | 42 | [SVG](mockups/hifi/x-light.svg) | [SVG](mockups/hifi/x-dark.svg) |
## Reguły produkcyjnego odwzorowania
- Tokeny 17 są nadrzędne; dekoracyjna paleta logo nie zmienia semantycznych kolorów. Roboto/system, sp i dp; minimalny cel 48 dp; skala 100–200%, tekst, kontrast, TalkBack, bez płatnych fontów. Telefon pionowy; tablet >=600dp lista–szczegół; zachować przewijanie i działanie klawiatury.
- Widoki korzeniowe mają 5 zakładek; COM-14 jest współdzielonym widokiem, aktualne plansze rozdzielają etykiety wg roli. Dziecko: Rozwój; dorosły: Rodzina. Na P-03 etykieta dwóch decyzji oznacza dwie odrębne akcje lub wybór w dialogu, nigdy zbiorczą decyzję; kod nie może zgadywać znaczenia.
- Publiczne wejścia, odzyskanie sesji i systemowy splash bez nawigacji do prywatnych danych. Komunikaty X-05/06/07/21/39 nie oznaczają sukcesu. Operacje krytyczne online, retry po tym samym identyfikatorze, potwierdzenia indywidualne, brak ujemnego salda, fizyczne wydanie gotówki przed potwierdzeniem.
- Makiety są statycznym projektem w wysokiej szczegółowości, nie działającymi formularzami i nie pełnym zestawem wszystkich kombinacji rozmiaru okna, tekstu, roli i statusu. Szczegóły OD-R, technicznego parowania, ACL i walidacji księgi po P0; nie odczytywać przykładowej ścieżki jako zatwierdzonego rozwiązania technicznego.
## Weryfikacja dokumentacyjna
Przed zapisem sprawdzono 110 unikalnych ID i wygenerowano obie wersje każdego widoku; generator nie wykazał przekroczenia pionowej strefy treści względem stopki. Potwierdzono obecność 8 plików SVG i podglądu PNG w drzewie Git po commitach 4cf189a i e8efa1c. Nie wykonano pełnego renderowanego przeglądu 220 widoków, pomiaru każdego tekstu i celu dotyku, testu TalkBack, skalowania i masek ani pełnego sprawdzenia na urządzeniu.
### Obliczony kontrast wybranych par (nie pełny audyt dostępności)
| Para | Kolory | Współczynnik |
|---|---|---:|
| jasny primary/onPrimary | #146B50 / #FFFFFF | 6.46:1 |
| ciemny primary/onPrimary | #78D9B3 / #103B2C | 7.35:1 |
| jasny container | #D1F3E4 / #12392D | 10.71:1 |
| ciemny container | #20523F / #D1F3E4 | 7.54:1 |
| jasny tekst/tło | #172822 / #F3F6F4 | 14.16:1 |
| ciemny tekst/tło | #E8F0EC / #111B20 | 15.07:1 |
| jasny pomocniczy/tło | #46574E / #F3F6F4 | 7.06:1 |
| ciemny pomocniczy/tło | #B9C9C0 / #111B20 | 10.14:1 |
| jasny błąd/tło | #A52A29 / #FBE9E7 | 6.04:1 |
| ciemny błąd/tło | #FFB4AB / #512B2B | 7.15:1 |
### Kryteria przeglądu przed M1-02/M5-01
Wczytać pełny master, obejrzeć wszystkie plansze, zatwierdzić copy i ikonografię, usunąć uproszczenia roli i akcji, sprawdzić wszystkie stany z 07/20, skalę i urządzenia, tryb offline, dialogi i klawiaturę. Kontrola AC-UI-01–24 oraz AC-BR6-42 nadal NOT RUN; G01–14 NOT RUN. Nie oznaczać statycznych obliczeń kontrastu jako wyniku testów aplikacji. Bez GO i jawnego polecenia żadnej implementacji.

## Stan po audycie SRS
COM-14 ma dwa konteksty nawigacyjne w ramach jednego logicznego ID (19-navigation.md). Osobne warianty zapisano. Do odbioru nadal wymagane sprawdzenie dostępności, pełne przejrzenie plansz i akceptacja układów. Nie oznaczać AUD-22/23 jako zamknięte.

## Aktualizacja odbioru
COM-14 rozdzielony w commit a6edfa5: dziecko na planszach com-*, rodzic na com-14-parent-*. 220 bazowych wariantów + 2 dodatkowe role = 222 reprezentacje, 110 ID. Manifest SHA256 pełnych zasobów w brand/SHA256SUMS.txt, pierwotny ZIP sprawdzony; aktualny pakiet właściciela jest już w Git. Raport 39-visual-review.md; pełny renderowany odbiór otwarty.

## DEC-030
Wszystkie 10 aktualnych SVG hifi otrzymało nowy podgląd w e0dced5. 222 reprezentacje 110 ID zachowane. Dostarczenie i akceptacja znaku zamknięte; pełny odbiór renderów i testy urządzeń pozostają otwarte.

## Kontrola stanów po DEC-030
Commit 3318a7b: P-03 odrębne akcje poprawki i odrzucenia; P-09/P-10/X-08 nieaktywne akcje przed zaznaczeniem potwierdzenia; P-16 pojedyncza zakładka Finanse z odpowiednią treścią; X-01 komunikat bez wewnętrznych identyfikatorów. 12 wariantów poprawionych. Ponownie odczytano wszystkie 10 aktualnych plansz, potwierdzono 222 reprezentacje i liczebności ID per plansza, brak trzech starych sformułowań. To kontrola statyczna SVG, nie pełne renderowanie. Środowisko lokalne nie może pobrać raw.githubusercontent.com (błąd DNS); dostępne narzędzie odczytu zwraca tekst, nie render. RC-04 pozostaje otwarty do przeglądu obrazów, pełnej kontroli tekstu/kontrastu i akceptacji układów. Testy aplikacji oraz G NOT RUN; nie uruchomiono P0 ani implementacji.

## Odbiór RC-04 — 2026-12-29
GitHub Actions [52611699295](https://github.com/TEBEstudio/TEG/actions/runs/52611699295), commit 890f973: SUCCESS, 222/222 PNG 360×952, 60 plansz zbiorczych, raport JSON, 0 błędów skryptu, 19/19 sum SHA-256, 8/8 badanych par tokenów >=4,5:1. Artefakt 18182619175 (283 pliki, SHA-256 909f7ccce794ec9aa7fc328dd77cdf8235fa016aecfb7e47044966c34b62e0ef; dostępność do 2027-01-05). Właściciel oświadczył: „nie wykrylem błędów na tym etapie”. Przyjęto odbiór statycznych polskich makiet bez uwag właściciela. RC-04 CLOSED w zakresie renderowania i akceptacji obecnych układów; nie oznacza pełnej kontroli kontrastu wszystkich tekstów ani wykonania AC. Wcześniejsze uwagi audytora: licznik powiadomień, zróżnicowanie ikon statusów, wskaźnik offline/ostatniej synchronizacji, drobny tekst i cele dotykowe — zachować jako obowiązkowe wymagania implementacyjne FR-UI/A11Y i weryfikować w M1-02/M5-01. DEC-032 zmienia domyślny język na angielski; obecne makiety są referencją pl, kompletne zasoby en/pl i test lokalizacji AC-UI-22 pozostają wymagane. Nie deklarować angielskich renderów ani pełnego przeglądu wszystkich PNG przez asystenta. Wszystkie 199 AC/G NOT RUN; brak P0, GO, implementacji i scalenia. Wcześniejsze wpisy o braku renderowania mają charakter historyczny.
