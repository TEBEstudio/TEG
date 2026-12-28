# Słownik pojęć
Status: synteza terminologii, bez nowych decyzji.
## Zadania
- Definicja zadania: wpis katalogu rodzica z opisem, stawką, limitami, równoległością i polityką zdjęć.
- Wykonanie: pojedyncza realizacja przez dziecko, odrębna od definicji.
- Próba: odcinek wykonania lub poprawki z własnym czasem i dowodami.
- Zgłoszenie: przekazanie wykonania do oceny, nie oznacza przyznania punktów.
- Zadanie wyłączne: definicja blokująca równoległy start zgodnie z regułą.
- Limit: ograniczenie liczby wynagradzanych wykonań w okresie, rodzinnym lub indywidualnym.
- Migawka: niezmienny zapis warunków obowiązujących dla danego wniosku/wykonania.
- Propozycja: zgłoszenie pomysłu zadania i stawki, nie wykonanie.
## Finanse
- Rachunek punktowy: punkty wymienialne na walutę wyłącznie zgodnie z kantorem, bez odsetek.
- Rachunek pieniężny: ewidencja środków przechowywanych przez rodziców, nie konto bankowe.
- Pakiet: ustalona liczba punktów i odpowiadająca jej kwota; wymiana całkowitej liczby pakietów.
- Księga: historia operacji i wpisów, niezmienna dla zwykłych operacji TEG; administrator infrastruktury ma techniczny dostęp.
- Operacja / wpis: zdarzenie biznesowe / zmiana konkretnego rachunku, związane operationId.
- Saldo zaksięgowane: suma wpisów. Saldo dostępne (P): zaksięgowane minus rezerwacje i wydzielone środki.
- Rezerwacja (P): blokada kwoty na oczekujący wniosek, nie wpis księgi.
- Cel informacyjny / wydzielony: obserwacja postępu / alokacja środków.
- Kapitalizacja: dopisanie naliczonych odsetek do rachunku.
- Stopa w punktach bazowych: 100 bp = 1 punkt procentowy.
- ACT/ACT (P): konwencja odsetek według faktycznej liczby dni, z mianownikiem 365/366 według specyfikacji BANK.
- HALF_UP (P): zaokrąglenie do najbliższej jednostki z połowami w górę dla dodatnich kwot.
- Kapitał pożyczki: kwota główna, odrębna od odsetek i salda oszczędności.
- Korekta: odrębna powiązana operacja, bez nadpisywania oryginału.
- Podwójna akceptacja: wymagana zgoda dwóch osób według polityki progu; szczegóły P w FAMILY.
- Data efektywna / zaksięgowania: dzień skutku finansowego / rzeczywisty moment zapisu.
## Rodzina i bezpieczeństwo
- Właściciel TEG: główny administrator rodziny; właściciel infrastruktury: osoba posiadająca projekt Firebase na koncie Google. Transfer jednej roli nie oznacza automatycznie transferu drugiej.
- Członek: profil dziecka, rodzica lub opiekuna.
- Delegacja: jawnie nadany zakres uprawnień i dzieci.
- UID: techniczny identyfikator Firebase Auth; nie jest nazwą profilu ani samodzielnym dowodem sesji urządzenia.
- Parowanie: bezpieczne związanie urządzenia z istniejącym profilem i niezależnym projektem rodziny.
- ACL/OAuth: prawa do pliku Drive / mechanizm udzielania dostępu aplikacji; odrębne od uprawnień TEG.
- Idempotencja: ponowienie tej samej operacji nie powiela skutku.
- Atomowość: wszystkie wymagane zmiany zatwierdzają się razem albo żadna.
- Projekcja: osobny dokument/widok zawierający jedynie dozwolony zakres informacji.
- Spark: bezpłatny plan Firebase z limitami, nie gwarancja bezpłatności na zawsze.
- GO/STOP: jawna decyzja o dopuszczeniu lub wstrzymaniu domeny po prototypie.
- U/P: decyzja zatwierdzona/propozycja. NOT RUN: test niewykonany.
## Rozwój
- XP: niewymienialne punkty doświadczenia, odrębne od rachunku punktowego.
- Odznaka: symboliczne osiągnięcie; ewentualna nagroda punktowa wymaga zgody.
- Premia: dodatkowe punkty przyznane przez rodzica z uzasadnieniem.
## Terminologia UI/UX
- Design system: tokeny i komponenty wielokrotnego użytku.
- Token: semantyczna wartość projektu, np. kolor primary lub odstęp.
- dp/sp: jednostki Android dla wymiarów i skalowalnego tekstu.
- TalkBack: systemowy czytnik ekranu Android.
- Deep link: odnośnik do widoku, nie dowód autoryzacji.
- Szkic: lokalne, niepotwierdzone dane formularza; nie jest operacją księgową.
- Stan nieznanego wyniku: brak potwierdzenia operacji, wymagający sprawdzenia istniejącego operationId.
