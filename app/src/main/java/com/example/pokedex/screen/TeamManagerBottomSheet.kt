package com.example.pokedex.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonTeam
import com.example.pokedex.ui.theme.PokedexColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamManagerBottomSheet(
    teams: List<PokemonTeam>,
    activeTeamId: String?,
    catalogPokemon: List<Pokemon>,
    searchResults: List<Pokemon>,
    isCatalogLoading: Boolean = false,
    onSearchQueryChange: (String) -> Unit = {},
    onLoadMoreCatalog: () -> Unit = {},
    onSelectTeam: (String?) -> Unit,
    onCreateTeam: (String) -> Unit,
    onDeleteTeam: (String) -> Unit,
    onTogglePokemon: (teamId: String, pokemonId: String) -> Unit,
    onDismiss: () -> Unit
) {
    var newTeamName by remember { mutableStateOf("") }
    var pokemonSearch by remember { mutableStateOf("") }
    var editingTeamId by remember(teams, activeTeamId) {
        mutableStateOf(activeTeamId ?: teams.firstOrNull()?.id)
    }
    var teamToDelete by remember { mutableStateOf<PokemonTeam?>(null) }

    val currentTeam = teams.find { it.id == editingTeamId } ?: teams.firstOrNull()

    val displayedPokemon = remember(catalogPokemon, searchResults, pokemonSearch, currentTeam) {
        val query = pokemonSearch.trim()
        val baseList = if (query.isBlank()) {
            catalogPokemon
        } else {
            val normalizedNumber = query.removePrefix("#").trimStart('0')
            val localMatches = catalogPokemon.filter { pokemon ->
                pokemon.name.contains(query, ignoreCase = true) ||
                        pokemon.formattedNumber.contains(query, ignoreCase = true) ||
                        (normalizedNumber.isNotEmpty() && pokemon.id == normalizedNumber)
            }
            (localMatches + searchResults).distinctBy { it.id }
        }

        val selectedIds = currentTeam?.pokemonIds?.toSet().orEmpty()
        baseList.sortedByDescending { selectedIds.contains(it.id) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PokedexColors.SurfaceLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Montar Times (até ${PokemonTeam.MAX_TEAM_SIZE})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PokedexColors.OnSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newTeamName,
                    onValueChange = { newTeamName = it },
                    placeholder = { Text("Ex.: Time 1", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        val trimmed = newTeamName.trim()
                        if (trimmed.isNotEmpty()) {
                            onCreateTeam(trimmed)
                            newTeamName = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PokedexColors.Fire.primary
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Criar", fontWeight = FontWeight.SemiBold)
                }
            }

            if (teams.isEmpty()) {
                Text(
                    text = "Crie seu primeiro time acima (ex.: \"Time 1\") para escolher até 6 Pokémon.",
                    fontSize = 13.sp,
                    color = PokedexColors.OnSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(teams, key = { it.id }) { team ->
                        val selected = team.id == currentTeam?.id
                        Surface(
                            onClick = {
                                editingTeamId = team.id
                                onSelectTeam(team.id)
                            },
                            shape = CircleShape,
                            color = if (selected) PokedexColors.Fire.primary else PokedexColors.SurfaceLow,
                            border = BorderStroke(
                                1.dp,
                                if (selected) PokedexColors.Fire.primary else PokedexColors.OutlineVariant
                            )
                        ) {
                            Text(
                                text = "${team.name} (${team.pokemonIds.size}/${PokemonTeam.MAX_TEAM_SIZE})",
                                color = if (selected) PokedexColors.Fire.onPrimary else PokedexColors.OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                currentTeam?.let { team ->
                    val isFull = team.pokemonIds.size >= PokemonTeam.MAX_TEAM_SIZE

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Selecionados em ${team.name}: ${team.pokemonIds.size}/${PokemonTeam.MAX_TEAM_SIZE}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFull) PokedexColors.Fire.primary else PokedexColors.OnSurfaceVariant
                        )

                        TextButton(
                            onClick = { teamToDelete = team },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Excluir ${team.name}",
                                tint = PokedexColors.Fire.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Excluir time",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PokedexColors.Fire.primary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pokemonSearch,
                        onValueChange = { text ->
                            pokemonSearch = text
                            onSearchQueryChange(text)
                        },
                        placeholder = { Text("Buscar Pokémon por nome ou #...", fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar Pokémon",
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (pokemonSearch.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        pokemonSearch = ""
                                        onSearchQueryChange("")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpar busca",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isCatalogLoading && displayedPokemon.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PokedexColors.Fire.primary,
                                strokeWidth = 2.5.dp
                            )
                        }
                    } else if (displayedPokemon.isEmpty()) {
                        Text(
                            text = "Nenhum Pokémon encontrado para \"$pokemonSearch\".",
                            fontSize = 13.sp,
                            color = PokedexColors.OnSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayedPokemon, key = { it.id }) { pokemon ->
                                val isInTeam = team.pokemonIds.contains(pokemon.id)
                                val canToggle = isInTeam || !isFull

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isInTeam) PokedexColors.Fire.soft.copy(alpha = 0.45f)
                                            else PokedexColors.SurfaceLow
                                        )
                                        .border(
                                            1.dp,
                                            if (isInTeam) PokedexColors.Fire.primary else PokedexColors.OutlineVariant,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = canToggle) {
                                            onTogglePokemon(team.id, pokemon.id)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = pokemon.imageUrl,
                                        contentDescription = pokemon.name,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(42.dp)
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = pokemon.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = PokedexColors.OnSurface
                                        )
                                        Text(
                                            text = pokemon.formattedNumber,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = PokedexColors.OnSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isInTeam -> PokedexColors.Fire.primary
                                            canToggle -> PokedexColors.SurfaceLowest
                                            else -> PokedexColors.SurfaceLow
                                        },
                                        border = BorderStroke(1.dp, PokedexColors.OutlineVariant),
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isInTeam) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "No time",
                                                    tint = PokedexColors.Fire.onPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (pokemonSearch.isBlank()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isCatalogLoading) {
                                            CircularProgressIndicator(
                                                color = PokedexColors.Fire.primary,
                                                modifier = Modifier.size(24.dp),
                                                strokeWidth = 2.5.dp
                                            )
                                        } else {
                                            OutlinedButton(
                                                onClick = onLoadMoreCatalog,
                                                shape = CircleShape
                                            ) {
                                                Text("Carregar mais (+20)", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    teamToDelete?.let { targetTeam ->
        AlertDialog(
            onDismissRequest = { teamToDelete = null },
            containerColor = PokedexColors.SurfaceLowest,
            title = {
                Text(
                    text = "Excluir time?",
                    fontWeight = FontWeight.Bold,
                    color = PokedexColors.OnSurface
                )
            },
            text = {
                Text(
                    text = "Tem certeza de que deseja excluir \"${targetTeam.name}\"? Essa ação não remove os Pokémon dos seus favoritos.",
                    fontSize = 14.sp,
                    color = PokedexColors.OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nextTeamId = teams.firstOrNull { it.id != targetTeam.id }?.id
                        editingTeamId = nextTeamId
                        onDeleteTeam(targetTeam.id)
                        teamToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PokedexColors.Fire.primary
                    )
                ) {
                    Text("Excluir", fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { teamToDelete = null }) {
                    Text("Cancelar", color = PokedexColors.OnSurface)
                }
            }
        )
    }
}