import com.google.firebase.crashlytics.buildtools.gradle.CrashlyticsExtension
import ir.wordpressdashboard.build_logic.convention.implementation
import java.util.Properties

plugins {
    alias(libs.plugins.dastyarwordpress.android.application)
    alias(libs.plugins.dastyarwordpress.android.application.compose)
    alias(libs.plugins.dastyarwordpress.android.hilt)
    // Firebase plugins are applied conditionally below, because the repository
    // does not ship the private google-services.json file.
    id("com.google.gms.google-services") apply false
    id("com.google.firebase.crashlytics") apply false
}

val googleServicesJson = file("google-services.json")
val hasGoogleServicesConfig = googleServicesJson.exists()

if (hasGoogleServicesConfig) {
    pluginManager.apply("com.google.gms.google-services")
    pluginManager.apply("com.google.firebase.crashlytics")
}

android {
    namespace = "ir.wordpressdashboard"

    defaultConfig {
        // applicationId در هر flavor جداگانه تعیین می‌شود (بازار vs گوگل‌پلی).
        // versionCode باید در هر آپلود جدید بزرگ‌تر از قبلی باشد (برای هر فروشگاه مستقل).
        versionCode = 8
        versionName = "3.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // دو نسخه: کافه‌بازار (com.example.wordpressapi + تپسل) و گوگل‌پلی (ir.wordpressdashboard، بدون تپسل)
    flavorDimensions += "store"
    productFlavors {
        create("bazaar") {
            dimension = "store"
            applicationId = "com.example.wordpressapi"
        }
        create("play") {
            dimension = "store"
            applicationId = "ir.wordpressdashboard"
        }
    }

    signingConfigs {
        create("release") {
            // مقادیر را از keystore.properties بخوانید (آن فایل را به .gitignore اضافه کنید)
            val keystoreFile = rootProject.file("keystore.properties")
            if (keystoreFile.exists()) {
                val props = Properties()
                keystoreFile.inputStream().use { props.load(it) }
                storeFile = file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // فقط اگر keystore.properties موجود باشد امضا کن؛ در غیر این صورت
            // خروجیِ release بدون امضا ساخته می‌شود (برای تست). این از خطای
            // «SigningConfig "release" is missing required property "storeFile"» جلوگیری می‌کند.
            signingConfig = if (rootProject.file("keystore.properties").exists())
                signingConfigs.getByName("release") else null

            // آپلودِ خودکارِ فایلِ mapping به سرورهای Firebase را خاموش کن.
            // این آپلود به dl.google.com/firebase نیاز دارد که روی شبکه‌ی شما در دسترس
            // نیست و باعث خطای «Host name may not be empty» در تسکِ
            // uploadCrashlyticsMappingFile می‌شد. گزارش کرش‌ها همچنان کار می‌کند؛
            // فقط نمادگذاریِ خودکارِ خطوطِ کد در پنل انجام نمی‌شود.
            if (hasGoogleServicesConfig) {
                configure<CrashlyticsExtension> {
                    mappingFileUploadEnabled = false
                }
            }
        }
        debug {
            // applicationIdSuffix عمداً حذف شد: تا applicationId دیباگ همان package اصلی بماند
            // و پلاگین google-services بدون نیاز به ثبتِ نسخه‌ی «.debug» در Firebase کار کند.
            versionNameSuffix = "-debug"
        }
    }

}

dependencies {
    implementation(projects.feature.login)
    implementation(projects.feature.home)
    implementation(projects.core.common)
    implementation(projects.core.network)
    implementation(projects.core.domain)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation(libs.coil.compose)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.androidx.navigation.compose)

    // ── Firebase: نوتیفیکیشن (FCM) + رصد (Crashlytics) ──
    // BOM نسخه‌ی همه‌ی کتابخانه‌های Firebase را هماهنگ می‌کند.
    implementation(platform("com.google.firebase:firebase-bom:33.1.2"))
    implementation("com.google.firebase:firebase-messaging")
    implementation("com.google.firebase:firebase-crashlytics")
}
