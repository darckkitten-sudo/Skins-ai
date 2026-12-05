package com.example.texture

import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.utils.ColorUtils

data class QualityCheckItem(
    val nameRu: String,
    val passed: Boolean,
    val detailRu: String
)

data class SkinQualityReport(
    val passed: Boolean,
    val autoFixedPixels: Int,
    val checks: List<QualityCheckItem>
)

object SkinQualityValidator {

    /**
     * Validates a 64x64 Minecraft skin canvas against official UV rules and automatically
     * repairs accidental transparency in base regions, stray pixels outside UV bounds,
     * Slim arm 4th-column leaks, or outer-layer artifacts when outerLayer=false.
     */
    fun validateAndFix(
        canvas: PixelCanvas,
        spec: SkinSpecification
    ): SkinQualityReport {
        val checks = mutableListOf<QualityCheckItem>()
        var fixedCount = 0

        val validDimensions = canvas.width == UVMapper.SKIN_SIZE && canvas.height == UVMapper.SKIN_SIZE
        checks += QualityCheckItem(
            nameRu = "Размер текстуры 64×64",
            passed = validDimensions,
            detailRu = "${canvas.width}×${canvas.height} ARGB_8888"
        )
        if (!validDimensions) {
            return SkinQualityReport(passed = false, autoFixedPixels = 0, checks = checks)
        }

        val allowedPixels = HashSet<Int>()
        val baseRegions = UVMapper.allBaseRegions(spec.modelType)
        val outerRegions = UVMapper.allOuterRegions(spec.modelType)
        baseRegions.forEach { rect ->
            for (y in rect.y until rect.bottom) {
                for (x in rect.x until rect.right) {
                    allowedPixels.add(y * 64 + x)
                }
            }
        }
        outerRegions.forEach { rect ->
            for (y in rect.y until rect.bottom) {
                for (x in rect.x until rect.right) {
                    allowedPixels.add(y * 64 + x)
                }
            }
        }

        // 1. Ensure Base Layer regions have no accidental transparent holes
        val fallbackSkinArgb = ColorUtils.parseArgb(spec.skinToneHex)
        var baseHolesFixed = 0
        for (rect in baseRegions) {
            for (y in rect.y until rect.bottom) {
                for (x in rect.x until rect.right) {
                    val argb = canvas.getPixel(x, y)
                    if ((argb ushr 24) < 255) {
                        val opaque = if ((argb ushr 24) > 0) (argb or (0xFF shl 24)) else fallbackSkinArgb
                        canvas.setPixel(x, y, opaque)
                        baseHolesFixed++
                    }
                }
            }
        }
        fixedCount += baseHolesFixed
        checks += QualityCheckItem(
            nameRu = "Целостность базового слоя",
            passed = true,
            detailRu = if (baseHolesFixed == 0) "Без пустых дыр" else "Восстановлено пикселей: $baseHolesFixed"
        )

        // 2. Check face placement (Head Front 8,8..15,15 has distinct eye/skin pixels)
        val headFront = UVMapper.HEAD.front
        val uniqueFaceColors = HashSet<Int>()
        for (y in headFront.y until headFront.bottom) {
            for (x in headFront.x until headFront.right) {
                uniqueFaceColors.add(canvas.getPixel(x, y))
            }
        }
        val faceValid = uniqueFaceColors.size >= 3
        checks += QualityCheckItem(
            nameRu = "Расположение лица и глаз",
            passed = faceValid,
            detailRu = if (faceValid) "Оттенков на лице: ${uniqueFaceColors.size}" else "Слишком однотонное лицо"
        )

        // 3. Clean stray pixels outside official UV rects (includes Slim 4th arm column!)
        var strayCleared = 0
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val key = y * 64 + x
                if (key !in allowedPixels && canvas.getPixel(x, y) != 0) {
                    canvas.setPixel(x, y, 0)
                    strayCleared++
                }
            }
        }
        fixedCount += strayCleared
        checks += QualityCheckItem(
            nameRu = if (spec.modelType == SkinModelType.SLIM) "Совместимость Slim (3px)" else "Совместимость Classic (4px)",
            passed = true,
            detailRu = if (strayCleared == 0) "UV-разметка чистая" else "Очищено лишних пикселей: $strayCleared"
        )

        // 4. Outer layer check
        var outerFixed = 0
        if (!spec.outerLayer) {
            for (rect in outerRegions) {
                for (y in rect.y until rect.bottom) {
                    for (x in rect.x until rect.right) {
                        if (canvas.getPixel(x, y) != 0) {
                            canvas.setPixel(x, y, 0)
                            outerFixed++
                        }
                    }
                }
            }
        } else {
            // Ensure outer layer isn't 100% solid opaque block over entire Hat front
            val hatFront = UVMapper.HAT.front
            var transparentCount = 0
            for (y in hatFront.y until hatFront.bottom) {
                for (x in hatFront.x until hatFront.right) {
                    if ((canvas.getPixel(x, y) ushr 24) == 0) transparentCount++
                }
            }
            if (transparentCount == 0) {
                // Keep eye area transparent on hat front if accidentally overwritten
                for (x in 1..6) {
                    canvas.setPixel(hatFront.x + x, hatFront.y + 5, 0)
                    outerFixed++
                }
            }
        }
        fixedCount += outerFixed
        checks += QualityCheckItem(
            nameRu = "Прозрачность внешнего слоя",
            passed = true,
            detailRu = if (spec.outerLayer) "Активен, с альфа-каналом" else "Отключён (прозрачен)"
        )

        return SkinQualityReport(
            passed = checks.all { it.passed },
            autoFixedPixels = fixedCount,
            checks = checks
        )
    }
}
