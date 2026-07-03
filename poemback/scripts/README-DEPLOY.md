# Poemaster 后端生产环境部署指南

## 一、服务器环境要求

| 组件 | 版本要求 | 检查命令 |
|:---|:---|:---|
| OS | Linux (CentOS 7+/Ubuntu 20.04+) | `uname -a` |
| Java | 17+ | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| PostgreSQL | 15+ | `psql --version` |
| Redis | 6+ | `redis-cli --version` |
| Nginx | 1.20+ | `nginx -v` |

## 二、首次部署流程

### 1. 创建目录与用户

```bash
sudo useradd -r -s /bin/false poemaster
sudo mkdir -p /opt/poemaster/logs
sudo chown -R poemaster:poemaster /opt/poemaster
```

### 2. 上传代码

通过 WinSCP 将本仓库上传到 `/opt/poemaster/poemback/`。

### 3. 配置环境变量

```bash
sudo cp /opt/poemaster/poemback/scripts/.env.example /opt/poemaster/.env
sudo vim /opt/poemaster/.env
# 填入所有真实值后保存
sudo chmod 600 /opt/poemaster/.env
```

### 4. 执行部署脚本

```bash
sudo bash /opt/poemaster/poemback/scripts/deploy.sh
```

脚本会自动完成：编译 → 备份旧版 → 复制新包 → 注册 systemd → 启动服务。

### 5. 验证服务

```bash
# 查看服务状态
sudo systemctl status poemaster

# 查看实时日志
sudo journalctl -u poemaster -f

# 测试健康接口
curl http://localhost:8080/actuator/health
```

## 三、Nginx 反向代理配置

将 `scripts/nginx-poemaster.conf` 复制到服务器 `/etc/nginx/conf.d/` 并修改 `server_name` 为你的域名，然后：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 四、日常更新

后续只需重复步骤 2（传代码）+ 步骤 4（执行 deploy.sh）即可。

## 五、常用运维命令

```bash
# 重启
sudo systemctl restart poemaster

# 停止
sudo systemctl stop poemaster

# 查看最近 100 行日志
sudo journalctl -u poemaster -n 100

# 查看启动日志（文件）
sudo tail -f /opt/poemaster/logs/poemaster-backend.log
```
