# Dostępność i ergonomia
U: skalowanie Android, wysoki kontrast, TalkBack, opisy ikon, statusy niezależne od koloru, polski MVP, telefon pionowo, tablet responsywnie, przewodnik i lokalna pomoc. P: mierzalne kryteria poniżej; nie jest to certyfikat zgodności.
## Kryteria (P)
| ID | Kryterium |
|---|---|
| A11Y-01 | Tekst zwykły kontrast >=4,5:1; duży >=3:1; istotne granice i ikony >=3:1 względem sąsiedniego tła. Sprawdzać oba motywy, stany i kolory dziecka. |
| A11Y-02 | Cele dotyku co najmniej 48x48 dp, nie nachodzą na siebie. |
| A11Y-03 | Tekst w sp, test skalowania 100%, 150%, 200%: bez ucięcia kwot, formularzy i akcji; przewijanie zamiast wymuszania małego tekstu. |
| A11Y-04 | TalkBack: nazwa, rola, stan, wartość; logiczna kolejność fokusu; nagłówki, etykiety, komunikaty błędów; dekoracje pominięte. |
| A11Y-05 | Statusy tekst+ikona; wykresy z tabelą i opisem wartości; brak zależności wyłącznie od barwy, dźwięku lub ruchu. |
| A11Y-06 | Fokus dialogu na tytule lub bezpiecznej akcji, powrót fokusu po zamknięciu; obsługa klawiatury i przełączników systemowych. |
| A11Y-07 | Ograniczony ruch wg ustawień i wyłączalne animacje/dźwięki/wibracje; brak migotania, sukces zawsze tekstowy. |
| A11Y-08 | Angielskie domyślne i polskie zasoby tekstowe, odmiana liczebników, lokalny format dat/kwot; bez sklejania zdań z tłumaczonych fragmentów. Przygotować test pseudolokalizacji i dłuższych tekstów. |
| A11Y-09 | Układ telefonu pionowy, tablet i zmienny rozmiar okna; nie blokować dostępu do akcji przy klawiaturze ekranowej. |
| A11Y-10 | Stały czytelny status offline z datą synchronizacji; komunikaty nie zdradzają prywatnych danych i nie są wyłącznie toastem. |
| A11Y-11 | Pomoc lokalna, przewodnik pomijalny, prosty język; tryb podstawowy nie ukrywa istotnych warunków finansowych. |
| A11Y-12 | Licznik aktywnego zadania nie jest odczytywany co sekundę przez TalkBack; odczyt na żądanie, ważne zmiany ogłaszane raz. |
## Testy
Ręczny TalkBack w obu rolach, systemowy duży tekst i kontrast, kontrola palety miernikiem kontrastu, test klawiatury/fokusu, telefon o małej szerokości i tablet, lokalizacja, offline i błędy. Automatyczne testy semantyki komponentów jako wsparcie, nie zastępują ręcznych. AC-UI-17–24 w 12-testing.md. Bez płatnych narzędzi wymaganych do odbioru.

## Rozszerzenie A11Y-08 (DEC-031)
Lokalizować także contentDescription, ogłaszane komunikaty, semantyczne etykiety, błędy i pomoc. Pseudolokalizacja z wydłużeniem tekstu i znakami diakrytycznymi; sprawdzić oba motywy, skalowanie 200%, zawijanie, prawidłowe odczytanie kwot/liczebników i angielski fallback. Gdy wprowadzany jest język RTL, oddzielnie zweryfikować kierunkowość. AC-UI-22 pozostaje NOT RUN.
