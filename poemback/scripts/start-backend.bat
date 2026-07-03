@echo off
chcp 65001 >nul
cd /d "%~dp0..\backend"
mvn spring-boot:run -Dspring-boot.run.profiles=dev
pause
