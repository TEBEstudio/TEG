# TEG 0.10.0-dev (11) • próba rodzica i dziecka

Wyłącznie fikcyjne dane. Jeden projekt Spark i jeden główny rodzic testowy. Nie udostępniaj APK, hasła ani kodów QR publicznie. Użyj tego samego pliku APK na obu telefonach z Androidem 10 lub nowszym. Ikona **TEG 0.10 TEST**. Możesz zachować lokalną wersję 0.8.0. Jej rodzina i dane nie przechodzą do testu.

## Przygotowanie rodzica

Zainstaluj tę samą wersję 0.10 na obu telefonach. Jeśli masz 0.9, wybierz aktualizację bez odinstalowywania. Nie kasuj danych.

1. Na czystej instalacji wybierz **Załóż lub otwórz rodzinę** i wpisz hasło testowego rodzica. Wybierz **Sprawdź rodzinę**. Jeżeli baza jest pusta, uzupełnij formularz i zatwierdź. Po udanym zapisie aplikacja odczyta rodzinę z serwera. Jeśli rodzina już istnieje, wybierz **Otwórz istniejącą rodzinę** na pustej instalacji założyciela. To odzyskanie danych tego samego rodzica, bez tworzenia drugiej roli. Podczas testu używaj jednego aktywnego telefonu założyciela.
2. Jeśli masz lokalną rodzinę w 0.9, wejdź jako rodzic na ekran główny lub w **Rodzina**. Wybierz **Połącz tę rodzinę** tylko dla fikcyjnych danych. Do projektu trafią dane i historia bez zdjęć. W razie wykrycia innej rodziny aplikacja zatrzyma zapis. Nie zastępuj ani nie usuwaj istniejących danych.
3. Dodaj dwoje fikcyjnych dzieci A i B, kurs oraz zadanie bez wymaganego zdjęcia. Wybierz **Synchronizuj teraz** i sprawdź czas ostatniej kontroli. W sekcji **Rodzina** znajdź kartę A i wybierz **Urządzenia dziecka**.
4. Użyj hasła testowego rodzica z próby 0.9. Nie wpisuj hasła Google. Hasło jest zaszyfrowane na komputerze właściciela konta Windows. Przed próbą możesz je wyświetlić w prywatnym oknie PowerShell na tym komputerze. Zamknij okno po przepisaniu hasła. Nie wysyłaj go na telefon dziecka.

```powershell
(Import-Clixml -LiteralPath "$env:LOCALAPPDATA\TEG-QR-Dev\owner.xml").GetNetworkCredential().Password
```

Ten etap przygotowania konta dotyczy wersji testowej. Parowanie odbywa się między telefonami. Aplikacja nie zakłada jeszcze automatycznie oddzielnej infrastruktury nowej rodziny.

## Próby do odhaczenia

- [ ] Połącz telefony z internetem, najlepiej w różnych sieciach. Na telefonie dziecka wybierz **Zeskanuj kod QR** i zezwól na aparat. Nie twórz tam rodziny.
- [ ] Na telefonie rodzica wybierz **Pokaż kod QR** i zmierz czas od wyświetlenia do pojawienia się danych A na drugim telefonie. Cel poniżej 60 sekund. Kod działa raz, przez 5 minut według czasu usługi. Przetestuj także **Anuluj kod** i odmowę po upływie 5 minut.
- [ ] Na urządzeniu dziecka sprawdź, czy widać wyłącznie A, bez profilu B, wyboru rodzica i dostępu do ustawień rodziny. Na telefonie rodzica pozostało lokalne przełączanie profili.
- [ ] Na urządzeniu A rozpocznij zadanie. Po synchronizacji zgłoś je z komentarzem. Rodzic powinien otrzymać zgłoszenie do oceny. Po zatwierdzeniu sprawdź punkty na obu telefonach.
- [ ] Wyślij wniosek o wymianę kilku pakietów. Po pojawieniu się go w kolejce rodzica zmień kurs i zatwierdź wniosek. Sprawdź zapisany kurs, oba salda i historię. Zgłoś wpłatę i wypłatę. Sprawdź także cele oszczędnościowe.
- [ ] Uruchom telefony ponownie. Otwórz aplikację na obu. Oczekiwany powrót do ról bez kolejnego skanowania. Włącz tryb samolotowy i sprawdź brak pozornego sukcesu.
- [ ] Jeśli masz trzeci telefon, połącz go nowym kodem z A i odłącz tylko jedno urządzenie. Następnie sparuj odłączone urządzenie z B. Sprawdź izolację A i B.
- [ ] Na zakończenie anuluj otwarte kody, odłącz urządzenia, a następnie zakończ udostępnianie profilu. Zrób to przed usunięciem aplikacji rodzica.

## Granice próby

Podczas testów pozostaw aplikacje otwarte. Odświeżanie działa na pierwszym planie, zwykle co 18 s, oraz na żądanie. Po zamknięciu aplikacji rodzica dziecko może wysłać jedno zgłoszenie do kolejki. Dalsza obsługa czeka na ponowne otwarcie aplikacji rodzica. Wynik może wymagać dwóch cykli. Przy równoczesnych zmianach nieaktualny wniosek może zostać odrzucony. Sprawdź stan przed ponowieniem.

Wspólna baza powstaje w przygotowanym projekcie Spark. Rodzic przechowuje także lokalne dane. Po zmianach sprawdź wynik synchronizacji. Ostatnie sprawdzenie nie potwierdza późniejszych operacji. Po utracie sieci nie odinstalowuj aplikacji. Jeśli dwie instalacje zmieniły ten sam stan, synchronizacja zatrzyma się, pozostawiając obie wersje do rozstrzygnięcia. Test ma limit rozmiaru pojedynczego zapisu danych rodziny 750 000 bajtów. W razie przekroczenia zobaczysz komunikat. Zdjęcia i lokalne kopie nie są przesyłane. Dziecko ma własne zadania, saldo, środki dostępne, cele i 30 ostatnich wniosków wymiany, wpłaty i wypłaty. Drugi rodzic na osobnym urządzeniu, przesyłanie zdjęć, pełny zakres pozostałych modułów i ciągła praca w tle nie są objęte tym pakietem. Odłączenie odbiera dostęp przy następnym sprawdzeniu. Nie usuwa wpisów z księgi ani komentarzy.

W zgłoszeniu podaj model, Android, rolę, krok, oczekiwany i rzeczywisty wynik. Nie załączaj kodów QR, hasła ani danych osób.
