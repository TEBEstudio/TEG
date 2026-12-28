# Strategia testów
Status: plan, testy jeszcze niewykonane. U = oczekiwane wymaganie, P = proponowana kontrola do zatwierdzenia.
## FAMILY — testy akceptacyjne
| ID | Wejście/scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-FAM-01 | Instalacja tego samego APK na trzech telefonach; wybór ról | właściwy panel po autoryzacji, deklaracja roli nie daje dostępu |
| AC-FAM-02 | Google i nazwa/hasło; błędne hasło | poprawne logowanie osobno, odmowa błędnego |
| AC-FAM-03 | Kod i QR; domyślne 15 min, zmieniony czas, wygasły i odwołany kod | właściwy profil tylko dla ważnego zaproszenia |
| AC-FAM-04 | Dwa urządzenia zużywają ten sam kod równocześnie | najwyżej jedno powodzenie, brak częściowego członkostwa |
| AC-FAM-05 | Delegowany opiekun zatwierdza zadanie w swoim zakresie i poza nim | sukces tylko w zakresie |
| AC-FAM-06 | Próg 100 PLN, wniosek 100 i 100,01 (P: >) | odpowiednio jedna i dwie akceptacje |
| AC-FAM-07 | Ten sam rodzic z dwóch telefonów zatwierdza dwukrotnie | jedna zgoda, brak księgowania ponad próg |
| AC-FAM-08 | Druga osoba zatwierdza, retry, zmiana treści lub cofnięcie uprawnień | jeden zapis dla ważnych zgód; nieważne nie księgują |
| AC-FAM-09 | Wypłata z dwiema zgodami, bez wydania gotówki | brak obciążenia do potwierdzenia wydania |
| AC-FAM-10 | Prywatne finanse rodzeństwa, zmiana widoczności | odczyt wyłącznie dopuszczonych informacji, także bez UI |
| AC-FAM-11 | Wyłączona funkcja pożyczki | brak nowego wniosku, istniejący dług i historia dostępne |
| AC-FAM-12 | Dwa telefony jednego dziecka, odłączenie jednego | drugi działa; odłączony nie synchronizuje ani nie zapisuje |
| AC-FAM-13 | Zmiana telefonu, ponowne parowanie | ten sam profil, saldo i historia |
| AC-FAM-14 | Rodzic otwiera aplikację, opcjonalna dodatkowa blokada finansowa | PIN/biometria; odmowa bez odblokowania |
| AC-FAM-15 | Dziecko ponownie otwiera aplikację | automatyczna sesja, opcjonalna blokada zgodna z ustawieniem |
| AC-FAM-16 | Próba drugiego aktywnego profilu na urządzeniu lub w drugiej rodzinie | blokada modelu MVP, brak mieszania cache |
| AC-FAM-17 | Transfer właściciela: akceptacja, odmowa i równoległa próba | dokładnie jeden właściciel, historia zachowana |
| AC-FAM-18 | Odzyskanie Google i delegowany zastępca; nieuprawniona próba | odzyskanie wyłącznie zgodnie z bezpieczną procedurą |
| AC-FAM-19 | Dezaktywacja z historią i otwartymi wnioskami | brak nowych działań, jawne rozliczenie wniosków, historia zachowana |
| AC-FAM-20 | Trwałe usunięcie po ponownej autoryzacji | zgodnie z polityką usunięte dane/zdjęcia/kopie, brak ukrytej utraty salda |
| AC-FAM-21 | Offline szkic, operacja krytyczna, konflikt po synchronizacji | szkic zachowany, brak pozornego sukcesu, ponowna walidacja |
| AC-FAM-22 | Start rodzica i kopia ręczna, awaria Drive | status zgodny z wynikiem, brak fałszywej kopii |
| AC-FAM-23 | Odtworzenie prawidłowej i uszkodzonej kopii | integralna kopia przywracalna, uszkodzona odrzucona |
| AC-FAM-24 | Zdjęcie z prywatnym ACL, obcy użytkownik, odebranie uprawnienia | brak dostępu nieuprawnionego, brak publicznego linku |
| AC-FAM-25 | Retencja zdjęcia minęła, otwarte zgłoszenie | zgodnie z polityką, historia zadania bez utraty |
| AC-FAM-26 | Bezpośrednie próby odczytu/zapisu obcej rodziny i eskalacji roli | odmowa w usłudze |
| AC-FAM-27 | Przekroczenie darmowego limitu, wyłączony telefon właściciela | brak opłat i pozornego sukcesu; pozostałe urządzenia działają gdy usługa dostępna |

## Pozostałe moduły
TASK: AC-TASK-01–11 w [03-requirements.md](03-requirements.md). BANK: AC-EX, AC-BANK, AC-INT, AC-GROW, AC-TR, AC-LOAN, AC-COR, AC-REP, AC-SEC w [05-finances.md](05-finances.md).
P: testy jednostkowe reguł i kalkulacji, integracyjne reguł dostępu w emulatorze i na darmowej konfiguracji, testy współbieżności i retry, E2E na co najmniej dwóch urządzeniach Android, offline i odtworzenie. Dane syntetyczne. Każdy test wiąże identyfikator wymagania, wynik, wersję i dowód; brak wykonanych testów nie oznacza zaliczenia.
## Bramka architektoniczna
Przed implementacją domeny udowodnić bez płatnego billing: bezpieczne parowanie, logowanie nazwą i reset, odwoływalne sesje, izolację rodzin, podwójną zgodę, prywatny Drive w tym przypadek współdzielonego konta Google, kopię/odtworzenie, powiadomienia i naliczanie okresowe. Jeśli nie, zgłosić konflikt wymagań i alternatywę.

## Ankieta nr 3 — testy NOTIFICATIONS, REPORTS, GROW
| ID | Scenariusz | Oczekiwany wynik |
|---|---|---|
| AC-NOT-01 | Potwierdzona operacja i ponowienie synchronizacji | jedno zdarzenie na odbiorcę, brak podwójnego alertu na urządzeniu |
| AC-NOT-02 | Rodzic bez delegacji, dziecko obcej rodziny, cofnięte prawa | brak dostępu do zdarzenia i szczegółu |
| AC-NOT-03 | Wyłączona kategoria | brak alertu tej kategorii, historia operacji zachowana |
| AC-NOT-04 | Cisza 22–07, zdarzenie o 23 | skrzynka aktualizowana, alert wyciszony |
| AC-NOT-05 | Przypomnienia włączone, wniosek już rozpatrzony | brak kolejnego przypomnienia po weryfikacji stanu |
| AC-NOT-06 | Przeczytanie na drugim telefonie | stan członka zsynchronizowany |
| AC-NOT-07 | Zablokowany ekran, operacja finansowa | ogólny komunikat bez prywatnej treści |
| AC-NOT-08 | Brak zgody Android, brak sieci lub limit | skrzynka odzyskuje historię po synchronizacji; brak płatnego fallbacku |
| AC-REP3-01 | Zakres dnia, tygodnia, miesiąca, roku, własny, granica północy | poprawne przedziały w strefie rodziny |
| AC-REP3-02 | Zadanie z dwiema poprawkami | jedno wykonanie, dwa zdarzenia zwrotu, czas bez oczekiwania |
| AC-REP3-03 | Brak zaakceptowanych wykonań | brak średniej zamiast zera |
| AC-REP3-04 | Wymiana, pożyczka, wypłata, przelew | prawidłowe kategorie, brak podwójnego liczenia i mieszania jednostek |
| AC-REP3-05 | Rodzinny przelew wewnętrzny | nie zwiększa zewnętrznych przepływów rodziny |
| AC-REP3-06 | Porównanie rodzeństwa i delegacja | brak rankingu, tylko uprawnione dane |
| AC-REP3-07 | CSV i PDF, tekst zaczynający się od znaku formuły | lokalny eksport, bezpieczny CSV, zgodne sumy |
| AC-REP3-08 | Dwa urządzenia po końcu miesiąca i późniejsza korekta | spójne podsumowanie, deduplikacja zdarzenia, jawna aktualizacja |
| AC-REP3-09 | Niekompletny cache i niezaksięgowane odsetki | oznaczenie niepełności, brak pozornie pełnego wyciągu |
| AC-GROW3-01 | Osiągnięcia wyłączone / własna definicja | brak nowych nagród przy wyłączeniu, poprawna konfiguracja |
| AC-GROW3-02 | Dwa urządzenia wykrywają to samo osiągnięcie | jedna odznaka, najwyżej jeden wniosek o punkty |
| AC-GROW3-03 | Odrzucenie nagrody / podwójna akceptacja punktów przez retry | brak wypłaty przy odmowie; jedna przy zgodzie |
| AC-GROW3-04 | Premia bez uzasadnienia lub ujemna / poprawna premia | odmowa błędnej, poprawna z audytem i jednym wpisem |
| AC-GROW3-05 | Wymiana punktów przy aktywnych poziomach | XP nie maleje, saldo oddzielne |
| AC-GROW3-06 | Zmiana progu XP, wyłączenie poziomów | jawna zmiana, historia zachowana, brak rankingu |
| AC-GROW3-07 | Zmiana trybu edukacji offline | właściwe wyjaśnienia bez zewnętrznej usługi |
| AC-GROW3-08 | Kalkulator: saldo 1000, 5%, 30 dni w roku 365-dniowym | prognoza 4,11 przy założeniu BANK; brak księgowania |
| AC-GROW3-09 | Cel nieosiągalny, brak przyszłych wpłat i stopa 0 | czytelny komunikat, brak błędów liczbowych |
| AC-GROW3-10 | Kalkulator pożyczki 0% i oprocentowanej | zgodność z BANK, suma rat = kapitał + odsetki, brak uruchomienia |
| AC-GROW3-11 | Szacowane odsetki przed i po kapitalizacji | oddzielne od salda dostępnego, zgodna aktualizacja okresu |
| AC-GROW3-12 | Informacja zwrotna i próba odczytu przez rodzeństwo | prywatność, brak automatycznych punktów |

Testy są planem, nie wynikami. Testować również brak opłat przy limitach, brak prywatnych danych w alertach i eksportach, brak sekretów FCM w APK. Wyzwania, budżet i quizy wykluczone z zakresu testów MVP poza sprawdzeniem ich braku w interfejsie.
