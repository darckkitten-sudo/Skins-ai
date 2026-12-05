package com.example.texture

import com.example.model.ClothingPattern
import com.example.model.ClothingTopType
import com.example.model.ShoesStyle
import com.example.model.SkinSpecification

object OutfitLayerRenderer {

    fun renderTorsoBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val torso = UVMapper.TORSO
        val top = palette.top
        val accent = palette.accent
        val trim = palette.secondaryTrim

        for (rect in torso.allFaces()) {
            for (ly in 0 until rect.height) {
                for (lx in 0 until rect.width) {
                    val c = computeGarmentPixel(
                        rect = rect,
                        lx = lx,
                        ly = ly,
                        ramp = top,
                        trim = trim,
                        accent = accent,
                        pattern = spec.clothing.pattern,
                        seed = spec.variantSeed
                    )
                    canvas.setLocalPixel(rect, lx, ly, c)
                }
            }
        }

        val front = torso.front
        val back = torso.back

        // Neck V-collar showing skin
        canvas.setLocalPixel(front, 3, 0, palette.skin.midShadow)
        canvas.setLocalPixel(front, 4, 0, palette.skin.midShadow)
        canvas.setLocalPixel(front, 3, 1, palette.skin.base)
        canvas.setLocalPixel(front, 4, 1, palette.skin.base)

        if (spec.clothing.hasCollar) {
            canvas.setLocalPixel(front, 2, 0, accent.base)
            canvas.setLocalPixel(front, 5, 0, accent.base)
            canvas.setLocalPixel(front, 2, 1, accent.midShadow)
            canvas.setLocalPixel(front, 5, 1, accent.midShadow)
        }

        when (spec.clothing.topType) {
            ClothingTopType.HOODIE -> {
                canvas.setLocalPixel(front, 2, 2, accent.highlight)
                canvas.setLocalPixel(front, 2, 3, accent.base)
                canvas.setLocalPixel(front, 5, 2, accent.highlight)
                canvas.setLocalPixel(front, 5, 3, accent.base)
                canvas.fillLocalRect(front, 2, 7, 4, 3, top.midShadow)
                canvas.fillLocalRect(front, 2, 10, 4, 1, top.deepShadow)
                canvas.fillLocalRect(back, 2, 0, 4, 3, top.midShadow)
                canvas.fillLocalRect(back, 3, 1, 2, 1, accent.base)
            }
            ClothingTopType.ARMOR -> {
                canvas.fillLocalRect(front, 1, 2, 6, 4, top.softHighlight)
                canvas.fillLocalRect(front, 2, 3, 4, 2, top.base)
                canvas.setLocalPixel(front, 3, 3, accent.highlight)
                canvas.setLocalPixel(front, 4, 3, accent.highlight)
                canvas.fillLocalRect(back, 2, 2, 4, 5, top.softHighlight)
                canvas.setLocalPixel(back, 3, 4, palette.beltMetal.highlight)
                canvas.setLocalPixel(back, 4, 4, palette.beltMetal.highlight)
            }
            ClothingTopType.CYBER_SUIT -> {
                for (ly in 2..9) {
                    canvas.setLocalPixel(front, 1, ly, accent.base)
                    canvas.setLocalPixel(front, 6, ly, accent.base)
                }
                canvas.setLocalPixel(front, 3, 4, accent.highlight)
                canvas.setLocalPixel(front, 4, 4, accent.highlight)
                canvas.fillLocalRect(back, 3, 2, 2, 6, accent.base)
                canvas.setLocalPixel(back, 3, 3, accent.highlight)
            }
            ClothingTopType.SUIT -> {
                // Crisp white dress shirt + accent tie
                for (ly in 1..10) {
                    canvas.setLocalPixel(front, 3, ly, palette.eyeSclera)
                    canvas.setLocalPixel(front, 4, ly, palette.eyeSclera)
                }
                for (ly in 2..7) {
                    canvas.setLocalPixel(front, 3, ly, accent.base)
                }
                canvas.setLocalPixel(front, 3, 8, accent.deepShadow)
                canvas.setLocalPixel(front, 2, 3, top.softHighlight)
                canvas.setLocalPixel(front, 5, 3, top.softHighlight)
            }
            ClothingTopType.SWEATER -> {
                for (lx in 0..7) {
                    canvas.setLocalPixel(front, lx, 11, accent.midShadow)
                    canvas.setLocalPixel(back, lx, 11, accent.midShadow)
                }
                for (ly in 3..6) {
                    canvas.setLocalPixel(front, 2, ly, trim.softHighlight)
                    canvas.setLocalPixel(front, 5, ly, trim.softHighlight)
                }
            }
            ClothingTopType.VEST -> {
                for (ly in 2..9) {
                    canvas.setLocalPixel(front, 1, ly, top.deepShadow)
                    canvas.setLocalPixel(front, 6, ly, top.deepShadow)
                }
                canvas.setLocalPixel(front, 3, 4, palette.beltMetal.highlight)
                canvas.setLocalPixel(front, 3, 6, palette.beltMetal.highlight)
                canvas.setLocalPixel(front, 3, 8, palette.beltMetal.highlight)
            }
            ClothingTopType.DRESS_TOP -> {
                canvas.fillLocalRect(front, 1, 2, 6, 3, top.softHighlight)
                canvas.setLocalPixel(front, 3, 4, accent.highlight)
                canvas.setLocalPixel(front, 4, 4, accent.highlight)
                for (lx in 0..7) {
                    canvas.setLocalPixel(front, lx, 10, accent.base)
                    canvas.setLocalPixel(back, lx, 10, accent.base)
                }
            }
            ClothingTopType.JACKET, ClothingTopType.COAT -> {
                for (ly in 2..10) {
                    canvas.setLocalPixel(front, 3, ly, palette.shoes.base)
                    canvas.setLocalPixel(front, 4, ly, palette.shoes.midShadow)
                }
                canvas.fillLocalRect(back, 1, 1, 6, 1, accent.base)
            }
            ClothingTopType.TUNIC -> {
                canvas.setLocalPixel(front, 3, 2, accent.highlight)
                canvas.setLocalPixel(front, 4, 3, accent.base)
                canvas.setLocalPixel(front, 3, 4, accent.highlight)
                canvas.fillLocalRect(back, 2, 2, 4, 2, top.midShadow)
            }
            ClothingTopType.TSHIRT -> {
                canvas.setLocalPixel(front, 3, 4, accent.highlight)
                canvas.setLocalPixel(front, 4, 4, accent.base)
                canvas.setLocalPixel(front, 3, 5, accent.base)
                canvas.setLocalPixel(front, 4, 5, accent.midShadow)
            }
        }

        if (spec.clothing.hasZipper && spec.clothing.topType != ClothingTopType.SUIT) {
            for (ly in 2..9) {
                canvas.setLocalPixel(front, 3, ly, palette.beltMetal.midShadow)
            }
        }

        if (spec.clothing.hasBelt) {
            for (rect in listOf(front, back, torso.left, torso.right)) {
                for (lx in 0 until rect.width) {
                    canvas.setLocalPixel(rect, lx, 10, top.deepShadow)
                    canvas.setLocalPixel(rect, lx, 11, palette.bottom.deepShadow)
                }
            }
            canvas.setLocalPixel(front, 3, 10, palette.beltMetal.highlight)
            canvas.setLocalPixel(front, 4, 10, palette.beltMetal.base)
        }
    }

    fun renderTorsoOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val jacket = UVMapper.JACKET
        jacket.allFaces().forEach { canvas.clearRect(it) }
        if (!spec.outerLayer) return

        val front = jacket.front
        val back = jacket.back
        val accent = palette.accent
        val top = palette.top
        val acc = spec.accessories.map { it.lowercase() }

        for (ly in 1..10) {
            canvas.setLocalPixel(front, 0, ly, top.softHighlight)
            canvas.setLocalPixel(front, 7, ly, top.softHighlight)
        }
        canvas.setLocalPixel(front, 1, 1, accent.base)
        canvas.setLocalPixel(front, 6, 1, accent.base)
        canvas.setLocalPixel(front, 1, 11, accent.midShadow)
        canvas.setLocalPixel(front, 6, 11, accent.midShadow)

        if (acc.any { "scarf" in it || "шарф" in it }) {
            canvas.fillLocalRect(front, 1, 0, 6, 2, accent.base)
            canvas.fillLocalRect(front, 2, 2, 2, 4, accent.highlight)
            canvas.fillLocalRect(back, 1, 0, 6, 2, accent.midShadow)
        }

        if (acc.any { "backpack" in it || "рюкзак" in it }) {
            canvas.fillLocalRect(back, 1, 2, 6, 7, palette.bottom.midShadow)
            canvas.fillLocalRect(back, 2, 3, 4, 2, accent.base)
            canvas.setLocalPixel(front, 1, 2, palette.beltMetal.midShadow)
            canvas.setLocalPixel(front, 6, 2, palette.beltMetal.midShadow)
        } else if (acc.any { "wings" in it || "крыл" in it }) {
            for (ly in 2..8) {
                canvas.setLocalPixel(back, 1, ly, accent.highlight)
                canvas.setLocalPixel(back, 2, ly, accent.base)
                canvas.setLocalPixel(back, 5, ly, accent.base)
                canvas.setLocalPixel(back, 6, ly, accent.highlight)
            }
        } else if (acc.any { "cape_clasp" in it || "плащ" in it }) {
            canvas.setLocalPixel(front, 1, 1, palette.beltMetal.highlight)
            canvas.setLocalPixel(front, 6, 1, palette.beltMetal.highlight)
            canvas.fillLocalRect(back, 1, 1, 6, 10, accent.deepShadow)
            canvas.fillLocalRect(back, 2, 2, 4, 8, accent.midShadow)
        } else {
            canvas.setLocalPixel(back, 3, 4, accent.highlight)
            canvas.setLocalPixel(back, 4, 4, accent.highlight)
            canvas.setLocalPixel(back, 3, 5, accent.base)
            canvas.setLocalPixel(back, 4, 5, accent.base)
            canvas.setLocalPixel(back, 3, 6, accent.midShadow)
            canvas.setLocalPixel(back, 4, 6, accent.midShadow)
        }
    }

    fun renderArmsBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val rightArm = UVMapper.rightArm(spec.modelType)
        val leftArm = UVMapper.leftArm(spec.modelType)
        val hasGloves = spec.accessories.any { "gloves" in it.lowercase() || "перчат" in it.lowercase() }
        val sleeveLen = when (spec.clothing.topType) {
            ClothingTopType.TSHIRT, ClothingTopType.VEST, ClothingTopType.DRESS_TOP -> 4
            else -> 9
        }

        listOf(rightArm, leftArm).forEach { arm ->
            for (rect in arm.allFaces()) {
                for (ly in 0 until rect.height) {
                    for (lx in 0 until rect.width) {
                        val c = when {
                            rect == arm.top -> palette.top.softHighlight
                            rect == arm.bottom -> if (hasGloves) palette.top.deepShadow else palette.skin.midShadow
                            ly < sleeveLen -> when {
                                ly == sleeveLen - 1 -> palette.accent.base
                                lx == 0 -> palette.top.midShadow
                                (lx + ly) % 4 == 0 -> palette.top.softHighlight
                                else -> palette.top.base
                            }
                            hasGloves -> if (ly == sleeveLen) palette.accent.midShadow else palette.top.deepShadow
                            else -> if (lx == 0 || ly == rect.height - 1) palette.skin.midShadow else palette.skin.base
                        }
                        canvas.setLocalPixel(rect, lx, ly, c)
                    }
                }
            }
        }
    }

    fun renderArmsOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val rightSleeve = UVMapper.rightSleeve(spec.modelType)
        val leftSleeve = UVMapper.leftSleeve(spec.modelType)
        rightSleeve.allFaces().forEach { canvas.clearRect(it) }
        leftSleeve.allFaces().forEach { canvas.clearRect(it) }
        if (!spec.outerLayer) return

        listOf(rightSleeve, leftSleeve).forEach { sleeve ->
            listOf(sleeve.front, sleeve.back, sleeve.right, sleeve.left).forEach { face ->
                for (lx in 0 until face.width) {
                    canvas.setLocalPixel(face, lx, 0, palette.top.softHighlight)
                    canvas.setLocalPixel(face, lx, 1, palette.accent.base)
                    canvas.setLocalPixel(face, lx, 8, palette.top.softHighlight)
                    canvas.setLocalPixel(face, lx, 9, palette.accent.highlight)
                }
            }
        }
    }

    fun renderLegsBase(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val rightLeg = UVMapper.RIGHT_LEG
        val leftLeg = UVMapper.LEFT_LEG
        val bottom = palette.bottom
        val shoes = palette.shoes
        val accent = palette.accent

        val shoeStartY = when (spec.clothing.shoesStyle) {
            ShoesStyle.BOOTS, ShoesStyle.ARMOR_GREAVES, ShoesStyle.CYBER_BOOTS -> 7
            ShoesStyle.LOAFERS -> 10
            ShoesStyle.SNEAKERS -> 9
        }

        listOf(rightLeg, leftLeg).forEachIndexed { idx, leg ->
            for (rect in leg.allFaces()) {
                for (ly in 0 until rect.height) {
                    for (lx in 0 until rect.width) {
                        val c = when {
                            rect == leg.top -> bottom.deepShadow
                            rect == leg.bottom -> shoes.deepShadow
                            ly >= shoeStartY -> renderShoePixel(rect == leg.front, lx, ly, shoeStartY, spec.clothing.shoesStyle, palette)
                            spec.clothing.topType == ClothingTopType.DRESS_TOP && ly < 4 -> {
                                if (ly == 3) accent.base else palette.top.base
                            }
                            else -> when {
                                ly == 0 -> bottom.deepShadow
                                (idx == 0 && rect == leg.right && lx == 1) ||
                                    (idx == 1 && rect == leg.left && lx == 2) -> accent.base
                                lx == 0 || lx == rect.width - 1 -> bottom.midShadow
                                ly == 5 || (lx == 2 && ly in 2..6) -> bottom.midShadow
                                else -> bottom.base
                            }
                        }
                        canvas.setLocalPixel(rect, lx, ly, c)
                    }
                }
            }
        }
    }

    private fun renderShoePixel(
        isFront: Boolean,
        lx: Int,
        ly: Int,
        shoeStartY: Int,
        shoesStyle: ShoesStyle,
        palette: SkinPalette
    ): Int {
        val shoes = palette.shoes
        val accent = palette.accent
        return when (shoesStyle) {
            ShoesStyle.CYBER_BOOTS -> when {
                ly == 11 -> accent.highlight
                ly == shoeStartY -> accent.base
                isFront && lx in 1..2 && ly == 9 -> accent.highlight
                else -> shoes.deepShadow
            }
            ShoesStyle.ARMOR_GREAVES -> when {
                ly == 11 -> shoes.deepShadow
                isFront && lx in 1..2 -> palette.beltMetal.highlight
                ly == shoeStartY -> accent.base
                else -> palette.beltMetal.midShadow
            }
            ShoesStyle.BOOTS -> when {
                ly == 11 -> shoes.deepShadow
                ly == shoeStartY && isFront && lx == 2 -> palette.beltMetal.highlight
                lx == 0 || lx == 3 -> shoes.midShadow
                else -> shoes.base
            }
            ShoesStyle.LOAFERS -> when {
                ly == 11 -> shoes.deepShadow
                else -> shoes.midShadow
            }
            ShoesStyle.SNEAKERS -> when {
                ly == 11 -> palette.eyeSclera
                ly == 9 && isFront && lx in 1..2 -> accent.highlight
                lx == 0 || lx == 3 -> shoes.midShadow
                else -> shoes.base
            }
        }
    }

    fun renderLegsOuter(canvas: PixelCanvas, spec: SkinSpecification, palette: SkinPalette) {
        val rightPants = UVMapper.RIGHT_PANTS
        val leftPants = UVMapper.LEFT_PANTS
        rightPants.allFaces().forEach { canvas.clearRect(it) }
        leftPants.allFaces().forEach { canvas.clearRect(it) }
        if (!spec.outerLayer) return

        listOf(rightPants, leftPants).forEach { pants ->
            listOf(pants.front, pants.back, pants.right, pants.left).forEach { face ->
                for (lx in 0 until face.width) {
                    canvas.setLocalPixel(face, lx, 0, palette.bottom.softHighlight)
                    canvas.setLocalPixel(face, lx, 8, palette.shoes.softHighlight)
                    canvas.setLocalPixel(face, lx, 9, palette.accent.base)
                }
            }
            for (lx in 0 until pants.front.width) {
                canvas.setLocalPixel(pants.front, lx, 5, palette.accent.midShadow)
            }
            if (spec.clothing.topType == ClothingTopType.COAT) {
                for (ly in 0..4) {
                    canvas.setLocalPixel(pants.back, 0, ly, palette.top.base)
                    canvas.setLocalPixel(pants.back, 3, ly, palette.top.base)
                }
            }
        }
    }

    private fun computeGarmentPixel(
        rect: UvRect,
        lx: Int,
        ly: Int,
        ramp: ColorRamp,
        trim: ColorRamp,
        accent: ColorRamp,
        pattern: ClothingPattern,
        seed: Int
    ): Int {
        if (ly == 0) return ramp.softHighlight
        if (ly == rect.height - 1) return ramp.deepShadow
        if (lx == 0 || lx == rect.width - 1) return ramp.midShadow

        return when (pattern) {
            ClothingPattern.STRIPES -> if ((ly + seed) % 3 == 0) trim.base else ramp.base
            ClothingPattern.CHECKERED -> if ((lx + ly) % 2 == 0) ramp.base else trim.midShadow
            ClothingPattern.RUNES -> if ((lx == 2 || lx == 5) && ly in 3..7 && (ly % 2 == 1)) accent.base else ramp.base
            ClothingPattern.GRADIENT -> when {
                ly <= 3 -> ramp.softHighlight
                ly >= 8 -> ramp.midShadow
                else -> ramp.base
            }
            ClothingPattern.CYBER_CIRCUIT -> if ((lx == 1 || lx == 6) && ly in 2..8 || (ly == 5 && lx in 2..5)) accent.midShadow else ramp.base
            ClothingPattern.RIBBED -> if (lx % 2 == 0) ramp.midShadow else ramp.base
            ClothingPattern.EMBLEM, ClothingPattern.SOLID -> if ((lx == 2 || lx == 5) && ly in 3..8) ramp.midShadow else ramp.base
        }
    }
}
