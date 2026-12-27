# 活动环境光 · FestivalLight

**1.0.1** · Minecraft Java 26.2 · Paper · Java 25

通过 Paper 内置数据包调节活动场景的暗部亮度，保留昼夜变化。

[下载本版](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.0.1) · [全部版本](https://github.com/liujiarui1112/FestivalLight/releases) · [更新记录](CHANGELOG.md) · [SHA-256](SHA256SUMS.txt)

[各版说明文档](docs/README.md) · [安装手册（Word）](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.0.1/FestivalLight-1.0.1-guide.docx)

## 本版内容

改用五档客户端亮度的平均效果校准暗部，降低高亮度档画面过亮的问题。

| 文件 | 用途 |
| --- | --- |
| [FestivalLight-1.0.1-paper26.2.jar](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.0.1/FestivalLight-1.0.1-paper26.2.jar) | 服务端插件 |

## 快速开始

停服后把 JAR 放入 Paper 的 `plugins/` 目录，启动服务端。升级时先备份数据目录，移走同名旧版，只保留一份 JAR。

无需客户端模组或指令。重启后在控制台查看 `FestivalLight` 的启用日志。

## 效果

1.0.1 将校准目标改为暗部平均观感接近伽马 5。1.0.0 以客户端亮度最低档为基准，在较高档位下画面容易过亮。新版保留更多明暗层次。

在主世界的无天空光、无方块光、无夜视场景中，依次用客户端原版亮度 0%、25%、50%、75%、100% 实拍同一画面，取五幅画面的等权平均值，与原始环境光下伽马 5 的画面对比。该标尺不依赖服务器玩家的实际亮度分布。服务器不会读取或修改个人设置。低亮度档可能比参考画面暗，高亮度档可能更亮，光影包等会影响呈现。

## 构建和部署

1. 在源码目录使用 JDK 25 和 Maven 3.9 运行 `mvn clean package`。构建结果为 `target/FestivalLight-1.0.1.jar`。发行文件 `FestivalLight-1.0.1-paper26.2.jar` 仅在名称上注明适用版本。
2. 首装时将发行 JAR 放到 Paper 子服的 `plugins` 目录。若已装 1.0.0 且使用 Paper 默认更新目录，将新版放到 `plugins/update`，保留运行中的旧文件，完整重启时 Paper 会替换旧版。勿在 `plugins` 根目录同时放两个版本。若更新目录已改名，按 `bukkit.yml` 中的 `settings.update-folder` 操作。
3. 正常重启后检查 `logs/latest.log`，应仅有一份 FestivalLight 启用，版本为 1.0.1，并出现 `FestivalLight/ambient enabled | #585858 | minecraft:universal | all players`。也可用 `/datapack list enabled` 核对。
4. 要恢复原版光照，请正常停服，移走本插件的 JAR，确认更新目录中没有待安装的同名插件，再启动。无需修改存档。要退回原版插件效果，可在停服时换回 1.0.0。

## 实现与校验

LightBootstrap 通过 Paper 的 DATAPACK_DISCOVERY 注册内置数据包，向 minecraft:universal 时间线标签追加常量轨道。轨道只设置 minecraft:visual/ambient_light_color 为 #585858。FestivalLight 在启用时检查数据包。无逐刻任务和逐玩家循环，不改方块光照、刷怪条件、时间、天气或玩家状态。

以 26.2 中性环境光通道值 x 和伽马 g 计算暗部响应 x + g × (1 − (1 − x)⁴ − x)。测试以原版通道值 10/255、g = 5 为目标，遍历 256 个灰阶寻找五档平均响应最接近的值，选出 88/255。运行 `mvn test` 检查校准、资源格式、追加式标签和唯一视觉属性。

在隔离 Paper 26.2 build 133 上，从 1.0.0 经更新目录升级。使用 26.2 原版渲染实拍 800 × 450 像素室内材质墙，天空光与方块光均为 0。对每张 PNG 的 RGB 通道按 0.2126、0.7152、0.0722 加权取全帧均值（0–255），再对五档等权平均。参考画面为 57.453，旧版为 76.913，新版为 57.456。室外夜间中央暗墙的固定区域参考为 63.005，新版为 62.997。这些数值用于复核同机位截图，无法代表所有场景的亮度。

[Paper 更新说明](https://docs.papermc.io/paper/updating/) · [Paper 内置数据包](https://docs.papermc.io/paper/dev/lifecycle/datapacks/) · [Mojang 环境光属性](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-1)

[仙建 Minecraft 项目目录](https://github.com/liujiarui1112/XAUAT-mod)
