# agenT

> A native Android app for usage and service status across Grok Build, Codex, DeepSeek API, and Kimi Code, with Grok Build cloud tasks and public reset announcements from four services.

[中文](README.md) | **English**

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B-green.svg)

Project version: **1.8.2** (`versionCode` 17). This README describes the current source; see the [1.8.2 release notes](CHANGELOG.en.md#182--2026-12-01). Package ID: `com.lamuier.agenT`.

There is no app account system, self-hosted backend, advertising, or analytics SDK. Credentials and personal caches stay on the device; queries go directly to provider endpoints, while public reset announcements use anonymous public feeds.

## Features and entry points

| Page | Current functionality |
| --- | --- |
| Overview | Grok Build / Codex / DeepSeek / Kimi Code cards, balance or quota and reset times; DeepSeek lists each currency’s total, granted and topped-up balance; Grok Build quota always shows separate own-model and other-model pools |
| Usage | Four-source summaries, DeepSeek balances in original currencies and Kimi Code dynamic quota windows / booster wallet; Grok Build / Codex quota dials, a four-cell token scorecard, model bars ranked by cost, input plus output, or all tokens, with cost per million tokens, labeled pace bars, equal-period comparison charts and Grok Build’s encrypted local observation trend; explanations stay collapsed |
| Tasks | Grok Build cloud tasks grouped by repository, status, time or source; includes Grok Bot, API, SDK and Remote Control; hides merged PRs; the top + action opens Grok Build on the web to create tasks, and conversations open on the official website |
| Resets | Browse public Codex, Claude, Antigravity (Gemini), and Grok announcements without credentials. Pick a service to see announcement counts, a calendar, and a heatmap by week or calendar month. Codex also supports subscription months |
| Status | Official Grok Build / Codex / DeepSeek API / Kimi Code components, ongoing incidents and history; top cards and detail summaries show each service's last update time and cache label; anonymous requests with visibility based on saved connections |

Reorderable navigation uses a bottom bar and swiping on phones, with a rail on wider windows. Settings are grouped into Service connections, Appearance, Notifications, System entry points and General. The UI supports Chinese / English, light / dark themes, dynamic color, display time zones, large fonts. Foldables use left/right or top/bottom content regions, task list/details and fold-safe dialogs, with support for split-screen and floating windows. Tablets add an information grid to Overview, complete task metadata and content-specific sidebar widths. See [foldable adaptation](docs/foldables.md). Settings use predictive back; navigation, filtering and scroll state can be restored.

- **Live activities and alerts:** ongoing Grok Build tasks and recently ended results, plus Grok Build and Codex quota and service attention items, with a reset countdown when Codex 5-hour quota is exhausted. Ended results remain for 15 minutes; tap Confirm to clear the currently displayed ended task messages. Quota thresholds and confirmed Codex window renewals trigger independent alerts. DeepSeek and Kimi Code are not included in notifications. Cat-speak is optional and off by default; native Live Updates and Xiaomi HyperIsland presentation depend on the system. [Notification behavior](docs/notifications.md)
- **System entry points:** seven multi-source widgets (two usage, five status), hiding unconfigured sources and adapting with paging, sample previews and pinning; Token management, Settings, Overview and Tasks shortcuts; an overview Quick Settings tile.
- **Haptics:** enabled by default, with a General switch. Light selections and one confirmation after a successful foreground-entry refresh, manual refresh, save, copy or delete. Foreground refresh must include a real update and complete successful queries; failures, cache-only checks, periodic polling and background sync stay silent. System preferences take precedence.
- **Refresh and offline display:** checks freshness on resume and shows progress in the app bar while refreshing. Generally refreshes every five minutes in the foreground and roughly fifteen in the background, with extra checks near Codex resets. Cached data remains available after failure. Load failures use a brief notice instead of inline exception details; cached content and retry actions remain available. Disable automatic Codex usage refresh while keeping manual refresh and token-save queries.

The 4×3 usage widget lists every source on one page, headlines the busiest quota window and labels each percentage with its window name. The 4×3 status widget offers three styles chosen in the app: summary list, signal tiles or alerts first. Smaller hosts and large text use manual paging without network requests. DeepSeek displays original-currency balances; quota sources retain independent meters and reset times. See [widgets](docs/widgets.md).

Cold startup restores local caches in parallel; network refresh and system-surface maintenance begin after the first frame. History is loaded for the visible page and range, and charts reuse drawing data. See [startup and performance](docs/performance.md) for measurement details.

Overview, usage and status list sources with saved credentials. Unconfigured cards and selectors are hidden; all sources remain available in Settings → Connections → Token management. Expired or temporarily unavailable saved connections remain visible. Deleting the current connection selects another configured source, while an empty dashboard offers one setup entry.

Configure DeepSeek API and Kimi Code API keys under Settings → Connections → Token management. Kimi Code defaults to China, with an explicit international region option; it is separate from Kimi Open Platform. Balance sufficiency is independent of service health, and missing quota stays unknown. Both support encrypted cache, foreground refresh and on-demand widget background updates; notifications stay limited to Grok Build and Codex. See [official provider integration](docs/official-providers.md) for endpoints and scope.

## Credentials

Open Settings → Service connections → Token management, then select the service to configure. Saved tokens stay masked; revealing them requires device unlock. Copies are marked sensitive where supported. Do not share tokens and clear the clipboard after pasting.

| Provider | Source and fields |
| --- | --- |
| Grok Build | In-app Windows commands read `cursorAuth/accessToken`. Since Cursor 3.27 that value is stored as `cursor-safe-storage:v1:`; the command decrypts it with the current Windows user and copies the JWT, or copies a plaintext JWT unchanged. The database is at `%APPDATA%\Cursor\User\globalStorage\state.vscdb` |
| Codex | `~/.codex/auth.json` after Codex CLI login (`%USERPROFILE%\.codex\auth.json` on Windows); use `tokens.access_token`. The workspace is read from the token, so Account ID is not entered separately |
| DeepSeek API | Official API key, used only for `api.deepseek.com/user/balance`; the app does not read a console session |
| Kimi Code | Coding-plan API key. China (`api.kimi.com`) is the default, with an explicit international option (`api.kimi.ai`); an Open Platform key does not replace it |

An OpenAI platform API key does not replace a Codex / ChatGPT subscription token. Update expired or invalid credentials from the corresponding provider. Official status requests remain anonymous and carry no token; their in-app visibility follows saved connections. Public reset records are shown independently.

## Data and limits

- Credentials go only to the corresponding fixed official domains. Status and public-reset requests carry no token. Accounts, usage, tasks and personal resets use Android Keystore AES-GCM and are excluded from backup and device transfer.
- Only parsed usage / task summaries are cached. Full task conversations stay on the official website; checked links open in the system browser.
- The Resets page counts original posts from WhenReset RSS and displays supplementary tracker records. Announcements retain their scope, including Grok Bot-only resets. See the [reset dashboard](docs/ui.md#重置仪表盘) for coverage, refresh rules, and sources.
- Local observation collection is enabled by default and records cumulative Grok Build and Codex values seen during successful refreshes, encrypted for the latest 90 days. The usage page charts only Grok Build, for 7 / 30 / 90 days. Codex has no observation trend; recent samples still feed window pace estimates. Lines break at period changes, decreases or gaps over 30 minutes. They are not complete daily token usage, and quota percentages cannot be converted to token counts. Disable collection while retaining existing history, or clear both services' histories, in Settings → Service connections. Expired daily files are removed on the next history read or sample write. See [retention and deletion rules](PRIVACY.en.md#local-usage-observations).
- Provider usage endpoints may change. Battery and network restrictions can delay background work and alerts; exact timing is not guaranteed. Android 8.0+ and arm64 only.

See the full [Privacy Policy](PRIVACY.en.md) for data handling and permissions.

## Build and documentation

Use `./build.sh` on macOS / Linux or `.\build.ps1` on Windows. Tests, Lint and build run by default; Release uses the existing signing key and validates the APK. Changes must be followed by a fresh Release export. Official APK names use the app name and version; unarchived builds append a Beijing-time build timestamp to the same base name. Environment, options and signing are documented in the canonical [build.md](build.md) (Chinese).

At the owner's request, current builds use the shared `release.keystore`, alias `release`, matching ScheduleTimeline and AndroidApkTemplate. APKs signed with the former independent agenT certificate cannot be updated directly with this signature. Handle local data before migration; the build scripts never uninstall or install the app automatically.

```sh
./build.sh --doctor
./build.sh
./build.sh --release
```

| Document | Contents |
| --- | --- |
| [Documentation index](docs/README.md) | Canonical topic locations (Chinese developer docs) |
| [Build guide](build.md) | Environment, checks, signing and artifacts |
| [Architecture](docs/architecture.md) | Files, data flow, endpoints and security |
| [UI and resources](docs/ui.md) | Back, haptics, rings, icons and JVM review |
| [Notifications](docs/notifications.md) | Live activities, deduplication, cat-speak and HyperIsland |
| [Privacy](PRIVACY.en.md) / [Third-party notices](THIRD_PARTY_NOTICES.md) | Data handling, permissions and licenses |
| [Changelog](CHANGELOG.en.md) | Published history and pending changes |

## License and contact

agenT is an unofficial, personally maintained tool under [MIT](LICENSE), with no affiliation to Grok Build (formerly Cursor), OpenAI, DeepSeek, or Moonshot AI. Use project GitHub issues for questions and suggestions; review the privacy policy and applicable service terms before use.
