@echo off
if not exist "bin\com\smartbank\Main.class" (
    echo Binaries not found. Running build.bat first...
    call build.bat
)
echo Starting SmartBank Web Server on http://localhost:8080 ...
java -cp bin com.smartbank.Main --web
pause
