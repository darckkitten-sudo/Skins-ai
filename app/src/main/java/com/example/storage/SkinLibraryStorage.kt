package com.example.storage

import android.content.Context
import android.graphics.BitmapFactory
import com.example.export.PngExporter
import com.example.model.ExportResolution
import com.example.model.SavedSkin
import com.example.model.SkinModelType
import com.example.model.SkinStyle
import com.example.texture.PixelCanvas
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class SkinLibraryStorage(private val context: Context) {

    private val skinsDir: File
        get() = File(context.filesDir, "skins").apply { mkdirs() }

    private val indexFile: File
        get() = File(skinsDir, "library_index.json")

    @Synchronized
    fun getAllSkins(): List<SavedSkin> {
        if (!indexFile.exists()) return emptyList()
        return try {
            val raw = indexFile.readText(Charsets.UTF_8)
            val array = JSONArray(raw)
            val result = mutableListOf<SavedSkin>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                val id = obj.optString("id")
                val pngPath = obj.optString("pngPath")
                if (id.isBlank() || !File(pngPath).exists()) continue
                result.add(
                    SavedSkin(
                        id = id,
                        name = obj.optString("name", "Скин"),
                        createdAtMillis = obj.optLong("createdAtMillis", 0L),
                        updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                        modelType = SkinModelType.fromId(obj.optString("modelType")),
                        style = SkinStyle.fromId(obj.optString("style")),
                        outerLayer = obj.optBoolean("outerLayer", true),
                        description = obj.optString("description", ""),
                        specJson = obj.optString("specJson", "{}"),
                        pngPath = pngPath
                    )
                )
            }
            result.sortedByDescending { it.updatedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @Synchronized
    fun saveSkin(
        existingId: String? = null,
        name: String,
        modelType: SkinModelType,
        style: SkinStyle,
        outerLayer: Boolean,
        description: String,
        specJson: String,
        canvas: PixelCanvas
    ): SavedSkin {
        val current = getAllSkins().toMutableList()
        val now = System.currentTimeMillis()
        val id = existingId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val pngFile = File(skinsDir, "$id.png")
        val pngBytes = PngExporter.encodePngBytes(canvas, ExportResolution.RES_64)
        pngFile.writeBytes(pngBytes)

        val previous = current.firstOrNull { it.id == id }
        val entry = SavedSkin(
            id = id,
            name = name.trim().ifBlank { "Новый скин" },
            createdAtMillis = previous?.createdAtMillis ?: now,
            updatedAtMillis = now,
            modelType = modelType,
            style = style,
            outerLayer = outerLayer,
            description = description,
            specJson = specJson,
            pngPath = pngFile.absolutePath
        )

        current.removeAll { it.id == id }
        current.add(0, entry)
        writeIndex(current)
        return entry
    }

    @Synchronized
    fun renameSkin(id: String, newName: String): List<SavedSkin> {
        val clean = newName.trim().ifBlank { return getAllSkins() }
        val current = getAllSkins().map {
            if (it.id == id) it.copy(name = clean, updatedAtMillis = System.currentTimeMillis()) else it
        }
        writeIndex(current)
        return current.sortedByDescending { it.updatedAtMillis }
    }

    @Synchronized
    fun deleteSkin(id: String): List<SavedSkin> {
        val current = getAllSkins().toMutableList()
        val target = current.firstOrNull { it.id == id }
        if (target != null) {
            File(target.pngPath).delete()
            current.removeAll { it.id == id }
            writeIndex(current)
        }
        return current
    }

    fun loadSkinCanvas(savedSkin: SavedSkin): PixelCanvas? {
        val file = File(savedSkin.pngPath)
        if (!file.exists()) return null
        val bitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        return try {
            PixelCanvas.fromBitmap(bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    private fun writeIndex(skins: List<SavedSkin>) {
        val array = JSONArray()
        skins.forEach { skin ->
            array.put(
                JSONObject().apply {
                    put("id", skin.id)
                    put("name", skin.name)
                    put("createdAtMillis", skin.createdAtMillis)
                    put("updatedAtMillis", skin.updatedAtMillis)
                    put("modelType", skin.modelType.id)
                    put("style", skin.style.id)
                    put("outerLayer", skin.outerLayer)
                    put("description", skin.description)
                    put("specJson", skin.specJson)
                    put("pngPath", skin.pngPath)
                }
            )
        }
        val tmp = File(skinsDir, "library_index.json.tmp")
        tmp.writeText(array.toString(2), Charsets.UTF_8)
        tmp.renameTo(indexFile)
    }
}
