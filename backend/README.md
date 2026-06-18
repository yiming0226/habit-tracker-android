# Habit Ring 后端

最小后端：连接 `kl_test` (MySQL)，给 Android App 提供 REST 接口。

```
App (Room 本地缓存) ──HTTP──> 本后端 (Express) ──SQL──> kl_test (MySQL)
```

## 1. 准备

需要本机装好 Node.js 18+ 和能访问 `kl_test` 的 MySQL 账号。

```bash
cd backend
npm install
cp .env.example .env
# 编辑 .env，填上 kl_test 的 DB_HOST/DB_PORT/DB_USER/DB_PASSWORD/DB_NAME
```

> `kl_test` 数据库本身要先存在。建库（如果还没建）：
> `CREATE DATABASE kl_test CHARACTER SET utf8mb4;`

## 2. 建表

```bash
npm run init-db
```

会在 `kl_test` 里创建 `habit_ym` 和 `check_in_ym` 两张表（见 `schema.sql`，加 `_ym` 后缀便于在共用库里区分）。

## 3. 启动

```bash
npm run dev      # 开发（文件改动自动重启）
# 或 npm start
```

看到 `🚀 Habit backend 运行在 http://localhost:8080` 即成功。
自测：`curl http://localhost:8080/api/health` 应返回 `{"ok":true}`。

## 4. 接口一览（与 App 的 `HabitApi.kt` 对齐）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET    | `/api/habits` | 列出全部习惯（含 `checkedDays`） |
| POST   | `/api/habits` | 新建，返回带 `id` 的习惯 |
| PUT    | `/api/habits/:id` | 更新习惯字段 + 打卡天数 |
| DELETE | `/api/habits/:id` | 删除（级联删打卡） |
| PUT    | `/api/habits/:id/checkins/:day` | `day` 打卡 |
| DELETE | `/api/habits/:id/checkins/:day` | 取消 `day` 打卡 |

`:day` 是 epochDay（`LocalDate.toEpochDay()`，从 1970-01-01 起的天数）。

DTO 形如：

```json
{ "id": "1", "name": "喝水", "category": "water", "note": "", "checkedDays": [20250, 20251] }
```

`category` 存分类 key（`studying` / `exercise` / `water` / `meditation` / `diet` / `sleep` / `journaling` / `focus` / `nature` / `cleaning`），emoji 由 App 端映射显示成 `studying 📚`。

## 5. 让 App 连上来

改 `app/.../data/remote/RemoteConfig.kt`：

```kotlin
object RemoteConfig {
    const val ENABLED = true
    // Android 模拟器访问本机后端用 10.0.2.2（不是 localhost）：
    const val BASE_URL = "http://10.0.2.2:8080/api/"
    // 若后端 .env 设了 API_TOKEN，这里填一样的值；否则留空
    const val AUTH_TOKEN = ""
}
```

- **模拟器**：本机后端用 `http://10.0.2.2:8080/api/`
- **真机**：用电脑在局域网的 IP，如 `http://192.168.1.20:8080/api/`，手机和电脑要同一 WiFi
- 明文 HTTP 在 debug 包默认可用；如遇明文被拦，给 App 加 `usesCleartextTraffic`（仅开发期）。

## 鉴权（可选）

`.env` 里 `API_TOKEN` 留空 = 无鉴权（开发方便）。
填了之后后端会校验 `Authorization: Bearer <API_TOKEN>`，App 端 `AUTH_TOKEN` 要填同一个值。
