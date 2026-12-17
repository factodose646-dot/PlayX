# Optional FFmpeg Decoder AAR Directory

PlayX supports an optional AndroidX Media3 FFmpeg software audio/video decoder extension for additional codec and container coverage (e.g., AC-3, E-AC-3, DTS, TrueHD, FLAC/ALAC edge profiles, and legacy containers).

## Setup Instructions
1. Build the official `media3-decoder-ffmpeg` AAR from the `androidx/media` repository matching `libs.versions.toml` (`media3 = 1.5.1`) with Android NDK.
2. Copy the resulting `.aar` (e.g. `lib-decoder-ffmpeg-release.aar`) into this `app/libs/` directory.
3. Set `playx.enableFfmpegDecoder=true` in `/gradle.properties`.
4. Sync Gradle. `RenderersFactoryProvider` in `com.zaidiinteractive.playx.player` will automatically detect `FfmpegAudioRenderer` at runtime via `FfmpegDecoderBridge`.
