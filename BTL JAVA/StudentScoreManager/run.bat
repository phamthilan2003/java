@echo off
rem Run script for StudentScoreManager
rem Usage: double-click or run from command prompt

cd /d "%~dp0"
echo Compiling Java sources...
if not exist bin mkdir bin
if exist sources.txt del /q sources.txt

rem build a quoted list of source files (handles spaces) using delayed expansion
setlocal enabledelayedexpansion
set S=
for /r %%f in (*.java) do call set S=%%S%% "%%~f"

javac -d bin !S!
endlocal
if errorlevel 1 (
    echo.
    echo Compilation failed.
    pause
    exit /b 1
)

rem build runtime classpath including jars in lib if present
if exist lib\*.jar (
    set "RCL=bin;lib/*"
) else (
    set "RCL=bin"
)

echo Running application...
java -cp %RCL% com.example.scoremanager.Main

echo Application exited.
pause
