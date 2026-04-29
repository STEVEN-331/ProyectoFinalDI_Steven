package com.example.proyectofinaldi_steven.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectofinaldi_steven.data.model.Car
import com.example.proyectofinaldi_steven.data.model.CarRecall
import com.example.proyectofinaldi_steven.data.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CarStats(
    val totalCars: Int = 0,
    val totalBrands: Int = 0,
    val newestYear: Int = 0,
    val sourceName: String = "NHTSA",
    val featuredModel: String = "No disponible",
    val mostRepresentedBrand: String = "No disponible",
    val brandDistribution: List<Map.Entry<String, Int>> = emptyList(),
    val fuelDistribution: List<Map.Entry<String, Int>> = emptyList(),
)

sealed interface CarUiState {
    data object Loading : CarUiState
    data class Error(val message: String) : CarUiState
    data class Success(
        val allCars: List<Car>,
        val filteredCars: List<Car>,
        val searchQuery: String,
        val selectedBrand: String,
        val availableBrands: List<String>,
        val stats: CarStats,
    ) : CarUiState
}

sealed interface RecallUiState {
    data object Idle : RecallUiState
    data object Loading : RecallUiState
    data class Error(val message: String) : RecallUiState
    data class Success(
        val carId: Int,
        val recalls: List<CarRecall>,
    ) : RecallUiState
}

class CarViewModel(
    private val repository: CarRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CarUiState>(CarUiState.Loading)
    val uiState: StateFlow<CarUiState> = _uiState.asStateFlow()

    private val _recallState = MutableStateFlow<RecallUiState>(RecallUiState.Idle)
    val recallState: StateFlow<RecallUiState> = _recallState.asStateFlow()

    private var allCars: List<Car> = emptyList()
    private var searchQuery: String = ""
    private var selectedBrand: String = ALL_BRANDS

    init {
        loadCars()
    }

    fun loadCars() {
        _uiState.value = CarUiState.Loading
        viewModelScope.launch {
            _uiState.value = try {
                allCars = repository.fetchCars()
                buildSuccessState()
            } catch (exception: Exception) {
                CarUiState.Error(
                    exception.message ?: "No se pudo cargar el catalogo de coches.",
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        emitSuccessIfPossible()
    }

    fun updateBrand(brand: String) {
        selectedBrand = brand
        emitSuccessIfPossible()
    }

    fun loadRecalls(car: Car, year: Int) {
        _recallState.value = RecallUiState.Loading
        viewModelScope.launch {
            _recallState.value = try {
                RecallUiState.Success(
                    carId = car.id,
                    recalls = repository.fetchRecalls(car, year),
                )
            } catch (exception: Exception) {
                RecallUiState.Error(
                    exception.message ?: "No se pudieron consultar los recalls de seguridad.",
                )
            }
        }
    }

    private fun emitSuccessIfPossible() {
        if (allCars.isNotEmpty()) {
            _uiState.value = buildSuccessState()
        }
    }

    private fun buildSuccessState(): CarUiState.Success {
        val brands = listOf(ALL_BRANDS) + allCars.map { it.brand }.distinct()
        val filteredCars = allCars.filter { car ->
            val matchesQuery = searchQuery.isBlank() ||
                car.name.contains(searchQuery, ignoreCase = true) ||
                car.brand.contains(searchQuery, ignoreCase = true) ||
                car.segment.contains(searchQuery, ignoreCase = true) ||
                car.fuelType.contains(searchQuery, ignoreCase = true)

            val matchesBrand = selectedBrand == ALL_BRANDS || car.brand == selectedBrand
            matchesQuery && matchesBrand
        }

        return CarUiState.Success(
            allCars = allCars,
            filteredCars = filteredCars,
            searchQuery = searchQuery,
            selectedBrand = selectedBrand,
            availableBrands = brands,
            stats = buildStats(allCars),
        )
    }

    private fun buildStats(cars: List<Car>): CarStats {
        if (cars.isEmpty()) return CarStats()

        return CarStats(
            totalCars = cars.size,
            totalBrands = cars.map { it.brand }.distinct().size,
            newestYear = cars.maxOf { it.year },
            sourceName = "NHTSA",
            featuredModel = cars.firstOrNull()?.name ?: "No disponible",
            mostRepresentedBrand = cars.groupingBy { it.brand }
                .eachCount()
                .maxByOrNull { it.value }
                ?.key ?: "No disponible",
            brandDistribution = cars.groupingBy { it.brand }.eachCount().entries.sortedByDescending { it.value },
            fuelDistribution = cars.groupingBy { it.fuelType }.eachCount().entries.sortedByDescending { it.value },
        )
    }

    companion object {
        const val ALL_BRANDS = "Todas"
    }
}

class CarViewModelFactory(
    private val repository: CarRepository,
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CarViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CarViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
