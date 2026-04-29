package com.example.proyectofinaldi_steven.data.repository

import com.example.proyectofinaldi_steven.data.model.Car
import com.example.proyectofinaldi_steven.data.model.CarRecall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class CarRepository(
    private val api: NhtsaApi = NhtsaApi(),
) {
    suspend fun fetchCars(): List<Car> {
        return withContext(Dispatchers.IO) {
            Catalog.selection.flatMap { selectedMake ->
                val officialModels = api.getModelsForMake(selectedMake.apiName)
                selectedMake.models.map { modelName ->
                    officialModels.firstOrNull { it.name.equals(modelName, ignoreCase = true) }
                        ?.copy(
                            name = modelName,
                            brand = selectedMake.displayName,
                            year = DEFAULT_YEAR,
                        )
                        ?: Car(
                            id = "${selectedMake.displayName}-$modelName-$DEFAULT_YEAR".stableId(),
                            name = modelName,
                            brand = selectedMake.displayName,
                            modelId = "${selectedMake.displayName}-$modelName".stableId(),
                            makeId = selectedMake.displayName.stableId(),
                            year = DEFAULT_YEAR,
                        )
                }
            }.sortedWith(compareBy(Car::brand, Car::name))
        }
    }

    suspend fun fetchRecalls(car: Car, year: Int): List<CarRecall> {
        return withContext(Dispatchers.IO) {
            api.getRecalls(
                make = car.brand,
                model = car.name,
                year = year,
            )
        }
    }

    private companion object {
        const val DEFAULT_YEAR = 2025
    }
}

private data class SelectedMake(
    val displayName: String,
    val apiName: String = displayName,
    val models: List<String>,
)

private object Catalog {
    val selection = listOf(
        SelectedMake(
            displayName = "Audi",
            models = listOf("A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "Q2", "Q3", "Q4", "Q5", "Q6", "Q7", "Q8"),
        ),
        SelectedMake(
            displayName = "BMW",
            models = listOf("1 Series", "2 Series", "3 Series", "4 Series", "5 Series", "7 Series", "X1", "X3", "X5", "X7"),
        ),
        SelectedMake(
            displayName = "Mercedes-Benz",
            models = listOf("A-Class", "C-Class", "E-Class", "S-Class", "CLA", "GLA", "GLC", "GLE", "GLS"),
        ),
        SelectedMake(
            displayName = "Volkswagen",
            models = listOf("Golf", "Polo", "Passat", "Arteon", "Tiguan", "Touareg", "T-Roc", "ID.3", "ID.4"),
        ),
        SelectedMake(
            displayName = "Skoda",
            models = listOf("Fabia", "Scala", "Octavia", "Superb", "Kamiq", "Karoq", "Kodiaq", "Enyaq"),
        ),
        SelectedMake(
            displayName = "Renault",
            models = listOf("Clio", "Megane", "Captur", "Austral", "Espace", "Rafale", "Scenic", "Kangoo"),
        ),
    )
}

class NhtsaApi {
    fun getModelsForMake(make: String): List<Car> {
        val url = "https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/${make.urlEncoded()}?format=json"
        val json = JSONObject(url.readBody() ?: error("Respuesta vacia de NHTSA"))
        val results = json.getJSONArray("Results")

        return buildList {
            for (index in 0 until results.length()) {
                val item = results.getJSONObject(index)
                val brand = item.optString("Make_Name", make).normalizedTitle()
                val name = item.optString("Model_Name", "Modelo desconocido").normalizedTitle()
                val modelId = item.optInt("Model_ID", index)
                val makeId = item.optInt("Make_ID", 0)

                add(
                    Car(
                        id = "$brand-$modelId-$name".stableId(),
                        name = name,
                        brand = brand,
                        modelId = modelId,
                        makeId = makeId,
                    ),
                )
            }
        }
    }

    fun getRecalls(make: String, model: String, year: Int): List<CarRecall> {
        val url = buildString {
            append("https://api.nhtsa.gov/recalls/recallsByVehicle")
            append("?make=${make.urlEncoded()}")
            append("&model=${model.urlEncoded()}")
            append("&modelYear=$year")
        }
        val json = JSONObject(url.readBody(allowEmptyOnBadRequest = true) ?: return emptyList())
        val results = json.optJSONArray("results") ?: json.optJSONArray("Results") ?: return emptyList()

        return buildList {
            for (index in 0 until results.length()) {
                val item = results.getJSONObject(index)
                add(
                    CarRecall(
                        campaignNumber = item.optString("NHTSACampaignNumber", "Sin numero"),
                        component = item.optString("Component", "Componente no indicado"),
                        summary = item.optString("Summary", "Sin resumen disponible"),
                        consequence = item.optString("Consequence", "Sin consecuencia indicada"),
                        remedy = item.optString("Remedy", "Sin remedio indicado"),
                        reportDate = item.optString("ReportReceivedDate", "Fecha no disponible"),
                    ),
                )
            }
        }
    }

    private fun String.readBody(allowEmptyOnBadRequest: Boolean = false): String? {
        val connection = (URL(this).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "ProyectoFinalDI-Steven")
        }

        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream.bufferedReader().use { it.readText() }
            if (status == 400 && allowEmptyOnBadRequest) {
                return null
            }
            if (status !in 200..299) {
                error("Error $status al consultar NHTSA")
            }
            body
        } finally {
            connection.disconnect()
        }
    }

    private fun String.urlEncoded(): String = URLEncoder.encode(this, Charsets.UTF_8.name())

    private fun String.normalizedTitle(): String {
        return lowercase()
            .replace("/", " ")
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                word.split("-").joinToString("-") { part ->
                    part.replaceFirstChar { it.titlecase() }
                }
            }
    }

}

private fun String.stableId(): Int {
    return fold(7) { acc, char -> (acc * 31 + char.code) and 0x7fffffff }
}
