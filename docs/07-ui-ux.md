# UI/UX — specyfikacja SRS
Status: 40 decyzji U zatwierdzonych w ankiecie nr 4, 2026-12-28. P = propozycja wykonawcza do przeglądu. Dokumentacja, nie implementacja.
## Wymagania U
| ID | Wymaganie |
|---|---|
| FR-UI-01 | Styl hybrydowy: profesjonalna bankowość i przyjazna motywacja |
| FR-UI-02 | Zieleń i grafit |
| FR-UI-03 | Logo: symbol zadań, zarobków i wzrostu oraz napis TEG |
| FR-UI-04 | Motyw jasny, ciemny i systemowy |
| FR-UI-05 | Wspólny styl, przyjaźniejszy widok dziecka |
| FR-UI-06 | Brak maskotki |
| FR-UI-07 | Dolny pasek pięciu zakładek |
| FR-UI-08 | Dziecko: Start, Zadania, Bank, Rozwój, Więcej |
| FR-UI-09 | Rodzic: Start, Zadania, Bank, Rodzina, Więcej |
| FR-UI-10 | Ukrywać wyłączone funkcje, zachować dostęp do historii i zobowiązań |
| FR-UI-11 | Dzwonek w nagłówku z licznikiem nowych zdarzeń |
| FR-UI-12 | Wyszukiwanie i filtry zadań, operacji i zgłoszeń |
| FR-UI-13 | Start dziecka: rachunki, zadania, cele, ważne informacje |
| FR-UI-14 | Kafelki z ikoną, nazwą, wynagrodzeniem i dostępnością |
| FR-UI-15 | Aktywny panel zadania, licznik, zakończenie/anulowanie |
| FR-UI-16 | Jeden ekran zakończenia: komentarz, zdjęcia, podgląd |
| FR-UI-17 | Bank: osobne karty rachunków i historie |
| FR-UI-18 | Kantor: wybór liczby pełnych pakietów, podgląd |
| FR-UI-19 | Krótka animacja sukcesu, wyłączalna |
| FR-UI-20 | Start rodzica: kolejka, rachunki i statystyki |
| FR-UI-21 | Wspólna kolejka z filtrami rodzaju, dziecka i statusu |
| FR-UI-22 | Ocena zadania: szczegóły, zdjęcia, czas, historia, edycja punktów i decyzja |
| FR-UI-23 | Profil dziecka: Zadania, Finanse, Rozwój, Uprawnienia, Urządzenia |
| FR-UI-24 | Nowe zadanie: podstawowe pola i rozwijane zaawansowane |
| FR-UI-25 | Podsumowanie i potwierdzenie operacji finansowej przed księgowaniem |
| FR-UI-26 | Tylko indywidualne zatwierdzanie zgłoszeń |
| FR-UI-27 | Wbudowane awatary i inicjały |
| FR-UI-28 | Opcjonalny kolor dziecka |
| FR-UI-29 | Konfigurowalna widoczność wybranych kafelków Start |
| FR-UI-30 | Tryb podstawowy/zaawansowany zgodny z edukacją |
| FR-UI-31 | Opcjonalne dźwięki i wibracje |
| FR-UI-32 | Skalowanie tekstu zgodnie z Androidem |
| FR-UI-33 | Wysoki kontrast, TalkBack, opisy ikon, statusy niezależne od koloru |
| FR-UI-34 | Angielski domyślny i angielski domyślny i polski w MVP, gotowość na tłumaczenia |
| FR-UI-35 | Pionowy układ na telefonach |
| FR-UI-36 | Responsywny układ tabletów |
| FR-UI-37 | Krótki przewodnik możliwy do pominięcia |
| FR-UI-38 | Stały dyskretny wskaźnik offline i data ostatniej synchronizacji |
| FR-UI-39 | Lokalna pomoc kontekstowa i FAQ |
| FR-UI-40 | Material Design 3 z identyfikacją TEG |
## Zasady prezentacji
Jedna aplikacja i spójny system projektowy. Rola wynika z autoryzacji FAMILY. Dziecko ma przyjazną prezentację, bez infantylizacji, maskotki i rankingu. Tryb podstawowy upraszcza opis, nie ukrywa kosztów, warunków, sald ani zobowiązań. Tryb zaawansowany pokazuje szczegóły kalkulacji. Rachunki punktowe i walutowe nigdy nie są sumowane. Saldo zaksięgowane, dostępne, rezerwacje, cele wydzielone i zadłużenie odróżnione. Szacunki odsetek nie są saldem.
## Wspólny kontrakt stanów (P)
| Stan | Zachowanie |
|---|---|
| INITIAL / LOADING | Szkielet lub wskaźnik, zachować kontekst; nie pokazywać zera jako niezaładowanego salda |
| CONTENT | Dane z jednostką, stanem, czasem aktualności i dostępnymi akcjami |
| EMPTY | Wyjaśnienie i dozwolona akcja, odróżnić brak danych od braku wyników filtra |
| OFFLINE / STALE | Stały dyskretny pasek, ostatnia udana synchronizacja; odczyt cache i lokalne szkice, krytyczne akcje niedostępne |
| PARTIAL | Oznaczyć brakujące dane/zdjęcia, nie przedstawiać częściowego raportu jako pełnego |
| VALIDATION_ERROR | Komunikat przy polu oraz wskazanie sposobu poprawy; zachować wpisane dane |
| SUBMITTING | Zablokować ponowne wysłanie tej samej operacji; stan oczekiwania, nie sukces |
| UNKNOWN_OUTCOME | Brak odpowiedzi: sprawdzić wynik po operationId, nie tworzyć nowej operacji automatycznie |
| CONFLICT | Pobrać aktualny stan, wyjaśnić zmianę i umożliwić ponowne świadome działanie |
| ACCESS_DENIED / REVOKED | Nie ujawniać danych; wyczyścić niedozwolony widok, przekierować do bezpiecznego miejsca |
| ERROR / QUOTA | Czytelny błąd i ponowienie kiedy możliwe; bez płatnego fallbacku |
| SUCCESS | Wyłącznie po potwierdzeniu właściwego etapu; zgłoszenie nie oznacza akceptacji ani księgowania |
Wszystkie ekrany katalogu dziedziczą ten kontrakt. Brak internetu podczas zadania: licznik orientacyjny na podstawie potwierdzonego startu, szkic zakończenia; nie udawać potwierdzenia zakończenia. Po wznowieniu procesu odtworzyć stan z potwierdzonych danych. 
## Interakcje (P)
- Przyciski główne pojedyncze, akcje destrukcyjne opisane wprost, potwierdzenia proporcjonalne do skutków. Odrzucenie/zwrot z uzasadnieniem zgodnie z regułami TASK; brak zbiorczego zatwierdzania.
- Finanse: podgląd kwoty, jednostki, źródła, odbiorcy, kursu, wpływu na saldo i wymaganych zgód. Pierwsza zgoda przy podwójnej akceptacji nie jest księgowaniem; wypłata wymaga potwierdzenia fizycznego przekazania.
- Formularze zachowują szkice, pola zaawansowane ujawniane stopniowo; powrót z niezapisanymi zmianami wymaga ostrzeżenia. Filtry mają reset, wynik i stan pusty.
- Animacja sukcesu, dźwięki i wibracje respektują ustawienia i dostępność; brak animacji nie usuwa tekstowego potwierdzenia.
- Kafelki Start konfigurowalne, lecz aktywne zadanie, istotne oczekujące decyzje, zobowiązania i stan synchronizacji nie mogą zostać ukryte (P). Wyłączona funkcja nie daje nowych operacji; istniejące zobowiązania mają bezpieczną ścieżkę.
## Dane preferencji (P)
UiPreferences(memberId,theme,homeTileVisibility,soundEnabled,hapticEnabled,successAnimationEnabled); ChildAppearance(memberId,avatarKey,accentKey,educationMode); DeviceUiState(deviceId,onboardingSeen,lastRoute,localDrafts). Uprawnienia FAMILY; preferencje wyglądu nie zmieniają dostępu. Ustawienia wspólne per profil, stan lokalny per urządzenie (P).
## Dokumenty wykonawcze
[System projektowy](17-design-system.md), [katalog ekranów](18-screen-catalog.md), [nawigacja](19-navigation.md), [dostępność](20-accessibility.md). Testy AC-UI-01–24 w 12-testing.md. Makiety tekstowe są koncepcyjne; finalne logo, wizualne projekty pikselowe i testy na urządzeniach nie zostały wykonane. NFR-COST-01: bez płatnych fontów, bibliotek, usług graficznych i infrastruktury.

## Kontrakt lokalizacji — FR-UI-34 / DEC-031 (U: łatwe tłumaczenia)
- Wszystkie teksty dostarczane przez aplikację (menu, przyciski, etykiety, komunikaty, błędy, walidacja, powiadomienia, onboarding, pomoc, edukacja, opisy dostępności, raporty i eksporty) mają stabilne klucze w plikach językowych oddzielonych od kodu i logiki. Nie składać zdań z tłumaczonych fragmentów.
- Języki MVP: angielski (domyślny) i polski. Dodanie następnego języka przez przygotowanie zestawu tłumaczeń nie wymaga zmian logiki ani układów ekranów; przy zasobach kompilowanych wymaga nowego buildu APK. Domyślne angielskie i dodatkowe polskie zasoby są kompletne; brakujące tłumaczenie ma bezpieczny angielski fallback, bez pustych etykiet i kluczy widocznych użytkownikowi. Nie pobierać tłumaczeń z płatnych usług.
- Zachować nazwy i treści wpisane przez użytkowników bez automatycznego tłumaczenia. Statusy, enumy, identyfikatory i wartości księgi przechowywać niezależnie od języka; lokalizować jedynie prezentację. Daty, liczby, kwoty i liczby mnogie zgodnie z locale; język nie zmienia waluty rodziny, wartości księgowych ani strefy rozliczeń.
- Obsłużyć dłuższe teksty, znaki Unicode i odmiany liczebników; nie przycinać istotnych informacji. Przy dodawaniu języków RTL zweryfikować kierunek układu i tekstu. Angielski domyślny; wybór sposobu zmiany języka (systemowy i ewentualnie w aplikacji) oraz lista przyszłych języków pozostają do późniejszego ustalenia.
- Proponowany techniczny mechanizm (P, do kontraktu Android): res/values/strings.xml i plurals, oddzielne res/values-<kod>/strings.xml, np. values-pl; treści edukacyjne i FAQ jako lokalizowane zasoby. Stabilne klucze, opis kontekstu dla tłumacza, kontrola kompletności, zgodności parametrów i duplikatów. Nie wymagać zewnętrznego serwera ani automatycznego tłumaczenia w czasie działania.

DEC-032: angielski jest słownikiem bazowym i językiem domyślnym, polski dodatkowym językiem MVP. Zasoby bazowe values/ zawierają angielski; values-pl/ polski. Wcześniejsze ankiety zachowują historyczne odpowiedzi; obowiązuje DEC-032. 
