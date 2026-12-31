package com.example.game.render3d

import androidx.compose.ui.graphics.Color
import com.example.game.data.GameCatalog
import com.example.game.model.BodyStyle
import com.example.game.model.CarProject
import com.example.game.model.PaintFinish
import com.example.game.model.PartState
import com.example.game.model.PartType
import com.example.game.model.WheelStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class SculptedCarProfile(
    val len: Float,
    val wid: Float,
    val bh: Float,
    val cabBaseFrontZ: Float,
    val cabBaseBackZ: Float,
    val cabTopFrontZ: Float,
    val cabTopBackZ: Float,
    val cabTopWFactor: Float,
    val cabH: Float,
    val groundY: Float,
    val wheelRadius: Float,
    val isCabOverVan: Boolean = false,
    val roundHeadlights: Boolean = false
)

/**
 * Crisp, Straight, Non-Crooked Stylized Cartoon 3D Car Renderer (14 Distinct Silhouettes):
 * - Depth-biased single-sided windows, headlights, door handles, trim, and arches (ZERO Z-fighting or body poke-through!)
 * - True 3D hinged hood rotation with support prop rod
 * - Smooth 12-gon circular chrome-bezel headlights on classic cars & sleek DRL lenses on sport/modern cars
 * - Cartoon diagonal glass shine slashes (`isGlass = true`) on every window & lens
 * - Smooth 16-segment 5-spoke cartoon wheels seated in dark wheel-well arches
 */
fun buildSculptedProjectCar3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    tex: CartoonTexturePack,
    car: CarProject,
    state: FirstPersonWorldSnapshot,
    centerX: Float,
    centerZ: Float,
    hoodAngleDeg: Float,
    liftHeight: Float,
    animTime: Float,
    crankPhase: Float
) {
    val spec = GameCatalog.specById(car.specId)
    val partMap = car.parts.associateBy { it.partType }
    val tuning = car.tuning
    val isXray = state.scannerActive
    val ink = if (isXray) Color(0xFF2CE8B3).copy(alpha = 0.55f) else CARTOON_INK

    val bodyPart = partMap[PartType.BODY_RUST_PANELS]
    val floorPart = partMap[PartType.FLOOR_PAN]
    val sillsPart = partMap[PartType.SIDE_SILLS]
    val rustLevel = car.rustLevel
    val floorHoles = car.floorHoleLevel

    val prof = when (spec.bodyStyle) {
        BodyStyle.REAR_BOX_PYRIK -> SculptedCarProfile(3.25f, 1.54f, 0.56f, 0.65f, -0.78f, 0.35f, -0.58f, 0.78f, 0.56f, 0.36f, 0.32f, roundHeadlights = true)
        BodyStyle.MICRO_HATCH -> SculptedCarProfile(2.92f, 1.48f, 0.56f, 0.58f, -1.32f, 0.32f, -1.16f, 0.84f, 0.64f, 0.34f, 0.30f)
        BodyStyle.CLASSIC_SEDAN -> SculptedCarProfile(3.88f, 1.66f, 0.58f, 0.68f, -1.02f, 0.36f, -0.76f, 0.80f, 0.58f, 0.37f, 0.33f, roundHeadlights = true)
        BodyStyle.WEDGE_HATCH -> SculptedCarProfile(3.72f, 1.64f, 0.54f, 0.62f, -1.64f, 0.20f, -1.28f, 0.80f, 0.55f, 0.35f, 0.32f)
        BodyStyle.CARGO_VAN_KABLUK -> SculptedCarProfile(3.85f, 1.66f, 0.58f, 0.68f, -0.20f, 0.42f, -0.18f, 0.84f, 0.62f, 0.38f, 0.33f, roundHeadlights = true)
        BodyStyle.LIFTED_SUV -> SculptedCarProfile(3.58f, 1.74f, 0.64f, 0.62f, -1.58f, 0.34f, -1.36f, 0.84f, 0.68f, 0.48f, 0.39f, roundHeadlights = true)
        BodyStyle.BREAD_VAN_BUHANKA -> SculptedCarProfile(4.05f, 1.82f, 0.72f, 1.90f, -1.92f, 1.72f, -1.82f, 0.88f, 0.76f, 0.48f, 0.38f, isCabOverVan = true, roundHeadlights = true)
        BodyStyle.LONG_VOLGA -> SculptedCarProfile(4.32f, 1.76f, 0.56f, 0.76f, -1.12f, 0.42f, -0.82f, 0.80f, 0.56f, 0.37f, 0.34f, roundHeadlights = true)
        BodyStyle.PICKUP_TRUCK -> SculptedCarProfile(4.18f, 1.78f, 0.62f, 0.74f, -0.35f, 0.46f, -0.30f, 0.84f, 0.64f, 0.46f, 0.38f)
        BodyStyle.EURO_HATCH -> SculptedCarProfile(3.66f, 1.70f, 0.56f, 0.66f, -1.62f, 0.34f, -1.38f, 0.84f, 0.58f, 0.35f, 0.33f, roundHeadlights = true)
        BodyStyle.SPORT_SEDAN_E34 -> SculptedCarProfile(4.18f, 1.78f, 0.54f, 0.72f, -1.18f, 0.36f, -0.84f, 0.80f, 0.53f, 0.34f, 0.34f)
        BodyStyle.JDM_COUPE -> SculptedCarProfile(4.24f, 1.82f, 0.50f, 0.66f, -1.24f, 0.24f, -0.82f, 0.78f, 0.48f, 0.32f, 0.33f)
        BodyStyle.MODERN_LIFTBACK -> SculptedCarProfile(4.20f, 1.78f, 0.55f, 0.78f, -1.48f, 0.32f, -0.96f, 0.80f, 0.54f, 0.35f, 0.34f)
        BodyStyle.LUXURY_G_WAGON -> SculptedCarProfile(4.12f, 1.88f, 0.68f, 0.80f, -1.94f, 0.62f, -1.86f, 0.90f, 0.78f, 0.50f, 0.40f, roundHeadlights = true)
    }

    val len = prof.len
    val wid = prof.wid
    val bh = prof.bh

    // Soft rounded contact shadow strictly on LAYER_FLOOR_DECALS
    val shadowAlpha = (0.44f - liftHeight * 0.14f).coerceIn(0.14f, 0.44f)
    addGroundShadow(quads, cam, centerX, centerZ, wid * 1.24f, len * 1.08f, alpha = shadowAlpha)

    val vib = if (state.engineRunning) sin(animTime * (26f + state.engineRpm * 0.01f)) * 0.010f else 0f
    val carBaseY = prof.groundY + tuning.stance.heightOffset + liftHeight + vib
    val bodyY = carBaseY + bh * 0.5f
    val extAlpha = if (isXray) 0.22f else 1f

    val rawPaint = Color(tuning.paintHex)
    val bodyCol = when (bodyPart?.workStage ?: 3) {
        0 -> lerpColor3D(rawPaint, Color(0xFF944824), (rustLevel * 0.62f).coerceIn(0f, 0.70f))
        1 -> Color(0xFFA2AEBD)
        2 -> Color(0xFFE0E6F0)
        else -> rawPaint
    }.copy(alpha = extAlpha)

    val bodyGloss = (bodyPart?.workStage ?: 0) >= 3
    val paintTex = when {
        isXray -> null
        (bodyPart?.workStage ?: 0) == 0 && rustLevel > 0.2f -> tex.rustOverlay
        bodyGloss && tuning.paintFinish == PaintFinish.CHAMELEON -> tex.chameleonSheen
        bodyGloss && tuning.paintFinish == PaintFinish.METALLIC -> tex.metallicSheen
        else -> null
    }
    val paintTexAlpha = when {
        paintTex == tex.rustOverlay -> (rustLevel * 0.80f).coerceIn(0f, 0.80f)
        paintTex == tex.chameleonSheen -> 0.46f
        paintTex == tex.metallicSheen -> 0.34f
        else -> 0f
    }

    val rearLen = if (prof.isCabOverVan) len * 0.72f else len * 0.61f
    val rearZ = centerZ - (len * 0.5f) + rearLen * 0.5f
    val bayFrontZ = rearZ + rearLen * 0.5f
    val bayLen = len - rearLen

    // 1. Main Lower Body + Front Fenders
    addWorldBox(
        quads, hits, cam,
        centerX, bodyY, rearZ, wid, bh, rearLen,
        color = bodyCol,
        texture = paintTex,
        textureAlpha = paintTexAlpha,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.CarPart(PartType.BODY_RUST_PANELS, "Кузов и ЛКП", "Зачистить / покрасить кузов"),
        specular = bodyGloss
    )
    val fenderW = 0.25f
    val fenderZ = bayFrontZ + bayLen * 0.5f
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldBox(
            quads, null, cam,
            centerX + side * (wid * 0.5f - fenderW * 0.5f), bodyY, fenderZ,
            fenderW, bh, bayLen,
            color = bodyCol, texture = paintTex, textureAlpha = paintTexAlpha * 0.85f,
            outlineColor = ink, outlineW = 2.2f, specular = bodyGloss
        )
    }

    // Side body beltline molding, door handles & dark recessed wheel-well cutouts (depth-biased, single-sided!)
    val wheelZ = floatArrayOf(centerZ + len * 0.31f, centerZ - len * 0.31f)
    if (!isXray) {
        val trimCol = Color(0xFF272D3C)
        val chromeCol = Color(0xFFEDF4FC)
        val wellCol = Color(0xFF171A24)
        for (side in floatArrayOf(-1f, 1f)) {
            val sx = centerX + side * (wid * 0.506f)
            // Single-sided side beltline strip
            val stripZ0 = centerZ - len * 0.39f
            val stripZ1 = centerZ + len * 0.36f
            val stripY0 = bodyY - 0.055f
            val stripY1 = bodyY - 0.005f
            if (side > 0f) {
                addWorldQuad(quads, null, cam, Vec3(sx, stripY0, stripZ1), Vec3(sx, stripY0, stripZ0), Vec3(sx, stripY1, stripZ0), Vec3(sx, stripY1, stripZ1), trimCol, outlineColor = ink, outlineW = 1.0f, depthBias = -0.14f)
            } else {
                addWorldQuad(quads, null, cam, Vec3(sx, stripY0, stripZ0), Vec3(sx, stripY0, stripZ1), Vec3(sx, stripY1, stripZ1), Vec3(sx, stripY1, stripZ0), trimCol, outlineColor = ink, outlineW = 1.0f, depthBias = -0.14f)
            }
            // Chrome door handles
            addWorldBox(quads, null, cam, centerX + side * (wid * 0.515f), bodyY + 0.14f, centerZ + 0.06f, 0.035f, 0.045f, 0.17f, chromeCol, outlineColor = ink, outlineW = 1.3f, specular = true, depthBias = -0.16f)
            if (len > 3.6f && !prof.isCabOverVan && spec.bodyStyle != BodyStyle.CARGO_VAN_KABLUK) {
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.515f), bodyY + 0.14f, centerZ - 0.64f, 0.035f, 0.045f, 0.17f, chromeCol, outlineColor = ink, outlineW = 1.3f, specular = true, depthBias = -0.16f)
            }
            // Recessed wheel well + flared cartoon arch eyebrow above each wheel!
            val archCol = lerpColor3D(bodyCol, Color(0xFF1F2432), 0.35f)
            for (wz in wheelZ) {
                val wellHalf = prof.wheelRadius * 1.12f
                val wY0 = carBaseY - 0.02f
                val wY1 = carBaseY + prof.wheelRadius * 0.82f
                val wx = centerX + side * (wid * 0.504f)
                if (side > 0f) {
                    addWorldQuad(quads, null, cam, Vec3(wx, wY0, wz + wellHalf), Vec3(wx, wY0, wz - wellHalf), Vec3(wx, wY1, wz - wellHalf * 0.72f), Vec3(wx, wY1, wz + wellHalf * 0.72f), wellCol, outlineColor = ink, outlineW = 1.6f, depthBias = -0.06f)
                } else {
                    addWorldQuad(quads, null, cam, Vec3(wx, wY0, wz - wellHalf), Vec3(wx, wY0, wz + wellHalf), Vec3(wx, wY1, wz + wellHalf * 0.72f), Vec3(wx, wY1, wz - wellHalf * 0.72f), wellCol, outlineColor = ink, outlineW = 1.6f, depthBias = -0.06f)
                }
                // Crisp flared fender brow
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.515f), wY1 + 0.04f, wz, 0.07f, 0.075f, wellHalf * 1.65f, archCol, outlineColor = ink, outlineW = 1.5f, depthBias = -0.14f)
            }
        }
    }

    // 2. Sculpted Front Grille (customized per silhouette, depth-biased so zero clipping!)
    val grilleCol = when (spec.bodyStyle) {
        BodyStyle.LONG_VOLGA -> Color(0xFFE6EFFA)
        BodyStyle.EURO_HATCH -> Color(0xFF1F242E)
        else -> Color(0xFF252D3D)
    }.copy(alpha = extAlpha)
    val frontZ = centerZ + len * 0.5f
    addWorldBox(
        quads, null, cam,
        centerX, bodyY - 0.01f, frontZ - 0.04f,
        wid - fenderW * 1.32f, bh * 0.76f, 0.10f,
        color = grilleCol, outlineColor = ink, outlineW = 2.0f,
        specular = spec.bodyStyle == BodyStyle.LONG_VOLGA,
        depthBias = -0.10f
    )
    if (spec.bodyStyle == BodyStyle.SPORT_SEDAN_E34) {
        for (s in floatArrayOf(-0.15f, 0.15f)) {
            addWorldBox(quads, null, cam, centerX + s, bodyY + 0.02f, frontZ + 0.02f, 0.21f, 0.27f, 0.04f, Color(0xFF161B26).copy(alpha = extAlpha), outlineColor = Color(0xFFE6EFFA), outlineW = 2.2f, depthBias = -0.18f)
        }
    } else if (spec.bodyStyle == BodyStyle.EURO_HATCH) {
        addWorldBox(quads, null, cam, centerX, bodyY + 0.04f, frontZ + 0.02f, wid * 0.68f, 0.26f, 0.03f, Color(0xFF1D222D).copy(alpha = extAlpha), outlineColor = Color(0xFFFF384D), outlineW = 2.6f, depthBias = -0.18f)
    } else if (spec.bodyStyle == BodyStyle.JDM_COUPE) {
        addWorldBox(quads, null, cam, centerX, carBaseY + 0.16f, frontZ + 0.03f, wid * 0.56f, 0.24f, 0.08f, Color(0xFFDCE8F6).copy(alpha = extAlpha), texture = tex.carbonEngine, textureAlpha = 0.55f, outlineColor = ink, specular = true, depthBias = -0.18f)
    }

    // 3. Sculpted Tapered Cabin Greenhouse + Single-Sided Glossy Cartoon Windows (Front, Side, Rear!)
    val cabBaseY = carBaseY + bh
    addWorldTrapezoid(
        quads = quads, hits = hits, cam = cam,
        tx = centerX, baseY = cabBaseY, tz = centerZ,
        height = prof.cabH,
        bottomW = wid * 0.90f,
        bottomFrontZ = prof.cabBaseFrontZ,
        bottomBackZ = prof.cabBaseBackZ,
        topW = wid * prof.cabTopWFactor,
        topFrontZ = prof.cabTopFrontZ,
        topBackZ = prof.cabTopBackZ,
        color = bodyCol,
        texture = paintTex,
        textureAlpha = paintTexAlpha * 0.65f,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.CarPart(PartType.BODY_RUST_PANELS, "Кузов и крыша", "Обработать кузов"),
        specular = bodyGloss
    )

    val winPart = partMap[PartType.WINDSHIELD_TRIM]
    if (winPart?.installed != false) {
        val glassCol = (if (tuning.hasTintedGlass) Color(0xFF1A2438) else Color(0xFF83DDFB)).copy(alpha = if (isXray) 0.16f else 0.92f)
        val winBottomW = wid * 0.78f
        val winTopW = wid * (prof.cabTopWFactor - 0.10f)
        // Front Sloped Windshield (+Z outward normal, single-sided, depthBias = -0.20f -> ZERO clipping!)
        addWorldQuad(
            quads, hits, cam,
            Vec3(centerX - winBottomW * 0.5f, cabBaseY + 0.06f, centerZ + prof.cabBaseFrontZ + 0.015f),
            Vec3(centerX + winBottomW * 0.5f, cabBaseY + 0.06f, centerZ + prof.cabBaseFrontZ + 0.015f),
            Vec3(centerX + winTopW * 0.5f, cabBaseY + prof.cabH - 0.06f, centerZ + prof.cabTopFrontZ + 0.015f),
            Vec3(centerX - winTopW * 0.5f, cabBaseY + prof.cabH - 0.06f, centerZ + prof.cabTopFrontZ + 0.015f),
            baseColor = glassCol,
            outlineColor = ink, outlineW = 2.2f,
            target = FocusedTarget.CarPart(PartType.WINDSHIELD_TRIM, "Лобовое стекло", "Снять / заменить"),
            doubleSided = false,
            specular = true,
            isGlass = true,
            depthBias = -0.20f
        )
        // Rear Sloped Window (-Z outward normal, single-sided!)
        if (spec.bodyStyle != BodyStyle.CARGO_VAN_KABLUK) {
            addWorldQuad(
                quads, null, cam,
                Vec3(centerX + winBottomW * 0.48f, cabBaseY + 0.07f, centerZ + prof.cabBaseBackZ - 0.015f),
                Vec3(centerX - winBottomW * 0.48f, cabBaseY + 0.07f, centerZ + prof.cabBaseBackZ - 0.015f),
                Vec3(centerX - winTopW * 0.48f, cabBaseY + prof.cabH - 0.07f, centerZ + prof.cabTopBackZ - 0.015f),
                Vec3(centerX + winTopW * 0.48f, cabBaseY + prof.cabH - 0.07f, centerZ + prof.cabTopBackZ - 0.015f),
                baseColor = glassCol,
                outlineColor = ink, outlineW = 2.0f,
                doubleSided = false,
                specular = true,
                isGlass = true,
                depthBias = -0.20f
            )
        }
        // Side Windows (strictly outward single-sided so opposite side NEVER bleeds through!)
        for (side in floatArrayOf(-1f, 1f)) {
            val sxBot = centerX + side * (wid * 0.456f)
            val sxTop = centerX + side * (wid * prof.cabTopWFactor * 0.5f + 0.012f)
            val zFBot = centerZ + prof.cabBaseFrontZ - 0.10f
            val zBBot = centerZ + prof.cabBaseBackZ + 0.10f
            val zFTop = centerZ + prof.cabTopFrontZ - 0.08f
            val zBTop = centerZ + prof.cabTopBackZ + 0.08f
            val yB = cabBaseY + 0.07f
            val yT = cabBaseY + prof.cabH - 0.07f
            if (side > 0f) {
                addWorldQuad(quads, null, cam, Vec3(sxBot, yB, zFBot), Vec3(sxBot, yB, zBBot), Vec3(sxTop, yT, zBTop), Vec3(sxTop, yT, zFTop), glassCol, outlineColor = ink, outlineW = 1.9f, doubleSided = false, specular = true, isGlass = true, depthBias = -0.20f)
            } else {
                addWorldQuad(quads, null, cam, Vec3(sxBot, yB, zBBot), Vec3(sxBot, yB, zFBot), Vec3(sxTop, yT, zFTop), Vec3(sxTop, yT, zBTop), glassCol, outlineColor = ink, outlineW = 1.9f, doubleSided = false, specular = true, isGlass = true, depthBias = -0.20f)
            }
        }
    }

    // 4. SIGNATURE SILHOUETTE PROPS BY BODY STYLE!
    when (spec.bodyStyle) {
        BodyStyle.REAR_BOX_PYRIK -> {
            for (side in floatArrayOf(-1f, 1f)) {
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.53f), bodyY + 0.08f, centerZ - len * 0.25f, 0.14f, 0.24f, 0.42f, bodyCol, outlineColor = ink, depthBias = -0.10f)
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.54f), bodyY + 0.08f, centerZ - len * 0.04f, 0.12f, 0.20f, 0.05f, Color(0xFF1A202C).copy(alpha = extAlpha), outlineColor = ink, depthBias = -0.14f)
            }
        }
        BodyStyle.CARGO_VAN_KABLUK -> {
            val boxLen = len * 0.48f
            val boxZ = centerZ - len * 0.5f + boxLen * 0.5f + 0.04f
            addWorldBox(
                quads, hits, cam,
                centerX, cabBaseY + 0.48f, boxZ,
                wid * 0.96f, 0.98f, boxLen,
                color = lerpColor3D(bodyCol, Color(0xFFECEFF6), 0.35f).copy(alpha = extAlpha),
                texture = tex.corrugatedGate,
                textureAlpha = 0.30f,
                outlineColor = ink, outlineW = 2.4f,
                target = FocusedTarget.CarPart(PartType.BODY_RUST_PANELS, "Фургон «Каблук»", "Обработать будку"),
                specular = bodyGloss
            )
        }
        BodyStyle.PICKUP_TRUCK -> {
            val bedLen = len * 0.42f
            val bedZ = centerZ - len * 0.5f + bedLen * 0.5f + 0.04f
            for (side in floatArrayOf(-1f, 1f)) {
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.44f), cabBaseY + 0.16f, bedZ, 0.14f, 0.30f, bedLen, bodyCol, outlineColor = ink)
            }
            addWorldBox(quads, null, cam, centerX, cabBaseY + 0.03f, bedZ, wid * 0.78f, 0.06f, bedLen - 0.12f, Color(0xFF28303E).copy(alpha = extAlpha), texture = tex.diamondPlate, textureAlpha = 0.55f, outlineColor = ink)
            addWorldBox(quads, null, cam, centerX, cabBaseY + prof.cabH - 0.05f, centerZ - 0.42f, wid * 0.78f, 0.09f, 0.09f, Color(0xFFE4EEF8).copy(alpha = extAlpha), outlineColor = ink, specular = true)
            for (side in floatArrayOf(-1f, 1f)) {
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.38f), cabBaseY + prof.cabH * 0.5f, centerZ - 0.42f, 0.09f, prof.cabH, 0.09f, Color(0xFFE4EEF8).copy(alpha = extAlpha), outlineColor = ink)
            }
        }
        BodyStyle.LIFTED_SUV -> {
            addWorldBox(quads, null, cam, centerX, carBaseY + 0.34f, frontZ + 0.18f, wid * 0.72f, 0.34f, 0.08f, Color(0xFF232934).copy(alpha = extAlpha), outlineColor = ink, depthBias = -0.16f)
            addWorldBox(quads, null, cam, centerX, cabBaseY + prof.cabH + 0.09f, centerZ - 0.52f, wid * 0.72f, 0.09f, 1.35f, Color(0xFF2B3444).copy(alpha = extAlpha), outlineColor = ink)
        }
        BodyStyle.BREAD_VAN_BUHANKA -> {
            addWorldBox(quads, null, cam, centerX, cabBaseY + prof.cabH + 0.08f, centerZ - 0.10f, wid * 0.80f, 0.10f, 2.45f, Color(0xFF2B3444).copy(alpha = extAlpha), outlineColor = ink)
            addWorldBox(quads, null, cam, centerX, bodyY + 0.18f, centerZ - len * 0.5f - 0.14f, 0.62f, 0.62f, 0.24f, Color(0xFF1E222B).copy(alpha = extAlpha), outlineColor = ink, depthBias = -0.12f)
        }
        BodyStyle.LUXURY_G_WAGON -> {
            for (side in floatArrayOf(-1f, 1f)) {
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.42f), cabBaseY + 0.06f, centerZ + len * 0.40f, 0.10f, 0.09f, 0.18f, Color(0xFFFFB020).copy(alpha = extAlpha), outlineColor = ink, depthBias = -0.14f)
                addWorldBox(quads, null, cam, centerX + side * (wid * 0.52f), carBaseY - 0.02f, centerZ - 0.45f, 0.10f, 0.09f, 0.55f, Color(0xFFE5EFFA).copy(alpha = extAlpha), outlineColor = ink, specular = true, depthBias = -0.14f)
            }
            addWorldBox(quads, null, cam, centerX, bodyY + 0.24f, centerZ - len * 0.5f - 0.15f, 0.72f, 0.72f, 0.26f, Color(0xFF232833).copy(alpha = extAlpha), outlineColor = Color(0xFFD8E4F2), outlineW = 2.4f, specular = true, depthBias = -0.14f)
        }
        else -> Unit
    }

    // Side Wing Mirrors
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldBox(quads, null, cam, centerX + side * (wid * 0.55f), cabBaseY + 0.14f, centerZ + prof.cabBaseFrontZ - 0.08f, 0.14f, 0.11f, 0.16f, bodyCol, outlineColor = ink, outlineW = 1.9f, depthBias = -0.14f)
    }

    // Rear Bumper + Depth-Biased Taillights + Russian License Plates!
    val backZ = centerZ - len * 0.5f
    addWorldBox(quads, null, cam, centerX, carBaseY + 0.12f, backZ - 0.08f, wid * 1.02f, 0.19f, 0.15f, Color(0xFFD8E2EE).copy(alpha = extAlpha), outlineColor = ink, outlineW = 2.2f, specular = true, depthBias = -0.10f)
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldBox(quads, null, cam, centerX + side * (wid * 0.34f), bodyY + 0.05f, backZ - 0.02f, 0.26f, 0.17f, 0.06f, Color(0xFFEC2E42).copy(alpha = extAlpha), outlineColor = ink, outlineW = 1.9f, depthBias = -0.18f)
        addWorldBox(quads, null, cam, centerX + side * (wid * 0.45f), bodyY + 0.05f, backZ - 0.02f, 0.09f, 0.17f, 0.06f, Color(0xFFFFB224).copy(alpha = extAlpha), outlineColor = ink, outlineW = 1.6f, depthBias = -0.18f)
    }
    addWorldBox(quads, null, cam, centerX, bodyY - 0.08f, backZ - 0.02f, 0.48f, 0.14f, 0.04f, Color(0xFFF6F9FE).copy(alpha = extAlpha), outlineColor = ink, outlineW = 1.6f, depthBias = -0.18f)
    addWorldBox(quads, null, cam, centerX, carBaseY + 0.12f, frontZ + 0.19f, 0.48f, 0.13f, 0.04f, Color(0xFFF6F9FE).copy(alpha = extAlpha), outlineColor = ink, outlineW = 1.6f, depthBias = -0.18f)

    // Racing Stripes & Spoiler
    if (tuning.hasRacingStripes && !isXray) {
        val stripeZ = centerZ + (prof.cabTopFrontZ + prof.cabTopBackZ) * 0.5f
        val stripeLen = abs(prof.cabTopFrontZ - prof.cabTopBackZ) * 0.85f
        for (sx in floatArrayOf(-0.18f, 0.18f)) {
            addWorldBox(quads, null, cam, centerX + sx, cabBaseY + prof.cabH + 0.015f, stripeZ, 0.13f, 0.02f, stripeLen, Color(tuning.stripeHex), outlineColor = null, depthBias = -0.18f)
        }
    }
    if (tuning.hasSpoiler || spec.bodyStyle == BodyStyle.JDM_COUPE) {
        val spZ = centerZ - len * 0.44f
        val spY = cabBaseY + 0.24f
        addWorldBox(quads, null, cam, centerX, spY, spZ, wid * 0.92f, 0.07f, 0.24f, Color(0xFF1F2634).copy(alpha = extAlpha), outlineColor = ink, outlineW = 2.0f, specular = true)
        for (side in floatArrayOf(-0.34f, 0.34f)) {
            addWorldBox(quads, null, cam, centerX + side * wid, spY - 0.12f, spZ, 0.06f, 0.22f, 0.14f, Color(0xFF1F2634).copy(alpha = extAlpha), outlineColor = ink)
        }
    }

    // TRUE 3D HINGED HOOD (properly rotates around cowl hinge instead of shrinking!) + Prop Rod!
    val hoodRad = hoodAngleDeg * (PI.toFloat() / 180f)
    val hLen = bayLen * 0.96f
    val hoodHalfW = (wid - fenderW * 1.32f) * 0.5f
    val hingeY = cabBaseY + 0.02f
    val tipY = hingeY + sin(hoodRad) * hLen
    val tipZ = bayFrontZ + cos(hoodRad) * hLen
    addWorldQuad(
        quads, hits, cam,
        Vec3(centerX - hoodHalfW, tipY, tipZ),
        Vec3(centerX + hoodHalfW, tipY, tipZ),
        Vec3(centerX + hoodHalfW, hingeY, bayFrontZ),
        Vec3(centerX - hoodHalfW, hingeY, bayFrontZ),
        baseColor = bodyCol,
        texture = paintTex,
        textureAlpha = paintTexAlpha * 0.8f,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.HoodLatch,
        doubleSided = true,
        specular = bodyGloss,
        depthBias = -0.10f
    )
    if (hoodAngleDeg > 18f && !isXray) {
        // Steel hood prop rod holding open hood!
        val propX = centerX + hoodHalfW * 0.72f
        val propBotY = cabBaseY - 0.04f
        val propTopY = hingeY + sin(hoodRad) * (hLen * 0.62f)
        val propZ = bayFrontZ + cos(hoodRad) * (hLen * 0.62f)
        addWorldBox(quads, null, cam, propX, (propBotY + propTopY) * 0.5f, propZ, 0.03f, (propTopY - propBotY).coerceAtLeast(0.1f), 0.03f, Color(0xFFDCE6F4), outlineColor = ink, outlineW = 1.2f)
    }

    // Front Bumper + Bumper Over-riders + Classic Round OR Modern Sleek Headlights!
    val bumperPart = partMap[PartType.FRONT_BUMPER]
    if (bumperPart?.installed != false) {
        val bCol = (if ((bumperPart?.condition ?: 100) < 60) Color(0xFF7B5747) else Color(0xFFE0E8F4)).copy(alpha = extAlpha)
        addWorldBox(
            quads, hits, cam,
            centerX, carBaseY + 0.13f, frontZ + 0.09f,
            wid * 1.04f, 0.20f, 0.17f,
            color = bCol, outlineColor = ink, outlineW = 2.2f,
            target = FocusedTarget.CarPart(PartType.FRONT_BUMPER, "Передний бампер", "Открутить / заменить"),
            specular = (bumperPart?.condition ?: 100) >= 65,
            depthBias = -0.10f
        )
        for (side in floatArrayOf(-0.28f, 0.28f)) {
            addWorldBox(quads, null, cam, centerX + side * wid, carBaseY + 0.16f, frontZ + 0.18f, 0.09f, 0.22f, 0.06f, Color(0xFF202530).copy(alpha = extAlpha), outlineColor = ink, depthBias = -0.16f)
        }
    }
    val hlPart = partMap[PartType.HEADLIGHTS]
    if (hlPart?.installed != false) {
        val hlCol = when {
            tuning.hasXenonLights -> Color(0xFFB4F6FF)
            (hlPart?.condition ?: 100) < 60 -> Color(0xFFA89A68)
            else -> Color(0xFFFFF08A)
        }.copy(alpha = extAlpha)
        for (side in floatArrayOf(-1f, 1f)) {
            val hx = centerX + side * (wid * 0.33f)
            val hy = bodyY + 0.05f
            if (prof.roundHeadlights) {
                // Smooth 12-gon circular chrome bezel + glossy cartoon round glass lens!
                addWorldCircleZ(quads, null, cam, hx, hy, frontZ + 0.025f, radius = 0.145f, facingSignZ = 1f, segments = 12, color = Color(0xFFE6EEF8).copy(alpha = extAlpha), outlineColor = ink, outlineW = 2.0f, specular = true, depthBias = -0.17f)
                addWorldCircleZ(quads, hits, cam, hx, hy, frontZ + 0.035f, radius = 0.112f, facingSignZ = 1f, segments = 12, color = hlCol, outlineColor = ink, outlineW = 1.6f, target = FocusedTarget.CarPart(PartType.HEADLIGHTS, "Фары", "Открутить / заменить"), specular = true, isGlass = true, depthBias = -0.22f)
            } else {
                addWorldBox(
                    quads, hits, cam,
                    hx, hy, frontZ + 0.02f,
                    0.28f, 0.20f, 0.07f,
                    color = hlCol, outlineColor = ink, outlineW = 2.0f,
                    target = FocusedTarget.CarPart(PartType.HEADLIGHTS, "Фары", "Открутить / заменить"),
                    specular = true,
                    depthBias = -0.18f
                )
            }
            // Amber corner turn signal
            addWorldBox(
                quads, null, cam,
                centerX + side * (wid * 0.455f), hy, frontZ + 0.015f,
                0.08f, 0.17f, 0.06f,
                color = Color(0xFFFF9A24).copy(alpha = extAlpha), outlineColor = ink, outlineW = 1.6f,
                depthBias = -0.18f
            )
            if (state.engineRunning && !isXray) {
                val bx = centerX + side * (wid * 0.34f)
                val bz = frontZ + 0.15f
                addWorldQuad(
                    quads, null, cam,
                    Vec3(bx - 0.18f, 0.03f, bz),
                    Vec3(bx + 0.18f, 0.03f, bz),
                    Vec3(bx + 0.56f, 0.03f, bz + 1.9f),
                    Vec3(bx - 0.56f, 0.03f, bz + 1.9f),
                    baseColor = hlCol.copy(alpha = 0.24f),
                    outlineColor = null,
                    doubleSided = true,
                    renderLayer = LAYER_FLOOR_DECALS
                )
            }
        }
    }

    // UNDERBODY: Floor Pan with Visible Rust Holes, Side Sills, Exhaust Muffler!
    val floorCol = when (floorPart?.workStage ?: 0) {
        0 -> Color(0xFF6B3620)
        1 -> Color(0xFFA8B5C5)
        2 -> Color(0xFF232934)
        else -> Color(0xFF394558)
    }
    addWorldBox(
        quads, hits, cam,
        centerX, carBaseY - 0.03f, centerZ - 0.15f,
        wid * 0.84f, 0.07f, len * 0.72f,
        color = floorCol,
        texture = if ((floorPart?.workStage ?: 0) == 0) tex.rustOverlay else tex.diamondPlate,
        textureAlpha = 0.58f,
        outlineColor = ink,
        target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Днище кузова", "Вварить латки / антикор")
    )
    if ((floorPart?.workStage ?: 0) == 0 && floorHoles > 0.25f) {
        val holeCol = Color(0xFF0A0C12)
        val rustRim = Color(0xFFD94A1E)
        addWorldBox(quads, hits, cam, centerX - 0.26f, carBaseY - 0.07f, centerZ + 0.12f, 0.38f, 0.02f, 0.48f, holeCol, outlineColor = rustRim, outlineW = 2.6f, target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Дыра в днище!", "Взять сварку и заварить!"), depthBias = -0.10f)
        addWorldBox(quads, hits, cam, centerX + 0.28f, carBaseY - 0.07f, centerZ - 0.45f, 0.36f, 0.02f, 0.52f, holeCol, outlineColor = rustRim, outlineW = 2.6f, target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Дыра в днище!", "Взять сварку и заварить!"), depthBias = -0.10f)
    }
    val sillsCol = when (sillsPart?.workStage ?: 0) {
        0 -> Color(0xFF7B3B22)
        1 -> Color(0xFFB3BECA)
        2 -> Color(0xFF252C38)
        else -> bodyCol
    }
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldBox(
            quads, hits, cam,
            centerX + side * (wid * 0.49f), carBaseY + 0.03f, centerZ - 0.10f,
            0.14f, 0.14f, len * 0.52f,
            color = sillsCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.SIDE_SILLS, "Пороги", "Переварить пороги"),
            depthBias = -0.06f
        )
    }
    val exPart = partMap[PartType.EXHAUST_SYSTEM]
    if (exPart?.installed != false) {
        val exCol = if (tuning.hasSportExhaust) Color(0xFFE4EFFA) else Color(0xFF8B624E)
        addWorldBox(
            quads, hits, cam,
            centerX + 0.34f, carBaseY - 0.11f, centerZ - 0.45f,
            if (tuning.hasSportExhaust) 0.14f else 0.10f, 0.10f, len * 0.68f,
            color = exCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.EXHAUST_SYSTEM, "Глушитель", "Открутить / заменить"),
            specular = tuning.hasSportExhaust
        )
        addWorldBox(quads, null, cam, centerX + 0.34f, carBaseY - 0.10f, centerZ - len * 0.42f, 0.24f, 0.18f, 0.46f, exCol, outlineColor = ink, specular = tuning.hasSportExhaust)
    }

    // 5. SMOOTH 16-SEGMENT 5-SPOKE 3D WHEELS + BRAKE DISCS + COIL SPRINGS!
    val wheelPart = partMap[PartType.WHEELS_TIRES]
    val brakePart = partMap[PartType.BRAKE_DISCS]
    val suspPart = partMap[PartType.SUSPENSION_SPRINGS]
    val wheelXOff = wid * 0.50f + 0.04f
    val wheelY = prof.wheelRadius + liftHeight
    val rimColor = when (tuning.wheelStyle) {
        WheelStyle.STOCK -> Color(0xFFCAD4E2)
        WheelStyle.ALLOY_SPORT -> Color(0xFFF2F8FF)
        WheelStyle.GOLD_MESH -> Color(0xFFFFC83D)
        WheelStyle.DEEP_DISH -> Color(0xFFFF6842)
    }
    for (wz in wheelZ) {
        for (side in floatArrayOf(-1f, 1f)) {
            if (suspPart?.installed != false) {
                addWorldBox(quads, hits, cam, centerX + side * (wid * 0.35f), wheelY + 0.24f, wz, 0.13f, 0.40f, 0.13f, Color(0xFFFF5C38), outlineColor = ink, target = FocusedTarget.CarPart(PartType.SUSPENSION_SPRINGS, "Стойки и пружины", "Открутить / заменить"))
            }
            if (brakePart?.installed != false) {
                addWorldBox(quads, hits, cam, centerX + side * (wheelXOff - 0.14f), wheelY, wz, 0.07f, 0.34f, 0.34f, Color(0xFFC8D2E0), outlineColor = ink, target = FocusedTarget.CarPart(PartType.BRAKE_DISCS, "Тормоза", "Открутить / заменить"))
            }
            if (wheelPart?.installed != false) {
                val tw = if (tuning.wheelStyle == WheelStyle.DEEP_DISH) 0.30f else 0.22f
                addWorldWheelOctagon(
                    quads = quads,
                    hits = hits,
                    cam = cam,
                    cx = centerX + side * wheelXOff,
                    cy = wheelY,
                    cz = wz,
                    width = tw,
                    outerRadius = prof.wheelRadius,
                    rimRadius = prof.wheelRadius * 0.63f,
                    tireColor = Color(0xFF212530).copy(alpha = extAlpha),
                    rimColor = rimColor.copy(alpha = extAlpha),
                    outlineColor = ink,
                    target = FocusedTarget.CarPart(PartType.WHEELS_TIRES, "Колёса", "Открутить / заменить"),
                    sideSign = side
                )
            }
        }
    }

    // 6. DETAILED 4-LAYER DEEP 3D ENGINE BAY (ALWAYS VISIBLE WHEN HOOD OPEN OR X-RAY SCANNER!)
    if (hoodAngleDeg > 4f || isXray || car.liftRaised) {
        val engY = carBaseY + 0.24f
        val engZ = bayFrontZ + bayLen * 0.48f

        addWorldBox(quads, null, cam, centerX, engY - 0.06f, engZ, 0.48f, 0.26f, 0.78f, Color(0xFF475061), texture = tex.carbonEngine, textureAlpha = 0.55f, outlineColor = ink)

        addSculptedEnginePart3D(quads, hits, cam, PartType.CRANKSHAFT_BEARINGS, centerX, engY - 0.15f, engZ, 0.18f, 0.14f, 0.72f, Color(0xFFD0DAEB), state, partMap)
        val pZ = floatArrayOf(-0.24f, -0.08f, 0.08f, 0.24f)
        val pOff = floatArrayOf(0f, PI.toFloat(), PI.toFloat(), 0f)
        for (i in 0..3) {
            val stroke = sin(crankPhase + pOff[i]) * 0.06f
            addSculptedEnginePart3D(quads, hits, cam, PartType.PISTONS_RINGS, centerX, engY + 0.05f + stroke, engZ + pZ[i], 0.13f, 0.13f, 0.13f, Color(0xFFEAF2FF), state, partMap)
        }
        addSculptedEnginePart3D(quads, hits, cam, PartType.HEAD_GASKET, centerX, engY + 0.13f, engZ, 0.46f, 0.036f, 0.74f, Color(0xFF2CE8B3), state, partMap, brokenCol = Color(0xFFFF3855))
        addSculptedEnginePart3D(quads, hits, cam, PartType.CYLINDER_HEAD, centerX, engY + 0.22f, engZ, 0.46f, 0.14f, 0.74f, Color(0xFFC2CDE0), state, partMap)
        addSculptedEnginePart3D(quads, hits, cam, PartType.CAMSHAFT, centerX, engY + 0.31f, engZ, 0.12f, 0.10f, 0.68f, Color(0xFFF0BE4A), state, partMap)
        addSculptedEnginePart3D(quads, hits, cam, PartType.VALVE_COVER, centerX, engY + 0.37f, engZ, 0.42f, 0.11f, 0.70f, Color(0xFFE84858), state, partMap)
        if (partMap[PartType.VALVE_COVER]?.installed == true && !isXray) {
            addWorldCylinderY(quads, null, cam, centerX - 0.02f, engY + 0.42f, engZ - 0.06f, 0.19f, 0.09f, segments = 12, color = Color(0xFF396BB5), outlineColor = ink, specular = true)
        }
        for (i in 0..3) {
            addSculptedEnginePart3D(quads, hits, cam, PartType.SPARK_PLUGS, centerX + 0.28f, engY + 0.34f, engZ - 0.22f + i * 0.15f, 0.06f, 0.15f, 0.06f, Color.White, state, partMap, brokenCol = Color(0xFF7B5742))
        }
        addSculptedEnginePart3D(quads, hits, cam, PartType.RADIATOR, centerX, engY + 0.11f, frontZ - 0.22f, 0.94f, 0.40f, 0.11f, Color(0xFF45ADEF), state, partMap)
        addSculptedEnginePart3D(quads, hits, cam, PartType.BATTERY, centerX - 0.46f, engY + 0.16f, engZ + 0.14f, 0.28f, 0.24f, 0.24f, Color(0xFF283142), state, partMap)
        if (partMap[PartType.BATTERY]?.installed == true && !isXray) {
            addWorldBox(quads, null, cam, centerX - 0.52f, engY + 0.30f, engZ + 0.19f, 0.05f, 0.05f, 0.05f, Color(0xFFFF384D), outlineColor = ink)
            addWorldBox(quads, null, cam, centerX - 0.40f, engY + 0.30f, engZ + 0.19f, 0.05f, 0.05f, 0.05f, Color(0xFF38A3F1), outlineColor = ink)
        }
        addSculptedEnginePart3D(quads, hits, cam, PartType.ALTERNATOR, centerX + 0.37f, engY + 0.15f, engZ + 0.24f, 0.20f, 0.20f, 0.20f, Color(0xFFC9D5E6), state, partMap)
        addSculptedEnginePart3D(quads, hits, cam, PartType.DRIVE_BELT, centerX + 0.16f, engY + 0.18f, engZ + 0.40f, 0.42f, 0.22f, 0.05f, Color(0xFF252A34), state, partMap, brokenCol = Color(0xFF9E5A2E))
        addSculptedEnginePart3D(quads, hits, cam, PartType.STARTER, centerX - 0.35f, engY + 0.02f, engZ - 0.14f, 0.16f, 0.16f, 0.28f, Color(0xFF93A2B8), state, partMap)
        if (tuning.hasTurboKit) {
            addWorldCylinderY(quads, null, cam, centerX - 0.32f, engY + 0.22f, engZ - 0.10f, 0.13f, 0.20f, segments = 10, color = Color(0xFFA66BFF), outlineColor = ink, specular = true)
        }
    }
}

private fun addSculptedEnginePart3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    type: PartType,
    tx: Float, ty: Float, tz: Float,
    sx: Float, sy: Float, sz: Float,
    healthyCol: Color,
    state: FirstPersonWorldSnapshot,
    partMap: Map<PartType, PartState>,
    brokenCol: Color = Color(0xFF9C5438)
) {
    val part = partMap[type] ?: return
    if (!part.installed) return
    val broken = part.condition < 65
    val xrayDefect = state.scannerActive && broken
    val sel = state.selectedPart == type
    val col = when {
        xrayDefect -> Color(0xFFFF465E)
        broken -> brokenCol
        else -> healthyCol
    }.copy(alpha = if (state.scannerActive && !broken) 0.35f else 1f)

    addWorldBox(
        quads, hits, cam,
        tx, ty, tz, sx, sy, sz,
        color = col,
        outlineColor = if (sel || xrayDefect) Color(0xFFFFD15C) else CARTOON_INK,
        outlineW = if (sel || xrayDefect) 3.0f else 1.9f,
        target = FocusedTarget.CarPart(type, type.displayName, "Слой ${type.layer} • ${part.condition}%"),
        isXrayOverlay = xrayDefect,
        specular = !broken
    )
}
