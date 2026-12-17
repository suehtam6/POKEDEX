package com.example.pokedex.model

data class Pokemon(
    val id: String,
    val name: String,
    val types: List<String> = listOf("Planta"),
    val isFavorite: Boolean = false
) {
    val formattedNumber: String
        get() = "#${id.padStart(3, '0')}"

    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}