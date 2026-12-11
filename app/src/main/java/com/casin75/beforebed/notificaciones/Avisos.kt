package com.casin75.beforebed.notificaciones

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.MainActivity
import com.casin75.beforebed.R
import java.util.Calendar
import java.util.concurrent.TimeUnit

// Todo lo del aviso de cada noche
object Avisos {

    // Antes de Android 13 no hace falta pedir permiso para notificaciones
    fun tienePermiso(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 33) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }

    // Enseña la notificación "Es hora de escribir tu noche"
    @SuppressLint("MissingPermission")
    fun mostrar(context: Context) {
        if (!tienePermiso(context)) return

        val canal = NotificationChannel("aviso", context.getString(R.string.ajustes_avisos), NotificationManager.IMPORTANCE_DEFAULT)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)

        // Al tocar la notificación se abre la app
        val abrirApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)

        val notificacion = NotificationCompat.Builder(context, "aviso")
            .setSmallIcon(R.drawable.ic_ajustes_luna)
            .setContentTitle(context.getString(R.string.ajustes_notif_titulo))
            .setContentText(context.getString(R.string.ajustes_notif_texto))
            .setContentIntent(abrirApp)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(1, notificacion)

        // Guardamos cuándo saltó, para saber luego si responde tarde
        (context.applicationContext as BeforeBedApp).prefs.ultimoAviso = System.currentTimeMillis()
    }

    // Programa el aviso para que salte cada día a la hora de Ajustes
    fun programar(context: Context) {
        val prefs = (context.applicationContext as BeforeBedApp).prefs
        val workManager = WorkManager.getInstance(context)

        if (!prefs.avisosActivados) {
            workManager.cancelUniqueWork("aviso_diario")
            return
        }

        // ¿Cuánto falta hasta la hora del aviso?
        val ahora = Calendar.getInstance()
        val hora = Calendar.getInstance()
        hora.set(Calendar.HOUR_OF_DAY, prefs.horaAviso)
        hora.set(Calendar.MINUTE, prefs.minutoAviso)
        hora.set(Calendar.SECOND, 0)
        if (hora.before(ahora)) {
            hora.add(Calendar.DAY_OF_MONTH, 1)     // si ya ha pasado, mañana
        }
        val espera = hora.timeInMillis - ahora.timeInMillis

        val trabajo = PeriodicWorkRequestBuilder<AvisoWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(espera, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork("aviso_diario", ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE, trabajo)
    }
}
