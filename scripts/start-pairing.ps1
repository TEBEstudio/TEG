#requires -Version 7.0
param([switch]$VerifyOnly, [switch]$EmulatorTest)
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot
$lab = Join-Path $root 'firebase/local'
$app = Join-Path $root 'android/app/build/outputs/apk/pairing/app-pairing.apk'
$portable = Join-Path $root 'TEG-Polaczenia-C6.apk'
if (Test-Path -LiteralPath $portable) { $app = $portable }
$checksum = "$app.sha256"
foreach ($command in 'java','node','firebase.cmd','adb') {
    if (!(Get-Command $command -ErrorAction SilentlyContinue)) { throw "Brak $command" }
}
if (!(Test-Path -LiteralPath $app)) { throw 'Brak pliku app-pairing.apk. Zbuduj wariant assemblePairing.' }
if ($app -eq $portable -and !(Test-Path -LiteralPath $checksum)) { throw 'Brak sumy kontrolnej APK.' }
if ((Test-Path -LiteralPath $checksum) -and (Get-Content $checksum -First 1).Trim() -ne (Get-FileHash -LiteralPath $app).Hash) {
    throw 'Niezgodny APK. Przerwano.'
}
foreach ($file in 'firebase.json','firestore.rules','lab.mjs','emulator.mjs','provision.mjs') {
    if (!(Test-Path -LiteralPath (Join-Path $lab $file))) { throw "Brak $file" }
}
if ($VerifyOnly) { Write-Output 'TEG C6 • zestaw testowy gotowy'; return }
$devices = @(adb devices | ForEach-Object {
    if ($_ -match '^([A-Za-z0-9._-]+)\s+device$') { $Matches[1] }
})
if ($EmulatorTest) {
    $devices = @('emulator-5562','emulator-5564')
    if ((adb -s $devices[0] emu avd name) -notcontains 'TEGC6Owner' -or
        (adb -s $devices[1] emu avd name) -notcontains 'TEGC6Child') { throw 'Expected TEGC6Owner and TEGC6Child' }
} else {
    if ($devices.Count -ne 2 -or ($devices -match '^emulator-')) { throw 'Podłącz dokładnie dwa autoryzowane urządzenia USB i zamknij pozostałe emulatory.' }
    Write-Host 'TEG Połączenia zostanie zainstalowane na obu urządzeniach. Tylko fikcyjne dane.'
    foreach ($id in $devices) { Write-Host "$id  $(adb -s $id shell getprop ro.product.model)" }
    if ((Read-Host 'Wpisz TAK, aby rozpocząć') -cne 'TAK') { return }
    $pw = Read-Host 'Wymyśl nowe hasło tylko na tę próbę (8–40 liter A-Z, a-z lub cyfr)' -MaskInput
    if ($pw -cnotmatch '^[A-Za-z0-9]{8,40}$') { throw 'Nieprawidłowy format hasła.' }
}
$opened = @()
$oldPassword = $env:TEG_PAIRING_LAB_PASSWORD
$oldCI = $env:CI
$oldNotifier = $env:NO_UPDATE_NOTIFIER
Push-Location $lab
try {
    foreach ($id in $devices) {
        adb -s $id install -r $app
        if ($LASTEXITCODE) { throw 'Instalacja nie powiodła się.' }
        foreach ($p in 'tcp:18080','tcp:19099') {
            adb -s $id reverse --no-rebind $p $p
            if ($LASTEXITCODE) { throw "Nie można otworzyć portu $p" }
            $opened += @{serial=$id; port=$p}
        }
    }
    $env:CI = 'true'
    $env:NO_UPDATE_NOTIFIER = '1'
    if ($EmulatorTest) {
        firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore 'node android-pair.mjs'
    } else {
        $env:TEG_PAIRING_LAB_PASSWORD = $pw
        $pw = $null
        Write-Host 'Poczekaj na TEG READY. Zakończenie próby przez Ctrl+C.'
        firebase.cmd emulators:exec --project demo-teg-stage-c --only auth,firestore 'node lab.mjs'
    }
    if ($LASTEXITCODE) { throw 'Sesja emulatorów zakończona.' }
} finally {
    $pw = $null
    $env:TEG_PAIRING_LAB_PASSWORD = $oldPassword
    $env:CI = $oldCI
    $env:NO_UPDATE_NOTIFIER = $oldNotifier
    foreach ($map in $opened) { adb -s $map.serial reverse --remove $map.port }
    Pop-Location
}
