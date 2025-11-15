# حافظ فقط على الحقول والطرق الموسومة بـ @Inject في Dagger/Hilt
-keepclassmembers class dagger.** {
    @javax.inject.Inject <fields>;
    @javax.inject.Inject <methods>;
}
-dontwarn dagger.**

# حافظ فقط على الكلاسات الموسومة بـ @Entity أو @Dao في Room (حسب استخدامك)
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *

# حافظ على الحقول المعلنة بـ @Keep فقط
-keep @androidx.annotation.Keep class *
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# حافظ على Parcelable فقط
-keepclassmembers class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# قواعد Firebase و Google Play Services (تجنب التحذيرات)
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# قواعد Kotlin Serialization
-keepclassmembers class kotlinx.serialization.** { *; }
-dontwarn kotlinx.serialization.**

# حافظ على معلومات المصدر وأرقام السطر
-keepattributes SourceFile,LineNumberTable

# استثناء التحذيرات الخاصة بالكوروتين
-dontwarn kotlinx.coroutines.**

# حافظ على الـ ViewModel constructors فقط
-keepclassmembers class androidx.lifecycle.ViewModel {
    <init>(...);
}

# حافظ فقط على الكومبوزابل (Composable) المعنونة (هنا نركز فقط على الannotation)
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-dontwarn androidx.compose.**

# منع حذف enum classes
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
