package com.example.game.render3d

import androidx.compose.ui.graphics.Color
import com.example.game.data.BusinessCatalog
import com.example.game.model.ActiveDelivery
import com.example.game.model.GarageEquipmentType
import com.example.game.model.HiredWorker
import com.example.game.model.OwnedProperty
import com.example.game.model.PartDeliveryMode
import com.example.game.model.WorkerTask
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders 3D installed business equipment inside the player's current property
 * (Parts Racks, Paint Booth Light Arch, Tire Changer, Client Lounge, Dyno Rollers, Double Copper Still!).
 */
fun buildPropertyEquipment3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    tex: CartoonTexturePack,
    property: OwnedProperty,
    animTime: Float
) {
    val eq = property.installedEquipment.toSet()
    val ink = CARTOON_INK

    // 1. Warehouse Parts Racks along back-left wall!
    if (GarageEquipmentType.PARTS_RACKS.name in eq) {
        val rx = -4.5f; val rz = -4.15f
        addWorldBox(quads, null, cam, rx, 1.15f, rz, 1.9f, 2.2f, 0.58f, Color(0xFF3E5470), outlineColor = ink, outlineW = 2.2f)
        // Colorful cardboard parts boxes sitting on the shelves!
        addWorldBox(quads, null, cam, rx - 0.55f, 0.72f, rz + 0.08f, 0.45f, 0.36f, 0.42f, Color(0xFFD9A05B), outlineColor = ink)
        addWorldBox(quads, null, cam, rx + 0.10f, 0.72f, rz + 0.08f, 0.48f, 0.34f, 0.42f, Color(0xFFE66757), outlineColor = ink)
        addWorldBox(quads, null, cam, rx + 0.58f, 1.48f, rz + 0.08f, 0.44f, 0.38f, 0.42f, Color(0xFF38A3F1), outlineColor = ink)
        addWorldBox(quads, null, cam, rx - 0.35f, 1.48f, rz + 0.08f, 0.52f, 0.36f, 0.42f, Color(0xFFD9A05B), outlineColor = ink)
    }

    // 2. Glowing Paint Booth Arch over Bay #1!
    if (GarageEquipmentType.PAINT_BOOTH.name in eq) {
        addWorldBox(quads, null, cam, -3.55f, 2.1f, -2.5f, 0.18f, 3.6f, 0.18f, Color(0xFFECEFF6), outlineColor = ink)
        addWorldBox(quads, null, cam, 0.05f, 2.1f, -2.5f, 0.18f, 3.6f, 0.18f, Color(0xFFECEFF6), outlineColor = ink)
        addWorldBox(quads, null, cam, -1.75f, 3.82f, -2.5f, 3.8f, 0.22f, 0.26f, Color(0xFF7CF5FF), outlineColor = ink, specular = true)
    }

    // 3. Dyno Stand 4x4 Rollers recessed into Bay #1 floor (strictly LAYER_FLOOR_DECALS!)
    if (GarageEquipmentType.DYNO_STAND.name in eq) {
        addWorldBox(quads, null, cam, -1.75f, 0.03f, -1.55f, 2.1f, 0.05f, 0.52f, Color(0xFFE64848), texture = tex.diamondPlate, textureAlpha = 0.55f, outlineColor = ink, renderLayer = LAYER_FLOOR_DECALS)
        addWorldBox(quads, null, cam, -1.75f, 0.03f, 0.85f, 2.1f, 0.05f, 0.52f, Color(0xFFE64848), texture = tex.diamondPlate, textureAlpha = 0.55f, outlineColor = ink, renderLayer = LAYER_FLOOR_DECALS)
    }

    // 4. Tire Changer Machine near right wall!
    if (GarageEquipmentType.TIRE_CHANGER.name in eq) {
        val tx = 5.15f; val tz = -0.8f
        addWorldBox(quads, hits, cam, tx, 0.52f, tz, 0.85f, 0.96f, 0.85f, Color(0xFF2E7BD6), outlineColor = ink, target = FocusedTarget.Workbench)
        addWorldBox(quads, null, cam, tx, 1.32f, tz - 0.22f, 0.24f, 0.82f, 0.24f, Color(0xFFFFB020), outlineColor = ink)
        addWorldBox(quads, null, cam, tx - 0.06f, 1.08f, tz + 0.08f, 0.54f, 0.16f, 0.54f, Color(0xFF212630), outlineColor = ink)
    }

    // 5. Client Coffee Lounge Sofa in back-right/front-right corner!
    if (GarageEquipmentType.CLIENT_LOUNGE.name in eq) {
        val lx = 5.05f; val lz = 2.65f
        addWorldBox(quads, null, cam, lx, 0.36f, lz, 0.88f, 0.44f, 1.75f, Color(0xFFE65C4F), outlineColor = ink, specular = true)
        addWorldBox(quads, null, cam, lx + 0.32f, 0.72f, lz, 0.24f, 0.54f, 1.75f, Color(0xFFC94438), outlineColor = ink)
        addWorldBox(quads, null, cam, lx - 0.85f, 0.32f, lz, 0.52f, 0.08f, 0.92f, Color(0xFFDEB680), outlineColor = ink)
    }

    // 6. Second Twin Copper Still Column when Mega Still installed!
    if (GarageEquipmentType.MEGA_STILL.name in eq) {
        val sx = 4.90f; val sz = -3.65f
        addWorldCylinderY(quads, hits, cam, sx, 0.02f, sz, 0.42f, 1.18f, segments = 14, color = Color(0xFFE8813A), outlineColor = ink, target = FocusedTarget.MoonshineStill, specular = true)
        val glow = 0.7f + 0.3f * sin(animTime * 5f)
        addWorldCylinderY(quads, null, cam, sx, 1.20f, sz, 0.24f, 0.36f, segments = 12, color = Color(0xFF2CE8B3).copy(alpha = glow), outlineColor = ink)
    }
}

/**
 * Renders the player's Hired 3D Workers walking and working inside the current garage!
 */
fun buildHiredWorkers3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    workers: List<HiredWorker>,
    activePropertyId: String,
    animTime: Float,
    playerX: Float,
    playerZ: Float
) {
    val activeHere = workers.filter { it.assignedPropertyId == activePropertyId || workers.size <= 3 }.take(4)
    val spots = listOf(
        Pair(-3.65f, -2.55f),
        Pair(4.45f, -2.15f),
        Pair(-3.85f, 1.85f),
        Pair(1.05f, 1.75f)
    )
    activeHere.forEachIndexed { idx, w ->
        val spec = BusinessCatalog.workerById(w.workerId)
        val (bx, bz) = spots[idx % spots.size]
        val working = w.task != WorkerTask.REST
        val phase = animTime * (0.55f + idx * 0.12f)
        val wx = bx + if (working) cos(phase) * 0.65f else 0f
        val wz = bz + if (working) sin(phase * 0.8f) * 0.55f else 0f
        val yaw = (atan2((playerX - wx).toDouble(), (playerZ - wz).toDouble()) * 180.0 / PI).toFloat()

        addCartoonPerson3D(
            quads = quads,
            hits = hits,
            cam = cam,
            x = wx,
            z = wz,
            facingYawDeg = yaw,
            walkPhase = animTime * 6.2f + idx * 1.4f,
            isWalking = working,
            isGrandpa = false,
            isShocked = false,
            isCheering = false,
            shirtColor = Color(spec.role.shirtHex),
            pantsColor = Color(0xFF283448),
            capColor = Color(spec.role.capHex),
            target = FocusedTarget.HiredWorkerNpc(spec.name, "${spec.role.label} • Ур.${w.level}")
        )
    }
}

/**
 * Renders 3D Parts Delivery arriving outside the open garage gate!
 * - TRUCK_WHOLESALE -> Animated Cartoon 3D Delivery Truck (Газель-фургон) + Glowing Wooden Parts Crate!
 * - COURIER_PERSON -> Animated 3D Private Seller / Courier carrying a Parts Box + Glowing Crate!
 */
fun buildPartsDelivery3D(
    quads: MutableList<ProjectedQuad>,
    hits: MutableList<TargetHitBox>,
    cam: FpsCamera,
    tex: CartoonTexturePack,
    delivery: ActiveDelivery,
    arrivalProgress: Float, // 0f approaching -> 1f parked at gate
    animTime: Float,
    playerX: Float,
    playerZ: Float
) {
    val ink = Color(0xFF141822)
    val count = delivery.items.size
    val firstPart = delivery.items.firstOrNull()?.partType?.displayName ?: "Запчасти"
    val crateTarget = FocusedTarget.DeliveryCrate(
        title = if (count > 1) "Ящик запчастей ($count шт.)" else "Посылка: $firstPart",
        sub = "Забрать на склад (${delivery.sellerName})"
    )

    if (delivery.deliveryMode == PartDeliveryMode.TRUCK_WHOLESALE) {
        // 3D Cartoon Gazelle Delivery Truck pulling up right outside the garage entrance!
        val truckX = -6.5f + arrivalProgress * 6.8f // slides smoothly right to x = +0.3f outside gate!
        val truckZ = 7.45f

        // White Cargo Van Box with bold Orange/Blue stripes
        addWorldBox(quads, hits, cam, truckX - 0.65f, 1.48f, truckZ, 2.75f, 1.85f, 1.85f, Color(0xFFF3F6FA), outlineColor = ink, outlineW = 2.6f, target = crateTarget, specular = true)
        addWorldBox(quads, null, cam, truckX - 0.65f, 1.25f, truckZ - 0.94f, 2.55f, 0.34f, 0.04f, Color(0xFFFF6D24), outlineColor = null)
        // Bright Blue Truck Cab
        addWorldBox(quads, hits, cam, truckX + 1.32f, 1.15f, truckZ, 1.25f, 1.38f, 1.72f, Color(0xFF2882E6), outlineColor = ink, outlineW = 2.6f, target = crateTarget, specular = true)
        // Cab Windshield + Glowing Headlights
        addWorldBox(quads, null, cam, truckX + 1.96f, 1.36f, truckZ, 0.06f, 0.56f, 1.42f, Color(0xFF9CE6FF), outlineColor = ink, specular = true)
        addWorldBox(quads, null, cam, truckX + 1.96f, 0.78f, truckZ - 0.55f, 0.08f, 0.22f, 0.28f, Color(0xFFFFEE77), outlineColor = ink)
        addWorldBox(quads, null, cam, truckX + 1.96f, 0.78f, truckZ + 0.55f, 0.08f, 0.22f, 0.28f, Color(0xFFFFEE77), outlineColor = ink)
        // 4 Truck Wheels
        for (wx in floatArrayOf(truckX - 1.45f, truckX + 1.25f)) {
            for (wz in floatArrayOf(truckZ - 0.88f, truckZ + 0.88f)) {
                addWorldBox(quads, null, cam, wx, 0.38f, wz, 0.68f, 0.72f, 0.26f, Color(0xFF1F232C), outlineColor = ink)
                addWorldBox(quads, null, cam, wx, 0.38f, wz, 0.36f, 0.38f, 0.30f, Color(0xFFD0DAE6), outlineColor = ink)
            }
        }
    } else {
        // 3D Private Seller / Courier Person walking up to the gate carrying a box!
        val courierX = 5.4f - arrivalProgress * 5.0f // walks to x = +0.4f right by the open entrance!
        val courierZ = 6.1f - arrivalProgress * 1.0f // stops at z = 5.1f
        val yaw = (atan2((playerX - courierX).toDouble(), (playerZ - courierZ).toDouble()) * 180.0 / PI).toFloat()
        addCartoonPerson3D(
            quads = quads,
            hits = hits,
            cam = cam,
            x = courierX,
            z = courierZ,
            facingYawDeg = yaw,
            walkPhase = animTime * 7.2f,
            isWalking = arrivalProgress < 0.96f,
            isGrandpa = false,
            isShocked = false,
            isCheering = arrivalProgress >= 0.96f,
            shirtColor = Color(0xFF00AAFF),
            pantsColor = Color(0xFF283446),
            capColor = Color(0xFFFFB020),
            target = crateTarget
        )
    }

    // Glowing Interactive 3D Wooden Parts Crate dropped right inside the entrance once arrived!
    if (arrivalProgress > 0.72f) {
        val pulse = 0.92f + 0.14f * sin(animTime * 6.5f)
        val cx = 0.35f
        val cz = 4.65f
        addWorldBox(
            quads = quads,
            hits = hits,
            cam = cam,
            tx = cx, ty = 0.34f, tz = cz,
            sx = 0.72f * pulse, sy = 0.62f * pulse, sz = 0.72f * pulse,
            color = Color(0xFFDDA252),
            texture = tex.woodBench,
            textureAlpha = 0.68f,
            outlineColor = Color(0xFF46FF96),
            outlineW = 3.2f,
            target = crateTarget,
            specular = true
        )
        // Floating emerald pickup beacon above the crate!
        addWorldBox(
            quads = quads,
            hits = hits,
            cam = cam,
            tx = cx,
            ty = 1.05f + sin(animTime * 5f) * 0.12f,
            tz = cz,
            sx = 0.24f, sy = 0.24f, sz = 0.24f,
            color = Color(0xFF2CE8B3),
            outlineColor = Color.White,
            outlineW = 2.4f,
            target = crateTarget,
            isXrayOverlay = true
        )
    }
}
