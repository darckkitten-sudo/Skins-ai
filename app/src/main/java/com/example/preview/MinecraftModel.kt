package com.example.preview

import com.example.model.SkinModelType
import com.example.texture.PartUvMap
import com.example.texture.UVMapper

data class CuboidBox(
    val name: String,
    val minX: Float,
    val minY: Float,
    val minZ: Float,
    val maxX: Float,
    val maxY: Float,
    val maxZ: Float,
    val uvMap: PartUvMap,
    val isOuter: Boolean,
    val pivotX: Float = 0f,
    val pivotY: Float = 0f,
    val pivotZ: Float = 0f
)

data class CuboidMeshData(
    val box: CuboidBox,
    val positions: FloatArray,
    val normals: FloatArray,
    val uvs: FloatArray,
    val indices: ShortArray
)

object MinecraftModel {

    fun buildBoxes(modelType: SkinModelType, includeOuterLayer: Boolean): List<CuboidBox> {
        val armW = modelType.armWidth.toFloat()
        val boxes = mutableListOf<CuboidBox>()

        // Base Layer Cuboids (1 unit = 1 pixel, centered vertically around y = 0)
        boxes += CuboidBox(
            name = "head",
            minX = -4f, minY = 8f, minZ = -4f,
            maxX = 4f, maxY = 16f, maxZ = 4f,
            uvMap = UVMapper.HEAD,
            isOuter = false,
            pivotY = 8f
        )
        boxes += CuboidBox(
            name = "torso",
            minX = -4f, minY = -4f, minZ = -2f,
            maxX = 4f, maxY = 8f, maxZ = 2f,
            uvMap = UVMapper.TORSO,
            isOuter = false
        )
        boxes += CuboidBox(
            name = "right_arm",
            minX = -4f - armW, minY = -4f, minZ = -2f,
            maxX = -4f, maxY = 8f, maxZ = 2f,
            uvMap = UVMapper.rightArm(modelType),
            isOuter = false,
            pivotX = -4f, pivotY = 6f
        )
        boxes += CuboidBox(
            name = "left_arm",
            minX = 4f, minY = -4f, minZ = -2f,
            maxX = 4f + armW, maxY = 8f, maxZ = 2f,
            uvMap = UVMapper.leftArm(modelType),
            isOuter = false,
            pivotX = 4f, pivotY = 6f
        )
        boxes += CuboidBox(
            name = "right_leg",
            minX = -4f, minY = -16f, minZ = -2f,
            maxX = 0f, maxY = -4f, maxZ = 2f,
            uvMap = UVMapper.RIGHT_LEG,
            isOuter = false,
            pivotX = -2f, pivotY = -4f
        )
        boxes += CuboidBox(
            name = "left_leg",
            minX = 0f, minY = -16f, minZ = -2f,
            maxX = 4f, maxY = -4f, maxZ = 2f,
            uvMap = UVMapper.LEFT_LEG,
            isOuter = false,
            pivotX = 2f, pivotY = -4f
        )

        if (includeOuterLayer) {
            val hPad = 0.5f
            val bPad = 0.25f
            boxes += CuboidBox(
                name = "hat",
                minX = -4f - hPad, minY = 8f - hPad, minZ = -4f - hPad,
                maxX = 4f + hPad, maxY = 16f + hPad, maxZ = 4f + hPad,
                uvMap = UVMapper.HAT,
                isOuter = true,
                pivotY = 8f
            )
            boxes += CuboidBox(
                name = "jacket",
                minX = -4f - bPad, minY = -4f - bPad, minZ = -2f - bPad,
                maxX = 4f + bPad, maxY = 8f + bPad, maxZ = 2f + bPad,
                uvMap = UVMapper.JACKET,
                isOuter = true
            )
            boxes += CuboidBox(
                name = "right_sleeve",
                minX = -4f - armW - bPad, minY = -4f - bPad, minZ = -2f - bPad,
                maxX = -4f + bPad, maxY = 8f + bPad, maxZ = 2f + bPad,
                uvMap = UVMapper.rightSleeve(modelType),
                isOuter = true,
                pivotX = -4f, pivotY = 6f
            )
            boxes += CuboidBox(
                name = "left_sleeve",
                minX = 4f - bPad, minY = -4f - bPad, minZ = -2f - bPad,
                maxX = 4f + armW + bPad, maxY = 8f + bPad, maxZ = 2f + bPad,
                uvMap = UVMapper.leftSleeve(modelType),
                isOuter = true,
                pivotX = 4f, pivotY = 6f
            )
            boxes += CuboidBox(
                name = "right_pants",
                minX = -4f - bPad, minY = -16f - bPad, minZ = -2f - bPad,
                maxX = 0f + bPad, maxY = -4f + bPad, maxZ = 2f + bPad,
                uvMap = UVMapper.RIGHT_PANTS,
                isOuter = true,
                pivotX = -2f, pivotY = -4f
            )
            boxes += CuboidBox(
                name = "left_pants",
                minX = 0f - bPad, minY = -16f - bPad, minZ = -2f - bPad,
                maxX = 4f + bPad, maxY = -4f + bPad, maxZ = 2f + bPad,
                uvMap = UVMapper.LEFT_PANTS,
                isOuter = true,
                pivotX = 2f, pivotY = -4f
            )
        }

        return boxes
    }

    fun buildMesh(box: CuboidBox): CuboidMeshData {
        val x0 = box.minX
        val y0 = box.minY
        val z0 = box.minZ
        val x1 = box.maxX
        val y1 = box.maxY
        val z1 = box.maxZ

        val pos = ArrayList<Float>(24 * 3)
        val norm = ArrayList<Float>(24 * 3)
        val uvs = ArrayList<Float>(24 * 2)
        val idx = ArrayList<Short>(36)

        fun addQuad(
            p0: Triple<Float, Float, Float>,
            p1: Triple<Float, Float, Float>,
            p2: Triple<Float, Float, Float>,
            p3: Triple<Float, Float, Float>,
            nx: Float, ny: Float, nz: Float,
            uv: NormalizedUv
        ) {
            val baseIndex = (pos.size / 3).toShort()
            listOf(p0, p1, p2, p3).forEach { (px, py, pz) ->
                pos.add(px); pos.add(py); pos.add(pz)
                norm.add(nx); norm.add(ny); norm.add(nz)
            }
            // Top-Left, Bottom-Left, Bottom-Right, Top-Right
            uvs.add(uv.u0); uvs.add(uv.v0)
            uvs.add(uv.u0); uvs.add(uv.v1)
            uvs.add(uv.u1); uvs.add(uv.v1)
            uvs.add(uv.u1); uvs.add(uv.v0)

            idx.add(baseIndex)
            idx.add((baseIndex + 1).toShort())
            idx.add((baseIndex + 2).toShort())
            idx.add(baseIndex)
            idx.add((baseIndex + 2).toShort())
            idx.add((baseIndex + 3).toShort())
        }

        // Front (+Z)
        addQuad(
            Triple(x0, y1, z1), Triple(x0, y0, z1), Triple(x1, y0, z1), Triple(x1, y1, z1),
            0f, 0f, 1f, TextureMapper.toNormalizedUv(box.uvMap.front)
        )
        // Back (-Z)
        addQuad(
            Triple(x1, y1, z0), Triple(x1, y0, z0), Triple(x0, y0, z0), Triple(x0, y1, z0),
            0f, 0f, -1f, TextureMapper.toNormalizedUv(box.uvMap.back)
        )
        // Right (-X)
        addQuad(
            Triple(x0, y1, z0), Triple(x0, y0, z0), Triple(x0, y0, z1), Triple(x0, y1, z1),
            -1f, 0f, 0f, TextureMapper.toNormalizedUv(box.uvMap.right)
        )
        // Left (+X)
        addQuad(
            Triple(x1, y1, z1), Triple(x1, y0, z1), Triple(x1, y0, z0), Triple(x1, y1, z0),
            1f, 0f, 0f, TextureMapper.toNormalizedUv(box.uvMap.left)
        )
        // Top (+Y)
        addQuad(
            Triple(x0, y1, z0), Triple(x0, y1, z1), Triple(x1, y1, z1), Triple(x1, y1, z0),
            0f, 1f, 0f, TextureMapper.toNormalizedUv(box.uvMap.top)
        )
        // Bottom (-Y)
        addQuad(
            Triple(x0, y0, z1), Triple(x0, y0, z0), Triple(x1, y0, z0), Triple(x1, y0, z1),
            0f, -1f, 0f, TextureMapper.toNormalizedUv(box.uvMap.bottom)
        )

        return CuboidMeshData(
            box = box,
            positions = pos.toFloatArray(),
            normals = norm.toFloatArray(),
            uvs = uvs.toFloatArray(),
            indices = idx.toShortArray()
        )
    }
}
