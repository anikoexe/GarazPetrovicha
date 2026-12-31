package com.example.game.render3d

import android.graphics.Matrix
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.data.BusinessCatalog
import com.example.game.model.ActiveDelivery
import com.example.game.model.ActiveGarageHazard
import com.example.game.model.CarProject
import com.example.game.model.EquippedTool
import com.example.game.model.GarageHazardType
import com.example.game.model.GrandpaMood
import com.example.game.model.GraphicsQuality
import com.example.game.model.GraphicsSettings
import com.example.game.model.HiredWorker
import com.example.game.model.OwnedProperty
import com.example.game.model.PropertySpec
import com.example.game.model.SideJob
import com.example.game.model.WorldCallout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class CustomerBayState(
    val job: SideJob,
    val progress: Int = 0,
    val carRollProgress: Float = 0f,
    val leaving: Boolean = false,
    val bodyColorHex: Long = 0xFF3E92CC,
    val shirtColorHex: Long = 0xFFFF7A33
)

data class FirstPersonWorldSnapshot(
    val car: CarProject? = null,
    val carRollInProgress: Float = 1f,
    val selectedPart: com.example.game.model.PartType? = null,
    val equippedTool: EquippedTool = EquippedTool.HANDS,
    val toolSwingNonce: Long = 0L,
    val scannerActive: Boolean = false,
    val engineRunning: Boolean = false,
    val engineRpm: Float = 900f,
    val grandpaMood: GrandpaMood = GrandpaMood.HAPPY,
    val customerBay: CustomerBayState? = null,
    val activeProperty: OwnedProperty = OwnedProperty("grandpa_garage", 1),
    val propertySpec: PropertySpec = BusinessCatalog.properties.first(),
    val hiredWorkers: List<HiredWorker> = emptyList(),
    val activeDelivery: ActiveDelivery? = null,
    val activeHazard: ActiveGarageHazard? = null,
    val worldCallout: WorldCallout? = null,
    val graphics: GraphicsSettings = GraphicsSettings(),
    val teleportRequest: Pair<Long, WalkWaypoint>? = null
)

enum class WalkWaypoint(val x: Float, val z: Float, val yaw: Float, val pitch: Float) {
    CENTER(x = 0.25f, z = 3.45f, yaw = -22f, pitch = -5f),
    ENGINE_BAY(x = -1.65f, z = 2.05f, yaw = -2f, pitch = -26f),
    UNDER_CAR(x = -1.65f, z = 1.65f, yaw = 0f, pitch = 16f),
    GRANDPA(x = 1.15f, z = -1.2f, yaw = 38f, pitch = -4f),
    CUSTOMER_BAY(x = 2.4f, z = 2.95f, yaw = 10f, pitch = -8f),
    WORKBENCH(x = -4.2f, z = -1.6f, yaw = -70f, pitch = -6f),
    DELIVERY_GATE(x = 0.35f, z = 2.65f, yaw = 180f, pitch = -10f),
    FUSE_BOX(x = -3.85f, z = -3.15f, yaw = -24f, pitch = 4f)
}

/**
 * Widescreen Horizontal 3D Stylized Cartoon Garage Engine:
 * - TRUE 3D WORLD-SPACE PERSPECTIVE TEXTURE MAPPING via Matrix.setPolyToPoly + BitmapShader.setLocalMatrix!
 *   Every brick, floor tile, wood plank, rust patch, and hatch line stays 100% glued to its 3D surface!
 * - Hardware AGSL RuntimeShader post-processing (volumetric bloom, X-Ray scanlines, interference glitches)
 * - 14 sculpted 3D car body silhouettes + smooth 12-segment 5-spoke wheels + cylindrical copper still & drums
 * - Pitch-reactive sky horizon + subdivided crisp garage walls + detailed workshop interior!
 */
@Composable
fun FirstPersonGarageWorld(
    snapshot: FirstPersonWorldSnapshot,
    onFocusedTargetChanged: (FocusedTarget?) -> Unit,
    onDirectTapTarget: (FocusedTarget) -> Unit,
    onPlayerMoved: () -> Unit = {},
    onFpsUpdated: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val textures = remember { CartoonTexturePack() }
    val shaderEngine = remember { GarageShaderEngine() }

    // Reusable zero-allocation Android graphics helpers for true 3D perspective UV mapping
    val nativePath = remember { AndroidPath() }
    val uvMatrix = remember { Matrix() }
    val srcBuf = remember { FloatArray(8) }
    val dstBuf = remember { FloatArray(8) }
    val texPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG or AndroidPaint.FILTER_BITMAP_FLAG).apply {
            style = AndroidPaint.Style.FILL
        }
    }

    val calloutPaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            textAlign = AndroidPaint.Align.CENTER
            isFakeBoldText = true
            textSize = 36f
        }
    }
    val calloutStrokePaint = remember {
        AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            textAlign = AndroidPaint.Align.CENTER
            isFakeBoldText = true
            textSize = 36f
            style = AndroidPaint.Style.STROKE
            strokeWidth = 8f
            color = android.graphics.Color.rgb(18, 22, 32)
        }
    }

    var playerX by remember { mutableFloatStateOf(WalkWaypoint.CENTER.x) }
    var playerZ by remember { mutableFloatStateOf(WalkWaypoint.CENTER.z) }
    var playerYaw by remember { mutableFloatStateOf(WalkWaypoint.CENTER.yaw) }
    var playerPitch by remember { mutableFloatStateOf(WalkWaypoint.CENTER.pitch) }
    var walkBob by remember { mutableFloatStateOf(0f) }

    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }

    var animTime by remember { mutableFloatStateOf(0f) }
    var crankPhase by remember { mutableFloatStateOf(0f) }
    var hoodAngle by remember { mutableFloatStateOf(0f) }
    var liftHeight by remember { mutableFloatStateOf(0f) }
    var bay1Roll by remember { mutableFloatStateOf(1f) }
    var bay2Roll by remember { mutableFloatStateOf(0f) }
    var gate2Open by remember { mutableFloatStateOf(0f) }
    var deliveryRoll by remember { mutableFloatStateOf(0f) }
    var toolSwing by remember { mutableFloatStateOf(0f) }
    var calloutAge by remember { mutableFloatStateOf(99f) }
    var movedNotified by remember { mutableStateOf(false) }

    var latestSnap by remember { mutableStateOf(snapshot) }
    latestSnap = snapshot

    val hitBoxes = remember { mutableListOf<TargetHitBox>() }
    var lastReportedFocus by remember { mutableStateOf<FocusedTarget?>(null) }

    LaunchedEffect(snapshot.teleportRequest?.first) {
        snapshot.teleportRequest?.second?.let { wp ->
            playerX = wp.x
            playerZ = wp.z
            playerYaw = wp.yaw
            playerPitch = wp.pitch
        }
    }

    LaunchedEffect(snapshot.car?.id) {
        if (snapshot.car != null) bay1Roll = 0f
    }

    LaunchedEffect(snapshot.toolSwingNonce) {
        if (snapshot.toolSwingNonce != 0L) toolSwing = 1f
    }

    LaunchedEffect(snapshot.activeDelivery?.id) {
        deliveryRoll = 0f
    }

    LaunchedEffect(snapshot.worldCallout?.id) {
        if (snapshot.worldCallout != null) calloutAge = 0f
    }

    // 60 FPS Simulation & Movement Loop
    LaunchedEffect(Unit) {
        var lastNs = 0L
        var fpsFrames = 0
        var fpsTimer = 0f
        while (true) {
            withFrameNanos { ns ->
                val dt = if (lastNs == 0L) 0.016f else ((ns - lastNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastNs = ns
                animTime += dt
                calloutAge += dt
                fpsFrames++
                fpsTimer += dt
                if (fpsTimer >= 0.5f) {
                    onFpsUpdated((fpsFrames / fpsTimer).roundToInt())
                    fpsFrames = 0
                    fpsTimer = 0f
                }

                val s = latestSnap
                val oilSlow = if (s.activeHazard?.type == GarageHazardType.OIL_SPILL &&
                    hypot((playerX - 0.5f).toDouble(), (playerZ - 1.4f).toDouble()) < 1.9
                ) 0.48f else 1.0f

                val moveMag = hypot(joyX.toDouble(), joyY.toDouble()).toFloat()
                if (moveMag > 0.08f) {
                    val speed = 3.35f * oilSlow * dt
                    val yawRad = playerYaw * (PI.toFloat() / 180f)
                    val fwdX = sin(yawRad)
                    val fwdZ = -cos(yawRad)
                    val rightX = cos(yawRad)
                    val rightZ = sin(yawRad)
                    val nx = playerX + (fwdX * (-joyY) + rightX * joyX) * speed
                    val nz = playerZ + (fwdZ * (-joyY) + rightZ * joyX) * speed

                    playerX = nx.coerceIn(-5.3f, 5.3f)
                    playerZ = nz.coerceIn(-4.2f, 5.1f)
                    walkBob += dt * 11f * moveMag.coerceAtMost(1f)
                    if (!movedNotified) {
                        movedNotified = true
                        onPlayerMoved()
                    }
                }

                val goalHood = if (s.car?.hoodOpen == true) 62f else 0f
                hoodAngle += (goalHood - hoodAngle) * (dt * 6f).coerceAtMost(1f)

                val goalLift = if (s.car?.liftRaised == true) 1.38f else 0f
                liftHeight += (goalLift - liftHeight) * (dt * 5.2f).coerceAtMost(1f)

                if (s.car != null && bay1Roll < 1f) {
                    bay1Roll = (bay1Roll + dt * 0.65f).coerceAtMost(1f)
                }

                val cust = s.customerBay
                val targetRoll2 = when {
                    cust == null -> 0f
                    cust.leaving -> 0f
                    else -> 1f
                }
                bay2Roll += (targetRoll2 - bay2Roll) * (dt * 1.9f).coerceAtMost(1f)
                val deliveryActive = s.activeDelivery != null
                if (deliveryActive && deliveryRoll < 1f) {
                    deliveryRoll = (deliveryRoll + dt * 0.55f).coerceAtMost(1f)
                }
                val targetGate2 = if ((cust != null && (bay2Roll < 0.96f || cust.leaving)) || deliveryActive) 1f else 0.15f
                gate2Open += (targetGate2 - gate2Open) * (dt * 3.5f).coerceAtMost(1f)

                if (toolSwing > 0f) {
                    toolSwing = (toolSwing - dt * 3.8f).coerceAtLeast(0f)
                }

                if (s.engineRunning && s.car != null) {
                    crankPhase += dt * (s.engineRpm / 60f) * 2.3f
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->
                        val sens = latestSnap.graphics.lookSensitivity.coerceIn(0.45f, 2.2f)
                        playerYaw = (playerYaw + dragAmount.x * 0.22f * sens) % 360f
                        playerPitch = (playerPitch - dragAmount.y * 0.17f * sens).coerceIn(-52f, 48f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { tapPos ->
                        val hit = hitBoxes
                            .filter { tapPos.x in it.minX..it.maxX && tapPos.y in it.minY..it.maxY }
                            .minByOrNull { it.depth }
                        hit?.let { onDirectTapTarget(it.target) }
                    }
                }
        ) {
            val s = latestSnap
            val gfx = s.graphics
            val powerOutage = s.activeHazard?.type == GarageHazardType.POWER_OUTAGE
            val radioStatic = s.activeHazard?.type == GarageHazardType.SCANNER_STATIC
            val stillDanger = s.activeHazard?.type == GarageHazardType.STILL_OVERPRESSURE
            val oilSpill = s.activeHazard?.type == GarageHazardType.OIL_SPILL

            val eyeY = 1.62f + sin(walkBob) * 0.042f
            val cam = FpsCamera(
                pos = Vec3(playerX, eyeY, playerZ),
                yawDeg = playerYaw,
                pitchDeg = playerPitch,
                width = size.width,
                height = size.height,
                fovScale = gfx.fovScale
            )

            // Pitch-reactive stylized horizon sky!
            drawSkyAndGarageBackdrop(s.scannerActive, powerOutage, playerPitch, playerYaw, animTime)

            val quads = ArrayList<ProjectedQuad>(720)
            val hits = ArrayList<TargetHitBox>(72)

            // 1. Subdivided Crisp 2-Bay 3D Garage Room + Fuse Box + Oil Spill + Detailed Workshop Props!
            buildGarageRoom3D(
                quads = quads,
                hits = hits,
                cam = cam,
                tex = textures,
                liftHeight = liftHeight,
                bay1Roll = bay1Roll,
                gate2Open = gate2Open,
                animTime = animTime,
                scannerActive = s.scannerActive,
                powerOutage = powerOutage,
                stillOverpressure = stillDanger,
                oilSpillActive = oilSpill,
                property = s.activeProperty,
                propertySpec = s.propertySpec
            )

            // 1b. Installed Business Equipment Props in 3D!
            buildPropertyEquipment3D(quads, hits, cam, textures, s.activeProperty, animTime)

            // 2. Strolling Neighbor Outside Garage Doorway
            if (gfx.streetNpcEnabled && gfx.quality != GraphicsQuality.LOW) {
                val streetWalkX = sin(animTime * 0.35f) * 4.5f
                val streetFacing = if (cos(animTime * 0.35f) >= 0f) 90f else -90f
                addCartoonPerson3D(
                    quads = quads, hits = null, cam = cam,
                    x = streetWalkX, z = 7.4f,
                    facingYawDeg = streetFacing,
                    walkPhase = animTime * 6f,
                    isWalking = true,
                    isGrandpa = false,
                    isShocked = false,
                    isCheering = false,
                    shirtColor = Color(0xFF42B883),
                    pantsColor = Color(0xFF2B3A55),
                    capColor = Color(0xFFFFB020),
                    target = null
                )
            }

            // 2b. Hired 3D Staff Workers
            if (s.hiredWorkers.isNotEmpty()) {
                buildHiredWorkers3D(
                    quads = quads,
                    hits = hits,
                    cam = cam,
                    workers = s.hiredWorkers,
                    activePropertyId = s.activeProperty.propertyId,
                    animTime = animTime,
                    playerX = playerX,
                    playerZ = playerZ
                )
            }

            // 2c. 3D Parts Delivery Truck OR Courier + Glowing Crate
            val delivery = s.activeDelivery
            if (delivery != null) {
                buildPartsDelivery3D(
                    quads = quads,
                    hits = hits,
                    cam = cam,
                    tex = textures,
                    delivery = delivery,
                    arrivalProgress = deliveryRoll,
                    animTime = animTime,
                    playerX = playerX,
                    playerZ = playerZ
                )
            }

            // 3. Articulated Walking 3D GRANDPA PETROVICH!
            val grandpaPatrolAngle = animTime * 0.45f
            val gpX = 0.65f + cos(grandpaPatrolAngle) * 1.15f
            val gpZ = -2.35f + sin(grandpaPatrolAngle * 0.7f) * 0.55f
            val distPlayerToGp = hypot((playerX - gpX).toDouble(), (playerZ - gpZ).toDouble()).toFloat()
            val gpStopAndFace = distPlayerToGp < 2.6f || s.grandpaMood == GrandpaMood.SHOCKED || s.grandpaMood == GrandpaMood.TOAST
            val gpYaw = if (gpStopAndFace) {
                (atan2((playerX - gpX).toDouble(), (playerZ - gpZ).toDouble()) * 180.0 / PI).toFloat()
            } else {
                (atan2((-sin(grandpaPatrolAngle)).toDouble(), (cos(grandpaPatrolAngle * 0.7f)).toDouble()) * 180.0 / PI).toFloat()
            }
            addCartoonPerson3D(
                quads = quads, hits = hits, cam = cam,
                x = gpX, z = gpZ,
                facingYawDeg = gpYaw,
                walkPhase = animTime * 6.5f,
                isWalking = !gpStopAndFace,
                isGrandpa = true,
                isShocked = s.grandpaMood == GrandpaMood.SHOCKED,
                isCheering = s.grandpaMood == GrandpaMood.TOAST,
                shirtColor = Color(0xFFD85348),
                pantsColor = Color(0xFF335B8C),
                capColor = Color(0xFF6B778C),
                target = FocusedTarget.Grandpa
            )

            // 4. Bay #1: Sculpted 14-Silhouette 3D Project Car!
            if (s.car != null) {
                val carZ = -0.35f + (1f - bay1Roll) * 6.2f
                buildSculptedProjectCar3D(
                    quads = quads, hits = hits, cam = cam, tex = textures,
                    car = s.car, state = s,
                    centerX = -1.75f, centerZ = carZ,
                    hoodAngleDeg = hoodAngle, liftHeight = liftHeight,
                    animTime = animTime, crankPhase = crankPhase
                )
            }

            // 5. Bay #2: Neighbor's Rolling-In Customer Car & Walking Neighbor NPC!
            val cust = s.customerBay
            if (cust != null && bay2Roll > 0.03f) {
                val cCarZ = 0.2f + (1f - bay2Roll) * 6.4f
                buildCustomerCarAndNpc3D(
                    quads = quads, hits = hits, cam = cam,
                    cust = cust,
                    centerX = 2.65f, centerZ = cCarZ,
                    parked = bay2Roll > 0.90f && !cust.leaving,
                    animTime = animTime,
                    playerX = playerX, playerZ = playerZ
                )
            }

            // Sort strictly by renderLayer -> depth + depthBias (ZERO floor/shadow/window/wheel Z-fighting!)
            quads.sortWith(compareBy<ProjectedQuad> { it.renderLayer }.thenByDescending { it.depth + it.depthBias })

            val composePath = Path()
            val nCanvas = drawContext.canvas.nativeCanvas
            val highOrUltra = gfx.quality == GraphicsQuality.HIGH || gfx.quality == GraphicsQuality.ULTRA

            for (q in quads) {
                val nPts = q.points.size
                if (nPts < 3) continue

                composePath.reset()
                composePath.moveTo(q.points[0].x, q.points[0].y)
                for (i in 1 until nPts) composePath.lineTo(q.points[i].x, q.points[i].y)
                composePath.close()

                // 1) Base crisp 3-band animated-cartoon cel fill
                drawPath(composePath, color = q.fillColor, style = Fill)

                // 2) TRUE 3D WORLD-SPACE PERSPECTIVE TEXTURE MAPPING
                val worldTex = q.texture
                val wantMainTex = worldTex != null && gfx.texturesEnabled && gfx.quality != GraphicsQuality.LOW
                val wantHatch = q.isShadedSide && gfx.shadersEnabled && highOrUltra && worldTex == null && q.renderLayer == LAYER_OBJECTS
                if (wantMainTex || wantHatch) {
                    val activeTex = if (wantMainTex) worldTex!! else textures.comicHatch
                    val activeAlpha = if (wantMainTex) q.textureAlpha else 0.24f
                    drawPerspectiveMappedTexture(
                        nCanvas = nCanvas,
                        nativePath = nativePath,
                        uvMatrix = uvMatrix,
                        srcBuf = srcBuf,
                        dstBuf = dstBuf,
                        paint = texPaint,
                        points = q.points,
                        uvPoints = q.uvPoints,
                        texture = activeTex,
                        alpha = activeAlpha
                    )
                }

                // 3) Animated-Cartoon Diagonal Glass Shine Slashes (signature Pixar/Borderlands reflection!)
                if (q.isGlass && nPts >= 4) {
                    val p0 = q.points[0]
                    val p1 = q.points[1]
                    val p2 = q.points[2]
                    val p3 = q.points[3]
                    // First bold white shine streak across glass
                    val s1a = Offset(p0.x + (p1.x - p0.x) * 0.22f, p0.y + (p1.y - p0.y) * 0.22f)
                    val s1b = Offset(p3.x + (p2.x - p3.x) * 0.44f, p3.y + (p2.y - p3.y) * 0.44f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.48f),
                        start = Offset(s1a.x + (s1b.x - s1a.x) * 0.14f, s1a.y + (s1b.y - s1a.y) * 0.14f),
                        end = Offset(s1a.x + (s1b.x - s1a.x) * 0.86f, s1a.y + (s1b.y - s1a.y) * 0.86f),
                        strokeWidth = 6.5f,
                        cap = StrokeCap.Round
                    )
                    // Second thin companion glint
                    val s2a = Offset(p0.x + (p1.x - p0.x) * 0.40f, p0.y + (p1.y - p0.y) * 0.40f)
                    val s2b = Offset(p3.x + (p2.x - p3.x) * 0.62f, p3.y + (p2.y - p3.y) * 0.62f)
                    drawLine(
                        color = Color.White.copy(alpha = 0.34f),
                        start = Offset(s2a.x + (s2b.x - s2a.x) * 0.18f, s2a.y + (s2b.y - s2a.y) * 0.18f),
                        end = Offset(s2a.x + (s2b.x - s2a.x) * 0.82f, s2a.y + (s2b.y - s2a.y) * 0.82f),
                        strokeWidth = 3.0f,
                        cap = StrokeCap.Round
                    )
                } else if (q.specular && nPts >= 4 && highOrUltra) {
                    drawLine(
                        color = Color.White.copy(alpha = if (q.rimGlow) 0.38f else 0.22f),
                        start = Offset((q.points[0].x + q.points[1].x) * 0.5f, (q.points[0].y + q.points[1].y) * 0.5f),
                        end = Offset((q.points[0].x + q.points[2].x) * 0.5f, (q.points[0].y + q.points[2].y) * 0.5f),
                        strokeWidth = if (q.rimGlow) 3.8f else 2.6f,
                        cap = StrokeCap.Round
                    )
                }

                // 4) Crisp comic-book ink outline
                if (gfx.outlinesEnabled && q.outlineColor != null && q.outlineWidth > 0f) {
                    drawPath(
                        path = composePath,
                        color = q.outlineColor,
                        style = Stroke(width = q.outlineWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
                    )
                }
            }

            // Floating Emerald Moonshine Vapor particles
            if (s.scannerActive && gfx.particlesEnabled) {
                val pCount = if (gfx.quality == GraphicsQuality.ULTRA) 18 else 11
                for (i in 0..pCount) {
                    val ph = (animTime * 0.75f + i * 0.17f) % 1f
                    val vx = size.width * (0.12f + 0.76f * ((i * 31) % 100) / 100f) + sin(animTime * 3f + i) * 20f
                    val vy = size.height * (0.85f - ph * 0.70f)
                    drawCircle(
                        color = Color(0xFF2CE8B3).copy(alpha = (1f - ph) * 0.32f),
                        radius = (14f + (i % 4) * 7f) * (1f - ph * 0.35f),
                        center = Offset(vx, vy)
                    )
                }
            }

            // 6. HARDWARE AGSL SHADER POST-PROCESSING
            shaderEngine.drawPostProcessing(
                scope = this,
                timeSec = animTime,
                scannerActive = s.scannerActive,
                powerOutage = powerOutage,
                radioStatic = radioStatic,
                shadersEnabled = gfx.shadersEnabled,
                ultraQuality = gfx.quality == GraphicsQuality.ULTRA
            )

            // 7. Projected 3D Diegetic Comic-Book Callout
            val callout = s.worldCallout
            if (callout != null && calloutAge < 1.35f) {
                val p3d = cam.projectWorldPoint(Vec3(callout.worldX, callout.worldY + calloutAge * 0.65f, callout.worldZ))
                val screenPos = p3d ?: Offset(size.width * 0.5f, size.height * 0.42f - calloutAge * 70f)
                val alphaInt = ((1f - calloutAge / 1.35f).coerceIn(0f, 1f) * 255).toInt()
                val rawCol = Color(callout.colorHex)
                calloutStrokePaint.alpha = alphaInt
                calloutPaint.color = android.graphics.Color.argb(
                    alphaInt,
                    (rawCol.red * 255).toInt(),
                    (rawCol.green * 255).toInt(),
                    (rawCol.blue * 255).toInt()
                )
                nCanvas.drawText(callout.text, screenPos.x, screenPos.y, calloutStrokePaint)
                nCanvas.drawText(callout.text, screenPos.x, screenPos.y, calloutPaint)
            }

            // 8. Draw FIRST-PERSON HELD TOOL in bottom-right hand
            drawFirstPersonHeldTool(
                tool = s.equippedTool,
                walkBob = walkBob,
                swing = toolSwing,
                animTime = animTime
            )

            // Clean Stylized Cartoon Crosshair Reticle
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.5f
            val focused = hits
                .filter {
                    centerX in (it.minX - 24f)..(it.maxX + 24f) &&
                        centerY in (it.minY - 24f)..(it.maxY + 24f) &&
                        it.worldDist < 5.8f
                }
                .minByOrNull { it.depth }
                ?.target

            val reticleCol = if (focused != null) Color(0xFFFFCA45) else Color.White.copy(alpha = 0.78f)
            val reticleR = if (focused != null) 10.5f else 5.0f
            drawCircle(color = CARTOON_INK, radius = reticleR + 2.6f, center = Offset(centerX, centerY), style = Stroke(3.2f))
            drawCircle(color = reticleCol, radius = reticleR, center = Offset(centerX, centerY), style = Stroke(2.6f))
            drawCircle(color = reticleCol, radius = 2.4f, center = Offset(centerX, centerY))

            hitBoxes.clear()
            hitBoxes.addAll(hits)

            if (focused != lastReportedFocus) {
                lastReportedFocus = focused
                onFocusedTargetChanged(focused)
            }
        }

        // STYLIZED CARTOON VIRTUAL JOYSTICK (Bottom-Left)
        VirtualWalkJoystick(
            onMove = { x, y -> joyX = x; joyY = y },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 14.dp)
        )
    }
}

/**
 * Computes the EXACT 3x3 projective homography from UV texture coordinates -> projected 2D screen polygon.
 */
private fun drawPerspectiveMappedTexture(
    nCanvas: android.graphics.Canvas,
    nativePath: AndroidPath,
    uvMatrix: Matrix,
    srcBuf: FloatArray,
    dstBuf: FloatArray,
    paint: AndroidPaint,
    points: List<Offset>,
    uvPoints: List<Offset>,
    texture: WorldTexture,
    alpha: Float
) {
    val n = points.size
    if (n < 3 || uvPoints.size < n) return

    val ax = points[1].x - points[0].x
    val ay = points[1].y - points[0].y
    val bx = points[2].x - points[0].x
    val by = points[2].y - points[0].y
    if (abs(ax * by - ay * bx) < 6f) return

    val count = if (n >= 4) 4 else 3
    val i0 = 0
    val i1 = if (n == 4) 1 else (n / 4).coerceAtLeast(1)
    val i2 = if (n == 4) 2 else (n / 2).coerceAtLeast(i1 + 1)
    val i3 = if (n >= 4) (n - 1) else 0

    srcBuf[0] = uvPoints[i0].x; srcBuf[1] = uvPoints[i0].y
    dstBuf[0] = points[i0].x;   dstBuf[1] = points[i0].y

    srcBuf[2] = uvPoints[i1].x; srcBuf[3] = uvPoints[i1].y
    dstBuf[2] = points[i1].x;   dstBuf[3] = points[i1].y

    srcBuf[4] = uvPoints[i2].x; srcBuf[5] = uvPoints[i2].y
    dstBuf[4] = points[i2].x;   dstBuf[5] = points[i2].y

    if (count == 4) {
        srcBuf[6] = uvPoints[i3].x; srcBuf[7] = uvPoints[i3].y
        dstBuf[6] = points[i3].x;   dstBuf[7] = points[i3].y
    }

    uvMatrix.reset()
    val ok = uvMatrix.setPolyToPoly(srcBuf, 0, dstBuf, 0, count)
    if (!ok) {
        uvMatrix.reset()
        if (!uvMatrix.setPolyToPoly(srcBuf, 0, dstBuf, 0, 3)) return
    }

    texture.shader.setLocalMatrix(uvMatrix)
    paint.shader = texture.shader
    paint.alpha = (alpha.coerceIn(0f, 1f) * 255f).toInt()

    nativePath.reset()
    nativePath.moveTo(points[0].x, points[0].y)
    for (i in 1 until n) nativePath.lineTo(points[i].x, points[i].y)
    nativePath.close()
    nCanvas.drawPath(nativePath, paint)
}

@Composable
private fun VirtualWalkJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxRadiusPx = 74f
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(Color(0xFF191426).copy(alpha = 0.56f))
            .border(3.dp, Color(0xFF140E1C), CircleShape)
            .padding(2.dp)
            .border(2.dp, Color(0xFFFFC145).copy(alpha = 0.72f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f; knobY = 0f
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f; knobY = 0f
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val nx = knobX + dragAmount.x
                    val ny = knobY + dragAmount.y
                    val dist = hypot(nx.toDouble(), ny.toDouble()).toFloat()
                    if (dist > maxRadiusPx) {
                        knobX = nx / dist * maxRadiusPx
                        knobY = ny / dist * maxRadiusPx
                    } else {
                        knobX = nx
                        knobY = ny
                    }
                    onMove(knobX / maxRadiusPx, knobY / maxRadiusPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset((knobX * 0.48f).roundToInt(), (knobY * 0.48f).roundToInt()) }
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE07A), Color(0xFFFF981A))))
                .border(2.6.dp, Color(0xFF1A1220), CircleShape)
        )
    }
}

private fun DrawScope.drawSkyAndGarageBackdrop(
    scannerActive: Boolean,
    powerOutage: Boolean,
    pitchDeg: Float,
    yawDeg: Float,
    animTime: Float
) {
    val horizonY = size.height * (0.52f + (pitchDeg / 65f) * 0.42f)
    val skyTop = when {
        scannerActive -> Color(0xFF072222)
        powerOutage -> Color(0xFF0E121C)
        else -> Color(0xFF2B67AC)
    }
    val skyMid = when {
        scannerActive -> Color(0xFF113C38)
        powerOutage -> Color(0xFF1D283E)
        else -> Color(0xFF83C6F2)
    }
    val groundBot = Color(0xFF202838)

    drawRect(
        brush = Brush.verticalGradient(
            0f to skyTop,
            (horizonY / size.height).coerceIn(0.15f, 0.85f) to skyMid,
            1f to groundBot
        ),
        size = size
    )
    if (!scannerActive && !powerOutage) {
        val normYaw = ((yawDeg % 360f) + 360f) % 360f
        val relDeg = normYaw - 180f
        if (abs(relDeg) < 95f) {
            val sunX = size.width * (0.5f - relDeg / 110f) + sin(animTime * 0.08f) * 8f
            val sunY = horizonY - size.height * 0.24f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF2B2).copy(alpha = 0.50f), Color.Transparent),
                    center = Offset(sunX, sunY),
                    radius = size.height * 0.36f
                ),
                radius = size.height * 0.36f,
                center = Offset(sunX, sunY)
            )
        }
    }
}

private fun buildGarageRoom3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    tex: CartoonTexturePack,
    liftHeight: Float,
    bay1Roll: Float,
    gate2Open: Float,
    animTime: Float,
    scannerActive: Boolean,
    powerOutage: Boolean,
    stillOverpressure: Boolean,
    oilSpillActive: Boolean,
    property: OwnedProperty,
    propertySpec: PropertySpec
) {
    val ink = CARTOON_INK
    val renoBoost = property.renovationStage * 0.08f
    val baseFloorA = lerpColor3D(Color(propertySpec.floorColorHex), Color(0xFF637692), renoBoost)
    val baseFloorB = lerpColor3D(baseFloorA, Color(0xFF283042), 0.10f)
    val baseWallBack = lerpColor3D(Color(propertySpec.wallColorHex), Color(0xFFE2EAF6), if (property.renovationStage >= 3) 0.18f else 0f)
    val baseWallSide = lerpColor3D(baseWallBack, Color(0xFF222836), 0.08f)
    val posterAccent = Color(propertySpec.accentHex)

    // 0. Outside Sunny Street + Green Lawn + Fence + Cartoon Trees (strictly LAYER_OUTSIDE!)
    addWorldQuad(
        quads, null, cam,
        Vec3(-9f, -0.02f, 10.6f), Vec3(9f, -0.02f, 10.6f), Vec3(9f, -0.02f, 5.7f), Vec3(-9f, -0.02f, 5.7f),
        baseColor = Color(0xFF637282),
        texture = tex.concreteFloor,
        textureAlpha = 0.24f,
        outlineColor = null,
        doubleSided = true,
        renderLayer = LAYER_OUTSIDE
    )
    addWorldQuad(
        quads, null, cam,
        Vec3(-11f, -0.01f, 14f), Vec3(11f, -0.01f, 14f), Vec3(11f, -0.01f, 10.6f), Vec3(-11f, -0.01f, 10.6f),
        baseColor = Color(0xFF4CA45E),
        outlineColor = null,
        doubleSided = true,
        renderLayer = LAYER_OUTSIDE
    )
    addWorldBox(quads, null, cam, 0f, 0.85f, 11.4f, 16f, 1.7f, 0.18f, Color(0xFF7B8FA6), texture = tex.corrugatedGate, textureAlpha = 0.52f, outlineColor = ink, renderLayer = LAYER_OUTSIDE)
    for (tx in floatArrayOf(-5.2f, 5.4f)) {
        addWorldCylinderY(quads, null, cam, tx, 0f, 12.2f, 0.24f, 2.5f, segments = 10, color = Color(0xFF76492D), outlineColor = ink, renderLayer = LAYER_OUTSIDE)
        addWorldCylinderY(quads, null, cam, tx, 2.1f, 12.2f, 1.12f, 1.55f, segments = 12, color = Color(0xFF42B463), outlineColor = ink, renderLayer = LAYER_OUTSIDE)
    }

    // 1. Clean Seamless Workshop Floor (LAYER_ROOM_SHELL, NO crooked dark internal grid lines!)
    for (gx in -3..2) {
        for (gz in -2..2) {
            val x0 = gx * 2.0f; val x1 = x0 + 2.0f
            val z0 = gz * 2.1f - 0.6f; val z1 = z0 + 2.1f
            val col = if ((gx + gz) % 2 == 0) baseFloorA else baseFloorB
            addWorldQuad(
                quads, null, cam,
                Vec3(x0, 0f, z1), Vec3(x1, 0f, z1), Vec3(x1, 0f, z0), Vec3(x0, 0f, z0),
                baseColor = col,
                texture = tex.concreteFloor,
                textureAlpha = if (property.renovationStage >= 3) 0.42f else 0.65f,
                outlineColor = null,
                doubleSided = true,
                renderLayer = LAYER_ROOM_SHELL
            )
        }
    }

    // 2. Seamless Subdivided Back & Side Walls (LAYER_ROOM_SHELL, NO internal grid lines!)
    val wallTexAlpha = if (propertySpec.id == "grandpa_garage" && property.renovationStage <= 2) 0.78f else 0.36f
    val rowHeights = arrayOf(0f to 2.1f, 2.1f to 4.2f)
    for ((y0, y1) in rowHeights) {
        for (seg in -3..2) {
            val sx0 = seg * 2.0f; val sx1 = sx0 + 2.0f
            addWorldQuad(
                quads, null, cam,
                Vec3(sx0, y0, -4.8f), Vec3(sx1, y0, -4.8f), Vec3(sx1, y1, -4.8f), Vec3(sx0, y1, -4.8f),
                baseColor = baseWallBack,
                texture = tex.brickWall,
                textureAlpha = wallTexAlpha,
                outlineColor = null,
                doubleSided = true,
                renderLayer = LAYER_ROOM_SHELL
            )
        }
        for (seg in -2..2) {
            val sz0 = seg * 2.1f - 0.6f; val sz1 = sz0 + 2.1f
            addWorldQuad(
                quads, null, cam,
                Vec3(-6.0f, y0, sz1), Vec3(-6.0f, y0, sz0), Vec3(-6.0f, y1, sz0), Vec3(-6.0f, y1, sz1),
                baseColor = baseWallSide,
                texture = tex.brickWall,
                textureAlpha = wallTexAlpha,
                outlineColor = null,
                doubleSided = true,
                renderLayer = LAYER_ROOM_SHELL
            )
            addWorldQuad(
                quads, null, cam,
                Vec3(6.0f, y0, sz0), Vec3(6.0f, y0, sz1), Vec3(6.0f, y1, sz1), Vec3(6.0f, y1, sz0),
                baseColor = baseWallSide,
                texture = tex.brickWall,
                textureAlpha = wallTexAlpha,
                outlineColor = null,
                doubleSided = true,
                renderLayer = LAYER_ROOM_SHELL
            )
        }
    }

    // Crisp Cartoon Architectural Corner Columns & Baseboard Plinth (frames the room cleanly!)
    for (cx in floatArrayOf(-5.90f, 5.90f)) {
        addWorldBox(quads, null, cam, cx, 2.10f, -4.70f, 0.22f, 4.20f, 0.22f, Color(0xFF333D52), outlineColor = ink, outlineW = 2.2f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.06f)
        addWorldBox(quads, null, cam, cx, 2.10f, 5.52f, 0.22f, 4.20f, 0.22f, Color(0xFF333D52), outlineColor = ink, outlineW = 2.2f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.06f)
    }
    addWorldBox(quads, null, cam, 0f, 0.14f, -4.74f, 11.8f, 0.28f, 0.12f, Color(0xFF343E52), outlineColor = ink, outlineW = 2.0f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.04f)
    addWorldBox(quads, null, cam, -5.94f, 0.14f, 0.45f, 0.12f, 0.28f, 10.3f, Color(0xFF343E52), outlineColor = ink, outlineW = 2.0f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.04f)
    addWorldBox(quads, null, cam, 5.94f, 0.14f, 0.45f, 0.12f, 0.28f, 10.3f, Color(0xFF343E52), outlineColor = ink, outlineW = 2.0f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.04f)

    // Garage Ceiling Panels, Steel Rafter Beams & Overhead Warm Fluorescent Lamps
    for (gz in -2..2) {
        val z0 = gz * 2.1f - 0.6f; val z1 = z0 + 2.1f
        addWorldQuad(
            quads, null, cam,
            Vec3(-6.0f, 4.2f, z0), Vec3(6.0f, 4.2f, z0), Vec3(6.0f, 4.2f, z1), Vec3(-6.0f, 4.2f, z1),
            baseColor = if (property.renovationStage >= 3) Color(0xFF344157) else Color(0xFF283042),
            outlineColor = null,
            doubleSided = true,
            renderLayer = LAYER_ROOM_SHELL
        )
    }
    for (bz in floatArrayOf(-3.2f, 0.2f, 3.6f)) {
        addWorldBox(quads, null, cam, 0f, 4.06f, bz, 11.8f, 0.20f, 0.22f, Color(0xFF3B4862), outlineColor = ink, outlineW = 2.0f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.06f)
    }
    val lampFlicker = if (powerOutage && sin(animTime * 28f) > 0f) Color(0xFF3D4454) else if (property.renovationStage >= 3) Color(0xFFF2FCFF) else Color(0xFFFFE899)
    for (lx in floatArrayOf(-1.75f, 2.65f)) {
        addWorldBox(quads, null, cam, lx, 3.92f, 0f, 1.35f, 0.12f, 0.36f, Color(0xFF3B475C), outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.08f)
        addWorldBox(quads, null, cam, lx, 3.84f, 0f, 1.22f, 0.08f, 0.22f, lampFlicker, outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.10f)
        if (property.renovationStage >= 2) {
            addWorldBox(quads, null, cam, lx, 3.86f, -2.6f, 1.22f, 0.10f, 0.24f, lampFlicker, outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.10f)
        }
    }

    // Bright Cartoon Wall Poster + Detailed Pegboard with Hanging Wrenches
    addWorldBox(quads, null, cam, -1.6f, 2.52f, -4.74f, 2.1f, 1.25f, 0.06f, Color(0xFF1E2533), outlineColor = ink, outlineW = 2.4f, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.08f)
    addWorldQuad(
        quads, null, cam,
        Vec3(-2.55f, 1.98f, -4.70f), Vec3(-0.65f, 1.98f, -4.70f), Vec3(-0.65f, 3.06f, -4.70f), Vec3(-2.55f, 3.06f, -4.70f),
        baseColor = posterAccent,
        outlineColor = ink, outlineW = 2.2f,
        doubleSided = false,
        renderLayer = LAYER_ROOM_SHELL,
        depthBias = -0.12f
    )
    addWorldBox(quads, hits, cam, -5.90f, 2.08f, -1.6f, 0.08f, 1.16f, 2.50f, Color(0xFF36435A), texture = tex.pegboard, textureAlpha = 0.85f, outlineColor = ink, target = FocusedTarget.Workbench, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.08f)
    addWorldBox(quads, null, cam, -5.84f, 2.15f, -2.2f, 0.06f, 0.55f, 0.10f, Color(0xFFFFB020), outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.12f)
    addWorldBox(quads, null, cam, -5.84f, 2.10f, -1.6f, 0.06f, 0.48f, 0.12f, Color(0xFFE65C4F), outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.12f)
    addWorldBox(quads, null, cam, -5.84f, 2.18f, -1.0f, 0.06f, 0.58f, 0.09f, Color(0xFF8CC5FF), outlineColor = ink, renderLayer = LAYER_ROOM_SHELL, depthBias = -0.12f)

    // Interactive 3D WALL FUSE BOX
    val fusePulse = if (powerOutage) 0.5f + 0.5f * sin(animTime * 14f) else 0f
    val fuseCol = if (powerOutage) lerpColor3D(Color(0xFF607085), Color(0xFFFF384D), fusePulse) else Color(0xFF7B8CA4)
    addWorldBox(
        quads, hits, cam,
        -3.95f, 1.95f, -4.66f,
        0.58f, 0.72f, 0.22f,
        color = fuseCol,
        texture = if (powerOutage) tex.hazardStripe else null,
        textureAlpha = 0.45f,
        outlineColor = if (powerOutage) Color(0xFFFFD15C) else ink,
        outlineW = if (powerOutage) 3.2f else 2.2f,
        target = FocusedTarget.FuseBox,
        isXrayOverlay = powerOutage
    )

    // Interactive 3D IRIDESCENT OIL SPILL PUDDLE strictly on LAYER_FLOOR_DECALS!
    if (oilSpillActive) {
        val ox = 0.55f; val oz = 1.40f
        addWorldQuad(
            quads, hits, cam,
            Vec3(ox - 0.95f, 0.025f, oz + 0.85f),
            Vec3(ox + 0.95f, 0.025f, oz + 0.85f),
            Vec3(ox + 0.88f, 0.025f, oz - 0.82f),
            Vec3(ox - 0.82f, 0.025f, oz - 0.85f),
            baseColor = Color(0xFF1A1E2B),
            texture = tex.oilSlick,
            textureAlpha = 0.90f,
            outlineColor = Color(0xFFFF9633),
            outlineW = 2.8f,
            target = FocusedTarget.OilSpill,
            doubleSided = true,
            specular = true,
            renderLayer = LAYER_FLOOR_DECALS
        )
    }

    // Smooth Cylindrical Oil Drum + Stacked Round Spare Tires (cleanly culled 14-segment cylinders!)
    addWorldCylinderY(quads, null, cam, -5.25f, 0.02f, 2.55f, 0.34f, 0.94f, segments = 14, color = Color(0xFFD64242), outlineColor = ink, specular = true)
    addWorldCylinderY(quads, null, cam, -5.25f, 0.42f, 2.55f, 0.352f, 0.14f, segments = 14, color = Color(0xFFFFC145), outlineColor = null, depthBias = -0.02f)
    for (ti in 0..2) {
        addWorldCylinderY(quads, null, cam, 5.20f, 0.02f + ti * 0.27f, -3.55f, 0.37f, 0.24f, segments = 14, color = Color(0xFF212632), outlineColor = ink)
    }

    // 3. Front Roll-Up Corrugated Gates (z = +5.6)
    val gate1Lift = if (bay1Roll < 0.98f) (1f - bay1Roll) * 2.8f + 0.8f else 0.4f
    addWorldBox(
        quads, null, cam,
        -1.75f, 2.0f + gate1Lift, 5.6f,
        4.0f, 3.6f, 0.16f,
        color = Color(0xFF5A6D8A),
        texture = tex.corrugatedGate,
        textureAlpha = 0.78f,
        outlineColor = ink, outlineW = 2.4f,
        renderLayer = LAYER_ROOM_SHELL,
        depthBias = -0.04f
    )
    val gate2Lift = gate2Open * 2.9f
    addWorldBox(
        quads, hits, cam,
        2.65f, 1.9f + gate2Lift, 5.6f,
        3.9f, 3.5f, 0.16f,
        color = Color(0xFF4F7A6F),
        texture = tex.corrugatedGate,
        textureAlpha = 0.78f,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.GarageGate,
        renderLayer = LAYER_ROOM_SHELL,
        depthBias = -0.04f
    )

    // Hazard-striped Safety Bay Borders strictly on LAYER_FLOOR_DECALS!
    addWorldQuad(quads, null, cam, Vec3(-3.63f, 0.012f, 2.05f), Vec3(-3.47f, 0.012f, 2.05f), Vec3(-3.47f, 0.012f, -2.75f), Vec3(-3.63f, 0.012f, -2.75f), Color(0xFFFFB020), texture = tex.hazardStripe, textureAlpha = 0.82f, outlineColor = null, doubleSided = true, renderLayer = LAYER_FLOOR_DECALS)
    addWorldQuad(quads, null, cam, Vec3(-0.03f, 0.012f, 2.05f), Vec3(0.13f, 0.012f, 2.05f), Vec3(0.13f, 0.012f, -2.75f), Vec3(-0.03f, 0.012f, -2.75f), Color(0xFFFFB020), texture = tex.hazardStripe, textureAlpha = 0.82f, outlineColor = null, doubleSided = true, renderLayer = LAYER_FLOOR_DECALS)
    addWorldQuad(quads, null, cam, Vec3(4.37f, 0.012f, 2.50f), Vec3(4.53f, 0.012f, 2.50f), Vec3(4.53f, 0.012f, -2.10f), Vec3(4.37f, 0.012f, -2.10f), Color(0xFF2CE8B3), outlineColor = null, doubleSided = true, renderLayer = LAYER_FLOOR_DECALS)

    // 4. Bay #1 Hydraulic Lift Posts & Interactive Lift Control Lever
    for (side in floatArrayOf(-3.45f, -0.05f)) {
        addWorldBox(
            quads, if (side > -1f) hits else null, cam,
            side, 1.55f, -0.35f,
            0.26f, 3.1f, 0.28f,
            color = Color(0xFFEB6D2A),
            texture = tex.diamondPlate,
            textureAlpha = 0.40f,
            outlineColor = ink, outlineW = 2.4f,
            target = if (side > -1f) FocusedTarget.LiftLever else null
        )
        val armX = if (side < -1.75f) side + 0.56f else side - 0.56f
        addWorldBox(quads, null, cam, armX, 0.14f + liftHeight, -0.35f, 0.96f, 0.10f, 1.95f, Color(0xFF4C5973), outlineColor = ink)
    }
    addWorldBox(
        quads, hits, cam,
        0.10f, 1.35f, -0.15f,
        0.20f, 0.32f, 0.18f,
        color = if (liftHeight > 0.2f) Color(0xFF4CE06A) else Color(0xFFFFB020),
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.LiftLever
    )

    // 5. Wooden Tool Workbench + Red Mechanic Drawer Cabinet + Bench Vise
    addWorldBox(
        quads, hits, cam,
        -5.25f, 0.90f, -1.6f,
        1.15f, 0.14f, 3.0f,
        color = Color(0xFFAF7342),
        texture = tex.woodBench,
        textureAlpha = 0.85f,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.Workbench
    )
    addWorldBox(quads, hits, cam, -5.25f, 0.44f, -2.85f, 0.16f, 0.86f, 0.16f, Color(0xFF475570), outlineColor = ink, target = FocusedTarget.Workbench)
    addWorldBox(quads, hits, cam, -5.25f, 0.44f, -0.35f, 0.16f, 0.86f, 0.16f, Color(0xFF475570), outlineColor = ink, target = FocusedTarget.Workbench)
    addWorldBox(quads, hits, cam, -5.20f, 1.24f, -2.2f, 0.56f, 0.52f, 0.95f, Color(0xFFDF3E4C), outlineColor = ink, outlineW = 2.2f, target = FocusedTarget.Workbench, specular = true)
    for (dh in 0..2) {
        addWorldBox(quads, null, cam, -4.90f, 1.10f + dh * 0.14f, -2.2f, 0.04f, 0.035f, 0.62f, Color(0xFFE8F2FC), outlineColor = ink, outlineW = 1.2f, depthBias = -0.08f)
    }
    addWorldBox(quads, null, cam, -4.95f, 1.06f, -0.65f, 0.28f, 0.20f, 0.24f, Color(0xFF3A7BD5), outlineColor = ink, specular = true)

    // 6. Grandpa's Smooth Cylindrical Copper Moonshine Still in Back-Right Corner!
    val shake = if (stillOverpressure) sin(animTime * 42f) * 0.05f else 0f
    val stX = 3.85f + shake; val stZ = -3.65f
    val copperCol = if (stillOverpressure) Color(0xFFFF5242) else Color(0xFFE67F3A)
    addWorldCylinderY(
        quads, hits, cam,
        stX, 0.02f, stZ,
        radius = 0.48f, height = 1.06f, segments = 14,
        color = copperCol,
        outlineColor = if (stillOverpressure) Color(0xFFFFD15C) else ink,
        outlineW = 2.2f,
        target = FocusedTarget.MoonshineStill,
        specular = true
    )
    addWorldCylinderY(quads, hits, cam, stX, 1.08f, stZ, 0.30f, 0.42f, segments = 14, color = Color(0xFFF6A85C), outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    val jarCol = if (scannerActive || stillOverpressure) Color(0xFF34F5C0) else Color(0xFF28CFA2)
    addWorldCylinderY(quads, hits, cam, stX - 0.68f, 0.02f, stZ + 0.35f, 0.22f, 0.72f, segments = 12, color = jarCol, outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    addWorldBox(quads, null, cam, stX - 0.35f, 1.32f, stZ + 0.18f, 0.76f, 0.09f, 0.09f, Color(0xFFF29A4E), outlineColor = ink, specular = true)
    val ph = (animTime * (if (stillOverpressure) 2.6f else 1.1f)) % 1f
    addWorldBox(
        quads, null, cam,
        stX - 0.68f + sin(animTime * 3.5f) * 0.12f,
        0.84f + ph * 1.3f,
        stZ + 0.35f,
        if (stillOverpressure) 0.28f else 0.18f,
        if (stillOverpressure) 0.28f else 0.18f,
        if (stillOverpressure) 0.28f else 0.18f,
        (if (stillOverpressure) Color(0xFFFFD15C) else Color(0xFF32F2BA)).copy(alpha = (1f - ph) * 0.9f),
        outlineColor = null
    )
}

/**
 * Bay #2: Customer car that physically drives into Grandpa's garage + 3D Neighbor NPC waving beside it!
 */
private fun buildCustomerCarAndNpc3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    cust: CustomerBayState,
    centerX: Float,
    centerZ: Float,
    parked: Boolean,
    animTime: Float,
    playerX: Float,
    playerZ: Float
) {
    val ink = CARTOON_INK
    val bodyCol = Color(cust.bodyColorHex)
    val target = FocusedTarget.CustomerHotspot(
        title = "${cust.job.carLabel} (${cust.job.neighborName})",
        actionHint = "${cust.job.actionVerb} (${cust.progress}/${cust.job.requiredTaps})"
    )

    addGroundShadow(quads, cam, centerX, centerZ, 1.95f, 3.85f, alpha = 0.38f)
    addWorldBox(quads, hits, cam, centerX, 0.68f, centerZ, 1.62f, 0.56f, 3.55f, bodyCol, outlineColor = ink, outlineW = 2.4f, target = target, specular = true)
    addWorldTrapezoid(
        quads, null, cam,
        tx = centerX, baseY = 0.96f, tz = centerZ,
        height = 0.54f,
        bottomW = 1.46f, bottomFrontZ = 0.72f, bottomBackZ = -1.02f,
        topW = 1.24f, topFrontZ = 0.36f, topBackZ = -0.78f,
        color = bodyCol, outlineColor = ink, outlineW = 2.4f, specular = true
    )
    // Glossy cartoon windshield & rear window (single-sided, depth-biased!)
    addWorldQuad(
        quads, null, cam,
        Vec3(centerX - 0.62f, 1.02f, centerZ + 0.73f),
        Vec3(centerX + 0.62f, 1.02f, centerZ + 0.73f),
        Vec3(centerX + 0.52f, 1.44f, centerZ + 0.37f),
        Vec3(centerX - 0.52f, 1.44f, centerZ + 0.37f),
        baseColor = Color(0xFF83DDFB),
        outlineColor = ink, outlineW = 2.0f,
        doubleSided = false, specular = true, isGlass = true, depthBias = -0.20f
    )
    addWorldQuad(
        quads, null, cam,
        Vec3(centerX + 0.60f, 1.02f, centerZ - 1.03f),
        Vec3(centerX - 0.60f, 1.02f, centerZ - 1.03f),
        Vec3(centerX - 0.50f, 1.44f, centerZ - 0.79f),
        Vec3(centerX + 0.50f, 1.44f, centerZ - 0.79f),
        baseColor = Color(0xFF83DDFB),
        outlineColor = ink, outlineW = 1.8f,
        doubleSided = false, specular = true, isGlass = true, depthBias = -0.20f
    )
    // Round cartoon headlights on neighbor's car
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldCircleZ(quads, null, cam, centerX + side * 0.52f, 0.74f, centerZ + 1.80f, 0.12f, 1f, 12, Color(0xFFFFEE88), outlineColor = ink, isGlass = true, depthBias = -0.20f)
    }
    // Smooth 16-segment 5-spoke wheels on customer car!
    for (wz in floatArrayOf(centerZ + 1.1f, centerZ - 1.05f)) {
        for (side in floatArrayOf(-1f, 1f)) {
            addWorldWheelOctagon(
                quads, null, cam,
                cx = centerX + side * 0.84f, cy = 0.33f, cz = wz,
                width = 0.22f, outerRadius = 0.33f, rimRadius = 0.21f,
                tireColor = Color(0xFF212530), rimColor = Color(0xFFD8E4F2),
                outlineColor = ink, sideSign = side
            )
        }
    }

    if (parked) {
        val pulse = 0.85f + 0.22f * sin(animTime * 7f)
        val spotX = when (cust.job.iconType) {
            "GRIND", "WHEEL" -> centerX - 0.86f
            else -> centerX
        }
        val spotY = when (cust.job.iconType) {
            "WELD" -> 0.45f
            "POLISH" -> 0.78f
            else -> 0.96f
        }
        val spotZ = when (cust.job.iconType) {
            "WELD" -> centerZ - 1.82f
            "POLISH", "WRENCH" -> centerZ + 1.78f
            else -> centerZ + 0.5f
        }
        addWorldBox(
            quads, hits, cam,
            spotX, spotY, spotZ,
            0.46f * pulse, 0.46f * pulse, 0.46f * pulse,
            color = Color(cust.job.accentHex).copy(alpha = 0.78f),
            outlineColor = Color.White,
            outlineW = 3.0f,
            target = target,
            isXrayOverlay = true
        )

        val npcX = centerX - 1.38f
        val npcZ = centerZ + 0.95f
        val faceYaw = (atan2((playerX - npcX).toDouble(), (playerZ - npcZ).toDouble()) * 180.0 / PI).toFloat()
        addCartoonPerson3D(
            quads = quads, hits = hits, cam = cam,
            x = npcX, z = npcZ,
            facingYawDeg = faceYaw,
            walkPhase = animTime * 5f,
            isWalking = false,
            isGrandpa = false,
            isShocked = false,
            isCheering = cust.progress >= cust.job.requiredTaps,
            shirtColor = Color(cust.shirtColorHex),
            pantsColor = Color(0xFF2E384B),
            capColor = Color(0xFF423228),
            target = target
        )
    }
}

private fun DrawScope.drawFirstPersonHeldTool(
    tool: EquippedTool,
    walkBob: Float,
    swing: Float,
    animTime: Float
) {
    if (tool == EquippedTool.HANDS) return
    val baseX = size.width * 0.80f + cos(walkBob * 0.5f) * 8f
    val baseY = size.height * 0.82f + sin(walkBob) * 8f - swing * 32f
    val rotDeg = -20f - swing * 36f
    val ink = Color(0xFF141822)

    rotate(degrees = rotDeg, pivot = Offset(baseX, baseY)) {
        when (tool) {
            EquippedTool.WRENCH -> {
                drawRoundRect(color = Color(0xFFDCE4F0), topLeft = Offset(baseX - 16f, baseY - 108f), size = Size(32f, 150f), cornerRadius = CornerRadius(12f, 12f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 16f, baseY - 108f), size = Size(32f, 150f), cornerRadius = CornerRadius(12f, 12f), style = Stroke(4f))
                drawCircle(color = Color(0xFFFFB020), radius = 34f, center = Offset(baseX, baseY - 112f))
                drawCircle(color = ink, radius = 34f, center = Offset(baseX, baseY - 112f), style = Stroke(4f))
                drawCircle(color = Color(0xFF1D2433), radius = 14f, center = Offset(baseX, baseY - 122f))
            }
            EquippedTool.GRINDER -> {
                drawRoundRect(color = Color(0xFFFF6D24), topLeft = Offset(baseX - 22f, baseY - 82f), size = Size(44f, 118f), cornerRadius = CornerRadius(14f, 14f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 22f, baseY - 82f), size = Size(44f, 118f), cornerRadius = CornerRadius(14f, 14f), style = Stroke(4f))
                drawCircle(color = Color(0xFFB5C2D4), radius = 40f, center = Offset(baseX - 14f, baseY - 96f))
                drawCircle(color = ink, radius = 40f, center = Offset(baseX - 14f, baseY - 96f), style = Stroke(4f))
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFFFFD15C), radius = 16f, center = Offset(baseX - 38f, baseY - 120f))
                }
            }
            EquippedTool.WELDER -> {
                drawRoundRect(color = Color(0xFF2E384B), topLeft = Offset(baseX - 16f, baseY - 76f), size = Size(32f, 112f), cornerRadius = CornerRadius(10f, 10f))
                drawLine(color = Color(0xFFE07634), start = Offset(baseX, baseY - 76f), end = Offset(baseX - 32f, baseY - 134f), strokeWidth = 12f, cap = StrokeCap.Round)
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFF66E5FF).copy(alpha = 0.85f), radius = 30f, center = Offset(baseX - 36f, baseY - 140f))
                    drawCircle(color = Color.White, radius = 14f, center = Offset(baseX - 36f, baseY - 140f))
                }
            }
            EquippedTool.SPRAY_POLISH -> {
                drawRoundRect(color = Color(0xFFA66BFF), topLeft = Offset(baseX - 22f, baseY - 94f), size = Size(48f, 56f), cornerRadius = CornerRadius(12f, 12f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 22f, baseY - 94f), size = Size(48f, 56f), cornerRadius = CornerRadius(12f, 12f), style = Stroke(4f))
                drawRoundRect(color = Color(0xFFEAF0F8), topLeft = Offset(baseX - 14f, baseY - 40f), size = Size(30f, 68f), cornerRadius = CornerRadius(8f, 8f))
            }
            EquippedTool.SCANNER -> {
                val glow = 0.7f + 0.3f * sin(animTime * 8f)
                drawCircle(color = Color(0xFF2CE8B3).copy(alpha = 0.32f * glow), radius = 52f, center = Offset(baseX, baseY - 80f))
                drawRoundRect(color = Color(0xFF2CE8B3), topLeft = Offset(baseX - 24f, baseY - 110f), size = Size(48f, 108f), cornerRadius = CornerRadius(18f, 18f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 24f, baseY - 110f), size = Size(48f, 108f), cornerRadius = CornerRadius(18f, 18f), style = Stroke(4f))
                drawRoundRect(color = Color(0xFFE07634), topLeft = Offset(baseX - 10f, baseY - 132f), size = Size(20f, 24f), cornerRadius = CornerRadius(7f, 7f))
            }
            EquippedTool.HANDS -> Unit
        }
    }
}
