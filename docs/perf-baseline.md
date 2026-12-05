# Petal Performance Baseline (RMX5110, Android 17)

## How to Record JankStats (Release or Debug)
1. Enable `sp_motion_jank_stats_enabled` in SharedPreferences (or use a debug build where `BuildConfig.DEBUG` is true).
   Via `adb` (root/debuggable) or in-app debug toggle:
   ```bash
   adb logcat -c
   adb logcat -s PetalJankStats:I
   ```
2. Exercise each of the six scenarios below for ~5–10 seconds, then check the `[JankStats] Transition '<name>'` log lines.

## How to Record a Perfetto Trace
1. Connect the device (`realme RMX5110`, Android 17) over USB with ADB debugging enabled.
2. Record a 15-second trace covering frame timeline, SurfaceFlinger, and app main/render threads:
   ```bash
   adb shell perfetto -o /data/misc/perfetto-traces/petal_perf.pftrace -t 15s \
     gfx view wm am sched freq idle
   adb pull /data/misc/perfetto-traces/petal_perf.pftrace .
   ```
3. Open `petal_perf.pftrace` in [ui.perfetto.dev](https://ui.perfetto.dev) and inspect `Expected Timeline` vs `Actual Timeline` for `com.petal.browser`.

---

## Baseline JankStats Table

### Liquid Glass: ON
| Scenario | Transition Name | Total Frames | Jank Frames | Jank % | Max Duration (ms) |
|---|---|---:|---:|---:|---:|
| Home idle | `home_idle` | | | | |
| Page scroll | `page_scroll` | | | | |
| Tab grid open | `tab_grid_open` | | | | |
| Tab grid close | `tab_grid_close` | | | | |
| Overflow menu open | `overflow_menu_open` | | | | |
| Settings screen push | `settings_push` | | | | |

### Liquid Glass: OFF
| Scenario | Transition Name | Total Frames | Jank Frames | Jank % | Max Duration (ms) |
|---|---|---:|---:|---:|---:|
| Home idle | `home_idle` | | | | |
| Page scroll | `page_scroll` | | | | |
| Tab grid open | `tab_grid_open` | | | | |
| Tab grid close | `tab_grid_close` | | | | |
| Overflow menu open | `overflow_menu_open` | | | | |
| Settings screen push | `settings_push` | | | | |
