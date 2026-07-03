#!/bin/bash
set -euo pipefail

echo "=========================================="
echo "   依赖生命周期检查 (Dependency Lifecycle Check)"
echo "=========================================="
echo

HAS_ISSUES=0
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# ── 0. Node.js 版本校验 ──
echo "[0/5] Node.js 版本校验..."
NODE_V=$(node --version)
echo "   当前 Node.js: $NODE_V"
if ! node -e "const v=process.version.match(/v(\d+)/)[1]; if(+v<20){console.error('   ✗ 要求 Node.js >=20，当前 '+process.version); process.exit(1)} else {console.log('   ✓ 满足 >=20')}" 2>/dev/null; then
    HAS_ISSUES=1
fi
echo

# ── 1. Backend (Maven) 依赖更新检查 ──
echo "[1/5] Backend Maven 依赖过期检查..."
cd "$SCRIPT_DIR/../backend"
if mvn versions:display-dependency-updates -q > "target/dep-updates.log" 2>&1; then
    if grep -q "The following dependencies in Dependencies have newer versions:" "target/dep-updates.log" 2>/dev/null; then
        echo "   ⚠ 发现可更新依赖（详情见 backend/target/dep-updates.log）"
        HAS_ISSUES=1
    else
        echo "   ✓ 所有 Maven 依赖均为最新"
    fi
else
    echo "   ✗ Maven 依赖检查执行失败"
    HAS_ISSUES=1
fi
echo

# ── 2. MCP Server (npm) 安全审计 ──
echo "[2/5] MCP Server npm audit..."
cd "$SCRIPT_DIR/../mcp-server"
if npm audit --audit-level=moderate > /dev/null 2>&1; then
    echo "   ✓ 无 moderate 及以上安全漏洞"
else
    echo "   ⚠ 发现安全漏洞，请运行 'npm audit fix' 修复"
    HAS_ISSUES=1
fi

if npm outdated > outdated.log 2>&1; then
    echo "   ✓ 所有 npm 依赖均为最新"
else
    echo "   ⚠ 发现过期依赖（详情见 mcp-server/outdated.log）"
    HAS_ISSUES=1
fi
echo

# ── 3. Mock (npm) 安全审计 ──
echo "[3/5] Mock Service npm audit..."
cd "$SCRIPT_DIR/../mock"
if npm audit --audit-level=moderate > /dev/null 2>&1; then
    echo "   ✓ 无 moderate 及以上安全漏洞"
else
    echo "   ⚠ 发现安全漏洞，请运行 'npm audit fix' 修复"
    HAS_ISSUES=1
fi

if npm outdated > outdated.log 2>&1; then
    echo "   ✓ 所有 npm 依赖均为最新"
else
    echo "   ⚠ 发现过期依赖（详情见 mock/outdated.log）"
    HAS_ISSUES=1
fi
echo

# ── 4. 引擎版本锁定一致性检查 ──
echo "[4/5] engines.node 一致性检查..."
cd "$SCRIPT_DIR/.."
for f in mcp-server/package.json mock/package.json; do
    if grep -q '"node": ">=20' "$f" 2>/dev/null; then
        echo "   ✓ $f 已锁定 Node.js >=20"
    else
        echo "   ✗ $f 未锁定 Node.js >=20"
        HAS_ISSUES=1
    fi
done
echo

# ── 5. 总结 ──
echo "=========================================="
if [ "$HAS_ISSUES" -eq 1 ]; then
    echo "   结果: 发现依赖生命周期问题，请查看上述日志修复"
    echo "   阻断规则: CI 门禁中 'npm audit' 失败将阻止合并"
    echo "   文档: README.md > 环境要求 节"
    echo "   执行周期: 建议每周执行一次，发版前必须执行"
    exit 1
else
    echo "   结果: 全部通过，依赖生命周期健康"
    exit 0
fi
echo "=========================================="
