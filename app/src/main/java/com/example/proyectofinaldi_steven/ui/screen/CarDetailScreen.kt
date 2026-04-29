package com.example.proyectofinaldi_steven.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectofinaldi_steven.data.model.Car
import com.example.proyectofinaldi_steven.data.model.CarRecall
import com.example.proyectofinaldi_steven.ui.components.CarPoster
import com.example.proyectofinaldi_steven.ui.viewmodel.CarUiState
import com.example.proyectofinaldi_steven.ui.viewmodel.CarViewModel
import com.example.proyectofinaldi_steven.ui.viewmodel.RecallUiState

@Composable
fun CarDetailScreen(
    modifier: Modifier = Modifier,
    carId: Int,
    viewModel: CarViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recallState by viewModel.recallState.collectAsStateWithLifecycle()

    when (uiState) {
        CarUiState.Loading -> CarLoadingState(modifier = modifier.fillMaxSize())
        is CarUiState.Error -> CarErrorState(
            modifier = modifier.fillMaxSize(),
            message = (uiState as CarUiState.Error).message,
            onRetry = viewModel::loadCars,
        )
        is CarUiState.Success -> {
            val car = (uiState as CarUiState.Success).allCars.firstOrNull { it.id == carId }
            if (car == null) {
                CarErrorState(
                    modifier = modifier.fillMaxSize(),
                    message = "El coche seleccionado ya no esta disponible.",
                    onRetry = viewModel::loadCars,
                )
            } else {
                var selectedYear by remember(car.id) { mutableIntStateOf(car.year) }
                LaunchedEffect(car.id, selectedYear) {
                    viewModel.loadRecalls(car, selectedYear)
                }
                CarDetailContent(
                    modifier = modifier,
                    car = car,
                    selectedYear = selectedYear,
                    onYearSelected = { selectedYear = it },
                    recallState = recallState,
                )
            }
        }
    }
}

@Composable
private fun CarDetailContent(
    modifier: Modifier,
    car: Car,
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
    recallState: RecallUiState,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            CarPoster(
                car = car,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(car.highlights) { item ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = item,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${car.brand} | ${car.segment} | ${car.performanceCategory}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = car.description,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
        item {
                DetailMetricsCard(
                title = "Datos obtenidos de internet",
                items = listOf(
                    "Marca: ${car.brand}",
                    "Modelo: ${car.name}",
                    "Ano seleccionado: $selectedYear",
                    "ID de marca NHTSA: ${car.makeId}",
                    "ID de modelo NHTSA: ${car.modelId}",
                    "Fuente: ${car.originCountry}",
                ),
            )
        }
        item {
            YearSelector(
                selectedYear = selectedYear,
                onYearSelected = onYearSelected,
            )
        }
        item {
            RecallSection(
                carId = car.id,
                selectedYear = selectedYear,
                recallState = recallState,
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Etiquetas rapidas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        car.brand,
                        car.segment,
                        car.fuelType,
                        car.performanceCategory,
                        car.efficiencyCategory,
                    ).forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = item,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = "Lo que te conviene saber",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
        items(car.recommendations()) { tip ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
            ) {
                Text(
                    text = tip,
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun RecallSection(
    carId: Int,
    selectedYear: Int,
    recallState: RecallUiState,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Avisos oficiales de seguridad",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )

        when (recallState) {
            RecallUiState.Idle,
            RecallUiState.Loading -> {
                Card {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CircularProgressIndicator()
                        Text("Consultando avisos oficiales para el ano $selectedYear...")
                    }
                }
            }
            is RecallUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                    ),
                ) {
                    Text(
                        text = recallState.message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            is RecallUiState.Success -> {
                if (recallState.carId != carId) {
                    Card {
                        Text(
                            text = "Actualizando consulta de seguridad...",
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                } else if (recallState.recalls.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                    ) {
                        Text(
                            text = "No se encontraron avisos oficiales para este modelo y ano en la API de NHTSA.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                } else {
                    recallState.recalls.take(5).forEach { recall ->
                        RecallCard(recall = recall)
                    }
                }
            }
        }
    }
}

@Composable
private fun YearSelector(
    selectedYear: Int,
    onYearSelected: (Int) -> Unit,
) {
    val years = (2025 downTo 2015).toList()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Ano del coche",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            years.forEach { year ->
                AssistChip(
                    onClick = { onYearSelected(year) },
                    label = { Text(year.toString()) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selectedYear == year) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun RecallCard(recall: CarRecall) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = recall.component,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text("Campana: ${recall.campaignNumber}")
            Text("Fecha: ${recall.reportDate}")
            Text(recall.summary, style = MaterialTheme.typography.bodyMedium)
            Text("Riesgo: ${recall.consequence}", style = MaterialTheme.typography.bodyMedium)
            Text("Solucion: ${recall.remedy}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DetailMetricsCard(
    title: String,
    items: List<String>,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            items.forEach { item ->
                Text(text = item, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
