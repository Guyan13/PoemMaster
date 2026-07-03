@echo off
chcp 65001 >nul
cd /d "%~dp0..\mock"
node server.js
pause
