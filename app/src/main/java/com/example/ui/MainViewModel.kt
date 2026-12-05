package com.example.ui

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.JsonValidator
import com.example.ai.LocalFallbackGenerator
import com.example.ai.ValidationResult
import com.example.export.ExportResult
import com.example.model.ExportResolution
import com.example.model.SavedSkin
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.model.SkinStyle
import com.example.repository.SkinRepository
import com.example.storage.AppSettings
import com.example.texture.PixelCanvas
import com.example.texture.SkinQualityReport
import com.example.texture.UVMapper
import com.example.utils.ColorUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen(val route: String) {
    HOME("home"),
    GENERATOR("generator"),
    PROGRESS("progress"),
    PREVIEW("preview"),
    EDITOR("editor"),
    LIBRARY("library"),
    SETTINGS("settings")
}

enum class EditorTool(val labelRu: String) {
    BRUSH("Кисть"),
    ERASER("Ластик"),
    EYEDROPPER("Пипетка"),
    FILL("Заливка")
}

enum class EditorRegion(val labelRu: String, val x: Int, val y: Int, val w: Int, val h: Int) {
    ALL("Весь 64×64", 0, 0, 64, 64),
    HEAD_FRONT("Голова (Перед)", 8, 8, 8, 8),
    HEAD_BACK("Голова (Зад)", 24, 8, 8, 8),
    HAT_FRONT("Шляпа (Перед)", 40, 8, 8, 8),
    TORSO_FRONT("Торс (Перед)", 20, 20, 8, 12),
    TORSO_BACK("Торс (Зад)", 32, 20, 8, 12),
    ARMS("Руки", 32, 16, 32, 48),
    LEGS("Ноги", 0, 16, 32, 48)
}

sealed interface GenerationProgressState {
    data object Idle : GenerationProgressState
    data class Running(
        val stepIndex: Int,
        val statusTextRu: String,
        val streamedChars: Int,
        val isLocalMode: Boolean
    ) : GenerationProgressState
    data class Completed(val title: String) : GenerationProgressState
    data class Failed(val errorRu: String) : GenerationProgressState
}

data class ActiveSkinState(
    val savedId: String? = null,
    val name: String = "Неоновый Странник",
    val spec: SkinSpecification,
    val canvas: PixelCanvas,
    val bitmap: Bitmap,
    val qualityReport: SkinQualityReport,
    val usedFallback: Boolean = false,
    val modelUsed: String = "local-template",
    val isModified: Boolean = false
)

data class GeneratorInputState(
    val description: String = "",
    val selectedStyle: SkinStyle = SkinStyle.ANIME,
    val selectedModel: SkinModelType = SkinModelType.SLIM,
    val outerLayer: Boolean = true,
    val preferredAccentHex: String? = null,
    val variantSeed: Int = 0
)

data class EditorState(
    val tool: EditorTool = EditorTool.BRUSH,
    val selectedColorArgb: Int = ColorUtils.parseArgb("#347FFF"),
    val showBaseLayer: Boolean = true,
    val showOuterLayer: Boolean = true,
    val showUvGrid: Boolean = true,
    val selectedRegion: EditorRegion = EditorRegion.ALL,
    val zoom: Float = 1f,
    val undoStack: List<IntArray> = emptyList(),
    val redoStack: List<IntArray> = emptyList()
)

data class PreviewCameraState(
    val yawDegrees: Float = 24f,
    val pitchDegrees: Float = 10f,
    val zoomFactor: Float = 1.0f,
    val autoRotate: Boolean = false,
    val animatePose: Boolean = true
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SkinRepository(application.applicationContext)

    private val _settings = MutableStateFlow(AppSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _generatorInput = MutableStateFlow(GeneratorInputState())
    val generatorInput: StateFlow<GeneratorInputState> = _generatorInput.asStateFlow()

    private val _progressState = MutableStateFlow<GenerationProgressState>(GenerationProgressState.Idle)
    val progressState: StateFlow<GenerationProgressState> = _progressState.asStateFlow()

    private val _activeSkin = MutableStateFlow(createInitialStarterSkin())
    val activeSkin: StateFlow<ActiveSkinState> = _activeSkin.asStateFlow()

    private val _editorState = MutableStateFlow(EditorState())
    val editorState: StateFlow<EditorState> = _editorState.asStateFlow()

    private val _cameraState = MutableStateFlow(PreviewCameraState())
    val cameraState: StateFlow<PreviewCameraState> = _cameraState.asStateFlow()

    private val _librarySkins = MutableStateFlow<List<SavedSkin>>(emptyList())
    val librarySkins: StateFlow<List<SavedSkin>> = _librarySkins.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _lastExportResult = MutableStateFlow<ExportResult?>(null)
    val lastExportResult: StateFlow<ExportResult?> = _lastExportResult.asStateFlow()

    private var generationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.settingsFlow.collect { appSettings ->
                _settings.value = appSettings
                _cameraState.update {
                    it.copy(
                        autoRotate = appSettings.autoRotate3D,
                        animatePose = appSettings.animatePose3D
                    )
                }
            }
        }
        refreshLibrary()
    }

    private fun createInitialStarterSkin(): ActiveSkinState {
        val starterDesc = "Тёмно-синий аниме персонаж в чёрном худи с неоново-голубыми вставками и заколкой"
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = starterDesc,
            style = SkinStyle.ANIME,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val rendered = repository.regenerateTextureWithReport(spec)
        return ActiveSkinState(
            name = spec.title,
            spec = spec,
            canvas = rendered.canvas,
            bitmap = rendered.canvas.toBitmap(UVMapper.SKIN_SIZE),
            qualityReport = rendered.qualityReport,
            usedFallback = true,
            modelUsed = "starter-preset"
        )
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearExportResult() {
        _lastExportResult.value = null
    }

    fun updateDescription(text: String) {
        _generatorInput.update { it.copy(description = text) }
    }

    fun selectStyle(style: SkinStyle) {
        _generatorInput.update { it.copy(selectedStyle = style) }
    }

    fun selectModel(model: SkinModelType) {
        _generatorInput.update { it.copy(selectedModel = model) }
    }

    fun toggleOuterLayer(enabled: Boolean) {
        _generatorInput.update { it.copy(outerLayer = enabled) }
    }

    fun selectAccentHex(hex: String?) {
        _generatorInput.update { it.copy(preferredAccentHex = hex) }
    }

    fun shuffleVariantSeed() {
        _generatorInput.update { it.copy(variantSeed = it.variantSeed + 1) }
    }

    fun applyQuickPreset(description: String, style: SkinStyle, model: SkinModelType) {
        _generatorInput.value = GeneratorInputState(
            description = description,
            selectedStyle = style,
            selectedModel = model,
            outerLayer = true,
            preferredAccentHex = null,
            variantSeed = 0
        )
    }

    fun startAiGeneration(onCompleteNavigate: () -> Unit) {
        val input = _generatorInput.value
        if (input.description.isBlank()) {
            _toastMessage.value = "Введите описание персонажа"
            return
        }
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _progressState.value = GenerationProgressState.Running(
                stepIndex = 0,
                statusTextRu = "Подключение к Gemini AI...",
                streamedChars = 0,
                isLocalMode = false
            )

            val result = repository.generateWithAi(
                description = input.description.trim(),
                style = input.selectedStyle,
                modelType = input.selectedModel,
                outerLayer = input.outerLayer,
                preferredAccentHex = input.preferredAccentHex,
                variantSeed = input.variantSeed,
                onStreamProgress = { chars ->
                    _progressState.value = GenerationProgressState.Running(
                        stepIndex = if (chars > 120) 1 else 0,
                        statusTextRu = if (chars > 120) {
                            "Формирование JSON-спецификации и палитры..."
                        } else {
                            "Анализ описания персонажа..."
                        },
                        streamedChars = chars,
                        isLocalMode = false
                    )
                }
            )

            result.onSuccess { pkg ->
                _progressState.value = GenerationProgressState.Running(
                    stepIndex = 2,
                    statusTextRu = "UV-рендеринг пиксельной текстуры 64×64...",
                    streamedChars = pkg.specJson.length,
                    isLocalMode = false
                )
                val bmp = pkg.canvas.toBitmap(UVMapper.SKIN_SIZE)
                _activeSkin.value = ActiveSkinState(
                    savedId = null,
                    name = pkg.spec.title,
                    spec = pkg.spec,
                    canvas = pkg.canvas,
                    bitmap = bmp,
                    qualityReport = pkg.qualityReport,
                    usedFallback = false,
                    modelUsed = pkg.modelUsed,
                    isModified = false
                )
                resetEditorHistory()
                _progressState.value = GenerationProgressState.Completed(pkg.spec.title)
                onCompleteNavigate()
            }.onFailure { err ->
                _progressState.value = GenerationProgressState.Failed(
                    err.message ?: "Не удалось получить ответ от Gemini."
                )
            }
        }
    }

    fun startLocalGeneration(onCompleteNavigate: () -> Unit) {
        val input = _generatorInput.value
        val desc = input.description.trim().ifBlank { "Тёмно-синий игровой персонаж с неоновыми вставками" }
        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _progressState.value = GenerationProgressState.Running(
                stepIndex = 2,
                statusTextRu = "Генерация локальной UV-текстуры 64×64...",
                streamedChars = 0,
                isLocalMode = true
            )
            val pkg = repository.generateLocalFallback(
                description = desc,
                style = input.selectedStyle,
                modelType = input.selectedModel,
                outerLayer = input.outerLayer,
                preferredAccentHex = input.preferredAccentHex,
                variantSeed = input.variantSeed
            )
            val bmp = pkg.canvas.toBitmap(UVMapper.SKIN_SIZE)
            _activeSkin.value = ActiveSkinState(
                savedId = null,
                name = pkg.spec.title,
                spec = pkg.spec,
                canvas = pkg.canvas,
                bitmap = bmp,
                qualityReport = pkg.qualityReport,
                usedFallback = true,
                modelUsed = pkg.modelUsed,
                isModified = false
            )
            resetEditorHistory()
            _progressState.value = GenerationProgressState.Completed(pkg.spec.title)
            onCompleteNavigate()
        }
    }

    fun generateAnotherVariant() {
        val current = _activeSkin.value
        val nextSeed = current.spec.variantSeed + 1
        viewModelScope.launch {
            val pkg = repository.generateAlternativeVariant(current.spec, nextSeed)
            _activeSkin.value = ActiveSkinState(
                savedId = null,
                name = current.name,
                spec = pkg.spec,
                canvas = pkg.canvas,
                bitmap = pkg.canvas.toBitmap(UVMapper.SKIN_SIZE),
                qualityReport = pkg.qualityReport,
                usedFallback = current.usedFallback,
                modelUsed = pkg.modelUsed,
                isModified = false
            )
            resetEditorHistory()
            _toastMessage.value = "Создан вариант #$nextSeed"
        }
    }

    fun cancelGeneration() {
        generationJob?.cancel()
        _progressState.value = GenerationProgressState.Idle
    }

    // 3D Preview Controls
    fun rotateCamera(dx: Float, dy: Float) {
        _cameraState.update {
            it.copy(
                yawDegrees = (it.yawDegrees + dx) % 360f,
                pitchDegrees = (it.pitchDegrees + dy).coerceIn(-65f, 65f),
                autoRotate = false
            )
        }
    }

    fun zoomCamera(scaleFactor: Float) {
        _cameraState.update {
            it.copy(zoomFactor = (it.zoomFactor * scaleFactor).coerceIn(0.65f, 2.2f))
        }
    }

    fun setCameraPreset(yaw: Float, pitch: Float = 8f) {
        _cameraState.update {
            it.copy(yawDegrees = yaw, pitchDegrees = pitch, autoRotate = false)
        }
    }

    fun toggleAutoRotate() {
        _cameraState.update { it.copy(autoRotate = !it.autoRotate) }
    }

    fun toggleAnimatePose() {
        _cameraState.update { it.copy(animatePose = !it.animatePose) }
    }

    fun switchActiveModelType(modelType: SkinModelType) {
        val current = _activeSkin.value
        if (current.spec.modelType == modelType) return
        val updatedSpec = current.spec.copy(modelType = modelType)
        if (current.isModified) {
            val canvasCopy = current.canvas.copy()
            val report = repository.validateCanvas(canvasCopy, updatedSpec)
            _activeSkin.value = current.copy(
                spec = updatedSpec,
                canvas = canvasCopy,
                bitmap = canvasCopy.toBitmap(UVMapper.SKIN_SIZE),
                qualityReport = report
            )
        } else {
            val rendered = repository.regenerateTextureWithReport(updatedSpec)
            _activeSkin.value = current.copy(
                spec = updatedSpec,
                canvas = rendered.canvas,
                bitmap = rendered.canvas.toBitmap(UVMapper.SKIN_SIZE),
                qualityReport = rendered.qualityReport
            )
        }
    }

    fun toggleActiveOuterLayer(enabled: Boolean) {
        val current = _activeSkin.value
        val updatedSpec = current.spec.copy(outerLayer = enabled)
        if (current.isModified) {
            val report = repository.validateCanvas(current.canvas.copy(), updatedSpec)
            _activeSkin.value = current.copy(spec = updatedSpec, qualityReport = report)
        } else {
            val rendered = repository.regenerateTextureWithReport(updatedSpec)
            _activeSkin.value = current.copy(
                spec = updatedSpec,
                canvas = rendered.canvas,
                bitmap = rendered.canvas.toBitmap(UVMapper.SKIN_SIZE),
                qualityReport = rendered.qualityReport
            )
        }
    }

    fun renameActiveSkin(newName: String) {
        val clean = newName.trim().ifBlank { return }
        _activeSkin.update { it.copy(name = clean) }
    }

    // Pixel Editor Actions
    fun setEditorTool(tool: EditorTool) {
        _editorState.update { it.copy(tool = tool) }
    }

    fun setEditorColor(argb: Int) {
        _editorState.update { it.copy(selectedColorArgb = argb) }
    }

    fun toggleEditorBaseLayer() {
        _editorState.update { it.copy(showBaseLayer = !it.showBaseLayer) }
    }

    fun toggleEditorOuterLayer() {
        _editorState.update { it.copy(showOuterLayer = !it.showOuterLayer) }
    }

    fun toggleEditorUvGrid() {
        _editorState.update { it.copy(showUvGrid = !it.showUvGrid) }
    }

    fun selectEditorRegion(region: EditorRegion) {
        _editorState.update { it.copy(selectedRegion = region) }
    }

    fun setEditorZoom(zoom: Float) {
        _editorState.update { it.copy(zoom = zoom.coerceIn(1f, 4f)) }
    }

    fun pushUndoSnapshot() {
        val snapshot = _activeSkin.value.canvas.pixels.copyOf()
        _editorState.update { state ->
            val nextUndo = (state.undoStack + snapshot).takeLast(30)
            state.copy(undoStack = nextUndo, redoStack = emptyList())
        }
    }

    fun applyEditorPixel(x: Int, y: Int, recordUndo: Boolean) {
        if (x !in 0 until UVMapper.SKIN_SIZE || y !in 0 until UVMapper.SKIN_SIZE) return
        val editor = _editorState.value
        val current = _activeSkin.value

        if (editor.tool == EditorTool.EYEDROPPER) {
            val picked = current.canvas.getPixel(x, y)
            if ((picked ushr 24) > 0) {
                _editorState.update {
                    it.copy(
                        selectedColorArgb = ColorUtils.argb(
                            255,
                            (picked ushr 16) and 0xFF,
                            (picked ushr 8) and 0xFF,
                            picked and 0xFF
                        ),
                        tool = EditorTool.BRUSH
                    )
                }
            }
            return
        }

        if (recordUndo) {
            pushUndoSnapshot()
        }

        val updatedCanvas = current.canvas.copy()
        when (editor.tool) {
            EditorTool.BRUSH -> updatedCanvas.setPixel(x, y, editor.selectedColorArgb)
            EditorTool.ERASER -> updatedCanvas.setPixel(x, y, 0)
            EditorTool.FILL -> floodFill(updatedCanvas, x, y, editor.selectedColorArgb)
            EditorTool.EYEDROPPER -> Unit
        }

        _activeSkin.value = current.copy(
            canvas = updatedCanvas,
            bitmap = updatedCanvas.toBitmap(UVMapper.SKIN_SIZE),
            qualityReport = repository.validateCanvas(updatedCanvas.copy(), current.spec),
            isModified = true
        )
    }

    private fun floodFill(canvas: PixelCanvas, startX: Int, startY: Int, fillColor: Int) {
        val targetColor = canvas.getPixel(startX, startY)
        if (targetColor == fillColor) return
        val region = _editorState.value.selectedRegion
        val minX = region.x
        val maxX = (region.x + region.w - 1).coerceAtMost(63)
        val minY = region.y
        val maxY = (region.y + region.h - 1).coerceAtMost(63)

        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(startX to startY)
        val visited = HashSet<Int>()

        while (queue.isNotEmpty() && visited.size < 4096) {
            val (cx, cy) = queue.removeFirst()
            if (cx !in minX..maxX || cy !in minY..maxY) continue
            val key = cy * 64 + cx
            if (!visited.add(key)) continue
            if (canvas.getPixel(cx, cy) != targetColor) continue

            canvas.setPixel(cx, cy, fillColor)
            queue.add((cx + 1) to cy)
            queue.add((cx - 1) to cy)
            queue.add(cx to (cy + 1))
            queue.add(cx to (cy - 1))
        }
    }

    fun undoEdit() {
        val editor = _editorState.value
        val last = editor.undoStack.lastOrNull() ?: return
        val current = _activeSkin.value
        val currentPixels = current.canvas.pixels.copyOf()
        val restored = PixelCanvas(UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE, last.copyOf())

        _editorState.update {
            it.copy(
                undoStack = it.undoStack.dropLast(1),
                redoStack = (it.redoStack + currentPixels).takeLast(30)
            )
        }
        _activeSkin.value = current.copy(
            canvas = restored,
            bitmap = restored.toBitmap(UVMapper.SKIN_SIZE),
            qualityReport = repository.validateCanvas(restored.copy(), current.spec),
            isModified = true
        )
    }

    fun redoEdit() {
        val editor = _editorState.value
        val next = editor.redoStack.lastOrNull() ?: return
        val current = _activeSkin.value
        val currentPixels = current.canvas.pixels.copyOf()
        val restored = PixelCanvas(UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE, next.copyOf())

        _editorState.update {
            it.copy(
                undoStack = (it.undoStack + currentPixels).takeLast(30),
                redoStack = it.redoStack.dropLast(1)
            )
        }
        _activeSkin.value = current.copy(
            canvas = restored,
            bitmap = restored.toBitmap(UVMapper.SKIN_SIZE),
            qualityReport = repository.validateCanvas(restored.copy(), current.spec),
            isModified = true
        )
    }

    private fun resetEditorHistory() {
        _editorState.update {
            it.copy(undoStack = emptyList(), redoStack = emptyList())
        }
    }

    // Library Operations
    fun refreshLibrary() {
        viewModelScope.launch {
            _librarySkins.value = repository.loadLibrary()
        }
    }

    fun saveActiveSkinToLibrary() {
        viewModelScope.launch {
            val current = _activeSkin.value
            val saved = repository.saveToLibrary(
                existingId = current.savedId,
                name = current.name,
                spec = current.spec,
                canvas = current.canvas
            )
            _activeSkin.update { it.copy(savedId = saved.id, isModified = false) }
            refreshLibrary()
            _toastMessage.value = "Скин «${saved.name}» сохранён в библиотеку"
        }
    }

    fun openSavedSkin(savedSkin: SavedSkin, onLoaded: () -> Unit) {
        viewModelScope.launch {
            val canvas = repository.loadSkinCanvas(savedSkin)
            if (canvas == null) {
                _toastMessage.value = "Файл скина не найден"
                return@launch
            }
            val parsedSpec = when (val res = JsonValidator.parseAndValidate(
                rawJson = savedSkin.specJson,
                fallbackStyle = savedSkin.style,
                fallbackModel = savedSkin.modelType,
                fallbackOuterLayer = savedSkin.outerLayer,
                rawDescription = savedSkin.description
            )) {
                is ValidationResult.Valid -> res.spec
                is ValidationResult.Invalid -> LocalFallbackGenerator.generateFromDescription(
                    description = savedSkin.description.ifBlank { savedSkin.name },
                    style = savedSkin.style,
                    modelType = savedSkin.modelType,
                    outerLayer = savedSkin.outerLayer
                )
            }
            val effectiveSpec = parsedSpec.copy(
                modelType = savedSkin.modelType,
                outerLayer = savedSkin.outerLayer
            )
            val report = repository.validateCanvas(canvas, effectiveSpec)
            _activeSkin.value = ActiveSkinState(
                savedId = savedSkin.id,
                name = savedSkin.name,
                spec = effectiveSpec,
                canvas = canvas,
                bitmap = canvas.toBitmap(UVMapper.SKIN_SIZE),
                qualityReport = report,
                usedFallback = false,
                modelUsed = "library",
                isModified = false
            )
            resetEditorHistory()
            onLoaded()
        }
    }

    fun renameLibrarySkin(id: String, newName: String) {
        viewModelScope.launch {
            _librarySkins.value = repository.renameInLibrary(id, newName)
            if (_activeSkin.value.savedId == id) {
                _activeSkin.update { it.copy(name = newName.trim()) }
            }
            _toastMessage.value = "Скин переименован"
        }
    }

    fun deleteLibrarySkin(id: String) {
        viewModelScope.launch {
            _librarySkins.value = repository.deleteFromLibrary(id)
            if (_activeSkin.value.savedId == id) {
                _activeSkin.update { it.copy(savedId = null) }
            }
            _toastMessage.value = "Скин удалён из библиотеки"
        }
    }

    // Export Operations
    fun exportPngToDownloads(resolution: ExportResolution) {
        viewModelScope.launch {
            val current = _activeSkin.value
            val result = repository.savePngToDownloads(
                name = current.name,
                canvas = current.canvas,
                resolution = resolution,
                spec = current.spec
            )
            _lastExportResult.value = result
        }
    }

    fun exportMcpackToDownloads(resolution: ExportResolution) {
        viewModelScope.launch {
            val current = _activeSkin.value
            val result = repository.saveMcpackToDownloads(
                name = current.name,
                canvas = current.canvas,
                modelType = current.spec.modelType,
                resolution = resolution,
                spec = current.spec
            )
            _lastExportResult.value = result
        }
    }

    fun buildSharePngIntent(resolution: ExportResolution): Intent {
        val current = _activeSkin.value
        return repository.createSharePngIntent(current.name, current.canvas, resolution, current.spec)
    }

    fun buildShareMcpackIntent(resolution: ExportResolution): Intent {
        val current = _activeSkin.value
        return repository.createShareMcpackIntent(
            current.name,
            current.canvas,
            current.spec.modelType,
            resolution,
            current.spec
        )
    }

    // Settings Operations
    fun updateDefaultModel(model: SkinModelType) {
        viewModelScope.launch { repository.setDefaultModel(model) }
    }

    fun updateDefaultOuterLayer(enabled: Boolean) {
        viewModelScope.launch { repository.setDefaultOuterLayer(enabled) }
    }

    fun updateDefaultResolution(resolution: ExportResolution) {
        viewModelScope.launch { repository.setDefaultResolution(resolution) }
    }

    fun updateAutoRotate3D(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoRotate3D(enabled) }
    }

    fun updateAnimatePose3D(enabled: Boolean) {
        viewModelScope.launch { repository.setAnimatePose3D(enabled) }
    }

    fun clearExportCache() {
        repository.clearExportCache()
        _toastMessage.value = "Временный кэш экспорта очищен"
    }
}
