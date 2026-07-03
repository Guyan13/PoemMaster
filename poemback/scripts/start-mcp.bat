@echo off
chcp 65001 >nul
cd /d "%~dp0..\mcp-server"
npx ts-node src/index.ts
pause
