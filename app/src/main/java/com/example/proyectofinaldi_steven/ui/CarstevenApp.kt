package com.example.proyectofinaldi_steven.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyectofinaldi_steven.data.repository.CarRepository
import com.example.proyectofinaldi_steven.ui.screen.CarDetailScreen
import com.example.proyectofinaldi_steven.ui.screen.CarListScreen
import com.example.proyectofinaldi_steven.ui.screen.CarStatsScreen
import com.example.proyectofinaldi_steven.ui.viewmodel.CarViewModel
import com.example.proyectofinaldi_steven.ui.viewmodel.CarViewModelFactory

private const val LIST_ROUTE = "list"
private const val DETAIL_ROUTE = "detail"
private const val STATS_ROUTE = "stats"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarstevenApp() {
    val navController = rememberNavController()
    val repository = CarRepository()
    val viewModel: CarViewModel = viewModel(factory = CarViewModelFactory(repository))

    NavHost(
        navController = navController,
        startDestination = LIST_ROUTE,
    ) {
        composable(LIST_ROUTE) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Carsteven",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                        actions = {
                            IconButton(onClick = { navController.navigate(STATS_ROUTE) }) {
                                Icon(
                                    imageVector = Icons.Default.BarChart,
                                    contentDescription = "Ver estadisticas",
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                },
            ) { innerPadding ->
                CarListScreen(
                    modifier = Modifier.padding(innerPadding),
                    viewModel = viewModel,
                    onCarClick = { carId ->
                        navController.navigate("$DETAIL_ROUTE/$carId")
                    },
                )
            }
        }

        composable(
            route = "$DETAIL_ROUTE/{carId}",
            arguments = listOf(navArgument("carId") { type = NavType.IntType }),
        ) { backStackEntry ->
            val carId = backStackEntry.arguments?.getInt("carId") ?: return@composable
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Detalle del coche") },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                )
                            }
                        },
                    )
                },
            ) { innerPadding ->
                CarDetailScreen(
                    modifier = Modifier.padding(innerPadding),
                    carId = carId,
                    viewModel = viewModel,
                )
            }
        }

        composable(STATS_ROUTE) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Estadisticas del catalogo") },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver",
                                )
                            }
                        },
                    )
                },
            ) { innerPadding ->
                CarStatsScreen(
                    modifier = Modifier.padding(innerPadding),
                    viewModel = viewModel,
                )
            }
        }
    }
}
