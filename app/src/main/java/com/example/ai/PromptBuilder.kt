package com.example.ai

import com.example.model.SkinModelType
import com.example.model.SkinStyle

object PromptBuilder {

    val systemInstruction: String = """
        You are an expert Minecraft skin designer and pixel-art color director.
        Your job is to convert any character description (in Russian or English) into a rich, detailed structured JSON specification for a local Minecraft 64x64 pixel texture engine.
        Rules:
        1. Output ONLY valid JSON matching the exact schema.
        2. Choose harmonious, vivid, intentional hex colors (#RRGGBB) with strong contrast between skin tone, hair, secondary hair highlights, eyes, top, bottom, accent, and shoes.
        3. Avoid muddy gray unless specifically requested; use rich dark navy, slate, pastel, metallic, or neon accents tailored to the style.
        4. "title" must be a concise, evocative Russian name for the skin (2-4 words).
        5. Pick the most fitting hair.style (short, long, twintails, bob, spiky, hooded, split_tone, braid, mohawk, ponytail, curly, side_swept), eyes.eyeType (anime_sparkle, classic, cyber_glow, sharp_cat, mystic, minimal), clothing.topType (hoodie, jacket, tunic, armor, tshirt, coat, cyber_suit, suit, sweater, dress_top, vest), clothing.pattern (solid, stripes, checkered, runes, gradient, cyber_circuit, ribbed, emblem), and clothing.shoesStyle (sneakers, boots, armor_greaves, cyber_boots, loafers).
        6. "facialDetail" can be "none", "freckles", "scar", or "mark" if implied by the character.
        7. "accessories" should use canonical tokens when applicable from: "crown", "cat_ears", "halo", "wings", "visor", "headphones", "hair_clip", "scarf", "horns", "glasses", "gloves", "cape_clasp", "backpack", "bandana".
        8. Respect the requested visual style and arm model ("classic" or "slim").
        9. If a variation seed > 0 is provided, produce a fresh, noticeably distinct interpretation (different color shade harmony, clothing pattern, or hair parting) while staying true to the user's description.
    """.trimIndent()

    fun buildPrompt(
        description: String,
        style: SkinStyle,
        modelType: SkinModelType,
        outerLayer: Boolean,
        preferredAccentHex: String? = null,
        variantSeed: Int = 0
    ): String {
        val accentHint = if (!preferredAccentHex.isNullOrBlank()) {
            "\nPreferred accent color hint: $preferredAccentHex"
        } else {
            ""
        }
        val variationHint = if (variantSeed > 0) {
            "\nCreative variation #$variantSeed requested: introduce a distinct alternative palette balance, pattern, or hair/outfit detail."
        } else {
            ""
        }
        return """
            Design a detailed Minecraft character skin specification from this user description:
            "$description"

            Selected visual style: ${style.id} (${style.labelRu} - ${style.hintRu})
            Selected arm model: ${modelType.id}
            Outer 3D overlay layer enabled: $outerLayer$accentHint$variationHint

            Specify skin tone, primary & optional secondary hair colors, exact hair silhouette, eye color & eye style, facial detail, clothing top type & pattern, pants, accent trim, shoe style & color, belt/zipper/collar flags, and canonical accessories.
        """.trimIndent()
    }
}
