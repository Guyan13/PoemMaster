#!/bin/bash
# ============================================================
# 方案 B：直接粘贴到 ECS Web 控制台执行（无需上传文件）
# 以下命令逐行复制粘贴到 ECS 的 root 终端中执行
# ============================================================

# 步骤1：备份当前 .env
cp /opt/poemaster/.env /opt/poemaster/.env.bak.$(date +%Y%m%d-%H%M%S)

# 步骤2：删除旧的 AI 配置（如果有）
sed -i '/^AI_API_KEY=/d' /opt/poemaster/.env
sed -i '/^AI_ENABLED=/d' /opt/poemaster/.env
sed -i '/^AI_MODEL=/d' /opt/poemaster/.env

# 步骤3：写入新的 AI 配置
cat >> /opt/poemaster/.env << 'ENVEOF'

# ==========================
# AI 大模型 (阿里云 DashScope / 通义千问)
# ==========================
AI_API_KEY=sk-d7861e318a574c40be109678ac90f97a
AI_ENABLED=true
AI_MODEL=qwen-turbo
ENVEOF

# 步骤4：验证配置已写入
echo "=== 验证 .env 中的 AI 配置 ==="
grep -E '^AI_' /opt/poemaster/.env

# 步骤5：重启服务
systemctl restart poemaster
sleep 3
systemctl is-active poemaster && echo "服务重启成功" || { echo "服务启动失败！"; journalctl -u poemaster -n 20; }

# 步骤6：验证 AI 服务状态
sleep 2
curl -s http://localhost:8080/api/v1/poetry-games/ai/status 2>/dev/null | python3 -m json.tool || echo "请稍后手动验证"
