# ADR — rejestr architektury
Status: decyzje kierunkowe U; szczegóły P; walidacja praktyczna NOT RUN.
| ADR | Status | Decyzja / alternatywa / konsekwencja |
|---|---|---|
| ADR-001 | U | Kotlin/Compose/Hilt, minSdk29, jeden app; Flutter/Java odrzucone dla MVP Android; mniej warstw, konieczność natywnych testów |
| ADR-002 | warunkowo U | Firestore Spark jako prawda, Room/cache pomocnicze; Drive jako wspólna baza i P2P odrzucone; G01/G06/G07/G12 |
| ADR-003 | warunkowo U | Firebase Auth, anonimowe UID dziecka, Google/nazwa dorosłego; sesje i login wymagają G02–05; brak zaufania do deviceId |
| ADR-004 | warunkowo U | Drive prywatny z własnym OAuth, nie Cloud Storage; G08/G09, własność i ACL otwarte |
| ADR-005 | U/P | WorkManager i lokalne alerty, odsetki przy synchronizacji; brak płatnego push; G07/G10 |
| ADR-006 | U | podpisany APK, SemVer, PR/Actions bez kosztów; G11 |
| ADR-007 | P otwarty | region, wersje SDK, namespace, fizyczne indeksy, kryptografia backupu, okres ochronny odzyskania; rozstrzygnąć w P0 |
| ADR-008 | otwarty | alternatywa bezpłatnego zaufanego wykonania jeśli Spark nie egzekwuje reguł; nie przyjęto dostawcy |
Każdy kolejny ADR: kontekst, wymagania, alternatywy, decyzja, konsekwencje, dowody testów, koszt, data i akceptujący. Nie traktować statusu warunkowego jako GO.

## ADR-009 — izolacja fizyczna (U, korekta AR-09)
Odrębny projekt Spark i baza na koncie każdej rodziny, bez wspólnej produkcji; alternatywa wspólnego projektu odrzucona. Dynamiczna konfiguracja i onboarding P, G14 NOT RUN. Limity per projekt/rodzic; większa złożoność inicjalizacji, OAuth, aktualizacji Rules, transferu i odtwarzania. Właściciel projektu może zmieniać dane poza aplikacją; nie utożsamiać niezmienności aplikacyjnej z ochroną przed administratorem infrastruktury.
