## Downmuxer
> [!NOTE]
> **Downmuxer** is a free and open-source **Android** media downloader and converter built with **Jetpack Compose**, powered by [**YoutubeDL-Android Next**](https://github.com/hussain-najeb/youtubedl-android-next):
> 1. Full [**yt-dlp**](https://github.com/yt-dlp/yt-dlp) downloading with quality presets from **144p up to 4K (2160p)** for video and **Best / High / Medium / Low** for audio.
> 2. Built-in **FFmpeg 9.0.2** converter tab with **MediaCodec** hardware encoding and software fallback for video, audio, and images.
> 3. **Quick Downloads** (one-tap clipboard download right from the Home screen) and **Sequential Downloads** (background multi-URL queue).
> 4. Ships [**QuickJS-NG**](https://github.com/quickjs-ng/quickjs), [**Aria2-Next**](https://github.com/AnInsomniacy/aria2-next), and [**Curl-Impersonate**](https://github.com/hussain-najeb/curl-impersonate) (`curl_cffi`) out of the box — no Termux setup required.
> 5. Native **Android Share Sheet** integration for both URLs (straight to Downloader) and local video/audio/image files (straight to Converter).
> 6. Local **Room** download history, **WorkManager** background tasks with tap-to-open notifications, and user-prompted **yt-dlp** updates (`Stable`, `Nightly`, or `Master`).
> 7. **100% FOSS** (GPL-3.0) — zero ads, zero trackers, no proprietary Google Play Services or Firebase dependencies (`dependenciesInfo` stripped).

> [!IMPORTANT]
> **Downmuxer** is currently at `v1.0.0` (early public release). Everything works end-to-end on Android 10+ (API 29+), and if you run into a bug or broken extractor, please open an issue on [GitHub](https://github.com/hussain-najeb/Downmuxer/issues).

# What is Downmuxer?

Usually, getting an up-to-date **yt-dlp** setup with **QuickJS**, **Curl-Impersonate**, **Aria2**, and a modern **FFmpeg** on **Android** meant setting up **[Termux](https://termux.dev/en/)** and juggling CLI flags every time you wanted to save or convert a file. **Downmuxer** wraps that entire updated stack inside a native **Jetpack Compose** app, backed by [**YoutubeDL-Android Next**](https://github.com/hussain-najeb/youtubedl-android-next).

The underlying stack bundled with Downmuxer consists of:

| Library | Version |
| --- | ---: |
| YoutubeDL-Android Next | v1.0.0 |
| yt-dlp (bundled, user-updatable) | 2026.11.04.232659 |
| FFmpeg / FFprobe | v9.0.2 |
| QuickJS-NG | v0.18.0 |
| Aria2-Next | v3.0.10 |
| Python | v3.14.6 |
| Curl-CFFI / Curl-Impersonate | 0.17.0b2 (`cffi 2.1.1`) |
| Android Min SDK | API 29 (Android 10) |
| Android Target / Compile SDK | API 37 |

> [!NOTE]
> **yt-dlp** is never silently updated in the background. Whenever you want a newer **yt-dlp** release, you can trigger an update manually from **Preferences → Downloader Settings → Update Yt-dlp** (`Stable`, `Nightly`, or `Master`).

# How To Install:

Requires **Android 10 (API 29)** or newer.

- Grab the APK that matches your phone's CPU architecture from the [**Releases**](https://github.com/hussain-najeb/Downmuxer/releases) page:
  - **`arm64-v8a`** — almost all modern Android phones and tablets.
  - **`armeabi-v7a`** — older 32-bit ARM devices.
  - **`x86_64`** — Android emulators and x86_64 Chromebooks/tablets.
- Or track releases automatically with [**Obtainium**](https://github.com/ImranR98/Obtainium) (and **IzzyOnDroid** once listed).

> [!TIP]
> Downloaded files are saved to your public `Downloads/downmuxer/` folder via **MediaStore**, and converted files from the FFmpeg tab are saved to `Downloads/downmuxer/converter/`.

## Downloader

The **Downloader** tab is built around **yt-dlp** running inside a foreground **WorkManager** job so downloads keep going even if you switch apps or lock your phone.

- Paste a URL, hit **Go** on your keyboard (or tap Download), pick **Video** (`4K`, `1440p`, `1080p`, `720p`, `480p`, `360p`, `240p`, `144p`) or **Audio** (`Best`, `High`, `Medium`, `Low`), and let it run.
- Share any link directly from YouTube, Reddit, X, or your browser via Android's **Share → Downmuxer** sheet to jump straight into the Downloader with the URL already extracted and filled in.
- Full control over **yt-dlp** behavior in **Preferences** and **Downloader Arguments**:
  - **QuickJS-NG** toggle for YouTube JS challenge solving.
  - **Chrome fingerprint impersonation** (`--impersonate chrome`) via **Curl-Cffi** / **Curl-Impersonate**.
  - **Aria2-Next** mode (`Disabled`, `EdgeCaseOnly`, or `Always`) or native concurrent fragments / FFmpeg HLS downloader.
  - **SponsorBlock** with selectable categories (`sponsor`, `selfpromo`, `interaction`, etc.).
  - **Audio & Video formats** (`mp3`, `opus`, `flac`, `m4a` / `mp4`, `mkv`, `webm`, `avi`), optional video re-encoding, playlist toggle, thumbnail conversion & embedding, sleep requests, fragment/general retries, IPv4/IPv6 forcing, and Wi-Fi / cellular constraints.
  - Optional live **yt-dlp** verbose logs viewer for debugging failed URLs.

## Quick Downloads & Sequential Queue

- **Quick Downloads:** Enable it in Preferences, and a quick-action button appears right on the **Downloader** card on the Home screen. One tap grabs the URL from your clipboard and starts downloading immediately with your saved preset format and resolution.
- **Sequential Downloads:** Built for downloading a batch of links unattended. Add multiple URLs, configure the bulk format and quality in the bottom sheet (from `144p` to `4K` or `Best`–`Low` audio), hit download, and walk away — each entry runs in sequence with per-item progress, cancellation, and logs.

## History

Every completed download (when History is enabled) is stored locally in a **Room** database:
- Sort entries **A–Z** or **by file size**.
- Tap any entry to inspect its full metadata (title, uploader, duration, resolution, size, extractor, format), open the local file in your media player, open the original webpage, or copy the URL.
- Delete individual entries or clear the entire history table (with a confirmation dialog).

## Converter (FFmpeg)

Instead of shipping a second copy of FFmpeg, **Downmuxer** reuses the **FFmpeg 9.0.2** and **FFprobe** binaries bundled in **YoutubeDL-Android Next** (`YoutubeDL.getFFmpegBinary()`, `getFFprobeBinary()`, `getFFLibPath()`).

- Pick any local media file — or send one directly from your gallery/file manager using **Share → Downmuxer** — and convert between:
  - **Video:** `MP4`, `MKV`, `MOV`, `AVI`, `WEBM`
  - **Audio:** `WAV`, `MP3`, `M4A`, `FLAC`, `OGG`, `OPUS`
  - **Images:** `GIF`, `JPG`, `PNG`, `WEBP`
- Tune audio bitrate (`64k`–`320k`), audio normalization, mono downmix, video compression, target resolution, CRF quality, thread limits, and **MediaCodec** hardware acceleration in **Preferences → Converter Settings**.
- Conversions run in a foreground **WorkManager** worker with live progress parsed from `ffprobe` + `ffmpeg -progress`, tap-to-open completion/failure notifications, a full log viewer, and a **Play** button right on the finished card.

## Documentation and Building From Source

You do not need to build the app yourself to use Downmuxer — signed split APKs are published on the [Releases](https://github.com/hussain-najeb/Downmuxer/releases) page.

However, if you want to compile **Downmuxer** locally, inspect the build variants, set up release signing, or run the unit tests, refer to the [**Build Documentation**](BUILD.md). For how the native `.so` toolchains (**Python**, **FFmpeg**, **QuickJS-NG**, **Aria2-Next**, **Curl-Impersonate**) are cross-compiled from source, see [**YoutubeDL-Android Next's Build Documentation**](https://github.com/hussain-najeb/youtubedl-android-next/blob/master/build-scripts/BUILD.md).

## License

**Downmuxer** is licensed under the **GNU General Public License v3.0 (GPL-3.0)** — see [LICENSE](LICENSE) for full details.
