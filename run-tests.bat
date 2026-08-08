@echo off
if not exist "bin\com\smartbank\Main.class" (
    echo Binaries not found. Running build.bat first...
    call build.bat
)
java -cp bin com.smartbank.Main --test
pause
