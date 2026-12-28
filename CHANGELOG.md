# 更新记录

## [v1.1.0](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.1.0)

新增全服暗部亮度调节指令，支持小数、即时生效和重启保留。默认值 5 延续 1.0.1 的亮度。

- 用 `/festivallight` 查询，`/festivallight 3` 设置，`/festivallight reset` 恢复默认目标。默认由 OP 或具有 `festivallight.admin` 权限的用户操作。
- 全部世界共享目标。新加载的世界自动同步，无需玩家安装资源包或客户端模组。
- 设置写入 `plugins/FestivalLight/brightness.txt`。无效输入保持旧值，保存失败时尝试回滚。

## [v1.0.1](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.0.1)

改用五档客户端亮度的平均效果校准暗部，降低高亮度档画面过亮的问题。

## [v1.0.0](https://github.com/liujiarui1112/FestivalLight/releases/tag/v1.0.0)

内置环境光数据包，统一提高暗处可见度，无需客户端安装。
