@echo off
chcp 65001 >nul
cd /d "%~dp0..\backend"
echo [Poemaster] 正在执行阿里P3C规约扫描...
mvn p3c:p3c
echo [Poemaster] 规约扫描完成。
pause
