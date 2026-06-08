# MoneyBunny 🐰💖

一款可爱的个人记账 Android App，支持多账本、分类记录、预算提醒与统计图表。

---

## ✨ 功能一览

| 功能 | 说明 |
|------|------|
| 多账本 | 可创建多个账本并命名、加 Emoji |
| 分类记账 | 支出 / 收入预设分类 + 自定义分类 |
| 日期选择 | 记账时可选择任意日期（yyyy-MM-dd） |
| 按日分组 | 记录列表按日期分组，显示每日收支小计 |
| 饼图统计 | 支出 / 收入构成饼图，支持今日 / 本月 / 今年 |
| 折线趋势 | 近6个月收支趋势折线图 |
| 预算设置 | 按账本按月设置预算，可自定义提醒阈值（50%~100%） |
| 超支提醒 | WorkManager 每日 9:00 检查，超出阈值自动推送通知 |
| 本地持久化 | Room（SQLite）本地存储，支持版本迁移 |
| 💖 生日彩蛋 | 首次启动显示爱心弹窗（仅一次） |

---

## 🚀 快速开始

### 环境要求
- Android Studio Hedgehog 2023.1.1 或更高
- JDK 17
- Android SDK 34
- Gradle 8.x（项目自带 wrapper）

### 运行步骤

```bash
# 1. 在 Android Studio 中打开项目根目录 MoneyBunny/
# 2. 等待 Gradle sync 完成（首次会下载依赖，需要网络）
# 3. 连接 Android 手机（打开 USB 调试）或启动模拟器
# 4. 点击 Run ▶
```

### Gradle Wrapper（无需额外安装 Gradle）
项目已配置 `gradle/wrapper/gradle-wrapper.properties`，直接使用：
```bash
./gradlew assembleDebug    # 编译调试包
./gradlew assembleRelease  # 编译发布包
./gradlew installDebug     # 编译并安装到已连接设备
```

---

## 📁 项目结构

```
MoneyBunny/
├── app/
│   ├── build.gradle                    # 依赖配置（Room, MPAndroidChart, WorkManager…）
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/moneybunny/app/
│       │   ├── MoneyBunnyApp.kt        # Application 单例，提供 repository
│       │   ├── data/
│       │   │   ├── entity/
│       │   │   │   ├── Ledger.kt       # 账本表
│       │   │   │   ├── Record.kt       # 记录表
│       │   │   │   ├── Budget.kt       # 预算表（ledgerId + yearMonth 联合主键）
│       │   │   │   └── CustomCategory.kt
│       │   │   ├── dao/
│       │   │   │   ├── LedgerDao.kt
│       │   │   │   ├── RecordDao.kt    # 含聚合查询、趋势查询
│       │   │   │   ├── BudgetDao.kt
│       │   │   │   └── CustomCategoryDao.kt
│       │   │   ├── database/
│       │   │   │   └── AppDatabase.kt  # Room 数据库，含迁移模板
│       │   │   └── repository/
│       │   │       └── AppRepository.kt
│       │   ├── viewmodel/
│       │   │   └── MainViewModel.kt    # 共享 ViewModel，所有 Fragment 使用
│       │   ├── ui/
│       │   │   ├── MainActivity.kt     # NavHost + 底部导航 + 生日弹窗
│       │   │   ├── home/               # 账本列表页
│       │   │   ├── record/             # 记账页（分类 chips + 计算器 + 记录列表）
│       │   │   ├── stats/              # 统计页（饼图 + 折线图 + 预算进度）
│       │   │   └── budget/             # 预算设置页
│       │   └── util/
│       │       ├── Categories.kt       # 预设分类数据
│       │       ├── BudgetCheckWorker.kt # WorkManager 每日预算检查
│       │       └── BirthdayDialog.kt   # 💖 生日彩蛋弹窗 + 彩带动画
│       └── res/
│           ├── layout/                 # 所有页面和组件布局
│           ├── navigation/nav_graph.xml
│           ├── menu/bottom_nav_menu.xml
│           ├── drawable/               # 矢量图标
│           ├── anim/pulse.xml          # 心跳动画
│           ├── color/nav_selector.xml
│           └── values/                 # strings, colors, themes, styles
└── build.gradle                        # 根级构建文件
```

---

## 🗄 数据库说明

### 表结构

**`ledgers`** — 账本
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增主键 |
| name | String | 账本名称 |
| emoji | String | 表情 |
| colorHex | String | 主题色 |
| createdAt | Long | 创建时间戳 |

**`records`** — 收支记录
| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long (PK) | 自增 |
| ledgerId | Long (FK) | 关联账本（CASCADE DELETE） |
| type | String | `"expense"` / `"income"` |
| categoryId | String | 分类 ID |
| categoryLabel | String | 分类显示名（含 Emoji） |
| amount | Double | 金额 |
| note | String | 备注 |
| date | String | `yyyy-MM-dd` |
| createdAt | Long | 创建时间戳 |

**`budgets`** — 预算（联合主键）
| 字段 | 类型 | 说明 |
|------|------|------|
| ledgerId | Long | 账本 ID |
| yearMonth | String | `yyyy-MM` |
| amount | Double | 预算金额 |
| alertPercent | Int | 提醒阈值（默认80%） |

---

## 🔄 更新与版本迁移（重要！）

### 更新 UI 或业务逻辑
直接修改对应 Fragment / ViewModel 即可，无需处理数据库。

### 更新数据库结构（添加字段 / 新建表）

1. **修改 Entity**（例如给 Record 加 `tags` 字段）：
```kotlin
// Record.kt
@Entity(tableName = "records")
data class Record(
    // ... 原有字段 ...
    val tags: String = ""   // ← 新增，给默认值
)
```

2. **AppDatabase 中版本号 +1，添加 Migration**：
```kotlin
// AppDatabase.kt
@Database(
    entities = [...],
    version = 2,   // ← 从 1 改为 2
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        // 添加迁移对象
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE records ADD COLUMN tags TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private fun buildDatabase(context: Context) =
            Room.databaseBuilder(...)
                .addMigrations(MIGRATION_1_2)   // ← 注册迁移
                .build()
    }
}
```

3. **更新 DAO** 以使用新字段，完成！

> ⚠️ 永远不要修改 `version` 而不提供 Migration，否则会清空用户数据。  
> `exportSchema = true` 会在 `app/schemas/` 目录自动保存每版 schema JSON，方便核查。

### 发布新版本 APK
1. 更新 `app/build.gradle` 中的 `versionCode`（+1）和 `versionName`
2. `./gradlew assembleRelease`
3. 用 keystore 签名后分发

---

## 📦 主要依赖

| 库 | 用途 |
|----|------|
| Room 2.6 | SQLite ORM + Flow 响应式查询 |
| ViewModel + LiveData | 状态管理 |
| Navigation Component | 页面导航 |
| MPAndroidChart 3.1 | 饼图 + 折线图 |
| WorkManager 2.9 | 后台定时任务（预算提醒） |
| Material Components 1.12 | UI 组件 |
| Kotlin Coroutines | 异步处理 |

---

## 💖 特别说明

生日弹窗（`BirthdayDialog`）使用 `SharedPreferences` 控制只在首次启动时显示一次。  
若想再次显示（例如测试），清除 App 数据即可，或将 `BirthdayDialog.PREF_KEY` 对应的 key 从 SharedPreferences 中删除。

---

*Made with 💖 for someone special. 这条路很长很远，也许很多崎岖和困难，我们慢慢走。*
