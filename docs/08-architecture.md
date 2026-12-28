# Architektura TEG

Status: Firebase zaakceptowany jako preferowany kierunek MVP, 2026-12-28. Szczegóły techniczne i koszty wymagają weryfikacji prototypem. Nie rozpoczynać właściwej implementacji przed zakończeniem specyfikacji.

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

## Decyzja kierunkowa — 2026-12-28
Użytkownik preferuje prostotę oraz Firebase zamiast własnego serwera lub roju P2P. Android/Google Play jest wskazanym kontekstem dystrybucji, nie wyklucza innych platform. Konto Google może służyć rodzicowi do logowania, ale konto używane przez Sklep Play nie nadaje automatycznie roli w TEG. Dziecko może używać urządzenia z kontem Google rodzica; jego tożsamość TEG musi pozostać odrębna, ustanawiana poprzez zaproszenie. Preferowany model: jedna aplikacja, zarządzana wspólna baza Firestore, izolacja rodzin, lokalna pamięć podręczna, bez własnego serwera i bez zależności od dostępności telefonu rodzica. P2P nie jest planowane w MVP. Google Drive pozostaje opcjonalnym miejscem eksportu/kopii zapasowych. Do weryfikacji: koszty, bezpieczne parowanie, powiadomienia, zdjęcia i naliczanie odsetek; nie gwarantować bezpłatności.

## NFR-COST-01 — zerowy koszt utrzymania (wiążące wymaganie, 2026-12-28)
Koszt infrastruktury TEG ma wynosić 0 zł; nie akceptować automatycznie naliczanych opłat ani uzależniać podstawowych funkcji od płatnego planu. Ta decyzja ma pierwszeństwo przed wcześniejszą preferencją Firebase. Firebase pozostaje kandydatem wyłącznie w konfiguracji Spark bez aktywnego Cloud Billing. Aktualna dokumentacja Google potwierdza bezpłatne limity Firestore (50 000 odczytów i 20 000 zapisów dokumentów dziennie na projekt) oraz wymóg Blaze dla Cloud Storage. Nie mylić bezpłatnego limitu Blaze z gwarancją zerowych kosztów. Cloud Functions w Firebase również nie są rozwiązaniem do wdrożenia na Spark. Zdjęcia, bezpieczne parowanie i powiadomienia w tle wymagają alternatywy; naliczanie odsetek można rozważyć przy synchronizacji z atomowym, idempotentnym rozliczeniem okresów. Nie usuwać uzgodnionych funkcjonalności bez uzgodnienia. Zbadać alternatywne bezpłatne usługi lub rozwiązanie hybrydowe (np. Google Drive do zdjęć, z weryfikacją autoryzacji i prywatności), limity, zasady nieaktywności oraz możliwość migracji. Nie obiecywać trwałej bezpłatności dostawcy. Przy przekroczeniu limitu aplikacja ma informować o niedostępności, nie przechodzić automatycznie na plan płatny. Kryterium akceptacji: wszystkie funkcje MVP działają bez aktywowania płatnych rozliczeń; jeśli nie, odrzucić architekturę lub zaproponować zmianę do akceptacji. Źródła: https://firebase.google.com/docs/storage/faqs-storage-changes-announced-sept-2024 ; https://firebase.google.com/docs/projects/billing/firebase-pricing-plans ; https://firebase.google.com/pricing/ .
