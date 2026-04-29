package com.example.proyectofinaldi_steven.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectofinaldi_steven.ui.components.DashboardStatCard
import com.example.proyectofinaldi_steven.ui.viewmodel.CarUiState
import com.example.proyectofinaldi_steven.ui.viewmodel.CarViewModel
import kotlin.math.max

@Composable
fun CarStatsScreen(
    modifier: Modifier = Modifier,
    viewModel: CarViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState) {
        CarUiState.Loading -> CarLoadingState(modifier = modifier.fillMaxSize())
        is CarUiState.Error -> CarErrorState(
            modifier = modifier.fillMaxSize(),
            message = (uiState as CarUiState.Error).message,
            onRetry = viewModel::loadCars,
        )
        is CarUiState.Success -> {
            val stats = (uiState as CarUiState.Success).stats
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        DashboardStatCard(
                            title = "Coches",
                            value = stats.totalCars.toString(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        DashboardStatCard(
                            title = "Marcas",
                            value = stats.totalBrands.toString(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        DashboardStatCard(
                            title = "Fuente",
                            value = stats.sourceName,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
                item {
                    HighlightStrip(
                        items = listOf(
                            "Catalogo preparado para revisar avisos oficiales",
                            "Modelo destacado: ${stats.featuredModel}",
                            "Marca con mas modelos: ${stats.mostRepresentedBrand}",
                            "Ano consultado: ${stats.newestYear}",
                        ),
                    )
                }
                item {
                    Text(
                        text = "Distribucion por marca",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                items(stats.brandDistribution) { entry ->
                    DistributionCard(
                        label = entry.key,
                        count = entry.value,
                        maxValue = max(stats.brandDistribution.maxOfOrNull { it.value } ?: 1, 1),
                    )
                }
                item {
                    Text(
                        text = "Distribucion por tipo de consulta",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                items(stats.fuelDistribution) { entry ->
                    DistributionCard(
                        label = entry.key,
                        count = entry.value,
                        maxValue = max(stats.fuelDistribution.maxOfOrNull { it.value } ?: 1, 1),
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightStrip(
    items: List<String>,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        FlowRow(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
                ) {
                    Text(
                        text = item,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun DistributionCard(
    label: String,
    count: Int,
    maxValue: Int,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "$label: $count modelos",
                style = MaterialTheme.typography.titleMedium,
            )
            LinearProgressIndicator(
                progress = { count.toFloat() / maxValue.toFloat() },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
