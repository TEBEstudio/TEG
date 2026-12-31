param([string]$Gradle, [string]$Jdk)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$report = Join-Path $root 'TEST_RESULTS.md'
$results = @('# Wyniki lokalne', '', (Get-Date -Format 'yyyy-MM-dd HH:mm zzz'))
$failed = $false
Push-Location (Join-Path $root android)
$originalJava = $env:JAVA_HOME
try {
    $assets = Join-Path $root docs/brand/assets
    foreach ($line in Get-Content (Join-Path $root docs/brand/SHA256SUMS.txt)) {
        $digest, $name = $line -split '\s+', 2
        $path = Join-Path $assets $name
        $actual = (Get-FileHash $path).Hash
        if ($name -eq "README.txt" -and $actual -ne $digest) {
            $bytes = [Text.Encoding]::UTF8.GetBytes([IO.File]::ReadAllText($path).Replace("`r`n", "`n"))
            $actual = [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes))
        }
        if ($actual -ne $digest) { throw "Brand: $name" }
    }
    $results += '- Manifest zasobów marki: PASS'
    $en = ([xml](Get-Content app/src/main/res/values/strings.xml -Raw)).resources.string.name
    $pl = ([xml](Get-Content app/src/main/res/values-pl/strings.xml -Raw)).resources.string.name
    if (Compare-Object @($en) @($pl)) { throw 'EN/PL' }
    $results += '- Klucze EN/PL: PASS'
    if (!$Jdk) { $Jdk = (Get-ChildItem "$env:ProgramFiles/Eclipse Adoptium/jdk-17*" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1).FullName }
    if ($Jdk) { $env:JAVA_HOME = $Jdk }
    if (!$Gradle) { $Gradle = (Get-Command gradle -ErrorAction SilentlyContinue).Source }
    if (!$Gradle) { $Gradle = (Get-ChildItem "$env:USERPROFILE/.gradle/wrapper/dists/gradle-8.10.2-bin" -Filter gradle.bat -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1).FullName }
    if ($Gradle) {
        & $Gradle --console=plain lintDebug testDebugUnitTest assembleDebug
        $failed = $LASTEXITCODE -ne 0
        $results += if ($failed) { '- Gradle lintDebug testDebugUnitTest assembleDebug: FAIL' } else { '- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS' }
    } else { $results += '- Gradle: NOT RUN'; $failed = $true }
    $emulators = @()
    if (Get-Command adb -ErrorAction SilentlyContinue) { $emulators = @(adb devices | Select-String '^(emulator-\d+)\s+device$') }
    if (!$failed -and $emulators.Count -eq 1) {
        $serial = $emulators[0].Matches[0].Groups[1].Value
        $ready = adb -s $serial shell getprop sys.boot_completed
        if (([string]$ready).Trim() -eq '1') {
            & $Gradle --console=plain connectedDebugAndroidTest
            if ($LASTEXITCODE) { throw 'connectedDebugAndroidTest' }
            $results += '- Test dziennika SQLite na urządzeniu: PASS'
            adb -s $serial install -r app/build/outputs/apk/debug/app-debug.apk
            if ($LASTEXITCODE) { throw 'Instalacja APK' }
            $launch = adb -s $serial shell am start -W -n pl.tebestudio.teg/.MainActivity
            if ($LASTEXITCODE -or !($launch -match '^Status: ok')) { throw 'Start MainActivity' }
            $results += '- Instalacja i start MainActivity na emulatorze: PASS'
        } else { $results += '- Start na emulatorze: NOT RUN (rozruch)' }
    } else { $results += '- Start na emulatorze: NOT RUN' }
} catch {
    $results += "- FAIL: $($_.Exception.Message)"
    $failed = $true
} finally {
    $results += '- G01–14: NOT RUN'
    $results | Set-Content $report -Encoding UTF8
    $env:JAVA_HOME = $originalJava
    Pop-Location
}
if ($failed) { exit 1 }
