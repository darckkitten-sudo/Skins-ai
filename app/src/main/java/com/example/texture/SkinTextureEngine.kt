package com.example.texture

import android.graphics.Bitmap
import com.example.model.ExportResolution
import com.example.model.SkinSpecification

data class TextureGenerationResult(
    val canvas: PixelCanvas,
    val qualityReport: SkinQualityReport
)

class SkinTextureEngine {

    fun generateWithReport(spec: SkinSpecification): TextureGenerationResult {
        val canvas = PixelCanvas(UVMapper.SKIN_SIZE, UVMapper.SKIN_SIZE)
        val palette = PaletteGenerator.fromSpec(spec)

        // Base Layers
        LayerRenderer.renderHeadBase(canvas, spec, palette)
        LayerRenderer.renderTorsoBase(canvas, spec, palette)
        LayerRenderer.renderArmsBase(canvas, spec, palette)
        LayerRenderer.renderLegsBase(canvas, spec, palette)

        // Outer Layers (transparent where unused)
        LayerRenderer.renderHeadOuter(canvas, spec, palette)
        LayerRenderer.renderTorsoOuter(canvas, spec, palette)
        LayerRenderer.renderArmsOuter(canvas, spec, palette)
        LayerRenderer.renderLegsOuter(canvas, spec, palette)

        val report = SkinQualityValidator.validateAndFix(canvas, spec)
        return TextureGenerationResult(canvas = canvas, qualityReport = report)
    }

    fun generatePixelCanvas(spec: SkinSpecification): PixelCanvas {
        return generateWithReport(spec).canvas
    }

    fun generateBitmap(
        spec: SkinSpecification,
        resolution: ExportResolution = ExportResolution.RES_64
    ): Bitmap {
        val canvas = generatePixelCanvas(spec)
        return canvas.toBitmap(resolution.size)
    }
}
