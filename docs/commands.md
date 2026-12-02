# Meemo command and device verification checklist

This document is the manual test ledger for capability work. Each command must be tested on a supported emulator or device and must report the actual result.

## Phase 2 supported text commands

| User text | Parsed intent | Expected behavior |
| --- | --- | --- |
| battery, check battery, battery status | GetBattery | Report the current battery percentage |
| open browser, browse internet | OpenBrowser | Show Android's browser chooser for an HTTPS link |
| open Chrome, open Calculator | OpenApp | Launch a uniquely matched visible launcher app |
| open Wi-Fi settings | OpenSettings(WIFI) | Open Android Wi-Fi settings |
| open Bluetooth settings | OpenSettings(BLUETOOTH) | Open Android Bluetooth settings |
| open display settings | OpenSettings(DISPLAY) | Open Android display settings |
| open sound settings | OpenSettings(SOUND) | Open Android sound settings |
| open battery settings | OpenSettings(BATTERY) | Open Android battery saver settings |
| open accessibility settings | OpenSettings(ACCESSIBILITY) | Open Android accessibility settings |
| open notification settings | OpenSettings(NOTIFICATIONS) | Open this app's notification settings |
| whenever I say work open Chrome | DefineAlias | Save a reusable app-launch alias locally |

Wake phrases such as “Hey Meemo” and polite filler such as “please” are removed before parsing. Common verb and device synonyms are canonicalized. Fuzzy intent matches carry lower confidence and are routed to confirmation when confidence is below 0.8.

## Media volume commands

| User text | Parsed intent | Expected behavior |
| --- | --- | --- |
| set volume to 50 percent | SetVolume(50) | Set the Android media stream to the nearest supported level and verify the result |
| turn up the volume | SetVolume(+1) | Increase media volume by one platform step |
| turn down volume | SetVolume(-1) | Decrease media volume by one platform step |
| ভলিউম ৫০ সেট করো | SetVolume(50) | Accept Bengali digits and Bengali command wording |
| সাউন্ড ৫০ শতাংশে সেট করো | SetVolume(50) | Accept the Bengali sound alias and percentage suffix |
| volume komao | SetVolume(-1) | Accept the Banglish decrease phrase |

Meemo reports success only when Android exposes the requested media-stream level after the update. Devices that fix media volume, or platforms that ignore a requested change, return an unsupported result instead of a false success.

## Banglish media transport commands

| User text | Parsed intent | Expected behavior |
| --- | --- | --- |
| gaan chalao / gan bajao | MediaPlay | Start or resume the active media session |
| gaan thamaw / music bondho koro | MediaPause | Pause the active media session |
| porer gaan / next gan | MediaNext | Skip to the next track |
| ager gaan / ager gan | MediaPrevious | Return to the previous track |

These phrases are matched as complete commands; Banglish action words are also used by language detection so the assistant can choose the appropriate response language.

## Voice recognition language modes

- **English** requests recognition in `en-US`.
- **Bengali** requests recognition in `bn-BD`.
- **Auto (English + বাংলা)** requests Android 14+ language switching between `en-US` and `bn-BD`, using balanced switching sensitivity. The recognition service must support language switching and have the corresponding language models downloaded; some services may ignore the optional extras.
- Android 13 and earlier keep the existing single-locale behavior in Auto mode (`en-US`) because the platform language-switch extras are not available there.
- If a required recognition model is missing, Android may return a language-unavailable error. Install the relevant speech language pack or select a supported explicit language in Meemo settings.

The language-switch request affects speech recognition only. It does not enable network access by itself; actual online/offline behavior remains controlled by the installed recognition service.

## Saved automation routines

The Memory & Aliases screen can create a sample routine. A routine is stored locally with a display name, trigger phrase, ordered steps, enabled state, and confirmation preference.

- Say `run routine <name>` or `run routine <trigger>` to execute an enabled saved routine.
- Routine lookup accepts either the saved display name or its trigger phrase, ignoring English letter case.
- Supported step IDs are `TORCH_ON`, `TORCH_OFF`, `GET_BATTERY_STATUS`, `GET_DEVICE_INFORMATION`, `SET_VOLUME`, `ADJUST_VOLUME`, and `MEDIA_PLAY`, `MEDIA_PAUSE`, `MEDIA_NEXT`, `MEDIA_PREVIOUS`.
- `SET_VOLUME` requires an integer percentage from 0 through 100. `ADJUST_VOLUME` requires `UP`, `DOWN`, `MUTE`, or `UNMUTE`.
- Unsupported, invalid, root, alias-writing, and nested automation steps are rejected before any routine step is dispatched.
- The saved `requireConfirmation` setting is honored by the normal assistant confirmation flow.

## Phase 2 manual emulator verification

- [ ] Type open browser; verify Android displays a browser chooser or opens the configured browser.
- [ ] Type battery; verify Meemo reports a percentage between 0 and 100.
- [ ] Type open Wi-Fi settings; verify Android's Wi-Fi settings page opens.
- [ ] Type open Bluetooth settings; verify Android's Bluetooth settings page opens.
- [ ] Type open an-app-that-is-not-installed; verify Meemo returns a clear unsupported message.
- [ ] Type an unclear phrase; verify Meemo does not execute an arbitrary action.
- [ ] Type Hey Meemo, please open browser; verify wake phrase and filler removal.

## Voice recognition manual verification

- [ ] On Android 14+, use Auto mode and speak English and Bengali commands in separate sessions; verify the recognizer can switch between the two installed language models.
- [ ] Select English or Bengali explicitly and verify Meemo keeps the requested single recognition locale.
- [ ] Test Auto mode on Android 13 or earlier and verify the existing English-default recognition behavior remains unchanged.
- [ ] Remove or disable one speech model and verify Meemo reports the platform language-unavailable error without crashing.

## Automation manual verification

- [ ] Create a sample routine with a unique name and trigger phrase in Memory & Aliases.
- [ ] Run it by its display name and then by its trigger phrase; verify the stored steps run in order.
- [ ] Create a routine with confirmation enabled; verify execution waits for the assistant confirmation flow.
- [ ] Verify an unknown routine and a routine with an unsupported step fail without executing any step.

## Foundation

- [ ] Install and launch the debug build.
- [ ] Confirm the Assistant destination renders without a crash.
- [ ] Rotate the device and verify the screen remains usable.
- [ ] Enable TalkBack and verify navigation labels.

## Device capability checks

- [ ] Battery query reports the platform battery state.
- [ ] App launch resolves only visible launchable applications.
- [ ] Browser launch resolves an HTTPS VIEW handler.
- [ ] Settings commands open the matching Android settings page.
- [ ] Torch reports unsupported when the device has no flash hardware.
- [ ] Volume commands report the applied level; fixed-volume devices never receive a false success response.

## Privacy and permissions

- [ ] Voice input requests microphone permission only when invoked.
- [ ] Denied microphone permission produces a recoverable explanation.
- [ ] Accessibility remains disabled until user opt-in and disclosure.
- [ ] Root mode off results in no root process invocation.
- [ ] Clear-data action removes local history and aliases.

## Safety and platform limits

- App discovery is restricted by Android package visibility and the manifest's launcher query; the app does not request QUERY_ALL_PACKAGES.
- Browser launch uses an Android ACTION_VIEW intent and does not inspect browsing history.
- Battery status is read through BatteryManager.
- OEMs may omit or customize individual settings destinations.
- Root diagnostics remain a separate explicitly confirmed capability and cannot be embedded in a routine.
- Emulator/device interaction must be verified manually; CI unit tests cannot prove OEM-specific intent resolution.
