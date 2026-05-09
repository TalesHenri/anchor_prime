@echo off
cd /d "%~dp0"
echo Iniciando Portal Portal Demo...
echo.
echo Nao feche esta janela enquanto estiver usando o sistema.
echo Acesse: http://localhost:8080
echo.
"C:\Program Files\Java\jdk-25\bin\java.exe" -jar "target\portal-demo-api-1.0.0-SNAPSHOT.jar"
pause




