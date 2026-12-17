package com.example.pokedex.data.repository

import com.example.pokedex.data.local.FavoritesManager
import com.example.pokedex.data.remote.ChainLinkDto
import com.example.pokedex.data.remote.PokeApiService
import com.example.pokedex.model.EvolutionStage
import com.example.pokedex.model.MoveDetailInfo
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonDetail
import com.example.pokedex.model.PokemonMove
import com.example.pokedex.model.PokemonStat
import com.example.pokedex.service.DescriptionTranslator
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap

class PokemonRepository(
    private val api: PokeApiService,
    private val favoritesManager: FavoritesManager,
    private val translator: DescriptionTranslator = DescriptionTranslator()
) {
    val favoriteIds: Flow<Set<String>> = favoritesManager.favoriteIds

    private var fullIndexCache: List<Pair<String, String>> = emptyList()
    private val pokemonCache = ConcurrentHashMap<String, Pokemon>()
    private val detailFetchSemaphore = Semaphore(permits = 6)

    suspend fun getPokemonList(offset: Int, limit: Int): List<Pokemon> = coroutineScope {
        val response = api.getPokemonList(offset = offset, limit = limit)

        response.results.map { dto ->
            async {
                val id = dto.url.trimEnd('/').substringAfterLast("/")
                val formattedName = dto.name.replaceFirstChar { it.uppercase() }
                getOrFetchPokemon(id, formattedName)
            }
        }.awaitAll()
    }

    suspend fun searchPokemonGlobal(query: String, maxResults: Int = 24): List<Pokemon> = coroutineScope {
        val cleanQuery = query.trim()

        if (fullIndexCache.isEmpty()) {
            val indexResponse = api.getPokemonList(offset = 0, limit = 1025)
            fullIndexCache = indexResponse.results.map { dto ->
                val id = dto.url.trimEnd('/').substringAfterLast("/")
                val name = dto.name.replaceFirstChar { it.uppercase() }
                id to name
            }
        }

        val normalizedNumberQuery = cleanQuery.removePrefix("#").trimStart('0')

        val matches = if (cleanQuery.isBlank()) {
            fullIndexCache
                .sortedBy { it.first.toIntOrNull() ?: Int.MAX_VALUE }
                .take(maxResults)
        } else {
            fullIndexCache
                .filter { (id, name) ->
                    val formattedNumber = "#${id.padStart(3, '0')}"
                    name.contains(cleanQuery, ignoreCase = true) ||
                            formattedNumber.contains(cleanQuery, ignoreCase = true) ||
                            (normalizedNumberQuery.isNotEmpty() && id == normalizedNumberQuery)
                }
                .take(maxResults)
        }

        matches.map { (id, name) ->
            async {
                getOrFetchPokemon(id, name)
            }
        }.awaitAll()
    }

    private suspend fun getOrFetchPokemon(id: String, name: String): Pokemon {
        pokemonCache[id]?.let { cached ->
            if (cached.types.isNotEmpty()) return cached
        }

        return detailFetchSemaphore.withPermit {
            for (attempt in 0 until 2) {
                try {
                    val detail = api.getPokemonDetail(id)
                    val types = detail.types
                        .map { translateType(it.type.name) }
                        .filter { it.isNotBlank() }

                    val resolvedName = if (name.isBlank()) {
                        detail.name.replaceFirstChar { it.uppercase() }
                    } else {
                        name
                    }

                    if (types.isNotEmpty()) {
                        return@withPermit Pokemon(
                            id = id,
                            name = resolvedName,
                            types = types
                        ).also { pokemonCache[id] = it }
                    }
                } catch (_: Exception) {
                    if (attempt == 0) delay(180L)
                }
            }

            Pokemon(
                id = id,
                name = name,
                types = emptyList()
            )
        }
    }

    suspend fun getPokemonFullDetail(id: String): PokemonDetail = coroutineScope {
        val detail = api.getPokemonDetail(id)

        val translatedTypes = detail.types
            .map { translateType(it.type.name) }
            .filter { it.isNotBlank() }

        val displayName = if (detail.name.contains("-mega")) {
            formatMegaName(detail.name)
        } else {
            detail.name.replaceFirstChar { it.uppercase() }
        }

        if (translatedTypes.isNotEmpty()) {
            val previous = pokemonCache[id]
            pokemonCache[id] = Pokemon(
                id = id,
                name = previous?.name ?: displayName,
                types = translatedTypes,
                isFavorite = previous?.isFavorite ?: false
            )
        }

        val speciesId = detail.species?.url
            ?.trimEnd('/')
            ?.substringAfterLast("/")
            ?: id

        val species = try {
            api.getPokemonSpecies(speciesId)
        } catch (_: Exception) {
            null
        }

        val baseEvolutions = try {
            val evoUrl = species?.evolutionChain?.url
            if (!evoUrl.isNullOrBlank()) {
                val chainResponse = api.getEvolutionChain(evoUrl)
                parseEvolutionChain(chainResponse.chain)
            } else emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val megaEvolutions = baseEvolutions.map { stage ->
            async {
                try {
                    val stageSpecies = if (stage.id == speciesId && species != null) {
                        species
                    } else {
                        api.getPokemonSpecies(stage.id)
                    }
                    stageSpecies.varieties
                        .filter { !it.isDefault && it.pokemon.name.contains("-mega") }
                        .map { variety ->
                            val megaId = variety.pokemon.url.trimEnd('/').substringAfterLast("/")
                            EvolutionStage(
                                id = megaId,
                                name = formatMegaName(variety.pokemon.name),
                                isMega = true
                            )
                        }
                } catch (_: Exception) {
                    emptyList()
                }
            }
        }.awaitAll().flatten()

        val allEvolutions = baseEvolutions + megaEvolutions

        val ptDesc = species?.flavorTextEntries
            ?.firstOrNull { it.language.name == "pt-BR" || it.language.name == "pt" }
            ?.flavorText

        val finalDesc = if (!ptDesc.isNullOrBlank()) {
            cleanFlavorText(ptDesc)
        } else {
            val enDesc = species?.flavorTextEntries
                ?.firstOrNull { it.language.name == "en" }
                ?.flavorText
                ?.let(::cleanFlavorText)

            if (!enDesc.isNullOrBlank()) {
                translator.translateToPortuguese(enDesc)
            } else {
                "Descrição indisponível para esta espécie."
            }
        }

        val moves = detail.moves.map { slot ->
            val levelUpDetail = slot.versionGroupDetails
                .lastOrNull { it.moveLearnMethod.name == "level-up" }
            val fallbackDetail = slot.versionGroupDetails.lastOrNull()

            val level = levelUpDetail?.levelLearnedAt ?: 0
            val method = when {
                levelUpDetail != null -> "level-up"
                fallbackDetail?.moveLearnMethod?.name == "machine" -> "TM"
                fallbackDetail?.moveLearnMethod?.name == "egg" -> "Ovo"
                fallbackDetail?.moveLearnMethod?.name == "tutor" -> "Tutor"
                else -> "Outro"
            }

            PokemonMove(
                name = formatMoveName(slot.move.name),
                level = level,
                learnMethod = method
            )
        }.sortedWith(
            compareBy<PokemonMove> { it.learnMethod != "level-up" }
                .thenBy { it.level }
                .thenBy { it.name }
        )

        PokemonDetail(
            id = detail.id.toString(),
            name = displayName,
            types = translatedTypes,
            heightMeters = detail.height / 10.0,
            weightKg = detail.weight / 10.0,
            abilities = detail.abilities.map {
                it.ability.name.replace("-", " ").replaceFirstChar { c -> c.uppercase() }
            },
            description = finalDesc,
            stats = detail.stats.map {
                PokemonStat(
                    name = translateStat(it.stat.name),
                    value = it.baseStat
                )
            },
            evolutions = allEvolutions,
            moves = moves
        )
    }

    suspend fun getMoveDetail(moveName: String): MoveDetailInfo? {
        val slug = moveName
            .trim()
            .lowercase()
            .replace(Regex("[^a-z0-9\\s-]"), "")
            .replace(Regex("\\s+"), "-")

        if (slug.isBlank()) return null

        return try {
            val dto = api.getMoveDetail(slug)

            val ptDesc = dto.flavorTextEntries
                .firstOrNull { it.language.name == "pt-BR" || it.language.name == "pt" }
                ?.flavorText

            val cleanDescription = if (!ptDesc.isNullOrBlank()) {
                cleanFlavorText(ptDesc)
            } else {
                val enDesc = dto.flavorTextEntries
                    .firstOrNull { it.language.name == "en" }
                    ?.flavorText
                    ?.let(::cleanFlavorText)

                if (!enDesc.isNullOrBlank()) {
                    translator.translateToPortuguese(enDesc)
                } else {
                    "Descrição indisponível para este golpe."
                }
            }

            val displayMoveName = moveName.trim().ifBlank { formatMoveName(dto.name) }

            MoveDetailInfo(
                name = displayMoveName,
                type = translateType(dto.type.name),
                damageClass = translateDamageClass(dto.damageClass?.name),
                power = dto.power,
                pp = dto.pp,
                accuracy = dto.accuracy,
                description = cleanDescription,
                isLoading = false
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun toggleFavorite(id: String) {
        favoritesManager.toggleFavorite(id)
    }

    private fun cleanFlavorText(raw: String): String {
        return raw
            .replace("\n", " ")
            .replace("\u000c", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun formatMoveName(rawName: String): String {
        return rawName
            .replace("-", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.replaceFirstChar { it.uppercase() }
            }
    }

    private fun parseEvolutionChain(node: ChainLinkDto): List<EvolutionStage> {
        val list = mutableListOf<EvolutionStage>()
        fun traverse(current: ChainLinkDto) {
            val speciesId = current.species.url.trimEnd('/').substringAfterLast("/")
            list.add(
                EvolutionStage(
                    id = speciesId,
                    name = current.species.name.replaceFirstChar { it.uppercase() }
                )
            )
            current.evolvesTo.forEach { traverse(it) }
        }
        traverse(node)
        return list
    }

    private fun formatMegaName(rawName: String): String {
        val parts = rawName.split("-")
        val base = parts.firstOrNull()?.replaceFirstChar { it.uppercase() } ?: rawName
        val suffix = parts.dropWhile { it != "mega" }.drop(1)
            .joinToString(" ") { it.uppercase() }
        return if (suffix.isNotBlank()) "Mega $base $suffix" else "Mega $base"
    }

    private fun translateDamageClass(damageClass: String?): String? = when (damageClass?.lowercase()) {
        "physical" -> "Físico"
        "special" -> "Especial"
        "status" -> "Status"
        null -> null
        else -> damageClass.replace("-", " ").replaceFirstChar { it.uppercase() }
    }

    private fun translateType(type: String): String = when (type.lowercase()) {
        "fire" -> "Fogo"
        "water" -> "Água"
        "grass" -> "Planta"
        "electric" -> "Elétrico"
        "psychic" -> "Psíquico"
        "ghost" -> "Fantasma"
        "flying" -> "Voador"
        "poison" -> "Veneno"
        "bug" -> "Inseto"
        "normal" -> "Normal"
        "ground" -> "Terra"
        "rock" -> "Pedra"
        "fighting" -> "Lutador"
        "ice" -> "Gelo"
        "dragon" -> "Dragão"
        "dark" -> "Sombrio"
        "steel" -> "Aço"
        "fairy" -> "Fada"
        else -> type.replaceFirstChar { it.uppercase() }
    }

    private fun translateStat(stat: String): String = when (stat.lowercase()) {
        "hp" -> "HP"
        "attack" -> "Ataque"
        "defense" -> "Defesa"
        "special-attack" -> "Atq. Esp."
        "special-defense" -> "Def. Esp."
        "speed" -> "Velocidade"
        else -> stat.uppercase()
    }
}