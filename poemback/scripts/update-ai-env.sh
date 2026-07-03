#!/bin/bash
set -euo pipefail
# ============================================================
# 一键配置 AI 大模型环境变量并重启 Poemaster 服务
# 用法：sudo bash /opt/poemaster/poemback/scripts/update-ai-env.sh
# ============================================================

ENV_FILE="/opt/poemaster/.env"
AI_KEY="sk-d7861e318a574c40be109678ac90f97a"
AI_MODEL="qwen-turbo"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'
log_info()  { echo -e "${GREEN}[INFO]${NC}  $1"; }
log_warn()  { echo -e "${YELLOW}[WARN]${NC}  $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1"; }

if [ "$EUID" -ne 0 ]; then
  log_error "请使用 sudo 或以 root 身份运行"
  exit 1
fi

if [ ! -f "$ENV_FILE" ]; then
  log_error "环境变量文件不存在: $ENV_FILE"
  exit 1
fi

log_info "===== 1. 备份原 .env 文件 ====="
cp "$ENV_FILE" "${ENV_FILE}.bak.$(date +%Y%m%d-%H%M%S)"
log_info "备份完成"

log_info "===== 2. 更新 AI 环境变量 ====="

# 删除旧的 AI 相关配置（如果存在）
sed -i '/^AI_API_KEY=/d' "$ENV_FILE"
sed -i '/^AI_ENABLED=/d' "$ENV_FILE"
sed -i '/^AI_MODEL=/d' "$ENV_FILE"

# 添加新的 AI 配置
cat >> "$ENV_FILE" <<EOF

# ==========================
# AI 大模型 (阿里云 DashScope / 通义千问)
# ==========================
AI_API_KEY=${AI_KEY}
AI_ENABLED=true
AI_MODEL=${AI_MODEL}
EOF

log_info "AI 环境变量已写入 .env"
log_info "AI_API_KEY=${AI_KEY:0:12}...（已脱敏）"
log_info "AI_MODEL=${AI_MODEL}"

log_info "===== 3. 加载环境变量并验证 ====="
set -a
source "$ENV_FILE"
set +a

if [ -z "${AI_API_KEY:-}" ]; then
  log_error "AI_API_KEY 环境变量为空，加载失败"
  exit 1
fi
log_info "AI_API_KEY 环境变量加载成功"

log_info "===== 4. 重启 Poemaster 服务 ====="
systemctl restart poemaster
sleep 3

if systemctl is-active --quiet poemaster; then
  log_info "服务重启成功"
else
  log_error "服务启动失败，查看日志："
  journalctl -u poemaster -n 30 --no-pager
  log_warn "正在恢复 .env 备份..."
  LATEST_BAK=$(ls -t ${ENV_FILE}.bak.* 2>/dev/null | head -n1)
  if [ -n "$LATEST_BAK" ]; then
    cp "$LATEST_BAK" "$ENV_FILE"
    systemctl restart poemaster
    log_info "已恢复备份并重启"
  fi
  exit 1
fi

log_info "===== 5. 验证 AI 服务状态 ====="
sleep 2
STATUS=$(curl -s http://localhost:8080/api/v1/poetry-games/ai/status 2>/dev/null || echo "")

if [ -n "$STATUS" ]; then
  echo "$STATUS" | python3 -m json.tool 2>/dev/null || echo "$STATUS"
  
  if echo "$STATUS" | grep -q '"configured":true'; then
    log_info "===== AI 大模型配置成功! ====="
  else
    log_warn "AI 服务返回 configured=false，请检查 API Key 是否有效"
    log_warn "登入 DashScope 控制台确认 Key 有效且模型已开通"
  fi
else
  log_warn "无法连接本地 8080 端口检查 AI 状态"
  log_warn "请稍后手动验证: curl http://localhost:8080/api/v1/poetry-games/ai/status"
fi

log_info "===== 操作完成 ====="
