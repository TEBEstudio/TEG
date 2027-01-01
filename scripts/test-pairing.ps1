#requires -Version 7.0
param([string]$Gradle, [string]$Jdk)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$cache = $env:GRADLE_USER_HOME ?? (Join-Path $HOME '.gradle')
if (!$Gradle) {
    $bin = Join-Path $cache 'wrapper/dists/gradle-8.10.2-bin'
    $Gradle = (Get-ChildItem -LiteralPath $bin -Recurse -Filter gradle.bat | Select-Object -First 1).FullName
}
if (!$Gradle) { throw 'Specify a local Gradle 8.10.2 executable.' }
$oldJava = $env:JAVA_HOME
Push-Location (Join-Path $root 'android')
try {
    if ($Jdk) { $env:JAVA_HOME = $Jdk }
    & $Gradle --offline --console=plain testDebugUnitTest
    if ($LASTEXITCODE) { throw 'JVM tests failed.' }
} finally {
    $env:JAVA_HOME = $oldJava
    Pop-Location
}

$oldLib = $env:TEG_KOTLIN_STDLIB
$oldCi = $env:CI
$oldUpdate = $env:NO_UPDATE_NOTIFIER
Push-Location (Join-Path $root 'firebase/local')
try {
    $dir = Join-Path $cache 'caches/modules-2/files-2.1/org.jetbrains.kotlin/kotlin-stdlib/1.9.25'
    $lib = Get-ChildItem -LiteralPath $dir -Recurse -Filter kotlin-stdlib-1.9.25.jar | Select-Object -First 1
    if (!$lib) { throw 'Kotlin stdlib 1.9.25 missing from local cache.' }
    $env:TEG_KOTLIN_STDLIB = $lib.FullName
    $env:CI = 'true'
    $env:NO_UPDATE_NOTIFIER = '1'
    & firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore 'node full-suite.mjs'
    if ($LASTEXITCODE) { throw 'Pairing suite failed.' }
} finally {
    $env:TEG_KOTLIN_STDLIB = $oldLib
    $env:CI = $oldCi
    $env:NO_UPDATE_NOTIFIER = $oldUpdate
    Pop-Location
}
