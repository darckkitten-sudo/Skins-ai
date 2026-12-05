package com.example.texture

import com.example.model.EyeStyleType
import com.example.model.FacialDetail
import com.example.model.GenderPresentation
import com.example.model.HairStyleType
import com.example.model.SkinSpecification
import com.example.model.SkinStyle
import com.example.utils.ColorUtils

object HeadLayerRenderer {

    fun renderHeadBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val map = UVMapper.HEAD
        val skin = palette.skin

        for (rect in map.allFaces()) {
            for (ly in 0 until rect.height) {
                for (lx in 0 until rect.width) {
                    val c = when {
                        ly == rect.height - 1 -> skin.midShadow
                        lx == 0 || lx == rect.width - 1 -> skin.midShadow
                        ly == 0 -> skin.softHighlight
                        else -> skin.base
                    }
                    canvas.setLocalPixel(rect, lx, ly, c)
                }
            }
        }

        val front = map.front
        // Forehead warm light, chin shadow, jawline bevel
        canvas.fillLocalRect(front, 1, 1, 6, 1, skin.softHighlight)
        canvas.fillLocalRect(front, 2, 7, 4, 1, skin.midShadow)
        canvas.setLocalPixel(front, 0, 7, skin.deepShadow)
        canvas.setLocalPixel(front, 7, 7, skin.deepShadow)

        // Subtle nose shading
        canvas.setLocalPixel(front, 3, 5, skin.softHighlight)
        canvas.setLocalPixel(front, 4, 5, skin.midShadow)

        // Cheek blush for anime, cute, or feminine styles
        if (spec.style == SkinStyle.ANIME || spec.style == SkinStyle.CUTE || spec.genderPresentation == GenderPresentation.FEMININE) {
            canvas.setLocalPixel(front, 1, 6, palette.skinBlush)
            canvas.setLocalPixel(front, 6, 6, palette.skinBlush)
        }

        // Facial details (freckles, scar, cyber/magic mark)
        when (spec.facialDetail) {
            FacialDetail.FRECKLES -> {
                canvas.setLocalPixel(front, 1, 6, skin.midShadow)
                canvas.setLocalPixel(front, 2, 5, skin.midShadow)
                canvas.setLocalPixel(front, 5, 5, skin.midShadow)
                canvas.setLocalPixel(front, 6, 6, skin.midShadow)
            }
            FacialDetail.SCAR -> {
                val scarColor = ColorUtils.blend(skin.deepShadow, ColorUtils.argb(255, 190, 85, 95), 0.35f)
                canvas.setLocalPixel(front, 2, 3, scarColor)
                canvas.setLocalPixel(front, 1, 5, scarColor)
                canvas.setLocalPixel(front, 1, 6, scarColor)
            }
            FacialDetail.MARK -> {
                canvas.setLocalPixel(front, 1, 6, palette.accent.base)
                canvas.setLocalPixel(front, 6, 6, palette.accent.base)
            }
            FacialDetail.NONE -> Unit
        }

        renderEyes(canvas, front, spec, palette)
        renderBaseHair(canvas, map, spec, palette)
    }

    private fun renderEyes(
        canvas: PixelCanvas,
        front: UvRect,
        spec: SkinSpecification,
        palette: SkinPalette
    ) {
        val iris = palette.eyeIris
        val sclera = palette.eyeSclera
        val specDot = palette.eyeHighlight
        val lash = ColorUtils.adjustBrightness(palette.hairPrimary.deepShadow, 0.68f)

        // Eyebrow / upper lash at y=3
        canvas.setLocalPixel(front, 1, 3, lash)
        canvas.setLocalPixel(front, 2, 3, lash)
        canvas.setLocalPixel(front, 5, 3, lash)
        canvas.setLocalPixel(front, 6, 3, lash)

        when (spec.eyes.eyeType) {
            EyeStyleType.ANIME_SPARKLE -> {
                // Left eye
                canvas.setLocalPixel(front, 1, 4, iris.deepShadow)
                canvas.setLocalPixel(front, 2, 4, specDot)
                canvas.setLocalPixel(front, 1, 5, sclera)
                canvas.setLocalPixel(front, 2, 5, iris.highlight)
                // Right eye
                canvas.setLocalPixel(front, 5, 4, specDot)
                canvas.setLocalPixel(front, 6, 4, iris.deepShadow)
                canvas.setLocalPixel(front, 5, 5, iris.highlight)
                canvas.setLocalPixel(front, 6, 5, sclera)
            }
            EyeStyleType.CYBER_GLOW -> {
                canvas.setLocalPixel(front, 1, 4, lash)
                canvas.setLocalPixel(front, 2, 4, iris.highlight)
                canvas.setLocalPixel(front, 5, 4, iris.highlight)
                canvas.setLocalPixel(front, 6, 4, lash)
                canvas.setLocalPixel(front, 1, 5, iris.base)
                canvas.setLocalPixel(front, 2, 5, specDot)
                canvas.setLocalPixel(front, 5, 5, specDot)
                canvas.setLocalPixel(front, 6, 5, iris.base)
            }
            EyeStyleType.SHARP_CAT -> {
                canvas.setLocalPixel(front, 1, 4, lash)
                canvas.setLocalPixel(front, 2, 4, iris.highlight)
                canvas.setLocalPixel(front, 1, 5, iris.base)
                canvas.setLocalPixel(front, 2, 5, specDot)
                canvas.setLocalPixel(front, 5, 4, iris.highlight)
                canvas.setLocalPixel(front, 6, 4, lash)
                canvas.setLocalPixel(front, 5, 5, specDot)
                canvas.setLocalPixel(front, 6, 5, iris.base)
            }
            EyeStyleType.MYSTIC -> {
                canvas.setLocalPixel(front, 1, 4, iris.deepShadow)
                canvas.setLocalPixel(front, 2, 4, iris.highlight)
                canvas.setLocalPixel(front, 5, 4, iris.highlight)
                canvas.setLocalPixel(front, 6, 4, iris.deepShadow)
                canvas.setLocalPixel(front, 2, 5, specDot)
                canvas.setLocalPixel(front, 5, 5, specDot)
            }
            EyeStyleType.MINIMAL -> {
                canvas.setLocalPixel(front, 1, 4, iris.deepShadow)
                canvas.setLocalPixel(front, 2, 4, iris.base)
                canvas.setLocalPixel(front, 5, 4, iris.base)
                canvas.setLocalPixel(front, 6, 4, iris.deepShadow)
            }
            EyeStyleType.CLASSIC -> {
                canvas.setLocalPixel(front, 1, 4, sclera)
                canvas.setLocalPixel(front, 2, 4, iris.base)
                canvas.setLocalPixel(front, 5, 4, iris.base)
                canvas.setLocalPixel(front, 6, 4, sclera)
                canvas.setLocalPixel(front, 2, 5, iris.midShadow)
                canvas.setLocalPixel(front, 5, 5, iris.midShadow)
            }
        }
    }

    private fun renderBaseHair(
        canvas: PixelCanvas,
        map: PartUvMap,
        spec: SkinSpecification,
        palette: SkinPalette
    ) {
        val isSplit = spec.hair.style == HairStyleType.SPLIT_TONE || spec.hair.secondaryColorHex != null
        val seedOffset = spec.variantSeed % 3

        fun rampFor(xNorm: Int, totalW: Int): ColorRamp =
            if (isSplit && xNorm >= totalW / 2) palette.hairSecondary else palette.hairPrimary

        fun strandShade(ramp: ColorRamp, x: Int, y: Int, isTop: Boolean = false): Int {
            return when {
                isTop && (x in 2..5 && y in 2..5) -> ramp.softHighlight
                spec.hair.style == HairStyleType.CURLY && ((x + y + seedOffset) % 3 == 0) -> ramp.softHighlight
                y == 0 -> ramp.highlight
                (x + y + seedOffset) % 4 == 0 -> ramp.midShadow
                y >= 6 -> ramp.deepShadow
                else -> ramp.base
            }
        }

        // Mohawk shaves sides on top/back
        if (spec.hair.style == HairStyleType.MOHAWK) {
            for (ly in 0 until 8) {
                for (lx in 2..5) {
                    val ramp = rampFor(lx, 8)
                    canvas.setLocalPixel(map.top, lx, ly, if (lx in 3..4) ramp.highlight else ramp.midShadow)
                    canvas.setLocalPixel(map.back, lx, ly, ramp.base)
                }
            }
            for (ly in 0..2) {
                for (lx in 3..4) {
                    canvas.setLocalPixel(map.front, lx, ly, palette.hairPrimary.highlight)
                }
            }
            return
        }

        // Top (8x8)
        for (ly in 0 until 8) {
            for (lx in 0 until 8) {
                val ramp = rampFor(lx, 8)
                canvas.setLocalPixel(map.top, lx, ly, strandShade(ramp, lx, ly, isTop = true))
            }
        }

        // Back (8x8)
        val backHeight = when (spec.hair.style) {
            HairStyleType.LONG, HairStyleType.TWINTAILS, HairStyleType.BRAID -> 8
            HairStyleType.BOB, HairStyleType.CURLY -> 7
            HairStyleType.HOODED -> 8
            else -> 6
        }
        for (ly in 0 until backHeight) {
            for (lx in 0 until 8) {
                val ramp = rampFor(lx, 8)
                val c = if (spec.hair.style == HairStyleType.BRAID && lx in 3..4) {
                    if ((ly + lx) % 2 == 0) ramp.highlight else ramp.deepShadow
                } else {
                    strandShade(ramp, lx, ly)
                }
                canvas.setLocalPixel(map.back, lx, ly, c)
            }
        }
        if (backHeight < 8) {
            for (lx in 1..6) {
                canvas.setLocalPixel(map.back, lx, backHeight, palette.hairPrimary.deepShadow)
            }
        }

        // Sides
        val sideDrop = when (spec.hair.style) {
            HairStyleType.LONG, HairStyleType.TWINTAILS, HairStyleType.BOB, HairStyleType.CURLY -> 7
            HairStyleType.HOODED -> 8
            else -> 4
        }
        for (ly in 0 until 8) {
            for (lx in 0 until 8) {
                val drawRight = ly < 3 || (lx >= 4 && ly < sideDrop) || (lx == 7 && ly < 6)
                if (drawRight) {
                    canvas.setLocalPixel(map.right, lx, ly, strandShade(palette.hairPrimary, lx, ly))
                }
                val drawLeft = ly < 3 || (lx <= 3 && ly < sideDrop) || (lx == 0 && ly < 6)
                if (drawLeft) {
                    val ramp = if (isSplit) palette.hairSecondary else palette.hairPrimary
                    canvas.setLocalPixel(map.left, lx, ly, strandShade(ramp, lx, ly))
                }
            }
        }

        // Front bangs
        for (lx in 0 until 8) {
            val bangDepth = when (spec.hair.style) {
                HairStyleType.SPIKY -> if ((lx + seedOffset) % 2 == 0) 3 else 2
                HairStyleType.SIDE_SWEPT -> (1 + (lx / 2)).coerceAtMost(4)
                HairStyleType.LONG, HairStyleType.BOB -> if (lx == 0 || lx == 7) 6 else if (lx == 3 || lx == 4) 3 else 2
                HairStyleType.HOODED -> if (lx == 0 || lx == 7) 7 else 2
                else -> if (lx == 0 || lx == 7) 4 else 2
            }
            for (ly in 0 until bangDepth) {
                canvas.setLocalPixel(map.front, lx, ly, strandShade(rampFor(lx, 8), lx, ly))
            }
        }
    }

    fun renderHeadOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val hat = UVMapper.HAT
        hat.allFaces().forEach { canvas.clearRect(it) }
        if (!spec.outerLayer) return

        val isSplit = spec.hair.style == HairStyleType.SPLIT_TONE || spec.hair.secondaryColorHex != null
        val acc = spec.accessories.map { it.lowercase() }
        val flipSide = spec.variantSeed % 2 == 1

        if (spec.hair.style == HairStyleType.HOODED) {
            // Hood rim on outer head layer
            val hood = palette.top
            for (lx in 0 until 8) {
                canvas.setLocalPixel(hat.front, lx, 0, hood.highlight)
                canvas.setLocalPixel(hat.top, lx, 0, hood.highlight)
                canvas.setLocalPixel(hat.top, lx, 7, hood.midShadow)
            }
            for (ly in 0 until 8) {
                canvas.setLocalPixel(hat.front, 0, ly, hood.base)
                canvas.setLocalPixel(hat.front, 7, ly, hood.base)
                for (lx in 0 until 8) {
                    canvas.setLocalPixel(hat.back, lx, ly, if (ly == 0) hood.highlight else hood.base)
                }
            }
        } else if (spec.hair.style == HairStyleType.MOHAWK) {
            for (lx in 3..4) {
                canvas.setLocalPixel(hat.front, lx, 0, palette.hairPrimary.highlight)
                canvas.setLocalPixel(hat.front, lx, 1, palette.accent.base)
                for (ly in 0 until 8) {
                    canvas.setLocalPixel(hat.top, lx, ly, palette.hairPrimary.highlight)
                }
            }
        } else {
            // Layered 3D bangs & side strands
            for (lx in 0 until 8) {
                val ramp = if (isSplit && lx >= 4) palette.hairSecondary else palette.hairPrimary
                if (lx == 0 || lx == 7) {
                    val len = if (spec.hair.style == HairStyleType.LONG || spec.hair.style == HairStyleType.TWINTAILS) 7 else 5
                    for (ly in 0 until len) {
                        canvas.setLocalPixel(hat.front, lx, ly, if (ly == 0) ramp.highlight else ramp.midShadow)
                    }
                } else if (spec.hair.style == HairStyleType.SIDE_SWEPT) {
                    val depth = if (flipSide) (8 - lx) / 3 else (lx + 1) / 3
                    for (ly in 0..depth) {
                        canvas.setLocalPixel(hat.front, lx, ly, if (ly == 0) ramp.highlight else ramp.base)
                    }
                } else if (lx in 2..5) {
                    canvas.setLocalPixel(hat.front, lx, 0, ramp.highlight)
                    if (lx == 3 || lx == 4) {
                        canvas.setLocalPixel(hat.front, lx, 1, ramp.base)
                        canvas.setLocalPixel(hat.front, lx, 2, ramp.midShadow)
                    }
                } else {
                    canvas.setLocalPixel(hat.front, lx, 0, ramp.base)
                    canvas.setLocalPixel(hat.front, lx, 1, ramp.midShadow)
                }
            }

            // Side locks
            for (ly in 0..5) {
                canvas.setLocalPixel(hat.right, 6, ly, palette.hairPrimary.base)
                canvas.setLocalPixel(hat.right, 7, ly, palette.hairPrimary.highlight)
                val leftRamp = if (isSplit) palette.hairSecondary else palette.hairPrimary
                canvas.setLocalPixel(hat.left, 0, ly, leftRamp.highlight)
                canvas.setLocalPixel(hat.left, 1, ly, leftRamp.base)
            }

            if (spec.hair.style == HairStyleType.TWINTAILS) {
                for (ly in 2..7) {
                    canvas.setLocalPixel(hat.right, 2, ly, palette.hairPrimary.base)
                    canvas.setLocalPixel(hat.right, 3, ly, palette.hairPrimary.deepShadow)
                    val leftRamp = if (isSplit) palette.hairSecondary else palette.hairPrimary
                    canvas.setLocalPixel(hat.left, 4, ly, leftRamp.base)
                    canvas.setLocalPixel(hat.left, 5, ly, leftRamp.deepShadow)
                }
            } else if (spec.hair.style == HairStyleType.PONYTAIL || spec.hair.style == HairStyleType.BRAID) {
                for (ly in 2..7) {
                    canvas.setLocalPixel(hat.back, 3, ly, palette.hairPrimary.highlight)
                    canvas.setLocalPixel(hat.back, 4, ly, palette.hairPrimary.midShadow)
                }
                canvas.setLocalPixel(hat.back, 3, 2, palette.accent.base)
                canvas.setLocalPixel(hat.back, 4, 2, palette.accent.base)
            }

            for (lx in 1..6) {
                val ramp = if (isSplit && lx >= 4) palette.hairSecondary else palette.hairPrimary
                canvas.setLocalPixel(hat.back, lx, 0, ramp.highlight)
                canvas.setLocalPixel(hat.back, lx, 1, ramp.base)
                canvas.setLocalPixel(hat.top, lx, if (flipSide) 3 else 2, ramp.highlight)
            }
        }

        renderHeadAccessories(canvas, hat, spec, palette, acc, flipSide)
    }

    private fun renderHeadAccessories(
        canvas: PixelCanvas,
        hat: PartUvMap,
        spec: SkinSpecification,
        palette: SkinPalette,
        acc: List<String>,
        flipSide: Boolean
    ) {
        if (acc.any { "hair_clip" in it || "закол" in it || "clip" in it || "бант" in it }) {
            val clipX = if (flipSide) 5 else 1
            canvas.setLocalPixel(hat.front, clipX, 2, palette.accent.highlight)
            canvas.setLocalPixel(hat.front, clipX + 1, 2, palette.accent.base)
            canvas.setLocalPixel(if (flipSide) hat.left else hat.right, if (flipSide) 1 else 6, 2, palette.accent.base)
        }

        if (acc.any { "bandana" in it || "бандан" in it || "повяз" in it }) {
            for (lx in 0..7) {
                canvas.setLocalPixel(hat.front, lx, 1, palette.accent.base)
                canvas.setLocalPixel(hat.back, lx, 1, palette.accent.midShadow)
                canvas.setLocalPixel(hat.left, lx, 1, palette.accent.base)
                canvas.setLocalPixel(hat.right, lx, 1, palette.accent.base)
            }
        }

        if (acc.any { "visor" in it || "визор" in it }) {
            for (lx in 1..6) {
                canvas.setLocalPixel(hat.front, lx, 4, palette.accent.highlight)
                canvas.setLocalPixel(hat.front, lx, 3, ColorUtils.argb(190, 20, 40, 80))
            }
            canvas.setLocalPixel(hat.right, 7, 4, palette.accent.base)
            canvas.setLocalPixel(hat.left, 0, 4, palette.accent.base)
        } else if (acc.any { "glasses" in it || "очк" in it }) {
            val frame = palette.beltMetal.deepShadow
            val lens = ColorUtils.argb(185, 96, 198, 255)
            for (lx in 1..2) {
                canvas.setLocalPixel(hat.front, lx, 4, lens)
                canvas.setLocalPixel(hat.front, lx, 3, frame)
            }
            canvas.setLocalPixel(hat.front, 3, 4, frame)
            canvas.setLocalPixel(hat.front, 4, 4, frame)
            for (lx in 5..6) {
                canvas.setLocalPixel(hat.front, lx, 4, lens)
                canvas.setLocalPixel(hat.front, lx, 3, frame)
            }
        }

        if (acc.any { "headphones" in it || "науш" in it }) {
            val band = palette.accent.base
            for (lx in 0..7) canvas.setLocalPixel(hat.top, lx, 4, band)
            for (ly in 3..5) {
                for (lx in 3..5) {
                    val col = if (lx == 4 && ly == 4) palette.accent.highlight else palette.top.deepShadow
                    canvas.setLocalPixel(hat.right, lx, ly, col)
                    canvas.setLocalPixel(hat.left, lx, ly, col)
                }
            }
        }

        if (acc.any { "crown" in it || "корон" in it || "тиар" in it }) {
            val gold = ColorUtils.argb(255, 255, 212, 68)
            val goldShade = ColorUtils.argb(255, 214, 158, 32)
            val gem = palette.accent.highlight
            for (lx in 1..6) {
                canvas.setLocalPixel(hat.front, lx, 1, gold)
                if (lx % 2 == 1) canvas.setLocalPixel(hat.front, lx, 0, gold)
            }
            canvas.setLocalPixel(hat.right, 7, 1, goldShade)
            canvas.setLocalPixel(hat.left, 0, 1, goldShade)
            canvas.setLocalPixel(hat.front, 3, 1, gem)
            canvas.setLocalPixel(hat.front, 4, 1, gem)
        }

        if (acc.any { "cat_ears" in it || "ушк" in it || "cat" in it || "неко" in it }) {
            val ear = palette.hairPrimary.deepShadow
            val innerEar = palette.accent.highlight
            canvas.setLocalPixel(hat.front, 1, 0, ear)
            canvas.setLocalPixel(hat.front, 2, 0, innerEar)
            canvas.setLocalPixel(hat.front, 5, 0, innerEar)
            canvas.setLocalPixel(hat.front, 6, 0, ear)
            canvas.setLocalPixel(hat.top, 1, 6, ear)
            canvas.setLocalPixel(hat.top, 6, 6, ear)
        }

        if (acc.any { "horns" in it || "рог" in it }) {
            val horn = palette.accent.base
            canvas.setLocalPixel(hat.front, 0, 0, horn)
            canvas.setLocalPixel(hat.front, 1, 0, palette.accent.highlight)
            canvas.setLocalPixel(hat.front, 6, 0, palette.accent.highlight)
            canvas.setLocalPixel(hat.front, 7, 0, horn)
        }

        if (acc.any { "halo" in it || "нимб" in it }) {
            val glow = palette.accent.highlight
            for (lx in 2..5) {
                canvas.setLocalPixel(hat.top, lx, 1, glow)
                canvas.setLocalPixel(hat.top, lx, 6, glow)
            }
            for (ly in 2..5) {
                canvas.setLocalPixel(hat.top, 1, ly, glow)
                canvas.setLocalPixel(hat.top, 6, ly, glow)
            }
        }
    }
}
