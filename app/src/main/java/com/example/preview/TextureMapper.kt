package com.example.preview

import com.example.texture.UVMapper
import com.example.texture.UvRect

data class NormalizedUv(
    val u0: Float,
    val v0: Float,
    val u1: Float,
    val v1: Float
)

object TextureMapper {

    fun toNormalizedUv(rect: UvRect, textureSize: Int = UVMapper.SKIN_SIZE): NormalizedUv {
        val inv = 1f / textureSize.toFloat()
        return NormalizedUv(
            u0 = rect.x * inv,
            v0 = rect.y * inv,
            u1 = rect.right * inv,
            v1 = rect.bottom * inv
        )
    }
}
