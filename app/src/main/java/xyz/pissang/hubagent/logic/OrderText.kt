package xyz.pissang.hubagent.logic

import xyz.pissang.hubagent.data.HubTask

/**
 * Perintah siap tempel / siap bagikan untuk agent eksternal (mochi, DeepSeek,
 * Gemini, Jojo, dan siapa pun yang koneksinya tempel hasil). Teks ini yang
 * dibagikan lewat ACTION_SEND atau disalin ke aplikasi agent-nya, lalu
 * hasilnya ditempel balik ke Hub Agent.
 */
object OrderText {
    fun build(task: HubTask, finishedContext: String = ""): String {
        val sb = StringBuilder()
        sb.append("Tugas dari Hub Agent untuk ${task.agentName}:\n")
        sb.append(task.title).append("\n")
        if (finishedContext.isNotBlank()) {
            sb.append("\nKonteks dari tugas lain yang sudah selesai:\n")
            sb.append(finishedContext).append("\n")
        }
        sb.append(
            "\nKerjakan dengan konkret dan ringkas dalam Bahasa Indonesia, " +
                "lalu tempel hasilnya kembali ke Hub Agent."
        )
        return sb.toString()
    }
}
