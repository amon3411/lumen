# ProGuard rules for Vesta (Lumen) Android app
# Keep the Native JavascriptInterface class and its methods
-keep class com.amon3411.lumen.MainActivity$Native { *; }
-keepclassmembers class com.amon3411.lumen.MainActivity$Native {
    @android.webkit.JavascriptInterface *;
}

# Keep WebView-related classes
-keep class android.webkit.WebView { *; }
-keep class android.webkit.WebViewClient { *; }
-keep class android.webkit.WebChromeClient { *; }

# Keep Android permission and notification classes
-keep class android.Manifest { *; }
-keep class android.app.Notification { *; }
-keep class android.app.NotificationChannel { *; }
-keep class android.app.NotificationManager { *; }
-keep class android.content.PermissionRequest { *; }

# Keep shared preferences and keys
-keep class android.content.SharedPreferences { *; }
-keep class android.content.SharedPreferences$Editor { *; }

# Keep cryptography classes
-keep class java.security.KeyStore { *; }
-keep class javax.crypto.Cipher { *; }
-keep class javax.crypto.KeyGenerator { *; }
-keep class javax.crypto.SecretKey { *; }
-keep class javax.crypto.spec.GCMParameterSpec { *; }

# Keep native methods and activity
-keep class com.amon3411.lumen.MainActivity { *; }
-keepclassmembers class com.amon3411.lumen.MainActivity {
    *;
}