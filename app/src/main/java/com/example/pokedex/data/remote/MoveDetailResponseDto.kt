package com.example.pokedex.data.remote

import com.google.gson.annotations.SerializedName

data class MoveDetailResponseDto(
    val id: Int,
    val name: String,
    val power: Int?,
    val pp: Int?,
    val accuracy: Int?,
    val type: NamedApiResource,
    @SerializedName("damage_class")
    val damageClass: NamedApiResource?,
    @SerializedName("flavor_text_entries")
    val flavorTextEntries: List<MoveFlavorTextEntryDto> = emptyList()
)

data class MoveFlavorTextEntryDto(
    @SerializedName("flavor_text")
    val flavorText: String,
    val language: NamedApiResource
)