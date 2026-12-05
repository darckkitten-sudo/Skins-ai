package com.example.ui.generator

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SkinModelType
import com.example.model.SkinStyle
import com.example.ui.GeneratorInputState
import com.example.ui.components.NeonCard
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.utils.ColorUtils

private val ACCENT_SWATCHES = listOf(
    null to "Авто",
    "#00E5FF" to "Неон",
    "#347FFF" to "Синий",
    "#FF4567" to "Алый",
    "#8A5CFF" to "Фиолет",
    "#1DE9B6" to "Изумруд",
    "#FFC857" to "Золото"
)

private val PROMPT_SNIPPETS = listOf(
    "Девушка-кошка в тёмно-синем худи, белые кроссовки и синяя заколка",
    "Тёмный рыцарь с короной, плащом и светящимися глазами",
    "Киберпанк рейнджер с неоновым визором и техно-курткой",
    "Аниме персонаж с чёрно-белыми волосами, шарфом и синим свитером"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GeneratorScreen(
    input: GeneratorInputState,
    onDescriptionChange: (String) -> Unit,
    onSelectStyle: (SkinStyle) -> Unit,
    onSelectModel: (SkinModelType) -> Unit,
    onToggleOuterLayer: (Boolean) -> Unit,
    onSelectAccentHex: (String?) -> Unit,
    onShuffleVariant: () -> Unit,
    onGenerateWithAi: () -> Unit,
    onGenerateLocal: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Генератор скинов",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite
                )
                Text(
                    text = "Опишите персонажа своими словами — Gemini создаст JSON-схему, а движок отрисует точные UV-пиксели 64×64.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedBlueGrey
                )
            }
        }

        item {
            NeonCard {
                Text(
                    text = "Описание персонажа",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = input.description,
                    onValueChange = onDescriptionChange,
                    placeholder = {
                        Text(
                            "Например: тёмно-синяя аниме девушка в худи с наушниками, белыми кедами и заколкой...",
                            color = MutedBlueGrey.copy(alpha = 0.7f)
                        )
                    },
                    trailingIcon = {
                        if (input.description.isNotEmpty()) {
                            IconButton(onClick = { onDescriptionChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Очистить", tint = MutedBlueGrey)
                            }
                        }
                    },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generator_description_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = NeonBorderBlue,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite,
                        focusedContainerColor = DeepNavyBg,
                        unfocusedContainerColor = DeepNavyBg
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Быстрые подсказки:",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PROMPT_SNIPPETS.forEachIndexed { idx, snippet ->
                        FilterChip(
                            selected = input.description == snippet,
                            onClick = { onDescriptionChange(snippet) },
                            label = {
                                Text(
                                    text = "Идея ${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                                selectedLabelColor = NeonCyan
                            )
                        )
                    }
                }
            }
        }

        item {
            NeonCard {
                Text(
                    text = "Визуальный стиль",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = input.selectedStyle.hintRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = NeonCyan
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SkinStyle.entries.forEach { style ->
                        FilterChip(
                            selected = input.selectedStyle == style,
                            onClick = { onSelectStyle(style) },
                            label = { Text(style.labelRu) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.30f),
                                selectedLabelColor = IceWhite
                            ),
                            modifier = Modifier.testTag("style_chip_${style.id}")
                        )
                    }
                }
            }
        }

        item {
            NeonCard {
                Text(
                    text = "Модель рук и слои",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkinModelType.entries.forEach { model ->
                        val selected = input.selectedModel == model
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectModel(model) },
                            label = { Text(model.labelRu) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                                selectedLabelColor = NeonCyan
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("model_chip_${model.id}")
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Layers,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Внешний 3D-слой",
                                style = MaterialTheme.typography.titleSmall,
                                color = IceWhite
                            )
                            Text(
                                text = "Объёмная чёлка, лацканы, аксессуары",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedBlueGrey
                            )
                        }
                    }
                    Switch(
                        checked = input.outerLayer,
                        onCheckedChange = onToggleOuterLayer,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonCyan,
                            checkedTrackColor = ElectricBlue.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("generator_outer_layer_switch")
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Акцентный цвет (необязательно)",
                    style = MaterialTheme.typography.titleSmall,
                    color = IceWhite
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ACCENT_SWATCHES.forEach { (hex, label) ->
                        val isSelected = input.preferredAccentHex == hex
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectAccentHex(hex) }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (hex != null) Color(ColorUtils.parseArgb(hex))
                                        else Color(0xFF1D2D57)
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) NeonCyan else NeonBorderBlue,
                                        shape = CircleShape
                                    )
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) NeonCyan else MutedBlueGrey
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (input.variantSeed == 0) {
                            "Вариация образа: базовая"
                        } else {
                            "Вариация образа: #${input.variantSeed}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlueGrey
                    )
                    FilterChip(
                        selected = input.variantSeed > 0,
                        onClick = onShuffleVariant,
                        label = { Text("Другая вариация") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.25f),
                            selectedLabelColor = NeonCyan
                        ),
                        modifier = Modifier.testTag("generator_variant_chip")
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onGenerateWithAi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_ai_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Сгенерировать с ИИ (Gemini)", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onGenerateLocal,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("generate_local_button"),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.OfflineBolt, contentDescription = null, tint = NeonCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Локальный шаблон (без интернета)", color = NeonCyan)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
