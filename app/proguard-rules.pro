# PlayX ProGuard / R8 Rules — ZAIDI INTERACTIVE

# Preserve Media3 FFmpeg extension classes when optional AAR is bundled
-keep class androidx.media3.decoder.ffmpeg.** { *; }
-dontwarn androidx.media3.decoder.ffmpeg.**

# Preserve MediaSessionService reflection entry points
-keepclassmembers class * extends androidx.media3.session.MediaSessionService {
    <init>();
}
