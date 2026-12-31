# Pierwsza próba na telefonie · TEG 0.2.0-dev (2)

Lokalna wersja debug dla jednego urządzenia z Androidem 10 lub nowszym. **Używaj tylko fikcyjnych danych.** Wybór profilu symuluje role, a rozliczenia korzystają z zegara urządzenia. Nie używaj aplikacji do prowadzenia prawdziwych rozrachunków. Nie ma synchronizacji ani kopii do odtworzenia po usunięciu aplikacji.

## Instalacja

1. Skopiuj na telefon plik [TEG-0.2.0-dev-2-B6A3DC52.apk](android/physical/TEG-0.2.0-dev-2-B6A3DC52.apk) z komputera. To artefakt lokalny, poza Git. Plik ma 23 683 016 bajtów. Suma SHA-256 wynosi `B6A3DC52CFA77CC2D0FE661013A7A96F4354D0BB92A2A297F6AC22118891A65D`.
2. Otwórz APK w menedżerze plików. Jeśli Android poprosi o zezwolenie na instalację z tego źródła, ogranicz zgodę do tej instalacji i cofnij ją po zakończeniu. Nie wyłączaj Play Protect.
3. Przy aktualizacji wybierz aktualizację istniejącej aplikacji. Jeśli Android zgłosi niezgodność podpisu, zatrzymaj próbę i zachowaj poprzednią instalację. **Odinstalowanie lub wyczyszczenie danych usuwa lokalną rodzinę.**
4. Uruchom „Task. Earn. Grow.”. Sprawdź oznaczenie `0.2.0-dev (2)` w kreatorze albo przy wyborze profilu. Na starszej instalacji porównaj salda i otwarte wnioski z zapisanymi przed aktualizacją.

## Próba podstawowa na pustej instalacji

| Krok | Czynność | Oczekiwany wynik |
|---|---|---|
| 1 | Załóż rodzinę Test z właścicielem Test, PLN i strefą Europe/Warsaw. Dodaj dzieci Alfa i Beta. | Dwa osobne profile z zerowymi saldami. |
| 2 | Jako rodzic wybierz Alfa → Finanse → Gotówka. Wpisz 60, źródło Test i potwierdź przyjęcie. | Historia pokazuje +60,00 zł. |
| 3 | W Historii operacji wybierz Skoryguj przy tej wpłacie. Podaj 20 i uzasadnienie Test. Zgłoś korektę. | Nadal 60,00 zł. We Wnioskach pojawia się korekta. |
| 4 | Wybierz Zatwierdź korektę. Zamknij i ponownie uruchom aplikację. | Alfa ma 40,00 zł, Beta 0,00 zł. Oryginał i korekta pozostają widoczne. |
| 5 | Rodzic włącza wysyłanie przelewów dla Alfa. Użyj Zmień profil testowy, wróć do wyboru ról, wybierz bezpośrednio Alfa. W Finansach złóż wniosek o 10 do Beta. | Dostępne 30,00 zł, zarezerwowane 10,00 zł. Beta nadal 0,00 zł. |
| 6 | Z profilu rodzica otwórz Alfa → Finanse → Wnioski i zatwierdź przelew. | Alfa 30,00 zł, Beta 10,00 zł, jeden numer przelewu po obu stronach. |
| 7 | Włącz tryb samolotowy, uruchom ponownie aplikację, sprawdź oba profile, potem przywróć ustawienia telefonu. | Widoczne te same salda i historia. Żaden wpis nie jest duplikowany. |

Przy błędzie zanotuj model telefonu, wersję Androida, język, numer kroku, oczekiwany i faktyczny wynik. Zachowaj instalację do wyjaśnienia. Do szerszych prób użyj [listy odbiorowej](BETA_PARENT.md).

## Zakres

Próba dotyczy aktualnego lokalnego zakresu. Pełny odbiór obejmuje również dalsze prace nad zadaniami, nawigacją i dostępnością, XP, odznakami, zdjęciami, komentarzami, kopiami, raportami i powiadomieniami. Zdalna autoryzacja, zaufany czas i połączenia urządzeń pozostają odroczone.
