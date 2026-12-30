# 支持矩阵

最后更新：2026-12-30（MVP 稳定性修复：Forge 1.16.5 DISPLAYTEST 等）。

这里的 **构建通过** 只表示：真实加载器工具链完成编译和打包，并检查了产物中的共享
核心类、加载器入口和元数据。游戏内验证单独记录；两者都不等于整个 1.12–26 范围
都已完成。

## 已通过的构建

| 加载器 | Minecraft | 加载器版本 | 构建工具链 | 产物 Java 字节码 | 结果 |
| --- | --- | --- | --- | --- | --- |
| Fabric | 1.16.1 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 1.16.2 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 1.16.3 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 1.16.4 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 1.16.5 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 1.17 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 60（Java 16） | 通过 |
| Fabric | 1.17.1 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 60（Java 16） | 通过 |
| Fabric | 1.18 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.18.1 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.18.2 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.19 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.19.1 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.19.2 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.19.3 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.19.4 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20.1 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20.2 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20.3 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20.4 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 61（Java 17） | 通过 |
| Fabric | 1.20.5 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.20.6 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.1 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.2 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.3 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.4 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.5 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.6 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.7 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.8 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.9 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.10 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 1.21.11 | Fabric Loader 0.20.1 | Loom 1.19.7 / Gradle 9.9.1 | 65（Java 21） | 通过 |
| Fabric | 26.1 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.1.1 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.1.2 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.2 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.3 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.4 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Fabric | 26.4.1 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Forge | 1.12.2 | Forge 14.23.5.2864 | ForgeGradle 3 / Gradle 5.6.4 / JDK 8 | 52（Java 8） | 通过 |
| Forge | 1.16.5 | Forge 36.2.42 | ForgeGradle 7 / Gradle 9.9.1 / JDK 8 工具链 | 52（Java 8） | 通过 |
| Forge | 1.18.2 | Forge 40.3.12 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| Forge | 1.19.2 | Forge 43.5.2 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| Forge | 1.19.4 | Forge 45.4.5 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| Forge | 1.20.1 | Forge 47.4.32 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 1.20.4 | NeoForge 20.4.253 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 1.20.6 | NeoForge 20.6.144 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 21 工具链 | 65（Java 21） | 通过 |
| NeoForge | 1.21.1 | NeoForge 21.1.269 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 21 工具链 | 65（Java 21） | 通过 |
| NeoForge | 1.21.4 | NeoForge 21.4.161 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 21 工具链 | 65（Java 21） | 通过 |
| NeoForge | 1.21.8 | NeoForge 21.8.57 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 21 工具链 | 65（Java 21） | 通过 |
| NeoForge | 1.21.11 | NeoForge 21.11.48 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 21 工具链 | 65（Java 21） | 通过 |
| NeoForge | 26.1.2 | NeoForge 26.1.2.130 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 25 工具链 | 69（Java 25） | 通过 |
| NeoForge | 26.3 | NeoForge 26.3.0.119 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 25 工具链 | 69（Java 25） | 通过 |

五十五个已验证构建产物都包含 `org/easyhomo/core/` 下的 10 个类，包括
`ToneComposer`、`ToneSession` 与配置存储类；对应的加载器入口类也在包内。
核心测试为 32 个，全部通过。

## 第一版玩法闭环

四十一个 Fabric 节点、八个 NeoForge 节点与六个 Forge 节点都已接入同一份会话状态和规则，实现：

- 聊天框内 `Ctrl+1`–`Ctrl+7` 在光标位置插入默认语气；`8`、`9`、`0` 对应第
  8–10 个自定义预设槽位。
- `F9` 开启自动补尾后，在发送普通聊天消息前追加当前语气；`F8` 总开关关闭所有
  插入和自动补尾；`F10` 循环切换当前语气。
- 热键变化使用物品栏上方的状态文字反馈；状态写入各游戏目录的
  `config/easyhomo.properties`，重新进入游戏后仍保留。
- Fabric 1.19.3–26.4.1 通过 `ClientSendMessageEvents.MODIFY_CHAT` 处理发送；
  Fabric 1.16.1–1.19.2 注册 `LegacyChatMixin`：较早版本命中 `LocalPlayer.chat`，
  1.19.1/1.19.2 命中 `LocalPlayer.chatSigned`。该 Mixin 只在低于 1.19.3 的产物里
  注册。Forge 1.16.5、1.18.2、1.19.4、1.20.1 与 1.12.2
  使用能改消息的 `ClientChatEvent`；Forge 1.19.2 的该事件在 1.19.1–1.19.3 被移除了
  修改能力，因此单独注入 `LocalPlayer.chatSigned`，并生成 remap 到 `m_240287_`
  的 refmap。NeoForge 各节点使用自己的 `ClientChatEvent`。
- 五十五个产物都重新完成玩法代码编译和打包：共享核心均为 10 个类；Fabric 产物
  含入口与旧版 Mixin，Forge 1.19.2 另含一个 `ChatMixin`，其余 Forge/NeoForge
  产物各含 1 个入口类。

## 游戏内验证

- Fabric 26.4.1：Fabric Loader 0.20.1 在真实开发客户端中识别并加载
  `easyhomo 0.1.0+26.4.1`，窗口、渲染和设备初始化、资源管理器重载完成，无本模组
  启动异常。日志里的 401 是离线开发账号的 Realms/用户属性请求失败，与本模组无关。
- Fabric 1.16.5：首次启动发现旧 Fabric API 的 mod id 是 `fabric` 而不是
  `fabric-api`；产物按版本生成正确的依赖声明后，Loader 0.16.14 加载了
  `easyhomo 0.1.0+1.16.5` 与 50 个模组，Mixin 子系统启动，窗口、声音和资源重载
  完成，无本模组启动异常。`LegacyChatMixin` 的目标 `LocalPlayer` 通常进世界才加载，
  所以这里的启动成功还不能证明该注入实际执行。
- NeoForge 1.21.11：FML 10.0.36 / NeoForge 21.11.48 的真实开发客户端加载了
  `EasyHomo 0.1.0`、Minecraft 1.21.11 与 NeoForge，窗口、OpenGL（Intel Arc）、
  Mixin、资源重载和 OpenAL 均初始化完成，没有本模组异常；启动时还在
  `run/neoforge/config/easyhomo.properties` 写出了 522 字节的配置。该冒烟停在标题
  阶段，尚未用真实按键发送聊天。
- 其余三十八个 Fabric 节点只完成构建验证，尚未做各自的客户端启动。
- Forge 1.20.1：ForgeGradle 的 Slime Launcher 启动了 `forgeclientuserdev`，
  Forge 识别并启用 `[easyhomo]` GameTest 命名空间；Mixin 子系统、资源重载与
  Sound engine 均启动，没有 `ERROR`/`FATAL`，并在 `run/config/easyhomo.properties`
  写出了 522 字节配置。首次下载原版资源时 HTTP/2 `GOAWAY` 反复中断；补齐
  `%APPDATA%/.minecraft/assets` 对象缓存后成功。
- Forge 1.20.1 进世界与自动补尾：用缓存的 1.20.1 原版服务端生成临时平坦世界，
  复制到 `run/saves/EasyHomoSmoke`，再以
  `runClient --args="--quickPlaySingleplayer EasyHomoSmoke"` 启动；日志确认
  `Dev joined the game`。临时测试钩子让客户端在玩家加载后打开真实 `ChatScreen`，
  调用 `handleChatInput("EasyHomo smoke", false)`，并在发送前打开自动补尾。整合
  服务端与客户端都记录了 `<Dev> EasyHomo smoke（悲）`。钩子只用于这次验证，已从
  产品源码撤回；真实键盘输入仍未覆盖。
- 生产环境回归：真实 Forge 1.20.1 玩家按 Ctrl 数字插入时抛出
  `NoSuchFieldException: input`。原因是在生产 SRG 映射下 `ChatScreen` 字段不叫
  `input`；此前反射写死了开发环境的 Mojang 名，开发冒烟因此没有发现。修复为在
  Fabric、NeoForge、Forge 全部适配器中按字段类型（`EditBox`/`TextFieldWidget`/
  `GuiTextField`）查找，找不到时跳过插入而不让游戏崩溃。
- Codex 独立审计（见 `docs/reviews/2026-12-29-codex-audit.md`）的 P0 修复已落地：
  Fabric 1.19/1.19.1 依赖 ID 改为 `fabric`；Fabric 1.19 Mixin 使用带完整参数签名的
  目标以命中双参数 `method_44096`；插入后同步 `highlightPos`，避免继续输入吞掉右侧
  文本；损坏/不支持的配置不再被热键写回覆盖；预设文本拒绝 `§`、控制字符和未配对
  UTF-16 代理项。另外修复了 Unicode 空白、F10 缺省目标、代理对光标和预设数量上限。
  相关单元测试增至 31 个，54 个产物均已重建；其余审计问题仍待处理。
- 生产复测（2026-12-29）：真实 Forge 1.20.1 玩家替换为 P0 修复后的 jar 后反馈
  “没问题了”。确认该版本在真实映射环境下聊天输入插入不再崩溃；其余版本和其余
  审计问题尚未据此推断为已通过。
- Codex 审计第二批修复（2026-12-30）：按键边沿记录改为按物理按键状态更新，先按数字
  再按 Ctrl、Ctrl+Alt 后先松 Alt、保持数字切总开关等情况不再误插入；无玩家时
  F8/F9/F10 不再修改或保存配置；Forge 1.16.5 固定 `typetools:0.8.3` 以绕开失效的
  动态版本；五个现代 Forge 产物改名为 `easyhomo-forge-<版本>-0.1.0.jar`；9 个
  `gradlew` 加可执行位；新增 Fabric 26.4 节点。全部 55 个产物已重建，32 个核心测试
  通过。Forge 1.16.5 还注册了 `ExtensionPoint.DISPLAYTEST` 的
  `IGNORESERVERONLY`，修复服务器列表对客户端专用模组的兼容误报；其 jar 已重建。
  其键盘热键在第四批中改为事件驱动，见下一条。
- 第三批加固（2026-12-30）：聊天输入框反射仅接受唯一类型候选，`setAccessible` 或
  字段读取异常时返回 `null` 安全跳过；配置读取上限为 1 MiB，超出按无效配置处理且
  不会被热键覆盖。55 个产物已重建，32 个核心测试通过。
- 第四批（2026-12-30）：Forge 1.16.5/1.18.2 使用 `InputEvent.KeyInputEvent`，
  1.19.2/1.19.4/1.20.1 与全部 8 个 NeoForge 节点使用 `InputEvent.Key`；只处理
  `action == 1` 的按下事件，F8/F9/F10 和 Ctrl+数字插入在事件到达时立即执行，不再
  等下一 tick，也不受自动重复影响。13 个相关产物已重建。
- 第五批（2026-12-30）：Fabric 1.16.5–26.4.1 的 37 个节点也改为事件驱动：F8/F9/F10
  通过 `KeyMapping.consumeClick()` 累计点击，Ctrl+数字插入通过
  `ScreenKeyboardEvents.beforeKeyPress` 在当前屏幕处理按键前立即执行。26.1 起的
  Fabric API 聚合包不带 key-binding 模块，因此显式加入
  `fabric-key-binding-api-v1:1.1.8+9c919dacc9`。全部 41 个 Fabric 产物已重建。
  当时仍用 tick 轮询的只剩 Fabric 1.16.1–1.16.4（无 Screen API）与 Forge 1.12.2，
  BUG-07 只对 50/55 个产物关闭。
- 第六批（2026-12-30）：Fabric 1.16.1–1.16.4 注册独立的 `ChatScreenMixin`，在
  `ChatScreen.keyPressed(III)Z` 的 `HEAD` 调用插入逻辑（已核对发行 JAR 中目标被
  重映射为 `method_25404(III)Z`），F8–F10 统一由 `KeyMapping.consumeClick()` 处理；
  Forge 1.12.2 用 `InputEvent.KeyInputEvent`，读取 `Keyboard.getEventKeyState()`
  并忽略 `Keyboard.isRepeatEvent()`。41 个 Fabric jar 与 Forge 1.12.2 已重建。
  BUG-07 的 tick 轮询路径已在全部 55 个产物移除；真实键盘复测尚未完成。
- 发布卫生（2026-12-30）：六个 Forge 发行 JAR 均加入并实际检查到
  `LICENSE-LICENSE.txt`；NeoForge 开发运行目录改为
  `run/neoforge/<版本>/<client|server>`（旧的 `run/neoforge` 记录属于迁移前路径）。
  NeoForge 构建脚本重新配置并构建通过。9 个 Gradle Wrapper 均写入官方
  `distributionSha256Sum`（Gradle 9.5.0、9.9.1、5.6.4 各自的校验值）。
- Forge 的其余五个节点以及其余七个 NeoForge 节点：构建通过，尚未做对应客户端启动。
- 进入世界后的验证目前只有 Forge 1.20.1 的脚本化自动补尾发送。还没有用真实键盘
  事件逐项验证 Ctrl 插入、F8/F9/F10、重载配置；桌面输入授权请求曾超时，本轮没有
  重试 UI 自动化。

产物位置：

- `platforms/forge-1.12.2/build/libs/easyhomo-forge-1.12.2-0.1.0.jar`
- `platforms/forge-<version>/build/libs/easyhomo-forge-<version>-0.1.0.jar`
  （当前为 1.16.5、1.18.2、1.19.2、1.19.4、1.20.1）
- `platforms/fabric/versions/<version>-fabric/build/libs/easyhomo-fabric-0.1.0+<version>.jar`
  （当前为 41 个：1.16.1–1.16.5、1.17、1.17.1、1.18、1.18.1、1.18.2、1.19、
  1.19.1–1.19.4、1.20、1.20.1–1.20.6、1.21、1.21.1–1.21.11、26.1、26.1.1、
  26.1.2、26.2、26.3、26.4.1）
- `platforms/neoforge/versions/<version>-neoforge/build/libs/easyhomo-neoforge-0.1.0+<version>.jar`
  （当前为 1.20.4、1.20.6、1.21.1、1.21.4、1.21.8、1.21.11、26.1.2、26.3）

## 尚未完成

- 只有 Fabric 26.4.1、1.16.5、NeoForge 1.21.11 与 Forge 1.20.1 做了客户端启动冒烟；
  其余 51 个已验证构建产物还没有启动验证。进世界后发送消息只验证了 Forge 1.20.1
  的自动补尾（脚本打开 `ChatScreen`），另外 54 个产物没有进世界验证。
- 键位是固定键位，尚未绑定到原版 Controls 的可重绑定按键；还没有配置界面、聊天
  语气托盘、语气包或按键提示面板。
- Fabric 范围口径：`1.16` 初始版（无补丁号）已明确排除，不再作为待办；它的 Fabric
  API 0.13.1 还没有 `ClientTickEvents`，且已被 1.16.1–1.16.5 取代。当前 41 个节点
  覆盖 `1.16.1–1.16.5`、`1.17`、`1.17.1`、`1.18–1.21.11` 的全部稳定版本和
  `26.1–26.4.1`，1.16.5 仍支持。
- Forge 的现代世代目前按版本拆成独立 Gradle 工程（1.16.5–1.20.1），还没有合并成
  Stonecutter/多版本树；1.13–1.15.x、1.17.1、1.19.3 等版本仍未加入。
- NeoForge 1.20.2（20.2.93）仍缺失：它没有 ModDevGradle 2.0.152 所需的
  `neoform-moddev-bundle` 变体，需要另找旧版开发插件或独立构建树；当前 NeoForge
  已验证范围从 1.20.4 开始。

## 复现命令

```powershell
# 共享核心（Java 8 工具链，JUnit 5）
.\gradlew.bat :core:test

# Fabric（四十一个当前节点）
cd platforms\fabric
.\gradlew.bat :1.16.1-fabric:build :1.16.2-fabric:build :1.16.3-fabric:build :1.16.4-fabric:build :1.16.5-fabric:build :1.17-fabric:build :1.17.1-fabric:build :1.18-fabric:build :1.18.1-fabric:build :1.18.2-fabric:build :1.19-fabric:build :1.19.1-fabric:build :1.19.2-fabric:build :1.19.3-fabric:build :1.19.4-fabric:build :1.20-fabric:build :1.20.1-fabric:build :1.20.2-fabric:build :1.20.3-fabric:build :1.20.4-fabric:build :1.20.5-fabric:build :1.20.6-fabric:build :1.21-fabric:build :1.21.1-fabric:build :1.21.2-fabric:build :1.21.3-fabric:build :1.21.4-fabric:build :1.21.5-fabric:build :1.21.6-fabric:build :1.21.7-fabric:build :1.21.8-fabric:build :1.21.9-fabric:build :1.21.10-fabric:build :1.21.11-fabric:build :26.1-fabric:build :26.1.1-fabric:build :26.1.2-fabric:build :26.2-fabric:build :26.3-fabric:build :26.4-fabric:build :26.4.1-fabric:build

# 现代 Forge
cd platforms\forge-1.20.1
.\gradlew.bat build

# Forge 1.16.5 / 1.18.2 / 1.19.2 / 1.19.4：各自进入目录运行
cd platforms\forge-1.16.5
.\gradlew.bat build
cd ..\forge-1.18.2
.\gradlew.bat build
cd ..\forge-1.19.2
.\gradlew.bat build
cd ..\forge-1.19.4
.\gradlew.bat build

# Forge 1.12.2：Gradle 5.6.4 必须以 JDK 8 运行
cd platforms\forge-1.12.2
$env:JAVA_HOME = '<JDK 8 根目录>'
.\gradlew.bat build

# NeoForge（八个当前节点）
cd platforms\neoforge
.\gradlew.bat :1.20.4-neoforge:build :1.20.6-neoforge:build :1.21.1-neoforge:build :1.21.4-neoforge:build :1.21.8-neoforge:build :1.21.11-neoforge:build :26.1.2-neoforge:build :26.3-neoforge:build --configuration-cache
```

## 构建环境备注

- 26.1 前的 Fabric 节点使用 remapping Loom，26.1 起使用无混淆 Loom；Fabric 树通过
  `loom-back-compat` 切换。低于 1.20.5 的节点把 Loom 的“运行时 Java 兼容版本”
  设为 8，避免新版 Loom 在 JDK 25 上试图把原版 LWJGL（1.16.x/1.18 的 3.2.2 或
  1.19.2/1.20.1 的 3.3.1）升级到 3.3.2 并依赖其被镜像配置移除的专用 Maven
  Central 仓库。这只影响构建时选哪个 LWJGL 依赖，不改变产物的 Java 字节码目标。
- Fabric 树已重新启用 Gradle 配置缓存；四十一个节点的配置可复用，完整重建从半小时
  级降到约半分钟级（依赖已缓存的前提下）。
- Fabric 1.19.3 起使用 `ClientSendMessageEvents.MODIFY_CHAT`，更早的
  1.16.1–1.19.2 注册 `LegacyChatMixin`（1.19.1/1.19.2 命中 `chatSigned`）。
  输入 API 在 1.21.9 改为 `InputConstants.isKeyDown(Window, int)`；26.1.x 仍用
  这一形式与字段 `client.screen`；26.2 改为 `client.gui.screen()` 但仍用
  `isKeyDown(Window, int)`；到 26.3 才变为 `isKeyDown(int)`。26.1 起显示反馈走
  `sendOverlayMessage`。
- 四十一节点全量 Stonecutter 配置在本机耗时超过半小时并两次被工具运行器外部终止。
  最终验证时临时只保留待构建批次与 `vcsVersion` 节点，分组完成全部 41 个 jar 后
  恢复完整配置。因此 41 个节点都经真实编译与打包，但没有一次用完整 41 节点配置
  跑完整条命令；CI 需要更宽时间预算或分片。
- NeoForge 版本树需要三档 API 分支：旧 `TickEvent.ClientTickEvent` 只用于 1.20.4，
  从 1.20.6 起改用 `ClientTickEvent.Post`；输入窗口 API 在 1.21.11 更新为
  `InputConstants.isKeyDown(Window, int)`，到 26.3 又变为 `isKeyDown(int)` 和
  `client.gui.screen()`。26.1.2 是单独的过渡档（新 tick、新输入、旧 `client.screen`）。
- ForgeGradle 7 的 renamer 也覆盖 1.16.5–1.19.4。1.16.5 使用旧 MCP 包名
  （`gui.screen.ChatScreen`、`TextFieldWidget`、`StringTextComponent`）和
  `InputMappings.isKeyDown`；1.18.2 使用 `InputConstants.isKeyDown(long, int)` 与
  `TextComponent`，因为该代还没有 `Component.literal`。
- Forge 1.19.2 需要 Mixin annotation processor 0.8.5，并在 jar 清单写
  `MixinConfigs`。Forge renamer 的 refmap DSL 是 `refMap.set(...)`，不能沿用旧文档
  里的 `refMap ...` 方法调用。
- `platforms/neoforge` 用 NeoForged 的 CloudFront 完整镜像
  `https://neoforged.forgecdn.net/releases/` 取代不可达的 origin Maven；CDN 与官方
  Releases 路径对应。
- ModDevGradle 的 NeoForm Runtime 不经过 Gradle 仓库解析，某些 NeoForge 1.20.4
  缺失的传递依赖会直接尝试 origin Maven。本次本机验证把 Gradle 缓存里已有的
  j2objc 1.3、commons-io 2.11.0、Gson 2.10、error_prone_annotations 2.11.0、
  Guava 31.1-jre、mergetool 2.0.0:api、checker-qual 3.12.0 补到
  NFRT 的 artifact 缓存后才完成重编译。这是一个应在上游构建脚本/缓存预热阶段
  解决的可复现性问题，尤其是网络受限环境；不能把它藏成“首次构建开箱即用”。
- 本次本机 Gradle 全局配置把 `org.gradle.java.home` 固定为 JDK 25；Forge 1.12.2
  验证时临时隐藏了该用户级配置，并在完成后恢复。仓库本身的命令只要求调用方给
  Gradle 5.6.4 使用 JDK 8。
