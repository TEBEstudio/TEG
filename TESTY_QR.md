# TEG 0.9.0-dev (10) • próba rodzica i dziecka

Wyłącznie fikcyjne dane. Jeden projekt Spark i jeden główny rodzic testowy. Nie udostępniaj APK, hasła ani kodów QR publicznie. Użyj tego samego pliku APK na obu telefonach z Androidem 10 lub nowszym. Ikona **TEG 0.9 TEST**. Możesz zachować lokalną wersję 0.8.0. Jej rodzina i dane nie przechodzą do testu.

## Przygotowanie rodzica

1. Na telefonie rodzica wybierz **Załóż rodzinę testową**. Podaj fikcyjne nazwy, dodaj dwoje dzieci, np. A i B. Ustaw kurs wymiany i dodaj proste zadanie bez wymaganego zdjęcia.
2. W sekcji **Rodzina** znajdź kartę A i wybierz **Urządzenia dziecka**. W pierwszej próbie potrzebne jest hasło testowego rodzica. To osobne hasło dla jednego projektu próbnego. Nie wpisuj hasła Google.
3. Hasło jest zaszyfrowane na komputerze właściciela konta Windows. Przed próbą możesz je wyświetlić w prywatnym oknie PowerShell na tym komputerze. Zamknij okno po przepisaniu hasła. Nie wysyłaj go na telefon dziecka.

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

Księga i pełna historia pozostają na telefonie rodzica. Dziecko ma własne zadania, saldo, środki dostępne, cele i 30 ostatnich wniosków wymiany, wpłaty i wypłaty. Drugi rodzic na osobnym urządzeniu, przesyłanie zdjęć, pełny zakres pozostałych modułów i ciągła praca w tle nie są objęte tym pakietem. Odłączenie odbiera dostęp przy następnym sprawdzeniu. Nie usuwa wpisów z księgi ani komentarzy.

W zgłoszeniu podaj model, Android, rolę, krok, oczekiwany i rzeczywisty wynik. Nie załączaj kodów QR, hasła ani danych osób.
