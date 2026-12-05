package com.example.utils

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object ColorUtils {

    fun normalizeHex(input: String?, fallback: String): String {
        val raw = input?.trim()?.removePrefix("#")?.uppercase() ?: return fallback
        if (raw.length == 3 && raw.all { it in '0'..'9' || it in 'A'..'F' }) {
            val r = raw[0]
            val g = raw[1]
            val b = raw[2]
            return "#$r$r$g$g$b$b"
        }
        if (raw.length == 6 && raw.all { it in '0'..'9' || it in 'A'..'F' }) {
            return "#$raw"
        }
        if (raw.length == 8 && raw.all { it in '0'..'9' || it in 'A'..'F' }) {
            return "#${raw.substring(2)}"
        }
        return fallback
    }

    fun parseArgb(hex: String, alpha: Int = 255): Int {
        val clean = normalizeHex(hex, "#347FFF").removePrefix("#")
        val r = clean.substring(0, 2).toInt(16)
        val g = clean.substring(2, 4).toInt(16)
        val b = clean.substring(4, 6).toInt(16)
        return (alpha.coerceIn(0, 255) shl 24) or
            (r shl 16) or
            (g shl 8) or
            b
    }

    fun toHex(argb: Int): String {
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return String.format("#%02X%02X%02X", r, g, b)
    }

    fun argb(a: Int, r: Int, g: Int, b: Int): Int {
        return (a.coerceIn(0, 255) shl 24) or
            (r.coerceIn(0, 255) shl 16) or
            (g.coerceIn(0, 255) shl 8) or
            b.coerceIn(0, 255)
    }

    fun adjustBrightness(argb: Int, factor: Float): Int {
        val a = (argb ushr 24) and 0xFF
        if (a == 0) return 0
        val r = (((argb ushr 16) and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        val g = (((argb ushr 8) and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        val b = ((argb and 0xFF) * factor).roundToInt().coerceIn(0, 255)
        return argb(a, r, g, b)
    }

    fun blend(colorA: Int, colorB: Int, ratioB: Float): Int {
        val t = ratioB.coerceIn(0f, 1f)
        val aA = (colorA ushr 24) and 0xFF
        val rA = (colorA ushr 16) and 0xFF
        val gA = (colorA ushr 8) and 0xFF
        val bA = colorA and 0xFF

        val aB = (colorB ushr 24) and 0xFF
        val rB = (colorB ushr 16) and 0xFF
        val gB = (colorB ushr 8) and 0xFF
        val bB = colorB and 0xFF

        val a = (aA + (aB - aA) * t).roundToInt()
        val r = (rA + (rB - rA) * t).roundToInt()
        val g = (gA + (gB - gA) * t).roundToInt()
        val b = (bA + (bB - bA) * t).roundToInt()
        return argb(a, r, g, b)
    }

    fun luminance(argb: Int): Float {
        val r = ((argb ushr 16) and 0xFF) / 255f
        val g = ((argb ushr 8) and 0xFF) / 255f
        val b = (argb and 0xFF) / 255f
        return 0.2126f * r + 0.7152f * g + 0.0722f * b
    }

    fun shiftHueSlightly(argb: Int, towardsCoolShadow: Boolean): Int {
        val a = (argb ushr 24) and 0xFF
        if (a == 0) return 0
        val r = (argb ushr 16) and 0xFF
        val g = (argb ushr 8) and 0xFF
        val b = argb and 0xFF
        return if (towardsCoolShadow) {
            argb(
                a,
                max(0, (r * 0.74f).roundToInt()),
                max(0, (g * 0.77f).roundToInt()),
                min(255, (b * 0.86f + 10).roundToInt())
            )
        } else {
            argb(
                a,
                min(255, (r * 1.14f + 14).roundToInt()),
                min(255, (g * 1.15f + 14).roundToInt()),
                min(255, (b * 1.12f + 12).roundToInt())
            )
        }
    }
}
