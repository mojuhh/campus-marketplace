# build.ps1 – Downloads JavaFX SDK if needed, then compiles and runs Campus Marketplace
# Run from the project root: .\build.ps1
# Requires: JDK 25+, PowerShell 5+, internet access on first run

$ErrorActionPreference = "Stop"

$FX_VERSION = "21.0.2"
$FX_DIR     = "$PSScriptRoot\lib\javafx-sdk-$FX_VERSION"
$FX_LIB     = "$FX_DIR\lib"
$FX_ZIP     = "$PSScriptRoot\lib\javafx-$FX_VERSION-win.zip"
$DOWNLOAD_URL = "https://download2.gluonhq.com/openjfx/$FX_VERSION/openjfx-${FX_VERSION}_windows-x64_bin-sdk.zip"

# 1. Locate JavaFX JARs (local lib/, Maven .m2 cache, or download SDK)
$m2FxJars = Get-ChildItem "$env:USERPROFILE\.m2\repository\org\openjfx\*\21.0.2\*-win.jar" -ErrorAction SilentlyContinue
if (Test-Path $FX_LIB) {
    Write-Host "JavaFX SDK found at $FX_LIB" -ForegroundColor Green
    $jarList = Get-ChildItem "$FX_LIB\*.jar" | Where-Object { $_.Name -notlike "*-sources*" } | ForEach-Object { $_.FullName }
    $jars = $jarList -join ";"
    $modulePath = $FX_LIB
} elseif ($m2FxJars) {
    Write-Host "JavaFX 21.0.2 found in Maven cache." -ForegroundColor Green
    $jars = ($m2FxJars | ForEach-Object { $_.FullName }) -join ";"
    $modulePath = $jars
} else {
    Write-Host "JavaFX SDK not found. Downloading JavaFX $FX_VERSION ..." -ForegroundColor Cyan
    New-Item -ItemType Directory -Force "$PSScriptRoot\lib" | Out-Null
    Invoke-WebRequest -Uri $DOWNLOAD_URL -OutFile $FX_ZIP -UseBasicParsing
    Write-Host "Extracting..." -ForegroundColor Cyan
    Expand-Archive -Path $FX_ZIP -DestinationPath "$PSScriptRoot\lib" -Force
    Remove-Item $FX_ZIP -Force
    Write-Host "JavaFX SDK ready." -ForegroundColor Green
    $jarList = Get-ChildItem "$FX_LIB\*.jar" | Where-Object { $_.Name -notlike "*-sources*" } | ForEach-Object { $_.FullName }
    $jars = $jarList -join ";"
    $modulePath = $FX_LIB
}

# 3. Compile
Write-Host "`nCompiling..." -ForegroundColor Cyan
$sources = Get-ChildItem -Path "$PSScriptRoot\src" -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
New-Item -ItemType Directory -Force "$PSScriptRoot\out" | Out-Null
& javac -encoding UTF-8 --module-path $modulePath --add-modules javafx.controls,javafx.fxml -cp $jars -d "$PSScriptRoot\out" @sources
if ($LASTEXITCODE -ne 0) { Write-Host "Compilation failed." -ForegroundColor Red; exit 1 }
Write-Host "Compilation successful." -ForegroundColor Green

# 4. Run
Write-Host "`nLaunching Campus Marketplace..." -ForegroundColor Cyan
& java --module-path $modulePath --add-modules javafx.controls,javafx.fxml -cp "$PSScriptRoot\out;$jars" com.campusmarketplace.MainApp
