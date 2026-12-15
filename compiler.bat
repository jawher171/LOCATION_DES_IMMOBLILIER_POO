@echo off
rem Compile le code (out\main) puis les tests (out\test).
if exist out rmdir /s /q out
mkdir out\main out\test
dir /s /b src\*.java > out\sources.txt
javac -encoding UTF-8 -d out\main @out\sources.txt || exit /b 1
dir /s /b test\*.java > out\tests.txt
javac -encoding UTF-8 -d out\test -cp out\main;lib\junit-platform-console-standalone-1.11.4.jar @out\tests.txt || exit /b 1
echo Compilation terminee.
