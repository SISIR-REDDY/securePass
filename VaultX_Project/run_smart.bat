@echo off
setlocal

:: 1. Try default JAVA
java -version >nul 2>&1
if %errorlevel% equ 0 (
    set JAVA_EXE=java
    set JAVAC_EXE=javac
    goto :FOUND
)

:: 2. Search Common Locations
echo Java not found in PATH. Searching default directories...

for /d %%i in ("%ProgramFiles%\Java\jdk*") do (
    if exist "%%i\bin\javac.exe" (
        set "JAVA_HOME=%%i"
        goto :SET_VARS
    )
)
for /d %%i in ("%ProgramFiles%\Eclipse Adoptium\jdk*") do (
    if exist "%%i\bin\javac.exe" (
        set "JAVA_HOME=%%i"
        goto :SET_VARS
    )
)
for /d %%i in ("%ProgramFiles(x86)%\Java\jdk*") do (
    if exist "%%i\bin\javac.exe" (
        set "JAVA_HOME=%%i"
        goto :SET_VARS
    )
)

echo ERROR: Could not find Java Development Kit (JDK) automatically.
echo Please install JDK 17+ and try again.
pause
exit /b 1

:SET_VARS
set "JAVA_EXE="%JAVA_HOME%\bin\java.exe""
set "JAVAC_EXE="%JAVA_HOME%\bin\javac.exe""

:FOUND
echo Found Java: %JAVA_EXE%

if not exist "bin" mkdir bin
echo Compiling...
:: Compile entire backend package
%JAVAC_EXE% -cp ".;lib/*" -d bin backend/*.java
if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b %errorlevel%
)

echo Running VaultX...
%JAVA_EXE% -cp "bin;lib/*" backend.Main
pause
