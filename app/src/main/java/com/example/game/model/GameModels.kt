package com.example.game.model

enum class EquippedTool(
    val label: String,
    val shortHint: String,
    val accentHex: Long
) {
    HANDS("Руки", "Открыть / Осмотр", 0xFFFFF8ED),
    WRENCH("Гайковёрт", "Крутить болты и свечи", 0xFFFFB020),
    GRINDER("Болгарка", "Срезать ржавчину", 0xFFFF7A33),
    WELDER("Сварка", "Варить днище и глушак", 0xFF47C8FF),
    SPRAY_POLISH("Краска/Полир", "Красить и полировать", 0xFFA66BFF),
    SCANNER("Первач-сканер", "Рентген поломок паром", 0xFF2CE8B3)
}

enum class CarZone(val label: String) {
    BODY("Кузов"),
    UNDERBODY("Днище"),
    ENGINE("Мотор"),
    TUNING("Тюнинг")
}

enum class PaintFinish(val label: String, val specBoost: Float, val price: Int) {
    MATTE("Матовый", 0.15f, 3500),
    GLOSS("Глянец", 0.65f, 5000),
    METALLIC("Металлик", 0.90f, 8500),
    CHAMELEON("Перламутр", 1.15f, 14000)
}

enum class WheelStyle(val label: String, val price: Int, val valueBonus: Int) {
    STOCK("Штампы", 0, 0),
    ALLOY_SPORT("Литьё 5-луч", 8500, 15000),
    GOLD_MESH("Золото BBS", 14500, 26000),
    DEEP_DISH("Разварки", 11000, 21000)
}

enum class StanceStyle(val label: String, val heightOffset: Float, val price: Int, val valueBonus: Int) {
    STOCK("Сток", 0f, 0, 0),
    LOW_BPAN("Занижение", -0.14f, 6500, 14000),
    LIFTED_OFFROAD("Лифт 4x4", 0.16f, 7500, 15000)
}

enum class PartType(
    val displayName: String,
    val zone: CarZone,
    val layer: Int,
    val maxBolts: Int,
    val newPrice: Int,
    val usedPrice: Int,
    val isWorkSurface: Boolean = false, // true for rust bodywork / floor welding stages
    val blockedBy: List<String> = emptyList(),
    val faultSymptom: String
) {
    // BODY ZONE
    BODY_RUST_PANELS(
        displayName = "Кузов и ЛКП",
        zone = CarZone.BODY,
        layer = 0,
        maxBolts = 0,
        newPrice = 6500,
        usedPrice = 3200,
        isWorkSurface = true,
        faultSymptom = "Сплошные рыжики и облезлый лак"
    ),
    FRONT_BUMPER(
        displayName = "Передний бампер",
        zone = CarZone.BODY,
        layer = 0,
        maxBolts = 2,
        newPrice = 4200,
        usedPrice = 1900,
        faultSymptom = "Мятый и держится на стяжках"
    ),
    HEADLIGHTS(
        displayName = "Оптика и фары",
        zone = CarZone.BODY,
        layer = 0,
        maxBolts = 2,
        newPrice = 3800,
        usedPrice = 1700,
        faultSymptom = "Мутные стёкла и трещина"
    ),
    WINDSHIELD_TRIM(
        displayName = "Лобовое и хром",
        zone = CarZone.BODY,
        layer = 0,
        maxBolts = 2,
        newPrice = 4600,
        usedPrice = 2100,
        faultSymptom = "Паутина трещин на стекле"
    ),

    // UNDERBODY & SUSPENSION ZONE (accessible when lifted)
    FLOOR_PAN(
        displayName = "Днище кузова",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 0,
        newPrice = 8200,
        usedPrice = 4100,
        isWorkSurface = true,
        faultSymptom = "Сквозные дыры — асфальт видно!"
    ),
    SIDE_SILLS(
        displayName = "Пороги (лев/прав)",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 0,
        newPrice = 5400,
        usedPrice = 2600,
        isWorkSurface = true,
        faultSymptom = "Труха вместо порогов, домкрат проваливается"
    ),
    EXHAUST_SYSTEM(
        displayName = "Глушитель и трасса",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 3,
        newPrice = 4900,
        usedPrice = 2200,
        faultSymptom = "Сечёт и рычит как трактор"
    ),
    SUSPENSION_SPRINGS(
        displayName = "Стойки и пружины",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 4,
        newPrice = 6400,
        usedPrice = 2900,
        faultSymptom = "Просевшие пружины, стук на кочках"
    ),
    BRAKE_DISCS(
        displayName = "Тормоза и диски",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 4,
        newPrice = 5200,
        usedPrice = 2400,
        faultSymptom = "Ржавые диски, скрежет при торможении"
    ),
    WHEELS_TIRES(
        displayName = "Колёса и резина",
        zone = CarZone.UNDERBODY,
        layer = 0,
        maxBolts = 4,
        newPrice = 7600,
        usedPrice = 3400,
        faultSymptom = "Лысая резина и кривые штампы"
    ),

    // ENGINE LAYER 0 — Top accessories
    BATTERY(
        displayName = "Аккумулятор",
        zone = CarZone.ENGINE,
        layer = 0,
        maxBolts = 2,
        newPrice = 4500,
        usedPrice = 2000,
        faultSymptom = "Вяло крутит стартер, почти сел"
    ),
    RADIATOR(
        displayName = "Радиатор",
        zone = CarZone.ENGINE,
        layer = 0,
        maxBolts = 3,
        newPrice = 5800,
        usedPrice = 2600,
        faultSymptom = "Подтекает тосол, мотор греется"
    ),
    ALTERNATOR(
        displayName = "Генератор",
        zone = CarZone.ENGINE,
        layer = 0,
        maxBolts = 3,
        newPrice = 6200,
        usedPrice = 2800,
        faultSymptom = "Воет подшипник на оборотах"
    ),
    DRIVE_BELT(
        displayName = "Ремень ГРМ/привода",
        zone = CarZone.ENGINE,
        layer = 0,
        maxBolts = 1,
        newPrice = 2100,
        usedPrice = 950,
        faultSymptom = "Противный визг и свист при газе"
    ),
    STARTER(
        displayName = "Стартер",
        zone = CarZone.ENGINE,
        layer = 0,
        maxBolts = 2,
        newPrice = 4800,
        usedPrice = 2100,
        faultSymptom = "Щёлкает втягивающее, плохо схватывает"
    ),

    // ENGINE LAYER 1 — Ignition & Top Cover
    SPARK_PLUGS(
        displayName = "Свечи зажигания (4×)",
        zone = CarZone.ENGINE,
        layer = 1,
        maxBolts = 4,
        newPrice = 2400,
        usedPrice = 1100,
        faultSymptom = "Мотор троит, пропуски вспышек"
    ),
    VALVE_COVER(
        displayName = "Клапанная крышка",
        zone = CarZone.ENGINE,
        layer = 1,
        maxBolts = 4,
        newPrice = 3400,
        usedPrice = 1500,
        faultSymptom = "Сопливит масло из-под крышки"
    ),

    // ENGINE LAYER 2 — Valvetrain & Cylinder Head
    CAMSHAFT(
        displayName = "Распредвал и клапаны",
        zone = CarZone.ENGINE,
        layer = 2,
        maxBolts = 4,
        newPrice = 7900,
        usedPrice = 3600,
        blockedBy = listOf("VALVE_COVER", "DRIVE_BELT"),
        faultSymptom = "Частый металлический цокот сверху"
    ),
    CYLINDER_HEAD(
        displayName = "Головка блока (ГБЦ)",
        zone = CarZone.ENGINE,
        layer = 2,
        maxBolts = 6,
        newPrice = 11800,
        usedPrice = 5400,
        blockedBy = listOf("VALVE_COVER", "CAMSHAFT", "SPARK_PLUGS"),
        faultSymptom = "Поведена плоскость, потеря компрессии"
    ),

    // ENGINE LAYER 3 — Deep Engine Core (Gasket, Pistons, Crankshaft!)
    HEAD_GASKET(
        displayName = "Прокладка ГБЦ",
        zone = CarZone.ENGINE,
        layer = 3,
        maxBolts = 0,
        newPrice = 2900,
        usedPrice = 1400,
        blockedBy = listOf("CYLINDER_HEAD"),
        faultSymptom = "Пробита! Шипит и булькает компрессия"
    ),
    PISTONS_RINGS(
        displayName = "Поршни и кольца (1–4)",
        zone = CarZone.ENGINE,
        layer = 3,
        maxBolts = 4,
        newPrice = 13500,
        usedPrice = 6200,
        blockedBy = listOf("CYLINDER_HEAD", "HEAD_GASKET"),
        faultSymptom = "Звонкий стук поршня, жрёт масло!"
    ),
    CRANKSHAFT_BEARINGS(
        displayName = "Вкладыши и коленвал",
        zone = CarZone.ENGINE,
        layer = 3,
        maxBolts = 6,
        newPrice = 15200,
        usedPrice = 7100,
        blockedBy = listOf("PISTONS_RINGS"),
        faultSymptom = "Глухой стук снизу блока при газе"
    )
}

enum class BodyStyle(val shapeLabel: String) {
    REAR_BOX_PYRIK("Заднемоторное купе"),
    MICRO_HATCH("Микро-хэтчбек"),
    CLASSIC_SEDAN("Классический седан"),
    WEDGE_HATCH("Хэтчбек «Зубило»"),
    CARGO_VAN_KABLUK("Фургон «Каблук»"),
    LIFTED_SUV("Внедорожник 4×4"),
    BREAD_VAN_BUHANKA("Микроавтобус «Буханка»"),
    LONG_VOLGA("Представительский седан"),
    PICKUP_TRUCK("Пикап с кузовом"),
    EURO_HATCH("Евро-хэтч GTI"),
    SPORT_SEDAN_E34("Спорт-седан 90-х"),
    JDM_COUPE("JDM Купе-седан"),
    MODERN_LIFTBACK("Лифтбек"),
    LUXURY_G_WAGON("Рамный Гелик")
}

data class CarModelSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val tier: Int,
    val requiredRep: Int,
    val bodyStyle: BodyStyle,
    val defaultYearRange: IntRange,
    val baseBuyPrice: Int,
    val baseRestoredValue: Int,
    val defaultBodyColorHex: Long,
    val engineSpec: String = "1.5 Карб",
    val horsepower: Int = 72,
    val driveType: String = "Задний"
)

data class PartState(
    val typeName: String,
    val condition: Int,        // 0..100
    val installed: Boolean = true,
    val boltsTightened: Int = 0,
    val isUsedPart: Boolean = false,
    val diagnosed: Boolean = false,
    val workStage: Int = 0     // 0=Rotten/Rusty, 1=Ground/Welded, 2=Primed/Anticor, 3=Painted/Glossy
) {
    val partType: PartType
        get() = PartType.entries.firstOrNull { it.name == typeName } ?: PartType.BATTERY

    val isBroken: Boolean
        get() = condition < 65 || !installed || (partType.maxBolts > 0 && boltsTightened < partType.maxBolts)
}

data class TuningConfig(
    val paintHex: Long = 0xFF2EA7B8,
    val paintName: String = "Родной цвет",
    val paintFinishName: String = PaintFinish.GLOSS.name,
    val hasRacingStripes: Boolean = false,
    val stripeHex: Long = 0xFFFFF8ED,
    val wheelStyleName: String = WheelStyle.STOCK.name,
    val stanceName: String = StanceStyle.STOCK.name,
    val hasSpoiler: Boolean = false,
    val hasTintedGlass: Boolean = false,
    val hasXenonLights: Boolean = false,
    val hasSportExhaust: Boolean = false,
    val hasTurboKit: Boolean = false
) {
    val paintFinish: PaintFinish
        get() = PaintFinish.entries.firstOrNull { it.name == paintFinishName } ?: PaintFinish.GLOSS
    val wheelStyle: WheelStyle
        get() = WheelStyle.entries.firstOrNull { it.name == wheelStyleName } ?: WheelStyle.STOCK
    val stance: StanceStyle
        get() = StanceStyle.entries.firstOrNull { it.name == stanceName } ?: StanceStyle.STOCK

    fun totalTuningValueBonus(): Int {
        var bonus = 0
        if (paintFinish != PaintFinish.GLOSS) bonus += (paintFinish.price * 1.6f).toInt()
        if (hasRacingStripes) bonus += 7500
        bonus += wheelStyle.valueBonus
        bonus += stance.valueBonus
        if (hasSpoiler) bonus += 11000
        if (hasTintedGlass) bonus += 6500
        if (hasXenonLights) bonus += 9000
        if (hasSportExhaust) bonus += 15500
        if (hasTurboKit) bonus += 32000
        return bonus
    }
}

data class CarProject(
    val id: String,
    val specId: String,
    val year: Int,
    val mileageKm: Int,
    val purchasePrice: Int,
    val partsSpent: Int = 0,
    val hoodOpen: Boolean = false,
    val liftRaised: Boolean = false,
    val toastedWithGrandpa: Boolean = false,
    val trashLevel: Int = 2, // 1=rough, 2=rusty wreck, 3=total trash without floor
    val parts: List<PartState>,
    val tuning: TuningConfig
) {
    val restorationPercent: Int
        get() {
            if (parts.isEmpty()) return 0
            val sum = parts.sumOf { part ->
                val installedFactor = if (part.installed) 1.0 else 0.0
                val boltFactor = if (part.partType.maxBolts == 0) 1.0
                else (part.boltsTightened.toDouble() / part.partType.maxBolts.toDouble()).coerceIn(0.0, 1.0)
                part.condition * installedFactor * (0.4 + 0.6 * boltFactor)
            }
            return (sum / parts.size).toInt().coerceIn(0, 100)
        }

    val engineHealthPercent: Int
        get() {
            val engineParts = parts.filter { it.partType.zone == CarZone.ENGINE }
            if (engineParts.isEmpty()) return 100
            return engineParts.map { if (it.installed) it.condition else 0 }.average().toInt()
        }

    val rustLevel: Float
        get() {
            val body = parts.firstOrNull { it.partType == PartType.BODY_RUST_PANELS } ?: return 0f
            return (1f - body.condition / 100f).coerceIn(0f, 1f)
        }

    val floorHoleLevel: Float
        get() {
            val floor = parts.firstOrNull { it.partType == PartType.FLOOR_PAN } ?: return 0f
            return (1f - floor.condition / 100f).coerceIn(0f, 1f)
        }

    val canStartEngine: Boolean
        get() {
            val essential = setOf(
                PartType.BATTERY, PartType.STARTER, PartType.SPARK_PLUGS,
                PartType.VALVE_COVER, PartType.CAMSHAFT, PartType.CYLINDER_HEAD,
                PartType.HEAD_GASKET, PartType.PISTONS_RINGS, PartType.CRANKSHAFT_BEARINGS
            )
            return parts.filter { it.partType in essential }.all { it.installed }
        }

    val isReadyForToast: Boolean
        get() = canStartEngine && restorationPercent >= 78
}

data class MarketListing(
    val id: String,
    val specId: String,
    val carName: String,
    val tier: Int,
    val year: Int,
    val mileageKm: Int,
    val sellerName: String,
    val sellerCity: String,
    val description: String,
    val askingPrice: Int,
    val currentOfferPrice: Int,
    val minPrice: Int,
    val patience: Int, // 0..100
    val trashLevel: Int,
    val bodyColorHex: Long,
    val rustPercent: Int,
    val floorHoles: Boolean,
    val hiddenFaultCount: Int,
    val sellerLastReply: String = "Алё, слушаю! Тачка огонь, бери пока не забрали!",
    val bodyStyleName: String = BodyStyle.CLASSIC_SEDAN.name,
    val engineSpec: String = "1.5 Карб",
    val horsepower: Int = 72,
    val driveType: String = "Задний",
    val estimatedRestoredValue: Int = 110000,
    val photoSceneId: Int = 0, // 0=Garages, 1=Apple Orchard, 2=Industrial Zone, 3=Snowy Yard
    val licensePlate: String = "А777АА 77",
    val historyBadges: List<String> = emptyList()
) {
    val bodyStyle: BodyStyle
        get() = BodyStyle.entries.firstOrNull { it.name == bodyStyleName } ?: BodyStyle.CLASSIC_SEDAN
}

enum class GarageHazardType(
    val title: String,
    val shortAlert: String,
    val fixButtonText: String,
    val rewardRubles: Int,
    val accentHex: Long
) {
    POWER_OUTAGE(
        title = "Выбило пробки в гараже!",
        shortAlert = "Свет моргает и падает напряжение! Щёлкни автомат в щитке!",
        fixButtonText = "Включить щиток!",
        rewardRubles = 1800,
        accentHex = 0xFFFFB020
    ),
    OIL_SPILL(
        title = "Лужа отработки на полу!",
        shortAlert = "Скользко! Медленнее ходьба — убери масло с бетона!",
        fixButtonText = "Засыпать опилками!",
        rewardRubles = 1400,
        accentHex = 0xFFFF7A33
    ),
    STILL_OVERPRESSURE(
        title = "Перегрев медного аппарата!",
        shortAlert = "Аппарат Деда свистит! Срочно страви пар ради двойной партии!",
        fixButtonText = "Стравить клапан (2× пар)!",
        rewardRubles = 2600,
        accentHex = 0xFF2CE8B3
    ),
    SCANNER_STATIC(
        title = "Радиопомехи в сети!",
        shortAlert = "Сильные помехи сбивают первач-сканер и осциллограф!",
        fixButtonText = "Настроить фильтр!",
        rewardRubles = 1600,
        accentHex = 0xFFA66BFF
    ),
    SEIZED_BOLT(
        title = "Прикипевший ржавый болт!",
        shortAlert = "Гайка намертво закисла — залей WD-40 и сорви!",
        fixButtonText = "Пшикнуть WD-40!",
        rewardRubles = 1200,
        accentHex = 0xFFFF4F63
    )
}

data class ActiveGarageHazard(
    val id: String,
    val type: GarageHazardType,
    val severity: Float = 1f,
    val remainingClicks: Int = 3,
    val maxClicks: Int = 3
)

enum class RepairMiniGameMode {
    TORQUE_WRENCH,   // Timing ring: hit sweet spot to unscrew fast, risk seized bolt interference!
    WELD_OR_GRIND,   // Hold/Pulse precision heat bar: weld floor/grind rust without overheating!
    ENGINE_TUNER     // Acoustic pitch resonance tuner: align wave to green for +12% engine tuning bonus!
}

data class ActiveRepairMiniGame(
    val id: Long,
    val mode: RepairMiniGameMode,
    val partType: PartType,
    val title: String,
    val subtitle: String,
    val requiredHits: Int = 3,
    val currentHits: Int = 0,
    val seizedBoltJam: Boolean = false // Interference during mini-game: must tap WD-40 to clear!
)

data class WorldCallout(
    val id: Long,
    val text: String,
    val worldX: Float,
    val worldY: Float,
    val worldZ: Float,
    val colorHex: Long
)

data class BuyerOffer(
    val buyerName: String,
    val buyerBadge: String,
    val initialOffer: Int,
    val currentOffer: Int,
    val maxOffer: Int,
    val patience: Int,
    val message: String
)

data class SideJob(
    val id: String,
    val title: String,
    val neighborName: String,
    val carLabel: String,
    val description: String,
    val rewardRubles: Int,
    val requiredTaps: Int,
    val actionVerb: String,
    val iconType: String,
    val accentHex: Long
)

enum class UpgradeType(
    val title: String,
    val subtitle: String,
    val baseCost: Int,
    val maxLevel: Int
) {
    WRENCH(
        title = "Пневмогайковёрт",
        subtitle = "Откручивает и затягивает болты за 1–2 нажатия",
        baseCost = 14000,
        maxLevel = 4
    ),
    MOONSHINE_STILL(
        title = "Медный аппарат Деда",
        subtitle = "Мощнее рентген-пар + доход с перегона для соседей",
        baseCost = 16000,
        maxLevel = 5
    ),
    WELDER_GRINDER(
        title = "Сварка и Болгарка PRO",
        subtitle = "Быстрее срезает ржавчину и варит дыры в днище",
        baseCost = 18000,
        maxLevel = 4
    ),
    PAINT_POLISH(
        title = "Краскопульт и Полировка",
        subtitle = "Дороже ценится покраска и блеск кузова (+бонус цены)",
        baseCost = 22000,
        maxLevel = 4
    ),
    GARAGE_LIFT(
        title = "Подъёмник и Лампы",
        subtitle = "Престиж гаража: +10% к финальной цене продажи за уровень",
        baseCost = 28000,
        maxLevel = 4
    ),
    JUNKYARD_TIES(
        title = "Свои на разборке",
        subtitle = "Скидка 10% за уровень на новые и б/у запчасти",
        baseCost = 15000,
        maxLevel = 4
    )
}

enum class GrandpaMood {
    HAPPY,
    SHOCKED,
    SCANNER,
    TOAST
}

data class GrandpaDialogue(
    val mood: GrandpaMood = GrandpaMood.HAPPY,
    val text: String = "Здарова, внучок! Заходи на Барахолку, бери первую тачку — будем конфетку лепить!",
    val hasCensorBeep: Boolean = false,
    val shakeNonce: Long = 0L
)

enum class ParticleType {
    GRIND_SPARKS,
    WELD_ARCS,
    PAINT_MIST,
    POLISH_STARS,
    VAPOR_MINT,
    BOLT_POP,
    CASH_COINS,
    CONFETTI
}

data class VisualBurst(
    val id: Long,
    val type: ParticleType,
    val label: String? = null
)

data class CareerState(
    val rubles: Int = 48000,
    val reputation: Int = 0,
    val carsRestoredCount: Int = 0,
    val wrenchLevel: Int = 1,
    val stillLevel: Int = 1,
    val welderLevel: Int = 1,
    val paintLevel: Int = 1,
    val liftLevel: Int = 1,
    val junkyardLevel: Int = 1,
    val vaporCharge: Int = 100, // 0..100
    val stillBatchProgress: Int = 45, // 0..100 passive brew progress
    val toastLuckBonusActive: Boolean = false,
    val activeCar: CarProject? = null,
    val empire: EmpireExtraState = EmpireExtraState()
) {
    fun levelOf(type: UpgradeType): Int = when (type) {
        UpgradeType.WRENCH -> wrenchLevel
        UpgradeType.MOONSHINE_STILL -> stillLevel
        UpgradeType.WELDER_GRINDER -> welderLevel
        UpgradeType.PAINT_POLISH -> paintLevel
        UpgradeType.GARAGE_LIFT -> liftLevel
        UpgradeType.JUNKYARD_TIES -> junkyardLevel
    }

    fun upgradeCost(type: UpgradeType): Int {
        val lvl = levelOf(type)
        return (type.baseCost * (1.0 + (lvl - 1) * 0.75)).toInt()
    }

    fun partDiscountMultiplier(): Float = (1f - (junkyardLevel - 1) * 0.10f).coerceAtLeast(0.6f)
    fun resalePrestigeMultiplier(extraEmpireBonus: Float = 0f): Float =
        1f + (liftLevel - 1) * 0.10f + (paintLevel - 1) * 0.05f +
            (if (toastLuckBonusActive) 0.10f else 0f) + extraEmpireBonus

    fun stillBatchReward(): Int {
        val hasMegaStill = empire.properties.any { GarageEquipmentType.MEGA_STILL.name in it.installedEquipment }
        val base = 3500 + stillLevel * 2800
        return if (hasMegaStill) (base * 1.65f).toInt() else base
    }
}
