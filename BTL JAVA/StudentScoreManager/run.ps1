<#
Run script for StudentScoreManager (PowerShell)
Usage: open PowerShell, cd to project folder and run: .\run.ps1
#>
Param()

Set-Location -Path $PSScriptRoot
Write-Host "Compiling Java sources..."
if (-not (Test-Path -Path bin)) { New-Item -ItemType Directory -Path bin | Out-Null }

$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
if ($files.Count -eq 0) {
    Write-Host "No Java source files found under src."
    exit 1
}

& javac -d bin $files
if ($LASTEXITCODE -ne 0) {
    Write-Host "Compilation failed (javac exit code $LASTEXITCODE)." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "Running application..."
Write-Host "Running application..."
$rcl = "bin"
if (Test-Path -Path "lib\*.jar") { $rcl = "bin;lib/*" }
& java -cp $rcl com.example.scoremanager.Main

Write-Host "Application exited."; pause
