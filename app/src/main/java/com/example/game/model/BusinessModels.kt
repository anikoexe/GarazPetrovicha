package com.example.game.model

enum class GraphicsQuality(val label: String) {
    LOW("Низкое"),
    MEDIUM("Среднее"),
    HIGH("Высокое"),
    ULTRA("Ультра")
}

data class GraphicsSettings(
    val qualityName: String = GraphicsQuality.HIGH.name,
    val texturesEnabled: Boolean = true,
    val outlinesEnabled: Boolean = true,
    val shadersEnabled: Boolean = true,
    val streetNpcEnabled: Boolean = true,
    val particlesEnabled: Boolean = true,
    val hazardsEnabled: Boolean = true,
    val miniGamesEnabled: Boolean = true,
    val fovScale: Float = 1.0f,         // 0.78f..1.22f
    val lookSensitivity: Float = 1.0f,  // 0.5f..2.0f
    val showFpsCounter: Boolean = false
) {
    val quality: GraphicsQuality
        get() = GraphicsQuality.entries.firstOrNull { it.name == qualityName } ?: GraphicsQuality.HIGH
}

enum class TutorialStep(
    val stepIndex: Int,
    val title: String,
    val instruction: String
) {
    WALK_AROUND(
        1,
        "Осмотрись в 3D-гараже",
        "Походи левым джойстиком по гаражу и покрути камеру пальцем справа."
    ),
    INSPECT_CAR(
        2,
        "Купи или осмотри машину",
        "Открой «Тачкито» чтобы купить первую ржавую тачку (или нажми на деталь в Боксе №1)."
    ),
    ORDER_PART_DELIVERY(
        3,
        "Закажи запчасть на Барахолке",
        "Открой «Запчасти», купи деталь и встреть 3D-грузовик или курьера у ворот!"
    ),
    HELP_NEIGHBOR(
        4,
        "Помоги соседу в Боксе №2",
        "Подойди к машине соседа справа и поработай инструментом за быстрые рубли."
    ),
    OPEN_EMPIRE(
        5,
        "Построй свою Автоимперию!",
        "Открой «Бизнес»: там новые гаражи, ремонт помещений, оборудование и найм работников!"
    ),
    COMPLETED(
        6,
        "Обучение пройдено!",
        "Полная свобода действий: строй автобизнес от гаража Деда до сети СТО!"
    )
}

enum class GarageEquipmentType(
    val title: String,
    val subtitle: String,
    val cost: Int,
    val incomePerMinBonus: Int,
    val resaleBonusPct: Int
) {
    LIFT_PRO(
        "Гидроподъёмник PRO",
        "Быстрый подъём + престиж сервиса",
        18000,
        900,
        5
    ),
    PAINT_BOOTH(
        "Покрасочная камера",
        "Идеальный глянец и +12% к цене машин",
        38000,
        1800,
        12
    ),
    DYNO_STAND(
        "Дино-стенд 4×4",
        "Замер мощности и VIP-тюнинг",
        54000,
        2800,
        10
    ),
    TIRE_CHANGER(
        "Шиномонтажный станок",
        "Поток клиентов на переобувку",
        24000,
        1500,
        3
    ),
    PARTS_RACKS(
        "Стеллажи склада",
        "Порядок в деталях и скидка 5% у поставщиков",
        15000,
        700,
        2
    ),
    CLIENT_LOUNGE(
        "Клиентская с кофе",
        "Покупатели охотнее соглашаются на торг!",
        29000,
        1600,
        8
    ),
    COMPRESSOR_AIR(
        "Пневмолиния и пресс",
        "Ускоряет работу мастеров и приносит доход",
        21000,
        1200,
        4
    ),
    MEGA_STILL(
        "Двойной медный аппарат",
        "Дед в восторге: двойной перегон и мощь сканера",
        32000,
        2100,
        5
    )
}

data class PropertySpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val storyChapter: Int,
    val buyPrice: Int,
    val requiredRep: Int,
    val baseIncomePerMin: Int,
    val maxEquipmentSlots: Int,
    val maxWorkers: Int,
    val renovationStepCost: Int,
    val wallColorHex: Long,
    val floorColorHex: Long,
    val accentHex: Long
)

data class OwnedProperty(
    val propertyId: String,
    val renovationStage: Int = 1, // 0=убитое, 1=база, 2=свежие стены, 3=наливной пол и LED, 4=евроремонт 100%
    val installedEquipment: List<String> = emptyList()
) {
    val renovationPercent: Int
        get() = (renovationStage * 25).coerceIn(0, 100)
}

enum class WorkerRole(
    val label: String,
    val shirtHex: Long,
    val capHex: Long
) {
    MECHANIC("Моторист", 0xFF3A86FF, 0xFF1F2A44),
    WELDER("Сварщик", 0xFFFF6D24, 0xFF4A2511),
    PAINTER("Маляр-колорист", 0xFFA66BFF, 0xFF382066),
    DIAGNOSTIC("Диагност", 0xFF2CE8B3, 0xFF15473E),
    TRADER("Менеджер продаж", 0xFFFFB020, 0xFF523508),
    APPRENTICE("Ученик-помощник", 0xFF46C96E, 0xFF1F4E2E)
}

enum class WorkerTask(val label: String, val bonusDesc: String) {
    REPAIR_CLIENTS("Чинит авто клиентов", "Пассивный доход + автопомощь в Боксе №2"),
    HUNT_PARTS("Ищет дешёвые детали", "Скидка на Барахолке запчастей + доход"),
    DETAIL_PAINT("Полировка и детейлинг", "Повышает чек продажи и пассивный доход"),
    REST("Отдых с чаем", "Не тратит зарплату, ждёт приказа")
}

data class WorkerSpec(
    val id: String,
    val name: String,
    val role: WorkerRole,
    val bio: String,
    val hireCost: Int,
    val baseIncomePerMin: Int
)

data class HiredWorker(
    val workerId: String,
    val level: Int = 1, // 1..5
    val assignedPropertyId: String = "grandpa_garage",
    val taskName: String = WorkerTask.REPAIR_CLIENTS.name
) {
    val task: WorkerTask
        get() = WorkerTask.entries.firstOrNull { it.name == taskName } ?: WorkerTask.REPAIR_CLIENTS
}

enum class PartDeliveryMode(val label: String) {
    TRUCK_WHOLESALE("Грузовик-доставка"),
    COURIER_PERSON("Частник принесёт")
}

data class PartMarketListing(
    val id: String,
    val partTypeName: String,
    val isNew: Boolean,
    val condition: Int,
    val price: Int,
    val sellerName: String,
    val sellerBadge: String,
    val deliveryModeName: String,
    val haggled: Boolean = false
) {
    val partType: PartType
        get() = PartType.entries.firstOrNull { it.name == partTypeName } ?: PartType.SPARK_PLUGS
    val deliveryMode: PartDeliveryMode
        get() = PartDeliveryMode.entries.firstOrNull { it.name == deliveryModeName } ?: PartDeliveryMode.TRUCK_WHOLESALE
}

data class InventoryPartItem(
    val id: String,
    val partTypeName: String,
    val condition: Int,
    val isNew: Boolean
) {
    val partType: PartType
        get() = PartType.entries.firstOrNull { it.name == partTypeName } ?: PartType.SPARK_PLUGS
}

data class ActiveDelivery(
    val id: String,
    val deliveryModeName: String,
    val sellerName: String,
    val items: List<InventoryPartItem>,
    val arrived: Boolean = false
) {
    val deliveryMode: PartDeliveryMode
        get() = PartDeliveryMode.entries.firstOrNull { it.name == deliveryModeName } ?: PartDeliveryMode.TRUCK_WHOLESALE
}

/**
 * Persisted bundle for Business Empire, Staff, Parts Warehouse, Graphics Settings & Tutorial!
 */
data class EmpireExtraState(
    val activePropertyId: String = "grandpa_garage",
    val properties: List<OwnedProperty> = listOf(
        OwnedProperty(propertyId = "grandpa_garage", renovationStage = 1, installedEquipment = emptyList())
    ),
    val workers: List<HiredWorker> = emptyList(),
    val partsInventory: List<InventoryPartItem> = emptyList(),
    val graphics: GraphicsSettings = GraphicsSettings(),
    val tutorialStepName: String = TutorialStep.WALK_AROUND.name,
    val tutorialRewardClaimed: Boolean = false,
    val totalPassiveEarned: Int = 0
) {
    val tutorialStep: TutorialStep
        get() = TutorialStep.entries.firstOrNull { it.name == tutorialStepName } ?: TutorialStep.COMPLETED

    val activeProperty: OwnedProperty
        get() = properties.firstOrNull { it.propertyId == activePropertyId } ?: properties.first()
}
