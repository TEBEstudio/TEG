# Makiety UX TEG — katalog i kontrakt (P)
Bazowa rewizja a6abab283ab8fd3ef5bea00b915a9c25965ca7aa. Wszystkie 68 widoków z 18 oraz 42 dodatkowych stanów/widoków X. 260 odpowiedzi U pozostaje nadrzędnych; układ i copy P do przeglądu. Statyczne plansze SVG, nie aplikacja ani prototyp techniczny. Każdy widok ma jasny i ciemny wariant. Przykładowe dane są syntetyczne. Zachować ostateczny znak DEC-030 bez liścia na kominie. Master: brand/assets/logo-master.png. Starsze plansze strukturalne zawierają typograficzny placeholder i pozostają historyczne; aktualne plansze hifi mają osadzony podgląd zatwierdzonego znaku. Nie używać podglądu jako mastera.
## Tokeny
Semantyczne tokeny 17-design-system.md mają pierwszeństwo nad dekoracyjną paletą ilustracji. Roboto/system, 16 dp marginesu, min. 48 dp dotyku, status tekst+ikona, oba motywy, 5 zakładek tylko po autoryzacji; tablet lista–szczegół >=600 dp. Brak maskotki. Nie wprowadzać nowych funkcji. Wypłata dopiero po fizycznym przekazaniu, brak zbiorczych akceptacji. Offline tylko szkice/odczyt. Własny projekt rodzica; G14 nadal NOT RUN.
## Plansze
- [COM · light](mockups/com-light.svg)
- [COM · dark](mockups/com-dark.svg)
- [C · light](mockups/c-light.svg)
- [C · dark](mockups/c-dark.svg)
- [P · light](mockups/p-light.svg)
- [P · dark](mockups/p-dark.svg)
- [X · light](mockups/x-light.svg)
- [X · dark](mockups/x-dark.svg)
## Dodatkowe widoki i stany
| ID | Nazwa | Dostęp | Wejście/powrót | Treść i warunek | Akcja | Źródło |
|---|---|---|---|---|---|---|
| X-01 | Konfiguracja własnej bazy | dorosły bez rodziny | COM-03 | Własny projekt rodzica; bez billing; sprawdzenie konfiguracji | Sprawdź konfigurację | G14 / BR6-83 |
| X-02 | Nie udało się połączyć z bazą | dorosły bez rodziny | X-01 | Brak dostępu lub błędna konfiguracja; bez tworzenia wspólnej bazy | Ponów sprawdzenie | G14 |
| X-03 | Kod wygasł lub jest nieprawidłowy | publiczny | COM-04 | Nie ujawniaj istnienia profilu; poproś o nowy kod | Wpisz nowy kod | G02 |
| X-04 | Dostęp cofnięty | sesja | COM-01 | Ukryj niedozwolone dane; odłączona sesja | Zaloguj / sparuj ponownie | G04 |
| X-05 | Brak połączenia | sesja | widok źródłowy | Ostatnia synchronizacja; odczyt i szkice; brak krytycznych zapisów | Spróbuj ponownie | FR-FAM-23 |
| X-06 | Wynik operacji nieznany | sesja | widok źródłowy | Nie ponawiaj z nowym identyfikatorem; sprawdź status istniejącej operacji | Sprawdź status | AR-32/37 |
| X-07 | Wyczerpany limit usługi | sesja | widok źródłowy | Zachowaj szkic; brak płatnego przejścia | Spróbuj później | NFR-COST-01 |
| X-08 | Limit nagród wykorzystany | dziecko | C-03 | 0 pkt; jawna zgoda na wykonanie bez nagrody | Wykonaj bez nagrody | BR6-15 |
| X-09 | Zadanie niedostępne | dziecko | C-02 | Inne aktywne zadanie lub blokada wyłączna; nie ujawniaj cudzych danych | Wróć do zadań | BR6-08/12 |
| X-10 | Zadanie do poprawy | dziecko | C-06 | Komentarz rodzica; poprzednie próby; zachowaj rezerwację | Wznów pracę | BR6-13/16 |
| X-11 | Zadanie wygasło | dziecko | C-06 | Historia, 0 pkt, zasoby zwolnione po potwierdzeniu online | Zobacz historię | BR6-14/17 |
| X-12 | Zmieniona propozycja | dziecko | C-07 | Stara i nowa stawka, wersja warunków | Akceptuję warunki | BR6-18 |
| X-13 | Oczekiwanie na drugą zgodę | dorosły uprawniony | P-08 | Jedna z dwóch zgód; nie wydawaj gotówki | Wróć do wniosku | BR6-03–07 |
| X-14 | Zgoda unieważniona | dorosły uprawniony | P-08 | Zmiana warunków lub praw; ponowna walidacja | Sprawdź aktualne warunki | BR6-05/06 |
| X-15 | Brak dostępnych środków | dziecko / dorosły | widok BANK | Saldo, rezerwacje i cele; brak ujemnego salda | Wróć do formularza | BR6-37/41/47 |
| X-16 | Korekta wstrzymana | finance.correct | P-12 | Powód, oryginał, niedobór; bez wpisu księgi | Zobacz szczegóły | BR6-47/48 |
| X-17 | Odbiorca nieaktywny | dziecko / dorosły | C-14 / P-08 | Wniosek anulowany; rezerwacja zwolniona | Wróć do historii | BR6-46 |
| X-18 | Zaległa rata | własne / delegacja | C-19 / P-14 | Kapitał, odsetki, wymagalne; tryb uzgodniony; częściowe potrącenie | Zobacz rozliczenie | BR6-35–37 |
| X-19 | Funkcja wyłączona | sesja | widok źródłowy | Nowe wnioski niedostępne; historia i długi nadal dostępne | Zobacz istniejące wnioski | BR6-01/02 |
| X-20 | Autoryzacja Google Drive | uprawniony użytkownik plików | P-23 / C-05 | Własne konto, minimalne prawa, brak publicznych linków | Połącz z Drive | AR-21–23 / G08 |
| X-21 | Nie udało się wysłać zdjęcia | dziecko | C-05 | Szkic zachowany; wymagane zdjęcie niepotwierdzone | Ponów wysyłkę | AR-26 |
| X-22 | Brak miejsca na Drive | uprawniony użytkownik | P-23 / C-05 | Nie kupuj miejsca; zachowaj szkic; stan ostatniej poprawnej kopii | Sprawdź miejsce | AR-29 |
| X-23 | Odzyskaj zaszyfrowaną kopię | właściciel / delegacja | P-23 | Wybór kopii, sekret poza urządzeniem; brak tylnej furtki | Zweryfikuj kopię | BR6-64/65 |
| X-24 | Kopia nieprawidłowa | właściciel / delegacja | X-23 | Błędny klucz, uszkodzenie lub starsza historia; brak nadpisania | Wybierz inną kopię | G09 |
| X-25 | Odzyskiwanie administracji | delegowany zastępca | P-21 | 72 h ochrony; audyt; nie oznacza automatycznego transferu | Zobacz status | BR6-86 |
| X-26 | Przekazanie infrastruktury | właściciel / następca | P-21 | Osobne potwierdzenie zasobów; rola TEG nie nadaje praw Google | Sprawdź przekazanie | BR6-85 |
| X-27 | Nie można usunąć profilu | właściciel | P-22 | Nierozliczone zobowiązania; historia księgi zachowana | Przejdź do rozliczeń | BR6-62 |
| X-28 | Likwidacja rodziny | właściciel | P-22 | Eksport opcjonalny; ponowna autoryzacja i jawne potwierdzenie | Przejdź do weryfikacji | BR6-63 |
| X-29 | Aktualizacja wymagana | sesja | COM-01 | Nie wykonuj niezgodnych operacji; podpis i wersja | Sprawdź wydanie | AR-45 |
| X-30 | Nieprawidłowy podpis APK | sesja | X-29 | Brak automatycznego zaufania; ochrona danych | Otwórz pomoc | BR6-89 |
| X-31 | Osiągnięcie do przeglądu | grow.configure | P-24 | Nie odbieraj punktów automatycznie; pokaż historię | Rozpatrz indywidualnie | BR6-77 |
| X-32 | Potwierdzenie operacji | sesja uprawniona | widok źródłowy | Kwota, jednostka, konsekwencje, zgody; autoryzacja gdy wymagana | Potwierdź | FR-UI-25 |
| X-33 | Brak uprawnień lub obiektu | sesja | COM-07 / widok źródłowy | Neutralny komunikat bez danych prywatnych | Wróć | AR-36 |
| X-34 | Niezapisany szkic | sesja | widok źródłowy | Zapis lokalny lub odrzucenie; brak skutku księgowego | Zachowaj szkic | FR-FAM-23 |
| X-35 | Ekran startowy | publiczny | COM-01 | Logo TEG, motyw systemowy; nie przedłużaj inicjalizacji | Kontynuacja automatyczna | FR-UI-04 |
| X-36 | Ponowna autoryzacja | sesja | widok źródłowy | Systemowe uwierzytelnienie; anulowanie nie wykonuje operacji | Uwierzytelnij | FR-FAM-16 |
| X-37 | Pusta lista | sesja | widok źródłowy | Nie ma danych w dozwolonym zakresie; brak sugestii ujawniających cudze dane | Wróć lub zmień filtry | FR-UI-12 |
| X-38 | Błąd formularza | sesja | widok źródłowy | Wskaż pola i dopuszczalne granice; zachowaj wprowadzone dane | Popraw dane | BR6-49–56 |
| X-39 | Przetwarzanie | sesja | widok źródłowy | Blokada wielokrotnego wysłania; brak sukcesu przed potwierdzeniem | Sprawdzanie… | AR-32/37 |
| X-40 | Operacja potwierdzona | sesja | widok źródłowy | Tekstowy wynik i historia; animacja opcjonalna | Gotowe | FR-UI-19 |
| X-41 | Dane nieaktualne | sesja | widok źródłowy | Ostatnia synchronizacja; ponowna walidacja; konflikt wersji | Odśwież dane | AR-32 |
| X-42 | Usunięty załącznik | sesja uprawniona | C-06 / P-03 | Retencja lub brak pliku; historia zadania bez zdjęcia | Wróć do szczegółów | BR6-58/59 |
## Reguły przepływu
COM-03 → X-01 → X-02 lub dalsze parowanie/autoryzacja po weryfikacji G14; COM-04 → X-03; nie pokazuj dolnej nawigacji przed sesją. C-03 → X-08/X-09 → C-04 tylko po potwierdzonym starcie; C-06 → X-10 → C-04; X-11 wraca do historii; C-07 → X-12 → C-03 po zaakceptowaniu wersji. P-08 → X-13/14, następnie dla wypłaty gotówki P-09 tylko po wymaganych zgodach; pozostałe typy do właściwej finalizacji według domeny; C-12/P-12 → X-15/16; C-13/C-14/P-08 → X-17; C-19/P-14 → X-18. Wyłączona funkcja → X-19 zachowuje istniejące wnioski. C-05/P-23 → X-20/21/22; P-23 → X-23/24; P-21 → X-25/26; P-22 → X-27/28. X-29/30 blokują niezgodną wersję, nie zastępują mechanizmu G11. X-32–42 to stany wspólne, modal lub osobny ekran zależnie od kontekstu. X-35 bez nawigacji. W każdym wejściu ponownie sprawdź rolę, sesję, zakres rodziny i flagę; odmowa → X-33. Cofnięcie dostępu → X-04. Nieznany wynik → X-06 z tym samym operationId. Brak sieci → X-05; limit → X-07; zachowanie szkicu → X-34. X-39 nie obiecuje sukcesu, X-40 dopiero po potwierdzeniu. X-41 konflikt nie nadpisuje danych. X-42 nie ujawnia prywatnych plików.
## Odbiór projektowy
Sprawdź wszystkie ID i dojścia; przejrzyj copy, kontrast, większy tekst, długie kwoty, tablet, klawiaturę, TalkBack na późniejszej implementacji. Stany X nie stanowią osobnych Activity ani dodatkowych funkcji. Szczegóły OD-R i kontrakty po P0 nie są rozstrzygnięte przez makiety. G01–14 NOT RUN, AC-UI i AC-BR6 NOT RUN. Nie implementować UI przed GO i zatwierdzeniem.

## Aktualizacja szczegółowa
Powyższe plansze są starszą wersją strukturalną. Aktualne 8 plansz w mockups/hifi/ zawierają 220 wariantów z indywidualnym copy i przykładowymi danymi. Osadzony jest pomniejszony podgląd rzeczywistego logo, nie sam napis i nie produkcyjny master. Aktualny manifest, ograniczenia i zasady odbioru w [35-visual-handoff.md](35-visual-handoff.md).

## Aktualizacja COM-14
Aktualne plansze hifi rozdzielają etykiety Rozwój/Rodzina zgodnie z rolą: dziecko w com-*, rodzic w com-14-parent-*. 110 ID, 222 reprezentacje (220 bazowych + 2). Raport 39.

## DEC-030
10 aktualnych SVG hifi z podglądem właściciela (e0dced5), 222 reprezentacje i 110 logicznych ID zachowane. Pełne zasoby w brand/assets/. Raport 39 i 36. Odbiór renderów pozostaje otwarty.
