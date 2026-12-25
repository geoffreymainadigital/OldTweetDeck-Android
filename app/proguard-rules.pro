# Keep JavascriptInterface bridge methods used by WebView
-keepclassmembers class com.oltd.android.MainActivity$OtdAndroidBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes *Annotation*
