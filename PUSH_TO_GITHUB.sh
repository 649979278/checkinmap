#!/bin/bash
# 推送代码到 GitHub 仓库的脚本

echo "=== 开始推送代码到 GitHub ==="

# 1. 配置 Git 用户信息（如果还没有配置）
git config user.name "649979278"
git config user.email "your-email@example.com"

# 2. 添加所有更改
git add .

# 3. 提交更改
git commit -m "Add Docker deployment config and 126 attractions

- Add Docker support for frontend, backend and database
- Add deployment configs for Railway, Render, Vercel
- Add 126 Beijing attractions data
- Update UI with pagination and district filter
- Add entertainment category for family attractions"

# 4. 设置远程仓库
git remote add origin https://github.com/649979278/checkinmap.git 2>/dev/null || git remote set-url origin https://github.com/649979278/checkinmap.git

# 5. 推送到 GitHub
echo "正在推送到 GitHub..."
echo "提示：需要输入你的 GitHub 用户名和密码（或 Personal Access Token）"
git push -u origin master

echo "=== 推送完成 ==="
echo ""
echo "如果推送成功，请访问: https://github.com/649979278/checkinmap"
echo ""
echo "接下来部署到 Railway:"
echo "1. 访问 https://railway.app/"
echo "2. 用 GitHub 登录"
echo "3. 点击 New Project -> Deploy from GitHub repo"
echo "4. 选择 checkinmap 仓库"
