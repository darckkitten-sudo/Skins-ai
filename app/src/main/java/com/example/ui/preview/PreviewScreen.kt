package com.example.ui.preview

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FlipToBack
import androidx.compose.material.icons.filled.FlipToFront
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.export.ExportResult
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.preview.Minecraft3DPreview
import com.example.ui.ActiveSkinState
import com.example.ui.PreviewCameraState
import com.example.ui.components.ExportSkinSheet
import com.example.ui.components.NeonCard
import com.example.ui.components.PixelTextureSheetPreview
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.utils.ColorUtils

@Composable
fun PreviewScreen(
    activeSkin: ActiveSkinState,
    cameraState: PreviewCameraState,
    defaultResolution: ExportResolution,
    exportResult: ExportResult?,
    onRotateDelta: (Float, Float) -> Unit,
    onZoomDelta: (Float) -> Unit,
    onSetPreset: (Float, Float) -> Unit,
    onToggleAutoRotate: () -> Unit,
    onToggleAnimatePose: () -> Unit,
    onSwitchModelType: (SkinModelType) -> Unit,
    onToggleOuterLayer: (Boolean) -> Unit,
    onGenerateVariant: () -> Unit,
    onSaveToLibrary: () -> Unit,
    onOpenEditor: () -> Unit,
    onRenameSkin: (String) -> Unit,
    onSavePng: (ExportResolution) -> Unit,
    onSharePng: (ExportResolution) -> Intent,
    onSaveMcpack: (ExportResolution) -> Unit,
    onShareMcpack: (ExportResolution) -> Intent,
    onClearExportResult: () -> Unit
) {
    var showExportSheet by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeSkin.name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = IceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeSkin.spec.style.labelRu} • ${activeSkin.spec.modelType.shortLabelRu}" +
                            if (activeSkin.usedFallback) " • Локальный движок" else " • ${activeSkin.modelUsed}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan
                    )
                }
                IconButton(
                    onClick = onSaveToLibrary,
                    modifier = Modifier.testTag("preview_save_library_icon")
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkAdd,
                        contentDescription = "Сохранить в библиотеку",
                        tint = NeonCyan
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, NeonBorderBlue, RoundedCornerShape(22.dp))
            ) {
                Minecraft3DPreview(
                    skinBitmap = activeSkin.bitmap,
                    modelType = activeSkin.spec.modelType,
                    outerLayer = activeSkin.spec.outerLayer,
                    yawDegrees = cameraState.yawDegrees,
                    pitchDegrees = cameraState.pitchDegrees,
                    zoomFactor = cameraState.zoomFactor,
                    autoRotate = cameraState.autoRotate,
                    animatePose = cameraState.animatePose,
                    onRotateDelta = onRotateDelta,
                    onZoomDelta = onZoomDelta,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("preview_3d_viewport")
                )

                Surface(
                    color = DeepNavyBg.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Потяните для вращения • 2 пальца — зум",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedBlueGrey,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = DeepNavyBg.copy(alpha = 0.8f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, NeonBorderBlue)
                    ) {
                        IconButton(
                            onClick = { onZoomDelta(1.18f) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.ZoomIn, contentDescription = "Приблизить", tint = IceWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                    Surface(
                        color = DeepNavyBg.copy(alpha = 0.8f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, NeonBorderBlue)
                    ) {
                        IconButton(
                            onClick = { onZoomDelta(0.84f) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Default.ZoomOut, contentDescription = "Отдалить", tint = IceWhite, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { onSetPreset(0f, 8f) },
                    label = { Text("Спереди") },
                    leadingIcon = { Icon(Icons.Default.FlipToFront, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).testTag("camera_front_button")
                )
                FilterChip(
                    selected = false,
                    onClick = { onSetPreset(180f, 8f) },
                    label = { Text("Сзади") },
                    leadingIcon = { Icon(Icons.Default.FlipToBack, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.weight(1f).testTag("camera_back_button")
                )
                FilterChip(
                    selected = cameraState.autoRotate,
                    onClick = onToggleAutoRotate,
                    label = { Text("360°") },
                    leadingIcon = { Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                        selectedLabelColor = NeonCyan
                    ),
                    modifier = Modifier.testTag("camera_autorotate_button")
                )
                FilterChip(
                    selected = cameraState.animatePose,
                    onClick = onToggleAnimatePose,
                    label = { Text("Поза") },
                    leadingIcon = { Icon(Icons.Default.DirectionsWalk, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
        }

        item {
            NeonCard {
                Text(
                    text = "Параметры 3D-модели",
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SkinModelType.entries.forEach { model ->
                        FilterChip(
                            selected = activeSkin.spec.modelType == model,
                            onClick = { onSwitchModelType(model) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Внешний слой (Overlay)", style = MaterialTheme.typography.bodyMedium, color = IceWhite)
                    }
                    Switch(
                        checked = activeSkin.spec.outerLayer,
                        onCheckedChange = onToggleOuterLayer,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonCyan,
                            checkedTrackColor = ElectricBlue.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("preview_outer_layer_switch")
                    )
                }
            }
        }

        item {
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelTextureSheetPreview(
                        bitmap = activeSkin.bitmap,
                        modifier = Modifier.size(72.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("UV 64×64 и палитра", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                            val qc = activeSkin.qualityReport
                            Surface(
                                color = if (qc.passed) Color(0xFF0E383C) else Color(0xFF42222A),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, if (qc.passed) NeonCyan.copy(alpha = 0.65f) else Color(0xFFFF6B8A)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { showQualityDialog = true }
                                    .testTag("preview_quality_badge")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Icon(
                                        imageVector = if (qc.passed) Icons.Default.Verified else Icons.Default.Warning,
                                        contentDescription = "Контроль качества UV",
                                        tint = if (qc.passed) NeonCyan else Color(0xFFFF6B8A),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (qc.passed) "UV OK" else "Проверка",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (qc.passed) NeonCyan else Color(0xFFFF8AA2)
                                    )
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            activeSkin.spec.palette.take(5).forEach { hex ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(ColorUtils.parseArgb(hex)))
                                        .border(1.dp, NeonBorderBlue, CircleShape)
                                )
                            }
                        }
                        Text(
                            text = if (activeSkin.spec.accessories.isNotEmpty()) {
                                "Детали: ${activeSkin.spec.accessories.joinToString(", ")}"
                            } else {
                                "Узор: ${activeSkin.spec.clothing.pattern.id} • Вариант #${activeSkin.spec.variantSeed}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedBlueGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenEditor,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("preview_edit_button"),
                        border = BorderStroke(1.dp, NeonCyan)
                    ) {
                        Icon(Icons.Default.Brush, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Редактор", color = NeonCyan)
                    }

                    Button(
                        onClick = onSaveToLibrary,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("preview_save_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A2B5B))
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Сохранить")
                    }
                }

                OutlinedButton(
                    onClick = onGenerateVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("preview_variant_button"),
                    border = BorderStroke(1.dp, ElectricBlue)
                ) {
                    Icon(Icons.Default.Shuffle, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Другой вариант", color = IceWhite, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        onClearExportResult()
                        showExportSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("preview_export_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Экспорт PNG / Bedrock", fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showQualityDialog) {
        val report = activeSkin.qualityReport
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = Color(0xFF101830),
            title = {
                Text("Контроль качества текстуры", color = IceWhite, style = MaterialTheme.typography.titleMedium)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    report.checks.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (item.passed) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (item.passed) NeonCyan else Color(0xFFFF6B8A),
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(item.nameRu, color = IceWhite, style = MaterialTheme.typography.bodyMedium)
                                Text(item.detailRu, color = MutedBlueGrey, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    if (report.autoFixedPixels > 0) {
                        Text(
                            text = "Автоматически исправлено пикселей: ${report.autoFixedPixels}",
                            color = NeonCyan,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("Понятно", color = NeonCyan)
                }
            }
        )
    }

    if (showExportSheet) {
        ExportSkinSheet(
            skinName = activeSkin.name,
            bitmap = activeSkin.bitmap,
            modelType = activeSkin.spec.modelType,
            defaultResolution = defaultResolution,
            exportResult = exportResult,
            onRename = onRenameSkin,
            onSavePng = onSavePng,
            onSharePng = onSharePng,
            onSaveMcpack = onSaveMcpack,
            onShareMcpack = onShareMcpack,
            onDismiss = { showExportSheet = false }
        )
    }
}
