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
import com.example.texture.PaletteGenerator

/**
 * Deterministic rule-based offline skin specification builder.
 * Not a neural network: uses bilingual (RU/EN) synonym matching, color combination rules,
 * garment/hair/accessory heuristics, and structured variant seeds.
 */
object LocalFallbackGenerator {

    private data class ColorRule(val keywords: List<String>, val hex: String)

    private val COLOR_RULES = listOf(
        ColorRule(listOf("неон", "циан", "бирюз", "лед", "лёд", "cyan", "aqua", "teal", "neon", "ice"), "#00E5FF"),
        ColorRule(listOf("син", "голуб", "лазур", "сапфир", "blue", "azure", "cobalt", "navy"), "#347FFF"),
        ColorRule(listOf("красн", "алый", "рубин", "борд", "кровав", "red", "crimson", "scarlet", "ruby"), "#FF4567"),
        ColorRule(listOf("фиолет", "пурпур", "лилов", "сирен", "аметист", "purple", "violet", "lavender"), "#8A5CFF"),
        ColorRule(listOf("зелен", "зелён", "изумруд", "мята", "олив", "green", "emerald", "mint"), "#1DE9B6"),
        ColorRule(listOf("золот", "жёлт", "желт", "янтар", "солн", "gold", "yellow", "amber"), "#FFC857"),
        ColorRule(listOf("розов", "малин", "пудр", "pink", "rose", "magenta"), "#FF7EB6"),
        ColorRule(listOf("оранж", "рыж", "огнен", "orange", "flame", "copper"), "#FF7A38"),
        ColorRule(listOf("бел", "снеж", "серебр", "пепел", "white", "silver", "snow"), "#E8EEFF"),
        ColorRule(listOf("чёрн", "черн", "мрач", "уголь", "black", "obsidian", "onyx"), "#151A2C")
    )

    fun generateFromDescription(
        description: String,
        style: SkinStyle,
        modelType: SkinModelType,
        outerLayer: Boolean,
        preferredAccentHex: String? = null,
        variantSeed: Int = 0
    ): SkinSpecification {
        val text = description.lowercase()
        val matchedColors = detectAllColors(text)

        val gender = when {
            anyOf(text, "девушк", "девочк", "она", "принцесс", "ведьм", "королев", "girl", "female", "woman", "princess", "witch") ->
                GenderPresentation.FEMININE
            anyOf(text, "парень", "рыцар", "воин", "мальчик", "король", "самурай", "boy", "male", "man", "knight", "king") ->
                GenderPresentation.MASCULINE
            else -> GenderPresentation.NEUTRAL
        }

        val accentColor = preferredAccentHex ?: matchedColors.firstOrNull() ?: when (style) {
            SkinStyle.CYBERPUNK -> "#00E5FF"
            SkinStyle.FANTASY -> "#8A5CFF"
            SkinStyle.CUTE -> "#FF7EB6"
            SkinStyle.DARK -> "#347FFF"
            SkinStyle.MEDIEVAL -> "#E0A84B"
            SkinStyle.ANIME -> "#428BFF"
            SkinStyle.MINIMALIST -> "#00E5FF"
            else -> "#347FFF"
        }

        val hairColor = detectHairColor(text) ?: when {
            anyOf(text, "блон", "золот", "blonde") -> "#E8C468"
            anyOf(text, "рыж", "ginger", "copper") -> "#D96B27"
            style == SkinStyle.CUTE -> "#30385E"
            style == SkinStyle.MEDIEVAL -> "#4A3429"
            else -> "#161B2E"
        }

        val hasSplitHair = anyOf(text, "двух", "полов", "пряд", "мелир", "split", "two-tone", "half")
        val hairSecondary = if (hasSplitHair) {
            matchedColors.getOrNull(1) ?: if (hairColor == "#E8EEFF") "#161B2E" else "#EEF4FF"
        } else {
            null
        }

        val hairStyle = when {
            anyOf(text, "два хвост", "хвостик", "twintail") -> HairStyleType.TWINTAILS
            anyOf(text, "хвост", "ponytail") -> HairStyleType.PONYTAIL
            anyOf(text, "кос", "косич", "braid") -> HairStyleType.BRAID
            anyOf(text, "ирокез", "панк", "mohawk") -> HairStyleType.MOHAWK
            anyOf(text, "кудр", "волн", "curly", "wavy") -> HairStyleType.CURLY
            anyOf(text, "капюш", "hood") -> HairStyleType.HOODED
            hasSplitHair -> HairStyleType.SPLIT_TONE
            anyOf(text, "каре", "bob") -> HairStyleType.BOB
            anyOf(text, "шип", "взлох", "еж", "ёж", "spiky", "messy") -> HairStyleType.SPIKY
            anyOf(text, "набок", "чёлка", "челка", "side", "bangs") -> HairStyleType.SIDE_SWEPT
            anyOf(text, "длин", "long") || gender == GenderPresentation.FEMININE -> HairStyleType.LONG
            else -> HairStyleType.SHORT
        }

        val topType = when {
            anyOf(text, "брон", "рыцар", "доспех", "лат", "паладин", "armor", "knight", "paladin") -> ClothingTopType.ARMOR
            anyOf(text, "кибер", "экзо", "андроид", "cyber", "mech", "tech") -> ClothingTopType.CYBER_SUIT
            anyOf(text, "пиджак", "делов", "смокинг", "галстук", "suit", "blazer", "tuxedo") -> ClothingTopType.SUIT
            anyOf(text, "плать", "сарафан", "юбк", "dress", "gown") -> ClothingTopType.DRESS_TOP
            anyOf(text, "свитер", "джемпер", "кофт", "sweater", "knit") -> ClothingTopType.SWEATER
            anyOf(text, "жилет", "vest") -> ClothingTopType.VEST
            anyOf(text, "плащ", "пальто", "мант", "маг", "волшеб", "coat", "trench", "mage", "wizard") -> ClothingTopType.COAT
            anyOf(text, "курт", "бомбер", "косух", "jacket", "bomber") -> ClothingTopType.JACKET
            anyOf(text, "туник", "рубах", "tunic", "shirt") -> ClothingTopType.TUNIC
            anyOf(text, "футбол", "майк", "tshirt", "t-shirt", "tee") -> ClothingTopType.TSHIRT
            else -> ClothingTopType.HOODIE
        }

        val pattern = when {
            anyOf(text, "клет", "шахм", "check", "plaid") -> ClothingPattern.CHECKERED
            anyOf(text, "полос", "stripe") -> ClothingPattern.STRIPES
            anyOf(text, "рун", "магич", "узор", "rune", "arcane") -> ClothingPattern.RUNES
            anyOf(text, "градиент", "перелив", "gradient", "ombre") -> ClothingPattern.GRADIENT
            anyOf(text, "схем", "плата", "circuit", "cyber") -> ClothingPattern.CYBER_CIRCUIT
            anyOf(text, "вязан", "ribbed") -> ClothingPattern.RIBBED
            style == SkinStyle.MINIMALIST -> ClothingPattern.SOLID
            else -> ClothingPattern.EMBLEM
        }

        val shoesStyle = when {
            topType == ClothingTopType.ARMOR || anyOf(text, "понож", "greaves") -> ShoesStyle.ARMOR_GREAVES
            style == SkinStyle.CYBERPUNK || topType == ClothingTopType.CYBER_SUIT -> ShoesStyle.CYBER_BOOTS
            anyOf(text, "сапог", "берц", "ботин", "boots") -> ShoesStyle.BOOTS
            topType == ClothingTopType.SUIT || anyOf(text, "туфл", "loafers") -> ShoesStyle.LOAFERS
            else -> ShoesStyle.SNEAKERS
        }

        val topColor = detectGarmentColor(text, matchedColors) ?: when (style) {
            SkinStyle.CUTE -> "#252D4F"
            SkinStyle.MEDIEVAL -> "#3D2B24"
            SkinStyle.FANTASY -> "#1A2246"
            SkinStyle.MINIMALIST -> "#182036"
            SkinStyle.DARK -> "#0F1424"
            else -> "#131A30"
        }

        val bottomColor = when {
            anyOf(text, "джинс", "denim", "jeans") -> "#233963"
            style == SkinStyle.MEDIEVAL -> "#272124"
            style == SkinStyle.CUTE -> "#1E2542"
            else -> "#1A2238"
        }

        val accessories = buildList {
            if (anyOf(text, "корон", "тиар", "принц", "корол", "crown", "tiara")) add("crown")
            if (anyOf(text, "кошк", "ушк", "неко", "лис", "волк", "cat", "ears", "neko", "fox")) add("cat_ears")
            if (anyOf(text, "нимб", "ангел", "святой", "halo", "angel")) add("halo")
            if (anyOf(text, "крыл", "пегас", "wing", "angel")) add("wings")
            if (anyOf(text, "визор", "кибер-оч", "visor")) add("visor")
            if (anyOf(text, "науш", "гарнитур", "headphone", "headset")) add("headphones")
            if (anyOf(text, "шарф", "платок", "scarf")) add("scarf")
            if (anyOf(text, "рог", "демон", "дракон", "horn", "demon")) add("horns")
            if (anyOf(text, "закол", "бант", "резинк", "clip", "ribbon")) add("hair_clip")
            if (anyOf(text, "очк", "линз", "glass")) add("glasses")
            if (anyOf(text, "перчат", "наруч", "glove", "gauntlet")) add("gloves")
            if (anyOf(text, "плащ", "накидк", "cape", "cloak")) add("cape_clasp")
            if (anyOf(text, "рюкзак", "ранец", "сумк", "backpack", "bag")) add("backpack")
            if (anyOf(text, "бандан", "повяз", "bandana", "headband")) add("bandana")
        }.ifEmpty {
            when (style) {
                SkinStyle.CYBERPUNK -> listOf("visor", "gloves")
                SkinStyle.CUTE -> listOf("hair_clip")
                SkinStyle.FANTASY -> listOf("cape_clasp")
                else -> emptyList()
            }
        }

        val facialDetail = when {
            anyOf(text, "веснуш", "freckle") -> FacialDetail.FRECKLES
            anyOf(text, "шрам", "scar") -> FacialDetail.SCAR
            anyOf(text, "метк", "тату", "символ", "mark", "tattoo") -> FacialDetail.MARK
            else -> FacialDetail.NONE
        }

        val eyeType = when {
            anyOf(text, "кошач", "sharp", "cat") -> EyeStyleType.SHARP_CAT
            anyOf(text, "кибер", "неон", "cyber", "glow") -> EyeStyleType.CYBER_GLOW
            style == SkinStyle.ANIME || style == SkinStyle.CUTE -> EyeStyleType.ANIME_SPARKLE
            style == SkinStyle.FANTASY || style == SkinStyle.DARK -> EyeStyleType.MYSTIC
            style == SkinStyle.MINIMALIST -> EyeStyleType.MINIMAL
            else -> EyeStyleType.CLASSIC
        }

        val eyeColor = when {
            anyOf(text, "красные глаза", "алые глаза", "red eyes") -> "#FF4B6E"
            anyOf(text, "зелёные глаза", "зеленые глаза", "green eyes") -> "#2CE69B"
            anyOf(text, "золотые глаза", "жёлтые глаза", "gold eyes") -> "#FFD166"
            else -> accentColor
        }

        val skinTone = when {
            anyOf(text, "вампир", "демон", "бледн", "эльф", "vampire", "pale") -> "#E6DDF0"
            anyOf(text, "смугл", "загар", "tan", "bronze") -> "#C98E6B"
            anyOf(text, "тёмнокож", "темнокож", "dark skin") -> "#8A5B42"
            else -> "#F6D6C2"
        }

        val title = when (style) {
            SkinStyle.ANIME -> "Неоновый Аниме"
            SkinStyle.CYBERPUNK -> "Кибер Стрелок"
            SkinStyle.FANTASY -> "Хранитель Рун"
            SkinStyle.MEDIEVAL -> "Рыцарь Ночи"
            SkinStyle.CUTE -> "Звёздный Кот"
            SkinStyle.DARK -> "Теневой Страж"
            SkinStyle.REALISTIC -> "Городской Стиль"
            SkinStyle.MODERN -> "Уличный Профиль"
            SkinStyle.MINIMALIST -> "Чистый Контур"
            SkinStyle.CUSTOM -> "Особый Образ"
        }

        val baseSpec = SkinSpecification(
            title = title,
            style = style,
            genderPresentation = gender,
            skinToneHex = skinTone,
            hair = HairSpec(
                colorHex = hairColor,
                secondaryColorHex = hairSecondary,
                style = hairStyle,
                details = listOf("side_bangs", "layered_top")
            ),
            eyes = EyeSpec(
                colorHex = eyeColor,
                style = eyeType.id,
                eyeType = eyeType
            ),
            clothing = ClothingSpec(
                topColorHex = topColor,
                topType = topType,
                bottomColorHex = bottomColor,
                accentColorHex = accentColor,
                shoesColorHex = "#E4ECFF",
                hasBelt = true,
                hasZipper = topType == ClothingTopType.HOODIE || topType == ClothingTopType.JACKET,
                hasCollar = true,
                pattern = pattern,
                shoesStyle = shoesStyle
            ),
            accessories = accessories,
            modelType = modelType,
            outerLayer = outerLayer,
            palette = listOf(hairColor, topColor, accentColor, bottomColor, "#E4ECFF").distinct(),
            rawDescription = description,
            facialDetail = facialDetail,
            variantSeed = 0
        )

        return if (variantSeed > 0) {
            PaletteGenerator.createAlternativeVariant(baseSpec, variantSeed)
        } else {
            baseSpec
        }
    }

    private fun detectAllColors(text: String): List<String> =
        COLOR_RULES.filter { rule -> rule.keywords.any { it in text } }.map { it.hex }.distinct()

    private fun detectHairColor(text: String): String? {
        val hairMentions = listOf("волос", "hair", "локон", "косы", "чёлка", "челка")
        if (hairMentions.none { it in text }) return detectAllColors(text).firstOrNull()?.takeIf { it == "#E8EEFF" || it == "#151A2C" }
        return COLOR_RULES.firstOrNull { rule ->
            rule.keywords.any { kw ->
                "$kw волос" in text || "${kw}ые волос" in text || "${kw}ие волос" in text || "$kw hair" in text || kw in text
            }
        }?.hex
    }

    private fun detectGarmentColor(text: String, colors: List<String>): String? {
        if (anyOf(text, "белое худи", "белая куртка", "белый плащ", "white hoodie")) return "#DDE6FA"
        if (anyOf(text, "красная куртка", "красное худи", "red jacket")) return "#5C1B2D"
        if (anyOf(text, "зелёный плащ", "зеленый плащ", "green cloak")) return "#183B33"
        return colors.getOrNull(1)?.let { hex ->
            if (hex == "#151A2C") "#131A30" else null
        }
    }

    private fun anyOf(text: String, vararg terms: String): Boolean = terms.any { it in text }
}
