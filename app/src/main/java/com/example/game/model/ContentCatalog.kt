package com.example.game.model

object ContentCatalog {

    val biomes: List<BiomeDefinition> = listOf(
        BiomeDefinition(
            id = 1,
            nameFa = "معبد آبشارهای نئونی",
            subtitleFa = "ویرانه‌های سنگی خزه‌گرفته با ریل‌های فیروزه‌ای و سرخابی",
            skyTopColor = 0xFF07131E,
            skyBottomColor = 0xFF102A3A,
            ruinStoneColor = 0xFF20383C,
            groundTopColor = 0xFF28484D,
            neonPrimaryColor = 0xFF00E5FF,
            neonSecondaryColor = 0xFFFF2E93,
            ambientAccentColor = 0xFF4CE0B3,
            weatherType = WeatherType.WATERFALL_MIST,
        ),
        BiomeDefinition(
            id = 2,
            nameFa = "جنگل کریستالی مه‌آلود",
            subtitleFa = "درختان بیونیک و قارچ‌های نورانی زمردی",
            skyTopColor = 0xFF061614,
            skyBottomColor = 0xFF0F2E28,
            ruinStoneColor = 0xFF1A3A30,
            groundTopColor = 0xFF245242,
            neonPrimaryColor = 0xFF00E676,
            neonSecondaryColor = 0xFF00E5FF,
            ambientAccentColor = 0xFFA7FFEB,
            weatherType = WeatherType.SPORE_DRIFT,
        ),
        BiomeDefinition(
            id = 3,
            nameFa = "کوره‌های صنعتی زیرزمینی",
            subtitleFa = "کارخانه‌های متروکه با خطوط تولید مذاب",
            skyTopColor = 0xFF170B08,
            skyBottomColor = 0xFF2B140E,
            ruinStoneColor = 0xFF362420,
            groundTopColor = 0xFF4A302A,
            neonPrimaryColor = 0xFFFF8A00,
            neonSecondaryColor = 0xFFFF3D5A,
            ambientAccentColor = 0xFFFFAB40,
            weatherType = WeatherType.EMBER_ASH,
        ),
        BiomeDefinition(
            id = 4,
            nameFa = "قله‌های یخی سایبری",
            subtitleFa = "کوهستان‌های برفی با دکل‌های مخابراتی یخ‌زده",
            skyTopColor = 0xFF091428,
            skyBottomColor = 0xFF1B3358,
            ruinStoneColor = 0xFF2A4163,
            groundTopColor = 0xFF45668E,
            neonPrimaryColor = 0xFF70F3FF,
            neonSecondaryColor = 0xFF82B1FF,
            ambientAccentColor = 0xFFE1F5FE,
            weatherType = WeatherType.SNOW_STORM,
        ),
        BiomeDefinition(
            id = 5,
            nameFa = "بیابان تندباد مغناطیسی",
            subtitleFa = "تپه‌های شن طلایی و مجسمه‌های فرسوده الکتریکی",
            skyTopColor = 0xFF1E1308,
            skyBottomColor = 0xFF3E2712,
            ruinStoneColor = 0xFF4F3822,
            groundTopColor = 0xFF75522F,
            neonPrimaryColor = 0xFFFFD54F,
            neonSecondaryColor = 0xFFFF6D00,
            ambientAccentColor = 0xFFFFE082,
            weatherType = WeatherType.SAND_SPARKS,
        ),
        BiomeDefinition(
            id = 6,
            nameFa = "کلانشهر آسمان‌خراش‌ها",
            subtitleFa = "بام برج‌های بارانی در شهر نئون‌باران",
            skyTopColor = 0xFF0B071E,
            skyBottomColor = 0xFF1D1242,
            ruinStoneColor = 0xFF221B3F,
            groundTopColor = 0xFF302657,
            neonPrimaryColor = 0xFFFF2E93,
            neonSecondaryColor = 0xFF00E5FF,
            ambientAccentColor = 0xFFB388FF,
            weatherType = WeatherType.NEON_RAIN,
        ),
        BiomeDefinition(
            id = 7,
            nameFa = "اسکله و بندرگاه سایه",
            subtitleFa = "پل‌های اسکله و کشتی‌های زرهی در مه شبانه",
            skyTopColor = 0xFF05111A,
            skyBottomColor = 0xFF0D2736,
            ruinStoneColor = 0xFF1D3342,
            groundTopColor = 0xFF2B4659,
            neonPrimaryColor = 0xFF00B8D4,
            neonSecondaryColor = 0xFF64FFDA,
            ambientAccentColor = 0xFF84FFFF,
            weatherType = WeatherType.ACID_DRIZZLE,
        ),
        BiomeDefinition(
            id = 8,
            nameFa = "غارهای ماگمای دیجیتال",
            subtitleFa = "تونل‌های آتشفشانی با کریستال‌های یاقوتی",
            skyTopColor = 0xFF1A050A,
            skyBottomColor = 0xFF380B14,
            ruinStoneColor = 0xFF3D1920,
            groundTopColor = 0xFF57222B,
            neonPrimaryColor = 0xFFFF3D5A,
            neonSecondaryColor = 0xFFFFAB00,
            ambientAccentColor = 0xFFFF6E40,
            weatherType = WeatherType.LAVA_CINDERS,
        ),
        BiomeDefinition(
            id = 9,
            nameFa = "پایگاه تحقیقاتی مدار صفر",
            subtitleFa = "آزمایشگاه‌های مداری با جاذبه کنترل‌شده",
            skyTopColor = 0xFF050816,
            skyBottomColor = 0xFF111C3D,
            ruinStoneColor = 0xFF222E50,
            groundTopColor = 0xFF32426E,
            neonPrimaryColor = 0xFF00E5FF,
            neonSecondaryColor = 0xFF9D4EDD,
            ambientAccentColor = 0xFF80D8FF,
            weatherType = WeatherType.ZERO_G_ORBS,
        ),
        BiomeDefinition(
            id = 10,
            nameFa = "قلعه هسته نهایی",
            subtitleFa = "دژ مرکزی فرمانروای ماشین‌ها در بُعد تاریک",
            skyTopColor = 0xFF090412,
            skyBottomColor = 0xFF210930,
            ruinStoneColor = 0xFF281238,
            groundTopColor = 0xFF3B1A52,
            neonPrimaryColor = 0xFFFF2E93,
            neonSecondaryColor = 0xFFFFD54F,
            ambientAccentColor = 0xFFEA80FC,
            weatherType = WeatherType.VOID_LIGHTNING,
        ),
    )

    val heroes: List<HeroDefinition> = listOf(
        HeroDefinition(1, "سایبر رانر آلفا", "قهرمان پیش‌فرض ویرانه‌ها", 0xFF1565C0, 0xFF00B0FF, 0xFFFF8A00, 0xFF00E5FF, 110, 410f, 1.00f, 0.12f, 2, HeroTrait.PLASMA_SURGE, 0L, 0),
        HeroDefinition(2, "نوا سرخابی", "مبارز سرعتی نئون", 0xFFC2185B, 0xFFFF4081, 0xFF00E5FF, 0xFFFF2E93, 100, 445f, 1.05f, 0.16f, 2, HeroTrait.SKY_DANCER, 180L, 1),
        HeroDefinition(3, "تایتان فولاد", "نگهبان زره سنگین", 0xFF37474F, 0xFF78909C, 0xFFFFAB00, 0xFF90A4AE, 165, 360f, 1.25f, 0.10f, 2, HeroTrait.IRON_CORE, 240L, 2),
        HeroDefinition(4, "شبح زمردین", "تک‌تیرانداز جنگل کریستال", 0xFF00695C, 0xFF00E676, 0xFFFFD54F, 0xFF00E676, 105, 425f, 1.10f, 0.22f, 2, HeroTrait.CRIT_EDGE, 300L, 0),
        HeroDefinition(5, "سولار فینیکس", "جنگجوی شعله طلایی", 0xFFD84315, 0xFFFF9100, 0xFFFFFF00, 0xFFFF6D00, 120, 415f, 1.18f, 0.15f, 2, HeroTrait.OVERDRIVE_GEN, 360L, 1),
        HeroDefinition(6, "کرایو زرو", "شکارچی قله‌های یخی", 0xFF0277BD, 0xFF80D8FF, 0xFFFFFFFF, 0xFF40C4FF, 125, 405f, 1.15f, 0.18f, 2, HeroTrait.ENERGY_VAMP, 420L, 2),
        HeroDefinition(7, "مگنتو ایکس", "جذب‌کننده گنج و حلقه", 0xFF4527A0, 0xFF7C4DFF, 0xFFFFD54F, 0xFFB388FF, 115, 420f, 1.10f, 0.14f, 2, HeroTrait.RING_MAGNET, 480L, 0),
        HeroDefinition(8, "نینجای خلاء", "قاتل سایه‌ها", 0xFF212121, 0xFF616161, 0xFFFF1744, 0xFFFF3D5A, 95, 465f, 1.22f, 0.28f, 3, HeroTrait.CRIT_EDGE, 550L, 1),
        HeroDefinition(9, "ولت استرایکر", "موتور الکتریکی متحرک", 0xFFF9A825, 0xFFFFEE58, 0xFF00E5FF, 0xFFFFD54F, 115, 440f, 1.16f, 0.16f, 2, HeroTrait.PLASMA_SURGE, 620L, 2),
        HeroDefinition(10, "والکری سایبر", "شوالیه بالدار نئون", 0xFF6A1B9A, 0xFFE040FB, 0xFF00E5FF, 0xFFEA80FC, 130, 420f, 1.24f, 0.18f, 3, HeroTrait.SKY_DANCER, 700L, 0),
        HeroDefinition(11, "کوبالت ۷۷", "تکاور خطوط صنعتی", 0xFF0D47A1, 0xFF448AFF, 0xFF00E676, 0xFF448AFF, 140, 395f, 1.26f, 0.15f, 2, HeroTrait.IRON_CORE, 780L, 1),
        HeroDefinition(12, "اسپکترا", "توهم لیزری رنگین", 0xFF00838F, 0xFF18FFFF, 0xFFFF2E93, 0xFF18FFFF, 110, 450f, 1.20f, 0.24f, 2, HeroTrait.OVERDRIVE_GEN, 860L, 2),
        HeroDefinition(13, "بانتی کینگ", "سلطان شکار حلقه‌ها", 0xFF8D6E63, 0xFFFFD54F, 0xFF00E676, 0xFFFFD54F, 125, 425f, 1.22f, 0.18f, 2, HeroTrait.BOUNTY_HUNTER, 950L, 0),
        HeroDefinition(14, "دراگون ماگما", "اژدهای کوره‌های مذاب", 0xFFB71C1C, 0xFFFF5252, 0xFFFFD54F, 0xFFFF5252, 145, 410f, 1.35f, 0.20f, 2, HeroTrait.ENERGY_VAMP, 1050L, 1),
        HeroDefinition(15, "آرکتیک پالس", "فرمانده قطب دیجیتال", 0xFF006064, 0xFF84FFFF, 0xFF00E5FF, 0xFF84FFFF, 135, 430f, 1.28f, 0.20f, 3, HeroTrait.RING_MAGNET, 1150L, 2),
        HeroDefinition(16, "کوانتوم شید", "مسافر بُعد کوانتومی", 0xFF311B92, 0xFF651FFF, 0xFF00E5FF, 0xFF7C4DFF, 120, 460f, 1.32f, 0.25f, 3, HeroTrait.PLASMA_SURGE, 1250L, 0),
        HeroDefinition(17, "هگز گاردین", "دژبان شبکه مرکزی", 0xFF1B5E20, 0xFF69F0AE, 0xFFFFEA00, 0xFF69F0AE, 175, 390f, 1.38f, 0.16f, 2, HeroTrait.IRON_CORE, 1400L, 1),
        HeroDefinition(18, "هایپر سونیک", "رکورددار سرعت کیهانی", 0xFF1E88E5, 0xFF00E5FF, 0xFFFFD54F, 0xFF00E5FF, 125, 490f, 1.34f, 0.24f, 3, HeroTrait.BOUNTY_HUNTER, 1550L, 2),
        HeroDefinition(19, "امپراتور نئون", "فرمانروای نور و تاریکی", 0xFF880E4F, 0xFFFF2E93, 0xFFFFD54F, 0xFFFF2E93, 155, 455f, 1.48f, 0.28f, 3, HeroTrait.OVERDRIVE_GEN, 1750L, 0),
        HeroDefinition(20, "اُمگا پرایم", "افسانه نهایی قلمروهای بی‌نهایت", 0xFF0A192F, 0xFFFFD54F, 0xFF00E5FF, 0xFFFFD54F, 190, 475f, 1.65f, 0.32f, 3, HeroTrait.ENERGY_VAMP, 2200L, 2),
    )

    val weapons: List<WeaponDefinition> = listOf(
        WeaponDefinition(1, "شمشیر پلاسمای فیروزه‌ای", WeaponKind.PLASMA_BLADE, "قوس برش گسترده و سریع دقیقاً مشابه تیغه انرژی قهرمان تصویر", 32f, 112f, 0.24f, 0xFF00E5FF, 0f, 0f, 0L),
        WeaponDefinition(2, "جفت تیغه‌های پالس", WeaponKind.TWIN_SABERS, "حملات پیاپی فوق‌سریع با نرخ ضربه دوبرابر", 22f, 92f, 0.13f, 0xFFFF2E93, 0f, 0f, 220L),
        WeaponDefinition(3, "پتک ریلی سنگین", WeaponKind.RAIL_HAMMER, "ضربه ویرانگر با موج لرزش زمین و آسیب سنگین", 56f, 125f, 0.44f, 0xFFFF8A00, 0f, 0f, 350L),
        WeaponDefinition(4, "شلاق لیزری نئون", WeaponKind.LASER_WHIP, "پرتاب شلاق نورانی با برد بسیار بلند از فاصله ایمن", 29f, 175f, 0.28f, 0xFF00E676, 0f, 0f, 480L),
        WeaponDefinition(5, "توپ فوتونی دوربرد", WeaponKind.PHOTON_CANNON, "شلیک گلوله‌های پلاسمای پرسرعت به سوی دشمنان دور", 26f, 340f, 0.22f, 0xFF64FFDA, 780f, 0f, 600L),
        WeaponDefinition(6, "چاکرام نُوا", WeaponKind.NOVA_CHAKRAM, "پرتابه حلقوی طلایی که از دشمنان عبور کرده و برمی‌گردد", 35f, 320f, 0.32f, 0xFFFFD54F, 640f, 0f, 750L),
        WeaponDefinition(7, "نیزه صاعقه ولت", WeaponKind.VOLT_SPEAR, "ضربه خطی سریع با نفوذ در سپر دشمنان", 42f, 155f, 0.26f, 0xFF448AFF, 0f, 0f, 900L),
        WeaponDefinition(8, "داس خلاء خون‌آشام", WeaponKind.VOID_SCYTHE, "تیغه تاریک بنفش که بخشی از آسیب را به جان تبدیل می‌کند", 48f, 138f, 0.30f, 0xFFEA80FC, 0f, 0.14f, 1200L),
    )

    val enemies: List<EnemyDefinition> = listOf(
        // 20 Regular / Elite Enemies
        EnemyDefinition(1, "عنکبوت مکانیکی پیشاهنگ", "مکانیکی", EnemyArchetype.SPIDER_MECH, false, 58f, 12, 135f, 28f, 0xFFCFD8DC, 0xFF455A64, 0xFFFF1744, 15, "مدل کوچک‌تر عنکبوت‌های زرهی ویرانه‌ها با پاهای تیز."),
        EnemyDefinition(2, "پهپاد گشتی لیزری", "پرنده", EnemyArchetype.HOVER_DRONE, false, 44f, 10, 150f, 22f, 0xFF37474F, 0xFF00E5FF, 0xFFFF5252, 12, "در ارتفاع کم پرواز کرده و گلوله پلاسما شلیک می‌کند."),
        EnemyDefinition(3, "برجک خودکار ثابت", "دفاعی", EnemyArchetype.LASER_TURRET, false, 65f, 14, 0f, 24f, 0xFF263238, 0xFFFF8A00, 0xFFFF1744, 16, "روی سکوهای باستانی نصب شده و به محض دیدن قهرمان شلیک می‌کند."),
        EnemyDefinition(4, "نگهبان سپردار سایبر", "زرهی", EnemyArchetype.SHIELD_TROOPER, false, 95f, 15, 95f, 26f, 0xFF1E88E5, 0xFF00E5FF, 0xFFFFD54F, 22, "سپر انرژی جلویی دارد؛ سریع حمله کنید یا با داش پشت سرش بروید."),
        EnemyDefinition(5, "نینجا دروید سرخابی", "تهاجمی", EnemyArchetype.NINJA_DROID, false, 62f, 16, 235f, 23f, 0xFF311B92, 0xFFFF2E93, 0xFFFF2E93, 24, "با سرعت بالا نزدیک می‌شود و حملات غافلگیرکننده انجام می‌دهد."),
        EnemyDefinition(6, "گراز آهنی یورش‌گر", "سنگین", EnemyArchetype.BULL_CHARGER, false, 110f, 20, 210f, 30f, 0xFF5D4037, 0xFFFF6D00, 0xFFFF3D5A, 26, "هنگام نزدیک شدن با تمام قدرت به جلو هجوم می‌آورد."),
        EnemyDefinition(7, "خرچنگ بمب‌انداز", "انفجاری", EnemyArchetype.BOMB_CRAB, false, 52f, 22, 140f, 22f, 0xFF4E342E, 0xFFFFAB00, 0xFFFF3D5A, 18, "سریع می‌دود و هنگام برخورد موج انفجار ایجاد می‌کند."),
        EnemyDefinition(8, "چشم پلاسمای معلق", "پرنده", EnemyArchetype.PLASMA_EYE, false, 70f, 14, 125f, 24f, 0xFF4A148C, 0xFFEA80FC, 0xFF00E5FF, 20, "گوی پرنده با سنسور چرخان و شلیک‌های هدف‌دار."),
        EnemyDefinition(9, "واکر سنگین صنعتی", "سنگین", EnemyArchetype.HEAVY_WALKER, false, 145f, 22, 85f, 34f, 0xFF424242, 0xFFFFAB00, 0xFFFF1744, 32, "ربات دودکش‌دار کارخانه‌های زیرزمینی با زره ضخیم."),
        EnemyDefinition(10, "عنکبوت کریستالی سمی", "مکانیکی", EnemyArchetype.SPIDER_MECH, false, 88f, 16, 165f, 28f, 0xFF004D40, 0xFF00E676, 0xFFFFEA00, 24, "در جنگل کریستال کمین کرده و جهش‌های ناگهانی دارد."),
        EnemyDefinition(11, "پهپاد یخی برف‌کوب", "پرنده", EnemyArchetype.HOVER_DRONE, false, 78f, 15, 175f, 23f, 0xFF01579B, 0xFF80D8FF, 0xFFFFFFFF, 22, "مجهز به توربین یخ‌زده و پرتابه کرایو."),
        EnemyDefinition(12, "برجک ریلی دوگانه", "دفاعی", EnemyArchetype.LASER_TURRET, false, 115f, 18, 0f, 26f, 0xFF37474F, 0xFFFF2E93, 0xFF00E5FF, 25, "دو لوله لیزر هماهنگ با نرخ شلیک بالا."),
        EnemyDefinition(13, "شوالیه سپر طلایی", "زرهی", EnemyArchetype.SHIELD_TROOPER, false, 150f, 20, 115f, 28f, 0xFFBF360C, 0xFFFFD54F, 0xFFFFFFFF, 30, "نگهبان گنجینه‌های بیابان مغناطیسی."),
        EnemyDefinition(14, "سامورایی سایه X2", "تهاجمی", EnemyArchetype.NINJA_DROID, false, 105f, 21, 260f, 24f, 0xFF1A237E, 0xFF00E5FF, 0xFFFF2E93, 30, "نسخه ارتقایافته نینجای کلانشهر با تیغه دوگانه."),
        EnemyDefinition(15, "تخریب‌گر ماگما", "سنگین", EnemyArchetype.BULL_CHARGER, false, 170f, 25, 220f, 32f, 0xFF880E4F, 0xFFFF5252, 0xFFFFD54F, 35, "با حرارت گدازه به سمت هدف می‌تازد."),
        EnemyDefinition(16, "مین جهنده مدار صفر", "انفجاری", EnemyArchetype.BOMB_CRAB, false, 80f, 24, 180f, 22f, 0xFF283593, 0xFF00E5FF, 0xFFFF1744, 24, "واحد امنیتی آزمایشگاه‌های فضایی."),
        EnemyDefinition(17, "نگهبان چشمی کوانتوم", "پرنده", EnemyArchetype.PLASMA_EYE, false, 120f, 19, 155f, 26f, 0xFF006064, 0xFF18FFFF, 0xFFFF2E93, 28, "شلیک پرتوهای پیاپی از ارتفاع بالا."),
        EnemyDefinition(18, "غولیات زرهی بُعد تاریک", "سنگین", EnemyArchetype.HEAVY_WALKER, false, 210f, 28, 105f, 36f, 0xFF212121, 0xFF9D4EDD, 0xFFFF2E93, 42, "زره سنگین قلعه هسته نهایی."),
        EnemyDefinition(19, "عنکبوت سایه الیت", "مکانیکی", EnemyArchetype.SPIDER_MECH, false, 145f, 23, 195f, 30f, 0xFF263238, 0xFFFF2E93, 0xFF00E5FF, 34, "عنکبوت تهاجمی با مفاصل تیتانیومی."),
        EnemyDefinition(20, "سنتینل محافظ هسته", "زرهی", EnemyArchetype.SHIELD_TROOPER, false, 190f, 25, 130f, 29f, 0xFF311B92, 0xFFFFD54F, 0xFFFF1744, 40, "آخرین خط دفاعی پیش از باس نهایی."),

        // 10 Unique Biome Bosses (IDs 21..30)
        EnemyDefinition(21, "آراکنید آهنی X-09 (باس)", "باس مپ ۱", EnemyArchetype.BIOME_BOSS, true, 520f, 22, 135f, 58f, 0xFFECEFF1, 0xFF37474F, 0xFFFF1744, 150, "عنکبوت مکانیکی عظیم تصویر اصلی! با پاهای هیدرولیک و توپ چشمی قرمز."),
        EnemyDefinition(22, "ملکه زنبورهای کریستالی (باس)", "باس مپ ۲", EnemyArchetype.BIOME_BOSS, true, 680f, 24, 165f, 54f, 0xFF004D40, 0xFF00E676, 0xFFFFEA00, 190, "فرمانروای جنگل بیونیک با حملات هوایی پیاپی."),
        EnemyDefinition(23, "کوره متحرک ولکان-۷ (باس)", "باس مپ ۳", EnemyArchetype.BIOME_BOSS, true, 860f, 27, 115f, 62f, 0xFF4E342E, 0xFFFF6D00, 0xFFFF1744, 240, "غول صنعتی با آتش‌افکن و زره پولادین."),
        EnemyDefinition(24, "ماموت یخی سایبرنتیک (باس)", "باس مپ ۴", EnemyArchetype.BIOME_BOSS, true, 1050f, 29, 130f, 62f, 0xFF1565C0, 0xFF80D8FF, 0xFFFFFFFF, 290, "نگهبان قله‌های برفی که امواج یخ پرتاب می‌کند."),
        EnemyDefinition(25, "عقرب خورشیدی صحرا (باس)", "باس مپ ۵", EnemyArchetype.BIOME_BOSS, true, 1240f, 31, 175f, 58f, 0xFFF57F17, 0xFFFFD54F, 0xFFFF3D5A, 340, "ماشین جنگی سریع با نیش پلاسمای طلایی."),
        EnemyDefinition(26, "اژدهای نئونی کلانشهر (باس)", "باس مپ ۶", EnemyArchetype.BIOME_BOSS, true, 1460f, 33, 185f, 60f, 0xFF311B92, 0xFFFF2E93, 0xFF00E5FF, 400, "شکارچی آسمان‌خراش‌ها با رگبار لیزر سرخابی."),
        EnemyDefinition(27, "لویاتان بندرگاه سایه (باس)", "باس مپ ۷", EnemyArchetype.BIOME_BOSS, true, 1680f, 35, 150f, 64f, 0xFF006064, 0xFF18FFFF, 0xFFFF5252, 460, "هیولای دریایی مکانیکی اسکله‌های شبانه."),
        EnemyDefinition(28, "تایتان آتشفشانی روبی (باس)", "باس مپ ۸", EnemyArchetype.BIOME_BOSS, true, 1920f, 38, 145f, 65f, 0xFF880E4F, 0xFFFF3D5A, 0xFFFFD54F, 540, "نگهبان اعماق ماگمای دیجیتال."),
        EnemyDefinition(29, "فرمانده مدار صفر Z-99 (باس)", "باس مپ ۹", EnemyArchetype.BIOME_BOSS, true, 2200f, 40, 195f, 60f, 0xFF1A237E, 0xFF00E5FF, 0xFFEA80FC, 620, "هوش مصنوعی آزمایشگاه فضایی با سپر چندگانه."),
        EnemyDefinition(30, "امپراتور بی‌نهایت اُپوس (باس نهایی)", "باس نهایی", EnemyArchetype.BIOME_BOSS, true, 2800f, 45, 200f, 68f, 0xFF120024, 0xFFFF2E93, 0xFFFFD54F, 1000, "باس نهایی مرحله ۵۰؛ ترکیب تمام قدرت‌های سایبری و خلاء!"),
    )

    val stages: List<StageDefinition> = buildList {
        val stageSubtitles = listOf(
            "دروازه ورودی",
            "پل‌های معلق",
            "گذرگاه نئونی",
            "قلب قلمرو",
            "آشیانه باس",
        )
        for (stageNum in 1..50) {
            val biomeIndex = (stageNum - 1) / 5
            val subIndex = (stageNum - 1) % 5
            val biome = biomes[biomeIndex]
            val isBoss = subIndex == 4
            val bossId = if (isBoss) 21 + biomeIndex else null
            add(
                StageDefinition(
                    stageNumber = stageNum,
                    biomeId = biome.id,
                    nameFa = "${biome.nameFa} - ${stageSubtitles[subIndex]}",
                    isBossStage = isBoss,
                    bossEnemyId = bossId,
                    worldLength = if (isBoss) 3200f else 3800f + stageNum * 55f,
                    enemyCount = if (isBoss) 6 + biomeIndex else 9 + stageNum / 2,
                    ringCount = 45 + stageNum * 2,
                    difficultyMultiplier = 1f + (stageNum - 1) * 0.085f,
                    parTimeSec = if (isBoss) 110 else 85 + stageNum,
                    completionBonusRings = if (isBoss) 140 + stageNum * 6 else 55 + stageNum * 3,
                ),
            )
        }
    }

    fun getBiome(biomeId: Int): BiomeDefinition =
        biomes.firstOrNull { it.id == biomeId } ?: biomes.first()

    fun getHero(heroId: Int): HeroDefinition =
        heroes.firstOrNull { it.id == heroId } ?: heroes.first()

    fun getWeapon(weaponId: Int): WeaponDefinition =
        weapons.firstOrNull { it.id == weaponId } ?: weapons.first()

    fun getEnemy(enemyId: Int): EnemyDefinition =
        enemies.firstOrNull { it.id == enemyId } ?: enemies.first()

    fun getStage(stageNumber: Int): StageDefinition =
        stages.firstOrNull { it.stageNumber == stageNumber } ?: stages.first()

    fun enemiesForBiome(biomeId: Int): List<EnemyDefinition> {
        val regular = enemies.filter { !it.isBoss }
        val offset = ((biomeId - 1) * 2) % regular.size
        return List(6) { idx -> regular[(offset + idx) % regular.size] }
    }

    fun rollRandomMutator(seed: Int): StageMutator {
        val pool = StageMutator.entries.filter { it != StageMutator.NONE }
        return pool[kotlin.math.abs(seed) % pool.size]
    }
}
