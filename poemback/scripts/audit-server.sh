#!/bin/bash
# ============================================================
# Poemaster 服务器环境审计脚本
# 用法：su - demo 后执行 bash /opt/poemaster/backend-src/scripts/audit-server.sh
# 或将本脚本上传到服务器任意位置执行
# ============================================================

echo "========== 1. 系统基础信息 =========="
echo "OS: $(cat /etc/os-release | grep PRETTY_NAME | cut -d= -f2 | tr -d '\"')"
echo "Kernel: $(uname -r)"
echo "Hostname: $(hostname)"
echo "User: $(whoami)"

echo ""
echo "========== 2. 运行时版本 =========="
echo "Java: $(java -version 2>&1 | head -n 1)"
echo "Maven: $(mvn -version 2>&1 | head -n 1)"
echo "Node: $(node --version 2>/dev/null || echo 'NOT FOUND')"
echo "Nginx: $(nginx -v 2>&1 || echo 'NOT FOUND')"

echo ""
echo "========== 3. /opt/poemaster 目录结构 =========="
if [ -d /opt/poemaster ]; then
    find /opt/poemaster -maxdepth 3 -type d | head -n 30
    echo "---"
    find /opt/poemaster -maxdepth 3 -name "*.jar" -o -name ".env" -o -name "*.yml" -o -name "*.yaml" -o -name "*.service" | head -n 20
else
    echo "目录不存在"
fi

echo ""
echo "========== 4. 现有进程检查 =========="
echo "--- Java 进程 ---"
ps aux | grep java | grep -v grep || echo "无 Java 进程"
echo "--- 端口监听 ---"
ss -tlnp | grep -E '8080|3000|80|443' || echo "未监听常用端口"

echo ""
echo "========== 5. systemd 服务状态 =========="
systemctl list-unit-files | grep poemaster || echo "无 poemaster 相关服务"
systemctl is-active poemaster 2>/dev/null || echo "poemaster 服务未运行或未注册"

echo ""
echo "========== 6. 环境变量文件 =========="
for f in /opt/poemaster/.env /opt/poemaster/backend-src/.env /etc/poemaster/env; do
    if [ -f "$f" ]; then
        echo "找到: $f"
        echo "键列表（不含值）:"
        grep -E '^[A-Z_]+=' "$f" | cut -d= -f1 | sort
    fi
done

echo ""
echo "========== 7. 数据库连通性 =========="
# 尝试读取 .env 中的 PG_URL
ENV_FILE=""
for f in /opt/poemaster/.env /opt/poemaster/backend-src/.env; do
    [ -f "$f" ] && ENV_FILE="$f" && break
done

if [ -n "$ENV_FILE" ]; then
    PG_URL=$(grep '^PG_URL=' "$ENV_FILE" | cut -d= -f2-)
    PG_USER=$(grep '^PG_USER=' "$ENV_FILE" | cut -d= -f2-)
    PG_PASSWORD=$(grep '^PG_PASSWORD=' "$ENV_FILE" | cut -d= -f2-)
    echo "PG_URL: ${PG_URL:-未配置}"
    if command -v psql &>/dev/null && [ -n "$PG_URL" ]; then
        # 提取 host/port/db
        HOST=$(echo "$PG_URL" | sed -n 's|jdbc:postgresql://\([^:/]*\).*|\1|p')
        PORT=$(echo "$PG_URL" | sed -n 's|jdbc:postgresql://[^:]*:\([0-9]*\).*|\1|p')
        PORT=${PORT:-5432}
        DB=$(echo "$PG_URL" | sed -n 's|jdbc:postgresql://[^/]*/\(.*\)|\1|p')
        PGPASSWORD="$PG_PASSWORD" psql -h "$HOST" -p "$PORT" -U "$PG_USER" -d "$DB" -c "SELECT version();" 2>&1 | head -n 1 || echo "数据库连接失败"
    else
        echo "psql 未安装或配置缺失，跳过连通测试"
    fi
else
    echo "未找到 .env 文件"
fi

echo ""
echo "========== 8. Redis 连通性 =========="
if command -v redis-cli &>/dev/null && [ -n "$ENV_FILE" ]; then
    REDIS_HOST=$(grep '^REDIS_HOST=' "$ENV_FILE" | cut -d= -f2-)
    REDIS_PORT=$(grep '^REDIS_PORT=' "$ENV_FILE" | cut -d= -f2-)
    REDIS_PORT=${REDIS_PORT:-6379}
    REDIS_PASSWORD=$(grep '^REDIS_PASSWORD=' "$ENV_FILE" | cut -d= -f2-)
    echo "Redis: $REDIS_HOST:$REDIS_PORT"
    if [ -n "$REDIS_PASSWORD" ]; then
        redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" -a "$REDIS_PASSWORD" ping 2>&1 || echo "Redis 连接失败"
    else
        redis-cli -h "$REDIS_HOST" -p "$REDIS_PORT" ping 2>&1 || echo "Redis 连接失败"
    fi
else
    echo "redis-cli 未安装或配置缺失，跳过连通测试"
fi

echo ""
echo "========== 9. Nginx 配置检查 =========="
if [ -d /etc/nginx/conf.d ]; then
    grep -l poemaster /etc/nginx/conf.d/*.conf 2>/dev/null || echo "无 poemaster 相关 Nginx 配置"
else
    echo "Nginx 配置目录不存在"
fi

echo ""
echo "========== 10. 磁盘与内存 =========="
df -h | grep -E '/opt|/var|/$' | head -n 5
free -h 2>/dev/null || cat /proc/meminfo | head -n 3

echo ""
echo "========== 审计完成 =========="
