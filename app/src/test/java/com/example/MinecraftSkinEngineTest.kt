package com.example

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.ai.LocalFallbackGenerator
import com.example.export.PngExporter
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.model.SkinStyle
import com.example.preview.MinecraftModel
import com.example.texture.SkinTextureEngine
import com.example.texture.UVMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MinecraftSkinEngineTest {

    private val engine = SkinTextureEngine()

    @Test
    fun `uv regions stay inside 64x64 bounds and never overlap`() {
        for (model in SkinModelType.entries) {
            val allRects = UVMapper.allBaseRegions(model) + UVMapper.allOuterRegions(model)
            val occupied = HashSet<Int>()
            for (rect in allRects) {
                assertTrue("Rect out of bounds: $rect", rect.x >= 0 && rect.y >= 0 && rect.right <= 64 && rect.bottom <= 64)
                for (y in rect.y until rect.bottom) {
                    for (x in rect.x until rect.right) {
                        val key = y * 64 + x
                        assertTrue("Overlapping UV pixel at ($x,$y) for $model", occupied.add(key))
                    }
                }
            }
        }
    }

    @Test
    fun `head texture placement renders eyes on front and hair on top and back`() {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Тёмно-синий аниме парень с голубыми глазами",
            style = SkinStyle.ANIME,
            modelType = SkinModelType.CLASSIC,
            outerLayer = true
        )
        val canvas = engine.generatePixelCanvas(spec)

        // Head Front (8,8..15,15): eyes at y=12..13 (local y=4..5), x=9..10 & x=13..14
        val eyePixel = canvas.getPixel(10, 12)
        val skinCheek = canvas.getPixel(11, 14)
        assertNotEquals(0, eyePixel ushr 24)
        assertNotEquals(skinCheek, eyePixel)

        // Head Top (8,0..15,7) and Back (24,8..31,15) must be opaque hair
        for (y in 0 until 8) {
            for (x in 8 until 16) {
                assertEquals(255, canvas.getPixel(x, y) ushr 24)
            }
        }
        assertEquals(255, canvas.getPixel(27, 10) ushr 24)
    }

    @Test
    fun `torso arms and legs are populated in correct UV regions`() {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Рыцарь в броне с сапогами",
            style = SkinStyle.FANTASY,
            modelType = SkinModelType.CLASSIC,
            outerLayer = false
        )
        val canvas = engine.generatePixelCanvas(spec)

        // Torso Front (20,20,8,12)
        assertEquals(255, canvas.getPixel(23, 24) ushr 24)
        // Right Arm Front (44,20,4,12)
        assertEquals(255, canvas.getPixel(45, 25) ushr 24)
        // Left Arm Front (36,52,4,12)
        assertEquals(255, canvas.getPixel(37, 56) ushr 24)
        // Right Leg Shoes Front (4,20..31 -> y=29..31)
        assertEquals(255, canvas.getPixel(5, 30) ushr 24)
        // Left Leg Shoes Front (20,52..63 -> y=61..63)
        assertEquals(255, canvas.getPixel(21, 62) ushr 24)
    }

    @Test
    fun `slim model uses 3px arms and leaves 4th arm column transparent`() {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Девушка в тёмном худи",
            style = SkinStyle.MODERN,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val canvas = engine.generatePixelCanvas(spec)

        val slimRightArm = UVMapper.rightArm(SkinModelType.SLIM)
        assertEquals(3, slimRightArm.front.width)
        assertEquals(3, slimRightArm.back.width)
        // Classic Right Arm back ends at x=55, Slim ends at x=53 (51 + 3 - 1)
        assertEquals(255, canvas.getPixel(53, 24) ushr 24)
        assertEquals(0, canvas.getPixel(54, 24) ushr 24)
        assertEquals(0, canvas.getPixel(55, 24) ushr 24)

        val slimBoxes = MinecraftModel.buildBoxes(SkinModelType.SLIM, includeOuterLayer = true)
        val rightArmBox = slimBoxes.first { it.name == "right_arm" }
        assertEquals(3f, rightArmBox.maxX - rightArmBox.minX, 0.001f)
    }

    @Test
    fun `outer layer preserves transparency on unused pixels and clears when disabled`() {
        val specWithOuter = LocalFallbackGenerator.generateFromDescription(
            description = "Девушка с заколкой",
            style = SkinStyle.ANIME,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val canvasWithOuter = engine.generatePixelCanvas(specWithOuter)
        // Center of Hat Front over eyes/nose should remain transparent
        assertEquals(0, canvasWithOuter.getPixel(43, 13) ushr 24)
        // Unused texture corner (56, 0) must be transparent
        assertEquals(0, canvasWithOuter.getPixel(60, 2) ushr 24)

        val specNoOuter = specWithOuter.copy(outerLayer = false)
        val canvasNoOuter = engine.generatePixelCanvas(specNoOuter)
        for (rect in UVMapper.allOuterRegions(SkinModelType.SLIM)) {
            for (y in rect.y until rect.bottom) {
                for (x in rect.x until rect.right) {
                    assertEquals(0, canvasNoOuter.getPixel(x, y))
                }
            }
        }
    }

    @Test
    fun `png export writes valid 64x64 and 128x128 ARGB_8888 PNGs and valid mcpack`() {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Киберпанк герой с визором",
            style = SkinStyle.CYBERPUNK,
            modelType = SkinModelType.CLASSIC,
            outerLayer = true
        )
        val canvas = engine.generatePixelCanvas(spec)

        val bytes64 = PngExporter.encodePngBytes(canvas, ExportResolution.RES_64)
        assertTrue(PngExporter.hasValidPngHeader(bytes64))
        val bmp64 = BitmapFactory.decodeByteArray(bytes64, 0, bytes64.size)
        assertEquals(64, bmp64.width)
        assertEquals(64, bmp64.height)
        assertEquals(Bitmap.Config.ARGB_8888, bmp64.config)
        assertEquals(0, bmp64.getPixel(60, 2) ushr 24)
        bmp64.recycle()

        val bytes128 = PngExporter.encodePngBytes(canvas, ExportResolution.RES_128)
        assertTrue(PngExporter.hasValidPngHeader(bytes128))
        val bmp128 = BitmapFactory.decodeByteArray(bytes128, 0, bytes128.size)
        assertEquals(128, bmp128.width)
        assertEquals(128, bmp128.height)
        // Nearest-neighbor check: 2x2 block at (16,16) matches 64x64 pixel at (8,8)
        assertEquals(canvas.getPixel(8, 8), bmp128.getPixel(16, 16))
        assertEquals(canvas.getPixel(8, 8), bmp128.getPixel(17, 17))
        bmp128.recycle()

        val mcpack = PngExporter.encodeBedrockMcpackBytes("Cyber Hero", canvas, SkinModelType.CLASSIC, ExportResolution.RES_64)
        val entries = mutableListOf<String>()
        ZipInputStream(ByteArrayInputStream(mcpack)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                entries.add(entry.name)
                entry = zip.nextEntry
            }
        }
        assertTrue(entries.contains("manifest.json"))
        assertTrue(entries.contains("skins.json"))
        assertTrue(entries.any { it.endsWith(".png") })
        assertFalse(entries.isEmpty())
    }

    @Test
    fun `quality validator repairs base transparency holes and slim column leaks`() {
        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Кибер девушка в куртке с визором",
            style = SkinStyle.CYBERPUNK,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val result = engine.generateWithReport(spec)
        assertTrue(result.qualityReport.passed)

        val broken = result.canvas.copy()
        // Punch transparent hole in Head Front and Torso Front
        broken.setPixel(10, 14, 0)
        broken.setPixel(22, 24, 0)
        // Leak pixel into Slim 4th arm column and unused UV corner
        broken.setPixel(54, 24, 0xFF00FF00.toInt())
        broken.setPixel(60, 2, 0xFFFF0000.toInt())

        val repairedReport = com.example.texture.SkinQualityValidator.validateAndFix(broken, spec)
        assertTrue(repairedReport.passed)
        assertTrue(repairedReport.autoFixedPixels >= 4)
        assertEquals(255, broken.getPixel(10, 14) ushr 24)
        assertEquals(255, broken.getPixel(22, 24) ushr 24)
        assertEquals(0, broken.getPixel(54, 24))
        assertEquals(0, broken.getPixel(60, 2))
    }

    @Test
    fun `alternative variants and distinct descriptions create meaningfully different skins`() {
        val baseSpec = LocalFallbackGenerator.generateFromDescription(
            description = "Рыцарь в доспехах с короной и сапогами",
            style = SkinStyle.MEDIEVAL,
            modelType = SkinModelType.CLASSIC,
            outerLayer = true
        )
        val variant1 = com.example.texture.PaletteGenerator.createAlternativeVariant(baseSpec, 1)
        val variant2 = com.example.texture.PaletteGenerator.createAlternativeVariant(baseSpec, 2)

        val resBase = engine.generateWithReport(baseSpec)
        val resVar1 = engine.generateWithReport(variant1)
        val resVar2 = engine.generateWithReport(variant2)

        assertTrue(resBase.qualityReport.passed)
        assertTrue(resVar1.qualityReport.passed)
        assertTrue(resVar2.qualityReport.passed)
        assertFalse(resBase.canvas.pixels.contentEquals(resVar1.canvas.pixels))
        assertFalse(resVar1.canvas.pixels.contentEquals(resVar2.canvas.pixels))

        val girlSpec = LocalFallbackGenerator.generateFromDescription(
            description = "Милая девушка в клетчатом платье с двумя хвостиками, веснушками и бантиком",
            style = SkinStyle.CUTE,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val girlCanvas = engine.generatePixelCanvas(girlSpec)
        var diffPixels = 0
        for (i in resBase.canvas.pixels.indices) {
            if (resBase.canvas.pixels[i] != girlCanvas.pixels[i]) diffPixels++
        }
        assertTrue("Expected significant pixel difference between knight and cute dress skins, got $diffPixels", diffPixels > 400)
    }
}
