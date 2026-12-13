package com.example.data.model

enum class PlayerRole(
    val displayName: String,
    val shortTag: String,
    val description: String
) {
    AWPER("AWPer", "AWP", "Снайпер команды: контролирует ключевые линии и делает первые фраги"),
    RIFLER("Rifler", "RFL", "Универсальный стрелок на винтовках, главный источник стабильного урона"),
    ENTRY("Entry Fragger", "ENTRY", "Первым открывает плэнты, ломает оборону и создаёт пространство"),
    SUPPORT("Support", "SUPP", "Ослепляет врагов гранатами, разменивает тиммейтов и закрывает дыры"),
    LURKER("Lurker", "LURK", "Отрезает ротации, заходит в спину и решает тяжёлые клатчи"),
    IGL("IGL (Капитан)", "IGL", "Координирует экономику, читает соперника и ведёт команду в раунде");

    val title: String get() = displayName
}

enum class PlayStyle(
    val title: String,
    val subtitle: String
) {
    AGGRESSIVE("Агрессивный", "Высокий темп, частые дуэли и первый контакт"),
    TACTICAL("Тактический", "Дисциплина, гранаты, позиционирование и тайминги"),
    CLUTCH_SPECIALIST("Клатчер", "Хладнокровие в концовках раундов и стабильная мораль"),
    BALANCED("Универсал", "Ровное развитие всех аспектов игры на про-сцене")
}

enum class CareerDifficulty(
    val title: String,
    val subtitle: String,
    val startSkillOffset: Int,
    val startMoney: Int,
    val xpMultiplier: Float
) {
    ROOKIE("Новичок", "Выше стартовые навыки и быстрее прогресс", +5, 2200, 1.25f),
    PRO("Профессионал", "Реалистичный баланс про-сцены CS2", 0, 1200, 1.0f),
    HARDCORE("Легенда", "Жёсткая конкуренция, медленный рост и строгие контракты", -5, 650, 0.80f)
}

enum class TeamStatus(val title: String, val badge: String) {
    STARTER("Основной состав", "ОСНОВА"),
    TRIAL("Испытательный срок", "ПРОСМОТР"),
    BENCHED("Скамейка запасных", "ЗАПАС"),
    FREE_AGENT("Свободный агент", "СВОБ. АГЕНТ")
}

enum class PreferredPosition(val title: String, val shortLabel: String, val hint: String) {
    A_ANCHOR("Опорник A", "A-Site", "Защита ключевых подходов к плэнту A"),
    B_ANCHOR("Опорник B", "B-Site", "Удержание узких проходов и ретейк B"),
    MID_ROTATOR("Контроль Мида", "Mid", "Быстрые ротации и ранние дуэли в центре"),
    STAR_PACK("Ударная группа", "Pack", "Выход на плэнты в основной связке атаки"),
    EXTREME_LURK("Фланговый люрк", "Lurk", "Поиск таймингов на противоположном краю карты")
}

enum class CareerStartPath(
    val title: String,
    val badge: String,
    val subtitle: String,
    val startingMoneyBonus: Int,
    val startingRepBonus: Int,
    val eligibleTierRange: IntRange
) {
    FREE_AGENT(
        title = "Свободный агент",
        badge = "СВОБОДНЫЙ ПОИСК",
        subtitle = "Начни без клуба, изучи рынок и сам выбери первую команду или просмотр.",
        startingMoneyBonus = 400,
        startingRepBonus = 2,
        eligibleTierRange = 1..2
    ),
    ACADEMY_PLAYER(
        title = "Игрок академии",
        badge = "АКАДЕМИЯ",
        subtitle = "Надёжный старт в молодёжном составе с фокусом на тренировки и рост химии.",
        startingMoneyBonus = 200,
        startingRepBonus = 5,
        eligibleTierRange = 1..1
    ),
    PROSPECT_TALENT(
        title = "Перспективный талант",
        badge = "ПРОСПЕКТ",
        subtitle = "Топ FACEIT ELO: сразу несколько предложений от Тир-3 и Тир-2 организаций.",
        startingMoneyBonus = 700,
        startingRepBonus = 10,
        eligibleTierRange = 1..2
    )
}

enum class GraphicsQuality(
    val title: String,
    val subtitle: String,
    val shadowDetail: Boolean,
    val particleMultiplier: Float,
    val gridLines: Int
) {
    LOW("Низкое", "Максимальный FPS и экономия батареи", false, 0.5f, 6),
    MEDIUM("Среднее", "Баланс детализации и плавности 60 FPS", true, 0.85f, 10),
    HIGH("Высокое", "Полное освещение, тени и максимум эффектов", true, 1.2f, 16)
}

enum class MatchFormat(val title: String, val mapsCount: Int, val subtitle: String) {
    BO1("BO1 (MR12)", 1, "Один решающий матч до 13 раундов"),
    BO3("BO3 (Серия)", 3, "Турнирная серия до 2 побед")
}

enum class TacticalGameplan(
    val title: String,
    val subtitle: String,
    val aggressionMod: Float,
    val utilityMod: Float,
    val clutchMod: Float
) {
    DEFAULT_CONTROL("Дефолт и контроль карты", "Сбалансированный сбор инфы и выходы на 0:45", 0.0f, 0.08f, 0.04f),
    FAST_EXECUTE("Агрессивные быстрые выходы", "Высокий темп, ранние дуэли и давление на плэнты", 0.14f, -0.02f, -0.02f),
    LATE_TACTICAL("Поздние тактические сплиты", "Глубокая раскидка, фейки и игра от командной химии", -0.04f, 0.12f, 0.08f),
    COUNTER_STRAT("Контр-тактика по демкам", "Адаптация под соперника (усилена после Demo Review)", 0.05f, 0.06f, 0.06f)
}

enum class TrainingIntensity(
    val title: String,
    val xpMult: Float,
    val fatigueMult: Float,
    val hint: String
) {
    LIGHT("Лёгкая", 0.72f, 0.60f, "Бережёт силы перед важными матчами"),
    BALANCED("Оптимальная", 1.0f, 1.0f, "Баланс прогресса и восстановления"),
    INTENSE("Интенсивная", 1.45f, 1.55f, "Максимальный рост, но высокая усталость")
}

enum class TrainingType(
    val title: String,
    val category: String,
    val subtitle: String,
    val baseFatigue: Int,
    val cost: Int,
    val primarySkills: List<String>
) {
    AIM_TRAINING("Aim Training", "Механика", "Тренировка наводки и микрофликов", 14, 0, listOf("aim", "crosshairPlacement")),
    DEATHMATCH("Deathmatch", "Механика", "Быстрые дуэли и реакция на пик", 16, 0, listOf("reflex", "aim")),
    RECOIL_CONTROL("Recoil Control", "Механика", "Зажимы AK-47 / M4A1-S и перевод спрея", 13, 0, listOf("sprayControl", "consistency")),
    MOVEMENT_TRAINING("Movement Training", "Механика", "Контр-стрейфы, пики и передвижение", 13, 0, listOf("movement", "positioning")),
    UTILITY_PRACTICE("Utility Practice", "Тактика", "Смоки, моментальные флешки и молотовы", 11, 0, listOf("utilityUsage", "positioning")),
    TACTICAL_TRAINING("Tactical Training", "Тактика", "Командные заготовки и коммуникация", 15, 150, listOf("gameSense", "communication")),
    DEMO_REVIEW("Demo Review", "Анализ", "Разбор своих ошибок и соперника (+подготовка)", 10, 120, listOf("gameSense", "positioning", "clutch")),
    INDIVIDUAL_PRACTICE("Individual Practice", "Про-коуч", "Индивидуальная сессия с личным тренером", 18, 400, listOf("clutch", "consistency", "aim")),
    REST_RECOVERY("Восстановление и сон", "Отдых", "Снимает усталость и повышает мораль", 0, 0, emptyList()),
    SPORTS_PSYCHOLOGIST("Спортивный психолог", "Психология", "Глубокая разгрузка психики и стабилизация формы", 0, 300, emptyList())
}

enum class CompetitiveTier(
    val level: Int,
    val title: String,
    val shortLabel: String,
    val minPower: Int,
    val prizePoolPerWin: Int
) {
    TIER_3(1, "Региональные турниры", "ТИР-3", 55, 800),
    TIER_2(2, "Challengers & LAN", "ТИР-2", 72, 3200),
    TIER_1(3, "ESL / IEM / BLAST", "ТИР-1", 82, 12000),
    MAJOR(4, "Major Championships", "MAJOR", 89, 32000);

    companion object {
        fun fromLevel(level: Int): CompetitiveTier = entries.find { it.level == level } ?: TIER_3
    }
}

enum class PersonalityTrait(val title: String, val hint: String) {
    CALM_LEADER("Спокойный лидер", "Удерживает мораль команды в тяжёлых раундах"),
    TOXIC_STAR("Эмоциональная звезда", "Яркий фрагинг, но тяжело переносит проигрыши"),
    SUPPORTIVE_VET("Опытный ветеран", "Ускоряет рост химии и помогает с адаптацией"),
    YOUNG_TALENT("Молодой проспект", "Агрессивный стиль и быстрая реакция"),
    ICE_COLD("Хладнокровный", "Стабильно играет на большой LAN-сцене")
}

enum class EquipmentCategory(val title: String) {
    MOUSE("Мышь"),
    MONITOR("Монитор"),
    PC("Компьютер"),
    HEADSET("Гарнитура / IEM"),
    KEYBOARD("Клавиатура"),
    TRAINING_PROGRAM("Программы и коучинг"),
    LIFESTYLE("Восстановление и быт")
}

data class EquipmentItem(
    val id: String,
    val category: EquipmentCategory,
    val name: String,
    val tierLabel: String,
    val price: Int,
    val description: String,
    val aimBonus: Int = 0,
    val reflexBonus: Int = 0,
    val xpBonusPct: Int = 0,
    val energyRecoveryBonus: Int = 0,
    val streamIncomeBonus: Int = 0,
    val moraleResistBonus: Int = 0
)

data class SponsorBlueprint(
    val id: String,
    val brandName: String,
    val category: String,
    val weeklyPayout: Int,
    val durationWeeks: Int,
    val minFans: Int,
    val minRating: Float,
    val tagline: String
)

data class MapPoint(val x: Float, val y: Float)
data class MapWall(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class TacticalMapSpec(
    val id: String,
    val name: String,
    val themeHint: String,
    val aSite: MapPoint,
    val bSite: MapPoint,
    val midPoint: MapPoint,
    val ctSpawn: MapPoint,
    val tSpawn: MapPoint,
    val walls: List<MapWall>
)

object GameCatalog {

    val countries = listOf(
        "Россия", "Украина", "Казахстан", "Беларусь", "Франция",
        "Дания", "Швеция", "Польша", "Бразилия", "Германия",
        "Турция", "Финляндия", "Израиль", "Монголия", "Канада"
    )

    val maps: List<TacticalMapSpec> = listOf(
        TacticalMapSpec(
            id = "mirage",
            name = "Mirage",
            themeHint = "Контроль Мида, окна и быстрые сплиты на А/Б",
            aSite = MapPoint(0.24f, 0.27f),
            bSite = MapPoint(0.76f, 0.25f),
            midPoint = MapPoint(0.50f, 0.50f),
            ctSpawn = MapPoint(0.50f, 0.14f),
            tSpawn = MapPoint(0.50f, 0.86f),
            walls = listOf(
                MapWall(0.35f, 0.20f, 0.44f, 0.42f),
                MapWall(0.56f, 0.22f, 0.65f, 0.42f),
                MapWall(0.20f, 0.50f, 0.38f, 0.64f),
                MapWall(0.62f, 0.50f, 0.80f, 0.64f)
            )
        ),
        TacticalMapSpec(
            id = "inferno",
            name = "Inferno",
            themeHint = "Борьба за Банан, плотные смоки и ретейки",
            aSite = MapPoint(0.76f, 0.28f),
            bSite = MapPoint(0.24f, 0.24f),
            midPoint = MapPoint(0.52f, 0.54f),
            ctSpawn = MapPoint(0.48f, 0.14f),
            tSpawn = MapPoint(0.50f, 0.87f),
            walls = listOf(
                MapWall(0.14f, 0.40f, 0.26f, 0.66f),
                MapWall(0.36f, 0.30f, 0.48f, 0.48f),
                MapWall(0.58f, 0.34f, 0.72f, 0.48f),
                MapWall(0.42f, 0.66f, 0.60f, 0.76f)
            )
        ),
        TacticalMapSpec(
            id = "nuke",
            name = "Nuke",
            themeHint = "Вертикальные плэнты, контроль улицы и быстрые стяжки CT",
            aSite = MapPoint(0.42f, 0.34f),
            bSite = MapPoint(0.62f, 0.46f),
            midPoint = MapPoint(0.25f, 0.52f),
            ctSpawn = MapPoint(0.55f, 0.14f),
            tSpawn = MapPoint(0.42f, 0.86f),
            walls = listOf(
                MapWall(0.30f, 0.22f, 0.38f, 0.46f),
                MapWall(0.48f, 0.54f, 0.74f, 0.66f),
                MapWall(0.16f, 0.26f, 0.24f, 0.42f),
                MapWall(0.72f, 0.24f, 0.84f, 0.40f)
            )
        ),
        TacticalMapSpec(
            id = "dust2",
            name = "Dust II",
            themeHint = "Снайперские дуэли на длине и контроль шорта",
            aSite = MapPoint(0.78f, 0.26f),
            bSite = MapPoint(0.22f, 0.26f),
            midPoint = MapPoint(0.50f, 0.48f),
            ctSpawn = MapPoint(0.46f, 0.14f),
            tSpawn = MapPoint(0.52f, 0.86f),
            walls = listOf(
                MapWall(0.32f, 0.24f, 0.43f, 0.44f),
                MapWall(0.57f, 0.24f, 0.68f, 0.44f),
                MapWall(0.30f, 0.58f, 0.44f, 0.72f),
                MapWall(0.58f, 0.58f, 0.74f, 0.70f)
            )
        ),
        TacticalMapSpec(
            id = "ancient",
            name = "Ancient",
            themeHint = "Жёсткие размены на миду и контроль пещеры",
            aSite = MapPoint(0.24f, 0.28f),
            bSite = MapPoint(0.76f, 0.30f),
            midPoint = MapPoint(0.50f, 0.48f),
            ctSpawn = MapPoint(0.50f, 0.13f),
            tSpawn = MapPoint(0.50f, 0.86f),
            walls = listOf(
                MapWall(0.34f, 0.34f, 0.44f, 0.56f),
                MapWall(0.56f, 0.34f, 0.66f, 0.56f),
                MapWall(0.18f, 0.58f, 0.32f, 0.70f),
                MapWall(0.68f, 0.58f, 0.82f, 0.70f)
            )
        ),
        TacticalMapSpec(
            id = "anubis",
            name = "Anubis",
            themeHint = "Агрессивная атака через воду и контроль коннектора",
            aSite = MapPoint(0.76f, 0.26f),
            bSite = MapPoint(0.24f, 0.30f),
            midPoint = MapPoint(0.50f, 0.52f),
            ctSpawn = MapPoint(0.50f, 0.14f),
            tSpawn = MapPoint(0.50f, 0.86f),
            walls = listOf(
                MapWall(0.34f, 0.24f, 0.44f, 0.40f),
                MapWall(0.56f, 0.24f, 0.66f, 0.40f),
                MapWall(0.28f, 0.56f, 0.42f, 0.68f),
                MapWall(0.58f, 0.56f, 0.72f, 0.68f)
            )
        ),
        TacticalMapSpec(
            id = "train",
            name = "Train",
            themeHint = "Открытые позиции для AWP и глубокие флешки на А",
            aSite = MapPoint(0.32f, 0.24f),
            bSite = MapPoint(0.74f, 0.36f),
            midPoint = MapPoint(0.48f, 0.52f),
            ctSpawn = MapPoint(0.54f, 0.14f),
            tSpawn = MapPoint(0.46f, 0.86f),
            walls = listOf(
                MapWall(0.18f, 0.38f, 0.36f, 0.52f),
                MapWall(0.56f, 0.24f, 0.66f, 0.46f),
                MapWall(0.40f, 0.62f, 0.58f, 0.74f),
                MapWall(0.72f, 0.56f, 0.84f, 0.70f)
            )
        )
    )

    fun mapById(id: String): TacticalMapSpec = maps.find { it.id == id } ?: maps.first()

    val equipmentCatalog: List<EquipmentItem> = listOf(
        EquipmentItem("mouse_1", EquipmentCategory.MOUSE, "Стандартная мышь 1000 Гц", "Старт", 0, "Базовый сенсор для первых турниров"),
        EquipmentItem("mouse_2", EquipmentCategory.MOUSE, "Superlight 8K Pro", "Про", 1400, "Ультралёгкая 49г, чёткий трекинг головы", aimBonus = 3, reflexBonus = 2),
        EquipmentItem("mouse_3", EquipmentCategory.MOUSE, "Carbon Zero Custom 8K", "Элита", 4800, "Индивидуальный вес и нулевая задержка клика", aimBonus = 6, reflexBonus = 4),

        EquipmentItem("mon_1", EquipmentCategory.MONITOR, "Монитор 144 Гц", "Старт", 0, "Базовая плавность картинки"),
        EquipmentItem("mon_2", EquipmentCategory.MONITOR, "Tournament 240 Гц", "Турнирный", 2600, "Меньше смазывания при резких фликах", reflexBonus = 4, aimBonus = 2),
        EquipmentItem("mon_3", EquipmentCategory.MONITOR, "LAN Arena 360 Гц DyAc", "Тир-1", 6200, "Официальный стандарт сцены IEM и BLAST", reflexBonus = 7, aimBonus = 4),
        EquipmentItem("mon_4", EquipmentCategory.MONITOR, "Pro OLED 540 Гц", "Мейджор", 12500, "Мгновенный отклик 0.03мс для пиковой реакции", reflexBonus = 11, aimBonus = 6),

        EquipmentItem("pc_1", EquipmentCategory.PC, "Домашний ПК (220 FPS)", "Старт", 0, "Хватает для праков, просадки в дымах"),
        EquipmentItem("pc_2", EquipmentCategory.PC, "ProRig 450 FPS", "Про", 3800, "Стабильный фреймтайм и чистый стрим", aimBonus = 2, streamIncomeBonus = 40),
        EquipmentItem("pc_3", EquipmentCategory.PC, "Dual-PC 750 FPS Studio", "Элита", 11000, "Топовый фреймрейт + студийный стрим", aimBonus = 4, reflexBonus = 3, streamIncomeBonus = 90),

        EquipmentItem("head_1", EquipmentCategory.HEADSET, "Игровая гарнитура", "Старт", 0, "Обычное позиционирование шагов"),
        EquipmentItem("head_2", EquipmentCategory.HEADSET, "Stage Pro IEM", "LAN", 2200, "Точное чтение шагов и флешек", aimBonus = 1, moraleResistBonus = 5),
        EquipmentItem("head_3", EquipmentCategory.HEADSET, "Custom Molded Arena IEM", "Мейджор", 5800, "Шумоизоляция стадиона и идеальная сцена звука", reflexBonus = 3, moraleResistBonus = 10),

        EquipmentItem("kb_1", EquipmentCategory.KEYBOARD, "Механическая клавиатура", "Старт", 0, "Надёжные линейные свитчи"),
        EquipmentItem("kb_2", EquipmentCategory.KEYBOARD, "RapidTrigger Hall Pro", "Элита", 3200, "Мгновенный контр-стрейф для хедшотов", aimBonus = 4, reflexBonus = 2),

        EquipmentItem("prog_1", EquipmentCategory.TRAINING_PROGRAM, "Аналитика демок (Pro Tier)", "Подписка", 2400, "+20% к эффективности всех тренировок", xpBonusPct = 20),
        EquipmentItem("prog_2", EquipmentCategory.TRAINING_PROGRAM, "Личный перформанс-коуч", "Элита", 7800, "+40% к прогрессу навыков и анти-тильт", xpBonusPct = 40, moraleResistBonus = 8),

        EquipmentItem("life_1", EquipmentCategory.LIFESTYLE, "Домашнее рабочее место", "Старт", 0, "Базовое восстановление между матчами"),
        EquipmentItem("life_2", EquipmentCategory.LIFESTYLE, "Эрго-студия и режим сна", "Комфорт", 4500, "Быстрее снимается усталость, выше мораль", energyRecoveryBonus = 12, moraleResistBonus = 6, streamIncomeBonus = 30),
        EquipmentItem("life_3", EquipmentCategory.LIFESTYLE, "Личный буткемп и физиотерапевт", "Люкс", 16000, "Максимальное восстановление на плотном календаре", energyRecoveryBonus = 24, moraleResistBonus = 14, streamIncomeBonus = 75)
    )

    val sponsors: List<SponsorBlueprint> = listOf(
        SponsorBlueprint("sp_volt", "VoltRush Energy", "Энергетик", 550, 6, 400, 0.95f, "Интеграция на стримах и баннер в профиле"),
        SponsorBlueprint("sp_glide", "GlidePad Gear", "Периферия", 1100, 8, 1800, 1.02f, "Линейка именных ковриков и мышей"),
        SponsorBlueprint("sp_hyper", "HyperSeat Pro", "Кресла", 2100, 10, 5500, 1.08f, "Амбассадор эргономики про-сцены"),
        SponsorBlueprint("sp_silicon", "NovaSilicon GPU", "Железо", 3800, 12, 14000, 1.14f, "Технологический партнёр твоей карьеры"),
        SponsorBlueprint("sp_aero", "AeroChrono Global", "Премиум", 7200, 12, 35000, 1.20f, "Глобальный бренд на сцене Мейджоров")
    )

    fun tournamentCircuitName(tier: CompetitiveTier, season: Int, cycle: Int): String = when (tier) {
        CompetitiveTier.TIER_3 -> listOf(
            "Regional Open Qualifier S$season",
            "CIS / EU Contenders LAN S$season",
            "Online Challenger Series S$season"
        )[cycle % 3]
        CompetitiveTier.TIER_2 -> listOf(
            "ESL Challenger League S$season",
            "BLAST Rising Online S$season",
            "Regional LAN Masters S$season"
        )[cycle % 3]
        CompetitiveTier.TIER_1 -> listOf(
            "ESL Pro League S$season",
            "IEM Cologne / Masters S$season",
            "BLAST Premier Finals LAN S$season"
        )[cycle % 3]
        CompetitiveTier.MAJOR -> listOf(
            "CS2 Major Championship LAN S$season",
            "IEM Katowice LAN S$season",
            "BLAST World Final LAN S$season"
        )[cycle % 3]
    }

    fun eventTypeFor(tier: CompetitiveTier, cycle: Int): TournamentEventType = when (tier) {
        CompetitiveTier.TIER_3 -> listOf(
            TournamentEventType.QUALIFIER,
            TournamentEventType.REGIONAL,
            TournamentEventType.ONLINE
        )[cycle % 3]
        CompetitiveTier.TIER_2 -> listOf(
            TournamentEventType.ONLINE,
            TournamentEventType.REGIONAL,
            TournamentEventType.LAN_MAJOR
        )[cycle % 3]
        CompetitiveTier.TIER_1, CompetitiveTier.MAJOR -> TournamentEventType.LAN_MAJOR
    }

    val agentRoster: List<AgentBlueprint> = listOf(
        AgentBlueprint(
            tier = 1,
            name = "Даниэль Тёрнер",
            agency = "Apex Esports Representation",
            quote = "«У нас есть несколько интересных предложений. Начнём с надёжного контракта и стабильной практики.»",
            negotiationBonusPct = 8,
            minReputation = 0,
            upgradeFee = 0,
            perk = "+8% к успеху переговоров и 1 скаут-поиск в неделю"
        ),
        AgentBlueprint(
            tier = 2,
            name = "Маркус Вебер",
            agency = "Nordic Pro Sports Group",
            quote = "«Клубы Тир-1 и Тир-2 следят за твоей статистикой. Выбьем бонусы за победы и защиту от скамейки.»",
            negotiationBonusPct = 18,
            minReputation = 42,
            upgradeFee = 4500,
            perk = "+18% к переговорам, повышенные зарплаты (+12%) и доступ к Тир-1/2 клубам"
        ),
        AgentBlueprint(
            tier = 3,
            name = "Елена Волкова",
            agency = "Global Major Management",
            quote = "«Твой бренд уже стоит дороже базовых ставок. Мы ведём переговоры напрямую с топ-10 организациями мира.»",
            negotiationBonusPct = 30,
            minReputation = 72,
            upgradeFee = 12000,
            perk = "+30% к переговорам, +20% к контрактам и приоритет на приглашения от Мейджор-клубов"
        )
    )

    val adCampaigns: List<AdCampaignBlueprint> = listOf(
        AdCampaignBlueprint("ad_chair", "Рекламный ролик кресел ErgoPro", "Короткая интеграция в соцсетях", 650, 180, 4, 8, 250),
        AdCampaignBlueprint("ad_energy", "Амбассадор-кампания VoltRush", "Сторис + промокод для фанатов", 1250, 340, 6, 12, 1200),
        AdCampaignBlueprint("ad_gpu", "Шоуматч и обзор NovaSilicon GPU", "Прямой эфир с демонстрацией FPS в CS2", 2400, 620, 9, 15, 3500),
        AdCampaignBlueprint("ad_watch", "Фотосессия для AeroChrono LAN", "Премиум-кампания перед крупным турниром", 4600, 1100, 12, 18, 9000)
    )
}

enum class TournamentEventType(
    val title: String,
    val badge: String,
    val venue: String,
    val isLan: Boolean,
    val popularityBonus: Int
) {
    QUALIFIER("Открытая квалификация", "QUALIFIER", "Онлайн-серверы EU / CIS", false, 2),
    REGIONAL("Региональный чемпионат", "REGIONAL", "Региональная студия", false, 4),
    ONLINE("Онлайн-лига про-уровня", "ONLINE", "Официальная лига ESL / BLAST", false, 5),
    LAN_MAJOR("Крупный LAN-турнир", "LAN ARENA", "Стадион со зрителями • Главная сцена", true, 10)
}

enum class FacilityActivity(
    val title: String,
    val wing: String,
    val subtitle: String,
    val energyCost: Int,
    val chemistryDelta: Int,
    val moraleDelta: Int,
    val motivationDelta: Int,
    val formDelta: Int,
    val recoveryDelta: Int
) {
    TRAINING_ROOM("Тренировочная комната", "Буткемп • Зал ПК", "Совместный разбор раскидок и дуэли 2v2", 14, +4, +2, +3, +4, -4),
    TEAM_SCRIM("Командный прак (Скрим)", "Праки 5v5", "Отработка выходов на плэнты и ретейков с составом", 18, +6, +3, +4, +5, -6),
    INDIVIDUAL_DRILL("Индивидуальная сессия", "DM / Aim Zone", "Тонкая работа над позиционированием и реакцией", 12, +1, +1, +4, +5, -4),
    TACTICAL_MEETING("Тактическое собрание", "Комната аналитика", "Разбор соперника с тренером и аналитиком", 8, +5, +2, +5, +3, 0),
    RECOVERY_ZONE("Зона восстановления", "Физио и лаунж", "Сон, массаж, снятие усталости и тильта", 0, +1, +7, +5, +2, +16),
    TEAM_BUILDING("Командный ужин", "Мероприятие клуба", "Укрепление отношений и снятие напряжения в составе", 6, +8, +10, +6, +1, +6)
}

data class AgentBlueprint(
    val tier: Int,
    val name: String,
    val agency: String,
    val quote: String,
    val negotiationBonusPct: Int,
    val minReputation: Int,
    val upgradeFee: Int,
    val perk: String
)

data class AdCampaignBlueprint(
    val id: String,
    val title: String,
    val description: String,
    val payout: Int,
    val fanGain: Int,
    val popularityGain: Int,
    val energyCost: Int,
    val minFans: Int
)

enum class DailyRoutineStep(val bit: Int, val title: String, val shortTitle: String) {
    NEWS_CHECK(1, "Просмотр новостей и состояния", "Новости"),
    SOLO_DRILL(2, "Индивидуальная тренировка", "Соло"),
    TEAM_PRACTICE(4, "Командная тренировка", "Прак"),
    TACTICAL_MEETING(8, "Тактическое собрание", "Тактика"),
    REST_RECOVERY(16, "Отдых и восстановление", "Отдых"),
    MATCH_PREP(32, "Подготовка и матч", "Матч")
}

