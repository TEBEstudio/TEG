# Odbiór wizualny — kontrola częściowa
Stan: RC. Commit a6edfa5 rozdziela COM-14. Zweryfikowano statycznie 220 identyfikatorów w 8 bazowych planszach (16/25/27/42 w każdym motywie, unikalność per plansza i identyczny zestaw w obu motywach). Dwa dodatkowe warianty rodzica COM-14: łącznie 222 reprezentacje, 110 logicznych ID. Nie dodano funkcji.
## Nawigacja
- COM-14 dziecko: plansze com-light/dark, etykieta Rozwój.
- COM-14 rodzic: [jasny](mockups/hifi/com-14-parent-light.svg), [ciemny](mockups/hifi/com-14-parent-dark.svg), etykieta i ikona Rodzina.
## Zasoby
Lokalny ZIP TEG-zasoby-graficzne.zip: 3 322 364 B, SHA256 2c7d0f2ce988afd3666ff1a7c5ea42ef8c3e8a17c1138f4769bfc43e04a20d80. CRC poprawne, 18 PNG poprawnie dekodowalnych i README. Master 1774×887 RGBA. Manifest [SHA256SUMS.txt](brand/SHA256SUMS.txt) zawiera dokładne skróty wszystkich 19 plików. Pełne pliki nie zostały przesłane: dostępny konektor GitHub przyjmuje base64, nie lokalny plik, brak mostu do przekazania bajtów z kontenera. Git zawiera nadal podgląd, nie master. Docelowa lokalizacja pełnych plików: docs/brand/assets/. Po dodaniu porównać skróty z manifestem.
## Ograniczenia
Kontrola ID i nawigacji nie jest pełnym przeglądem renderowanym. Nie przeprowadzono renderowania wszystkich plansz: lokalne środowisko nie pobiera publicznych raw URL, konektor zwraca SVG jako tekst bez eksportu do renderera. Nie deklarować odbioru 220 renderów, testów urządzeń, TalkBack ani masek. RC-03/04 nadal otwarte. Użytkownik może przesłać ZIP jako załącznik lub dodać rozpakowane pliki do gałęzi przez GitHub; wymagany odbiór graficzny. Wszystkie 185 AC + 14 G NOT RUN. Brak implementacji, prototypu, GO i scalenia.
