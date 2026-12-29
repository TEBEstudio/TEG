# Design system TEG
U: hybrydowy styl, zieleń/grafit, Material Design 3, jasny/ciemny/systemowy, bez maskotki. Wszystkie konkretne tokeny poniżej P; logo zatwierdzone odrębnie w DEC-030.
## Logo (U, DEC-030)
Obowiązuje zatwierdzony przez właściciela znak bez liścia na kominie domku: dom, skarbonka, ręka z monetą, check, wykres wzrostu i wordmark TEG. Wzorzec rastrowy: [logo-master.png](brand/assets/logo-master.png). Pełny pakiet: brand/assets/; kontrola SHA-256: brand/SHA256SUMS.txt. Nie odtwarzać poprzedniej wersji z liściem. Podgląd brand/logo-preview-indexed.png służy wyłącznie do makiet. Zachować proporcje, kolorystykę i przezroczystość wzorca. Warstwy adaptacyjne dostarczone, maski i czytelność wymagają sprawdzenia na urządzeniu. Wektor i monochromatyczna warstwa tematyczna nie są dostarczone. Tokeny interfejsu bez zmian.
## Tokeny kolorów (P)
| Rola | Jasny | Ciemny |
|---|---|---|
| primary | #146B50 | #78D9B3 |
| onPrimary | #FFFFFF | #103B2C |
| primaryContainer | #D1F3E4 | #20523F |
| onPrimaryContainer | #12392D | #D1F3E4 |
| background | #F3F6F4 | #111B20 |
| surface | #FFFFFF | #1B282E |
| surfaceVariant | #E4ECE8 | #29373D |
| onSurface | #172822 | #E8F0EC |
| onSurfaceVariant | #46574E | #B9C9C0 |
| outline | #63756B | #93A69B |
| error | #A52A29 | #FFB4AB |
| onError | #FFFFFF | #690005 |
| successText | #146B50 | #78D9B3 |
| warningText | #8A4B08 | #FFD098 |
| infoText | #24569A | #ACC8FF |
| pointsAccent | #805B0E | #F2CC74 |
Nie używać koloru jako jedynego znacznika. Każda kombinacja tekst/tło i stan interakcji podlega pomiarowi kontrastu. Kolor dziecka jako obramowanie/oznaczenie obok nazwy, nie nadpisuje semantycznych tokenów ani koloru tekstu bez testu. Motyw systemowy reaguje na ustawienia urządzenia; ręczny wybór ma pierwszeństwo.
## Typografia i wymiary (P)
Systemowy font Android (bez zakupu fontów). Skala sp: display 32/40, headline 24/32, title 20/28, body 16/24, bodySmall 14/20, label 14/20, caption 12/16; zapis rozmiar/wysokość linii. Kwoty z cyframi tabelarycznymi, bez obcinania wartości i jednostek. Rozstaw dp: 4, 8, 12, 16, 24, 32; margines telefonu 16, tablet 24; promienie 8, 12, 16, 24; minimalny cel dotyku 48x48 dp. Ikony 24 dp, podpisy dostępności, spójny lokalny zestaw z licencją dopuszczającą użycie.
## Komponenty (P)
| ID | Komponent | Kontrakt |
|---|---|---|
| CMP-01 | AppBar | Tytuł, powrót, dzwonek i licznik dostępny dla TalkBack |
| CMP-02 | NavigationBar | 5 pozycji wg roli; ikona i podpis, zaznaczenie nie tylko kolorem |
| CMP-03 | BalanceCard | Kwota, jednostka, dostępne/zarezerwowane, aktualność |
| CMP-04 | TaskTile | Ikona, nazwa, punkty, dostępność z tekstem |
| CMP-05 | ActiveTaskPanel | Potwierdzony start, czas, zakończ/anuluj, stan offline |
| CMP-06 | RequestRow | Dziecko, typ, status, czas, kwota i liczba zgód |
| CMP-07 | StatusChip | Tekst+ikona, semantyka i kontrast |
| CMP-08 | GoalProgress | Kwota/cele, procent i tekstowy opis |
| CMP-09 | FormField | Etykieta, pomoc, walidacja, dostępny fokus |
| CMP-10 | ConfirmSheet | Podsumowanie, skutki, anuluj/potwierdź, wymagane uwierzytelnienie |
| CMP-11 | SyncBanner | Offline, ostatnia synchronizacja, błąd limitu |
| CMP-12 | Empty/ErrorPanel | Tekst przyczyny, ponowienie lub dozwolona akcja |
| CMP-13 | FilterBar | Wyszukiwanie, filtry, reset, liczba wyników |
| CMP-14 | AttachmentPreview | Prywatny podgląd, upload/progres/błąd/usunięty |
| CMP-15 | ChartWithTable | Wykres, jednostki, wartości tekstowe i tabela |
| CMP-16 | Avatar | Inicjały/wbudowana ikona, opcjonalny kolor, brak uploadu zdjęcia profilowego |
| CMP-17 | FeedbackBanner | Pochwała/uwaga, autor i czas zgodnie z uprawnieniami |
| CMP-18 | AchievementTile | Odznaka, warunek, status nagrody; XP oddzielnie |
| CMP-19 | MoneyInput | Jednostka i lokalny separator, walidacja najmniejszej jednostki |
| CMP-20 | PacketStepper | Całkowite pakiety, koszt, wynik, reszta, migawka wniosku |
Warianty każdego: domyślny, fokus, wciśnięty, nieaktywny, ładowanie/błąd jeśli właściwe; dostępny opis i obsługa klawiatury. Nie dodawać płatnych zależności. Animacje P: 150–250 ms przejścia, krótki sukces do 600 ms, redukcja ruchu i opcja wyłączenia. Brak migotania.
## Układy (P)
Telefon pionowy: jedna kolumna, 5 pozycji dolnych, przewijany content. Tablet: przy szerokości dostępnej >= 600 dp dwie kolumny/lista–szczegół gdy sensowne, zachować dolny pasek pięciu zakładek; nie rozciągać formularzy na całą szerokość. Reagować na rozmiar okna, tekst i klawiaturę, nie tylko typ urządzenia. 

## Lokalizacja — DEC-031
Komponenty otrzymują tekst ze słownika językowego, nie z hardkodowanych napisów. Układ ma tolerować wydłużenie etykiet, zawijanie, zmianę kolejności składni, Unicode i liczby mnogie; nie zmniejszać czytelności ani dotykowych obszarów w celu zmieszczenia tłumaczenia. Dłuższe teksty i RTL (gdy dodany) zweryfikować przed wydaniem języka. Zasoby marki bez zmian.
