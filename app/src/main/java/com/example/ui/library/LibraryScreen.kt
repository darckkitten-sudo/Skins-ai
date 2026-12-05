package com.example.ui.library

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.export.ExportResult
import com.example.model.ExportResolution
import com.example.model.SavedSkin
import com.example.ui.ActiveSkinState
import com.example.ui.components.ExportSkinSheet
import com.example.ui.components.NeonCard
import com.example.ui.components.PixelCharacterFrontThumbnail
import com.example.ui.components.rememberDecodedBitmap
import com.example.ui.theme.CardNavySurface
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ErrorNeon
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    skins: List<SavedSkin>,
    activeSkin: ActiveSkinState,
    defaultResolution: ExportResolution,
    exportResult: ExportResult?,
    onOpenInPreview: (SavedSkin) -> Unit,
    onOpenInEditor: (SavedSkin) -> Unit,
    onOpenForExport: (SavedSkin, () -> Unit) -> Unit,
    onRenameSkin: (id: String, newName: String) -> Unit,
    onDeleteSkin: (id: String) -> Unit,
    onCreateNew: () -> Unit,
    onRenameActive: (String) -> Unit,
    onSavePng: (ExportResolution) -> Unit,
    onSharePng: (ExportResolution) -> Intent,
    onSaveMcpack: (ExportResolution) -> Unit,
    onShareMcpack: (ExportResolution) -> Intent,
    onClearExportResult: () -> Unit
) {
    var renameTarget by remember { mutableStateOf<SavedSkin?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<SavedSkin?>(null) }
    var showExportSheet by remember { mutableStateOf(false) }

    val dateFormatter = remember { SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()) }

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
                    text = "Библиотека скинов",
                    style = MaterialTheme.typography.headlineMedium,
                    color = IceWhite
                )
                Text(
                    text = "Все сохранённые скины хранятся локально на устройстве (${skins.size}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedBlueGrey
                )
            }
        }

        if (skins.isEmpty()) {
            item {
                NeonCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Пока нет сохранённых скинов",
                            style = MaterialTheme.typography.titleLarge,
                            color = IceWhite
                        )
                        Text(
                            text = "Создайте новый скин с помощью Gemini или локального шаблона и сохраните его сюда.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedBlueGrey
                        )
                        Button(
                            onClick = onCreateNew,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Перейти в генератор")
                        }
                    }
                }
            }
        } else {
            items(skins, key = { it.id }) { item ->
                val bmp = rememberDecodedBitmap(item.pngPath)
                NeonCard(
                    modifier = Modifier.testTag("library_card_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PixelCharacterFrontThumbnail(
                            bitmap = bmp,
                            modelType = item.modelType,
                            outerLayer = item.outerLayer,
                            modifier = Modifier.size(width = 68.dp, height = 98.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IceWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        renameTarget = item
                                        renameText = item.name
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Переименовать", tint = MutedBlueGrey, modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { deleteTarget = item },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = ErrorNeon, modifier = Modifier.size(16.dp))
                                }
                            }

                            Text(
                                text = "${item.style.labelRu} • ${item.modelType.shortLabelRu}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                            Text(
                                text = dateFormatter.format(Date(item.updatedAtMillis)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedBlueGrey
                            )

                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { onOpenInPreview(item) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("3D", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { onOpenInEditor(item) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, NeonCyan),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Default.Brush, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Правка", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = {
                                        onClearExportResult()
                                        onOpenForExport(item) { showExportSheet = true }
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = "Экспорт", tint = IceWhite, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = CardNavySurface,
            titleContentColor = IceWhite,
            title = { Text("Переименовать скин") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Новое название") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameSkin(target.id, renameText)
                        renameTarget = null
                    }
                ) { Text("Сохранить", color = NeonCyan) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text("Отмена", color = MutedBlueGrey) }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = CardNavySurface,
            titleContentColor = IceWhite,
            title = { Text("Удалить скин?") },
            text = { Text("Скин «${target.name}» будет удалён с устройства.", color = MutedBlueGrey) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteSkin(target.id)
                        deleteTarget = null
                    }
                ) { Text("Удалить", color = ErrorNeon) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Отмена", color = MutedBlueGrey) }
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
            onRename = onRenameActive,
            onSavePng = onSavePng,
            onSharePng = onSharePng,
            onSaveMcpack = onSaveMcpack,
            onShareMcpack = onShareMcpack,
            onDismiss = { showExportSheet = false }
        )
    }
}
