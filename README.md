# 🏫 QFNU Leaver

> 曲阜师范大学学生请假管理系统后端服务  
> *Qufu Normal University — Student Leave Management Backend Service*

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.8-6DB33F?style=flat-square&logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=flat-square&logo=apache-maven&logoColor=white)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=flat-square&logo=mysql&logoColor=white)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green?style=flat-square)](LICENSE)

---

## 📖 项目简介

**QFNU Leaver** 是一个基于 Spring Boot 3 开发的学生请假管理系统后端服务。学生可以通过前端提交请假申请，系统自动生成 **二维码凭证**，宿舍管理员或保安等第三方通过扫码即可验证学生的请假状态。系统集成了 JWT 认证、IP 限流、AOP 日志、全局异常处理等企业级特性，并已通过 Docker 实现生产环境部署。

> A production-grade student leave management backend for Qufu Normal University. Students submit leave requests, and the system generates QR codes that can be scanned by dormitory staff or security guards to verify leave status in real time.

---

## ✨ 核心特性

| 特性 | 说明 |
|------|------|
| 🔐 **JWT 无状态认证** | 基于 HMAC-SHA256 的 JWT 令牌认证，ThreadLocal 上下文传递用户信息 |
| 📱 **二维码验证** | 请假数据提交后自动生成二维码（Base64 PNG），扫码即可核验请假状态 |
| 🛡️ **双层 IP 限流** | 滑动窗口算法，敏感接口 5次/分钟，全局 60次/分钟，超限自动封禁 24 小时 |
| 📝 **AOP 切面日志** | 面向切面编程记录所有 Controller 请求/响应，日志自动滚动压缩归档 |
| ⚠️ **全局异常处理** | `@RestControllerAdvice` 统一处理 401/404/409/429/500 等 10+ 种异常场景 |
| 📄 **分页查询** | PageHelper 支持请假历史记录的分页检索 |
| 🐳 **Docker 部署** | 提供 Dockerfile + docker-compose.yml，一行命令上线 |
| 🌐 **CORS 跨域** | 精细化的跨域配置，支持生产域名与本地开发 |
| 🔑 **BCrypt 加密** | 用户密码使用 BCrypt 哈希存储，安全可靠 |
| 📊 **Actuator 监控** | 集成 Spring Boot Actuator，支持健康检查与运行时指标 |

---

## 🧱 技术架构

```
┌─────────────────────────────────────────────────────────┐
│                     Frontend (Vue 3)                     │
│              qfnu-leaver.plaguew.site                    │
└─────────────────────┬───────────────────────────────────┘
                      │  HTTP / JSON
                      ▼
┌─────────────────────────────────────────────────────────┐
│                  Spring Boot 3.5.8                       │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │  Controller  │  │ Interceptor  │  │     AOP       │  │
│  │  ─ Auth      │  │  ─ Auth ✓    │  │  ─ WebLog     │  │
│  │  ─ Generate  │  │  ─ Limit ✓   │  │    Aspect     │  │
│  │  ─ Info      │  │              │  │               │  │
│  │  ─ Operator  │  │              │  │               │  │
│  └──────┬───────┘  └──────────────┘  └───────────────┘  │
│         │                                                │
│  ┌──────┴───────┐     ┌──────────────────┐              │
│  │   Service    │────▶│  GlobalException │              │
│  │  ─ User      │     │     Handler      │              │
│  │  ─ Generate  │     └──────────────────┘              │
│  │  ─ Data      │                                       │
│  └──────┬───────┘                                       │
│         │                                                │
│  ┌──────┴───────┐     ┌──────────────────┐              │
│  │   Mapper     │◀───▶│     MyBatis      │              │
│  │ (MyBatis XML)│     │   XML Mapper     │              │
│  └──────┬───────┘     └──────────────────┘              │
└─────────┼──────────────────────────────────────────────┘
          │
          ▼
┌─────────────────────────────────────────────────────────┐
│                      MySQL 8.0                            │
│                   Database: qfnu_leaver                   │
│               Tables: user, data                          │
└─────────────────────────────────────────────────────────┘
```

---

## 🛠️ 技术栈

| 层级 | 技术 | 版本 |
|------|------|------|
| **语言** | Java | 21 |
| **框架** | Spring Boot | 3.5.8 |
| **构建** | Maven | 3.9+ |
| **ORM** | MyBatis + MyBatis Spring Boot Starter | 3.0.5 |
| **数据库** | MySQL | 8.0 |
| **认证** | JJWT (io.jsonwebtoken) | 0.12.6 |
| **加密** | Spring Security Crypto (BCrypt) | — |
| **二维码** | ZXing (Google Zebra Crossing) | 3.5.3 |
| **ID 生成** | JNanoId | 2.0.0 |
| **分页** | PageHelper | 2.1.0 |
| **AOP** | Spring Boot AOP + AspectJ | — |
| **监控** | Spring Boot Actuator | — |
| **工具** | Lombok | — |
| **容器化** | Docker + Docker Compose | — |

---

## 📡 API 接口文档

### 认证模块 `/api/auth`

| 方法 | 路径 | 认证 | 描述 |
|------|------|:----:|------|
| POST | `/api/auth/register` | ✗ | 用户注册（学号 + 姓名 + 密码） |
| POST | `/api/auth/login` | ✗ | 用户登录，返回 JWT Token |
| GET | `/api/auth/check` | ✓ | 验证 Token 是否有效 |

### 生成模块 `/api/generate`

| 方法 | 路径 | 认证 | 描述 |
|------|------|:----:|------|
| POST | `/api/generate/upload` | ✓ | 提交请假数据，返回二维码 Base64 |

### 信息模块 `/api/info`

| 方法 | 路径 | 认证 | 描述 |
|------|------|:----:|------|
| GET | `/api/info/verify/{id}` | ✗ | 🔓 公开接口：扫码查询请假数据 |
| GET | `/api/info/getDataById/{id}` | ✓ | 根据 ID 查询请假数据 |
| GET | `/api/info` | ✓ | 获取当前登录用户信息 |
| GET | `/api/info/getLatestData` | ✓ | 获取用户最新一条请假记录 |
| GET | `/api/info/getHistory` | ✓ | 分页查询请假历史 (`pageNum`, `pageSize`) |

### 操作模块 `/api/operate`

| 方法 | 路径 | 认证 | 描述 |
|------|------|:----:|------|
| DELETE | `/api/operate/delete/{id}` | ✓ | 删除指定请假记录 |

### 统一响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": { ... }
}
```

---

## 🗄️ 数据库设计

### `user` 表 — 学生用户

| 列名 | 类型 | 说明 |
|------|------|------|
| `id` | CHAR(10) PK | 学号 |
| `name` | VARCHAR(50) | 姓名 |
| `password` | VARCHAR(100) | BCrypt 加密密码 |
| `add_time` | DATETIME | 创建时间 |
| `update_time` | DATETIME | 更新时间 |

### `data` 表 — 请假记录

| 列名 | 类型 | 说明 |
|------|------|------|
| `id` | CHAR(10) PK | NanoID 唯一标识 |
| `time` | TIMESTAMP | 操作时间 |
| `name` | VARCHAR(10) | 学生姓名 |
| `stu_id` | CHAR(10) FK | 学号（外键） |
| `type` | CHAR(2) | 请假类型：短假 / 长假 |
| `is_leave` | CHAR(1) | 是否离校：是 / 否 |
| `reason` | CHAR(2) | 原因类别：事假 / 病假 |
| `description` | VARCHAR(255) | 详细原因描述 |
| `destination` | VARCHAR(50) | 目的地 |
| `start_time` | DATETIME | 开始时间 |
| `end_time` | DATETIME | 结束时间 |
| `class_period` | VARCHAR(30) | 涉及节次 |
| `state` | VARCHAR(5) | 审核状态（默认：审核通过） |
| `teacher` | VARCHAR(10) | 审批老师 |

---

## 🚀 快速开始

### 环境要求

- **JDK** 21+
- **Maven** 3.9+
- **MySQL** 8.0+
- **Docker** (可选)

### 1. 克隆项目

```bash
git clone https://github.com/plaguewzk/qfnu-leaver.git
cd qfnu-leaver
```

### 2. 配置数据库

创建 MySQL 数据库：

```sql
CREATE DATABASE IF NOT EXISTS qfnu_leaver
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

> 数据表由 `src/main/resources/sql/init.sql` 在应用启动时自动创建。

### 3. 配置环境变量

#### 方式一：开发环境（使用 `application-dev.yml`）

编辑 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/qfnu_leaver
    username: root
    password: your_password
qfnu-leaver:
  secret: your-jwt-secret-key
  QR-code-website: http://localhost:5173/verify
```

使用 dev profile 启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

#### 方式二：生产环境（环境变量）

```bash
export DB_HOST=your-mysql-host
export DB_USERNAME=your-username
export DB_PASSWORD=your-password
export QFNU_LEAVER_SECRET=your-jwt-secret
export QR_CODE_WEBSITE=https://your-frontend.com/verify

mvn clean package -DskipTests
java -jar target/qfnu-leaver-0.2.0.jar
```

### 4. Docker 部署（推荐）

```bash
# 构建并启动
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止
docker-compose down
```

---

## 📁 项目结构

```
qfnu-leaver/
├── src/main/java/io/github/plaguewzk/qfnuleaver/
│   ├── QfnuLeaverApplication.java          # 启动类
│   ├── configuration/
│   │   └── WebConfiguration.java           # CORS / 拦截器 / BCrypt 配置
│   ├── controller/
│   │   ├── AuthController.java             # 认证接口
│   │   ├── GenerateController.java         # 请假 + 二维码生成
│   │   ├── GetInfoController.java          # 信息查询
│   │   └── OperatorController.java         # 管理操作
│   ├── service/
│   │   ├── UserService.java                # 用户业务逻辑
│   │   ├── GenerateService.java            # 二维码生成逻辑
│   │   └── DataService.java                # 请假数据 CRUD
│   ├── mapper/
│   │   ├── UserMapper.java                 # 用户 Mapper 接口
│   │   └── DataMapper.java                 # 数据 Mapper 接口
│   ├── pojo/
│   │   ├── User.java                       # 用户实体
│   │   ├── Data.java                       # 请假记录实体
│   │   └── Result.java                     # 统一响应体
│   ├── interceptor/
│   │   ├── AuthInterceptor.java            # JWT 认证拦截器
│   │   └── LimitInterceptor.java           # IP 限流拦截器
│   ├── aspect/
│   │   └── WebLogAspect.java               # AOP 日志切面
│   ├── annotation/
│   │   ├── GlobalExceptionHandler.java     # 全局异常处理
│   │   └── exception/                      # 自定义异常类
│   └── util/
│       ├── JwtUtil.java                    # JWT 工具类
│       ├── QrCodeUtil.java                 # 二维码工具类
│       ├── IdGenerator.java                # NanoID 生成器
│       ├── UserContext.java                # ThreadLocal 上下文
│       └── IpUtil.java                     # 客户端真实 IP 获取
├── src/main/resources/
│   ├── application.yml                     # 主配置
│   ├── application-dev.yml                 # 开发环境配置
│   ├── mapper/
│   │   ├── UserMapper.xml                  # MyBatis SQL 映射
│   │   └── DataMapper.xml
│   └── sql/
│       └── init.sql                        # 数据库初始化脚本
├── Dockerfile                              # Docker 镜像构建
├── docker-compose.yml                      # 容器编排
└── pom.xml                                 # Maven 依赖管理
```

---

## 🎯 设计亮点

### 1. 滑动窗口 IP 限流

采用 **滑动窗口计数器算法**，为不同类型的接口设置差异化限流策略：

- **敏感接口**（注册、提交请假）：5 次 / 60 秒
- **普通接口**：60 次 / 60 秒
- **惩罚机制**：超限后 IP 自动封禁 24 小时
- **内存保护**：`ConcurrentHashMap` 最大 10,000 条目，溢出自动清理

```java
// 核心限流逻辑在 LimitInterceptor 中
// Key: "IP:type" → 区分 strict / general 两种模式
// Value: long[2] → [请求计数, 窗口起始时间]
```

### 2. AOP 请求日志

通过 `@Aspect` 切面拦截所有 Controller 方法，自动记录：

- 请求 URL、HTTP 方法、客户端 IP、请求参数
- 响应结果、执行耗时
- 日志自动按天滚动，30 天保留，gzip 压缩

### 3. 全局异常处理矩阵

使用 `@RestControllerAdvice` 统一处理 **11 种异常类型**，每种映射到标准 HTTP 状态码：

| 异常 | 状态码 | 场景 |
|------|:------:|------|
| `AuthException` | 401 | Token 无效或缺失 |
| `NotFoundException` | 400 | 资源不存在 |
| `TooManyRequestException` | 429 | 请求过于频繁 |
| `MethodArgumentNotValidException` | 400 | 参数校验失败 |
| `HttpRequestMethodNotSupportedException` | 405 | HTTP 方法不支持 |
| `DataIntegrityViolationException` | 409 | 数据冲突（重复注册等） |
| `NoResourceFoundException` | 404 | 路径不存在 |
| `Exception` | 500 | 兜底异常 |

### 4. 二维码验证流程

```
学生提交请假 → 后端生成 NanoID → 存入 data 表
       ↓
   ZXing 生成二维码 → Base64 PNG → 返回前端显示
       ↓
管理员扫码 → 跳转 /api/info/verify/{id} → 展示请假详情
```

> `/api/info/verify/{id}` 是无需认证的公开接口，方便任何扫码者核验。

---

## 📦 环境变量

| 变量名 | 说明 | 默认值（dev） |
|--------|------|---------------|
| `DB_HOST` | MySQL 主机地址 | `localhost` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | — |
| `QFNU_LEAVER_SECRET` | JWT HMAC 签名密钥 | — |
| `QR_CODE_WEBSITE` | 二维码指向的前端 URL | `http://localhost:5173/verify` |

---

## 📜 License

本项目采用 [MIT License](LICENSE) 开源。

---

## 👤 作者

**PlagueWZK** — [GitHub](https://github.com/plaguewzk)

---

> *Built with ❤️ using Spring Boot 3, MyBatis, and Docker.*
