# 活动环境光 FestivalLight 1.0.0

本项目用于 Minecraft Java 26.2、Paper 26.2 build 133 和 Java 25。插件以单个 JAR 交付，首次启动即生效。没有配置文件、玩家命令或客户端依赖。

## 构建和部署

使用 JDK 25 与 Maven 3.9 运行 `mvn clean package`。将 `target/FestivalLight-1.0.0.jar` 放入目标 Paper 子服的 `plugins` 目录。发行文件额外标注了 `-paper26.2`，两者内容一致，只安装一份。完整重启后在日志中检查 `FestivalLight/ambient enabled | #959595`。无需热加载、单独安装数据包或分发资源包。卸载时正常停服，移走 JAR，再启动。

## 实现

LightBootstrap 使用 Paper 的 DATAPACK_DISCOVERY 事件注册 JAR 内的数据包，向 minecraft:universal 时间线标签追加一条常量轨道。该轨道只设置 minecraft:visual/ambient_light_color，不改写维度、群系、时钟、方块、区块光照或玩家状态。FestivalLight 在启用时检查数据包是否启用并记录结果。无逐刻任务、网络下载或逐玩家循环。

## 亮度含义

原版主世界环境光为 #0A0A0A。在 26.2 原版渲染、无方块光、无天空光、无特殊效果的中性灰条件下，按伽马 5 的亮度响应向上取整，得到单通道 149，固定色值 #959595。校准针对客户端亮度为 0 的暗部。服务器无法读取本地伽马。未对不同玩家判定阈值，原先伽马较高的画面也可能改变。使用独立光影或自定义时间线的世界需要单独验证。

## 检验

`mvn test` 会检查追加式标签、唯一视觉属性、固定色值和 26.2 数据包格式。在隔离服中可输入 `/datapack list enabled` 确认 FestivalLight/ambient 已启用，并在同一位置比较进服前后的暗部。 
