package com.example.pokedex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pokedex.data.local.TeamsManager
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.model.MoveDetailInfo
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonDetail
import com.example.pokedex.model.PokemonMove
import com.example.pokedex.model.PokemonTeam
import com.example.pokedex.service.Generation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

class PokedexViewModel(
    private val repository: PokemonRepository,
    private val teamsManager: TeamsManager
) : ViewModel() {

    private val _selectedGen = MutableStateFlow(Generation.ALL)
    val selectedGen: StateFlow<Generation> = _selectedGen.asStateFlow()

    private val _rawPokemonList = MutableStateFlow<List<Pokemon>>(emptyList())
    private val _genPokemonList = MutableStateFlow<List<Pokemon>>(emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Pokemon>>(emptyList())
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()


    private val _teamCatalogList = MutableStateFlow<List<Pokemon>>(emptyList())
    val teamCatalogList: StateFlow<List<Pokemon>> = _teamCatalogList.asStateFlow()

    private val _teamSearchResults = MutableStateFlow<List<Pokemon>>(emptyList())
    val teamSearchResults: StateFlow<List<Pokemon>> = _teamSearchResults.asStateFlow()

    private val _isTeamCatalogLoading = MutableStateFlow(false)
    val isTeamCatalogLoading: StateFlow<Boolean> = _isTeamCatalogLoading.asStateFlow()

    val uiList: StateFlow<List<Pokemon>> = combine(
        _selectedGen,
        _rawPokemonList,
        _genPokemonList,
        _searchQuery,
        _searchResults,
        repository.favoriteIds
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val gen = values[0] as Generation
        @Suppress("UNCHECKED_CAST")
        val pagedList = values[1] as List<Pokemon>
        @Suppress("UNCHECKED_CAST")
        val genList = values[2] as List<Pokemon>
        val query = values[3] as String
        @Suppress("UNCHECKED_CAST")
        val searchList = values[4] as List<Pokemon>
        @Suppress("UNCHECKED_CAST")
        val favoriteIds = values[5] as Set<String>

        val base = when {
            query.isNotBlank() -> searchList
            gen == Generation.ALL -> pagedList
            else -> genList
        }

        base.map { pokemon ->
            pokemon.copy(isFavorite = favoriteIds.contains(pokemon.id))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _selectedDetail = MutableStateFlow<PokemonDetail?>(null)
    val selectedDetail: StateFlow<PokemonDetail?> = _selectedDetail.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    private val moveCache = ConcurrentHashMap<String, MoveDetailInfo>()

    private val _selectedMoveDetail = MutableStateFlow<MoveDetailInfo?>(null)
    val selectedMoveDetail: StateFlow<MoveDetailInfo?> = _selectedMoveDetail.asStateFlow()

    val teams: StateFlow<List<PokemonTeam>> = teamsManager.teams

    private val _selectedTeamId = MutableStateFlow<String?>(null)
    val selectedTeamId: StateFlow<String?> = _selectedTeamId.asStateFlow()

    private val _teamFeedbackMessage = MutableStateFlow<String?>(null)
    val teamFeedbackMessage: StateFlow<String?> = _teamFeedbackMessage.asStateFlow()

    private var currentOffset = 0
    private val pageSize = 20
    private var isEndReached = false

    private var teamCatalogOffset = 0
    private val teamCatalogBatchSize = 20
    private var isTeamCatalogEndReached = false

    init {
        loadNextPage()
    }

    fun onGenerationSelected(generation: Generation) {
        if (_selectedGen.value == generation) return
        _selectedGen.value = generation

        if (generation == Generation.ALL) {
            _genPokemonList.value = emptyList()
            if (_rawPokemonList.value.isEmpty()) {
                loadNextPage()
            }
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            try {
                _genPokemonList.value = repository.getPokemonList(
                    offset = generation.offset,
                    limit = generation.limit
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadNextPage() {
        if (_isLoading.value || _isLoadingMore.value || isEndReached || _searchQuery.value.isNotBlank()) {
            return
        }

        val isInitialLoad = _rawPokemonList.value.isEmpty()

        viewModelScope.launch {
            if (isInitialLoad) {
                _isLoading.value = true
            } else {
                _isLoadingMore.value = true
            }

            try {
                val newItems = repository.getPokemonList(offset = currentOffset, limit = pageSize)
                if (newItems.isEmpty()) {
                    isEndReached = true
                } else {
                    val existingIds = _rawPokemonList.value.map { it.id }.toSet()
                    val uniqueNew = newItems.filterNot { existingIds.contains(it.id) }
                    _rawPokemonList.value = _rawPokemonList.value + uniqueNew
                    currentOffset += pageSize


                    if (_teamCatalogList.value.isEmpty()) {
                        _teamCatalogList.value = _rawPokemonList.value
                        teamCatalogOffset = _rawPokemonList.value.size
                    }
                }
            } finally {
                _isLoading.value = false
                _isLoadingMore.value = false
            }
        }
    }

    fun initTeamCatalogIfNeeded() {
        if (_teamCatalogList.value.isNotEmpty()) return
        if (_rawPokemonList.value.isNotEmpty()) {
            _teamCatalogList.value = _rawPokemonList.value
            teamCatalogOffset = _rawPokemonList.value.size
        } else {
            loadMoreTeamCatalog()
        }
    }

    fun loadMoreTeamCatalog() {
        if (_isTeamCatalogLoading.value || isTeamCatalogEndReached) return

        viewModelScope.launch {
            _isTeamCatalogLoading.value = true
            try {
                val batch = repository.getPokemonList(
                    offset = teamCatalogOffset,
                    limit = teamCatalogBatchSize
                )
                if (batch.isEmpty()) {
                    isTeamCatalogEndReached = true
                } else {
                    val existingIds = _teamCatalogList.value.map { it.id }.toSet()
                    val uniqueNew = batch.filterNot { existingIds.contains(it.id) }
                    _teamCatalogList.value = _teamCatalogList.value + uniqueNew
                    teamCatalogOffset += teamCatalogBatchSize
                }
            } finally {
                _isTeamCatalogLoading.value = false
            }
        }
    }

    fun searchTeamPokemon(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _teamSearchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isTeamCatalogLoading.value = true
            try {
                _teamSearchResults.value = repository.searchPokemonGlobal(
                    query = trimmed,
                    maxResults = 20
                )
            } finally {
                _isTeamCatalogLoading.value = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        val trimmed = query.trim()

        if (trimmed.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        viewModelScope.launch {
            _isSearching.value = true
            try {
                _searchResults.value = repository.searchPokemonGlobal(trimmed)
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun loadPokemonDetail(id: String) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            _selectedMoveDetail.value = null
            try {
                _selectedDetail.value = repository.getPokemonFullDetail(id)
            } finally {
                _isDetailLoading.value = false
            }
        }
    }

    fun onFavoriteClick(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun onMoveClick(move: PokemonMove) {
        val key = move.name.trim().lowercase()
        moveCache[key]?.let { cached ->
            _selectedMoveDetail.value = cached
            return
        }

        _selectedMoveDetail.value = MoveDetailInfo(
            name = move.name,
            isLoading = true
        )

        viewModelScope.launch {
            val detail = repository.getMoveDetail(move.name)
            if (detail != null) {
                moveCache[key] = detail
                _selectedMoveDetail.value = detail
            } else {
                _selectedMoveDetail.value = MoveDetailInfo(
                    name = move.name,
                    isLoading = false,
                    description = "Não foi possível carregar os detalhes deste golpe."
                )
            }
        }
    }

    fun dismissMoveDetail() {
        _selectedMoveDetail.value = null
    }

    fun selectTeam(teamId: String?) {
        _selectedTeamId.value = teamId
    }

    fun createTeam(name: String) {
        val created = teamsManager.createTeam(name)
        if (created != null) {
            _selectedTeamId.value = created.id
            _teamFeedbackMessage.value = "Time \"${created.name}\" criado!"
        }
    }

    fun deleteTeam(teamId: String) {
        teamsManager.deleteTeam(teamId)
        if (_selectedTeamId.value == teamId) {
            _selectedTeamId.value = null
        }
    }

    fun togglePokemonInTeam(teamId: String, pokemonId: String) {
        val updated = teamsManager.togglePokemonInTeam(teamId, pokemonId)
        if (!updated) {
            _teamFeedbackMessage.value = "Cada time pode ter no máximo ${PokemonTeam.MAX_TEAM_SIZE} Pokémon."
        }
    }

    fun clearTeamFeedback() {
        _teamFeedbackMessage.value = null
    }
}

class PokedexViewModelFactory(
    private val repository: PokemonRepository,
    private val teamsManager: TeamsManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PokedexViewModel::class.java)) {
            return PokedexViewModel(repository, teamsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}