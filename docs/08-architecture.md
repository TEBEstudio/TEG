# Architektura TEG

Status: propozycja do zatwierdzenia; 2026-12-28. Nie rozpoczynać implementacji na podstawie samego wyboru kandydata.

## Wymagania
Jedna aplikacja, różne role, izolacja rodzin, parowanie nazwą i kodem, synchronizacja przez internet również poza domem (propozycja), bez utrzymywania własnego serwera. Telefon rodzica nie powinien musieć pozostawać włączony. Dane finansowe i zadania wymagają autoryzacji oraz spójności przy równoczesnych operacjach.

## Wariant A — Google Drive
Zwykłe pliki współdzielone wymagają odpowiedniej autoryzacji Google; kod TEG sam nie nadaje dostępu. Ukryty appDataFolder nie pozwala współdzielić plików. Jeden wspólny JSON/SQLite z prawem zapisu dla dzieci nie zapewnia kontroli operacji ani bezpiecznych rozliczeń. Równoczesne nadpisanie może zgubić zmiany. Alternatywa: oddzielne skrzynki zgłoszeń i tylko rodzic zapisuje księgę, ale wymaga dodatkowego protokołu, autoryzacji, obsługi konfliktów i dostępności procesu rodzica. Drive rekomendowany do opcjonalnych kopii zapasowych/eksportu, nie jako główna baza.
Źródła: https://developers.google.com/workspace/drive/api/guides/appdata ; https://developers.google.com/workspace/drive/api/guides/api-specific-auth

## Wariant B — zarządzana usługa Firebase (rekomendowany kandydat)
Firebase Authentication + Cloud Firestore + Security Rules; klient komunikuje się bezpośrednio z zarządzaną usługą Google, bez własnego VPS, domeny i procesu stale uruchomionego w domu. Jedna logiczna przestrzeń familyId na rodzinę; uprawnienia egzekwowane po stronie usługi, domyślnie odmowa. Rodzic może logować się Google, dziecko używa zaproszenia i odrębnej tożsamości technicznej (kandydat: anonymous auth; bez osobnego konta Google). Mechanizm bezpiecznej realizacji kodu wymaga prototypu; jeśli reguły nie zapewnią atomowości, ograniczenia prób i ochrony sekretów, zastosować małą funkcję zarządzaną. Nie umieszczać kluczy administracyjnych w aplikacji.
- Firestore: dokumenty rodzin, członków, zaproszeń, zadań, wykonań, transakcji i powiadomień. Dziecko tworzy tylko dozwolone zgłoszenia i czyta swoje dane; rodzic zatwierdza. Transakcje atomowe, idempotencja, niezmienna historia księgowa, walidacja zmian w regułach lub zaufanej funkcji.
- Synchronizacja nasłuchami; offline widok z cache i wyraźnie oznaczone oczekujące operacje. Rezerwacje wyłączne, akceptacje i wymiany wymagają potwierdzenia online. Nie obiecywać skuteczności operacji offline.
- Zdjęcia: oddzielny magazyn plików z kontrolą dostępu; limity i koszt do weryfikacji. Powiadomienia wewnętrzne z nasłuchu, push w tle przez FCM/APNs i zaufany mechanizm wysyłki, bez sekretów w kliencie. Odsetki: deterministyczne okresy i idempotencja; wybrać naliczanie przy synchronizacji albo zarządzany harmonogram po analizie.
- Spark ma bezpłatne limity wybranych usług; nie gwarantować zerowych kosztów pełnego rozwiązania. Funkcje, magazyn zdjęć i harmonogramy mogą wymagać Blaze i konfiguracji rozliczeń. Przed decyzją zweryfikować aktualne warunki, koszty i limity. Alert budżetu nie jest twardym limitem.
- Kopie zapasowe: kontrolowany eksport rodzica na jego Google Drive (opcjonalnie szyfrowany), wersjonowanie, test odtworzenia, brak publicznych linków.
Źródła: https://firebase.google.com/docs/rules/rules-behavior ; https://firebase.google.com/docs/firestore/security/get-started ; https://firebase.google.com/docs/projects/billing/firebase-pricing-plans

## Wariant C — sieć lokalna/P2P
Bez zewnętrznej bazy, ale wymaga dostępności urządzenia nadrzędnego lub protokołu replikacji, trudniejszej komunikacji poza Wi-Fi, rozwiązywania konfliktów i dostarczania powiadomień. Nie rekomendowany jako domyślny MVP.

## Prototyp i kryteria wyboru
1. Sparować dziecko bez konta Google i drugiego rodzica; jednorazowy kod, wygaśnięcie, ochrona prób i odwołanie urządzenia.
2. Sprawdzić izolację dwóch rodzin i brak możliwości samodzielnej zmiany salda/roli przez dziecko.
3. Dwa telefony: jednoczesna rezerwacja wyłączna i dwukrotna akceptacja; maksymalnie jeden skuteczny zapis.
4. Synchronizacja przy wyłączonym telefonie właściciela, poza domowym Wi-Fi, odzyskanie po utracie internetu.
5. Zdjęcia, powiadomienia w tle, kopia/odtworzenie oraz kalkulacja kosztów.
6. Dopiero po wynikach zatwierdzić ADR, platformy, stos mobilny, schemat danych i wdrożenie.
Nie wybrano jeszcze konkretnego stosu aplikacji mobilnej, regionu danych ani planu rozliczeń.