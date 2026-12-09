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
import com.casin75.beforebed.BeforeBedApp
import com.casin75.beforebed.MainActivity
import com.casin75.beforebed.R

object NotificacionHelper {

    const val CANAL_ID = "aviso_nocturno"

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
}