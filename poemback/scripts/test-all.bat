@echo off
chcp 65001 >nul
echo [Poemaster] 正在运行全部测试...

cd /d "%~dp0..\backend"
echo === Backend Tests ===
mvn test
cd /d "%~dp0..\mcp-server"
echo === MCP Type Check ===
npx tsc --noEmit

echo [Poemaster] 测试执行完毕。
pause
