package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.storage.AppSettings
import com.example.ui.components.NeonCard
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SuccessNeon

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onChangeDefaultModel: (SkinModelType) -> Unit,
    onChangeDefaultOuterLayer: (Boolean) -> Unit,
    onChangeDefaultResolution: (ExportResolution) -> Unit,
    onChangeAutoRotate3D: (Boolean) -> Unit,
    onChangeAnimatePose3D: (Boolean) -> Unit,
    onClearExportCache: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Настройки",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite
                )
                Text(
                    text = "Параметры генерации, экспорта и 3D-рендерера OpenGL ES 2.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedBlueGrey
                )
            }
        }

        item {
            NeonCard {
                Text("Модель и слои по умолчанию", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkinModelType.entries.forEach { model ->
                        FilterChip(
                            selected = settings.defaultModelType == model,
                            onClick = { onChangeDefaultModel(model) },
                            label = { Text(model.labelRu) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                                selectedLabelColor = NeonCyan
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Внешний 3D-слой",
                    subtitle = "Включать объёмные волосы, куртку и аксессуары",
                    checked = settings.defaultOuterLayer,
                    onCheckedChange = onChangeDefaultOuterLayer
                )
            }
        }

        item {
            NeonCard {
                Text("Формат экспорта PNG", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ExportResolution.entries.forEach { res ->
                        FilterChip(
                            selected = settings.defaultResolution == res,
                            onClick = { onChangeDefaultResolution(res) },
                            label = { Text("${res.size}×${res.size}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                                selectedLabelColor = NeonCyan
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "64×64 подходит для Java и Bedrock; 128×128 — для Bedrock HD (масштабирование Nearest-Neighbor без размытия).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedBlueGrey
                )
            }
        }

        item {
            NeonCard {
                Text("3D-предпросмотр", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                Spacer(Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Авто-вращение модели",
                    subtitle = "Плавный разворот на 360° при открытии",
                    checked = settings.autoRotate3D,
                    onCheckedChange = onChangeAutoRotate3D
                )
                Spacer(Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Лёгкая анимация позы",
                    subtitle = "Движение рук и головы персонажа",
                    checked = settings.animatePose3D,
                    onCheckedChange = onChangeAnimatePose3D
                )
            }
        }

        item {
            NeonCard(highlighted = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = NeonCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Подключение ИИ и защита", style = MaterialTheme.typography.titleMedium, color = IceWhite)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SuccessNeon, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Firebase AI Logic + App Check активны",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SuccessNeon
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Анализ текста выполняется через бесплатный уровень Gemini Flash (с автопереключением при перегрузке). Ключи API не вшиты в APK. При отсутствии сети доступен локальный генератор.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedBlueGrey
                )
            }
        }

        item {
            OutlinedButton(
                onClick = onClearExportCache,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("settings_clear_cache_button"),
                border = BorderStroke(1.dp, NeonBorderBlue)
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Очистить временный кэш экспорта", color = IceWhite)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = IceWhite)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MutedBlueGrey)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NeonCyan,
                checkedTrackColor = ElectricBlue.copy(alpha = 0.5f)
            )
        )
    }
}
