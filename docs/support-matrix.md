# 支持矩阵

最后更新：2026-12-28。

这里的 **已通过** 只表示：真实加载器工具链完成编译和打包，并检查了产物中的共享核心
类和加载器元数据。它不等于已经进入游戏验证，更不等于整个 1.12–26 范围都已完成。

## 已通过的锚点

| 加载器 | Minecraft | 加载器版本 | 构建工具链 | 产物 Java 字节码 | 结果 |
| --- | --- | --- | --- | --- | --- |
| Fabric | 1.16.5 | Fabric Loader 0.16.14 | Loom 1.19.7 / Gradle 9.9.1 | 52（Java 8） | 通过 |
| Fabric | 26.4.1 | Fabric Loader 0.20.1 | Loom 1.19.7 无混淆模式 / Gradle 9.9.1 | 69（Java 25） | 通过 |
| Forge | 1.12.2 | Forge 14.23.5.2864 | ForgeGradle 3 / Gradle 5.6.4 / JDK 8 | 52（Java 8） | 通过 |
| Forge | 1.20.1 | Forge 47.4.32 | ForgeGradle 7 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 1.20.4 | NeoForge 20.4.253 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 17 工具链 | 61（Java 17） | 通过 |
| NeoForge | 26.3 | NeoForge 26.3.0.119 | ModDevGradle 2.0.152 / Gradle 9.9.1 / JDK 25 工具链 | 69（Java 25） | 通过 |

六个产物都包含 `org/easyhomo/core/` 下的 7 个类，包括 `ToneComposer` 与
`ToneSettings`；对应的加载器入口类也在包内。核心测试为 15 个，全部通过。

产物位置：

- `platforms/forge-1.12.2/build/libs/easyhomo-forge-1.12.2-0.1.0.jar`
- `platforms/forge-1.20.1/build/libs/easyhomo-0.1.0.jar`
- `platforms/fabric/versions/1.16.5-fabric/build/libs/easyhomo-fabric-0.1.0+1.16.5.jar`
- `platforms/fabric/versions/26.4.1-fabric/build/libs/easyhomo-fabric-0.1.0+26.4.1.jar`
- `platforms/neoforge/versions/1.20.4-neoforge/build/libs/easyhomo-neoforge-0.1.0+1.20.4.jar`
- `platforms/neoforge/versions/26.3-neoforge/build/libs/easyhomo-neoforge-0.1.0+26.3.jar`

## 尚未完成

- 六个锚点都还没有做游戏内启动和“进世界发送消息”的冒烟测试。
- 加载器入口目前只打印一行核心就绪日志，不包含按键、聊天发送拦截、配置界面或语气托盘。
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
