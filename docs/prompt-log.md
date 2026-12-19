# Vibe Coding 过程记录（Prompt Log）

> 记录关键提示词、AI 产出要点、本人判断与验证结果。更早的期中阶段（Thymeleaf 单体的「AI 漫剧平台」）已在课程实验中完成；
> 本阶段目标是把项目升级为符合期末考核要求的前后端分离架构。

## 第 1 轮：需求拆解与工程骨架

**提示词（摘要）**

> 依据期末考核要求（Spring Boot 4.x + Java 21 + MySQL 8 + Maven + 前后端分离 Vue 3），
> 把现有的 AI 漫剧平台改造成 backend / frontend / sql 三目录的工程。后端分 controller/service/repository/entity/dto/config/security，
> 采用统一响应结构；前端用 Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts；先给出目录树和依赖清单。

**AI 产出要点**

- 给出 Maven 父工程与 starter 依赖组合、Vue 依赖清单与目录结构；
- 建议用 JWT 做无状态鉴权、用 `ApiResponse` 统一响应；
- 给出五张表（users / drama / episode / audit_log / favorite）与 ER 关系。

**本人判断与修改**

- 核对 Maven 中央仓库后发现不存在 4.1.11，改用 4.1.3，并在 README 注明原因；
- 决定不用 Shiro / 额外 JSON 库，JWT 用 JDK 自带 HMAC-SHA256 实现，减少依赖风险；
- 把审核状态机写进规则：只有 `PENDING` 可审核，编辑已上架作品自动回到 `PENDING`。

**验证**：`mvn -q -DskipTests package` 成功；`pnpm build` 成功。

## 第 2 轮：实体、仓库与初始化脚本

**提示词（摘要）**

> 按五张表生成 JPA 实体与 Repository，写 MySQL 8 建表脚本和初始化数据（含 12 部漫剧、136 集、2 部待审核、1 部驳回、1 部下架），
> 密码用 BCrypt 存储。

**AI 产出要点**

- 实体字段与列名、唯一约束、索引；
- 用 `JdbcTemplate` 或脚本导入测试数据。

**本人判断与修改**

- 用 Java BCrypt 生成初始账号密码哈希，避免明文；
- 为了让看板趋势图有数据，把初始作品的 `created_at` 分布在最近 7 天（`DATE_SUB(NOW(), INTERVAL n DAY)`）；
- 审核日志按 SUBMIT / APPROVE / REJECT / OFFLINE 为每部作品补齐演示数据。

**验证**：导入后 `SELECT COUNT(*)` = 16 部、136 集、3 用户、31 条日志。

## 第 3 轮：认证与权限

**提示词（摘要）**

> 实现注册/登录/当前用户接口，BCrypt 校验密码，签发 JWT（sub、username、role、exp），Spring Security 配 stateless、CORS、401/403 JSON；
> `/api/admin/**` 仅 ADMIN；普通接口只要登录即可；读接口公开。

**AI 产出要点**

- `SecurityFilterChain` 与 `JwtAuthenticationFilter`；
- 登录失败 401、禁用账号 403、越权 403 的异常处理。

**本人判断与修改**

- 检查了未上架作品对外必须 404（不暴露存在性），把可见性判断集中到 `DramaService.getVisible()`；
- 在 Service 层补 `checkOwnerOrAdmin`，即使接口权限放开也不会被越权修改；
- 在 `SecurityConfig` 中对 OPTIONS 放行，保证跨域预检正常。

**验证**：接口测试中未登录投稿 401、普通用户访问审核接口 403、非作者编辑 403。

## 第 4 轮：漫剧/剧集 CRUD、审核与统计

**提示词（摘要）**

> 实现漫剧列表（keyword 模糊、category、sort、page/size）、我的作品、审核台（按状态和关键字）、投稿、修改、删除、上下架、重新提交、
> 审核日志、剧集增删改查与播放计数，以及统计接口（概览、分类分布、TOP10、近 7 日趋势）。

**AI 产出要点**

- 用 `Specification` 拼动态条件、`PageRequest` 分页；
- 集数唯一冲突返回 409，增删剧集后同步 `total_episodes`。

**本人判断与修改**

- 修正了 AI 给出的 `sort` 传字符串类型错误，统一改为 `Sort` 对象；
- 播放接口限制仅 `APPROVED` 可播放，下架作品返回 409；
- 统计的「累计播放」只统计已上架作品，避免播放量口径混乱。

**验证**：`mvn test` 8 项通过；curl 实测列表/详情/审核/剧集/收藏流程。

## 第 5 轮：前端页面

**提示词（摘要）**

> 用 Vue 3 + Element Plus 写暗色短剧风格前端：首页 Banner + 热播榜 + 最新上线，漫剧库筛选分页，详情页剧集/播放/收藏，
> 登录注册，我的作品，投稿表单（封面上传预览），剧集管理，审核台，用户管理，ECharts 看板；加路由守卫和 Axios 拦截器。

**AI 产出要点**

- 页面骨架与样式变量、路由守卫、Pinia 登录态；
- 接口封装配统一响应解包。

**本人判断与修改**

- 在无头浏览器中实际走了一遍「普通用户登录 → 我的作品 → 投稿页 → 剧集页 → 管理员登录 → 审核台」，截图核验；
- 修正 ECharts 柱状图 Y 轴数字过长被裁切的问题，改为以「万」为单位显示；
- 修正详情页模板重复 `<template>` 的结构错误；
- 给「查看/收藏」等按钮补充未登录时跳转登录页。

**验证**：`pnpm build` 成功；Puppeteer 驱动 Edge 全流程截图成功。

## 第 6 轮：测试、文档与部署

**提示词（摘要）**

> 编写 8 个端到端接口测试（随机端口 + H2 MySQL 模式 + JDK HttpClient），补 README、API 文档、架构图、RULES、prompt-log、Dockerfile 与 docker-compose。

**AI 产出要点**

- 测试用例覆盖注册登录、越权、审核、分页、收藏、驳回重提；
- 文档结构与 Docker 多阶段构建。

**本人判断与修改**

- Spring Boot 4 的 `@AutoConfigureMockMvc` 包已变化，改为随机端口真实 HTTP 调用；
- 本机 Tomcat 临时目录不可写，测试命令改为显式指定 `TMP/TEMP`；
- 明确 Docker 部分本机未验证，README 如实标注。

**验证**：`mvn test` 8/8 通过；`git log` 分阶段提交；截图归档到 `docs/screenshots/`。

## 第 7 轮：主题调整为白色 + 蓝色

**提示词（摘要）**

> 将平台背景改为白色和蓝色为主，保持原有布局与业务逻辑不变，并同步更新截图与技术文档。

**AI 产出要点**

- 重构 `styles/app.css` 中白色背景、蓝色主色与浅蓝面板等主题变量，并切换为 Element Plus 亮色主题；
- 将导航、首页 Hero、卡片、表单、登录注册页与 ECharts 看板统一为白色 + 蓝色系；
- 更新站点图标，重新生成平台运行截图，并同步更新 README 与实验报告插图。

**本人判断与修改**

- 保留原有页面结构与业务交互，仅调整视觉主题，不修改接口与后端逻辑；
- 检查对比度与页面可读性，确认表格、弹窗、表单与图表在亮色主题下显示正常；
- 重新走查首页、漫剧库、详情、投稿、剧集、审核台与看板页面并更新截图。

**验证**：`pnpm build` 成功；无头浏览器渲染核心页面截图成功。

## 第 8 轮：站点图标改为二次元女孩

**提示词（摘要）**

> 将漫剧星球的图标改为可爱的二次元女形象。

**AI 产出要点**

- 绘制原创 SVG 二次元蓝发女孩头像，替换导航栏品牌图标与站点 favicon；
- 延续白色 + 蓝色主题，保证图标在 20–256px 尺寸下均可辨识。

**本人判断与修改**

- 检查 36px 导航栏与浏览器标签页小尺寸下的显示效果；
- 重新生成全部页面截图，并同步更新实验报告插图。

**验证**：`pnpm build` 成功；无头浏览器重新生成核心页面截图成功。
