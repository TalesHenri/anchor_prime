@echo off
chcp 65001 >nul
echo.
echo  Criando atalho na Area de Trabalho...
echo.
powershell -ExecutionPolicy Bypass -File "%~dp0criar-atalho-desktop.ps1"




