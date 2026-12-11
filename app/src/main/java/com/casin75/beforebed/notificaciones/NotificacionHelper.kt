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

object NotificacionHelper {

    const val CANAL_ID = "aviso_nocturno"
    const val TRABAJO_AVISO = "aviso_diario"

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(
            CANAL_ID,
            context.getString(R.string.ajustes_avisos),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(canal)
    }

    fun tienePermiso(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }
        return ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    fun mostrarAviso(context: Context) {
        if (!tienePermiso(context)) {
            return
        }
        crearCanal(context)

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_ajustes_luna)
            .setContentTitle(context.getString(R.string.ajustes_notif_titulo))
            .setContentText(context.getString(R.string.ajustes_notif_texto))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1, notificacion)

        val prefs = (context.applicationContext as BeforeBedApp).prefs
        prefs.ultimoAvisoTimestamp = System.currentTimeMillis()
    }

    fun programar(context: Context) {
        val prefs = (context.applicationContext as BeforeBedApp).prefs
        val workManager = WorkManager.getInstance(context)

        if (!prefs.avisosActivados) {
            workManager.cancelUniqueWork(TRABAJO_AVISO)
            return
        }

        val ahora = Calendar.getInstance()
        val horaAviso = Calendar.getInstance()
        horaAviso.set(Calendar.HOUR_OF_DAY, prefs.horaAviso)
        horaAviso.set(Calendar.MINUTE, prefs.minutoAviso)
        horaAviso.set(Calendar.SECOND, 0)

        if (horaAviso.before(ahora)) {
            horaAviso.add(Calendar.DAY_OF_MONTH, 1)
        }

        val espera = horaAviso.timeInMillis - ahora.timeInMillis

        val trabajo = PeriodicWorkRequestBuilder<AvisoWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(espera, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            TRABAJO_AVISO,
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            trabajo
        )
    }
}