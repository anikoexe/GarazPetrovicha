package com.example.game.data

import com.example.game.model.CareerState
import com.example.game.model.GarageEquipmentType
import com.example.game.model.PartDeliveryMode
import com.example.game.model.PartMarketListing
import com.example.game.model.PartType
import com.example.game.model.PropertySpec
import com.example.game.model.WorkerRole
import com.example.game.model.WorkerSpec
import com.example.game.model.WorkerTask
import java.util.UUID
import kotlin.random.Random

object BusinessCatalog {

    val properties: List<PropertySpec> = listOf(
        PropertySpec(
            id = "grandpa_garage",
            name = "Гараж Деда №14",
            subtitle = "Уютный кирпичный бокс в ГСК — начало твоей автоимперии",
            storyChapter = 1,
            buyPrice = 0,
            requiredRep = 0,
            baseIncomePerMin = 600,
            maxEquipmentSlots = 3,
            maxWorkers = 2,
            renovationStepCost = 14000,
            wallColorHex = 0xFF9C5446,
            floorColorHex = 0xFF3E485C,
            accentHex = 0xFFFFB020
        ),
        PropertySpec(
            id = "coop_sto_service",
            name = "СТО «Мотор-Сервис»",
            subtitle = "Просторный 4-боксовый автосервис у трассы с потоком клиентов",
            storyChapter = 2,
            buyPrice = 115000,
            requiredRep = 25,
            baseIncomePerMin = 3200,
            maxEquipmentSlots = 5,
            maxWorkers = 4,
            renovationStepCost = 28000,
            wallColorHex = 0xFF4F6B88,
            floorColorHex = 0xFF344154,
            accentHex = 0xFF3B9EFF
        ),
        PropertySpec(
            id = "paint_body_hangar",
            name = "Кузовной Ангар «Глянец»",
            subtitle = "Огромный цех для сварки, стапеля и дорогой покраски",
            storyChapter = 3,
            buyPrice = 240000,
            requiredRep = 65,
            baseIncomePerMin = 6400,
            maxEquipmentSlots = 6,
            maxWorkers = 5,
            renovationStepCost = 44000,
            wallColorHex = 0xFF3E7872,
            floorColorHex = 0xFF2E3B4A,
            accentHex = 0xFF2CE8B3
        ),
        PropertySpec(
            id = "turbo_tuning_atelier",
            name = "Тюнинг-Ателье «Турбо»",
            subtitle = "Стильный лофт для иномарок, Шкод, турбо-проектов и чипа",
            storyChapter = 4,
            buyPrice = 420000,
            requiredRep = 120,
            baseIncomePerMin = 11500,
            maxEquipmentSlots = 7,
            maxWorkers = 6,
            renovationStepCost = 68000,
            wallColorHex = 0xFF534078,
            floorColorHex = 0xFF292B3D,
            accentHex = 0xFFA66BFF
        ),
        PropertySpec(
            id = "petrovich_motors_center",
            name = "Автоцентр «Петрович Моторс»",
            subtitle = "Флагманский детейлинг-центр и шоурум — вершина бизнеса!",
            storyChapter = 5,
            buyPrice = 750000,
            requiredRep = 200,
            baseIncomePerMin = 22000,
            maxEquipmentSlots = 8,
            maxWorkers = 6,
            renovationStepCost = 95000,
            wallColorHex = 0xFFDFE6F0,
            floorColorHex = 0xFF2A3446,
            accentHex = 0xFF46C96E
        )
    )

    val workers: List<WorkerSpec> = listOf(
        WorkerSpec(
            id = "worker_tema",
            name = "Тёма-Стажёр",
            role = WorkerRole.APPRENTICE,
            bio = "Шустрый парень с района: таскает ключи, моет фары и помогает в Боксе №2.",
            hireCost = 16000,
            baseIncomePerMin = 1400
        ),
        WorkerSpec(
            id = "worker_kolyan",
            name = "Колян-Сварщик",
            role = WorkerRole.WELDER,
            bio = "Варит гнилые пороги и днища с закрытыми глазами. Соседи стоят в очереди!",
            hireCost = 34000,
            baseIncomePerMin = 2800
        ),
        WorkerSpec(
            id = "worker_slava",
            name = "Слава-Моторист",
            role = WorkerRole.MECHANIC,
            bio = "Капиталит моторы от Пырика до Шкоды V6. Выводит сервис на солидный оборот.",
            hireCost = 58000,
            baseIncomePerMin = 4600
        ),
        WorkerSpec(
            id = "worker_anya",
            name = "Аня-Колорист",
            role = WorkerRole.PAINTER,
            bio = "Подбирает перламутр и полирует кузова до зеркала — +8% к цене продажи авто!",
            hireCost = 76000,
            baseIncomePerMin = 5800
        ),
        WorkerSpec(
            id = "worker_vasya",
            name = "Вася-Диагност",
            role = WorkerRole.DIAGNOSTIC,
            bio = "Слышит стук поршня за километр и помогает Деду с диагностикой.",
            hireCost = 98000,
            baseIncomePerMin = 7400
        ),
        WorkerSpec(
            id = "worker_maks",
            name = "Макс-Перекуп",
            role = WorkerRole.TRADER,
            bio = "Достаёт редкие запчасти по низу рынка и продаёт машины на 10% дороже!",
            hireCost = 135000,
            baseIncomePerMin = 10500
        )
    )

    fun propertyById(id: String): PropertySpec = properties.firstOrNull { it.id == id } ?: properties.first()
    fun workerById(id: String): WorkerSpec = workers.firstOrNull { it.id == id } ?: workers.first()

    fun storyChapterTitle(career: CareerState): Pair<String, String> {
        val ownedCount = career.empire.properties.size
        val staffCount = career.empire.workers.size
        return when {
            ownedCount >= 5 -> "Глава 5: Магнат «Петрович Моторс»" to "Ты построил легендарную автоимперию! Прокачивай центры и собирай редкие проекты."
            ownedCount >= 4 -> "Глава 4: Империя Тюнинга" to "У тебя сеть сервисов и ателье! Копи на флагманский Автоцентр «Петрович Моторс»."
            ownedCount >= 3 -> "Глава 3: Король Кузовни" to "Отремонтируй ангар, ставь покрасочную камеру и выходи на премиальные Шкоды."
            ownedCount >= 2 -> "Глава 2: Свой Автосервис" to "У тебя уже есть СТО! Ремонтируй боксы, нанимай мастеров и закупай детали грузовиками."
            staffCount >= 1 || career.carsRestoredCount >= 1 -> "Глава 1: Раскрутка у Деда" to "Дело пошло! Доремонтируй гараж Деда и накопи 115 000 ₽ на своё первое СТО."
            else -> "Пролог: Гараж Деда №14" to "Восстанови первую ржавую тачку, подработай в Боксе №2 и начни путь к автоимперии!"
        }
    }

    fun calculateTotalIncomePerMin(career: CareerState): Int {
        var total = 0
        for (prop in career.empire.properties) {
            val spec = propertyById(prop.propertyId)
            val renoMult = 0.65f + prop.renovationStage * 0.25f
            total += (spec.baseIncomePerMin * renoMult).toInt()
            for (eqName in prop.installedEquipment) {
                val eq = GarageEquipmentType.entries.firstOrNull { it.name == eqName }
                if (eq != null) total += eq.incomePerMinBonus
            }
        }
        for (w in career.empire.workers) {
            if (w.task == WorkerTask.REST) continue
            val spec = workerById(w.workerId)
            total += (spec.baseIncomePerMin * (1f + (w.level - 1) * 0.35f)).toInt()
        }
        return total
    }

    fun calculateEmpireResaleBonus(career: CareerState): Float {
        var pct = 0
        for (prop in career.empire.properties) {
            pct += prop.renovationStage * 2
            for (eqName in prop.installedEquipment) {
                val eq = GarageEquipmentType.entries.firstOrNull { it.name == eqName }
                if (eq != null) pct += eq.resaleBonusPct
            }
        }
        for (w in career.empire.workers) {
            if (w.task == WorkerTask.REST) continue
            if (w.workerId == "worker_anya") pct += 8
            if (w.workerId == "worker_maks") pct += 10
            if (w.task == WorkerTask.DETAIL_PAINT) pct += 4
        }
        return pct / 100f
    }

    fun calculatePartsMarketDiscount(career: CareerState): Float {
        var disc = 0f
        if (career.empire.properties.any { GarageEquipmentType.PARTS_RACKS.name in it.installedEquipment }) {
            disc += 0.05f
        }
        val hunters = career.empire.workers.count { it.task == WorkerTask.HUNT_PARTS }
        disc += hunters * 0.06f
        return disc.coerceAtMost(0.30f)
    }

    private val privatePartSellers = listOf(
        "Разборка у Михалыча" to "Б/У проверено",
        "Гаражный сосед Лёха" to "С рук недорого",
        "Авито-детальщик Димон" to "Принесу сам",
        "Дед Игнат (запасы СССР)" to "Редкий оригинал",
        "Разбор «Болт и Гайка»" to "Отличное Б/У"
    )

    private val wholesaleSuppliers = listOf(
        "База «АвтоОпт-24»" to "Грузовик-Газель",
        "Заводской склад №7" to "Оригинал 100%",
        "Дилер «МоторТрейд»" to "Доставка в ящике"
    )

    /**
     * Generates a fresh lively Parts Flea Market («ЗапчастИто»):
     * Mixes needed parts for the player's current car + bargain used & wholesale new parts!
     */
    fun generatePartsMarketListings(career: CareerState): List<PartMarketListing> {
        val replaceable = PartType.entries.filter { !it.isWorkSurface }
        val brokenFirst = career.activeCar?.parts
            ?.filter { !it.partType.isWorkSurface && (it.condition < 75 || !it.installed) }
            ?.map { it.partType }
            ?.shuffled()
            ?.take(5)
            .orEmpty()

        val chosen = (brokenFirst + replaceable.shuffled()).distinct().take(10)
        val discountMult = (career.partDiscountMultiplier() - calculatePartsMarketDiscount(career)).coerceAtLeast(0.45f)

        return chosen.mapIndexed { idx, part ->
            // Alternate between Wholesale New (delivered by 3D Truck!) and Used Private Seller (delivered by 3D Courier Person!)
            val isNew = idx % 2 == 0
            if (isNew) {
                val (seller, badge) = wholesaleSuppliers[idx % wholesaleSuppliers.size]
                val price = ((part.newPrice * 0.90f * discountMult) / 100).toInt() * 100
                PartMarketListing(
                    id = UUID.randomUUID().toString(),
                    partTypeName = part.name,
                    isNew = true,
                    condition = 100,
                    price = price.coerceAtLeast(600),
                    sellerName = seller,
                    sellerBadge = badge,
                    deliveryModeName = PartDeliveryMode.TRUCK_WHOLESALE.name
                )
            } else {
                val (seller, badge) = privatePartSellers[idx % privatePartSellers.size]
                val cond = Random.nextInt(68, 93)
                val price = ((part.usedPrice * 0.82f * discountMult) / 100).toInt() * 100
                PartMarketListing(
                    id = UUID.randomUUID().toString(),
                    partTypeName = part.name,
                    isNew = false,
                    condition = cond,
                    price = price.coerceAtLeast(400),
                    sellerName = seller,
                    sellerBadge = badge,
                    deliveryModeName = PartDeliveryMode.COURIER_PERSON.name
                )
            }
        }
    }
}
