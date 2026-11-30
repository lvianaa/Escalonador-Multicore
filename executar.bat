@echo off
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d bin @fontes.txt
if errorlevel 1 goto fim
del fontes.txt
java -cp bin br.com.unicuritiba.escalonador.App %*
:fim
