package com.example.proyectofinaldi_steven.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.proyectofinaldi_steven.data.model.Car
import com.example.proyectofinaldi_steven.ui.components.CarPoster
import com.example.proyectofinaldi_steven.ui.components.CompactCarPoster
import com.example.proyectofinaldi_steven.ui.components.DashboardStatCard
import com.example.proyectofinaldi_steven.ui.viewmodel.CarUiState
import com.example.proyectofinaldi_steven.ui.viewmodel.CarViewModel

@Composable
fun CarListScreen(
    modifier: Modifier = Modifier,
    viewModel: CarViewModel,
    onCarClick: (Int) -> Unit,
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
            val state = uiState as CarUiState.Success
            if (state.filteredCars.isEmpty()) {
                EmptyState(
                    modifier = modifier.fillMaxSize(),
                    query = state.searchQuery,
                    onQueryChange = viewModel::updateSearchQuery,
                    selectedBrand = state.selectedBrand,
                    availableBrands = state.availableBrands,
                    onBrandSelected = viewModel::updateBrand,
                )
            } else {
                CarListContent(
                    modifier = modifier.fillMaxSize(),
                    state = state,
                    onQueryChange = viewModel::updateSearchQuery,
                    onBrandSelected = viewModel::updateBrand,
                    onCarClick = onCarClick,
                )
            }
        }
    }
}

@Composable
private fun CarListContent(
    modifier: Modifier,
    state: CarUiState.Success,
    onQueryChange: (String) -> Unit,
    onBrandSelected: (String) -> Unit,
    onCarClick: (Int) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            HeaderCard(state = state)
        }
        item {
            SearchSection(
                query = state.searchQuery,
                onQueryChange = onQueryChange,
                selectedBrand = state.selectedBrand,
                availableBrands = state.availableBrands,
                onBrandSelected = onBrandSelected,
            )
        }
        item {
            FeaturedRow(cars = state.filteredCars.take(5))
        }
        items(state.filteredCars, key = { it.id }) { car ->
            CarCard(car = car, onClick = { onCarClick(car.id) })
        }
    }
}

@Composable
private fun HeaderCard(state: CarUiState.Success) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.background,
                        ),
                    ),
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Buscador de modelos y seguridad vial",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Elige marca, modelo y ano para revisar avisos oficiales de seguridad publicados en NHTSA.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DashboardStatCard(
                    title = "Modelos",
                    value = state.allCars.size.toString(),
                    modifier = Modifier.weight(1f),
                )
                DashboardStatCard(
                    title = "Marcas",
                    value = (state.availableBrands.size - 1).toString(),
                    modifier = Modifier.weight(1f),
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            ) {
                CarPoster(
                    car = state.filteredCars.firstOrNull() ?: state.allCars.first(),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedBrand: String,
    availableBrands: List<String>,
    onBrandSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Buscar modelo, marca o combustible") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            availableBrands.forEach { brand ->
                AssistChip(
                    onClick = { onBrandSelected(brand) },
                    label = { Text(brand) },
                    leadingIcon = {
                        if (selectedBrand == brand) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = if (selectedBrand == brand) {
                            MaterialTheme.colorScheme.secondaryContainer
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
private fun FeaturedRow(cars: List<Car>) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Speed,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Selecciones destacadas",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 4.dp),
        ) {
            items(cars, key = { it.id }) { car ->
                CompactCarPoster(
                    car = car,
                    modifier = Modifier
                        .fillParentMaxWidth(0.72f)
                        .height(150.dp),
                )
            }
        }
    }
}

@Composable
private fun CarCard(
    car: Car,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CompactCarPoster(
                car = car,
                modifier = Modifier
                    .size(118.dp)
                    .heightIn(min = 118.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = car.displaySubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = car.description,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "ID ${car.modelId}",
                        car.fuelType,
                        "Fuente NHTSA",
                    ).forEach { label ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
                Text(
                    text = "Ver avisos oficiales",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
fun CarLoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(12.dp))
            Text("Cargando catalogo de coches...")
        }
    }
}

@Composable
fun CarErrorState(
    modifier: Modifier = Modifier,
    message: String,
    onRetry: () -> Unit,
) {
    Box(modifier = modifier.padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "No se pudieron cargar los coches",
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(text = message, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onRetry) {
                Text("Reintentar")
            }
        }
    }
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedBrand: String,
    availableBrands: List<String>,
    onBrandSelected: (String) -> Unit,
) {
    Box(modifier = modifier.padding(16.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SearchSection(
                query = query,
                onQueryChange = onQueryChange,
                selectedBrand = selectedBrand,
                availableBrands = availableBrands,
                onBrandSelected = onBrandSelected,
            )
            Text(
                text = "No hay coches que coincidan con esa busqueda.",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Prueba otra marca o usa un termino mas general.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
