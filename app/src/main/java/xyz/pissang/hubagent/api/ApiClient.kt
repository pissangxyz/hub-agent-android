package xyz.pissang.hubagent.api

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * Panggilan HTTPS langsung ke provider AI — tanpa library tambahan, pakai
 * HttpURLConnection + org.json bawaan Android. Semua kegagalan dilempar
 * sebagai ApiException supaya rantai fallback bisa lanjut ke provider berikut.
 */
class ApiException(message: String) : Exception(message)

object ApiClient {
    private const val CONNECT_TIMEOUT = 15_000
    private const val READ_TIMEOUT = 90_000

    private fun postJson(url: String, body: JSONObject, headers: Map<String, String>): JSONObject {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT
            readTimeout = READ_TIMEOUT
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            headers.forEach { (k, v) -> setRequestProperty(k, v) }
        }
        try {
            conn.outputStream.use { it.write(body.toString().toByteArray(StandardCharsets.UTF_8)) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let {
                BufferedReader(InputStreamReader(it, StandardCharsets.UTF_8)).use { r -> r.readText() }
            } ?: ""
            if (code !in 200..299) {
                throw ApiException("HTTP $code: ${text.take(200)}")
            }
            return JSONObject(text)
        } finally {
            conn.disconnect()
        }
    }

    /** Gemini: POST /v1beta/models/{model}:generateContent?key=... */
    fun gemini(key: String, model: String, prompt: String): String {
        val url =
            "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"
        val body = JSONObject().put(
            "contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )
        )
        val json = postJson(url, body, emptyMap())
        val candidates = json.optJSONArray("candidates")
            ?: throw ApiException("Gemini: respons tanpa candidates")
        if (candidates.length() == 0) throw ApiException("Gemini: candidates kosong")
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")?.optJSONArray("parts")
            ?: throw ApiException("Gemini: respons tanpa parts")
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            sb.append(parts.getJSONObject(i).optString("text"))
        }
        val text = sb.toString().trim()
        if (text.isEmpty()) throw ApiException("Gemini: jawaban kosong")
        return text
    }

    /** Format OpenAI chat/completions — dipakai Groq, OpenRouter, DeepSeek. */
    fun openAiCompatible(
        baseUrl: String,
        key: String,
        model: String,
        prompt: String,
        extraHeaders: Map<String, String> = emptyMap()
    ): String {
        val body = JSONObject()
            .put("model", model)
            .put(
                "messages",
                JSONArray().put(JSONObject().put("role", "user").put("content", prompt))
            )
            .put("temperature", 0.7)
        val headers = mutableMapOf("Authorization" to "Bearer $key")
        headers.putAll(extraHeaders)
        val json = postJson("$baseUrl/chat/completions", body, headers)
        val choices = json.optJSONArray("choices")
            ?: throw ApiException("Respons tanpa choices")
        if (choices.length() == 0) throw ApiException("Choices kosong")
        val text = choices.getJSONObject(0)
            .optJSONObject("message")?.optString("content").orEmpty().trim()
        if (text.isEmpty()) throw ApiException("Jawaban kosong")
        return text
    }
}
