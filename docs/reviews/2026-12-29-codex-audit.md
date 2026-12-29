# EasyHomo 全仓库 Bug 审计报告

**审计提交** `f99391a2618043660331ed921c4df95cd370d18b`
**审计目录** `D:\EasyHomo\EasyHomo`
**审计方式** 只读源码审查、已有发行 JAR 检查、Minecraft 映射与字节码比对、加载器缓存源码分析。

已核实 HEAD，审计前后跟踪文件均与 HEAD 一致。**没有修改任何文件，没有执行构建、测试或启动游戏。**

## 一、结论摘要

刚刚修复的 `ChatScreen.input` 生产映射崩溃问题，**修复方向正确，全部 54 个现有发行产物都已经包含按字段类型查找的实现**。

但本次审计又发现了几个实际影响使用的问题，其中包括一个与上次非常相似的、开发环境能够掩盖的生产映射错误。

| 优先级 | 问题 | 严重程度 | 状态 |
|---|---|---|---|
| P0 | Fabric 1.19、1.19.1 声明了错误的 Fabric API 依赖 ID | High | 已确认 |
| P0 | Fabric 1.19 发行包 Mixin 注入错误的 `chat` 重载 | High | 已确认 |
| P0 | 光标中间插入后留下错误选区，继续打字会删除后半段 | High | 已确认 |
| P0 | 配置损坏或版本不兼容后，按热键会覆盖原始配置 | High | 已确认 |
| P0 | 自定义预设允许非法聊天字符，可能导致服务器断开连接 | High | 已确认 |
| P1 | 1.19.x 聊天预览与修改后的签名消息不一致 | High | 条件性风险，有明确调用链证据 |
| P1 | Ctrl、Alt、数字键的边沿检测存在误触发 | Medium | 已确认 |
| P1 | Tick 轮询可能漏掉短按或在插入之前发送消息 | Medium | 已确认设计缺陷 |
| P1 | 配置编解码不能无损往返 | Medium | 已确认 |
| P1 | 多实例保存使用同一个临时文件 | Medium | 已确认 |
| P1 | Forge 1.16.5 客户端模组可能产生错误的服务器兼容提示 | Medium | 已确认 |
| P2 | Unicode、无效当前预设、状态反馈、构建与发布等问题 | Low–Medium | 见下文 |

没有发现已经证实的 Critical 级问题。不过，**目前不建议直接把这 54 个产物全部作为正式兼容版本发布**。

---

# 二、已确认的 Bug

## BUG-01　Fabric 1.19 和 1.19.1 使用了错误的依赖 ID

**严重程度：High**

**位置**

- `platforms/fabric/build.fabric.gradle.kts:74`
- `platforms/fabric/src/main/resources/fabric.mod.json:18-22`
- `platforms/fabric/stonecutter.properties.toml:93-104`

当前代码：

```kotlin
put("api_id", if (sc.current.parsed < "1.19") "fabric" else "fabric-api")
```

这个版本分界点是错误的。

我直接读取了本地 Gradle 缓存中对应 Fabric API 依赖的 `fabric.mod.json`，并与实际构建出来的 EasyHomo JAR 对照。

| Minecraft | 项目使用的 Fabric API | 实际 ID | EasyHomo 要求 | 结果 |
|---|---|---|---|---|
| 1.16.5 | 0.42.0+1.16 | `fabric` | `fabric` | 正确 |
| 1.18.2 | 0.77.0+1.18.2 | `fabric-api`，提供 `fabric` 别名 | `fabric` | 正确 |
| 1.19 | 0.58.0+1.19 | `fabric` | `fabric-api` | **错误** |
| 1.19.1 | 0.58.5+1.19.1 | `fabric` | `fabric-api` | **错误** |
| 1.19.2 | 0.77.0+1.19.2 | `fabric-api`，提供 `fabric` 别名 | `fabric-api` | 正确 |

还检查了 1.19 和 1.19.1 对应的 Fabric API 依赖模块，没有发现提供 `fabric-api` 别名的模块。

**用户场景**

玩家安装 EasyHomo 1.19 和项目指定版本的 Fabric API。虽然两个 JAR 都存在，Fabric Loader 仍然无法满足 EasyHomo 声明的必需依赖，可能直接拒绝启动。

该问题发生在模组初始化之前，Java 编译和 JAR 打包均可以正常通过。

Fabric 的必需依赖由 Loader 根据模组 ID 和版本解析，参见 [Fabric 官方元数据文档](https://docs.fabricmc.net/develop/loader/fabric-mod-json)。

**修复**

针对当前依赖矩阵，至少应改成：

```kotlin
put(
    "api_id",
    if (sc.current.parsed < "1.19.2") "fabric" else "fabric-api"
)
```

更稳妥的是在 `stonecutter.properties.toml` 中显式记录每个节点的 API ID，并增加构建验证，检查实际依赖的 `id` 与 `provides` 是否满足最终 JAR 的 `depends`。

---

## BUG-02　Fabric 1.19 发行包注入了错误的 `chat` 重载

**严重程度：High**

**这是本次最重要的新生产映射问题。**

**位置**

- `platforms/fabric/src/main/java/org/easyhomo/fabric/mixin/LegacyChatMixin.java:15-25`
- `platforms/fabric/build.fabric.gradle.kts:75-79`
- `docs/support-matrix.md:82-85,204-205`

当前实现：

```java
@ModifyVariable(
    method = "chat",
    at = @At("HEAD"),
    argsOnly = true,
    require = 0
)
```

另一个注入目标是 `chatSigned`。

### 实际字节码证据

我检查了 Fabric 1.19 的 named、intermediary Minecraft JAR，以及当前 EasyHomo 发行 JAR。

Minecraft 1.19 的 `LocalPlayer` 有两个同名重载：

| 开发映射 | 生产 intermediary |
|---|---|
| `chat(String)` | `method_3142(String)` |
| `chat(String, Component)` | `method_44096(String, class_2561)` |

实际的 `ChatScreen.handleChatInput` 调用的是：

```text
class_746.method_44096(
    String,
    class_2561
)
```

但 EasyHomo 1.19 发行 JAR 的 `LegacyChatMixin.class` 中，两个目标名称实际为：

```text
method_3142
chatSigned
```

**没有 `method_44096`。**

也就是说，生产重映射选择了单参数重载，而正常聊天框发送直接走双参数重载。

### 各版本检查结果

| 版本 | 实际发送目标 | 当前发行包目标 | 结果 |
|---|---|---|---|
| 1.16.1–1.18.2 | `method_3142` | `method_3142` | 匹配 |
| 1.19 | `method_44096` | `method_3142` | **不匹配** |
| 1.19.1 | `method_44096` | `method_44096` | 匹配 |
| 1.19.2 | `method_44096` | `method_44096` | 匹配 |

**用户场景**

修复 BUG-01 后，1.19 玩家能够启动游戏，F9 也能显示自动补尾已开启，但正常在聊天框发送消息时不会追加语气。

`require = 0` 还会让这种错误不容易暴露。

**修复**

使用 Stonecutter 按实际版本生成唯一、带完整描述符的目标。

```java
// 1.16.1–1.18.2
method = "chat(Ljava/lang/String;)V"
```

```java
// 1.19
method = "chat(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)V"
```

```java
// 1.19.1–1.19.2
method = "chatSigned(Ljava/lang/String;Lnet/minecraft/network/chat/Component;)V"
```

每个节点只保留适用的注入，并设置 `require = 1`。

另外，`LegacyChatMixin.java:21` 声称 1.19.2 才引入相关改变，与实际 1.19.1 字节码不符，应同步修正。

---

## BUG-03　中间插入语气后，继续输入会覆盖原来的右侧文本

**严重程度：High**

**位置**

| 平台 | 文件与行号 |
|---|---|
| Fabric | `platforms/fabric/src/main/java/org/easyhomo/fabric/EasyHomoFabric.java:131-138` |
| NeoForge | `platforms/neoforge/src/main/java/org/easyhomo/neoforge/EasyHomoNeoForge.java:142-149` |
| Forge 1.16.5 | `platforms/forge-1.16.5/src/main/java/org/easyhomo/forge/EasyHomoForge.java:118-125` |
| Forge 1.18.2 | `platforms/forge-1.18.2/src/main/java/org/easyhomo/forge/EasyHomoForge.java:99-106` |
| Forge 1.19.2 | `platforms/forge-1.19.2/src/main/java/org/easyhomo/forge/EasyHomoForge.java:101-108` |
| Forge 1.19.4、1.20.1 | 各自 `src/main/java/org/easyhomo/forge/EasyHomoForge.java:100-107` |

现有实现：

```java
input.setValue(result.getText());
input.setCursorPosition(result.getCursor());
```

Minecraft 输入框存在两个独立的位置：

- `cursorPos`，光标位置。
- `highlightPos`，选区另一端。

`setValue()` 将两者移动到末尾，而 `setCursorPosition()` 仅移动光标。

我检查了全部 40 个 Fabric 节点的 `EditBox` 字节码、8 个 NeoForge 节点的游戏源码，以及现代 Forge 对应源码，均存在这个行为。

例如 NeoForge 1.21.1 的原版 `EditBox.java:91-102,246-249`，以及 Forge 1.20.1 的 SRG 源码 `EditBox.java:93-103,241-243`。

**复现**

原文：

```text
你好|世界
```

按 Ctrl+2 后，期望：

```text
你好（悲）|世界
```

实际内部状态：

```text
你好（悲）[世界]
```

此时输入 `啊`，可能变成：

```text
你好（悲）啊
```

原有的 `世界` 被删除。

同时，`setValue()` 触发输入监听器时光标还在末尾，命令建议也可能依据错误的位置更新。

**Forge 1.12.2 是例外。** 我检查了它的 `GuiTextField.func_146190_e`，该实现会继续调用更新选区的方法，所以不能把此问题直接套到 1.12.2。

**修复**

优先使用对应版本原生的、能够同步更新光标与选区的移动 API。

例如支持该签名的版本：

```java
input.setValue(result.getText());
input.moveCursorTo(result.getCursor(), false);
```

其他版本显式同步两端：

```java
input.setValue(result.getText());
input.setCursorPosition(result.getCursor());
input.setHighlightPos(result.getCursor());
```

不同版本需要分别确认方法可见性和签名。

如果改用原生 `insertText()`，还应保留核心现有的超长拒绝规则，并明确已有选区是否允许被替换。

---

## BUG-04　配置解析失败后，下一次热键操作会覆盖原始配置

**严重程度：High**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:37-81`
- `core/src/main/java/org/easyhomo/core/ToneConfigStore.java:18-34,37-50`
- `core/src/main/java/org/easyhomo/core/ToneSession.java:17-20,26-49,65-70`

目前以下情况全部返回 `ToneSettings.defaults()`：

- 文件格式版本不认识。
- 配置内容损坏。
- 布尔字段错误。
- 预设数量错误。
- 部分预设缺失。
- 重复 ID。
- 文件读取异常。

`ToneSession` 无法区分新安装、正常默认配置和加载失败。

任何一次 F8、F9、F10 随后都会保存当前状态。

**用户场景**

用户手写了 20 个自定义预设，将其中一个布尔值误写成：

```properties
autoAppend=ture
```

启动后：

1. 解析失败。
2. 恢复默认 7 个预设。
3. 玩家按 F9。
4. 原始 20 个预设被默认配置覆盖。

另一个严重场景是未来高版本配置被旧版模组打开，旧版不认识格式，随后永久覆盖新版数据。

**修复**

让加载结果保留状态：

```java
enum LoadStatus {
    SUCCESS,
    MISSING,
    INVALID,
    UNSUPPORTED_VERSION,
    IO_ERROR
}
```

只有 `MISSING` 可以直接初始化默认文件。

其余失败应保留原文件，允许内存恢复，明确提示用户。需要写回时，先可靠备份原始文件，或者要求显式恢复配置。

`ToneConfigCodec.decode()` 的默认回退可以保留，但不能让存储层丢掉失败原因。

---

## BUG-05　自定义预设可包含非法聊天字符，导致服务器踢出玩家

**严重程度：High**

**位置**

- `core/src/main/java/org/easyhomo/core/TonePreset.java:13-24`
- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:98-143`
- `core/src/main/java/org/easyhomo/core/ToneComposer.java:45-52,55-69`
- `core/src/test/java/org/easyhomo/core/ToneConfigAndSessionTest.java:22-33`

预设文本当前只检查非空。

编解码器甚至支持将 `\n` 和 `\r` 还原为真实换行符，测试也明确构造了包含换行符的预设。

例如：

```properties
preset.1.text=（悲）\n（雾）
```

当自动补尾开启，发送普通消息时，换行符直接进入发送内容。

Minecraft 对聊天字符存在限制。已检查的 NeoForge 1.21.1 游戏源码中：

- `StringUtil.java:62-64` 拒绝 `§`、低于空格的控制字符及 DEL。
- `ServerGamePacketListenerImpl.java:1374-1377,1397-1402` 在检测到非法字符时执行断开连接。
- `ClientPacketListener.java:2422-2430` 在构造发送数据之前接收模组修改后的文本。

**用户场景**

玩家希望添加彩色语气，填写 `§c（悲）`，或者使用多行语气，随后每次开启 F9 发送聊天都可能被踢出服务器。

手动插入同样有问题，因为适配器使用 `setValue()`，绕过了原生 `insertText()` 的部分字符过滤。

**修复**

在核心定义明确的聊天文本校验规则，并在预设生效之前验证。

至少拒绝：

```java
c == '\u00A7' || c < ' ' || c == '\u007F'
```

同时拒绝未配对的 UTF-16 代理项。

建议返回明确的 `INVALID_PRESET` 状态，保留原消息并显示错误原因。不要让一个非法预设触发整份配置被覆盖。

---

## BUG-06　Ctrl 和 Alt 的状态变化会被误判为新的数字键按下

**严重程度：Medium**

**位置**

- Fabric `EasyHomoFabric.java:110-140`
- NeoForge `EasyHomoNeoForge.java:120-151`
- Forge 1.12.2 `EasyHomoForgeLegacy.java:86-116`
- Forge 1.16.5 `EasyHomoForge.java:97-127`
- Forge 1.18.2 `EasyHomoForge.java:78-108`
- Forge 1.19.2 `EasyHomoForge.java:80-110`
- Forge 1.19.4、1.20.1 `EasyHomoForge.java:79-109`

各适配器均采用类似逻辑：

```java
if (!(screen instanceof ChatScreen)
        || !control
        || alt
        || !settings.isEnabled()) {
    previousInsertKeys[i] = false;
    return;
}
```

这会丢失数字键的真实物理状态。

**已确认的错误场景**

| 操作顺序 | 当前行为 |
|---|---|
| 先按住 1，再按 Ctrl | 插入语气 |
| Ctrl+1 已插入，保持 1 不放，松开再按 Ctrl | 再次插入 |
| Ctrl+Alt+1 保持，先松开 Alt | 意外插入 |
| 保持 Ctrl+1，关闭再重新打开总开关 | 可能再次插入 |
| 保持 Ctrl+1 进入聊天框 | 可能立即插入 |

尤其是 Ctrl+Alt 对使用 AltGr 的键盘布局有影响。

**修复**

独立记录数字键的物理边沿，之后再判断当前是否允许执行动作。

```java
boolean down = isKeyDown(INSERT_KEYS[i]);
boolean rising = down && !previousInsertKeys[i];
previousInsertKeys[i] = down;

if (rising && allowed && i < presets.size()) {
    // 插入
}
```

不能在每次组合条件不满足时，把所有数字键视为已经松开。

另外，输入框为 `null` 的提前返回路径也需要同步处理按键历史。

---

## BUG-07　Tick 轮询可能漏掉热键，或者消息先于插入发出

**严重程度：Medium**

**位置**

- Fabric `EasyHomoFabric.java:75,81-84,86-140`
- NeoForge `EasyHomoNeoForge.java:79-151`
- Forge 1.12.2 `EasyHomoForgeLegacy.java:53-116`
- Forge 1.16.5 `EasyHomoForge.java:65-127`
- Forge 1.18.2 `EasyHomoForge.java:46-108`
- Forge 1.19.2 `EasyHomoForge.java:48-110`
- Forge 1.19.4、1.20.1 `EasyHomoForge.java:47-109`

当前所有操作依靠客户端 Tick 结束时读取键盘状态。

轮询只能观察采样时刻的状态，无法获取两个采样点之间已经完成的按下与松开。

**用户场景**

- 快速点击 F9，自动补尾没有切换。
- 快速按 Ctrl+2 再按 Enter，聊天界面先处理发送并关闭，下一次 Tick 已经找不到聊天框。
- 客户端卡顿期间连续切换多次热键，最终只识别一次。

是否容易复现取决于客户端运行速度和输入时机，但漏采样路径由当前实现直接决定。

**修复**

- F8、F9、F10 使用按键事件或能累计点击次数的 KeyMapping。
- Ctrl+数字使用聊天界面的按键回调，在界面处理该输入时完成插入。
- 保留平台差异层，核心继续负责文本变换。
- 使用按下事件，明确忽略自动重复事件。
- 旧版 Forge 使用对应 GUI 输入事件或适当的屏幕注入。

---

## BUG-08　配置编解码会丢失值尾部的空格和制表符

**严重程度：Medium**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:43-53,94-116`
- `core/src/main/java/org/easyhomo/core/TonePreset.java:13-24`

问题代码：

```java
String line = raw.trim();
```

在分离键和值之前，对整行执行了 `trim()`。

例如：

```properties
preset.0.text=（喜）
```

用户希望结尾保留一个空格，但读取后会变成：

```text
（喜）
```

更严重的是，纯空格预设会变成空字符串，引发整份配置回退，并可能接着触发 BUG-04。

ID 和 label 同样受影响。

**修复**

仅对键名、空行判断和注释判断进行规范化，保留等号后原始内容。

```java
String trimmed = raw.trim();

if (trimmed.isEmpty() || trimmed.startsWith("#")) {
    continue;
}

int separator = raw.indexOf('=');
String key = raw.substring(0, separator).trim();
String value = unescape(raw.substring(separator + 1));
```

同时增加包含前导空格、尾随空格、Tab 的往返测试。

---

## BUG-09　多个客户端实例保存配置时会争用同一个 `.tmp` 文件

**严重程度：Medium**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneConfigStore.java:40-50`
- `core/src/main/java/org/easyhomo/core/ToneSession.java:22-58`

临时文件名固定：

```java
Path temp = file.resolveSibling(
    file.getFileName().toString() + ".tmp"
);
```

`ToneSession` 的 `synchronized` 能保护单个会话对象，无法保护两个独立会话或两个游戏进程。

**用户场景**

玩家共用游戏目录，同时启动两个实例：

1. 实例 A 写入临时文件。
2. 实例 B 覆盖同一个临时文件。
3. A 将 B 的内容移动到正式配置。
4. B 再移动时可能出现 `NoSuchFileException`。

即使没有临时文件竞争，也存在后保存实例使用旧快照覆盖前一个实例修改的问题。

**修复**

使用同目录唯一临时文件：

```java
Path temp = Files.createTempFile(
    parent, "easyhomo-", ".tmp"
);
```

在 `finally` 中清理未移动的临时文件。

若支持多个实例共享配置，还应增加文件锁或版本冲突检测，并在修改前重新读取有效配置。仅改成唯一临时文件无法解决旧快照覆盖。

---

## BUG-10　Forge 1.16.5 会错误判断服务器缺少客户端模组

**严重程度：Medium**

**位置**

- `platforms/forge-1.16.5/src/main/java/org/easyhomo/forge/EasyHomoForge.java:55-59`
- `platforms/forge-1.16.5/src/main/resources/META-INF/mods.toml:1-11`

该版本使用：

```toml
clientSideOnly=true
```

但检查 Forge 36.2.42 的加载器实现后，没有发现该代读取此字段的对应逻辑。

另外，缓存中的 Forge 1.16.5 源码明确显示：

- `ModContainer.java:59-61` 默认按版本相等执行 `DISPLAYTEST`。
- `ClientHooks.java:76-86,103-117` 根据服务器模组列表计算兼容状态。
- `ExtensionPoint.java:47-53` 给出了客户端专用模组需要注册的扩展点。

当前入口没有注册该扩展点。

**用户场景**

玩家只在客户端安装 EasyHomo，服务器没有安装。服务器列表可能显示模组不兼容的提示。

这个结论针对服务器列表显示，**没有证据断言一定会阻止连接**。

**修复**

为 Forge 1.16.5 单独注册客户端专用的 `ExtensionPoint.DISPLAYTEST`，并将客户端初始化限制到客户端物理侧。

现代 Forge 已检查到相关 `clientSideOnly` 支持，不能机械套用同一修复。

---

## BUG-11　主菜单按热键会静默修改并保存配置

**严重程度：Medium**

**位置**

以 Fabric 为例：

- `EasyHomoFabric.java:81-107,186-195`

其他平台对应：

- NeoForge `EasyHomoNeoForge.java:91-117,197-207`
- Forge 1.12.2 `EasyHomoForgeLegacy.java:62-83,144-150`
- Forge 1.16.5 `EasyHomoForge.java:73-94,159-165`
- Forge 1.18.2 `EasyHomoForge.java:54-76,140-146`
- Forge 1.19.2 `EasyHomoForge.java:56-77,142-148`
- Forge 1.19.4、1.20.1 `EasyHomoForge.java:55-76,141-147`

适配器没有在热键处理前检查 `client.player`。

只有显示状态时才检查：

```java
if (client.player == null) {
    return;
}
```

此时配置已经完成修改与保存。

**用户场景**

玩家在标题界面误按 F9，没有任何反馈。进入服务器后第一条消息被自动添加语气。

这也会影响初始化、断线界面等没有玩家对象的状态。

**修复**

明确热键生效范围。建议无玩家时只更新物理按键历史，不执行切换和保存。

如果确实需要主菜单允许切换，应提供独立于玩家实体的界面反馈。

---

## BUG-12　损坏的 UTF-8 字节可能被静默替换后重新保存

**严重程度：Medium**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneConfigStore.java:29-33`
- `core/src/test/java/org/easyhomo/core/ToneConfigAndSessionTest.java:53-59`

当前代码：

```java
new String(bytes, StandardCharsets.UTF_8)
```

非法 UTF-8 字节通常会被替换为 `U+FFFD`，不会自动抛出 `IOException`。

已有测试把整个文件写成无效内容，最终因为缺失有效的 `format` 而返回默认值，未覆盖“只有某个预设文本损坏”的情况。

**用户场景**

配置文件其他部分正常，某个中文字符字节损坏。该预设可能变成 `（�）`，随后热键保存将损坏后的文本永久写回。

**修复**

使用严格的 UTF-8 `CharsetDecoder`：

```java
StandardCharsets.UTF_8.newDecoder()
    .onMalformedInput(CodingErrorAction.REPORT)
    .onUnmappableCharacter(CodingErrorAction.REPORT);
```

解码失败时进入 BUG-04 的保留原文件流程。

---

## BUG-13　缺失当前预设时，F10 会跳过第一个有效预设

**严重程度：Low**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneSession.java:38-48`
- `core/src/main/java/org/easyhomo/core/ToneSettings.java:21-41,91-104`
- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:60-78`

当前：

```java
int current = 0;
```

如果当前 ID 在列表中不存在，循环不会修改 `current`。

随后：

```java
(current + 1) % presets.size()
```

直接选择第二个预设。

**用户场景**

手动删除当前的 `bei` 预设，保留 `activePreset=bei`。重新进入游戏后自动补尾不起作用，第一次按 F10 会跳过列表第一个预设。

允许缺失当前 ID 本身是现有测试支持的行为，问题在循环恢复逻辑。

**修复**

```java
int current = -1;
```

这样缺失当前 ID 时，首次循环会回到第一个有效预设。

---

## BUG-14　Unicode 空白消息没有完全遵守空白跳过规则

**严重程度：Low**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneComposer.java:34-39`
- `docs/architecture.md:10-11`
- `README.md:56-57`

当前使用：

```java
message.trim().isEmpty()
```

Java 8 的 `trim()` 无法覆盖全部 Unicode 空白字符。

例如中文全角空格：

```java
"\u3000"
```

核心开启自动补尾后可能生成：

```text
　（悲）
```

部分 Minecraft 版本会在事件之前规范化空白，因此实际影响取决于发送入口；核心自身的规则缺陷可以确定。

**修复**

实现 Java 8 兼容的 Unicode 空白判断：

```java
message.codePoints().allMatch(
    cp -> Character.isWhitespace(cp)
       || Character.isSpaceChar(cp)
)
```

---

## BUG-15　光标位置可以切开 UTF-16 代理对

**严重程度：Low**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneComposer.java:55-69`

当前仅校正索引上下界：

```java
int safeCursor = Math.max(
    0, Math.min(cursor, text.length())
);
```

如果光标恰好位于 emoji 的高、低代理项之间，`substring()` 会把一个 Unicode 字符拆开。

例如：

```java
insertAtCursor("😀", 1, "（悲）", 256)
```

返回文本中会含有未配对的代理项。

现代原版输入框一般会限制光标移动到合适的位置，但其他模组或外部调用仍可以传入这种索引，核心 API 已经允许该情况发生。

**修复**

在执行 `substring()` 之前检查边界：

```java
if (safeCursor > 0 && safeCursor < text.length()
        && Character.isHighSurrogate(text.charAt(safeCursor - 1))
        && Character.isLowSurrogate(text.charAt(safeCursor))) {
    safeCursor--;
}
```

整个消息长度仍建议依据 Minecraft 对应版本实际使用的 UTF-16 长度限制计算。

---

## BUG-16　允许构造并保存超过 256 个预设的配置，但无法重新加载

**严重程度：Low**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneSettings.java:21-41`
- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:14,19-34,64-67`

`ToneSettings` 和 `encode()` 没有限制最大数量，`decode()` 却限制为 256。

因此包含 257 个合法且唯一 ID 的预设列表可以构造、编码、保存，重新读取时整份配置回退默认值。

当前普通用户主要通过手写配置触发上限问题，后续加入配置 UI 后更容易发生。

**修复**

统一声明最大数量，在构造、编码、解码三个位置使用同一规则。禁止生成自身无法重新加载的文件。

---

## BUG-17　UTF-8 BOM 可导致合法手写配置被判定为无效

**严重程度：Low**

**位置**

- `core/src/main/java/org/easyhomo/core/ToneConfigCodec.java:43-56`
- `core/src/main/java/org/easyhomo/core/ToneConfigStore.java:30-31`

若手写配置第一行直接是：

```properties
format=1
```

且编辑器保存时带 UTF-8 BOM，解析得到的首个键可能是：

```text
\uFEFFformat
```

`trim()` 不会去掉该字符，随后找不到 `format`。

模组自动生成的配置首行是注释，所以并非所有 BOM 文件都会失败。

**修复**

解析前仅移除文件开头的一个 `\uFEFF`，再执行正常解析。

---

## BUG-18　五个现代 Forge 发行产物使用完全相同的文件名

**严重程度：Medium**

**位置**

- `platforms/forge-1.16.5/build.gradle:13-15,134-138`
- `platforms/forge-1.18.2/build.gradle:13-15,134-138`
- `platforms/forge-1.19.2/build.gradle:13-15,136-140`
- `platforms/forge-1.19.4/build.gradle:13-15,134-138`
- `platforms/forge-1.20.1/build.gradle:13-15,134-138`
- `docs/support-matrix.md:134-136`

五个项目的发行产物都是：

```text
easyhomo-0.1.0.jar
```

我也在本地实际产物目录中确认了这一点。

**用户场景**

将全部构建结果收集到统一的 `dist` 目录时产生文件名冲突，可能覆盖其他版本。玩家下载多个版本后也无法通过文件名识别对应 Minecraft 版本。

**修复**

例如：

```groovy
base.archivesName = "${mod_id}-forge-${minecraft_version}"
```

最终生成：

```text
easyhomo-forge-1.20.1-0.1.0.jar
```

保留 `unobfuscated` 分类，确保发布流水线只收集生产映射产物。

---

## BUG-19　Fabric 支持矩阵漏掉 Minecraft 26.4 正式版

**严重程度：Low**

**位置**

- `platforms/fabric/settings.gradle.kts:59-65`
- `platforms/fabric/stonecutter.properties.toml:314-329`
- `README.md:21-22`
- `docs/support-matrix.md:151-154`

本地 Loom 缓存的 Mojang 版本清单包含：

```text
26.3
26.4
26.4.1
```

其中 26.4 是正式 release。

目前项目直接从 26.3 跳到 26.4.1，且 Fabric 模组元数据使用精确 Minecraft 版本。

因此不存在能够按当前声明加载到 26.4 的对应产物。

**修复**

补充独立的 26.4 节点并验证，或者修改 README 和支持矩阵，明确列出该版本尚未覆盖。

不能仅凭 26.4.1 编译通过就扩大兼容声明。

---

## BUG-20　所有 Unix Gradle Wrapper 都缺少可执行位

**严重程度：Low**

**位置**

- `gradlew:1`
- `platforms/fabric/gradlew:1`
- `platforms/neoforge/gradlew:1`
- 六个 Forge 工程的 `gradlew:1`

Git 索引中全部九个 `gradlew` 的文件模式均为：

```text
100644
```

**用户场景**

Linux、macOS 或采用 Linux runner 的 CI 全新检出仓库后，直接运行：

```bash
./gradlew build
```

会遇到执行权限问题。

Windows 使用 `gradlew.bat` 不受影响。

**修复**

将这些脚本的 Git executable bit 设置为 `100755` 并提交。保留现有 `.gitattributes` 对 LF 和 CRLF 的约束。

---

# 三、高优先级风险与待验证问题

以下项目有明确的源码依据，但对最终运行结果仍需条件验证。我没有将它们全部计为已复现的运行时 Bug。

## RISK-01　1.19.x 聊天预览可能造成签名内容不一致

**严重程度：High**

**位置**

- `platforms/fabric/src/main/java/org/easyhomo/fabric/mixin/LegacyChatMixin.java:15-25`
- `platforms/forge-1.19.2/src/main/java/org/easyhomo/forge/mixin/ChatMixin.java:9-14`

这两个 Mixin 都只修改发送方法的 `String` 参数，未同步处理另一个聊天预览 `Component` 参数。

我检查了 Forge 1.19.2 对应的缓存游戏源码，调用链为：

| 原版源码 | 行号 | 行为 |
|---|---:|---|
| `ChatScreen.java` | 475–479 | 按原始文本取得预览，传给 `chatSigned` |
| `LocalPlayer.java` | 293–296 | 接收文本与预览 |
| `LocalPlayer.java` | 318–323 | 构造并发送聊天消息 |
| `LocalPlayer.java` | 365–367 | 将文本和可选预览组合 |
| `ChatPreviewCache.java` | 13–26 | 预览缓存按字符串精确匹配 |
| `ServerGamePacketListenerImpl.java` | 1326–1328 | 服务端按收到的文本查找预览 |
| `ServerGamePacketListenerImpl.java` | 1336–1347 | 验证失败存在断开连接路径 |

**风险场景**

- 服务器启用了聊天预览。
- 玩家输入 `你好`。
- 客户端获得针对 `你好` 的非空预览。
- EasyHomo 将发送内容改为 `你好（悲）`。
- 客户端仍使用先前的预览。
- 服务端根据新文本查找预览时无法命中原缓存。

这样可能造成实际发送内容、预览及验证内容不一致。

**修复**

确保预览查询、预览确认与最终发送使用一致的文本。在无法保证一致性时，对带有效预览的消息保留原文，并向用户明确说明。

需要重点验证 Fabric 1.19、1.19.1、1.19.2 和 Forge 1.19.2，覆盖启用、禁用聊天预览的服务器。

**证据边界：** 已检查调用链，未实际连接启用聊天预览的服务器复现。

---

## RISK-02　按类型反射仍然可能选错字段或因访问异常崩溃

**严重程度：Medium**

**位置**

| 平台 | 文件与行号 |
|---|---|
| Fabric | `EasyHomoFabric.java:162-179` |
| NeoForge | `EasyHomoNeoForge.java:155-172` |
| Forge 1.12.2 | `EasyHomoForgeLegacy.java:120-137` |
| Forge 1.16.5 | `EasyHomoForge.java:131-148` |
| Forge 1.18.2 | `EasyHomoForge.java:112-129` |
| Forge 1.19.2 | `EasyHomoForge.java:114-131` |
| Forge 1.19.4、1.20.1 | `EasyHomoForge.java:113-130` |

当前修复使用：

```java
for (Field field : ChatScreen.class.getDeclaredFields()) {
    if (EditBox.class.isAssignableFrom(field.getType())) {
        chatInputField = field;
        chatInputField.setAccessible(true);
        break;
    }
}
```

### 已验证正确的部分

- 未继续依赖 `input` 字符串。
- 查找的是聊天屏幕声明类，能够处理常规继承聊天界面。
- 已检查的目标版本存在预期输入框字段。
- Forge 1.20.1 实际 SRG 字段为 `f_95573_`。
- Forge 1.16.5 和 1.12.2 对应字段为 `field_146415_a`。
- 找不到字段时会跳过插入。
- 54 个现有发行 JAR 全部包含 `getDeclaredFields`。

### 剩余风险

1. `getDeclaredFields()` 的顺序没有稳定保证。
2. 未排除静态字段。
3. 其他聊天增强模组注入第二个 `EditBox` 时可能选错。
4. `setAccessible(true)` 位于异常保护之外。
5. 访问失败后仍抛出 `IllegalStateException`。
6. 查询失败不会缓存失败状态，持续按 Ctrl 时会重复扫描。
7. 缓存字段在 `setAccessible(true)` 成功前就已赋值。

**修复**

- 排除静态字段。
- 优先确认候选组件是实际聊天输入控件。
- 发现多个无法区分的候选时安全停用插入。
- 完成访问检查后再缓存字段。
- 处理访问拒绝并只记录一次诊断日志。
- 字段不可用时仅禁用该功能，保留其他功能。

长期可以为经过验证的版本使用 Mixin Accessor 或加载器支持的访问转换机制。

**结论：原来的字段名 Bug 已修复，但生产环境稳定性尚未得到运行验证。**

---

## RISK-03　配置文件无限制读取可能使游戏启动阶段耗尽内存

**严重程度：Medium**

**位置**

- `ToneConfigStore.java:29-31`
- `ToneConfigCodec.java:42-53,64-67`

读取使用：

```java
Files.readAllBytes(file)
```

随后将整个内容转换成字符串、拆分多行、建立 Map。

256 个预设的限制发生在所有内容读取并解析之后。

**用户场景**

配置文件遭到错误覆盖，包含几十 MB 或更大的内容；或者某个预设被错误生成成极长字符串。游戏可能在初始化过程中明显卡顿，甚至发生内存不足。

**修复**

建立合理的文件大小、行长度和预设文本长度上限。使用有界读取，超出限制后保留原文件并给出错误提示。

不要依靠捕获 `OutOfMemoryError` 恢复。

---

## RISK-04　同步磁盘写入会阻塞客户端 Tick

**严重程度：Medium**

**位置**

- `ToneSession.java:26-49,65-70`
- `ToneConfigStore.java:37-50`
- 各平台 `handleToggleKeys()`

每次切换都同步创建目录、编码、写临时文件并移动文件，且会话还持有同步锁。

同时按下 F8、F9、F10，单个 Tick 最多可能连续保存三次。

**风险场景**

游戏安装在网络目录、移动硬盘、云同步目录，或杀毒软件正在检查配置文件时，切换按键可能造成明显卡顿。

**修复**

状态立即更新，以单独的串行保存队列合并短时间内的连续修改。保证写入顺序，退出时完成最后一次保存，失败时保留可重试状态。

---

## RISK-05　NeoForge 客户端入口缺少明确的物理侧隔离

**严重程度：Medium**

**位置**

- `platforms/neoforge/src/main/java/org/easyhomo/neoforge/EasyHomoNeoForge.java:33-34,69-76`
- `platforms/neoforge/src/main/resources/META-INF/mods.toml:1-24`
- `platforms/neoforge/src/main/resources/META-INF/neoforge.mods.toml:1-24`
- `platforms/neoforge/build.neoforge.gradle.kts:44-52`

入口使用：

```java
@Mod("easyhomo")
```

构造器直接注册客户端事件，并涉及客户端专用类型。

如果被错误放入专用服务器，加载器可能在解析入口、事件监听器或方法签名时遇到客户端类不可用的问题。

Forge 1.16.5 也应独立检查物理侧隔离。

**修复**

对支持相应注解参数的 NeoForge 版本使用明确的客户端 `Dist` 限制。旧版通过安全的客户端初始化分离机制处理。

依赖声明中的 `side="BOTH"` 控制依赖要求，不能以此证明客户端初始化已隔离。

**证据边界：** 未启动专用服务器，没有确认具体版本一定崩溃。

---

## RISK-06　Forge 1.19.2 开发运行的 Mixin 注册需要单独验证

**严重程度：Medium**

**位置**

- `platforms/forge-1.19.2/build.gradle:34-45,76,114,127-150`
- `platforms/forge-1.19.2/src/main/resources/easyhomo.mixins.json:1-13`

生产 JAR 的 Manifest、配置文件、refmap 已检查正确，详见后面的专项验证。

不过开发运行参数仍然是注释：

```groovy
//args "-mixin.config=${mod_id}.mixins.json"
```

开发运行可能加载的是类目录和资源目录，是否获得发行 JAR Manifest 中的 `MixinConfigs` 取决于对应 ForgeGradle 启动机制。

**修复**

实际检查 Forge 1.19.2 `runClient` 的 Mixin 注册日志和进入世界后的消息发送，必要时为开发运行显式配置 Mixin。

避免重复注册，并保留生产 Manifest 声明。

---

## RISK-07　Fabric API 依赖版本过宽

**严重程度：Medium**

**位置**

- `platforms/fabric/src/main/resources/fabric.mod.json:18-22`
- `platforms/fabric/build.fabric.gradle.kts:41-42,73-75`
- `EasyHomoFabric.java:4,25-27,75-77`

当前：

```json
"${api_id}": "*"
```

这允许任何版本的对应 API ID 满足依赖，即使该版本缺少需要的事件或方法。

**用户场景**

玩家使用较旧的 Fabric API，Loader 允许加载 EasyHomo，但入口注册时可能出现 `NoClassDefFoundError` 或 `NoSuchFieldError`。

已有 1.16 初始版缺少 `ClientTickEvents` 的历史情况证明这一类差异值得防范。

**修复**

为每个节点声明经过验证的最低 API 版本，或直接声明实际依赖的生命周期和消息模块及其最低兼容版本。

不建议通过降低 Loader、API 或 Java 要求掩盖兼容问题。

---

## RISK-08　固定 256 上限没有结合其他模组修改后的输入框容量

**严重程度：Low**

**位置**

- `ToneComposer.java:10,64-69`
- Fabric `EasyHomoFabric.java:131-137`
- NeoForge `EasyHomoNeoForge.java:142-148`
- 各 Forge 适配器的 `insertAtCursor()` 调用

已检查的标准聊天框使用 256，当前默认值有依据。

但其他模组可以替换输入框或修改其容量。若实际容量较小，核心判定可以插入，之后 `setValue()` 可能自行截断原文。

**修复**

在对应 API 可获取实际容量时，采用协议上限与输入框容量的较小值。插入后确认实际值与预期一致，避免意外截断用户原文。

---

## RISK-09　输入框选区已经存在时，插入语义未定义

**严重程度：Low**

**位置**

- `ToneComposer.java:55-69`
- Fabric `EasyHomoFabric.java:131-137`
- NeoForge `EasyHomoNeoForge.java:142-148`
- 各 Forge 插入路径

目前核心 API 只知道一个光标位置，无法处理选区另一端。

玩家选中 `世界` 后按 Ctrl+2，现有逻辑会保留选中的文字并在光标一端插入。

这与常规文本编辑器的选区替换行为可能不一致。

**修复**

明确产品规则。若希望替换选中文本，应增加接受 selectionStart、selectionEnd 的核心方法，同时采用替换后的实际长度进行上限判断。

此项与 BUG-03 不同。BUG-03 是原本没有选区的情况下，模组自己制造了错误选区。

---

## RISK-10　F8 关闭后 F9、F10 仍能改变持久状态

**严重程度：Low，产品语义待确认**

**位置**

- `ToneSession.java:26-49`
- `ToneConfigAndSessionTest.java:62-75`
- `README.md:49-51`
- 各适配器的 `handleToggleKeys()`

当前 F8 只禁止插入和自动追加，F9、F10 仍可写入设置。

而且已有单元测试主动验证了总开关关闭时能够切换自动追加，因此不能直接认定为错误。

**可能造成的困惑**

关闭总开关后按 F9，显示“自动补尾：开”，但实际发送没有追加，重新开启总开关后才生效。

**建议**

保留当前状态模型，同时将反馈改为：

```text
自动补尾：开（总开关已关闭）
```

如果产品要求总开关关闭后完全屏蔽其他快捷键，则需要同时调整核心测试和文档。

---

# 四、构建与发布可靠性审计

## BUILD-01　构建插件存在动态版本，无法保证长期可复现

**严重程度：Medium**

**位置**

- `platforms/fabric/stonecutter.properties.toml:8`
- `platforms/forge-1.12.2/build.gradle:7`
- 五个现代 Forge 工程的 `build.gradle:9-10`

当前存在：

```text
1.19-SNAPSHOT
ForgeGradle:3.+
[7.0,8)
1.1.8+
```

同一份 Git 提交在不同时间、不同缓存条件下可能解析到不同的构建插件。

尤其是 Loom 和 Renamer，版本变化可能会改变 Mixin 目标重映射和生产字节码。

**修复**

- 固定经过验证的完整插件版本。
- 对构建插件和依赖增加锁定与校验。
- 保存实际解析版本清单。
- 在干净缓存环境复验全部节点。
- 对升级后的生产 JAR 重新执行映射检查。

不应通过关闭重映射、关闭注解处理器或忽略构建失败来提高通过率。

---

## BUILD-02　Gradle Wrapper 缺少发行包校验值

**严重程度：Low**

**位置**

- 根目录 `gradle/wrapper/gradle-wrapper.properties:3-5`
- Fabric、NeoForge 和各 Forge 工程的 `gradle/wrapper/gradle-wrapper.properties:3-7`

各 Wrapper 都指定了 Gradle 分发地址，但没有看到 `distributionSha256Sum`。

**风险**

下载内容发生异常时，缺少仓库内部固定的完整性验证依据。

**修复**

为每个实际使用的 Gradle 发行版填入官方对应的 SHA-256 校验值，并在 CI 独立验证 Wrapper JAR。

---

## BUILD-03　完整 Fabric 构建矩阵尚未以最终 HEAD 配置一次性验证

**严重程度：Medium**

**位置**

- `platforms/fabric/settings.gradle.kts:25-65`
- `docs/support-matrix.md:202-213`

文档记录了此前验证曾通过临时缩减节点的方式分批完成。

现在可以确认本地存在 40 个 Fabric 发行 JAR，但这仍不能证明最终完整配置能够在干净环境中稳定执行全部任务。

**修复**

正式设计可复现的构建分片机制：

- 固定全部节点声明。
- 根据参数选择任务或受控构建分片。
- 每个分片独立验证。
- 最终统一检查产物数量、版本、入口、元数据及映射。

不要依赖手动修改 `settings.gradle.kts` 作为正式发布流程。

---

## BUILD-04　NeoForge 构建依赖外部缓存和镜像状态

**严重程度：Medium**

**位置**

- `platforms/neoforge/build.neoforge.gradle.kts:22-33`
- `platforms/neoforge/settings.gradle.kts:3-8`
- `docs/support-matrix.md:225-233`

脚本执行：

```kotlin
repositories.clear()
```

随后重新定义 Maven 仓库。

文档还明确记录了 NeoForm Runtime 在部分版本上需要人工补充缓存。

**风险**

本机能够正常编译，新的构建机却无法完整解析依赖，特别是 NeoForge 1.20.4。

**修复**

- 明确区分插件仓库、Gradle 依赖仓库及 NFRT 独立下载渠道。
- 使用受控镜像与可验证的缓存预热流程。
- 增加无现有缓存的独立验证环境。
- 对所有补充依赖记录坐标和完整性信息。

---

## BUILD-05　NeoForge 所有开发节点共用同一个运行目录

**严重程度：Medium**

**位置**

`platforms/neoforge/build.neoforge.gradle.kts:44-52`

客户端和服务器均使用：

```kotlin
rootProject.file("../../run/neoforge")
```

不同 Minecraft 版本也使用这个目录。

**风险**

切换版本进行测试时，配置、选项、日志以及存档可能产生交叉影响。并行启动时还可能触发 BUG-09 的配置竞争。

**修复**

按版本和运行侧分离：

```text
run/neoforge/1.20.4/client
run/neoforge/1.20.4/server
run/neoforge/26.3/client
run/neoforge/26.3/server
```

这样还能减少测试结果被历史状态干扰的情况。

---

## BUILD-06　Forge 发行 JAR 缺少 MIT 许可证文件

**严重程度：Low，发布合规风险**

**位置**

- `LICENSE.txt:3-13`
- `platforms/forge-1.12.2/build.gradle:40-52`
- 现代 Forge 各 `build.gradle:102-119`
- Forge 1.19.2 `build.gradle:104-121`

实际检查的六个 Forge 发行 JAR 中都没有许可证文件。

Fabric 和 NeoForge 构建脚本已将根目录许可证加入 JAR。

**修复**

在 Forge 的 `jar` 任务中也包含根目录的 `LICENSE.txt`，并确认重映射后的发行包仍保留该文件。

---

# 五、专项验证结果

## 5.1 Forge 1.19.2 Mixin、AP、refmap

**静态检查通过。**

检查位置：

- `platforms/forge-1.19.2/build.gradle:75-76,104-115,127-150`
- `platforms/forge-1.19.2/src/main/resources/easyhomo.mixins.json:1-13`
- `platforms/forge-1.19.2/src/main/java/org/easyhomo/forge/mixin/ChatMixin.java:9-14`

实际生产 JAR 包含：

```text
META-INF/MANIFEST.MF
easyhomo.mixins.json
easyhomo.refmap.json
org/easyhomo/forge/mixin/ChatMixin.class
```

Manifest 中确认存在：

```text
MixinConfigs: easyhomo.mixins.json
```

refmap 实际内容包含：

```text
chatSigned
→ Lnet/minecraft/client/player/LocalPlayer;
  m_240287_(
    Ljava/lang/String;
    Lnet/minecraft/network/chat/Component;
  )V
```

Forge 1.19.2 缓存源码中的 `LocalPlayer.java:293` 确实存在该方法，`ChatScreen.java:479` 确实调用它。

另外确认该版本 `ClientChatEvent` 的 `setMessage()` 被移除，所以采用 Mixin 的技术选择有依据。

**尚缺** 生产环境进入世界后的真实注入和发送验证，以及聊天预览场景验证。

---

## 5.2 Fabric 与 NeoForge Stonecutter API 分支

已检查以下分支，并对照现有游戏依赖和发行产物。

| 项目 | 版本条件 | 检查结论 |
|---|---|---|
| Fabric 消息事件 | `>=1.19.3` | 当前已配置节点可用 |
| Fabric 组件创建 | `>=1.19` | 正确 |
| Fabric 输入 API | `>=1.21.9` | 正确 |
| Fabric 屏幕获取 | `>=26.2` | 正确 |
| Fabric 无窗口参数按键查询 | `>=26.3` | 正确 |
| Fabric Overlay 反馈 | `>=26.1` | 正确 |
| Fabric API 依赖 ID | `>=1.19` | **错误，见 BUG-01** |
| NeoForge Tick Post | `>=1.20.6` | 已配置节点正确 |
| NeoForge 输入 API | `>=1.21.11` | 已配置节点正确 |
| NeoForge 屏幕获取 | `>=26.3` | 已配置节点正确 |
| NeoForge 无窗口参数按键查询 | `>=26.3` | 正确 |
| NeoForge 元数据文件切换 | `>=1.20.5` | 当前产物正确 |

特别注意，NeoForge 在 1.21.8 和 1.21.11 之间、26.1.2 和 26.3 之间没有建立所有中间节点。

因此目前只能证明**已配置节点**使用了可用 API，不能证明未来增加 NeoForge 1.21.9、1.21.10 或 26.2 时无需修改条件。

Fabric 40 个节点的直接 Minecraft 成员引用也进行了字节码比对，未发现新的普通字段或方法重映射错误。Mixin 字符串目标另行处理，已经发现 BUG-02。

---

## 5.3 键码检查

以下部分未发现键码填写错误：

- Forge 1.12.2 的 LWJGL2 `Keyboard.KEY_*`。
- Forge 1.16.5 的手写 GLFW 数值。
- 现代 Forge 的 GLFW、`InputConstants` 常量。
- Fabric、NeoForge 的 1–9、0 槽位顺序。
- 左右 Ctrl 和左右 Alt。
- F8、F9、F10 顺序。

额外检查了 NeoForge 26.3 对应的 SDL 输入实现：

| 按键 | SDL 常量值 |
|---|---:|
| F8 | 65 |
| F9 | 66 |
| F10 | 67 |
| 左 Ctrl | 224 |
| 右 Ctrl | 228 |
| 左 Alt | 226 |
| 右 Alt | 230 |
| 1 | 30 |
| 0 | 39 |

项目在该版本使用 `InputConstants.KEY_*` 和 `InputConstants.isKeyDown(int)`，没有误用旧 GLFW 常量。

实际问题集中在轮询时序与边沿记录，见 BUG-06、BUG-07。

---

## 5.4 核心逻辑中检查通过的部分

| 检查项 | 结果 |
|---|---|
| 默认总开关开启、自动追加关闭 | 正确 |
| 默认活动预设 `bei` | 正确 |
| F8 禁用自动追加与手动插入 | 正确 |
| F8 恢复后保留原来的自动追加状态 | 符合现有模型 |
| 斜杠开头的命令跳过 | 正确 |
| 相同后缀避免重复追加 | 正确 |
| 超过 256 时保留原文 | 正确 |
| 恰好达到上限时允许追加 | 正确 |
| 长度相加使用 `long` 防止溢出 | 正确 |
| 负长度拒绝 | 正确 |
| 普通越界光标校正 | 正确 |
| 空预设列表拒绝 | 正确 |
| 重复预设 ID 拒绝 | 正确 |
| `ToneSettings` 防御性复制 | 正确 |
| `TonePreset.equals/hashCode` | 一致 |
| `ToneSettings.equals/hashCode` | 一致 |
| 不存在的 `setActivePreset` ID | 安全忽略 |
| 单预设循环 | 正确 |
| 配置值包含等号 | 正确 |
| 反斜杠、换行符的编码往返 | 编解码本身正确，聊天合法性另有问题 |
| 单个 `ToneSession` 的同步保护 | 正确 |
| 保存失败保留内存状态 | 符合注释设计 |
| 玩家对象为空时的状态消息 | 有空值保护 |

`compose()` 对 `null` 采取明确拒绝策略，现有 Minecraft 正常发送路径提供非空字符串，没有证据表明这里存在常规空指针崩溃。

当前手动插入不会自动改变 F10 的活动预设。例如 Ctrl+1 插入（喜），自动补尾仍可能追加（悲）。这与现有“手动插入”和“当前预设”独立的模型一致，暂不认定为 Bug。

---

## 5.5 资源和元数据

已经检查：

- `fabric.mod.json`
- Fabric 与 Forge 的 `easyhomo.mixins.json`
- Forge `mods.toml`
- NeoForge `mods.toml`、`neoforge.mods.toml`
- Forge 1.12.2 `mcmod.info`
- `pack.mcmeta`
- 生产 JAR Manifest
- Forge 版本范围
- Java 工具链分支

Forge `pack_format` 检查结果：

| Minecraft | 当前值 | 结果 |
|---|---:|---|
| 1.12.2 | 3 | 正确 |
| 1.16.5 | 6 | 正确 |
| 1.18.2 | 9 | 正确 |
| 1.19.2 | 10 | 正确 |
| 1.19.4 | 13 | 正确 |
| 1.20.1 | 15 | 正确 |

现有八个 NeoForge 发行包中：

- 1.20.4 仅包含 `META-INF/mods.toml`。
- 其余七个仅包含 `META-INF/neoforge.mods.toml`。

没有发现最终资源残留未展开的 `${...}` 占位符。

需要注意 NeoForge 26.3 当前声明 `[26.3, 26.4)`，见 `platforms/neoforge/stonecutter.properties.toml:59-61`。该区间可能接纳未逐一验证的补丁版本，应纳入发布验证。

---

# 六、现有测试与运行证据

## 已有证据

本地已有 JUnit XML 报告：

| 测试类 | 数量 | 失败 | 错误 |
|---|---:|---:|---:|
| `ToneComposerTest` | 15 | 0 | 0 |
| `ToneConfigAndSessionTest` | 8 | 0 | 0 |
| **总计** | **23** | **0** | **0** |

这些是既有测试结果，本次只读审计没有重新运行。

现有 54 个发行 JAR 均已检查到：

- 平台入口类。
- 10 个共享核心类。
- 新的按类型反射查找代码。
- 对应加载器资源。

## 尚无充分运行证据的部分

依据 `docs/support-matrix.md:93-130,146-150`：

| 验证项目 | 已有覆盖 |
|---|---|
| 编译并打包 | 54 个节点 |
| 开发客户端启动 | 4 个节点 |
| 进入世界并脚本发送聊天 | Forge 1.20.1 |
| 真实键盘 Ctrl+数字插入 | 未确认 |
| 真实键盘 F8/F9/F10 | 未确认 |
| 关闭并重启后的真实配置恢复 | 未确认 |
| 最新反射修复后的生产环境复测 | 未确认 |
| Fabric 1.19.x 实际 Mixin 注入 | 未确认 |
| Forge 1.19.2 实际 Mixin 注入 | 未确认 |
| 启用聊天预览的服务器 | 未确认 |
| 多实例并发配置保存 | 未确认 |

本次审计增加的是静态和发行字节码证据，没有产生新的游戏运行证据。

---

# 七、建议的修复顺序

## 第一批：发布阻断问题

1. 修复 Fabric 1.19、1.19.1 API 依赖 ID。
2. 修复 Fabric 1.19 `chat` 双参数重载注入。
3. 修复所有新版输入框插入后的选区同步。
4. 防止配置加载失败后覆盖原文件。
5. 限制非法聊天字符。
6. 验证并处理 1.19.x 聊天预览一致性。

## 第二批：玩法可靠性

7. 改用按键事件，修复误触发和短按漏采样。
8. 明确无玩家时的热键行为。
9. 修复配置尾部空白、BOM 与严格 UTF-8 解码。
10. 修复配置并发写入和临时文件竞争。
11. 修复 Forge 1.16.5 的客户端兼容显示。
12. 增强反射失败时的安全降级。

## 第三批：构建和发布

13. 固定动态插件版本。
14. 统一不同 Minecraft 版本的产物命名。
15. 补齐 Fabric 26.4 或修正支持范围。
16. 建立干净构建环境和生产映射验证。
17. 补齐许可证与 Wrapper 校验。

---

# 八、必须补充的回归测试

| 测试 | 预期 |
|---|---|
| Fabric 1.19 使用指定 API 启动 | 依赖解析成功 |
| Fabric 1.19 发行 JAR 正常聊天 | 实际命中 `method_44096` |
| Fabric 1.19.1、1.19.2 发送 | 正确追加一次 |
| Forge 1.19.2 生产 refmap | 实际注入 `m_240287_` |
| `你好\|世界` 中间插入后继续打字 | 原有 `世界` 完整保留 |
| 输入框长度 253，插入三字符预设 | 成功，长度 256 |
| 输入框长度 254，插入三字符预设 | 原文和选区不变 |
| 先按数字再按 Ctrl | 不插入 |
| Ctrl+Alt+数字，先松 Alt | 不误插入 |
| Ctrl+数字保持并反复切换总开关 | 不重复插入 |
| 快速 Ctrl+数字后 Enter | 发送内容包含此次插入 |
| 仅包含全角空格的消息 | 不追加 |
| 预设包含换行、`§`、DEL | 拒绝非法内容 |
| 配置格式版本高于当前支持版本 | 原始文件保持不变 |
| 只有一个预设的 UTF-8 字节损坏 | 不静默覆盖原文件 |
| 配置内容包含尾部空格 | 完整往返 |
| 活动 ID 不存在时按 F10 | 选择第一个有效预设 |
| 两个实例同时保存 | 不争用临时文件 |
| 旧版聊天预览开启后发送 | 预览、发送内容一致 |
| Forge 1.20.1 生产客户端 Ctrl 插入 | 无崩溃，插入及选区正常 |

**最终判断：** 当前 EasyHomo 的共享核心结构、版本分层和生产字段查找修复总体合理。最大的剩余问题是发行映射验证仍不够深入，尤其是 Fabric 1.19 的重载注入，以及各平台对真实 Minecraft 输入控件状态的处理。

建议先完成第一批修复，再继续扩充版本矩阵。