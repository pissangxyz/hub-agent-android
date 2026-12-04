package xyz.pissang.hubagent.api

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

/**
 * Penyimpanan API key terenkripsi di HP (EncryptedSharedPreferences +
 * Android Keystore). Key TIDAK PERNAH ditulis ke repo, chat, atau file lain.
 * Tanpa key pun aplikasi tetap jalan penuh dalam mode tempel hasil (v1) —
 * key dimasukkan user nanti lewat layar Pengaturan.
 */
class ApiKeys(context: Context) {
    companion object {
        const val GEMINI = "gemini"
        const val GROQ = "groq"
        const val OPENROUTER = "openrouter"
        const val DEEPSEEK = "deepseek"

        /** Urutan rantai fallback: Gemini → Groq → OpenRouter → DeepSeek. */
        val PROVIDERS = listOf(GEMINI, GROQ, OPENROUTER, DEEPSEEK)

        fun displayName(provider: String): String = when (provider) {
            GEMINI -> "Gemini (Google AI Studio)"
            GROQ -> "Groq"
            OPENROUTER -> "OpenRouter"
            DEEPSEEK -> "DeepSeek"
            else -> provider
        }

        /** Label jujur soal biaya — DeepSeek dicatat berbayar, bukan andalan gratis. */
        fun costNote(provider: String): String = when (provider) {
            GEMINI -> "Gratis (free tier, tanpa kartu)"
            GROQ -> "Gratis (free tier, tanpa kartu)"
            OPENROUTER -> "Gratis (model :free, tanpa kartu)"
            DEEPSEEK -> "Opsional — BERBAYAR (pay-per-use)"
            else -> ""
        }

        fun keyHint(provider: String): String = when (provider) {
            GEMINI -> "Dapat di aistudio.google.com → Get API key"
            GROQ -> "Dapat di console.groq.com → API Keys"
            OPENROUTER -> "Dapat di openrouter.ai → Keys"
            DEEPSEEK -> "Dapat di platform.deepseek.com → API keys"
            else -> ""
        }
    }

    // security-crypto 1.0.0: MasterKey (singular) baru ada di 1.1.0-alpha; di 1.0.0
    // pakai MasterKeys.getOrCreate — ini API kanonik versi stabil ini.
    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        "hub_api_keys_v2",
        MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC),
        context.applicationContext,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun get(provider: String): String? =
        prefs.getString(provider, null)?.trim()?.takeIf { it.isNotEmpty() }

    fun set(provider: String, key: String) {
        prefs.edit().putString(provider, key.trim()).apply()
    }

    fun clear(provider: String) {
        prefs.edit().remove(provider).apply()
    }

    fun has(provider: String): Boolean = get(provider) != null

    /** Status key untuk UI — hanya 4 karakter terakhir yang kelihatan. */
    fun masked(provider: String): String? {
        val key = get(provider) ?: return null
        return if (key.length <= 4) "••••" else "••••" + key.takeLast(4)
    }
}
