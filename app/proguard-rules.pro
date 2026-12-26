# Project specific ProGuard/R8 rules for VeyraPlay (Pakplay)

# Keep line numbers for crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room entities and database classes
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Media3 / ExoPlayer
-dontwarn androidx.media3.**
-keepclassmembers class * implements androidx.media3.exoplayer.Renderer {
    public <init>(...);
}

# Coil video decoder
-dontwarn coil.**
-keepclassmembers class * implements coil.decode.Decoder$Factory {
    public <init>(...);
}

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
}
