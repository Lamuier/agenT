# agenT

> 在原生 Android 应用中查看 Grok Build、Codex、DeepSeek API 与 Kimi Code 的用量和服务状态，查看 Grok Build 云端任务，并关注四家服务的公开重置公告。

**中文** | [English](README.en.md)

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg)

当前工程版本：**1.8.2**（`versionCode` 17）。本文描述当前源码，本次发布变更见 [CHANGELOG](CHANGELOG.md#182--2026-12-01)，安装包 ID 为 `com.lamuier.agenT`。

应用没有账号体系、自建后端、广告或分析 SDK。凭据和个人缓存保存在本机；查询直接发往各服务接口，公共重置公告通过匿名订阅读取。

## 功能与入口

| 页面 | 当前功能 |
| --- | --- |
| 概览 | Grok Build / Codex / DeepSeek / Kimi Code 信息卡、余额或额度与重置时间；DeepSeek 按币种分列总余额、赠送和充值；Grok Build 额度固定分别显示自有模型与其他模型两池 |
| 用量 | 四来源摘要切换、DeepSeek 原币种余额、Kimi Code 动态额度窗口与加量包；Grok Build / Codex 额度仪表、Token 四格指标、模型可按费用、输入加输出或全部 Token 排行并显示每百万 Token 费用、带图例的消耗节奏、等长对比图与 Grok Build 加密本机观察趋势；说明默认收起 |
| 任务 | Grok Build 云端任务，按仓库 / 状态 / 时间 / 来源分组；包括 Grok Bot、API、SDK、Remote Control 来源，已合并 PR 隐藏；顶部“+”打开 Grok Build 网页新建任务，对话在官方网页打开 |
| 重置 | 无需凭据即可查看 Codex、Claude、Antigravity（Gemini）与 Grok 的公开公告。切换服务查看公告数、日历和热力图，按周 / 自然月筛选。Codex 还支持订阅月 |
| 状态 | Grok Build、Codex、DeepSeek API 与 Kimi Code 官方组件、进行中的事件与历史；顶部与详情摘要分别显示最后更新时间和缓存标记，状态请求匿名，界面按配置显示 |

概览、用量和状态页仅展示已保存凭据的数据源；未配置的来源和切换项隐藏，仍可在「设置 → 服务连接 → Token 管理」添加。已保存但失效或刷新失败的连接继续显示；删除当前连接后自动选择其他已配置来源，全部未配置时显示统一配置入口。

DeepSeek API 和 Kimi Code 在「设置 → 服务连接 → Token 管理」使用官方 API Key 配置；Kimi Code 默认中国区，可手动选择国际区，与 Kimi 开放平台分开。余额与服务健康独立，缺失额度不会按零处理。这两家支持加密缓存、前台刷新及桌面组件按需后台更新；通知仍只覆盖 Grok Build 与 Codex。接口、字段口径及边界见 [官方来源接入](docs/official-providers.md)。

主导航可排序，手机底部导航保留滑动，宽窗口使用侧边导航。设置分为「服务连接 / 外观 / 通知 / 系统入口 / 通用」，支持中英文、浅深色、动态配色、显示时区和大字号；折叠屏支持左右 / 上下内容分区、任务列表与详情及安全弹窗，适配分屏和小窗；平板概览采用信息网格，任务提供完整详情，分类侧栏与明细栏按用途分配宽度。[折叠屏适配](docs/foldables.md)。设置页接入预测性返回。导航、筛选与滚动状态可恢复。

- **实时活动与提醒**：常驻展示 Grok Build 执行中及最近结束的任务，同时关注 Grok Build 与 Codex 的额度 / 状态，Codex 5 小时限额用完后显示重置倒计时；结束结果保留 15 分钟，可点“确认”清除当前结束任务提示。80% / 100% 阈值和刷新确认的 Codex 窗口重置分别提醒一次，提供默认关闭的猫语开关。DeepSeek 与 Kimi Code 不进入通知。原生实况和小米超级岛的最终展示由系统决定。[通知规则](docs/notifications.md)
- **系统入口**：七种多来源小组件（两种用量、五种状态），未配置隐藏，按空间自动布局与分页，支持样例预览和固定；4×3 用量组件单页列出全部来源，大标题突出用量最高的额度窗口，每个百分比都标明窗口名称；4×3 服务状态组件可在应用内选择总览列表、四格信号灯或异常置顶三种版式；小尺寸和大字号分页显示，桌面切换不发网络请求。DeepSeek 显示原币种余额，其他来源按实际额度显示用量条及重置时间。详见 [小组件](docs/widgets.md)。长按图标有 Token 管理、设置、概览、任务入口，快捷设置磁贴可打开概览。
- **触感反馈**：默认开启，可在「通用」关闭；选择轻触，进入前台自动刷新及手动刷新、保存、复制、删除成功后确认一次。自动刷新须有实际更新且同批查询完整成功；失败、纯缓存、定时轮询和后台同步保持静默，遵循系统设置。
- **刷新与离线**：恢复前台时检查新鲜度，刷新期间顶栏显示进度；前台通常五分钟、后台约十五分钟同步，临近 Codex 重置安排检查；失败回显缓存。加载失败仅短暂提示，页面不显示异常详情，保留缓存和重试入口。可关闭自动更新 Codex 用量，手动刷新与保存 Token 仍会查询。

冷启动并行恢复本地缓存，首帧后启动网络与系统入口维护；历史按页面与时段读取，图表复用绘制数据。性能采集及验证边界见[启动与性能](docs/performance.md)。

## 配置凭据

在「设置 → 服务连接 → Token 管理」选择要配置的服务。保存后默认遮罩，查看已保存 Token 需设备解锁；复制使用敏感剪贴板标记。不要向他人发送 Token，粘贴后清空剪贴板。

| 服务 | 凭据来源与填写 |
| --- | --- |
| Grok Build | 应用内 Windows 提取命令读取 `cursorAuth/accessToken`。Cursor 3.27 起该值以 `cursor-safe-storage:v1:` 加密保存在本机，命令用当前 Windows 用户解开后复制 JWT；已经是 JWT 的值会原样复制。数据库位于 `%APPDATA%\Cursor\User\globalStorage\state.vscdb` |
| Codex | Codex CLI 登录后的 `~/.codex/auth.json`（Windows 为 `%USERPROFILE%\.codex\auth.json`）；填写 `tokens.access_token`。工作区从 Token 中读取，不再单独填写 Account ID |
| DeepSeek API | 官方 API Key，只用于查询 `api.deepseek.com/user/balance`；不读取控制台登录态 |
| Kimi Code | 编程套餐 API Key，默认中国区 `api.kimi.com`，可改为国际区 `api.kimi.ai`；不能用 Kimi 开放平台密钥代替 |

不要填写 OpenAI 平台 API Key 来替代 Codex / ChatGPT 订阅 Token。失效或过期时更新原服务凭据。官方状态请求匿名且不发送凭据，界面按已配置来源显示；公共重置记录独立展示。

## 数据与使用边界

- 凭据仅发往相应固定官方域名；状态与公共重置请求不携带 Token。账号、用量、任务与个人重置记录经 Android Keystore AES-GCM 加密，不参与备份和设备迁移。
- 应用只缓存解析后的用量 / 任务摘要，不抓取任务完整对话；外链通过允许列表校验后交给系统浏览器。
- 重置页以 WhenReset RSS 的原帖为统计单位，并展示辅助来源补充的记录。公告保留适用对象，例如 Grok Bot 专属重置。数据范围、更新方式与来源见 [重置仪表盘](docs/ui.md#重置仪表盘)。
- 本机用量观察默认开启，记录 Grok Build 与 Codex 成功刷新时看到的累计值，加密保留最近 90 天。用量页只为 Grok Build 绘制 7 / 30 / 90 天趋势；Codex 不绘制该趋势，近期样本仍用于窗口节奏估算。跨周期、数值下降或缺测超过 30 分钟处断开。它不是完整每日 Token 消耗，限额百分比不能换算为 Token 数。可在「设置 → 服务连接」关闭采集（保留已有历史）或清空这两家的观察历史；过期日文件在下一次历史读取或采样写入时清理。[保存与删除规则](PRIVACY.md#本机用量观察)。
- 各服务当前用量通道没有本项目可保证的稳定性承诺。后台任务受系统节电与网络限制，不保证提醒精确到秒；仅支持 arm64，最低 Android 8.0。

完整数据处理与权限说明见 [隐私政策](PRIVACY.md)。

## 构建与文档

Mac / Linux 使用 `./build.sh`，Windows 使用 `.\build.ps1`。默认执行单元测试、Lint 与构建；Release 复用原签名并校验 APK。每次修改后重新导出 Release，正式发版包使用 App 名称与版本号，未归档包在同一包名后追加北京时间日期时间。环境、命名参数和签名配置统一见 [build.md](build.md)。

当前源码按用户要求统一使用 `release.keystore`（别名 `release`），与追程及安卓模板共用签名。旧 agenT 独立证书签名的安装包不能直接覆盖升级为此签名；正式迁移前应处理本地数据，构建脚本不会自动卸载或安装。

```sh
./build.sh --doctor
./build.sh
./build.sh --release
```

| 文档 | 内容 |
| --- | --- |
| [文档导航](docs/README.md) | 各主题的唯一维护位置 |
| [标准构建](build.md) | Mac / Linux / Windows 环境、检查、签名与导出 |
| [项目架构](docs/architecture.md) | 文件结构、数据流、接口和安全边界 |
| [界面与资源](docs/ui.md) | 返回、触感、圆环、图标和 JVM 验收 |
| [通知行为](docs/notifications.md) | 实时活动、去重、猫语与超级岛 |
| [隐私政策](PRIVACY.md) / [第三方声明](THIRD_PARTY_NOTICES.md) | 数据处理、权限与组件许可 |
| [变更记录](CHANGELOG.md) | 已发布历史与未发布增量 |

## 许可与联系

agenT 以 [MIT](LICENSE) 开源，是个人维护的非官方工具，与 Grok Build（原 Cursor）、OpenAI、DeepSeek 或月之暗面无隶属关系。问题与建议通过项目 GitHub issue 提交；使用前请阅读隐私政策与相应服务约定。
