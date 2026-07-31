# Verity Ball

一个面向学习的 Minecraft Fabric 模组：把用户上传的角色图片处理成球形伙伴，并逐步加入互动、聊天和 AI 语音。

> 当前版本：0.1.0-alpha。这是公开测试版，建议先备份重要世界。

## 当前阶段

- Minecraft 1.21.1
- Fabric Loader 0.19.3
- Java 21
- 球灵可以作为物品拿在手上
- 对地面右键可放出球形实体
- 球形实体使用 24 × 16 的 UV 正球面
- 球形实体会持续自主寻路并滚动，不再长时间随机待机
- 与玩家相距超过 3 格时会跟随，进入 2 格后恢复自由滚动
- 与玩家相距超过 16 格时会传送到玩家附近的安全位置
- 可以从配置目录加载 1024 × 512 的外部 PNG 球面纹理
- 外部纹理更新后，游戏会自动热加载，无需重启
- 球灵实体、物品和世界存档会保留角色 ID
- 空手右键实体可将它收回

进入世界后，附近会自动生成一个演示球灵。物品栏中的球灵可以对着地面右键放出；切换到空手后，对着球灵右键即可收回。

项目内包含 Verity Ball Studio 本地客户端。它支持上传图片、调整位置与大小、实时旋转球体预览，并将生成的 1024 × 512 PNG 写入 Minecraft。

跟随手感可以在 `FollowPlayerGoal.java` 顶部调整，三个常量分别控制开始跟随、停止跟随和触发传送的距离。

## 运行

### 普通玩家安装

1. 安装 Minecraft Java Edition 1.21.1、Fabric Loader 和 Fabric API。
2. 把 `verity-ball-0.1.0-alpha.jar` 放入 Minecraft 的 `mods` 文件夹。
3. 启动游戏并进入世界。

### 开发环境

在项目目录执行：

```bash
./gradlew runClient
```

第一次运行会下载 Minecraft 开发所需文件，因此时间较长。

## 启动图片工作室

在 macOS 中双击项目根目录下的 `start-studio.command`，或者执行：

```bash
cd companion-client
npm start
```

然后打开 `http://127.0.0.1:4173/`。所有图片都在本机处理，默认不会上传到互联网。

## English

Verity Ball is an experimental Fabric mod that turns uploaded character images into rolling spherical companions. The current alpha includes a true UV sphere, autonomous rolling, player following, safe long-distance teleportation, item pickup and placement, external PNG skins, hot texture reload, and a local browser-based texture studio.

Requires Minecraft Java Edition 1.21.1, Fabric Loader, Fabric API, and Java 21.
