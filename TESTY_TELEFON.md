# Pierwsza próba na telefonie · TEG 0.3.1-dev (4)

Lokalna wersja debug dla jednego urządzenia z Androidem 10 lub nowszym. **Używaj tylko fikcyjnych danych.** Wybór profilu symuluje role, a rozliczenia korzystają z zegara urządzenia. Nie używaj aplikacji do prowadzenia prawdziwych rozrachunków. Nie ma synchronizacji ani kopii do odtworzenia po usunięciu aplikacji.

## Instalacja

1. Skopiuj na telefon plik [TEG-0.3.1-dev-4-C6EC54D2.apk](android/physical/TEG-0.3.1-dev-4-C6EC54D2.apk) z komputera. To artefakt lokalny, poza Git. Plik ma 24 004 988 bajtów. Suma SHA-256 wynosi `C6EC54D260BEF2336E8F0779ABA4FDC1E49CA8F148E8ADF6614447F21151D99F`.
2. Otwórz APK w menedżerze plików. Jeśli Android poprosi o zezwolenie na instalację z tego źródła, ogranicz zgodę do tej instalacji i cofnij ją po zakończeniu. Nie wyłączaj Play Protect.
3. Przy aktualizacji wybierz aktualizację istniejącej aplikacji. Jeśli Android zgłosi niezgodność podpisu, zatrzymaj próbę i zachowaj poprzednią instalację. **Odinstalowanie lub wyczyszczenie danych usuwa lokalną rodzinę.**
4. Uruchom „Task. Earn. Grow.”. Sprawdź oznaczenie `0.3.1-dev (4)` w kreatorze albo przy wyborze profilu. Na starszej instalacji porównaj salda i otwarte wnioski z zapisanymi przed aktualizacją.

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

## Zadania i rozwój

Wykonaj próbę na profilu Alfa przed pierwszym wykonaniem zadania. Używaj fikcyjnych nazw i komentarzy.

1. Jako rodzic wybierz Alfa → Rozwój. Włącz poziomy doświadczenia i odznaki. W katalogu zadań dodaj nowe zadanie rodzinne Test za 15 punktów z limitem jednego płatnego wykonania dziennie.
2. Jako Alfa rozpocznij Test i przekaż do oceny z komentarzem. Jako rodzic otwórz Do oceny, sprawdź komentarz i przyznaj 17 punktów. Po restarcie sprawdź jeden wpis +17, 1 XP, pierwszą odznakę i historię z czasem w minutach i sekundach.
3. Tego samego dnia rozpocznij Test ponownie. Sprawdź, czy wymagane jest potwierdzenie pracy bez nagrody punktowej. Po zatwierdzeniu oczekuj łącznie 17 punktów i 2 XP.
4. Jako Alfa zaproponuj inne zadanie za 7 punktów. Jako rodzic zaproponuj 9. Sprawdź, czy dopiero zgoda Alfa udostępnia zadanie w katalogu tego dziecka. Uzgodnienie nie zmienia salda. Wykonanie wymaga osobnego startu i oceny.
5. Jako rodzic utwórz własną odznakę za 8 punktów i przyznaj ją dziecku. Saldo powinno wzrosnąć o 8 dopiero po osobnym zatwierdzeniu nagrody. Sprawdź odznakę w profilu Alfa.

## Zakres

Do pełnego odbioru pozostają m.in. zdjęcia, retencja komentarzy, nawigacja i dostępność, kopie i odtwarzanie, raporty i powiadomienia. Zdalna autoryzacja, zaufany czas i połączenia urządzeń pozostają odroczone.
