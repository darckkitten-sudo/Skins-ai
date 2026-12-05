package com.example.texture

import com.example.model.SkinModelType

enum class BodyPart(val labelRu: String, val isOuter: Boolean) {
    HEAD("Голова", false),
    HAT("Шляпа / Волосы (Внеш.)", true),
    TORSO("Торс", false),
    JACKET("Куртка (Внеш.)", true),
    RIGHT_ARM("Правая рука", false),
    RIGHT_SLEEVE("Правый рукав (Внеш.)", true),
    LEFT_ARM("Левая рука", false),
    LEFT_SLEEVE("Левый рукав (Внеш.)", true),
    RIGHT_LEG("Правая нога", false),
    RIGHT_PANTS("Правая штанина (Внеш.)", true),
    LEFT_LEG("Левая нога", false),
    LEFT_PANTS("Левая штанина (Внеш.)", true)
}

enum class CuboidFace(val labelRu: String) {
    TOP("Верх"),
    BOTTOM("Низ"),
    RIGHT("Право"),
    FRONT("Перед"),
    LEFT("Лево"),
    BACK("Зад")
}

data class UvRect(
    val x: Int,
    val y: Int,
    val width: Int,
    val height: Int
) {
    val right: Int get() = x + width
    val bottom: Int get() = y + height
}

data class PartUvMap(
    val top: UvRect,
    val bottom: UvRect,
    val right: UvRect,
    val front: UvRect,
    val left: UvRect,
    val back: UvRect
) {
    fun face(face: CuboidFace): UvRect = when (face) {
        CuboidFace.TOP -> top
        CuboidFace.BOTTOM -> bottom
        CuboidFace.RIGHT -> right
        CuboidFace.FRONT -> front
        CuboidFace.LEFT -> left
        CuboidFace.BACK -> back
    }

    fun allFaces(): List<UvRect> = listOf(top, bottom, right, front, left, back)
}

object UVMapper {

    const val SKIN_SIZE = 64

    val HEAD = PartUvMap(
        top = UvRect(8, 0, 8, 8),
        bottom = UvRect(16, 0, 8, 8),
        right = UvRect(0, 8, 8, 8),
        front = UvRect(8, 8, 8, 8),
        left = UvRect(16, 8, 8, 8),
        back = UvRect(24, 8, 8, 8)
    )

    val HAT = PartUvMap(
        top = UvRect(40, 0, 8, 8),
        bottom = UvRect(48, 0, 8, 8),
        right = UvRect(32, 8, 8, 8),
        front = UvRect(40, 8, 8, 8),
        left = UvRect(48, 8, 8, 8),
        back = UvRect(56, 8, 8, 8)
    )

    val TORSO = PartUvMap(
        top = UvRect(20, 16, 8, 4),
        bottom = UvRect(28, 16, 8, 4),
        right = UvRect(16, 20, 4, 12),
        front = UvRect(20, 20, 8, 12),
        left = UvRect(28, 20, 4, 12),
        back = UvRect(32, 20, 8, 12)
    )

    val JACKET = PartUvMap(
        top = UvRect(20, 32, 8, 4),
        bottom = UvRect(28, 32, 8, 4),
        right = UvRect(16, 36, 4, 12),
        front = UvRect(20, 36, 8, 12),
        left = UvRect(28, 36, 4, 12),
        back = UvRect(32, 36, 8, 12)
    )

    val RIGHT_LEG = PartUvMap(
        top = UvRect(4, 16, 4, 4),
        bottom = UvRect(8, 16, 4, 4),
        right = UvRect(0, 20, 4, 12),
        front = UvRect(4, 20, 4, 12),
        left = UvRect(8, 20, 4, 12),
        back = UvRect(12, 20, 4, 12)
    )

    val RIGHT_PANTS = PartUvMap(
        top = UvRect(4, 32, 4, 4),
        bottom = UvRect(8, 32, 4, 4),
        right = UvRect(0, 36, 4, 12),
        front = UvRect(4, 36, 4, 12),
        left = UvRect(8, 36, 4, 12),
        back = UvRect(12, 36, 4, 12)
    )

    val LEFT_LEG = PartUvMap(
        top = UvRect(20, 48, 4, 4),
        bottom = UvRect(24, 48, 4, 4),
        right = UvRect(16, 52, 4, 12),
        front = UvRect(20, 52, 4, 12),
        left = UvRect(24, 52, 4, 12),
        back = UvRect(28, 52, 4, 12)
    )

    val LEFT_PANTS = PartUvMap(
        top = UvRect(4, 48, 4, 4),
        bottom = UvRect(8, 48, 4, 4),
        right = UvRect(0, 52, 4, 12),
        front = UvRect(4, 52, 4, 12),
        left = UvRect(8, 52, 4, 12),
        back = UvRect(12, 52, 4, 12)
    )

    fun rightArm(model: SkinModelType): PartUvMap = armBox(40, 16, model.armWidth)
    fun rightSleeve(model: SkinModelType): PartUvMap = armBox(40, 32, model.armWidth)
    fun leftArm(model: SkinModelType): PartUvMap = armBox(32, 48, model.armWidth)
    fun leftSleeve(model: SkinModelType): PartUvMap = armBox(48, 48, model.armWidth)

    private fun armBox(baseX: Int, baseY: Int, w: Int): PartUvMap {
        val d = 4
        val h = 12
        return PartUvMap(
            top = UvRect(baseX + d, baseY, w, d),
            bottom = UvRect(baseX + d + w, baseY, w, d),
            right = UvRect(baseX, baseY + d, d, h),
            front = UvRect(baseX + d, baseY + d, w, h),
            left = UvRect(baseX + d + w, baseY + d, d, h),
            back = UvRect(baseX + d + w + d, baseY + d, w, h)
        )
    }

    fun getPartMap(part: BodyPart, model: SkinModelType): PartUvMap = when (part) {
        BodyPart.HEAD -> HEAD
        BodyPart.HAT -> HAT
        BodyPart.TORSO -> TORSO
        BodyPart.JACKET -> JACKET
        BodyPart.RIGHT_ARM -> rightArm(model)
        BodyPart.RIGHT_SLEEVE -> rightSleeve(model)
        BodyPart.LEFT_ARM -> leftArm(model)
        BodyPart.LEFT_SLEEVE -> leftSleeve(model)
        BodyPart.RIGHT_LEG -> RIGHT_LEG
        BodyPart.RIGHT_PANTS -> RIGHT_PANTS
        BodyPart.LEFT_LEG -> LEFT_LEG
        BodyPart.LEFT_PANTS -> LEFT_PANTS
    }

    fun allOuterRegions(model: SkinModelType): List<UvRect> = listOf(
        HAT,
        JACKET,
        rightSleeve(model),
        leftSleeve(model),
        RIGHT_PANTS,
        LEFT_PANTS
    ).flatMap { it.allFaces() }

    fun allBaseRegions(model: SkinModelType): List<UvRect> = listOf(
        HEAD,
        TORSO,
        rightArm(model),
        leftArm(model),
        RIGHT_LEG,
        LEFT_LEG
    ).flatMap { it.allFaces() }

    fun isInsideOuterLayer(x: Int, y: Int, model: SkinModelType): Boolean {
        return allOuterRegions(model).any { rect ->
            x >= rect.x && x < rect.right && y >= rect.y && y < rect.bottom
        }
    }
}
