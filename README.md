# 高考志愿填报助手 (Gaokao Assistant)

本项目是一个前后端分离的高考志愿填报辅助系统，旨在帮助学生和家长查询高校、专业及录取分数线信息。

## 🛠 技术栈

### 后端 (Backend)
- **核心框架**: Spring Boot 3.3.3
- **编程语言**: Java 17
- **持久层框架**: MyBatis 3.0.3
- **数据库**: H2 (开发环境默认), PostgreSQL (生产环境支持)
- **API 文档**: SpringDoc OpenAPI (Swagger UI)
- **工具库**: OpenCSV (数据导入导出)
- **构建工具**: Maven

### 前端 (Frontend)
- **核心框架**: Vue 3.4
- **构建工具**: Vite 5.4
- **路由管理**: Vue Router 4.3
- **HTTP 客户端**: Axios 1.7
- **UI 开发**: 原生 CSS + Vue 组件

## 🚀 快速启动

### 1. 环境准备
确保您的本地环境已安装：
- **JDK 17** 或更高版本
- **Node.js 18** 或更高版本
- **PowerShell** (Windows 环境)

### 2. 启动后端服务
后端服务位于 `backend` 目录。我们提供了一个便捷的构建脚本。

1. 打开终端，进入 `backend` 目录：
   ```powershell
   cd backend
   ```

2. 运行构建脚本（会自动下载 Maven 并打包）：
   ```powershell
   .\build_backend.ps1
   ```

3. 启动服务（使用 H2 数据库）：
   ```powershell
   & "$env:JAVA_HOME\bin\java.exe" -jar target\assistant-0.1.0.jar --spring.sql.init.data-locations=file:src/main/resources/sql/data-h2.sql
   ```
   *服务默认运行在 8080 端口。*

### 3. 启动前端服务
前端服务位于 `frontend` 目录。

1. 打开一个新的终端窗口，进入 `frontend` 目录：
   ```powershell
   cd frontend
   ```

2. 安装依赖：
   ```powershell
   npm install
   ```

3. 启动开发服务器：
   ```powershell
   npm run dev
   ```
   *前端服务默认运行在 5173 端口。*

## 📚 接口文档
后端启动后，访问以下地址查看 API 文档：
- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

## 📂 项目结构
```
trae_projects/test/
├── backend/            # 后端源码
│   ├── src/            # Java 源码及资源
│   ├── pom.xml         # Maven 配置文件
│   └── build_backend.ps1 # 构建脚本
└── frontend/           # 前端源码
    ├── src/            # Vue 源码
    ├── package.json    # npm 配置文件
    └── vite.config.js  # Vite 配置文件
```
