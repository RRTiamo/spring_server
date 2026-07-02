# My House · 生活档案馆服务端（Server）

My House 三端项目的 Spring Boot API 服务，负责内容数据、后台鉴权、系统配置、文件存储和数据库初始化。

![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.4.1-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![MyBatis Plus](https://img.shields.io/badge/MyBatis--Plus-3.5.9-1A73E8)

## 项目预览

<!--
可将启动成功或 API 调试截图保存为 docs/images/api-preview.png 后，用下面这行替换截图占位：
<img src="./docs/images/api-preview.png" alt="Server 启动与 API 调试预览" width="100%" />
-->

<div align="center">
  <br />
  <strong>📷 截图占位 · 服务启动 / API 调试</strong>
  <br />
  <sub>建议隐藏主机、账号、Token 和密钥后再截图</sub>
  <br /><br /><br />
</div>

## 三端组成

| 项目 | 职责 | 仓库 |
| --- | --- | --- |
| Blog | 面向访客的博客与生活档案前台 | [spring_blogs](https://github.com/RRTiamo/spring_blogs) |
| Admin | 内容与站点配置管理后台 | [spring_admin](https://github.com/RRTiamo/spring_admin) |
| Server | API、鉴权、数据库与文件存储 | **当前仓库** |

```mermaid
flowchart LR
    visitor["Blog 访客"] --> api["Server · Spring Boot"]
    manager["Admin 管理员"] --> api
    api --> mysql[("MySQL")]
    api --> local["本地 uploads"]
    api --> object["MinIO / 七牛云"]
    api -.可选.-> ai["AI 摘要服务"]
```

## 主要功能

- 文章、分类、照片、随笔、成就和友情链接 API
- 恋爱记录、愿望清单、时间胶囊和岁月信箱 API
- 鱼塘反馈、点赞、回复、标签与后台审核
- 站点公开配置与后台系统配置
- Sa-Token 登录态和写接口保护
- 本地文件、MinIO 与七牛云存储
- 可选的 AI 文章摘要生成
- 首次启动自动建表、补齐缺失表并导入默认数据

## 技术栈

- Java 17
- Spring Boot 3.4.1
- MyBatis-Plus 3.5.9
- MySQL
- Sa-Token 1.39
- MinIO Java SDK、七牛云 Java SDK
- Maven

## 本地运行

### 环境要求

- JDK 17
- Maven 3.9+
- MySQL 8

### 1. 获取项目

```bash
git clone https://github.com/RRTiamo/spring_server.git
cd spring_server
```

### 2. 创建数据库

```sql
CREATE DATABASE my_house
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

只需要提前创建数据库。应用首次连接后会自动创建业务表，并从 `src/main/resources/seeds.json` 导入默认数据。

### 3. 配置数据库

推荐通过环境变量覆盖配置，不要把真实凭据提交到仓库。

PowerShell：

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/my_house?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&allowMultiQueries=true"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="请替换为本地数据库密码"
$env:APP_ADMIN_USERNAME="admin"
$env:APP_ADMIN_PASSWORD="请设置一个强密码"
mvn spring-boot:run
```

Bash：

```bash
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/my_house?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=GMT%2B8&allowPublicKeyRetrieval=true&allowMultiQueries=true'
export SPRING_DATASOURCE_USERNAME='root'
export SPRING_DATASOURCE_PASSWORD='请替换为本地数据库密码'
export APP_ADMIN_USERNAME='admin'
export APP_ADMIN_PASSWORD='请设置一个强密码'
mvn spring-boot:run
```

服务默认监听 `http://localhost:8080`，API 前缀为 `/api`。启动后可使用公开配置接口检查连通性：

```bash
curl http://localhost:8080/api/config/public
```

> [!IMPORTANT]
> 服务端没有默认管理员密码。未设置 `APP_ADMIN_PASSWORD` 时登录会被拒绝。

## 配置说明

### 基础环境变量

| 变量 | 必需 | 说明 |
| --- | --- | --- |
| `SPRING_PROFILES_ACTIVE` | 生产必需 | 生产环境设为 `pro` |
| `SPRING_DATASOURCE_URL` | 是 | MySQL JDBC 地址 |
| `SPRING_DATASOURCE_USERNAME` | 是 | MySQL 用户名 |
| `SPRING_DATASOURCE_PASSWORD` | 是 | MySQL 密码 |
| `APP_ADMIN_USERNAME` | 否 | 管理员用户名，默认 `admin` |
| `APP_ADMIN_PASSWORD` | 是 | 管理员密码，无默认值 |
| `SERVER_ADDRESS` | 否 | 监听地址；生产默认 `127.0.0.1` |
| `APP_CORS_ALLOWED_ORIGINS` | 生产必需 | 允许的 Blog/Admin 来源，多个值用逗号分隔 |
| `SPRING_DATASOURCE_MINIMUM_IDLE` | 否 | 生产连接池最小空闲连接数 |
| `SPRING_DATASOURCE_MAXIMUM_POOL_SIZE` | 否 | 生产连接池最大连接数 |

### 可选服务

| 变量 | 用途 |
| --- | --- |
| `DEEPSEEK_API_KEY` | AI 文章摘要服务密钥 |
| `DEEPSEEK_BASE_URL` | OpenAI 兼容接口地址 |
| `DEEPSEEK_MODEL_NAME` | 摘要生成模型名称 |
| `MINIO_ACCESS_KEY` | MinIO Access Key |
| `MINIO_SECRET_KEY` | MinIO Secret Key |

存储类型及七牛云等运行时配置也可以在 Admin 的“系统配置”中维护。开发环境默认使用本地 `uploads/`。

## 构建与生产启动

```bash
mvn clean package
```

生产环境至少设置数据库、CORS 和 Profile：

```bash
export SPRING_PROFILES_ACTIVE=pro
export SPRING_DATASOURCE_URL='jdbc:mysql://127.0.0.1:3306/my_house'
export SPRING_DATASOURCE_USERNAME='my_house'
export SPRING_DATASOURCE_PASSWORD='请替换为强密码'
export APP_ADMIN_USERNAME='admin'
export APP_ADMIN_PASSWORD='请替换为管理员强密码'
export APP_CORS_ALLOWED_ORIGINS='https://example.com,https://admin.example.com'
java -jar target/server-0.0.1-SNAPSHOT.jar
```

生产 Profile 默认只监听 `127.0.0.1`，建议通过 OpenResty、Nginx 或其他反向代理暴露 `/api` 并启用 HTTPS。

## 目录结构

```text
src/main/
├─ java/com/myhouse/server/
│  ├─ config/       # Spring、鉴权、异常与数据库初始化
│  ├─ controller/   # HTTP API
│  ├─ entity/       # 数据实体
│  ├─ mapper/       # MyBatis Mapper 接口
│  ├─ service/      # 业务服务
│  └─ util/         # 工具类
└─ resources/
   ├─ mapper/       # SQL 与建表映射
   ├─ application.yml
   ├─ application-dev.yml
   ├─ application-pro.yml
   └─ seeds.json    # 首次启动默认数据
```

## 安全与开源检查

公开仓库或部署到公网前必须完成：

- 使用独立的管理员强密码，并仅通过环境变量或密钥管理服务注入。
- 轮换所有曾经写入 Git 历史的数据库、AI、MinIO、七牛云密钥。
- 将 `APP_CORS_ALLOWED_ORIGINS` 限制为真实前端域名。
- 检查 `seeds.json` 和 `uploads/`，删除个人数据及无授权素材。
- 不要在日志、Issue、截图或错误响应中暴露密码、Token、文件路径和内部地址。
- 仅通过 HTTPS 反向代理公开服务，不要直接暴露 MySQL、MinIO 管理端或后端调试端口。

## 参与贡献

欢迎通过 Issue 报告问题，或通过 Pull Request 提交改进。提交前请运行：

```bash
mvn test
mvn clean package
```

## 许可证

当前仓库尚未附带开源许可证。在仓库根目录补充明确的 `LICENSE` 前，代码默认保留全部权利。
