# Petal Architecture & Unified Repository Guidelines

## 1. Unified Repository & Product Flavors

The `petal` and `petal_browser` repositories have been consolidated into this single repository (`petal`). Distribution variants are managed via Gradle product flavors (`distribution` dimension):

- **`github` (GitHub Release Variant)**:
  - Direct APK distribution via GitHub Releases.
  - Self-contained in-app updater (`UpdateUnit.java`, `PetalUpdateInstallerReceiver.kt`, `UpdaterSettingsScreen.kt`).
  - Uses `src/ads/java` and `src/noPlay/java`.
  - Requires `REQUEST_INSTALL_PACKAGES` permission declared in `src/github/AndroidManifest.xml`.
  - BuildConfig: `IS_PLAY_STORE_BUILD = false`, `IS_FDROID_BUILD = false`, `DISTRIBUTION_CHANNEL = "github"`.

- **`play` (Google Play Store Variant)**:
  - Distributed via Google Play Store as an AAB bundle.
  - **No In-App APK Updater**: Play Policy compliance strictly disallows downloading/installing APKs outside Google Play.
  - Official Google Play In-App Updates powered by `com.google.android.play:app-update-ktx` (`PetalPlayUpdateManager.kt` in `src/play/java`).
  - Monetization & Supportive Ads: Opt-in Google AdMob rewarded ads (`src/ads/java`), strictly consent-gated, never triggered in private/incognito tabs.
  - Publishing & metadata managed via `fastlane/metadata`.
  - Omits `REQUEST_INSTALL_PACKAGES` in `src/play/AndroidManifest.xml`.
  - BuildConfig: `IS_PLAY_STORE_BUILD = true`, `IS_FDROID_BUILD = false`, `DISTRIBUTION_CHANNEL = "play"`.

- **`fdroid` (Pure FOSS Variant)**:
  - Distributed via F-Droid repository.
  - Zero Google Play SDKs and zero Ads (`src/noAds/java` and `src/noPlay/java`).
  - BuildConfig: `IS_PLAY_STORE_BUILD = false`, `IS_FDROID_BUILD = true`, `DISTRIBUTION_CHANNEL = "fdroid"`.

## 2. Shared Engine & Architecture Boundaries

- **Single Engine & Downloader**: Mozilla's `AbstractFetchDownloadService` + `GeckoViewFetchClient` serves as the sole byte-moving HTTP engine for downloads across all variants (inheriting cookies, auth, private mode, and proxy directly from Gecko).
- **Source Separation**: Variant-specific code stays strictly partitioned across source sets (`src/play`, `src/noPlay`, `src/ads`, `src/noAds`, `src/github`). Common browser and engine logic stays in `src/main`.
- **Updater Rules**: Keep the in-app updater self-contained for GitHub builds. Never inject Google Play SDKs into non-Play flavors or common modules.

## 3. File Reading & Execution Hygiene

- Inspect targets precisely once, synthesize necessary context, and immediately apply concrete practical fixes.
- **One command per invocation**, no command chaining (`&&` / `||`).
- **Zero local Gradle builds on Termux**. Verification is performed through static code analysis and tests.
- Keep edits small, modular, and reviewable.

## 4. Git Branching, Release Base & CI Verification

- **Check all branch heads before branching or editing**: Never assume `main` / `origin/main` holds the latest app code. Before creating any working branch, fetch remotes and inspect all local and remote refs sorted by committer date (`git for-each-ref --sort=-committerdate refs/heads refs/remotes/origin`) to check whether any unmerged branch is ahead of `main`.
- **Never branch from a stale base**: If an active `feat/*` or `fix/*` branch contains newer commits not yet in `main`, do NOT silently branch from an older `main`. Merge/base from the true latest head or confirm the intended base commit with the user first.
- **Guard `main` against downgrades before merging or pushing**: Because pushing `main` triggers release/CI APK builds, verify before every merge or push to `main` that no newer active branch/version stack is being excluded or reverted (`git log` comparison against newest remote/local refs).
- **Always push major changes directly and verify GitHub CI**: Never open PRs unless the user explicitly asks for one. Push changes directly to `origin` (or trigger `workflow_dispatch` on a branch if an unmerged build is requested), and verify `Android CI/CD Build` completes with `conclusion: success` via `gh run`.

## 5. Text & Font Rules (enforced by `scripts/check_text_overflow.py` in CI)

Long unbroken strings (filenames, URLs, hosts, page titles, extension/profile names) must never be allowed to wrap without limit, especially in the wide Google Sans Flex headline tier. A sheet, dialog or card that shows one used to balloon over the whole screen and push its actions off-screen.

1. **Cap dynamic text.** Any `Text()` whose text is dynamic (not a string literal or `stringResource`) and that shows a title, name, filename, URL, host or domain MUST set `maxLines` and `overflow = TextOverflow.Ellipsis`. Use 1 line for URLs/hosts/meta and 2 for titles and names. A deliberate exception (e.g. the Reader's article headline) adds the comment `// text-overflow-ok: <reason>` inside the call.
2. **Right tier for the content.** Headline-tier styles (`PetalText.dialogTitle`, `sheetTitle`, `cardTitle`, `headline*`, `display*`) are for short fixed copy only. Filenames, hosts and URLs use `PetalText.sheetTitleCompact` (titles), `PetalText.urlText` (URLs) or `PetalText.listItemTitle` / `listItemMeta` (rows).
3. **Filenames keep their extension.** Shorten long filenames with `formatMiddleEllipsisFileName()` rather than a tail ellipsis. `PetalSheetHeader` already applies rules 1 to 3; reuse it for new sheets instead of hand-rolling a header.
4. **Fonts come from `PetalText` / `MaterialTheme.typography` only.** No hard-coded `fontSize`, `fontFamily` or `lineHeight` on a `Text`, so the user's font settings (family, axes, presets, scale) apply everywhere.
5. **Run the check** before pushing: `python3 scripts/check_text_overflow.py --list` (exit code 1 on any violation).

