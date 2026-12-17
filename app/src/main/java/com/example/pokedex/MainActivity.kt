package com.example.pokedex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokedex.data.local.FavoritesManager
import com.example.pokedex.data.local.TeamsManager
import com.example.pokedex.data.remote.RetrofitClient
import com.example.pokedex.data.repository.PokemonRepository
import com.example.pokedex.model.Pokemon
import com.example.pokedex.screen.CapaPokedexScreen
import com.example.pokedex.screen.IniciarPokedex
import com.example.pokedex.screen.PokemonDetailScreen
import com.example.pokedex.ui.theme.PokedexTheme
import com.example.pokedex.viewmodel.PokedexViewModel
import com.example.pokedex.viewmodel.PokedexViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Box {
                PokedexTheme {
                    val context = LocalContext.current
                    val repository = remember {
                        PokemonRepository(
                            api = RetrofitClient.api,
                            favoritesManager = FavoritesManager(context.applicationContext)
                        )
                    }
                    val teamsManager = remember {
                        TeamsManager(context.applicationContext)
                    }
                    val viewModel: PokedexViewModel = viewModel(
                        factory = PokedexViewModelFactory(repository, teamsManager)
                    )

                    val pokemonList by viewModel.uiList.collectAsState()

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = Color.Red,
                    ) { innerPadding ->
                        val navController = rememberNavController()

                        NavHost(
                            navController = navController,
                            startDestination = "capa",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable("capa") {
                                CapaPokedexScreen(
                                    onEntrarClick = {
                                        navController.navigate("home") {
                                            popUpTo("capa") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(route = "home") {
                                IniciarPokedex(
                                    navController = navController,
                                    viewModel = viewModel
                                )
                            }

                            composable(route = "detalhes/{pokemonId}") { backStackEntry ->
                                val pokemonId = backStackEntry.arguments?.getString("pokemonId")
                                    ?: return@composable
                                val listPokemon = pokemonList.find { it.id == pokemonId }
                                val detail by viewModel.selectedDetail.collectAsState()
                                val isDetailLoading by viewModel.isDetailLoading.collectAsState()
                                val selectedMoveDetail by viewModel.selectedMoveDetail.collectAsState()
                                val teams by viewModel.teams.collectAsState()
                                LaunchedEffect(pokemonId) {
                                    viewModel.loadPokemonDetail(pokemonId)
                                }

                                val pokemon = listPokemon ?: detail?.takeIf { it.id == pokemonId }?.let {
                                    Pokemon(
                                        id = it.id,
                                        name = it.name,
                                        types = it.types,
                                        isFavorite = false
                                    )
                                }

                                if (pokemon != null) {
                                    PokemonDetailScreen(
                                        pokemon = pokemon,
                                        detail = detail,
                                        isLoading = isDetailLoading,
                                        selectedMoveDetail = selectedMoveDetail,
                                        teams = teams,
                                        onBackClick = {
                                            navController.popBackStack()
                                        },
                                        onFavoriteClick = { viewModel.onFavoriteClick(pokemon.id) },
                                        onTogglePokemonInTeam = { teamId, targetPokemonId ->
                                            viewModel.togglePokemonInTeam(teamId, targetPokemonId)
                                        },
                                        onCreateTeam = { teamName ->
                                            viewModel.createTeam(teamName)
                                        },
                                        onEvolutionClick = { evoId ->
                                            if (evoId != pokemonId) {
                                                navController.navigate("detalhes/$evoId")
                                            }
                                        },
                                        onMoveClick = { move ->
                                            viewModel.onMoveClick(move)
                                        },
                                        onDismissMoveDetail = {
                                            viewModel.dismissMoveDetail()
                                        }
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator()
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