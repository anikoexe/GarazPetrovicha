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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.data.BusinessCatalog
import com.example.game.data.GameCatalog
import com.example.game.model.ActiveDelivery
import com.example.game.model.BodyStyle
import com.example.game.model.CarProject
import com.example.game.model.EquippedTool
import com.example.game.model.GrandpaMood
import com.example.game.model.GraphicsQuality
import com.example.game.model.GraphicsSettings
import com.example.game.model.HiredWorker
import com.example.game.model.OwnedProperty
import com.example.game.model.PartState
import com.example.game.model.PartType
import com.example.game.model.PropertySpec
import com.example.game.model.SideJob
import com.example.game.model.WheelStyle
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class CustomerBayState(
    val job: SideJob,
    val progress: Int = 0, // 0..requiredTaps
    val carRollProgress: Float = 0f, // 0f outside gate -> 1f parked in Bay #2
    val leaving: Boolean = false,
    val bodyColorHex: Long = 0xFF3E92CC,
    val shirtColorHex: Long = 0xFFFF7A33
)

data class FirstPersonWorldSnapshot(
    val car: CarProject? = null,
    val carRollInProgress: Float = 1f,
    val selectedPart: PartType? = null,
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
    DELIVERY_GATE(x = 0.35f, z = 2.65f, yaw = 180f, pitch = -12f)
}

/**
 * Full-Screen First-Person 3D Walk-Around Garage Simulator ("My Summer Car" style!).
 * - Left thumb virtual joystick: walk freely around Grandpa's 2-bay textured 3D garage
 * - Right side drag: smooth 360° look + pitch
 * - Center reticle automatically focuses any 3D object/car part/Grandpa/customer car in front of you
 * - Animated 3D Grandpa Petrovich, walking outside passersby, Bay #2 rolling-in customer cars & NPCs
 * - Animated First-Person Tool held in your right hand!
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

    // Player FPS transform state
    var playerX by remember { mutableFloatStateOf(WalkWaypoint.CENTER.x) }
    var playerZ by remember { mutableFloatStateOf(WalkWaypoint.CENTER.z) }
    var playerYaw by remember { mutableFloatStateOf(WalkWaypoint.CENTER.yaw) }
    var playerPitch by remember { mutableFloatStateOf(WalkWaypoint.CENTER.pitch) }
    var walkBob by remember { mutableFloatStateOf(0f) }

    // Left thumb joystick vector (-1..1)
    var joyX by remember { mutableFloatStateOf(0f) }
    var joyY by remember { mutableFloatStateOf(0f) }

    // World animation clocks
    var animTime by remember { mutableFloatStateOf(0f) }
    var crankPhase by remember { mutableFloatStateOf(0f) }
    var hoodAngle by remember { mutableFloatStateOf(0f) }
    var liftHeight by remember { mutableFloatStateOf(0f) }
    var bay1Roll by remember { mutableFloatStateOf(1f) }
    var bay2Roll by remember { mutableFloatStateOf(0f) }
    var gate2Open by remember { mutableFloatStateOf(0f) }
    var deliveryRoll by remember { mutableFloatStateOf(0f) }
    var toolSwing by remember { mutableFloatStateOf(0f) }
    var movedNotified by remember { mutableStateOf(false) }

    var latestSnap by remember { mutableStateOf(snapshot) }
    latestSnap = snapshot

    val hitBoxes = remember { mutableListOf<TargetHitBox>() }
    var lastReportedFocus by remember { mutableStateOf<FocusedTarget?>(null) }

    // Smooth quick-walk waypoint jump if user taps a quick-cam/walk shortcut
    LaunchedEffect(snapshot.teleportRequest?.first) {
        snapshot.teleportRequest?.second?.let { wp ->
            playerX = wp.x
            playerZ = wp.z
            playerYaw = wp.yaw
            playerPitch = wp.pitch
        }
    }

    // Trigger car roll-in when a brand new car enters Bay #1!
    LaunchedEffect(snapshot.car?.id) {
        if (snapshot.car != null) {
            bay1Roll = 0f
        }
    }

    // Trigger first-person hand tool swing animation!
    LaunchedEffect(snapshot.toolSwingNonce) {
        if (snapshot.toolSwingNonce != 0L) {
            toolSwing = 1f
        }
    }

    // Reset delivery animation when a new parts delivery starts!
    LaunchedEffect(snapshot.activeDelivery?.id) {
        deliveryRoll = 0f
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
                fpsFrames++
                fpsTimer += dt
                if (fpsTimer >= 0.5f) {
                    onFpsUpdated((fpsFrames / fpsTimer).roundToInt())
                    fpsFrames = 0
                    fpsTimer = 0f
                }

                // Move player according to joystick & camera yaw
                val moveMag = hypot(joyX.toDouble(), joyY.toDouble()).toFloat()
                if (moveMag > 0.08f) {
                    val speed = 3.25f * dt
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

                val s = latestSnap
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
        // FULL-SCREEN 3D CANVAS (Drag anywhere to look 360°, tap directly to interact!)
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
            val eyeY = 1.62f + sin(walkBob) * 0.045f
            val cam = FpsCamera(
                pos = Vec3(playerX, eyeY, playerZ),
                yawDeg = playerYaw,
                pitchDeg = playerPitch,
                width = size.width,
                height = size.height,
                fovScale = gfx.fovScale
            )

            drawSkyAndGarageCeiling(s.scannerActive)

            val quads = ArrayList<ProjectedQuad>(360)
            val hits = ArrayList<TargetHitBox>(56)

            // 1. Textured 2-Bay 3D Garage Room (styled by active Property & Renovation Stage!)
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
                property = s.activeProperty,
                propertySpec = s.propertySpec
            )

            // 1b. Installed Business Equipment Props in 3D!
            buildPropertyEquipment3D(quads, hits, cam, textures, s.activeProperty, animTime)

            // 2. Walking Strolling Neighbor Outside Garage Doorway (controlled by Graphics Settings)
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

            // 2b. Hired 3D Staff Workers walking/working inside your property!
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

            // 2c. 3D Parts Delivery Truck OR Courier Person + Glowing Crate at Gate!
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

            // 3. Articulated Walking 3D GRANDPA PETROVICH inside the garage!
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

            // 4. Bay #1: Player's Full-Detail 3D Project Car (Rolls in from gate -> parks on Lift!)
            if (s.car != null) {
                val carZ = -0.35f + (1f - bay1Roll) * 6.2f
                buildProjectCar3D(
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
                    quads = quads, hits = hits, cam = cam, tex = textures,
                    cust = cust,
                    centerX = 2.65f, centerZ = cCarZ,
                    parked = bay2Roll > 0.90f && !cust.leaving,
                    animTime = animTime,
                    playerX = playerX, playerZ = playerZ
                )
            }

            // Sort all 3D polygons far-to-near (X-Ray broken defects always on top!)
            quads.sortWith(compareBy<ProjectedQuad> { it.isXrayOverlay }.thenByDescending { it.depth })

            val path = Path()
            for (q in quads) {
                if (q.points.size < 3) continue
                path.reset()
                path.moveTo(q.points[0].x, q.points[0].y)
                for (i in 1 until q.points.size) path.lineTo(q.points[i].x, q.points[i].y)
                path.close()

                // Base cel-shaded color
                drawPath(path, color = q.fillColor, style = Fill)

                // Custom procedural cartoon bitmap texture layer (respects GraphicsSettings!)
                if (q.textureBrush != null && gfx.texturesEnabled && gfx.quality != GraphicsQuality.LOW) {
                    drawPath(path, brush = q.textureBrush, alpha = q.textureAlpha, style = Fill)
                }

                // Glossy cartoon highlight streak (High & Ultra quality)
                if (q.specular && q.points.size >= 4 && (gfx.quality == GraphicsQuality.HIGH || gfx.quality == GraphicsQuality.ULTRA)) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.26f),
                        start = Offset((q.points[0].x + q.points[1].x) * 0.5f, (q.points[0].y + q.points[1].y) * 0.5f),
                        end = Offset((q.points[0].x + q.points[2].x) * 0.5f, (q.points[0].y + q.points[2].y) * 0.5f),
                        strokeWidth = 3f,
                        cap = StrokeCap.Round
                    )
                }

                // Crisp animated-movie ink outline (respects GraphicsSettings!)
                if (gfx.outlinesEnabled && q.outlineColor != null && q.outlineWidth > 0f) {
                    drawPath(
                        path = path,
                        color = q.outlineColor,
                        style = Stroke(width = q.outlineWidth, join = StrokeJoin.Round, cap = StrokeCap.Round)
                    )
                }
            }

            // Floating Emerald Moonshine Vapor overlay when scanner is active!
            if (s.scannerActive && gfx.particlesEnabled) {
                val pCount = if (gfx.quality == GraphicsQuality.ULTRA) 16 else 10
                for (i in 0..pCount) {
                    val ph = (animTime * 0.75f + i * 0.17f) % 1f
                    val vx = size.width * (0.15f + 0.70f * ((i * 31) % 100) / 100f) + sin(animTime * 3f + i) * 20f
                    val vy = size.height * (0.85f - ph * 0.70f)
                    drawCircle(
                        color = Color(0xFF2CE8B3).copy(alpha = (1f - ph) * 0.30f),
                        radius = (14f + (i % 4) * 7f) * (1f - ph * 0.35f),
                        center = Offset(vx, vy)
                    )
                }
            }

            // Draw FIRST-PERSON HELD TOOL in bottom-right hand!
            drawFirstPersonHeldTool(
                tool = s.equippedTool,
                walkBob = walkBob,
                swing = toolSwing,
                animTime = animTime
            )

            // Find what the CENTER CROSSHAIR RETICLE is aiming at (within 5.4m reach)
            val centerX = size.width * 0.5f
            val centerY = size.height * 0.5f
            val focused = hits
                .filter {
                    centerX in (it.minX - 24f)..(it.maxX + 24f) &&
                        centerY in (it.minY - 24f)..(it.maxY + 24f) &&
                        it.worldDist < 5.4f
                }
                .minByOrNull { it.depth }
                ?.target

            // Draw crisp cartoon center crosshair reticle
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

        // FLOATING CARTOON VIRTUAL JOYSTICK (Bottom-Left) tuned for Portrait one-thumb reach!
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
            .size(116.dp)
            .clip(CircleShape)
            .background(Color(0xFF141822).copy(alpha = 0.48f))
            .border(2.5.dp, Color(0xFFFFB020).copy(alpha = 0.65f), CircleShape)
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
        // Inner plush cartoon thumb knob
        Box(
            modifier = Modifier
                .offset { IntOffset((knobX * 0.52f).roundToInt(), (knobY * 0.52f).roundToInt()) }
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFFFD166), Color(0xFFFF9F1C))
                    )
                )
                .border(2.5.dp, Color.White.copy(alpha = 0.7f), CircleShape)
        )
    }
}

private fun DrawScope.drawSkyAndGarageCeiling(scannerActive: Boolean) {
    // Sunny stylized cartoon sky visible through open gates + warm garage ceiling above
    drawRect(
        brush = Brush.verticalGradient(
            listOf(
                if (scannerActive) Color(0xFF0A2424) else Color(0xFF1F2738),
                if (scannerActive) Color(0xFF123C38) else Color(0xFF426A99),
                Color(0xFF232B3A)
            )
        ),
        size = size
    )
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

    // Outside Sunny Street strip beyond the garage gates (z = 6..9.5)
    addWorldQuad(
        quads, null, cam,
        Vec3(-7f, -0.02f, 9.5f), Vec3(7f, -0.02f, 9.5f), Vec3(7f, -0.02f, 5.8f), Vec3(-7f, -0.02f, 5.8f),
        baseColor = Color(0xFF5C6B7A),
        outlineColor = null,
        doubleSided = true
    )

    // 2. Property Back Wall & Side Walls (transforms with renovation & new premises!)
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

    // Garage Ceiling & Overhead Workshop LEDs (more lamps as renovation progresses!)
    addWorldQuad(
        quads, null, cam,
        Vec3(-6.0f, 4.2f, -4.8f), Vec3(6.0f, 4.2f, -4.8f), Vec3(6.0f, 4.2f, 5.8f), Vec3(-6.0f, 4.2f, 5.8f),
        baseColor = if (property.renovationStage >= 3) Color(0xFF344157) else Color(0xFF283042),
        outlineColor = null,
        doubleSided = true
    )
    val lampCol = if (property.renovationStage >= 3) Color(0xFFF0FBFF) else Color(0xFFFFE082)
    for (lx in floatArrayOf(-1.75f, 2.65f)) {
        addWorldBox(quads, null, cam, lx, 3.92f, 0f, 0.95f, 0.16f, 0.32f, lampCol, outlineColor = ink)
        if (property.renovationStage >= 2) {
            addWorldBox(quads, null, cam, lx, 3.92f, -2.6f, 0.95f, 0.14f, 0.28f, lampCol, outlineColor = ink)
        }
    }

    // Bright Cartoon Wall Signboard matching current Property theme!
    addWorldQuad(
        quads, null, cam,
        Vec3(-2.6f, 1.9f, -4.74f), Vec3(-0.6f, 1.9f, -4.74f), Vec3(-0.6f, 3.1f, -4.74f), Vec3(-2.6f, 3.1f, -4.74f),
        baseColor = posterAccent,
        outlineColor = ink, outlineW = 3f,
        doubleSided = true
    )

    // 3. Front Roll-Up Corrugated Gates (z = +5.6) — Bay #1 & Bay #2 animate UP when cars roll in!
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

    // Safety yellow bay stripes around Bay #1 and Bay #2
    addWorldBox(quads, null, cam, -3.55f, 0.02f, -0.35f, 0.12f, 0.02f, 4.8f, Color(0xFFFFB020), outlineColor = null)
    addWorldBox(quads, null, cam, 0.05f, 0.02f, -0.35f, 0.12f, 0.02f, 4.8f, Color(0xFFFFB020), outlineColor = null)
    addWorldBox(quads, null, cam, 4.45f, 0.02f, 0.2f, 0.12f, 0.02f, 4.6f, Color(0xFF2CE8B3), outlineColor = null)

    // 4. Bay #1 Hydraulic Lift Posts & Interactive Lift Control Lever!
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
    // Glowing green/amber Lift Control Box on right post
    addWorldBox(
        quads, hits, cam,
        0.10f, 1.35f, -0.15f,
        0.20f, 0.32f, 0.18f,
        color = if (liftHeight > 0.2f) Color(0xFF4CE06A) else Color(0xFFFFB020),
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.LiftLever
    )

    // 5. Wooden Tool Workbench along Left Wall (x = -5.2)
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
    // Bright Red Tool Chest on workbench
    addWorldBox(quads, hits, cam, -5.20f, 1.24f, -2.2f, 0.56f, 0.52f, 0.95f, Color(0xFFD93B48), outlineColor = ink, target = FocusedTarget.Workbench, specular = true)

    // 6. Grandpa's Copper Moonshine Still in Back-Right Corner!
    val stX = 3.85f; val stZ = -3.65f
    addWorldBox(quads, hits, cam, stX, 0.56f, stZ, 0.92f, 1.05f, 0.92f, Color(0xFFE07634), outlineColor = ink, outlineW = 2.8f, target = FocusedTarget.MoonshineStill, specular = true)
    addWorldBox(quads, hits, cam, stX, 1.28f, stZ, 0.56f, 0.42f, 0.56f, Color(0xFFF29A4E), outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    val jarCol = if (scannerActive) Color(0xFF34F5C0) else Color(0xFF28CFA2)
    addWorldBox(quads, hits, cam, stX - 0.62f, 0.46f, stZ + 0.35f, 0.42f, 0.72f, 0.42f, jarCol, outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
    val ph = (animTime * 1.1f) % 1f
    addWorldBox(
        quads, null, cam,
        stX - 0.62f + sin(animTime * 3.5f) * 0.12f,
        0.92f + ph * 1.1f,
        stZ + 0.35f,
        0.18f, 0.18f, 0.18f,
        Color(0xFF32F2BA).copy(alpha = (1f - ph) * 0.9f),
        outlineColor = null
    )
}

private data class CarBodyDims(
    val len: Float,
    val wid: Float,
    val bh: Float,
    val cabLen: Float,
    val cabH: Float,
    val cabZOff: Float,
    val groundY: Float
)

private fun buildProjectCar3D(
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
    val ink = if (isXray) Color(0xFF2CE8B3).copy(alpha = 0.5f) else Color(0xFF141822)

    val bodyPart = partMap[PartType.BODY_RUST_PANELS]
    val floorPart = partMap[PartType.FLOOR_PAN]
    val sillsPart = partMap[PartType.SIDE_SILLS]
    val rustLevel = car.rustLevel
    val floorHoles = car.floorHoleLevel

    val dims = when (spec.bodyStyle) {
        BodyStyle.REAR_BOX_PYRIK -> CarBodyDims(3.25f, 1.56f, 0.62f, 1.58f, 0.58f, -0.05f, 0.38f)
        BodyStyle.CLASSIC_SEDAN -> CarBodyDims(3.85f, 1.66f, 0.60f, 1.78f, 0.58f, -0.18f, 0.38f)
        BodyStyle.WEDGE_HATCH -> CarBodyDims(3.70f, 1.64f, 0.56f, 1.98f, 0.55f, -0.35f, 0.36f)
        BodyStyle.LIFTED_SUV -> CarBodyDims(3.55f, 1.72f, 0.68f, 2.05f, 0.68f, -0.25f, 0.50f)
        BodyStyle.LONG_VOLGA -> CarBodyDims(4.25f, 1.74f, 0.58f, 1.88f, 0.58f, -0.22f, 0.38f)
        BodyStyle.EURO_HATCH -> CarBodyDims(3.68f, 1.68f, 0.58f, 2.05f, 0.58f, -0.32f, 0.37f)
        BodyStyle.MODERN_LIFTBACK -> CarBodyDims(4.15f, 1.76f, 0.56f, 2.08f, 0.56f, -0.20f, 0.35f)
    }
    val (len, wid, bh, cabLen, cabH, cabZOff, groundY) = dims

    val vib = if (state.engineRunning) sin(animTime * (26f + state.engineRpm * 0.01f)) * 0.012f else 0f
    val carBaseY = groundY + tuning.stance.heightOffset + liftHeight + vib
    val bodyY = carBaseY + bh * 0.5f
    val extAlpha = if (isXray) 0.24f else 1f

    val rawPaint = Color(tuning.paintHex)
    val bodyCol = when (bodyPart?.workStage ?: 3) {
        0 -> lerpColor3D(rawPaint, Color(0xFF8C4624), (rustLevel * 0.65f).coerceIn(0f, 0.72f))
        1 -> Color(0xFFA2AEBD)
        2 -> Color(0xFFDDE3EC)
        else -> rawPaint
    }.copy(alpha = extAlpha)

    val rustBrush = if ((bodyPart?.workStage ?: 0) == 0 && rustLevel > 0.2f && !isXray) tex.rustOverlayBrush else null
    val bodyGloss = (bodyPart?.workStage ?: 0) >= 3

    val rearLen = len * 0.61f
    val rearZ = centerZ - (len * 0.5f) + rearLen * 0.5f
    val bayFrontZ = rearZ + rearLen * 0.5f
    val bayLen = len - rearLen

    // Rear & mid car body with custom procedural rust texture when rusty!
    addWorldBox(
        quads, hits, cam,
        centerX, bodyY, rearZ, wid, bh, rearLen,
        color = bodyCol,
        textureBrush = rustBrush,
        textureAlpha = (rustLevel * 0.85f).coerceIn(0f, 0.85f),
        outlineColor = ink, outlineW = 2.6f,
        target = FocusedTarget.CarPart(PartType.BODY_RUST_PANELS, "Кузов и ЛКП", "Зачистить / покрасить кузов"),
        specular = bodyGloss
    )

    // Front fenders flanking open engine bay
    val fenderW = 0.22f
    val fenderZ = bayFrontZ + bayLen * 0.5f
    for (side in floatArrayOf(-1f, 1f)) {
        addWorldBox(
            quads, null, cam,
            centerX + side * (wid * 0.5f - fenderW * 0.5f), bodyY, fenderZ,
            fenderW, bh, bayLen,
            color = bodyCol, textureBrush = rustBrush, textureAlpha = 0.65f,
            outlineColor = ink, specular = bodyGloss
        )
    }
    // Front grille
    addWorldBox(quads, null, cam, centerX, bodyY - 0.03f, centerZ + len * 0.5f - 0.06f, wid - fenderW * 1.5f, bh * 0.84f, 0.12f, Color(0xFF283040).copy(alpha = extAlpha), outlineColor = ink)

    // Cabin roof + windshield
    val cabY = carBaseY + bh + cabH * 0.48f
    addWorldBox(
        quads, hits, cam,
        centerX, cabY, centerZ + cabZOff,
        wid * 0.86f, cabH, cabLen,
        color = bodyCol, textureBrush = rustBrush, textureAlpha = 0.45f,
        outlineColor = ink, outlineW = 2.5f,
        target = FocusedTarget.CarPart(PartType.BODY_RUST_PANELS, "Кузов и крыша", "Обработать кузов"),
        specular = bodyGloss
    )
    val winPart = partMap[PartType.WINDSHIELD_TRIM]
    if (winPart?.installed != false) {
        val glassCol = (if (tuning.hasTintedGlass) Color(0xFF151A26) else Color(0xFF8BD8F2)).copy(alpha = if (isXray) 0.18f else 0.90f)
        addWorldBox(
            quads, hits, cam,
            centerX, cabY, centerZ + cabZOff + cabLen * 0.51f,
            wid * 0.76f, cabH * 0.68f, 0.05f,
            color = glassCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.WINDSHIELD_TRIM, "Лобовое стекло", "Снять / заменить"),
            specular = true
        )
    }

    // Racing stripes & Spoiler
    if (tuning.hasRacingStripes && !isXray) {
        for (sx in floatArrayOf(-0.18f, 0.18f)) {
            addWorldBox(quads, null, cam, centerX + sx, carBaseY + bh + cabH + 0.01f, centerZ + cabZOff, 0.13f, 0.02f, cabLen * 0.82f, Color(tuning.stripeHex), outlineColor = null)
        }
    }
    if (tuning.hasSpoiler) {
        val spZ = centerZ - len * 0.44f
        val spY = carBaseY + bh + 0.24f
        addWorldBox(quads, null, cam, centerX, spY, spZ, wid * 0.92f, 0.07f, 0.24f, Color(0xFF1E2430).copy(alpha = extAlpha), outlineColor = ink)
    }

    // Animated Hinged Hood (Aim & click to open/close!)
    val hoodRad = hoodAngleDeg * (PI.toFloat() / 180f)
    val hLen = bayLen * 0.95f
    val hoodMidY = carBaseY + bh + 0.04f + sin(hoodRad) * (hLen * 0.5f)
    val hoodMidZ = bayFrontZ + cos(hoodRad) * (hLen * 0.5f)
    addWorldBox(
        quads, hits, cam,
        centerX, hoodMidY, hoodMidZ,
        wid - fenderW * 1.35f, 0.07f, if (hoodAngleDeg > 25f) hLen * 0.35f else hLen,
        color = bodyCol, textureBrush = rustBrush, textureAlpha = 0.6f,
        outlineColor = ink, outlineW = 2.4f,
        target = FocusedTarget.HoodLatch,
        specular = bodyGloss
    )

    // Bumper & Headlights
    val bumperPart = partMap[PartType.FRONT_BUMPER]
    if (bumperPart?.installed != false) {
        val bCol = (if ((bumperPart?.condition ?: 100) < 60) Color(0xFF7B5747) else Color(0xFFDCE3EE)).copy(alpha = extAlpha)
        addWorldBox(
            quads, hits, cam,
            centerX, carBaseY + 0.13f, centerZ + len * 0.5f + 0.09f,
            wid * 1.04f, 0.20f, 0.17f,
            color = bCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.FRONT_BUMPER, "Передний бампер", "Открутить / заменить")
        )
    }
    val hlPart = partMap[PartType.HEADLIGHTS]
    if (hlPart?.installed != false) {
        val hlCol = when {
            tuning.hasXenonLights -> Color(0xFFADF4FF)
            (hlPart?.condition ?: 100) < 60 -> Color(0xFFA89A68)
            else -> Color(0xFFFFEE88)
        }.copy(alpha = extAlpha)
        for (side in floatArrayOf(-1f, 1f)) {
            addWorldBox(
                quads, hits, cam,
                centerX + side * (wid * 0.34f), bodyY + 0.05f, centerZ + len * 0.5f + 0.02f,
                0.28f, 0.24f, 0.08f,
                color = hlCol, outlineColor = ink,
                target = FocusedTarget.CarPart(PartType.HEADLIGHTS, "Фары", "Открутить / заменить"),
                specular = state.engineRunning
            )
        }
    }

    // UNDERBODY: Rotted Floor Pan with VISIBLE DARK HOLES, Side Sills, Exhaust, Suspension, Brakes, Wheels!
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
        textureBrush = if ((floorPart?.workStage ?: 0) == 0) tex.rustOverlayBrush else tex.diamondPlateBrush,
        textureAlpha = 0.55f,
        outlineColor = ink,
        target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Днище кузова", "Вварить латки / антикор")
    )
    if ((floorPart?.workStage ?: 0) == 0 && floorHoles > 0.25f) {
        val holeCol = Color(0xFF0A0C12)
        val rustRim = Color(0xFFD94A1E)
        addWorldBox(quads, hits, cam, centerX - 0.26f, carBaseY - 0.07f, centerZ + 0.12f, 0.38f, 0.02f, 0.48f, holeCol, outlineColor = rustRim, outlineW = 3f, target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Дыра в днище!", "Взять сварку и заварить!"))
        addWorldBox(quads, hits, cam, centerX + 0.28f, carBaseY - 0.07f, centerZ - 0.45f, 0.36f, 0.02f, 0.52f, holeCol, outlineColor = rustRim, outlineW = 3f, target = FocusedTarget.CarPart(PartType.FLOOR_PAN, "Дыра в днище!", "Взять сварку и заварить!"))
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
            0.14f, 0.14f, len * 0.54f,
            color = sillsCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.SIDE_SILLS, "Пороги", "Переварить пороги")
        )
    }
    val exPart = partMap[PartType.EXHAUST_SYSTEM]
    if (exPart?.installed != false) {
        val exCol = if (tuning.hasSportExhaust) Color(0xFFE0ECFA) else Color(0xFF8B624E)
        addWorldBox(
            quads, hits, cam,
            centerX + 0.34f, carBaseY - 0.11f, centerZ - 0.45f,
            if (tuning.hasSportExhaust) 0.15f else 0.10f, 0.10f, len * 0.68f,
            color = exCol, outlineColor = ink,
            target = FocusedTarget.CarPart(PartType.EXHAUST_SYSTEM, "Глушитель", "Открутить / заменить")
        )
    }

    // 4 Wheels + Brakes + Coil Springs
    val wheelPart = partMap[PartType.WHEELS_TIRES]
    val brakePart = partMap[PartType.BRAKE_DISCS]
    val suspPart = partMap[PartType.SUSPENSION_SPRINGS]
    val wheelZ = floatArrayOf(centerZ + len * 0.32f, centerZ - len * 0.31f)
    val wheelXOff = wid * 0.50f + 0.05f
    val wheelY = 0.35f + liftHeight
    val rimColor = when (tuning.wheelStyle) {
        WheelStyle.STOCK -> Color(0xFFC4CCD8)
        WheelStyle.ALLOY_SPORT -> Color(0xFFEFF6FF)
        WheelStyle.GOLD_MESH -> Color(0xFFFFC233)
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
                val tw = if (tuning.wheelStyle == WheelStyle.DEEP_DISH) 0.31f else 0.23f
                addWorldBox(quads, hits, cam, centerX + side * wheelXOff, wheelY, wz, tw, 0.66f, 0.66f, Color(0xFF21252E).copy(alpha = extAlpha), outlineColor = ink, target = FocusedTarget.CarPart(PartType.WHEELS_TIRES, "Колёса", "Открутить / заменить"))
                addWorldBox(quads, null, cam, centerX + side * (wheelXOff + 0.02f * side), wheelY, wz, tw + 0.02f, 0.40f, 0.40f, rimColor.copy(alpha = extAlpha), outlineColor = ink, specular = true)
            }
        }
    }

    // ===== 4-LAYER DEEP 3D ENGINE BAY (ALWAYS VISIBLE WHEN HOOD OPEN OR X-RAY SCANNER!) =====
    if (hoodAngleDeg > 4f || isXray || car.liftRaised) {
        val engY = carBaseY + 0.24f
        val engZ = bayFrontZ + bayLen * 0.48f

        addWorldBox(quads, null, cam, centerX, engY - 0.06f, engZ, 0.48f, 0.26f, 0.78f, Color(0xFF475061), textureBrush = tex.carbonEngineBrush, textureAlpha = 0.5f, outlineColor = ink)

        addEnginePart3D(quads, hits, cam, PartType.CRANKSHAFT_BEARINGS, centerX, engY - 0.15f, engZ, 0.18f, 0.14f, 0.72f, Color(0xFFD0DAEB), state, partMap)
        val pZ = floatArrayOf(-0.24f, -0.08f, 0.08f, 0.24f)
        val pOff = floatArrayOf(0f, PI.toFloat(), PI.toFloat(), 0f)
        for (i in 0..3) {
            val stroke = sin(crankPhase + pOff[i]) * 0.06f
            addEnginePart3D(quads, hits, cam, PartType.PISTONS_RINGS, centerX, engY + 0.05f + stroke, engZ + pZ[i], 0.13f, 0.13f, 0.13f, Color(0xFFEAF2FF), state, partMap)
        }
        addEnginePart3D(quads, hits, cam, PartType.HEAD_GASKET, centerX, engY + 0.13f, engZ, 0.46f, 0.036f, 0.74f, Color(0xFF2CE8B3), state, partMap, brokenCol = Color(0xFFFF3855))
        addEnginePart3D(quads, hits, cam, PartType.CYLINDER_HEAD, centerX, engY + 0.22f, engZ, 0.46f, 0.14f, 0.74f, Color(0xFFC2CDE0), state, partMap)
        addEnginePart3D(quads, hits, cam, PartType.CAMSHAFT, centerX, engY + 0.31f, engZ, 0.12f, 0.10f, 0.68f, Color(0xFFF0BE4A), state, partMap)
        addEnginePart3D(quads, hits, cam, PartType.VALVE_COVER, centerX, engY + 0.37f, engZ, 0.42f, 0.11f, 0.70f, Color(0xFFE84858), state, partMap)
        for (i in 0..3) {
            addEnginePart3D(quads, hits, cam, PartType.SPARK_PLUGS, centerX + 0.28f, engY + 0.34f, engZ - 0.22f + i * 0.15f, 0.06f, 0.15f, 0.06f, Color.White, state, partMap, brokenCol = Color(0xFF7B5742))
        }
        addEnginePart3D(quads, hits, cam, PartType.RADIATOR, centerX, engY + 0.11f, centerZ + len * 0.5f - 0.22f, 0.94f, 0.40f, 0.11f, Color(0xFF45ADEF), state, partMap)
        addEnginePart3D(quads, hits, cam, PartType.BATTERY, centerX - 0.46f, engY + 0.16f, engZ + 0.14f, 0.28f, 0.24f, 0.24f, Color(0xFF283142), state, partMap)
        addEnginePart3D(quads, hits, cam, PartType.ALTERNATOR, centerX + 0.37f, engY + 0.15f, engZ + 0.24f, 0.20f, 0.20f, 0.20f, Color(0xFFC9D5E6), state, partMap)
        addEnginePart3D(quads, hits, cam, PartType.DRIVE_BELT, centerX + 0.16f, engY + 0.18f, engZ + 0.40f, 0.42f, 0.22f, 0.05f, Color(0xFF252A34), state, partMap, brokenCol = Color(0xFF9E5A2E))
        addEnginePart3D(quads, hits, cam, PartType.STARTER, centerX - 0.35f, engY + 0.02f, engZ - 0.14f, 0.16f, 0.16f, 0.28f, Color(0xFF93A2B8), state, partMap)
        if (tuning.hasTurboKit) {
            addWorldBox(quads, null, cam, centerX - 0.32f, engY + 0.32f, engZ - 0.10f, 0.24f, 0.24f, 0.22f, Color(0xFFA66BFF), outlineColor = ink, specular = true)
        }
    }
}

private fun addEnginePart3D(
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
        outlineColor = if (sel || xrayDefect) Color(0xFFFFD15C) else Color(0xFF141822),
        outlineW = if (sel || xrayDefect) 3.2f else 2.0f,
        target = FocusedTarget.CarPart(type, type.displayName, "Слой ${type.layer} • ${part.condition}%"),
        isXrayOverlay = xrayDefect,
        specular = !broken
    )
}

/**
 * Bay #2: Customer car that physically drives into Grandpa's garage + 3D Neighbor NPC waving beside it!
 */
private fun buildCustomerCarAndNpc3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    tex: CartoonTexturePack,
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

    // Customer 3D Car Body
    addWorldBox(quads, hits, cam, centerX, 0.68f, centerZ, 1.62f, 0.58f, 3.55f, bodyCol, outlineColor = ink, outlineW = 2.5f, target = target, specular = true)
    addWorldBox(quads, null, cam, centerX, 1.24f, centerZ - 0.15f, 1.40f, 0.52f, 1.75f, bodyCol, outlineColor = ink, outlineW = 2.4f, specular = true)
    addWorldBox(quads, null, cam, centerX, 1.24f, centerZ + 0.74f, 1.24f, 0.36f, 0.05f, Color(0xFF8BD8F2), outlineColor = ink, specular = true)
    // 4 Wheels
    for (wz in floatArrayOf(centerZ + 1.1f, centerZ - 1.05f)) {
        for (side in floatArrayOf(-0.84f, 0.84f)) {
            addWorldBox(quads, null, cam, centerX + side, 0.34f, wz, 0.22f, 0.62f, 0.62f, Color(0xFF21252E), outlineColor = ink)
            addWorldBox(quads, null, cam, centerX + side * 1.02f, 0.34f, wz, 0.24f, 0.36f, 0.36f, Color(0xFFD2DCE8), outlineColor = ink)
        }
    }

    // Glowing Pulsing 3D Work Hotspot right on the broken part of the Neighbor's Car!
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

        // 3D Animated Neighbor Standing Next to Their Car Facing You!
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

/**
 * Stylized First-Person Cartoon Tool rendered in the player's bottom-right hand!
 */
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
                // Chunky shiny orange-steel cartoon wrench!
                drawRoundRect(
                    color = Color(0xFFDCE4F0),
                    topLeft = Offset(baseX - 18f, baseY - 120f),
                    size = Size(36f, 165f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
                drawRoundRect(
                    color = ink,
                    topLeft = Offset(baseX - 18f, baseY - 120f),
                    size = Size(36f, 165f),
                    cornerRadius = CornerRadius(14f, 14f),
                    style = Stroke(4.5f)
                )
                // Wrench jaw head
                drawCircle(color = Color(0xFFFFB020), radius = 38f, center = Offset(baseX, baseY - 124f))
                drawCircle(color = ink, radius = 38f, center = Offset(baseX, baseY - 124f), style = Stroke(4.5f))
                drawCircle(color = Color(0xFF1D2433), radius = 16f, center = Offset(baseX, baseY - 134f))
            }
            EquippedTool.GRINDER -> {
                // Spinning cartoon Angle Grinder!
                drawRoundRect(color = Color(0xFFFF6D24), topLeft = Offset(baseX - 24f, baseY - 90f), size = Size(48f, 130f), cornerRadius = CornerRadius(16f, 16f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 24f, baseY - 90f), size = Size(48f, 130f), cornerRadius = CornerRadius(16f, 16f), style = Stroke(4.5f))
                drawCircle(color = Color(0xFFB5C2D4), radius = 46f, center = Offset(baseX - 16f, baseY - 106f))
                drawCircle(color = ink, radius = 46f, center = Offset(baseX - 16f, baseY - 106f), style = Stroke(4.5f))
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFFFFD15C), radius = 18f, center = Offset(baseX - 42f, baseY - 132f))
                }
            }
            EquippedTool.WELDER -> {
                // Welding Torch with bright cyan electric arc!
                drawRoundRect(color = Color(0xFF2E384B), topLeft = Offset(baseX - 18f, baseY - 85f), size = Size(36f, 125f), cornerRadius = CornerRadius(12f, 12f))
                drawLine(color = Color(0xFFE07634), start = Offset(baseX, baseY - 85f), end = Offset(baseX - 36f, baseY - 148f), strokeWidth = 14f, cap = StrokeCap.Round)
                if (swing > 0.05f) {
                    drawCircle(color = Color(0xFF66E5FF).copy(alpha = 0.85f), radius = 34f, center = Offset(baseX - 40f, baseY - 156f))
                    drawCircle(color = Color.White, radius = 16f, center = Offset(baseX - 40f, baseY - 156f))
                }
            }
            EquippedTool.SPRAY_POLISH -> {
                // Violet Cartoon Spray Gun!
                drawRoundRect(color = Color(0xFFA66BFF), topLeft = Offset(baseX - 24f, baseY - 105f), size = Size(54f, 62f), cornerRadius = CornerRadius(14f, 14f))
                drawRoundRect(color = ink, topLeft = Offset(baseX - 24f, baseY - 105f), size = Size(54f, 62f), cornerRadius = CornerRadius(14f, 14f), style = Stroke(4.5f))
                drawRoundRect(color = Color(0xFFEAF0F8), topLeft = Offset(baseX - 16f, baseY - 45f), size = Size(34f, 75f), cornerRadius = CornerRadius(10f, 10f))
            }
            EquippedTool.SCANNER -> {
                // Glowing Grandpa's Emerald Moonshine Bottle Sprayer!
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
