@echo off
setlocal

echo [INFO] Searching for Java...

:: 1. Try PATH
java -version >nul 2>&1
if %errorlevel% equ 0 (
    set JAVA_EXE=java
    set JAVAC_EXE=javac
    goto :FOUND
)

:: 2. Try User's JDK 25 (from screenshot)
if exist "C:\Program Files\jdk-25.0.1+8\bin\javac.exe" (
    set "JAVA_HOME=C:\Program Files\jdk-25.0.1+8"
    goto :SET_VARS
)

:: 3. Try Android Studio JDK (Fallback)
if exist "C:\Program Files\Android\Android Studio\jbr\bin\java.exe" (
    echo [WARN] tailored JDK not found, using Android Studio JBR.
    set "JAVA_HOME=C:\Program Files\Android\Android Studio\jbr"
    :: JBR might not have javac, so we check.
    if exist "C:\Program Files\Android\Android Studio\jbr\bin\javac.exe" (
         goto :SET_VARS
    )
)

:: 4. Search Common Locations
for /d %%i in ("%ProgramFiles%\Java\jdk*") do (
    if exist "%%i\bin\javac.exe" (
        set "JAVA_HOME=%%i"
        goto :SET_VARS
    )
)

echo [ERROR] Could not find a valid JDK (javac.exe). 
echo Please ensure you have installed the JDK and restarted VS Code.
pause
exit /b 1

:SET_VARS
set "JAVA_EXE="%JAVA_HOME%\bin\java.exe""
set "JAVAC_EXE="%JAVA_HOME%\bin\javac.exe""

:FOUND
echo Found Java: %JAVA_EXE%

if not exist "bin" mkdir bin
echo Compiling...
%JAVAC_EXE% -d bin backend/*.java
if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b %errorlevel%
)

echo Running VaultX...
%JAVA_EXE% -cp bin backend.Main
pause
