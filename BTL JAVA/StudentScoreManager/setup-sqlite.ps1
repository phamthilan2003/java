<#
Download sqlite-jdbc driver from Maven Central and place it in lib folder
Usage: .\setup-sqlite.ps1
#>

$version = "3.46.0.0"
$url = "https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/$version/sqlite-jdbc-$version.jar"
$libDir = Join-Path $PSScriptRoot "lib"
$jarFile = Join-Path $libDir "sqlite-jdbc-$version.jar"

if (-not (Test-Path $libDir)) {
    New-Item -ItemType Directory -Path $libDir | Out-Null
    Write-Host "Created lib directory"
}

if (Test-Path $jarFile) {
    Write-Host "sqlite-jdbc JAR already exists: $jarFile"
    exit 0
}

Write-Host "Downloading sqlite-jdbc $version from Maven Central..."
Write-Host "This may take a minute..."

try {
    Invoke-WebRequest -Uri $url -OutFile $jarFile -UseBasicParsing
    Write-Host "Successfully downloaded sqlite-jdbc to $jarFile" -ForegroundColor Green
    Write-Host ""
    Write-Host "You can now use SQLite DAO. Edit Main.java to change from CSV to SQLite DAO:"
    Write-Host "  Replace: final StudentDAOInterface dao = new StudentDAO(..."
    Write-Host "  With:    final StudentDAOInterface dao = new StudentDAOSQLite(..."
} catch {
    Write-Host "Failed to download: $_" -ForegroundColor Red
    exit 1
}
