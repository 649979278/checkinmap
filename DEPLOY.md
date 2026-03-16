# 北京城六区景点打卡系统 - Docker 部署指南

## 项目简介

这是一个基于 Spring Boot + Vue3 的景点打卡系统，包含 126 个北京城六区的景点，支持打卡记录和探索进度追踪。

## 系统架构

- **前端**: Vue3 + Vite + TypeScript
- **后端**: Spring Boot 3.2 + MyBatis
- **数据库**: MySQL 8.0
- **部署**: Docker + Docker Compose

## 部署方式

### 方式一：本地 Docker Compose 部署

#### 1. 环境要求

- Docker 20.10+
- Docker Compose 2.0+
- 服务器内存 >= 2GB

#### 2. 部署步骤

```bash
# 1. 克隆代码到服务器
git clone <your-repo-url>
cd checkinmap

# 2. 启动所有服务
docker-compose up -d

# 3. 查看服务状态
docker-compose ps

# 4. 查看日志
docker-compose logs -f
```

#### 3. 访问应用

- 前端页面: http://localhost 或 http://服务器IP
- 后端 API: http://localhost:8081/api/attractions
- MySQL: localhost:3306 (用户名: checkinmap, 密码: checkinmap123)

#### 4. 停止服务

```bash
docker-compose down

# 停止并删除数据卷（谨慎使用）
docker-compose down -v
```

### 方式二：云服务器部署（推荐）

#### 1. 购买云服务器

推荐配置：
- CPU: 2核+
- 内存: 4GB+
- 带宽: 5Mbps+
- 系统: Ubuntu 22.04 LTS / CentOS 8

#### 2. 服务器初始化

```bash
# 更新系统
sudo apt update && sudo apt upgrade -y

# 安装 Docker
curl -fsSL https://get.docker.com | sh
sudo systemctl enable docker
sudo systemctl start docker

# 安装 Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose

# 添加当前用户到 docker 组
sudo usermod -aG docker $USER
newgrp docker
```

#### 3. 部署应用

```bash
# 创建应用目录
mkdir -p ~/checkinmap
cd ~/checkinmap

# 上传代码到服务器（通过 scp 或 git）
# 方式1: scp
scp -r /本地路径/checkinmap/* root@服务器IP:~/checkinmap/

# 方式2: git
git clone <your-repo-url> .

# 启动服务
docker-compose up -d
```

#### 4. 配置域名和 HTTPS（可选）

使用 Nginx 反向代理 + Let's Encrypt：

```bash
# 安装 Nginx
sudo apt install nginx -y

# 创建 Nginx 配置文件
sudo tee /etc/nginx/sites-available/checkinmap << 'EOF'
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        proxy_pass http://localhost:80;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection 'upgrade';
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_cache_bypass $http_upgrade;
    }
}
EOF

# 启用配置
sudo ln -s /etc/nginx/sites-available/checkinmap /etc/nginx/sites-enabled/
sudo nginx -t
sudo systemctl reload nginx

# 安装 Certbot 获取 HTTPS 证书
sudo apt install certbot python3-certbot-nginx -y
sudo certbot --nginx -d your-domain.com
```

### 方式三：GitHub + 免费云服务部署

#### 1. 推送到 GitHub

```bash
# 在 GitHub 创建仓库
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/yourusername/checkinmap.git
git push -u origin main
```

#### 2. 使用 Render.com 免费部署

1. 访问 https://render.com/ 注册账号
2. 创建 Blueprint
3. 连接 GitHub 仓库
4. 选择 `docker-compose.yml` 文件
5. 点击部署

#### 3. 使用 Railway.app 免费部署

1. 访问 https://railway.app/ 注册账号
2. 从 GitHub 导入项目
3. 自动识别 Docker Compose 配置
4. 点击部署

#### 4. 使用 Oracle Cloud 免费服务器

Oracle Cloud 提供永久免费的 2核1GB ARM 服务器：

1. 注册 https://www.oracle.com/cloud/free/
2. 创建 VM 实例（选择 ARM 架构）
3. 按照方式二部署

## 数据备份与恢复

### 备份数据库

```bash
# 备份到文件
docker exec checkinmap-mysql mysqldump -u root -prootpassword123 checkinmap > backup.sql

# 压缩备份
gzip backup.sql
```

### 恢复数据库

```bash
# 解压
gunzip backup.sql.gz

# 恢复
docker exec -i checkinmap-mysql mysql -u root -prootpassword123 checkinmap < backup.sql
```

## 常见问题

### 1. 端口被占用

```bash
# 查看端口占用
sudo lsof -i :80
sudo lsof -i :8081
sudo lsof -i :3306

# 修改 docker-compose.yml 中的端口映射
# 例如将 80:80 改为 8080:80
```

### 2. 内存不足

```bash
# 查看内存使用
free -h

# 添加 Swap 分区
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile
```

### 3. 容器启动失败

```bash
# 查看日志
docker-compose logs mysql
docker-compose logs backend
docker-compose logs frontend

# 重启单个服务
docker-compose restart backend
```

### 4. 数据库连接失败

```bash
# 检查 MySQL 状态
docker-compose ps

# 进入 MySQL 容器
docker exec -it checkinmap-mysql mysql -u root -prootpassword123

# 检查用户权限
SELECT user, host FROM mysql.user;
```

## 更新部署

```bash
# 拉取最新代码
git pull origin main

# 重新构建并启动
docker-compose down
docker-compose up -d --build

# 查看更新后的状态
docker-compose ps
```

## 性能优化

### 1. 启用 Gzip 压缩

前端 Nginx 已默认启用 Gzip。

### 2. 数据库优化

```sql
-- 添加索引（已包含在 init.sql 中）
CREATE INDEX idx_district ON attractions(district);
CREATE INDEX idx_category ON attractions(category);
```

### 3. 使用 CDN（生产环境）

将静态资源上传到 CDN，修改前端配置。

## 安全建议

1. **修改默认密码**: 修改 `docker-compose.yml` 中的 MySQL 密码
2. **关闭不必要的端口**: 使用防火墙只开放 80/443 端口
3. **定期更新**: 定期更新 Docker 镜像和系统补丁
4. **启用 HTTPS**: 生产环境必须使用 HTTPS

## 联系支持

如有问题，请提交 Issue 或联系开发者。
