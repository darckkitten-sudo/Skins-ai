package com.example.preview

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.model.SkinModelType
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin

class CharacterRenderer : GLSurfaceView.Renderer {

    @Volatile var yawDegrees: Float = 24f
    @Volatile var pitchDegrees: Float = 12f
    @Volatile var zoomFactor: Float = 1.0f
    @Volatile var autoRotate: Boolean = false
    @Volatile var animatePose: Boolean = true

    private var pendingBitmap: Bitmap? = null
    private var textureDirty = false
    private var textureId = 0

    private var currentModelType: SkinModelType = SkinModelType.CLASSIC
    private var currentOuterLayer: Boolean = true
    private var meshDirty = true

    private var programId = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var aUvLoc = 0
    private var uMvpMatrixLoc = 0
    private var uModelMatrixLoc = 0
    private var uTextureLoc = 0

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val baseModelMatrix = FloatArray(16)
    private val partMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var aspectRatio = 1f
    private var animTime = 0f
    private var lastFrameNanos = 0L

    private data class GlMesh(
        val box: CuboidBox,
        val posBuffer: FloatBuffer,
        val normBuffer: FloatBuffer,
        val uvBuffer: FloatBuffer,
        val idxBuffer: ShortBuffer,
        val indexCount: Int
    )

    private var meshes: List<GlMesh> = emptyList()

    fun updateSkin(bitmap: Bitmap, modelType: SkinModelType, outerLayer: Boolean) {
        synchronized(this) {
            pendingBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, false)
            textureDirty = true
            if (currentModelType != modelType || currentOuterLayer != outerLayer) {
                currentModelType = modelType
                currentOuterLayer = outerLayer
                meshDirty = true
            }
        }
    }

    fun updateModelOptions(modelType: SkinModelType, outerLayer: Boolean) {
        synchronized(this) {
            if (currentModelType != modelType || currentOuterLayer != outerLayer) {
                currentModelType = modelType
                currentOuterLayer = outerLayer
                meshDirty = true
            }
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.025f, 0.042f, 0.095f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthFunc(GLES20.GL_LEQUAL)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        programId = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        aPositionLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")
        aUvLoc = GLES20.glGetAttribLocation(programId, "aUv")
        uMvpMatrixLoc = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uTextureLoc = GLES20.glGetUniformLocation(programId, "uTexture")

        val texIds = IntArray(1)
        GLES20.glGenTextures(1, texIds, 0)
        textureId = texIds[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        meshDirty = true
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        aspectRatio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 36f, aspectRatio, 1f, 200f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos).coerceIn(0L, 100_000_000L)) / 1_000_000_000f
        lastFrameNanos = now

        if (autoRotate) {
            yawDegrees = (yawDegrees + dt * 38f) % 360f
        }
        if (animatePose) {
            animTime += dt * 2.2f
        }

        val bitmapToUpload: Bitmap?
        val rebuildMeshes: Boolean
        val modelTypeSnapshot: SkinModelType
        val outerSnapshot: Boolean

        synchronized(this) {
            bitmapToUpload = if (textureDirty) pendingBitmap else null
            textureDirty = false
            rebuildMeshes = meshDirty
            meshDirty = false
            modelTypeSnapshot = currentModelType
            outerSnapshot = currentOuterLayer
        }

        if (bitmapToUpload != null) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmapToUpload, 0)
            bitmapToUpload.recycle()
        }

        if (rebuildMeshes) {
            meshes = MinecraftModel.buildBoxes(modelTypeSnapshot, outerSnapshot).map { box ->
                val data = MinecraftModel.buildMesh(box)
                GlMesh(
                    box = box,
                    posBuffer = toFloatBuffer(data.positions),
                    normBuffer = toFloatBuffer(data.normals),
                    uvBuffer = toFloatBuffer(data.uvs),
                    idxBuffer = toShortBuffer(data.indices),
                    indexCount = data.indices.size
                )
            }
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        if (meshes.isEmpty() || textureId == 0) return

        val cameraDist = (56f / zoomFactor.coerceIn(0.6f, 2.2f))
        Matrix.setLookAtM(viewMatrix, 0, 0f, 1.5f, cameraDist, 0f, 0.5f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        Matrix.setIdentityM(baseModelMatrix, 0)
        Matrix.rotateM(baseModelMatrix, 0, pitchDegrees.coerceIn(-65f, 65f), 1f, 0f, 0f)
        Matrix.rotateM(baseModelMatrix, 0, yawDegrees, 0f, 1f, 0f)

        GLES20.glUseProgram(programId)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(uTextureLoc, 0)

        val swing = if (animatePose) sin(animTime) * 6.5f else 0f
        val headBob = if (animatePose) sin(animTime * 0.5f) * 2.5f else 0f

        // Render base layer first with culling, then outer layer without culling so inner sides remain visible
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        meshes.filter { !it.box.isOuter }.forEach { drawMesh(it, swing, headBob) }

        GLES20.glDisable(GLES20.GL_CULL_FACE)
        meshes.filter { it.box.isOuter }.forEach { drawMesh(it, swing, headBob) }
    }

    private fun drawMesh(mesh: GlMesh, swing: Float, headBob: Float) {
        val box = mesh.box
        System.arraycopy(baseModelMatrix, 0, partMatrix, 0, 16)

        val angleX = when (box.name) {
            "right_arm", "right_sleeve" -> swing
            "left_arm", "left_sleeve" -> -swing
            "right_leg", "right_pants" -> -swing * 0.7f
            "left_leg", "left_pants" -> swing * 0.7f
            else -> 0f
        }
        val angleY = if (box.name == "head" || box.name == "hat") headBob else 0f

        if (angleX != 0f || angleY != 0f) {
            Matrix.translateM(partMatrix, 0, box.pivotX, box.pivotY, box.pivotZ)
            if (angleY != 0f) Matrix.rotateM(partMatrix, 0, angleY, 0f, 1f, 0f)
            if (angleX != 0f) Matrix.rotateM(partMatrix, 0, angleX, 1f, 0f, 0f)
            Matrix.translateM(partMatrix, 0, -box.pivotX, -box.pivotY, -box.pivotZ)
        }

        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, partMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, partMatrix, 0)

        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.posBuffer)

        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 0, mesh.normBuffer)

        GLES20.glEnableVertexAttribArray(aUvLoc)
        GLES20.glVertexAttribPointer(aUvLoc, 2, GLES20.GL_FLOAT, false, 0, mesh.uvBuffer)

        GLES20.glDrawElements(
            GLES20.GL_TRIANGLES,
            mesh.indexCount,
            GLES20.GL_UNSIGNED_SHORT,
            mesh.idxBuffer
        )
    }

    private fun toFloatBuffer(arr: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(arr)
                position(0)
            }

    private fun toShortBuffer(arr: ShortArray): ShortBuffer =
        ByteBuffer.allocateDirect(arr.size * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer()
            .apply {
                put(arr)
                position(0)
            }

    private fun createProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexSrc)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSrc)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vs)
        GLES20.glAttachShader(program, fs)
        GLES20.glLinkProgram(program)
        return program
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, source)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aUv;
            varying vec2 vUv;
            varying vec3 vWorldNormal;
            void main() {
                vUv = aUv;
                vWorldNormal = normalize(mat3(uModelMatrix) * aNormal);
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform sampler2D uTexture;
            varying vec2 vUv;
            varying vec3 vWorldNormal;
            void main() {
                vec4 texColor = texture2D(uTexture, vUv);
                if (texColor.a < 0.05) {
                    discard;
                }
                vec3 lightDir = normalize(vec3(0.45, 0.75, 0.65));
                float diff = max(dot(normalize(vWorldNormal), lightDir), 0.0);
                float shade = 0.72 + 0.32 * diff;
                gl_FragColor = vec4(texColor.rgb * shade, texColor.a);
            }
        """
    }
}
