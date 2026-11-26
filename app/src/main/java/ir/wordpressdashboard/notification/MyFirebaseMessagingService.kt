package ir.wordpressdashboard.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import ir.wordpressdashboard.MainActivity
import ir.wordpressdashboard.R

/**
 * سرویس دریافت پیام‌های Firebase Cloud Messaging (نوتیفیکیشن).
 *
 * - onNewToken: توکنِ این دستگاه (اگر بخواهی به سرورِ خودت بفرستی برای ارسال هدفمند).
 * - onMessageReceived: وقتی اپ باز است، پیام این‌جا می‌آید و خودمان نوتیفیکیشن می‌سازیم.
 *   (وقتی اپ بسته/در پس‌زمینه است و پیام از نوع notification باشد، سیستم خودش نمایش می‌دهد.)
 */
class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "FCM token: $token")
        // در صورت نیاز: توکن را به سرور خودت بفرست تا بتوانی به این دستگاه پوش بزنی.
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "دستیار وردپرس"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // کانال نوتیفیکیشن (اندروید ۸+ الزامی است)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "اعلان‌ها",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "اعلان‌های دستیار وردپرس" }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // بهتر است بعداً یک آیکون سفیدِ مخصوص نوتیفیکیشن بگذاری
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    companion object {
        private const val TAG = "FCM"
        const val CHANNEL_ID = "default_channel"
    }
}
