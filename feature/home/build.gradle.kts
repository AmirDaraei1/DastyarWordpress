plugins {
    alias(libs.plugins.dastyarwordpress.android.feature)
    alias(libs.plugins.dastyarwordpress.android.library.compose)
    alias(libs.plugins.dastyarwordpress.android.hilt)
    alias(libs.plugins.dastyarwordpress.network.dependencies)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ir.wordpressdashboard.feature.home"

    // باید با flavorهای ماژول app یکی باشد تا سورس‌ست‌های bazaar/play فعال شوند
    flavorDimensions += "store"
    productFlavors {
        create("bazaar") { dimension = "store" }
        create("play") { dimension = "store" }
    }
}
dependencies {
    implementation(project(":core:network"))
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")
    implementation(libs.coil.compose) {
        exclude(group = "androidx.exifinterface", module = "exifinterface")
    }
    implementation(libs.androidx.activity.compose)
    // CameraX حذف شد - از TakePicture intent استفاده می‌شود نه CameraX مستقیم
    // implementation(libs.androidx.camera.camera2)
    // implementation(libs.androidx.camera.lifecycle)
    // implementation(libs.androidx.camera.view)
    implementation(libs.google.accompanist.permissions)
    implementation(libs.google.accompanist.swiperefresh)

    // حذف پس‌زمینه با هوش مصنوعی — ML Kit Subject Segmentation (unbundled / بدون .so داخل APK،
    // مدل از طریق Google Play Services دانلود می‌شود، پس الزام 16KB گوگل‌پلی رعایت می‌ماند)
    implementation("com.google.android.gms:play-services-mlkit-subject-segmentation:16.0.0-beta1")

    // تبلیغات تپسل (Tapsell Plus) — فقط در نسخه‌ی کافه‌بازار (bazaarImplementation).
    // در نسخه‌ی گوگل‌پلی اصلاً وارد APK نمی‌شود.
    "bazaarImplementation"("ir.tapsell.plus:tapsell-plus-sdk-android:2.3.3")

    // تبلیغات AdMob (Google Mobile Ads) — فقط در نسخه‌ی گوگل‌پلی (playImplementation).
    // نکته‌ی مهم: نسخه‌های 24+ با Kotlin 2.x کامپایل شده‌اند و با Kotlin 1.9.23 این پروژه
    // سازگار نیستند («metadata is 2.3.0, expected 1.9.0»). نسخه‌ی 23.0.0 آخرین نسخه‌ی
    // سازگار با Kotlin 1.9 است و API تبلیغِ تمام‌صفحه در آن عیناً یکسان است.
    "playImplementation"("com.google.android.gms:play-services-ads:23.0.0")
}

