# Pierwsza próba na telefonie · TEG 0.5.0-dev (6)

Lokalna wersja debug dla jednego urządzenia z Androidem 10 lub nowszym. **Używaj tylko fikcyjnych danych.** Wybór profilu symuluje role, a rozliczenia korzystają z zegara urządzenia. Nie używaj aplikacji do prowadzenia prawdziwych rozrachunków. Nie ma synchronizacji ani kopii do odtworzenia po usunięciu aplikacji.

## Instalacja

1. Skopiuj na telefon plik [TEG-0.5.0-dev-6-B1A76596.apk](android/physical/TEG-0.5.0-dev-6-B1A76596.apk) z komputera. To artefakt lokalny, poza Git. Plik ma 25 370 339 bajtów. Suma SHA-256 wynosi `B1A765966CBBC83B0295663F31315318DF5632A64DC7498F1B1E72B2A15149EE`.
2. Otwórz APK w menedżerze plików. Jeśli Android poprosi o zezwolenie na instalację z tego źródła, ogranicz zgodę do tej instalacji i cofnij ją po zakończeniu. Nie wyłączaj Play Protect.
3. Przy aktualizacji wybierz aktualizację istniejącej aplikacji. Jeśli Android zgłosi niezgodność podpisu, zatrzymaj próbę i zachowaj poprzednią instalację. **Odinstalowanie lub wyczyszczenie danych usuwa lokalną rodzinę.**
4. Uruchom „Task. Earn. Grow.”. Sprawdź oznaczenie `0.5.0-dev (6)` w kreatorze albo przy wyborze profilu. Na starszej instalacji porównaj salda i otwarte wnioski z zapisanymi przed aktualizacją.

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

## Zdjęcia i retencja

1. Rodzic w katalogu dodaje zadanie TestFoto, wybiera „Zdjęcie wymagane” i ustawia limit 1. Dziecko rozpoczyna zadanie. Bez zdjęcia przekazanie do oceny powinno być nieaktywne.
2. Przygotuj na telefonie syntetyczny obraz, np. zrzut jednolitego tła bez danych. Wybierz „Wybierz zdjęcie testowe”. Sprawdź podgląd, zamknij aplikację i wróć do zadania. Szkic powinien pozostać. Rodzic nie powinien móc go otworzyć.
3. Dziecko przekazuje zadanie do oceny. Rodzic otwiera zdjęcie, zwraca do poprawy i podaje uzasadnienie. Dziecko wznawia pracę i dołącza nowy obraz. Rodzic sprawdza drugie zdjęcie, zatwierdza i porównuje oba zgłoszenia w historii.
4. W profilu rodzica na dole katalogu sprawdź „Retencja zdjęć rodziny”. Domyślnie to 90 dni od decyzji. Nie przestawiaj zegara telefonu. Test granicy czasu wykonano z zegarem testowym na emulatorze.

## Kopie lokalne

1. Po próbie finansowej wejdź jako rodzic na ekran z listą dzieci. Otwórz „Kopie lokalne”. Sprawdź limit 250 MB i wybierz „Utwórz kopię teraz”.
2. Po komunikacie o weryfikacji wybierz przy najnowszym wpisie „Odtwórz w pustej bazie testowej”. Porównaj punkty, pieniądze i liczbę oczekujących wniosków z danymi z chwili zapisu.
3. Wykonaj kolejną fikcyjną wpłatę. Powtórz odtworzenie poprzedniej kopii. Wynik próby pokazuje wcześniejsze saldo, a bieżące konto musi zachować nową wpłatę.

Odtwarzanie kontrolne używa osobnej bazy w pamięci. Archiwum zawiera dane strukturalne bez obrazów. Klucz i kopie są lokalne dla tej instalacji. Odinstalowanie, wyczyszczenie danych lub utrata urządzenia uniemożliwia odzyskanie danych z tych kopii.

## Raporty i eksport

1. Po próbie podstawowej jako rodzic wybierz Alfa → Raporty. Sprawdź saldo otwarcia, wpłatę 60 zł, korektę −20 zł z numerem wniosku, wysłany przelew 10 zł i saldo końcowe 30 zł. Te wartości dotyczą miesiąca, w którym wykonano całą próbę bez dodatkowych operacji.
2. Wybierz „Cała rodzina” i „Generuj raport”. Saldo końcowe to 40 zł, a przelew pomiędzy dziećmi nie zwiększa wpłat ani wypłat. „Porównaj profile” pokazuje dzieci w kolejności profili. Dziecko ma dostęp wyłącznie do własnego raportu.
3. Sprawdź dzień, tydzień, miesiąc, rok i własne daty. Dla „Poprzedni miesiąc” wybierz potem „Generuj raport”. Daty zapisuj jako RRRR-MM-DD. Po zamknięciu miesiąca można otworzyć raport z powiadomienia.
4. Wybierz „Zapisz CSV” i „Zapisz PDF”. W systemowym oknie wskaż prywatny folder na urządzeniu. Porównaj zakres, rewizję danych, salda, punkty i czasy z podglądem. Anulowanie zapisu nie powinno wyświetlić sukcesu. Nie udostępniaj raportów publicznie.

## Powiadomienia

1. Na profilu dziecka zgłoś zadanie. Jako rodzic wybierz dziecko → Powiadomienia. Zaznacz „Tylko nieprzeczytane”, oznacz zgłoszenie jako przeczytane i wyłącz filtr. Sprawdź zapis po restarcie i niezależną historię dziecka.
2. W „Ustawieniach powiadomień” wybierz kategorie, ustaw godziny ciszy od 22:00 do 07:00 i zapisz. Sprawdź odrzucenie niepełnego zakresu. Puste pola wyłączają ciszę.
3. W lokalnej rodzinie przełącz „Alerty Androida na tym urządzeniu”. Po odmowie zgody systemowej historia w aplikacji ma działać. Po udzieleniu zgody zapisz ustawienia i sprawdź ogólny komunikat bez danych dziecka i kwot.
4. Przypomnienia rodzica wymagają włączonych alertów. Zapisz interwał 1 h i utwórz oczekujący wniosek. Po jego rozpatrzeniu kolejne przypomnienia o nim powinny ustać. Android sam wybiera chwilę wykonania pracy w tle, zwłaszcza w trybie oszczędzania baterii.

## Zakres

Pełny odbiór obejmuje nadal dostępność, retencję komentarzy, odzyskanie poza instalacją i testy na fizycznym telefonie. Zdalna autoryzacja, zaufany czas i połączenia urządzeń pozostają odroczone.
