# 系统架构说明

## 1. 总体架构

```mermaid
flowchart LR
    U[浏览器] -->|HTTP :5173 / :4173| F[Vue 3 前端<br/>Vite + Element Plus + Pinia + ECharts]
    F -->|Axios /api 代理| B[Spring Boot 后端 :8080<br/>REST + Spring Security + JWT]
    B -->|Spring Data JPA| M[(MySQL 8<br/>aidrama)]
    B -->|本地磁盘| FS[/backend/uploads 静态图片/]
    F -->|Vite 代理 /uploads| FS
```

前后端完全分离：前端独立构建与部署（开发 :5173 / 预览 :4173 / Nginx 容器 :80），后端只提供 JSON 接口；
开发与预览时由 Vite 代理 `/api` 与 `/uploads`，避免 CORS；生产或直连时后端已配置 CORS 白名单。

## 2. 后端分层

```mermaid
flowchart TB
    C[controller<br/>Auth / Drama / Episode / My / Admin / Stats / File] --> S[service<br/>AuthService / DramaService / EpisodeService / StatsService / FileStorageService]
    S --> R[repository<br/>UserRepository / DramaRepository / EpisodeRepository / AuditLogRepository / FavoriteRepository]
    R --> E[entity<br/>User / Drama / Episode / AuditLog / Favorite]
    C --> D[dto<br/>请求与响应记录类 + Bean Validation]
    C --> SEC[security<br/>JwtAuthenticationFilter / JwtService / CurrentUser]
    C --> EX[exception<br/>GlobalExceptionHandler]
```

| 层 | 职责 | 约束 |
| --- | --- | --- |
| controller | 路由、参数绑定、校验、返回 `ApiResponse` | 不写 SQL、不写业务规则 |
| service | 业务规则、事务边界、权限（作者/管理员）、状态流转 | 不接触 HTTP 对象 |
| repository | 数据访问（派生查询、`@Query`、`Specification`） | 不包含业务判断 |
| entity | 表映射与字段约束 | 不依赖 DTO |
| dto | 入参校验（`@NotBlank` 等）与出参结构 | 与 entity 分离，避免泄露密码等字段 |
| security | JWT 解析、当前用户、接口级与路由级鉴权 | Token 无状态，服务端不存 Session |

## 3. 认证与权限流程

```mermaid
sequenceDiagram
    participant U as 浏览器(Vue)
    participant B as Spring Boot
    participant DB as MySQL
    U->>B: POST /api/auth/login {username,password}
    B->>DB: 按用户名查询
    B->>B: BCrypt 校验密码，生成 JWT(HS256, sub/username/role/exp)
    B-->>U: {token, user}
    U->>U: 存入 Pinia + localStorage
    U->>B: 后续请求 Authorization: Bearer token
    B->>B: JwtAuthenticationFilter 验签/过期 → SecurityContext
    alt /api/admin/** 且非 ADMIN
        B-->>U: 403 {code:403,message:"没有权限执行该操作"}
    else 合法
        B->>DB: 业务查询/写入
        B-->>U: {code:0,data:...}
    end
```

权限规则：

- 公开：`/api/auth/register|login`、`GET /api/dramas/**`、`GET /api/stats/**`；
- 登录用户：投稿、修改/删除自己的作品、剧集管理、播放、收藏、上传、我的列表；
- 管理员：`/api/admin/**`，可审核、下架与查看全部作品；
- 属主校验在 Service 层再次确认（`checkOwnerOrAdmin`），防止接口被绕过。

## 4. 核心业务状态机

```mermaid
stateDiagram-v2
    [*] --> PENDING: 作者投稿 SUBMIT
    PENDING --> APPROVED: 管理员通过 APPROVE
    PENDING --> REJECTED: 管理员驳回 REJECT(原因)
    APPROVED --> OFFLINE: 作者/管理员下架 OFFLINE
    REJECTED --> PENDING: 作者重新提交 RESUBMIT
    OFFLINE --> PENDING: 作者重新提交 RESUBMIT
    APPROVED --> PENDING: 作者编辑作品
    REJECTED --> PENDING: 作者编辑作品
    OFFLINE --> PENDING: 作者编辑作品
```

每次流转都会写入 `audit_log`（操作人、动作、备注、时间），前端在作品详情 / 审核员视角可查看时间线。

## 5. 数据模型（ER）

```mermaid
erDiagram
    users ||--o{ drama : "author_id"
    users ||--o{ audit_log : "operator_id"
    users ||--o{ favorite : "user_id"
    drama ||--o{ episode : "drama_id"
    drama ||--o{ audit_log : "drama_id"
    drama ||--o{ favorite : "drama_id"
    users {
        bigint id PK
        varchar username UK
        varchar password
        varchar nickname
        varchar email
        varchar role
        tinyint enabled
        datetime created_at
    }
    drama {
        bigint id PK
        varchar title
        varchar cover_url
        varchar category
        varchar description
        int total_episodes
        varchar status
        bigint play_count
        decimal rating
        date release_date
        bigint author_id FK
        varchar reject_reason
        datetime created_at
        datetime updated_at
    }
    episode {
        bigint id PK
        bigint drama_id FK
        int episode_no
        varchar title
        int duration
        varchar video_url
        bigint play_count
    }
    audit_log {
        bigint id PK
        bigint drama_id FK
        varchar action
        bigint operator_id FK
        varchar remark
        datetime created_at
    }
    favorite {
        bigint id PK
        bigint user_id FK
        bigint drama_id FK
        datetime created_at
    }
```

## 6. 一次「投稿→审核→上架」的请求链路

1. 作者在 `/my/dramas/new` 提交表单 → `POST /api/dramas`（Bearer Token）；
2. `JwtAuthenticationFilter` 解析出 `AuthUser`；`DramaService.create()` 校验分类、写入 `drama(status=PENDING)` 与 `audit_log(SUBMIT)`；
3. 管理员在 `/admin/audit` 看到待审核列表 → `POST /api/admin/dramas/{id}/approve`；
4. `DramaService.audit()` 校验当前状态必须为 `PENDING`（否则 409），改为 `APPROVED` 并写 `APPROVE` 日志；
5. 公开接口 `GET /api/dramas` 只查 `APPROVED`，此时作品出现在首页与漫剧库；
6. 读者播放 / 收藏分别调用 `POST /api/dramas/{id}/play`、`POST /api/dramas/{id}/favorite`，计数与收藏落库。

## 7. 部署拓扑（Docker Compose）

```mermaid
flowchart LR
    B[浏览器] -->|:8088| N[Nginx 容器<br/>托管 Vue 构建产物<br/>/api、/uploads 反代]
    N -->|:8080| A[backend 容器<br/>Java 21 + Spring Boot jar]
    A -->|:3306| D[(mysql:8 容器<br/>初始化 sql/)]
    A --> V[(uploads 数据卷)]
```
