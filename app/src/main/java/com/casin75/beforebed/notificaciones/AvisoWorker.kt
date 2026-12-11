package com.casin75.beforebed.notificaciones

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.casin75.beforebed.BeforeBedApp

class AvisoWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val prefs = (applicationContext as BeforeBedApp).prefs
        if (prefs.avisosActivados) {
            NotificacionHelper.mostrarAviso(applicationContext)
        }
        return Result.success()
    }
}