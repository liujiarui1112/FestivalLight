# 活动环境光 FestivalLight 1.1.0

目标环境为 Minecraft Java 26.2、Paper 26.2 build 133 和 Java 25。插件在子服内调节环境光，默认目标为 5，沿用 1.0.1 的效果。所有世界使用同一个目标。玩家无需额外安装客户端模组或资源包。

从[发布页](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.1.0)下载 [FestivalLight-1.1.0-paper26.2.jar](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.1.0/FestivalLight-1.1.0-paper26.2.jar) 和[安装与使用手册](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.1.0/FestivalLight-1.1.0-guide.docx)。例如，输入 `/festivallight 3` 后，三个原版维度都会使用目标 3，对应的环境光颜色为 `#2E2E2E`。

## 调光

默认 OP 或有 `festivallight.admin` 权限的玩家可以使用下列命令。控制台去掉开头的斜杠。

|命令|效果|
|---|---|
|`/festivallight` 或 `/festivallight get`|查询当前目标及环境光颜色|
|`/festivallight 4.5` 或 `/festivallight set 4.5`|全服立即切换到 4.5 并保存|
|`/festivallight reset`|恢复目标 5|

输入非负十进制数，最多 32 个字符，允许小数。负数、指数、NaN 和多余参数不会改变当前设置。约 8.84 时暗部已经接近白色，高于显示上限的目标会保留输入值并提示饱和。设为 0 仍会覆盖原版环境光。要完全恢复原版，请正常停服后移走插件。

`plugins/FestivalLight/brightness.txt` 是 UTF-8 纯文本，只有一行数值。使用命令即可更改，无需改文件或重启。先应用并核对各世界的时钟状态，再通过同目录原子替换保存。保存失败会尝试恢复旧值。启动发现损坏的数值会保留原文件，暂用 5 并在日志提醒。成功执行设置命令后会重新写入。

## 安装与移除

- 首次安装将发布的 JAR 放入子服的 plugins。已有 1.0.1 时只将新版 JAR 放入 plugins/update，保留旧数据。完整重启 Paper，用查询命令核对。不要同时加载两份插件。
- 卸载时让子服正常停机，再移走 JAR 和同名的待更新版本，然后启动。插件会在正常停服时清理自身的时钟记录。避免使用热卸载或直接终止进程。
- 数据包通过 Paper 的启动阶段注册。调节和清理时钟涉及 26.2 的服务端实现，升级 Paper 后先在隔离服验证。若有其他插件或数据包同时改写同一环境光属性，需检查实际叠加效果。

## 数值的含义

取原版主世界天光和方块光都为零、无夜视和第三方光影的场景作为基准。设 x 为归一化环境光通道，g 为目标伽马，使用函数 `F(x,g) = x + g × (1 − (1 − x)^4 − x)`。把 `F(10/255,g)` 的目标限制到显示范围。在 256 个灰阶里，选取原版亮度 0%、25%、50%、75%、100% 的等权平均效果与目标最接近的灰阶。这五档的模型平均值等于 `F(x,0.5)`。

|目标|3|4.5|5|7.25|8|
|---|---|---|---|---|---|
|环境光|#2E2E2E|#4C4C4C|#585858|#AAAAAA|#D1D1D1|

服务器不会读取或改写玩家的伽马设置。上述平均值是标准测试档位的平均，不统计当前在线玩家。光照量化、场景材质、玩家自己的亮度和光影都会影响实际观感。下界和末地同样应用中性环境光，原来的环境色可能变化。插件不改时间、方块光照或生物生成条件，不向玩家施加夜视。

## 构建与核对

用 JDK 25 和 Maven 3.9 在 pom.xml 所在目录运行 `mvn package`。产物为 `target/FestivalLight-1.1.0.jar`。插件通过内置时间轴的灰度刻度和暂停的专用时钟设置颜色。日常调光不重新加载数据包，不安排每刻扫描玩家的任务。

本次在隔离的 Paper 26.2 build 133 上验证了从 1.0.1 升级、双客户端实时调节、跨维度、权限、无效输入、重启保存、写入失败回滚、无效文件回退、共享时钟和正常卸载。两台 26.2 客户端各记录 26 次环境光。目标 5 时，固定无光测试场景五档平均读数为 57.456，参照画面为 57.453，满刻度为 255。这组数据只适用于该测试场景。

[Paper 插件更新](https://docs.papermc.io/paper/updating/) · [Paper 数据包加载机制](https://docs.papermc.io/paper/dev/lifecycle/datapacks/) · [Mojang 环境光和世界时钟](https://www.minecraft.net/en-us/article/minecraft-java-edition-26-1)
