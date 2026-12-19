<h1 align="center">
  <img src="docs/sidepress.svg" alt="Sidepress" width="450">
</h1>

<p align="center"><strong>Three shortcuts on the Vivo S1’s left-side Smart Button.</strong></p>
<p align="center">Version 1.1 · Vivo S1 (1907) · No root · Works offline · <a href="LICENSE">MIT License</a></p>
<p align="center"><a href="https://github.com/vinayakpawar777/Sidepress/releases/download/v1.1/Sidepress-v1.1.apk"><strong>Download APK · v1.1</strong></a> · <a href="https://github.com/vinayakpawar777/Sidepress/releases/tag/v1.1">Release notes &amp; checksum</a> · <a href="#build-and-install">Build from source</a> · <a href="#privacy-and-permissions">Privacy</a></p>

Sidepress gives the Vivo S1’s dedicated Assistant button a new job. Tap once to open the dialer, twice to toggle the flashlight, or three times to open Instagram. Those are the shortcuts shown below. You can change each one independently.

<p align="center">
  <img src="docs/screenshots/dark.png" alt="Dark home screen with active shortcuts for the dialer, flashlight and Instagram" width="23%">
  <img src="docs/screenshots/actions.png" alt="Double-tap action picker with Flashlight selected and media controls below" width="23%">
  <img src="docs/screenshots/light.png" alt="Light theme with shortcuts paused using the master switch" width="23%">
  <img src="docs/screenshots/timing.png" alt="Tap interval slider at the default of 360 milliseconds" width="23%">
</p>

<p align="center"><sub>Captured on a Vivo S1 running Android 12 and Funtouch OS 11.5</sub></p>

## Quick start

1. [Download the signed APK](https://github.com/vinayakpawar777/Sidepress/releases/download/v1.1/Sidepress-v1.1.apk) on your phone, open it and follow Android’s installation prompts. No computer or USB debugging is needed.
2. Open **Sidepress** and tap **Button input → Accessibility**. Find **Sidepress** in Android’s accessibility settings and enable it.
3. Return to Sidepress. Turn on the top switch and **Test mode**. Try one, two and three quick taps. The status panel shows the last gesture and its time.
4. Tap a gesture card and choose an action. **Open another app** lets you search by name or package.
5. Turn off **Test mode** to run your shortcuts. The top switch pauses them all without clearing your choices.

**Wake the display first.** On the tested S1, double-tapping worked on the illuminated lock screen. With the display fully asleep, Android did not reliably deliver the taps to Accessibility. You can wake the phone with the power button and use the flashlight without unlocking.

## What you can assign

| Group | Actions |
| --- | --- |
| Apps & tools | Camera, flashlight, WhatsApp or another installed app |
| Media | Play or pause, previous or next track, media volume up or down |
| Sound | Silent, vibrate, ring or cycle through all three |
| Phone | Open the dialer, call a saved number or end a mobile call |
| System | Take a screenshot, show notifications, open quick settings or lock the screen |

### Make it yours

- **Tap interval** adjusts the gap between taps from 240 to 600 ms. Start at 360 ms. Increase it if a double tap becomes two singles. A longer interval also delays single and double actions.
- **Lock screen shortcuts** let you choose a different action for each gesture while the lock screen is lit. Select **Do nothing** to disable one there.
- **End call on single tap** takes priority during a mobile call, including while dialing. Internet calls may behave differently.
- **Haptic feedback** gives one pulse per tap. The top-right icon switches between dark and light themes.
- **Local backup** saves one setup on the phone, including any assigned numbers. Restoring pauses shortcuts for review. Uninstalling deletes the backup.

> [!WARNING]
> **Call a number** dials immediately on an unlocked phone after setup. In Accessibility mode, holding the button counts as one tap. Choose **Open dialer** if you want to confirm the number yourself.

## Build and install

The Windows build uses the Android SDK directly, without Gradle. Local builds use a different signing key from the GitHub release. Android cannot install one over the other. Record your shortcuts before switching, as uninstalling clears the app’s local backup too.

**Requirements** · PowerShell 7.3 or newer, JDK 17, Android SDK Platform 35, Build Tools 35.0.0 and Platform Tools. Set `JAVA_HOME` and `ANDROID_HOME` to your JDK and SDK folders. Put `adb` on your PATH.

Run these commands in PowerShell with USB debugging authorized on the S1.

```powershell
git clone https://github.com/vinayakpawar777/Sidepress.git
cd Sidepress
pwsh -File .\build.ps1
adb -d install -r .\Sidepress.apk
```

The build creates and verifies `Sidepress.apk`. Keep the generated `sidepress.jks` private and retain it for updates. It is a local debug key with a development password. Use a separate protected key for distribution.

After installation, Accessibility mode runs on the phone. You can disconnect USB and turn off USB debugging. If the service stops after a reboot, re-enable Sidepress in Accessibility settings.

<details>
<summary><strong>Optional USB helper for a true long press</strong></summary>

The S1 supplies press events to Accessibility without matching release events. Sidepress counts taps on scan code `600`. The optional [helper](helper/Bridge.java) reads the physical keypad directly and can measure how long you hold the key.

| Input | Gestures | After restart |
| --- | --- | --- |
| Accessibility | Single, double, triple | Works while the service remains enabled |
| USB helper | Single, double, hold for 600 ms | Start the helper again from a computer |

Build the project first, open the app, then run the following with USB debugging authorized.

```powershell
pwsh -File .\Start-Button.ps1
```

You can unplug after starting. The helper takes priority and uses a fixed 320 ms double-tap window. Long press and triple tap keep separate assignments. The USB label indicates the selected mode. Check the last gesture time to verify it is running.

To stop the helper and remove its temporary files, reconnect USB and run these commands.

```powershell
pwsh -File .\Start-Button.ps1 -Stop
adb -d shell rm -f /data/local/tmp/sidepress.dex /data/local/tmp/sidepress.log
```

Choose **Button input → Accessibility** in Sidepress to switch back.

</details>

## Privacy and permissions

Sidepress has no internet permission, analytics or advertising SDK. Settings stay in private app storage. The [Accessibility service](res/xml/keys.xml) requests key filtering and cannot retrieve window content. The [key handler](src/Keys.java) ignores other scan codes. The screenshot action asks Android to take a system screenshot.

| Access | Purpose |
| --- | --- |
| Accessibility | Recognize Smart Button taps and request system actions |
| Camera | Toggle the flashlight and launch the camera |
| Phone | Place direct calls, check call state and end mobile calls |
| Audio settings and Do Not Disturb access | Change ringer modes where Android requires it |
| Vibration | Optional tap feedback |

You can use app shortcuts without granting phone access. Direct-call numbers appear on their gesture cards, so check them before sharing screenshots.

## Troubleshooting

- **No taps detected?** Check the master switch and Android’s Accessibility setting. Try Test mode with the screen awake. This project targets the Vivo S1 (1907), not the power or volume buttons.
- **Assistant also opens?** Sidepress leaves Vivo’s own key handling intact. If your firmware offers Smart Button settings, select **None** for the conflicting action.
- **An action is blocked?** Android can restrict background launches, protected screenshots, lock-screen access and call control. For silent or ring mode, check **Sound access** in Sidepress.

## Development

[Gesture recognition](src/Taps.java) · [Action dispatch](src/Actions.java) · [Interface](src/Main.java) · [Gesture tests](tests/Test.java)

Run the dependency-free timing tests from the project root with the JDK on your PATH.

```powershell
javac -d out/test tests/Test.java src/Gestures.java src/Taps.java
java -cp out/test local.sidepress.Test
```

The tests cover tap counts, custom intervals, cancellation and the USB helper’s hold detection. Device-specific actions still need testing on a phone.
