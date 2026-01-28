@echo off
echo Compiling DatabaseViewer...
javac -sourcepath . backend/DatabaseViewer.java
if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)

echo.
echo ==========================================
echo       VAULTX DATABASE VIEWER
echo ==========================================
echo.
java -cp . backend.DatabaseViewer
echo.
pause
