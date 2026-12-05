package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ai.JsonValidator
import com.example.ai.LocalFallbackGenerator
import com.example.ai.ValidationResult
import com.example.model.SkinModelType
import com.example.model.SkinStyle
import com.example.storage.SkinLibraryStorage
import com.example.texture.SkinTextureEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class JsonValidatorAndStorageTest {

    @Test
    fun `json validator parses standard schema and normalizes hex colors`() {
        val rawJson = """
            {
              "title": "Синий Неко",
              "character": {
                "style": "anime",
                "genderPresentation": "feminine",
                "skinTone": "f6d6c2",
                "hair": {
                  "color": "#171927",
                  "style": "long",
                  "details": ["side bangs"]
                },
                "eyes": { "color": "428bff", "style": "anime" },
                "clothing": {
                  "top": "#171B2D",
                  "topType": "hoodie",
                  "bottom": "#202438",
                  "accent": "#347FFF",
                  "shoes": "#EEF"
                },
                "accessories": ["hair_clip", "cat_ears"]
              },
              "model": "slim",
              "outerLayer": true,
              "palette": ["#171927", "#428BFF", "#EEEEFF"]
            }
        """.trimIndent()

        val res = JsonValidator.parseAndValidate(
            rawJson = rawJson,
            fallbackStyle = SkinStyle.CUSTOM,
            fallbackModel = SkinModelType.CLASSIC,
            fallbackOuterLayer = false,
            rawDescription = "Девушка в синем худи"
        )

        assertTrue(res is ValidationResult.Valid)
        val spec = (res as ValidationResult.Valid).spec
        assertEquals("Синий Неко", spec.title)
        assertEquals(SkinStyle.ANIME, spec.style)
        assertEquals(SkinModelType.SLIM, spec.modelType)
        assertEquals("#F6D6C2", spec.skinToneHex)
        assertEquals("#428BFF", spec.eyes.colorHex)
        assertEquals("#EEEEFF", spec.clothing.shoesColorHex)
        assertTrue(spec.accessories.contains("cat_ears"))
    }

    @Test
    fun `json validator repairs fenced or partial json safely without crashing`() {
        val fenced = """
            ```json
            {"character":{"hair":{"color":"not-a-hex"},"clothing":{"top":"#112233"}}}
            ```
        """.trimIndent()

        val res = JsonValidator.parseAndValidate(
            rawJson = fenced,
            fallbackStyle = SkinStyle.CYBERPUNK,
            fallbackModel = SkinModelType.CLASSIC,
            fallbackOuterLayer = true,
            rawDescription = "Кибер страж"
        )

        assertTrue(res is ValidationResult.Valid)
        val valid = res as ValidationResult.Valid
        assertEquals("#112233", valid.spec.clothing.topColorHex)
        assertTrue(valid.spec.hair.colorHex.startsWith("#"))
        assertEquals(SkinModelType.CLASSIC, valid.spec.modelType)

        val garbage = JsonValidator.parseAndValidate(
            rawJson = "not json at all",
            fallbackStyle = SkinStyle.ANIME,
            fallbackModel = SkinModelType.SLIM,
            fallbackOuterLayer = true,
            rawDescription = "test"
        )
        assertTrue(garbage is ValidationResult.Invalid)
    }

    @Test
    fun `skin library persists saves renames reloads and deletes skins`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = SkinLibraryStorage(context)
        val engine = SkinTextureEngine()

        // Clean slate
        storage.getAllSkins().forEach { storage.deleteSkin(it.id) }

        val spec = LocalFallbackGenerator.generateFromDescription(
            description = "Аниме персонаж с голубой заколкой",
            style = SkinStyle.ANIME,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        val canvas = engine.generatePixelCanvas(spec)

        val saved = storage.saveSkin(
            name = "Тестовый Скин",
            modelType = spec.modelType,
            style = spec.style,
            outerLayer = spec.outerLayer,
            description = spec.rawDescription,
            specJson = JsonValidator.toJson(spec),
            canvas = canvas
        )

        val reloadedStorage = SkinLibraryStorage(context)
        val listAfterSave = reloadedStorage.getAllSkins()
        assertEquals(1, listAfterSave.size)
        assertEquals("Тестовый Скин", listAfterSave.first().name)

        val loadedCanvas = reloadedStorage.loadSkinCanvas(listAfterSave.first())
        assertNotNull(loadedCanvas)
        assertEquals(canvas.getPixel(10, 12), loadedCanvas!!.getPixel(10, 12))

        val afterRename = reloadedStorage.renameSkin(saved.id, "Обновлённый Скин")
        assertEquals("Обновлённый Скин", afterRename.first().name)

        val afterDelete = reloadedStorage.deleteSkin(saved.id)
        assertTrue(afterDelete.isEmpty())
    }

    @Test
    fun `json validator handles extended attributes and bilingual fallback rules`() {
        val extendedJson = """
            {
              "title": "Кибер Тень",
              "model": "slim",
              "outerLayer": true,
              "variantSeed": 3,
              "palette": ["#112233", "#00E5FF", "#E8EEFF"],
              "character": {
                "style": "cyberpunk",
                "genderPresentation": "feminine",
                "skinTone": "#F6D6C2",
                "facialDetail": "scar",
                "hair": {
                  "color": "#151A2C",
                  "secondaryColor": "#00E5FF",
                  "style": "split_tone"
                },
                "eyes": { "color": "#00E5FF", "style": "neon", "eyeType": "cyber_glow" },
                "clothing": {
                  "top": "#12182C",
                  "topType": "cyber_suit",
                  "pattern": "cyber_circuit",
                  "bottom": "#1C2440",
                  "accent": "#00E5FF",
                  "shoes": "#D0E4FF",
                  "shoesStyle": "cyber_boots"
                },
                "accessories": ["visor", "gloves"]
              }
            }
        """.trimIndent()

        val parsed = JsonValidator.parseAndValidate(
            rawJson = extendedJson,
            fallbackStyle = SkinStyle.CUSTOM,
            fallbackModel = SkinModelType.CLASSIC,
            fallbackOuterLayer = false,
            rawDescription = "Кибер персонаж"
        )
        assertTrue(parsed is ValidationResult.Valid)
        val spec = (parsed as ValidationResult.Valid).spec
        assertEquals(com.example.model.FacialDetail.SCAR, spec.facialDetail)
        assertEquals(com.example.model.EyeStyleType.CYBER_GLOW, spec.eyes.eyeType)
        assertEquals(com.example.model.ClothingPattern.CYBER_CIRCUIT, spec.clothing.pattern)
        assertEquals(com.example.model.ShoesStyle.CYBER_BOOTS, spec.clothing.shoesStyle)
        assertEquals(com.example.model.HairStyleType.SPLIT_TONE, spec.hair.style)
        assertEquals(3, spec.variantSeed)

        val fallback = LocalFallbackGenerator.generateFromDescription(
            description = "Красный киборг в плаще с визором, шрамом и двумя косичками",
            style = SkinStyle.CYBERPUNK,
            modelType = SkinModelType.SLIM,
            outerLayer = true
        )
        assertEquals(com.example.model.FacialDetail.SCAR, fallback.facialDetail)
        assertTrue(fallback.accessories.contains("visor"))
        assertEquals(com.example.model.ShoesStyle.CYBER_BOOTS, fallback.clothing.shoesStyle)
    }
}
