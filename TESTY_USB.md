# TEG Połączenia • C6 • próba przez USB

Pakiet do sprawdzenia parowania i odłączania dwóch urządzeń. Android 10 lub nowszy, ten sam komputer z Windows, dwa przewody danych. Test wymaga aktywnych emulatorów usług na komputerze. Tylko fikcyjne dane. Aplikacja działa obok lokalnej bety 0.7.0. Nie odinstalowuj bety. Zadania, salda i rodzina z 0.7.0 pozostają oddzielne.

## Przygotowanie

1. Na obu testowych telefonach włącz debugowanie USB i podłącz je do własnego komputera. Zaakceptuj jego klucz tylko na czas próby. Zamknij inne emulatory Androida i odłącz pozostałe urządzenia ADB.
2. Na komputerze uruchom plik „Start C6.cmd”. Pozostaw wszystkie pliki w folderze. Skrypt wymaga PowerShell 7, ADB, Node.js, Java i Firebase CLI wraz z lokalnym emulatorem Firestore. Te narzędzia są dostępne na komputerze użytym do testów.
3. Sprawdź oba modele w oknie i wpisz TAK. Ustal tymczasowe hasło z 8–40 liter łacińskich lub cyfr, wyłącznie do tej próby. Skrypt instaluje wariant testowy TEG Połączenia na obu urządzeniach. Poczekaj na napis TEG READY. Przez cały test okno musi pozostać otwarte, a oba urządzenia podłączone.
4. Uruchom TEG Połączenia na obu telefonach. Przy powtarzaniu testu zakończ poprzednią sesję lokalną na obu urządzeniach. Korzystaj z jednego profilu testowego Alfa.

## Próba

1. Telefon rodzica → Rodzic. Wpisz tymczasowe hasło z komputera. Wybierz „Zaloguj się” i „Utwórz zaproszenie”.
2. Telefon dziecka → Dziecko. Wpisz Alfa i cały kod z pierwszego urządzenia, łącznie z TEG1, kropkami i myślnikami. Zachowaj wielkość liter. Kod jest jednorazowy i domyślnie ważny 15 minut. Wybierz „Połącz”. Oczekiwany komunikat „Potwierdzono dostęp do profilu Alfa”.
3. Na telefonie rodzica wybierz „Odśwież urządzenia”. Na liście powinno być jedno urządzenie. Wybierz „Odłącz”, a w oknie potwierdzenia „Wróć”. Na urządzeniu dziecka wybierz „Sprawdź dostęp”. Dostęp powinien nadal działać.
4. Na telefonie rodzica jeszcze raz wybierz „Odłącz” i potwierdź. Na telefonie dziecka użyj „Sprawdź dostęp”. Oczekiwana jest odmowa. Powtórne użycie wykorzystanego kodu także powinno zostać odrzucone.
5. Jeśli pojawi się „Brak potwierdzenia”, sprawdź połączenie USB. Po przerwaniu wysyłania sprawdź stan wniosku przed kolejną próbą. Nie traktuj braku odpowiedzi jako sukcesu.

## Zakończenie

Odłącz urządzenie w panelu rodzica. „Zakończ sesję lokalną” usuwa stan aplikacji w pamięci, ale nie zwalnia miejsca na liście rodzica. Po zamknięciu procesu aplikacji potrzebne będzie nowe zaproszenie. Zakończ próbę na komputerze klawiszami Ctrl+C. Odłącz przewody i wyłącz debugowanie USB. Po zamknięciu emulatorów dane tej próby nie są utrwalane w bazie. Przy następnym starcie powstaje nowa rodzina testowa.

Nie udostępniaj haseł, kodów, tokenów ani lokalnych logów. Do zgłoszenia błędu wystarczy model telefonu, wersja Androida, numer kroku i komunikat bez danych prywatnych.

Wersja laboratoryjna. Ręczne odświeżanie dostępu, bez skanera QR, bez synchronizacji zadań i finansów, bez konfiguracji projektów produkcyjnych rodziny. Nie jest to wydanie produkcyjne.
