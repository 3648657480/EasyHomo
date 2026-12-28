# 支持矩阵

最后更新：2026-12-28（第二轮：首个玩法闭环）。

这里的 **构建通过** 只表示：真实加载器工具链完成编译和打包，并检查了产物中的共享
核心类、加载器入口和元数据。游戏内验证单独记录；两者都不等于整个 1.12–26 范围
都已完成。

## 已通过的锚点

| 加载器 | Minecraft | 加载器版本 | 构建工具链 | 产物 Java 字节码 | 结果 |
| --- | --- | --- | --- | --- | --- |
| Fabric | 1.16.5 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 26.4.1 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Forge | 1.12.2 | Forge 14.23.5.2864 | ForgeGradle 3 / Gradle 5.6.4 / JDK 8 | 52（Java 8） | 通过 |
| Forge | 1.20.1 | Forge 47.4.32 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 1.20.4 | NeoForge 20.4.253 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 26.3 | NeoForge 26.3.0.119 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 25 工具链 | 69（Java 25） | 通过 |

六个产物都包含 `org/easyhomo/core/` 下的 10 个类，包括 `ToneComposer`、
`ToneSession` 与配置存储类；对应的加载器入口类也在包内。核心测试为 23 个，全部通过。

## 第一版玩法闭环

六个锚点都已接入同一份会话状态和规则，实现：

- 聊天框内 `Ctrl+1`–`Ctrl+7` 在光标位置插入默认语气；`8`、`9`、`0` 对应第
  8–10 个自定义预设槽位。
- `F9` 开启自动补尾后，在发送普通聊天消息前追加当前语气；`F8` 总开关关闭所有
  插入和自动补尾；`F10` 循环切换当前语气。
- 热键变化使用物品栏上方的状态文字反馈；状态写入各游戏目录的
  `config/easyhomo.properties`，重新进入游戏后仍保留。
- Fabric 26.4.1 通过 `ClientSendMessageEvents.MODIFY_CHAT` 处理发送；Fabric 1.16.5
  通过只在该版本产物里启用的 `LegacyChatMixin` 修改 `LocalPlayer.chat` 的参数；
  Forge/NeoForge 各用自己的 `ClientChatEvent`。
- 6 个锚点都重新完成玩法代码编译和打包：Fabric 产物各含 2 个入口/适配类，
  Forge 与 NeoForge 产物各含 1 个入口类；共享核心均为 10 个类。

## 游戏内验证

- Fabric 26.4.1：Fabric Loader 0.20.1 在真实开发客户端中识别并加载
  `easyhomo 0.1.0+26.4.1`，窗口、渲染和设备初始化、资源管理器重载完成，无本模组
  启动异常。日志里的 401 是离线开发账号的 Realms/用户属性请求失败，与本模组无关。
- Fabric 1.16.5：首次启动发现旧 Fabric API 的 mod id 是 `fabric` 而不是
  `fabric-api`；产物按版本生成正确的依赖声明后，Loader 0.16.14 加载了
  `easyhomo 0.1.0+1.16.5` 与 50 个模组，Mixin 子系统启动，窗口、声音和资源重载
  完成，无本模组启动异常。`LegacyChatMixin` 的目标 `LocalPlayer` 通常进世界才加载，
  所以这里的启动成功还不能证明该注入实际执行。
- Forge 1.20.1、Forge 1.12.2、NeoForge 1.20.4、NeoForge 26.3：构建通过，尚未做
  对应客户端启动。
- 还没有在进入单人/多人世界后，用真实键盘事件逐项验证插入、发送、切换语气和
  重载配置；在完成这项前，第一版玩法仍属于“代码已接通、未逐版本实机验收”。

产物位置：

- `platforms/forge-1.12.2/build/libs/easyhomo-forge-1.12.2-0.1.0.jar`
- `platforms/forge-1.20.1/build/libs/easyhomo-0.1.0.jar`
- `platforms/fabric/versions/1.16.5-fabric/build/libs/easyhomo-fabric-0.1.0+1.16.5.jar`
- `platforms/fabric/versions/26.4.1-fabric/build/libs/easyhomo-fabric-0.1.0+26.4.1.jar`
- `platforms/neoforge/versions/1.20.4-neoforge/build/libs/easyhomo-neoforge-0.1.0+1.20.4.jar`
- `platforms/neoforge/versions/26.3-neoforge/build/libs/easyhomo-neoforge-0.1.0+26.3.jar`

## 尚未完成

- 只有 Fabric 26.4.1 与 1.16.5 做了客户端启动冒烟；四个 Forge/NeoForge 锚点还
  没有启动验证，也没有任何锚点完成“进世界发送消息”的交互验收。自动桌面输入
  请求超时，所以本次没有用 UI 自动化进入世界。
- 键位是固定键位，尚未绑定到原版 Controls 的可重绑定按键；还没有配置界面、聊天
  语气托盘、语气包或按键提示面板。
- 目标范围中的中间版本（例如 1.18.2、1.19.2、1.21.1、1.21.4、1.21.8、1.21.11、
  26.1 等）还没有加入各自的构建节点，不能算已支持。
- Forge 1.13–1.16.5 的旧世代、NeoForge 1.20.2/1.20.6/1.21.x 等填充版本尚未实施。

## 复现命令

```powershell
# 共享核心（Java 8 工具链，JUnit 5）
.\gradlew.bat :core:test

# Fabric 两个锚点
cd platforms\fabric
.\gradlew.bat :1.16.5-fabric:build :26.4.1-fabric:build --no-configuration-cache

# 现代 Forge
cd platforms\forge-1.20.1
.\gradlew.bat build

# Forge 1.12.2：Gradle 5.6.4 必须以 JDK 8 运行
cd platforms\forge-1.12.2
$env:JAVA_HOME = '<JDK 8 根目录>'
.\gradlew.bat build

# NeoForge 两个锚点
cd platforms\neoforge
.\gradlew.bat :1.20.4-neoforge:build :26.3-neoforge:build --no-configuration-cache
```

## 构建环境备注

- 26.1 前的 Fabric 节点使用 remapping Loom，26.1 起使用无混淆 Loom；Fabric 树通过
  `loom-back-compat` 切换。低于 1.19.2 的节点把 Loom 的“运行时 Java 兼容版本”
  设为 8，避免新版 Loom 在 JDK 25 上试图把 LWJGL 3.2.2 升到 3.3.2 并依赖其被
  镜像配置移除的专用 Maven Central 仓库。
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
