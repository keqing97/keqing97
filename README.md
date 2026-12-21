# 漫剧星球 · AI 漫剧在线平台

**面向 AI 漫剧创作与阅读的前后端分离在线平台**（类红果短剧）：作者投稿作品，管理员审核后上架，读者可按分类与热度浏览、播放和收藏。

> 技术栈：Spring Boot 4.1.3 · Java 21 · MySQL 8 · Vue 3.5 · Element Plus · ECharts
> 文档导航：[架构说明](docs/ARCHITECTURE.md) · [接口文档](docs/API.md) · [工程规范](docs/RULES.md) · [AI 协作记录](docs/prompt-log.md)

**远程仓库**：<https://github.com/keqing97/keqing97>

![首页](docs/screenshots/01-home.png)

## 目录

- [一、技术栈](#一技术栈)
- [二、功能与实现亮点](#二功能与实现亮点)
- [三、项目结构](#三项目结构)
- [四、数据库设计](#四数据库设计)
- [五、快速开始](#五快速开始)
- [六、接口概览](#六接口概览)
- [七、自动化测试](#七自动化测试)
- [八、Docker 部署](#八docker-部署)
- [九、Git 与远程仓库](#九git-与远程仓库)
- [十、AI 工具使用说明](#十ai-工具使用说明)
- [十一、页面截图](#十一页面截图)
- [十二、已知限制与后续优化](#十二已知限制与后续优化)

## 一、技术栈

| 分类 | 技术 / 组件 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot（Web / Data JPA / Security / Validation） | 4.1.3 |
| 运行时 | Java（JDK） | 21 |
| 构建工具 | Apache Maven | 3.9.9 |
| 数据库 | MySQL（utf8mb4） | 8.0.29 |
| 持久层 | Spring Data JPA + Hibernate ORM | 4.1.3 / 7.4 |
| 认证鉴权 | Spring Security + JWT（HS256，轻量实现） | 7.1 |
| 前端框架 | Vue 3 + Vue Router + Pinia + Axios | 3.5 / 4.6 / 2.3 / 1.22 |
| 前端构建 | Vite | 6.4 |
| UI 组件库 | Element Plus（白色 + 蓝色主题） | 2.14 |
| 数据可视化 | ECharts | 5.6 |
| 自动化测试 | JUnit 5 + AssertJ + H2（MySQL 模式）+ JDK HttpClient | — |

> **版本说明**：Maven 中央仓库中 Spring Boot 4.1.x 当前最新为 4.1.3（4.1.11 尚未发布），本项目基于 4.1.3 开发并验证；如需切换版本，仅需修改 `backend/pom.xml` 中 `spring-boot-starter-parent` 的 `<version>`。

## 二、功能与实现亮点

### 基础能力

- **工程规范**：根目录 `backend/`、`frontend/`、`sql/` 清晰分离；后端按 `controller / service / repository / entity / dto / config / security / exception` 分层；`pom.xml` 与 Maven 构建规范；根目录维护 `README.md` 与 `.gitignore`；本地 Git 按功能分阶段提交。
- **核心业务闭环**：注册/登录 → 投稿（待审核）→ 管理员审核（通过 / 驳回）→ 上架展示、播放、收藏 → 下架 → 重新提交，状态流转全程记录到 `audit_log`，并联动 `users`、`drama`、`episode`、`audit_log`、`favorite` 五张表。
- **页面交互**：Vue 3 + Element Plus 白色与蓝色为主的清爽界面，包含表单校验、错误提示、二次确认、空状态、分页器、路由守卫与登录态持久化。
- **广告招商**：首页「广告招商」按钮可打开商务合作弹窗，展示虚拟商务邮箱与招商电话，支持 mailto / tel 协议。
- **接口设计**：RESTful JSON 接口，统一响应结构 `{code, message, data}`，配套全局异常处理与参数校验。

### 进阶特性

在课程基础要求之外，项目还实现了以下进阶内容：

| 序号 | 方向 | 实现说明 |
| --- | --- | --- |
| 1 | RBAC 多角色权限与安全鉴权 | `USER` / `ADMIN` 两种角色；JWT 过滤器完成无状态鉴权；`/api/admin/**` 仅管理员可访问；Service 层做属主校验防越权；前端路由守卫与登录拦截；`audit_log` 记录操作人 |
| 2 | 高级多条件搜索与后端分页 | 关键字模糊查询 + 分类筛选 + 状态筛选（我的作品 / 审核台）+ 3 种排序；JPQL / Specification 动态条件；`PageRequest` 真分页；前端分页器联动 |
| 3 | 文件上传与预览 | 封面上传支持格式白名单（png / jpg / jpeg / gif / webp）、5MB 限制、UUID 落盘、`/uploads/**` 静态访问、上传后前端即时预览 |
| 4 | 数据可视化看板 | ECharts 环形图（分类占比）、柱状图（播放量 TOP10）、折线图（近 7 日上架趋势）与 6 个指标卡 |
| 5 | 特色业务创新 | 「投稿 — 审核 — 上架 / 驳回 — 下架 — 重新提交」状态机 + 审核日志时间线 + 漫剧 / 剧集播放计数 + 收藏 |
| 6 | 容器化部署 | `backend/Dockerfile`、`frontend/Dockerfile` + `nginx.conf`、根目录 `docker-compose.yml`（MySQL 8 + 后端 + 前端） |
| 7 | AI 工程过程档案与自动化测试 | `docs/RULES.md`、`docs/prompt-log.md`、`docs/API.md`、`docs/ARCHITECTURE.md`；后端 8 个端到端接口测试（`mvn test`） |

> 容器化部分未在开发机器上实际执行验证（本机未安装 Docker），仅提供标准配置；建议在 Docker Desktop 环境中执行一次 `docker compose up -d --build` 进行验证。

## 三、项目结构

```
aidrama/
├── backend/                          # Spring Boot 后端（REST API）
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/java/com/aidrama
│       ├── AidramaApplication.java
│       ├── common/      ApiResponse、PageView、Constants
│       ├── config/      SecurityConfig（JWT 过滤、CORS）、WebConfig（上传静态资源）
│       ├── controller/  Auth / Drama / Episode / My / Admin / Stats / File 控制器
│       ├── dto/         请求与响应记录类（带校验注解）
│       ├── entity/      User、Drama、Episode、AuditLog、Favorite 及枚举
│       ├── exception/   ApiException、GlobalExceptionHandler
│       ├── repository/  Spring Data JPA 仓库（含 Specification、聚合查询）
│       ├── security/    AuthUser、JwtService、JwtAuthenticationFilter、CurrentUser
│       └── service/     Auth / Drama / Episode / Stats / FileStorage
│   └── src/test/java/com/aidrama/AidramaApiTest.java   # 8 个端到端接口测试
├── frontend/                         # Vue 3 + Vite 前端
│   ├── package.json、vite.config.js、index.html、Dockerfile、nginx.conf
│   ├── public/covers/                # 16 张按剧名生成的短剧封面（JPG）
│   └── src
│       ├── api/        Axios 实例（JWT 注入、统一响应处理）+ 接口封装
│       ├── components/ NavBar、DramaCard
│       ├── router/     路由与登录 / 管理员守卫
│       ├── stores/     Pinia 登录态
│       ├── styles/     全局白蓝主题样式
│       ├── utils/      状态、日期、播放量格式化
│       └── views/      首页、漫剧库、详情、登录注册、我的作品、收藏、
│                       投稿/编辑、剧集管理、审核台、用户管理、数据看板、404
├── sql/
│   ├── schema.sql                    # 建库建表（users / drama / episode / audit_log / favorite）
│   └── data.sql                      # 初始化数据（3 用户、16 部剧、136 集、31 条审核日志、6 条收藏）
├── docs/
│   ├── ARCHITECTURE.md               # 架构图与分层说明（Mermaid）
│   ├── API.md                        # 接口清单
│   ├── RULES.md                      # 工程约定与 AI 协作规则
│   ├── prompt-log.md                 # Vibe Coding 过程记录
│   ├── screenshots/                  # 运行截图
│   └── report-assets/                # 实验报告插图素材
├── docker-compose.yml
├── README.md
└── .gitignore
```

## 四、数据库设计

数据库 `aidrama` 采用 utf8mb4 / InnoDB，共 5 张核心业务表（建表脚本见 `sql/schema.sql`，初始化数据见 `sql/data.sql`）：

| 数据表 | 说明 | 关键字段 |
| --- | --- | --- |
| `users` | 用户 | id、username（唯一）、password（BCrypt）、nickname、email、role（USER/ADMIN）、enabled、created_at |
| `drama` | 漫剧作品 | id、title、cover_url、category、description、total_episodes、status、play_count、rating、release_date、author_id→users、reject_reason、created_at、updated_at |
| `episode` | 剧集 | id、drama_id→drama（级联删除）、episode_no、title、duration、video_url、play_count；`(drama_id, episode_no)` 唯一 |
| `audit_log` | 审核日志 | id、drama_id→drama、action（SUBMIT/APPROVE/REJECT/OFFLINE/RESUBMIT）、operator_id→users、remark、created_at |
| `favorite` | 收藏 | id、user_id→users、drama_id→drama、created_at；`(user_id, drama_id)` 唯一 |

状态机（`drama.status`）：

```mermaid
stateDiagram-v2
    [*] --> PENDING: 投稿
    PENDING --> APPROVED: 审核通过
    PENDING --> REJECTED: 审核驳回
    APPROVED --> OFFLINE: 作者下架
    APPROVED --> PENDING: 编辑
    REJECTED --> PENDING: 重新提交 / 编辑
    OFFLINE --> PENDING: 重新提交 / 编辑
```

- 审核操作仅接受 `PENDING` 状态，其他状态返回 409；
- 公开列表与详情仅展示 `APPROVED` 作品；未上架作品仅作者本人与管理员可见，其他访问统一返回 404；
- 作者编辑已上架 / 已驳回 / 已下架的作品后，作品自动回到 `PENDING` 并写入一条 `RESUBMIT` 审核日志；`REJECTED` / `OFFLINE` 也可直接重新提交；
- 删除漫剧会级联删除其剧集、收藏与审核日志。

## 五、快速开始

### 1. 环境要求

- JDK 21（`java -version` 为 21+）
- Maven 3.9+
- MySQL 8（utf8mb4，默认 `127.0.0.1:3306`）
- Node.js 20+（推荐 20 / 22 / 24 LTS）

### 2. 初始化数据库

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/data.sql
```

后端默认使用 `aidrama / aidrama123` 连接数据库，首次运行前创建一次该账号：

```sql
CREATE USER IF NOT EXISTS 'aidrama'@'%' IDENTIFIED WITH mysql_native_password BY 'aidrama123';
GRANT ALL PRIVILEGES ON aidrama.* TO 'aidrama'@'%';
FLUSH PRIVILEGES;
```

如需改用其他账号，请修改 `backend/src/main/resources/application.yml` 中 `spring.datasource.username / password`。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
# 或先打包再运行
mvn clean package -DskipTests
java -jar target/aidrama-backend.jar
```

后端地址：<http://localhost:8080>；上传文件保存在 `backend/uploads/`，通过 `/uploads/**` 访问。

### 4. 启动前端

```bash
cd frontend
pnpm install                  # 或 npm install
pnpm dev                      # 开发模式：http://localhost:5173
pnpm build && pnpm preview    # 生产构建预览：http://localhost:4173
```

开发与预览模式下，Vite 会把 `/api` 和 `/uploads` 代理到 `http://localhost:8080`。

### 5. 默认测试账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `Admin@123` |
| 普通用户 | `2024001` | `Test@1234` |
| 普通用户 | `2024002` | `Test@1234` |

初始化脚本包含 16 部漫剧（12 部已上架、2 部待审核、1 部已驳回、1 部已下架）、136 集剧集、31 条审核日志与 6 条收藏。

> 建议启动顺序：MySQL → 后端 → 前端。

## 六、接口概览

完整清单见 [docs/API.md](docs/API.md)。接口统一返回 `{code, message, data}`，鉴权请求携带 `Authorization: Bearer <token>`。

| 模块 | 主要接口 |
| --- | --- |
| 认证 | `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me` |
| 漫剧 | `GET /api/dramas`（keyword / category / sort / page / size）、`GET /api/dramas/{id}`、`POST /api/dramas`、`PUT /api/dramas/{id}`、`DELETE /api/dramas/{id}` |
| 播放与收藏 | `POST /api/dramas/{id}/play`、`POST /api/dramas/{id}/favorite`、`DELETE /api/dramas/{id}/favorite`、`POST /api/episodes/{id}/play` |
| 审核与状态流转 | `POST /api/admin/dramas/{id}/approve`、`POST /api/admin/dramas/{id}/reject`、`POST /api/dramas/{id}/offline`、`POST /api/dramas/{id}/resubmit`、`GET /api/dramas/{id}/audit-logs` |
| 剧集 | `GET /api/dramas/{dramaId}/episodes`、`POST /api/dramas/{dramaId}/episodes`、`PUT /api/episodes/{id}`、`DELETE /api/episodes/{id}` |
| 我的 | `GET /api/my/dramas`、`GET /api/my/favorites` |
| 管理 | `GET /api/admin/dramas`、`GET /api/admin/users` |
| 统计 | `GET /api/stats/overview`、`GET /api/stats/category`、`GET /api/stats/top`、`GET /api/stats/trend` |
| 文件 | `POST /api/files/upload`（multipart，字段名 `file`） |

## 七、自动化测试

```bash
cd backend
mvn test
```

`AidramaApiTest` 使用随机端口启动真实 Tomcat，数据库采用 H2 的 MySQL 兼容模式，覆盖 8 个场景：

- 注册登录与错误密码；
- 未登录写入被拦截；
- 投稿 → 审核 → 公开可见；
- 剧集重复集数返回 409，总集数同步；
- 关键字 + 分类 + 分页组合查询；
- 收藏与取消收藏；
- 非作者编辑被 403；
- 驳回后重新提交。

## 八、Docker 部署

根目录提供 `docker-compose.yml`，包含 MySQL 8（自动导入 `sql/`）、后端与前端（Nginx 反向代理）三个服务：

```bash
docker compose up -d --build
# 前端 http://localhost:8088   后端 http://localhost:8080
```

> 说明：容器化配置按标准写法提供，尚未在本机实际执行验证；答辩前建议在 Docker Desktop 上执行一次验证。

## 九、Git 与远程仓库

项目使用 Git 管理开发过程，提交信息统一采用 Conventional Commits 风格（`chore`、`feat`、`test`、`docs` 等），按「工程初始化 → 认证与鉴权 → 漫剧/剧集与审核 → 前端骨架 → 投稿/审核台/看板 → 自动化测试与文档 → 报告与截图」分阶段提交。完整记录见 [GitHub Commits](https://github.com/keqing97/keqing97/commits/main)，最近的提交日志截图见 [docs/screenshots/11-github-commits.png](docs/screenshots/11-github-commits.png)。

远程仓库：<https://github.com/keqing97/keqing97>（`main` 分支）。后续更新：

```bash
git remote -v
git push -u origin main
```

期末纸质实验报告（封面 + 正文 5 页，含架构图、数据表概览、页面截图与提交日志截图）：

- [Word 版](docs/期末实验报告-漫剧星球-孔璟琦-20242122292.docx)
- [PDF 版](docs/期末实验报告-漫剧星球-孔璟琦-20242122292.pdf)

当前结果版实验报告（白蓝主题、二次元头像、16 张 AI 封面与首页广告招商弹窗，2026-12-21）：

- [Word 版](docs/实验报告-漫剧星球-孔璟琦-20242122292.docx)
- [PDF 版](docs/实验报告-漫剧星球-孔璟琦-20242122292.pdf)

> 仓库当前为公开状态；如需改为私有，请提前为任课教师开放只读权限，并在报告中写明仓库地址。

## 十、AI 工具使用说明

本项目采用 Vibe Coding 方式开发：由本人确定选题、需求、数据模型与业务规则，AI 编程助手（DeepSeek）参与需求拆解、代码初稿生成与问题排查建议，所有功能均经过本地运行、接口测试与页面验收后提交。过程沉淀在：

- [docs/RULES.md](docs/RULES.md)：分层、命名、接口与提交规范；
- [docs/prompt-log.md](docs/prompt-log.md)：关键提示词与 AI 产出验收记录；
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)：架构与请求链路；
- [docs/API.md](docs/API.md)：接口文档。

此外，16 张短剧封面底图由 Pollinations AI 图像生成服务按剧名批量生成，再通过 HTML/CSS 叠加剧名、分类、作者与宣传语，版式参考番茄小说等网文平台的大标题人物封面风格；封面底图保留生成服务标识。

开发中遇到并解决的典型问题：

1. **Spring Boot 4 的测试注解迁移**：Boot 4 中 `@AutoConfigureMockMvc` 所在包已变化，改为「随机端口 + JDK HttpClient 真实请求」的测试方式，更贴近真实联调；
2. **Tomcat 临时目录权限**：Windows 下 `java.io.tmpdir` 指向受限目录导致测试启动失败，改用可控临时目录后解决；
3. **访问被拒场景设计**：未上架作品对匿名用户必须返回 404（不暴露存在性），但作者和管理员可查看，统一封装在 `getVisible()` 中；
4. **JWT 无状态鉴权**：`JwtAuthenticationFilter` 解析 Bearer Token 注入 `SecurityContext`，401/403 统一 JSON 响应；
5. **审核状态机的并发与一致性**：审核只允许 `PENDING`，其余状态返回 409；编辑已上架作品自动回到 `PENDING` 并写审核日志。

## 十一、页面截图

| 页面 | 截图 |
| --- | --- |
| 首页 | ![首页](docs/screenshots/01-home.png) |
| 漫剧库（搜索 / 筛选 / 分页） | ![漫剧库](docs/screenshots/02-drama-list.png) |
| 漫剧详情（剧集 / 播放 / 收藏） | ![详情](docs/screenshots/03-drama-detail.png) |
| 数据看板（ECharts） | ![看板](docs/screenshots/04-dashboard.png) |
| 登录页 | ![登录](docs/screenshots/05-login.png) |
| 注册页 | ![注册](docs/screenshots/12-register.png) |
| 我的作品 | ![我的作品](docs/screenshots/06-my-dramas.png) |
| 投稿表单（封面上传） | ![投稿](docs/screenshots/07-drama-form.png) |
| 剧集管理 | ![剧集](docs/screenshots/08-episodes.png) |
| 审核台（管理员） | ![审核台](docs/screenshots/09-admin-audit.png) |
| GitHub 远程仓库（提交日志） | ![提交日志](docs/screenshots/11-github-commits.png) |

## 十二、已知限制与后续优化

- JWT 为轻量自实现（HS256），生产环境建议接入 Spring Security OAuth2 Resource Server 或 Nimbus JOSE；
- 封面图片暂存本地磁盘，生产环境可替换为对象存储（OSS / MinIO）；
- 「播放」为计数模拟，尚未接入真实视频流媒体；
- 暂未实现找回密码、邮箱验证与评论功能；
- 前端首屏打包体积较大（Element Plus 全量引入 + ECharts），后续可按需引入并做路由级分包。
