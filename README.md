# 学生请假管理系统

基于若依（RuoYi）前后端分离架构风格开发的学生请假管理系统，实现学生在线请假申请、教师审核等功能。

## 🛠 技术栈

- **Frontend**: Vue 3 + Vite + Element Plus + Pinia
- **Backend**: Spring Boot 2.7 + MyBatis-Plus + Spring Security + JWT
- **Database**: MySQL 8.0 + Redis 7

## 🚀 启动指南 (How to Run)

### 使用 Docker Compose 一键启动（推荐）

1. 确保 Docker Desktop 已安装并启动
2. 在项目根目录执行：

```bash
docker compose up --build
```

3. 等待所有服务启动完成（首次启动约需 3-5 分钟）
4. 访问前端页面：http://localhost

### 本地开发环境启动

#### 后端启动

```bash
cd backend
mvn spring-boot:run
```

#### 前端启动

```bash
cd frontend
npm install
npm run dev
```

## 🔗 服务地址 (Services)

| 服务 | 地址 |
|------|------|
| Frontend | http://localhost (Docker)
| Backend API | http://localhost:8080/api |
| MySQL | localhost:3306 |
| Redis | localhost:6379 |

## 🧪 测试账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 学生 | 2024001 | 123456 |
| 学生 | 2024002 | 123456 |
| 学生 | 2024003 | 123456 |
| 教师 | T001 | 123456 |
| 教师 | T002 | 123456 |

## 📁 项目结构

```
leave/
├── backend/                    # Spring Boot 后端
│   ├── src/
│   │   ├── main/java/com/leave/
│   │   │   ├── common/        # 公共类（Result、常量等）
│   │   │   ├── config/        # 配置类
│   │   │   ├── controller/    # 控制器
│   │   │   ├── dto/           # 数据传输对象
│   │   │   ├── entity/        # 实体类
│   │   │   ├── exception/     # 异常处理
│   │   │   ├── mapper/        # MyBatis Mapper
│   │   │   ├── security/      # 安全配置
│   │   │   ├── service/       # 服务层
│   │   │   └── vo/            # 视图对象
│   │   └── resources/
│   │       └── application.yml
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                   # Vue 3 前端
│   ├── src/
│   │   ├── api/               # API 接口
│   │   ├── layouts/           # 布局组件
│   │   ├── router/            # 路由配置
│   │   ├── stores/            # Pinia 状态管理
│   │   ├── styles/            # 全局样式
│   │   ├── utils/             # 工具函数
│   │   └── views/             # 页面组件
│   ├── package.json
│   ├── vite.config.js
│   ├── nginx.conf
│   └── Dockerfile
├── sql/
│   └── init.sql               # 数据库初始化脚本
├── docker-compose.yml
└── README.md
```

## 📋 功能清单

### 学生端功能

- ✅ 登录 / 退出
- ✅ 个人信息查看与修改
- ✅ 请假申请（填写请假类型、时间、原因）
- ✅ 查看我的请假记录（分页、状态筛选）
- ✅ 查看审核结果与教师备注

### 教师端功能

- ✅ 登录 / 退出
- ✅ 个人信息查看与修改
- ✅ 查看全部请假申请（条件查询：学生姓名、日期范围、状态）
- ✅ 审核请假（通过 / 驳回）
- ✅ 填写审核意见
- ✅ 查看历史审核记录

## 🗄 数据库设计

### 学生表 (tb_student)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| student_no | varchar(50) | 学号 |
| name | varchar(50) | 姓名 |
| gender | char(1) | 性别（0男 1女） |
| class_name | varchar(100) | 班级 |
| phone | varchar(20) | 手机号 |
| password | varchar(100) | 密码（BCrypt 加密） |
| create_time | datetime | 创建时间 |

### 教师表 (tb_teacher)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| teacher_no | varchar(50) | 工号 |
| name | varchar(50) | 姓名 |
| phone | varchar(20) | 手机号 |
| password | varchar(100) | 密码（BCrypt 加密） |
| create_time | datetime | 创建时间 |

### 请假表 (tb_leave)

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| student_id | bigint | 学生ID |
| student_name | varchar(50) | 学生姓名 |
| leave_type | varchar(20) | 请假类型（sick/personal/other） |
| start_time | datetime | 开始时间 |
| end_time | datetime | 结束时间 |
| reason | text | 请假原因 |
| status | char(1) | 状态（0待审核 1通过 2驳回） |
| audit_reason | text | 审核意见 |
| audit_time | datetime | 审核时间 |
| create_time | datetime | 创建时间 |

## 🔌 API 接口

### 认证接口

| 方法 | 接口 | 说明 |
|------|------|------|
| POST | /api/auth/login | 登录 |
| POST | /api/auth/logout | 退出登录 |

### 用户接口

| 方法 | 接口 | 说明 |
|------|------|------|
| GET | /api/user/info | 获取当前用户信息 |
| PUT | /api/user/info | 更新用户信息 |
| PUT | /api/user/password | 修改密码 |

### 请假接口

| 方法 | 接口 | 说明 |
|------|------|------|
| POST | /api/leave/apply | 学生提交请假申请 |
| GET | /api/leave/myList | 学生查看自己的请假记录 |
| GET | /api/leave/list | 教师查看全部请假记录 |
| PUT | /api/leave/audit | 教师审核请假 |
| GET | /api/leave/{id} | 获取请假详情 |
| GET | /api/leave/pendingCount | 获取待审核数量 |

## 📝 开发说明

### 密码加密

系统使用 BCrypt 加密算法存储密码，初始密码 `123456` 对应的加密值为：
```
$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2
```

### JWT Token

- Token 有效期：24 小时
- Token 存储在 LocalStorage
- 请求时通过 Authorization Header 传递：`Bearer {token}`

## 🐳 Docker 镜像

| 服务 | 镜像 |
|------|------|
| MySQL | mysql:8.0 |
| Redis | redis:7-alpine |
| 后端构建 | maven:3.9-eclipse-temurin-17-alpine |
| 后端运行 | eclipse-temurin:17-jre-alpine |
| 前端构建 | node:20-alpine |
| 前端运行 | nginx:alpine |

## 📄 License

MIT License
