@echo off
if not exist "bin" mkdir bin
echo Compiling...
javac -d bin src/vaultx/access/*.java src/vaultx/models/*.java src/vaultx/security/*.java src/vaultx/*.java
if %errorlevel% neq 0 (
    echo Compilation Failed!
    pause
    exit /b %errorlevel%
)
echo Running VaultX...
java -cp bin vaultx.Main
pause
