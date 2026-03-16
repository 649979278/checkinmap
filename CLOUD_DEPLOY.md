# 云端部署指南 - 无需个人服务器

## 方案一：Railway.app（推荐）

Railway 提供免费额度（每月 $5 或 500 小时运行时间），支持 Docker Compose。

### 部署步骤

#### 1. 准备代码

```bash
# 确保所有文件已保存
cd /Users/sirius/Documents/wsx_ownspace/chekinmap/checkinmap

# 创建 .gitignore 文件（如果还没有）
cat > .gitignore << 'EOF'
# Dependencies
node_modules/
.pnp
.pnp.js

# Build outputs
dist/
dist-ssr/
*.local
target/

# IDE
.idea/
.vscode/
*.swp
*.swo

# OS
.DS_Store
Thumbs.db

# Logs
logs/
*.log
npm-debug.log*
yarn-debug.log*
yarn-error.log*

# Environment variables
.env
.env.local
.env.*.local

# Database
*.db
*.sqlite
mysql_data/

# Docker
.dockerignore
EOF
```

#### 2. 创建 GitHub 仓库

```bash
# 初始化 Git 仓库
git init

# 添加所有文件
git add .

# 提交
git commit -m "Initial commit for cloud deployment"

# 在 GitHub 创建仓库后，关联并推送
git remote add origin https://github.com/YOUR_USERNAME/checkinmap.git
git branch -M main
git push -u origin main
```

#### 3. 部署到 Railway

1. 访问 https://railway.app/ 注册账号（可以用 GitHub 账号登录）
2. 点击 "New Project"
3. 选择 "Deploy from GitHub repo"
4. 选择你的 `checkinmap` 仓库
5. Railway 会自动识别 `docker-compose.yml` 并部署

#### 4. 配置环境变量

在 Railway 控制台设置以下环境变量：

- `MYSQL_ROOT_PASSWORD`: 设置一个强密码
- `MYSQL_PASSWORD`: 设置数据库密码
- `SPRING_DATASOURCE_PASSWORD`: 同上

#### 5. 获取访问地址

部署完成后，Railway 会提供：
- 前端地址：https://checkinmap-frontend.railway.app
- 后端地址：https://checkinmap-backend.railway.app

## 方案二：Render.com

Render 提供免费 Web 服务（每月 750 小时）。

### 部署步骤

#### 1. 使用 render.yaml 部署

1. 访问 https://render.com/ 注册账号
2. 点击 "New" → "Blueprint"
3. 连接你的 GitHub 仓库
4. Render 会自动读取 `render.yaml` 配置

#### 2. 手动部署（如果 Blueprint 失败）

创建三个服务：

**MySQL 服务：**
- Type: Private Service
- Name: checkinmap-mysql
- Docker Image: mysql:8.0
- Environment:
  - `MYSQL_ROOT_PASSWORD`: your_password
  - `MYSQL_DATABASE`: checkinmap
  - `MYSQL_USER`: checkinmap
  - `MYSQL_PASSWORD`: your_password
- Disk: 10GB

**后端服务：**
- Type: Web Service
- Name: checkinmap-backend
- Build Command: `cd backend && mvn clean package -DskipTests`
- Start Command: `java -jar backend/target/*.jar`
- Environment:
  - `SPRING_DATASOURCE_URL`: jdbc:mysql://checkinmap-mysql:3306/checkinmap?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
  - `SPRING_DATASOURCE_USERNAME`: checkinmap
  - `SPRING_DATASOURCE_PASSWORD`: your_password

**前端服务：**
- Type: Static Site
- Name: checkinmap-frontend
- Build Command: `cd frontend && npm install && npm run build`
- Publish Directory: `frontend/dist`
- Environment:
  - `VITE_API_URL`: https://checkinmap-backend.onrender.com

## 方案三：Vercel + PlanetScale（前端免费 + 数据库免费）

### 1. 部署前端到 Vercel

```bash
# 安装 Vercel CLI
npm i -g vercel

# 部署前端
cd frontend
vercel

# 按照提示操作
```

### 2. 创建 PlanetScale 数据库

1. 访问 https://planetscale.com/ 注册
2. 创建数据库 `checkinmap`
3. 获取连接字符串
4. 在 Vercel 环境变量中设置数据库连接

### 3. 部署后端

可以使用 Render 或 Railway 部署后端，或者使用 Vercel Serverless Functions（需要修改代码）。

## 方案四：Oracle Cloud 永久免费服务器

Oracle Cloud 提供永久免费的 2核1GB ARM 服务器。

### 1. 注册账号

访问 https://www.oracle.com/cloud/free/ 注册

### 2. 创建 VM 实例

- 选择 ARM 架构（Ampere）
- 配置：2 OCPU, 12GB 内存
- 系统：Ubuntu 22.04

### 3. 部署应用

```bash
# SSH 连接到服务器
ssh ubuntu@你的服务器IP

# 安装 Docker
sudo apt update
sudo apt install docker.io docker-compose -y
sudo usermod -aG docker $USER
newgrp docker

# 克隆代码
git clone https://github.com/YOUR_USERNAME/checkinmap.git
cd checkinmap

# 启动服务
docker-compose up -d

# 配置防火墙
sudo iptables -I INPUT -p tcp --dport 80 -j ACCEPT
sudo iptables -I INPUT -p tcp --dport 8081 -j ACCEPT
```

### 4. 配置域名（可选）

1. 购买域名（阿里云/腾讯云/GoDaddy）
2. 添加 A 记录指向服务器 IP
3. 配置 Nginx 反向代理 + HTTPS

## 推荐方案总结

| 方案 | 优点 | 缺点 | 适合场景 |
|------|------|------|----------|
| **Railway** | 简单易用，支持 Docker Compose | 免费额度有限 | 快速部署，测试使用 |
| **Render** | 稳定可靠，免费额度充足 | 需要分别部署多个服务 | 生产环境 |
| **Vercel+PlanetScale** | 前端性能优秀 | 需要修改后端代码 | 纯展示型应用 |
| **Oracle Cloud** | 永久免费，资源充足 | 需要手动配置 | 长期使用 |

## 部署后配置

### 1. 初始化数据库

部署完成后，需要执行数据库初始化：

```bash
# 进入后端容器
docker exec -it checkinmap-backend /bin/sh

# 或者直接在主机执行
docker exec -i checkinmap-mysql mysql -u root -p checkinmap < backend/src/main/resources/sql/add_attractions.sql
```

### 2. 验证部署

访问以下地址验证：
- 前端页面：提供的域名
- API 测试：`https://your-domain.com/api/attractions`
- 健康检查：`https://your-domain.com/api/attractions/districts`

### 3. 绑定自定义域名（可选）

在 Railway/Render 控制台：
1. 进入项目设置
2. 找到 "Custom Domain"
3. 添加你的域名
4. 按照提示配置 DNS

## 注意事项

1. **免费额度**：注意监控使用量，避免超额收费
2. **数据备份**：定期备份数据库
3. **安全**：修改默认密码，启用 HTTPS
4. **休眠**：免费服务可能会休眠，首次访问可能需要等待启动

## 需要帮助？

如果在部署过程中遇到问题：
1. 查看服务日志
2. 检查环境变量配置
3. 确认端口是否正确开放
