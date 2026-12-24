# BeautifyMe

一站式“服务器美化”插件：自动公告、计分板、Tab 页眉 / 页脚 / 玩家列表、BossBar、进服欢迎与上下线提示，并提供快捷发送标题与 ActionBar 的指令。

## 功能特性

- **自动公告**：按秒循环播放多条多行公告，支持富文本与占位符。
- **计分板**：可自定义标题与多行内容，按秒刷新。
- **Tab 列表**：页眉、页脚、玩家列表名称三部分可分别开关与配置。
- **BossBar**：可配置样式、颜色与文本，按秒刷新。
- **上线 / 下线 / 首次进服提示**：进服大标题、上线提示、下线提示、首次进服提示、上线公告可分别开关。
- **头顶信息**：前缀、后缀、名称下方信息（NameTag）分别可控。
- **玩家自定义**：拥有对应 `custom-permission` 的玩家可以在 `userdata/<玩家名>.yml` 中定义自己的公告、计分板、Tab 内容等。
- **玩家自助开关**：每个功能都可以由玩家或管理员用 `/bm toggle` 单独开关。
- **快捷广播**：`/bm title`、`/bm action-bar` 可向全服或单个玩家发送标题与 ActionBar。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| 服务端 | Paper（使用 paper-api 编译） |
| 前置插件 | TorosamyCore（必需） |
| 可选插件 | PlaceholderAPI（用于配置中的 `%变量%`） |

## 安装

1. 将 TorosamyCore 放入 `plugins/` 并启动一次服务端。
2. 将 `BeautifyMe.jar` 放入 `plugins/`。
3. 启动服务端，插件会生成 `plugins/BeautifyMe/config.yml`、`lang.yml` 与 `userdata/` 目录。
4. 按需修改配置，执行 `/bm reload` 生效。

## 指令

| 指令 | 说明 | 所需权限 |
| --- | --- | --- |
| `/bm reload` | 重载配置、玩家数据，并刷新在线玩家的计分板与 BossBar | `beautifyme.reload` |
| `/bm title <大标题> <小标题>` | 向全服发送标题 | `beautifyme.title.all` |
| `/bm title <大标题> <小标题> <玩家>` | 向指定玩家发送标题 | `beautifyme.title.single` |
| `/bm action-bar <文本>` | 向全服发送 ActionBar | `beautifyme.title.all` |
| `/bm action-bar-player <玩家> <文本>` | 向指定玩家发送 ActionBar | `beautifyme.title.single` |
| `/bm toggle <功能>` | 切换自己的功能开关 | `beautifyme.toggle.<功能>.self` |
| `/bm toggle <功能> <玩家>` | 切换指定玩家的功能开关 | `beautifyme.toggle.<功能>.other` |

`<功能>` 可选值：

| 功能 | 对应内容 |
| --- | --- |
| `broadcast` | 自动公告 |
| `scoreboard` | 计分板 |
| `header` | Tab 页眉 |
| `footer` | Tab 页脚 |
| `name list` | Tab 玩家列表名称 |
| `bossbar` | BossBar |
| `join broadcast` | 进服欢迎大标题 |
| `join motd` | 上线公告 |
| `join message` | 上线提示 |
| `quit message` | 下线提示 |
| `name tag prefix` / `name tag suffix` / `name tag below` | 头顶前缀 / 后缀 / 下方信息 |

## 权限

| 权限节点 | 说明 |
| --- | --- |
| `beautifyme.reload` | 重载插件 |
| `beautifyme.title.all` | 向全服发送标题与 ActionBar |
| `beautifyme.title.single` | 向单个玩家发送标题与 ActionBar |
| `beautifyme.toggle.<功能>.self` | 切换自己的功能开关 |
| `beautifyme.toggle.<功能>.other` | 切换他人的功能开关 |
| `beautifyme.custom.broadcast` 等 | 由配置中的 `custom-permission` 指定，决定玩家能否使用自定义内容 |

插件未在 `plugin.yml` 中声明权限，默认只有 OP 拥有；`custom-permission` 可在 `config.yml` 中改名，改名后以配置为准。

## 配置文件

| 文件 | 说明 |
| --- | --- |
| `config.yml` | 各功能的默认内容、刷新间隔与权限节点 |
| `lang.yml` | 开关与重载提示文本 |
| `userdata/<玩家名>.yml` | 每个玩家的开关状态与自定义内容 |

> 早期版本会在插件目录生成 `player-toggle.yml` 记录开关名单，当前版本改为把开关状态写入 `userdata/<玩家名>.yml`，该文件已不再被读取。

### config.yml

```yaml
broadcast:
  custom-permission: beautifyme.custom.broadcast
  enabled: true
  time: 300          # 单位：秒
  messages:
    - - '&6&m                    '
      - '&b欢迎来到服务器'
    - - '&e第二条公告'
      - '&e支持多行'

scoreboard:
  enabled: true
  time: 5            # 单位：秒
  custom-permission: beautifyme.custom.scoreboard
  board:
    title: '&6[ &e服务器 &6]'
    lines:
      - '&6 ▪ &6&l名称&f:&e%player_name%'
      - '&6 ▪ &6&l在线&f:&e%server_online%'

tab-list:
  header-enabled: true
  footer-enabled: true
  name-list-enabled: true
  custom-header-permission: beautifyme.custom.header
  custom-footer-permission: beautifyme.custom.footer
  custom-name-list-permission: beautifyme.custom.name.list
  time: 5
  header:
    - '&e欢迎 %player_name%'
  footer:
    - '&e官网 www.example.com'
  name-list: '&f%player_name%'

name-tag:
  time: 5
  enabled: true
  prefix: ""
  suffix: ""
  below: ""
  custom-permission: beautifyme.custom.name.tag

bossbar:
  enabled: true
  time: 5
  info:
    # SEGMENTED_6 / SEGMENTED_10 / SEGMENTED_12 / SEGMENTED_20 / SOLID
    style: SOLID
    # BLUE / GREEN / PINK / PURPLE / RED / WHITE / YELLOW
    color: YELLOW
    text: '&e公告内容'

join-broadcast:
  custom-permission: beautifyme.custom.join.broadcast
  enabled: true
  title: '&6&l欢迎'
  sub-title: '&e&l来到本服'

join-message:
  custom-permission: beautifyme.custom.join.message
  enabled: true
  message: "&e玩家 &f%player_name% &e加入了服务器"

quit-message:
  custom-permission: beautifyme.custom.quit.message
  enabled: true
  message: "&e玩家 &f%player_name% &e离开了服务器"

first-join-message:
  enabled: true
  message: "&e欢迎新玩家 &f%player_name% &e第一次来到本服"

join-motd:
  enabled: true
  custom-permission: beautifyme.custom.join.motd
  messages:
    - '&e&m                '
    - '&6 ▪ &e欢迎回来'
    - '&e&m                '

title-big-prefix: "<gradient:#EEC4A7:#FEDCEE>"
title-small-prefix: "<gradient:#EEC4A7:#FEDCEE>"
```

说明：

- `time` 均为刷新 / 播放间隔（秒）。
- `title-big-prefix` / `title-small-prefix` 会拼在 `/bm title` 的大标题与小标题前，支持 MiniMessage 语法（例如渐变）。
- 计分板、Tab、公告中的 `%xxx%` 为 PlaceholderAPI 变量，需要安装对应扩展才会被解析。
- 玩家拥有某项 `custom-permission` 时，插件会优先使用该玩家在 `userdata/<玩家名>.yml` 中配置的内容。

## 常见问题

**Q：执行 `/bm toggle` 提示“服务器没有启用该功能”？**
对应功能在 `config.yml` 中的 `enabled` 为 `false`，需要先开启。

**Q：玩家看不到计分板 / Tab？**
先确认功能已启用，再检查玩家是否自己关闭了开关（`userdata/<玩家名>.yml` 中的对应开关），或通知他重新执行 `/bm toggle`。

**Q：配置里的 `%player_name%` 显示为原样？**
需要安装 PlaceholderAPI 与对应扩展；`%player_name%` 来自 Player 扩展。

**Q：改玩家自定义内容后没生效？**
修改 `userdata/<玩家名>.yml` 后执行 `/bm reload`。

**Q：BossBar 出现多条或高度重复？**
`/bm reload` 会清理旧版本残留的 BossBar；如果仍然异常，重启服务器后再观察。

## 开源协议

[GPL-3.0 license](./LICENSE)