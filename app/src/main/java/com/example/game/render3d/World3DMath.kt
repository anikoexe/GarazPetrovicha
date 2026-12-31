package com.example.game.render3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.game.model.PartType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

const val LAYER_OUTSIDE = 0
const val LAYER_ROOM_SHELL = 1
const val LAYER_FLOOR_DECALS = 2
const val LAYER_OBJECTS = 3
const val LAYER_XRAY = 4

val CARTOON_INK = Color(0xFF1B1424)

data class Vec3(val x: Float, val y: Float, val z: Float)

data class CamVertexUV(
    val x: Float,
    val y: Float,
    val z: Float,
    val u: Float,
    val v: Float
)

sealed class FocusedTarget(val label: String, val subLabel: String) {
    data class CarPart(val partType: PartType, val labelText: String, val hint: String) :
        FocusedTarget(labelText, hint)
    data object HoodLatch : FocusedTarget("Капот машины", "Открыть / закрыть капот")
    data object LiftLever : FocusedTarget("Пульт подъёмника", "Поднять / опустить машину")
    data object Grandpa : FocusedTarget("Дед Петрович", "Поговорить / Чокнуться")
    data object MoonshineStill : FocusedTarget("Медный аппарат Деда", "Поддать жару / Слить партию")
    data object Workbench : FocusedTarget("Верстак и Тюнинг", "Инструменты, покраска и тюнинг")
    data class CustomerHotspot(val title: String, val actionHint: String) :
        FocusedTarget(title, actionHint)
    data object GarageGate : FocusedTarget("Ворота бокса №2", "Загнать машину соседа на халтурку")
    data class DeliveryCrate(val title: String, val sub: String) :
        FocusedTarget(title, sub)
    data class HiredWorkerNpc(val workerName: String, val roleLabel: String) :
        FocusedTarget(workerName, roleLabel)
    data object FuseBox : FocusedTarget("Электрощиток гаража", "Переключить автоматы света")
    data object OilSpill : FocusedTarget("Лужа отработки", "Засыпать опилками и убрать!")
}

/**
 * Projected 3D polygon with:
 * - Explicit [renderLayer] & [depthBias] so floors, shadows, decals, windows, and wheels NEVER clip crookedly!
 * - Exact clipped world-space UV coordinates for perspective-locked textures.
 * - Stylized cartoon cel-shading flags ([specular], [isGlass], [isShadedSide], [rimGlow]).
 */
data class ProjectedQuad(
    val points: List<Offset>,
    val uvPoints: List<Offset>,
    val depth: Float,
    val fillColor: Color,
    val texture: WorldTexture? = null,
    val textureAlpha: Float = 0.55f,
    val outlineColor: Color? = CARTOON_INK,
    val outlineWidth: Float = 2.0f,
    val target: FocusedTarget? = null,
    val isXrayOverlay: Boolean = false,
    val specular: Boolean = false,
    val isShadedSide: Boolean = false,
    val rimGlow: Boolean = false,
    val isGlass: Boolean = false,
    val renderLayer: Int = LAYER_OBJECTS,
    val depthBias: Float = 0f
)

data class TargetHitBox(
    val target: FocusedTarget,
    val minX: Float, val minY: Float,
    val maxX: Float, val maxY: Float,
    val depth: Float,
    val worldDist: Float
)

/**
 * First-person perspective camera tuned for clean, distortion-free widescreen horizontal gameplay.
 */
class FpsCamera(
    val pos: Vec3,
    yawDeg: Float,
    pitchDeg: Float,
    val width: Float,
    val height: Float,
    fovScale: Float = 1.0f
) {
    val forward: Vec3
    val right: Vec3
    val up: Vec3
    // Clean, undistorted landscape focal length (eliminates fisheye edge warping)
    val focal: Float = min(width, height) * 1.08f * fovScale.coerceIn(0.76f, 1.28f)
    val cx: Float = width * 0.5f
    val cy: Float = height * 0.5f

    init {
        val yaw = yawDeg * (PI.toFloat() / 180f)
        val pitch = pitchDeg * (PI.toFloat() / 180f)
        forward = normalize(
            Vec3(
                sin(yaw) * cos(pitch),
                sin(pitch),
                -cos(yaw) * cos(pitch)
            )
        )
        right = normalize(cross(forward, Vec3(0f, 1f, 0f)))
        up = cross(right, forward)
    }

    fun toCameraSpace(p: Vec3): Vec3 {
        val vx = p.x - pos.x
        val vy = p.y - pos.y
        val vz = p.z - pos.z
        return Vec3(
            vx * right.x + vy * right.y + vz * right.z,
            vx * up.x + vy * up.y + vz * up.z,
            vx * forward.x + vy * forward.y + vz * forward.z
        )
    }

    fun projectCamSpace(c: Vec3): Offset {
        val z = c.z.coerceAtLeast(0.16f)
        return Offset(cx + (c.x / z) * focal, cy - (c.y / z) * focal)
    }

    fun projectCamSpaceUV(c: CamVertexUV): Offset {
        val z = c.z.coerceAtLeast(0.16f)
        return Offset(cx + (c.x / z) * focal, cy - (c.y / z) * focal)
    }

    fun projectWorldPoint(p: Vec3): Offset? {
        val c = toCameraSpace(p)
        if (c.z < 0.35f) return null
        return projectCamSpace(c)
    }

    fun distTo(p: Vec3): Float {
        val dx = p.x - pos.x
        val dy = p.y - pos.y
        val dz = p.z - pos.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}

private val KEY_LIGHT = normalize(Vec3(0.32f, 0.88f, 0.35f))   // Warm golden garage ceiling lamp
private val FILL_LIGHT = normalize(Vec3(-0.45f, 0.34f, 0.82f)) // Cool outdoor daylight from open gates

private val CUBE_QUADS = arrayOf(
    intArrayOf(4, 5, 6, 7), // +Z
    intArrayOf(1, 0, 3, 2), // -Z
    intArrayOf(5, 1, 2, 6), // +X
    intArrayOf(0, 4, 7, 3), // -X
    intArrayOf(7, 6, 2, 3), // +Y
    intArrayOf(0, 1, 5, 4)  // -Y
)

/**
 * Exact 3D Sutherland-Hodgman near-plane clipping with UV interpolation.
 */
fun clipPolygonNearWithUV(camPts: List<CamVertexUV>, nearZ: Float = 0.22f): List<CamVertexUV> {
    if (camPts.isEmpty()) return emptyList()
    val out = ArrayList<CamVertexUV>(camPts.size + 2)
    var prev = camPts.last()
    var prevInside = prev.z >= nearZ
    for (curr in camPts) {
        val currInside = curr.z >= nearZ
        if (currInside) {
            if (!prevInside) {
                val t = (nearZ - prev.z) / (curr.z - prev.z)
                out.add(
                    CamVertexUV(
                        x = prev.x + (curr.x - prev.x) * t,
                        y = prev.y + (curr.y - prev.y) * t,
                        z = nearZ,
                        u = prev.u + (curr.u - prev.u) * t,
                        v = prev.v + (curr.v - prev.v) * t
                    )
                )
            }
            out.add(curr)
        } else if (prevInside) {
            val t = (nearZ - prev.z) / (curr.z - prev.z)
            out.add(
                CamVertexUV(
                    x = prev.x + (curr.x - prev.x) * t,
                    y = prev.y + (curr.y - prev.y) * t,
                    z = nearZ,
                    u = prev.u + (curr.u - prev.u) * t,
                    v = prev.v + (curr.v - prev.v) * t
                )
            )
        }
        prev = curr
        prevInside = currInside
    }
    return out
}

private fun applyCartoonCelShading(
    baseColor: Color,
    normal: Vec3,
    cam: FpsCamera,
    centerWorld: Vec3,
    specular: Boolean
): Triple<Color, Float, Float> {
    val ndotKey = normal.x * KEY_LIGHT.x + normal.y * KEY_LIGHT.y + normal.z * KEY_LIGHT.z
    val ndotFill = (normal.x * FILL_LIGHT.x + normal.y * FILL_LIGHT.y + normal.z * FILL_LIGHT.z).coerceAtLeast(0f)

    val viewDir = normalize(sub(cam.pos, centerWorld))
    val ndotV = abs(normal.x * viewDir.x + normal.y * viewDir.y + normal.z * viewDir.z)
    val rim = if (specular && ndotV < 0.42f && ndotKey > -0.15f) 0.14f else 0f

    // Crisp, punchy 3-band animated-cartoon cel ramp (warm highlight / vibrant mid / cool shadow)
    val band = when {
        ndotKey > 0.56f -> 1.16f
        ndotKey > 0.10f -> 1.00f
        ndotKey > -0.24f -> 0.80f
        else -> 0.65f
    }
    val warmR = if (ndotKey > 0.45f) 0.055f else 0f
    val warmG = if (ndotKey > 0.45f) 0.035f else 0f
    val coolB = if (ndotKey < 0.08f) 0.06f + ndotFill * 0.05f else ndotFill * 0.03f
    val shaded = Color(
        red = (baseColor.red * band + warmR + rim).coerceIn(0f, 1f),
        green = (baseColor.green * band + warmG + rim).coerceIn(0f, 1f),
        blue = (baseColor.blue * band + coolB + rim * 1.08f).coerceIn(0f, 1f),
        alpha = baseColor.alpha
    )
    return Triple(shaded, ndotKey, rim)
}

/**
 * Adds a smooth convex 3D polygon (N vertices, CCW outward winding!) — ideal for smooth round
 * wheel sidewalls, alloy rims, circular classic headlights, and cylinder caps with ZERO internal seam lines!
 */
fun addWorldPolygon(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    worldVerts: List<Vec3>,
    baseColor: Color,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 2.0f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    doubleSided: Boolean = false,
    specular: Boolean = false,
    isGlass: Boolean = false,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = 0f
) {
    if (worldVerts.size < 3) return
    val camPts = ArrayList<CamVertexUV>(worldVerts.size)
    var anyFront = false
    for (w in worldVerts) {
        val c = cam.toCameraSpace(w)
        if (c.z >= 0.22f) anyFront = true
        camPts.add(CamVertexUV(c.x, c.y, c.z, 0f, 0f))
    }
    if (!anyFront) return

    val clipped = clipPolygonNearWithUV(camPts)
    if (clipped.size < 3) return

    val screenPts = ArrayList<Offset>(clipped.size)
    val uvPts = ArrayList<Offset>(clipped.size)
    var avgDepth = 0f
    for (cp in clipped) {
        screenPts.add(cam.projectCamSpaceUV(cp))
        uvPts.add(Offset.Zero)
        avgDepth += cp.z
    }
    avgDepth /= clipped.size

    if (!doubleSided && !isXrayOverlay) {
        val ax = screenPts[1].x - screenPts[0].x
        val ay = screenPts[1].y - screenPts[0].y
        val bx = screenPts[2].x - screenPts[0].x
        val by = screenPts[2].y - screenPts[0].y
        if (ax * by - ay * bx >= 0f) return
    }

    var cx = 0f; var cy = 0f; var cz = 0f
    for (w in worldVerts) { cx += w.x; cy += w.y; cz += w.z }
    val inv = 1f / worldVerts.size
    val centerWorld = Vec3(cx * inv, cy * inv, cz * inv)
    val normal = normalize(cross(sub(worldVerts[1], worldVerts[0]), sub(worldVerts[2], worldVerts[0])))
    val (shaded, ndotKey, rim) = applyCartoonCelShading(baseColor, normal, cam, centerWorld, specular)

    quads.add(
        ProjectedQuad(
            points = screenPts,
            uvPoints = uvPts,
            depth = avgDepth,
            fillColor = shaded,
            texture = null,
            textureAlpha = 0f,
            outlineColor = outlineColor,
            outlineWidth = outlineW,
            target = target,
            isXrayOverlay = isXrayOverlay,
            specular = specular && ndotKey > 0.35f,
            isShadedSide = ndotKey < -0.18f && !isXrayOverlay && baseColor.alpha > 0.85f,
            rimGlow = rim > 0.05f,
            isGlass = isGlass,
            renderLayer = if (isXrayOverlay) LAYER_XRAY else renderLayer,
            depthBias = depthBias
        )
    )

    if (hits != null && target != null) {
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (p in screenPts) {
            if (p.x < minX) minX = p.x
            if (p.x > maxX) maxX = p.x
            if (p.y < minY) minY = p.y
            if (p.y > maxY) maxY = p.y
        }
        hits.add(TargetHitBox(target, minX - 10f, minY - 10f, maxX + 10f, maxY + 10f, avgDepth + depthBias, cam.distTo(centerWorld)))
    }
}

fun addWorldQuad(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    v0: Vec3, v1: Vec3, v2: Vec3, v3: Vec3,
    baseColor: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.55f,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 2.0f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    doubleSided: Boolean = false,
    specular: Boolean = false,
    isGlass: Boolean = false,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = 0f
) {
    val c0 = cam.toCameraSpace(v0)
    val c1 = cam.toCameraSpace(v1)
    val c2 = cam.toCameraSpace(v2)
    val c3 = cam.toCameraSpace(v3)
    if (c0.z < 0.22f && c1.z < 0.22f && c2.z < 0.22f && c3.z < 0.22f) return

    val edgeU = dist3(v0, v1).coerceAtLeast(0.08f)
    val edgeV = dist3(v0, v3).coerceAtLeast(0.08f)
    val tileM = texture?.tileMeters ?: 1.0f
    val texW = texture?.width ?: 128f
    val texH = texture?.height ?: 128f
    val uMax = (edgeU / tileM) * texW
    val vMax = (edgeV / tileM) * texH

    val camPts = listOf(
        CamVertexUV(c0.x, c0.y, c0.z, 0f, vMax),
        CamVertexUV(c1.x, c1.y, c1.z, uMax, vMax),
        CamVertexUV(c2.x, c2.y, c2.z, uMax, 0f),
        CamVertexUV(c3.x, c3.y, c3.z, 0f, 0f)
    )
    val clipped = clipPolygonNearWithUV(camPts)
    if (clipped.size < 3) return

    val screenPts = ArrayList<Offset>(clipped.size)
    val uvPts = ArrayList<Offset>(clipped.size)
    var avgDepth = 0f
    for (cp in clipped) {
        screenPts.add(cam.projectCamSpaceUV(cp))
        uvPts.add(Offset(cp.u, cp.v))
        avgDepth += cp.z
    }
    avgDepth /= clipped.size

    if (!doubleSided && !isXrayOverlay) {
        val ax = screenPts[1].x - screenPts[0].x
        val ay = screenPts[1].y - screenPts[0].y
        val bx = screenPts[2].x - screenPts[0].x
        val by = screenPts[2].y - screenPts[0].y
        if (ax * by - ay * bx >= 0f) return
    }

    val centerWorld = Vec3(
        (v0.x + v1.x + v2.x + v3.x) * 0.25f,
        (v0.y + v1.y + v2.y + v3.y) * 0.25f,
        (v0.z + v1.z + v2.z + v3.z) * 0.25f
    )
    val n = normalize(cross(sub(v1, v0), sub(v2, v0)))
    val (shaded, ndotKey, rim) = applyCartoonCelShading(baseColor, n, cam, centerWorld, specular)

    quads.add(
        ProjectedQuad(
            points = screenPts,
            uvPoints = uvPts,
            depth = avgDepth,
            fillColor = shaded,
            texture = texture,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor,
            outlineWidth = outlineW,
            target = target,
            isXrayOverlay = isXrayOverlay,
            specular = specular && ndotKey > 0.36f,
            isShadedSide = ndotKey < -0.18f && !isXrayOverlay && baseColor.alpha > 0.85f,
            rimGlow = rim > 0.05f,
            isGlass = isGlass,
            renderLayer = if (isXrayOverlay) LAYER_XRAY else renderLayer,
            depthBias = depthBias
        )
    )

    if (hits != null && target != null) {
        var minX = Float.MAX_VALUE; var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (p in screenPts) {
            if (p.x < minX) minX = p.x
            if (p.x > maxX) maxX = p.x
            if (p.y < minY) minY = p.y
            if (p.y > maxY) maxY = p.y
        }
        hits.add(TargetHitBox(target, minX - 10f, minY - 10f, maxX + 10f, maxY + 10f, avgDepth + depthBias, cam.distTo(centerWorld)))
    }
}

fun addWorldBox(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    tx: Float, ty: Float, tz: Float,
    sx: Float, sy: Float, sz: Float,
    color: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.55f,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 2.0f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    specular: Boolean = false,
    yawDeg: Float = 0f,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = 0f
) {
    val hx = sx * 0.5f; val hy = sy * 0.5f; val hz = sz * 0.5f
    val rad = yawDeg * (PI.toFloat() / 180f)
    val c = cos(rad); val s = sin(rad)
    fun pt(lx: Float, ly: Float, lz: Float): Vec3 {
        val rx = lx * c - lz * s
        val rz = lx * s + lz * c
        return Vec3(tx + rx, ty + ly, tz + rz)
    }
    val v = arrayOf(
        pt(-hx, -hy, -hz), pt(hx, -hy, -hz), pt(hx, hy, -hz), pt(-hx, hy, -hz),
        pt(-hx, -hy, hz), pt(hx, -hy, hz), pt(hx, hy, hz), pt(-hx, hy, hz)
    )
    for (q in CUBE_QUADS) {
        addWorldQuad(
            quads, hits, cam,
            v[q[0]], v[q[1]], v[q[2]], v[q[3]],
            baseColor = color,
            texture = texture,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor,
            outlineW = outlineW,
            target = target,
            isXrayOverlay = isXrayOverlay,
            specular = specular,
            renderLayer = renderLayer,
            depthBias = depthBias
        )
    }
}

/**
 * Sculpted 3D Tapered Trapezoid Prism — creates true sloped windshields, wedge hoods,
 * fastback roofs, and aerodynamic car cabins with exact planar faces.
 */
fun addWorldTrapezoid(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    tx: Float, baseY: Float, tz: Float,
    height: Float,
    bottomW: Float, bottomFrontZ: Float, bottomBackZ: Float,
    topW: Float, topFrontZ: Float, topBackZ: Float,
    color: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.50f,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 2.2f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    specular: Boolean = false,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = 0f
) {
    val bhw = bottomW * 0.5f
    val thw = topW * 0.5f
    val y0 = baseY
    val y1 = baseY + height
    val v = arrayOf(
        Vec3(tx - bhw, y0, tz + bottomBackZ),
        Vec3(tx + bhw, y0, tz + bottomBackZ),
        Vec3(tx + thw, y1, tz + topBackZ),
        Vec3(tx - thw, y1, tz + topBackZ),
        Vec3(tx - bhw, y0, tz + bottomFrontZ),
        Vec3(tx + bhw, y0, tz + bottomFrontZ),
        Vec3(tx + thw, y1, tz + topFrontZ),
        Vec3(tx - thw, y1, tz + topFrontZ)
    )
    for (q in CUBE_QUADS) {
        addWorldQuad(
            quads, hits, cam,
            v[q[0]], v[q[1]], v[q[2]], v[q[3]],
            baseColor = color,
            texture = texture,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor,
            outlineW = outlineW,
            target = target,
            isXrayOverlay = isXrayOverlay,
            specular = specular,
            renderLayer = renderLayer,
            depthBias = depthBias
        )
    }
}

/**
 * Smooth Vertical 3D Cylinder with EXACT outward CCW winding (single-sided culling!)
 * and a single seamless N-gon top cap — ZERO crooked back-faces or ugly vertical wireframes!
 */
fun addWorldCylinderY(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    cx: Float, baseY: Float, cz: Float,
    radius: Float,
    height: Float,
    segments: Int = 14,
    color: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.45f,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 1.8f,
    target: FocusedTarget? = null,
    specular: Boolean = false,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = 0f
) {
    // Angle parameterized so outward normal points radially outward with CCW winding (v0->v1->v2->v3)
    val bot = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + sin(a) * radius, baseY, cz + cos(a) * radius)
    }
    val top = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + sin(a) * radius, baseY + height, cz + cos(a) * radius)
    }
    for (i in 0 until segments) {
        val next = (i + 1) % segments
        // Outward normal: (bot[next] - bot[i]) x (top[next] - bot[i]) points radially OUTWARD!
        addWorldQuad(
            quads, hits, cam,
            bot[i], bot[next], top[next], top[i],
            baseColor = color,
            texture = texture,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor?.copy(alpha = 0.22f),
            outlineW = 1.0f,
            target = target,
            doubleSided = false,
            specular = specular,
            renderLayer = renderLayer,
            depthBias = depthBias
        )
    }
    // Single seamless N-gon top cap with crisp outer comic outline (CCW looking from +Y down!)
    val topCapVerts = ArrayList<Vec3>(segments)
    for (i in 0 until segments) topCapVerts.add(top[i])
    addWorldPolygon(
        quads = quads,
        hits = hits,
        cam = cam,
        worldVerts = topCapVerts,
        baseColor = color,
        outlineColor = outlineColor,
        outlineW = outlineW,
        target = target,
        doubleSided = false,
        specular = specular,
        renderLayer = renderLayer,
        depthBias = depthBias - 0.02f
    )
}

/**
 * Smooth Circular Disc facing +Z or -Z (for round classic car headlights, gauges, emblems, taillights!).
 */
fun addWorldCircleZ(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    cx: Float, cy: Float, cz: Float,
    radius: Float,
    facingSignZ: Float = 1f, // +1f faces +Z (front headlights), -1f faces -Z (rear)
    segments: Int = 12,
    color: Color,
    outlineColor: Color? = CARTOON_INK,
    outlineW: Float = 1.8f,
    target: FocusedTarget? = null,
    specular: Boolean = true,
    isGlass: Boolean = false,
    renderLayer: Int = LAYER_OBJECTS,
    depthBias: Float = -0.18f
) {
    val verts = ArrayList<Vec3>(segments)
    for (i in 0 until segments) {
        val a = (i * 2.0 * PI / segments).toFloat() * facingSignZ
        verts.add(Vec3(cx + cos(a) * radius, cy + sin(a) * radius, cz))
    }
    addWorldPolygon(
        quads = quads,
        hits = hits,
        cam = cam,
        worldVerts = verts,
        baseColor = color,
        outlineColor = outlineColor,
        outlineW = outlineW,
        target = target,
        doubleSided = false,
        specular = specular,
        isGlass = isGlass,
        renderLayer = renderLayer,
        depthBias = depthBias
    )
}

/**
 * Razor-Sharp 16-Segment Smooth Rounded 3D Cartoon Wheel:
 * - Single-sided outward-wound tire tread (NO back-face distortion!)
 * - Seamless 16-gon outer/inner tire sidewalls (NO ugly pie-slice lines!)
 * - Depth-ordered alloy rim dish + 5 bold spokes + lug hubcap (ZERO Z-fighting!)
 */
fun addWorldWheelOctagon(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    cx: Float, cy: Float, cz: Float,
    width: Float,
    outerRadius: Float,
    rimRadius: Float,
    tireColor: Color,
    rimColor: Color,
    outlineColor: Color? = CARTOON_INK,
    target: FocusedTarget? = null,
    sideSign: Float = 1f
) {
    val hw = width * 0.5f
    val segments = 16
    val ptsLeft = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx - hw, cy + sin(a) * outerRadius, cz + cos(a) * outerRadius)
    }
    val ptsRight = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + hw, cy + sin(a) * outerRadius, cz + cos(a) * outerRadius)
    }

    // Smooth single-sided outward-wound tire tread
    for (i in 0 until segments) {
        val next = (i + 1) % segments
        // Check cross product: (ptsLeft[next] - ptsLeft[i]) x (ptsRight[next] - ptsLeft[i]) points radially OUTWARD!
        addWorldQuad(
            quads, hits, cam,
            ptsLeft[i], ptsLeft[next], ptsRight[next], ptsRight[i],
            baseColor = if (i % 2 == 0) tireColor else lerpColor3D(tireColor, Color(0xFF2D3342), 0.22f),
            outlineColor = outlineColor?.copy(alpha = 0.25f),
            outlineW = 1.0f,
            target = target,
            doubleSided = false,
            depthBias = -0.02f
        )
    }

    // Seamless N-gon caps facing +X (sideSign > 0) and -X (sideSign < 0)
    fun makeXDisc(xPlane: Float, radius: Float, normalSignX: Float): List<Vec3> {
        val list = ArrayList<Vec3>(segments)
        for (i in 0 until segments) {
            // For normal +X: (y,z) = (sin, cos) goes CW when viewed from +X; reverse for CCW outward normal!
            val idx = if (normalSignX > 0f) (segments - 1 - i) else i
            val a = (idx * 2.0 * PI / segments).toFloat()
            list.add(Vec3(xPlane, cy + sin(a) * radius, cz + cos(a) * radius))
        }
        return list
    }

    // Inner tire back cap (so wheel looks solid from underneath or opposite side)
    val innerX = cx - hw * sideSign
    addWorldPolygon(
        quads, null, cam,
        makeXDisc(innerX, outerRadius, -sideSign),
        baseColor = tireColor,
        outlineColor = outlineColor,
        outlineW = 1.6f,
        doubleSided = false,
        depthBias = -0.02f
    )

    // Outer tire sidewall cap
    val outerX = cx + hw * sideSign
    addWorldPolygon(
        quads, hits, cam,
        makeXDisc(outerX, outerRadius, sideSign),
        baseColor = tireColor,
        outlineColor = outlineColor,
        outlineW = 2.2f,
        target = target,
        doubleSided = false,
        depthBias = -0.04f
    )

    // Recessed dark brake/dish behind spokes
    addWorldPolygon(
        quads, null, cam,
        makeXDisc(outerX + 0.008f * sideSign, rimRadius, sideSign),
        baseColor = lerpColor3D(rimColor, Color(0xFF1F2636), 0.45f),
        outlineColor = outlineColor,
        outlineW = 1.8f,
        doubleSided = false,
        specular = true,
        depthBias = -0.07f
    )

    // Bright outer alloy rim lip ring
    val spokeX = outerX + 0.015f * sideSign
    val spokeCount = 5
    for (s in 0 until spokeCount) {
        val a = (s * 2.0 * PI / spokeCount).toFloat()
        val aL = a - 0.17f
        val aR = a + 0.17f
        val inR = rimRadius * 0.24f
        val outR = rimRadius * 0.94f
        val v0 = Vec3(spokeX, cy + sin(aL) * inR, cz + cos(aL) * inR)
        val v1 = Vec3(spokeX, cy + sin(aR) * inR, cz + cos(aR) * inR)
        val v2 = Vec3(spokeX, cy + sin(aR) * outR, cz + cos(aR) * outR)
        val v3 = Vec3(spokeX, cy + sin(aL) * outR, cz + cos(aL) * outR)
        // Orient CCW for outward sideSign
        if (sideSign > 0f) {
            addWorldQuad(quads, null, cam, v0, v3, v2, v1, baseColor = rimColor, outlineColor = outlineColor, outlineW = 1.2f, doubleSided = false, specular = true, depthBias = -0.10f)
        } else {
            addWorldQuad(quads, null, cam, v0, v1, v2, v3, baseColor = rimColor, outlineColor = outlineColor, outlineW = 1.2f, doubleSided = false, specular = true, depthBias = -0.10f)
        }
    }

    // Center hubcap
    addWorldPolygon(
        quads, null, cam,
        makeXDisc(outerX + 0.022f * sideSign, rimRadius * 0.30f, sideSign),
        baseColor = Color(0xFF283142),
        outlineColor = outlineColor,
        outlineW = 1.4f,
        doubleSided = false,
        specular = true,
        depthBias = -0.13f
    )
}

/**
 * Soft rounded contact shadow rendered strictly on LAYER_FLOOR_DECALS (never z-fights with floor or wheels!).
 */
fun addGroundShadow(
    quads: MutableList<ProjectedQuad>,
    cam: FpsCamera,
    cx: Float,
    cz: Float,
    sx: Float,
    sz: Float,
    alpha: Float = 0.36f
) {
    val rx = sx * 0.5f
    val rz = sz * 0.5f
    val y = 0.015f
    val segs = 12
    val verts = ArrayList<Vec3>(segs)
    for (i in 0 until segs) {
        val a = (i * 2.0 * PI / segs).toFloat()
        verts.add(Vec3(cx + sin(a) * rx, y, cz + cos(a) * rz))
    }
    addWorldPolygon(
        quads = quads,
        hits = null,
        cam = cam,
        worldVerts = verts,
        baseColor = Color(0xFF0E0A16).copy(alpha = alpha),
        outlineColor = null,
        outlineW = 0f,
        doubleSided = true,
        renderLayer = LAYER_FLOOR_DECALS,
        depthBias = 0.04f
    )
}

/**
 * Expressive Articulated 3D Cartoon Character (Grandpa Petrovich, Hired Workers, Neighbors)
 * with crisp comic outlines, warm colors, animated limbs, and expressive eyes!
 */
fun addCartoonPerson3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    x: Float,
    z: Float,
    facingYawDeg: Float,
    walkPhase: Float,
    isWalking: Boolean,
    isGrandpa: Boolean,
    isShocked: Boolean,
    isCheering: Boolean,
    shirtColor: Color,
    pantsColor: Color,
    capColor: Color,
    target: FocusedTarget?
) {
    addGroundShadow(quads, cam, x, z, 0.78f, 0.78f, alpha = 0.32f)

    val stride = if (isWalking) sin(walkPhase) * 0.22f else 0f
    val armSwing = if (isWalking) -sin(walkPhase) * 0.24f else 0f
    val jumpY = if (isCheering || isShocked) abs(sin(walkPhase * 2.2f)) * 0.16f else 0f

    val rad = facingYawDeg * (PI.toFloat() / 180f)
    val c = cos(rad); val s = sin(rad)
    fun offsetWorld(lx: Float, ly: Float, lz: Float): Vec3 =
        Vec3(x + lx * c - lz * s, ly + jumpY, z + lx * s + lz * c)

    val ink = CARTOON_INK

    val lLeg = offsetWorld(-0.13f, 0.36f, stride)
    val rLeg = offsetWorld(0.13f, 0.36f, -stride)
    addWorldBox(quads, hits, cam, lLeg.x, lLeg.y, lLeg.z, 0.19f, 0.70f, 0.20f, pantsColor, outlineColor = ink, outlineW = 2.2f, yawDeg = facingYawDeg, target = target)
    addWorldBox(quads, hits, cam, rLeg.x, rLeg.y, rLeg.z, 0.19f, 0.70f, 0.20f, pantsColor, outlineColor = ink, outlineW = 2.2f, yawDeg = facingYawDeg, target = target)

    // Chunky cartoon boots
    val lBoot = offsetWorld(-0.13f, 0.09f, stride + 0.05f)
    val rBoot = offsetWorld(0.13f, 0.09f, -stride + 0.05f)
    addWorldBox(quads, null, cam, lBoot.x, lBoot.y, lBoot.z, 0.21f, 0.16f, 0.30f, Color(0xFF2B2228), outlineColor = ink, outlineW = 2.2f, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rBoot.x, rBoot.y, rBoot.z, 0.21f, 0.16f, 0.30f, Color(0xFF2B2228), outlineColor = ink, outlineW = 2.2f, yawDeg = facingYawDeg)

    val torso = offsetWorld(0f, 1.02f, 0f)
    addWorldBox(quads, hits, cam, torso.x, torso.y, torso.z, 0.52f, 0.64f, 0.32f, shirtColor, outlineColor = ink, outlineW = 2.4f, yawDeg = facingYawDeg, target = target)
    if (isGrandpa) {
        val bib = offsetWorld(0f, 0.96f, 0.17f)
        addWorldBox(quads, null, cam, bib.x, bib.y, bib.z, 0.38f, 0.44f, 0.04f, Color(0xFF33629A), outlineColor = ink, outlineW = 1.8f, yawDeg = facingYawDeg, depthBias = -0.05f)
    }

    val armLiftY = if (isCheering || isShocked) 1.38f else 1.02f
    val lArm = offsetWorld(-0.35f, armLiftY, armSwing)
    val rArm = offsetWorld(0.35f, armLiftY, -armSwing)
    addWorldBox(quads, null, cam, lArm.x, lArm.y, lArm.z, 0.17f, 0.48f, 0.17f, shirtColor, outlineColor = ink, outlineW = 2.1f, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rArm.x, rArm.y, rArm.z, 0.17f, 0.48f, 0.17f, shirtColor, outlineColor = ink, outlineW = 2.1f, yawDeg = facingYawDeg)

    val head = offsetWorld(0f, 1.56f, 0f)
    addWorldBox(quads, hits, cam, head.x, head.y, head.z, 0.40f, 0.40f, 0.38f, Color(0xFFFFCBA4), outlineColor = ink, outlineW = 2.4f, yawDeg = facingYawDeg, target = target)

    // Cartoon rosy nose + bright eyes
    val nose = offsetWorld(0f, 1.53f, 0.21f)
    addWorldBox(quads, null, cam, nose.x, nose.y, nose.z, 0.08f, 0.07f, 0.07f, Color(0xFFF29A82), outlineColor = ink, outlineW = 1.3f, yawDeg = facingYawDeg, depthBias = -0.06f)

    val lEye = offsetWorld(-0.09f, 1.61f, 0.20f)
    val rEye = offsetWorld(0.09f, 1.61f, 0.20f)
    val eyeSize = if (isShocked) 0.10f else 0.07f
    addWorldBox(quads, null, cam, lEye.x, lEye.y, lEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.5f, yawDeg = facingYawDeg, depthBias = -0.06f)
    addWorldBox(quads, null, cam, rEye.x, rEye.y, rEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.5f, yawDeg = facingYawDeg, depthBias = -0.06f)

    if (isGrandpa) {
        val stache = offsetWorld(0f, 1.46f, 0.21f)
        addWorldBox(quads, null, cam, stache.x, stache.y, stache.z, 0.35f, 0.11f, 0.08f, Color(0xFFF8F9FD), outlineColor = ink, outlineW = 1.8f, yawDeg = facingYawDeg, depthBias = -0.08f)
        val cap = offsetWorld(0f, 1.80f, 0.02f)
        addWorldBox(quads, null, cam, cap.x, cap.y, cap.z, 0.46f, 0.14f, 0.46f, capColor, outlineColor = ink, outlineW = 2.2f, yawDeg = facingYawDeg)
        val visor = offsetWorld(0f, 1.75f, 0.27f)
        addWorldBox(quads, null, cam, visor.x, visor.y, visor.z, 0.36f, 0.05f, 0.15f, Color(0xFF3E4A5C), outlineColor = ink, outlineW = 1.8f, yawDeg = facingYawDeg)
        if (isShocked) {
            for (earSide in floatArrayOf(-1f, 1f)) {
                val puff = offsetWorld(earSide * (0.36f + abs(sin(walkPhase * 4f)) * 0.18f), 1.66f, 0f)
                addWorldBox(quads, null, cam, puff.x, puff.y, puff.z, 0.18f, 0.18f, 0.18f, Color.White.copy(alpha = 0.88f), outlineColor = Color(0xFFFF5468), outlineW = 1.8f)
            }
        }
    } else {
        val hair = offsetWorld(0f, 1.79f, 0f)
        addWorldBox(quads, null, cam, hair.x, hair.y, hair.z, 0.43f, 0.14f, 0.42f, capColor, outlineColor = ink, outlineW = 2.0f, yawDeg = facingYawDeg)
    }
}

fun lerpColor3D(a: Color, b: Color, t: Float): Color {
    val k = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * k,
        green = a.green + (b.green - a.green) * k,
        blue = a.blue + (b.blue - a.blue) * k,
        alpha = a.alpha + (b.alpha - a.alpha) * k
    )
}

fun dist3(a: Vec3, b: Vec3): Float {
    val dx = a.x - b.x
    val dy = a.y - b.y
    val dz = a.z - b.z
    return sqrt(dx * dx + dy * dy + dz * dz)
}

fun sub(a: Vec3, b: Vec3) = Vec3(a.x - b.x, a.y - b.y, a.z - b.z)

fun cross(a: Vec3, b: Vec3) = Vec3(
    a.y * b.z - a.z * b.y,
    a.z * b.x - a.x * b.z,
    a.x * b.y - a.y * b.x
)

fun normalize(v: Vec3): Vec3 {
    val l = sqrt(v.x * v.x + v.y * v.y + v.z * v.z).coerceAtLeast(1e-5f)
    return Vec3(v.x / l, v.y / l, v.z / l)
}
