package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.export.ExportResult
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.ui.theme.CardNavySurface
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElevatedNavySurface
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.SuccessNeon
import java.io.File

@Composable
fun NeonCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (highlighted) NeonCyan.copy(alpha = 0.65f) else NeonBorderBlue
    val bgColor = if (highlighted) ElevatedNavySurface else CardNavySurface
    val baseMod = modifier
        .clip(RoundedCornerShape(18.dp))
        .background(bgColor)
        .border(1.dp, borderColor, RoundedCornerShape(18.dp))
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(modifier = baseMod.padding(16.dp), content = content)
}

/**
 * Renders a crisp pixel-art 2D front pose (head + torso + arms + legs) directly from a 64x64 skin Bitmap.
 */
@Composable
fun PixelCharacterFrontThumbnail(
    bitmap: Bitmap?,
    modelType: SkinModelType,
    outerLayer: Boolean,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A142D), Color(0xFF050914))
                )
            )
    ) {
        if (imageBitmap == null) return@Canvas
        val unit = minOf(size.width / 18f, size.height / 34f)
        val totalW = 16f * unit
        val totalH = 32f * unit
        val ox = (size.width - totalW) / 2f
        val oy = (size.height - totalH) / 2f
        val armW = modelType.armWidth

        fun blit(srcX: Int, srcY: Int, srcW: Int, srcH: Int, dstX: Float, dstY: Float, dstW: Float, dstH: Float) {
            drawImage(
                image = imageBitmap,
                srcOffset = IntOffset(srcX, srcY),
                srcSize = IntSize(srcW, srcH),
                dstOffset = IntOffset(dstX.toInt(), dstY.toInt()),
                dstSize = IntSize(dstW.toInt().coerceAtLeast(1), dstH.toInt().coerceAtLeast(1)),
                filterQuality = FilterQuality.None
            )
        }

        // Head (8x8)
        blit(8, 8, 8, 8, ox + 4f * unit, oy, 8f * unit, 8f * unit)
        // Torso (8x12)
        blit(20, 20, 8, 12, ox + 4f * unit, oy + 8f * unit, 8f * unit, 12f * unit)
        // Right Arm (viewer left)
        val rArmX = if (armW == 3) ox + 1f * unit else ox
        blit(44, 20, armW, 12, rArmX, oy + 8f * unit, armW * unit, 12f * unit)
        // Left Arm (viewer right)
        blit(36, 52, armW, 12, ox + 12f * unit, oy + 8f * unit, armW * unit, 12f * unit)
        // Right Leg (viewer left)
        blit(4, 20, 4, 12, ox + 4f * unit, oy + 20f * unit, 4f * unit, 12f * unit)
        // Left Leg (viewer right)
        blit(20, 52, 4, 12, ox + 8f * unit, oy + 20f * unit, 4f * unit, 12f * unit)

        if (outerLayer) {
            blit(40, 8, 8, 8, ox + 3.7f * unit, oy - 0.3f * unit, 8.6f * unit, 8.6f * unit)
            blit(20, 36, 8, 12, ox + 3.8f * unit, oy + 7.8f * unit, 8.4f * unit, 12.4f * unit)
            blit(44, 36, armW, 12, rArmX - 0.1f * unit, oy + 7.9f * unit, (armW + 0.2f) * unit, 12.2f * unit)
            blit(52, 52, armW, 12, ox + 11.9f * unit, oy + 7.9f * unit, (armW + 0.2f) * unit, 12.2f * unit)
            blit(4, 36, 4, 12, ox + 3.9f * unit, oy + 19.9f * unit, 4.2f * unit, 12.2f * unit)
            blit(4, 52, 4, 12, ox + 7.9f * unit, oy + 19.9f * unit, 4.2f * unit, 12.2f * unit)
        }
    }
}

@Composable
fun PixelTextureSheetPreview(
    bitmap: Bitmap,
    modifier: Modifier = Modifier
) {
    val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, NeonBorderBlue, RoundedCornerShape(12.dp))
    ) {
        val cell = size.width / 16f
        for (row in 0 until 16) {
            for (col in 0 until 16) {
                val c = if ((row + col) % 2 == 0) Color(0xFF0B1328) else Color(0xFF111C38)
                drawRect(c, topLeft = Offset(col * cell, row * cell), size = Size(cell + 1f, cell + 1f))
            }
        }
        drawImage(
            image = imageBitmap,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(bitmap.width, bitmap.height),
            dstOffset = IntOffset.Zero,
            dstSize = IntSize(size.width.toInt(), size.height.toInt()),
            filterQuality = FilterQuality.None
        )
    }
}

@Composable
fun rememberDecodedBitmap(filePath: String): Bitmap? {
    return remember(filePath) {
        val file = File(filePath)
        if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportSkinSheet(
    skinName: String,
    bitmap: Bitmap,
    modelType: SkinModelType,
    defaultResolution: ExportResolution,
    exportResult: ExportResult?,
    onRename: (String) -> Unit,
    onSavePng: (ExportResolution) -> Unit,
    onSharePng: (ExportResolution) -> Intent,
    onSaveMcpack: (ExportResolution) -> Unit,
    onShareMcpack: (ExportResolution) -> Intent,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember(skinName) { mutableStateOf(skinName) }
    var resolution by remember(defaultResolution) { mutableStateOf(defaultResolution) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardNavySurface,
        contentColor = IceWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Экспорт скина",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IceWhite
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = MutedBlueGrey)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PixelTextureSheetPreview(
                    bitmap = bitmap,
                    modifier = Modifier.size(88.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Формат текстуры",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonCyan
                    )
                    Text(
                        text = "ARGB_8888 PNG • Модель ${modelType.shortLabelRu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlueGrey
                    )
                    Text(
                        text = "Совместимо с Minecraft Java и Bedrock Edition.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlueGrey
                    )
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it
                    onRename(it)
                },
                label = { Text("Название файла") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("export_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = NeonBorderBlue,
                    focusedTextColor = IceWhite,
                    unfocusedTextColor = IceWhite
                )
            )

            Text(
                text = "Разрешение PNG",
                style = MaterialTheme.typography.titleSmall,
                color = IceWhite
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExportResolution.entries.forEach { res ->
                    FilterChip(
                        selected = resolution == res,
                        onClick = { resolution = res },
                        label = {
                            Text(
                                text = if (res == ExportResolution.RES_64) "64×64 (Java / Bedrock)" else "128×128 (Bedrock HD)",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.28f),
                            selectedLabelColor = NeonCyan
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onSavePng(resolution) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("export_save_png_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("В Загрузки", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = {
                        val intent = onSharePng(resolution)
                        context.startActivity(Intent.createChooser(intent, "Поделиться скином PNG"))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("export_share_png_button"),
                    border = BorderStroke(1.dp, NeonCyan)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Поделиться", color = NeonCyan)
                }
            }

            Surface(
                color = DeepNavyBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, NeonBorderBlue)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory2, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Пакет Bedrock (.mcpack)", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                    }
                    Text(
                        text = "Архив с manifest.json, skins.json и PNG для импорта в Bedrock.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedBlueGrey
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onSaveMcpack(resolution) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, NeonBorderBlue)
                        ) {
                            Text("Сохранить .mcpack", color = IceWhite, style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = onShareMcpack(resolution)
                                context.startActivity(Intent.createChooser(intent, "Поделиться .mcpack"))
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, NeonBorderBlue)
                        ) {
                            Text("Импорт в игру", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            if (exportResult != null) {
                Surface(
                    color = if (exportResult.success) SuccessNeon.copy(alpha = 0.14f) else ErrorNeon.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (exportResult.success) SuccessNeon else ErrorNeon)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (exportResult.success) SuccessNeon else ErrorNeon
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (exportResult.success) {
                                "Сохранено: ${exportResult.displayPath}"
                            } else {
                                exportResult.errorMessage ?: "Ошибка экспорта"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite
                        )
                    }
                }
            }
        }
    }
}
