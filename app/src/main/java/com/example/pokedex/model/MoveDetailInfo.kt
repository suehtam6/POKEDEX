package com.example.pokedex.model

data class MoveDetailInfo(
    val name: String,
    val type: String = "Normal",
    val damageClass: String? = null,
    val power: Int? = null,
    val pp: Int? = null,
    val accuracy: Int? = null,
    val description: String = "",
    val isLoading: Boolean = false
)