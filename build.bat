@echo off
cd /d "%~dp0"
if not exist build mkdir build
javac --release 17 -d build src\uas\silumbung\*.java tests\*.java || exit /b 1
java -cp build uas.silumbung.Verification || exit /b 1
jar --create --file SiLumbung.jar --main-class uas.silumbung.Main -C build uas/silumbung
pause
