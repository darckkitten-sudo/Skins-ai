package com.example.texture

import com.example.model.SkinSpecification

object LayerRenderer {

    fun renderHeadBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        HeadLayerRenderer.renderHeadBase(canvas, spec, palette)
    }

    fun renderHeadOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        HeadLayerRenderer.renderHeadOuter(canvas, spec, palette)
    }

    fun renderTorsoBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderTorsoBase(canvas, spec, palette)
    }

    fun renderTorsoOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderTorsoOuter(canvas, spec, palette)
    }

    fun renderArmsBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderArmsBase(canvas, spec, palette)
    }

    fun renderArmsOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderArmsOuter(canvas, spec, palette)
    }

    fun renderLegsBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderLegsBase(canvas, spec, palette)
    }

    fun renderLegsOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        OutfitLayerRenderer.renderLegsOuter(canvas, spec, palette)
    }
}
