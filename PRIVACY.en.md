# Privacy Policy

> This policy applies to the agenT Android app (package `com.lamuier.agenT`). [中文](PRIVACY.md) | **English**

**Effective date: 2026-12-01**

agenT is a local-first AI service usage app that displays Grok Build, Codex, DeepSeek API and Kimi Code usage, tasks, resets and service status on your device: it does not ship third-party analytics, ads, or crash SDKs, has no account system, and has no self-hosted backend. This is the full description of how data is handled.

The Chinese [PRIVACY.md](PRIVACY.md) is the canonical policy text.

## What we collect

**The developer collects no personal data.** The app processes credentials, caches and observations locally and sends authentication credentials to the corresponding official service to query data. Official services and third-party announcement sources can receive standard request information such as IP address and User-Agent; their handling is governed by their own policies.

## Data the app processes

| Data | Purpose | Storage | What the app sends or uploads |
| --- | --- | --- | --- |
| Grok Build Access Token | Query Grok Build account, usage and cloud task lists | Android Keystore AES-GCM encryption in app-private storage | Sent only as a credential to official Grok Build APIs |
| Codex / ChatGPT OAuth access token and workspace Account ID | Query Codex rate-limit windows | Android Keystore AES-GCM encryption in app-private storage | The token is sent only as authentication to `chatgpt.com/backend-api/wham/usage`. A saved Account ID is preferred; otherwise the workspace claim is read from the token and sent as `ChatGPT-Account-ID`. The header is omitted when the token has no such claim |
| DeepSeek API key, Kimi Code API key and region | Query balances or subscription quotas | Android Keystore AES-GCM encryption in app-private storage | Sent only to the corresponding fixed official endpoints (see dedicated sections below) |
| Account alias | Local account label. New accounts store a fixed name, token updates keep the existing name, and the screen no longer collects one | Android Keystore AES-GCM encryption | Not uploaded |
| Grok Build / Codex usage summaries (plan, quota, percentages, windows and reset times, Credits, per-model tokens, Grok Bot weekly quota and similar fields) | UI, widgets, notifications and offline display | Android Keystore AES-GCM encrypted cache of parsed summaries | Summaries and raw responses are not uploaded |
| Local usage observations (parsed numbers, UTC timestamps, period boundaries and reset times) | Observation trends and conditional pace estimates | Android Keystore AES-GCM encryption in the no-backup directory | Not uploaded; see [Local usage observations](#local-usage-observations) for controls and retention |
| Cloud task summaries and local observation / acknowledgement state (name, status, source, branch, PR link, line changes and observation times) | Tasks and live activities; avoid repeated notices | Android Keystore AES-GCM encrypted cache isolated by account and credential revision | Local observations and acknowledgements are not uploaded; full task conversations are not fetched |
| Legacy personal Codex reset history, subscription anchor day and latest window observation snapshot | Storage compatibility, subscription-month filters and window reset alerts | Android Keystore AES-GCM encryption, isolated by user / workspace identity digests | Not uploaded |
| Public Grok Build / Codex / DeepSeek / Kimi service status (components, states and incident summaries) | Status, Overview, widgets and notifications | Latest successful result cached in plaintext in app-private storage | Public requests include no token, API key or Account ID |
| Public reset announcements / observations | Reset statistics, lists and heatmaps | Parsed public fields cached in plaintext in app-private storage | Anonymous requests include no token, Account ID or personal records |
| UI / notification preferences, widget page preferences and reminder deduplication identifiers | Preserve settings and avoid repeated alerts | App-private SharedPreferences and Jetpack DataStore; these settings and deduplication metadata are unencrypted and contain no token | Not uploaded |

## Local usage observations

Collection is **enabled by default**. Successful live Grok Build / Codex usage requests can record parsed numbers, UTC timestamps and period information; cached displays and failed requests produce no samples. Records are isolated by service and a one-way account identity digest and contain no raw tokens or complete responses. Collection reuses existing foreground, notification and widget refreshes and adds no polling.

Observations are stored by UTC day and kept encrypted for the latest 90 days. Samples in the same five-minute bucket and quota window are coalesced when values have not decreased, with at most 1000 points per daily file. Expired daily files are removed on the next history read or sample write. Records use Android Keystore AES-GCM encryption in the app-private no-backup directory. The usage page charts only Grok Build, for 7 / 30 / 90 days. Codex has no observation trend; recent samples still feed window pace estimates. DeepSeek and Kimi Code are not written into this observation history.

Disable collection or clear history in Settings → Service connections. Disabling keeps existing history and invalidates earlier in-flight collection; clearing deletes both services' observation histories and invalidates in-flight collection. Removing an account or credential clears all observations for the corresponding service. An identified same-account token renewal preserves history; a credential update that changes identity clears that service's history.

Observations reflect cumulative values seen during successful refreshes and cannot serve as complete daily consumption or reset-event details. Trend lines break at period changes, decreases or gaps over 30 minutes. Conditional estimates are computed on-device from sufficient fresh continuous samples; quota percentages cannot be converted to token counts.

## Reset records and retention

In the foreground, the app anonymously reads public reset announcements for Codex, Claude, Antigravity (Gemini), and Grok. Charts count original WhenReset posts, so multiple posts may cover the same reset. Three supporting trackers provide additional records and corroborating sources. The app caches each source's latest successful public announcement data and update time and keeps that cache when a refresh fails. Reset credit announcements record public grants. Check the corresponding account for your personal credit balance.

Up to 500 legacy personal Codex reset events remain encrypted for compatibility but are no longer displayed; the subscription anchor day is still used for filtering. Usage sync only overwrites the latest window observation for confirmed window-reset alerts and no longer appends renewal, balance or credit-event history. Reset reminders and quota-threshold reminders store deduplication identifiers locally, each retaining at most the latest 500 entries.

Current usage, task and public-status caches preserve the latest successful results and update after subsequent successful queries. UI / notification preferences and reminder deduplication metadata remain local. The reset page offers no manual registration and never executes or redeems official reset credits. See [Data controls](#data-controls) and [Uninstall](#uninstall) for deletion rules.

## Where data goes

| Request | Host / endpoint | Authentication |
| --- | --- | --- |
| Grok Build account, usage and tasks | `api2.cursor.sh`, `cursor.com` | Usage requests use a bearer token. Account and task requests to `cursor.com` use a `WorkosCursorSessionToken` cookie containing the token and the user ID from its subject claim |
| Codex usage | `chatgpt.com/backend-api/wham/usage` | Codex token, plus a saved Account ID or the workspace claim read from the token |
| Official Grok Build / Codex / DeepSeek / Kimi status | `data.x.ai` (Grok Build, with fallback to `status.cursor.com` when the status summary is unavailable or lacks matching components), `status.openai.com`, `status.deepseek.com`, `status.moonshot.cn` | No token, API key or Account ID |
| Third-party public reset announcements | `whenreset.dev/api/reset-feed`, `codex-resets.com/api/v1/resets`, `claude-resets.com/api/resets`, `antigravity-resets.com/api/v1/resets` | Anonymous, with parameters for public service selection, pagination or conditional caching |

Credentials are sent only to the corresponding service and are not attached to public-status requests, public-reset requests or web links. The app's own HTTP clients require HTTPS, forbid cleartext and reject redirects.

Task conversations, PRs, official status pages and public reset sources pass an allowlist check before opening in the system browser. Public announcements may link to path-validated X or Twitter posts and fixed tracker pages. Web requests use the browser's login state and are governed by the browser's and website's data policies.

The app uploads no personal credentials, records or analytics to developer-operated servers or to third-party announcement sources.

## DeepSeek API and Kimi Code

API keys, Kimi region, credential revision and the latest account usage response are encrypted locally with Android Keystore AES-GCM. They are excluded from backup and device transfer, logs, reports and saved UI state. Revealing a saved key requires device unlock; copied keys use the sensitive clipboard flag. Replacing a key or region starts a new account cache; deleting a connection removes its key and account cache.

DeepSeek keys go only to `api.deepseek.com/user/balance`. Kimi Code keys go only to the explicitly selected `api.kimi.com/coding/v1/usages` or `api.kimi.ai/coding/v1/usages`, with no automatic region fallback. The app does not read cookies, browser sessions, desktop credentials or OAuth sessions. Public status requests to `status.deepseek.com` and `status.moonshot.cn` carry no key; their public caches contain no credentials.

These sources refresh in the foreground, after user actions, and when relevant widgets are installed. Widget jobs use the existing roughly fifteen-minute system schedule and request only configured sources and installed widget data types. Paging reads cache only; widget jobs stop when no widgets remain. Notification alert scope is unchanged. Page preferences store only widget and source IDs. The fixed console links `https://platform.deepseek.com/` and `https://www.kimi.com/code/console` open in the system browser without app keys.

## Data security

- Credentials, aliases, private usage / task caches, personal reset history and local usage observations are encrypted with non-exportable keys managed by Android Keystore. Hardware protection depends on the device and is not guaranteed on every device. Public caches, ordinary settings and reminder deduplication metadata are held in app-private storage.
- The app sets `allowBackup=false` and `fullBackupContent=false`, and excludes SharedPreferences and Jetpack DataStore (`files/datastore`) from cloud backup and device transfer through `data_extraction_rules.xml`. Local observations use `noBackupFilesDir`; credentials and private records are not exported through app backup or device transfer.
- Revealing a saved token requires device unlock. While plain-text tokens are shown, `FLAG_SECURE` blocks screenshots, screen recording and Recents thumbnails.
- Unsaved token drafts stay only in memory to continue editing after configuration changes. Closing the form, changing services, updating credentials or ending the editing session removes them; drafts are not written to saved state, disk or logs.
- On Android 13+, copied tokens are marked sensitive. The system manages the clipboard; clear it after pasting.

## Permissions

| Permission | Purpose |
| --- | --- |
| `INTERNET` | Request official account, usage, tasks and status, and third-party public reset announcements |
| `ACCESS_NETWORK_STATE` | Detect network availability |
| `USE_BIOMETRIC` / `USE_FINGERPRINT` | Fingerprint / lock-screen verification before revealing tokens |
| `POST_NOTIFICATIONS` | Live activities, quota threshold alerts and Codex window reset reminders |
| `RECEIVE_BOOT_COMPLETED` | Restore notification refresh scheduling after boot |
| `POST_PROMOTED_NOTIFICATIONS` | Request native Live Update promotion on Android 16+; the system decides presentation |

AndroidX also merges `com.lamuier.agenT.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, a signature-level internal broadcast permission that does not read personal data. Haptics use the system feedback API without a vibration permission.

## Data controls

| Action | Effect on local data |
| --- | --- |
| Disable observation collection in Settings → Service connections | Stop appending observations and keep existing history; service queries still follow their refresh settings |
| Clear observation history in the same location | Delete Grok Build and Codex observation histories and invalidate in-flight collection; subsequent samples follow the collection switch |
| Delete a Grok Build account | Delete that account's credentials and usage / task caches, and clear all local Grok Build usage observations |
| Delete the Codex credential | Delete credentials, usage cache, legacy personal reset records, subscription settings, window observation snapshots and all local Codex usage observations; unrelated public-reset cache remains |
| Delete a DeepSeek API or Kimi Code connection | Delete the corresponding credentials and private usage / quota cache; unrelated public-status caches remain |
| First launch after an upgrade that cleans up the retired Antigravity personal usage connection | Delete the locally saved Antigravity grant and quota cache, plus old usage-page and widget selections that pointed at that source. Cleanup runs on the device |
| Confirm ended task messages in live activities | Save local acknowledgement state and clear the corresponding notices; existing task records remain in the task list |

Deleting local credentials does not revoke provider tokens; manage revocation in the corresponding service. The public reset announcement cache is independent of personal service connections. Clearing app data or uninstalling removes that cache, ordinary settings, and reminder deduplication metadata.

## Uninstall

Uninstalling deletes this app's local accounts, tokens, caches, observation history and settings. Manage provider-token revocation and the system browser's login state in the corresponding service and browser.

## Changes

Material policy changes will update the effective date and both language versions and be recorded in [CHANGELOG.en.md](CHANGELOG.en.md) (canonical Chinese: [CHANGELOG.md](CHANGELOG.md)).

## Contact

Contact the developer through this project's [GitHub issues](https://github.com/Lamuier/agenT/issues).
