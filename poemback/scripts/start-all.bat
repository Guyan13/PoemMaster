@echo off
chcp 65001 >nul
echo [Poemaster] 正在启动全部服务...

REM 启动Mock服务
cd /d "%~dp0..\mock"
start "Mock Server" cmd /k "node server.js"

REM 启动MCP Server
cd /d "%~dp0..\mcp-server"
start "MCP Server" cmd /k "npx ts-node src/index.ts"

REM 启动Spring Boot后端
cd /d "%~dp0..\backend"
start "Spring Boot" cmd /k "mvn spring-boot:run -Dspring-boot.run.profiles=dev"

echo [Poemaster] 全部服务已启动，请查看各窗口日志。
pause
