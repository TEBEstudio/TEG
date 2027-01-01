# Pierwsza próba na telefonie · TEG 0.8.0-dev (9)

Lokalna wersja debug dla jednego urządzenia z Androidem 10 lub nowszym. **Używaj tylko fikcyjnych danych.** Wybór profilu symuluje role, a rozliczenia korzystają z zegara urządzenia. Nie używaj aplikacji do prowadzenia prawdziwych rozrachunków. Nie ma synchronizacji ani kopii do odtworzenia po usunięciu aplikacji.

**Przed aktualizacją z 0.6.0 lub 0.7.0** zapisz saldo, dostępne środki, punkty i otwarte wnioski. Jeśli nadal testujesz 0.6.0 lub 0.7.0, dokończ wybrane próby.

## Instalacja

1. Skopiuj na telefon plik [TEG-0.8.0-dev-9-A255599A.apk](android/physical/TEG-0.8.0-dev-9-A255599A.apk) z komputera. To artefakt lokalny, poza Git. Rozmiar w bajtach wynosi 25790300. Suma SHA-256 wynosi `A255599A792A73B0BACA508ECE3E6D0629C4997F9E80D1CACE421771A6FAD812`.
2. Otwórz APK w menedżerze plików. Jeśli Android poprosi o zezwolenie na instalację z tego źródła, ogranicz zgodę do tej instalacji i cofnij ją po zakończeniu. Nie wyłączaj Play Protect.
3. Przy aktualizacji wybierz aktualizację istniejącej aplikacji. Jeśli Android zgłosi niezgodność podpisu, zatrzymaj próbę i zachowaj poprzednią instalację. **Odinstalowanie lub wyczyszczenie danych usuwa lokalną rodzinę.**
4. Uruchom „Task. Earn. Grow.”. Sprawdź oznaczenie `0.8.0-dev (9)` w kreatorze albo przy wyborze profilu. Na starszej instalacji porównaj salda i otwarte wnioski z zapisanymi przed aktualizacją.

## Usunięcie tylko pustego profilu

1. Sprawdź brak rodziny demonstracyjnej w kreatorze i przy wyborze profilu. Po aktualizacji sprawdź wcześniejszą rodzinę lokalną. Profil demonstracyjny ze starszej wersji nie podlega migracji.
2. Jako rodzic dodaj tymczasowe dziecko bez historii. W zakładce Rodzina wybierz „Dezaktywuj profil” i potwierdź. Następnie wybierz „Usuń konto” obok imienia. Anuluj. Sprawdź, czy możesz ponownie aktywować profil.
3. Na tym samym pustym koncie powtórz dezaktywację i przejdź do usuwania. Porównaj imię i numer profilu. Wybierz „Usuń trwale” i potwierdź blokadą telefonu. Bez ustawionej blokady ta operacja jest niedostępna. Sprawdź po restarcie i w podglądzie kopii, czy drugie dziecko i jego środki pozostały bez zmian. Nie używaj telefonu ze współdzielonym kodem blokady do testowania tożsamości rodzica.
4. Na osobnym profilu zgłoś zadanie i odrzuć je z uzasadnieniem. Nawet przy zerowym saldzie usunięcie takiego profilu ma być zablokowane. Dezaktywacja zachowuje historię. Możesz znów aktywować profil.

## Pozostałe próby w 0.8.0

Po aktualizacji porównaj dane z 0.6.0 lub 0.7.0 i sprawdź autora komentarza, jeżeli był dodany. Przy każdym wyniku zapisz wersję aplikacji.

1. Na ekranie Start rodzica sprawdź liczbę spraw i skróty do maksymalnie dwóch gotowych decyzji. Otwórz sprawę, wróć bez zmian. Wybierz dziecko i przejdź do Banku. Sprawdź saldo oraz dostępne środki na oddzielnych kartach pieniędzy i punktów.
2. Przy wpłacie bezpośredniej sprawdź kwotę, źródło i profil. Przycisk potwierdzenia ma być nieaktywny przed zaznaczeniem przyjęcia gotówki. Wybierz „Wróć”. Saldo pozostaje bez zmian. Przy powtórzeniu potwierdź dopiero po symulowanym odbiorze.
3. Na profilu dziecka przy saldzie co najmniej 10 zł utwórz pierwszy cel z odkładaniem pieniędzy na 20 zł i odłóż 10 zł. Sprawdź 50% na ekranie celu i na ekranie Start. Przy zakupie za 6 zł odróżnij zatwierdzenie od wydania. Wyjdź z potwierdzenia wydania, sprawdź rezerwację i dopiero potem dokończ wydanie.
4. W raporcie wybierz okres obejmujący wpłatę. Rozwiń „Pokaż daty i salda”. Porównaj ostatni wpis tabeli z saldem zamknięcia. W długim raporcie sprawdź „Pokaż kolejne wpisy”. CSV i PDF obejmują cały wybrany okres.
5. W edycji dziecka wpisz przyszły rok urodzenia i sprawdź komunikat. Anuluj edycję, rozpocznij dezaktywację i zrezygnuj w oknie ostrzeżenia. Sprawdź, że profil jest nadal aktywny.

## Nawigacja i dostępność

Po utworzeniu rodziny aplikacja otwiera kartę Rodzina. Przy kolejnych uruchomieniach wybierz profil. Strzałka w prawo przy górnej krawędzi zmienia profil, dzwonek otwiera powiadomienia. Strzałka w lewo wraca z podstrony. Z ekranu Start rodzica wejdź w kartę dziecka, aby otworzyć zadania. Bank otwiera rachunek wybranego dziecka lub listę profili. Na ekranie Start dziecka sprawdź jego salda i przejście do celów.

1. Wybierz Więcej i zmień motyw, zwiększony kontrast oraz widoczność statystyk. Uruchom ponownie aplikację. Te preferencje są wspólne na tym urządzeniu. Wróć do motywu systemowego.
2. Przy powiększeniu pisma do 200% sprawdź obie role. Odczytaj przez TalkBack nazwy pięciu kart, stan wyboru, liczbę nieprzeczytanych powiadomień i nazwę przycisku zmiany profilu. Sprawdź, czy klawiatura nie zasłania aktywnego pola. Przywróć ustawienia systemu.
3. Po zgłoszeniu zadania przez dziecko wybierz Start → Kolejka rodziny. Przefiltruj po rodzaju, statusie i dziecku. Otwórz szczegóły jednej sprawy. Po decyzji wróć do kolejki i sprawdź, czy zniknęła tylko zakończona sprawa.

## Próba podstawowa na pustej instalacji

Jeśli masz już rodzinę testową, nie kasuj jej na potrzeby tej próby. Użyj nowych profili z zerowym saldem. Gdy pojawi się „Sprawdź operację”, porównaj profil, kwotę i skutek. Przy symulowanym przyjęciu lub wydaniu gotówki zaznacz odpowiednie pole. Wybierz „Potwierdzam” tylko przy zgodnych danych.

| Krok | Czynność | Oczekiwany wynik |
|---|---|---|
| 1 | Załóż rodzinę Test z właścicielem Test, PLN i strefą Europe/Warsaw. Dodaj dzieci Alfa i Beta. | Dwa osobne profile z zerowymi saldami. |
| 2 | Jako rodzic wybierz Rodzina → Alfa → Bank → Gotówka. Wpisz 60, źródło Test i wybierz „Zaksięguj wpłatę bezpośrednią”. | Historia pokazuje +60,00 zł. |
| 3 | W Historii operacji wybierz Skoryguj przy tej wpłacie. Podaj 20 i uzasadnienie Test. Zgłoś korektę. | Nadal 60,00 zł. We Wnioskach pojawia się korekta. |
| 4 | Wybierz Zatwierdź korektę. Zamknij i ponownie uruchom aplikację. | Alfa ma 40,00 zł, Beta 0,00 zł. Oryginał i korekta pozostają widoczne. |
| 5 | Rodzic włącza wysyłanie przelewów dla Alfa. Użyj Zmień profil testowy, wróć do wyboru ról, wybierz bezpośrednio Alfa. W Banku złóż wniosek o 10 do Beta. | Dostępne 30,00 zł, zarezerwowane 10,00 zł. Beta nadal 0,00 zł. |
| 6 | Z profilu rodzica otwórz Rodzina → Alfa → Bank → Wnioski i zatwierdź przelew. | Alfa 30,00 zł, Beta 10,00 zł, jeden numer przelewu po obu stronach. |
| 7 | Włącz tryb samolotowy, uruchom ponownie aplikację, sprawdź oba profile, potem przywróć ustawienia telefonu. | Widoczne te same salda i historia. Żaden wpis nie jest duplikowany. |

Przy błędzie zanotuj model telefonu, wersję Androida, język, numer kroku, oczekiwany i faktyczny wynik. Zachowaj instalację do wyjaśnienia. Do szerszych prób użyj [listy odbiorowej](BETA_PARENT.md).

## Zadania i rozwój

Wykonaj próbę na profilu Alfa przed pierwszym wykonaniem zadania. Używaj fikcyjnych nazw i komentarzy.

1. Jako rodzic wybierz Rodzina → Alfa → Rozwój. Włącz poziomy doświadczenia i odznaki. Wróć do Zadań. W katalogu dodaj nowe zadanie rodzinne Test za 15 punktów z limitem jednego płatnego wykonania dziennie.
2. Jako Alfa w Zadaniach rozpocznij Test i przekaż do oceny z komentarzem. Jako rodzic otwórz zgłoszenie w Kolejce rodziny, sprawdź komentarz i przyznaj 17 punktów. Po restarcie sprawdź jeden wpis +17, 1 XP, pierwszą odznakę i historię z czasem w minutach i sekundach.
3. Tego samego dnia rozpocznij Test ponownie. Sprawdź, czy wymagane jest potwierdzenie pracy bez nagrody punktowej. Po zatwierdzeniu oczekuj łącznie 17 punktów i 2 XP.
4. Jako Alfa zaproponuj inne zadanie za 7 punktów. Jako rodzic zaproponuj 9. Sprawdź, czy dopiero zgoda Alfa udostępnia zadanie w katalogu tego dziecka. Uzgodnienie nie zmienia salda. Wykonanie wymaga osobnego startu i oceny.
5. Jako rodzic utwórz własną odznakę za 8 punktów i przyznaj ją dziecku. Saldo powinno wzrosnąć o 8 dopiero po osobnym zatwierdzeniu nagrody. Sprawdź odznakę w profilu Alfa.

## Kurs, pakiety i wycofanie

Wykonaj po próbie podstawowej i próbie zadań. Przed rozpoczęciem zapisz salda Alfa. Wymagane co najmniej 10 dostępnych punktów.

1. Jako rodzic w Banku wybierz Alfa. Ustaw „Kurs rodzinny” na 1 pkt za 0,50 zł i „Kurs indywidualny” na 3 pkt za 5 zł. U Beta sprawdź kurs rodzinny.
2. Jako Alfa wybierz Bank → Wymiana punktów. Spróbuj podać zero, następnie 2 pełne pakiety. Sprawdź podsumowanie 6 pkt na 10 zł i złóż wniosek. Spada liczba dostępnych punktów. Salda księgowe są bez zmian.
3. Jako rodzic zmień kurs indywidualny Alfa na 2 pkt za 1,25 zł. W szczegółach wniosku sprawdź poprzedni kurs i zatwierdź wymianę. Oczekuj jednego wpisu −6 pkt i +10 zł.
4. Jako Alfa złóż kolejny wniosek na 2 pakiety. Sprawdź 4 pkt na 2,50 zł. Użyj „Wycofaj wniosek”. Dostępne punkty wracają do stanu po pierwszej wymianie. Nie ma dodatkowej wpłaty.

## Gotówka, cele i profile

Wykonaj po sprawdzeniu raportu z próby podstawowej. Przyjmij saldo Alfa co najmniej 30 zł. Zapisz salda początkowe i używaj fikcyjnych kwot.

1. Jako Alfa w Banku zgłoś wpłatę 4 zł ze źródłem Test. Rodzic otwiera tę wpłatę w Kolejce rodziny i wybiera „Potwierdź przyjęcie gotówki”. Sprawdź wzrost o 4 zł tylko u Alfa.
2. Jako Alfa wybierz Start → Cele. Dodaj cel informacyjny 100 zł i drugi cel 20 zł z opcją „Wydzielaj środki”. Odłóż 10 zł na drugi cel. Pierwszy cel pokazuje stan konta. Drugi pokazuje 10 zł. Dostępne środki spadają o 10 zł.
3. Z drugiego celu poproś o zwolnienie 3 zł. Sprawdź, że samo zgłoszenie pozostawia 10 zł na celu. Wycofaj wniosek w Banku i ponów. Po zatwierdzeniu przez rodzica na celu pozostaje 7 zł. Saldo rachunku pozostaje bez zmian.
4. Złóż wniosek o zakup za 5 zł z tego celu. Sprawdź blokadę 5 zł na celu i pozostałe 2 zł wolne na celu. Rodzic zatwierdza wypłatę. Przed wydaniem sprawdź status w kolejce i brak obciążenia. Po potwierdzeniu wydania saldo spada raz o 5 zł, na celu zostają 2 zł.
5. Jako rodzic w Rodzinie edytuj profil Beta. Dezaktywuj go po zamknięciu otwartych spraw. Sprawdź brak dostępu z listy ról. Przywróć profil i porównaj historię oraz saldo z poprzednim stanem.

## Zdjęcia i retencja

1. Rodzic w katalogu dodaje zadanie TestFoto, wybiera „Zdjęcie wymagane” i ustawia limit 1. Dziecko rozpoczyna zadanie. Bez zdjęcia przekazanie do oceny powinno być nieaktywne.
2. Przygotuj na telefonie syntetyczny obraz, np. zrzut jednolitego tła bez danych. Wybierz „Wybierz zdjęcie testowe”. Sprawdź podgląd, zamknij aplikację i wróć do zadania. Szkic powinien pozostać. Rodzic nie powinien móc go otworzyć.
3. Dziecko przekazuje zadanie do oceny. Rodzic otwiera zdjęcie, zwraca do poprawy i podaje uzasadnienie. Dziecko wznawia pracę i dołącza nowy obraz. Rodzic sprawdza drugie zdjęcie, zatwierdza i porównuje oba zgłoszenia w historii.
4. W profilu rodzica na dole katalogu sprawdź „Retencja zdjęć rodziny”. Domyślnie to 90 dni od decyzji. Retencja zdjęć nie dotyczy komentarzy. W historii wyszukaj fragment komentarza i sprawdź autora oraz uzasadnienie rodzica. Nie przestawiaj zegara telefonu. Test granicy czasu wykonano z zegarem testowym na emulatorze.

## Kopie lokalne

1. Po próbie finansowej wybierz jako rodzic Więcej. Otwórz „Kopie lokalne”. Sprawdź limit 250 MB i wybierz „Utwórz kopię teraz”.
2. Po komunikacie o weryfikacji wybierz przy najnowszym wpisie „Odtwórz w pustej bazie testowej”. Porównaj punkty, pieniądze i liczbę oczekujących wniosków z danymi z chwili zapisu.
3. Wykonaj kolejną fikcyjną wpłatę. Powtórz odtworzenie poprzedniej kopii. Wynik próby pokazuje wcześniejsze saldo, a bieżące konto musi zachować nową wpłatę.

Odtwarzanie kontrolne używa osobnej bazy w pamięci. Archiwum zawiera dane strukturalne bez obrazów. Klucz i kopie są lokalne dla tej instalacji. Odinstalowanie, wyczyszczenie danych lub utrata urządzenia uniemożliwia odzyskanie danych z tych kopii.

## Raporty i eksport

1. Po próbie podstawowej jako rodzic wybierz Rodzina → Alfa → Raporty. Sprawdź saldo otwarcia, wpłatę 60 zł, korektę −20 zł z numerem wniosku, wysłany przelew 10 zł i saldo końcowe 30 zł. Te wartości dotyczą miesiąca, w którym wykonano całą próbę bez dodatkowych operacji.
2. Wybierz „Cała rodzina” i „Generuj raport”. Saldo końcowe to 40 zł, a przelew pomiędzy dziećmi nie zwiększa wpłat ani wypłat. „Porównaj profile” pokazuje dzieci w kolejności profili. Dziecko ma dostęp wyłącznie do własnego raportu.
3. Sprawdź dzień, tydzień, miesiąc, rok i własne daty. Dla „Poprzedni miesiąc” wybierz potem „Generuj raport”. Daty zapisuj jako RRRR-MM-DD. Po zamknięciu miesiąca można otworzyć raport z powiadomienia.
4. Wybierz „Zapisz CSV” i „Zapisz PDF”. W systemowym oknie wskaż prywatny folder na urządzeniu. Porównaj zakres, rewizję danych, salda, punkty i czasy z podglądem. Anulowanie zapisu nie powinno wyświetlić sukcesu. Nie udostępniaj raportów publicznie.

## Powiadomienia

1. Na profilu dziecka zgłoś zadanie. Jako rodzic wybierz dzwonek. Zaznacz „Tylko nieprzeczytane”, oznacz zgłoszenie jako przeczytane i wyłącz filtr. Sprawdź zapis po restarcie i niezależną historię dziecka.
2. W „Ustawieniach powiadomień” wybierz kategorie, ustaw godziny ciszy od 22:00 do 07:00 i zapisz. Sprawdź odrzucenie niepełnego zakresu. Puste pola wyłączają ciszę.
3. W lokalnej rodzinie przełącz „Alerty Androida na tym urządzeniu”. Po odmowie zgody systemowej historia w aplikacji ma działać. Po udzieleniu zgody zapisz ustawienia i sprawdź ogólny komunikat bez danych dziecka i kwot.
4. Przypomnienia rodzica wymagają włączonych alertów. Zapisz interwał 1 h i utwórz oczekujący wniosek. Po jego rozpatrzeniu kolejne przypomnienia o nim powinny ustać. Android sam wybiera chwilę wykonania pracy w tle, zwłaszcza w trybie oszczędzania baterii.

## Zakres

W pełnym odbiorze sprawdź dostępność i trwałość historii na telefonie. Odzyskiwanie poza instalacją pozostaje odroczone. Zdalna autoryzacja, zaufany czas i połączenia urządzeń pozostają odroczone.
