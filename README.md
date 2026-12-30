# EasyHomo

[![CI](https://github.com/3648657480/EasyHomo/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/3648657480/EasyHomo/actions/workflows/ci.yml)

> MVP 候选重建版。Fabric 四十一个节点、NeoForge 八个节点和 Forge 六个节点已经具备
> 第一版可玩的聊天语气功能；发布物、验证范围与已知风险见
> [MVP 发行说明](docs/release-notes-0.1.0-mvp.md)。

EasyHomo 的长期目标是一个客户端侧的“句尾语气层”：在聊天框里快捷插入括号，
选中当前语气后自动追加到普通发言末尾，并用一个总开关随时全部关掉。它面向
多加载器、多 Minecraft 版本，所有版本共享同一个不依赖 Minecraft 的核心。

## MVP 发布物

运行 `pwsh -File scripts/package-release.ps1` 会校验并收集 55 个发行 JAR，在
`build/release/easyhomo-0.1.0-mvp.zip` 生成归档，附 55 条 SHA-256 清单和发行说明。
归档生成于 `build/` 下，不随仓库提交；每次应从当前提交重新运行脚本。

## CI/CD

GitHub Actions 工作流是 [`.github/workflows/ci.yml`](.github/workflows/ci.yml)：

- `push` 到 `main`、`pull_request` 和手动 `workflow_dispatch` 会运行核心 JUnit、Forge
  6 个独立工程、NeoForge 8 个节点和 Fabric 的 7 组 41 个节点（共 55 个 JAR）。
- Fabric 在 CI 上用 `scripts/select_fabric_nodes.py` 裁剪 Stonecutter 项目，避免托管
  runner 一次配置 41 节点时资源和时间超限；分组与支持矩阵的验证分组一致。
- 推送 `v*` 标签时，等所有构建 job 成功后，`package` job 下载 55 个 JAR、运行
  `scripts/package-release.ps1 -IncomingDirectory incoming`，并用 `gh release create`
  发布归档与 `SHA256SUMS.txt`。版本目前固定为 `0.1.0`，升版本时需要同步修改
  `gradle.properties`、工作流中的 `MOD_VERSION` 和发行说明文件。
- 各构建 job 会上传保留 7 天的 `easyhomo-build-*` artifact，便于直接下载单个版本。

## 目标范围

| 加载器 | 范围 |
| --- | --- |
| Fabric | 1.16.1 至 26.4.1（不含 1.16 初始版） |
| Forge | 1.12.2 至 1.20.1 |
| NeoForge | 上游有稳定版的 1.20.x 至 26.x |

每个支持目标都发布独立构建产物；不会声称一个 jar 能跨所有版本运行。支持状态只看
[验证矩阵](docs/support-matrix.md) 中实际通过构建和后续冒烟测试的格子。

当前已通过构建的 Fabric 节点为 41 个：`1.16.1–1.16.5`、`1.17`、`1.17.1`、
`1.18`、`1.18.1`、`1.18.2`、`1.19–1.21.11` 的全部稳定版本和 `26.1–26.4.1`。
`1.16` 初始版已明确排除在支持范围外：它对应的 Fabric API 0.13.1 还没有
`ClientTickEvents`，且已被 1.16.1–1.16.5 取代；1.16.5 仍在支持范围内。

当前已通过构建的 NeoForge 节点：1.20.4、1.20.6、1.21.1、1.21.4、1.21.8、
1.21.11、26.1.2、26.3。Forge 节点：1.12.2、1.16.5、1.18.2、1.19.2、1.19.4、
1.20.1。

## 仓库结构

- `core/`：纯 Java 8 核心。语气预设、配置状态、自动补尾与光标插入规则都在这里，
  单元测试不启动 Minecraft。
- `platforms/fabric/`：Fabric 多版本树，用 Stonecutter 管理版本节点，用
  `loom-back-compat` 兼容 26.1 前后的两代 Loom。
- `platforms/forge-1.12.2/`：旧 ForgeGradle 3 + Java 8 构建。
- `platforms/forge-1.16.5/`、`forge-1.18.2/`、`forge-1.19.2/`、`forge-1.19.4/`、
  `forge-1.20.1/`：独立 ForgeGradle 7 工程。1.19.2 额外使用带 refmap 的 Mixin。
- `platforms/neoforge/`：NeoForge 多版本树，使用 ModDevGradle 和 Stonecutter。
- `docs/`：架构约束与真实支持矩阵。

原 1.21.1 Fabric 原型已保存在 Git 标签 `prototype-baseline`，工作树不再以它为基础
继续打补丁。

## 第一版操作

以下键位目前是固定键位，尚不能重绑定；状态变化会显示在物品栏上方：

- `F8`：总开关。关闭后快捷插入和自动补尾一起停用。
- `F9`：自动补尾开关。开启后，普通聊天消息发送前会追加当前语气。
- `F10`：按顺序切换当前语气。
- 聊天框打开时按住 `Ctrl` 再按 `1`–`7`：在光标处插入对应预设；已有的 10 个槽位中
  第 8–10 个对应 `8`、`9`、`0`，但默认只填了前 7 个。

默认总开关开、自动补尾关、当前语气为（悲）。状态和预设保存在游戏目录的
`config/easyhomo.properties`。自动补尾不会处理 `/` 指令、空白消息或已经以同一后缀
结尾的消息；追加后会超过 256 字符时保持原文，不截断。

## 验证核心

需要 Java 21 运行 Gradle；核心本身用 Java 8 工具链编译。

```powershell
.\gradlew.bat :core:test
```

各平台需要分别进入对应目录构建，具体命令和结果见
[验证矩阵](docs/support-matrix.md)。Fabric 26.4.1 使用 Java 25；Forge 1.12.2 的
Gradle 5.6.4 必须运行在 Java 8 上。

## 当前边界

- 五十五个已验证产物已有键盘、发送事件和聊天框插入适配；但还没有绑定到原版按键设置的
  可重绑定键位、配置界面、聊天语气托盘或语气包。
- 已做 Fabric 26.4.1、Fabric 1.16.5、NeoForge 1.21.11 与 Forge 1.20.1 开发客户端
  启动冒烟；Forge 1.20.1 还用临时测试钩子打开真实 `ChatScreen` 发送消息，确认
  自动补尾把 `EasyHomo smoke` 变成 `EasyHomo smoke（悲）`。其他产物尚未逐版本
  进入世界，真实键盘插入/切换/重载也还没实测，因此不能称为“已支持某版本”。
- Forge 1.20.1 的真实玩家测试发现过生产 SRG 映射下 `ChatScreen` 输入框字段名不是
  `input` 的崩溃；反射已改为按字段类型查找并重建全部产物，真实玩家复测已通过。
- Codex 独立全仓审计（[报告](docs/reviews/2026-12-29-codex-audit.md)）后的 P0 修复
  已落地并重建 55 个产物：Fabric 1.19 API 依赖/注入目标、输入框选区、损坏配置
  防覆盖、非法聊天字符。仍有部分按键轮询、配置细节和构建可靠性等审计项待处理。
- 第二批修复已落地：按键边沿历史按物理状态更新、无玩家时不改热键配置、Forge 产物
  按版本命名、固定 Forge 1.16.5 的 typetools 版本、Forge 1.16.5 的
  `DISPLAYTEST`、gradlew 执行位、Fabric 26.4。
  现共 41 个 Fabric 节点、55 个产物。
- 第三批加固：反射查找要求唯一候选，访问或读取异常时安全跳过而不是崩游戏；配置
  读取限制为 1 MiB，超出按损坏处理且不会被热键覆盖。32 个核心测试通过，55 个
  产物已重建。
- 第四批：Forge 1.16.5–1.20.1（5 个产物）与 NeoForge 8 个产物的 F8/F9/F10 和
  Ctrl+数字插入改用 `InputEvent` 按下事件，忽略自动重复。
- 第五批：Fabric 1.16.5–26.4.1 共 37 个产物中，F8/F9/F10 改用 `KeyMapping`
  点击计数，Ctrl+数字插入改用聊天屏幕的键盘事件；1.21.9 起 `KeyMapping` 使用
  `Category` 构造器，26.1 起的聚合包不再带 key-binding 模块，因此显式加入
  `fabric-key-binding-api-v1:1.1.8+9c919dacc9`。仍在 tick 轮询的是 Fabric
  1.16.1–1.16.4（无 Screen API）与 Forge 1.12.2。
- 第六批：Fabric 1.16.1–1.16.4 用 `ChatScreenMixin` 在聊天屏 `keyPressed` 头部
  触发插入，F8–F10 统一改用 `KeyMapping.consumeClick()`；Forge 1.12.2 改用
  `InputEvent.KeyInputEvent` 并读取 `Keyboard.getEventKeyState()`/`isRepeatEvent()`。
  BUG-07 的轮询路径已在 55/55 个产物移除，真实键盘复测仍未做。
- 发布卫生：六个 Forge 发行 JAR 已包含 `LICENSE-LICENSE.txt`；NeoForge 开发运行
  目录改为 `run/neoforge/<版本>/<client|server>`，避免各版本配置互相污染；9 个
  Gradle Wrapper 已写入对应版本的官方 `distributionSha256Sum`。
- 支持矩阵、CI 与发布流程是后续工作；不接受只在单个版本上编译通过就宣称全矩阵
  兼容。
