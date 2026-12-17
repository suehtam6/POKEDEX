package com.example.pokedex.ui.theme

import androidx.compose.ui.graphics.Color

data class TypeColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val soft: Color,
    val onSoft: Color
)

object PokedexColors {
    // Superfícies Light
    val Surface = Color(0xFFFAF9F6)
    val SurfaceLowest = Color(0xFFFFFFFF)
    val SurfaceLow = Color(0xFFF4F2ED)
    val OnSurface = Color(0xFF18181B)
    val OnSurfaceVariant = Color(0xFF52525B)
    val OutlineVariant = Color(0xFFE4E4E7)

    // Cores por Tipo (18 tipos oficiais)
    val Fire = TypeColorScheme(Color(0xFFC2410C), Color.White, Color(0xFFFFF7ED), Color(0xFF7C2D12))
    val Electric = TypeColorScheme(Color(0xFFFACC15), Color(0xFF422006), Color(0xFFFEFCE8), Color(0xFF713F12))
    val Water = TypeColorScheme(Color(0xFF1D4ED8), Color.White, Color(0xFFEFF6FF), Color(0xFF1E3A8A))
    val Grass = TypeColorScheme(Color(0xFF15803D), Color.White, Color(0xFFF0FDF4), Color(0xFF14532D))
    val Ghost = TypeColorScheme(Color(0xFF6D28D9), Color.White, Color(0xFFF5F3FF), Color(0xFF4C1D95))
    val Psychic = TypeColorScheme(Color(0xFFBE185D), Color.White, Color(0xFFFDF2F8), Color(0xFF831843))
    val Flying = TypeColorScheme(Color(0xFF0369A1), Color.White, Color(0xFFF0F9FF), Color(0xFF0C4A6E))
    val Poison = TypeColorScheme(Color(0xFF7E22CE), Color.White, Color(0xFFFAF5FF), Color(0xFF581C87))
    val Fairy = TypeColorScheme(Color(0xFFDB2777), Color.White, Color(0xFFFDF2F8), Color(0xFF831843))
    val Rock = TypeColorScheme(Color(0xFF78716C), Color.White, Color(0xFFF5F5F4), Color(0xFF44403C))
    val Ground = TypeColorScheme(Color(0xFFB45309), Color.White, Color(0xFFFFFBEB), Color(0xFF78350F))
    val Ice = TypeColorScheme(Color(0xFF0891B2), Color.White, Color(0xFFECFEFF), Color(0xFF164E63))
    val Dragon = TypeColorScheme(Color(0xFF4338CA), Color.White, Color(0xFFEEF2FF), Color(0xFF312E81))
    val Bug = TypeColorScheme(Color(0xFF65A30D), Color.White, Color(0xFFF7FEE7), Color(0xFF365314))
    val Fighting = TypeColorScheme(Color(0xFFB91C1C), Color.White, Color(0xFFFEF2F2), Color(0xFF7F1D1D))
    val Dark = TypeColorScheme(Color(0xFF27272A), Color.White, Color(0xFFF4F4F5), Color(0xFF18181B))
    val Steel = TypeColorScheme(Color(0xFF475569), Color.White, Color(0xFFF8FAFC), Color(0xFF1E293B))
    val Normal = TypeColorScheme(Color(0xFF52525B), Color.White, Color(0xFFF4F4F5), Color(0xFF808080))

    fun forType(type: String): TypeColorScheme = when (type.lowercase()) {
        "fogo", "fire" -> Fire
        "elétrico", "eletrico", "electric" -> Electric
        "água", "agua", "water" -> Water
        "planta", "grass" -> Grass
        "fantasma", "ghost" -> Ghost
        "psíquico", "psiquico", "psychic" -> Psychic
        "voador", "flying" -> Flying
        "veneno", "poison" -> Poison
        "fada", "fairy" -> Fairy
        "pedra", "rock" -> Rock
        "terra", "ground" -> Ground
        "gelo", "ice" -> Ice
        "dragão", "dragao", "dragon" -> Dragon
        "inseto", "bug" -> Bug
        "lutador", "fighting" -> Fighting
        "sombrio", "dark" -> Dark
        "aço", "aco", "steel" -> Steel
        else -> Normal
    }
}