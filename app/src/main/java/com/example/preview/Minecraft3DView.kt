package com.example.preview

import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.SkinModelType
import kotlin.math.hypot

@Composable
fun Minecraft3DPreview(
    skinBitmap: Bitmap,
    modelType: SkinModelType,
    outerLayer: Boolean,
    yawDegrees: Float,
    pitchDegrees: Float,
    zoomFactor: Float,
    autoRotate: Boolean,
    animatePose: Boolean,
    onRotateDelta: (dx: Float, dy: Float) -> Unit,
    onZoomDelta: (scaleFactor: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val renderer = remember { CharacterRenderer() }

    val glSurfaceView = remember(context) {
        var lastX = 0f
        var lastY = 0f
        var lastPinchDist = 0f

        object : GLSurfaceView(context) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.x
                        lastY = event.y
                        parent?.requestDisallowInterceptTouchEvent(true)
                        return true
                    }
                    MotionEvent.ACTION_POINTER_DOWN -> {
                        if (event.pointerCount >= 2) {
                            lastPinchDist = spacing(event)
                        }
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (event.pointerCount >= 2) {
                            val dist = spacing(event)
                            if (lastPinchDist > 10f && dist > 10f) {
                                onZoomDelta(dist / lastPinchDist)
                            }
                            lastPinchDist = dist
                        } else {
                            val dx = event.x - lastX
                            val dy = event.y - lastY
                            lastX = event.x
                            lastY = event.y
                            onRotateDelta(dx * 0.45f, dy * 0.35f)
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        lastPinchDist = 0f
                        parent?.requestDisallowInterceptTouchEvent(false)
                        return true
                    }
                }
                return super.onTouchEvent(event)
            }
        }.apply {
            setEGLContextClientVersion(2)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    LaunchedEffect(skinBitmap, modelType, outerLayer) {
        renderer.updateSkin(skinBitmap, modelType, outerLayer)
    }

    LaunchedEffect(yawDegrees, pitchDegrees, zoomFactor, autoRotate, animatePose) {
        renderer.yawDegrees = yawDegrees
        renderer.pitchDegrees = pitchDegrees
        renderer.zoomFactor = zoomFactor
        renderer.autoRotate = autoRotate
        renderer.animatePose = animatePose
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glSurfaceView.onPause()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun spacing(event: MotionEvent): Float {
    val dx = event.getX(0) - event.getX(1)
    val dy = event.getY(0) - event.getY(1)
    return hypot(dx, dy)
}
