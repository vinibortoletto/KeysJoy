# KeysJoy

<p align="center">
  <strong>Turn your Android phone into a Bluetooth keyboard, mouse, and trackpad.</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?logo=kotlin" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Gradle-8.7.3-02303A?logo=gradle" alt="Gradle" />
  <img src="https://img.shields.io/badge/Min%20SDK-28%20(Android%209)-3DDC84?logo=android" alt="Min SDK" />
  <img src="https://img.shields.io/badge/Target%20SDK-35-3DDC84?logo=android" alt="Target SDK" />
  <img src="https://img.shields.io/badge/License-Apache%202.0-D22128" alt="License" />
</p>

<p align="center">
  <img src="screenshots/icon.png" alt="KeysJoy Icon" width="120" />
</p>

---

KeysJoy uses the **Bluetooth HID Device profile** to turn your Android phone into a wireless keyboard, trackpad, and mouse. Control laptops, desktops, smart TVs, iPads — any device that supports standard Bluetooth HID peripherals. No companion software required on the target device.

---

## Based on Kontroller

KeysJoy is built on **[Kontroller](https://github.com/rostopira/kontroller)** by [Dima Rostopira](https://github.com/rostopira), an open-source library that pioneered using Android's `BluetoothHidDevice` API to expose a phone as a Bluetooth HID peripheral. Both projects are licensed under the **Apache License 2.0**.

---

## Highlights

- **Bluetooth HID Device profile** — no companion software or drivers needed; works with any OS that supports standard Bluetooth peripherals.
- **Three-panel landscape layout** — split keyboard flanking a central trackpad, with two draggable vertical dividers and height presets for the keyboard row.
- **Custom keyboard UI** — responsive 6×6 split-grid keyboard with sticky modifiers, Caps Lock toggle, and Shift-aware key labels. Portrait mode hides the keyboard for full-screen trackpad use.
- **Gesture detection** — tap, long-press drag, double-tap-to-drag, and two-finger scroll, with fractional movement and a short cursor speed ramp.
- **Portrait mouse buttons** — press-and-hold Left, Wheel, and Right for precise text selection and drag operations.
- **Toolbar controls** — Bluetooth connection management, device switching, orientation toggle, 5-level mouse/scroll speed presets, system keyboard input forwarding, screen always-on, and auto-reconnect.
- **Haptic feedback** — tactile vibration on key presses, mouse clicks, and drag activation, with a one-tap toggle.
- **Multi-device pairing and auto-reconnect** — pair with multiple hosts, switch seamlessly, and auto-reconnect when a host returns in range.
- **Portrait + Landscape dual-mode** — one-tap switch between full-screen trackpad and three-panel keyboard layout.

---

## Quick Start

1. Open KeysJoy on your Android phone.
2. Turn on Bluetooth and make the phone discoverable.
3. On the target device (PC, Mac, TV, iPad), search for Bluetooth devices and connect to **your phone's Bluetooth name**.

---

## Download

Download the latest APK from the [Releases page](https://github.com/iFeel-is-a-mouse/KeysJoy/releases).

---

## Screenshots

### Portrait Mode

<p align="center">
  <img src="screenshots/portrait.jpg" alt="KeysJoy Portrait — Trackpad with toolbar and mouse buttons" width="360" />
</p>

*Full-screen trackpad with toolbar controls and Left / Wheel / Right mouse buttons.*

### Landscape Mode — Full Keyboard + Trackpad

<p align="center">
  <img src="screenshots/landscape.jpg" alt="KeysJoy Landscape — Three-panel layout with split keyboard, trackpad, and side panel" width="720" />
</p>

*The current landscape layout uses the full center panel for touch input. The mouse and navigation rows shown in the screenshot are temporarily hidden.*

---

## Portrait Mode

In portrait orientation, the keyboard panels are hidden and the entire screen becomes a touch surface for cursor control:

- **Full-screen trackpad** — Single-finger movement controls the cursor; multi-finger gestures are fully supported.
- **Mouse buttons** — Left, Wheel, and Right buttons sit above the trackpad area.
- **Toolbar** — All controls remain accessible at the top.

Tap the ⌨️ **Orientation** button to switch between portrait and landscape modes.

---

## Toolbar Controls

The toolbar sits at the top of the screen in both orientations.

| Icon | Control | Description |
|------|---------|-------------|
| 🟢 / 🔴 | **Bluetooth Status** | Shows connection state. Tap to connect to the last paired device or disconnect. |
| Device Name ▼ | **Device Name** | Displays the connected host's name. Tap to open the device switcher — switch between paired hosts or make the phone discoverable. |
| ⌨️ | **Orientation** | Toggles between portrait trackpad mode and landscape keyboard mode. |
| 1️⃣ – 5️⃣ | **Speed Level** | Cycles through 5 mouse/scroll speed presets. Persisted across app restarts. |

| Emoji | Mouse Speed | Scroll Speed |
|-------|-------------|-------------|
| 1️⃣ | 0.4× | 0.4× |
| 2️⃣ | 0.6× | 0.6× |
| 3️⃣ | 0.8× | 0.8× |
| 4️⃣ | 1.0× (default) | 1.0× |
| 5️⃣ | 1.2× | 1.2× |

| Icon | Control | Description |
|------|---------|-------------|
| 🔠 | **Input Method** | Opens the system keyboard. Text typed is forwarded to the target host as HID key reports. |
| 🌝 / 🌚 | **Screen Always-On** | Toggles whether the screen stays on while KeysJoy is active. Persisted. |
| 🔗 / ⛓️‍💥 | **Auto-Reconnect** | Toggles automatic reconnection after disconnection. When enabled, the app reconnects without user intervention. |

---

## Landscape Mode — Keyboard + Trackpad

Landscape mode presents the full three-panel layout: split keyboard on both sides flanking a central trackpad, designed for two-thumb typing. Two draggable vertical dividers let you resize each panel.

### Keyboard Panels

**Left Panel (6×6 grid)**

| Row | Keys |
|-----|------|
| 1 | `` ` `` `1` `2` `3` `4` `5` |
| 2 | `Tab` `Q` `W` `E` `R` `T` |
| 3 | `Caps` `A` `S` `D` `F` `G` |
| 4 | `Shift` `Z` `X` `C` `V` `B` |
| 5 | `Ctrl` `⌘` `Alt` `Esc` `BkSp` `Del` |
| 6 | `Space` `Super` `YT` `70%` `🖱️` `👋` |

**Right Panel (6×6 grid)**

| Row | Keys |
|-----|------|
| 1 | `6` `7` `8` `9` `0` `-` |
| 2 | `Y` `U` `I` `O` `P` `BkSp` |
| 3 | `H` `J` `K` `L` `;` `'` |
| 4 | `N` `M` `[` `]` `/` `=` |
| 5 | `Home` `End` `↑` `\` `⌥` `Enter` |
| 6 | `,` `←` `↓` `→` `Space` `.` |

Key labels automatically reflect the current Shift state: lowercase when Shift is off, uppercase when Shift or Caps Lock is active.

### Keyboard Features

- **Key colors** group letters, numbers, symbols, editing and navigation keys. Selected modifiers and Caps Lock turn blue. Shift changes labels while keeping each key’s base color.
- **Super** sends Left GUI by itself. The Linux desktop decides what it opens. Use **⌘** for sticky Super combinations.
- **YT** opens YouTube in a new tab. **Focus Chromium on the computer first.** Bluetooth HID cannot detect which application receives the keys. KeysJoy sends Ctrl+T, waits briefly, types `www.youtube.com` with ABNT2-compatible keys and presses Enter. Keep focus in Chromium until the sequence finishes. Extra YT taps during playback are ignored. Switching devices, disconnecting, leaving the app or changing layouts cancels playback. Tap YT again to restart.

- **Sticky modifiers (Shift, Ctrl, Alt, ⌘, ⌥):** Tap once to activate for the next key only. The button highlights while active. The next regular key consumes the selected modifiers. Super and YT leave them selected for the next regular key.
- **Caps Lock:** Toggle-lock — each tap flips the state and sends the actual HID CapsLock keycode. Key labels update globally.
- **👋 / ✋ (Haptic toggle):** Toggles vibration feedback. Persisted.
- **70% (Height preset):** Cycles keyboard panel height through **100% → 90% → 80% → 70%** → back to 100%. Persisted.
- **🖱️ (Orientation switch):** Switches to portrait trackpad mode.

---

### Trackpad — Gestures

The portrait touchpad and the center panel in landscape use the same gestures.

| Gesture | Effect |
|---------|--------|
| Single tap | Left click |
| Double tap | Double click |
| Single-finger move | Cursor movement (with speed ramp — precise for small adjustments, fast for sweeps) |
| Long press | Click-and-drag |
| Double-tap-and-hold | Click-and-drag |
| Two-finger tap | Right click |
| Two-finger swipe | Scroll vertically or horizontally |
| Quick two-finger swipe up or down | Lift both fingers to coast. Touch the pad to stop without clicking. |
| Three-finger tap | Ctrl + left click. Place the pointer over a Chromium link and tap with three fingers to request a background tab. Wait briefly before touching the pad again. A new touch cancels a pending click. |
| Pinch out / in | Zoom in / out with Ctrl + mouse wheel |

Lift all fingers to finish a tap. Once a two-finger scroll starts, you can keep scrolling with the remaining finger if one loses contact. Put the second finger back at any point. Lift both fingers to return to pointer movement.

---

### Mouse Buttons

The three dedicated buttons sit above the portrait touchpad. In landscape, the touchpad fills the center panel from top to bottom. They provide precise, press-and-hold control — critical for text selection where tap-and-hold gestures are imprecise.

| Button | Behavior |
|--------|----------|
| **Left** | Press-and-hold for left-button drag. Move a finger on the trackpad while holding to select text or drag items. |
| **Wheel** | Hold to switch the trackpad to scroll mode: single-finger movement scrolls instead of moving the cursor. Release to return to cursor mode. |
| **Right** | Press-and-hold for right-button drag operations. |

All three buttons provide haptic feedback on press.

Scrolling is also available via **two-finger swipe** on the trackpad. Scroll speed follows the Speed Level setting in the toolbar.

---

## Mouse Cursor Smoothness

KeysJoy employs multiple layers of smoothing for fluid, stutter-free cursor control.

### Speed Ramp

Cursor movement starts slow and accelerates over a brief period after touch-down. This provides precision for small adjustments while still allowing fast sweeps. The ramp is disabled during drag operations (long-press drag, double-tap drag) for immediate full-speed response. Two-finger scrolling spreads bursts over up to three display frames and filters small direction changes on both axes. A fast vertical swipe continues scrolling after release and gradually slows down. For precise placement, pause briefly before lifting. Horizontal scrolling and held Wheel stop on release.

### Sub-Pixel Precision

Finger deltas are tracked as floating-point values. A HID mouse report is only sent when accumulated movement reaches a full integer — fractional remainders carry forward to the next frame. Without this, slow finger movements would produce visible stutter.

### Bluetooth wake

After two seconds of inactivity, the first touch sends one zero-motion report to wake the Bluetooth connection. Subsequent touches go straight to gesture handling.

### Drag Threshold

Keep the finger within Android’s touch slop until the long press activates. Move to drag and lift to release.

---

## Panel Resizing

The landscape layout has three resizable panels separated by two draggable vertical dividers:

- **Left divider** — Adjusts the balance between the left keyboard and the trackpad.
- **Right divider** — Adjusts the balance between the trackpad and the right keyboard.

Each panel is constrained to a minimum of 20% and a maximum of 50% of total width. Divider positions and height presets are persisted.

**Height presets:** Use the `70%` button on the left keyboard's bottom row to cycle keyboard height through **100% → 90% → 80% → 70%** → back to 100%.

---

## Haptic Feedback

Vibration feedback provides tactile confirmation for: key presses, mouse button presses, drag mode activation and height preset toggles.

Use the 👋 / ✋ button on the bottom row of the left keyboard panel to toggle haptics. The setting persists across app restarts.

---

## Multi-Device Pairing & Switching

- **Pair with multiple hosts** — Each successful pairing is recorded.
- **Device switcher** — Tap the device name in the toolbar to see all paired devices. The active connection shows a `▶` prefix. Select another device to switch.
- **Make Discoverable** — A menu option triggers a 5-minute discoverability window for pairing with new hosts.

---

## Auto-Reconnect

When enabled, KeysJoy automatically reconnects to the last paired device after disconnection. If the target device goes out of range and returns, reconnection happens without user intervention. Controlled via the 🔗 / ⛓️‍💥 toggle in the toolbar.

---

## How It Works

KeysJoy registers your phone as a **Bluetooth HID Device** — the same profile used by wireless keyboards and mice. It presents a keyboard + mouse combo descriptor to the host, so your computer sees it as a standard input peripheral. No drivers, no companion apps required.

The app sends raw HID reports over Bluetooth: keyboard reports for key presses with modifier state, mouse reports for relative movement and scroll, and feature reports for device capability negotiation.

---

## Tech Stack

| Component | Detail |
|---|---|
| **Language** | Kotlin |
| **Build System** | Gradle 8.7.3 |
| **Kotlin Version** | 2.0.21 |
| **Min SDK** | 28 (Android 9 Pie) |
| **Target SDK** | 35 (Android 15) |
| **Java Target** | JVM 17 |
| **Bluetooth HID** | Android `BluetoothHidDevice` API |
| **Multi-Dex** | androidx.multidex |
| **License** | Apache 2.0 |

### Dependencies

- `org.jetbrains.kotlin:kotlin-stdlib-jdk8`
- `androidx.multidex:multidex:2.0.1`
- `androidx.core:core-ktx:1.13.1`

The app directly uses Android's built-in `BluetoothHidDevice` API — no third-party Bluetooth HID library is required.

---

## Requirements

- **Android 9 (Pie) or later** — Bluetooth HID Device profile was introduced in API 28.
- **Bluetooth HID Device support** — Some manufacturers disable the HID Device profile. Use a [compatibility checker](https://play.google.com/store/apps/details?id=com.rkaneapplabs.bluetooth_hid.bluetoothproxy) to verify support on your phone.

---

## Setup & Build

### Prerequisites

- Android Studio (latest stable recommended)
- JDK 17+
- Android SDK 35

### Build from Source

```bash
git clone https://github.com/ifeel/keysjoy.git
cd keysjoy
./gradlew assembleDebug
```

The APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

Alternatively, open the project in Android Studio and run directly on a connected device or emulator.

---

## Usage

1. **Try the existing pairing first.** The three-finger shortcut works through Ctrl + left click even if Linux recognizes only two mouse buttons. If Linux still has an outdated HID descriptor and other controls are missing, forget the pairing on both devices and pair again.
2. **Open KeysJoy** — The app registers as a Bluetooth HID device, advertising under your phone's Bluetooth name.
3. **Pair from the host** — On your computer, TV, or tablet, search for **your phone's Bluetooth name** and initiate pairing from the host side.
4. **Accept pairing** — Accept the request on your phone.
5. **Start using** — Your phone is now a wireless keyboard and mouse.

### Switching Devices

Tap the device name in the toolbar to switch between paired hosts. The app disconnects from the current host and connects to the selected one.

### Tips

- Use the **draggable dividers** in landscape mode to resize panels.
- Enable **auto-reconnect** to connect automatically when a paired device returns in range.
- The **haptic toggle** (👋 / ✋ button) controls vibration feedback.

---

## Bluetooth HID Device Compatibility

Many Android manufacturers disable the Bluetooth HID Device profile. If pairing fails, your device may not support it.

- Check compatibility: [Bluetooth HID Device Profile Compatibility Checker](https://play.google.com/store/apps/details?id=com.rkaneapplabs.bluetooth_hid.bluetoothproxy)
- OnePlus users can [upvote this Idea](https://forums.oneplus.com/threads/converting-one-plus-devices-into-a-bluetooth-controller-mouse-keyboard-etc.1192272/) to request HID Device profile support.

---

## Project Structure

```
keysjoy/
├── app/
│   ├── build.gradle                          # App build configuration
│   └── src/main/
│       ├── AndroidManifest.xml               # Permissions, activities, features
│       ├── java/com/github/ifeel/keysjoy/
│       │   ├── BluetoothController.kt        # Bluetooth HID lifecycle & pairing
│       │   ├── DescriptorCollection.kt       # HID report descriptors
│       │   ├── Kontroller.kt                 # Application class (MultiDex)
│       │   ├── SelectDeviceActivity.kt       # Main UI: keyboard + trackpad
│       │   ├── SpeedLevel.kt                 # Mouse speed presets
│       │   ├── SplashScreenActivity.kt       # Launch/splash screen
│       │   ├── Unhide.kt                     # SDP record utilities
│       │   ├── extraLibraries/
│       │   │   └── CustomGestureDetector.kt  # Custom gesture detector
│       │   ├── listeners/
│       │   │   ├── CompositeListener.kt      # Merged event listener
│       │   │   ├── GestureDetectListener.kt  # Alternative tap/double-tap detection
│       │   │   └── ViewListener.kt           # Primary touch & gesture handler
│       │   ├── reports/
│       │   │   ├── AbsMouseReport.kt         # Absolute mouse report
│       │   │   ├── FeatureReport.kt          # HID feature report
│       │   │   ├── KeyboardReport.kt         # HID keyboard report
│       │   │   ├── MouseReport.kt            # Standard mouse report
│       │   │   ├── ScrollableTrackpadMouseReport.kt # Mouse + scroll report
│       │   │   ├── TestTrackpadMouseReport.kt
│       │   │   └── TrackpadMouseReport.kt    # Trackpad mouse report
│       │   ├── senders/
│       │   │   ├── KeyboardSender.kt         # External physical keyboard input
│       │   │   ├── RelativeMouseSender.kt    # Relative mouse movement & scroll
│       │   │   └── Sender.kt                 # Base HID sender
│       │   └── ui/
│       │       ├── DividerView.kt            # Draggable panel dividers
│       │       ├── KeyboardPanelHelper.kt    # Virtual keyboard builder & events
│       │       └── ModifierState.kt          # Shift/Ctrl/Alt/Gui state tracking
│       └── res/
│           ├── drawable/                     # Button backgrounds, dividers, icons
│           ├── layout/                       # Landscape & portrait activity layouts
│           └── values/                       # Colors, strings, styles, IDs
├── build.gradle                              # Root build configuration
├── settings.gradle                           # Module settings
├── gradle.properties                         # Gradle properties
├── LICENSE                                   # Apache License 2.0
└── README.md
```

---

## Contributing

Bug reports and contributions are welcome. Please open an issue or submit a pull request on GitHub.

Testing reports are especially valuable for devices where Bluetooth HID Device profile behavior is unknown (OnePlus, Xiaomi, and other OEMs with custom Bluetooth stacks).

---

## License

KeysJoy is licensed under the **Apache License 2.0**. See [LICENSE](LICENSE) for the full license text.

```
Copyright 2024 KeysJoy Contributors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

---

<p align="center">
  <sub>Made with ❤️ by <a href="https://github.com/ifeel">ifeel</a> and <a href="https://github.com/rostopira">Dima Rostopira</a></sub>
</p>
