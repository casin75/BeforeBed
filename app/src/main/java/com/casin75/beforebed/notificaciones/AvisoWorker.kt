package com.casin75.beforebed.notificaciones

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

// WorkManager ejecuta esto cada día a la hora elegida: enseña el aviso
class AvisoWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        Avisos.mostrar(applicationContext)
        return Result.success()
    }
}
