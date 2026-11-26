package ir.wordpressdashboard.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * حذف پس‌زمینه‌ی تصویر با مدل هوش مصنوعی «Subject Segmentation» از Google ML Kit.
 *
 * مزیت نسبت به روش قبلی (flood-fill دستی):
 *  - روی هر پس‌زمینه‌ای کار می‌کند (شلوغ، گرادیان، سایه‌دار) نه فقط پس‌زمینه‌ی تک‌رنگ.
 *  - مدل به‌صورت unbundled از طریق Google Play Services دانلود می‌شود؛ هیچ فایل native (.so)
 *    داخل APK قرار نمی‌گیرد، بنابراین الزام 16KB گوگل‌پلی همچنان خودبه‌خود رعایت می‌شود.
 *
 * نیازمندی: دستگاه باید Google Play Services داشته باشد (روی دستگاه‌های دارای گوگل‌پلی برقرار است).
 */
object BackgroundRemover {

    private val segmenter by lazy {
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundBitmap() // خروجی: Bitmap شفاف فقط شامل سوژه
            .build()
        SubjectSegmentation.getClient(options)
    }

    /**
     * پس‌زمینه را حذف می‌کند و یک [Bitmap] شفاف (ARGB_8888) از سوژه برمی‌گرداند.
     * در صورت عدم تشخیص سوژه یا خطای مدل، استثناء پرتاب می‌شود تا فراخوان بتواند
     * به تصویر اصلی برگردد.
     */
    suspend fun removeBackground(context: Context, uri: Uri): Bitmap {
        val image = InputImage.fromFilePath(context, uri)
        return suspendCancellableCoroutine { cont ->
            segmenter.process(image)
                .addOnSuccessListener { result ->
                    val foreground = result.foregroundBitmap
                    if (foreground != null) {
                        cont.resume(foreground)
                    } else {
                        cont.resumeWithException(
                            IllegalStateException("سوژه‌ای در تصویر تشخیص داده نشد")
                        )
                    }
                }
                .addOnFailureListener { e -> cont.resumeWithException(e) }
        }
    }

    /**
     * مدل segmentation را از پیش از Google Play Services دانلود می‌کند.
     * بهتر است یک‌بار هنگام ورود به صفحه‌ی افزودن محصول صدا زده شود تا اولین
     * «حذف پس‌زمینه» با تأخیر دانلود مدل مواجه نشود. فراخوانی امن و بی‌خطر است.
     */
    fun ensureModelDownloaded(context: Context) {
        runCatching {
            val moduleInstall = ModuleInstall.getClient(context)
            val request = ModuleInstallRequest.newBuilder()
                .addApi(segmenter)
                .build()
            moduleInstall.installModules(request)
        }
    }

    /**
     * [bitmap] را به‌صورت PNG (که شفافیت را حفظ می‌کند) در cache ذخیره کرده و یک
     * content:// Uri از طریق FileProvider برمی‌گرداند (سازگار با Android 7+).
     */
    fun saveBitmapToCache(context: Context, bitmap: Bitmap): Uri {
        val file = File(context.cacheDir, "bg_removed_${System.currentTimeMillis()}.png")
        file.outputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )
    }
}
