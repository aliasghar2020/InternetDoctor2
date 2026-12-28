# ============================================
# ✅ قوانین ProGuard/R8 برای InternetDoctor2
# ============================================

# ✅ حفظ کلاس‌های ViewModel
-keep class com.ali.internetdoctor2.viewmodel.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>();
}

# ✅ حفظ کلاس‌های Repository و Data
-keep class com.ali.internetdoctor2.data.** { *; }
-keep class com.ali.internetdoctor2.network.** { *; }
-keep class com.ali.internetdoctor2.diagnosis.** { *; }
-keep class com.ali.internetdoctor2.service.** { *; }
-keep class com.ali.internetdoctor2.utils.** { *; }

# ✅ حفظ data class ها
-keep class com.ali.internetdoctor2.data.* { *; }
-keep class com.ali.internetdoctor2.network.* { *; }

# ✅ حفظ enum ها
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ✅ حفظ کلاس‌های Compose
-keep class androidx.compose.** { *; }
-keep class kotlin.Metadata { *; }

# ✅ حفظ کلاس‌های JSON
-keep class org.json.** { *; }
-keepclassmembers class * {
    @org.json.* <fields>;
}

# ✅ حفظ کلاس‌های WebView (برای پنل مودم)
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(android.webkit.WebView, java.lang.String, android.graphics.Bitmap);
    public boolean *(android.webkit.WebView, java.lang.String);
}
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public void *(android.webkit.WebView, java.lang.String);
}

# ✅ حفظ کلاس‌های Service
-keep class com.ali.internetdoctor2.service.** { *; }

# ✅ حفظ کلاس‌های Widget
-keep class com.ali.internetdoctor2.widget.** { *; }

# ✅ حفظ کلاس‌های Receiver
-keep class com.ali.internetdoctor2.receiver.** { *; }

# ✅ جلوگیری از obfuscate نام متدهای public
-keepclassmembers class * {
    public <methods>;
}

# ✅ حفظ annotation ها
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# ✅ Rules for Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ✅ Rules for DataStore
-keep class androidx.datastore.** { *; }

# ✅ Rules for Navigation
-keep class androidx.navigation.** { *; }

# ✅ Rules for Material Icons
-keep class androidx.compose.material.icons.** { *; }

# ✅ Rules for Network
-keep class java.net.** { *; }
-keep class javax.net.ssl.** { *; }

# ✅ Rules for AlarmManager و BroadcastReceiver
-keep class com.ali.internetdoctor2.service.AutoTestReceiver { *; }
-keepclassmembers class com.ali.internetdoctor2.service.AutoTestReceiver {
    public <init>();
}
