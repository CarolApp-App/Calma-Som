package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sound_presets")
data class SoundPresetEntity(
    @PrimaryKey val slotIndex: Int, // 0, 1, 2
    val name: String,
    val profileId: String,
    val volume: Float,
    val cutoffHz: Float,
    val gentleModulation: Boolean,
    val sleepTimerMinutes: Int
)

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val annoyanceScore: Int, // 0..10
    val sleepQuality: Int, // 1..5
    val triggersCsv: String, // comma-separated trigger labels
    val note: String = ""
) {
    val triggersList: List<String>
        get() = if (triggersCsv.isBlank()) emptyList()
        else triggersCsv.split("|").filter { it.isNotBlank() }
}
