# ============================================
# 全栈 Dockerfile — JAVA 后端 + Static 前端
# docker build -t app . && docker run -p 80:80 app
# ============================================

# 无前端构建步骤（静态文件直接拷贝）
FROM nginx:alpine
WORKDIR /app
COPY frontend/ /usr/share/nginx/html

# 后端代码也拷贝到容器中（供参考，实际运行需配置）
COPY backend/ /app/backend/

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
