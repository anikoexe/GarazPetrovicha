package com.example.game.render3d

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
    CENTER(x = 0.0f, z = 3.55f, yaw = -18f, pitch = -6f),
    ENGINE_BAY(x = -1.65f, z = 2.05f, yaw = -2f, pitch = -28f),
    UNDER_CAR(x = -1.65f, z = 1.65f, yaw = 0f, pitch = 18f),
    GRANDPA(x = 1.15f, z = -1.2f, yaw = 38f, pitch = -4f),
    CUSTOMER_BAY(x = 2.4f, z = 2.95f, yaw = 10f, pitch = -10f),
    WORKBENCH(x = -4.2f, z = -1.6f, yaw = -70f, pitch = -8f),
    DELIVERY_GATE(x = 0.35f, z = 2.65f, yaw = 180f, pitch = -12f),
    FUSE_BOX(x = -3.85f, z = -3.15f, yaw = -24f, pitch = 4f)
}

/**
 * Upgraded First-Person 3D Stylized Cartoon Garage Engine:
 * - Hardware AGSL RuntimeShader post-processing (volumetric bloom, X-Ray scanlines, interference glitches)
 * - 14 sculpted 3D car body silhouettes + octagonal wheels + contact shadows
 * - Detailed garage interior (steel rafters, pegboard, stacked spare tires, oil drum, fuse box, oil spills)
 * - Live 3D comic-book diegetic callout badges + dynamic hazards!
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

    // Reusable native Paint for sharp comic-book 3D floating callouts
    val calloutPaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            textSize = 36f
        }
    }
    val calloutStrokePaint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
            textSize = 36f
            style = android.graphics.Paint.Style.STROKE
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
                // Oil spill hazard makes walking slippery/slower near center!
                val oilSlow = if (s.activeHazard?.type == GarageHazardType.OIL_SPILL &&
                    hypot((playerX - 0.5f).toDouble(), (playerZ - 1.4f).toDouble()) < 1.9
                ) 0.48f else 1.0f

                val moveMag = hypot(joyX.toDouble(), joyY.toDouble()).toFloat()
                if (moveMag > 0.08f) {
                    val speed = 3.25f * oilSlow * dt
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
                        playerYaw = (playerYaw + dragAmount.x * 0.25f * sens) % 360f
                        playerPitch = (playerPitch - dragAmount.y * 0.19f * sens).coerceIn(-55f, 52f)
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

            val eyeY = 1.62f + sin(walkBob) * 0.045f
            val cam = FpsCamera(
                pos = Vec3(playerX, eyeY, playerZ),
                yawDeg = playerYaw,
                pitchDeg = playerPitch,
                width = size.width,
                height = size.height,
                fovScale = gfx.fovScale
            )

            drawSkyAndGarageCeiling(s.scannerActive, powerOutage, animTime)

            val quads = ArrayList<ProjectedQuad>(520)
            val hits = ArrayList<TargetHitBox>(64)

            // 1. Detailed 2-Bay 3D Garage Room + Fuse Box + Oil Spill + Decor Props!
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

            // Sort far-to-near (X-Ray broken defects always on top)
            quads.sortWith(compareBy<ProjectedQuad> { it.isXrayOverlay }.thenByDescending { it.depth })

            val path = Path()
            val highOrUltra = gfx.quality == GraphicsQuality.HIGH || gfx.quality == GraphicsQuality.ULTRA
            for (q in quads) {
                if (q.points.size < 3) continue
                path.reset()
                path.moveTo(q.points[0].x, q.points[0].y)
                for (i in 1 until q.points.size) path.lineTo(q.points[i].x, q.points[i].y)
                path.close()

                // Base 4-band dual-light cel color
                drawPath(path, color = q.fillColor, style = Fill)

                // Procedural cartoon bitmap / metallic / chameleon texture layer
                if (q.textureBrush != null && gfx.texturesEnabled && gfx.quality != GraphicsQuality.LOW) {
                    drawPath(path, brush = q.textureBrush, alpha = q.textureAlpha, style = Fill)
                }

                // Stylized Comic-Book Cross-Hatching on deeply shadowed surfaces (Ultra/High + Shaders!)
                if (q.isShadedSide && gfx.shadersEnabled && highOrUltra) {
                    drawPath(path, brush = textures.comicHatchBrush, alpha = 0.32f, style = Fill)
                }

                // Glossy cartoon specular reflection streak + Fresnel rim edge!
                if (q.specular && q.points.size >= 4 && highOrUltra) {
                    drawLine(
                        color = Color.White.copy(alpha = if (q.rimGlow) 0.38f else 0.24f),
                        start = Offset((q.points[0].x + q.points[1].x) * 0.5f, (q.points[0].y + q.points[1].y) * 0.5f),
                        end = Offset((q.points[0].x + q.points[2].x) * 0.5f, (q.points[0].y + q.points[2].y) * 0.5f),
                        strokeWidth = if (q.rimGlow) 4f else 3f,
                        cap = StrokeCap.Round
                    )
                }

                // Crisp comic-book ink outline
                if (gfx.outlinesEnabled && q.outlineColor != null && q.outlineWidth > 0f) {
                    drawPath(
                        path = path,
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
                    val vx = size.width * (0.14f + 0.72f * ((i * 31) % 100) / 100f) + sin(animTime * 3f + i) * 20f
                    val vy = size.height * (0.85f - ph * 0.70f)
                    drawCircle(
                        color = Color(0xFF2CE8B3).copy(alpha = (1f - ph) * 0.32f),
                        radius = (14f + (i % 4) * 7f) * (1f - ph * 0.35f),
                        center = Offset(vx, vy)
                    )
                }
            }

            // 6. HARDWARE AGSL SHADER POST-PROCESSING (Bloom, Vignette, X-Ray Scanlines, Power Flicker, Glitch Static!)
            shaderEngine.drawPostProcessing(
                scope = this,
                timeSec = animTime,
                scannerActive = s.scannerActive,
                powerOutage = powerOutage,
                radioStatic = radioStatic,
                shadersEnabled = gfx.shadersEnabled,
                ultraQuality = gfx.quality == GraphicsQuality.ULTRA
            )

            // 7. Projected 3D Diegetic Comic-Book Callout ("КЛАЦ!", "ВЖЖЖ!", "ИДЕАЛЬНО ×3!")
            val callout = s.worldCallout
            if (callout != null && calloutAge < 1.35f) {
                val p3d = cam.projectWorldPoint(Vec3(callout.worldX, callout.worldY + calloutAge * 0.65f, callout.worldZ))
                val screenPos = p3d ?: Offset(size.width * 0.5f, size.height * 0.42f - calloutAge * 85f)
                val alphaInt = ((1f - calloutAge / 1.35f).coerceIn(0f, 1f) * 255).toInt()
                val rawCol = Color(callout.colorHex)
                calloutStrokePaint.alpha = alphaInt
                calloutPaint.color = android.graphics.Color.argb(
                    alphaInt,
                    (rawCol.red * 255).toInt(),
                    (rawCol.green * 255).toInt(),
                    (rawCol.blue * 255).toInt()
                )
                drawContext.canvas.nativeCanvas.drawText(callout.text, screenPos.x, screenPos.y, calloutStrokePaint)
                drawContext.canvas.nativeCanvas.drawText(callout.text, screenPos.x, screenPos.y, calloutPaint)
            }

            // 8. Draw FIRST-PERSON HELD TOOL in bottom-right hand
            drawFirstPersonHeldTool(
                tool = s.equippedTool,
                walkBob = walkBob,
                swing = toolSwing,
                animTime = animTime
            )

            // Center Crosshair Reticle
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.5f
            val focused = hits
                .filter {
                    centerX in (it.minX - 24f)..(it.maxX + 24f) &&
                        centerY in (it.minY - 24f)..(it.maxY + 24f) &&
                        it.worldDist < 5.6f
                }
                .minByOrNull { it.depth }
                ?.target

            val reticleCol = if (focused != null) Color(0xFFFFC145) else Color.White.copy(alpha = 0.72f)
            val reticleR = if (focused != null) 11f else 6f
            drawCircle(color = Color(0xFF141822), radius = reticleR + 2.5f, center = Offset(centerX, centerY), style = Stroke(3f))
            drawCircle(color = reticleCol, radius = reticleR, center = Offset(centerX, centerY), style = Stroke(2.5f))
            drawCircle(color = reticleCol, radius = 2.5f, center = Offset(centerX, centerY))

            hitBoxes.clear()
            hitBoxes.addAll(hits)

            if (focused != lastReportedFocus) {
                lastReportedFocus = focused
                onFocusedTargetChanged(focused)
            }
        }

        // FLOATING CARTOON VIRTUAL JOYSTICK (Bottom-Left)
        VirtualWalkJoystick(
            onMove = { x, y -> joyX = x; joyY = y },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 122.dp)
        )
    }
}

@Composable
private fun VirtualWalkJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val maxRadiusPx = 86f
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .size(114.dp)
            .clip(CircleShape)
            .background(Color(0xFF121622).copy(alpha = 0.50f))
            .border(2.2.dp, Color(0xFFFFB020).copy(alpha = 0.68f), CircleShape)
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
                .offset { IntOffset((knobX * 0.52f).roundToInt(), (knobY * 0.52f).roundToInt()) }
                .size(48.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFFFD86B), Color(0xFFFF961A))))
                .border(2.5.dp, Color.White.copy(alpha = 0.78f), CircleShape)
        )
    }
}

private fun DrawScope.drawSkyAndGarageCeiling(scannerActive: Boolean, powerOutage: Boolean, animTime: Float) {
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                when {
                    scannerActive -> Color(0xFF072222)
                    powerOutage -> Color(0xFF0F131E)
                    else -> Color(0xFF1A2336)
                },
                when {
                    scannerActive -> Color(0xFF113C38)
                    powerOutage -> Color(0xFF1D283E)
                    else -> Color(0xFF4C80B8)
                },
                Color(0xFF202838)
            )
        ),
        size = size
    )
    // Soft stylized cartoon sun glow in the sky behind the open gate
    if (!scannerActive && !powerOutage) {
        val sunX = size.width * (0.72f + sin(animTime * 0.08f) * 0.04f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFE599).copy(alpha = 0.35f), Color.Transparent),
                center = Offset(sunX, size.height * 0.24f),
                radius = size.width * 0.34f
            ),
            radius = size.width * 0.34f,
            center = Offset(sunX, size.height * 0.24f)
        )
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
    val ink = Color(0xFF141822)
    val renoBoost = property.renovationStage * 0.08f
    val baseFloorA = lerpColor3D(Color(propertySpec.floorColorHex), Color(0xFF596A85), renoBoost)
    val baseFloorB = lerpColor3D(baseFloorA, Color(0xFF283042), 0.18f)
    val baseWallBack = lerpColor3D(Color(propertySpec.wallColorHex), Color(0xFFDCE4F0), if (property.renovationStage >= 3) 0.18f else 0f)
    val baseWallSide = lerpColor3D(baseWallBack, Color(0xFF222836), 0.12f)
    val posterAccent = Color(propertySpec.accentHex)

    // 1. Tiled Concrete / Renovated Epoxy Floor
    for (gx in -2..2) {
        for (gz in -2..2) {
            val x0 = gx * 2.4f - 1.2f; val x1 = x0 + 2.4f
            val z0 = gz * 2.4f - 1.2f; val z1 = z0 + 2.4f
            val col = if ((gx + gz) % 2 == 0) baseFloorA else baseFloorB
            addWorldQuad(
                quads, null, cam,
                Vec3(x0, 0f, z1), Vec3(x1, 0f, z1), Vec3(x1, 0f, z0), Vec3(x0, 0f, z0),
                baseColor = col,
                textureBrush = tex.concreteFloorBrush,
                textureAlpha = if (property.renovationStage >= 3) 0.30f else 0.55f,
                outlineColor = Color(0xFF252D3D),
                outlineW = 1.2f,
                doubleSided = true
            )
        }
    }

    // Outside Sunny Street + Green Lawn + Stylized Fence + Cartoon Trees beyond open gates!
    addWorldQuad(
        quads, null, cam,
        Vec3(-8.5f, -0.02f, 10.5f), Vec3(8.5f, -0.02f, 10.5f), Vec3(8.5f, -0.02f, 5.8f), Vec3(-8.5f, -0.02f, 5.8f),
        baseColor = Color(0xFF5C6B7A),
        outlineColor = null,
        doubleSided = true
    )
    addWorldQuad(
        quads, null, cam,
        Vec3(-10f, -0.01f, 13.5f), Vec3(10f, -0.01f, 13.5f), Vec3(10f, -0.01f, 10.5f), Vec3(-10f, -0.01f, 10.5f),
        baseColor = Color(0xFF478A56),
        outlineColor = null,
        doubleSided = true
    )
    // Neighboring garage fence & stylized trees outside
    addWorldBox(quads, null, cam, 0f, 0.85f, 11.4f, 16f, 1.7f, 0.18f, Color(0xFF7B8FA6), textureBrush = tex.corrugatedGateBrush, textureAlpha = 0.5f, outlineColor = ink)
    for (tx in floatArrayOf(-5.2f, 5.4f)) {
        addWorldBox(quads, null, cam, tx, 1.4f, 12.2f, 0.42f, 2.8f, 0.42f, Color(0xFF6B442A), outlineColor = ink)
        addWorldBox(quads, null, cam, tx, 3.1f, 12.2f, 1.85f, 1.65f, 1.85f, Color(0xFF3FA35C), outlineColor = ink)
    }

    // 2. Property Back Wall & Side Walls
    val wallTexAlpha = if (propertySpec.id == "grandpa_garage" && property.renovationStage <= 2) 0.72f else 0.32f
    for (seg in -2..2) {
        val sx0 = seg * 2.4f - 1.2f; val sx1 = sx0 + 2.4f
        addWorldQuad(
            quads, null, cam,
            Vec3(sx0, 0f, -4.8f), Vec3(sx1, 0f, -4.8f), Vec3(sx1, 4.2f, -4.8f), Vec3(sx0, 4.2f, -4.8f),
            baseColor = baseWallBack,
            textureBrush = tex.brickWallBrush,
            textureAlpha = wallTexAlpha,
            outlineColor = ink, outlineW = 1.5f,
            doubleSided = true
        )
    }
    for (seg in -2..2) {
        val sz0 = seg * 2.2f - 0.6f; val sz1 = sz0 + 2.2f
        addWorldQuad(
            quads, null, cam,
            Vec3(-6.0f, 0f, sz1), Vec3(-6.0f, 0f, sz0), Vec3(-6.0f, 4.2f, sz0), Vec3(-6.0f, 4.2f, sz1),
            baseColor = baseWallSide,
            textureBrush = tex.brickWallBrush,
            textureAlpha = wallTexAlpha,
            outlineColor = ink, outlineW = 1.5f,
            doubleSided = true
        )
        addWorldQuad(
            quads, null, cam,
            Vec3(6.0f, 0f, sz0), Vec3(6.0f, 0f, sz1), Vec3(6.0f, 4.2f, sz1), Vec3(6.0f, 4.2f, sz0),
            baseColor = baseWallSide,
            textureBrush = tex.brickWallBrush,
            textureAlpha = wallTexAlpha,
            outlineColor = ink, outlineW = 1.5f,
            doubleSided = true
        )
    }

    // Garage Ceiling, Steel Rafter Beams & Overhead Workshop LEDs!
    addWorldQuad(
        quads, null, cam,
        Vec3(-6.0f, 4.2f, -4.8f), Vec3(6.0f, 4.2f, -4.8f), Vec3(6.0f, 4.2f, 5.8f), Vec3(-6.0f, 4.2f, 5.8f),
        baseColor = if (property.renovationStage >= 3) Color(0xFF344157) else Color(0xFF283042),
        outlineColor = null,
        doubleSided = true
    )
    for (bz in floatArrayOf(-3.2f, 0.2f, 3.6f)) {
        addWorldBox(quads, null, cam, 0f, 4.06f, bz, 11.8f, 0.20f, 0.22f, Color(0xFF374359), outlineColor = ink)
    }
    val lampFlicker = if (powerOutage && sin(animTime * 28f) > 0f) Color(0xFF3D4454) else if (property.renovationStage >= 3) Color(0xFFF0FBFF) else Color(0xFFFFE082)
    for (lx in floatArrayOf(-1.75f, 2.65f)) {
        addWorldBox(quads, null, cam, lx, 3.88f, 0f, 1.05f, 0.14f, 0.34f, lampFlicker, outlineColor = ink)
        if (property.renovationStage >= 2) {
            addWorldBox(quads, null, cam, lx, 3.88f, -2.6f, 1.05f, 0.14f, 0.30f, lampFlicker, outlineColor = ink)
        }
    }

    // Bright Cartoon Wall Signboard + Wall Tool Pegboard!
    addWorldQuad(
        quads, null, cam,
        Vec3(-2.6f, 1.9f, -4.74f), Vec3(-0.6f, 1.9f, -4.74f), Vec3(-0.6f, 3.1f, -4.74f), Vec3(-2.6f, 3.1f, -4.74f),
        baseColor = posterAccent,
        outlineColor = ink, outlineW = 3f,
        doubleSided = true
    )
    // Tool Pegboard above Workbench on left wall!
    addWorldBox(quads, hits, cam, -5.90f, 2.05f, -1.6f, 0.08f, 1.10f, 2.35f, Color(0xFF323E54), textureBrush = tex.diamondPlateBrush, textureAlpha = 0.45f, outlineColor = ink, target = FocusedTarget.Workbench)
    addWorldBox(quads, null, cam, -5.84f, 2.15f, -2.1f, 0.06f, 0.55f, 0.10f, Color(0xFFFFB020), outlineColor = ink)
    addWorldBox(quads, null, cam, -5.84f, 2.10f, -1.6f, 0.06f, 0.48f, 0.12f, Color(0xFFE65C4F), outlineColor = ink)
    addWorldBox(quads, null, cam, -5.84f, 2.18f, -1.1f, 0.06f, 0.58f, 0.09f, Color(0xFF8CC5FF), outlineColor = ink)

    // Interactive 3D WALL FUSE BOX (Электрощиток — sparks red during POWER_OUTAGE!)
    val fusePulse = if (powerOutage) 0.5f + 0.5f * sin(animTime * 14f) else 0f
    val fuseCol = if (powerOutage) lerpColor3D(Color(0xFF607085), Color(0xFFFF384D), fusePulse) else Color(0xFF7B8CA4)
    addWorldBox(
        quads, hits, cam,
        -3.95f, 1.95f, -4.66f,
        0.58f, 0.72f, 0.22f,
        color = fuseCol,
        textureBrush = if (powerOutage) tex.hazardStripeBrush else null,
        textureAlpha = 0.35f,
        outlineColor = if (powerOutage) Color(0xFFFFD15C) else ink,
        outlineW = if (powerOutage) 3.4f else 2.2f,
        target = FocusedTarget.FuseBox,
        isXrayOverlay = powerOutage
    )

    // Interactive 3D IRIDESCENT OIL SPILL PUDDLE on the concrete floor during OIL_SPILL hazard!
    if (oilSpillActive) {
        val ox = 0.55f; val oz = 1.40f
        addWorldQuad(
            quads, hits, cam,
            Vec3(ox - 0.95f, 0.025f, oz + 0.85f),
            Vec3(ox + 0.95f, 0.025f, oz + 0.85f),
            Vec3(ox + 0.88f, 0.025f, oz - 0.82f),
            Vec3(ox - 0.82f, 0.025f, oz - 0.85f),
            baseColor = Color(0xFF1A1E2B),
            textureBrush = tex.oilSlickBrush,
            textureAlpha = 0.88f,
            outlineColor = Color(0xFFFF9633),
            outlineW = 3.0f,
            target = FocusedTarget.OilSpill,
            doubleSided = true,
            specular = true
        )
    }

    // Garage Atmospheric Clutter: Stacked Spare Tires & Red Oil Drum!
    addWorldBox(quads, null, cam, -5.25f, 0.48f, 2.55f, 0.64f, 0.96f, 0.64f, Color(0xFFC93A3A), outlineColor = ink, specular = true)
    addWorldBox(quads, null, cam, -5.25f, 0.98f, 2.55f, 0.66f, 0.07f, 0.66f, Color(0xFF28303E), outlineColor = ink)
    for (ti in 0..2) {
        addWorldBox(quads, null, cam, 5.20f, 0.16f + ti * 0.28f, -3.55f, 0.72f, 0.25f, 0.72f, Color(0xFF20252F), outlineColor = ink)
    }

    // 3. Front Roll-Up Corrugated Gates (z = +5.6)
    val gate1Lift = if (bay1Roll < 0.98f) (1f - bay1Roll) * 2.8f + 0.8f else 0.4f
    addWorldBox(
        quads, null, cam,
        -1.75f, 2.0f + gate1Lift, 5.6f,
        4.0f, 3.6f, 0.16f,
        color = Color(0xFF566885),
        textureBrush = tex.corrugatedGateBrush,
        textureAlpha = 0.75f,
        outlineColor = ink, outlineW = 2.6f
    )
    val gate2Lift = gate2Open * 2.9f
    addWorldBox(
        quads, hits, cam,
        2.65f, 1.9f + gate2Lift, 5.6f,
        3.9f, 3.5f, 0.16f,
        color = Color(0xFF4F7A6F),
        textureBrush = tex.corrugatedGateBrush,
        textureAlpha = 0.75f,
        outlineColor = ink, outlineW = 2.6f,
        target = FocusedTarget.GarageGate
    )

    // Hazard-striped Safety Bay Borders around Bay #1 and Bay #2
    addWorldBox(quads, null, cam, -3.55f, 0.02f, -0.35f, 0.14f, 0.02f, 4.8f, Color(0xFFFFB020), textureBrush = tex.hazardStripeBrush, textureAlpha = 0.75f, outlineColor = null)
    addWorldBox(quads, null, cam, 0.05f, 0.02f, -0.35f, 0.14f, 0.02f, 4.8f, Color(0xFFFFB020), textureBrush = tex.hazardStripeBrush, textureAlpha = 0.75f, outlineColor = null)
    addWorldBox(quads, null, cam, 4.45f, 0.02f, 0.2f, 0.14f, 0.02f, 4.6f, Color(0xFF2CE8B3), outlineColor = null)

    // 4. Bay #1 Hydraulic Lift Posts & Interactive Lift Control Lever
    for (side in floatArrayOf(-3.45f, -0.05f)) {
        addWorldBox(
            quads, if (side > -1f) hits else null, cam,
            side, 1.55f, -0.35f,
            0.26f, 3.1f, 0.28f,
            color = Color(0xFFE86A28),
            textureBrush = tex.diamondPlateBrush,
            textureAlpha = 0.35f,
            outlineColor = ink, outlineW = 2.6f,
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

    // 5. Wooden Tool Workbench along Left Wall
    addWorldBox(
        quads, hits, cam,
        -5.25f, 0.90f, -1.6f,
        1.15f, 0.14f, 3.0f,
        color = Color(0xFF9E6538),
        textureBrush = tex.woodBenchBrush,
        textureAlpha = 0.78f,
        outlineColor = ink, outlineW = 2.6f,
        target = FocusedTarget.Workbench
    )
    addWorldBox(quads, hits, cam, -5.25f, 0.44f, -2.85f, 0.16f, 0.86f, 0.16f, Color(0xFF475570), outlineColor = ink, target = FocusedTarget.Workbench)
    addWorldBox(quads, hits, cam, -5.25f, 0.44f, -0.35f, 0.16f, 0.86f, 0.16f, Color(0xFF475570), outlineColor = ink, target = FocusedTarget.Workbench)
    addWorldBox(quads, hits, cam, -5.20f, 1.24f, -2.2f, 0.56f, 0.52f, 0.95f, Color(0xFFD93B48), outlineColor = ink, target = FocusedTarget.Workbench, specular = true)

    // 6. Grandpa's Copper Moonshine Still in Back-Right Corner (shakes & glows on STILL_OVERPRESSURE!)
    val shake = if (stillOverpressure) sin(animTime * 42f) * 0.05f else 0f
    val stX = 3.85f + shake; val stZ = -3.65f
    val copperCol = if (stillOverpressure) Color(0xFFFF5242) else Color(0xFFE07634)
    addWorldBox(quads, hits, cam, stX, 0.56f, stZ, 0.92f, 1.05f, 0.92f, copperCol, outlineColor = if (stillOverpressure) Color(0xFFFFD15C) else ink, outlineW = 2.8f, target = FocusedTarget.MoonshineStill, specular = true)
    addWorldBox(quads, hits, cam, stX, 1.28f, stZ, 0.56f, 0.42f, 0.56f, Color(0xFFF29A4E), outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    val jarCol = if (scannerActive || stillOverpressure) Color(0xFF34F5C0) else Color(0xFF28CFA2)
    addWorldBox(quads, hits, cam, stX - 0.62f, 0.46f, stZ + 0.35f, 0.42f, 0.72f, 0.42f, jarCol, outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    val ph = (animTime * (if (stillOverpressure) 2.6f else 1.1f)) % 1f
    addWorldBox(
        quads, null, cam,
        stX - 0.62f + sin(animTime * 3.5f) * 0.12f,
        0.92f + ph * 1.3f,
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
    val ink = Color(0xFF141822)
    val bodyCol = Color(cust.bodyColorHex)
    val target = FocusedTarget.CustomerHotspot(
        title = "${cust.job.carLabel} (${cust.job.neighborName})",
        actionHint = "${cust.job.actionVerb} (${cust.progress}/${cust.job.requiredTaps})"
    )

    addGroundShadow(quads, cam, centerX, centerZ, 1.95f, 3.85f, alpha = 0.36f)
    addWorldBox(quads, hits, cam, centerX, 0.68f, centerZ, 1.62f, 0.56f, 3.55f, bodyCol, outlineColor = ink, outlineW = 2.5f, target = target, specular = true)
    addWorldTrapezoid(
        quads, null, cam,
        tx = centerX, baseY = 0.96f, tz = centerZ,
        height = 0.54f,
        bottomW = 1.46f, bottomFrontZ = 0.72f, bottomBackZ = -1.02f,
        topW = 1.24f, topFrontZ = 0.36f, topBackZ = -0.78f,
        color = bodyCol, outlineColor = ink, outlineW = 2.4f, specular = true
    )
    // Octagonal Wheels on customer car too!
    for (wz in floatArrayOf(centerZ + 1.1f, centerZ - 1.05f)) {
        for (side in floatArrayOf(-1f, 1f)) {
            addWorldWheelOctagon(
                quads, null, cam,
                cx = centerX + side * 0.84f, cy = 0.33f, cz = wz,
                width = 0.22f, outerRadius = 0.33f, rimRadius = 0.19f,
                tireColor = Color(0xFF21252E), rimColor = Color(0xFFD2DCE8),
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
            outlineW = 3.2f,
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
    val baseY = size.height * 0.72f + sin(walkBob) * 10f - swing * 38f
    val rotDeg = -18f - swing * 36f
    val ink = Color(0xFF141822)

    rotate(degrees = rotDeg, pivot = Offset(baseX, baseY)) {
        when (tool) {
            EquippedTool.WRENCH -> {
                drawRoundRect(color = Color(0xFFDCE4F0), topLeft = Offset(baseX - 18f, baseY - 120f), size = Size(36f, 165f), cornerRadius = CornerRadius(14f, 14f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 18f, baseY - 120f), size = Size(36f, 165f), cornerRadius = CornerRadius(14f, 14f), style = Stroke(4.5f))
                drawCircle(color = Color(0xFFFFB020), radius = 38f, center = Offset(baseX, baseY - 124f))
                drawCircle(color = ink, radius = 38f, center = Offset(baseX, baseY - 124f), style = Stroke(4.5f))
                drawCircle(color = Color(0xFF1D2433), radius = 16f, center = Offset(baseX, baseY - 134f))
            }
            EquippedTool.GRINDER -> {
                drawRoundRect(color = Color(0xFFFF6D24), topLeft = Offset(baseX - 24f, baseY - 90f), size = Size(48f, 130f), cornerRadius = CornerRadius(16f, 16f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 24f, baseY - 90f), size = Size(48f, 130f), cornerRadius = CornerRadius(16f, 16f), style = Stroke(4.5f))
                drawCircle(color = Color(0xFFB5C2D4), radius = 46f, center = Offset(baseX - 16f, baseY - 106f))
                drawCircle(color = ink, radius = 46f, center = Offset(baseX - 16f, baseY - 106f), style = Stroke(4.5f))
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFFFFD15C), radius = 18f, center = Offset(baseX - 42f, baseY - 132f))
                }
            }
            EquippedTool.WELDER -> {
                drawRoundRect(color = Color(0xFF2E384B), topLeft = Offset(baseX - 18f, baseY - 85f), size = Size(36f, 125f), cornerRadius = CornerRadius(12f, 12f))
                drawLine(color = Color(0xFFE07634), start = Offset(baseX, baseY - 85f), end = Offset(baseX - 36f, baseY - 148f), strokeWidth = 14f, cap = StrokeCap.Round)
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFF66E5FF).copy(alpha = 0.85f), radius = 34f, center = Offset(baseX - 40f, baseY - 156f))
                    drawCircle(color = Color.White, radius = 16f, center = Offset(baseX - 40f, baseY - 156f))
                }
            }
            EquippedTool.SPRAY_POLISH -> {
                drawRoundRect(color = Color(0xFFA66BFF), topLeft = Offset(baseX - 24f, baseY - 105f), size = Size(54f, 62f), cornerRadius = CornerRadius(14f, 14f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 24f, baseY - 105f), size = Size(54f, 62f), cornerRadius = CornerRadius(14f, 14f), style = Stroke(4.5f))
                drawRoundRect(color = Color(0xFFEAF0F8), topLeft = Offset(baseX - 16f, baseY - 45f), size = Size(34f, 75f), cornerRadius = CornerRadius(10f, 10f))
            }
            EquippedTool.SCANNER -> {
                val glow = 0.7f + 0.3f * sin(animTime * 8f)
                drawCircle(color = Color(0xFF2CE8B3).copy(alpha = 0.32f * glow), radius = 58f, center = Offset(baseX, baseY - 88f))
                drawRoundRect(color = Color(0xFF2CE8B3), topLeft = Offset(baseX - 26f, baseY - 122f), size = Size(52f, 118f), cornerRadius = CornerRadius(20f, 20f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 26f, baseY - 122f), size = Size(52f, 118f), cornerRadius = CornerRadius(20f, 20f), style = Stroke(4.5f))
                drawRoundRect(color = Color(0xFFE07634), topLeft = Offset(baseX - 12f, baseY - 146f), size = Size(24f, 28f), cornerRadius = CornerRadius(8f, 8f))
            }
            EquippedTool.HANDS -> Unit
        }
    }
}
