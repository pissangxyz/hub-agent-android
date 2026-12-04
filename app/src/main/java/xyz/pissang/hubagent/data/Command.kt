package xyz.pissang.hubagent.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

/** Satu perintah yang diketik user ke Kepala. */
@Entity(tableName = "commands")
data class Command(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val text: String,
    val createdAt: Long = System.currentTimeMillis()
)
