# Zatwierdzone reguły wykonawcze OD-R01–10
DEC-029, U: użytkownik zaakceptował wszystkie 10 grup bez uwag. 92 reguły uzupełniają 260 odpowiedzi, nie są kolejnymi 92 odpowiedziami ankiety. Wcześniejsze U zachowane, szczegóły P zastąpione w zakresie tej akceptacji. DEC-027, NFR-COST-01 i BR6-90 bez zmian. Rekomendacja techniczna AES-256-GCM pozostaje warunkowa względem G09. Brak implementacji i prototypu.
## OD-R01 — Zgody
| ID | Reguła U |
|---|---|
| R01-01 | Próg pojedynczy przekroczony tylko gdy kwota > próg. |
| R01-02 | Próg dzienny indywidualnie dla dziecka. |
| R01-03 | Sumuj kwoty typów objętych polityką dzienną niezależnie od rodzaju. |
| R01-04 | Uwzględnij zaksięgowane operacje i oczekujące rezerwacje danego dnia. |
| R01-05 | Dzień w strefie rodziny. |
| R01-06 | Zaostrzenie polityki wymaga ponownej weryfikacji oczekujących wniosków. |
| R01-07 | Złagodzenie nie usuwa wymaganej drugiej zgody z istniejącego wniosku. |
| R01-08 | Automatyczna spłata bez każdorazowej zgody tylko po wcześniejszej akceptacji mechanizmu zgodnie z polityką zgód. |
| R01-09 | Błąd zapisu po fizycznym wydaniu gotówki rozlicz indywidualnie bez ponownego wydania. |

## OD-R02 — Zadania
| ID | Reguła U |
|---|---|
| R02-01 | Slot aktywności zajmuje tylko IN_PROGRESS. |
| R02-02 | Oczekiwanie na ocenę nie blokuje innego zadania dziecka. |
| R02-03 | Wznowienie poprawki wymaga wolnego slotu. |
| R02-04 | Limit czasu obejmuje sumę wszystkich odcinków pracy. |
| R02-05 | Oczekiwanie na ocenę/poprawkę nie zużywa czasu pracy. |
| R02-06 | Wygaśnięcie po osiągnięciu limitu aktywnego czasu. |
| R02-07 | Rodzic może anulować zgłoszenie oczekujące na ocenę z obowiązkowym uzasadnieniem. |
| R02-08 | Dziecko może wycofać wykonanie przed finalną decyzją. |
| R02-09 | Bez przedłużania limitu rozpoczętego wykonania w MVP. |
| R02-10 | Zaakceptowane bezpłatne wykonanie daje 1 XP jeśli włączone, zero punktów wymienialnych. |

## OD-R03 — Granice
| ID | Reguła U |
|---|---|
| R03-01 | Przyjąć tabelę limitów poniżej. |
| R03-02 | Pieniądze jako całkowita liczba najmniejszych jednostek. |
| R03-03 | Sprawdzana arytmetyka całkowita lub dokładna dziesiętna; bez Float/Double dla finansów. |
| R03-04 | Długość tekstu w punktach kodowych Unicode po NFC. |
| R03-05 | Usuń zbędne spacje z początku/końca nazw. |
| R03-06 | Przekroczenie limitu blokuje operację; bez automatycznego obcinania. |
| R03-07 | Kapitalizacja przekraczająca limit salda pozostaje nierozliczona do rozwiązania problemu, bez utraty odsetek ani dzielenia wpisów. |

## OD-R04 — Retencja
| ID | Reguła U |
|---|---|
| R04-01 | Retencja zdjęć od ostatecznej decyzji. |
| R04-02 | Otwarte zgłoszenia chronione przed automatycznym sprzątaniem. |
| R04-03 | Automatyczna kopia przy starcie rodzica jeśli dane zmienione i od poprawnej kopii min. 24 h. |
| R04-04 | Ręczna kopia niezależnie od interwału. |
| R04-05 | Domyślny limit miejsca kopii 250 MB, konfigurowalny przez właściciela. |
| R04-06 | Starsze kopie usuwaj dopiero po zapisaniu i zweryfikowaniu nowej poprawnej. |
| R04-07 | Nie usuwaj jedynej poprawnej kopii automatycznie. |
| R04-08 | Brak zakupu przestrzeni; pokaż problem. |
| R04-09 | Kopia strukturalna nie musi zawierać zdjęć; manifest wskazuje obecność/brak. |
| R04-10 | Zbędne lokalne dane tymczasowe usuń po 30 dniach; nie usuwaj automatycznie niezapisanych szkiców. |
| R04-11 | Szyfrowanie uwierzytelnione; rekomendowany AES-256-GCM, losowy klucz odzyskiwania o wysokiej entropii. |

## OD-R05 — Prywatność
| ID | Reguła U |
|---|---|
| R05-01 | Właściciel może zgłosić sprzeciw w okresie ochronnym po silnej autoryzacji. |
| R05-02 | Sprzeciw blokuje automatyczną finalizację odzyskania. |
| R05-03 | Po 72 h zastępca ponownie potwierdza tożsamość. |
| R05-04 | Dezaktywacja odwołuje sesje i blokuje nowe działania. |
| R05-05 | Trwałe usunięcie wymaga rozliczenia zobowiązań, środków i oczekujących wniosków albo jawnej procedury ich rozliczenia; BR6-62 zachowuje wymóg uprzedniego rozliczenia zobowiązań. |
| R05-06 | Pseudonimizuj niezbędną historię finansową w prawnie dopuszczalnym zakresie bez nadpisywania transakcji. |
| R05-07 | Likwidacja rodziny wymaga wpisania jej nazwy, ponownej autoryzacji i potwierdzenia skutków. |
| R05-08 | Raport usuwania wskazuje także zasoby nieusunięte. |
| R05-09 | Przy podejrzeniu przejęcia konta umożliw odłączenie sesji, zmianę danych dostępowych i przegląd zdarzeń bezpieczeństwa. |

## OD-R06 — Raporty
| ID | Reguła U |
|---|---|
| R06-01 | Zarobione punkty: zadania, premie, zaakceptowane nagrody punktowe. |
| R06-02 | Wpłaty zewnętrzne: potwierdzone wpłaty. |
| R06-03 | Wydatki zewnętrzne: potwierdzone wypłaty także z celów. |
| R06-04 | Odsetki: tylko zaksięgowane. |
| R06-05 | Kantor osobno, nie wpłata zewnętrzna. |
| R06-06 | Pożyczki: osobno uruchomiony kapitał, spłaty i odsetki. |
| R06-07 | Korekty osobno z referencją oryginału. |
| R06-08 | Cele: historyczna alokacja na koniec okresu. |
| R06-09 | Dług: kapitał i należne odsetki na koniec okresu. |
| R06-10 | Wersja raportu: numer, okres, czas wygenerowania i stan danych. |

## OD-R07 — GROW
| ID | Reguła U |
|---|---|
| R07-01 | Osiem typów kryteriów z katalogu poniżej. |
| R07-02 | Rodzic konfiguruje nazwy, progi, odznaki i opcjonalne nagrody. |
| R07-03 | Dziesięć domyślnych poziomów XP poniżej. |
| R07-04 | Progi rosną ściśle, bez powtórzeń. |
| R07-05 | Stan włączenia XP oceniany przy akceptacji wykonania. |
| R07-06 | Wyłączenie nie anuluje automatycznie wcześniej zgłoszonej nagrody. |
| R07-07 | Zmiana definicji nie przyznaje ponownie tej samej odznaki. |
| R07-08 | Kryteria z potwierdzonych zdarzeń, bez naliczania wstecz za okres wyłączenia. |

## OD-R08 — Kapitalizacja
| ID | Reguła U |
|---|---|
| R08-01 | Strefa z urządzenia właściciela przy konfiguracji i jawne potwierdzenie. |
| R08-02 | Identyfikator strefy IANA. |
| R08-03 | Data efektywna kapitalizacji pierwszy dzień następnego miesiąca. |
| R08-04 | Faktyczny czas zapisu osobno. |
| R08-05 | Przed następną krytyczną operacją finansową rozlicz wymagane zaległe kapitalizacje. |
| R08-06 | Bez dowolnego wstecznego datowania ręcznych transakcji. |
| R08-07 | Zmiana czasu letniego/zimowego nie zmienia liczby dni odsetkowych. |
| R08-08 | Zmiana strefy nie otwiera ponownie rozliczonych dni ani nie liczy ich dwukrotnie. |

## OD-R09 — Pożyczki
| ID | Reguła U |
|---|---|
| R09-01 | ACT/ACT także dla pożyczek. |
| R09-02 | Dokładne odsetki dzienne od niespłaconego kapitału. |
| R09-03 | HALF_UP przy ustaleniu należnych odsetek na dzień rozliczenia, różnica zaokrąglenia przenoszona. |
| R09-04 | Przy zamknięciu końcowe zaokrąglenie odsetek i zamknięcie reszty ułamkowej. |
| R09-05 | Reszta podziału kapitału przypisana ostatniej racie. |
| R09-06 | Minimalna część kapitałowa raty 0,01 jednostki waluty. |
| R09-07 | Zachowaj pierwotny dzień miesiąca jako kotwicę. |
| R09-08 | Odrzuć spłatę ponad całkowite aktualne zobowiązanie. |
| R09-09 | Wcześniejsza spłata rozlicza odsetki do dnia poprzedzającego spłatę. |
| R09-10 | Wiele zaległych rat: chronologicznie, z pierwszeństwem należnych odsetek przed kapitałem. |

## OD-R10 — Korekty i cele
| ID | Reguła U |
|---|---|
| R10-01 | Korekty całkowite i częściowe. |
| R10-02 | Suma korekt odwracających nie przekracza korygowalnej wartości oryginału. |
| R10-03 | Korekta wymiany/przelewu obejmuje atomowo wszystkie powiązane wpisy. |
| R10-04 | Korekta pożyczki zachowuje spójność kapitału, odsetek i spłat. |
| R10-05 | Oczekująca korekta nie zmniejsza salda przed zatwierdzeniem i księgowaniem. |
| R10-06 | Wniosek wypłaty z celu blokuje część alokacji, bez ponownego obciążenia ogólnego dostępnego salda. |
| R10-07 | Zablokowanych środków celu nie wolno zwolnić ani użyć do innej wypłaty. |
| R10-08 | Anulowanie wypłaty z celu przywraca dostępność w celu, nie ogólnym saldzie. |
| R10-09 | Zamknięcie celu z alokacją wymaga zwolnienia za zgodą lub rozliczenia wypłaty. |
| R10-10 | Korekty raportuj w okresie zaksięgowania z odniesieniem do oryginału. |
## Tabela R03-01
| Parametr | Wartość |
|---|---:|
| Saldo pieniężne rachunku | 1 000 000,00 |
| Łączny kapitał długu dziecka | 1 000 000,00 |
| Nagroda pojedynczego zadania | maks. 1 000 000 pkt |
| Punkty w pakiecie | maks. 1 000 000 |
| Wartość pieniężna pakietu | min. 0,01 |
| Pakiety we wniosku | maks. 10 000 |
| Operacja pieniężna | min. 0,01 |
| Dodatnia nagroda | min. 1 pkt |
| Dokładność stopy | 0,01 pp |
| Limit wynagradzanych wykonań/okres | maks. 10 000 |
Granice walutowe w walucie rodziny. Dotychczasowe maks. pojedynczej operacji 100 000 jednostek, saldo punktowe 1 mld, stopa 100% pozostają. Brak nagrody jest odrębnym przypadkiem 0 pkt.
## Katalog R07-01
Pierwsze zaakceptowane zadanie; liczba zaakceptowanych zadań; łączny zaakceptowany czas pracy; zarobione punkty; osiągnięcie salda; ukończenie celu; całkowita spłata pożyczki; ręczne przyznanie. Domyślne progi XP poziomów 1–10: 0,10,25,50,100,200,350,500,750,1000. Brak rankingów.
## Dodatkowe warunki zaakceptowanego pakietu
Wniosek wymagający dwóch zgód nie traci wymogu po północy ani anulowaniu innego wniosku. Raport PDF/CSV już wyeksportowany nie jest nadpisywany automatycznie. Odzyskanie: powiadom właściciela i uprawnionych, sprawdź brak sprzeciwu oraz aktualne prawa po 72 h; transfer infrastruktury oddzielnie. Brak gwarancji zdalnego usunięcia offline. Przegląd prawny przed publicznym wydaniem.
