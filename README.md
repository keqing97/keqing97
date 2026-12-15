# 漫剧星球 · AI 漫剧在线平台

> JavaEE 企业级开发课程期末项目 —— Spring Boot 4 + Java 21 + MySQL 8 + Vue 3 前后端分离架构

**远程仓库**：<https://github.com/keqing97/keqing97>

一个围绕「AI 漫剧」题材的在线平台（类红果短剧）：作者投稿自己的漫剧作品，平台管理员审核通过后上架；
读者按分类与热度浏览、播放、收藏。项目覆盖用户注册登录、漫剧/剧集管理、审核状态流转、播放计数、
收藏、条件检索与分页、图片上传、ECharts 数据看板等完整业务闭环。

![首页](docs/screenshots/01-home.png)

## 一、技术栈

| 层 | 技术 | 版本 |
| --- | --- | --- |
| 后端框架 | Spring Boot（spring-boot-starter-web / data-jpa / security / validation） | **4.1.3** |
| 运行时 | Java（JDK） | 21 |
| 构建工具 | Apache Maven | 3.9.9 |
| 数据库 | MySQL（utf8mb4） | 8.0.29 |
| 持久层 | Spring Data JPA + Hibernate ORM | 7.x |
| 鉴权 | Spring Security + JWT（HS256，轻量实现） | 7.x |
| 前端框架 | Vue 3 + Vue Router + Pinia | 3.5 / 4.6 / 2.3 |
| 前端构建 | Vite | 6.4 |
| UI 组件库 | Element Plus（暗色主题） | 2.14 |
| 图表 | ECharts | 5.6 |
| 测试 | JUnit 5 + AssertJ + H2（MySQL 模式）+ JDK HttpClient | — |

> **版本说明**：考核文档与实操手册中写的是 Spring Boot 4.1.11，但 Maven 中央仓库中 4.1 系列目前最高只到
> 4.1.3（不存在 4.1.11 这个版本号）。本项目采用最新的 4.1.3（同属 4.1.x，所有要求与示例均可直接迁移）；
> 如老师要求版本号完全一致，只需修改 `backend/pom.xml` 中 `spring-boot-starter-parent` 的 `<version>` 即可。

## 二、功能与评分点对照

### 基础要求

- **工程规范**：根目录 `backend/`、`frontend/`、`sql/` 清晰分离；后端按 `controller / service / repository / entity / dto / config / security / exception` 分层；
  `pom.xml` 规范，Maven 构建；`README.md` 完整；`.gitignore` 过滤构建产物；本地 Git 按功能分阶段提交。
- **核心业务闭环**：注册/登录 → 投稿（待审核）→ 管理员审核（通过 / 驳回）→ 上架展示、播放、收藏 → 下架 → 重新提交，
  状态流转全程记录到 `audit_log`，多表联动（users、drama、episode、audit_log、favorite）。
- **页面交互**：Vue 3 + Element Plus 暗色界面，表单校验、错误提示、二次确认、空状态、分页器、路由守卫、登录态持久化。
- **接口**：标准 RESTful JSON，统一响应结构 `{code, message, data}`，全局异常处理。

### 进阶加分项（对照评分表）

| 序号 | 加分方向 | 本项目实现 |
| --- | --- | --- |
| 1 | RBAC 多角色权限与安全鉴权 | `USER` / `ADMIN` 两角色；JWT 过滤器无状态鉴权；`/api/admin/**` 仅管理员；Service 层做属主校验防越权；前端路由守卫与登录拦截；`audit_log` 记录操作人 |
| 2 | 高级多条件搜索与后端分页 | 关键字模糊查询 + 分类筛选 + 状态筛选（我的作品 / 审核台）+ 3 种排序，JPQL / Specification 动态条件，`PageRequest` 真分页，前端分页器联动 |
| 3 | 文件上传预览 | 封面图片上传：格式白名单（png/jpg/jpeg/gif/webp）、5MB 限制、UUID 落盘、`/uploads/**` 静态访问、上传后前端即时预览 |
| 4 | 数据可视化统计看板 | ECharts 环形图（分类占比）、柱状图（播放量 TOP10）、折线图（近 7 日上架趋势）+ 6 个指标卡 |
| 5 | 特色业务创新 | 「投稿 — 审核 — 上架 / 驳回 — 下架 — 重新提交」状态机 + 审核日志时间线 + 漫剧/剧集播放计数 + 收藏 |
| 6 | 容器化部署 | `backend/Dockerfile`、`frontend/Dockerfile` + `nginx.conf`、根目录 `docker-compose.yml`（MySQL 8 + 后端 + 前端） |
| 7 | AI 工程过程档案 / 自动化测试 | `docs/RULES.md`、`docs/prompt-log.md`、`docs/API.md`、`docs/ARCHITECTURE.md`；后端 8 个端到端接口测试（`mvn test`） |

> 进阶第 6 项：本机未安装 Docker，容器相关文件按标准写法提供，未在本机实际执行；答辩前请在安装 Docker Desktop 的机器上执行一次
> `docker compose up -d --build` 验证。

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
│   ├── public/covers/                # 12 张内置 SVG 封面
│   └── src
│       ├── api/        Axios 实例（JWT 注入、统一响应处理）+ 接口封装
│       ├── components/ NavBar、DramaCard
│       ├── router/     路由与登录 / 管理员守卫
│       ├── stores/     Pinia 登录态
│       ├── styles/     全局暗色样式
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
│   └── screenshots/                  # 运行截图
├── docker-compose.yml
├── README.md
└── .gitignore
```

## 四、数据库设计

5 张表，utf8mb4，InnoDB：

| 表 | 说明 | 关键字段 |
| --- | --- | --- |
| `users` | 用户 | id、username（唯一）、password（BCrypt）、nickname、email、role（USER/ADMIN）、enabled、created_at |
| `drama` | 漫剧作品 | id、title、cover_url、category、description、total_episodes、status、play_count、rating、release_date、author_id→users、reject_reason、created_at、updated_at |
| `episode` | 剧集 | id、drama_id→drama（级联删除）、episode_no、title、duration、video_url、play_count；`(drama_id, episode_no)` 唯一 |
| `audit_log` | 审核日志 | id、drama_id→drama、action（SUBMIT/APPROVE/REJECT/OFFLINE/RESUBMIT）、operator_id→users、remark、created_at |
| `favorite` | 收藏 | id、user_id→users、drama_id→drama、created_at；`(user_id, drama_id)` 唯一 |

状态机（`drama.status`）：

```
            通过 APPROVE
PENDING ─────────────────▶ APPROVED ──下架 OFFLINE──▶ OFFLINE
   │                         ▲   ▲                    │
   │ 驳回 REJECT             │   └──── 重新提交 ◀──────┘
   ▼                         │
REJECTED ──── 重新提交 ──────┘
```

- 作者编辑已上架 / 已驳回 / 已下架的作品后，状态自动回到 `PENDING` 并写一条 `RESUBMIT` 日志；
- 公开列表与详情只展示 `APPROVED`，作者本人与管理员可以查看未上架作品；
- 删除漫剧会级联删除其剧集、收藏与审核日志。

## 五、快速开始（本地运行）

### 1. 环境要求

- JDK 21（`java -version` 为 21+）
- Maven 3.9+
- MySQL 8（utf8mb4，默认 127.0.0.1:3306）
- Node.js 20+（推荐 20/22/24 LTS）

### 2. 初始化数据库

```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/data.sql
```

默认连接账号为 `aidrama / aidrama123`。用 root 创建一次即可：

```sql
CREATE USER IF NOT EXISTS 'aidrama'@'%' IDENTIFIED WITH mysql_native_password BY 'aidrama123';
GRANT ALL PRIVILEGES ON aidrama.* TO 'aidrama'@'%';
FLUSH PRIVILEGES;
```

如需改用其他账号，请修改 `backend/src/main/resources/application.yml` 中的 `spring.datasource.username / password`。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
# 或
mvn clean package -DskipTests
java -jar target/aidrama-backend.jar
```

后端地址：<http://localhost:8080>（上传文件保存在 `backend/uploads/`，通过 `/uploads/**` 访问）

### 4. 启动前端

```bash
cd frontend
pnpm install          # 或 npm install
pnpm dev              # 开发模式 http://localhost:5173
pnpm build && pnpm preview   # 生产构建预览 http://localhost:4173
```

开发与预览模式下，Vite 会把 `/api` 与 `/uploads` 代理到 `http://localhost:8080`。

### 5. 默认测试账号

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `Admin@123` |
| 普通用户 | `2024001` | `Test@1234` |
| 普通用户 | `2024002` | `Test@1234` |

数据脚本初始化了 16 部漫剧（12 部已上架、2 部待审核、1 部已驳回、1 部已下架）、136 集剧集、31 条审核日志。

## 六、接口概览

完整清单见 [docs/API.md](docs/API.md)。统一响应 `{code, message, data}`，鉴权头 `Authorization: Bearer <token>`。

| 模块 | 主要接口 |
| --- | --- |
| 认证 | `POST /api/auth/register`、`POST /api/auth/login`、`GET /api/auth/me` |
| 漫剧 | `GET /api/dramas`（keyword/category/sort/page/size）、`GET /api/dramas/{id}`、`POST /api/dramas`、`PUT /api/dramas/{id}`、`DELETE /api/dramas/{id}`、`POST /api/dramas/{id}/play`、`POST/DELETE /api/dramas/{id}/favorite`、`POST /api/dramas/{id}/offline`、`POST /api/dramas/{id}/resubmit`、`GET /api/dramas/{id}/audit-logs` |
| 剧集 | `GET/POST /api/dramas/{dramaId}/episodes`、`PUT/DELETE /api/episodes/{id}`、`POST /api/episodes/{id}/play` |
| 我的 | `GET /api/my/dramas`、`GET /api/my/favorites` |
| 管理 | `GET /api/admin/dramas`、`POST /api/admin/dramas/{id}/approve`、`POST /api/admin/dramas/{id}/reject`、`GET /api/admin/users` |
| 统计 | `GET /api/stats/overview`、`/category`、`/top`、`/trend` |
| 文件 | `POST /api/files/upload`（multipart，字段名 `file`） |

## 七、自动化测试

```bash
cd backend
mvn test
```

`AidramaApiTest` 使用随机端口启动真实 Tomcat，数据库使用 H2 的 MySQL 兼容模式，覆盖 8 个场景：
注册登录与错误密码、未登录写入被拦截、投稿 → 审核 → 公开可见、剧集重复集数 409 与总集数同步、
关键字 + 分类 + 分页组合查询、收藏/取消收藏、非作者编辑被 403、驳回后重新提交。

## 八、Docker 部署（可选）

根目录提供 `docker-compose.yml`，包含 MySQL 8（自动导入 `sql/`）、后端、前端（Nginx 反代）三个服务：

```bash
docker compose up -d --build
# 前端 http://localhost:8088   后端 http://localhost:8080
```

> 本机没有 Docker 环境，该部分未实际执行验证，仅提供标准配置；答辩前请在 Docker Desktop 上验证一次。

## 九、Git 与远程仓库

本地仓库已用 Git 初始化，按功能分阶段提交（详见 `git log --oneline`）：

```
chore(project): 初始化前后端分离工程、数据库脚本与基础配置
feat(auth): 用户注册登录、JWT 鉴权与 RBAC 角色
feat(drama): 漫剧/剧集 CRUD、审核状态流转与统计接口
feat(frontend): Vue 3 前端骨架、登录注册与漫剧浏览
feat(frontend): 投稿管理、剧集管理、审核台与 ECharts 看板
test/docs: 接口自动化测试、容器化配置与工程文档
docs: 补充远程仓库地址与推送说明
```

远程仓库已配置为 `origin = https://github.com/keqing97/keqing97.git`，并已推送到 main 分支：
<https://github.com/keqing97/keqing97>（提交记录截图见 `docs/screenshots/11-github-commits.png`）。
后续更新继续推送：

```bash
cd D:\deepseek\work\aidrama
git remote -v
git push -u origin main
```

期末纸质实验报告（封面 + 正文 5 页，含架构图、数据表概览、页面截图与提交日志截图）：
[期末实验报告-漫剧星球-孔璟琦-20242122292.docx](docs/期末实验报告-漫剧星球-孔璟琦-20242122292.docx)
（同名 PDF：[PDF 版](docs/期末实验报告-漫剧星球-孔璟琦-20242122292.pdf)）。

> 答辩前请确认远程仓库可见（私有仓库请给任课教师开放只读权限），并在报告中写明仓库地址。

## 十、AI 工具使用说明

本项目按「Vibe Coding」方式开发：由本人确定选题、需求、数据模型与业务规则，AI 编程助手（DeepSeek）负责生成初稿、给出实现建议，
所有代码都经过运行、审查与修改。过程沉淀在：

- [docs/RULES.md](docs/RULES.md)：分层、命名、接口与提交规范；
- [docs/prompt-log.md](docs/prompt-log.md)：关键提示词与 AI 产出验收记录；
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)：架构与请求链路；
- [docs/API.md](docs/API.md)：接口文档。

开发中遇到并解决的典型问题：

1. **Spring Boot 4 的测试注解迁移**：Boot 4 中 `@AutoConfigureMockMvc` 所在包已变化，改为「随机端口 + JDK HttpClient 真实请求」的测试方式，更贴近真实联调；
2. **Tomcat 临时目录权限**：Windows 下 `java.io.tmpdir` 指向受限目录导致测试启动失败，改用可控临时目录后解决；
3. **访问被拒场景设计**：未上架作品对匿名用户必须返回 404（不暴露存在性），但作者和管理员可查看，统一封装在 `getVisible()` 中；
4. **JWT 无状态鉴权**：`JwtAuthenticationFilter` 解析 Bearer Token 注入 `SecurityContext`，401/403 统一 JSON 响应；
5. **审核状态机的并发与一致性**：审核只允许 `PENDING`，其余状态返回 409；编辑已上架作品自动回到 `PENDING` 并写审核日志。

## 十一、截图

| 页面 | 截图 |
| --- | --- |
| 首页 | ![首页](docs/screenshots/01-home.png) |
| 漫剧库（搜索/筛选/分页） | ![漫剧库](docs/screenshots/02-drama-list.png) |
| 漫剧详情（剧集/播放/收藏） | ![详情](docs/screenshots/03-drama-detail.png) |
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
- 图片存储使用本地磁盘，生产环境可替换为对象存储（OSS / MinIO）；
- 「播放」为计数模拟，未接入真实视频流媒体；
- 未实现找回密码、邮箱验证与评论功能；
- 前端首屏打包体积较大（Element Plus 全量引入 + ECharts），后续可按需引入与路由级分包。

---

**课程**：JavaEE 企业级开发（考查课）　**学校**：滇池学院计算机学院　**作者**：孔璟琦（20242122292）
