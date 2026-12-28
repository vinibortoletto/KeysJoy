# KeysJoy roadmap

See the [README](README.md) for the current controls and layout. Check off tasks only after verification.

## 1. Touchpad gestures

- [ ] 1.1 Reproduce scrolling and right-click issues in both layouts. Compare one-finger movement, held Wheel scrolling (portrait only) and two-finger input with Linux events.
- [x] 1.2 Fix horizontal and vertical scrolling while preserving speed presets and fractional movement.
- [x] 1.3 Send one right-click per two-finger tap. Suppress stray clicks and cursor jumps after scrolling, staggered lifts or cancellation.
- [x] 1.4 Extend the active HID descriptor and mouse report for a third button. Verify button bits and unchanged report length.
- [x] 1.5 Verify that a three-finger tap opens a Chromium link in a background tab using Ctrl + left click on the existing two-button pairing.
- [x] 1.6 Distinguish pinch from scrolling and release synthetic Ctrl on every exit path.
- [ ] 1.7 Regression-test single and double taps, dragging, haptics and dedicated mouse buttons.
- [ ] 1.8 Check vertical two-finger inertia on the phone, including tap-to-stop, slow swipes and pausing before release.

## 2. Keyboard colors

- [x] 2.1 Assign key categories in the existing layout definitions and add palette resources.
- [ ] 2.2 Apply category backgrounds and pressed states. Verify Shift, Caps Lock and sticky modifier highlighting.

## 3. Launcher and layout

- [x] 3.1 Adjust the left bottom row for Super and YT without losing controls. Check index-based bindings.
- [ ] 3.2 Send standalone Super press and release. Test the Linux launcher and existing sticky Super combinations.

## 4. Website shortcuts

- [x] 4.1 Define reusable website shortcuts and add YouTube.
- [x] 4.2 Open a new tab in focused Chromium and type the address using ABNT2-compatible key events.
- [x] 4.3 Test sequence timing, sticky modifier isolation, overlapping taps, host changes and cancellation.

## 5. Validation and documentation

- [x] 5.1 Run targeted tests, assemble the debug APK and review the diff.
- [ ] 5.2 Verify controls across orientations, panel widths and height presets on a physical phone.
- [ ] 5.3 Test existing and fresh pairings, switching, disconnection and recovery without delayed input or stuck buttons.
- [x] 5.4 Update the README with gestures, controls, browser focus requirements and re-pairing guidance.

### Verification notes

- 1.1 No paired KeysJoy input was visible during the initial check. Source inspection found opposite scroll signs for Wheel and two fingers, premature tap-state resets and a drag timer that survived additional fingers. Compare both layouts with Linux input events on hardware.
- 1.5 and 1.7 Simulated taps, staggered lifts, drag release, held-button suppression and middle-button reports passed. Check haptics and simultaneous toolbar input on the phone.
- 1.6 Pinch direction and Ctrl release on interrupted scrolling passed in simulation. Check actual zoom sensitivity in Chromium.
- 2.2 and 3.2 Category and modifier tests, grid dimensions, sticky Super combinations and standalone Super press/release passed. Verify rendered states and the configured Linux launcher on hardware.
- 4.1–4.3 JVM tests covered the ABNT2 hostname key sequence, Ctrl+T release and 350 ms delay, repeated taps, manual interruption, cancellation on switch, disconnect and failed sends. Check browser timing with focused Chromium on Linux.
- 5.1 All 46 JVM tests passed. Reviewed the diff and new files. The Gradle wrapper assembled `app/build/outputs/apk/debug/app-debug.apk` and apksigner verified its signature.
- 5.2–5.3 Installed the debug APK on the Galaxy M14 and verified its checksum. Check both layouts, divider extremes, all four heights, all five speeds, haptics and highlighted keys. Repeat with a fresh pairing. Switch hosts and disconnect during a drag, pinch and YT playback. Confirm no stuck input or resumed typing on reconnect.
- Landscape follow-up. The packaged layout has a full-height center touchpad with both button rows commented out. The portrait mouse row remains.
- 1.5 Linux reported the Galaxy M14 5G mouse with two buttons and six padding bits. The new APK advertises three buttons and five padding bits. The revised shortcut below bypasses the missing middle button.

### Touchpad follow-up

- The user confirmed that three-finger taps open background tabs. KeysJoy presses Ctrl 60 ms before the left click, holds Left for 32 ms and releases Ctrl 60 ms after releasing Left.
- The user confirmed responsive cursor movement after the startup threshold and speed ramp changes. Bluetooth and display latency remain unmeasured.
- The user confirmed that scrolling works well on the Galaxy M14 after the contact recovery fix. Two-finger swipes are 15% faster than the first paced version. Tests cover frame pacing, direction changes, contact loss and replacement, and cancellation. An established swipe preserves fractional movement and can continue with one finger after 50 ms and movement beyond touch slop.
- Inertial scrolling. The user approved the Galaxy M14 build. Simulated upward and downward swipes, frame-rate independence, gradual stopping, braking without clicks, pause, slow motion and cancellation passed.
