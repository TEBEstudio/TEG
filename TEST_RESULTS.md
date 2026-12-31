# Wyniki lokalne

2026-12-31 01:40 +01:00
- Manifest zasobów marki: PASS
- Klucze EN/PL: PASS
- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS
- Test dziennika SQLite na urządzeniu: PASS
- Instalacja i start MainActivity na emulatorze: PASS
- G01–14: NOT RUN

## Profile po c23aa7b
Gradle 8.10.2 --offline testDebugUnitTest connectedDebugAndroidTest. JVM PASS. Pierwsza instalacja na API 36 FAIL (INSTALL_FAILED_INSUFFICIENT_STORAGE, 0 testów). Powtórka na osobnym AVD w następnym zestawie.

Powtórka connectedDebugAndroidTest na osobnym AVD API 36 PASS (4/4).
Po zgodach gradle --offline lintDebug testDebugUnitTest assembleDebug connectedDebugAndroidTest -q PASS. JVM 5/5, API 36 16/16, w tym 2 ApprovalTest.
Po celach gradle --offline testDebugUnitTest connectedDebugAndroidTest -q PASS. JVM 5/5, API 36 14/14, w tym 3 GoalsTest.
Po gotówce gradle --offline testDebugUnitTest connectedDebugAndroidTest -q PASS. JVM 5/5, API 36 11/11, w tym 4 CashTest.
Po dodaniu kantoru gradle --offline testDebugUnitTest connectedDebugAndroidTest -q PASS. JVM 5/5, Android 7/7 (3 kantor, 2 profile, 2 regresja). W tym współbieżność i migracja v2.
