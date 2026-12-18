# 工程约定与 AI 协作规则

> 本文件规定本项目的代码组织、命名、接口与 Git 规范，AI 辅助生成的代码必须遵守；每次让 AI 改代码前先读本文件。

## 1. 技术栈与版本

- 后端：Spring Boot 4.x（pom 使用 4.1.3）、Java 21、Maven、Spring Web + Data JPA + Security + Validation、MySQL 8、JWT（HS256）。
- 前端：Vue 3 + Vite + Vue Router + Pinia + Element Plus + Axios + ECharts。
- 测试：JUnit 5 + AssertJ + H2（MySQL 模式），使用随机端口真实 HTTP 测试，不引入 MockMvc 旧注解。
- 不得擅自引入新的重型依赖；需要时先说明理由。

## 2. 后端结构

```
com.aidrama
├── common      统一响应、分页包装、常量
├── config      安全配置、静态资源配置
├── controller  只做路由与参数绑定
├── dto         入参校验、出参结构（record）
├── entity      JPA 实体，与表字段一一对应
├── exception   统一异常处理
├── repository  Spring Data JPA（含 Specification / JPQL）
├── security    JWT、当前用户
└── service     业务规则与事务边界
```

- Controller 不允许直接调用 Repository，不允许写业务分支。
- 业务规则（状态机、属主校验、集数同步）全部放在 Service；写操作使用 `@Transactional`。
- 对外响应一律通过 `ApiResponse`，错误由 `GlobalExceptionHandler` 统一转换为 `{code, message, data}`。
- 接口路径以 `/api` 开头；管理员接口放 `/api/admin/**`，由 Spring Security 强制 `ROLE_ADMIN`。

## 3. 数据库

- 字符集 utf8mb4，引擎 InnoDB；表名、列名小写下划线。
- 所有表结构变更必须同步修改 `sql/schema.sql`，并更新 `docs/API.md`。
- 约束尽量落到数据库：外键、唯一约束（如 `(drama_id, episode_no)`、`(user_id, drama_id)`）。
- 禁止在代码里拼接 SQL；使用派生查询、JPQL 或 Specification。

## 4. 前端结构

- `api/` 统一封装请求；页面禁止直接 `fetch`。
- 登录态存 Pinia，持久化到 localStorage；路由守卫处理需要登录 / 需要管理员的页面。
- 页面只做展示与交互，校验规则与后端 DTO 保持一致（长度、必填、范围）。
- 删除、下架、审核等危险操作必须二次确认。
- 统一使用白色 + 蓝色主色调的明亮主题，页面布局组件复用 `components/`。

## 5. 命名与提交

- Java：类名 UpperCamel，方法/字段 lowerCamel，常量全大写；DTO 用 `XxxRequest` / `XxxView`。
- 前端：组件文件 PascalCase，工具函数 lowerCamel，路由 name 用 kebab-case。
- Git 提交信息格式：`类型(范围): 说明`，类型限定为 `feat / fix / docs / test / chore / refactor`。
- 一个提交只做一件事；不要把 `target/`、`node_modules/`、`dist/`、上传图片提交进仓库（见 `.gitignore`）。
- 分支命名：`feature/xxx`、`fix/xxx`、`docs/xxx`；功能完成合并回 `main` 并推送。

## 6. AI 协作规则（Vibe Coding）

1. **先写清需求再让 AI 改代码**：说明页面/接口、输入输出、边界条件与验收方式。
2. **一次只做一个小任务**，改完立即启动/测试再继续；不要一次性让 AI 重写整个工程。
3. **AI 产出必须自查**：版本兼容、空值、权限、事务、中文编码五类问题优先看。
4. **不能解释的代码不要合并**：要求 AI 解释思路，自己改成能讲清楚的形式。
5. **报错直接贴完整日志**：先定位（类型、类名、行号），再让 AI 给最小修改方案，自己验证。
6. **每次重要变更记录到 `docs/prompt-log.md`**：提示词、AI 产出要点、自己的判断与验证结果。
7. **不提交密钥**：JWT secret、数据库密码等改为配置项/环境变量，演示环境可使用默认值但要在 README 说明。

## 7. 验收清单（提交前）

- [ ] `cd backend && mvn test` 全部通过；
- [ ] `cd frontend && pnpm build` 成功；
- [ ] 空库执行 `sql/schema.sql` + `sql/data.sql` 成功；
- [ ] 注册 → 登录 → 投稿 → 管理员审核 → 公开可见 → 收藏/播放 → 删除，完整走通；
- [ ] README 中的账号、端口、命令与实际一致；
- [ ] `git status` 无未跟踪的构建产物，远程仓库已有分阶段提交。
