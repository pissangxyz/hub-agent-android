package xyz.pissang.hubagent.api

/**
 * Rantai pekerja API: coba provider satu per satu sampai ada yang berhasil.
 * Urutan: Gemini (gratis, utama) → Groq (gratis) → OpenRouter (gratis) →
 * DeepSeek (opsional, berbayar). Provider tanpa key dilewati. Kalau semua
 * gagal, kembalikan Failure berisi ringkasan error tiap provider.
 *
 * Catatan model (dicek 4 Des 2026): free tier Gemini 2.5 Flash sudah ditutup
 * untuk user baru per 1 Des 2026 dan diganti Gemini 3.5 Flash-Lite — karena
 * nama model gratis bisa berubah, tiap provider dicoba dengan beberapa model
 * dan 404 lanjut ke model berikut.
 */
object ApiChain {

    sealed class Outcome {
        data class Success(val provider: String, val model: String, val text: String) : Outcome()
        data class Failure(val message: String) : Outcome()
    }

    private val GEMINI_MODELS = listOf(
        "gemini-3.5-flash-lite",
        "gemini-flash-latest",
        "gemini-2.5-flash",
        "gemini-2.0-flash"
    )
    private val GROQ_MODELS = listOf("llama-3.3-70b-versatile", "llama-3.1-8b-instant")
    private val OPENROUTER_MODELS = listOf(
        "meta-llama/llama-3.3-70b-instruct:free",
        "stepfun/step-3.5-flash:free"
    )

    fun run(apiKeys: ApiKeys, prompt: String): Outcome {
        val errors = mutableListOf<String>()

        apiKeys.get(ApiKeys.GEMINI)?.let { key ->
            for (model in GEMINI_MODELS) {
                try {
                    return Outcome.Success("Gemini", model, ApiClient.gemini(key, model, prompt))
                } catch (e: Exception) {
                    errors.add("Gemini/$model: ${short(e)}")
                    // 404 = model tidak ada, coba model berikut; error lain langsung ke provider berikut.
                    if (!isNotFound(e)) break
                }
            }
        }
        apiKeys.get(ApiKeys.GROQ)?.let { key ->
            for (model in GROQ_MODELS) {
                try {
                    return Outcome.Success(
                        "Groq", model,
                        ApiClient.openAiCompatible(
                            "https://api.groq.com/openai/v1", key, model, prompt
                        )
                    )
                } catch (e: Exception) {
                    errors.add("Groq/$model: ${short(e)}")
                    if (!isNotFound(e)) break
                }
            }
        }
        apiKeys.get(ApiKeys.OPENROUTER)?.let { key ->
            for (model in OPENROUTER_MODELS) {
                try {
                    return Outcome.Success(
                        "OpenRouter", model,
                        ApiClient.openAiCompatible(
                            "https://openrouter.ai/api/v1", key, model, prompt,
                            mapOf(
                                "HTTP-Referer" to "https://github.com/pissangxyz/hub-agent-android",
                                "X-Title" to "Hub Agent"
                            )
                        )
                    )
                } catch (e: Exception) {
                    errors.add("OpenRouter/$model: ${short(e)}")
                    if (!isNotFound(e)) break
                }
            }
        }
        apiKeys.get(ApiKeys.DEEPSEEK)?.let { key ->
            try {
                return Outcome.Success(
                    "DeepSeek", "deepseek-chat",
                    ApiClient.openAiCompatible(
                        "https://api.deepseek.com", key, "deepseek-chat", prompt
                    )
                )
            } catch (e: Exception) {
                errors.add("DeepSeek: ${short(e)}")
            }
        }

        if (errors.isEmpty()) {
            return Outcome.Failure(
                "Belum ada API key. Isi dulu di Pengaturan (Gemini gratis, tanpa kartu)."
            )
        }
        return Outcome.Failure("Semua provider gagal:\n" + errors.joinToString("\n"))
    }

    private fun isNotFound(e: Exception): Boolean =
        e is ApiException && e.message?.contains("404") == true

    private fun short(e: Exception): String =
        (e.message ?: e.javaClass.simpleName).replace("\n", " ").take(120)

    /** Prompt tugas + konteks hasil tugas lain yang sudah selesai (rantai antar pekerja). */
    fun buildPrompt(taskTitle: String, finishedContext: String): String {
        val sb = StringBuilder()
        sb.append(
            "Kamu adalah pekerja di Hub Agent. Kerjakan tugas ini dengan konkret " +
                "dan ringkas, dalam Bahasa Indonesia.\n\n"
        )
        sb.append("Tugas: ").append(taskTitle).append("\n")
        if (finishedContext.isNotBlank()) {
            sb.append(
                "\nKonteks — hasil tugas lain yang sudah selesai untuk perintah yang sama " +
                    "(pakai sebagai bahan, jangan ulangi dari nol):\n"
            )
            sb.append(finishedContext).append("\n")
        }
        sb.append("\nJawab langsung hasil kerjanya, bukan rencana atau penjelasan panjang.")
        return sb.toString()
    }
}
