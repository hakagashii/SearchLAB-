@echo off
REM Builds SearchLab.jar on Windows (requires JDK 17 or newer). Usage: build.bat
setlocal
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 (
  echo Gabim: javac nuk u gjet. Instaloni JDK 17 ose me te ri dhe shtoni bin ne PATH.
  exit /b 1
)

echo ==^> Pastrimi
if exist build rmdir /s /q build
mkdir build\classes

echo ==^> Kompilimi (target Java 17)
dir /s /b src\main\java\*.java > build\sources.txt
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1

echo ==^> Paketimi i SearchLab.jar
(
  echo Manifest-Version: 1.0
  echo Main-Class: searchlab.app.SearchLabApp
  echo Implementation-Title: SearchLab
) > build\MANIFEST.MF
jar --create --file SearchLab.jar --manifest build\MANIFEST.MF -C build\classes .
if errorlevel 1 exit /b 1

echo ==^> Gati: SearchLab.jar
echo     Nisja:  java -jar SearchLab.jar
endlocal
