package com.example.export

import android.graphics.Bitmap
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.texture.PixelCanvas
import com.example.texture.SkinQualityValidator
import com.example.texture.UVMapper
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object PngExporter {

    fun encodePngBytes(
        canvas: PixelCanvas,
        resolution: ExportResolution = ExportResolution.RES_64,
        spec: SkinSpecification? = null
    ): ByteArray {
        val exportCanvas = if (spec != null) {
            canvas.copy().also { SkinQualityValidator.validateAndFix(it, spec) }
        } else {
            canvas
        }
        val bitmap = exportCanvas.toBitmap(resolution.size)
        return try {
            encodeBitmapToPngBytes(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    fun encodeBitmapToPngBytes(bitmap: Bitmap): ByteArray {
        val normalized = if (bitmap.config == Bitmap.Config.ARGB_8888) {
            bitmap
        } else {
            bitmap.copy(Bitmap.Config.ARGB_8888, false)
        }
        val stream = ByteArrayOutputStream()
        normalized.compress(Bitmap.CompressFormat.PNG, 100, stream)
        if (normalized !== bitmap) {
            normalized.recycle()
        }
        return stream.toByteArray()
    }

    fun writePng(
        canvas: PixelCanvas,
        resolution: ExportResolution,
        outputStream: OutputStream,
        spec: SkinSpecification? = null
    ) {
        val bytes = encodePngBytes(canvas, resolution, spec)
        outputStream.write(bytes)
        outputStream.flush()
    }

    fun encodeBedrockMcpackBytes(
        skinName: String,
        canvas: PixelCanvas,
        modelType: SkinModelType,
        resolution: ExportResolution = ExportResolution.RES_64,
        spec: SkinSpecification? = null
    ): ByteArray {
        val safeName = sanitizeFilename(skinName).ifBlank { "minecraft_skin" }
        val pngBytes = encodePngBytes(canvas, resolution, spec)

        val manifest = JSONObject().apply {
            put("format_version", 2)
            put("header", JSONObject().apply {
                put("name", skinName)
                put("description", "Создано в Minecraft Skin AI")
                put("uuid", UUID.randomUUID().toString())
                put("version", JSONArray(listOf(1, 0, 0)))
                put("min_engine_version", JSONArray(listOf(1, 16, 0)))
            })
            put("modules", JSONArray().apply {
                put(JSONObject().apply {
                    put("type", "skin_pack")
                    put("uuid", UUID.randomUUID().toString())
                    put("version", JSONArray(listOf(1, 0, 0)))
                })
            })
        }

        val geometry = if (modelType == SkinModelType.SLIM) {
            "geometry.humanoid.customSlim"
        } else {
            "geometry.humanoid.custom"
        }

        val skinsJson = JSONObject().apply {
            put("serialize_name", safeName)
            put("localization_name", safeName)
            put("skins", JSONArray().apply {
                put(JSONObject().apply {
                    put("localization_name", safeName)
                    put("geometry", geometry)
                    put("texture", "$safeName.png")
                    put("type", "free")
                })
            })
        }

        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("skins.json"))
            zip.write(skinsJson.toString(2).toByteArray(Charsets.UTF_8))
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("$safeName.png"))
            zip.write(pngBytes)
            zip.closeEntry()
        }
        return out.toByteArray()
    }

    fun sanitizeFilename(name: String): String {
        val cleaned = name.trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .replace(Regex("\\s+"), "_")
        return cleaned.take(48).ifBlank { "minecraft_skin" }
    }

    fun hasValidPngHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 8) return false
        val sig = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        )
        return sig.indices.all { bytes[it] == sig[it] }
    }

    fun scaleCanvasToSize(canvas: PixelCanvas, targetSize: Int): PixelCanvas {
        if (targetSize == UVMapper.SKIN_SIZE) return canvas.copy()
        val bmp = canvas.toBitmap(targetSize)
        return try {
            val pixels = IntArray(targetSize * targetSize)
            bmp.getPixels(pixels, 0, targetSize, 0, 0, targetSize, targetSize)
            PixelCanvas(targetSize, targetSize, pixels)
        } finally {
            bmp.recycle()
        }
    }
}
