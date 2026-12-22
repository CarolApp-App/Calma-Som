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
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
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
 * Clinical Noises:
 * - White (0 dB/oct), Pink (-3 dB/oct Paul Kellet), Brown (-6 dB/oct leaky integrator)
 * Procedural Nature Soundscapes (100% offline, click-free, safety-limited):
 * - Rain, Waterfall, Wind, Jungle (canopy + crickets + distant frog), Mountain (alpine air),
 *   Animals (breeze + gentle FM birdsong + soft nature), Ocean (slow wave swells),
 *   Stream (bubbling brook), Fireplace (warm rumble + soft gentle crackles).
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
                val synth = ProceduralSoundSynthesizer(SAMPLE_RATE, random)

                // Smooth crossfade between previous & active profile
                var currentProfile = targetProfile
                var pendingProfile = targetProfile
                var profileSwitchGain = 1.0

                // Cascaded 2-pole low-pass filter state
                var lp1 = 0.0
                var lp2 = 0.0
                var smoothedCutoff = targetCutoffHz.toDouble()

                // Subtle high-mid softening state
                var notchPrevIn = 0.0
                var notchPrevOut = 0.0

                var envelope = 0.0
                var smoothedUserVol = targetUserVolume.toDouble()
                var lfoPhase = 0.0
                var framesSinceMeter = 0

                val envAttackCoeff = 1.0 / (SAMPLE_RATE * 0.30)
                val volCoeff = 1.0 / (SAMPLE_RATE * 0.06)
                val cutoffCoeff = 1.0 / (SAMPLE_RATE * 0.08)
                val switchStep = 1.0 / (SAMPLE_RATE * 0.14) // ~140 ms soft dip crossfade
                val lfoInc = (2.0 * PI * 0.13) / SAMPLE_RATE

                while (isActive) {
                    val goalEnv = if (targetPlaying) timerFadeGain.toDouble() else 0.0
                    val goalVol = targetUserVolume.toDouble()
                    val goalCutoff = targetCutoffHz.toDouble()
                    val desiredProfile = targetProfile
                    val useMod = targetModulation

                    if (desiredProfile != pendingProfile) {
                        pendingProfile = desiredProfile
                    }

                    if (!targetPlaying && envelope < 0.0005) {
                        break
                    }

                    var rmsAcc = 0.0
                    for (i in 0 until BUFFER_SAMPLES) {
                        envelope += (goalEnv - envelope) * envAttackCoeff
                        smoothedUserVol += (goalVol - smoothedUserVol) * volCoeff
                        smoothedCutoff += (goalCutoff - smoothedCutoff) * cutoffCoeff

                        // Gentle dip-and-swell when switching profiles to avoid any transient click
                        if (currentProfile != pendingProfile) {
                            profileSwitchGain -= switchStep
                            if (profileSwitchGain <= 0.0) {
                                profileSwitchGain = 0.0
                                currentProfile = pendingProfile
                            }
                        } else if (profileSwitchGain < 1.0) {
                            profileSwitchGain = (profileSwitchGain + switchStep).coerceAtMost(1.0)
                        }

                        val raw = synth.nextSample(currentProfile) * profileSwitchGain

                        // Optional organic modulation (softens static fatigue)
                        lfoPhase += lfoInc
                        if (lfoPhase > 2.0 * PI) lfoPhase -= 2.0 * PI
                        val lfo = sin(lfoPhase)
                        val modCutoff = if (useMod) {
                            (smoothedCutoff * (1.0 + 0.10 * lfo)).coerceIn(450.0, 8200.0)
                        } else {
                            smoothedCutoff
                        }
                        val modAmp = if (useMod) 0.94 + 0.06 * lfo else 1.0

                        // 2-pole cascaded RC low-pass filter
                        val alpha = 1.0 - exp(-2.0 * PI * modCutoff / SAMPLE_RATE)
                        lp1 += alpha * (raw - lp1)
                        lp2 += alpha * (lp1 - lp2)

                        val filtered = if (useMod) {
                            val hp = lp2 - notchPrevIn + 0.86 * notchPrevOut
                            notchPrevIn = lp2
                            notchPrevOut = hp
                            lp2 - hp * 0.10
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
                        val rms = sqrt(rmsAcc / BUFFER_SAMPLES).toFloat()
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

/**
 * Self-contained real-time procedural synthesizer generating 3 clinical noises and
 * 9 pleasant, non-startling nature soundscapes with zero external audio assets.
 */
private class ProceduralSoundSynthesizer(
    private val sampleRate: Int,
    private val random: Random
) {
    // Pink noise (Paul Kellet refined)
    private var b0 = 0.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var b3 = 0.0
    private var b4 = 0.0
    private var b5 = 0.0
    private var b6 = 0.0

    // Brown noise
    private var brownLast = 0.0

    // Slow modulation phases
    private var phaseSlow = 0.0
    private var phaseMid = 0.0
    private var phaseRipple = 0.0
    private var phaseWaterfall = 0.0

    // Simple band-pass resonators (for wind, stream, mountain air)
    private var windLp = 0.0
    private var windHp = 0.0
    private var windLp2 = 0.0
    private var windHp2 = 0.0
    private var streamLp = 0.0
    private var streamHp = 0.0
    private var rainLp = 0.0

    // Rain droplet micro-plucks
    private var dropEnv = 0.0
    private var dropFreq = 1200.0
    private var dropPhase = 0.0

    // Fireplace gentle crackles
    private var crackleEnv = 0.0
    private var crackleBody = 0.0

    // Jungle crickets & distant frog
    private var cricketPhase = 0.0
    private var cricketChirpCounter = 0
    private var frogSamplesLeft = 0
    private var frogTotalSamples = 1
    private var frogPhase = 0.0
    private var frogCooldown = sampleRate * 4

    // Birds (Animals soundscape) — soft melodic FM chirps
    private var birdSamplesLeft = 0
    private var birdTotalSamples = 1
    private var birdBaseFreq = 1800.0
    private var birdEndFreq = 2500.0
    private var birdPhase = 0.0
    private var birdCooldown = sampleRate * 2
    private var birdNotesInPhrase = 0

    // Secondary soft bird call
    private var owlSamplesLeft = 0
    private var owlTotalSamples = 1
    private var owlPhase = 0.0
    private var owlCooldown = sampleRate * 7

    fun nextSample(profile: NoiseProfile): Double {
        val white = random.nextDouble() * 2.0 - 1.0

        // Update pink
        b0 = 0.99886 * b0 + white * 0.0555179
        b1 = 0.99332 * b1 + white * 0.0750759
        b2 = 0.96900 * b2 + white * 0.1538520
        b3 = 0.86650 * b3 + white * 0.3104856
        b4 = 0.55000 * b4 + white * 0.5329522
        b5 = -0.7616 * b5 - white * 0.0168980
        val pink = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
        b6 = white * 0.115926

        // Update brown
        brownLast = (brownLast + (0.02 * white)) / 1.02
        val brown = (brownLast * 3.4).coerceIn(-1.0, 1.0)

        // Advance slow LFOs
        phaseSlow = wrapPhase(phaseSlow + (2.0 * PI * 0.09) / sampleRate) // ~11s ocean wave cycle
        phaseMid = wrapPhase(phaseMid + (2.0 * PI * 0.17) / sampleRate) // ~6s wind gust cycle
        phaseRipple = wrapPhase(phaseRipple + (2.0 * PI * 2.4) / sampleRate) // brook ripple
        phaseWaterfall = wrapPhase(phaseWaterfall + (2.0 * PI * 0.21) / sampleRate)

        return when (profile) {
            NoiseProfile.WHITE -> white * 0.42
            NoiseProfile.PINK -> pink * 0.85
            NoiseProfile.BROWN -> brown * 1.05
            NoiseProfile.RAIN -> nextRain(white, pink, brown)
            NoiseProfile.WATERFALL -> nextWaterfall(pink, brown)
            NoiseProfile.WIND -> nextWind(pink, brown)
            NoiseProfile.JUNGLE -> nextJungle(pink, brown)
            NoiseProfile.MOUNTAIN -> nextMountain(pink, brown)
            NoiseProfile.ANIMALS -> nextAnimals(pink, brown)
            NoiseProfile.OCEAN -> nextOcean(pink, brown)
            NoiseProfile.STREAM -> nextStream(white, pink, brown)
            NoiseProfile.FIREPLACE -> nextFireplace(white, brown)
        }
    }

    private fun nextRain(white: Double, pink: Double, brown: Double): Double {
        // Warm soft steady rain sheet + gentle subtle droplet plucks
        rainLp += 0.18 * (pink - rainLp)
        if (dropEnv < 0.002 && random.nextDouble() < 0.00042) {
            dropEnv = 0.08 + random.nextDouble() * 0.10
            dropFreq = 900.0 + random.nextDouble() * 1400.0
        }
        dropEnv *= 0.9965
        dropPhase = wrapPhase(dropPhase + (2.0 * PI * dropFreq) / sampleRate)
        val droplet = sin(dropPhase) * dropEnv * 0.42
        val pattering = white * 0.06
        return (rainLp * 0.72 + brown * 0.24 + pattering + droplet) * 1.05
    }

    private fun nextWaterfall(pink: Double, brown: Double): Double {
        // Dense roaring cascade with slow subtle weight surge
        val surge = 0.88 + 0.12 * sin(phaseWaterfall) + 0.06 * sin(phaseSlow * 1.3)
        return (brown * 0.78 + pink * 0.56) * surge * 1.12
    }

    private fun nextWind(pink: Double, brown: Double): Double {
        // Dual slowly sweeping resonant wind gusts
        val gust1 = 0.5 + 0.5 * sin(phaseMid)
        val gust2 = 0.5 + 0.5 * sin(phaseSlow * 1.6 + 1.4)
        val cutoff1 = 190.0 + gust1 * 480.0
        val alpha1 = 1.0 - exp(-2.0 * PI * cutoff1 / sampleRate)
        windLp += alpha1 * (pink - windLp)
        windHp += 0.015 * (windLp - windHp)
        val band1 = (windLp - windHp) * (0.45 + 0.85 * gust1)

        val cutoff2 = 420.0 + gust2 * 560.0
        val alpha2 = 1.0 - exp(-2.0 * PI * cutoff2 / sampleRate)
        windLp2 += alpha2 * (brown - windLp2)
        windHp2 += 0.02 * (windLp2 - windHp2)
        val band2 = (windLp2 - windHp2) * (0.35 + 0.55 * gust2)

        return (band1 * 1.45 + band2 * 0.95 + brown * 0.14)
    }

    private fun nextJungle(pink: Double, brown: Double): Double {
        // Soft humid foliage canopy bed
        val canopySwell = 0.78 + 0.22 * sin(phaseSlow * 0.8)
        val bed = (pink * 0.42 + brown * 0.46) * canopySwell

        // Soft gentle cricket chorus (~3.4 kHz modulated smoothly to stay pleasant)
        cricketChirpCounter++
        val cyclePos = (cricketChirpCounter % (sampleRate * 2)).toDouble() / sampleRate
        val pulseWindow = if (cyclePos < 0.75) {
            val pulse = sin(cyclePos * 2.0 * PI * 6.0).coerceAtLeast(0.0)
            sin((cyclePos / 0.75) * PI) * pulse
        } else {
            0.0
        }
        cricketPhase = wrapPhase(cricketPhase + (2.0 * PI * 3350.0) / sampleRate)
        val cricket = sin(cricketPhase) * pulseWindow * 0.045

        // Occasional distant soft frog croak
        var frog = 0.0
        if (frogSamplesLeft > 0) {
            val progress = 1.0 - (frogSamplesLeft.toDouble() / frogTotalSamples)
            val env = sin(progress * PI).pow(0.8)
            val ribbit = 0.55 + 0.45 * sin(progress * 2.0 * PI * 4.5)
            frogPhase = wrapPhase(frogPhase + (2.0 * PI * 195.0) / sampleRate)
            frog = sin(frogPhase) * env * ribbit * 0.085
            frogSamplesLeft--
        } else {
            frogCooldown--
            if (frogCooldown <= 0) {
                frogTotalSamples = (sampleRate * (0.28 + random.nextDouble() * 0.22)).toInt()
                frogSamplesLeft = frogTotalSamples
                frogCooldown = (sampleRate * (3.5 + random.nextDouble() * 4.5)).toInt()
            }
        }

        return (bed + cricket + frog) * 1.1
    }

    private fun nextMountain(pink: Double, brown: Double): Double {
        // Expansive serene alpine breeze + airy calm harmonic shimmer
        val sweep = 0.5 + 0.5 * sin(phaseSlow * 0.7 + 0.5)
        val airyCutoff = 280.0 + sweep * 620.0
        val alpha = 1.0 - exp(-2.0 * PI * airyCutoff / sampleRate)
        windLp += alpha * (pink - windLp)
        windHp += 0.012 * (windLp - windHp)
        val mountainAir = (windLp - windHp) * (0.55 + 0.70 * sweep)

        // Subtle distant ridge whistle (very gentle, soft sine breeze harmonic)
        val whistleGain = (sweep.pow(3.0)) * 0.022
        val whistle = sin(phaseMid * 175.0) * whistleGain

        return mountainAir * 1.35 + brown * 0.28 + whistle
    }

    private fun nextAnimals(pink: Double, brown: Double): Double {
        // Calm sunlit meadow breeze bed
        val breeze = (pink * 0.30 + brown * 0.28) * (0.85 + 0.15 * sin(phaseSlow))

        // Gentle melodic FM birdsong phrases (never loud or startling)
        var bird = 0.0
        if (birdSamplesLeft > 0) {
            val t = 1.0 - (birdSamplesLeft.toDouble() / birdTotalSamples)
            val env = sin(t * PI).pow(1.2)
            val freq = birdBaseFreq + (birdEndFreq - birdBaseFreq) * (t * 0.75 + 0.25 * sin(t * PI))
            val trill = sin(t * 2.0 * PI * 9.0) * 55.0
            birdPhase = wrapPhase(birdPhase + (2.0 * PI * (freq + trill)) / sampleRate)
            bird = sin(birdPhase) * env * 0.075
            birdSamplesLeft--
        } else {
            birdCooldown--
            if (birdCooldown <= 0) {
                birdTotalSamples = (sampleRate * (0.16 + random.nextDouble() * 0.18)).toInt()
                birdSamplesLeft = birdTotalSamples
                birdBaseFreq = 1450.0 + random.nextDouble() * 900.0
                birdEndFreq = birdBaseFreq + (if (random.nextBoolean()) 480.0 else -360.0)
                if (birdNotesInPhrase > 0) {
                    birdNotesInPhrase--
                    birdCooldown = (sampleRate * (0.12 + random.nextDouble() * 0.18)).toInt()
                } else {
                    birdNotesInPhrase = 1 + random.nextInt(3)
                    birdCooldown = (sampleRate * (2.2 + random.nextDouble() * 3.8)).toInt()
                }
            }
        }

        // Occasional distant soft dove / owl coo
        var coo = 0.0
        if (owlSamplesLeft > 0) {
            val t = 1.0 - (owlSamplesLeft.toDouble() / owlTotalSamples)
            val env = sin(t * PI)
            val freq = 390.0 - t * 45.0
            owlPhase = wrapPhase(owlPhase + (2.0 * PI * freq) / sampleRate)
            coo = sin(owlPhase) * env * 0.055
            owlSamplesLeft--
        } else {
            owlCooldown--
            if (owlCooldown <= 0) {
                owlTotalSamples = (sampleRate * (0.55 + random.nextDouble() * 0.35)).toInt()
                owlSamplesLeft = owlTotalSamples
                owlCooldown = (sampleRate * (6.0 + random.nextDouble() * 6.0)).toInt()
            }
        }

        return (breeze + bird + coo) * 1.12
    }

    private fun nextOcean(pink: Double, brown: Double): Double {
        // Rhythmic slow ocean waves (~11 s swell with soft foam crest)
        val wave = (0.5 + 0.5 * cos(phaseSlow - PI)).pow(1.7)
        val foam = pink * (0.10 + 0.65 * wave)
        val deep = brown * (0.45 + 0.52 * wave)
        return (deep + foam) * 1.1
    }

    private fun nextStream(white: Double, pink: Double, brown: Double): Double {
        // Babbling brook with playful mid-band ripple modulation
        val ripple = 0.65 + 0.35 * sin(phaseRipple) * sin(phaseMid * 1.9)
        val cutoff = 580.0 + ripple * 1250.0
        val alpha = 1.0 - exp(-2.0 * PI * cutoff / sampleRate)
        streamLp += alpha * (pink + white * 0.25 - streamLp)
        streamHp += 0.045 * (streamLp - streamHp)
        val babble = (streamLp - streamHp) * (0.75 + 0.55 * ripple)
        return (babble * 1.25 + brown * 0.36)
    }

    private fun nextFireplace(white: Double, brown: Double): Double {
        // Warm low hearth rumble + occasional soft wood crackle (never sharp)
        val warmth = brown * (0.74 + 0.16 * sin(phaseMid * 0.9))
        if (crackleEnv < 0.001 && random.nextDouble() < 0.00028) {
            crackleEnv = 0.16 + random.nextDouble() * 0.20
        }
        crackleEnv *= 0.988
        crackleBody += 0.22 * (white * crackleEnv - crackleBody)
        return (warmth + crackleBody * 0.95) * 1.05
    }

    private fun wrapPhase(p: Double): Double {
        val twoPi = 2.0 * PI
        return if (p >= twoPi) p - twoPi else p
    }
}
