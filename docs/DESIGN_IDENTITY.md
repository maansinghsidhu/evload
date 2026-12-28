# EVLoad — Bespoke Design Identity (`com.northfield.evload`)

## 1. Brand Archetype & Spatial Concept
- **Archetype:** **Electrified Utility Field Scanner** — tactile electrician's test instrument fused with a live **CameraX HUD Workbench**.
- **Navigation Paradigm:** Zero generic bottom-tab clone. Opens straight into the **CameraX Live HUD Workbench** with:
  - Top Utility Telemetry Bar (`statusBarsPadding()`, live Service Bus pill e.g. `200A · 80% = 160A`, CameraX HUD Scan action, Saved Surveys, Pro/Preview badge, Settings).
  - Persistent Interactive **Service-Panel Capacity Meter Canvas** (`ServicePanelCapacityCanvas`) with live 80% continuous-duty redline needle, load-breakdown stack, one-tap bus rating selector (`100A / 150A / 200A / 400A`), and **drag-to-toggle 240V appliance & NEC 625.42 EVEMS load-shed switches**.
  - Instant 3-Mode Workbench Switcher (`Load Calc`, `Wire & Drop`, `EV Bid`) directly beneath the live panel meter.

## 2. Verified WCAG AA (`>= 4.5:1`) Light & Dark Palette
- **Light Mode (Daylight Field Sheet):**
  - `background` / `surface`: `#F4F8F6` (crisp daylight field matte)
  - `surfaceContainerLow`: `#FFFFFF` · `surfaceContainer`: `#E9F1ED` · `surfaceContainerHigh`: `#DDE8E2`
  - `onBackground` / `onSurface`: `#0C1713` (~17:1 contrast) · `onSurfaceVariant`: `#3D5248` (~8.1:1 contrast)
  - `primary`: `#007A33` with `onPrimary`: `#FFFFFF` (5.3:1 contrast) — paired with `BrandVoltGreen = #00C853` for dark-backed meter needles & arcs
  - `secondary`: `#1A53E8` with `onSecondary`: `#FFFFFF` (5.9:1 contrast) — paired with `BrandCobalt = #2962FF`
  - `error`: `#BA1A1A` with `onError`: `#FFFFFF` (6.4:1 contrast)
  - `warning`: `#9A4D00` (5.7:1 on `#F4F8F6`)
- **Dark Mode (Garage / Panel-Cabinet HUD):**
  - `background` / `surface`: `#0E1512` (deep insulated panel-room charcoal-green)
  - `surfaceContainerLow`: `#141E1A` · `surfaceContainer`: `#1A2722` · `surfaceContainerHigh`: `#22322C`
  - `onBackground` / `onSurface`: `#E8F3EE` (~15.2:1 contrast) · `onSurfaceVariant`: `#A8BEB4` (~8.8:1 contrast)
  - `primary`: `#00C853` with `onPrimary`: `#04210F` (9.2:1 contrast)
  - `secondary`: `#6E9EFF` with `onSecondary`: `#061B4D` (7.1:1 contrast)
  - `error`: `#FFB4AB` with `onError`: `#690005` (10.1:1 contrast)
  - `warning`: `#FFB74D`
- **Dynamic Color:** Supported via an explicit Settings toggle (`Material You Dynamic Color`), defaulting to `false` so EVLoad's signature Electrified Utility Field Scanner palette is unmistakable on first launch.

## 3. Typography & Tabular Numerals
- **Display & Headings:** `Sora` (`res/font/sora_variable.ttf`) — geometric precision engineered for electrical bids and panel headers.
- **Telemetry, Amps, kVA, AWG & Currency:** `JetBrains Mono` (`res/font/jetbrains_mono_variable.ttf`) with `fontFeatureSettings = "tnum"` on every numeric readout so live needle sweeps never jitter horizontally.
- **150% Font Scale Resilience:** Flexible `heightIn(min = 48.dp)` containers, `FlowRow` / responsive two-line chips, `verticalScroll` on all cards and modal sheets, and `maxLines >= 2` on labels.

## 4. Signature Interactive Control & Native Superpowers
1. **ServicePanelCapacityCanvas:** Custom Compose `Canvas` featuring an animated 220° load arc, glowing 80% continuous-duty limit marker, spring-damped amperage needle, color-coded demand bars, and horizontal drag/tap 240V appliance & EVEMS shed toggles with `HapticFeedbackType.TextHandleMove` feedback.
2. **CameraX Live HUD Workbench:** Live camera viewfinder overlay with main-breaker & directory reticle framing, feeding directly into Firebase AI Logic (`gemini-2.5-flash`) with an offline/no-camera preview fallback.
3. **App Shortcuts (`shortcuts.xml`) & Glance Widget (`EvLoadCapacityWidget`):** Instant launch shortcuts for `'NEC 220.82 Check'` and `'New EV Bid'`, plus a resizable Jetpack Glance widget displaying live saved panel headroom.
