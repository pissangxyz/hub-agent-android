package xyz.pissang.hubagent.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/** Satu tugas hasil pecahan perintah. Status: "Antre", "Jalan", "Selesai", "Gagal". */
@Entity(tableName = "tasks")
data class HubTask(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val commandId: String,
    val title: String,
    val agentId: String,
    val agentName: String,
    val status: String,
    val result: String = "",
    /** Provider API yang menghasilkan result ("Gemini", "Groq", ...). Kosong = tempel hasil. */
    val providerUsed: String = "",
    /** Pesan error terakhir kalau status "Gagal". */
    val error: String = ""
)
