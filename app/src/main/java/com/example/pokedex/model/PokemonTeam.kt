package com.example.pokedex.model

data class PokemonTeam(
    val id: String,
    val name: String,
    val pokemonIds: List<String> = emptyList()
) {
    companion object {
        const val MAX_TEAM_SIZE = 6
    }
}