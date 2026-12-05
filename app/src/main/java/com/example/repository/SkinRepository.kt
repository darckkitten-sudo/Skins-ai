package com.example.repository

import android.content.Context
import android.content.Intent
import com.example.ai.AiAnalysisResult
import com.example.ai.GeminiAnalyzer
import com.example.ai.JsonValidator
import com.example.ai.LocalFallbackGenerator
import com.example.export.ExportResult
import com.example.export.FileManager
import com.example.model.ExportResolution
import com.example.model.SavedSkin
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.model.SkinStyle
import com.example.storage.AppSettings
import com.example.storage.SettingsStorage
import com.example.storage.SkinLibraryStorage
import com.example.texture.PaletteGenerator
import com.example.texture.PixelCanvas
import com.example.texture.SkinQualityReport
import com.example.texture.SkinQualityValidator
import com.example.texture.SkinTextureEngine
import com.example.texture.TextureGenerationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

data class GeneratedSkinPackage(
    val spec: SkinSpecification,
    val specJson: String,
    val canvas: PixelCanvas,
    val qualityReport: SkinQualityReport,
    val usedFallback: Boolean,
    val modelUsed: String
)

class SkinRepository(
    context: Context,
    private val geminiAnalyzer: GeminiAnalyzer = GeminiAnalyzer(),
    private val textureEngine: SkinTextureEngine = SkinTextureEngine(),
    private val libraryStorage: SkinLibraryStorage = SkinLibraryStorage(context),
    private val settingsStorage: SettingsStorage = SettingsStorage(context),
    private val fileManager: FileManager = FileManager(context)
) {
    val settingsFlow: Flow<AppSettings> = settingsStorage.settingsFlow

    suspend fun generateWithAi(
        description: String,
        style: SkinStyle,
        modelType: SkinModelType,
        outerLayer: Boolean,
        preferredAccentHex: String?,
        variantSeed: Int = 0,
        onStreamProgress: (Int) -> Unit
    ): Result<GeneratedSkinPackage> {
        return when (val result = geminiAnalyzer.analyzeDescription(
            description = description,
            style = style,
            modelType = modelType,
            outerLayer = outerLayer,
            preferredAccentHex = preferredAccentHex,
            variantSeed = variantSeed,
            onChunkProgress = onStreamProgress
        )) {
            is AiAnalysisResult.Success -> {
                val rendered = withContext(Dispatchers.Default) {
                    textureEngine.generateWithReport(result.spec)
                }
                Result.success(
                    GeneratedSkinPackage(
                        spec = result.spec,
                        specJson = result.rawJson,
                        canvas = rendered.canvas,
                        qualityReport = rendered.qualityReport,
                        usedFallback = false,
                        modelUsed = result.modelUsed
                    )
                )
            }
            is AiAnalysisResult.Error -> {
                Result.failure(IllegalStateException(result.userMessageRu))
            }
        }
    }

    suspend fun generateLocalFallback(
        description: String,
        style: SkinStyle,
        modelType: SkinModelType,
        outerLayer: Boolean,
        preferredAccentHex: String? = null,
        variantSeed: Int = 0
    ): GeneratedSkinPackage = withContext(Dispatchers.Default) {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = description,
            style = style,
            modelType = modelType,
            outerLayer = outerLayer,
            preferredAccentHex = preferredAccentHex,
            variantSeed = variantSeed
        )
        val rendered = textureEngine.generateWithReport(spec)
        GeneratedSkinPackage(
            spec = spec,
            specJson = JsonValidator.toJson(spec),
            canvas = rendered.canvas,
            qualityReport = rendered.qualityReport,
            usedFallback = true,
            modelUsed = "local-template"
        )
    }

    suspend fun generateAlternativeVariant(
        baseSpec: SkinSpecification,
        nextSeed: Int
    ): GeneratedSkinPackage = withContext(Dispatchers.Default) {
        val variantSpec = PaletteGenerator.createAlternativeVariant(baseSpec, nextSeed)
        val rendered = textureEngine.generateWithReport(variantSpec)
        GeneratedSkinPackage(
            spec = variantSpec,
            specJson = JsonValidator.toJson(variantSpec),
            canvas = rendered.canvas,
            qualityReport = rendered.qualityReport,
            usedFallback = true,
            modelUsed = "variant-#$nextSeed"
        )
    }

    fun regenerateTexture(spec: SkinSpecification): PixelCanvas =
        textureEngine.generatePixelCanvas(spec)

    fun regenerateTextureWithReport(spec: SkinSpecification): TextureGenerationResult =
        textureEngine.generateWithReport(spec)

    fun validateCanvas(canvas: PixelCanvas, spec: SkinSpecification): SkinQualityReport =
        SkinQualityValidator.validateAndFix(canvas, spec)

    suspend fun loadLibrary(): List<SavedSkin> = withContext(Dispatchers.IO) {
        libraryStorage.getAllSkins()
    }

    suspend fun saveToLibrary(
        existingId: String?,
        name: String,
        spec: SkinSpecification,
        canvas: PixelCanvas
    ): SavedSkin = withContext(Dispatchers.IO) {
        libraryStorage.saveSkin(
            existingId = existingId,
            name = name,
            modelType = spec.modelType,
            style = spec.style,
            outerLayer = spec.outerLayer,
            description = spec.rawDescription,
            specJson = JsonValidator.toJson(spec),
            canvas = canvas
        )
    }

    suspend fun renameInLibrary(id: String, newName: String): List<SavedSkin> = withContext(Dispatchers.IO) {
        libraryStorage.renameSkin(id, newName)
    }

    suspend fun deleteFromLibrary(id: String): List<SavedSkin> = withContext(Dispatchers.IO) {
        libraryStorage.deleteSkin(id)
    }

    suspend fun loadSkinCanvas(savedSkin: SavedSkin): PixelCanvas? = withContext(Dispatchers.IO) {
        libraryStorage.loadSkinCanvas(savedSkin)
    }

    suspend fun savePngToDownloads(
        name: String,
        canvas: PixelCanvas,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): ExportResult = withContext(Dispatchers.IO) {
        fileManager.savePngToDownloads(name, canvas, resolution, spec)
    }

    suspend fun saveMcpackToDownloads(
        name: String,
        canvas: PixelCanvas,
        modelType: SkinModelType,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): ExportResult = withContext(Dispatchers.IO) {
        fileManager.saveMcpackToDownloads(name, canvas, modelType, resolution, spec)
    }

    fun createSharePngIntent(
        name: String,
        canvas: PixelCanvas,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): Intent = fileManager.createSharePngIntent(name, canvas, resolution, spec)

    fun createShareMcpackIntent(
        name: String,
        canvas: PixelCanvas,
        modelType: SkinModelType,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): Intent = fileManager.createShareMcpackIntent(name, canvas, modelType, resolution, spec)

    suspend fun setDefaultModel(model: SkinModelType) = settingsStorage.setDefaultModel(model)
    suspend fun setDefaultOuterLayer(enabled: Boolean) = settingsStorage.setDefaultOuterLayer(enabled)
    suspend fun setDefaultResolution(res: ExportResolution) = settingsStorage.setDefaultResolution(res)
    suspend fun setAutoRotate3D(enabled: Boolean) = settingsStorage.setAutoRotate3D(enabled)
    suspend fun setAnimatePose3D(enabled: Boolean) = settingsStorage.setAnimatePose3D(enabled)
    fun clearExportCache() = fileManager.clearExportCache()
}
