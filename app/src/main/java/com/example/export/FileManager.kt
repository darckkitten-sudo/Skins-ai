package com.example.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.ExportResolution
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.texture.PixelCanvas
import java.io.File

data class ExportResult(
    val success: Boolean,
    val displayPath: String,
    val uri: Uri? = null,
    val errorMessage: String? = null
)

class FileManager(private val context: Context) {

    fun savePngToDownloads(
        skinName: String,
        canvas: PixelCanvas,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): ExportResult {
        val fileName = "${PngExporter.sanitizeFilename(skinName)}_${resolution.size}x${resolution.size}.png"
        val pngBytes = PngExporter.encodePngBytes(canvas, resolution, spec)
        return saveBytesToDownloads(fileName, "image/png", pngBytes)
    }

    fun saveMcpackToDownloads(
        skinName: String,
        canvas: PixelCanvas,
        modelType: SkinModelType,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): ExportResult {
        val fileName = "${PngExporter.sanitizeFilename(skinName)}.mcpack"
        val bytes = PngExporter.encodeBedrockMcpackBytes(skinName, canvas, modelType, resolution, spec)
        return saveBytesToDownloads(fileName, "application/octet-stream", bytes)
    }

    private fun saveBytesToDownloads(
        fileName: String,
        mimeType: String,
        bytes: ByteArray
    ): ExportResult {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/MinecraftSkinAI")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return ExportResult(false, "", errorMessage = "Не удалось создать файл в Загрузках.")
                resolver.openOutputStream(uri)?.use { stream ->
                    stream.write(bytes)
                    stream.flush()
                } ?: return ExportResult(false, "", errorMessage = "Не удалось записать файл.")
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                ExportResult(
                    success = true,
                    displayPath = "Загрузки/MinecraftSkinAI/$fileName",
                    uri = uri
                )
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "MinecraftSkinAI"
                ).apply { mkdirs() }
                val target = File(dir, fileName)
                target.writeBytes(bytes)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    target
                )
                ExportResult(
                    success = true,
                    displayPath = target.absolutePath,
                    uri = uri
                )
            }
        } catch (e: Exception) {
            ExportResult(false, "", errorMessage = e.localizedMessage ?: "Ошибка сохранения файла.")
        }
    }

    fun createSharePngIntent(
        skinName: String,
        canvas: PixelCanvas,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): Intent {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "${PngExporter.sanitizeFilename(skinName)}_${resolution.size}.png"
        val file = File(exportsDir, fileName)
        file.writeBytes(PngExporter.encodePngBytes(canvas, resolution, spec))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Скин Minecraft: $skinName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createShareMcpackIntent(
        skinName: String,
        canvas: PixelCanvas,
        modelType: SkinModelType,
        resolution: ExportResolution,
        spec: SkinSpecification? = null
    ): Intent {
        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "${PngExporter.sanitizeFilename(skinName)}.mcpack"
        val file = File(exportsDir, fileName)
        file.writeBytes(PngExporter.encodeBedrockMcpackBytes(skinName, canvas, modelType, resolution, spec))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/octet-stream"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Bedrock скин-пак: $skinName")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun clearExportCache() {
        File(context.cacheDir, "exports").deleteRecursively()
    }
}
