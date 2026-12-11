package com.casin75.beforebed.notificaciones

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class AvisoWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        NotificacionHelper.mostrarAviso(applicationContext)
        return Result.success()
    }
}
