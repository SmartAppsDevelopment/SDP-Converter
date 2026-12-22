# DP to SDP Converter

A minimal, single-screen Android calculator built with **Kotlin** and **Jetpack Compose** that converts density-independent pixels (`dp`) into scalable density pixels (`sdp`) instantaneously.

## Screenshots

| Real Device Capture (Light Mode) | Dark & Light Mode Preview |
| :---: | :---: |
| <img src="docs/screenshot_light.png" alt="Real Light Mode Screenshot" width="240" /> | <img src="docs/app_preview.jpg" alt="Dark & Light Mode Preview" width="460" /> |

> **Note:** `docs/screenshot_light.png` is a real Light Mode device screenshot (taken before switching recent conversions to the 3-column grid). Since this build environment does not have emulator/ADB access to capture live screenshots, save a real Dark Mode screenshot as `docs/screenshot_dark.png` (and update `docs/screenshot_light.png`) when running on your Android device.

## Conversion Formula

```text
SDP = round(DP / 1.23)
```

Calculations use `BigDecimal` with `RoundingMode.HALF_UP` to avoid floating-point drift and round cleanly to the nearest whole number.

| Input (DP) | Formula | Exact | Output (SDP) |
| :--- | :--- | :--- | :--- |
| `16 dp` | `16 / 1.23` | `13.01` | **`13 sdp`** |
| `24 dp` | `24 / 1.23` | `19.51` | **`20 sdp`** |
| `32 dp` | `32 / 1.23` | `26.02` | **`26 sdp`** |
| `48 dp` | `48 / 1.23` | `39.02` | **`39 sdp`** |
| `100 dp` | `100 / 1.23` | `81.30` | **`81 sdp`** |

## Features

- **Instant Conversion:** Updates the formula, rounded `SDP` result, and approximate decimal readout on every keystroke.
- **Three-Section Fixed Layout:**
  - **Recent Conversions (Top):** Independently scrollable 3-column `LazyVerticalGrid` showing up to 12 latest saved entries (newest first). Tap any tile to restore its `dp` value, or tap **Clear All** to wipe history.
  - **Calculator Display (Middle):** Prominent right-aligned `dp` input, live formula line, mint/emerald `SDP` result card with one-tap copy-to-clipboard, and an inline **Dark / Light theme switch**.
  - **Custom Numeric Keypad (Bottom):** Permanently anchored 5-row keypad (`1–9`, `.`, `0`, `⌫`, `AC`, `=`) with tactile ripple, spring press animations, and haptic feedback — no system keyboard required.
- **Persistent Storage (DataStore):** Saves both the 12 most recent conversions (added only when pressing `=`) and the selected Dark/Light theme across app restarts.
- **Smart Input Validation:** Prevents duplicate decimal points, invalid leading zeros, empty/zero history pollution, and excessive digit overflow.
- **Edge-to-Edge & Adaptive UI:** Handles notches, navigation bars, compact screens, and dynamic system bar contrast automatically.

## Architecture & Project Structure

The app follows a clean **MVVM** pattern with conversion logic decoupled from Compose UI:

```text
app/src/main/java/com/example/
├── MainActivity.kt                     # Edge-to-edge host, dynamic status/nav bars, theme wiring
├── domain/
│   └── DpSdpConverter.kt               # Pure Kotlin BigDecimal conversion & input validation
├── data/
│   └── ConversionHistoryRepository.kt  # DataStore persistence for history & theme preference
└── ui/
    ├── ConverterUiState.kt             # Immutable UI state & KeypadKey definitions
    ├── ConverterViewModel.kt           # StateFlow state management & user actions
    ├── ConverterScreen.kt              # Root screen coordinating the 3 fixed vertical sections
    ├── components/
    │   ├── ConversionHistory.kt        # History card, LazyColumn, items & empty state
    │   ├── ConversionDisplay.kt        # DP input, theme toggle, formula & SDP result card
    │   └── NumericKeypad.kt            # Custom keypad grid & animated KeypadButton
    └── theme/
        ├── Color.kt                    # Dark & Light color tokens
        ├── Type.kt                     # Bundled Space Grotesk, Inter & JetBrains Mono styles
        └── Theme.kt                    # Material 3 theme & CompositionLocal design tokens
```

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3, Material Icons Extended
- **Architecture:** MVVM, `ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`
- **Persistence:** Jetpack DataStore (Preferences)
- **Typography:** Space Grotesk, Inter, and JetBrains Mono (tabular numerals bundled locally in `res/font/`)
- **Testing:** JUnit 4 & Robolectric

## Getting Started

1. **Open the project** in Android Studio or build via Gradle.
2. **Run unit tests:**
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```
3. **Build the debug APK:**
   ```bash
   ./gradlew :app:assembleDebug
   ```

## Color Palette

| Token | Dark Mode | Light Mode |
| :--- | :--- | :--- |
| Background | `#0C0D12` | `#F5F6FA` |
| Surface | `#161822` | `#FFFFFF` |
| Secondary Surface | `#1B1D28` | `#ECEEF5` |
| Primary Accent | `#7E57FF` | `#6C45F5` |
| Result Accent | `#2CD8A6` | `#0F9D75` |
| Text Primary | `#FFFFFF` | `#11131A` |
| Text Secondary | `#9295A3` | `#5C6070` |

## License

This project is provided as-is for personal and commercial Android development.
