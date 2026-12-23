# 深渊国度 · AbyssalCraft 1.21.1 移植（代码库）

《深渊国度》（AbyssalCraft，作者 Shinoow）由 1.12.2 / Forge 到 **1.21.1 / NeoForge 21.1.x** 的非官方移植工程。

本仓库**只包含代码**。

## 素材声明（重要）

原作者 Shinoow 已明确答复：

> "No, you may not use my textures, models and sounds."（2026-12-22）

因此本仓库**不包含、也不分发**其任何美术与音频素材，`.gitignore` 已硬性屏蔽以下目录：

| 类别 | 路径 |
| --- | --- |
| 贴图 | `src/main/resources/assets/*/textures/` |
| 模型 | `src/main/resources/assets/*/models/`、`.../objmodels/` |
| 音效 | `src/main/resources/assets/*/sounds/`、`.../sounds.json` |
| 位图字体 | `src/main/resources/assets/*/font/` |
| 数据生成模型 | `src/generated/resources/assets/*/models/`、`.../textures/` |

克隆后本地构建产出的模组**不会带任何贴图/模型/音效**，进入游戏会显示缺失材质——这是刻意的结果。素材需在本地自行持有，且**不得**随本仓库或任何发布产物分发。

同样不入库的还有：`_reference/`（原作反编译源码，仅作移植对照）、`build/`、`run/`、`libs/`（第三方 API jar）、各类审计文档与压缩包。

## 构建

- JDK 21
- Gradle 8.11.1
- Minecraft 1.21.1 / NeoForge 21.1.268

```bash
gradle build -x test
```

产物：`build/libs/abyssalcraft-3.0.0-alpha.1.jar`

## 代码结构

```
src/main/java/com/shinoow/abyssalcraft/
├── api/            对外 API（necronomicon 数据接口等）
├── client/         客户端：Screen、Renderer、粒子、模型层
├── common/         方块/物品/实体/仪式/机器/网络/世界生成等逻辑
├── data/           数据生成（Datagen）与配方、标签、战利品表
└── ...
src/main/resources/
├── data/           配方、标签、战利品表、维度与世界生成 JSON
└── assets/*/       blockstates / particles / lang（不含任何美术与音频资源）
tools/              移植辅助工具（标记转换等）
```

## 许可与归属

- AbyssalCraft 及其名称、设定、美术与音频的版权归 Shinoow 所有；本项目与原作作者无隶属关系，未获其素材授权。
- 本仓库仅收录移植所需的代码与数据 JSON，供技术研究与本地自用；请勿将本仓库代码与任何原作素材打包分发。
