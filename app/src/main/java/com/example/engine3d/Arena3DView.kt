package com.example.engine3d

import android.opengl.GLSurfaceView
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.GraphicsQuality

/**
 * Lifecycle-safe Jetpack Compose host for the OpenGL ES 3.0 3D Arena GLSurfaceView
 * with touch-pan support in Overview camera mode.
 */
@Composable
fun Arena3DSurface(
    matchState: Arena3DMatchState,
    graphicsQuality: GraphicsQuality,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val latestState = rememberUpdatedState(matchState)
    val latestQuality = rememberUpdatedState(graphicsQuality)

    val renderer = remember {
        Arena3DRenderer(
            stateProvider = { latestState.value },
            qualityProvider = { latestQuality.value }
        )
    }

    val glSurfaceView = remember {
        GLSurfaceView(context).apply {
            setEGLContextClientVersion(3)
            setRenderer(renderer)
            renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        }
    }

    DisposableEffect(glSurfaceView) {
        glSurfaceView.onResume()
        onDispose {
            glSurfaceView.onPause()
        }
    }

    Box(
        modifier = modifier.pointerInput(Unit) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                renderer.panOffsetX = (renderer.panOffsetX - dragAmount.x * 0.025f).coerceIn(-10f, 10f)
                renderer.panOffsetZ = (renderer.panOffsetZ - dragAmount.y * 0.025f).coerceIn(-7f, 7f)
            }
        }
    ) {
        AndroidView(
            factory = { glSurfaceView },
            modifier = Modifier.fillMaxSize()
        )
    }
}
