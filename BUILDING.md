# 构建环境说明

以下步骤适用于星翼幻想：拔刀剑 **0.3.16**。构建生成的 JAR 包含代码和数据文件。游戏内的完整画面与音效需要发行版提供的模型、动画、贴图、着色器和音频。

## 目标环境

- JDK 17 和 Gradle 8.5
- Minecraft 1.20.1 和 Forge 47.4.10，使用官方 Mojang 映射

## 源码组织

刀的形态切换、剑技、特殊效果与客户端渲染位于 `src/main/java`。刀定义、配方与进度位于 `src/main/resources/data`。`build.gradle` 负责 Java 编译、Mixin 引用映射生成和 JAR 重混淆。

## 编译依赖

从各项目发布渠道取得下列 Forge 版 JAR，按表中文件名放入仓库根目录的 `libs/`。本模组运行时需要星翼幻想支持库 0.3.16 或更高版本。

| 项目 | 编译使用的文件 |
| --- | --- |
| 星翼幻想支持库 | `star_fantasy_library-0.3.17.jar` |
| 拔刀剑：重锋 | `SlashBladeResharped-1.20.1-1.9.67.jar` |
| GeckoLib | `geckolib-forge-1.20.1-4.8.4.jar` |
| Player Animator | `player-animation-lib-forge-1.0.2-rc1+1.20.jar` |

## 构建

在仓库根目录运行以下命令。首次构建需要联网下载 ForgeGradle、Mixin 和映射等依赖。

```shell
gradle build
```

四个 JAR 已放在其他目录时，可运行 `gradle build "-PpublicDepsDir=<依赖目录>"`。构建产物位于 `build/libs/starfantasy_slashblade-0.3.16.jar`，包含编译后的代码和本仓库收录的资源。
