package com.example.model

import com.example.R

object StaticGameCatalog {

    val activeSeasonalEvent = SeasonalEventDefinition(
        id = "midnight_crescent_gala",
        title = "Đêm Hội Trăng Huyền",
        subtitle = "Midnight Crescent Gala • Mùa I",
        seasonTag = "SỰ KIỆN GIỚI HẠN",
        daysRemaining = 14,
        featuredHeroineId = "moon_selene",
        loreSummary = "Khi vầng trăng tím mọc trên Tháp Vô Tận, Nguyệt Ảnh Nữ Vương Selene thức tỉnh. Vượt phó bản mùa để thu thập Huy Hiệu Trăng và triệu hồi thẻ UR giới hạn."
    )

    val heroines: List<HeroineDefinition> = listOf(
        HeroineDefinition(
            id = "moon_selene",
            name = "Selene",
            title = "Nguyệt Ảnh Nữ Vương",
            element = ElementType.VOID,
            rarity = Rarity.UR,
            role = "Pháp Sư Ám Ảnh",
            lore = "Người nắm giữ Cổ Thư Ánh Trăng ở tầng cao nhất Tháp Obsidian. Nụ cười dịu dàng của nàng ẩn chứa ma pháp xuyên thấu màn đêm.",
            portraitResId = R.drawable.img_selene_portrait_1796438443076,
            baseHp = 1320,
            baseAtk = 340,
            baseDef = 135,
            baseSpd = 118,
            basicSkill = SkillSpec(
                name = "Nguyệt Tiễn",
                description = "Bắn tia sáng trăng gây 105% sát thương phép lên 1 kẻ địch.",
                energyCost = 0,
                powerScale = 1.05,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Mưa Hoa Tím",
                description = "Triệu hồi cơn mưa cánh hoa ánh trăng gây 145% sát thương toàn bộ kẻ địch.",
                energyCost = 2,
                powerScale = 1.45,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            ultimateSkill = SkillSpec(
                name = "Nhật Thực Vĩnh Hằng",
                description = "Giải phóng Cổ Thư Vô Cực, gây 245% sát thương Ám lên toàn đội hình địch.",
                energyCost = 4,
                powerScale = 2.45,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            bondSecret = "Dưới ánh trăng tròn, Selene chỉ cho phép duy nhất Chỉ Huy chạm vào trang cuối của Cổ Thư Ánh Trăng.",
            seasonalLimited = true
        ),
        HeroineDefinition(
            id = "valkyrie_seraphina",
            name = "Seraphina",
            title = "Nữ Thần Huyết Nguyệt",
            element = ElementType.FIRE,
            rarity = Rarity.UR,
            role = "Chiến Binh Tiên Phong",
            lore = "Nữ hoàng kỵ sĩ mang ngọn giáo phượng hoàng rực cháy. Trên chiến trường, giáp đen viền vàng của nàng luôn là ngọn cờ chiến thắng.",
            portraitResId = R.drawable.img_seraphina_portrait_1796438444010,
            baseHp = 1520,
            baseAtk = 325,
            baseDef = 165,
            baseSpd = 114,
            basicSkill = SkillSpec(
                name = "Thương Hỏa Kích",
                description = "Đâm thương rực lửa gây 110% sát thương Hỏa lên mục tiêu.",
                energyCost = 0,
                powerScale = 1.10,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Vũ Điệu Diệm Long",
                description = "Xoáy ngọn giáo lửa gây 195% sát thương đơn mục tiêu cực mạnh.",
                energyCost = 2,
                powerScale = 1.95,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            ultimateSkill = SkillSpec(
                name = "Thiên Hỏa Giáng Lâm",
                description = "Giáng ngọn giáo mặt trời thiêu rụi toàn bộ kẻ địch với 235% sát thương Hỏa.",
                energyCost = 4,
                powerScale = 2.35,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            bondSecret = "Seraphina tháo chiếc vương miện chiến trận mỗi khi đêm xuống và pha trà hoa hồng chờ Chỉ Huy trở về."
        ),
        HeroineDefinition(
            id = "radiant_aurelia",
            name = "Aurelia",
            title = "Thánh Nữ Quang Minh",
            element = ElementType.RADIANT,
            rarity = Rarity.SSR,
            role = "Hỗ Trợ & Hộ Thuẫn",
            lore = "Đôi cánh ánh sáng của Aurelia che chở cho đồng đội trước mọi bóng tối. Tiếng chuông thánh đường vang lên là lúc vết thương liền lành.",
            portraitResId = R.drawable.img_aurelia_portrait_1796438443475,
            baseHp = 1480,
            baseAtk = 235,
            baseDef = 175,
            baseSpd = 112,
            basicSkill = SkillSpec(
                name = "Kiếm Thánh Quang",
                description = "Chém luồng sáng vàng gây 100% sát thương Quang lên 1 kẻ địch.",
                energyCost = 0,
                powerScale = 1.0,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Thánh Quang Chữa Lành",
                description = "Hồi phục HP cho toàn bộ đồng đội theo 135% ATK của Aurelia.",
                energyCost = 2,
                powerScale = 1.35,
                effectType = SkillEffectType.HEAL_TEAM
            ),
            ultimateSkill = SkillSpec(
                name = "Khiên Thiên Thần",
                description = "Ban tặng Khiên Thánh (160% ATK) và hồi phục nhẹ cho toàn đội hình.",
                energyCost = 4,
                powerScale = 1.60,
                effectType = SkillEffectType.SHIELD_TEAM
            ),
            bondSecret = "Mỗi chiếc lông vũ vàng rơi xuống từ cánh Aurelia đều mang theo lời chúc bình an dành riêng cho bạn."
        ),
        HeroineDefinition(
            id = "frost_yuki",
            name = "Yuki",
            title = "Băng Tuyết Công Chúa",
            element = ElementType.FROST,
            rarity = Rarity.SSR,
            role = "Pháp Sư Khống Chế",
            lore = "Công chúa phương Bắc với vẻ đẹp băng giá thanh tao. Quyền trượng pha lê của nàng có thể đóng băng cả dòng thời gian.",
            portraitResId = R.drawable.img_yuki_portrait_1796438446248,
            baseHp = 1260,
            baseAtk = 290,
            baseDef = 138,
            baseSpd = 116,
            basicSkill = SkillSpec(
                name = "Mũi Băng Tinh",
                description = "Phóng tinh thể băng gây 105% sát thương Băng lên 1 kẻ địch.",
                energyCost = 0,
                powerScale = 1.05,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Bão Tuyết Cực Quang",
                description = "Triệu hồi bão tuyết gây 130% sát thương Băng lên toàn đội hình địch.",
                energyCost = 2,
                powerScale = 1.30,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            ultimateSkill = SkillSpec(
                name = "Vĩnh Băng Cung Điện",
                description = "Đóng băng chiến trường với 210% sát thương Băng toàn diện.",
                energyCost = 4,
                powerScale = 2.10,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            bondSecret = "Dù mang danh công chúa băng giá, đôi tay Yuki luôn ấm lên mỗi khi nắm tay Chỉ Huy đi dạo dưới cực quang."
        ),
        HeroineDefinition(
            id = "wind_sylphie",
            name = "Sylphie",
            title = "Phong Linh Vũ Cơ",
            element = ElementType.WIND,
            rarity = Rarity.SR,
            role = "Sát Thủ Tốc Độ",
            lore = "Vũ công của những cơn lốc ngọc lục bảo. Nàng di chuyển nhanh hơn cả gió đêm và tung những đường kiếm không thể né tránh.",
            portraitResId = R.drawable.img_sylphie_portrait_1796438471087,
            baseHp = 1100,
            baseAtk = 255,
            baseDef = 115,
            baseSpd = 124,
            basicSkill = SkillSpec(
                name = "Song Đao Gió",
                description = "Chém nhanh hai nhịp gây 105% sát thương Phong.",
                energyCost = 0,
                powerScale = 1.05,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Khúc Nhạc Cuồng Phong",
                description = "Tăng 30% ATK cho toàn đội trong lượt kế tiếp.",
                energyCost = 2,
                powerScale = 0.30,
                effectType = SkillEffectType.BUFF_ATK
            ),
            ultimateSkill = SkillSpec(
                name = "Vũ Điệu Lốc Xoáy",
                description = "Tấn công chớp nhoáng toàn bộ kẻ địch với 185% sát thương Phong.",
                energyCost = 4,
                powerScale = 1.85,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            bondSecret = "Sylphie thích ngồi trên mái tháp chuông để tập điệu múa mới và luôn đợi bạn là khán giả đầu tiên."
        ),
        HeroineDefinition(
            id = "fire_kagura",
            name = "Kagura",
            title = "Hồ Ly Diệm Hỏa",
            element = ElementType.FIRE,
            rarity = Rarity.SR,
            role = "Xạ Thủ Ma Pháp",
            lore = "Thiếu nữ hồ ly quyến rũ giữ ngọn lửa thiêng phương Đông. Từng cái phất quạt của nàng thắp sáng bầu trời bằng hoa lửa rực rỡ.",
            portraitResId = R.drawable.img_kagura_portrait_1796438472689,
            baseHp = 1150,
            baseAtk = 260,
            baseDef = 120,
            baseSpd = 109,
            basicSkill = SkillSpec(
                name = "Hồ Hỏa Đạn",
                description = "Bắn cầu lửa hồ ly gây 108% sát thương Hỏa.",
                energyCost = 0,
                powerScale = 1.08,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Quạt Bách Hoa Hỏa",
                description = "Thiêu đốt một mục tiêu với 175% sát thương Hỏa.",
                energyCost = 2,
                powerScale = 1.75,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            ultimateSkill = SkillSpec(
                name = "Cửu Vĩ Diệm Vũ",
                description = "Triệu hồi 9 đuôi lửa quét sạch kẻ địch với 195% sát thương Hỏa.",
                energyCost = 4,
                powerScale = 1.95,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            bondSecret = "Đôi tai hồ ly của Kagura khẽ rung lên đầy vui sướng mỗi khi bạn khen món bánh đậu đỏ nàng tự làm."
        ),
        HeroineDefinition(
            id = "frost_linnea",
            name = "Linnea",
            title = "Thủ Vệ Lam Băng",
            element = ElementType.FROST,
            rarity = Rarity.R,
            role = "Đỡ Đòn",
            lore = "Kỵ sĩ cận vệ trung thành bảo vệ Cổng Băng. Tấm khiên pha lê của nàng đủ sức chặn đứng đòn công phá của ác quỷ.",
            portraitResId = R.drawable.img_linnea_portrait_1796438472448,
            baseHp = 1360,
            baseAtk = 185,
            baseDef = 160,
            baseSpd = 98,
            basicSkill = SkillSpec(
                name = "Khiên Kích",
                description = "Đánh bằng khiên băng gây 95% sát thương Băng.",
                energyCost = 0,
                powerScale = 0.95,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Thành Trì Pha Lê",
                description = "Tạo khiên bảo vệ toàn đội tương đương 115% ATK của Linnea.",
                energyCost = 2,
                powerScale = 1.15,
                effectType = SkillEffectType.SHIELD_TEAM
            ),
            ultimateSkill = SkillSpec(
                name = "Băng Hàn Đột Kích",
                description = "Đập vỡ mặt đất băng gây 165% sát thương đơn mục tiêu.",
                energyCost = 4,
                powerScale = 1.65,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            bondSecret = "Linnea luôn đánh bóng tấm khiên của mình thật sáng chỉ để soi gương trước khi gặp Chỉ Huy."
        ),
        HeroineDefinition(
            id = "wind_lyra",
            name = "Lyra",
            title = "Cung Thủ Thanh Phong",
            element = ElementType.WIND,
            rarity = Rarity.R,
            role = "Xạ Thủ",
            lore = "Nữ cung thủ tinh anh của Rừng Cổ Thụ. Mỗi mũi tên gió của nàng đều mang âm thanh ngân vang như dây đàn hạc.",
            portraitResId = R.drawable.img_lyra_portrait_1796438472952,
            baseHp = 1020,
            baseAtk = 225,
            baseDef = 105,
            baseSpd = 111,
            basicSkill = SkillSpec(
                name = "Tiễn Thanh Phong",
                description = "Bắn tên gió chính xác gây 102% sát thương Phong.",
                energyCost = 0,
                powerScale = 1.02,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            activeSkill = SkillSpec(
                name = "Mưa Tên Ngọc Bích",
                description = "Bắn loạt tên lên toàn bộ kẻ địch gây 115% sát thương Phong.",
                energyCost = 2,
                powerScale = 1.15,
                effectType = SkillEffectType.AOE_DAMAGE
            ),
            ultimateSkill = SkillSpec(
                name = "Nhất Tiễn Xuyên Vân",
                description = "Tụ gió cực đại bắn xuyên tim mục tiêu gây 200% sát thương Phong.",
                energyCost = 4,
                powerScale = 2.0,
                effectType = SkillEffectType.SINGLE_DAMAGE
            ),
            bondSecret = "Lyra từng khắc tên Chỉ Huy lên mũi tên bạc may mắn mà nàng luôn mang bên mình."
        )
    )

    fun heroineById(id: String): HeroineDefinition =
        heroines.firstOrNull { it.id == id } ?: heroines.first()

    val campaignStages: List<StageDefinition> = listOf(
        StageDefinition(
            index = 1,
            id = "camp_1",
            mode = BattleMode.CAMPAIGN,
            title = "1-1: Rừng Sương Tím",
            subtitle = "Khởi đầu hành trình kiếm Vàng & Ngọc",
            recommendedPower = 2400,
            goldReward = 750L,
            gemReward = 160L,
            expPotionReward = 6L,
            tomeReward = 2L,
            eventTokenReward = 0L,
            enemies = listOf(
                EnemyDefinition("e1", "Bóng Ma Rừng", "Lính Gác", ElementType.WIND, 1400, 175, 80, 92),
                EnemyDefinition("e2", "Sói Hoàng Hôn", "Thú Săn", ElementType.FROST, 1650, 195, 85, 96)
            )
        ),
        StageDefinition(
            index = 2,
            id = "camp_2",
            mode = BattleMode.CAMPAIGN,
            title = "1-2: Phế Tích Hoàng Kim",
            subtitle = "Kho báu cổ đại bị canh giữ",
            recommendedPower = 3800,
            goldReward = 1100L,
            gemReward = 200L,
            expPotionReward = 8L,
            tomeReward = 3L,
            eventTokenReward = 0L,
            enemies = listOf(
                EnemyDefinition("e3", "Kỵ Sĩ Rỉ Sét", "Vệ Binh", ElementType.FIRE, 2100, 235, 110, 94),
                EnemyDefinition("e4", "Ác Linh Lửa", "Pháp Sư", ElementType.FIRE, 1950, 265, 95, 102),
                EnemyDefinition("e5", "Cận Vệ Băng", "Khiên Binh", ElementType.FROST, 2400, 220, 125, 88)
            )
        ),
        StageDefinition(
            index = 3,
            id = "camp_3",
            mode = BattleMode.CAMPAIGN,
            title = "1-3: Đại Sảnh Nguyệt Thạch",
            subtitle = "Đối đầu Thủ Lĩnh Tà Ánh",
            recommendedPower = 5400,
            goldReward = 1550L,
            gemReward = 280L,
            expPotionReward = 12L,
            tomeReward = 5L,
            eventTokenReward = 0L,
            enemies = listOf(
                EnemyDefinition("e6", "Hộ Vệ Thạch Anh", "Lính Gác", ElementType.VOID, 2900, 285, 130, 98),
                EnemyDefinition("e7", "Tướng Quân Hắc Ám", "Boss Chương 1", ElementType.VOID, 4200, 340, 150, 108, isBoss = true),
                EnemyDefinition("e8", "Ảnh Điệp", "Hỗ Trợ", ElementType.WIND, 2400, 270, 105, 114)
            )
        ),
        StageDefinition(
            index = 4,
            id = "camp_4",
            mode = BattleMode.CAMPAIGN,
            title = "2-1: Cung Điện Cực Quang",
            subtitle = "Thử thách băng giá & sấm chớp",
            recommendedPower = 7500,
            goldReward = 2100L,
            gemReward = 320L,
            expPotionReward = 16L,
            tomeReward = 7L,
            eventTokenReward = 0L,
            enemies = listOf(
                EnemyDefinition("e9", "Kỵ Sĩ Tuyết", "Tiên Phong", ElementType.FROST, 4100, 360, 165, 104),
                EnemyDefinition("e10", "Thiên Sứ Sa Ngã", "Boss Chương 2", ElementType.RADIANT, 5800, 420, 185, 115, isBoss = true),
                EnemyDefinition("e11", "Tinh Linh Gió", "Xạ Thủ", ElementType.WIND, 3600, 385, 135, 120)
            )
        ),
        StageDefinition(
            index = 5,
            id = "camp_5",
            mode = BattleMode.CAMPAIGN,
            title = "2-2: Ngai Vàng Hư Không",
            subtitle = "Trận chiến đỉnh cao kiếm nhiều tài nguyên",
            recommendedPower = 10500,
            goldReward = 3200L,
            gemReward = 480L,
            expPotionReward = 24L,
            tomeReward = 10L,
            eventTokenReward = 0L,
            enemies = listOf(
                EnemyDefinition("e12", "Hộ Pháp Đỏ", "Đấu Sĩ", ElementType.FIRE, 5400, 460, 195, 112),
                EnemyDefinition("e13", "Ma Vương Obsidian", "Đại Boss", ElementType.VOID, 8200, 540, 225, 122, isBoss = true),
                EnemyDefinition("e14", "Phán Quan Ánh Sáng", "Pháp Sư", ElementType.RADIANT, 4900, 490, 175, 116)
            )
        )
    )

    val eventStages: List<StageDefinition> = listOf(
        StageDefinition(
            index = 1,
            id = "evt_1",
            mode = BattleMode.SEASONAL_EVENT,
            title = "Mùa 1: Cổng Trăng Huyền",
            subtitle = "Thu thập Huy Hiệu Trăng Đêm",
            recommendedPower = 2600,
            goldReward = 900L,
            gemReward = 160L,
            expPotionReward = 8L,
            tomeReward = 3L,
            eventTokenReward = 80L,
            enemies = listOf(
                EnemyDefinition("ev1", "Lính Gác Trăng Tím", "Vệ Binh", ElementType.VOID, 1700, 195, 90, 96),
                EnemyDefinition("ev2", "Hồ Điệp Ảo Ảnh", "Tinh Linh", ElementType.WIND, 1550, 210, 85, 105)
            )
        ),
        StageDefinition(
            index = 2,
            id = "evt_2",
            mode = BattleMode.SEASONAL_EVENT,
            title = "Mùa 2: Vườn Hoa Lavender",
            subtitle = "Ải săn Ngọc & Huy Hiệu Mùa",
            recommendedPower = 4800,
            goldReward = 1400L,
            gemReward = 240L,
            expPotionReward = 12L,
            tomeReward = 5L,
            eventTokenReward = 140L,
            enemies = listOf(
                EnemyDefinition("ev3", "Kỵ Sĩ Nguyệt Thực", "Tiên Phong", ElementType.VOID, 2900, 280, 125, 104),
                EnemyDefinition("ev4", "Băng Hồn Vũ Nữ", "Pháp Sư", ElementType.FROST, 2700, 310, 115, 112),
                EnemyDefinition("ev5", "Ảnh Vệ Tối Cao", "Hỗ Trợ", ElementType.FIRE, 2800, 290, 120, 102)
            )
        ),
        StageDefinition(
            index = 3,
            id = "evt_3",
            mode = BattleMode.SEASONAL_EVENT,
            title = "Mùa 3: Tháp Đồng Hồ Pha Lê",
            subtitle = "Thử thách boss sự kiện theo mùa",
            recommendedPower = 7800,
            goldReward = 2200L,
            gemReward = 360L,
            expPotionReward = 18L,
            tomeReward = 8L,
            eventTokenReward = 220L,
            enemies = listOf(
                EnemyDefinition("ev6", "Hộ Thần Trăng Bạc", "Vệ Binh", ElementType.RADIANT, 4300, 380, 165, 110),
                EnemyDefinition("ev7", "Ảo Ảnh Selene", "Boss Sự Kiện", ElementType.VOID, 6600, 460, 190, 120, isBoss = true),
                EnemyDefinition("ev8", "Tinh Tú Hắc Ám", "Pháp Sư", ElementType.VOID, 3900, 410, 150, 116)
            )
        ),
        StageDefinition(
            index = 4,
            id = "evt_4",
            mode = BattleMode.SEASONAL_EVENT,
            title = "Mùa 4: Đỉnh Tháp Nhật Thực",
            subtitle = "Phó bản cao cấp rơi nhiều Huy Hiệu",
            recommendedPower = 11200,
            goldReward = 3600L,
            gemReward = 520L,
            expPotionReward = 28L,
            tomeReward = 12L,
            eventTokenReward = 360L,
            enemies = listOf(
                EnemyDefinition("ev9", "Long Tướng Hắc Nguyệt", "Tiên Phong", ElementType.FIRE, 6200, 500, 210, 118),
                EnemyDefinition("ev10", "Nữ Hoàng Bóng Đêm", "Boss Tối Thượng", ElementType.VOID, 9400, 590, 235, 126, isBoss = true),
                EnemyDefinition("ev11", "Sứ Giả Cực Quang", "Hỗ Trợ", ElementType.FROST, 5600, 495, 195, 120)
            )
        )
    )

    val seasonalMilestones: List<SeasonalMilestone> = listOf(
        SeasonalMilestone("ms_stage_1", 1, "Chinh phục Ải Mùa 1", gemsReward = 320L, goldReward = 1500L, expPotionsReward = 10L),
        SeasonalMilestone("ms_stage_2", 2, "Chinh phục Ải Mùa 2", gemsReward = 480L, goldReward = 2500L, expPotionsReward = 15L),
        SeasonalMilestone("ms_stage_3", 3, "Đánh bại Ảo Ảnh Selene", gemsReward = 800L, goldReward = 4000L, expPotionsReward = 25L),
        SeasonalMilestone("ms_stage_4", 4, "Bá Chủ Đêm Hội Trăng Huyền", gemsReward = 1600L, goldReward = 8000L, expPotionsReward = 40L)
    )

    val eventShopItems: List<EventShopItem> = listOf(
        EventShopItem(
            id = "shop_selene_shards",
            title = "15 Mảnh UR Selene",
            description = "Triệu hồi hoặc Thức Tỉnh sao cho Nguyệt Ảnh Nữ Vương.",
            tokenCost = 300L,
            rewardType = EventShopRewardType.SELENE_SHARDS
        ),
        EventShopItem(
            id = "shop_gems_pack",
            title = "Rương 480 Ngọc Tinh Tú",
            description = "Dùng để quay Gacha tại Banner Sự Kiện Mùa.",
            tokenCost = 220L,
            rewardType = EventShopRewardType.GEMS_PACK
        ),
        EventShopItem(
            id = "shop_gold_pack",
            title = "Túi 5.000 Vàng Hoàng Gia",
            description = "Nguồn Vàng dồi dào để nâng cấp kỹ năng và trang bị.",
            tokenCost = 120L,
            rewardType = EventShopRewardType.GOLD_PACK
        ),
        EventShopItem(
            id = "shop_potions",
            title = "20 Bình EXP Tinh Tú",
            description = "Tăng cấp nhanh chóng cho đội hình 4 tướng.",
            tokenCost = 100L,
            rewardType = EventShopRewardType.POTION_PACK
        ),
        EventShopItem(
            id = "shop_tomes",
            title = "8 Sách Kỹ Năng Cổ",
            description = "Nâng cấp sức mạnh Tuyệt Kỹ của các nữ anh hùng.",
            tokenCost = 140L,
            rewardType = EventShopRewardType.TOME_PACK
        )
    )
}
