package br.thiane.remedios
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONObject
import java.util.Calendar
object AlarmeStore {
    private const val PREFS = "alarmes_remedios_prefs"
    fun salvarEAgendar(ctx: Context, id: String, hora: String, inicio: String, dias: Int, titulo: String, desc: String) {
        val o = JSONObject().put("id", id).put("hora", hora).put("inicio", inicio).put("dias", dias).put("titulo", titulo).put("desc", desc)
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(id, o.toString()).apply()
        agendarProximo(ctx, o)
    }
    fun cancelar(ctx: Context, id: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(id).apply()
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(ctx, id.hashCode(), Intent(ctx, AlarmeReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.cancel(pi)
    }
    fun reagendarTodos(ctx: Context) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).all.values.forEach { v ->
            (v as? String)?.let { runCatching { agendarProximo(ctx, JSONObject(it)) } }
        }
    }
    fun agendarProximo(ctx: Context, o: JSONObject) {
        val id = o.getString("id")
        val hp = o.getString("hora").split(":")
        val h = hp.getOrNull(0)?.toIntOrNull() ?: return
        val m = hp.getOrNull(1)?.toIntOrNull() ?: return
        val ip = o.getString("inicio").split("-")
        val dias = o.optInt("dias", 0)
        val cal = Calendar.getInstance()
        if (ip.size == 3) cal.set(ip[0].toInt(), ip[1].toInt() - 1, ip[2].toInt())
        cal.set(Calendar.HOUR_OF_DAY, h); cal.set(Calendar.MINUTE, m); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val fim = if (dias > 0) (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, dias - 1) }.timeInMillis else null
        val agora = System.currentTimeMillis()
        while (cal.timeInMillis <= agora + 1000L) cal.add(Calendar.DAY_OF_MONTH, 1)
        if (fim != null && cal.timeInMillis > fim) { cancelar(ctx, id); return }
        val it = Intent(ctx, AlarmeReceiver::class.java).putExtra("id", id).putExtra("titulo", o.optString("titulo", "Hora do remédio")).putExtra("desc", o.optString("desc", ""))
        val pi = PendingIntent.getBroadcast(ctx, id.hashCode(), it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val op = PendingIntent.getActivity(ctx, id.hashCode(), Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (Build.VERSION.SDK_INT >= 21) am.setAlarmClock(AlarmManager.AlarmClockInfo(cal.timeInMillis, op), pi)
        else am.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
    }
}
