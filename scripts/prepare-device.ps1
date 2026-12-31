#requires -Version 7.0
param([string]$BuildTools = "$env:ANDROID_HOME/build-tools/35.0.1")
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$dir = Join-Path $root 'android/app/build/outputs/apk/debug'
$apk = Join-Path $dir 'app-debug.apk'
$metadata = Get-Content "$dir/output-metadata.json" -Raw | ConvertFrom-Json
$version = $metadata.elements[0].versionName
$code = $metadata.elements[0].versionCode
$hash = (Get-FileHash $apk -Algorithm SHA256).Hash
$report = Get-Content "$root/TEST_RESULTS.md"
if ($metadata.applicationId -ne 'pl.tebestudio.teg' -or $metadata.variantName -ne 'debug' -or
    $version -notmatch '^[0-9.]+-dev$' -or $code -lt 2) { throw 'Unexpected build metadata' }
if ($report -notcontains "- APK debug $version SHA-256 $hash" -or
    !($report -match 'Testy Android API \d+: PASS') -or ($report -match '^- FAIL')) {
    throw 'Run scripts/test-local.ps1 with the isolated emulator first.'
}
$previousJava = $env:JAVA_HOME
try {
    if (!$env:JAVA_HOME) {
        $env:JAVA_HOME = (Get-ChildItem "$env:ProgramFiles/Eclipse Adoptium/jdk-17*" -Directory |
            Select-Object -First 1).FullName
    }
    & "$BuildTools/apksigner.bat" verify --verbose --min-sdk-version 29 $apk
    if ($LASTEXITCODE) { throw 'APK signature' }
    & "$BuildTools/zipalign.exe" -c 4 $apk
    if ($LASTEXITCODE) { throw 'APK alignment' }
    $info = & "$BuildTools/aapt.exe" dump badging $apk
    if ($LASTEXITCODE -or !($info -match "^package: name='pl\.tebestudio\.teg' versionCode='$code' versionName='$([regex]::Escape($version))'") -or
        !($info -match "^sdkVersion:'29'") -or ($info -match 'android.permission.INTERNET')) {
        throw 'Unexpected APK manifest'
    }
    $target = Join-Path $root 'android/physical'
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    $file = "TEG-$version-$code-$($hash.Substring(0,8)).apk"
    Copy-Item -LiteralPath $apk -Destination "$target/$file"
    if ((Get-FileHash "$target/$file").Hash -ne $hash) { throw 'APK copy mismatch' }
    "$hash  $file" | Set-Content "$target/$file.sha256" -Encoding ascii
    Write-Output "$target/$file"
    Write-Output $hash
} finally {
    $env:JAVA_HOME = $previousJava
}
