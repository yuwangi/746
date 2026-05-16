# 用户认证与新闻管理系统

这是一个基于 **Spring Boot**, **Thymeleaf**, 和 **MySQL** 的全栈 Web 应用，实现了完整的用户认证和新闻管理功能。项目完全**容器化**，支持 Docker 一键启动。

## 主要功能

### 1. 用户认证 (User Authentication)
*   **注册 & 登录**: 支持**用户名**或**邮箱**登录。
*   **安全机制**: 
    *   密码使用 BCrypt 加密存储。
    *   **账户锁定**: 连续 5 次登录失败，从锁定时刻起 30 分钟内禁止登录。
    *   支持 "记住我" 功能（7天免登录）。
*   **密码管理**: 用户可修改密码，并可选择修改后**保持登录状态**或**强制重新登录**。

### 2. 新闻管理 (News Management)
*   **CRUD 操作**: 完整的新闻增删改查流程。
*   **富文本编辑**: 集成 Quill 编辑器，支持丰富的文本格式。
*   **图片上传**: 支持上传新闻封面图片，并持久化存储。
*   **列表功能**:
    *   **分页**: 标准的分页展示。
    *   **搜索**: 按新闻标题模糊搜索。
    *   **筛选**: 按新闻分类（政治、经济、科技等）筛选。
    *   **批量删除**: 支持多选新闻进行批量删除。
*   **UI/UX**: 
    *   现代化 UI 设计，使用蓝紫色调和玻璃拟态效果。
    *   自定义的删除确认弹窗，动画流畅。

## 技术栈

*   **后端**: Spring Boot 2.7.x, Spring Security, Spring Data JPA
*   **数据库**: MySQL 8.0
*   **前端**: Thymeleaf (服务端渲染), Vanilla CSS, JavaScript
*   **构建与部署**: Maven, Docker, Docker Compose

## 快速开始 (Run with Docker)

### 前置条件
*   请确保本地已安装并启动 **Docker Desktop** 或 Docker Engine。

### 启动步骤

1.  **运行启动脚本**:
    ```bash
    sh run.sh
    ```
    或者直接使用 docker 命令:
    ```bash
    docker compose up --build -d
    ```

2.  **访问应用**:
    *   打开浏览器访问: [http://localhost:8081](http://localhost:8081)
    *   系统会自动跳转到登录页。

3.  **使用流程**:
    *   点击 "注册账户" 创建一个新用户（默认角色为管理员）。
    *   使用注册的用户名或邮箱登录。
    *   进入新闻列表页，点击 "添加新闻" 发布内容。

## 项目结构

```
├── backend/
│   ├── Dockerfile          # 后端构建文件 (Multi-stage)
│   ├── pom.xml             # Maven 依赖配置
│   └── src/
│       ├── main/java/      # Java 源代码 (Controller, Service, Entity...)
│       └── main/resources/ # 配置文件及静态资源 (templates, static...)
├── docker-compose.yml      # Docker 服务编排
├── run.sh                  # 一键启动脚本
├── package.sh              # 项目打包脚本
└── README.md               # 项目说明文档
```

## 注意事项
*   **数据库数据**: 数据持久化存储在 Docker Volume `db_data` 中，重启容器数据不丢失。
*   **图片存储**: 上传的图片存储在容器内的 `/uploads` 目录，并映射到宿主机的 `uploads` 卷。
*   **端口**: 
    *   应用访问端口: `8081`
    *   数据库映射端口: `3307` (避免与本地 3306 冲突)
