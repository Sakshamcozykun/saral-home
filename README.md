# Saral Home

A lightweight, **100% offline, ad-free** Android launcher built in **Kotlin** with **Jetpack Compose**, designed specifically for elderly users.

## Features

- **Single, non-scrollable home screen**: No swipe gestures, no automatic app drawer, and long-press actions disabled so nothing moves accidentally.
- **High-contrast, zero-clutter UI**: Solid dark background, oversized clock & date, extra-large battery percentage readout with charging indicator, and huge solid colored buttons.
- **Big full-width Fast Dials card** (default 5 pinned family contacts, adjustable from 1 to 8 in Settings): large photos/initials, huge bold names, and one-tap **direct calling** (never opens the dialer keypad!).
- **Emergency Services shortcut**: small red button at the top-right of the Home screen, programmable to **112** (all-in-one), **100** (police), **108** (ambulance), **101** (fire) or any custom number, with an editable label and button color.
- **2 huge bottom buttons** (default: **WhatsApp** + **Phone**, camera removed — both customizable to any app or single speed-dial contact).
- **Auto-return to Home after a call ends**: Automatically brings Saral Home back to the front as soon as a call **started from Saral Home** hangs up so elderly users never have to press Back. Missed, rejected, failed or unrelated calls never hijack the screen.
- **4-digit PIN-protected Family Settings**: Default PIN is `1234` (salted SHA-256 hash stored locally). Change it inside Settings.
  - Edit any of the 4 buttons
  - Pick contacts straight from the phone's Contact Picker (photos are copied locally for offline speed)
  - Open the full searchable list of all installed apps
  - Set Saral Home as the default Home Launcher
- **Completely offline**: Zero `INTERNET` permission, zero ads, zero analytics, zero telemetry.
- **Built-in Voice Guide (read-aloud) + TalkBack ready**: flip the **VOICE ON / VOICE OFF** switch on the Home screen (or the Voice Guide switch in Family Settings) to make Saral Home read the clock, battery, fast dials, PIN keys and buttons aloud using the phone's offline TextToSpeech voice — no Android settings needed. Every control also carries a TalkBack label and button role, and the PIN error is announced as a live region. For whole-phone read-aloud (other apps, calls, messages), Family Settings and the setup guide include a **Phone-wide Voice (TalkBack)** shortcut that opens Android's Accessibility → TalkBack screen; Voice Guide pauses automatically while TalkBack is on. Home shows a **Make Saral Home always open** banner to set it as the default launcher so it opens every time the phone starts.
- **One-time setup tip**: Guides family through enabling Android **Private DNS** (`dns.adguard-dns.com`) for ad blocking and **App Pinning / Screen Pinning** to prevent accidental exits.

## Permissions Used

| Permission | Why |
|---|---|
| `CALL_PHONE` | Places speed-dial calls immediately without opening the dialer keypad. |
| `READ_PHONE_STATE` | Detects when a call ends so Saral Home can return automatically. |
| `SYSTEM_ALERT_WINDOW` | Optional (user-granted): guarantees auto-return to Home after a call even on strict OEM skins (Samsung, Xiaomi, Vivo, Oppo, OnePlus). |
| `<queries>` (Launcher apps) | Lets family pick apps to pin and access the full app list inside PIN-protected Settings. |

No `INTERNET`, no `READ_CONTACTS`, no location, no storage permissions required.

## How to Install & Try on Your Phone

### Option 1: Download the ready-made APK from GitHub Actions (No Android Studio needed!)
1. Open this repo on GitHub → go to the **Actions** tab.
2. Click the latest green **Build Saral Home APK** workflow run.
3. Scroll to **Artifacts** and download **`SaralHome-debug-apk`**.
4. Unzip it on your phone (or computer and transfer `SaralHome-debug.apk` via USB/WhatsApp/Drive).
5. Tap `SaralHome-debug.apk` → allow **Install unknown apps** if prompted → tap **Install**.
6. Open **Saral Home** from your app drawer to test safely first!
7. When happy with it, tap **Settings** (top-left) → enter PIN **`1234`** → tap **Set as Default Home Screen**.

### Option 2: Run directly from Android Studio (USB cable)
1. Enable **Developer options** & **USB debugging** on your phone.
2. Open this folder in **Android Studio** and let Gradle sync.
3. Connect your phone via USB and click **Run ▶**.

### How to Switch Back to Your Normal Home Screen
- Go to **Android Settings → Apps → Default apps → Home app** and choose your original launcher (or uninstall Saral Home).
