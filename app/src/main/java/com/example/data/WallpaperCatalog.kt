package com.example.data

object WallpaperCatalog {

    private data class ThemeRecipe(
        val nameUz: String,
        val descUz: String,
        val style: VisualStyle,
        val primary: Long,
        val secondary: Long,
        val accent: Long,
        val snowy: Boolean
    )

    private val recipes = listOf(
        ThemeRecipe("Qorli Shimoliy Yog'du", "Muzli tog'lar ustida yashil va ko'k yog'du hamda qor yog'ishi", VisualStyle.AURORA_BOREALIS, 0xFF061224, 0xFF0E2A47, 0xFF2DD4BF, true),
        ThemeRecipe("Qishki O'rmon Qori", "Qalin qor yog'ayotgan tungi archalar manzarasi", VisualStyle.WINTER_SNOWSCAPE, 0xFF0A192F, 0xFF1E3A5F, 0xFFE0F2FE, true),
        ThemeRecipe("Aero Kiber To'r", "Windows 7 ruhidagi shaffof neon kiber chiziqlar", VisualStyle.NEON_CYBER_GRID, 0xFF09081C, 0xFF1E1B4B, 0xFF22D3EE, false),
        ThemeRecipe("Tinch Okean To'lqini", "Yorqin firuza to'lqinlar va chuqur dengiz sathi", VisualStyle.DEEP_OCEAN_WAVE, 0xFF041C32, 0xFF064663, 0xFF38BDF8, false),
        ThemeRecipe("Kosmik Tumanlik", "Yulduzlar aro binafsha va oltin galaktika buluti", VisualStyle.COSMIC_NEBULA, 0xFF0B061F, 0xFF3B0764, 0xFFF472B6, false),
        ThemeRecipe("Raqamli Matrix Oqimi", "Ekranda oqayotgan yashil va moviy kod tomchilari", VisualStyle.MATRIX_RAIN, 0xFF020C06, 0xFF052E16, 0xFF4ADE80, false),
        ThemeRecipe("Qishki Sakura", "Mayin pushti gul barglari va qor aralash manzara", VisualStyle.SAKURA_BLOSSOM, 0xFF1F122B, 0xFF4C1D95, 0xFFF9A8D4, true),
        ThemeRecipe("Yaltiroq Tungi O'rmon", "O'rmon ichida uchib yurgan oltin chiroqchalar", VisualStyle.FIREFLY_FOREST, 0xFF051914, 0xFF064E3B, 0xFFFDE047, false),
        ThemeRecipe("Win7 Aero Shisha Shar", "Shaffof shisha pufakchalar va moviy nur jilosi", VisualStyle.AERO_GLASS_ORB, 0xFF071B34, 0xFF0284C7, 0xFFBAE6FD, false),
        ThemeRecipe("Suyuq Neon Plazma", "Jonli ranglar oqimi va yumshoq nur to'lqinlari", VisualStyle.LIQUID_PLASMA, 0xFF170B2B, 0xFF701A75, 0xFF38BDF8, false),
        ThemeRecipe("Yulduzli Parvoz", "Cheksiz koinot bo'ylab uchayotgan yulduzlar", VisualStyle.STARFIELD_WARP, 0xFF030712, 0xFF111827, 0xFF93C5FD, false),
        ThemeRecipe("Tog'li Quyosh Botishi", "Qorli cho'qqilar ortidagi olovrang shafaq", VisualStyle.MOUNTAIN_SUNSET, 0xFF1F0D1E, 0xFF7C2D12, 0xFFFBBF24, true),
        ThemeRecipe("Muz Kristallari", "Yaltiroq geometrik muz qirralari va qor uchqunlari", VisualStyle.CRYSTAL_GEOMETRY, 0xFF082F49, 0xFF0369A1, 0xFFE0F2FE, true),
        ThemeRecipe("Yomg'irli Oyna", "Sokin ko'l yuzasiga tushayotgan yomg'ir halqalari", VisualStyle.RAIN_RIPPLES, 0xFF0B1320, 0xFF1E293B, 0xFF60A5FA, false),
        ThemeRecipe("Quyosh Chaqnashi", "Issiq oltin va qizil nur tolalari", VisualStyle.SOLAR_FLARE, 0xFF1C0905, 0xFF7F1D1D, 0xFFF59E0B, false),
        ThemeRecipe("Zumrad Vodiy", "Nafis yashil tepaliklar va tonggi tuman", VisualStyle.EMERALD_VALLEY, 0xFF042017, 0xFF065F46, 0xFF34D399, false),
        ThemeRecipe("Qorli Tungi Shahar", "Chiroqlari porlagan osmono'par binolar va qor", VisualStyle.MIDNIGHT_CITY, 0xFF090D16, 0xFF1E293B, 0xFF38BDF8, true),
        ThemeRecipe("Arktika Muzligi", "Moviy aysberglar va mayin qor bo'roni", VisualStyle.ARCTIC_GLACIER, 0xFF071E2E, 0xFF0E7490, 0xFFF0F9FF, true),
        ThemeRecipe("Oltin Qum Barxanlari", "Tungi yulduzlar ostidagi iliq sahro to'lqinlari", VisualStyle.GOLDEN_DUNES, 0xFF1E140A, 0xFF78350F, 0xFFFCD34D, false),
        ThemeRecipe("Prizma Nurlari", "Kamalak rangidagi shisha prizma to'lqinlari", VisualStyle.PRISM_WAVES, 0xFF0F172A, 0xFF312E81, 0xFFFB7185, false)
    )

    private val variantPrefixes = listOf(
        "Klassik", "Ultra", "Muzli", "Yorqin", "Sokin"
    )

    val allWallpapers: List<WallpaperItem> by lazy {
        buildList(300) {
            // 1..100: Jonli Fon (Live Interactive)
            for (i in 0 until 100) {
                val recipe = recipes[i % recipes.size]
                val wave = i / recipes.size // 0..4
                val prefix = variantPrefixes[wave]
                val shiftedPrimary = shiftColor(recipe.primary, wave * 11 + i)
                val shiftedSecondary = shiftColor(recipe.secondary, wave * 19 + i * 3)
                val shiftedAccent = shiftAccent(recipe.accent, wave * 17 + i * 5)
                add(
                    WallpaperItem(
                        id = i + 1,
                        indexInCategory = i + 1,
                        title = "$prefix ${recipe.nameUz} #${i + 1}",
                        subtitle = "${recipe.descUz} • Sichqoncha/bosish bilan jonlanadi",
                        category = WallpaperCategory.LIVE,
                        style = recipe.style,
                        primaryColor = shiftedPrimary,
                        secondaryColor = shiftedSecondary,
                        accentColor = shiftedAccent,
                        isSnowy = recipe.snowy || (i % 4 == 0),
                        speedMultiplier = 0.85f + (i % 5) * 0.15f,
                        seed = 1000 + i * 37
                    )
                )
            }

            // 101..200: Fon Rasm (Static HD Wallpapers)
            for (i in 0 until 100) {
                val recipe = recipes[(i + 7) % recipes.size]
                val wave = i / recipes.size
                val prefix = variantPrefixes[(wave + 2) % variantPrefixes.size]
                val shiftedPrimary = shiftColor(recipe.primary, wave * 13 + i * 2)
                val shiftedSecondary = shiftColor(recipe.secondary, wave * 23 + i * 4)
                val shiftedAccent = shiftAccent(recipe.accent, wave * 29 + i * 7)
                add(
                    WallpaperItem(
                        id = 101 + i,
                        indexInCategory = i + 1,
                        title = "$prefix ${recipe.nameUz} HD #${i + 1}",
                        subtitle = "${recipe.descUz} • Yuqori aniqlikdagi statik fon",
                        category = WallpaperCategory.STATIC,
                        style = recipe.style,
                        primaryColor = shiftedPrimary,
                        secondaryColor = shiftedSecondary,
                        accentColor = shiftedAccent,
                        isSnowy = recipe.snowy || (i % 4 == 1),
                        speedMultiplier = 0f,
                        seed = 5000 + i * 53
                    )
                )
            }

            // 201..300: Animatsiyali Fon (Animated Looping)
            for (i in 0 until 100) {
                val recipe = recipes[(i + 13) % recipes.size]
                val wave = i / recipes.size
                val prefix = variantPrefixes[(wave + 4) % variantPrefixes.size]
                val shiftedPrimary = shiftColor(recipe.primary, wave * 17 + i * 3)
                val shiftedSecondary = shiftColor(recipe.secondary, wave * 31 + i * 5)
                val shiftedAccent = shiftAccent(recipe.accent, wave * 13 + i * 9)
                add(
                    WallpaperItem(
                        id = 201 + i,
                        indexInCategory = i + 1,
                        title = "$prefix ${recipe.nameUz} Motion #${i + 1}",
                        subtitle = "${recipe.descUz} • Uzluksiz harakatlanuvchi animatsiya",
                        category = WallpaperCategory.ANIMATED,
                        style = recipe.style,
                        primaryColor = shiftedPrimary,
                        secondaryColor = shiftedSecondary,
                        accentColor = shiftedAccent,
                        isSnowy = recipe.snowy || (i % 4 == 2),
                        speedMultiplier = 1.0f + (i % 6) * 0.14f,
                        seed = 9000 + i * 71
                    )
                )
            }
        }
    }

    val defaultDesktopIcons = listOf(
        DesktopIconConfig("computer", "Kompyuter", IconGlyph.COMPUTER, 0xFF38BDF8, IconShape.ROUNDED_SQUARE, true),
        DesktopIconConfig("docs", "Hujjatlar", IconGlyph.FOLDER, 0xFFFBBF24, IconShape.ROUNDED_SQUARE, true),
        DesktopIconConfig("browser", "Brauzer", IconGlyph.BROWSER, 0xFF60A5FA, IconShape.CIRCLE, true),
        DesktopIconConfig("music", "Musiqa", IconGlyph.MUSIC, 0xFFF472B6, IconShape.SQUIRCLE, true),
        DesktopIconConfig("gallery", "Rasmlar", IconGlyph.GALLERY, 0xFF2DD4BF, IconShape.ROUNDED_SQUARE, true),
        DesktopIconConfig("games", "O'yinlar", IconGlyph.GAMES, 0xFFA78BFA, IconShape.SQUIRCLE, true),
        DesktopIconConfig("settings", "Sozlamalar", IconGlyph.SETTINGS, 0xFF94A3B8, IconShape.CIRCLE, true),
        DesktopIconConfig("trash", "Savat", IconGlyph.TRASH, 0xFFFB7185, IconShape.SHARP_TILE, true)
    )

    fun findById(id: Int): WallpaperItem = allWallpapers.firstOrNull { it.id == id } ?: allWallpapers.first()

    private fun shiftColor(argb: Long, offset: Int): Long {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        val nr = (r + (offset % 24) - 8).coerceIn(4, 140)
        val ng = (g + ((offset * 3) % 28) - 10).coerceIn(6, 150)
        val nb = (b + ((offset * 5) % 34) - 12).coerceIn(12, 185)
        return (0xFFL shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
    }

    private fun shiftAccent(argb: Long, offset: Int): Long {
        val r = ((argb shr 16) and 0xFF).toInt()
        val g = ((argb shr 8) and 0xFF).toInt()
        val b = (argb and 0xFF).toInt()
        val nr = (r + ((offset * 7) % 40) - 20).coerceIn(60, 255)
        val ng = (g + ((offset * 5) % 40) - 20).coerceIn(80, 255)
        val nb = (b + ((offset * 3) % 40) - 20).coerceIn(90, 255)
        return (0xFFL shl 24) or (nr.toLong() shl 16) or (ng.toLong() shl 8) or nb.toLong()
    }
}
