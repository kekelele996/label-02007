# 智能记账系统 (Smart Accounting System)

## How to Run

### Docker 方式（推荐）
```bash
cd smart-accounting-system

# 方式一：使用部署脚本
./scripts/deploy.sh start      # Linux/Mac
scripts\deploy.bat start       # Windows

# 方式二：直接使用 docker-compose
docker-compose up --build -d
```

### 生产环境部署
```bash
# 通过环境变量配置敏感信息
export JWT_SECRET="your-production-secret-key-at-least-256-bits"
export MYSQL_PASSWORD="your-secure-password"
docker-compose up -d
```

### 本地开发方式

1. 启动 MySQL 并执行建表脚本
```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

2. 启动后端
```bash
cd backend
mvn spring-boot:run
```

3. 启动前端
```bash
cd frontend
npm install
npm run dev
```

## Services

### Docker 部署
| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:8081 | Nginx 托管 |
| 后端 API | http://localhost:8080 | Spring Boot 3 |
| MySQL | localhost:3306 | 数据库 |

### 本地开发
| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:5173 | Vite 开发服务器 |
| 后端 API | http://localhost:8080 | Spring Boot 3 |
| MySQL | localhost:3306 | 数据库 |

## 测试账号

| 用户名 | 密码 |
|--------|------|
| test | 123456 |

或直接注册新账号使用。

## 题目内容

创建一个 Spring Boot + Vue + MyBatis 的智能记账系统项目

- 项目名称: smart-accounting-system
- 后端技术: Spring Boot 3.2.4, Java 17, MyBatis Plus 3.5.6, MySQL 8.0
- 前端技术: Vue 3, Element Plus, Axios, Vue Router 4
- 构建工具: Maven + npm

## 功能特性

- 用户认证：登录、注册、JWT 鉴权
- 记账管理：收支记录的增删改查
- 分类管理：自定义收入/支出分类
- 统计报表：收支汇总、分类占比、趋势图表

## 安全特性

### 密码安全
- 使用 BCrypt 算法加密存储密码（Spring Security Crypto）
- 自适应哈希函数，抵抗暴力破解

### 配置安全
- JWT 密钥通过环境变量注入：`JWT_SECRET`
- 数据库密码通过环境变量注入：`MYSQL_PASSWORD`
- 配置文件仅包含开发环境默认值

### 错误码体系
统一错误码枚举 `ErrorCode`：
- 1xxx: 通用错误（系统异常、参数校验）
- 2xxx: 认证错误（未登录、Token无效、密码错误）
- 3xxx: 业务错误（资源不存在、无权限）

### 操作日志
- 使用 AOP 切面记录关键操作（增删改）
- 日志包含：用户ID、操作模块、操作类型、耗时、异常信息

## 技术架构

```
smart-accounting-system/
├── backend/                 # Spring Boot 后端
│   ├── src/main/java/
│   │   ├── aop/            # 操作日志切面
│   │   ├── common/         # 通用类（Result, ErrorCode）
│   │   ├── config/         # 配置类（Security, Web）
│   │   ├── controller/     # 控制器
│   │   ├── dto/            # 数据传输对象
│   │   ├── entity/         # 实体类
│   │   ├── exception/      # 异常处理
│   │   ├── interceptor/    # 拦截器
│   │   ├── mapper/         # MyBatis Mapper
│   │   ├── service/        # 服务层
│   │   └── util/           # 工具类
│   ├── src/main/resources/ # 配置文件
│   ├── pom.xml             # Maven 依赖
│   └── Dockerfile
├── frontend/               # Vue 3 前端
│   ├── src/
│   │   ├── api/           # API 接口
│   │   ├── components/    # 组件
│   │   ├── router/        # 路由
│   │   ├── stores/        # Pinia 状态
│   │   ├── styles/        # 样式
│   │   └── views/         # 页面
│   ├── package.json       # npm 依赖
│   └── Dockerfile
├── docs/                   # 项目文档
├── scripts/               # 部署脚本和数据初始化
│   ├── deploy.sh          # Linux/Mac 部署脚本
│   ├── deploy.bat         # Windows 部署脚本
│   └── init-data.sql      # 数据初始化 SQL
├── docker-compose.yml      # Docker 编排
└── README.md
```

## 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| JWT_SECRET | JWT 签名密钥 | 开发环境默认值 |
| JWT_EXPIRATION | Token 过期时间(ms) | 86400000 (24h) |
| MYSQL_HOST | MySQL 主机 | localhost |
| MYSQL_PORT | MySQL 端口 | 3306 |
| MYSQL_DATABASE | 数据库名 | smart_accounting |
| MYSQL_USER | 数据库用户 | root |
| MYSQL_PASSWORD | 数据库密码 | root123 |
