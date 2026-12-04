package xyz.pissang.hubagent.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/**
 * Satu agent di registry. Registry inilah yang bikin hub bisa dikembangin:
 * agent didaftar sebagai data, bukan di-hardcode di UI. Tambah, ubah, hapus
 * dari halaman Agent — termasuk ganti siapa yang jadi Kepala.
 */
@Entity(tableName = "agents")
data class Agent(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val provider: String,
    /** "Kepala" atau "Pekerja" */
    val role: String,
    /** Tag kemampuan dipisah koma, mis. "coding, debug, riset" */
    val capabilities: String,
    /** "API", "Relay", atau "Aplikasi" */
    val connectionType: String
) {
    fun capabilityTags(): List<String> =
        capabilities.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
