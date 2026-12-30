package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

enum class ThemeCategory(val label: String) {
    BLUES("Blues"),
    NATURE("Nature"),
    CRIMSON("Crimson"),
    GOLD("Gold & Sunset"),
    PURPLE("Purple"),
    AQUA("Aqua & Ice"),
    LUXURY("Luxury Dark"),
    NEON("Neon"),
    PASTEL("Pastel"),
    RETRO("Retro")
}

data class AppThemePreset(
    val id: String,
    val name: String,
    val category: ThemeCategory,
    val primaryHex: Long,
    val secondaryHex: Long,
    val equalsHex: Long,
    val digitTintHex: Long = 0xFF334455
) {
    private val basePrimary = Color(primaryHex)
    private val baseSecondary = Color(secondaryHex)
    private val baseEquals = Color(equalsHex)
    private val baseDigitTint = Color(digitTintHex)

    val swatch: Color get() = basePrimary
    val primaryDark: Color get() = lerp(basePrimary, Color.White, 0.14f)
    val primaryLight: Color get() = basePrimary
    val secondaryDark: Color get() = lerp(baseSecondary, Color.White, 0.18f)
    val secondaryLight: Color get() = lerp(baseSecondary, Color.Black, 0.12f)
    val containerDark: Color get() = lerp(basePrimary, Color(0xFF0A1018), 0.72f)
    val containerLight: Color get() = lerp(basePrimary, Color.White, 0.84f)

    // Calculator 3D Keycap colors derived harmoniously from each preset
    val opKeyTop: Color get() = lerp(basePrimary, Color.White, 0.16f)
    val opKeyBottom: Color get() = lerp(basePrimary, Color.Black, 0.22f)
    val opKeyShadow: Color get() = basePrimary.copy(alpha = 0.34f)
    val opKeyText: Color get() = if (basePrimary.luminance() > 0.58f) Color(0xFF101923) else Color.White

    val eqKeyTop: Color get() = lerp(baseEquals, Color.White, 0.20f)
    val eqKeyBottom: Color get() = lerp(baseEquals, Color.Black, 0.16f)
    val eqKeyShadow: Color get() = baseEquals.copy(alpha = 0.36f)
    val eqKeyText: Color get() = if (baseEquals.luminance() > 0.42f) Color(0xFF162212) else Color.White

    val digitKeyTopDark: Color get() = lerp(Color(0xFF3E4F61), baseDigitTint, 0.28f)
    val digitKeyBottomDark: Color get() = lerp(Color(0xFF283645), baseDigitTint, 0.32f)
    val digitKeyTopLight: Color get() = lerp(Color(0xFF4C5B6B), baseDigitTint, 0.24f)
    val digitKeyBottomLight: Color get() = lerp(Color(0xFF2E3D4D), baseDigitTint, 0.28f)

    val operatorExprDark: Color get() = lerp(basePrimary, Color.White, 0.24f)
    val operatorExprLight: Color get() = lerp(basePrimary, Color.Black, 0.10f)
}

object ThemeCatalog {

    // Exact 100 curated themes (10 per category × 10 categories)
    val allThemes: List<AppThemePreset> = listOf(
        // 1. BLUES & NAVY (10)
        AppThemePreset("ROYAL_SAPPHIRE", "Royal Sapphire", ThemeCategory.BLUES, 0xFF2C75C2, 0xFF38BDF8, 0xFFB5DD7C, 0xFF33475B),
        AppThemePreset("MIDNIGHT_OCEAN", "Midnight Ocean", ThemeCategory.BLUES, 0xFF1E4F9A, 0xFF60A5FA, 0xFF8BE28B, 0xFF243952),
        AppThemePreset("DEEP_COBALT", "Deep Cobalt", ThemeCategory.BLUES, 0xFF1D4ED8, 0xFF38BDF8, 0xFFFDE047, 0xFF273957),
        AppThemePreset("ARCTIC_SKY", "Arctic Sky", ThemeCategory.BLUES, 0xFF0284C7, 0xFF7DD3FC, 0xFF6EE7B7, 0xFF2E4758),
        AppThemePreset("STEEL_HORIZON", "Steel Horizon", ThemeCategory.BLUES, 0xFF3B6B9B, 0xFF93C5FD, 0xFFA3D977, 0xFF3C4D5C),
        AppThemePreset("PRUSSIAN_BLUE", "Prussian Blue", ThemeCategory.BLUES, 0xFF154360, 0xFF5DADE2, 0xFF82E0AA, 0xFF1D3547),
        AppThemePreset("INDIGO_STORM", "Indigo Storm", ThemeCategory.BLUES, 0xFF3730A3, 0xFF818CF8, 0xFF34D399, 0xFF2E3254),
        AppThemePreset("ULTRAMARINE", "Ultramarine", ThemeCategory.BLUES, 0xFF254EDB, 0xFF60A5FA, 0xFFFACC15, 0xFF26335A),
        AppThemePreset("HARBOR_DUSK", "Harbor Dusk", ThemeCategory.BLUES, 0xFF2B5B84, 0xFF7FB3D5, 0xFFF5B041, 0xFF2F4252),
        AppThemePreset("GLACIER_MIST", "Glacier Mist", ThemeCategory.BLUES, 0xFF3A7CA5, 0xFF9ED8DB, 0xFFBEE388, 0xFF384C5A),

        // 2. EMERALD & NATURE (10)
        AppThemePreset("EMERALD_OBSIDIAN", "Emerald Obsidian", ThemeCategory.NATURE, 0xFF059669, 0xFF34D399, 0xFFFDE047, 0xFF1E3E37),
        AppThemePreset("FOREST_PINE", "Forest Pine", ThemeCategory.NATURE, 0xFF1B5E20, 0xFF66BB6A, 0xFFC5E1A5, 0xFF243B2A),
        AppThemePreset("MINT_FROST", "Mint Frost", ThemeCategory.NATURE, 0xFF0F9B8E, 0xFF64FFDA, 0xFFFFE082, 0xFF21423F),
        AppThemePreset("JADE_GARDEN", "Jade Garden", ThemeCategory.NATURE, 0xFF00897B, 0xFF4DB6AC, 0xFFDCE775, 0xFF203D3B),
        AppThemePreset("SAGE_MEADOW", "Sage Meadow", ThemeCategory.NATURE, 0xFF557A46, 0xFF8FA981, 0xFFE9C46A, 0xFF364533),
        AppThemePreset("OLIVE_GROVE", "Olive Grove", ThemeCategory.NATURE, 0xFF6B7D2B, 0xFF9BB54E, 0xFFF4A261, 0xFF3F4529),
        AppThemePreset("TEAL_LAGOON", "Teal Lagoon", ThemeCategory.NATURE, 0xFF00796B, 0xFF26A69A, 0xFFFFAB40, 0xFF1D3B3C),
        AppThemePreset("MATCHA_ZEN", "Matcha Zen", ThemeCategory.NATURE, 0xFF5C8D3E, 0xFF97C66C, 0xFFF3D87F, 0xFF364230),
        AppThemePreset("BAMBOO_LEAF", "Bamboo Leaf", ThemeCategory.NATURE, 0xFF2E7D32, 0xFF81C784, 0xFFFFCA28, 0xFF263E2C),
        AppThemePreset("MOSS_VELVET", "Moss Velvet", ThemeCategory.NATURE, 0xFF3E6B48, 0xFF7CA982, 0xFFE2C044, 0xFF2E3F33),

        // 3. CRIMSON & ROSE (10)
        AppThemePreset("CRIMSON_TITANIUM", "Crimson Titanium", ThemeCategory.CRIMSON, 0xFFDC2626, 0xFFF87171, 0xFFFACC15, 0xFF452A2F),
        AppThemePreset("RUBY_GLOW", "Ruby Glow", ThemeCategory.CRIMSON, 0xFFBE123C, 0xFFFB7185, 0xFF6EE7B7, 0xFF462632),
        AppThemePreset("VELVET_ROSE", "Velvet Rose", ThemeCategory.CRIMSON, 0xFFE11D48, 0xFFFDA4AF, 0xFFFDE68A, 0xFF4A2B36),
        AppThemePreset("CHERRY_BLOSSOM", "Cherry Blossom", ThemeCategory.CRIMSON, 0xFFD84B81, 0xFFF48FB1, 0xFFAED581, 0xFF4A313D),
        AppThemePreset("CORAL_REEF", "Coral Reef", ThemeCategory.CRIMSON, 0xFFE85D4A, 0xFFFF8A65, 0xFF4FD1C5, 0xFF4B3330),
        AppThemePreset("BURGUNDY_WINE", "Burgundy Wine", ThemeCategory.CRIMSON, 0xFF881337, 0xFFE11D48, 0xFFFCD34D, 0xFF3D222B),
        AppThemePreset("SCARLET_FLAME", "Scarlet Flame", ThemeCategory.CRIMSON, 0xFFD32F2F, 0xFFFF5252, 0xFF40C4FF, 0xFF47292A),
        AppThemePreset("STRAWBERRY_MILK", "Strawberry", ThemeCategory.CRIMSON, 0xFFE6396F, 0xFFFF8FAB, 0xFFA7F3D0, 0xFF4D2E3C),
        AppThemePreset("MAROON_ROYALE", "Maroon Royale", ThemeCategory.CRIMSON, 0xFF7B1E3A, 0xFFC85A77, 0xFFF4C542, 0xFF3A242D),
        AppThemePreset("HIBISCUS_BLOOM", "Hibiscus Bloom", ThemeCategory.CRIMSON, 0xFFC2185B, 0xFFF06292, 0xFFFFD54F, 0xFF432638),

        // 4. AMBER, GOLD & SUNSET (10)
        AppThemePreset("SOLAR_AMBER", "Solar Amber", ThemeCategory.GOLD, 0xFFD97706, 0xFFFBBF24, 0xFF34D399, 0xFF473A26),
        AppThemePreset("ROYAL_GOLD", "Royal Gold", ThemeCategory.GOLD, 0xFFB8860B, 0xFFFFD54F, 0xFF60A5FA, 0xFF443B24),
        AppThemePreset("COPPER_BRONZE", "Copper Bronze", ThemeCategory.GOLD, 0xFFB45309, 0xFFEA8A3E, 0xFF7DD3FC, 0xFF463427),
        AppThemePreset("BURNT_SIENNA", "Burnt Sienna", ThemeCategory.GOLD, 0xFFC2410C, 0xFFFB923C, 0xFFA3E635, 0xFF473026),
        AppThemePreset("MANGO_TANGO", "Mango Tango", ThemeCategory.GOLD, 0xFFEA580C, 0xFFFDBA74, 0xFF2DD4BF, 0xFF4D3424),
        AppThemePreset("HONEY_GLOW", "Honey Glow", ThemeCategory.GOLD, 0xFFCA8A04, 0xFFFDE047, 0xFF67E8F9, 0xFF483D22),
        AppThemePreset("DESERT_DUNE", "Desert Dune", ThemeCategory.GOLD, 0xFFA97142, 0xFFDDB892, 0xFF7EC4CF, 0xFF44382E),
        AppThemePreset("SUNSET_BLVD", "Sunset Blvd", ThemeCategory.GOLD, 0xFFE15B32, 0xFFF59E0B, 0xFFFFE066, 0xFF4B2F2A),
        AppThemePreset("TERRACOTTA", "Terracotta", ThemeCategory.GOLD, 0xFFB8523B, 0xFFE07A5F, 0xFF81B29A, 0xFF44312C),
        AppThemePreset("SAFFRON_SPICE", "Saffron Spice", ThemeCategory.GOLD, 0xFFDF6F17, 0xFFFFB703, 0xFF8ECAE6, 0xFF4C3522),

        // 5. PURPLE, VIOLET & GALAXY (10)
        AppThemePreset("IMPERIAL_INDIGO", "Imperial Indigo", ThemeCategory.PURPLE, 0xFF4F46E5, 0xFF818CF8, 0xFF34D399, 0xFF303257),
        AppThemePreset("AMETHYST_HAZE", "Amethyst Haze", ThemeCategory.PURPLE, 0xFF7C3AED, 0xFFA78BFA, 0xFFFCD34D, 0xFF3B2F57),
        AppThemePreset("ROYAL_VIOLET", "Royal Violet", ThemeCategory.PURPLE, 0xFF6D28D9, 0xFFC084FC, 0xFF6EE7B7, 0xFF382A54),
        AppThemePreset("LAVENDER_MIST", "Lavender Mist", ThemeCategory.PURPLE, 0xFF8B5CF6, 0xFFC4B5FD, 0xFFBEF264, 0xFF423859),
        AppThemePreset("COSMIC_PLUM", "Cosmic Plum", ThemeCategory.PURPLE, 0xFF86198F, 0xFFE879F9, 0xFF67E8F9, 0xFF43284A),
        AppThemePreset("ELECTRIC_ORCHID", "Electric Orchid", ThemeCategory.PURPLE, 0xFF9333EA, 0xFFD8B4FE, 0xFFFDE047, 0xFF412A54),
        AppThemePreset("TWILIGHT_BERRY", "Twilight Berry", ThemeCategory.PURPLE, 0xFF701A75, 0xFFF0ABFC, 0xFF5EEAD4, 0xFF3E2643),
        AppThemePreset("DEEP_EGGPLANT", "Deep Eggplant", ThemeCategory.PURPLE, 0xFF581C87, 0xFFA855F7, 0xFFFDBA74, 0xFF352447),
        AppThemePreset("IRIS_DREAM", "Iris Dream", ThemeCategory.PURPLE, 0xFF5B50D6, 0xFF9D94FF, 0xFFA3E635, 0xFF333459),
        AppThemePreset("NEBULA_DUST", "Nebula Dust", ThemeCategory.PURPLE, 0xFF6B21A8, 0xFFF472B6, 0xFF38BDF8, 0xFF3A294E),

        // 6. CYAN, AQUA & ICE (10)
        AppThemePreset("ELECTRIC_CYAN", "Electric Cyan", ThemeCategory.AQUA, 0xFF0891B2, 0xFF22D3EE, 0xFFA3E635, 0xFF22424F),
        AppThemePreset("TROPICAL_AQUA", "Tropical Aqua", ThemeCategory.AQUA, 0xFF06B6D4, 0xFF67E8F9, 0xFFFDE047, 0xFF234754),
        AppThemePreset("TURQUOISE_BAY", "Turquoise Bay", ThemeCategory.AQUA, 0xFF0D9488, 0xFF2DD4BF, 0xFFFDBA74, 0xFF204343),
        AppThemePreset("ICE_CRYSTAL", "Ice Crystal", ThemeCategory.AQUA, 0xFF0EA5E9, 0xFF7DD3FC, 0xFF86EFAC, 0xFF2A4557),
        AppThemePreset("CERULEAN_WAVE", "Cerulean Wave", ThemeCategory.AQUA, 0xFF0369A1, 0xFF38BDF8, 0xFFFACC15, 0xFF213C50),
        AppThemePreset("PEACOCK_BLUE", "Peacock Blue", ThemeCategory.AQUA, 0xFF0E7490, 0xFF2DD4BF, 0xFFFFB703, 0xFF1F3E4B),
        AppThemePreset("SEAFOAM_BREEZE", "Seafoam Breeze", ThemeCategory.AQUA, 0xFF2A9D8F, 0xFF72DDF7, 0xFFE9C46A, 0xFF2A4443),
        AppThemePreset("FROZEN_MINT", "Frozen Mint", ThemeCategory.AQUA, 0xFF14B8A6, 0xFF5EEAD4, 0xFFFFE082, 0xFF224645),
        AppThemePreset("AZURE_FROST", "Azure Frost", ThemeCategory.AQUA, 0xFF2196F3, 0xFF80D8FF, 0xFFC5E1A5, 0xFF2B4359),
        AppThemePreset("CARIBBEAN_TIDE", "Caribbean Tide", ThemeCategory.AQUA, 0xFF0097A7, 0xFF4DD0E1, 0xFFFFCA28, 0xFF1F424A),

        // 7. LUXURY DARK & MONOCHROME (10)
        AppThemePreset("OBSIDIAN_BLACK", "Obsidian Black", ThemeCategory.LUXURY, 0xFF1F2937, 0xFF9CA3AF, 0xFFCBD5E1, 0xFF2A313B),
        AppThemePreset("GRAPHITE_SLATE", "Graphite Slate", ThemeCategory.LUXURY, 0xFF334155, 0xFF94A3B8, 0xFFA3D977, 0xFF333D4B),
        AppThemePreset("TITANIUM_SILVER", "Titanium Silver", ThemeCategory.LUXURY, 0xFF475569, 0xFFCBD5E1, 0xFF38BDF8, 0xFF3C4654),
        AppThemePreset("CHARCOAL_SMOKE", "Charcoal Smoke", ThemeCategory.LUXURY, 0xFF374151, 0xFF6B7280, 0xFFF59E0B, 0xFF333942),
        AppThemePreset("PEARL_ONYX", "Pearl Onyx", ThemeCategory.LUXURY, 0xFF27272A, 0xFFA1A1AA, 0xFFE4E4E7, 0xFF2F3036),
        AppThemePreset("CHAMPAGNE_GOLD", "Champagne Gold", ThemeCategory.LUXURY, 0xFF9A7B4F, 0xFFE0C097, 0xFFF3E5AB, 0xFF3F3830),
        AppThemePreset("PLATINUM_STEEL", "Platinum Steel", ThemeCategory.LUXURY, 0xFF52606D, 0xFF9AA5B1, 0xFF7DD3FC, 0xFF3D4852),
        AppThemePreset("GUNMETAL_PRO", "Gunmetal Pro", ThemeCategory.LUXURY, 0xFF2C3E50, 0xFF7F8C8D, 0xFF2ECC71, 0xFF2C3A47),
        AppThemePreset("VELVET_CARBON", "Velvet Carbon", ThemeCategory.LUXURY, 0xFF1C1F26, 0xFF7C8B9E, 0xFF60A5FA, 0xFF262C36),
        AppThemePreset("ASH_MARBLE", "Ash Marble", ThemeCategory.LUXURY, 0xFF4B5563, 0xFFD1D5DB, 0xFF6EE7B7, 0xFF3D434D),

        // 8. NEON & CYBERPUNK (10)
        AppThemePreset("CYBER_LIME", "Cyber Lime", ThemeCategory.NEON, 0xFF65A30D, 0xFFA3E635, 0xFF22D3EE, 0xFF2F3D22),
        AppThemePreset("NEON_PINK", "Neon Pink", ThemeCategory.NEON, 0xFFDB2777, 0xFFF472B6, 0xFF22D3EE, 0xFF47253B),
        AppThemePreset("ACID_VOLT", "Acid Volt", ThemeCategory.NEON, 0xFF84CC16, 0xFFBEF264, 0xFFF43F5E, 0xFF344020),
        AppThemePreset("PLASMA_CYAN", "Plasma Cyan", ThemeCategory.NEON, 0xFF00B4D8, 0xFF90E0EF, 0xFFFF006E, 0xFF1C3F4D),
        AppThemePreset("ULTRAVIOLET", "Ultraviolet", ThemeCategory.NEON, 0xFF7209B7, 0xFFB5179E, 0xFF4CC9F0, 0xFF361F4D),
        AppThemePreset("LASER_ORANGE", "Laser Orange", ThemeCategory.NEON, 0xFFFF5400, 0xFFFF9E00, 0xFF38BDF8, 0xFF4D2D1E),
        AppThemePreset("SYNTHWAVE", "Synthwave", ThemeCategory.NEON, 0xFFC026D3, 0xFFF472B6, 0xFF2DD4BF, 0xFF43234A),
        AppThemePreset("MATRIX_GREEN", "Matrix Green", ThemeCategory.NEON, 0xFF16A34A, 0xFF4ADE80, 0xFFFACC15, 0xFF1C3A28),
        AppThemePreset("HYPER_VIOLET", "Hyper Violet", ThemeCategory.NEON, 0xFF6366F1, 0xFFA78BFA, 0xFFF43F5E, 0xFF2D2E57),
        AppThemePreset("TURBO_YELLOW", "Turbo Yellow", ThemeCategory.NEON, 0xFFEAB308, 0xFFFDE047, 0xFF3B82F6, 0xFF453D1E),

        // 9. PASTEL & SOFT AESTHETIC (10)
        AppThemePreset("SKY_PASTEL", "Sky Pastel", ThemeCategory.PASTEL, 0xFF5B9BD5, 0xFFA5D8FF, 0xFFB5E48C, 0xFF425466),
        AppThemePreset("PEACH_CREAM", "Peach Cream", ThemeCategory.PASTEL, 0xFFE07A5F, 0xFFFFC8A2, 0xFFA8DADC, 0xFF57403B),
        AppThemePreset("LILAC_SOFT", "Lilac Soft", ThemeCategory.PASTEL, 0xFF9370DB, 0xFFD8BBFF, 0xFFFFE5B4, 0xFF4B425E),
        AppThemePreset("MINT_PASTEL", "Mint Pastel", ThemeCategory.PASTEL, 0xFF52B788, 0xFFB7E4C7, 0xFFFFD6A5, 0xFF3B544A),
        AppThemePreset("BUTTER_YELLOW", "Butter Yellow", ThemeCategory.PASTEL, 0xFFC9A227, 0xFFFFEE93, 0xFF90DBF4, 0xFF544B30),
        AppThemePreset("BLUSH_PINK", "Blush Pink", ThemeCategory.PASTEL, 0xFFD9728C, 0xFFFFB5C2, 0xFFC1E1C1, 0xFF573E46),
        AppThemePreset("PERIWINKLE", "Periwinkle", ThemeCategory.PASTEL, 0xFF6B7FD7, 0xFFB8C0FF, 0xFFFFD6E0, 0xFF414763),
        AppThemePreset("PISTACHIO_SOFT", "Pistachio Soft", ThemeCategory.PASTEL, 0xFF6D9B5C, 0xFFC5E1A5, 0xFFFFCCBC, 0xFF42523D),
        AppThemePreset("POWDER_BLUE", "Powder Blue", ThemeCategory.PASTEL, 0xFF4A90B8, 0xFFAED9E0, 0xFFFAF3DD, 0xFF3E525E),
        AppThemePreset("ROSE_QUARTZ", "Rose Quartz", ThemeCategory.PASTEL, 0xFFB86B8B, 0xFFF2C6DE, 0xFFC9E4DE, 0xFF523C47),

        // 10. RETRO & HERITAGE (10)
        AppThemePreset("ESPRESSO_ROAST", "Espresso Roast", ThemeCategory.RETRO, 0xFF6F4E37, 0xFFC4A484, 0xFF9DC183, 0xFF3F332B),
        AppThemePreset("VINTAGE_TEAL", "Vintage Teal", ThemeCategory.RETRO, 0xFF2F6D73, 0xFF76B2B6, 0xFFE9B872, 0xFF2D4347),
        AppThemePreset("MUSTARD_RETRO", "Mustard Retro", ThemeCategory.RETRO, 0xFFB58900, 0xFFE1AD01, 0xFF2AA198, 0xFF423A24),
        AppThemePreset("DENIM_CLASSIC", "Denim Classic", ThemeCategory.RETRO, 0xFF355C7D, 0xFF6C8EAD, 0xFFF67280, 0xFF303F4E),
        AppThemePreset("COCOA_VELVET", "Cocoa Velvet", ThemeCategory.RETRO, 0xFF5D4037, 0xFFA1887F, 0xFF81C784, 0xFF3D312E),
        AppThemePreset("RUST_HERITAGE", "Rust Heritage", ThemeCategory.RETRO, 0xFF9C4221, 0xFFD97757, 0xFF68A691, 0xFF442F28),
        AppThemePreset("PINE_RETRO", "Pine Retro", ThemeCategory.RETRO, 0xFF2C5545, 0xFF6B9080, 0xFFE6CCB2, 0xFF2A3D36),
        AppThemePreset("SEPIA_INK", "Sepia Ink", ThemeCategory.RETRO, 0xFF704214, 0xFFBC8A5F, 0xFFA3B18A, 0xFF3E3228),
        AppThemePreset("SLATE_WRITER", "Slate Writer", ThemeCategory.RETRO, 0xFF4A5568, 0xFFA0AEC0, 0xFF68D391, 0xFF353D4A),
        AppThemePreset("BLUEPRINT", "Blueprint", ThemeCategory.RETRO, 0xFF1A5276, 0xFF5499C7, 0xFFF7DC6F, 0xFF1D3649)
    )

    val defaultTheme: AppThemePreset = allThemes.first()

    fun fromId(id: String?): AppThemePreset {
        if (id.isNullOrBlank()) return defaultTheme
        return allThemes.find { it.id == id } ?: defaultTheme
    }
}
