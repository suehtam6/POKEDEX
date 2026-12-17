package com.example.pokedex.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pokedex.model.EvolutionStage
import com.example.pokedex.model.MoveDetailInfo
import com.example.pokedex.model.Pokemon
import com.example.pokedex.model.PokemonDetail
import com.example.pokedex.model.PokemonMove
import com.example.pokedex.model.PokemonStat
import com.example.pokedex.model.PokemonTeam
import com.example.pokedex.ui.theme.PokedexColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    pokemon: Pokemon,
    detail: PokemonDetail?,
    isLoading: Boolean,
    selectedMoveDetail: MoveDetailInfo?,
    teams: List<PokemonTeam> = emptyList(),
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onTogglePokemonInTeam: (teamId: String, pokemonId: String) -> Unit = { _, _ -> },
    onCreateTeam: (String) -> Unit = {},
    onEvolutionClick: (String) -> Unit,
    onMoveClick: (PokemonMove) -> Unit,
    onDismissMoveDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryColors = PokedexColors.forType(pokemon.types.firstOrNull() ?: "")
    val secondaryColors = PokedexColors.forType(
        pokemon.types.getOrNull(1) ?: pokemon.types.firstOrNull() ?: ""
    )

    val animatedPrimary by animateColorAsState(
        targetValue = primaryColors.primary,
        animationSpec = tween(durationMillis = 450),
        label = "heroPrimary"
    )
    val animatedSecondary by animateColorAsState(
        targetValue = secondaryColors.primary,
        animationSpec = tween(durationMillis = 450),
        label = "heroSecondary"
    )

    val heroGradient = Brush.linearGradient(
        colors = listOf(
            animatedPrimary,
            animatedPrimary,
            animatedSecondary
        )
    )

    val tabs = listOf("Sobre", "Status", "Evoluções", "Moves")
    var selectedTab by remember { mutableIntStateOf(0) }
    var showTeamsSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PokedexColors.Surface)
            .verticalScroll(rememberScrollState())
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
        ) {
            PokeballWatermark(
                color = primaryColors.onPrimary.copy(alpha = 0.14f),
                modifier = Modifier
                    .size(260.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 42.dp, y = 16.dp)
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(40.dp)
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(PokedexColors.Surface)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = PokedexColors.SurfaceLowest.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, PokedexColors.OutlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar para a Pokédex",
                                tint = PokedexColors.OnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val isInAnyTeam = teams.any { it.pokemonIds.contains(pokemon.id) }

                        Surface(
                            onClick = { showTeamsSheet = true },
                            shape = CircleShape,
                            color = PokedexColors.SurfaceLowest.copy(alpha = 0.92f),
                            border = BorderStroke(
                                1.dp,
                                if (isInAnyTeam) animatedPrimary else PokedexColors.OutlineVariant.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.PersonAdd,
                                    contentDescription = "Adicionar ${pokemon.name} a um time",
                                    tint = if (isInAnyTeam) animatedPrimary else PokedexColors.OnSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onFavoriteClick,
                            shape = CircleShape,
                            color = PokedexColors.SurfaceLowest.copy(alpha = 0.92f),
                            border = BorderStroke(1.dp, PokedexColors.OutlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (pokemon.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favoritar ${pokemon.name}",
                                    tint = if (pokemon.isFavorite) animatedPrimary else PokedexColors.OnSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }


                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pokemon.name,
                        color = primaryColors.onPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pokemon.types.forEach { type ->
                            val badgeColors = PokedexColors.forType(type)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(badgeColors.primary)
                                    .border(
                                        1.dp,
                                        PokedexColors.SurfaceLowest.copy(alpha = 0.75f),
                                        CircleShape
                                    )
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = type,
                                    color = badgeColors.onPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }


                AsyncImage(
                    model = pokemon.imageUrl,
                    contentDescription = pokemon.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(228.dp)
                        .padding(top = 4.dp)
                )
            }
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(PokedexColors.Surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .background(PokedexColors.SurfaceLow)
                    .border(1.dp, PokedexColors.OutlineVariant, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    val tabBg by animateColorAsState(
                        targetValue = if (isSelected) animatedPrimary else Color.Transparent,
                        animationSpec = tween(250),
                        label = "tabBg"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(tabBg)
                            .clickable { selectedTab = index }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            color = if (isSelected) primaryColors.onPrimary else PokedexColors.OnSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (isLoading || detail == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = animatedPrimary)
                }
            } else {
                when (selectedTab) {
                    0 -> AboutTab(detail = detail, accentColor = animatedPrimary)
                    1 -> StatsTab(stats = detail.stats, accentColor = animatedPrimary)
                    2 -> EvolutionsTab(
                        evolutions = detail.evolutions,
                        currentId = pokemon.id,
                        accentColor = animatedPrimary,
                        secondaryColor = animatedSecondary,
                        onEvolutionClick = onEvolutionClick
                    )
                    3 -> MovesTab(
                        moves = detail.moves,
                        accentColor = animatedPrimary,
                        onMoveClick = onMoveClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    selectedMoveDetail?.let { moveInfo ->
        MoveDetailBottomSheet(
            move = moveInfo,
            onDismiss = onDismissMoveDetail
        )
    }

    if (showTeamsSheet) {
        PokemonTeamsBottomSheet(
            pokemon = pokemon,
            teams = teams,
            accentColor = animatedPrimary,
            onTogglePokemonInTeam = onTogglePokemonInTeam,
            onCreateTeam = onCreateTeam,
            onDismiss = { showTeamsSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PokemonTeamsBottomSheet(
    pokemon: Pokemon,
    teams: List<PokemonTeam>,
    accentColor: Color,
    onTogglePokemonInTeam: (teamId: String, pokemonId: String) -> Unit,
    onCreateTeam: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newTeamName by remember { mutableStateOf("") }
    var fullTeamWarning by remember { mutableStateOf<String?>(null) }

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
                text = "Times para ${pokemon.name}",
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
                    placeholder = { Text("Novo time (ex.: Time 1)", fontSize = 13.sp) },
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
                            fullTeamWarning = null
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Criar", fontWeight = FontWeight.SemiBold)
                }
            }

            fullTeamWarning?.let { warning ->
                Text(
                    text = warning,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Fire.primary
                )
            }

            if (teams.isEmpty()) {
                Text(
                    text = "Você ainda não criou nenhum time. Digite um nome acima e toque em Criar.",
                    fontSize = 13.sp,
                    color = PokedexColors.OnSurfaceVariant
                )
            } else {
                teams.forEach { team ->
                    val isInTeam = team.pokemonIds.contains(pokemon.id)
                    val isFull = team.pokemonIds.size >= PokemonTeam.MAX_TEAM_SIZE
                    val canAdd = isInTeam || !isFull

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isInTeam) accentColor.copy(alpha = 0.14f)
                                else PokedexColors.SurfaceLow
                            )
                            .border(
                                1.dp,
                                if (isInTeam) accentColor else PokedexColors.OutlineVariant,
                                RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                if (canAdd) {
                                    fullTeamWarning = null
                                    onTogglePokemonInTeam(team.id, pokemon.id)
                                } else {
                                    fullTeamWarning = "${team.name} já atingiu o limite de ${PokemonTeam.MAX_TEAM_SIZE} Pokémon."
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = team.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PokedexColors.OnSurface
                            )
                            Text(
                                text = "${team.pokemonIds.size} / ${PokemonTeam.MAX_TEAM_SIZE} Pokémon",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = if (isFull) accentColor else PokedexColors.OnSurfaceVariant
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isInTeam) accentColor else PokedexColors.SurfaceLowest,
                            border = BorderStroke(1.dp, if (isInTeam) accentColor else PokedexColors.OutlineVariant),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isInTeam) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Adicionado ao time",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PokeballWatermark(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val strokeWidth = radius * 0.12f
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

@Composable
private fun AboutTab(detail: PokemonDetail, accentColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = PokedexColors.SurfaceLowest,
            border = BorderStroke(1.dp, PokedexColors.OutlineVariant)
        ) {
            Text(
                text = detail.description,
                color = PokedexColors.OnSurface,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(16.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoMetricCard(
                label = "Altura",
                value = "${detail.heightMeters} m",
                accentColor = accentColor,
                modifier = Modifier.weight(1f)
            )
            InfoMetricCard(
                label = "Peso",
                value = "${detail.weightKg} kg",
                accentColor = accentColor,
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Habilidades",
                color = PokedexColors.OnSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                detail.abilities.forEach { ability ->
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = ability,
                            color = PokedexColors.OnSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoMetricCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(PokedexColors.SurfaceLowest)
            .border(1.dp, PokedexColors.OutlineVariant, RoundedCornerShape(18.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            color = PokedexColors.OnSurfaceVariant,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = value,
            color = accentColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun StatsTab(stats: List<PokemonStat>, accentColor: Color) {
    val total = stats.sumOf { it.value }
    val maxStatValue = stats.maxOfOrNull { it.value } ?: 0

    var animationPlayed by remember(stats) { mutableStateOf(false) }
    LaunchedEffect(stats) {
        animationPlayed = true
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        stats.forEach { stat ->
            val targetProgress = (stat.value / 200f).coerceIn(0f, 1f)
            val animatedProgress by animateFloatAsState(
                targetValue = if (animationPlayed) targetProgress else 0f,
                animationSpec = tween(durationMillis = 650),
                label = "stat_${stat.name}"
            )
            val isHighest = stat.value == maxStatValue && maxStatValue > 0

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stat.name,
                    color = if (isHighest) PokedexColors.OnSurface else PokedexColors.OnSurfaceVariant,
                    fontSize = 13.sp,
                    fontWeight = if (isHighest) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.width(78.dp)
                )
                Text(
                    text = stat.value.toString().padStart(3, '0'),
                    color = if (isHighest) accentColor else PokedexColors.OnSurface,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.width(34.dp)
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = if (isHighest) accentColor else accentColor.copy(alpha = 0.72f),
                    trackColor = PokedexColors.SurfaceLow,
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(CircleShape)
                )
            }
        }

        HorizontalDivider(
            color = PokedexColors.OutlineVariant,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(alpha = 0.1f))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total Base",
                color = PokedexColors.OnSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = total.toString(),
                color = accentColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun EvolutionsTab(
    evolutions: List<EvolutionStage>,
    currentId: String,
    accentColor: Color,
    secondaryColor: Color,
    onEvolutionClick: (String) -> Unit
) {
    if (evolutions.isEmpty()) {
        Text(
            text = "Este Pokémon não possui cadeia evolutiva.",
            color = PokedexColors.OnSurfaceVariant,
            fontSize = 14.sp
        )
        return
    }

    val normalEvolutions = evolutions.filter { !it.isMega }
    val megaEvolutions = evolutions.filter { it.isMega }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        normalEvolutions.forEachIndexed { index, stage ->
            val isCurrent = stage.id == currentId
            EvolutionCard(
                stage = stage,
                isCurrent = isCurrent,
                accentColor = accentColor,
                secondaryColor = secondaryColor,
                onClick = { onEvolutionClick(stage.id) }
            )

            if (index < normalEvolutions.lastIndex) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Evolui para",
                        tint = accentColor.copy(alpha = 0.7f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        if (megaEvolutions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Formas Mega",
                color = PokedexColors.OnSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                megaEvolutions.forEach { stage ->
                    val isCurrent = stage.id == currentId
                    EvolutionCard(
                        stage = stage,
                        isCurrent = isCurrent,
                        accentColor = accentColor,
                        secondaryColor = secondaryColor,
                        onClick = { onEvolutionClick(stage.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EvolutionCard(
    stage: EvolutionStage,
    isCurrent: Boolean,
    accentColor: Color,
    secondaryColor: Color,
    onClick: () -> Unit
) {
    val borderModifier = when {
        stage.isMega -> Modifier.border(
            width = if (isCurrent) 2.5.dp else 1.5.dp,
            brush = Brush.linearGradient(listOf(accentColor, secondaryColor)),
            shape = RoundedCornerShape(18.dp)
        )
        isCurrent -> Modifier.border(
            width = 2.dp,
            color = accentColor,
            shape = RoundedCornerShape(18.dp)
        )
        else -> Modifier.border(
            width = 1.dp,
            color = PokedexColors.OutlineVariant,
            shape = RoundedCornerShape(18.dp)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isCurrent) accentColor.copy(alpha = 0.08f) else PokedexColors.SurfaceLowest
            )
            .then(borderModifier)
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(66.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(PokedexColors.SurfaceLow),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = stage.imageUrl,
                contentDescription = stage.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(58.dp)
                    .padding(4.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (stage.isMega) "Mega Evolução" else "#${stage.id.padStart(3, '0')}",
                color = if (stage.isMega) accentColor else PokedexColors.OnSurfaceVariant,
                fontSize = 12.sp,
                fontWeight = if (stage.isMega) FontWeight.SemiBold else FontWeight.Normal,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = stage.name,
                color = PokedexColors.OnSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (stage.isMega) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "MEGA",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        } else if (isCurrent) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = "ATUAL",
                    color = accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MovesTab(
    moves: List<PokemonMove>,
    accentColor: Color,
    onMoveClick: (PokemonMove) -> Unit
) {
    val filters = listOf("Por Nível", "TM", "Todos")
    var selectedFilter by remember { mutableIntStateOf(0) }

    val filteredMoves = remember(moves, selectedFilter) {
        when (selectedFilter) {
            0 -> moves.filter { it.learnMethod == "level-up" }
            1 -> moves.filter { it.learnMethod == "TM" }
            else -> moves
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { index, label ->
                val isSelected = selectedFilter == index
                Surface(
                    onClick = { selectedFilter = index },
                    shape = CircleShape,
                    color = if (isSelected) accentColor else PokedexColors.SurfaceLowest,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) accentColor else PokedexColors.OutlineVariant
                    )
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) Color.White else PokedexColors.OnSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (filteredMoves.isEmpty()) {
            Text(
                text = "Nenhum golpe encontrado neste filtro.",
                color = PokedexColors.OnSurfaceVariant,
                fontSize = 13.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredMoves.forEach { move ->
                    val badgeText = if (move.learnMethod == "level-up") {
                        if (move.level > 0) "Nv. ${move.level}" else "Inicial"
                    } else {
                        move.learnMethod
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(PokedexColors.SurfaceLowest)
                            .border(1.dp, PokedexColors.OutlineVariant, RoundedCornerShape(14.dp))
                            .clickable { onMoveClick(move) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = move.name,
                            color = PokedexColors.OnSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (move.learnMethod == "level-up") {
                                accentColor.copy(alpha = 0.14f)
                            } else {
                                PokedexColors.SurfaceLow
                            }
                        ) {
                            Text(
                                text = badgeText,
                                color = if (move.learnMethod == "level-up") {
                                    accentColor
                                } else {
                                    PokedexColors.OnSurfaceVariant
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoveDetailBottomSheet(
    move: MoveDetailInfo,
    onDismiss: () -> Unit
) {
    val typeColors = PokedexColors.forType(move.type)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PokedexColors.SurfaceLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = move.name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.OnSurface
                    )
                    move.damageClass?.takeIf { it.isNotBlank() }?.let { classe ->
                        Text(
                            text = "Categoria: $classe",
                            fontSize = 12.sp,
                            color = PokedexColors.OnSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = typeColors.primary
                ) {
                    Text(
                        text = move.type,
                        color = typeColors.onPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            if (move.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = typeColors.primary,
                        strokeWidth = 2.5.dp
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MoveStatCard(
                        label = "Poder",
                        value = move.power?.toString() ?: "—",
                        accentColor = typeColors.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MoveStatCard(
                        label = "PP",
                        value = move.pp?.toString() ?: "—",
                        accentColor = typeColors.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MoveStatCard(
                        label = "Precisão",
                        value = move.accuracy?.let { "$it%" } ?: "—",
                        accentColor = typeColors.primary,
                        modifier = Modifier.weight(1f)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Descrição",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PokedexColors.OnSurface
                    )
                    Text(
                        text = move.description.ifBlank {
                            "Descrição indisponível para este golpe."
                        },
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = PokedexColors.OnSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MoveStatCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PokedexColors.SurfaceLow)
            .border(1.dp, PokedexColors.OutlineVariant, RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = PokedexColors.OnSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = if (value != "—") accentColor else PokedexColors.OnSurface
        )
    }
}