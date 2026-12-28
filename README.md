# EasyHomo

> 正在重建，当前还没有可玩的聊天功能。下面记录的是已经验证的基础工程，而不是
> 已经完成的产品。

EasyHomo 的长期目标是一个客户端侧的“句尾语气层”：在聊天框里快捷插入括号，
选中当前语气后自动追加到普通发言末尾，并用一个总开关随时全部关掉。它面向
多加载器、多 Minecraft 版本，所有版本共享同一个不依赖 Minecraft 的核心。

## 目标范围

| 加载器 | 范围 |
| --- | --- |
| Fabric | 1.16.x 至 26.x |
| Forge | 1.12.2 至 1.20.1 |
| NeoForge | 上游有稳定版的 1.20.x 至 26.x |

每个支持目标都发布独立构建产物；不会声称一个 jar 能跨所有版本运行。支持状态只看
[验证矩阵](docs/support-matrix.md) 中实际通过构建和后续冒烟测试的格子。

## 仓库结构

- `core/`：纯 Java 8 核心。语气预设、配置状态、自动补尾与光标插入规则都在这里，
  单元测试不启动 Minecraft。
- `platforms/fabric/`：Fabric 多版本树，用 Stonecutter 管理版本节点，用
  `loom-back-compat` 兼容 26.1 前后的两代 Loom。
- `platforms/forge-1.12.2/`：旧 ForgeGradle 3 + Java 8 构建，保留为独立旧世代。
- `platforms/forge-1.20.1/`：ForgeGradle 7 + Java 17 工具链的现代 Forge 锚点。
- `platforms/neoforge/`：NeoForge 多版本树，使用 ModDevGradle 和 Stonecutter。
- `docs/`：架构约束与真实支持矩阵。

原 1.21.1 Fabric 原型已保存在 Git 标签 `prototype-baseline`，工作树不再以它为基础
继续打补丁。

## 验证核心

需要 Java 21 运行 Gradle；核心本身用 Java 8 工具链编译。

```powershell
.\gradlew.bat :core:test
```

各平台需要分别进入对应目录构建，具体命令和结果见
[验证矩阵](docs/support-matrix.md)。Fabric 26.4.1 使用 Java 25；Forge 1.12.2 的
Gradle 5.6.4 必须运行在 Java 8 上。

## 当前边界

- 还没有键盘、聊天发送事件或 UI 适配器；各加载器入口目前只验证核心能被编译并打进
  真实模组包。
- 尚未做游戏内冒烟测试，因此不能称为“已支持某版本”。
- 支持矩阵、CI 与发布流程是后续工作；不接受只在单个版本上编译通过就宣称全矩阵
  兼容。
