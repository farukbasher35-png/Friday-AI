package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MissionPriority(val label: String, val levelCode: String) {
    ROUTINE("Routine", "LVL-1"),
    TACTICAL("Tactical", "LVL-2"),
    CRITICAL("Critical", "LVL-3"),
    AVENGERS("Avengers Protocol", "OMEGA")
}

@Entity(tableName = "missions")
data class MissionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val scheduledTimeMillis: Long = System.currentTimeMillis(),
    val priority: MissionPriority = MissionPriority.ROUTINE,
    val category: String = "Tactical",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
