param([string]$Gradle, [string]$Jdk, [switch]$Offline)
$flags = @('--console=plain')
if ($Offline) { $flags += '--offline' }
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$report = Join-Path $root 'TEST_RESULTS.md'
$results = @('# Wyniki lokalne', '', (Get-Date -Format 'yyyy-MM-dd HH:mm zzz'))
$failed = $false
Push-Location (Join-Path $root android)
$originalJava = $env:JAVA_HOME
$originalSerial = $env:ANDROID_SERIAL
function Get-TestGroups([string]$Path, [string]$Platform) {
    $files = Get-ChildItem -LiteralPath $Path -Recurse -Filter 'TEST-*.xml'
    $cases = @(foreach ($file in $files) {
        $suite = ([xml](Get-Content -LiteralPath $file.FullName -Raw)).testsuite
        $suite.testcase
    })
    if (!$cases.Count) { throw "Brak raportów $Platform" }
    foreach ($group in ($cases | Group-Object classname)) {
        $name = $group.Name.Split('.')[-1]
        $passed = @($group.Group | Where-Object { !$_.SelectSingleNode('failure|error|skipped') }).Count
        "- $Platform $name $passed/$($group.Count)"
    }
}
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
    foreach ($variant in 'debug','pairing') {
        $english = [xml](Get-Content "app/src/$variant/res/values/strings.xml" -Raw)
        $polish = [xml](Get-Content "app/src/$variant/res/values-pl/strings.xml" -Raw)
        $en = $english.resources.string.name
        $pl = $polish.resources.string.name
        if (Compare-Object @($en) @($pl)) { throw 'EN/PL' }
        $results += "- Klucze EN/PL ($variant): PASS"
        foreach ($name in $en) {
            $signatures = foreach ($xml in $english,$polish) {
                $value = $xml.SelectSingleNode("/resources/string[@name='$name']").InnerText
                ([regex]::Matches($value, '%\d+\$[ds]') | ForEach-Object Value | Sort-Object) -join ','
            }
            if ($signatures[0] -ne $signatures[1]) { throw "EN/PL $name" }
        }
        $results += "- Argumenty formatów EN/PL ($variant): PASS"
    }
    if (!$Jdk) { $Jdk = (Get-ChildItem "$env:ProgramFiles/Eclipse Adoptium/jdk-17*" -Directory -ErrorAction SilentlyContinue | Select-Object -First 1).FullName }
    if ($Jdk) { $env:JAVA_HOME = $Jdk }
    if (!$Gradle) { $Gradle = (Get-Command gradle -ErrorAction SilentlyContinue).Source }
    if (!$Gradle) { $Gradle = (Get-ChildItem "$env:USERPROFILE/.gradle/wrapper/dists/gradle-8.10.2-bin" -Filter gradle.bat -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1).FullName }
    if ($Gradle) {
        & $Gradle @flags lintDebug testDebugUnitTest assembleDebug
        $failed = $LASTEXITCODE -ne 0
        $results += if ($failed) { '- Gradle lintDebug testDebugUnitTest assembleDebug: FAIL' } else { '- Budowa, lint i wykonanie pakietu testDebugUnitTest: PASS' }
        if (!$failed) { $results += Get-TestGroups 'app/build/test-results/testDebugUnitTest' 'JVM' }
    } else { $results += '- Gradle: NOT RUN'; $failed = $true }
    $emulators = @()
    if (Get-Command adb -ErrorAction SilentlyContinue) {
        $devices = @(adb devices | Select-Object -Skip 1 | Where-Object { $_.Trim() })
        if ($devices.Count -eq 1) { $emulators = @($devices | Select-String '^(emulator-\d+)\s+device$') }
    }
    if (!$failed -and $emulators.Count -eq 1) {
        $serial = $emulators[0].Matches[0].Groups[1].Value
        $env:ANDROID_SERIAL = $serial
        $ready = adb -s $serial shell getprop sys.boot_completed
        if (([string]$ready).Trim() -eq '1') {
            & $Gradle @flags connectedDebugAndroidTest
            if ($LASTEXITCODE) { throw 'connectedDebugAndroidTest' }
            $results += "- Testy Android API $(adb -s $serial shell getprop ro.build.version.sdk): PASS"
            $results += Get-TestGroups 'app/build/outputs/androidTest-results/connected/debug' 'Android'
            adb -s $serial install -r app/build/outputs/apk/debug/app-debug.apk
            if ($LASTEXITCODE) { throw 'Instalacja APK' }
            $launch = adb -s $serial shell am start -W -n pl.tebestudio.teg/.MainActivity
            if ($LASTEXITCODE -or !($launch -match '^Status: ok')) { throw 'Start MainActivity' }
            $results += '- Instalacja i start MainActivity na emulatorze: PASS'
            $apk = Get-FileHash 'app/build/outputs/apk/debug/app-debug.apk'
            $metadata = Get-Content 'app/build/outputs/apk/debug/output-metadata.json' -Raw | ConvertFrom-Json
            $results += "- APK debug $($metadata.elements[0].versionName) SHA-256 $($apk.Hash)"
        } else { $results += '- Start na emulatorze: NOT RUN (rozruch)' }
    } else { $results += '- Start na emulatorze: NOT RUN (wymagany jeden emulator, bez innych urządzeń)' }
} catch {
    $results += "- FAIL: $($_.Exception.Message)"
    $failed = $true
} finally {
    $results += '- G01–14: NOT RUN'
    $results += '- Pełny odbiór AC, integracja zdalna i CI aplikacji: NOT RUN'
    $option = if ($Offline) { ' -Offline' } else { '' }
    $results += "- Polecenie: pwsh -NoProfile -File scripts/test-local.ps1$option (Gradle lintDebug testDebugUnitTest assembleDebug oraz connectedDebugAndroidTest z jednym emulatorem)"
    $results | Set-Content $report -Encoding UTF8
    $env:JAVA_HOME = $originalJava
    $env:ANDROID_SERIAL = $originalSerial
    Pop-Location
}
if ($failed) { exit 1 }
