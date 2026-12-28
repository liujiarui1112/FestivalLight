# 活动环境光 · FestivalLight

**1.1.0** · Minecraft Java 26.2 · Paper 26.2 build 133 · Java 25

在服务端调整暗处的基础亮度，保留昼夜变化。玩家用原版客户端即可看到效果，无需模组、资源包或夜视药水。

[下载插件 JAR](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.1.0/FestivalLight-1.1.0-paper26.2.jar) · [安装手册（Word）](https://github.com/liujiarui1112/FestivalLight/releases/download/v1.1.0/FestivalLight-1.1.0-guide.docx) · [在线说明](docs/v1.1.0/guide.md) · [本版发布页](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.1.0)

## 安装和升级

首次安装时把 `FestivalLight-1.1.0-paper26.2.jar` 放入 Paper 子服的 `plugins/` 目录。已有 1.0.1 时，将新版放入 `plugins/update/`，保留原有数据目录。完整重启后用 `/festivallight` 核对。

## 在游戏中调亮度

默认由 OP 或具有 `festivallight.admin` 权限的用户操作。控制台使用时省略开头的斜杠。

| 指令 | 效果 |
| --- | --- |
| `/festivallight` | 查询当前目标和环境光颜色 |
| `/festivallight 3` | 把全服暗部目标调到 3，对应 `#2E2E2E` |
| `/festivallight 4.5` | 使用小数微调，所有世界立即同步 |
| `/festivallight reset` | 恢复默认值 5，与 1.0.1 的目标一致 |

首次安装默认目标为 **5**。设置保存在 `plugins/FestivalLight/brightness.txt`，再次调整无需重启。主世界、下界、末地以及新加载的世界共用目标。插件不会改变方块光照、时间或刷怪条件。

目标值以原版五档亮度的平均观感为基准。服务器不读取或修改玩家的伽马值，个人亮度和光影会影响实际效果。目标约为 8.84 时暗部已接近全亮。设为 0 仍会覆盖环境光，恢复原版光照需正常停服并移走插件。

## 构建与验证

在仓库根目录使用 JDK 25 和 Maven 3.9 运行 `mvn clean package`，生成 `target/FestivalLight-1.1.0.jar`。当前实测环境为 Paper 26.2 build 133，升级服务端版本后请先在测试服验证。

[各版手册](docs/README.md) · [更新记录](CHANGELOG.md) · [JAR 校验值](SHA256SUMS.txt) · [手册校验值](docs/SHA256SUMS.txt) · [全部发布](https://github.com/liujiarui1112/FestivalLight/releases) · [仙建 Minecraft 项目目录](https://github.com/liujiarui1112/XAUAT-mod)
