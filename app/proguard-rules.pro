# ============================================================================
#  ProGuard / R8 rules — DastyarWordpress (release build)
#  توجه: بیلد release دارای isMinifyEnabled=true و isShrinkResources=true است.
#  بدون قوانین زیر، اپ در حالت release (نه debug) هنگام فراخوانی API کرش می‌کند.
# ============================================================================

# ── kotlinx.serialization ────────────────────────────────────────────────
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,InnerClasses,Signature,EnclosingMethod

# نگه‌داشتن Serializerهای تولیدشده و Companionها برای همه‌ی مدل‌های پروژه
-keepclassmembers class ir.wordpressdashboard.** {
    *** Companion;
}
-keepclasseswithmembers class ir.wordpressdashboard.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class ir.wordpressdashboard.**$$serializer { *; }

# قانون عمومی kotlinx.serialization
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-keepclasseswithmembers class ** {
    @kotlinx.serialization.Serializable <fields>;
}
-dontnote kotlinx.serialization.**

# ── Retrofit 2 + OkHttp ──────────────────────────────────────────────────
-keepattributes Exceptions
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
# نگه‌داشتن اینترفیس‌های API (Retrofit با reflection به آن‌ها دسترسی دارد)
-keep,allowobfuscation interface ir.wordpressdashboard.api.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# ── Google ML Kit (Subject Segmentation) ─────────────────────────────────
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_** { *; }
-dontwarn com.google.mlkit.**

# ── Tapsell Plus (تبلیغات) ───────────────────────────────────────────────
-keep class ir.tapsell.plus.** { *; }
-keep class ir.tapsell.** { *; }
-dontwarn ir.tapsell.**

# ── Hilt / Dagger (معمولاً consumer rules دارند، برای اطمینان) ────────────
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-dontwarn dagger.hilt.**

# ── Kotlin metadata و coroutines ─────────────────────────────────────────
-keepclassmembers class kotlin.Metadata { *; }
-dontwarn kotlinx.coroutines.**
