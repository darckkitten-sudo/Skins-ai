package com.example.ui.generator

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.GenerationProgressState
import com.example.ui.components.NeonCard
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SuccessNeon

private val PIPELINE_STEPS = listOf(
    "Анализ описания в Gemini AI",
    "Валидация JSON и палитры",
    "UV-рендеринг текстуры 64×64",
    "Сборка 3D-модели персонажа"
)

@Composable
fun ProgressScreen(
    state: GenerationProgressState,
    onRetryAi: () -> Unit,
    onUseLocalFallback: () -> Unit,
    onCancelAndBack: () -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (state) {
                is GenerationProgressState.Running, GenerationProgressState.Idle -> {
                    val running = state as? GenerationProgressState.Running
                    val currentStep = running?.stepIndex ?: 0

                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(ElectricBlue.copy(alpha = 0.45f), DeepNavyBg)
                                )
                            )
                            .border(2.dp, NeonCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = NeonCyan,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(64.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = IceWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Text(
                        text = if (running?.isLocalMode == true) "Локальная генерация" else "Генерация скина",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite
                    )

                    Text(
                        text = running?.statusTextRu ?: "Подготовка пайплайна...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeonCyan,
                        textAlign = TextAlign.Center
                    )

                    if (running != null && running.streamedChars > 0) {
                        Text(
                            text = "Получено байт структуры: ${running.streamedChars}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedBlueGrey
                        )
                    }

                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        PIPELINE_STEPS.forEachIndexed { idx, label ->
                            val isDone = idx < currentStep
                            val isActive = idx == currentStep
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = SuccessNeon,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (isActive) {
                                    CircularProgressIndicator(
                                        color = NeonCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, NeonBorderBlue, CircleShape)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when {
                                        isDone -> SuccessNeon
                                        isActive -> IceWhite
                                        else -> MutedBlueGrey
                                    },
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onCancelAndBack,
                        border = BorderStroke(1.dp, NeonBorderBlue),
                        modifier = Modifier.testTag("progress_cancel_button")
                    ) {
                        Text("Отмена", color = MutedBlueGrey)
                    }
                }

                is GenerationProgressState.Completed -> {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = SuccessNeon,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Скин готов: ${state.title}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IceWhite
                    )
                }

                is GenerationProgressState.Failed -> {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        tint = ErrorNeon,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Не удалось завершить генерацию",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IceWhite,
                        textAlign = TextAlign.Center
                    )
                    NeonCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = state.errorRu,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite
                        )
                    }

                    Button(
                        onClick = onRetryAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("progress_retry_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Повторить запрос в Gemini")
                    }

                    OutlinedButton(
                        onClick = onUseLocalFallback,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("progress_fallback_button"),
                        border = BorderStroke(1.dp, NeonCyan)
                    ) {
                        Icon(Icons.Default.OfflineBolt, contentDescription = null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Сгенерировать локально без ИИ", color = NeonCyan)
                    }

                    OutlinedButton(
                        onClick = onCancelAndBack,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, NeonBorderBlue)
                    ) {
                        Text("Вернуться к описанию", color = MutedBlueGrey)
                    }
                }
            }
        }
    }
}
