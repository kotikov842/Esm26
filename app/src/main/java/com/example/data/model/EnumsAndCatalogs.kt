package com.example.data.model

enum class PlayerRole(
    val displayName: String,
    val shortTag: String,
    val description: String
) {
    ENTRY("Энтри-фраггер", "ENTRY", "Первым выходит на плэнт, создаёт пространство и ломает оборону"),
    AWPER("Снайпер (AWP)", "AWP", "Контролирует длинные линии, делает первые фраги и держит ключевые углы"),
    LURKER("Люркер", "LURK", "Отрезает ротации соперника, заходит в спину и решает клатчи"),
    SUPPORT("Саппорт", "SUPP", "Ослепляет врагов флешками, разменивает тиммейтов и контролирует гранаты"),
    IGL("Капитан (IGL)", "IGL", "Читает экономику, задаёт темп раунда и координирует всю пятёрку")
}

enum class PlayerArchetype(
    val title: String,
    val subtitle: String,
    val aim: Int,
    val reflex: Int,
    val gameSense: Int,
    val utility: Int,
    val clutch: Int,
    val teamplay: Int
) {
    PRODIGY("Вундеркинд аима", "Бешеная стрельба, но ещё сырое понимание макро", 66, 65, 48, 45, 54, 48),
    TACTICIAN("Тактический мозг", "Отличные тайминги, гранаты и чтение соперника", 52, 50, 66, 64, 56, 62),
    CLUTCH_KING("Клатч-машина", "Хладнокровие в 1v2 и железная психика под давлением", 57, 56, 60, 52, 68, 55),
    GRINDER("Универсал FACEIT", "Сбалансированный профиль для быстрого роста в любой роли", 58, 57, 57, 56, 56, 58)
}

enum class CompetitiveTier(
    val level: Int,
    val title: String,
    val shortLabel: String,
    val minPower: Int,
    val prizePoolPerWin: Int
) {
    TIER_3(1, "Тир-3 Региональная лига", "ТИР-3", 52, 650),
    TIER_2(2, "Тир-2 Претенденты", "ТИР-2", 66, 2200),
    TIER_1(3, "Тир-1 Элитный дивизион", "ТИР-1", 78, 6500),
    MAJOR(4, "Мировой Мейджор", "MAJOR", 86, 15000);

    companion object {
        fun fromLevel(level: Int): CompetitiveTier = entries.find { it.level == level } ?: TIER_3
    }
}

enum class PersonalityTrait(val title: String, val hint: String) {
    CALM_LEADER("Спокойный лидер", "Снижает общий тильт команды после проигранных раундов"),
    TOXIC_STAR("Вспыльчивая звезда", "Высокий фрагинг, но тяжело переносит поражения"),
    SUPPORTIVE_VET("Опытный наставник", "Быстро растит химию и помогает на разборе демок"),
    YOUNG_TALENT("Молодой стрелок", "Любит агрессию и дуо-тренировки на аиме"),
    ICE_COLD("Хладнокровный", "Стабилен на LAN-сцене, редко ловит тильт")
}

enum class EquipmentCategory(val title: String) {
    MOUSE("Мышь"),
    MONITOR("Монитор"),
    PC("Компьютер"),
    HEADSET("Гарнитура"),
    KEYBOARD("Клавиатура"),
    LIFESTYLE("Комфорт и быт")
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
    val energyRecoveryBonus: Int = 0,
    val streamIncomeBonus: Int = 0,
    val tiltResistBonus: Int = 0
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

data class TeamBlueprint(
    val teamId: String,
    val name: String,
    val tag: String,
    val tier: CompetitiveTier,
    val basePower: Int,
    val baseSalary: Int,
    val region: String
)

object GameCatalog {

    val maps: List<TacticalMapSpec> = listOf(
        TacticalMapSpec(
            id = "sandstorm",
            name = "Sandstorm",
            themeHint = "Классический баланс Мида и быстрых выходов на А",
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
            id = "ember",
            name = "Ember",
            themeHint = "Узкий банан на Б и плотные ретейки через гранаты",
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
            id = "reactor",
            name = "Reactor",
            themeHint = "Сильная сторона CT и вертикальный контроль центра",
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
            id = "dune",
            name = "Dune",
            themeHint = "Снайперские дуэли на длине и открытый мид",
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
            id = "relic",
            name = "Relic",
            themeHint = "Битвы за мид и быстрые перетяжки в храме",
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
            id = "viaduct",
            name = "Viaduct",
            themeHint = "Тактические фейки и глубокий контроль коннектора",
            aSite = MapPoint(0.32f, 0.22f),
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
        ),
        TacticalMapSpec(
            id = "oasis",
            name = "Oasis",
            themeHint = "Агрессивная атака по воде и плотный контроль каналов",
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
        )
    )

    fun mapById(id: String): TacticalMapSpec = maps.find { it.id == id } ?: maps.first()

    val teams: List<TeamBlueprint> = listOf(
        // Tier 3 (Regional Mixes & Academies)
        TeamBlueprint("t3_spark", "Spark Academy", "SPK", CompetitiveTier.TIER_3, 53, 350, "СНГ"),
        TeamBlueprint("t3_kestrel", "Kestrel Five", "KST", CompetitiveTier.TIER_3, 55, 400, "СНГ"),
        TeamBlueprint("t3_nord", "Nordic Mix", "NRD", CompetitiveTier.TIER_3, 57, 450, "Европа"),
        TeamBlueprint("t3_cobalt", "Cobalt Youth", "CBL", CompetitiveTier.TIER_3, 58, 500, "Европа"),
        TeamBlueprint("t3_vanguard", "Redline Mix", "RDL", CompetitiveTier.TIER_3, 60, 550, "СНГ"),

        // Tier 2 (Challengers)
        TeamBlueprint("t2_aurora", "Aurora Pulse", "AUR", CompetitiveTier.TIER_2, 67, 1300, "СНГ"),
        TeamBlueprint("t2_valkyrie", "Valkyrie GG", "VLK", CompetitiveTier.TIER_2, 69, 1500, "Европа"),
        TeamBlueprint("t2_balkan", "Iron Wolves", "IRW", CompetitiveTier.TIER_2, 71, 1650, "Европа"),
        TeamBlueprint("t2_zenith", "Zenith Esports", "ZNT", CompetitiveTier.TIER_2, 72, 1800, "СНГ"),
        TeamBlueprint("t2_phantom", "Phantom Five", "PHN", CompetitiveTier.TIER_2, 74, 2000, "Европа"),

        // Tier 1 (Elite Division)
        TeamBlueprint("t1_kodiak", "Kodiak Pro", "KDK", CompetitiveTier.TIER_1, 79, 4200, "СНГ"),
        TeamBlueprint("t1_astralis", "Nova Stars", "NVS", CompetitiveTier.TIER_1, 81, 4800, "Европа"),
        TeamBlueprint("t1_monarch", "Monarch Gaming", "MNR", CompetitiveTier.TIER_1, 82, 5200, "Европа"),
        TeamBlueprint("t1_vortex", "Vortex Prime", "VTX", CompetitiveTier.TIER_1, 84, 5800, "СНГ"),
        TeamBlueprint("t1_obsidian", "Obsidian Club", "OBS", CompetitiveTier.TIER_1, 85, 6200, "Европа"),

        // Major Legends
        TeamBlueprint("tm_spirit", "Dragonborn", "DRG", CompetitiveTier.MAJOR, 88, 9500, "СНГ"),
        TeamBlueprint("tm_vital", "Apex Vitality", "APX", CompetitiveTier.MAJOR, 90, 11000, "Европа"),
        TeamBlueprint("tm_navi", "Born to Win", "BTW", CompetitiveTier.MAJOR, 91, 12500, "Европа"),
        TeamBlueprint("tm_faze", "Solar Clan", "SLR", CompetitiveTier.MAJOR, 92, 13500, "Мир"),
        TeamBlueprint("tm_titan", "Titan Dynasty", "TTN", CompetitiveTier.MAJOR, 94, 15000, "Мир")
    )

    val equipmentCatalog: List<EquipmentItem> = listOf(
        // Mice
        EquipmentItem("mouse_1", EquipmentCategory.MOUSE, "Офисная мышь 125 Гц", "Старт", 0, "Тяжёлый сенсор, срывы при резких фликах"),
        EquipmentItem("mouse_2", EquipmentCategory.MOUSE, "AeroLite 8K Pro", "Про", 1400, "Ультралёгкая 49г, точный сенсор", aimBonus = 3, reflexBonus = 2),
        EquipmentItem("mouse_3", EquipmentCategory.MOUSE, "Carbon Zero Custom", "Элита", 4800, "Кастомная форма под хват, мгновенный клик", aimBonus = 6, reflexBonus = 4),

        // Monitors
        EquipmentItem("mon_1", EquipmentCategory.MONITOR, "Монитор 60 Гц IPS", "Старт", 0, "Высокая задержка кадра, сложнее ловить выход"),
        EquipmentItem("mon_2", EquipmentCategory.MONITOR, "PulseView 240 Гц", "Турнирный", 2600, "Чёткая картинка в динамике", reflexBonus = 4, aimBonus = 2),
        EquipmentItem("mon_3", EquipmentCategory.MONITOR, "DyAc Arena 360 Гц", "LAN-стандарт", 6200, "Стандарт сцены Тир-1 турниров", reflexBonus = 7, aimBonus = 4),
        EquipmentItem("mon_4", EquipmentCategory.MONITOR, "HyperOLED 540 Гц", "Мейджор", 12500, "Нулевой шлейф, максимальный потолок реакции", reflexBonus = 11, aimBonus = 6),

        // PC
        EquipmentItem("pc_1", EquipmentCategory.PC, "Домашний ПК (140 FPS)", "Старт", 0, "Просадки в дымах и на стримах"),
        EquipmentItem("pc_2", EquipmentCategory.PC, "ProRig 380 FPS", "Про", 3800, "Стабильный фреймрейт и комфортные стримы", aimBonus = 2, streamIncomeBonus = 30),
        EquipmentItem("pc_3", EquipmentCategory.PC, "Dual-PC Broadcast 700 FPS", "Элита", 11000, "Отдельный стрим-ПК, идеальная плавность", aimBonus = 4, reflexBonus = 3, streamIncomeBonus = 70),

        // Headset
        EquipmentItem("head_1", EquipmentCategory.HEADSET, "Бюджетная гарнитура", "Старт", 0, "Сложно читать шаги на расстоянии"),
        EquipmentItem("head_2", EquipmentCategory.HEADSET, "Studio Pro IEM", "LAN-стандарт", 2200, "Идеальное позиционирование шагов и флешек", aimBonus = 1, tiltResistBonus = 4),
        EquipmentItem("head_3", EquipmentCategory.HEADSET, "Custom Molded Arena IEM", "Мейджор", 5800, "Полная шумоизоляция толпы на стадионе", reflexBonus = 3, tiltResistBonus = 9),

        // Keyboard
        EquipmentItem("kb_1", EquipmentCategory.KEYBOARD, "Мембранная клавиатура", "Старт", 0, "Обычное срабатывание клавиш"),
        EquipmentItem("kb_2", EquipmentCategory.KEYBOARD, "RapidTrigger Hall Pro", "Элита", 3200, "Мгновенный контр-стрейф для точных хедшотов", aimBonus = 4, reflexBonus = 2),

        // Lifestyle
        EquipmentItem("life_1", EquipmentCategory.LIFESTYLE, "Комната с родителями", "Старт", 0, "Базовый отдых между праками"),
        EquipmentItem("life_2", EquipmentCategory.LIFESTYLE, "Эрго-кресло и тихая студия", "Комфорт", 4500, "Быстрее восстанавливается энергия и ниже тильт", energyRecoveryBonus = 10, tiltResistBonus = 6, streamIncomeBonus = 25),
        EquipmentItem("life_3", EquipmentCategory.LIFESTYLE, "Личный буткемп-лофт и нутрициолог", "Люкс", 16000, "Максимальное восстановление и премиальный медиа-фон", energyRecoveryBonus = 20, tiltResistBonus = 12, streamIncomeBonus = 60)
    )

    val sponsors: List<SponsorBlueprint> = listOf(
        SponsorBlueprint("sp_volt", "VoltRush Energy", "Энергетик", 450, 6, 400, 0.95f, "Реклама баночки на стриме и баннер в профиле"),
        SponsorBlueprint("sp_glide", "GlidePad Gear", "Коврики и мыши", 950, 8, 1800, 1.02f, "Тестирование девайсов и упоминания в интервью"),
        SponsorBlueprint("sp_hyper", "HyperSeat Pro", "Игровые кресла", 1800, 10, 5500, 1.08f, "Именное кресло и еженедельные интеграции"),
        SponsorBlueprint("sp_silicon", "NovaSilicon GPU", "Железо", 3400, 12, 14000, 1.14f, "Главный технологический партнёр твоей карьеры"),
        SponsorBlueprint("sp_aero", "AeroWatch Global", "Премиум-бренд", 6200, 12, 35000, 1.20f, "Глобальный амбассадор на сцене Мейджоров")
    )

    val teammatePoolNicknames = listOf(
        "karr1x", "s1ren", "m0nesk", "b1tzy", "sh1roV", "zorteX", "n1koL",
        "ropzY", "ax1leR", "fl1tZ", "donkR", "jLix", "w0nder", "brokY",
        "torz1", "spinxQ", "chopP", "mag1x", "twistV", "el1geN", "frozenX", "rainK"
    )
}
