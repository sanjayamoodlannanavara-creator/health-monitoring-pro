@echo off
cd /d "%~dp0"
javac -d out -sourcepath src src/Main.java || goto end
java --enable-native-access=ALL-UNNAMED -cp "out;lib/*" Main
:end
pause
