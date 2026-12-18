package com.example.pokedex.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonTeam
import com.example.pokedex.service.Generation
import com.example.pokedex.ui.theme.PokedexColors
import com.example.pokedex.viewmodel.PokedexViewModel
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun IniciarPokedex(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: PokedexViewModel,
) {
    val selectedGen by viewModel.selectedGen.collectAsState()
    val pokemonList by viewModel.uiList.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isSearching by viewModel.isSearching.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()

    val teamCatalog by viewModel.teamCatalogList.collectAsState()
    val teamSearchResults by viewModel.teamSearchResults.collectAsState()
    val isTeamCatalogLoading by viewModel.isTeamCatalogLoading.collectAsState()

    val teams by viewModel.teams.collectAsState()
    val selectedTeamId by viewModel.selectedTeamId.collectAsState()
    val teamFeedbackMessage by viewModel.teamFeedbackMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedType by remember { mutableStateOf("Todos") }
    var showTeamSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val gridState = rememberLazyGridState()

    LaunchedEffect(teamFeedbackMessage) {
        val msg = teamFeedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearTeamFeedback()
    }

    LaunchedEffect(showTeamSheet) {
        if (showTeamSheet) {
            viewModel.initTeamCatalogIfNeeded()
        } else {
            viewModel.searchTeamPokemon("")
        }
    }

    val typeFilters = listOf(
        "Todos", "Fogo", "Água", "Planta", "Elétrico", "Normal",
        "Veneno", "Inseto", "Voador", "Terra", "Pedra", "Lutador",
        "Psíquico", "Fantasma", "Gelo", "Dragão", "Sombrio", "Aço", "Fada"
    )

    val activeTeam = remember(teams, selectedTeamId) {
        teams.find { it.id == selectedTeamId }
    }

    val filteredList = remember(pokemonList, selectedTab, searchQuery, selectedType, selectedGen, activeTeam) {
        pokemonList.filter { pokemon ->
            val matchesTab = when {
                selectedTab != 1 -> true
                activeTeam != null -> activeTeam.pokemonIds.contains(pokemon.id)
                else -> pokemon.isFavorite
            }
            val matchesQuery = if (selectedGen == Generation.ALL) {
                true
            } else {
                searchQuery.isBlank() ||
                        pokemon.name.contains(searchQuery, ignoreCase = true) ||
                        pokemon.formattedNumber.contains(searchQuery, ignoreCase = true)
            }
            val matchesType = selectedType == "Todos" ||
                    pokemon.types.any { it.equals(selectedType, ignoreCase = true) }

            matchesTab && matchesQuery && matchesType
        }
    }

    val shouldLoadMore = selectedGen == Generation.ALL &&
            selectedTab == 0 &&
            searchQuery.isBlank() &&
            selectedType == "Todos"

    LaunchedEffect(gridState, shouldLoadMore) {
        if (!shouldLoadMore) return@LaunchedEffect
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisible >= totalItems - 6
        }
            .distinctUntilChanged()
            .collect { nearEnd ->
                if (nearEnd) {
                    viewModel.loadNextPage()
                }
            }
    }

    LaunchedEffect(selectedGen) {
        gridState.scrollToItem(0)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(PokedexColors.Surface)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomePokeballWatermark(
                        color = PokedexColors.Fire.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Pokédex",
                        color = PokedexColors.OnSurface,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )
                }

                FiltroGeracaoChip(
                    geracaoSelecionada = selectedGen,
                    onSelecionar = { viewModel.onGenerationSelected(it) }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(PokedexColors.SurfaceLow)
                    .border(1.dp, PokedexColors.OutlineVariant, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SegmentedTabButton(
                    text = "Explorar",
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )
                SegmentedTabButton(
                    text = "Favoritos",
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            if (selectedTab == 1) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val allFavSelected = selectedTeamId == null
                        Surface(
                            onClick = { viewModel.selectTeam(null) },
                            shape = CircleShape,
                            color = if (allFavSelected) PokedexColors.Fire.primary else PokedexColors.SurfaceLowest,
                            border = BorderStroke(
                                1.dp,
                                if (allFavSelected) PokedexColors.Fire.primary else PokedexColors.OutlineVariant
                            )
                        ) {
                            Text(
                                text = "Todos",
                                color = if (allFavSelected) PokedexColors.Fire.onPrimary else PokedexColors.OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    items(teams, key = { it.id }) { team ->
                        val isTeamSelected = team.id == selectedTeamId
                        Surface(
                            onClick = { viewModel.selectTeam(team.id) },
                            shape = CircleShape,
                            color = if (isTeamSelected) PokedexColors.Fire.primary else PokedexColors.SurfaceLowest,
                            border = BorderStroke(
                                1.dp,
                                if (isTeamSelected) PokedexColors.Fire.primary else PokedexColors.OutlineVariant
                            )
                        ) {
                            Text(
                                text = "${team.name} (${team.pokemonIds.size}/${PokemonTeam.MAX_TEAM_SIZE})",
                                color = if (isTeamSelected) PokedexColors.Fire.onPrimary else PokedexColors.OnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }

                    item {
                        Surface(
                            onClick = { showTeamSheet = true },
                            shape = CircleShape,
                            color = PokedexColors.SurfaceLow,
                            border = BorderStroke(1.dp, PokedexColors.Fire.primary.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Gerenciar times",
                                    tint = PokedexColors.Fire.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Montar Time",
                                    color = PokedexColors.Fire.primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(PokedexColors.SurfaceLowest)
                    .border(1.dp, PokedexColors.OutlineVariant, CircleShape)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = PokedexColors.OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Buscar por nome ou #493...",
                            color = PokedexColors.OnSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChange(it) },
                        singleLine = true,
                        textStyle = TextStyle(color = PokedexColors.OnSurface, fontSize = 14.sp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (isSearching) {
                    CircularProgressIndicator(
                        color = PokedexColors.Fire.primary,
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Limpar busca",
                        tint = PokedexColors.OnSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { viewModel.onSearchQueryChange("") }
                    )
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(typeFilters) { type ->
                    val isSelected = selectedType == type
                    val colors = PokedexColors.forType(type)

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            type == "Todos" && isSelected -> PokedexColors.OnSurface
                            isSelected -> colors.primary
                            else -> PokedexColors.SurfaceLowest
                        },
                        animationSpec = tween(200),
                        label = "chipBg"
                    )
                    val textColor = when {
                        type == "Todos" && isSelected -> PokedexColors.SurfaceLowest
                        isSelected -> colors.onPrimary
                        else -> PokedexColors.OnSurface
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bgColor)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.Transparent else PokedexColors.OutlineVariant,
                                shape = CircleShape
                            )
                            .clickable { selectedType = type }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (type != "Todos") {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) colors.onPrimary else colors.primary
                                    )
                            )
                        }
                        Text(
                            text = type,
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        selectedTab == 1 && activeTeam != null ->
                            "${activeTeam.name} (${activeTeam.pokemonIds.size}/${PokemonTeam.MAX_TEAM_SIZE})"
                        selectedTab == 1 -> "Meus Favoritos"
                        searchQuery.isNotBlank() -> "Resultados da busca"
                        else -> "Catálogo por tipo"
                    },
                    color = PokedexColors.OnSurface,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${filteredList.size} espécies",
                    color = PokedexColors.OnSurfaceVariant,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (isLoading || (isSearching && filteredList.isEmpty())) {
                SkeletonPokemonGrid()
            } else if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            selectedTab == 1 && activeTeam != null ->
                                "Nenhum Pokémon adicionado ao ${activeTeam.name} ainda."
                            selectedTab == 1 ->
                                "Nenhum Pokémon favoritado ainda."
                            else ->
                                "Nenhum Pokémon encontrado."
                        },
                        color = PokedexColors.OnSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredList, key = { it.id }) { pokemon ->
                        PokemonGridCard(
                            pokemon = pokemon,
                            onFavoriteClick = { viewModel.onFavoriteClick(pokemon.id) },
                            onCardClick = {
                                navController.navigate("detalhes/${pokemon.id}")
                            }
                        )
                    }

                    if (isLoadingMore) {
                        item(span = { GridItemSpan(2) }) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = PokedexColors.Fire.primary,
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showTeamSheet) {
        TeamManagerBottomSheet(
            teams = teams,
            activeTeamId = selectedTeamId,
            catalogPokemon = teamCatalog,
            searchResults = teamSearchResults,
            isCatalogLoading = isTeamCatalogLoading,
            onSearchQueryChange = { viewModel.searchTeamPokemon(it) },
            onLoadMoreCatalog = { viewModel.loadMoreTeamCatalog() },
            onSelectTeam = { viewModel.selectTeam(it) },
            onCreateTeam = { viewModel.createTeam(it) },
            onDeleteTeam = { viewModel.deleteTeam(it) },
            onTogglePokemon = { teamId, pokemonId ->
                viewModel.togglePokemonInTeam(teamId, pokemonId)
            },
            onDismiss = { showTeamSheet = false }
        )
    }
}

@Composable
fun SegmentedTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) PokedexColors.SurfaceLowest else Color.Transparent,
        animationSpec = tween(200),
        label = "segmentedBg"
    )
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) PokedexColors.OnSurface else PokedexColors.OnSurfaceVariant,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FiltroGeracaoChip(
    geracaoSelecionada: Generation,
    onSelecionar: (Generation) -> Unit
) {
    var mostrarSheet by remember { mutableStateOf(false) }

    Surface(
        onClick = { mostrarSheet = true },
        shape = CircleShape,
        color = PokedexColors.SurfaceLowest,
        border = BorderStroke(1.dp, PokedexColors.OutlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = geracaoSelecionada.label,
                color = PokedexColors.OnSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Selecionar Geração",
                tint = PokedexColors.OnSurface,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (mostrarSheet) {
        ModalBottomSheet(onDismissRequest = { mostrarSheet = false },
            containerColor = Color.White,
            contentColor = Color(0xFF1A1A1A))
        {
            LazyColumn(modifier = Modifier.padding(bottom = 24.dp)) {
                items(Generation.entries) { geracao ->
                    val isCurrent = geracao == geracaoSelecionada
                    ListItem(
                        headlineContent = {
                            Text(
                                text = geracao.label,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCurrent) PokedexColors.Fire.primary else PokedexColors.OnSurface
                            )
                        },
                        modifier = Modifier.clickable {
                            onSelecionar(geracao)
                            mostrarSheet = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PokemonGridCard(
    pokemon: Pokemon,
    onFavoriteClick: () -> Unit,
    onCardClick: () -> Unit
) {
    val mainTypeColors = PokedexColors.forType(pokemon.types.firstOrNull() ?: "")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(mainTypeColors.soft)
            .border(1.dp, mainTypeColors.primary.copy(alpha = 0.22f), RoundedCornerShape(24.dp))
            .clickable { onCardClick() }
    ) {
        HomePokeballWatermark(
            color = mainTypeColors.primary.copy(alpha = 0.14f),
            modifier = Modifier
                .size(116.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 22.dp, y = 22.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pokemon.formattedNumber,
                    color = mainTypeColors.onSoft.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )

                Surface(
                    onClick = onFavoriteClick,
                    shape = CircleShape,
                    color = PokedexColors.SurfaceLowest.copy(alpha = 0.75f),
                    modifier = Modifier.size(30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (pokemon.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favoritar ${pokemon.name}",
                            tint = if (pokemon.isFavorite) PokedexColors.Fire.primary else mainTypeColors.onSoft.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = pokemon.name,
                color = mainTypeColors.onSoft,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = pokemon.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                pokemon.types.forEach { type ->
                    val badgeColors = PokedexColors.forType(type)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeColors.primary)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = type,
                            color = badgeColors.onPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkeletonPokemonGrid() {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(8) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PokedexColors.SurfaceLow.copy(alpha = alpha))
                    .border(1.dp, PokedexColors.OutlineVariant.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
            )
        }
    }
}

@Composable
private fun HomePokeballWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokeWidth = radius * 0.13f
        val innerRadius = radius * 0.28f

        drawCircle(
            color = color,
            radius = radius - strokeWidth / 2f,
            center = center,
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = color,
            start = Offset(center.x - radius + strokeWidth, center.y),
            end = Offset(center.x - innerRadius, center.y),
            strokeWidth = strokeWidth
        )
        drawLine(
            color = color,
            start = Offset(center.x + innerRadius, center.y),
            end = Offset(center.x + radius - strokeWidth, center.y),
            strokeWidth = strokeWidth
        )
        drawCircle(
            color = color,
            radius = innerRadius,
            center = center,
            style = Stroke(width = strokeWidth * 0.9f)
        )
        drawCircle(
            color = color,
            radius = innerRadius * 0.45f,
            center = center
        )
    }
}