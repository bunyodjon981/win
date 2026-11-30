package com.example.data

enum class WallpaperCategory(val labelUz: String) {
    LIVE("Jonli Fon"),
    STATIC("Fon Rasm"),
    ANIMATED("Animatsiyali")
}

enum class VisualStyle(val labelUz: String) {
    AURORA_BOREALIS("Shimoliy yog'du"),
    WINTER_SNOWSCAPE("Qorli qish"),
    NEON_CYBER_GRID("Neon kiber to'r"),
    DEEP_OCEAN_WAVE("Tinch okean"),
    COSMIC_NEBULA("Kosmik tumanlik"),
    MATRIX_RAIN("Raqamli yomg'ir"),
    SAKURA_BLOSSOM("Sakura barglari"),
    FIREFLY_FOREST("Yaltiroq o'rmon"),
    AERO_GLASS_ORB("Aero shisha"),
    LIQUID_PLASMA("Suyuq plazma"),
    STARFIELD_WARP("Yulduzli parvoz"),
    MOUNTAIN_SUNSET("Tog' quyoshi"),
    CRYSTAL_GEOMETRY("Kristall qirralar"),
    RAIN_RIPPLES("Yomg'ir tomchilari"),
    SOLAR_FLARE("Quyosh chaqnashi"),
    EMERALD_VALLEY("Zumrad vodiy"),
    MIDNIGHT_CITY("Tungi shahar"),
    ARCTIC_GLACIER("Arktika muzligi"),
    GOLDEN_DUNES("Oltin sahro"),
    PRISM_WAVES("Prizma to'lqinlari")
}

enum class ClickEffectType(val labelUz: String, val descUz: String) {
    RIPPLE_WAVE("To'lqin halqasi", "Sichqoncha/barmoq bosilganda suv to'lqini tarqaladi"),
    STARBURST("Yulduz chaqnashi", "Yorqin uchqunlar atrofga sochiladi"),
    SNOW_BURST("Qor zarralari", "Muz kristallari va qor uchqunlari uchadi"),
    NEON_RING("Neon doira", "Ikki qavatli neon nur halqasi"),
    SAKURA_PETALS("Gul barglari", "Pushti gul barglari aylanib tushadi"),
    FIREFLY_SWARM("Chiroqchalar", "Yaltiroq qo'ng'izchalar uchib chiqadi"),
    CYBER_PULSE("Kiber impuls", "Geometrik kiber to'lqin"),
    CRYSTAL_SHARDS("Muz qirralari", "Olmos shaklidagi yaltiroq zarralar")
}

enum class IconPackStyle(
    val labelUz: String,
    val bgColorArgb: Long,
    val borderColorArgb: Long,
    val glyphTintArgb: Long,
    val cornerFraction: Float
) {
    AERO_GLASS("Win7 Aero Shisha", 0x991E3A5F, 0xCC7DD3FC, 0xFFF0F9FF, 0.28f),
    WINTER_FROST("Qishki Muz", 0xAA0F2942, 0xFFE0F2FE, 0xFFFFFFFF, 0.34f),
    NEON_CYBER("Neon Kiber", 0xCC120B2E, 0xFF22D3EE, 0xFF67E8F9, 0.22f),
    CLASSIC_WIN7("Win7 Klassik", 0xCC1D4ED8, 0xFF93C5FD, 0xFFFFFFFF, 0.24f),
    GOLD_LUXURY("Oltin Lyuks", 0xCC271C07, 0xFFFBBF24, 0xFFFEF3C7, 0.30f),
    MINIMAL_ICE("Minimal Oq", 0xDDE2E8F0, 0xFFFFFFFF, 0xFF0F172A, 0.50f),
    EMERALD_LEAF("Zumrad Tabiat", 0xCC064E3B, 0xFF34D399, 0xFFECFDF5, 0.30f),
    RETRO_PIXEL("Retro Piksel", 0xDD1E1B4B, 0xFFF472B6, 0xFFFDF2F8, 0.10f)
}

enum class IconGlyph(val labelUz: String) {
    COMPUTER("Kompyuter"),
    FOLDER("Papka"),
    BROWSER("Brauzer"),
    MUSIC("Musiqa"),
    GALLERY("Galereya"),
    GAMES("O'yinlar"),
    SETTINGS("Sozlamalar"),
    TRASH("Savat"),
    TERMINAL("Terminal"),
    CAMERA("Kamera"),
    SNOWFLAKE("Qor"),
    STAR("Yulduz"),
    SHIELD("Himoya"),
    CLOUD("Bulut"),
    DOCUMENT("Hujjat"),
    VIDEO("Video")
}

enum class IconShape(val labelUz: String, val cornerFraction: Float) {
    ROUNDED_SQUARE("Yumaloq kvadrat", 0.26f),
    CIRCLE("Doira", 0.50f),
    SHARP_TILE("Win7 plita", 0.12f),
    SQUIRCLE("Kapsula", 0.38f)
}

data class DesktopIconConfig(
    val id: String,
    val title: String,
    val glyph: IconGlyph,
    val customColorArgb: Long,
    val shape: IconShape,
    val snowCapEnabled: Boolean = true
)

data class WallpaperItem(
    val id: Int,
    val indexInCategory: Int,
    val title: String,
    val subtitle: String,
    val category: WallpaperCategory,
    val style: VisualStyle,
    val primaryColor: Long,
    val secondaryColor: Long,
    val accentColor: Long,
    val isSnowy: Boolean,
    val speedMultiplier: Float,
    val seed: Int
)

enum class GalleryFilter(val labelUz: String) {
    ALL("Barchasi (300)"),
    LIVE("Jonli Fon (100)"),
    STATIC("Fon Rasm (100)"),
    ANIMATED("Animatsiya (100)"),
    SNOWY("Qorli Fonlar"),
    FAVORITES("Sevimlilar")
}
