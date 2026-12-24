# Strong R8 Source Code Protection & Obfuscation for AI Speaking Friend
-optimizationpasses 5
-repackageclasses 'o'
-allowaccessmodification
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Strip debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
}

# Keep Android entry point
-keep public class com.aispeakingfriend.app.MainActivity

# Keep OkHttp & Kotlin Coroutines safe
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn org.bouncycastle.**
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
