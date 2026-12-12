@echo off
REM Compiles and runs the automated test suite on Windows. Usage: test.bat
setlocal
cd /d "%~dp0"
if exist build\test-classes rmdir /s /q build\test-classes
mkdir build\test-classes
dir /s /b src\main\java\*.java tests\*.java > build\test-sources.txt
javac --release 17 -encoding UTF-8 -d build\test-classes @build\test-sources.txt
if errorlevel 1 exit /b 1
java -cp build\test-classes searchlab.tests.TestRunner
if "%1"=="--ui" java -cp build\test-classes searchlab.tests.UiSmokeTest
endlocal
