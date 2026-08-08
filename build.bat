@echo off
echo ===============================================================
echo            BUILDING SMARTBANK ENTERPRISE (JAVA 17)             
echo ===============================================================
if not exist "bin" mkdir bin

echo Compiling Java source files...
javac -encoding UTF-8 -d bin -sourcepath src src\com\smartbank\Main.java src\com\smartbank\model\*.java src\com\smartbank\interfaces\*.java src\com\smartbank\exception\*.java src\com\smartbank\service\*.java src\com\smartbank\cli\*.java src\com\smartbank\web\*.java src\com\smartbank\test\*.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo [SUCCESS] Compilation completed without errors! Classes placed in /bin
    echo.
    echo To run the interactive CLI:      .\run-cli.bat
    echo To run the Web Dashboard:        .\run-web.bat
    echo To run the Automated OOP Tests:  .\run-tests.bat
) else (
    echo.
    echo [ERROR] Compilation failed. Please check the error messages above.
)
