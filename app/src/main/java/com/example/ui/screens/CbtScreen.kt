package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BreathingProtocol
import com.example.model.ClinicalContent
import kotlinx.coroutines.delay
import java.util.Locale

private enum class CbtSection(val label: String) {
    BREATHING("Respiração"),
    COGNITIVE("Pensamentos"),
    DEFOCUS("Desfocalizar")
}

private enum class BreathPhase(val label: String, val targetScale: Float) {
    INHALE("Inspire", 1.0f),
    HOLD_IN("Segure", 1.0f),
    EXHALE("Expire", 0.56f),
    HOLD_OUT("Pausa", 0.56f)
}

@Composable
fun CbtScreen(
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    var activeSection by remember { mutableStateOf(CbtSection.BREATHING) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with calm breathing artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Image(
                painter = painterResource(R.drawable.img_calm_breathing_1797860008635),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.38f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.25f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                            )
                        )
                    )
            )
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = stringResource(R.string.cbt_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cbt_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Section selector tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CbtSection.entries.forEach { sec ->
                val selected = sec == activeSection
                Surface(
                    onClick = { activeSection = sec },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cbt_tab_${sec.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = when (sec) {
                                CbtSection.BREATHING -> Icons.Outlined.Air
                                CbtSection.COGNITIVE -> Icons.Outlined.Psychology
                                CbtSection.DEFOCUS -> Icons.Outlined.Hearing
                            },
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = sec.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        AnimatedContent(
            targetState = activeSection,
            label = "cbt_section_transition"
        ) { section ->
            when (section) {
                CbtSection.BREATHING -> GuidedBreathingCard()
                CbtSection.COGNITIVE -> CognitiveReframingSection()
                CbtSection.DEFOCUS -> DefocusingExerciseCard()
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun GuidedBreathingCard() {
    var protocol by remember { mutableStateOf(BreathingProtocol.FOUR_SEVEN_EIGHT) }
    var isRunning by remember { mutableStateOf(false) }
    var phase by remember { mutableStateOf(BreathPhase.INHALE) }
    var phaseRemaining by remember { mutableIntStateOf(protocol.inhaleSec) }
    var cyclesDone by remember { mutableIntStateOf(0) }

    val totalPhaseSec = when (phase) {
        BreathPhase.INHALE -> protocol.inhaleSec
        BreathPhase.HOLD_IN -> protocol.holdInSec
        BreathPhase.EXHALE -> protocol.exhaleSec
        BreathPhase.HOLD_OUT -> protocol.holdOutSec
    }.coerceAtLeast(1)

    LaunchedEffect(isRunning, protocol) {
        if (!isRunning) {
            phase = BreathPhase.INHALE
            phaseRemaining = protocol.inhaleSec
            return@LaunchedEffect
        }
        while (isRunning) {
            val sequence = buildList {
                add(BreathPhase.INHALE to protocol.inhaleSec)
                if (protocol.holdInSec > 0) add(BreathPhase.HOLD_IN to protocol.holdInSec)
                add(BreathPhase.EXHALE to protocol.exhaleSec)
                if (protocol.holdOutSec > 0) add(BreathPhase.HOLD_OUT to protocol.holdOutSec)
            }
            for ((nextPhase, dur) in sequence) {
                phase = nextPhase
                for (sec in dur downTo 1) {
                    phaseRemaining = sec
                    delay(1000L)
                }
            }
            cyclesDone++
        }
    }

    val orbScale by animateFloatAsState(
        targetValue = if (isRunning) phase.targetScale else 0.72f,
        animationSpec = tween(durationMillis = (totalPhaseSec * 900).coerceAtLeast(600)),
        label = "breath_orb_scale"
    )

    val breathColor = when (phase) {
        BreathPhase.INHALE -> MaterialTheme.colorScheme.primary
        BreathPhase.HOLD_IN -> MaterialTheme.colorScheme.secondary
        BreathPhase.EXHALE -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
        BreathPhase.HOLD_OUT -> MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BreathingProtocol.entries.forEach { option ->
                    FilterChip(
                        selected = option == protocol,
                        onClick = {
                            protocol = option
                            isRunning = false
                            cyclesDone = 0
                            phase = BreathPhase.INHALE
                            phaseRemaining = option.inhaleSec
                        },
                        label = { Text(option.label) },
                        modifier = Modifier.testTag("breath_protocol_${option.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.secondary
                        )
                    )
                }
            }

            Text(
                text = protocol.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = this.center
                    val maxR = size.minDimension / 2f
                    // Outer subtle ring
                    drawCircle(
                        color = breathColor.copy(alpha = 0.14f),
                        radius = maxR * orbScale,
                        center = center
                    )
                    // Mid glowing ring
                    drawCircle(
                        color = breathColor.copy(alpha = 0.25f),
                        radius = maxR * orbScale * 0.78f,
                        center = center
                    )
                    // Inner solid soft core
                    drawCircle(
                        color = breathColor.copy(alpha = 0.40f),
                        radius = maxR * orbScale * 0.56f,
                        center = center
                    )
                    drawCircle(
                        color = breathColor.copy(alpha = 0.85f),
                        radius = maxR * orbScale * 0.56f,
                        center = center,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRunning) phase.label else "Pronto",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (isRunning) {
                        Text(
                            text = "${phaseRemaining}s",
                            style = MaterialTheme.typography.displaySmall,
                            color = breathColor
                        )
                    } else {
                        Text(
                            text = "${protocol.inhaleSec}-${protocol.holdInSec}-${protocol.exhaleSec}" +
                                if (protocol.holdOutSec > 0) "-${protocol.holdOutSec}" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { isRunning = !isRunning },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("breath_play_pause_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isRunning) "Pausar" else "Iniciar respiração")
                }

                IconButton(
                    onClick = {
                        isRunning = false
                        cyclesDone = 0
                        phase = BreathPhase.INHALE
                        phaseRemaining = protocol.inhaleSec
                    },
                    modifier = Modifier.testTag("breath_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reiniciar ciclo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "Ciclos concluídos nesta sessão: $cyclesDone",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "A respiração lenta reduz a ativação do sistema nervoso simpático, diminuindo o estresse que amplifica a percepção do zumbido.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CognitiveReframingSection() {
    val cards = ClinicalContent.cognitiveCards
    var currentIndex by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    var practicedIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val card = cards[currentIndex]

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = card.distortionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Text(
                    text = "${currentIndex + 1} / ${cards.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Pensamento automático comum:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = card.automaticThought,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            AnimatedVisibility(visible = revealed) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Perspectiva de habituação",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = card.clinicalReframe,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Text(
                        text = "Por que funciona: ${card.neuroplasticityNote}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = {
                    revealed = !revealed
                    if (revealed) practicedIds = practicedIds + card.id
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("cognitive_reveal_button")
            ) {
                Text(if (revealed) "Ocultar resposta alternativa" else "Ver alternativa baseada em evidência")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        currentIndex = if (currentIndex == 0) cards.lastIndex else currentIndex - 1
                        revealed = false
                    },
                    modifier = Modifier.testTag("cognitive_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Anterior")
                }

                if (card.id in practicedIds) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Revisado",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lido",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        currentIndex = (currentIndex + 1) % cards.size
                        revealed = false
                    },
                    modifier = Modifier.testTag("cognitive_next_button")
                ) {
                    Text("Próximo")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun DefocusingExerciseCard() {
    val steps = ClinicalContent.defocusSteps
    val totalDuration = remember { steps.sumOf { it.durationSec } } // 120s (2 min)

    var isRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var completed by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning && elapsedSec < totalDuration) {
            delay(1000L)
            elapsedSec++
        }
        if (elapsedSec >= totalDuration) {
            isRunning = false
            completed = true
        }
    }

    var acc = 0
    var activeStepIdx = steps.lastIndex
    for ((idx, step) in steps.withIndex()) {
        acc += step.durationSec
        if (elapsedSec < acc) {
            activeStepIdx = idx
            break
        }
    }
    val activeStep = steps[activeStepIdx]
    val remaining = (totalDuration - elapsedSec).coerceAtLeast(0)
    val progress = elapsedSec.toFloat() / totalDuration.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(),
        label = "defocus_progress"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Treino de Desfocalização Auditiva (2 min)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Box(
                modifier = Modifier.size(152.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = MaterialTheme.colorScheme.outlineVariant
                val progressColor = MaterialTheme.colorScheme.primary
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 10.dp.toPx()
                    drawCircle(
                        color = trackColor,
                        style = Stroke(width = stroke)
                    )
                    drawArc(
                        color = progressColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(Locale.getDefault(), "%02d:%02d", remaining / 60, remaining % 60),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (completed) "Concluído!" else "Etapa ${activeStepIdx + 1}/${steps.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (completed) "Excelente prática" else activeStep.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (completed) {
                            "Você treinou seu cérebro a alternar o foco atencional de forma flexível. Pequenas práticas diárias fortalecem a habituação auditiva."
                        } else {
                            activeStep.prompt
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        if (completed) {
                            elapsedSec = 0
                            completed = false
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("defocus_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        when {
                            isRunning -> "Pausar"
                            completed -> "Repetir exercício"
                            elapsedSec > 0 -> "Continuar"
                            else -> "Iniciar 2 minutos"
                        }
                    )
                }
                IconButton(
                    onClick = {
                        isRunning = false
                        elapsedSec = 0
                        completed = false
                    },
                    modifier = Modifier.testTag("defocus_reset_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reiniciar treino")
                }
            }
        }
    }
}
