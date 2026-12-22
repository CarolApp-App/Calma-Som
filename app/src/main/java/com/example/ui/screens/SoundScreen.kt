package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.AudioEngineState
import com.example.data.SoundPresetEntity
import com.example.model.NoiseProfile
import com.example.model.SleepTimerOption
import com.example.model.SoundCategory
import com.example.ui.theme.AnimalsColor
import com.example.ui.theme.BrownNoiseColor
import com.example.ui.theme.FireplaceColor
import com.example.ui.theme.JungleColor
import com.example.ui.theme.MountainColor
import com.example.ui.theme.OceanColor
import com.example.ui.theme.PinkNoiseColor
import com.example.ui.theme.RainColor
import com.example.ui.theme.SafeZoneGreen
import com.example.ui.theme.StreamColor
import com.example.ui.theme.WaterfallColor
import com.example.ui.theme.WhiteNoiseColor
import com.example.ui.theme.WindColor
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoundScreen(
    state: AudioEngineState,
    presets: List<SoundPresetEntity>,
    onTogglePlayback: () -> Unit,
    onSelectProfile: (NoiseProfile) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onCutoffChange: (Float) -> Unit,
    onToggleModulation: (Boolean) -> Unit,
    onSelectTimer: (SleepTimerOption) -> Unit,
    onLoadPreset: (SoundPresetEntity) -> Unit,
    onSavePreset: (Int, String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    var editingSlot by remember { mutableStateOf<SoundPresetEntity?>(null) }
    var draftPresetName by remember { mutableStateOf("") }

    val profileAccent by animateColorAsState(
        targetValue = profileColor(state.profile),
        animationSpec = spring(),
        label = "profile_accent"
    )

    val isInMixingPoint = state.userVolume in 0.25f..0.55f
    val isHighVolume = state.userVolume > 0.65f

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Ambient Sound Synthesizer Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .border(
                    width = 1.dp,
                    color = if (state.isPlaying) profileAccent.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Image(
                painter = painterResource(R.drawable.img_sound_hero_1797860008138),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(if (state.isPlaying) 0.48f else 0.25f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.35f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.sound_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = if (state.profile.category == SoundCategory.CLINICAL) {
                                "Ruído ${state.profile.label} · ${state.profile.slopeLabel}"
                            } else {
                                "${state.profile.label} · Ambiente natural"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = profileAccent
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SafeZoneGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Trava ativa",
                                style = MaterialTheme.typography.labelSmall,
                                color = SafeZoneGreen
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AcousticWaveVisualizer(
                    isPlaying = state.isPlaying,
                    level = state.liveLevel,
                    volume = state.userVolume,
                    accentColor = profileAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Large Play / Pause Control
                Surface(
                    onClick = onTogglePlayback,
                    shape = CircleShape,
                    color = if (state.isPlaying) profileAccent else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .size(76.dp)
                        .testTag("sound_play_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(
                                if (state.isPlaying) R.string.pause_sound_desc else R.string.play_sound_desc
                            ),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val statusText = when {
                    state.isFadingOut -> "Reduzindo volume suavemente (${formatSeconds(state.remainingSeconds)})"
                    state.isPlaying && state.sleepTimer != SleepTimerOption.CONTINUOUS ->
                        "Tocando · desliga em ${formatSeconds(state.remainingSeconds)}"
                    state.isPlaying -> "Reprodução contínua suave"
                    else -> "Toque para iniciar síntese acústica"
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isFadingOut) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Clinical Spectral Profiles
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(icon = Icons.Outlined.GraphicEq, title = stringResource(R.string.sound_profile_section))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NoiseProfile.clinicalProfiles.forEach { profile ->
                    val selected = profile == state.profile
                    val color = profileColor(profile)
                    Surface(
                        onClick = { onSelectProfile(profile) },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) color.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) color else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_${profile.id.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = if (selected) 1f else 0.55f))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = profile.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) color else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = profile.slopeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = profile.shortDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Nature Soundscapes (3x3 calm grid)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(icon = Icons.Outlined.Spa, title = "Ambientes Naturais")
            NoiseProfile.natureProfiles.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { profile ->
                        val selected = profile == state.profile
                        val color = profileColor(profile)
                        Surface(
                            onClick = { onSelectProfile(profile) },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) color.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) color else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_${profile.id.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = profileIcon(profile),
                                    contentDescription = profile.label,
                                    tint = if (selected) color else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = profile.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) color else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = profile.shortDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = state.profile.clinicalNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Volume & Acoustic Safety Limiter + Mixing Point Guide
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = if (isHighVolume) MaterialTheme.colorScheme.tertiary
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Volume Seguro",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "${(state.userVolume * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isHighVolume -> MaterialTheme.colorScheme.tertiary
                            isInMixingPoint -> SafeZoneGreen
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                // Visual Mixing Point Indicator Bar
                MixingPointScaleBar(volume = state.userVolume)

                Slider(
                    value = state.userVolume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    modifier = Modifier.testTag("volume_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = when {
                            isHighVolume -> MaterialTheme.colorScheme.tertiary
                            isInMixingPoint -> SafeZoneGreen
                            else -> MaterialTheme.colorScheme.primary
                        },
                        activeTrackColor = when {
                            isHighVolume -> MaterialTheme.colorScheme.tertiary
                            isInMixingPoint -> SafeZoneGreen
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isHighVolume) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = if (isHighVolume) MaterialTheme.colorScheme.tertiary
                            else SafeZoneGreen,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHighVolume) stringResource(R.string.safety_caution_zone)
                            else stringResource(R.string.mixing_point_tip),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Low-pass filter & Gentle Modulation
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionTitle(icon = Icons.Outlined.Tune, title = stringResource(R.string.sound_controls_section))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtro Passa-Baixa (suavizar agudos)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${state.cutoffHz.toInt()} Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = state.cutoffHz,
                    onValueChange = onCutoffChange,
                    valueRange = 500f..8000f,
                    modifier = Modifier.testTag("lowpass_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("500 Hz · Grave", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("8.000 Hz · Aberto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onToggleModulation(!state.gentleModulation) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.modulation_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.modulation_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = state.gentleModulation,
                        onCheckedChange = onToggleModulation,
                        modifier = Modifier.testTag("modulation_switch"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        // Sleep Timer
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionTitle(icon = Icons.Outlined.Timer, title = stringResource(R.string.sleep_timer_section))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SleepTimerOption.entries.forEach { option ->
                        val selected = option == state.sleepTimer
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTimer(option) },
                            label = { Text(option.label) },
                            modifier = Modifier.testTag("timer_${option.minutes}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }

        // Saved Presets (3 Slots)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionTitle(icon = Icons.Outlined.BookmarkAdd, title = stringResource(R.string.presets_section))
            val displayedPresets = if (presets.size == 3) presets else defaultPlaceholderPresets()
            displayedPresets.forEach { preset ->
                val pProfile = NoiseProfile.fromId(preset.profileId)
                Surface(
                    onClick = { onLoadPreset(preset) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("preset_card_${preset.slotIndex}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${pProfile.label} · ${(preset.volume * 100).toInt()}% · ${preset.cutoffHz.toInt()} Hz · " +
                                    if (preset.sleepTimerMinutes == 0) "Contínuo" else "${preset.sleepTimerMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                draftPresetName = preset.name
                                editingSlot = preset
                            },
                            modifier = Modifier.testTag("save_preset_${preset.slotIndex}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = "Atualizar preset ${preset.name} com ajustes atuais",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    editingSlot?.let { slot ->
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            title = { Text("Salvar ajustes neste preset") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Salva ${state.profile.label}, ${(state.userVolume * 100).toInt()}%, ${state.cutoffHz.toInt()} Hz e timer (${state.sleepTimer.label}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftPresetName,
                        onValueChange = { if (it.length <= 28) draftPresetName = it },
                        label = { Text("Nome do preset") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("preset_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePreset(slot.slotIndex, draftPresetName)
                        editingSlot = null
                    },
                    modifier = Modifier.testTag("confirm_save_preset")
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSlot = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun AcousticWaveVisualizer(
    isPlaying: Boolean,
    level: Float,
    volume: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "wave")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val ampFactor = if (isPlaying) {
        (0.28f + level * 0.52f + volume * 0.25f).coerceIn(0.18f, 1.0f)
    } else {
        0.10f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f

        for (layer in 0..2) {
            val path = Path()
            val freq = 1.6f + layer * 0.65f
            val speed = phase * (if (layer % 2 == 0) 1f else -1f) + layer * 1.1f
            val layerAmp = midY * 0.72f * ampFactor * (1f - layer * 0.22f)
            val steps = 80
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = t * w
                // Soft window envelope tapering gently to edges
                val envelope = sin(t * PI).toFloat()
                val y = midY + sin(t * freq * 2f * PI + speed).toFloat() * layerAmp * envelope
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = accentColor.copy(alpha = if (isPlaying) (0.75f - layer * 0.22f) else 0.28f),
                style = Stroke(width = (3.5f - layer * 0.8f).dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun MixingPointScaleBar(volume: Float) {
    val outlineColor = MaterialTheme.colorScheme.outlineVariant
    val safeColor = SafeZoneGreen
    val cautionColor = MaterialTheme.colorScheme.tertiary
    val dimColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        ) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = outlineColor,
                size = Size(w, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            // Low zone 0..25%
            drawRoundRect(
                color = dimColor,
                topLeft = Offset(0f, 0f),
                size = Size(w * 0.25f, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            // Recommended Mixing Point zone 25%..55%
            drawRoundRect(
                color = safeColor.copy(alpha = 0.85f),
                topLeft = Offset(w * 0.25f, 0f),
                size = Size(w * 0.30f, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            // Caution high zone 65%..100%
            drawRoundRect(
                color = cautionColor.copy(alpha = 0.55f),
                topLeft = Offset(w * 0.65f, 0f),
                size = Size(w * 0.35f, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            // Current marker dot
            val markerX = (w * volume).coerceIn(h / 2f, w - h / 2f)
            drawCircle(
                color = Color.White,
                radius = h * 0.65f,
                center = Offset(markerX, h / 2f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Suave", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "Ponto de Mistura (25–55%)",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = SafeZoneGreen
            )
            Text("Alto", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
        }
    }
}

@Composable
internal fun SectionTitle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

private fun formatSeconds(total: Int): String {
    val safe = total.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return String.format(Locale.getDefault(), "%02d:%02d", m, s)
}

private fun profileColor(profile: NoiseProfile): Color = when (profile) {
    NoiseProfile.WHITE -> WhiteNoiseColor
    NoiseProfile.PINK -> PinkNoiseColor
    NoiseProfile.BROWN -> BrownNoiseColor
    NoiseProfile.RAIN -> RainColor
    NoiseProfile.WATERFALL -> WaterfallColor
    NoiseProfile.WIND -> WindColor
    NoiseProfile.JUNGLE -> JungleColor
    NoiseProfile.MOUNTAIN -> MountainColor
    NoiseProfile.ANIMALS -> AnimalsColor
    NoiseProfile.OCEAN -> OceanColor
    NoiseProfile.STREAM -> StreamColor
    NoiseProfile.FIREPLACE -> FireplaceColor
}

private fun profileIcon(profile: NoiseProfile): ImageVector = when (profile) {
    NoiseProfile.WHITE, NoiseProfile.PINK, NoiseProfile.BROWN -> Icons.Outlined.GraphicEq
    NoiseProfile.RAIN -> Icons.Outlined.WaterDrop
    NoiseProfile.WATERFALL -> Icons.Outlined.Water
    NoiseProfile.WIND -> Icons.Outlined.Air
    NoiseProfile.JUNGLE -> Icons.Outlined.Forest
    NoiseProfile.MOUNTAIN -> Icons.Outlined.Landscape
    NoiseProfile.ANIMALS -> Icons.Outlined.Pets
    NoiseProfile.OCEAN -> Icons.Outlined.Waves
    NoiseProfile.STREAM -> Icons.Outlined.Spa
    NoiseProfile.FIREPLACE -> Icons.Outlined.LocalFireDepartment
}

private fun defaultPlaceholderPresets(): List<SoundPresetEntity> = listOf(
    SoundPresetEntity(0, "Foco no Trabalho", "PINK", 0.34f, 3600f, true, 0),
    SoundPresetEntity(1, "Dormir Suave", "BROWN", 0.38f, 1600f, true, 30),
    SoundPresetEntity(2, "Alívio Rápido", "WHITE", 0.42f, 4500f, true, 15)
)
