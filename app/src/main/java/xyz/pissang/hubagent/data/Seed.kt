package xyz.pissang.hubagent.data

/**
 * Roster awal — persis 4 agent yang user sebut. Ini data seed, bukan hardcode
 * di UI: setelah seed, semuanya bisa diubah/dihapus dari halaman Agent.
 */
object Seed {
    fun defaultAgents(): List<Agent> = listOf(
        Agent(
            name = "Agen Muse",
            provider = "Muse",
            role = "Kepala",
            capabilities = "umum, orkestrasi, multi-fungsi, perintah",
            connectionType = "Aplikasi"
        ),
        Agent(
            name = "DeepSeek",
            provider = "DeepSeek",
            role = "Pekerja",
            capabilities = "coding, kode, program, debug, fungsi",
            connectionType = "API"
        ),
        Agent(
            name = "Gemini",
            provider = "Google Gemini",
            role = "Pekerja",
            capabilities = "riset, cari, berita, analisis, rangkum, bandingkan",
            connectionType = "API"
        ),
        Agent(
            name = "Jojo",
            provider = "Muse",
            role = "Pekerja",
            capabilities = "bug bounty, audit, kerentanan, kontrak, make.fun, game",
            connectionType = "Aplikasi"
        )
    )
}
