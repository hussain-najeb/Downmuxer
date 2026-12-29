## Downmuxer

Downmuxer is a free, open-source Android media downloader and converter.

> [!NOTE]
> 1. Full [**yt-dlp**](https://github.com/yt-dlp/yt-dlp) downloading with quality presets for video and for audio.
> 2. Built-in **FFmpeg 9.0.2** converter tab with MediaCodec hardware encoding and software fallback for video, audio, and images.
> 3. Quick Downloads (one-tap clipboard download right from the Home screen) and Sequential Downloads (background multi-URL queue).
> 4. Ships [QuickJS-NG](https://github.com/quickjs-ng/quickjs), [Aria2-Next](https://github.com/AnInsomniacy/aria2-next), and [Curl-Impersonate](https://github.com/lexiforest/curl-impersonate) (`curl_cffi`) out of the box.
> 5. Native Android Share Sheet integration for both URLs (straight to Downloader) and local video/audio/image files (straight to Converter).
> 6. Local Room download history, WorkManager background tasks.

# Why?

Usually, getting an up-to-date **yt-dlp** setup with QuickJS, Curl-Impersonate, Aria2, and a modern **FFmpeg** on Android meant setting up **[Termux](https://termux.dev/en/)** and juggling CLI flags every time you wanted to save or convert a file. Downmuxer wraps that entire updated stack inside a native Compose app, backed by [**YoutubeDL-Android Next**](https://github.com/hussain-najeb/youtubedl-android-next), a fork that modernizes a lot of parts from the fantastic [youtubedl-android](https://github.com/yausername/youtubedl-android) . 

Some projects like [ytdlnis](https://github.com/deniscerri/ytdlnis) (great project btw) have curl and some of this stack, but are limited on the **FFmpeg** side, as in, it's not used outside the bounds of ytdlp, and doesn't support arm32 phones with it's curl stack and uses the default functionality instead, arm32 phones being a lot (mine included), so I cross-compiled a lot of the missing pieces and updated much of the stack, see upstream contributions to make this work:

- This one was for Curl-Impersonate for the [GitHub Actions](https://github.com/lexiforest/curl-impersonate/pull/342).
- This one was for using Android networking instead of [c-ares](https://github.com/lexiforest/curl-impersonate/pull/344) for requests, which played badly with Android.
- This one added Android as an actual target for curl, so upstream is patched and can be [cross-compiled with no errors](https://github.com/lexiforest/curl_cffi/pull/877) for future contributors!

This was just part of the effort to bring this stack to all android phones.


The underlying stack bundled with Downmuxer consists of:

| Library                          |                 Version |
| -------------------------------- | ----------------------: |
| yt-dlp (bundled, user-updatable) |       2026.11.04.232659 |
| **FFmpeg** / **FFprobe**         |                  v9.0.2 |
| QuickJS-NG                       |                 v0.18.0 |
| Aria2-Next                       |                 v3.0.10 |
| Python                           |                 v3.14.10 |
| Curl-CFFI / Curl-Impersonate     | 0.17.0b2 (`cffi 2.1.1`) |


Just for good measure, **yt-dlp** is never silently updated in the background. Whenever you want a newer **yt-dlp** release, you can trigger an update manually from Preferences then Downloader Settings then Update **yt-dlp** using the `Stable`, `Nightly`, or `Master` from the mainline project.

# How To Install:

Requires Android 10 (API 29) or newer.

- Grab the APK that matches your phone's CPU architecture from the [**Releases**](https://github.com/hussain-najeb/Downmuxer/releases) page:
  - **`arm64-v8a`**: available for most modern Android phones, tested with the full bundled stack.
  - **`armeabi-v7a`** (arm32): yes, this works too! This took a lot of effort to cross-compile, and was also tested on real hardware.
- You can track releases automatically with [**Obtainium**](https://github.com/ImranR98/Obtainium) and GitHub Releases as well.
- You can also (*by some sort of miracle*) get this app on [**F-Droid**](https://f-droid.org/packages/org.foss.downmuxer/) as well!

<a href="https://f-droid.org/packages/org.foss.downmuxer/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="60" /></a>
<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22org.foss.downmuxer%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fhussain-najeb%2FDownmuxer%22%2C%22author%22%3A%22hussain-najeb%22%2C%22name%22%3A%22Downmuxer%22%7D"><img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="60" /></a>
<a href="https://github.com/hussain-najeb/Downmuxer/releases"><img src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" alt="Get it on GitHub" height="60" /></a>

## Downloader

The Downloader tab is built around **yt-dlp** running inside a foreground WorkManager job so downloads keep going even if you switch apps or lock your phone.

- Paste a URL, hit Go on your keyboard (or tap Download), pick Video (`4K`, `1440p`, `1080p`, `720p`, `480p`, `360p`, `240p`, `144p`) or Audio (`Best`, `High`, `Medium`, `Low`), and let it run.
- Share any link directly from YouTube, Reddit, X, or your browser via Android's Share then Downmuxer sheet to jump straight into the Downloader with the URL already extracted and filled in.
- Full control over yt-dlp behavior in Preferences and Downloader Arguments:
  - QuickJS-NG toggle for YouTube JS challenge solving.
  - Chrome fingerprint impersonation (`--impersonate chrome`) via Curl-Cffi / Curl-Impersonate.
  - Aria2-Next mode (`Disabled`, `EdgeCaseOnly`, or `Always`) or native concurrent fragments / **FFmpeg** HLS downloader.
  - SponsorBlock with selectable categories (`sponsor`, `selfpromo`, `interaction`, etc.).
  - Audio & Video formats (`mp3`, `opus`, `flac`, `m4a` / `mp4`, `mkv`, `webm`, `avi`), optional video re-encoding, playlist toggle, thumbnail conversion & embedding, sleep requests and much more!
  - Optional live yt-dlp verbose logs viewer for debugging failed URLs.


Each download gives you a lot of info in each download card, see the picture here:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.jpg" alt="Download card" width="300" />

**yt-dlp** is also updated only with user consent:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.jpg" alt="yt-dlp update" width="300" />

## Quick Downloads & Sequential Queue

- Quick Downloads: Enable it in Preferences, and a quick-action button appears right on the Downloader card on the Home screen. One tap grabs the URL from your clipboard and starts downloading immediately with your saved preset format and resolution.
- Sequential Downloads: Built for downloading a batch of links unattended. Add multiple URLs, configure the bulk format and quality in the bottom sheet (from `144p` to `4K` or Best to Low audio), that is my preferred way of downloading, as it delegates everything to the background (just make sure to disable the battery optimization, so android doesn't destroy your download process!).


The sequential queue looks like this:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.jpg" alt="Sequential download queue" width="300" />

You can inspect the last downloaded media in the history tab:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.jpg" alt="Download history" width="300" />

## Converter (FFmpeg)

The **FFmpeg** implementation is just as substantial! With settings of its own, like mentioned it uses the 9.0.2 version, quite modern!

- Pick any local media file or send one directly from your gallery/file manager using Share then Downmuxer and convert them!
- The app supports these formats for its **FFmpeg** implementation:
  - For video: `MP4`, `MKV`, `MOV`, `AVI`, `WEBM`
  - For audio: `WAV`, `MP3`, `M4A`, `FLAC`, `OGG`, `OPUS`
  - For images: `GIF`, `JPG`, `PNG`, `WEBP`

This looks like this usually:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.jpg" alt="FFmpeg converter" width="300" />

- Conversions run in a foreground WorkManager worker with live progress parsed from `ffprobe` + `ffmpeg -progress`, a full log viewer as well for those like me who like the specifics.

A look at the settings:

<img src="fastlane/metadata/android/en-US/images/phoneScreenshots/8.jpg" alt="Settings" width="300" />

## Documentation and Building From Source

Visit the [Releases](https://github.com/hussain-najeb/Downmuxer/releases) page to download this app directly, or install and update it via [F-Droid](https://f-droid.org/packages/org.foss.downmuxer/) or Obtainium.

However, if you want to compile Downmuxer locally, refer to the [**Build Documentation**](BUILD.md). For how the native `.so` toolchains (Python, **FFmpeg**, QuickJS-NG, Aria2-Next, Curl-Impersonate) are cross-compiled from source, see [**YoutubeDL-Android Next's Build Documentation**](https://github.com/hussain-najeb/youtubedl-android-next/blob/master/build-scripts/BUILD.md), that document goes into the weeds of how this whole thing works.

## License

Downmuxer is licensed under the GNU General Public License v3.0 (GPL-3.0), see [LICENSE](LICENSE) for full details.
