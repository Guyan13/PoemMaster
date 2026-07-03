#!/bin/bash
set -euo pipefail

# ============================================================
# Poemaster 后端一键部署/更新脚本（服务器端执行）
# 前置条件：
#   - 代码已上传到 /opt/poemaster/poemback/
#   - /opt/poemaster/.env 已配置
#   - Java 17 + Maven 3.9+ 已安装
# 用法：sudo bash /opt/poemaster/deploy.sh
# ============================================================

APP_NAME="poemaster"
APP_JAR="poemaster-backend-1.0.0.jar"
APP_DIR="/opt/poemaster"
SOURCE_DIR="$APP_DIR/poemback"
ENV_FILE="$APP_DIR/.env"
SERVICE_FILE="$APP_DIR/poemaster.service"
SYSTEMD_DIR="/etc/systemd/system"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

log_info()  { echo -e "${GREEN}[INFO]${NC}  $1"; }
log_warn()  { echo -e "${YELLOW}[WARN]${NC}  $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }

# -----------------------------
# 前置检查
# -----------------------------
log_info "===== Poemaster 部署开始 ====="

if [ "$EUID" -ne 0 ]; then
  log_error "请使用 sudo 或以 root 身份运行"
  exit 1
fi

if [ ! -f "$ENV_FILE" ]; then
  log_error "环境变量文件不存在: $ENV_FILE"
  log_warn "请先参考 .env.example 创建并填入真实值"
  exit 1
fi

if [ ! -d "$SOURCE_DIR" ]; then
  log_error "源码目录不存在: $SOURCE_DIR"
  exit 1
fi

# -----------------------------
# 编译打包
# -----------------------------
log_info "Step 1/4: Maven 编译打包..."
cd "$SOURCE_DIR"
mvn -f backend/pom.xml clean package -DskipTests

if [ ! -f "backend/target/$APP_JAR" ]; then
  log_error "打包失败: backend/target/$APP_JAR 未生成"
  exit 1
fi

log_info "编译成功: backend/target/$APP_JAR"

# -----------------------------
# 备份旧版本
# -----------------------------
log_info "Step 2/4: 备份旧版本..."
if [ -f "$APP_DIR/$APP_JAR" ]; then
  BACKUP_NAME="poemaster-backend-$(date +%Y%m%d-%H%M%S).jar.bak"
  cp "$APP_DIR/$APP_JAR" "$APP_DIR/$BACKUP_NAME"
  log_info "旧版本已备份: $BACKUP_NAME"
fi

# -----------------------------
# 复制新包 + 服务文件
# -----------------------------
log_info "Step 3/4: 复制新包与 systemd 配置..."
cp "backend/target/$APP_JAR" "$APP_DIR/$APP_JAR"
cp "$SOURCE_DIR/scripts/poemaster.service" "$SYSTEMD_DIR/poemaster.service"
chmod 644 "$SYSTEMD_DIR/poemaster.service"

# 确保日志目录存在
mkdir -p "$APP_DIR/logs"

# -----------------------------
# 重载并启动服务
# -----------------------------
log_info "Step 4/4: 重载 systemd 并启动服务..."
systemctl daemon-reload
systemctl enable poemaster

# 优雅重启
if systemctl is-active --quiet poemaster; then
  log_info "服务运行中，执行优雅重启..."
  systemctl restart poemaster
else
  log_info "服务未运行，执行启动..."
  systemctl start poemaster
fi

sleep 2

if systemctl is-active --quiet poemaster; then
  log_info "===== 部署成功 ====="
  log_info "服务状态: $(systemctl is-active poemaster)"
  log_info "查看日志: sudo journalctl -u poemaster -f"
  log_info "或查看文件: tail -f $APP_DIR/logs/poemaster-backend.log"
else
  log_error "===== 部署失败，服务未启动 ====="
  log_error "查看错误日志: sudo journalctl -u poemaster -n 50"
  exit 1
fi
