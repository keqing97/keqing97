# 接口文档（REST API）

基础地址：`http://localhost:8080`

## 通用约定

- 请求与响应均为 `application/json; charset=UTF-8`（上传接口为 `multipart/form-data`）。
- 鉴权：登录后拿到 JWT，后续请求携带 `Authorization: Bearer <token>`。Token 有效期默认 7 天（`app.jwt.expire-hours`）。
- 统一响应结构：

```json
{ "code": 0, "message": "success", "data": {} }
```

- 错误码：`400` 参数错误、`401` 未登录/密码错误、`403` 无权限、`404` 资源不存在、`409` 业务冲突（如重复集数、状态不允许）、`500` 服务器错误。
  出错时 HTTP 状态码与 `code` 一致。
- 分页响应：`{ content: [...], total, page, size, totalPages }`，`page` 从 0 开始。

## 1. 认证

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 否 | 注册并返回 token |
| POST | `/api/auth/login` | 否 | 登录 |
| GET | `/api/auth/me` | 是 | 当前登录用户信息 |

请求示例：

```json
POST /api/auth/register
{ "username": "2024001", "password": "Test@1234", "nickname": "漫剧作者", "email": "a@b.com" }
```

响应 `data`：

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": { "id": 2, "username": "2024001", "nickname": "漫剧作者", "role": "USER", "enabled": true }
}
```

## 2. 漫剧

| 方法 | 路径 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/dramas?keyword=&category=&sort=&page=0&size=12` | 否 | 公开列表（仅 APPROVED），`sort` = `hot` / `new` / `rating` |
| GET | `/api/dramas/{id}` | 否/可选 | 详情（含剧集列表）；未上架作品仅作者与管理员可见，否则 404 |
| POST | `/api/dramas` | 是 | 投稿，状态变为 `PENDING`，写 SUBMIT 日志 |
| PUT | `/api/dramas/{id}` | 作者/管理员 | 修改；作者修改已上架/驳回/下架作品会重新进入 `PENDING` |
| DELETE | `/api/dramas/{id}` | 作者/管理员 | 删除（级联删除剧集、收藏、审核日志） |
| POST | `/api/dramas/{id}/play` | 是 | 播放量 +1（仅已上架） |
| POST / DELETE | `/api/dramas/{id}/favorite` | 是 | 收藏 / 取消收藏 |
| POST | `/api/dramas/{id}/offline` | 作者/管理员 | 下架（APPROVED → OFFLINE） |
| POST | `/api/dramas/{id}/resubmit` | 作者/管理员 | 重新提交审核（REJECTED/OFFLINE → PENDING） |
| GET | `/api/dramas/{id}/audit-logs` | 作者/管理员 | 审核日志 |
| GET / POST | `/api/dramas/{dramaId}/episodes` | GET 公开 / POST 作者/管理员 | 剧集列表 / 新增剧集 |
| PUT / DELETE | `/api/episodes/{id}` | 作者/管理员 | 修改 / 删除剧集 |
| POST | `/api/episodes/{id}/play` | 是 | 单集播放 +1（同时累加漫剧播放量） |

投稿/修改请求体：

```json
{
  "title": "星海拾荒者",
  "category": "科幻末世",
  "coverUrl": "/uploads/xxx.png",
  "description": "剧情简介（最多 500 字）",
  "rating": 9.2,
  "releaseDate": "2026-03-12"
}
```

响应中的 `drama` 字段：

```json
{
  "id": 1, "title": "星海拾荒者", "coverUrl": "/covers/p01.jpg", "category": "科幻末世",
  "totalEpisodes": 8, "status": "APPROVED", "playCount": 1286500, "rating": 9.2,
  "releaseDate": "2026-03-12", "rejectReason": null, "authorId": 2, "authorName": "漫剧作者小孔",
  "favorited": false, "createdAt": "2026-12-08T10:00:00", "updatedAt": "2026-12-08T10:00:00"
}
```

## 3. 我的

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/my/dramas?status=&keyword=&page=&size=` | 我的作品（含全部状态） |
| GET | `/api/my/favorites?page=&size=` | 我的收藏 |

## 4. 管理员（`ADMIN`）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/dramas?status=&keyword=&page=&size=` | 全部作品的审核视图 |
| POST | `/api/admin/dramas/{id}/approve` | 审核通过，请求体 `{ "remark": "通过" }` |
| POST | `/api/admin/dramas/{id}/reject` | 驳回，请求体 `{ "reason": "驳回原因" }` |
| GET | `/api/admin/users?page=&size=` | 用户列表 |

## 5. 统计

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/stats/overview` | 在架漫剧数、剧集数、累计播放、用户数、待审核数、分类数 |
| GET | `/api/stats/category` | 分类作品数量分布 |
| GET | `/api/stats/top?limit=10` | 播放量 TOP N |
| GET | `/api/stats/trend?days=7` | 近 N 日上架数量趋势 |

## 6. 文件上传

```
POST /api/files/upload      （需登录）
Content-Type: multipart/form-data
字段名：file     支持 png / jpg / jpeg / gif / webp，最大 5MB
```

响应：

```json
{ "code": 0, "message": "success", "data": { "url": "/uploads/3f2c...png" } }
```

## 7. cURL 示例

```bash
# 登录
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"2024001","password":"Test@1234"}' | jq -r .data.token)

# 投稿
curl -X POST http://localhost:8080/api/dramas \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"title":"测试漫剧","category":"都市脑洞","description":"一句话简介"}'

# 管理员审核通过
ADMIN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin@123"}' | jq -r .data.token)
curl -X POST http://localhost:8080/api/admin/dramas/17/approve \
  -H "Authorization: Bearer $ADMIN" -H "Content-Type: application/json" -d '{"remark":"通过"}'
```
