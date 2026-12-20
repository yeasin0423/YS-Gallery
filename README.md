<p align="center">
  <img src="docs/assets/logo.png" alt="YS-Gallery logo" width="144">
</p>

<h1 align="center">YS-Gallery</h1>

<p align="center">
  <strong>A fast, private gallery and photo editor for Android.</strong><br>
  Offline by design · Samsung One UI styling · Material You colors<br>
  No account. No ads. No tracking.
</p>

<p align="center">
  <a href="https://github.com/yeasin0423/YS-Gallery/releases/latest"><img src="https://img.shields.io/github/v/release/yeasin0423/YS-Gallery?style=flat-square&label=release" alt="Latest release"></a>
  <a href="https://github.com/yeasin0423/YS-Gallery/actions/workflows/build-release.yml"><img src="https://img.shields.io/github/actions/workflow/status/yeasin0423/YS-Gallery/build-release.yml?style=flat-square&label=build" alt="Build status"></a>
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 10+">
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.0">
  <img src="https://img.shields.io/badge/Jetpack-Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material-You-6750A4?style=flat-square" alt="Material You">
  <img src="https://img.shields.io/badge/ABI-arm64--v8a_%7C_armeabi--v7a-555555?style=flat-square" alt="ARM64 and ARM">
  <img src="https://img.shields.io/badge/No_internet_permission-2ea043?style=flat-square" alt="No internet permission">
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square" alt="GPL-3.0 license">
</p>

<p align="center">
  <a href="https://github.com/yeasin0423/YS-Gallery/releases/latest"><img src="https://img.shields.io/badge/⬇_Download-Latest_release-2ea043?style=for-the-badge" alt="Download latest release"></a>
  &nbsp;
  <a href="https://github.com/yeasin0423/YS-Gallery/issues"><img src="https://img.shields.io/badge/Report_an_issue-555555?style=for-the-badge" alt="Report an issue"></a>
</p>

---

YS-Gallery is a private, offline gallery and a full-featured photo editor for Android. It browses
photos, videos and GIFs from internal storage and the SD card, edits photos entirely on-device, and
never needs a network connection. It is a personal fork of Prism Gallery, rebuilt around one clean
Samsung One UI experience, Material You theming and English only.

The app ships **without the internet permission**, so nothing can be uploaded, logged or collected.
Settings, thumbnails and edits stay on your phone.

## ✨ Highlights

| | |
| --- | --- |
| **🎨 One UI + Material You** | A Samsung One UI-inspired layout with full Material 3 color roles, frosted glass bars and smooth transitions. Material You follows your wallpaper live on Android 12+; fixed presets and custom accent colors generate a complete tonal palette. |
| **🔒 Private by design** | No internet permission, no analytics, no crash reporting, no ads and no account. Everything works offline. |
| **🖼️ Photos, videos & GIFs** | Browse internal storage and the SD card in a fast grid with pinch zoom, favorites, trash and adjustable graphics-quality tiers for older or low-memory phones. |
| **🎬 Fullscreen video player** | Edge-to-edge landscape playback, controls that stay readable over any frame, and sensor-based auto-rotation even when system rotation lock is on. Software FFmpeg decoders handle clips the phone's hardware decoder cannot play. |
| **✂️ Complete photo editor** | Crop, rotate, mirror, adjust, filters, frames, focus blur, manual blur, bokeh, drawing, mosaic and styled text — with undo/redo, before/after comparison and copy-first saving. |
| **🗂️ Albums & organization** | Create, rename, hide and nest albums; move media between albums; move whole albums between internal storage and the SD card. |
| **📱 System integration** | Receives photos and videos from other apps (“Open with”), appears in the system photo picker, expands camera hand-overs to the whole camera roll, and handles the system screenshot **Edit** action. |
| **🔍 Deep zoom** | Inspect huge photos and very long scroll screenshots all the way down to the pixels. |

## 📋 At a glance

| | |
| --- | --- |
| **Platform** | Android 10+ (API 29) |
| **Architectures** | `arm64-v8a` and `armeabi-v7a` |
| **Media** | Photos, videos and GIFs |
| **Storage** | Internal storage and SD card |
| **Editor** | Photos only; videos and GIFs are intentionally not editable |
| **Design** | Samsung One UI layout with Material You colors |
| **Language** | English |
| **Permissions** | Photo/video access only; no network access |
| **License** | GPL-3.0 |
| **Downloads** | Signed builds on the releases page |

## 🖌️ The editor

Open the editor from any photo. It has six focused tabs:

| Tab | What it does |
| --- | --- |
| **Crop** | Free or fixed ratios, quarter-turn rotation in either direction, horizontal or vertical mirror. |
| **Adjust** | Brightness, contrast, saturation, warmth, tint, black point, white point and highlights. |
| **Filters** | 27 live presets, 17 frames — from plain borders to film perforations, corner marks, coloured mats and printed captions — and 5 bokeh light styles. |
| **Blur** | **Focus area** keeps the subject sharp while softening the background with a feathered edge; **Manual blur** paints softening wherever you drag. |
| **Draw** | Brush, eraser and mosaic with one width slider and stroke or circular patch shapes. Mosaic paints hard square blocks, not blur. |
| **Text** | Multiple draggable, resizable and rotatable labels in 24 font styles, with outline, neon and shadow effects, typed in a floating writing bar above the keyboard. |

Everything else the editor needs is included: undo, redo and reset; a before/after button above the
photo (tap for a draggable split, hold to peek at the original); pinch zoom and pan; a live brush,
eraser, blur and mosaic size ring; and a confirmation when closing with unsaved edits. Edits save as a
copy by default, with a confirmed overwrite of the original as the alternative.

The live preview and the exported file run the same pipeline in the same order: mirror, rotate, crop,
colour matrix, portrait blur, blur and mosaic patches, bokeh, ink, labels, then the frame. **What you
see is what gets saved.**

## 🔐 Privacy

> **No internet permission.** YS-Gallery cannot send anything anywhere.

It only asks for access to your photos and videos. Albums, settings, thumbnails and edits are stored
locally on the device.

## ⬇️ Download

Signed builds are published on the
[releases page](https://github.com/yeasin0423/YS-Gallery/releases). Install the latest APK on an
Android 10+ ARM device (`arm64-v8a` or `armeabi-v7a`).

## 🛠️ Build from source

**Requirements:** JDK 17 or newer and Android SDK 34.

```sh
./gradlew assembleRelease
```

The APK is written to `app/build/outputs/apk/release/`. To sign your own build, create a git-ignored
`keystore.properties` in the project root:

```properties
storeFile=/path/to/your-release-key.jks
storePassword=...
keyAlias=...
keyPassword=...
```

### CI builds

There are two **manual** workflows (`workflow_dispatch`); a normal push does not start a build:

- **Build release APK** — the normal build. It uses the Gradle wrapper (`./gradlew`), which downloads
  Gradle 8.9 and verifies its SHA-256.
- **Build release APK (mirror)** — fallback for when `services.gradle.org` is unavailable. It downloads
  the same archive from this repository's `v2.7-b12` release, checks the same SHA-256 and runs that
  `gradle` directly.

Both upload `app-release-unsigned.apk` as a workflow artifact. The APK is built for `arm64-v8a` and
`armeabi-v7a` only.

## 🧱 Built with

- **Kotlin** + **Jetpack Compose** + **Material 3**
- **Coil 3** for image and video-frame loading
- **Media3 / ExoPlayer** + **NextLib FFmpeg** for software video decoding
- **Haze** for real backdrop blur behind glass bars and sheets
- **Profile Installer** with a baseline profile for smooth scrolling

## 🗂️ Project layout

```text
app/src/main/java/com/ys/gallery/   app shell, gallery, editor, design system
app/src/main/res/                    strings, themes, launcher icons
docs/                                README artwork
fastlane/metadata/android/en-US/     store listing (English only)
gradle/wrapper/                      Gradle 8.9 wrapper
.github/workflows/                   manual release builds
```

Development rules for this fork live in [AGENTS.md](AGENTS.md).

## 💛 Credits

- [Prism Gallery](https://github.com/Soretake/PrismGallery) by Soretake — the upstream project this
  fork is based on.
- Samsung One UI — the visual language the interface follows.

## ⚠️ Disclaimer

YS-Gallery is an independent project and is not affiliated with, endorsed by or connected to Samsung.
The One UI name is only used to describe the visual style the design is inspired by.
