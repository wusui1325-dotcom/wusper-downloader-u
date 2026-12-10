# Wusper Downloader U

Open-source, 100% local Android media downloader powered by embedded **yt-dlp**, **FFmpeg**, and **aria2c** (`com.wusper.downloader.u`).

## Highlights
- **100% Local Execution**: All metadata extraction, format probing, media downloading, and muxing run directly on your device—no external proxy servers or private API keys.
- **Automatic Hourly yt-dlp Updates**: Built-in `WorkManager` scheduler checks for `yt-dlp` updates every hour (toggleable in Settings) alongside one-tap manual updates.
- **Built-in Platform Login**: Embedded in-app browser for YouTube, Bilibili, X (Twitter), TikTok, Instagram, and Twitch with automatic login detection and local Netscape cookie export.
- **Full Theme & Color Customization**: Light / Dark / Follow System modes plus full per-token color customization with one-tap reset.
- **Custom Save Location**: Pick any folder on your device via Android Storage Access Framework (SAF).
- **Rich Download Controls**: Preferred video/audio codecs, concurrent connections, subtitles, cover art saving, and Bilibili danmaku (XML/ASS conversion, FPS, and soft/hard encoding options).
