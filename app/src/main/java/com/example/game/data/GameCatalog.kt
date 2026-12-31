package com.example.game.data

import com.example.game.model.BodyStyle
import com.example.game.model.BuyerOffer
import com.example.game.model.CarModelSpec
import com.example.game.model.CarProject
import com.example.game.model.MarketListing
import com.example.game.model.PartState
import com.example.game.model.PartType
import com.example.game.model.SideJob
import com.example.game.model.TuningConfig
import java.util.UUID
import kotlin.random.Random

object GameCatalog {

    val cars: List<CarModelSpec> = listOf(
        CarModelSpec(
            id = "pyrik_968",
            name = "Пырик 968М",
            subtitle = "Ушастый дедушкин раритет",
            tier = 1,
            requiredRep = 0,
            bodyStyle = BodyStyle.REAR_BOX_PYRIK,
            defaultYearRange = 1978..1986,
            baseBuyPrice = 22000,
            baseRestoredValue = 78000,
            defaultBodyColorHex = 0xFF4CA8B8,
            engineSpec = "1.2 V4 Воздушник",
            horsepower = 45,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "oka_1111",
            name = "Ока «Бешеная Табуретка»",
            subtitle = "Микро-капсула на 2 цилиндра",
            tier = 1,
            requiredRep = 0,
            bodyStyle = BodyStyle.MICRO_HATCH,
            defaultYearRange = 1993..2004,
            baseBuyPrice = 26000,
            baseRestoredValue = 89000,
            defaultBodyColorHex = 0xFFE8B422,
            engineSpec = "0.75 Карб (2 цил.)",
            horsepower = 33,
            driveType = "Передний"
        ),
        CarModelSpec(
            id = "kopeyka_2101",
            name = "Копейка 2101",
            subtitle = "Нестареющая классика в хроме",
            tier = 1,
            requiredRep = 0,
            bodyStyle = BodyStyle.CLASSIC_SEDAN,
            defaultYearRange = 1974..1984,
            baseBuyPrice = 34000,
            baseRestoredValue = 115000,
            defaultBodyColorHex = 0xFFD94A38,
            engineSpec = "1.2 Карб Р4",
            horsepower = 64,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "iz_kabluk",
            name = "ИЖ «Каблук» Пирожок",
            subtitle = "Легендарный фургон-работяга",
            tier = 1,
            requiredRep = 10,
            bodyStyle = BodyStyle.CARGO_VAN_KABLUK,
            defaultYearRange = 1986..1997,
            baseBuyPrice = 42000,
            baseRestoredValue = 142000,
            defaultBodyColorHex = 0xFFE68438,
            engineSpec = "1.5 УЗАМ Карб",
            horsepower = 75,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "devyatka_2109",
            name = "Девятка 2109",
            subtitle = "Зубило из лихих 90-х",
            tier = 1,
            requiredRep = 15,
            bodyStyle = BodyStyle.WEDGE_HATCH,
            defaultYearRange = 1989..1998,
            baseBuyPrice = 52000,
            baseRestoredValue = 168000,
            defaultBodyColorHex = 0xFF7B3F6E,
            engineSpec = "1.5 Инжектор 8V",
            horsepower = 78,
            driveType = "Передний"
        ),
        CarModelSpec(
            id = "uaz_buhanka",
            name = "УАЗ «Буханка» 4×4",
            subtitle = "Вечный вездеход-экспедиционник",
            tier = 2,
            requiredRep = 25,
            bodyStyle = BodyStyle.BREAD_VAN_BUHANKA,
            defaultYearRange = 1988..2006,
            baseBuyPrice = 74000,
            baseRestoredValue = 228000,
            defaultBodyColorHex = 0xFF5D7A58,
            engineSpec = "2.7 ЗМЗ 4×4",
            horsepower = 112,
            driveType = "Полный 4×4"
        ),
        CarModelSpec(
            id = "niva_taiga",
            name = "Нива Тайга 4×4",
            subtitle = "Гряземес с понижайкой и кенгурятником",
            tier = 2,
            requiredRep = 35,
            bodyStyle = BodyStyle.LIFTED_SUV,
            defaultYearRange = 1994..2004,
            baseBuyPrice = 86000,
            baseRestoredValue = 262000,
            defaultBodyColorHex = 0xFF3E7C59,
            engineSpec = "1.7 Инжектор 4×4",
            horsepower = 83,
            driveType = "Полный 4×4"
        ),
        CarModelSpec(
            id = "gazel_pickup",
            name = "Пикап «Фермер» 4×4",
            subtitle = "Открытый бортовой кузов и дуги",
            tier = 2,
            requiredRep = 50,
            bodyStyle = BodyStyle.PICKUP_TRUCK,
            defaultYearRange = 1999..2010,
            baseBuyPrice = 104000,
            baseRestoredValue = 310000,
            defaultBodyColorHex = 0xFF3677B8,
            engineSpec = "2.5 Дизель Турбо",
            horsepower = 128,
            driveType = "Полный 4×4"
        ),
        CarModelSpec(
            id = "volga_24",
            name = "Волга ГАЗ-24",
            subtitle = "Хромированный баржа-крейсер",
            tier = 2,
            requiredRep = 60,
            bodyStyle = BodyStyle.LONG_VOLGA,
            defaultYearRange = 1979..1987,
            baseBuyPrice = 116000,
            baseRestoredValue = 345000,
            defaultBodyColorHex = 0xFF2F3A48,
            engineSpec = "2.4 ЗМЗ-24Д",
            horsepower = 95,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "golfik_2",
            name = "Гольфик II GTI",
            subtitle = "Немецкий квадрат 90-х",
            tier = 2,
            requiredRep = 80,
            bodyStyle = BodyStyle.EURO_HATCH,
            defaultYearRange = 1988..1992,
            baseBuyPrice = 138000,
            baseRestoredValue = 412000,
            defaultBodyColorHex = 0xFF2D6CC4,
            engineSpec = "1.8 GTI 16V",
            horsepower = 139,
            driveType = "Передний"
        ),
        CarModelSpec(
            id = "audi_bochka",
            name = "Ауди «Бочка» 80",
            subtitle = "Оцинкованная легенда",
            tier = 3,
            requiredRep = 105,
            bodyStyle = BodyStyle.CLASSIC_SEDAN,
            defaultYearRange = 1991..1995,
            baseBuyPrice = 178000,
            baseRestoredValue = 535000,
            defaultBodyColorHex = 0xFF7D2E3B,
            engineSpec = "2.0E Quattro",
            horsepower = 140,
            driveType = "Полный"
        ),
        CarModelSpec(
            id = "bmw_e34",
            name = "Бэха «Пятёрка» E34",
            subtitle = "Акулий нос и рядная шестёрка",
            tier = 3,
            requiredRep = 130,
            bodyStyle = BodyStyle.SPORT_SEDAN_E34,
            defaultYearRange = 1990..1996,
            baseBuyPrice = 215000,
            baseRestoredValue = 640000,
            defaultBodyColorHex = 0xFF222938,
            engineSpec = "2.5 M50B25 R6",
            horsepower = 192,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "mark_two",
            name = "Марк II «Самурай» JDM",
            subtitle = "Правый руль, турбо и дрифт-настрой",
            tier = 3,
            requiredRep = 155,
            bodyStyle = BodyStyle.JDM_COUPE,
            defaultYearRange = 1993..1998,
            baseBuyPrice = 258000,
            baseRestoredValue = 765000,
            defaultBodyColorHex = 0xFFE8EEF5,
            engineSpec = "2.5 1JZ-GTE Turbo",
            horsepower = 280,
            driveType = "Задний"
        ),
        CarModelSpec(
            id = "skoda_oktavka",
            name = "Шкода Октавка Тур 1.8T",
            subtitle = "Чешский лифтбек под Stage 2",
            tier = 3,
            requiredRep = 175,
            bodyStyle = BodyStyle.MODERN_LIFTBACK,
            defaultYearRange = 2002..2008,
            baseBuyPrice = 285000,
            baseRestoredValue = 820000,
            defaultBodyColorHex = 0xFF2F9A66,
            engineSpec = "1.8T AGU Турбо",
            horsepower = 180,
            driveType = "Передний"
        ),
        CarModelSpec(
            id = "skoda_superb",
            name = "Шкода Суперб V6",
            subtitle = "Бизнес-флагман с полным приводом",
            tier = 4,
            requiredRep = 210,
            bodyStyle = BodyStyle.MODERN_LIFTBACK,
            defaultYearRange = 2009..2014,
            baseBuyPrice = 355000,
            baseRestoredValue = 1040000,
            defaultBodyColorHex = 0xFF344B73,
            engineSpec = "3.6 FSI V6 4×4",
            horsepower = 260,
            driveType = "Полный 4×4"
        ),
        CarModelSpec(
            id = "gelik_500",
            name = "Гелик «Кубик» G500",
            subtitle = "Брутальный V8 на раме с боковым выхлопом",
            tier = 4,
            requiredRep = 250,
            bodyStyle = BodyStyle.LUXURY_G_WAGON,
            defaultYearRange = 2002..2012,
            baseBuyPrice = 490000,
            baseRestoredValue = 1480000,
            defaultBodyColorHex = 0xFF1F242D,
            engineSpec = "5.0 M113 V8",
            horsepower = 296,
            driveType = "Полный 4×4"
        )
    )

    fun specById(id: String): CarModelSpec = cars.firstOrNull { it.id == id } ?: cars.first()

    val paintCatalog: List<Pair<String, Long>> = listOf(
        "Вишня" to 0xFFB8283B,
        "Баклажан" to 0xFF6B2D6E,
        "Морская волна" to 0xFF1F9A9E,
        "Апельсин" to 0xFFFF6D24,
        "Изумруд" to 0xFF1FA866,
        "Неон-синий" to 0xFF2176FF,
        "Лимон-спорт" to 0xFFF2C811,
        "Снежная королева" to 0xFFEAF0F6,
        "Ночной графит" to 0xFF232832
    )

    val grandpaShockQuotes: List<String> = listOf(
        "Ёкарный бабай, внучок! Ты #@%! где эту гнилушку откопал?! Тут же днища вообще н@#% нет — ногами тормозить будем?!",
        "Твою ж дивизию! Да она ржавая насквозь, #$@%! Щас дуну — и пороги в пыль рассыплются! Тащи болгарку и сварку!",
        "Мать честная!! #@%! Кто тебе это корыто впарил?! Поршни стучат как отбойный молоток, а в полу дыра с ведро!",
        "Ну ты дал, внучок, #@%! Я думал видел всё, но тут кузов держится чисто на краске и честном слове! Щас аппарат разогрею!",
        "Ох #$@%! Закатывай скорее, пока соседи со смеху не попадали! Ладно, не дрейфь — переварим дно и переберём до болтика!"
    )

    val grandpaToastQuotes: List<String> = listOf(
        "Ну, за золотые руки! Мотор шепчет как котик, а кузов горит как новенький! Чокнемся, внучок!",
        "Вот это аппарат вышел — хоть на выставку! Перекупы щас с руками оторвут! Будь здоров!",
        "Была гнилушка без дна — стала пушка-гонка! За наш гараж и ровную компрессию!",
        "Петрович плохого не насоветует! Пей до дна, внучок — впереди тачки ещё круче!"
    )

    val grandpaScannerIntroQuotes: List<String> = listOf(
        "Пшшш! Лови дедовский первач-рентген! Сразу видно, где гниль и что внутри стучит:",
        "Опа, пошёл изумрудный пар! Смотри на подсветку сквозь металл — вот главная беда:",
        "Мой змеевик врать не умеет! Пар покраснел вон там — снимай слои и меняй:"
    )

    val sideJobsCatalog: List<SideJob> = listOf(
        SideJob(
            id = "job_polish_headlights",
            title = "Полировка фар соседу",
            neighborName = "Дядя Вова из 14-го бокса",
            carLabel = "Приора седан",
            description = "Фары мутные, ночью ни черта не видно. Пройдись полировальником до блеска!",
            rewardRubles = 5200,
            requiredTaps = 6,
            actionVerb = "Полировать!",
            iconType = "POLISH",
            accentHex = 0xFFFFB020
        ),
        SideJob(
            id = "job_oil_sparks",
            title = "Замена свечей и масла",
            neighborName = "Таксист Серёга",
            carLabel = "Логан на газу",
            description = "Троит на светофорах, надо срочно перекинуть свечи и слить гуталин!",
            rewardRubles = 6800,
            requiredTaps = 7,
            actionVerb = "Крутить ключ!",
            iconType = "WRENCH",
            accentHex = 0xFF2CE8B3
        ),
        SideJob(
            id = "job_weld_muffler",
            title = "Подварить глушак",
            neighborName = "Пацан на четырке",
            carLabel = "ВАЗ-2114",
            description = "Глушитель отвалился на лежачем, орёт на весь район. Прихвати сваркой!",
            rewardRubles = 8500,
            requiredTaps = 8,
            actionVerb = "Варить швы!",
            iconType = "WELD",
            accentHex = 0xFFFF7A33
        ),
        SideJob(
            id = "job_rust_arch",
            title = "Зачистить рыжики на арке",
            neighborName = "Тётя Галя",
            carLabel = "Матиз вишнёвый",
            description = "Пошли пузыри на заднем крыле — убери ржавчину болгаркой и подкрась!",
            rewardRubles = 9600,
            requiredTaps = 9,
            actionVerb = "Счищать ржавчину!",
            iconType = "GRIND",
            accentHex = 0xFFA66BFF
        ),
        SideJob(
            id = "job_tire_swap",
            title = "Переобувка комплекта",
            neighborName = "Сосед на Ниве",
            carLabel = "Шеви Нива",
            description = "Перекинуть четыре колеса и протянуть все болты. Быстрые деньги!",
            rewardRubles = 7400,
            requiredTaps = 8,
            actionVerb = "Тянуть болты!",
            iconType = "WHEEL",
            accentHex = 0xFF4CE06A
        )
    )

    private val sellers = listOf(
        Triple("Перекуп Вадик", "Гаражи на Южной", "Не бита, не крашена! Сел и поехал, ну чуть-чуть пороги устали."),
        Triple("Дядя Толя", "Посёлок Заречный", "Стояла в огороде 7 лет под яблоней. Заводилась в 2018-м, искра есть!"),
        Triple("Студент Макс", "Общага №4", "Брал под дрифт, но кончились деньги на бензин. Стучит че-то снизу, пустяк!"),
        Triple("Бабушка Зина", "Тульская обл.", "Дед ездил только за рассадой! В полу дырочка маленькая — ковриком прикрыта."),
        Triple("Автослесарь Жора", "Промзона", "Проект не доделал, руки не доходят. Движок под переборку, кузов ржавый в хлам."),
        Triple("Дядя Витя", "ГСК «Восход»", "Отдам в добрые руки! В багажнике бонусом мешок старых свечей и домкрат.")
    )

    private val plateLetters = listOf("А", "В", "Е", "К", "М", "Н", "О", "Р", "С", "Т", "У", "Х")
    private val plateRegions = listOf("77", "50", "78", "66", "52", "16", "23", "71")

    private val reportBadgePool = listOf(
        "Оригинал ПТС",
        "4+ владельца",
        "Скручен пробег?",
        "Стояла в гараже",
        "ДТП с забором",
        "Редкий кузов!",
        "Есть торг у капота",
        "Мотор под проект",
        "Запретов нет ✓"
    )

    fun generateListings(reputation: Int): List<MarketListing> {
        val unlocked = cars.filter { it.requiredRep <= reputation + 35 }
        val rng = Random(System.currentTimeMillis())
        return unlocked.mapIndexed { idx, spec ->
            val seller = sellers[(idx + rng.nextInt(sellers.size)) % sellers.size]
            val trash = if (spec.tier == 1) rng.nextInt(2, 4) else rng.nextInt(1, 4)
            val year = rng.nextInt(spec.defaultYearRange.first, spec.defaultYearRange.last + 1)
            val mileage = rng.nextInt(135, 410) * 1000
            val priceFactor = rng.nextDouble(0.86, 1.14)
            val asking = ((spec.baseBuyPrice * priceFactor) / 500).toInt() * 500
            val minAcceptable = ((asking * rng.nextDouble(0.72, 0.84)) / 500).toInt() * 500
            val plate = "${plateLetters[rng.nextInt(plateLetters.size)]}${rng.nextInt(100, 999)}" +
                "${plateLetters[rng.nextInt(plateLetters.size)]}${plateLetters[rng.nextInt(plateLetters.size)]} " +
                plateRegions[rng.nextInt(plateRegions.size)]
            val badges = buildList {
                add(if (trash == 3) "Гниль насквозь" else if (trash == 2) "Требует сварки" else "Крепкий кузов")
                add(reportBadgePool[rng.nextInt(reportBadgePool.size)])
                if (spec.tier >= 3) add("Высокий спрос ★")
            }.distinct()

            MarketListing(
                id = UUID.randomUUID().toString(),
                specId = spec.id,
                carName = spec.name,
                tier = spec.tier,
                year = year,
                mileageKm = mileage,
                sellerName = seller.first,
                sellerCity = seller.second,
                description = seller.third,
                askingPrice = asking,
                currentOfferPrice = asking,
                minPrice = minAcceptable,
                patience = 100,
                trashLevel = trash,
                bodyColorHex = spec.defaultBodyColorHex,
                rustPercent = when (trash) {
                    3 -> rng.nextInt(72, 95)
                    2 -> rng.nextInt(46, 72)
                    else -> rng.nextInt(22, 46)
                },
                floorHoles = trash >= 2,
                hiddenFaultCount = rng.nextInt(5, 11),
                bodyStyleName = spec.bodyStyle.name,
                engineSpec = spec.engineSpec,
                horsepower = spec.horsepower,
                driveType = spec.driveType,
                estimatedRestoredValue = spec.baseRestoredValue,
                photoSceneId = (idx + rng.nextInt(4)) % 4,
                licensePlate = plate,
                historyBadges = badges
            )
        }
    }

    fun createCarProjectFromListing(listing: MarketListing, paidPrice: Int): CarProject {
        val spec = specById(listing.specId)
        val rng = Random(System.currentTimeMillis())
        val parts = PartType.entries.map { partType ->
            val condition = when (partType) {
                PartType.BODY_RUST_PANELS -> (100 - listing.rustPercent).coerceIn(8, 52)
                PartType.FLOOR_PAN -> if (listing.floorHoles) rng.nextInt(6, 28) else rng.nextInt(38, 65)
                PartType.SIDE_SILLS -> if (listing.floorHoles) rng.nextInt(10, 35) else rng.nextInt(45, 72)
                PartType.DRIVE_BELT -> if (rng.nextFloat() < 0.72f) rng.nextInt(15, 45) else rng.nextInt(75, 92)
                PartType.SPARK_PLUGS -> if (rng.nextFloat() < 0.78f) rng.nextInt(12, 42) else rng.nextInt(78, 94)
                PartType.HEAD_GASKET -> if (listing.trashLevel >= 2 || rng.nextFloat() < 0.65f) rng.nextInt(10, 36) else rng.nextInt(75, 90)
                PartType.PISTONS_RINGS -> if (listing.trashLevel >= 2 || rng.nextFloat() < 0.60f) rng.nextInt(14, 42) else rng.nextInt(74, 92)
                PartType.CAMSHAFT -> if (rng.nextFloat() < 0.55f) rng.nextInt(18, 48) else rng.nextInt(75, 93)
                PartType.ALTERNATOR -> if (rng.nextFloat() < 0.50f) rng.nextInt(20, 48) else rng.nextInt(75, 95)
                PartType.BATTERY -> if (rng.nextFloat() < 0.45f) rng.nextInt(25, 50) else rng.nextInt(75, 95)
                PartType.EXHAUST_SYSTEM -> if (rng.nextFloat() < 0.68f) rng.nextInt(15, 45) else rng.nextInt(72, 92)
                PartType.BRAKE_DISCS -> if (rng.nextFloat() < 0.60f) rng.nextInt(18, 50) else rng.nextInt(72, 92)
                PartType.SUSPENSION_SPRINGS -> if (rng.nextFloat() < 0.55f) rng.nextInt(20, 52) else rng.nextInt(72, 92)
                PartType.HEADLIGHTS -> if (rng.nextFloat() < 0.65f) rng.nextInt(22, 52) else rng.nextInt(76, 94)
                PartType.FRONT_BUMPER -> if (rng.nextFloat() < 0.60f) rng.nextInt(20, 50) else rng.nextInt(75, 94)
                else -> if (rng.nextFloat() < 0.35f) rng.nextInt(25, 55) else rng.nextInt(72, 95)
            }
            val workStage = when {
                !partType.isWorkSurface -> 3
                condition < 35 -> 0
                condition < 65 -> 1
                condition < 85 -> 2
                else -> 3
            }
            PartState(
                typeName = partType.name,
                condition = condition,
                installed = true,
                boltsTightened = partType.maxBolts,
                isUsedPart = true,
                diagnosed = partType.layer == 0 && (partType.isWorkSurface || condition < 45),
                workStage = workStage
            )
        }
        return CarProject(
            id = UUID.randomUUID().toString(),
            specId = spec.id,
            year = listing.year,
            mileageKm = listing.mileageKm,
            purchasePrice = paidPrice,
            partsSpent = 0,
            hoodOpen = false,
            liftRaised = false,
            toastedWithGrandpa = false,
            trashLevel = listing.trashLevel,
            parts = parts,
            tuning = TuningConfig(
                paintHex = listing.bodyColorHex,
                paintName = "Заводской"
            )
        )
    }

    fun calculateEstimatedSaleValue(car: CarProject, prestigeMultiplier: Float): Int {
        val spec = specById(car.specId)
        val condFactor = (car.restorationPercent / 100f).coerceIn(0.25f, 1.05f)
        val base = (spec.baseRestoredValue * condFactor).toInt()
        val tuningBonus = car.tuning.totalTuningValueBonus()
        val engineCleanBonus = if (car.engineHealthPercent >= 90) (spec.baseRestoredValue * 0.12f).toInt() else 0
        val raw = ((base + tuningBonus + engineCleanBonus) * prestigeMultiplier).toInt()
        return ((raw / 500) * 500).coerceAtLeast(car.purchasePrice / 2)
    }

    fun generateBuyerOffers(car: CarProject, estimatedValue: Int): List<BuyerOffer> {
        val rng = Random(System.currentTimeMillis())
        return listOf(
            BuyerOffer(
                buyerName = "Артём «Ценитель»",
                buyerBadge = "Коллекционер",
                initialOffer = ((estimatedValue * rng.nextDouble(0.92, 0.98)) / 500).toInt() * 500,
                currentOffer = ((estimatedValue * rng.nextDouble(0.92, 0.98)) / 500).toInt() * 500,
                maxOffer = ((estimatedValue * rng.nextDouble(1.12, 1.22)) / 500).toInt() * 500,
                patience = 100,
                message = "Ого, глянцевая какая! Днище переварено, мотор шепчет — заберу хоть сегодня!"
            ),
            BuyerOffer(
                buyerName = "Перекуп Игорь",
                buyerBadge = "Наличка сразу",
                initialOffer = ((estimatedValue * 0.80) / 500).toInt() * 500,
                currentOffer = ((estimatedValue * 0.80) / 500).toInt() * 500,
                maxOffer = ((estimatedValue * 1.04) / 500).toInt() * 500,
                patience = 85,
                message = "Брат, даю наличкой прямо щас, но скинь по-братски!"
            ),
            BuyerOffer(
                buyerName = "Паша Тюнер",
                buyerBadge = "Фанат тюнинга",
                initialOffer = ((estimatedValue * (if (car.tuning.totalTuningValueBonus() > 0) 1.02 else 0.88)) / 500).toInt() * 500,
                currentOffer = ((estimatedValue * (if (car.tuning.totalTuningValueBonus() > 0) 1.02 else 0.88)) / 500).toInt() * 500,
                maxOffer = ((estimatedValue * (if (car.tuning.totalTuningValueBonus() > 0) 1.26 else 1.08)) / 500).toInt() * 500,
                patience = 95,
                message = if (car.tuning.totalTuningValueBonus() > 0)
                    "Пушка-гонка! За такой тюнинг и выхлоп готов доплатить!"
                else
                    "Машина бодрая, под проект пойдёт. Сколько хочешь?"
            )
        )
    }
}
