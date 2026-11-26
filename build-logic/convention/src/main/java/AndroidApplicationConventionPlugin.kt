import com.android.build.api.dsl.ApplicationExtension
import ir.wordpressdashboard.build_logic.convention.configureKotlinAndroid
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin: Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("com.android.application")
                apply("org.jetbrains.kotlin.android")
            }

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                // targetSdk 36 (Android 16) — از ۳۱ اوت ۲۰۲۶ گوگل‌پلی برای اپ جدید و آپدیت‌ها الزامی است.
                // compileSdk عمداً 35 مانده (KotlinAndroid.kt) تا بیلد بدون دانلود SDK 36
                // و بدون ارتقای AGP/Gradle (که از ایران دشوار است) انجام شود.
                defaultConfig.targetSdk = 36

                packaging {
                    resources {
                        excludes += "/META-INF/{AL2.0,LGPL2.1}"
                    }
                    jniLibs {
                        useLegacyPackaging = false
                    }
                }
            }
        }
    }
}
