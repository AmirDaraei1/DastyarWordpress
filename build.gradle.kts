plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.jetbrains.kotlin.android) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
    // Firebase (نوتیفیکیشن + Crashlytics)
    id("com.google.gms.google-services") version "4.4.2" apply false
    id("com.google.firebase.crashlytics") version "3.0.2" apply false
}

// Keep project-level repositories available to Android Gradle detached configurations.
allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// خاموش‌کردنِ تسک‌هایی که به سرورهای گوگل/فیلترشده نیاز دارند و برایِ ساختِ APK/AAB
// لازم نیستند:
//   • lintVital*  و  extract*Annotations  → play-sdk-proto از dl.google.com
//   • uploadCrashlyticsMappingFile*       → آپلودِ mapping به سرورهای Firebase
//     (خطای «Host name may not be empty»). گزارشِ کرش‌ها همچنان کار می‌کند؛ فقط
//     نمادگذاریِ خودکارِ خطوطِ کد در پنل انجام نمی‌شود.
// ─────────────────────────────────────────────────────────────────────────────
subprojects {
    tasks.matching { task ->
        task.name.startsWith("lintVital") ||
            (task.name.startsWith("extract") && task.name.endsWith("Annotations")) ||
            task.name.startsWith("uploadCrashlyticsMappingFile")
    }.configureEach {
        enabled = false
    }
}