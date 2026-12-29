# Macierz śledzenia wymagań
Status: statyczne powiązania robocze, nie dowód pełnego pokrycia. Mapowanie 170 odpowiedzi na wymagania w 27-final-audit.md; korekta AR-09 w DEC-027 zastępuje poprzednią odpowiedź bez zwiększania liczby pytań. Poniżej 176 wierszy: wymagania domenowe i techniczne, TASK sprzed ankiet oraz NFR. MAP = istnieje powiązany test/odbiór, nie dowód kompletności; PARTIAL = potrzebne rozszerzenie; OPEN = zależność od decyzji; DEFERRED = etap II. Wszystkie testy NOT RUN. Skróty zakresów (np. AC-FAM-06–09 lub AC-UI-01/02) dziedziczą prefiks. Źródła to numery dokumentów. Wiersz wskazuje reprezentatywne testy i pakiety; przed każdym małym PR zweryfikować pełne pokrycie.
| Wymaganie | Źródło | UC/kontrakt | Reguła/odniesienie | Test/odbiór | Backlog | Status |
|---|---|---|---|---|---|---|
| FR-BANK-01 | 05 | UC-BANK-006 | BR-BANK-01 | AC-UI-08, AC-INT-03 | M3-01 | PARTIAL: GAP-01 |
| FR-EX-01 | 05 | UC-EX-001 | BR-BANK-02 | AC-EX-01–04 | M3-01 | MAP |
| FR-EX-02 | 05 | UC-EX-001 | BR-BANK-02 | AC-EX-01, AC-UI-08 | M3-01 | MAP |
| FR-EX-03 | 05 | UC-EX-001 | BR-BANK-02 | AC-EX-02 | M3-01 | MAP |
| FR-BANK-02 | 05 | UC-BANK-001 | BR-BANK-03 | AC-BANK-01, AC-FAM-08 | M3-02 | PARTIAL: GAP-02 |
| FR-BANK-03 | 05 | UC-BANK-002 | BR-BANK-03 | AC-BANK-02–04, AC-FAM-09 | M3-02 | MAP |
| FR-BANK-04 | 05 | UC-BANK-003 | BR-BANK-04/05 | AC-INT-01–04, G07, AC-BR6-13–16 | M3-04 | OPEN: OD-R08 / G07 |
| FR-GROW-01 | 05 | UC-GROW-001 | BR-BANK-06/08 | AC-GROW-01, AC-BR6-23 | M3-03 | OPEN: OD-R10 |
| FR-BANK-05 | 05 | UC-BANK-004 | BR-BANK-06/08 | AC-TR-01/02, AC-BR6-24 | M3-03 | MAP; NOT RUN |
| FR-LOAN-01 | 05 | UC-LOAN-001 | BR-BANK-07/08 | AC-LOAN-01/02, G07 | M3-05 | OPEN: OD-05 |
| FR-LOAN-02 | 05 | UC-LOAN-002 | BR-BANK-07/08 | AC-LOAN-02/03/05 | M3-05 | OPEN: OD-05 |
| FR-LOAN-03 | 05 | UC-LOAN-002 | BR-BANK-07/08 | AC-LOAN-04, G07 | M3-05 | OPEN: OD-05 |
| FR-BANK-06 | 05 | UC-BANK-005 | BR-BANK-09 | AC-COR-01, AC-SEC-01, AC-BR6-25 | M3-05 | OPEN: OD-R10 |
| FR-BANK-07 | 05 | UC-BANK-006, UC-REP-003/004 | BR-REP-01 | AC-REP-01, AC-REP3-07/08 | M4-01 | MAP |
| FR-FAM-01 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-05/26 | M1-05 | MAP |
| FR-FAM-02 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-05/26 | M1-05 | MAP |
| FR-FAM-03 | 02 | UC-FAMILY-001 | BR-FAM-01 | AC-FAM-16/26 | M1-04 | MAP |
| FR-FAM-04 | 02 | UC-FAMILY-002 | BR-FAM-02 | AC-FAM-03 | M1-04 | PARTIAL: GAP-03 |
| FR-FAM-05 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-05 | M1-05 | MAP |
| FR-FAM-06 | 02 | UC-FAMILY-005 | BR-FAM-05/06 | AC-FAM-06–09, AC-BR6-02–04 | M3-02 | OPEN: OD-R01 |
| FR-FAM-07 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-10 | M1-05 | MAP |
| FR-FAM-08 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-10 | M1-05 | PARTIAL: GAP-03 |
| FR-FAM-09 | 02 | UC-FAMILY-004 | BR-FAM-02 | AC-FAM-11, AC-BR6-01 | M1-05 | MAP; NOT RUN |
| FR-FAM-10 | 02 | UC-FAMILY-001 | BR-FAM-01 | AC-FAM-01 | M1-04 | MAP |
| FR-FAM-11 | 02 | UC-FAMILY-001 | BR-FAM-01 | AC-FAM-01 | M1-04 | MAP |
| FR-FAM-12 | 02 | UC-FAMILY-001 | BR-FAM-03 | AC-FAM-02 | M1-04 | MAP |
| FR-FAM-13 | 02 | UC-FAMILY-002 | BR-FAM-03 | AC-FAM-03/04 | M1-04 | MAP |
| FR-FAM-14 | 02 | UC-FAMILY-002 | BR-FAM-03 | AC-FAM-03/04 | M1-04 | MAP |
| FR-FAM-15 | 02 | UC-FAMILY-003 | BR-FAM-03 | AC-FAM-15 | M1-04 | MAP |
| FR-FAM-16 | 02 | UC-FAMILY-003 | BR-FAM-03 | AC-FAM-14 | M1-04 | MAP |
| FR-FAM-17 | 02 | UC-FAMILY-003 | BR-FAM-03 | AC-FAM-12/13 | M1-04 | PARTIAL: GAP-04 |
| FR-FAM-18 | 02 | UC-FAMILY-003 | BR-FAM-03 | AC-FAM-16 | M1-04 | MAP |
| FR-FAM-19 | 02 | UC-FAMILY-003 | BR-FAM-03 | AC-FAM-12/13 | M1-04 | MAP |
| FR-FAM-20 | 02 | UC-FAMILY-006 | BR-FAM-04 | AC-FAM-18, AC-BR6-41 | M1-04 | OPEN: OD-R05 / G05 |
| FR-FAM-21 | 02 | UC-FAMILY-007 | BR-FAM-04 | AC-FAM-19/20, AC-BR6-33 | M1-04 | OPEN: OD-R05 |
| FR-FAM-22 | 02 | UC-FAMILY-006 | BR-FAM-04 | AC-FAM-17, AC-BR6-40 | M1-04 | OPEN: G05/G14 |
| FR-FAM-23 | 02 | UC-FAMILY-008 | BR-DATA-01–03 | AC-FAM-21 | M1-03 | MAP |
| FR-FAM-24 | 02 | UC-FAMILY-008 | BR-DATA-01–03 | AC-FAM-22/23 | M1-05 | MAP |
| FR-FAM-25 | 02 | UC-FAMILY-008 | BR-DATA-01–03 | AC-FAM-25, AC-BR6-30 | M1-05 | OPEN: OD-R04 |
| FR-FAM-26 | 02 | UC-FAMILY-008 | BR-DATA-01–03 | AC-FAM-24/26, G08/G14 | M1-05 | OPEN: G08/G14 |
| FR-TASK-01 | 03 | UC-TASK-001 | BR-TASK-01 | AC-TASK-01/03 | M2-01 | MAP |
| FR-TASK-02 | 03 | UC-TASK-001 | BR-TASK-02 | AC-TASK-02/10 | M2-02 | MAP |
| FR-TASK-03 | 03 | UC-TASK-001 | BR-TASK-01/02 | AC-TASK-02/03 | M2-02 | MAP |
| FR-TASK-04 | 03 | UC-TASK-001 | BR-TASK-02 | AC-TASK-05/10, AC-BR6-08/11 | M2-02 | OPEN: OD-R02 |
| FR-TASK-05 | 03 | UC-TASK-001 | BR-TASK-03 | AC-TASK-06 | M2-02 | MAP |
| FR-TASK-06 | 03 | UC-TASK-001 | BR-TASK-03/05 | AC-TASK-04/07/08 | M2-03 | MAP |
| FR-TASK-07 | 03 | UC-TASK-001 | BR-TASK-05 | AC-TASK-04/07/11, AC-BR6-07/08 | M2-03 | OPEN: OD-R02 |
| FR-TASK-08 | 03 | UC-TASK-002 | BR-TASK-04 | AC-TASK-09, AC-BR6-12 | M2-01 | PARTIAL: GAP-05 |
| FR-TASK-09 | 03 | UC-TASK-001/002 | BR-TASK-05 | AC-TASK-07/09, AC-UI-04/09 | M2-01 | PARTIAL: GAP-05 |
| FR-NOT-01 | 14 | UC-NOT-001 | BR-NOT-01 | AC-NOT-01/07/08, G10 | M2-04 | MAP |
| FR-NOT-02 | 14 | UC-NOT-002 | BR-NOT-01 | AC-NOT-03 | M2-04 | MAP |
| FR-NOT-03 | 14 | UC-NOT-002 | BR-NOT-01 | AC-NOT-03 | M2-04 | MAP |
| FR-NOT-04 | 14 | UC-NOT-002 | BR-NOT-01 | AC-NOT-04 | M2-04 | MAP |
| FR-NOT-05 | 14 | UC-NOT-004 | BR-NOT-01 | AC-NOT-05 | M2-04 | PARTIAL: GAP-06 |
| FR-NOT-06 | 14 | UC-NOT-003 | BR-NOT-01 | AC-NOT-06 | M2-04 | PARTIAL: GAP-06 |
| FR-NOT-07 | 14 | UC-NOT-001 | BR-NOT-01 | AC-NOT-07 | M2-04 | MAP |
| FR-REP-01 | 15 | UC-REP-001 | BR-REP-01 | AC-REP3-02/03/04/09 | M4-01 | MAP |
| FR-REP-02 | 15 | UC-REP-001 | BR-REP-01 | AC-REP3-01 | M4-01 | MAP |
| FR-REP-03 | 15 | UC-REP-002 | BR-REP-01 | AC-REP3-05/06 | M4-01 | MAP |
| FR-REP-04 | 15 | UC-REP-002 | BR-REP-01 | AC-REP3-06 | M4-01 | MAP |
| FR-REP-05 | 15 | UC-REP-001 | BR-REP-01 | AC-REP3-02/03 | M4-01 | PARTIAL: GAP-07 |
| FR-REP-06 | 15 | UC-REP-001 | BR-REP-01 | AC-REP3-02 | M4-01 | PARTIAL: GAP-07 |
| FR-REP-07 | 15 | UC-REP-001 | BR-REP-01 | AC-REP3-07 | M4-01 | PARTIAL: GAP-07 |
| FR-REP-08 | 15 | UC-REP-003 | BR-REP-01 | AC-REP3-07 | M4-01 | MAP |
| FR-REP-09 | 15 | UC-REP-004 | BR-REP-01 | AC-REP3-08/09 | M4-01 | MAP |
| FR-GROW-02 | 16 | UC-GROW-002 | BR-GROW-01 | AC-GROW3-01/02 | M4-02 | MAP |
| FR-GROW-03 | 16 | UC-GROW-002 | BR-GROW-01 | AC-GROW3-01, AC-BR6-36 | M4-02 | PARTIAL: OD-R07 / GAP-10 |
| FR-GROW-04 | 16 | UC-GROW-002 | BR-GROW-01 | AC-GROW3-02/03 | M4-02 | MAP |
| FR-GROW-05 | 16 | UC-GROW-003 | BR-GROW-01 | AC-GROW3-04 | M4-02 | MAP |
| FR-GROW-06 | 16 | Etap II | BR-GROW-01 | kontrola braku w MVP | ETAP II | DEFERRED |
| FR-GROW-07 | 16 | UC-GROW-004 | BR-GROW-01 | AC-GROW3-05/06, AC-BR6-37/38 | M4-02 | PARTIAL: OD-R07 / GAP-10 |
| FR-GROW-08 | 16 | UC-GROW-004 | BR-GROW-01 | AC-GROW3-06, AC-BR6-36–38 | M4-02 | PARTIAL: GAP-10 |
| FR-GROW-09 | 16 | UC-GROW-003 | BR-GROW-01 | AC-GROW3-04, AC-BR6-38 | M4-02 | PARTIAL: GAP-10 |
| FR-GROW-10 | 16 | UC-GROW-005 | BR-GROW-02 | AC-GROW3-07 | M4-03 | MAP |
| FR-GROW-11 | 16 | UC-GROW-005 | BR-GROW-02 | AC-GROW3-07 | M4-03 | MAP |
| FR-GROW-12 | 16 | UC-GROW-006 | BR-GROW-02 | AC-GROW3-08/09 | M4-03 | MAP |
| FR-GROW-13 | 16 | UC-GROW-007 | BR-GROW-02 | AC-GROW3-10 | M4-03 | MAP |
| FR-GROW-14 | 16 | Etap II | BR-GROW-02 | kontrola braku w MVP | ETAP II | DEFERRED |
| FR-GROW-15 | 16 | Etap II | BR-GROW-02 | kontrola braku w MVP | ETAP II | DEFERRED |
| FR-GROW-16 | 16 | UC-GROW-008 | BR-GROW-02 | AC-GROW3-11 | M4-03 | MAP |
| FR-GROW-17 | 16 | UC-GROW-009 | BR-GROW-02 | AC-GROW3-12 | M4-03 | MAP |
| FR-UI-01 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | MAP |
| FR-UI-02 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | MAP |
| FR-UI-03 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | PARTIAL: GAP-08 |
| FR-UI-04 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | MAP |
| FR-UI-05 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | MAP |
| FR-UI-06 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | MAP |
| FR-UI-07 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-02 | M1-02, M5-01 | MAP |
| FR-UI-08 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-02 | M1-02, M5-01 | MAP |
| FR-UI-09 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-02 | M1-02, M5-01 | MAP |
| FR-UI-10 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-03 | M1-02, M5-01 | MAP |
| FR-UI-11 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-02 | M1-02, M5-01 | PARTIAL: GAP-08 |
| FR-UI-12 | 07,17–20 | kontrakt UI/nawigacja | 07: zasady prezentacji i interakcji | AC-UI-04 | M1-02, M5-01 | MAP |
| FR-UI-13 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-05 | M5-01 | MAP |
| FR-UI-14 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-05 | M5-01 | PARTIAL: GAP-08 |
| FR-UI-15 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-06 | M5-01 | MAP |
| FR-UI-16 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-07 | M5-01 | MAP |
| FR-UI-17 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-08 | M5-01 | MAP |
| FR-UI-18 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-08 | M5-01 | MAP |
| FR-UI-19 | 07,17–20 | C-01–19 | 07: zasady prezentacji i interakcji | AC-UI-21 | M5-01 | PARTIAL: GAP-08 |
| FR-UI-20 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-09 | M5-01 | PARTIAL: GAP-08 |
| FR-UI-21 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-09 | M5-01 | MAP |
| FR-UI-22 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-10 | M5-01 | MAP |
| FR-UI-23 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-11 | M5-01 | MAP |
| FR-UI-24 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-12 | M5-01 | MAP |
| FR-UI-25 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-13 | M5-01 | MAP |
| FR-UI-26 | 07,17–20 | P-01–16 | 07: zasady prezentacji i interakcji | AC-UI-14 | M5-01 | MAP |
| FR-UI-27 | 07,17–20 | COM-09 / P-19 | 07: zasady prezentacji i interakcji | AC-UI-15 | M5-01 | PARTIAL: GAP-08 |
| FR-UI-28 | 07,17–20 | COM-09 / P-19 | 07: zasady prezentacji i interakcji | AC-UI-15 | M5-01 | PARTIAL: GAP-08 |
| FR-UI-29 | 07,17–20 | COM-09 / P-19 | 07: zasady prezentacji i interakcji | AC-UI-15 | M5-01 | MAP |
| FR-UI-30 | 07,17–20 | COM-09 / P-19 | 07: zasady prezentacji i interakcji | AC-UI-15 | M5-01 | MAP |
| FR-UI-31 | 07,17–20 | COM-09 / P-19 | 07: zasady prezentacji i interakcji | AC-UI-21 | M5-01 | MAP |
| FR-UI-32 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-17 | M1-02, M5-01 | MAP |
| FR-UI-33 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-18/19/20 | M1-02, M5-01 | MAP |
| FR-UI-34 | 03,07,08,17,20 / DEC-031 | wszystkie widoki i treści systemowe | oddzielne słowniki; angielski fallback; niezależne kody domenowe | AC-UI-22 (rozszerzony) | M1-02, M5-01 | MAP / NOT RUN |
| FR-UI-35 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-22 | M1-02, M5-01 | PARTIAL: GAP-08 |
| FR-UI-36 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-22 | M1-02, M5-01 | PARTIAL: GAP-08 |
| FR-UI-37 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-23 | M1-02, M5-01 | MAP |
| FR-UI-38 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-24 | M1-02, M5-01 | MAP |
| FR-UI-39 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-23 | M1-02, M5-01 | MAP |
| FR-UI-40 | 07,17–20 | A11Y / COM-06/10 | 07: zasady prezentacji i interakcji | AC-UI-01 | M1-02, M5-01 | PARTIAL: GAP-08 |
| AR-01 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-02 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-03 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M1-01 | MAP |
| AR-04 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-05 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-06 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-07 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01/G06/G07 | P0-01/04/05; M2-03 | MAP |
| AR-08 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01/G14 | P0-01/09; M1-04 | MAP |
| AR-09 | 08,21–26 | ADR / bramka | BR-FAM-01 | G14 | P0-09; M1-04 | MAP |
| AR-10 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01/G09 | P0-01/06; M1-03 | PARTIAL: GAP-09 |
| AR-11 | 08,21–26 | ADR / bramka | 08: decyzja AR | G06 | P0-04; M2-03 | MAP |
| AR-12 | 08,21–26 | ADR / bramka | 08: decyzja AR | G09/G11 | P0-06/07; M1-03 | PARTIAL: GAP-09 |
| AR-13 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01/G12 | P0-01/10; M1-03 | MAP |
| AR-14 | 08,21–26 | ADR / bramka | 08: decyzja AR | G02 | P0-02; M1-04 | MAP |
| AR-15 | 08,21–26 | ADR / bramka | 08: decyzja AR | G03 | P0-03; M1-04 | MAP |
| AR-16 | 08,21–26 | ADR / bramka | 08: decyzja AR | G03 | P0-03; M1-04 | MAP |
| AR-17 | 08,21–26 | ADR / bramka | 08: decyzja AR | G02 | P0-02; M1-04 | MAP |
| AR-18 | 08,21–26 | ADR / bramka | 08: decyzja AR | G04 | P0-03; M1-04 | MAP |
| AR-19 | 08,21–26 | ADR / bramka | 08: decyzja AR | G05 | P0-03; M1-04 | MAP |
| AR-20 | 08,21–26 | ADR / bramka | 08: decyzja AR | G04/G09 | P0-03/06; M1-04 | PARTIAL: GAP-09 |
| AR-21 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M1-05 | MAP |
| AR-22 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M1-05 | MAP |
| AR-23 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M1-05 | MAP |
| AR-24 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M2-02 | PARTIAL: GAP-09 |
| AR-25 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M2-02 | PARTIAL: GAP-09 |
| AR-26 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08 | P0-06; M2-02 | MAP |
| AR-27 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G09 | P0-06; M1-05 | MAP |
| AR-28 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G09 | P0-06; M1-05 | PARTIAL: GAP-09 |
| AR-29 | 08,21–26 | ADR / bramka | BR-DATA-01/02 | G08/G09 | P0-06; M1-05 | MAP |
| AR-30 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G10/G12 | P0-07/10; M1-03 | PARTIAL: GAP-09 |
| AR-31 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G10 | P0-07; M1-03 | MAP |
| AR-32 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G06 | P0-04; M2-03 | MAP |
| AR-33 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G07 | P0-05; M3-04 | MAP |
| AR-34 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G10 | P0-07; M2-04 | MAP |
| AR-35 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G08 | P0-06; M1-05 | MAP |
| AR-36 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G02/G05/G06 | P0-02/03/04; M1-05 | MAP |
| AR-37 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G06/G07/G13 | P0-04/05; M2-03 | MAP |
| AR-38 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G01 | P0-01; M5-02 | PARTIAL: GAP-09 |
| AR-39 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G01 | P0-01; M5-02 | PARTIAL: GAP-09 |
| AR-40 | 08,21–26 | ADR / bramka | 08: reguły techniczne | G01/G11 | P0-01/07; M5-02 | PARTIAL: GAP-09 |
| AR-41 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M5-02 | MAP |
| AR-42 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M5-02 | PARTIAL: GAP-09 |
| AR-43 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M5-02 | PARTIAL: GAP-09 |
| AR-44 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M5-02 | MAP |
| AR-45 | 08,21–26 | ADR / bramka | 08: decyzja AR | G11 | P0-07; M5-02 | PARTIAL: GAP-09 |
| AR-46 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-47 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01 | P0-01; M1-01 | PARTIAL: GAP-09 |
| AR-48 | 08,21–26 | ADR / bramka | 08: decyzja AR | przegląd PR | P0-08; wszystkie | MAP |
| AR-49 | 08,21–26 | ADR / bramka | 08: decyzja AR | przegląd PR | P0-08; wszystkie | MAP |
| AR-50 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01/G12 | P0-01/10; M1-01 | PARTIAL: GAP-09 |
| AR-51 | 08,21–26 | ADR / bramka | 08: decyzja AR | przegląd AGENTS | P0-08; wszystkie | MAP |
| AR-52 | 08,21–26 | ADR / bramka | 08: decyzja AR | przegląd ADR | P0-08; wszystkie | MAP |
| AR-53 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01–14 | P0-08; blokada M | MAP |
| AR-54 | 08,21–26 | ADR / bramka | 08: decyzja AR | G01–14 | P0-08; blokada M | MAP |
| NFR-COST-01 | 08 | G01/G12/G14 | BR-DEV-01 | G01/G12/G14, AC-SEC-02 | P0-01/09/10, M5-02 | BLOCKED: NOT RUN |
## Luki testowe
| ID | Zakres | Proponowane uzupełnienie (nie wykonano) |
|---|---|---|
| GAP-01 | BANK-01/04 | Konfiguracja jednej waluty, dwa rachunki przy tworzeniu profilu, brak odsetek punktowych i kieszonkowego. |
| GAP-02 | BANK-02 | Wpłata bezpośrednia rodzica i wniosek dziecka, różnica kwoty i fizyczne przyjęcie. |
| GAP-03 | FAMILY | Awatar i rok opcjonalny, widoczność wykonawcy zadania, zmieniona ważność zaproszenia, dodatkowa blokada rodzica. |
| GAP-04 | FAMILY | Wiele urządzeń dorosłego, transfer infrastruktury, retencja i usuwanie, ponowne parowanie i niezależne projekty. |
| GAP-05 | TASK | Zmiana stawki przez rodzica, akceptacja zmienionej propozycji (P), granice okresu, poprawki/wygaśnięcie i brak wynagrodzenia. |
| GAP-06 | NOT | Częstotliwość przypomnień i cisza przez północ, trwałość historii i uprawnienia do odbiorców. |
| GAP-07 | REPORTS | Średnia per typ, historia zmian, liczby decyzji i zwrotów, wykres/tabela/podsumowanie oraz niepełny zakres. |
| GAP-08 | UI | Logo i brak maskotki, licznik dzwonka, kafelki, start rodzica, animacja, awatar i kolor, orientacja/tablet, Material 3. |
| GAP-09 | ARCH | Przegląd zależności/SDK/DI i warstw, migracje, brak telemetrii i sekretów, dokładna kompresja/limit, retencja, instalacja świadoma, SemVer i obowiązkowa aktualizacja. |
| GAP-10 | CROSS | Brak rankingu, kieszonkowego, kar i funkcji etapu II; odporność na modyfikację APK, niepełną synchronizację i powtórzenie operacji. |
Wymagania U o braku kieszonkowego i kosztach dodatkowo: BR-BANK-01, NFR-COST-01, GAP-01/10. Brak pełnej specyfikacji etapu II jest celowy. Macierz nie awansuje P do U. Szczegółowe przypadki testowe po decyzjach OD i P0.

## Macierz ankiety nr 6 (90 dodatkowych wierszy)
176 wcześniejszych ID + 90 BR6 = 266 wierszy śledzenia; odpowiedzi ankiet = 260. Starsze statusy OPEN dotyczące rozstrzygniętych reguł czytać według aktualnego 29 i niniejszego aneksu; nie są aktualnym wykazem niezatwierdzonych decyzji. Żaden test nie jest zaliczony. Wszystkie BR6 mają przypisanie do testu; nie oznacza to pełnego pokrycia.
| ID | Źródło | Specyfikacja | Test | Pakiet | Status |
|---|---|---|---|---|---|
| BR6-01 | OD-01 / 30 | 31 | AC-BR6-01 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-02 | OD-01 / 30 | 31 | AC-BR6-01 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-03 | OD-02 / 30 | 31 | AC-BR6-02 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-04 | OD-02 / 30 | 31 | AC-BR6-02 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-05 | OD-02 / 30 | 31 | AC-BR6-03 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-06 | OD-02 / 30 | 31 | AC-BR6-03 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-07 | OD-02 / 30 | 31 | AC-BR6-04 | P0-04, M1-05, M3-02 | U / NOT RUN |
| BR6-08 | OD-03 / 30 | 31 | AC-BR6-05 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-09 | OD-03 / 30 | 31 | AC-BR6-06 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-10 | OD-03 / 30 | 31 | AC-BR6-06 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-11 | OD-03 / 30 | 31 | AC-BR6-06 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-12 | OD-03 / 30 | 31 | AC-BR6-07 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-13 | OD-03 / 30 | 31 | AC-BR6-07 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-14 | OD-03 / 30 | 31 | AC-BR6-08 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-15 | OD-03 / 30 | 31 | AC-BR6-09 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-16 | OD-03 / 30 | 31 | AC-BR6-10 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-17 | OD-03 / 30 | 31 | AC-BR6-11 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-18 | OD-03 / 30 | 31 | AC-BR6-12 | P0-04, M2-01–03 | U / NOT RUN |
| BR6-19 | OD-04 / 30 | 32 | AC-BR6-13 | P0-05, M3-04 | U / NOT RUN |
| BR6-20 | OD-04 / 30 | 32 | AC-BR6-13 | P0-05, M3-04 | U / NOT RUN |
| BR6-21 | OD-04 / 30 | 32 | AC-BR6-13 | P0-05, M3-04 | U / NOT RUN |
| BR6-22 | OD-04 / 30 | 32 | AC-BR6-14 | P0-05, M3-04 | U / NOT RUN |
| BR6-23 | OD-04 / 30 | 32 | AC-BR6-14 | P0-05, M3-04 | U / NOT RUN |
| BR6-24 | OD-04 / 30 | 32 | AC-BR6-15 | P0-05, M3-04 | U / NOT RUN |
| BR6-25 | OD-04 / 30 | 32 | AC-BR6-15 | P0-05, M3-04 | U / NOT RUN |
| BR6-26 | OD-04 / 30 | 32 | AC-BR6-16 | P0-05, M3-04 | U / NOT RUN |
| BR6-27 | OD-04 / 30 | 32 | AC-BR6-16 | P0-05, M3-04 | U / NOT RUN |
| BR6-28 | OD-05 / 30 | 32 | AC-BR6-17 | P0-05, M3-05 | U / NOT RUN |
| BR6-29 | OD-05 / 30 | 32 | AC-BR6-17 | P0-05, M3-05 | U / NOT RUN |
| BR6-30 | OD-05 / 30 | 32 | AC-BR6-17 | P0-05, M3-05 | U / NOT RUN |
| BR6-31 | OD-05 / 30 | 32 | AC-BR6-18 | P0-05, M3-05 | U / NOT RUN |
| BR6-32 | OD-05 / 30 | 32 | AC-BR6-19 | P0-05, M3-05 | U / NOT RUN |
| BR6-33 | OD-05 / 30 | 32 | AC-BR6-19 | P0-05, M3-05 | U / NOT RUN |
| BR6-34 | OD-05 / 30 | 32 | AC-BR6-19 | P0-05, M3-05 | U / NOT RUN |
| BR6-35 | OD-05 / 30 | 32 | AC-BR6-19 | P0-05, M3-05 | U / NOT RUN |
| BR6-36 | OD-05 / 30 | 32 | AC-BR6-20 | P0-05, M3-05 | U / NOT RUN |
| BR6-37 | OD-05 / 30 | 32 | AC-BR6-20 | P0-05, M3-05 | U / NOT RUN |
| BR6-38 | OD-05 / 30 | 32 | AC-BR6-21 | P0-05, M3-05 | U / NOT RUN |
| BR6-39 | OD-05 / 30 | 32 | AC-BR6-21 | P0-05, M3-05 | U / NOT RUN |
| BR6-40 | OD-05 / 30 | 32 | AC-BR6-22 | P0-05, M3-05 | U / NOT RUN |
| BR6-41 | OD-06 / 30 | 32 | AC-BR6-23 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-42 | OD-06 / 30 | 32 | AC-BR6-23 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-43 | OD-06 / 30 | 32 | AC-BR6-23 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-44 | OD-06 / 30 | 32 | AC-BR6-23 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-45 | OD-06 / 30 | 32 | AC-BR6-24 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-46 | OD-06 / 30 | 32 | AC-BR6-24 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-47 | OD-06 / 30 | 32 | AC-BR6-25 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-48 | OD-06 / 30 | 32 | AC-BR6-25 | P0-04, M3-03/05 | U / NOT RUN |
| BR6-49 | OD-07 / 30 | 32 | AC-BR6-26 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-50 | OD-07 / 30 | 32 | AC-BR6-26 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-51 | OD-07 / 30 | 32 | AC-BR6-27 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-52 | OD-07 / 30 | 32 | AC-BR6-27 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-53 | OD-07 / 30 | 32 | AC-BR6-27 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-54 | OD-07 / 30 | 32 | AC-BR6-28 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-55 | OD-07 / 30 | 32 | AC-BR6-11, AC-BR6-28 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-56 | OD-07 / 30 | 32 | AC-BR6-28 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-57 | OD-07 / 30 | 32 | AC-BR6-29 | M1-04, M2-02, M3-01–05 | U / NOT RUN |
| BR6-58 | OD-08 / 30 | 31 | AC-BR6-30 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-59 | OD-08 / 30 | 31 | AC-BR6-30 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-60 | OD-08 / 30 | 31 | AC-BR6-31 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-61 | OD-08 / 30 | 31 | AC-BR6-32 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-62 | OD-08 / 30 | 31 | AC-BR6-33 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-63 | OD-08 / 30 | 31 | AC-BR6-33 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-64 | OD-08 / 30 | 31 | AC-BR6-31 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-65 | OD-08 / 30 | 31 | AC-BR6-31 | P0-06/07, M1-05, M2-04 | U / NOT RUN |
| BR6-66 | OD-09 / 30 | 31 | AC-BR6-34 | M4-01 | U / NOT RUN |
| BR6-67 | OD-09 / 30 | 31 | AC-BR6-34 | M4-01 | U / NOT RUN |
| BR6-68 | OD-09 / 30 | 31 | AC-BR6-34 | M4-01 | U / NOT RUN |
| BR6-69 | OD-09 / 30 | 31 | AC-BR6-35 | M4-01 | U / NOT RUN |
| BR6-70 | OD-09 / 30 | 31 | AC-BR6-35 | M4-01 | U / NOT RUN |
| BR6-71 | OD-10 / 30 | 31 | AC-BR6-36 | P0-05, M4-02 | U / NOT RUN |
| BR6-72 | OD-10 / 30 | 31 | AC-BR6-36 | P0-05, M4-02 | U / NOT RUN |
| BR6-73 | OD-10 / 30 | 31 | AC-BR6-36 | P0-05, M4-02 | U / NOT RUN |
| BR6-74 | OD-10 / 30 | 31 | AC-BR6-37 | P0-05, M4-02 | U / NOT RUN |
| BR6-75 | OD-10 / 30 | 31 | AC-BR6-37 | P0-05, M4-02 | U / NOT RUN |
| BR6-76 | OD-10 / 30 | 31 | AC-BR6-38 | P0-05, M4-02 | U / NOT RUN |
| BR6-77 | OD-10 / 30 | 31 | AC-BR6-38 | P0-05, M4-02 | U / NOT RUN |
| BR6-78 | OD-11 / 30 | 31 | AC-BR6-39 | P0-10, M1-04 | U / NOT RUN |
| BR6-79 | OD-11 / 30 | 31 | AC-BR6-39 | P0-10, M1-04 | U / NOT RUN |
| BR6-80 | OD-11 / 30 | 31 | AC-BR6-39 | P0-10, M1-04 | U / NOT RUN |
| BR6-81 | OD-11 / 30 | 31 | AC-BR6-39 | P0-10, M1-04 | U / NOT RUN |
| BR6-82 | OD-11 / 30 | 31 | AC-BR6-39 | P0-10, M1-04 | U / NOT RUN |
| BR6-83 | OD-12 / 30 | 31 | AC-BR6-40 | P0-03/09, M1-04 | U / NOT RUN |
| BR6-84 | OD-12 / 30 | 31 | AC-BR6-40 | P0-03/09, M1-04 | U / NOT RUN |
| BR6-85 | OD-12 / 30 | 31 | AC-BR6-40 | P0-03/09, M1-04 | U / NOT RUN |
| BR6-86 | OD-12 / 30 | 31 | AC-BR6-41 | P0-03/09, M1-04 | U / NOT RUN |
| BR6-87 | OD-13 / 30 | 31 | AC-BR6-42 | P0-08, przed zależnym M | U / NOT RUN |
| BR6-88 | OD-14 / 30 | 31 | AC-BR6-42 | M1-02, M5-01 | U / NOT RUN |
| BR6-89 | OD-14 / 30 | 31 | AC-BR6-43 | P0-07, M5-02 | U / NOT RUN |
| BR6-90 | OD-14 / 30 | 31 | AC-BR6-44 | P0-08 | U / NOT RUN |

## Aktualność i luki po audycie SRS
Wiersze bazowe skorygowano w obszarach rozstrzygniętych przez BR6; OPEN wskazuje pozostałe OD-R lub niewykonane G, nie brak akceptacji 90 odpowiedzi. Dawne odwołania OD-01–14 w innych wierszach należy czytać jako identyfikatory źródłowe zgodnie z mapą w 29. Nie utożsamiać MAP z pokryciem wszystkich warunków. FR-FAM-09/FR-BANK-05 mają zaktualizowaną regułę, ale mechanizmy nadal wymagają dowodów G06. 266 wierszy bez zmian. Weryfikacja rzeczywistych wyników wszystkich AC i G nadal NOT RUN.

## DEC-029 — 92 dodatkowe wiersze
266 wcześniejszych + 92 = 358 wierszy śledzenia. 260 odpowiedzi ankiet pozostaje bez zmian. Statusy OPEN związane z OD-R01–10 w starszych wierszach oznaczają teraz otwarte dowody/kontrakty, nie brak zgody biznesowej. Mapowanie jest statyczne, nie dowodzi pełnego pokrycia. Wszystkie testy NOT RUN.
| ID | Źródło | Specyfikacja | Test | Pakiet | Bramka | Status |
|---|---|---|---|---|---|---|
| R01-01 | 37 / OD-R01 | 31 | AC-R-01 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-02 | 37 / OD-R01 | 31 | AC-R-01 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-03 | 37 / OD-R01 | 31 | AC-R-01 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-04 | 37 / OD-R01 | 31 | AC-R-01 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-05 | 37 / OD-R01 | 31 | AC-R-01 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-06 | 37 / OD-R01 | 31 | AC-R-02 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-07 | 37 / OD-R01 | 31 | AC-R-02 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-08 | 37 / OD-R01 | 31 | AC-R-03 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R01-09 | 37 / OD-R01 | 31 | AC-R-03 | P0-04; M1-05/M3-02 | G06 | U / NOT RUN |
| R02-01 | 37 / OD-R02 | 31 | AC-R-04 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-02 | 37 / OD-R02 | 31 | AC-R-04 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-03 | 37 / OD-R02 | 31 | AC-R-04 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-04 | 37 / OD-R02 | 31 | AC-R-05 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-05 | 37 / OD-R02 | 31 | AC-R-05 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-06 | 37 / OD-R02 | 31 | AC-R-05 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-07 | 37 / OD-R02 | 31 | AC-R-06 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-08 | 37 / OD-R02 | 31 | AC-R-06 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-09 | 37 / OD-R02 | 31 | AC-R-05 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R02-10 | 37 / OD-R02 | 31 | AC-R-06 | P0-04; M2-01–03 | G06/G13 | U / NOT RUN |
| R03-01 | 37 / OD-R03 | 32 | AC-R-07 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-02 | 37 / OD-R03 | 32 | AC-R-07 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-03 | 37 / OD-R03 | 32 | AC-R-07 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-04 | 37 / OD-R03 | 32 | AC-R-08 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-05 | 37 / OD-R03 | 32 | AC-R-08 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-06 | 37 / OD-R03 | 32 | AC-R-07 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R03-07 | 37 / OD-R03 | 32 | AC-R-08 | P0-04/05; M1-04/M2-02/M3-01–05 | G06/G07 | U / NOT RUN |
| R04-01 | 37 / OD-R04 | 31 | AC-R-09 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-02 | 37 / OD-R04 | 31 | AC-R-09 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-03 | 37 / OD-R04 | 31 | AC-R-09 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-04 | 37 / OD-R04 | 31 | AC-R-09 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-05 | 37 / OD-R04 | 31 | AC-R-10 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-06 | 37 / OD-R04 | 31 | AC-R-10 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-07 | 37 / OD-R04 | 31 | AC-R-10 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-08 | 37 / OD-R04 | 31 | AC-R-10 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-09 | 37 / OD-R04 | 31 | AC-R-11 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-10 | 37 / OD-R04 | 31 | AC-R-11 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R04-11 | 37 / OD-R04 | 31 | AC-R-11 | P0-06; M1-05 | G08/G09 | U / NOT RUN |
| R05-01 | 37 / OD-R05 | 31 | AC-R-12 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-02 | 37 / OD-R05 | 31 | AC-R-12 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-03 | 37 / OD-R05 | 31 | AC-R-12 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-04 | 37 / OD-R05 | 31 | AC-R-13 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-05 | 37 / OD-R05 | 31 | AC-R-13 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-06 | 37 / OD-R05 | 31 | AC-R-13 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-07 | 37 / OD-R05 | 31 | AC-R-13 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-08 | 37 / OD-R05 | 31 | AC-R-13 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R05-09 | 37 / OD-R05 | 31 | AC-R-14 | P0-03/06/09; M1-04/05 | G05/G08/G09/G14 | U / NOT RUN |
| R06-01 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-02 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-03 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-04 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-05 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-06 | 37 / OD-R06 | 31 | AC-R-15 | M4-01 | regresja | U / NOT RUN |
| R06-07 | 37 / OD-R06 | 31 | AC-R-16 | M4-01 | regresja | U / NOT RUN |
| R06-08 | 37 / OD-R06 | 31 | AC-R-16 | M4-01 | regresja | U / NOT RUN |
| R06-09 | 37 / OD-R06 | 31 | AC-R-16 | M4-01 | regresja | U / NOT RUN |
| R06-10 | 37 / OD-R06 | 31 | AC-R-16 | M4-01 | regresja | U / NOT RUN |
| R07-01 | 37 / OD-R07 | 31 | AC-R-17 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-02 | 37 / OD-R07 | 31 | AC-R-17 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-03 | 37 / OD-R07 | 31 | AC-R-18 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-04 | 37 / OD-R07 | 31 | AC-R-18 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-05 | 37 / OD-R07 | 31 | AC-R-18 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-06 | 37 / OD-R07 | 31 | AC-R-18 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-07 | 37 / OD-R07 | 31 | AC-R-17 | P0-05; M4-02 | G13 | U / NOT RUN |
| R07-08 | 37 / OD-R07 | 31 | AC-R-17, AC-R-18 | P0-05; M4-02 | G13 | U / NOT RUN |
| R08-01 | 37 / OD-R08 | 32 | AC-R-19 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-02 | 37 / OD-R08 | 32 | AC-R-19 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-03 | 37 / OD-R08 | 32 | AC-R-20 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-04 | 37 / OD-R08 | 32 | AC-R-20 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-05 | 37 / OD-R08 | 32 | AC-R-20 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-06 | 37 / OD-R08 | 32 | AC-R-20 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-07 | 37 / OD-R08 | 32 | AC-R-19 | P0-05; M3-04 | G07 | U / NOT RUN |
| R08-08 | 37 / OD-R08 | 32 | AC-R-19 | P0-05; M3-04 | G07 | U / NOT RUN |
| R09-01 | 37 / OD-R09 | 32 | AC-R-22 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-02 | 37 / OD-R09 | 32 | AC-R-22 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-03 | 37 / OD-R09 | 32 | AC-R-22 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-04 | 37 / OD-R09 | 32 | AC-R-22 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-05 | 37 / OD-R09 | 32 | AC-R-21 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-06 | 37 / OD-R09 | 32 | AC-R-21 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-07 | 37 / OD-R09 | 32 | AC-R-21 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-08 | 37 / OD-R09 | 32 | AC-R-23 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-09 | 37 / OD-R09 | 32 | AC-R-23 | P0-05; M3-05 | G07 | U / NOT RUN |
| R09-10 | 37 / OD-R09 | 32 | AC-R-23 | P0-05; M3-05 | G07 | U / NOT RUN |
| R10-01 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-02 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-03 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-04 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-05 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-06 | 37 / OD-R10 | 32 | AC-R-24 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-07 | 37 / OD-R10 | 32 | AC-R-25 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-08 | 37 / OD-R10 | 32 | AC-R-24 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-09 | 37 / OD-R10 | 32 | AC-R-25 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |
| R10-10 | 37 / OD-R10 | 32 | AC-R-26 | P0-04/05; M3-03/05/M4-01 | G06/G07 | U / NOT RUN |

## Ujednolicenie liczników RC-06
358 pozycji wymagań i reguł obejmuje 176 wymagań bazowych, 90 BR6 i 92 reguły R; dodatkowo 10 GAP, łącznie 368 unikalnych wierszy. Sprawdzenie pełnych identyfikatorów AC/G/pakietów w wierszach nie wykazało nieznanych odwołań; skrócone zakresy i pełne pokrycie semantyczne nie zostały potwierdzone. MAP nie jest PASS. 185 AC + 14 G pozostają NOT RUN.

## Plan rozliczenia GAP przed odbiorem aplikacji (uzupełnienie istniejących AC)
Każdy wiersz wymaga dowodów wykonania wszystkich wskazanych wariantów. Identyfikatory GAP pozostają pozycjami rejestru, a warianty są rozszerzeniami istniejących AC, nie nowymi numerami testów. MAP/PARTIAL nie oznacza PASS. Przy rozbieżności stosować najnowsze U; kwestie P rozstrzygnąć przed zależnym pakietem. 
| Luka | Warianty obowiązkowe i oczekiwany wynik | Istniejące AC / G | Pakiet |
|---|---|---|---|
| GAP-01 | Utworzenie profilu z dwoma osobnymi rachunkami; jedna waluta rodziny; odmowa niedozwolonej waluty i zmiany po pierwszej transakcji; brak odsetek punktowych i kieszonkowego; brak automatycznego kantor/pożyczki przed konfiguracją. | AC-UI-08, AC-INT-03, AC-BR6-26, AC-BR6-29; G06/G07 | M1-04, M2-03, M3-01, M5-02 |
| GAP-02 | Wpłata bezpośrednia po fizycznym przyjęciu i wniosek dziecka; odmowa przed przyjęciem, retry bez podwójnego uznania; różnica kwoty nie może być cichą zmianą, historia i zgody zgodne z regułami; ostateczny wariant obsługi różnicy pozostaje P. | AC-BANK-01, AC-FAM-08, AC-R-03, AC-UI-13; G06 | M3-02, M5-02 |
| GAP-03 | Profil z nazwą bez awatara/roku, z opcjonalnymi danymi; widoczność wykonawcy dla uprawnionego i nieuprawnionego rodzeństwa; ważność kodu zmieniona i graniczna; osobna blokada finansowa rodzica. | AC-FAM-03, AC-FAM-10, AC-FAM-14, AC-UI-15; G02/G05 | M1-04, M1-05, M5-01 |
| GAP-04 | Dwa urządzenia dorosłego, odwołanie jednego; ponowne parowanie bez duplikacji profilu; transfer roli bez automatycznego transferu zasobów; transfer infrastruktury, retencja/usunięcie i odtworzenie; brak wpływu rodziny A na B. | AC-FAM-12, AC-FAM-13, AC-FAM-17, AC-FAM-20, AC-FAM-25, AC-BR6-33, AC-BR6-40, AC-R-12, AC-R-13; G04/G05/G08/G09/G14 | P0-03, P0-06, P0-09, M1-04, M1-05, M5-02 |
| GAP-05 | Stawka zaakceptowana w historii nie zmienia się; zmieniona propozycja wymaga akceptacji dziecka; granice dnia/tygodnia/miesiąca i limit indywidualny/rodzinny; poprawki zachowują rezerwacje; wygaśnięcie/anulowanie bez punktów. | AC-TASK-03, AC-TASK-05, AC-TASK-07, AC-TASK-09, AC-BR6-06, AC-BR6-07, AC-BR6-08, AC-BR6-12, AC-R-04, AC-R-05; G06 | P0-04, M2-01, M2-02, M2-03, M5-02 |
| GAP-06 | Wyłącz/włącz i zmień interwał przypomnień; zdarzenia przed ciszą, w ciszy przez północ i po ciszy; cofnięcie delegacji, ponowienie, drugie urządzenie; skrzynka zachowuje historię wg retencji, brak alertu po rozpatrzeniu. Konkretne interwały pozostają P. | AC-NOT-01, AC-NOT-02, AC-NOT-04, AC-NOT-05, AC-NOT-06, AC-NOT-08, AC-BR6-32; G10 | P0-07, M2-04, M5-02 |
| GAP-07 | Dwa typy zadań, zaakceptowane/odrzucone i wielokrotne zwroty, średnia per typ tylko z czasu zaakceptowanego, brak danych nie jest zerem; wykres, tabela, podsumowanie i eksport zgodne; korekta tworzy wersję; niepełny cache oznaczony. | AC-REP3-02, AC-REP3-03, AC-REP3-07, AC-REP3-08, AC-REP3-09, AC-BR6-34, AC-BR6-35, AC-R-16, AC-UI-20 | M4-01, M5-01, M5-02 |
| GAP-08 | Oba motywy/role, logo DEC-030, brak maskotki, licznik dzwonka, różne statusy, offline/ostatnia synchronizacja, kafelki dziecka i start rodzica, preferencje awatara/koloru i animacji, Material 3, pionowy telefon/tablet, en/pl i fallback, TalkBack i skala 200%. | AC-UI-01, AC-UI-02, AC-UI-05, AC-UI-09, AC-UI-15, AC-UI-17, AC-UI-18, AC-UI-19, AC-UI-20, AC-UI-21, AC-UI-22, AC-UI-24 | M1-02, M5-01 |
| GAP-09 | Przegląd minSdk29/Kotlin/Compose/Hilt i warstw, przypiętych zależności, brak telemetrii/sekretów; migracje zachowują dane, zdjęcia czytelne i bez zbędnego EXIF, limit liczby i retencja; podpis i świadoma instalacja, SemVer/versionCode, wymuszenie tylko przy schemacie/bezpieczeństwie. Dokładne techniczne parametry po P0. | AC-FAM-24, AC-FAM-25, AC-BR6-30, AC-BR6-42, AC-BR6-43, AC-R-09; G01/G08/G09/G11 | P0-01, P0-06, P0-07, M1-01, M1-05, M5-02 |
| GAP-10 | Brak rankingu, kieszonkowego, niezwiązanych kar i funkcji odłożonych do etapu II; modyfikowany klient i bezpośrednie żądania odrzucone, retry nie duplikuje, offline nie oznacza sukcesu, wyczerpanie limitu nie uruchamia opłat. | AC-SEC-01, AC-SEC-02, AC-FAM-21, AC-FAM-26, AC-FAM-27, AC-REP3-06, AC-GROW3-06, AC-UI-16, AC-BR6-44; G01/G05/G06/G12/G13/G14 | P0-08, M2-03, M4-02, M5-02 |
Status wszystkich 10 GAP: kryteria odbioru zaplanowane, dowody NOT RUN. Nie zamykać żadnej luki tylko na podstawie tego planu. 185 AC + 14 G, 29 pakietów, 358 pozycji wymagań/reguł + 10 GAP bez zmiany liczników. 
