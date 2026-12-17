package com.example.pokedex.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pokedex_favorites")

class FavoritesManager(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorite_ids")

    val favoriteIds: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[favoritesKey] ?: emptySet()
    }

    suspend fun toggleFavorite(pokemonId: String) {
        context.dataStore.edit { preferences ->
            val currentSet = preferences[favoritesKey] ?: emptySet()
            preferences[favoritesKey] = if (currentSet.contains(pokemonId)) {
                currentSet - pokemonId
            } else {
                currentSet + pokemonId
            }
        }
    }
}