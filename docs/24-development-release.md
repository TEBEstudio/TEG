# Środowisko, repozytorium i wydania
U: Android Studio, GitHub, Codex; Kotlin/Compose/Hilt/MVVM, minSdk 29; jedno repo, PR, Actions tylko darmowe, podpisane APK na Releases. P: układ docelowy, nie istniejący kod.
```text
TEG/
  AGENTS.md
  README.md
  docs/
  app/
    src/main/kotlin/<namespace>/
      core/
      domain/{model,repository,usecase}/
      data/{auth,firestore,drive,local,repository}/
      feature/{family,tasks,bank,exchange,grow,notifications,reports,settings}/
      designsystem/
      navigation/
    src/main/res/
    src/test/
    src/androidTest/
  firebase/{firestore.rules,firestore.indexes.json,firebase.json,tests/}
  gradle/libs.versions.toml
  gradlew
  gradlew.bat
  build.gradle.kts
  settings.gradle.kts
  scripts/
  .github/workflows/
  .gitignore
```
Namespace P: pl.tebestudio.teg, zatwierdzić przed pierwszym podpisem. SDK/JDK/AGP/BOM dobrać kompatybilne i przypiąć; instrukcja instalacji na Windows/Linux/macOS, emulator API29 i aktualny Android, co najmniej dwa fizyczne urządzenia. P: Gradle wrapper, build reproducible na poziomie przypiętych zależności, bez obietnicy identycznych binariów. Konfiguracja publiczna Firebase nie jest sekretem administracyjnym, ale rozdzielić środowiska; klucze prywatne, tokeny, keystore i hasła poza Git, dane testowe syntetyczne. Nie commitować rzeczywistych google-services configs jeśli zawierają dane środowiskowe, udostępnić instrukcję/szablon. Nie dodawać płatnych usług lub telemetrii.
## Praca
Branch feature/<ID> lub docs/<ID>, mały zakres, commit, lokalny test, PR i przegląd, dopiero merge. Actions: minimalne uprawnienia, brak płatnych runnerów, limit czasu, anulowanie duplikatów, żadnych sekretów dla kodu z nieufnego PR. P: CI lint, unit, Rules emulator, assembleDebug; testy urządzeń lokalnie, podpisanie wydania lokalnie do czasu zatwierdzenia bezpiecznej procedury. Przewidywane polecenia po utworzeniu projektu: ./gradlew lint test assembleDebug; ./gradlew connectedAndroidTest; firebase emulators:exec --only auth,firestore '<polecenie testów reguł>'; na Windows gradlew.bat. Nie twierdzić że polecenia działają przed utworzeniem kodu.
## Wydania
SemVer + rosnący versionCode; ten sam applicationId i certyfikat podpisu dla aktualizacji danego środowiska, klucz kopia offline poza repo. GitHub Releases z podpisanym APK, sumą SHA-256, wersją, minSdk, notatkami i zgodnością schematu. Przy starcie ograniczone sprawdzanie najnowszego wydania (P: cache 24 h i odświeżanie ręczne), brak tokenu prywatnego w APK, nie instalować automatycznie. Sprawdzić podpis/certyfikat i wersję przed świadomą instalacją przez system Android. Hash pobrany z tego samego źródła nie zastępuje podpisu. Nie pobierać dowolnego URL ani wykonywać kodu z release notes. Obowiązkowość tylko przy potwierdzonym ryzyku/niezgodności, zachować odczyt/eksport i szkice gdy bezpieczne, blokować niezgodne zapisy w warstwie danych, nie ufać deklarowanemu versionCode klienta. Migracja i test rollback/forward fix; nie wymuszać downgrade. Zweryfikować aktualne reguły Android developer verification i dystrybucji w Polsce przed wydaniem; brak opłat jest bramką G11. Publiczne Releases nie zawierają rodzinnych danych ani sekretów.

U: jeden APK dla wszystkich rodzin, bez zaszytego wspólnego projektu produkcyjnego. P: dynamiczna konfiguracja Firebase, osobny projekt testowy dewelopera, instrukcja konfiguracji własnego projektu rodzica i aktualizacji Rules/indeksów po autoryzacji. Nie dystrybuować danych administracyjnych. G14 rozstrzyga wykonalność.
