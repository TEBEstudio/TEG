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
