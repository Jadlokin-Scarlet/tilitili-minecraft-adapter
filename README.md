# tilitili-minecraft-adapter

一个 Velocity 代理端插件，用于桥接 Minecraft 服务器与外部 HTTP 服务，捕获玩家事件并通过 webhook 转发。

## 功能

- **玩家事件捕获** — 监听玩家聊天、加入、退出、死亡事件，通过 HTTP webhook 推送
- **HTTP API** — 基于 Spark 框架提供 RESTful API，支持广播消息、私聊、白名单管理、查询玩家列表等
- **LuckPerms 集成** — 可选的白名单管理，通过 LuckPerms 权限组控制
- **可配置日志级别** — 支持 DEBUG / INFO / WARN / ERROR 级别控制
- **Plugin Message 通道** — 接收后端服务器发送的玩家死亡信息

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/v1/chat/broadcast` | 向所有玩家广播消息 |
| POST | `/v1/chat/tell` | 向指定玩家发送私聊消息 |
| GET  | `/v1/server` | 获取服务器信息 |
| POST | `/v1/server/whitelist` | 添加玩家到白名单（外部 HTTP API 优先，未配置时回退为 LuckPerms） |
| GET  | `/v1/players` | 获取在线玩家列表 |
| GET  | `/v1/players/all` | 获取所有玩家列表 |

## 命令

| 命令 | 权限 | 说明 |
|------|------|------|
| `/tma reload` | 默认有权限 | 重载插件配置 |

## 配置

插件首次运行会在 Velocity 插件数据目录生成 `config.yml`，编辑后执行 `/tma reload` 重载。

```yaml
http:
  port: 8080               # HTTP API 端口
re-http:
  url: "https://report.hookUrl.com"  # 玩家事件推送的 webhook 地址
luckperms:
  enable: true              # 是否启用 LuckPerms
  whitelistGroup: "wanjia"  # 白名单权限组名
whitelist-api:
  url: ""                    # 外部白名单 API 完整地址（如 http://127.0.0.1:8790/api/whitelist/add，为空表示未启用）
  api-key: ""                # 外部白名单 API 鉴权密钥（敏感信息，日志已脱敏）
log:
  level: "info"             # 日志级别: debug / info / warn / error
```

> `re-http.url` 默认值为 `https://report.hookUrl.com`，修改为实际地址后才会推送事件。

## 白名单渠道说明

- `whitelist-api` 配置完整（`url` 合法且 `api-key` 非空）时，`/v1/server/whitelist` 优先请求外部白名单 API；请求以 `POST` 发送至配置的完整地址，鉴权密钥通过请求头 `api-key` 携带，请求体为 `{"playerName":"..."}`。
- `whitelist-api.url` 为空或非法时，回退使用 LuckPerms 渠道（`luckperms` 配置保持不变）。
- `whitelist-api.url` 合法但 `api-key` 为空视为配置不完整，接口返回失败且不回退 LuckPerms，便于暴露配置错误。
- 修改 `config.yml` 后执行 `/tma reload` 生效；`api-key` 为敏感信息，日志与配置回显均以 `******` 脱敏展示。

## 玩家事件 Webhook

插件在玩家聊天、加入、退出、死亡时向配置的 webhook URL 发送 POST 请求，请求体为 JSON 格式：

```json
{
  "playerName": "baize",
  "eventType": "PlayerChat",
  "message": "<chat message>",
  "player": {
    "uuid": "4053f6a4-b240-371b-b6a9-94d4fd2072ac",
    "displayName": "baize",
    "op": false,
    "banned": false,
    "bannedTest": false
  }
}
```

## 编译

```bash
mvn clean package
```

## 依赖

- Velocity API 3.4.0-SNAPSHOT（provided）
- Spark 2.9.4（embedded，打包发布）
- LuckPerms API 5.4（provided，可选）
- Configurate YAML
- Gson
