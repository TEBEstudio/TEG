# Odbiór wizualny — kontrola częściowa
Stan: RC. Commit a6edfa5 rozdziela COM-14. Zweryfikowano statycznie 220 identyfikatorów w 8 bazowych planszach (16/25/27/42 w każdym motywie, unikalność per plansza i identyczny zestaw w obu motywach). Dwa dodatkowe warianty rodzica COM-14: łącznie 222 reprezentacje, 110 logicznych ID. Nie dodano funkcji.
## Nawigacja
- COM-14 dziecko: plansze com-light/dark, etykieta Rozwój.
- COM-14 rodzic: [jasny](mockups/hifi/com-14-parent-light.svg), [ciemny](mockups/hifi/com-14-parent-dark.svg), etykieta i ikona Rodzina.
## Zasoby (DEC-030)
Pełne 19 plików dostarczone przez właściciela w 629bf3d. Ostateczny znak bez liścia. Odczytano bajty każdego pliku z Git i obliczono SHA-256: 3 zgodne ze starym manifestem, 16 różniących się po korekcie właściciela. Nowy manifest [SHA256SUMS.txt](brand/SHA256SUMS.txt) zapisano w 167af1a i zweryfikowano odczyt. Stary manifest: brand/SHA256SUMS-original.txt. Odczytano wizualnie aktualny indeksowany podgląd; 10 aktualnych SVG podmieniono w e0dced5. Master i wszystkie pliki właściciela bez zmian. RC-03 zamknięty w zakresie dostarczenia i akceptacji znaku.
## Ograniczenia
Kontrola ID i nawigacji nie jest pełnym przeglądem renderowanym. Nie przeprowadzono renderowania wszystkich plansz: lokalne środowisko nie pobiera publicznych raw URL, konektor zwraca SVG jako tekst bez eksportu do renderera. Nie deklarować odbioru 220 renderów, testów urządzeń, TalkBack ani masek. RC-04 nadal otwarty; wymagany pełny odbiór graficzny. Akceptacja znaku nie zastępuje akceptacji układów ani testów urządzeń. Wszystkie 185 AC + 14 G NOT RUN. Brak implementacji, prototypu, GO i scalenia.
