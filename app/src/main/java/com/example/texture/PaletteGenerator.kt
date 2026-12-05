package com.example.texture

import com.example.model.ClothingPattern
import com.example.model.HairStyleType
import com.example.model.SkinSpecification
import com.example.utils.ColorUtils

data class ColorRamp(
    val highlight: Int,
    val softHighlight: Int,
    val base: Int,
    val midShadow: Int,
    val deepShadow: Int
)

data class SkinPalette(
    val skin: ColorRamp,
    val skinBlush: Int,
    val hairPrimary: ColorRamp,
    val hairSecondary: ColorRamp,
    val eyeIris: ColorRamp,
    val eyeSclera: Int,
    val eyeHighlight: Int,
    val top: ColorRamp,
    val secondaryTrim: ColorRamp,
    val bottom: ColorRamp,
    val accent: ColorRamp,
    val shoes: ColorRamp,
    val beltMetal: ColorRamp
)

object PaletteGenerator {

    fun fromSpec(spec: SkinSpecification): SkinPalette {
        val skinBase = ColorUtils.parseArgb(spec.skinToneHex)
        val hairBase = ColorUtils.parseArgb(spec.hair.colorHex)
        val hairSecBase = ColorUtils.parseArgb(spec.hair.secondaryColorHex ?: spec.hair.colorHex)
        val eyeBase = ColorUtils.parseArgb(spec.eyes.colorHex)
        val topBase = ColorUtils.parseArgb(spec.clothing.topColorHex)
        val bottomBase = ColorUtils.parseArgb(spec.clothing.bottomColorHex)
        val accentBase = ColorUtils.parseArgb(spec.clothing.accentColorHex)
        val shoesBase = ColorUtils.parseArgb(spec.clothing.shoesColorHex)

        val blush = ColorUtils.blend(skinBase, ColorUtils.argb(255, 240, 115, 138), 0.30f)
        val sclera = ColorUtils.argb(255, 245, 249, 255)
        val eyeHighlight = ColorUtils.argb(255, 255, 255, 255)
        val metalBase = if (ColorUtils.luminance(accentBase) > 0.55f) {
            accentBase
        } else {
            ColorUtils.argb(255, 212, 226, 255)
        }
        val trimBase = ColorUtils.blend(topBase, accentBase, 0.35f)

        return SkinPalette(
            skin = buildRamp(skinBase),
            skinBlush = blush,
            hairPrimary = buildRamp(hairBase),
            hairSecondary = buildRamp(hairSecBase),
            eyeIris = buildRamp(eyeBase),
            eyeSclera = sclera,
            eyeHighlight = eyeHighlight,
            top = buildRamp(topBase),
            secondaryTrim = buildRamp(trimBase),
            bottom = buildRamp(bottomBase),
            accent = buildRamp(accentBase),
            shoes = buildRamp(shoesBase),
            beltMetal = buildRamp(metalBase)
        )
    }

    fun buildRamp(baseArgb: Int): ColorRamp {
        val highlight = ColorUtils.shiftHueSlightly(baseArgb, towardsCoolShadow = false)
        val softHighlight = ColorUtils.blend(baseArgb, highlight, 0.52f)
        val midShadow = ColorUtils.adjustBrightness(baseArgb, 0.84f)
        val deepShadow = ColorUtils.shiftHueSlightly(baseArgb, towardsCoolShadow = true)
        return ColorRamp(
            highlight = highlight,
            softHighlight = softHighlight,
            base = baseArgb,
            midShadow = midShadow,
            deepShadow = deepShadow
        )
    }

    /**
     * Generates a visually coherent alternative variant of an existing SkinSpecification
     * without random noise, shifting palette harmony, clothing pattern, and hair silhouette.
     */
    fun createAlternativeVariant(spec: SkinSpecification, nextSeed: Int): SkinSpecification {
        val shiftPalette = listOf(
            "#00E5FF" to "#152142",
            "#347FFF" to "#1C1838",
            "#FF4567" to "#1F1629",
            "#1DE9B6" to "#10282C",
            "#8A5CFF" to "#1B1536",
            "#FFC857" to "#291E16"
        )
        val (newAccent, altTop) = shiftPalette[nextSeed % shiftPalette.size]
        val patterns = ClothingPattern.entries
        val nextPattern = patterns[(spec.clothing.pattern.ordinal + 1 + nextSeed) % patterns.size]

        val hairVariants = listOf(
            spec.hair.style,
            HairStyleType.SIDE_SWEPT,
            HairStyleType.SPIKY,
            HairStyleType.LONG,
            HairStyleType.SPLIT_TONE,
            HairStyleType.BRAID
        )
        val nextHairStyle = hairVariants[nextSeed % hairVariants.size]
        val nextSecondaryHair = if (nextHairStyle == HairStyleType.SPLIT_TONE && spec.hair.secondaryColorHex == null) {
            newAccent
        } else {
            spec.hair.secondaryColorHex
        }

        val blendedTop = ColorUtils.toHex(
            ColorUtils.blend(
                ColorUtils.parseArgb(spec.clothing.topColorHex),
                ColorUtils.parseArgb(altTop),
                0.55f
            )
        )

        return spec.copy(
            hair = spec.hair.copy(
                style = nextHairStyle,
                secondaryColorHex = nextSecondaryHair
            ),
            clothing = spec.clothing.copy(
                topColorHex = blendedTop,
                accentColorHex = newAccent,
                pattern = nextPattern,
                hasZipper = nextSeed % 2 == 0
            ),
            palette = listOf(
                spec.hair.colorHex,
                blendedTop,
                newAccent,
                spec.clothing.bottomColorHex,
                spec.clothing.shoesColorHex
            ).distinct(),
            variantSeed = nextSeed
        )
    }
}
