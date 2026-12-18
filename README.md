<div align="center">

# PlainCraft Voxy Compatibility

**Voxy 维度切换保护、脏 LOD 区段释放守卫与 Homeostatic Seasons 可选色彩兼容**

![Minecraft 1.21.1](https://img.shields.io/badge/Minecraft-1.21.1-62B47A?style=flat-square)
![Loader Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4?style=flat-square)
![Java 21+](https://img.shields.io/badge/Java-21%2B-ED8B00?style=flat-square)
![Version 0.2.0-local](https://img.shields.io/badge/Version-0.2.0--local-2F81F7?style=flat-square)
![Artifact plaincraft-voxy-compat](https://img.shields.io/badge/Artifact-plaincraft--voxy--compat-0E8A16?style=flat-square)
![License 未声明](https://img.shields.io/badge/License-%E6%9C%AA%E5%A3%B0%E6%98%8E-lightgrey?style=flat-square)
[![GitHub Stars](https://img.shields.io/github/stars/My-World-Traveling-the-World/PlainCraft-Voxy-HomeostaticSeasons-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Voxy-HomeostaticSeasons-Compat/stargazers)
[![GitHub Issues](https://img.shields.io/github/issues/My-World-Traveling-the-World/PlainCraft-Voxy-HomeostaticSeasons-Compat?style=flat-square)](https://github.com/My-World-Traveling-the-World/PlainCraft-Voxy-HomeostaticSeasons-Compat/issues)

</div>

---

## 简介

`PlainCraft Voxy Compatibility`（仓库名：`plaincraft-voxy-homeostaticseasons-compat`，构建产物基名：`plaincraft-voxy-compat`，版本：`0.2.0-local`）整合了整合包内针对 **Voxy** 的三项独立稳定性与兼容性修复：

1. **Voxy 维度切换保护**：跳过 `VoxyRenderSystem` 初始化时触发的强制 `System.gc()`。
2. **Voxy 脏区段释放守卫**：修复 `WorldSection.trySetFreed()` 在并发标记脏区段或入队保存时被误释放的问题。
3. **Homeostatic Seasons 可选色彩兼容**：当同时安装 Homeostatic Seasons 时，修复其原版草/叶颜色委托解析器可能为 `null` 的问题；未安装季节模组时通过 Mixin Gate 自动跳过，不影响前两项修复。

> [!NOTE]
> 本模组（`0.2.0-local`）在 [fabric.mod.json](src/main/resources/fabric.mod.json) 中已声明 `breaks` 替代早期拆分的 `plaincraft-voxy-dirtysection-guard` 与 `plaincraft_voxy_dimension_transition`，安装本整合包单 JAR 即可。

## 修复模块详情

```mermaid
flowchart LR
    M["plaincraft_voxy_homeostaticseasons_compat"] --> A["VoxyRenderSystemMixin (客户端)"]
    M --> B["WorldSectionMixin (通用，需 voxy)"]
    M --> C["ColormapResolversMixin (客户端，需 homeostaticseasons)"]
    A --> A1["重定向 System.gc()，避免切换维度/重建渲染器时强制 Full GC"]
    B --> B1["CAS 前后双重校验 isDirty 与 inSaveQueue，必要时回滚 0->1"]
    C --> C1["SeasonMixinGate 门控；init 返回前补齐空草/叶 ColorResolver"]
```

| Mixin 配置 | 作用域 | 门控条件 | 目标类与方法 | 核心行为 |
| --- | --- | --- | --- | --- |
| [plaincraft-voxy-dimension-transition.mixins.json](src/main/resources/plaincraft-voxy-dimension-transition.mixins.json) | `client` | 无（强制启用） | `me.cortex.voxy.client.core.VoxyRenderSystem.<init>` | 重定向构造器中的 `System.gc()` 为无操作并记录首条日志，交由 JVM 自行管理内存，减少维度切换卡顿。 |
| [plaincraft-voxy-dirtysection-guard.mixins.json](src/main/resources/plaincraft-voxy-dirtysection-guard.mixins.json) | `mixins` | `VoxyDirtySectionMixinPlugin` 检测 `voxy` 已加载 | `me.cortex.voxy.common.world.WorldSection.trySetFreed()` | `@Overwrite` 重写释放逻辑：在 `ATOMIC_STATE_HANDLE` 从 `1` 置换为 `0` 前后检查 `isDirty` 与 `inSaveQueue`；若 CAS 后发现区段变脏或正在保存队列，则通过 `compareAndSet(0, 1)` 还原状态并通过 `VoxyDirtySectionGuard.recordDeferred` 做限频日志记录（前 3 次全打，之后每 30 秒最多 1 次）。 |
| [plaincraft-voxy-homeostaticseasons-compat.mixins.json](src/main/resources/plaincraft-voxy-homeostaticseasons-compat.mixins.json) | `client` | `SeasonMixinGate` 检测 `homeostaticseasons` 已加载 | `homeostaticseasons.common.biome.client.ColormapResolvers.init()` | 在 `RETURN` 处检查 `builtinGrassColorResolver` 与 `builtinFoliageColorResolver`，若为 `null` 则回填基于群系 / 原版 `GrassColor` 与 `FoliageColor` 的安全委托。 |

## 模组信息与依赖

| 项目 | 值 |
| --- | --- |
| **Mod ID** | `plaincraft_voxy_homeostaticseasons_compat` |
| **Mod 名称** | `PlainCraft Voxy Compatibility` |
| **构建产物名** | `plaincraft-voxy-compat-0.2.0-local.jar` |
| **当前版本** | `0.2.0-local` |
| **运行环境** | `*` |
| **强制依赖** | `fabricloader >= 0.19.3`、`minecraft = 1.21.1`、`voxy *` |
| **可选联动** | `homeostaticseasons *`（未安装时仅跳过色彩兼容 Mixin） |
| **替代旧模组 (`breaks`)** | `plaincraft-voxy-dirtysection-guard *`、`plaincraft_voxy_dimension_transition *` |
| **元数据定义** | [fabric.mod.json](src/main/resources/fabric.mod.json) |

## 构建说明

本工程使用 **Gradle + Fabric Loom（Official Mojang Mappings）** 与 **JDK 21** 构建，需要提供 Voxy 的 Fabric JAR 作为 `compileOnly` 依赖（`-PvoxyJar`）：

```powershell
.\gradlew build -PvoxyJar="<Voxy Fabric JAR 路径>"
```

构建产物输出至 `build/libs/plaincraft-voxy-compat-0.2.0-local.jar`。

## 目录结构

```text
plaincraft-voxy-homeostaticseasons-compat/
├── .github/
│   ├── ISSUE_TEMPLATE/
│   │   ├── bug_report.md
│   │   └── feature_request.md
│   └── PULL_REQUEST_TEMPLATE.md
├── src/main/
│   ├── java/local/plaincraft/
│   │   ├── voxydimensiontransition/mixin/
│   │   │   └── VoxyRenderSystemMixin.java
│   │   ├── voxydirtysectionguard/
│   │   │   ├── VoxyDirtySectionGuard.java
│   │   │   ├── VoxyDirtySectionMixinPlugin.java
│   │   │   └── mixin/WorldSectionMixin.java
│   │   └── voxyhomeostaticcompat/mixin/
│   │       ├── ColormapResolversMixin.java
│   │       └── SeasonMixinGate.java
│   └── resources/
│       ├── fabric.mod.json
│       ├── plaincraft-voxy-dimension-transition.mixins.json
│       ├── plaincraft-voxy-dirtysection-guard.mixins.json
│       └── plaincraft-voxy-homeostaticseasons-compat.mixins.json
├── build.gradle
├── gradle.properties
└── settings.gradle
```

## 许可证

本仓库源码与构建配置中未包含 `LICENSE` 文件，[fabric.mod.json](src/main/resources/fabric.mod.json) 亦未声明 `license` 字段（**未声明**），仅限 PlainCraft /「云游四海」整合包内部维护与使用。
---

## 🧩 云游四海生态

本项目属于 **[云游四海（PlainCraft）](https://github.com/My-World-Traveling-the-World)** Minecraft 1.21.1 Fabric 开源模组生态：

- 🌏 **[云游四海组织主页](https://github.com/My-World-Traveling-the-World)** — 全生态 44 个公开模组/组件索引与世界生成架构总览
- 🔌 **[PlainCraft-Worldgen-API](https://github.com/My-World-Traveling-the-World/PlainCraft-Worldgen-API)** — 公共世界生成与负载协同前置契约（`roadweaver_api`）
- 🌊 **[Streams-Reflowing](https://github.com/My-World-Traveling-the-World/Streams-Reflowing)** → 🏯 **[PlainCraft-Great-Wall](https://github.com/My-World-Traveling-the-World/PlainCraft-Great-Wall)** → 🛤️ **[Roadweaver-Remastered](https://github.com/My-World-Traveling-the-World/Roadweaver-Remastered)** — 主世界严格串行生成核心三部曲
