package com.example.pokedex.data.remote

import com.google.gson.annotations.SerializedName

data class PokemonListResponse(
    val results: List<PokemonResultDto>
)

data class PokemonResultDto(
    val name: String,
    val url: String
)

data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<PokemonTypeSlotDto>,
    val abilities: List<PokemonAbilitySlotDto>,
    val stats: List<PokemonStatSlotDto>,
    val moves: List<PokemonMoveSlotDto>,
    val species: NamedApiResource? = null
)

data class PokemonTypeSlotDto(val type: NamedApiResource)
data class PokemonAbilitySlotDto(val ability: NamedApiResource)

data class PokemonStatSlotDto(
    @SerializedName("base_stat") val baseStat: Int,
    val stat: NamedApiResource
)

data class PokemonMoveSlotDto(
    val move: NamedApiResource,
    @SerializedName("version_group_details") val versionGroupDetails: List<MoveVersionGroupDetailDto> = emptyList()
)

data class MoveVersionGroupDetailDto(
    @SerializedName("level_learned_at") val levelLearnedAt: Int,
    @SerializedName("move_learn_method") val moveLearnMethod: NamedApiResource
)

data class NamedApiResource(
    val name: String,
    val url: String = ""
)

data class PokemonSpeciesResponse(
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextEntryDto>,
    @SerializedName("evolution_chain") val evolutionChain: EvolutionChainUrlDto?,
    val varieties: List<PokemonVarietyDto> = emptyList()
)

data class PokemonVarietyDto(
    @SerializedName("is_default") val isDefault: Boolean,
    val pokemon: NamedApiResource
)

data class FlavorTextEntryDto(
    @SerializedName("flavor_text") val flavorText: String,
    val language: NamedApiResource
)

data class EvolutionChainUrlDto(val url: String)

data class EvolutionChainResponse(val chain: ChainLinkDto)

data class ChainLinkDto(
    val species: NamedApiResource,
    @SerializedName("evolves_to") val evolvesTo: List<ChainLinkDto>
)