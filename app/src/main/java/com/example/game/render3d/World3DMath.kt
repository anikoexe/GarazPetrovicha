package com.example.game.render3d

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import com.example.game.model.PartType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float)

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
}

data class ProjectedQuad(
    val points: List<Offset>,
    val depth: Float,
    val fillColor: Color,
    val textureBrush: ShaderBrush? = null,
    val textureAlpha: Float = 0.45f,
    val outlineColor: Color? = Color(0xFF141822),
    val outlineWidth: Float = 2.0f,
    val target: FocusedTarget? = null,
    val isXrayOverlay: Boolean = false,
    val specular: Boolean = false
)

data class TargetHitBox(
    val target: FocusedTarget,
    val minX: Float, val minY: Float,
    val maxX: Float, val maxY: Float,
    val depth: Float,
    val worldDist: Float
)

/**
 * First-person perspective camera with proper near-plane clipping and portrait-tuned FOV.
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
    val focal: Float = min(width, height) * 1.02f * fovScale.coerceIn(0.72f, 1.30f)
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
        val z = c.z.coerceAtLeast(0.18f)
        return Offset(cx + (c.x / z) * focal, cy - (c.y / z) * focal)
    }

    fun distTo(p: Vec3): Float {
        val dx = p.x - pos.x
        val dy = p.y - pos.y
        val dz = p.z - pos.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }
}

private val SUN_LIGHT = normalize(Vec3(0.38f, 0.86f, 0.34f))

private val CUBE_QUADS = arrayOf(
    intArrayOf(4, 5, 6, 7), // +Z
    intArrayOf(1, 0, 3, 2), // -Z
    intArrayOf(5, 1, 2, 6), // +X
    intArrayOf(0, 4, 7, 3), // -X
    intArrayOf(7, 6, 2, 3), // +Y
    intArrayOf(0, 1, 5, 4)  // -Y
)

/**
 * Clips a polygon against near plane z = 0.22f in camera space (Sutherland-Hodgman),
 * ensuring walking right next to walls, floors, and engine blocks stays 100% glitch-free!
 */
fun clipPolygonNear(camPts: List<Vec3>, nearZ: Float = 0.22f): List<Vec3> {
    if (camPts.isEmpty()) return emptyList()
    val out = ArrayList<Vec3>(camPts.size + 2)
    var prev = camPts.last()
    var prevInside = prev.z >= nearZ
    for (curr in camPts) {
        val currInside = curr.z >= nearZ
        if (currInside) {
            if (!prevInside) {
                val t = (nearZ - prev.z) / (curr.z - prev.z)
                out.add(Vec3(prev.x + (curr.x - prev.x) * t, prev.y + (curr.y - prev.y) * t, nearZ))
            }
            out.add(curr)
        } else if (prevInside) {
            val t = (nearZ - prev.z) / (curr.z - prev.z)
            out.add(Vec3(prev.x + (curr.x - prev.x) * t, prev.y + (curr.y - prev.y) * t, nearZ))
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
    textureBrush: ShaderBrush? = null,
    textureAlpha: Float = 0.45f,
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 2.0f,
    target: FocusedTarget? = null,
    isXrayOverlay: Boolean = false,
    doubleSided: Boolean = false,
    specular: Boolean = false
) {
    val camPts = listOf(
        cam.toCameraSpace(v0),
        cam.toCameraSpace(v1),
        cam.toCameraSpace(v2),
        cam.toCameraSpace(v3)
    )
    if (camPts.all { it.z < 0.22f }) return
    val clipped = clipPolygonNear(camPts)
    if (clipped.size < 3) return

    val screenPts = clipped.map { cam.projectCamSpace(it) }

    // Screen-space culling unless doubleSided or X-ray
    if (!doubleSided && !isXrayOverlay) {
        val ax = screenPts[1].x - screenPts[0].x
        val ay = screenPts[1].y - screenPts[0].y
        val bx = screenPts[2].x - screenPts[0].x
        val by = screenPts[2].y - screenPts[0].y
        if (ax * by - ay * bx >= 0f) return
    }

    val n = normalize(cross(sub(v1, v0), sub(v2, v0)))
    val ndotl = n.x * SUN_LIGHT.x + n.y * SUN_LIGHT.y + n.z * SUN_LIGHT.z
    val band = when {
        ndotl > 0.52f -> 1.12f
        ndotl > 0.05f -> 0.88f
        else -> 0.66f
    }
    val shaded = Color(
        red = (baseColor.red * band).coerceIn(0f, 1f),
        green = (baseColor.green * band).coerceIn(0f, 1f),
        blue = (baseColor.blue * band).coerceIn(0f, 1f),
        alpha = baseColor.alpha
    )

    var avgDepth = 0f
    for (cp in clipped) avgDepth += cp.z
    avgDepth /= clipped.size

    quads.add(
        ProjectedQuad(
            points = screenPts,
            depth = avgDepth,
            fillColor = shaded,
            textureBrush = textureBrush,
            textureAlpha = textureAlpha,
            outlineColor = outlineColor,
            outlineWidth = outlineW,
            target = target,
            isXrayOverlay = isXrayOverlay,
            specular = specular && ndotl > 0.5f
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
        val centerWorld = Vec3(
            (v0.x + v1.x + v2.x + v3.x) * 0.25f,
            (v0.y + v1.y + v2.y + v3.y) * 0.25f,
            (v0.z + v1.z + v2.z + v3.z) * 0.25f
        )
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
    textureBrush: ShaderBrush? = null,
    textureAlpha: Float = 0.45f,
    outlineColor: Color? = Color(0xFF141822),
    outlineW: Float = 2.0f,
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
            textureBrush = textureBrush,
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
 * Draws an articulated 3D Cartoon Person (Grandpa Petrovich or Garage Neighbor!)
 * with animated walking legs, swinging arms, rounded chunky head, cap/hair, and mustache!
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
    val stride = if (isWalking) sin(walkPhase) * 0.22f else 0f
    val armSwing = if (isWalking) -sin(walkPhase) * 0.24f else 0f
    val jumpY = if (isCheering || isShocked) kotlin.math.abs(sin(walkPhase * 2.2f)) * 0.16f else 0f

    val rad = facingYawDeg * (PI.toFloat() / 180f)
    val c = cos(rad); val s = sin(rad)
    fun offsetWorld(lx: Float, ly: Float, lz: Float): Vec3 =
        Vec3(x + lx * c - lz * s, ly + jumpY, z + lx * s + lz * c)

    val ink = Color(0xFF141822)

    // Left & Right Legs
    val lLeg = offsetWorld(-0.13f, 0.36f, stride)
    val rLeg = offsetWorld(0.13f, 0.36f, -stride)
    addWorldBox(quads, hits, cam, lLeg.x, lLeg.y, lLeg.z, 0.19f, 0.72f, 0.20f, pantsColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)
    addWorldBox(quads, hits, cam, rLeg.x, rLeg.y, rLeg.z, 0.19f, 0.72f, 0.20f, pantsColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)

    // Chunky Cartoon Torso / Overalls
    val torso = offsetWorld(0f, 1.02f, 0f)
    addWorldBox(quads, hits, cam, torso.x, torso.y, torso.z, 0.50f, 0.64f, 0.30f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg, target = target)
    if (isGrandpa) {
        // Blue denim overalls front bib
        val bib = offsetWorld(0f, 0.96f, 0.16f)
        addWorldBox(quads, null, cam, bib.x, bib.y, bib.z, 0.36f, 0.44f, 0.04f, Color(0xFF335B8C), outlineColor = ink, yawDeg = facingYawDeg)
    }

    // Left & Right Arms (raised up when shocked or cheering!)
    val armLiftY = if (isCheering || isShocked) 1.38f else 1.02f
    val lArm = offsetWorld(-0.34f, armLiftY, armSwing)
    val rArm = offsetWorld(0.34f, armLiftY, -armSwing)
    addWorldBox(quads, null, cam, lArm.x, lArm.y, lArm.z, 0.16f, 0.48f, 0.16f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rArm.x, rArm.y, rArm.z, 0.16f, 0.48f, 0.16f, shirtColor, outlineColor = ink, yawDeg = facingYawDeg)

    // Cartoon Head (warm peachy skin!)
    val head = offsetWorld(0f, 1.56f, 0f)
    addWorldBox(quads, hits, cam, head.x, head.y, head.z, 0.38f, 0.38f, 0.36f, Color(0xFFFFCBA8), outlineColor = ink, yawDeg = facingYawDeg, target = target)

    // Eyes on front face (+Z in local person coords)
    val lEye = offsetWorld(-0.08f, 1.60f, 0.19f)
    val rEye = offsetWorld(0.08f, 1.60f, 0.19f)
    val eyeSize = if (isShocked) 0.09f else 0.06f
    addWorldBox(quads, null, cam, lEye.x, lEye.y, lEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.4f, yawDeg = facingYawDeg)
    addWorldBox(quads, null, cam, rEye.x, rEye.y, rEye.z, eyeSize, eyeSize, 0.03f, Color.White, outlineColor = ink, outlineW = 1.4f, yawDeg = facingYawDeg)

    // Grandpa's signature thick white mustache & flat cap!
    if (isGrandpa) {
        val stache = offsetWorld(0f, 1.48f, 0.20f)
        addWorldBox(quads, null, cam, stache.x, stache.y, stache.z, 0.32f, 0.10f, 0.08f, Color(0xFFF6F8FC), outlineColor = ink, outlineW = 1.5f, yawDeg = facingYawDeg)
        val cap = offsetWorld(0f, 1.79f, 0.02f)
        addWorldBox(quads, null, cam, cap.x, cap.y, cap.z, 0.44f, 0.13f, 0.44f, capColor, outlineColor = ink, yawDeg = facingYawDeg)
        val visor = offsetWorld(0f, 1.75f, 0.25f)
        addWorldBox(quads, null, cam, visor.x, visor.y, visor.z, 0.34f, 0.05f, 0.14f, Color(0xFF3E4A5C), outlineColor = ink, yawDeg = facingYawDeg)
        // Shock steam puffs from ears!
        if (isShocked) {
            for (earSide in floatArrayOf(-1f, 1f)) {
                val puff = offsetWorld(earSide * (0.34f + kotlin.math.abs(sin(walkPhase * 4f)) * 0.18f), 1.66f, 0f)
                addWorldBox(quads, null, cam, puff.x, puff.y, puff.z, 0.18f, 0.18f, 0.18f, Color.White.copy(alpha = 0.85f), outlineColor = Color(0xFFFF5468), outlineW = 1.6f)
            }
        }
    } else {
        // Neighbor hair/beanie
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
