package com.example.data

import kotlinx.coroutines.flow.Flow

class CalmaSomRepository(
    private val presetDao: SoundPresetDao,
    private val diaryDao: DiaryEntryDao
) {
    val presets: Flow<List<SoundPresetEntity>> = presetDao.getAllPresets()
    val diaryEntries: Flow<List<DiaryEntryEntity>> = diaryDao.getAllEntries()

    suspend fun ensureDefaultPresets() {
        if (presetDao.count() == 0) {
            presetDao.insertDefaults(
                listOf(
                    SoundPresetEntity(
                        slotIndex = 0,
                        name = "Foco no Trabalho",
                        profileId = "PINK",
                        volume = 0.34f,
                        cutoffHz = 3600f,
                        gentleModulation = true,
                        sleepTimerMinutes = 0
                    ),
                    SoundPresetEntity(
                        slotIndex = 1,
                        name = "Dormir Suave",
                        profileId = "BROWN",
                        volume = 0.38f,
                        cutoffHz = 1600f,
                        gentleModulation = true,
                        sleepTimerMinutes = 30
                    ),
                    SoundPresetEntity(
                        slotIndex = 2,
                        name = "Alívio Rápido",
                        profileId = "WHITE",
                        volume = 0.42f,
                        cutoffHz = 4500f,
                        gentleModulation = true,
                        sleepTimerMinutes = 15
                    )
                )
            )
        }
    }

    suspend fun savePreset(preset: SoundPresetEntity) {
        presetDao.upsertPreset(preset)
    }

    suspend fun addDiaryEntry(
        annoyanceScore: Int,
        sleepQuality: Int,
        triggers: List<String>,
        note: String
    ) {
        diaryDao.insertEntry(
            DiaryEntryEntity(
                timestamp = System.currentTimeMillis(),
                annoyanceScore = annoyanceScore.coerceIn(0, 10),
                sleepQuality = sleepQuality.coerceIn(1, 5),
                triggersCsv = triggers.joinToString("|"),
                note = note.trim()
            )
        )
    }

    suspend fun deleteDiaryEntry(id: Int) {
        diaryDao.deleteById(id)
    }
}
