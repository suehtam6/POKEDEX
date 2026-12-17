package com.example.pokedex.data.local

import android.content.Context
import com.example.pokedex.model.PokemonTeam
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class TeamsManager(context: Context) {

    private val prefs = context.getSharedPreferences("pokedex_teams_prefs", Context.MODE_PRIVATE)

    private val _teams = MutableStateFlow<List<PokemonTeam>>(loadTeams())
    val teams: StateFlow<List<PokemonTeam>> = _teams.asStateFlow()

    private fun loadTeams(): List<PokemonTeam> {
        val raw = prefs.getString(KEY_TEAMS_JSON, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
                    val name = obj.optString("name").takeIf { it.isNotBlank() } ?: "Time ${i + 1}"
                    val idsArray = obj.optJSONArray("pokemonIds") ?: JSONArray()
                    val ids = buildList {
                        for (j in 0 until idsArray.length()) {
                            val pId = idsArray.optString(j)
                            if (pId.isNotBlank() && size < PokemonTeam.MAX_TEAM_SIZE && !contains(pId)) {
                                add(pId)
                            }
                        }
                    }
                    add(PokemonTeam(id = id, name = name, pokemonIds = ids))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistTeams(updated: List<PokemonTeam>) {
        val array = JSONArray()
        updated.forEach { team ->
            val obj = JSONObject().apply {
                put("id", team.id)
                put("name", team.name)
                put("pokemonIds", JSONArray(team.pokemonIds.take(PokemonTeam.MAX_TEAM_SIZE)))
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TEAMS_JSON, array.toString()).apply()
        _teams.value = updated
    }

    fun createTeam(name: String): PokemonTeam? {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return null

        val newTeam = PokemonTeam(
            id = UUID.randomUUID().toString(),
            name = cleanName,
            pokemonIds = emptyList()
        )
        persistTeams(_teams.value + newTeam)
        return newTeam
    }

    fun deleteTeam(teamId: String) {
        persistTeams(_teams.value.filterNot { it.id == teamId })
    }

    /**
     * Alterna o Pokémon no time.
     * Retorna `true` se o time foi atualizado, ou `false` se o time já atingiu 6 Pokémon ao tentar adicionar.
     */
    fun togglePokemonInTeam(teamId: String, pokemonId: String): Boolean {
        var changed = false
        val updated = _teams.value.map { team ->
            if (team.id != teamId) return@map team

            val current = team.pokemonIds.toMutableList()
            if (current.contains(pokemonId)) {
                current.remove(pokemonId)
                changed = true
                team.copy(pokemonIds = current)
            } else {
                if (current.size >= PokemonTeam.MAX_TEAM_SIZE) {
                    changed = false
                    team
                } else {
                    current.add(pokemonId)
                    changed = true
                    team.copy(pokemonIds = current)
                }
            }
        }
        if (changed) {
            persistTeams(updated)
        }
        return changed
    }

    companion object {
        private const val KEY_TEAMS_JSON = "teams_json"
    }
}