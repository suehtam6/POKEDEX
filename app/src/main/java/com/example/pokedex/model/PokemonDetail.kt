package com.example.pokedex.model

data class PokemonDetail(
    val id: String,
    val name: String,
    val types: List<String>,
    val heightMeters: Double,
    val weightKg: Double,
    val abilities: List<String>,
    val description: String,
    val stats: List<PokemonStat>,
    val evolutions: List<EvolutionStage>,
    val moves: List<PokemonMove>
)

data class PokemonStat(
    val name: String,
    val value: Int
)

data class EvolutionStage(
    val id: String,
    val name: String,
    val isMega: Boolean = false
) {
    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}

data class PokemonMove(
    val name: String,
    val level: Int,
    val learnMethod: String
)