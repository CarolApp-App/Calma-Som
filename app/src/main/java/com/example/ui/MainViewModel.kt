package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngineState
import com.example.audio.TinnitusSoundEngine
import com.example.data.CalmaSomDatabase
import com.example.data.CalmaSomRepository
import com.example.data.DiaryEntryEntity
import com.example.data.SoundPresetEntity
import com.example.model.NoiseProfile
import com.example.model.SleepTimerOption
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    SOUND("sound"),
    CBT("cbt"),
    DIARY("diary"),
    GUIDE("guide")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = CalmaSomDatabase.getInstance(application)
    private val repository = CalmaSomRepository(
        presetDao = database.soundPresetDao(),
        diaryDao = database.diaryEntryDao()
    )

    val soundEngine = TinnitusSoundEngine()
    val audioState: StateFlow<AudioEngineState> = soundEngine.state

    val presets: StateFlow<List<SoundPresetEntity>> = repository.presets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val diaryEntries: StateFlow<List<DiaryEntryEntity>> = repository.diaryEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _activeTab = MutableStateFlow(AppTab.SOUND)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _showRedFlagsSheet = MutableStateFlow(false)
    val showRedFlagsSheet: StateFlow<Boolean> = _showRedFlagsSheet.asStateFlow()

    private val _checkedRedFlags = MutableStateFlow<Set<Int>>(emptySet())
    val checkedRedFlags: StateFlow<Set<Int>> = _checkedRedFlags.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultPresets()
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun openRedFlagsSheet() {
        _showRedFlagsSheet.value = true
    }

    fun closeRedFlagsSheet() {
        _showRedFlagsSheet.value = false
    }

    fun toggleRedFlagCheck(id: Int) {
        val current = _checkedRedFlags.value
        _checkedRedFlags.value = if (id in current) current - id else current + id
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    // Sound Controls
    fun togglePlayback() = soundEngine.togglePlayback()
    fun setProfile(profile: NoiseProfile) = soundEngine.setProfile(profile)
    fun setVolume(volume: Float) = soundEngine.setVolume(volume)
    fun setCutoffHz(cutoff: Float) = soundEngine.setCutoffHz(cutoff)
    fun setGentleModulation(enabled: Boolean) = soundEngine.setGentleModulation(enabled)
    fun setSleepTimer(option: SleepTimerOption) = soundEngine.setSleepTimer(option)

    fun loadPreset(preset: SoundPresetEntity) {
        soundEngine.applyPreset(
            profile = NoiseProfile.fromId(preset.profileId),
            volume = preset.volume,
            cutoffHz = preset.cutoffHz,
            modulation = preset.gentleModulation,
            sleepTimer = SleepTimerOption.fromMinutes(preset.sleepTimerMinutes)
        )
        emitMessage("Preset \"${preset.name}\" aplicado")
    }

    fun saveCurrentToPreset(slotIndex: Int, name: String) {
        val current = soundEngine.state.value
        val trimmed = name.trim().ifEmpty { "Favorito ${slotIndex + 1}" }
        viewModelScope.launch {
            repository.savePreset(
                SoundPresetEntity(
                    slotIndex = slotIndex,
                    name = trimmed,
                    profileId = current.profile.id,
                    volume = current.userVolume,
                    cutoffHz = current.cutoffHz,
                    gentleModulation = current.gentleModulation,
                    sleepTimerMinutes = current.sleepTimer.minutes
                )
            )
            emitMessage("Salvo em \"$trimmed\"")
        }
    }

    // Diary Operations
    fun addDiaryEntry(
        annoyanceScore: Int,
        sleepQuality: Int,
        triggers: List<String>,
        note: String
    ) {
        viewModelScope.launch {
            repository.addDiaryEntry(annoyanceScore, sleepQuality, triggers, note)
            emitMessage("Registro salvo neste aparelho")
        }
    }

    fun deleteDiaryEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteDiaryEntry(id)
            emitMessage("Registro removido")
        }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
