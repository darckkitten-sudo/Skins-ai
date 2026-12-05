package com.example.ai

import com.example.model.ClothingPattern
import com.example.model.ClothingSpec
import com.example.model.ClothingTopType
import com.example.model.EyeSpec
import com.example.model.EyeStyleType
import com.example.model.FacialDetail
import com.example.model.GenderPresentation
import com.example.model.HairSpec
import com.example.model.HairStyleType
import com.example.model.ShoesStyle
import com.example.model.SkinModelType
import com.example.model.SkinSpecification
import com.example.model.SkinStyle
import com.example.utils.ColorUtils
import org.json.JSONArray
import org.json.JSONObject

sealed interface ValidationResult {
    data class Valid(val spec: SkinSpecification, val repaired: Boolean) : ValidationResult
    data class Invalid(val reason: String) : ValidationResult
}

object JsonValidator {

    fun parseAndValidate(
        rawJson: String,
        fallbackStyle: SkinStyle,
        fallbackModel: SkinModelType,
        fallbackOuterLayer: Boolean,
        rawDescription: String,
        variantSeed: Int = 0
    ): ValidationResult {
        val trimmed = extractJsonObject(rawJson) ?: return ValidationResult.Invalid("Не найден JSON-объект в ответе модели.")
        return try {
            val root = JSONObject(trimmed)
            var repaired = trimmed != rawJson.trim()

            val characterObj = root.optJSONObject("character") ?: run {
                repaired = true
                root
            }

            val title = root.optString("title").takeIf { it.isNotBlank() }
                ?: characterObj.optString("title").takeIf { it.isNotBlank() }
                ?: buildDefaultTitle(fallbackStyle, rawDescription)

            val style = SkinStyle.fromId(
                characterObj.optString("style").ifBlank { fallbackStyle.id }
            )
            val gender = GenderPresentation.fromId(
                characterObj.optString("genderPresentation")
                    .ifBlank { characterObj.optString("gender") }
            )
            val skinTone = ColorUtils.normalizeHex(
                characterObj.optString("skinTone").ifBlank { null },
                "#F6D6C2"
            )
            val facialDetail = FacialDetail.fromId(characterObj.optString("facialDetail"))

            val hairObj = characterObj.optJSONObject("hair") ?: JSONObject().also { repaired = true }
            val hairColor = ColorUtils.normalizeHex(hairObj.optString("color").ifBlank { null }, "#171D34")
            val hairSecondaryRaw = hairObj.optString("secondaryColor").ifBlank { null }
            val hairSecondary = hairSecondaryRaw?.let { ColorUtils.normalizeHex(it, hairColor) }
            val hairStyle = HairStyleType.fromId(hairObj.optString("style").ifBlank { "short" })
            val hairDetails = readStringList(hairObj.optJSONArray("details"))

            val eyesObj = characterObj.optJSONObject("eyes") ?: JSONObject().also { repaired = true }
            val eyeColor = ColorUtils.normalizeHex(eyesObj.optString("color").ifBlank { null }, "#347FFF")
            val eyeStyleRaw = eyesObj.optString("style").ifBlank { style.id }
            val eyeType = EyeStyleType.fromId(
                eyesObj.optString("eyeType").ifBlank { eyeStyleRaw },
                style
            )

            val clothingObj = characterObj.optJSONObject("clothing") ?: JSONObject().also { repaired = true }
            val topColor = ColorUtils.normalizeHex(clothingObj.optString("top").ifBlank { null }, "#141A30")
            val topType = ClothingTopType.fromId(clothingObj.optString("topType").ifBlank { "hoodie" })
            val bottomColor = ColorUtils.normalizeHex(clothingObj.optString("bottom").ifBlank { null }, "#1C2440")
            val accentColor = ColorUtils.normalizeHex(clothingObj.optString("accent").ifBlank { null }, "#00E5FF")
            val shoesColor = ColorUtils.normalizeHex(clothingObj.optString("shoes").ifBlank { null }, "#DCE6FF")
            val hasBelt = clothingObj.optBoolean("hasBelt", true)
            val hasZipper = clothingObj.optBoolean("hasZipper", topType == ClothingTopType.HOODIE || topType == ClothingTopType.JACKET)
            val hasCollar = clothingObj.optBoolean("hasCollar", true)
            val pattern = ClothingPattern.fromId(clothingObj.optString("pattern"))
            val shoesStyle = ShoesStyle.fromId(clothingObj.optString("shoesStyle"))

            val accessories = readStringList(characterObj.optJSONArray("accessories"))
            val modelType = SkinModelType.fromId(root.optString("model").ifBlank { fallbackModel.id })
            val outerLayer = if (root.has("outerLayer")) root.optBoolean("outerLayer", fallbackOuterLayer) else fallbackOuterLayer

            val paletteFromJson = readStringList(root.optJSONArray("palette"))
                .map { ColorUtils.normalizeHex(it, accentColor) }
                .distinct()
            val palette = if (paletteFromJson.size >= 3) {
                paletteFromJson
            } else {
                listOf(hairColor, topColor, accentColor, bottomColor, shoesColor).distinct()
            }

            val resolvedSeed = if (root.has("variantSeed")) root.optInt("variantSeed", variantSeed) else variantSeed

            val spec = SkinSpecification(
                title = title.take(40),
                style = style,
                genderPresentation = gender,
                skinToneHex = skinTone,
                hair = HairSpec(
                    colorHex = hairColor,
                    secondaryColorHex = hairSecondary,
                    style = hairStyle,
                    details = hairDetails
                ),
                eyes = EyeSpec(
                    colorHex = eyeColor,
                    style = eyeStyleRaw,
                    eyeType = eyeType
                ),
                clothing = ClothingSpec(
                    topColorHex = topColor,
                    topType = topType,
                    bottomColorHex = bottomColor,
                    accentColorHex = accentColor,
                    shoesColorHex = shoesColor,
                    hasBelt = hasBelt,
                    hasZipper = hasZipper,
                    hasCollar = hasCollar,
                    pattern = pattern,
                    shoesStyle = shoesStyle
                ),
                accessories = accessories,
                modelType = modelType,
                outerLayer = outerLayer,
                palette = palette,
                rawDescription = rawDescription,
                facialDetail = facialDetail,
                variantSeed = resolvedSeed
            )
            ValidationResult.Valid(spec, repaired)
        } catch (e: Exception) {
            ValidationResult.Invalid("Ошибка разбора JSON: ${e.message ?: "неверный формат"}")
        }
    }

    fun toJson(spec: SkinSpecification): String {
        val root = JSONObject()
        root.put("title", spec.title)
        root.put("model", spec.modelType.id)
        root.put("outerLayer", spec.outerLayer)
        root.put("palette", JSONArray(spec.palette))
        root.put("rawDescription", spec.rawDescription)
        root.put("variantSeed", spec.variantSeed)

        val character = JSONObject()
        character.put("style", spec.style.id)
        character.put("genderPresentation", spec.genderPresentation.id)
        character.put("skinTone", spec.skinToneHex)
        character.put("facialDetail", spec.facialDetail.id)

        val hair = JSONObject()
        hair.put("color", spec.hair.colorHex)
        if (!spec.hair.secondaryColorHex.isNullOrBlank()) {
            hair.put("secondaryColor", spec.hair.secondaryColorHex)
        }
        hair.put("style", spec.hair.style.id)
        hair.put("details", JSONArray(spec.hair.details))
        character.put("hair", hair)

        val eyes = JSONObject()
        eyes.put("color", spec.eyes.colorHex)
        eyes.put("style", spec.eyes.style)
        eyes.put("eyeType", spec.eyes.eyeType.id)
        character.put("eyes", eyes)

        val clothing = JSONObject()
        clothing.put("top", spec.clothing.topColorHex)
        clothing.put("topType", spec.clothing.topType.id)
        clothing.put("bottom", spec.clothing.bottomColorHex)
        clothing.put("accent", spec.clothing.accentColorHex)
        clothing.put("shoes", spec.clothing.shoesColorHex)
        clothing.put("hasBelt", spec.clothing.hasBelt)
        clothing.put("hasZipper", spec.clothing.hasZipper)
        clothing.put("hasCollar", spec.clothing.hasCollar)
        clothing.put("pattern", spec.clothing.pattern.id)
        clothing.put("shoesStyle", spec.clothing.shoesStyle.id)
        character.put("clothing", clothing)

        character.put("accessories", JSONArray(spec.accessories))
        root.put("character", character)
        return root.toString(2)
    }

    private fun extractJsonObject(raw: String): String? {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start == -1 || end <= start) return null
        return cleaned.substring(start, end + 1)
    }

    private fun readStringList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until array.length()) {
            val item = array.optString(i).trim()
            if (item.isNotEmpty()) result.add(item)
        }
        return result
    }

    private fun buildDefaultTitle(style: SkinStyle, description: String): String {
        val words = description.trim().split(Regex("\\s+")).filter { it.length > 2 }.take(2)
        return if (words.isNotEmpty()) {
            words.joinToString(" ").replaceFirstChar { it.uppercase() }
        } else {
            "Скин ${style.labelRu}"
        }
    }
}
