package com.example.model

enum class SkinModelType(
    val id: String,
    val labelRu: String,
    val shortLabelRu: String,
    val armWidth: Int
) {
    CLASSIC("classic", "Классическая (4px)", "Classic 4px", 4),
    SLIM("slim", "Узкая / Slim (3px)", "Slim 3px", 3);

    companion object {
        fun fromId(value: String?): SkinModelType = when (value?.trim()?.lowercase()) {
            "slim", "alex", "3px" -> SLIM
            else -> CLASSIC
        }
    }
}

enum class SkinStyle(
    val id: String,
    val labelRu: String,
    val hintRu: String
) {
    ANIME("anime", "Аниме", "Выразительные глаза, мягкие тени, чёлка"),
    REALISTIC("realistic", "Реализм", "Фактурная ткань, объёмные складки"),
    FANTASY("fantasy", "Фэнтези", "Доспехи, руны, плащ и кристаллы"),
    CYBERPUNK("cyberpunk", "Киберпанк", "Неоновые линии, визор, техно-куртка"),
    MEDIEVAL("medieval", "Средневековье", "Туника, ремни, кожаные сапоги"),
    MODERN("modern", "Современный", "Худи, кроссовки, уличный стиль"),
    CUTE("cute", "Милый", "Ушки, бантики, нежные оттенки"),
    DARK("dark", "Тёмный", "Глубокий синий, готика, контраст"),
    MINIMALIST("minimalist", "Минимализм", "Чистые формы, один яркий акцент"),
    CUSTOM("custom", "Свой стиль", "Свободная интерпретация описания");

    companion object {
        fun fromId(value: String?): SkinStyle {
            val normalized = value?.trim()?.lowercase() ?: return ANIME
            return entries.firstOrNull { it.id == normalized } ?: CUSTOM
        }
    }
}

enum class GenderPresentation(val id: String, val labelRu: String) {
    NEUTRAL("neutral", "Универсальный"),
    FEMININE("feminine", "Женственный"),
    MASCULINE("masculine", "Мужественный");

    companion object {
        fun fromId(value: String?): GenderPresentation = when (value?.trim()?.lowercase()) {
            "feminine", "female", "girl", "женский", "женственный" -> FEMININE
            "masculine", "male", "boy", "мужской", "мужественный" -> MASCULINE
            else -> NEUTRAL
        }
    }
}

enum class HairStyleType(val id: String) {
    SHORT("short"),
    LONG("long"),
    TWINTAILS("twintails"),
    BOB("bob"),
    SPIKY("spiky"),
    HOODED("hooded"),
    SPLIT_TONE("split_tone"),
    BRAID("braid"),
    MOHAWK("mohawk"),
    PONYTAIL("ponytail"),
    CURLY("curly"),
    SIDE_SWEPT("side_swept");

    companion object {
        fun fromId(value: String?): HairStyleType {
            val norm = value?.trim()?.lowercase() ?: return SHORT
            return entries.firstOrNull { it.id == norm } ?: when {
                "twin" in norm || "хвост" in norm && "два" in norm -> TWINTAILS
                "pony" in norm || "хвост" in norm -> PONYTAIL
                "braid" in norm || "кос" in norm -> BRAID
                "mohawk" in norm || "ирокез" in norm -> MOHAWK
                "curl" in norm || "кудр" in norm || "волн" in norm -> CURLY
                "side" in norm || "набок" in norm || "челк" in norm -> SIDE_SWEPT
                "split" in norm || "двух" in norm || "half" in norm -> SPLIT_TONE
                "long" in norm || "длин" in norm -> LONG
                "bob" in norm || "каре" in norm -> BOB
                "spik" in norm || "ёж" in norm || "messy" in norm -> SPIKY
                "hood" in norm || "капюш" in norm -> HOODED
                else -> SHORT
            }
        }
    }
}

enum class EyeStyleType(val id: String) {
    ANIME_SPARKLE("anime_sparkle"),
    CLASSIC("classic"),
    CYBER_GLOW("cyber_glow"),
    SHARP_CAT("sharp_cat"),
    MYSTIC("mystic"),
    MINIMAL("minimal");

    companion object {
        fun fromId(value: String?, fallbackStyle: SkinStyle): EyeStyleType {
            val norm = value?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == norm } ?: when {
                "anime" in norm || "sparkle" in norm || "аниме" in norm -> ANIME_SPARKLE
                "cyber" in norm || "glow" in norm || "неон" in norm -> CYBER_GLOW
                "cat" in norm || "sharp" in norm || "кош" in norm -> SHARP_CAT
                "mystic" in norm || "маг" in norm || "rune" in norm -> MYSTIC
                "min" in norm -> MINIMAL
                fallbackStyle == SkinStyle.ANIME || fallbackStyle == SkinStyle.CUTE -> ANIME_SPARKLE
                fallbackStyle == SkinStyle.CYBERPUNK -> CYBER_GLOW
                fallbackStyle == SkinStyle.FANTASY || fallbackStyle == SkinStyle.DARK -> MYSTIC
                fallbackStyle == SkinStyle.MINIMALIST -> MINIMAL
                else -> CLASSIC
            }
        }
    }
}

enum class ClothingTopType(val id: String) {
    HOODIE("hoodie"),
    JACKET("jacket"),
    TUNIC("tunic"),
    ARMOR("armor"),
    TSHIRT("tshirt"),
    COAT("coat"),
    CYBER_SUIT("cyber_suit"),
    SUIT("suit"),
    SWEATER("sweater"),
    DRESS_TOP("dress_top"),
    VEST("vest");

    companion object {
        fun fromId(value: String?): ClothingTopType {
            val norm = value?.trim()?.lowercase() ?: return HOODIE
            return entries.firstOrNull { it.id == norm } ?: when {
                "armor" in norm || "брон" in norm || "доспех" in norm || "лат" in norm -> ARMOR
                "cyber" in norm || "кибер" in norm || "экзо" in norm -> CYBER_SUIT
                "suit" in norm || "пиджак" in norm || "костюм" in norm || "смокинг" in norm -> SUIT
                "dress" in norm || "плать" in norm -> DRESS_TOP
                "sweater" in norm || "свитер" in norm || "джемпер" in norm -> SWEATER
                "vest" in norm || "жилет" in norm -> VEST
                "coat" in norm || "плащ" in norm || "пальто" in norm || "мант" in norm -> COAT
                "jacket" in norm || "курт" in norm || "бомбер" in norm -> JACKET
                "tunic" in norm || "туник" in norm || "рубах" in norm -> TUNIC
                "shirt" in norm || "футбол" in norm || "майк" in norm -> TSHIRT
                else -> HOODIE
            }
        }
    }
}

enum class ClothingPattern(val id: String) {
    SOLID("solid"),
    STRIPES("stripes"),
    CHECKERED("checkered"),
    RUNES("runes"),
    GRADIENT("gradient"),
    CYBER_CIRCUIT("cyber_circuit"),
    RIBBED("ribbed"),
    EMBLEM("emblem");

    companion object {
        fun fromId(value: String?): ClothingPattern {
            val norm = value?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == norm } ?: when {
                "strip" in norm || "полос" in norm -> STRIPES
                "check" in norm || "клет" in norm -> CHECKERED
                "rune" in norm || "рун" in norm || "узор" in norm -> RUNES
                "grad" in norm || "переход" in norm || "омбре" in norm -> GRADIENT
                "circuit" in norm || "схем" in norm || "техно" in norm -> CYBER_CIRCUIT
                "rib" in norm || "вяз" in norm -> RIBBED
                "emb" in norm || "герб" in norm || "знак" in norm -> EMBLEM
                else -> EMBLEM
            }
        }
    }
}

enum class ShoesStyle(val id: String) {
    SNEAKERS("sneakers"),
    BOOTS("boots"),
    ARMOR_GREAVES("armor_greaves"),
    CYBER_BOOTS("cyber_boots"),
    LOAFERS("loafers");

    companion object {
        fun fromId(value: String?): ShoesStyle {
            val norm = value?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == norm } ?: when {
                "armor" in norm || "лат" in norm || "понож" in norm -> ARMOR_GREAVES
                "cyber" in norm || "неон" in norm -> CYBER_BOOTS
                "boot" in norm || "сапог" in norm || "ботин" in norm -> BOOTS
                "loaf" in norm || "туф" in norm -> LOAFERS
                else -> SNEAKERS
            }
        }
    }
}

enum class FacialDetail(val id: String) {
    NONE("none"),
    FRECKLES("freckles"),
    SCAR("scar"),
    MARK("mark");

    companion object {
        fun fromId(value: String?): FacialDetail {
            val norm = value?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull { it.id == norm } ?: when {
                "freck" in norm || "веснуш" in norm -> FRECKLES
                "scar" in norm || "шрам" in norm -> SCAR
                "mark" in norm || "тату" in norm || "метк" in norm -> MARK
                else -> NONE
            }
        }
    }
}

enum class ExportResolution(val size: Int, val labelRu: String) {
    RES_64(64, "64×64 (Стандарт Java и Bedrock)"),
    RES_128(128, "128×128 HD (Bedrock Edition)")
}

data class HairSpec(
    val colorHex: String,
    val secondaryColorHex: String?,
    val style: HairStyleType,
    val details: List<String>
)

data class EyeSpec(
    val colorHex: String,
    val style: String,
    val eyeType: EyeStyleType = EyeStyleType.CLASSIC
)

data class ClothingSpec(
    val topColorHex: String,
    val topType: ClothingTopType,
    val bottomColorHex: String,
    val accentColorHex: String,
    val shoesColorHex: String,
    val hasBelt: Boolean,
    val hasZipper: Boolean,
    val hasCollar: Boolean,
    val pattern: ClothingPattern = ClothingPattern.EMBLEM,
    val shoesStyle: ShoesStyle = ShoesStyle.SNEAKERS
)

data class SkinSpecification(
    val title: String,
    val style: SkinStyle,
    val genderPresentation: GenderPresentation,
    val skinToneHex: String,
    val hair: HairSpec,
    val eyes: EyeSpec,
    val clothing: ClothingSpec,
    val accessories: List<String>,
    val modelType: SkinModelType,
    val outerLayer: Boolean,
    val palette: List<String>,
    val rawDescription: String,
    val facialDetail: FacialDetail = FacialDetail.NONE,
    val variantSeed: Int = 0
)

data class SavedSkin(
    val id: String,
    val name: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val modelType: SkinModelType,
    val style: SkinStyle,
    val outerLayer: Boolean,
    val description: String,
    val specJson: String,
    val pngPath: String
)
