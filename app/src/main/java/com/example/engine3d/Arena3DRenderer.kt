package com.example.engine3d

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.model.GraphicsQuality
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.abs
import kotlin.math.sin
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/**
 * Hardware-accelerated OpenGL ES 3.0 3D renderer for ProCircuit 26's angled top-down tactical CS2 arena.
 * Renders arena geometry, Bombsite A/B platforms, cover walls & crates, grounded shadows,
 * articulated 3D players with weapons & walking bob, bullet tracers, smoke clouds, and bomb indicator.
 */
class Arena3DRenderer(
    private val stateProvider: () -> Arena3DMatchState?,
    private val qualityProvider: () -> GraphicsQuality
) : GLSurfaceView.Renderer {

    private var programId: Int = 0
    private var uMvpLoc: Int = 0
    private var uModelLoc: Int = 0
    private var uColorLoc: Int = 0
    private var uLightDirLoc: Int = 0
    private var uAmbientLoc: Int = 0

    private lateinit var cubeVertexBuffer: FloatBuffer
    private lateinit var cubeNormalBuffer: FloatBuffer

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Smooth camera state
    private var camEyeX = 0f
    private var camEyeY = 26f
    private var camEyeZ = 21f
    private var camTargetX = 0f
    private var camTargetZ = 0f

    @Volatile
    var panOffsetX: Float = 0f
    @Volatile
    var panOffsetZ: Float = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.03f, 0.05f, 0.09f, 1.0f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        programId = createProgram(VERTEX_SHADER, FRAGMENT_SHADER)
        uMvpLoc = GLES30.glGetUniformLocation(programId, "uMvpMatrix")
        uModelLoc = GLES30.glGetUniformLocation(programId, "uModelMatrix")
        uColorLoc = GLES30.glGetUniformLocation(programId, "uColor")
        uLightDirLoc = GLES30.glGetUniformLocation(programId, "uLightDir")
        uAmbientLoc = GLES30.glGetUniformLocation(programId, "uAmbient")

        cubeVertexBuffer = createFloatBuffer(UNIT_CUBE_POSITIONS)
        cubeNormalBuffer = createFloatBuffer(UNIT_CUBE_NORMALS)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 44f, ratio, 1f, 120f)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        val state = stateProvider() ?: return
        val quality = qualityProvider()

        updateSmoothCamera(state)
        Matrix.setLookAtM(
            viewMatrix, 0,
            camEyeX, camEyeY, camEyeZ,
            camTargetX, 0f, camTargetZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        GLES30.glUseProgram(programId)
        GLES30.glUniform3f(uLightDirLoc, 0.42f, 0.85f, 0.34f)
        GLES30.glUniform1f(uAmbientLoc, if (quality == GraphicsQuality.LOW) 0.55f else 0.36f)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, cubeVertexBuffer)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 0, cubeNormalBuffer)

        // 1. Arena Base Floor Slab
        drawBox(0f, -0.25f, 0f, 41.4f, 0.5f, 29.4f, 0.08f, 0.11f, 0.17f, 1.0f)

        // Subtle Tactical Grid Lines on Floor
        val lines = quality.gridLines
        for (i in -lines / 2..lines / 2) {
            val gx = i * (38f / lines)
            drawBox(gx, 0.01f, 0f, 0.08f, 0.02f, 28f, 0.12f, 0.17f, 0.25f, 0.65f)
        }
        for (j in -(lines / 3)..(lines / 3)) {
            val gz = j * (26f / (lines * 0.7f))
            drawBox(0f, 0.01f, gz, 40f, 0.02f, 0.08f, 0.12f, 0.17f, 0.25f, 0.65f)
        }

        // 2. Arena Walls, Elevated Sites, Bunkers & Crates + Contact Shadows
        for (box in Arena3DMatchEngine.arenaBoxes) {
            if (quality.shadowDetail && !box.isSiteMarker && box.sy > 0.5f) {
                drawBox(box.cx + 0.35f, 0.02f, box.cz + 0.35f, box.sx + 0.2f, 0.02f, box.sz + 0.2f, 0.02f, 0.03f, 0.05f, 0.45f)
            }
            drawBox(box.cx, box.cy, box.cz, box.sx, box.sy, box.sz, box.r, box.g, box.b, 1.0f)
        }

        // 3. Articulated 3D Players (CT = Teal/Cyan, T = Amber/Crimson, User = Bright Emerald Halo)
        for (p in state.players) {
            drawPlayer3D(p, state.isPlayerCT, quality.shadowDetail)
        }

        // 4. Planted Bomb 3D Model (Pulsing Red Core)
        if (state.bombPlanted) {
            val pulse = 0.55f + 0.45f * abs(sin(state.bombTimerSeconds * 6f))
            drawBox(state.bombX, 0.22f, state.bombZ, 0.7f, 0.35f, 0.55f, 0.95f * pulse, 0.15f, 0.15f, 1.0f)
            drawBox(state.bombX, 0.04f, state.bombZ, 1.8f, 0.03f, 1.8f, 0.95f, 0.2f, 0.2f, 0.32f * pulse)
        }

        // 5. Bullet Tracers
        for (t in state.tracers) {
            val mx = (t.x1 + t.x2) * 0.5f
            val mz = (t.z1 + t.z2) * 0.5f
            val dx = t.x2 - t.x1
            val dz = t.z2 - t.z1
            val len = kotlin.math.hypot(dx, dz).coerceAtLeast(0.2f)
            val angleDeg = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble())).toFloat()
            val alpha = (t.ttl / 0.22f).coerceIn(0.2f, 1.0f)
            if (t.isAlly) {
                drawRotatedBox(mx, 1.25f, mz, 0.10f, 0.08f, len, angleDeg, 0.18f, 0.96f, 0.85f, alpha)
            } else {
                drawRotatedBox(mx, 1.25f, mz, 0.10f, 0.08f, len, angleDeg, 0.98f, 0.36f, 0.24f, alpha)
            }
        }

        // 6. Volumetric-style Smoke Clouds
        for (s in state.smokes) {
            val alpha = (s.ttl / 14f).coerceIn(0.18f, 0.52f)
            val rad = s.radius * (0.85f + 0.15f * quality.particleMultiplier)
            drawBox(s.x, 1.15f, s.z, rad, 2.2f, rad, 0.62f, 0.70f, 0.78f, alpha)
        }

        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
    }

    private fun drawPlayer3D(p: Player3DState, isPlayerCT: Boolean, showShadow: Boolean) {
        val isCT = if (p.isAlly) isPlayerCT else !isPlayerCT
        val bodyR: Float
        val bodyG: Float
        val bodyB: Float
        when {
            p.isUser -> {
                bodyR = 0.08f; bodyG = 0.82f; bodyB = 0.56f // Signature Pro Emerald
            }
            p.isAlly -> {
                bodyR = 0.14f; bodyG = 0.68f; bodyB = 0.86f // Ally Tactical Cyan
            }
            else -> {
                bodyR = 0.92f; bodyG = 0.26f; bodyB = 0.24f // Enemy Crimson
            }
        }

        if (!p.isAlive) {
            // Flat tactical eliminated marker
            drawBox(p.x, 0.06f, p.z, 0.95f, 0.10f, 0.95f, bodyR * 0.45f, bodyG * 0.45f, bodyB * 0.45f, 0.65f)
            return
        }

        val bob = abs(sin(p.walkPhase)) * 0.14f
        val yawDeg = Math.toDegrees(p.yawRad.toDouble()).toFloat()

        // Contact shadow
        if (showShadow) {
            drawBox(p.x + 0.15f, 0.02f, p.z + 0.15f, 1.05f, 0.02f, 1.05f, 0.01f, 0.02f, 0.04f, 0.52f)
        }

        // User selection ring on ground
        if (p.isUser) {
            drawBox(p.x, 0.04f, p.z, 1.85f, 0.03f, 1.85f, 0.08f, 0.92f, 0.65f, 0.48f)
        }

        // Legs
        drawRotatedBox(p.x, 0.35f + bob * 0.5f, p.z, 0.58f, 0.70f, 0.42f, yawDeg, 0.14f, 0.18f, 0.24f, 1.0f)
        // Armored Torso
        drawRotatedBox(p.x, 1.05f + bob, p.z, 0.74f, 0.82f, 0.48f, yawDeg, bodyR, bodyG, bodyB, 1.0f)
        // Head + Helmet
        drawRotatedBox(p.x, 1.72f + bob, p.z, 0.46f, 0.46f, 0.46f, yawDeg, 0.88f, 0.80f, 0.72f, 1.0f)
        drawRotatedBox(p.x, 1.84f + bob, p.z, 0.50f, 0.24f, 0.50f, yawDeg, if (isCT) 0.16f else 0.55f, if (isCT) 0.34f else 0.36f, if (isCT) 0.52f else 0.16f, 1.0f)

        // Held Weapon (AWP has long barrel, Rifle medium, Pistol compact)
        val weaponLen = when (p.weapon) {
            ArenaWeaponType.AWP -> 1.55f
            ArenaWeaponType.RIFLE -> 1.15f
            ArenaWeaponType.PISTOL -> 0.55f
        }
        val fx = kotlin.math.sin(p.yawRad) * (0.48f + weaponLen * 0.35f)
        val fz = kotlin.math.cos(p.yawRad) * (0.48f + weaponLen * 0.35f)
        drawRotatedBox(p.x + fx, 1.15f + bob, p.z + fz, 0.14f, 0.16f, weaponLen, yawDeg, 0.18f, 0.20f, 0.24f, 1.0f)
    }

    private fun updateSmoothCamera(state: Arena3DMatchState) {
        val (targetEyeX, targetEyeY, targetEyeZ, lookX, lookZ) = when (state.cameraFocus) {
            CameraFocusMode.OVERVIEW -> CameraPose(panOffsetX, 27.5f, 22.5f + panOffsetZ, panOffsetX, panOffsetZ)
            CameraFocusMode.SITE_A -> CameraPose(-12.5f, 16.5f, 8.5f, -12.2f, -5.2f)
            CameraFocusMode.SITE_B -> CameraPose(12.5f, 16.5f, 8.5f, 12.2f, -5.2f)
            CameraFocusMode.MID -> CameraPose(0f, 17.0f, 13.5f, 0f, 0f)
            CameraFocusMode.FOLLOW_PLAYER -> {
                val u = state.userPlayer
                CameraPose(u.x, 15.5f, u.z + 12.5f, u.x, u.z)
            }
        }
        val lerp = 0.09f
        camEyeX += (targetEyeX - camEyeX) * lerp
        camEyeY += (targetEyeY - camEyeY) * lerp
        camEyeZ += (targetEyeZ - camEyeZ) * lerp
        camTargetX += (lookX - camTargetX) * lerp
        camTargetZ += (lookZ - camTargetZ) * lerp
    }

    private data class CameraPose(
        val eyeX: Float,
        val eyeY: Float,
        val eyeZ: Float,
        val lookX: Float,
        val lookZ: Float
    )

    private fun drawBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy, cz)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniform4f(uColorLoc, r, g, b, a)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 36)
    }

    private fun drawRotatedBox(
        cx: Float, cy: Float, cz: Float,
        sx: Float, sy: Float, sz: Float,
        yawDeg: Float,
        r: Float, g: Float, b: Float, a: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, cx, cy, cz)
        Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniform4f(uColorLoc, r, g, b, a)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 36)
    }

    private fun createFloatBuffer(data: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(data.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
            put(data)
            position(0)
        }

    private fun createProgram(vs: String, fs: String): Int {
        val vShader = compileShader(GLES30.GL_VERTEX_SHADER, vs)
        val fShader = compileShader(GLES30.GL_FRAGMENT_SHADER, fs)
        val prog = GLES30.glCreateProgram()
        GLES30.glAttachShader(prog, vShader)
        GLES30.glAttachShader(prog, fShader)
        GLES30.glLinkProgram(prog)
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, src)
        GLES30.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """#version 300 es
            layout(location = 0) in vec3 aPosition;
            layout(location = 1) in vec3 aNormal;
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            out vec3 vNormal;
            void main() {
                vNormal = normalize(mat3(uModelMatrix) * aNormal);
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """#version 300 es
            precision mediump float;
            in vec3 vNormal;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform float uAmbient;
            out vec4 fragColor;
            void main() {
                float diff = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
                float light = clamp(uAmbient + diff * 0.72, 0.25, 1.15);
                fragColor = vec4(uColor.rgb * light, uColor.a);
            }
        """

        // Unit cube centered at origin [-0.5, 0.5]^3 (36 vertices)
        private val UNIT_CUBE_POSITIONS = floatArrayOf(
            // Front (+Z)
            -0.5f, -0.5f,  0.5f,  0.5f, -0.5f,  0.5f,  0.5f,  0.5f,  0.5f,
            -0.5f, -0.5f,  0.5f,  0.5f,  0.5f,  0.5f, -0.5f,  0.5f,  0.5f,
            // Back (-Z)
             0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f,  0.5f, -0.5f,
             0.5f, -0.5f, -0.5f, -0.5f,  0.5f, -0.5f,  0.5f,  0.5f, -0.5f,
            // Top (+Y)
            -0.5f,  0.5f,  0.5f,  0.5f,  0.5f,  0.5f,  0.5f,  0.5f, -0.5f,
            -0.5f,  0.5f,  0.5f,  0.5f,  0.5f, -0.5f, -0.5f,  0.5f, -0.5f,
            // Bottom (-Y)
            -0.5f, -0.5f, -0.5f,  0.5f, -0.5f, -0.5f,  0.5f, -0.5f,  0.5f,
            -0.5f, -0.5f, -0.5f,  0.5f, -0.5f,  0.5f, -0.5f, -0.5f,  0.5f,
            // Right (+X)
             0.5f, -0.5f,  0.5f,  0.5f, -0.5f, -0.5f,  0.5f,  0.5f, -0.5f,
             0.5f, -0.5f,  0.5f,  0.5f,  0.5f, -0.5f,  0.5f,  0.5f,  0.5f,
            // Left (-X)
            -0.5f, -0.5f, -0.5f, -0.5f, -0.5f,  0.5f, -0.5f,  0.5f,  0.5f,
            -0.5f, -0.5f, -0.5f, -0.5f,  0.5f,  0.5f, -0.5f,  0.5f, -0.5f
        )

        private val UNIT_CUBE_NORMALS = floatArrayOf(
            0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,   0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,
            0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,  0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
            0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,   0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,
            0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f,  0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f,
            1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,   1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,
            -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,  -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f
        )
    }
}
