package xyz.pissang.hubagent.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import xyz.pissang.hubagent.api.ApiChain
import xyz.pissang.hubagent.api.ApiKeys
import xyz.pissang.hubagent.data.HubDatabase

/**
 * Menjalankan satu tugas lewat rantai pekerja API, di latar (WorkManager).
 * Hasil ditulis ke Room; UI mengamati Room jadi papan tugas ter-update sendiri.
 * Sengaja selalu mengembalikan Result.success() setelah status ditulis ke DB —
 * kegagalan API dicatat sebagai status "Gagal" di tugasnya, bukan sebagai
 * retry WorkManager (supaya rantai "Jalankan Semua" tidak berhenti di tengah).
 * Catatan Doze: kerja latar bisa tertunda kalau HP sedang hemat baterai.
 */
class ApiTaskWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return Result.success()
        val db = HubDatabase.get(applicationContext)
        val taskDao = db.taskDao()
        val task = taskDao.getById(taskId) ?: return Result.success()
        // "Jalan" ikut diterima: ViewModel menandai Jalan dulu supaya UI langsung merespons.
        if (task.status != "Antre" && task.status != "Gagal" && task.status != "Jalan") {
            return Result.success()
        }

        taskDao.update(task.copy(status = "Jalan", error = ""))

        // Rantai: hasil tugas lain (perintah yang sama) yang sudah selesai jadi konteks.
        val siblings = taskDao.getByCommand(task.commandId)
        val context = siblings
            .filter { it.id != task.id && it.status == "Selesai" && it.result.isNotBlank() }
            .joinToString("\n") { "- ${it.agentName}: ${it.result}" }

        val prompt = ApiChain.buildPrompt(task.title, context)
        val outcome = try {
            ApiChain.run(ApiKeys(applicationContext), prompt)
        } catch (e: Exception) {
            ApiChain.Outcome.Failure(
                "Error tak terduga: ${(e.message ?: e.javaClass.simpleName).take(200)}"
            )
        }

        when (outcome) {
            is ApiChain.Outcome.Success -> taskDao.update(
                task.copy(
                    status = "Selesai",
                    result = outcome.text,
                    providerUsed = outcome.provider
                )
            )
            is ApiChain.Outcome.Failure -> taskDao.update(
                task.copy(status = "Gagal", error = outcome.message)
            )
        }
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "taskId"
    }
}
