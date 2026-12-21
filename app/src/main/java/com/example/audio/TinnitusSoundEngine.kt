package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.NoiseProfile
import com.example.model.SleepTimerOption
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Random
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

data class AudioEngineState(
    val isPlaying: Boolean = false,
    val profile: NoiseProfile = NoiseProfile.PINK,
    val userVolume: Float = 0.40f, // 0..1 slider (recommended Mixing Point: 0.25..0.55)
    val cutoffHz: Float = 3200f, // 500..8000 Hz low-pass filter
    val gentleModulation: Boolean = true,
    val sleepTimer: SleepTimerOption = SleepTimerOption.MIN_30,
    val remainingSeconds: Int = 0,
    val isFadingOut: Boolean = false,
    val liveLevel: Float = 0f // Normalized 0..1 meter for calm wave visualizer
)

/**
 * Native real-time PCM synthesizer using Android AudioTrack.
 * Implements:
 * - White (0 dB/oct), Pink (-3 dB/oct Paul Kellet), and Brown (-6 dB/oct leaky integrator) noise
 * - Smooth 2-pole cascaded Low-Pass Filter (500 Hz - 8000 Hz)
 * - Optional organic gentle modulation / subtle notch damping to avoid auditory fatigue
 * - Soft-ceiling Acoustic Safety Limiter (caps maximum output + soft tanh saturation)
 * - Click-free per-sample gain ramping and 30-second gradual sleep fade-out
 */
class TinnitusSoundEngine {
    companion object {
        private const val SAMPLE_RATE = 44100
        private const val BUFFER_SAMPLES = 2048
        private const val MAX_SAFE_LINEAR_GAIN = 0.62f // Acoustic Safety Limiter ceiling
        private const val FADE_OUT_DURATION_SEC = 30
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(AudioEngineState())
    val state: StateFlow<AudioEngineState> = _state.asStateFlow()

    @Volatile private var targetPlaying = false
    @Volatile private var targetProfile = NoiseProfile.PINK
    @Volatile private var targetUserVolume = 0.40f
    @Volatile private var targetCutoffHz = 3200f
    @Volatile private var targetModulation = true
    @Volatile private var timerFadeGain = 1.0f

    private var audioJob: Job? = null
    private var timerJob: Job? = null

    fun setProfile(profile: NoiseProfile) {
        targetProfile = profile
        _state.update { it.copy(profile = profile) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        targetUserVolume = clamped
        _state.update { it.copy(userVolume = clamped) }
    }

    fun setCutoffHz(cutoff: Float) {
        val clamped = cutoff.coerceIn(500f, 8000f)
        targetCutoffHz = clamped
        _state.update { it.copy(cutoffHz = clamped) }
    }

    fun setGentleModulation(enabled: Boolean) {
        targetModulation = enabled
        _state.update { it.copy(gentleModulation = enabled) }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        _state.update { it.copy(sleepTimer = option) }
        if (_state.value.isPlaying) {
            restartSleepTimer(option)
        } else {
            timerFadeGain = 1.0f
            _state.update {
                it.copy(
                    remainingSeconds = option.minutes * 60,
                    isFadingOut = false
                )
            }
        }
    }

    fun applyPreset(
        profile: NoiseProfile,
        volume: Float,
        cutoffHz: Float,
        modulation: Boolean,
        sleepTimer: SleepTimerOption
    ) {
        setProfile(profile)
        setVolume(volume)
        setCutoffHz(cutoffHz)
        setGentleModulation(modulation)
        setSleepTimer(sleepTimer)
    }

    fun togglePlayback() {
        if (_state.value.isPlaying) pause() else play()
    }

    fun play() {
        if (_state.value.isPlaying) return
        targetPlaying = true
        timerFadeGain = 1.0f
        _state.update { it.copy(isPlaying = true, isFadingOut = false) }
        restartSleepTimer(_state.value.sleepTimer)
        startAudioLoopIfNeeded()
    }

    fun pause() {
        targetPlaying = false
        timerJob?.cancel()
        timerJob = null
        _state.update { it.copy(isPlaying = false, isFadingOut = false, liveLevel = 0f) }
    }

    private fun restartSleepTimer(option: SleepTimerOption) {
        timerJob?.cancel()
        timerFadeGain = 1.0f
        if (option == SleepTimerOption.CONTINUOUS) {
            _state.update { it.copy(remainingSeconds = 0, isFadingOut = false) }
            return
        }
        val totalSeconds = option.minutes * 60
        _state.update { it.copy(remainingSeconds = totalSeconds, isFadingOut = false) }
        timerJob = scope.launch {
            var remaining = totalSeconds
            while (isActive && remaining > 0 && targetPlaying) {
                delay(1000L)
                remaining--
                val fading = remaining in 1..FADE_OUT_DURATION_SEC
                timerFadeGain = if (remaining <= FADE_OUT_DURATION_SEC) {
                    (remaining.toFloat() / FADE_OUT_DURATION_SEC.toFloat()).coerceIn(0f, 1f)
                } else {
                    1.0f
                }
                _state.update {
                    it.copy(remainingSeconds = remaining, isFadingOut = fading)
                }
            }
            if (isActive && remaining <= 0 && targetPlaying) {
                pause()
            }
        }
    }

    private fun startAudioLoopIfNeeded() {
        if (audioJob?.isActive == true) return
        audioJob = scope.launch(Dispatchers.Default) {
            val minBufBytes = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(BUFFER_SAMPLES * 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull()

            if (track == null) {
                // Gracefully keep UI state usable if environment lacks audio sink
                while (isActive && targetPlaying) {
                    _state.update {
                        it.copy(liveLevel = (targetUserVolume * timerFadeGain).coerceIn(0f, 1f))
                    }
                    delay(80L)
                }
                return@launch
            }

            try {
                track.play()
                val random = Random()
                val pcmBuffer = ShortArray(BUFFER_SAMPLES)

                // Pink noise filter state (Paul Kellet refined)
                var b0 = 0.0
                var b1 = 0.0
                var b2 = 0.0
                var b3 = 0.0
                var b4 = 0.0
                var b5 = 0.0
                var b6 = 0.0

                // Brown noise leaky integrator state
                var brownLast = 0.0

                // Smooth crossfade weights between spectral profiles
                var wWhite = if (targetProfile == NoiseProfile.WHITE) 1.0 else 0.0
                var wPink = if (targetProfile == NoiseProfile.PINK) 1.0 else 0.0
                var wBrown = if (targetProfile == NoiseProfile.BROWN) 1.0 else 0.0

                // Cascaded 2-pole low-pass filter state
                var lp1 = 0.0
                var lp2 = 0.0
                var smoothedCutoff = targetCutoffHz.toDouble()

                // Simple subtle notch state (~3.8 kHz gentle dip when modulation enabled)
                var notchPrevIn = 0.0
                var notchPrevOut = 0.0

                // Smooth amplitude envelope (zero-click start/stop/volume change)
                var envelope = 0.0
                var smoothedUserVol = targetUserVolume.toDouble()
                var lfoPhase = 0.0
                var framesSinceMeter = 0

                val envAttackCoeff = 1.0 / (SAMPLE_RATE * 0.30) // ~300 ms smooth fade
                val volCoeff = 1.0 / (SAMPLE_RATE * 0.06)
                val profileCoeff = 1.0 / (SAMPLE_RATE * 0.25)
                val cutoffCoeff = 1.0 / (SAMPLE_RATE * 0.08)
                val lfoInc = (2.0 * PI * 0.13) / SAMPLE_RATE

                while (isActive) {
                    val goalEnv = if (targetPlaying) timerFadeGain.toDouble() else 0.0
                    val goalVol = targetUserVolume.toDouble()
                    val goalCutoff = targetCutoffHz.toDouble()
                    val goalProfile = targetProfile
                    val useMod = targetModulation

                    // Exit cleanly once fade-out completes while paused
                    if (!targetPlaying && envelope < 0.0005) {
                        break
                    }

                    var rmsAcc = 0.0
                    for (i in 0 until BUFFER_SAMPLES) {
                        // Smooth ramps
                        envelope += (goalEnv - envelope) * envAttackCoeff
                        smoothedUserVol += (goalVol - smoothedUserVol) * volCoeff
                        smoothedCutoff += (goalCutoff - smoothedCutoff) * cutoffCoeff

                        wWhite += ((if (goalProfile == NoiseProfile.WHITE) 1.0 else 0.0) - wWhite) * profileCoeff
                        wPink += ((if (goalProfile == NoiseProfile.PINK) 1.0 else 0.0) - wPink) * profileCoeff
                        wBrown += ((if (goalProfile == NoiseProfile.BROWN) 1.0 else 0.0) - wBrown) * profileCoeff

                        // Uniform white noise [-1, 1]
                        val white = random.nextDouble() * 2.0 - 1.0

                        // Paul Kellet Pink Noise (-3 dB/octave)
                        b0 = 0.99886 * b0 + white * 0.0555179
                        b1 = 0.99332 * b1 + white * 0.0750759
                        b2 = 0.96900 * b2 + white * 0.1538520
                        b3 = 0.86650 * b3 + white * 0.3104856
                        b4 = 0.55000 * b4 + white * 0.5329522
                        b5 = -0.7616 * b5 - white * 0.0168980
                        val pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
                        b6 = white * 0.115926

                        // Leaky Integrator Brown Noise (-6 dB/octave)
                        brownLast = (brownLast + (0.02 * white)) / 1.02
                        val brown = (brownLast * 3.4).coerceIn(-1.0, 1.0)

                        val mixed = (white * 0.42 * wWhite) + (pink * 0.85 * wPink) + (brown * 1.05 * wBrown)

                        // Optional organic modulation (softens static fatigue)
                        lfoPhase += lfoInc
                        if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI
                        val lfo = sin(lfoPhase)
                        val modCutoff = if (useMod) {
                            (smoothedCutoff * (1.0 + 0.12 * lfo)).coerceIn(450.0, 8200.0)
                        } else {
                            smoothedCutoff
                        }
                        val modAmp = if (useMod) 0.92 + 0.08 * lfo else 1.0

                        // 2-pole cascaded RC low-pass filter
                        val alpha = 1.0 - exp(-2.0 * PI * modCutoff / SAMPLE_RATE)
                        lp1 += alpha * (mixed - lp1)
                        lp2 += alpha * (lp1 - lp2)

                        // Subtle high-mid softening when modulation active (gentle anti-fatigue tilt)
                        val filtered = if (useMod) {
                            val hp = lp2 - notchPrevIn + 0.86 * notchPrevOut
                            notchPrevIn = lp2
                            notchPrevOut = hp
                            lp2 - hp * 0.12
                        } else {
                            lp2
                        }

                        // Acoustic perceptual taper + safety limiter (soft tanh ceiling)
                        val perceptualGain = smoothedUserVol * smoothedUserVol * 0.85 + smoothedUserVol * 0.15
                        val rawSample = filtered * perceptualGain * MAX_SAFE_LINEAR_GAIN * envelope * modAmp
                        val limited = tanh(rawSample * 1.15) * 0.88

                        rmsAcc += limited * limited
                        pcmBuffer[i] = (limited * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }

                    track.write(pcmBuffer, 0, BUFFER_SAMPLES)

                    framesSinceMeter += BUFFER_SAMPLES
                    if (framesSinceMeter >= SAMPLE_RATE / 15) {
                        framesSinceMeter = 0
                        val rms = kotlin.math.sqrt(rmsAcc / BUFFER_SAMPLES).toFloat()
                        val normalized = (rms * 3.8f).coerceIn(0f, 1f)
                        _state.update { it.copy(liveLevel = if (targetPlaying) normalized else 0f) }
                    }
                }
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.release()
                }
                _state.update { it.copy(liveLevel = 0f) }
            }
        }
    }

    fun release() {
        targetPlaying = false
        timerJob?.cancel()
        audioJob?.cancel()
        scope.cancel()
    }
}
