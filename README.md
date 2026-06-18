# habit_tracker（习惯打卡）

Android 进阶课程作业：一个纯本地、零外部依赖的习惯打卡器。技术栈对齐主项目 weparty-android。

## 技术栈

- Kotlin only，MVVM（Activity + ViewModel + Repository）
- UI：ConstraintLayout + DataBinding（无 `findViewById`）
- 列表：`ListAdapter` + `DiffUtil`（无 `notifyDataSetChanged()`）
- 异步：Coroutine + Flow（`StateFlow` / `viewModelScope` / `lifecycleScope` + `repeatOnLifecycle`）
- 持久化：Room（习惯 / 打卡记录）+ DataStore（昵称、提醒开关）
- 依赖注入：手写 `ServiceLocator` + `ViewModelProvider.Factory`（按作业要求不引入 Hilt）

## 四个页面

1. 首页 `HomeActivity`：今日汇总 + 习惯列表，一键打卡，FAB 新建
2. 编辑 `EditHabitActivity`：新建 / 编辑习惯（名称、分类、备注；分类自带 emoji，颜色全 App 统一）
3. 详情 `HabitDetailActivity`：当前/最长连续、累计次数 + 最近 30 天网格
4. 个人资料 `ProfileActivity`：DataStore 持久化昵称与提醒开关 + 总览统计

## 设计模式点名（文件 + 行号）

- 工厂模式：`HomeAdapter.onCreateViewHolder` 按 `viewType` 创建不同 ViewHolder
  —— `app/src/main/java/com/example/myapplication/ui/home/HomeAdapter.kt:30`（配合 `getItemViewType`，第 25 行）
- 单例模式：`AppDatabase.getInstance` 双重检查锁保证全局唯一数据库实例
  —— `app/src/main/java/com/example/myapplication/data/local/AppDatabase.kt:21`
- 观察者模式：Repository 用 `combine` 暴露 `Flow`，ViewModel 转 `StateFlow`，UI `collect` 自动刷新
  —— `app/src/main/java/com/example/myapplication/data/repository/HabitRepository.kt:26`

## 连续天数算法

纯函数 `StreakCalculator`（`app/src/main/java/com/example/myapplication/util/StreakCalculator.kt`），
含单元测试 `app/src/test/java/com/example/myapplication/StreakCalculatorTest.kt`。

## 构建运行

Android Studio 打开直接 Run，或命令行：

```bash
./gradlew :app:assembleDebug
```

minSdk 34，使用 `java.time` 计算日期，无需脱糖。

## AI 使用速记

用 Cursor 完成。先把"主项目硬规则"写进 `.cursor/rules/android-project.mdc`（禁 findViewById、必须
DataBinding/ConstraintLayout、协程 Flow、Room/DataStore、gradient 角度 45 倍数），让 AI 首次生成就合规；
再用模板 Prompt 让 AI 写多 ViewType 的 ListAdapter 与各页 ViewModel。Apply 后按"4 信号"自查并修了
AGP 9 内置 Kotlin 与 KSP 的源集冲突、布局 emoji 字面量编码两处构建问题。
