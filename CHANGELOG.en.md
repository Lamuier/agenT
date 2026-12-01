# Changelog

[中文](CHANGELOG.md) | **English**

The Chinese [CHANGELOG.md](CHANGELOG.md) is canonical.

## 1.8.2 — 2026-12-01

> Version decision: 1.8.1 → 1.8.2 as specified by the maintainer, with `versionCode` increased from 16 to 17. The package ID, signing certificate, and local data format support in-place upgrades from builds signed with the same certificate.

- Rename Cursor to Grok Build in the app, notifications, and localized widgets. Existing account and cloud task connections carry over. The Status page recognizes both current and legacy component names.
- Browse public Codex, Claude, Antigravity (Gemini), and Grok announcements without credentials. Switch services to view period counts and heatmaps. WhenReset RSS provides the primary announcements, with three trackers for cross-checks and additional records. Charts count original posts from the primary feeds, and Grok Bot-only announcements identify their scope.
- Each announcement source refreshes and caches independently. A failed refresh retains the last successful result. Update the bilingual privacy policy and related documentation.

## 1.8.1 — 2026-11-20

> Version decision: 1.8.0 → 1.8.1 (`Z` patch, `versionCode` 15 → 16). Token management no longer asks for a Cursor account alias or a ChatGPT Account ID, and this adds no business capability. Saved local names, saved Account IDs, the package ID, original signing key and permissions stay compatible, so existing installs upgrade in place.

- Token management no longer collects a Cursor account alias or a ChatGPT Account ID. A new Cursor account uses a fixed local name, and replacing its token keeps the saved name. When no Account ID is saved, Codex reads the workspace claim from the access token and sends it; a saved Account ID keeps priority until the token is replaced.

## 1.8.0 — 2026-11-16

> Version decision: 1.7.4 → 1.8.0, with `versionCode` increased to 15. Token and model analysis can rank by all tokens. This is a compatible user-visible capability, so it is at least a minor (Y) release. The package ID, original signing key, permissions and data format are unchanged, so existing installs upgrade in place.

- Token and model analysis can rank by all tokens. Model bars sort and scale by the sum of input, output, cache read and cache write, the same total as the Tokens column on Included Usage. A model that does not report cache writes counts that category as zero. A missing input, output or cache read stays unknown and sorts after known values. By cost and by input + output stay available.

## 1.7.4 — 2026-11-15

> Version decision: 1.7.3 → 1.7.4 (`Z` patch, `versionCode` 13 → 14: this release is a compatibility fix with synced documentation and tests, introducing no new user-visible business capabilities while preserving full compatibility for package ID, original signing key, and persisted data).

- Adapt DeepSeek public status requests (`status.deepseek.com`) on the app side by fragmenting the initial unfragmented TLS `ClientHello` into two standard TLS handshake records (with a single fallback to unmodified TLS on pre-response non-timeout handshake failures), resolving premature handshake resets for compact single-record `ClientHello` packets without affecting other endpoints, connection pooling, or system certificate verification.

## 1.7.3 — 2026-11-14

> Version decision: 1.7.2 → 1.7.3 (`Z` patch, `versionCode` 12 → 13: this batch consists solely of bug fixes, accessibility/tablet/foldable layout fixes, state synchronization, dead-code cleanup, and build/verification alignment with no new user-visible capabilities and full backward compatibility for package ID, original signing key, and persisted data).

- Fix Kimi Code legacy `TIME_UNIT_SECOND` window duration parsing failing with `ArithmeticException` due to repeating decimal truncation; convert exact multiples of 60 seconds to minutes.
- Cap quota-threshold reminder deduplication keys (`reminded_thresholds_*`) to the latest 500 cycles, matching reset reminder deduplication and updating privacy documentation.
- Fix tablet overview equal-height card grid locking historical row heights across content changes, font scaling, or column switches by computing intrinsic row heights per layout pass.
- Fix TalkBack reading the per-million token cost description instead of the actual price in Usage at a glance, allow dismissing `FoldSafeModal` by tapping outside the card when dismissible, and pin the Codex reset explanation dialog's link-failure message outside the scroll container so it remains visible.
- Rename `@string/selected` to `@string/label_selected` to avoid overriding Compose UI's private accessibility resource, and remove retired `PercentDisplayMode` dead code and unused resources.
- Complete `AppPreferencesDataStore` preference mirroring, exclude `datastore` in `data_extraction_rules.xml`, and fix cold-start DataStore preference fallback being skipped when `system_locale_migrated` exists; set `AgenTWidgetJobService` to `exported="false"` and isolate `UiReviewPreferenceHold` to the Debug source set.
- Sync ongoing notifications and widgets when deleting the last Cursor account or refreshing tasks, and reschedule `RESET_JOB_ID` when a new Codex reset deadline is observed.
- Add a one-time completion marker for `RetiredProviderCleanup` on cold start, avoid redundant `RemoteViews` inflation in system entry previews, add failure backoff to `WidgetPreviews`, and align `build.ps1` with `-Doctor`, pre-build keytool verification, ELF 16 KiB `PT_LOAD` segment checks, and build report fields.

## 1.7.2 — 2026-11-08

> Version decision: 1.7.1 → 1.7.2, with `versionCode` increased to 12. Since Cursor 3.27 the access token is stored encrypted, and the Windows extraction commands now decrypt it with the current user before copying the JWT. Pasting the ciphertext asks for that step. This is a compatible fix without a new business capability: the app still accepts the same JWT, so this is a patch (Z) release. The package ID, original signing key, permissions and data format are unchanged, so existing installs upgrade in place.

- The Windows commands that read a Cursor access token now open the `cursor-safe-storage:v1:` value stored since Cursor 3.27. They use the current Windows user's system key and copy only the JWT to the clipboard, without writing it to a file. A plaintext JWT already in the database is copied unchanged. Pasting the encrypted value into the app asks for that decryption step.

## 1.7.1 — 2026-11-08

> Version decision: 1.7.0 → 1.7.1, with `versionCode` increased to 11. This release fixes the ANR caused by the widget refresh button, stalled automatic refresh, one failing source discarding the whole pass, and footers wrongly marked cached, and improves widget picker previews and light / dark / dynamic color repaint. These are compatible fixes and styling improvements without new business capabilities, so this is a patch (Z) release. The package ID, original signing key, permissions and data format are unchanged, so existing installs upgrade in place.

- The system widget picker now shows what each widget really looks like: all seven widgets have preview images drawn by the real widget renderer with sample data (no account data or credentials), in Chinese and English, light and dark; the 2×2 preview matches the picker's aspect ratio so HyperOS no longer crops its update time off the bottom. Previously Android 12+ only showed a four-cell text layout with hard-coded numbers, so the HyperOS launcher gave no idea of the widgets' actual appearance. If the widget appearance changes without regenerating the previews, a unit test fails and asks for them to be regenerated.
- AppWidgets fully support DayNight and Android 12+ dynamic color references (`RemoteViews` dual-color attributes), seamlessly switching between light and dark themes immediately on launcher theme changes without waiting for background application broadcasts.
- Complete color resources across values, values-night, values-v31, and values-night-v31 with consistent outlines and typography, improving wallpaper adaptation and contrast.
- Fix the app being killed after tapping the widget refresh button. Widget clicks arrive as foreground broadcasts that must be returned within 10 seconds, but 1.7.0 held them for up to 15 seconds. When a source was slow, the process was killed as an ANR at the 10-second mark and that refresh was lost (seen twice on a HyperOS 4 device). The broadcast is now held for at most 7 seconds with a first paint at 5 seconds; the job scheduled alongside it repaints once slow sources return.
- Fix automatic refresh stalling. The periodic job asked the system to reschedule whenever any source came back incomplete, so failures piled up into exponential backoff: on a real device it ran only every four-plus hours and automatic refresh had been stalled for a day and a half. No widget job asks the system to reschedule any more; an incomplete periodic run waits for the next period. After upgrading, the periodic job is rescheduled once to clear the old backoff.
- An incomplete one-off refresh is retried after one minute and again after five minutes, then left to the periodic job. Previously the same request retried indefinitely and forced a refetch of every source each time. One tap forces at most one fetch; a later pass joins requests that are still in flight. The `AgenTWidget` log names the sources an incomplete pass missed and why (HTTP status, exception class, timeout, or cancelled elsewhere), without account data.
- During widget and background notification refreshes, a failing source now only affects itself. Previously, an exception thrown outside a source's request handling, or a shared in-flight request cancelled by another caller, cancelled every other source and discarded the whole pass without repainting. Such a source now keeps its cache and is logged while the others update normally; only cancelling the pass itself stops it. An unreadable encrypted cache for one connection likewise shows a storage error for that connection only. A background repaint pass waiting on a slow source now yields to the refresh button: on a real device one status endpoint's TLS handshake took over 40 seconds, and a tap during that time queued behind it and only showed results after 21 seconds. Tapping now makes the background pass paint what it has and release the refresh lock at once, so the forced refresh starts immediately.
- The widget footer is no longer dragged to "cached" by a single source. Sources without data (for example, Codex needing its connection updated) are ignored, and cache younger than nine minutes counts as "updated". As long as any source is fresh, the 4×3 board footer shows the latest update and appends the sources still on old cache, for example "Updated 16:38 · DeepSeek cached 14:41". Previously, while the DeepSeek status handshake kept failing, the whole footer stayed at "14:41 cache" and looked as if nothing had refreshed. Only when every source is past the fresh window is the whole footer marked cached, with the oldest time.

## 1.7.0 — 2026-10-23

> Version decision: 1.6.0 → 1.7.0, with `versionCode` increased to 10. This release adds a one-page 4×3 usage board and three switchable 4×3 status styles, moves Cursor official status to `status.x.ai`, and fixes widget refresh, light / dark repaint, light-theme readability and the tablet overview layout. New user-visible capabilities alongside fixes require at least a minor (Y) release. The package ID, original signing key, permissions and data format are unchanged (the status widget style is a new preference), so existing installs upgrade in place.

- Cursor official status now reads the public `status.x.ai` data (`data.x.ai/status` summary, incidents and uptime). Only a Cursor group, ids `cursor` / `cursor-*`, or a name that starts with Cursor and is not followed by a letter are counted, so Grok, API and other services are not treated as Cursor. `info` stays operational, `disruption` is degraded performance and `outage` is a major outage. Until those components are published, the app keeps using `status.cursor.com`.
- Light widgets darken pale secondary text and the card stroke, and the 4×3 cards gain an edge, so they stay readable on a light wallpaper.
- Widgets that follow the system theme redraw after a light or dark mode change. While the process is alive, a configuration change repaints from cache immediately; otherwise the next push uses the mode at that time. The locale wrapper previously pinned the night mode from process start, so widgets stayed dark after night mode was turned off.
- Tablet overview cards in the same row now share a height, and a short last row keeps the column width. Usage at a glance and service status use an about 320dp summary column on wide windows, leaving the rest for details. The side navigation is vertically centered.
- The 4×3 usage widget becomes a one-page board: a headline shows the busiest quota window (for example "Codex 5h · 100% used") with its reset time, and each source gets one row where every percentage is labelled with its window and drawn as a bar; the title reads "Quota used". DeepSeek shows only currency and amount, noting granted / topped-up for a single currency, without the "balance available" text.
- The 4×3 status widget gains three styles: summary list, signal tiles and alerts first, switchable under the preview in Settings → System entry points; placed widgets redraw immediately. Alerts first names the incident, how long it has lasted and the affected components.
- When the host is too small or text is above 130%, both 4×3 widgets keep the paged layout.
- Fix widget refresh: tapping the refresh button now finishes the forced refresh inside that broadcast (up to 15 seconds). Previously, once the broadcast ended, HyperOS stopped the job that had just been scheduled and cut background network access, so requests waited for timeouts and the widget took about 40 seconds to update. "Refreshing…" is no longer wiped by cache repaints before the result arrives, and the fallback job no longer fetches again what the tap just fetched. The periodic job now runs only in the last five minutes of each 15-minute period, and scheduled refreshes skip only cache younger than nine minutes. Previously the due run was often skipped as "still fresh", leaving widget data more than half an hour old. A slow source is drawn from cache first and repainted when it returns.
- A broken widget or size skips only that cell without interrupting other widgets. A job stopped by the system no longer releases the execution slot twice. Fix a JobScheduler deadlock where pending force-refresh flags blocked later refreshes, newly configured Codex credentials not invalidating cached snapshots, and guard against null broadcast pending results.

## 1.6.0 — 2026-10-19

> Version decision: 1.5.0 → 1.6.0, with `versionCode` increased to 9. This release redesigns the usage widget: with three sources, Cursor own-model and other-model quotas become ring gauges and a single-currency DeepSeek balance gains a granted / topped-up split ring, alongside corrected public repository and topic documentation. New user-visible widget fields and presentation require at least a minor (Y) release. The package ID, original signing key, permissions and data format are unchanged, so existing installs upgrade in place.

- Correct the repository description and topic docs so the public description covers Cursor, Codex, DeepSeek API and Kimi Code. Fill in the credential table, status summaries, usage panes, endpoint list, and the status and console addresses the app may open. The privacy policy now states that the usage page charts local observations for Cursor only; recent Codex samples remain for window pace estimates.
- On a wide 4×3 usage widget, three sources use three equal-height columns. Cursor shows separate own-model and other-model gauges; each quota becomes a ring gauge with the percentage centred and a single caption line (name and short reset time) below; a single-currency DeepSeek balance shows its total on a granted / topped-up split ring, column notes are dropped, and the update time sits at the bottom.

## 1.5.0 — 2026-10-19

> Version decision: 1.4.1 → 1.5.0, with `versionCode` increased to 8. This release adds per-model cost per million tokens on Cursor usage and changes the visible DeepSeek overview, widgets, reset calendar, Tasks label and token-management controls, while removing experimental Google Antigravity support and the Codex local observation trend. New user-visible capability together with interface changes requires at least a minor (Y) release. The package ID and original signing key stay the same; existing Cursor, Codex, DeepSeek API and Kimi Code connections and data can be upgraded in place. The app deletes local Antigravity data on the first launch after upgrading, without a new signature, permission or manual migration of the remaining data.

- Each Cursor usage model shows its cost per million tokens. The figure divides that model’s reported cost by the sum of input, output, cache read and cache write tokens. A model that does not report cache writes counts that category as zero. It is not an official unit price; a missing cost, input, output or cache read, or a zero token total, stays unknown.

- The DeepSeek overview lists each currency’s total, granted and topped-up balance, with a separate balance-availability label. Codex usage no longer shows the local observation trend; window pace estimates remain. The Tasks tab is marked Cursor-only. Token management chips show an icon for each of the four providers. Daily reset frequency uses a Sunday-aligned calendar with both counts on each day.

- Widget layout follows the number of sources on the page. One source fills its row. Three usage sources keep two columns above a full-width balance or quota row. Three status sources stack across the full width so long component names and incident titles are not cut in half. Four sources stay in the four-card summary.

- Remove Google Antigravity support, including the remote-task entry, unavailable status notice, experimental direct usage, token management and widget source. The first launch after upgrading deletes the locally saved Antigravity grant, quota cache and usage-page or widget selections that pointed at that source, and no longer sends those credentials to Google. Cursor, Codex, DeepSeek API and Kimi Code connections and data stay in place.

## 1.4.1 — 2026-10-18

> Version decision: 1.4.0 → 1.4.1, with `versionCode` increased to 7. Material Design 3 Expressive motion and accessibility styling optimizations, cold start deadlock compatibility fix, Jetpack DataStore modernization and kotlinx.serialization refactoring without adding independent business features qualify as a patch (Z) release. Package ID, original signing key and on-device data remain compatible.

- Align with Google Material Design 3 and Modern Android Development (MAD) specifications:
  - **Material 3 Expressive motion and accessibility semantics**: refine `Motion.kt` spring physics parameters (`spatial` and `expressivePress`), enrich chart and legend accessibility semantics (`mergeDescendants`, `contentDescription`), and ensure minimum touch target sizes.
  - **Official Splash Screen API & Deadlock Fix**: adopt `androidx.core:core-splashscreen` with `Theme.AgenT.Starting`, calling `installSplashScreen()` and `setKeepOnScreenCondition` for standardized cold launch transitions on Android 12+; decouple splash screen condition from first-frame draw to eliminate startup deadlock with a 2-second safety fallback.
  - **Jetpack DataStore preferences**: add `AppPreferencesDataStore` to asynchronously sync theme, haptics, notification and dashboard preferences via transactional coroutines and Flow.
  - **kotlinx.serialization type-safe parsing**: integrate the official Kotlin serialization plugin and status DTO adapters to replace boilerplate manual JSON parsing.

## 1.4.0 — 2026-10-18

> Version decision: 1.3.0 → 1.4.0, with `versionCode` increased to 6. DeepSeek API and Kimi Code usage and official status feeds, experimental direct Antigravity usage and task entry points, multi-source adaptive paging across all seven widgets, and Codex 5-hour exhausted reset countdowns in live activities add compatible user-visible capabilities alongside a full-project review, bug fixes and performance optimizations. Keep the package ID, signing identity and existing data compatible.

- Complete full-project review, bug fixes and performance optimizations: cache Keystore keys and decrypted account, credential, usage and task snapshots in memory by ciphertext and revision with automatic invalidation on update or clear; move account-switch persistence and cache reads off the main thread, coalesce widget and notification cache pushes during multi-source refreshes, memoize theme schemes, reset period filters and date formatters, and reuse heatmap paths and widget line-height measurements. Fix out-of-order stale revision writes, unordered notification deduplication eviction, backward clock-skew refresh freezes, fractional OAuth expiry timestamps, responsive widget paging steps and single/dual-pane settings back navigation, with regression test coverage.

- Add a reset countdown to live activities when Codex 5-hour quota is exhausted: ongoing notifications, Android Live Updates and expanded Xiaomi HyperIsland cards display the remaining time until reset (with formal and cat-speak copy in Chinese and English) alongside a native countdown chronometer; reaching zero switches to awaiting-reset confirmation and hides the timer without claiming recovery before refresh.

- Add experimental Antigravity usage queries directly from Android with imported OAuth JSON or an access token, supported grant renewal, account verification, model-group quota windows and reset times. Integrate overview, usage, connection management and widget paging; hide unconfigured usage. Permission failures and unmeasured responses retain cache without reporting model availability as 100% remaining. No bundled OAuth client secrets, new notification sources or public health feed.

- Extend all seven widgets to Cursor, Codex, DeepSeek API and Kimi Code. Hide unconfigured sources; adapt to one, two or four cards with independent manual paging and source-specific navigation. Share encrypted caches and in-flight requests, with roughly fifteen-minute background refresh only for installed widget data types. Paging reads cache only; global status covers every configured source and never treats missing or stale data as all healthy.

- Hide unconfigured sources from overview, usage and status while keeping every source in connection management. A single summary fills the width; deleting the current connection selects another configured source, and an empty dashboard offers one setup entry. Expired, invalid or temporarily unavailable saved connections remain visible for recovery.

- Add DeepSeek API balance and Kimi Code subscription quota, scoped official service status, and overview / usage / connection controls. Includes Kimi region selection, legacy and current usage formats, exact amounts, encrypted offline cache and foreground refresh; credential revisions reject responses from replaced or deleted connections. The new sources cover in-app pages and widgets without expanding notification alerts.

- Add an Antigravity service switch to Tasks with the shared task-card surface and phone/tablet panes. Open official Remote Control for tasks and execution status without requiring Cursor credentials, provide connection guidance and preserve native task-page state. Add an explicit unavailable status feed and official support entry, plus usage viewing instructions and feasibility limits. Antigravity usage supports experimental direct access as described above; tasks remain on the website and alerts are not added. Update bilingual documentation and privacy policies, with link, missing-credential, state-restoration, large-text and tablet regression coverage.

- Reorganize both privacy-policy versions and consolidate the data inventory across local observations, task acknowledgements, public caches, preferences, multi-source credentials and reminder deduplication. Document default collection, disabling / clearing, service-wide deletion, the 90-day query range and expired daily-file cleanup on reads / writes, plus browser-request boundaries and data controls, and synchronize both READMEs, architecture, performance and documentation maintenance guidance.

## 1.3.0 — 2026-10-14

> Version decision: 1.2.0 → 1.3.0, with `versionCode` increased to 5. Dual-service Usage dashboards, encrypted local observations and comparisons, reset charts and task-result acknowledgement add compatible user-visible capabilities, alongside startup and foreground-refresh improvements. Keep the package ID, signing identity and existing data compatible.

- Improve cold startup and application performance: initialize Keystore on demand, restore caches in parallel on IO, and refresh system surfaces after the first frame. Load history by service and visible range, reuse decoded days and chart paths, suspend invisible-page clocks, and share Codex requests and widget redraws. Add isolated performance tests, explicit emulator verification and Baseline / Startup Profiles while preserving cache isolation, refresh cadence and alerts.

- Turn Resets into a compact dashboard with numeric cards, a record composition ring, daily bars and a heatmap sharing theme colors. Collapse announcement text and move data definitions into a fold-safe help dialog, preserving period/date selection, expansion, cache and retry. Charts count supplied API records without inferring quota-window refreshes or account redemptions.

- Turn Usage into a compact dashboard with independent quota dials, a four-cell token scorecard, horizontal model ranking, axes and sample selection for observed trends, and equal-period comparison bars. Collapse explanations and condense pace/window details; label quota usage and elapsed cycle time directly, replacing the black cycle tick with a themed diamond. Preserve filters, exact values, cache states, large text and fold-aware layouts; add live-data and first-viewport validation.

- Remove inline load errors from Overview, Usage, Tasks, Resets and Status. Failed refreshes preserve cached content, timestamps and retry actions, with a brief generic notice that omits IP addresses, ports and exception details. Avoid repeating persistent failures and keep available trends visible when history reads fail; add cached/empty states, retry and notice regression coverage.

- Rebuilt Usage with compact dual-service summaries and independent service states. Added token categories, model sorting and exact details, equal-length historical comparisons, and encrypted 90-day local observations. Conditional pace estimates require fresh continuous samples; gaps, resets and unknown fields remain explicit. Added collection controls, privacy documentation and parsing, sampling, interaction and rendering regression coverage, plus opt-in live-token verification of the API, parsing, cache and Usage screen without recording credentials or raw responses.

- Restore the top + action on Tasks to create tasks on Cursor Agents through validated Custom Tabs. Keep it available without credentials, with expired tokens, during loading or errors, and for empty or merged-only lists; add entry and URL regression coverage.

- Move status freshness from the detail footer into each service summary and add it to the top Cursor / Codex cards. Show the full date and time in the selected display time zone, preserve cached timestamps and labels, and allow wrapping on narrow screens and with large text.

- Keep ended task messages in live activities for 15 minutes and add a Confirm action to native notifications, Live Updates and expanded Xiaomi HyperIsland cards. Persist acknowledgement of the displayed results while preserving task history, running tasks and other alerts; prevent polls, restarts and stale buttons from replaying or clearing new results. Expiry refresh requires no network, with retention and action regression coverage.

- Improve automatic refresh on foreground entry / return: coordinate startup and polling, show app-bar progress, and confirm once with haptics after complete successful queries with a real update. Fresh-cache skips, failures, periodic polling and background sync remain silent; discard confirmation after leaving the foreground. Preserve cached content and page state, avoid refreshes on settings dismissal, and add completion, cache, cancellation and UI regression coverage.

- Update project agent guidance and Mac / Linux / Windows artifact naming: official APKs use `AppName-Version.apk`, and unarchived builds append a Beijing-time timestamp to the same base name. Read the app name from default resources; keep checksums, mappings and build reports aligned, retaining history and rejecting collisions.

## 1.2.0 — 2026-10-13

> Version decision: 1.1.0 → 1.2.0, with `versionCode` increased to 4. Tablet information grids, full task details and foldable interactions add compatible user-visible capabilities. Keep the package ID, signing identity and existing data compatible.

- Display API regular resets (`regular`) and reset credit grants (`banked`) on the reset page, Overview and heatmap, with separate counts and colors; exclude legacy local history. Remove registration, credit details and renewal statistics, and stop appending inferred 5-hour / weekly renewal events. Preserve independent window reminders and legacy private storage compatibility; improve spacing and narrow / large-text period wrapping, with a cache upgrade and full refetch for legacy caches that may lack grants, plus API pagination, cache migration and UI regression coverage.

- Fix widget meter proportions diverging from their numeric quotas. Render independent Cursor, Codex 5-hour and weekly bar images, preserving fractional percentages and quota colors; add pixel-proportion and RemoteViews reapply regression checks.

- Reorganize local agent guidance around project facts, engineering boundaries, validation, delivery and version / Git decisions. Consolidate duplicate rules and sync reusable conventions to the APK template with generator validation.

- Use version + Beijing-time build timestamps for regular Release APKs and version-only names for official packages. Align Windows history retention and collision rejection, with naming and export consistency regression tests.

- Reorganize tablet screens around their content: a three-column Overview grid with quotas, tasks, resets and service health; full task metadata; component grids; wider usage / calendar panes; and a roughly 280dp settings sidebar. Add portrait, landscape and wide-window rendering and interaction checks.

- Adapt foldables and large screens using official Android, Xiaomi, vivo, OPPO and Samsung guidance: book and tabletop regions, dual service panes, task list/details, reset overview/calendar and settings categories/content, with a safe single-pane fallback.
- Correct hinge coordinates after navigation and app bars; handle zero-width folds, opaque hinges, short windows and large fonts. Keep Token and confirmation dialogs clear of folds, retaining secure windows and in-memory editing drafts.
- Add posture, resizing, state restoration and rendered UI regression coverage; document official sources and validation limits.

## 1.1.0 — 2026-10-12

> Version decision: 1.0.1 → 1.1.0, with `versionCode` increased to 3. This batch adds settings, system entry points and interaction features, and also changes the signing identity. The signing migration would normally require a major compatibility change; publish as 1.1.0 at the user's explicit request and retain `com.lamuier.agenT`.

**Signing migration:** Release builds now use `release.keystore` (alias `release`, certificate SHA-256 `5342F38CB24B950ED3B7112EC82C151B98A7ACBE67A1FA2EA3D0AA9F79C36FF3`). Installations signed with the former independent agenT certificate cannot be updated in place. Test builds already signed with the shared certificate can upgrade normally. Save any needed tokens and local records before migrating; uninstalling clears on-device data.

- Update Material 3 Expressive styling, adaptive navigation, saved page state, categorized settings, wide layouts and predictive back while retaining secure token management.
- Add optional haptics, enabled by default, with confirmation only after successful manual operations and complete batch refreshes; respect system preferences.
- Add dynamic colors for new Android 12+ installations, Android 13+ system app-language synchronization, large-font support and safe fold regions.
- Add the overview Quick Settings tile, overview / tasks shortcuts, widget previews and pinning, plus clearer notification and live-update permission states; retain all seven widget providers.
- Always show Cursor's own-model and other-model quota pools separately; remove the combined-display setting and retire its stored preference.
- Restore local accounts and both providers' caches before showing the first content frame. Remove the app loading screen and spinner; preserve refresh scheduling and recover to an actionable page after local restore errors.
- Rework 4×3 usage widgets with grouped cards, parallel Codex windows, reset / update times and content regions that fill available height. Use larger type on larger launchers and compact layouts where needed.
- Rework 4×3 status widgets with provider columns, independent incident summaries, issue priority and explicit remaining counts; remove repeated prefixes and the oversized badge.
- Use monitoring wording by default and territory patrol wording for cat-speak throughout ongoing notifications, native live activities and HyperIsland, with matching localized body and short copy.
- Use lazy task / reset details, accessible date selection, configuration-aware resources and Android 8-compatible date handling.
- Add shared macOS / Linux build tooling and portable Windows signing paths, preflight and artifact checks for certificate / private key, package, permissions, CRC and 16 KiB alignment; preserve historical artifacts.
- Consolidate documentation and legacy resources, refresh privacy / attribution information, and add documentation, native UI / RemoteViews and first-frame regression checks.

## 1.0.1 — 2026-10-11

> Version decision: 1.0.0 → 1.0.1. This batch adds user-visible capabilities and would normally be a minor release under SemVer. Release as 1.0.1 at the user's explicit request, increment `versionCode` to 2, and retain the package ID and signing identity.

- Unify the Cursor / Codex dashboard, service connections, and token management. Overview, Usage, Status, and widgets show both providers; one secure sheet handles credentials and device-unlock-gated reveal / copy. Launcher shortcuts open Token management and Settings
- Use Overview / Usage / Tasks / Resets / Status navigation with provider badges, narrow-screen scrolling, and custom order. Remove the standalone Billing tab, route legacy links to Usage, and preserve cost, cycle, and quota information
- Rename Assistant status monitor to Live activities. Ongoing notifications, Android Live Updates, and HyperIsland show creating / running Cursor tasks and completed, failed, or expired results with a Tasks shortcut. Keep ended results for one hour without extending retention or replaying history on first sync. Observation times share the encrypted account / credential-revision cache. Sync every five minutes in the foreground, roughly fifteen in the background; stale running states become sync-pending
- Combine quota, service, and task attention rows, show the primary state with +N, and keep all expanded details. Prioritize severe incidents and exhausted quota; stale cached incidents never become new failures. Use clear low-quota, maintenance, issue, and sync-pending copy without ongoing usage numbers or amounts, while preserving channel IDs, switches, permissions, and one-shot deduplication
- Add an opt-in Cat-speak setting, with formal copy by default and localized notification, live chip, island, quota-alert, and renewal templates. Sixteen style / state icons cover eight states; composite v7 references add a + badge. Update the launcher to the robot-cat hugging a blue energy orb, including its monochrome themed icon
- Add an on-by-default Auto-update Codex usage switch. Turning it off stops automatic polling and periodic widget requests while preserving manual refresh and token-save requests. Improve foreground freshness, near-reset checks, queued forced refresh, and background window checks; retain cached data on failures
- Add Codex reset management and confirmed-window renewal alerts. Report weekly, calendar-month, or subscription-month statistics with official detail, local observations, and user records; support registration, filtering, classification, and deletion. Encrypt and isolate history by user / workspace; neither lower balances nor expired timers prove redemption or renewal, and the app never redeems resets
- Add public read-only reset records and a weekly-column, seven-row calendar heatmap with 3 / 6 / 12-month windows, source filters, date details, and original-post links. Group by display time zone; public rows do not count as personal use and blank cells do not prove no resets. Send no credentials, skip forecasts / pending plans, and support pagination, deduplication, offline cache, ETag, and rate-limit backoff
- Include Grok Bot, API, SDK, and Remote Control Cursor tasks with repository / status / time / source grouping. Label private local workers without machine pools as Remote Control, omit merged PRs from Tasks, and open conversations through official Custom Tabs
- Load and filter the complete official Codex Web / API / CLI / desktop / extension status feed, marking incomplete components as unknown. Show both providers across usage / status widgets and improve compact layouts, number hierarchy, progress, and larger-font adaptation
- Fix process-wide Cursor account-write races, JWT base64url padding, and public-reset cache failures; reject invalid ETags. Keep Debug review entry points unexported, use isolated credential preferences / keys, restore language / time-zone / theme settings, and improve token validation and localization
- Align privacy and technical documentation with credential backup / transfer exclusions, official API and public-data boundaries, and current notification / artwork behavior. Add usage-heatmap feasibility notes; Debug review code stays out of Release APKs
- `versionCode=2`, `versionName=1.0.1`

## 1.0.0

> Version decision: agenT uses a new package ID and launches as an independent product at 1.0.0 instead of inheriting the older Cursor app's version sequence.

- Bring Cursor and Codex capabilities into one Android app, `agenT`. Existing Cursor usage, billing, tasks, status, notifications, and widgets remain available
- Add a Codex usage surface with encrypted ChatGPT OAuth token storage, 5-hour / weekly / additional rate-limit windows, plan and reset credits, plus an encrypted offline cache
- Use the independent package ID `com.lamuier.agenT` to avoid conflicts with the older Cursor / Codex apps. Credentials from the old apps are not migrated automatically
- Rename the app and release artifacts to agenT and provide a dedicated launcher icon and monochrome themed icon
- `versionCode=1`, `versionName=1.0.0`

## 2.8.3

> Version: 2.8.2 → 2.8.3. This release changes how the split Overview ring looks when one pool is used up. No new capability and no breaking change, so a patch bump under SemVer.

- Overview split ring: when one pool is used up and the other still has quota, only the remaining pool is shown, with a note naming the exhausted pool. This cycle no longer switches to the combined total
- `versionCode=29`, `versionName=2.8.3`

## 2.8.2

> Version: 2.8.1 → 2.8.2. This release fixes status links opening in an external browser; they now open in an in-app Chrome Custom Tab, matching Tasks. No new capability and no breaking change, so a patch bump under SemVer.

- Official status and incident links open in an in-app Chrome Custom Tab, matching the Tasks tab
- `versionCode=28`, `versionName=2.8.2`

## 2.8.1

> Version: 2.8.0 → 2.8.1. This release fixes widgets overwriting local account storage from a separate process, failed usage-history looking empty, boot coroutines, and fail-fast secure writes. No new capability and no breaking change, so a patch bump under SemVer.

- Widgets share the app process so a stale widget-process SharedPreferences copy cannot overwrite account ciphertext or usage cache
- Failed usage-history loads show an error and Reload on the Usage tab instead of looking like an empty window
- Boot / app-update notification restore uses the application coroutine scope
- Usage widgets bind donut, refresh, and details from kind flags instead of an `else` that swallows new sizes
- Account-migration cleanup writes now fail fast, matching other secure preference commits
- `versionCode=27`, `versionName=2.8.1`

## 2.8.0

> Version: 2.7.0 → 2.8.0. This release adds 4×1 / 4×2 / 2×2 status widget sizes. Backward-compatible new capability, so a minor bump under SemVer.

- Status widgets add 4×1 wide bar, 4×2 card, and 2×2 square; existing 2×1 mini bar and 4×3 detail card remain
- Added Overview ring color notes (`docs/overview-ring-colors.md`)
- `versionCode=26`, `versionName=2.8.0`

## 2.7.0

> Version: 2.6.2 → 2.7.0. This release auto-collapses the split Overview ring when the own pool is exhausted, adds 15-minute widget background refresh, and syncs widgets after the app loads live data. Backward-compatible new capability, so a minor bump under SemVer.

- When Overview uses the split ring and the own pool is exhausted while the third-party pool still has quota, this cycle switches to the combined ring and reverts next cycle
- Desktop widgets now refresh on a 15-minute background schedule; opening the app and loading latest usage/status also pushes the widgets immediately
- Pull-to-refresh keeps only the content indicator; the toolbar refresh button spins only when tapped, so the two animations no longer appear together
- `versionCode=25`, `versionName=2.7.0`

## 2.6.2

> Version: 2.6.1 → 2.6.2. This release restores the split-ring cycle legend, keeps the shorter arc visible while breathing, and restyles cycle dates. No new capability and no breaking change, so a patch bump under SemVer.

- Overview split ring: restore the inner-ring cycle-percent legend, matching combined total mode
- Overview billing cycle sits on the same center axis as the ring: remaining time as the lead line, date range as caption, without the list-row title, chip, or divider
- Overview cycle dates split from the reset clock: `09/09 — 10/09` above, `23:15 GMT+8` below
- Display dates use slashes (`09/09`, `2026/12/01`); storage and APIs stay ISO with hyphens
- Overview split ring: keep the shorter arc on top so its breath is visible instead of popping when the longer arc covers it
- `versionCode=24`, `versionName=2.6.2`

## 2.6.1

> Version: 2.6.0 → 2.6.1. This release keeps the longer Overview split-ring arc from covering the shorter one. No new capability and no breaking change, so a patch bump under SemVer.

- Overview split ring: own-pool and third-party arcs breathe in opposite phase so the longer one no longer covers the shorter one
- `versionCode=23`, `versionName=2.6.1`

## 2.6.0

> Version: 2.5.7 → 2.6.0. This release adds an Overview ring style switch and searchable time-zone picking. Backward-compatible new capability, so a minor bump under SemVer.

- Settings adds an Overview ring option: keep the default split own / third-party outer ring, or restore the original combined total-usage ring (center shows total usage and health; legend is usage / cycle)
- Settings keeps only Follow system in the time-zone list; other zones are chosen through a search box
- `versionCode=22`, `versionName=2.6.0`

## 2.5.7

> Version: 2.5.6 → 2.5.7. This release keeps the Overview billing-cycle dates from being ellipsized by the remaining chip. No new capability and no breaking change, so a patch bump under SemVer.

- Overview billing cycle is two lines: title + remaining chip on the first, full-width start/end on the second; the range shows the timezone offset once at the end (`09-09 — 10-09 15:41 GMT+8`) instead of `09-09 GMT+8 — 10-…`
- The Billing tab cycle card uses the same range label
- `versionCode=21`, `versionName=2.5.7`

## 2.5.6

> Version: 2.5.5 → 2.5.6. This release shows Overview own-pool and third-party usage on one outer ring (both arcs start at the same point and the later one covers the overlap) with billing-cycle progress on the inner ring. No new capability and no breaking change, so a patch bump under SemVer.

- Overview hero outer ring draws own (`autoPercentUsed`) and third-party (`apiPercentUsed`) together from 12 o'clock; where they overlap, the arc drawn later covers the earlier one; the inner ring is still billing-cycle progress
- The legend lists own and third-party; cycle dates and remaining time stay in the row under the rings
- `versionCode=20`, `versionName=2.5.6`

## 2.5.5

> Version: 2.5.4 → 2.5.5. This release adjusts the status widget recent-incident line and indicator. No new capability and no breaking change, so a patch bump under SemVer.

- Status detail widget recent-incident row now shows the affected component and time instead of the incident title; ongoing events and scheduled maintenance still use the official title
- Status mini bar / detail card replace the progress ring with a color status indicator (ok / degraded / outage / maintenance); usage widgets still use a progress ring
- `versionCode=19`, `versionName=2.5.5`

## 2.5.4

> Version: 2.5.3 → 2.5.4. This release removes the Overview plan-quota card. No new capability and no breaking change, so a patch bump under SemVer.

- Overview no longer shows the one plan / used / remaining quota card; quota mix remains on the Usage tab
- `versionCode=18`, `versionName=2.5.4`

## 2.5.3

> Version: 2.5.2 → 2.5.3. This release aligns Overview and Usage plan-quota numbers. No new capability and no breaking change, so a patch bump under SemVer.

- Overview quota tiles are now plan quota / used / remaining, sharing the same official numbers as the Usage quota mix
- The Usage quota mix is normalized to the plan quota: included + in-quota bonus + remaining = Overview plan quota; bonus outside the plan is listed separately
- When the period `limit` is missing, both surfaces fall back to the plan `includedAmount`
- Own-pool / third-party token costs stay on Overview as their own row, labeled as estimates rather than plan quota
- `versionCode=17`, `versionName=2.5.3`

## 2.5.2

> Version: 2.5.1 → 2.5.2. This release fixes status widgets opening the wrong tab. No new capability and no breaking change, so a patch bump under SemVer.

- Tapping the status mini or details widget opens the app on the Status tab; usage widgets still open Overview
- Works when the app is already in the background (`singleTask` / `onNewIntent`)
- `versionCode=16`, `versionName=2.5.2`

## 2.5.1

> Version: 2.5.0 → 2.5.1. This release adjusts existing usage-level thresholds and warning conditions. No new capability and no breaking change, so a patch bump under SemVer.

- “Watch usage” now starts at 80% to match notification alerts
- The same warning also appears when usage percent is ahead of billing-cycle progress (90% / 100% remain “almost out” / “exhausted”)
- `versionCode=15`, `versionName=2.5.1`

## 2.5.0

> Version: 2.4.0 → 2.5.0. This release adds a display time zone and English UI. Backward-compatible user-visible capability, so a minor version bump under SemVer.

- Settings can switch the display time zone (default: follow system). Absolute times on screen include a GMT offset and are converted to the selected zone
- The Tasks tab no longer lists merged branches (`prStatus=merged` or `isPrMerged`)
- English UI: default resources are Simplified Chinese. Settings can choose Follow system / Simplified Chinese / English. Follow system shows English on English devices and falls back to Chinese otherwise
- English docs added (`README.en.md`, `PRIVACY.en.md`, `CHANGELOG.en.md`, `docs/technical.en.md`). Chinese docs remain primary
- `versionCode=14`, `versionName=2.5.0`

## 2.4.0

> Version: 2.3.0 → 2.4.0. This release adds Tasks grouping and includes cloud tasks started from Grok Bot. Backward-compatible user-visible capability, so a minor version bump under SemVer.

- Tasks tab can group by repository / status / time / source. Groups collapse, and the choice is stored on device
- Task list and relative times sort by latest activity / update / create descending
- Cloud task list requests include `include_sources` (including `BACKGROUND_COMPOSER_SOURCE_GROK_BOT`). Sources the website hides by default (Grok Bot / API / SDK) appear in the list
- Task cards show a source chip. Grok Bot tasks are highlighted, and the header shows the Grok Bot count
- `versionCode=13`, `versionName=2.4.0`

## 2.3.0

> Version: 2.2.1 → 2.3.0. This release adds Grok Bot weekly quota on Overview / Usage. Backward-compatible user-visible capability, so a minor version bump under SemVer.

- Grok Bot weekly quota: calls Cursor `DashboardService/GetSandUsageStatus` and shows weekly percent used plus reset countdown on Overview and Usage
- This quota is independent of monthly Cursor-model / other-model pools. Hidden for enterprise shared pools, when the feature is off, or when the cap is 0
- Failures of this API (including 401/403) do not affect spend or percent usage. Overage still uses existing on-demand
- Usage tab history token totals: switch calendar month vs billing cycle, both with previous/next (up to 12 windows), via `GetAggregatedUsageEvents` with `startDate` / `endDate`
- History windows estimate Cursor-model / other-model share from token cost (not official independent quota percents). Official two-pool percents remain current-cycle only. Failures do not affect current-cycle usage
- `versionCode=12`, `versionName=2.3.0`

## 2.2.1

> Version: 2.2.0 → 2.2.1. Overview quota cards and token cards layout polish. No new capability, no breaking change, so a patch bump under SemVer.

- Overview quota card is three columns: plan quota, own-pool spend, and third-party pool cost, aligned with the token card below. Spend is split by model—Composer / Grok / Auto in the own pool, other third-party models in the third-party pool. Shows “—” when token details are unavailable
- Input / output / cache token half-width cards merge into one full-width card with three equal columns
- `versionCode=11`, `versionName=2.2.1`

## 2.2.0

> Version: 2.1.0 → 2.2.0. Usage tab adds per-model token details for the current billing cycle. Backward-compatible user-visible capability, so a minor version bump under SemVer.

- Token usage: calls Cursor `DashboardService/GetAggregatedUsageEvents` and shows total input / output / cache tokens, total cost, and sorted per-model rows on Usage
- Token API failure does not affect spend or percent usage. Old caches without the field show a temporary-unavailable hint; a successful refresh writes the encrypted usage cache
- `versionCode=10`, `versionName=2.2.0`

## 2.1.0

> Version: 2.0.0 → 2.1.0. Adds the Tasks tab (list overview, Chrome Custom Tabs for the official conversation) and customizable tab order. Backward-compatible user-visible capability, so a minor version bump under SemVer.

- Tasks tab: Cursor cloud tasks (background agents) for the current account—name, status (creating / running / finished / error / expired), repo and branch, PR status (tappable), line diffs, files changed, model, and last activity
- Tapping a task opens the official Agents conversation in Chrome Custom Tabs. Full chat uses the browser login, so the app is not limited to the first prompt
- “Open Cursor Agents on the web” and “View PR” also use Custom Tabs after an allowlist check
- Main tab order is customizable in Settings (move up / down, restore default). The current tab moves with the order. Order is stored on device
- Task data reuses the existing Access Token session (same auth as billing). No extra credentials. Updates with silent foreground refresh and manual refresh. Encrypted on-device cache supports offline display
- Parsing is resilient: missing fields or new server enums fall back to placeholders without breaking other tabs
- `versionCode=9`, `versionName=2.1.0`

## 2.0.0

> Version: 1.3.2 → 2.0.0. Includes a package-name change and other breaking changes. Installed users cannot overlay-upgrade; on-device data is not migrated. Major bump under SemVer (planned 1.4.0 was not shipped).

**Breaking changes (read before upgrading)**

- The older Cursor app changed its package ID. Android treats this as a new app: **you cannot overlay-install over the old package**. Uninstall the old app first
- Old-package on-device data is not migrated: encrypted accounts (Access Token), widget and notification prefs, and local caches are removed with uninstall. This app sets `allowBackup=false`, so system backup/restore also does not apply. Add the Access Token again after install
- Placed usage/status widgets, shortcuts, and notification permission must be set up again after reinstall
- Display name changed from “CursorUsage” to “Cursor Assistant” (launcher, top bar, and splash)

**Other changes**

- Status tab: official Cursor availability (overview, components, active incidents, scheduled maintenance, recent history) from Statuspage public JSON (`status.cursor.com/api/v2`). No Access Token
- Status home-screen widgets: 2×1 mini bar and 4×3 detail card, sharing refresh scheduling with usage widgets. No Access Token; usable without an account
- Usage load failure still allows the Status tab so you can read official incident copy
- Incident cards and “Open official status page” may only open `status.cursor.com` / `stspg.io`
- The older Cursor app aligned its repository, Release artifacts, code identifiers, and theme names under one brand. Old `CursorUsage-v*` artifacts are cleaned on package
- `versionCode=8`, `versionName=2.0.0`

## 1.3.2 (preview)

> Preview GitHub Release (marked Pre-release, not Latest). Promoted to stable after real-device verification.

- Compliance: added `PRIVACY.md` and `THIRD_PARTY_NOTICES.md`; README Privacy section links to them
- Fix: network User-Agent no longer hardcodes `1.10`; uses `BuildConfig.VERSION_NAME` (debug builds append `-debug`)
- Build: `build.ps1 -Release` cleans old `CursorUsage-v*` artifacts in `dist/`
- Build: `compose.ui.tooling.preview` moved from `implementation` to `debugImplementation`
- `versionCode=6`, `versionName=1.3.2`

## 1.3.1

- Security: `FLAG_SECURE` while an Access Token is shown in plain text
- Security: copy Access Token via `ClipboardManager` with `EXTRA_IS_SENSITIVE` on Android 13+
- Security: Gradle wrapper `distributionSha256Sum` pin
- Security: `KeystoreCrypto` decrypt uses an existing key only; missing keys fail immediately
- Dependencies: Compose BOM `2024.12.01` → `2026.08.00`, plus other AndroidX updates

## 1.3.0

- Static app shortcuts (Android 8.0+): View Access Token, Manage Cursor account, Settings
- `MainActivity` is `singleTask` and handles `onNewIntent` so shortcuts work when the app is already in the background
- `ShortcutAction` parses shortcut intent actions
- `versionCode=4`, `versionName=1.3.0`

## 1.2.0

- Redrawn app icon (AI usage visual)
- Android 17 Live Update uses `Notification.MetricStyle` on API 37+; API 36 keeps `ProgressStyle`
- Live Update semantic colors on API 37+
- Network security config enables ECH on API 37+ and forbids cleartext
- `build.ps1` Release packaging fixes
- `versionCode=3`, `versionName=1.2.0`

## 1.1.0

- Android 17 (API 37): `compileSdk` / `targetSdk` 37
- Build chain: Gradle 8.13 → 9.5.1, AGP 8.13.2 → 9.2.1, built-in Kotlin 2.2.10
- Release signing switched to an external certificate; signing assets live in `.signing/`
- Billing-cycle reset countdown precise to the minute; percents to two decimals
- Dropped `x86_64`; `arm64-v8a` only
- `versionCode=2`, `versionName=1.1.0`

## 1.0.0

Initial public release (rebranded as CursorUsage; version origin for this repo).

- Cursor subscription usage: total, plan quota, billing cycle, Credits, two pools, on-demand budget
- Dashboard Overview / Usage / Billing tabs
- Persistent usage-monitor Live Update plus Xiaomi HyperOS 3 Dynamic Island
- Threshold reminders at 80% / 100%
- 2×1 and 4×3 Material 3 widgets
- 64-bit ABIs: `arm64-v8a` and `x86_64`
- Alias and Access Token encrypted with Android Keystore + AES-GCM
- Package `com.lamuier.cursorusage`, `versionCode=1`, `versionName=1.0.0`
