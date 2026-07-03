@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ==========================================
echo   依赖生命周期检查 (Dependency Lifecycle Check)
echo ==========================================
echo.

set HAS_ISSUES=0

:: ── 0. Node.js 版本校验 ──
echo [0/5] Node.js 版本校验...
for /f "tokens=*" %%a in ('node --version 2^>^&1') do set NODE_V=%%a
echo   当前 Node.js: %NODE_V%
node -e "const v=process.version.match(/v(\\d+)/)[1]; if(+v<20){console.error('  ✗ 要求 Node.js >=20，当前 '+process.version); process.exit(1)} else {console.log('  ✓ 满足 >=20')}" >nul 2>&1
if errorlevel 1 set HAS_ISSUES=1
echo.

:: ── 1. Backend (Maven) 依赖更新检查 ──
echo [1/5] Backend Maven 依赖过期检查...
cd /d "%~dp0..\backend"
call mvn versions:display-dependency-updates -q > "%~dp0..\backend\target\dep-updates.log" 2>&1
if errorlevel 1 (
    echo   ✗ Maven 依赖检查执行失败，请检查网络或 settings.xml
    set HAS_ISSUES=1
) else (
    findstr /C:"The following dependencies in Dependencies have newer versions:" "%~dp0..\backend\target\dep-updates.log" >nul
    if !errorlevel! equ 0 (
        echo   ⚠ 发现可更新依赖（详情见 backend/target/dep-updates.log）
        set HAS_ISSUES=1
    ) else (
        echo   ✓ 所有 Maven 依赖均为最新
    )
)
echo.

:: ── 2. MCP Server (npm) 安全审计 ──
echo [2/5] MCP Server npm audit...
cd /d "%~dp0..\mcp-server"
call npm audit --audit-level=moderate >nul 2>&1
if errorlevel 1 (
    echo   ⚠ 发现安全漏洞，请运行 ^'npm audit fix^' 修复
    set HAS_ISSUES=1
) else (
    echo   ✓ 无 moderate 及以上安全漏洞
)

call npm outdated > "%~dp0..\mcp-server\outdated.log" 2>&1
findstr /V /C:"Package" /C:"Current" /C:"Wanted" /C:"Latest" "%~dp0..\mcp-server\outdated.log" >nul
if !errorlevel! equ 0 (
    echo   ⚠ 发现过期依赖（详情见 mcp-server/outdated.log）
    set HAS_ISSUES=1
) else (
    echo   ✓ 所有 npm 依赖均为最新
)
echo.

:: ── 3. Mock (npm) 安全审计 ──
echo [3/5] Mock Service npm audit...
cd /d "%~dp0..\mock"
call npm audit --audit-level=moderate >nul 2>&1
if errorlevel 1 (
    echo   ⚠ 发现安全漏洞，请运行 ^'npm audit fix^' 修复
    set HAS_ISSUES=1
) else (
    echo   ✓ 无 moderate 及以上安全漏洞
)

call npm outdated > "%~dp0..\mock\outdated.log" 2>&1
findstr /V /C:"Package" /C:"Current" /C:"Wanted" /C:"Latest" "%~dp0..\mock\outdated.log" >nul
if !errorlevel! equ 0 (
    echo   ⚠ 发现过期依赖（详情见 mock/outdated.log）
    set HAS_ISSUES=1
) else (
    echo   ✓ 所有 npm 依赖均为最新
)
echo.

:: ── 4. 引擎版本锁定一致性检查 ──
echo [4/5] engines.node 一致性检查...
cd /d "%~dp0.."
for %%f in (mcp-server\package.json mock\package.json) do (
    findstr /R /C:"node.*>=20" "%%f" >nul
    if !errorlevel! neq 0 (
        echo   ✗ %%f 未锁定 Node.js ^>=20
        set HAS_ISSUES=1
    ) else (
        echo   ✓ %%f 已锁定 Node.js ^>=20
    )
)
echo.

:: ── 5. 总结 ──
echo ==========================================
if %HAS_ISSUES% equ 1 (
    echo   结果: 发现依赖生命周期问题，请查看上述日志修复
echo   阻断规则: CI 门禁中 ^'npm audit^' 失败将阻止合并
echo   文档: README.md ^> 环境要求 节
echo   执行周期: 建议每周执行一次，发版前必须执行
    exit /b 1
) else (
    echo   结果: 全部通过，依赖生命周期健康
    exit /b 0
)
echo ==========================================
