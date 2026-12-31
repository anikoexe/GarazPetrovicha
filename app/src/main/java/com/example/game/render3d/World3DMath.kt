package com.example.game.render3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.game.model.PartType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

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
    data object Workbench : FocusedTarget("Верстак и Инструменты", "Прокачка инструментов и тюнинг")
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
 * Projected 3D polygon with EXACT clipped texture UV coordinates for perspective-locked
 * world-space texture mapping (Matrix.setPolyToPoly + BitmapShader.setLocalMatrix)!
 */
data class ProjectedQuad(
    val points: List<Offset>,
    val uvPoints: List<Offset>,
    val depth: Float,
    val fillColor: Color,
    val texture: WorldTexture? = null,
    val textureAlpha: Float = 0.55f,
    val outlineColor: Color? = Color(0xFF141822),
    val outlineWidth: Float = 1.8f,
    val target: FocusedTarget? = null,
    val isXrayOverlay: Boolean = false,
    val specular: Boolean = false,
    val isShadedSide: Boolean = false,
    val rimGlow: Boolean = false
)

data class TargetHitBox(
    val target: FocusedTarget,
    val minX: Float, val minY: Float,
    val maxX: Float, val maxY: Float,
    val depth: Float,
    val worldDist: Float
)

/**
 * First-person perspective camera tuned for crisp widescreen horizontal gameplay!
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
    // Widescreen-balanced focal length so horizontal view feels wide and distortion-free
    val focal: Float = min(width, height) * 0.96f * fovScale.coerceIn(0.72f, 1.30f)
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

private val KEY_LIGHT = normalize(Vec3(0.30f, 0.90f, 0.32f))   // Warm overhead garage lamp
private val FILL_LIGHT = normalize(Vec3(-0.42f, 0.36f, 0.83f)) // Cool outdoor daylight from gates

private val CUBE_QUADS = arrayOf(
    intArrayOf(4, 5, 6, 7), // +Z
    intArrayOf(1, 0, 3, 2), // -Z
    intArrayOf(5, 1, 2, 6), // +X
    intArrayOf(0, 4, 7, 3), // -X
    intArrayOf(7, 6, 2, 3), // +Y
    intArrayOf(0, 1, 5, 4)  // -Y
)

/**
 * Exact 3D Sutherland-Hodgman near-plane clipping that interpolates texture UV coordinates
 * linearly in 3D camera space before perspective divide -> 100% perspective-accurate UVs!
 */
fun clipPolygonNearWithUV(camPts: List<CamVertexUV>, nearZ: Float = 0.20f): List<CamVertexUV> {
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

fun addWorldQuad(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    v0: Vec3, v1: Vec3, v2: Vec3, v3: Vec3,
    baseColor: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.55f,
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 1.8f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    doubleSided: Boolean = false,
    specular: Boolean = false
) {
    val c0 = cam.toCameraSpace(v0)
    val c1 = cam.toCameraSpace(v1)
    val c2 = cam.toCameraSpace(v2)
    val c3 = cam.toCameraSpace(v3)
    if (c0.z < 0.20f && c1.z < 0.20f && c2.z < 0.20f && c3.z < 0.20f) return

    // Compute physical world-space UV extents so textures never stretch and stay crisp in 3D!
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

    // Dual-Light Cel-Shading (Warm Overhead Key + Cool Sky Fill + Fresnel Rim)
    val n = normalize(cross(sub(v1, v0), sub(v2, v0)))
    val ndotKey = n.x * KEY_LIGHT.x + n.y * KEY_LIGHT.y + n.z * KEY_LIGHT.z
    val ndotFill = (n.x * FILL_LIGHT.x + n.y * FILL_LIGHT.y + n.z * FILL_LIGHT.z).coerceAtLeast(0f)

    val centerWorld = Vec3(
        (v0.x + v1.x + v2.x + v3.x) * 0.25f,
        (v0.y + v1.y + v2.y + v3.y) * 0.25f,
        (v0.z + v1.z + v2.z + v3.z) * 0.25f
    )
    val viewDir = normalize(sub(cam.pos, centerWorld))
    val ndotV = kotlin.math.abs(n.x * viewDir.x + n.y * viewDir.y + n.z * viewDir.z)
    val rim = if (specular && ndotV < 0.44f && ndotKey > -0.2f) 0.13f else 0f

    // Smoother 5-step cartoon cel ramp with warm highlight & cool ambient bounce
    val band = when {
        ndotKey > 0.68f -> 1.15f
        ndotKey > 0.34f -> 1.01f
        ndotKey > 0.04f -> 0.87f
        ndotKey > -0.22f -> 0.74f
        else -> 0.61f
    }
    val warmR = if (ndotKey > 0.48f) 0.04f else 0f
    val coolB = if (ndotKey < 0.08f) 0.045f + ndotFill * 0.05f else ndotFill * 0.03f
    val shaded = Color(
        red = (baseColor.red * band + warmR + rim).coerceIn(0f, 1f),
        green = (baseColor.green * band + warmR * 0.65f + rim).coerceIn(0f, 1f),
        blue = (baseColor.blue * band + coolB + rim * 1.1f).coerceIn(0f, 1f),
        alpha = baseColor.alpha
    )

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
            specular = specular && ndotKey > 0.40f,
            isShadedSide = ndotKey < -0.15f && !isXrayOverlay && baseColor.alpha > 0.85f,
            rimGlow = rim > 0.05f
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
        hits.add(TargetHitBox(target, minX - 10f, minY - 10f, maxX + 10f, maxY + 10f, avgDepth, cam.distTo(centerWorld)))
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
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 1.8f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    specular: Boolean = false,
    yawDeg: Float = 0f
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
            specular = specular
        )
    }
}

/**
 * Sculpted 3D Tapered Trapezoid Prism — creates true sloped windshields, wedge hoods,
 * fastback roofs, angled hatchbacks, and aerodynamic car cabins!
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
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 2.0f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    specular: Boolean = false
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
            specular = specular
        )
    }
}

/**
 * Smooth Vertical 3D Cylinder (for copper moonshine still boiler, oil drums, exhaust mufflers, tree trunks!)
 */
fun addWorldCylinderY(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>?,
    cam: FpsCamera,
    cx: Float, baseY: Float, cz: Float,
    radius: Float,
    height: Float,
    segments: Int = 10,
    color: Color,
    texture: WorldTexture? = null,
    textureAlpha: Float = 0.45f,
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 1.4f,
    target: FocusedTarget? = null,
    specular: Boolean = false
) {
    val bot = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + cos(a) * radius, baseY, cz + sin(a) * radius)
    }
    val top = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + cos(a) * radius, baseY + height, cz + sin(a) * radius)
    }
    for (i in 0 until segments) {
        val next = (i + 1) % segments
        addWorldQuad(
            quads, hits, cam,
            bot[i], bot[next], top[next], top[i],
            baseColor = color,
            texture = texture,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor,
            outlineW = outlineW,
            target = target,
            doubleSided = true,
            specular = specular
        )
    }
    // Top cap
    val topCenter = Vec3(cx, baseY + height, cz)
    for (i in 0 until segments step 2) {
        val i1 = (i + 1) % segments
        val i2 = (i + 2) % segments
        addWorldQuad(
            quads, null, cam,
            topCenter, top[i], top[i1], top[i2],
            baseColor = color,
            outlineColor = null,
            doubleSided = true,
            specular = specular
        )
    }
}

/**
 * Smooth 12-Segment Rounded 3D Wheel with tire tread, sidewall, alloy rim, 5-spoke accents, and center hubcap!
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
    outlineColor: Color? = Color(0xFF141822),
    target: FocusedTarget? = null,
    sideSign: Float = 1f
) {
    val hw = width * 0.5f
    val segments = 12
    val outerPtsIn = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx - hw, cy + sin(a) * outerRadius, cz + cos(a) * outerRadius)
    }
    val outerPtsOut = Array(segments) { i ->
        val a = (i * 2.0 * PI / segments).toFloat()
        Vec3(cx + hw, cy + sin(a) * outerRadius, cz + cos(a) * outerRadius)
    }

    // Smooth tire tread quads around circumference
    for (i in 0 until segments) {
        val next = (i + 1) % segments
        addWorldQuad(
            quads, hits, cam,
            outerPtsIn[i], outerPtsOut[i], outerPtsOut[next], outerPtsIn[next],
            baseColor = if (i % 2 == 0) tireColor else lerpColor3D(tireColor, Color(0xFF2D3442), 0.25f),
            outlineColor = outlineColor,
            outlineW = 1.2f,
            target = target,
            doubleSided = true
        )
    }

    val outerFaceX = cx + hw * sideSign
    val rimFaceX = cx + (hw + 0.014f) * sideSign
    val spokeFaceX = cx + (hw + 0.022f) * sideSign
    val hubFaceX = cx + (hw + 0.028f) * sideSign

    fun addRoundCap(faceX: Float, rad: Float, col: Color, spec: Boolean, hitTarget: FocusedTarget?, edgeOutline: Color?) {
        for (i in 0 until segments step 2) {
            val a0 = (i * 2.0 * PI / segments).toFloat()
            val a1 = ((i + 1) * 2.0 * PI / segments).toFloat()
            val a2 = ((i + 2) * 2.0 * PI / segments).toFloat()
            val center = Vec3(faceX, cy, cz)
            val p0 = Vec3(faceX, cy + sin(a0) * rad, cz + cos(a0) * rad)
            val p1 = Vec3(faceX, cy + sin(a1) * rad, cz + cos(a1) * rad)
            val p2 = Vec3(faceX, cy + sin(a2) * rad, cz + cos(a2) * rad)
            addWorldQuad(
                quads, hits, cam,
                center, p0, p1, p2,
                baseColor = col,
                outlineColor = edgeOutline,
                outlineW = 0.9f,
                target = hitTarget,
                doubleSided = true,
                specular = spec
            )
        }
    }

    addRoundCap(outerFaceX, outerRadius, tireColor, false, target, outlineColor?.copy(alpha = 0.55f))
    // Recessed dark wheel dish behind spokes
    addRoundCap(rimFaceX, rimRadius, lerpColor3D(rimColor, Color(0xFF222A38), 0.35f), true, null, outlineColor?.copy(alpha = 0.45f))

    // 5 crisp alloy wheel spokes for visual realism!
    val spokeCount = 5
    for (s in 0 until spokeCount) {
        val a = (s * 2.0 * PI / spokeCount).toFloat()
        val aL = a - 0.14f
        val aR = a + 0.14f
        val innerR = rimRadius * 0.25f
        val outerR = rimRadius * 0.96f
        addWorldQuad(
            quads, null, cam,
            Vec3(spokeFaceX, cy + sin(aL) * innerR, cz + cos(aL) * innerR),
            Vec3(spokeFaceX, cy + sin(aR) * innerR, cz + cos(aR) * innerR),
            Vec3(spokeFaceX, cy + sin(aR) * outerR, cz + cos(aR) * outerR),
            Vec3(spokeFaceX, cy + sin(aL) * outerR, cz + cos(aL) * outerR),
            baseColor = rimColor,
            outlineColor = null,
            doubleSided = true,
            specular = true
        )
    }
    // Center lug hubcap
    addRoundCap(hubFaceX, rimRadius * 0.28f, Color(0xFF252D3D), true, null, null)
}

/**
 * Soft grounded contact shadow quad rendered right above the floor under cars, trucks, and NPCs!
 */
fun addGroundShadow(
    quads: MutableList<ProjectedQuad>,
    cam: FpsCamera,
    cx: Float,
    cz: Float,
    sx: Float,
    sz: Float,
    alpha: Float = 0.38f
) {
    val hx = sx * 0.5f
    val hz = sz * 0.5f
    val y = 0.014f
    addWorldQuad(
        quads, null, cam,
        Vec3(cx - hx, y, cz + hz),
        Vec3(cx + hx, y, cz + hz),
        Vec3(cx + hx, y, cz - hz),
        Vec3(cx - hx, y, cz - hz),
        baseColor = Color(0xFF0A0D16).copy(alpha = alpha),
        outlineColor = null,
        outlineW = 0f,
        doubleSided = true
    )
}

/**
 * Articulated 3D Cartoon Person (Grandpa Petrovich, Hired Workers, or Neighbors!)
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
    addGroundShadow(quads, cam, x, z, 0.72f, 0.72f, alpha = 0.32f)

    val stride = if (isWalking) sin(walkPhase) * 0.22f else 0f
    val armSwing = if (isWalking) -sin(walkPhase) * 0.24f else 0f
    val jumpY = if (isCheering || isShocked) kotlin.math.abs(sin(walkPhase * 2.2f)) * 0.16f else 0f

    val rad = facingYawDeg * (PI.toFloat() / 180f)
    val c = cos(rad); val s = sin(rad)
    fun offsetWorld(lx: Float, ly: Float, lz: Float): Vec3 =
        Vec3(x + lx * c - lz * s, ly + jumpY, z + lx * s + lz * c)

    val ink = Color(0xFF141822)

    val lLeg = offsetWorld(-0.13f, 0.36f, stride)
    val rLeg = offsetWorld(0.13f, 0.36f, -stride)
    addWorldBox(quads, hits, cam, lLeg.x, lLeg.y, lLeg.z, 0.19f, 0.72f, 0.20f, pantsColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)
    addWorldBox(quads, hits, cam, rLeg.x, rLeg.y, rLeg.z, 0.19f, 0.72f, 0.20f, pantsColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)

    // Boots
    val lBoot = offsetWorld(-0.13f, 0.08f, stride + 0.04f)
    val rBoot = offsetWorld(0.13f, 0.08f, -stride + 0.04f)
    addWorldBox(quads, null, cam, lBoot.x, lBoot.y, lBoot.z, 0.20f, 0.15f, 0.28f, Color(0xFF232833), outlineColor = ink, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rBoot.x, rBoot.y, rBoot.z, 0.20f, 0.15f, 0.28f, Color(0xFF232833), outlineColor = ink, yawDeg = facingYawDeg)

    val torso = offsetWorld(0f, 1.02f, 0f)
    addWorldBox(quads, hits, cam, torso.x, torso.y, torso.z, 0.50f, 0.64f, 0.30f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)
    if (isGrandpa) {
        val bib = offsetWorld(0f, 0.96f, 0.16f)
        addWorldBox(quads, null, cam, bib.x, bib.y, bib.z, 0.36f, 0.44f, 0.04f, Color(0xFF335B8C), outlineColor = ink, yawDeg = facingYawDeg)
    }

    val armLiftY = if (isCheering || isShocked) 1.38f else 1.02f
    val lArm = offsetWorld(-0.34f, armLiftY, armSwing)
    val rArm = offsetWorld(0.34f, armLiftY, -armSwing)
    addWorldBox(quads, null, cam, lArm.x, lArm.y, lArm.z, 0.16f, 0.48f, 0.16f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rArm.x, rArm.y, rArm.z, 0.16f, 0.48f, 0.16f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg)

    val head = offsetWorld(0f, 1.56f, 0f)
    addWorldBox(quads, hits, cam, head.x, head.y, head.z, 0.38f, 0.38f, 0.36f, Color(0xFFFFCBA8), outlineColor = ink, yawDeg = facingYawDeg, target = target)

    val lEye = offsetWorld(-0.08f, 1.60f, 0.19f)
    val rEye = offsetWorld(0.08f, 1.60f, 0.19f)
    val eyeSize = if (isShocked) 0.09f else 0.06f
    addWorldBox(quads, null, cam, lEye.x, lEye.y, lEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.4f, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rEye.x, rEye.y, rEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.4f, yawDeg = facingYawDeg)

    if (isGrandpa) {
        val stache = offsetWorld(0f, 1.48f, 0.20f)
        addWorldBox(quads, null, cam, stache.x, stache.y, stache.z, 0.32f, 0.10f, 0.08f, Color(0xFFF6F8FC), outlineColor = ink, outlineW = 1.5f, yawDeg = facingYawDeg)
        val cap = offsetWorld(0f, 1.79f, 0.02f)
        addWorldBox(quads, null, cam, cap.x, cap.y, cap.z, 0.44f, 0.13f, 0.44f, capColor, outlineColor = ink, yawDeg = facingYawDeg)
        val visor = offsetWorld(0f, 1.75f, 0.25f)
        addWorldBox(quads, null, cam, visor.x, visor.y, visor.z, 0.34f, 0.05f, 0.14f, Color(0xFF3E4A5C), outlineColor = ink, yawDeg = facingYawDeg)
        if (isShocked) {
            for (earSide in floatArrayOf(-1f, 1f)) {
                val puff = offsetWorld(earSide * (0.34f + kotlin.math.abs(sin(walkPhase * 4f)) * 0.18f), 1.66f, 0f)
                addWorldBox(quads, null, cam, puff.x, puff.y, puff.z, 0.18f, 0.18f, 0.18f, Color.White.copy(alpha = 0.85f), outlineColor = Color(0xFFFF5468), outlineW = 1.6f)
            }
        }
    } else {
        val hair = offsetWorld(0f, 1.78f, 0f)
        addWorldBox(quads, null, cam, hair.x, hair.y, hair.z, 0.41f, 0.14f, 0.40f, capColor, outlineColor = ink, yawDeg = facingYawDeg)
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
