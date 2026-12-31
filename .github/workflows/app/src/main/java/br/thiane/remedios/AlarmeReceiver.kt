package br.thiane.remedios
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import org.json.JSONObject
class AlarmeReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getStringExtra("id") ?: return
        val tit = intent.getStringExtra("titulo") ?: "Hora do remédio"
        val desc = intent.getStringExtra("desc") ?: ""
        val cid = "canal_alarme_remedios"
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val som = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val at = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            nm.createNotificationChannel(NotificationChannel(cid, "Alarmes de Remédios", NotificationManager.IMPORTANCE_HIGH).apply { setSound(som, at); enableVibration(true) })
        }
        val ab = PendingIntent.getActivity(ctx, id.hashCode(), Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val nf = NotificationCompat.Builder(ctx, cid).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle(tit)
            .setContentText(if (desc.isNotBlank()) desc else "Toque para abrir e marcar como tomado")
            .setPriority(NotificationCompat.PRIORITY_MAX).setCategory(NotificationCompat.CATEGORY_ALARM).setAutoCancel(true).setContentIntent(ab).build()
        nm.notify(id.hashCode(), nf)
        ctx.getSharedPreferences("alarmes_remedios_prefs", Context.MODE_PRIVATE).getString(id, null)?.let { runCatching { AlarmeStore.agendarProximo(ctx, JSONObject(it)) } }
    }
}
