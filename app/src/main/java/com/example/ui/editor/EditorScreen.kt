package com.example.ui.editor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.texture.UVMapper
import com.example.ui.ActiveSkinState
import com.example.ui.EditorRegion
import com.example.ui.EditorState
import com.example.ui.EditorTool
import com.example.ui.components.NeonCard
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonBorderBlue
import com.example.ui.theme.NeonCyan
import com.example.utils.ColorUtils

private val DEFAULT_EDITOR_SWATCHES = listOf(
    "#050914", "#171D34", "#347FFF", "#00E5FF", "#EEF4FF",
    "#F6D6C2", "#FF4567", "#FFC857", "#1DE9B6", "#8A5CFF"
)

@Composable
fun EditorScreen(
    activeSkin: ActiveSkinState,
    editorState: EditorState,
    onSelectTool: (EditorTool) -> Unit,
    onSelectColor: (Int) -> Unit,
    onToggleBaseLayer: () -> Unit,
    onToggleOuterLayer: () -> Unit,
    onToggleUvGrid: () -> Unit,
    onSelectRegion: (EditorRegion) -> Unit,
    onSetZoom: (Float) -> Unit,
    onApplyPixel: (x: Int, y: Int, recordUndo: Boolean) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onDoneToPreview: () -> Unit
) {
    val region = editorState.selectedRegion
    val modelType = activeSkin.spec.modelType
    var lastDragCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val activeHex = ColorUtils.toHex(editorState.selectedColorArgb)
    val paletteColors = remember(activeSkin.spec.palette) {
        (activeSkin.spec.palette + DEFAULT_EDITOR_SWATCHES)
            .map { ColorUtils.normalizeHex(it, "#347FFF") }
            .distinct()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepNavyBg),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Редактор текстуры",
                        style = MaterialTheme.typography.headlineSmall,
                        color = IceWhite
                    )
                    Text(
                        text = "${region.labelRu} • ${modelType.shortLabelRu}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonCyan
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onUndo,
                        enabled = editorState.undoStack.isNotEmpty(),
                        modifier = Modifier.testTag("editor_undo_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Отменить",
                            tint = if (editorState.undoStack.isNotEmpty()) IceWhite else MutedBlueGrey.copy(alpha = 0.35f)
                        )
                    }
                    IconButton(
                        onClick = onRedo,
                        enabled = editorState.redoStack.isNotEmpty(),
                        modifier = Modifier.testTag("editor_redo_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Повторить",
                            tint = if (editorState.redoStack.isNotEmpty()) IceWhite else MutedBlueGrey.copy(alpha = 0.35f)
                        )
                    }
                    Button(
                        onClick = onDoneToPreview,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        modifier = Modifier.testTag("editor_done_3d_button")
                    ) {
                        Icon(Icons.Default.ViewInAr, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("3D", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EditorRegion.entries.forEach { reg ->
                    FilterChip(
                        selected = region == reg,
                        onClick = { onSelectRegion(reg) },
                        label = { Text(reg.labelRu, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.32f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, NeonBorderBlue, RoundedCornerShape(16.dp))
                    .background(Color(0xFF070C1C))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(region, editorState.tool, editorState.zoom) {
                            detectTapGestures { offset ->
                                val px = region.x + ((offset.x / size.width) * region.w).toInt().coerceIn(0, region.w - 1)
                                val py = region.y + ((offset.y / size.height) * region.h).toInt().coerceIn(0, region.h - 1)
                                onApplyPixel(px, py, true)
                            }
                        }
                        .pointerInput(region, editorState.tool, editorState.zoom) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    val px = region.x + ((startOffset.x / size.width) * region.w).toInt().coerceIn(0, region.w - 1)
                                    val py = region.y + ((startOffset.y / size.height) * region.h).toInt().coerceIn(0, region.h - 1)
                                    lastDragCell = px to py
                                    onApplyPixel(px, py, true)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val px = region.x + ((change.position.x / size.width) * region.w).toInt().coerceIn(0, region.w - 1)
                                    val py = region.y + ((change.position.y / size.height) * region.h).toInt().coerceIn(0, region.h - 1)
                                    val cell = px to py
                                    if (cell != lastDragCell) {
                                        lastDragCell = cell
                                        onApplyPixel(px, py, false)
                                    }
                                },
                                onDragEnd = { lastDragCell = null },
                                onDragCancel = { lastDragCell = null }
                            )
                        }
                ) {
                    val cellW = size.width / region.w.toFloat()
                    val cellH = size.height / region.h.toFloat()

                    for (ry in 0 until region.h) {
                        for (rx in 0 until region.w) {
                            val px = region.x + rx
                            val py = region.y + ry
                            val checker = if ((px + py) % 2 == 0) Color(0xFF0B1328) else Color(0xFF101A36)
                            drawRect(
                                color = checker,
                                topLeft = Offset(rx * cellW, ry * cellH),
                                size = Size(cellW + 0.5f, cellH + 0.5f)
                            )

                            val isOuter = UVMapper.isInsideOuterLayer(px, py, modelType)
                            val visible = if (isOuter) editorState.showOuterLayer else editorState.showBaseLayer
                            if (visible) {
                                val argb = activeSkin.canvas.getPixel(px, py)
                                if ((argb ushr 24) > 0) {
                                    drawRect(
                                        color = Color(argb),
                                        topLeft = Offset(rx * cellW, ry * cellH),
                                        size = Size(cellW + 0.5f, cellH + 0.5f)
                                    )
                                }
                            }
                        }
                    }

                    if (editorState.showUvGrid) {
                        // Subtle pixel grid when zoomed into a part
                        if (region != EditorRegion.ALL) {
                            for (gx in 1 until region.w) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.14f),
                                    start = Offset(gx * cellW, 0f),
                                    end = Offset(gx * cellW, size.height),
                                    strokeWidth = 1f
                                )
                            }
                            for (gy in 1 until region.h) {
                                drawLine(
                                    color = Color.White.copy(alpha = 0.14f),
                                    start = Offset(0f, gy * cellH),
                                    end = Offset(size.width, gy * cellH),
                                    strokeWidth = 1f
                                )
                            }
                        }
                        // UV region bounding boxes
                        UVMapper.allBaseRegions(modelType).forEach { rect ->
                            if (rect.right > region.x && rect.x < region.x + region.w &&
                                rect.bottom > region.y && rect.y < region.y + region.h
                            ) {
                                drawRect(
                                    color = ElectricBlue.copy(alpha = 0.45f),
                                    topLeft = Offset((rect.x - region.x) * cellW, (rect.y - region.y) * cellH),
                                    size = Size(rect.width * cellW, rect.height * cellH),
                                    style = Stroke(width = 1.5f)
                                )
                            }
                        }
                        UVMapper.allOuterRegions(modelType).forEach { rect ->
                            if (rect.right > region.x && rect.x < region.x + region.w &&
                                rect.bottom > region.y && rect.y < region.y + region.h
                            ) {
                                drawRect(
                                    color = NeonCyan.copy(alpha = 0.5f),
                                    topLeft = Offset((rect.x - region.x) * cellW, (rect.y - region.y) * cellH),
                                    size = Size(rect.width * cellW, rect.height * cellH),
                                    style = Stroke(width = 1.5f)
                                )
                            }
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
                val tools = listOf(
                    EditorTool.BRUSH to Icons.Default.Brush,
                    EditorTool.ERASER to Icons.Default.AutoFixHigh,
                    EditorTool.EYEDROPPER to Icons.Default.Colorize,
                    EditorTool.FILL to Icons.Default.FormatColorFill
                )
                tools.forEach { (tool, icon) ->
                    FilterChip(
                        selected = editorState.tool == tool,
                        onClick = { onSelectTool(tool) },
                        label = { Text(tool.labelRu, style = MaterialTheme.typography.labelSmall) },
                        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricBlue.copy(alpha = 0.35f),
                            selectedLabelColor = NeonCyan
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("editor_tool_${tool.name.lowercase()}")
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = editorState.showBaseLayer,
                    onClick = onToggleBaseLayer,
                    label = { Text("База") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                        selectedLabelColor = IceWhite
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = editorState.showOuterLayer,
                    onClick = onToggleOuterLayer,
                    label = { Text("Внешний слой") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                        selectedLabelColor = NeonCyan
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = editorState.showUvGrid,
                    onClick = onToggleUvGrid,
                    label = { Text("UV-сетка") },
                    leadingIcon = { Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(15.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ElectricBlue.copy(alpha = 0.3f),
                        selectedLabelColor = NeonCyan
                    )
                )
            }
        }

        item {
            NeonCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Палитра и цвет", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(editorState.selectedColorArgb))
                                .border(1.dp, IceWhite, CircleShape)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(activeHex, style = MaterialTheme.typography.labelMedium, color = NeonCyan)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    paletteColors.forEach { hex ->
                        val argb = ColorUtils.parseArgb(hex)
                        val selected = argb == editorState.selectedColorArgb
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) NeonCyan else NeonBorderBlue,
                                    shape = CircleShape
                                )
                                .clickable { onSelectColor(argb) }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                val r = ((editorState.selectedColorArgb ushr 16) and 0xFF).toFloat()
                val g = ((editorState.selectedColorArgb ushr 8) and 0xFF).toFloat()
                val b = (editorState.selectedColorArgb and 0xFF).toFloat()

                RgbChannelSlider("R", r, Color(0xFFFF5C7C)) { newR ->
                    onSelectColor(ColorUtils.argb(255, newR.toInt(), g.toInt(), b.toInt()))
                }
                RgbChannelSlider("G", g, Color(0xFF1DE9B6)) { newG ->
                    onSelectColor(ColorUtils.argb(255, r.toInt(), newG.toInt(), b.toInt()))
                }
                RgbChannelSlider("B", b, Color(0xFF347FFF)) { newB ->
                    onSelectColor(ColorUtils.argb(255, r.toInt(), g.toInt(), newB.toInt()))
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun RgbChannelSlider(
    label: String,
    value: Float,
    tint: Color,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            modifier = Modifier.width(20.dp)
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(
                thumbColor = tint,
                activeTrackColor = tint,
                inactiveTrackColor = NeonBorderBlue
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value.toInt().toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MutedBlueGrey,
            modifier = Modifier.width(32.dp)
        )
    }
}
