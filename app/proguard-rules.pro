-keep class com.cleus.trainer.** { *; }
-keep class androidx.core.view.accessibility.** { *; }
-dontwarn com.cleus.trainer.**
-dontwarn androidx.core.**
-keepclassmembers class * extends android.accessibilityservice.AccessibilityService {
    public <init>();
}
-keepclassmembers class * extends android.content.BroadcastReceiver {
    public <init>();
}